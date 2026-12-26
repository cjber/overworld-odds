package dev.cjber.overworldodds.capture.mythicvillages;

import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.capture.Capture;
import dev.cjber.overworldodds.capture.CaptureKit;
import dev.cjber.overworldodds.capture.Sites;
import dev.cjber.overworldodds.capture.Step;
import dev.cjber.overworldodds.mythicvillages.culture.Culture;
import dev.cjber.overworldodds.mythicvillages.entity.AbstractMythicCreature;
import dev.cjber.overworldodds.mythicvillages.registry.ModItems;
import dev.cjber.overworldodds.mythicvillages.registry.ModProfessions;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.DoublePredicate;
import java.util.stream.DoubleStream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/**
 * One generated village of each culture: its street and shrine with the people out at sunset or
 * sunrise, then the Hellenic guardian close up with its boss bar.
 */
public final class MythicVillagesCapture implements Capture {
  private static final int WAIT = 400;

  private Sites.Site village;
  private Villager hellenicMerchant;

  @Override
  public List<Step> steps() {
    List<Step> steps = new ArrayList<>();
    steps.addAll(culture(Culture.JAPANESE, new Scene("village", 8, WEST, 600)));
    steps.addAll(culture(Culture.NORSE, new Scene("village", 8, EAST, 100)));
    steps.addAll(culture(Culture.HELLENIC, new Scene("village", 2.6, WEST, 100)));
    steps.add(Step.shot("mythic-villages-merchants.png", this::merchants, 100));
    steps.add(Step.shot("mythic-villages-trading.png", this::trading, 60));
    steps.add(Step.run("close trading", this::closeTrading, 10));
    steps.addAll(
        culture(
            Culture.EGYPTIAN,
            new Scene("village", 8, EAST, 100),
            new Scene("ankh", 2.6, EAST, 100, true)));
    return steps;
  }

  private static final int WEST = -1;
  private static final int EAST = 1;

  /**
   * A view of the street: the camera height above the ground, which way it looks and how many ticks
   * of time the sun is from the horizon.
   */
  private record Scene(String name, double height, int looking, int below, boolean ankh) {
    Scene(String name, double height, int looking, int below) {
      this(name, height, looking, below, false);
    }
  }

  private List<Step> culture(Culture culture, Scene... scenes) {
    String shot = "mythic-villages-" + culture.id();
    List<Step> steps = new ArrayList<>();
    steps.add(
        Step.run(
            "find " + culture.id(), client -> find(client, culture.villageStructureId()), WAIT));
    for (Scene scene : scenes) {
      steps.add(Step.shot(shot + "-" + scene.name() + ".png", client -> scene(client, scene), 120));
    }
    if (culture == Culture.HELLENIC) {
      steps.add(Step.shot(shot + "-guardian.png", this::guardian, 100));
    }
    return steps;
  }

  /** People in the street in front of the shrine, with its guardian, as the sun sets or rises. */
  private void scene(Minecraft client, Scene shot) {
    client.options.hideGui = true;
    IntegratedServer server = client.getSingleplayerServer();
    server.executeBlocking(() -> {
      ServerLevel level = server.overworld();
      Sites.View scene =
          street(level, village.start(), new double[] {shot.height()}, x -> x * shot.looking() > 0);
      List<Mob> people = new ArrayList<>();
      for (Mob mob : level.getEntitiesOfClass(Mob.class, AABB.of(village.box()).inflate(24))) {
        mob.setNoAi(true);
        if (mob instanceof Villager villager) {
          if (villager.isSleeping()) villager.stopSleeping();
          people.add(villager);
        }
      }
      List<Vec3> spots = spots(level, pavement(level, village.start()), scene.eye(), scene.at());
      for (int i = 0; i < Math.min(people.size(), spots.size()); i++) {
        Vec3 spot = spots.get(i);
        // In pairs, each turned to the other.
        int other = i % 2 == 0 ? Math.min(i + 1, spots.size() - 1) : i - 1;
        stand(people.get(i), spot, i == other ? scene.eye() : spots.get(other));
      }
      AbstractMythicCreature guardian =
          level
              .getEntitiesOfClass(AbstractMythicCreature.class, AABB.of(village.box()).inflate(24))
              .getFirst();
      stand(guardian, guardianSpot(level, scene.eye(), guardian), scene.eye());
      if (shot.ankh()) useAnkh(level, server);
      CaptureKit.lowSun(server, scene, shot.below());
      CaptureKit.look(server, scene.eye(), scene.at());
    });
  }

  /** The four culture merchants side by side in the street, lit by the low sun. */
  private void merchants(Minecraft client) {
    client.options.hideGui = true;
    CaptureKit.quiet(client);
    IntegratedServer server = client.getSingleplayerServer();
    server.executeBlocking(() -> {
      ServerLevel level = server.overworld();
      MerchantLine line =
          merchantLine(level, pavement(level, village.start(), true), village.view().eye());
      if (line == null) {
        throw new IllegalStateException("no open street for the merchant line");
      }
      List<Villager> merchants = new ArrayList<>();
      int index = 0;
      for (Culture culture : Culture.values()) {
        VillagerType type = villagerType(culture);
        Villager merchant = new Villager(EntityType.VILLAGER, level, type);
        merchant.setVillagerData(
            merchant
                .getVillagerData()
                .setType(type)
                .setProfession(ModProfessions.profession(culture))
                .setLevel(1));
        merchant.setVillagerXp(0);
        merchant.setNoAi(true);
        merchant.setPersistenceRequired();
        // Placed before it is added: the client never sees one moved in from an unloaded chunk.
        stand(merchant, line.places().get(index++), line.eye());
        level.addFreshEntity(merchant);
        merchants.add(merchant);
        if (culture == Culture.HELLENIC) hellenicMerchant = merchant;
      }
      Set<Mob> keep = new HashSet<>(merchants);
      for (Mob mob : level.getEntitiesOfClass(Mob.class, AABB.of(village.box()).inflate(48))) {
        if (!keep.contains(mob)) mob.discard();
      }
      CaptureKit.lowSun(server, new Sites.View(line.eye(), line.at(), 1.0), 100);
      CaptureKit.look(server, line.eye(), line.at());
    });
  }

  private static VillagerType villagerType(Culture culture) {
    return switch (culture) {
      case HELLENIC, JAPANESE -> VillagerType.PLAINS;
      case NORSE -> VillagerType.TAIGA;
      case EGYPTIAN -> VillagerType.DESERT;
    };
  }

  private record MerchantLine(Vec3 eye, Vec3 at, List<Vec3> places) {}

  /**
   * Open paving with room for four abreast and a clear camera before them, where plants hide the
   * fewest of them, the nearest to a point first.
   */
  private static MerchantLine merchantLine(ServerLevel level, List<Vec3> pavement, Vec3 near) {
    List<Vec3> centres =
        pavement.stream().sorted(Comparator.comparingDouble(near::distanceTo)).toList();
    MerchantLine best = null;
    long mostClear = -1;
    for (Vec3 centre : centres) {
      for (int turn = 0; turn < 16; turn++) {
        double angle = Math.PI * turn / 8;
        Vec3 look = new Vec3(Math.cos(angle), 0, Math.sin(angle));
        List<Vec3> places =
            DoubleStream.of(-1.8, -0.6, 0.6, 1.8)
                .mapToObj(offset -> centre.add(-look.z * offset, 0, look.x * offset))
                .toList();
        if (!places.stream().allMatch(place -> standable(level, place))) continue;
        for (double distance : new double[] {3.8, 4.4, 3.4}) {
          Vec3 eye = centre.add(-look.x * distance, 1.55, -look.z * distance);
          if (!Sites.open(level, eye, 1)
              || !places.stream().allMatch(place -> inSight(level, eye, place))) {
            continue;
          }
          long clear = places.stream().filter(place -> clearOfPlants(level, eye, place)).count();
          if (clear > mostClear) {
            mostClear = clear;
            best = new MerchantLine(eye, centre.add(0, 1.35, 0), places);
          }
          if (clear == places.size()) return best;
        }
      }
    }
    return best;
  }

  private static boolean inSight(ServerLevel level, Vec3 eye, Vec3 place) {
    return Sites.clip(level, eye, place.add(0, 0.4, 0)).getType() == HitResult.Type.MISS
        && Sites.clip(level, eye, place.add(0, 1.6, 0)).getType() == HitResult.Type.MISS;
  }

  private static boolean clearOfPlants(ServerLevel level, Vec3 eye, Vec3 place) {
    ClipContext sight =
        new ClipContext(
            eye,
            place.add(0, 0.2, 0),
            ClipContext.Block.OUTLINE,
            ClipContext.Fluid.NONE,
            CollisionContext.empty());
    return level.clip(sight).getType() == HitResult.Type.MISS;
  }

  private static boolean standable(ServerLevel level, Vec3 at) {
    int x = (int) Math.floor(at.x);
    int y = (int) Math.floor(at.y);
    int z = (int) Math.floor(at.z);
    if (CaptureKit.surface(level, x, z) != y) return false;
    BlockPos pos = new BlockPos(x, y, z);
    return level.getBlockState(pos).isAir() && level.getBlockState(pos.above()).isAir();
  }

  /** Opens the novice Hellenic merchant's trade screen for the player. */
  private void trading(Minecraft client) {
    client.options.hideGui = false;
    CaptureKit.quiet(client);
    IntegratedServer server = client.getSingleplayerServer();
    server.executeBlocking(() -> {
      ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
      if (hellenicMerchant == null || !hellenicMerchant.isAlive()) {
        throw new IllegalStateException("no Hellenic merchant to trade with");
      }
      player.setGameMode(GameType.CREATIVE);
      hellenicMerchant.setTradingPlayer(null);
      hellenicMerchant.mobInteract(player, InteractionHand.MAIN_HAND);
      if (hellenicMerchant.getTradingPlayer() != player) {
        throw new IllegalStateException("the Hellenic merchant did not open its trade screen");
      }
      if (hellenicMerchant.getOffers().size() != 2) {
        throw new IllegalStateException(
            "expected two novice trades, got " + hellenicMerchant.getOffers().size());
      }
    });
  }

  /** Closes the trade screen so the following scenes start clean. */
  private void closeTrading(Minecraft client) {
    client.options.hideGui = true;
    if (client.player != null) client.player.closeContainer();
    client.setScreen(null);
    IntegratedServer server = client.getSingleplayerServer();
    if (server != null) {
      server.executeBlocking(() -> {
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        player.closeContainer();
        if (hellenicMerchant != null && hellenicMerchant.getTradingPlayer() == player) {
          hellenicMerchant.setTradingPlayer(null);
        }
      });
    }
  }

  /** Uses the Ankh of the Sphinx from the shrine, so everyone around it glows. */
  private void useAnkh(ServerLevel level, IntegratedServer server) {
    ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
    Vec3 centre = AABB.of(part("centre")).getCenter();
    player.teleportTo(centre.x, centre.y, centre.z);
    new ItemStack(ModItems.relic(Culture.EGYPTIAN)).use(level, player, InteractionHand.MAIN_HAND);
  }

  private static void stand(Mob mob, Vec3 at, Vec3 facing) {
    float yaw = (float) Math.toDegrees(Math.atan2(at.x - facing.x, facing.z - at.z));
    mob.moveTo(at.x, at.y, at.z, yaw, 0.0f);
    mob.setYBodyRot(yaw);
    mob.setYHeadRot(yaw);
  }

  /** Open ground of the shrine nearest the camera, in its sight. */
  private Vec3 guardianSpot(ServerLevel level, Vec3 eye, Mob guardian) {
    BoundingBox box = part("centre");
    Vec3 best = guardian.position();
    double nearest = Double.MAX_VALUE;
    for (int x = box.minX() + 1; x < box.maxX(); x++) {
      for (int z = box.minZ() + 1; z < box.maxZ(); z++) {
        Vec3 at = Vec3.atBottomCenterOf(new BlockPos(x, CaptureKit.surface(level, x, z), z));
        if (at.y > box.minY() + 6 || !Sites.open(level, at.add(0, 1.1, 0), 1)) continue;
        if (Sites.clip(level, eye, at.add(0, 1, 0)).getType() != HitResult.Type.MISS) continue;
        double distance = at.distanceTo(eye);
        if (distance < nearest) {
          nearest = distance;
          best = at;
        }
      }
    }
    return best;
  }

  /** The view that has the shrine, the most houses and the most street in it. */
  private Sites.View street(
      ServerLevel level, StructureStart start, double[] heights, DoublePredicate looking) {
    AABB centre = AABB.of(part(start, "centre"));
    Sites.load(level, centre.inflate(64));
    List<Vec3> pavement = pavement(level, start);
    Vec3 subject = centre.getCenter();
    Vec3 at = new Vec3(subject.x, Math.min(subject.y, centre.minY + 8), subject.z);
    return Sites.lowSun(
        level,
        at,
        new double[] {22, 26, 30, 34, 38, 42},
        heights,
        looking,
        eye -> {
          double share = Sites.share(level, eye, centre) * Sites.foreground(level, eye, at, 0.2);
          if (share < 0.3) return 0;
          long houses =
              start.getPieces().stream()
                  .map(piece -> AABB.of(piece.getBoundingBox()))
                  .filter(box -> box.getYsize() >= 6 && !box.equals(centre))
                  .filter(box -> inFrame(eye, at, box.getCenter(), 42))
                  .filter(box -> Sites.share(level, eye, box) >= 0.3)
                  .count();
          int people = spots(level, pavement, eye, at).size();
          return share * (1 + Math.min(houses, 5)) / 6 * (2 + people) / 8;
        });
  }

  private static boolean inFrame(Vec3 eye, Vec3 at, Vec3 point, double degrees) {
    Vec3 look = at.subtract(eye).multiply(1, 0, 1).normalize();
    Vec3 line = point.subtract(eye).multiply(1, 0, 1).normalize();
    return look.dot(line) > Math.cos(Math.toRadians(degrees));
  }

  /** Every open standing position on the village's streets. */
  private static List<Vec3> pavement(ServerLevel level, StructureStart start) {
    return pavement(level, start, false);
  }

  private static List<Vec3> pavement(ServerLevel level, StructureStart start, boolean market) {
    List<Vec3> found = new ArrayList<>();
    for (StructurePiece piece : start.getPieces()) {
      String name = ((PoolElementStructurePiece) piece).getElement().toString();
      boolean open =
          name.contains("/street_")
              || name.contains("/approach")
              || (market && name.contains("/market"));
      if (!open) continue;
      BoundingBox box = piece.getBoundingBox();
      for (int x = box.minX(); x <= box.maxX(); x++) {
        for (int z = box.minZ(); z <= box.maxZ(); z++) {
          BlockPos pos = new BlockPos(x, CaptureKit.surface(level, x, z), z);
          if (pos.getY() > box.minY() + 5 || !level.canSeeSky(pos)) continue;
          if (!level.getBlockState(pos).isAir() || !level.getBlockState(pos.above()).isAir()) {
            continue;
          }
          found.add(Vec3.atBottomCenterOf(pos));
        }
      }
    }
    return found;
  }

  /** Up to six places in the street the camera sees, in pairs a step or two apart. */
  private static List<Vec3> spots(ServerLevel level, List<Vec3> pavement, Vec3 eye, Vec3 at) {
    List<Vec3> found = new ArrayList<>();
    List<Vec3> seen =
        pavement.stream()
            .filter(spot -> spot.distanceTo(eye) > 7 && spot.distanceTo(eye) < 24)
            .filter(spot -> inFrame(eye, at, spot, 35))
            .sorted(Comparator.comparingDouble(eye::distanceTo))
            .toList();
    for (Vec3 spot : seen) {
      if (found.size() == 6) break;
      boolean second = found.size() % 2 == 1;
      boolean fits =
          second
              ? found.getLast().distanceTo(spot) > 1.4 && found.getLast().distanceTo(spot) < 2.6
              : found.stream().allMatch(other -> other.distanceTo(spot) > 4);
      if (fits && Sites.clip(level, eye, spot.add(0, 1, 0)).getType() == HitResult.Type.MISS) {
        found.add(spot);
      }
    }
    return found;
  }

  private BoundingBox part(String piece) {
    return part(village.start(), piece);
  }

  /** The box of one piece of a village. */
  private static BoundingBox part(StructureStart start, String name) {
    return start.getPieces().stream()
        .filter(piece ->
            ((PoolElementStructurePiece) piece).getElement().toString().contains("/" + name + "]"))
        .map(StructurePiece::getBoundingBox)
        .findFirst()
        .orElseThrow();
  }

  private void find(Minecraft client, String id) {
    CaptureKit.quiet(client);
    client.options.hideGui = true;
    IntegratedServer server = client.getSingleplayerServer();
    server.executeBlocking(() -> {
      CaptureKit.calm(server, 4000);
      ServerLevel level = server.overworld();
      ResourceLocation structureId = OverworldOdds.id("mythic_villages/" + id);
      List<ResourceKey<Biome>> biomes =
          level
              .registryAccess()
              .registryOrThrow(Registries.STRUCTURE)
              .get(structureId)
              .biomes()
              .stream()
              .map(biome -> biome.unwrapKey().orElseThrow())
              .toList();
      village =
          Sites.structure(
              level,
              structureId,
              biomes,
              (world, start) -> street(world, start, new double[] {2.6, 8}, x -> true));
      CaptureKit.look(server, village.view().eye(), village.view().at());
    });
  }

  private void guardian(Minecraft client) {
    client.options.hideGui = false;
    IntegratedServer server = client.getSingleplayerServer();
    server.executeBlocking(() -> {
      ServerLevel level = server.overworld();
      AbstractMythicCreature creature =
          level
              .getEntitiesOfClass(AbstractMythicCreature.class, AABB.of(village.box()).inflate(24))
              .getFirst();
      // Stop everyone walking into the frame.
      level
          .getEntitiesOfClass(Mob.class, AABB.of(village.box()).inflate(24))
          .forEach(mob -> mob.setNoAi(true));
      Sites.Portrait portrait = Sites.portrait(level, part("centre"), creature, 5.5);
      Vec3 at = portrait.at();
      Vec3 eye = portrait.eye();
      float yaw = (float) Math.toDegrees(Math.atan2(at.x - eye.x, eye.z - at.z)) + 25.0f;
      creature.moveTo(at.x, at.y, at.z, yaw, 0.0f);
      creature.setYBodyRot(yaw);
      creature.setYHeadRot(yaw);
      creature.setHealth(creature.getMaxHealth() * 0.6f);
      CaptureKit.look(server, eye, creature.getBoundingBox().getCenter());
    });
  }
}
