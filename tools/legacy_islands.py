#!/usr/bin/env python3
"""Builds the floating islands for Minecraft 1.20.1 and 1.21.1 from the ones for 26.1 and newer.

The islands are built in Minecraft 26.x and saved under common/src/since-26.1. Older versions lack some of
their blocks, so this script writes a copy of every island to common/src/before-26.1 with those blocks
swapped for look-alikes, and saves it in the 1.20.1 format (1.21.1 upgrades it when it loads it):

  * short_grass is grass again, its name before 1.20.3.
  * bush and firefly_bush become ferns; wildflowers become dandelions and oxeye daisies.
  * the cherry island's pale oak trunk and fences become cherry wood.
  * the pale island turns into a dark oak island: dark oak wood and leaves, podzol, moss carpets,
    brown mushrooms, dead bushes, and cobwebs where pale moss hung from the leaves.

Run it from the repository root after changing an island:  python3 tools/legacy_islands.py
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import nbt  # noqa: E402

SOURCE = "common/src/since-26.1/resources/data/beyond_the_clouds/structure/floating_island"
TARGET = "common/src/before-26.1/resources/data/beyond_the_clouds/structure/floating_island"

# The data version of Minecraft 1.20.1. 1.21.1 upgrades the islands from it through its data fixers.
DATA_VERSION = 3465

# Blocks that keep their properties under another name.
RENAMED = {
    "minecraft:short_grass": "minecraft:grass",
    "minecraft:stripped_pale_oak_wood": "minecraft:stripped_cherry_wood",
    "minecraft:pale_oak_fence": "minecraft:cherry_fence",
    "minecraft:pale_oak_wood": "minecraft:dark_oak_wood",
    "minecraft:pale_oak_leaves": "minecraft:dark_oak_leaves",
}

# Blocks replaced by a block with no properties of note.
REPLACED = {
    "minecraft:bush": ("minecraft:fern", {}),
    "minecraft:firefly_bush": ("minecraft:fern", {}),
    "minecraft:short_dry_grass": ("minecraft:dead_bush", {}),
    "minecraft:tall_dry_grass": ("minecraft:dead_bush", {}),
    "minecraft:pale_moss_block": ("minecraft:podzol", {"snowy": "false"}),
    "minecraft:pale_moss_carpet": ("minecraft:moss_carpet", {}),
    "minecraft:closed_eyeblossom": ("minecraft:brown_mushroom", {}),
    # Decorative and never active (uprooted, not natural), so plain wood keeps the trunk whole.
    "minecraft:creaking_heart": ("minecraft:dark_oak_wood", {"axis": "y"}),
}

HANGING_MOSS = "minecraft:pale_hanging_moss"

# Block entity keys that only exist since 1.20.5.
NEWER_BLOCK_ENTITY_KEYS = ("components",)


def wildflower(pos):
    """Wildflowers are yellow and white, so they become a mix of dandelions and oxeye daisies."""
    return "minecraft:dandelion" if (pos[0] + pos[2]) % 2 == 0 else "minecraft:oxeye_daisy"


def convert(structure):
    """Swaps the blocks of one island in place. Returns {old block: count} for the report."""
    names = {pos: name for pos, name, _, _ in structure.blocks()}
    swapped = {}
    removed = []
    for pos, name, props, block in structure.blocks():
        new = None
        if name in RENAMED:
            new = (RENAMED[name], props)
        elif name in REPLACED:
            new = REPLACED[name]
        elif name == "minecraft:wildflowers":
            new = (wildflower(pos), {})
        elif name == HANGING_MOSS:
            # Each strand of moss keeps one cobweb, right under the leaves it hung from.
            above = names.get((pos[0], pos[1] + 1, pos[2]))
            if above == HANGING_MOSS:
                removed.append(block)
            else:
                new = ("minecraft:cobweb", {})
        if new is not None:
            structure.set_state(block, *new)
            if name in REPLACED and "nbt" in block.value:
                del block.value["nbt"]  # e.g. the creaking heart's block entity
        if name != (new or (name,))[0]:
            swapped[name] = swapped.get(name, 0) + 1
        if "nbt" in block.value:
            for key in NEWER_BLOCK_ENTITY_KEYS:
                block["nbt"].value.pop(key, None)
    blocks = structure.root["blocks"].value
    structure.root["blocks"].value = [b for b in blocks if not any(b is r for r in removed)]
    structure.root["DataVersion"].value = DATA_VERSION
    return swapped


def main():
    if not os.path.isdir(SOURCE):
        sys.exit(f"Run this from the repository root: there is no {SOURCE}")
    for folder, _, files in sorted(os.walk(SOURCE)):
        for file in sorted(f for f in files if f.endswith(".nbt")):
            source = os.path.join(folder, file)
            target = os.path.join(TARGET, os.path.relpath(source, SOURCE))
            structure = nbt.Structure(source)
            swapped = convert(structure)
            os.makedirs(os.path.dirname(target), exist_ok=True)
            structure.path = target
            structure.save()
            report = ", ".join(f"{n.removeprefix('minecraft:')} x{c}" for n, c in sorted(swapped.items()))
            print(f"{os.path.relpath(target, TARGET)}: {report or 'no blocks swapped'}")


if __name__ == "__main__":
    main()
