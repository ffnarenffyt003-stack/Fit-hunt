#!/usr/bin/env bash
# Lightweight Gradle launcher for GitHub Codespaces when the Gradle Wrapper JAR
# was not included in the source archive. It downloads the pinned Gradle distro.
set -euo pipefail

GRADLE_VERSION="9.3.1"
GRADLE_USER_HOME="${GRADLE_USER_HOME:-$HOME/.gradle}"
DIST_DIR="$GRADLE_USER_HOME/codespaces-dists/gradle-$GRADLE_VERSION"
GRADLE_BIN="$DIST_DIR/gradle-$GRADLE_VERSION/bin/gradle"

if [[ ! -x "$GRADLE_BIN" ]]; then
  mkdir -p "$DIST_DIR"
  ARCHIVE="$DIST_DIR/gradle-$GRADLE_VERSION-bin.zip"
  if [[ ! -f "$ARCHIVE" ]]; then
    echo "Downloading Gradle $GRADLE_VERSION..."
    if command -v curl >/dev/null 2>&1; then
      curl --fail --location --retry 3 --output "$ARCHIVE" "https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip"
    elif command -v wget >/dev/null 2>&1; then
      wget -O "$ARCHIVE" "https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip"
    else
      echo "Install curl or wget, then rerun ./gradlew" >&2
      exit 1
    fi
  fi
  command -v unzip >/dev/null 2>&1 || { echo "Please install unzip and rerun ./gradlew" >&2; exit 1; }
  unzip -q -o "$ARCHIVE" -d "$DIST_DIR"
fi
exec "$GRADLE_BIN" "$@"
