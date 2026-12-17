package dev.cjber.overworldodds.retrogen;

import com.google.gson.JsonObject;
import dev.cjber.overworldodds.Feature;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

/**
 * Places structures from the loaded structure sets into chunks that were generated before the
 * structure existed, with {@code /odds retrogen}. It adds no blocks, items or world generation of
 * its own, so switching it off only removes the command.
 */
public final class RetrogenFeature extends Feature<Settings> {
  public static final RetrogenFeature INSTANCE = new RetrogenFeature();

  private RetrogenFeature() {
    super("retrogen");
  }

  @Override
  public Settings defaults() {
    return Settings.defaults();
  }

  @Override
  public Settings parse(JsonObject section) {
    return Settings.parse(section);
  }

  @Override
  public JsonObject write(Settings config) {
    return config.write();
  }

  @Override
  public void enable() {
    RetrogenCommand command = new RetrogenCommand(this);
    CommandRegistrationCallback.EVENT.register(
        (dispatcher, registryAccess, environment) -> command.register(dispatcher));
  }
}
