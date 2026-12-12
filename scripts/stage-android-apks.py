#!/usr/bin/env python3
"""Stage standalone variant APKs from AGP metadata and measure ZIP payloads."""

import hashlib
import json
from pathlib import Path
import shutil
import sys
from zipfile import ZipFile

ABIS = {'arm64-v8a', 'armeabi-v7a', 'x86', 'x86_64'}


def payload(apk):
    with ZipFile(apk) as archive:
        entries = archive.infolist()
    native_assets = [entry for entry in entries if entry.filename.startswith('lib/') and entry.filename.endswith('.so')]
    cpu_set = {entry.filename.split('/')[1] for entry in native_assets}
    native_bytes = sum(entry.compress_size for entry in native_assets)
    return cpu_set, native_bytes


def main(metadata_path, output):
    metadata = json.loads(metadata_path.read_text())
    version = metadata['elements'][0]['versionName']
    builds = {}
    for apk in metadata['elements']:
        tags = apk['filters']
        abi = 'universal' if not tags else tags[0]['value']
        if tags and (len(tags) != 1 or tags[0]['filterType'] != 'ABI' or abi not in ABIS):
            raise ValueError(f'Unexpected standalone APK filter: {tags}')
        if abi in builds:
            raise ValueError(f'Duplicate APK for {abi}')
        source = metadata_path.parent / apk['outputFile']
        cpu_set, native_bytes = payload(source)
        expected = ABIS if abi == 'universal' else {abi}
        if cpu_set != expected:
            raise ValueError(f'{source.name}: expected native ABIs {expected}, got {cpu_set}')
        builds[abi] = (source, source.stat().st_size, native_bytes)
    if set(builds) != ABIS | {'universal'}:
        raise ValueError(f'Missing APK variants; got {set(builds)}')

    output.mkdir(parents=True, exist_ok=True)
    rows = ['| APK | Unduhan (MB) | Pustaka native terkompresi (MB) |', '|---|---:|---:|']
    checksums = []
    for abi in ['universal', *sorted(ABIS)]:
        source, total, native = builds[abi]
        name = f'Manwha-v{version}-debug-{abi}.apk'
        dest = output / name
        shutil.copyfile(source, dest)
        with dest.open('rb') as file:
            checksums.append(f'{hashlib.file_digest(file, "sha256").hexdigest()}  {name}')
        rows.append(f'| `{name}` | {total / 1_000_000:.2f} | {native / 1_000_000:.2f} |')
    report = '\n'.join(rows) + '\n'
    (output / 'apk-sizes.md').write_text(report)
    (output / 'SHA256SUMS.txt').write_text('\n'.join(checksums) + '\n')
    print(report)


if __name__ == '__main__':
    main(Path(sys.argv[1]), Path(sys.argv[2]))
