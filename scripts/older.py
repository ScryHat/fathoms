"""Turns the files that generate.py writes, which are in the format of Minecraft 26.4, into what older versions read."""
import json


def is_older(version, than):
    return tuple(map(int, version.split("."))) < tuple(map(int, than.split(".")))


def state(value):
    """A block state, which was spelled with capitals."""
    if isinstance(value, str):
        return {"Name": value}
    return {"Name": value["id"]} | ({"Properties": value["properties"]} if "properties" in value else {})


def provider(value):
    return {"type": "minecraft:simple_state_provider", "state": state(value)}


# Until 26.2, these conditions and rules had no names of their own.
def stone_depth(surface, add_surface_depth):
    return {"type": "minecraft:stone_depth", "offset": 0, "surface_type": surface, "add_surface_depth": add_surface_depth,
            "secondary_depth_range": 0}


NAMED = {
    "minecraft:on_floor": stone_depth("floor", False), "minecraft:under_floor": stone_depth("floor", True),
    "minecraft:on_ceiling": stone_depth("ceiling", False), "minecraft:under_ceiling": stone_depth("ceiling", True),
    "minecraft:bedrock_floor": {"type": "minecraft:condition", "if_true": {
        "type": "minecraft:vertical_gradient", "random_name": "minecraft:bedrock_floor",
        "true_at_and_below": {"above_bottom": 0}, "false_at_and_above": {"above_bottom": 5}},
        "then_run": {"type": "minecraft:block", "result_state": {"Name": "minecraft:bedrock"}}},
}


def rule(value):
    if isinstance(value, str):
        return NAMED[value]
    value = dict(value)
    if value["type"] == "minecraft:block":
        value["result_state"] = state(value["result_state"])
    if value["type"] == "minecraft:biome" and isinstance(value["biome_is"], str):
        value["biome_is"] = [value["biome_is"]]
    for key in ("if_true", "then_run"):
        if key in value:
            value[key] = rule(value[key])
    if "sequence" in value:
        value["sequence"] = [rule(entry) for entry in value["sequence"]]
    return value


def spline(value, version):
    if not isinstance(value, dict):
        return value
    return {"coordinate": density(value["coordinate"], version),
            "points": [point | {"value": spline(point["value"], version)} for point in value["points"]]}


def density(value, version):
    if not isinstance(value, dict):
        return value
    kind = value["type"].removeprefix("minecraft:")
    inner = lambda key: density(value[key], version)
    if kind == "upscale":
        size = {"cell_size_xz": value["x"]["cell_size"], "cell_size_y": value["y"]["cell_size"]}
        if is_older(version, "26.3"):
            # There it is the same for all of the terrain, in old_settings.
            assert size == {"cell_size_xz": 4, "cell_size_y": 8}
            return {"type": "minecraft:interpolated", "argument": inner("input")}
        return {"type": "minecraft:interpolated", "input": inner("input")} | size
    if kind == "spline":
        return value | {"spline": spline(value["spline"], version)}
    if not is_older(version, "26.3"):
        return {key: density(entry, version) for key, entry in value.items()}
    if kind == "add" and value["right"] == {"type": "minecraft:beardifier"}:
        # The game adds that by itself.
        return inner("left")
    if kind in ("add", "mul"):
        return {"type": value["type"], "argument1": inner("left"), "argument2": inner("right")}
    if kind == "cache":
        # Only used for what is the same at every height.
        return {"type": "minecraft:flat_cache", "argument": {"type": "minecraft:cache_2d", "argument": inner("input")}}
    if kind == "squeeze":
        return {"type": value["type"], "argument": inner("input")}
    if kind == "noise":
        return value if "shift_x" not in value else value | {"type": "minecraft:shifted_noise", "shift_y": 0.0}
    if kind == "gradient":
        return {"type": "minecraft:y_clamped_gradient", "from_y": value["from_coordinate"], "from_value": value["from_value"],
                "to_y": value["to_coordinate"], "to_value": value["to_value"]}
    raise ValueError(f"Can't convert {kind} to {version}")


def settings(value, version):
    router = {key: density(entry, version) for key, entry in value["noise_router"].items()}
    value = value | {"noise_router": router, "default_block": "minecraft:stone"}
    if not is_older(version, "26.3"):
        return value
    router["preliminary_surface_level"] = router.pop("chunk_surface_level")
    for name in ("barrier", "fluid_level_floodedness", "fluid_level_spread", "lava", "vein_toggle", "vein_ridged", "vein_gap"):
        router[name] = 0.0
    value["surface_rule"] = rule(value.pop("material_rule"))
    return value | {
        "default_block": {"Name": "minecraft:stone"},
        "default_fluid": {"Name": value["default_fluid"], "Properties": {"level": "0"}},
        "aquifers_enabled": False, "ore_veins_enabled": False,
        "noise": value["noise"] | {"size_horizontal": 1, "size_vertical": 2}}


def biome(value):
    value = value | {"attributes": dict(value["attributes"])}
    spawns = value["attributes"].pop("minecraft:gameplay/natural_mob_spawns")["argument"]

    def spawner(entry):
        entry = dict(entry)
        count = entry.pop("count")
        low, high = (count, count) if isinstance(count, int) else (count["min_inclusive"], count["max_inclusive"])
        return entry | {"minCount": low, "maxCount": high}

    value["spawners"] = {category: [spawner(entry) for entry in entries] for category, entries in spawns["spawns_by_category"].items()}
    value["spawn_costs"] = spawns["spawn_costs"]
    return value


def feature(value):
    config = {key: entry for key, entry in value.items() if key != "type"}
    if "state" in config:
        config["state"] = state(config["state"])
    if "to_place" in config:
        config["to_place"] = provider(config["to_place"])
    if "layers" in config:
        config["layers"] = [layer | {"provider": provider(layer["provider"])} for layer in config["layers"]]
    for key in ("feature_true", "feature_false"):
        if key in config:
            config[key] = placed_feature(config[key])
    return {"type": value["type"], "config": config}


def placed_feature(value):
    def placement(entry):
        if entry["type"] != "minecraft:offset":
            return entry
        assert entry["x"] == entry["z"]
        return {"type": "minecraft:random_offset", "xz_spread": entry["x"], "y_spread": 0}

    if isinstance(value["feature"], dict):
        value = value | {"feature": feature(value["feature"])}
    return value | {"placement": [placement(entry) for entry in value["placement"]]}


def loot(value):
    """Lists of functions instead of modifiers."""
    if isinstance(value, list):
        return [loot(entry) for entry in value]
    if not isinstance(value, dict):
        return value
    if value.get("name") == "minecraft:buried_treasure_map":
        # That item is new in 26.3. Before, it was a plain map with another name.
        return {"type": "minecraft:item", "name": "minecraft:map", "functions": [
            {"function": "minecraft:exploration_map", "decoration": "minecraft:red_x", "skip_existing_chunks": False, "zoom": 1},
            {"function": "minecraft:set_name", "name": {"translate": "filled_map.buried_treasure"}, "target": "item_name"}]}
    result = {key: loot(entry) for key, entry in value.items() if key != "modifier"}
    if "modifier" in value:
        modifiers = value["modifier"] if isinstance(value["modifier"], list) else [value["modifier"]]
        result["functions"] = [function(entry) for entry in modifiers]
    return result


def function(value):
    result = {"function": value["type"]} | {key: loot(entry) for key, entry in value.items() if key != "type"}
    if "on_fail" in result:
        result["on_fail"] = function(value["on_fail"])
    return result


def convert(path, value, version):
    """The path and content for this version, which is older than 26.4."""
    kind = path.split("/", 1)[1]
    if kind.startswith("worldgen/noise_settings/"):
        return path, settings(value, version)
    if kind.startswith("worldgen/density_function/"):
        return path, density(value, version)
    if not is_older(version, "26.3"):
        return path, value
    if kind.startswith("worldgen/biome/"):
        return path, biome(value)
    if kind.startswith("worldgen/feature/"):
        return path.replace("/feature/", "/configured_feature/"), feature(value)
    if kind.startswith("worldgen/placed_feature/"):
        return path, placed_feature(value)
    if kind.startswith("dimension_type/"):
        attributes = {key: entry for key, entry in value["attributes"].items() if key != "minecraft:gameplay/straw_bed_rule"}
        return path, value | {"attributes": attributes}
    if kind.startswith("loot_table/"):
        return path, loot(value)
    if kind.startswith("advancement/"):
        text = json.dumps(value).replace('"conditions": {"recipes":', '"conditions": {"recipe":')
        return path, json.loads(text)
    return path, value


def structure(root, data_version, version):
    root = root | {"DataVersion": data_version}
    if is_older(version, "26.3"):
        root["palette"] = [state(entry) for entry in root["palette"]]
    return root
