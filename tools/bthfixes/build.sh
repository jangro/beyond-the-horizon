#!/bin/sh
# Builds bthfixes-<version>.jar with plain javac against the Forge 47.4.6 / MC 1.20.1 jars in
# Prism Launcher's library folder. Sources use SRG names directly, so no remapping is needed.
# Compat mixins compile against mod jars from a Prism instance's mods folder (MODS_DIR).
set -e
cd "$(dirname "$0")"
LIBS="${PRISM_LIBRARIES:-$HOME/Library/Application Support/PrismLauncher/libraries}"
MODS_DIR="${MODS_DIR:-$HOME/games/minecraft/prismlauncher/bth-dev/minecraft/mods}"
JAVA_HOME="${JAVA_HOME:-$(/usr/libexec/java_home -v 21)}"
VERSION=$(sed -n 's/^version="\(.*\)"/\1/p' src/main/resources/META-INF/mods.toml)
CP="$LIBS/net/minecraftforge/forge/1.20.1-47.4.6/forge-1.20.1-47.4.6-universal.jar"
CP="$CP:$LIBS/net/minecraftforge/fmlcore/1.20.1-47.4.6/fmlcore-1.20.1-47.4.6.jar"
CP="$CP:$LIBS/net/minecraftforge/javafmllanguage/1.20.1-47.4.6/javafmllanguage-1.20.1-47.4.6.jar"
CP="$CP:$LIBS/net/minecraftforge/eventbus/6.0.5/eventbus-6.0.5.jar"
CP="$CP:$LIBS/org/spongepowered/mixin/0.8.5/mixin-0.8.5.jar"
CP="$CP:$LIBS/org/apache/logging/log4j/log4j-api/2.19.0/log4j-api-2.19.0.jar"
CP="$CP:$LIBS/net/minecraftforge/fmlloader/1.20.1-47.4.6/fmlloader-1.20.1-47.4.6.jar"
# Forge-patched classes (e.g. capabilities on Level) first, then the rest of vanilla in SRG names.
CP="$CP:$LIBS/net/minecraftforge/forge/1.20.1-47.4.6/forge-1.20.1-47.4.6-client.jar"
CP="$CP:$LIBS/net/minecraft/client/1.20.1-20230612.114412/client-1.20.1-20230612.114412-srg.jar"
CP="$CP:$(ls "$MODS_DIR"/ImmersiveEngineering-1.20.1-*.jar | head -1)"
rm -rf build && mkdir -p build/classes
"$JAVA_HOME/bin/javac" --release 17 -proc:none -cp "$CP" -d build/classes $(find src/main/java -name '*.java')
cp -R src/main/resources/. build/classes/
"$JAVA_HOME/bin/jar" --create --file "build/bthfixes-$VERSION.jar" \
  --manifest build/classes/META-INF/MANIFEST.MF -C build/classes .
echo "built tools/bthfixes/build/bthfixes-$VERSION.jar"
