# Changelog

Each release takes its notes from the section below whose `## ` heading lists the version being published. A jar's version is its Minecraft version followed by `mod_patch` from `gradle.properties`, so one section can cover every Minecraft version, e.g. `## 26.1.0, 26.2.0, 26.3.0, 26.4.0`. Add a new section at the top before you publish.

## 26.1.0, 26.2.0, 26.3.0, 26.4.0

### Changed
- Updated to Minecraft 26.1, 26.1.1, 26.1.2, 26.2, 26.3 and 26.4. Each Minecraft version has its own download: 26.1.0 is for 26.1 to 26.1.2, 26.2.0 for 26.2, 26.3.0 for 26.3 and 26.4.0 for 26.4.
- Requires Java 25 and the Architectury API for your Minecraft version: 20.0.4 or newer on 26.1 to 26.1.2, 21.2.14 on 26.2, 22.1.7 on 26.3 and 23.2.3 on 26.4.
- On NeoForge, the 26.1.0 download needs Minecraft 26.1.2 and NeoForge 26.1.2.21 or newer: Architectury API does not load on older NeoForge builds, including all of those for Minecraft 26.1 and 26.1.1. On Fabric it runs on 26.1, 26.1.1 and 26.1.2.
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
