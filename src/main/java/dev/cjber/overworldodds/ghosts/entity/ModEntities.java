package dev.cjber.overworldodds.ghosts.entity;

import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.platform.Platform;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ModEntities {
  public static EntityType<PhaseGhost> GHOST;

  private ModEntities() {}

  public static void register() {
    GHOST =
        Platform.get()
            .registerEntityType(
                OverworldOdds.id("ghost"),
                EntityType.Builder.of(PhaseGhost::new, MobCategory.AMBIENT)
                    .sized(0.7F, 1.3F)
                    .fireImmune()
                    .clientTrackingRange(8)
                    .build(OverworldOdds.id("ghost").toString()));
  }
}
