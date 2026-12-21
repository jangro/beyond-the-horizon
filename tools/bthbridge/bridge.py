#!/usr/bin/env python3
"""Command-line client for BTH Bridge (local dev mod; see README.md).

  bridge.py status                          game state, player, looking at, TPS/MSPT
  bridge.py cmd "locate structure ..."      run a command on the integrated server as the player (op 4)
  bridge.py chat "/dh debug"                send chat or a /command from the client (client commands too)
  bridge.py chatlog [--since N]             chat/system messages received by the client
  bridge.py look [--yaw Y] [--pitch P] [--dyaw D] [--dpitch D]
  bridge.py key key.forward hold --ticks 40 press|hold|release a key mapping (see `keys`)
  bridge.py key --release-all
  bridge.py keys                            key mapping names and their bound keys
  bridge.py hotbar 0-8
  bridge.py inv                             inventory contents
  bridge.py screen close|pause|widgets      close/pause the current screen, list its widgets
  bridge.py screen click "Proceed"          click a screen widget by its text
  bridge.py shot [out.png] [--no-hud]       screenshot of the game's own framebuffer
  bridge.py wait [--state world] [--screen Name] [--no-screen] [--ticks N] [--timeout S]
  bridge.py eval 'Utils.server.tickCount'   KubeJS snippet on the server (bindings: server, player, level, out)
  bridge.py eval -f snippet.js [--client]   ...from a file ('-' = stdin); --client runs in client scripts
  bridge.py quit                            close the game

The game directory defaults to the bth-dev Prism instance; override with --dir or BTH_GAME_DIR.
"""
import argparse
import json
import os
import sys
import time
import urllib.error
import urllib.request

DEFAULT_DIR = os.path.expanduser("~/games/minecraft/prismlauncher/bth-dev/minecraft")


def connection(game_dir):
    info = os.path.join(game_dir, "bthbridge.json")
    try:
        with open(info) as f:
            c = json.load(f)
    except FileNotFoundError:
        sys.exit(f"no {info}: is the game running with BTH Bridge installed?")
    try:
        os.kill(c["pid"], 0)
    except (ProcessLookupError, KeyError):
        sys.exit(f"{info} is stale (game process {c.get('pid')} is gone)")
    return c


def call(conn, endpoint, body=None, timeout=180):
    req = urllib.request.Request(
        f"http://127.0.0.1:{conn['port']}/{endpoint}",
        data=json.dumps(body or {}).encode(),
        headers={"X-Bridge-Token": conn["token"], "Content-Type": "application/json"},
        method="POST")
    try:
        with urllib.request.urlopen(req, timeout=timeout) as r:
            data = r.read()
            if r.headers.get("Content-Type") == "image/png":
                return data
            return json.loads(data)
    except urllib.error.HTTPError as e:
        try:
            msg = json.loads(e.read()).get("error")
        except Exception:
            msg = str(e)
        sys.exit(f"error {e.code}: {msg}")
    except urllib.error.URLError as e:
        sys.exit(f"cannot reach the bridge: {e.reason}")


def main():
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("--dir", default=os.environ.get("BTH_GAME_DIR", DEFAULT_DIR), help="game directory")
    sub = p.add_subparsers(dest="cmd", required=True)
    sub.add_parser("status")
    s = sub.add_parser("cmd"); s.add_argument("command")
    s = sub.add_parser("chat"); s.add_argument("text")
    s = sub.add_parser("chatlog"); s.add_argument("--since", type=int, default=0)
    s = sub.add_parser("look")
    for a in ("yaw", "pitch", "dyaw", "dpitch"):
        s.add_argument(f"--{a}", type=float)
    s = sub.add_parser("key")
    s.add_argument("name", nargs="?")
    s.add_argument("action", nargs="?", default="press", choices=["press", "hold", "release"])
    s.add_argument("--ticks", type=int)
    s.add_argument("--release-all", action="store_true")
    sub.add_parser("keys")
    s = sub.add_parser("hotbar"); s.add_argument("slot", type=int)
    sub.add_parser("inv")
    s = sub.add_parser("screen")
    s.add_argument("action", choices=["close", "pause", "widgets", "click"])
    s.add_argument("text", nargs="?")
    s = sub.add_parser("shot"); s.add_argument("path", nargs="?"); s.add_argument("--no-hud", action="store_true")
    s = sub.add_parser("wait")
    s.add_argument("--state", choices=["loading", "menu", "world"])
    s.add_argument("--screen")
    s.add_argument("--no-screen", action="store_true")
    s.add_argument("--ticks", type=int)
    s.add_argument("--timeout", type=float, default=60)
    s = sub.add_parser("eval")
    s.add_argument("code", nargs="?")
    s.add_argument("-f", "--file")
    s.add_argument("--client", action="store_true")
    sub.add_parser("quit")
    a = p.parse_args()

    conn = connection(a.dir)
    if a.cmd == "status":
        r = call(conn, "status")
    elif a.cmd == "cmd":
        r = call(conn, "command", {"cmd": a.command})
    elif a.cmd == "chat":
        r = call(conn, "chat", {"text": a.text})
    elif a.cmd == "chatlog":
        r = call(conn, "chatlog", {"since": a.since})
    elif a.cmd == "look":
        r = call(conn, "look", {k: v for k, v in vars(a).items() if k in ("yaw", "pitch", "dyaw", "dpitch") and v is not None})
    elif a.cmd == "key":
        if a.release_all:
            r = call(conn, "key", {"action": "releaseall"})
        else:
            if not a.name:
                sys.exit("key name required (see `bridge.py keys`)")
            body = {"key": a.name, "action": a.action}
            if a.ticks is not None:
                body["ticks"] = a.ticks
            r = call(conn, "key", body)
    elif a.cmd == "keys":
        r = call(conn, "keys")
    elif a.cmd == "hotbar":
        r = call(conn, "hotbar", {"slot": a.slot})
    elif a.cmd == "inv":
        r = call(conn, "inventory")
    elif a.cmd == "screen":
        body = {"action": a.action}
        if a.action == "click":
            if not a.text:
                sys.exit("screen click needs the widget text")
            body["text"] = a.text
        r = call(conn, "screen", body)
    elif a.cmd == "shot":
        png = call(conn, "screenshot", {"hud": not a.no_hud})
        path = a.path or os.path.join("/tmp", f"bthbridge-{int(time.time())}.png")
        with open(path, "wb") as f:
            f.write(png)
        r = {"saved": path}
    elif a.cmd == "wait":
        body = {"timeout": a.timeout}
        if a.state: body["state"] = a.state
        if a.screen: body["screen"] = a.screen
        if a.no_screen: body["noScreen"] = True
        if a.ticks: body["ticks"] = a.ticks
        r = call(conn, "wait", body, timeout=a.timeout + 30)
    elif a.cmd == "eval":
        if a.file:
            code = sys.stdin.read() if a.file == "-" else open(a.file).read()
        elif a.code is not None:
            code = a.code
        else:
            sys.exit("eval needs code or -f file")
        r = call(conn, "eval", {"code": code, "side": "client" if a.client else "server"})
    elif a.cmd == "quit":
        r = call(conn, "quit")
    print(json.dumps(r, indent=2))
    if isinstance(r, dict) and "error" in r:
        sys.exit(1)


if __name__ == "__main__":
    main()
