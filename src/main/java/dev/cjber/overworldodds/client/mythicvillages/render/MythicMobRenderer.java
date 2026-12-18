package dev.cjber.overworldodds.client.mythicvillages.render;

//? if <1.21.11 {
/*import dev.cjber.overworldodds.mythicvillages.entity.AbstractMythicCreature;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

/^* Renders a culture's mythic creature with its own texture. ^/
public class MythicMobRenderer<T extends AbstractMythicCreature, M extends EntityModel<T>>
    extends MobRenderer<T, M> {
  private final Identifier texture;

  public MythicMobRenderer(
      EntityRendererProvider.Context context,
      M model,
      float shadowRadius,
      Identifier texture) {
    super(context, model, shadowRadius);
    this.texture = texture;
  }

  @Override
  public Identifier getTextureLocation(T entity) {
    return texture;
  }
}
*///?} else {
import dev.cjber.overworldodds.mythicvillages.entity.AbstractMythicCreature;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

public class MythicMobRenderer<
        T extends AbstractMythicCreature, M extends EntityModel<LivingEntityRenderState>>
    extends MobRenderer<T, LivingEntityRenderState, M> {
  private final Identifier texture;

  public MythicMobRenderer(
      EntityRendererProvider.Context context,
      M model,
      float shadowRadius,
      Identifier texture) {
    super(context, model, shadowRadius);
    this.texture = texture;
  }

  @Override
  public Identifier getTextureLocation(LivingEntityRenderState state) {
    return texture;
  }

  @Override
  public LivingEntityRenderState createRenderState() {
    return new LivingEntityRenderState();
  }
}
//?}
