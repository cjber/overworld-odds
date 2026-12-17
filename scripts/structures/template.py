"""Writes structure template files: the same bytes for the same blocks on every run.

NBT compounds are dicts of name to (tag, value) and NBT lists are (item tag, items).
"""

import gzip
import io
import struct

DATA_VERSION = 3955  # Minecraft 1.21.1
TAG_IDS = {"byte": 1, "int": 3, "double": 6, "string": 8, "list": 9, "compound": 10}


def _name(value):
    data = value.encode()
    return struct.pack(">H", len(data)) + data


def _payload(tag, value):
    if tag == "byte":
        return struct.pack(">b", value)
    if tag == "int":
        return struct.pack(">i", value)
    if tag == "double":
        return struct.pack(">d", value)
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


def _named(name, tag, value):
    return bytes([TAG_IDS[tag]]) + _name(name) + _payload(tag, value)


def encode(size, blocks, entities=()):
    """The gzipped template for blocks {(x, y, z): (name, properties, block entity NBT or None)}.

    Entities are ((x, y, z), NBT) with fractional positions.
    """
    palette, index, entries = [], {}, []
    for (x, y, z), (name, properties, nbt) in sorted(
        blocks.items(), key=lambda item: (item[0][1], item[0][2], item[0][0])
    ):
        key = (name, tuple(sorted(properties.items())))
        if key not in index:
            index[key] = len(palette)
            entry = {"Name": ("string", name)}
            if properties:
                entry["Properties"] = ("compound", {k: ("string", v) for k, v in key[1]})
            palette.append(entry)
        block = {"pos": ("list", ("int", [x, y, z])), "state": ("int", index[key])}
        if nbt:
            block["nbt"] = ("compound", {**nbt, "id": nbt.get("id", ("string", name))})
        entries.append(block)
    root = {
        "DataVersion": ("int", DATA_VERSION),
        "size": ("list", ("int", list(size))),
        "palette": ("list", ("compound", palette)),
        "blocks": ("list", ("compound", entries)),
        "entities": (
            "list",
            (
                "compound",
                [
                    {
                        "pos": ("list", ("double", list(position))),
                        "blockPos": ("list", ("int", [int(c // 1) for c in position])),
                        "nbt": ("compound", nbt),
                    }
                    for position, nbt in entities
                ],
            ),
        ),
    }
    buffer = io.BytesIO()
    with gzip.GzipFile(fileobj=buffer, mode="wb", mtime=0) as file:
        file.write(_named("", "compound", root))
    return buffer.getvalue()
