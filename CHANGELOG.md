# Changelog

All notable changes to this project will be documented in this file.

## [Unreleased]

### Fixed
- Carrying a Create minecart contraption (or another item with a lot of data) no longer lowers the frame rate

## [1.20] - 2026-12-31

### Added
- Blood Moon Dial: shows the chance of a blood moon tonight and gives a matching redstone signal. Craft it, find it in witch, wizard and cartographer chests, or buy it from the wandering trader
- StructBlend: the ground around many structures now blends into the terrain, so fewer of them float or stand on square platforms (new chunks only)

### Changed
- Blood moons are no longer tied to the full moon. In a new world the first one comes on day 8, then they come at random, about every 11 nights, and get more likely each night without one
- The Guardian of Gaia quest explains how to unlock the ritual in the Lexica Botania

### Fixed
- The Graveyard quests explain correctly how to fill the Vial of Blood and summon the Corrupted Champion
- Redstone ore gives AE2 silicon in the Sag Mill again, instead of Ender IO's

## [1.19] - 2026-12-29

### Added
- Mithril ore can be processed in Ender IO's Sag Mill and Create's Crushing Wheels
- 11 more ores can be processed in the ore machines, including xpetrified, arcane crystal, skyjade, jade and Enlightened End's ores, and the machines now support nearly all of the pack's ores
- Raw mithril can be smelted in a regular furnace and Ender IO's Alloy Smelter
- Tetra's Holosphere scanner detects mithril ore

### Changed
- Ore processing is more even between machines: Integrated Dynamics' squeezers give less from most ores, and the Sag Mill gives less diamond, emerald and redstone
- Create's Crushing Wheels give more coal, and Immersive Engineering's Crusher gives more copper
- The Orechid makes mithril ore instead of arcane debris
- The Holosphere's scanner bar sits below the box that shows what you're looking at

### Fixed
- JEI shows where to find mithril ore
- The Holosphere's scanner no longer goes silent after changing dimension or rejoining a server

## [1.18.1] - 2026-12-28

### Fixed
- Flying a dragon down out of the Aether no longer throws you off when you arrive in the Overworld
- Ars Nouveau warp portals can no longer separate you from your mount

## [1.18] - 2026-12-28

### Added
- Call your dragon with Alt+Y: the one you rode last comes to you, no matter how far away it is. Any dragon can be called back to the Overworld; only Nether, End and Aether dragons can be called to their own dimension
- Forbidden and Arcanus has a "Start Here" quest that leads you to the Hephaestus Forge

### Changed
- Flying dragons steer like planes: A/D turn, Space and sneak go up and down, and you can look around freely. F7 switches back to flying where you look
- Feeding upgrades wait until a food has less than a minute left before eating again, so less food is wasted
- Feeding upgrades never eat rotten flesh, which clears your food slots
- Journey Act VII is now about endgame goals: make an item Eternal, trade an Ancient Diamond Coin for a Heart Container, visit Ratlantis, forge the Terminus and make NanoBot Soda
- The Guardian of Gaia is now one of the Heroic Deeds in Act VI
- Dragon quests explain hatching, calling and what each dragon is good at
- Fewer clouds with shaders on
- The Fruit of Grisaia's tooltip shows its food stats

### Fixed
- Pressing Alt while moving forward no longer opens the wallet
- The Fruit of Grisaia now works with feeding upgrades
- Ender IO's Alloy Smelter can make dark matter from edelwood logs, and 11 other furnace recipes it was missing
- Teleporting while riding, for example with a Recall spell, now takes you off your mount first instead of leaving you stuck

## [1.17.1] - 2026-12-27

### Changed
- Map markers are bigger and have a light outline, so they stand out on unexplored areas
- A chat message tells you when a new marker is added to your map
- Auto-forward on mounts keeps going while you look at the map, inventory or chat

### Fixed
- Journey: Captain Cornelia, Wilden Chimera and Gotta Craft 'Em All now count towards finishing Act VI
- Killing the Pharaoh, Slider, Aerwhale King or Ender Dragon as a group now counts for everyone in the fight, not just one player
- Fixed frequent crashes on Macs with Colorwheel, by using a more stable renderer
- Food slots no longer cover the Ars Nouveau mana bar

## [1.17] - 2026-12-26

### Added
- Colorwheel: Create machines and trains render much faster with shaders
- Purescale: upscaling and frame generation (F9 for settings)
- Tips on the main menu, loading and pause screens about BTH features and hidden mechanics
- FTB XMod Compat: waystones you've activated show on the map
- Markers from explorer and locator maps show on the minimap and large map; right-click one for a waypoint

### Changed
- Farmland can no longer be trampled
- Heroic Deeds quests now all give a Heart Container: Captain Cornelia, the Wilden Chimera and crafting every plushie replace the Frozen Key and Rat Demon
- The Journey's Explorer quest now needs only one BTH structure instead of two
- Known issue: Colorwheel can crash the game on Macs. Setting `backend = "colorwheel:instancing"` in `config/flywheel-client.toml` seems to help; switching garbage collector does not

### Fixed
- Immersive Engineering windmills and other moving parts render again with shaders
- JEI no longer shows rats dropping Chunky Cheese Token parts
- Fixed a server crash when a pet with no owner unloaded
- Your food slots no longer empty when you leave the End through the exit portal

## [1.16] - 2026-12-25

### Changed
- Elytra firework boosting no longer requires killing the dragon
- Mount controls are the same everywhere: Alt+R dismounts anything, sneak descends on flying mounts, double-tap W for auto-forward
- Riding anything shows its controls
- No more endless bell over the main End island

### Fixed
- End City ships have their elytra again (no more challenge rune)
- The Elven Gateway map shows its name
- You now face into the tent when entering and back out the way you came when leaving
- Enlightened End biome music follows the music volume slider
- Tea kettles start brewing when the water goes in last
- Ctrl+click no longer acts as a right click on macOS

## [1.15] - 2026-12-24

### Added
- One-time chat tip about the quick-access menu on the ` key

### Changed
- Distant Horizons 3.5 (your DH settings are reset to the pack's once)
- Mod updates: Iron's Spells 3.16.5, Rechiseled 1.3.0, Joy of Painting 3.0, MineColonies, Carry On and others
- Quieter Aether, End, Alex's Caves and Galosphere biome music
- Ancient coins go to your inventory instead of your wallet
- The Eccentric Tome includes Icy's Better Horses' Stable Handbook
- Pedaling a Vulcan's Bike no longer drains Sol Valheim food faster
- Lightman's Currency seasonal events are off

### Fixed
- Iron's Spells trial spawners (like the Ice Spider Den's) spawn mobs in lit rooms

## [1.14] - 2026-12-22

### Added
- The Journey's Act II has two new paths: Explorer (visit BTH structures) and Mayor (build a MineColonies Town Hall)

### Changed
- Food recipes that used wheat (cakes, cookies, breads, pies) now take wheat flour
- Backpacks can be crafted with canvas as well as leather
- Squids drop one kind of tentacle (Miner's Delight); Forbidden & Arcanus and Ocean's Delight tentacles convert to it, and Ocean's Delight recipes use it
- Overworld structures are about twice as common, and pillager outposts are no longer rare
- Ancient Towers stand on mountain peaks about 1000 blocks apart, on flat ground, and no longer generate in meadows or cherry groves

### Fixed
- Server lag and crashes near Incendium pipeline sentries
- Iron's Spells citadels no longer generate on top of Nether fortresses, bastions or Incendium's large structures
- Squids killed without a knife drop tentacles, and squids killed with a knife no longer sometimes drop two whole squids
- End's Phantasm crystalline knife and pream cabinet have their textures

## [1.13.2] - 2026-12-20

### Changed
- Wheat must be ground into flour for dough; crush it on a cutting board with a hammer
- Hammer crafting recipes work with any hammer, not just the Engineer's Hammer
- Rebalanced Sol Valheim food values: better food takes more work, and dishes are always worth more than their ingredients

### Fixed
- BTH Tweaks 1.2.1: armored Better Horses no longer crash the game (thanks rwallac)
- Enchant Filter no longer floods the log

## [1.13.1] - 2026-12-19

### Changed
- Update BTH Tweaks to 1.2.0: on servers, loot chests that Lootr missed (chunks loaded at the edge of view distance or for Distant Horizons) now turn into Lootr chests when you come near, instead of staying vanilla chests that the first player could empty
- Server pack: Distant Horizons' false "C2ME missing" warning is hidden in the server log too

## [1.13] - 2026-12-19

### Added
- C2ME (Forge port) for faster chunk loading and generation, including its async chunk storage (about 15% faster world generation)
- GLA (better OpenGL on Apple Silicon Macs, client only)
- Alshanex's Familiars (Iron's Spells add-on with magical pets). Its hunter campsites use the pack's camp spacing, and its origin islands are rarer (spacing 100 instead of 75)
- Tetrawear (modular Tetra armor)
- Vulcan's Bikes (rideable bikes). Only the mountain bike is used, with a new recipe (saddle, aluminum, industrial gears, mechanical belts, chain, optional dye for the colour). Bikes glide with a regular Paraglider; the mod's own glider item is disabled. Riding a bike switches to third person like other vehicles
- Streams Reflowing (small streams and lakes that follow the terrain down to rivers and the sea, with currents). Fewer streams than its defaults, added Small Ships interactions.
- BTH Tweaks, the pack's own mod for fixes and tweaks that can't be done with configs or scripts. In this release: resource packs no longer get randomly turned off at startup (a broken model registration crashed The Aether's model loading), pressing Rustic Engineer's vehicle keys while the game is loading no longer crashes it, Immersive Engineering wires no longer crash a newly created world, Ender IO soul engines no longer stop generating power after leaving and rejoining a single player world, mods adding compostables at the same time no longer crash the game at startup (seen with Miner's Delight), Alex's Caves biomes no longer generate in the Nether, world generation (including Distant Horizons) no longer freezes when a structure places a block entity into an already loaded chunk (seen with Sully's Mod petrified trees), riding Iron's Spells' summoned steed no longer gives slowness (Bareback Horse Riding didn't see its built-in saddle), the steed's summon outline is hidden while you ride it, a desert temple's mining fatigue is lifted if its pharaoh disappears without being killed (it stayed forever), the pharaoh no longer turns into a zombie in water (killing that zombie didn't clear the temple or drop his loot), and Rats no longer replaces helmets with its Archeologist Hat each time a husk or desert skeleton loads (that took the pharaoh's head, after which killing him didn't clear his temple), lumberjack and quarry rats no longer stop working when they pick a tree or block they can't reach, Enlightened End ores and blocks drop their items when mined with paxels, the PneumaticCraft jackhammer, Tetra and other modded mining tools (they only dropped for vanilla-style pickaxes), and the pack's default Alt/Shift/Ctrl key bindings keep their modifier on keys that are unbound out of the box (AE2's wireless terminal ended up on plain E, together with the inventory), Alt key bindings work when picked from the Keybind Bundles wheel, and releasing the wheel key over an entry selects it
- Keybind Bundles (client only): hold ` (the key left of 1) for a radial menu, point at an entry and click or let go of the key. The menu has the menus that don't need a key of their own: Curios, AE2 wireless terminal, wallet, FTB team, waypoints, claims, chunk loaders, Alshanex's Familiars selection, Tetra toolbelt, Create toolbox, FTB quest book, and Icy's Better Horses' horse management and horse cart menus
- Iron's Arms 'n Artifice (Iron's Spells add-on with flintlock guns, gun modifiers and the gun-wielding Illificer illager)
- Icy's Better Horses (horse breeds, gear and travel upgrades)
- New library dependencies: Iron's Lib, MezzConfig, Fzzy Config, Simply Tooltips, FamiliarsLib, Modonomicon

### Changed
- Default key bindings reworked to remove conflicts. Menus that are rarely used moved into the ` radial menu; Alt + key opens the AE2 wireless terminal (Alt+E), wallet (Alt+W), Ars Elemental pouch (Alt+J), Tetra toolbelt quick access (Alt+B) and secondary use (Alt+V), Quark variant selector (Alt+R) and familiar summoning (Alt+F); Aether and Deep Aether armor abilities are on G with the other armor abilities. Shoulder Surfing free look, Personality sit, Toast Control clear, Dungeons Config, In Control debug and Sophisticated Backpacks inventory interaction are unbound, as is Keybind Bundles' own Alt radial (it clashed with Create's and the spell radials). Iron's Arms 'n Artifice reloads on Shift+R and opens gun modifiers on Alt+G. Icy's Better Horses: command wheel Alt+H, call horse Alt+C, manage horses Alt+M, horse cart Alt+N, charge toggle Alt+K, gaits ] and [; free look and rear are unbound. On macOS, Alt is the Option key. Applies to new installs and to keys you haven't changed; Reset in Controls gives the new defaults
- Lootr is enabled in the server pack: every player gets their own loot from chests in structures. Single player is unchanged
- Distant Horizons generates new terrain about 5 times faster (CPU load "Low Impact" instead of "Minimal Impact"), and C2ME uses half of the CPU threads, leaving room for smooth gameplay. Tested: as smooth as before in a new world while LODs generate
- Distant Horizons render distance is 96 chunks (was 64); the detailed second generation pass covers the nearest 75% of it. New installs default to vanilla render and simulation distance 8 (was 12)
- Building Wands puts mined blocks into your Sophisticated Backpack. A new "Mined items to backpack" toggle in the wand menu (Tools, Backpack) turns that off per wand: mined blocks then go to your inventory, and the backpack only takes what doesn't fit
- Ender IO's Alloy Smelter can make steel from iron and coal, like IE's blast furnace
- Sophisticated Backpacks feeding upgrades work with Spice of Life: they eat when a food slot is free. The Advanced Feeding Upgrade's health button switches between feeding only when hurt (default) and always feeding (BTH Tweaks)
- Update 154 mods, including Iron's Spells 3.16, Create add-ons, Ars Nouveau add-ons, Supplementaries, Moonlight, JEI, Lightman's Currency and End's Phantasm 1.4
- Update Forge to 47.4.29
- Update Distant Horizons to 3.3.3 (pinned; 3.4 has bugs) and Complementary shaders to r5.10.1 + Euphoria Patches 1.11.7
- Blocks renamed by mod updates are converted automatically in existing worlds, keeping their contents (End's Phantasm slabs/stairs and pream cabinet, archwood variants from Every Compat, Supplementaries and others)
- Port mod configs that changed format: coin minting/melting stays disabled, waystone warp cost fixed, Distant Horizons render distance and generation settings kept, Leaky notifications kept
- Port Iron's Spells config and custom spellbook/Terminus to Iron's 3.16
- Fix andesite chiseling recipe
- New overworld structures from updated mods now use the pack's structure spacing: Ecologics desert ruins, Iron's Spells ice spider dens, and IDAS The Log, Tudor Pub and Wacky Wares
- Fix CTOV pillager outposts spawning inside or right next to villages. CTOV was also adding its villages and outposts to the vanilla structure sets, bypassing the pack's structure spacing
- Players who fall out of a Nomadic Tents tent into the void are put back at the tent entrance (this replaces the ban on entering tents with an Aether parachute)
- Prickly pears have more uses: they can be composted (raw and cooked), crafted or milled (Create) into magenta dye, and fermented into ethanol (Immersive Engineering)
- Leaves can be used as copycat material again (Passable Foliage made Create and Copycats+ reject them)
- Fix oak slabs crafting Every Compat cactus boards, parquet, item shelves and half drawers instead of the oak versions
- Fix missing JEI config icon in the Beyond the Horizon quest chapter (JEI moved its textures)
- Quest book: Iron's Spells scroll quests accept scrolls of any level (they only accepted level 1), the Rats chapter can be completed again (its tasks could never be ticked off), and many spelling mistakes are fixed
- Vanilla boats are at 75% speed (Small Ships slowed them to a quarter). Small Ships sail 50% faster and wind changes their speed by at most 10%. Ships no longer hurt mobs they bump into. The first time you get in a vanilla boat, an advancement points you to Small Ships' faster sailing ships
- Quest book: the Small Ships quests cover the Dockyard (building, upgrades, cannons, repairs) and all seven ships, including the new Dhow, Caravel and Galleon
- The vanilla recipe book button is hidden (Quark option); use JEI instead
- Quest book: Tips and Hints is the first chapter, so the book opens on it
- Quest book: new Archaeology tip in Tips and Hints: which BTH structures hide suspicious gravel and what brushing it gives
- Quest book: new The Journey chapter, an optional path through the pack in seven Acts with experience rewards (enough for 30 levels from scratch for Act I, rising to 100 levels for the Endgame). The Trails to Riches chapters describe every stop (where to find it, what guards it, what to loot), add side quests and a Corrupted Champion finale, and there is a new Aether trail (Battle Ground, Olympic Citadel, Bronze, Silver and Gold dungeons)
- Quest book: new Gear chapters (Armor, Weapons and Tools) showing what each mod offers, grouped by mod: every armor set with its strengths (including the early-game Steampunk set with double jump and no fall damage), the new guns and the other mods' weapons, and tools for digging, building, farming, logistics and automation (Create Schematicannon, PneumaticCraft drones and more)
- Quest book: The Journey has an "On the Move" quest (ride a horse or build a mountain bike). Each Act opens with a click once the previous one is done, and quests along the path can be done in any order; they tick off when the path reaches them. Thunderstep has its own spell icon (Iron's Spells has none for it). Any backpack and any tiny tent count, every quest pays Tiny Coins (10 each in Act I, 20 in Act II and 50 from Act III on), the Tiny Coin quest is gone, Find Your Craft asks for a milestone a bit into each mod (a Scroll Forge, an Enchanting Apparatus, a Rune, a Mechanical Mixer, Steel, a Capacitor Bank) and adds PneumaticCraft (a Pressure Chamber), the Nether Act asks you to find a fortress and ends on netherite, Eat Well asks you to place a Cooking Pot, Act I has a Building Wand quest, the Aether Act stops at gravitite (no Stratus sword), and NanoBot Soda is the last step of the Endgame. The Journey is laid out one Act per row in a compact snake, and every Act ends on a Bottle o' Enchanting (the Act's experience reward). The Tools chapter's Logistics row swaps the Wireless Terminal and Item Magnets for Conveyor Belts (Create or IE), Ant Trails (Anthill Inside) and PneumaticCraft Tube Logistics
- Quest book: 20 Iron's Spells scroll quests for spells added in recent versions, a Mountain Bike quest in Travel and Exploration, and a Radial Menu tip
- Structure spacing: Graveyard memorial trees, ruins and small graveyards, and Terralith lodges, glacial huts, igloos and seasonal Skylands mage towers now use the pack's spacing (they were much denser). Terralith rubble no longer generates in taigas. BTH towers no longer also spawn as common structures. Undersea village domes line up with their villages again. Desert temples, the Lost Castle, Haunted Harvest farms and way signs keep clear of villages again, and Nether fortresses and bastions keep clear of Incendium's large structures
- Gold ancient coins can be traded for Botania's Fruit of Grisaia in the Alfheim portal
- Nether map trail is more reliable: every Nether Fortress chest has a chance of the Piglin Village map, and every Piglin Village chest a chance of the Forbidden Castle map (they were only in a few chest types, so many fortresses and villages had none)
- Fix structure maps re-finding structures you already know (the skip-known setting was misspelled), and loot entries that gave nothing: Keeper Flamberge in Iron's Spells structures, enchanted darts and dart shooters in the Aether battle grounds chest, golden dart shooter in Aether portal ruins
- Diamond ancient coins can be traded for a Paraglider Heart Container in the Alfheim portal. Gold and diamond coins are rarer: about 1 in 4 towers has a gold coin and 1 in 7 a diamond coin, and an Ancient City holds about one gold coin and a diamond coin every other city
- The Fruit of Grisaia works with Spice of Life: eating it costs mana and fills a food slot (8 hearts, max health regen)
- Tetrawear's temperature, energy and dodge systems only apply to players wearing its modular armor (they were active for everyone, which added a temperature bar above the hotbar). Applies to worlds that haven't been loaded on 1.13 yet
- Fix dry holes and shallow islands in Tectonic oceans (thanks rwallac)
- Streams Reflowing gives beaches sand shores and other biomes their proper river banks instead of mud (on Forge, most biomes were missing the biome tags it looks for), and Terralith's Sandstone Valley no longer has lakes (thanks rwallac)
- Mute Terralith's chat greeting on first world load
- Everlasting Beef and Eternal Steak are fully disabled. They could still be found in chests (village butchers, bastions, mimics and other Artifacts loot) and Hostile Neural Networks mimic simulations, and cooked into steak
- Remove a broken mallorn leaf elven trade recipe that logged an error on every load (leaves are still recycled by right-clicking the Elven Gateway Core)
- Hide Distant Horizons' "C2ME missing, slow world gen" warning in chat and the log. C2ME is installed, but DH only recognizes it on Fabric
- Hide the "Dungeon Configs" main menu button added by the updated Almanac library
- No hunger bar while riding a horse. Horseman's mount HUD brought back the vanilla hunger bar, which means nothing with Spice of Life
- Fix missing Ender IO texts for dark steel tools and upgrades (head drop chance, durability, upgrade names, costs and descriptions showed as raw keys like info.enderio.headchance)
- Wildberries always use the same texture (Cosmopolitan picks a random one per item stack, which flickered in Spice of Life's food slots)
- The Eccentric Tome from the starting kit, the quest and the recipe has its guide books again (the updated Eccentric Tome emptied it)
- Keep Luki's Grand Capitals on 1.1.2 because 1.1.3 removes its woodland mansion
- Keep these mods on their 1.12 versions because newer versions remove blocks/items from existing worlds: Farmer's Delight (and its add-ons), Galosphere, Aquamirae, Every Compat, Exposure, The Graveyard, Sully's Mod, AstikorCarts, Tectonic

### Removed
- Iris & Oculus Flywheel Compat: Create trains and curved train tracks didn't render with it
- End's Phantasm 1.4 no longer has obsidian towers, pome or pome slice
- Pipe Organs stop master block and Small Ships sail item (removed by the mods)

### Note for server owners
- Iron's Spells 3.16 moved per-spell settings to `config/irons_spellbooks_spell_config/` (included in the pack).
- The intended 100% scroll recycle chance never applied before (a config typo reset it to 50%). New worlds get 100%; for an existing world, set `scrollRecycleChance = 1.0` in `<world>/serverconfig/irons_spellbooks-server.toml`.
- The server pack's Distant Horizons config is updated to the DH 3 format (it was left over from DH 2): 4 threads at full speed for LOD generation and the faster LZ4 compression. Each server now gets its own DH server ID instead of a shared one.
- Small Ships settings (faster ships, 75% vanilla boats, gentler wind, no collision damage) only apply to new worlds. For an existing world, copy `defaultconfigs/smallships-server.toml` to `<world>/serverconfig/smallships-server.toml`.

## [1.12.2] - 2025-11-15

### Removed
- Tiered and Unionlib due to causing crash when using anvil

## [1.12.1] - 2025-11-09

### Removed
- Noisium mod due to being removed from Curseforge

## [1.12] - 2025-11-09

### Changed
- Update Distant Horizons
- Update Tiered and Unionlib (might fix crash when using anvil)
- Minor recipe and inter-mod compat tweaks

## [1.11] - 2025-09-19

### Added
- Add more photography bounties
- Add more hunting bounties
- Add some Iron's mobs to peaceful surface whitelist (thank you, Abstract!)
- Add power generation quest chapter and reorganize chapters
- Add Rats chapter to quest book

### Changed
- Fix bear plushie recipe (thank you, Vandalyriess!)
- Reduce amount of hearts given by tiered armor items
- Potential fix for Reforged (Tiered) error crashing the game when using anvils
- Fix copy/paste error in soul mixture recipe
- Update quest book entry about nipa plants
- Fix bug in biome treat activation code (thank you, White Rabbit!)

## [1.10] - 2025-08-28

### Added
- Alternative recipe for lunch basket and tooltip for custom food swap feature
- Cutting recipes for archwood
- Hypertubes mod (Create add-on)
- Reforged (FKA Tiered) mod
- Radium mod (server optimization)
- Banana bunch to bananas crafting recipe

### Changed
- Limit sand snapper spawns
- Improve coffee and tea bush generation
- Make AE2 metorites even more common
- Ensure all armors, weapons and tools have correct tags for Reforged mod
- Re-enable increased build height due to mountains being cut off (no penalty to world gen times)
- Pin Building But Better to older version due to new version having bugs

### Removed
- Remove appleskin mod (redundant due to SoL - Valheim)

## [1.9] - 2025-08-24

### Added
- Trashslot mod
- Forgiving Void mod

### Changed
- Downgrade Tectonic to v2 due to v3 being very slow and causing world gen lag
- Reduce default DH render distance to 64
- Add Java version check to startserver.sh
- Improve tooltip for ancient cookie
- Make sterling aercloud more common
- Make Valhelsia spawner rooms more sparse
- Make overworld surface structures less sparse
- Change DH status update to output to the log every 60 seconds instead of chat
- Fix lantern in belt slot not giving off light

### Removed
- Stupid Horse Stand Still mod in favor of Horseman. Horses no longer appear to take damage when dismounting.

## [1.8.1] - 2025-08-20

### Changed
- Downgrade Building But Better to fix a crash during structure generation


## [1.8] - 2025-08-19

### Changed

- Update Tectonic config to v3 version
- Replace Aether parachutes with paraglider
- Replace Quark Totem of Holding with Gravestone mod
- Add PacketFixer mod (required by Immersive Furniture)
- Fix UI offset bug when wearing elytra
- Prevent players from entering tents with a golden parachute in the inventory (can cause them falling into the void)

## [1.7] - 2025-08-19

### Added

- Memory Settings mod (prompts user for correct memory setting)

### Changed

- Add warning message about Nomadic Tents being removed
- Don't use Minecraft default port for voice chat
- Update Forge to 47.4.6
- Update many mods

### Removed

- AfterLife mod due to bugs

## [1.6.2] - 2025-08-16

### Changed

- Change default settings for Distant Horizons to reduce lag during world generation
- Change Distant Horizons status update message to show in chat every 30 minutes
- Change Distant Horizons to save full chunks during world generation in singleplayer

### Removed

- Chunky mod

## [1.6.1] - 2025-08-08

### Changed

- Downgraded Rustic Engineer to fix nightvision issue
- Updated Steam'n Rails

## [1.6] - 2025-08-05

### Added

- Add blaze rod drops to desert blaze mobs
- Add Nomadic Tents mod to quest book
- Add packing tape to quest book

### Changed

- Fix resource pack not loading by default
- Hide everycomp's bbb trims due to missing textures
- Improve candle and soap recipes
- Add flower block tags to Deep Aether flowers
- Set Iron's scroll recycling chance to 100%
- Disable Better Days sleep animation due to conflict with Nomadic Tents
- Disable Botania shaders to fix rendering with Oculus shaders
- Blacklist Table Top blocks in carry on
- Reduce default Distant Horizons CPU usage

### Removed

- Remove No Hostiles Around Campfires mod due to high cpu usage

## [1.5.1] - 2025-07-27

### Removed

- Blast Travel Reborn (causes crash on server)

## [1.5] - 2025-07-27

### Added

- Mods
  - Blast Travel Reborn
  - Copper Tuff Backport
  - Diagonal Walls 
  - Happy Ghast Backport 
  - Nomadic Tents 
  - PVP Flagging 
  - Table Top Craft 

### Changed

- Made recipe for Bamboo Bee cheaper
- Made recipe for Redstone Sheep cheaper

- Mods updated
  - Applied Energistics 2
  - Balm
  - Building But Better
  - Cosmopolitan
  - Crafting Tweaks
  - Default Options
  - Distant Horizons
  - Ender IO
  - Every Compat (Wood Good)
  - FTB Library (Forge)
  - Fusion (Connected Textures)
  - GeckoLib
  - ImmediatelyFast
  - Integrated Dungeons and Structures
  - Integrated Dynamics
  - Lightman's Currency
  - Luki's Grand Capitals
  - Midnighttigger's Default Connected Textures
  - Mighty Mail
  - MineColonies
  - ModernFix
  - Moonlight Lib
  - Shoulder Surfing Reloaded
  - Simple Backups
  - Simple Voice Chat
  - Sophisticated Backpacks
  - Sophisticated Core
  - Sound Physics Remastered
  - Supplementaries
  - Visual Workbench [Forge & Fabric]
  - Waystones

## [1.4] - 2025-07-14

### Added

- Bind Alex's Caves biome treat to biome when left clicked on block due to starvation mechanics not being available
- EnderIO alloy recipes
- Made more blocks breakable by Iron's Spellbooks' spectral hammer
- Plastic waste sag mill recipe

- Mods
  - Ars Technica
  - After Life (with resource pack to remove WoW-style)
  - Cosmopolitan
  - Create Sounds of Steam
  - Diagonal Fences
  - Immersive Furniture
  - Immersive Machinery
  - Jumpy Boats
  - Noisium
  - Sophisticated Backpacks Create Integration
  - Structure Layout Optimizer
  - Tiny Alex's Caves Tweaks

### Changed

- Completely mute sounds when unfocused (added dynamic fps config file)
- Improve EnderIO and AE2 cable recipes to be less resource intensive
- Increase chances of villager mage spawning in evoker forts for villager bible quest line
- Rebalance pillager outpost generation

- Mods updated
  - Create 5 -> 6
  - and many many more...

### Removed

- Mods
  - Little Contraptions (incompatible with Create 6)

## [1.3.1] - 2025-06-14

### Changed

- Update Oculus config to use latest shaderpack

## [1.3] - 2025-06-14

### Changed

- Fix a bug where wilden dens are too common (introduced in 1.2)
- Fix a shader related bug where the client would crash when entering the end dimension
- Update shaderpacks and euphoria patcher
- Tweaks to structure placements
- Require campfires to be signalling to prevent mob spawns (this will allow mobs to spawn within buildings that generate with campfires)
- Improve tooltips for end remastered eye in the quest book

## [1.2] - 2025-05-31

### Added

- Cinder essence and nether cheese to piglin bartering.
- Elven Gateway structure (generates in meneglin and jungle biomes).
- Fungyss trade for wandering trader.
- Information pane for Supplementaries urn.
- Lunch basket to food & health quest book page.
- Many Create mixing recipes (mostly Ender IO compat).
- New custom music disc.
- Recipe to turn swamp daisies into dye.
- Runic deepslate ore distribution data.
- Several new Create milling recipes.
- Some EnderIO Alloys to IE alloy kiln.
- Various missing information and recipes to JEI.

- Mods
  - abnormals_delight-1.20.1-5.0.0
  - lootr-forge-1.20-0.7.35.91. Disabled by default. Edit config/lootr-common.toml server side to enable.

### Changed

- Allow Blazing Bamboo to have growth accelerated via AE2.
- Ancient cookie opens a portal instead of teleporting the player.
- Disable jukebox upgrade for mobs that spawn with backpack.
- Exclude Ratlantis and The Aether from peaceful surface mod.
- Fix Alchemist Cauldron and Firefly Jar not showing in JEI.
- Fix disable rooted boots artifact gamerule.
- Fix Eye of the Storm segments dropping shader bags.
- Fix default keepWallet default gamerule.
- Fix default no firetick gamerule.
- Fix sol valheim overlay collision.
- Improve Furnace / Blast Furnace / Smelter recipe compatibility.
- Limit idas ancient nether portal to ash barrens biome.
- Major overhaul to structure sets to improve structure placement and avoid collisions.
- Make cake slices, pancakes and carrat rats work with SoL Valheim.
- Make it so you can sneak-right click with lunch basket to cycle food.
- Prevent breaking a Clibano Furnace from crashing the game.
- Prevent mobs from burning near campfires.
- Replace cinder essence with blaze powder in alchemist cauldron recipe.
- Replace incubation fried egg with farmersdelight in EnderIO recipes.

- Mods updated
  - DistantHorizons-fabric-forge-2.3.2-b-1.20.1

And many more minor fixes and improvements.

## [1.1] - 2025-03-12

### Added

- Ancient Cookie - a food item that does random teleport
- Bounty Boards with two custom decrees, photography and hunting
- Bounty Hunter quest page
- Dragon nesting grounds in the Haze Mountain biome
- Make lanters wearable in curios slots and fix dynamic lighting for lantern on a stick
- Ore distribution graphs for all ores and dimensions

- Mods
  - oculus-flywheel-compat-forge1.20.1+1.1.4
  - Bountiful-6.0.4+1.20.1-forge
  - defaultoptions-forge-1.20-18.0.1
  - dynamiclightsreforged-1.20.1_v1.6.0
  - Kambrik-6.1.1+1.20.1-forge

### Changed

- Pet shop owner no longer trades emeralds for tiny coins
- Balance power conversion rates between FE, SU and compressed air
- Fix a bug where pre-set default options weren't applied on first launch
- Make bamboo spikes kills count as player kills
- Reduce FOV effect scale to 60%
- Replace EnderIO wheat flour with Create wheat flour
- Replace EnderIO powdered ores with Create crushed ores where possible
- Add glinted amethyst feature to amethyst biomes
- Enable glowstone mining for building wands
- Use DH in FEATURES mode in singleplayer (due to MC mem leak bug)
- Fixed bug that caused village loot chests to be empty
- Remove extra entities from frozen tower structure
- Improve surface amethyst cluster generation in amethyst and moonlight biomes

- Mods updated
  - amendments-1.20-1.2.18
  - balm-forge-1.20.1-7.3.17-all
  - barebackhorseriding-1.20.1-2.3
  - collective-1.20.1-7.92
  - connectivity-1.20.1-7.0
  - curios-forge-5.12.0+1.20.1
  - CyclopsCore-1.20.1-1.19.7
  - deep_aether-1.20.1-1.1.4
  - DistantHorizons
  - dynamic-fps-3.8.0+minecraft-1.20.0-forge
  - EnderIO-1.20.1-6.2.10-beta-all
  - ends_delight-2.5.1+forge.1.20.1
  - everycomp-1.20-2.7.18
  - exposure-1.20.1-1.7.9-forge
  - fusion-1.2.4-forge-mc1.20.1
  - ImmersiveEngineering-1.20.1-10.2.0-183
  - integrated_api-1.5.2+1.20.1-forge
  - IntegratedScripting-1.20.1-1.0.13
  - Kiwi-1.20.1-Forge-11.8.30
  - lightmanscurrency-1.20.1-2.2.4.3d
  - lithostitched-forge-1.20.1-1.4.4
  - minecolonies-1.20.1-1.1.814-snapshot
  - nohostilesaroundcampfire-1.20.1-7.2
  - rhino-forge-2001.2.3-build.10
  - Ribbits-1.20.1-Forge-3.0.4
  - moonlight-1.20-2.13.68-forge
  - SimpleRPC-Universal-4.0.0
  - sophisticatedbackpacks-1.20.1-3.23.5.1200
  - sophisticatedcore-1.20.1-1.2.18.885
  - supplementaries-1.20-3.1.16
  - trade-cycling-forge-1.20.1-1.0.17
  - villagernames-1.20.1-8.2

And many more minor fixes and improvements.

## [1.0] - 2025-02-18

- Initial release
