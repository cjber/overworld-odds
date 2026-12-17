package dev.cjber.overworldodds.client.zombiegolems;

import dev.cjber.overworldodds.OverworldOdds;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.IronGolemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.IronGolem;

public final class ZombieGolemRenderer extends IronGolemRenderer {
  private static final ResourceLocation TEXTURE =
      OverworldOdds.id("textures/entity/zombie_golem.png");

  public ZombieGolemRenderer(EntityRendererProvider.Context context) {
    super(context);
  }

  @Override
  public ResourceLocation getTextureLocation(IronGolem entity) {
    return TEXTURE;
  }
}
