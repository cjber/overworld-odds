# Contributing

Install JDK 21 and JDK 25 or newer, and run the Gradle wrapper on the newer one. Gradle picks JDK 21 itself for Minecraft 1.20.1 to 1.21.11. The eight cells are Fabric and Forge on 1.20.1, and Fabric and NeoForge on 1.21.1, 1.21.11 and 26.4.1.
- `./gradlew spotlessApply` formats the Java.
- `./gradlew --no-daemon --max-workers=2 -Dorg.gradle.jvmargs=-Xmx2g :fabric:1.21.1:classes :fabric:1.21.1:gametestClasses` is a fast compile check for one cell.
- `./gradlew --no-daemon --max-workers=2 -Dorg.gradle.jvmargs=-Xmx2g :1.21.1:test :fabric:1.21.1:build :fabric:1.21.1:runGameTest` is the full gate for one cell: unit tests, the jar and the gametests. Use the matching `:fabric:<version>`, `:forge:1.20.1` or `:neoforge:<version>` project for the other seven cells, one cell at a time, then run `./gradlew --stop`.

Each feature lives in its own package under `src/main/java/dev/cjber/overworldodds/` and is listed in `Features.ALL`. Unit tests in `src/test` cover the config file and each feature's settings and pure rules. Gametests in `src/gametest` cover each feature in a running server, including the case where the feature is switched off. Loader wrappers and test registration live under `fabric/src/gametest`, `forge/src/gametest` and `neoforge/src/gametest`.

`scripts/capture.sh [feature...]` rebuilds `docs/screenshots/` from a fresh world per feature. The capture client lives in the test-only `fabric/src/capture` source set and stays out of the release jar. It runs muted on its own Xvfb display.

The village and fort templates are generated:
- `python3 scripts/mythic_villages/generate_structures.py` rebuilds the village NBT, template pools and processor lists from the one module per culture beside it, and `generate_assets.py` rebuilds the Mythic Villages textures.
- `python3 scripts/holdfasts/make_templates.py` rebuilds the fort NBT.

Every player-facing change adds a line under `## [Unreleased]` in `CHANGELOG.md`.
