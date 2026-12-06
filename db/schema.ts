import { pgTable, pgSequence, text, integer, timestamp, index } from "drizzle-orm/pg-core";

// Sequential room codes, matching the original server allocator ranges.
export const matchCodeSeq = pgSequence("match_code_seq", {
  startWith: 100001,
  minValue: 100001,
  maxValue: 199999,
  cycle: true,
});

export const privateCodeSeq = pgSequence("private_code_seq", {
  startWith: 200001,
  minValue: 200001,
  maxValue: 999999,
  cycle: true,
});

// Open matchmaking rooms waiting for more players.
export const waitingRooms = pgTable(
  "waiting_rooms",
  {
    roomCode: text("room_code").primaryKey(),
    gameType: text("game_type").notNull(),
    maxPlayers: integer("max_players").notNull(),
    hostName: text("host_name").notNull(),
    players: text().array().notNull().default([]),
    createdAt: timestamp("created_at", { withTimezone: true }).notNull().defaultNow(),
    updatedAt: timestamp("updated_at", { withTimezone: true }).notNull().defaultNow(),
  },
  (t) => [index("waiting_rooms_game_type_idx").on(t.gameType, t.createdAt)],
);
