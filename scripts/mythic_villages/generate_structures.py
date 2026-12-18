#!/usr/bin/env python3
"""Write the village templates, their pools and street processors to src/main/resources/data/overworldodds.

Each culture is drawn in its own module with the kit in piece.py; village.py adds the streets and pools.
Run with --check to fail when a committed file differs from what this script writes.
"""

import argparse
import gzip
import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent))

import egyptian  # noqa: E402
import hellenic  # noqa: E402
import japanese  # noqa: E402
import norse  # noqa: E402
from structures import template  # noqa: E402

ROOT = Path(__file__).resolve().parent.parent.parent
DATA = ROOT / "src/main/resources/data/overworldodds"


def files():
    """Every generated file, as path to contents."""
    found = {}
    for module in (hellenic, norse, egyptian, japanese):
        village = module.VILLAGE
        folder = f"mythic_villages/{village.culture}_village"
        for name, piece in village.pieces().items():
            found[DATA / f"structure/{folder}/{name}.nbt"] = template.encode(
                piece.size(), piece.finished(), piece.placed_entities()
            )
        for name, pool in village.pools().items():
            found[DATA / f"worldgen/template_pool/{folder}/{name}.json"] = _json(pool)
        found[DATA / f"worldgen/processor_list/mythic_villages/{village.culture}_streets.json"] = _json(
            village.processors()
        )
    return found


def _json(value):
    return (json.dumps(value, indent=2) + "\n").encode()


def _same(path, data):
    if not path.is_file():
        return False
    committed = path.read_bytes()
    if path.suffix == ".nbt":
        # Compare the contents: zlib builds may compress the same template differently.
        return gzip.decompress(committed) == gzip.decompress(data)
    return committed == data


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--check", action="store_true", help="fail if a committed file is out of date")
    args = parser.parse_args()
    generated = files()
    folders = {path.parent for path in generated if path.parent.name.endswith("_village")}
    left_over = [path for folder in folders if folder.is_dir() for path in folder.iterdir() if path not in generated]
    stale = [path for path, data in generated.items() if not _same(path, data)]
    if args.check:
        if stale or left_over:
            names = ", ".join(sorted(str(path.relative_to(DATA)) for path in stale + left_over))
            print(f"Out of date, run scripts/mythic_villages/generate_structures.py: {names}", file=sys.stderr)
            sys.exit(1)
        return
    for path in left_over:
        path.unlink()
    for path in stale:
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(generated[path])
        print(f"wrote {path.relative_to(ROOT)}")


if __name__ == "__main__":
    main()
