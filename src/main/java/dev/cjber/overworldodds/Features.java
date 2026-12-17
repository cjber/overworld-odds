package dev.cjber.overworldodds;

import dev.cjber.overworldodds.retrogen.RetrostructuresFeature;
import java.util.List;

/** Every feature, in the order the config file lists them. */
public final class Features {
  private Features() {}

  public static final RetrostructuresFeature RETROGEN = new RetrostructuresFeature();

  public static final List<Feature<?>> ALL = List.of(RETROGEN);
}
