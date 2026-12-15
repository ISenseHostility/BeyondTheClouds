# Beyond The Clouds

A Minecraft mod that improves sky exploration. It adds floating islands high above the overworld, along with a few sky-themed blocks and items.

- **Minecraft:** 1.21.7 – 1.21.8
- **Loaders:** Fabric and NeoForge, built from one codebase with [Architectury](https://docs.architectury.dev/)
- **Requires:** Architectury API, plus Fabric API on Fabric

## Content

- **Floating islands.** Clusters of small and medium islands (plain, lake, cherry, pale, mossy and swamp variants) generate between Y 230 and 280 in overworld biomes.
- **Gaseous vent.** Light it with flint and steel or a fire charge to make an **active gaseous vent**. An active vent pushes an updraft column up to 11 blocks into the air. The updraft carries entities upward and cancels fall damage. Sneak to drift down slowly instead.
- **Floatberries.** Eating them gives a short burst of levitation. Use them on dirt or grass to plant a floatberry bush, then harvest more berries from the bush once it ripens.

## Project layout

| Module     | Contents                                                                        |
|------------|---------------------------------------------------------------------------------|
| `common`   | All gameplay code, assets and data (blocks, items, worldgen, loot tables, tags) |
| `fabric`   | Fabric entry points and client render-layer setup                               |
| `neoforge` | NeoForge entry point                                                            |

## Building

Requires JDK 21.

```bash
./gradlew build
```

The mod jars are written to `fabric/build/libs/` and `neoforge/build/libs/`. Use the jar without a classifier, not `-sources` or `-dev-shadow`.

To start a development client or server:

```bash
./gradlew :fabric:runClient
```

```bash
./gradlew :neoforge:runClient
```

## License

Copyright (c) 2025 Respawned. All rights reserved. See [LICENSE.txt](LICENSE.txt).
