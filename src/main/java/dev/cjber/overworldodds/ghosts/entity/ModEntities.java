package dev.cjber.overworldodds.ghosts.entity;

import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.platform.Platform;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ModEntities {
  public static EntityType<PhaseGhost> GHOST;

  private ModEntities() {}

  public static void register() {
    Platform.get().registerEntityType(OverworldOdds.id("ghost"), ModEntities::createGhost);
  }

  private static EntityType<PhaseGhost> createGhost() {
    return GHOST =
        EntityType.Builder.of(PhaseGhost::new, MobCategory.AMBIENT)
            .sized(0.7F, 1.3F)
            .fireImmune()
            .clientTrackingRange(8)
//? if >=1.21.11 {
            .build(ResourceKey.create(Registries.ENTITY_TYPE, OverworldOdds.id("ghost")));
//?} else {
/*            .build(OverworldOdds.id("ghost").toString());
*///?}
  }
}
