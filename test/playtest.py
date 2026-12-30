#!/usr/bin/env python3
"""Plays the finished jars in the real game, like someone in survival, and checks the results through the server.

    python3 test/playtest.py --accept-eula                       every loader, on the newest version each jar is for
    python3 test/playtest.py --accept-eula --only forge-26.4.1   one of them (can be repeated)
    python3 test/playtest.py --accept-eula --jars <folder>       other jars than the ones just built

It needs portablemc, Xvfb, xdotool and ImageMagick. Screenshots of the blocks, an updraft, the item and the islands go in
build/test/game/<name>/. Look at them: no check can tell whether they look right.

--accept-eula says that you agree to the Minecraft EULA (https://aka.ms/MinecraftEULA) for these servers.
"""
import argparse
import re
import time
import traceback

from harness import Failure, Game, MOD, PLAYER, Server, all_cases, built_jar, templates, wait_for
from servertest import ACTIVE, BERRIES, BUSH, Checks, HEIGHT, VENT, column_is, expect, say

# The floor the player stands on is at Y 99, high above a flat world.
FLOOR = 99
WHERE = f"entity {PLAYER}"


class Play:
    def __init__(self, server, game):
        self.server, self.game = server, game

    # ------------------------------------------------ what the player does

    def stand(self, x, z, yaw, pitch, y=FLOOR + 1):
        self.server.cmd(f"tp {PLAYER} {x} {y} {z} {yaw} {pitch}")
        self.server.wait_ticks(15)

    def hold(self, item, count=1):
        self.server.cmd(f"item replace entity {PLAYER} weapon.mainhand with {item} {count}")
        self.server.wait_ticks(10)

    def click(self, button):
        self.game.xdo("click", button)
        self.server.wait_ticks(5)

    def use(self):
        self.click(3)

    def until(self, press, release, condition, what, timeout=60):
        """Holds a key or button until something happens."""
        self.game.xdo(*press)
        try:
            return wait_for(condition, what, timeout, 0.02)
        finally:
            self.game.xdo(*release)

    # ------------------------------------------------ what came of it

    def y(self):
        return self.server.number(WHERE, "Pos[1]")

    def z(self):
        return self.server.number(WHERE, "Pos[2]")

    def health(self):
        return self.server.number(WHERE, "Health")

    def grounded(self):
        return "1b" in self.server.cmd(f"data get {WHERE} OnGround")

    def has(self, item):
        """How many of an item the player carries."""
        answer = self.server.cmd(f"clear {PLAYER} {item} 0")
        found = re.search(r"\d+", answer)
        return int(found.group()) if found and "No items" not in answer else 0

    def effects(self):
        return self.server.cmd(f"data get {WHERE}")

    def reset(self):
        for command in (f"effect clear {PLAYER}", f"clear {PLAYER}", "kill @e[type=!minecraft:player]",
                        f"fill -8 {FLOOR + 1} -8 24 {FLOOR + 20} 8 minecraft:air", f"fill -8 {FLOOR} -8 24 {FLOOR} 8 minecraft:stone",
                        f"effect give {PLAYER} minecraft:instant_health 1 4"):
            self.server.cmd(command)

    # ------------------------------------------------ checks

    def light_and_ride(self):
        s, vent = self.server, (0, FLOOR, 2)
        self.reset()
        s.cmd(f"setblock 0 {FLOOR} 2 {VENT}")
        # A wall behind the updraft, so that walking into it stops inside.
        s.cmd(f"fill -1 {FLOOR + 1} 3 1 {FLOOR + 3} 3 minecraft:glass")
        self.stand(0.5, 0.5, 0, 45)
        self.hold("minecraft:flint_and_steel")
        self.use()
        wait_for(lambda: s.block(vent, ACTIVE), "flint and steel to light the vent", 30)
        expect(re.search(r"[dD]amage\"?: 1\b", s.cmd(f"data get {WHERE} SelectedItem")), "flint and steel didn't wear down by 1")
        wait_for(lambda: column_is(s, vent, HEIGHT), "the updraft", 30)
        s.wait_ticks(30)  # Until the game has drawn it.
        self.game.screenshot("updraft")
        self.until(("keydown", "w"), ("keyup", "w"), lambda: self.z() > 2.1, "the player to walk into the updraft")
        wait_for(lambda: self.y() > FLOOR + HEIGHT, "the updraft to lift the player", 60, 0.05)
        self.server.wait_ticks(40)
        expect(self.y() > FLOOR + HEIGHT - 2, "the updraft didn't hold the player up")
        self.game.xdo("keydown", "shift")
        try:
            start, height = s.game_time(), self.y()
            wait_for(self.grounded, "sneaking to bring the player down", 60, 0.05)
            took = s.game_time() - start
        finally:
            self.game.xdo("keyup", "shift")
        expect(took > 30, f"sneaking dropped the player {height - self.y():.0f} blocks in {took} ticks")
        expect(self.health() == 20, f"the player has {self.health()} health after sinking")

    def put_out(self):
        """After light_and_ride: a shovel puts the vent out."""
        s, vent = self.server, (0, FLOOR, 2)
        self.stand(0.5, 0.5, 0, 45)
        self.hold("minecraft:iron_shovel")
        self.use()
        wait_for(lambda: s.block(vent, VENT), "a shovel to put the vent out", 30)
        wait_for(lambda: not any(s.block((0, FLOOR + d, 2), f"{MOD}:updraft_column") for d in range(1, 13)), "the updraft to go", 30)
        expect(re.search(r"[dD]amage\"?: 1\b", s.cmd(f"data get {WHERE} SelectedItem")), "the shovel didn't wear down by 1")

    def eat(self):
        self.reset()
        self.stand(0.5, -5.5, 180, 0)
        self.hold(BERRIES, 2)
        self.until(("mousedown", 3), ("mouseup", 3), lambda: self.has(BERRIES) == 1, "the player to eat a floatberry")
        effects = self.effects()
        expect("levitation" in effects and "slow_falling" in effects or "ActiveEffects" in effects, f"no effects: {effects[:300]}")
        wait_for(lambda: self.y() > FLOOR + 7, "the floatberry to lift the player", 60)
        wait_for(self.grounded, "the player to land", 120)
        expect(self.health() == 20, f"the player has {self.health()} health after a floatberry")

    def plant_and_pick(self):
        s = self.server
        self.reset()
        s.cmd(f"setblock 0 {FLOOR} 2 minecraft:grass_block")
        self.stand(0.5, 0.5, 0, 45)
        self.hold(BERRIES, 3)
        self.use()
        bush = (0, FLOOR + 1, 2)
        wait_for(lambda: s.block(bush, f"{BUSH}[age=0]"), "the player to plant a floatberry", 30)
        expect(self.has(BERRIES) == 2, "planting didn't use up one berry")
        self.stand(0.5, 0.5, 0, 35)
        self.hold("minecraft:bone_meal", 2)
        self.use()
        wait_for(lambda: s.block(bush, f"{BUSH}[age=1]"), "bone meal to ripen the bush", 30)
        self.hold("minecraft:air")
        s.cmd(f"clear {PLAYER}")
        self.use()
        wait_for(lambda: s.block(bush, f"{BUSH}[age=0]"), "the player to pick the bush", 30)
        self.until(("keydown", "w"), ("keyup", "w"), lambda: self.has(BERRIES) in (2, 3), "2 or 3 berries to pick up")

    def mine(self):
        s, vent = self.server, (0, FLOOR + 1, 2)
        for tool, drops in (("minecraft:air", 0), ("minecraft:iron_pickaxe", 1)):
            self.reset()
            s.cmd(f"setblock 0 {FLOOR + 1} 2 {VENT}")
            self.stand(0.5, 0.5, 0, 35)
            if drops:
                self.hold(tool)
            self.until(("mousedown", 1), ("mouseup", 1), lambda: s.block(vent, "minecraft:air"), f"the player to mine a vent with {tool}", 120)
            if drops:
                self.until(("keydown", "w"), ("keyup", "w"), lambda: self.has(VENT) == 1, "the vent to pick up")
            else:
                s.wait_ticks(10)
                expect(not s.test("entity @e[type=minecraft:item]") and not self.has(VENT), "a vent mined by hand dropped")

    def pictures(self, islands):
        s = self.server
        self.reset()
        blocks = (VENT, ACTIVE, f"{BUSH}[age=0]", f"{BUSH}[age=1]")
        s.cmd(f"fill -4 {FLOOR} 3 4 {FLOOR} 3 minecraft:grass_block")
        for i, block in enumerate(blocks):
            s.cmd(f"setblock {3 - 2 * i} {FLOOR + 1} 3 {block}")
        self.stand(0.5, 0, 0, 20)
        self.hold(BERRIES, 5)
        s.wait_ticks(60)
        self.game.screenshot("blocks")
        s.cmd(f"gamemode spectator {PLAYER}")
        for i, name in enumerate(n for n in islands if n.endswith("/vent") or n.endswith("small/stone/lake")):
            x = 100 + 60 * i
            s.forceload(x >> 4, 0, (x + 32) >> 4, 2)
            s.cmd(f"place template {name} {x} 100 0")
            s.cmd(f"fill {x} 100 0 {x + 25} 135 26 minecraft:air replace minecraft:jigsaw")
            size = islands[name]["size"]
            s.cmd(f"setblock {x} 99 0 minecraft:air")
            for k, (dx, dy, dz, yaw, pitch) in enumerate(((0.5, 6, -9, 0, 30), (0.5, 14, 0.5, 0, 88))):
                s.cmd(f"tp {PLAYER} {x + size[0] * dx} {100 + 20 + dy} {dz if k == 0 else size[2] / 2} {yaw} {pitch}")
                time.sleep(12 if k == 0 else 5)
                self.game.screenshot("-".join(name.split(":")[1].split("/")[1::2]) + ("-side" if k == 0 else "-top"))
        s.cmd(f"gamemode survival {PLAYER}")


def play_case(case, port, jars):
    jar = built_jar(case, jars)
    server = Server(case, f"play-{case.name}", port, 1, properties={"level-type": "minecraft:flat", "generate-structures": "false"})
    checks, game = Checks(server), None
    try:
        server.start(jar)
        for rule in ("doMobSpawning", "doDaylightCycle", "doWeatherCycle"):
            server.rule(rule, "false")
        server.cmd("time set 6000")
        server.forceload(-1, -1, 1, 0)
        server.cmd(f"fill -8 {FLOOR} -8 24 {FLOOR} 8 minecraft:stone")
        server.cmd(f"setworldspawn 0 {FLOOR + 1} 0")
        game = Game(server, jar, f"play-{case.name}").start()
        play = Play(server, game)
        play.stand(0.5, 0.5, 0, 0)
        time.sleep(10)  # For the loading screen to go.
        window = game.xdo("search", "--onlyvisible", "--name", "Minecraft").split()
        if window:
            game.xdo("windowfocus", window[-1])
        game.xdo("mousemove", 640, 360)
        checks.run("light a vent, ride up and sink", play.light_and_ride)
        checks.run("put a vent out", play.put_out)
        checks.run("eat a floatberry and land", play.eat)
        checks.run("plant a floatberry and pick the bush", play.plant_and_pick)
        checks.run("mine a vent", play.mine)
        checks.run("take pictures", play.pictures, {n: t for n, t in templates(jar).items() if ":floating_island/" in n})

        def logs():
            problems = server.mod_problems() + game.mod_problems()
            expect(not problems, "\n    ".join(problems[:10]))
        checks.run("the logs have no problems", logs)
        if any(error for _, error in checks.results):
            game.screenshot("failed")
    except Exception as e:
        checks.results.append(("run", f"{e}\n{traceback.format_exc()}"))
        say(f"{case.name}: FAIL {e}\n{traceback.format_exc()}")
        if game and game.processes:
            game.screenshot("failed")
    finally:
        if game:
            game.stop()
        server.stop()
    return case, checks.results


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--accept-eula", action="store_true", help="agree to https://aka.ms/MinecraftEULA for the servers")
    parser.add_argument("--only", action="append", default=[], help="like forge-26.4.1, a loader or a Minecraft version")
    parser.add_argument("--jars", help="a folder with the jars to test, instead of the build folders")
    options = parser.parse_args()
    if not options.accept_eula:
        parser.error("add --accept-eula if you agree to the Minecraft EULA: https://aka.ms/MinecraftEULA")
    cases = [c for c in all_cases() if c.newest and (not options.only or {c.name, c.loader, c.mc} & set(options.only))]
    # One at a time: a server and a game together already take a lot of memory.
    results = [play_case(case, 25800 + 2 * i, options.jars) for i, case in enumerate(cases)]
    failed = [(c.name, name, error) for c, checks in results for name, error in checks if error]
    print(f"\n{len(results)} games, {sum(len(checks) for _, checks in results)} checks, {len(failed)} failed")
    for case, name, error in failed:
        print(f"FAIL {case}: {name}: {error}")
    raise SystemExit(bool(failed))


if __name__ == "__main__":
    main()
