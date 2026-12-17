package dev.cjber.overworldodds.capture.mythicvillages;

import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.capture.Capture;
import dev.cjber.overworldodds.capture.CaptureKit;
import dev.cjber.overworldodds.capture.Sites;
import dev.cjber.overworldodds.capture.Step;
import dev.cjber.overworldodds.mythicvillages.culture.Culture;
import dev.cjber.overworldodds.mythicvillages.entity.AbstractMythicCreature;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * One generated village of each culture: the whole village, then its guardian close up. The
 * Hellenic guardian is shown with its boss bar, the Norse village also with its supplies.
 */
public final class MythicVillagesCapture implements Capture {
  private static final int WAIT = 400;

  private Sites.Site village;

  @Override
  public List<Step> steps() {
    List<Step> steps = new ArrayList<>();
    steps.addAll(culture(Culture.HELLENIC, List.of(Biomes.PLAINS, Biomes.MEADOW)));
    steps.addAll(culture(Culture.NORSE, List.of(Biomes.SNOWY_PLAINS, Biomes.TAIGA)));
    steps.add(Step.shot("mythic-villages-norse-supply-chest.png", this::openChest, 100));
    steps.addAll(culture(Culture.EGYPTIAN, List.of(Biomes.DESERT)));
    steps.addAll(culture(Culture.JAPANESE, List.of(Biomes.CHERRY_GROVE)));
    return steps;
  }

  private List<Step> culture(Culture culture, List<ResourceKey<Biome>> biomes) {
    String shot = "mythic-villages-" + culture.id();
    return List.of(
        Step.run(
            "find " + culture.id(),
            client -> find(client, culture.villageStructureId(), biomes),
            WAIT),
        Step.shot(shot + "-village.png", client -> {}, 20),
        Step.shot(
            shot + "-guardian.png", client -> guardian(client, culture == Culture.HELLENIC), 100));
  }

  private void find(Minecraft client, String id, List<ResourceKey<Biome>> biomes) {
    CaptureKit.quiet(client);
    client.player.closeContainer();
    client.options.hideGui = true;
    IntegratedServer server = client.getSingleplayerServer();
    server.executeBlocking(() -> {
      CaptureKit.calm(server, 4000);
      village =
          Sites.structure(server.overworld(), OverworldOdds.id("mythic_villages/" + id), biomes);
      CaptureKit.look(server, village.view().eye(), village.centre());
    });
  }

  private void guardian(Minecraft client, boolean bossBar) {
    client.options.hideGui = !bossBar;
    IntegratedServer server = client.getSingleplayerServer();
    server.executeBlocking(() -> {
      ServerLevel level = server.overworld();
      AbstractMythicCreature creature =
          level
              .getEntitiesOfClass(AbstractMythicCreature.class, AABB.of(village.box()).inflate(24))
              .getFirst();
      Sites.Portrait portrait = Sites.portrait(level, village.box(), 4.5);
      Vec3 at = portrait.at();
      Vec3 eye = portrait.eye();
      float yaw = (float) Math.toDegrees(Math.atan2(at.x - eye.x, eye.z - at.z)) + 25.0f;
      creature.setNoAi(true);
      creature.moveTo(at.x, at.y, at.z, yaw, 0.0f);
      creature.setYBodyRot(yaw);
      creature.setYHeadRot(yaw);
      if (bossBar) creature.setHealth(creature.getMaxHealth() * 0.6f);
      CaptureKit.look(server, eye, creature.getBoundingBox().getCenter());
    });
  }

  /** Opens the chest as a player would, which fills it from its loot table. */
  private void openChest(Minecraft client) {
    client.options.hideGui = false;
    IntegratedServer server = client.getSingleplayerServer();
    server.executeBlocking(() -> {
      ServerLevel level = server.overworld();
      BlockPos pos = Sites.find(level, village.box(), Blocks.CHEST);
      AABB chest = new AABB(pos);
      CaptureKit.run(server, List.of("gamemode creative @a", "clear @a"));
      CaptureKit.look(
          server, Sites.viewpoint(level, chest, 2.2, 1.0, false).eye(), chest.getCenter());
      server
          .getPlayerList()
          .getPlayers()
          .getFirst()
          .openMenu(level.getBlockState(pos).getMenuProvider(level, pos));
    });
  }
}
