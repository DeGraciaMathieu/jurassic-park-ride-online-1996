#!/usr/bin/env bash
# Builds the applet JARs: the original classes plus the fixes from restore/.
# CheerpJ only runs applets packaged as a JAR, and the Applet API targets Java 8.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
BUILD="$(mktemp -d)"
trap 'rm -rf "$BUILD"' EXIT

javac --release 8 -nowarn -cp "$ROOT/jpmaze" -d "$BUILD/jpmaze" "$ROOT/restore/JPmazeFix.java"
javac --release 8 -nowarn -cp "$ROOT" -d "$BUILD/jpopen" "$ROOT/restore/jpopenFix.java"

cd "$ROOT/jpmaze"
jar cf JPmaze.jar JPmaze.class Objrooms.class posdect.class raptor.class audio.class AudioLoop.class \
    -C "$BUILD/jpmaze" .

cd "$ROOT"
jar cf jpopen.jar jpopen.class -C "$BUILD/jpopen" .
jar cf JPlogo.jar JPlogo.class
