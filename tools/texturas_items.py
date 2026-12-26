#!/usr/bin/env python3
"""F670: draws the 16x16 textures of the mine, sandbag, spear and retreat horn (simple shapes, our own art).

Standard library only (zlib PNG writer). Run from the repo root:  python3 tools/texturas_items.py
Writes into src/main/resources/assets/rallyguard/textures/{item,block}/.
"""
import os
import struct
import zlib

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "assets", "rallyguard", "textures")
T = (0, 0, 0, 0)


def png(path, px):
    raw = b"".join(b"\x00" + b"".join(bytes(px[y][x]) for x in range(16)) for y in range(16))

    def chunk(kind, data):
        c = kind + data
        return struct.pack(">I", len(data)) + c + struct.pack(">I", zlib.crc32(c) & 0xFFFFFFFF)

    out = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", 16, 16, 8, 6, 0, 0, 0))
    out += chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b"")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "wb") as f:
        f.write(out)


def blank():
    return [[T] * 16 for _ in range(16)]


def noise(x, y, k):
    return ((x * 73856093) ^ (y * 19349663) ^ (k * 83492791)) % 7


def mine():
    p = blank()
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if d <= 6.5:
                g = 70 + 6 * noise(x, y, 1)
                p[y][x] = (g, g + 8, g - 10, 255)
            if 5.6 < d <= 6.5:
                p[y][x] = (45, 50, 38, 255)
            if d <= 1.6:
                p[y][x] = (190, 40, 30, 255)
    return p


def sandbag_side():
    p = blank()
    for y in range(16):
        for x in range(16):
            band = (y // 4) % 2
            off = 4 if band else 0
            seam = (x + off) % 8 == 0 or y % 4 == 3
            g = 196 - 5 * noise(x, y, 2)
            col = (g, g - 20, g - 70, 255)
            if seam:
                col = (140, 118, 72, 255)
            p[y][x] = col
    return p


def sandbag_top():
    p = blank()
    for y in range(16):
        for x in range(16):
            g = 200 - 5 * noise(x, y, 3)
            col = (g, g - 18, g - 66, 255)
            if x % 8 == 0 or y % 8 == 0:
                col = (150, 126, 78, 255)
            p[y][x] = col
    return p


def spear():
    p = blank()
    for i in range(16):
        x, y = i, 15 - i
        if i <= 10:
            p[y][x] = (110, 78, 44, 255)  # shaft
            if x + 1 < 16:
                p[y][x + 1] = (84, 58, 32, 255)
        else:
            p[y][x] = (215, 215, 222, 255)  # iron head
            if x - 1 >= 0:
                p[y][x - 1] = (170, 170, 180, 255)
            if y + 1 < 16 and x - 1 >= 0:
                p[y + 1][x] = (170, 170, 180, 255)
    p[4][10] = (120, 120, 130, 255)  # socket
    p[5][11] = (120, 120, 130, 255)
    return p


def horn():
    p = blank()
    # a curved horn: wide mouth at the right, tip at the lower left, with a red strap
    pts = [(2, 12), (3, 12), (3, 11), (4, 11), (5, 10), (6, 10), (7, 9), (8, 9), (9, 8), (10, 7), (11, 6), (12, 5), (13, 4)]
    for i, (x, y) in enumerate(pts):
        w = 1 + i // 4
        for dy in range(-w + 1, 1):
            for dx in range(0, w):
                xx, yy = x + dx, y + dy
                if 0 <= xx < 16 and 0 <= yy < 16:
                    g = 180 + 4 * noise(xx, yy, 4)
                    p[yy][xx] = (g, g - 30, g - 80, 255)
    for (x, y) in [(13, 2), (14, 3), (14, 4), (13, 5)]:
        p[y][x] = (90, 66, 40, 255)  # the mouth's rim
    for (x, y) in [(7, 8), (7, 9), (8, 9), (8, 8)]:
        p[y][x] = (160, 40, 36, 255)  # strap
    return p


if __name__ == "__main__":
    png(os.path.join(ROOT, "block", "mine.png"), mine())
    png(os.path.join(ROOT, "item", "mine.png"), mine())
    png(os.path.join(ROOT, "block", "sandbag_side.png"), sandbag_side())
    png(os.path.join(ROOT, "block", "sandbag_top.png"), sandbag_top())
    png(os.path.join(ROOT, "item", "spear.png"), spear())
    png(os.path.join(ROOT, "item", "retreat_horn.png"), horn())
    print("6 textures written under", os.path.normpath(ROOT))
