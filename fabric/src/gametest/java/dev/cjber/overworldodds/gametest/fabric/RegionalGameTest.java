package dev.cjber.overworldodds.gametest.fabric;

import net.minecraft.gametest.framework.GameTestHelper;

public final class RegionalGameTest {
  private final dev.cjber.overworldodds.gametest.regionalresources.RegionalGameTest test = new dev.cjber.overworldodds.gametest.regionalresources.RegionalGameTest();

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 600, environment = "overworldodds_test:default")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 600)
*///?}
  public void regionalOreAndCropSpawning(GameTestHelper helper) {
    test.regionalOreAndCropSpawning(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 600, environment = "overworldodds_test:default")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 600)
*///?}
  public void netherRegionsAndCompass(GameTestHelper helper) {
    test.netherRegionsAndCompass(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 600, environment = "overworldodds_test:default")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 600)
*///?}
  public void switchedOffLeavesTheWorldAlone(GameTestHelper helper) {
    test.switchedOffLeavesTheWorldAlone(helper);
  }

}
