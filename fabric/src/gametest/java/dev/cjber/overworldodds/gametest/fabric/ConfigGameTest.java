package dev.cjber.overworldodds.gametest.fabric;

import net.minecraft.gametest.framework.GameTestHelper;

public final class ConfigGameTest {
  private final dev.cjber.overworldodds.gametest.ConfigGameTest test = new dev.cjber.overworldodds.gametest.ConfigGameTest();

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:default")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
*///?}
  public void configListsEveryFeature(GameTestHelper helper) {
    test.configListsEveryFeature(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:default")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
*///?}
  public void onlyRegionalResourcesIsOffByDefault(GameTestHelper helper) {
    test.onlyRegionalResourcesIsOffByDefault(helper);
  }

}
