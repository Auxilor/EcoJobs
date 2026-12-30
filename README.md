<div align="center">

# EcoJobs

**Jobs that players join, level up and earn from.**

[![Version](https://img.shields.io/github/v/tag/Auxilor/EcoJobs?sort=semver&style=for-the-badge&label=version&color=2ea44f)](https://ecohub.wiki/resources/ecojobs)
[![Build](https://img.shields.io/github/actions/workflow/status/Auxilor/EcoJobs/build.yml?branch=master&style=for-the-badge&label=build)](https://github.com/Auxilor/EcoJobs/actions/workflows/build.yml)
[![Servers](https://img.shields.io/bstats/servers/16394?style=for-the-badge&color=informational)](https://bstats.org/plugin/bukkit/EcoJobs/16394)
[![Players](https://img.shields.io/bstats/players/16394?style=for-the-badge&color=informational)](https://bstats.org/plugin/bukkit/EcoJobs/16394)
[![Discord](https://img.shields.io/discord/452518336627081236?style=for-the-badge&label=discord&color=5865F2)](https://discord.gg/ZcwpSsE)

![Minecraft 1.21+](https://img.shields.io/badge/Minecraft-1.21+-62B47A?style=flat-square)
![Spigot, Paper and Folia](https://img.shields.io/badge/Spigot%20%7C%20Paper%20%7C%20Folia-supported-F7CF0D?style=flat-square)
[![License](https://img.shields.io/badge/license-GPLv3-lightgrey?style=flat-square)](LICENSE.md)

[Buy](#buy) · [Documentation](https://ecohub.wiki/wiki/ecojobs) · [Features](#features) · [Build](#build) · [Discord](https://ecohub.wiki/discord) · [Donate](https://ecohub.wiki/donate)

</div>

---

## Features

- **Any job.** Reward mining, farming, killing, building or anything else the eco triggers cover.
- **Levels.** Each job has its own XP curve, and effects that grow with its level.
- **Categories.** Split jobs into groups, such as classes and races, each with its own GUI, command and limit.
- **Prices and conditions.** Charge for joining or leaving, or unlock jobs through gameplay.
- **Leaderboards and placeholders.** Built in for every job.

## Buy

| | |
| --- | --- |
| **EcoJobs** | [EcoHub](https://ecohub.wiki/resources/ecojobs), [SpigotMC](https://www.spigotmc.org/resources/105190/), [BuiltByBit](https://builtbybit.com/resources/25150/), [VoxelShop](https://polymart.org/resource/2857) or [McModels](https://mcmodels.net/products/16918/ecojobs/) |
| **Requires** | [eco](https://ecohub.wiki/resources/eco) 2027.01 or newer |
| **Minecraft** | 1.21 or newer |
| **Server** | Paper (recommended), Spigot or Folia |

Put EcoJobs and eco in `plugins/` and restart.

> [!IMPORTANT]
> **Coming from a version before 2027.01?** Back up your server and database, then update eco and all of your eco plugins
> together. Old and new versions do not work with each other. The [eco README](https://github.com/Auxilor/eco#download) has the
> details.

## Documentation

The [wiki](https://ecohub.wiki/wiki/ecojobs) covers everything. Good places to start:

- [How to make a Job](ecohub/ecojobs/how-to-make-a-custom-job.md)
- [How to Make a Job Category](ecohub/ecojobs/how-to-make-a-job-category.md)
- [PlaceholderAPI](ecohub/ecojobs/placeholderapi.md)
- [Commands and Permissions](ecohub/ecojobs/commands-and-permissions.md)
- [Plugin Config](ecohub/ecojobs/plugin-config.md)

## Build

You need Java 25 or newer to run Gradle.

```bash
git clone https://github.com/Auxilor/EcoJobs
cd EcoJobs
./gradlew build
```

### API

`build.gradle.kts`

```kotlin
repositories {
    maven("https://ecohub.wiki/maven/api/")
}

dependencies {
    compileOnly("wiki.ecohub:EcoJobs:2027.01")
}
```

Questions are welcome in the [Discord](https://ecohub.wiki/discord).

## License

EcoJobs is licensed under the [GNU GPLv3](LICENSE.md).

---

<div align="center">

### Our hosting partner

<a href="https://bearded.wtf/eco"><img src="https://ecohub.wiki/api/public/media/beardedhost-wide" alt="BeardedHost"></a>

</div>
