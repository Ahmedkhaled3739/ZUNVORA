import fs from 'node:fs';
import path from 'node:path';

const root = process.cwd();
const distDir = path.join(root, 'dist');
const MAX_CF_PAGES_FILE_BYTES = 25 * 1024 * 1024;

fs.rmSync(distDir, { recursive: true, force: true });
fs.mkdirSync(distDir, { recursive: true });

for (const file of [
  'index.html',
  'download-apk.html',
  'download-ios.html',
  'privacy.html',
  'promo-video.html',
  'apk-auth.html',
  '404.html',
  'google9ebdb517060b08b4.html',
  'e8b4c7a9f2d14e6b8a3c5d7e9f1a2b4c.txt',
  'sitemap.xml',
  'robots.txt',
  '_headers',
  '_redirects',
  'manifest.webmanifest',
  'sw.js',
  'server.mjs',
]) {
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

for (const assetFile of ['royalty.mp3', 'zunvora-theme.mp3', 'catalog-idev.json', 'catalog-famobi.json', 'catalog-popular.json']) {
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

function copyDirRecursive(srcDir, destDir) {
  fs.mkdirSync(destDir, { recursive: true });
  for (const entry of fs.readdirSync(srcDir, { withFileTypes: true })) {
    if (entry.name.startsWith('.') && entry.name !== '.well-known') continue;
    const srcPath = path.join(srcDir, entry.name);
    const destPath = path.join(destDir, entry.name);
    if (entry.isDirectory()) {
      copyDirRecursive(srcPath, destPath);
    } else if (entry.isFile()) {
      fs.copyFileSync(srcPath, destPath);
    }
  }
}

const gamesSrcDir = path.join(root, 'games');
if (fs.existsSync(gamesSrcDir)) {
  copyDirRecursive(gamesSrcDir, path.join(distDir, 'games'));
}

// Keep APK bundled web assets lean (< 2.5 MB uncompressed)
// so the compiled APK remains under 25 MiB and can also be served directly from Cloudflare Pages.
const androidWwwDir = path.join(root, 'app', 'src', 'main', 'assets', 'www');
if (fs.existsSync(path.join(root, 'app', 'src', 'main'))) {
  fs.rmSync(androidWwwDir, { recursive: true, force: true });
  fs.mkdirSync(androidWwwDir, { recursive: true });
  for (const file of ['index.html', 'download-apk.html', 'download-ios.html', 'privacy.html', 'firebase-applet-config.json']) {
    const src = path.join(distDir, file);
    if (fs.existsSync(src)) {
      fs.copyFileSync(src, path.join(androidWwwDir, file));
    }
  }
  const androidAssetsDir = path.join(androidWwwDir, 'assets');
  fs.mkdirSync(androidAssetsDir, { recursive: true });
  for (const androidCatalog of ['zunvora-theme.mp3', 'catalog-popular.json']) {
    const catalogSrc = path.join(distAssetsDir, androidCatalog);
    if (fs.existsSync(catalogSrc)) {
      fs.copyFileSync(catalogSrc, path.join(androidAssetsDir, androidCatalog));
    }
  }
  const distIconsDir = path.join(distAssetsDir, 'icons');
  if (fs.existsSync(distIconsDir)) {
    const androidIconsDir = path.join(androidAssetsDir, 'icons');
    fs.mkdirSync(androidIconsDir, { recursive: true });
    for (const file of fs.readdirSync(distIconsDir)) {
      if (/\.(jpg|png|webp|svg)$/i.test(file)) {
        fs.copyFileSync(path.join(distIconsDir, file), path.join(androidIconsDir, file));
      }
    }
  }
}

// Keep /web static mirror synchronized for updated app files without touching SEO verification files.
const webMirrorDir = path.join(root, 'web');
if (fs.existsSync(webMirrorDir)) {
  for (const file of ['index.html', 'download-apk.html', 'download-ios.html', 'privacy.html', 'promo-video.html', 'apk-auth.html', 'e8b4c7a9f2d14e6b8a3c5d7e9f1a2b4c.txt', '_headers', 'manifest.webmanifest', 'sw.js']) {
    const src = path.join(distDir, file);
    if (fs.existsSync(src)) {
      fs.copyFileSync(src, path.join(webMirrorDir, file));
    }
  }
  if (fs.existsSync(gamesSrcDir)) {
    copyDirRecursive(gamesSrcDir, path.join(webMirrorDir, 'games'));
  }
}

// Bundle zunvora.apk into dist/ and web/ mirror if within Cloudflare Pages' 25 MiB file limit.
const apkCandidates = [
  path.join(root, 'APK_DOWNLOAD', 'zunvora.apk'),
];
const apkSrc = apkCandidates.find(candidate => fs.existsSync(candidate));
if (apkSrc) {
  const { size } = fs.statSync(apkSrc);
  if (size > 1048576 && size <= MAX_CF_PAGES_FILE_BYTES) {
    const distApkDir = path.join(distDir, 'APK_DOWNLOAD');
    fs.mkdirSync(distApkDir, { recursive: true });
    fs.copyFileSync(apkSrc, path.join(distApkDir, 'zunvora.apk'));
    fs.copyFileSync(apkSrc, path.join(distDir, 'zunvora.apk'));

    if (fs.existsSync(webMirrorDir)) {
      const webApkDir = path.join(webMirrorDir, 'APK_DOWNLOAD');
      fs.mkdirSync(webApkDir, { recursive: true });
      fs.copyFileSync(apkSrc, path.join(webApkDir, 'zunvora.apk'));
      fs.copyFileSync(apkSrc, path.join(webMirrorDir, 'zunvora.apk'));
    }
  }
}

// Copy iOS configuration profile to dist/IOS_DOWNLOAD/
const iosSrc = path.join(root, 'IOS_DOWNLOAD', 'ZUNVORA-iOS.mobileconfig');
if (fs.existsSync(iosSrc)) {
  const distIosDir = path.join(distDir, 'IOS_DOWNLOAD');
  fs.mkdirSync(distIosDir, { recursive: true });
  fs.copyFileSync(iosSrc, path.join(distIosDir, 'ZUNVORA-iOS.mobileconfig'));
}

// Copy promo videos (4K + 9:16 TikTok) to dist/PROMO_VIDEO/ if within Cloudflare Pages 25 MiB limit
const promoSrcDir = path.join(root, 'PROMO_VIDEO');
if (fs.existsSync(promoSrcDir)) {
  const distPromoDir = path.join(distDir, 'PROMO_VIDEO');
  for (const file of fs.readdirSync(promoSrcDir)) {
    if (!file.endsWith('.mp4')) continue;
    const srcPath = path.join(promoSrcDir, file);
    const { size } = fs.statSync(srcPath);
    if (size > 0 && size <= MAX_CF_PAGES_FILE_BYTES) {
      fs.mkdirSync(distPromoDir, { recursive: true });
      fs.copyFileSync(srcPath, path.join(distPromoDir, file));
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

console.log('Built ZUNVORA static files into dist/ and synced lean app/src/main/assets/www/');
