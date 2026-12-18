#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

if ! command -v java >/dev/null 2>&1; then
  echo "Java is missing. Use a Java 21 GitHub Codespace." >&2
  exit 1
fi
JAVA_MAJOR="$(java -version 2>&1 | sed -n '1s/.*version "\([0-9]*\).*/\1/p')"
if [[ -z "$JAVA_MAJOR" || "$JAVA_MAJOR" -lt 17 ]]; then
  echo "Java 17+ is required; Java 21 is recommended." >&2
  exit 1
fi

chmod +x ./gradlew
./scripts/ensure-debug-keystore.sh
./gradlew --no-daemon testDebugUnitTest
./gradlew --no-daemon assembleDebug

echo
echo "Build complete. Debug APK: app/build/outputs/apk/debug/app-debug.apk"
