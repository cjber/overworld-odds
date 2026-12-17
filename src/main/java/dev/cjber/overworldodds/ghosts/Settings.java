package dev.cjber.overworldodds.ghosts;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/** The ghosts section of config/overworldodds.json, free of game types. */
public final class Settings {
  public static final int MAX_SPAWN_WEIGHT = 100;
  public static final int MIN_PRANK_RADIUS = 1;
  public static final int MAX_PRANK_RADIUS = 8;
  public static final int MIN_PRANK_INTERVAL_TICKS = 10;
  public static final int MAX_PRANK_INTERVAL_TICKS = 600;
  public static final int MIN_MOOD_TICKS = 40;
  public static final int MAX_MOOD_TICKS = 24000;
  public static final int MAX_TREATS_TO_BEFRIEND = 20;
  public static final int MAX_WARN_RADIUS = 32;

  public boolean naturalSpawns = true;
  public int spawnWeight = 8;
  public int prankRadius = 4;
  public int prankIntervalTicks = 70;
  public int minMoodTicks = 400;
  public int maxMoodTicks = 800;
  public boolean pranksEnabled = true;
  public boolean hauntedStructures = true;
  public int treatsToBefriend = 3;
  public int warnRadius = 12;

  public static Settings defaults() {
    return new Settings();
  }

  /** Reads the section; a missing or wrongly typed value keeps its default, a number is clamped. */
  public static Settings parse(JsonObject section) {
    Settings settings = new Settings();
    settings.naturalSpawns = bool(section, "naturalSpawns", settings.naturalSpawns);
    settings.spawnWeight = integer(section, "spawnWeight", settings.spawnWeight);
    settings.prankRadius = integer(section, "prankRadius", settings.prankRadius);
    settings.prankIntervalTicks =
        integer(section, "prankIntervalTicks", settings.prankIntervalTicks);
    settings.minMoodTicks = integer(section, "minMoodTicks", settings.minMoodTicks);
    settings.maxMoodTicks = integer(section, "maxMoodTicks", settings.maxMoodTicks);
    settings.pranksEnabled = bool(section, "pranksEnabled", settings.pranksEnabled);
    settings.hauntedStructures = bool(section, "hauntedStructures", settings.hauntedStructures);
    settings.treatsToBefriend = integer(section, "treatsToBefriend", settings.treatsToBefriend);
    settings.warnRadius = integer(section, "warnRadius", settings.warnRadius);
    settings.normalize();
    return settings;
  }

  public JsonObject write() {
    JsonObject json = new JsonObject();
    json.addProperty("naturalSpawns", naturalSpawns);
    json.addProperty("spawnWeight", spawnWeight);
    json.addProperty("prankRadius", prankRadius);
    json.addProperty("prankIntervalTicks", prankIntervalTicks);
    json.addProperty("minMoodTicks", minMoodTicks);
    json.addProperty("maxMoodTicks", maxMoodTicks);
    json.addProperty("pranksEnabled", pranksEnabled);
    json.addProperty("hauntedStructures", hauntedStructures);
    json.addProperty("treatsToBefriend", treatsToBefriend);
    json.addProperty("warnRadius", warnRadius);
    return json;
  }

  public void normalize() {
    this.spawnWeight = clamp(this.spawnWeight, 0, MAX_SPAWN_WEIGHT);
    this.prankRadius = clamp(this.prankRadius, MIN_PRANK_RADIUS, MAX_PRANK_RADIUS);
    this.prankIntervalTicks =
        clamp(this.prankIntervalTicks, MIN_PRANK_INTERVAL_TICKS, MAX_PRANK_INTERVAL_TICKS);
    this.minMoodTicks = clamp(this.minMoodTicks, MIN_MOOD_TICKS, MAX_MOOD_TICKS);
    this.maxMoodTicks = clamp(this.maxMoodTicks, MIN_MOOD_TICKS, MAX_MOOD_TICKS);
    this.treatsToBefriend = clamp(this.treatsToBefriend, 1, MAX_TREATS_TO_BEFRIEND);
    this.warnRadius = clamp(this.warnRadius, 0, MAX_WARN_RADIUS);
    if (this.maxMoodTicks < this.minMoodTicks) {
      this.maxMoodTicks = this.minMoodTicks;
    }
  }

  private static boolean bool(JsonObject section, String key, boolean fallback) {
    JsonElement value = section.get(key);
    return value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean()
        ? value.getAsBoolean()
        : fallback;
  }

  private static int integer(JsonObject section, String key, int fallback) {
    JsonElement value = section.get(key);
    return value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber()
        ? value.getAsInt()
        : fallback;
  }

  private static int clamp(int value, int min, int max) {
    return Math.max(min, Math.min(max, value));
  }
}
