package dev.cjber.overworldodds.capture;

import java.util.List;

/** One feature's scripted screenshot run, chosen by OVERWORLDODDS_CAPTURE=<feature id>. */
public interface Capture {
  /** A superflat world when true, otherwise a normal world from {@link #seed}. */
  default boolean flat() {
    return true;
  }

  default long seed() {
    return 4242L;
  }

  /** The steps, run in order once the player is in the world. */
  List<Step> steps();
}
