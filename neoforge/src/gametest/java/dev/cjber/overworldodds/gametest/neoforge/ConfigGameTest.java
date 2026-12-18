package dev.cjber.overworldodds.gametest.neoforge;

import net.minecraft.gametest.framework.GameTestHelper;

//? if <1.21.11 {
/*@net.neoforged.neoforge.gametest.PrefixGameTestTemplate(false)
*///?}
public final class ConfigGameTest {
  private final dev.cjber.overworldodds.gametest.ConfigGameTest test = new dev.cjber.overworldodds.gametest.ConfigGameTest();

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
*///?}
  public void configListsEveryFeature(GameTestHelper helper) {
    test.configListsEveryFeature(helper);
  }

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
*///?}
  public void onlyRegionalResourcesIsOffByDefault(GameTestHelper helper) {
    test.onlyRegionalResourcesIsOffByDefault(helper);
  }

}
