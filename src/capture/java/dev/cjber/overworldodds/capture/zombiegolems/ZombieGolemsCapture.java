package dev.cjber.overworldodds.capture.zombiegolems;

import dev.cjber.overworldodds.capture.Capture;
import dev.cjber.overworldodds.capture.CaptureKit;
import dev.cjber.overworldodds.capture.Sites;
import dev.cjber.overworldodds.capture.Stage;
import dev.cjber.overworldodds.capture.Step;
import dev.cjber.overworldodds.zombiegolems.entity.ZombieGolemEntity;
import dev.cjber.overworldodds.zombiegolems.registry.ModItems;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Zombie Golems shots in a plains village: a golem leading a raid at sunset, one being cured and
 * the Infected Core tooltip.
 */
public final class ZombieGolemsCapture implements Capture {
  private static final int DUSK = 12700;
  private static final int NOON = 6000;

  private Stage stage;
  private Stage sunset;
  private Stage home;

  @Override
  public List<Step> steps() {
    return List.of(
        Step.run("village", this::findVillage, 400),
        Step.shot("zombie-golems-raid.png", this::raid, 40),
        Step.run("curing-scene", client -> scene(client, NOON, this::weakened), 20),
        Step.shot("zombie-golems-curing.png", this::cure, 60),
        Step.run("give-core", this::giveCore, 20),
        Step.shot("zombie-golems-infected-core-tooltip.png", ZombieGolemsCapture::openTooltip, 20));
  }

  /** Finds open ground in the nearest plains village and settles the world there. */
  private void findVillage(Minecraft client) {
    IntegratedServer server = client.getSingleplayerServer();
    server.executeBlocking(() -> {
      ServerLevel level = server.overworld();
      Sites.Site village =
          Sites.structure(
              level,
              ResourceLocation.withDefaultNamespace("village_plains"),
              List.of(Biomes.PLAINS));
      stage = Sites.openGround(level, village.box()).orElseThrow();
      home = stage;
      sunset = Sites.sunsetGround(level, village.box()).orElseThrow();
      CaptureKit.calm(server, NOON);
      frame(server);
    });
  }

  private void frame(IntegratedServer server) {
    stage.look(server, new Vec3(0.8, 1.85, 5.6), new Vec3(0, 1.35, 0));
  }

  private interface SceneBuilder {
    void add(List<String> commands);
  }

  private void scene(Minecraft client, int time, SceneBuilder builder) {
    IntegratedServer server = client.getSingleplayerServer();
    CaptureKit.quiet(client);
    client.options.hideGui = true;
    server.executeBlocking(() -> {
      server
          .overworld()
          .getEntitiesOfClass(Mob.class, new AABB(stage.pos()).inflate(16))
          .forEach(Mob::discard);
      List<String> commands = new ArrayList<>();
      commands.add("kill @e[type=item]");
      commands.add("time set " + time);
      builder.add(commands);
      CaptureKit.run(server, commands);
      frame(server);
    });
  }

  /** An entity that stands still at a point of the stage, turned from the camera by degrees. */
  private String summon(String entity, double right, double towards, double turn, String nbt) {
    Vec3 spot = stage.at(right, 0, towards);
    int ground =
        CaptureKit.surface(
            Minecraft.getInstance().getSingleplayerServer().overworld(),
            (int) Math.floor(spot.x),
            (int) Math.floor(spot.z));
    Vec3 at = new Vec3(spot.x, Math.abs(ground - spot.y) <= 2 ? ground : spot.y, spot.z);
    return String.format(
        Locale.ROOT,
        "summon %s %.2f %.2f %.2f {NoAI:1b,Invulnerable:1b,PersistenceRequired:1b,Silent:1b,"
            + "Rotation:[%.1ff,0f]%s}",
        entity,
        at.x,
        at.y,
        at.z,
        stage.yaw(turn),
        nbt);
  }

  /** A zombie golem leading a crowd of the undead through the village at sunset. */
  private void raid(Minecraft client) {
    stage = sunset;
    scene(
        client,
        12650,
        commands -> {
          commands.add(summon("overworldodds:zombie_golem", 0, 0, -8, ""));
          double[][] crowd = {
            {-2.6, -0.8, 14}, {2.4, -1.4, -10}, {-1.5, -2.8, 4}, {1.2, -3.6, -6}, {3.9, -3.4, -16},
            {-4.2, -3.0, 20}, {-3.0, -5.2, 10}, {0.1, -5.6, 0}, {3.0, -6.0, -8}, {5.2, -6.4, -14}
          };
          for (int i = 0; i < crowd.length; i++) {
            String kind = i % 3 == 1 ? "minecraft:zombie" : "minecraft:zombie_villager";
            commands.add(summon(kind, crowd[i][0], crowd[i][1], crowd[i][2], ""));
          }
        });
    IntegratedServer server = client.getSingleplayerServer();
    server.executeBlocking(
        () -> stage.look(server, new Vec3(2.2, 1.2, 3.4), new Vec3(-0.77, 1.7, -3)));
    stage = home;
  }

  private void weakened(List<String> commands) {
    commands.add("gamemode creative @a");
    commands.add("item replace entity @a weapon.mainhand with minecraft:golden_apple 3");
    commands.add(
        summon(
            "overworldodds:zombie_golem",
            0,
            0.6,
            -15,
            ",active_effects:[{id:\"minecraft:weakness\",duration:3000}]"));
  }

  /** Uses the golden apple in the player's hand on the weakened golem. */
  private void cure(Minecraft client) {
    CaptureKit.quiet(client);
    client.options.hideGui = false;
    IntegratedServer server = client.getSingleplayerServer();
    server.executeBlocking(() -> {
      stage.look(server, new Vec3(0.5, 1.62, 4.2), new Vec3(0.2, 1.4, 0.6));
      ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
      ZombieGolemEntity golem =
          server
              .overworld()
              .getEntitiesOfClass(ZombieGolemEntity.class, new AABB(stage.pos()).inflate(8))
              .getFirst();
      if (!golem.interact(player, InteractionHand.MAIN_HAND).consumesAction()) {
        throw new IllegalStateException("the golem took no cure");
      }
    });
  }

  private void giveCore(Minecraft client) {
    scene(
        client,
        NOON,
        commands -> {
          commands.add("gamemode survival @a");
          commands.add("difficulty peaceful");
          commands.add("clear @a");
          commands.add("give @a overworldodds:infected_core 1");
        });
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
}
