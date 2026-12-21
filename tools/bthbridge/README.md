# BTH Bridge

Local development only. **Never add this mod to the pack.**

A client-side Forge mod that lets tools on the same machine drive a running game over HTTP:
run commands and read their output, move and look, press keys, use screens, take screenshots of
the game's own framebuffer, and evaluate KubeJS code live on the server or client.

## Use

```sh
tools/bthdev.py test --keep                   # launch bth-dev and leave the game running
tools/bthbridge/bridge.py status              # state, position, what the player looks at, TPS/MSPT
tools/bthbridge/bridge.py cmd "locate structure irons_spellbooks:citadel"
tools/bthbridge/bridge.py eval 'level.getEntities().size()'
tools/bthbridge/bridge.py shot /tmp/game.png --no-hud
tools/bthbridge/bridge.py quit
```

`tools/bthdev.py sync` (and `test`, which syncs first) builds the jar when its sources changed and
installs it in the bth-dev instance, so the bridge is also there when bth-dev is started from Prism.
Pass `--no-bridge` to leave it out. Run `bridge.py --help` for every command.

## How it works

- Listens on `127.0.0.1` only, on a random port (or `BTH_BRIDGE_PORT`). The port, a per-run token
  and the game's pid are written to `<game dir>/bthbridge.json`, which is deleted on exit. Every
  request must send the token in the `X-Bridge-Token` header.
- Endpoints take a JSON POST body: `/status`, `/command`, `/chat`, `/chatlog`, `/look`, `/key`,
  `/keys`, `/hotbar`, `/inventory`, `/screen`, `/screenshot` (returns PNG), `/wait`, `/eval`, `/quit`.
- Work runs on the client thread, or on the integrated server thread for `/command` and server
  `/eval`. Commands run as the player with permission level 4, and their output is captured.
- `/eval` runs the snippet in KubeJS's own script context, with the same globals as a KubeJS script
  plus `server`, `player` and `level` (or `mc`, `player` and `level` with `--client`), and `out.print()`.
  The value of the last expression is returned.
- `/wait` completes on a client tick once its condition holds (state, screen, number of ticks).

## Build

`./build.sh` compiles with plain javac against Prism's Forge and Minecraft jars using SRG names, the
same way as `tools/bthtweaks`. The eval feature compiles against the KubeJS and Rhino jars in the
bth-dev instance.
