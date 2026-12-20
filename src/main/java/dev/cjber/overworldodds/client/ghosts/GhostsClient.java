package dev.cjber.overworldodds.client.ghosts;

import dev.cjber.overworldodds.ghosts.entity.ModEntities;
import dev.cjber.overworldodds.platform.ClientPlatform;

/** Ghost renderer and model. Loads whether or not the feature is on, like the entity itself. */
public final class GhostsClient {
  private GhostsClient() {}

  public static void init(ClientPlatform platform) {
    platform.registerModelLayer(GhostModel.LAYER, GhostModel::createBodyLayer);
    platform.registerEntityRenderer(() -> ModEntities.GHOST, GhostRenderer::new);
  }
}
