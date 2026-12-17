package dev.cjber.overworldodds.config;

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
          "advancements.overworldodds.ghosts.ruffled_ghost.description",
          "commands.overworldodds.regional_resources.info",
          "commands.overworldodds.regional_resources.info.restricted",
          "commands.overworldodds.regional_resources.reload.success",
          "commands.overworldodds.regional_resources.reload.failed",
          "commands.overworldodds.regional_resources.find.found",
          "commands.overworldodds.regional_resources.find.none",
          "commands.overworldodds.regional_resources.find.unknown",
          "commands.overworldodds.regional_resources.find.dimension",
          "commands.overworldodds.regional_resources.find.radius",
          "item.overworldodds.prospectors_compass",
          "item.overworldodds.prospectors_compass.tuned",
          "item.overworldodds.prospectors_compass.found",
          "item.overworldodds.prospectors_compass.none",
          "item.overworldodds.prospectors_compass.no_resources",
          "item.overworldodds.prospectors_compass.tooltip",
          "item.overworldodds.prospectors_compass.untuned",
          "direction.overworldodds.regional_resources.north",
          "direction.overworldodds.regional_resources.north_east",
          "direction.overworldodds.regional_resources.east",
          "direction.overworldodds.regional_resources.south_east",
          "direction.overworldodds.regional_resources.south",
          "direction.overworldodds.regional_resources.south_west",
          "direction.overworldodds.regional_resources.west",
          "direction.overworldodds.regional_resources.north_west",
          "direction.overworldodds.regional_resources.here",
          "commands.overworldodds.regional_resources.resource",
          "commands.overworldodds.regional_resources.none");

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
}
