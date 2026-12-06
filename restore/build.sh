#!/usr/bin/env bash
# Builds jpmaze/JPmaze.jar: the original classes, untouched, plus JPmazeFix.
# CheerpJ only runs applets packaged as a JAR, and the Applet API targets Java 8.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
BUILD="$(mktemp -d)"
trap 'rm -rf "$BUILD"' EXIT

javac --release 8 -nowarn -cp "$ROOT/jpmaze" -d "$BUILD" "$ROOT/restore/JPmazeFix.java"

cd "$ROOT/jpmaze"
jar cf JPmaze.jar JPmaze.class Objrooms.class posdect.class raptor.class audio.class AudioLoop.class \
    -C "$BUILD" JPmazeFix.class
