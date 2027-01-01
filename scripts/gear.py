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
            Box("helmet", -5.5, -9.5, -5.5, 11, 10, 11), Box("window", -3.5, -8, -6.5, 7, 7, 1), Box("hatch", -2, -10.5, -2, 4, 1, 4)]),
        Bone("body", (0, 0, 0), (0, 0, 0), [
            Box("collar", -6, -1, -5, 12, 2, 10), Box("bottle", -4, 1, 3, 3, 9, 3), Box("bottle", 1, 1, 3, 3, 9, 3),
            Box("clamp", -4.5, 4, 2.6, 9, 1, 4), Box("weight", -2, 3, -4, 4, 5, 1)]),
        *mirrored("arm", ("shoulder", -5, -4, -3.5, 6, 5, 7), ("cuff", -4.5, 7, -3.5, 7, 2, 7)),
        *mirrored("leg", ("knee", -2, 2, -3, 4, 4, 1)),
        *mirrored("foot", ("boot", -4.1, 8, -6, 6, 4, 9), ("boot_cuff", -4.1, 6, -3.5, 6, 2, 7))])


# What is made of diamond on an iron suit with diamond plates.
PLATES = ("window", "collar", "shoulder", "knee", "cuff", "boot_cuff", "hatch")


def pane(shades, i, j, w, h):
    """A round window: its corners belong to the metal around it."""
    if i in (0, w - 1) and j in (0, h - 1):
        return shades[2]
    if i in (0, w - 1) or j in (0, h - 1):
        return shades[4 if j == 0 or i == 0 else 3]
    # Dark glass with a glint.
    return WINDOW[3] if i + j == 3 and w > 5 or (i, j) == (1, 1) else WINDOW[2] if i + j <= w - 2 else WINDOW[1] if i + j <= w + 1 else WINDOW[0]


def paint_metal(metal, plates):
    def painter(name, face, pixel, local, at):
        shades = plates if name in PLATES else metal
        i, j, w, h = pixel
        edge = i in (0, w - 1) or j in (0, h - 1)
        corner = i in (0, w - 1) and j in (0, h - 1)
        if name == "window":
            if face != "front":
                return shades[2 if face == "top" else 1]
            return pane(shades, i, j, w, h)
        if name == "helmet" and face in ("left", "right") and 3 <= i <= 7 and 2 <= j <= 6:
            # A smaller window on each side, only painted on.
            return pane(plates, i - 3, j - 2, 5, 5)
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
        if name in ("shoulder", "knee") and face in ("front", "back", "left", "right") and j == 0 and i in (0, w - 1):
            return shades[0]
        if name == "helmet" and face not in ("top", "bottom") and (j == h - 2 or face == "back" and j == 3):
            # Seams with rivets.
            return shades[0] if i % 3 == 1 else shades[1]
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


# ---------------------------------------------------------------- the better swimming sets

SHARK = [(34, 42, 52), (54, 66, 78), (78, 92, 106), (106, 122, 136), (140, 156, 166), (206, 214, 214)]
GLASS = [(8, 12, 18), (20, 30, 42), (48, 70, 88), (150, 190, 204)]
DEEP = [(8, 10, 20), (16, 20, 36), (26, 32, 56), (40, 50, 82), (62, 76, 112)]
GLOW = [(18, 110, 112), (52, 196, 180), (168, 255, 226)]
SCALE = [(6, 6, 10), (16, 15, 22), (28, 26, 38), (44, 41, 58), (68, 64, 84)]
LIGHTS = [(70, 52, 150), (132, 112, 236), (216, 208, 255)]
BONE_WHITE = [(120, 114, 104), (176, 168, 150), (216, 210, 192)]


def sharkskin_set():
    return Bone("gear", (0, 0, 0), (0, 0, 0), [], [
        Bone("head", (0, 0, 0), (0, 0, 0), [Box("mask", -4, -6, -6, 8, 4, 1), Box("snout", -5, -9, -6, 10, 3, 2)]),
        Bone("body", (0, 0, 0), (0, 0, 0), [Box("tank", -2, 0, 3, 4, 9, 3)], [
            Bone("fin", (0, 2, 4), (-0.65, 0, 0), [Box("fin", -0.5, 0, 0, 1, 4, 7)])]),
        *mirrored("arm", ("arm_fin", -4.5, 4, 2, 0, 5, 4)),
        Bone("right_foot", (0, 0, 0), (0, 0.15, 0), [Box("flipper", -3.6, 11, -13, 7, 1, 11)]),
        Bone("left_foot", (0, 0, 0), (0, -0.15, 0), [Box("flipper", -3.4, 11, -13, 7, 1, 11)])])


def paint_sharkskin(name, face, pixel, local, at):
    i, j, w, h = pixel
    edge = i in (0, w - 1) or j in (0, h - 1)
    if name == "mask":
        return GLASS[0] if face != "front" or edge else GLASS[3] if (i, j) in ((1, 1), (2, 1)) else GLASS[2] if i + j < 5 else GLASS[1]
    if name == "flipper" and face in ("top", "bottom"):
        out = round(-local[2] - 2.5)
        # Forked like a tail.
        if out > 7 and abs(i - 3) < out - 7:
            return None
        return SHARK[1 if i in (0, 6) or out > 7 else 3 if i == 3 else 2]
    if name == "flipper":
        return None if face == "front" else SHARK[1]
    if name == "fin":
        out = local[2]
        if face in ("left", "right"):
            return SHARK[1 if out > 5 or j == 0 else 2 if out > 3 or j == h - 1 else 3]
        return SHARK[1]
    if name == "arm_fin":
        out = i if face == "left" else w - 1 - i
        return None if j < out else SHARK[1 if j == out else 2]
    shade = {"top": 3, "bottom": 1}.get(face, 3 - 2 * j / max(h - 1, 1)) + 0.8 * (noise(at, 2, name) - 0.5)
    if name == "tank" and face == "back" and i in (1, 2) and j in (3, 5, 7):
        return SHARK[0]
    return SHARK[max(1, min(4, round(shade)))]


def deepglow_set():
    return Bone("gear", (0, 0, 0), (0, 0, 0), [], [
        Bone("head", (0, 0, 0), (0, 0, 0), [Box("mask", -4, -7, -7, 8, 6, 2), Box("lamp", -5.6, -6, -3, 1, 3, 3), Box("lamp", 4.6, -6, -3, 1, 3, 3)], [
            Bone("stalk", (0, -9, -1), (0.5, 0, 0), [Box("stalk", -0.5, -6, -0.5, 1, 6, 1)], [
                Bone("lure", (0, -6, 0), (0, 0, 0), [Box("lure", -1, -1.5, -1, 2, 2, 2)])])]),
        Bone("body", (0, 0, 0), (0, 0, 0), [
            Box("front", -5, -1, -3.06, 10, 14, 0), Box("pod", -4.5, 1, 3, 4, 8, 3), Box("pod", 0.5, 1, 3, 4, 8, 3)]),
        *mirrored("arm", ("arm_line", -4.06, -3, -3, 0, 14, 6)),
        *mirrored("leg", ("leg_line", -2.56, -0, -2, 0, 9, 4)),
        Bone("right_foot", (0, 0, 0), (0, 0.15, 0), [Box("flipper", -3.6, 11, -13, 7, 1, 11)]),
        Bone("left_foot", (0, 0, 0), (0, -0.15, 0), [Box("flipper", -3.4, 11, -13, 7, 1, 11)])])


def lit(colors, n):
    """A color that also glows."""
    return colors[n], colors[n]


def paint_deepglow(name, face, pixel, local, at):
    i, j, w, h = pixel
    edge = i in (0, w - 1) or j in (0, h - 1)
    if name == "lure":
        return lit(GLOW, 2 if (i + j) % 2 == 0 else 1)
    if name == "stalk":
        return DEEP[3]
    if name == "mask":
        if face != "front":
            return DEEP[2]
        if edge:
            return DEEP[1]
        ring = i in (1, w - 2) or j in (1, h - 2)
        return lit(GLOW, 1) if ring and not (i in (1, w - 2) and j in (1, h - 2)) else DEEP[1] if ring else GLASS[3] if (i, j) == (2, 2) else GLASS[1]
    if name == "lamp":
        return lit(GLOW, 2) if face in ("left", "right") and (i, j) == (1, 1) else DEEP[3]
    if name == "front":
        # Thin lines that run down and out, like the nerves of a leaf.
        x = min(i, w - 1 - i)
        line = x == 4 and 3 <= j <= 11 and j % 4 != 1 or (x + j // 2) in (6,) and x < 4 and 4 <= j
        return lit(GLOW, 1 if x != 4 else 2) if line and face in ("front", "back") else None
    if name in ("arm_line", "leg_line"):
        line = i == w // 2 and j % 4 != 3 and 2 <= j < h - 2 or i == w // 2 - 1 and j % 8 == 3
        return lit(GLOW, 1) if line else None
    if name == "pod":
        if face == "back" and i in (1, 2) and 2 <= j <= 5:
            return lit(GLOW, 2 if 3 <= j <= 4 and i == 1 else 1)
        return DEEP[1 if edge else 3 if j < 3 else 2]
    if name == "flipper":
        if face not in ("top", "bottom"):
            return DEEP[1]
        out = round(-local[2] - 2.5)
        if out == 10 and i % 2:
            return None
        return lit(GLOW, 1) if out >= 9 and i % 2 == 0 or i == 3 and 2 < out < 8 and out % 2 else DEEP[1 if i in (0, 6) else 3 if i % 2 else 2]
    return DEEP[2]


def abyssal_set():
    return Bone("gear", (0, 0, 0), (0, 0, 0), [], [
        Bone("head", (0, 0, 0), (0, 0, 0), [
            Box("brow", -5.5, -9.5, -7, 11, 4, 4), Box("mask", -4, -5.5, -6, 8, 4, 1), Box("fangs", -4.5, -2, -6.5, 9, 3, 2)], [
            Bone("right_horn", (-4, -8, -1), (-0.9, -0.25, 0), [Box("horn", -1, -1, 0, 2, 2, 7)]),
            Bone("left_horn", (4, -8, -1), (-0.9, 0.25, 0), [Box("horn", -1, -1, 0, 2, 2, 7)])]),
        Bone("body", (0, 0, 0), (0, 0, 0), [Box("spine", -2.5, -1, 3, 5, 12, 3), Box("chest", -5, -1, -3.06, 10, 14, 0)], [
            Bone(f"spike_{n}", (0, 1 + n * 4, 5.5), (-0.5, 0, 0), [Box("spike", -0.5, 0, 0, 1, 2, 5)]) for n in range(3)]),
        *mirrored("arm", ("shoulder", -5.5, -4.5, -3.5, 5, 4, 7), ("shoulder_low", -5, -0.5, -3.5, 2, 3, 7), ("arm_lights", -4.06, 1, -3, 0, 9, 6)),
        *mirrored("leg", ("knee", -2, 3.5, -4, 4, 4, 2)),
        Bone("right_foot", (0, 0, 0), (0, 0.15, 0), [Box("flipper", -4.1, 11, -14, 8, 1, 12)]),
        Bone("left_foot", (0, 0, 0), (0, -0.15, 0), [Box("flipper", -3.9, 11, -14, 8, 1, 12)])])


def paint_abyssal(name, face, pixel, local, at):
    i, j, w, h = pixel
    edge = i in (0, w - 1) or j in (0, h - 1)
    # Rows of scales: each is light on top and dark below.
    row = j % 3
    shift = (i + (j // 3) * 2) % 4
    scale = SCALE[3 if row == 0 and shift in (1, 2) else 1 if row == 2 or shift == 0 else 2]
    if name == "fangs":
        if face not in ("front", "left", "right"):
            return None
        place = (i + (face != "front")) % 3
        return None if place == 2 or place == 1 and j > 0 else BONE_WHITE[2 - j]
    if name == "horn":
        return BONE_WHITE[0] if face == "back" or face in ("left", "right") and (i if face == "right" else w - 1 - i) > 4 else SCALE[3 if face == "top" else 2]
    if name == "mask":
        if face != "front" or edge:
            return SCALE[1]
        return lit(LIGHTS, 2 if i in (2, 5) else 1) if j == 1 and i in (1, 2, 5, 6) else GLASS[1]
    if name == "chest":
        x = min(i, w - 1 - i)
        return lit(LIGHTS, 2 if j % 4 == 2 else 1) if face in ("front", "back") and x == 3 - (j > 7) and j % 2 == 0 and 3 <= j < 12 else None
    if name == "arm_lights":
        return lit(LIGHTS, 2 if j % 4 == 1 else 1) if i == w // 2 and j % 2 else None
    if name == "spine" and face == "back" and i in (0, 4) and j % 2:
        return lit(LIGHTS, 2 if j % 4 == 1 else 1)
    if name == "brow" and face == "front" and j == 2 and i in (1, 3, 7, 9):
        return lit(LIGHTS, 1)
    if name == "spike":
        return BONE_WHITE[1 if face == "top" else 0] if local[2] > 3 else SCALE[4 if face == "top" else 3]
    if name == "flipper":
        if face not in ("top", "bottom"):
            return SCALE[1]
        out = round(-local[2] - 2.5)
        # Claws in front.
        if out > 8 and i % 3 == 2:
            return None
        if out == 11:
            return BONE_WHITE[1] if i % 3 == 0 else None
        return lit(LIGHTS, 1) if i in (1, 6) and out in (3, 5, 7) else scale
    if face == "top":
        return SCALE[4 if edge else 3]
    return SCALE[1] if face == "bottom" else scale


def write(name, root, painter, palette, what, *textures, size=64):
    pack(root, size, size)
    creatures.java(name, root, size, size, what)
    file = creatures.JAVA / f"{name}Shape.java"
    file.write_text(file.read_text().replace("package com.scryhat.fathoms.creature.client;", "package com.scryhat.fathoms.client;")
                    .replace("scripts/creatures.py", "scripts/gear.py"))
    TEXTURES.mkdir(parents=True, exist_ok=True)
    for texture, paints, colors in textures or [(name.lower(), painter, palette)]:
        skin, glow = paint(root, size, size, paints, colors)
        skin.save(TEXTURES / f"{texture}.png", optimize=True)
        if glow.getbbox():
            glow.save(TEXTURES / f"{texture}_glow.png", optimize=True)


if __name__ == "__main__":
    write("MetalSuit", metal_suit(), None, None, "metal diving suits",
          *((f"{metal}_diving_suit", paint_metal(METALS["iron"] if metal == "diamond" else shades, shades), shades + METALS["iron"] * (metal == "diamond") + LEAD + WINDOW) for metal, shades in METALS.items()), size=128)
    write("Kelp", kelp_set(), None, None, "Kelp set", ("kelp", paint_kelp, KELP + LEATHER + BRASS + WINDOW))
    write("Sharkskin", sharkskin_set(), None, None, "Sharkskin set", ("sharkskin", paint_sharkskin, SHARK + GLASS))
    write("Deepglow", deepglow_set(), None, None, "Deepglow set", ("deepglow", paint_deepglow, DEEP + GLOW + GLASS))
    write("Abyssal", abyssal_set(), None, None, "Abyssal set", ("abyssal", paint_abyssal, SCALE + LIGHTS + BONE_WHITE + GLASS))
