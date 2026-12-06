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

  execFileSync(process.execPath, ['--check', 'sw.js'], { stdio: 'inherit' });
  execFileSync(process.execPath, ['--check', 'server.mjs'], { stdio: 'inherit' });
  console.log('Lint passed: JSON, manifest, sw.js, HTML scripts, and server.mjs are valid.');
} finally {
  fs.rmSync(tmpDir, { recursive: true, force: true });
}
