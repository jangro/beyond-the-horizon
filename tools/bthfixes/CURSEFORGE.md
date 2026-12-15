<!--
CurseForge project page for BTH Fixes.
Summary (the short line under the project name):
  Crash fixes for the Beyond the Horizon modpack that can't be done with configs or scripts.
Categories: Bug Fixes. Game version: 1.20.1. Loader: Forge. License: MIT.
-->

# BTH Fixes

A small companion mod for the [BTH - Beyond the Horizon](https://www.curseforge.com/minecraft/modpacks/bth-beyond-the-horizon) modpack. It fixes crashes and bugs in other mods that the pack can't fix with configs, datapacks or KubeJS scripts.

It has no content, no config and no dependencies besides Forge. Each fix only applies when the mod it targets is installed, so it is harmless in other Forge 1.20.1 packs too.

## Fixes

- **Resource packs turned off at startup.** Now and then a mod registers a missing ("null") extra model while the game loads. The Aether then crashes while loading models, and Minecraft reacts by turning off all of your resource packs. BTH Fixes drops the broken registration, so your resource packs stay on. When it can, it logs which mod made the registration.
- **Rustic Engineer key crash.** Rustic Engineer's vehicle keys (W, A, S, D, Space and F by default) send a message to the server whenever they are pressed. Pressing one while the game is still starting up crashed the game. BTH Fixes ignores these keys until you are in a world. Driving vehicles works as before.
- **Immersive Engineering wire crash.** An entity touching an Immersive Engineering wire before the world's wire network had loaded crashed the server ("No net handler found for dimension"). BTH Fixes skips the wire damage check in that case instead.

## Compatibility

- Minecraft 1.20.1, Forge 47.x
- Needed on the client for the first two fixes and on the server for the wire fix; safe to install on both.

## Source

The source code is in the BTH modpack repository: [tools/bthfixes](https://github.com/jangro/beyond-the-horizon/tree/main/tools/bthfixes). Licensed under MIT.
