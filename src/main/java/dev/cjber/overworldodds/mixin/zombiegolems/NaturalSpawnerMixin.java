package dev.cjber.overworldodds.mixin.zombiegolems;

import dev.cjber.overworldodds.zombiegolems.ZombieGolemsFeature;
import dev.cjber.overworldodds.zombiegolems.ZombieGolemsSettings;
import dev.cjber.overworldodds.zombiegolems.logic.GolemSpawnMath;
import dev.cjber.overworldodds.zombiegolems.server.InfectedCoreSuppression;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.chunk.ChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Cancels natural monster spawns near players carrying an Infected Core. Fabric API has no event
 * that can veto a spawn at the point where vanilla has already chosen the position, so this hooks
 * the narrow position check instead.
 */
@Mixin(NaturalSpawner.class)
public abstract class NaturalSpawnerMixin {
  @Inject(method = "isValidSpawnPostitionForType", at = @At("RETURN"), cancellable = true)
  private static void overworldodds$suppressHostileSpawns(
      ServerLevel level,
      MobCategory category,
      StructureManager structureManager,
      ChunkGenerator generator,
      MobSpawnSettings.SpawnerData spawnerData,
      BlockPos.MutableBlockPos pos,
      double distanceSquared,
      CallbackInfoReturnable<Boolean> cir) {
    if (!cir.getReturnValueZ()
        || category != MobCategory.MONSTER
        || !ZombieGolemsFeature.INSTANCE.enabled()) {
      return;
    }
    ZombieGolemsSettings settings = ZombieGolemsFeature.INSTANCE.config();
    double suppression =
        InfectedCoreSuppression.suppressionChance(
            level, pos, settings.coreRadius, settings.coreSpawnReduction);
    if (GolemSpawnMath.rollsSpawn(level.random.nextDouble(), suppression)) {
      cir.setReturnValue(false);
    }
  }
}
