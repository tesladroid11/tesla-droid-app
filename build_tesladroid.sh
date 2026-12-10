#!/usr/bin/env bash
# macOS/Linux port of build_tesladroid.ps1
set -euo pipefail

TASK="${1:-assembleDebug}"
PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

# Gradle needs JDK 17+
if [ -z "${JAVA_HOME:-}" ] || ! "$JAVA_HOME/bin/java" -version 2>&1 | grep -qE '"(1[7-9]|[2-9][0-9])'; then
  if [ -x /usr/libexec/java_home ]; then
    JAVA_HOME="$(/usr/libexec/java_home -v 17+ 2>/dev/null || /usr/libexec/java_home -v 17)"
    export JAVA_HOME
  fi
fi

if [ -n "${ANDROID_HOME:-}" ]; then
  SDK_ROOT="$ANDROID_HOME"
elif [ -n "${ANDROID_SDK_ROOT:-}" ]; then
  SDK_ROOT="$ANDROID_SDK_ROOT"
elif [ -d "$HOME/Android/Sdk" ]; then
  SDK_ROOT="$HOME/Android/Sdk"
else
  SDK_ROOT="$HOME/Library/Android/sdk"
fi
export ANDROID_HOME="$SDK_ROOT"

echo "Building TeslaDroid ($TASK)..."
cd "$PROJECT_DIR"
sh ./gradlew "$TASK"

OUT_DIR="$PROJECT_DIR/app/build/outputs/apk/debug"
BUILT_APK="$OUT_DIR/app-debug.apk"
ALIGNED="$OUT_DIR/TeslaDroid_aligned.apk"
DEST="$OUT_DIR/TeslaDroid_aligned_signed.apk"
CLASSES_DEX="$PROJECT_DIR/classes10.dex"
INJECTOR="$PROJECT_DIR/tools_inject_engine.py"
KS="${TESLADROID_DEBUG_KS:-$HOME/.android/debug.keystore}"
if [ ! -f "$KS" ] && command -v keytool >/dev/null 2>&1; then
  mkdir -p "$(dirname "$KS")"
  keytool -genkeypair -v -keystore "$KS" -storepass android -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US" >/dev/null 2>&1
fi

[ -f "$BUILT_APK" ] || { echo "No APK produced at $BUILT_APK"; exit 0; }

BUILD_TOOLS=""
if [ -d "$SDK_ROOT/build-tools" ]; then
  BUILD_TOOLS="$(ls -d "$SDK_ROOT"/build-tools/*/ | sort -V | tail -1)"
  BUILD_TOOLS="${BUILD_TOOLS%/}"
fi

if [ -f "$CLASSES_DEX" ] && [ -f "$INJECTOR" ]; then
  echo "Injecting native backend engine into APK as classes2.dex..."
  python3 "$INJECTOR" "$BUILT_APK" "$CLASSES_DEX"
fi

if [ -n "$BUILD_TOOLS" ] && [ -x "$BUILD_TOOLS/zipalign" ] && [ -f "$KS" ]; then
  rm -f "$ALIGNED" "$DEST"
  "$BUILD_TOOLS/zipalign" -p -f 4 "$BUILT_APK" "$ALIGNED"
  "$BUILD_TOOLS/apksigner" sign --ks "$KS" --ks-pass pass:android --key-pass pass:android --out "$DEST" "$ALIGNED"
  rm -f "$ALIGNED"
  echo "Built, aligned and signed successfully: $DEST"
else
  cp -f "$BUILT_APK" "$DEST"
  echo "Copied APK to: $DEST"
fi
