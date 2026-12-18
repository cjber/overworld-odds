package dev.cjber.overworldodds.gametest.fabric;

import net.minecraft.gametest.framework.GameTestHelper;

public final class FortWorldgenTests {
  private final dev.cjber.overworldodds.gametest.holdfasts.FortWorldgenTests test = new dev.cjber.overworldodds.gametest.holdfasts.FortWorldgenTests();

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:default")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
*///?}
  public void fortsUseTheDeclaredSpacing(GameTestHelper helper) {
    test.fortsUseTheDeclaredSpacing(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:default")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
*///?}
  public void hillFortGeneratesNearSpawnOnFixedSeed(GameTestHelper helper) {
    test.hillFortGeneratesNearSpawnOnFixedSeed(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:default")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
*///?}
  public void plainsFortGeneratesNearSpawnOnFixedSeed(GameTestHelper helper) {
    test.plainsFortGeneratesNearSpawnOnFixedSeed(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:default")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
*///?}
  public void fortCacheHoldsModestSupplies(GameTestHelper helper) {
    test.fortCacheHoldsModestSupplies(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:default")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
*///?}
  public void fortsLoadOnlyWhileSwitchedOn(GameTestHelper helper) {
    test.fortsLoadOnlyWhileSwitchedOn(helper);
  }

}
