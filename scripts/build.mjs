import fs from 'node:fs';
import path from 'node:path';

const root = process.cwd();
const distDir = path.join(root, 'dist');

fs.mkdirSync(distDir, { recursive: true });

for (const file of ['index.html', 'download-apk.html']) {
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

const promoSrcDir = path.join(root, 'assets', 'promo');
if (fs.existsSync(promoSrcDir)) {
  const distPromoDir = path.join(distAssetsDir, 'promo');
  fs.mkdirSync(distPromoDir, { recursive: true });
  for (const file of fs.readdirSync(promoSrcDir)) {
    if (/^[^_].*\.(mp4|png|jpg|webp|svg)$/i.test(file)) {
      fs.copyFileSync(path.join(promoSrcDir, file), path.join(distPromoDir, file));
    }
  }
}

console.log('Built ZUNVORA static files into dist/');
