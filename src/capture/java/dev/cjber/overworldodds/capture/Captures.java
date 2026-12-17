package dev.cjber.overworldodds.capture;

import dev.cjber.overworldodds.capture.ghosts.GhostsCapture;
import java.util.Map;
import java.util.function.Supplier;

/** Every feature's capture, by the feature id that OVERWORLDODDS_CAPTURE names. */
final class Captures {
  private Captures() {}

  static final Map<String, Supplier<Capture>> ALL = Map.of("ghosts", GhostsCapture::new);
}
