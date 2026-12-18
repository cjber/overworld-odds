# Third party

Overworld Odds is original code. Its models, textures and village data were made for this project. Where a model follows a vanilla one (the Zombie Golem uses the Iron Golem's layout), the texture is a hand-painted derivative. Village and fort structures are generated from vanilla blocks by the scripts in `scripts/mythic_villages/` and `scripts/holdfasts/`.

## Ideas and requests

The features were inspired by requests on peon.gg. No code or art was copied from them.

- Ghosts: [request 30](https://peon.gg/requests/30), from a [Minecraft Forum post](https://www.minecraftforum.net/forums/mapping-and-modding-java-edition/minecraft-mods/requests-ideas-for-mods/3232303-frightening-friends)
- Zombie Golems: [request 27](https://peon.gg/requests/27)
- Mythic Villages: [request 335](https://peon.gg/requests/335)
- Regional Resources: [request 129](https://peon.gg/requests/129), from a [Reddit post](https://www.reddit.com/r/feedthebeast/comments/1yiu3u6/) on r/feedthebeast
- Holdfasts: [request 128](https://peon.gg/requests/128)

## Code and tools

The project layout comes from the [Fabric example mod](https://github.com/FabricMC/fabric-example-mod/tree/91a98d92f8e9909c0483f265074c369256670e55) under [CC0](licenses/CC0.txt). The Gradle wrapper scripts and jar are from [Gradle 9.9.4](https://github.com/gradle/gradle/tree/v9.9.4) under the [Apache License 2.0](licenses/Apache-2.0.txt).

The runtime dependencies are [Fabric Loader](https://github.com/FabricMC/fabric-loader) and [Fabric API](https://github.com/FabricMC/fabric). Both are Apache 2.0 and are not bundled in the jar. Mappings are Mojang's official mappings. Tests use [JUnit 6](https://github.com/junit-team/junit-framework) under the Eclipse Public License 2.0.

The screenshots are in-game captures from this project's capture client. The icon is hand-drawn pixel art made for this project.
