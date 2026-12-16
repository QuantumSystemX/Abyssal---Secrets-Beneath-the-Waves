#!/usr/bin/env python3
"""Fast structural checks for ABYSSAL's data pack and resource files."""
from pathlib import Path
import json
import re
import sys
import gzip
import struct

ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / "src/main/resources"
DATA = RES / "data/abyssal"
ASSETS = RES / "assets/abyssal"
errors = []

def fail(message):
    errors.append(message)

parsed = {}
for path in RES.rglob("*.json"):
    try:
        parsed[path] = json.loads(path.read_text(encoding="utf-8"))
    except Exception as exc:
        fail(f"Invalid JSON: {path.relative_to(ROOT)}: {exc}")

java = (ROOT / "src/main/java/dev/quantum/abyssal/Abyssal.java").read_text(encoding="utf-8")
registered_items = set(re.findall(r'item\("([^"]+)"', java))
registered_blocks = set(re.findall(r'block\("([^"]+)"', java))
lang_path = ASSETS / "lang/en_us.json"
lang = json.loads(lang_path.read_text(encoding="utf-8")) if lang_path.exists() else {}

for item in sorted(registered_items):
    if f"item.abyssal.{item}" not in lang:
        fail(f"Missing English item translation: {item}")
for block in sorted(registered_blocks):
    if f"block.abyssal.{block}" not in lang:
        fail(f"Missing English block translation: {block}")

# Every custom crafting result must refer to a registered item.
for path, obj in parsed.items():
    if "/recipe/" in path.as_posix():
        result = obj.get("result", {})
        item_id = result.get("id", "")
        if item_id.startswith("abyssal:") and item_id.split(":", 1)[1] not in (registered_items | registered_blocks):
            fail(f"Recipe result is not registered: {path.relative_to(ROOT)} -> {item_id}")

# Structure -> template pool -> NBT references must resolve.
structure_path = DATA / "worldgen/structure/forgotten_sanctuary.json"
if structure_path.exists():
    structure = parsed.get(structure_path, {})
    pool_id = structure.get("start_pool", "")
    if pool_id.startswith("abyssal:"):
        pool_path = DATA / "worldgen/template_pool" / (pool_id.split(":", 1)[1] + ".json")
        if pool_path not in parsed:
            fail(f"Missing structure start pool: {pool_path.relative_to(ROOT)}")
        else:
            pool = parsed[pool_path]
            def scan_locations(value):
                if isinstance(value, dict):
                    location = value.get("location")
                    if isinstance(location, str) and location.startswith("abyssal:"):
                        nbt = DATA / "structure" / (location.split(":", 1)[1] + ".nbt")
                        if not nbt.exists():
                            fail(f"Missing structure NBT template: {nbt.relative_to(ROOT)}")
                    for child in value.values():
                        scan_locations(child)
                elif isinstance(value, list):
                    for child in value:
                        scan_locations(child)
            scan_locations(pool)

# Every feature registered for deep-ocean generation has placed/configured data.
for feature in re.findall(r'addOceanFeature\("([^"]+)"\)', java):
    placed = DATA / "worldgen/placed_feature" / f"{feature}.json"
    if placed not in parsed:
        fail(f"Missing placed feature registered in Java: {feature}")
for path, obj in parsed.items():
    if "/placed_feature/" in path.as_posix():
        feature = obj.get("feature", "")
        if feature.startswith("abyssal:"):
            configured = DATA / "worldgen/configured_feature" / (feature.split(":", 1)[1] + ".json")
            if configured not in parsed:
                fail(f"Missing configured feature: {configured.relative_to(ROOT)}")

# The structure's chest points at the registered loot table.
nbt_path = DATA / "structure/forgotten_sanctuary.nbt"
loot_path = DATA / "loot_table/chests/forgotten_sanctuary.json"
if not nbt_path.exists() or not loot_path.exists():
    fail("Forgotten Sanctuary NBT or chest loot table is missing.")
else:
    raw = gzip.decompress(nbt_path.read_bytes())
    if b"abyssal:chests/forgotten_sanctuary" not in raw:
        fail("Forgotten Sanctuary chest does not reference its loot table.")

# Every mod advancement parent must resolve to another advancement.
for path, obj in parsed.items():
    if "/advancement/" in path.as_posix():
        parent = obj.get("parent", "")
        if parent.startswith("abyssal:"):
            parent_path = DATA / "advancement" / (parent.split(":", 1)[1] + ".json")
            if parent_path not in parsed:
                fail(f"Missing advancement parent: {parent_path.relative_to(ROOT)}")

# Required armor item model and equipment definitions.
for name in ("diving_helmet", "diving_chestplate", "diving_leggings", "diving_boots"):
    if not (ASSETS / f"items/{name}.json").exists():
        fail(f"Missing item model definition: {name}")
    if not (ASSETS / f"models/item/{name}.json").exists():
        fail(f"Missing armor inventory model: {name}")
    if not (ASSETS / f"textures/item/{name}.png").exists():
        fail(f"Missing armor inventory texture: {name}")
    else:
        model = parsed.get(ASSETS / f"models/item/{name}.json", {})
        layer = model.get("textures", {}).get("layer0")
        if layer != f"abyssal:item/{name}":
            fail(f"Armor inventory model points to wrong texture: {name}")
if not (ASSETS / "equipment/deep_diver.json").exists():
    fail("Missing Deep Diver equipment asset.")
if not (ASSETS / "textures/entity/equipment/humanoid_leggings/deep_diver_leggings.png").exists():
    fail("Missing Deep Diver leggings equipment texture.")
# Equipment layer textures must use the 1.21.11 equipment atlas directories.
for texture in ("deep_diver.png",):
    if not (ASSETS / "textures/entity/equipment/humanoid" / texture).exists():
        fail(f"Missing humanoid equipment texture: {texture}")
if not (ASSETS / "textures/entity/equipment/humanoid_leggings/deep_diver_leggings.png").exists():
    fail("Missing humanoid_leggings equipment texture: deep_diver_leggings.png")

# Every registered custom block must have a blockstate, block model and texture.
for name in sorted(registered_blocks):
    if not (ASSETS / f"blockstates/{name}.json").exists():
        fail(f"Missing blockstate: {name}")
    model_path = ASSETS / f"models/block/{name}.json"
    if not model_path.exists():
        fail(f"Missing block model: {name}")
    elif model_path in parsed:
        textures = parsed[model_path].get("textures", {})
        for texture in textures.values():
            if isinstance(texture, str) and texture.startswith("abyssal:block/"):
                texture_path = ASSETS / "textures" / (texture.split(":", 1)[1] + ".png")
                if not texture_path.exists():
                    fail(f"Missing block texture: {texture_path.relative_to(ROOT)}")

# The custom dimension must point at its own registered terrain settings and biome.
dimension_path = DATA / "dimension/the_abyss.json"
biome_path = DATA / "worldgen/biome/abyssal_depths.json"
noise_path = DATA / "worldgen/noise_settings/abyssal_ocean.json"
biome_tag_path = RES / "data/minecraft/tags/worldgen/biome/is_deep_ocean.json"
if dimension_path not in parsed:
    fail("Missing custom dimension: abyssal:the_abyss")
else:
    dimension = parsed[dimension_path]
    generator = dimension.get("generator", {})
    if dimension.get("type") != "minecraft:overworld" or generator.get("type") != "minecraft:noise":
        fail("Invalid custom dimension type or generator: abyssal:the_abyss")
    if generator.get("settings") != "abyssal:abyssal_ocean":
        fail("The Abyss dimension is not using abyssal:abyssal_ocean noise settings.")
    biome_source = generator.get("biome_source", {})
    if biome_source.get("type") != "minecraft:fixed" or biome_source.get("biome") != "abyssal:abyssal_depths":
        fail("The Abyss dimension is not using its custom fixed biome.")
if biome_path not in parsed:
    fail("Missing custom biome: abyssal:abyssal_depths")
else:
    biome = parsed[biome_path]
    if not isinstance(biome.get("carvers"), list):
        fail("Biome carvers must be a direct list in Minecraft 1.21.11.")
    effects = biome.get("effects", {})
    if effects.get("fog_color") != 1250067 or effects.get("water_fog_color") != 197379:
        fail("The Abyss biome is missing its deep-ocean fog palette.")
if noise_path not in parsed:
    fail("Missing custom terrain settings: abyssal:abyssal_ocean")
else:
    noise = parsed[noise_path]
    if noise.get("default_block", {}).get("Name") != "abyssal:abyssal_stone":
        fail("Abyss terrain must generate from abyssal:abyssal_stone.")
    if noise.get("default_fluid", {}).get("Name") != "minecraft:water" or noise.get("sea_level") != 120:
        fail("Abyss terrain must be water-filled with the intended sea level.")
    if "final_density" not in noise.get("noise_router", {}):
        fail("Abyss terrain settings are missing final_density.")
if biome_tag_path not in parsed or "abyssal:abyssal_depths" not in parsed.get(biome_tag_path, {}).get("values", []):
    fail("The custom Abyss biome must be tagged as a deep ocean for its features and structures.")


# Validate the new underwater islands and Water Stone content.
for feature in ("abyssal_island_core", "luminous_island_patches", "water_stone_ore"):
    if not (DATA / "worldgen/configured_feature" / f"{feature}.json").exists():
        fail(f"Missing configured feature: {feature}")
    if not (DATA / "worldgen/placed_feature" / f"{feature}.json").exists():
        fail(f"Missing placed feature: {feature}")
if "water_stone_ore" not in registered_blocks or "water_stone" not in registered_items:
    fail("Water Stone ore block or drop item is not registered.")

# Validate PNG signatures and dimensions so broken image payloads cannot pass CI.
for png_path in ASSETS.rglob("*.png"):
    try:
        raw = png_path.read_bytes()
        if len(raw) < 24 or raw[:8] != b"\x89PNG\r\n\x1a\n":
            fail(f"Invalid PNG file: {png_path.relative_to(ROOT)}")
            continue
        width, height = struct.unpack(">II", raw[16:24])
        if width <= 0 or height <= 0:
            fail(f"Invalid PNG dimensions: {png_path.relative_to(ROOT)}")
    except OSError as exc:
        fail(f"Cannot read PNG {png_path.relative_to(ROOT)}: {exc}")

for name in ("diving_helmet", "diving_chestplate", "diving_leggings", "diving_boots"):
    png_path = ASSETS / f"textures/item/{name}.png"
    if png_path.exists():
        raw = png_path.read_bytes()
        if len(raw) >= 24 and raw[:8] == b"\x89PNG\r\n\x1a\n":
            size = struct.unpack(">II", raw[16:24])
            if size != (16, 16):
                fail(f"Armor inventory icon must be 16x16: {name}")

for relative in (
    "textures/entity/equipment/humanoid/deep_diver.png",
    "textures/entity/equipment/humanoid_leggings/deep_diver_leggings.png",
):
    png_path = ASSETS / relative
    if png_path.exists():
        raw = png_path.read_bytes()
        if len(raw) >= 24 and raw[:8] == b"\x89PNG\r\n\x1a\n":
            size = struct.unpack(">II", raw[16:24])
            if size != (64, 32):
                fail(f"Deep Diver armor atlas must be 64x32: {relative}")

fabric = json.loads((RES / "fabric.mod.json").read_text(encoding="utf-8"))
for entrypoint in fabric.get("entrypoints", {}).get("main", []):
    source = ROOT / "src/main/java" / (entrypoint.replace(".", "/") + ".java")
    if not source.exists():
        fail(f"Missing main entrypoint source: {entrypoint}")

if errors:
    print("ABYSSAL resource validation failed:")
    for error in errors:
        print(f" - {error}")
    sys.exit(1)
print(f"ABYSSAL resource validation passed: {len(parsed)} JSON files, {len(registered_items)} items, {len(registered_blocks)} blocks.")
