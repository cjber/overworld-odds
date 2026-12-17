package dev.cjber.overworldodds.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.cjber.overworldodds.Feature;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class OddsConfigTest {
  /** A feature whose only setting is a whole number, defaulting to 3. */
  static final class Counter extends Feature<Integer> {
    Counter(String id) {
      super(id);
    }

    Counter(String id, boolean enabledByDefault) {
      super(id, enabledByDefault);
    }

    @Override
    public Integer defaults() {
      return 3;
    }

    @Override
    public Integer parse(JsonObject section) {
      var value = section.get("count");
      return value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber()
          ? value.getAsInt()
          : defaults();
    }

    @Override
    public JsonObject write(Integer config) {
      JsonObject json = new JsonObject();
      json.addProperty("count", config);
      return json;
    }
  }

  @Test
  void missingSectionsKeepDefaultsAndStayOn() {
    Counter a = new Counter("a");
    assertTrue(OddsConfig.apply("{}", List.of(a)));
    assertTrue(a.enabled());
    assertEquals(3, a.config());
  }

  @Test
  void sectionsSwitchFeaturesOffAndSetValues() {
    Counter a = new Counter("a");
    Counter b = new Counter("b");
    OddsConfig.apply(
        "{\"a\": {\"enabled\": false, \"count\": 9}, \"b\": {\"enabled\": \"no\"}}", List.of(a, b));
    assertFalse(a.enabled());
    assertEquals(9, a.config());
    assertTrue(b.enabled(), "a non-boolean switch keeps the default");
  }

  @Test
  void featuresThatDefaultToOffNeedTheSwitch() {
    Counter a = new Counter("a", false);
    assertFalse(a.enabled(), "before the file is read");
    OddsConfig.apply("{\"a\": {\"count\": 9}}", List.of(a));
    assertFalse(a.enabled());
    OddsConfig.apply("{\"a\": {\"enabled\": true}}", List.of(a));
    assertTrue(a.enabled());
  }

  @Test
  void malformedTextIsRejected() {
    Counter a = new Counter("a");
    assertFalse(OddsConfig.apply("{ not json", List.of(a)));
    assertFalse(OddsConfig.apply("[]", List.of(a)));
  }

  @Test
  void writtenFileListsEverySectionWithEnabledFirst() {
    Counter a = new Counter("a");
    a.setEnabled(false);
    JsonObject root = JsonParser.parseString(OddsConfig.write(List.of(a))).getAsJsonObject();
    JsonObject section = root.getAsJsonObject("a");
    assertEquals("enabled", section.keySet().iterator().next());
    assertFalse(section.get("enabled").getAsBoolean());
    assertEquals(3, section.get("count").getAsInt());
  }

  @Test
  void loadKeepsAMalformedFileAsWritten(@TempDir Path dir) throws Exception {
    Path file = dir.resolve("overworldodds.json");
    Files.writeString(file, "{ oops");
    ConfigFile.load(file, List.of(new Counter("a")));
    assertEquals("{ oops", Files.readString(file));
  }

  @Test
  void loadLeavesACompleteFileAlone(@TempDir Path dir) throws Exception {
    Path file = dir.resolve("overworldodds.json");
    ConfigFile.load(file, List.of(new Counter("a")));
    FileTime old = FileTime.fromMillis(1_000_000);
    Files.setLastModifiedTime(file, old);
    ConfigFile.load(file, List.of(new Counter("a")));
    assertEquals(old, Files.getLastModifiedTime(file));
  }

  @Test
  void loadCreatesTheFileWithDefaults(@TempDir Path dir) throws Exception {
    Path file = dir.resolve("config").resolve("overworldodds.json");
    ConfigFile.load(file, List.of(new Counter("a")));
    JsonObject root = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
    assertTrue(root.getAsJsonObject("a").get("enabled").getAsBoolean());
  }
}
