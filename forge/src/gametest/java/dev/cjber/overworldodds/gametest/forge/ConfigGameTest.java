package dev.cjber.overworldodds.gametest.forge;

import net.minecraft.gametest.framework.GameTestHelper;

@net.minecraftforge.gametest.PrefixGameTestTemplate(false)
public final class ConfigGameTest {
  private final dev.cjber.overworldodds.gametest.ConfigGameTest test =
      new dev.cjber.overworldodds.gametest.ConfigGameTest();

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void configListsEveryFeature(GameTestHelper helper) {
    test.configListsEveryFeature(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void onlyRegionalResourcesIsOffByDefault(GameTestHelper helper) {
    test.onlyRegionalResourcesIsOffByDefault(helper);
  }
}
