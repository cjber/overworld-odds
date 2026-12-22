package dev.cjber.overworldodds.mythicvillages.trade;

import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.compat.Compat;
import dev.cjber.overworldodds.mythicvillages.MythicVillagesFeature;
import dev.cjber.overworldodds.mythicvillages.culture.Culture;
import dev.cjber.overworldodds.mythicvillages.worldgen.VillageStructure;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.visitors.CollectFields;
import net.minecraft.nbt.visitors.FieldSelector;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.storage.LevelResource;
//? if >=1.21.11 {
import com.mojang.serialization.Codec;
//?} else if >=1.21 {
/*import net.minecraft.core.HolderLookup;
*///?}
//? if <1.21.11 {
/*import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
*///?}
import net.minecraft.world.level.saveddata.SavedData;
//? if >=1.21.11 {
import net.minecraft.world.level.saveddata.SavedDataType;
//?}

//? if <26.4.1 {
/**
 * Finds the nearest next-culture village for a merchant map without running the expensive structure
 * search on the server thread. The worker only reads an immutable world-generation snapshot to
 * predict a village start; the server thread then checks the chunk storage for an existing start
 * and records each sold target, so maps keep their exploration semantics without loading chunks
 * on the server thread.
 */
final class CultureMapSearch {
  private static final ExecutorService WORKER =
      Executors.newSingleThreadExecutor(
          task -> {
            Thread thread = new Thread(task, "overworld-odds map search");
            thread.setDaemon(true);
            return thread;
          });
  private static final long PROBE_TIMEOUT_SECONDS = 10;

  private CultureMapSearch() {}

  /**
   * Calls {@code deliver} on the server thread with a map target or null if none was found.
   * Returning false leaves the destination available to another merchant.
   */
  static void find(
      ServerLevel level, BlockPos origin, Culture destination, Predicate<BlockPos> deliver) {
    if (!level.getServer().getWorldData().worldGenOptions().generateStructures()) {
      deliver.test(null);
      return;
    }
    RegistryAccess registries = level.registryAccess();
    Structure structure =
        registries
            .lookupOrThrow(Registries.STRUCTURE)
            .getOptional(
                ResourceKey.create(
                    Registries.STRUCTURE,
                    MythicVillagesFeature.data(destination.villageStructureId())))
            .orElse(null);
    StructureSet set =
        registries
            .lookupOrThrow(Registries.STRUCTURE_SET)
            .getOptional(
                ResourceKey.create(
                    Registries.STRUCTURE_SET, MythicVillagesFeature.data("villages")))
            .orElse(null);
    if (!(structure instanceof VillageStructure village)
        || set == null
        || !(set.placement() instanceof RandomSpreadStructurePlacement spread)) {
      deliver.test(null);
      return;
    }
    if (!MythicVillagesFeature.settings().cultureEnabled(destination)) {
      deliver.test(null);
      return;
    }
    ChunkGenerator generator = level.getChunkSource().getGenerator();
    BiomeSource biomeSource = generator.getBiomeSource();
    if (structure.biomes().stream().noneMatch(biomeSource.possibleBiomes()::contains)) {
      deliver.test(null);
      return;
    }
    int minY = level.getMinY();
    int height = level.getHeight();
    LevelHeightAccessor heightAccessor =
        new LevelHeightAccessor() {
          @Override
          public int getHeight() {
            return height;
          }

          @Override
          public int getMinY() {
            return minY;
          }
        };
    MappedVillages mapped = MappedVillages.get(level);
    Path regionFolder =
        DimensionType.getStorageFolder(
                level.dimension(), level.getServer().getWorldPath(LevelResource.ROOT))
            .resolve("region");
    SearchState state =
        new SearchState(
            level,
            level.getServer(),
            level.dimension(),
            origin.getX() >> 4,
            origin.getZ() >> 4,
            spread,
            set,
            village,
            MythicVillagesFeature.data(destination.villageStructureId()).toString(),
            registries,
            generator,
            biomeSource,
            level.getChunkSource().randomState(),
            level.getChunkSource().getGeneratorState(),
            level.getStructureManager(),
            level.getSeed(),
            heightAccessor,
            level.getChunkSource(),
            mapped,
            mapped.snapshot(),
            regionFolder,
            destination.id());
    step(state, deliver);
  }

  private static void step(SearchState state, Predicate<BlockPos> deliver) {
    CompletableFuture.supplyAsync(state::nextValidChunk, WORKER)
        .whenComplete(
            (candidate, error) -> {
              if (error != null) {
                OverworldOdds.LOGGER.warn("Village map search failed", error);
              }
              state.server.execute(
                  () -> {
                    if (state.server.getLevel(state.dimension) != state.level) return;
                    if (candidate == null) deliver.test(null);
                    else probe(state, candidate, deliver);
                  });
            });
  }

  private static void probe(SearchState state, ChunkPos candidate, Predicate<BlockPos> deliver) {
    int chunkX = Compat.chunkX(candidate);
    int chunkZ = Compat.chunkZ(candidate);
    String key = state.keyPrefix + "|" + chunkX + "," + chunkZ;
    if (state.mapped.contains(key)) {
      step(state, deliver);
      return;
    }
    Path regionFile =
        state.regionFolder.resolve("r." + (chunkX >> 5) + "." + (chunkZ >> 5) + ".mca");
    if (!Files.isRegularFile(regionFile)) {
      accept(state, candidate, key, deliver);
      return;
    }
    CollectFields fields =
        new CollectFields(
            new FieldSelector(IntTag.TYPE, "DataVersion"),
            new FieldSelector("Level", "Structures", CompoundTag.TYPE, "Starts"),
            new FieldSelector("structures", CompoundTag.TYPE, "starts"));
    state
        .chunkSource
        .chunkScanner()
        .scanChunk(candidate, fields)
        .orTimeout(PROBE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .whenComplete(
            (ignored, error) -> {
              boolean available =
                  error == null && targetAvailable(fields.getResult(), state.targetId);
              state.server.execute(
                  () -> {
                    if (state.server.getLevel(state.dimension) != state.level) return;
                    if (!available) {
                      if (error != null) {
                        OverworldOdds.LOGGER.warn(
                            "Could not check the village map target at {}", candidate, error);
                      }
                      step(state, deliver);
                      return;
                    }
                    accept(state, candidate, key, deliver);
                  });
            });
  }

  private static void accept(
      SearchState state, ChunkPos candidate, String key, Predicate<BlockPos> deliver) {
    if (state.mapped.contains(key)) {
      step(state, deliver);
      return;
    }
    BlockPos target = state.spread.getLocatePos(candidate);
    if (!deliver.test(target)) return;
    state.mapped.record(key);
  }

  /** True when the stored chunk has no target start yet, or has one still open to a map. */
  private static boolean targetAvailable(Tag result, String targetId) {
    if (!(result instanceof CompoundTag root) || !has(root, "DataVersion")) return true;
    CompoundTag starts = starts(root);
    if (starts == null || !has(starts, targetId)) return false;
    CompoundTag start = child(starts, targetId);
    if (start.isEmpty() || "INVALID".equals(string(start, "id"))) return false;
    return intValue(start, "references") == 0;
  }

  private static CompoundTag starts(CompoundTag root) {
    if (has(root, "structures")) {
      CompoundTag structures = child(root, "structures");
      if (has(structures, "starts")) return child(structures, "starts");
    }
    if (has(root, "Level")) {
      CompoundTag level = child(root, "Level");
      if (has(level, "Structures")) {
        CompoundTag structures = child(level, "Structures");
        if (has(structures, "Starts")) return child(structures, "Starts");
      }
    }
    return null;
  }

  private static boolean has(CompoundTag tag, String key) {
//? if >=1.21.11 {
    return tag.contains(key);
//?} else {
/*    return tag.contains(key);
*///?}
  }

  private static CompoundTag child(CompoundTag tag, String key) {
//? if >=1.21.11 {
    return tag.getCompoundOrEmpty(key);
//?} else {
/*    return tag.getCompound(key);
*///?}
  }

  private static int intValue(CompoundTag tag, String key) {
//? if >=1.21.11 {
    return tag.getIntOr(key, 0);
//?} else {
/*    return tag.getInt(key);
*///?}
  }

  private static String string(CompoundTag tag, String key) {
//? if >=1.21.11 {
    return tag.getStringOr(key, "");
//?} else {
/*    return tag.getString(key);
*///?}
  }

  private static final class MappedVillages extends SavedData {
    private static final String STORAGE_KEY = "overworldodds_mythic_village_maps";
    private static final String LIST_KEY = "targets";
//? if >=1.21.11 {
    private static final Codec<MappedVillages> CODEC =
        Codec.STRING
            .listOf()
            .xmap(
                list -> new MappedVillages(new HashSet<>(list)),
                state -> new ArrayList<>(state.targets));
    private static final SavedDataType<MappedVillages> TYPE =
        new SavedDataType<>(
            STORAGE_KEY, MappedVillages::new, CODEC, net.minecraft.util.datafix.DataFixTypes.LEVEL);
//?} else if >=1.21 {
/*    private static final SavedData.Factory<MappedVillages> FACTORY =
        new SavedData.Factory<>(
            MappedVillages::new, MappedVillages::load,
            net.minecraft.util.datafix.DataFixTypes.LEVEL);
*///?}

    private final Set<String> targets = new HashSet<>();

    private MappedVillages() {}

    private MappedVillages(Set<String> targets) {
      this.targets.addAll(targets);
    }

    static MappedVillages get(ServerLevel level) {
//? if >=1.21.11 {
      return level.getDataStorage().computeIfAbsent(TYPE);
//?} else if >=1.21 {
/*      return level.getDataStorage().computeIfAbsent(FACTORY, STORAGE_KEY);
*///?} else {
/*      return level.getDataStorage()
          .computeIfAbsent(MappedVillages::load, MappedVillages::new, STORAGE_KEY);
*///?}
    }

    boolean contains(String key) {
      return targets.contains(key);
    }

    Set<String> snapshot() {
      return new HashSet<>(targets);
    }

    void record(String key) {
      if (targets.add(key)) setDirty();
    }

//? if <1.21.11 {
    /*@Override
//? if >=1.21 {
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
//?} else {
/^    public CompoundTag save(CompoundTag tag) {
^///?}
      ListTag list = new ListTag();
      for (String key : targets) list.add(StringTag.valueOf(key));
      tag.put(LIST_KEY, list);
      return tag;
    }

//? if >=1.21 {
    private static MappedVillages load(CompoundTag tag, HolderLookup.Provider registries) {
//?} else {
/^    private static MappedVillages load(CompoundTag tag) {
^///?}
      MappedVillages state = new MappedVillages();
      ListTag list = tag.getList(LIST_KEY, Tag.TAG_STRING);
      for (int i = 0; i < list.size(); i++) state.targets.add(list.getString(i));
      return state;
    }
*///?}
  }

  private static final class SearchState {
    final ServerLevel level;
    final MinecraftServer server;
    final ResourceKey<Level> dimension;
    final int originChunkX;
    final int originChunkZ;
    final RandomSpreadStructurePlacement spread;
    final StructureSet villageSet;
    final VillageStructure village;
    final String targetId;
    final RegistryAccess registries;
    final ChunkGenerator generator;
    final BiomeSource biomeSource;
    final RandomState randomState;
    final ChunkGeneratorStructureState generatorState;
    final StructureTemplateManager templates;
    final long seed;
    final LevelHeightAccessor heightAccessor;
    final ServerChunkCache chunkSource;
    final MappedVillages mapped;
    final Set<String> mappedSnapshot;
    final Path regionFolder;
    final String keyPrefix;
    int ring;
    int i;
    int j;

    SearchState(
        ServerLevel level,
        MinecraftServer server,
        ResourceKey<Level> dimension,
        int originChunkX,
        int originChunkZ,
        RandomSpreadStructurePlacement spread,
        StructureSet villageSet,
        VillageStructure village,
        String targetId,
        RegistryAccess registries,
        ChunkGenerator generator,
        BiomeSource biomeSource,
        RandomState randomState,
        ChunkGeneratorStructureState generatorState,
        StructureTemplateManager templates,
        long seed,
        LevelHeightAccessor heightAccessor,
        ServerChunkCache chunkSource,
        MappedVillages mapped,
        Set<String> mappedSnapshot,
        Path regionFolder,
        String keyPrefix) {
      this.level = level;
      this.server = server;
      this.dimension = dimension;
      this.originChunkX = originChunkX;
      this.originChunkZ = originChunkZ;
      this.spread = spread;
      this.villageSet = villageSet;
      this.village = village;
      this.targetId = targetId;
      this.registries = registries;
      this.generator = generator;
      this.biomeSource = biomeSource;
      this.randomState = randomState;
      this.generatorState = generatorState;
      this.templates = templates;
      this.seed = seed;
      this.heightAccessor = heightAccessor;
      this.chunkSource = chunkSource;
      this.mapped = mapped;
      this.mappedSnapshot = mappedSnapshot;
      this.regionFolder = regionFolder;
      this.keyPrefix = keyPrefix;
    }

    ChunkPos nextValidChunk() {
      ChunkPos candidate;
      while (!server.isStopped() && (candidate = nextCandidate()) != null) {
        int chunkX = Compat.chunkX(candidate);
        int chunkZ = Compat.chunkZ(candidate);
        String key = keyPrefix + "|" + chunkX + "," + chunkZ;
        if (mappedSnapshot.contains(key)) continue;
        if (!spread.isStructureChunk(generatorState, chunkX, chunkZ)) continue;
        if (hasTargetVillage(candidate)) return candidate;
      }
      return null;
    }

    /**
     * Mirrors the mandatory chunk-centre biome check in {@code VillageStructure.findSite}.
     * findSite samples this height and returns empty when the predicate fails, before sampling the
     * surroundings or placing pieces, so a false result proves the destination cannot start here.
     * A true result is only necessary: the weighted roll below still has to select the destination.
     */
    private boolean destinationCanStart(ChunkPos chunk) {
      int x = chunk.getMiddleBlockX();
      int z = chunk.getMiddleBlockZ();
      int y =
          generator.getFirstFreeHeight(
              x, z, Heightmap.Types.WORLD_SURFACE_WG, heightAccessor, randomState);
      return village
          .biomes()
          .contains(
              biomeSource.getNoiseBiome(
                  QuartPos.fromBlock(x),
                  QuartPos.fromBlock(y),
                  QuartPos.fromBlock(z),
                  randomState.sampler()));
    }

    private boolean hasTargetVillage(ChunkPos chunk) {
      if (!destinationCanStart(chunk)) return false;
      List<StructureSet.StructureSelectionEntry> remaining =
          new ArrayList<>(villageSet.structures());
      WorldgenRandom choiceRandom = new WorldgenRandom(new LegacyRandomSource(0));
      choiceRandom.setLargeFeatureSeed(seed, Compat.chunkX(chunk), Compat.chunkZ(chunk));
      while (!remaining.isEmpty()) {
        int totalWeight = 0;
        for (StructureSet.StructureSelectionEntry entry : remaining) {
          totalWeight += entry.weight();
        }
        if (totalWeight <= 0) return false;
        int pick = choiceRandom.nextInt(totalWeight);
        int index = 0;
        for (; index < remaining.size(); index++) {
          pick -= remaining.get(index).weight();
          if (pick < 0) break;
        }
        StructureSet.StructureSelectionEntry entry = remaining.get(index);
        Structure structure = entry.structure().value();
        StructureStart start = generate(entry, structure, chunk);
        if (Compat.structureValid(start)) return structure == village;
        remaining.remove(index);
      }
      return false;
    }

    private StructureStart generate(
        StructureSet.StructureSelectionEntry entry, Structure structure, ChunkPos chunk) {
      Predicate<net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome>> biomes =
          structure.biomes()::contains;
//? if >=1.21.11 {
      return structure.generate(
          entry.structure(),
          dimension,
          registries,
          generator,
          biomeSource,
          randomState,
          templates,
          seed,
          chunk,
          0,
          heightAccessor,
          biomes);
//?} else {
/*      return structure.generate(
          registries,
          generator,
          biomeSource,
          randomState,
          templates,
          seed,
          chunk,
          0,
          heightAccessor,
          biomes);
*///?}
    }

    private ChunkPos nextCandidate() {
      while (ring <= CultureMapTrade.SEARCH_RADIUS) {
        if (i > ring) {
          ring++;
          i = -ring;
          j = -ring;
          continue;
        }
        if (j > ring) {
          i++;
          j = -ring;
          continue;
        }
        int ci = i;
        int cj = j;
        j++;
        if (Math.abs(ci) != ring && Math.abs(cj) != ring) continue;
        return spread.getPotentialStructureChunk(
            seed, originChunkX + spread.spacing() * ci, originChunkZ + spread.spacing() * cj);
      }
      return null;
    }
  }
}
//?} else {
/*final class CultureMapSearch {
  private CultureMapSearch() {}

  static void find(
      net.minecraft.server.level.ServerLevel level,
      net.minecraft.core.BlockPos origin,
      dev.cjber.overworldodds.mythicvillages.culture.Culture destination,
      java.util.function.Predicate<net.minecraft.core.BlockPos> deliver) {}
}
*///?}
