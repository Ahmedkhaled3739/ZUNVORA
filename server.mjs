import fs from 'node:fs';
import http from 'node:http';
import path from 'node:path';

const isDevBehindNginx =
  Boolean(process.env.NGINX_PORT) && process.env.NODE_ENV === 'development';
const PORT = isDevBehindNginx
  ? Number(process.env.DEFAULT_APP_PORT || 3000)
  : Number(process.env.PORT || 3000);

const ROOT_DIR = path.resolve(process.cwd());

const STATIC_ROUTES = new Map([
  ['/', { file: 'index.html', type: 'text/html; charset=utf-8', cache: 'no-cache' }],
  ['/index.html', { file: 'index.html', type: 'text/html; charset=utf-8', cache: 'no-cache' }],
  ['/download-apk', { file: 'download-apk.html', type: 'text/html; charset=utf-8', cache: 'no-cache' }],
  ['/download-apk.html', { file: 'download-apk.html', type: 'text/html; charset=utf-8', cache: 'no-cache' }],
  ['/firebase-applet-config.json', { file: 'firebase-applet-config.json', type: 'application/json; charset=utf-8', cache: 'no-cache' }],
  ['/assets/royalty.mp3', { file: 'assets/royalty.mp3', type: 'audio/mpeg', cache: 'public, max-age=86400', binary: true }],
]);

// Server-side sequential room allocator & matchmaking queue
let nextMatchCode = 100001;
let nextPrivateCode = 200001;
const MATCH_TTL_MS = 120_000;
const waitingQueue = [];

function pruneQueue() {
  const now = Date.now();
  for (let i = waitingQueue.length - 1; i >= 0; i--) {
    if (now - waitingQueue[i].createdAt > MATCH_TTL_MS) {
      waitingQueue.splice(i, 1);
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

function sanitizeName(name) {
  if (typeof name !== 'string') return 'لاعب';
  return name.trim().slice(0, 40) || 'لاعب';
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
    res.writeHead(206, {
      'Content-Range': `bytes ${start}-${end}/${totalSize}`,
      'Accept-Ranges': 'bytes',
      'Content-Length': chunkSize,
      'Content-Type': route.type,
      'Cache-Control': route.cache || 'public, max-age=86400',
      'X-Content-Type-Options': 'nosniff',
    });

    if (req.method === 'HEAD') {
      res.end();
      return;
    }
    fs.createReadStream(filePath, { start, end }).pipe(res);
    return;
  }

  res.writeHead(200, {
    'Accept-Ranges': 'bytes',
    'Content-Length': totalSize,
    'Content-Type': route.type,
    'Cache-Control': route.cache || 'public, max-age=86400',
    'X-Content-Type-Options': 'nosniff',
  });

  if (req.method === 'HEAD') {
    res.end();
    return;
  }
  fs.createReadStream(filePath).pipe(res);
}

const server = http.createServer(async (req, res) => {
  try {
    const reqUrl = new URL(req.url || '/', `http://${req.headers.host || 'localhost'}`);

    if ((req.method === 'GET' || req.method === 'HEAD') && reqUrl.pathname === '/healthz') {
      return sendJson(res, 200, { ok: true });
    }

    if (req.method === 'POST' && reqUrl.pathname === '/api/matchmaking/enqueue') {
      const body = await readJsonBody(req).catch(() => null);
      if (!body || !isValidUid(body.uid)) {
        return sendJson(res, 400, { error: 'معرّف اللاعب غير صالح.' });
      }

      pruneQueue();
      const uid = body.uid;
      const displayName = sanitizeName(body.displayName);

      // Return existing waiting ticket if the same player retries
      const existingSelf = waitingQueue.find(entry => entry.hostUid === uid);
      if (existingSelf) {
        existingSelf.createdAt = Date.now();
        return sendJson(res, 200, {
          status: 'waiting',
          role: 'X',
          roomCode: existingSelf.roomCode,
        });
      }

      // Pair with another waiting player if one is queued
      const opponentIdx = waitingQueue.findIndex(entry => entry.hostUid !== uid);
      if (opponentIdx !== -1) {
        const matched = waitingQueue.splice(opponentIdx, 1)[0];
        return sendJson(res, 200, {
          status: 'matched',
          role: 'O',
          roomCode: matched.roomCode,
          hostName: matched.hostName,
        });
      }

      // Allocate a new server-assigned room code and queue player
      const roomCode = allocateMatchCode();
      waitingQueue.push({
        roomCode,
        hostUid: uid,
        hostName: displayName,
        createdAt: Date.now(),
      });

      return sendJson(res, 200, {
        status: 'waiting',
        role: 'X',
        roomCode,
      });
    }

    if (req.method === 'POST' && reqUrl.pathname === '/api/matchmaking/cancel') {
      const body = await readJsonBody(req).catch(() => null);
      if (!body || !isValidUid(body.uid)) {
        return sendJson(res, 400, { error: 'معرّف اللاعب غير صالح.' });
      }

      for (let i = waitingQueue.length - 1; i >= 0; i--) {
        if (waitingQueue[i].hostUid === body.uid) {
          waitingQueue.splice(i, 1);
        }
      }
      return sendJson(res, 200, { cancelled: true });
    }

    if (req.method === 'POST' && reqUrl.pathname === '/api/rooms/allocate') {
      const body = await readJsonBody(req).catch(() => null);
      if (!body || !isValidUid(body.uid)) {
        return sendJson(res, 400, { error: 'معرّف اللاعب غير صالح.' });
      }
      return sendJson(res, 200, { roomCode: allocatePrivateCode() });
    }

    if (req.method !== 'GET' && req.method !== 'HEAD') {
      res.writeHead(405, { 'Content-Type': 'text/plain; charset=utf-8' });
      res.end('Method Not Allowed');
      return;
    }

    const route = STATIC_ROUTES.get(reqUrl.pathname);
    if (!route) {
      res.writeHead(404, { 'Content-Type': 'text/plain; charset=utf-8' });
      res.end('404 Not Found');
      return;
    }

    const filePath = resolveStaticPath(route.file);
    if (!filePath) {
      res.writeHead(404, { 'Content-Type': 'text/plain; charset=utf-8' });
      res.end('404 Not Found');
      return;
    }

    if (route.binary) {
      return serveBinaryWithRanges(req, res, filePath, route);
    }

    const content = fs.readFileSync(filePath, 'utf8');
    res.writeHead(200, {
      'Content-Type': route.type,
      'Cache-Control': route.cache || 'no-cache',
      'X-Content-Type-Options': 'nosniff',
    });
    res.end(req.method === 'HEAD' ? undefined : content);
  } catch (err) {
    console.error('Server error:', err);
    if (!res.headersSent) {
      res.writeHead(500, { 'Content-Type': 'text/plain; charset=utf-8' });
      res.end('Internal Server Error');
    }
  }
});

server.listen(PORT, '0.0.0.0', () => {
  console.log(`XO ONLINE server running at http://0.0.0.0:${PORT}`);
});
