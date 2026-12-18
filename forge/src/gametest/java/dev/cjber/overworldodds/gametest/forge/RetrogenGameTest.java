package dev.cjber.overworldodds.gametest.forge;

import net.minecraft.gametest.framework.GameTestHelper;

@net.minecraftforge.gametest.PrefixGameTestTemplate(false)
public final class RetrogenGameTest {
  private final dev.cjber.overworldodds.gametest.retrogen.RetrogenGameTest test =
      new dev.cjber.overworldodds.gametest.retrogen.RetrogenGameTest();

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 200)
  public void placesStructureWithLootOnce(GameTestHelper helper) {
    test.placesStructureWithLootOnce(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 200)
  public void previewDoesNotModifyWorld(GameTestHelper helper) {
    test.previewDoesNotModifyWorld(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 200)
  public void skipsOverlappingStructureStart(GameTestHelper helper) {
    test.skipsOverlappingStructureStart(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 200)
  public void settingsSetTheDefaultRadiusAndPlacementLimit(GameTestHelper helper) {
    test.settingsSetTheDefaultRadiusAndPlacementLimit(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 200)
  public void settingsRejectLargeRadiusAndDisabledStructure(GameTestHelper helper) {
    test.settingsRejectLargeRadiusAndDisabledStructure(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 200)
  public void statusListAndHelpWork(GameTestHelper helper) {
    test.statusListAndHelpWork(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 200)
  public void unloadedChunksAreSkipped(GameTestHelper helper) {
    test.unloadedChunksAreSkipped(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 200)
  public void switchedOffFeatureHasNoCommand(GameTestHelper helper) {
    test.switchedOffFeatureHasNoCommand(helper);
  }
}
