package dev.cjber.overworldodds.mythicvillages.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.cjber.overworldodds.mythicvillages.MythicVillagesFeature;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
//? if <26.4.1 {
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;
//?}

/**
 * Random-spread placement for the mythic villages. All four cultures share one structure set, as
 * vanilla's villages do: each start tries a culture and falls back to another whose biome fits, so
 * two villages never overlap. It reads the spacing multiplier from the feature's config section, so
 * a pack can thin villages out without editing the data pack, and stays a random-spread placement
 * so that /locate and explorer maps keep finding villages. It keeps clear of every structure set on
 * its avoid list.
 */
public final class VillagePlacement extends RandomSpreadStructurePlacement {
//? if >=1.21 {
  public static final MapCodec<VillagePlacement> CODEC =
      RecordCodecBuilder.mapCodec(instance ->
//?} else {
/*  public static final Codec<VillagePlacement> CODEC =
      RecordCodecBuilder.create(instance ->
*///?}
          instance
              .group(
                  Codec.intRange(2, 4096)
                      .fieldOf("spacing")
                      .forGetter(VillagePlacement::baseSpacing),
                  Codec.intRange(0, 4095)
                      .fieldOf("separation")
                      .forGetter(VillagePlacement::baseSeparation),
                  Codec.INT.fieldOf("salt").forGetter(VillagePlacement::baseSalt),
                  Avoid.CODEC.listOf().fieldOf("avoid").forGetter(VillagePlacement::avoid))
              .apply(instance, VillagePlacement::create));

//? if <26.4.1 {
  public static final StructurePlacementType<VillagePlacement> TYPE = () -> CODEC;
//?}

  /**
   * Keeps a village this many chunks from any start of another structure set. A set the level does
   * not have, such as one whose feature is turned off, is skipped.
   */
  public record Avoid(ResourceKey<StructureSet> set, int chunkCount) {
    static final Codec<Avoid> CODEC =
        RecordCodecBuilder.create(instance ->
            instance
                .group(
                    ResourceKey.codec(Registries.STRUCTURE_SET)
                        .fieldOf("structure_set")
                        .forGetter(Avoid::set),
                    Codec.intRange(1, 16).fieldOf("chunk_count").forGetter(Avoid::chunkCount))
                .apply(instance, Avoid::new));
  }

  private final int baseSpacing;
  private final int baseSeparation;
  private final int baseSalt;
  private final List<Avoid> avoid;

  private VillagePlacement(
      int baseSpacing,
      int baseSeparation,
      int baseSalt,
      List<Avoid> avoid,
      int spacing,
      int separation) {
    super(
        Vec3i.ZERO,
//? if >=26.4.1 {
/*        net.minecraft.world.level.levelgen.structure.placement.AbstractSpreadingStructurePlacement
            .FrequencyReductionMethod.DEFAULT,
*///?} else {
        StructurePlacement.FrequencyReductionMethod.DEFAULT,
//?}
        1.0f,
        baseSalt,
        Optional.empty(),
        spacing,
        separation,
        RandomSpreadType.LINEAR);
    this.baseSpacing = baseSpacing;
    this.baseSeparation = baseSeparation;
    this.baseSalt = baseSalt;
    this.avoid = avoid;
  }

  private static VillagePlacement create(int spacing, int separation, int salt, List<Avoid> avoid) {
    int scaledSpacing = MythicVillagesFeature.settings().scaledSpacing(spacing);
    int scaledSeparation =
        MythicVillagesFeature.settings().scaledSeparation(separation, scaledSpacing);
    return new VillagePlacement(spacing, separation, salt, avoid, scaledSpacing, scaledSeparation);
  }

  private int baseSpacing() {
    return baseSpacing;
  }

  private int baseSeparation() {
    return baseSeparation;
  }

  private int baseSalt() {
    return baseSalt;
  }

  private List<Avoid> avoid() {
    return avoid;
  }

//? if >=1.21 {
  @Override
  protected boolean isPlacementChunk(ChunkGeneratorStructureState state, int chunkX, int chunkZ) {
    return MythicVillagesFeature.INSTANCE.enabled()
        && super.isPlacementChunk(state, chunkX, chunkZ);
  }

  @Override
  public boolean applyInteractionsWithOtherStructures(
      ChunkGeneratorStructureState state, int chunkX, int chunkZ) {
    return state.possibleStructureSets().stream()
        .noneMatch(set ->
            avoid.stream()
                .anyMatch(rule ->
                    set.is(rule.set())
                        && state.hasStructureChunkInRange(set, chunkX, chunkZ, rule.chunkCount())));
  }
//?} else {
/*  @Override
  protected boolean isPlacementChunk(ChunkGeneratorStructureState state, int chunkX, int chunkZ) {
    return MythicVillagesFeature.INSTANCE.enabled()
        && super.isPlacementChunk(state, chunkX, chunkZ)
        && keepsClear(state, chunkX, chunkZ);
  }

  private boolean keepsClear(ChunkGeneratorStructureState state, int chunkX, int chunkZ) {
    return state.possibleStructureSets().stream()
        .noneMatch(set ->
            avoid.stream()
                .anyMatch(rule ->
                    set.is(rule.set())
                        && state.hasStructureChunkInRange(set, chunkX, chunkZ, rule.chunkCount())));
  }
*///?}

//? if >=26.4.1 {
/*  @Override
  @SuppressWarnings("unchecked")
  public MapCodec<RandomSpreadStructurePlacement> codec() {
    return (MapCodec<RandomSpreadStructurePlacement>) (MapCodec<?>) CODEC;
  }
*///?} else {
  @Override
  public StructurePlacementType<?> type() {
    return TYPE;
  }
//?}
}
