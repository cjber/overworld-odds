"""Building kit for village pieces.

A piece is drawn block by block in its own coordinates: x east, y up, z south. y 0 is the block layer
level with the ground outside and y 1 is the first block above it, so a floor flush with the ground
sits at y 0. The front faces north (z 0), where the street arrives.

Blocks are written as in commands: "oak_stairs[facing=north,half=top]", with "minecraft:" implied and
defaults left out. A list of states gives a fixed mix of them. Cells that are never set stay whatever
the world has there, so only clear what a building needs. Fence, pane and wall connections and stair
corners are worked out from the neighbours when the piece is finished.
"""

import re

FOUNDATION = 3
STEP = {"north": (0, -1), "south": (0, 1), "west": (-1, 0), "east": (1, 0)}
OPPOSITE = {"north": "south", "south": "north", "west": "east", "east": "west"}
LEFT_OF = {"north": "west", "west": "south", "south": "east", "east": "north"}
NAMESPACE = "overworldodds"

NOT_FULL = re.compile(
    r"air|jigsaw|water|lava|.*_(stairs|slab|fence|fence_gate|wall|pane|door|trapdoor|button|pressure_plate|carpet|torch"
    r"|lantern|banner|bed|sign|sapling|chain|rail|candle|leaves|tulip|fungus|mushroom|head|skull|roots|coral|fan"
    r"|cauldron|campfire|anvil|egg|petals|rod)"
    r"|iron_bars|lantern|chain|torch|ladder|vine|chest|bell|campfire|cauldron|composter|lectern|stonecutter"
    r"|grindstone|brewing_stand|enchanting_table|hopper|scaffolding|bamboo|cactus|sugar_cane|snow|farmland|dirt_path"
    r"|potted_.*|flower_pot|decorated_pot|.*grass|.*fern|dandelion|poppy|allium|azure_bluet|cornflower|rose_bush"
    r"|lily_.*|peony|lilac|sunflower|wheat|carrots|potatoes|beetroots|azalea|flowering_azalea|dead_bush|pointed_.*"
    r"|big_dripleaf.*|small_dripleaf|end_rod|lightning_rod|cobweb|candle|moss_carpet|pink_petals|conduit|.*_stall"
)
PASSABLE = re.compile(
    r"air|jigsaw|.*_(carpet|torch|button|pressure_plate|banner|door|sign|fence_gate)|torch|.*tulip|short_grass|fern|poppy"
    r"|dandelion|pink_petals|.*wall_torch"
)
WOODEN_FENCE = re.compile(r".*(?<!brick)_fence$")


def parse(state):
    """("minecraft:oak_log", {"axis": "y"}) for "oak_log[axis=y]"."""
    match = re.fullmatch(r"([a-z0-9_:/]+)(?:\[(.*)\])?", state)
    if not match:
        raise ValueError(f"bad block state {state!r}")
    name = match[1] if ":" in match[1] else f"minecraft:{match[1]}"
    return name, dict(pair.split("=") for pair in match[2].split(",")) if match[2] else {}


def short(name):
    return name.split(":")[1]


def is_full(name):
    """Whether the block fills its cell, so fences join it and things stand on it."""
    return not NOT_FULL.fullmatch(short(name))


def scatter(x, y, z):
    """A number that looks random but is the same for a cell on every run."""
    value = (x * 374761393 + y * 3266489917 + z * 668265263) & 0xFFFFFFFF
    value = ((value ^ (value >> 13)) * 1274126177) & 0xFFFFFFFF
    return value ^ (value >> 16)


class Roof:
    """Roof materials: stairs, slabs and the matching full block."""

    def __init__(self, stairs, slab, block):
        self.stairs, self.slab, self.block = stairs, slab, block


class Piece:
    """A building plot of a fixed width and depth, as tall as what is drawn in it."""

    def __init__(self, width, depth, foundation=FOUNDATION):
        self.width, self.depth, self.foundation = width, depth, foundation
        self.blocks = {}
        self.entities = []

    # Blocks

    def set(self, x, y, z, state, nbt=None):
        if isinstance(state, (list, tuple)):
            state = state[scatter(x, y, z) % len(state)]
        if not (0 <= x < self.width and -self.foundation <= y and 0 <= z < self.depth):
            raise ValueError(f"{state} at {x},{y},{z} is outside the piece")
        name, properties = parse(state)
        if name.endswith("_leaves"):
            properties.setdefault("persistent", "true")
        self.blocks[(x, y, z)] = (name, properties, nbt)

    def name(self, x, y, z):
        """The short block name at a cell, or None when the piece leaves it to the world."""
        block = self.blocks.get((x, y, z))
        return short(block[0]) if block else None

    def unset(self, x, y, z):
        """Leaves a cell to the world again."""
        self.blocks.pop((x, y, z), None)

    def fill(self, x0, y0, z0, x1, y1, z1, state):
        for y in range(y0, y1 + 1):
            for z in range(z0, z1 + 1):
                for x in range(x0, x1 + 1):
                    self.set(x, y, z, state)

    def clear(self, x0, y0, z0, x1, y1, z1):
        """Air, which also digs the building out of a slope. Draw into it afterwards."""
        self.fill(x0, y0, z0, x1, y1, z1, "air")

    def ring(self, x0, z0, x1, z1, y0, y1, state):
        """The four walls of a box, without floor or ceiling."""
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                for z in range(z0, z1 + 1):
                    if x in (x0, x1) or z in (z0, z1):
                        self.set(x, y, z, state)

    def corners(self, x0, z0, x1, z1, y0, y1, state):
        for x in (x0, x1):
            for z in (z0, z1):
                self.fill(x, y0, z, x, y1, z, state)

    def base(self, x0, z0, x1, z1, floor, below):
        """A floor at y 0 on a foundation that reaches down to meet lower ground."""
        self.fill(x0, 0, z0, x1, 0, z1, floor)
        self.fill(x0, -self.foundation, z0, x1, -1, z1, below)

    def door(self, x, y, z, facing, wood, hinge="left"):
        """A door facing inwards: one in the north wall faces south."""
        for half, dy in (("lower", 0), ("upper", 1)):
            self.set(x, y + dy, z, f"{wood}_door[facing={facing},half={half},hinge={hinge}]")

    def bed(self, x, y, z, facing, colour):
        """A bed with its foot at the given cell and its head one step towards facing."""
        dx, dz = STEP[facing]
        self.set(x, y, z, f"{colour}_bed[facing={facing},part=foot]")
        self.set(x + dx, y, z + dz, f"{colour}_bed[facing={facing},part=head]")

    def chest(self, x, y, z, facing, loot_table):
        self.set(x, y, z, f"chest[facing={facing}]", {"LootTable": ("string", loot_table)})

    # Roofs. A profile is one letter per course from the eave inwards, and its last letter repeats:
    #   b  bottom slab, no rise      t  top slab, then up one
    #   s  stair, then up one        S  full block with a stair on it, then up two

    @staticmethod
    def _courses(profile, count):
        y = 0
        for i in range(count):
            kind = profile[min(i, len(profile) - 1)]
            yield i, kind, y
            y += {"b": 0, "t": 1, "s": 1, "S": 2}[kind]
        yield count, None, y

    def _course(self, x, y, z, kind, facing, roof):
        if kind in "bt":
            self.set(x, y, z, f"{roof.slab}[type={'bottom' if kind == 'b' else 'top'}]")
        else:
            if kind == "S":
                self.set(x, y, z, roof.block)
                y += 1
            self.set(x, y, z, f"{roof.stairs}[facing={facing}]")

    def gable(self, x0, z0, x1, z1, y, ridge, profile, roof, wall=None, overhang=1):
        """A pitched roof over the box, its ridge along "x" or "z". Returns the ridge height.

        With wall set, the two triangles under the ends are filled with it, overhang cells in.
        """
        across = (z0, z1) if ridge == "x" else (x0, x1)
        along = (x0, x1) if ridge == "x" else (z0, z1)
        size = across[1] - across[0] + 1
        facings = ("south", "north") if ridge == "x" else ("east", "west")

        def cell(a, b):
            return (a, b) if ridge == "x" else (b, a)

        for i, kind, dy in self._courses(profile, size // 2):
            if kind is None:
                if size % 2 == 0:
                    return y + dy - 1
                rows = [(across[0] + i, None)]
            else:
                rows = [(across[0] + i, facings[0]), (across[1] - i, facings[1])]
            for b, facing in rows:
                for a in range(along[0], along[1] + 1):
                    x, z = cell(a, b)
                    if kind is None:
                        self.set(x, y + dy, z, f"{roof.slab}[type=bottom]")
                    else:
                        self._course(x, y + dy, z, kind, facing, roof)
                if wall and i >= overhang:
                    for a in (along[0] + overhang, along[1] - overhang):
                        x, z = cell(a, b)
                        for wy in range(y, y + dy):
                            self.set(x, wy, z, wall)
        return y + dy

    def hip(self, x0, z0, x1, z1, y, profile, roof, courses=None, curl=False):
        """A roof sloping in from all four sides. Returns the box and height left on top.

        courses stops it early, for an upper storey or a gable above. curl lifts the eave corners.
        """
        box = (x0, z0, x1, z1)
        limit = (min(x1 - x0, z1 - z0) + 1) // 2
        count = limit if courses is None else min(courses, limit)
        for i, kind, dy in self._courses(profile, count):
            ax, az, bx, bz = box = (x0 + i, z0 + i, x1 - i, z1 - i)
            if kind is None:
                if courses is None and ax <= bx and az <= bz:
                    self.fill(ax, y + dy, az, bx, y + dy, bz, f"{roof.slab}[type=bottom]")
                return box, y + dy
            for z in range(az, bz + 1):
                self._course(ax, y + dy, z, kind, "east", roof)
                self._course(bx, y + dy, z, kind, "west", roof)
            for x in range(ax, bx + 1):
                self._course(x, y + dy, az, kind, "south", roof)
                self._course(x, y + dy, bz, kind, "north", roof)
            if curl and i == 0:
                for x in (ax, bx):
                    for z in (az, bz):
                        if kind == "b":
                            self.set(x, y, z, f"{roof.slab}[type=top]")
                        else:
                            self.set(x, y + 1, z, f"{roof.slab}[type=bottom]")

    # Jigsaws and people

    def jigsaw(self, x, y, z, side, name, target, pool, becomes="air", selection=0, placement=0):
        self.set(
            x,
            y,
            z,
            f"jigsaw[orientation={side}_up]",
            {
                "name": ("string", f"{NAMESPACE}:{name}"),
                "target": ("string", f"{NAMESPACE}:{target}"),
                "pool": ("string", pool),
                "final_state": ("string", parse(becomes)[0]),
                "joint": ("string", "aligned"),
                "selection_priority": ("int", selection),
                "placement_priority": ("int", placement),
            },
        )

    def entrance(self, x, path, becomes="air"):
        """Where the street meets the front: a path at (x, 0, 0) that the door should lead to."""
        self.set(x, 0, 0, path)
        self.jigsaw(x, 1, 0, "north", "entrance", "none", "minecraft:empty", becomes)

    def has_entrance(self):
        return any(nbt and nbt.get("name") == ("string", f"{NAMESPACE}:entrance") for _, _, nbt in self.blocks.values())

    def entity(self, x, y, z, entity_type, nbt=None):
        kind = entity_type if ":" in entity_type else f"minecraft:{entity_type}"
        self.entities.append(((x + 0.5, y, z + 0.5), {"id": ("string", kind), **(nbt or {})}))

    def resident(self, x, y, z, profession, biome="plains", name=None):
        """A level 1 villager who already has a trade, so the work block in the same house is theirs.

        Never a higher level: those trades can search the world for a map target, which deadlocks
        world generation.
        """
        nbt = {
            "VillagerData": (
                "compound",
                {
                    "type": ("string", f"minecraft:{biome}"),
                    "profession": ("string", profession if ":" in profession else f"minecraft:{profession}"),
                    "level": ("int", 1),
                },
            ),
            "Xp": ("int", 1),
            "PersistenceRequired": ("byte", 1),
        }
        if name:
            nbt["CustomName"] = ("string", '{"translate":"%s"}' % name)
        self.entity(x, y, z, "villager", nbt)

    # Finishing

    def finished(self):
        """The blocks in template coordinates, with chains, connections and stair corners filled in."""
        self._hang_lanterns()
        self._check()
        result = {}
        for (x, y, z), (name, properties, nbt) in self.blocks.items():
            properties = dict(properties)
            kind = short(name)
            if kind.endswith("_stairs"):
                properties["shape"] = self._stair_shape(x, y, z, properties)
            elif kind.endswith(("_fence", "_pane")) or kind == "iron_bars":
                for side in STEP:
                    if self._joins(x, y, z, side):
                        properties[side] = "true"
            elif kind.endswith("_wall"):
                properties.update(self._wall_sides(x, y, z))
            result[(x, y + self.foundation, z)] = (name, properties, nbt)
        return result

    def size(self):
        return self.width, max(y for _, y, _ in self.blocks) + 1 + self.foundation, self.depth

    def placed_entities(self):
        return [((x, y + self.foundation, z), nbt) for (x, y, z), nbt in self.entities]

    def _beside(self, x, y, z, side):
        dx, dz = STEP[side]
        return self.blocks.get((x + dx, y, z + dz))

    def _stairs_beside(self, x, y, z, side, half):
        block = self._beside(x, y, z, side)
        if block and block[0].endswith("_stairs") and block[1].get("half", "bottom") == half:
            return block[1].get("facing", "north")
        return None

    def _stair_shape(self, x, y, z, properties):
        facing, half = properties.get("facing", "north"), properties.get("half", "bottom")
        for side, corner in ((facing, "outer"), (OPPOSITE[facing], "inner")):
            other = self._stairs_beside(x, y, z, side, half)
            if other is None or other in (facing, OPPOSITE[facing]):
                continue
            blocker = OPPOSITE[other] if corner == "outer" else other
            if self._stairs_beside(x, y, z, blocker, half) != facing:
                return f"{corner}_{'left' if other == LEFT_OF[facing] else 'right'}"
        return "straight"

    def _joins(self, x, y, z, side):
        kind = self.name(x, y, z)
        block = self._beside(x, y, z, side)
        if not block:
            return False
        other, properties = short(block[0]), block[1]
        if is_full(block[0]) and other not in ("pumpkin", "carved_pumpkin", "jack_o_lantern", "melon"):
            return True
        if other.endswith("_stairs"):
            return properties.get("facing", "north") == OPPOSITE[side]
        if other.endswith("_slab"):
            return properties.get("type") == "double"
        if kind.endswith("_fence"):
            if other.endswith("_fence_gate"):
                return properties.get("facing", "north") not in (side, OPPOSITE[side])
            return other == kind or bool(WOODEN_FENCE.fullmatch(other) and WOODEN_FENCE.fullmatch(kind))
        if other.endswith("_fence_gate"):
            return kind.endswith("_wall") and properties.get("facing", "north") not in (side, OPPOSITE[side])
        return other.endswith(("_pane", "_wall")) or other == "iron_bars"

    def _wall_sides(self, x, y, z):
        above = self.blocks.get((x, y + 1, z))
        covered = bool(above) and is_full(above[0])
        wall_above = bool(above) and above[0].endswith("_wall")
        sides = {}
        for side in STEP:
            if self._joins(x, y, z, side):
                tall = covered or (wall_above and self._joins(x, y + 1, z, side))
                sides[side] = "tall" if tall else "low"
            else:
                sides[side] = "none"
        north, south, east, west = (sides[s] for s in ("north", "south", "east", "west"))
        straight = (north == south != "none" and east == west == "none") or (
            east == west != "none" and north == south == "none"
        )
        post = not straight or (bool(above) and not covered and above[0] != "minecraft:air")
        sides["up"] = "true" if post else "false"
        return sides

    def _hang_lanterns(self):
        """Hangs every hanging lantern on a chain from the nearest block above it."""
        top = max(y for _, y, _ in self.blocks)
        for (x, y, z), (name, properties, _) in list(self.blocks.items()):
            if short(name).endswith("lantern") and properties.get("hanging") == "true":
                above = y + 1
                while above <= top and self.name(x, above, z) in (None, "air"):
                    above += 1
                if above > top:
                    raise ValueError(f"hanging lantern at {x},{y},{z} has nothing above it")
                for chain in range(y + 1, above):
                    self.set(x, chain, z, "iron_chain[axis=y]")

    def _check(self):
        """Fails on the mistakes that are easy to make and hard to see in a picture."""
        problems = []
        for (x, y, z), (name, properties, _) in self.blocks.items():
            kind = short(name)
            if kind.endswith("_door") and properties["half"] == "lower":
                for side in (properties["facing"], OPPOSITE[properties["facing"]]):
                    dx, dz = STEP[side]
                    for dy in (0, 1):
                        beside = self.name(x + dx, y + dy, z + dz)
                        if beside and not PASSABLE.fullmatch(beside):
                            problems.append(f"door at {x},{y},{z} is blocked on its {side} side by {beside}")
                    under = self.name(x + dx, y - 1, z + dz)
                    if under == "air" or (under is None and y > 1):
                        problems.append(f"door at {x},{y},{z} opens over a drop on its {side} side")
            under = self.name(x, y - 1, z)
            if kind.endswith(("_torch", "_carpet", "_door", "_pressure_plate")) or kind == "torch":
                if "wall_" not in kind and under in (None, "air") and not (under is None and y <= 1):
                    if not (kind.endswith("_door") and properties["half"] == "upper"):
                        problems.append(f"{kind} at {x},{y},{z} has nothing under it")
            if kind.endswith("lantern") and properties.get("hanging") != "true" and under in (None, "air") and y > 1:
                problems.append(f"{kind} at {x},{y},{z} has nothing under it")
            if "wall_" in kind and "facing" in properties:
                dx, dz = STEP[properties["facing"]]
                if self.name(x - dx, y, z - dz) in (None, "air"):
                    problems.append(f"{kind} at {x},{y},{z} has nothing behind it")
            if kind == "chest" and self.name(x, y + 1, z) and is_full(self.blocks[(x, y + 1, z)][0]):
                problems.append(f"chest at {x},{y},{z} is covered and cannot open")
            if kind == "dirt_path" and self.name(x, y + 1, z) and is_full(self.blocks[(x, y + 1, z)][0]):
                problems.append(f"dirt_path at {x},{y},{z} is covered and would turn to dirt")
        if problems:
            raise ValueError("\n".join(problems))
