<p align="center"><img src="docs/logo.png" width="128" alt="Mjolnir"></p>

# Mjolnir

A Fabric mod for Minecraft 26.4, 26.3 and 26.2 that adds Mjolnir, a hammer you can throw. It comes back to you and calls down lightning.

## Features

- **Melee:** 12 attack damage with a slow swing (0.8 attack speed). Unbreakable, fire resistant and epic rarity. Found in the Combat creative tab.
- **Throw:** hold right click for at least half a second, then release. The hammer flies straight and deals 12 damage to what it hits.
- **Return:** it comes back after hitting an entity or block, or after 32 blocks. It returns to the slot you threw it from, or to another free slot if that one is taken.
- **Lightning:** hitting an entity with a throw strikes it with lightning, at most once every 5 seconds. You can keep throwing during the cooldown. Lightning can hurt you too if you stand within a few blocks of the target.

### You cannot lose a thrown hammer

While it is in the air, the hammer is stored with your player data. You get it back if it falls into the void, if you log out, change dimension or the server restarts, and after you respawn if you die. If your inventory is full, it waits until you free a slot.

A hammer in your inventory drops on death like any other item. Each player can have one hammer in the air at a time.

## Screenshots

<p align="center"><img src="docs/screenshots/04-lightning.jpg" width="100%" alt="A thrown Mjolnir striking a husk with lightning at sunset"><br><em>Lightning on a thrown hit</em></p>

| | |
|:---:|:---:|
| ![Mjolnir held in first person](docs/screenshots/01-first-person.jpg)<br>First person | ![A player holding Mjolnir](docs/screenshots/02-third-person.jpg)<br>Third person |
| ![Mjolnir flying towards a husk](docs/screenshots/03-throw.jpg)<br>Throw | ![Mjolnir flying towards the camera, away from the player](docs/screenshots/07-throw-front.jpg)<br>Throw from the front |
| ![Crafting table with the Mjolnir recipe](docs/screenshots/05-recipe.jpg)<br>Recipe | ![Mjolnir tooltip: 12 attack damage, 0.8 attack speed, unbreakable](docs/screenshots/06-tooltip.jpg)<br>Tooltip |

## Recipe

| | | |
|---|---|---|
| Iron Block | Nether Star | Iron Block |
| Iron Block | Stick | Iron Block |
| Iron Block | Stick | |

## Install

Download the jar for your Minecraft version from the [latest release](https://github.com/HajDragon/mjolnir-mod/releases/latest):

| Minecraft | Jar |
|---|---|
| 26.4 | `mjolnir-1.2.0+26.4.jar` |
| 26.3 | `mjolnir-1.2.0+26.3.jar` |
| 26.2 | `mjolnir-1.2.0+26.2.jar` |

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) 0.20.1 or newer for your Minecraft version.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) for the same Minecraft version and the Mjolnir jar in your `mods` folder.

For multiplayer, the mod and Fabric API must be installed on both the server and every client.

## Build

Requires Java 25.

```
./gradlew build
```

This builds for 26.4. Add `-Pminecraft_version=26.3` or `-Pminecraft_version=26.2` to any Gradle command to build or run for an older version instead. The jar is written to `build/libs/`, with the Minecraft version in its name. The build also runs the server game tests. `./gradlew runClientGameTest` runs the in-game client test.

The model source is `art/mjolnir.bbmodel` (Blockbench).

## Changelog

See [CHANGELOG.md](CHANGELOG.md) for what changed in each version.

## License

[CC0 1.0](LICENSE)
