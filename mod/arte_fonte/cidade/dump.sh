#!/bin/sh
# Exporta o traçado de Nosso Lar sem abrir o jogo: sh arte_fonte/cidade/dump.sh [pasta de saída]
set -e
export MSYS2_ARG_CONV_EXCL="*"
cd "$(dirname "$0")/../.."
OUT=${1:-build/previa_tracado}
JDK="C:/Program Files/Pylo/MCreator/jdk/bin"
G="${GRADLE_USER_HOME:-$USERPROFILE/.mcreator/gradle}"/caches/modules-2/files-2.1
mkdir -p "$OUT/classes"
if [ -f "$OUT/cp.txt" ]; then CP=$(cat "$OUT/cp.txt"); else
CP="build/moddev/artifacts/$(ls build/moddev/artifacts | grep 'minecraft-patched.*[0-9]\.jar$' | head -1)"
for j in $(find "$G" -name '*.jar' | grep -v sources | grep -iE 'datafixer|guava|slf4j-api|fastutil|commons-lang3|gson|/brigadier|joml|jspecify|mojang/logging|netty|log4j|annotations|/authlib|failureaccess|neoforge-26|loader|/bus/|mergetool|jtracy'); do CP="$CP;$j"; done
fi
printf '%s' "$CP" > "$OUT/cp.txt"
C=src/main/java/net/mcreator/modespiritismominecraft/espiritismo/colonia
"$JDK/javac" -nowarn -proc:none -encoding UTF-8 -cp "$CP" -d "$OUT/classes" $C/LayoutColonia.java arte_fonte/cidade/DumpTracado.java 2>&1 | grep -v '^warning\|^Note' || true
"$JDK/java" -cp "$OUT/classes;$CP" DumpTracado "$OUT"
