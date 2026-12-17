package dev.cjber.overworldodds.capture.retrogen;

import dev.cjber.overworldodds.capture.Capture;
import dev.cjber.overworldodds.capture.CaptureKit;
import dev.cjber.overworldodds.capture.Sites;
import dev.cjber.overworldodds.capture.Step;
import dev.cjber.overworldodds.retrogen.Settings;
import dev.cjber.overworldodds.retrogen.StructureRetrogen;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Retrogen in a world that was made without structures: preview a village, place it in the same
 * view, list what can be placed, then place a pillager outpost. The commands run as the player so
 * chat shows the real output.
 */
public final class RetrogenCapture implements Capture {
  private static final ResourceLocation VILLAGE =
      ResourceLocation.withDefaultNamespace("village_plains");
  private static final ResourceLocation OUTPOST =
      ResourceLocation.withDefaultNamespace("pillager_outpost");

  private ChunkPos village;
  private ChunkPos outpost;

  @Override
  public boolean structures() {
    return false;
  }

  @Override
  public List<Step> steps() {
    return List.of(
        Step.run("find village ground", client -> village = visit(client, VILLAGE, null), 400),
        Step.shot(
            "retrogen-preview.png",
            client -> {
              chat(client);
              say(client, "odds retrogen preview minecraft:village_plains 0", village);
            },
            40),
        Step.run(
            "place the village",
            client -> {
              client.options.hideGui = true;
              say(client, "odds retrogen run minecraft:village_plains 0", village);
            },
            400),
        Step.shot("retrogen-village.png", client -> {}, 20),
        Step.shot(
            "retrogen-list.png",
            client -> {
              chat(client);
              say(client, "odds retrogen list 1", village);
            },
            40),
        Step.run("find outpost ground", client -> outpost = visit(client, OUTPOST, village), 400),
        Step.run(
            "place the outpost",
            client -> {
              client.options.hideGui = true;
              say(client, "odds retrogen run minecraft:pillager_outpost 0", outpost);
              frame(client);
            },
            200),
        Step.shot("retrogen-outpost.png", client -> {}, 20));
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

  /**
   * Looks over the natural ground where a structure would start, away from one already placed.
   * Keeps the most level spot where the structure fits.
   */
  private static ChunkPos visit(Minecraft client, ResourceLocation id, ChunkPos taken) {
    ChunkPos[] found = new ChunkPos[1];
    IntegratedServer server = client.getSingleplayerServer();
    server.executeBlocking(() -> {
      ServerLevel level = server.overworld();
      CaptureKit.calm(server, 4000);
      List<ChunkPos> chunks = Sites.startChunks(level, id, List.of(Biomes.PLAINS));
      chunks.sort(Comparator.comparingInt(chunk -> Sites.relief(level, chunk)));
      for (ChunkPos chunk : chunks) {
        if (taken != null && chunk.getChessboardDistance(taken) < 16) continue;
        int x = chunk.getMiddleBlockX();
        int z = chunk.getMiddleBlockZ();
        AABB ground =
            new AABB(new BlockPos(x, CaptureKit.surface(level, x, z), z)).inflate(20, 2, 20);
        Sites.load(level, ground.inflate(80));
        if (StructureRetrogen.run(
                    level, id, 0, chunk.getMiddleBlockPosition(0), true, Settings.defaults())
                .placed()
            == 0) {
          continue;
        }
        found[0] = chunk;
        CaptureKit.look(
            server, Sites.viewpoint(level, ground, 26, 12, true).eye(), ground.getCenter());
        return;
      }
      throw new IllegalStateException("no ground for " + id);
    });
    if (found[0] == null) throw new IllegalStateException("no ground for " + id);
    return found[0];
  }

  /** Aims the camera at the outpost the command has just placed. */
  private void frame(Minecraft client) {
    IntegratedServer server = client.getSingleplayerServer();
    server.executeBlocking(() -> {
      ServerLevel level = server.overworld();
      Structure structure =
          level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(OUTPOST);
      StructureStart start = level.getChunk(outpost.x, outpost.z).getStartForStructure(structure);
      if (start == null) throw new IllegalStateException("the outpost was not placed");
      Sites.Site site = Sites.site(level, outpost, start);
      CaptureKit.look(server, site.view().eye(), site.centre());
    });
  }
}
