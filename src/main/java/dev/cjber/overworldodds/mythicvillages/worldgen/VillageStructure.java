package dev.cjber.overworldodds.mythicvillages.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.cjber.overworldodds.mythicvillages.MythicVillagesFeature;
import dev.cjber.overworldodds.mythicvillages.culture.Culture;
import java.util.Arrays;
import java.util.IntSummaryStatistics;
import java.util.Optional;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.PiecesContainer;
//? if >=1.21 {
import net.minecraft.world.level.levelgen.structure.pools.DimensionPadding;
//?} else {
/*
*///?}
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
//? if >=1.21.11 {
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
//?}
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
//? if >=1.21 {
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
//?} else {
/*
*///?}

/**
 * A jigsaw structure that looks around its chunk for the most level dry ground and starts there, or
 * not at all. The vanilla jigsaw structure takes any site in the right biome, which hangs large
 * pieces off cliffs and cuts them into hillsides.
 */
public final class VillageStructure extends Structure {
  /** Blocks between two ground samples. All the distances below count samples. */
  private static final int SAMPLE_STEP = 12;

  /** How far from its chunk a village may start. */
  private static final int SEARCH = 2;

  /** The centre piece, which has to lie on dry and nearly level ground. */
  private static final int CENTRE = 1;

  private static final int MAX_CENTRE_HEIGHT_DIFFERENCE = 8;

  /** About as far as the outer houses reach. */
  private static final int SURROUNDINGS = 3;

  /**
   * A pond or a stream at the edge is fine: as in vanilla villages, streets over water turn to
   * planks.
   */
  private static final int MAX_WET_SAMPLES = 4;

//? if >=1.21 {
  public static final MapCodec<VillageStructure> CODEC =
      RecordCodecBuilder.mapCodec(instance ->
//?} else {
/*  public static final Codec<VillageStructure> CODEC =
      RecordCodecBuilder.create(instance ->
*///?}
          instance
              .group(
                  settingsCodec(instance),
                  Culture.CODEC.fieldOf("culture").forGetter(structure -> structure.culture),
                  StructureTemplatePool.CODEC
                      .fieldOf("start_pool")
                      .forGetter(structure -> structure.startPool),
                  Codec.intRange(0, 20).fieldOf("size").forGetter(structure -> structure.size),
                  Codec.intRange(1, 116)
                      .fieldOf("max_distance_from_center")
                      .forGetter(structure -> structure.maxDistanceFromCenter),
                  Codec.intRange(0, 256)
                      .fieldOf("max_height_difference")
                      .forGetter(structure -> structure.maxHeightDifference))
              .apply(instance, VillageStructure::new));

  public static final StructureType<VillageStructure> TYPE = () -> CODEC;

  /** How far the floor of a building lies above the lowest layer of its template. */
  private static final int FOUNDATION_DEPTH = 3;

  private final Culture culture;
  private final Holder<StructureTemplatePool> startPool;
  private final int size;
  private final int maxDistanceFromCenter;
  private final int maxHeightDifference;

  private VillageStructure(
      StructureSettings settings,
      Culture culture,
      Holder<StructureTemplatePool> startPool,
      int size,
      int maxDistanceFromCenter,
      int maxHeightDifference) {
    super(settings);
    this.culture = culture;
    this.startPool = startPool;
    this.size = size;
    this.maxDistanceFromCenter = maxDistanceFromCenter;
    this.maxHeightDifference = maxHeightDifference;
  }

  @Override
  protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
    // A culture the config turns off leaves its spots to the others, as a wrong biome does.
    if (!MythicVillagesFeature.settings().cultureEnabled(culture)) return Optional.empty();
    return findSite(context)
        .flatMap(site ->
//? if >=1.21.11 {
            JigsawPlacement.addPieces(
                context,
                startPool,
                Optional.empty(),
                size,
                site,
                false,
                Optional.of(Heightmap.Types.WORLD_SURFACE_WG),
                new JigsawStructure.MaxDistance(maxDistanceFromCenter),
                PoolAliasLookup.EMPTY,
                DimensionPadding.ZERO,
                LiquidSettings.APPLY_WATERLOGGING));
//?} else if >=1.21 {
/*            JigsawPlacement.addPieces(
                context,
                startPool,
                Optional.empty(),
                size,
                site,
                false,
                Optional.of(Heightmap.Types.WORLD_SURFACE_WG),
                maxDistanceFromCenter,
                PoolAliasLookup.EMPTY,
                DimensionPadding.ZERO,
                LiquidSettings.APPLY_WATERLOGGING));
*///?} else {
/*            JigsawPlacement.addPieces(
                context,
                startPool,
                Optional.empty(),
                size,
                site,
                false,
                Optional.of(Heightmap.Types.WORLD_SURFACE_WG),
                maxDistanceFromCenter));
*///?}
  }

  /**
   * Whether this chunk has a dry, level site for the village. Uses only the generation context, so
   * a map search can check it on a worker thread without touching mutable world state.
   */
  public boolean hasSite(GenerationContext context) {
    return findSite(context).isPresent();
  }

  private Optional<BlockPos> findSite(GenerationContext context) {
    ChunkPos chunk = context.chunkPos();
    int x = chunk.getMiddleBlockX();
    int z = chunk.getMiddleBlockZ();
    // Most chunks are in another biome: leave before sampling the ground around them.
    if (!isBiomeAllowed(context, x, ground(context, x, z), z)) return Optional.empty();
    int reach = SEARCH + SURROUNDINGS;
    int[][] ground = new int[2 * reach + 1][2 * reach + 1];
    for (int i = 0; i < ground.length; i++) {
      for (int j = 0; j < ground.length; j++) {
        ground[i][j] =
            ground(context, x + (i - reach) * SAMPLE_STEP, z + (j - reach) * SAMPLE_STEP);
      }
    }
    BlockPos best = null;
    int bestDifference = Integer.MAX_VALUE;
    for (int i = SURROUNDINGS; i < ground.length - SURROUNDINGS; i++) {
      for (int j = SURROUNDINGS; j < ground.length - SURROUNDINGS; j++) {
        int difference = heightDifference(ground, i, j, SURROUNDINGS);
        if (difference >= bestDifference
            || difference > maxHeightDifference
            || heightDifference(ground, i, j, CENTRE) > MAX_CENTRE_HEIGHT_DIFFERENCE
            || wetSamples(context, ground, i, j, CENTRE) > 0
            || wetSamples(context, ground, i, j, SURROUNDINGS) > MAX_WET_SAMPLES) {
          continue;
        }
        BlockPos site =
            new BlockPos(x + (i - reach) * SAMPLE_STEP, 0, z + (j - reach) * SAMPLE_STEP);
        if (!isBiomeAllowed(context, site.getX(), ground[i][j], site.getZ())) continue;
        bestDifference = difference;
        best = site;
      }
    }
    return Optional.ofNullable(best);
  }

  private static int ground(GenerationContext context, int x, int z) {
    return context
        .chunkGenerator()
        .getFirstFreeHeight(
            x,
            z,
            Heightmap.Types.WORLD_SURFACE_WG,
            context.heightAccessor(),
            context.randomState());
  }

  private static boolean isBiomeAllowed(GenerationContext context, int x, int y, int z) {
    return context.validBiome().test(noiseBiome(context, x, y, z));
  }

  private static Holder<Biome> noiseBiome(GenerationContext context, int x, int y, int z) {
//? if >=26.4.1 {
/*    return context
        .biomeSource()
        .createResolver(context.climateSampler())
        .getNoiseBiome(
            QuartPos.fromBlock(x), QuartPos.fromBlock(y), QuartPos.fromBlock(z));
*///?} else {
    return context
        .biomeSource()
        .getNoiseBiome(
            QuartPos.fromBlock(x),
            QuartPos.fromBlock(y),
            QuartPos.fromBlock(z),
            context.randomState().sampler());
//?}
  }

  private static int heightDifference(int[][] ground, int x, int z, int distance) {
    IntSummaryStatistics heights = samples(ground, x, z, distance).summaryStatistics();
    return heights.getMax() - heights.getMin();
  }

  /** Open water counts as ground at sea level. */
  private static long wetSamples(
      GenerationContext context, int[][] ground, int x, int z, int distance) {
    int seaLevel = context.chunkGenerator().getSeaLevel();
    return samples(ground, x, z, distance).filter(height -> height <= seaLevel).count();
  }

  private static IntStream samples(int[][] ground, int x, int z, int distance) {
    return Arrays.stream(ground, x - distance, x + distance + 1)
        .flatMapToInt(row -> Arrays.stream(row, z - distance, z + distance + 1));
  }

  /**
   * Carries every foundation down to solid ground where the land falls away or lies under water.
   */
  @Override
  public void afterPlace(
      WorldGenLevel level,
      StructureManager structures,
      ChunkGenerator generator,
      RandomSource random,
      BoundingBox chunk,
      ChunkPos chunkPos,
      PiecesContainer pieces) {
    for (StructurePiece piece : pieces.pieces()) {
      BoundingBox box = piece.getBoundingBox();
      if (!isBuilding(piece) || !box.intersects(chunk)) continue;
      for (int x = Math.max(box.minX(), chunk.minX());
          x <= Math.min(box.maxX(), chunk.maxX());
          x++) {
        for (int z = Math.max(box.minZ(), chunk.minZ());
            z <= Math.min(box.maxZ(), chunk.maxZ());
            z++) {
          extendDown(level, new BlockPos(x, box.minY(), z));
        }
      }
    }
  }

  private static boolean isBuilding(StructurePiece piece) {
    return piece instanceof PoolElementStructurePiece element
        && element.getElement().getProjection() == StructureTemplatePool.Projection.RIGID;
  }

  /** Repeats the lowest block of a foundation below it, down to the ground. */
  private static void extendDown(WorldGenLevel level, BlockPos bottom) {
    BlockPos.MutableBlockPos pos = bottom.mutable();
    while (!isSolid(level, pos) && pos.getY() < bottom.getY() + FOUNDATION_DEPTH)
      pos.move(Direction.UP);
    BlockState foundation = level.getBlockState(pos);
    if (!isSolid(level, pos)) return;
    pos.move(Direction.DOWN);
    while (!isSolid(level, pos) && !level.isOutsideBuildHeight(pos)) {
      level.setBlock(pos, foundation, Block.UPDATE_CLIENTS);
      pos.move(Direction.DOWN);
    }
  }

  private static boolean isSolid(WorldGenLevel level, BlockPos pos) {
    return Heightmap.Types.OCEAN_FLOOR_WG.isOpaque().test(level.getBlockState(pos));
  }

  @Override
  public StructureType<?> type() {
    return TYPE;
  }
}
