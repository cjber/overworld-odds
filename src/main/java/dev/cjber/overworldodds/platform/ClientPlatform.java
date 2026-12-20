package dev.cjber.overworldodds.platform;

import java.util.function.Supplier;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

/** Client-only registration hooks, kept apart so dedicated servers never load client types. */
public interface ClientPlatform {
  <T extends Entity> void registerEntityRenderer(
      Supplier<EntityType<? extends T>> type, EntityRendererProvider<T> provider);

  void registerModelLayer(ModelLayerLocation location, Supplier<LayerDefinition> definition);
}
