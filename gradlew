#!/bin/sh

# Lightweight bootstrap: pin and verify Gradle before extracting it.
set -eu
GRADLE_VERSION=8.11.1
GRADLE_SHA256=f397b287023acdba1e9f6fc5ea72d22dd63669d59ed4a289a29b1a76eee151c6
PARENT_DIR="$HOME/.gradle/manual-wrapper"
BASE_DIR="$PARENT_DIR/gradle-$GRADLE_VERSION"
if [ ! -x "$BASE_DIR/bin/gradle" ]; then
  TMP_DIR="$(mktemp -d "${RUNNER_TEMP:-${TMPDIR:-/tmp}}/randomizer-gradle.XXXXXX")"
  trap 'rm -rf "$TMP_DIR"' EXIT
  curl -fsSL "https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip" -o "$TMP_DIR/gradle.zip"
  if command -v sha256sum >/dev/null 2>&1; then
    printf '%s  %s\n' "$GRADLE_SHA256" "$TMP_DIR/gradle.zip" | sha256sum -c -
  else
    printf '%s  %s\n' "$GRADLE_SHA256" "$TMP_DIR/gradle.zip" | shasum -a 256 -c -
  fi
  mkdir -p "$PARENT_DIR"
  unzip -q "$TMP_DIR/gradle.zip" -d "$TMP_DIR"
  mv "$TMP_DIR/gradle-$GRADLE_VERSION" "$BASE_DIR"
  rm -rf "$TMP_DIR"
  trap - EXIT
fi
exec "$BASE_DIR/bin/gradle" "$@"
