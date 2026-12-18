package dev.cjber.overworldodds.gametest.forge;

import net.minecraft.gametest.framework.GameTestHelper;

@net.minecraftforge.gametest.PrefixGameTestTemplate(false)
public final class FortWorldgenTests {
  private final dev.cjber.overworldodds.gametest.holdfasts.FortWorldgenTests test =
      new dev.cjber.overworldodds.gametest.holdfasts.FortWorldgenTests();

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void fortsUseTheDeclaredSpacing(GameTestHelper helper) {
    test.fortsUseTheDeclaredSpacing(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void hillFortGeneratesNearSpawnOnFixedSeed(GameTestHelper helper) {
    test.hillFortGeneratesNearSpawnOnFixedSeed(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void plainsFortGeneratesNearSpawnOnFixedSeed(GameTestHelper helper) {
    test.plainsFortGeneratesNearSpawnOnFixedSeed(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void fortCacheHoldsModestSupplies(GameTestHelper helper) {
    test.fortCacheHoldsModestSupplies(helper);
  }

  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
  public void fortsLoadOnlyWhileSwitchedOn(GameTestHelper helper) {
    test.fortsLoadOnlyWhileSwitchedOn(helper);
  }
}
