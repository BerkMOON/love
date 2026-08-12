#!/usr/bin/env bash
# Placeholder: production deployment script (manual release APK / bundle for v1).
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
./gradlew assembleRelease
echo "Release APK: $ROOT/app/build/outputs/apk/release/app-release-unsigned.apk"
echo "Sign and upload manually until store pipeline is configured."
