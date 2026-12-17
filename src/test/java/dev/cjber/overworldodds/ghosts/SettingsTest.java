package dev.cjber.overworldodds.ghosts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

class SettingsTest {
  private static JsonObject json(String text) {
    return JsonParser.parseString(text).getAsJsonObject();
  }

  @Test
  void defaultsRoundTripThroughWrite() {
    Settings defaults = Settings.defaults();
    Settings parsed = Settings.parse(defaults.write());
    assertEquals(defaults.naturalSpawns, parsed.naturalSpawns);
    assertEquals(defaults.spawnWeight, parsed.spawnWeight);
    assertEquals(defaults.prankRadius, parsed.prankRadius);
    assertEquals(defaults.prankIntervalTicks, parsed.prankIntervalTicks);
    assertEquals(defaults.minMoodTicks, parsed.minMoodTicks);
    assertEquals(defaults.maxMoodTicks, parsed.maxMoodTicks);
    assertEquals(defaults.pranksEnabled, parsed.pranksEnabled);
    assertEquals(defaults.hauntedStructures, parsed.hauntedStructures);
    assertEquals(defaults.treatsToBefriend, parsed.treatsToBefriend);
    assertEquals(defaults.warnRadius, parsed.warnRadius);
  }

  @Test
  void writeListsEveryKey() {
    assertEquals(10, Settings.defaults().write().size());
  }

  @Test
  void friendshipAndPrankOptionsHaveSafeDefaultsAndLimits() {
    Settings defaults = Settings.defaults();
    assertTrue(defaults.pranksEnabled);
    assertTrue(defaults.hauntedStructures);
    assertEquals(3, defaults.treatsToBefriend);
    assertEquals(12, defaults.warnRadius);

    Settings parsed =
        Settings.parse(
            json("{\"pranksEnabled\": false, \"treatsToBefriend\": 0, \"warnRadius\": 500}"));
    assertFalse(parsed.pranksEnabled);
    assertEquals(1, parsed.treatsToBefriend);
    assertEquals(32, parsed.warnRadius);

    parsed = Settings.parse(json("{\"treatsToBefriend\": 99, \"warnRadius\": -4}"));
    assertEquals(20, parsed.treatsToBefriend);
    assertEquals(0, parsed.warnRadius);
  }

  @Test
  void partialJsonKeepsDefaults() {
    Settings parsed = Settings.parse(json("{\"prankRadius\": 6, \"naturalSpawns\": false}"));
    assertEquals(6, parsed.prankRadius);
    assertFalse(parsed.naturalSpawns);
    assertEquals(8, parsed.spawnWeight);
    assertEquals(70, parsed.prankIntervalTicks);
    assertEquals(400, parsed.minMoodTicks);
    assertEquals(800, parsed.maxMoodTicks);
  }

  @Test
  void wronglyTypedValuesKeepDefaults() {
    Settings parsed = Settings.parse(json("{\"spawnWeight\": \"lots\", \"naturalSpawns\": 1}"));
    assertEquals(8, parsed.spawnWeight);
    assertTrue(parsed.naturalSpawns);
  }

  @Test
  void normalizeClampsOutOfRangeValues() {
    Settings config = new Settings();
    config.spawnWeight = 500;
    config.prankRadius = 0;
    config.prankIntervalTicks = 1;
    config.minMoodTicks = 9000;
    config.maxMoodTicks = 10;
    config.normalize();
    assertEquals(100, config.spawnWeight);
    assertEquals(1, config.prankRadius);
    assertEquals(10, config.prankIntervalTicks);
    assertEquals(9000, config.minMoodTicks);
    assertEquals(9000, config.maxMoodTicks);

    config = new Settings();
    config.spawnWeight = -3;
    config.prankRadius = 99;
    config.prankIntervalTicks = 99999;
    config.minMoodTicks = 1;
    config.maxMoodTicks = 99999;
    config.normalize();
    assertEquals(0, config.spawnWeight);
    assertEquals(8, config.prankRadius);
    assertEquals(600, config.prankIntervalTicks);
    assertEquals(40, config.minMoodTicks);
    assertEquals(24000, config.maxMoodTicks);
  }
}
