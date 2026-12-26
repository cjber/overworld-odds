package dev.cjber.overworldodds.gametest.fabric;

import net.minecraft.gametest.framework.GameTestHelper;

public final class ZombieGolemsGameTest {
  private final dev.cjber.overworldodds.gametest.zombiegolems.ZombieGolemsGameTest test = new dev.cjber.overworldodds.gametest.zombiegolems.ZombieGolemsGameTest();

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:zombie_golems_group")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "zombie_golems_group")
*///?}
  public void groupOfZombieVillagersRaisesAZombieGolem(GameTestHelper helper) {
    test.groupOfZombieVillagersRaisesAZombieGolem(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:zombie_golems_cap")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "zombie_golems_cap")
*///?}
  public void zombieGolemStopsAtTheNearbyCap(GameTestHelper helper) {
    test.zombieGolemStopsAtTheNearbyCap(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:zombie_golems_peaceful")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "zombie_golems_peaceful")
*///?}
  public void peacefulDifficultyStopsGolemRising(GameTestHelper helper) {
    test.peacefulDifficultyStopsGolemRising(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 300, environment = "overworldodds_test:zombie_golems_existing_peaceful")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 300, batch = "zombie_golems_existing_peaceful")
*///?}
  public void existingGolemsStopAttackingOnPeaceful(GameTestHelper helper) {
    test.existingGolemsStopAttackingOnPeaceful(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:zombie_golems_baby")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "zombie_golems_baby")
*///?}
  public void babyZombieVillagersDoNotRaiseGolems(GameTestHelper helper) {
    test.babyZombieVillagersDoNotRaiseGolems(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:zombie_golems_loot")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "zombie_golems_loot")
*///?}
  public void zombieGolemDropsAnInfectedCoreAndIron(GameTestHelper helper) {
    test.zombieGolemDropsAnInfectedCoreAndIron(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 200, environment = "overworldodds_test:zombie_golems_target_villager")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 200, batch = "zombie_golems_target_villager")
*///?}
  public void zombieGolemTargetsVillagers(GameTestHelper helper) {
    test.zombieGolemTargetsVillagers(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 200, environment = "overworldodds_test:zombie_golems_target_iron")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 200, batch = "zombie_golems_target_iron")
*///?}
  public void zombieGolemTargetsIronGolems(GameTestHelper helper) {
    test.zombieGolemTargetsIronGolems(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:zombie_golems_spawn_egg")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "zombie_golems_spawn_egg")
*///?}
  public void spawnEggCreatesAZombieGolem(GameTestHelper helper) {
    test.spawnEggCreatesAZombieGolem(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:zombie_golems_advancements")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "zombie_golems_advancements")
*///?}
  public void advancementsAreLoaded(GameTestHelper helper) {
    test.advancementsAreLoaded(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:zombie_golems_core")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "zombie_golems_core")
*///?}
  public void infectedCoreInInventoryCutsHostileSpawns(GameTestHelper helper) {
    test.infectedCoreInInventoryCutsHostileSpawns(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:zombie_golems_tags")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "zombie_golems_tags")
*///?}
  public void tagsLetOtherModsOptIn(GameTestHelper helper) {
    test.tagsLetOtherModsOptIn(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:zombie_golems_non_raiser")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "zombie_golems_non_raiser")
*///?}
  public void mobsOutsideTheRaiserTagDoNotRaiseGolems(GameTestHelper helper) {
    test.mobsOutsideTheRaiserTagDoNotRaiseGolems(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 200, environment = "overworldodds_test:zombie_golems_cure")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 200, batch = "zombie_golems_cure")
*///?}
  public void weaknessAndAGoldenAppleCureAZombieGolem(GameTestHelper helper) {
    test.weaknessAndAGoldenAppleCureAZombieGolem(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:zombie_golems_infect_iron")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "zombie_golems_infect_iron")
*///?}
  public void ironGolemKilledByAZombieBecomesAZombieGolem(GameTestHelper helper) {
    test.ironGolemKilledByAZombieBecomesAZombieGolem(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:zombie_golems_infect_villager")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "zombie_golems_infect_villager")
*///?}
  public void villagerKilledByAZombieGolemBecomesAZombieVillager(GameTestHelper helper) {
    test.villagerKilledByAZombieGolemBecomesAZombieVillager(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:zombie_golems_off")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "zombie_golems_off")
*///?}
  public void switchedOffGolemsDoNotRiseOrInfect(GameTestHelper helper) {
    test.switchedOffGolemsDoNotRiseOrInfect(helper);
  }

}
