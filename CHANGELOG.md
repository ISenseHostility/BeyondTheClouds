# Changelog

Each release takes its notes from the section below whose `## ` heading lists the version being published. A jar's version is its Minecraft version without the leading `1.`, followed by `mod_patch` from `gradle.properties`, so one section can cover every Minecraft version, e.g. `## 20.1.1, 21.1.1, 26.1.1, 26.4.1`. Add a new section at the top before you publish.

## 20.1.4, 21.1.4, 26.1.4, 26.4.4

You can now find gaseous vents and floatberry bushes in survival. The new islands only appear in parts of the world that weren't generated yet.

### Added
- Vent islands, small and medium. Small ones have one gaseous vent, medium ones have three, one of them already lit. Floatberry bushes grow around them. Mine the vents with a pickaxe to take them home.
- Use a shovel on an active vent to put it out. The items that do this are listed in the item tag `beyond_the_clouds:vent_extinguishers`, so data packs can change them.
- Burning projectiles light gaseous vents: flaming arrows, and the fire charges that dispensers shoot.

### Fixed
- Red mushrooms on the small cherry island broke as soon as a block next to them changed. They now grow on podzol, on newly generated islands.
- Snow that lay on a gaseous vent blocked its updraft. It now melts when you light the vent.

## 20.1.3, 21.1.3, 26.1.3, 26.4.3

### Added
- Floatberries can be composted, with the same 30% chance as sweet berries.
- You can breed foxes with floatberries, as with sweet berries.
- The items that light gaseous vents are listed in the item tag `beyond_the_clouds:vent_igniters`, so data packs can change them. It holds `#minecraft:creeper_igniters` (flint and steel and fire charges), as before.

### Fixed
- Eating floatberries on the ground lifted you about 10 blocks, then dropped you for fall damage. They now also give 15 seconds of Slow Falling, which outlasts the 10 seconds of Levitation by 5 seconds, so you float back down.

## 26.4.2

### Changed
- Updated to Minecraft 26.4.1. The 26.4.2 download runs on both 26.4 and 26.4.1, on Fabric, Forge and NeoForge.

## 20.1.1, 21.1.1, 26.1.1, 26.4.1

### Added
- Minecraft 1.20.1 and 1.21.1. Each Minecraft version has its own download: 20.1.1 is for 1.20.1, 21.1.1 for 1.21.1, 26.1.1 for 26.1 to 26.1.2 and 26.4.1 for 26.4.
- Forge, on every Minecraft version. On 1.20.1, NeoForge runs the Forge jar.
- On 1.20.1 and 1.21.1, blocks those versions don't have are swapped for look-alikes: the pale garden island becomes a dark oak island with podzol, moss carpets, brown mushrooms and cobwebs, the cherry island's trunk is cherry wood, bushes are ferns and wildflowers are dandelions and oxeye daisies.
- The suspicious sand on small lake islands now has loot: brushing it can give floatberries, feathers, clay, gold nuggets, an emerald or a phantom membrane. Data packs can change it in the loot table `beyond_the_clouds:archaeology/floating_island`.
- The entity types updrafts don't lift (dropped items, experience orbs and falling blocks) are listed in the entity type tag `beyond_the_clouds:not_lifted_by_updrafts`, so data packs can change them.

### Fixed
- Leaves on the medium swamp island and the small pale island decayed after the island generated.
- Water flowed out of the ponds on the medium swamp, small cherry and small lake islands through gaps in their sides.
- Red mushrooms on the medium swamp island broke as soon as a block next to them changed. They now grow on podzol.
- Island clusters could reach down below the clouds, to about Y 150. They now stay between about Y 190 and Y 310, so each cluster has fewer islands than before.
- Updrafts carried dropped items and experience orbs up and off the island, and pushed players who were flying.

### Changed
- Minecraft 26.2 and 26.3 are no longer updated. Versions 26.2.0 and 26.3.0 stay available for them.
- The jars for 1.20.1 need Java 17, those for 1.21.1 Java 21 and those for 26.1 and 26.4 Java 25, the same as Minecraft itself.

## 26.1.0, 26.2.0, 26.3.0, 26.4.0

### Changed
- Updated to Minecraft 26.1, 26.1.1, 26.1.2, 26.2, 26.3 and 26.4. Each Minecraft version has its own download: 26.1.0 is for 26.1 to 26.1.2, 26.2.0 for 26.2, 26.3.0 for 26.3 and 26.4.0 for 26.4.
- No longer needs Architectury API. On Fabric it still needs Fabric API; on NeoForge it needs no other mods.
- Requires Java 25, like Minecraft 26.1 and newer.
- The mobs that walk through floatberry bushes without slowing down (foxes and bees) are now listed in the entity type tag `beyond_the_clouds:not_slowed_by_floatberry_bushes`, so data packs can change them.
- Minecraft 1.21.7 and 1.21.8 are no longer updated. Version 21.7.1 stays available for them.

## 21.7.1

### Fixed
- Gaseous vents now drop when mined with a pickaxe, and mine at the right speed.
- The active gaseous vent's crackling sound now plays.
- Floatberries can be planted on any dirt-type block or farmland. Planting plays the right sound and doesn't use up the berry in creative mode.
- Floating islands no longer generate in Nether and End biomes, where the build limit cut them off.
- Pistons now break updraft columns instead of pushing them.
- NeoForge dedicated servers crashed on startup with Architectury API 17.0.6. The mod now requires Architectury API 17.0.8 or newer.

### Changed
- Gaseous vents can also be lit with a fire charge.
- Active gaseous vents give off light, smoke and small flames.
- Updrafts lift every mob the same way, whatever its height. Sneak to sink slowly.
- Landing in a floatberry bush cancels fall damage.
- Updraft columns react as soon as a block is placed in them or removed, instead of being rescanned every half second.
- Island generation is faster: a failed island placement is no longer retried eight times.
- Marked as compatible with Minecraft 1.21.8.
- Added a mod icon and links to the source code and issue tracker.

## 21.7.0

### Added
- **Small Islands**
  - Lake Island: a compact island centered around a crystal-clear pond.
  - Plains Island: open grassy terrain dotted with wildflowers.
  - Cherry Island: pink-blossomed cherry grove suspended in the sky.
  - Swamp Island: murky waters with overhanging vines and lily pads.
  - Mossy Island: verdant moss-covered stones and lush undergrowth.
- **Medium Islands**
  - Plains Island: a larger rolling-hill landscape with abundant vanilla resources.
  - Swamp Island: an expansive swamp ecosystem with deeper pools and foggy patches.
