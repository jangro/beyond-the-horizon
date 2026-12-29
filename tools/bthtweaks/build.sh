#!/bin/sh
# Builds bthtweaks-<version>.jar with plain javac against the pack's Forge / MC 1.20.1 jars in
# Prism Launcher's library folder. Sources use SRG names directly, so no remapping is needed.
# Compat mixins compile against mod jars from a Prism instance's mods folder (MODS_DIR).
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
CP="$CP:$LIBS/org/spongepowered/mixin/0.8.5/mixin-0.8.5.jar"
CP="$CP:$LIBS/net/minecraftforge/mergetool/1.1.5/mergetool-1.1.5-api.jar"  # Dist
CP="$CP:$LIBS/org/apache/logging/log4j/log4j-api/2.19.0/log4j-api-2.19.0.jar"
CP="$CP:$LIBS/it/unimi/dsi/fastutil/8.5.9/fastutil-8.5.9.jar"
CP="$CP:$LIBS/net/minecraftforge/fmlloader/1.20.1-$FORGE/fmlloader-1.20.1-$FORGE.jar"
# Forge-patched classes (e.g. capabilities on Level) first, then the rest of vanilla in SRG names.
CP="$CP:$LIBS/net/minecraftforge/forge/1.20.1-$FORGE/forge-1.20.1-$FORGE-client.jar"
CP="$CP:$LIBS/net/minecraft/client/1.20.1-20230612.114412/client-1.20.1-20230612.114412-srg.jar"
CP="$CP:$(ls "$MODS_DIR"/ImmersiveEngineering-1.20.1-*.jar | head -1)"
CP="$CP:$(ls "$MODS_DIR"/EnderIO-1.20.1-*.jar | head -1)"
CP="$CP:$(ls "$MODS_DIR"/alexscaves-*.jar | head -1)"
CP="$CP:$(ls "$MODS_DIR"/sophisticatedcore-1.20.1-*.jar | head -1)"
CP="$CP:$(ls "$MODS_DIR"/sol_valheim-*.jar | head -1)"
CP="$CP:$(ls "$MODS_DIR"/Botania-1.20.1-*.jar | head -1)"
CP="$CP:$(ls "$MODS_DIR"/barebackhorseriding-*.jar | head -1)"
CP="$CP:$(ls "$MODS_DIR"/YungsBetterDesertTemples-*.jar | head -1)"
CP="$CP:$(ls "$MODS_DIR"/Rats-1.20.1-*.jar | head -1)"
CP="$CP:$(ls "$MODS_DIR"/citadel-*.jar | head -1)"
CP="$CP:$(ls "$MODS_DIR"/BuildingWands_*.jar | head -1)"
CP="$CP:$(ls "$MODS_DIR"/lootr-forge-*.jar | head -1)"
CP="$CP:$(ls "$MODS_DIR"/icys-better-horses-*.jar | head -1)"
CP="$CP:$(ls "$MODS_DIR"/farmersrespite-1.20.1-*.jar | head -1)"
CP="$CP:$(ls "$MODS_DIR"/FarmersDelight-1.20.1-*.jar | head -1)"
CP="$CP:$(ls "$MODS_DIR"/domesticationinnovation-*.jar | head -1)"
CP="$CP:$(ls "$MODS_DIR"/dragonmounts-*.jar | head -1)"
CP="$CP:$(ls "$MODS_DIR"/ShoulderSurfing-*.jar | head -1)"
CP="$CP:$(ls "$MODS_DIR"/keybindbundles-*.jar | head -1)"
CP="$CP:$(ls "$MODS_DIR"/tetra-1.20.1-*.jar | head -1)"
CP="$CP:$(ls "$MODS_DIR"/mutil-*.jar | head -1)"
CP="$CP:$(ls "$MODS_DIR"/Jade-1.20.1-*.jar | head -1)"
CP="$CP:$(ls "$MODS_DIR"/Enhanced-Celestials-Forge-*.jar | head -1)"
# Map markers on the FTB Chunks map (client): Moonlight map data, FTB Chunks/Library icon API, Architectury events.
CP="$CP:$(ls "$MODS_DIR"/moonlight-1.20-*.jar | head -1)"
CP="$CP:$(ls "$MODS_DIR"/ftb-chunks-forge-*.jar | head -1)"
CP="$CP:$(ls "$MODS_DIR"/ftb-library-forge-*.jar | head -1)"
CP="$CP:$(ls "$MODS_DIR"/architectury-*-forge.jar | head -1)"
CP="$CP:$LIBS/com/google/code/gson/gson/2.10.1/gson-2.10.1.jar"
CP="$CP:$LIBS/com/electronwill/night-config/core/3.6.4/core-3.6.4.jar"  # ForgeConfigSpec
CP="$CP:$LIBS/org/slf4j/slf4j-api/2.0.9/slf4j-api-2.0.9.jar"
CP="$CP:$LIBS/com/mojang/brigadier/1.1.8/brigadier-1.1.8.jar"  # Component extends brigadier Message
CP="$CP:$LIBS/com/mojang/datafixerupper/6.0.8/datafixerupper-6.0.8.jar"  # Registry extends Keyable
CP="$CP:$LIBS/com/google/guava/guava/31.1-jre/guava-31.1-jre.jar"  # ImmutableMap (Forge ConnectionData)
rm -rf build && mkdir -p build/classes
# Flywheel (backend API) is nested inside Create's jar.
unzip -qoj "$(ls "$MODS_DIR"/create-1.20.1-*.jar | head -1)" 'META-INF/jarjar/flywheel-forge-*.jar' -d build/nested
CP="$CP:$(ls build/nested/flywheel-forge-*.jar | head -1)"
"$JAVA_HOME/bin/javac" --release 17 -proc:none -cp "$CP" -d build/classes $(find src/main/java -name '*.java')
cp -R src/main/resources/. build/classes/
"$JAVA_HOME/bin/jar" --create --file "build/bthtweaks-$VERSION.jar" \
  --manifest build/classes/META-INF/MANIFEST.MF -C build/classes .
echo "built tools/bthtweaks/build/bthtweaks-$VERSION.jar"
