package dev.cjber.overworldodds.forge;

import dev.cjber.overworldodds.OverworldOdds;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

/** Forge entrypoint: registers content, then hooks enabled features into play. */
@Mod(OverworldOdds.MOD_ID)
public final class OverworldOddsForge {
  @SuppressWarnings("removal")
  public OverworldOddsForge() {
    IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
    ForgePlatform platform = new ForgePlatform(modBus);
    OverworldOdds.init(platform);
    OverworldOdds.registerContent();
    platform.runAfterContentRegistered(OverworldOdds::enableFeatures);
    if (FMLEnvironment.dist == Dist.CLIENT) {
      ForgeClient.init(modBus, new ForgeClientPlatform());
    }
  }
}
