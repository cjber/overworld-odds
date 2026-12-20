package dev.cjber.overworldodds.client.zombiegolems;

import dev.cjber.overworldodds.platform.ClientPlatform;
import dev.cjber.overworldodds.zombiegolems.registry.ModEntities;

public final class ZombieGolemsClient {
  private ZombieGolemsClient() {}

  public static void init(ClientPlatform platform) {
    platform.registerEntityRenderer(() -> ModEntities.ZOMBIE_GOLEM, ZombieGolemRenderer::new);
  }
}
