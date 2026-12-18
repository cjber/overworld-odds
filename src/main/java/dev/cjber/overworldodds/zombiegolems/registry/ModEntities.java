package dev.cjber.overworldodds.zombiegolems.registry;

import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.platform.Platform;
import dev.cjber.overworldodds.zombiegolems.entity.ZombieGolemEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ModEntities {
  public static EntityType<ZombieGolemEntity> ZOMBIE_GOLEM;

  private ModEntities() {}

  public static void register() {
    Platform.get()
        .registerEntityType(OverworldOdds.id("zombie_golem"), ModEntities::createZombieGolem);
    Platform.get()
        .registerAttributes(
            () -> ZOMBIE_GOLEM, ZombieGolemEntity::createZombieGolemAttributes);
  }

  private static EntityType<ZombieGolemEntity> createZombieGolem() {
    return ZOMBIE_GOLEM =
        EntityType.Builder.of(ZombieGolemEntity::new, MobCategory.MONSTER)
            .sized(1.4F, 2.7F)
            .clientTrackingRange(10)
//? if >=1.21.11 {
            .build(
                ResourceKey.create(Registries.ENTITY_TYPE, OverworldOdds.id("zombie_golem")));
//?} else {
/*            .build("zombie_golem");
*///?}
  }
}
