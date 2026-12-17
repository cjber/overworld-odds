package dev.cjber.overworldodds.ghosts.world;

import dev.cjber.overworldodds.ghosts.PhaseGhostFeature;
import dev.cjber.overworldodds.ghosts.Settings;
import dev.cjber.overworldodds.ghosts.entity.ModEntities;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.world.entity.MobCategory;

public final class ModSpawns {
  private ModSpawns() {}

  public static void addNaturalSpawns() {
    Settings config = PhaseGhostFeature.settings();
    if (!config.naturalSpawns || config.spawnWeight <= 0) {
      return;
    }
    BiomeModifications.addSpawn(
        BiomeSelectors.foundInOverworld(),
        MobCategory.AMBIENT,
        ModEntities.GHOST,
        config.spawnWeight,
        1,
        1);
  }
}
