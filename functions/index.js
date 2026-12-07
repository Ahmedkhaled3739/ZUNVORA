const { onRequest } = require('firebase-functions/v2/https');
const { initializeApp, getApps, getApp } = require('firebase-admin/app');
const { getAuth } = require('firebase-admin/auth');
const { getDatabase, ServerValue } = require('firebase-admin/database');
const { getMessaging } = require('firebase-admin/messaging');

const PROJECT_ID = 'aajajaj';
const ADMIN_EMAIL = 'ahmedkhaled976324@gmail.com';
const ANDROID_PACKAGE = 'com.xoonline.game';
const ANDROID_CHANNEL_ID = 'zunvora_apk_announcements';

const ALLOWED_ORIGINS = new Set([
  'https://zunvora.pages.dev',
  'https://aajajaj.web.app',
  'https://aajajaj.firebaseapp.com',
  'http://localhost:3000',
  'http://127.0.0.1:3000',
]);

function getAdminApp() {
  if (getApps().length) return getApp();
  const initOpts = { projectId: PROJECT_ID };
  if (process.env.FIREBASE_DATABASE_URL) {
    initOpts.databaseURL = process.env.FIREBASE_DATABASE_URL;
  }
  return initializeApp(initOpts);
}

function setCorsHeaders(req, res) {
  const origin = String(req.headers.origin || '');
  if (
    ALLOWED_ORIGINS.has(origin) ||
    /^https:\/\/[a-z0-9-]+\.zunvora\.pages\.dev$/i.test(origin) ||
    /^https:\/\/ais-(dev|pre)-[a-z0-9-]+\.[a-z0-9-]+\.run\.app$/i.test(origin)
  ) {
    res.setHeader('Access-Control-Allow-Origin', origin);
    res.setHeader('Vary', 'Origin');
  }
  res.setHeader('Access-Control-Allow-Methods', 'POST, OPTIONS');
  res.setHeader('Access-Control-Allow-Headers', 'Authorization, Content-Type');
  res.setHeader('Cache-Control', 'no-store');
}

function normalizeOptionalLink(rawLink) {
  if (typeof rawLink !== 'string') return '';
  const trimmed = rawLink.trim();
  if (!trimmed) return '';
  if (trimmed.length > 300) return null;
  if (trimmed.startsWith('/')) {
    return 'https://zunvora.pages.dev' + trimmed;
  }
  try {
    const parsed = new URL(trimmed);
    if (parsed.protocol !== 'https:') return null;
    return parsed.toString();
  } catch {
    return null;
  }
}

function isVerifiedAdmin(decoded) {
  if (!decoded) return false;
  if (decoded.admin === true) return true;
  const email = String(decoded.email || '').trim().toLowerCase();
  return decoded.email_verified === true && email === ADMIN_EMAIL;
}

exports.sendAndroidApkNotification = onRequest({ region: 'us-central1' }, async (req, res) => {
  setCorsHeaders(req, res);

  if (req.method === 'OPTIONS') {
    res.status(204).send('');
    return;
  }

  if (req.method !== 'POST') {
    res.status(405).json({ error: 'Method Not Allowed' });
    return;
  }

  const authHeader = String(req.headers.authorization || '');
  if (!authHeader.startsWith('Bearer ')) {
    res.status(401).json({ error: 'Missing Firebase ID token.' });
    return;
  }
  const idToken = authHeader.slice(7).trim();
  if (!idToken) {
    res.status(401).json({ error: 'Empty Firebase ID token.' });
    return;
  }

  const app = getAdminApp();
  let decoded;
  try {
    decoded = await getAuth(app).verifyIdToken(idToken);
  } catch {
    res.status(401).json({ error: 'Invalid or expired Firebase ID token.' });
    return;
  }

  if (!isVerifiedAdmin(decoded)) {
    res.status(403).json({ error: 'Admin privileges required.' });
    return;
  }

  const bodyPayload = req.body && typeof req.body === 'object' ? req.body : {};
  const title = typeof bodyPayload.title === 'string' ? bodyPayload.title.trim() : '';
  const message = typeof bodyPayload.body === 'string' ? bodyPayload.body.trim() : '';
  const targetType = bodyPayload.targetType === 'user' ? 'user' : 'all';
  const targetUid = typeof bodyPayload.targetUid === 'string' ? bodyPayload.targetUid.trim() : '';
  const customDbUrl = typeof bodyPayload.databaseURL === 'string' ? bodyPayload.databaseURL.trim() : '';
  const normalizedLink = normalizeOptionalLink(bodyPayload.link || '');

  if (!title || title.length > 120) {
    res.status(400).json({ error: 'Title is required (max 120 chars).' });
    return;
  }
  if (!message || message.length > 500) {
    res.status(400).json({ error: 'Message body is required (max 500 chars).' });
    return;
  }
  if (normalizedLink === null) {
    res.status(400).json({ error: 'Optional link must start with https:// or /.' });
    return;
  }
  if (targetType === 'user' && (!targetUid || !/^[a-zA-Z0-9_:-]{1,128}$/.test(targetUid))) {
    res.status(400).json({ error: 'Valid targetUid is required for single-user notifications.' });
    return;
  }

  const resolvedDbUrl =
    /^https:\/\/[a-z0-9.-]+\.(firebaseio\.com|firebasedatabase\.app)$/i.test(customDbUrl)
      ? customDbUrl
      : process.env.FIREBASE_DATABASE_URL || undefined;
  const rtdb = resolvedDbUrl ? getDatabase(app, resolvedDbUrl) : getDatabase(app);

  let targets = [];
  if (targetType === 'user') {
    const snap = await rtdb.ref(`apkDevices/${targetUid}`).get();
    const record = snap.val();
    if (
      record &&
      record.platform === 'android_apk' &&
      record.packageName === ANDROID_PACKAGE &&
      record.enabled !== false &&
      typeof record.fcmToken === 'string' &&
      record.fcmToken.length >= 20
    ) {
      targets.push({ uid: targetUid, token: record.fcmToken, displayName: record.displayName || targetUid });
    }
  } else {
    const snap = await rtdb.ref('apkDevices').get();
    const allDevices = snap.val() || {};
    for (const [uidKey, record] of Object.entries(allDevices)) {
      if (
        record &&
        record.platform === 'android_apk' &&
        record.packageName === ANDROID_PACKAGE &&
        record.enabled !== false &&
        typeof record.fcmToken === 'string' &&
        record.fcmToken.length >= 20
      ) {
        targets.push({ uid: uidKey, token: record.fcmToken, displayName: record.displayName || uidKey });
      }
    }
  }

  const dedupedByToken = new Map();
  for (const t of targets) {
    if (!dedupedByToken.has(t.token)) {
      dedupedByToken.set(t.token, t);
    }
  }
  targets = Array.from(dedupedByToken.values());

  const logRef = rtdb.ref('notificationLogs').push();
  if (targets.length === 0) {
    const emptyLog = {
      id: logRef.key,
      title,
      body: message,
      link: normalizedLink,
      targetType,
      targetUid: targetType === 'user' ? targetUid : '',
      targetPlatform: 'android_apk',
      adminUid: decoded.uid,
      adminEmail: decoded.email || '',
      totalTargeted: 0,
      successCount: 0,
      failureCount: 0,
      status: 'no_targets',
      createdAt: ServerValue.TIMESTAMP,
    };
    await logRef.set(emptyLog);
    res.status(200).json({ ok: false, status: 'no_targets', totalTargeted: 0, successCount: 0, failureCount: 0, logId: logRef.key });
    return;
  }

  const messaging = getMessaging(app);
  let successCount = 0;
  let failureCount = 0;
  const staleUids = [];

  for (let i = 0; i < targets.length; i += 500) {
    const batch = targets.slice(i, i + 500);
    const multicastMsg = {
      tokens: batch.map(item => item.token),
      notification: {
        title,
        body: message,
      },
      data: {
        title,
        body: message,
        link: normalizedLink,
        targetPlatform: 'android_apk',
        logId: logRef.key,
      },
      android: {
        priority: 'high',
        notification: {
          channelId: ANDROID_CHANNEL_ID,
          sound: 'default',
          clickAction: 'ZUNVORA_NOTIFICATION_CLICK',
        },
      },
    };

    const batchRes = await messaging.sendEachForMulticast(multicastMsg);
    successCount += batchRes.successCount;
    failureCount += batchRes.failureCount;

    batchRes.responses.forEach((resp, idx) => {
      if (!resp.success && resp.error) {
        const code = resp.error.code || '';
        if (
          code === 'messaging/registration-token-not-registered' ||
          code === 'messaging/invalid-registration-token'
        ) {
          staleUids.push(batch[idx].uid);
        }
      }
    });
  }

  if (staleUids.length > 0) {
    const updates = {};
    for (const staleUid of staleUids) {
      updates[`apkDevices/${staleUid}/enabled`] = false;
    }
    await rtdb.ref().update(updates);
  }

  const finalStatus =
    successCount > 0 && failureCount === 0
      ? 'sent'
      : successCount > 0
      ? 'partial'
      : 'failed';

  const logEntry = {
    id: logRef.key,
    title,
    body: message,
    link: normalizedLink,
    targetType,
    targetUid: targetType === 'user' ? targetUid : '',
    targetPlatform: 'android_apk',
    adminUid: decoded.uid,
    adminEmail: decoded.email || '',
    totalTargeted: targets.length,
    successCount,
    failureCount,
    status: finalStatus,
    createdAt: ServerValue.TIMESTAMP,
  };
  await logRef.set(logEntry);

  res.status(200).json({
    ok: successCount > 0,
    status: finalStatus,
    totalTargeted: targets.length,
    successCount,
    failureCount,
    logId: logRef.key,
  });
});
