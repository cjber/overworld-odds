package dev.cjber.overworldodds.client.zombiegolems;

//? if <1.21.11 {
/*import dev.cjber.overworldodds.OverworldOdds;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.IronGolemRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.golem.IronGolem;

public final class ZombieGolemRenderer extends IronGolemRenderer {
  private static final Identifier TEXTURE =
      OverworldOdds.id("textures/entity/zombie_golem.png");

  public ZombieGolemRenderer(EntityRendererProvider.Context context) {
    super(context);
  }

  @Override
  public Identifier getTextureLocation(IronGolem entity) {
    return TEXTURE;
  }
}
*///?} else {
import dev.cjber.overworldodds.OverworldOdds;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.IronGolemRenderer;
import net.minecraft.client.renderer.entity.state.IronGolemRenderState;
import net.minecraft.resources.Identifier;

public final class ZombieGolemRenderer extends IronGolemRenderer {
  private static final Identifier TEXTURE =
      OverworldOdds.id("textures/entity/zombie_golem.png");

  public ZombieGolemRenderer(EntityRendererProvider.Context context) {
    super(context);
  }

  @Override
  public Identifier getTextureLocation(IronGolemRenderState state) {
    return TEXTURE;
  }
}
//?}
