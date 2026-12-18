package dev.cjber.overworldodds.gametest.neoforge;

import net.minecraft.gametest.framework.GameTestHelper;

//? if <1.21.11 {
/*@net.neoforged.neoforge.gametest.PrefixGameTestTemplate(false)
*///?}
public final class FortTemplateTests {
  private final dev.cjber.overworldodds.gametest.holdfasts.FortTemplateTests test = new dev.cjber.overworldodds.gametest.holdfasts.FortTemplateTests();

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "holdfasts/hill_fort", templateNamespace = "overworldodds", timeoutTicks = 100)
*///?}
  public void hillFortWallsResistBlasts(GameTestHelper helper) {
    test.hillFortWallsResistBlasts(helper);
  }

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "holdfasts/plains_fort", templateNamespace = "overworldodds", timeoutTicks = 100)
*///?}
  public void plainsFortWallsResistBlasts(GameTestHelper helper) {
    test.plainsFortWallsResistBlasts(helper);
  }

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "holdfasts/hill_fort", templateNamespace = "overworldodds", timeoutTicks = 100)
*///?}
  public void hillFortSlitsSeeOut(GameTestHelper helper) {
    test.hillFortSlitsSeeOut(helper);
  }

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "holdfasts/plains_fort", templateNamespace = "overworldodds", timeoutTicks = 100)
*///?}
  public void plainsFortSlitsSeeOut(GameTestHelper helper) {
    test.plainsFortSlitsSeeOut(helper);
  }

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "holdfasts/hill_fort", templateNamespace = "overworldodds", timeoutTicks = 100)
*///?}
  public void hillFortStepReachableFromGate(GameTestHelper helper) {
    test.hillFortStepReachableFromGate(helper);
  }

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "holdfasts/plains_fort", templateNamespace = "overworldodds", timeoutTicks = 100)
*///?}
  public void plainsFortStepReachableFromGate(GameTestHelper helper) {
    test.plainsFortStepReachableFromGate(helper);
  }

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "holdfasts/hill_fort", templateNamespace = "overworldodds", timeoutTicks = 100)
*///?}
  public void hillFortIsUnmannedWithOneCache(GameTestHelper helper) {
    test.hillFortIsUnmannedWithOneCache(helper);
  }

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "holdfasts/plains_fort", templateNamespace = "overworldodds", timeoutTicks = 100)
*///?}
  public void plainsFortIsUnmannedWithOneCache(GameTestHelper helper) {
    test.plainsFortIsUnmannedWithOneCache(helper);
  }

}
