<p align="center"><img src="media/icon-400.png" width="128" height="128" alt="Overworld Odds icon"></p>

# Overworld Odds

Overworld Odds is one mod for Minecraft Java Edition that runs on Fabric, Forge and NeoForge across 1.20.1, 1.21.1, 1.21.11 and 26.4.1. It adds six things to the Overworld: ghosts that play pranks, zombie golems, four cultural villages with mythic guardians, small walled forts, an optional mode that locks ores and crops to regions, and a command that places structures into chunks you have already explored. Each feature has its own switch in `config/overworldodds.json`. All are on at first except Regional Resources, which replaces vanilla ore generation.

[![CI](https://github.com/cjber/overworld-odds/actions/workflows/ci.yml/badge.svg)](https://github.com/cjber/overworld-odds/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/cjber/overworld-odds)](https://github.com/cjber/overworld-odds/releases)

Download it from [GitHub Releases](https://github.com/cjber/overworld-odds/releases).

![A Japanese village in a cherry grove at sunset, pagodas against the sky and villagers in the street before the shrine](docs/screenshots/mythic-villages-japanese-village.png)

## Install

You need Java 17 for 1.20.1, Java 21 for 1.21.1 and 1.21.11, or Java 25 for 26.4.1. Download the jar for your Minecraft version and loader from [GitHub Releases](https://github.com/cjber/overworld-odds/releases). On Fabric you also need Fabric Loader 0.20.1 or later and [Fabric API](https://modrinth.com/mod/fabric-api); Forge and NeoForge need only their loader, as listed under Compatibility. Put the jar, and Fabric API on Fabric, in your `mods` folder.

Install it on the server and on every client. The mod adds mobs, items and blocks, so a client without it cannot join a server that has it.

## Quickstart

1. Start a new world. The villages, forts and ghost spawns appear in newly generated chunks.
2. Run `/summon overworldodds:ghost` and feed it a cookie. It turns playful and starts playing pranks.
3. Run `/locate structure #overworldodds:holdfasts/forts` to find the nearest fort.
4. In an old world, run `/odds retrogen preview all` to see which structures could still be placed around you.
5. Want ores locked to regions? Quit the game, set `"enabled": true` under `regional_resources` in `config/overworldodds.json`, start it again and make a new world. Then craft a Prospector's Compass (four copper ingots around a compass) and use it to find the nearest iron region.

## Ghosts

A floating ghost that drifts through walls, floors and doors, and plays harmless pranks that change with its mood.

![A playful ghost halfway through the wall of a village house at night, lit by a lantern beside it](docs/screenshots/ghosts-phases-blocks.png)

A playful ghost halfway through the wall of a village house at night.

![A friendly ghost beside a village house, with the outline of a zombie glowing through the wall](docs/screenshots/ghosts-friend-warns.png)

A friendly ghost makes a zombie behind a wall glow, so you see it coming.

The ghost ignores block collisions, never suffocates and takes no environmental damage, but players can hit it. Small particles above its head show its mood:

| Mood | Particles | Movement | Pranks |
|---|---|---|---|
| Playful | Hearts | Circles nearby players and mobs | Rings bells, plays note blocks, turns items in item frames, toggles wooden doors, trapdoors and fence gates, flips levers |
| Curious | Sparkles | Follows nearby players, villagers and animals | None |
| Shy | Cloud puffs | Backs away and hides inside a nearby block | None |
| Grumpy | Angry marks | Keeps its distance | Snuffs campfires, candles and candle cakes, closes open wooden doors, trapdoors and fence gates |

Feeding it glow berries, sweet berries, a cookie or an amethyst shard makes it playful. Staring at it for a second makes it shy, and hitting it makes it grumpy. Left alone it changes mood by itself: days favour curious and shy, nights favour playful and grumpy. Pranks never break blocks or hurt anyone, and stop while the `mobGriefing` game rule is off.

Feed a ghost three treats and it becomes your friend. A friend follows you, is only ever playful or curious, makes hostile mobs within 12 blocks glow through walls, cannot be hurt by you and never despawns.

Ghosts spawn rarely in dark places at night, and at any hour in the dark inside ancient cities, mineshafts, woodland mansions, strongholds and trial chambers. A killed ghost drops a phantom membrane. The advancements are A Familiar Spirit (feed a ghost) and Ruffled (hit one).

![A playful ghost beside a village door it has opened](docs/screenshots/ghosts-playful-door.png)

A playful ghost opens a door.

![A grumpy ghost snuffs a campfire and a candle cake](docs/screenshots/ghosts-grumpy-lights.png)

A grumpy ghost snuffs a campfire and a candle cake.

![A shy ghost tucked against hay bales by a house, with cloud puffs around it](docs/screenshots/ghosts-shy-hides.png)

A shy ghost hides among hay bales.

Config section `ghosts`:

| Key | Default | Meaning |
|---|---|---|
| `naturalSpawns` | `true` | Ghosts spawn naturally in Overworld biomes |
| `spawnWeight` | `8` | Biome spawn weight, 0 to 100 |
| `prankRadius` | `4` | Blocks searched for prank targets, 1 to 8 |
| `prankIntervalTicks` | `70` | Ticks between prank attempts, 10 to 600 |
| `minMoodTicks` | `400` | Shortest mood, 40 to 24000 ticks |
| `maxMoodTicks` | `800` | Longest mood, 40 to 24000 ticks |
| `pranksEnabled` | `true` | `false` stops every prank |
| `hauntedStructures` | `true` | Ghosts spawn by day in the haunted structures |
| `treatsToBefriend` | `3` | Treats to befriend a ghost, 1 to 20 |
| `warnRadius` | `12` | Blocks around a friend in which hostile mobs glow, 0 to 32; 0 turns it off |

Data pack tags: block tags `overworldodds:ghosts/openables`, `levers`, `bells`, `note_blocks`, `snuffables` and `off_limits`; entity type tag `overworldodds:ghosts/ignores`; structure tag `overworldodds:ghosts/haunted`.

## Zombie Golems

Zombie villagers that gather in a group can raise a Zombie Golem: a slow, tough, hostile cousin of the Iron Golem. It attacks villagers, players and Iron Golems, and the zombies leave it alone.

![A zombie golem leading a pack of zombies into a village at sunset](docs/screenshots/zombie-golems-raid.png)

A zombie golem leading a pack of zombies into a village at sunset.

![A player holding golden apples in front of a weakened zombie golem](docs/screenshots/zombie-golems-curing.png)

A golden apple used on a weakened zombie golem starts the cure.

![The Infected Core tooltip: while carried, each natural hostile spawn attempt within 96 blocks has a 75% chance to be cancelled](docs/screenshots/zombie-golems-infected-core-tooltip.png)

The Infected Core tooltip: while carried, each natural hostile spawn attempt within 96 blocks has a 75% chance to be cancelled.

- Every 5 seconds each adult zombie villager has a 1% chance to raise a golem, plus 1% for every other zombie villager within 16 blocks, up to 10%. At most 2 golems stand within 32 blocks of each other, and none rise on Peaceful; existing Zombie Golems stop attacking there too.
- A Zombie Golem drops an Infected Core, 2 to 4 iron ingots and up to 2 poppies.
- While a living player carries an Infected Core, each natural hostile spawn attempt within 96 blocks of them has a 75% chance to be cancelled. Mob spawners and other spawn sources are untouched, and because vanilla retries spawns in packs the drop in mobs you see is usually smaller than 75% and varies. Vanilla never spawns mobs within 24 blocks of a player, so the radius reaches well past that.
- A Zombie Golem that kills an Iron Golem turns it into a Zombie Golem half the time on any difficulty but Peaceful. One that kills a villager turns it into a zombie villager half the time on Normal and always on Hard; on Easy the villager just dies. The `golemsInfectVillagers` setting turns this off.
- To cure one, give it Weakness, then use a golden apple or an iron block on it. After 3 minutes it becomes an Iron Golem again.
- The advancements are Rust and Moss (defeat a Zombie Golem) and Core Collection (pick up an Infected Core).

Config section `zombie_golems`:

| Key | Default | Meaning |
|---|---|---|
| `spawnIntervalTicks` | `100` | Ticks between raise checks |
| `villagerScanRadius` | `16.0` | Radius for counting other zombie villagers |
| `baseSpawnChance` | `0.01` | Chance per check for one zombie villager |
| `perExtraVillagerChance` | `0.01` | Extra chance per nearby zombie villager |
| `maxSpawnChance` | `0.10` | Cap on the chance |
| `maxGolemsNearby` | `2` | Golems allowed within the check radius |
| `golemCheckRadius` | `32.0` | Radius for counting existing golems |
| `golemMaxHealth` | `100.0` | Zombie Golem health |
| `golemAttackDamage` | `15.0` | Zombie Golem attack damage |
| `golemMovementSpeed` | `0.25` | Zombie Golem speed |
| `coreRadius` | `96.0` | Radius of the Infected Core effect |
| `coreSpawnReduction` | `0.75` | Chance each natural hostile spawn attempt near a carrier is cancelled |
| `cureTicks` | `3600` | Ticks a cure takes |
| `ironGolemInfectionChance` | `0.5` | Chance a killed Iron Golem becomes a Zombie Golem |
| `golemsInfectVillagers` | `true` | Golems turn killed villagers into zombie villagers, half the time on Normal and always on Hard; false turns it off |

Data pack tags: entity type tags `overworldodds:zombie_golems/golem_raisers`, `golem_infectors` and `infectable_golems`; item tag `overworldodds:zombie_golems/golem_cures`.

## Mythic Villages

Four new villages: Hellenic, Norse, Egyptian and Japanese. Each has its own buildings, merchants who trade in its own coin, and a guardian from its myths. They add to vanilla villages and replace none.

![A Hellenic village at sunset, its temple and street with villagers out](docs/screenshots/mythic-villages-hellenic-village.png)

A Hellenic village at sunset, its temple and street with villagers out.

![The Minotaur guarding a Hellenic village, with its health bar at the top of the screen](docs/screenshots/mythic-villages-hellenic-guardian.png)

The Minotaur guarding a Hellenic village, with its health bar at the top of the screen.

![A Norse village in the taiga at sunrise, its street with villagers out](docs/screenshots/mythic-villages-norse-village.png)

A Norse village in the taiga at sunrise, its street with villagers out.

![An Egyptian village in the desert at sunrise, its street with villagers out](docs/screenshots/mythic-villages-egyptian-village.png)

An Egyptian village in the desert at sunrise, its street with villagers out.

![A Japanese village in a cherry grove at sunset, seen from above the shrine](docs/screenshots/mythic-villages-japanese-village.png)

A Japanese village in a cherry grove at sunset, seen from above the shrine.

| Culture | Biomes | Coin | Weapon | Guardian | Trophy |
|---|---|---|---|---|---|
| Hellenic | plains, meadows, sunflower plains, forests | Drachma | Hoplite Spear | Minotaur | Minotaur Horn |
| Norse | taiga, snowy plains | Silver Arm Ring | Bearded Axe | Fenrir | Fenrir Fang |
| Egyptian | desert, badlands, savanna | Scarab Talisman | Khopesh | Sphinx | Sphinx Riddle Stone |
| Japanese | cherry grove, birch and flower forest | Koban | Katana | Kitsune | Kitsune Tail |

Every village grows along streets from its shrine, so no two have the same plan. They start only on dry, fairly level ground, away from vanilla villages, forts and each other. Doors, beds, chests and job blocks all work, so you can move in.

Three merchants work at the market, down the street from the shrine. They buy coins and sell the culture's weapon. As you trade with them they level up, then buy and sell its trophy and sell an explorer map to the nearest village of the next culture. Expert cartographers sell a map to each culture. An unemployed villager takes a free market stall as its job.

![The Hellenic, Norse, Egyptian and Japanese merchants side by side in a Hellenic village](docs/screenshots/mythic-villages-merchants.png)

The Hellenic, Norse, Egyptian and Japanese merchants, each in the dress of their culture.

![The trading screen of a Hellenic Merchant, with coins and a Hoplite Spear on offer](docs/screenshots/mythic-villages-trading.png)

A Hellenic Merchant buys drachmas and sells the Hoplite Spear.

The guardian stands at the shrine in the centre of the village and stays near it. Iron golems leave it alone. Its health shows as a boss bar to anyone within 32 blocks. The Minotaur is slow and armoured, Fenrir is fast and fireproof, every Sphinx hit applies Weakness, and the Kitsune sometimes teleports when hurt. A beaten guardian drops its trophy and sometimes coins. Each guardian has an advancement, and holding all four trophies earns Trophy Hunter.

### Guardian relics

Each trophy forges into a relic: craft three of the culture's coins, the trophy and a gold ingot in a crafting table (coins on the sides and above, trophy in the middle, gold ingot below). Using a relic runs its ability, then it cools down for 8 seconds and loses one durability (32 uses).

| Relic | Ability |
|---|---|
| Labrys of the Minotaur | Charges you forward and hurts and knocks back the mobs within 8 blocks ahead |
| Fenrir Charm | Strength and Speed for 20 seconds, for 2 shanks of hunger |
| Ankh of the Sphinx | Makes every creature within 24 blocks glow for 20 seconds |
| Kitsune Fan | Blinks you up to 8 blocks along your sight line, stopping where your sight line meets a block |

![Villagers glowing in an Egyptian village after the Ankh of the Sphinx is used](docs/screenshots/mythic-villages-egyptian-ankh.png)

The Ankh of the Sphinx reveals everyone nearby. Forging a relic earns the Forged in Legend advancement.

To add a village to an existing world, stand on dry, fairly level ground in one of its biomes and run `/place structure overworldodds:mythic_villages/hellenic_village` (or `norse_village`, `egyptian_village`, `japanese_village`). Elsewhere the command fails, because a village only starts where it could generate.

Config section `mythic_villages`:

| Key | Default | Meaning |
|---|---|---|
| `guardianHealthMultiplier` | `1.0` | Scales guardian health, 0.25 to 4.0 |
| `guardianDamageMultiplier` | `1.0` | Scales guardian damage, 0.25 to 4.0 |
| `coinDropChance` | `0.6` | Chance a guardian drops 1 to 3 coins |
| `villageSpacingMultiplier` | `1.0` | Stretches or shrinks the distance between villages, 0.5 to 4.0 |
| `guardianLeashRadius` | `24` | Blocks a guardian may roam from its spawn, 8 to 64 |
| `guardianBossBar` | `true` | Shows the guardian boss bar |
| `relicCooldownTicks` | `160` | Ticks between uses of a relic, 20 to 1200 |
| `cultures` | all `true` | One switch per culture; `false` stops new villages of that culture |

## Holdfasts

Small walled forts built from vanilla blocks: stone brick forts in windswept hills, windswept forests and meadows, and cobblestone forts on plains, sunflower plains and savanna.

![A cobblestone holdfast on open plains against the sunrise](docs/screenshots/holdfasts-plains-fort.png)

A cobblestone holdfast on open plains against the sunrise.

![Inside a holdfast: the cache chest beside a crafting table and a barrel](docs/screenshots/holdfasts-cache-chest.png)

Inside a holdfast: the cache chest beside a crafting table and a barrel.

Each fort is 17 by 17 blocks with a five block wall, arrow slits on every side and a firing step reached by stairs beside the gate. A lean-to along the north wall holds a crafting table, a barrel, hay and one chest of supplies: arrows, food, coal, torches, a few raw materials and sometimes a worn bow, crossbow, shield or iron sword. Forts have no mobs and no spawner.

Forts are rare: each 36 by 36 chunk area holds at most one, where the biome allows, and none starts within 8 chunks of a place where a vanilla village or a Stillborough town could generate. Villages alone rule out about a quarter of fort places. Find the nearest with `/locate structure #overworldodds:holdfasts/forts`. The config section `holdfasts` has only `enabled`.

## Regional Resources

**Off by default**, because it replaces vanilla ore generation. To turn it on, start the game once with the mod installed, quit, set this in `config/overworldodds.json` and start again:

```json
"regional_resources": {
  "enabled": true
}
```

Keep the other keys in the section as they are. On a server, edit the server's file. Only chunks generated afterwards change, so it fits a new world best.

Ores and wild crops are locked to regions. The world is split into square regions, 8 chunks wide by default, and each region gets one resource picked from the seed. Only that resource generates there, so iron might sit in one area and coal in the next, and some regions have none. While it is on, vanilla generation of the listed resources is switched off, including the large iron and copper veins. The Nether has its own regions for gold, quartz and ancient debris.

![Iron ore in the wall of a cave in an iron region](docs/screenshots/regional-resources-iron-cluster.png)

Iron ore in the wall of a cave in an iron region.

![A prospector's compass tuned to diamond, showing the distance and direction to the nearest diamond region](docs/screenshots/regional-resources-compass-reading.png)

A prospector's compass tuned to diamond, showing the distance and direction to the nearest diamond region.

Craft a Prospector's Compass from four copper ingots around a compass. Sneak and use it to pick the next resource, use it to read the direction and distance to the nearest region with that resource, and hold it to see nearby region borders drawn in dust.

Commands (`reload` needs operator permission):

| Command | Effect |
|---|---|
| `/odds regional_resources info` | Names the region you stand in and its resource |
| `/odds regional_resources find <resource> [radius]` | Finds the nearest region with that resource |
| `/odds regional_resources reload` | Re-reads the `regional_resources` section of the config |

Config section `regional_resources`:

| Key | Default | Meaning |
|---|---|---|
| `regionChunks` | `8` | Width of a region in chunks |
| `salt` | `0` | Changes the region layout for the same seed |
| `emptyWeight` | `3.0` | Weight of regions with no resource |
| `maxFindRadius` | `256` | Furthest search in regions for `find` and the compass, at most 512 |
| `resources` | coal, copper, iron, gold, redstone, lapis, diamond, emerald, Nether gold, Nether quartz, ancient debris, pumpkin, melon, sweet berry | One entry per resource: `id`, `type` (`ore` or `crop`), `dimension`, `block`, `deepslateBlock`, `weight`, `minY`, `maxY`, `clusterSize`, `clustersPerChunk`, `replace` (vanilla placed features to remove) and `biomes` |

Leaving out `resources` keeps the defaults; an empty list means no resources. Region changes only affect chunks generated afterwards.

## Retrogen

Places structures into chunks that have already generated, so an old world gets structures added by an update, a data pack or another mod. Each structure goes only where its own placement and biome rules allow, with its blocks, chests and loot. Placements are recorded per world, so running a command twice never places the same structure in the same chunk twice.

![The retrogen preview in chat: one plains village would be placed in an already generated area](docs/screenshots/retrogen-preview.png)

The retrogen preview in chat: one plains village would be placed in an already generated area.

![The same area with the plains village retrogen placed](docs/screenshots/retrogen-village.png)

The same area after retrogen placed the village.

Unloaded chunks are skipped, and so are structures that would reach into them, so no new terrain is created at the edge of explored land. A structure that would overlap any structure already there is skipped. Placed blocks replace what was there, so back up a world you care about first.

Commands, for operators:

| Command | Effect |
|---|---|
| `/odds retrogen` | Shows help |
| `/odds retrogen list [page]` | Lists the structures that can be placed in this dimension |
| `/odds retrogen status` | Shows how many placements this world has recorded |
| `/odds retrogen preview <structure\|all> [radius]` | Reports what a run would place, without changing the world |
| `/odds retrogen run <structure\|all> [radius]` | Places structures around you; the radius is in chunks and 0 means your own chunk |

Config section `retrogen`:

| Key | Default | Meaning |
|---|---|---|
| `defaultRadius` | `8` | Radius used when a command gives none |
| `maxRadius` | `32` | Largest radius a command accepts |
| `disabledStructures` | `[]` | Structure ids the commands refuse to place |
| `maxPlacementsPerRun` | `0` | Stops a run after this many placements; 0 means the limit of 4096 |

## Configuration

The mod writes `config/overworldodds.json` on first start, with one section per feature. Every section has `enabled` (default `true`, except `false` for `regional_resources`) and the keys listed above. Restart the game or server after editing. A missing or invalid value falls back to its default, and numbers out of range are clamped.

Switching a feature off stops its new generation, spawns, trades and commands. Its blocks, items and mobs stay registered, so worlds that already contain them still load.

## Compatibility

| Minecraft | Loader | Loader version | Java |
| --- | --- | --- | --- |
| 1.20.1 | Fabric | Fabric Loader 0.20.1 or newer and Fabric API | 17 |
| 1.20.1 | Forge | Forge 47.4.29 or newer | 17 |
| 1.21.1 | Fabric | Fabric Loader 0.20.1 or newer and Fabric API | 21 |
| 1.21.1 | NeoForge | NeoForge 21.1.268 or newer | 21 |
| 1.21.11 | Fabric | Fabric Loader 0.20.1 or newer and Fabric API | 21 |
| 1.21.11 | NeoForge | NeoForge 21.11.48 or newer | 21 |
| 26.4.1 | Fabric | Fabric Loader 0.20.1 or newer and Fabric API | 25 |
| 26.4.1 | NeoForge | NeoForge 26.4.1.1-beta or newer | 25 |

Fabric versions need Fabric API on both client and server; Forge and NeoForge need only their loader.

- Overworld Odds replaces the separate Phase Ghost, Zombie Golems, Mythic Villages, Holdfasts, Regional Resources and Retrostructures mods. Their content used other ids, so ghosts, golems, village items and other modded content from those mods do not carry over into this one. Remove the old jars before installing this one.
- Retrogen works with structures from other mods and data packs.
- On 1.20.1 there are no trial chambers to haunt, and the street that leads to a village market has no houses beside it. Everything else matches the other versions.

## Development

Install JDK 21 and JDK 25 or newer, and run the Gradle wrapper on the newer one; Gradle picks JDK 21 itself for 1.20.1 to 1.21.11. The mod builds all eight cells from one source tree with [Stonecutter](https://stonecutter.kikugie.dev/) and Architectury Loom. Build and test one cell at a time, for example `./gradlew --no-daemon --max-workers=2 -Dorg.gradle.jvmargs=-Xmx2g :fabric:1.21.1:build :fabric:1.21.1:runGameTest`; the jar lands in `fabric/versions/1.21.1/build/libs/`. Project paths are `:fabric:<version>`, `:forge:1.20.1` and `:neoforge:<version>` for the cells in the table above. `scripts/capture.sh <feature>` starts the 1.21.1 Fabric capture client on its own Xvfb display and rewrites that feature's screenshots in `docs/screenshots/`. See [CONTRIBUTING.md](CONTRIBUTING.md) for details. Report security issues through the [security policy](https://github.com/cjber/.github/blob/main/SECURITY.md).

## Support

Free, with nothing locked behind it. If it saves you time, you can [sponsor me on GitHub](https://github.com/sponsors/cjber), which takes no fees, or [buy me a coffee on Ko-fi](https://ko-fi.com/cjber). For help or bug reports, [join me on Discord](https://discord.gg/FpHugGxRJY) or [open an issue](https://github.com/cjber/overworld-odds/issues).

[![Join me on Discord](https://raw.githubusercontent.com/cjber/forever-core/main/docs/discord-button.png)](https://discord.gg/FpHugGxRJY) [![Sponsor me on GitHub](https://raw.githubusercontent.com/cjber/forever-core/main/docs/github-sponsors-button.png)](https://github.com/sponsors/cjber) [![Support me on Ko-fi](https://raw.githubusercontent.com/cjber/forever-core/main/docs/kofi-button.png)](https://ko-fi.com/cjber)

Made by Cillian Berragan · [cillian.dev](https://cillian.dev/) · [GitHub](https://github.com/cjber)

## Licence

MIT. See [LICENSE](LICENSE) and [THIRD_PARTY.md](THIRD_PARTY.md).
