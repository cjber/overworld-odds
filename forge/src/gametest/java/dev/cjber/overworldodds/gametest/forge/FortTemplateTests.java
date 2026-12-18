package dev.cjber.overworldodds.gametest.forge;

import net.minecraft.gametest.framework.GameTestHelper;

@net.minecraftforge.gametest.PrefixGameTestTemplate(false)
public final class FortTemplateTests {
  private final dev.cjber.overworldodds.gametest.holdfasts.FortTemplateTests test =
      new dev.cjber.overworldodds.gametest.holdfasts.FortTemplateTests();

  @net.minecraft.gametest.framework.GameTest(
      template = "holdfasts/hill_fort",
      templateNamespace = "overworldodds",
      timeoutTicks = 100)
  public void hillFortWallsResistBlasts(GameTestHelper helper) {
    test.hillFortWallsResistBlasts(helper);
  }

  @net.minecraft.gametest.framework.GameTest(
      template = "holdfasts/plains_fort",
      templateNamespace = "overworldodds",
      timeoutTicks = 100)
  public void plainsFortWallsResistBlasts(GameTestHelper helper) {
    test.plainsFortWallsResistBlasts(helper);
  }

  @net.minecraft.gametest.framework.GameTest(
      template = "holdfasts/hill_fort",
      templateNamespace = "overworldodds",
      timeoutTicks = 100)
  public void hillFortSlitsSeeOut(GameTestHelper helper) {
    test.hillFortSlitsSeeOut(helper);
  }

  @net.minecraft.gametest.framework.GameTest(
      template = "holdfasts/plains_fort",
      templateNamespace = "overworldodds",
      timeoutTicks = 100)
  public void plainsFortSlitsSeeOut(GameTestHelper helper) {
    test.plainsFortSlitsSeeOut(helper);
  }

  @net.minecraft.gametest.framework.GameTest(
      template = "holdfasts/hill_fort",
      templateNamespace = "overworldodds",
      timeoutTicks = 100)
  public void hillFortStepReachableFromGate(GameTestHelper helper) {
    test.hillFortStepReachableFromGate(helper);
  }

  @net.minecraft.gametest.framework.GameTest(
      template = "holdfasts/plains_fort",
      templateNamespace = "overworldodds",
      timeoutTicks = 100)
  public void plainsFortStepReachableFromGate(GameTestHelper helper) {
    test.plainsFortStepReachableFromGate(helper);
  }

  @net.minecraft.gametest.framework.GameTest(
      template = "holdfasts/hill_fort",
      templateNamespace = "overworldodds",
      timeoutTicks = 100)
  public void hillFortIsUnmannedWithOneCache(GameTestHelper helper) {
    test.hillFortIsUnmannedWithOneCache(helper);
  }

  @net.minecraft.gametest.framework.GameTest(
      template = "holdfasts/plains_fort",
      templateNamespace = "overworldodds",
      timeoutTicks = 100)
  public void plainsFortIsUnmannedWithOneCache(GameTestHelper helper) {
    test.plainsFortIsUnmannedWithOneCache(helper);
  }
}
