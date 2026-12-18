package dev.cjber.overworldodds.zombiegolems.server;

import dev.cjber.overworldodds.compat.Compat;
import dev.cjber.overworldodds.zombiegolems.ZombieGolemsFeature;
import dev.cjber.overworldodds.zombiegolems.ZombieGolemsSettings;
import dev.cjber.overworldodds.zombiegolems.entity.ZombieGolemEntity;
import dev.cjber.overworldodds.zombiegolems.logic.GolemSpawnMath;
import dev.cjber.overworldodds.zombiegolems.registry.ModEntities;
import dev.cjber.overworldodds.zombiegolems.registry.ModTags;
import java.util.function.DoubleSupplier;
import dev.cjber.overworldodds.platform.Platform;
//? if <1.21.11 {
/*import net.minecraft.nbt.NbtOps;
*///?}
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.monster.zombie.ZombieVillager;
import net.minecraft.world.entity.npc.villager.Villager;

/** Kills by infected mobs: golems become Zombie Golems and villagers become zombie villagers. */
public final class Infection {
  private Infection() {}

  public static void register() {
    Platform.get().onAfterKilledOtherEntity((level, killer, killed) -> {
      if (ZombieGolemsFeature.INSTANCE.enabled()) {
        afterKill(
            level, killer, killed, ZombieGolemsFeature.INSTANCE.config(), level.random::nextDouble);
      }
    });
  }

  /** Returns true when the kill produced an infected mob. */
  public static boolean afterKill(
      ServerLevel level,
      Entity killer,
      LivingEntity killed,
      ZombieGolemsSettings settings,
      DoubleSupplier roll) {
    Difficulty difficulty = level.getDifficulty();
    if (difficulty == Difficulty.PEACEFUL) {
      return false;
    }
    if (killer instanceof ZombieGolemEntity
        && killed instanceof Villager villager
        && settings.golemsInfectVillagers) {
      double chance = GolemSpawnMath.villagerInfectionChance(difficulty.getId());
      return GolemSpawnMath.rollsSpawn(roll.getAsDouble(), chance)
          && infectVillager(level, villager);
    }
    if (Compat.entityTypeIs(killer.getType(), ModTags.GOLEM_INFECTORS)
        && Compat.entityTypeIs(killed.getType(), ModTags.INFECTABLE_GOLEMS)
        && !(killed instanceof ZombieGolemEntity)) {
      return GolemSpawnMath.rollsSpawn(roll.getAsDouble(), settings.ironGolemInfectionChance)
          && infectGolem(level, killed);
    }
    return false;
  }

  private static boolean infectGolem(ServerLevel level, LivingEntity golem) {
    ZombieGolemEntity infected =
        dev.cjber.overworldodds.compat.Compat.create(ModEntities.ZOMBIE_GOLEM, level);
    if (infected == null) {
      return false;
    }
    dev.cjber.overworldodds.compat.Compat.moveTo(
        infected, golem.getX(), golem.getY(), golem.getZ(), golem.getYRot(), golem.getXRot());
    golem.discard();
    level.addFreshEntity(infected);
    GolemSpawner.announceRising(level, infected.blockPosition());
    return true;
  }

  private static boolean infectVillager(ServerLevel level, Villager villager) {
    ZombieVillager zombie =
        dev.cjber.overworldodds.compat.Compat.convert(
            villager, EntityType.ZOMBIE_VILLAGER, false);
    if (zombie == null) {
      return false;
    }
    zombie.finalizeSpawn(
        level,
        level.getCurrentDifficultyAt(zombie.blockPosition()),
//? if >=1.21 {
        EntitySpawnReason.CONVERSION,
        new Zombie.ZombieGroupData(false, true));
//?} else {
/*        EntitySpawnReason.CONVERSION,
        new Zombie.ZombieGroupData(false, true),
        null);
*///?}
    zombie.setVillagerData(villager.getVillagerData());
//? if >=1.21.11 {
    zombie.setGossips(villager.getGossips().copy());
//?} else {
/*    zombie.setGossips(villager.getGossips().store(NbtOps.INSTANCE));
*///?}
//? if >=1.21 {
    zombie.setTradeOffers(villager.getOffers().copy());
//?} else {
/*    zombie.setTradeOffers(villager.getOffers().createTag());
*///?}
    zombie.setVillagerXp(villager.getVillagerXp());
    level.levelEvent(null, 1026, zombie.blockPosition(), 0);
    return true;
  }
}
