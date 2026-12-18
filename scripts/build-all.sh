#!/usr/bin/env bash
# Manwha — build semua komponen (launcher + modul ColorOS + modul Dynamic Island).
# Pemakaian:
#   ./scripts/build-all.sh              # assembleDebug semua komponen
#   ./scripts/build-all.sh --release    # assembleRelease semua komponen
#   ./scripts/build-all.sh --clean      # clean dulu, lalu assembleDebug
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
TASK="assembleDebug"
DO_CLEAN=0

for arg in "$@"; do
    case "$arg" in
        --release) TASK="assembleRelease" ;;
        --clean) DO_CLEAN=1 ;;
        -h|--help)
            sed -n '2,7p' "$0" | sed 's/^# \?//'
            exit 0
            ;;
        *) echo "Argumen tidak dikenal: $arg (coba --help)" >&2; exit 2 ;;
    esac
done

# Komponen: "<label>|<path relatif terhadap root>"
COMPONENTS=(
    "Manwha Launcher|launcher"
    "Manwha ColorOS|modules/coloros"
    "Manwha Dynamic Island|modules/dynamicisland"
)

build_one() {
    local label="$1" dir="$2"
    local abs="$ROOT/$dir"

    if [[ ! -x "$abs/gradlew" ]]; then
        echo "✗ $label: gradlew tidak ditemukan / tidak executable di $dir" >&2
        return 1
    fi

    echo
    echo "════════════════════════════════════════════════════════"
    echo "▶ $label  ($dir)  →  $TASK"
    echo "════════════════════════════════════════════════════════"

    if [[ "$DO_CLEAN" == 1 ]]; then
        (cd "$abs" && ./gradlew clean)
    fi

    (cd "$abs" && ./gradlew "$TASK")

    local apk_dir="$abs/app/build/outputs/apk"
    if [[ -d "$apk_dir" ]]; then
        echo "── APK hasil:"
        find "$apk_dir" -name '*.apk' -printf '   %p (%s bytes)\n' 2>/dev/null || true
    fi
    echo "✓ $label selesai"
}

FAILED=0
for entry in "${COMPONENTS[@]}"; do
    label="${entry%%|*}"
    dir="${entry##*|}"
    if ! build_one "$label" "$dir"; then
        echo "✗ Gagal membangun: $label" >&2
        FAILED=1
        break
    fi
done

echo
if [[ "$FAILED" == 0 ]]; then
    echo "✓ Semua komponen Manwha berhasil dibangun."
else
    echo "✗ Build berhenti karena ada komponen yang gagal." >&2
fi
exit "$FAILED"
