import fs from 'node:fs';
import path from 'node:path';

const INDEXNOW_KEY = 'e8b4c7a9f2d14e6b8a3c5d7e9f1a2b4c';
const SITE_HOST = 'zunvora.pages.dev';
const KEY_LOCATION = `https://${SITE_HOST}/${INDEXNOW_KEY}.txt`;
const ENDPOINTS = [
  'https://www.bing.com/indexnow',
  'https://api.indexnow.org/indexnow',
];

function extractUrlsFromSitemap(sitemapPath) {
  if (!fs.existsSync(sitemapPath)) {
    return [
      `https://${SITE_HOST}/`,
      `https://${SITE_HOST}/promo-video.html`,
      `https://${SITE_HOST}/download-apk.html`,
      `https://${SITE_HOST}/download-ios.html`,
      `https://${SITE_HOST}/privacy.html`,
    ];
  }
  const xml = fs.readFileSync(sitemapPath, 'utf8');
  const urls = [];
  for (const match of xml.matchAll(/<loc>(https?:\/\/[^<]+)<\/loc>/gi)) {
    urls.push(match[1].trim());
  }
  return urls;
}

async function submitIndexNow() {
  const keyFilePath = path.join(process.cwd(), `${INDEXNOW_KEY}.txt`);
  if (!fs.existsSync(keyFilePath) || fs.readFileSync(keyFilePath, 'utf8').trim() !== INDEXNOW_KEY) {
    throw new Error(`IndexNow key file missing or mismatched at ${keyFilePath}`);
  }

  const urlList = extractUrlsFromSitemap(path.join(process.cwd(), 'sitemap.xml'));
  const payload = {
    host: SITE_HOST,
    key: INDEXNOW_KEY,
    keyLocation: KEY_LOCATION,
    urlList,
  };

  for (const endpoint of ENDPOINTS) {
    try {
      const res = await fetch(endpoint, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json; charset=utf-8' },
        body: JSON.stringify(payload),
      });
      const text = await res.text().catch(() => '');
      console.log(`[IndexNow] ${endpoint} -> HTTP ${res.status}${text ? ` (${text.slice(0, 120)})` : ''}`);
    } catch (err) {
      console.warn(`[IndexNow] Failed contacting ${endpoint}: ${err.message}`);
    }
  }
}

submitIndexNow().catch(err => {
  console.error(err);
  process.exit(1);
});
