package dev.cjber.overworldodds.neoforge;

import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.client.OverworldOddsClient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;

/** NeoForge entrypoint: registers content, then hooks enabled features into play. */
@Mod(OverworldOdds.MOD_ID)
public final class OverworldOddsNeoForge {
  public OverworldOddsNeoForge(IEventBus modBus) {
    NeoForgePlatform platform = new NeoForgePlatform(modBus);
    OverworldOdds.init(platform);
    OverworldOdds.registerContent();
    platform.runAfterContentRegistered(OverworldOdds::enableFeatures);
//? if >=1.21.11 {
    if (FMLEnvironment.getDist().isClient()) {
//?} else {
/*    if (FMLEnvironment.dist.isClient()) {
*///?}
      NeoForgeClient.init(modBus, platform);
    }
  }
}
