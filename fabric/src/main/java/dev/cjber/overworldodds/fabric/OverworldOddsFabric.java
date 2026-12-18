package dev.cjber.overworldodds.fabric;

import dev.cjber.overworldodds.OverworldOdds;
import net.fabricmc.api.ModInitializer;

/** Fabric entrypoint: registers content, then hooks enabled features into play. */
public final class OverworldOddsFabric implements ModInitializer {
  @Override
  public void onInitialize() {
    FabricPlatform platform = new FabricPlatform();
    OverworldOdds.init(platform);
    OverworldOdds.registerContent();
    platform.runAfterContentRegistered(OverworldOdds::enableFeatures);
  }
}
