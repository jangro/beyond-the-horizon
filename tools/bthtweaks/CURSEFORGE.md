<!--
CurseForge project page for BTH Tweaks.
Summary (the short line under the project name):
  Fixes and tweaks for the Beyond the Horizon modpack that can't be done with configs or scripts.
Categories: Bug Fixes, Miscellaneous. Game version: 1.20.1. Loader: Forge. License: GPL-3.0.
-->

# BTH Tweaks

The companion mod for the [BTH - Beyond the Horizon](https://www.curseforge.com/minecraft/modpacks/bth-beyond-the-horizon) modpack. It holds the fixes and tweaks to other mods that the pack can't do with configs, datapacks or KubeJS scripts.

It currently adds no content and has no config, and it needs nothing besides Forge. Each fix only applies when the mod it targets is installed, so it is harmless in other Forge 1.20.1 packs too.

## Fixes

- **Resource packs turned off at startup.** Now and then a mod registers a missing ("null") extra model while the game loads. The Aether then crashes while loading models, and Minecraft reacts by turning off all of your resource packs. BTH Tweaks drops the broken registration, so your resource packs stay on. When it can, it logs which mod made the registration.
- **Rustic Engineer key crash.** Rustic Engineer's vehicle keys (W, A, S, D, Space and F by default) send a message to the server whenever they are pressed. Pressing one while the game is still starting up crashed the game. BTH Tweaks ignores these keys until you are in a world. Driving vehicles works as before.
- **Immersive Engineering wire crash.** An entity touching an Immersive Engineering wire before the world's wire network had loaded crashed the server ("No net handler found for dimension"). BTH Tweaks skips the wire damage check in that case instead.
- **Ender IO soul engine stops working.** In single player, a soul engine could stop generating power after you left and rejoined the world, showing it as not soulbound until it was broken and placed again. The engine only looked up its mob's soul data at one moment, and in single player that moment could be missed while the world was loading. BTH Tweaks makes the engine retry the lookup until it succeeds.
- **Composter startup crash.** Mods register compostable items while the game loads, several of them at the same time on different threads. Two writes at once could corrupt the composter's item list and crash the game at startup. BTH Tweaks makes that list safe to write from several threads.
- **Alex's Caves biomes in the Nether.** Alex's Caves only learns which dimension a world generator belongs to when a chunk is generated the vanilla way, and its dimension check lets its biomes through while that is unknown. Other generation paths could then place Alex's Caves biomes in the Nether. BTH Tweaks tells Alex's Caves the dimension as soon as each dimension loads.
- **Falling out of Nomadic Tents.** Players sometimes fall through a tent's floor into the void right after entering it (more often with an Aether parachute or high ping). BTH Tweaks puts anyone who falls below a tent back at its entrance, without fall damage.
- **World generation stops for good.** When a world generation feature places a block with a block entity (for example the suspicious gravel in Sully's Mod petrified trees) into a neighbouring chunk that is already loaded, the block entity notifies the live world, which reads neighbouring chunks from the world generation thread. That thread then waits for a chunk that can never finish, and all world generation (including Distant Horizons LODs) stops. BTH Tweaks skips that notification when it comes from outside the server thread.
- **Slowness on always-saddled mounts.** Bareback Horse Riding slows you down when you ride a horse without a saddle, but it checks for a saddle item instead of asking the horse. Mounts that are saddled without one, like Iron's Spells' summoned steed, counted as bareback. BTH Tweaks asks the horse first, so riding an ordinary horse without a saddle still slows you down.
- **Desert temple fatigue that never clears.** YUNG's Better Desert Temples lifts a temple's mining fatigue only when its pharaoh dies. If the pharaoh is removed any other way (for example despawned on Peaceful), the temple keeps its mining fatigue forever. BTH Tweaks clears the temple when its pharaoh leaves the world without dying, the same way a kill does.
- **Pharaoh turning into a zombie.** A husk that stays underwater turns into a zombie. When the pharaoh did that, the zombie kept his gear but was no longer the pharaoh, so killing it didn't clear the temple or give his drops. BTH Tweaks keeps the pharaoh a husk in water.
- **Rats takes your helmet.** Rats gives husks and desert skeletons an Archeologist Hat every time they enter the world, including every time their chunk loads, and throws away whatever they had on their head. That also took the head of YUNG's Better Desert Temples' pharaoh, after which killing him no longer cleared his temple. BTH Tweaks only gives the hat to mobs with nothing on their head.
- **Lumberjack and quarry rats stop working.** A rat that picked a tree or block it couldn't reach kept walking at it forever, until you pushed it or opened its menu. BTH Tweaks makes lumberjack rats only pick trees they can actually reach, makes both give up after 20 seconds without progress, and has them leave that target alone for 5 minutes so they move on to the next one.
- **Default key bindings losing Alt, Shift or Ctrl.** Default Options (blay09) applies a pack's default key binding by setting the modifier first and the key second. Forge drops the modifier when the key is still unbound at that moment, so a default like Alt+E on a key that is unbound out of the box became plain E. BTH Tweaks sets the key and its modifier together.
- **Alt key bindings from a Keybind Bundles wheel do nothing.** Keybind Bundles presses the chosen key binding for you, but Forge still requires the binding's Alt, Shift or Ctrl to be physically held, so mods that check whether the key is down (Lightman's Currency wallet) ignored it. BTH Tweaks drops that requirement while Keybind Bundles is pressing the binding.
- **Enlightened End blocks drop nothing with modded tools.** Most Enlightened End blocks only drop when mined with a vanilla-style pickaxe of a high enough tier, so paxels, the PneumaticCraft jackhammer, Tetra and other mining tools broke them for nothing. BTH Tweaks lets any tool that can mine the block harvest it, judged at the tool's own tier, so a stone paxel still can't harvest voidsteel.
- **Lootr chests that stay vanilla.** Lootr converts loot chests in structures once the chunks around them have loaded, but it gives up on a chest after 15 minutes and only tries again when its chunk loads again. A chest whose chunk loaded at the edge of view distance (or for Distant Horizons) and then stayed loaded was never converted, so the first player to open it took all the loot. BTH Tweaks keeps such chests in Lootr's queue while their chunk is loaded, so they turn into Lootr chests as soon as you come near.
- **Armored horses crash the game.** With Galosphere installed, Icy's Better Horses checks a horse's armor for an attached banner using code that only newer Galosphere versions have. With an older Galosphere, seeing a horse with armor and no banner crashed the game. BTH Tweaks skips that check when Galosphere doesn't have it. Banners in the horse's own banner slot still show.
- **Enchant Filter log spam.** Enchant Filter writes a line to the log on every anvil update, even with its debug logging turned off, which added hundreds of thousands of lines. BTH Tweaks removes that line.

## Tweaks

- **Sophisticated Backpacks feeding upgrade with Spice of Life.** The feeding upgrade decides when to feed you from the vanilla hunger bar, which Spice of Life: Valheim Edition doesn't use, so it only fed you when you were hurt. With Spice of Life installed, the upgrade only eats foods that have a free (or expiring) Spice of Life slot, and the Advanced Feeding Upgrade's health button picks the mode: "Feed only when hurt" (the default, and how the basic upgrade works) or "Always feed", which eats as soon as a food slot is free. The hunger level button has no effect.
- **No outline on the mount you ride.** Iron's Spells outlines your own summons so you can find them in a fight. While you ride a summoned steed, its outline frames your view, so BTH Tweaks hides the outline of the mount you are riding (unless it really has the Glowing effect). Your other summons keep theirs.
- **Select by releasing the Keybind Bundles key.** Keybind Bundles' radial menu only fires an entry on a mouse click. BTH Tweaks also fires the entry under the mouse when you let go of the bundle key, unless you already clicked one. Letting go in the middle of the menu still cancels.
- **Building Wands into your inventory instead of your backpack.** Building Wands puts the blocks it mines straight into any Sophisticated Backpack you carry, with no setting to turn that off. BTH Tweaks adds a "Mined items to backpack" toggle to the wand menu's Backpack section (under Tools). Turned off, mined items go to your inventory and backpacks only take what doesn't fit. It is saved on each wand, like the wand's own settings, and is on by default.
- **Herbal cookies take wheat flour.** In BTH, food recipes use wheat flour instead of wheat. Cosmopolitan's herbal cookie recipe is built into the mod, so the pack's scripts can't change it. BTH Tweaks makes it take wheat flour (`#forge:flour/wheat`) in place of wheat, in crafting and in JEI.

## Compatibility

- Minecraft 1.20.1, Forge 47.x
- Needed on the client for the first two fixes and on the server for the wire fix; safe to install on both.

## Source

The source code is in the BTH modpack repository: [tools/bthtweaks](https://github.com/jangro/beyond-the-horizon/tree/main/tools/bthtweaks). Licensed under GPL-3.0, like the rest of the repository.
