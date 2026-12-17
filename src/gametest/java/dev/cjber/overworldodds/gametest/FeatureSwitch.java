package dev.cjber.overworldodds.gametest;

import dev.cjber.overworldodds.Feature;

/**
 * Runs a test body with a feature switched on or off and restores the switch before returning. Game
 * tests share one server thread, so the change never leaks into another test.
 */
public final class FeatureSwitch {
  private FeatureSwitch() {}

  public static void with(Feature<?> feature, boolean enabled, Runnable body) {
    boolean saved = feature.enabled();
    feature.setEnabled(enabled);
    try {
      body.run();
    } finally {
      feature.setEnabled(saved);
    }
  }
}
