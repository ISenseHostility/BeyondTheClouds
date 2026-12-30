"""What the tests share: which servers to test, installing and running them, RCON, reading worlds, and starting the game.

Everything that is downloaded or written goes in build/test/, which is not part of the repository.
"""
import glob
import json
import os
import re
import shutil
import signal
import socket
import struct
import subprocess
import sys
import threading
import time
import urllib.request
import zipfile
import zlib

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
WORK = os.path.join(ROOT, "build", "test")
sys.path.insert(0, os.path.join(ROOT, "tools"))
import nbt  # noqa: E402

MOD = "beyond_the_clouds"
PLAYER = "Tester"


class Failure(Exception):
    """A check that did not hold."""


# ---------------------------------------------------------------- versions

def properties(path):
    with open(path) as f:
        return dict(line.strip().split("=", 1) for line in f if "=" in line and not line.startswith("#"))


def version_key(version):
    return [int(x) for x in re.findall(r"\d+", version)]


class Case:
    """One loader on one Minecraft version, with the jar that is made for it."""

    def __init__(self, loader, mc, target, props):
        self.loader, self.mc, self.target = loader, mc, target
        self.java = int(props["java_version"])
        # NeoForge for 1.20.1 runs the Forge jar.
        self.jar_loader = loader if loader in props["loaders"].split(",") else "forge"
        self.newest = mc == max(props["publish_minecraft_versions"].split(","), key=version_key)

    @property
    def name(self):
        return f"{self.loader}-{self.mc}"

    def at_least(self, version):
        return version_key(self.mc) >= version_key(version)


def all_cases():
    cases = []
    for path in sorted(glob.glob(os.path.join(ROOT, "versions", "*.properties")), key=lambda p: version_key(os.path.basename(p))):
        props = properties(path)
        target = os.path.basename(path).removesuffix(".properties")
        loaders = props["loaders"].split(",") + (["neoforge"] if props.get("neoforge_uses_forge_jar") == "true" else [])
        for mc in props["publish_minecraft_versions"].split(","):
            cases += [Case(loader.strip(), mc.strip(), target, props) for loader in loaders]
    return cases


def jar_version(target, patch):
    return f"{target.removeprefix('1.')}.{patch}"


def mod_patch():
    return int(properties(os.path.join(ROOT, "gradle.properties"))["mod_patch"])


def built_jar(case, folder=None):
    """The jar to test: from the build folders, or from a folder that holds jars of any one release."""
    if folder:
        found = glob.glob(os.path.join(folder, f"beyond-the-clouds-{case.jar_loader}-{case.target.removeprefix('1.')}.*.jar"))
        if len(found) != 1:
            raise SystemExit(f"{folder} should have one {case.jar_loader} jar for {case.target}, but has {found}")
        return found[0]
    path = os.path.join(ROOT, case.jar_loader, "build", case.target, "libs",
                        f"beyond-the-clouds-{case.jar_loader}-{jar_version(case.target, mod_patch())}.jar")
    if not os.path.exists(path):
        raise SystemExit(f"There is no {path}. Run ./gradlew build -Pmc={case.target} first.")
    return path


def last_release_jar(case):
    """The jar of the last published release before this one, from Modrinth."""
    with open(os.path.join(ROOT, "releases.json")) as f:
        releases = json.load(f)
    key = f"{case.target}-{case.jar_loader}"
    done = [int(n) for n, r in releases.items() if r["status"] == "published" and r["files"].get(key, {}).get("modrinth")]
    older = [n for n in done if n < mod_patch()] or done
    release = releases[str(max(older))]
    version = json.loads(fetch(f"https://api.modrinth.com/v2/version/{release['files'][key]['modrinth']}"))
    return download(version["files"][0]["url"], os.path.join(WORK, "downloads", version["files"][0]["filename"]))


# ---------------------------------------------------------------- downloads

_download_locks = {}
_locks_lock = threading.Lock()


def lock_for(key):
    with _locks_lock:
        return _download_locks.setdefault(key, threading.Lock())


def fetch(url, tries=4):
    for attempt in range(tries):
        try:
            request = urllib.request.Request(url, headers={"User-Agent": "mod-test"})
            with urllib.request.urlopen(request, timeout=60) as response:
                return response.read()
        except OSError as e:
            if attempt == tries - 1:
                raise RuntimeError(f"{url}: {e}") from e
            time.sleep(20 * (attempt + 1))


def download(url, path):
    with lock_for(path):
        if not os.path.exists(path):
            os.makedirs(os.path.dirname(path), exist_ok=True)
            data = fetch(url)
            with open(path + ".part", "wb") as f:
                f.write(data)
            os.replace(path + ".part", path)
    return path


def java_home(version):
    homes = [os.environ.get(f"JAVA{version}_HOME", "")] + sorted(glob.glob(f"/usr/lib/jvm/*{version}*"))
    for home in homes:
        if home and os.path.exists(os.path.join(home, "bin", "java")):
            return home
    raise SystemExit(f"Java {version} is not installed (looked in JAVA{version}_HOME and /usr/lib/jvm).")


def fabric_api(mc):
    base = "https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api"
    versions = re.findall(r"<version>([^<]+)</version>", fetch(f"{base}/maven-metadata.xml").decode())
    newest = max((v for v in versions if v.endswith("+" + mc)), key=version_key)
    return download(f"{base}/{newest}/fabric-api-{newest}.jar", os.path.join(WORK, "downloads", f"fabric-api-{newest}.jar"))


def newest_loader(loader, mc):
    """The newest version of a loader for a Minecraft version, betas included."""
    if loader == "fabric":
        return json.loads(fetch(f"https://meta.fabricmc.net/v2/versions/loader/{mc}"))[0]["loader"]["version"]
    if loader == "forge":
        promos = json.loads(fetch("https://files.minecraftforge.net/net/minecraftforge/forge/promotions_slim.json"))
        return promos["promos"][f"{mc}-latest"]
    if mc == "1.20.1":
        artifact, prefix = "forge", "1.20.1-47.1."
    else:
        artifact, prefix = "neoforge", (mc.removeprefix("1.") if mc.startswith("1.") else ".".join((mc.split(".") + ["0"])[:3])) + "."
    versions = json.loads(fetch(f"https://maven.neoforged.net/api/maven/versions/releases/net/neoforged/{artifact}"))["versions"]
    return max((v for v in versions if v.startswith(prefix)), key=version_key)


def install_server(case):
    """Installs a server the way its loader's site says, and returns its folder. Kept for the next run."""
    version = newest_loader(case.loader, case.mc)
    folder = os.path.join(WORK, "install", f"{case.name}-{version}")
    with lock_for(folder):
        if os.path.exists(os.path.join(folder, "installed")):
            return folder
        shutil.rmtree(folder, ignore_errors=True)
        os.makedirs(folder)
        if case.loader == "fabric":
            installer = json.loads(fetch("https://meta.fabricmc.net/v2/versions/installer"))[0]["version"]
            download(f"https://meta.fabricmc.net/v2/versions/loader/{case.mc}/{version}/{installer}/server/jar",
                     os.path.join(folder, "fabric-server.jar"))
        else:
            if case.loader == "forge":
                full = f"{case.mc}-{version}"
                url = f"https://maven.minecraftforge.net/net/minecraftforge/forge/{full}/forge-{full}-installer.jar"
            else:
                artifact = "forge" if case.mc == "1.20.1" else "neoforge"
                url = f"https://maven.neoforged.net/releases/net/neoforged/{artifact}/{version}/{artifact}-{version}-installer.jar"
            installer = download(url, os.path.join(WORK, "downloads", f"{case.loader}-{os.path.basename(url)}"))
            for attempt in range(4):
                with open(os.path.join(folder, "install.log"), "w") as log:
                    done = subprocess.run([os.path.join(java_home(case.java), "bin", "java"), "-jar", installer, "--installServer"],
                                          cwd=folder, stdout=log, stderr=subprocess.STDOUT)
                if done.returncode == 0:
                    break
                time.sleep(60)
            else:
                raise RuntimeError(f"Installing {case.name} failed, see {folder}/install.log")
        open(os.path.join(folder, "installed"), "w").close()
    return folder


# ---------------------------------------------------------------- server

class Rcon:
    def __init__(self, port, password):
        self.socket = socket.create_connection(("127.0.0.1", port), timeout=300)
        self.lock = threading.Lock()
        self._send(3, password)
        if self._receive()[0] == -1:
            raise RuntimeError("RCON login refused")

    def _send(self, kind, text):
        data = struct.pack("<ii", 7, kind) + text.encode() + b"\0\0"
        self.socket.sendall(struct.pack("<i", len(data)) + data)

    def _read(self, n):
        data = b""
        while len(data) < n:
            part = self.socket.recv(n - len(data))
            if not part:
                raise ConnectionError("the server closed the RCON connection")
            data += part
        return data

    def _receive(self):
        size = struct.unpack("<i", self._read(4))[0]
        data = self._read(size)
        return struct.unpack("<i", data[:4])[0], data[8:-2].decode("utf-8", "replace")

    def command(self, text):
        with self.lock:
            self._send(2, text)
            answer = self._receive()[1]
            # Answers over 4096 bytes come in parts.
            if len(answer.encode()) >= 4096:
                self.socket.settimeout(0.5)
                try:
                    while True:
                        answer += self._receive()[1]
                except TimeoutError:
                    pass
                finally:
                    self.socket.settimeout(300)
            return answer


SERVER_PROPERTIES = {
    "online-mode": "false", "enforce-secure-profile": "false", "spawn-protection": "0", "pause-when-empty-seconds": "-1",
    "enable-rcon": "true", "rcon.password": "test", "broadcast-rcon-to-ops": "false", "max-tick-time": "-1",
    "view-distance": "8", "simulation-distance": "8", "sync-chunk-writes": "false", "difficulty": "easy",
    "gamemode": "survival", "allow-flight": "true", "motd": "test", "white-list": "false", "server-ip": "127.0.0.1",
}


class Server:
    """A dedicated server in a folder of its own. Its world stays when it's started again with another jar."""

    def __init__(self, case, name, port, seed, extra_mods=(), properties=None):
        self.case, self.port, self.process, self.rcon = case, port, None, None
        self.folder = os.path.join(WORK, "run", name)
        shutil.rmtree(self.folder, ignore_errors=True)
        shutil.copytree(install_server(case), self.folder, copy_function=_link)
        self.extra_mods = list(extra_mods)
        with open(os.path.join(self.folder, "eula.txt"), "w") as f:
            f.write("eula=true\n")
        settings = SERVER_PROPERTIES | {"server-port": str(port), "query.port": str(port), "rcon.port": str(port + 1),
                                        "level-seed": str(seed)} | (properties or {})
        with open(os.path.join(self.folder, "server.properties"), "w") as f:
            f.writelines(f"{k}={v}\n" for k, v in settings.items())
        self.starts = 0
        self.new_rules = False

    def start(self, jar, timeout=600):
        mods = os.path.join(self.folder, "mods")
        shutil.rmtree(mods, ignore_errors=True)
        os.makedirs(mods)
        wanted = [jar, *self.extra_mods] + ([fabric_api(self.case.mc)] if self.case.loader == "fabric" else [])
        for mod in wanted:
            shutil.copy(mod, mods)
        home = java_home(self.case.java)
        memory = ["-Xmx2G", "-XX:+UseSerialGC"]
        if self.case.loader == "fabric":
            command = [os.path.join(home, "bin", "java"), *memory, "-jar", "fabric-server.jar", "nogui"]
        else:
            with open(os.path.join(self.folder, "user_jvm_args.txt"), "w") as f:
                f.write("\n".join(memory) + "\n")
            command = ["sh", "run.sh", "nogui"]
        self.starts += 1
        self.log_path = os.path.join(self.folder, f"server-{self.starts}.log")
        env = dict(os.environ, JAVA_HOME=home, PATH=os.path.join(home, "bin") + os.pathsep + os.environ["PATH"])
        self.process = subprocess.Popen(command, cwd=self.folder, env=env, stdin=subprocess.DEVNULL,
                                        stdout=open(self.log_path, "w"), stderr=subprocess.STDOUT, start_new_session=True)
        end = time.time() + timeout
        while not re.search(r"Done \([\d.,]+s\)!", self.log()):
            if self.process.poll() is not None:
                raise Failure(f"the server stopped while starting, see {self.log_path}")
            if time.time() > end:
                raise Failure(f"the server didn't start in {timeout} s, see {self.log_path}")
            time.sleep(0.5)
        for _ in range(120):
            try:
                self.rcon = Rcon(self.port + 1, "test")
                break
            except OSError:
                time.sleep(0.5)
        else:
            raise Failure("RCON doesn't answer")
        # Game rules got new names in 1.21.11, like random_tick_speed for randomTickSpeed.
        self.new_rules = "Incorrect" in self.cmd("gamerule randomTickSpeed")
        return self

    def log(self):
        with open(self.log_path, errors="replace") as f:
            return f.read()

    def cmd(self, text):
        return self.rcon.command(text)

    def rule(self, name, value):
        """Sets a game rule by its old name, or its new one on versions that renamed it."""
        renamed = {"doMobSpawning": "spawn_mobs", "doDaylightCycle": "advance_time", "doWeatherCycle": "advance_weather",
                   "randomTickSpeed": "random_tick_speed", "doImmediateRespawn": "immediate_respawn", "doTraderSpawning": "spawn_wandering_traders"}
        answer = self.cmd(f"gamerule {renamed[name] if self.new_rules else name} {value}")
        if "Incorrect" in answer or "Unknown" in answer:
            raise RuntimeError(f"gamerule {name}: {answer}")

    def test(self, condition):
        """Whether `execute if <condition>` passes."""
        answer = self.cmd(f"execute if {condition}")
        if "passed" in answer:
            return True
        if "failed" in answer:
            return False
        raise RuntimeError(f"execute if {condition}: {answer}")

    def block(self, pos, block):
        return self.test(f"block {pos[0]} {pos[1]} {pos[2]} {block}")

    def game_time(self):
        return int(re.search(r"\d+", self.cmd("time query gametime")).group())

    def wait_ticks(self, ticks, timeout=900):
        start = self.game_time()
        wait_for(lambda: self.game_time() >= start + ticks, f"{ticks} ticks", timeout, 0.1)

    def number(self, target, path):
        found = re.search(r"data: (-?[\d.]+(?:E-?\d+)?)", self.cmd(f"data get {target} {path}"))
        return float(found.group(1)) if found else None

    def forceload(self, x1, z1, x2, z2, timeout=900):
        """Loads the chunks from (x1, z1) up to (x2, z2), and waits until they are ready."""
        answer = self.cmd(f"forceload add {x1 * 16} {z1 * 16} {x2 * 16} {z2 * 16}")
        if "Too many" in answer or "Incorrect" in answer:
            raise RuntimeError(answer)
        for x in range(x1, x2 + 1):
            for z in range(z1, z2 + 1):
                # Checking a block fails as "not loaded" until its chunk is there.
                wait_for(lambda: self.loaded(x * 16, z * 16), f"chunk {x}, {z}", timeout, 0.2)

    def loaded(self, x, z):
        answer = self.cmd(f"execute if block {x} 319 {z} minecraft:bedrock")
        return "passed" in answer or "failed" in answer

    def save(self):
        self.cmd("save-all flush")

    def stop(self, timeout=180):
        if not self.process:
            return
        if self.process.poll() is None:
            try:
                self.cmd("stop")
            except (OSError, AttributeError):
                pass
            try:
                self.process.wait(timeout)
            except subprocess.TimeoutExpired:
                os.killpg(self.process.pid, signal.SIGKILL)
                self.process.wait()
        self.process = None

    def world(self):
        return World(os.path.join(self.folder, "world"))

    def mod_problems(self):
        """Lines of the log with an error or warning that has to do with the mod."""
        found = []
        level = False
        for line in self.log().splitlines():
            if re.match(r"^\[", line):
                level = bool(re.search(r"/(WARN|ERROR|FATAL)\]", line))
            if re.search(MOD + r" \(version \S+ -> \S+\)", line):
                continue  # NeoForge lists the mods that were updated since the world was last opened.
            if level and re.search(MOD + "|beyondtheclouds|Beyond The Clouds", line):
                found.append(line)
            elif re.search(r"\b(at|by:) .*cc[./]respawned", line):
                found.append(line)
        return found


def _link(source, target):
    try:
        os.link(source, target)
    except OSError:
        shutil.copy2(source, target)


def wait_for(condition, what, timeout=300, pause=0.25):
    """Waits until the condition holds. The limit is generous, so that a slow machine can't fail a check."""
    end = time.time() + timeout
    while True:
        value = condition()
        if value:
            return value
        if time.time() > end:
            raise Failure(f"waited {timeout} s for {what}")
        time.sleep(pause)


# ---------------------------------------------------------------- worlds

class World:
    """Reads the blocks and structures of a saved overworld."""

    def __init__(self, folder):
        self.regions = next(p for p in (os.path.join(folder, "dimensions", "minecraft", "overworld", "region"),
                                        os.path.join(folder, "region")) if os.path.isdir(p))
        self.chunks, self.sections, self.files = {}, {}, {}

    def chunk(self, cx, cz):
        if (cx, cz) not in self.chunks:
            self.chunks[cx, cz] = self._read(cx, cz)
        return self.chunks[cx, cz]

    def _read(self, cx, cz):
        path = os.path.join(self.regions, f"r.{cx >> 5}.{cz >> 5}.mca")
        if path not in self.files:
            self.files[path] = open(path, "rb").read() if os.path.exists(path) else b""
        data = self.files[path]
        entry = 4 * ((cx & 31) + (cz & 31) * 32)
        if len(data) < 8192 or not int.from_bytes(data[entry:entry + 3], "big"):
            return None
        start = int.from_bytes(data[entry:entry + 3], "big") * 4096
        length = int.from_bytes(data[start:start + 4], "big")
        kind, body = data[start + 4], data[start + 5:start + 4 + length]
        if kind != 2:
            raise RuntimeError(f"chunk compression {kind} is not supported")
        return nbt.loads(zlib.decompress(body))[1]

    def is_full(self, cx, cz):
        chunk = self.chunk(cx, cz)
        return bool(chunk) and chunk["Status"].value.removeprefix("minecraft:") == "full"

    def _section(self, cx, cy, cz):
        key = cx, cy, cz
        if key not in self.sections:
            blocks = None
            chunk = self.chunk(cx, cz)
            for section in chunk["sections"].value if chunk else ():
                if section["Y"].value == cy and section.get("block_states"):
                    palette = [saved_state(s) for s in section["block_states"]["palette"].value]
                    data = section["block_states"].get("data")
                    if data is None:
                        blocks = [palette[0]] * 4096
                    else:
                        bits = max(4, (len(palette) - 1).bit_length())
                        mask, per_long, blocks = (1 << bits) - 1, 64 // bits, []
                        for value in data.value:
                            value &= 0xFFFFFFFFFFFFFFFF
                            for _ in range(per_long):
                                blocks.append(palette[min(value & mask, len(palette) - 1)])
                                value >>= bits
                        blocks = blocks[:4096]
            self.sections[key] = blocks
        return self.sections[key]

    def block(self, pos):
        """(name, properties) of the block at pos."""
        x, y, z = pos
        blocks = self._section(x >> 4, y >> 4, z >> 4)
        if blocks is None:
            return "minecraft:air", {}
        name, props = blocks[(y & 15) << 8 | (z & 15) << 4 | (x & 15)]
        return name, dict(props)

    def structure(self, cx, cz, name=f"{MOD}:floating_islands"):
        """The pieces of the structure that starts in a chunk: [(template, position, rotation, box)]."""
        chunk = self.chunk(cx, cz)
        start = chunk["structures"]["starts"].get(name) if chunk else None
        if not start or not start.get("Children"):
            return []
        pieces = []
        for piece in start["Children"].value:
            element = piece["pool_element"]
            if element.get("location"):
                pieces.append((element["location"].value, tuple(piece["Pos" + a].value for a in "XYZ"),
                               piece["rotation"].value.lower(), piece["BB"].value))
        return pieces


def saved_state(tag):
    """(name, properties) of a palette entry. Since 26.4 the default state of a block is saved as only its name."""
    if tag.type == nbt.COMPOUND and "" in tag.value:
        tag = tag[""]  # A string in a list that also has compounds.
    if tag.type == nbt.STRING:
        return tag.value, ()
    if "Name" in tag.value:
        return nbt.Structure.state_key(tag)
    properties = tag.get("properties")
    return tag["id"].value, tuple((k, v.value) for k, v in properties.value.items()) if properties else ()


def templates(jar):
    """The structures in a jar, by id: {id: [(position, name, properties)]}, with jigsaw blocks as what they turn into."""
    found = {}
    with zipfile.ZipFile(jar) as z:
        for path in z.namelist():
            match = re.match(rf"data/{MOD}/structures?/(.+)\.nbt$", path)
            if match:
                found[f"{MOD}:{match.group(1)}"] = read_template(z.read(path))
    return found


def read_template(data):
    import gzip
    root = nbt.loads(gzip.decompress(data))[1]
    palette = [nbt.Structure.state_key(s) for s in root["palette"].value]
    blocks = []
    for block in root["blocks"].value:
        name, props = palette[block["state"].value]
        if name == "minecraft:jigsaw":
            name, _, props = block["nbt"]["final_state"].value.partition("[")
            props = tuple(tuple(p.split("=")) for p in props.rstrip("]").split(",") if p)
        # 1.21.1 loads the islands of 1.20.1, and gives this block its new name.
        blocks.append((tuple(c.value for c in block["pos"].value), name, dict(props)))
    return {"size": tuple(c.value for c in root["size"].value), "blocks": blocks,
            "jigsaws": {tuple(c.value for c in b["pos"].value): b["nbt"]["final_state"].value
                        for b in root["blocks"].value if palette[b["state"].value][0] == "minecraft:jigsaw"}}


def rotate(pos, rotation):
    x, y, z = pos
    return {"none": (x, y, z), "clockwise_90": (-z, y, x), "clockwise_180": (-x, y, -z), "counterclockwise_90": (z, y, -x)}[rotation]


# ---------------------------------------------------------------- game

class Game:
    """The real game, joined to a server, on a screen of its own (Xvfb)."""

    def __init__(self, server, jar, name, extra_mods=()):
        self.server, self.case = server, server.case
        self.folder = os.path.join(WORK, "game", name)
        shutil.rmtree(self.folder, ignore_errors=True)
        mods = os.path.join(self.folder, "mods")
        os.makedirs(mods)
        for mod in [jar, *extra_mods] + ([fabric_api(self.case.mc)] if self.case.loader == "fabric" else []):
            shutil.copy(mod, mods)
        with open(os.path.join(self.folder, "options.txt"), "w") as f:
            f.write("pauseOnLostFocus:false\nonboardAccessibility:false\ntutorialStep:none\njoinedFirstServer:true\n"
                    "skipMultiplayerWarning:true\nrenderDistance:6\nsimulationDistance:5\nmaxFps:30\nguiScale:2\n"
                    "soundCategory_master:0.0\nnarrator:0\nautoJump:false\n")
        self.display = f":{server.port % 1000 + 100}"
        self.processes = []

    def start(self, timeout=900):
        self.processes.append(subprocess.Popen(["Xvfb", self.display, "-screen", "0", "1280x720x24", "-nolisten", "tcp"],
                                               stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, start_new_session=True))
        time.sleep(1)
        runtime = os.path.join(self.folder, "runtime")
        os.makedirs(runtime, mode=0o700)
        self.env = dict(os.environ, DISPLAY=self.display, LIBGL_ALWAYS_SOFTWARE="1", SDL_VIDEO_FORCE_EGL="1",
                        SDL_VIDEO_X11_FORCE_EGL="1", XDG_RUNTIME_DIR=runtime)
        version = f"{self.case.loader}:{self.case.mc}"
        if self.case.loader != "fabric":
            newest = newest_loader(self.case.loader, self.case.mc)
            if "beta" in newest or self.case.loader == "forge":
                version += ":unstable"
        self.log_path = os.path.join(self.folder, "game.log")
        command = ["portablemc", "--main-dir", os.path.join(WORK, "minecraft"), "start", "--mc-dir", self.folder,
                   "--join-server", "127.0.0.1", "--join-server-port", str(self.server.port), "-u", PLAYER, "--resolution", "1280x720",
                   "--jvm-arg=-Xmx2G", version]
        with lock_for("portablemc"):  # Two at once would download the same files over each other.
            for attempt in range(4):
                done = subprocess.run(command[:4] + ["--dry"] + command[4:], env=self.env, capture_output=True, text=True)
                if done.returncode == 0:
                    break
                time.sleep(60)
            else:
                raise RuntimeError(f"Installing the game failed: {done.stdout[-2000:]}{done.stderr[-2000:]}")
        game = subprocess.Popen(command, env=self.env, stdout=open(self.log_path, "w"), stderr=subprocess.STDOUT,
                                start_new_session=True)
        self.processes.append(game)

        def joined():
            if game.poll() is not None:
                raise Failure(f"the game stopped while starting, see {self.log_path}")
            if re.search(f"(Disconnecting|disconnected).*{PLAYER}", self.server.log()):
                raise Failure(f"the server refused the game, see {self.server.log_path}")
            return PLAYER in self.server.cmd("list")
        wait_for(joined, "the game to join the server", timeout, 1)
        return self

    def xdo(self, *arguments):
        return subprocess.run(["xdotool", *map(str, arguments)], env=self.env, capture_output=True, text=True).stdout

    def screenshot(self, name):
        path = os.path.join(self.folder, name + ".png")
        subprocess.run(["import", "-window", "root", path], env=self.env, check=True)
        return path

    def stop(self):
        for process in reversed(self.processes):
            if process.poll() is None:
                os.killpg(process.pid, signal.SIGTERM)
                try:
                    process.wait(20)
                except subprocess.TimeoutExpired:
                    os.killpg(process.pid, signal.SIGKILL)
                    process.wait()
        self.processes = []

    def mod_problems(self):
        with open(self.log_path, errors="replace") as f:
            return [line.strip() for line in f if re.search(r"/(WARN|ERROR|FATAL)\]", line) and MOD in line
                    or re.search(r"\b(at|by:) .*cc[./]respawned", line)]
