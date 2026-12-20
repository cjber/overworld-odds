package dev.cjber.overworldodds.client;

import dev.cjber.overworldodds.client.ghosts.GhostsClient;
import dev.cjber.overworldodds.client.mythicvillages.MythicVillagesClient;
import dev.cjber.overworldodds.client.zombiegolems.ZombieGolemsClient;
import dev.cjber.overworldodds.platform.ClientPlatform;

/** Client set-up for every feature: renderers and models load whether or not a feature is on. */
public final class OverworldOddsClient {
  private OverworldOddsClient() {}

  public static void init(ClientPlatform platform) {
    GhostsClient.init(platform);
    ZombieGolemsClient.init(platform);
    MythicVillagesClient.init(platform);
  }
}
