<div align="center">

<p><img src=".github/media/banner.png" alt="Beyond The Clouds: floating islands high in the sky" width="100%"></p>

<p>
<img src=".github/media/badge-minecraft.png" alt="Minecraft 1.21.7 - 1.21.8" height="22">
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
    <td><b>Fabric and NeoForge</b><br>The same content on both loaders, for Minecraft 1.21.7 and 1.21.8.</td>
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

Vents need a pickaxe to drop. An active vent drops as an active vent.

### Floatberries and bushes

- Eat **floatberries** for 2 hunger points and 10 seconds of Levitation.
- Place floatberries on dirt, grass or farmland to plant a **floatberry bush**. It ripens in light level 9 or higher, and bone meal ripens it straight away.
- Use a ripe bush to pick 2 or 3 berries. The bush then starts growing again.
- Bushes slow down anything that walks through them, like sweet berry bushes but without the thorns.

> [!NOTE]
> For now, gaseous vents and floatberries are only in the creative inventory, under Natural Blocks and Food & Drinks. They don't have recipes yet, and the islands don't contain them.

<a id="installation"></a>
<img src=".github/media/header-installation.png" alt="Installation" width="100%">

**Fabric**

1. Install [Fabric Loader](https://fabricmc.net/use/) 0.16.14 or newer for Minecraft 1.21.7 or 1.21.8.
2. Put these in your `mods` folder:
   - Beyond The Clouds, from [Modrinth](https://modrinth.com/mod/beyond-the-clouds-mod) or [CurseForge](https://www.curseforge.com/minecraft/mc-mods/beyond-the-clouds)
   - [Fabric API](https://modrinth.com/mod/fabric-api)
   - [Architectury API](https://modrinth.com/mod/architectury-api) 17.0.8 or newer

**NeoForge**

1. Install [NeoForge](https://neoforged.net/) 21.7 or newer, for Minecraft 1.21.7 or 1.21.8.
2. Put these in your `mods` folder:
   - Beyond The Clouds, from [Modrinth](https://modrinth.com/mod/beyond-the-clouds-mod) or [CurseForge](https://www.curseforge.com/minecraft/mc-mods/beyond-the-clouds)
   - [Architectury API](https://modrinth.com/mod/architectury-api) 17.0.8 or newer

The mod is needed on both the server and the client.

<a id="building"></a>
<img src=".github/media/header-building.png" alt="Building" width="100%">

You'll need JDK 21.

```bash
./gradlew build
```

The jars are written to `fabric/build/libs/` and `neoforge/build/libs/`. Use the jar without a classifier, not `-sources` or `-dev-shadow`.

To start a development client:

```bash
./gradlew :fabric:runClient
```

```bash
./gradlew :neoforge:runClient
```

| Module     | Contents                                                                        |
|------------|---------------------------------------------------------------------------------|
| `common`   | All gameplay code, assets and data (blocks, items, worldgen, loot tables, tags) |
| `fabric`   | Fabric entry points and client render-layer setup                               |
| `neoforge` | NeoForge entry point                                                            |

### Publishing a release

1. Raise `mod_version` in `gradle.properties`, and add a `## <version>` section with the release notes to [`CHANGELOG.md`](CHANGELOG.md).
2. In the Actions tab, run the **Publish** workflow. It builds both jars and checks the whole release with a dry run. Then it uploads the jars to Modrinth and CurseForge.

The workflow needs two repository secrets: `MODRINTH_TOKEN` and `CURSEFORGE_TOKEN`. To check a release locally without uploading anything, run:

```bash
./gradlew build publishMods -PpublishDryRun=true
```

<a id="support"></a>
<img src=".github/media/header-support.png" alt="Support" width="100%">

Found a bug or have an idea? [Open an issue](https://github.com/ISenseHostility/BeyondTheClouds/issues). If you're reporting a bug, include your Minecraft version, your loader and its version, and your log file if the game crashed.

<br>

<div align="center">

<img src=".github/media/icon.png" alt="Beyond The Clouds icon" width="96">

<sub>Copyright © 2025 Respawned. All rights reserved. See <a href="LICENSE.txt">LICENSE.txt</a>.</sub>

</div>
