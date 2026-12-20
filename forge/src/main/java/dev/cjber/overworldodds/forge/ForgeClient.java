package dev.cjber.overworldodds.forge;

import dev.cjber.overworldodds.client.OverworldOddsClient;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;

final class ForgeClient {
  private ForgeClient() {}

  static void init(IEventBus modBus, ForgeClientPlatform platform) {
    OverworldOddsClient.init(platform);
    modBus.addListener((EntityRenderersEvent.RegisterRenderers event) ->
        platform.renderers().forEach(registration -> registration.accept(event)));
    modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) ->
        platform.layers().forEach(registration -> registration.accept(event)));
  }
}
