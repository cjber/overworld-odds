package dev.cjber.overworldodds.retrogen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.List;
import org.junit.jupiter.api.Test;

class SettingsTest {
  private static JsonObject json(String text) {
    return JsonParser.parseString(text).getAsJsonObject();
  }

  @Test
  void defaultsMatchTheDocumentedSettings() {
    Settings settings = Settings.defaults();
    assertEquals(8, settings.defaultRadius());
    assertEquals(32, settings.maxRadius());
    assertEquals(0, settings.maxPlacementsPerRun());
    assertTrue(settings.disabledStructures().isEmpty());
    assertEquals(settings, Settings.parse(new JsonObject()));
  }

  @Test
  void writtenSettingsParseBackUnchanged() {
    Settings settings = new Settings(4, 16, List.of("mod:dungeon"), 12);
    assertEquals(settings, Settings.parse(settings.write()));
    assertEquals(Settings.defaults(), Settings.parse(Settings.defaults().write()));
  }

  @Test
  void parsesConfiguredValues() {
    Settings settings =
        Settings.parse(
            json(
                "{\"defaultRadius\":4,\"maxRadius\":16,"
                    + "\"disabledStructures\":[\"apotheosis:some_dungeon\"],"
                    + "\"maxPlacementsPerRun\":12}"));
    assertEquals(4, settings.defaultRadius());
    assertEquals(16, settings.maxRadius());
    assertEquals(12, settings.maxPlacementsPerRun());
    assertEquals(12, settings.placementLimit());
    assertTrue(settings.isDisabled("apotheosis:some_dungeon"));
    assertFalse(settings.isDisabled("minecraft:village_plains"));
  }

  @Test
  void clampsOutOfRangeValuesAndDropsBadIds() {
    Settings settings =
        Settings.parse(
            json(
                "{\"defaultRadius\":50,\"maxRadius\":10,\"disabledStructures\":"
                    + "[\" Apotheosis:Some_Dungeon \",\"not an id\",\"apotheosis:some_dungeon\",\"MOD:Thing\"],"
                    + "\"maxPlacementsPerRun\":-5}"));
    assertEquals(10, settings.defaultRadius());
    assertEquals(10, settings.maxRadius());
    assertEquals(0, settings.maxPlacementsPerRun());
    assertEquals(List.of("apotheosis:some_dungeon", "mod:thing"), settings.disabledStructures());

    Settings high =
        Settings.parse(
            json("{\"defaultRadius\":99,\"maxRadius\":999,\"maxPlacementsPerRun\":99999}"));
    assertEquals(32, high.maxRadius());
    assertEquals(32, high.defaultRadius());
    assertEquals(Settings.MAX_PLACEMENTS_LIMIT, high.maxPlacementsPerRun());
    assertEquals(Settings.MAX_PLACEMENTS_LIMIT, Settings.defaults().placementLimit());

    Settings low = Settings.parse(json("{\"defaultRadius\":-1,\"maxRadius\":0}"));
    assertEquals(1, low.maxRadius());
    assertEquals(0, low.defaultRadius());
  }

  @Test
  void wrongTypesKeepDefaults() {
    Settings settings =
        Settings.parse(
            json(
                "{\"defaultRadius\":\"wide\",\"maxRadius\":true,"
                    + "\"disabledStructures\":\"everything\",\"maxPlacementsPerRun\":null}"));
    assertEquals(Settings.defaults(), settings);
  }
}
