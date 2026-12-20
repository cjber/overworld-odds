package dev.cjber.overworldodds.neoforge;

import dev.cjber.overworldodds.client.OverworldOddsClient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
//? if >=26.4.1 {
/*import net.neoforged.neoforge.registries.RegisterEvent;
*///?}

final class NeoForgeClient {
  private NeoForgeClient() {}

  static void init(IEventBus modBus, NeoForgeClientPlatform platform) {
    OverworldOddsClient.init(platform);
//? if >=26.4.1 {
/*    modBus.addListener(
        RegisterEvent.class,
        event ->
            platform.renderers().forEach(registration -> registration.accept(event)));
*///?} else {
    modBus.addListener(
        EntityRenderersEvent.RegisterRenderers.class,
        event -> platform.renderers().forEach(registration -> registration.accept(event)));
//?}
    modBus.addListener(
        EntityRenderersEvent.RegisterLayerDefinitions.class,
        event -> platform.layers().forEach(registration -> registration.accept(event)));
  }
}
