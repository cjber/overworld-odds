package dev.cjber.overworldodds.client.ghosts;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.cjber.overworldodds.compat.Ids;
import dev.cjber.overworldodds.ghosts.entity.PhaseGhost;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;

public class GhostRenderer extends MobRenderer<PhaseGhost, GhostModel> {
  private static final ResourceLocation TEXTURE =
      Ids.of("overworldodds", "textures/entity/ghosts/ghost.png");

  public GhostRenderer(EntityRendererProvider.Context context) {
    super(context, new GhostModel(context.bakeLayer(GhostModel.LAYER)), 0.3F);
  }

  @Override
  public ResourceLocation getTextureLocation(PhaseGhost entity) {
    return TEXTURE;
  }

  @Override
  protected RenderType getRenderType(
      PhaseGhost entity, boolean bodyVisible, boolean translucent, boolean glowing) {
    if (!bodyVisible) {
      return glowing ? RenderType.outline(TEXTURE) : null;
    }
    return RenderType.entityTranslucent(TEXTURE);
  }

  @Override
  protected int getBlockLightLevel(PhaseGhost entity, BlockPos pos) {
    return entity.isOnFire() ? 15 : brightest(entity, pos, LightLayer.BLOCK);
  }

  @Override
  protected int getSkyLightLevel(PhaseGhost entity, BlockPos pos) {
    return brightest(entity, pos, LightLayer.SKY);
  }

  /**
   * A Ghost halfway through a wall has its light probe inside an opaque block, which holds no
   * light, so it would render black; it takes the light of the open space it is passing through.
   */
  private static int brightest(PhaseGhost entity, BlockPos pos, LightLayer layer) {
    Level level = entity.level();
    int light = level.getBrightness(layer, pos);
    if (!level.getBlockState(pos).isSolidRender(level, pos)) return light;
    for (Direction side : Direction.values()) {
      light = Math.max(light, level.getBrightness(layer, pos.relative(side)));
    }
    return light;
  }

  @Override
  protected void scale(PhaseGhost entity, PoseStack poseStack, float partialTick) {
    poseStack.scale(0.65F, 0.65F, 0.65F);
  }
}
