package dev.cjber.overworldodds.ghosts.world;

import dev.cjber.overworldodds.ghosts.PhaseGhostFeature;
import dev.cjber.overworldodds.ghosts.Settings;
import dev.cjber.overworldodds.ghosts.entity.ModEntities;
import dev.cjber.overworldodds.platform.Platform;
import net.minecraft.world.entity.MobCategory;

public final class ModSpawns {
  private ModSpawns() {}

  public static void addNaturalSpawns() {
    Settings config = PhaseGhostFeature.settings();
    if (!config.naturalSpawns || config.spawnWeight <= 0) {
      return;
    }
    Platform.get()
        .addOverworldSpawn(MobCategory.AMBIENT, ModEntities.GHOST, config.spawnWeight, 1, 1);
  }
}
