#!/usr/bin/env bash
# Compiles the fixes and runs their tests with assertions enabled.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
BUILD="$(mktemp -d)"
trap 'rm -rf "$BUILD"' EXIT

javac --release 8 -nowarn -cp "$ROOT/jpmaze" -d "$BUILD" "$ROOT/restore/JPmazeFix.java" "$ROOT/restore/JPmazeFixTest.java"
java -ea -cp "$ROOT/jpmaze:$BUILD" JPmazeFixTest
