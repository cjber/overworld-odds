# Overworld Odds

Multiloader mod for Minecraft Java 1.20.1 (Java 17), 1.21.1 and 1.21.11 (Java 21) and 26.4.1 (Java 25), using Mojang mappings below 26.4.1 and unobfuscated names on 26.4.1. It bundles six switchable features: ghosts, zombie golems, mythic villages, regional resources, structure retrogen and holdfasts. Needed on both server and client.

All eight cells are built and none is dropped:

- `1.20.1`: `fabric` and `forge`
- `1.21.1`: `fabric` and `neoforge`
- `1.21.11`: `fabric` and `neoforge`
- `26.4.1`: `fabric` and `neoforge`

## Commands

- Layout: Stonecutter builds one shared tree for the four Minecraft versions. Shared code lives in `src/main/java` with resources in `src/main/resources`, and shared gametests live in `src/gametest`. Loader adapters live under `fabric/src/main`, `forge/src/main` and `neoforge/src/main`; gametest wrappers and registration live under `fabric/src/gametest`, `forge/src/gametest` and `neoforge/src/gametest`. Shared code never imports a loader API.
- Versions: `src/` is written in its 1.21.11 active state (the `stonecutter.gradle` active version). Edit against 1.21.11 and keep `//?` marker comments aligned; `./gradlew "Set active project to 1.21.11"` rewrites branch sources back to that state if needed. Per-version values live in `versions/<version>/gradle.properties`; `26.4.1` uses `dev.architectury.loom-no-remap` with `mappings=none` and Java 25. `gradle/modern.gradle` holds token, package and method renames for 1.21.11 and newer; `gradle/legacy_data.gradle` converts shared data for 1.20.1; `gradle/legacy_recipes.gradle` converts recipes and chain ids for 1.21.1.
- Format: `./gradlew spotlessApply`. Files carrying `//?` markers are skipped by spotless because google-java-format rewrites the markers; format those by hand.
- Fast compile, one cell: `./gradlew --no-daemon --max-workers=2 -Dorg.gradle.jvmargs=-Xmx2g :fabric:1.21.11:classes :fabric:1.21.11:gametestClasses`. Run Gradle on JDK 25 or newer (`JAVA_HOME`), which Stonecutter needs; the toolchain in `stonecutter.gradle` picks an installed JDK 21 for the versions below 26.4.1.
- Gate, one cell at a time: `./gradlew --no-daemon --max-workers=2 -Dorg.gradle.jvmargs=-Xmx2g :<version>:test :<project>:build :<project>:runGameTest`. Project paths are `:fabric:<version>` for all four versions, `:forge:1.20.1`, and `:neoforge:<version>` for 1.21.1, 1.21.11 and 26.4.1. `:<loader>:<version>:runGameTest` runs the shared gametests on that loader; `runGameTest` deletes its test world and writes a config with Regional Resources on. Jar `build` output is `<loader>/versions/<version>/build/libs/`. Run `./gradlew --stop` after local work. All eight cells: the `cells` matrix in `ci.yml` runs this gate for each cell on every PR, and `release.yml` runs them in turn before publishing; locally, loop the gate over the eight `<version> <project>` pairs one at a time rather than in one Gradle call.
- Captures: `flock -o ~/.cache/agent-scratch/mods-restructure/capture.lock scripts/capture.sh [feature...]` (muted Xvfb client from the 1.21.1 Fabric cell, a fresh world per feature, writes `docs/screenshots/<feature>-*.png`). The capture client lives in the test-only `fabric/src/capture` source set. `visual-capture.yml` runs it for every feature and uploads the images with their capture record; a player-visible change needs them reviewed and recorded in `.visual-proof.json`, which the `visual-proof` check verifies. Never point a client at the user's display.
- Release: set `mod_version` in `gradle.properties`, move the Unreleased notes under `## [x.y.z]` in `CHANGELOG.md`, merge, then push a signed `vx.y.z` tag on `main`. `release.yml` builds and tests all eight cells, publishes all eight jars on the GitHub release, and uploads every jar with its own game versions and loader to CurseForge and, when `MODRINTH_TOKEN` and `vars.MODRINTH_PROJECT_ID` are set, Modrinth. When `vars.CURSEFORGE_PROJECT_ID` is set it checks the 2 h CurseForge release gap (skip it with the `rollback` input for a regression fix) and uploads with the `CF_API_KEY` secret.

## Conventions

- Each feature is a `Feature<C>` subclass in its own package (`dev.cjber.overworldodds.<feature>`), listed in `Features.ALL`. Its config section in `config/overworldodds.json` has `enabled` (default on, unless the feature changes vanilla content, like Regional Resources) plus its own settings, parsed by a pure `parse`/`write` pair with JUnit tests.
- Loader differences sit behind `Platform` and the loader client hooks; 26.4.1's data-driven feature registry, structure placement codecs, renderer registration and villager trades are branched in `compat/` and the loader adapters. No cell drops a feature.
- `register()` always runs (blocks, items, entities), so worlds and servers stay in step whatever the switches say. `enable()` runs only for a switched-on feature: spawns, biome modifications, events, commands, creative tab entries. Event handlers also check `enabled()` so gametests can cover the off case through `FeatureSwitch.with`.
- Data that adds to new chunks (structure sets, placed features) carries the loader condition keys (`fabric:load_conditions`, `neoforge:conditions`, `forge:conditions` and `conditions`) with `overworldodds:feature_enabled`; 26.4.1 features also ship `worldgen/feature` JSON and data-driven villager trades. Switches take effect on the next start.
- Everything uses the `overworldodds` namespace. Data that is not a registry id (structures, template pools, structure sets, loot tables, advancements, recipes, tags) lives under a `<feature>/` folder. Commands hang off `/odds <feature>`.
- Shared client code (renderers, models) sits in `src/main/java/dev/cjber/overworldodds/client`, per feature, called from the loader client hooks and `OverworldOddsClient`.
- Gametests in `src/gametest` cover every feature in a running server, including the case where the feature is switched off. Each loader has thin wrappers in its `src/gametest` branch with the same test methods and assertions on every cell; `TestCompat` and `Compat` hold version-specific calls.
- Mixins state why Fabric API or the loader has no hook for them.
- Copy is British English with no em or en dashes; check README and docs with the `wow-forever-addon` copy checker.

## Standards

Follow `repo-standards`, `game-mod` and `minecraft-mod`.

## Waivers
