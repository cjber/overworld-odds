package dev.cjber.overworldodds;

import com.google.gson.JsonObject;

/**
 * One switchable part of the mod with its own section in config/overworldodds.json. The section
 * always has {@code enabled}; the rest is the feature's own settings, parsed by {@link #parse}
 * without game types so it can be unit tested.
 */
public abstract class Feature<C> {
  private final String id;
  private final boolean enabledByDefault;
  private volatile boolean enabled;
  private volatile C config;

  /** A feature that is on until the config file switches it off. */
  protected Feature(String id) {
    this(id, true);
  }

  protected Feature(String id, boolean enabledByDefault) {
    this.id = id;
    this.enabledByDefault = enabledByDefault;
    this.enabled = enabledByDefault;
  }

  /** The config section key, such as {@code zombie_golems}. */
  public final String id() {
    return id;
  }

  /** The switch when the config file does not set it. */
  public final boolean enabledByDefault() {
    return enabledByDefault;
  }

  public final boolean enabled() {
    return enabled;
  }

  /** The live settings: the defaults until the config file is read. */
  public final C config() {
    if (config == null) config = defaults();
    return config;
  }

  /** Set from the config file at start-up; gametests flip it to cover the switched-off case. */
  public final void setEnabled(boolean enabled) {
    this.enabled = enabled;
  }

  public final void setConfig(C config) {
    this.config = config;
  }

  public abstract C defaults();

  /** Reads the feature's settings from its section; a missing or bad value keeps its default. */
  public abstract C parse(JsonObject section);

  /** Writes every setting, so the saved file lists them all with their current values. */
  public abstract JsonObject write(C config);

  /**
   * Registers blocks, items, entities and other registry content. Runs whether or not the feature
   * is on, so worlds that hold its content stay loadable and a server and its clients always agree
   * on registries.
   */
  public void register() {}

  /**
   * Hooks the feature into play: spawns, world generation, events, commands and creative tab
   * entries. Runs only when the feature is on. Event handlers should still check {@link #enabled}
   * so gametests can cover the switched-off case.
   */
  public void enable() {}
}
