package dev.cjber.overworldodds.fabric;

import dev.cjber.overworldodds.platform.ClientPlatform;
import java.util.function.Supplier;
//? if >=26.4.1 {
/*import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
*///?} else {
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
//?}
//? if >=1.21.11 {
import net.minecraft.client.renderer.entity.EntityRenderers;
//?} else {
/*import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
*///?}
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

/** Fabric client-only registration hooks. */
final class FabricClientPlatform implements ClientPlatform {
  @Override
  public <T extends Entity> void registerEntityRenderer(
      Supplier<EntityType<? extends T>> type, EntityRendererProvider<T> provider) {
//? if >=26.4.1 {
/*    EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, type.get(), provider);
*///?} else if >=1.21.11 {
    EntityRenderers.register(type.get(), provider);
//?} else {
/*    EntityRendererRegistry.register(type.get(), provider);
*///?}
  }

  @Override
  public void registerModelLayer(
      ModelLayerLocation location, Supplier<LayerDefinition> definition) {
//? if >=26.4.1 {
/*    ModelLayerRegistry.registerModelLayer(location, definition::get);
*///?} else {
    EntityModelLayerRegistry.registerModelLayer(location, definition::get);
//?}
  }
}
