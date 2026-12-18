package dev.cjber.overworldodds.gametest.fabric;

import net.minecraft.gametest.framework.GameTestHelper;

public final class RelicGameTest {
//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:mythic_villages_relics")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "mythic_villages_relics")
*///?}
  public void labrysChargesForwardAndHurtsMobsInTheWay(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.RelicGameTest.labrysChargesForwardAndHurtsMobsInTheWay(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:mythic_villages_relics")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "mythic_villages_relics")
*///?}
  public void charmGivesStrengthAndSpeedForFood(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.RelicGameTest.charmGivesStrengthAndSpeedForFood(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:mythic_villages_relics")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "mythic_villages_relics")
*///?}
  public void ankhMakesNearbyMobsGlow(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.RelicGameTest.ankhMakesNearbyMobsGlow(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:mythic_villages_relics")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "mythic_villages_relics")
*///?}
  public void fanBlinksForward(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.RelicGameTest.fanBlinksForward(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:mythic_villages_relics")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "mythic_villages_relics")
*///?}
  public void relicDoesNothingWhileTheFeatureIsOffOrOnCooldown(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.RelicGameTest.relicDoesNothingWhileTheFeatureIsOffOrOnCooldown(helper);
  }

}
