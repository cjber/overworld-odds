package dev.cjber.overworldodds.retrogen;

import dev.cjber.overworldodds.compat.Compat;
import it.unimi.dsi.fastutil.longs.LongIterator;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
//? if >=1.21 {
import net.minecraft.world.level.chunk.status.ChunkStatus;
//?} else {
/*import net.minecraft.world.level.chunk.ChunkStatus;
*///?}
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.jetbrains.annotations.Nullable;

/**
 * Places structure starts and their blocks into chunks that already exist. Placement rules, biome
 * checks, weighted structure-set choices and loot come from the loaded registries and data files,
 * so structures from any mod or data pack work without naming them here.
 */
public final class StructureRetrogen {
  private StructureRetrogen() {}

  public record Result(
      int placed,
      int alreadyRecorded,
      int existingStarts,
      int unloadedChunks,
      int incomplete,
      int overlaps,
      boolean limitReached,
      List<String> placedNames) {}

  private record SetCandidate(
      StructurePlacement placement,
      List<StructureSet.StructureSelectionEntry> entries,
      Set<Structure> setStructures) {}

  /**
   * Scans the loaded chunks around {@code center}. When {@code preview} is true it computes the
   * same placements without writing starts, references, blocks, loot or placement records.
   */
  public static Result run(
      ServerLevel level,
      @Nullable Identifier target,
      int radius,
      BlockPos center,
      boolean preview,
      Settings settings) {
    ServerChunkCache chunkSource = level.getChunkSource();
    ChunkGenerator generator = chunkSource.getGenerator();
    ChunkGeneratorStructureState structureState = chunkSource.getGeneratorState();
    RandomState randomState = chunkSource.randomState();
    StructureManager structureManager = level.structureManager();
//? if >=26.4.1 {
/*    StructureTemplateManager templates = level.getStructureTemplateManager();
    Climate.Sampler climateSampler =
        randomState.createClimateSampler(
            net.minecraft.world.level.levelgen.densityfunction.SamplerContext.builder()
                .enableCaches()
                .build());
*///?} else {
    StructureTemplateManager templates = level.getStructureManager();
//?}
    RegistryAccess registries = level.registryAccess();
    Registry<Structure> structureRegistry = registries.lookupOrThrow(Registries.STRUCTURE);
    PlacedStructures placed = PlacedStructures.get(level);
    int maxPlacements = settings.placementLimit();

    List<SetCandidate> candidates = new ArrayList<>();
    boolean matchedTarget = false;
    for (StructureSet set : registries.lookupOrThrow(Registries.STRUCTURE_SET)) {
      List<StructureSet.StructureSelectionEntry> entries = new ArrayList<>();
      Set<Structure> setStructures = new HashSet<>();
      for (StructureSet.StructureSelectionEntry entry : set.structures()) {
        setStructures.add(entry.structure().value());
        ResourceKey<Structure> key = entry.structure().unwrapKey().orElse(null);
        if (key == null) continue;
        Identifier structureId = key.identifier();
        if (settings.isDisabled(structureId.toString())) continue;
        if (target == null) {
          entries.add(entry);
        } else if (structureId.equals(target)) {
          entries.add(entry);
          matchedTarget = true;
        }
      }
      if (!entries.isEmpty()) {
        candidates.add(new SetCandidate(set.placement(), entries, setStructures));
      }
    }
    if (target != null && !matchedTarget) {
      return new Result(0, 0, 0, 0, 0, 0, false, List.of());
    }

    int placedCount = 0;
    int alreadyRecorded = 0;
    int existingStarts = 0;
    int unloadedChunks = 0;
    int incomplete = 0;
    int overlaps = 0;
    boolean limitReached = false;
    List<String> placedNames = new ArrayList<>();
    ChunkPos centerChunk = Compat.chunkPos(center);

    scan:
    for (int dx = -radius; dx <= radius; dx++) {
      for (int dz = -radius; dz <= radius; dz++) {
        if (dx * dx + dz * dz > radius * radius) continue;
        int chunkX = Compat.chunkX(centerChunk) + dx;
        int chunkZ = Compat.chunkZ(centerChunk) + dz;
        ChunkAccess chunk = chunkSource.getChunk(chunkX, chunkZ, ChunkStatus.FULL, false);
        if (chunk == null) {
          unloadedChunks++;
          continue;
        }
        ChunkPos chunkPos = new ChunkPos(chunkX, chunkZ);
        SectionPos sectionPos = SectionPos.bottomOf(chunk);

        for (SetCandidate candidate : candidates) {
          boolean hasExisting = false;
          for (Structure setStructure : candidate.setStructures()) {
            StructureStart existing = chunk.getStartForStructure(setStructure);
            if (existing != null && Compat.structureValid(existing)) {
              hasExisting = true;
              break;
            }
          }
          if (hasExisting) {
            existingStarts++;
            continue;
          }
          if (!candidate.placement().isStructureChunk(structureState, chunkX, chunkZ)) continue;

          List<StructureSet.StructureSelectionEntry> remaining =
              new ArrayList<>(candidate.entries());
          WorldgenRandom choiceRandom = new WorldgenRandom(new LegacyRandomSource(0));
          choiceRandom.setLargeFeatureSeed(structureState.getLevelSeed(), chunkX, chunkZ);

          while (!remaining.isEmpty()) {
            int totalWeight = 0;
            for (StructureSet.StructureSelectionEntry entry : remaining) {
              totalWeight += entry.weight();
            }
            int pick = choiceRandom.nextInt(totalWeight);
            int index = 0;
            for (; index < remaining.size(); index++) {
              pick -= remaining.get(index).weight();
              if (pick < 0) break;
            }
            Holder<Structure> structureEntry = remaining.get(index).structure();
            Structure structure = structureEntry.value();
            ResourceKey<Structure> structureKey = structureEntry.unwrapKey().orElse(null);
            if (structureKey == null) {
              remaining.remove(index);
              continue;
            }

            Identifier structureId = structureKey.identifier();
            String recordKey = PlacedStructures.key(level, structureId, chunkX, chunkZ);
            if (placed.contains(recordKey)) {
              alreadyRecorded++;
              break;
            }

            Predicate<Holder<Biome>> biomePredicate = structure.biomes()::contains;
//? if >=26.4.1 {
/*            StructureStart start =
                structure.generate(
                    structureEntry,
                    level.dimension(),
                    registries,
                    generator,
                    generator.getBiomeSource(),
                    climateSampler,
                    randomState,
                    templates,
                    structureState.getLevelSeed(),
                    chunkPos,
                    level,
                    biomePredicate);
*///?} else if >=1.21.11 {
            StructureStart start =
                structure.generate(
                    structureEntry,
                    level.dimension(),
                    registries,
                    generator,
                    generator.getBiomeSource(),
                    randomState,
                    templates,
                    structureState.getLevelSeed(),
                    chunkPos,
                    0,
                    level,
                    biomePredicate);
//?} else {
/*            StructureStart start =
                structure.generate(
                    registries,
                    generator,
                    generator.getBiomeSource(),
                    randomState,
                    templates,
                    structureState.getLevelSeed(),
                    chunkPos,
                    0,
                    level,
                    biomePredicate);
*///?}
            if (!Compat.structureValid(start)) {
              remaining.remove(index);
              continue;
            }

            BoundingBox box = start.getBoundingBox();
            ChunkPos minChunk =
                new ChunkPos(
                    SectionPos.blockToSectionCoord(box.minX()),
                    SectionPos.blockToSectionCoord(box.minZ()));
            ChunkPos maxChunk =
                new ChunkPos(
                    SectionPos.blockToSectionCoord(box.maxX()),
                    SectionPos.blockToSectionCoord(box.maxZ()));
            List<ChunkPos> positions = ChunkPos.rangeClosed(minChunk, maxChunk).toList();
            List<ChunkAccess> coveredChunks = new ArrayList<>(positions.size());
            boolean allLoaded = true;
            for (ChunkPos coveredPos : positions) {
              ChunkAccess covered =
                  chunkSource.getChunk(Compat.chunkX(coveredPos), Compat.chunkZ(coveredPos), ChunkStatus.FULL, false);
              if (covered == null) {
                allLoaded = false;
                break;
              }
              coveredChunks.add(covered);
            }
            if (!allLoaded) {
              incomplete++;
              break;
            }
            if (overlapsExistingStart(chunkSource, coveredChunks, box)) {
              overlaps++;
              break;
            }

            if (!preview) {
//? if >=26.4.1 {
/*              structureManager.setStartForStructure(structure, start, chunk);
*///?} else {
              structureManager.setStartForStructure(sectionPos, structure, start, chunk);
//?}
              for (int i = 0; i < positions.size(); i++) {
                ChunkPos coveredPos = positions.get(i);
                if (Math.abs(Compat.chunkX(coveredPos) - chunkX) <= 8
                    && Math.abs(Compat.chunkZ(coveredPos) - chunkZ) <= 8) {
                  coveredChunks.get(i).addReferenceForStructure(structure, Compat.packChunkPos(chunkPos));
                }
              }

              int featureIndex = featureStepIndex(structureRegistry, structure);
              int stepOrdinal = structure.step().ordinal();
              for (ChunkPos coveredPos : positions) {
                WorldgenRandom placeRandom = new WorldgenRandom(new LegacyRandomSource(0));
                long populationSeed =
                    placeRandom.setDecorationSeed(
                        level.getSeed(), coveredPos.getMinBlockX(), coveredPos.getMinBlockZ());
                placeRandom.setFeatureSeed(populationSeed, featureIndex, stepOrdinal);
                BoundingBox chunkBox =
                    new BoundingBox(
                        coveredPos.getMinBlockX(),
                        level.getMinY() + 1,
                        coveredPos.getMinBlockZ(),
                        coveredPos.getMaxBlockX(),
                        level.getMaxY() - 1,
                        coveredPos.getMaxBlockZ());
                start.placeInChunk(
                    level, structureManager, generator, placeRandom, chunkBox, coveredPos);
              }
              placed.record(recordKey);
            }

            placedCount++;
            placedNames.add(structureId + " at " + chunkX + ", " + chunkZ);
            if (placedCount >= maxPlacements) {
              limitReached = true;
              break scan;
            }
            break;
          }
        }
      }
    }

    return new Result(
        placedCount,
        alreadyRecorded,
        existingStarts,
        unloadedChunks,
        incomplete,
        overlaps,
        limitReached,
        placedNames);
  }

  private static boolean overlapsExistingStart(
      ServerChunkCache chunkSource, List<ChunkAccess> coveredChunks, BoundingBox box) {
    for (ChunkAccess covered : coveredChunks) {
      for (StructureStart existing : covered.getAllStarts().values()) {
        if (Compat.structureValid(existing) && existing.getBoundingBox().intersects(box)) return true;
      }
      for (Map.Entry<Structure, it.unimi.dsi.fastutil.longs.LongSet> reference :
          covered.getAllReferences().entrySet()) {
        LongIterator iterator = reference.getValue().longIterator();
        while (iterator.hasNext()) {
          ChunkPos origin = Compat.chunkPos(iterator.nextLong());
          if (origin.equals(covered.getPos())) continue;
          ChunkAccess originChunk =
              chunkSource.getChunk(Compat.chunkX(origin), Compat.chunkZ(origin), ChunkStatus.FULL, false);
          if (originChunk == null) continue;
          StructureStart existing = originChunk.getStartForStructure(reference.getKey());
          if (existing != null
              && Compat.structureValid(existing)
              && existing.getBoundingBox().intersects(box)) {
            return true;
          }
        }
      }
    }
    return false;
  }

  private static int featureStepIndex(Registry<Structure> registry, Structure structure) {
    GenerationStep.Decoration step = structure.step();
    int index = 0;
    for (Structure candidate : registry) {
      if (candidate == structure) return index;
      if (candidate.step() == step) index++;
    }
    return 0;
  }
}
