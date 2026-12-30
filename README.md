<div align="center">

<p><img src=".github/media/banner.png" alt="Beyond The Clouds: floating islands high in the sky" width="100%"></p>

<p>
<img src=".github/media/badge-minecraft.png" alt="Minecraft 1.20.1 - 26.4.1" width="206">
<img src=".github/media/badge-loaders.png" alt="Loaders: Fabric, Forge and NeoForge" width="270">
<a href="LICENSE.txt"><img src=".github/media/badge-license.png" alt="License: All Rights Reserved" width="234"></a>
</p>

<p>
<a href="https://modrinth.com/mod/beyond-the-clouds-mod"><img src=".github/media/button-modrinth.png" alt="Download on Modrinth" width="164"></a>
<a href="https://www.curseforge.com/minecraft/mc-mods/beyond-the-clouds"><img src=".github/media/button-curseforge.png" alt="Download on CurseForge" width="194"></a>
</p>

<p>
<a href="https://fabricmc.net/"><img src=".github/media/button-fabric.png" alt="Runs on Fabric" width="134"></a>
<a href="https://files.minecraftforge.net/"><img src=".github/media/button-forge.png" alt="Runs on Forge" width="130"></a>
<a href="https://neoforged.net/"><img src=".github/media/button-neoforge.png" alt="Runs on NeoForge" width="172"></a>
</p>

**[About](#about) · [Features](#features) · [How it works](#how-it-works) · [Installation](#installation) · [Building](#building) · [Support](#support)**

</div>

<br>

<a id="about"></a>
<img src=".github/media/header-about.png" alt="About" width="100%">

**Beyond The Clouds** makes the sky worth exploring. Clusters of floating islands drift high above the overworld, each with its own small biome. Gaseous vents push columns of rising air into the sky, and floatberries let you float up for a closer look.

The mod runs on Fabric, Forge and NeoForge from a single codebase. Apart from Fabric API on Fabric, it needs no other mods.

<a id="features"></a>
<img src=".github/media/header-features.png" alt="Features" width="100%">

<table>
  <tr>
    <td width="48" align="center"><img src=".github/media/feature-islands.png" alt="" width="32"></td>
    <td><b>Floating islands</b><br>Clusters of small and medium islands in seven styles: plain, lake, cherry, pale garden, mossy, swamp and vent. Minecraft 1.20.1 and 1.21.1 have no pale garden, so there it's a dark oak island hung with cobwebs.</td>
  </tr>
  <tr>
    <td align="center"><img src=".github/media/feature-vent.png" alt="" width="32"></td>
    <td><b>Gaseous vents</b><br>Find them on vent islands, in patches of bare rock. Light one with flint and steel or a fire charge, and it starts to glow, smoke and crackle.</td>
  </tr>
  <tr>
    <td align="center"><img src=".github/media/feature-updraft.png" alt="" width="32"></td>
    <td><b>Updrafts</b><br>An active vent builds a column of rising air up to 11 blocks tall. It carries you up and cancels fall damage.</td>
  </tr>
  <tr>
    <td align="center"><img src=".github/media/feature-floatberries.png" alt="" width="32"></td>
    <td><b>Floatberries</b><br>A light snack that lifts you with 10 seconds of Levitation, then lets you float back down. You can eat them even when you're full.</td>
  </tr>
  <tr>
    <td align="center"><img src=".github/media/feature-bush.png" alt="" width="32"></td>
    <td><b>Floatberry bushes</b><br>They grow wild on vent islands. Plant floatberries to grow your own bush, then pick more berries once it ripens. Landing in one cancels fall damage.</td>
  </tr>
  <tr>
    <td align="center"><img src=".github/media/feature-loaders.png" alt="" width="32"></td>
    <td><b>Fabric, Forge and NeoForge</b><br>The same content on every loader, for Minecraft 1.20.1, 1.21.1, 26.1 and 26.4.</td>
  </tr>
</table>

<a id="how-it-works"></a>
<img src=".github/media/header-how-it-works.png" alt="How it works" width="100%">

### Floating islands

- Island clusters float above the clouds, from about **Y 190 up to Y 310**, over overworld biomes.
- There is about one cluster per 60 × 60 chunks (960 × 960 blocks), so you'll need to travel to find the next one.
- **Vent islands** have gaseous vents and floatberry bushes. Small ones have one vent, medium ones three, one of them already lit.
- To find the nearest cluster, run `/locate structure beyond_the_clouds:floating_islands`.

### Gaseous vents and updrafts

1. Use **flint and steel** or a **fire charge** on a gaseous vent. It turns into an **active gaseous vent**, which gives off light level 7. Data packs can add other items to the item tag `beyond_the_clouds:vent_igniters`. Flaming arrows light a vent too, and so do the fire charges a dispenser shoots at it.
2. Half a second later, an **updraft column** rises from the vent, up to 11 blocks high.
3. While you're inside the updraft you rise steadily, and your fall distance resets. **Sneak** to sink slowly instead.
4. A block placed in the column cuts it off at that point. Remove the block and the updraft grows back.
5. Use a **shovel** on the vent to put it out, or break it, and the whole column disappears. Data packs can add other items to the item tag `beyond_the_clouds:vent_extinguishers`.

Vents need a pickaxe to drop. An active vent drops as a dormant vent, unless the pickaxe has Silk Touch.

### Floatberries and bushes

- Eat **floatberries** for 2 hunger points, 10 seconds of Levitation and 15 seconds of Slow Falling. The Slow Falling lasts 5 seconds longer, so you float back down without fall damage.
- Place floatberries on dirt, grass or farmland to plant a **floatberry bush**. It ripens in light level 9 or higher, and bone meal ripens it straight away.
- Use a ripe bush to pick 2 or 3 berries. The bush then starts growing again.
- Bushes slow down anything that walks through them, like sweet berry bushes but without the thorns.
- Floatberries go in a composter, with the same chance as sweet berries, and you can breed foxes with them.

> [!NOTE]
> Gaseous vents have no recipe: mine them on vent islands with a pickaxe. Floatberries come from the bushes there, and you can also brush them out of the suspicious sand on small lake islands. In a world you already have, vent islands only appear in parts that weren't generated yet. In the creative inventory, vents are under Natural Blocks and floatberries under Food & Drinks.

<a id="installation"></a>
<img src=".github/media/header-installation.png" alt="Installation" width="100%">

Pick the download for your Minecraft version. Each one needs these versions, or newer:

| Minecraft            | Download | Fabric Loader | Fabric API | Forge | NeoForge                 |
|----------------------|----------|---------------|------------|-------|--------------------------|
| 1.20.1               | `20.1.x` | 0.16.14       | 0.92.13    | 47    | 47.1, with the Forge jar |
| 1.21.1               | `21.1.x` | 0.16.14       | 0.116.19   | 52    | 21.1                     |
| 26.1, 26.1.1, 26.1.2 | `26.1.x` | 0.18.5        | 0.145.1    | 62    | 26.1                     |
| 26.4, 26.4.1         | `26.4.x` | 0.20.0        | 0.169.4    | 67    | 26.4                     |

Minecraft 26.2 and 26.3 aren't updated any more. Versions 26.2.0 and 26.3.0 stay available for them.

**Fabric**

1. Install [Fabric Loader](https://fabricmc.net/use/) for your Minecraft version.
2. Put these in your `mods` folder:
   - Beyond The Clouds, from [Modrinth](https://modrinth.com/mod/beyond-the-clouds-mod) or [CurseForge](https://www.curseforge.com/minecraft/mc-mods/beyond-the-clouds)
   - [Fabric API](https://modrinth.com/mod/fabric-api)

**Forge**

1. Install [Forge](https://files.minecraftforge.net/) for your Minecraft version.
2. Put Beyond The Clouds, from [Modrinth](https://modrinth.com/mod/beyond-the-clouds-mod) or [CurseForge](https://www.curseforge.com/minecraft/mc-mods/beyond-the-clouds), in your `mods` folder.

**NeoForge**

1. Install [NeoForge](https://neoforged.net/) for your Minecraft version.
2. Put Beyond The Clouds, from [Modrinth](https://modrinth.com/mod/beyond-the-clouds-mod) or [CurseForge](https://www.curseforge.com/minecraft/mc-mods/beyond-the-clouds), in your `mods` folder. On Minecraft 1.20.1, NeoForge uses the Forge jar.

The mod is needed on both the server and the client.

<a id="building"></a>
<img src=".github/media/header-building.png" alt="Building" width="100%">

You'll need JDK 25 to build. Each build targets one Minecraft version, picked with `-Pmc` (`1.20.1`, `1.21.1`, `26.1` or `26.4`; `mc` in `gradle.properties` is the default):

```bash
./gradlew build -Pmc=26.1
```

The jars are written to `fabric/build/<mc>/libs/`, `forge/build/<mc>/libs/` and `neoforge/build/<mc>/libs/`. Use the jar without a classifier, not `-sources`, `-dev` or `-dev-shadow`. The `26.1` build is the one for 26.1, 26.1.1 and 26.1.2, and the `26.4` build the one for 26.4 and 26.4.1. There is no NeoForge build for 1.20.1: NeoForge for 1.20.1 is a fork of Forge and runs the Forge jar.

The jars for 1.20.1 are compiled for Java 17 and the jars for 1.21.1 for Java 21, like those Minecraft versions. Their development runs use Java 21, which Gradle looks for among your installed JDKs.

To start a development client:

```bash
./gradlew :fabric:runClient -Pmc=26.4
```

```bash
./gradlew :neoforge:runClient -Pmc=26.4
```

```bash
./gradlew :forge:runClient -Pmc=1.20.1
```

Forge's development runs only start for 1.20.1. From 1.21.1 on, Forge's bootstrap loads `common` a second time, next to the copy Architectury hands it, and stops on the duplicate packages. For those versions, test with the Fabric or NeoForge runs, or put the built Forge jar in a Forge installation.

| Module     | Contents                                                                        |
|------------|---------------------------------------------------------------------------------|
| `common`   | All gameplay code, assets and data (blocks, items, worldgen, loot tables, tags) |
| `fabric`   | Fabric entry point: registers the blocks and items, and fills the creative tabs |
| `forge`    | Forge entry point: the same, through Forge's events                             |
| `neoforge` | NeoForge entry point: the same, through NeoForge's events                       |

The build uses [Architectury](https://docs.architectury.dev/)'s Gradle plugins to share `common` between the loaders. The mod itself doesn't use Architectury API: `common` declares its blocks and items in a `ModRegistrar`, and each entry point registers them.

### Versions

Each Minecraft target has a file in [`versions/`](versions) with its Minecraft, Java, Fabric Loader, Fabric API, Forge and NeoForge versions, the loaders it's built for, and the Minecraft versions its jars are published for.

Most code is shared by every target. Where Minecraft changed, the code that differs lives in folders next to `src/main`:

- `src/before-<version>/` is used by targets older than that version.
- `src/since-<version>/` is used by that version and newer ones.
- `src/since-<version>-before-<version>/` is used from the first version up to, but not including, the second.

For example, `ModBlock` has a version for each span of Minecraft versions that needs one: in `common/src/before-1.21/`, `since-1.21-before-26.1/`, `since-26.1-before-26.3/` and `since-26.3/`. The folders define the same classes, so the rest of the code doesn't need to know which one it gets. The same goes for data: loot tables are in the format of their Minecraft versions.

`common` always uses the folder names of Minecraft 1.21 and newer (`structure`, `loot_table`, `tags/block`). For 1.20.1 the build renames them to the older plural names.

The islands are built in Minecraft 26.x and saved in `common/src/since-26.1/`. The copies for 1.20.1 and 1.21.1 in `common/src/before-26.1/` are made by [`tools/legacy_islands.py`](tools/legacy_islands.py), which swaps the blocks those versions don't have for look-alikes. Run it from the repository root after changing an island:

```bash
python3 tools/legacy_islands.py
```

The vent islands are made by [`tools/vent_islands.py`](tools/vent_islands.py), on the ground of the plain ones.

To add a new Minecraft version, copy the newest file in `versions/`, update its versions, and build with `-Pmc=<new version>`.

### Testing

`test/servertest.py` tests the built jars on real servers, for every loader and Minecraft version they're published for: vents, updrafts, bushes, drops, every island, and a world made with the last release. `test/playtest.py` plays them in the real game and takes screenshots. They need Java 17, 21 and 25, and starting the game also needs `portablemc`, Xvfb, `xdotool` and ImageMagick. Build every target first, then run:

```bash
python3 test/servertest.py --accept-eula
```

```bash
python3 test/playtest.py --accept-eula
```

Add `--only forge-26.4.1` to run a part. With `--accept-eula` you agree to the [Minecraft EULA](https://aka.ms/MinecraftEULA) for these servers.

### Publishing a release

1. Raise `mod_patch` in `gradle.properties`. Each jar's version is the Minecraft target without its leading `1.`, then `mod_patch`: for example `20.1.1` for 1.20.1 and `26.4.1` for 26.4.
2. Add a section with the release notes to [`CHANGELOG.md`](CHANGELOG.md). Its heading lists every version it covers, for example `## 20.1.1, 21.1.1, 26.1.1, 26.4.1`.
3. In the Actions tab, run the **Publish** workflow. Pick one Minecraft target and one loader, or `all`. It builds the jars for each target and checks the whole release with a dry run. Then it uploads the jars to Modrinth and CurseForge, and prints the ID each file got there.
4. Write those IDs to [`releases.json`](releases.json), which records what was uploaded for every release.

If a run stops halfway, never rerun it: that would upload its first files again. The step "Print the IDs of the uploads" shows which files did arrive. Start new runs for only the missing ones, with the inputs `minecraft`, `loader` and `target`. A CurseForge upload that failed without a clear refusal, like a timeout, may still have arrived, so look for it on CurseForge first. The workflow refuses a jar that's already on Modrinth for that loader.

The workflow needs two repository secrets: `MODRINTH_TOKEN` and `CURSEFORGE_TOKEN`. To check a release locally without uploading anything, run:

```bash
./gradlew build publishMods -PpublishDryRun=true -Pmc=26.4
```

<a id="support"></a>
<img src=".github/media/header-support.png" alt="Support" width="100%">

Found a bug or have an idea? [Open an issue](https://github.com/ISenseHostility/BeyondTheClouds/issues). If you're reporting a bug, include your Minecraft version, your loader and its version, and your log file if the game crashed.

<br>

<div align="center">

<img src=".github/media/icon.png" alt="Beyond The Clouds icon" width="96">

<sub>Copyright © 2025 Respawned. All rights reserved. See <a href="LICENSE.txt">LICENSE.txt</a>.</sub>

</div>
