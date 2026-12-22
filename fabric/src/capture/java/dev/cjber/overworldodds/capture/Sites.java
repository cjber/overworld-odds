package dev.cjber.overworldodds.capture;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Optional;
import java.util.function.DoublePredicate;
import java.util.function.ToDoubleFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/** Finds places in a generated world worth photographing, and where to stand to see them. */
public final class Sites {
  private static final int SEARCH_CHUNKS = 500;

  /** Candidate chunks to try: many come to nothing, as a village refuses wet or steep ground. */
  private static final int MAX_CANDIDATES = 40;

  private static final int MAX_SITES = 6;
  private static final double CLEAR_VIEW = 0.9;

  private Sites() {}

  /** A camera position, the middle of its subject and the share of the subject it sees. */
  public record View(Vec3 eye, Vec3 at, double share) {}

  /** A generated structure and the best view of it. */
  public record Site(StructureStart start, BoundingBox box, View view) {}

  /** Chooses the best view of a generated structure. */
  public interface Framing {
    View frame(ServerLevel level, StructureStart start);
  }

  /** The nearest structure of a kind, in one of the biomes, on dry land with a clear view of it. */
  public static Site structure(
      ServerLevel level, ResourceLocation id, List<ResourceKey<Biome>> biomes) {
    return structure(level, id, biomes, Sites::whole);
  }

  public static Site structure(
      ServerLevel level, ResourceLocation id, List<ResourceKey<Biome>> biomes, Framing framing) {
    Structure structure = level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(id);
    Site best = null;
    int sites = 0;
    for (ChunkPos chunk : startChunks(level, id, biomes)) {
      if (sites == MAX_SITES) break;
      StructureStart start = level.getChunk(chunk.x, chunk.z).getStartForStructure(structure);
      if (start == null || !start.isValid()) continue;
      sites++;
      BoundingBox box = bounds(start);
      load(level, AABB.of(box));
      if (flooded(level, box)) continue;
      Site site = new Site(start, box, framing.frame(level, start));
      if (best == null || site.view.share > best.view.share) best = site;
      if (best.view.share >= CLEAR_VIEW) break;
    }
    if (best == null) throw new IllegalStateException("no " + id + " found");
    return best;
  }

  /** Whether water covers more than a tenth of the ground under and around a structure. */
  private static boolean flooded(ServerLevel level, BoundingBox box) {
    BoundingBox ground = box.inflatedBy(4);
    int wet = 0;
    for (int x = ground.minX(); x <= ground.maxX(); x++) {
      for (int z = ground.minZ(); z <= ground.maxZ(); z++) {
        BlockPos top = new BlockPos(x, CaptureKit.surface(level, x, z) - 1, z);
        if (!level.getFluidState(top).isEmpty()) wet++;
      }
    }
    return wet * 10 > ground.getXSpan() * ground.getZSpan();
  }

  /** The box around the pieces; the structure's own box also counts the ground it reshapes. */
  public static BoundingBox bounds(StructureStart start) {
    return BoundingBox.encapsulatingBoxes(
            start.getPieces().stream().map(StructurePiece::getBoundingBox).toList())
        .orElseThrow();
  }

  /** A whole structure, seen from outside and above. */
  public static View whole(ServerLevel level, StructureStart start) {
    AABB subject = AABB.of(bounds(start));
    load(level, subject.inflate(32));
    double size = Math.max(subject.getXsize(), subject.getZsize());
    return viewpoint(level, subject, size * 0.5 + 8, 6 + size * 0.2, true);
  }

  /**
   * Chunks where the structure may start whose surface is one of the biomes, nearest the world
   * origin first.
   */
  public static List<ChunkPos> startChunks(
      ServerLevel level, ResourceLocation id, List<ResourceKey<Biome>> biomes) {
    var state = level.getChunkSource().getGeneratorState();
    StructurePlacement placement = placement(level, id);
    List<ChunkPos> found = new ArrayList<>();
    for (int ring = 0; ring < SEARCH_CHUNKS && found.size() < MAX_CANDIDATES; ring++) {
      for (int dx = -ring; dx <= ring; dx++) {
        int step = Math.abs(dx) == ring ? 1 : Math.max(1, 2 * ring);
        for (int dz = -ring; dz <= ring; dz += step) {
          if (placement.isStructureChunk(state, dx, dz)
              && inBiome(level, new ChunkPos(dx, dz), biomes)) {
            found.add(new ChunkPos(dx, dz));
          }
        }
      }
    }
    return found;
  }

  private static StructurePlacement placement(ServerLevel level, ResourceLocation id) {
    for (StructureSet set : level.registryAccess().registryOrThrow(Registries.STRUCTURE_SET)) {
      if (set.structures().stream().anyMatch(entry -> entry.structure().is(id))) {
        return set.placement();
      }
    }
    throw new IllegalStateException("no structure set holds " + id);
  }

  private static boolean inBiome(
      ServerLevel level, ChunkPos chunk, List<ResourceKey<Biome>> biomes) {
    int x = chunk.getMiddleBlockX();
    int z = chunk.getMiddleBlockZ();
    Holder<Biome> biome = level.getUncachedNoiseBiome(x >> 2, baseHeight(level, x, z) >> 2, z >> 2);
    return biomes.stream().anyMatch(biome::is);
  }

  /** The height of the natural ground at x, z, without generating it. */
  private static int baseHeight(ServerLevel level, int x, int z) {
    return level
        .getChunkSource()
        .getGenerator()
        .getBaseHeight(
            x, z, Heightmap.Types.WORLD_SURFACE_WG, level, level.getChunkSource().randomState());
  }

  /**
   * How far the natural ground rises and falls around a chunk, or the maximum if it meets water.
   */
  public static int relief(ServerLevel level, ChunkPos chunk) {
    IntSummaryStatistics heights = new IntSummaryStatistics();
    for (int dx = -40; dx <= 40; dx += 10) {
      for (int dz = -40; dz <= 40; dz += 10) {
        heights.accept(
            baseHeight(level, chunk.getMiddleBlockX() + dx, chunk.getMiddleBlockZ() + dz));
      }
    }
    if (heights.getMin() <= level.getSeaLevel()) return Integer.MAX_VALUE;
    return heights.getMax() - heights.getMin();
  }

  /** The first block of a kind in a structure. */
  public static BlockPos find(ServerLevel level, BoundingBox box, Block block) {
    for (BlockPos pos :
        BlockPos.betweenClosed(
            box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
      if (level.getBlockState(pos).is(block)) return pos.immutable();
    }
    throw new IllegalStateException("no " + block + " in the structure");
  }

  public static void load(ServerLevel level, AABB area) {
    for (int x = (int) area.minX >> 4; x <= (int) area.maxX >> 4; x++) {
      for (int z = (int) area.minZ >> 4; z <= (int) area.maxZ >> 4; z++) {
        level.getChunk(x, z);
      }
    }
  }

  /**
   * The camera position on a ring around the subject that sees most of it. Outdoors the camera
   * stays above ground with open air around it and nothing close by in the frame.
   */
  public static View viewpoint(
      ServerLevel level, AABB subject, double distance, double height, boolean outdoors) {
    Vec3 centre = subject.getCenter();
    View best = new View(centre.add(0, height, distance), centre, 0);
    for (double scale : new double[] {1.0, 1.25, 0.8}) {
      for (int step = 0; step < 24; step++) {
        double angle = Math.toRadians(step * 15.0);
        Vec3 eye =
            centre.add(
                Math.cos(angle) * distance * scale, height, Math.sin(angle) * distance * scale);
        if (outdoors) {
          int ground = CaptureKit.surface(level, (int) Math.floor(eye.x), (int) Math.floor(eye.z));
          eye = new Vec3(eye.x, Math.max(eye.y, ground + 2.5), eye.z);
        }
        if (!open(level, eye, outdoors ? 1 : 0)) continue;
        double share = share(level, eye, subject);
        if (outdoors) share *= foreground(level, eye, centre, 0.6);
        if (share > best.share) best = new View(eye, centre, share);
      }
      if (best.share >= CLEAR_VIEW) break;
    }
    return best;
  }

  /**
   * The best scoring camera position on rings around a subject, a height above the ground there,
   * that looks east or west so the sky behind has the low sun in it.
   */
  public static View lowSun(
      ServerLevel level,
      Vec3 subject,
      double[] distances,
      double[] heights,
      DoublePredicate looking,
      ToDoubleFunction<Vec3> score) {
    View best = new View(subject.add(distances[0], heights[0], 0), subject, 0);
    for (double distance : distances) {
      for (int angle = 0; angle < 360; angle += 5) {
        double x = Math.cos(Math.toRadians(angle));
        if (Math.abs(x) < 0.75 || !looking.test(-x)) continue;
        double z = Math.sin(Math.toRadians(angle));
        Vec3 spot = subject.add(x * distance, 0, z * distance);
        int ground = CaptureKit.surface(level, (int) Math.floor(spot.x), (int) Math.floor(spot.z));
        for (double height : heights) {
          Vec3 eye = new Vec3(spot.x, ground + height, spot.z);
          if (!open(level, eye, 1)) continue;
          double value = score.applyAsDouble(eye);
          if (value > best.share) best = new View(eye, subject, value);
        }
      }
    }
    return best;
  }

  /** The share of points across the subject with nothing in front of the subject itself. */
  public static double share(ServerLevel level, Vec3 eye, AABB subject) {
    AABB near = subject.inflate(0.6);
    int seen = 0;
    int points = 0;
    for (double fx : new double[] {0.1, 0.5, 0.9}) {
      for (double fy : new double[] {0.1, 0.3, 0.8}) {
        for (double fz : new double[] {0.1, 0.5, 0.9}) {
          Vec3 point =
              new Vec3(
                  subject.minX + subject.getXsize() * fx,
                  subject.minY + subject.getYsize() * fy,
                  subject.minZ + subject.getZsize() * fz);
          BlockHitResult hit = clip(level, eye, point);
          points++;
          if (hit.getType() == HitResult.Type.MISS || near.contains(hit.getLocation())) seen++;
        }
      }
    }
    return (double) seen / points;
  }

  /** The share of the frame with nothing nearer than a fraction of the distance to the subject. */
  public static double foreground(ServerLevel level, Vec3 eye, Vec3 subject, double fraction) {
    Vec3 line = subject.subtract(eye);
    double reach = line.length() * fraction;
    float yaw = (float) Math.toDegrees(Math.atan2(-line.x, line.z));
    float pitch = (float) -Math.toDegrees(Math.atan2(line.y, line.horizontalDistance()));
    int clear = 0;
    int rays = 0;
    for (int turn = -50; turn <= 50; turn += 10) {
      for (int tilt = -20; tilt <= 20; tilt += 20) {
        Vec3 ray = Vec3.directionFromRotation(pitch + tilt, yaw + turn).scale(reach);
        rays++;
        ClipContext context =
            new ClipContext(
                eye,
                eye.add(ray),
                ClipContext.Block.OUTLINE,
                ClipContext.Fluid.ANY,
                CollisionContext.empty());
        if (level.clip(context).getType() == HitResult.Type.MISS) clear++;
      }
    }
    return (double) clear / rays;
  }

  /** Where a creature stands for its picture, and the camera position in front of it. */
  public record Portrait(Vec3 at, Vec3 eye) {}

  /**
   * Open ground in a village where a creature can be seen whole with the houses behind it, and no
   * plant or other creature in front.
   */
  public static Portrait portrait(
      ServerLevel level, BoundingBox box, Entity creature, double distance) {
    Vec3 centre = AABB.of(box).getCenter();
    AABB body = creature.getBoundingBox().move(creature.position().reverse());
    Portrait best = null;
    double bestScore = 0;
    for (int x = box.minX() + 1; x < box.maxX(); x++) {
      for (int z = box.minZ() + 1; z < box.maxZ(); z++) {
        BlockPos pos = new BlockPos(x, CaptureKit.surface(level, x, z), z);
        if (pos.getY() > creature.getBlockY() + 1 || !roomy(level, pos)) continue;
        Vec3 at = Vec3.atBottomCenterOf(pos);
        Vec3 middle = at.add(0, 1, 0);
        Vec3 houses = new Vec3(centre.x - at.x, 0, centre.z - at.z);
        if (houses.length() < 4) continue;
        for (int step = 0; step < 24; step++) {
          Vec3 front = Vec3.directionFromRotation(0, step * 15.0f);
          Vec3 eye = at.add(front.scale(distance)).add(0, 1.8, 0);
          if (!open(level, eye, 1)
              || share(level, eye, body.move(at)) < 1
              || !level.getEntities(creature, new AABB(eye, middle).inflate(1.5)).isEmpty()) {
            continue;
          }
          double score =
              2 * foreground(level, eye, middle, 1.1)
                  + houses.normalize().dot(middle.subtract(eye).normalize());
          for (int ahead = 1; ahead <= 3; ahead++) {
            if (open(level, at.add(front.scale(ahead)), 0)) score += 0.3;
          }
          if (score > bestScore) {
            bestScore = score;
            best = new Portrait(at, eye);
          }
        }
      }
    }
    if (best == null) throw new IllegalStateException("no open ground in the village");
    return best;
  }

  /** True when the ground around a position is level and open to the sky. */
  private static boolean roomy(ServerLevel level, BlockPos pos) {
    for (BlockPos near : BlockPos.betweenClosed(pos.offset(-1, 0, -1), pos.offset(1, 0, 1))) {
      if (CaptureKit.surface(level, near.getX(), near.getZ()) != pos.getY()
          || !level.canSeeSky(near)) {
        return false;
      }
    }
    return true;
  }

  public static BlockHitResult clip(ServerLevel level, Vec3 eye, Vec3 point) {
    return level.clip(
        new ClipContext(
            eye, point, ClipContext.Block.VISUAL, ClipContext.Fluid.ANY, CollisionContext.empty()));
  }

  /** True when the block at the point, and those within the margin, are air. */
  public static boolean open(ServerLevel level, Vec3 point, int margin) {
    BlockPos centre = BlockPos.containing(point);
    for (BlockPos pos :
        BlockPos.betweenClosed(
            centre.offset(-margin, -margin, -margin), centre.offset(margin, margin, margin))) {
      if (!level.getBlockState(pos).isAir()) return false;
    }
    return true;
  }

  /** Level ground in a village with houses behind it, the fullest backdrop first. */
  public static Optional<Stage> openGround(ServerLevel level, BoundingBox box) {
    Stage best = null;
    int bestHouses = 0;
    for (BlockPos pos : ground(level, box)) {
      for (Direction out : Direction.Plane.HORIZONTAL) {
        Stage stage = new Stage(pos, out);
        if (!clearFront(level, stage, 3, -2, 6)) continue;
        int houses = 0;
        for (int right = -8; right <= 8; right++) {
          for (int back = 4; back <= 14; back++) {
            BlockPos behind = stage.block(right, 0, -back);
            if (CaptureKit.surface(level, behind.getX(), behind.getZ()) >= pos.getY() + 4) {
              houses++;
              break;
            }
          }
        }
        if (houses > bestHouses) {
          bestHouses = houses;
          best = stage;
        }
      }
    }
    return Optional.ofNullable(best);
  }

  /**
   * Level ground in a village, room for a crowd behind it, seen from the east so the camera looks
   * into the sunset with open sky over the scene.
   */
  public static Optional<Stage> sunsetGround(ServerLevel level, BoundingBox box) {
    Stage best = null;
    int bestSky = 0;
    for (BlockPos pos : ground(level, box)) {
      Stage stage = new Stage(pos, Direction.EAST);
      if (!clearFront(level, stage, 2, -6, 4)) continue;
      Vec3 eye = stage.at(0, 1.6, 4);
      int sky = 0;
      for (int right = -24; right <= 24; right += 4) {
        if (clip(level, eye, stage.at(right, 14, -48)).getType() == HitResult.Type.MISS) sky++;
      }
      if (sky > bestSky) {
        bestSky = sky;
        best = stage;
        if (sky == 13) break;
      }
    }
    return Optional.ofNullable(best);
  }

  /** Windowless house walls with level ground in front, each on its own side of a house. */
  public static List<Stage> walls(ServerLevel level, BoundingBox box) {
    List<Stage> found = new ArrayList<>();
    for (BlockPos pos : ground(level, box)) {
      for (Direction out : Direction.Plane.HORIZONTAL) {
        // The ground beside a wall is often under the eaves, so start from the open ground by it.
        Stage stage = new Stage(pos.relative(out.getOpposite()), out);
        if (found.stream().anyMatch(other -> other.pos().closerThan(pos, 7))) continue;
        if (solidWall(level, stage) && clearFront(level, stage, 1, 0, 4)) found.add(stage);
      }
    }
    return found;
  }

  private static boolean solidWall(ServerLevel level, Stage stage) {
    for (int right = -1; right <= 1; right++) {
      for (int up = 0; up <= 2; up++) {
        BlockPos pos = stage.block(right, up, -1);
        if (!level.getBlockState(pos).isCollisionShapeFullBlock(level, pos)) return false;
      }
    }
    BlockPos inside = stage.block(0, 1, -2);
    return level.getBlockState(inside).isAir();
  }

  /** A closed house door with level ground in front. */
  public static Optional<Stage> door(ServerLevel level, BoundingBox box) {
    for (BlockPos pos : ground(level, box)) {
      for (Direction out : Direction.Plane.HORIZONTAL) {
        Stage stage = new Stage(pos, out);
        for (int up = 0; up <= 1; up++) {
          BlockState state = level.getBlockState(stage.block(0, up, -1));
          if (state.getBlock() instanceof DoorBlock
              && state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER
              && clearFront(level, stage, 1, 1, 5)) {
            return Optional.of(new Stage(pos.above(up), out));
          }
        }
      }
    }
    return Optional.empty();
  }

  /** Every standing position on grass or path in the village, nearest its middle first. */
  private static List<BlockPos> ground(ServerLevel level, BoundingBox box) {
    List<BlockPos> found = new ArrayList<>();
    for (int x = box.minX(); x <= box.maxX(); x++) {
      for (int z = box.minZ(); z <= box.maxZ(); z++) {
        BlockPos pos = new BlockPos(x, CaptureKit.surface(level, x, z), z);
        if (level.canSeeSky(pos) && standing(level, pos)) found.add(pos);
      }
    }
    BlockPos centre = box.getCenter();
    found.sort(Comparator.comparingDouble(pos -> pos.distSqr(centre)));
    return found;
  }

  private static boolean standing(ServerLevel level, BlockPos pos) {
    Block below = level.getBlockState(pos.below()).getBlock();
    return below == Blocks.GRASS_BLOCK || below == Blocks.DIRT_PATH || below == Blocks.DIRT;
  }

  /** Level, unobstructed ground from one distance to another towards the camera. */
  private static boolean clearFront(ServerLevel level, Stage stage, int width, int from, int to) {
    for (int right = -width; right <= width; right++) {
      for (int towards = from; towards <= to; towards++) {
        BlockPos pos = stage.block(right, 0, towards);
        if (!standing(level, pos)) return false;
        for (int up = 0; up <= 2; up++) {
          BlockPos above = pos.above(up);
          if (!level.getBlockState(above).getCollisionShape(level, above).isEmpty()) return false;
        }
      }
    }
    return true;
  }
}
