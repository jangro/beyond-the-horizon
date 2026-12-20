#!/usr/bin/env python3
"""Build bth-<v>-server-full.zip from bth-<v>-server.zip without PrismLauncher.

Does what importing the CurseForge server zip into Prism did: unpack overrides/, download every
file in manifest.json into its folder (mods/, resourcepacks/, shaderpacks/), and zip the result
together with manifest.json. Files are matched to the pack's packwiz metadata, so they come from
the same CurseForge CDN URLs, are checked against the pack's sha1 hashes, and are cached in
~/Library/Caches/bthdev (shared with tools/bthdev.py).

  python3 tools/server_pack.py              # version from pack.toml
  python3 tools/server_pack.py --version 1.13.2
"""
import argparse
import json
import os
import shutil
import sys
import zipfile

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import bthdev  # noqa: E402  (fetch, load_toml, REPO)

REPO = bthdev.REPO


def pack_version():
    return bthdev.load_toml(os.path.join(REPO, "pack.toml"))["version"]


def metafiles_by_file_id():
    """CurseForge file id -> (folder, packwiz metadata) for every metafile in the pack index."""
    out = {}
    index = bthdev.load_toml(os.path.join(REPO, "index.toml"))
    for entry in index["files"]:
        if not entry.get("metafile"):
            continue
        meta = bthdev.load_toml(os.path.join(REPO, entry["file"]))
        cf = meta.get("update", {}).get("curseforge")
        if cf:
            out[cf["file-id"]] = (os.path.dirname(entry["file"]), meta)
    return out


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--version", default=None)
    args = ap.parse_args()
    version = args.version or pack_version()

    src = os.path.join(REPO, f"bth-{version}-server.zip")
    out_dir = os.path.join(REPO, f"bth-{version}-server-output")
    out_zip = os.path.join(REPO, f"bth-{version}-server-full.zip")
    if not os.path.exists(src):
        sys.exit(f"{os.path.basename(src)} not found; run ./build_pack.sh first")

    shutil.rmtree(out_dir, ignore_errors=True)
    os.makedirs(out_dir)
    with zipfile.ZipFile(src) as z:
        manifest = json.loads(z.read("manifest.json"))
        prefix = manifest.get("overrides", "overrides").rstrip("/") + "/"
        for info in z.infolist():
            if info.is_dir() or not info.filename.startswith(prefix):
                continue
            dst = os.path.join(out_dir, info.filename[len(prefix):])
            os.makedirs(os.path.dirname(dst), exist_ok=True)
            with z.open(info) as r, open(dst, "wb") as w:
                shutil.copyfileobj(r, w)
            if info.filename.endswith(".sh"):
                os.chmod(dst, 0o755)
        with open(os.path.join(out_dir, "manifest.json"), "wb") as w:
            w.write(z.read("manifest.json"))

    metas = metafiles_by_file_id()
    missing = []
    for f in manifest["files"]:
        hit = metas.get(f["fileID"])
        if not hit:
            missing.append(f)
            continue
        folder, meta = hit
        dst = os.path.join(out_dir, folder, meta["filename"])
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        shutil.copy2(bthdev.fetch(meta), dst)
    if missing:
        sys.exit(f"manifest files without packwiz metadata (rerun ./build_pack.sh?): {missing}")

    if os.path.exists(out_zip):
        os.remove(out_zip)
    count = 0
    with zipfile.ZipFile(out_zip, "w", zipfile.ZIP_DEFLATED) as z:
        for root, dirs, files in os.walk(out_dir):
            dirs.sort()
            for name in sorted(files):
                path = os.path.join(root, name)
                rel = os.path.relpath(path, out_dir)
                if rel.startswith(os.path.join("mods", ".index")):
                    continue
                z.write(path, rel)
                count += 1
    print(f"{os.path.basename(out_zip)}: {count} files, {len(manifest['files'])} downloaded, "
          f"{os.path.getsize(out_zip) // 1_000_000} MB")


if __name__ == "__main__":
    main()
