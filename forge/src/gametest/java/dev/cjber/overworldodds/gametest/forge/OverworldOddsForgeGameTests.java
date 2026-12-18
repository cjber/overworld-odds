package dev.cjber.overworldodds.gametest.forge;

import net.minecraftforge.event.RegisterGameTestsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod("overworldodds_test")
public final class OverworldOddsForgeGameTests {
  @SuppressWarnings("removal")
  public OverworldOddsForgeGameTests() {
    IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
    modBus.addListener(this::onRegisterGameTests);
  }

  private void onRegisterGameTests(RegisterGameTestsEvent event) {
    event.register(ConfigGameTest.class);
    event.register(GhostsGameTest.class);
    event.register(FortTemplateTests.class);
    event.register(FortWorldgenTests.class);
    event.register(MythicVillagesGameTest.class);
    event.register(RelicGameTest.class);
    event.register(VillageWorldgenTests.class);
    event.register(RegionalGameTest.class);
    event.register(RetrogenGameTest.class);
    event.register(ZombieGolemsGameTest.class);
  }
}
