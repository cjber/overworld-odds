package dev.cjber.overworldodds.capture.mythicvillages;

import dev.cjber.overworldodds.capture.Capture;
import dev.cjber.overworldodds.capture.CaptureKit;
import dev.cjber.overworldodds.capture.Step;
import dev.cjber.overworldodds.mythicvillages.MythicVillagesFeature;
import dev.cjber.overworldodds.mythicvillages.culture.Culture;
import dev.cjber.overworldodds.mythicvillages.entity.AbstractMythicCreature;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;

/**
 * Builds each culture's two village layouts side by side on a grass platform, then photographs the
 * layouts, a guardian close up, the guardian boss bar and the norse supply chest.
 */
public final class MythicVillagesCapture implements Capture {
  private static final int CULTURE_SPACING = 64;
  private static final int DEMO_Z = 192;
  private static final int LAYOUT_GAP = 24;
  private static final String[] LAYOUTS = {"start", "variant_2"};

  /** Where one culture's two layouts were built. */
  private static final class Scene {
    final int[] originX = new int[2];
    final int[] originZ = new int[2];
    int originY;
  }

  @Override
  public List<Step> steps() {
    List<Step> steps = new ArrayList<>();
    steps.add(Step.run("quiet", client -> CaptureKit.quiet(client), 10));
    Scene hellenic = new Scene();
    steps.add(setup(Culture.HELLENIC, hellenic));
    steps.add(layouts("hellenic", hellenic));
    steps.add(guardian("hellenic-guardian", hellenic, 0, false));
    steps.add(guardian("boss-bar", hellenic, 0, true));
    Scene norse = new Scene();
    steps.add(setup(Culture.NORSE, norse));
    steps.add(layouts("norse", norse));
    steps.add(guardian("norse-guardian", norse, 1, false));
    steps.add(chest("norse-supply-chest", norse, 0));
    Scene egyptian = new Scene();
    steps.add(setup(Culture.EGYPTIAN, egyptian));
    steps.add(layouts("egyptian", egyptian));
    steps.add(guardian("egyptian-guardian", egyptian, 1, false));
    Scene japanese = new Scene();
    steps.add(setup(Culture.JAPANESE, japanese));
    steps.add(layouts("japanese", japanese));
    steps.add(guardian("japanese-guardian", japanese, 0, false));
    return steps;
  }

  private static Step setup(Culture culture, Scene scene) {
    return Step.run(
        "build " + culture.id(),
        client -> {
          IntegratedServer server = client.getSingleplayerServer();
          server.executeBlocking(() -> build(server, culture, scene));
        },
        120);
  }

  private static void build(IntegratedServer server, Culture culture, Scene scene) {
    ServerLevel level = server.overworld();
    int cellX = -8 + culture.ordinal() * CULTURE_SPACING;
    int cellZ = DEMO_Z;
    int groundY = CaptureKit.surface(level, cellX, cellZ) - 1;
    for (int dz = -2; dz <= 3; dz++) {
      for (int dx = -2; dx <= 6; dx++) {
        level.getChunk((cellX >> 4) + dx, (cellZ >> 4) + dz);
      }
    }
    int farX = cellX + LAYOUT_GAP + 21;
    CaptureKit.run(
        server,
        List.of(
            "gamemode spectator @a",
            "time set noon",
            "weather clear",
            "gamerule doDaylightCycle false",
            "gamerule doWeatherCycle false",
            "gamerule doMobSpawning false",
            "kill @e[type=!player]",
            String.format(
                "fill %d %d %d %d %d %d minecraft:air",
                cellX - 4, groundY + 1, cellZ - 4, farX, groundY + 24, cellZ + 21),
            String.format(
                "fill %d %d %d %d %d %d minecraft:grass_block",
                cellX - 4, groundY, cellZ - 4, farX, groundY, cellZ + 21)));
    for (int layout = 0; layout < LAYOUTS.length; layout++) {
      StructureTemplate template =
          level
              .getStructureManager()
              .get(MythicVillagesFeature.data(culture.villageStructureId() + "/" + LAYOUTS[layout]))
              .orElseThrow();
      BlockPos origin = new BlockPos(cellX + layout * LAYOUT_GAP, groundY, cellZ);
      template.placeInWorld(
          level,
          origin,
          origin,
          new StructurePlaceSettings().setMirror(Mirror.NONE).setRotation(Rotation.NONE),
          level.getRandom(),
          2);
      scene.originX[layout] = origin.getX();
      scene.originZ[layout] = origin.getZ();
    }
    scene.originY = groundY;
    AABB all = new AABB(cellX, groundY, cellZ, farX, groundY + 11, cellZ + 17).inflate(3.0);
    for (AbstractMythicCreature creature :
        level.getEntitiesOfClass(AbstractMythicCreature.class, all)) {
      creature.setNoAi(true);
      creature.setYRot(0.0f);
      creature.setYBodyRot(0.0f);
      creature.setYHeadRot(0.0f);
    }
  }

  private static Step layouts(String culture, Scene scene) {
    return Step.shot(
        "mythic-villages-" + culture + "-layouts.png",
        client -> {
          client.options.hideGui = true;
          double centerX = (scene.originX[0] + scene.originX[1]) / 2.0 + 8.5;
          CaptureKit.server(
              client,
              "kill @e[type=minecraft:villager]",
              CaptureKit.look(
                  centerX,
                  scene.originY + 19.0,
                  scene.originZ[0] + 25.0,
                  centerX,
                  scene.originY + 1.0,
                  scene.originZ[0] + 8.5));
        },
        90);
  }

  private static Step chest(String name, Scene scene, int layout) {
    return Step.shot(
        "mythic-villages-" + name + ".png",
        client -> {
          client.options.hideGui = true;
          int ox = scene.originX[layout];
          int oz = scene.originZ[layout];
          CaptureKit.server(
              client,
              CaptureKit.look(
                  ox + 4.4,
                  scene.originY + 3.6,
                  oz + 4.4,
                  ox + 2.5,
                  scene.originY + 2.4,
                  oz + 2.5));
        },
        90);
  }

  private static Step guardian(String name, Scene scene, int layout, boolean bossBar) {
    return Step.shot(
        "mythic-villages-" + name + ".png",
        client -> {
          client.options.hideGui = !bossBar;
          IntegratedServer server = client.getSingleplayerServer();
          server.executeBlocking(() -> closeUp(server, scene, layout, bossBar, name));
        },
        90);
  }

  private static void closeUp(
      IntegratedServer server, Scene scene, int layout, boolean bossBar, String name) {
    ServerLevel level = server.overworld();
    CaptureKit.run(server, List.of("kill @e[type=minecraft:villager]"));
    if (bossBar) {
      // One guardian only, so a single bar shows.
      int other = 1 - layout;
      AABB box =
          new AABB(
                  scene.originX[other],
                  scene.originY,
                  scene.originZ[other],
                  scene.originX[other] + 17,
                  scene.originY + 11,
                  scene.originZ[other] + 17)
              .inflate(3.0);
      level
          .getEntitiesOfClass(AbstractMythicCreature.class, box)
          .forEach(AbstractMythicCreature::discard);
    }
    int ox = scene.originX[layout];
    int oz = scene.originZ[layout];
    AABB box = new AABB(ox, scene.originY, oz, ox + 17, scene.originY + 11, oz + 17).inflate(3.0);
    List<AbstractMythicCreature> creatures =
        level.getEntitiesOfClass(AbstractMythicCreature.class, box);
    if (creatures.isEmpty()) {
      throw new IllegalStateException("no guardian found for " + name);
    }
    AbstractMythicCreature creature = creatures.getFirst();
    double dirX = ox + 8.5 - creature.getX();
    double dirZ = oz + 8.5 - creature.getZ();
    double length = Math.sqrt(dirX * dirX + dirZ * dirZ);
    if (length < 0.01) {
      dirX = 0.0;
      dirZ = 1.0;
      length = 1.0;
    }
    // Quadruped models face away from the camera at the biped orientation, so turn them around.
    float yaw =
        (float) Math.toDegrees(Math.atan2(-dirX, dirZ))
            + (creature.culture() == Culture.HELLENIC ? 0.0f : 180.0f);
    creature.setYRot(yaw);
    creature.setYBodyRot(yaw);
    creature.setYHeadRot(yaw);
    if (bossBar) {
      creature.setHealth(creature.getMaxHealth() * 0.6f);
    }
    CaptureKit.run(
        server,
        List.of(
            CaptureKit.look(
                creature.getX() + dirX / length * 3.4,
                creature.getY() + 1.0,
                creature.getZ() + dirZ / length * 3.4,
                creature.getX(),
                creature.getY() + creature.getBbHeight() * 0.55,
                creature.getZ())));
  }
}
