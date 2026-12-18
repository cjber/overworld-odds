"""The Egyptian village: battered pylons, sandstone courts, mudbrick houses with roof terraces, a sphinx."""

from piece import NAMESPACE, OPPOSITE, STEP, Piece
from village import Street, Village, guardian, merchant, pool_id

PATH = ["sandstone", "smooth_sandstone", "cut_sandstone", "sandstone", "packed_mud"]
MUDW = ["mud_bricks", "mud_bricks", "mud_bricks", "packed_mud"]
PLASTER = ["smooth_sandstone", "smooth_sandstone", "white_terracotta"]
WALL = ["sandstone", "sandstone", "sandstone", "cut_sandstone"]
FLOOR = ["smooth_sandstone", "smooth_sandstone", "sandstone", "cut_sandstone"]
HOUSE_LOOT = "minecraft:chests/village/village_desert_house"
CENTRE_LOOT = "overworldodds:mythic_villages/chests/egyptian"


COMPASS = ["north", "east", "south", "west"]


class Turned:
    """Draws in a frame of its own: u runs across the front, v from the back towards the front (south)."""

    def __init__(self, p, x0, z0, across, deep, front):
        self.p, self.shift = p, COMPASS.index(front) - 2
        self.east, self.south = STEP[self.face("east")], STEP[front]
        corners = [self.cell(u, v) for u in (0, across - 1) for v in (0, deep - 1)]
        self.x0 = x0 - min(x for x, _ in corners)
        self.z0 = z0 - min(z for _, z in corners)

    def face(self, side):
        return COMPASS[(COMPASS.index(side) + self.shift) % 4]

    def cell(self, u, v):
        return (u * self.east[0] + v * self.south[0], u * self.east[1] + v * self.south[1])

    def at(self, u, v):
        dx, dz = self.cell(u, v)
        return self.x0 + dx, self.z0 + dz

    def set(self, u, y, v, state):
        x, z = self.at(u, v)
        self.p.set(x, y, z, state)

    def fill(self, u0, y0, v0, u1, y1, v1, state):
        for u in range(u0, u1 + 1):
            for v in range(v0, v1 + 1):
                for y in range(y0, y1 + 1):
                    self.set(u, y, v, state)

    def stairs(self, kind, side, u, y, v, half="bottom"):
        self.set(u, y, v, stairs(kind, self.face(side), half))


def stairs(kind, facing, half="bottom"):
    return f"{kind}_stairs[facing={facing},half={half}]"


def foundation(p, x0, z0, x1, z1):
    """Sandstone below the floor, so that nothing stands on loose sand."""
    p.fill(x0, -p.foundation, z0, x1, -1, z1, "sandstone")


def ledge(p, x0, z0, x1, z1, y, kind="sandstone", half="bottom"):
    """A ring of stairs with the tall side inwards, so the low step faces out like a hip roof's first course."""
    for z in range(z0, z1 + 1):
        p.set(x0, y, z, stairs(kind, "east", half))
        p.set(x1, y, z, stairs(kind, "west", half))
    for x in range(x0, x1 + 1):
        p.set(x, y, z0, stairs(kind, "south", half))
        p.set(x, y, z1, stairs(kind, "north", half))


def battered(p, x0, z0, x1, z1, y, courses, every, state):
    """A solid block that leans in: it shrinks by one every few courses, the last course before each step a stair ring."""
    for k in range(courses):
        s = k // every
        p.fill(x0 + s, y + k, z0 + s, x1 - s, y + k, z1 - s, state)
        if k % every == every - 1 and k + 1 < courses:
            ledge(p, x0 + s, z0 + s, x1 - s, z1 - s, y + k)


def column(p, x, z, y0, top, style="lotus"):
    """A shaft with a blue band and a flared capital: lotus bud or palm crown."""
    p.set(x, y0, z, "sandstone_slab[type=bottom]")
    p.fill(x, y0 + 1, z, x, top - 2, z, ["smooth_sandstone", "cut_sandstone"])
    p.set(x, top - 2, z, "blue_terracotta")
    p.set(x, top - 1, z, "chiseled_sandstone")
    p.set(x, top, z, "chiseled_sandstone")
    for side, (dx, dz) in STEP.items():
        p.set(x + dx, top, z + dz, stairs("sandstone", OPPOSITE[side], "top"))
    if style == "palm":
        for dx in (-1, 1):
            for dz in (-1, 1):
                p.set(x + dx, top, z + dz, "sandstone_slab[type=top]")


def lamp_post(p, x, y, z):
    p.fill(x, y, z, x, y + 1, z, "sandstone_wall")
    p.set(x, y + 2, z, "lantern")


def palm(p, x, z, y0, height):
    """A date palm: a slim jungle trunk with a crown of leaves drooping at the tips."""
    p.fill(x, y0, z, x, y0 + height - 1, z, "jungle_log")
    top = y0 + height
    p.set(x, top, z, "jungle_leaves")
    p.set(x, top + 1, z, "jungle_leaves")
    for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1), (1, 1), (1, -1), (-1, 1), (-1, -1)):
        p.set(x + dx, top, z + dz, "jungle_leaves")
        p.set(x + 2 * dx, top - 1, z + 2 * dz, "jungle_leaves")


def obelisk(p, x, z, y0, height):
    """A tall needle on a stepped plinth with a gold tip."""
    p.fill(x - 2, y0, z - 2, x + 2, y0, z + 2, "smooth_sandstone")
    p.fill(x - 1, y0 + 1, z - 1, x + 1, y0 + 2, z + 1, "cut_sandstone")
    ledge(p, x - 2, z - 2, x + 2, z + 2, y0 + 1)
    p.fill(x - 1, y0 + 3, z - 1, x + 1, y0 + 3, z + 1, "smooth_sandstone")
    ledge(p, x - 1, z - 1, x + 1, z + 1, y0 + 3, "smooth_sandstone")
    p.fill(x, y0 + 3, z, x, y0 + height - 2, z, ["smooth_sandstone", "cut_sandstone"])
    for y in (y0 + 5, y0 + 8):
        p.set(x, y, z, "chiseled_sandstone")
    p.set(x, y0 + height - 1, z, "gold_block")


def pylon(p, x0, x1, z0, z1):
    """One tower of a gate: leaning walls, a frieze, a cornice and a flagpole in front."""
    battered(p, x0, z0, x1, z1, 1, 12, 6, WALL)
    top = 13
    p.fill(x0 + 1, 11, z0 + 1, x1 - 1, 11, z1 - 1, "sandstone")
    for x in range(x0 + 1, x1):
        p.set(x, 11, z0 + 1, "chiseled_sandstone" if x % 2 else "blue_terracotta")
    p.fill(x0 + 1, 12, z0 + 1, x1 - 1, 12, z1 - 1, "cut_sandstone")
    ledge(p, x0, z0, x1, z1, 13, "sandstone", "top")
    p.fill(x0 + 1, 13, z0 + 1, x1 - 1, 13, z1 - 1, "smooth_sandstone")
    cx = (x0 + x1) // 2
    p.set(cx, 0, 1, "sandstone")
    p.fill(cx, 1, 1, cx, 15, 1, "acacia_fence")
    p.set(cx, 16, 1, "blue_banner[rotation=0]")
    for dx in (-2, 2):
        p.set(cx + dx, 0, 1, "sandstone")
        p.set(cx + dx, 3, 1, "blue_wall_banner[facing=north]")


def centre():
    """The sanctuary court: a pylon gate, colonnades around the sphinx dais and a stepped shrine."""
    p = Piece(27, 31)
    cx = 13
    p.entrance(cx, PATH)
    p.fill(cx - 1, 0, 0, cx + 1, 0, 1, PATH)
    p.base(cx - 1, 2, cx + 1, 7, FLOOR, "sandstone")
    p.base(2, 8, 24, 23, FLOOR, "sandstone")
    for x0, x1 in ((3, 11), (15, 23)):
        foundation(p, x0, 2, x1, 7)
        pylon(p, x0, x1, 2, 7)
    # The gate: an opening under a lintel.
    p.clear(cx - 1, 1, 2, cx + 1, 7, 7)
    p.fill(cx - 1, 8, 2, cx + 1, 12, 7, "sandstone")
    p.fill(cx - 1, 9, 2, cx + 1, 9, 2, "chiseled_sandstone")
    p.fill(cx - 1, 10, 2, cx + 1, 10, 2, "blue_terracotta")
    p.set(cx, 11, 2, "gold_block")
    p.set(cx, 7, 5, "lantern[hanging=true]")
    # Roofed colonnades down both sides, each with a gate through its wall.
    for wall, col, lo, hi, end in ((1, 5, 1, 5, True), (25, 21, 21, 25, False)):
        p.base(wall, 8, wall, 24, FLOOR, "sandstone")
        p.clear(lo, 1, 8, hi, 7, 24)
        p.fill(wall, 1, 8, wall, 5, 24 if end else 23, WALL)
        p.fill(wall, 1, 17, wall, 4, 19, "air")
        p.fill(wall, 5, 17, wall, 5, 19, "chiseled_sandstone")
        out = wall - 1 if end else wall + 1
        for z in range(8, 25 if end else 24):
            if not 17 <= z <= 19:
                p.set(wall, 4, z, "blue_terracotta" if z % 2 else "chiseled_sandstone")
        for z in (10, 14, 22):
            p.fill(out, 1, z, out, 3, z, "smooth_sandstone")
            p.set(out, 4, z, stairs("sandstone", "east" if end else "west"))
        p.fill(lo, 6, 8, hi, 6, 24 if end else 23, "sandstone")
        p.fill(lo, 7, 8, hi, 7, 24 if end else 23, "smooth_sandstone_slab[type=bottom]")
        inner = col + (1 if end else -1)
        for z in range(8, 25 if end else 24):
            p.set(inner, 6, z, stairs("sandstone", "west" if end else "east", "top"))
        for z in (9, 12, 16, 20, 23):
            column(p, col, z, 1, 5, "lotus" if z % 2 else "palm")
        for z in (10, 14, 18, 22):
            p.set(lo + 2 if end else hi - 2, 5, z, "lantern[hanging=true]")
        p.set(wall + (1 if end else -1), 3, 12, "blue_wall_banner[facing=%s]" % ("east" if end else "west"))
    p.fill(2, 1, 24, 5, 5, 24, WALL)
    p.set(3, 2, 24, "chiseled_sandstone")
    # Obelisks either side of the way in.
    for x in (8, 18):
        obelisk(p, x, 11, 1, 15)
    # The dais of the guardian.
    ledge(p, 9, 14, 17, 22, 1)
    p.fill(10, 1, 15, 16, 1, 21, "smooth_sandstone")
    p.fill(11, 1, 16, 15, 1, 20, "cut_sandstone")
    p.fill(12, 1, 17, 14, 1, 19, "lapis_block")
    p.set(cx, 1, 18, "gold_block")
    for x, z in ((10, 15), (16, 15), (10, 21), (16, 21)):
        lamp_post(p, x, 2, z)
    guardian(p, cx, 2, 18, "sphinx")
    # Pools with papyrus and lotus beside the dais.
    for x0 in (6, 19):
        p.fill(x0, -1, 15, x0 + 1, -1, 20, "sandstone")
        p.fill(x0, 0, 15, x0 + 1, 0, 20, "water")
        for z in (16, 19):
            p.set(x0 + (z % 2), 1, z, "lily_pad")
        p.ring(x0 - 1, 14, x0 + 2, 21, 0, 0, "smooth_sandstone")
        bank = x0 - 1 if x0 == 6 else x0 + 2
        p.set(bank, 0, 15, "sand")
        p.set(bank, 1, 15, "sugar_cane[age=5]")
        p.set(bank, 2, 15, "sugar_cane[age=5]")
    # Stepped sanctuary at the back.
    p.base(7, 24, 19, 30, FLOOR, "sandstone")
    p.fill(7, 1, 24, 19, 1, 30, "smooth_sandstone")
    for x in range(11, 16):
        p.set(x, 1, 23, stairs("sandstone", "south"))
    p.fill(7, 2, 25, 19, 6, 30, "sandstone")
    p.clear(9, 2, 27, 17, 5, 29)
    p.clear(cx - 1, 2, 25, cx + 1, 5, 26)
    p.fill(8, 7, 26, 18, 9, 30, WALL)
    p.fill(10, 10, 27, 16, 11, 30, WALL)
    p.fill(12, 12, 28, 14, 13, 30, WALL)
    p.set(cx, 14, 29, "gold_block")
    for x, y, z in ((8, 10, 27), (18, 10, 27), (11, 12, 28), (15, 12, 28)):
        p.set(x, y, z, "lantern")
    p.chest(cx, 2, 29, "north", CENTRE_LOOT)
    for x in (9, 17):
        p.set(x, 5, 28, "lantern[hanging=true]")
    # Ways out of the court: east and west through the colonnade gates, south down the east side.
    for x in (0, 1, 2, 3, 4, 5):
        p.set(x, 0, 18, PATH)
    for x in (21, 22, 23, 24, 25, 26):
        p.set(x, 0, 18, PATH)
    p.base(22, 24, 24, 30, FLOOR, "sandstone")
    p.jigsaw(0, 1, 18, "west", "none", "street", pool_id("egyptian", "streets"))
    p.jigsaw(26, 1, 18, "east", "none", "street", pool_id("egyptian", "streets"))
    p.jigsaw(23, 1, 30, "south", "none", "street", pool_id("egyptian", "streets"))
    return p


def stall(p, x0, z0, front, awning, goods):
    """A tent-roofed stall, five across and four deep: a shelf wall behind, a counter with goods, a stall block and its trader."""
    t = Turned(p, x0, z0, 5, 4, front)
    t.fill(0, 1, 0, 4, 3, 0, WALL)
    t.fill(0, 3, 0, 4, 3, 0, "blue_terracotta")
    for u, good in zip((0, 4), ("hay_block", "melon")):
        t.set(u, 1, 1, good)
    t.set(1, 1, 1, f"{NAMESPACE}:egyptian_stall")
    t.set(3, 1, 1, "decorated_pot")
    t.set(2, 2, 0, "chiseled_sandstone")
    # Tent: a ridge and two slopes, striped along its length.
    for v in range(4):
        cloth = awning[v % 2]
        t.set(2, 5, v, cloth)
        for u in (1, 3):
            t.set(u, 4, v, cloth)
        for u in (0, 4):
            t.set(u, 3, v, cloth)
    for u in (0, 4):
        for v in (0, 3):
            t.fill(u, 1, v, u, 2, v, "acacia_fence")
    for u, good in zip((1, 2, 3), goods):
        t.set(u, 1, 2, "acacia_planks")
        t.set(u, 2, 2, good)
    t.set(2, 4, 1, "lantern[hanging=true]")
    t.set(2, 4, 3, "lantern[hanging=true]")
    x, z = t.at(2, 1)
    merchant(p, x, 1, z, "egyptian", "desert")


def market():
    """A bazaar round a pool with a small obelisk: three striped stalls, a bell and ways out on three sides."""
    p = Piece(17, 17)
    p.entrance(8, PATH)
    p.base(1, 1, 15, 15, FLOOR, "sandstone")
    for x, z in ((1, 1), (2, 1), (1, 2), (15, 1), (14, 1), (15, 2), (1, 15), (2, 15), (1, 14), (15, 15), (14, 15), (15, 14)):
        p.unset(x, 0, z)
    p.clear(1, 1, 1, 15, 8, 15)
    for z in (0, 1, 2):
        p.set(8, 0, z, PATH)
    stall(p, 2, 3, "south", ("blue_wool", "yellow_wool"), ("melon", "potted_cactus", "decorated_pot"))
    stall(p, 10, 3, "south", ("red_wool", "white_wool"), ("hay_block", "decorated_pot", "pumpkin"))
    stall(p, 2, 12, "north", ("cyan_wool", "orange_wool"), ("potted_dead_bush", "melon", "decorated_pot"))
    # The pool: a low rim, water, an island and a small obelisk.
    p.ring(6, 7, 10, 11, 0, 0, "smooth_sandstone")
    p.ring(6, 7, 10, 11, 1, 1, "sandstone_slab[type=bottom]")
    p.fill(7, -1, 8, 9, -1, 10, "sandstone")
    p.fill(7, 0, 8, 9, 0, 10, "water")
    p.set(8, 0, 9, "smooth_sandstone")
    p.fill(8, 2, 9, 8, 6, 9, ["smooth_sandstone", "cut_sandstone"])
    p.set(8, 7, 9, "gold_block")
    p.set(8, 4, 9, "blue_terracotta")
    ledge(p, 7, 8, 9, 10, 1)
    p.set(8, 1, 9, "cut_sandstone")
    p.set(7, 1, 10, "lily_pad")
    p.set(9, 1, 8, "lily_pad")
    # The bell, hung from a frame.
    for x in (12, 14):
        p.fill(x, 1, 12, x, 3, 12, "acacia_fence")
    p.fill(12, 4, 12, 14, 4, 12, "acacia_planks")
    p.set(13, 3, 12, "bell[attachment=ceiling,facing=north]")
    for x, z in ((7, 2), (9, 2), (4, 9), (13, 8), (8, 13), (12, 14)):
        lamp_post(p, x, 1, z)
    for x, z, side in ((0, 9, "west"), (16, 9, "east"), (9, 16, "south")):
        p.set(x, 0, z, PATH)
        p.jigsaw(x, 1, z, side, "none", "street", pool_id("egyptian", "streets"))
    for x, z in ((5, 9), (11, 9)):
        p.set(x, 1, z, stairs("sandstone", "west" if x == 5 else "east"))
    return p


def deck(p, x0, z0, x1, z1, y):
    """A flat roof: a packed mud deck with a low wall round it."""
    p.fill(x0, y, z0, x1, y, z1, ["packed_mud", "packed_mud", "mud_bricks"])
    p.ring(x0, z0, x1, z1, y + 1, y + 1, "mud_brick_wall")


def mud_room(p, x0, z0, x1, z1, height, y=0, wall=MUDW, band=None):
    """A room on a sandstone plinth with smooth corner posts, an optional painted band and a flat roof."""
    if y == 0:
        p.base(x0, z0, x1, z1, FLOOR, "sandstone")
    p.clear(x0, y + 1, z0, x1, y + height + 1, z1)
    p.ring(x0, z0, x1, z1, y + 1, y + height, wall)
    p.ring(x0, z0, x1, z1, y + 1, y + 1, "sandstone")
    p.corners(x0, z0, x1, z1, y + 1, y + height, "smooth_sandstone")
    if band:
        p.ring(x0, z0, x1, z1, y + height, y + height, band)
    deck(p, x0, z0, x1, z1, y + height + 1)


def window(p, x, y, z, out):
    """A glazed opening with open shutters either side on the outside, and a sill."""
    dx, dz = STEP[out]
    p.set(x, y, z, "glass_pane")
    p.set(x, y - 1, z, "mud_brick_slab[type=top]")
    for s in (-1, 1):
        sx, sz = (x + s, z + dz) if dx == 0 else (x + dx, z + s)
        p.set(sx, y, sz, f"acacia_trapdoor[facing={out},open=true,half=bottom]")


def courtyard_house():
    """A walled courtyard with a lily pool and a palm, a hall behind it and a side wing, under flat roof terraces."""
    p = Piece(13, 14)
    p.entrance(6, PATH)
    p.set(6, 0, 1, PATH)
    palm(p, 10, 5, 0, 5)
    p.set(10, 0, 5, "smooth_sandstone")
    mud_room(p, 1, 8, 11, 12, 3, wall=PLASTER, band="red_terracotta")
    mud_room(p, 1, 2, 4, 7, 3, wall=PLASTER, band="red_terracotta")
    # Court: floor, front wall with a gate, east wall.
    p.base(5, 2, 11, 7, FLOOR, "sandstone")
    p.fill(5, 1, 2, 11, 3, 2, PLASTER)
    p.fill(11, 1, 3, 11, 3, 7, PLASTER)
    p.fill(5, 1, 2, 11, 1, 2, "sandstone")
    p.fill(11, 1, 3, 11, 1, 7, "sandstone")
    p.fill(5, 4, 2, 11, 4, 2, "mud_brick_slab[type=bottom]")
    p.fill(11, 4, 3, 11, 4, 7, "mud_brick_slab[type=bottom]")
    p.fill(6, 1, 2, 6, 2, 2, "air")
    p.set(6, 3, 2, "stripped_acacia_log[axis=x]")
    for x in (5, 7):
        p.fill(x, 4, 2, x, 4, 2, "smooth_sandstone")
        p.set(x, 5, 2, "lantern")
    p.set(6, 4, 2, "blue_terracotta")
    p.fill(8, 0, 4, 9, 0, 6, "water")
    p.set(8, 1, 5, "lily_pad")
    p.set(9, 1, 4, "lily_pad")
    p.set(5, 1, 6, stairs("sandstone", "west"))
    # Hall behind the court.
    p.door(6, 1, 8, "south", "acacia")
    window(p, 3, 2, 8, "north")
    window(p, 9, 2, 8, "north")
    window(p, 3, 2, 12, "south")
    window(p, 9, 2, 12, "south")
    p.bed(2, 1, 9, "south", "light_blue")
    p.set(2, 1, 11, "blue_carpet")
    p.set(10, 1, 11, "barrel[facing=up]")
    p.resident(9, 1, 10, "fisherman", "desert")
    p.chest(10, 1, 9, "west", HOUSE_LOOT)
    for x in (5, 6, 7):
        p.set(x, 1, 10, "blue_carpet" if x == 6 else "light_blue_carpet")
    p.set(4, 1, 11, "decorated_pot")
    p.set(5, 1, 11, stairs("sandstone", "north"))
    for x in (4, 8):
        p.set(x, 3, 10, "lantern[hanging=true]")
    # Side wing: a kitchen with a way up to the roof.
    p.door(4, 1, 5, "west", "acacia")
    window(p, 2, 2, 2, "north")
    p.set(2, 1, 4, "furnace[facing=east]")
    p.set(2, 1, 5, "crafting_table")
    p.set(2, 1, 3, "decorated_pot")
    p.set(3, 3, 4, "lantern[hanging=true]")
    p.fill(5, 1, 3, 5, 4, 3, "ladder[facing=east]")
    p.set(4, 5, 3, "air")
    p.fill(2, 5, 7, 2, 5, 8, "air")
    # A reed awning on the hall roof.
    for x, z in ((7, 9), (10, 9), (7, 11), (10, 11)):
        p.fill(x, 5, z, x, 6, z, "acacia_fence")
    p.fill(7, 7, 9, 10, 7, 11, "bamboo_mosaic_slab[type=bottom]")
    p.set(8, 6, 10, "lantern[hanging=true]")
    p.set(9, 5, 10, "decorated_pot")
    return p


def terrace_house():
    """Two storeys of whitewashed mud brick: a stair outside up to a roof terrace under a reed awning, a cabin above."""
    p = Piece(11, 11)
    p.entrance(4, PATH)
    p.fill(3, 0, 1, 5, 0, 1, PATH)
    mud_room(p, 1, 2, 9, 8, 3, band="blue_terracotta")
    mud_room(p, 1, 2, 5, 8, 3, y=4, band="blue_terracotta")
    p.door(4, 1, 2, "south", "jungle")
    for x in (2, 6, 8):
        window(p, x, 2, 2, "north")
    window(p, 6, 2, 8, "south")
    window(p, 2, 6, 2, "north")
    window(p, 4, 6, 2, "north")
    window(p, 1, 6, 5, "west")
    window(p, 3, 6, 8, "south")
    # The outside stair, one step per block, up to the terrace.
    p.base(10, 2, 10, 5, FLOOR, "sandstone")
    for y, z in ((1, 2), (2, 3), (3, 4), (4, 5)):
        p.set(10, y, z, stairs("sandstone", "south"))
        p.fill(10, 1, z, 10, y - 1, z, "sandstone")
    p.fill(10, 5, 3, 10, 5, 5, "mud_brick_wall")
    p.set(9, 5, 5, "air")
    p.set(10, 4, 5, stairs("sandstone", "south"))
    p.fill(9, 4, 3, 9, 4, 3, "packed_mud")
    # Ground floor workroom.
    p.set(8, 1, 4, "stonecutter[facing=west]")
    p.resident(7, 1, 4, "mason", "desert")
    p.chest(8, 1, 7, "west", HOUSE_LOOT)
    p.fill(6, 1, 6, 7, 1, 6, "smooth_sandstone_slab[type=bottom]")
    p.set(2, 1, 4, "sandstone_stairs[facing=east]")
    p.set(2, 1, 6, "decorated_pot")
    for x, z in ((3, 5), (7, 5)):
        p.set(x, 3, z, "lantern[hanging=true]")
    p.set(3, 4, 7, "air")
    p.fill(3, 1, 7, 3, 4, 7, "ladder[facing=north]")
    # Cabin.
    p.bed(2, 5, 3, "south", "red")
    p.set(4, 5, 4, "blue_carpet")
    p.set(4, 5, 6, "decorated_pot")
    p.set(3, 7, 5, "lantern[hanging=true]")
    p.door(5, 5, 5, "west", "jungle")
    # Terrace: reed awning on posts, jars and a rug.
    for x, z in ((6, 3), (9, 3), (6, 7), (9, 7)):
        p.fill(x, 5, z, x, 7, z, "acacia_fence")
    p.fill(6, 8, 3, 9, 8, 7, "bamboo_mosaic_slab[type=bottom]")
    p.set(7, 7, 5, "lantern[hanging=true]")
    p.set(7, 5, 5, "blue_carpet")
    p.set(8, 5, 5, "light_blue_carpet")
    p.set(6, 5, 7, "decorated_pot")
    p.set(8, 5, 7, "melon")
    return p


def disc(radius):
    reach = int(radius) + 1
    return {(dx, dz) for dx in range(-reach, reach + 1) for dz in range(-reach, reach + 1) if dx * dx + dz * dz <= radius * radius}


def dome(p, cx, cz, drum, radii, block, kind, band="sandstone"):
    """A beehive: a round drum, then courses closing in under stair rings. Floor included. Returns the course count."""
    courses = [radii[0]] * drum + list(radii)
    for i, radius in enumerate(courses):
        y = i + 1
        shape, inner = disc(radius), disc(radius - 1)
        above = disc(courses[i + 1]) if i + 1 < len(courses) else set()
        for dx, dz in shape:
            x, z = cx + dx, cz + dz
            if i == 0:
                p.set(x, 0, z, FLOOR)
                p.fill(x, -3, z, x, -1, z, "sandstone")
            if (dx, dz) in inner and i + 2 < len(courses):
                p.set(x, y, z, "air")
            elif i < drum or (dx, dz) in above or (dx, dz) in inner:
                p.set(x, y, z, band if i == drum - 1 else block)
            else:
                side = ("west" if dx > 0 else "east") if abs(dx) >= abs(dz) else ("north" if dz > 0 else "south")
                p.set(x, y, z, stairs(kind, side))
    p.set(cx, len(courses) - 1, cz, "lantern[hanging=true]")
    return len(courses)


def granary():
    """Three beehive stores of different sizes: grain and a chest, a keeper's room with a bed, jars."""
    p = Piece(15, 13)
    p.entrance(4, PATH)
    for x in range(4, 9):
        p.set(x, 0, 1, PATH)
    for z in range(2, 9):
        p.set(8, 0, z, PATH)
    for z in (2, 3, 8, 9):
        p.set(4 if z < 4 else 7, 0, z, PATH)
    p.set(4, 0, 2, PATH)
    dome(p, 4, 6, 3, [3.4, 3.3, 2.9, 2.3, 1.6], "mud_bricks", "mud_brick")
    dome(p, 11, 3, 2, [2.2, 2.0, 1.5], "smooth_sandstone", "smooth_sandstone", "sandstone")
    dome(p, 11, 9, 2, [3.0, 2.8, 2.3, 1.6], "mud_bricks", "mud_brick")
    # Granary: grain, jars and the chest.
    p.door(4, 1, 3, "south", "acacia")
    for pos in ((6, 1, 6), (6, 2, 6), (6, 1, 7), (3, 1, 8)):
        p.set(*pos, "hay_block")
    for x, z in ((2, 6), (2, 7), (5, 8)):
        p.set(x, 1, z, "decorated_pot")
    p.chest(4, 1, 8, "north", HOUSE_LOOT)
    # Store.
    p.door(9, 1, 3, "east", "acacia")
    for pos in ((11, 1, 2), (11, 1, 4), (12, 1, 3), (12, 2, 3)):
        p.set(*pos, "hay_block")
    # Keeper's room.
    p.door(8, 1, 9, "east", "acacia")
    p.bed(12, 1, 9, "east", "yellow")
    p.set(11, 1, 11, "composter")
    p.resident(10, 1, 10, "farmer", "desert")
    p.set(11, 1, 7, "decorated_pot")
    return p


def library():
    """A scribe's library: a colonnade porch, a hall with shelves and a clerestory, a lectern and a bed."""
    p = Piece(13, 11)
    p.entrance(6, PATH)
    p.base(1, 1, 11, 2, FLOOR, "sandstone")
    p.fill(5, 0, 0, 7, 0, 2, PATH)
    mud_room(p, 1, 3, 11, 9, 3, wall=WALL)
    # Raised clerestory over the middle of the hall.
    p.clear(4, 4, 5, 8, 4, 7)
    p.ring(3, 4, 9, 8, 5, 6, WALL)
    p.corners(3, 4, 9, 8, 5, 6, "smooth_sandstone")
    for x in (4, 5, 7, 8):
        p.set(x, 6, 4, "glass_pane")
        p.set(x, 6, 8, "glass_pane")
    for z in (5, 7):
        p.set(3, 6, z, "glass_pane")
        p.set(9, 6, z, "glass_pane")
    deck(p, 3, 4, 9, 8, 7)
    # Porch: columns, a blue frieze and a slab roof.
    for x in (2, 4, 8, 10):
        column(p, x, 1, 1, 4, "palm" if x in (4, 8) else "lotus")
    p.fill(1, 5, 1, 11, 5, 1, "chiseled_sandstone")
    p.fill(1, 5, 2, 11, 5, 2, "cut_sandstone")
    for x in range(1, 12, 2):
        p.set(x, 5, 1, "blue_terracotta")
    p.fill(1, 6, 1, 11, 6, 2, "sandstone_slab[type=bottom]")
    for x in (3, 6, 9):
        p.set(x, 4, 1, "lantern[hanging=true]")
    p.door(6, 1, 3, "south", "jungle")
    for x in (3, 9):
        window(p, x, 2, 3, "north")
    window(p, 1, 2, 6, "west")
    window(p, 11, 2, 6, "east")
    # Shelves along the back, the chest, a lectern and a bed.
    p.fill(2, 1, 8, 10, 2, 8, "bookshelf")
    p.chest(2, 1, 4, "east", HOUSE_LOOT)
    p.set(6, 1, 7, "lectern[facing=south]")
    p.resident(7, 1, 6, "librarian", "desert")
    p.bed(9, 1, 5, "east", "blue")
    p.set(2, 1, 6, "bookshelf")
    p.set(3, 3, 6, "lantern[hanging=true]")
    p.set(9, 3, 7, "lantern[hanging=true]")
    p.set(6, 6, 6, "lantern[hanging=true]")
    return p


def tomb():
    """A small stepped pyramid with a forecourt and a low passage to a burial chapel."""
    p = Piece(11, 13)
    p.entrance(5, PATH)
    p.fill(5, 0, 0, 5, 0, 3, PATH)
    foundation(p, 1, 4, 9, 12)
    p.fill(1, 0, 4, 9, 0, 12, FLOOR)
    battered(p, 1, 4, 9, 12, 1, 8, 2, WALL)
    p.set(5, 9, 8, "gold_block")
    p.set(5, 8, 8, "chiseled_sandstone")
    p.clear(3, 1, 6, 7, 2, 10)
    p.clear(5, 1, 4, 5, 2, 5)
    p.fill(4, 3, 4, 6, 3, 4, "chiseled_sandstone")
    # Forecourt: lamp posts and low walls.
    for x in (3, 7):
        p.set(x, 0, 2, "sandstone")
        lamp_post(p, x, 1, 2)
    for x in (3, 7):
        p.set(x, 3, 4, "blue_terracotta")
    # Chapel: altar, bed, brazier light and a chest.
    p.set(5, 1, 10, "chiseled_sandstone")
    p.set(5, 2, 10, "gold_block")
    p.set(4, 1, 9, "brewing_stand")
    p.resident(5, 1, 8, "cleric", "desert")
    p.bed(7, 1, 9, "north", "black")
    p.chest(3, 1, 7, "east", HOUSE_LOOT)
    for x, z in ((3, 6), (7, 6), (3, 10), (7, 10)):
        p.set(x, 2, z, "lantern[hanging=true]")
    return p


def dyer_yard():
    """A dyer's yard: three vats of coloured dye, a drying rack, a hut with a loom and a bed."""
    p = Piece(13, 12)
    p.entrance(4, PATH)
    p.fill(4, 0, 0, 4, 0, 5, PATH)
    mud_room(p, 1, 6, 6, 10, 3, wall=MUDW)
    p.door(4, 1, 6, "south", "jungle")
    window(p, 2, 2, 6, "north")
    window(p, 3, 2, 10, "south")
    p.set(5, 1, 7, "loom[facing=south]")
    p.resident(4, 1, 8, "shepherd", "desert")
    p.bed(2, 1, 9, "east", "red")
    p.chest(5, 1, 9, "west", HOUSE_LOOT)
    p.set(3, 3, 8, "lantern[hanging=true]")
    for z, colour in ((1, "blue"), (5, "red"), (9, "yellow")):
        p.ring(8, z, 10, z + 2, 1, 1, "mud_bricks")
        p.set(9, 0, z + 1, f"{colour}_concrete")
        p.set(9, 1, z + 1, "air")
    # Drying rack: cloth hung from a fence beam.
    for x in (1, 3):
        p.fill(x, 1, 3, x, 3, 3, "acacia_fence")
    p.fill(1, 3, 3, 3, 3, 3, "acacia_fence")
    p.fill(2, 1, 3, 2, 2, 3, "red_wool")
    for z in (4, 8):
        p.set(7, 0, z, "sandstone")
        lamp_post(p, 7, 1, z)
    return p


def farm_plot():
    """An irrigated plot: crop rows either side of a water channel fed by a pond with a shaduf."""
    p = Piece(13, 11)
    p.entrance(6, PATH)
    p.fill(0, 0, 1, 12, 0, 1, PATH)
    p.fill(6, 0, 0, 6, 0, 0, PATH)
    for x in (0, 12):
        p.fill(x, 0, 2, x, 0, 10, PATH)
    crops = {2: "wheat[age=7]", 3: "carrots[age=7]", 4: "wheat[age=7]", 5: "potatoes[age=7]", 7: "wheat[age=7]", 8: "beetroots[age=3]", 9: "carrots[age=7]"}
    for z, crop in crops.items():
        p.fill(1, 0, z, 8, 0, z, "farmland[moisture=7]")
        p.fill(1, 1, z, 8, 1, z, crop)
    p.fill(1, 0, 6, 11, 0, 6, "water")
    p.fill(9, 0, 4, 11, 0, 8, "water")
    # Pond rim and the shaduf: a pole, a beam, a counterweight and a bucket on a chain.
    p.fill(9, 0, 3, 11, 0, 3, "sandstone")
    p.fill(9, 0, 9, 11, 0, 9, "sandstone")
    p.fill(10, 1, 3, 10, 3, 3, "acacia_log")
    p.fill(10, 4, 2, 10, 4, 6, "acacia_log[axis=z]")
    p.fill(10, 2, 2, 10, 3, 2, "mud_bricks")
    p.fill(10, 2, 6, 10, 3, 6, "iron_chain")
    p.set(10, 1, 6, "jungle_trapdoor[half=top]")
    for x, z in ((0, 1), (12, 1), (0, 10), (12, 10)):
        lamp_post(p, x, 1, z)
    p.fill(5, 1, 6, 5, 1, 6, "air")
    return p


def obelisk_garden():
    p = Piece(7, 7)
    p.entrance(3, PATH)
    p.fill(3, 0, 0, 3, 0, 1, PATH)
    foundation(p, 1, 2, 5, 6)
    obelisk(p, 3, 4, 0, 9)
    for x in (0, 6):
        p.set(x, 0, 2, "sandstone")
        lamp_post(p, x, 1, 2)
    return p


def date_palms():
    p = Piece(7, 7)
    p.entrance(3, PATH)
    p.fill(3, 0, 0, 3, 0, 1, PATH)
    for x, z, h in ((2, 4, 5), (4, 3, 6)):
        p.set(x, 0, z, "sandstone")
        palm(p, x, z, 1, h)
    p.set(0, 0, 5, "sandstone")
    lamp_post(p, 0, 1, 5)
    p.set(6, 0, 5, "sandstone")
    lamp_post(p, 6, 1, 5)
    return p


def potters_shelf():
    """A potter's bench of jars and flower pots under a reed awning."""
    p = Piece(7, 5)
    p.entrance(3, PATH)
    p.fill(3, 0, 0, 3, 0, 1, PATH)
    p.fill(0, 0, 2, 6, 0, 4, FLOOR)
    p.fill(1, 1, 3, 5, 1, 3, "mud_bricks")
    for x in (1, 3, 5):
        p.set(x, 2, 3, "decorated_pot")
    for x in (2, 4):
        p.set(x, 2, 3, "potted_cactus")
    for x in (2, 4):
        p.fill(x, 1, 4, x, 2, 4, "orange_terracotta")
        p.set(x, 3, 4, "mud_brick_slab[type=bottom]")
    for x in (1, 5):
        for z in (2, 4):
            p.fill(x, 1, z, x, 3, z, "acacia_fence")
    p.fill(0, 4, 2, 6, 4, 4, "bamboo_mosaic_slab[type=bottom]")
    p.set(3, 3, 2, "lantern[hanging=true]")
    return p


def well():
    p = Piece(5, 6)
    p.entrance(2, PATH)
    p.fill(2, 0, 0, 2, 0, 2, PATH)
    foundation(p, 1, 2, 3, 4)
    p.fill(1, 0, 2, 3, 0, 4, FLOOR)
    p.ring(1, 2, 3, 4, 1, 1, "mud_bricks")
    p.set(2, 0, 3, "water")
    for x, z in ((1, 2), (3, 2), (1, 4), (3, 4)):
        p.fill(x, 2, z, x, 3, z, "acacia_fence")
    p.fill(1, 4, 2, 3, 4, 4, "sandstone_slab[type=bottom]")
    p.set(2, 3, 3, "lantern[hanging=true]")
    return p


HOUSES = {
    "courtyard_house": (courtyard_house(), 3),
    "terrace_house": (terrace_house(), 3),
    "granary": (granary(), 2),
    "dyer_yard": (dyer_yard(), 2),
    "farm_plot": (farm_plot(), 2),
    "scribes_library": (library(), 1),
    "stepped_tomb": (tomb(), 1),
}
DECOR = {
    "obelisk_garden": (obelisk_garden(), 2),
    "date_palms": (date_palms(), 3),
    "potters_shelf": (potters_shelf(), 3),
    "well": (well(), 2),
}
VILLAGE = Village(
    "egyptian",
    Street(PATH, ["sandstone_wall", "acacia_fence", "lantern"], "acacia_planks"),
    centre(),
    market(),
    HOUSES,
    DECOR,
)
