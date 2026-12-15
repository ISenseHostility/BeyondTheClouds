<div align="center">

<p><img src=".github/media/banner.png" alt="Beyond The Clouds: floating islands high in the sky" width="100%"></p>

<p>
<img src=".github/media/badge-minecraft.png" alt="Minecraft 26.1 - 26.4" height="22">
<img src=".github/media/badge-loaders.png" alt="Loaders: Fabric and NeoForge" height="22">
<a href="LICENSE.txt"><img src=".github/media/badge-license.png" alt="License: All Rights Reserved" height="22"></a>
</p>

<p>
<a href="https://modrinth.com/mod/beyond-the-clouds-mod"><img src=".github/media/button-modrinth.png" alt="Download on Modrinth" height="48"></a>
<a href="https://www.curseforge.com/minecraft/mc-mods/beyond-the-clouds"><img src=".github/media/button-curseforge.png" alt="Download on CurseForge" height="48"></a>
</p>

<p>
<a href="https://fabricmc.net/"><img src=".github/media/button-fabric.png" alt="Runs on Fabric" height="48"></a>
<a href="https://neoforged.net/"><img src=".github/media/button-neoforge.png" alt="Runs on NeoForge" height="48"></a>
<a href="https://modrinth.com/mod/architectury-api"><img src=".github/media/button-architectury.png" alt="Requires Architectury API" height="48"></a>
</p>

**[About](#about) · [Features](#features) · [How it works](#how-it-works) · [Installation](#installation) · [Building](#building) · [Support](#support)**

</div>

<br>

<a id="about"></a>
<img src=".github/media/header-about.png" alt="About" width="100%">

**Beyond The Clouds** makes the sky worth exploring. Clusters of floating islands drift high above the overworld, each with its own small biome. Gaseous vents push columns of rising air into the sky, and floatberries let you float up for a closer look.

The mod runs on Fabric and NeoForge from a single codebase, built with [Architectury](https://docs.architectury.dev/).

<a id="features"></a>
<img src=".github/media/header-features.png" alt="Features" width="100%">

<table>
  <tr>
    <td width="48" align="center"><img src=".github/media/feature-islands.png" alt="" width="32"></td>
    <td><b>Floating islands</b><br>Clusters of small and medium islands in six styles: plain, lake, cherry, pale garden, mossy and swamp.</td>
  </tr>
  <tr>
    <td align="center"><img src=".github/media/feature-vent.png" alt="" width="32"></td>
    <td><b>Gaseous vents</b><br>Light one with flint and steel or a fire charge, and it starts to glow, smoke and crackle.</td>
  </tr>
  <tr>
    <td align="center"><img src=".github/media/feature-updraft.png" alt="" width="32"></td>
    <td><b>Updrafts</b><br>An active vent builds a column of rising air up to 11 blocks tall. It carries you up and cancels fall damage.</td>
  </tr>
  <tr>
    <td align="center"><img src=".github/media/feature-floatberries.png" alt="" width="32"></td>
    <td><b>Floatberries</b><br>A light snack that gives 10 seconds of Levitation. You can eat them even when you're full.</td>
  </tr>
  <tr>
    <td align="center"><img src=".github/media/feature-bush.png" alt="" width="32"></td>
    <td><b>Floatberry bushes</b><br>Plant floatberries to grow a bush, then pick more berries once it ripens. Landing in one cancels fall damage.</td>
  </tr>
  <tr>
    <td align="center"><img src=".github/media/feature-loaders.png" alt="" width="32"></td>
    <td><b>Fabric and NeoForge</b><br>The same content on both loaders, for Minecraft 26.1 to 26.4.</td>
  </tr>
</table>

<a id="how-it-works"></a>
<img src=".github/media/header-how-it-works.png" alt="How it works" width="100%">

### Floating islands

- Island clusters generate between **Y 230 and Y 280** above overworld biomes.
- There is about one cluster per 60 × 60 chunks (960 × 960 blocks), so you'll need to travel to find the next one.
- To find the nearest cluster, run `/locate structure beyond_the_clouds:floating_islands`.

### Gaseous vents and updrafts

1. Use **flint and steel** or a **fire charge** on a gaseous vent. It turns into an **active gaseous vent**, which gives off light level 7.
2. Half a second later, an **updraft column** rises from the vent, up to 11 blocks high.
3. While you're inside the updraft you rise steadily, and your fall distance resets. **Sneak** to sink slowly instead.
4. A block placed in the column cuts it off at that point. Remove the block and the updraft grows back. Break the vent and the whole column disappears.

Vents need a pickaxe to drop. An active vent drops as a dormant vent, unless the pickaxe has Silk Touch.

### Floatberries and bushes

- Eat **floatberries** for 2 hunger points and 10 seconds of Levitation.
- Place floatberries on dirt, grass or farmland to plant a **floatberry bush**. It ripens in light level 9 or higher, and bone meal ripens it straight away.
- Use a ripe bush to pick 2 or 3 berries. The bush then starts growing again.
- Bushes slow down anything that walks through them, like sweet berry bushes but without the thorns.

> [!NOTE]
> For now, gaseous vents and floatberries are only in the creative inventory, under Natural Blocks and Food & Drinks. They don't have recipes yet, and the islands don't contain them.

<a id="installation"></a>
<img src=".github/media/header-installation.png" alt="Installation" width="100%">

Pick the download for your Minecraft version. Each one needs these loader and Architectury API versions, or newer:

| Minecraft            | Download | Fabric Loader | NeoForge                | Architectury API |
|----------------------|----------|---------------|-------------------------|------------------|
| 26.1, 26.1.1, 26.1.2 | `26.1.x` | 0.18.5        | 26.1.2.21 (26.1.2 only) | 20.0.4           |
| 26.2                 | `26.2.x` | 0.19.5        | 26.2                    | 21.2.14          |
| 26.3                 | `26.3.x` | 0.19.5        | 26.3                    | 22.1.7           |
| 26.4                 | `26.4.x` | 0.20.0        | 26.4                    | 23.2.3           |

On NeoForge, Architectury API needs NeoForge 26.1.2.21 or newer, so the mod runs on Minecraft 26.1.2 but not on 26.1 or 26.1.1. On Fabric it runs on all three.

**Fabric**

1. Install [Fabric Loader](https://fabricmc.net/use/) for your Minecraft version.
2. Put these in your `mods` folder:
   - Beyond The Clouds, from [Modrinth](https://modrinth.com/mod/beyond-the-clouds-mod) or [CurseForge](https://www.curseforge.com/minecraft/mc-mods/beyond-the-clouds)
   - [Fabric API](https://modrinth.com/mod/fabric-api)
   - [Architectury API](https://modrinth.com/mod/architectury-api)

**NeoForge**

1. Install [NeoForge](https://neoforged.net/) for your Minecraft version.
2. Put these in your `mods` folder:
   - Beyond The Clouds, from [Modrinth](https://modrinth.com/mod/beyond-the-clouds-mod) or [CurseForge](https://www.curseforge.com/minecraft/mc-mods/beyond-the-clouds)
   - [Architectury API](https://modrinth.com/mod/architectury-api)

The mod is needed on both the server and the client.

<a id="building"></a>
<img src=".github/media/header-building.png" alt="Building" width="100%">

You'll need JDK 25. Each build targets one Minecraft version, picked with `-Pmc` (`26.1`, `26.2`, `26.3` or `26.4`; `mc` in `gradle.properties` is the default):

```bash
./gradlew build -Pmc=26.1
```

The jars are written to `fabric/build/<mc>/libs/` and `neoforge/build/<mc>/libs/`. Use the jar without a classifier, not `-sources` or `-dev`. The `26.1` build is the one for 26.1, 26.1.1 and 26.1.2 (26.1.2 only on NeoForge).

To start a development client:

```bash
./gradlew :fabric:runClient -Pmc=26.4
```

```bash
./gradlew :neoforge:runClient -Pmc=26.4
```

| Module     | Contents                                                                        |
|------------|---------------------------------------------------------------------------------|
| `common`   | All gameplay code, assets and data (blocks, items, worldgen, loot tables, tags) |
| `fabric`   | Fabric entry point                                                              |
| `neoforge` | NeoForge entry point                                                            |

### Versions

Each Minecraft target has a file in [`versions/`](versions) with its Minecraft, loader, Fabric API, NeoForge and Architectury versions, and the Minecraft versions its jars are published for.

Most code is shared by every target. Where Minecraft changed, the code that differs lives in folders next to `src/main`:

- `src/before-<version>/` is used by targets older than that version.
- `src/since-<version>/` is used by that version and newer ones.

For example, `common/src/before-26.3/` and `common/src/since-26.3/` each hold their own `ModBlock` class, and the loot tables in the format of their Minecraft versions. Both folders define the same classes, so the rest of the code doesn't need to know which one it gets.

To add a new Minecraft version, copy the newest file in `versions/`, update its versions, and build with `-Pmc=<new version>`.

### Publishing a release

1. Raise `mod_patch` in `gradle.properties`. Each jar's version is `<Minecraft target>.<mod_patch>`, for example `26.4.1`.
2. Add a section with the release notes to [`CHANGELOG.md`](CHANGELOG.md). Its heading lists every version it covers, for example `## 26.1.1, 26.2.1, 26.3.1, 26.4.1`.
3. In the Actions tab, run the **Publish** workflow. Pick one Minecraft target, or `all`. It builds the jars for each target and checks the whole release with a dry run. Then it uploads the jars to Modrinth and CurseForge.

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
