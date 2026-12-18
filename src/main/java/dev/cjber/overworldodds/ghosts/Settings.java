package dev.cjber.overworldodds.ghosts;

import static dev.cjber.overworldodds.config.JsonRead.bool;
import static dev.cjber.overworldodds.config.JsonRead.number;

import com.google.gson.JsonObject;
import net.minecraft.util.Mth;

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
    settings.spawnWeight = (int) number(section, "spawnWeight", settings.spawnWeight);
    settings.prankRadius = (int) number(section, "prankRadius", settings.prankRadius);
    settings.prankIntervalTicks =
        (int) number(section, "prankIntervalTicks", settings.prankIntervalTicks);
    settings.minMoodTicks = (int) number(section, "minMoodTicks", settings.minMoodTicks);
    settings.maxMoodTicks = (int) number(section, "maxMoodTicks", settings.maxMoodTicks);
    settings.pranksEnabled = bool(section, "pranksEnabled", settings.pranksEnabled);
    settings.hauntedStructures = bool(section, "hauntedStructures", settings.hauntedStructures);
    settings.treatsToBefriend =
        (int) number(section, "treatsToBefriend", settings.treatsToBefriend);
    settings.warnRadius = (int) number(section, "warnRadius", settings.warnRadius);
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
    this.spawnWeight = Mth.clamp(this.spawnWeight, 0, MAX_SPAWN_WEIGHT);
    this.prankRadius = Mth.clamp(this.prankRadius, MIN_PRANK_RADIUS, MAX_PRANK_RADIUS);
    this.prankIntervalTicks =
        Mth.clamp(this.prankIntervalTicks, MIN_PRANK_INTERVAL_TICKS, MAX_PRANK_INTERVAL_TICKS);
    this.minMoodTicks = Mth.clamp(this.minMoodTicks, MIN_MOOD_TICKS, MAX_MOOD_TICKS);
    this.maxMoodTicks = Mth.clamp(this.maxMoodTicks, MIN_MOOD_TICKS, MAX_MOOD_TICKS);
    this.treatsToBefriend = Mth.clamp(this.treatsToBefriend, 1, MAX_TREATS_TO_BEFRIEND);
    this.warnRadius = Mth.clamp(this.warnRadius, 0, MAX_WARN_RADIUS);
    if (this.maxMoodTicks < this.minMoodTicks) {
      this.maxMoodTicks = this.minMoodTicks;
    }
  }
}
