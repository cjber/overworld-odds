package dev.cjber.overworldodds.client;

import dev.cjber.overworldodds.client.mythicvillages.MythicVillagesClient;
import net.fabricmc.api.ClientModInitializer;

/** Client set-up for every feature: renderers and models load whether or not a feature is on. */
public final class OverworldOddsClient implements ClientModInitializer {
  @Override
  public void onInitializeClient() {
    MythicVillagesClient.init();
  }
}
