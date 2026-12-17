package dev.cjber.overworldodds.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/** Lenient reads for a config section: a missing or wrongly typed value gives the fallback. */
public final class JsonRead {
  private JsonRead() {}

  public static boolean bool(JsonObject section, String key, boolean fallback) {
    JsonElement value = section.get(key);
    return value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean()
        ? value.getAsBoolean()
        : fallback;
  }

  /** A finite number; anything else gives the fallback. */
  public static double number(JsonObject section, String key, double fallback) {
    JsonElement value = section.get(key);
    if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
      return fallback;
    }
    double number = value.getAsDouble();
    return Double.isFinite(number) ? number : fallback;
  }

  /** A finite number clamped to the range; anything else gives the fallback. */
  public static double number(
      JsonObject section, String key, double fallback, double min, double max) {
    return Math.max(min, Math.min(max, number(section, key, fallback)));
  }
}
