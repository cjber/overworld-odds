package dev.cjber.overworldodds;

import dev.cjber.overworldodds.compat.Ids;
import dev.cjber.overworldodds.config.ConfigFile;
import dev.cjber.overworldodds.config.FeatureEnabledCondition;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class OverworldOdds implements ModInitializer {
  public static final String MOD_ID = "overworldodds";
  public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

  public static ResourceLocation id(String path) {
    return Ids.of(MOD_ID, path);
  }

  @Override
  public void onInitialize() {
    ConfigFile.load(Features.ALL);
    FeatureEnabledCondition.register();
    for (Feature<?> feature : Features.ALL) {
      feature.register();
    }
    for (Feature<?> feature : Features.ALL) {
      if (feature.enabled()) {
        feature.enable();
      } else {
        LOGGER.info("Overworld Odds feature {} is switched off", feature.id());
      }
    }
  }
}
