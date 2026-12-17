package dev.cjber.overworldodds.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import dev.cjber.overworldodds.Feature;
import java.util.List;
import java.util.Map;

/**
 * Reads and writes config/overworldodds.json: one section per feature, each with an {@code enabled}
 * switch and the feature's own settings. Free of game types so the rules are unit tested.
 */
public final class OddsConfig {
  private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

  private OddsConfig() {}

  /**
   * Applies the file text to the features. Returns false, leaving every feature on its defaults,
   * when the text is not a JSON object, so a hand edit with a typo never wipes the file.
   */
  public static boolean apply(String text, List<Feature<?>> features) {
    JsonElement root;
    try {
      root = JsonParser.parseString(text);
    } catch (JsonParseException e) {
      return false;
    }
    if (root == null || !root.isJsonObject()) return false;
    for (Feature<?> feature : features) {
      JsonElement section = root.getAsJsonObject().get(feature.id());
      applySection(
          feature,
          section != null && section.isJsonObject() ? section.getAsJsonObject() : new JsonObject());
    }
    return true;
  }

  private static <C> void applySection(Feature<C> feature, JsonObject section) {
    JsonElement enabled = section.get("enabled");
    feature.setEnabled(
        enabled == null
            || !enabled.isJsonPrimitive()
            || !enabled.getAsJsonPrimitive().isBoolean()
            || enabled.getAsBoolean());
    feature.setConfig(feature.parse(section));
  }

  /** The complete file for the features' current state, {@code enabled} first in each section. */
  public static String write(List<Feature<?>> features) {
    JsonObject root = new JsonObject();
    for (Feature<?> feature : features) root.add(feature.id(), section(feature));
    return GSON.toJson(root) + System.lineSeparator();
  }

  private static <C> JsonObject section(Feature<C> feature) {
    JsonObject section = new JsonObject();
    section.addProperty("enabled", feature.enabled());
    for (Map.Entry<String, JsonElement> entry : feature.write(feature.config()).entrySet()) {
      if (!entry.getKey().equals("enabled")) section.add(entry.getKey(), entry.getValue());
    }
    return section;
  }
}
