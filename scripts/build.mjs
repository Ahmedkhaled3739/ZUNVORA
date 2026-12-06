import fs from 'node:fs';
import path from 'node:path';

const root = process.cwd();
const distDir = path.join(root, 'dist');
const MAX_CF_PAGES_FILE_BYTES = 25 * 1024 * 1024;

fs.rmSync(distDir, { recursive: true, force: true });
fs.mkdirSync(distDir, { recursive: true });

for (const file of ['index.html', 'download-apk.html', 'server.mjs']) {
  const src = path.join(root, file);
  if (!fs.existsSync(src)) {
    throw new Error(`Missing required file: ${file}`);
  }
  fs.copyFileSync(src, path.join(distDir, file));
}

const fbConfigSrc = path.join(root, 'firebase-applet-config.json');
if (fs.existsSync(fbConfigSrc)) {
  fs.copyFileSync(fbConfigSrc, path.join(distDir, 'firebase-applet-config.json'));
}

const distAssetsDir = path.join(distDir, 'assets');
fs.mkdirSync(distAssetsDir, { recursive: true });

for (const assetFile of ['royalty.mp3', 'catalog-idev.json']) {
  const src = path.join(root, 'assets', assetFile);
  if (fs.existsSync(src)) {
    fs.copyFileSync(src, path.join(distAssetsDir, assetFile));
  }
}

const iconsSrcDir = path.join(root, 'assets', 'icons');
if (fs.existsSync(iconsSrcDir)) {
  const distIconsDir = path.join(distAssetsDir, 'icons');
  fs.mkdirSync(distIconsDir, { recursive: true });
  for (const file of fs.readdirSync(iconsSrcDir)) {
    if (/\.(jpg|png|webp|svg)$/i.test(file)) {
      fs.copyFileSync(path.join(iconsSrcDir, file), path.join(distIconsDir, file));
    }
  }
}

function assertFileSizesUnderLimit(dir) {
  for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
    const fullPath = path.join(dir, entry.name);
    if (entry.isDirectory()) {
      assertFileSizesUnderLimit(fullPath);
    } else if (entry.isFile()) {
      const { size } = fs.statSync(fullPath);
      if (size > MAX_CF_PAGES_FILE_BYTES) {
        const mb = (size / (1024 * 1024)).toFixed(2);
        throw new Error(`File exceeds Cloudflare Pages 25 MiB limit (${mb} MiB): ${path.relative(root, fullPath)}`);
      }
    }
  }
}

assertFileSizesUnderLimit(distDir);

const androidWwwDir = path.join(root, 'app', 'src', 'main', 'assets', 'www');
if (fs.existsSync(path.join(root, 'app', 'src', 'main'))) {
  fs.rmSync(androidWwwDir, { recursive: true, force: true });
  fs.mkdirSync(androidWwwDir, { recursive: true });
  for (const file of ['index.html', 'download-apk.html', 'firebase-applet-config.json']) {
    const src = path.join(distDir, file);
    if (fs.existsSync(src)) {
      fs.copyFileSync(src, path.join(androidWwwDir, file));
    }
  }
  const androidAssetsDir = path.join(androidWwwDir, 'assets');
  fs.mkdirSync(androidAssetsDir, { recursive: true });
  for (const assetFile of ['royalty.mp3', 'catalog-idev.json']) {
    const src = path.join(distAssetsDir, assetFile);
    if (fs.existsSync(src)) {
      fs.copyFileSync(src, path.join(androidAssetsDir, assetFile));
    }
  }
  const distIconsDir = path.join(distAssetsDir, 'icons');
  if (fs.existsSync(distIconsDir)) {
    const androidIconsDir = path.join(androidAssetsDir, 'icons');
    fs.mkdirSync(androidIconsDir, { recursive: true });
    for (const file of fs.readdirSync(distIconsDir)) {
      fs.copyFileSync(path.join(distIconsDir, file), path.join(androidIconsDir, file));
    }
  }
}

console.log('Built ZUNVORA static files into dist/ and synced app/src/main/assets/www/');
