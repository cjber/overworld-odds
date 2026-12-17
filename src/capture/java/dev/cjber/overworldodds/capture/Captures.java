package dev.cjber.overworldodds.capture;

import dev.cjber.overworldodds.capture.ghosts.GhostsCapture;
import dev.cjber.overworldodds.capture.holdfasts.HoldfastsCapture;
import dev.cjber.overworldodds.capture.mythicvillages.MythicVillagesCapture;
import dev.cjber.overworldodds.capture.regionalresources.RegionalResourcesCapture;
import dev.cjber.overworldodds.capture.retrogen.RetrogenCapture;
import dev.cjber.overworldodds.capture.zombiegolems.ZombieGolemsCapture;
import java.util.Map;
import java.util.function.Supplier;

/** Every feature's capture, by the feature id that OVERWORLDODDS_CAPTURE names. */
final class Captures {
  private Captures() {}

  static final Map<String, Supplier<Capture>> ALL =
      Map.of(
          "ghosts", GhostsCapture::new,
          "zombie_golems", ZombieGolemsCapture::new,
          "mythic_villages", MythicVillagesCapture::new,
          "regional_resources", RegionalResourcesCapture::new,
          "retrogen", RetrogenCapture::new,
          "holdfasts", HoldfastsCapture::new);
}
