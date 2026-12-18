package dev.cjber.overworldodds.zombiegolems.server;

import dev.cjber.overworldodds.zombiegolems.ZombieGolemsFeature;
import dev.cjber.overworldodds.zombiegolems.ZombieGolemsSettings;
import dev.cjber.overworldodds.zombiegolems.entity.ZombieGolemEntity;
import dev.cjber.overworldodds.zombiegolems.logic.GolemSpawnMath;
import dev.cjber.overworldodds.zombiegolems.registry.ModEntities;
import dev.cjber.overworldodds.zombiegolems.registry.ModTags;
import java.util.function.DoubleSupplier;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.entity.npc.Villager;

/** Kills by infected mobs: golems become Zombie Golems and villagers become zombie villagers. */
public final class Infection {
  private Infection() {}

  public static void register() {
    ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((level, killer, killed) -> {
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
    if (killer.getType().is(ModTags.GOLEM_INFECTORS)
        && killed.getType().is(ModTags.INFECTABLE_GOLEMS)
        && !(killed instanceof ZombieGolemEntity)) {
      return GolemSpawnMath.rollsSpawn(roll.getAsDouble(), settings.ironGolemInfectionChance)
          && infectGolem(level, killed);
    }
    return false;
  }

  private static boolean infectGolem(ServerLevel level, LivingEntity golem) {
    ZombieGolemEntity infected = ModEntities.ZOMBIE_GOLEM.create(level);
    if (infected == null) {
      return false;
    }
    infected.moveTo(golem.getX(), golem.getY(), golem.getZ(), golem.getYRot(), golem.getXRot());
    golem.discard();
    level.addFreshEntity(infected);
    GolemSpawner.announceRising(level, infected.blockPosition());
    return true;
  }

  private static boolean infectVillager(ServerLevel level, Villager villager) {
    ZombieVillager zombie = villager.convertTo(EntityType.ZOMBIE_VILLAGER, false);
    if (zombie == null) {
      return false;
    }
    zombie.finalizeSpawn(
        level,
        level.getCurrentDifficultyAt(zombie.blockPosition()),
//? if >=1.21 {
        MobSpawnType.CONVERSION,
        new Zombie.ZombieGroupData(false, true));
//?} else {
/*        MobSpawnType.CONVERSION,
        new Zombie.ZombieGroupData(false, true),
        null);
*///?}
    zombie.setVillagerData(villager.getVillagerData());
    zombie.setGossips(villager.getGossips().store(NbtOps.INSTANCE));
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
