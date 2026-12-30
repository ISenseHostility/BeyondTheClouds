<div align="center" style="text-align: center">
<img src="https://raw.githubusercontent.com/ISenseHostility/BeyondTheClouds/main/.github/media/banner.png" alt="Beyond The Clouds: floating islands high in the sky" width="100%" style="image-rendering: pixelated">
<br><br>
<img src="https://raw.githubusercontent.com/ISenseHostility/BeyondTheClouds/main/.github/media/badge-minecraft.png" alt="Minecraft 1.20.1 - 26.4.1" width="206" style="image-rendering: pixelated">
<img src="https://raw.githubusercontent.com/ISenseHostility/BeyondTheClouds/main/.github/media/badge-loaders.png" alt="Loaders: Fabric, Forge and NeoForge" width="270" style="image-rendering: pixelated">
<img src="https://raw.githubusercontent.com/ISenseHostility/BeyondTheClouds/main/.github/media/badge-license.png" alt="License: All Rights Reserved" width="234" style="image-rendering: pixelated">
<br><br>
<a href="https://modrinth.com/mod/fabric-api"><img src="https://raw.githubusercontent.com/ISenseHostility/BeyondTheClouds/main/.github/media/button-fabric-api.png" alt="Requires Fabric API on Fabric" width="204" style="image-rendering: pixelated"></a>
<a href="https://github.com/ISenseHostility/BeyondTheClouds"><img src="https://raw.githubusercontent.com/ISenseHostility/BeyondTheClouds/main/.github/media/button-source.png" alt="Source code on GitHub" width="148" style="image-rendering: pixelated"></a>
</div>

<br>

<img src="https://raw.githubusercontent.com/ISenseHostility/BeyondTheClouds/main/.github/media/header-about.png" alt="About" width="100%" style="image-rendering: pixelated">

**Beyond The Clouds** makes the sky worth exploring. Clusters of floating islands drift high above the overworld, each with its own small biome. Gaseous vents push columns of rising air into the sky, and floatberries let you float up for a closer look.

<img src="https://raw.githubusercontent.com/ISenseHostility/BeyondTheClouds/main/.github/media/header-features.png" alt="Features" width="100%" style="image-rendering: pixelated">

<table>
  <tr>
    <td width="48"><img src="https://raw.githubusercontent.com/ISenseHostility/BeyondTheClouds/main/.github/media/feature-islands.png" alt="" width="32" style="image-rendering: pixelated"></td>
    <td><b>Floating islands</b><br>Clusters of small and medium islands in seven styles: plain, lake, cherry, pale garden, mossy, swamp and vent. Minecraft 1.20.1 and 1.21.1 have no pale garden, so there it's a dark oak island hung with cobwebs.</td>
  </tr>
  <tr>
    <td><img src="https://raw.githubusercontent.com/ISenseHostility/BeyondTheClouds/main/.github/media/feature-vent.png" alt="" width="32" style="image-rendering: pixelated"></td>
    <td><b>Gaseous vents</b><br>Find them on vent islands, in patches of bare rock. Light one with flint and steel or a fire charge, and it starts to glow, smoke and crackle.</td>
  </tr>
  <tr>
    <td><img src="https://raw.githubusercontent.com/ISenseHostility/BeyondTheClouds/main/.github/media/feature-updraft.png" alt="" width="32" style="image-rendering: pixelated"></td>
    <td><b>Updrafts</b><br>An active vent builds a column of rising air up to 11 blocks tall. It carries you up and cancels fall damage.</td>
  </tr>
  <tr>
    <td><img src="https://raw.githubusercontent.com/ISenseHostility/BeyondTheClouds/main/.github/media/feature-floatberries.png" alt="" width="32" style="image-rendering: pixelated"></td>
    <td><b>Floatberries</b><br>A light snack that lifts you with 10 seconds of Levitation, then lets you float back down. You can eat them even when you're full.</td>
  </tr>
  <tr>
    <td><img src="https://raw.githubusercontent.com/ISenseHostility/BeyondTheClouds/main/.github/media/feature-bush.png" alt="" width="32" style="image-rendering: pixelated"></td>
    <td><b>Floatberry bushes</b><br>They grow wild on vent islands. Plant floatberries to grow your own bush, then pick more berries once it ripens. Landing in one cancels fall damage.</td>
  </tr>
  <tr>
    <td><img src="https://raw.githubusercontent.com/ISenseHostility/BeyondTheClouds/main/.github/media/feature-loaders.png" alt="" width="32" style="image-rendering: pixelated"></td>
    <td><b>Fabric, Forge and NeoForge</b><br>The same content on every loader, for Minecraft 1.20.1, 1.21.1, 26.1 and 26.4.</td>
  </tr>
</table>

<img src="https://raw.githubusercontent.com/ISenseHostility/BeyondTheClouds/main/.github/media/header-how-it-works.png" alt="How it works" width="100%" style="image-rendering: pixelated">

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

> **Note:** Gaseous vents have no recipe: mine them on vent islands with a pickaxe. Floatberries come from the bushes there, and you can also brush them out of the suspicious sand on small lake islands. In a world you already have, vent islands only appear in parts that weren't generated yet. In the creative inventory, vents are under Natural Blocks and floatberries under Food & Drinks.

<img src="https://raw.githubusercontent.com/ISenseHostility/BeyondTheClouds/main/.github/media/header-installation.png" alt="Installation" width="100%" style="image-rendering: pixelated">

Pick the file for your Minecraft version: 1.20.1, 1.21.1, 26.1 or 26.4. The 26.1 file also works on 26.1.1 and 26.1.2, and the 26.4 file on 26.4.1.

**Fabric:** install [Fabric Loader](https://fabricmc.net/use/) for your Minecraft version, then put Beyond The Clouds and [Fabric API](https://modrinth.com/mod/fabric-api) in your `mods` folder.

**Forge:** install [Forge](https://files.minecraftforge.net/) for your Minecraft version, then put Beyond The Clouds in your `mods` folder.

**NeoForge:** install [NeoForge](https://neoforged.net/) for your Minecraft version, then put Beyond The Clouds in your `mods` folder. On Minecraft 1.20.1, use the Forge file: NeoForge for 1.20.1 runs it.

The mod is needed on both the server and the client.

<img src="https://raw.githubusercontent.com/ISenseHostility/BeyondTheClouds/main/.github/media/header-support.png" alt="Support" width="100%" style="image-rendering: pixelated">

Found a bug or have an idea? [Open an issue on GitHub](https://github.com/ISenseHostility/BeyondTheClouds/issues). If you're reporting a bug, include your Minecraft version, your loader and its version, and your log file if the game crashed.
