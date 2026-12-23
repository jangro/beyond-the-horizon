# Update

To update all mods, run

```
./packwiz update --all
```


If there's a version change in Complementary Shaders, rename its config files to match new version. For example:
```
mv shaderpacks/ComplementaryReimagined_r5.2.2.zip.txt shaderpacks/ComplementaryReimagined_r5.2.3.zip.txt
mv shaderpacks/ComplementaryUnbound_r5.2.2.zip.txt shaderpacks/ComplementaryUnbound_r5.2.3.zip.txt
```

If there's a version change in resource packs, update options in config/defaultoptions/options.txt to match new version. For example:
```diff
--- kubejs/config/defaultoptions.txt.orig	2024-07-22 13:14:36
+++ kubejs/config/defaultoptions.txt	2024-07-22 13:12:27
@@ -13,8 +13,8 @@
 onboardAccessibility:false
 discrete_mouse_scroll:true

-resourcePacks:["vanilla","mod_resources","builtin/towntalk","Moonlight Mods Dynamic Assets","file/xali\u0027s Bushy Leaves v3.5.0.zip","file/Midnighttiggers-FCT-Default_1.20_V2.zip","file/Midnighttiggers-NT_CG-FCT-Default_1.17_V1.zip"]
-incompatibleResourcePacks:["builtin/towntalk","file/Midnighttiggers-FCT-Default_1.20_V2.zip","file/Midnighttiggers-NT_CG-FCT-Default_1.17_V1.zip"]
+resourcePacks:["vanilla","mod_resources","builtin/towntalk","Moonlight Mods Dynamic Assets","file/xali\u0027s Bushy Leaves v3.5.0.zip","file/Midnighttiggers-FCT-Default_1.20_V3.zip","file/Midnighttiggers-NT_CG-FCT-Default_1.17_V2.zip"]
+incompatibleResourcePacks:["builtin/towntalk","file/Midnighttiggers-FCT-Default_1.20_V3.zip","file/Midnighttiggers-NT_CG-FCT-Default_1.17_V2.zip"]

 soundCategory_master:0.5
 soundCategory_music:0.25
```

Pinned mods (`pin = true`) are skipped by `update --all` on purpose; see the changelog for why each one is pinned.

## Testing

`tools/bthdev.py` installs the pack into a Prism Launcher instance (`bth-dev`) and launches it straight into a test world (muted, voice chat off). Run `python3 tools/bthdev.py --help` for all commands.

```
python3 tools/bthdev.py setup --world-from "<instance>/<world>"   # once: create instance + test world template
python3 tools/bthdev.py test                                       # sync pack, launch, join world, report
python3 tools/bthdev.py test --fresh                               # same, but regenerate terrain
python3 tools/bthdev.py configdiff --diff                          # configs the game rewrote
```

After updating, check:
- `test` reports OK and lists no new errors (missing dependencies, KubeJS errors, "Unidentified mapping").
- "Unidentified mapping" lines mean blocks/items that existing worlds will lose. If a mod only renamed them, add a rule to `kubejs/startup_scripts/src/remap.js`; otherwise pin the mod or accept the loss.
- `configdiff` lists configs the game rewrote. A new mod version may move or reset keys; carry the pack's values over to the new format and commit the regenerated file.

## Releasing

Each step runs without prompts.

1. Set the version in `pack.toml` and `config/bcc-common.toml`, date the changelog section, commit, tag `v<version>` and push.
2. `./build_pack.sh` builds the client zip (`bth-<v>.zip`) and the CurseForge server zip (`bth-<v>-server.zip`) with packwiz.
3. `./build_server_pack.sh` builds the full server pack (`bth-<v>-server-full.zip`): it downloads every mod in the server zip's manifest (checked against the pack's hashes) and adds the overrides. No Prism Launcher needed.
4. `python3 tools/cf_release.py --title "<title>" --upload` uploads the client zip to CurseForge with the changelog (needs `CURSEFORGE_TOKEN`), then tries the full server zip as an additional file. That one is usually too large for the API (HTTP 413); the script then says so, and you upload it on the website as an additional file named "BTH <v> - SERVER", marked as server pack.
5. Stop the server, `bth-deploy -y bth-<v>-server-full.zip`, start the server.
