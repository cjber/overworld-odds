package dev.cjber.overworldodds.config;

import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.platform.Platform;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import dev.cjber.overworldodds.Feature;

/** Loads config/overworldodds.json at start-up and writes back the complete file. */
public final class ConfigFile {
  public static final String FILE_NAME = "overworldodds.json";

  private ConfigFile() {}

  public static void load(Platform platform, List<Feature<?>> features) {
    load(platform.configDir().resolve(FILE_NAME), features);
  }

  static void load(Path path, List<Feature<?>> features) {
    String saved = null;
    if (Files.exists(path)) {
      try {
        saved = Files.readString(path);
        if (!OddsConfig.apply(saved, features)) {
          OverworldOdds.LOGGER.warn(
              "{} is not valid JSON; using defaults and leaving it as is", path);
          return;
        }
      } catch (IOException e) {
        OverworldOdds.LOGGER.warn("Could not read {}; using defaults", path, e);
        return;
      }
    }
    String complete = OddsConfig.write(features);
    if (complete.equals(saved)) return;
    try {
      Files.createDirectories(path.getParent());
      Files.writeString(path, complete);
    } catch (IOException e) {
      OverworldOdds.LOGGER.warn("Could not write {}", path, e);
    }
  }
}
