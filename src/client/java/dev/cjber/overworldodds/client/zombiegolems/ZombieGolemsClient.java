package dev.cjber.overworldodds.client.zombiegolems;

import dev.cjber.overworldodds.zombiegolems.registry.ModEntities;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public final class ZombieGolemsClient {
  private ZombieGolemsClient() {}

  public static void init() {
    EntityRendererRegistry.register(ModEntities.ZOMBIE_GOLEM, ZombieGolemRenderer::new);
  }
}
