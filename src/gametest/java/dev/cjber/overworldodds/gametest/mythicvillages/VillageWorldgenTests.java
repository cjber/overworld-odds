package dev.cjber.overworldodds.gametest.mythicvillages;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.mythicvillages.MythicVillagesFeature;
import dev.cjber.overworldodds.mythicvillages.Settings;
import dev.cjber.overworldodds.mythicvillages.culture.Culture;
import dev.cjber.overworldodds.mythicvillages.entity.AbstractMythicCreature;
import dev.cjber.overworldodds.mythicvillages.registry.ModProfessions;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.phys.AABB;

/**
 * Checks the villages as the world builds them: their pieces, layouts, people, doors and ground.
 */
public final class VillageWorldgenTests {
  /** Ordinary overworld terrain, added to the test world by its test-only world preset. */
  public static final ResourceKey<Level> HILLS =
      ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse("overworldodds_test:hills"));

  private static final long[] SEEDS = {0L, 1L, 2L, 3L};
  private static final int SEARCH_CELLS = 24;
  private static final int VILLAGES_PER_SEED = 4;

  /** The centre, the market and at least this many more buildings make a village. */
  private static final int MIN_HOUSES = 4;

  private static final int MIN_BUILDING_KINDS = 6;

  /** How far past its leash a guardian can still hit. */
  private static final int GUARDIAN_REACH = 3;

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "mythic_villages_pieces")
  public void everyPieceIsReachableAndValid(GameTestHelper test) {
    ServerLevel level = test.getLevel();
    for (Culture culture : Culture.values()) {
      String folder = culture.villageStructureId();
      Set<String> reached = reachablePieces(level, culture);
      Set<String> shipped = new TreeSet<>();
      String root = "structure/mythic_villages/" + folder;
      for (ResourceLocation template :
          level
              .getServer()
              .getResourceManager()
              .listResources(root, id -> id.getPath().endsWith(".nbt"))
              .keySet()) {
        String path = template.getPath();
        String piece = path.substring(root.length() + 1, path.length() - ".nbt".length());
        shipped.add(piece);
        checkTemplate(test, readTemplate(level, template), culture + " " + piece);
      }
      test.assertTrue(
          reached.equals(shipped),
          culture + " pools reach " + reached + " but the mod ships " + shipped);
      test.assertTrue(
          houses(level, culture).size() + 2 >= MIN_BUILDING_KINDS,
          culture + " has only " + houses(level, culture) + " besides its centre and market");
    }
    test.succeed();
  }

  @GameTest(
      template = FabricGameTest.EMPTY_STRUCTURE,
      batch = "mythic_villages_seeds",
      timeoutTicks = 400)
  public void villagesAreCompleteAndVariedOnSeveralSeeds(GameTestHelper test) {
    ServerLevel level = hills(test);
    ChunkGenerator generator = level.getChunkSource().getGenerator();
    var settings = ((NoiseBasedChunkGenerator) generator).generatorSettings().value();
    for (Culture culture : Culture.values()) {
      Set<String> houses = houses(level, culture);
      Set<String> seen = new TreeSet<>();
      Set<List<String>> layouts = new HashSet<>();
      int villages = 0;
      for (long seed : SEEDS) {
        RandomState noise =
            RandomState.create(
                settings, level.registryAccess().lookupOrThrow(Registries.NOISE), seed);
        List<StructureStart> found = villages(level, culture, noise, seed);
        test.assertTrue(
            !found.isEmpty(), "no " + culture + " village near the origin on seed " + seed);
        villages += found.size();
        for (StructureStart start : found) {
          BlockPos origin = start.getChunkPos().getWorldPosition();
          List<String> layout = new ArrayList<>();
          for (Building piece : pieces(level, start)) {
            seen.add(piece.name());
            layout.add(piece.name() + piece.box().getCenter().subtract(origin));
          }
          layouts.add(layout);
          checkLayout(test, level, start, houses, culture + " on seed " + seed);
        }
      }
      test.assertTrue(
          layouts.size() == villages,
          villages + " " + culture + " villages have only " + layouts.size() + " layouts");
      Set<String> missing = reachablePieces(level, culture);
      missing.removeAll(seen);
      test.assertTrue(
          missing.isEmpty(), villages + " " + culture + " villages never use " + missing);
    }
    test.succeed();
  }

  /** A culture the config turns off leaves its spots empty. */
  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "mythic_villages_toggle")
  public void aCultureSwitchedOffDoesNotGenerate(GameTestHelper test) {
    ServerLevel level = hills(test);
    RandomState noise = level.getChunkSource().randomState();
    Settings original = MythicVillagesFeature.settings();
    try {
      for (Culture culture : Culture.values()) {
        ChunkPos chunk = villages(level, culture, noise, level.getSeed()).getFirst().getChunkPos();
        EnumSet<Culture> others = EnumSet.allOf(Culture.class);
        others.remove(culture);
        MythicVillagesFeature.INSTANCE.setConfig(
            new Settings(1.0, 1.0, 0.6, 1.0, 24, true, 160, others));
        StructureStart start =
            generate(
                level,
                culture,
                noise,
                level.getSeed(),
                chunk,
                structure(level, culture).biomes()::contains);
        test.assertTrue(!start.isValid(), culture + " villages generate while switched off");
        MythicVillagesFeature.INSTANCE.setConfig(original);
      }
    } finally {
      MythicVillagesFeature.INSTANCE.setConfig(original);
    }
    test.succeed();
  }

  @GameTest(
      template = FabricGameTest.EMPTY_STRUCTURE,
      batch = "mythic_villages_flat",
      timeoutTicks = 1200)
  public void villagesStandOnFlatGround(GameTestHelper test) {
    ServerLevel level = test.getLevel();
    List<Placed> placed = new ArrayList<>();
    for (Culture culture : Culture.values()) {
      // Well away from the other tests and from each other.
      ChunkPos chunk = new ChunkPos(200 + culture.ordinal() * 20, 200);
      ChunkGenerator generator = level.getChunkSource().getGenerator();
      StructureStart start =
          generate(
              level,
              culture,
              level.getChunkSource().randomState(),
              culture.ordinal(),
              chunk,
              biome -> true);
      test.assertTrue(start.isValid(), "no " + culture + " village on flat ground");
      load(level, start);
      for (ChunkPos area : chunks(start)) {
        BoundingBox box =
            new BoundingBox(
                area.getMinBlockX(),
                level.getMinBuildHeight(),
                area.getMinBlockZ(),
                area.getMaxBlockX(),
                level.getMaxBuildHeight(),
                area.getMaxBlockZ());
        start.placeInChunk(
            level, level.structureManager(), generator, level.getRandom(), box, area);
      }
      placed.add(new Placed(culture, start));
    }
    checkPlaced(test, level, placed);
  }

  @GameTest(
      template = FabricGameTest.EMPTY_STRUCTURE,
      batch = "mythic_villages_hills",
      timeoutTicks = 1200)
  public void villagesStandOnNaturalGround(GameTestHelper test) {
    ServerLevel level = hills(test);
    RandomState noise = level.getChunkSource().randomState();
    List<Placed> placed = new ArrayList<>();
    for (Culture culture : Culture.values()) {
      StructureStart start =
          villages(level, culture, noise, level.getSeed()).stream()
              .max(Comparator.comparingInt(village -> heightDifference(level, village)))
              .orElseThrow();
      // The test server makes no structures itself. With the start in its chunk before the ground
      // forms round it, the world builds the village as it would in play.
      ChunkPos chunk = start.getChunkPos();
      level
          .getChunk(chunk.x, chunk.z, ChunkStatus.STRUCTURE_STARTS)
          .setStartForStructure(structure(level, culture), start);
      load(level, start);
      placed.add(new Placed(culture, start));
    }
    checkPlaced(test, level, placed);
  }

  private record Placed(Culture culture, StructureStart start) {}

  /** A piece of a generated village. Rigid pieces are buildings, the rest follows the ground. */
  private record Building(String name, BoundingBox box, boolean rigid) {}

  private static void checkPlaced(GameTestHelper test, ServerLevel level, List<Placed> placed) {
    List<String> problems = new ArrayList<>();
    for (Placed village : placed) {
      String name = village.culture() + " village at " + village.start().getChunkPos();
      checkLayout(test, level, village.start(), houses(level, village.culture()), name);
      checkGround(problems, level, village.start(), name);
      checkDoors(problems, level, village.start(), name);
    }
    test.assertTrue(problems.isEmpty(), String.join("; ", problems));
    // Residents join the world when their chunks start ticking.
    test.succeedWhen(() -> {
      for (Placed village : placed) checkResidents(test, level, village);
    });
  }

  private static void checkLayout(
      GameTestHelper test,
      ServerLevel level,
      StructureStart start,
      Set<String> houses,
      String village) {
    List<String> names = pieces(level, start).stream().map(Building::name).toList();
    for (String required : List.of("centre", "market")) {
      test.assertTrue(
          names.stream().filter(required::equals).count() == 1,
          village + " needs one " + required + ": " + names);
    }
    test.assertTrue(
        names.stream().filter(houses::contains).count() >= MIN_HOUSES,
        village + " has too few houses: " + names);
  }

  private static void checkResidents(GameTestHelper test, ServerLevel level, Placed village) {
    Culture culture = village.culture();
    AABB box = AABB.of(village.start().getBoundingBox()).inflate(8);
    List<Villager> merchants =
        level.getEntitiesOfClass(
            Villager.class,
            box,
            villager ->
                villager.getVillagerData().getProfession() == ModProfessions.profession(culture));
    test.assertTrue(
        merchants.size() == 3, culture + " village has " + merchants.size() + " merchants");
    List<AbstractMythicCreature> guardians =
        level.getEntitiesOfClass(AbstractMythicCreature.class, box);
    test.assertTrue(
        guardians.size() == 1 && guardians.getFirst().culture() == culture,
        culture + " village has the guardians " + guardians);
    Building centre =
        pieces(level, village.start()).stream()
            .filter(piece -> piece.name().equals("centre"))
            .findFirst()
            .orElseThrow();
    test.assertTrue(
        AABB.of(centre.box()).inflate(8).intersects(guardians.getFirst().getBoundingBox()),
        culture + " guardian is not at its shrine");
    // The guardian chases whatever it fights to the edge of its leash, so the market sits beyond
    // it.
    AbstractMythicCreature guardian = guardians.getFirst();
    for (Villager merchant : merchants) {
      double distance = Math.sqrt(merchant.distanceToSqr(guardian));
      test.assertTrue(
          distance > Settings.DEFAULT_LEASH_RADIUS + GUARDIAN_REACH,
          culture + " merchant stands " + (int) distance + " blocks from the guardian");
    }
  }

  /** Every door can be walked through: both sides are clear and have something to stand on. */
  private static void checkDoors(
      List<String> problems, ServerLevel level, StructureStart start, String village) {
    int doors = 0;
    for (Building piece : pieces(level, start)) {
      if (!piece.rigid()) continue;
      for (BlockPos pos : positions(piece.box())) {
        BlockState door = level.getBlockState(pos);
        if (!(door.getBlock() instanceof DoorBlock)
            || door.getValue(DoorBlock.HALF) != DoubleBlockHalf.LOWER) {
          continue;
        }
        doors++;
        Direction in = door.getValue(DoorBlock.FACING);
        for (Direction side : List.of(in, in.getOpposite())) {
          BlockPos beside = pos.relative(side);
          String at = village + " " + piece.name() + " door at " + pos.toShortString() + " " + side;
          if (height(level, beside) > 0.5 || height(level, beside.above()) > 0) {
            problems.add(
                at
                    + " blocked by "
                    + level.getBlockState(beside)
                    + " and "
                    + level.getBlockState(beside.above())
                    + " in "
                    + piece.box());
          }
          if (height(level, beside) == 0
              && height(level, beside.below()) == 0
              && height(level, beside.below(2)) == 0) {
            problems.add(at + " opens onto a drop");
          }
        }
      }
    }
    if (doors < MIN_HOUSES) problems.add(village + " has only " + doors + " doors");
  }

  /** No building overhangs the ground. */
  private static void checkGround(
      List<String> problems, ServerLevel level, StructureStart start, String village) {
    for (Building piece : pieces(level, start)) {
      if (!piece.rigid()) continue;
      BoundingBox box = piece.box();
      List<String> floating = new ArrayList<>();
      for (int x = box.minX(); x <= box.maxX(); x++) {
        for (int z = box.minZ(); z <= box.maxZ(); z++) {
          // Stilts start at the floor, which lies three blocks above the lowest layer.
          BlockPos lowest = new BlockPos(x, box.minY(), z);
          while (height(level, lowest) == 0 && lowest.getY() < box.minY() + 3) {
            lowest = lowest.above();
          }
          if (level.isOutsideBuildHeight(lowest.below())) continue;
          // A tree or a frozen pond beside the building may reach into its corner.
          BlockState block = level.getBlockState(lowest);
          if (block.is(BlockTags.LEAVES) || block.is(BlockTags.ICE)) continue;
          if (height(level, lowest) > 0 && height(level, lowest.below()) == 0) {
            floating.add(block + " at " + lowest.toShortString());
          }
        }
      }
      if (!floating.isEmpty()) {
        problems.add(village + " " + piece.name() + " at " + box + " floats: " + floating);
      }
    }
  }

  private static double height(ServerLevel level, BlockPos pos) {
    var shape = level.getBlockState(pos).getCollisionShape(level, pos);
    return shape.isEmpty() ? 0 : shape.max(Direction.Axis.Y);
  }

  private static ServerLevel hills(GameTestHelper test) {
    ServerLevel level = test.getLevel().getServer().getLevel(HILLS);
    test.assertTrue(level != null, "the test world has no hills");
    return level;
  }

  /**
   * The first few villages of a culture on ordinary terrain, searching a square round the origin.
   * Only chunks the shared placement accepts on that seed count, so a village kept away by another
   * structure is not found here either.
   */
  private static List<StructureStart> villages(
      ServerLevel level, Culture culture, RandomState noise, long seed) {
    var spread = (RandomSpreadStructurePlacement) placement(level);
    ChunkGeneratorStructureState state =
        ChunkGeneratorStructureState.createForNormal(
            noise,
            seed,
            level.getChunkSource().getGenerator().getBiomeSource(),
            level.registryAccess().lookupOrThrow(Registries.STRUCTURE_SET));
    List<StructureStart> found = new ArrayList<>();
    for (int cell = 0; cell < SEARCH_CELLS * SEARCH_CELLS; cell++) {
      if (found.size() == VILLAGES_PER_SEED) break;
      ChunkPos chunk =
          spread.getPotentialStructureChunk(
              seed,
              (cell % SEARCH_CELLS - SEARCH_CELLS / 2) * spread.spacing(),
              (cell / SEARCH_CELLS - SEARCH_CELLS / 2) * spread.spacing());
      if (!spread.isStructureChunk(state, chunk.x, chunk.z)) continue;
      StructureStart start =
          generate(
              level, culture, noise, seed, chunk, structure(level, culture).biomes()::contains);
      if (start.isValid()) found.add(start);
    }
    return found;
  }

  private static StructureStart generate(
      ServerLevel level,
      Culture culture,
      RandomState noise,
      long seed,
      ChunkPos chunk,
      Predicate<Holder<Biome>> biomes) {
    ChunkGenerator generator = level.getChunkSource().getGenerator();
    return structure(level, culture)
        .generate(
            level.registryAccess(),
            generator,
            generator.getBiomeSource(),
            noise,
            level.getStructureManager(),
            seed,
            chunk,
            0,
            level,
            biomes);
  }

  private static int heightDifference(ServerLevel level, StructureStart start) {
    IntSummaryStatistics heights =
        pieces(level, start).stream()
            .filter(Building::rigid)
            .mapToInt(piece -> piece.box().minY())
            .summaryStatistics();
    return heights.getMax() - heights.getMin();
  }

  private static Iterable<BlockPos> positions(BoundingBox box) {
    return BlockPos.betweenClosed(
        box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ());
  }

  private static List<ChunkPos> chunks(StructureStart start) {
    BoundingBox box = start.getBoundingBox();
    return ChunkPos.rangeClosed(
            new ChunkPos(box.minX() >> 4, box.minZ() >> 4),
            new ChunkPos(box.maxX() >> 4, box.maxZ() >> 4))
        .toList();
  }

  private static void load(ServerLevel level, StructureStart start) {
    for (ChunkPos chunk : chunks(start)) level.setChunkForced(chunk.x, chunk.z, true);
    for (ChunkPos chunk : chunks(start)) level.getChunk(chunk.x, chunk.z);
  }

  private static Structure structure(ServerLevel level, Culture culture) {
    return level
        .registryAccess()
        .registryOrThrow(Registries.STRUCTURE)
        .getOrThrow(
            ResourceKey.create(
                Registries.STRUCTURE, MythicVillagesFeature.data(culture.villageStructureId())));
  }

  private static StructurePlacement placement(ServerLevel level) {
    return level
        .registryAccess()
        .registryOrThrow(Registries.STRUCTURE_SET)
        .get(MythicVillagesFeature.data("villages"))
        .placement();
  }

  private static List<Building> pieces(ServerLevel level, StructureStart start) {
    return start.getPieces().stream()
        .map(PoolElementStructurePiece.class::cast)
        .map(piece ->
            new Building(
                name(level, piece.getElement()),
                piece.getBoundingBox(),
                piece.getElement().getProjection() == StructureTemplatePool.Projection.RIGID))
        .toList();
  }

  private static String name(ServerLevel level, StructurePoolElement element) {
    JsonObject json =
        StructurePoolElement.CODEC
            .encodeStart(
                level.registryAccess().createSerializationContext(JsonOps.INSTANCE), element)
            .getOrThrow()
            .getAsJsonObject();
    String location = json.get("location").getAsString();
    return location.substring(location.lastIndexOf('/') + 1);
  }

  /** The names of the pieces a pool can place. */
  private static Set<String> pool(ServerLevel level, ResourceLocation id) {
    Set<String> names = new TreeSet<>();
    StructureTemplatePool pool =
        level.registryAccess().registryOrThrow(Registries.TEMPLATE_POOL).get(id);
    if (pool == null) throw new AssertionError("no template pool " + id);
    pool.getShuffledTemplates(level.getRandom())
        .forEach(element -> names.add(name(level, element)));
    return names;
  }

  /** The house pool also holds decoration. */
  private static Set<String> houses(ServerLevel level, Culture culture) {
    Set<String> houses =
        new TreeSet<>(
            pool(level, MythicVillagesFeature.data(culture.villageStructureId() + "/houses")));
    houses.removeAll(
        pool(level, MythicVillagesFeature.data(culture.villageStructureId() + "/decor")));
    return houses;
  }

  /** Every piece found by following jigsaws and fallbacks from the start pool. */
  private static Set<String> reachablePieces(ServerLevel level, Culture culture) {
    var pools = level.registryAccess().registryOrThrow(Registries.TEMPLATE_POOL);
    String folder = culture.villageStructureId();
    Deque<ResourceLocation> open = new ArrayDeque<>();
    Set<ResourceLocation> visited = new HashSet<>();
    Set<String> found = new TreeSet<>();
    open.add(MythicVillagesFeature.data(folder + "/start"));
    while (!open.isEmpty()) {
      ResourceLocation id = open.remove();
      if (!id.getNamespace().equals(OverworldOdds.MOD_ID) || !visited.add(id)) continue;
      for (String piece : pool(level, id)) {
        found.add(piece);
        CompoundTag template =
            readTemplate(
                level,
                MythicVillagesFeature.data(folder + "/" + piece)
                    .withPath(path -> "structure/" + path + ".nbt"));
        for (Tag block : template.getList("blocks", Tag.TAG_COMPOUND)) {
          CompoundTag data = ((CompoundTag) block).getCompound("nbt");
          if (data.contains("pool")) open.add(ResourceLocation.parse(data.getString("pool")));
        }
      }
      open.add(pools.get(id).getFallback().unwrapKey().orElseThrow().location());
    }
    return found;
  }

  private static CompoundTag readTemplate(ServerLevel level, ResourceLocation file) {
    try (InputStream in = level.getServer().getResourceManager().open(file)) {
      return NbtIo.readCompressed(in, NbtAccounter.unlimitedHeap());
    } catch (IOException error) {
      throw new UncheckedIOException(error);
    }
  }

  /** The game turns a misspelt block into air and ignores a misspelt property, so look them up. */
  private static void checkTemplate(GameTestHelper test, CompoundTag template, String name) {
    for (Tag entry : template.getList("palette", Tag.TAG_COMPOUND)) {
      CompoundTag state = (CompoundTag) entry;
      ResourceLocation id = ResourceLocation.parse(state.getString("Name"));
      test.assertTrue(BuiltInRegistries.BLOCK.containsKey(id), name + " uses unknown block " + id);
      Block block = BuiltInRegistries.BLOCK.get(id);
      CompoundTag properties = state.getCompound("Properties");
      for (String key : properties.getAllKeys()) {
        var property = block.getStateDefinition().getProperty(key);
        test.assertTrue(
            property != null && property.getValue(properties.getString(key)).isPresent(),
            name + " uses " + id + " with " + key + "=" + properties.getString(key));
      }
    }
    // A structure villager builds its trades while its chunk generates; the level 2 map trade
    // searches the world and would deadlock generation, so every merchant starts at level 1.
    ListTag entities = template.getList("entities", Tag.TAG_COMPOUND);
    for (Tag entity : entities) {
      CompoundTag data = ((CompoundTag) entity).getCompound("nbt");
      test.assertTrue(
          BuiltInRegistries.ENTITY_TYPE.containsKey(ResourceLocation.parse(data.getString("id"))),
          name + " holds unknown entity " + data.getString("id"));
      test.assertTrue(
          !data.contains("VillagerData") || data.getCompound("VillagerData").getInt("level") == 1,
          name + " has a merchant above level 1");
    }
  }
}
