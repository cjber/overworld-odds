package dev.cjber.overworldodds.gametest.fabric;

import net.minecraft.gametest.framework.GameTestHelper;

public final class GhostsGameTest {
  private final dev.cjber.overworldodds.gametest.ghosts.GhostsGameTest test = new dev.cjber.overworldodds.gametest.ghosts.GhostsGameTest();

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:default")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
*///?}
  public void ghostPhasesThroughBlocks(GameTestHelper helper) {
    test.ghostPhasesThroughBlocks(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:default")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
*///?}
  public void ghostMoodsAndTreats(GameTestHelper helper) {
    test.ghostMoodsAndTreats(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:default")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
*///?}
  public void playfulGhostTogglesDoorAndRingsBell(GameTestHelper helper) {
    test.playfulGhostTogglesDoorAndRingsBell(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:default")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
*///?}
  public void grumpyGhostExtinguishesCampfireAndClosesDoor(GameTestHelper helper) {
    test.grumpyGhostExtinguishesCampfireAndClosesDoor(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:default")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
*///?}
  public void playfulGhostFlipsLeverAndHonoursRadius(GameTestHelper helper) {
    test.playfulGhostFlipsLeverAndHonoursRadius(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 300, environment = "overworldodds_test:default")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 300)
*///?}
  public void shyGhostHidesInsideWall(GameTestHelper helper) {
    test.shyGhostHidesInsideWall(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 600, environment = "overworldodds_test:ghosts_follow")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 600, batch = "ghosts_follow")
*///?}
  public void curiousGhostFollowsThroughWall(GameTestHelper helper) {
    test.curiousGhostFollowsThroughWall(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:default")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
*///?}
  public void pranksCoverWoodenBlocksOnly(GameTestHelper helper) {
    test.pranksCoverWoodenBlocksOnly(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:default")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
*///?}
  public void ghostDropsPhantomMembrane(GameTestHelper helper) {
    test.ghostDropsPhantomMembrane(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:default")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
*///?}
  public void advancementsAreLoaded(GameTestHelper helper) {
    test.advancementsAreLoaded(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 120, environment = "overworldodds_test:default")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 120)
*///?}
  public void ghostBecomesShyWhenStaredAt(GameTestHelper helper) {
    test.ghostBecomesShyWhenStaredAt(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:default")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
*///?}
  public void moodExpiresOnItsOwn(GameTestHelper helper) {
    test.moodExpiresOnItsOwn(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:default")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
*///?}
  public void ghostNaturalSpawnRules(GameTestHelper helper) {
    test.ghostNaturalSpawnRules(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:ghosts_switch")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "ghosts_switch")
*///?}
  public void switchedOffGhostsPlayNoPranksAndWarnOfNothing(GameTestHelper helper) {
    test.switchedOffGhostsPlayNoPranksAndWarnOfNothing(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:default")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
*///?}
  public void feedingTreatsBefriendsTheGhost(GameTestHelper helper) {
    test.feedingTreatsBefriendsTheGhost(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:default")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
*///?}
  public void friendFollowsItsOwnerAcrossTheWorld(GameTestHelper helper) {
    test.friendFollowsItsOwnerAcrossTheWorld(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:ghosts_hostiles")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "ghosts_hostiles")
*///?}
  public void friendWarnsOfHostileMobsOnly(GameTestHelper helper) {
    test.friendWarnsOfHostileMobsOnly(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:default")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
*///?}
  public void pranksRespectMobGriefingAndConfig(GameTestHelper helper) {
    test.pranksRespectMobGriefingAndConfig(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:default")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
*///?}
  public void tagsDecideWhatGhostsTouch(GameTestHelper helper) {
    test.tagsDecideWhatGhostsTouch(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:default")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
*///?}
  public void playfulGhostPlaysNoteBlocksAndTurnsFramedItems(GameTestHelper helper) {
    test.playfulGhostPlaysNoteBlocksAndTurnsFramedItems(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:default")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
*///?}
  public void ghostEntityAndSpawnEggRegistered(GameTestHelper helper) {
    test.ghostEntityAndSpawnEggRegistered(helper);
  }

}
