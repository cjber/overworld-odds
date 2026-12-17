package dev.cjber.overworldodds.capture;

import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.Heightmap;

/** Helpers the feature captures share. Commands run on the integrated server as an operator. */
public final class CaptureKit {
  private static final double EYE_HEIGHT = 1.62;

  private CaptureKit() {}

  /** Runs commands on the server thread and waits for them. */
  public static void server(Minecraft client, String... commands) {
    IntegratedServer server = client.getSingleplayerServer();
    server.executeBlocking(() -> run(server, List.of(commands)));
  }

  public static void run(MinecraftServer server, List<String> commands) {
    CommandSourceStack source =
        server.createCommandSourceStack().withPermission(4).withSuppressedOutput();
    for (String command : commands) {
      server.getCommands().performPrefixedCommand(source, command);
    }
  }

  /** A tp command that puts the camera at the first point looking at the second. */
  public static String look(double x, double y, double z, double atX, double atY, double atZ) {
    double dx = atX - x;
    double dy = atY - y;
    double dz = atZ - z;
    double yaw = Math.toDegrees(Math.atan2(-dx, dz));
    double pitch = -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
    return String.format(
        Locale.ROOT, "tp @a %.2f %.2f %.2f %.2f %.2f", x, y - EYE_HEIGHT, z, yaw, pitch);
  }

  /** The first air block above the ground at x, z, loading the chunk if needed. */
  public static int surface(ServerLevel level, int x, int z) {
    return level
        .getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z))
        .getY();
  }

  /** Clears tutorial hints, toasts and chat so they stay out of the frame. */
  public static void quiet(Minecraft client) {
    client.options.tutorialStep = TutorialSteps.NONE;
    client.getTutorial().setStep(TutorialSteps.NONE);
    client.getToasts().clear();
    if (client.gui != null) client.gui.getChat().clearMessages(true);
  }
}
