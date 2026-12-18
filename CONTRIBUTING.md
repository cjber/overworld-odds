# Contributing

Use Java 21 and the Gradle wrapper.
- `./gradlew spotlessApply` formats the Java.
- `./gradlew :1.21.1:classes :1.21.1:clientClasses :1.21.1:gametestClasses :1.21.1:captureClasses :1.20.1:classes :1.20.1:clientClasses :1.20.1:gametestClasses` is a fast compile check.
- `./gradlew :1.21.1:build :1.21.1:runGameTest` (and `:1.20.1:`) is the full gate: format check, unit tests, the jar and the Fabric gametests.

Each feature lives in its own package under `src/main/java/dev/cjber/overworldodds/` and is listed in `Features.ALL`. Unit tests in `src/test` cover the config file and each feature's settings and pure rules. Gametests in `src/gametest` cover each feature in a running server, including the case where the feature is switched off.

`scripts/capture.sh [feature...]` rebuilds `docs/screenshots/` from a fresh world per feature. The capture client lives in the test-only `src/capture` source set and stays out of the release jar. It runs muted on its own Xvfb display.

The village and fort templates are generated:
- `python3 scripts/mythic_villages/generate_structures.py` rebuilds the village NBT, template pools and processor lists from the one module per culture beside it, and `generate_assets.py` rebuilds the Mythic Villages textures.
- `python3 scripts/holdfasts/make_templates.py` rebuilds the fort NBT.

Every player-facing change adds a line under `## [Unreleased]` in `CHANGELOG.md`.
