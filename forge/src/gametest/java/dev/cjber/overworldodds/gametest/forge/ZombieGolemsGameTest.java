package dev.cjber.overworldodds.gametest.forge;

import net.minecraft.gametest.framework.GameTestHelper;

@net.minecraftforge.gametest.PrefixGameTestTemplate(false)
public final class ZombieGolemsGameTest {
  private final dev.cjber.overworldodds.gametest.zombiegolems.ZombieGolemsGameTest test =
      new dev.cjber.overworldodds.gametest.zombiegolems.ZombieGolemsGameTest();

  @net.minecraft.gametest.framework.GameTest(
      template = "empty",
      timeoutTicks = 100,
      batch = "zombie_golems_group")
  public void groupOfZombieVillagersRaisesAZombieGolem(GameTestHelper helper) {
    test.groupOfZombieVillagersRaisesAZombieGolem(helper);
  }

  @net.minecraft.gametest.framework.GameTest(
      template = "empty",
      timeoutTicks = 100,
      batch = "zombie_golems_cap")
  public void zombieGolemStopsAtTheNearbyCap(GameTestHelper helper) {
    test.zombieGolemStopsAtTheNearbyCap(helper);
  }

  @net.minecraft.gametest.framework.GameTest(
      template = "empty",
      timeoutTicks = 100,
      batch = "zombie_golems_peaceful")
  public void peacefulDifficultyStopsGolemRising(GameTestHelper helper) {
    test.peacefulDifficultyStopsGolemRising(helper);
  }

  @net.minecraft.gametest.framework.GameTest(
      template = "empty",
      timeoutTicks = 300,
      batch = "zombie_golems_existing_peaceful")
  public void existingGolemsStopAttackingOnPeaceful(GameTestHelper helper) {
    test.existingGolemsStopAttackingOnPeaceful(helper);
  }

  @net.minecraft.gametest.framework.GameTest(
      template = "empty",
      timeoutTicks = 100,
      batch = "zombie_golems_baby")
  public void babyZombieVillagersDoNotRaiseGolems(GameTestHelper helper) {
    test.babyZombieVillagersDoNotRaiseGolems(helper);
  }

  @net.minecraft.gametest.framework.GameTest(
      template = "empty",
      timeoutTicks = 100,
      batch = "zombie_golems_loot")
  public void zombieGolemDropsAnInfectedCoreAndIron(GameTestHelper helper) {
    test.zombieGolemDropsAnInfectedCoreAndIron(helper);
  }

  @net.minecraft.gametest.framework.GameTest(
      template = "empty",
      timeoutTicks = 200,
      batch = "zombie_golems_target_villager")
  public void zombieGolemTargetsVillagers(GameTestHelper helper) {
    test.zombieGolemTargetsVillagers(helper);
  }

  @net.minecraft.gametest.framework.GameTest(
      template = "empty",
      timeoutTicks = 200,
      batch = "zombie_golems_target_iron")
  public void zombieGolemTargetsIronGolems(GameTestHelper helper) {
    test.zombieGolemTargetsIronGolems(helper);
  }

  @net.minecraft.gametest.framework.GameTest(
      template = "empty",
      timeoutTicks = 100,
      batch = "zombie_golems_spawn_egg")
  public void spawnEggCreatesAZombieGolem(GameTestHelper helper) {
    test.spawnEggCreatesAZombieGolem(helper);
  }

  @net.minecraft.gametest.framework.GameTest(
      template = "empty",
      timeoutTicks = 100,
      batch = "zombie_golems_advancements")
  public void advancementsAreLoaded(GameTestHelper helper) {
    test.advancementsAreLoaded(helper);
  }

  @net.minecraft.gametest.framework.GameTest(
      template = "empty",
      timeoutTicks = 100,
      batch = "zombie_golems_core")
  public void infectedCoreInInventoryCutsHostileSpawns(GameTestHelper helper) {
    test.infectedCoreInInventoryCutsHostileSpawns(helper);
  }

  @net.minecraft.gametest.framework.GameTest(
      template = "empty",
      timeoutTicks = 100,
      batch = "zombie_golems_tags")
  public void tagsLetOtherModsOptIn(GameTestHelper helper) {
    test.tagsLetOtherModsOptIn(helper);
  }

  @net.minecraft.gametest.framework.GameTest(
      template = "empty",
      timeoutTicks = 100,
      batch = "zombie_golems_non_raiser")
  public void mobsOutsideTheRaiserTagDoNotRaiseGolems(GameTestHelper helper) {
    test.mobsOutsideTheRaiserTagDoNotRaiseGolems(helper);
  }

  @net.minecraft.gametest.framework.GameTest(
      template = "empty",
      timeoutTicks = 200,
      batch = "zombie_golems_cure")
  public void weaknessAndAGoldenAppleCureAZombieGolem(GameTestHelper helper) {
    test.weaknessAndAGoldenAppleCureAZombieGolem(helper);
  }

  @net.minecraft.gametest.framework.GameTest(
      template = "empty",
      timeoutTicks = 100,
      batch = "zombie_golems_infect_iron")
  public void ironGolemKilledByAZombieBecomesAZombieGolem(GameTestHelper helper) {
    test.ironGolemKilledByAZombieBecomesAZombieGolem(helper);
  }

  @net.minecraft.gametest.framework.GameTest(
      template = "empty",
      timeoutTicks = 100,
      batch = "zombie_golems_infect_villager")
  public void villagerKilledByAZombieGolemBecomesAZombieVillager(GameTestHelper helper) {
    test.villagerKilledByAZombieGolemBecomesAZombieVillager(helper);
  }

  @net.minecraft.gametest.framework.GameTest(
      template = "empty",
      timeoutTicks = 100,
      batch = "zombie_golems_off")
  public void switchedOffGolemsDoNotRiseOrInfect(GameTestHelper helper) {
    test.switchedOffGolemsDoNotRiseOrInfect(helper);
  }
}
