package dev.cjber.overworldodds.gametest.neoforge;

import net.minecraft.gametest.framework.GameTestHelper;

//? if <1.21.11 {
/*@net.neoforged.neoforge.gametest.PrefixGameTestTemplate(false)
*///?}
public final class MythicVillagesGameTest {
//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100, batch = "mythic_villages_content")
*///?}
  public void allCulturesHaveDistinctRegisteredContent(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.allCulturesHaveDistinctRegisteredContent(helper);
  }

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100, batch = "mythic_villages_content")
*///?}
  public void mythicRecipesUnlockInLimitedCrafting(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.mythicRecipesUnlockInLimitedCrafting(helper);
  }

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100, batch = "mythic_villages_traits")
*///?}
  public void guardianTraitsMatchTheReadme(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.guardianTraitsMatchTheReadme(helper);
  }

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100, batch = "mythic_villages_kitsune")
*///?}
  public void kitsuneTeleportsWhenHurt(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.kitsuneTeleportsWhenHurt(helper);
  }

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100, batch = "mythic_villages_sphinx")
*///?}
  public void sphinxWeakensItsTarget(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.sphinxWeakensItsTarget(helper);
  }

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100, batch = "mythic_villages_drops")
*///?}
  public void mythicCreatureDropsItsCultureTrophy(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.mythicCreatureDropsItsCultureTrophy(helper);
  }

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100, batch = "mythic_villages_coins")
*///?}
  public void mythicCreatureDropsCoins(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.mythicCreatureDropsCoins(helper);
  }

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100, batch = "mythic_villages_bossbar")
*///?}
  public void guardianBossBarTracksHealth(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.guardianBossBarTracksHealth(helper);
  }

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100, batch = "mythic_villages_bossbar_leave")
*///?}
  public void guardianBossBarLeavesWithThePlayer(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.guardianBossBarLeavesWithThePlayer(helper);
  }

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100, batch = "mythic_villages_leash")
*///?}
  public void guardianKeepsAndRemembersItsHome(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.guardianKeepsAndRemembersItsHome(helper);
  }

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100)
*///?}
  public void ironGolemsLeaveGuardiansAlone(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.ironGolemsLeaveGuardiansAlone(helper);
  }

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100, batch = "mythic_villages_placement")
*///?}
  public void villagesShareOnePlacement(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.villagesShareOnePlacement(helper);
  }

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100, batch = "mythic_villages_off")
*///?}
  public void switchedOffNoVillagesAndNoMapTrades(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.switchedOffNoVillagesAndNoMapTrades(helper);
  }

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100, batch = "mythic_villages_content")
*///?}
  public void merchantsHaveTranslatedNames(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.merchantsHaveTranslatedNames(helper);
  }

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.STALL_TIMEOUT_TICKS, batch = "mythic_villages_stalls")
*///?}
  public void villagersTakeMarketStalls(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.villagersTakeMarketStalls(helper);
  }

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100, batch = "mythic_villages_content")
*///?}
  public void stallsHireOnlyWhileSwitchedOn(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.stallsHireOnlyWhileSwitchedOn(helper);
  }

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.MAP_TIMEOUT_TICKS, batch = "mythic_villages_maps")
*///?}
  public void apprenticeMapSearchDoesNotBlockTheServer(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.apprenticeMapSearchDoesNotBlockTheServer(helper);
  }

//? if <1.21.11 {
/*  @net.minecraft.gametest.framework.GameTest(template = "empty", timeoutTicks = 100, batch = "mythic_villages_maps")
*///?}
  public void merchantsSellMapsToTheNextCulture(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.merchantsSellMapsToTheNextCulture(helper);
  }

}
