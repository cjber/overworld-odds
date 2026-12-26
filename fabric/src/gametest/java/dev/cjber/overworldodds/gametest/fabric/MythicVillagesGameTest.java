package dev.cjber.overworldodds.gametest.fabric;

import net.minecraft.gametest.framework.GameTestHelper;

public final class MythicVillagesGameTest {
//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:mythic_villages_content")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "mythic_villages_content")
*///?}
  public void allCulturesHaveDistinctRegisteredContent(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.allCulturesHaveDistinctRegisteredContent(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:mythic_villages_content")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "mythic_villages_content")
*///?}
  public void mythicRecipesUnlockInLimitedCrafting(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.mythicRecipesUnlockInLimitedCrafting(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:mythic_villages_traits")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "mythic_villages_traits")
*///?}
  public void guardianTraitsMatchTheReadme(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.guardianTraitsMatchTheReadme(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:mythic_villages_kitsune")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "mythic_villages_kitsune")
*///?}
  public void kitsuneTeleportsWhenHurt(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.kitsuneTeleportsWhenHurt(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:mythic_villages_sphinx")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "mythic_villages_sphinx")
*///?}
  public void sphinxWeakensItsTarget(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.sphinxWeakensItsTarget(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:mythic_villages_drops")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "mythic_villages_drops")
*///?}
  public void mythicCreatureDropsItsCultureTrophy(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.mythicCreatureDropsItsCultureTrophy(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:mythic_villages_coins")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "mythic_villages_coins")
*///?}
  public void mythicCreatureDropsCoins(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.mythicCreatureDropsCoins(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:mythic_villages_bossbar")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "mythic_villages_bossbar")
*///?}
  public void guardianBossBarTracksHealth(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.guardianBossBarTracksHealth(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:mythic_villages_bossbar_leave")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "mythic_villages_bossbar_leave")
*///?}
  public void guardianBossBarLeavesWithThePlayer(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.guardianBossBarLeavesWithThePlayer(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:mythic_villages_leash")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "mythic_villages_leash")
*///?}
  public void guardianKeepsAndRemembersItsHome(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.guardianKeepsAndRemembersItsHome(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:default")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100)
*///?}
  public void ironGolemsLeaveGuardiansAlone(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.ironGolemsLeaveGuardiansAlone(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:mythic_villages_placement")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "mythic_villages_placement")
*///?}
  public void villagesShareOnePlacement(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.villagesShareOnePlacement(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:mythic_villages_off")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "mythic_villages_off")
*///?}
  public void switchedOffNoVillagesAndNoMapTrades(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.switchedOffNoVillagesAndNoMapTrades(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:mythic_villages_content")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "mythic_villages_content")
*///?}
  public void merchantsHaveTranslatedNames(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.merchantsHaveTranslatedNames(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.STALL_TIMEOUT_TICKS, environment = "overworldodds_test:mythic_villages_stalls")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.STALL_TIMEOUT_TICKS, batch = "mythic_villages_stalls")
*///?}
  public void villagersTakeMarketStalls(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.villagersTakeMarketStalls(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:mythic_villages_content")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "mythic_villages_content")
*///?}
  public void stallsHireOnlyWhileSwitchedOn(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.stallsHireOnlyWhileSwitchedOn(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.MAP_TIMEOUT_TICKS, environment = "overworldodds_test:mythic_villages_maps")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.MAP_TIMEOUT_TICKS, batch = "mythic_villages_maps")
*///?}
  public void apprenticeMapSearchDoesNotBlockTheServer(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.apprenticeMapSearchDoesNotBlockTheServer(helper);
  }

//? if >=1.21.11 {
  @net.fabricmc.fabric.api.gametest.v1.GameTest(maxTicks = 100, environment = "overworldodds_test:mythic_villages_maps")
//?} else {
/*  @net.minecraft.gametest.framework.GameTest(template = "fabric-gametest-api-v1:empty", timeoutTicks = 100, batch = "mythic_villages_maps")
*///?}
  public void merchantsSellMapsToTheNextCulture(GameTestHelper helper) {
    dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.merchantsSellMapsToTheNextCulture(helper);
  }

}
