#!/bin/sh
# Builds bthbridge-<version>.jar with plain javac against the pack's Forge / MC 1.20.1 jars in
# Prism Launcher's library folder (SRG names, no remapping), like tools/bthtweaks/build.sh.
# The optional KubeJS eval compiles against the KubeJS and Rhino jars from the bth-dev instance.
set -e
cd "$(dirname "$0")"
LIBS="${PRISM_LIBRARIES:-$HOME/Library/Application Support/PrismLauncher/libraries}"
MODS_DIR="${MODS_DIR:-$HOME/games/minecraft/prismlauncher/bth-dev/minecraft/mods}"
JAVA_HOME="${JAVA_HOME:-$(/usr/libexec/java_home -v 21)}"
FORGE=$(sed -n 's/^forge = "\(.*\)"/\1/p' ../../pack.toml)
VERSION=$(sed -n 's/^version="\(.*\)"/\1/p' src/main/resources/META-INF/mods.toml)
CP="$LIBS/net/minecraftforge/forge/1.20.1-$FORGE/forge-1.20.1-$FORGE-universal.jar"
CP="$CP:$LIBS/net/minecraftforge/fmlcore/1.20.1-$FORGE/fmlcore-1.20.1-$FORGE.jar"
CP="$CP:$LIBS/net/minecraftforge/javafmllanguage/1.20.1-$FORGE/javafmllanguage-1.20.1-$FORGE.jar"
CP="$CP:$LIBS/net/minecraftforge/eventbus/6.0.5/eventbus-6.0.5.jar"
CP="$CP:$LIBS/net/minecraftforge/fmlloader/1.20.1-$FORGE/fmlloader-1.20.1-$FORGE.jar"
CP="$CP:$LIBS/net/minecraftforge/mergetool/1.1.5/mergetool-1.1.5-api.jar"
CP="$CP:$LIBS/org/apache/logging/log4j/log4j-api/2.19.0/log4j-api-2.19.0.jar"
CP="$CP:$LIBS/org/slf4j/slf4j-api/2.0.9/slf4j-api-2.0.9.jar"
CP="$CP:$LIBS/com/mojang/brigadier/1.1.8/brigadier-1.1.8.jar"
CP="$CP:$LIBS/com/mojang/datafixerupper/6.0.8/datafixerupper-6.0.8.jar"
CP="$CP:$LIBS/com/google/code/gson/gson/2.10.1/gson-2.10.1.jar"
CP="$CP:$LIBS/net/minecraftforge/forge/1.20.1-$FORGE/forge-1.20.1-$FORGE-client.jar"
CP="$CP:$LIBS/net/minecraft/client/1.20.1-20230612.114412/client-1.20.1-20230612.114412-srg.jar"
CP="$CP:$(ls "$MODS_DIR"/kubejs-forge-*.jar | head -1)"
CP="$CP:$(ls "$MODS_DIR"/rhino-forge-*.jar | head -1)"
rm -rf build && mkdir -p build/classes
"$JAVA_HOME/bin/javac" --release 17 -proc:none -cp "$CP" -d build/classes $(find src/main/java -name '*.java')
cp -R src/main/resources/. build/classes/
"$JAVA_HOME/bin/jar" --create --file "build/bthbridge-$VERSION.jar" \
  --manifest build/classes/META-INF/MANIFEST.MF -C build/classes .
echo "built tools/bthbridge/build/bthbridge-$VERSION.jar"
