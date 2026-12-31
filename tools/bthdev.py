#!/usr/bin/env python3
"""Dev/test harness for Beyond the Horizon.

Keeps a dedicated Prism Launcher instance ("bth-dev") in sync with the packwiz
repo, launches it straight into a test world and reports whether it got there.

  tools/bthdev.py setup  [--world-from <instance>/<world>]   create instance + world template
  tools/bthdev.py sync   [--clean] [--no-bridge]             mirror the repo into the instance (+ BTH Bridge, tools/devmods)
  tools/bthdev.py test   [--fresh] [--no-sync] [--play N]    sync, launch, auto-join, report
                         [--no-bridge] [--keep]              leave out BTH Bridge, leave the game running
  tools/bthdev.py configdiff [--diff] [--all]                repo configs the game rewrote
  tools/bthdev.py baseline [--merge]                         accept last run's errors/rewrites as known

Mods are downloaded directly from the CurseForge CDN (also works for mods that
block third-party downloads), verified against the packwiz sha1 and cached in
~/Library/Caches/bthdev.
"""

import argparse
import configparser
import difflib
import fcntl
import gzip
import hashlib
import json
import os
import re
import shutil
import struct
import signal
import subprocess
import sys
import time
import tomllib
import urllib.parse
import urllib.request

REPO = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PRISM_DATA = os.path.expanduser("~/Library/Application Support/PrismLauncher")
PRISM_BIN = "/Applications/Prism Launcher.app/Contents/MacOS/prismlauncher"
CACHE = os.path.expanduser("~/Library/Caches/bthdev")
INSTANCE_ID = os.environ.get("BTHDEV_INSTANCE", "bth-dev")
WORLD = "BTHTest"
DEFAULT_JAVA = "/Library/Java/JavaVirtualMachines/temurin-21.jdk/Contents/Home/bin/java"
SYNC_STATE = ".bthdev-sync.json"
CONSOLE_LOG = os.path.join(CACHE, "console.log")
# Directories fully owned by the pack; wiped by `sync --clean`.
OWNED_DIRS = ["mods", "config", "defaultconfigs", "kubejs"]


def instances_root():
    cfg = configparser.ConfigParser(interpolation=None)
    cfg.read(os.path.join(PRISM_DATA, "prismlauncher.cfg"))
    d = cfg.get("General", "InstanceDir", fallback="instances")
    return d if os.path.isabs(d) else os.path.join(PRISM_DATA, d)


def instance_dir():
    return os.path.join(instances_root(), INSTANCE_ID)


def mc_dir():
    return os.path.join(instance_dir(), "minecraft")


def sha1(path):
    h = hashlib.sha1()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()


def load_toml(path):
    with open(path, "rb") as f:
        return tomllib.load(f)


# ---------------------------------------------------------------- setup

def cmd_setup(args):
    inst = instance_dir()
    pack = load_toml(os.path.join(REPO, "pack.toml"))
    os.makedirs(os.path.join(inst, "minecraft"), exist_ok=True)
    mmc = {
        "formatVersion": 1,
        "components": [
            {"uid": "org.lwjgl3", "version": "3.3.1", "dependencyOnly": True},
            {"uid": "net.minecraft", "version": pack["versions"]["minecraft"], "important": True},
            {"uid": "net.minecraftforge", "version": pack["versions"]["forge"]},
        ],
    }
    with open(os.path.join(inst, "mmc-pack.json"), "w") as f:
        json.dump(mmc, f, indent=4)
    cfg_path = os.path.join(inst, "instance.cfg")
    if not os.path.exists(cfg_path):
        with open(cfg_path, "w") as f:
            f.write("[General]\nConfigVersion=1.3\nInstanceType=OneSix\n"
                    f"name={INSTANCE_ID}\niconKey=flame\n"
                    "OverrideJavaLocation=true\nAutomaticJava=false\nIgnoreJavaCompatibility=true\n"
                    f"JavaPath={args.java}\n"
                    "OverrideMemory=true\nMinMemAlloc=2048\nMaxMemAlloc=12288\n")
    # Wrapper that tees the game's stdout/stderr (errors that never reach latest.log).
    os.makedirs(CACHE, exist_ok=True)
    wrapper = os.path.join(CACHE, "console-wrapper.sh")
    with open(wrapper, "w") as f:
        f.write('#!/bin/bash\n"$@" 2>&1 | tee "%s"\nexit ${PIPESTATUS[0]}\n' % CONSOLE_LOG)
    os.chmod(wrapper, 0o755)
    cfg = configparser.ConfigParser(interpolation=None)
    cfg.optionxform = str
    cfg.read(cfg_path)
    cfg["General"]["OverrideCommands"] = "true"
    cfg["General"]["WrapperCommand"] = wrapper
    with open(cfg_path, "w") as f:
        cfg.write(f, space_around_delimiters=False)
    print(f"instance: {inst}")

    tmpl = os.path.join(CACHE, "world-template")
    if args.world_from:
        src_inst, _, src_world = args.world_from.partition("/")
        src = os.path.join(instances_root(), src_inst, "minecraft", "saves", src_world)
        if not os.path.isdir(src):
            sys.exit(f"world not found: {src}")
        shutil.rmtree(tmpl, ignore_errors=True)
        shutil.copytree(src, tmpl, ignore=shutil.ignore_patterns("session.lock"))
        print(f"world template: {tmpl} (from {src})")
    elif not os.path.isdir(tmpl):
        print("warning: no world template yet; rerun with --world-from <instance>/<world>")


# ---------------------------------------------------------------- sync

def cf_url(file_id, filename):
    return (f"https://mediafilez.forgecdn.net/files/{file_id // 1000}/{file_id % 1000}/"
            + urllib.parse.quote(filename))


def fetch(meta):
    """Return a cached path to the file described by a packwiz metafile."""
    dl = meta["download"]
    if dl.get("hash-format") != "sha1":
        raise SystemExit(f"unsupported hash format for {meta['filename']}")
    want = dl["hash"]
    cached = os.path.join(CACHE, "files", want, meta["filename"])
    if os.path.exists(cached):
        return cached
    if dl.get("url"):
        url = dl["url"]
    else:
        cf = meta["update"]["curseforge"]
        url = cf_url(cf["file-id"], meta["filename"])
    os.makedirs(os.path.dirname(cached), exist_ok=True)
    tmp = cached + ".part"
    print(f"  download {meta['filename']}")
    req = urllib.request.Request(url, headers={"User-Agent": "bthdev/1.0"})
    with urllib.request.urlopen(req, timeout=120) as r, open(tmp, "wb") as f:
        shutil.copyfileobj(r, f)
    got = sha1(tmp)
    if got != want:
        os.remove(tmp)
        raise SystemExit(f"hash mismatch for {meta['filename']}: {got} != {want} ({url})")
    os.replace(tmp, cached)
    return cached


def copy_if_changed(src, dst):
    if os.path.exists(dst) and os.path.getsize(dst) == os.path.getsize(src) and sha1(dst) == sha1(src):
        return False
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    shutil.copy2(src, dst)
    return True


def cmd_sync(args):
    mc = mc_dir()
    if not os.path.isdir(mc):
        sys.exit("instance missing; run `tools/bthdev.py setup` first")
    subprocess.run(["./packwiz", "refresh"], cwd=REPO, check=True, stdout=subprocess.DEVNULL)
    if args.clean:
        for d in OWNED_DIRS:
            shutil.rmtree(os.path.join(mc, d), ignore_errors=True)

    index = load_toml(os.path.join(REPO, "index.toml"))
    expected = {}  # instance-relative path -> sha1
    changed = 0
    for entry in index["files"]:
        rel = entry["file"]
        src = os.path.join(REPO, rel)
        if entry.get("metafile"):
            meta = load_toml(src)
            if meta.get("side") == "server":
                continue
            d = os.path.dirname(rel) or "shaderpacks"
            dst_rel = os.path.join(d, meta["filename"])
            changed += copy_if_changed(fetch(meta), os.path.join(mc, dst_rel))
            expected[dst_rel] = meta["download"]["hash"]
        else:
            changed += copy_if_changed(src, os.path.join(mc, rel))
            expected[rel] = sha1(src)

    # BTH Bridge (local dev control mod, tools/bthbridge) is installed on every sync, built from
    # source when it changed, unless --no-bridge. It is never part of the pack itself.
    if not getattr(args, "no_bridge", False):
        jar = build_bridge()
        rel = os.path.join("mods", os.path.basename(jar))
        changed += copy_if_changed(jar, os.path.join(mc, rel))
        expected[rel] = sha1(jar)

    # Dev-only mods (tools/devmods/*.pw.toml, e.g. a world map) are always installed and are
    # never part of the pack itself.
    for rel, src, want in dev_mods():
        changed += copy_if_changed(src, os.path.join(mc, rel))
        expected[rel] = want

    # Drop any jar in mods/ the pack no longer lists, plus anything else a previous
    # sync installed that is gone now (mods generate files like resourcepacks too).
    removed = 0
    state_path = os.path.join(mc, SYNC_STATE)
    previous = {}
    if os.path.exists(state_path):
        with open(state_path) as f:
            previous = json.load(f)
    stale = {os.path.join("mods", n) for n in os.listdir(os.path.join(mc, "mods"))
             if n.endswith((".jar", ".disabled"))} if os.path.isdir(os.path.join(mc, "mods")) else set()
    stale |= set(previous)
    for rel in sorted(stale - set(expected)):
        path = os.path.join(mc, rel)
        if os.path.isfile(path):
            os.remove(path)
            print(f"  removed {rel}")
            removed += 1
    shutil.rmtree(os.path.join(mc, "mods", ".index"), ignore_errors=True)

    with open(state_path, "w") as f:
        json.dump(expected, f, indent=1, sort_keys=True)
    disable_dynamic_fps()
    print(f"sync: {len(expected)} files, {changed} updated, {removed} removed")


# ---------------------------------------------------------------- test

FATAL_PATTERNS = [
    r"Missing or unsupported mandatory dependencies",
    r"Mod loading has failed",
    r"Failed to complete lifecycle event",
    r"Exception in server tick loop",
    r"Crash report saved to",
    r"#@!@# Game crashed!",
    r"Minecraft has crashed",
    r"Loading errors encountered",
    r"Error loading mods",
    r"Failed to load level data",
    r"Caught error loading resourcepacks",
    r"LoadingErrorScreen",  # Forge's "Warning while loading mods" screen blocks quickplay
]
NOTEWORTHY = re.compile(
    r"/(ERROR|FATAL)\]|Mixin apply.*failed|MixinApplyError|InvalidInjectionException|"
    r"NoSuchMethodError|NoClassDefFoundError|requires .* or above|Missing data pack|Couldn't parse")


def game_pids():
    # Prism passes the game dir over stdin, but the natives path is on the command line.
    marker = os.path.join(instance_dir(), "natives")
    out = subprocess.run(["pgrep", "-f", re.escape(marker)], capture_output=True, text=True).stdout
    return {int(p) for p in out.split()}


def kill_game():
    pids = game_pids()
    for p in pids:
        try:
            os.kill(p, signal.SIGTERM)
        except ProcessLookupError:
            pass
    for _ in range(20):
        if not game_pids():
            return
        time.sleep(0.5)
    for p in game_pids():
        try:
            os.kill(p, signal.SIGKILL)
        except ProcessLookupError:
            pass


WINDOW_ID_JXA = """
ObjC.import('CoreGraphics');
function run(argv) {
  const pids = argv.map(Number);
  const list = ObjC.deepUnwrap(ObjC.castRefToObject($.CGWindowListCopyWindowInfo($.kCGWindowListOptionAll, 0)));
  let best = null;
  for (const w of list) {
    if (pids.includes(w.kCGWindowOwnerPID) && w.kCGWindowLayer === 0) {
      const a = w.kCGWindowBounds.Width * w.kCGWindowBounds.Height;
      if (!best || a > best.a) best = {id: w.kCGWindowNumber, a};
    }
  }
  return best ? String(best.id) : "";
}
"""


def screenshot_game(path):
    """Capture only the game window (never the rest of the desktop)."""
    pids = [str(p) for p in game_pids()]
    if not pids:
        return False
    wid = subprocess.run(["osascript", "-l", "JavaScript", "-e", WINDOW_ID_JXA, *pids],
                         capture_output=True, text=True).stdout.strip()
    if not wid:
        return False
    subprocess.run(["screencapture", "-x", "-o", "-l", wid, path], capture_output=True)
    return os.path.exists(path)


def restore_world(fresh, tmpl=None):
    tmpl = tmpl or os.path.join(CACHE, "world-template")
    if not os.path.isdir(tmpl):
        sys.exit("no world template; run setup --world-from <instance>/<world>")
    dst = os.path.join(mc_dir(), "saves", WORLD)
    shutil.rmtree(dst, ignore_errors=True)
    if fresh:
        # Keep level settings (seed, gamerules, datapacks) but throw away all terrain
        # and per-player state so spawn chunks and LODs regenerate with the new mods.
        drop = {"region", "entities", "poi", "DIM-1", "DIM1", "dimensions", "playerdata",
                "data", "stats", "advancements", "level.dat_old", "session.lock"}
        shutil.copytree(tmpl, dst, ignore=lambda d, names: [n for n in names if d == tmpl and n in drop])
    else:
        shutil.copytree(tmpl, dst, ignore=shutil.ignore_patterns("session.lock"))
    freeze_world_clock(dst)
    # The pack's server config defaults win over whatever the template world has saved.
    sc = os.path.join(dst, "serverconfig")
    os.makedirs(sc, exist_ok=True)
    for name in os.listdir(os.path.join(REPO, "defaultconfigs")):
        if name.endswith("-server.toml"):
            shutil.copy2(os.path.join(REPO, "defaultconfigs", name), os.path.join(sc, name))


# --- minimal NBT codec (enough to edit level.dat) ---------------------------------------
_NUM = {1: ">b", 2: ">h", 3: ">i", 4: ">q", 5: ">f", 6: ">d"}


def _nbt_read(b, i, t):
    if t in _NUM:
        n = struct.calcsize(_NUM[t])
        return struct.unpack_from(_NUM[t], b, i)[0], i + n
    if t in (7, 11, 12):
        n = struct.unpack_from(">i", b, i)[0]; i += 4
        fmt, w = {7: (">%db", 1), 11: (">%di", 4), 12: (">%dq", 8)}[t]
        return list(struct.unpack_from(fmt % n, b, i)), i + n * w
    if t == 8:
        n = struct.unpack_from(">H", b, i)[0]; i += 2
        return b[i:i + n].decode("utf-8"), i + n
    if t == 9:
        et, n = struct.unpack_from(">bi", b, i); i += 5
        out = []
        for _ in range(n):
            v, i = _nbt_read(b, i, et); out.append(v)
        return (et, out), i
    if t == 10:
        out = {}
        while True:
            ct = b[i]; i += 1
            if ct == 0:
                return out, i
            name, i = _nbt_read(b, i, 8)
            v, i = _nbt_read(b, i, ct)
            out[name] = (ct, v)
    raise ValueError(f"bad NBT tag {t}")


def _nbt_write(t, v):
    if t in _NUM:
        return struct.pack(_NUM[t], v)
    if t in (7, 11, 12):
        fmt = {7: ">%db", 11: ">%di", 12: ">%dq"}[t]
        return struct.pack(">i", len(v)) + struct.pack(fmt % len(v), *v)
    if t == 8:
        e = v.encode("utf-8")
        return struct.pack(">H", len(e)) + e
    if t == 9:
        et, items = v
        return struct.pack(">bi", et, len(items)) + b"".join(_nbt_write(et, x) for x in items)
    if t == 10:
        return b"".join(bytes([ct]) + _nbt_write(8, k) + _nbt_write(ct, x) for k, (ct, x) in v.items()) + b"\0"
    raise ValueError(f"bad NBT tag {t}")


def freeze_world_clock(world):
    """Noon, clear weather, no day/night or weather cycle, creative with cheats, and a new player
    in the test world."""
    path = os.path.join(world, "level.dat")
    b = gzip.decompress(open(path, "rb").read())
    root_name, i = _nbt_read(b, 1, 8)
    root, _ = _nbt_read(b, i, 10)
    data = root["Data"][1]
    rules = data.setdefault("GameRules", (10, {}))[1]
    rules["doDaylightCycle"] = (8, "false")
    rules["doWeatherCycle"] = (8, "false")
    data["DayTime"] = (4, 6000)
    for k in ("raining", "thundering"):
        data[k] = (1, 0)
    for k in ("rainTime", "thunderTime"):
        data[k] = (3, 0)
    data["clearWeatherTime"] = (3, 1000000)
    # Creative with cheats on, so testing doesn't need "Open to LAN" (which also stops the
    # game from pausing). The singleplayer host's own mode lives in Data.Player.
    data["allowCommands"] = (1, 1)
    data["GameType"] = (3, 1)
    if "Player" in data:
        # A new player at the template's position, so the pack hands out its starter items again
        # instead of everything the template's player had picked up.
        keep = ("DataVersion", "UUID", "Dimension", "Pos", "Rotation")
        player = {k: v for k, v in data["Player"][1].items() if k in keep}
        player["playerGameType"] = (3, 1)
        data["Player"] = (10, player)
    shutil.rmtree(os.path.join(world, "playerdata"), ignore_errors=True)
    out = bytes([10]) + _nbt_write(8, root_name) + _nbt_write(10, root)
    with open(path, "wb") as f:
        f.write(gzip.compress(out))
    for k in ("level.dat_old",):
        try:
            os.remove(os.path.join(world, k))
        except FileNotFoundError:
            pass


BASELINE = os.path.join(CACHE, "baseline.json")


def log_key(line):
    # Drop timestamp, normalise numbers/coords so repeated variants collapse.
    key = re.sub(r"^\[[^\]]*\] ", "", line).strip()
    key = re.sub(r"\d+", "#", key)
    return key[:300]


def noteworthy(log_lines):
    seen = {}
    for line in log_lines + kubejs_errors():
        if NOTEWORTHY.search(line) or line.startswith("kubejs/"):
            k = log_key(line)
            seen[k] = seen.get(k, 0) + 1
    return seen


def load_baseline():
    if os.path.exists(BASELINE):
        with open(BASELINE) as f:
            return json.load(f)
    return {"log": [], "config": {}}


def kubejs_errors():
    """ERROR/WARN lines from KubeJS's own logs (script and recipe problems)."""
    out = []
    for name in ("startup.log", "server.log", "client.log"):
        path = os.path.join(mc_dir(), "logs", "kubejs", name)
        if os.path.exists(path):
            with open(path, errors="replace") as f:
                out += [f"kubejs/{name}: " + re.sub(r"^\[[\d:]+\] ", "", l.rstrip())
                        for l in f if re.search(r"\[(ERROR|WARN)\]", l)]
    return out


def install_options(keep=False, sound=False):
    """Give the test instance the pack's default options.txt (as a new player gets), muted and
    without pause on lost focus.

    Writing it ourselves (instead of letting the Default Options mod copy it) lets us force
    master volume to 0 so test launches don't make noise.
    """
    mc = mc_dir()
    for name in ("optionsof.txt", "optionsshaders.txt"):
        if not keep:
            try:
                os.remove(os.path.join(mc, name))
            except FileNotFoundError:
                pass
    dst = os.path.join(mc, "options.txt")
    src = dst if keep and os.path.exists(dst) else os.path.join(REPO, "config", "defaultoptions", "options.txt")
    with open(src, encoding="utf-8") as f:
        lines = f.read().splitlines()
    if not sound:
        lines = [l for l in lines if not l.startswith("soundCategory_master:")]
        lines.append("soundCategory_master:0.0")
    # Left Control sneaks and Left Shift sprints (the pack default is the other way round).
    lines = [l for l in lines if not l.startswith(("key_key.sneak:", "key_key.sprint:"))]
    lines += ["key_key.sneak:key.keyboard.left.control:NONE", "key_key.sprint:key.keyboard.left.shift:NONE"]
    # Keep running when the window loses focus (switching to the terminal or editor mid-test).
    lines = [l for l in lines if not l.startswith("pauseOnLostFocus:")]
    lines.append("pauseOnLostFocus:false")
    # Xaero's World Map (tools/devmods) defaults to M, which FTB Chunks' map already uses.
    lines = [l for l in lines if not l.startswith("key_gui.xaero_open_map:")]
    lines.append("key_gui.xaero_open_map:key.keyboard.comma")
    with open(dst, "w", encoding="utf-8") as f:
        f.write("\n".join(lines) + "\n")
    if not sound:
        disable_voice_chat()
    toggle_voice_chat_jar(enabled=sound)


def set_lod_generation(enabled):
    """Distant Horizons generates LODs for the whole render distance, which keeps the CPU busy and
    slows tests down. Off, it only makes LODs of chunks that are loaded."""
    path = os.path.join(mc_dir(), "config", "DistantHorizons.toml")
    if not os.path.exists(path):
        return
    plan = "DISABLED"
    if enabled:
        with open(os.path.join(REPO, "config", "DistantHorizons.toml"), encoding="utf-8") as f:
            plan = re.search(r'^\s*generatorPlan = "(\w+)"', f.read(), re.M).group(1)
    with open(path, encoding="utf-8") as f:
        text = f.read()
    text, n = re.subn(r'^(\s*generatorPlan = )"\w+"', rf'\g<1>"{plan}"', text, flags=re.M)
    if n != 1:
        print("warning: generatorPlan not found in DistantHorizons.toml; LOD generation unchanged")
        return
    with open(path, "w", encoding="utf-8") as f:
        f.write(text)


def disable_dynamic_fps():
    """Keep the full frame rate when the window isn't focused; the pack lets Dynamic FPS lower it."""
    path = os.path.join(mc_dir(), "config", "dynamic_fps.json")
    if not os.path.exists(path):
        return
    with open(path, encoding="utf-8") as f:
        cfg = json.load(f)
    cfg["enabled"] = False
    with open(path, "w", encoding="utf-8") as f:
        json.dump(cfg, f, indent=2)
        f.write("\n")


def toggle_voice_chat_jar(enabled):
    """Voice chat 2.6 still starts its MicrophoneThread on singleplayer join with disabled=true,
    so muted runs don't load the mod at all. Nothing depends on it (only optional compat)."""
    mods = os.path.join(mc_dir(), "mods")
    for n in os.listdir(mods):
        if not n.startswith("voicechat-"):
            continue
        p = os.path.join(mods, n)
        if not enabled and n.endswith(".jar"):
            os.replace(p, p + ".disabled")
        elif enabled and n.endswith(".jar.disabled"):
            os.replace(p, p[: -len(".disabled")])


def disable_voice_chat():
    """Simple Voice Chat opens the microphone on world join even when muted, which switches
    Bluetooth headsets (AirPods) into low-quality headset mode. Turn it off in the test instance."""
    path = os.path.join(mc_dir(), "config", "voicechat", "voicechat-client.properties")
    want = {"disabled": "true", "onboarding_finished": "true"}
    lines = []
    if os.path.exists(path):
        with open(path, encoding="utf-8") as f:
            lines = f.read().splitlines()
    else:
        lines = ["config_version=1"]
    seen = set()
    for i, l in enumerate(lines):
        k = l.split("=", 1)[0]
        if k in want:
            lines[i] = f"{k}={want[k]}"
            seen.add(k)
    lines += [f"{k}={v}" for k, v in want.items() if k not in seen]
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write("\n".join(lines) + "\n")


def summarize_log(log_lines, limit, show_all=False):
    seen = noteworthy(log_lines)
    base = set(load_baseline()["log"])
    items = [(k, n) for k, n in seen.items() if show_all or k not in base]
    label = "all" if show_all else "new vs baseline"
    print(f"\n--- noteworthy log lines, {label}: {len(items)} unique (of {len(seen)}), showing {min(limit, len(items))} ---")
    for k, n in items[:limit]:
        print(f"{'%3dx ' % n if n > 1 else '     '}{k}")


def build_bridge():
    """Build tools/bthbridge if its jar is missing or older than its sources; return the jar path."""
    root = os.path.join(REPO, "tools", "bthbridge")
    srcs = [os.path.join(d, f) for d, _, fs in os.walk(os.path.join(root, "src")) for f in fs]
    srcs.append(os.path.join(root, "build.sh"))
    jars = [os.path.join(root, "build", f) for f in os.listdir(os.path.join(root, "build"))
            if f.endswith(".jar")] if os.path.isdir(os.path.join(root, "build")) else []
    if not jars or max(map(os.path.getmtime, srcs)) > os.path.getmtime(jars[0]):
        subprocess.run([os.path.join(root, "build.sh")], check=True, stdout=subprocess.DEVNULL)
        jars = [os.path.join(root, "build", f) for f in os.listdir(os.path.join(root, "build")) if f.endswith(".jar")]
    return jars[0]


def dev_mods():
    """Dev-only mods: [(instance-relative path, cached jar, sha1)] from tools/devmods/*.pw.toml."""
    root = os.path.join(REPO, "tools", "devmods")
    out = []
    for n in sorted(os.listdir(root)) if os.path.isdir(root) else []:
        if n.endswith(".pw.toml"):
            meta = load_toml(os.path.join(root, n))
            out.append((os.path.join("mods", meta["filename"]), fetch(meta), meta["download"]["hash"]))
    return out


def cmd_test(args):
    if not args.no_sync:
        cmd_sync(argparse.Namespace(clean=args.clean, no_bridge=args.no_bridge))
    else:
        for rel, src, _ in dev_mods():
            if copy_if_changed(src, os.path.join(mc_dir(), rel)):
                print(f"  installed {rel} (dev mod)")
        if args.no_bridge:
            for n in os.listdir(os.path.join(mc_dir(), "mods")):
                if n.startswith("bthbridge-") and n.endswith(".jar"):
                    os.remove(os.path.join(mc_dir(), "mods", n))
                    print(f"  removed mods/{n} (--no-bridge)")
    if game_pids():
        print("game already running for this instance; killing it")
        kill_game()
    # A Prism left over from a previous test run keeps stale instance settings in memory.
    subprocess.run(["pkill", "-f", f"prismlauncher --launch {INSTANCE_ID} "], capture_output=True)
    restore_world(args.fresh, args.template)
    install_options(keep=args.keep_options, sound=args.sound)
    set_lod_generation(args.lods)
    disable_dynamic_fps()
    # Extra jars (diagnostic mods etc.) live only for this run; the next sync prunes them.
    for jar in args.extra_mod or []:
        shutil.copy2(jar, os.path.join(mc_dir(), "mods", os.path.basename(jar)))
        print(f"extra mod: {os.path.basename(jar)}")

    mc = mc_dir()
    log = os.path.join(mc, "logs", "latest.log")
    crash_dir = os.path.join(mc, "crash-reports")
    crashes_before = set(os.listdir(crash_dir)) if os.path.isdir(crash_dir) else set()
    old_log_ino = os.stat(log).st_ino if os.path.exists(log) else None
    start = time.time()

    cmd = [PRISM_BIN, "--launch", INSTANCE_ID, "--world", WORLD]
    if args.offline:
        cmd += ["--offline", "Dev"]
    subprocess.Popen(cmd, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, start_new_session=True)
    print(f"launched {INSTANCE_ID} -> world {WORLD} ({'fresh' if args.fresh else 'existing'} terrain)")

    lines, pos = [], 0
    status, detail, t_join, t_started = None, "", None, None
    while status is None:
        time.sleep(2)
        now = time.time()
        # Minecraft rotates latest.log at startup; until the inode changes it is the previous
        # run's log (which can still be written to while that game shuts down).
        if os.path.exists(log) and os.stat(log).st_ino != old_log_ino:
            with open(log, "r", errors="replace") as f:
                f.seek(pos)
                new = f.read()
                pos = f.tell()
            for line in new.splitlines():
                lines.append(line)
                if t_join is None and re.search(r"joined the game", line):
                    t_join = now
                    print(f"joined world after {now - start:.0f}s; playing {args.play}s")
                for pat in FATAL_PATTERNS:
                    if re.search(pat, line):
                        status, detail = "CRASH", line.strip()
                        break
                if status:
                    break
        if t_started is None and game_pids():
            t_started = now
        if status:
            break
        new_crashes = (set(os.listdir(crash_dir)) if os.path.isdir(crash_dir) else set()) - crashes_before
        if new_crashes:
            status, detail = "CRASH", "crash report: " + ", ".join(sorted(new_crashes))
        elif t_join and now - t_join >= args.play:
            status = "OK"
        elif t_started and not game_pids():
            status, detail = "EXITED", "game process exited before success"
        elif not t_join and now - start > args.load_timeout:
            status, detail = "STUCK", f"no world join after {args.load_timeout}s"
        elif not t_started and now - start > 180:
            status, detail = "NOLAUNCH", "game process never started (check Prism / account)"

    if status in ("STUCK", "CRASH"):
        shot = os.path.join(CACHE, f"screen-{int(time.time())}.png")
        if screenshot_game(shot):
            detail += f"\nscreenshot: {shot}"
    time.sleep(3)  # let crash reports finish writing
    if args.keep and status == "OK":
        print("game left running (--keep); stop it with tools/bthbridge/bridge.py quit")
    else:
        kill_game()

    print(f"\n===== RESULT: {status} ({time.time() - start:.0f}s) =====")
    if detail:
        print(detail)
    new_crashes = sorted((set(os.listdir(crash_dir)) if os.path.isdir(crash_dir) else set()) - crashes_before)
    for c in new_crashes:
        path = os.path.join(crash_dir, c)
        print(f"\n--- {path} (head) ---")
        with open(path, errors="replace") as f:
            body = f.read().splitlines()
        # Description + exception + first stack frames are the useful part.
        out, started = [], False
        for l in body:
            if l.startswith("Description:"):
                started = True
            if started:
                out.append(l)
            if started and (l.startswith("A detailed walkthrough") or len(out) > 45):
                break
        print("\n".join(out))
    if status in ("CRASH", "EXITED") and os.path.exists(CONSOLE_LOG) and os.path.getmtime(CONSOLE_LOG) >= start:
        with open(CONSOLE_LOG, errors="replace") as f:
            con = f.read().splitlines()
        # Exceptions printed straight to the console, plus the tail.
        hits = [i for i, l in enumerate(con) if re.search(r"Exception|Error:|FATAL|Caused by", l)
                and "/WARN]" not in l and "/INFO]" not in l and "/DEBUG]" not in l]
        print(f"\n--- console ({CONSOLE_LOG}): first exception block + tail ---")
        if hits:
            i = hits[0]
            print("\n".join(con[i:i + 25]))
            print("...")
        print("\n".join(con[-15:]))
    elif status == "CRASH":
        # Show context after the fatal log line (e.g. the list of missing dependencies).
        for i, l in enumerate(lines):
            if detail.splitlines()[0] in l:
                print("\n".join(lines[i + 1:i + 20]))
                break
    summarize_log(lines, args.max_lines, args.all)
    mic = [l for l in lines if "MicrophoneThread" in l or "Failed to open microphone" in l]
    if mic and not args.sound:
        print(f"\nWARNING: something opened the microphone during the test:\n  " + mic[0][:200])
    print(f"\nlog: {log}")
    cmd_configdiff(argparse.Namespace(diff=False, all=args.all))
    sys.exit(0 if status == "OK" else 1)


# ---------------------------------------------------------------- configdiff

def cmd_configdiff(args):
    mc = mc_dir()
    state_path = os.path.join(mc, SYNC_STATE)
    if not os.path.exists(state_path):
        sys.exit("no sync state; run sync first")
    with open(state_path) as f:
        expected = json.load(f)
    changed, current = [], {}
    base = {} if getattr(args, "all", False) else load_baseline()["config"]
    for rel, want in sorted(expected.items()):
        if rel.startswith(("mods/", "resourcepacks/", "shaderpacks/")):
            continue
        dst = os.path.join(mc, rel)
        got = sha1(dst) if os.path.exists(dst) else "deleted"
        if got == want:
            continue
        current[rel] = [want, got]
        if base.get(rel) == [want, got]:
            continue  # same rewrite as the known-good baseline run
        changed.append((rel, "deleted by game" if got == "deleted" else "rewritten by game"))
    if getattr(args, "return_state", False):
        return current
    label = "all" if getattr(args, "all", False) else "new vs baseline"
    print(f"\n--- repo files changed by the game ({label}): {len(changed)} ---")
    for rel, why in changed:
        print(f"  {rel}: {why}")
        if args.diff and why.startswith("rewritten"):
            with open(os.path.join(REPO, rel), errors="replace") as a, open(os.path.join(mc, rel), errors="replace") as b:
                sys.stdout.writelines(difflib.unified_diff(
                    a.readlines(), b.readlines(), f"repo/{rel}", f"instance/{rel}", n=1))


def cmd_baseline(args):
    """Record the last run's noteworthy log lines and config rewrites as known/acceptable."""
    log = os.path.join(mc_dir(), "logs", "latest.log")
    with open(log, errors="replace") as f:
        keys = set(noteworthy(f.read().splitlines()))
    data = load_baseline() if args.merge else {"log": [], "config": {}}
    data["log"] = sorted(set(data["log"]) | keys)
    data["config"].update(cmd_configdiff(argparse.Namespace(diff=False, all=True, return_state=True)))
    os.makedirs(CACHE, exist_ok=True)
    with open(BASELINE, "w") as f:
        json.dump(data, f, indent=1)
    print(f"baseline: {len(data['log'])} log lines, {len(data['config'])} config rewrites -> {BASELINE}")


def main():
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    sub = p.add_subparsers(dest="cmd", required=True)
    s = sub.add_parser("setup")
    s.add_argument("--world-from", help="<instance-folder>/<world-folder> to use as test world template")
    s.add_argument("--java", default=DEFAULT_JAVA)
    s = sub.add_parser("sync")
    s.add_argument("--clean", action="store_true", help=f"wipe {', '.join(OWNED_DIRS)} first")
    s.add_argument("--no-bridge", action="store_true", help="leave out BTH Bridge (installed by default)")
    s = sub.add_parser("test")
    s.add_argument("--fresh", action="store_true", help="regenerate terrain (keep only level.dat settings)")
    s.add_argument("--template", help="world folder to copy as the test world instead of the cached template")
    s.add_argument("--extra-mod", action="append", help="jar to add to mods/ for this run only (repeatable)")
    s.add_argument("--clean", action="store_true")
    s.add_argument("--no-sync", action="store_true")
    s.add_argument("--offline", action="store_true", help="launch offline (player 'Dev')")
    s.add_argument("--keep-options", action="store_true", help="don't reset options.txt to pack defaults")
    s.add_argument("--sound", action="store_true", help="don't mute master volume or disable voice chat (mic)")
    s.add_argument("--lods", action="store_true", help="let Distant Horizons generate LODs like in the pack")
    s.add_argument("--play", type=int, default=90, help="seconds to stay in world after joining")
    s.add_argument("--no-bridge", action="store_true", help="leave out BTH Bridge (installed by default)")
    s.add_argument("--keep", action="store_true", help="leave the game running after a successful join")
    s.add_argument("--load-timeout", type=int, default=600)
    s.add_argument("--max-lines", type=int, default=60)
    s.add_argument("--all", action="store_true", help="don't filter against baseline")
    s = sub.add_parser("configdiff")
    s.add_argument("--diff", action="store_true")
    s.add_argument("--all", action="store_true", help="don't filter against baseline")
    s = sub.add_parser("baseline", help="accept last run's log noise/config rewrites as known")
    s.add_argument("--merge", action="store_true", help="add to existing baseline instead of replacing")
    args = p.parse_args()
    if args.cmd in ("setup", "sync", "test"):
        # One instance, one run: a second concurrent test would sync/launch over the first.
        os.makedirs(CACHE, exist_ok=True)
        lock = open(os.path.join(CACHE, "run.lock"), "w")
        try:
            fcntl.flock(lock, fcntl.LOCK_EX | fcntl.LOCK_NB)
        except BlockingIOError:
            sys.exit("another bthdev setup/sync/test is running on this instance")
    {"setup": cmd_setup, "sync": cmd_sync, "test": cmd_test, "configdiff": cmd_configdiff,
     "baseline": cmd_baseline}[args.cmd](args)


if __name__ == "__main__":
    main()
