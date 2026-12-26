# Changelog

All notable changes to this project are documented here, in [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) form. The project uses [Semantic Versioning](https://semver.org/).

## [Unreleased]

### Added

- Forge and NeoForge support, and more Minecraft versions: Fabric and Forge on 1.20.1, and Fabric and NeoForge on 1.21.1, 1.21.11 and 26.4.1, every jar built from the same source. On 1.20.1 there are no trial chambers to haunt, and the street that leads to a village market has no houses beside it.
- Config file `config/overworldodds.json` with an on/off switch and settings for every feature.
- Ghosts: a floating ghost mob that drifts through blocks, changes mood, plays harmless pranks, haunts dark structures and can be befriended with treats.
- Zombie Golems: zombie villager groups raise hostile Zombie Golems, which can be cured and drop an Infected Core that cuts hostile spawns around its carrier.
- Mythic Villages: Hellenic, Norse, Egyptian and Japanese villages with their own merchants, coins, weapons, guardians, trophies and advancements.
- Regional Resources: ores and wild crops locked to regions of chunks, in the Overworld and the Nether, with a prospector's compass and `/odds regional_resources` commands. Off by default, because it replaces vanilla ore generation.
- Retrogen: `/odds retrogen` places structures from vanilla, mods and data packs into chunks that were already generated, with a preview and a placement record.
- Mythic Villages: guardian relics. Forge a guardian trophy, three coins and a gold ingot into the Labrys of the Minotaur (charge), Fenrir Charm (Strength and Speed for food), Ankh of the Sphinx (nearby mobs glow) or Kitsune Fan (blink), with 32 uses and a `relicCooldownTicks` setting, plus the Forged in Legend advancement.
- Holdfasts: walled hill and plains forts with arrow slits, a firing step and a supply chest.

### Fixed

- Regional Resources now switches off vanilla's large iron and copper veins, so those metals no longer turn up outside their own regions.
- New holdfast courtyards keep their floor intact on slopes.
- Zombies and zombie villagers no longer attack Zombie Golems, so a golem no longer kills the group that raised it.
- The Kitsune Fan travels the full eight blocks when the path is clear.
- The Infected Core now reaches 96 blocks by default, so it has an effect you can notice: at 32 blocks almost no spawn fell inside it.
- Forts and mythic villages no longer generate on top of vanilla villages or Stillborough towns.

- Mythic Villages merchants resume interrupted apprentice maps when you reopen the shop and tell you when the map is ready.
- Maps added while trading include your reputation and Hero of the Village discounts immediately.

- Merchant apprentice maps no longer stall the server while searching for the next culture's village; the search runs in the background and successive maps still point at different villages.
- Mythic Villages stalls, weapons and guardian relic recipes now unlock in the recipe book when their ingredients are obtained, including with limited crafting.
- Fabric 1.21.1 no longer reports missing vanilla data fixers when registering the six custom mobs.
- Zombie Golems already in the world stop attacking on Peaceful, and a cure in progress still finishes.
- Curing Zombie Golems drop vanilla anger when the cure starts and when an existing save loads, so they stay passive after a reload.
- Mythic Villages: unemployed villagers now take the four culture stalls as job sites.
- Mythic Villages: merchants show their translated names on every loader and version.
- Mythic Villages: merchants show their faces on the villager model.
- README, store and tooltip copy now state that the Infected Core gives each natural hostile spawn attempt a chance to be cancelled, and that Zombie Golems turn killed villagers into zombie villagers half the time on Normal and always on Hard.
