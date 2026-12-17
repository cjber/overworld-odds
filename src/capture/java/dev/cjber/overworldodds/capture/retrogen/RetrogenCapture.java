package dev.cjber.overworldodds.capture.retrogen;

import dev.cjber.overworldodds.capture.Capture;
import dev.cjber.overworldodds.capture.CaptureKit;
import dev.cjber.overworldodds.capture.Step;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.Vec3;

/**
 * Retrogen on a flat world that was made without structures: preview a village, place it, place a
 * pillager outpost, and list what can be placed. The commands run as the player so chat shows the
 * real output.
 */
public final class RetrogenCapture implements Capture {
  private static final ResourceLocation VILLAGE =
      ResourceLocation.withDefaultNamespace("village_plains");
  private static final ResourceLocation OUTPOST =
      ResourceLocation.withDefaultNamespace("pillager_outpost");

  private ChunkPos village;
  private ChunkPos outpost;
  private double[] villageCamera;

  @Override
  public List<Step> steps() {
    return List.of(
        Step.run(
            "prepare",
            client ->
                CaptureKit.server(
                    client,
                    "gamemode spectator @a",
                    "time set noon",
                    "weather clear",
                    "gamerule doDaylightCycle false",
                    "gamerule doWeatherCycle false",
                    "gamerule doMobSpawning false"),
            5),
        Step.run("find the village", client -> village = visit(client, VILLAGE, 0, 0), 80),
        Step.shot(
            "retrogen-preview.png",
            client -> {
              chat(client);
              say(client, "odds retrogen preview minecraft:village_plains 0", village);
              villageCamera = frame(client, VILLAGE, village, false);
            },
            80),
        Step.shot(
            "retrogen-village.png",
            client -> {
              client.options.hideGui = true;
              say(client, "odds retrogen run minecraft:village_plains 0", village);
              villageCamera = frame(client, VILLAGE, village, true);
            },
            120),
        Step.run(
            "find the outpost",
            client -> outpost = visit(client, OUTPOST, village.x + 128, village.z + 128),
            80),
        Step.shot(
            "retrogen-outpost.png",
            client -> {
              client.options.hideGui = true;
              say(client, "odds retrogen run minecraft:pillager_outpost 0", outpost);
              frame(client, OUTPOST, outpost, true);
            },
            120),
        Step.shot(
            "retrogen-list.png",
            client -> {
              CaptureKit.server(
                  client,
                  CaptureKit.look(
                      villageCamera[0],
                      villageCamera[1],
                      villageCamera[2],
                      villageCamera[3],
                      villageCamera[4],
                      villageCamera[5]));
              chat(client);
              say(client, "odds retrogen list 1", village);
            },
            80));
  }

  /** Shows the GUI with an empty chat so only this shot's command output is on screen. */
  private static void chat(Minecraft client) {
    client.options.hideGui = false;
    CaptureKit.quiet(client);
  }

  /**
   * Runs a command as the operator player, standing in the given chunk, so its output reaches chat.
   */
  private static void say(Minecraft client, String command, ChunkPos at) {
    IntegratedServer server = client.getSingleplayerServer();
    server.executeBlocking(() -> {
      ServerPlayer player = server.getPlayerList().getPlayers().get(0);
      server
          .getCommands()
          .performPrefixedCommand(
              player
                  .createCommandSourceStack()
                  .withPermission(4)
                  .withPosition(Vec3.atBottomCenterOf(at.getMiddleBlockPosition(0))),
              command);
    });
  }

  /** Moves the player above the nearest start chunk of a structure, so its chunks load. */
  private static ChunkPos visit(Minecraft client, ResourceLocation id, int nearX, int nearZ) {
    ChunkPos[] found = new ChunkPos[1];
    IntegratedServer server = client.getSingleplayerServer();
    server.executeBlocking(() -> {
      ServerLevel level = server.overworld();
      found[0] = nearestStartChunk(level, id, nearX, nearZ);
      int x = found[0].getMinBlockX() + 8;
      int z = found[0].getMinBlockZ() + 8;
      CaptureKit.run(
          server,
          List.of(
              String.format(
                  Locale.ROOT, "tp @a %d %d %d 0 0", x, CaptureKit.surface(level, x, z) + 12, z)));
    });
    return found[0];
  }

  private static ChunkPos nearestStartChunk(
      ServerLevel level, ResourceLocation id, int nearX, int nearZ) {
    var state = level.getChunkSource().getGeneratorState();
    for (int ring = 0; ring < 256; ring++) {
      for (int dx = -ring; dx <= ring; dx++) {
        for (int dz = -ring; dz <= ring; dz++) {
          if (Math.max(Math.abs(dx), Math.abs(dz)) != ring) continue;
          for (StructureSet set :
              level.registryAccess().registryOrThrow(Registries.STRUCTURE_SET)) {
            boolean listed =
                set.structures().stream()
                    .anyMatch(e ->
                        e.structure().unwrapKey().map(k -> k.location().equals(id)).orElse(false));
            if (listed && set.placement().isStructureChunk(state, nearX + dx, nearZ + dz)) {
              return new ChunkPos(nearX + dx, nearZ + dz);
            }
          }
        }
      }
    }
    throw new IllegalStateException("no start chunk for " + id);
  }

  /**
   * Aims the camera at the placed structure, or at the empty ground where it would go. Returns the
   * camera and target so a later shot can look at the same place.
   */
  private static double[] frame(
      Minecraft client, ResourceLocation id, ChunkPos chunk, boolean placed) {
    double[] camera = new double[6];
    IntegratedServer server = client.getSingleplayerServer();
    server.executeBlocking(() -> {
      ServerLevel level = server.overworld();
      int x = chunk.getMinBlockX() + 8;
      int z = chunk.getMinBlockZ() + 8;
      int ground = CaptureKit.surface(level, x, z);
      double cx = x;
      double cz = z;
      double size = 32;
      int top = ground + 6;
      if (placed) {
        Structure structure = level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(id);
        Optional<StructureStart> start =
            Optional.ofNullable(
                level
                    .getChunkSource()
                    .getChunk(chunk.x, chunk.z, ChunkStatus.FULL, false)
                    .getStartForStructure(structure));
        BoundingBox box = start.orElseThrow().getBoundingBox();
        cx = (box.minX() + box.maxX() + 1) / 2.0;
        cz = (box.minZ() + box.maxZ() + 1) / 2.0;
        size = Math.max(box.maxX() - box.minX(), box.maxZ() - box.minZ()) + 1;
        top = box.maxY();
      }
      double distance = size * 0.5 + 10;
      camera[0] = cx - distance * 0.55;
      camera[1] = top + 7;
      camera[2] = cz + distance * 0.85;
      camera[3] = cx;
      camera[4] = ground + 3;
      camera[5] = cz;
      CaptureKit.run(
          server,
          List.of(
              CaptureKit.look(camera[0], camera[1], camera[2], camera[3], camera[4], camera[5])));
    });
    return camera;
  }
}
