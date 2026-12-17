package dev.cjber.overworldodds.ghosts;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

class LocalisationTest {
  private static final List<String> KEYS =
      List.of(
          "entity.overworldodds.ghost",
          "item.overworldodds.ghost_spawn_egg",
          "message.overworldodds.ghosts.treats",
          "message.overworldodds.ghosts.befriended",
          "advancements.overworldodds.ghosts.befriend_ghost.title",
          "advancements.overworldodds.ghosts.befriend_ghost.description",
          "advancements.overworldodds.ghosts.ruffled_ghost.title",
          "advancements.overworldodds.ghosts.ruffled_ghost.description");

  @Test
  void everyGameStringHasEnglishText() throws Exception {
    try (InputStream stream =
        LocalisationTest.class.getResourceAsStream("/assets/overworldodds/lang/en_us.json")) {
      assertNotNull(stream, "en_us.json is on the classpath");
      JsonObject lang =
          JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8))
              .getAsJsonObject();
      for (String key : KEYS) {
        assertTrue(lang.has(key), "en_us.json has " + key);
        String value = lang.get(key).getAsString();
        assertFalse(value.isBlank(), key + " is not empty");
        assertFalse(value.contains("\u2014") || value.contains("\u2013"), key + " has no dashes");
      }
    }
  }

  @Test
  void advancementFilesAreOnTheClasspath() {
    for (String name : List.of("befriend_ghost", "ruffled_ghost")) {
      assertNotNull(
          LocalisationTest.class.getResourceAsStream(
              "/data/overworldodds/advancement/ghosts/" + name + ".json"),
          name + " advancement is packaged");
    }
  }
}
