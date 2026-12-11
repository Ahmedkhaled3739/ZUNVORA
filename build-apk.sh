#!/usr/bin/env bash
set -euo pipefail

# سكربت بناء نسخة Release APK لتطبيق XO ONLINE
# يدعم التشغيل من جذر المستودع (مع مجلد android/) أو من داخل مجلد android مباشرة

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
if [ -f "$SCRIPT_DIR/android/settings.gradle.kts" ]; then
  ANDROID_DIR="$SCRIPT_DIR/android"
elif [ -f "$SCRIPT_DIR/settings.gradle.kts" ]; then
  ANDROID_DIR="$SCRIPT_DIR"
else
  echo "خطأ: لم يتم العثور على مشروع Android (settings.gradle.kts)."
  exit 1
fi

cd "$ANDROID_DIR"

# إنشاء مفتاح توقيع Release تلقائيًا إذا لم يتم تمرير متغيرات KEYSTORE_PATH
if [ -z "${KEYSTORE_PATH:-}" ] && [ ! -f "$ANDROID_DIR/my-upload-key.jks" ]; then
  if command -v keytool >/dev/null 2>&1; then
    echo "جارٍ إنشاء مفتاح توقيع Release محلي (my-upload-key.jks)..."
    export STORE_PASSWORD="${STORE_PASSWORD:-XoOnlineStore2026!}"
    export KEY_PASSWORD="${KEY_PASSWORD:-XoOnlineStore2026!}"
    keytool -genkeypair -v \
      -keystore "$ANDROID_DIR/my-upload-key.jks" \
      -alias upload \
      -keyalg RSA -keysize 2048 -validity 10000 \
      -storepass "$STORE_PASSWORD" \
      -keypass "$KEY_PASSWORD" \
      -dname "CN=XO ONLINE, OU=Mobile, O=XO ONLINE, L=Cairo, S=Cairo, C=EG"
  else
    echo "تحذير: keytool غير متوفر ولم يتم تحديد KEYSTORE_PATH."
  fi
fi

if [ -x "$ANDROID_DIR/gradlew" ]; then
  GRADLE_CMD="$ANDROID_DIR/gradlew"
elif command -v gradle >/dev/null 2>&1; then
  GRADLE_CMD="gradle"
else
  echo "خطأ: لم يتم العثور على gradlew أو gradle في النظام."
  exit 1
fi

echo "جارٍ تحديث أصول الويب داخل تطبيق Android..."
node scripts/build.mjs >/dev/null 2>&1 || true

echo "جارٍ بناء app-release.apk..."
"$GRADLE_CMD" assembleRelease --no-daemon

APK_PATH="$ANDROID_DIR/app/build/outputs/apk/release/app-release.apk"
if [ -f "$APK_PATH" ]; then
  mkdir -p "$ANDROID_DIR/APK_DOWNLOAD"
  cp "$APK_PATH" "$ANDROID_DIR/APK_DOWNLOAD/zunvora.apk"
  echo "تم بناء ملف APK بنجاح:"
  echo "$ANDROID_DIR/APK_DOWNLOAD/zunvora.apk"
else
  echo "لم يتم العثور على app-release.apk في المسار المتوقع."
  exit 1
fi
