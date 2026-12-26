#!/usr/bin/env python3
"""Generates the Mythic Villages pixel art, models and blockstates. Run from the repository root:
    python3 scripts/mythic_villages/generate_assets.py
"""

from __future__ import annotations

import json
import os
import random

from PIL import Image, ImageDraw

ASSETS = os.path.join("src", "main", "resources", "assets", "overworldodds")


def save(img: Image.Image, *parts: str) -> None:
    path = os.path.join(*parts)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)


def coin_texture(primary: tuple[int, int, int], mark: tuple[int, int, int]) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.ellipse((2, 2, 13, 13), fill=primary + (255,), outline=(60, 44, 20, 255), width=1)
    d.ellipse((4, 4, 11, 11), outline=mark + (255,))
    d.line((8, 5, 8, 10), fill=mark + (255,))
    d.point((8, 12), fill=mark + (255,))
    d.point((5, 5), fill=(255, 255, 255, 200))
    return img


def sword_texture(blade: tuple[int, int, int], accent: tuple[int, int, int], curved: bool = False) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    # Diagonal blade from bottom-left handle to top-right tip.
    for i in range(5):
        x = 6 + i
        y = 9 - i
        d.point((x, y), fill=blade + (255,))
        d.point((x, y - 1), fill=blade + (255,))
    if curved:
        d.point((12, 3), fill=blade + (255,))
        d.point((11, 2), fill=blade + (255,))
    d.point((13, 2), fill=outline_color(blade))
    # Guard and grip.
    d.line((4, 10, 6, 12), fill=accent + (255,))
    d.line((3, 12, 5, 14), fill=(90, 62, 34, 255))
    d.point((2, 13), fill=accent + (255,))
    return img


def outline_color(color: tuple[int, int, int]) -> tuple[int, int, int, int]:
    return (max(color[0] - 70, 0), max(color[1] - 70, 0), max(color[2] - 70, 0), 255)


def axe_texture(blade: tuple[int, int, int], accent: tuple[int, int, int]) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.line((4, 14, 10, 5), fill=(92, 62, 34, 255), width=1)
    d.polygon([(8, 6), (12, 2), (13, 6), (10, 8)], fill=blade + (255,), outline=outline_color(blade))
    d.line((7, 9, 10, 10), fill=accent + (255,))
    d.point((3, 13), fill=accent + (255,))
    return img


def horn_texture(primary: tuple[int, int, int], tip: tuple[int, int, int]) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    pts = [(3, 13), (5, 12), (7, 10), (8, 8), (8, 5), (9, 3), (11, 2), (12, 3), (10, 5), (10, 8), (9, 10), (7, 12), (5, 14)]
    d.polygon(pts, fill=primary + (255,), outline=outline_color(primary))
    d.point((11, 2), fill=tip + (255,))
    d.point((12, 3), fill=tip + (255,))
    for x, y in ((5, 12), (7, 10), (9, 7)):
        d.point((x, y), fill=outline_color(primary))
    return img


def fang_texture(primary: tuple[int, int, int]) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.polygon([(5, 2), (10, 2), (9, 8), (7, 14), (6, 8)], fill=primary + (255,), outline=outline_color(primary))
    d.line((7, 4, 7, 11), fill=(255, 255, 255, 170))
    d.point((8, 5), fill=outline_color(primary))
    return img


def talisman_texture(primary: tuple[int, int, int]) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.ellipse((4, 5, 11, 12), fill=primary + (255,), outline=outline_color(primary))
    d.ellipse((6, 7, 9, 10), fill=(40, 30, 70, 255))
    d.line((8, 2, 8, 5), fill=(220, 190, 90, 255))
    d.point((7, 3), fill=(255, 230, 140, 255))
    d.point((10, 4), fill=(220, 190, 90, 255))
    return img


def stone_texture(primary: tuple[int, int, int], mark: tuple[int, int, int]) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.polygon([(3, 5), (8, 2), (13, 5), (12, 12), (8, 14), (4, 12)], fill=primary + (255,), outline=outline_color(primary))
    d.line((6, 6, 10, 6), fill=mark + (255,))
    d.line((7, 9, 9, 9), fill=mark + (255,))
    d.point((6, 11), fill=mark + (255,))
    return img


def tail_texture(primary: tuple[int, int, int], tip: tuple[int, int, int]) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.line((4, 13, 6, 9, 8, 6, 10, 4, 12, 3), fill=primary + (255,), width=2)
    d.line((12, 3, 13, 2), fill=tip + (255,), width=2)
    d.point((5, 9), fill=outline_color(primary))
    d.point((9, 5), fill=outline_color(primary))
    return img


def spawn_egg_texture(base: tuple[int, int, int], spot: tuple[int, int, int]) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    d.ellipse((4, 2, 11, 14), fill=base + (255,), outline=outline_color(base))
    for x, y in ((6, 5), (9, 7), (6, 9), (8, 11), (10, 4)):
        d.point((x, y), fill=spot + (255,))
    d.point((6, 4), fill=(255, 255, 255, 200))
    return img


def stall_texture(primary: tuple[int, int, int], accent: tuple[int, int, int], stripe: bool) -> Image.Image:
    img = Image.new("RGBA", (16, 16), primary + (255,))
    d = ImageDraw.Draw(img)
    if stripe:
        for y in range(16):
            for x in range(16):
                if (x + y) % 4 < 2:
                    img.putpixel((x, y), accent + (255,))
    else:
        d.rectangle((1, 1, 14, 14), outline=accent + (255,))
        d.line((1, 6, 14, 6), fill=accent + (255,))
        d.line((6, 1, 6, 14), fill=accent + (255,))
        d.line((10, 1, 10, 14), fill=accent + (255,))
    # Dark wood base trim.
    d.rectangle((0, 12, 15, 15), fill=(96, 62, 34, 255))
    d.line((0, 12, 15, 12), fill=(63, 40, 22, 255))
    return img


Color = tuple[int, int, int]


def box_faces(u: int, v: int, w: int, h: int, d: int) -> dict[str, tuple[int, int, int, int]]:
    """Pixel rectangles (x, y, width, height) of a Minecraft box's six faces in a skin."""
    return {
        "top": (u + d, v, w, d),
        "bottom": (u + d + w, v, w, d),
        "left": (u, v + d, d, h),
        "front": (u + d, v + d, w, h),
        "right": (u + d + w, v + d, d, h),
        "back": (u + 2 * d + w, v + d, w, h),
    }


class Skin:
    """A 64x64 entity skin painted face by face, so every model box has its own pixels."""

    def __init__(self, seed: int) -> None:
        self.img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
        self.rng = random.Random(seed)

    def box(self, u: int, v: int, w: int, h: int, d: int, base: Color, dark: Color, light: Color) -> dict:
        """Fill a box with speckled fur: mostly base, some dark and light pixels, dark seams."""
        faces = box_faces(u, v, w, h, d)
        for name, (x, y, fw, fh) in faces.items():
            for py in range(fh):
                for px in range(fw):
                    roll = self.rng.random()
                    colour = dark if roll < 0.18 else light if roll > 0.9 else base
                    if name == "top" or (name == "front" and py == 0):
                        colour = light if roll > 0.5 else base
                    if name == "bottom" or py == fh - 1 and name in ("left", "front", "right", "back"):
                        colour = dark if roll < 0.7 else base
                    self.img.putpixel((x + px, y + py), colour + (255,))
        return faces

    def dot(self, face: tuple[int, int, int, int], px: int, py: int, colour: Color) -> None:
        x, y, fw, fh = face
        if 0 <= px < fw and 0 <= py < fh:
            self.img.putpixel((x + px, y + py), colour + (255,))

    def rect(self, face: tuple[int, int, int, int], x0: int, y0: int, x1: int, y1: int, colour: Color) -> None:
        for py in range(y0, y1 + 1):
            for px in range(x0, x1 + 1):
                self.dot(face, px, py, colour)


WHITE: Color = (244, 244, 240)
PUPIL: Color = (24, 20, 28)


def minotaur_texture() -> Image.Image:
    fur, dark, light = (118, 76, 56), (84, 52, 40), (146, 98, 72)
    skin = Skin(11)
    head = skin.box(0, 0, 10, 10, 10, fur, dark, light)
    front = head["front"]
    for ex in (2, 6):
        skin.rect(front, ex, 4, ex + 1, 4, WHITE)
        skin.dot(front, ex + 1, 4, (214, 56, 40))
        skin.rect(front, ex - 1, 3, ex + 2, 3, dark)
    skin.rect(front, 2, 6, 7, 9, (190, 142, 108))
    skin.rect(front, 3, 8, 3, 8, PUPIL)
    skin.rect(front, 6, 8, 6, 8, PUPIL)
    skin.rect(front, 4, 9, 5, 9, (150, 104, 80))
    skin.box(40, 0, 5, 2, 2, (236, 226, 196), (190, 170, 130), (250, 244, 224))
    body = skin.box(0, 20, 14, 14, 8, fur, dark, light)
    skin.rect(body["front"], 3, 0, 10, 5, (146, 98, 72))
    skin.rect(body["front"], 0, 11, 13, 13, (74, 52, 36))
    skin.rect(body["front"], 6, 11, 7, 13, (232, 196, 90))
    skin.box(0, 42, 5, 16, 5, fur, dark, light)
    skin.box(20, 42, 5, 14, 5, fur, dark, light)
    return skin.img


def quadruped_skin(
    seed: int,
    fur: Color,
    dark: Color,
    light: Color,
    eye: Color,
    nose: Color,
    body_size: tuple[int, int, int],
    tail_tip: Color,
    sphinx: bool = False,
) -> Image.Image:
    skin = Skin(seed)
    head = skin.box(0, 0, 8, 8, 8, fur, dark, light)
    front = head["front"]
    for ex in (1, 5):
        skin.rect(front, ex, 3, ex + 1, 3, WHITE)
        skin.dot(front, ex if ex == 1 else ex + 1, 3, eye)
        skin.dot(front, ex, 2, dark)
        skin.dot(front, ex + 1, 2, dark)
    skin.rect(front, 2, 5, 5, 7, light)
    skin.rect(front, 3, 5, 4, 5, nose)
    skin.dot(front, 2, 7, dark)
    skin.dot(front, 5, 7, dark)
    skin.box(32, 0, 2, 4, 2, fur, dark, light)
    cloth = skin.box(40, 0, 10, 10, 2, (230, 184, 70), (60, 120, 160), (250, 224, 130))
    for stripe in range(1, 10, 2):
        skin.rect(cloth["front"], 0, stripe, 9, stripe, (60, 120, 160))
        skin.rect(cloth["back"], 0, stripe, 9, stripe, (60, 120, 160))
    skin.box(0, 16, 4, 8, 4, fur, dark, light)
    tail = skin.box(16, 16, 3, 10, 3, fur, dark, light)
    for face in ("front", "back", "left", "right"):
        _, _, _, fh = tail[face]
        skin.rect(tail[face], 0, fh - 3, 2, fh - 1, tail_tip)
    wing = skin.box(36, 12, 2, 12, 12, (232, 214, 170), (150, 112, 60), (250, 240, 214))
    for feather in range(2, 12, 3):
        skin.rect(wing["left"], 0, feather, 11, feather, (150, 112, 60))
        skin.rect(wing["right"], 0, feather, 11, feather, (150, 112, 60))
    bw, bh, bl = body_size
    body = skin.box(0, 36, bw, bh, bl, fur, dark, light)
    skin.rect(body["bottom"], 0, 0, bw - 1, bl - 1, light)
    skin.rect(body["right"], 0, bh - 2, bl - 1, bh - 1, light)
    skin.rect(body["left"], 0, bh - 2, bl - 1, bh - 1, light)
    if sphinx:
        skin.rect(body["top"], 0, 0, bw - 1, 1, (60, 120, 160))
    return skin.img


def entity_textures() -> dict[str, Image.Image]:
    return {
        "minotaur": minotaur_texture(),
        "fenrir": quadruped_skin(
            21, (88, 96, 112), (60, 66, 80), (130, 140, 156), (150, 220, 255), PUPIL, (10, 8, 16), (226, 232, 240)
        ),
        "sphinx": quadruped_skin(
            31, (214, 180, 110), (176, 140, 80), (238, 214, 160), (255, 200, 60), (140, 96, 60), (12, 9, 18), (60, 140, 130), True
        ),
        "kitsune": quadruped_skin(
            41, (236, 142, 70), (196, 100, 50), (252, 200, 140), (86, 200, 160), PUPIL, (10, 8, 16), (250, 246, 240)
        ),
    }


class Overlay:
    """A 64x64 transparent villager overlay, painted face by face."""

    def __init__(self) -> None:
        self.img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))

    def px(self, x: int, y: int, colour: Color) -> None:
        self.img.putpixel((x, y), colour + (255,))

    def fill(self, rect: tuple[int, int, int, int], colour: Color) -> None:
        x, y, w, h = rect
        for py in range(y, y + h):
            for px in range(x, x + w):
                self.px(px, py, colour)

    def clear(self, rect: tuple[int, int, int, int]) -> None:
        x, y, w, h = rect
        for py in range(y, y + h):
            for px in range(x, x + w):
                self.img.putpixel((px, py), (0, 0, 0, 0))

    def face_rect(
        self,
        face: tuple[int, int, int, int],
        x: int,
        y: int,
        w: int,
        h: int,
        colour: Color,
    ) -> None:
        fx, fy, _, _ = face
        self.fill((fx + x, fy + y, w, h), colour)

    def face_px(self, face: tuple[int, int, int, int], x: int, y: int, colour: Color) -> None:
        fx, fy, _, _ = face
        self.px(fx + x, fy + y, colour)

    def art(
        self,
        face: tuple[int, int, int, int],
        rows: list[str],
        palette: dict[str, Color],
        dx: int = 0,
        dy: int = 0,
    ) -> None:
        x, y, w, _ = face
        for row_index, row in enumerate(rows):
            if len(row) != w:
                raise ValueError(f"art row {row!r} does not match face width {w}")
            for col_index, key in enumerate(row):
                if key == ".":
                    continue
                self.px(x + dx + col_index, y + dy + row_index, palette[key])


HEAD = box_faces(0, 0, 8, 10, 8)
NOSE = box_faces(24, 0, 2, 4, 2)
HAT = box_faces(32, 0, 8, 10, 8)
HAT_RIM = box_faces(30, 47, 16, 16, 1)
BODY = box_faces(16, 20, 8, 12, 6)
JACKET = box_faces(0, 38, 8, 20, 6)
ARMS = box_faces(44, 22, 4, 8, 4)
ZOMBIE_ARMS = box_faces(44, 22, 4, 12, 4)
FOREARMS = box_faces(40, 38, 8, 4, 4)
LEGS = box_faces(0, 22, 4, 12, 4)


def hellenic_overlay() -> Image.Image:
    blue_light = (130, 174, 238)
    blue = (86, 132, 210)
    blue_mid = (58, 98, 174)
    blue_dark = (38, 68, 132)
    blue_deep = (24, 44, 92)
    white_light = (248, 246, 236)
    white_dark = (184, 178, 158)
    gold_light = (252, 230, 146)
    gold = (232, 196, 90)
    gold_dark = (178, 134, 46)
    leather_light = (148, 108, 68)
    leather = (110, 76, 44)
    leather_dark = (72, 48, 28)
    sheet = Overlay()

    for name, face in JACKET.items():
        sheet.fill(face, blue_deep if name == "bottom" else blue)

    front = JACKET["front"]
    for row in range(5):
        cut = 3 + row
        sheet.clear((front[0] + cut, front[1] + row, 8 - cut, 1))
        sheet.face_px(front, cut - 1, row, gold)
        if cut - 2 >= 0:
            sheet.face_px(front, cut - 2, row, gold_light)

    right = JACKET["right"]
    sheet.clear((right[0], right[1], right[2], 3))
    sheet.face_rect(right, 0, 3, right[2], 1, gold)

    back = JACKET["back"]
    for row in range(5):
        width = 3 + row
        sheet.clear((back[0], back[1] + row, width, 1))
        if width < 8:
            sheet.face_px(back, width, row, gold)
            if width + 1 < 8:
                sheet.face_px(back, width + 1, row, gold_light)

    top = JACKET["top"]
    sheet.clear((top[0] + 5, top[1], 3, top[3]))

    sheet.face_rect(front, 1, 3, 1, 12, blue_mid)
    sheet.face_rect(front, 2, 5, 1, 8, blue_light)
    sheet.face_rect(front, 5, 6, 1, 9, blue_dark)
    sheet.face_rect(front, 6, 9, 1, 6, blue_mid)

    sheet.face_rect(back, 1, 5, 1, 11, blue_mid)
    sheet.face_rect(back, 3, 5, 1, 10, blue_light)
    sheet.face_rect(back, 5, 6, 1, 9, blue_dark)

    left = JACKET["left"]
    sheet.face_rect(left, 1, 2, 1, 13, blue_mid)
    sheet.face_rect(left, 3, 4, 1, 10, blue_light)
    sheet.face_rect(left, 4, 6, 1, 9, blue_dark)

    sheet.face_rect(right, 1, 4, 1, 11, blue_mid)
    sheet.face_rect(right, 3, 5, 1, 9, blue_light)
    sheet.face_rect(right, 4, 7, 1, 8, blue_dark)

    sheet.face_rect(top, 1, 0, 1, 6, blue_mid)
    sheet.face_rect(top, 3, 1, 1, 4, blue_light)

    for name in ("left", "front", "right", "back"):
        face = JACKET[name]
        width = face[2]
        sheet.face_rect(face, 0, 16, width, 4, white_light)
        for x in range(width):
            sheet.face_px(face, x, 16, gold)
            sheet.face_px(
                face,
                x,
                17,
                gold_light if x % 4 == 0 else gold if x % 4 == 3 else white_light,
            )
            sheet.face_px(face, x, 18, gold if x % 4 in (0, 1, 3) else white_light)
            sheet.face_px(face, x, 19, gold_dark if x % 4 == 3 else white_dark)

    sheet.fill(JACKET["bottom"], white_dark)

    for name, face in ARMS.items():
        if name == "bottom":
            continue
        if name == "top":
            sheet.fill(face, blue)
            sheet.face_rect(face, 1, 1, 2, 2, blue_light)
            continue
        sheet.face_rect(face, 0, 0, 4, 5, blue)
        sheet.face_rect(face, 0, 0, 1, 5, blue_mid)
        sheet.face_rect(face, 1, 1, 1, 3, blue_light)
        sheet.face_rect(face, 3, 0, 1, 5, blue_dark)
        sheet.face_rect(face, 0, 4, 4, 1, gold)

    for name in ("top", "bottom", "front", "back"):
        face = FOREARMS[name]
        sheet.face_rect(face, 1, 0, 6, 4, blue)
        sheet.face_rect(face, 1, 0, 1, 4, gold)
        sheet.face_rect(face, 6, 0, 1, 4, gold)
        sheet.face_rect(face, 2, 0, 1, 4, blue_mid)
        sheet.face_rect(face, 3, 1, 1, 2, blue_light)
        sheet.face_rect(face, 5, 0, 1, 4, blue_dark)

    for name in ("left", "front", "right", "back"):
        face = LEGS[name]
        sheet.face_rect(face, 0, 10, 4, 1, leather)
        sheet.face_rect(face, 0, 11, 4, 1, leather_dark)
        sheet.face_rect(face, 1, 10, 1, 1, leather_light)
    sheet.fill(LEGS["bottom"], leather_dark)

    wreath_palette = {"l": gold_light, "g": gold, "d": gold_dark}
    wreath_rows = [
        ".l...l..",
        "lggdlggd",
        "..d...d.",
    ]
    for name in ("left", "front", "right", "back"):
        sheet.art(HAT[name], wreath_rows, wreath_palette, dy=1)
    return sheet.img


def norse_overlay() -> Image.Image:
    wool_light = (146, 108, 76)
    wool = (108, 76, 52)
    wool_mid = (88, 62, 44)
    wool_dark = (78, 54, 38)
    wool_deep = (52, 36, 26)
    cloak_light = (112, 78, 52)
    cloak = (78, 54, 40)
    cloak_dark = (56, 38, 28)
    cloak_deep = (38, 26, 20)
    fur_light = (242, 238, 226)
    fur = (216, 208, 190)
    fur_dark = (178, 168, 148)
    silver_light = (236, 242, 248)
    silver = (196, 208, 220)
    silver_dark = (144, 158, 176)
    leather_light = (148, 108, 68)
    leather = (110, 76, 44)
    leather_dark = (72, 48, 28)
    cap_light = (126, 92, 64)
    cap = (94, 66, 46)
    cap_dark = (66, 46, 32)
    sheet = Overlay()

    wool_palette = {
        "l": wool_light,
        "w": wool,
        "m": wool_mid,
        "d": wool_dark,
        "x": wool_deep,
        "F": fur_light,
        "u": fur,
        "D": fur_dark,
        "S": silver_light,
        "s": silver,
        "r": silver_dark,
        "b": leather_light,
        "B": leather,
        "p": leather_dark,
    }
    body_front = [
        "FFuuFFuD",
        "uFuDFuFu",
        "wwwsswww",
        "wwsSSsww",
        "wwsSsrww",
        "wwwrrwww",
        "wlmwwdmw",
        "wlmwwdmw",
        "pBBSSBBp",
        "ppBssBpp",
        "wlmwwdmw",
        "wdmwwxww",
    ]
    body_back = [
        "FFuuFFuD",
        "uFuDFuFu",
        "wlmwwdmw",
        "wlmwwdmw",
        "wlmwwdmw",
        "wlmwwdmw",
        "wlmwwdmw",
        "wlmwwdmw",
        "pBBBBBBp",
        "pppppppp",
        "wlmwwdmw",
        "wdmwwxww",
    ]
    body_side = [
        "FFuFFu",
        "uFuDFu",
        "wlmwdm",
        "wlmwdm",
        "wlmwdm",
        "wlmwdm",
        "wlmwdm",
        "wlmwdm",
        "bBBBBp",
        "pppppp",
        "wlmwdm",
        "wdmwxx",
    ]
    sheet.art(BODY["front"], body_front, wool_palette)
    sheet.art(BODY["back"], body_back, wool_palette)
    for name in ("left", "right"):
        sheet.art(BODY[name], body_side, wool_palette)

    body_top = BODY["top"]
    sheet.fill(body_top, fur)
    sheet.face_rect(body_top, 0, 0, 8, 1, fur_light)
    sheet.face_rect(body_top, 0, 5, 8, 1, fur_dark)
    sheet.face_rect(body_top, 1, 2, 2, 1, fur_light)
    sheet.face_rect(body_top, 5, 3, 2, 1, fur_dark)
    sheet.fill(BODY["bottom"], wool_deep)

    cloak_palette = {
        "F": fur_light,
        "u": fur,
        "D": fur_dark,
        "h": cloak_light,
        "c": cloak,
        "d": cloak_dark,
        "x": cloak_deep,
    }
    cloak_front = [
        "FF....FF",
        "Fu....uF",
        "hc....cd",
        "hc....cd",
        "hd....cd",
        "hc....cd",
        "hc....cd",
        "hd....cd",
        "hc....cd",
        "hc....cd",
        "hd....cd",
        "hc....cd",
        "hc....cd",
        "hd....cd",
        "hc....cd",
        "hc....cd",
        "hc....cd",
        "hd....cd",
        "hc....cd",
        "xx....xx",
    ]
    cloak_back = [
        "FFuuFFuD",
        "uFuDFuFu",
        "dhcdcchd",
        "dhcdcchd",
        "dhcdcchd",
        "dhcccchd",
        "dhcdcchd",
        "dhcdcchd",
        "dhcdcchd",
        "dhccdchd",
        "dhcdcchd",
        "dhcdcchd",
        "dhcdcchd",
        "dhcccchd",
        "dhcdcchd",
        "dhcdcchd",
        "dhcdcchd",
        "dhccdchd",
        "dhcdcchd",
        "dddddddd",
    ]
    sheet.art(JACKET["front"], cloak_front, cloak_palette)
    sheet.art(JACKET["back"], cloak_back, cloak_palette)

    for name in ("left", "right"):
        face = JACKET[name]
        width = face[2]
        sheet.art(face, ["FFuFFu", "uFuDFu"], wool_palette)
        sheet.face_rect(face, 0, 2, width, 17, cloak)
        sheet.face_rect(face, 0, 2, 1, 17, cloak_dark)
        sheet.face_rect(face, width - 1, 2, 1, 17, cloak_dark)
        sheet.face_rect(face, 2, 4, 1, 12, cloak_dark)
        sheet.face_rect(face, 3, 5, 1, 8, cloak_light)
        sheet.face_rect(face, 0, 19, width, 1, cloak_deep)

    jacket_top = JACKET["top"]
    sheet.fill(jacket_top, fur)
    sheet.face_rect(jacket_top, 0, 0, 8, 1, fur_light)
    sheet.face_rect(jacket_top, 0, 5, 8, 1, fur_dark)
    sheet.face_rect(jacket_top, 2, 1, 2, 2, fur_light)
    sheet.face_rect(jacket_top, 4, 3, 2, 2, fur_dark)
    sheet.fill(JACKET["bottom"], cloak_deep)

    for name, face in ARMS.items():
        if name == "bottom":
            continue
        if name == "top":
            sheet.fill(face, wool)
            sheet.face_rect(face, 0, 0, 4, 1, wool_light)
            sheet.face_rect(face, 1, 1, 2, 2, wool_mid)
            continue
        sheet.face_rect(face, 0, 0, 4, 8, wool)
        sheet.face_rect(face, 0, 0, 1, 8, wool_mid)
        sheet.face_rect(face, 1, 1, 1, 5, wool_light)
        sheet.face_rect(face, 3, 0, 1, 8, wool_dark)
        sheet.face_rect(face, 0, 7, 4, 1, wool_deep)

    for name in ("top", "bottom", "front", "back"):
        face = FOREARMS[name]
        sheet.face_rect(face, 1, 0, 6, 4, wool)
        sheet.face_rect(face, 1, 0, 1, 4, wool_mid)
        sheet.face_rect(face, 2, 1, 1, 2, wool_light)
        sheet.face_rect(face, 5, 0, 1, 4, wool_dark)
        sheet.face_rect(face, 6, 0, 1, 4, wool_mid)

    for name in ("left", "front", "right", "back"):
        face = LEGS[name]
        sheet.face_rect(face, 0, 9, 4, 1, leather_light)
        sheet.face_rect(face, 0, 10, 4, 1, leather)
        sheet.face_rect(face, 0, 11, 4, 1, leather_dark)
    sheet.fill(LEGS["bottom"], leather_dark)

    cap_palette = {"l": cap_light, "c": cap, "d": cap_dark}
    fur_cap_palette = {"F": fur_light, "u": fur, "D": fur_dark}
    cap_top = [
        "dddddddd",
        "dccccccd",
        "dclcclcd",
        "dccclccd",
        "dccclccd",
        "dccccccd",
        "dccccccd",
        "dddddddd",
    ]
    sheet.art(HAT["top"], cap_top, cap_palette)
    for name in ("left", "front", "right", "back"):
        face = HAT[name]
        sheet.face_rect(face, 0, 0, 8, 3, cap)
        sheet.face_rect(face, 0, 0, 1, 3, cap_dark)
        sheet.face_rect(face, 7, 0, 1, 3, cap_dark)
        sheet.face_rect(face, 2, 0, 1, 2, cap_light)
        sheet.art(face, ["FuFFuFuD"], fur_cap_palette, dy=3)
    return sheet.img


def egyptian_overlay() -> Image.Image:
    teal_light = (110, 190, 174)
    teal = (60, 140, 130)
    teal_dark = (28, 82, 84)
    gold_light = (252, 214, 118)
    gold = (228, 170, 54)
    gold_dark = (172, 118, 34)
    linen_light = (250, 247, 236)
    linen = (230, 225, 208)
    linen_mid = (206, 200, 180)
    linen_dark = (166, 158, 136)
    leather_light = (148, 108, 68)
    leather = (110, 76, 44)
    leather_dark = (72, 48, 28)
    sheet = Overlay()

    collar_palette = {
        "l": gold_light,
        "G": gold,
        "d": gold_dark,
        "t": teal_light,
        "T": teal,
        "k": teal_dark,
    }
    nemes_rows = [
        "lGGGGGGd",
        "GGGGGGGd",
        "tTTTTTTk",
        "TTTTTTTk",
        "lGGGGGGd",
        "GGGGGGGd",
        "tTTTTTTk",
        "TTTTTTTk",
        "lGGGGGGd",
        "GGGGGGGd",
    ]
    sheet.art(HAT["front"], nemes_rows[:4], collar_palette)
    for name in ("left", "right", "back"):
        sheet.art(HAT[name], nemes_rows, collar_palette)
    nemes_top = [
        "lGGTTGGd",
        "lGGTTGGd",
        "lGGTTGGd",
        "lGGTTGGd",
        "lGGTTGGd",
        "lGGTTGGd",
        "lGGTTGGd",
        "dGGTTGGd",
    ]
    sheet.art(HAT["top"], nemes_top, collar_palette)

    for face in BODY.values():
        sheet.fill(face, linen)
    collar_front = [
        "lGGGGGGd",
        "GtTTTTtG",
        "GTTddTTG",
        ".GTTTTG.",
        "..GGGG..",
    ]
    collar_side = [
        "lGGGGd",
        "GtTTtG",
        "GTddTG",
        ".GTTG.",
        "..GG..",
    ]
    collar_top = [
        "lGGGGGGd",
        "GtTTTTtG",
        "GTTddTTG",
        "GTTddTTG",
        "GtTTTTtG",
        "dGGGGGGd",
    ]
    sheet.art(BODY["front"], collar_front, collar_palette)
    sheet.art(BODY["back"], collar_front, collar_palette)
    for name in ("left", "right"):
        sheet.art(BODY[name], collar_side, collar_palette)
    sheet.art(BODY["top"], collar_top, collar_palette)
    sheet.fill(BODY["bottom"], linen_dark)

    for name in ("left", "front", "right", "back"):
        face = JACKET[name]
        sheet.face_rect(face, 0, 5, face[2], 15, linen)

    pleats = {
        "front": (1, 4, 6),
        "back": (1, 3, 6),
        "left": (1, 4),
        "right": (2, 4),
    }
    highlights = {
        "front": (2, 5),
        "back": (2, 5),
        "left": (2,),
        "right": (3,),
    }
    for name, cols in pleats.items():
        face = JACKET[name]
        for x in cols:
            sheet.face_rect(face, x, 7, 1, 10, linen_mid)
        for x in highlights[name]:
            sheet.face_rect(face, x, 8, 1, 8, linen_light)
        sheet.face_rect(face, 0, 18, face[2], 1, linen_dark)
        sheet.face_rect(face, 0, 19, face[2], 1, linen_mid)

    for name in ("left", "front", "right", "back"):
        face = JACKET[name]
        sheet.face_rect(face, 0, 5, face[2], 1, teal)
        sheet.face_rect(face, 0, 6, face[2], 1, teal_dark)
    front = JACKET["front"]
    sheet.face_rect(front, 5, 7, 2, 5, teal)
    sheet.face_rect(front, 5, 7, 1, 5, teal_light)
    sheet.face_rect(front, 5, 11, 2, 1, teal_dark)
    sheet.fill(JACKET["bottom"], linen_dark)

    for name in ("left", "front", "right", "back"):
        face = ARMS[name]
        sheet.face_rect(face, 0, 2, 4, 1, gold)
        sheet.face_rect(face, 0, 3, 4, 1, teal)
        sheet.face_rect(face, 0, 2, 1, 1, gold_light)
        sheet.face_rect(face, 3, 3, 1, 1, teal_dark)

    for name in ("left", "front", "right", "back"):
        face = LEGS[name]
        sheet.face_rect(face, 0, 10, 4, 1, leather)
        sheet.face_rect(face, 0, 11, 4, 1, leather_dark)
        sheet.face_rect(face, 1, 10, 1, 1, leather_light)
    sheet.fill(LEGS["bottom"], leather_dark)
    return sheet.img


def japanese_overlay() -> Image.Image:
    crimson_light = (224, 108, 96)
    crimson = (186, 66, 62)
    crimson_mid = (146, 50, 52)
    crimson_dark = (104, 34, 42)
    crimson_deep = (68, 22, 32)
    white_light = (244, 238, 226)
    white = (224, 214, 198)
    indigo_light = (98, 92, 112)
    indigo_dark = (38, 34, 48)
    straw_light = (238, 216, 154)
    straw = (206, 176, 104)
    straw_mid = (176, 142, 74)
    straw_dark = (134, 102, 52)
    straw_deep = (92, 68, 36)
    wood_dark = (72, 48, 28)
    sheet = Overlay()

    happi_palette = {
        "L": crimson_light,
        "c": crimson,
        "m": crimson_mid,
        "d": crimson_dark,
        "W": white_light,
        "w": white,
        "I": indigo_light,
        "n": indigo_dark,
    }
    happi_front = [
        "LcWWWwcm",
        "LcWIIwcm",
        "LcWIIwcm",
        "LcWIIwcm",
        "LmWIIwcm",
        "LcWIIwcm",
        "LcWIIwcm",
        "LdWIIwcm",
        "nIIIIIIn",
        "nnnnnnnn",
        "LcWIIwcm",
        "LcWIIwcm",
        "LmWIIwcm",
        "LcWIIwcm",
        "LcWIIwcm",
        "LdWIIwcm",
        "ddWIIWdd",
    ]
    happi_back = [
        "cWWWWWWc",
        "Lcmccmcd",
        "Lcmccmcd",
        "Lcmccmcd",
        "Lcmccmcd",
        "Lcmccmcd",
        "Lcmccmcd",
        "Ldmccmcd",
        "nIIIIIIn",
        "nnnnnnnn",
        "Lcmccmcd",
        "Lcmccmcd",
        "Lcmccmcd",
        "Lcmccmcd",
        "Lcmccmcd",
        "Ldmccmcd",
        "dddddddd",
    ]
    happi_side = [
        "Lcmcmd",
        "Lcmcmd",
        "Lcmcmd",
        "Lcmcmd",
        "Lcmcmd",
        "Lcmcmd",
        "Lcmcmd",
        "Ldmcmd",
        "nIIIIn",
        "nnnnnn",
        "Lcmcmd",
        "Lcmcmd",
        "Lcmcmd",
        "Lcmcmd",
        "Lcmcmd",
        "Ldmcmd",
        "dddddd",
    ]
    happi_top = [
        "Lcmccmcd",
        "Lcmccmcd",
        "Lcmccmcd",
        "Lcmccmcd",
        "Lcmccmcd",
        "Lcmccmcd",
    ]
    sheet.art(JACKET["front"], happi_front, happi_palette)
    sheet.art(JACKET["back"], happi_back, happi_palette)
    for name in ("left", "right"):
        sheet.art(JACKET[name], happi_side, happi_palette)
    sheet.art(JACKET["top"], happi_top, happi_palette)
    sheet.fill(JACKET["bottom"], crimson_deep)

    for name, face in ARMS.items():
        if name == "bottom":
            continue
        if name == "top":
            sheet.fill(face, crimson)
            sheet.face_rect(face, 0, 0, 4, 1, crimson_light)
            continue
        sheet.face_rect(face, 0, 0, 4, 4, crimson)
        sheet.face_rect(face, 0, 0, 1, 4, crimson_light)
        sheet.face_rect(face, 3, 0, 1, 4, crimson_dark)
        sheet.face_rect(face, 0, 4, 4, 1, crimson_dark)

    for name in ("left", "front", "right", "back"):
        face = LEGS[name]
        sheet.face_rect(face, 0, 10, 4, 1, white)
        sheet.face_rect(face, 0, 11, 4, 1, wood_dark)
        sheet.face_rect(face, 1, 10, 1, 1, white_light)
    sheet.fill(LEGS["bottom"], wood_dark)

    straw_palette = {
        "L": straw_light,
        "s": straw,
        "m": straw_mid,
        "d": straw_dark,
        "x": straw_deep,
    }
    kasa_top = [
        "dddddddd",
        "dmmmmmmd",
        "dmssssmd",
        "dmsLLsmd",
        "dmsLLsmd",
        "dmssssmd",
        "dmmmmmmd",
        "dddddddd",
    ]
    kasa_side = [
        "ssssssss",
        "sdssssds",
        "ssssssss",
        "dddddddd",
    ]
    for name in ("left", "front", "right", "back"):
        sheet.art(HAT[name], kasa_side, straw_palette)
    sheet.art(HAT["top"], kasa_top, straw_palette)

    kasa_rim = [
        "....xxxxxxxx....",
        "..xxddddddddxx..",
        ".xxddmmmmmmddxx.",
        "xdmssssssssssmdx",
        "xdmssssmmssssmdx",
        "xdmsssLLLLsssmdx",
        "xdmssmLssLmssmdx",
        "xdmssmLssLmssmdx",
        "xdmssmLssLmssmdx",
        "xdmssmLssLmssmdx",
        "xdmsssLLLLsssmdx",
        "xdmssssmmssssmdx",
        "xdmssssssssssmdx",
        ".xxddmmmmmmddxx.",
        "..xxddddddddxx..",
        "....xxxxxxxx....",
    ]
    sheet.art(HAT_RIM["front"], kasa_rim, straw_palette)
    sheet.art(HAT_RIM["back"], kasa_rim, straw_palette)
    return sheet.img


def assert_clear(img: Image.Image, rect: tuple[int, int, int, int], label: str) -> None:
    x, y, w, h = rect
    for py in range(y, y + h):
        for px in range(x, x + w):
            if img.getpixel((px, py))[3] != 0:
                raise AssertionError(f"{label} must be transparent at ({px}, {py})")


def assert_overlay(culture: str, img: Image.Image) -> None:
    for name, face in HEAD.items():
        assert_clear(img, face, f"{culture} head {name}")
    for name, face in NOSE.items():
        assert_clear(img, face, f"{culture} nose {name}")
    front = HAT["front"]
    assert_clear(
        img,
        (front[0], front[1] + 4, front[2], 6),
        f"{culture} hat front rows 4 to 9",
    )
    for name in ("left", "front", "right", "back"):
        face = ZOMBIE_ARMS[name]
        assert_clear(
            img,
            (face[0], face[1] + 8, face[2], 4),
            f"{culture} zombie arm {name} rows 8 to 11",
        )


ICON_PALETTE = {
    ".": (40, 52, 74),
    "K": (30, 20, 20),
    "H": (236, 226, 196),
    "h": (190, 170, 130),
    "B": (130, 84, 60),
    "b": (96, 60, 44),
    "L": (190, 142, 108),
    "W": (244, 244, 240),
    "E": (214, 56, 40),
    "N": (60, 36, 30),
}

# The Minotaur guardian's face, drawn by hand one pixel at a time on a 16x16 grid.
ICON_ROWS = [
    "................",
    "..HH........HH..",
    ".HHhK......KhHH.",
    ".HhK.KKKKKK.KhH.",
    "..K.KBBBBBBK.K..",
    "....KBBBBBBK....",
    "...KKBBBBBBKK...",
    "...KBWWBBWWBK...",
    "...KBWEBBEWBK...",
    "...KBBBBBBBBK...",
    "...KbLLLLLLbK...",
    "....KLNLLNLK....",
    "....KLLLLLLK....",
    ".....KLLLLK.....",
    "......KKKK......",
    "................",
]


def main() -> None:
    # Named culture items.
    names = {
        "drachma": coin_texture((232, 196, 90), (120, 84, 30)),
        "hoplite_spear": sword_texture((200, 210, 220), (86, 132, 210)),
        "minotaur_horn": horn_texture((230, 220, 200), (150, 110, 70)),
        "silver_arm_ring": coin_texture((196, 208, 220), (80, 96, 120)),
        "bearded_axe": axe_texture((176, 186, 196), (110, 72, 44)),
        "fenrir_fang": fang_texture((236, 232, 220)),
        "scarab_talisman": talisman_texture((40, 130, 118)),
        "khopesh": sword_texture((224, 186, 92), (150, 90, 40), curved=True),
        "sphinx_riddle_stone": stone_texture((206, 176, 118), (150, 96, 40)),
        "koban": coin_texture((232, 178, 66), (110, 70, 30)),
        "katana": sword_texture((226, 232, 240), (170, 50, 50), curved=True),
        "kitsune_tail": tail_texture((236, 224, 214), (240, 170, 80)),
        "minotaur_spawn_egg": spawn_egg_texture((110, 72, 54), (232, 196, 90)),
        "fenrir_spawn_egg": spawn_egg_texture((88, 98, 112), (206, 216, 226)),
        "sphinx_spawn_egg": spawn_egg_texture((214, 180, 110), (54, 138, 126)),
        "kitsune_spawn_egg": spawn_egg_texture((232, 222, 210), (196, 76, 62)),
    }
    for name, img in names.items():
        save(img, ASSETS, "textures", "item", f"{name}.png")

    stalls = {
        "hellenic": ((242, 238, 224), (78, 138, 214), True),
        "norse": ((112, 78, 52), (186, 156, 112), False),
        "egyptian": ((214, 180, 110), (206, 108, 48), True),
        "japanese": ((236, 230, 220), (186, 66, 62), True),
    }
    for culture, (primary, accent, stripe) in stalls.items():
        save(stall_texture(primary, accent, stripe), ASSETS, "textures", "block", f"{culture}_stall.png")

    for name, img in entity_textures().items():
        save(img, ASSETS, "textures", "entity", f"{name}.png")

    overlays = {
        "hellenic": hellenic_overlay,
        "norse": norse_overlay,
        "egyptian": egyptian_overlay,
        "japanese": japanese_overlay,
    }
    for culture, build_overlay in overlays.items():
        img = build_overlay()
        assert_overlay(culture, img)
        for folder in ("villager", "zombie_villager"):
            save(img, ASSETS, "textures", "entity", folder, "profession", f"{culture}.png")

    # Block models, blockstates and item models.
    def write_json(path: str, obj: dict) -> None:
        os.makedirs(os.path.dirname(path), exist_ok=True)
        with open(path, "w") as handle:
            json.dump(obj, handle, indent=2)
            handle.write("\n")

    for culture in overlays:
        for folder in ("villager", "zombie_villager"):
            write_json(
                os.path.join(ASSETS, "textures", "entity", folder, "profession", f"{culture}.png.mcmeta"),
                {"villager": {"hat": "full"}},
            )
    for culture in stalls:
        write_json(
            os.path.join(ASSETS, "blockstates", f"{culture}_stall.json"),
            {"variants": {"": {"model": f"overworldodds:block/{culture}_stall"}}},
        )
        write_json(
            os.path.join(ASSETS, "models", "block", f"{culture}_stall.json"),
            {
                "parent": "minecraft:block/cube_all",
                "textures": {"all": f"overworldodds:block/{culture}_stall"},
            },
        )
        write_json(
            os.path.join(ASSETS, "models", "item", f"{culture}_stall.json"),
            {"parent": f"overworldodds:block/{culture}_stall"},
        )
    for name in names:
        write_json(
            os.path.join(ASSETS, "models", "item", f"{name}.json"),
            {
                "parent": "minecraft:item/generated",
                "textures": {"layer0": f"overworldodds:item/{name}"},
            },
        )


if __name__ == "__main__":
    main()
