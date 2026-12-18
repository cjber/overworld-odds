package dev.cjber.overworldodds.gametest.fabric;

import net.minecraft.gametest.framework.GameTestHelper;

public final class FortTemplateTests {
  private final dev.cjber.overworldodds.gametest.holdfasts.FortTemplateTests test = new dev.cjber.overworldodds.gametest.holdfasts.FortTemplateTests();

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:default", structure = "overworldodds:holdfasts/hill_fort")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "overworldodds:holdfasts/hill_fort", timeoutTicks = 100)
*///?}
  public void hillFortWallsResistBlasts(GameTestHelper helper) {
    test.hillFortWallsResistBlasts(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:default", structure = "overworldodds:holdfasts/plains_fort")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "overworldodds:holdfasts/plains_fort", timeoutTicks = 100)
*///?}
  public void plainsFortWallsResistBlasts(GameTestHelper helper) {
    test.plainsFortWallsResistBlasts(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:default", structure = "overworldodds:holdfasts/hill_fort")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "overworldodds:holdfasts/hill_fort", timeoutTicks = 100)
*///?}
  public void hillFortSlitsSeeOut(GameTestHelper helper) {
    test.hillFortSlitsSeeOut(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:default", structure = "overworldodds:holdfasts/plains_fort")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "overworldodds:holdfasts/plains_fort", timeoutTicks = 100)
*///?}
  public void plainsFortSlitsSeeOut(GameTestHelper helper) {
    test.plainsFortSlitsSeeOut(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:default", structure = "overworldodds:holdfasts/hill_fort")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "overworldodds:holdfasts/hill_fort", timeoutTicks = 100)
*///?}
  public void hillFortStepReachableFromGate(GameTestHelper helper) {
    test.hillFortStepReachableFromGate(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:default", structure = "overworldodds:holdfasts/plains_fort")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "overworldodds:holdfasts/plains_fort", timeoutTicks = 100)
*///?}
  public void plainsFortStepReachableFromGate(GameTestHelper helper) {
    test.plainsFortStepReachableFromGate(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:default", structure = "overworldodds:holdfasts/hill_fort")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "overworldodds:holdfasts/hill_fort", timeoutTicks = 100)
*///?}
  public void hillFortIsUnmannedWithOneCache(GameTestHelper helper) {
    test.hillFortIsUnmannedWithOneCache(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:default", structure = "overworldodds:holdfasts/plains_fort")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "overworldodds:holdfasts/plains_fort", timeoutTicks = 100)
*///?}
  public void plainsFortIsUnmannedWithOneCache(GameTestHelper helper) {
    test.plainsFortIsUnmannedWithOneCache(helper);
  }

}
