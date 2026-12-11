#!/usr/bin/env bash
set -euo pipefail

# Same revisions as the pinned DropSauce source, without changing this repo's Git tree.
root="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)"
path="$root/app/src/main/cpp/libjxl"
ref=5a7da83447212fe4900fc29ce97430b881caa67e
if [[ -f "$path/.manwha-source" && "$(cat "$path/.manwha-source")" == "$ref" ]] &&
   [[ -f "$path/CMakeLists.txt" && -f "$path/third_party/brotli/c/include/brotli/decode.h" &&
      -f "$path/third_party/highway/CMakeLists.txt" && -f "$path/third_party/skcms/skcms.h" ]]; then
    exit 0
fi

stage=$(mktemp -d)
trap 'rm -rf -- "$stage"' EXIT
fetch() {
    local repo=$1 sha=$2 destination=$3
    mkdir -p -- "$destination"
    curl --fail --silent --show-error --location --retry 2 \
        "https://codeload.github.com/$repo/tar.gz/$sha" | tar -xz --strip-components=1 -C "$destination"
}
fetch libjxl/libjxl "$ref" "$stage/libjxl"
fetch google/brotli db24a98aed38a16de78cc05ca15cdd8dc2a0d92d "$stage/libjxl/third_party/brotli"
fetch google/highway 457c891775a7397bdb0376bb1031e6e027af1c48 "$stage/libjxl/third_party/highway"
fetch google/skcms 96d9171c94b937a1b5f0293de7309ac16311b722 "$stage/libjxl/third_party/skcms"
printf '%s\n' "$ref" > "$stage/libjxl/.manwha-source"
if [[ -d "$path" ]]; then
    if [[ ! -f "$path/.manwha-source" ]]; then
        rmdir -- "$path" || { printf 'Move your existing libjxl checkout before running this script.\n' >&2; exit 1; }
    else
        rm -rf -- "$path"
    fi
fi
mv -- "$stage/libjxl" "$path"
