package dev.cjber.overworldodds.fabric;

import dev.cjber.overworldodds.OverworldOdds;
import net.fabricmc.api.ModInitializer;

/** Fabric entrypoint: registers content, then hooks enabled features into play. */
public final class OverworldOddsFabric implements ModInitializer {
  @Override
  public void onInitialize() {
    OverworldOdds.init(new FabricPlatform());
    OverworldOdds.registerContent();
    OverworldOdds.enableFeatures();
  }
}
