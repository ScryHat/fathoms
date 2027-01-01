#!/usr/bin/env python3
"""Writes the ocean itself (terrain, biomes, ruins), which is easier to change here than in the files the game reads.

Run it from anywhere after a change: python3 scripts/generate.py. It needs nothing but Python. The result is checked in, in
common/src: what all Minecraft versions read the same way in main/resources, and the rest in mc<version>/resources. Everything here
is in the format of 26.4, and older.py converts it. Numbers the code also uses are in Depths.java.
"""
import gzip
import json
import random
import shutil
import struct
from pathlib import Path

import older

SOURCE = Path(__file__).resolve().parent.parent / "common/src"
OUT = SOURCE / "main/resources/data"
ID = "scryhatfathoms"
NEWEST = "26.4"
DATA_VERSIONS = {"26.1": 4786, "26.2": 4903, "26.3": 5023, NEWEST: 5136}
# What has changed between them.
VERSIONED = ("worldgen", "dimension", "dimension_type", "loot_table", "advancement", "structure")

SEA_LEVEL = 160
# Room for about 1,000 blocks of water, up to an ice ceiling. Changing this later harms saved worlds.
# Depths.java has the same numbers.
MIN_Y = -896
HEIGHT = 1072


def data_folder(version):
    return SOURCE / f"mc{version}/resources/data"


def write(path, data):
    if path.split("/")[1] not in VERSIONED:
        save(OUT / path, data)
        return
    for version in DATA_VERSIONS:
        name, content = (path, data) if version == NEWEST else older.convert(path, data, version)
        save(data_folder(version) / name, content)


def save(file, data):
    file.parent.mkdir(parents=True, exist_ok=True)
    file.write_text(json.dumps(data, indent="\t") + "\n")


def mod(name):
    return f"{ID}:{name}"


# ---------------------------------------------------------------- terrain

def noise(name, scale, y_scale=0.0, shift=True):
    result = {"type": "minecraft:noise", "noise": f"minecraft:{name}", "xz_scale": scale, "y_scale": y_scale}
    if shift:
        result |= {"shift_x": "minecraft:shift_x", "shift_z": "minecraft:shift_z"}
    return result


def add(left, right):
    return {"type": "minecraft:add", "left": left, "right": right}


def mul(left, right):
    return {"type": "minecraft:mul", "left": left, "right": right}


# The height of the sea floor: mountains, wide plains far below, and trenches. No peak comes closer than 100 blocks to the ice.
FLOOR = [(-0.9, -850), (-0.55, -770), (-0.42, -560), (-0.1, -500), (0.05, -380), (0.2, -200), (0.3, -90), (0.42, 14), (0.55, 34),
         (0.9, 44)]
# Where each layer ends, as y. They go by height alone: over a trench, the water near the ice is still Shallows.
LAYERS = [("shallows", SEA_LEVEL - 140), ("twilight", SEA_LEVEL - 300), ("deep", SEA_LEVEL - 600), ("trench", MIN_Y)]


def terrain():
    # Large regions, and single mountains that can rise from any of them.
    write(f"{ID}/worldgen/density_function/regions.json", {"type": "minecraft:cache", "input": add(
        noise("continentalness", 0.9),
        {"type": "minecraft:spline", "spline": {"coordinate": noise("ridge", 0.4), "points": [
            {"location": at, "value": value, "derivative": 0.0} for at, value in ((-0.1, 0.0), (0.3, 0.35), (0.8, 0.8))]}})})
    floor = {"type": "minecraft:spline", "spline": {
        "coordinate": mod("regions"),
        "points": [{"location": at, "value": y / 64, "derivative": 0.0} for at, y in FLOOR],
    }}
    # Gentle hills everywhere, and crags with overhangs where it is deep.
    hills = mul(noise("erosion", 3.0), 0.11)
    crags = mul({"type": "minecraft:noise", "noise": "minecraft:cave_cheese", "xz_scale": 0.9, "y_scale": 0.9},
                {"type": "minecraft:spline", "spline": {"coordinate": mod("regions"), "points": [
                    {"location": 0.3, "value": 0.42, "derivative": 0.0}, {"location": 0.5, "value": 0.1, "derivative": 0.0}]}})
    top = MIN_Y + HEIGHT
    height = {"type": "minecraft:gradient", "axis": "y", "from_coordinate": MIN_Y, "from_value": -MIN_Y / 64,
              "to_coordinate": top, "to_value": -top / 64}
    density = add(add({"type": "minecraft:cache", "input": add(floor, hills)}, crags), height)
    linear = lambda size: {"cell_size": size, "mode": "interpolate_linear"}
    final = add({"type": "minecraft:squeeze", "input": {"type": "minecraft:upscale", "input": density,
                                                        "x": linear(4), "y": linear(8), "z": linear(4)}},
                {"type": "minecraft:beardifier"})
    layer = {"type": "minecraft:gradient", "axis": "y", "from_coordinate": MIN_Y, "from_value": MIN_Y / 512, "to_coordinate": top,
             "to_value": top / 512}
    block = lambda name: {"type": "minecraft:block", "result_state": f"minecraft:{name}"}
    when = lambda condition, then: {"type": "minecraft:condition", "if_true": condition, "then_run": then}
    patch = lambda low, high: {"type": "minecraft:noise_threshold", "noise": "minecraft:surface", "min_threshold": low,
                               "max_threshold": high}
    sequence = lambda *rules: {"type": "minecraft:sequence", "sequence": list(rules)}
    shallows = {"type": "minecraft:biome", "biome_is": mod("shallows")}
    rules = sequence(
        "minecraft:bedrock_floor",
        when("minecraft:on_floor", sequence(
            when("minecraft:on_ceiling", block("stone")),
            when(shallows, sequence(when(patch(0.35, 9.0), block("gravel")), block("sand"))),
            when(patch(0.3, 9.0), block("clay")),
            when(patch(-9.0, -0.25), block("tuff")),
            block("gravel"))),
        when("minecraft:under_floor", sequence(
            when("minecraft:under_ceiling", block("stone")),
            when(shallows, block("sandstone")),
            block("stone"))),
        when({"type": "minecraft:vertical_gradient", "random_name": "minecraft:deepslate",
              "true_at_and_below": {"absolute": 0}, "false_at_and_above": {"absolute": 8}}, block("deepslate")),
        # Without this the rest of the ground is air.
        block("stone"))
    write(f"{ID}/worldgen/noise_settings/fathoms.json", {
        "sea_level": SEA_LEVEL,
        "default_fluid": "minecraft:water",
        "disable_mob_generation": False,
        "legacy_random_source": False,
        "material_rule": rules,
        "noise": {"min_y": MIN_Y, "height": HEIGHT},
        "noise_router": {
            "chunk_surface_level": 0.0, "continents": layer, "depth": 0.0, "erosion": 0.0, "ridges": 0.0,
            "temperature": 0.0, "vegetation": 0.0, "final_density": final,
        },
        "spawn_target": [],
    })
    climate = lambda low, high: {"temperature": 0.0, "humidity": 0.0, "continentalness": [low, high], "erosion": 0.0,
                                 "depth": 0.0, "weirdness": 0.0, "offset": 0.0}
    write(f"{ID}/dimension/fathoms.json", {
        "type": mod("fathoms"),
        "generator": {
            "type": "minecraft:noise",
            "settings": mod("fathoms"),
            "biome_source": {"type": "minecraft:multi_noise", "biomes": [
                {"biome": mod(name), "parameters": climate(bottom / 512, above / 512)}
                for (name, bottom), above in zip(LAYERS, [1024, *(bottom for _, bottom in LAYERS)])
            ]},
        },
    })
    bed = {"can_set_spawn": "always", "can_sleep": "when_dark", "error_message": {"translate": "block.minecraft.bed.no_sleep"}}
    write(f"{ID}/dimension_type/fathoms.json", {
        "ambient_light": 0.0,
        "attributes": {
            "minecraft:audio/ambient_sounds": {"mood": {"block_search_extent": 8, "offset": 2.0,
                                                        "sound": "minecraft:ambient.cave", "tick_delay": 6000}},
            "minecraft:gameplay/bed_rule": bed,
            "minecraft:gameplay/straw_bed_rule": bed | {"can_set_spawn": "never", "destroy_on_leave": True},
            "minecraft:gameplay/respawn_anchor_works": False,
        },
        "coordinate_scale": 1.0,
        "default_clock": "minecraft:overworld",
        "has_ceiling": False,
        "has_ender_dragon_fight": False,
        "has_skylight": True,
        "height": HEIGHT,
        "logical_height": HEIGHT,
        "min_y": MIN_Y,
        "infiniburn": "#minecraft:infiniburn_overworld",
        "monster_spawn_block_light_limit": 0,
        "monster_spawn_light_level": {"type": "minecraft:uniform", "min_inclusive": 0, "max_inclusive": 7},
        # There is no sky, only ice.
        "skybox": "none",
        "timelines": "#minecraft:in_overworld",
    })


# ---------------------------------------------------------------- biomes

def between(low, high):
    return {"type": "minecraft:uniform", "min_inclusive": low, "max_inclusive": high}


def spawn(name, weight, low, high):
    return {"type": name if ":" in name else f"minecraft:{name}", "weight": weight, "count": low if low == high else between(low, high)}


def biome(name, water, fog, fog_end, ambient, spawns, vegetation, currents=True):
    music = {"max_delay": 24000, "min_delay": 12000, "sound": "minecraft:music.under_water"}
    ores = [f"minecraft:{ore}" for ore in (
        "ore_dirt", "ore_gravel", "ore_granite_upper", "ore_granite_lower", "ore_diorite_upper", "ore_diorite_lower",
        "ore_andesite_upper", "ore_andesite_lower", "ore_tuff", "ore_coal_upper", "ore_coal_lower", "ore_iron_upper",
        "ore_iron_middle", "ore_iron_small", "ore_gold", "ore_gold_lower", "ore_redstone", "ore_redstone_lower", "ore_diamond",
        "ore_diamond_medium", "ore_diamond_large", "ore_diamond_buried", "ore_lapis", "ore_lapis_buried", "ore_copper")]
    write(f"{ID}/worldgen/biome/{name}.json", {
        "has_precipitation": False,
        "temperature": 0.5,
        "downfall": 0.5,
        "effects": {"water_color": water},
        "attributes": {
            "minecraft:audio/background_music": {"default": music, "underwater": music},
            "minecraft:gameplay/natural_mob_spawns": {
                "modifier": "overlay", "argument": {"spawn_costs": {}, "spawns_by_category": spawns}},
            # Also for who looks out of a window.
            "minecraft:visual/fog_color": fog,
            "minecraft:visual/sky_color": fog,
            "minecraft:visual/fog_start_distance": 0.0,
            "minecraft:visual/fog_end_distance": fog_end,
            "minecraft:visual/water_fog_color": fog,
            "minecraft:visual/water_fog_start_distance": 0.0,
            "minecraft:visual/water_fog_end_distance": fog_end,
            "minecraft:visual/ambient_light_color": ambient,
        },
        "carvers": [],
        # The currents come before the ruins, so that none runs through one.
        "features": [[], [], [mod("currents")] if currents else [], [], [], [], ores, [], [], vegetation, [mod("ceiling")]],
    })


def biomes():
    biome("shallows", "#37c8dc", "#0b6f8c", 120.0, "#3c5660", {
        "water_ambient": [spawn("tropical_fish", 25, 8, 8), spawn("pufferfish", 10, 1, 3), spawn("cod", 8, 3, 6)],
        "water_creature": [spawn("dolphin", 2, 1, 2), spawn("nautilus", 5, 1, 1), spawn("squid", 4, 1, 4),
                           spawn(mod("reef_shark"), 5, 1, 3)],
    }, ["minecraft:warm_ocean_vegetation", "minecraft:seagrass_warm", "minecraft:sea_pickle", mod("coral_garden"),
        mod("vent_shallows")], currents=False)
    biome("twilight", "#1d4fa0", "#04162e", 72.0, "#16232e", {
        "monster": [spawn(mod("tiger_shark"), 12, 1, 1)],
        "underground_water_creature": [spawn("glow_squid", 10, 2, 4)],
        "water_ambient": [spawn("cod", 10, 3, 6), spawn("salmon", 10, 1, 5)],
        "water_creature": [spawn("squid", 6, 1, 4), spawn("nautilus", 3, 1, 1),
                           spawn(mod("whale_shark"), 1, 1, 1)],
    }, ["minecraft:seagrass_deep_cold", "minecraft:kelp_cold", mod("kelp_forest"), mod("glow_patch"), mod("glow_patch_rare")])

    biome("deep", "#12306e", "#020a18", 48.0, "#0c141c", {
        "monster": [spawn(mod("snatcher"), 12, 1, 1), spawn(mod("anglerfish"), 12, 1, 1), spawn(mod("great_white_shark"), 2, 1, 1)],
        "underground_water_creature": [spawn("glow_squid", 20, 2, 4)],
        "water_creature": [spawn("nautilus", 3, 1, 1)],
    }, [])
    biome("trench", "#0a1a44", "#01040a", 32.0, "#070b10", {
        "monster": [spawn(mod("snatcher"), 12, 1, 1), spawn(mod("anglerfish"), 12, 1, 1), spawn(mod("great_white_shark"), 2, 1, 1),
                    spawn(mod("giant_eel"), 30, 1, 1), spawn(mod("leviathan"), 3, 1, 1)],
        "underground_water_creature": [spawn("glow_squid", 10, 1, 2)],
    }, [])
    write(f"{ID}/worldgen/feature/ceiling.json", {"type": "minecraft:fill_layer", "height": SEA_LEVEL - MIN_Y,
                                                  "state": {"id": mod("ice_ceiling")}})
    write(f"{ID}/worldgen/placed_feature/ceiling.json", {"feature": mod("ceiling"), "placement": []})

    here = [{"type": "minecraft:in_square"}, {"type": "minecraft:heightmap", "heightmap": "OCEAN_FLOOR"}]
    in_water = {"type": "minecraft:block_predicate_filter",
                "predicate": {"type": "minecraft:matching_blocks", "blocks": "minecraft:water"}}
    rooted = {"type": "minecraft:biome"}
    placed = lambda name, feature, *placement: write(f"{ID}/worldgen/placed_feature/{name}.json",
                                                     {"feature": feature, "placement": list(placement)})
    spread = {"type": "minecraft:trapezoid", "min": -7, "max": 7, "plateau": 0}
    around = {"type": "minecraft:offset", "x": spread, "y": {"type": "minecraft:trapezoid", "min": 0, "max": 0, "plateau": 0},
              "z": spread}
    floor = {"type": "minecraft:heightmap", "heightmap": "OCEAN_FLOOR"}
    placed("coral_garden", "minecraft:warm_ocean_vegetation", {"type": "minecraft:rarity_filter", "chance": 5},
           {"type": "minecraft:in_square"}, {"type": "minecraft:count", "count": 5}, around, floor, in_water, rooted)
    placed("kelp_forest", "minecraft:kelp", {"type": "minecraft:rarity_filter", "chance": 3}, {"type": "minecraft:in_square"},
           {"type": "minecraft:count", "count": 24}, around, floor, in_water, rooted)
    write(f"{ID}/worldgen/feature/glow_lichen.json", {
        "type": "minecraft:simple_block",
        "to_place": {"id": "minecraft:sea_pickle", "properties": {"pickles": "3", "waterlogged": "true"}}})
    # Nothing that grows gives light below the Twilight, and little does near its end. Only ruins do.
    for name, chance, deepest in (("glow_patch", 4, 220), ("glow_patch_rare", 12, 300)):
        placed(name, mod("glow_lichen"), {"type": "minecraft:rarity_filter", "chance": chance}, {"type": "minecraft:in_square"},
               {"type": "minecraft:count", "count": 14}, around,
               {"type": "minecraft:surface_water_depth_filter", "max_water_depth": deepest}, floor, in_water, rooted)
    # A vent: soul sand with bubbles all the way up, which is what soul sand does to water anyway.
    write(f"{ID}/worldgen/feature/vent.json", {
        "type": "minecraft:block_column", "direction": "up", "prioritize_tip": False,
        "allowed_placement": {"type": "minecraft:matching_blocks", "blocks": "minecraft:water"},
        "layers": [
            {"height": 1, "provider": {"id": "minecraft:soul_sand"}},
            {"height": 1000, "provider": {"id": "minecraft:bubble_column", "properties": {"drag": "false"}}},
        ]})
    placed("vent_shallows", mod("vent"), {"type": "minecraft:rarity_filter", "chance": 9}, *here, in_water, rooted)
    # Warm currents, always one down and one up beside each other. Each column starts at its own floor.
    # They are apart by as much in both directions, because older versions only know one distance for both.
    ways = []
    for block, drag, side in (("magma_block", "true", -3), ("soul_sand", "false", 3)):
        across = lambda middle: {"type": "minecraft:uniform", "min_inclusive": middle - 1, "max_inclusive": middle + 1}
        ways.append({
            "feature": {
                "type": "minecraft:block_column", "direction": "up", "prioritize_tip": False,
                "allowed_placement": {"type": "minecraft:matching_blocks", "blocks": "minecraft:water"},
                "layers": [{"height": 1, "provider": {"id": f"minecraft:{block}"}},
                           {"height": 1000, "provider": {"id": "minecraft:bubble_column", "properties": {"drag": drag}}}]},
            "placement": [{"type": "minecraft:offset", "x": across(side), "y": 0, "z": across(side)}, floor, in_water]})
    write(f"{ID}/worldgen/feature/currents.json", {
        "type": "minecraft:random_boolean_selector", "feature_true": ways[0], "feature_false": ways[1]})
    # Often enough to hit all nine blocks of both.
    placed("currents", mod("currents"), {"type": "minecraft:rarity_filter", "chance": 24}, *here, in_water, rooted,
           {"type": "minecraft:count", "count": 160})


# ---------------------------------------------------------------- ruins

class Template:
    def __init__(self, x, y, z):
        self.size = (x, y, z)
        self.blocks = {}

    def set(self, x, y, z, block, nbt=None, **properties):
        self.blocks[x, y, z] = (f"minecraft:{block}", tuple(sorted(properties.items())), nbt)

    def fill(self, xs, ys, zs, block, **properties):
        for x in xs:
            for y in ys:
                for z in zs:
                    self.set(x, y, z, block(x, y, z) if callable(block) else block, **properties)

    def save(self, name):
        palette = []
        blocks = []
        for (x, y, z), (block, properties, nbt) in sorted(self.blocks.items(), key=lambda e: (e[0][1], e[0][2], e[0][0])):
            if (block, properties) not in palette:
                palette.append((block, properties))
            entry = {"pos": [x, y, z], "state": palette.index((block, properties))}
            if nbt:
                entry["nbt"] = nbt
            blocks.append(entry)
        states = [{"id": block} | ({"properties": dict(properties)} if properties else {}) for block, properties in palette]
        root = {"size": list(self.size), "palette": states, "blocks": blocks, "entities": []}
        for version, data_version in DATA_VERSIONS.items():
            file = data_folder(version) / f"{ID}/structure/{name}.nbt"
            file.parent.mkdir(parents=True, exist_ok=True)
            # No time in it, so that the same ruins give the same file.
            content = nbt_value(older.structure(root, data_version, version))
            file.write_bytes(gzip.compress(b"\x0a\x00\x00" + content, mtime=0))


def nbt_text(text):
    return struct.pack(">H", len(text.encode())) + text.encode()


def nbt_type(value):
    return {int: 3, str: 8, list: 9, dict: 10}[type(value)]


def nbt_value(value):
    if isinstance(value, int):
        return struct.pack(">i", value)
    if isinstance(value, str):
        return nbt_text(value)
    if isinstance(value, list):
        kind = nbt_type(value[0]) if value else 0
        return struct.pack(">bi", kind, len(value)) + b"".join(nbt_value(entry) for entry in value)
    return b"".join(struct.pack(">b", nbt_type(entry)) + nbt_text(name) + nbt_value(entry) for name, entry in value.items()) + b"\0"


STONE = ["stone_bricks"] * 5 + ["mossy_stone_bricks"] * 4 + ["cracked_stone_bricks"] * 3
DEEP = ["deepslate_bricks"] * 5 + ["cracked_deepslate_bricks"] * 3 + ["dark_prismarine"] * 2 + ["deepslate_tiles"] * 2


def chest(loot):
    return {"id": "minecraft:chest", "LootTable": mod(f"chests/{loot}")}


def ruin(name, walls, loot, seed, portal=False, broken=False):
    """A flooded ground floor with arches to swim in through, and above it a room you enter through a hole in its floor."""
    rng = random.Random(seed)
    wall = lambda *_: rng.choice(walls)
    t = Template(11, 13, 11)
    inner, outer = range(2, 9), range(1, 10)
    t.fill(range(11), [0], range(11), wall)
    t.fill(outer, [1, 2, 3], outer, "water")
    for x in (1, 9):
        for z in (1, 9):
            t.fill([x], [1, 2, 3], [z], wall)
    for i in (2, 8):
        for side in (1, 9):
            t.fill([i], [1, 2, 3], [side], wall)
            t.fill([side], [1, 2, 3], [i], wall)
    for i in range(3, 8):
        for side in (1, 9):
            t.set(i, 3, side, wall())
            t.set(side, 3, i, wall())
    # Two of the four sides can have rubble, but there is always a way in.
    for x, z in ((3, 1), (4, 1), (9, 6)):
        if rng.random() < 0.6:
            t.set(x, 1, z, wall())
    t.fill(outer, [4], outer, wall)
    t.fill([2, 3], [4], [2, 3], "water")
    t.fill(outer, [5, 6, 7, 8], outer, wall)
    inside = "water" if broken else "air"
    t.fill(inner, [5, 6, 7, 8], inner, inside)
    t.fill(outer, [9], outer, wall)
    t.fill(inner, [10], inner, wall)
    t.fill(range(4, 7), [11], range(4, 7), wall)
    for i in (4, 5, 6):
        for y in (6, 7):
            for side in (1, 9):
                # With a portal, its frame stands right in front of one window.
                t.set(i, y, side, "water" if broken else "glass")
                t.set(side, y, i, "water" if broken else "glass")
    # What is left of an outer wall.
    for x in (0, 10):
        for z in (0, 10):
            t.fill([x], range(1, rng.randint(3, 7)), [z], wall)
    for i in (2, 5, 8):
        for side in (0, 10):
            if rng.random() < 0.5:
                t.set(i, 1, side, wall())
            if rng.random() < 0.5:
                t.set(side, 1, i, wall())
    wet = "true" if broken else "false"
    if broken:
        # The roof fell in, so there is no air left.
        for x in range(3, 10):
            for z in range(4, 10):
                for y in (8, 9, 10, 11):
                    if rng.random() < (0.85 if x > 4 and z > 5 else 0.4) and (x, y, z) in t.blocks:
                        t.set(x, y, z, "water")
        for _ in range(9):
            t.set(rng.randint(5, 8), 5, rng.randint(5, 8), wall())
    else:
        t.set(5, 8, 4, "lantern", hanging="true", waterlogged="false")
        t.set(8, 5, 2, "campfire", facing="north", lit="true", signal_fire="false", waterlogged="false")
        t.set(8, 5, 4, "barrel", nbt={"id": "minecraft:barrel", "LootTable": mod("chests/supplies")}, facing="up", open="false")
        t.set(2, 5, 8, "decorated_pot", facing="north", cracked="false", waterlogged="false")
    if loot:
        t.set(8, 5, 5 if not broken else 3, "chest", nbt=chest(loot), facing="west", type="single", waterlogged=wet)
    if portal:
        ring(t, 4, 4, 7, set())
        for x in (5, 6):
            for y in (5, 6, 7):
                t.blocks[x, y, 7] = (mod("portal"), (("axis", "x"), ("waterlogged", "false")), None)
    t.save(name)


def ring(t, x, y, z, missing):
    """4 wide and 5 high, as the smallest Nether portal."""
    for dx in range(4):
        for dy in range(5):
            if (dx in (0, 3) or dy in (0, 4)) and (dx, dy) not in missing:
                corner = dx in (0, 3) and dy in (0, 4)
                t.set(x + dx, y + dy, z, "dark_prismarine" if corner else "prismarine_bricks")


def broken_portal(name, walls, seed, missing):
    rng = random.Random(seed)
    wall = lambda *_: rng.choice(walls)
    t = Template(13, 8, 11)
    for x in range(13):
        for z in range(11):
            edge = min(x, 12 - x) + min(z, 10 - z)
            if edge > 2 or (edge > 0 and rng.random() < 0.6):
                t.set(x, 0, z, wall())
                for y in range(1, 7):
                    t.set(x, y, z, "water")
    t.fill(range(3, 10), [0], range(3, 8), lambda *_: rng.choice(["prismarine_bricks", "prismarine", *walls[:4]]))
    ring(t, 4, 0, 5, missing)
    for x, z in ((1, 1), (11, 1), (1, 9), (11, 9)):
        t.fill([x], range(0, rng.randint(2, 6)), [z], wall)
    for x in range(2, 11):
        if rng.random() < 0.55:
            t.fill([x], range(1, rng.randint(2, 4)), [9], wall)
    t.set(9, 1, 7, "chest", nbt=chest("broken_portal"), facing="north", type="single", waterlogged="true")
    t.set(3, 1, 3, "prismarine_slab", type="bottom", waterlogged="true")
    t.set(8, 1, 3, "prismarine_brick_slab", type="bottom", waterlogged="true")
    t.set(2, 1, 6, "sea_lantern")
    t.save(name)


def structure(name, pools, biomes, spacing, separation, salt):
    write(f"{ID}/worldgen/template_pool/{name}.json", {"fallback": "minecraft:empty", "elements": [
        {"weight": weight, "element": {"element_type": "minecraft:single_pool_element", "location": mod(template),
                                       "processors": {"processors": []}, "projection": "rigid"}}
        for template, weight in pools]})
    write(f"{ID}/worldgen/structure/{name}.json", {
        "type": "minecraft:jigsaw", "biomes": biomes, "step": "surface_structures", "terrain_adaptation": "beard_thin",
        "spawn_overrides": {"monster": {"bounding_box": "piece", "spawns": []}}, "start_pool": mod(name), "size": 1,
        "start_height": {"absolute": 0}, "project_start_to_heightmap": "OCEAN_FLOOR_WG", "max_distance_from_center": 80,
        "use_expansion_hack": False, "liquid_settings": "ignore_waterlogging"})
    return {"structure": mod(name), "weight": 1}, {"type": "minecraft:random_spread", "spacing": spacing,
                                                   "separation": separation, "salt": salt}


def ruins():
    ruin("ruin/arrival", STONE, "arrival", 1, portal=True)
    ruin("ruin/arrival_deep", DEEP, "twilight", 11, portal=True)
    ruin("ruin/shallows_1", STONE, "shallows", 2)
    ruin("ruin/shallows_2", STONE, "shallows", 3)
    ruin("ruin/shallows_flooded", STONE, "shallows", 4, broken=True)
    ruin("ruin/twilight_1", DEEP, "twilight", 5)
    ruin("ruin/twilight_2", DEEP, "twilight", 6)
    ruin("ruin/twilight_flooded", DEEP, "twilight", 7, broken=True)
    broken_portal("portal/cold_1", STONE, 8, {(3, 4), (3, 3), (2, 4), (3, 2)})
    broken_portal("portal/cold_2", STONE, 9, {(0, 4), (0, 3), (1, 4), (3, 2)})
    sand = ["cut_sandstone"] * 4 + ["sandstone"] * 4 + ["chiseled_sandstone", "smooth_sandstone"]
    broken_portal("portal/warm_1", sand, 10, {(3, 4), (3, 3), (2, 4), (0, 2)})

    shallows, spread = structure("ruin_shallows", [("ruin/shallows_1", 3), ("ruin/shallows_2", 3), ("ruin/shallows_flooded", 2)],
                                 mod("shallows"), 7, 3, 561237811)
    twilight, _ = structure("ruin_twilight", [("ruin/twilight_1", 3), ("ruin/twilight_2", 3), ("ruin/twilight_flooded", 2)],
                            mod("twilight"), 7, 3, 561237811)
    deep, _ = structure("ruin_deep", [("ruin/twilight_1", 1), ("ruin/twilight_2", 1), ("ruin/twilight_flooded", 4)],
                        "#" + mod("dark"), 7, 3, 561237811)
    write(f"{ID}/tags/worldgen/biome/dark.json", {"values": [mod("deep"), mod("trench")]})
    write(f"{ID}/worldgen/structure_set/ruins.json", {"structures": [shallows, twilight, deep], "placement": spread})
    cold, spread = structure("broken_portal_cold", [("portal/cold_1", 1), ("portal/cold_2", 1)],
                             "#minecraft:has_structure/ocean_ruin_cold", 28, 10, 902417733)
    warm, _ = structure("broken_portal_warm", [("portal/warm_1", 1)], "#minecraft:has_structure/ocean_ruin_warm", 28, 10, 902417733)
    write(f"{ID}/worldgen/structure_set/broken_portals.json", {"structures": [cold, warm], "placement": spread})
    write(f"{ID}/tags/worldgen/structure/broken_portal.json", {"values": [mod("broken_portal_cold"), mod("broken_portal_warm")]})
    write(f"{ID}/tags/worldgen/structure/ruin.json", {"values": [mod("ruin_shallows"), mod("ruin_twilight"), mod("ruin_deep")]})


# ---------------------------------------------------------------- loot

def item(name, weight=1, low=1, high=1, *more):
    entry = {"type": "minecraft:item", "name": name if ":" in name else f"minecraft:{name}", "weight": weight}
    modifiers = list(more)
    if high > 1:
        modifiers.insert(0, {"type": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": low, "max": high}})
    if modifiers:
        entry["modifier"] = modifiers if len(modifiers) > 1 else modifiers[0]
    return entry


def pool(low, high, *entries):
    return {"rolls": low if low == high else {"type": "minecraft:uniform", "min": low, "max": high}, "entries": list(entries)}


def table(name, *pools):
    write(f"{ID}/loot_table/chests/{name}.json", {"type": "minecraft:chest", "pools": list(pools),
                                                  "random_sequence": mod(f"chests/{name}")})


def loot():
    treasure_map = json.loads("""{"type": "minecraft:item", "name": "minecraft:buried_treasure_map", "modifier": [
        {"type": "minecraft:exploration_map", "decoration": "minecraft:red_x", "destination": "#minecraft:on_treasure_maps",
         "skip_existing_chunks": false, "zoom": 1},
        {"type": "minecraft:filtered", "item_filter": {"predicates": {"minecraft:map_id": {}}},
         "on_fail": {"type": "minecraft:discard"}}]}""")
    enchanted = {"type": "minecraft:enchant_randomly", "options": "#minecraft:on_random_loot"}
    breathing = {"type": "minecraft:set_potion", "id": "minecraft:water_breathing"}
    table("broken_portal", pool(1, 1, treasure_map), pool(1, 1, item("prismarine_bricks", 1, 4, 6)),
          # For a lantern before the first dive.
          pool(1, 1, item("prismarine_crystals", 1, 1, 3)),
          pool(2, 4, item("dried_kelp", 10, 4, 9), item("leather", 8, 2, 5), item("glass", 6, 2, 4), item("coal", 8, 1, 4),
               item("gold_nugget", 8, 1, 6), item("emerald", 2), item("potion", 3, 1, 1, breathing)))
    table("arrival", pool(1, 1, item("dried_kelp_block", 1, 2, 4)), pool(1, 1, item("leather", 1, 4, 8)),
          pool(2, 3, item("cooked_cod", 5, 2, 5), item("glass", 3, 2, 5), item("potion", 2, 1, 1, breathing)))
    table("supplies", pool(2, 4, item("cooked_cod", 8, 1, 4), item("dried_kelp", 8, 3, 8), item("charcoal", 6, 1, 4),
                           item("torch", 6, 2, 6), item("stick", 4, 1, 4), item("bowl", 2)))
    table("shallows", pool(3, 6, item("gold_nugget", 8, 2, 8), item("iron_ingot", 8, 1, 4), item("copper_ingot", 10, 2, 7),
                           item("leather", 8, 1, 4), item("glass", 5, 2, 5), item("emerald", 4, 1, 3), item("lapis_lazuli", 5, 2, 7),
                           item("prismarine_shard", 6, 2, 5)),
          pool(1, 1, item("book", 4, 1, 1, enchanted), item("potion", 4, 1, 1, breathing), item("nautilus_shell", 3), item(mod("diving_lantern"), 2),
               item("fishing_rod", 3, 1, 1, enchanted)))
    table("twilight", pool(4, 7, item("gold_ingot", 8, 1, 5), item("iron_ingot", 10, 2, 6), item("copper_ingot", 8, 4, 10),
                           item("emerald", 6, 2, 5), item("diamond", 4, 1, 2), item("prismarine_crystals", 6, 2, 6),
                           item("prismarine_bricks", 5, 2, 6), item("lapis_lazuli", 5, 4, 12)),
          pool(1, 2, item("book", 6, 1, 1, enchanted), item("nautilus_shell", 5, 1, 2), item("golden_apple", 3),
               item("potion", 3, 1, 1, breathing), item("heart_of_the_sea", 1)))


# ---------------------------------------------------------------- rules and looks

CREATURES = {"reef_shark": "Reef Shark", "tiger_shark": "Tiger Shark", "great_white_shark": "Great White Shark", "whale_shark": "Whale Shark",
             "snatcher": "Snatcher", "anglerfish": "Anglerfish", "giant_eel": "Giant Eel",
             "leviathan": "Leviathan"}


def rules():
    for name, effects in (("pressure", "hurt"), ("cold", "freezing")):
        write(f"{ID}/damage_type/{name}.json", {"message_id": f"{ID}.{name}", "exhaustion": 0.0, "scaling": "never",
                                                "effects": effects})
    both = {"values": [mod("pressure"), mod("cold")]}
    for tag in ("bypasses_armor", "bypasses_enchantments", "no_knockback"):
        write(f"minecraft/tags/damage_type/{tag}.json", both)
    # For the Damage Types mod, if it is there: its frost resistance helps against cold.
    write("damagetypes/tags/damage_type/frost.json", {"values": [mod("cold")]})
    write("damagetypes/tags/damage_type/untyped.json", {"values": [mod("pressure")]})
    write(f"{ID}/tags/block/portal_frame.json", {"values": [
        "minecraft:prismarine", "minecraft:prismarine_bricks", "minecraft:dark_prismarine"]})
    write("minecraft/tags/block/portals.json", {"values": [mod("portal")]})
    for gear, (_, _, _, repair) in SETS.items():
        write(f"{ID}/tags/item/repairs_{gear}_gear.json", {"values": [repair]})
    pieces = {"mask": ("head_armor", "leather_helmet", ["KKK", "KLK", "GGG"]),
              "suit": ("chest_armor", "leather_chestplate", ["KLK", "KKK", "KKK"]),
              "leggings": ("leg_armor", "leather_leggings", ["KKK", "KLK", "K K"]),
              "flippers": ("foot_armor", "leather_boots", ["KLK", "K K"])}
    lanterns = {
        "diving_lantern": ("prismarine_crystals", {
            "type": "minecraft:crafting_shaped", "pattern": [" C ", "GPG", " C "],
            "key": {"C": "minecraft:copper_ingot", "G": "minecraft:glass", "P": "minecraft:prismarine_crystals"}}),
        # A lens in front of the same light.
        "bullseye_lantern": ("amethyst_shard", {
            "type": "minecraft:crafting_shapeless",
            "ingredients": [mod("diving_lantern"), "minecraft:amethyst_shard", "minecraft:copper_ingot"]})}
    for name, (unlocked_by, recipe) in lanterns.items():
        write(f"{ID}/recipe/{name}.json", recipe | {"category": "equipment", "result": {"id": mod(name)}})
        write(f"{ID}/advancement/recipes/{name}.json", {
            "parent": "minecraft:recipes/root",
            "criteria": {"has_part": {"trigger": "minecraft:inventory_changed",
                                      "conditions": {"items": [{"items": f"minecraft:{unlocked_by}"}]}},
                         "has_the_recipe": {"trigger": "minecraft:recipe_unlocked", "conditions": {"recipes": mod(name)}}},
            "requirements": [["has_the_recipe", "has_part"]], "rewards": {"recipes": [mod(name)]}})
        asset(f"items/{name}", {"model": {"type": "minecraft:model", "model": mod(f"item/{name}")}})
        asset(f"models/item/{name}", {"parent": "minecraft:item/generated", "textures": {"layer0": mod(f"item/{name}")}})
    for piece, (tag, leather, pattern) in pieces.items():
        name = f"kelp_{piece}"
        worn = {"mask": "helmet", "flippers": "boots"}.get(piece, piece)
        write(f"minecraft/tags/item/{tag}.json", {"values": [mod(f"{gear}_{piece}") for gear in SETS] + [mod(f"{metal}_diving_{worn}") for metal in SUITS]})
        key = {"K": "minecraft:dried_kelp", "L": f"minecraft:{leather}"} | ({"G": "minecraft:glass"} if piece == "mask" else {})
        write(f"{ID}/recipe/{name}.json", {"type": "minecraft:crafting_shaped", "category": "equipment", "group": "kelp_gear",
                                           "key": key, "pattern": pattern, "result": {"id": mod(name)}})
        write(f"{ID}/advancement/recipes/{name}.json", {
            "parent": "minecraft:recipes/root",
            "criteria": {"has_kelp": {"trigger": "minecraft:inventory_changed",
                                      "conditions": {"items": [{"items": "minecraft:dried_kelp"}]}},
                         "has_the_recipe": {"trigger": "minecraft:recipe_unlocked", "conditions": {"recipes": mod(name)}}},
            "requirements": [["has_the_recipe", "has_kelp"]], "rewards": {"recipes": [mod(name)]}})
        asset(f"items/{name}", {"model": {"type": "minecraft:model", "model": mod(f"item/{name}")}})
        asset(f"models/item/{name}", {"parent": "minecraft:item/generated", "textures": {"layer0": mod(f"item/{name}")}})
        for gear, (_, before, parts, _) in SETS.items():
            if before:
                better(f"{gear}_{piece}", mod(f"{before}_{piece}"), parts)
    suits()
    for name in MATERIALS:
        asset(f"items/{name}", {"model": {"type": "minecraft:model", "model": mod(f"item/{name}")}})
        asset(f"models/item/{name}", {"parent": "minecraft:item/generated", "textures": {"layer0": mod(f"item/{name}")}})
    for gear in SETS:
        asset(f"equipment/{gear}", {"layers": {"humanoid": [{"texture": mod(gear)}], "humanoid_leggings": [{"texture": mod(gear)}]}})
    asset("blockstates/portal", {"variants": {f"axis={axis}": {"model": mod(f"block/portal_{axis}")} for axis in "xz"}})
    for axis, low, high, faces in (("x", [0, 0, 6], [16, 16, 10], ("north", "south")), ("z", [6, 0, 0], [10, 16, 16], ("east", "west"))):
        asset(f"models/block/portal_{axis}", {
            "textures": {"particle": mod("block/portal"), "portal": mod("block/portal")},
            "elements": [{"from": low, "to": high, "faces": {face: {"uv": [0, 0, 16, 16], "texture": "#portal"} for face in faces}}]})
    asset("blockstates/ice_ceiling", {"variants": {"": {"model": mod("block/ice_ceiling")}}})
    # No sides, because nobody sees them and the ceiling is everywhere.
    asset("models/block/ice_ceiling", {
        "textures": {"particle": "minecraft:block/packed_ice", "ice": "minecraft:block/packed_ice"},
        "elements": [{"from": [0, 0, 0], "to": [16, 16, 16], "faces": {face: {"texture": "#ice"} for face in ("down", "up")}}]})
    asset("lang/en_us", {
        "block.scryhatfathoms.ice_ceiling": "Ice Ceiling",
        "block.scryhatfathoms.portal": "Ocean Portal",
        **{f"item.scryhatfathoms.{gear}_{piece}": f"{title} {piece.title()}" for gear, (title, *_) in SETS.items()
           for piece in ("mask", "suit", "leggings", "flippers")},
        **{f"item.scryhatfathoms.{name}": title for name, (title, _) in MATERIALS.items()},
        **{f"item.scryhatfathoms.gear.{name}": use for name, (_, use) in MATERIALS.items()},
        **{f"item.scryhatfathoms.{metal}_diving_{piece}": f"{title} Diving {piece.title()}" for metal, (title, *_) in SUITS.items()
           for piece in ("helmet", "suit", "leggings", "boots")},
        "item.scryhatfathoms.gear.suit.depth": "Holds at any depth until it wears out",
        "item.scryhatfathoms.gear.suit.set": "Only works as a full set, and wears down as one",
        "item.scryhatfathoms.gear.suit.tank": "Tank with %s minutes of air",
        "item.scryhatfathoms.gear.suit.coal": "Burns coal from your inventory against the cold",
        "item.scryhatfathoms.gear.suit.heavy": "Too heavy to swim. Hold jump to rise",
        "message.scryhatfathoms.suit.creaking": "Your suit creaks. Half of it is worn down",
        "message.scryhatfathoms.suit.cracked": "The window of your suit cracks!",
        "message.scryhatfathoms.suit.leaking": "Water is leaking into your suit!",
        "message.scryhatfathoms.suit.flooded": "Your suit is flooded!",
        "message.scryhatfathoms.suit.coal": "No coal left. Your suit is getting cold",
        "message.scryhatfathoms.suit.repair": "You can only repair your suit in air",
        "message.scryhatfathoms.suit.riptide": "Your suit is too heavy for Riptide",
        "item.scryhatfathoms.diving_lantern": "Diving Lantern",
        "item.scryhatfathoms.bullseye_lantern": "Bullseye Lantern",
        "item.scryhatfathoms.gear.light": "Lights up the water around you",
        "item.scryhatfathoms.gear.fades": "Weaker the deeper you dive",
        "item.scryhatfathoms.gear.beam": "Lights up what you look at, up to %s blocks away",
        "item.scryhatfathoms.gear.depth": "Holds to %s blocks deep",
        "item.scryhatfathoms.gear.weakest": "Your weakest piece counts, and you need all four",
        "item.scryhatfathoms.gear.warmth": "Cold builds up %s%% slower",
        "item.scryhatfathoms.gear.air": "Uses %s%% less air",
        "item.scryhatfathoms.gear.tank": "Tank with %s more seconds of air",
        "item.scryhatfathoms.gear.hunger": "Swimming costs %s%% less hunger",
        "item.scryhatfathoms.gear.swimming": "%s%% faster swimming",
        **{f"entity.scryhatfathoms.{name}": title for name, title in CREATURES.items()},
        **{f"item.scryhatfathoms.{name}_spawn_egg": f"{title} Spawn Egg" for name, title in CREATURES.items()},
        "commands.scryhatfathoms.creature.show": "%s %s: %s (usually %s)",
        "commands.scryhatfathoms.creature.change": "%s %s is now %s",
        "biome.scryhatfathoms.shallows": "Shallows",
        "biome.scryhatfathoms.twilight": "Twilight",
        "dimension.scryhatfathoms.fathoms": "Fathoms",
        "death.attack.scryhatfathoms.pressure": "%1$s was crushed by the deep",
        "death.attack.scryhatfathoms.pressure.player": "%1$s was crushed by the deep while fighting %2$s",
        "death.attack.scryhatfathoms.cold": "%1$s got too cold in the deep",
        "death.attack.scryhatfathoms.cold.player": "%1$s got too cold in the deep while fighting %2$s",
        "message.scryhatfathoms.pressure": "Too deep! You are %s blocks down, and your gear holds to %s",
        "message.scryhatfathoms.cold": "You are getting cold. Warm up by a fire in an air pocket",
        "message.scryhatfathoms.ring.broken": "The ring has gaps. Fill them with prismarine",
        "message.scryhatfathoms.ring.wrong_place": "Nothing happens. This only works in the Overworld",
    })


# What creatures leave, and what it says about its use.
MATERIALS = {"shark_skin": ("Shark Skin", "Two and a piece of Kelp gear, at a smithing table"),
             "snatcher_hide": ("Snatcher Hide", "With a lure and a piece of Sharkskin gear, at a smithing table"),
             "anglerfish_lure": ("Anglerfish Lure", "With a hide and a piece of Sharkskin gear, at a smithing table"),
             "leviathan_scale": ("Leviathan Scale", "Two and a piece of Deepglow gear, at a smithing table")}

# The swimming gear: what to call it, the set it is made from, what to add to that, and what repairs it.
SETS = {"kelp": ("Kelp", None, None, "minecraft:dried_kelp"),
        "sharkskin": ("Sharkskin", "kelp", (mod("shark_skin"), mod("shark_skin")), mod("shark_skin")),
        "deepglow": ("Deepglow", "sharkskin", (mod("anglerfish_lure"), mod("snatcher_hide")), mod("snatcher_hide")),
        "abyssal": ("Abyssal", "deepglow", (mod("leviathan_scale"), mod("leviathan_scale")), mod("leviathan_scale"))}


def better(name, base, parts):
    """At a smithing table, so enchantments stay."""
    write(f"{ID}/recipe/{name}.json", {"type": "minecraft:smithing_transform", "template": parts[0], "base": base, "addition": parts[1],
                                       "result": {"id": mod(name)}})
    write(f"{ID}/advancement/recipes/{name}.json", {
        "parent": "minecraft:recipes/root",
        "criteria": {"has_part": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": parts[1]}]}},
                     "has_the_recipe": {"trigger": "minecraft:recipe_unlocked", "conditions": {"recipes": mod(name)}}},
        "requirements": [["has_the_recipe", "has_part"]], "rewards": {"recipes": [mod(name)]}})
    asset(f"items/{name}", {"model": {"type": "minecraft:model", "model": mod(f"item/{name}")}})
    asset(f"models/item/{name}", {"parent": "minecraft:item/generated", "textures": {"layer0": mod(f"item/{name}")}})


# The metal suits: what to call them, the block to make them from and the ingot to repair them with.
SUITS = {"copper": ("Copper", "minecraft:copper_block", "minecraft:copper_ingot"), "iron": ("Iron", "minecraft:iron_block", "minecraft:iron_ingot"),
         # These two are made from the suit before them.
         "diamond": ("Diamond", None, "minecraft:diamond"), "netherite": ("Netherite", None, "minecraft:netherite_ingot")}


def suits():
    for metal, (_, block, ingot) in SUITS.items():
        write(f"{ID}/tags/item/repairs_{metal}_diving_suit.json", {"values": [ingot]})
        patterns = {"helmet": ["MMM", "MGM", " S "], "suit": ["M M", "MSM", "MMM"], "leggings": ["MMM", "MSM", "M M"], "boots": ["MSM", "M M"]}
        for piece, pattern in patterns.items():
            name = f"{metal}_diving_{piece}"
            recipe = {"type": "minecraft:crafting_shaped", "category": "equipment", "group": f"{metal}_diving_suit", "pattern": pattern,
                      "key": {"M": block, "S": mod("shark_skin")} | ({"G": "minecraft:glass"} if piece == "helmet" else {})}
            part = mod("shark_skin")
            if metal == "diamond":
                part = mod(f"iron_diving_{piece}")
                recipe |= {"pattern": [" D ", "DID", " D "], "key": {"D": ingot, "I": part}}
            elif metal == "netherite":
                part = mod(f"diamond_diving_{piece}")
                recipe = {"type": "minecraft:smithing_transform", "template": "minecraft:netherite_upgrade_smithing_template", "base": part,
                          "addition": ingot}
            write(f"{ID}/recipe/{name}.json", recipe | {"result": {"id": mod(name)}})
            write(f"{ID}/advancement/recipes/{name}.json", {
                "parent": "minecraft:recipes/root",
                "criteria": {"has_part": {"trigger": "minecraft:inventory_changed",
                                          "conditions": {"items": [{"items": part}]}},
                             "has_the_recipe": {"trigger": "minecraft:recipe_unlocked", "conditions": {"recipes": mod(name)}}},
                "requirements": [["has_the_recipe", "has_part"]], "rewards": {"recipes": [mod(name)]}})
            asset(f"items/{name}", {"model": {"type": "minecraft:model", "model": mod(f"item/{name}")}})
            asset(f"models/item/{name}", {"parent": "minecraft:item/generated", "textures": {"layer0": mod(f"item/{name}")}})
        layer = [{"texture": mod(f"{metal}_diving_suit")}]
        asset(f"equipment/{metal}_diving_suit", {"layers": {"humanoid": layer, "humanoid_leggings": layer}})


def creatures():
    """Their shapes and textures are in scripts/creatures.py."""
    for tag in ("aquatic", "can_breathe_under_water"):
        write(f"minecraft/tags/entity_type/{tag}.json", {"values": [mod(name) for name in CREATURES]})
    for name, drop, most in (("reef_shark", "minecraft:bone", 1), ("tiger_shark", "minecraft:bone", 2), ("great_white_shark", "minecraft:bone", 5),
                             ("whale_shark", "minecraft:bone", 4), ("snatcher", "minecraft:ink_sac", 3),
                             ("anglerfish", "minecraft:prismarine_crystals", 2), ("giant_eel", "minecraft:leather", 3),
                             ("leviathan", "minecraft:nautilus_shell", 5)):
        # What to make gear from: 4 to 6 skins or scales, so that two Great White Sharks or Leviathans are enough for a whole set.
        part = {"tiger_shark": ("shark_skin", 1, 2), "great_white_shark": ("shark_skin", 4, 6), "snatcher": ("snatcher_hide", 1, 1), "anglerfish": ("anglerfish_lure", 1, 1),
                "leviathan": ("leviathan_scale", 4, 6)}.get(name)
        drops = [(drop, 1, most)] + ([(mod(part[0]), *part[1:])] if part else [])
        write(f"{ID}/loot_table/entities/{name}.json", {"type": "minecraft:entity", "random_sequence": mod(f"entities/{name}"), "pools": [
            {"rolls": 1, "entries": [{"type": "minecraft:item", "name": drop, "modifier": [
                {"type": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": least, "max": most}},
                {"type": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting",
                 "count": {"type": "minecraft:uniform", "min": 0, "max": 1}}]}]} for drop, least, most in drops]})
        egg = f"{name}_spawn_egg"
        asset(f"items/{egg}", {"model": {"type": "minecraft:model", "model": mod(f"item/{egg}")}})
        asset(f"models/item/{egg}", {"parent": "minecraft:item/generated", "textures": {"layer0": mod(f"item/{egg}")}})


def asset(path, data):
    file = OUT.parent / f"assets/{ID}/{path}.json"
    file.parent.mkdir(parents=True, exist_ok=True)
    file.write_text(json.dumps(data, indent="\t", ensure_ascii=False) + "\n")


if __name__ == "__main__":
    # So that nothing stays from before.
    for folder in map(data_folder, DATA_VERSIONS):
        shutil.rmtree(folder, ignore_errors=True)
    rules()
    creatures()
    terrain()
    biomes()
    ruins()
    loot()
