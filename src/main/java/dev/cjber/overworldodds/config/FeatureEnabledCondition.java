package dev.cjber.overworldodds.config;

import dev.cjber.overworldodds.Feature;
import dev.cjber.overworldodds.Features;
import dev.cjber.overworldodds.OverworldOdds;

/** Decides whether a feature is switched on for its data pack condition. */
public final class FeatureEnabledCondition {
  private FeatureEnabledCondition() {}

  public static boolean enabled(String feature) {
    for (Feature<?> candidate : Features.ALL) {
      if (candidate.id().equals(feature)) return candidate.enabled();
    }
    OverworldOdds.LOGGER.warn("Unknown feature {} in a feature_enabled condition", feature);
    return false;
  }
}
