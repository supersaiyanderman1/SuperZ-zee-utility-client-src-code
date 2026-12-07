#!/usr/bin/env bash
# Builds the OpenMio 1.21.1 combat bridge. Reflection-only: no Minecraft or
# OpenMio classes are needed on the compile classpath, so this works offline.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
LOADER="$(find "$HOME/.gradle/caches/modules-2/files-2.1/net.fabricmc/fabric-loader" -name 'fabric-loader-*.jar' ! -name '*-sources.jar' | sort | tail -1)"
OUT="$ROOT/bridge/openmio/build"

rm -rf "$OUT"
mkdir -p "$OUT/classes" "$OUT/libs"
javac -encoding UTF-8 -source 21 -target 21 -cp "$LOADER" \
      -d "$OUT/classes" "$ROOT/bridge/openmio/src/dev/superz/openmio/OpenMioCombatBridge.java"
cp "$ROOT/bridge/openmio/resources/fabric.mod.json" "$OUT/classes/fabric.mod.json"
jar --create --file "$OUT/libs/SuperZ-OpenMio-Combat-0.5.0.jar" -C "$OUT/classes" .
echo "Built $OUT/libs/SuperZ-OpenMio-Combat-0.5.0.jar"
