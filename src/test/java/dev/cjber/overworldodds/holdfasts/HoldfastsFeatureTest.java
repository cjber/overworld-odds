package dev.cjber.overworldodds.holdfasts;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class HoldfastsFeatureTest {
  private final HoldfastsFeature feature = new HoldfastsFeature();

  @Test
  void idIsHoldfasts() {
    assertEquals("holdfasts", feature.id());
  }

  @Test
  void fortsKeepClearOfVillagesAndTowns() throws IOException {
    JsonObject placement;
    try (InputStream stream =
        getClass()
            .getResourceAsStream(
                "/data/overworldodds/worldgen/structure_set/holdfasts/forts.json")) {
      placement =
          JsonParser.parseString(new String(stream.readAllBytes(), StandardCharsets.UTF_8))
              .getAsJsonObject()
              .getAsJsonObject("placement");
    }
    assertEquals("overworldodds:village_spread", placement.get("type").getAsString());
    List<String> avoided = new ArrayList<>();
    for (var rule : placement.getAsJsonArray("avoid")) {
      var avoid = rule.getAsJsonObject();
      avoided.add(
          avoid.get("structure_set").getAsString() + " " + avoid.get("chunk_count").getAsInt());
    }
    assertEquals(List.of("minecraft:villages 8", "stillborough:cities 8"), avoided);
  }

  @Test
  void hasNoSettingsToParseOrWrite() {
    JsonObject section = new JsonObject();
    section.addProperty("unknown", 3);
    assertEquals(feature.defaults(), feature.parse(section));
    assertEquals(0, feature.write(feature.defaults()).size());
  }
}
