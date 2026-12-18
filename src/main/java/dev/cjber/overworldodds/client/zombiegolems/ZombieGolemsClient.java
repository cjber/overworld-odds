package dev.cjber.overworldodds.client.zombiegolems;

import dev.cjber.overworldodds.platform.Platform;
import dev.cjber.overworldodds.zombiegolems.registry.ModEntities;

public final class ZombieGolemsClient {
  private ZombieGolemsClient() {}

  public static void init() {
    Platform.get().registerEntityRenderer(() -> ModEntities.ZOMBIE_GOLEM, ZombieGolemRenderer::new);
  }
}
