"""The Japanese village: a torii-gated shrine court for the kitsune, thatched farmhouses, machiya, tea and bath houses."""

from piece import Piece, Roof, scatter
from village import Street, Village, guardian, merchant, pool_id

PATH = ["dirt_path", "dirt_path", "gravel", "dirt_path", "coarse_dirt"]
STEPPING = ["stone_bricks", "mossy_stone_bricks", "stone_bricks", "cracked_stone_bricks"]
GRAVEL = ["gravel", "gravel", "gravel", "andesite", "light_gray_concrete_powder"]
TILE = Roof("deepslate_tile_stairs", "deepslate_tile_slab", "deepslate_tiles")
THATCH = Roof("bamboo_stairs", "bamboo_slab", "hay_block")
SHRINE = Roof("deepslate_tile_stairs", "deepslate_tile_slab", "deepslate_tiles")
HOUSE_LOOT = "minecraft:chests/village/village_plains_house"
CENTRE_LOOT = "overworldodds:mythic_villages/chests/japanese"
RED = "stripped_mangrove_log"
WALL = "calcite"
FRAME = "dark_oak_log"
PLANK = "dark_oak_planks"
TATAMI = "green_carpet"


def post(p, x, z, y0, y1, state):
    p.fill(x, y0, z, x, y1, z, state)


def timber_walls(p, x0, z0, x1, z1, y0, y1, fill, frame=FRAME, gap=3):
    """Plaster walls between corner posts, spaced posts and a beam on top."""
    p.ring(x0, z0, x1, z1, y0, y1, fill)
    for x in range(x0, x1 + 1):
        for z in range(z0, z1 + 1):
            if x in (x0, x1) or z in (z0, z1):
                along_x = z in (z0, z1)
                at = x - x0 if along_x else z - z0
                length = (x1 - x0) if along_x else (z1 - z0)
                if at % gap == 0 and length - at >= 2 or at == length:
                    post(p, x, z, y0, y1, frame)
                p.set(x, y1, z, f"stripped_dark_oak_log[axis={'x' if along_x else 'z'}]")


def shutters(p, x, y, z, side, wood="spruce"):
    """A glass pane window in the wall at x, z with open shutters flat on its outside face."""
    p.set(x, y, z, "white_stained_glass_pane")
    dx, dz = {"north": (0, -1), "south": (0, 1), "east": (1, 0), "west": (-1, 0)}[side]
    lx, lz = (1, 0) if dx == 0 else (0, 1)
    for k in (-1, 1):
        p.set(x + dx + lx * k, y, z + dz + lz * k, f"{wood}_trapdoor[facing={side},half=bottom,open=true]")


def toro(p, x, z, y=0, shaft=1):
    """A stone lantern: footing, shaft, a glowing firebox and a slab roof, each resting on the last."""
    p.set(x, y, z, "stone_bricks")
    for dy in range(1, shaft + 1):
        p.set(x, y + dy, z, "stone_brick_wall")
    p.set(x, y + shaft + 1, z, "ochre_froglight")
    p.set(x, y + shaft + 2, z, "stone_brick_slab[type=bottom]")


def fox(p, x, z, facing):
    """A white fox statue with a red bib sitting on a plinth."""
    p.set(x, 0, z, "stone_bricks")
    p.set(x, 1, z, "stone_bricks")
    p.set(x, 2, z, "calcite")
    p.set(x, 3, z, f"quartz_stairs[facing={facing},half=bottom]")
    dx, dz = {"north": (0, -1), "south": (0, 1), "east": (1, 0), "west": (-1, 0)}[facing]
    p.set(x + dx, 2, z + dz, "red_terracotta")
    p.set(x - dx, 3, z - dz, "quartz_slab[type=bottom]")


def tree(p, x, z, height, leaves="cherry_leaves", log="cherry_log"):
    p.set(x, 0, z, "grass_block")
    post(p, x, z, 1, height, log)
    for dy, r in ((height - 1, 2), (height, 2), (height + 1, 1)):
        for dx in range(-r, r + 1):
            for dz in range(-r, r + 1):
                if abs(dx) + abs(dz) <= r + 1 and (dx or dz or dy > height):
                    if 0 <= x + dx < p.width and 0 <= z + dz < p.depth and p.name(x + dx, dy, z + dz) is None:
                        p.set(x + dx, dy, z + dz, leaves)


def torii(p, cx, z, half, height, cap):
    """A torii: two red posts, a tie beam, and a black curved lintel with upturned ends."""
    for x in (cx - half, cx + half):
        p.set(x, 0, z, "stone_bricks")
        post(p, x, z, 1, height, RED)
    p.fill(cx - half + 1, height - 1, z, cx + half - 1, height - 1, z, "mangrove_planks")
    p.fill(cx - half - 1, height, z, cx + half + 1, height, z, "mangrove_planks")
    p.fill(cx - half - 1, height + 1, z, cx + half + 1, height + 1, z, f"{cap}_slab[type=bottom]")
    for x in (cx - half - 2, cx + half + 2):
        p.set(x, height + 1, z, f"{cap}_slab[type=bottom]")
        p.set(x, height + 2, z, f"{cap}_slab[type=bottom]")


def centre():
    """A raised shrine hall behind a torii and a gravel court where the kitsune waits."""
    p = Piece(27, 29)
    cx = 13
    p.entrance(cx, PATH)
    # Gravel court with a worn edge, and the stone way up to the hall.
    for z in range(1, 15):
        for x in range(3, 24):
            edge = x in (3, 23) or z in (1, 14)
            if not (edge and scatter(x, 0, z) % 3 == 0):
                p.set(x, 0, z, GRAVEL)
    for z in range(1, 15):
        for x in range(cx - 1, cx + 2):
            p.set(x, 0, z, STEPPING)
    # Great torii, lanterns, foxes and a small torii with a sacred rope.
    torii(p, cx, 2, 3, 5, "deepslate_tile")
    p.set(cx, 3, 2, "lantern[hanging=true]")
    for z in (4, 7, 10, 13):
        toro(p, 9, z)
        toro(p, 17, z)
    fox(p, 11, 5, "south")
    fox(p, 15, 5, "south")
    torii(p, cx, 14, 2, 4, "deepslate_tile")
    p.fill(cx - 1, 3, 14, cx + 1, 3, 14, "iron_chain[axis=x]")
    tree(p, 5, 6, 4)
    tree(p, 21, 11, 4)
    p.set(21, 3, 10, "iron_chain[axis=z]")
    p.set(21, 2, 10, "iron_chain[axis=z]")
    # Platform, steps and the hall.
    p.fill(3, 0, 16, 23, 0, 27, "stone_bricks")
    p.fill(3, -3, 16, 23, -1, 27, "stone_bricks")
    p.fill(3, 1, 16, 23, 1, 27, "stone_bricks")
    p.clear(3, 2, 15, 23, 14, 27)
    for x in (cx - 1, cx, cx + 1):
        p.set(x, 1, 15, "stone_brick_stairs[facing=north]")
        p.set(x, 2, 16, "dark_oak_stairs[facing=north]")
    p.fill(4, 2, 17, 22, 2, 26, PLANK)
    p.fill(6, 2, 19, 20, 2, 25, "mangrove_planks")
    timber_walls(p, 6, 19, 20, 25, 3, 8, WALL, gap=7)
    # Hall wall face: red posts, shoji panels, an open front.
    for x in range(6, 21):
        for z in (19, 25):
            if p.name(x, 4, z) == "calcite" and x not in (6, 20):
                for y in (4, 5, 6):
                    p.set(x, y, z, "calcite" if z == 25 else "white_stained_glass_pane")
    for z in range(20, 25):
        for x in (6, 20):
            for y in (4, 5, 6):
                p.set(x, y, z, "white_stained_glass_pane" if z in (21, 23) else "calcite")
    p.fill(10, 3, 19, 16, 8, 19, "air")
    for x in (6, 10, 16, 20):
        post(p, x, 19, 3, 8, RED)
    for x in range(7, 20):
        for z in (19, 25):
            if p.name(x, 3, z) is not None and p.name(x, 3, z) != "air":
                p.set(x, 3, z, "mangrove_planks")
    p.fill(10, 7, 19, 16, 7, 19, "stripped_dark_oak_log[axis=x]")
    for x in (4, 22):
        for z in (17, 21, 25):
            post(p, x, z, 3, 7, RED)
    for x in (8, 11, 15, 18):
        post(p, x, 17, 3, 7, RED)
    p.fill(4, 7, 17, 22, 7, 17, "stripped_dark_oak_log[axis=x]")
    for x in (4, 22):
        p.fill(x, 7, 17, x, 7, 26, "stripped_dark_oak_log[axis=z]")
    p.fill(4, 7, 26, 22, 7, 26, "stripped_dark_oak_log[axis=x]")
    # Roof: shallow eaves with raised corners under a steeper gable.
    box, y = p.hip(2, 15, 24, 27, 7, "bttS", SHRINE, courses=3, curl=True)
    p.gable(*box, y, "x", "sS", SHRINE, wall="calcite", overhang=1)
    p.ring(4, 17, 22, 25, 8, 8, "deepslate_tiles")
    for x in (9, 13, 17):
        p.fill(x, 8, 19, x, 8, 24, "dark_oak_log[axis=z]")
        p.set(x, 7, 22, "lantern[hanging=true]")
    for x in (9, 16):
        p.set(x, 6, 17, "lantern[hanging=true]")
        p.set(x, 6, 26, "lantern[hanging=true]")
    for z in (19, 23):
        for x in (4, 22):
            p.set(x, 6, z, "lantern[hanging=true]")
    # Purification basin under a small roof.
    for x in range(6, 10):
        for z in range(10, 13):
            p.set(x, 0, z, "stone_bricks")
    p.fill(7, -1, 11, 8, -1, 11, "stone_bricks")
    p.fill(7, 0, 11, 8, 0, 11, "water")
    for x, z in ((6, 10), (9, 10), (6, 12), (9, 12)):
        post(p, x, z, 1, 2, "dark_oak_fence")
    p.fill(6, 3, 10, 9, 3, 12, "deepslate_tile_slab[type=bottom]")
    p.set(7, 2, 11, "lantern[hanging=true]")
    # Inside: runner, altar chest.
    p.fill(cx, 3, 20, cx, 3, 23, "red_carpet")
    p.set(cx, 3, 24, "chiseled_stone_bricks")
    p.chest(cx, 4, 24, "north", CENTRE_LOOT)
    guardian(p, cx, 1, 9, "kitsune")
    # Ways out to the east, west and south streets.
    for x in range(23, 27):
        p.set(x, 0, 9, PATH)
    for x in range(0, 4):
        p.set(x, 0, 9, PATH)
    for z in range(10, 29):
        p.set(25, 0, z, PATH)
    p.set(24, 0, 9, PATH)
    p.set(25, 0, 9, PATH)
    p.jigsaw(26, 1, 9, "east", "street", "street", pool_id("japanese", "streets"))
    p.jigsaw(0, 1, 9, "west", "street", "street", pool_id("japanese", "streets"))
    p.jigsaw(25, 1, 28, "south", "street", "street", pool_id("japanese", "streets"))
    return p


def plinth(p, x0, z0, x1, z1, floor, state=("cobblestone", "stone", "cobblestone", "mossy_cobblestone")):
    """A low stone plinth with a plank floor on it."""
    p.fill(x0, 0, z0, x1, 0, z1, list(state))
    p.fill(x0, -3, z0, x1, -1, z1, "cobblestone")
    p.fill(x0, 1, z0, x1, 1, z1, floor)


def farm_patch(p, x, z):
    """A small vegetable bed beside a water cell, ringed so the water stays put."""
    for dx in range(-2, 2):
        for dz in range(-1, 2):
            p.set(x + dx, 0, z + dz, "stone_bricks" if (dx, dz) in ((-2, -1), (-2, 0), (-2, 1), (1, -1)) else "farmland[moisture=7]")
    p.set(x, 0, z, "water")
    p.set(x, -1, z, "stone_bricks")
    for dx, dz, crop in ((-1, 0, "wheat"), (1, 0, "carrots"), (-1, 1, "potatoes"), (0, 1, "wheat"), (1, 1, "carrots"), (0, -1, "wheat"), (-1, -1, "carrots")):
        if p.name(x + dx, 0, z + dz) == "farmland":
            p.set(x + dx, 1, z + dz, f"{crop}[age=7]")


def minka():
    """A raised farmhouse under a deep thatched hip-and-gable roof with a veranda all round."""
    p = Piece(13, 16)
    cx = 6
    p.entrance(cx, PATH)
    for z in (1, 2):
        p.set(cx, 0, z, STEPPING)
    p.set(cx, 0, 3, "stone_bricks")
    p.set(cx, 1, 3, "stone_brick_stairs[facing=north]")
    plinth(p, 1, 4, 11, 13, "spruce_planks")
    p.clear(1, 2, 4, 11, 12, 13)
    p.fill(4, 1, 7, 8, 1, 12, "bamboo_mosaic")
    timber_walls(p, 3, 6, 9, 12, 2, 6, WALL, gap=3)
    p.fill(3, 2, 6, 9, 2, 12, "air")
    p.ring(3, 6, 9, 12, 2, 2, "stripped_spruce_log")
    for x in range(3, 10):
        for z in (6, 12):
            if p.name(x, 2, z) != "dark_oak_log":
                p.set(x, 2, z, "spruce_planks")
    for z in range(7, 12):
        for x in (3, 9):
            p.set(x, 2, z, "spruce_planks")
    p.set(cx, 2, 6, "air")
    p.set(cx, 3, 6, "air")
    p.door(cx, 2, 6, "south", "spruce")
    p.fill(4, 2, 5, 8, 2, 5, "air")
    for x in (4, 8):
        shutters(p, x, 4, 6, "north")
    for z in (8, 10):
        shutters(p, 3, 4, z, "west")
        shutters(p, 9, 4, z, "east")
    shutters(p, 5, 4, 12, "south")
    shutters(p, 7, 4, 12, "south")
    for x in (1, 4, 8, 11):
        for z in (4, 13):
            post(p, x, z, 2, 4, "dark_oak_fence")
    for z in (8,):
        for x in (1, 11):
            post(p, x, z, 2, 4, "dark_oak_fence")
    # Steep thatch: shallow eave, then steeper, with a hay ridge.
    box, y = p.hip(0, 3, 12, 15, 5, "bts", THATCH, courses=3, curl=True)
    p.gable(*box, y, "x", "s", THATCH, wall=WALL, overhang=0)
    # Interior: tatami, hearth, table, bed, store.
    p.fill(4, 2, 7, 8, 2, 11, "air")
    p.fill(4, 2, 7, 8, 2, 11, "air")
    for x in range(4, 9):
        for z in range(7, 12):
            if (x + z) % 2 == 0:
                p.set(x, 2, z, TATAMI)
    p.set(cx, 1, 9, "cobblestone")
    p.set(cx, 2, 9, "campfire[lit=true,facing=north]")
    p.set(cx, 8, 9, "air")
    for x in (4, 8):
        p.set(x, 5, 9, "lantern[hanging=true]")
        p.fill(x, 6, 7, x, 6, 11, "stripped_dark_oak_log[axis=z]")
    p.set(cx, 6, 9, "stripped_dark_oak_log[axis=z]")
    p.set(cx, 5, 9, "lantern[hanging=true]")
    p.set(4, 2, 7, "composter")
    p.resident(5, 2, 8, "farmer", "plains")
    p.bed(8, 2, 10, "north", "red")
    p.bed(7, 2, 10, "north", "white")
    p.chest(8, 2, 11, "north", HOUSE_LOOT)
    p.set(4, 2, 10, "spruce_stairs[facing=east]")
    p.set(4, 2, 9, "spruce_slab[type=bottom]")
    farm_patch(p, 10, 1)
    return p


def machiya():
    """A narrow two-storey townhouse: lattice front, tiled pent eave between the floors, a long ridge."""
    p = Piece(9, 15)
    cx = 4
    p.entrance(cx, PATH)
    p.set(cx, 0, 1, STEPPING)
    p.set(cx, 0, 2, STEPPING)
    p.set(cx, 0, 3, STEPPING)
    p.fill(1, 0, 4, 7, 0, 12, ["dark_oak_planks", "spruce_planks"])
    p.fill(1, -3, 4, 7, -1, 12, "cobblestone")
    p.clear(1, 1, 4, 7, 14, 12)
    timber_walls(p, 1, 4, 7, 12, 1, 3, WALL, gap=3)
    timber_walls(p, 1, 4, 7, 12, 4, 7, WALL, gap=3)
    p.ring(1, 4, 7, 12, 1, 1, "stripped_dark_oak_log")
    for z in range(4, 13):
        for x in range(1, 8):
            if (x in (1, 7) or z in (4, 12)) and p.name(x, 1, z) != "dark_oak_log":
                p.set(x, 1, z, "stripped_dark_oak_log")
    # Lattice front, door, shutters.
    for x in (2, 3, 5, 6):
        p.fill(x, 2, 4, x, 3, 4, "spruce_fence")
        p.set(x, 1, 4, "spruce_trapdoor[facing=north,half=bottom,open=false]")
    p.fill(cx, 1, 4, cx, 3, 4, "air")
    p.door(cx, 1, 4, "south", "dark_oak")
    p.set(cx, 3, 4, "stripped_dark_oak_log[axis=x]")
    for x in (2, 3, 5, 6):
        p.set(x, 2, 5, "white_stained_glass_pane")
        p.set(x, 3, 5, "white_stained_glass_pane")
    for x in (3, 5):
        p.set(x, 6, 4, "spruce_fence")
        p.set(x, 5, 4, "spruce_fence")
        p.set(x, 6, 5, "white_stained_glass_pane")
        p.set(x, 5, 5, "white_stained_glass_pane")
    for z in (7, 9):
        for x in (1, 7):
            p.set(x, 6, z, "white_stained_glass_pane")
    shutters(p, 4, 6, 12, "south")
    # Pent eave over the shop front, then the long gable.
    for x in range(0, 9):
        p.set(x, 4, 2, "deepslate_tile_slab[type=top]")
        p.set(x, 5, 3, "deepslate_tile_stairs[facing=north]")
        p.set(x, 4, 3, "stripped_dark_oak_log[axis=x]")
    p.fill(0, 4, 2, 0, 4, 2, "deepslate_tile_slab[type=bottom]")
    p.gable(0, 3, 8, 13, 8, "x", "s", TILE, wall=WALL, overhang=1)
    # Stair and upper floor.
    p.fill(1, 4, 5, 7, 4, 11, "spruce_planks")
    for k in range(4):
        p.set(6, 1 + k, 6 + k, "spruce_stairs[facing=north]")
        if k < 3:
            p.set(6, 4, 6 + k, "air")
    # Ground: shop and library.
    for z in (6, 8, 10):
        post(p, 2, z, 1, 3, "bookshelf")
    p.set(3, 1, 10, "lectern[facing=east]")
    p.resident(4, 1, 10, "librarian", "plains")
    p.set(3, 1, 6, "bookshelf")
    p.set(5, 1, 11, "spruce_slab[type=bottom]")
    p.set(5, 1, 12, "barrel[facing=up]", {"LootTable": ("string", HOUSE_LOOT)})
    for z in (6, 10):
        p.set(4, 3, z, "lantern[hanging=true]")
        p.fill(2, 4, z, 5, 4, z, "stripped_dark_oak_log[axis=x]")
    p.bed(2, 5, 9, "north", "blue")
    p.bed(3, 5, 9, "north", "white")
    for z in (6, 10):
        p.set(4, 7, z, "lantern[hanging=true]")
        p.fill(1, 8, z, 7, 8, z, "air")
    p.set(5, 5, 11, "flower_pot")
    return p


def teahouse():
    """A raised tea pavilion with shoji walls and a pyramid roof, behind a raked garden with stepping stones."""
    p = Piece(11, 14)
    cx = 5
    p.entrance(cx, PATH)
    for z in (1, 2, 3):
        p.set(cx, 0, z, "stone_bricks")
    p.set(cx, 1, 3, "stone_brick_stairs[facing=north]")
    for x in range(1, 5):
        for z in range(1, 4):
            if scatter(x, 0, z) % 5:
                p.set(x, 0, z, GRAVEL)
    for x in range(6, 10):
        for z in range(1, 3):
            if scatter(x, 0, z) % 5:
                p.set(x, 0, z, GRAVEL)
    p.set(3, 1, 2, "andesite")
    p.set(7, 1, 3, "mossy_cobblestone")
    for x in (4, 6):
        p.set(x, 0, 1, "stone_bricks")
        post(p, x, 1, 1, 3, "dark_oak_log")
    p.fill(3, 4, 1, 7, 4, 1, "deepslate_tile_slab[type=bottom]")
    p.fill(4, 3, 1, 6, 3, 1, "stripped_dark_oak_log[axis=x]")
    for x in (1, 2, 3, 7, 8, 9):
        p.set(x, 0, 1, "stone_bricks")
        p.set(x, 1, 1, "bamboo_fence")
    toro(p, 9, 3)
    for x in (2, 8):
        p.set(x, 0, 2, "moss_block")
        p.set(x, 1, 2, "flowering_azalea")
    plinth(p, 1, 4, 9, 12, PLANK)
    p.clear(1, 2, 4, 9, 12, 12)
    p.ring(2, 5, 8, 11, 2, 2, "spruce_planks")
    for y in (3, 4, 5):
        p.ring(2, 5, 8, 11, y, y, "white_stained_glass_pane")
    p.ring(2, 5, 8, 11, 6, 6, "stripped_dark_oak_log")
    for x in range(2, 9):
        for z in (5, 11):
            p.set(x, 6, z, "stripped_dark_oak_log[axis=x]")
    for x in (2, 4, 6, 8):
        for z in (5, 8, 11):
            post(p, x, z, 2, 5, FRAME)
    p.fill(cx, 2, 5, cx, 5, 5, "air")
    p.door(cx, 2, 5, "south", "bamboo")
    p.set(cx, 4, 5, "white_stained_glass_pane")
    for x in range(3, 8):
        p.fill(x, 2, 6, x, 2, 10, "air")
    for x in range(3, 8):
        for z in range(6, 11):
            p.set(x, 1, z, "bamboo_mosaic")
    for x in range(3, 8):
        for z in range(6, 11):
            if (x + z) % 2 == 1:
                p.set(x, 2, z, TATAMI)
    box, y = p.hip(0, 3, 10, 13, 7, "btss", TILE, curl=True)
    for x in (4, 6):
        p.fill(x, 7, 6, x, 7, 10, "stripped_dark_oak_log[axis=z]")
        p.set(x, 6, 8, "lantern[hanging=true]")
    # Furnishings.
    p.set(4, 2, 9, "spruce_slab[type=bottom]")
    p.set(5, 2, 9, "brewing_stand")
    p.set(6, 2, 9, "spruce_slab[type=bottom]")
    p.set(4, 2, 8, "red_carpet")
    p.set(6, 2, 8, "red_carpet")
    p.resident(5, 2, 8, "cleric", "plains")
    p.bed(3, 2, 7, "south", "green")
    p.chest(7, 2, 10, "west", HOUSE_LOOT)
    p.set(4, 2, 10, "flower_pot")
    return p


def pagoda():
    """A three-tier pagoda: red timber and white plaster, curled tile roofs, a spire. The village landmark."""
    p = Piece(11, 12)
    cx = 5
    p.entrance(cx, PATH)
    p.set(cx, 0, 1, "stone_bricks")
    p.set(cx, 1, 1, "stone_brick_stairs[facing=north]")
    p.fill(1, 0, 2, 9, 1, 10, "stone_bricks")
    p.fill(1, -3, 2, 9, -1, 10, "cobblestone")
    p.clear(1, 2, 2, 9, 24, 10)
    # Tier one: plastered walls, a door, an altar.
    timber_walls(p, 2, 3, 8, 9, 2, 5, WALL, frame=RED, gap=3)
    p.ring(2, 3, 8, 9, 2, 2, "stone_bricks")
    p.fill(cx, 2, 3, cx, 3, 3, "air")
    p.door(cx, 2, 3, "south", "dark_oak")
    shutters(p, 3, 3, 3, "north")
    shutters(p, 7, 3, 3, "north")
    for z in (5, 7):
        shutters(p, 2, 4, z, "west")
        shutters(p, 8, 4, z, "east")
    p.fill(3, 2, 4, 7, 2, 8, "air")
    p.fill(3, 1, 4, 7, 1, 8, "dark_oak_planks")
    p.fill(cx - 1, 2, 8, cx + 1, 2, 8, "chiseled_stone_bricks")
    p.set(cx, 3, 8, "candle[candles=3,lit=true]")
    p.fill(cx, 1, 4, cx, 1, 7, "red_terracotta")
    for x in (3, 7):
        p.set(x, 5, 6, "lantern[hanging=true]")
        p.fill(x, 5, 4, x, 5, 8, "stripped_dark_oak_log[axis=z]")
        p.set(x, 4, 6, "lantern[hanging=true]")
    # Tier two: floor, walls, rail.
    p.hip(0, 1, 10, 11, 6, "bt", TILE, courses=2, curl=True)
    p.fill(2, 6, 3, 8, 6, 9, "dark_oak_planks")
    p.ring(2, 3, 8, 9, 7, 7, "mangrove_fence")
    p.ring(3, 4, 7, 8, 7, 8, WALL)
    p.ring(3, 4, 7, 8, 9, 9, "stripped_dark_oak_log")
    for x, z in ((3, 4), (7, 4), (3, 8), (7, 8)):
        post(p, x, z, 7, 9, RED)
    for x, z in ((5, 4), (5, 8), (3, 6), (7, 6)):
        p.set(x, 8, z, "white_stained_glass_pane")
    p.set(cx, 7, 6, "lantern")
    p.set(cx, 6, 6, "stone_bricks")
    # Tier three.
    p.hip(1, 2, 9, 10, 10, "bt", TILE, courses=2, curl=True)
    p.fill(3, 10, 4, 7, 10, 8, "dark_oak_planks")
    p.ring(4, 5, 6, 7, 11, 13, WALL)
    for x, z in ((4, 5), (6, 5), (4, 7), (6, 7)):
        post(p, x, z, 11, 13, RED)
    for x, z in ((5, 5), (5, 7), (4, 6), (6, 6)):
        p.set(x, 12, z, "white_stained_glass_pane")
    p.set(cx, 11, 6, "lantern")
    p.set(cx, 10, 6, "stone_bricks")
    box, y = p.hip(2, 3, 8, 9, 14, "bts", TILE, curl=True)
    for dy in (1, 2, 3):
        p.set(cx, y + dy, 6, "lightning_rod[facing=up]")
    for x, z in ((0, 5), (10, 5), (5, 1)):
        p.set(x, 5, z, "lantern[hanging=true]")
    return p


def bathhouse():
    """A gabled bathhouse with an indoor tub, a boiler chimney and a rock pool in a screened yard."""
    p = Piece(13, 13)
    cx = 4
    p.entrance(cx, PATH)
    p.fill(cx, 0, 1, cx, 0, 2, STEPPING)
    p.fill(1, 0, 3, 7, 0, 9, "spruce_planks")
    p.fill(1, -3, 3, 7, -1, 9, "cobblestone")
    p.clear(1, 1, 3, 7, 9, 9)
    timber_walls(p, 1, 3, 7, 9, 1, 4, "spruce_planks", gap=3)
    p.ring(1, 3, 7, 9, 1, 1, "stone_bricks")
    p.fill(cx, 1, 3, cx, 2, 3, "air")
    p.door(cx, 1, 3, "south", "spruce")
    p.set(cx, 3, 3, "dark_oak_trapdoor[facing=south,half=top,open=false]")
    p.fill(7, 1, 6, 7, 2, 6, "air")
    p.door(7, 1, 6, "west", "spruce")
    for z in (5, 7):
        shutters(p, 1, 3, z, "west")
    p.set(2, 3, 3, "white_stained_glass_pane")
    p.set(6, 3, 3, "white_stained_glass_pane")
    p.gable(0, 2, 8, 10, 5, "x", "s", TILE, wall=WALL, overhang=1)
    # Front porch under a lower pent eave.
    for x in range(0, 9):
        p.set(x, 4, 1, "deepslate_tile_stairs[facing=north]")
        p.set(x, 4, 2, "deepslate_tile_slab[type=bottom]")
    for x in (1, 7):
        post(p, x, 1, 1, 3, "dark_oak_log")
    p.fill(1, 3, 1, 7, 3, 1, "stripped_dark_oak_log[axis=x]")
    p.set(2, 2, 1, "lantern[hanging=true]")
    p.set(6, 2, 1, "lantern[hanging=true]")
    # Boiler chimney behind.
    p.fill(3, 0, 10, 5, 1, 10, "stone_bricks")
    top = max(y for (x, y, z) in p.blocks if x == 4 and z == 10)
    p.fill(4, 2, 10, 4, top + 2, 10, "stone_bricks")
    p.set(4, top + 3, 10, "campfire[lit=true]")
    # Indoors: tub, changing corner, bed.
    p.fill(4, 0, 7, 5, 0, 8, "water")
    p.fill(4, -1, 7, 5, -1, 8, "stone_bricks")
    for x, z in ((4, 6), (5, 6), (3, 7), (3, 8), (6, 7), (6, 8)):
        p.set(x, 1, z, "stone_brick_slab[type=bottom]")
    p.set(2, 1, 4, "barrel[facing=up]")
    p.resident(3, 1, 5, "fisherman", "plains")
    p.bed(2, 1, 8, "north", "light_blue")
    p.chest(6, 1, 4, "south", HOUSE_LOOT)
    for x, z in ((3, 6), (5, 6), (3, 8), (5, 8)):
        p.fill(x, 4, z, x, 4, z, "stripped_dark_oak_log[axis=z]")
    p.set(2, 3, 6, "lantern[hanging=true]")
    p.set(6, 3, 6, "lantern[hanging=true]")
    # Rock pool in a bamboo-screened yard.
    for x in range(9, 13):
        for z in range(3, 10):
            if x in (9, 12) or z in (3, 9):
                p.set(x, 0, z, ["stone", "andesite", "mossy_cobblestone"])
            else:
                p.set(x, 0, z, "water")
                p.set(x, -1, z, "stone")
    p.set(8, 0, 6, STEPPING)
    p.set(9, 0, 6, "stone_bricks")
    for z in range(3, 10):
        post(p, 12, z, 1, 2, "bamboo_fence") if z != 6 else None
    for x in range(9, 13):
        post(p, x, 9, 1, 2, "bamboo_fence")
    p.set(12, 3, 6, "lantern")
    post(p, 12, 6, 1, 2, "stone_brick_wall")
    p.set(10, 1, 3, "cobblestone_slab")
    p.set(11, 1, 3, "mossy_cobblestone")
    p.set(9, 1, 8, "andesite_slab")
    return p


def swordsmith():
    """A smithy: a low open forge bay under a pyramid roof, with a stone chimney, joined to a gabled house."""
    p = Piece(15, 12)
    p.entrance(3, PATH)
    for x, z in ((3, 1), (3, 2), (2, 2)):
        p.set(x, 0, z, STEPPING)
    p.fill(1, 0, 3, 5, 0, 7, ["stone_bricks", "cobblestone", "andesite"])
    p.fill(6, 0, 3, 12, 0, 9, "spruce_planks")
    p.fill(1, -3, 3, 12, -1, 9, "cobblestone")
    p.fill(1, -3, 3, 5, -1, 7, "cobblestone")
    p.clear(1, 1, 3, 12, 12, 9)
    for x, z in ((1, 3), (5, 3), (1, 7)):
        post(p, x, z, 1, 3, "dark_oak_log")
    p.fill(1, 3, 3, 5, 3, 3, "stripped_dark_oak_log[axis=x]")
    p.fill(1, 3, 3, 1, 3, 7, "stripped_dark_oak_log[axis=z]")
    p.fill(1, 1, 7, 5, 3, 7, "stone_bricks")
    p.gable(0, 2, 5, 8, 4, "x", "s", TILE, wall=WALL, overhang=1)
    timber_walls(p, 6, 3, 12, 9, 1, 3, WALL, gap=3)
    p.ring(6, 3, 12, 9, 1, 1, "stone_bricks")
    p.gable(5, 2, 13, 10, 4, "z", "s", TILE, wall=WALL, overhang=1)
    p.fill(5, 5, 5, 5, 6, 5, WALL)
    p.set(5, 5, 4, WALL)
    p.set(5, 5, 6, WALL)
    p.fill(6, 1, 5, 6, 2, 5, "air")
    p.door(6, 1, 5, "east", "spruce")
    for x in (8, 10):
        shutters(p, x, 2, 3, "north")
    for z in (5, 7):
        shutters(p, 12, 2, z, "east")
    # Forge: furnace under a chimney through the roof, anvil, grindstone, quench trough.
    p.set(3, 1, 6, "furnace[facing=north,lit=true]")
    p.fill(3, 2, 7, 3, 7, 7, "stone_bricks")
    p.set(3, 8, 7, "stone_brick_slab[type=bottom]")
    p.set(4, 1, 6, "grindstone[face=floor,facing=north]")
    p.set(2, 1, 5, "anvil[facing=east]")
    p.set(2, 0, 6, "water")
    p.set(2, -1, 6, "stone_bricks")
    p.resident(3, 1, 4, "weaponsmith", "plains")
    p.set(1, 1, 5, "stone_brick_wall")
    p.set(1, 2, 5, "lantern")
    p.set(5, 1, 6, "stone_brick_wall")
    p.set(5, 2, 6, "lantern")
    p.set(4, 3, 5, "lantern[hanging=true]")
    # House: beds, chest, table.
    p.bed(11, 1, 8, "north", "gray")
    p.bed(10, 1, 8, "north", "black")
    p.chest(7, 1, 8, "east", HOUSE_LOOT)
    p.set(9, 1, 5, "dark_oak_slab[type=bottom]")
    p.set(8, 1, 5, "spruce_stairs[facing=east]")
    p.set(10, 1, 5, "spruce_stairs[facing=west]")
    p.set(11, 1, 4, "flower_pot")
    p.set(9, 3, 5, "lantern[hanging=true]")
    p.set(9, 3, 8, "lantern[hanging=true]")
    return p


def kura():
    """A white plaster storehouse on a stone plinth, black wainscot, barred windows and a double tile roof."""
    p = Piece(9, 12)
    cx = 4
    p.entrance(cx, PATH)
    p.fill(cx, 0, 1, cx, 0, 2, STEPPING)
    p.set(cx, 0, 3, "stone_bricks")
    p.set(cx, 1, 3, "stone_brick_stairs[facing=north]")
    for x in (cx - 1, cx + 1):
        p.set(x, 0, 2, "stone_bricks")
        post(p, x, 2, 1, 2, "dark_oak_fence")
        p.set(x, 3, 2, "deepslate_tile_stairs[facing=north]")
    p.set(cx, 3, 2, "deepslate_tile_stairs[facing=north]")
    p.fill(1, 0, 4, 7, 1, 10, "stone_bricks")
    p.fill(1, -3, 4, 7, -1, 10, "cobblestone")
    p.clear(1, 2, 4, 7, 12, 10)
    p.ring(1, 4, 7, 10, 2, 2, "deepslate_tiles")
    for x in range(1, 8):
        for z in range(4, 11):
            if x in (1, 7) or z in (4, 10):
                p.set(x, 3, z, "deepslate_tiles" if (x + z) % 2 else "polished_deepslate")
    p.ring(1, 4, 7, 10, 4, 6, "calcite")
    p.corners(1, 4, 7, 10, 2, 6, "polished_deepslate")
    p.ring(1, 4, 7, 10, 7, 7, "stripped_dark_oak_log[axis=x]")
    p.fill(cx, 2, 4, cx, 4, 4, "air")
    p.door(cx, 2, 4, "south", "dark_oak")
    p.set(cx, 4, 4, "dark_oak_trapdoor[facing=south,half=top,open=false]")
    for z in (6, 8):
        for x in (1, 7):
            p.set(x, 5, z, "iron_bars")
    for x in (3, 5):
        p.set(x, 5, 4, "iron_bars")
        p.set(x, 5, 10, "iron_bars")
    # Skirt roof around the walls, then the gable above.
    for x in range(0, 9):
        for z in range(3, 12):
            if x in (0, 8) or z in (3, 11):
                facing = "north" if z == 3 else "south" if z == 11 else "west" if x == 0 else "east"
                p.set(x, 4, z, f"deepslate_tile_stairs[facing={facing}]")
    p.gable(0, 3, 8, 11, 8, "z", "s", TILE, wall=WALL, overhang=1)
    p.set(cx, 9, 4, "iron_bars")
    p.set(cx, 9, 10, "iron_bars")
    # Inside: shelves, ledger table, bed, chest.
    p.fill(2, 1, 5, 6, 1, 9, "spruce_planks")
    for z in (6, 8):
        for x in (2, 6):
            p.set(x, 2, z, "chiseled_bookshelf[facing=east]" if x == 2 else "chiseled_bookshelf[facing=west]")
    p.set(5, 2, 9, "cartography_table")
    p.resident(4, 2, 8, "cartographer", "plains")
    p.bed(2, 2, 9, "north", "brown")
    p.chest(6, 2, 9, "west", HOUSE_LOOT)
    p.set(3, 2, 5, "hay_block")
    p.set(6, 2, 5, "decorated_pot")
    p.set(4, 5, 7, "lantern[hanging=true]")
    p.fill(2, 7, 7, 6, 7, 7, "air")
    return p


PLAZA = ["stone_bricks", "stone_bricks", "andesite", "gravel", "mossy_stone_bricks"]
STRIPE = ["red_wool", "white_wool"]


def booth(p, bx, bz, goods):
    """A stall 5 wide: striped awning on four posts, a counter, the stall block and its merchant."""
    for x in (bx, bx + 4):
        for z in (bz, bz + 3):
            post(p, x, z, 1, 3, "spruce_fence")
    for x in range(bx, bx + 5):
        for z in range(bz, bz + 3):
            p.set(x, 4, z, STRIPE[(x - bx) % 2])
        p.set(x, 4, bz + 3, "red_nether_brick_stairs[facing=south]" if (x - bx) % 2 == 0 else "quartz_stairs[facing=south]")
        p.set(x, 1, bz + 3, "spruce_slab[type=top]")
    p.fill(bx + 1, 1, bz, bx + 3, 1, bz, "spruce_planks")
    p.set(bx + 2, 1, bz + 1, "overworldodds:japanese_stall")
    p.set(bx + 1, 1, bz + 1, "spruce_trapdoor[facing=east,half=bottom,open=true]")
    for k, item in enumerate(goods):
        p.set(bx + 1 + k, 2, bz + 3, item)
    p.set(bx + 2, 3, bz + 1, "lantern[hanging=true]")
    return bx + 2, bz + 2


def market():
    """A plaza around a sakura with a bell frame, three striped booths and strings of lanterns."""
    p = Piece(17, 17)
    p.entrance(8, PATH)
    for z in range(1, 16):
        for x in range(1, 16):
            edge = x in (1, 15) or z in (1, 15)
            if not (edge and scatter(x, 0, z) % 3 == 0):
                p.set(x, 0, z, PLAZA)
    for z in range(0, 9):
        p.set(8, 0, z, STEPPING)
    for x in (0, 15, 16):
        p.set(x, 0, 8, PATH)
    for z in (15, 16):
        p.set(3, 0, z, PATH)
    # Sakura in a stone ring with benches.
    for x in range(6, 11):
        for z in range(6, 11):
            if x in (6, 10) or z in (6, 10):
                p.set(x, 0, z, "stone_bricks")
                if (x, z) not in ((6, 6), (6, 10), (10, 6), (10, 10)) and x != 8 and z != 8:
                    p.set(x, 1, z, "stone_brick_slab[type=bottom]")
    tree(p, 8, 8, 4)
    p.set(8, 0, 8, "grass_block")
    for x, z in ((6, 6), (10, 6), (6, 10), (10, 10)):
        toro(p, x, z, 1)
    goods = (
        ["pumpkin", "melon", "hay_block"],
        ["lantern", "potted_bamboo", "lantern"],
        ["potted_cherry_sapling", "decorated_pot", "potted_azalea_bush"],
    )
    for (bx, bz), g in zip(((1, 2), (11, 2), (6, 12)), goods):
        mx, mz = booth(p, bx, bz, g)
        merchant(p, mx, 1, mz, "japanese", "plains")
    # Bell frame.
    post(p, 12, 11, 1, 3, "dark_oak_fence")
    post(p, 14, 11, 1, 3, "dark_oak_fence")
    p.fill(12, 4, 11, 14, 4, 11, "stripped_dark_oak_log[axis=x]")
    p.set(13, 3, 11, "bell[attachment=ceiling,facing=north]")
    # Strings of paper lanterns on tall poles.
    for x, z in ((6, 4), (10, 4), (3, 14), (4, 10)):
        post(p, x, z, 1, 5, "spruce_fence")
    p.fill(7, 5, 4, 9, 5, 4, "iron_chain[axis=x]")
    p.fill(4, 5, 11, 4, 5, 13, "iron_chain[axis=z]")
    for x in (7, 8, 9):
        p.set(x, 4, 4, "lantern[hanging=true]")
    p.jigsaw(16, 1, 8, "east", "street", "street", pool_id("japanese", "streets"))
    p.jigsaw(0, 1, 8, "west", "street", "street", pool_id("japanese", "streets"))
    p.jigsaw(3, 1, 16, "south", "street", "street", pool_id("japanese", "streets"))
    return p


def pond_garden():
    """A koi pond crossed by an arched plank bridge, with stone lanterns on the bank."""
    p = Piece(7, 7)
    p.entrance(3, PATH)
    p.ring(1, 1, 5, 5, 0, 0, ["stone_bricks", "mossy_stone_bricks", "cobblestone"])
    p.fill(2, 0, 2, 4, 0, 4, "water")
    p.fill(2, -1, 2, 4, -1, 4, "stone_bricks")
    p.set(3, 1, 1, "spruce_stairs[facing=north]")
    p.fill(3, 1, 2, 3, 1, 4, "spruce_planks")
    p.set(3, 1, 5, "spruce_stairs[facing=south]")
    p.set(3, 2, 3, "spruce_slab[type=bottom]")
    p.set(3, 1, 3, "spruce_planks")
    for x, z in ((2, 1), (4, 1), (2, 5), (4, 5)):
        post(p, x, z, 1, 1, "dark_oak_fence")
        p.set(x, 2, z, "lantern")
    toro(p, 1, 1)
    toro(p, 5, 5)
    return p


def lantern_group():
    """Three stone lanterns of different heights on raked gravel."""
    p = Piece(5, 5)
    p.entrance(2, PATH)
    p.fill(0, 0, 1, 4, 0, 4, GRAVEL)
    toro(p, 1, 2)
    toro(p, 3, 3, shaft=2)
    toro(p, 4, 1, shaft=0)
    p.set(2, 1, 4, "mossy_cobblestone")
    p.set(0, 1, 3, "azure_bluet")
    p.set(0, 0, 3, "grass_block")
    return p


def cherry_bench():
    """A cherry tree with a bench and fallen petals."""
    p = Piece(7, 7)
    p.entrance(3, PATH)
    p.fill(1, 0, 1, 5, 0, 5, "grass_block")
    tree(p, 4, 3, 5)
    p.set(2, 1, 2, "spruce_stairs[facing=east]")
    p.set(2, 1, 3, "spruce_slab[type=bottom]")
    p.set(2, 1, 4, "spruce_stairs[facing=east]")
    p.set(5, 1, 5, "pink_petals[flower_amount=3]")
    p.set(5, 1, 1, "pink_petals[flower_amount=2]")
    p.set(1, 0, 1, "stone_bricks")
    p.set(1, 1, 1, "stone_brick_wall")
    p.set(1, 2, 1, "lantern")
    return p


def zen_garden():
    """A dry garden: quartz sand raked into gravel rings round three mossy rock groups, in a low stone edge."""
    p = Piece(7, 7)
    p.entrance(3, PATH)
    p.ring(0, 1, 6, 6, 0, 0, "stone_bricks")
    p.ring(0, 1, 6, 6, 1, 1, "stone_brick_slab[type=bottom]")
    p.set(3, 1, 1, "air")
    p.fill(1, 0, 1, 5, 0, 5, "smooth_quartz")
    p.set(3, 0, 1, PATH)
    for cx, cz in ((2, 3), (4, 4), (5, 2)):
        for x in range(cx - 1, cx + 2):
            for z in range(cz - 1, cz + 2):
                if 1 <= x <= 5 and 2 <= z <= 5 and abs(x - cx) + abs(z - cz) == 1:
                    p.set(x, 0, z, "gravel")
    p.set(3, 0, 2, "smooth_quartz")
    p.set(2, 1, 3, "mossy_cobblestone")
    p.set(1, 1, 3, "cobblestone")
    p.set(4, 1, 4, "cobblestone")
    p.set(4, 1, 5, "mossy_cobblestone_slab[type=bottom]")
    p.set(5, 1, 2, "mossy_cobblestone")
    p.set(1, 0, 5, "moss_block")
    p.set(1, 1, 5, "flowering_azalea")
    toro(p, 6, 6)
    return p


def bamboo_grove():
    """Bamboo on podzol and moss with a short path and a lantern post."""
    p = Piece(7, 7)
    p.entrance(3, PATH)
    for z in range(1, 5):
        p.set(3, 0, z, PATH)
    for x in range(7):
        for z in range(1, 7):
            if x != 3:
                p.set(x, 0, z, ["podzol", "moss_block", "podzol"][scatter(x, 0, z) % 3])
    for x in (0, 1, 2, 4, 5, 6):
        for z in range(1, 7):
            if (x + z) % 2 == 0 and (x, z) != (2, 2):
                h = 4 + (x * 5 + z * 3) % 5
                for y in range(1, h + 1):
                    p.set(x, y, z, "bamboo[age=1,leaves=large,stage=1]" if y >= h - 1 else "bamboo[age=1,leaves=small,stage=1]")
    post(p, 2, 2, 1, 1, "dark_oak_fence")
    p.set(2, 2, 2, "lantern")
    return p


VILLAGE = Village(
    "japanese",
    Street(PATH, ["stone_brick_wall", "stone_brick_wall", "lantern"], "dark_oak_planks"),
    centre(),
    market(),
    {
        "minka": (minka(), 3),
        "machiya": (machiya(), 3),
        "teahouse": (teahouse(), 2),
        "pagoda": (pagoda(), 1),
        "bathhouse": (bathhouse(), 2),
        "swordsmith": (swordsmith(), 2),
        "kura": (kura(), 2),
    },
    {
        "pond_garden": (pond_garden(), 2),
        "lantern_group": (lantern_group(), 2),
        "cherry_bench": (cherry_bench(), 2),
        "zen_garden": (zen_garden(), 1),
        "bamboo_grove": (bamboo_grove(), 1),
    },
)
