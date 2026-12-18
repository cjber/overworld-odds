package dev.cjber.overworldodds;

import dev.cjber.overworldodds.compat.Ids;
import dev.cjber.overworldodds.config.ConfigFile;
import dev.cjber.overworldodds.platform.Platform;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class OverworldOdds {
  public static final String MOD_ID = "overworldodds";
  public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

  private OverworldOdds() {}

  public static ResourceLocation id(String path) {
    return Ids.of(MOD_ID, path);
  }

  /** Loads the config and registers the data pack condition before worlds load. */
  public static void init(Platform platform) {
    Platform.set(platform);
    ConfigFile.load(Platform.get(), Features.ALL);
    platform.registerFeatureCondition();
  }

  /** Registers every feature's blocks, items and entities, whether its switch is on or not. */
  public static void registerContent() {
    for (Feature<?> feature : Features.ALL) {
      feature.register();
    }
  }

  /** Hooks the switched-on features into play once registries are complete. */
  public static void enableFeatures() {
    for (Feature<?> feature : Features.ALL) {
      if (feature.enabled()) {
        feature.enable();
      } else {
        LOGGER.info("Overworld Odds feature {} is switched off", feature.id());
      }
    }
  }
}
