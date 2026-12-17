package dev.cjber.overworldodds.capture;

import java.util.List;

/** One feature's scripted screenshot run, chosen by OVERWORLDODDS_CAPTURE=<feature id>. */
public interface Capture {
  default long seed() {
    return 4242L;
  }

  /** Whether the world generates structures. */
  default boolean structures() {
    return true;
  }

  /** The steps, run in order once the player is in the world. */
  List<Step> steps();
}
