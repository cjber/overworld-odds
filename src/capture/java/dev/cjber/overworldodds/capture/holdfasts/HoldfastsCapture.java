package dev.cjber.overworldodds.capture.holdfasts;

import net.minecraft.util.Mth;
import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.capture.Capture;
import dev.cjber.overworldodds.capture.CaptureKit;
import dev.cjber.overworldodds.capture.Sites;
import dev.cjber.overworldodds.capture.Step;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.DoublePredicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * A hill fort and a plains fort as world generation places them, the plains fort against the
 * sunrise, then the cache chest in its lean-to.
 */
public final class HoldfastsCapture implements Capture {
  private static final int WAIT = 400;

  private Sites.Site fort;

  @Override
  public List<Step> steps() {
    List<Step> steps = new ArrayList<>();
    steps.addAll(
        outside("hill_fort", List.of(Biomes.MEADOW, Biomes.WINDSWEPT_HILLS), client -> {}));
    steps.addAll(
        outside(
            "plains_fort", List.of(Biomes.PLAINS, Biomes.SUNFLOWER_PLAINS), this::sunriseSkyline));
    steps.add(Step.shot("holdfasts-cache-chest.png", this::chest, 100));
    return steps;
  }

  private List<Step> outside(
      String id, List<ResourceKey<Biome>> biomes, Consumer<Minecraft> framing) {
    return List.of(
        Step.run(
            "find " + id,
            client -> {
              IntegratedServer server = client.getSingleplayerServer();
              server.executeBlocking(() -> {
                CaptureKit.calm(server, 4000);
                fort =
                    Sites.structure(
                        server.overworld(),
                        OverworldOdds.id("holdfasts/" + id),
                        biomes,
                        (level, start) -> skyline(level, Sites.bounds(start), x -> true));
                CaptureKit.look(server, fort.view().eye(), fort.view().at());
              });
            },
            WAIT),
        Step.shot("holdfasts-" + id.replace('_', '-') + ".png", framing, 150));
  }

  /** The fort against the sunrise, from the west of it. */
  private void sunriseSkyline(Minecraft client) {
    IntegratedServer server = client.getSingleplayerServer();
    server.executeBlocking(() -> {
      Sites.View view = skyline(server.overworld(), fort.box(), x -> x > 0);
      CaptureKit.lowSun(server, view, 250);
      CaptureKit.look(server, view.eye(), view.at());
    });
  }

  /** The fort from the low ground below it, against the sky. */
  private static Sites.View skyline(ServerLevel level, BoundingBox box, DoublePredicate looking) {
    AABB fort = AABB.of(box);
    Sites.load(level, fort.inflate(56));
    Vec3 at = fort.getCenter();
    return Sites.lowSun(
        level,
        at,
        new double[] {16, 19, 22, 25},
        new double[] {1.8, 3},
        looking,
        eye -> {
          double share = Sites.share(level, eye, fort) * Sites.foreground(level, eye, at, 0.5);
          if (share < 0.3) return 0;
          Vec3 line = at.subtract(eye).multiply(1, 0, 1).normalize();
          double side = Math.max(fort.getXsize(), fort.getZsize());
          int sky = 0;
          for (int right = -2; right <= 2; right++) {
            Vec3 over =
                new Vec3(
                    at.x - line.z * right * side / 2,
                    right == 0 ? fort.maxY + 1 : fort.minY + 5,
                    at.z + line.x * right * side / 2);
            Vec3 far = eye.add(over.subtract(eye).normalize().scale(110));
            if (Sites.clip(level, eye, far).getType() == HitResult.Type.MISS) sky++;
          }
          double below = Mth.clamp((fort.minY + 3 - eye.y) / 6, 0.1, 1);
          // Water between the camera and the fort fills the foreground with nothing.
          int dry = 0;
          for (int step = 1; step <= 8; step++) {
            Vec3 ground = eye.add(at.subtract(eye).scale(step / 10.0));
            int x = (int) Math.floor(ground.x);
            int z = (int) Math.floor(ground.z);
            BlockPos top = new BlockPos(x, CaptureKit.surface(level, x, z) - 1, z);
            if (level.getFluidState(top).isEmpty()) dry++;
          }
          return share * (sky / 5.0) * below * Math.pow(dry / 8.0, 2);
        });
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
