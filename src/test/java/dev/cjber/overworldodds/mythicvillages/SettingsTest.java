package dev.cjber.overworldodds.mythicvillages;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.cjber.overworldodds.mythicvillages.culture.Culture;
import org.junit.jupiter.api.Test;

class SettingsTest {
  @Test
  void defaultsGiveTheDocumentedBaseStats() {
    Settings config = Settings.defaults();
    assertEquals(1.0, config.guardianHealthMultiplier());
    assertEquals(1.0, config.guardianDamageMultiplier());
    assertEquals(0.6, config.coinDropChance());
    assertEquals(60.0f, config.scaledHealth(60.0f));
    assertEquals(8.0, config.scaledDamage(8.0));
  }

  @Test
  void parsesConfiguredValues() {
    JsonObject json =
        JsonParser.parseString(
                "{\"guardianHealthMultiplier\":2.0,\"guardianDamageMultiplier\":1.5,\"coinDropChance\":0.25}")
            .getAsJsonObject();
    Settings config = Settings.fromJson(json);
    assertEquals(2.0, config.guardianHealthMultiplier());
    assertEquals(1.5, config.guardianDamageMultiplier());
    assertEquals(0.25, config.coinDropChance());
    assertEquals(120.0f, config.scaledHealth(60.0f));
    assertEquals(12.0, config.scaledDamage(8.0));
  }

  @Test
  void clampsOutOfRangeValuesAndIgnoresWrongTypes() {
    JsonObject json =
        JsonParser.parseString(
                "{\"guardianHealthMultiplier\":99.0,\"guardianDamageMultiplier\":0.0,\"coinDropChance\":-1.0}")
            .getAsJsonObject();
    Settings config = Settings.fromJson(json);
    assertEquals(Settings.HEALTH_MAX, config.guardianHealthMultiplier());
    assertEquals(Settings.DAMAGE_MIN, config.guardianDamageMultiplier());
    assertEquals(0.0, config.coinDropChance());

    JsonObject wrongTypes =
        JsonParser.parseString(
                "{\"guardianHealthMultiplier\":\"high\",\"guardianDamageMultiplier\":true,\"coinDropChance\":null}")
            .getAsJsonObject();
    Settings fallback = Settings.fromJson(wrongTypes);
    assertEquals(Settings.DEFAULT_HEALTH_MULTIPLIER, fallback.guardianHealthMultiplier());
    assertEquals(Settings.DEFAULT_DAMAGE_MULTIPLIER, fallback.guardianDamageMultiplier());
    assertEquals(Settings.DEFAULT_COIN_DROP_CHANCE, fallback.coinDropChance());
  }

  @Test
  void newSettingsHaveDocumentedDefaults() {
    Settings config = Settings.defaults();
    assertEquals(1.0, config.villageSpacingMultiplier());
    assertEquals(24, config.guardianLeashRadius());
    assertTrue(config.guardianBossBar());
    for (Culture culture : Culture.values()) {
      assertTrue(config.cultureEnabled(culture));
    }
  }

  @Test
  void parsesSpacingLeashBossBarAndCultureSwitches() {
    JsonObject json =
        JsonParser.parseString(
                "{\"villageSpacingMultiplier\":2.0,\"guardianLeashRadius\":40,"
                    + "\"guardianBossBar\":false,\"cultures\":{\"norse\":false,\"japanese\":true}}")
            .getAsJsonObject();
    Settings config = Settings.fromJson(json);
    assertEquals(2.0, config.villageSpacingMultiplier());
    assertEquals(40, config.guardianLeashRadius());
    assertFalse(config.guardianBossBar());
    assertFalse(config.cultureEnabled(Culture.NORSE));
    assertTrue(config.cultureEnabled(Culture.JAPANESE));
    assertTrue(config.cultureEnabled(Culture.HELLENIC));
  }

  @Test
  void clampsSpacingAndLeashAndIgnoresBadCultureEntries() {
    JsonObject json =
        JsonParser.parseString(
                "{\"villageSpacingMultiplier\":99,\"guardianLeashRadius\":1,"
                    + "\"cultures\":{\"atlantean\":false,\"egyptian\":\"no\"}}")
            .getAsJsonObject();
    Settings config = Settings.fromJson(json);
    assertEquals(Settings.SPACING_MAX, config.villageSpacingMultiplier());
    assertEquals(Settings.LEASH_MIN, config.guardianLeashRadius());
    for (Culture culture : Culture.values()) {
      assertTrue(config.cultureEnabled(culture));
    }
  }

  @Test
  void scalesSpacingAndKeepsSeparationBelowIt() {
    Settings wide =
        Settings.fromJson(
            JsonParser.parseString("{\"villageSpacingMultiplier\":2.0}").getAsJsonObject());
    assertEquals(64, wide.scaledSpacing(32));
    assertEquals(24, wide.scaledSeparation(12, 64));
    Settings tight =
        Settings.fromJson(
            JsonParser.parseString("{\"villageSpacingMultiplier\":0.5}").getAsJsonObject());
    assertEquals(16, tight.scaledSpacing(32));
    assertEquals(6, tight.scaledSeparation(12, 16));
    assertEquals(32, Settings.defaults().scaledSpacing(32));
    assertEquals(12, Settings.defaults().scaledSeparation(12, 32));
    assertEquals(2, tight.scaledSpacing(2));
    assertEquals(1, tight.scaledSeparation(12, 2));
  }

  @Test
  void writeThenParseKeepsEveryValue() {
    Settings original =
        Settings.fromJson(
            JsonParser.parseString(
                    "{\"guardianHealthMultiplier\":2.0,\"guardianDamageMultiplier\":1.5,"
                        + "\"coinDropChance\":0.25,\"villageSpacingMultiplier\":2.0,"
                        + "\"guardianLeashRadius\":50,\"guardianBossBar\":false,"
                        + "\"relicCooldownTicks\":400,"
                        + "\"cultures\":{\"egyptian\":false}}")
                .getAsJsonObject());
    JsonObject written = original.toJson();
    assertEquals(
        java.util.List.of(
            "guardianHealthMultiplier",
            "guardianDamageMultiplier",
            "coinDropChance",
            "villageSpacingMultiplier",
            "guardianLeashRadius",
            "guardianBossBar",
            "relicCooldownTicks",
            "cultures"),
        java.util.List.copyOf(written.keySet()));
    Settings again = Settings.fromJson(written);
    assertEquals(2.0, again.guardianHealthMultiplier());
    assertEquals(1.5, again.guardianDamageMultiplier());
    assertEquals(0.25, again.coinDropChance());
    assertEquals(2.0, again.villageSpacingMultiplier());
    assertEquals(50, again.guardianLeashRadius());
    assertFalse(again.guardianBossBar());
    assertEquals(400, again.relicCooldownTicks());
    assertFalse(again.cultureEnabled(Culture.EGYPTIAN));
    assertTrue(again.cultureEnabled(Culture.NORSE));
  }

  @Test
  void relicCooldownDefaultsParsesAndClamps() {
    assertEquals(Settings.DEFAULT_RELIC_COOLDOWN, Settings.defaults().relicCooldownTicks());
    assertEquals(
        40,
        Settings.fromJson(JsonParser.parseString("{\"relicCooldownTicks\":40}").getAsJsonObject())
            .relicCooldownTicks());
    assertEquals(
        Settings.RELIC_COOLDOWN_MAX,
        Settings.fromJson(
                JsonParser.parseString("{\"relicCooldownTicks\":99999}").getAsJsonObject())
            .relicCooldownTicks());
    assertEquals(
        Settings.defaults().relicCooldownTicks(),
        Settings.fromJson(
                JsonParser.parseString(Settings.defaults().toJson().toString()).getAsJsonObject())
            .relicCooldownTicks());
  }
}
