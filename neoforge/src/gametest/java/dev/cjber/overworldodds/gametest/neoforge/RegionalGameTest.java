package dev.cjber.overworldodds.gametest.neoforge;

import net.minecraft.gametest.framework.GameTestHelper;

//? if <1.21.11 {
/*@net.neoforged.neoforge.gametest.PrefixGameTestTemplate(false)
*///?}
public final class RegionalGameTest {
  private final dev.cjber.overworldodds.gametest.regionalresources.RegionalGameTest test = new dev.cjber.overworldodds.gametest.regionalresources.RegionalGameTest();

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 600)
*///?}
  public void regionalOreAndCropSpawning(GameTestHelper helper) {
    test.regionalOreAndCropSpawning(helper);
  }

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 600)
*///?}
  public void netherRegionsAndCompass(GameTestHelper helper) {
    test.netherRegionsAndCompass(helper);
  }

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 600)
*///?}
  public void switchedOffLeavesTheWorldAlone(GameTestHelper helper) {
    test.switchedOffLeavesTheWorldAlone(helper);
  }

}
