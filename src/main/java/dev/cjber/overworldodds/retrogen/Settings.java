package dev.cjber.overworldodds.retrogen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * The retrogen section of config/overworldodds.json. Free of game types so unit tests cover
 * parsing, clamping and defaults without launching the game.
 */
public record Settings(
    int defaultRadius, int maxRadius, List<String> disabledStructures, int maxPlacementsPerRun) {
  public static final int DEFAULT_RADIUS = 8;
  public static final int MAX_RADIUS = 32;
  public static final int DEFAULT_MAX_PLACEMENTS = 0;
  public static final int MAX_PLACEMENTS_LIMIT = 4096;

  private static final Pattern STRUCTURE_ID = Pattern.compile("[a-z0-9_.-]+:[a-z0-9_./-]+");

  public static Settings defaults() {
    return new Settings(DEFAULT_RADIUS, MAX_RADIUS, List.of(), DEFAULT_MAX_PLACEMENTS);
  }

  /** Reads a section; a missing or wrongly typed value keeps its default, others are clamped. */
  public static Settings parse(JsonObject section) {
    int maxRadius = clamp(readInt(section, "maxRadius", MAX_RADIUS), 1, MAX_RADIUS);
    return new Settings(
        clamp(readInt(section, "defaultRadius", DEFAULT_RADIUS), 0, maxRadius),
        maxRadius,
        readIds(section.get("disabledStructures")),
        clamp(
            readInt(section, "maxPlacementsPerRun", DEFAULT_MAX_PLACEMENTS),
            0,
            MAX_PLACEMENTS_LIMIT));
  }

  public JsonObject write() {
    JsonObject json = new JsonObject();
    json.addProperty("defaultRadius", defaultRadius);
    json.addProperty("maxRadius", maxRadius);
    JsonArray disabled = new JsonArray();
    disabledStructures.forEach(disabled::add);
    json.add("disabledStructures", disabled);
    json.addProperty("maxPlacementsPerRun", maxPlacementsPerRun);
    return json;
  }

  public boolean isDisabled(String structureId) {
    return disabledStructures.contains(structureId.trim().toLowerCase(Locale.ROOT));
  }

  private static List<String> readIds(JsonElement element) {
    if (element == null || !element.isJsonArray()) return List.of();
    Set<String> ids = new LinkedHashSet<>();
    for (JsonElement entry : element.getAsJsonArray()) {
      if (!entry.isJsonPrimitive() || !entry.getAsJsonPrimitive().isString()) continue;
      String id = entry.getAsString().trim().toLowerCase(Locale.ROOT);
      if (STRUCTURE_ID.matcher(id).matches()) ids.add(id);
    }
    return List.copyOf(ids);
  }

  private static int readInt(JsonObject section, String key, int fallback) {
    JsonElement element = section.get(key);
    if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
      return fallback;
    }
    try {
      return element.getAsInt();
    } catch (NumberFormatException e) {
      return fallback;
    }
  }

  private static int clamp(int value, int min, int max) {
    return Math.max(min, Math.min(max, value));
  }
}
