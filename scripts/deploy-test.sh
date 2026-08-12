#!/usr/bin/env bash
# Placeholder: test deployment script (manual APK distribution for v1).
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
./gradlew assembleDebug
echo "Debug APK: $ROOT/app/build/outputs/apk/debug/app-debug.apk"
