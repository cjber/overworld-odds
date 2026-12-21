#!/usr/bin/env python3
"""Draws the Overworld Odds store icon: an isometric voxel Phaseghost hovering over a mossy ruin
plinth with a gold rune inlay on a plain twilight-navy background.

Run: python3 scripts/make_icon.py
Writes media/icon-400.png.
"""

from __future__ import annotations

import math
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
BACKGROUND = (24, 30, 52)


def render_voxels(
    voxels: dict[tuple[int, int, int], tuple[int, int, int]],
    bg: tuple[int, int, int],
    size: int = 400,
    yaw_deg: float = 30.0,
    pitch_deg: float = 20.0,
    margin: float = 0.09,
    emissive: set[tuple[int, int, int]] | None = None,
) -> Image.Image:
    emissive = emissive or set()
    xs = [p[0] for p in voxels]
    ys = [p[1] for p in voxels]
    zs = [p[2] for p in voxels]
    cx = (min(xs) + max(xs) + 1) / 2.0
    cy = (min(ys) + max(ys) + 1) / 2.0
    cz = (min(zs) + max(zs) + 1) / 2.0

    yaw = math.radians(yaw_deg)
    pitch = math.radians(pitch_deg)
    cam_dir = (
        math.sin(yaw) * math.cos(pitch),
        math.sin(pitch),
        math.cos(yaw) * math.cos(pitch),
    )
    ux, uy, uz = math.cos(yaw), 0.0, -math.sin(yaw)
    vx = cam_dir[1] * uz - cam_dir[2] * uy
    vy = cam_dir[2] * ux - cam_dir[0] * uz
    vz = cam_dir[0] * uy - cam_dir[1] * ux

    min_u = min_v = 1e9
    max_u = max_v = -1e9
    for x in (min(xs), max(xs) + 1):
        for y in (min(ys), max(ys) + 1):
            for z in (min(zs), max(zs) + 1):
                dx, dy, dz = x - cx, y - cy, z - cz
                pu = dx * ux + dy * uy + dz * uz
                pv = dx * vx + dy * vy + dz * vz
                min_u, max_u = min(min_u, pu), max(max_u, pu)
                min_v, max_v = min(min_v, pv), max(max_v, pv)

    span = max(max_u - min_u, max_v - min_v)
    mid_u = (min_u + max_u) / 2.0
    mid_v = (min_v + max_v) / 2.0
    scale = (size * (1.0 - 2 * margin)) / span

    shade = {
        (0, 1, 0): 1.04,
        (0, -1, 0): 0.52,
        (0, 0, 1): 0.90,
        (0, 0, -1): 0.68,
        (1, 0, 0): 0.72,
        (-1, 0, 0): 0.84,
    }
    faces = [
        ((0, 1, 0), [(0, 1, 0), (1, 1, 0), (1, 1, 1), (0, 1, 1)]),
        ((0, -1, 0), [(0, 0, 0), (0, 0, 1), (1, 0, 1), (1, 0, 0)]),
        ((0, 0, 1), [(0, 0, 1), (1, 0, 1), (1, 1, 1), (0, 1, 1)]),
        ((0, 0, -1), [(0, 0, 0), (0, 1, 0), (1, 1, 0), (1, 0, 0)]),
        ((1, 0, 0), [(1, 0, 0), (1, 1, 0), (1, 1, 1), (1, 0, 1)]),
        ((-1, 0, 0), [(0, 0, 0), (0, 0, 1), (0, 1, 1), (0, 1, 0)]),
    ]

    quads = []
    for (x, y, z), col in voxels.items():
        is_em = (x, y, z) in emissive
        for (nx, ny, nz), verts in faces:
            if nx * cam_dir[0] + ny * cam_dir[1] + nz * cam_dir[2] <= 1e-6:
                continue
            if (x + nx, y + ny, z + nz) in voxels:
                continue
            pts = []
            depth_sum = 0.0
            for dx, dy, dz in verts:
                wx, wy, wz = (x + dx) - cx, (y + dy) - cy, (z + dz) - cz
                su = (wx * ux + wy * uy + wz * uz - mid_u) * scale + size / 2.0
                sv = -(wx * vx + wy * vy + wz * vz - mid_v) * scale + size / 2.0
                pts.append((su, sv))
                depth_sum += wx * cam_dir[0] + wy * cam_dir[1] + wz * cam_dir[2]
            mult = 1.0 if is_em else shade[(nx, ny, nz)]
            c = tuple(max(0, min(255, int(round(ch * mult)))) for ch in col)
            quads.append((depth_sum / 4.0, pts, c))

    quads.sort(key=lambda q: q[0])
    img = Image.new("RGB", (size, size), bg)
    draw = ImageDraw.Draw(img)
    for _, pts, c in quads:
        draw.polygon(pts, fill=c)
    return img


def build_icon() -> Image.Image:
    vox: dict[tuple[int, int, int], tuple[int, int, int]] = {}
    em: set[tuple[int, int, int]] = set()

    g1 = (206, 224, 240)
    g2 = (228, 240, 250)
    g3 = (176, 198, 222)
    g4 = (142, 168, 198)
    eye = (80, 236, 255)
    eye_core = (225, 255, 255)
    mouth = (34, 48, 72)
    stone = [(86, 94, 102), (104, 112, 118), (70, 78, 86)]
    moss = (92, 136, 74)
    gold = (238, 196, 78)

    # Mossy weathered ruin plinth with a gold inlay.
    for y in range(3):
        for x in range(1, 11):
            for z in range(1, 11):
                if y == 2 and x in (1, 10) and z in (1, 10):
                    continue
                h = (x * 37 + y * 61 + z * 89) % 9
                vox[(x, y, z)] = moss if (y == 2 and h < 3) else stone[h % 3]
    for x in (5, 6):
        vox[(x, 1, 10)] = gold
        em.add((x, 1, 10))

    # Hovering Phaseghost with tattered cloak hem.
    for y in range(5, 15):
        for x in range(2, 10):
            for z in range(2, 10):
                if y == 14 and (x in (2, 9) or z in (2, 9)):
                    continue
                if y == 5 and ((x + z) % 2 == 0 or (3 <= x <= 8 and 3 <= z <= 8)):
                    continue
                if y == 6 and x in (4, 7) and z in (2, 9):
                    continue
                c = g2 if y >= 11 else (g1 if y >= 8 else g3)
                if (x + y + z) % 5 == 0:
                    c = g4 if y < 9 else g1
                vox[(x, y, z)] = c

    for y in (8, 9):
        for z in (10, 11):
            vox[(2, y, z)] = g2
            vox[(9, y, z)] = g2

    for ex, core in [(3, False), (4, True), (7, True), (8, False)]:
        vox[(ex, 11, 9)] = eye_core if core else eye
        em.add((ex, 11, 9))
    for mx in (5, 6):
        vox[(mx, 9, 9)] = mouth
        vox[(mx, 8, 9)] = mouth

    return render_voxels(vox, bg=BACKGROUND, size=400, yaw_deg=30, pitch_deg=20, margin=0.09, emissive=em)


def main() -> None:
    out = ROOT / "media" / "icon-400.png"
    out.parent.mkdir(exist_ok=True)
    build_icon().save(out, optimize=True)
    print(out)


if __name__ == "__main__":
    main()
