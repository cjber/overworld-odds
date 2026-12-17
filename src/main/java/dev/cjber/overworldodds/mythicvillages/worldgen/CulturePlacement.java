package dev.cjber.overworldodds.mythicvillages.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.cjber.overworldodds.mythicvillages.MythicVillagesFeature;
import dev.cjber.overworldodds.mythicvillages.culture.Culture;
import java.util.Optional;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;

/**
 * Random-spread placement for one culture's village. It reads the spacing multiplier and the
 * per-culture switch from the feature's config section, so a pack can thin out or turn off a
 * culture without editing the data pack. It stays a random-spread placement so that /locate and
 * explorer maps keep finding villages, and its exclusion zone keeps it off vanilla villages.
 */
// Data packs can only name an exclusion zone through this class, deprecated or not.
@SuppressWarnings("deprecation")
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
                  StructurePlacement.ExclusionZone.CODEC
                      .fieldOf("exclusion_zone")
                      .forGetter(CulturePlacement::zone))
              .apply(instance, CulturePlacement::create));

  public static final StructurePlacementType<CulturePlacement> TYPE = () -> CODEC;

  private final Culture culture;
  private final int baseSpacing;
  private final int baseSeparation;
  private final int baseSalt;
  private final StructurePlacement.ExclusionZone zone;

  private CulturePlacement(
      Culture culture,
      int baseSpacing,
      int baseSeparation,
      int baseSalt,
      StructurePlacement.ExclusionZone zone,
      int spacing,
      int separation) {
    super(
        Vec3i.ZERO,
        StructurePlacement.FrequencyReductionMethod.DEFAULT,
        1.0f,
        baseSalt,
        Optional.of(zone),
        spacing,
        separation,
        RandomSpreadType.LINEAR);
    this.culture = culture;
    this.baseSpacing = baseSpacing;
    this.baseSeparation = baseSeparation;
    this.baseSalt = baseSalt;
    this.zone = zone;
  }

  private static CulturePlacement create(
      Culture culture,
      int spacing,
      int separation,
      int salt,
      StructurePlacement.ExclusionZone zone) {
    int scaledSpacing = MythicVillagesFeature.settings().scaledSpacing(spacing);
    int scaledSeparation =
        MythicVillagesFeature.settings().scaledSeparation(separation, scaledSpacing);
    return new CulturePlacement(
        culture, spacing, separation, salt, zone, scaledSpacing, scaledSeparation);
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

  private StructurePlacement.ExclusionZone zone() {
    return zone;
  }

  @Override
  protected boolean isPlacementChunk(ChunkGeneratorStructureState state, int chunkX, int chunkZ) {
    return MythicVillagesFeature.INSTANCE.enabled()
        && MythicVillagesFeature.settings().cultureEnabled(culture)
        && super.isPlacementChunk(state, chunkX, chunkZ);
  }

  @Override
  public StructurePlacementType<?> type() {
    return TYPE;
  }
}
