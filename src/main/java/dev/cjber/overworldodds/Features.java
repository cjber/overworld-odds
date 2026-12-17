package dev.cjber.overworldodds;

import dev.cjber.overworldodds.ghosts.PhaseGhostFeature;
import dev.cjber.overworldodds.holdfasts.HoldfastsFeature;
import dev.cjber.overworldodds.mythicvillages.MythicVillagesFeature;
import dev.cjber.overworldodds.regionalresources.RegionalResourcesFeature;
import dev.cjber.overworldodds.retrogen.RetrogenFeature;
import dev.cjber.overworldodds.zombiegolems.ZombieGolemsFeature;
import java.util.List;

/** Every feature, in the order the config file lists them. */
public final class Features {
  private Features() {}

  public static final List<Feature<?>> ALL =
      List.of(
          PhaseGhostFeature.INSTANCE,
          ZombieGolemsFeature.INSTANCE,
          MythicVillagesFeature.INSTANCE,
          RegionalResourcesFeature.INSTANCE,
          RetrogenFeature.INSTANCE,
          HoldfastsFeature.INSTANCE);
}
