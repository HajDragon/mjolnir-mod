# Changelog

All notable changes to Mjolnir are listed here.

## [1.2.0] - 2026-12-09

### Added
- Support for Minecraft 26.4 (Fabric API 0.169.3+26.4 or newer). Jars: `mjolnir-1.2.0+26.4.jar`, `mjolnir-1.2.0+26.3.jar` and `mjolnir-1.2.0+26.2.jar`.

### Fixed
- A thrown hammer that flew into a chunk outside the simulation distance froze there and did not come back until you moved away or logged out. It now returns to you right away.

### Changed
- The project builds for 26.4 by default. Build for older versions with `-Pminecraft_version=26.3` or `-Pminecraft_version=26.2`.

## [1.1.0] - 2026-12-09

### Added
- Support for Minecraft 26.3 (Fabric API 0.169.0+26.3 or newer).
- One jar per Minecraft version, with the version in the file name: `mjolnir-1.1.0+26.3.jar` and `mjolnir-1.1.0+26.2.jar`.
- Logo and screenshots in the README.

### Changed
- The spinning of a thrown hammer is now drawn in a way that works on both 26.2 and 26.3. It looks the same as before.
- Each jar only loads on its own Minecraft version, so you can't install the wrong one by mistake.
- The project builds for 26.3 by default. Build for 26.2 with `./gradlew build -Pminecraft_version=26.2`.

Gameplay is unchanged from 1.0.0.

## [1.0.0] - 2026-12-08

First release, for Minecraft 26.2.

### Added
- Mjolnir: a one-handed hammer with 12 attack damage and a slow swing. Unbreakable, fire resistant, epic rarity, in the Combat creative tab.
- Throwing: hold right click to charge, release to throw. The spinning hammer deals 12 damage to what it hits.
- Returning: the hammer comes back after hitting an entity or block, or after 32 blocks, to the slot you threw it from if it is free.
- Lightning: a thrown hit on an entity calls down lightning, at most once every 5 seconds.
- A thrown hammer can't be lost or duplicated. You get it back after dying, logging out, changing dimension, a server restart or falling into the void, and it waits for a free slot if your inventory is full.
- Recipe: 5 iron blocks, 1 nether star and 2 sticks.

[1.2.0]: https://github.com/HajDragon/mjolnir-mod/releases/tag/v1.2.0
[1.1.0]: https://github.com/HajDragon/mjolnir-mod/releases/tag/v1.1.0
[1.0.0]: https://github.com/HajDragon/mjolnir-mod/releases/tag/v1.0.0
