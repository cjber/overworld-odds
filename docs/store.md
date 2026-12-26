[![Source on GitHub](https://img.shields.io/badge/source-GitHub-181717?logo=github)](https://github.com/cjber/overworld-odds) [![Discord](https://img.shields.io/badge/help-Discord-5865F2?logo=discord&logoColor=white)](https://discord.gg/FpHugGxRJY)

Overworld Odds adds ghosts, zombie golems, four mythic village cultures with guardian relics, holdfasts, optional regional ores and structure retrogen to Minecraft, each with its own switch in `config/overworldodds.json`. Install it and play: five parts are on from the start.

![A Japanese village in a cherry grove at sunset, pagodas against the sky and villagers in the street before the shrine](https://raw.githubusercontent.com/cjber/overworld-odds/main/docs/screenshots/mythic-villages-japanese-village.png)

## Ghosts

A floating ghost drifts through walls and plays harmless pranks that change with its mood. Playful ghosts ring bells and flip levers, grumpy ones snuff candles and campfires, shy ones hide in hay and curious ones follow you. Feed one three treats and it becomes a friend that follows you and makes nearby hostile mobs glow through walls.

![A playful ghost halfway through the wall of a village house at night](https://raw.githubusercontent.com/cjber/overworld-odds/main/docs/screenshots/ghosts-phases-blocks.png)

A playful ghost passing through a village wall at night.

![A friendly ghost beside a village house, with the outline of a zombie glowing through the wall](https://raw.githubusercontent.com/cjber/overworld-odds/main/docs/screenshots/ghosts-friend-warns.png)

A friend warns you of a zombie behind the wall.

![A grumpy ghost snuffs a campfire and a candle cake](https://raw.githubusercontent.com/cjber/overworld-odds/main/docs/screenshots/ghosts-grumpy-lights.png)

A grumpy ghost puts out a campfire and a candle cake.

![A playful ghost beside a village door it has opened](https://raw.githubusercontent.com/cjber/overworld-odds/main/docs/screenshots/ghosts-playful-door.png)

A playful ghost opens a door.

![A shy ghost tucked against hay bales by a house, with cloud puffs around it](https://raw.githubusercontent.com/cjber/overworld-odds/main/docs/screenshots/ghosts-shy-hides.png)

A shy ghost hides in the hay.

## Zombie Golems

Groups of zombie villagers can raise a Zombie Golem, a slow, tough, hostile cousin of the Iron Golem. It drops an Infected Core, which cuts hostile spawns around you while you carry it. Give a Zombie Golem Weakness and a golden apple to cure it.

![A zombie golem leading a pack of zombies into a village at sunset](https://raw.githubusercontent.com/cjber/overworld-odds/main/docs/screenshots/zombie-golems-raid.png)

A zombie golem leads a pack of the undead into a village at sunset.

![A player holding golden apples in front of a weakened zombie golem](https://raw.githubusercontent.com/cjber/overworld-odds/main/docs/screenshots/zombie-golems-curing.png)

A golden apple cures a weakened zombie golem.

![The Infected Core tooltip: while carried, each natural hostile spawn attempt within 96 blocks has a 75% chance to be cancelled](https://raw.githubusercontent.com/cjber/overworld-odds/main/docs/screenshots/zombie-golems-infected-core-tooltip.png)

The Infected Core cuts hostile spawns while it is in your inventory.

## Mythic villages and guardian relics

Hellenic, Norse, Egyptian and Japanese villages each have their own buildings, merchants, coin and weapon, and a guardian: a Minotaur, Fenrir, a Sphinx or a Kitsune. Beat the guardian for its trophy, trade for maps to the other cultures, then forge the trophy with three of that culture's coins and a gold ingot into a relic with an ability of its own.

![A Hellenic village at sunset, its temple and street with villagers out](https://raw.githubusercontent.com/cjber/overworld-odds/main/docs/screenshots/mythic-villages-hellenic-village.png)

A Hellenic village at sunset.

![The Minotaur guarding a Hellenic village, with its health bar at the top of the screen](https://raw.githubusercontent.com/cjber/overworld-odds/main/docs/screenshots/mythic-villages-hellenic-guardian.png)

The Minotaur, with its health bar at the top of the screen.

![A Norse village in the taiga at sunrise, its street with villagers out](https://raw.githubusercontent.com/cjber/overworld-odds/main/docs/screenshots/mythic-villages-norse-village.png)

A Norse village in the taiga at sunrise.

![An Egyptian village in the desert at sunrise, its street with villagers out](https://raw.githubusercontent.com/cjber/overworld-odds/main/docs/screenshots/mythic-villages-egyptian-village.png)

An Egyptian village in the desert.

![The Hellenic, Norse, Egyptian and Japanese merchants side by side in a Hellenic village](https://raw.githubusercontent.com/cjber/overworld-odds/main/docs/screenshots/mythic-villages-merchants.png)

The Hellenic, Norse, Egyptian and Japanese merchants, each in the dress of their culture.

![The trading screen of a Hellenic Merchant, with coins and a Hoplite Spear on offer](https://raw.githubusercontent.com/cjber/overworld-odds/main/docs/screenshots/mythic-villages-trading.png)

A Hellenic Merchant buys drachmas and sells the Hoplite Spear.

- **Labrys of the Minotaur** charges you forward and knocks back what is in your way.
- **Fenrir Charm** gives you Strength and Speed for twenty seconds, at the cost of some food.
- **Ankh of the Sphinx** makes every creature within 24 blocks glow.
- **Kitsune Fan** blinks you up to eight blocks along your sight line.

![Villagers glowing in an Egyptian village after the Ankh of the Sphinx is used](https://raw.githubusercontent.com/cjber/overworld-odds/main/docs/screenshots/mythic-villages-egyptian-ankh.png)

The Ankh of the Sphinx reveals everyone nearby.

## Holdfasts

Small walled forts in the plains and hills, with arrow slits, a firing step and a chest of supplies. Find one with `/locate structure #overworldodds:holdfasts/forts`.

![A cobblestone holdfast on open plains against the sunrise](https://raw.githubusercontent.com/cjber/overworld-odds/main/docs/screenshots/holdfasts-plains-fort.png)

A plains holdfast at sunrise.

![Inside a holdfast: the cache chest beside a crafting table and a barrel](https://raw.githubusercontent.com/cjber/overworld-odds/main/docs/screenshots/holdfasts-cache-chest.png)

The cache chest inside the lean-to.

## Regional resources

Off by default. Ores and wild crops are locked to regions of the world, so iron sits in one area and coal in the next. A Prospector's Compass points to the nearest region with the resource you want.

![Iron ore in the wall of a cave in an iron region](https://raw.githubusercontent.com/cjber/overworld-odds/main/docs/screenshots/regional-resources-iron-cluster.png)

Iron ore in an iron region, where no other ore generates.

![A prospector's compass tuned to diamond, showing the distance and direction to the nearest diamond region](https://raw.githubusercontent.com/cjber/overworld-odds/main/docs/screenshots/regional-resources-compass-reading.png)

The compass reads out the way to the nearest diamond region.

It replaces vanilla generation of those ores and crops, so you turn it on yourself: start the game once, quit, set `"enabled": true` under `regional_resources` in `config/overworldodds.json` and start again. It affects chunks generated after that, so a new world suits it best.

## Structure retrogen

`/odds retrogen` places structures into chunks you have already explored, so an old world gets structures from an update, a data pack or another mod. `preview` shows what would be placed before anything changes.

![The retrogen preview in chat: one plains village would be placed in an already generated area](https://raw.githubusercontent.com/cjber/overworld-odds/main/docs/screenshots/retrogen-preview.png)

The preview names what would be placed.

![The same area with the plains village retrogen placed](https://raw.githubusercontent.com/cjber/overworld-odds/main/docs/screenshots/retrogen-village.png)

The village once the command has run.

## Compatibility

Overworld Odds is built for Minecraft 1.20.1, 1.21.1, 1.21.11 and 26.4.1 on Fabric, Forge and NeoForge.

- 1.20.1: Fabric with Fabric Loader 0.20.1 or newer and Fabric API, or Forge 47.4.29 or newer, on Java 17.
- 1.21.1: Fabric with Fabric Loader 0.20.1 or newer and Fabric API, or NeoForge 21.1.268 or newer, on Java 21.
- 1.21.11: Fabric with Fabric Loader 0.20.1 or newer and Fabric API, or NeoForge 21.11.48 or newer, on Java 21.
- 26.4.1: Fabric with Fabric Loader 0.20.1 or newer and Fabric API, or NeoForge 26.4.1.1-beta or newer, on Java 25.

Choose the jar for your Minecraft version and loader. Install it on the server and on every client. Fabric versions need Fabric API; Forge and NeoForge need only their loader. It replaces the separate Phase Ghost, Zombie Golems, Mythic Villages, Holdfasts, Regional Resources and Retrostructures mods, whose content does not carry over, so remove their jars first.

## Support

Free, with nothing locked behind it. If it saves you time, you can [sponsor me on GitHub](https://github.com/sponsors/cjber), which takes no fees, or [buy me a coffee on Ko-fi](https://ko-fi.com/cjber). For help or bug reports, [join me on Discord](https://discord.gg/FpHugGxRJY) or [open an issue](https://github.com/cjber/overworld-odds/issues).

[![Join me on Discord](https://raw.githubusercontent.com/cjber/forever-core/main/docs/discord-button.png)](https://discord.gg/FpHugGxRJY) [![Sponsor me on GitHub](https://raw.githubusercontent.com/cjber/forever-core/main/docs/github-sponsors-button.png)](https://github.com/sponsors/cjber) [![Support me on Ko-fi](https://raw.githubusercontent.com/cjber/forever-core/main/docs/kofi-button.png)](https://ko-fi.com/cjber)

Made by Cillian Berragan · [cillian.dev](https://cillian.dev/) · [GitHub](https://github.com/cjber)
