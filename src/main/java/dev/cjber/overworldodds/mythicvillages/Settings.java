package dev.cjber.overworldodds.mythicvillages;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.cjber.overworldodds.config.JsonRead;
import dev.cjber.overworldodds.mythicvillages.culture.Culture;
import java.util.EnumSet;
import java.util.Set;

/**
 * The Mythic Villages section of config/overworldodds.json. Values outside their range are clamped.
 */
public final class Settings {
  public static final double HEALTH_MIN = 0.25;
  public static final double HEALTH_MAX = 4.0;
  public static final double DAMAGE_MIN = 0.25;
  public static final double DAMAGE_MAX = 4.0;
  public static final double SPACING_MIN = 0.5;
  public static final double SPACING_MAX = 4.0;
  public static final int LEASH_MIN = 8;
  public static final int LEASH_MAX = 64;
  public static final double DEFAULT_HEALTH_MULTIPLIER = 1.0;
  public static final double DEFAULT_DAMAGE_MULTIPLIER = 1.0;
  public static final double DEFAULT_COIN_DROP_CHANCE = 0.6;
  public static final double DEFAULT_SPACING_MULTIPLIER = 1.0;
  public static final int DEFAULT_LEASH_RADIUS = 24;
  public static final int RELIC_COOLDOWN_MIN = 20;
  public static final int RELIC_COOLDOWN_MAX = 1200;
  public static final int DEFAULT_RELIC_COOLDOWN = 160;
  public static final boolean DEFAULT_BOSS_BAR = true;
  private static final String HEALTH_KEY = "guardianHealthMultiplier";
  private static final String DAMAGE_KEY = "guardianDamageMultiplier";
  private static final String COIN_DROP_KEY = "coinDropChance";
  private static final String SPACING_KEY = "villageSpacingMultiplier";
  private static final String LEASH_KEY = "guardianLeashRadius";
  private static final String RELIC_COOLDOWN_KEY = "relicCooldownTicks";
  private static final String BOSS_BAR_KEY = "guardianBossBar";
  private static final String CULTURES_KEY = "cultures";

  private final double guardianHealthMultiplier;
  private final double guardianDamageMultiplier;
  private final double coinDropChance;
  private final double villageSpacingMultiplier;
  private final int guardianLeashRadius;
  private final boolean guardianBossBar;
  private final int relicCooldownTicks;
  private final Set<Culture> enabledCultures;

  public Settings(
      double guardianHealthMultiplier,
      double guardianDamageMultiplier,
      double coinDropChance,
      double villageSpacingMultiplier,
      int guardianLeashRadius,
      boolean guardianBossBar,
      int relicCooldownTicks,
      Set<Culture> enabledCultures) {
    this.guardianHealthMultiplier =
        clamp(guardianHealthMultiplier, HEALTH_MIN, HEALTH_MAX, DEFAULT_HEALTH_MULTIPLIER);
    this.guardianDamageMultiplier =
        clamp(guardianDamageMultiplier, DAMAGE_MIN, DAMAGE_MAX, DEFAULT_DAMAGE_MULTIPLIER);
    this.coinDropChance = clamp(coinDropChance, 0.0, 1.0, DEFAULT_COIN_DROP_CHANCE);
    this.villageSpacingMultiplier =
        clamp(villageSpacingMultiplier, SPACING_MIN, SPACING_MAX, DEFAULT_SPACING_MULTIPLIER);
    this.guardianLeashRadius = Math.max(LEASH_MIN, Math.min(LEASH_MAX, guardianLeashRadius));
    this.guardianBossBar = guardianBossBar;
    this.relicCooldownTicks =
        Math.max(RELIC_COOLDOWN_MIN, Math.min(RELIC_COOLDOWN_MAX, relicCooldownTicks));
    this.enabledCultures =
        enabledCultures.isEmpty() ? EnumSet.noneOf(Culture.class) : EnumSet.copyOf(enabledCultures);
  }

  public static Settings defaults() {
    return new Settings(
        DEFAULT_HEALTH_MULTIPLIER,
        DEFAULT_DAMAGE_MULTIPLIER,
        DEFAULT_COIN_DROP_CHANCE,
        DEFAULT_SPACING_MULTIPLIER,
        DEFAULT_LEASH_RADIUS,
        DEFAULT_BOSS_BAR,
        DEFAULT_RELIC_COOLDOWN,
        EnumSet.allOf(Culture.class));
  }

  /** Reads the settings from a JSON object, using defaults for missing or invalid fields. */
  public static Settings fromJson(JsonObject json) {
    Set<Culture> enabled = EnumSet.allOf(Culture.class);
    JsonElement cultures = json.get(CULTURES_KEY);
    if (cultures != null && cultures.isJsonObject()) {
      for (Culture culture : Culture.values()) {
        if (!JsonRead.bool(cultures.getAsJsonObject(), culture.id(), true)) {
          enabled.remove(culture);
        }
      }
    }
    boolean showBossBar = JsonRead.bool(json, BOSS_BAR_KEY, DEFAULT_BOSS_BAR);
    return new Settings(
        JsonRead.number(json, HEALTH_KEY, DEFAULT_HEALTH_MULTIPLIER, HEALTH_MIN, HEALTH_MAX),
        JsonRead.number(json, DAMAGE_KEY, DEFAULT_DAMAGE_MULTIPLIER, DAMAGE_MIN, DAMAGE_MAX),
        JsonRead.number(json, COIN_DROP_KEY, DEFAULT_COIN_DROP_CHANCE, 0.0, 1.0),
        JsonRead.number(json, SPACING_KEY, DEFAULT_SPACING_MULTIPLIER, SPACING_MIN, SPACING_MAX),
        (int)
            Math.round(
                JsonRead.number(json, LEASH_KEY, DEFAULT_LEASH_RADIUS, LEASH_MIN, LEASH_MAX)),
        showBossBar,
        (int)
            Math.round(
                JsonRead.number(
                    json,
                    RELIC_COOLDOWN_KEY,
                    DEFAULT_RELIC_COOLDOWN,
                    RELIC_COOLDOWN_MIN,
                    RELIC_COOLDOWN_MAX)),
        enabled);
  }

  public JsonObject toJson() {
    JsonObject json = new JsonObject();
    json.addProperty(HEALTH_KEY, guardianHealthMultiplier);
    json.addProperty(DAMAGE_KEY, guardianDamageMultiplier);
    json.addProperty(COIN_DROP_KEY, coinDropChance);
    json.addProperty(SPACING_KEY, villageSpacingMultiplier);
    json.addProperty(LEASH_KEY, guardianLeashRadius);
    json.addProperty(BOSS_BAR_KEY, guardianBossBar);
    json.addProperty(RELIC_COOLDOWN_KEY, relicCooldownTicks);
    JsonObject cultures = new JsonObject();
    for (Culture culture : Culture.values()) {
      cultures.addProperty(culture.id(), enabledCultures.contains(culture));
    }
    json.add(CULTURES_KEY, cultures);
    return json;
  }

  public double guardianHealthMultiplier() {
    return guardianHealthMultiplier;
  }

  public double guardianDamageMultiplier() {
    return guardianDamageMultiplier;
  }

  public double coinDropChance() {
    return coinDropChance;
  }

  public double villageSpacingMultiplier() {
    return villageSpacingMultiplier;
  }

  public int guardianLeashRadius() {
    return guardianLeashRadius;
  }

  public boolean guardianBossBar() {
    return guardianBossBar;
  }

  public int relicCooldownTicks() {
    return relicCooldownTicks;
  }

  public boolean cultureEnabled(Culture culture) {
    return enabledCultures.contains(culture);
  }

  public float scaledHealth(float base) {
    return (float) (base * guardianHealthMultiplier);
  }

  public double scaledDamage(double base) {
    return base * guardianDamageMultiplier;
  }

  /** The distance between village cells in chunks after applying the spacing multiplier. */
  public int scaledSpacing(int baseSpacing) {
    return Math.max(2, (int) Math.round(baseSpacing * villageSpacingMultiplier));
  }

  /** The minimum gap between villages in chunks, always smaller than the scaled spacing. */
  public int scaledSeparation(int baseSeparation, int scaledSpacing) {
    int scaled = (int) Math.round(baseSeparation * villageSpacingMultiplier);
    return Math.max(0, Math.min(scaled, scaledSpacing - 1));
  }

  private static double clamp(double value, double min, double max, double fallback) {
    if (!Double.isFinite(value)) {
      return fallback;
    }
    return Math.max(min, Math.min(max, value));
  }
}
