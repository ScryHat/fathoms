#!/usr/bin/env python3
"""The shapes and textures of the creatures. Needs Pillow. Run it after a change: python3 scripts/creatures.py

Each creature is a tree of bones with boxes, in pixels: x to its left, y down, z to its back, 16 pixels to a block. This writes
the shape as Java (creature/client/<Name>Shape.java) and paints the texture to fit, so both always belong together.
The style follows https://blockbench.net/wiki/guides/minecraft-style-guide/: few boxes, one pixel per unit, slanted parts are one turned
box instead of steps, thin outlines are planes with clear pixels, and every texture keeps to a small palette.
With "preview <folder>" it also draws what they look like, without the game.
"""
import functools
import math
import random
import sys
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent / "common/src/main"
JAVA = ROOT / "java/com/scryhat/fathoms/creature/client"
TEXTURES = ROOT / "resources/assets/scryhatfathoms/textures/entity"


class Box:
    def __init__(self, name, x, y, z, w, h, d):
        self.name, self.low, self.size = name, (x, y, z), (w, h, d)
        self.uv = None

    def faces(self):
        """Name, place on the texture and the corners for its top right, top left, bottom left and bottom right, as the game has it."""
        (x, y, z), (w, h, d), (u, v) = self.low, self.size, self.uv
        X, Y, Z = x + w, y + h, z + d
        t0, t1, t2, t3 = (x, y, z), (X, y, z), (X, Y, z), (x, Y, z)
        l0, l1, l2, l3 = (x, y, Z), (X, y, Z), (X, Y, Z), (x, Y, Z)
        yield "top", (u + d, v, w, d), (l1, l0, t0, t1)
        yield "bottom", (u + d + w, v, w, d), (l2, l3, t3, t2)
        yield "right", (u, v + d, d, h), (t0, l0, l3, t3)
        yield "front", (u + d, v + d, w, h), (t1, t0, t3, t2)
        yield "left", (u + d + w, v + d, d, h), (l1, t1, t2, l2)
        yield "back", (u + d + w + d, v + d, w, h), (l0, l1, l2, l3)


class Bone:
    def __init__(self, name, at, turn=(0, 0, 0), boxes=(), children=()):
        self.name, self.at, self.turn, self.boxes, self.children = name, at, turn, list(boxes), list(children)

    def all(self):
        yield self
        for child in self.children:
            yield from child.all()


def lerp(a, b, t):
    return tuple(p + (q - p) * t for p, q in zip(a, b))


def rotation(turn):
    """Around x first, then y, then z, like the game."""
    (a, b), (c, d), (e, f) = ((math.cos(t), math.sin(t)) for t in turn)
    return ((e * c, e * d * b - f * a, e * d * a + f * b), (f * c, f * d * b + e * a, f * d * a - e * b), (-d, c * b, c * a))


def place(frame, p):
    (m, at) = frame
    return tuple(sum(m[i][k] * p[k] for k in range(3)) + at[i] for i in range(3))


def frames(bone, parent=(((1, 0, 0), (0, 1, 0), (0, 0, 1)), (0, 0, 0)), pose=None):
    turn = bone.turn if pose is None else tuple(a + b for a, b in zip(bone.turn, pose.get(bone.name, (0, 0, 0))))
    r = rotation(turn)
    m = tuple(tuple(sum(parent[0][i][k] * r[k][j] for k in range(3)) for j in range(3)) for i in range(3))
    frame = (m, place(parent, bone.at))
    yield bone, frame
    for child in bone.children:
        yield from frames(child, frame, pose)


def pack(root, width, height):
    """Gives every box a place on the texture. Boxes with the same name share one."""
    boxes = {}
    for bone in root.all():
        for box in bone.boxes:
            boxes.setdefault(box.name, []).append(box)
    x = y = row = 0
    for same in sorted(boxes.values(), key=lambda b: -(b[0].size[1] + b[0].size[2])):
        w, h, d = same[0].size
        across, down = 2 * (w + d), h + d
        if x + across > width:
            x, y, row = 0, y + row, 0
        assert y + down <= height, f"The texture is too small: {same[0].name} at {y + down}"
        for box in same:
            assert box.size == same[0].size
            box.uv = (x, y)
        x, row = x + across, max(row, down)


@functools.lru_cache(maxsize=None)
def random_at(*corner):
    return random.Random(str(corner)).random()


def noise(p, scale, seed=0):
    """Smooth from 0 to 1."""
    q = [c / scale for c in p]
    base = [math.floor(c) for c in q]
    f = [(c - b) ** 2 * (3 - 2 * (c - b)) for c, b in zip(q, base)]
    total = 0
    for i in range(8):
        corner = [(i >> k) & 1 for k in range(3)]
        weight = math.prod(f[k] if corner[k] else 1 - f[k] for k in range(3))
        total += weight * random_at(seed, *(base[k] + corner[k] for k in range(3)))
    return total


def mix(a, b, t):
    t = min(1, max(0, t))
    return tuple(round(p + (q - p) * t) for p, q in zip(a, b))


def nearest(color, palette):
    return min(palette, key=lambda other: sum((a - b) ** 2 for a, b in zip(color, other)))


def paint(root, width, height, painter, palette):
    """The painter gets the box, the face, where the pixel is on it and on the resting creature, and returns a color or None."""
    skin, glow = Image.new("RGBA", (width, height)), Image.new("RGBA", (width, height))
    done = set()
    for bone, frame in frames(root):
        for box in bone.boxes:
            if box.name in done:
                continue
            done.add(box.name)
            for face, (u, v, w, h), (tr, tl, bl, br) in box.faces():
                for i in range(w):
                    for j in range(h):
                        s, t = (i + 0.5) / w, (j + 0.5) / h
                        local = lerp(lerp(tl, tr, s), lerp(bl, br, s), t)
                        color = painter(box.name, face, (i, j, w, h), local, place(frame, local))
                        if color is None:
                            continue
                        color, light = color if isinstance(color[0], tuple) else (color, None)
                        skin.putpixel((u + i, v + j), (*nearest(color, palette), 255))
                        if light:
                            glow.putpixel((u + i, v + j), (*light, 255))
    return skin, glow


# ---------------------------------------------------------------- sharks

class Shark:
    """All sharks have the same bones, so they share their animations. Sizes are width, height and length in pixels."""

    def __init__(self, y, trunk, skull, snout, jaw, tail, end, dorsal, fin, flukes, thick, slope=0.2, belly=None, nose=None, teeth=0,
                 brow=False, small=4, eye=(3, 2, 2), line=1.5, colors=(), back=(), pale=(), pattern=None):
        self.__dict__.update({name: value for name, value in locals().items() if name != "self"})

    def shape(self):
        (w, h, l), (hw, hh, hl), (sw, sh, sl) = self.trunk, self.skull, self.snout
        (tw, th, tl), (ew, eh, el), thick, small = self.tail, self.end, self.thick, self.small
        top, front = -((h + 1) // 2), -round(l * 0.55)
        bottom, head_top = top + h, top + 1
        up, low = self.flukes

        def pectoral(side, name):
            long, deep = self.fin
            return Bone(name, (side * (w / 2 - 1), bottom - 1, round(front * 0.5)), (0, side * -0.6, side * 0.4), [
                Box("fin", 0 if side > 0 else -long, -1, 0, long, max(1, thick - 1), deep)])

        def pelvic(side, name):
            return Bone(name, (side * (tw / 2 - small / 2), top + 2 + th - 1, tl // 3), (0, side * -0.5, side * 0.7), [
                Box("pelvic", 0 if side > 0 else -small - 1, 0, 0, small + 1, max(1, thick - 1), small + 1)])

        def brow(side, name):
            return Bone(name, (side * hw / 2, head_top + 2, -hl + 3), (0.35, 0, 0), [Box("shark_brow", -1, -1, -2, 2, 1, 6)])

        # Closed, the jaw lies right against the snout, and the teeth of each are inside the other.
        hinge = -hl / 3
        edge = head_top + sh * math.cos(self.slope), -(hl - 1) + sh * math.sin(self.slope)
        jaw_long = round((hinge - edge[1]) / math.cos(self.slope) + sl - 1)
        jaw = Bone("jaw", (0, edge[0] - (hinge - edge[1]) * math.tan(self.slope), hinge), (self.slope, 0, 0), [
            Box("jaw", -sw / 2, 0, -jaw_long, sw, self.jaw, jaw_long)])
        snout = Bone("snout", (0, head_top, -hl + 1), (self.slope, 0, 0), [Box("snout", -sw / 2, 0, 1 - sl, sw, sh, sl)])
        if self.nose:
            nw, nh, nl = self.nose
            snout.boxes.append(Box("nose", -nw / 2, 1, 1 - sl - nl, nw, nh, nl))
        if self.teeth:
            snout.boxes.append(Box("upper_teeth", 1 - sw / 2, sh, 2 - sl, sw - 2, self.teeth, sl - 2))
            jaw.boxes.append(Box("lower_teeth", 1 - sw / 2, -self.teeth, 1 - jaw_long, sw - 2, self.teeth, sl - 1))
        head = Bone("head", (0, -1, front), (0.06 if self.slope > 0.1 else 0, 0, 0), [Box("skull", -hw / 2, head_top, 1 - hl, hw, hh, hl)], [snout, jaw])
        if self.brow:
            head.children += [brow(1, "left_brow"), brow(-1, "right_brow")]
        boxes = [Box("trunk", -w / 2, top, front, w, h, l)]
        if self.belly:
            bw, bh, bl = self.belly
            boxes.append(Box("belly", -bw / 2, bottom, front, bw, bh, bl))
        return Bone("body", (0, self.y, 0), (0, 0, 0), boxes, [
            head,
            Bone("dorsal", (0, top + 1, round(front * 0.4)), (-0.7, 0, 0), [Box("dorsal", -thick / 2, 1 - self.dorsal[0], 0, thick, *self.dorsal)]),
            pectoral(1, "left_fin"), pectoral(-1, "right_fin"),
            Bone("tail", (0, -1, l + front - 1), (0, 0, 0), [Box("tail", -tw / 2, top + 2, 0, tw, th, tl)], [
                pelvic(1, "left_pelvic"), pelvic(-1, "right_pelvic"),
                Bone("tail_end", (0, -1, tl - 1), (0, 0, 0), [Box("tail_end", -ew / 2, top + 3, 0, ew, eh, el)], [
                    Bone("second_dorsal", (0, top + 3, 1), (-0.5, 0, 0), [Box("second_dorsal", -thick / 2, 1 - small, 0, thick, small, small)]),
                    Bone("anal", (0, top + 3 + eh, 2), (0.5, 0, 0), [Box("anal", -thick / 2, -1, 0, thick, small, small)]),
                    Bone("fluke", (0, top + 3 + eh / 2, el - 3), (0, 0, 0), [Box("fluke", -thick / 2, -eh / 2, 0, thick, eh, up[1])], [
                        Bone("upper_fluke", (0, 1 - eh / 3, 1), (-0.75, 0, 0), [Box("upper_fluke", -thick / 2, -up[0], 0, thick, *up)]),
                        Bone("lower_fluke", (0, eh / 3 - 1, 1), (0.65, 0, 0), [Box("lower_fluke", -thick / 2, 0, 0, thick, *low)])])])])])

    def paint(self, name, face, pixel, local, at):
        i, j, w, h = pixel
        x, y, z = at[0], at[1] - self.y, at[2]
        big = self.trunk[1] / 11
        dark, shade, middle, light = self.back
        if "teeth" in name:
            if face in ("top", "bottom", "back"):
                return None
            # The sharp end is away from the jaw that they are in.
            row = j if name == "upper_teeth" else h - 1 - j
            wide = 2 if self.teeth < 3 else 3
            if (row >= 1 or self.teeth == 1) and (i + (face == "front")) % wide == 0 or row >= 2 and (i + (face == "front")) % wide != 1:
                return None
            return (236, 232, 214) if row == 0 else (212, 203, 176)
        if name == "jaw" and face == "top" or name == "snout" and face == "bottom" and self.snout[2] - 2 > -local[2]:
            if name == "jaw" and i in (0, w - 1):
                return self.pale[0]
            return (104, 26, 30) if noise(at, 3 * big, 4) < 0.45 else (78, 16, 26)
        if name == "skull" and face == "front" and abs(x) < self.snout[0] / 2 - min(1, big) and y > -3 * big:
            return (46, 8, 20)
        if name == "jaw" and j == 0 and face in ("left", "right", "front"):
            # The closed mouth.
            return dark
        # Dark from above, pale from below, with a torn line between.
        line = -99 if name == "jaw" else self.line + (noise(at, 5 * big, 1) - 0.5) * 5 * big
        # Lighter along the top, which gets the light.
        tone = noise(at, 4 * big, 2) + 0.25 * (face == "top") - 0.15 * (y > 0)
        color = light if tone > 0.85 else middle if tone > 0.45 else shade
        under = self.pale[1] if noise(at, 4 * big, 3) > 0.4 else self.pale[0]
        fin = name in ("fin", "pelvic")
        if fin and face == "bottom":
            color = self.pale[0]
        elif not fin and face != "top" and (face == "bottom" or y > line):
            color = under if y > line + big or face == "bottom" else mix(color, self.pale[0], 0.5)
        color = self.pattern(self, name, face, pixel, local, (x, y, z), line, color) or color
        front = -round(self.trunk[2] * 0.55)
        if name == "trunk" and face in ("left", "right"):
            # Five gills, or as many as fit.
            step = 2 if big < 1.5 else 3
            from_front = round(z - front - 0.5) - 1
            if 0 <= from_front < (5 if big > 0.6 else 3) * step and from_front % step == 0 and -4 * big < y - from_front * 0.12 < 3.5 * big:
                return dark
        if name == "skull" and face in ("left", "right"):
            # The eye sits far ahead, over the corner of the mouth.
            ahead = w - 1 - i if face == "right" else i
            far, down, size = self.eye
            if far <= ahead < far + size and down <= j < down + size:
                return self.pale[0] if size > 1 and ahead == far + size - 1 and j == down else (13, 14, 24)
            if size > 1 and far - 1 <= ahead <= far + size and down - 1 < j < down + size + 1:
                return dark
        if name == "shark_brow":
            return dark
        if name == "nose" and face == "bottom" and i in (1, w - 2):
            return dark
        return color


def stripes(shark, name, face, pixel, local, at, line, color):
    """Like a tiger shark's, fading to the front, and two old wounds."""
    x, y, z = at
    if any(part in name for part in ("fin", "dorsal", "fluke", "pelvic", "anal")):
        return shark.back[0] if noise(at, 2.5, 6) > 0.62 else None
    if name in ("trunk", "tail", "tail_end") and y < line and face != "bottom":
        wave = math.sin((z + 2.2 * math.sin((y + 14) * 0.55) + 2.5 * noise(at, 6, 7)) * 0.95)
        if wave > 0.35:
            color = shark.back[0] if z > 2 else shark.back[1]
    if name == "trunk" and face == "left":
        slant = z + (y + 5) * 0.5 + 8
        if 11.5 < slant < 12.7 and -6 < y < 0 or 14 < slant < 15.2 and -5 < y < 1:
            return 132, 112, 112
    return color


def black_tips(shark, name, face, pixel, local, at, line, color):
    i, j, w, h = pixel
    if name == "fin" and abs(local[0]) > shark.fin[0] - 2 or name == "dorsal" and local[1] < 3 - shark.dorsal[0] \
            or name == "lower_fluke" and local[1] > shark.flukes[1][0] - 2 or name == "upper_fluke" and local[1] < 2 - shark.flukes[0][0]:
        return shark.back[0]


def scars(shark, name, face, pixel, local, at, line, color):
    """A few long scratches, and dark tips below the fins."""
    x, y, z = at
    if name == "fin" and face == "bottom" and abs(local[0]) > shark.fin[0] - 5:
        return shark.back[1]
    if name in ("trunk", "skull") and face in ("left", "right") and y < line:
        for start, height, long in ((2, -7, 9), (4, -4, 7), (-31, -4, 6)):
            if 0 <= z - start < long and abs(y - height - (z - start) * 0.35 - (face == "left") * 2) < 0.5:
                return shark.pale[0]


def spots(shark, name, face, pixel, local, at, line, color):
    """Rows of pale spots with thin bars between them, like a whale shark's."""
    i, j, w, h = pixel
    if face in ("front", "back") and name != "snout" or face == "bottom" or face != "top" and at[1] > line - 1 and name not in ("fin", "pelvic"):
        return None
    near = name in ("skull", "snout")
    cell = 4 if near else 6
    chance = random.Random(f"{name} {face} {i // cell} {j // cell}")
    a, b = chance.randrange(1, cell - 1), chance.randrange(1, cell - 1)
    size = 1 if near or chance.random() < 0.45 else 2
    if 0 <= i % cell - a < size and 0 <= j % cell - b < size:
        return shark.pale[1]
    if name in ("trunk", "tail") and (i if face != "top" else j) % 12 == 0 and noise(at, 5, 8) > 0.4:
        return shark.back[3]


TEETH_AND_MOUTH = [(236, 232, 214), (212, 203, 176), (46, 8, 20), (78, 16, 26), (104, 26, 30), (13, 14, 24)]


def kind(back, pale, more=(), **sizes):
    """The darker, the bluer, and the pale ones warmer."""
    return Shark(back=back, pale=pale, colors=[*back, *pale, mix(back[2], pale[0], 0.5), *more, *TEETH_AND_MOUTH], **sizes)


REEF = kind([(38, 36, 46), (104, 98, 92), (128, 119, 104), (150, 140, 118)], [(196, 190, 166), (222, 216, 192)], pattern=black_tips,
            y=18, trunk=(6, 5, 11), skull=(5, 4, 5), snout=(4, 2, 4), jaw=1, teeth=1, tail=(4, 4, 7), end=(2, 3, 6), dorsal=(6, 3), fin=(6, 3),
            flukes=((8, 3), (4, 2)), thick=1, small=2, eye=(1, 1, 1), line=0.5)
TIGER = kind([(21, 27, 39), (32, 42, 55), (45, 58, 70), (62, 76, 86)], [(172, 177, 168), (200, 201, 186)], [(132, 112, 112)], pattern=stripes,
             y=14, trunk=(14, 11, 22), belly=(10, 2, 19), skull=(12, 9, 12), snout=(10, 5, 10), nose=(8, 3, 2), jaw=4, teeth=2, brow=True,
             tail=(10, 9, 16), end=(6, 6, 13), dorsal=(13, 8), fin=(15, 8), flukes=((18, 6), (11, 5)), thick=2)
WHITE = kind([(28, 33, 46), (62, 72, 84), (80, 91, 101), (101, 112, 118)], [(190, 193, 184), (218, 218, 204)], pattern=scars,
             y=7, trunk=(26, 22, 38), belly=(20, 2, 30), skull=(22, 17, 20), snout=(18, 9, 15), nose=(12, 5, 4), jaw=7, teeth=3,
             tail=(18, 16, 26), end=(10, 9, 18), dorsal=(22, 13), fin=(27, 12), flukes=((28, 9), (20, 8)), thick=3, small=6, eye=(4, 4, 3), line=1)
WHALE = kind([(20, 32, 52), (36, 54, 78), (48, 69, 94), (68, 90, 112)], [(168, 182, 180), (206, 214, 204)], pattern=spots,
             y=4, trunk=(34, 23, 56), skull=(34, 17, 20), snout=(32, 8, 8), slope=0.04, jaw=5, tail=(24, 17, 38), end=(12, 11, 24),
             dorsal=(18, 12), fin=(32, 13), flukes=((32, 10), (16, 8)), thick=3, small=6, eye=(2, 8, 2), line=6)


# ---------------------------------------------------------------- snatcher

ARMS = 8


def snatcher():
    def arm(index):
        angle = math.tau * (index + 0.5) / ARMS
        # Turned so that its upper side is the outer one.
        return Bone(f"arm{index}", (math.sin(angle) * 3.5, -math.cos(angle) * 3.5, -8), (-0.3, 0, angle), [Box("arm", -2, -2, -11, 3, 3, 12)], [
            Bone("middle", (0, 0, -10), (0.18, 0, 0), [Box("arm_middle", -1, -1, -11, 2, 2, 11)], [
                Bone("end", (0, 0, -10), (0.3, 0, 0), [Box("arm_end", -1, 0, -9, 1, 1, 9)])])])

    def tentacle(side, name):
        return Bone(name, (side * 2, 1, -8), (-0.05, side * -0.12, 0), [Box("tentacle", -1, -1, -18, 2, 2, 18)], [
            Bone("middle", (0, 0, -17), (0.08, side * 0.1, 0), [Box("tentacle", -1, -1, -18, 2, 2, 18)], [
                Bone("club", (0, 0, -17), (0.1, 0, 0), [Box("club", -2, -1, -11, 4, 2, 11), Box("hooks", -2, 1, -10, 4, 2, 9)])])])

    def wing(side, name):
        def x(low, w):
            return low if side > 0 else -low - w
        return Bone(name, (side * 5, 0, -1), (0, side * -0.15, side * 0.12), [
            Box("left_wing" if side > 0 else "right_wing", x(0, 13), 0.5, -3, 13, 0, 17)])

    def brow(side, name):
        return Bone(name, (side * 5, -4, -8), (0.3, 0, side * 0.25), [Box("brow", -1 if side > 0 else -2, -2, -1, 3, 2, 8)])

    return Bone("body", (0, 14, 0), (0, 0, 0), [Box("collar", -8, -8, -2, 16, 16, 4), Box("mantle", -7, -7, 2, 14, 14, 12)], [
        Bone("mantle_middle", (0, 0, 13), (0, 0, 0), [Box("mantle_middle", -6, -6, 0, 12, 12, 11)], [
            Bone("mantle_end", (0, 0, 10), (0, 0, 0), [Box("mantle_end", -4, -4, 0, 8, 8, 9), Box("mantle_tip", -2, -2, 9, 4, 4, 5)], [
                wing(1, "left_wing"), wing(-1, "right_wing")])]),
        Bone("head", (0, 0, -2), (0, 0, 0), [
            Box("head", -5, -5, -9, 10, 10, 10), Box("left_eye", 4, -4, -8, 2, 7, 7), Box("right_eye", -6, -4, -8, 2, 7, 7)], [
            brow(1, "left_brow"), brow(-1, "right_brow"),
            Bone("upper_beak", (0, -1, -9), (0.1, 0, 0), [Box("upper_beak", -2, -2, -5, 4, 3, 5)]),
            Bone("lower_beak", (0, 1, -9), (-0.1, 0, 0), [Box("lower_beak", -1, 0, -4, 2, 2, 4)]),
            *[arm(i) for i in range(ARMS)], tentacle(1, "left_tentacle"), tentacle(-1, "right_tentacle")])])


# From purple shadows to a red that leans to orange.
SNATCHER_COLORS = [(20, 3, 16), (36, 7, 22), (54, 11, 26), (76, 17, 31), (100, 24, 36), (124, 35, 42), (152, 50, 50), (148, 74, 76), (224, 168, 155),
                   (22, 17, 22), (48, 38, 40), (222, 206, 176), (150, 62, 14), (226, 128, 28), (255, 196, 62), (132, 232, 226)]


def paint_snatcher(name, face, pixel, local, at):
    i, j, w, h = pixel
    x, y, z = at
    if "eye" in name:
        outer = "left" if name == "left_eye" else "right"
        if face != outer:
            return (38, 8, 16)
        from_middle = math.hypot(i - 3, j - 3)
        if from_middle > 3.7:
            return (38, 8, 16)
        # A slit, slanted to the front.
        ahead = w - 1 - i if face == "right" else i
        if abs(ahead - 3) < 1 and 1 <= j <= 5:
            return (8, 4, 6)
        if from_middle > 2.9:
            return (150, 62, 14), (90, 34, 6)
        return ((255, 196, 62), (225, 150, 36)) if from_middle < 2.3 else ((226, 128, 28), (160, 82, 14))
    if "beak" in name:
        return mix((20, 16, 20), (58, 46, 44), 0.8 * (j == 0 and face != "front") + 0.3 * noise(at, 1.5, 3))
    if name == "hooks":
        if face in ("top", "bottom", "front", "back"):
            return None
        return None if (i % 3 == 2 or j == 1 and i % 3 != 0) else (222, 206, 176)
    limb = name.startswith("arm") or name in ("tentacle", "club")
    dark, flesh = (52, 10, 22), (112, 26, 38)
    color = mix(dark, flesh, noise(at, 4, 1) * 1.1)
    if limb:
        color = mix(dark, flesh, 0.25 + noise(local, 2.5, 2) * 0.7 - local[2] / 60)
        if face == "bottom":
            # Suckers along the inner side.
            along = h - 1 - j
            if w >= 3:
                return (226, 170, 158) if along % 3 == 1 and i in (0, w - 1) else (150, 74, 76)
            return (222, 164, 152) if along % 3 == 1 else (146, 70, 72)
        if name == "club":
            return mix(color, (158, 50, 52), 0.5)
        return color
    # Mottled, darker on top.
    spots = noise(at, 2.2, 5)
    if spots > 0.66:
        color = mix(color, (164, 52, 54), 0.55)
    elif spots < 0.3:
        color = mix(color, (26, 4, 14), 0.6)
    color = mix(color, (28, 5, 15), (11 - y) / 14 if face != "top" else 0.55)
    if y > 17 and face != "top" or face == "bottom":
        color = mix(color, (164, 92, 88), 0.5)
    if name == "collar" and face in ("front", "back"):
        edge = min(i, j, w - 1 - i, h - 1 - j)
        return mix((20, 3, 10), color, 0.0 if edge > 1 else 0.7)
    if name == "brow":
        return mix(color, (20, 3, 10), 0.55)
    if name.endswith("wing"):
        if face not in ("top", "bottom"):
            return None
        out = abs(local[0])
        # Slanted evenly to a tip.
        if not out * 0.5 - 3 < local[2] < 14 - out * 0.45:
            return None
        return mix(color, (150, 54, 58), 0.3 if (i + j) % 4 else 0.0)
    # Lights along its sides, like the squids of the real deep sea.
    if name.startswith("mantle") and face in ("left", "right") and j == h // 2 + 2 and i % 4 == 1:
        return (132, 232, 226), (70, 190, 190)
    return color


# ---------------------------------------------------------------- anglerfish

def anglerfish():
    def fin(side, name):
        return Bone(name, (side * 6, 2, 1), (0, side * -0.5, side * 0.5), [
            Box("angler_left_fin" if side > 0 else "angler_right_fin", 0 if side > 0 else -6, 0, 0, 6, 0, 6)])

    return Bone("body", (0, 17, 0), (0, 0, 0), [Box("trunk", -6, -7, -4, 12, 13, 12)], [
        Bone("snout", (0, -5, -3), (-0.1, 0, 0), [Box("snout", -5, 0, -5, 10, 5, 6), Box("upper_teeth", -4, 5, -4, 8, 4, 4)]),
        # The lower jaw sticks out, so that its long teeth stand in front of the upper one.
        Bone("jaw", (0, 3, -2), (-0.1, 0, 0), [Box("jaw", -6, 0, -9, 12, 4, 7), Box("lower_teeth", -5.5, -5, -8, 11, 5, 6)]),
        Bone("stalk", (0, -6, -2), (0.45, 0, 0), [Box("stalk", -0.5, -10, -0.5, 1, 10, 1)], [
            Bone("stalk_end", (0, -9.5, 0), (1.25, 0, 0), [Box("stalk_end", -0.5, -8, -0.5, 1, 8, 1)], [
                Bone("lure", (0, -8, 0), (0, 0, 0), [Box("lure", -1.5, -3, -1.5, 3, 3, 3)])])]),
        Bone("crest", (0, -7, 1), (0, 0, 0), [Box("crest", 0, -4, 0, 0, 4, 7)]),
        fin(1, "left_fin"), fin(-1, "right_fin"),
        Bone("tail", (0, -1, 7), (0, 0, 0), [Box("tail", -3, -4, 0, 6, 8, 6)], [
            Bone("tail_fin", (0, 0, 5), (0, 0, 0), [Box("tail_fin", 0, -6, 0, 0, 12, 8)])])])


# From almost black to a brown that leans to purple, and the fire of its lure.
ANGLER_COLORS = [(14, 10, 16), (27, 19, 27), (42, 30, 36), (60, 43, 46), (82, 60, 58), (112, 84, 74), (206, 200, 176), (168, 160, 138), (60, 12, 22),
                 (92, 22, 30), (170, 186, 180), (255, 236, 170), (255, 184, 76), (226, 116, 34), (134, 60, 30)]


def paint_angler(name, face, pixel, local, at):
    i, j, w, h = pixel
    x, y, z = at
    if name == "lure":
        # Like a campfire or a lantern far away.
        middle = i == 1 and j == 1
        color = (255, 236, 170) if middle or face == "bottom" else (255, 184, 76) if (i + j) % 2 else (226, 116, 34)
        return color, color
    if name == "stalk_end" and face not in ("top", "bottom") and j < 2:
        return (134, 60, 30), (74, 32, 14)
    if "teeth" in name:
        if face in ("top", "bottom", "back"):
            return None
        row = j if name == "upper_teeth" else h - 1 - j
        # Needles, every other one short.
        place = (i + (face == "front")) % 4
        if place % 2 or place == 2 and row >= h - 2:
            return None
        return (168, 160, 138) if row == 0 else (206, 200, 176)
    if name == "jaw" and face == "top" or name == "snout" and face == "bottom" or name == "trunk" and face == "front" and j > 6 and 0 < i < w - 1:
        return (92, 22, 30) if noise(at, 2.5, 4) > 0.5 else (60, 12, 22)
    if name in ("crest", "tail_fin") or name.startswith("angler"):
        # Torn skin between spines, which end at different lengths.
        if name.startswith("angler"):
            if face not in ("top", "bottom"):
                return None
            along, out, longest = int(local[2]), abs(local[0]), 6
        elif face not in ("left", "right"):
            return None
        elif name == "crest":
            along, out, longest = int(local[2]), -local[1], 4
        else:
            along, out, longest = int(local[1] + 6), local[2], 8
        spine = along % 2 == 0
        if out > longest - (0 if spine else 2) - random_at(name, along) * 1.5:
            return None
        return (82, 60, 58) if spine else (42, 30, 36)
    if name == "snout" and face in ("left", "right"):
        ahead = w - 1 - i if face == "right" else i
        if ahead == 3 and j == 1:
            return (170, 186, 180), (96, 110, 106)
        if 2 <= ahead <= 4 and j <= 2:
            return (14, 10, 16)
    tone = noise(at, 3.5, 2) + 0.2 * (face == "top") - 0.2 * (face == "bottom")
    color = (60, 43, 46) if tone > 0.72 else (42, 30, 36) if tone > 0.4 else (27, 19, 27)
    if name == "trunk" and face in ("left", "right") and j > 8 and noise(at, 3, 5) > 0.5:
        color = (82, 60, 58)
    if name in ("trunk", "tail", "jaw") and face != "bottom" and i % 4 == 1 and j % 4 == 2 and random_at(name, face, i, j) > 0.45:
        # Warts.
        color = (112, 84, 74)
    return color


# ---------------------------------------------------------------- giant eel

# Width, height and the height of the ridge along its back, from the neck to the tail. Each part is 16 long.
EEL_BODY = [(11, 13, 4), (12, 14, 5), (12, 14, 5), (11, 13, 5), (10, 12, 5), (8, 11, 4), (6, 9, 4), (4, 7, 3)]


def eel():
    """Its root is the head, and every part of the body hangs on the one before."""
    part = Bone("tail", (0, 0, 16), (0, 0, 0), [Box("eel_tail", 0, -6, -1, 0, 11, 15)])
    for index in range(len(EEL_BODY) - 1, -1, -1):
        w, h, ridge = EEL_BODY[index]
        # They overlap a little, so that no gap opens in a bend.
        part = Bone(f"part{index}", (0, 0, 16 if index else 4), (0, 0, 0), [
            Box(f"eel_part{index}", -w / 2, 1 - h / 2, -1, w, h, 17), Box(f"eel_ridge{index}", 0, 1 - h / 2 - ridge, -1, 0, ridge, 17)], [part])
    return Bone("body", (0, 14, 0), (0, 0, 0), [Box("eel_skull", -6, -6, -6, 12, 12, 11)], [
        Bone("snout", (0, -4, -5), (0.12, 0, 0), [Box("eel_snout", -4, 0, -13, 8, 5, 14), Box("upper_teeth", -3.5, 5, -12.5, 7, 3, 11)]),
        Bone("jaw", (0, 0.92, -4), (0.12, 0, 0), [Box("eel_jaw", -4.5, 0, -13, 9, 4, 14), Box("lower_teeth", -3.5, -3, -12.5, 7, 3, 11)]),
        # A moray has a second pair of jaws in its throat, which shoots forward.
        Bone("throat", (0, 1, 5), (0, 0, 0), [Box("eel_throat", -2, -2, -10, 4, 4, 10), Box("eel_throat_teeth", -2, -2, -12, 4, 4, 2)]),
        part])


EEL_COLORS = [(16, 18, 20), (28, 32, 28), (44, 48, 34), (66, 68, 40), (94, 90, 48), (128, 116, 62), (164, 150, 92), (60, 12, 22), (104, 30, 36),
              (150, 62, 60), (226, 220, 196), (190, 180, 150), (188, 224, 214)]


def paint_eel(name, face, pixel, local, at):
    i, j, w, h = pixel
    x, y, z = at
    if "teeth" in name:
        if face in ("top", "bottom", "back"):
            return None
        row = j if name == "upper_teeth" else h - 1 - j
        if name == "eel_throat_teeth":
            # These point forward, so they are at the upper and lower edge.
            return None if face == "front" or j not in (0, h - 1) else (226, 220, 196)
        if (i + (face == "front")) % 3 == 1 or (i + (face == "front")) % 3 == 2 and row > 0:
            return None
        return (190, 180, 150) if row == 0 else (226, 220, 196)
    if name == "eel_throat":
        return (150, 62, 60) if (h if face in ("top", "bottom") else 0) and j % 3 == 0 or i % 3 == 0 else (104, 30, 36)
    if name == "eel_jaw" and face == "top" or name == "eel_snout" and face == "bottom":
        return (66, 68, 40) if i in (0, w - 1) else (150, 62, 60) if noise(at, 2.5, 4) > 0.55 else (104, 30, 36)
    if name == "eel_skull" and face == "front" and 2 < j < h - 2 and abs(x) < 3:
        return (60, 12, 22)
    if name == "eel_snout" and face in ("left", "right"):
        ahead = w - 1 - i if face == "right" else i
        if ahead in (8, 9) and j in (1, 2):
            return ((188, 224, 214), (120, 168, 160)) if ahead == 8 else ((16, 18, 20), None)
        if 7 <= ahead <= 10 and j <= 3:
            return (28, 32, 28)
    # Pale blotches with dark between them, smaller on the head.
    small = name in ("eel_skull", "eel_snout", "eel_jaw")
    blotch = noise((x * 1.2, y * 1.2, z), 2.6 if small else 4.5, 3) + 0.06 * (face == "top") - 0.01 * max(0, y - 14)
    if "ridge" in name or name == "eel_tail":
        if face not in ("left", "right"):
            return None
        up = -local[1] + (7 - h if "ridge" in name else 0)
        if "ridge" in name:
            # A wavy edge.
            if j < 1 and math.sin(z * 0.8) > -0.2:
                return None
            return (94, 90, 48) if j == 0 or blotch > 0.62 else (44, 48, 34) if int(z) % 3 else (28, 32, 28)
        # The tail ends in a point.
        if abs(j - h / 2 + 0.5) > h / 2 * (1 - (local[2] / 15) ** 2):
            return None
        return (94, 90, 48) if blotch > 0.6 else (44, 48, 34) if int(z) % 3 else (28, 32, 28)
    if blotch > 0.68:
        return (128, 116, 62)
    if blotch > 0.56:
        return (94, 90, 48)
    if blotch > 0.42:
        return (66, 68, 40)
    return (44, 48, 34) if blotch > 0.3 else (28, 32, 28)


# ---------------------------------------------------------------- leviathan

# Width, height and the height of the spines on its back: a short neck, a long heavy body, a waist, hips, and then ever thinner to the
# tail. Each part is 48 long. Where it gets thinner, a part begins with a ring in between the two sizes. The same width looks the same.
LEVIATHAN_BODY = [(28, 31, 9), (52, 56, 85), (48, 52, 86), (40, 43, 80), (30, 33, 62), (32, 35, 13), (22, 24, 9), (14, 16, 8), (8, 10, 6)]
# Its shoulders narrow to the throat in steps, over most of the first part: where each begins, width and height.
LEVIATHAN_SHOULDERS = [(10, 34, 37), (22, 41, 44), (34, 47, 51)]


def leviathan():
    """Like the eel: its root is the head, and every part of the body hangs on the one before."""
    def fin(side, name, at, turn, w, d):
        return Bone(name, (side * at[0], at[1], at[2]), (turn[0], side * turn[1], side * turn[2]), [
            Box(name, 0 if side > 0 else -w, 0, 0, w, 0, d)])

    def fangs(where, up):
        """Single big teeth that stand every which way. Some stay outside of the closed mouth."""
        return [Bone(f"{where}_fang{index}", (x, 1 if up else 15, z), turn, [
            Box(f"leviathan_fang{long}", -1, -long if up else 0, -1, 2, long, 2),
            Box("leviathan_fang_tip", -0.5, -long - 4 if up else long, -0.5, 1, 4, 1)]) for index, (x, z, long, turn) in enumerate(
            # Side, place from the front, length, and how it leans.
            [(-14, -47, 14, (0.25, 0, 0.3)), (7, -47, 9, (0.35, 0, -0.15)), (18.5, -38, 16, (-0.2, 0, 0.35)), (-18.5, -30, 9, (0.3, 0, -0.4)),
             (-18.5, -18, 14, (-0.35, 0, -0.2)), (18.5, -15, 9, (0.15, 0, 0.5))] if up else
            [(-7, -44, 16, (-0.3, 0, 0.2)), (13, -44, 14, (-0.15, 0, -0.25)), (-17, -37, 14, (0.2, 0, 0.4)), (17, -27, 9, (-0.3, 0, -0.35)),
             (-17, -22, 9, (0.35, 0, 0.55)), (17, -19, 16, (0.3, 0, -0.35)), (-17, -9, 9, (-0.2, 0, 0.35))])]

    part = Bone("tail", (0, 0, 48), (0, 0, 0), [Box("leviathan_tail", 0, -26, -4, 0, 52, 46)])
    for index in range(len(LEVIATHAN_BODY) - 1, -1, -1):
        w, h, spines = LEVIATHAN_BODY[index]
        fins = [fin(1, "left_fin", (23, 10, 6), (0, -0.1, 0.42), 130, 126), fin(-1, "right_fin", (23, 10, 6), (0, -0.1, 0.42), 130, 126)] if index == 1 \
            else [fin(1, "left_back_fin", (14, 8, 6), (0, -0.15, 0.4), 72, 68), fin(-1, "right_back_fin", (14, 8, 6), (0, -0.15, 0.4), 72, 68)] \
            if index == 5 else []
        before = LEVIATHAN_BODY[index - 1][0] if index > 1 else 0
        wider = min(6, before - w - 2)
        part = Bone(f"part{index}", (0, 0, 48 if index else 12), (0, 0, 0), [
            Box(f"leviathan_part{w}", -w / 2, 1 - h / 2, -2, w, h, 50),
            *([Box(f"leviathan_ring{w}", -(w + wider) / 2, 1 - (h + wider) / 2, -4, w + wider, h + wider, 14)] if wider > 0 else []),
            *([Box(f"leviathan_part_shoulder{at}", -wide / 2, 1 - high / 2, at, wide, high, 14)
               for at, wide, high in LEVIATHAN_SHOULDERS] if index == 0 else []),
            Box(f"leviathan_spines{w}", 0, 1 - h / 2 - spines, -2, 0, spines, 50)], [*fins, part])
    return Bone("body", (0, 2, 0), (0, 0, 0), [Box("leviathan_skull", -22, -21, -20, 44, 42, 34)], [
        Bone("snout", (0, -14, -18), (0.08, 0, 0), [
            Box("leviathan_snout", -17, -4, -44, 34, 20, 46), Box("leviathan_upper_teeth", -16, 16, -43, 32, 14, 40)], fangs("upper", False)),
        Bone("jaw", (0, 2, -16), (0.08, 0, 0), [
            Box("leviathan_jaw", -19, 0, -49, 38, 20, 50), Box("leviathan_lower_teeth", -16, -12, -47, 32, 12, 42)], fangs("lower", True)),
        # They open when it has noticed somebody.
        Bone("left_frill", (21, 0, 0), (0, -1.25, 0), [Box("leviathan_frill", 0, -20, 0, 34, 40, 0)]),
        Bone("right_frill", (-21, 0, 0), (0, 1.25, 0), [Box("leviathan_frill_right", -34, -20, 0, 34, 40, 0)]),
        part])


LEVIATHAN_COLORS = [(8, 9, 16), (15, 18, 30), (23, 29, 45), (34, 44, 62), (50, 64, 82), (78, 92, 102), (116, 126, 124), (60, 104, 108),
                    (44, 10, 26), (84, 20, 36), (132, 40, 50), (212, 218, 198), (164, 172, 158)]
LIGHT, LIGHT_EDGE = (176, 255, 236), (64, 196, 204)


# How tall the sail on its back is, for each spine from its chest to its hips, 12 pixels apart. It goes over four parts of the body.
# For each of these: where it begins, and how much lower its back is than that of the chest.
SAIL = [50, 70, 82, 84, 82, 78, 72, 65, 58, 50, 42, 34, 26, 18, 11, 4, -2]
SAIL_PARTS = {52: (0, 0), 48: (48, 2), 40: (96, 6.5), 30: (144, 11.5)}


def sail(z, up, width):
    """Long spines that lean back, with skin between them that hangs in, and lights along the spines."""
    begin, lower = SAIL_PARTS[width]
    up -= lower
    at = (begin + z - max(0, up) * 0.35) / 12
    spine = round(at)
    if not 0 <= at <= len(SAIL) - 1:
        return None
    if abs(at - spine) * 12 < (1.5 if up < SAIL[spine] * 0.5 else 1):
        if up > SAIL[spine]:
            return None
        if up > 6 and (SAIL[spine] - up) % 16 < 2.5:
            return (60, 104, 108), LIGHT
        return (50, 64, 82)
    low, high = SAIL[math.floor(at)], SAIL[math.ceil(at)]
    top = low + (high - low) * (at % 1)
    if up > top * (0.95 - 0.3 * abs(at - spine)):
        return None
    return (84, 20, 36) if up < top * 0.45 else (44, 10, 26)


def webbed(out, back, long, root, rays):
    """A fin: spines that spread from its root, with skin between them that hangs in, and lights along the spines."""
    angle, far = math.atan2(back - root * 0.3, out + root), math.hypot(back - root * 0.3, out + root) - root * 0.6
    first, last = -0.12, 1.25
    at = (angle - first) / (last - first) * (rays - 1)
    nearest_ray = round(at)
    if not -0.3 < at < rays - 0.7 or far < 0:
        return None
    # How far from its closest spine, in pixels. The spines are shorter to the back.
    aside = abs(at - nearest_ray) * (last - first) / (rays - 1) * (far + root * 0.6)
    reach = long * (1 - 0.5 * (max(0, at) / (rays - 1)) ** 1.5)
    if aside < (1.6 if far < long * 0.45 else 1):
        if far > reach:
            return None
        if far > 8 and (far + nearest_ray * 5) % 17 < 2.2:
            return (60, 104, 108), LIGHT
        return (50, 64, 82) if far < reach * 0.8 else (78, 92, 102)
    between = abs(at - nearest_ray)
    if far > reach * (0.98 - 0.28 * between) or at < 0 or at > rays - 1:
        return None
    # Torn in a few places, and darker to its edge.
    if random_at("torn", rays, int(at)) > 0.55 and abs(at % 1 - 0.5) < 0.07 and far > reach * 0.62:
        return None
    return (84, 20, 36) if far < reach * 0.5 else (44, 10, 26)


def paint_leviathan(name, face, pixel, local, at):
    i, j, w, h = pixel
    lx, ly, lz = local
    unlit = (60, 104, 108)
    if "teeth" in name:
        if face in ("top", "bottom", "back"):
            return None
        upper = "upper" in name
        row = j if upper else h - 1 - j
        # Crooked needles: each has its own length and leans its own way.
        for which in range(-1, w // 5 + 2):
            own = random_at("tooth", name, face, which)
            root = which * 5 + random_at("place", name, face, which) * 3
            lean = (own - 0.5) * 0.7
            long = (0.3 + 0.7 * random_at("length", name, face, which)) * h
            off = i - root - row * lean
            if row < long and 0 <= off < (2 if row < long * 0.55 else 1):
                break
        else:
            return None
        return (164, 172, 158) if row < 2 else (212, 218, 198)
    if name.startswith("leviathan_frill"):
        if face not in ("front", "back"):
            return None
        out, up = abs(lx), ly
        # Rays with skin between them, and a ragged edge.
        angle = math.atan2(up, out + 6)
        ray = (angle * 4.4) % 1
        far = math.hypot(out + 6, up)
        on = min(ray, 1 - ray)
        if far > 38 - on * 22 or abs(angle) > 1.1:
            return None
        if on < 0.09 + 0.6 / far:
            return (unlit, LIGHT) if far > 34 else (50, 64, 82)
        return (84, 20, 36) if far < 20 else (44, 10, 26)
    if name.endswith("fin"):
        if face not in ("top", "bottom"):
            return None
        return webbed(abs(lx), lz, *((138, 18, 8) if "back" not in name else (75, 12, 6)))
    if name.startswith("leviathan_fang"):
        return (164, 172, 158) if j < 3 and face not in ("top", "bottom") else (212, 218, 198)
    if "spines" in name:
        if face not in ("left", "right"):
            return None
        up = h - 1 - j
        if h > 20:
            return sail(lz, up, int(name[len("leviathan_spines"):]))
        # One spine every 10 pixels, leaning back.
        along = (lz + 2 - up * 0.7) % 10
        if up > h * 0.35 and along > 3.2 - up * 0.12 or up >= h - int(lz + 2) // 10 % 2 * 3:
            return None
        return (34, 44, 62) if along < 2 else (15, 18, 30)
    if name == "leviathan_tail":
        if face not in ("left", "right"):
            return None
        up = abs(ly)
        # Two lobes with a notch between them.
        if lz > 12 + up * 1.15 or lz < up * 0.9 - 6:
            return None
        ray = int(up + lz * 0.3) % 6
        if lz > 8 + up * 1.15 and ray < 2 and up > 6:
            return unlit, LIGHT
        return (34, 44, 62) if ray == 0 else (23, 29, 45) if lz < up * 0.9 else (15, 18, 30)
    if name == "leviathan_jaw" and face == "top" or name == "leviathan_snout" and face == "bottom":
        if i in (0, w - 1) or j in (0, h - 1):
            return (34, 44, 62)
        return (132, 40, 50) if int(abs(lx)) < 3 and name == "leviathan_jaw" else (84, 20, 36) if j % 6 < 4 else (44, 10, 26)
    if name == "leviathan_skull" and face == "front":
        if abs(lx) < 16 and -9 < ly < 14:
            return (8, 9, 16) if abs(lx) < 8 and -4 < ly < 8 else (44, 10, 26)
    side = face in ("left", "right")
    # How many pixels from the front edge.
    ahead = w - 1 - i if face == "right" else i
    if name == "leviathan_snout" and side:
        # Small eyes, far back, below a brow.
        back = w - 1 - ahead
        if 5 <= back <= 13 and 4 <= j <= 8:
            return ((212, 218, 198), LIGHT) if 6 <= back <= 12 and 5 <= j <= 7 and back != 9 else (8, 9, 16)
        if 3 <= back <= 16 and j in (2, 3):
            return (50, 64, 82)
        if j in (h - 4, h - 3) and back % 7 < 2:
            return unlit, LIGHT
    if name == "leviathan_jaw" and side and j in (4, 5) and ahead % 7 < 2:
        return unlit, LIGHT
    body = "part" in name
    ring = "ring" in name
    if ring and side and 4 <= ahead < 10 and 0 <= j - round(h * 0.4) < 6:
        # The biggest lights are on the rings.
        return unlit, LIGHT_EDGE if ahead in (4, 9) or j - round(h * 0.4) in (0, 5) else LIGHT
    if ring and not (face == "bottom" or side and ly > h * 0.27 + 1):
        if face in ("front", "back"):
            return (15, 18, 30)
        return (50, 64, 82) if lz < -2 else (8, 9, 16) if lz > 8 else (34, 44, 62) if noise((lx, ly, lz), 6, 5) > 0.55 else (23, 29, 45)
    # Lights would shine through what covers them, so the neck has none below the shoulders.
    covered = name == f"leviathan_part{LEVIATHAN_BODY[0][0]}" and lz > LEVIATHAN_SHOULDERS[0][0]
    if body and side and not covered:
        # A row of big lights along its middle, and a row of small ones below.
        big = ahead % 16 - 6
        row = j - round(h * 0.42)
        if 0 <= big < 5 and 0 <= row < 4:
            edge = big in (0, 4) or row in (0, 3)
            return unlit, LIGHT_EDGE if edge else LIGHT
        if ahead % 8 in (3, 4) and j - round(h * 0.68) in (0, 1):
            return unlit, LIGHT_EDGE
    # Plates, each with a light front edge and a shadow where the next one begins.
    plate = 16 if body else 12
    along = (lz + 2) % plate
    low = ly > (h if side else 0) * 0.27 + 1 if side else face == "bottom"
    if name == "leviathan_snout":
        low = False
    if name == "leviathan_jaw" and side:
        low = j > 8
    if low:
        if face == "bottom":
            return (78, 92, 102) if i % 6 < 4 else (50, 64, 82)
        return (78, 92, 102) if j % 5 < 3 else (50, 64, 82)
    if along < 1:
        return (8, 9, 16)
    if along < 3:
        return (34, 44, 62)
    if face == "top" and abs(lx) < 4:
        return (34, 44, 62)
    return (15, 18, 30) if noise((lx, ly, lz), 7, 9) > 0.5 else (23, 29, 45)


# ---------------------------------------------------------------- output

def java(name, root, width, height, what):
    lines = []
    counter = {}

    def number(value):
        value = round(value, 4) + 0.0
        return f"{value:g}F" if value != int(value) else f"{int(value)}.0F"

    def write(bone, parent):
        cubes = "CubeListBuilder.create()" + "".join(
            f"\n\t\t\t\t.texOffs({box.uv[0]}, {box.uv[1]}).addBox({', '.join(number(v) for v in (*box.low, *box.size))})" for box in bone.boxes)
        pose = f"PartPose.offsetAndRotation({', '.join(number(v) for v in (*bone.at, *bone.turn))})" if any(bone.turn) \
            else f"PartPose.offset({', '.join(number(v) for v in bone.at)})"
        call = f'{parent}.addOrReplaceChild("{bone.name}", {cubes},\n\t\t\t\t{pose});'
        if bone.children:
            counter[bone.name] = counter.get(bone.name, 0) + 1
            words = bone.name.split("_")
            variable = words[0] + "".join(word.capitalize() for word in words[1:]) + (str(counter[bone.name]) if counter[bone.name] > 1 else "")
            lines.append(f"\t\tPartDefinition {variable} = {call}")
            for child in bone.children:
                write(child, variable)
        else:
            lines.append(f"\t\t{call}")

    write(root, "mesh.getRoot()")
    body = "\n".join(lines)
    JAVA.mkdir(parents=True, exist_ok=True)
    (JAVA / f"{name}Shape.java").write_text(f"""package com.scryhat.fathoms.creature.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The shape of the {what}. Written by scripts/creatures.py: change it there. */
final class {name}Shape {{
	private {name}Shape() {{
	}}

	static LayerDefinition create() {{
		MeshDefinition mesh = new MeshDefinition();
{body}
		return LayerDefinition.create(mesh, {width}, {height});
	}}
}}
""")


def egg(name, shell, dark, light, eye):
    """A spawn egg in the colors of the creature, with its eye."""
    image = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            far = math.hypot((x - 7.5) / (5.6 if y > 8 else 4.9), (y - 8.6) / (6.4 if y > 8 else 7.4))
            if far > 1:
                continue
            color = dark if far > 0.84 else mix(shell, light, 0.9 if y > 10 else 0.35 * (x < 7) * (y < 7))
            if far < 0.84 and noise((x, y, 0), 2, name) > 0.68:
                color = mix(color, dark, 0.5)
            image.putpixel((x, y), (*color, 255))
    for x, y in ((8, 6), (9, 6), (8, 7), (9, 7), (10, 7)):
        image.putpixel((x, y), (*eye, 255))
    image.putpixel((9, 7), (4, 4, 6, 255))
    (TEXTURES.parent / "item").mkdir(parents=True, exist_ok=True)
    image.save(TEXTURES.parent / f"item/{name}_spawn_egg.png", optimize=True)


def preview(root, skin, view, pose, size=(900, 560), zoom=9.0, center=(0, 14, 0), far=140):
    yaw, pitch = view
    camera = rotation((pitch, 0, 0)), rotation((0, yaw, 0))
    image = Image.new("RGB", size, (20, 52, 78))
    quads = []
    for bone, frame in frames(root, pose=pose):
        for box in bone.boxes:
            for _, (u, v, w, h), (tr, tl, bl, br) in box.faces():
                points = [place(frame, p) for p in (tr, tl, bl)]
                a, b = ([q - p for p, q in zip(points[1], other)] for other in (points[0], points[2]))
                n = (a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0])
                length = math.hypot(*n) or 1
                light = 0.72 + 0.28 * abs(n[1] / length) * (1 if sum(box.low[1:2]) is not None else 1) - 0.12 * abs(n[0] / length)
                for i in range(w):
                    for j in range(h):
                        color = skin.getpixel((u + i, v + j))
                        if not color[3]:
                            continue
                        corners = []
                        for s, t in ((i / w, j / h), ((i + 1) / w, j / h), ((i + 1) / w, (j + 1) / h), (i / w, (j + 1) / h)):
                            p = place(frame, lerp(lerp(tl, tr, s), lerp(bl, br, s), t))
                            p = tuple(q - c for q, c in zip(p, center))
                            for m in camera[::-1]:
                                p = place((m, (0, 0, 0)), p)
                            corners.append(p)
                        scale = [zoom * far / (far + p[2]) for p in corners]
                        quads.append((max(p[2] for p in corners) + sum(p[2] for p in corners) / 4,
                                      [(size[0] / 2 + p[0] * k, size[1] / 2 + p[1] * k) for p, k in zip(corners, scale)],
                                      tuple(round(c * light) for c in color[:3])))
    draw = ImageDraw.Draw(image)
    for _, points, color in sorted(quads, key=lambda q: -q[0]):
        draw.polygon(points, fill=color)
    return image


CREATURES = {
    "reef_shark": ("ReefShark", REEF.shape, REEF.paint, REEF.colors, 64, 64, "reef shark"),
    "tiger_shark": ("TigerShark", TIGER.shape, TIGER.paint, TIGER.colors, 128, 128, "tiger shark"),
    "great_white_shark": ("GreatWhiteShark", WHITE.shape, WHITE.paint, WHITE.colors, 256, 256, "great white shark"),
    "whale_shark": ("WhaleShark", WHALE.shape, WHALE.paint, WHALE.colors, 256, 256, "whale shark"),
    "snatcher": ("Snatcher", snatcher, paint_snatcher, SNATCHER_COLORS, 128, 128, "Snatcher, a squid that hunts"),
    "anglerfish": ("Anglerfish", anglerfish, paint_angler, ANGLER_COLORS, 128, 64, "anglerfish"),
    "giant_eel": ("GiantEel", eel, paint_eel, EEL_COLORS, 256, 128, "giant eel"),
    "leviathan": ("Leviathan", leviathan, paint_leviathan, LEVIATHAN_COLORS, 1024, 1024, "leviathan"),
}
EGGS = {"reef_shark": ((128, 119, 104), (78, 72, 72), (222, 216, 192), (236, 232, 214)),
        "tiger_shark": ((62, 76, 87), (24, 31, 39), (190, 194, 184), (200, 204, 190)),
        "great_white_shark": ((101, 112, 118), (42, 50, 62), (226, 226, 214), (190, 193, 184)),
        "whale_shark": ((48, 69, 94), (20, 32, 52), (168, 182, 180), (206, 214, 204)),
        "snatcher": ((112, 26, 38), (40, 6, 18), (164, 72, 72), (255, 196, 62)),
        "anglerfish": ((60, 43, 46), (20, 14, 21), (112, 84, 74), (255, 184, 76)),
        "giant_eel": ((66, 68, 40), (28, 32, 28), (128, 116, 62), (188, 224, 214)),
        "leviathan": ((23, 29, 45), (8, 9, 16), (78, 92, 102), (176, 255, 236))}
POSES = {
    **{name: {"jaw": (0.7, 0, 0), "snout": (-0.28, 0, 0), "tail": (0, 0.2, 0), "tail_end": (0, 0.25, 0), "fluke": (0, 0.2, 0)}
       for name in ("reef_shark", "tiger_shark", "great_white_shark", "whale_shark")},
    "snatcher": {f"arm{i}": (-0.55, 0, 0) for i in range(ARMS)},
    "giant_eel": {"jaw": (0.6, 0, 0), "snout": (-0.35, 0, 0), **{f"part{i}": (0, 0.3, 0) for i in range(8)}},
    "leviathan": {"jaw": (0.55, 0, 0), "snout": (-0.3, 0, 0), "left_frill": (0, 0.8, 0), "right_frill": (0, -0.8, 0),
                  **{f"part{i}": (0, 0.2, 0) for i in range(9)}},
    "anglerfish": {"jaw": (0.65, 0, 0), "snout": (-0.35, 0, 0), "tail": (0, 0.25, 0)},
}

ZOOM = {"leviathan": 1.6, "giant_eel": 5.5, "anglerfish": 16, "reef_shark": 18, "great_white_shark": 4.5, "whale_shark": 4}

if __name__ == "__main__":
    for key, (name, shape, painter, palette, width, height, what) in CREATURES.items():
        if sys.argv[3:] and key not in sys.argv[3:]:
            continue
        root = shape()
        pack(root, width, height)
        skin, glow = paint(root, width, height, painter, palette)
        TEXTURES.mkdir(parents=True, exist_ok=True)
        skin.save(TEXTURES / f"{key}.png", optimize=True)
        if glow.getbbox():
            glow.save(TEXTURES / f"{key}_glow.png", optimize=True)
        egg(key, *EGGS[key])
        java(name, root, width, height, what)
        if sys.argv[1:2] == ["preview"]:
            sheet = Image.new("RGB", (1800, 1120))
            for index, (view, pose) in enumerate([((math.pi * 0.5, 0), {}), ((-0.7, -0.3), POSES[key]), ((0.25, 0.05), POSES[key]), ((2.4, -0.5), {})]):
                sheet.paste(preview(root, skin, view, pose, zoom=ZOOM.get(key, 9), center=(0, root.at[1], 200) if key == "leviathan" else root.at, far=700 if key == "leviathan" else 140), (index % 2 * 900, index // 2 * 560))
            sheet.save(Path(sys.argv[2]) / f"{key}.png")
