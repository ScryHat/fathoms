#!/usr/bin/env python3
"""The parts of the gear that stand out from the body: helmets, air bottles, boots, flippers. Needs Pillow. Run it after a change:
python3 scripts/gear.py

Like scripts/creatures.py, this writes the shape as Java (client/<Name>Shape.java) and paints the texture to fit. Every bone is fixed to
the part of the body that it is named after, and positions count from where that part turns. The flat rest is in scripts/draw.py.
"""
import creatures
from creatures import Bone, Box, noise, pack, paint
from draw import LEAD, METALS, WINDOW

creatures.JAVA = creatures.ROOT / "java/com/scryhat/fathoms/client"
TEXTURES = creatures.TEXTURES / "gear"


def mirrored(name, *boxes):
    """For both sides, as given for the right one. Both use the same place on the texture."""
    for side in ("right", "left"):
        yield Bone(f"{side}_{name}", (0, 0, 0), (0, 0, 0), [
            Box(part, x if side == "right" else -x - w, y, z, w, h, d) for part, x, y, z, w, h, d in boxes])


def metal_suit():
    return Bone("gear", (0, 0, 0), (0, 0, 0), [], [
        Bone("head", (0, 0, 0), (0, 0, 0), [
            Box("bulb", -5, -9, -5, 10, 10, 10), Box("bulb_wide", -6, -8, -4, 12, 8, 8), Box("bulb_long", -4, -8, -6, 8, 8, 12),
            Box("bulb_top", -4, -10, -4, 8, 1, 8), Box("window", -3, -7, -7, 6, 6, 1), Box("side_window", 6, -6, -2, 1, 4, 4),
            Box("side_window", -7, -6, -2, 1, 4, 4), Box("valve", -1, -12, -1, 2, 2, 2)]),
        Bone("body", (0, 0, 0), (0, 0, 0), [
            Box("collar", -5.5, -1.2, -4.5, 11, 2, 9), Box("bottle", -4, 1, 3, 3, 9, 3), Box("bottle", 1, 1, 3, 3, 9, 3),
            Box("clamp", -4.5, 4, 2.6, 9, 1, 4), Box("weight", -2, 3, -4, 4, 5, 1)]),
        *mirrored("arm", ("shoulder", -5, -4, -3.5, 6, 5, 7), ("cuff", -4.5, 7, -3.5, 7, 2, 7)),
        *mirrored("leg", ("knee", -2, 4, -4, 4, 4, 2)),
        *mirrored("foot", ("boot", -4.1, 8, -6, 6, 4, 9), ("boot_cuff", -4.1, 6, -3.5, 6, 2, 7))])


# What is made of diamond on an iron suit with diamond plates.
PLATES = ("window", "side_window", "collar", "shoulder", "knee", "cuff", "boot_cuff", "valve")


def paint_metal(metal, plates):
    def painter(name, face, pixel, local, at):
        shades = plates if name in PLATES else metal
        i, j, w, h = pixel
        edge = i in (0, w - 1) or j in (0, h - 1)
        corner = i in (0, w - 1) and j in (0, h - 1)
        if name in ("window", "side_window") and face == {"window": "front"}.get(name, face if face in ("left", "right") else None):
            if edge:
                return shades[2] if corner else shades[4] if (i + j) % 2 else shades[3]
            # Dark glass with a glint.
            return WINDOW[3] if (i, j) in ((1, 2), (2, 1)) and w == 6 or (i, j) == (1, 1) else WINDOW[2] if i + j <= 4 else WINDOW[1] if i + j <= 6 else WINDOW[0]
        if name in ("bottle", "weight"):
            colors = LEAD
            if name == "bottle" and face not in ("top", "bottom"):
                if j in (1, h - 2):
                    return shades[3 if i == 1 else 1]
                return colors[3 if i == 1 and j > 0 else 1 if j else 2]
            return colors[0] if edge and face == "front" and corner else colors[3 if j == 0 else 2 if j < h - 1 else 1]
        if name == "boot" and (face == "bottom" or face != "top" and j >= h - 2):
            return LEAD[2 if j == h - 2 and face != "bottom" else 0 if j == h - 1 else 1]
        if name == "collar" and face in ("front", "back", "left", "right"):
            return shades[0] if j == 0 and i % 3 == 1 else shades[3 if j == 0 else 1]
        # Rounder than it is: lighter toward the top and the left, with dark seams.
        light = {"top": 3.7, "bottom": 0.8}.get(face, 3.5 - 1.3 * j / max(h - 1, 1) - (0.3 if face in ("left", "back") else 0))
        light += 0.9 * (noise(at, 2.2, name) - 0.5)
        if face not in ("top", "bottom") and h > 3 and edge:
            light -= 0.7
        if name in ("shoulder", "knee") and face != "bottom" and corner or name == "bulb_wide" and face in ("left", "right") and (i, j) in ((1, 1), (w - 2, 1)):
            return shades[0]
        return shades[max(0 if face == "bottom" else 1, min(4, round(light)))]
    return painter


KELP = [(20, 38, 24), (33, 66, 38), (52, 98, 50), (84, 138, 66), (128, 178, 88)]
LEATHER = [(74, 46, 26), (122, 80, 46)]
BRASS = [(104, 76, 30), (158, 120, 50), (206, 164, 74), (240, 212, 130)]


def kelp_set():
    return Bone("gear", (0, 0, 0), (0, 0, 0), [], [
        Bone("head", (0, 0, 0), (0, 0, 0), [
            Box("mask", -4, -6, -7, 8, 5, 2), Box("snorkel", 5, -12, -3, 1, 10, 1), Box("mouthpiece", 1, -2, -6, 5, 1, 3)]),
        Bone("body", (0, 0, 0), (0, 0, 0), [
            Box("tank", -2, 1, 3, 4, 9, 4), Box("tank_valve", -1, -1, 4, 2, 2, 2)]),
        Bone("right_foot", (0, 0, 0), (0, 0.15, 0), [Box("flipper", -3.1, 11, -12, 6, 1, 10)]),
        Bone("left_foot", (0, 0, 0), (0, -0.15, 0), [Box("flipper", -2.9, 11, -12, 6, 1, 10)])])


def paint_kelp(name, face, pixel, local, at):
    i, j, w, h = pixel
    edge = i in (0, w - 1) or j in (0, h - 1)
    if name == "mask":
        if face != "front":
            return BRASS[2 if face == "top" else 1]
        if edge or j == h - 2 and i in (3, 4):
            return BRASS[3 if j == 0 else 2 if j < h - 1 else 1]
        return WINDOW[3] if i + j in (3, 4) and i < 3 else WINDOW[2] if i + j < 7 else WINDOW[1]
    if name in ("snorkel", "mouthpiece"):
        return BRASS[2] if name == "snorkel" and j == 0 or name == "mouthpiece" and face == "front" and i == w - 1 else LEATHER[(i + j) % 3 == 0]
    if name == "tank_valve":
        return BRASS[3 if face == "top" else 2 if (i + j) % 2 else 1]
    if name == "tank":
        if face in ("top", "bottom"):
            return BRASS[0 if edge else 2]
        if j in (0, h - 1):
            return BRASS[2 if i in (1, 2) else 1]
        if j in (2, h - 3):
            return LEATHER[i in (1, 2)]
        return KELP[1 if i in (0, w - 1) else 3 if (i + j) % 3 == 0 else 2]
    # Flippers: ribs, and a wavy edge in front.
    if face in ("top", "bottom"):
        front = h - 1 - j if face == "top" else j
        tip = min(j, h - 1 - j) == 0 and local[2] < -11
        if tip and i % 2:
            return KELP[4]
        return KELP[3 if i in (1, 4) else 1 if i in (0, 5) else 2]
    return KELP[1]


def write(name, root, painter, palette, what, *textures, size=64):
    pack(root, size, size)
    creatures.java(name, root, size, size, what)
    file = creatures.JAVA / f"{name}Shape.java"
    file.write_text(file.read_text().replace("package com.scryhat.fathoms.creature.client;", "package com.scryhat.fathoms.client;")
                    .replace("scripts/creatures.py", "scripts/gear.py"))
    TEXTURES.mkdir(parents=True, exist_ok=True)
    for texture, paints, colors in textures or [(name.lower(), painter, palette)]:
        skin, _ = paint(root, size, size, paints, colors)
        skin.save(TEXTURES / f"{texture}.png", optimize=True)


if __name__ == "__main__":
    write("MetalSuit", metal_suit(), None, None, "metal diving suits",
          *((f"{metal}_diving_suit", paint_metal(METALS["iron"] if metal == "diamond" else shades, shades), shades + METALS["iron"] * (metal == "diamond") + LEAD + WINDOW) for metal, shades in METALS.items()), size=128)
    write("Kelp", kelp_set(), None, None, "Kelp set", ("kelp", paint_kelp, KELP + LEATHER + BRASS + WINDOW))
