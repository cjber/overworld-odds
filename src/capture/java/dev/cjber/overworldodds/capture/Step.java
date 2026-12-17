package dev.cjber.overworldodds.capture;

import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;

/**
 * Waits until {@code ready}, runs {@code action}, waits {@code delay} ticks, then saves {@code
 * shot} (a file name such as {@code ghosts-phases.png}) when it has one.
 */
public record Step(
    String name, Predicate<Minecraft> ready, Consumer<Minecraft> action, int delay, String shot) {
  public static final Predicate<Minecraft> IN_WORLD =
      client ->
          client.getSingleplayerServer() != null && client.player != null && client.level != null;

  public static Step run(String name, Consumer<Minecraft> action, int delay) {
    return new Step(name, IN_WORLD, action, delay, null);
  }

  public static Step shot(String shot, Consumer<Minecraft> action, int delay) {
    return new Step(shot, IN_WORLD, action, delay, shot);
  }
}
