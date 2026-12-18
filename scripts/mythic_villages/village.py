"""Puts a culture's pieces together: the street pieces every culture shares the shape of, and the pools.

The village grows from a short path. South of it stands the centre with the guardian's shrine, north of
it a street leads to the market with the three merchants, far enough away that the guardian leaves
their customers alone. Streets follow the ground; buildings stand level at the height of the street
where they join it.
"""

from piece import NAMESPACE, Piece, parse, scatter

LONG = 22
SHORT = 13


def pool_id(culture, pool):
    return f"{NAMESPACE}:mythic_villages/{culture}_village/{pool}"


def merchant(piece, x, y, z, culture, biome):
    """A culture's merchant, who keeps the stall block beside them."""
    piece.resident(x, y, z, f"{NAMESPACE}:{culture}", biome, f"entity.minecraft.villager.{NAMESPACE}.{culture}")


def guardian(piece, x, y, z, creature):
    """The culture's guardian, whose home is the spot it starts on."""
    piece.entity(
        x,
        y,
        z,
        f"{NAMESPACE}:{creature}",
        {
            "PersistenceRequired": ("byte", 1),
            "CustomName": ("string", '{"translate":"entity.%s.%s"}' % (NAMESPACE, creature)),
        },
    )


class Street:
    """A culture's street: what the path is made of and the column of blocks of one lamp post."""

    def __init__(self, path, lamp, bridge):
        self.path, self.lamp, self.bridge = path, lamp, bridge


class Village:
    """One culture's village. Houses and decor map a piece name to (Piece, weight)."""

    def __init__(self, culture, street, centre, market, houses, decor):
        self.culture, self.street = culture, street
        self.centre, self.market, self.houses, self.decor = centre, market, houses, decor
        self.roads = {
            "street_long": (self._straight(LONG, (5, 16), (6, 17)), 4),
            "street_short": (self._straight(SHORT, (6,), (7,)), 2),
            "street_corner": (self._corner(), 2),
            "street_crossing": (self._crossing(), 1),
        }

    def pieces(self):
        """Every template by name."""
        found = {
            "start": self._start(),
            "centre": self.centre,
            "approach": self._straight(SHORT, (6,), (7,), far_end="market"),
            "market": self.market,
            "street_end": self._end(),
        }
        for group in (self.roads, self.houses, self.decor):
            found.update({name: piece for name, (piece, _) in group.items()})
        for name in (*self.houses, *self.decor, "centre", "market"):
            if not found[name].has_entrance():
                raise ValueError(f"{self.culture} {name} has no entrance, so no street can reach it")
        return found

    def pools(self):
        """Every template pool by name, as the JSON the game reads."""
        streets = {name: weight for name, (_, weight) in self.roads.items()}
        houses = {name: weight for name, (_, weight) in self.houses.items()}
        decor = {name: weight for name, (_, weight) in self.decor.items()}
        # About one plot in four holds decoration instead of a house.
        plots = {name: weight * 2 for name, weight in houses.items()} | decor
        return {
            "start": self._pool("start", {"start": 1}),
            "centre": self._pool("centre", {"centre": 1}),
            "approach": self._pool("approach", {"approach": 1}, follows_ground=True),
            "market": self._pool("market", {"market": 1}),
            "streets": self._pool("streets", streets, follows_ground=True, fallback="street_ends"),
            "street_ends": self._pool("street_ends", {"street_end": 1}, follows_ground=True),
            "houses": self._pool("houses", plots, fallback="decor"),
            "decor": self._pool("decor", decor),
        }

    def processors(self):
        """Turns street blocks that land on water into a bridge."""
        paths = sorted({parse(state)[0] for state in self.street.path})
        return {
            "processors": [
                {
                    "processor_type": "minecraft:rule",
                    "rules": [
                        {
                            "input_predicate": {"predicate_type": "minecraft:block_match", "block": path},
                            "location_predicate": {"predicate_type": "minecraft:block_match", "block": "minecraft:water"},
                            "output_state": {"Name": parse(self.street.bridge)[0]},
                        }
                        for path in paths
                    ],
                }
            ]
        }

    def _pool(self, name, weights, follows_ground=False, fallback=None):
        return {
            "name": pool_id(self.culture, name),
            "fallback": pool_id(self.culture, fallback) if fallback else "minecraft:empty",
            "elements": [
                {
                    "weight": weight,
                    "element": {
                        "element_type": "minecraft:single_pool_element",
                        "location": pool_id(self.culture, piece),
                        "processors": f"{NAMESPACE}:mythic_villages/{self.culture}_streets"
                        if follows_ground
                        else "minecraft:empty",
                        "projection": "terrain_matching" if follows_ground else "rigid",
                    },
                }
                for piece, weight in weights.items()
            ],
        }

    # Street pieces. They have no foundation: every column sits on the ground it lands on. Paths are
    # three wide in a five wide piece, with lamp posts and the ways to the houses at the edges.

    def _start(self):
        piece = Piece(5, 2, foundation=0)
        piece.fill(1, 0, 0, 3, 0, 1, self.street.path)
        piece.jigsaw(2, 1, 1, "south", "none", "entrance", pool_id(self.culture, "centre"), selection=2)
        piece.jigsaw(2, 1, 0, "north", "none", "street", pool_id(self.culture, "approach"), selection=1)
        return piece

    def _path(self, piece, x0, z0, x1, z1, rough=None):
        """A stretch of path. rough is the axis it runs along, for a few gaps at its worn edges."""
        for x in range(x0, x1 + 1):
            for z in range(z0, z1 + 1):
                edge = (rough == "z" and x in (x0, x1)) or (rough == "x" and z in (z0, z1))
                if not (edge and scatter(x, 0, z) % 6 == 0):
                    piece.set(x, 0, z, self.street.path)

    def _lamp(self, piece, x, z):
        for y, state in enumerate(self.street.lamp, 1):
            piece.set(x, y, z, state)

    def _joint(self, piece, x, z, side):
        """A street end that more street can grow from."""
        piece.jigsaw(x, 1, z, side, "street", "street", pool_id(self.culture, "streets"))

    def _plot(self, piece, x, z, side):
        """A way to a building beside the street."""
        piece.set(x, 0, z, self.street.path)
        piece.jigsaw(x, 1, z, side, "none", "entrance", pool_id(self.culture, "houses"))

    def _straight(self, length, west, east, far_end=None):
        piece = Piece(5, length, foundation=0)
        self._path(piece, 1, 0, 3, length - 1, rough="z")
        self._joint(piece, 2, 0, "north")
        if far_end:
            piece.jigsaw(
                2, 1, length - 1, "south", "none", "entrance", pool_id(self.culture, far_end), selection=1, placement=1
            )
        else:
            self._joint(piece, 2, length - 1, "south")
        for z in west:
            self._plot(piece, 0, z, "west")
        for z in east:
            self._plot(piece, 4, z, "east")
        self._lamp(piece, 4, 2)
        self._lamp(piece, 0, length - 3)
        return piece

    def _corner(self):
        piece = Piece(10, 10, foundation=0)
        self._path(piece, 1, 0, 3, 6, rough="z")
        self._path(piece, 1, 6, 9, 8, rough="x")
        self._joint(piece, 2, 0, "north")
        self._joint(piece, 9, 7, "east")
        self._plot(piece, 0, 5, "west")
        self._plot(piece, 6, 9, "south")
        self._lamp(piece, 4, 5)
        return piece

    def _crossing(self):
        piece = Piece(11, 11, foundation=0)
        self._path(piece, 4, 0, 6, 10, rough="z")
        self._path(piece, 0, 4, 10, 6, rough="x")
        for x, z, side in ((5, 0, "north"), (5, 10, "south"), (0, 5, "west"), (10, 5, "east")):
            self._joint(piece, x, z, side)
        for x, z in ((3, 3), (7, 7)):
            self._lamp(piece, x, z)
        return piece

    def _end(self):
        """Where a street stops: a few last stones and a lamp."""
        piece = Piece(5, 3, foundation=0)
        self._path(piece, 1, 0, 3, 0)
        piece.set(2, 0, 1, self.street.path)
        piece.jigsaw(2, 1, 0, "north", "street", "none", "minecraft:empty")
        self._lamp(piece, 2, 2)
        return piece
