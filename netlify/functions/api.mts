import type { Config } from "@netlify/functions";
import { getDatabase } from "@netlify/database";

// Matchmaking and room-code API backed by Netlify Database.
// Replaces the in-memory queue from server.mjs, which does not run on Netlify.

const GAME_CAPACITY: Record<string, number> = { xo: 2, connect4: 2, snakes: 3, ludo: 4 };
const MATCH_TTL_SECONDS = 180;
const MATCHMAKING_LOCK_KEY = 4815162342;

type Queryable = { query: (text: string, params?: unknown[]) => Promise<{ rows: any[] }> };

function json(status: number, data: unknown) {
  return new Response(JSON.stringify(data), {
    status,
    headers: {
      "Content-Type": "application/json; charset=utf-8",
      "Cache-Control": "no-store",
      "X-Content-Type-Options": "nosniff",
    },
  });
}

function isValidUid(uid: unknown): uid is string {
  return typeof uid === "string" && /^[a-zA-Z0-9_:-]{4,128}$/.test(uid);
}

function normalizeGameType(gameType: unknown): string {
  return typeof gameType === "string" && gameType in GAME_CAPACITY ? gameType : "xo";
}

function sanitizeName(name: unknown): string {
  if (typeof name !== "string") return "Player";
  return name.trim().slice(0, 40) || "Player";
}

async function readBody(req: Request): Promise<Record<string, unknown> | null> {
  try {
    const raw = await req.text();
    if (raw.length > 8192) return null;
    const parsed = raw ? JSON.parse(raw) : {};
    return parsed && typeof parsed === "object" ? parsed : null;
  } catch {
    return null;
  }
}

async function withTransaction<T>(fn: (client: Queryable) => Promise<T>): Promise<T> {
  const client = await getDatabase().pool.connect();
  try {
    await client.query("BEGIN");
    // Serialize matchmaking so two players never grab the same seat.
    await client.query("SELECT pg_advisory_xact_lock($1)", [MATCHMAKING_LOCK_KEY]);
    const result = await fn(client);
    await client.query("COMMIT");
    return result;
  } catch (err) {
    await client.query("ROLLBACK").catch(() => {});
    throw err;
  } finally {
    client.release();
  }
}

async function enqueue(body: Record<string, unknown>) {
  const uid = body.uid as string;
  const gameType = normalizeGameType(body.gameType);
  const maxPlayers = GAME_CAPACITY[gameType] ?? 2;
  const displayName = sanitizeName(body.displayName);

  return withTransaction(async (db) => {
    await db.query(
      `DELETE FROM waiting_rooms WHERE updated_at < now() - make_interval(secs => $1)`,
      [MATCH_TTL_SECONDS],
    );

    // Same player retrying for the same game gets their existing room back.
    const existing = await db.query(
      `UPDATE waiting_rooms SET updated_at = now()
       WHERE game_type = $1 AND $2 = ANY(players)
       RETURNING room_code, max_players, cardinality(players) AS count`,
      [gameType, uid],
    );
    if (existing.rows.length) {
      const room = existing.rows[0];
      return {
        status: room.count > 1 ? "matched" : "waiting",
        roomCode: room.room_code,
        gameType,
        maxPlayers: room.max_players,
        playersCount: room.count,
      };
    }

    // Remove the player from any other queues.
    await db.query(
      `UPDATE waiting_rooms SET players = array_remove(players, $1) WHERE $1 = ANY(players)`,
      [uid],
    );
    await db.query(`DELETE FROM waiting_rooms WHERE cardinality(players) = 0`);

    // Join the oldest open room for this game.
    const open = await db.query(
      `SELECT room_code, max_players, host_name FROM waiting_rooms
       WHERE game_type = $1 AND cardinality(players) < max_players
       ORDER BY created_at ASC LIMIT 1`,
      [gameType],
    );
    if (open.rows.length) {
      const room = open.rows[0];
      const updated = await db.query(
        `UPDATE waiting_rooms SET players = array_append(players, $2), updated_at = now()
         WHERE room_code = $1 RETURNING cardinality(players) AS count`,
        [room.room_code, uid],
      );
      const count = updated.rows[0].count;
      if (count >= room.max_players) {
        await db.query(`DELETE FROM waiting_rooms WHERE room_code = $1`, [room.room_code]);
      }
      return {
        status: "matched",
        roomCode: room.room_code,
        gameType,
        maxPlayers: room.max_players,
        playersCount: count,
        hostName: room.host_name,
      };
    }

    // Otherwise open a fresh room.
    const seq = await db.query(`SELECT nextval('match_code_seq')::text AS code`);
    const roomCode = seq.rows[0].code;
    await db.query(
      `INSERT INTO waiting_rooms (room_code, game_type, max_players, host_name, players)
       VALUES ($1, $2, $3, $4, ARRAY[$5]::text[])`,
      [roomCode, gameType, maxPlayers, displayName, uid],
    );
    return { status: "waiting", roomCode, gameType, maxPlayers, playersCount: 1 };
  });
}

async function cancel(body: Record<string, unknown>) {
  const uid = body.uid as string;
  const roomCode = typeof body.roomCode === "string" ? body.roomCode : null;
  await withTransaction(async (db) => {
    if (roomCode) {
      await db.query(`DELETE FROM waiting_rooms WHERE room_code = $1`, [roomCode]);
    }
    await db.query(
      `UPDATE waiting_rooms SET players = array_remove(players, $1) WHERE $1 = ANY(players)`,
      [uid],
    );
    await db.query(`DELETE FROM waiting_rooms WHERE cardinality(players) = 0`);
  });
  return { cancelled: true };
}

async function allocatePrivate() {
  const { rows } = await getDatabase().pool.query(`SELECT nextval('private_code_seq')::text AS code`);
  return { roomCode: rows[0].code };
}

export default async (req: Request) => {
  const { pathname } = new URL(req.url);

  if (pathname === "/api/health") {
    return json(200, { ok: true });
  }

  if (req.method !== "POST") {
    return json(405, { error: "Method Not Allowed" });
  }

  const body = await readBody(req);
  if (!body || !isValidUid(body.uid)) {
    return json(400, { error: "Invalid player ID." });
  }

  try {
    switch (pathname) {
      case "/api/matchmaking/enqueue":
        return json(200, await enqueue(body));
      case "/api/matchmaking/cancel":
        return json(200, await cancel(body));
      case "/api/rooms/allocate":
        return json(200, await allocatePrivate());
      default:
        return json(404, { error: "Not Found" });
    }
  } catch (err) {
    console.error("API error:", err);
    return json(500, { error: "Server error. Please try again." });
  }
};

export const config: Config = {
  path: ["/api/matchmaking/enqueue", "/api/matchmaking/cancel", "/api/rooms/allocate", "/api/health"],
};
