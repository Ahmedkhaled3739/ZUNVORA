import { execFileSync } from 'node:child_process';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';

const dbRules = JSON.parse(fs.readFileSync('database.rules.json', 'utf8'));
if (!dbRules?.rules?.rooms || !dbRules?.rules?.apkDevices || !dbRules?.rules?.notificationLogs) {
  throw new Error('database.rules.json must define rooms, apkDevices, and notificationLogs rules.');
}
JSON.parse(fs.readFileSync('firebase.json', 'utf8'));
JSON.parse(fs.readFileSync('metadata.json', 'utf8'));
JSON.parse(fs.readFileSync('package.json', 'utf8'));

const tmpDir = fs.mkdtempSync(path.join(os.tmpdir(), 'xo-lint-'));

try {
  const indexHtml = fs.readFileSync('index.html', 'utf8');
  if (indexHtml.includes('langToggleBtn')) {
    throw new Error('langToggleBtn must remain removed from the main header (moved to side drawer).');
  }
  if (indexHtml.includes('promo-video.html') || indexHtml.includes('promoVideoSection')) {
    throw new Error('promo-video UI references must remain removed from index.html.');
  }
  if (!indexHtml.includes('drawerLangArBtn') || !indexHtml.includes('drawerLangEnBtn')) {
    throw new Error('Side drawer language switcher controls are missing in index.html.');
  }
  if (!indexHtml.includes('adminNotifyBackdrop')) {
    throw new Error('Admin Android APK notification modal is missing in index.html.');
  }
  const m1 = indexHtml.match(/<script type="module">([\s\S]*?)<\/script>/);
  if (!m1) throw new Error('Missing module script in index.html');
  const indexScript = path.join(tmpDir, 'index.mjs');
  fs.writeFileSync(indexScript, m1[1]);
  execFileSync(process.execPath, ['--check', indexScript], { stdio: 'inherit' });

  const dlHtml = fs.readFileSync('download-apk.html', 'utf8');
  if (dlHtml.includes('promo-video.html')) {
    throw new Error('promo-video.html link must be removed from download-apk.html.');
  }
  const m2 = dlHtml.match(/<script>([\s\S]*?)<\/script>/);
  if (!m2) throw new Error('Missing script in download-apk.html');
  const dlScript = path.join(tmpDir, 'download-apk.js');
  fs.writeFileSync(dlScript, m2[1]);
  execFileSync(process.execPath, ['--check', dlScript], { stdio: 'inherit' });

  const iosHtml = fs.readFileSync('download-ios.html', 'utf8');
  if (iosHtml.includes('promo-video.html')) {
    throw new Error('promo-video.html link must be removed from download-ios.html.');
  }

  JSON.parse(fs.readFileSync('manifest.webmanifest', 'utf8'));

  const apkAuthHtml = fs.readFileSync('apk-auth.html', 'utf8');
  const m3 = apkAuthHtml.match(/<script type="module">([\s\S]*?)<\/script>/);
  if (!m3) throw new Error('Missing module script in apk-auth.html');
  const apkAuthScript = path.join(tmpDir, 'apk-auth.mjs');
  fs.writeFileSync(apkAuthScript, m3[1]);
  execFileSync(process.execPath, ['--check', apkAuthScript], { stdio: 'inherit' });

  const privacyHtml = fs.readFileSync('privacy.html', 'utf8');
  if (privacyHtml.includes('promo-video.html')) {
    throw new Error('promo-video.html link must be removed from privacy.html.');
  }
  if (!privacyHtml.includes('#privacy-policy') || !privacyHtml.includes('#terms-of-service')) {
    throw new Error('privacy.html must contain both Privacy Policy and Terms of Service sections.');
  }
  const m4 = privacyHtml.match(/<script>([\s\S]*?)<\/script>/);
  if (!m4) throw new Error('Missing script in privacy.html');
  const privacyScript = path.join(tmpDir, 'privacy.js');
  fs.writeFileSync(privacyScript, m4[1]);
  execFileSync(process.execPath, ['--check', privacyScript], { stdio: 'inherit' });

  const promoHtml = fs.readFileSync('promo-video.html', 'utf8');
  const m5 = promoHtml.match(/<script>([\s\S]*?)<\/script>/);
  if (!m5) throw new Error('Missing script in promo-video.html');
  const promoScript = path.join(tmpDir, 'promo-video.js');
  fs.writeFileSync(promoScript, m5[1]);
  execFileSync(process.execPath, ['--check', promoScript], { stdio: 'inherit' });

  const gscContent = fs.readFileSync('google9ebdb517060b08b4.html', 'utf8');
  if (gscContent !== 'google-site-verification: google9ebdb517060b08b4.html') {
    throw new Error('google9ebdb517060b08b4.html content must remain exact.');
  }
  const sitemapXml = fs.readFileSync('sitemap.xml', 'utf8');
  const expectedLocs = [
    'https://zunvora.pages.dev/',
    'https://zunvora.pages.dev/promo-video.html',
    'https://zunvora.pages.dev/download-apk.html',
    'https://zunvora.pages.dev/download-ios.html',
    'https://zunvora.pages.dev/privacy.html',
  ];
  for (const loc of expectedLocs) {
    if (!sitemapXml.includes(`<loc>${loc}</loc>`)) {
      throw new Error(`sitemap.xml missing required URL: ${loc}`);
    }
  }
  if (!sitemapXml.startsWith('<?xml version="1.0" encoding="UTF-8"?>') || !sitemapXml.includes('<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">')) {
    throw new Error('sitemap.xml must have valid XML header and urlset declaration.');
  }
  const robotsTxt = fs.readFileSync('robots.txt', 'utf8');
  if (!robotsTxt.includes('User-agent: *') || !robotsTxt.includes('Allow: /') || !robotsTxt.includes('Sitemap: https://zunvora.pages.dev/sitemap.xml')) {
    throw new Error('robots.txt must allow crawling and reference official sitemap.xml.');
  }
  if (!fs.existsSync('404.html') || !fs.existsSync('_headers') || !fs.existsSync('_redirects')) {
    throw new Error('Missing 404.html, _headers, or _redirects for Cloudflare Pages routing.');
  }

  execFileSync(process.execPath, ['--check', 'functions/index.js'], { stdio: 'inherit' });
  execFileSync(process.execPath, ['--check', 'sw.js'], { stdio: 'inherit' });
  execFileSync(process.execPath, ['--check', 'server.mjs'], { stdio: 'inherit' });
  console.log('Lint passed: JSON, Firebase rules, Cloud Functions syntax, manifest, sw.js, SEO files, HTML scripts, and server.mjs are valid.');
} finally {
  fs.rmSync(tmpDir, { recursive: true, force: true });
}
