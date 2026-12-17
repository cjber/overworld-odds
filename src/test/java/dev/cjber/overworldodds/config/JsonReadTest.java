package dev.cjber.overworldodds.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

class JsonReadTest {
  private static JsonObject json(String text) {
    return JsonParser.parseString(text).getAsJsonObject();
  }

  @Test
  void boolReadsOnlyBooleans() {
    JsonObject section = json("{\"a\": false, \"b\": 1, \"c\": \"true\"}");
    assertFalse(JsonRead.bool(section, "a", true));
    assertTrue(JsonRead.bool(section, "b", true));
    assertTrue(JsonRead.bool(section, "c", true));
    assertTrue(JsonRead.bool(section, "missing", true));
  }

  @Test
  void numberReadsOnlyNumbers() {
    JsonObject section = json("{\"a\": 2.5, \"b\": \"3\", \"c\": true}");
    assertEquals(2.5, JsonRead.number(section, "a", 9));
    assertEquals(9, JsonRead.number(section, "b", 9));
    assertEquals(9, JsonRead.number(section, "c", 9));
    assertEquals(9, JsonRead.number(section, "missing", 9));
  }

  @Test
  void numberFallsBackOnNonFiniteValues() {
    assertEquals(9, JsonRead.number(json("{\"a\": 1e999}"), "a", 9));
  }

  @Test
  void clampedNumberStaysInRange() {
    JsonObject section = json("{\"a\": 50, \"b\": -50}");
    assertEquals(10, JsonRead.number(section, "a", 5, 0, 10));
    assertEquals(0, JsonRead.number(section, "b", 5, 0, 10));
    assertEquals(5, JsonRead.number(section, "missing", 5, 0, 10));
  }
}
