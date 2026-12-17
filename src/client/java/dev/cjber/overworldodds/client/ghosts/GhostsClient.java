package dev.cjber.overworldodds.client.ghosts;

import dev.cjber.overworldodds.ghosts.entity.ModEntities;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

/** Ghost renderer and model. Loads whether or not the feature is on, like the entity itself. */
public final class GhostsClient {
  private GhostsClient() {}

  public static void init() {
    EntityModelLayerRegistry.registerModelLayer(GhostModel.LAYER, GhostModel::createBodyLayer);
    EntityRendererRegistry.register(ModEntities.GHOST, GhostRenderer::new);
  }
}
