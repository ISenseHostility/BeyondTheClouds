#!/usr/bin/env python3
"""Builds the vent islands: a small and a medium one, with gaseous vents in bare rock and floatberry bushes around them.

They stand on the ground of the plain islands, so they have the same shape, size and jigsaw blocks. This script clears
the plants, the pond and the farmland off that ground, and puts the vents, the rock and the bushes there instead. The
result is always the same.

Run it from the repository root, then make the copies for Minecraft 1.20.1 and 1.21.1:

    python3 tools/vent_islands.py
    python3 tools/legacy_islands.py
"""
import os
import random
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import nbt  # noqa: E402

FOLDER = "common/src/since-26.1/resources/data/beyond_the_clouds/structure/floating_island"
VENT, ACTIVE = "beyond_the_clouds:gaseous_vent", "beyond_the_clouds:active_gaseous_vent"
BUSH = "beyond_the_clouds:floatberry_bush"
GRASS = ("minecraft:grass_block", {"snowy": "false"})

GROUND = {"minecraft:" + b for b in ("stone", "andesite", "dirt", "grass_block", "farmland")}
# The rock around the vents. All of it exists since Minecraft 1.17.
ROCK = [("minecraft:tuff", {})] * 5 + [("minecraft:smooth_basalt", {})] * 3 + [("minecraft:andesite", {})] * 2 \
    + [("minecraft:calcite", {})] + [("minecraft:coarse_dirt", {})] * 2

# Where the vents are (x, z), how far the rock reaches around each, and how many plants there are.
ISLANDS = {
    "small": {"vents": {(3, 3): VENT}, "rock": 1.6, "ripe": 2, "growing": 1, "grass": 9, "flowers": 2},
    "medium": {"vents": {(8, 12): ACTIVE, (12, 7): VENT, (13, 15): VENT}, "rock": 2.7, "ripe": 6, "growing": 4,
               "grass": 45, "flowers": 10},
}


def build(size, plan):
    rng = random.Random(f"vents {size}")
    island = nbt.Structure(f"{FOLDER}/{size}/stone/plain.nbt")

    # Clear everything that isn't ground, and find the top of the ground in every column.
    kept, tops = [], {}
    for (x, y, z), name, _, block in island.blocks():
        if name in GROUND or name == "minecraft:jigsaw":
            kept.append(block)
        if name in GROUND:
            tops[x, z] = max(y, tops.get((x, z), 0))
    island.root["blocks"].value = kept
    at = {pos: block for pos, _, _, block in island.blocks()}

    def put(pos, state):
        if pos in at:
            island.set_state(at[pos], *state)
        else:
            at[pos] = island.add_block(pos, *state)

    # Rock around the vents, two blocks deep, with grass on the rest.
    surface = max(tops.values()) - 5  # Lower than this are ledges on the side of the island, which stay as they are.
    free = []
    for (x, z), y in sorted(tops.items()):
        if y < surface:
            continue
        distance = min(((x - vx) ** 2 + (z - vz) ** 2) ** 0.5 for vx, vz in plan["vents"])
        if distance <= plan["rock"] + rng.uniform(-0.5, 0.5):
            for depth in (0, 1):
                if (x, y - depth, z) in at:
                    put((x, y - depth, z), rng.choice(ROCK))
        else:
            put((x, y, z), GRASS)
            if (x, y + 1, z) not in at:
                free.append((distance, x, y + 1, z))
    for (x, z), vent in plan["vents"].items():
        put((x, tops[x, z], z), (vent, {}))

    # Bushes close to the vents, where whoever falls out of an updraft may land, then grass and flowers.
    free.sort()
    near = free[:max(len(free) // 3, plan["ripe"] + plan["growing"] + 2)]
    bushes = rng.sample(near, plan["ripe"] + plan["growing"])
    for i, (_, x, y, z) in enumerate(bushes):
        put((x, y, z), (BUSH, {"age": "1" if i < plan["ripe"] else "0"}))
    rest = [spot for spot in free if spot not in bushes]
    rng.shuffle(rest)
    for i, (_, x, y, z) in enumerate(rest[:plan["grass"] + plan["flowers"]]):
        put((x, y, z), ("minecraft:short_grass" if i < plan["grass"] else rng.choice(("minecraft:fern", "minecraft:azure_bluet")), {}))

    island.path = f"{FOLDER}/{size}/stone/vent.nbt"
    island.save()
    print(f"{size}: {len(plan['vents'])} vents, {len(bushes)} bushes")


def main():
    if not os.path.isdir(FOLDER):
        sys.exit(f"Run this from the repository root: there is no {FOLDER}")
    for size, plan in ISLANDS.items():
        build(size, plan)


if __name__ == "__main__":
    main()
