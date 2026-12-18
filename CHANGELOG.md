# Changelog

All notable changes to this project are documented here, in [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) form. The project uses [Semantic Versioning](https://semver.org/).

## [Unreleased]

### Added

- Minecraft 1.20.1 support: a second jar for 1.20.1 on Fabric, built from the same source as the 1.21.1 jar. On 1.20.1 there are no trial chambers to haunt, and the street that leads to a village market has no houses beside it.
- Config file `config/overworldodds.json` with an on/off switch and settings for every feature.
- Ghosts: a floating ghost mob that drifts through blocks, changes mood, plays harmless pranks, haunts dark structures and can be befriended with treats.
- Zombie Golems: zombie villager groups raise hostile Zombie Golems, which can be cured and drop an Infected Core that cuts hostile spawns around its carrier.
- Mythic Villages: Hellenic, Norse, Egyptian and Japanese villages with their own merchants, coins, weapons, guardians, trophies and advancements.
- Regional Resources: ores and wild crops locked to regions of chunks, in the Overworld and the Nether, with a prospector's compass and `/odds regional_resources` commands. Off by default, because it replaces vanilla ore generation.
- Retrogen: `/odds retrogen` places structures from vanilla, mods and data packs into chunks that were already generated, with a preview and a placement record.
- Mythic Villages: guardian relics. Forge a guardian trophy, three coins and a gold ingot into the Labrys of the Minotaur (charge), Fenrir Charm (Strength and Speed for food), Ankh of the Sphinx (nearby mobs glow) or Kitsune Fan (blink), with 32 uses and a `relicCooldownTicks` setting, plus the Forged in Legend advancement.
- Holdfasts: walled hill and plains forts with arrow slits, a firing step and a supply chest.
