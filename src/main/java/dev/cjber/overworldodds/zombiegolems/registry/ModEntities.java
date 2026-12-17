package dev.cjber.overworldodds.zombiegolems.registry;

import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.zombiegolems.entity.ZombieGolemEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ModEntities {
  public static final EntityType<ZombieGolemEntity> ZOMBIE_GOLEM =
      Registry.register(
          BuiltInRegistries.ENTITY_TYPE,
          OverworldOdds.id("zombie_golem"),
          EntityType.Builder.of(ZombieGolemEntity::new, MobCategory.MONSTER)
              .sized(1.4F, 2.7F)
              .clientTrackingRange(10)
              .build("zombie_golem"));

  private ModEntities() {}

  public static void register() {
    FabricDefaultAttributeRegistry.register(
        ZOMBIE_GOLEM, ZombieGolemEntity.createZombieGolemAttributes());
  }
}
