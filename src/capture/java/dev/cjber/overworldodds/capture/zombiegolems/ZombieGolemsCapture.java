package dev.cjber.overworldodds.capture.zombiegolems;

import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.capture.Capture;
import dev.cjber.overworldodds.capture.CaptureKit;
import dev.cjber.overworldodds.capture.Step;
import dev.cjber.overworldodds.zombiegolems.registry.ModItems;
import dev.cjber.overworldodds.zombiegolems.server.GolemSpawner;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.inventory.Slot;

/**
 * Zombie Golems shots on a flat world with a small village backdrop: a golem among zombie
 * villagers, one rising, one being cured, a duel with an Iron Golem, the Infected Core tooltip and
 * the advancements tab.
 */
public final class ZombieGolemsCapture implements Capture {
  private static final String TAG = "zg_capture";
  private static final double SUBJECT_Z = 0.5;
  private static final double CAMERA_Z = -5.2;
  private static final int DUSK = 13000;
  private static final int NOON = 6000;

  @Override
  public List<Step> steps() {
    return List.of(
        Step.run("backdrop", ZombieGolemsCapture::buildBackdrop, 40),
        Step.shot(
            "zombie-golems-golem.png",
            client -> scene(client, DUSK, ZombieGolemsCapture::golemAndVillagers),
            40),
        Step.run("rising-scene", client -> scene(client, DUSK, ZombieGolemsCapture::rising), 40),
        Step.shot("zombie-golems-rising.png", ZombieGolemsCapture::raiseGolem, 5),
        Step.shot(
            "zombie-golems-curing.png",
            client -> scene(client, NOON, ZombieGolemsCapture::curing),
            40),
        Step.shot(
            "zombie-golems-iron-golem-vs-zombie-golem.png",
            client -> scene(client, NOON, ZombieGolemsCapture::duel),
            40),
        Step.run("give-core", ZombieGolemsCapture::giveCore, 20),
        Step.shot("zombie-golems-infected-core-tooltip.png", ZombieGolemsCapture::openTooltip, 20),
        Step.run("grant-advancements", ZombieGolemsCapture::grantAdvancements, 40),
        Step.shot("zombie-golems-advancements.png", ZombieGolemsCapture::openAdvancements, 20));
  }

  private static int groundY(Minecraft client) {
    ServerLevel level = client.getSingleplayerServer().overworld();
    return CaptureKit.surface(level, 0, 0);
  }

  private static String fmt(String format, Object... args) {
    return String.format(Locale.ROOT, format, args);
  }

  /** Two plank houses and a dirt path behind the subjects, with torches by the doors. */
  private static void buildBackdrop(Minecraft client) {
    int y = groundY(client);
    List<String> commands = new ArrayList<>();
    commands.add("gamerule doDaylightCycle false");
    commands.add("gamerule doWeatherCycle false");
    commands.add("gamerule doMobSpawning false");
    commands.add("gamerule announceAdvancements false");
    commands.add("weather clear");
    commands.add(fmt("fill -16 %d 2 16 %d 4 dirt_path", y - 1, y - 1));
    for (int x0 : new int[] {-11, 4}) {
      int x1 = x0 + 7;
      commands.add(fmt("fill %d %d 8 %d %d 14 cobblestone", x0, y - 1, x1, y - 1));
      commands.add(fmt("fill %d %d 8 %d %d 14 oak_planks hollow", x0, y, x1, y + 3));
      commands.add(fmt("fill %d %d 8 %d %d 8 oak_log", x0, y, x0, y + 3));
      commands.add(fmt("fill %d %d 8 %d %d 8 oak_log", x1, y, x1, y + 3));
      commands.add(fmt("fill %d %d 14 %d %d 14 oak_log", x0, y, x0, y + 3));
      commands.add(fmt("fill %d %d 14 %d %d 14 oak_log", x1, y, x1, y + 3));
      commands.add(fmt("fill %d %d 7 %d %d 15 spruce_slab", x0 - 1, y + 4, x1 + 1, y + 4));
      int door = x0 + 3;
      commands.add(fmt("setblock %d %d 8 oak_door[half=lower,facing=south]", door, y));
      commands.add(fmt("setblock %d %d 8 oak_door[half=upper,facing=south]", door, y + 1));
      commands.add(fmt("fill %d %d 8 %d %d 8 glass_pane", x0 + 1, y + 1, x0 + 1, y + 2));
      commands.add(fmt("fill %d %d 8 %d %d 8 glass_pane", x1 - 1, y + 1, x1 - 1, y + 2));
      commands.add(fmt("setblock %d %d 7 wall_torch[facing=north]", door - 1, y + 2));
      commands.add(fmt("setblock %d %d 7 wall_torch[facing=north]", door + 1, y + 2));
    }
    CaptureKit.server(client, commands.toArray(String[]::new));
  }

  private static void clearScene(List<String> commands, int time, String gamemode) {
    commands.add("kill @e[tag=" + TAG + "]");
    commands.add("kill @e[type=item]");
    commands.add("effect clear @a");
    commands.add("gamemode " + gamemode + " @a");
    commands.add("time set " + time);
  }

  private interface SceneBuilder {
    void add(List<String> commands, int y);
  }

  private static void scene(Minecraft client, int time, SceneBuilder builder) {
    client.setScreen(null);
    int y = groundY(client);
    List<String> commands = new ArrayList<>();
    clearScene(commands, time, "spectator");
    builder.add(commands, y);
    commands.add(CaptureKit.look(0.5, y + 1.85, CAMERA_Z, 0.5, y + 1.35, SUBJECT_Z));
    CaptureKit.server(client, commands.toArray(String[]::new));
    CaptureKit.quiet(client);
  }

  /** An entity that stands still, takes no damage and is removed again by the next scene. */
  private static String summon(String entity, double x, int y, double z, double yaw, String nbt) {
    return fmt(
        "summon %s %.2f %d %.2f {NoAI:1b,Invulnerable:1b,PersistenceRequired:1b,Silent:1b,"
            + "Tags:[\"%s\"],Rotation:[%.1ff,0f]%s}",
        entity, x, y, z, TAG, yaw, nbt);
  }

  /** Yaw that turns an entity at (x, z) towards the camera, plus a turn in degrees. */
  private static double towardsCamera(double x, double z, double turn) {
    return Math.toDegrees(Math.atan2(-(0.5 - x), CAMERA_Z - z)) + turn;
  }

  private static void zombieVillagers(List<String> commands, int y, double[][] spots) {
    for (double[] spot : spots) {
      double x = 0.5 + spot[0];
      double z = SUBJECT_Z + spot[1];
      commands.add(summon("minecraft:zombie_villager", x, y, z, towardsCamera(x, z, spot[2]), ""));
    }
  }

  private static void golemAndVillagers(List<String> commands, int y) {
    commands.add(summon("overworldodds:zombie_golem", 0.5, y, SUBJECT_Z, 180.0, ""));
    zombieVillagers(
        commands,
        y,
        new double[][] {
          {-2.15, -0.45, -8.0}, {-1.25, 0.45, 12.0}, {1.25, 0.45, -12.0}, {2.15, -0.45, 8.0}
        });
  }

  /** The villagers stand ready; the golem itself is raised when the shot is taken. */
  private static void rising(List<String> commands, int y) {
    zombieVillagers(
        commands,
        y,
        new double[][] {
          {-2.4, 0.9, -10.0}, {2.4, 0.9, 10.0}, {-1.3, -0.8, 20.0}, {1.3, -0.8, -20.0}
        });
  }

  private static void curing(List<String> commands, int y) {
    commands.add(
        summon(
            "overworldodds:zombie_golem",
            0.5,
            y,
            SUBJECT_Z,
            180.0,
            ",CureTicks:3000,active_effects:[{id:\"minecraft:strength\",duration:3000,show_particles:1b}]"));
  }

  private static void duel(List<String> commands, int y) {
    commands.add(summon("minecraft:iron_golem", -1.2, y, SUBJECT_Z, -150.0, ""));
    commands.add(summon("overworldodds:zombie_golem", 2.2, y, SUBJECT_Z, 150.0, ""));
  }

  /** Raises the golem the way the feature does, so the smoke and sound are the real ones. */
  private static void raiseGolem(Minecraft client) {
    int y = groundY(client);
    client
        .getSingleplayerServer()
        .executeBlocking(() -> {
          ServerLevel level = client.getSingleplayerServer().overworld();
          CaptureKit.run(
              client.getSingleplayerServer(),
              List.of(summon("overworldodds:zombie_golem", 0.5, y, SUBJECT_Z, 180.0, "")));
          GolemSpawner.announceRising(level, new BlockPos(0, y, 0));
        });
  }

  private static void giveCore(Minecraft client) {
    client.setScreen(null);
    int y = groundY(client);
    List<String> commands = new ArrayList<>();
    clearScene(commands, NOON, "survival");
    commands.add("difficulty peaceful");
    commands.add("clear @a");
    commands.add("give @a overworldodds:infected_core 1");
    commands.add(CaptureKit.look(0.5, y + 1.7, CAMERA_Z, 0.5, y + 1.5, 20.0));
    CaptureKit.server(client, commands.toArray(String[]::new));
  }

  /** Opens the inventory with the pointer over the core so its tooltip is drawn. */
  private static void openTooltip(Minecraft client) {
    InventoryScreen screen = new InventoryScreen(client.player);
    client.setScreen(screen);
    Slot core = null;
    for (Slot slot : screen.getMenu().slots) {
      if (slot.getItem().is(ModItems.INFECTED_CORE)) core = slot;
    }
    if (core == null) throw new IllegalStateException("the inventory holds no Infected Core");
    double guiX = (screen.width - 176) / 2.0 + core.x + 8.0;
    double guiY = (screen.height - 166) / 2.0 + core.y + 8.0;
    movePointer(
        client,
        guiX * client.getWindow().getScreenWidth() / client.getWindow().getGuiScaledWidth(),
        guiY * client.getWindow().getScreenHeight() / client.getWindow().getGuiScaledHeight());
  }

  /** Sets the pointer in window pixels; opening a screen has just centred it. */
  private static void movePointer(Minecraft client, double x, double y) {
    try {
      Field xpos = client.mouseHandler.getClass().getDeclaredField("xpos");
      Field ypos = client.mouseHandler.getClass().getDeclaredField("ypos");
      xpos.setAccessible(true);
      ypos.setAccessible(true);
      xpos.setDouble(client.mouseHandler, x);
      ypos.setDouble(client.mouseHandler, y);
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException("cannot move the pointer", e);
    }
  }

  private static void grantAdvancements(Minecraft client) {
    client.setScreen(null);
    CaptureKit.server(
        client,
        "advancement revoke @a everything",
        "advancement grant @a only overworldodds:zombie_golems/root",
        "advancement grant @a only overworldodds:zombie_golems/infected_core");
  }

  private static void openAdvancements(Minecraft client) {
    CaptureKit.quiet(client);
    ClientAdvancements advancements = client.player.connection.getAdvancements();
    advancements.setSelectedTab(advancements.get(OverworldOdds.id("zombie_golems/root")), false);
    client.setScreen(new AdvancementsScreen(advancements));
  }
}
