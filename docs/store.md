Overworld Odds adds six things to the Overworld in Minecraft 1.21.1, each with its own switch in `config/overworldodds.json`. Five are on when you install it. Regional Resources is off, because it replaces vanilla ore generation.

## Ghosts

A floating ghost that drifts through walls and plays harmless pranks that change with its mood. Playful ghosts ring bells and flip levers, grumpy ones snuff candles and campfires, shy ones hide in walls and curious ones follow you. Feed one three treats and it becomes a friend that follows you and makes nearby hostile mobs glow through walls.

## Zombie Golems

Groups of zombie villagers can raise a Zombie Golem, a slow, tough, hostile cousin of the Iron Golem. It drops an Infected Core, which cuts hostile spawns around you while you carry it. Give a Zombie Golem Weakness and a golden apple or an iron block to cure it.

## Mythic Villages

Hellenic, Norse, Egyptian and Japanese villages, each with its own buildings, merchants, coin and weapon, guarded by a Minotaur, Fenrir, a Sphinx or a Kitsune. Beat the guardian for its trophy and trade for maps to the other cultures.

## Holdfasts

Small walled forts in hills and plains, with arrow slits, a firing step and a chest of supplies. Find one with `/locate structure #overworldodds:holdfasts/forts`.

## Regional Resources (off by default)

Ores and wild crops are locked to regions of the world, so iron sits in one area and coal in the next. A Prospector's Compass points to the nearest region with the resource you want.

It replaces vanilla generation of those ores and crops, so you turn it on yourself: start the game once, quit, set `"enabled": true` under `regional_resources` in `config/overworldodds.json` and start again. It affects chunks generated after that, so a new world suits it best.

## Retrogen

`/odds retrogen` places structures into chunks you have already explored, so an old world gets structures from an update, a data pack or another mod. `preview` shows what would be placed before anything changes.

## Install

Needs Fabric Loader 0.20.1 or later and Fabric API. Install it on the server and on every client.

This mod replaces the separate Phase Ghost, Zombie Golems, Mythic Villages, Holdfasts, Regional Resources and Retrostructures mods. Content from those mods does not carry over, so remove their jars first.

Source, full settings and issues: https://github.com/cjber/overworld-odds
