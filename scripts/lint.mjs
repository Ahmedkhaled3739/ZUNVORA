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

  execFileSync(process.execPath, ['--check', 'server.mjs'], { stdio: 'inherit' });
  console.log('Lint passed: JSON, HTML scripts, and server.mjs are valid.');
} finally {
  fs.rmSync(tmpDir, { recursive: true, force: true });
}
