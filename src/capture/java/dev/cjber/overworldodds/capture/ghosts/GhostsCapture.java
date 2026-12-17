package dev.cjber.overworldodds.capture.ghosts;

import dev.cjber.overworldodds.capture.Capture;
import dev.cjber.overworldodds.capture.CaptureKit;
import dev.cjber.overworldodds.capture.Step;
import dev.cjber.overworldodds.ghosts.entity.GhostEmotion;
import dev.cjber.overworldodds.ghosts.entity.ModEntities;
import dev.cjber.overworldodds.ghosts.entity.PhaseGhost;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Seven shots of the Ghost: phasing, one prank per mood, the advancement and a friend's warning.
 */
public final class GhostsCapture implements Capture {
  private static final int AREA = 12;
  private static final int SETTLE_TICKS = 80;
  private static final int FRAME_TICKS = 8;

  private enum Scene {
    PHASES_WALL("phases-blocks", GhostEmotion.PLAYFUL),
    PLAYFUL_LEVER("playful-lever", GhostEmotion.PLAYFUL),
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

  private int surface = Integer.MIN_VALUE;
  private PhaseGhost ghost;
  private BlockPos campfirePos;
  private BlockPos candleCakePos;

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
    if (surface == Integer.MIN_VALUE) {
      level.getChunk(0, 0);
      surface = CaptureKit.surface(level, 0, 0);
    }
    for (int cx = -2; cx <= 2; cx++) {
      for (int cz = -2; cz <= 2; cz++) {
        level.getChunk(cx, cz);
      }
    }
    CaptureKit.run(
        server,
        List.of(
            "gamemode spectator @a",
            "difficulty peaceful",
            "weather clear",
            "time set 1000",
            "gamerule doDaylightCycle false",
            "gamerule doWeatherCycle false",
            "gamerule doMobSpawning false",
            "kill @e[type=!player]",
            String.format(
                "fill -%d %d -%d %d %d %d minecraft:air",
                AREA, surface, AREA, AREA, surface + 14, AREA),
            String.format(
                "fill -%d %d -%d %d %d %d minecraft:grass_block",
                AREA, surface - 1, AREA, AREA, surface - 1, AREA)));
    AABB clearArea =
        new AABB(
            -AREA - 8,
            level.getMinBuildHeight(),
            -AREA - 8,
            AREA + 8,
            level.getMaxBuildHeight(),
            AREA + 8);
    for (Entity entity : level.getEntitiesOfClass(Entity.class, clearArea)) {
      if (!(entity instanceof Player)) {
        entity.discard();
      }
    }
    campfirePos = null;
    candleCakePos = null;
    ghost = null;
    switch (scene) {
      case PHASES_WALL -> setupPhasesWall(server, level);
      case PLAYFUL_LEVER -> setupPlayfulLever(server, level);
      case GRUMPY_LIGHTS -> setupGrumpyLights(server, level);
      case SHY_HIDES -> setupShyHides(server, level);
      case CURIOUS_FOLLOWS -> setupCuriousFollows(server, level);
      case ADVANCEMENT -> setupAdvancement(server, level);
      case FRIEND_WARNS -> setupFriendWarns(server, level);
    }
    decorateFlowers(server);
  }

  private void setupPhasesWall(MinecraftServer server, ServerLevel level) {
    CaptureKit.run(
        server,
        List.of(
            "fill -6 " + surface + " -1 6 " + (surface + 3) + " -1 minecraft:stone_bricks",
            "setblock 3 " + (surface + 1) + " -1 minecraft:mossy_stone_bricks",
            "setblock -4 " + surface + " -1 minecraft:chiseled_stone_bricks"));
    spawnGhost(level, -0.4, surface - 0.6, 0.8, 0.0F, GhostEmotion.PLAYFUL);
  }

  private void setupPlayfulLever(MinecraftServer server, ServerLevel level) {
    CaptureKit.run(
        server,
        List.of(
            "fill -5 " + surface + " -2 5 " + (surface + 2) + " -2 minecraft:stone_bricks",
            "setblock 0 " + surface + " 0 minecraft:cobblestone",
            "setblock 0 " + (surface + 1) + " 0 minecraft:lever[face=floor,facing=north]"));
    BlockPos leverPos = new BlockPos(0, surface + 1, 0);
    spawnGhost(level, -1.3, surface + 1.2, 1.2, 0.0F, GhostEmotion.PLAYFUL);
    if (!ghost.tryMischief(level)
        || !level.getBlockState(leverPos).getValue(BlockStateProperties.POWERED)) {
      throw new IllegalStateException("The playful Ghost did not flip the lever");
    }
  }

  private void setupGrumpyLights(MinecraftServer server, ServerLevel level) {
    CaptureKit.run(
        server,
        List.of(
            "fill -5 " + surface + " -2 5 " + (surface + 2) + " -2 minecraft:stone_bricks",
            "setblock -1 " + surface + " 0 minecraft:soul_campfire[lit=true]",
            "setblock 2 " + surface + " 0 minecraft:candle_cake[lit=true]"));
    campfirePos = new BlockPos(-1, surface, 0);
    candleCakePos = new BlockPos(2, surface, 0);
    spawnGhost(level, 0.5, surface + 1.0, 1.5, 0.0F, GhostEmotion.GRUMPY);
    ghost.tryMischief(level);
    ghost.tryMischief(level);
    BlockState campfire = level.getBlockState(campfirePos);
    BlockState candleCake = level.getBlockState(candleCakePos);
    if (campfire.getValue(CampfireBlock.LIT) || candleCake.getValue(BlockStateProperties.LIT)) {
      throw new IllegalStateException("The grumpy Ghost did not snuff both lights");
    }
  }

  private void setupShyHides(MinecraftServer server, ServerLevel level) {
    CaptureKit.run(
        server,
        List.of(
            "fill -5 " + surface + " -1 5 " + (surface + 3) + " -1 minecraft:stone",
            "setblock 2 " + (surface + 2) + " -1 minecraft:mossy_cobblestone"));
    spawnGhost(level, 0.0, surface + 1.1, 0.08, 0.0F, GhostEmotion.SHY);
  }

  private void setupCuriousFollows(MinecraftServer server, ServerLevel level) {
    Mob villager = EntityType.VILLAGER.create(level);
    villager.moveTo(0.5, surface, -1.0, 0.0F, 0.0F);
    villager.setNoAi(true);
    level.addFreshEntity(villager);
    spawnGhost(level, -1.2, surface + 1.1, 0.8, 25.0F, GhostEmotion.CURIOUS);
  }

  private void setupAdvancement(MinecraftServer server, ServerLevel level) {
    CaptureKit.run(
        server,
        List.of("fill -5 " + surface + " -2 5 " + (surface + 2) + " -2 minecraft:stone_bricks"));
    spawnGhost(level, -1.3, surface + 1.2, 0.8, 10.0F, GhostEmotion.PLAYFUL);
  }

  private void setupFriendWarns(MinecraftServer server, ServerLevel level) {
    CaptureKit.run(
        server,
        List.of(
            "difficulty normal",
            "fill -6 " + surface + " -2 6 " + (surface + 3) + " -2 minecraft:stone_bricks"));
    Zombie zombie = EntityType.ZOMBIE.create(level);
    zombie.moveTo(1.5, surface, -4.5, 0.0F, 0.0F);
    zombie.setNoAi(true);
    zombie.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
    level.addFreshEntity(zombie);
    spawnGhost(level, -1.0, surface + 1.2, 0.8, 10.0F, GhostEmotion.CURIOUS);
    ghost.befriend(server.getPlayerList().getPlayers().getFirst());
  }

  private void spawnGhost(
      ServerLevel level, double x, double y, double z, float yaw, GhostEmotion emotion) {
    ghost = ModEntities.GHOST.create(level);
    ghost.moveTo(x, y, z, yaw, 0.0F);
    ghost.setEmotion(emotion, 100000);
    ghost.setNoAi(true);
    level.addFreshEntity(ghost);
  }

  private void decorateFlowers(MinecraftServer server) {
    CaptureKit.run(
        server,
        List.of(
            "setblock -5 " + surface + " 1 minecraft:poppy",
            "setblock 5 " + surface + " 1 minecraft:dandelion",
            "setblock 5 " + surface + " 2 minecraft:short_grass",
            "setblock -5 " + surface + " 2 minecraft:short_grass"));
  }

  /** Aims the camera, holds the Ghost still and shows the mood or event the shot is about. */
  private void frame(MinecraftServer server, Scene scene) {
    ServerLevel level = server.overworld();
    ghost.setNoAi(true);
    ghost.setDeltaMovement(Vec3.ZERO);
    ghost.setEmotion(scene.emotion, 100000);
    switch (scene) {
      case PHASES_WALL -> {
        look(server, 0.0, surface + 1.55, 4.0, -0.3, surface + 0.35, 0.8);
        particles(level, ParticleTypes.HEART, 4, 0.02);
      }
      case PLAYFUL_LEVER -> {
        look(server, 0.0, surface + 1.7, 4.1, -0.4, surface + 1.4, 0.5);
        particles(level, ParticleTypes.HEART, 4, 0.02);
      }
      case GRUMPY_LIGHTS -> {
        look(server, 0.4, surface + 1.8, 5.0, 0.4, surface + 1.5, 0.4);
        particles(level, ParticleTypes.ANGRY_VILLAGER, 2, 0.0);
        smoke(level, campfirePos);
        smoke(level, candleCakePos);
      }
      case SHY_HIDES -> {
        look(server, 0.0, surface + 1.6, 3.4, 0.0, surface + 1.4, 0.0);
        particles(level, ParticleTypes.CLOUD, 5, 0.01);
      }
      case CURIOUS_FOLLOWS -> {
        look(server, 0.2, surface + 1.6, 3.5, -0.1, surface + 1.0, -0.2);
        particles(level, ParticleTypes.HAPPY_VILLAGER, 4, 0.0);
        level.sendParticles(
            ParticleTypes.HAPPY_VILLAGER, 0.5, surface + 1.4, -1.0, 2, 0.3, 0.3, 0.3, 0.0);
      }
      case ADVANCEMENT -> {
        look(server, 0.0, surface + 1.65, 3.6, -0.7, surface + 1.3, 0.3);
        CaptureKit.run(
            server, List.of("advancement grant @a only overworldodds:ghosts/befriend_ghost"));
      }
      case FRIEND_WARNS -> {
        look(server, 0.0, surface + 1.7, 4.2, 0.2, surface + 1.3, -1.0);
        particles(level, ParticleTypes.HEART, 3, 0.02);
        ghost.warnOfHostiles(level);
      }
    }
  }

  private static void look(
      MinecraftServer server, double x, double y, double z, double atX, double atY, double atZ) {
    CaptureKit.run(server, List.of(CaptureKit.look(x, y, z, atX, atY, atZ)));
  }

  private void particles(ServerLevel level, SimpleParticleType type, int count, double speed) {
    level.sendParticles(
        type, ghost.getX(), ghost.getY() + 1.0, ghost.getZ(), count, 0.25, 0.2, 0.25, speed);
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
