package dev.cjber.overworldodds.gametest.neoforge;

import net.minecraft.gametest.framework.GameTestHelper;

//? if <1.21.11 {
/*@net.neoforged.neoforge.gametest.PrefixGameTestTemplate(false)
*///?}
public final class RetrogenGameTest {
  private final dev.cjber.overworldodds.gametest.retrogen.RetrogenGameTest test = new dev.cjber.overworldodds.gametest.retrogen.RetrogenGameTest();

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 200)
*///?}
  public void placesStructureWithLootOnce(GameTestHelper helper) {
    test.placesStructureWithLootOnce(helper);
  }

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 200)
*///?}
  public void previewDoesNotModifyWorld(GameTestHelper helper) {
    test.previewDoesNotModifyWorld(helper);
  }

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 200)
*///?}
  public void skipsOverlappingStructureStart(GameTestHelper helper) {
    test.skipsOverlappingStructureStart(helper);
  }

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 200)
*///?}
  public void settingsSetTheDefaultRadiusAndPlacementLimit(GameTestHelper helper) {
    test.settingsSetTheDefaultRadiusAndPlacementLimit(helper);
  }

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 200)
*///?}
  public void settingsRejectLargeRadiusAndDisabledStructure(GameTestHelper helper) {
    test.settingsRejectLargeRadiusAndDisabledStructure(helper);
  }

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 200)
*///?}
  public void statusListAndHelpWork(GameTestHelper helper) {
    test.statusListAndHelpWork(helper);
  }

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 200)
*///?}
  public void unloadedChunksAreSkipped(GameTestHelper helper) {
    test.unloadedChunksAreSkipped(helper);
  }

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 200)
*///?}
  public void switchedOffFeatureHasNoCommand(GameTestHelper helper) {
    test.switchedOffFeatureHasNoCommand(helper);
  }

}
