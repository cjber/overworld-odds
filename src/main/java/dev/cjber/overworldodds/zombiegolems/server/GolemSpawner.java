package dev.cjber.overworldodds.zombiegolems.server;

import dev.cjber.overworldodds.compat.InteractionCompat;
import dev.cjber.overworldodds.zombiegolems.ZombieGolemsFeature;
import dev.cjber.overworldodds.zombiegolems.ZombieGolemsSettings;
import dev.cjber.overworldodds.zombiegolems.entity.ZombieGolemEntity;
import dev.cjber.overworldodds.zombiegolems.logic.GolemSpawnMath;
import dev.cjber.overworldodds.zombiegolems.registry.ModEntities;
import dev.cjber.overworldodds.compat.Compat;
import dev.cjber.overworldodds.zombiegolems.registry.ModTags;
import java.util.List;
import java.util.function.DoubleSupplier;
import dev.cjber.overworldodds.platform.Platform;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.zombie.ZombieVillager;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.entity.EntityTypeTest;

public final class GolemSpawner {
  private static final int SPAWN_ATTEMPTS = 64;

  private GolemSpawner() {}

  public static void register() {
    Platform.get().onServerLevelTick(level -> {
      ZombieGolemsSettings settings = ZombieGolemsFeature.INSTANCE.config();
      if (!ZombieGolemsFeature.INSTANCE.enabled()
          || level.getGameTime() % settings.spawnIntervalTicks != 0) {
        return;
      }
      runCycle(level, settings, level.random::nextDouble);
    });
  }

  public static void runCycle(
      ServerLevel level, ZombieGolemsSettings settings, DoubleSupplier rollSupplier) {
    if (level.getDifficulty() == Difficulty.PEACEFUL
        || level.players().isEmpty()
        || !InteractionCompat.spawnMobs(level)) {
      return;
    }
    List<? extends Mob> raisers =
        level.getEntities(EntityTypeTest.forClass(Mob.class), GolemSpawner::canRaise);
    for (Mob raiser : raisers) {
      trySpawn(level, raiser, settings, rollSupplier.getAsDouble());
    }
  }

  /** A living, adult mob from the golem_raisers tag that is not turning into something else. */
  public static boolean canRaise(Mob mob) {
    return mob.isAlive()
        && !mob.isBaby()
        && Compat.entityTypeIs(mob.getType(), ModTags.GOLEM_RAISERS)
        && !(mob instanceof ZombieVillager zombieVillager && zombieVillager.isConverting());
  }

  public static boolean trySpawn(
      ServerLevel level, Mob raiser, ZombieGolemsSettings settings, double roll) {
    if (!ZombieGolemsFeature.INSTANCE.enabled()
        || level.getDifficulty() == Difficulty.PEACEFUL
        || !canRaise(raiser)) {
      return false;
    }
    int nearbyRaisers = countNearbyVillagers(level, raiser, settings.villagerScanRadius);
    double chance =
        GolemSpawnMath.spawnChance(
            nearbyRaisers,
            settings.baseSpawnChance,
            settings.perExtraVillagerChance,
            settings.maxSpawnChance);
    if (!GolemSpawnMath.rollsSpawn(roll, chance)) {
      return false;
    }
    int nearbyGolems = countNearbyGolems(level, raiser, settings.golemCheckRadius);
    if (!GolemSpawnMath.underCap(nearbyGolems, settings.maxGolemsNearby)) {
      return false;
    }
    ZombieGolemEntity golem =
        dev.cjber.overworldodds.compat.Compat.create(ModEntities.ZOMBIE_GOLEM, level);
    if (golem == null) {
      return false;
    }
    BlockPos spawnPos = findSpawnPos(level, raiser, golem);
    if (spawnPos == null) {
      return false;
    }
    if (!level.addFreshEntity(golem)) {
      return false;
    }
    announceRising(level, spawnPos);
    return true;
  }

  /** The sound and smoke that mark a Zombie Golem rising at a position. */
  public static void announceRising(ServerLevel level, BlockPos pos) {
    level.playSound(
        null, pos, SoundEvents.ZOMBIE_VILLAGER_CONVERTED, SoundSource.HOSTILE, 1.0F, 0.8F);
    level.sendParticles(
        ParticleTypes.LARGE_SMOKE,
        pos.getX() + 0.5,
        pos.getY() + 1.0,
        pos.getZ() + 0.5,
        24,
        0.5,
        1.0,
        0.5,
        0.02);
  }

  public static int countNearbyVillagers(ServerLevel level, Mob raiser, double radius) {
    double radiusSquared = radius * radius;
    return level
        .getEntitiesOfClass(
            Mob.class,
            raiser.getBoundingBox().inflate(radius),
            other -> canRaise(other) && other.distanceToSqr(raiser) <= radiusSquared)
        .size();
  }

  public static int countNearbyGolems(ServerLevel level, Mob raiser, double radius) {
    double radiusSquared = radius * radius;
    return level
        .getEntities(
            ModEntities.ZOMBIE_GOLEM,
            golem -> golem.isAlive() && golem.distanceToSqr(raiser) <= radiusSquared)
        .size();
  }

  private static BlockPos findSpawnPos(ServerLevel level, Mob raiser, ZombieGolemEntity golem) {
    BlockPos origin = raiser.blockPosition();
    RandomSource random = level.random;
    for (int attempt = 0; attempt < SPAWN_ATTEMPTS; attempt++) {
      int dx = random.nextInt(9) - 4;
      int dz = random.nextInt(9) - 4;
      if (dx * dx + dz * dz < 4) {
        continue;
      }
      int x = origin.getX() + dx;
      int z = origin.getZ() + dz;
      for (int dy = 1; dy >= -4; dy--) {
        BlockPos pos = new BlockPos(x, origin.getY() + dy, z);
        if (!level.getBlockState(pos).isAir()
            || !level.getBlockState(pos.above()).isAir()
            || !level.getBlockState(pos.above(2)).isAir()) {
          continue;
        }
        BlockPos below = pos.below();
        BlockState belowState = level.getBlockState(below);
        if (!belowState.isRedstoneConductor(level, below)) {
          continue;
        }
        dev.cjber.overworldodds.compat.Compat.moveTo(
            golem,
            pos.getX() + 0.5,
            pos.getY(),
            pos.getZ() + 0.5,
            random.nextFloat() * 360.0F,
            0.0F);
        if (golem.checkSpawnObstruction(level) && level.noCollision(golem)) {
          return pos;
        }
      }
    }
    return null;
  }
}
