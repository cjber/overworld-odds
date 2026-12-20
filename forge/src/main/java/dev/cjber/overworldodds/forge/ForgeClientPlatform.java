package dev.cjber.overworldodds.forge;

import dev.cjber.overworldodds.platform.ClientPlatform;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;

/** Forge client-only registration hooks. */
final class ForgeClientPlatform implements ClientPlatform {
  private final List<Consumer<EntityRenderersEvent.RegisterRenderers>> renderers =
      new ArrayList<>();
  private final List<Consumer<EntityRenderersEvent.RegisterLayerDefinitions>> layers =
      new ArrayList<>();

  @Override
  public <T extends Entity> void registerEntityRenderer(
      Supplier<EntityType<? extends T>> type, EntityRendererProvider<T> provider) {
    renderers.add(event -> event.registerEntityRenderer(type.get(), provider));
  }

  @Override
  public void registerModelLayer(
      ModelLayerLocation location, Supplier<LayerDefinition> definition) {
    layers.add(event -> event.registerLayerDefinition(location, definition));
  }

  List<Consumer<EntityRenderersEvent.RegisterRenderers>> renderers() {
    return renderers;
  }

  List<Consumer<EntityRenderersEvent.RegisterLayerDefinitions>> layers() {
    return layers;
  }
}
