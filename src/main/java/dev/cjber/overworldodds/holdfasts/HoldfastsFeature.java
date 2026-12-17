package dev.cjber.overworldodds.holdfasts;

import com.google.gson.JsonObject;
import dev.cjber.overworldodds.Feature;

/**
 * Two jigsaw forts, a hill fort and a plains fort. The feature is data only: its structure set
 * carries the {@code overworldodds:feature_enabled} condition, so switching it off leaves new
 * chunks without forts. It has no settings beyond the switch.
 */
public final class HoldfastsFeature extends Feature<HoldfastsFeature.Settings> {
  public static final String ID = "holdfasts";

  /** The feature has no settings beyond {@code enabled}. */
  public record Settings() {}

  public static final HoldfastsFeature INSTANCE = new HoldfastsFeature();

  HoldfastsFeature() {
    super(ID);
  }

  @Override
  public Settings defaults() {
    return new Settings();
  }

  @Override
  public Settings parse(JsonObject section) {
    return defaults();
  }

  @Override
  public JsonObject write(Settings config) {
    return new JsonObject();
  }
}
