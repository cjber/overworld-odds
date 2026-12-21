package dev.cjber.overworldodds.mythicvillages.trade;

import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.compat.Compat;
import dev.cjber.overworldodds.mythicvillages.MythicVillagesFeature;
import dev.cjber.overworldodds.mythicvillages.culture.Culture;
import dev.cjber.overworldodds.mythicvillages.worldgen.VillageStructure;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
//? if >=1.21 {
import net.minecraft.world.level.chunk.status.ChunkStatus;
//?} else {
/*import net.minecraft.world.level.chunk.ChunkStatus;
*///?}
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.Structure.GenerationContext;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
//? if >=1.21.11 {
import com.mojang.serialization.Codec;
import java.util.ArrayList;
//?} else if >=1.21 {
/*import net.minecraft.core.HolderLookup;
*///?}
//? if <1.21.11 {
/*import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
*///?}
import net.minecraft.world.level.saveddata.SavedData;
//? if >=1.21.11 {
import net.minecraft.world.level.saveddata.SavedDataType;
//?}

//? if <26.4.1 {
/**
 * Finds the nearest next-culture village for a merchant map without running the expensive structure
 * search on the server thread. The worker only reads the immutable world-generation snapshot; the
 * server thread still checks existing structure starts and records each sold target, so successive
 * maps keep their exploration semantics.
 */
final class CultureMapSearch {
  private static final ExecutorService WORKER =
      Executors.newSingleThreadExecutor(
          task -> {
            Thread thread = new Thread(task, "overworld-odds map search");
            thread.setDaemon(true);
            return thread;
          });

  private CultureMapSearch() {}

  /**
   * Calls {@code callback} on the server thread with the map target, or null when no village can be
   * found. The caller decides whether a missing target still offers a trade.
   */
  static void find(
      ServerLevel level, BlockPos origin, Culture destination, Consumer<BlockPos> callback) {
    if (!level.getServer().getWorldData().worldGenOptions().generateStructures()) {
      callback.accept(null);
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
      callback.accept(null);
      return;
    }
    if (!MythicVillagesFeature.settings().cultureEnabled(destination)) {
      callback.accept(null);
      return;
    }
    ChunkGenerator generator = level.getChunkSource().getGenerator();
    BiomeSource biomeSource = generator.getBiomeSource();
    if (structure.biomes().stream().noneMatch(biomeSource.possibleBiomes()::contains)) {
      callback.accept(null);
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
    SearchState state =
        new SearchState(
            level,
            level.getServer(),
            level.dimension(),
            origin.getX() >> 4,
            origin.getZ() >> 4,
            spread,
            village,
            registries,
            generator,
            biomeSource,
            level.getChunkSource().randomState(),
            level.getStructureManager(),
            level.getSeed(),
            heightAccessor,
            MappedVillages.get(level),
            destination.id());
    step(state, callback);
  }

  private static void step(SearchState state, Consumer<BlockPos> callback) {
    CompletableFuture.supplyAsync(state::nextValidChunk, WORKER)
        .whenComplete(
            (candidate, error) -> {
              if (error != null) {
                OverworldOdds.LOGGER.warn("Village map search failed", error);
                return;
              }
              state.server.execute(
                  () -> {
                    if (state.server.getLevel(state.dimension) != state.level) return;
                    if (candidate == null) {
                      callback.accept(null);
                      return;
                    }
                    BlockPos target = verify(state, candidate);
                    if (target == null) {
                      step(state, callback);
                    } else {
                      callback.accept(target);
                    }
                  });
            });
  }

  private static BlockPos verify(SearchState state, ChunkPos candidate) {
    int chunkX = Compat.chunkX(candidate);
    int chunkZ = Compat.chunkZ(candidate);
    String key = state.keyPrefix + "|" + chunkX + "," + chunkZ;
    if (state.mapped.contains(key)) return null;
    ChunkAccess chunk =
        state.level.getChunkSource().getChunk(chunkX, chunkZ, ChunkStatus.STRUCTURE_STARTS, false);
    if (chunk != null) {
      StructureStart start = chunk.getStartForStructure(state.village);
      if (start == null || !Compat.structureValid(start)) return null;
      if (!start.canBeReferenced()) return null;
      state.level.structureManager().addReference(start);
      state.mapped.record(key);
      return state.spread.getLocatePos(start.getChunkPos());
    }
    state.mapped.record(key);
    return state.spread.getLocatePos(candidate);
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
    final VillageStructure village;
    final RegistryAccess registries;
    final ChunkGenerator generator;
    final BiomeSource biomeSource;
    final RandomState randomState;
    final StructureTemplateManager templates;
    final long seed;
    final LevelHeightAccessor heightAccessor;
    final MappedVillages mapped;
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
        VillageStructure village,
        RegistryAccess registries,
        ChunkGenerator generator,
        BiomeSource biomeSource,
        RandomState randomState,
        StructureTemplateManager templates,
        long seed,
        LevelHeightAccessor heightAccessor,
        MappedVillages mapped,
        String keyPrefix) {
      this.level = level;
      this.server = server;
      this.dimension = dimension;
      this.originChunkX = originChunkX;
      this.originChunkZ = originChunkZ;
      this.spread = spread;
      this.village = village;
      this.registries = registries;
      this.generator = generator;
      this.biomeSource = biomeSource;
      this.randomState = randomState;
      this.templates = templates;
      this.seed = seed;
      this.heightAccessor = heightAccessor;
      this.mapped = mapped;
      this.keyPrefix = keyPrefix;
    }

    ChunkPos nextValidChunk() {
      ChunkPos candidate;
      while ((candidate = nextCandidate()) != null) {
        GenerationContext context =
            new GenerationContext(
                registries,
                generator,
                biomeSource,
                randomState,
                templates,
                seed,
                candidate,
                heightAccessor,
                village.biomes()::contains);
        if (village.hasSite(context)) return candidate;
      }
      return null;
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
      java.util.function.Consumer<net.minecraft.core.BlockPos> callback) {
    callback.accept(null);
  }
}
*///?}
