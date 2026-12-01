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

const royaltySrc = path.join(root, 'assets', 'royalty.mp3');
if (fs.existsSync(royaltySrc)) {
  const distAssetsDir = path.join(distDir, 'assets');
  fs.mkdirSync(distAssetsDir, { recursive: true });
  fs.copyFileSync(royaltySrc, path.join(distAssetsDir, 'royalty.mp3'));
}

const iconsSrcDir = path.join(root, 'assets', 'icons');
if (fs.existsSync(iconsSrcDir)) {
  const distIconsDir = path.join(distDir, 'assets', 'icons');
  fs.mkdirSync(distIconsDir, { recursive: true });
  for (const file of fs.readdirSync(iconsSrcDir)) {
    if (file.endsWith('.jpg') || file.endsWith('.png') || file.endsWith('.webp')) {
      fs.copyFileSync(path.join(iconsSrcDir, file), path.join(distIconsDir, file));
    }
  }
}

console.log('Built XO ONLINE static files into dist/');
