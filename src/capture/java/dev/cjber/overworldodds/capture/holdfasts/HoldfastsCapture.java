package dev.cjber.overworldodds.capture.holdfasts;

import dev.cjber.overworldodds.capture.Capture;
import dev.cjber.overworldodds.capture.CaptureKit;
import dev.cjber.overworldodds.capture.Step;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

/**
 * A hill fort and a plains fort placed on a flat world with {@code /place structure}, shot from
 * outside, then the cache chest in the hill fort's lean-to from the yard.
 */
public final class HoldfastsCapture implements Capture {
  /** Chunk origins of the two forts; a placed fort is centred on the middle of its chunk. */
  private static final int HILL_X = 0;

  private static final int PLAINS_X = 96;
  private static final int CENTRE = 8;
  private static final int RADIUS = 8;

  private int ground;
  private BlockPos chest;

  @Override
  public List<Step> steps() {
    return List.of(
        Step.run("place", this::place, 120),
        Step.shot("holdfasts-hill-fort.png", client -> outside(client, HILL_X), 100),
        Step.shot("holdfasts-plains-fort.png", client -> outside(client, PLAINS_X), 100),
        Step.shot("holdfasts-cache-chest.png", this::inside, 60));
  }

  private void place(Minecraft client) {
    ground = CaptureKit.surface(client.getSingleplayerServer().overworld(), HILL_X, 0);
    CaptureKit.server(
        client,
        "time set noon",
        "weather clear",
        "gamerule doDaylightCycle false",
        "gamerule doMobSpawning false",
        "tp @a " + CENTRE + " " + ground + " " + (CENTRE + 30),
        "place structure overworldodds:holdfasts/hill_fort " + HILL_X + " " + ground + " 0",
        "tp @a " + (PLAINS_X + CENTRE) + " " + ground + " " + (CENTRE + 30),
        "place structure overworldodds:holdfasts/plains_fort " + PLAINS_X + " " + ground + " 0");
    chest = findChest(client);
  }

  /** The hill fort's cache chest, wherever the placement rotated its lean-to. */
  private BlockPos findChest(Minecraft client) {
    ServerLevel level = client.getSingleplayerServer().overworld();
    BlockPos[] found = new BlockPos[1];
    client
        .getSingleplayerServer()
        .executeBlocking(() -> {
          for (BlockPos pos :
              BlockPos.betweenClosed(
                  HILL_X, ground, 0, HILL_X + 2 * CENTRE, ground + 6, 2 * CENTRE)) {
            if (level.getBlockState(pos).is(Blocks.CHEST)) found[0] = pos.immutable();
          }
        });
    if (found[0] == null) throw new IllegalStateException("no cache chest in the hill fort");
    return found[0];
  }

  /** From outside the south-east corner, looking across the fort at an angle. */
  private static void outside(Minecraft client, int originX) {
    int y = CaptureKit.surface(client.getSingleplayerServer().overworld(), originX, 0);
    CaptureKit.server(
        client,
        CaptureKit.look(
            originX + CENTRE + 17, y + 9, CENTRE + 24, originX + CENTRE, y + 2, CENTRE));
  }

  /** From the middle of the yard, looking at the chest under the lean-to. */
  private void inside(Minecraft client) {
    double towardX = Integer.signum(HILL_X + CENTRE - chest.getX());
    double towardZ = Integer.signum(CENTRE - chest.getZ());
    double length = Math.hypot(towardX, towardZ);
    double fromX = chest.getX() + 0.5 + towardX / length * 4.5;
    double fromZ = chest.getZ() + 0.5 + towardZ / length * 4.5;
    CaptureKit.server(
        client,
        CaptureKit.look(
            fromX,
            chest.getY() + 1.7,
            fromZ,
            chest.getX() + 0.5,
            chest.getY() + 0.4,
            chest.getZ() + 0.5));
  }
}
