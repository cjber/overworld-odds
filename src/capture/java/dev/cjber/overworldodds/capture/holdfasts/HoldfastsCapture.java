package dev.cjber.overworldodds.capture.holdfasts;

import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.capture.Capture;
import dev.cjber.overworldodds.capture.CaptureKit;
import dev.cjber.overworldodds.capture.Sites;
import dev.cjber.overworldodds.capture.Step;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/**
 * A hill fort and a plains fort as world generation places them, each from outside, then the cache
 * chest in the plains fort's lean-to.
 */
public final class HoldfastsCapture implements Capture {
  private static final int WAIT = 400;

  private Sites.Site fort;

  @Override
  public List<Step> steps() {
    List<Step> steps = new ArrayList<>();
    steps.addAll(outside("hill_fort", List.of(Biomes.MEADOW, Biomes.WINDSWEPT_HILLS)));
    steps.addAll(outside("plains_fort", List.of(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS)));
    steps.add(Step.shot("holdfasts-cache-chest.png", this::chest, 100));
    return steps;
  }

  private List<Step> outside(String id, List<ResourceKey<Biome>> biomes) {
    return List.of(
        Step.run(
            "find " + id,
            client -> {
              IntegratedServer server = client.getSingleplayerServer();
              server.executeBlocking(() -> {
                CaptureKit.calm(server, 4000);
                fort =
                    Sites.structure(
                        server.overworld(), OverworldOdds.id("holdfasts/" + id), biomes);
                CaptureKit.look(server, fort.view().eye(), fort.centre());
              });
            },
            WAIT),
        Step.shot("holdfasts-" + id.replace('_', '-') + ".png", client -> {}, 20));
  }

  private void chest(Minecraft client) {
    IntegratedServer server = client.getSingleplayerServer();
    server.executeBlocking(() -> {
      ServerLevel level = server.overworld();
      AABB chest = new AABB(Sites.find(level, fort.box(), Blocks.CHEST));
      CaptureKit.look(
          server, Sites.viewpoint(level, chest, 3.5, 1.2, false).eye(), chest.getCenter());
    });
  }
}
