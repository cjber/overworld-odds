"""The Norse village: steep timber roofs, turf, smoke and a stave shrine over Fenrir's broken chains."""

import math

from piece import STEP, Piece, Roof, scatter
from village import Street, Village, guardian, merchant, pool_id

PATH = ["dirt_path", "dirt_path", "gravel", "dirt_path", "coarse_dirt"]
STONE = ["cobblestone", "cobblestone", "stone", "mossy_cobblestone", "andesite"]
BRICK = ["stone_bricks", "stone_bricks", "mossy_stone_bricks", "cracked_stone_bricks"]
SPRUCE = Roof("spruce_stairs", "spruce_slab", "spruce_planks")
DARK = Roof("dark_oak_stairs", "dark_oak_slab", "dark_oak_planks")
HOUSE_LOOT = "minecraft:chests/village/village_taiga_house"
CENTRE_LOOT = "overworldodds:mythic_villages/chests/norse"


def dragon(p, x, y, z, out):
    """A carved beam end: the ridge log runs on, rises in a stair and curls into a head."""
    inward = "south" if out == "north" else "north"
    dz = -1 if out == "north" else 1
    p.set(x, y, z, "dark_oak_log[axis=z]")
    p.set(x, y, z + dz, f"dark_oak_stairs[facing={inward}]")
    p.set(x, y + 1, z + dz, f"dark_oak_stairs[facing={out}]")


def window(p, x, y, z, face):
    """A glass pane in a wall that faces north, south, east or west, with open shutters either side."""
    dx, dz = STEP[face]
    p.set(x, y, z, "glass_pane")
    for side in (-1, 1):
        p.set(x + dx - dz * side, y, z + dz + dx * side, f"spruce_trapdoor[facing={face},open=true]")


def longhouse():
    """A hall under a steep roof with a smoke hole, a hearth down the middle and beds at the back."""
    p = Piece(11, 20)
    cx = 5
    p.entrance(cx, PATH)
    p.fill(cx - 1, 0, 1, cx + 1, 0, 2, PATH)
    p.base(1, 4, 9, 17, "spruce_planks", STONE)
    p.base(cx - 2, 1, cx + 2, 3, STONE, STONE)
    p.clear(1, 1, 4, 9, 12, 17)
    p.ring(1, 4, 9, 17, 1, 1, STONE)
    p.ring(1, 4, 9, 17, 2, 4, "spruce_planks")
    for z in (4, 7, 11, 14, 17):
        for x in (1, 9):
            p.fill(x, 1, z, x, 4, z, "spruce_log")
    ridge = p.gable(0, 3, 10, 18, 4, "z", "s", DARK, wall="spruce_planks", overhang=1)
    for z in range(8, 13):
        p.set(cx, ridge, z, "air")
    dragon(p, cx, ridge, 3, "north")
    dragon(p, cx, ridge, 18, "south")
    # Porch with its own small roof.
    for x in (cx - 2, cx + 2):
        p.fill(x, 1, 1, x, 2, 1, "spruce_log")
    p.gable(cx - 2, 1, cx + 2, 3, 3, "z", "ss", DARK)
    for x in (cx - 1, cx + 1):
        p.fill(x, 1, 4, x, 3, 4, "stripped_spruce_log")
    p.set(cx, 3, 4, "spruce_log[axis=x]")
    p.door(cx, 1, 4, "south", "spruce")
    p.set(cx - 2, 1, 3, "barrel[facing=up]")
    p.set(cx + 2, 1, 3, "lantern")
    p.set(cx + 2, 0, 3, "stone_bricks")
    for z in (6, 9, 13, 16):
        window(p, 1, 3, z, "west")
        window(p, 9, 3, z, "east")
    # Hearth, benches and tables down the middle.
    for z in (9, 12):
        p.set(cx, 0, z, "cobblestone")
        p.set(cx, 1, z, "campfire[facing=north]")
    p.fill(cx, 1, 8, cx, 1, 8, "stone_brick_slab")
    p.fill(cx, 1, 10, cx, 1, 11, "stone_brick_slab")
    p.fill(cx, 1, 13, cx, 1, 13, "stone_brick_slab")
    for z in (6, 10, 15):
        p.fill(3, 6, z, 7, 6, z, "stripped_spruce_log[axis=x]")
        p.set(cx - 2, 5, z, "lantern[hanging=true]")
        p.set(cx + 2, 5, z, "lantern[hanging=true]")
    for z in (7, 9, 11):
        p.set(3, 1, z, "spruce_stairs[facing=east]")
        p.set(7, 1, z, "spruce_stairs[facing=west]")
    p.bed(2, 1, 14, "south", "brown")
    p.bed(8, 1, 14, "south", "gray")
    p.fill(4, 1, 16, 6, 1, 16, "spruce_planks")
    p.chest(cx, 2, 16, "north", HOUSE_LOOT)
    p.set(2, 1, 5, "barrel[facing=up]")
    p.set(2, 1, 16, "barrel[facing=up]")
    p.set(8, 1, 5, "smoker[facing=west]")
    p.set(8, 1, 16, "composter")
    for z in (7, 12):
        p.set(2, 3, z, "red_wall_banner[facing=east]")
        p.set(8, 3, z, "red_wall_banner[facing=west]")
    p.resident(4, 1, 6, "butcher", "taiga")
    return p


def smithy():
    """A wide workshop with an open forge under a cross gable, a quench trough and a chimney."""
    p = Piece(13, 12)
    p.entrance(9, PATH)
    for x, z in ((9, 1), (9, 2), (9, 3), (9, 4), (8, 2), (10, 3), (8, 4)):
        p.set(x, 0, z, PATH)
    p.base(1, 5, 11, 10, "spruce_planks", BRICK)
    p.base(1, 1, 5, 4, STONE, STONE)
    p.clear(1, 1, 1, 11, 12, 10)
    p.ring(1, 5, 11, 10, 1, 1, BRICK)
    p.ring(1, 5, 11, 10, 2, 4, "spruce_planks")
    for x, z in ((1, 5), (5, 5), (11, 5), (1, 10), (5, 10), (8, 10), (11, 10), (1, 7), (11, 8)):
        p.fill(x, 1, z, x, 4, z, "dark_oak_log")
    for x in (1, 5):
        p.fill(x, 1, 1, x, 3, 1, "dark_oak_log")
    p.gable(0, 0, 6, 4, 3, "z", "ss", DARK)
    p.gable(0, 4, 12, 11, 4, "x", "ss", DARK, wall="spruce_planks", overhang=1)
    # Hearth against the hall wall with a stone chimney.
    p.fill(2, 1, 4, 4, 2, 4, BRICK)
    p.set(3, 1, 4, "blast_furnace[facing=south,lit=true]")
    p.fill(3, 3, 4, 3, 8, 4, BRICK)
    p.set(3, 9, 4, "stone_brick_wall")
    p.set(2, 3, 3, "lantern[hanging=true]")
    p.set(2, 1, 2, "anvil[facing=east]")
    p.fill(4, 0, 2, 4, 0, 3, "water")
    p.fill(4, -1, 2, 4, -1, 3, BRICK)
    for x, z in ((5, 2), (5, 3), (4, 1)):
        p.set(x, 0, z, "stone_bricks")
    p.set(2, 1, 3, "stone_brick_stairs[facing=west]")
    # Hall: door, windows, bed, chest and tools.
    p.door(9, 1, 5, "south", "spruce")
    for x in (7, 10):
        window(p, x, 3, 5, "north")
    for x in (3, 7, 9):
        window(p, x, 3, 10, "south")
    for z in (6, 9):
        window(p, 11, 3, z, "east")
    for x in (4, 8):
        p.fill(x, 5, 6, x, 5, 9, "dark_oak_log[axis=z]")
        p.set(x, 4, 7, "lantern[hanging=true]")
    p.bed(2, 1, 8, "east", "red")
    p.chest(10, 1, 9, "north", HOUSE_LOOT)
    p.set(10, 1, 6, "barrel[facing=up]")
    p.set(6, 1, 8, "spruce_stairs[facing=north]")
    p.set(7, 1, 8, "spruce_slab")
    p.set(8, 1, 8, "spruce_stairs[facing=north]")
    p.resident(4, 1, 2, "armorer", "taiga")
    return p


def boatyard():
    """A longship on trestles with a striped sail, and a boatwright's hut with nets and barrels."""
    p = Piece(15, 17)
    p.entrance(3, PATH)
    for z in range(1, 6):
        p.set(3, 0, z, PATH)
    for x, z in ((2, 3), (4, 4), (2, 5), (4, 2)):
        p.set(x, 0, z, "gravel")
    p.base(5, 3, 5, 3, "cobblestone", STONE)
    p.fill(5, 1, 3, 5, 2, 3, "spruce_fence")
    p.set(5, 3, 3, "lantern")
    # Hut at the back left under a hip roof.
    p.base(0, 6, 6, 12, "spruce_planks", STONE)
    p.clear(0, 1, 6, 6, 8, 12)
    p.ring(0, 6, 6, 12, 1, 1, STONE)
    p.ring(0, 6, 6, 12, 2, 2, "spruce_planks")
    for x, z in ((0, 6), (6, 6), (0, 12), (6, 12), (0, 9), (6, 9), (3, 12)):
        p.fill(x, 1, z, x, 2, z, "spruce_log")
    p.hip(0, 6, 6, 12, 3, "ss", SPRUCE, curl=True)
    p.door(3, 1, 6, "south", "spruce")
    for x in (1, 5):
        window(p, x, 2, 6, "north")
    for z in (8, 10):
        window(p, 6, 2, z, "east")
    p.set(3, 5, 9, "lantern[hanging=true]")
    p.bed(1, 1, 10, "south", "blue")
    p.set(5, 1, 7, "barrel[facing=up]")
    p.set(5, 1, 11, "barrel[facing=up]")
    p.chest(1, 1, 7, "south", HOUSE_LOOT)
    p.resident(3, 1, 8, "fisherman", "taiga")
    # The ship: hull rows from keel to gunwale, rising at bow and stern.
    cx = 10
    for z in range(1, 17):
        dz = abs(z - 8.5)
        half = 2 if dz <= 5.5 else 1 if dz <= 6.5 else 0
        top = 5 + max(0, int(dz - 3.5))
        for x in range(cx - min(half, 1), cx + min(half, 1) + 1):
            p.set(x, 3, z, "dark_oak_planks")
        for x in range(cx - half, cx + half + 1):
            p.set(x, 4, z, "spruce_planks")
        for x in {cx - half, cx + half}:
            p.fill(x, 5, z, x, top - 1, z, "spruce_planks")
            p.set(x, top, z, "dark_oak_planks")
        if half == 0:
            p.fill(cx, 5, z, cx, top - 1, z, "spruce_planks")
        if half == 2 and z % 2 == 0:
            colour = "red" if z % 4 == 0 else "yellow"
            p.set(cx - 3, 5, z, f"{colour}_wall_banner[facing=west]")
            p.set(cx + 3, 5, z, f"{colour}_wall_banner[facing=east]")
    dragon(p, cx, 9, 1, "north")
    p.set(cx, 10, 16, "dark_oak_fence")
    p.set(cx, 11, 16, "dark_oak_stairs[facing=north]")
    for z in (3, 8, 13):
        for x in (cx - 1, cx + 1):
            p.set(x, 0, z, "cobblestone")
            p.fill(x, 1, z, x, 2, z, "dark_oak_log")
        for x in (cx - 2, cx + 2):
            p.set(x, 0, z, "cobblestone")
            p.set(x, 1, z, "dark_oak_fence")
            p.set(x, 2, z, f"dark_oak_stairs[facing={'west' if x < cx else 'east'}]")
    for z in (4, 6, 11, 13):
        p.fill(cx - 1, 5, z, cx + 1, 5, z, "spruce_slab")
    for z in (2, 15):
        p.set(cx, 5, z, "lantern")
    # Mast, yard and striped sail.
    p.fill(cx, 5, 8, cx, 13, 8, "spruce_log")
    p.fill(cx - 4, 13, 8, cx + 4, 13, 8, "dark_oak_fence")
    p.set(cx, 14, 8, "spruce_fence")
    p.set(cx, 15, 8, "red_banner")
    for dx in range(-3, 4):
        if dx:
            for y in range(7, 13):
                p.set(cx + dx, y, 8, "red_wool" if dx % 2 else "white_wool")
    for dx in (-4, 4):
        p.set(cx + dx, 12, 8, "lantern[hanging=true]")
    # Timber stack and rope on the east edge.
    for z in (3, 4, 5, 6):
        p.set(14, 0, z, "coarse_dirt")
        p.set(13, 0, z, "coarse_dirt")
        p.set(14, 1, z, "spruce_log[axis=x]")
        p.set(13, 1, z, "spruce_log[axis=x]")
    for z in (4, 5):
        p.set(14, 2, z, "stripped_spruce_log[axis=x]")
        p.set(13, 2, z, "stripped_spruce_log[axis=x]")
    p.set(13, 0, 12, "coarse_dirt")
    p.set(13, 1, 12, "barrel[facing=up]")
    p.set(14, 0, 11, "coarse_dirt")
    p.set(14, 1, 11, "barrel[facing=up]")
    return p


def turf_house():
    """A hall dug half into the ground under a gabled turf roof, with a smoke hole over the fire pit."""
    p = Piece(11, 12)
    p.entrance(5, PATH)
    p.set(5, 0, 1, "air")
    p.set(5, -1, 1, "stone_bricks")
    p.clear(1, 0, 2, 9, 8, 10)
    p.fill(2, -3, 3, 8, -2, 9, STONE)
    p.fill(2, -1, 3, 8, -1, 9, "spruce_planks")
    p.ring(1, 2, 9, 10, -3, -1, STONE)
    p.ring(1, 2, 9, 10, 0, 1, STONE)
    p.ring(1, 2, 9, 10, 2, 2, "spruce_planks")
    for x, z in ((1, 2), (9, 2), (1, 10), (9, 10), (1, 6), (9, 6), (5, 10)):
        p.fill(x, 0, z, x, 2, z, "dark_oak_log")
    # Roof: turf stepping up from both long sides to a ridge, with plank gable ends.
    for x, top in enumerate((3, 3, 4, 4, 5, 6, 5, 4, 4, 3, 3)):
        for z in range(1, 12):
            for y in range(3, top + 1):
                if z in (1, 11):
                    p.set(x, y, z, "dark_oak_planks")
                else:
                    p.set(x, y, z, ["grass_block", "grass_block", "moss_block", "grass_block"][scatter(x, y, z) % 4])
            if z not in (1, 11) and scatter(x, top, z) % 3 == 0:
                p.set(x, top + 1, z, ["short_grass", "fern", "poppy", "dandelion"][scatter(x, top, z) % 4])
    p.fill(5, 3, 6, 5, 6, 6, "air")
    p.set(5, 7, 6, "air")
    for x, y, z in ((4, 5, 6), (6, 5, 6), (5, 6, 5), (5, 6, 7)):
        p.set(x, y, z, "stone_brick_slab")
    for x in (3, 7):
        p.fill(x, 1, 1, x, 2, 1, "dark_oak_log")
    p.set(5, 0, 0, PATH)
    # Door in a timber frame, small windows, beams and lanterns.
    for x in (4, 6):
        p.fill(x, 0, 2, x, 1, 2, "stripped_dark_oak_log")
    p.set(5, 2, 2, "dark_oak_log[axis=x]")
    p.set(5, -1, 2, "spruce_planks")
    p.door(5, 0, 2, "south", "spruce")
    for z in (4, 8):
        window(p, 1, 1, z, "west")
        window(p, 9, 1, z, "east")
    for x in (3, 7):
        p.fill(x, 2, 3, x, 2, 9, "spruce_log[axis=z]")
        p.set(x, 1, 6, "lantern[hanging=true]")
        p.set(x, 1, 3, "lantern[hanging=true]")
    # Fire pit, bed, loom, table and stores.
    p.fill(4, -1, 6, 6, -1, 6, STONE)
    p.set(5, 0, 6, "campfire[facing=north]")
    p.set(4, 0, 6, "stone_slab")
    p.set(6, 0, 6, "stone_slab")
    p.bed(2, 0, 7, "south", "green")
    p.set(8, 0, 4, "loom[facing=west]")
    p.chest(8, 0, 8, "west", HOUSE_LOOT)
    p.set(8, 0, 6, "barrel[facing=up]")
    p.set(2, 0, 4, "white_carpet")
    p.set(3, 0, 4, "white_carpet")
    p.set(4, 0, 8, "spruce_stairs[facing=east]")
    p.set(4, 0, 9, "spruce_slab")
    p.set(5, 0, 9, "spruce_slab")
    p.entity(7, 0, 8, "sheep")
    p.resident(5, 0, 4, "shepherd", "taiga")
    return p


def storehouse():
    """A granary on stilts: a plank store with a gallery, reached by two steps, under a steep roof."""
    p = Piece(11, 11)
    p.entrance(5, PATH)
    p.set(5, 0, 1, PATH)
    p.set(5, 1, 1, "spruce_stairs[facing=north]")
    p.clear(1, 1, 2, 9, 9, 9)
    for x, z in ((1, 2), (9, 2), (1, 5), (9, 5), (1, 9), (9, 9), (5, 9), (5, 5)):
        p.set(x, 0, z, "stone_bricks")
        p.fill(x, 1, z, x, 1, z, "dark_oak_log")
    p.fill(1, 2, 2, 9, 2, 9, "dark_oak_planks")
    p.ring(2, 3, 8, 9, 3, 5, "spruce_planks")
    for x, z in ((2, 3), (8, 3), (2, 9), (8, 9), (5, 3), (2, 6), (8, 6), (5, 9)):
        p.fill(x, 3, z, x, 5, z, "spruce_log")
    p.gable(0, 2, 10, 10, 5, "z", "ss", SPRUCE, wall="spruce_planks", overhang=1)
    for x in range(1, 10):
        if x != 5:
            p.set(x, 3, 2, "spruce_fence")
    for z in range(3, 10):
        p.set(1, 3, z, "spruce_fence")
        p.set(9, 3, z, "spruce_fence")
    p.set(3, 4, 2, "lantern")
    p.set(7, 4, 2, "lantern")
    p.door(5, 3, 3, "south", "spruce")
    for z in (5, 8):
        window(p, 2, 4, z, "west")
        window(p, 8, 4, z, "east")
    p.chest(7, 3, 8, "west", HOUSE_LOOT)
    for x, z in ((3, 4), (3, 5), (7, 4), (7, 5), (3, 8)):
        p.set(x, 3, z, "barrel[facing=up]")
    p.set(4, 3, 8, "hay_block[axis=x]")
    p.set(3, 3, 7, "hay_block[axis=z]")
    for z in (5, 8):
        p.fill(3, 6, z, 7, 6, z, "spruce_log[axis=x]")
        p.set(5, 5, z, "lantern[hanging=true]")
    return p


def hides(p, x0, z, width):
    """A drying frame: two posts, a rail and pelts hanging from it."""
    x1 = x0 + width - 1
    for x in range(x0, x1 + 1):
        p.set(x, 0, z, "coarse_dirt")
    for x in (x0, x1):
        p.fill(x, 1, z, x, 3, z, "spruce_log")
    for x in range(x0 + 1, x1):
        p.set(x, 3, z, "spruce_fence")
        p.set(x, 2, z, ["brown_wool", "white_wool", "light_gray_wool"][x % 3])


def tannery():
    """An open drying shed under a one-sided roof, with tanning pits, a cauldron and a small bedroom."""
    p = Piece(11, 12)
    p.entrance(5, PATH)
    for z in range(1, 4):
        p.set(5, 0, z, PATH)
    p.base(1, 4, 9, 11, ["coarse_dirt", "gravel", "packed_mud"], STONE)
    p.clear(1, 1, 4, 9, 7, 11)
    p.fill(5, 0, 7, 9, 0, 11, "spruce_planks")

    def roof_y(z):
        return 3 + (z - 4) // 2

    for x in range(0, 11):
        p.set(x, 3, 3, "spruce_slab[type=bottom]")
    for z in range(4, 12):
        for x in range(0, 11):
            p.set(x, roof_y(z), z, f"spruce_slab[type={'bottom' if (z - 4) % 2 == 0 else 'top'}]")
    for z in range(4, 12):
        if z in (4, 7, 10):
            p.fill(1, 1, z, 1, roof_y(z) - 1, z, "spruce_log")
        else:
            p.set(1, 1, z, "spruce_fence")
        p.fill(9, 1, z, 9, roof_y(z) - 1, z, "spruce_log" if z in (4, 7, 10) else "spruce_planks")
    for x in range(2, 9):
        p.fill(x, 1, 11, x, roof_y(11) - 1, 11, "spruce_planks")
    for x in (1, 3, 7):
        p.fill(x, 1, 4, x, 2, 4, "spruce_log")
    for z in range(7, 12):
        p.fill(5, 1, z, 5, roof_y(z) - 1, z, "spruce_planks")
    for x in range(6, 9):
        p.fill(x, 1, 7, x, roof_y(7) - 1, 7, "spruce_planks")
    p.door(5, 1, 9, "east", "spruce")
    p.bed(8, 1, 8, "south", "brown")
    p.chest(8, 1, 10, "north", HOUSE_LOOT)
    p.set(6, 1, 8, "barrel[facing=up]")
    p.set(7, 4, 9, "lantern[hanging=true]")
    p.resident(7, 1, 9, "leatherworker", "taiga")
    window(p, 9, 2, 8, "east")
    for x in (3, 7):
        p.fill(x, 3, 11, x, 4, 11, "glass_pane")
    for z in (5, 8):
        for x in (2, 3):
            p.set(x, -1, z, "spruce_planks")
            p.set(x, 0, z, "water")
        for x, zz in ((1, z), (4, z), (2, z - 1), (3, z - 1), (2, z + 1), (3, z + 1)):
            p.set(x, 0, zz, "spruce_planks")
    p.set(2, 1, 10, "cauldron")
    p.set(3, 1, 10, "barrel[facing=up]")
    for x, z in ((2, 5), (8, 5), (2, 7)):
        p.set(x, roof_y(z) - 1, z, "lantern[hanging=true]")
    hides(p, 0, 2, 5)
    hides(p, 6, 2, 5)
    return p


def watchtower():
    """A timber lookout: stilted legs around a ladder mast, a gallery and a room under a steep hip roof."""
    p = Piece(9, 9)
    p.entrance(4, PATH)
    for z in range(1, 4):
        p.set(4, 0, z, PATH)
    for x, z in ((1, 1), (7, 1), (1, 7), (7, 7), (4, 4)):
        p.set(x, 0, z, "cobblestone")
        p.fill(x, 1, z, x, 5, z, "dark_oak_log")
    for y in (2, 4):
        for i in range(2, 7):
            if not (y == 2 and i == 4):
                p.set(i, y, 1, "spruce_fence")
            p.set(i, y, 7, "spruce_fence")
            p.set(1, y, i, "spruce_fence")
            p.set(7, y, i, "spruce_fence")
    p.clear(0, 5, 0, 8, 12, 8)
    p.fill(0, 5, 0, 8, 5, 8, "dark_oak_planks")
    p.fill(4, 1, 3, 4, 5, 3, "ladder[facing=north]")
    p.set(4, 5, 4, "dark_oak_log")
    p.set(4, 3, 3, "ladder[facing=north]")
    p.set(3, 4, 3, "lantern[hanging=true]")
    p.set(5, 4, 5, "lantern[hanging=true]")
    # Room with a gallery around it.
    p.ring(1, 1, 7, 7, 6, 8, "spruce_planks")
    for x, z in ((1, 1), (7, 1), (1, 7), (7, 7), (4, 7), (1, 4), (7, 4)):
        p.fill(x, 6, z, x, 8, z, "dark_oak_log")
    for i in range(0, 9):
        for x, z in ((i, 0), (i, 8), (0, i), (8, i)):
            if (x, z) != (4, 0):
                p.set(x, 6, z, "spruce_fence")
    p.door(4, 6, 1, "south", "spruce")
    for x in (2, 6):
        window(p, x, 7, 1, "north")
        window(p, x, 7, 7, "south")
    for z in (3, 5):
        window(p, 1, 7, z, "west")
        window(p, 7, 7, z, "east")
    ridge = p.gable(0, 0, 8, 8, 8, "z", "Ss", DARK, wall="spruce_planks", overhang=1)
    dragon(p, 4, ridge, 1, "north")
    dragon(p, 4, ridge, 7, "south")
    p.fill(4, ridge + 1, 4, 4, ridge + 2, 4, "dark_oak_fence")
    p.set(4, ridge + 3, 4, "red_banner")
    p.bed(2, 6, 5, "north", "blue")
    p.set(6, 6, 3, "fletching_table")
    p.set(6, 7, 3, "lantern")
    p.chest(2, 6, 2, "east", HOUSE_LOOT)
    p.set(6, 6, 6, "barrel[facing=up]")
    p.set(2, 6, 6, "lantern")
    p.resident(5, 6, 5, "fletcher", "taiga")
    return p


def ground(p, cells, blocks=("coarse_dirt", "gravel", "podzol", "moss_block")):
    """Patches of worn ground at y 0."""
    for x, z in cells:
        p.set(x, 0, z, blocks[scatter(x, 0, z) % len(blocks)])


def runestone():
    """A carved standing stone ringed with fieldstones, with a lantern at its foot."""
    p = Piece(5, 5)
    ground(p, [(x, z) for x in range(5) for z in range(5) if (x, z) not in ((0, 0), (4, 0), (0, 4), (4, 4))])
    p.fill(2, 1, 2, 2, 2, 2, "stone_bricks")
    p.fill(2, 3, 2, 2, 3, 2, "chiseled_stone_bricks")
    p.set(2, 4, 2, "stone_brick_slab")
    p.fill(1, 1, 2, 1, 1, 2, "stone_brick_stairs[facing=west]")
    p.set(3, 1, 2, "mossy_stone_brick_stairs[facing=east]")
    p.set(2, 1, 3, "mossy_cobblestone")
    p.set(2, 1, 1, "cobblestone_wall")
    p.set(1, 1, 1, "lantern")
    p.set(1, 0, 1, "cobblestone")
    for x, z in ((0, 3), (4, 1), (3, 4)):
        p.set(x, 1, z, "mossy_cobblestone_slab")
    for x, z in ((3, 3), (1, 3)):
        p.set(x, 1, z, "fern")
    p.set(2, 1, 4, "short_grass")
    p.entrance(2, PATH)
    return p


def woodpile():
    """Split logs stacked under a lean-to, and a chopping block with a log beside it."""
    p = Piece(5, 5)
    ground(p, [(x, z) for x in range(5) for z in range(5) if (x + z) % 7 != 0])
    for z in (0, 1, 2):
        p.fill(0, 1, z, 3, 1, z, "spruce_log[axis=x]")
    for z in (0, 1):
        p.fill(0, 2, z, 3, 2, z, "stripped_spruce_log[axis=x]")
    p.fill(0, 3, 0, 3, 3, 0, "spruce_log[axis=x]")
    for x in (0, 3):
        p.fill(x, 1, 3, x, 3, 3, "spruce_fence")
    p.fill(0, 4, 0, 3, 4, 3, "spruce_slab")
    p.set(1, 3, 3, "lantern[hanging=true]")
    p.set(2, 1, 4, "stripped_oak_log")
    p.set(4, 1, 3, "spruce_log[axis=z]")
    p.entrance(4, PATH)
    return p


def sheep_pen():
    """A fenced yard with hay, a trough and a few sheep."""
    p = Piece(7, 6)
    ground(p, [(x, z) for x in range(7) for z in range(6)], ("coarse_dirt", "podzol", "grass_block", "gravel"))
    for x in range(7):
        for z in (0, 5):
            if (x, z) != (3, 0):
                p.set(x, 1, z, "spruce_fence")
    for z in range(1, 5):
        p.set(0, 1, z, "spruce_fence")
        p.set(6, 1, z, "spruce_fence")
    p.entrance(3, PATH, becomes="spruce_fence_gate")
    p.set(5, 1, 4, "hay_block")
    p.set(5, 1, 3, "hay_block")
    p.set(5, 2, 4, "hay_block")
    p.set(1, 1, 4, "spruce_trapdoor[facing=south,open=false,half=bottom]")
    p.set(1, 1, 1, "lantern")
    p.set(1, 0, 1, "cobblestone")
    p.entity(2, 1, 3, "sheep")
    p.entity(4, 1, 2, "sheep")
    return p


def fish_rack():
    """Two drying racks of stockfish on posts, with barrels and a lantern."""
    p = Piece(5, 5)
    ground(p, [(x, z) for x in range(5) for z in range(5) if (x * z) % 3 != 1], ("gravel", "coarse_dirt", "stone"))
    for z in (0, 3):
        for x in (0, 4):
            p.fill(x, 1, z, x, 3, z, "spruce_fence")
        for x in (1, 2, 3):
            p.set(x, 3, z, "spruce_fence")
            p.set(x, 2, z, "dried_kelp_block")
            p.set(x, 1, z, "air")
    p.set(2, 1, 4, "barrel[facing=up]")
    p.set(3, 1, 4, "barrel[facing=east]")
    p.set(1, 1, 1, "lantern")
    p.set(1, 0, 1, "cobblestone")
    p.entrance(2, PATH)
    return p


def garden():
    """Kale and root beds around a well of water, with a low fence and berry bushes."""
    p = Piece(7, 5)
    for x in range(7):
        for z in range(5):
            if (x, z) in ((0, 0), (6, 0), (0, 4), (6, 4)):
                continue
            p.set(x, 0, z, "coarse_dirt")
    for x in range(1, 6):
        for z in range(1, 4):
            if (x, z) == (3, 2):
                p.set(x, -1, z, "stone_bricks")
                p.set(x, 0, z, "water")
            else:
                p.set(x, 0, z, "farmland[moisture=7]")
                crop, age = (("carrots", 7), ("potatoes", 7), ("beetroots", 3))[(x + z) % 3]
                p.set(x, 1, z, f"{crop}[age={age}]")
    for x in range(7):
        for z in (0, 4):
            if x not in (0, 6) and x != 3:
                p.set(x, 1, z, "spruce_fence")
    p.set(0, 1, 2, "spruce_fence")
    p.set(6, 1, 2, "spruce_fence")
    p.set(0, 1, 1, "sweet_berry_bush[age=3]")
    p.set(6, 1, 3, "sweet_berry_bush[age=3]")
    p.set(2, 1, 0, "lantern")
    p.entrance(3, PATH)
    return p


def stall(p, x, z, north, wool, goods):
    """A five wide booth under a striped awning; north is True when it faces north into the square."""
    back = z + 2 if north else z
    front = z if north else z + 2
    mid = z + 1
    for i in range(5):
        for j in range(3):
            p.set(x + i, 0, z + j, "spruce_planks")
    for px in (x, x + 4):
        for pz in (back, front):
            p.fill(px, 1, pz, px, 3, pz, "spruce_fence")
    for j in range(3):
        for i, ys in enumerate(((4,), (4, 5), (5, 6), (4, 5), (4,))):
            for y in ys:
                p.set(x + i, y, z + j, wool[j % 2])
    for i in range(1, 4):
        p.fill(x + i, 1, back, x + i, 2, back, "spruce_planks")
    p.set(x + 2, 1, back, "overworldodds:norse_stall")
    p.set(x + 1, 1, back, "barrel[facing=up]")
    p.set(x + 3, 1, back, "hay_block")
    p.set(x + 2, 2, back, "spruce_planks")
    p.set(x + 1, 2, back, goods[0])
    p.set(x + 3, 2, back, goods[1])
    for i in (1, 3):
        p.set(x + i, 1, front, "spruce_slab[type=top]")
    p.set(x + 1, 2, front, goods[2])
    p.set(x + 3, 2, front, goods[3])
    p.set(x + 2, 4, mid, "lantern[hanging=true]")
    merchant(p, x + 2, 1, mid, "norse", "taiga")


def market():
    """A trading square round a bonfire: three striped hide-and-wool booths and a bell under a turf-edged roof."""
    p = Piece(17, 17)
    p.entrance(8, PATH)
    for x in range(17):
        for z in range(17):
            if ((x - 8) ** 2 + (z - 8) ** 2) ** 0.5 <= 7.7:
                p.set(x, 0, z, ["gravel", "coarse_dirt", "gravel", "podzol", "cobblestone"][scatter(x, 0, z) % 5])
    for i in range(0, 4):
        p.set(8, 0, i, PATH)
        p.set(i, 0, 8, PATH)
        p.set(16 - i, 0, 8, PATH)
        p.set(8, 0, 16 - i, PATH)
    p.jigsaw(0, 1, 8, "west", "street", "street", pool_id("norse", "streets"))
    p.jigsaw(16, 1, 8, "east", "street", "street", pool_id("norse", "streets"))
    p.jigsaw(8, 1, 16, "south", "street", "street", pool_id("norse", "streets"))
    p.clear(1, 1, 1, 15, 8, 15)
    # Bonfire in a stone ring with log seats and four lantern posts.
    for x in range(6, 11):
        for z in range(6, 11):
            if abs(x - 8) + abs(z - 8) <= 2:
                p.set(x, 0, z, "cobblestone" if (x + z) % 2 else "stone")
    p.set(8, 1, 8, "campfire[lit=true]")
    for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
        p.set(8 + dx, 1, 8 + dz, "cobblestone_wall")
        p.set(8 + 3 * dx, 1, 8 + 3 * dz, "stripped_spruce_log")
    for x, z in ((6, 6), (10, 6), (6, 10), (10, 10)):
        p.fill(x, 1, z, x, 3, z, "spruce_fence")
        p.set(x, 4, z, "lantern")
    stall(p, 1, 2, False, ("red_wool", "white_wool"), ("potted_fern", "potted_red_mushroom", "barrel[facing=up]", "potted_dandelion"))
    stall(p, 11, 2, False, ("blue_wool", "white_wool"), ("potted_spruce_sapling", "potted_blue_orchid", "hay_block", "barrel[facing=up]"))
    stall(p, 1, 11, True, ("brown_wool", "light_gray_wool"), ("potted_azure_bluet", "potted_fern", "barrel[facing=up]", "hay_block"))
    # Bell hung from a kingpost under a small gabled roof.
    for x in (11, 13):
        for z in (11, 13):
            p.set(x, 0, z, "cobblestone")
            p.fill(x, 1, z, x, 4, z, "spruce_fence")
    p.gable(10, 10, 14, 14, 5, "x", "s", SPRUCE, wall="spruce_planks", overhang=1)
    p.fill(12, 5, 12, 12, 6, 12, "spruce_fence")
    p.set(12, 4, 12, "spruce_planks")
    p.set(12, 3, 12, "bell[attachment=ceiling,facing=north]")
    p.set(12, 0, 13, "cobblestone")
    p.set(12, 1, 13, "cobblestone_wall")
    p.set(12, 2, 13, "potted_spruce_sapling")
    return p


def runestone_ring(p, cx, cz, radius):
    """Standing stones round the court, leaving the street lanes and the church side open."""
    for i in range(12):
        angle = 2 * math.pi * (i + 0.5) / 12
        x, z = round(cx + radius * math.cos(angle)), round(cz + radius * math.sin(angle))
        if z < 2 or z > 15 or abs(z - 12) <= 1:
            continue
        height = 3 if i % 2 else 4
        p.fill(x, 1, z, x, height, z, "stone_bricks" if i % 3 else "mossy_stone_bricks")
        p.set(x, height, z, "chiseled_stone_bricks")
        p.set(x, height + 1, z, "lantern" if i % 2 else "stone_brick_slab")
        p.set(x, 1, z, "cobblestone")


def chain_post(p, x, side):
    """A thick tarred post with a crossbeam over the court and a broken chain hanging towards Fenrir."""
    p.fill(x, 1, 9, x + side, 4, 9, "dark_oak_log")
    p.set(x, 5, 9, "dark_oak_slab")
    p.set(x + 2 * side, 4, 9, "dark_oak_fence")
    p.set(x + side, 5, 9, "dark_oak_slab")
    p.fill(x + 2 * side, 2, 9, x + 2 * side, 3, 9, "iron_chain")
    p.set(x + 2 * side, 1, 9, "iron_chain")
    p.set(x - side, 1, 8, "lantern")
    p.set(x - side, 0, 8, "stone_bricks")


def centre():
    """A round court of runestones with Fenrir in chains before a tiered stave church."""
    p = Piece(27, 27)
    cx = 13
    p.entrance(cx, PATH)
    p.clear(3, 1, 1, 23, 9, 19)
    p.clear(5, 1, 11, 21, 32, 25)
    for x in range(27):
        for z in range(21):
            if ((x - cx) ** 2 + (z - 10) ** 2) ** 0.5 <= 9.6:
                p.set(x, 0, z, ["gravel", "cobblestone", "gravel", "podzol", "coarse_dirt", "mossy_cobblestone"][scatter(x, 0, z) % 6])
    for x in range(11, 16):
        for z in range(7, 12):
            p.set(x, 0, z, "stone_bricks" if (x + z) % 2 else "cracked_stone_bricks")
    for z in range(0, 4):
        p.set(cx, 0, z, PATH)
    # Lanes round the church to the street joints.
    for x in range(0, 5):
        p.set(x, 0, 12, PATH)
        p.set(26 - x, 0, 12, PATH)
    for z in range(12, 27):
        p.set(4, 0, z, PATH)
        p.set(22, 0, z, PATH)
    for x in range(4, 23):
        p.set(x, 0, 26, PATH)
    p.jigsaw(0, 1, 12, "west", "street", "street", pool_id("norse", "streets"))
    p.jigsaw(26, 1, 12, "east", "street", "street", pool_id("norse", "streets"))
    p.jigsaw(cx, 1, 26, "south", "street", "street", pool_id("norse", "streets"))
    for x, z in ((3, 11), (23, 11), (3, 13), (23, 13), (5, 20), (21, 20), (8, 25), (18, 25)):
        p.set(x, 0, z, "cobblestone")
        p.fill(x, 1, z, x, 2, z, "spruce_fence")
        p.set(x, 3, z, "lantern")
    runestone_ring(p, cx, 10, 9)
    chain_post(p, 8, 1)
    chain_post(p, 18, -1)
    guardian(p, cx, 1, 9, "fenrir")
    # Church platform and nave floor.
    p.base(5, 13, 21, 25, BRICK, STONE)
    p.fill(8, 0, 15, 18, 0, 23, "spruce_planks")
    p.fill(11, 0, 11, 15, 0, 12, "spruce_planks")
    # Lower hall under a lean-to ring of roof.
    p.ring(7, 14, 19, 24, 1, 5, "spruce_planks")
    p.ring(7, 14, 19, 24, 1, 1, BRICK)
    p.corners(7, 14, 19, 24, 1, 5, "dark_oak_log")
    for x in (10, 16):
        for z in (14, 24):
            p.fill(x, 1, z, x, 5, z, "dark_oak_log")
    for z in (17, 21):
        for x in (7, 19):
            p.fill(x, 1, z, x, 5, z, "dark_oak_log")
    p.clear(13, 1, 14, 13, 2, 14)
    p.door(13, 1, 14, "south", "dark_oak")
    for x in (9, 17):
        window(p, x, 3, 14, "north")
        window(p, x, 3, 24, "south")
    for z in (16, 19, 22):
        window(p, 7, 3, z, "west")
        window(p, 19, 3, z, "east")
    p.hip(6, 13, 20, 25, 5, "ss", DARK, courses=3)
    # Nave under a steep gable, a narrower taller clerestory gable on the same ridge, side gables.
    p.ring(9, 16, 17, 22, 7, 10, "dark_oak_planks")
    p.corners(9, 16, 17, 22, 7, 10, "dark_oak_log")
    for x in (11, 13, 15):
        window(p, x, 9, 16, "north")
        window(p, x, 9, 22, "south")
    for z in (18, 20):
        window(p, 9, 9, z, "west")
        window(p, 17, 9, z, "east")
    nave = p.gable(8, 15, 18, 23, 11, "z", "Ss", DARK, wall="dark_oak_planks", overhang=1)
    p.gable(8, 18, 12, 20, 12, "x", "s", DARK, wall="dark_oak_planks", overhang=0)
    p.gable(14, 18, 18, 20, 12, "x", "s", DARK, wall="dark_oak_planks", overhang=0)
    top = p.gable(11, 17, 15, 21, nave - 2, "z", "S", SPRUCE, wall="spruce_planks", overhang=1)
    dragon(p, cx, nave, 15, "north")
    dragon(p, cx, nave, 23, "south")
    dragon(p, cx, top, 17, "north")
    dragon(p, cx, top, 21, "south")
    # Ridge turret with a sharp spire.
    p.fill(12, top, 18, 14, top + 2, 20, "spruce_planks")
    p.corners(12, 18, 14, 20, top, top + 2, "dark_oak_log")
    for z in (18, 20):
        p.set(cx, top + 1, z, "glass_pane")
    p.hip(12, 18, 14, 20, top + 3, "S", DARK)
    p.fill(cx, top + 5, 19, cx, top + 8, 19, "dark_oak_log")
    p.fill(cx, top + 9, 19, cx, top + 11, 19, "dark_oak_fence")
    p.set(cx, top + 12, 19, "red_banner")
    # Front porch.
    for x in (11, 15):
        p.fill(x, 1, 11, x, 3, 11, "dark_oak_log")
    porch = p.gable(10, 11, 16, 13, 4, "z", "s", DARK, wall="spruce_planks", overhang=0)
    dragon(p, cx, porch, 11, "north")
    p.set(11, 3, 12, "lantern[hanging=true]")
    # Inside: pews, a candlelit altar and the shrine chest at the back.
    for z in (17, 19):
        for x in (10, 11, 15, 16):
            p.set(x, 1, z, "spruce_stairs[facing=south]")
    for x, z in ((8, 15), (18, 15), (8, 23), (18, 23), (13, 17)):
        p.set(x, 1, z, "lantern")
    p.set(cx, 1, 22, "chiseled_stone_bricks")
    p.chest(cx, 1, 23, "north", CENTRE_LOOT)
    for x in (12, 14):
        p.set(x, 1, 23, "lantern")
    return p



HOUSES = {
    "longhouse": (longhouse(), 3),
    "smithy": (smithy(), 2),
    "boatyard": (boatyard(), 2),
    "turf_house": (turf_house(), 3),
    "storehouse": (storehouse(), 2),
    "tannery": (tannery(), 2),
    "watchtower": (watchtower(), 1),
}
VILLAGE = Village(
    "norse",
    Street(PATH, ["cobblestone_wall", "spruce_fence", "lantern"], "spruce_planks"),
    centre(),
    market(),
    HOUSES,
    {
        "runestone": (runestone(), 2),
        "woodpile": (woodpile(), 2),
        "sheep_pen": (sheep_pen(), 2),
        "fish_rack": (fish_rack(), 2),
        "garden": (garden(), 2),
    },
)
