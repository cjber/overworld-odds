package dev.cjber.overworldodds.config;

import dev.cjber.overworldodds.Feature;
import dev.cjber.overworldodds.Features;
import dev.cjber.overworldodds.OverworldOdds;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
//? if >=1.21 {
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.minecraft.core.HolderLookup;
import org.jetbrains.annotations.Nullable;
//?} else {
/*import net.minecraft.util.GsonHelper;
*///?}

/**
 * Data pack condition {@code overworldodds:feature_enabled}: a structure set, placed feature,
 * recipe or advancement carrying it in {@code fabric:load_conditions} loads only while its feature
 * is switched on, so a switched-off feature leaves new chunks alone. Read at world load.
 */
//? if >=1.21 {
public record FeatureEnabledCondition(String feature) implements ResourceCondition {
  public static final MapCodec<FeatureEnabledCondition> CODEC =
      RecordCodecBuilder.mapCodec(instance ->
          instance
              .group(Codec.STRING.fieldOf("feature").forGetter(FeatureEnabledCondition::feature))
              .apply(instance, FeatureEnabledCondition::new));

  public static final ResourceConditionType<FeatureEnabledCondition> TYPE =
      ResourceConditionType.create(OverworldOdds.id("feature_enabled"), CODEC);

  public static void register() {
    ResourceConditions.register(TYPE);
  }

  @Override
  public ResourceConditionType<?> getType() {
    return TYPE;
  }

  @Override
  public boolean test(@Nullable HolderLookup.Provider registries) {
    return enabled(feature);
  }
//?} else {
/*public final class FeatureEnabledCondition {
  private FeatureEnabledCondition() {}

  public static void register() {
    ResourceConditions.register(
        OverworldOdds.id("feature_enabled"),
        json -> enabled(GsonHelper.getAsString(json, "feature")));
  }
*///?}

  public static boolean enabled(String feature) {
    for (Feature<?> candidate : Features.ALL) {
      if (candidate.id().equals(feature)) return candidate.enabled();
    }
    OverworldOdds.LOGGER.warn("Unknown feature {} in a feature_enabled condition", feature);
    return false;
  }
}
