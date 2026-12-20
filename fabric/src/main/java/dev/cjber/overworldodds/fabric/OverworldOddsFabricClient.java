package dev.cjber.overworldodds.fabric;

import dev.cjber.overworldodds.client.OverworldOddsClient;
import net.fabricmc.api.ClientModInitializer;

/** Fabric client entrypoint: registers renderers and models. */
public final class OverworldOddsFabricClient implements ClientModInitializer {
  @Override
  public void onInitializeClient() {
    OverworldOddsClient.init(new FabricClientPlatform());
  }
}
