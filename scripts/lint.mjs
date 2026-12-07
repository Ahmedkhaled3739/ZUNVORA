import { execFileSync } from 'node:child_process';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';

JSON.parse(fs.readFileSync('database.rules.json', 'utf8'));
JSON.parse(fs.readFileSync('metadata.json', 'utf8'));
JSON.parse(fs.readFileSync('package.json', 'utf8'));

const tmpDir = fs.mkdtempSync(path.join(os.tmpdir(), 'xo-lint-'));

try {
  const indexHtml = fs.readFileSync('index.html', 'utf8');
  const m1 = indexHtml.match(/<script type="module">([\s\S]*?)<\/script>/);
  if (!m1) throw new Error('Missing module script in index.html');
  const indexScript = path.join(tmpDir, 'index.mjs');
  fs.writeFileSync(indexScript, m1[1]);
  execFileSync(process.execPath, ['--check', indexScript], { stdio: 'inherit' });

  const dlHtml = fs.readFileSync('download-apk.html', 'utf8');
  const m2 = dlHtml.match(/<script>([\s\S]*?)<\/script>/);
  if (!m2) throw new Error('Missing script in download-apk.html');
  const dlScript = path.join(tmpDir, 'download-apk.js');
  fs.writeFileSync(dlScript, m2[1]);
  execFileSync(process.execPath, ['--check', dlScript], { stdio: 'inherit' });

  JSON.parse(fs.readFileSync('manifest.webmanifest', 'utf8'));

  const apkAuthHtml = fs.readFileSync('apk-auth.html', 'utf8');
  const m3 = apkAuthHtml.match(/<script type="module">([\s\S]*?)<\/script>/);
  if (!m3) throw new Error('Missing module script in apk-auth.html');
  const apkAuthScript = path.join(tmpDir, 'apk-auth.mjs');
  fs.writeFileSync(apkAuthScript, m3[1]);
  execFileSync(process.execPath, ['--check', apkAuthScript], { stdio: 'inherit' });

  const privacyHtml = fs.readFileSync('privacy.html', 'utf8');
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
  if (!fs.existsSync('404.html') || !fs.existsSync('_headers')) {
    throw new Error('Missing 404.html or _headers for Cloudflare Pages routing.');
  }

  execFileSync(process.execPath, ['--check', 'sw.js'], { stdio: 'inherit' });
  execFileSync(process.execPath, ['--check', 'server.mjs'], { stdio: 'inherit' });
  console.log('Lint passed: JSON, manifest, sw.js, SEO files, HTML scripts, and server.mjs are valid.');
} finally {
  fs.rmSync(tmpDir, { recursive: true, force: true });
}
