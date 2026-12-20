package dev.cjber.overworldodds.gametest.forge;

import net.minecraft.gametest.framework.GameTestHelper;

@net.minecraftforge.gametest.PrefixGameTestTemplate(false)
public final class GhostsGameTest {
  private final dev.cjber.overworldodds.gametest.ghosts.GhostsGameTest test =
      new dev.cjber.overworldodds.gametest.ghosts.GhostsGameTest();

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void ghostPhasesThroughBlocks(GameTestHelper helper) {
    test.ghostPhasesThroughBlocks(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void ghostMoodsAndTreats(GameTestHelper helper) {
    test.ghostMoodsAndTreats(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void playfulGhostTogglesDoorAndRingsBell(GameTestHelper helper) {
    test.playfulGhostTogglesDoorAndRingsBell(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void grumpyGhostExtinguishesCampfireAndClosesDoor(GameTestHelper helper) {
    test.grumpyGhostExtinguishesCampfireAndClosesDoor(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void playfulGhostFlipsLeverAndHonoursRadius(GameTestHelper helper) {
    test.playfulGhostFlipsLeverAndHonoursRadius(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 300)
  public void shyGhostHidesInsideWall(GameTestHelper helper) {
    test.shyGhostHidesInsideWall(helper);
  }

  @net.minecraft.gametest.framework.GameTest(
      template = "empty",
      timeoutTicks = 300,
      batch = "ghosts_follow")
  public void curiousGhostFollowsThroughWall(GameTestHelper helper) {
    test.curiousGhostFollowsThroughWall(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void pranksCoverWoodenBlocksOnly(GameTestHelper helper) {
    test.pranksCoverWoodenBlocksOnly(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void ghostDropsPhantomMembrane(GameTestHelper helper) {
    test.ghostDropsPhantomMembrane(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void advancementsAreLoaded(GameTestHelper helper) {
    test.advancementsAreLoaded(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 120)
  public void ghostBecomesShyWhenStaredAt(GameTestHelper helper) {
    test.ghostBecomesShyWhenStaredAt(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void moodExpiresOnItsOwn(GameTestHelper helper) {
    test.moodExpiresOnItsOwn(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void ghostNaturalSpawnRules(GameTestHelper helper) {
    test.ghostNaturalSpawnRules(helper);
  }

  @net.minecraft.gametest.framework.GameTest(
      template = "empty",
      timeoutTicks = 100,
      batch = "ghosts_switch")
  public void switchedOffGhostsPlayNoPranksAndWarnOfNothing(GameTestHelper helper) {
    test.switchedOffGhostsPlayNoPranksAndWarnOfNothing(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void feedingTreatsBefriendsTheGhost(GameTestHelper helper) {
    test.feedingTreatsBefriendsTheGhost(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void friendFollowsItsOwnerAcrossTheWorld(GameTestHelper helper) {
    test.friendFollowsItsOwnerAcrossTheWorld(helper);
  }

  @net.minecraft.gametest.framework.GameTest(
      template = "empty",
      timeoutTicks = 100,
      batch = "ghosts_hostiles")
  public void friendWarnsOfHostileMobsOnly(GameTestHelper helper) {
    test.friendWarnsOfHostileMobsOnly(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void pranksRespectMobGriefingAndConfig(GameTestHelper helper) {
    test.pranksRespectMobGriefingAndConfig(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void tagsDecideWhatGhostsTouch(GameTestHelper helper) {
    test.tagsDecideWhatGhostsTouch(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void playfulGhostPlaysNoteBlocksAndTurnsFramedItems(GameTestHelper helper) {
    test.playfulGhostPlaysNoteBlocksAndTurnsFramedItems(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void ghostEntityAndSpawnEggRegistered(GameTestHelper helper) {
    test.ghostEntityAndSpawnEggRegistered(helper);
  }
}
