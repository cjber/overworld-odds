package dev.cjber.overworldodds.capture;

import java.io.File;
import java.util.List;
import java.util.function.Supplier;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Scripted capture run for scripts/capture.sh. Acts only when OVERWORLDODDS_CAPTURE names a
 * feature, and lives in the test-only capture source set, outside the published jar. It creates a
 * fresh world, runs that feature's steps and saves each shot to run/screenshots.
 */
public final class CaptureClient implements ClientModInitializer {
  private static final Logger LOGGER = LoggerFactory.getLogger("overworldodds-capture");
  private static final int STEP_TIMEOUT = 3600;
  private static final int TOTAL_TIMEOUT = 24000;
  private static final long STOP_STALL_MILLIS = 120_000;

  private static String feature;
  private static Capture capture;
  private static List<Step> steps;
  private static boolean done;
  private static boolean worldStarted;
  private static int step = -1;
  private static int phase;
  private static int ticks;
  private static int totalTicks;
  private static File pendingFile;
  private static int screenshotTicks;
  private static boolean rendered;

  @Override
  public void onInitializeClient() {
    feature = System.getenv("OVERWORLDODDS_CAPTURE");
    if (feature == null) return;
    Supplier<Capture> supplier = Captures.ALL.get(feature);
    if (supplier == null) {
      LOGGER.error("Capture failed: no capture for feature {}", feature);
      return;
    }
    capture = supplier.get();
    steps = capture.steps();
    ClientTickEvents.END_CLIENT_TICK.register(CaptureClient::tick);
    WorldRenderEvents.END.register(context -> rendered = true);
  }

  private static void tick(Minecraft client) {
    if (done) return;
    ticks++;
    if (++totalTicks > TOTAL_TIMEOUT) {
      fail(client, "Timed out in step " + step);
      return;
    }
    if (step < 0) {
      tickCreateWorld(client);
      return;
    }
    if (step >= steps.size()) {
      LOGGER.info("Overworld Odds screenshots captured for {}", feature);
      stop(client);
      return;
    }
    Step current = steps.get(step);
    if (ticks > STEP_TIMEOUT) {
      fail(client, "Timed out in step " + current.name() + " phase " + phase);
      return;
    }
    switch (phase) {
      case 0 -> {
        // A shot's action shows short-lived effects, so the view is built before it runs.
        if (current.ready().test(client) && (current.shot() == null || ViewReady.test(client))) {
          try {
            current.action().accept(client);
          } catch (RuntimeException e) {
            LOGGER.error("Capture failed in step {}", current.name(), e);
            fail(client, "Step " + current.name() + " threw " + e);
            return;
          }
          // Several catch-up ticks can run without drawing the action to the framebuffer.
          rendered = false;
          phase = 1;
          ticks = 0;
        }
      }
      case 1 -> {
        if (current.shot() != null && !(current.ready().test(client) && ViewReady.test(client))) {
          rendered = false;
          return;
        }
        if (ticks >= current.delay() && client.levelRenderer.hasRenderedAllSections()) {
          if (current.shot() == null) {
            next();
          } else if (rendered) {
            beginScreenshot(client, current.shot());
            phase = 2;
          }
        }
      }
      default -> {
        if (screenshotReady(client)) {
          LOGGER.info("Captured {}", current.shot());
          next();
        }
      }
    }
  }

  private static void next() {
    step++;
    phase = 0;
    ticks = 0;
  }

  private static void tickCreateWorld(Minecraft client) {
    if (ticks == 25) {
      client.getWindow().setWindowed(1600, 900);
      client.options.hideGui = true;
      client.options.pauseOnLostFocus = false;
      client.options.renderDistance().set(10);
      client.options.gamma().set(1.0);
      client.options.showAutosaveIndicator().set(false);
      client.options.fov().set(70);
      CaptureKit.quiet(client);
    }
    if (!worldStarted
        && ticks > 60
        && client.screen != null
        && client.getOverlay() == null
        && client.level == null) {
      worldStarted = true;
      String name = "overworldodds-capture-" + feature;
      try {
        client
            .createWorldOpenFlows()
            .createFreshLevel(
                name,
                new LevelSettings(
                    name,
                    GameType.CREATIVE,
                    false,
                    Difficulty.NORMAL,
                    true,
                    new GameRules(),
                    WorldDataConfiguration.DEFAULT),
                new WorldOptions(capture.seed(), capture.structures(), false),
                CaptureClient::dimensions,
                null);
      } catch (RuntimeException e) {
        fail(client, "Could not create the capture world: " + e);
        return;
      }
      next();
    }
  }

  private static WorldDimensions dimensions(RegistryAccess registries) {
    return registries
        .registryOrThrow(Registries.WORLD_PRESET)
        .getHolderOrThrow(WorldPresets.NORMAL)
        .value()
        .createWorldDimensions();
  }

  private static void beginScreenshot(Minecraft client, String filename) {
    File directory = new File(client.gameDirectory, "screenshots");
    if (!directory.isDirectory() && !directory.mkdirs()) {
      fail(client, "Could not create screenshot directory " + directory);
      return;
    }
    pendingFile = new File(directory, filename);
    if (pendingFile.exists() && !pendingFile.delete()) {
      LOGGER.warn("Could not delete old screenshot {}", pendingFile);
    }
    screenshotTicks = 0;
    Screenshot.grab(client.gameDirectory, filename, client.getMainRenderTarget(), message -> {});
  }

  private static boolean screenshotReady(Minecraft client) {
    if (++screenshotTicks > 300) {
      fail(client, "no screenshot written to " + pendingFile);
      return false;
    }
    return screenshotTicks >= 8 && pendingFile.isFile() && pendingFile.length() > 0;
  }

  private static void fail(Minecraft client, String message) {
    LOGGER.error("Capture failed: {}", message);
    stop(client);
  }

  private static void stop(Minecraft client) {
    done = true;
    Thread watchdog = new Thread(CaptureClient::dumpStalledStop, "capture-stop-watchdog");
    watchdog.setDaemon(true);
    watchdog.start();
    client.stop();
  }

  /** A stalled world save would otherwise reach capture.sh's timeout with nothing to diagnose. */
  private static void dumpStalledStop() {
    try {
      Thread.sleep(STOP_STALL_MILLIS);
    } catch (InterruptedException e) {
      return;
    }
    StringBuilder dump = new StringBuilder("Client is still stopping, thread dump:");
    Thread.getAllStackTraces()
        .forEach((thread, frames) -> {
          dump.append("\n\n").append(thread.getName()).append(' ').append(thread.getState());
          for (StackTraceElement frame : frames) dump.append("\n  at ").append(frame);
        });
    LOGGER.error("{}", dump);
  }
}
