package dev.cjber.overworldodds.neoforge;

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
//? if >=26.4.1 {
/*import net.minecraft.client.core.registries.ClientRegistries;
*///?}
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
//? if >=26.4.1 {
/*import net.neoforged.neoforge.registries.RegisterEvent;
*///?}

/** NeoForge client-only registration hooks. */
final class NeoForgeClientPlatform implements ClientPlatform {
//? if >=26.4.1 {
/*  private final List<Consumer<RegisterEvent>> renderers = new ArrayList<>();
*///?} else {
  private final List<Consumer<EntityRenderersEvent.RegisterRenderers>> renderers =
      new ArrayList<>();
//?}
  private final List<Consumer<EntityRenderersEvent.RegisterLayerDefinitions>> layers =
      new ArrayList<>();

  @Override
  public <T extends Entity> void registerEntityRenderer(
      Supplier<EntityType<? extends T>> type, EntityRendererProvider<T> provider) {
//? if >=26.4.1 {
/*    renderers.add(
        event ->
            event.register(
                ClientRegistries.ENTITY_RENDERER,
                helper ->
                    helper.register(
                        net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(
                            type.get()),
                        provider)));
*///?} else {
    renderers.add(event -> event.registerEntityRenderer(type.get(), provider));
//?}
  }

  @Override
  public void registerModelLayer(
      ModelLayerLocation location, Supplier<LayerDefinition> definition) {
    layers.add(event -> event.registerLayerDefinition(location, definition));
  }

//? if >=26.4.1 {
/*  List<Consumer<RegisterEvent>> renderers() {
    return renderers;
  }
*///?} else {
  List<Consumer<EntityRenderersEvent.RegisterRenderers>> renderers() {
    return renderers;
  }
//?}

  List<Consumer<EntityRenderersEvent.RegisterLayerDefinitions>> layers() {
    return layers;
  }
}
