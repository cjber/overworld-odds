package dev.cjber.overworldodds;

import dev.cjber.overworldodds.mythicvillages.MythicVillagesFeature;
import java.util.List;

/** Every feature, in the order the config file lists them. */
public final class Features {
  private Features() {}

  public static final List<Feature<?>> ALL = List.of(MythicVillagesFeature.INSTANCE);
}
