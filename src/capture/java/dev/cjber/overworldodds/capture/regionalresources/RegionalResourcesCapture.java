package dev.cjber.overworldodds.capture.regionalresources;

import dev.cjber.overworldodds.capture.Capture;
import dev.cjber.overworldodds.capture.CaptureKit;
import dev.cjber.overworldodds.capture.Sites;
import dev.cjber.overworldodds.capture.Step;
import dev.cjber.overworldodds.regionalresources.RegionalResourcesFeature;
import dev.cjber.overworldodds.regionalresources.ResourceConfig;
import dev.cjber.overworldodds.regionalresources.Settings;
import dev.cjber.overworldodds.regionalresources.item.ProspectorsCompassItem;
import dev.cjber.overworldodds.regionalresources.world.RegionMath;
import dev.cjber.overworldodds.regionalresources.world.RegionSearch;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Regional Resources screenshots in a normal world. Each shot finds a region the mod itself
 * assigned to a resource, frames it, waits for the chunks, then runs the command or compass use the
 * caption describes.
 */
public final class RegionalResourcesCapture implements Capture {
  private static final Logger LOGGER = LoggerFactory.getLogger("overworldodds-capture");
  private static final int SEARCH_REGIONS = 10;
  private static final int MAX_CANDIDATES = 40;
  private static final int CHUNK_WAIT_TICKS = 400;
  private static final int MIN_VISIBLE_ORES = 5;

  private enum Kind {
    /** Stand in a cave that cuts through an ore cluster. */
    ORE,
    /** Look at a wild crop patch with the HUD hidden. */
    CROP,
    /** Run the find command from a neighbouring region with chat shown. */
    FIND,
    /** Use a tuned prospector's compass inside a region with the action bar shown. */
    COMPASS
  }

  /**
   * One shot. scanMin and scanMax bound the ore search in height; tuned is the resource the compass
   * is set to for a COMPASS shot; settle is how many ticks pass between the scene being ready and
   * the capture.
   */
  private record Shot(
      String name,
      Kind kind,
      String resource,
      double distance,
      double height,
      boolean nether,
      int scanMin,
      int scanMax,
      String tuned,
      int settle) {
    Shot(String name, Kind kind, String resource, double distance, double height) {
      this(name, kind, resource, distance, height, false, 8, 40, "", 80);
    }

    String file() {
      return "regional-resources-" + name + ".png";
    }
  }

  private static final List<Shot> SHOTS =
      List.of(
          new Shot("iron-cluster", Kind.ORE, "iron", 5.0, 0.0),
          new Shot("find-pumpkin", Kind.FIND, "pumpkin", 12.0, 4.0),
          new Shot("sweet-berry-patch", Kind.CROP, "sweet_berry", 5.0, 2.2),
          new Shot(
              "compass-reading", Kind.COMPASS, "melon", 10.0, 4.0, false, 8, 40, "diamond", 20),
          new Shot("nether-quartz", Kind.ORE, "nether_quartz", 6.0, 0.0, true, 34, 100, "", 80));

  /** Command to run as the player at frame time so its output shows in chat; empty for none. */
  private String chatCommand = "";

  /** Position the chat command runs from, so the answer is about the region in view. */
  private Vec3 chatPosition = Vec3.ZERO;

  /** Resource to tune the compass to before using it at frame time; empty for none. */
  private String compassTuned = "";

  @Override
  public long seed() {
    return 2026L;
  }

  @Override
  public List<Step> steps() {
    List<Step> steps = new ArrayList<>();
    for (Shot shot : SHOTS) {
      steps.add(
          Step.run(
              shot.name + "-scene",
              client -> {
                client.player.getAbilities().flying = true;
                client.options.hideGui = shot.kind == Kind.ORE || shot.kind == Kind.CROP;
                IntegratedServer server = client.getSingleplayerServer();
                server.executeBlocking(() -> runSetup(server, shot));
              },
              CHUNK_WAIT_TICKS));
      steps.add(
          Step.shot(
              shot.file(),
              client -> {
                IntegratedServer server = client.getSingleplayerServer();
                server.executeBlocking(() -> runFrame(server));
              },
              shot.settle));
    }
    return steps;
  }

  /** Finds the shot's scene on the server and teleports the player to its camera position. */
  private void runSetup(IntegratedServer server, Shot shot) {
    ServerLevel level = shot.nether ? server.getLevel(Level.NETHER) : server.overworld();
    for (String command :
        new String[] {
          "gamemode creative @a",
          "time set noon",
          "weather clear",
          "gamerule doDaylightCycle false",
          "gamerule doWeatherCycle false",
          "gamerule doMobSpawning false",
          "kill @e[type=!player]",
          "clear @a",
          shot.kind == Kind.ORE
              ? "effect give @a minecraft:night_vision infinite 0 true"
              : "effect clear @a"
        }) {
      runCommand(server, level, command);
    }
    for (ServerPlayer player : server.getPlayerList().getPlayers()) {
      player.getAbilities().flying = true;
      player.onUpdateAbilities();
    }
    if (shot.kind == Kind.COMPASS) {
      runCommand(server, level, "give @a overworldodds:prospectors_compass");
    }
    Settings config = RegionalResourcesFeature.INSTANCE.config();
    ResourceConfig resource = resourceById(config, shot.resource);
    Block block = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(resource.block));
    Block deepslateBlock =
        resource.isOre() && !resource.deepslateBlock.isEmpty()
            ? BuiltInRegistries.BLOCK.get(ResourceLocation.parse(resource.deepslateBlock))
            : block;
    List<int[]> candidates = candidateRegions(config, level, shot.resource);
    chatCommand = "";
    compassTuned = shot.kind == Kind.COMPASS ? shot.tuned : "";
    for (int[] region : candidates) {
      if (frameRegion(server, level, config, resource, block, deepslateBlock, region, shot)) {
        return;
      }
    }
    throw new IllegalStateException("no usable region for " + shot.name);
  }

  private void runFrame(IntegratedServer server) {
    ServerPlayer player = server.getPlayerList().getPlayers().get(0);
    if (!chatCommand.isEmpty()) {
      server
          .getCommands()
          .performPrefixedCommand(
              player.createCommandSourceStack().withPosition(chatPosition).withPermission(4),
              chatCommand);
    }
    if (!compassTuned.isEmpty()) {
      ItemStack compass = player.getItemInHand(InteractionHand.MAIN_HAND);
      ProspectorsCompassItem.setTarget(compass, compassTuned);
      compass.use(player.serverLevel(), player, InteractionHand.MAIN_HAND);
    }
  }

  private ResourceConfig resourceById(Settings config, String id) {
    for (ResourceConfig resource : config.resources) {
      if (resource.id.equals(id)) {
        return resource;
      }
    }
    throw new IllegalStateException("Unknown resource " + id);
  }

  /** Regions assigned to the resource, nearest to the world origin first. */
  private List<int[]> candidateRegions(Settings config, ServerLevel level, String id) {
    long seed = level.getSeed();
    String dimension = RegionSearch.dimensionOf(level);
    int target = config.resources.indexOf(resourceById(config, id));
    List<int[]> regions = new ArrayList<>();
    for (int x = -SEARCH_REGIONS; x <= SEARCH_REGIONS; x++) {
      for (int z = -SEARCH_REGIONS; z <= SEARCH_REGIONS; z++) {
        if (assigned(config, seed, dimension, x, z) == target) {
          regions.add(new int[] {x, z});
        }
      }
    }
    regions.sort(Comparator.comparingInt(region -> region[0] * region[0] + region[1] * region[1]));
    return regions.subList(0, Math.min(MAX_CANDIDATES, regions.size()));
  }

  private int assigned(Settings config, long seed, String dimension, int regionX, int regionZ) {
    return RegionMath.selectResource(
        seed,
        config.salt,
        regionX,
        regionZ,
        config.weightedResources(dimension),
        config.emptyWeight);
  }

  private boolean frameRegion(
      MinecraftServer server,
      ServerLevel level,
      Settings config,
      ResourceConfig resource,
      Block block,
      Block deepslateBlock,
      int[] region,
      Shot shot) {
    int centerChunkX = region[0] * config.regionChunks + config.regionChunks / 2;
    int centerChunkZ = region[1] * config.regionChunks + config.regionChunks / 2;
    Set<Long> found = new HashSet<>();
    for (int chunkX = centerChunkX - 2; chunkX <= centerChunkX + 1; chunkX++) {
      for (int chunkZ = centerChunkZ - 2; chunkZ <= centerChunkZ + 1; chunkZ++) {
        level.getChunk(chunkX, chunkZ);
        int minY =
            shot.kind == Kind.ORE ? Math.max(shot.scanMin, resource.minY) : level.getSeaLevel() - 4;
        int maxY =
            shot.kind == Kind.ORE
                ? Math.min(shot.scanMax, resource.maxY)
                : level.getSeaLevel() + 70;
        for (int x = chunkX * 16; x < chunkX * 16 + 16; x++) {
          for (int z = chunkZ * 16; z < chunkZ * 16 + 16; z++) {
            for (int y = minY; y <= maxY; y++) {
              Block current = level.getBlockState(new BlockPos(x, y, z)).getBlock();
              if (current == block || current == deepslateBlock) {
                found.add(BlockPos.asLong(x, y, z));
              }
            }
          }
        }
      }
    }
    int radius = shot.kind == Kind.ORE ? 3 : 4;
    BlockPos best = null;
    int bestCount = 0;
    for (long packed : found) {
      BlockPos pos = BlockPos.of(packed);
      int count = 0;
      for (long other : found) {
        BlockPos near = BlockPos.of(other);
        if (Math.abs(near.getX() - pos.getX()) <= radius
            && Math.abs(near.getY() - pos.getY()) <= radius
            && Math.abs(near.getZ() - pos.getZ()) <= radius) {
          count++;
        }
      }
      if (count > bestCount) {
        bestCount = count;
        best = pos;
      }
    }
    int needed = Math.min(resource.clusterSize - 2, 7);
    if (best == null || bestCount < needed) {
      return false;
    }
    Vec3 target = Vec3.atCenterOf(best);
    Vec3 eye =
        shot.kind == Kind.ORE
            ? caveEye(level, best, found, shot.distance)
            : clearEye(level, target, shot);
    if (eye == null) {
      return false;
    }
    if (shot.kind == Kind.FIND && !prepareFind(config, level, resource, region)) {
      return false;
    }
    runCommand(server, level, CaptureKit.look(eye.x, eye.y, eye.z, target.x, target.y, target.z));
    LOGGER.info(
        "{} framed at {} in region {}, {} ({} blocks)",
        shot.name,
        best,
        region[0],
        region[1],
        bestCount);
    return true;
  }

  /** A camera position above the patch with nothing in front of it, or null. */
  private static Vec3 clearEye(ServerLevel level, Vec3 target, Shot shot) {
    AABB patch = new AABB(BlockPos.containing(target)).inflate(2, 0, 2);
    Sites.View view = Sites.viewpoint(level, patch, shot.distance, shot.height, true);
    return view.share() >= 0.85 ? view.eye() : null;
  }

  /** A camera position in open air near the cluster that sees most of its ore, or null. */
  private static Vec3 caveEye(ServerLevel level, BlockPos best, Set<Long> ores, double distance) {
    Vec3 target = Vec3.atCenterOf(best);
    Vec3 chosen = null;
    int most = MIN_VISIBLE_ORES - 1;
    for (double pitch : new double[] {0.0, 25.0, -25.0, 50.0}) {
      for (int step = 0; step < 24; step++) {
        Vec3 eye =
            target.add(Vec3.directionFromRotation((float) -pitch, step * 15.0f).scale(distance));
        if (!Sites.open(level, eye, 1)) continue;
        int visible = 0;
        for (long packed : ores) {
          BlockPos ore = BlockPos.of(packed);
          if (ore.distManhattan(best) > 8) continue;
          if (Sites.clip(level, eye, Vec3.atCenterOf(ore)).getBlockPos().equals(ore)) visible++;
        }
        if (visible > most) {
          most = visible;
          chosen = eye;
        }
      }
    }
    return chosen;
  }

  /**
   * Picks a neighbouring region whose nearest region of the resource is this one and stores the
   * find command to run from its centre, so the chat answer names the region in view.
   */
  private boolean prepareFind(
      Settings config, ServerLevel level, ResourceConfig resource, int[] region) {
    int index = config.resources.indexOf(resource);
    int size = config.regionChunks * 16;
    for (int dx = -1; dx <= 1; dx++) {
      for (int dz = -1; dz <= 1; dz++) {
        if (dx == 0 && dz == 0) {
          continue;
        }
        int startX = region[0] + dx;
        int startZ = region[1] + dz;
        RegionMath.FoundRegion nearest =
            RegionMath.findNearest(
                level.getSeed(),
                config.salt,
                startX,
                startZ,
                index,
                config.weightedResources(ResourceConfig.OVERWORLD),
                config.emptyWeight,
                8);
        if (assigned(config, level.getSeed(), ResourceConfig.OVERWORLD, startX, startZ) != index
            && nearest != null
            && nearest.regionX() == region[0]
            && nearest.regionZ() == region[1]) {
          chatCommand = "odds regional_resources find " + resource.id + " 8";
          chatPosition = new Vec3(startX * size + size / 2.0, 100.0, startZ * size + size / 2.0);
          return true;
        }
      }
    }
    return false;
  }

  private void runCommand(MinecraftServer server, ServerLevel level, String command) {
    server
        .getCommands()
        .performPrefixedCommand(
            server.createCommandSourceStack().withLevel(level).withSuppressedOutput(), command);
  }
}
