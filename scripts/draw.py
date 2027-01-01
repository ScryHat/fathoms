#!/usr/bin/env python3
"""Draws the textures. Needs Pillow. Run it after a change: python3 scripts/draw.py"""
import math
import random
from pathlib import Path

from PIL import Image

OUT = Path(__file__).resolve().parent.parent / "common/src/main/resources/assets/scryhatfathoms/textures"

COLORS = {
    ".": (0, 0, 0, 0),
    "k": (20, 38, 24, 255), "d": (33, 66, 38, 255), "g": (52, 98, 50, 255), "l": (84, 138, 66, 255), "h": (128, 178, 88, 255),
    "b": (74, 46, 26, 255), "B": (122, 80, 46, 255), "o": (138, 104, 40, 255), "O": (206, 164, 74, 255),
    "w": (44, 128, 150, 255), "W": (96, 190, 206, 255), "s": (206, 242, 244, 255), "y": (120, 232, 180, 255), "Y": (228, 255, 226, 255),
}


def save(image, name):
    file = OUT / f"{name}.png"
    file.parent.mkdir(parents=True, exist_ok=True)
    image.save(file, optimize=True)


def sprite(name, rows):
    image = Image.new("RGBA", (16, 16))
    for y, row in enumerate(rows):
        assert len(row) == 16, (name, y, len(row))
        for x, letter in enumerate(row):
            image.putpixel((x, y), COLORS[letter])
    save(image, f"item/{name}")


def items():
    sprite("kelp_mask", [
        "................", "................", "....kkkkkkkk....", "...kglllllhgk...", "..kgllggggllgk..", "..kgoooooooogk..",
        "..koOwWWwwwWOk..", "..koOWssWwwwOk..", "..koOWsWwwWWOk..", "..koOwWwwWWwOk..", "..kdoOOOOOOodk..", "..kddoooooodk...",
        "...kddbBBbdk....", "....kkbBBbk.....", "......kkkk......", "................"])
    sprite("kelp_suit", [
        "................", "..kkkk....kkkk..", ".kglllkkkklllgk.", ".kgllldbbdlllgk.", ".kgglgdBBdglgdk.", ".kdggggBBggggdk.",
        ".kdkdglBBlgdkdk.", "..k.kglBBlgk.k..", "....kggBBggk....", "....kbbOObbk....", "....kdlBBldk....", "....kglBBlgk....",
        "....kggBBggk....", "....kddbbddk....", "....kkkkkkkk....", "................"])
    sprite("kelp_leggings", [
        "................", "...kkkkkkkkkk...", "...kbbbOObbbk...", "...kglllgllgk...", "...kgllggllgk...", "...kgllkkllgk...",
        "...kgldkkdlgk...", "...kglk..klgk...", "...kBbk..kbBk...", "...kggk..kggk...", "...kglk..klgk...", "...kglk..klgk...",
        "...kddk..kddk...", "...kkkk..kkkk...", "................", "................"])
    sprite("kelp_flippers", [
        "................", "................", "..kkkk....kkkk..", "..kgdk....kdgk..", "..kbBk....kBbk..", "..kggk....kggk..",
        "..kglk....klgk..", ".kglldk..kdllgk.", ".khlgdk..kdglhk.", "kglhlgk..kglhlgk", "khglghk..khglghk", "klghglk..klghglk",
        "kdkdkdk..kdkdkdk", ".k.k.k....k.k.k.", "................", "................"])

    sprite("diving_lantern", [
        "................", "......oooo......", ".....o....o.....", ".....o....o.....", "....oOOOOOOo....", "...oOOssOOOOo...",
        "...obbbbbbbbo...", "...oWsWyyWWWo...", "...oWsyYYyWWo...", "...oWWyYYyWWo...", "...oWWyYYyWWo...", "...oWWWyyWWWo...",
        "...obbbbbbbbo...", "...oOOOOOOOOo...", "....oooooooo....", "................"])

    sprite("bullseye_lantern", [
        "................", ".......oooo.....", "......o....o....", "......o....o....", ".....oOOOOOOo...", "....oOOssOOOOo..",
        "..oobbbbbbbbbo..", ".oOyWsWOOOOOOo..", ".oysYyWOOOOOOo..", ".oyYYYyOOsOOOo..", ".oyYYYyOOOOOOo..", ".oWyYyWOOOOOOo..",
        "..oobbbbbbbbbo..", "....oOOOOOOOOo..", ".....oooooooo...", "................"])


def equipment():
    rng = random.Random(4)
    c = COLORS

    def cloth(image, x, y, w, h):
        for px in range(x, x + w):
            for py in range(y, y + h):
                # Long fronds of kelp, with a lighter middle.
                frond = (px - x + (py // 5)) % 4
                image.putpixel((px, py), c["d" if frond == 0 else "l" if frond == 2 and rng.random() < 0.6 else "g"])

    def box(image, x, y, w, h, letter):
        for px in range(x, x + w):
            for py in range(y, y + h):
                image.putpixel((px, py), c[letter])

    body = Image.new("RGBA", (64, 32))
    # Head: a hood with glass in front.
    cloth(body, 8, 0, 8, 8)
    cloth(body, 0, 8, 32, 6)
    for x in range(0, 32):
        body.putpixel((x, 11), c["b"])
    box(body, 8, 10, 8, 5, "o")
    box(body, 9, 11, 6, 3, "w")
    for x, y in ((9, 11), (10, 11), (9, 12), (13, 13)):
        body.putpixel((x, y), c["s"])
    for x, y in ((11, 11), (10, 12), (14, 12), (12, 13), (14, 13)):
        body.putpixel((x, y), c["W"])
    # Body and arms.
    cloth(body, 20, 16, 16, 4)
    cloth(body, 16, 20, 24, 12)
    box(body, 23, 20, 2, 12, "B")
    box(body, 16, 29, 24, 1, "b")
    box(body, 23, 29, 2, 1, "O")
    box(body, 33, 21, 6, 7, "o")
    box(body, 34, 21, 1, 7, "O")
    box(body, 37, 21, 1, 7, "O")
    cloth(body, 44, 16, 8, 4)
    cloth(body, 40, 20, 16, 12)
    box(body, 40, 29, 16, 1, "b")
    # Feet: flippers.
    cloth(body, 4, 16, 8, 4)
    cloth(body, 0, 26, 16, 6)
    box(body, 0, 27, 16, 1, "b")
    for x in range(4, 8):
        for y in range(29, 32):
            body.putpixel((x, y), c["h" if x % 2 == 0 else "g"])
    save(body, "entity/equipment/humanoid/kelp")

    legs = Image.new("RGBA", (64, 32))
    cloth(legs, 16, 27, 24, 5)
    box(legs, 16, 27, 24, 1, "b")
    box(legs, 23, 27, 2, 1, "O")
    cloth(legs, 4, 16, 8, 4)
    cloth(legs, 0, 20, 16, 12)
    box(legs, 0, 26, 16, 1, "b")
    save(legs, "entity/equipment/humanoid_leggings/kelp")


def portal():
    frames = 32
    image = Image.new("RGBA", (16, 16 * frames))
    for frame in range(frames):
        t = frame / frames * 2 * math.pi
        for x in range(16):
            for y in range(16):
                u, v = x / 16 * 2 * math.pi, y / 16 * 2 * math.pi
                wave = math.sin(u + 1.6 * math.sin(v + t)) + math.sin(2 * v - u + 1.3 * math.sin(u - t)) * 0.7
                bright = max(0.0, min(1.0, 0.5 + wave * 0.3))
                bright = round(bright * 7) / 7
                image.putpixel((x, frame * 16 + y), (int(10 + 110 * bright ** 2), int(70 + 170 * bright), int(110 + 130 * bright),
                                                     int(150 + 60 * bright)))
    save(image, "block/portal")
    (OUT / "block/portal.png.mcmeta").write_text('{\n\t"animation": {\n\t\t"frametime": 2\n\t}\n}\n')


def pressure():
    size = 256
    image = Image.new("RGBA", (size, size))
    for x in range(size):
        for y in range(size):
            far = math.hypot((x + 0.5) / size * 2 - 1, (y + 0.5) / size * 2 - 1)
            dark = max(0.0, min(1.0, (far - 0.45) / 0.8))
            image.putpixel((x, y), (1, 6, 18, int(245 * dark ** 1.3)))
    save(image, "misc/pressure")
    (OUT / "misc/pressure.png.mcmeta").write_text('{\n\t"texture": {\n\t\t"blur": true\n\t}\n}\n')


if __name__ == "__main__":
    items()
    equipment()
    portal()
    pressure()
