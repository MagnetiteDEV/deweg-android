#!/usr/bin/env bash
# DEweg Android build without Gradle: aapt2 + javac + d8 + zipalign + apksigner.
# Needs: JDK 17 and an Android SDK with platforms;android-34 and build-tools;34.0.0.
# SDK lookup: $ANDROID_SDK_ROOT, $ANDROID_HOME, then ../toolchain/sdk (local dev layout).
set -euo pipefail
cd "$(dirname "$0")"

SDK="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-}}"
if [ -z "$SDK" ] || [ ! -d "$SDK/platforms/android-34" ]; then
  if [ -d "../toolchain/sdk/platforms/android-34" ]; then SDK="../toolchain/sdk"; fi
fi
if [ -z "$SDK" ] || [ ! -d "$SDK/platforms/android-34" ]; then
  echo "Android SDK with platforms;android-34 not found. Set ANDROID_SDK_ROOT." >&2; exit 1
fi
BT="$SDK/build-tools/34.0.0"
ANDROID_JAR="$SDK/platforms/android-34/android.jar"
JAVA="${JAVA_HOME:+$JAVA_HOME/bin/}java"
[ -n "${JAVA_HOME:-}" ] && export PATH="$JAVA_HOME/bin:$PATH"
JAVAC="${JAVA_HOME:+$JAVA_HOME/bin/}javac"
KEYTOOL="${JAVA_HOME:+$JAVA_HOME/bin/}keytool"

OUT=build
rm -rf "$OUT"
mkdir -p "$OUT/gen" "$OUT/classes" "$OUT/dex"

echo "== aapt2 compile =="
"$BT/aapt2" compile --dir app/src/main/res -o "$OUT/res.zip"

echo "== aapt2 link =="
"$BT/aapt2" link -o "$OUT/app-unsigned.apk" \
  -I "$ANDROID_JAR" \
  --manifest app/src/main/AndroidManifest.xml \
  "$OUT/res.zip" \
  -A app/src/main/assets \
  --java "$OUT/gen" \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 3 --version-name 1.2

echo "== javac =="
find app/src/main/java "$OUT/gen" -name '*.java' > "$OUT/sources.txt"
"$JAVAC" -encoding UTF-8 -source 8 -target 8 -cp "$ANDROID_JAR" -d "$OUT/classes" @"$OUT/sources.txt"

echo "== d8 =="
"$JAVA" -Xmx512m -cp "$BT/lib/d8.jar" com.android.tools.r8.D8 \
  --lib "$ANDROID_JAR" --min-api 26 --output "$OUT/dex" \
  $(find "$OUT/classes" -name '*.class')

echo "== package =="
python3 - "$OUT/app-unsigned.apk" "$OUT/dex/classes.dex" <<'PY'
import sys, zipfile
apk, dex = sys.argv[1], sys.argv[2]
with zipfile.ZipFile(apk, 'a', zipfile.ZIP_DEFLATED) as z:
    z.write(dex, 'classes.dex')
PY

echo "== zipalign + sign =="
"$BT/zipalign" -f 4 "$OUT/app-unsigned.apk" "$OUT/app-aligned.apk"
if [ ! -f deweg-debug.keystore ]; then
  "$KEYTOOL" -genkeypair -keystore deweg-debug.keystore -storepass android -keypass android \
    -alias deweg -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=DEweg Debug, O=DEweg, C=DE" >/dev/null 2>&1
fi
"$BT/apksigner" sign --ks deweg-debug.keystore --ks-pass pass:android --key-pass pass:android \
  --out "$OUT/deweg-android-v1.2.apk" "$OUT/app-aligned.apk"
"$BT/apksigner" verify "$OUT/deweg-android-v1.2.apk"
echo "APK: $OUT/deweg-android-v1.2.apk"
