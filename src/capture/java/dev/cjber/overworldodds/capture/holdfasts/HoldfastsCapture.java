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
 * A hill fort and a plains fort placed on a flat world with {@code /place template}, shot from
 * outside, then the cache chest in the hill fort's lean-to from the yard. The templates are the
 * ones world generation places, so the shots show what a player finds.
 */
public final class HoldfastsCapture implements Capture {
  private static final int HILL_X = 0;
  private static final int PLAINS_X = 48;
  private static final int SIZE = 17;
  private static final int CENTRE = SIZE / 2;

  private int ground;
  private BlockPos chest;

  @Override
  public List<Step> steps() {
    return List.of(
        Step.run("hill", client -> place(client, "hill_fort", HILL_X), 80),
        Step.run("plains", client -> place(client, "plains_fort", PLAINS_X), 80),
        Step.shot("holdfasts-hill-fort.png", client -> outside(client, HILL_X), 80),
        Step.shot("holdfasts-plains-fort.png", client -> outside(client, PLAINS_X), 80),
        Step.shot("holdfasts-cache-chest.png", this::inside, 60));
  }

  /** Loads the chunks around the fort by standing next to it, then pastes its template. */
  private void place(Minecraft client, String fort, int originX) {
    ground = CaptureKit.surface(client.getSingleplayerServer().overworld(), originX, 0);
    CaptureKit.server(
        client,
        "time set noon",
        "weather clear",
        "gamerule doDaylightCycle false",
        "gamerule doMobSpawning false",
        "forceload add " + originX + " 0 " + (originX + SIZE) + " " + SIZE,
        "tp @a " + (originX + CENTRE) + " " + ground + " " + (SIZE + 12),
        "place template overworldodds:holdfasts/"
            + fort
            + " "
            + originX
            + " "
            + (ground - 1)
            + " 0");
  }

  /** The hill fort's cache chest, wherever the lean-to is. */
  private BlockPos findChest(Minecraft client) {
    ServerLevel level = client.getSingleplayerServer().overworld();
    BlockPos[] found = new BlockPos[1];
    client
        .getSingleplayerServer()
        .executeBlocking(() -> {
          for (BlockPos pos :
              BlockPos.betweenClosed(HILL_X, ground - 1, 0, HILL_X + SIZE, ground + 8, SIZE)) {
            if (level.getBlockState(pos).is(Blocks.CHEST)) found[0] = pos.immutable();
          }
        });
    if (found[0] == null) throw new IllegalStateException("no cache chest in the hill fort");
    return found[0];
  }

  /** From outside the south-east corner, looking across the fort at an angle. */
  private void outside(Minecraft client, int originX) {
    CaptureKit.server(
        client,
        CaptureKit.look(
            originX + CENTRE + 16, ground + 9, SIZE + 14, originX + CENTRE, ground + 2, CENTRE));
  }

  /** From the south of the yard, looking at the chest under the lean-to. */
  private void inside(Minecraft client) {
    chest = findChest(client);
    CaptureKit.server(
        client,
        CaptureKit.look(
            chest.getX() + 0.5,
            chest.getY() + 1.8,
            chest.getZ() + 6.5,
            chest.getX() + 0.5,
            chest.getY() + 0.4,
            chest.getZ() + 0.5));
  }
}
