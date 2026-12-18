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
import net.minecraft.world.phys.Vec3;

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

  /** Puts the camera at the first point looking at the second. */
  public static void look(MinecraftServer server, Vec3 eye, Vec3 at) {
    run(server, List.of(look(eye.x, eye.y, eye.z, at.x, at.y, at.z)));
  }

  /** Clear weather at a fixed time, with no mobs spawning and the player out of the way. */
  public static void calm(MinecraftServer server, int time) {
    run(
        server,
        List.of(
            "gamemode spectator @a",
            "weather clear",
            "time set " + time,
            "gamerule doDaylightCycle false",
            "gamerule doWeatherCycle false",
            "gamerule doMobSpawning false",
            "gamerule announceAdvancements false"));
  }

  /** Sets a time with the sun just above the horizon the camera looks towards. */
  public static void lowSun(MinecraftServer server, Sites.View view, int below) {
    boolean west = view.at().x < view.eye().x;
    run(server, List.of("time set " + (west ? 12300 + below : 23700 - below)));
  }

  /** The first air block above the ground at x, z, loading the chunk if needed. */
  public static int surface(ServerLevel level, int x, int z) {
    level.getChunk(x >> 4, z >> 4);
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
