package dev.cjber.overworldodds.gametest.forge;

import net.minecraft.gametest.framework.GameTestHelper;

@net.minecraftforge.gametest.PrefixGameTestTemplate(false)
public final class RegionalGameTest {
  private final dev.cjber.overworldodds.gametest.regionalresources.RegionalGameTest test =
      new dev.cjber.overworldodds.gametest.regionalresources.RegionalGameTest();

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 600)
  public void regionalOreAndCropSpawning(GameTestHelper helper) {
    test.regionalOreAndCropSpawning(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 600)
  public void netherRegionsAndCompass(GameTestHelper helper) {
    test.netherRegionsAndCompass(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 600)
  public void switchedOffLeavesTheWorldAlone(GameTestHelper helper) {
    test.switchedOffLeavesTheWorldAlone(helper);
  }
}
