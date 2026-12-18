package dev.cjber.overworldodds.gametest.forge;

import net.minecraft.gametest.framework.GameTestHelper;

@net.minecraftforge.gametest.PrefixGameTestTemplate(false)
public final class RelicGameTest {
  @net.minecraft.gametest.framework.GameTest(
      template = "empty",
      timeoutTicks = 100,
      batch = "mythic_villages_relics")
  public void labrysChargesForwardAndHurtsMobsInTheWay(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.RelicGameTest
        .labrysChargesForwardAndHurtsMobsInTheWay(helper);
  }

  @net.minecraft.gametest.framework.GameTest(
      template = "empty",
      timeoutTicks = 100,
      batch = "mythic_villages_relics")
  public void charmGivesStrengthAndSpeedForFood(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.RelicGameTest.charmGivesStrengthAndSpeedForFood(
        helper);
  }

  @net.minecraft.gametest.framework.GameTest(
      template = "empty",
      timeoutTicks = 100,
      batch = "mythic_villages_relics")
  public void ankhMakesNearbyMobsGlow(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.RelicGameTest.ankhMakesNearbyMobsGlow(helper);
  }

  @net.minecraft.gametest.framework.GameTest(
      template = "empty",
      timeoutTicks = 100,
      batch = "mythic_villages_relics")
  public void fanBlinksForward(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.RelicGameTest.fanBlinksForward(helper);
  }

  @net.minecraft.gametest.framework.GameTest(
      template = "empty",
      timeoutTicks = 100,
      batch = "mythic_villages_relics")
  public void relicDoesNothingWhileTheFeatureIsOffOrOnCooldown(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.RelicGameTest
        .relicDoesNothingWhileTheFeatureIsOffOrOnCooldown(helper);
  }
}
