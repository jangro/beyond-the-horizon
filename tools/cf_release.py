#!/usr/bin/env python3
"""Upload a BTH release to CurseForge: the client pack plus the server pack as an additional file.

Matches earlier releases:
  - main file  bth-<v>.zip              display name "BTH <v>", release, Minecraft 1.20.1 + Forge
  - additional bth-<v>-server-full.zip  display name "BTH <v> - SERVER" (from build_server_pack.sh)
  - HTML changelog: "BTH <v> - <title>", a Changes list, and a link to the full CHANGELOG.md

The Changes list comes from the version's section in CHANGELOG.md unless --notes is given
(a file with one "- item" per line). Dry run by default; pass --upload to actually upload.
Needs CURSEFORGE_TOKEN in the environment (an API token from curseforge.com/account/api-tokens).

  python3 tools/cf_release.py --title "Mod updates and fixes"            # preview
  python3 tools/cf_release.py --title "Mod updates and fixes" --upload   # upload
"""
import argparse
import html
import json
import os
import re
import subprocess
import sys
import urllib.request

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PROJECT_ID = 1186743  # curseforge.com/minecraft/modpacks/bth-beyond-the-horizon
UPLOAD_URL = f"https://minecraft.curseforge.com/api/projects/{PROJECT_ID}/upload-file"
GAME_VERSIONS = [9990, 7498]  # Minecraft 1.20.1, Forge
CHANGELOG_URL = "https://github.com/jangro/beyond-the-horizon/blob/main/CHANGELOG.md"
SITE_API = f"https://www.curseforge.com/api/v1/mods/{PROJECT_ID}/files"
UA = "Mozilla/5.0 (Macintosh; Intel Mac OS X 14_0) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130 Safari/537.36"


def pack_version():
    with open(os.path.join(ROOT, "pack.toml")) as f:
        return re.search(r'^version\s*=\s*"([^"]+)"', f.read(), re.M).group(1)


def changelog_section(version):
    """Bullets and date of the '## [version] - date' section of CHANGELOG.md."""
    with open(os.path.join(ROOT, "CHANGELOG.md")) as f:
        text = f.read()
    m = re.search(rf"^## \[{re.escape(version)}\] - ([^\n]*)\n(.*?)(?=^## \[|\Z)", text, re.M | re.S)
    if not m:
        sys.exit(f"no '## [{version}]' section in CHANGELOG.md")
    # Earlier CurseForge changelogs are one "Changes" list with "Add X" / "Remove Y" items.
    items, section = [], ""
    for line in m.group(2).splitlines():
        if line.startswith("### "):
            section = line[4:].strip().lower()
        elif line.startswith("- "):
            item = line[2:].strip()
            if section == "added" and not item.startswith("Add"):
                item = "Add " + (item[0].lower() + item[1:] if item.startswith("New ") else item)
            items.append(item)
    return m.group(1).strip(), items


def notes_file(path):
    with open(path) as f:
        return [line.strip()[2:].strip() for line in f if line.strip().startswith("- ")]


def inline(text):
    """Escape for HTML, keeping **bold**, `code` and [text](url) from the markdown changelog."""
    text = html.escape(text, quote=False)
    text = re.sub(r"\*\*(.+?)\*\*", r"<strong>\1</strong>", text)
    text = re.sub(r"`([^`]+)`", r"<code>\1</code>", text)
    return re.sub(r"\[([^\]]+)\]\(([^)]+)\)",
                  r'<a href="\2" target="_blank" rel="nofollow">\1</a>', text)


def changelog_html(version, title, items):
    lis = "\n".join(f"<li>{inline(i)}</li>" for i in items)
    link = f'<a href="{CHANGELOG_URL}" target="_blank" rel="nofollow">{CHANGELOG_URL}</a>'
    return (f"<h1>BTH {html.escape(version)} - {html.escape(title)}</h1>\n<h3>Changes</h3>\n"
            f"<ul>\n{lis}\n</ul>\n<h3>Full changelog</h3>\n<p>{link}</p>")


def upload(token, path, metadata, required=True):
    """The new file's id; on failure exit, or return None when not required."""
    out = subprocess.run(
        ["curl", "-sS", "--fail-with-body", "-H", f"X-Api-Token: {token}",
         "--form-string", f"metadata={json.dumps(metadata)}", "-F", f"file=@{path}", UPLOAD_URL],
        capture_output=True, text=True)
    if out.returncode != 0:
        msg = f"upload of {os.path.basename(path)} failed: {(out.stdout or out.stderr).strip()[:300]}"
        if required:
            sys.exit(msg)
        print(msg)
        return None
    return json.loads(out.stdout)["id"]


def site_get(path):
    req = urllib.request.Request(f"{SITE_API}/{path}", headers={"User-Agent": UA, "Accept": "application/json"})
    with urllib.request.urlopen(req, timeout=30) as r:
        return json.load(r)["data"]


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--title", required=True, help='changelog headline, e.g. "Mod updates and fixes"')
    ap.add_argument("--notes", help="file with '- item' lines to use instead of the CHANGELOG.md section")
    ap.add_argument("--version", default=None, help="defaults to the version in pack.toml")
    ap.add_argument("--release-type", default="release", choices=["release", "beta", "alpha"])
    ap.add_argument("--upload", action="store_true", help="actually upload (default is a dry run)")
    args = ap.parse_args()

    version = args.version or pack_version()
    client = os.path.join(ROOT, f"bth-{version}.zip")
    server = os.path.join(ROOT, f"bth-{version}-server-full.zip")
    date, items = changelog_section(version)
    if args.notes:
        items = notes_file(args.notes)
    if not items:
        sys.exit("changelog has no items")
    body = changelog_html(version, args.title, items)

    problems = [f"missing {os.path.basename(p)}" for p in (client, server) if not os.path.exists(p)]
    if date.lower() == "unreleased":
        problems.append(f"CHANGELOG.md still says '## [{version}] - Unreleased'")
    tags = subprocess.run(["git", "-C", ROOT, "tag"], capture_output=True, text=True).stdout.split()
    if f"v{version}" not in tags and version not in tags:
        problems.append(f"no git tag v{version}")

    main_meta = {"changelog": body, "changelogType": "html", "displayName": f"BTH {version}",
                 "gameVersions": GAME_VERSIONS, "releaseType": args.release_type}
    server_meta = {"changelog": "", "changelogType": "text", "displayName": f"BTH {version} - SERVER",
                   "releaseType": args.release_type}  # parentFileID added after the main upload

    print(f"project {PROJECT_ID}, version {version}\n")
    for path, meta in ((client, main_meta), (server, server_meta)):
        size = f"{os.path.getsize(path) / 1e6:.0f} MB" if os.path.exists(path) else "MISSING"
        shown = {k: v for k, v in meta.items() if k != "changelog"}
        print(f"{os.path.basename(path)} ({size})\n  {json.dumps(shown)}")
    print(f"\nchangelog ({len(items)} items):\n{body}\n")
    for p in problems:
        print(f"WARNING: {p}")

    if not args.upload:
        print("dry run; pass --upload to upload")
        return
    if any(p.startswith("missing") for p in problems):
        sys.exit("refusing to upload with missing files")
    token = os.environ.get("CURSEFORGE_TOKEN")
    if not token:
        sys.exit("CURSEFORGE_TOKEN is not set")

    main_id = upload(token, client, main_meta)
    print(f"uploaded {os.path.basename(client)} -> file {main_id}")
    page = f"https://www.curseforge.com/minecraft/modpacks/bth-beyond-the-horizon/files/{main_id}"
    # The full server zip (~1 GB) is usually over the upload size limit (HTTP 413); try anyway.
    server_id = upload(token, server, dict(server_meta, parentFileID=main_id), required=False)
    if server_id is None:
        print(f"\nUPLOAD THE SERVER PACK MANUALLY: on {page}, add {os.path.basename(server)} as an "
              f"additional file named \"BTH {version} - SERVER\" and mark it as the server pack.")
        return
    print(f"uploaded {os.path.basename(server)} -> file {server_id} (additional file of {main_id})")
    print(page)

    # Earlier server packs show as hasServerPack on the parent; flag it if the API upload didn't.
    try:
        if not site_get(str(main_id)).get("hasServerPack"):
            print("NOTE: CurseForge does not list the server zip as a server pack yet (it may still be "
                  "processing); check the file page and mark it as the server pack if needed")
    except Exception as e:  # the site API is unofficial; never fail a finished upload over it
        print(f"could not check server pack status: {e}")


if __name__ == "__main__":
    main()
