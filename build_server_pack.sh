#!/usr/bin/env bash
# Build bth-<version>-server-full.zip from bth-<version>-server.zip (run ./build_pack.sh first).
# Downloads the mods directly (tools/server_pack.py); PrismLauncher is not needed.

# Enable exit on error
set -e

# Get version from pack metadata
pack_version=$(grep -e "^version" pack.toml | cut -f3 -d' ' | tr -d '"')
bcc_version=$(grep -e "modpackVersion" config/bcc-common.toml | cut -f3 -d' ' | tr -d '"')

if [ "${pack_version}" != "${bcc_version}" ]; then
	echo "\n==> Error: version in pack.toml (${pack_version}) and config/bcc-common.toml (${bcc_version}) does not match\n"
	exit 1
fi

python3 tools/server_pack.py --version "${pack_version}"
