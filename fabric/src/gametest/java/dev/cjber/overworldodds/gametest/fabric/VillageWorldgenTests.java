package dev.cjber.overworldodds.gametest.fabric;

import net.minecraft.gametest.framework.GameTestHelper;

public final class VillageWorldgenTests {
  private final dev.cjber.overworldodds.gametest.mythicvillages.VillageWorldgenTests test = new dev.cjber.overworldodds.gametest.mythicvillages.VillageWorldgenTests();

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:mythic_villages_pieces")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "mythic_villages_pieces")
*///?}
  public void everyPieceIsReachableAndValid(GameTestHelper helper) {
    test.everyPieceIsReachableAndValid(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 400, environment = "overworldodds_test:mythic_villages_seeds")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 400, batch = "mythic_villages_seeds")
*///?}
  public void villagesAreCompleteAndVariedOnSeveralSeeds(GameTestHelper helper) {
    test.villagesAreCompleteAndVariedOnSeveralSeeds(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:mythic_villages_toggle")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "mythic_villages_toggle")
*///?}
  public void aCultureSwitchedOffDoesNotGenerate(GameTestHelper helper) {
    test.aCultureSwitchedOffDoesNotGenerate(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 1200, environment = "overworldodds_test:mythic_villages_flat")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 1200, batch = "mythic_villages_flat")
*///?}
  public void villagesStandOnFlatGround(GameTestHelper helper) {
    test.villagesStandOnFlatGround(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 1200, environment = "overworldodds_test:mythic_villages_hills")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 1200, batch = "mythic_villages_hills")
*///?}
  public void villagesStandOnNaturalGround(GameTestHelper helper) {
    test.villagesStandOnNaturalGround(helper);
  }

}
