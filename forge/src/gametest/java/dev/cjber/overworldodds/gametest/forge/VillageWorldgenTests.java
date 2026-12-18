package dev.cjber.overworldodds.gametest.forge;

import net.minecraft.gametest.framework.GameTestHelper;

@net.minecraftforge.gametest.PrefixGameTestTemplate(false)
public final class VillageWorldgenTests {
  private final dev.cjber.overworldodds.gametest.mythicvillages.VillageWorldgenTests test =
      new dev.cjber.overworldodds.gametest.mythicvillages.VillageWorldgenTests();

  @net.minecraft.gametest.framework.GameTest(
      template = "empty",
      timeoutTicks = 100,
      batch = "mythic_villages_pieces")
  public void everyPieceIsReachableAndValid(GameTestHelper helper) {
    test.everyPieceIsReachableAndValid(helper);
  }

  @net.minecraft.gametest.framework.GameTest(
      template = "empty",
      timeoutTicks = 400,
      batch = "mythic_villages_seeds")
  public void villagesAreCompleteAndVariedOnSeveralSeeds(GameTestHelper helper) {
    test.villagesAreCompleteAndVariedOnSeveralSeeds(helper);
  }

  @net.minecraft.gametest.framework.GameTest(
      template = "empty",
      timeoutTicks = 100,
      batch = "mythic_villages_toggle")
  public void aCultureSwitchedOffDoesNotGenerate(GameTestHelper helper) {
    test.aCultureSwitchedOffDoesNotGenerate(helper);
  }

  @net.minecraft.gametest.framework.GameTest(
      template = "empty",
      timeoutTicks = 1200,
      batch = "mythic_villages_flat")
  public void villagesStandOnFlatGround(GameTestHelper helper) {
    test.villagesStandOnFlatGround(helper);
  }

  @net.minecraft.gametest.framework.GameTest(
      template = "empty",
      timeoutTicks = 1200,
      batch = "mythic_villages_hills")
  public void villagesStandOnNaturalGround(GameTestHelper helper) {
    test.villagesStandOnNaturalGround(helper);
  }
}
