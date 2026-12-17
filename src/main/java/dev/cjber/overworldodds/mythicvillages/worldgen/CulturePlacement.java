package dev.cjber.overworldodds.mythicvillages.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.cjber.overworldodds.mythicvillages.MythicVillagesFeature;
import dev.cjber.overworldodds.mythicvillages.culture.Culture;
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
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;

/**
 * Random-spread placement for one culture's village. It reads the spacing multiplier and the
 * per-culture switch from the feature's config section, so a pack can thin out or turn off a
 * culture without editing the data pack. It stays a random-spread placement so that /locate and
 * explorer maps keep finding villages. It keeps clear of every structure set on its avoid list:
 * each list names only sets that come before it, so the checks never loop back on themselves.
 */
public final class CulturePlacement extends RandomSpreadStructurePlacement {
  private static final Codec<Culture> CULTURE_CODEC =
      Codec.STRING.comapFlatMap(
          id -> {
            Culture culture = Culture.byId(id);
            return culture == null
                ? DataResult.error(() -> "Unknown culture " + id)
                : DataResult.success(culture);
          },
          Culture::id);

  public static final MapCodec<CulturePlacement> CODEC =
      RecordCodecBuilder.mapCodec(instance ->
          instance
              .group(
                  CULTURE_CODEC.fieldOf("culture").forGetter(CulturePlacement::culture),
                  Codec.intRange(2, 4096)
                      .fieldOf("spacing")
                      .forGetter(CulturePlacement::baseSpacing),
                  Codec.intRange(0, 4095)
                      .fieldOf("separation")
                      .forGetter(CulturePlacement::baseSeparation),
                  Codec.INT.fieldOf("salt").forGetter(CulturePlacement::baseSalt),
                  Avoid.CODEC.listOf().fieldOf("avoid").forGetter(CulturePlacement::avoid))
              .apply(instance, CulturePlacement::create));

  public static final StructurePlacementType<CulturePlacement> TYPE = () -> CODEC;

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

  private final Culture culture;
  private final int baseSpacing;
  private final int baseSeparation;
  private final int baseSalt;
  private final List<Avoid> avoid;

  private CulturePlacement(
      Culture culture,
      int baseSpacing,
      int baseSeparation,
      int baseSalt,
      List<Avoid> avoid,
      int spacing,
      int separation) {
    super(
        Vec3i.ZERO,
        StructurePlacement.FrequencyReductionMethod.DEFAULT,
        1.0f,
        baseSalt,
        Optional.empty(),
        spacing,
        separation,
        RandomSpreadType.LINEAR);
    this.culture = culture;
    this.baseSpacing = baseSpacing;
    this.baseSeparation = baseSeparation;
    this.baseSalt = baseSalt;
    this.avoid = avoid;
  }

  private static CulturePlacement create(
      Culture culture, int spacing, int separation, int salt, List<Avoid> avoid) {
    int scaledSpacing = MythicVillagesFeature.settings().scaledSpacing(spacing);
    int scaledSeparation =
        MythicVillagesFeature.settings().scaledSeparation(separation, scaledSpacing);
    return new CulturePlacement(
        culture, spacing, separation, salt, avoid, scaledSpacing, scaledSeparation);
  }

  public Culture culture() {
    return culture;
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

  @Override
  protected boolean isPlacementChunk(ChunkGeneratorStructureState state, int chunkX, int chunkZ) {
    return MythicVillagesFeature.INSTANCE.enabled()
        && MythicVillagesFeature.settings().cultureEnabled(culture)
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

  @Override
  public StructurePlacementType<?> type() {
    return TYPE;
  }
}
