# LightningCraft - 1.21.1 [Unofficial - DJ3 Port]

Unofficial NeoForge 1.21.1 port of [LightningCraft](https://github.com/sblectric/LightningCraft) by SBlectric, made for a private Divine Journey 3 modpack. Based on the unfinished 1.21.1 rewrite by Rumaruka.

- Lightning Energy (LE): Lightning Cells charged by lightning strikes through Air Terminals.
- Machines: Lightning Furnace, Crusher, Infusion Table, Electrostatic Generator, Charging Plate, Block Breaker, Miner, wireless transmitters and receivers, LE/FE converters and the Enchantment Reallocator.
- Electricium, Skyfather, Mystic and Kinetic gear, special swords, hammers, batteries, magnets and golf clubs.
- The Underworld dimension, with its mobs, TNTs, cannons, towers, water temples and ramparts.
- Optional integrations: JEI, Jade, Patchouli (Lightning Guide) and Tinkers' Construct (molten metals and tool materials).

Mod id `lightningcraft`. The 1.12.2 → 1.21.1 ID table and the port notes are kept outside this repository.

## Building
`./gradlew build` → `build/libs/LightningCraft - 1.21.1 [Unofficial - DJ3 Port].jar`.

GameTests: `./gradlew runGameTestServer`. The Tinkers' Construct and Mantle jars are expected in `libs/` (not in git); add `-PnoTinkers` to run without them.

## License
MIT. See [LICENSE](LICENSE).
