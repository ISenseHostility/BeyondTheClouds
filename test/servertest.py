#!/usr/bin/env python3
"""Tests the finished jars on real servers: every loader, on every Minecraft version the jars are published for.

    python3 test/servertest.py --accept-eula                       everything
    python3 test/servertest.py --accept-eula --only forge-26.4.1   one server (can be repeated, or "forge" or "26.4.1")
    python3 test/servertest.py --accept-eula --jars <folder>       other jars than the ones just built

Build the jars first, with ./gradlew build -Pmc=<target>. Each server first makes a world with the last release, and then
opens it with the jar that is tested. Everything ends up in build/test/. Before Minecraft 1.21.5, blocks only get random
ticks near a player, so there the test also starts the game (it needs portablemc and Xvfb).

--accept-eula says that you agree to the Minecraft EULA (https://aka.ms/MinecraftEULA) for these servers.
"""
import argparse
import re
import threading
import time
import traceback
from concurrent.futures import ThreadPoolExecutor

from harness import (Case, Failure, Game, MOD, PLAYER, Server, all_cases, built_jar, last_release_jar, read_template,
                     rotate, templates, wait_for)

# A seed with low land around the origin, and an island cluster close by.
SEED = 20
VENT, ACTIVE, COLUMN = f"{MOD}:gaseous_vent", f"{MOD}:active_gaseous_vent", f"{MOD}:updraft_column"
BUSH, BERRIES = f"{MOD}:floatberry_bush", f"{MOD}:floatberries"
HEIGHT = 11

# The part of the world for the small checks: chunks 0 to 3, high above the ground.
FLOOR = 250
# Where the islands are placed: a grid of 32 blocks, from chunk 4 on.
ISLANDS_AT, ISLAND_Y, GRID, PER_ROW = (64, 0), 200, 32, 5

# Blocks that may change by themselves, and what they may turn into or spread to.
GROWS = {"vine", "wheat", "sugar_cane", "grass_block", "dirt", "pale_hanging_moss", "red_mushroom", "brown_mushroom",
         "big_dripleaf", "big_dripleaf_stem"}
SPREADS = {"vine", "sugar_cane", "pale_hanging_moss", "red_mushroom", "brown_mushroom"}


class Checks:
    def __init__(self, server):
        self.server = server
        self.results = []

    def run(self, name, check, *arguments):
        started = time.time()
        try:
            check(*arguments)
            error = None
        except Failure as e:
            error = str(e)
        except Exception:
            error = traceback.format_exc()
        self.results.append((name, error))
        say(f"{self.server.case.name}: {'ok  ' if error is None else 'FAIL'} {name} ({time.time() - started:.0f} s)"
            + (f"\n    {error}" if error else ""))


_print_lock = threading.Lock()


def say(text):
    with _print_lock:
        print(time.strftime("%H:%M:%S"), text, flush=True)


def expect(condition, message):
    if not condition:
        raise Failure(message)


def at(pos, dy=0):
    return f"{pos[0]} {pos[1] + dy} {pos[2]}"


# ---------------------------------------------------------------- vents and updrafts

def column_is(server, vent, height):
    """Whether the updraft above a vent is exactly this high, with the right distances."""
    return (all(server.block((vent[0], vent[1] + d, vent[2]), f"{COLUMN}[distance={d}]") for d in range(1, height + 1))
            and not server.block((vent[0], vent[1] + height + 1, vent[2]), COLUMN))


def floor(server, pos, size=2, block="minecraft:stone"):
    x, y, z = pos
    server.cmd(f"fill {x - size} {y} {z - size} {x + size} {y + 14} {z + size} minecraft:air")
    server.cmd(f"fill {x - size} {y - 1} {z - size} {x + size} {y - 1} {z + size} {block}")


def check_updraft(server):
    vent = (8, FLOOR, 8)
    floor(server, vent)
    server.cmd(f"setblock {at(vent)} {ACTIVE}")
    wait_for(lambda: column_is(server, vent, HEIGHT), "an updraft of 11 blocks")
    server.cmd(f"setblock {at(vent, 5)} minecraft:stone")
    wait_for(lambda: column_is(server, vent, 4) and not server.block((8, FLOOR + 11, 8), COLUMN), "the updraft to be cut off")
    server.cmd(f"setblock {at(vent, 5)} minecraft:air")
    wait_for(lambda: column_is(server, vent, HEIGHT), "the updraft to grow back")
    server.cmd(f"setblock {at(vent)} minecraft:air")
    wait_for(lambda: not any(server.block((8, FLOOR + d, 8), COLUMN) for d in range(1, 13)), "the updraft to disappear")


def check_snow(server):
    """Snow on a dormant vent melts when the vent is lit, and doesn't block the updraft."""
    vent = (8, FLOOR, 8)
    floor(server, vent)
    server.cmd(f"setblock {at(vent)} {VENT}")
    server.cmd(f"setblock {at(vent, 1)} minecraft:snow[layers=1]")
    expect(server.block((8, FLOOR + 1, 8), "minecraft:snow"), "snow doesn't stay on a dormant vent")
    server.cmd(f"setblock {at(vent)} {ACTIVE}")
    wait_for(lambda: column_is(server, vent, HEIGHT), "the updraft of a vent that had snow on it", 60)
    floor(server, vent)


def check_lift(server):
    vent = (8, FLOOR, 24)
    floor(server, vent)
    server.cmd(f"setblock {at(vent)} {ACTIVE}")
    wait_for(lambda: column_is(server, vent, HEIGHT), "the updraft")
    spot = f"{vent[0] + 0.5} {vent[1] + 1.2} {vent[2] + 0.5}"
    for kind in ("item", "experience_orb"):
        data = {"item": '{Tags:["still"],Age:-32768,Item:{id:"minecraft:stone",Count:1b,count:1}}',
                "experience_orb": '{Tags:["still"],Value:1}'}[kind]
        server.cmd(f"summon minecraft:{kind} {spot} {data}")
        entity = f"entity @e[type=minecraft:{kind},tag=still,limit=1]"
        wait_for(lambda: server.number(entity, "Pos[1]") is not None, f"the {kind}", 30)
        highest = 0
        start = server.game_time()
        while server.game_time() < start + 40:
            highest = max(highest, server.number(entity, "Pos[1]") or 0)
        expect(highest < FLOOR + 2.5, f"the updraft lifted the {kind} to {highest}")
        server.cmd(f"kill @e[tag=still]")
    boat = "oak_boat" if server.case.at_least("1.21.2") else "boat"
    rider = ',Passengers:[{id:"minecraft:armor_stand",Tags:["lifted"]}]'
    for kind, data in (("pig", ""), ("pig", rider), ("minecart", rider), (boat, rider), ("armor_stand", "")):
        server.cmd(f'summon minecraft:{kind} {spot} {{Tags:["lifted"]{data}}}')
        entity = f"entity @e[type=minecraft:{kind},tag=lifted,limit=1]"
        wait_for(lambda: (server.number(entity, "Pos[1]") or 0) > FLOOR + HEIGHT - 1, f"the updraft to lift the {kind}")
        server.cmd("kill @e[tag=lifted]")
    server.cmd(f"setblock {at(vent)} minecraft:air")


def check_lighting(server):
    """Burning projectiles light a vent: fire charges from a dispenser, close by and further away, and arrows."""
    vent = (8, FLOOR, 8)

    def dormant_vent():
        floor(server, vent, 5)
        server.cmd("kill @e[type=minecraft:arrow]")
        server.cmd(f"setblock {at(vent)} {VENT}")

    for x in (7, 4):
        dormant_vent()
        server.cmd(f"setblock {x} {FLOOR} 8 minecraft:dispenser[facing=east]")
        server.cmd(f"item replace block {x} {FLOOR} 8 container.0 with minecraft:fire_charge")
        pulse(server, (x, FLOOR + 1, 8))
        wait_for(lambda: server.block(vent, ACTIVE), f"a fire charge from {8 - x} blocks away to light the vent", 60)
    wait_for(lambda: column_is(server, vent, HEIGHT), "the updraft of a vent lit by a fire charge")
    for burning in (False, True):
        dormant_vent()
        server.cmd(f"summon minecraft:arrow 8.5 {FLOOR + 4} 8.5 {{Motion:[0.0,-1.0,0.0],Fire:{200 if burning else 0}s}}")
        if burning:
            wait_for(lambda: server.block(vent, ACTIVE), "a burning arrow to light the vent", 60)
        else:
            wait_for(lambda: "1b" in server.cmd("data get entity @e[type=minecraft:arrow,limit=1] inGround"), "the arrow to land", 60)
            server.wait_ticks(5)
            expect(server.block(vent, VENT), "an arrow that doesn't burn lit the vent")
    floor(server, vent, 5)
    server.cmd("kill @e[type=minecraft:arrow]")


def check_pistons(server):
    """A vent that a piston pushes takes its updraft along, and a piston breaks an updraft it pushes into."""
    vent = (24, FLOOR, 8)
    floor(server, vent, 3)
    server.cmd(f"setblock {at(vent)} {ACTIVE}")
    wait_for(lambda: column_is(server, vent, HEIGHT), "the updraft")
    server.cmd(f"setblock 23 {FLOOR} 8 minecraft:sticky_piston[facing=east]")
    server.cmd(f"setblock 22 {FLOOR} 8 minecraft:redstone_block")
    pushed = (25, FLOOR, 8)
    wait_for(lambda: server.block(pushed, ACTIVE) and column_is(server, pushed, HEIGHT), "the updraft of the pushed vent")
    expect(not any(server.block((24, FLOOR + d, 8), COLUMN) for d in range(0, 13)), "the old updraft stayed")
    server.cmd(f"setblock 22 {FLOOR} 8 minecraft:air")
    wait_for(lambda: server.block(vent, ACTIVE) and column_is(server, vent, HEIGHT), "the updraft of the pulled vent")
    expect(not any(server.block((25, FLOOR + d, 8), COLUMN) for d in range(0, 13)), "the pushed updraft stayed")
    server.cmd(f"setblock 23 {FLOOR + 4} 8 minecraft:piston[facing=east]")
    server.cmd(f"setblock 22 {FLOOR + 4} 8 minecraft:redstone_block")
    wait_for(lambda: column_is(server, vent, 3), "the piston head to cut the updraft")
    server.cmd(f"setblock 22 {FLOOR + 4} 8 minecraft:air")
    wait_for(lambda: column_is(server, vent, HEIGHT), "the updraft to grow back after the piston")
    floor(server, vent, 3)


# ---------------------------------------------------------------- bushes, drops, composting

def check_bush(server):
    light, dark = (24, FLOOR, 24), (28, FLOOR, 24)
    floor(server, (26, FLOOR, 24), 5, "minecraft:grass_block")
    server.cmd("time set 6000")
    server.cmd(f"fill 27 {FLOOR} 23 29 {FLOOR + 2} 25 minecraft:stone hollow")
    server.cmd(f"setblock {at(dark, -1)} minecraft:dirt")
    # The game updates light on a thread of its own. Until it has, a bush in the box still gets daylight, and may ripen.
    server.wait_ticks(100)
    for pos in (dark, light):
        server.cmd(f"setblock {at(pos)} {BUSH}[age=0]")
    server.rule("randomTickSpeed", 300)
    try:
        wait_for(lambda: server.block(light, f"{BUSH}[age=1]"), "a bush to ripen in the light", 600)
        server.wait_ticks(200)
        expect(server.block(dark, f"{BUSH}[age=0]"), "a bush ripened in the dark, or broke")
    finally:
        server.rule("randomTickSpeed", 0)
    server.cmd(f"setblock {at(light)} {BUSH}[age=0]")
    server.cmd(f"setblock {at(light, 0).replace('24', '23', 1)} minecraft:dispenser[facing=east]")
    server.cmd(f"item replace block 23 {FLOOR} 24 container.0 with minecraft:bone_meal 4")
    pulse(server, (23, FLOOR + 1, 24))
    wait_for(lambda: server.block(light, f"{BUSH}[age=1]"), "bone meal to ripen a bush")
    floor(server, (26, FLOOR, 24), 5)


def pulse(server, pos):
    """Powers the block below pos for a moment."""
    server.cmd(f"setblock {at(pos)} minecraft:redstone_block")
    server.wait_ticks(6)
    server.cmd(f"setblock {at(pos)} minecraft:air")
    server.wait_ticks(6)


def loot(server, command):
    """The items a loot command gives, as {id: count}."""
    chest = f"40 {FLOOR} 8"
    server.cmd(f"setblock {chest} minecraft:air")
    server.cmd(f"setblock {chest} minecraft:chest")
    answer = server.cmd(f"loot insert {chest} {command}")
    if "Dropped" not in answer and "No " not in answer:
        raise RuntimeError(f"{command}: {answer}")
    return contents(server, chest)


def contents(server, pos):
    items = {}
    data = server.cmd(f"data get block {pos} Items")
    for item in re.findall(r"\{[^{}]*id: \"[^{}]*\}", data):
        name = re.search(r'id: "([^"]+)"', item).group(1)
        items[name] = items.get(name, 0) + int(re.search(r"[Cc]ount: (\d+)", item).group(1))
    return items


def silk_touch(case):
    if not case.at_least("1.20.5"):
        return 'minecraft:diamond_pickaxe{Enchantments:[{id:"minecraft:silk_touch",lvl:1s}]}'
    if not case.at_least("1.21.5"):
        return 'minecraft:diamond_pickaxe[enchantments={levels:{"minecraft:silk_touch":1}}]'
    return 'minecraft:diamond_pickaxe[enchantments={"minecraft:silk_touch":1}]'


def check_drops(server):
    spot = (40, FLOOR, 12)
    server.cmd(f"fill 38 {FLOOR - 1} 6 42 {FLOOR - 1} 14 minecraft:dirt")
    silk = silk_touch(server.case)
    for block, tool, drops in ((VENT, "minecraft:iron_pickaxe", {VENT: 1}), (VENT, silk, {VENT: 1}),
                               (ACTIVE, "minecraft:iron_pickaxe", {VENT: 1}), (ACTIVE, silk, {ACTIVE: 1}),
                               (BUSH + "[age=0]", "minecraft:stick", {})):
        server.cmd(f"setblock {at(spot)} {block}")
        got = loot(server, f"mine {at(spot)} {tool}")
        expect(got == drops, f"{block} mined with {tool} drops {got}, not {drops}")
    server.cmd(f"setblock {at(spot)} {BUSH}[age=1]")
    counts = {loot(server, f"mine {at(spot)} minecraft:stick").get(BERRIES) for _ in range(25)}
    expect(counts == {2, 3}, f"a ripe bush drops {counts} berries, not 2 or 3")
    server.cmd(f"setblock {at(spot)} minecraft:air")
    for block in (VENT, ACTIVE):
        server.cmd(f"setblock {at(spot)} {block}")
        expect(server.block(spot, "#minecraft:mineable/pickaxe"), f"{block} is not for a pickaxe")
        # Broken by the game, as by an explosion: the block itself.
        server.cmd("kill @e[type=minecraft:item]")
        server.cmd(f"setblock {at(spot)} minecraft:air destroy")
        wait_for(lambda: server.test("entity @e[type=minecraft:item]"), f"{block} to drop", 60)
        expect(VENT in server.cmd("data get entity @e[type=minecraft:item,limit=1] Item"), f"{block} dropped something else")
    server.cmd("kill @e[type=minecraft:item]")
    # A bush without its ground breaks.
    server.cmd(f"setblock {at(spot)} {BUSH}[age=1]")
    server.cmd(f"setblock {at(spot, -1)} minecraft:air")
    wait_for(lambda: server.block(spot, "minecraft:air"), "a bush without ground to break", 60)
    server.cmd("kill @e[type=minecraft:item]")


def check_composting(server):
    composter = (40, FLOOR, 24)
    server.cmd(f"setblock {at(composter)} minecraft:composter")
    server.cmd(f"setblock {at(composter, 1)} minecraft:hopper[facing=down]")
    server.cmd(f"item replace block {at(composter, 1)} container.0 with {BERRIES} 64")
    wait_for(lambda: server.block(composter, "minecraft:composter[level=8]"), "floatberries to fill a composter", 600)
    used = 64 - contents(server, at(composter, 1)).get(BERRIES, 0)
    # Seven levels at 30% take about 21 berries. Fewer than 8 would mean a higher chance.
    expect(used >= 8, f"{used} berries filled the composter")
    server.cmd(f"setblock {at(composter, 1)} minecraft:air")
    server.cmd(f"setblock {at(composter)} minecraft:air")
    server.cmd("kill @e[type=minecraft:item]")


# ---------------------------------------------------------------- islands

def short(name):
    return name.removeprefix("minecraft:")


def check_islands(server, islands):
    """Places every island twice, and compares them with their file after 20 minutes' worth of random ticks and updates."""
    places = []
    for i, (name, island) in enumerate(sorted(islands.items())):
        for copy in (0, 1):
            n = 2 * i + copy
            places.append((name, island, copy, (ISLANDS_AT[0] + n % PER_ROW * GRID, ISLAND_Y, ISLANDS_AT[1] + n // PER_ROW * GRID)))
    rows = (len(places) + PER_ROW - 1) // PER_ROW
    x1, z1 = ISLANDS_AT[0] >> 4, ISLANDS_AT[1] >> 4
    x2, z2 = x1 + PER_ROW * GRID // 16 - 1, z1 + rows * GRID // 16 - 1
    server.forceload(x1, z1, x2, z2)
    server.cmd("time set 6000")
    server.rule("randomTickSpeed", 0)
    first = None
    for name, island, copy, pos in places:
        sx, sy, sz = island["size"]
        if copy == 0:
            answer = server.cmd(f"place template {name} {at(pos)}")
            expect("Loaded" in answer or "Placed" in answer or "Generated" in answer, f"{name}: {answer}")
            for (x, y, z), becomes in island["jigsaws"].items():
                server.cmd(f"setblock {pos[0] + x} {pos[1] + y} {pos[2] + z} {becomes}")
            first = pos
        else:
            # A copy made by /clone gives every one of its blocks an update.
            a = f"{at(first)} {first[0] + sx - 1} {first[1] + sy - 1} {first[2] + sz - 1}"
            answer = server.cmd(f"clone {a} {at(pos)}")
            expect("cloned" in answer.lower(), f"{name}: {answer}")

    # 20 minutes are 24000 ticks, in which every section gets 3 random ticks each.
    speed, rounds = 3000, 3
    for _ in range(rounds):
        server.rule("randomTickSpeed", speed)
        server.wait_ticks(24000 * 3 // speed // rounds + 2)
        server.rule("randomTickSpeed", 3)
        # Fill the air around the blocks and empty it again, so that all of them get updates from there too.
        for name, island, copy, pos in places:
            sx, sy, sz = island["size"]
            box = f"{at(pos)} {pos[0] + sx - 1} {pos[1] + sy - 1} {pos[2] + sz - 1}"
            server.cmd(f"fill {box} minecraft:structure_void replace minecraft:air")
            server.cmd(f"fill {box} minecraft:air replace minecraft:structure_void")
        server.wait_ticks(100)
    server.save()
    world = server.world()
    problems = []
    for name, island, copy, pos in places:
        def where(p):
            return pos[0] + p[0], pos[1] + p[1], pos[2] + p[2]
        wrong = compare(world, island, where)
        wrong = [*wrong.values()] + [f"the vent at {p} has no updraft" for p, block, _ in island["blocks"]
                                     if block == ACTIVE and not column_is(server, where(p), HEIGHT)]
        if wrong:
            problems.append(f"{name}{' (copy)' if copy else ''}: {len(wrong)} blocks changed: {'; '.join(wrong[:8])}")
    server.cmd(f"forceload remove {x1 * 16} {z1 * 16} {x2 * 16} {z2 * 16}")
    expect(not problems, "\n    ".join(problems))


def compare(world, island, where, strict=False):
    """The blocks of a placed island that differ from its file, by position, apart from what grows and spreads."""
    wrong = {}
    blocks = {pos: (name, props) for pos, name, props in island["blocks"]}
    sx, sy, sz = island["size"]
    for x in range(sx):
        for y in range(sy):
            for z in range(sz):
                name, props = blocks.get((x, y, z), ("minecraft:air", {}))
                got, got_props = world.block(where((x, y, z)))
                name, got = short(name), short(got)
                if name == "grass":
                    name = {"grass": "grass", "short_grass": "short_grass"}.get(got, "short_grass")
                if name == got:
                    # A property that isn't saved has its default value.
                    if got_props.get("waterlogged", props.get("waterlogged")) == props.get("waterlogged") and (
                            got != "water" or got_props.get("level", "0") == props.get("level", "0")):
                        continue
                elif (x, y, z) not in blocks and strict:
                    continue  # Whatever else is in the world there.
                elif name in GROWS and (got in GROWS or name == "vine") or name == "air" and got in SPREADS:
                    continue
                elif got == short(COLUMN) and updraft_expected(blocks, (x, y, z)):
                    continue
                elif strict and (got in ("snow", "ice") or name in ("sugar_cane", "frogspawn") and pond_froze(world, where, blocks, (x, y, z))):
                    continue  # In cold biomes.
                elif strict and name in ("stone", "andesite", "tuff") and got.endswith("_ore"):
                    continue  # A vein of the chunk next to it, which was made later.
                wrong[x, y, z] = f"{name} at {x} {y} {z} is {got}{got_props if name == got else ''}"
    return wrong


def pond_froze(world, where, blocks, pos):
    """Whether sugar cane or frogspawn lost its water because that turned to ice, as anywhere in a cold biome."""
    x, y, z = pos
    if world.block(where((x, y - 1, z)))[0] == "minecraft:ice":
        return True
    while blocks.get((x, y - 1, z), ("",))[0] == "minecraft:sugar_cane":
        y -= 1
    return any(world.block(where((x + dx, y - 1, z + dz)))[0] == "minecraft:ice" for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)))


def updraft_expected(blocks, pos):
    """Whether an active vent stands up to 11 blocks below pos, with only air between."""
    for d in range(1, HEIGHT + 1):
        name = blocks.get((pos[0], pos[1] - d, pos[2]), ("minecraft:air", {}))[0]
        if name != "minecraft:air":
            return name == ACTIVE
    return False


def locate(server):
    answer = server.cmd(f"locate structure {MOD}:floating_islands")
    found = re.search(r"\[(-?\d+), ~, (-?\d+)\]", answer)
    expect(found, f"/locate says: {answer}")
    return int(found.group(1)) >> 4, int(found.group(2)) >> 4


# A cluster reaches at most this many chunks from the one it starts in.
REACH = 7


def load_cluster_half(server, start, half):
    cx, cz = start
    x1, x2 = (cx - REACH, cx - 1) if half == 0 else (cx, cx + REACH)
    server.forceload(x1, cz - REACH, x2, cz + REACH)


def unload_cluster(server, start):
    cx, cz = start
    server.cmd(f"forceload remove {(cx - REACH) * 16} {(cz - REACH) * 16} {(cx + REACH) * 16} {(cz + REACH) * 16}")


def check_cluster(server, start, islands, old_islands=None):
    """
    Every island of a generated cluster is there, whole, and at the right height. With old_islands, part of it was made
    by the last release, so islands that changed since then may have blocks of both.
    """
    server.save()
    world = server.world()
    pieces = [p for p in world.structure(*start) if "/floating_island/" in p[0].replace(":", "/")]
    expect(pieces, f"no islands start in chunk {start}")
    problems = []
    for name, pos, rotation, box in pieces:
        expect(name in islands, f"{name} is not in the jar")
        if not (180 <= box[1] and box[4] <= 319):
            problems.append(f"{name} goes from Y {box[1]} to {box[4]}")

        def where(p):
            x, y, z = rotate(p, rotation)
            return pos[0] + x, pos[1] + y, pos[2] + z
        wrong = compare(world, islands[name], where, strict=True)
        if wrong and old_islands:
            old = compare(world, old_islands[name], where, strict=True)
            wrong = {pos: text for pos, text in wrong.items() if pos in old}
        if wrong:
            problems.append(f"{name} at {pos}: {len(wrong)} blocks are different: {'; '.join([*wrong.values()][:6])}")
    say(f"{server.case.name}: the cluster at chunk {start} has {len(pieces)} islands, from Y {min(p[3][1] for p in pieces)} "
        f"to {max(p[3][4] for p in pieces)}")
    expect(not problems, "\n    ".join(problems))
    return pieces


# ---------------------------------------------------------------- the last release

OLD_VENT, OLD_BUSHES, OLD_CHEST = (56, FLOOR, 8), ((56, FLOOR, 24), (58, FLOOR, 24)), (60, FLOOR, 8)


def make_old_world(server):
    """Leaves things behind in a world of the last release. Returns where its half generated cluster starts."""
    prepare(server)
    server.cmd(f"fill 54 {FLOOR - 1} 6 62 {FLOOR - 1} 26 minecraft:dirt")
    server.cmd(f"setblock {at(OLD_VENT)} {ACTIVE}")
    server.cmd(f"setblock 52 {FLOOR} 8 {VENT}")
    for age, pos in enumerate(OLD_BUSHES):
        server.cmd(f"setblock {at(pos)} {BUSH}[age={age}]")
    server.cmd(f"setblock {at(OLD_CHEST)} minecraft:chest")
    for slot, (item, count) in enumerate(((BERRIES, 17), (VENT, 5), (ACTIVE, 3))):
        server.cmd(f"item replace block {at(OLD_CHEST)} container.{slot} with {item} {count}")
    wait_for(lambda: column_is(server, OLD_VENT, HEIGHT), "the updraft in the old world")
    start = locate(server)
    load_cluster_half(server, start, 0)
    server.save()
    return start


def check_old_world(server, start):
    expect(server.block(OLD_VENT, ACTIVE) and server.block((52, FLOOR, 8), VENT), "the vents are gone")
    expect(column_is(server, OLD_VENT, HEIGHT), "the updraft is gone")
    for age, pos in enumerate(OLD_BUSHES):
        expect(server.block(pos, f"{BUSH}[age={age}]"), f"the bush with age {age} is gone")
    got = contents(server, at(OLD_CHEST))
    expect(got == {BERRIES: 17, VENT: 5, ACTIVE: 3}, f"the chest has {got}")
    expect(locate(server) == start, "/locate finds another cluster than before")
    # The updraft still works, and still belongs to its vent.
    server.cmd(f"setblock {at(OLD_VENT)} minecraft:air")
    wait_for(lambda: not any(server.block((OLD_VENT[0], FLOOR + d, OLD_VENT[2]), COLUMN) for d in range(1, 13)),
             "the old updraft to disappear with its vent")


# ---------------------------------------------------------------- running

def prepare(server):
    server.forceload(0, 0, 3, 1)
    for rule in ("doMobSpawning", "doDaylightCycle", "doWeatherCycle", "doTraderSpawning"):
        server.rule(rule, "false")
    server.rule("randomTickSpeed", 0)
    server.cmd("weather clear")


def check_log(server):
    problems = server.mod_problems()
    expect(not problems, "\n    ".join(problems[:10]))


def test_case(case, port, jars, old=None):
    jar = built_jar(case, jars)
    old = old or last_release_jar(case)
    islands, old_islands = ({n: t for n, t in templates(j).items() if ":floating_island/" in n} for j in (jar, old))
    server = Server(case, f"server-{case.name}", port, SEED)
    checks = Checks(server)
    game = None
    try:
        server.start(old)
        start = []
        checks.run("make a world with the last release", lambda: start.append(make_old_world(server)))
        server.stop()
        server.start(jar)
        prepare(server)
        if not case.at_least("1.21.5"):
            # Blocks only get random ticks near a player here.
            game = Game(server, jar, f"server-{case.name}").start()
            server.cmd(f"gamemode creative {PLAYER}")
            server.cmd(f"execute in minecraft:overworld run tp {PLAYER} 64 {FLOOR + 5} 48")
            server.cmd(f"setblock 64 {FLOOR + 3} 48 minecraft:barrier")
        if start:
            checks.run("a world of the last release still has everything", check_old_world, server, start[0])
        checks.run("vents make updrafts", check_updraft, server)
        checks.run("a lit vent melts the snow on it", check_snow, server)
        checks.run("updrafts lift mobs and leave items alone", check_lift, server)
        checks.run("burning projectiles light vents", check_lighting, server)
        checks.run("pistons and updrafts", check_pistons, server)
        checks.run("bushes ripen in the light and with bone meal", check_bush, server)
        checks.run("drops", check_drops, server)
        checks.run("composting", check_composting, server)
        checks.run("islands stay the same", check_islands, server, islands)
        if game:
            game.stop()
        if start:
            checks.run("the rest of a half generated cluster", lambda: (load_cluster_half(server, start[0], 0),
                                                                        load_cluster_half(server, start[0], 1),
                                                                        check_cluster(server, start[0], islands, old_islands)))
            unload_cluster(server, start[0])
        checks.run("a new cluster generates", check_new_cluster, server, islands, start)
        checks.run("the log has no problems", check_log, server)
    except Exception as e:
        checks.results.append(("run", f"{e}\n{traceback.format_exc()}"))
        say(f"{case.name}: FAIL {e}\n{traceback.format_exc()}")
    finally:
        if game:
            game.stop()
        server.stop()
    return case, checks.results


def check_new_cluster(server, islands, old_start):
    """A cluster in chunks that never existed before."""
    for x, z in ((2000, 2000), (-2000, 2000), (2000, -2000)):
        answer = server.cmd(f"execute positioned {x} 0 {z} run locate structure {MOD}:floating_islands")
        found = re.search(r"\[(-?\d+), ~, (-?\d+)\]", answer)
        expect(found, f"/locate says: {answer}")
        start = int(found.group(1)) >> 4, int(found.group(2)) >> 4
        if start not in old_start:
            break
    for half in (0, 1):
        load_cluster_half(server, start, half)
    pieces = check_cluster(server, start, islands)
    expect(any(name.endswith("/vent") for name, _, _, _ in pieces), "there is no vent island among them")
    if server.case.at_least("1.21.5"):
        # Nothing tells a vent that was made with the world to start, so its updraft waits for a random tick.
        vents = [tuple(a + b for a, b in zip(pos, rotate(p, rotation))) for name, pos, rotation, _ in pieces
                 for p, block, _ in islands[name]["blocks"] if block == ACTIVE]
        server.rule("randomTickSpeed", 300)
        wait_for(lambda: all(server.block((x, y + 1, z), COLUMN) for x, y, z in vents), "the updrafts of the generated vents")
        server.rule("randomTickSpeed", 0)
    unload_cluster(server, start)


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--accept-eula", action="store_true", help="agree to https://aka.ms/MinecraftEULA for the servers")
    parser.add_argument("--only", action="append", default=[], help="a server like forge-26.4.1, a loader or a Minecraft version")
    parser.add_argument("--jars", help="a folder with the jars to test, instead of the build folders")
    options = parser.parse_args()
    if not options.accept_eula:
        parser.error("add --accept-eula if you agree to the Minecraft EULA: https://aka.ms/MinecraftEULA")
    cases = [c for c in all_cases() if not options.only or {c.name, c.loader, c.mc} & set(options.only)]
    if not cases:
        parser.error(f"--only matches none of: {', '.join(c.name for c in all_cases())}")
    # Two servers at a time, or one with a game: more takes too much memory.
    single = [c for c in cases if not c.at_least("1.21.5")]
    pairs = [c for c in cases if c.at_least("1.21.5")]
    results = [test_case(c, 25600 + 2 * i, options.jars) for i, c in enumerate(single)]
    with ThreadPoolExecutor(2) as pool:
        results += pool.map(lambda e: test_case(e[1], 25700 + 2 * e[0], options.jars), enumerate(pairs))
    failed = [(c.name, name, error) for c, checks in results for name, error in checks if error]
    print(f"\n{len(results)} servers, {sum(len(checks) for _, checks in results)} checks, {len(failed)} failed")
    for case, name, error in failed:
        print(f"FAIL {case}: {name}: {error}")
    raise SystemExit(bool(failed))


if __name__ == "__main__":
    main()
