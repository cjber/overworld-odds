package dev.cjber.overworldodds.zombiegolems;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**
 * The zombie_golems section of config/overworldodds.json. Values are plain fields so gametests can
 * change them; {@link #parse} clamps out of range values and {@link #write} lists every key.
 */
public final class ZombieGolemsSettings {
  public int spawnIntervalTicks = 100;
  public double villagerScanRadius = 16.0;
  public double baseSpawnChance = 0.01;
  public double perExtraVillagerChance = 0.01;
  public double maxSpawnChance = 0.10;
  public int maxGolemsNearby = 2;
  public double golemCheckRadius = 32.0;
  public double golemMaxHealth = 100.0;
  public double golemAttackDamage = 15.0;
  public double golemMovementSpeed = 0.25;
  public double coreRadius = 32.0;
  public double coreSpawnReduction = 0.75;
  public int cureTicks = 3600;
  public double ironGolemInfectionChance = 0.5;
  public boolean golemsInfectVillagers = true;

  /**
   * Reads the settings from the section; a missing, non-numeric or non-finite value keeps its
   * default.
   */
  public static ZombieGolemsSettings parse(JsonObject section) {
    ZombieGolemsSettings s = new ZombieGolemsSettings();
    s.spawnIntervalTicks = integer(section, "spawnIntervalTicks", s.spawnIntervalTicks, 1, 72000);
    s.villagerScanRadius = number(section, "villagerScanRadius", s.villagerScanRadius, 1.0, 64.0);
    s.baseSpawnChance = number(section, "baseSpawnChance", s.baseSpawnChance, 0.0, 1.0);
    s.perExtraVillagerChance =
        number(section, "perExtraVillagerChance", s.perExtraVillagerChance, 0.0, 1.0);
    s.maxSpawnChance = number(section, "maxSpawnChance", s.maxSpawnChance, 0.0, 1.0);
    s.maxGolemsNearby = integer(section, "maxGolemsNearby", s.maxGolemsNearby, 0, 64);
    s.golemCheckRadius = number(section, "golemCheckRadius", s.golemCheckRadius, 1.0, 128.0);
    s.golemMaxHealth = number(section, "golemMaxHealth", s.golemMaxHealth, 1.0, 2048.0);
    s.golemAttackDamage = number(section, "golemAttackDamage", s.golemAttackDamage, 0.0, 1024.0);
    s.golemMovementSpeed = number(section, "golemMovementSpeed", s.golemMovementSpeed, 0.01, 2.0);
    s.coreRadius = number(section, "coreRadius", s.coreRadius, 1.0, 128.0);
    s.coreSpawnReduction = number(section, "coreSpawnReduction", s.coreSpawnReduction, 0.0, 1.0);
    s.cureTicks = integer(section, "cureTicks", s.cureTicks, 1, 72000);
    s.ironGolemInfectionChance =
        number(section, "ironGolemInfectionChance", s.ironGolemInfectionChance, 0.0, 1.0);
    JsonElement infect = section.get("golemsInfectVillagers");
    if (infect != null && infect.isJsonPrimitive() && infect.getAsJsonPrimitive().isBoolean()) {
      s.golemsInfectVillagers = infect.getAsBoolean();
    }
    return s;
  }

  public JsonObject write() {
    JsonObject json = new JsonObject();
    json.addProperty("spawnIntervalTicks", spawnIntervalTicks);
    json.addProperty("villagerScanRadius", villagerScanRadius);
    json.addProperty("baseSpawnChance", baseSpawnChance);
    json.addProperty("perExtraVillagerChance", perExtraVillagerChance);
    json.addProperty("maxSpawnChance", maxSpawnChance);
    json.addProperty("maxGolemsNearby", maxGolemsNearby);
    json.addProperty("golemCheckRadius", golemCheckRadius);
    json.addProperty("golemMaxHealth", golemMaxHealth);
    json.addProperty("golemAttackDamage", golemAttackDamage);
    json.addProperty("golemMovementSpeed", golemMovementSpeed);
    json.addProperty("coreRadius", coreRadius);
    json.addProperty("coreSpawnReduction", coreSpawnReduction);
    json.addProperty("cureTicks", cureTicks);
    json.addProperty("ironGolemInfectionChance", ironGolemInfectionChance);
    json.addProperty("golemsInfectVillagers", golemsInfectVillagers);
    return json;
  }

  private static double number(
      JsonObject section, String key, double fallback, double min, double max) {
    JsonElement value = section.get(key);
    if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
      return fallback;
    }
    double number = value.getAsDouble();
    return Double.isFinite(number) ? Math.max(min, Math.min(max, number)) : fallback;
  }

  private static int integer(JsonObject section, String key, int fallback, int min, int max) {
    return (int) Math.round(number(section, key, fallback, min, max));
  }
}
