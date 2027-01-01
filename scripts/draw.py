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
    cloth(body, 0, 8, 32, 8)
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


def better_items():
    """The items of the better sets have the shapes of the Kelp ones, in their own colors and with what sets them apart."""
    looks = {
        "sharkskin": ({"k": (24, 30, 38), "d": (54, 66, 78), "g": (78, 92, 106), "l": (106, 122, 136), "h": (150, 164, 174),
                       "b": (40, 46, 54), "B": (206, 214, 214), "o": (48, 58, 70), "O": (132, 146, 156)},
                      {"mask": [(7, 1, "k"), (8, 1, "k"), (7, 0, "k"), (8, 2, "g"), (7, 2, "l")],
                       "flippers": [(3, 4, "B"), (4, 4, "B"), (11, 4, "B"), (12, 4, "B")]}),
        "deepglow": ({"k": (8, 10, 20), "d": (16, 20, 36), "g": (26, 32, 56), "l": (40, 50, 82), "h": (62, 76, 112),
                      "b": (18, 110, 112), "B": (52, 196, 180), "o": (40, 50, 82), "O": (62, 76, 112)},
                     {"mask": [(8, 1, "k"), (9, 0, "k"), (10, 0, "k"), (11, 0, "k"), (12, 1, "y"), (12, 2, "Y"), (13, 2, "y"), (13, 1, "Y")],
                      "suit": [(3, 4, "y"), (12, 4, "y"), (2, 5, "b"), (13, 5, "b")],
                      "leggings": [(4, 5, "B"), (11, 5, "B"), (4, 10, "b"), (11, 10, "b")],
                      "flippers": [(3, 8, "y"), (12, 8, "y"), (2, 10, "B"), (13, 10, "B")]}),
        "abyssal": ({"k": (4, 4, 8), "d": (20, 18, 28), "g": (34, 31, 46), "l": (52, 48, 68), "h": (84, 78, 104),
                     "b": (16, 15, 22), "B": (68, 64, 84), "o": (44, 41, 58), "O": (96, 90, 118)},
                    {"mask": [(3, 2, "k"), (2, 1, "k"), (2, 0, "k"), (3, 1, "h"), (12, 2, "k"), (13, 1, "k"), (13, 0, "k"), (12, 1, "h"), (4, 3, "y"),
                              (11, 3, "y")],
                     "suit": [(0, 2, "k"), (15, 2, "k"), (1, 1, "h"), (14, 1, "h"), (4, 9, "y"), (4, 11, "y"), (11, 9, "y"), (11, 11, "y")],
                     "leggings": [(3, 7, "k"), (4, 4, "y"), (11, 4, "y"), (4, 9, "y"), (11, 9, "y")],
                     "flippers": [(3, 3, "y"), (12, 3, "y"), (2, 9, "y"), (13, 9, "y")]})}
    green = dict(COLORS)
    for name, (colors, details) in looks.items():
        COLORS.update({letter: (*color, 255) for letter, color in colors.items()})
        back = {green[letter]: COLORS[letter] for letter in colors}
        for piece in ("mask", "suit", "leggings", "flippers"):
            image = Image.open(OUT / f"item/kelp_{piece}.png").convert("RGBA")
            image.putdata([back.get(pixel, pixel) for pixel in image.getdata()])
            for x, y, letter in details.get(piece, ()):
                image.putpixel((x, y), COLORS[letter])
            save(image, f"item/{name}_{piece}")
        if name == "deepglow":
            sprite("anglerfish_lure", [
                "................", "................", "....kkkk........", "...kllggk.......", "..klk..kgk......", "..kgk...kgk.....",
                "..kdk....kk.....", "...kk...........", "................".replace("................", ".........bBb...."), "........BYYyB...",
                "........YYYYy...", "........yYYyB...", ".........ByB....", "................", "................", "................"])
        if name == "abyssal":
            sprite("leviathan_scale", [
                "................", "......kkkk......", "....kklhllkk....", "...klhhlllldk...", "..klhhlllgggdk..", "..khhlllggggdk..",
                "..klhllgggggdk..", "..kllllggggddk..", "..kgllggggyddk..", "...kglggggydk...", "...kggggyyddk...", "....kggyyddk....",
                ".....kddddk.....", "......kddk......", ".......kk.......", "................"])
    COLORS.update(green)
    # From here on, its own reds.
    COLORS.update({"m": (52, 14, 22, 255), "t": (104, 28, 38, 255), "S": (152, 48, 54, 255), "T": (196, 84, 80, 255), "p": (226, 170, 160, 255)})
    sprite("snatcher_hide", [
        "................", "...mm......mm...", "..mSTmmmmmmTSm..", "..mtSTSSSSTStm..", "...mtSSTSSSSm...", "...mSSpSSSpSm...",
        "...mSSSSTSSSm...", "...mtSSSSSStm...", "...mSSpSSSpSm...", "...mSTSSSSSSm...", "..mtSSSSTSSStm..", "..mStmtSSmtStm..",
        "..mSm.mSSm.mSm..", "..mtm.mttm.mtm..", "...m...mm...m...", "................"])


def better_sets():
    """Sharkskin, Deepglow and Abyssal. What stands out from the body is in scripts/gear.py."""
    sets = {
        "sharkskin": [(34, 42, 52), (54, 66, 78), (78, 92, 106), (106, 122, 136), (206, 214, 214)],
        "deepglow": [(8, 10, 20), (16, 20, 36), (26, 32, 56), (40, 50, 82), (62, 76, 112)],
        "abyssal": [(6, 6, 10), (16, 15, 22), (28, 26, 38), (44, 41, 58), (68, 64, 84)]}
    for name, colors in sets.items():
        rng = random.Random(name)

        def skin(x, y, tone):
            if name == "abyssal":
                row, shift = y % 3, (x + y // 3 * 2) % 4
                return colors[3 if row == 0 and shift in (1, 2) else 1 if row == 2 or shift == 0 else 2]
            return colors[max(1, min(3, round(tone + rng.uniform(-0.45, 0.45))))]

        def part(image, x, y, w, h, tone):
            for px in range(x, x + w):
                for py in range(y, y + h):
                    image.putpixel((px, py), (*skin(px, py, tone - (py - y) / h), 255))

        def dots(image, color, *spots):
            for spot in spots:
                image.putpixel(spot, (*colors[color], 255))

        body, legs = Image.new("RGBA", (64, 32)), Image.new("RGBA", (64, 32))
        for box in ((8, 0, 8, 8), (0, 8, 32, 8), (20, 16, 16, 4), (16, 20, 24, 12), (44, 16, 8, 4), (40, 20, 16, 12), (4, 16, 8, 4), (0, 26, 16, 6)):
            part(body, *box, 2.9)
        for box in ((16, 27, 24, 5), (4, 16, 8, 4), (0, 20, 16, 12)):
            part(legs, *box, 2.6)
        if name == "sharkskin":
            # A pale belly, and gills.
            for y in range(20, 32):
                wide = 3 if y > 22 else 2
                dots(body, 4, *((x, y) for x in range(24 - wide, 24 + wide)))
            for y in range(22, 27, 2):
                dots(body, 0, (20, y), (27, y), (18, y), (17, y), (29, y), (30, y))
            dots(legs, 4, *((x, y) for x in range(22, 26) for y in range(27, 32)))
        dots(body, 0, *((x, 29) for x in range(40, 56)), *((x, 26) for x in range(16)))
        save(body, f"entity/equipment/humanoid/{name}")
        save(legs, f"entity/equipment/humanoid_leggings/{name}")


# From the outline to the highlight.
METALS = {"copper": [(84, 38, 28), (128, 60, 42), (178, 94, 66), (216, 130, 98), (250, 182, 146)],
          "iron": [(58, 58, 62), (104, 104, 110), (152, 152, 156), (198, 198, 200), (238, 238, 238)],
          "diamond": [(10, 68, 74), (20, 118, 122), (38, 176, 174), (92, 224, 212), (188, 252, 242)],
          "netherite": [(22, 18, 20), (44, 38, 42), (70, 62, 66), (98, 88, 92), (134, 122, 124)]}
CANVAS = [(74, 60, 42), (112, 92, 62), (148, 124, 86), (176, 152, 110)]
LEAD = [(38, 42, 50), (60, 66, 76), (84, 92, 104), (116, 124, 136)]
WINDOW = [(14, 34, 44), (26, 66, 80), (54, 116, 132), (196, 236, 238)]


def suits():
    """The metal suits. Every metal has the same shapes in its own colors. What stands out from the body is in scripts/gear.py."""
    COLORS.update({"m": (44, 52, 62, 255), "t": (82, 96, 108, 255), "S": (116, 132, 144, 255), "T": (66, 78, 90, 255)})
    sprite("shark_skin", [
        "................", ".........mmm....", "......mmmtSSm...", "....mmttSSSTm...", "...mtSSSTSStm...", "...mtSTSSSSStm..",
        "....mtSSSTSSSm..", "....mtSSSSSSTtm.", "...mtSTSSTSSStm.", "..mtSSSSSSSStm..", "..mtSSTSSttmm...", "...mtSSStmm.....",
        "....mttmm.......", ".....mm.........", "................", "................"])
    for metal, shades in METALS.items():
        letters = dict(zip("12345", shades)) | dict(zip("abcd", CANVAS)) | dict(zip("efgh", LEAD)) | dict(zip("wxyz", WINDOW))
        COLORS.update({letter: (*color, 255) for letter, color in letters.items()})
        sprite(f"{metal}_diving_helmet", [
            "................", "......1111......", "....11455411....", "...1344444431...", "..134311113431..", "..14311xy11341..",
            ".114311zyx1341..", ".1x141zyxxw141..", ".1y141yxxww141..", ".1131y1xww13411.", "..13311ww113311.", "..12331111332211",
            "...122333322 1..".replace(" ", "2"), "..1345343454431.", "..1222222222221.", "...11111111111.."])
        sprite(f"{metal}_diving_suit", [
            "................", "..1111....1111..", ".134431111344 31.".replace(" ", ""), ".14443133134431.", ".13331444413331.", ".12221434412221.",
            ".abcb134441bcba.", ".abc.134431.cba.", ".acb.144441.bca.", ".132.134331.231.", ".121.144431.121.", "..1..133331..1..",
            ".....effffe.....", ".....abccba.....", ".....aaaaaa.....", "................"])
        sprite(f"{metal}_diving_leggings", [
            "................", "...1111111111...", "...1eg1441ge1...", "...1ef1331fe1...", "...abccccccba...", "...abcdccdcba...",
            "...abcbaabcba...", "...abca..acba...", "...1341..1431...", "...1441..1441...", "...1231..1321...", "...abca..acba...",
            "...abca..acba...", "...1221..1221...", "................", "................"])
        sprite(f"{metal}_diving_boots", [
            "................", "................", "................", "...abca..acba...", "...abca..acba...", "...1221..1221...",
            "...1341..1431...", "...1331..1331...", "..11331..13311..", ".134431..134431.", ".144331..133441.", ".133221..122331.",
            ".efffge..egfffe.", ".eeeeee..eeeeee.", "................", "................"])
        suit_layers(metal, shades)


def suit_layers(metal, shades):
    rng = random.Random(7)

    def fill(image, x, y, w, h, colors, bright=None):
        """Lighter toward the top and with a dark edge, like a plate. Or cloth, with folds."""
        for px in range(x, x + w):
            for py in range(y, y + h):
                if bright is None:
                    tone = 1 + (rng.random() < 0.55) + ((px + py // 3) % 5 == 0)
                    tone = min(tone, len(colors) - 1)
                else:
                    tone = bright - (py - y) * 2 // max(h, 1) + (rng.random() < 0.12)
                    if py == y + h - 1:
                        tone = 1
                image.putpixel((px, py), (*colors[max(0, min(len(colors) - 1, tone))], 255))

    def dot(image, *spots, color):
        for spot in spots:
            image.putpixel(spot, (*color, 255))

    body = Image.new("RGBA", (64, 32))
    # Body: a breastplate to the belly, cloth below it, and a belt of lead.
    fill(body, 20, 16, 16, 4, shades, 3)
    fill(body, 16, 20, 24, 8, shades, 4)
    fill(body, 16, 28, 24, 4, CANVAS)
    fill(body, 16, 29, 24, 2, LEAD, 2)
    for x in (20, 27):
        dot(body, (x, 21), (x, 24), (x, 27), color=shades[0])
    dot(body, (23, 20), (24, 20), (23, 27), (24, 27), (22, 30), (25, 30), color=shades[0])
    dot(body, (23, 30), (24, 30), color=shades[4])
    # Arms: shoulders, cloth, and cuffs over gloves.
    fill(body, 44, 16, 4, 4, shades, 4)
    fill(body, 48, 16, 4, 4, LEAD, 1)
    fill(body, 40, 20, 16, 12, CANVAS)
    fill(body, 40, 20, 16, 4, shades, 4)
    fill(body, 40, 28, 16, 2, shades, 3)
    fill(body, 40, 30, 16, 2, LEAD, 1)
    for x in range(41, 56, 4):
        dot(body, (x, 22), color=shades[0])
    save(body, f"entity/equipment/humanoid/{metal}_diving_suit")

    legs = Image.new("RGBA", (64, 32))
    fill(legs, 16, 27, 24, 5, CANVAS)
    fill(legs, 4, 16, 8, 4, CANVAS)
    fill(legs, 0, 20, 16, 12, CANVAS)
    fill(legs, 4, 23, 4, 4, shades, 4)
    dot(legs, (4, 23), (7, 23), (4, 26), (7, 26), color=shades[1])
    for x in range(0, 16):
        if not 4 <= x < 8:
            dot(legs, (x, 25), color=LEAD[1])
    save(legs, f"entity/equipment/humanoid_leggings/{metal}_diving_suit")


def cracks():
    """Over the whole screen, as if the window of the helmet had been hit in two corners."""
    w, h = 480, 270
    rng = random.Random(11)
    image = Image.new("RGBA", (w, h))

    def line(x, y, angle, length, strong):
        while length > 0 and strong > 0.15:
            angle += rng.uniform(-0.35, 0.35)
            for _ in range(rng.randint(6, 16)):
                x, y, length = x + math.cos(angle), y + math.sin(angle), length - 1
                if 0 <= x < w - 1 and 0 <= y < h - 1:
                    image.putpixel((int(x), int(y)), (222, 244, 248, int(215 * strong)))
                    if image.getpixel((int(x) + 1, int(y) + 1))[3] == 0:
                        image.putpixel((int(x) + 1, int(y) + 1), (6, 22, 32, int(130 * strong)))
            if rng.random() < 0.4:
                line(x, y, angle + rng.choice((-1, 1)) * rng.uniform(0.5, 1.1), length * 0.5, strong * 0.75)
            strong *= 0.95

    for x, y, count, long in ((70, 52, 9, 110), (420, 215, 7, 90)):
        for n in range(count):
            line(x, y, n / count * 2 * math.pi + rng.uniform(-0.2, 0.2), rng.uniform(0.5, 1) * long, 1)
    save(image, "misc/cracks")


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
    better_items()
    better_sets()
    suits()
    portal()
    pressure()
    cracks()
