#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

echo "==> 1. Running Rust core unit tests..."
(cd "$ROOT_DIR/lastbite-core" && cargo test)

echo "==> 2. Checking Android targets & cargo-ndk..."
rustup target add aarch64-linux-android armv7-linux-androideabi
if ! command -v cargo-ndk >/dev/null 2>&1; then
  cargo install cargo-ndk
fi

echo "==> 3. Cross-compiling liblastbite_core.so for Android..."
(
  cd "$ROOT_DIR/lastbite-core"
  cargo ndk \
    -t arm64-v8a \
    -t armeabi-v7a \
    -o "$ROOT_DIR/android-app/app/src/main/jniLibs" \
    build --release
)

echo "==> 4. Building Android Release APK..."
(
  cd "$ROOT_DIR/android-app"
  if [ -f ./gradlew ]; then
    ./gradlew assembleRelease
  else
    gradle assembleRelease
  fi
)

echo "==> Done! APK output:"
ls -lh "$ROOT_DIR/android-app/app/build/outputs/apk/release/"*.apk
