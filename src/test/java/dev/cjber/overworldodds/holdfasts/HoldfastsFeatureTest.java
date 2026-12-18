package dev.cjber.overworldodds.holdfasts;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;

class HoldfastsFeatureTest {
  private final HoldfastsFeature feature = new HoldfastsFeature();

  @Test
  void idIsHoldfasts() {
    assertEquals("holdfasts", feature.id());
  }

  @Test
  void hasNoSettingsToParseOrWrite() {
    JsonObject section = new JsonObject();
    section.addProperty("unknown", 3);
    assertEquals(feature.defaults(), feature.parse(section));
    assertEquals(0, feature.write(feature.defaults()).size());
  }
}
