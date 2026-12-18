package dev.cjber.overworldodds.capture.zombiegolems;

import dev.cjber.overworldodds.compat.Ids;
import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.capture.Capture;
import dev.cjber.overworldodds.capture.CaptureKit;
import dev.cjber.overworldodds.capture.Sites;
import dev.cjber.overworldodds.capture.Stage;
import dev.cjber.overworldodds.capture.Step;
import dev.cjber.overworldodds.zombiegolems.entity.ZombieGolemEntity;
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
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Zombie Golems shots in a plains village: a golem among zombie villagers, one rising, one being
 * cured, a duel with an Iron Golem, the Infected Core tooltip and the advancements tab.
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
        Step.shot(
            "zombie-golems-golem.png", client -> scene(client, DUSK, this::golemAndVillagers), 40),
        Step.shot("zombie-golems-raid.png", this::raid, 40),
        Step.run("rising-scene", client -> scene(client, DUSK, this::rising), 40),
        Step.shot("zombie-golems-rising.png", this::raiseGolem, 5),
        Step.run("curing-scene", client -> scene(client, NOON, this::weakened), 20),
        Step.shot("zombie-golems-curing.png", this::cure, 60),
        Step.shot(
            "zombie-golems-iron-golem-vs-zombie-golem.png",
            client -> scene(client, NOON, this::duel),
            100),
        Step.run("give-core", this::giveCore, 20),
        Step.shot("zombie-golems-infected-core-tooltip.png", ZombieGolemsCapture::openTooltip, 20),
        Step.run("grant-advancements", ZombieGolemsCapture::grantAdvancements, 40),
        Step.shot("zombie-golems-advancements.png", ZombieGolemsCapture::openAdvancements, 20));
  }

  /** Finds open ground in the nearest plains village and settles the world there. */
  private void findVillage(Minecraft client) {
    IntegratedServer server = client.getSingleplayerServer();
    server.executeBlocking(() -> {
      ServerLevel level = server.overworld();
      Sites.Site village =
          Sites.structure(
              level,
              Ids.minecraft("village_plains"),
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

  private void zombieVillagers(List<String> commands, double[][] spots) {
    for (double[] spot : spots) {
      commands.add(summon("minecraft:zombie_villager", spot[0], spot[1], spot[2], ""));
    }
  }

  private void golemAndVillagers(List<String> commands) {
    commands.add(summon("overworldodds:zombie_golem", 0, 0, 0, ""));
    zombieVillagers(
        commands,
        new double[][] {
          {-2.15, 0.45, -28.0}, {-1.45, -1.2, 12.0}, {1.45, -1.2, -12.0}, {2.15, 0.45, 28.0}
        });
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

  /** The villagers stand ready; the golem itself is raised when the shot is taken. */
  private void rising(List<String> commands) {
    zombieVillagers(
        commands,
        new double[][] {
          {-2.4, -0.9, -60.0}, {2.4, -0.9, 60.0}, {-1.7, 0.8, -120.0}, {1.7, 0.8, 120.0}
        });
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

  private void duel(List<String> commands) {
    commands.add("clear @a");
    commands.add("gamemode spectator @a");
    commands.add(summon("minecraft:iron_golem", -1.6, 0, -65, ""));
    commands.add(summon("overworldodds:zombie_golem", 1.6, 0, 65, ""));
  }

  /** Raises the golem the way the feature does, so the smoke and sound are the real ones. */
  private void raiseGolem(Minecraft client) {
    IntegratedServer server = client.getSingleplayerServer();
    server.executeBlocking(() -> {
      // The village's own people wander in while the scene settles.
      server
          .overworld()
          .getEntitiesOfClass(
              Mob.class, new AABB(stage.pos()).inflate(16), mob -> !(mob instanceof ZombieVillager))
          .forEach(Mob::discard);
      CaptureKit.run(server, List.of(summon("overworldodds:zombie_golem", 0, 0, 0, "")));
      GolemSpawner.announceRising(server.overworld(), stage.pos());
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
