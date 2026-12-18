package dev.cjber.overworldodds.capture.ghosts;

import dev.cjber.overworldodds.compat.Ids;
import dev.cjber.overworldodds.capture.Capture;
import dev.cjber.overworldodds.capture.CaptureKit;
import dev.cjber.overworldodds.capture.Sites;
import dev.cjber.overworldodds.capture.Stage;
import dev.cjber.overworldodds.capture.Step;
import dev.cjber.overworldodds.ghosts.entity.GhostEmotion;
import dev.cjber.overworldodds.ghosts.entity.ModEntities;
import dev.cjber.overworldodds.ghosts.entity.PhaseGhost;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Seven shots of the Ghost in a plains village: phasing, one prank or habit per mood, the
 * advancement and a friend's warning.
 */
public final class GhostsCapture implements Capture {
  private static final int SETTLE_TICKS = 300;
  private static final int FRAME_TICKS = 8;

  private enum Scene {
    PHASES_WALL("phases-blocks", GhostEmotion.PLAYFUL),
    PLAYFUL_DOOR("playful-door", GhostEmotion.PLAYFUL),
    GRUMPY_LIGHTS("grumpy-lights", GhostEmotion.GRUMPY),
    SHY_HIDES("shy-hides", GhostEmotion.SHY),
    CURIOUS_FOLLOWS("curious-follows", GhostEmotion.CURIOUS),
    ADVANCEMENT("advancement", GhostEmotion.PLAYFUL),
    FRIEND_WARNS("friend-warns", GhostEmotion.CURIOUS);

    final String shot;
    final GhostEmotion emotion;

    Scene(String shot, GhostEmotion emotion) {
      this.shot = "ghosts-" + shot + ".png";
      this.emotion = emotion;
    }
  }

  private static final int MORNING = 2500;
  private static final int DUSK = 12700;
  private static final int MOONRISE = 14300;
  private static final ResourceLocation VILLAGE =
      Ids.minecraft("village_plains");

  private final List<Stage> walls = new ArrayList<>();
  private final List<Corner> corners = new ArrayList<>();
  private Corner corner;
  private Stage door;
  private Stage open;
  private Stage stage;
  private PhaseGhost ghost;
  private Mob companion;
  private BlockPos campfire;
  private BlockPos candleCake;

  /** A wall seen along its face from one side, with the open view past it. */
  private record Corner(Stage wall, int side, double score) {
    /** Close beside the Ghost, so it fills the middle of the frame with the wall running away. */
    Vec3 eye() {
      return new Vec3(1.25 * side, 1.3, 1.45);
    }

    Vec3 at() {
      return new Vec3(-0.25 * side, 1.05, -0.5);
    }

    static Corner of(ServerLevel level, Stage wall, int side) {
      Corner corner = new Corner(wall, side, 0);
      Vec3 eye = wall.at(corner.eye().x, corner.eye().y, corner.eye().z);
      Vec3 at = wall.at(corner.at().x, corner.at().y, corner.at().z);
      Vec3 ghost = wall.at(0, 1.2, 0.2);
      if (!Sites.open(level, eye, 0)
          || Sites.clip(level, eye, ghost).getType() != HitResult.Type.MISS) {
        return corner;
      }
      Vec3 look = at.subtract(eye).normalize();
      double reach = 0;
      for (int turn = 0; turn <= 40; turn += 10) {
        // Away from the wall, over the open ground.
        Vec3 ray = look.yRot((float) Math.toRadians(turn * side)).add(0, 0.06, 0).scale(48);
        reach += Sites.clip(level, eye, eye.add(ray)).getLocation().distanceTo(eye) / 48 / 5;
      }
      // The moon rises in the east.
      return new Corner(wall, side, reach * (1.2 + look.x));
    }
  }

  @Override
  public List<Step> steps() {
    List<Step> steps = new ArrayList<>();
    for (Scene scene : Scene.values()) {
      steps.add(
          Step.run(
              "setup " + scene.shot,
              client -> {
                CaptureKit.quiet(client);
                client.options.hideGui = scene != Scene.ADVANCEMENT;
                IntegratedServer server = client.getSingleplayerServer();
                server.executeBlocking(() -> setup(server, scene));
              },
              SETTLE_TICKS));
      if (scene == Scene.ADVANCEMENT) {
        steps.add(
            Step.run(
                "grant " + scene.shot,
                client -> {
                  IntegratedServer server = client.getSingleplayerServer();
                  server.executeBlocking(() -> frame(server, scene));
                },
                6));
        steps.add(
            Step.shot(
                scene.shot,
                client -> {
                  client.gui.getChat().clearMessages(true);
                  IntegratedServer server = client.getSingleplayerServer();
                  server.executeBlocking(
                      () -> particles(server.overworld(), ParticleTypes.HEART, 4, 0.02));
                },
                14));
      } else {
        steps.add(
            Step.shot(
                scene.shot,
                client -> {
                  IntegratedServer server = client.getSingleplayerServer();
                  server.executeBlocking(() -> frame(server, scene));
                },
                FRAME_TICKS));
      }
    }
    return steps;
  }

  private void setup(MinecraftServer server, Scene scene) {
    ServerLevel level = server.overworld();
    if (walls.isEmpty()) {
      findStages(level);
      for (Stage wall : walls) {
        corners.add(Corner.of(level, wall, 1));
        corners.add(Corner.of(level, wall, -1));
      }
      corners.sort(Comparator.comparingDouble(Corner::score).reversed());
      if (corners.get(0).score() == 0) throw new IllegalStateException("no wall with a view");
    }
    corner =
        // The runner-up corner on the capture seed has the lit village behind the wall.
        scene == Scene.PHASES_WALL ? corners.get(1) : null;
    CaptureKit.calm(
        server, corner != null ? MOONRISE : scene == Scene.FRIEND_WARNS ? DUSK : MORNING);
    if (ghost != null) ghost.discard();
    if (companion != null) companion.discard();
    companion = null;
    stage =
        switch (scene) {
          case PHASES_WALL -> corner.wall();
          case PLAYFUL_DOOR -> door;
          case GRUMPY_LIGHTS -> walls.get(1);
          case SHY_HIDES -> walls.get(2);
          case FRIEND_WARNS -> walls.get(3);
          case CURIOUS_FOLLOWS, ADVANCEMENT -> open;
        };
    switch (scene) {
      case PHASES_WALL -> {
        int side = corner.side();
        // A lantern by the wall lights the Ghost and the planks it passes through.
        level.setBlockAndUpdate(stage.block(-side, 0, 0), Blocks.OAK_FENCE.defaultBlockState());
        level.setBlockAndUpdate(stage.block(-side, 1, 0), Blocks.LANTERN.defaultBlockState());
        spawnGhost(level, stage.at(0, 0.5, -0.5), 35.0 * side, scene.emotion);
      }
      case PLAYFUL_DOOR -> {
        spawnGhost(level, stage.at(-1.1, 0.9, 0.6), 0, scene.emotion);
        BlockPos pos = stage.block(0, 0, -1);
        mischief(level, () -> level.getBlockState(pos).getValue(BlockStateProperties.OPEN));
      }
      case GRUMPY_LIGHTS -> {
        campfire = stage.block(-1, 0, 1);
        candleCake = stage.block(1, 0, 1);
        level.setBlockAndUpdate(campfire, Blocks.CAMPFIRE.defaultBlockState());
        level.setBlockAndUpdate(
            candleCake,
            Blocks.CANDLE_CAKE.defaultBlockState().setValue(BlockStateProperties.LIT, true));
        spawnGhost(level, stage.at(0, 1.0, 0.4), 0, scene.emotion);
        mischief(
            level,
            () ->
                !level.getBlockState(campfire).getValue(BlockStateProperties.LIT)
                    && !level.getBlockState(candleCake).getValue(BlockStateProperties.LIT));
      }
      case SHY_HIDES -> {
        for (int right = -1; right <= 1; right++) {
          level.setBlockAndUpdate(stage.block(right, 0, 0), Blocks.HAY_BLOCK.defaultBlockState());
        }
        level.setBlockAndUpdate(stage.block(0, 1, 0), Blocks.HAY_BLOCK.defaultBlockState());
        spawnGhost(level, stage.at(0.6, 0.7, 0.3), 20, scene.emotion);
      }
      case CURIOUS_FOLLOWS -> {
        companion = EntityType.VILLAGER.create(level);
        place(level, companion, stage.at(0.9, 0, 0), -60);
        spawnGhost(level, stage.at(-1.0, 0.9, 0.2), -60, scene.emotion);
      }
      case ADVANCEMENT -> spawnGhost(level, stage.at(-0.9, 0.9, 1.4), 10, scene.emotion);
      case FRIEND_WARNS -> {
        companion = EntityType.ZOMBIE.create(level);
        place(level, companion, stage.at(0.9, 0, -2), 0);
        spawnGhost(level, stage.at(-1.0, 0.9, 0.8), 10, scene.emotion);
        ghost.befriend(server.getPlayerList().getPlayers().getFirst());
      }
    }
    look(server, scene);
  }

  /** Four walls, a door and an open spot from the nearest plains villages. */
  private void findStages(ServerLevel level) {
    for (ChunkPos chunk : Sites.startChunks(level, VILLAGE, List.of(Biomes.PLAINS))) {
      StructureStart start =
          level
              .getChunk(chunk.x, chunk.z)
              .getStartForStructure(
                  level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(VILLAGE));
      if (start == null || !start.isValid()) continue;
      BoundingBox box = Sites.bounds(start);
      Sites.load(level, AABB.of(box).inflate(32));
      walls.addAll(Sites.walls(level, box));
      if (door == null) door = Sites.door(level, box).orElse(null);
      if (open == null) open = Sites.openGround(level, box).orElse(null);
      if (walls.size() >= 10 && door != null && open != null) return;
    }
    throw new IllegalStateException(
        "villages gave " + walls.size() + " clear walls, door " + door + ", open ground " + open);
  }

  private void mischief(ServerLevel level, BooleanSupplier done) {
    for (int attempt = 0; attempt < 20 && !done.getAsBoolean(); attempt++) {
      ghost.tryMischief(level);
    }
    if (!done.getAsBoolean()) throw new IllegalStateException("the Ghost played no prank");
  }

  private void spawnGhost(ServerLevel level, Vec3 pos, double turn, GhostEmotion emotion) {
    ghost = ModEntities.GHOST.create(level);
    ghost.setEmotion(emotion, 100000);
    place(level, ghost, pos, turn);
  }

  private void place(ServerLevel level, Mob mob, Vec3 pos, double turn) {
    float yaw = stage.yaw(turn);
    mob.moveTo(pos.x, pos.y, pos.z, yaw, 0.0F);
    mob.setYHeadRot(yaw);
    mob.setYBodyRot(yaw);
    mob.setNoAi(true);
    level.addFreshEntity(mob);
  }

  private void look(MinecraftServer server, Scene scene) {
    switch (scene) {
      case PHASES_WALL -> stage.look(server, corner.eye(), corner.at());
      case PLAYFUL_DOOR -> stage.look(server, new Vec3(1.2, 1.9, 4.2), new Vec3(-0.3, 1.2, 0));
      case GRUMPY_LIGHTS -> stage.look(server, new Vec3(0.6, 2.0, 4.6), new Vec3(0, 1.0, 0.4));
      case SHY_HIDES -> stage.look(server, new Vec3(1.6, 1.8, 3.8), new Vec3(0.2, 1.1, 0));
      case CURIOUS_FOLLOWS -> stage.look(server, new Vec3(0, 1.8, 4.2), new Vec3(0, 1.1, 0));
      case ADVANCEMENT -> stage.look(server, new Vec3(0.4, 1.7, 5.0), new Vec3(0, 1.4, 0));
      case FRIEND_WARNS -> stage.look(server, new Vec3(0.2, 1.8, 4.8), new Vec3(0, 1.2, -0.5));
    }
  }

  /** Holds the Ghost still and shows the mood or event the shot is about. */
  private void frame(MinecraftServer server, Scene scene) {
    ServerLevel level = server.overworld();
    // A chunk that reloads while the scene settles gives its mobs new objects.
    ghost = (PhaseGhost) level.getEntity(ghost.getUUID());
    if (ghost == null) throw new IllegalStateException("the Ghost left before " + scene.shot);
    if (companion != null) companion = (Mob) level.getEntity(companion.getUUID());
    // Animals and villagers wander in while the scene settles.
    AABB front = new AABB(stage.pos()).inflate(8);
    level
        .getEntitiesOfClass(Mob.class, front, mob -> mob != ghost && mob != companion)
        .forEach(Entity::discard);
    ghost.setDeltaMovement(Vec3.ZERO);
    ghost.setEmotion(scene.emotion, 100000);
    switch (scene) {
      // Half of these start inside the wall and stay hidden.
      case PHASES_WALL -> particles(level, ParticleTypes.HEART, 2, 0.02);
      case PLAYFUL_DOOR -> particles(level, ParticleTypes.HEART, 4, 0.02);
      case GRUMPY_LIGHTS -> {
        particles(level, ParticleTypes.ANGRY_VILLAGER, 2, 0.0);
        smoke(level, campfire);
        smoke(level, candleCake);
      }
      case SHY_HIDES -> particles(level, ParticleTypes.CLOUD, 5, 0.01);
      case CURIOUS_FOLLOWS -> particles(level, ParticleTypes.HAPPY_VILLAGER, 4, 0.0);
      case ADVANCEMENT ->
          CaptureKit.run(
              server, List.of("advancement grant @a only overworldodds:ghosts/befriend_ghost"));
      case FRIEND_WARNS -> {
        particles(level, ParticleTypes.HEART, 3, 0.02);
        ghost.warnOfHostiles(level);
      }
    }
  }

  private void particles(ServerLevel level, SimpleParticleType type, int count, double speed) {
    level.sendParticles(
        type, ghost.getX(), ghost.getY() + 1.6, ghost.getZ(), count, 0.25, 0.2, 0.25, speed);
  }

  private static void smoke(ServerLevel level, BlockPos pos) {
    level.sendParticles(
        ParticleTypes.LARGE_SMOKE,
        pos.getX() + 0.5,
        pos.getY() + 0.7,
        pos.getZ() + 0.5,
        6,
        0.1,
        0.15,
        0.1,
        0.01);
  }
}
