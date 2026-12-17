"""The Hellenic village: columned temples, whitewash and low tiled roofs, with the Minotaur before its temple."""

import math

from piece import Piece, Roof
from village import Street, Village, guardian, merchant, pool_id

PATH = ["stone_bricks", "andesite", "smooth_stone", "polished_andesite", "stone_bricks"]
PAVE = ["smooth_stone", "smooth_stone", "stone_bricks", "polished_andesite"]
STONE = ["stone_bricks", "stone", "andesite", "stone_bricks"]
BRICK = Roof("brick_stairs", "brick_slab", "bricks")
GRANITE = Roof("granite_stairs", "granite_slab", "granite")
HOUSE_LOOT = "minecraft:chests/village/village_plains_house"


def column(p, x, z, y0, y1):
    """A fluted shaft with a capital."""
    p.fill(x, y0, z, x, y1 - 1, z, "quartz_pillar")
    p.set(x, y1, z, "chiseled_quartz_block")


def lamp(p, x, z, y=1):
    """A short stone post with a lantern on top."""
    p.fill(x, y, z, x, y + 1, z, "stone_brick_wall")
    p.set(x, y + 2, z, "lantern")


def pave(p, x0, z0, x1, z1, mix=PAVE):
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            p.set(x, 0, z, mix)


def shutters(p, x, y, z, side, wood="warped"):
    """A pane window with open shutters on both sides, in a wall facing side."""
    dx, dz = {"north": (1, 0), "south": (1, 0), "east": (0, 1), "west": (0, 1)}[side]
    ox, oz = {"north": (0, -1), "south": (0, 1), "east": (1, 0), "west": (-1, 0)}[side]
    p.set(x, y, z, "glass_pane")
    for sign in (-1, 1):
        p.set(x + sign * dx + ox, y, z + sign * dz + oz, f"{wood}_trapdoor[facing={side},half=bottom,open=true]")


def statue(p, x, z, y=1):
    """A figure on a plinth."""
    p.set(x, y, z, "stone_bricks")
    p.set(x, y + 1, z, "quartz_pillar")
    p.set(x, y + 2, z, "diorite_wall")
    p.set(x, y + 3, z, "chiseled_quartz_block")
    p.set(x, y + 4, z, "quartz_slab[type=bottom]")


def meander_ring(p, cx, cz, radii):
    """Rings of dark brick in the paving, a labyrinth around the guardian's spot."""
    for x in range(p.width):
        for z in range(1, p.depth):
            d = ((x - cx) ** 2 + (z - cz) ** 2) ** 0.5
            if any(abs(d - r) < 0.55 for r in radii) and p.name(x, 0, z):
                p.set(x, 0, z, "terracotta")


MAZE = [
    "#.#####",
    "#.....#",
    "#####.#",
    "#...#.#",
    "#.#.#.#",
    "#.#...#",
    "#.#####",
]


def maze(p, x0, z0, mirror=False):
    """A low hedge labyrinth: leaves on grass, gravel walks."""
    for dz, row in enumerate(MAZE):
        for dx, ch in enumerate(row[::-1] if mirror else row):
            x, z = x0 + dx, z0 + dz
            p.set(x, 0, z, "grass_block" if ch == "#" else "gravel")
            if ch == "#":
                p.set(x, 1, z, "azalea_leaves" if (x + z) % 5 else "flowering_azalea_leaves")


def centre():
    """A walled precinct: a gateway, hedge labyrinths in the forecourt, and the Minotaur's temple on a stepped base."""
    p = Piece(27, 27)
    cx = 13
    p.entrance(cx, PATH)
    p.clear(1, 1, 1, 25, 7, 7)
    p.clear(4, 1, 8, 22, 18, 24)
    pave(p, 2, 1, 24, 7)
    pave(p, 1, 8, 25, 26)
    pave(p, 9, 0, 17, 0)
    for z in range(0, 3):
        p.set(cx, 0, z, PATH)
    # Court and lanes to the street joints.
    p.base(4, 8, 22, 24, "stone_bricks", STONE)
    for x in range(0, 5):
        p.set(x, 0, 18, PATH)
        p.set(26 - x, 0, 18, PATH)
    p.jigsaw(0, 1, 18, "west", "street", "street", pool_id("hellenic", "streets"))
    p.jigsaw(26, 1, 18, "east", "street", "street", pool_id("hellenic", "streets"))
    for z in range(24, 27):
        p.set(cx, 0, z, PATH)
    p.jigsaw(cx, 1, 26, "south", "street", "street", pool_id("hellenic", "streets"))
    meander_ring(p, cx, 4, (3, 5))
    # Gateway: two columns, a lintel and a low pediment.
    for x in (10, 16):
        column(p, x, 1, 1, 4)
    p.fill(10, 5, 1, 16, 5, 1, "quartz_block")
    p.fill(10, 6, 1, 16, 6, 1, "smooth_quartz")
    p.gable(9, 1, 17, 1, 6, "z", "s", BRICK, wall="calcite", overhang=0)
    for x in (11, 15):
        p.set(x, 4, 1, "lantern[hanging=true]")
    for x in list(range(3, 10)) + list(range(17, 24)):
        p.set(x, 1, 1, "stone_brick_wall")
    for x in (2, 24):
        p.fill(x, 1, 1, x, 2, 1, "stone_brick_wall")
        p.set(x, 3, 1, "lantern")
    # Hedge labyrinths and statues in the forecourt corners.
    maze(p, 1, 1)
    maze(p, 19, 1, mirror=True)
    lamp(p, 8, 6)
    lamp(p, 18, 6)
    for x in (9, 17):
        statue(p, x, 3)
    # Stepped base: stairs ring, full tier, stairs ring, floor.
    p.fill(5, 1, 9, 21, 1, 23, "stone_bricks")
    for z in range(8, 25):
        for x in range(4, 23):
            if (x in (4, 22) or z in (8, 24)):
                facing = "east" if x == 4 else "west" if x == 22 else "south" if z == 8 else "north"
                p.set(x, 1, z, f"quartz_stairs[facing={facing}]")
    for z in range(9, 24):
        for x in range(5, 22):
            if (x in (5, 21) or z in (9, 23)):
                facing = "east" if x == 5 else "west" if x == 21 else "south" if z == 9 else "north"
                p.set(x, 2, z, f"quartz_stairs[facing={facing}]")
    p.fill(6, 2, 10, 20, 2, 22, "smooth_quartz")
    for x in range(7, 20):
        for z in range(11, 22):
            if (x + z) % 2 == 0:
                p.set(x, 2, z, "polished_andesite")
    # Outer colonnade, entablature, frieze.
    ring = [(x, 11) for x in range(7, 20, 2)] + [(x, 21) for x in range(7, 20, 2)]
    ring += [(7, z) for z in range(13, 21, 2)] + [(19, z) for z in range(13, 21, 2)]
    for x, z in ring:
        column(p, x, z, 3, 9)
    p.ring(7, 11, 19, 21, 10, 10, "quartz_block")
    p.ring(7, 11, 19, 21, 11, 11, "smooth_quartz")
    for x, z in ring:
        p.set(x, 11, z, "chiseled_quartz_block")
    p.fill(8, 10, 12, 18, 10, 20, "stone_bricks")
    top = p.gable(6, 10, 20, 22, 11, "z", "s", BRICK, wall="calcite", overhang=1)
    for x in range(8, 19):
        ridge = max(y for (bx, y, bz) in p.blocks if bx == x and bz == 16 and p.name(bx, y, bz) != "air")
        p.fill(x, 11, 12, x, ridge - 1, 20, "stone_bricks")
    for z in (10, 22):
        p.set(cx, top + 1, z, "chiseled_quartz_block")
    # Cella: closed walls, a wide doorway, an altar and the temple's chest.
    p.ring(9, 14, 17, 20, 3, 9, "calcite")
    p.fill(12, 3, 14, 14, 7, 14, "air")
    for x in (11, 15):
        p.fill(x, 3, 14, x, 8, 14, "quartz_pillar")
    p.fill(11, 8, 14, 15, 8, 14, "quartz_block")
    p.set(cx, 3, 18, "chiseled_quartz_block")
    p.set(cx, 4, 18, "campfire")
    p.chest(cx, 3, 19, "north", "overworldodds:mythic_villages/chests/hellenic")
    for x, z in ((10, 15), (16, 15), (10, 19), (16, 19)):
        p.set(x, 3, z, "stone_brick_wall")
        p.set(x, 4, z, "lantern")
    for x, z in ((cx, 16), (11, 17), (15, 17)):
        p.set(x, 9, z, "lantern[hanging=true]")
    for x in (9, 13, 17):
        p.set(x, 9, 12, "lantern[hanging=true]")
        p.set(x, 9, 20, "lantern[hanging=true]")
    # Back lane lamps.
    for x in (6, 20):
        lamp(p, x, 25)
    for z in (13, 21):
        lamp(p, 2, z)
        lamp(p, 24, z)
    # In the cella, far enough from the market that the merchants are outside its leash.
    guardian(p, cx, 3, 16, "minotaur")
    return p


def stall(p, x0, z0, colour, goods):
    """An open booth 5 wide and 4 deep: back wall, counter on the south side and a striped awning sloping to the customer."""
    p.fill(x0, 1, z0, x0 + 4, 4, z0, "calcite")
    for x in (x0, x0 + 4):
        for z in (z0 + 1, z0 + 3):
            p.fill(x, 1, z, x, 3, z, "stripped_oak_log")
    for x in range(x0 - 1, x0 + 6):
        stripe = colour if (x - x0) % 2 == 0 else "white_wool"
        for z, y in zip(range(z0, z0 + 5), (5, 4, 4, 4, 3)):
            p.set(x, y, z, stripe)
    for x in (x0 + 1, x0 + 3):
        p.set(x, 3, z0 + 2, "lantern[hanging=true]")
    p.set(x0 + 2, 1, z0 + 1, "overworldodds:hellenic_stall")
    merchant(p, x0 + 3, 1, z0 + 1, "hellenic", "plains")
    p.fill(x0 + 1, 1, z0 + 3, x0 + 3, 1, z0 + 3, "spruce_slab[type=top]")
    for dx, good in zip((1, 2, 3), goods):
        p.set(x0 + dx, 2, z0 + 3, good)
    p.set(x0 + 1, 1, z0 + 1, "decorated_pot")


def market():
    """An agora: a fountain with a statue in the middle, three striped booths and a bell shelter."""
    p = Piece(17, 17)
    p.entrance(8, PATH)
    for x in range(17):
        for z in range(17):
            if ((x - 8) ** 2 + (z - 8) ** 2) ** 0.5 <= 7.7:
                p.set(x, 0, z, PAVE)
    for i in range(0, 4):
        p.set(8, 0, i, PATH)
        p.set(i, 0, 8, PATH)
        p.set(16 - i, 0, 8, PATH)
        p.set(8, 0, 16 - i, PATH)
    p.jigsaw(0, 1, 8, "west", "street", "street", pool_id("hellenic", "streets"))
    p.jigsaw(16, 1, 8, "east", "street", "street", pool_id("hellenic", "streets"))
    p.jigsaw(8, 1, 16, "south", "street", "street", pool_id("hellenic", "streets"))
    p.clear(1, 1, 1, 15, 8, 15)
    # Fountain basin round a statue.
    p.fill(8, -3, 8, 8, 0, 8, "stone_bricks")
    p.fill(6, -3, 6, 10, -1, 10, "stone_bricks")
    p.ring(6, 6, 10, 10, 0, 0, "quartz_block")
    p.ring(6, 6, 10, 10, 1, 1, "quartz_slab[type=bottom]")
    for x in range(7, 10):
        for z in range(7, 10):
            p.set(x, 0, z, "water")
    p.set(8, 0, 8, "stone_bricks")
    p.set(8, 1, 8, "quartz_block")
    statue(p, 8, 8, 2)
    for x, z in ((3, 7), (13, 7), (3, 12), (13, 12), (8, 3)):
        lamp(p, x, z)
    stall(p, 1, 2, "blue_wool", ("melon", "pumpkin", "potted_red_tulip"))
    stall(p, 11, 2, "red_wool", ("hay_block", "potted_cornflower", "melon"))
    stall(p, 11, 10, "blue_wool", ("potted_azure_bluet", "pumpkin", "hay_block"))
    # Bell kiosk: four columns under a small brick hip roof.
    for x in (2, 4):
        for z in (11, 13):
            column(p, x, z, 1, 3)
    p.fill(2, 3, 11, 4, 3, 13, "quartz_block")
    p.fill(3, 3, 12, 3, 3, 12, "air")
    p.hip(1, 10, 5, 14, 4, "ss", BRICK)
    p.set(3, 4, 12, "quartz_block")
    p.set(3, 3, 12, "bell[attachment=ceiling,facing=north]")
    p.set(3, 1, 13, "stone_brick_wall")
    p.set(3, 2, 13, "potted_poppy")
    # Benches and planters round the fountain.
    for z in (9,):
        p.set(5, 1, z, "stone_brick_stairs[facing=west]")
    p.set(11, 1, 7, "stone_brick_stairs[facing=east]")
    for x, z in ((5, 7), (11, 9)):
        p.set(x, 1, z, "stone_bricks")
        p.set(x, 2, z, "flowering_azalea")
    return p


def cottage():
    """A whitewashed cottage with a low tiled gable, a columned porch and blue shutters."""
    p = Piece(9, 11)
    p.entrance(4, PATH)
    p.base(1, 3, 7, 9, "spruce_planks", STONE)
    p.clear(1, 1, 2, 7, 6, 9)
    p.ring(1, 3, 7, 9, 1, 1, "stone_bricks")
    p.ring(1, 3, 7, 9, 2, 3, "calcite")
    p.corners(1, 3, 7, 9, 1, 3, "quartz_pillar")
    p.gable(0, 2, 8, 10, 3, "z", "tbtb", BRICK, wall="calcite", overhang=1)
    # Porch under the front eave.
    for x in (2, 6):
        column(p, x, 2, 1, 3)
    p.set(3, 0, 2, "stone_bricks")
    p.set(4, 0, 2, PATH)
    p.set(4, 0, 1, PATH)
    p.set(5, 0, 2, "stone_bricks")
    p.door(4, 1, 3, "south", "spruce")
    for z in (5, 8):
        shutters(p, 1, 2, z, "west")
        shutters(p, 7, 2, z, "east")
    shutters(p, 4, 2, 9, "south")
    p.set(2, 1, 2, "potted_red_tulip")
    p.set(6, 1, 2, "potted_cornflower")
    # Inside: a bed, a loom, a chest and a table.
    p.bed(2, 1, 7, "south", "white")
    p.set(6, 1, 5, "loom[facing=west]")
    p.resident(5, 1, 6, "shepherd", "plains")
    p.chest(6, 1, 8, "west", HOUSE_LOOT)
    p.set(3, 1, 4, "spruce_fence")
    p.set(3, 2, 4, "lantern")
    p.set(2, 1, 5, "white_carpet")
    p.set(4, 1, 5, "white_carpet")
    return p


def courtyard():
    """A house round a court: a front wing, a pool court with a pergola colonnade each side and a loggia hall behind."""
    p = Piece(13, 17)
    p.entrance(6, PATH)
    for z0, z1 in ((2, 5), (13, 16)):
        p.base(1, z0, 11, z1, "smooth_stone", STONE)
        p.clear(1, 1, z0, 11, 5, z1)
        p.ring(1, z0, 11, z1, 1, 1, "stone_bricks")
        p.ring(1, z0, 11, z1, 2, 3, "calcite")
        p.corners(1, z0, 11, z1, 1, 3, "quartz_pillar")
    p.gable(0, 1, 12, 6, 3, "x", "tbtb", BRICK, wall="calcite", overhang=1)
    p.gable(0, 11, 12, 16, 3, "x", "tbtb", BRICK, wall="calcite", overhang=1)
    # The rear hall opens on the court behind a row of columns.
    p.fill(2, 1, 13, 10, 3, 13, "air")
    for x in range(1, 12, 2):
        column(p, x, 13, 1, 3)
    p.fill(1, 3, 13, 11, 3, 13, "quartz_block")
    # Front wing: door, shuttered windows, back door to the court.
    p.door(6, 1, 2, "south", "spruce")
    p.set(6, 0, 1, PATH)
    for x in (3, 9):
        shutters(p, x, 2, 2, "north")
    shutters(p, 1, 2, 3, "west")
    shutters(p, 11, 2, 3, "east")
    p.fill(6, 1, 5, 6, 2, 5, "air")
    p.door(6, 1, 5, "north", "spruce")
    # Court: paving, a pool with a rim, side colonnades with a leafy pergola.
    pave(p, 1, 6, 11, 12)
    p.fill(4, -3, 8, 8, -1, 10, "stone_bricks")
    for x in range(3, 10):
        for z in range(7, 12):
            inside = 4 <= x <= 8 and 8 <= z <= 10
            p.set(x, 0, z, "water" if inside else "quartz_block")
    for x in (1, 11):
        for z in (7, 9, 11):
            column(p, x, z, 1, 3)
        p.fill(x, 4, 6, x, 4, 12, "quartz_block")
        p.fill(x, 5, 6, x, 5, 12, "azalea_leaves")
    for z in (7, 9, 11):
        p.set(2, 1, z, "potted_cornflower" if z == 9 else "oak_leaves")
        p.set(10, 1, z, "potted_poppy" if z == 9 else "flowering_azalea_leaves")
    lamp(p, 2, 8)
    lamp(p, 10, 10)
    # Front wing rooms.
    p.bed(2, 1, 3, "east", "blue")
    p.chest(10, 1, 3, "south", HOUSE_LOOT)
    p.set(4, 1, 4, "spruce_fence")
    p.set(4, 2, 4, "lantern")
    p.set(8, 1, 4, "spruce_fence")
    p.set(8, 2, 4, "lantern")
    # Library in the rear hall.
    p.set(3, 1, 14, "lectern[facing=south]")
    p.resident(5, 1, 14, "librarian", "plains")
    for x in (2, 3, 4, 8, 9, 10):
        p.fill(x, 1, 15, x, 2, 15, "bookshelf")
    for x in (2, 10):
        p.set(x, 1, 14, "spruce_fence")
        p.set(x, 2, 14, "lantern")
    p.set(6, 1, 15, "white_carpet")
    return p


def stoa():
    """A long colonnaded shop with rooms behind: a portico, a statue, a map room and a bedroom."""
    p = Piece(15, 11)
    p.entrance(7, PATH)
    p.base(1, 2, 13, 10, "smooth_stone", STONE)
    p.clear(1, 1, 2, 13, 7, 10)
    p.ring(1, 2, 13, 10, 1, 1, "stone_bricks")
    p.ring(1, 5, 13, 10, 2, 4, "calcite")
    p.ring(1, 2, 13, 10, 2, 4, "calcite")
    p.fill(2, 2, 2, 12, 4, 2, "air")
    p.fill(1, 1, 5, 13, 1, 5, "stone_bricks")
    for x in (1, 3, 5, 9, 11, 13):
        column(p, x, 2, 1, 3)
    p.fill(1, 4, 2, 13, 4, 2, "quartz_block")
    p.fill(7, 1, 7, 7, 4, 10, "calcite")
    p.gable(0, 1, 14, 10, 4, "x", "tbtbt", BRICK, wall="calcite", overhang=1)
    # Portico: floor, benches, statue, doors into the rooms.
    pave(p, 2, 3, 12, 4)
    for x in (6, 8):
        p.set(x, 0, 2, PATH)
    p.set(7, 0, 1, PATH)
    for x in (2, 12):
        p.set(x, 1, 3, "quartz_stairs[facing=south]")
        p.set(x, 1, 4, "quartz_stairs[facing=north]")
    statue(p, 7, 4)
    for x in (4, 10):
        p.fill(x, 1, 5, x, 2, 5, "air")
        p.door(x, 1, 5, "south", "spruce")
    for x in (3, 5):
        p.set(x, 1, 3, "potted_red_tulip")
    for x in (9, 11):
        p.set(x, 1, 3, "potted_azure_bluet")
    p.set(2, 1, 4, "lantern")
    p.set(12, 1, 4, "lantern")
    # Rooms.
    p.bed(2, 1, 8, "south", "cyan")
    p.chest(2, 1, 6, "east", HOUSE_LOOT)
    p.set(4, 1, 6, "white_carpet")
    p.set(6, 1, 9, "spruce_fence")
    p.set(6, 2, 9, "lantern")
    p.set(3, 1, 9, "spruce_fence")
    p.set(3, 2, 9, "spruce_pressure_plate")
    for z in (7, 8):
        p.set(1, 2, z, "glass_pane")
    p.set(9, 1, 7, "cartography_table")
    p.resident(10, 1, 7, "cartographer", "plains")
    for x in (9, 10, 11, 12):
        p.fill(x, 1, 9, x, 2, 9, "bookshelf")
    p.set(12, 1, 7, "spruce_fence")
    p.set(12, 2, 7, "lantern")
    p.set(11, 1, 8, "spruce_trapdoor[facing=south,half=top]")
    return p

def olive(p, x, z):
    """A small gnarled olive tree on its own patch of grass."""
    p.set(x, 0, z, "grass_block")
    p.fill(x, 1, z, x, 2, z, "oak_log")
    p.set(x + 1, 2, z, "oak_log[axis=x]")
    p.fill(x - 1, 3, z - 1, x + 1, 3, z + 1, "azalea_leaves")
    p.fill(x - 1, 4, z, x + 1, 4, z, "azalea_leaves")
    p.fill(x, 4, z - 1, x, 4, z + 1, "azalea_leaves")
    p.set(x, 3, z, "oak_log")
    p.set(x + 2, 3, z, "azalea_leaves")


def tholos():
    """A round domed bathhouse ringed by columns, with a pool inside."""
    p = Piece(13, 13)
    cx, cz = 6, 7
    p.entrance(6, PATH)
    cells = [(x, z) for x in range(13) for z in range(1, 13)]

    def dist(x, z):
        return math.hypot(x - cx, z - cz)

    for x, z in cells:
        d = dist(x, z)
        if d <= 5.7:
            p.fill(x, -2, z, x, 0, z, "stone_bricks")
        if d <= 4.7:
            p.set(x, 0, z, "smooth_quartz" if (x + z) % 2 else "quartz_block")
        if 3.0 < d <= 4.2:
            p.fill(x, 1, z, x, 5, z, "calcite")
        if d <= 5.7 and d > 3.0:
            p.set(x, 6, z, "quartz_block" if d > 4.2 else "calcite")
        elif d <= 3.0:
            p.set(x, 6, z, "calcite")
    for k in range(14):
        a = k * math.pi / 7
        x, z = round(cx + 5 * math.sin(a)), round(cz - 5 * math.cos(a))
        if x != cx or z != cz - 5:
            column(p, x, z, 1, 5)
    # Stepped brick cone over the whole drum, overhanging the colonnade.
    for y, r in enumerate((5.7, 4.7, 3.8, 2.9, 2.0, 1.1), 7):
        for x, z in cells:
            d = dist(x, z)
            if d > r:
                continue
            if d > r - 1.0:
                dx, dz = cx - x, cz - z
                face = ("east" if dx > 0 else "west") if abs(dx) >= abs(dz) else ("south" if dz > 0 else "north")
                p.set(x, y, z, f"brick_stairs[facing={face}]")
            else:
                p.set(x, y, z, "bricks")
    p.set(cx, 13, cz, "lightning_rod")
    p.fill(cx, 1, cz - 4, cx, 2, cz - 3, "air")
    p.door(cx, 1, cz - 3, "south", "birch")
    p.fill(cx - 1, 0, cz - 1, cx + 1, 0, cz + 1, "water")
    p.set(cx, 5, cz, "lantern[hanging=true]")
    for x, z in ((cx - 2, cz + 2), (cx + 2, cz + 2)):
        lamp(p, x, z)
    p.bed(cx + 2, 1, cz - 1, "south", "light_blue")
    p.chest(cx - 2, 1, cz, "east", HOUSE_LOOT)
    p.set(cx, 1, cz + 2, "brewing_stand")
    p.resident(cx - 1, 1, cz - 2, "cleric", "plains")
    p.set(cx - 2, 1, cz - 1, "potted_blue_orchid")
    return p


def pottery():
    """A pottery with a domed brick kiln and a yard of drying jars."""
    p = Piece(11, 13)
    p.entrance(4, PATH)
    p.base(1, 3, 7, 9, "spruce_planks", STONE)
    p.clear(1, 1, 2, 7, 6, 9)
    p.ring(1, 3, 7, 9, 1, 1, "bricks")
    p.ring(1, 3, 7, 9, 2, 3, "white_terracotta")
    p.corners(1, 3, 7, 9, 1, 3, "stripped_spruce_log")
    p.gable(0, 2, 8, 10, 3, "x", "tbtb", GRANITE, wall="white_terracotta", overhang=1)
    p.set(4, 0, 2, PATH)
    p.set(4, 0, 1, PATH)
    p.door(4, 1, 3, "south", "spruce")
    for x in (2, 6):
        shutters(p, x, 2, 3, "north")
    for z in (5, 8):
        shutters(p, 1, 2, z, "west")
    p.set(5, 1, 2, "potted_red_tulip")
    p.set(3, 1, 2, "decorated_pot")
    # Inside: a wheel, shelves of pots, the blast furnace that fires them, a bed and a chest.
    p.set(3, 1, 5, "smooth_stone_slab")
    p.set(3, 1, 6, "stripped_spruce_log[axis=z]")
    p.set(6, 1, 8, "blast_furnace[facing=west]")
    p.resident(4, 1, 6, "armorer", "plains")
    for x in (2, 3, 4):
        p.set(x, 1, 9 - 1 + 0, "air")
    p.bed(2, 1, 7, "south", "orange")
    p.chest(6, 1, 5, "west", HOUSE_LOOT)
    for z in (6, 7):
        p.set(6, 1, z, "spruce_slab[type=top]")
        p.set(6, 2, z, "decorated_pot")
    p.set(5, 1, 8, "spruce_fence")
    p.set(5, 2, 8, "lantern")
    p.set(4, 1, 8, "orange_terracotta")
    # Kiln: a brick dome with a chimney, fed from a furnace mouth.
    p.fill(8, 0, 4, 10, 0, 6, "stone_bricks")
    p.fill(8, -3, 4, 10, -1, 6, STONE)
    p.fill(8, 1, 4, 10, 1, 6, "bricks")
    p.set(9, 1, 4, "furnace[facing=north,lit=true]")
    for x, z, face in ((8, 4, "east"), (9, 4, "south"), (10, 4, "west"), (8, 5, "east"), (10, 5, "west"), (8, 6, "east"), (9, 6, "north"), (10, 6, "west")):
        p.set(x, 2, z, f"brick_stairs[facing={face}]")
    p.set(9, 2, 5, "bricks")
    p.fill(9, 3, 5, 9, 4, 5, "brick_wall")
    p.set(9, 5, 5, "campfire")
    # Yard: gravel, drying racks of jars and stacked clay.
    for x in range(7, 11):
        for z in range(7, 12):
            if (x * 3 + z) % 4:
                p.set(x, 0, z, "gravel" if (x + z) % 2 else "coarse_dirt")
    for x in (8, 10):
        p.fill(x, 1, 9, x, 1, 11, "spruce_fence")
        for z in (9, 11):
            p.set(x, 2, z, "decorated_pot")
    p.fill(9, 1, 11, 9, 1, 11, "orange_terracotta")
    p.set(9, 2, 11, "terracotta")
    p.set(7, 0, 12, "coarse_dirt")
    lamp(p, 7, 10)
    return p


def olive_farm():
    """A farmhouse with a hip roof, a vine pergola over the door, an olive press shed and a wheat plot."""
    p = Piece(13, 13)
    p.entrance(8, PATH)
    p.base(5, 3, 11, 9, "spruce_planks", STONE)
    p.clear(5, 1, 2, 11, 6, 9)
    p.ring(5, 3, 11, 9, 1, 1, "stone_bricks")
    p.ring(5, 3, 11, 9, 2, 3, "calcite")
    p.corners(5, 3, 11, 9, 1, 3, "spruce_log")
    for x in (5, 11):
        p.fill(x, 1, 6, x, 3, 6, "spruce_log")
    p.hip(4, 2, 12, 10, 3, "tbtbt", BRICK)
    p.set(8, 0, 2, PATH)
    p.set(8, 0, 1, PATH)
    p.door(8, 1, 3, "south", "spruce")
    for x in (7, 9):
        p.fill(x, 1, 1, x, 3, 1, "spruce_fence")
        p.fill(x, 4, 1, x, 4, 2, "spruce_slab[type=top]")
    for z in (1, 2):
        p.fill(7, 5, z, 9, 5, z, ["jungle_leaves", "jungle_leaves", "azalea_leaves"])
    p.set(6, 1, 2, "decorated_pot")
    p.set(10, 1, 2, "potted_poppy")
    for z in (5, 8):
        shutters(p, 5, 2, z, "west")
        shutters(p, 11, 2, z, "east")
    shutters(p, 8, 2, 9, "south")
    # Inside.
    p.set(6, 1, 5, "composter")
    p.resident(7, 1, 5, "farmer", "plains")
    p.bed(10, 1, 7, "south", "green")
    p.chest(6, 1, 8, "east", HOUSE_LOOT)
    p.set(8, 1, 7, "spruce_fence")
    p.set(8, 2, 7, "lantern")
    p.set(10, 1, 4, "hay_block")
    # Press shed: slab roof on posts, a stone bed and a lever beam.
    p.base(1, 3, 4, 7, "stone_bricks", STONE)
    p.clear(1, 1, 3, 4, 5, 7)
    for x, z in ((1, 3), (4, 3), (1, 7), (4, 7)):
        p.fill(x, 1, z, x, 3, z, "spruce_log")
    p.gable(0, 2, 5, 8, 3, "z", "tbtb", BRICK)
    p.fill(2, 1, 4, 3, 1, 5, "stone_brick_slab[type=bottom]")
    p.set(2, 2, 4, "decorated_pot")
    p.fill(1, 2, 7, 4, 2, 7, "stripped_spruce_log[axis=x]")
    p.set(2, 1, 6, "decorated_pot")
    p.set(3, 1, 6, "decorated_pot")
    p.set(4, 1, 4, "spruce_fence")
    p.set(4, 2, 4, "lantern")
    p.set(2, 0, 2, PATH)
    for x in range(2, 5):
        p.set(x, 0, 2, "gravel")
    # Wheat plot at the back and two olive trees.
    p.fill(5, 0, 11, 11, 0, 12, "farmland[moisture=7]")
    p.set(8, 0, 11, "water")
    p.fill(8, -3, 11, 8, -1, 11, "stone_bricks")
    for x in range(5, 12):
        for z in (11, 12):
            if (x, z) != (8, 11):
                p.set(x, 1, z, "wheat[age=7]")
    p.fill(5, 0, 10, 11, 0, 10, "dirt_path")
    olive(p, 2, 10)
    return p

def olive_tree():
    p = Piece(5, 5)
    p.entrance(2, PATH)
    olive(p, 2, 3)
    p.set(0, 1, 4, "decorated_pot")
    p.set(4, 1, 4, "potted_oxeye_daisy")
    p.set(1, 0, 1, "coarse_dirt")
    return p


def statue_plinth():
    p = Piece(5, 5)
    p.entrance(2, PATH)
    pave(p, 0, 1, 4, 4)
    p.set(2, 0, 0, PATH)
    statue(p, 2, 3)
    p.set(0, 1, 4, "stone_brick_wall")
    p.set(0, 2, 4, "lantern")
    p.set(4, 1, 4, "stone_brick_wall")
    p.set(4, 2, 4, "lantern")
    p.set(0, 1, 2, "quartz_slab")
    p.set(4, 1, 2, "quartz_slab")
    return p


def fountain():
    p = Piece(5, 5)
    p.entrance(2, PATH)
    pave(p, 0, 1, 4, 4)
    p.set(2, 0, 0, PATH)
    p.fill(1, 0, 2, 3, 0, 4, "quartz_block")
    for x, z in ((1, 3), (3, 3), (2, 2), (2, 4)):
        p.set(x, 0, z, "water")
        p.set(x, -1, z, "stone_bricks")
    for x, z in ((1, 2), (3, 2), (1, 4), (3, 4)):
        p.set(x, 1, z, "quartz_slab")
    p.fill(2, 1, 3, 2, 2, 3, "quartz_pillar")
    p.set(2, 3, 3, "lantern")
    lamp(p, 0, 4)
    lamp(p, 4, 4)
    return p


def shrine():
    """A small aedicula: two columns, a lantern niche and a brick pediment."""
    p = Piece(5, 5)
    p.entrance(2, PATH)
    pave(p, 0, 1, 4, 4)
    p.set(2, 0, 0, PATH)
    p.fill(1, 1, 2, 3, 1, 4, "stone_bricks")
    for x in (1, 3):
        column(p, x, 2, 2, 4)
        p.fill(x, 2, 3, x, 4, 4, "calcite")
    p.fill(2, 2, 4, 2, 4, 4, "calcite")
    p.set(2, 2, 4, "decorated_pot")
    p.set(2, 3, 4, "lantern")
    p.fill(1, 5, 2, 3, 5, 4, "quartz_block")
    p.gable(0, 1, 4, 4, 5, "z", "s", BRICK, wall="calcite", overhang=0)
    return p


def amphora_garden():
    """Two flower beds edged in stone either side of a paved path, with amphorae grouped along it."""
    p = Piece(7, 5)
    p.entrance(3, PATH)
    for z in range(5):
        p.set(3, 0, z, "smooth_stone")
    for x0 in (0, 5):
        p.fill(x0, 0, 2, x0 + 1, 0, 3, "coarse_dirt")
        for x in (x0, x0 + 1):
            p.set(x, 1, 2, ["azure_bluet", "allium", "cornflower"])
            p.set(x, 1, 3, ["poppy", "oxeye_daisy", "azure_bluet"])
            p.set(x, 1, 1, "stone_brick_slab")
            p.set(x, 1, 4, "stone_brick_slab")
    for x in (2, 4):
        p.fill(x, 1, 2, x, 1, 3, "stone_brick_slab")
    for x, z in ((2, 4), (2, 1), (4, 4)):
        p.set(x, 1, z, "decorated_pot")
    p.set(4, 1, 1, "decorated_pot")
    lamp(p, 3, 4)
    return p


HOUSES = {
    "cottage": (cottage(), 3),
    "courtyard": (courtyard(), 2),
    "stoa": (stoa(), 2),
    "pottery": (pottery(), 2),
    "olive_farm": (olive_farm(), 2),
    "tholos": (tholos(), 1),
}
DECOR = {
    "olive_tree": (olive_tree(), 3),
    "statue_plinth": (statue_plinth(), 2),
    "fountain": (fountain(), 2),
    "shrine": (shrine(), 2),
    "amphora_garden": (amphora_garden(), 3),
}
VILLAGE = Village("hellenic", Street(PATH, ["stone_brick_wall", "stone_brick_wall", "lantern"], "oak_planks"), centre(), market(), HOUSES, DECOR)
