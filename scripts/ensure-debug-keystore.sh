#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
if [[ ! -f debug.keystore ]]; then
  command -v keytool >/dev/null 2>&1 || { echo "keytool is required to create the local debug signing key." >&2; exit 1; }
  keytool -genkeypair -v \
    -keystore debug.keystore \
    -storepass android \
    -alias androiddebugkey \
    -keypass android \
    -keyalg RSA \
    -keysize 2048 \
    -validity 10000 \
    -dname "CN=Android Debug,O=Android,C=US" \
    >/dev/null 2>&1
  echo "Created a local debug.keystore (ignored by Git)."
fi
