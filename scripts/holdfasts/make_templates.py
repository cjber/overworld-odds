#!/usr/bin/env python3
"""Write the fort structure templates to src/main/resources/data/overworldodds/structure/holdfasts.

Each fort is laid out here block by block so the templates can be rebuilt and reviewed as text.
Run with --check to fail when a committed template differs from what this script writes.

Layout, in template coordinates (x east, y up, z south), on a 17 by 17 footprint:
  y 0      foundation and courtyard floor
  ring 0   curtain wall, y 1 to 5, merlons on y 6, arrow slits at y 4, gate in the south wall
  ring 1   firing step, solid to y 2, so a defender stands at y 3 with eyes level with the slits
"""

import argparse
import gzip
import io
import struct
import sys
from pathlib import Path

DATA_VERSION = 3955  # Minecraft 1.21.1
SIZE = 17
LAST = SIZE - 1
HEIGHT = 7
WALL_TOP = 5
SLIT_Y = 4
STEP_TOP = 2
GATE = range(7, 10)
GATE_TOP = 3
SLITS = (2, 5, 8, 11, 14)
LOOT_TABLE = "overworldodds:holdfasts/chests/fort_cache"
ROOT = Path(__file__).resolve().parent.parent.parent
OUT = ROOT / "src/main/resources/data/overworldodds/structure/holdfasts"


# NBT writer: just the tags a structure template uses.
def _name(value):
    data = value.encode()
    return struct.pack(">H", len(data)) + data


def _payload(tag, value):
    if tag == "int":
        return struct.pack(">i", value)
    if tag == "string":
        return _name(value)
    if tag == "compound":
        return b"".join(_named(k, *v) for k, v in value.items()) + b"\x00"
    if tag == "list":
        item_tag, items = value
        if not items:
            return b"\x00" + struct.pack(">i", 0)
        return bytes([TAG_IDS[item_tag]]) + struct.pack(">i", len(items)) + b"".join(
            _payload(item_tag, item) for item in items
        )
    raise ValueError(tag)


TAG_IDS = {"int": 3, "string": 8, "list": 9, "compound": 10}


def _named(name, tag, value):
    return bytes([TAG_IDS[tag]]) + _name(name) + _payload(tag, value)


def _string_compound(values):
    return {k: ("string", v) for k, v in sorted(values.items())}


def ring(x, z):
    """Distance in from the outer edge: 0 for the wall, 1 for the firing step."""
    return min(x, z, LAST - x, LAST - z)


def perimeter_index(x, z):
    """Position along the wall, clockwise from the north-west corner."""
    if z == 0:
        return x
    if x == LAST:
        return LAST + z
    if z == LAST:
        return 3 * LAST - x
    return 4 * LAST - z


def is_slit(x, z):
    if ring(x, z) != 0 or (x in (0, LAST) and z in (0, LAST)):
        return False
    along = x if z in (0, LAST) else z
    if z == LAST and along in GATE:
        return False
    return along in SLITS


def pick(options, x, y, z):
    """A fixed, even-looking mix of block variants, so rebuilding gives the same template."""
    return options[(x * 73 + y * 31 + z * 19 + x * z) % len(options)]


class Fort:
    def __init__(self, palette):
        self.palette = palette
        self.blocks = {}

    def set(self, x, y, z, name, nbt=None, **properties):
        self.blocks[(x, y, z)] = (name, tuple(sorted(properties.items())), nbt)

    def build(self):
        p = self.palette
        for x in range(SIZE):
            for z in range(SIZE):
                self.set(x, 0, z, *pick(p["foundation"] if ring(x, z) < 2 else p["floor"], x, 0, z))
                for y in range(1, HEIGHT):
                    self.set(x, y, z, "minecraft:air")
                r = ring(x, z)
                if r == 0:
                    self.wall(x, z)
                elif r == 1 and not (z == LAST - 1 and x in GATE):
                    self.set(x, 1, z, *pick(p["step_base"], x, 1, z))
                    self.set(x, STEP_TOP, z, p["step_top"])
        # The gate passage runs through the step ring on the south side.
        for x in GATE:
            self.set(x, 0, LAST - 1, *pick(p["floor"], x, 0, LAST - 1))
            self.set(x, 0, LAST, *pick(p["floor"], x, 0, LAST))
        # Two-stair flights up to the step on both sides of the gate, walkable without jumping.
        stair = dict(facing="south", half="bottom", shape="straight", waterlogged="false")
        for x in (GATE.start - 2, GATE.stop + 1):
            self.set(x, 1, LAST - 3, p["stairs"], **stair)
            self.set(x, 1, LAST - 2, p["step_top"])
            self.set(x, 2, LAST - 2, p["stairs"], **stair)
        self.courtyard()
        return self

    def wall(self, x, z):
        p = self.palette
        for y in range(1, WALL_TOP + 1):
            self.set(x, y, z, *pick(p["wall"], x, y, z))
        if is_slit(x, z):
            self.set(x, SLIT_Y, z, "minecraft:air")
        if perimeter_index(x, z) % 2 == 0:
            self.set(x, WALL_TOP + 1, z, *pick(p["wall"], x, WALL_TOP + 1, z))
        if z == LAST and x in GATE:
            for y in range(1, GATE_TOP + 1):
                self.set(x, y, z, "minecraft:air")
            self.set(x, 1, z, p["gate"], facing="south", in_wall="false", open="false", powered="false")

    def courtyard(self):
        p = self.palette
        # Lean-to against the north wall: posts, a slab roof and the stores beneath it.
        for x in (2, 14):
            for y in range(1, 4):
                self.set(x, y, 4, p["post"], axis="y")
        for x in range(2, 15):
            for z in range(2, 5):
                self.set(x, 4, z, p["roof"], type="bottom", waterlogged="false")
        self.set(5, 3, 3, "minecraft:lantern", hanging="true", waterlogged="false")
        self.set(11, 3, 3, "minecraft:lantern", hanging="true", waterlogged="false")
        self.set(8, 1, 2, "minecraft:chest", {"LootTable": ("string", LOOT_TABLE)}, facing="south", type="single", waterlogged="false")
        self.set(9, 1, 2, "minecraft:barrel", facing="up", open="false")
        self.set(7, 1, 2, "minecraft:crafting_table")
        self.set(3, 1, 2, "minecraft:hay_block", axis="y")
        self.set(3, 2, 2, "minecraft:hay_block", axis="x")
        self.set(4, 1, 2, "minecraft:hay_block", axis="z")
        self.set(13, 1, 2, p["log_pile"], axis="x")
        self.set(13, 1, 3, p["log_pile"], axis="x")
        self.set(13, 2, 2, p["log_pile"], axis="x")
        # A cold fire pit in the yard and lanterns by the stairs.
        self.set(8, 1, 9, "minecraft:campfire", facing="north", lit="false", signal_fire="false", waterlogged="false")
        for x in (3, 13):
            self.set(x, 1, LAST - 3, p["fence"], east="false", north="false", south="false", west="false", waterlogged="false")
            self.set(x, 2, LAST - 3, "minecraft:lantern", hanging="false", waterlogged="false")
        for x, y, z, name, props in p.get("extras", ()):
            self.set(x, y, z, name, **props)

    def nbt(self):
        palette, index, blocks = [], {}, []
        for (x, y, z), (name, props, nbt) in sorted(self.blocks.items(), key=lambda item: (item[0][1], item[0][2], item[0][0])):
            key = (name, props)
            if key not in index:
                index[key] = len(palette)
                entry = {"Name": ("string", name)}
                if props:
                    entry["Properties"] = ("compound", _string_compound(dict(props)))
                palette.append(entry)
            block = {"pos": ("list", ("int", [x, y, z])), "state": ("int", index[key])}
            if nbt:
                block["nbt"] = ("compound", {**nbt, "id": ("string", name)})
            blocks.append(block)
        root = {
            "DataVersion": ("int", DATA_VERSION),
            "size": ("list", ("int", [SIZE, HEIGHT, SIZE])),
            "palette": ("list", ("compound", palette)),
            "blocks": ("list", ("compound", blocks)),
            "entities": ("list", ("compound", [])),
        }
        raw = _named("", "compound", root)
        out = io.BytesIO()
        with gzip.GzipFile(fileobj=out, mode="wb", mtime=0) as handle:
            handle.write(raw)
        return out.getvalue()


def _variants(*names):
    return [(name,) for name in names]


HILL = {
    "foundation": _variants("minecraft:cobblestone", "minecraft:stone", "minecraft:cobblestone", "minecraft:andesite"),
    "floor": _variants("minecraft:gravel", "minecraft:cobblestone", "minecraft:coarse_dirt", "minecraft:gravel", "minecraft:stone"),
    "wall": _variants(
        "minecraft:stone_bricks",
        "minecraft:stone_bricks",
        "minecraft:mossy_stone_bricks",
        "minecraft:stone_bricks",
        "minecraft:cracked_stone_bricks",
        "minecraft:stone_bricks",
    ),
    "step_base": _variants("minecraft:cobblestone", "minecraft:stone_bricks"),
    "step_top": "minecraft:spruce_planks",
    "stairs": "minecraft:spruce_stairs",
    "gate": "minecraft:spruce_fence_gate",
    "post": "minecraft:spruce_log",
    "roof": "minecraft:spruce_slab",
    "log_pile": "minecraft:spruce_log",
    "fence": "minecraft:spruce_fence",
}

PLAINS = {
    "foundation": _variants("minecraft:cobblestone", "minecraft:cobblestone", "minecraft:mossy_cobblestone", "minecraft:stone"),
    "floor": _variants("minecraft:dirt_path", "minecraft:coarse_dirt", "minecraft:dirt_path", "minecraft:gravel", "minecraft:packed_mud"),
    "wall": _variants(
        "minecraft:cobblestone",
        "minecraft:cobblestone",
        "minecraft:mossy_cobblestone",
        "minecraft:cobblestone",
        "minecraft:stone",
    ),
    "step_base": _variants("minecraft:oak_planks", "minecraft:stripped_oak_log"),
    "step_top": "minecraft:oak_planks",
    "stairs": "minecraft:oak_stairs",
    "gate": "minecraft:oak_fence_gate",
    "post": "minecraft:oak_log",
    "roof": "minecraft:oak_slab",
    "log_pile": "minecraft:oak_log",
    "fence": "minecraft:oak_fence",
}


def plains_extras():
    """Timber frame on the inside face of the gate and a hay cart corner."""
    extras = []
    for x in (GATE.start - 1, GATE.stop):
        for y in range(1, GATE_TOP + 2):
            extras.append((x, y, LAST - 1, "minecraft:oak_log", {"axis": "y"}))
    for x in GATE:
        extras.append((x, GATE_TOP + 1, LAST - 1, "minecraft:oak_log", {"axis": "x"}))
    return extras


PLAINS["extras"] = plains_extras()

FORTS = {"hill_fort": HILL, "plains_fort": PLAINS}


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--check", action="store_true", help="fail if a committed template is out of date")
    args = parser.parse_args()
    stale = []
    for name, palette in FORTS.items():
        data = Fort(palette).build().nbt()
        path = OUT / f"{name}.nbt"
        if args.check:
            if not path.is_file() or path.read_bytes() != data:
                stale.append(path.name)
            continue
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(data)
        print(f"wrote {path.relative_to(ROOT)}")
    if stale:
        print(f"Out of date, run scripts/holdfasts/make_templates.py: {', '.join(stale)}", file=sys.stderr)
        sys.exit(1)


if __name__ == "__main__":
    main()