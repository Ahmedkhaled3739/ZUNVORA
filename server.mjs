import fs from 'node:fs';
import http from 'node:http';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import zlib from 'node:zlib';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);
const ROOT_DIR = fs.existsSync(path.join(__dirname, 'index.html')) || fs.existsSync(path.join(__dirname, 'dist', 'index.html'))
  ? __dirname
  : path.resolve(process.cwd());

function parsePort(value) {
  const n = Number(value);
  return Number.isInteger(n) && n > 0 && n <= 65535 ? n : null;
}

const DEFAULT_APP_PORT = parsePort(process.env.DEFAULT_APP_PORT) || 3000;
const NGINX_OWNED_PORT = parsePort(process.env.NGINX_PORT);
const ENV_PORT = parsePort(process.env.PORT);
const PRIMARY_PORT =
  NGINX_OWNED_PORT && ENV_PORT === NGINX_OWNED_PORT
    ? DEFAULT_APP_PORT
    : (ENV_PORT || DEFAULT_APP_PORT);
const FALLBACK_PORT = PRIMARY_PORT === DEFAULT_APP_PORT ? 8080 : DEFAULT_APP_PORT;

const STATIC_ROUTES = new Map([
  ['/', { file: 'index.html', type: 'text/html; charset=utf-8', cache: 'no-cache', compressible: true }],
  ['/index.html', { file: 'index.html', type: 'text/html; charset=utf-8', cache: 'no-cache', compressible: true }],
  ['/download-apk', { file: 'download-apk.html', type: 'text/html; charset=utf-8', cache: 'no-cache', compressible: true }],
  ['/download-apk.html', { file: 'download-apk.html', type: 'text/html; charset=utf-8', cache: 'no-cache', compressible: true }],
  ['/download-ios', { file: 'download-ios.html', type: 'text/html; charset=utf-8', cache: 'no-cache', compressible: true }],
  ['/download-ios.html', { file: 'download-ios.html', type: 'text/html; charset=utf-8', cache: 'no-cache', compressible: true }],
  ['/privacy', { file: 'privacy.html', type: 'text/html; charset=utf-8', cache: 'no-cache', compressible: true }],
  ['/privacy.html', { file: 'privacy.html', type: 'text/html; charset=utf-8', cache: 'no-cache', compressible: true }],
  ['/privacy-policy', { file: 'privacy.html', type: 'text/html; charset=utf-8', cache: 'no-cache', compressible: true }],
  ['/legal', { file: 'privacy.html', type: 'text/html; charset=utf-8', cache: 'no-cache', compressible: true }],
  ['/legal.html', { file: 'privacy.html', type: 'text/html; charset=utf-8', cache: 'no-cache', compressible: true }],
  ['/terms', { file: 'privacy.html', type: 'text/html; charset=utf-8', cache: 'no-cache', compressible: true }],
  ['/terms-of-service', { file: 'privacy.html', type: 'text/html; charset=utf-8', cache: 'no-cache', compressible: true }],
  ['/google9ebdb517060b08b4.html', { file: 'google9ebdb517060b08b4.html', type: 'text/html; charset=utf-8', cache: 'no-cache', compressible: false }],
  ['/e8b4c7a9f2d14e6b8a3c5d7e9f1a2b4c.txt', { file: 'e8b4c7a9f2d14e6b8a3c5d7e9f1a2b4c.txt', type: 'text/plain; charset=utf-8', cache: 'no-cache', compressible: false }],
  ['/sitemap.xml', { file: 'sitemap.xml', type: 'application/xml; charset=utf-8', cache: 'public, max-age=300', compressible: true, xRobots: 'all' }],
  ['/robots.txt', { file: 'robots.txt', type: 'text/plain; charset=utf-8', cache: 'public, max-age=300', compressible: true }],
  ['/promo-video', { file: 'promo-video.html', type: 'text/html; charset=utf-8', cache: 'no-cache', compressible: true }],
  ['/promo-video.html', { file: 'promo-video.html', type: 'text/html; charset=utf-8', cache: 'no-cache', compressible: true }],
  ['/PROMO_VIDEO/zunvora-promo-4k.mp4', { file: 'PROMO_VIDEO/zunvora-promo-4k.mp4', type: 'video/mp4', cache: 'public, max-age=31536000, immutable', binary: true }],
  ['/assets/promo/zunvora-promo-4k.mp4', { file: 'PROMO_VIDEO/zunvora-promo-4k.mp4', type: 'video/mp4', cache: 'public, max-age=31536000, immutable', binary: true }],
  ['/PROMO_VIDEO/zunvora-tiktok-9x16.mp4', { file: 'PROMO_VIDEO/zunvora-tiktok-9x16.mp4', type: 'video/mp4', cache: 'public, max-age=31536000, immutable', binary: true }],
  ['/assets/promo/zunvora-tiktok-9x16.mp4', { file: 'PROMO_VIDEO/zunvora-tiktok-9x16.mp4', type: 'video/mp4', cache: 'public, max-age=31536000, immutable', binary: true }],
  ['/apk-auth', { file: 'apk-auth.html', type: 'text/html; charset=utf-8', cache: 'no-cache', compressible: true, xRobots: 'noindex, nofollow, noarchive' }],
  ['/apk-auth.html', { file: 'apk-auth.html', type: 'text/html; charset=utf-8', cache: 'no-cache', compressible: true, xRobots: 'noindex, nofollow, noarchive' }],
  ['/manifest.webmanifest', { file: 'manifest.webmanifest', type: 'application/manifest+json; charset=utf-8', cache: 'public, max-age=604800', compressible: true }],
  ['/sw.js', { file: 'sw.js', type: 'application/javascript; charset=utf-8', cache: 'no-cache', compressible: true }],
  ['/IOS_DOWNLOAD/ZUNVORA-iOS.mobileconfig', { file: 'IOS_DOWNLOAD/ZUNVORA-iOS.mobileconfig', type: 'application/x-apple-aspen-config', cache: 'no-cache', binary: true, downloadName: 'ZUNVORA-iOS.mobileconfig' }],
  ['/firebase-applet-config.json', { file: 'firebase-applet-config.json', type: 'application/json; charset=utf-8', cache: 'no-cache', compressible: true, xRobots: 'noindex, nofollow, noarchive' }],
  ['/assets/catalog-idev.json', { file: 'assets/catalog-idev.json', type: 'application/json; charset=utf-8', cache: 'public, max-age=604800, stale-while-revalidate=2592000', compressible: true }],
  ['/assets/catalog-famobi.json', { file: 'assets/catalog-famobi.json', type: 'application/json; charset=utf-8', cache: 'public, max-age=604800, stale-while-revalidate=2592000', compressible: true }],
  ['/assets/catalog-popular.json', { file: 'assets/catalog-popular.json', type: 'application/json; charset=utf-8', cache: 'public, max-age=604800, stale-while-revalidate=2592000', compressible: true }],
  ['/assets/royalty.mp3', { file: 'assets/royalty.mp3', type: 'audio/mpeg', cache: 'public, max-age=31536000, immutable', binary: true }],
  ['/assets/zunvora-theme.mp3', { file: 'assets/zunvora-theme.mp3', type: 'audio/mpeg', cache: 'public, max-age=31536000, immutable', binary: true }],
  ['/assets/icons/hero_moto_x3m.webp', { file: 'assets/icons/hero_moto_x3m.webp', type: 'image/webp', cache: 'public, max-age=31536000, immutable', binary: true }],
  ['/assets/icons/adv_knight_legend.webp', { file: 'assets/icons/adv_knight_legend.webp', type: 'image/webp', cache: 'public, max-age=31536000, immutable', binary: true }],
  ['/assets/icons/adv_survival_island.webp', { file: 'assets/icons/adv_survival_island.webp', type: 'image/webp', cache: 'public, max-age=31536000, immutable', binary: true }],
  ['/assets/icons/adv_forest_nights.webp', { file: 'assets/icons/adv_forest_nights.webp', type: 'image/webp', cache: 'public, max-age=31536000, immutable', binary: true }],
  ['/assets/icons/adv_obby_parkour.webp', { file: 'assets/icons/adv_obby_parkour.webp', type: 'image/webp', cache: 'public, max-age=31536000, immutable', binary: true }],
  ['/assets/icons/apple-touch-icon.png', { file: 'assets/icons/apple-touch-icon.png', type: 'image/png', cache: 'public, max-age=31536000, immutable', binary: true }],
  ['/assets/icons/pwa-192x192.png', { file: 'assets/icons/pwa-192x192.png', type: 'image/png', cache: 'public, max-age=31536000, immutable', binary: true }],
  ['/assets/icons/pwa-512x512.png', { file: 'assets/icons/pwa-512x512.png', type: 'image/png', cache: 'public, max-age=31536000, immutable', binary: true }],
  ['/assets/icons/pwa-maskable-512x512.png', { file: 'assets/icons/pwa-maskable-512x512.png', type: 'image/png', cache: 'public, max-age=31536000, immutable', binary: true }],
  ['/assets/icons/icon_game_xo_1796138713267.jpg', { file: 'assets/icons/icon_game_xo_1796138713267.jpg', type: 'image/jpeg', cache: 'public, max-age=31536000, immutable', binary: true }],
  ['/assets/icons/icon_game_connect4_1796138714197.jpg', { file: 'assets/icons/icon_game_connect4_1796138714197.jpg', type: 'image/jpeg', cache: 'public, max-age=31536000, immutable', binary: true }],
  ['/assets/icons/icon_game_snakes_1796138715321.jpg', { file: 'assets/icons/icon_game_snakes_1796138715321.jpg', type: 'image/jpeg', cache: 'public, max-age=31536000, immutable', binary: true }],
  ['/assets/icons/icon_game_ludo_1796138715950.jpg', { file: 'assets/icons/icon_game_ludo_1796138715950.jpg', type: 'image/jpeg', cache: 'public, max-age=31536000, immutable', binary: true }],
  ['/assets/icons/game_2048_puzzle_1796225658824.jpg', { file: 'assets/icons/game_2048_puzzle_1796225658824.jpg', type: 'image/jpeg', cache: 'public, max-age=31536000, immutable', binary: true }],
  ['/assets/icons/game_tictactoe_tibo_1796226470562.jpg', { file: 'assets/icons/game_tictactoe_tibo_1796226470562.jpg', type: 'image/jpeg', cache: 'public, max-age=31536000, immutable', binary: true }],
  ['/assets/icons/game_snake_tibo_1796226470760.jpg', { file: 'assets/icons/game_snake_tibo_1796226470760.jpg', type: 'image/jpeg', cache: 'public, max-age=31536000, immutable', binary: true }],
  ['/assets/icons/game_bubblenado_tibo_1796226470418.jpg', { file: 'assets/icons/game_bubblenado_tibo_1796226470418.jpg', type: 'image/jpeg', cache: 'public, max-age=31536000, immutable', binary: true }],
  ['/assets/icons/game_solitaire_tibo_1796227517697.jpg', { file: 'assets/icons/game_solitaire_tibo_1796227517697.jpg', type: 'image/jpeg', cache: 'public, max-age=31536000, immutable', binary: true }],
  ['/assets/icons/game_minesweeper_tibo_1796227516284.jpg', { file: 'assets/icons/game_minesweeper_tibo_1796227516284.jpg', type: 'image/jpeg', cache: 'public, max-age=31536000, immutable', binary: true }],
  ['/assets/icons/game_sudoku_tibo_1796227516248.jpg', { file: 'assets/icons/game_sudoku_tibo_1796227516248.jpg', type: 'image/jpeg', cache: 'public, max-age=31536000, immutable', binary: true }],
  ['/assets/icons/game_mahjong_tibo_1796227515297.jpg', { file: 'assets/icons/game_mahjong_tibo_1796227515297.jpg', type: 'image/jpeg', cache: 'public, max-age=31536000, immutable', binary: true }],
  ['/assets/icons/game_bubbleshooter_tibo_1796227516313.jpg', { file: 'assets/icons/game_bubbleshooter_tibo_1796227516313.jpg', type: 'image/jpeg', cache: 'public, max-age=31536000, immutable', binary: true }],
  ['/assets/icons/game_brickbreaker_tibo_1796227516650.jpg', { file: 'assets/icons/game_brickbreaker_tibo_1796227516650.jpg', type: 'image/jpeg', cache: 'public, max-age=31536000, immutable', binary: true }],
  ['/assets/icons/cover_outrun_racer.jpg', { file: 'assets/icons/cover_outrun_racer.jpg', type: 'image/jpeg', cache: 'public, max-age=31536000, immutable', binary: true }],
  ['/assets/icons/cover_underrun_webgl.jpg', { file: 'assets/icons/cover_underrun_webgl.jpg', type: 'image/jpeg', cache: 'public, max-age=31536000, immutable', binary: true }],
  ['/assets/icons/cover_astray_maze.jpg', { file: 'assets/icons/cover_astray_maze.jpg', type: 'image/jpeg', cache: 'public, max-age=31536000, immutable', binary: true }],
  ['/assets/icons/cover_pacman_classic.jpg', { file: 'assets/icons/cover_pacman_classic.jpg', type: 'image/jpeg', cache: 'public, max-age=31536000, immutable', binary: true }],
  ['/zunvora.apk', { file: 'APK_DOWNLOAD/zunvora.apk', type: 'application/vnd.android.package-archive', cache: 'no-cache', binary: true, downloadName: 'zunvora.apk' }],
  ['/APK_DOWNLOAD/zunvora.apk', { file: 'APK_DOWNLOAD/zunvora.apk', type: 'application/vnd.android.package-archive', cache: 'no-cache', binary: true, downloadName: 'zunvora.apk' }],
  ['/download/zunvora.apk', { file: 'APK_DOWNLOAD/zunvora.apk', type: 'application/vnd.android.package-archive', cache: 'no-cache', binary: true, downloadName: 'zunvora.apk' }],
]);

const GAME_CAPACITY = new Map([
  ['xo', 2],
  ['connect4', 2],
  ['snakes', 3],
  ['ludo', 4],
]);

// Server-side sequential room allocator & multi-game matchmaking queue
let nextMatchCode = 100001;
let nextPrivateCode = 200001;
const MATCH_TTL_MS = 180_000;
const waitingRooms = [];

function pruneQueue() {
  const now = Date.now();
  for (let i = waitingRooms.length - 1; i >= 0; i--) {
    if (now - waitingRooms[i].createdAt > MATCH_TTL_MS) {
      waitingRooms.splice(i, 1);
    }
  }
}

function allocateMatchCode() {
  const code = String(nextMatchCode++);
  if (nextMatchCode > 199999) nextMatchCode = 100001;
  return code;
}

function allocatePrivateCode() {
  const code = String(nextPrivateCode++);
  if (nextPrivateCode > 999999) nextPrivateCode = 200001;
  return code;
}

function isValidUid(uid) {
  return typeof uid === 'string' && /^[a-zA-Z0-9_:-]{4,128}$/.test(uid);
}

function normalizeGameType(gameType) {
  return GAME_CAPACITY.has(gameType) ? gameType : 'xo';
}

function sanitizeName(name) {
  if (typeof name !== 'string') return 'Player';
  return name.trim().slice(0, 40) || 'Player';
}

function readJsonBody(req) {
  return new Promise((resolve, reject) => {
    let raw = '';
    req.on('data', chunk => {
      raw += chunk;
      if (raw.length > 8192) {
        reject(new Error('PAYLOAD_TOO_LARGE'));
        req.destroy();
      }
    });
    req.on('end', () => {
      try {
        resolve(raw ? JSON.parse(raw) : {});
      } catch {
        reject(new Error('INVALID_JSON'));
      }
    });
    req.on('error', reject);
  });
}

function sendJson(res, status, data) {
  res.writeHead(status, {
    'Content-Type': 'application/json; charset=utf-8',
    'Cache-Control': 'no-store',
    'X-Content-Type-Options': 'nosniff',
  });
  res.end(JSON.stringify(data));
}

function resolveStaticPath(relativeFile) {
  const primary = path.resolve(ROOT_DIR, relativeFile);
  if (primary.startsWith(ROOT_DIR + path.sep) && fs.existsSync(primary)) {
    return primary;
  }
  const distFallback = path.resolve(ROOT_DIR, 'dist', relativeFile);
  if (distFallback.startsWith(ROOT_DIR + path.sep) && fs.existsSync(distFallback)) {
    return distFallback;
  }
  return null;
}

function serveBinaryWithRanges(req, res, filePath, route) {
  const stat = fs.statSync(filePath);
  const totalSize = stat.size;
  const rangeHeader = req.headers.range;

  if (rangeHeader && typeof rangeHeader === 'string' && rangeHeader.startsWith('bytes=')) {
    const [startStr, endStr] = rangeHeader.replace('bytes=', '').split('-');
    let start = startStr ? Number.parseInt(startStr, 10) : 0;
    let end = endStr ? Number.parseInt(endStr, 10) : totalSize - 1;

    if (Number.isNaN(start)) start = 0;
    if (Number.isNaN(end) || end >= totalSize) end = totalSize - 1;

    if (start < 0 || start > end || start >= totalSize) {
      res.writeHead(416, { 'Content-Range': `bytes */${totalSize}` });
      res.end();
      return;
    }

    const chunkSize = end - start + 1;
    const rangeHeaders = {
      'Content-Range': `bytes ${start}-${end}/${totalSize}`,
      'Accept-Ranges': 'bytes',
      'Content-Length': chunkSize,
      'Content-Type': route.type,
      'Cache-Control': route.cache || 'public, max-age=86400',
      'X-Content-Type-Options': 'nosniff',
    };
    if (route.downloadName) {
      rangeHeaders['Content-Disposition'] = `attachment; filename="${route.downloadName}"`;
    }
    res.writeHead(206, rangeHeaders);

    if (req.method === 'HEAD') {
      res.end();
      return;
    }
    const rangeStream = fs.createReadStream(filePath, { start, end });
    rangeStream.on('error', err => {
      console.error('Stream error:', err);
      if (!res.headersSent) res.writeHead(500);
      res.end();
    });
    rangeStream.pipe(res);
    return;
  }

  const baseHeaders = {
    'Accept-Ranges': 'bytes',
    'Content-Length': totalSize,
    'Content-Type': route.type,
    'Cache-Control': route.cache || 'public, max-age=86400',
    'X-Content-Type-Options': 'nosniff',
  };
  if (route.downloadName) {
    baseHeaders['Content-Disposition'] = `attachment; filename="${route.downloadName}"`;
  }
  res.writeHead(200, baseHeaders);

  if (req.method === 'HEAD') {
    res.end();
    return;
  }
  const fullStream = fs.createReadStream(filePath);
  fullStream.on('error', err => {
    console.error('Stream error:', err);
    if (!res.headersSent) res.writeHead(500);
    res.end();
  });
  fullStream.pipe(res);
}

const HEALTH_PATHS = new Set(['/healthz', '/health', '/readyz', '/healthcheck', '/_ah/health', '/_ah/warmup', '/_ah/start']);

const server = http.createServer(async (req, res) => {
  try {
    let reqUrl;
    try {
      reqUrl = new URL(req.url || '/', 'http://localhost');
    } catch {
      res.writeHead(400, { 'Content-Type': 'text/plain; charset=utf-8' });
      res.end('Bad Request');
      return;
    }

    if ((req.method === 'GET' || req.method === 'HEAD') && HEALTH_PATHS.has(reqUrl.pathname)) {
      if (req.method === 'HEAD') {
        res.writeHead(200, { 'Content-Type': 'application/json; charset=utf-8', 'Cache-Control': 'no-store' });
        res.end();
        return;
      }
      return sendJson(res, 200, { ok: true });
    }

    if (req.method === 'POST' && reqUrl.pathname === '/api/matchmaking/enqueue') {
      const body = await readJsonBody(req).catch(() => null);
      if (!body || !isValidUid(body.uid)) {
        return sendJson(res, 400, { error: 'Invalid player ID.' });
      }

      pruneQueue();
      const uid = body.uid;
      const gameType = normalizeGameType(body.gameType);
      const maxPlayers = GAME_CAPACITY.get(gameType) || 2;
      const displayName = sanitizeName(body.displayName);

      // Return existing room if the same player retries for the same game
      const existingSelf = waitingRooms.find(
        entry => entry.gameType === gameType && entry.players.includes(uid)
      );
      if (existingSelf) {
        existingSelf.createdAt = Date.now();
        return sendJson(res, 200, {
          status: existingSelf.players.length > 1 ? 'matched' : 'waiting',
          roomCode: existingSelf.roomCode,
          gameType,
          maxPlayers: existingSelf.maxPlayers,
          playersCount: existingSelf.players.length,
        });
      }

      // Remove player from other stale queues before queueing here
      for (let i = waitingRooms.length - 1; i >= 0; i--) {
        const entry = waitingRooms[i];
        const idx = entry.players.indexOf(uid);
        if (idx !== -1) {
          entry.players.splice(idx, 1);
          if (entry.players.length === 0) {
            waitingRooms.splice(i, 1);
          }
        }
      }

      // Join an existing open room for this gameType
      const roomIdx = waitingRooms.findIndex(
        entry => entry.gameType === gameType && entry.players.length < entry.maxPlayers
      );
      if (roomIdx !== -1) {
        const room = waitingRooms[roomIdx];
        room.players.push(uid);
        room.createdAt = Date.now();
        const currentCount = room.players.length;
        if (currentCount >= room.maxPlayers) {
          waitingRooms.splice(roomIdx, 1);
        }
        return sendJson(res, 200, {
          status: 'matched',
          roomCode: room.roomCode,
          gameType,
          maxPlayers: room.maxPlayers,
          playersCount: currentCount,
          hostName: room.hostName,
        });
      }

      // Otherwise allocate a fresh server room code
      const roomCode = allocateMatchCode();
      waitingRooms.push({
        roomCode,
        gameType,
        maxPlayers,
        hostName: displayName,
        players: [uid],
        createdAt: Date.now(),
      });

      return sendJson(res, 200, {
        status: 'waiting',
        roomCode,
        gameType,
        maxPlayers,
        playersCount: 1,
      });
    }

    if (req.method === 'POST' && reqUrl.pathname === '/api/matchmaking/cancel') {
      const body = await readJsonBody(req).catch(() => null);
      if (!body || !isValidUid(body.uid)) {
        return sendJson(res, 400, { error: 'Invalid player ID.' });
      }

      for (let i = waitingRooms.length - 1; i >= 0; i--) {
        const entry = waitingRooms[i];
        if (body.roomCode && entry.roomCode === body.roomCode) {
          waitingRooms.splice(i, 1);
          continue;
        }
        const idx = entry.players.indexOf(body.uid);
        if (idx !== -1) {
          entry.players.splice(idx, 1);
          if (entry.players.length === 0) {
            waitingRooms.splice(i, 1);
          }
        }
      }
      return sendJson(res, 200, { cancelled: true });
    }

    if (req.method === 'POST' && reqUrl.pathname === '/api/rooms/allocate') {
      const body = await readJsonBody(req).catch(() => null);
      if (!body || !isValidUid(body.uid)) {
        return sendJson(res, 400, { error: 'Invalid player ID.' });
      }
      return sendJson(res, 200, { roomCode: allocatePrivateCode() });
    }

    if (req.method !== 'GET' && req.method !== 'HEAD') {
      res.writeHead(405, { 'Content-Type': 'text/plain; charset=utf-8' });
      res.end('Method Not Allowed');
      return;
    }

    if (reqUrl.pathname === '/favicon.ico') {
      const svgIcon = '<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 64 64"><polygon points="32,3 59,17.5 59,46.5 32,61 5,46.5 5,17.5" fill="#0f172a" stroke="#f59e0b" stroke-width="3"/><path d="M20 22h24L22 42h22" fill="none" stroke="#fbbf24" stroke-width="5.5" stroke-linecap="round" stroke-linejoin="round"/></svg>';
      res.writeHead(200, {
        'Content-Type': 'image/svg+xml; charset=utf-8',
        'Cache-Control': 'public, max-age=86400',
        'X-Content-Type-Options': 'nosniff',
      });
      res.end(req.method === 'HEAD' ? undefined : svgIcon);
      return;
    }

    const GAMES_MIME_TYPES = {
      '.html': { type: 'text/html; charset=utf-8', cache: 'no-cache', binary: false, compressible: true },
      '.js': { type: 'application/javascript; charset=utf-8', cache: 'public, max-age=604800', binary: false, compressible: true },
      '.mjs': { type: 'application/javascript; charset=utf-8', cache: 'public, max-age=604800', binary: false, compressible: true },
      '.css': { type: 'text/css; charset=utf-8', cache: 'public, max-age=604800', binary: false, compressible: true },
      '.json': { type: 'application/json; charset=utf-8', cache: 'public, max-age=604800', binary: false, compressible: true },
      '.svg': { type: 'image/svg+xml; charset=utf-8', cache: 'public, max-age=31536000, immutable', binary: false, compressible: true },
      '.png': { type: 'image/png', cache: 'public, max-age=31536000, immutable', binary: true },
      '.jpg': { type: 'image/jpeg', cache: 'public, max-age=31536000, immutable', binary: true },
      '.jpeg': { type: 'image/jpeg', cache: 'public, max-age=31536000, immutable', binary: true },
      '.webp': { type: 'image/webp', cache: 'public, max-age=31536000, immutable', binary: true },
      '.ogg': { type: 'audio/ogg', cache: 'public, max-age=31536000, immutable', binary: true },
      '.mp3': { type: 'audio/mpeg', cache: 'public, max-age=31536000, immutable', binary: true },
      '.wav': { type: 'audio/wav', cache: 'public, max-age=31536000, immutable', binary: true },
      '.woff': { type: 'font/woff', cache: 'public, max-age=31536000, immutable', binary: true },
      '.woff2': { type: 'font/woff2', cache: 'public, max-age=31536000, immutable', binary: true },
      '.ttf': { type: 'font/ttf', cache: 'public, max-age=31536000, immutable', binary: true },
      '.eot': { type: 'application/vnd.ms-fontobject', cache: 'public, max-age=31536000, immutable', binary: true },
      '.wasm': { type: 'application/wasm', cache: 'public, max-age=31536000, immutable', binary: true },
    };

    let route = STATIC_ROUTES.get(reqUrl.pathname);
    let dynamicFilePath = null;

    if (!route && reqUrl.pathname.startsWith('/games/')) {
      const cleanRel = decodeURIComponent(reqUrl.pathname).replace(/^\/+/, '');
      const normalizedRel = reqUrl.pathname.endsWith('/') ? cleanRel + 'index.html' : cleanRel;
      let candidatePath = resolveStaticPath(normalizedRel);
      if (candidatePath && fs.statSync(candidatePath).isDirectory()) {
        candidatePath = path.join(candidatePath, 'index.html');
      }
      if (candidatePath && fs.existsSync(candidatePath) && fs.statSync(candidatePath).isFile()) {
        const ext = path.extname(candidatePath).toLowerCase();
        const meta = GAMES_MIME_TYPES[ext];
        if (meta) {
          route = { file: normalizedRel, ...meta };
          dynamicFilePath = candidatePath;
        }
      }
    }

    if (!route) {
      const notFoundPath = resolveStaticPath('404.html');
      if (notFoundPath) {
        const html404 = fs.readFileSync(notFoundPath);
        res.writeHead(404, {
          'Content-Type': 'text/html; charset=utf-8',
          'Content-Length': html404.length,
          'X-Robots-Tag': 'noindex, nofollow, noarchive',
          'X-Content-Type-Options': 'nosniff',
        });
        res.end(req.method === 'HEAD' ? undefined : html404);
        return;
      }
      res.writeHead(404, { 'Content-Type': 'text/plain; charset=utf-8' });
      res.end('404 Not Found');
      return;
    }

    const filePath = dynamicFilePath || resolveStaticPath(route.file) || (route.fallbackFile ? resolveStaticPath(route.fallbackFile) : null);
    if (!filePath) {
      res.writeHead(404, { 'Content-Type': 'text/plain; charset=utf-8' });
      res.end('404 Not Found');
      return;
    }

    if (route.binary) {
      return serveBinaryWithRanges(req, res, filePath, route);
    }

    const stat = fs.statSync(filePath);
    const acceptEnc = String(req.headers['accept-encoding'] || '');
    const useGzip = Boolean(route.compressible && /\bgzip\b/i.test(acceptEnc));

    let payload;
    if (useGzip) {
      const cached = gzipCache.get(filePath);
      if (cached && cached.mtimeMs === stat.mtimeMs) {
        payload = cached.buf;
      } else {
        payload = zlib.gzipSync(fs.readFileSync(filePath));
        gzipCache.set(filePath, { mtimeMs: stat.mtimeMs, buf: payload });
      }
      const headers = {
        'Content-Type': route.type,
        'Content-Encoding': 'gzip',
        'Vary': 'Accept-Encoding',
        'Content-Length': payload.length,
        'Cache-Control': route.cache || 'no-cache',
        'X-Content-Type-Options': 'nosniff',
      };
      if (route.xRobots) headers['X-Robots-Tag'] = route.xRobots;
      res.writeHead(200, headers);
      res.end(req.method === 'HEAD' ? undefined : payload);
      return;
    }

    const content = fs.readFileSync(filePath);
    const headers = {
      'Content-Type': route.type,
      'Vary': 'Accept-Encoding',
      'Content-Length': content.length,
      'Cache-Control': route.cache || 'no-cache',
      'X-Content-Type-Options': 'nosniff',
    };
    if (route.xRobots) headers['X-Robots-Tag'] = route.xRobots;
    res.writeHead(200, headers);
    res.end(req.method === 'HEAD' ? undefined : content);
  } catch (err) {
    console.error('Server error:', err);
    if (!res.headersSent) {
      res.writeHead(500, { 'Content-Type': 'text/plain; charset=utf-8' });
      res.end('Internal Server Error');
    }
  }
});

const gzipCache = new Map();

let retriedFallbackPort = false;
server.on('error', err => {
  if (err && err.code === 'EADDRINUSE' && !retriedFallbackPort && PRIMARY_PORT !== FALLBACK_PORT) {
    retriedFallbackPort = true;
    console.warn(`Port ${PRIMARY_PORT} already in use; falling back to ${FALLBACK_PORT}`);
    server.listen(FALLBACK_PORT, '0.0.0.0');
    return;
  }
  console.error('Server failed to listen:', err);
  process.exit(1);
});

server.listen(PRIMARY_PORT, '0.0.0.0', () => {
  const addr = server.address();
  const actualPort = typeof addr === 'object' && addr ? addr.port : PRIMARY_PORT;
  console.log(`ZUNVORA server running at http://0.0.0.0:${actualPort}`);
});

function shutdown(signal) {
  console.log(`Received ${signal}; shutting down ZUNVORA server...`);
  server.close(() => process.exit(0));
  setTimeout(() => process.exit(0), 3000).unref();
}

process.on('SIGTERM', () => shutdown('SIGTERM'));
process.on('SIGINT', () => shutdown('SIGINT'));
