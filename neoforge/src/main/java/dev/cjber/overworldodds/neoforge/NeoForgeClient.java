package dev.cjber.overworldodds.neoforge;

import dev.cjber.overworldodds.client.OverworldOddsClient;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

final class NeoForgeClient {
  private NeoForgeClient() {}

  static void init(IEventBus modBus, NeoForgePlatform platform) {
    OverworldOddsClient.init();
//? if <26.4.1 {
    modBus.addListener(
        EntityRenderersEvent.RegisterRenderers.class,
        event -> platform.renderers().forEach(registration -> registration.accept(event)));
//?}
    modBus.addListener(
        EntityRenderersEvent.RegisterLayerDefinitions.class,
        event -> platform.layers().forEach(registration -> registration.accept(event)));
  }
}
