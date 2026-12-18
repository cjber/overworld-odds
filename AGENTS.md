# Overworld Odds

Fabric mod for Minecraft Java 1.21.1 (Java 21) and 1.20.1 (Java 17), Mojang mappings, that bundles six switchable features: ghosts, zombie golems, mythic villages, regional resources, structure retrogen and holdfasts. Needed on both server and client.

## Commands

- Versions: [Stonecutter](https://stonecutter.kikugie.dev/) builds one tree for `1.21.1` and `1.20.1`. `src/` is written in its 1.21.1 form and `stonecutter.gradle` keeps `1.21.1` active, so edit and format only against it. Per-version values (Minecraft, Fabric API, Java) live in `versions/<version>/gradle.properties`. Code that differs carries `//? if >=1.21 {` ... `//?} else {` ... `/*old code` ... `*///?}` comments on whole statements; `compat/` and `gametest/TestCompat` hold the helpers more than one class needs. The 1.20.1 build converts the shared `data/` folders (plural names, recipe, advancement and loot formats) in `gradle/legacy_data.gradle`. Only the 1.21.1 build has the capture client. `spotlessApply` skips files that carry `//?` markers, because google-java-format rewrites the markers; format those by hand to match.
- Format: `./gradlew spotlessApply`
- Fast compile: `./gradlew :1.21.1:classes :1.21.1:clientClasses :1.21.1:gametestClasses :1.21.1:captureClasses :1.20.1:classes :1.20.1:clientClasses :1.20.1:gametestClasses`
- Gate, per version: `./gradlew --no-daemon :<version>:build :<version>:runGameTest` (format check, unit tests, jar in `versions/<version>/build/libs/`, headless gametests)
- Captures: `flock -o ~/.cache/agent-scratch/mods-restructure/capture.lock scripts/capture.sh [feature...]` (muted Xvfb client, a fresh world per feature, writes `docs/screenshots/<feature>-*.png`). `visual-capture.yml` runs it for every feature and uploads the images with their capture record; a player-visible change needs them reviewed and recorded in `.visual-proof.json`, which the `visual-proof` check verifies
- Release: set `mod_version` in `gradle.properties`, move the Unreleased notes under `## [x.y.z]` in `CHANGELOG.md`, merge, then push a signed `vx.y.z` tag on `main`. `release.yml` publishes the GitHub release and, when `MODRINTH_TOKEN` and `vars.MODRINTH_PROJECT_ID` are set, Modrinth. When `vars.CURSEFORGE_PROJECT_ID` is set it also checks the 2 h CurseForge release gap (skip it with the `rollback` input for a regression fix) and uploads to CurseForge with the `CF_API_KEY` secret.

## Conventions

- Each feature is a `Feature<C>` subclass in its own package (`dev.cjber.overworldodds.<feature>`), listed in `Features.ALL`. Its config section in `config/overworldodds.json` has `enabled` (default on, unless the feature changes vanilla content, like Regional Resources) plus its own settings, parsed by a pure `parse`/`write` pair with JUnit tests.
- `register()` always runs (blocks, items, entities), so worlds and servers stay in step whatever the switches say. `enable()` runs only for a switched-on feature: spawns, biome modifications, events, commands, creative tab entries. Event handlers also check `enabled()` so gametests can cover the off case through `FeatureSwitch.with`.
- Data that adds to new chunks (structure sets, placed features) carries `"fabric:load_conditions": [{"condition": "overworldodds:feature_enabled", "feature": "<id>"}]`. Switches take effect on the next start.
- Everything uses the `overworldodds` namespace. Data that is not a registry id (structures, template pools, structure sets, loot tables, advancements, recipes, tags) lives under a `<feature>/` folder. Commands hang off `/odds <feature>`.
- Client code (renderers, models) sits in `src/client`, per feature, called from `OverworldOddsClient`.
- Captures live in the test-only `src/capture` source set: one `Capture` per feature in `Captures.ALL`, run only when `OVERWORLDODDS_CAPTURE` names it. Shots are named `<feature-with-hyphens>-<what>.png`. Never point a client at the user's display.
- Mixins state why Fabric API has no hook for them.
- Copy is British English with no em or en dashes; check README and docs with the `wow-forever-addon` copy checker.

## Standards

Follow `repo-standards`, `game-mod` and `minecraft-mod`.

## Waivers
