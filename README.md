## Simple Death Improvements for Fabric 1.20.1

Death drops stay together and have no despawn timer. When a player dies in lava or below the world, the mod tries to move items to the last known safe ground in the same dimension. The location must still be loaded and safe. Recovery is not guaranteed.

By default, players drop 80% of their XP. Explosion protection applies to **all dropped items**. Items can accumulate on busy servers, so review these defaults before deploying.

### Setup

Install on a Fabric 1.20.1 server with Fabric Loader 0.16.14 or newer and [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api). For single-player, install in your local Fabric profile. Back up your world before trying the Alpha. Avoid combining with other mods that manage death drops.

Edit `config/simple_death_improvements.json` while the server is stopped, then restart. This backport uses a JSON file for configuration.

- `keepArmorOnDeath` and `keepHotbarOnDeath` default to false. The hotbar option includes the offhand.
- `armorDropList` and `hotbarDropList` specify exceptions. Diamond chestplates and diamond pickaxes are the respective defaults.
- `droppedExperiencePercent` accepts 1 to 100.
- Optional Accessories support includes NONE, ALL and LIST modes. It has not been tested in this build.

### Credits

Unofficial backport by JustHari01 based on [Simple Death Improvements by pajic](https://www.curseforge.com/minecraft/mc-mods/simple-death-improvements), version 1.4.1. [Original source](https://github.com/pajicadvance/simple-death-improvements/tree/85cca8ada7e944b266fac298b905b474266c70e4) and [backport source](https://github.com/JustHari01/Simple-Death-Improvements-1.20.1-Fabric-Backport) are licensed under MIT.

### Building

Place the [Fabric 1.20.1 Accessories beta 49 jar](https://cdn.modrinth.com/data/jtmvUHXj/versions/mee7rWXz/accessories-fabric-1.0.0-beta.49%2B1.20.1.jar) at `libs/accessories.jar` as a compile-only dependency. SHA-256 is `e7e561b2ac80ce3ef3dd0e03b6171c32a8c4c2745eeccd026c2216ef4be095ee`. Run `gradle build` using Gradle 8.14.3 and JDK 21. The output in build/libs targets Java 17.

AI tools assisted with porting, testing, icon design and documentation.
