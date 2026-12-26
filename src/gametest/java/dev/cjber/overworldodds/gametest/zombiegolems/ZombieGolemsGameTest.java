package dev.cjber.overworldodds.gametest.zombiegolems;

import dev.cjber.overworldodds.compat.Compat;
import dev.cjber.overworldodds.compat.Ids;
import dev.cjber.overworldodds.gametest.FeatureSwitch;
import dev.cjber.overworldodds.gametest.TestCompat;
import dev.cjber.overworldodds.zombiegolems.ZombieGolemsFeature;
import dev.cjber.overworldodds.zombiegolems.ZombieGolemsSettings;
import dev.cjber.overworldodds.zombiegolems.entity.ZombieGolemEntity;
import dev.cjber.overworldodds.zombiegolems.logic.GolemSpawnMath;
import dev.cjber.overworldodds.zombiegolems.registry.ModEntities;
import dev.cjber.overworldodds.zombiegolems.registry.ModItems;
import dev.cjber.overworldodds.zombiegolems.registry.ModTags;
import dev.cjber.overworldodds.zombiegolems.server.GolemSpawner;
import dev.cjber.overworldodds.zombiegolems.server.InfectedCoreSuppression;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.monster.zombie.ZombieVillager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

public final class ZombieGolemsGameTest {
  private static final ZombieGolemsFeature FEATURE = ZombieGolemsFeature.INSTANCE;

  private static void buildFloor(GameTestHelper helper) {
    for (int x = 0; x < 8; x++) {
      for (int z = 0; z < 8; z++) {
        helper.setBlock(x, 0, z, Blocks.STONE);
      }
    }
  }

  private static void clearTestEntities(GameTestHelper helper) {
    TestCompat.killAll(helper, ZombieGolemEntity.class);
    TestCompat.killAll(helper, IronGolem.class);
    TestCompat.killAll(helper, ZombieVillager.class);
    TestCompat.killAll(helper, Villager.class);
    TestCompat.killAll(helper, Zombie.class);
    TestCompat.killAll(helper, ItemEntity.class);
  }

  private static int countNearbyDrops(ServerLevel world, BlockPos deathPos, Item item) {
    int count = 0;
    for (ItemEntity entity :
        world.getEntities(EntityType.ITEM, itemEntity -> itemEntity.getItem().is(item))) {
      if (entity.blockPosition().distSqr(deathPos) <= 16.0) {
        count += entity.getItem().getCount();
      }
    }
    return count;
  }

  @SuppressWarnings("deprecation")
  public void groupOfZombieVillagersRaisesAZombieGolem(GameTestHelper helper) {
    buildFloor(helper);
    clearTestEntities(helper);
    ServerLevel world = helper.getLevel();
    world.getServer().setDifficulty(Difficulty.NORMAL, true);
    ZombieVillager first = helper.spawn(EntityType.ZOMBIE_VILLAGER, 3, 1, 3);
    helper.spawn(EntityType.ZOMBIE_VILLAGER, 2, 1, 3);
    helper.spawn(EntityType.ZOMBIE_VILLAGER, 4, 1, 3);
    helper.spawn(EntityType.ZOMBIE_VILLAGER, 3, 1, 2);
    helper.spawn(EntityType.ZOMBIE_VILLAGER, 3, 1, 4);
    ZombieGolemsSettings config = FEATURE.config();
    int villagers = GolemSpawner.countNearbyVillagers(world, first, config.villagerScanRadius);
    if (villagers != 5) {
      throw new AssertionError("expected 5 nearby zombie villagers, got " + villagers);
    }
    double chance =
        GolemSpawnMath.spawnChance(
            villagers,
            config.baseSpawnChance,
            config.perExtraVillagerChance,
            config.maxSpawnChance);
    if (!(chance > config.baseSpawnChance)) {
      throw new AssertionError("a group should raise the spawn chance, got " + chance);
    }
    if (!GolemSpawner.trySpawn(world, first, config, 0.0)) {
      throw new AssertionError("zombie golem did not spawn beside the group");
    }
    int golems = GolemSpawner.countNearbyGolems(world, first, config.golemCheckRadius);
    if (golems != 1) {
      throw new AssertionError("expected 1 zombie golem nearby, got " + golems);
    }
    if (GolemSpawner.trySpawn(world, first, config, 1.0)) {
      throw new AssertionError("a roll above the spawn chance should not spawn a golem");
    }
    ZombieGolemEntity golem =
        world
            .getEntities(
                ModEntities.ZOMBIE_GOLEM,
                candidate -> candidate.isAlive() && candidate.distanceToSqr(first) <= 64.0)
            .stream()
            .findFirst()
            .orElseThrow(() -> new AssertionError("spawned zombie golem is missing"));
    if (!(golem instanceof Enemy)) {
      throw new AssertionError("zombie golem should be a hostile monster");
    }
    if (golem.getMaxHealth() != 100.0F) {
      throw new AssertionError("unexpected zombie golem max health " + golem.getMaxHealth());
    }
    if (Math.abs(golem.getAttributeValue(Attributes.ATTACK_DAMAGE) - 15.0) > 1.0e-9) {
      throw new AssertionError(
          "unexpected zombie golem attack damage "
              + golem.getAttributeValue(Attributes.ATTACK_DAMAGE));
    }
    if (Math.abs(golem.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) - 1.0) > 1.0e-9) {
      throw new AssertionError("zombie golem should have iron golem knockback resistance");
    }
    if (!BuiltInRegistries.ENTITY_TYPE
        .getKey(ModEntities.ZOMBIE_GOLEM)
        .getPath()
        .equals("zombie_golem")) {
      throw new AssertionError("zombie golem entity id is wrong");
    }
    clearTestEntities(helper);
    helper.succeed();
  }

  public void zombieGolemStopsAtTheNearbyCap(GameTestHelper helper) {
    buildFloor(helper);
    clearTestEntities(helper);
    ServerLevel world = helper.getLevel();
    world.getServer().setDifficulty(Difficulty.NORMAL, true);
    ZombieVillager villager = helper.spawn(EntityType.ZOMBIE_VILLAGER, 3, 1, 3);
    ZombieGolemsSettings config = FEATURE.config();
    helper.spawn(ModEntities.ZOMBIE_GOLEM, 2, 1, 2);
    helper.spawn(ModEntities.ZOMBIE_GOLEM, 4, 1, 2);
    int golems = GolemSpawner.countNearbyGolems(world, villager, config.golemCheckRadius);
    if (golems < config.maxGolemsNearby) {
      throw new AssertionError("expected the golem cap to be reached, got " + golems);
    }
    if (GolemSpawner.trySpawn(world, villager, config, 0.0)) {
      throw new AssertionError("a zombie golem rose past the nearby cap");
    }
    clearTestEntities(helper);
    helper.succeed();
  }

  public void peacefulDifficultyStopsGolemRising(GameTestHelper helper) {
    buildFloor(helper);
    clearTestEntities(helper);
    ServerLevel world = helper.getLevel();
    ZombieVillager villager = helper.spawn(EntityType.ZOMBIE_VILLAGER, 3, 1, 3);
    world.getServer().setDifficulty(Difficulty.PEACEFUL, true);
    boolean spawned = GolemSpawner.trySpawn(world, villager, FEATURE.config(), 0.0);
    world.getServer().setDifficulty(Difficulty.NORMAL, true);
    if (spawned) {
      throw new AssertionError("a zombie golem rose in peaceful difficulty");
    }
    clearTestEntities(helper);
    helper.succeed();
  }

  public void existingGolemsStopAttackingOnPeaceful(GameTestHelper helper) {
    buildFloor(helper);
    clearTestEntities(helper);
    ServerLevel world = helper.getLevel();
    try {
      world.getServer().setDifficulty(Difficulty.NORMAL, true);
      IronGolem ironGolem = helper.spawn(EntityType.IRON_GOLEM, 5, 1, 3);
      ironGolem.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000.0);
      ironGolem.setHealth(1000.0F);
      ZombieGolemEntity golem = helper.spawn(ModEntities.ZOMBIE_GOLEM, 2, 1, 3);
      golem.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000.0);
      golem.setHealth(1000.0F);
      awaitTargetForPeacefulTest(helper, world, golem, ironGolem, 0);
    } catch (RuntimeException | Error error) {
      world.getServer().setDifficulty(Difficulty.NORMAL, true);
      throw error;
    }
  }

  private static void awaitTargetForPeacefulTest(
      GameTestHelper helper,
      ServerLevel world,
      ZombieGolemEntity golem,
      IronGolem ironGolem,
      int waited) {
    if (golem.getTarget() == ironGolem) {
      beginPeacefulWithExistingGolem(helper, world, golem, ironGolem);
      return;
    }
    if (waited >= 80) {
      throw new AssertionError("zombie golem did not target the nearby iron golem");
    }
    helper.runAfterDelay(
        1, () -> awaitTargetForPeacefulTest(helper, world, golem, ironGolem, waited + 1));
  }

  private static void beginPeacefulWithExistingGolem(
      GameTestHelper helper, ServerLevel world, ZombieGolemEntity golem, IronGolem ironGolem) {
    if (!golem.isAlive() || !ironGolem.isAlive()) {
      throw new AssertionError("both golems should be alive before the switch to Peaceful");
    }
    ZombieGolemEntity curing = helper.spawn(ModEntities.ZOMBIE_GOLEM, 3, 1, 6);
    curing.startCuring(5);
    if (!curing.isCuring()) {
      throw new AssertionError("the second zombie golem did not start curing");
    }
    world.getServer().setDifficulty(Difficulty.PEACEFUL, true);
    try {
      float ironHealth = ironGolem.getHealth();
      // An Iron Golem shoved by a monster sets its target directly, past every target goal.
      ZombieGolemEntity shoved = helper.spawn(ModEntities.ZOMBIE_GOLEM, 6, 1, 6);
      shoved.setTarget(golem);
      TestCompat.resetInvulnerableTime(golem);
      if (!Compat.hurt(world, golem, world.damageSources().mobAttack(ironGolem), 1.0F)) {
        throw new AssertionError("the iron golem should be able to hurt the zombie golem");
      }
      helper.runAfterDelay(
          2,
          () ->
              watchPeacefulGolems(helper, world, golem, ironGolem, curing, shoved, ironHealth, 2));
    } catch (RuntimeException | Error error) {
      world.getServer().setDifficulty(Difficulty.NORMAL, true);
      throw error;
    }
  }

  private static void watchPeacefulGolems(
      GameTestHelper helper,
      ServerLevel world,
      ZombieGolemEntity golem,
      IronGolem ironGolem,
      ZombieGolemEntity curing,
      ZombieGolemEntity shoved,
      float ironHealth,
      int ticks) {
    try {
      if (!golem.isAlive()) {
        throw new AssertionError("the zombie golem disappeared on Peaceful");
      }
      if (!ironGolem.isAlive()) {
        throw new AssertionError("the iron golem died during the Peaceful check");
      }
      if (golem.getTarget() != null) {
        throw new AssertionError(
            "the zombie golem kept a target on Peaceful: " + golem.getTarget());
      }
      if (shoved.getTarget() != null) {
        throw new AssertionError(
            "the shoved zombie golem kept a target on Peaceful: " + shoved.getTarget());
      }
      if (ironGolem.getHealth() != ironHealth) {
        throw new AssertionError(
            "the iron golem lost health on Peaceful: "
                + ironHealth
                + " to "
                + ironGolem.getHealth());
      }
      if (ticks < 61) {
        int next = ticks + 1;
        helper.runAfterDelay(
            1,
            () ->
                watchPeacefulGolems(
                    helper, world, golem, ironGolem, curing, shoved, ironHealth, next));
        return;
      }
      if (!curing.isRemoved()) {
        throw new AssertionError("the curing zombie golem should be replaced");
      }
      IronGolem cured =
          world
              .getEntities(
                  EntityType.IRON_GOLEM,
                  iron -> iron != ironGolem && iron.isAlive() && iron.distanceTo(curing) < 8.0F)
              .stream()
              .findFirst()
              .orElseThrow(() -> new AssertionError("no iron golem after the cure"));
      if (cured instanceof Enemy) {
        throw new AssertionError("the cured golem should not be hostile");
      }
      world.getServer().setDifficulty(Difficulty.NORMAL, true);
      clearTestEntities(helper);
      helper.succeed();
    } catch (RuntimeException | Error error) {
      world.getServer().setDifficulty(Difficulty.NORMAL, true);
      throw error;
    }
  }

  public void babyZombieVillagersDoNotRaiseGolems(GameTestHelper helper) {
    buildFloor(helper);
    clearTestEntities(helper);
    ServerLevel world = helper.getLevel();
    world.getServer().setDifficulty(Difficulty.NORMAL, true);
    ZombieVillager baby = helper.spawn(EntityType.ZOMBIE_VILLAGER, 3, 1, 3);
    baby.setBaby(true);
    if (GolemSpawner.trySpawn(world, baby, FEATURE.config(), 0.0)) {
      throw new AssertionError("a baby zombie villager raised a zombie golem");
    }
    clearTestEntities(helper);
    helper.succeed();
  }

  public void zombieGolemDropsAnInfectedCoreAndIron(GameTestHelper helper) {
    buildFloor(helper);
    clearTestEntities(helper);
    ServerLevel world = helper.getLevel();
    world.getServer().setDifficulty(Difficulty.NORMAL, true);
    ZombieGolemEntity golem = helper.spawn(ModEntities.ZOMBIE_GOLEM, 3, 1, 3);
    BlockPos deathPos = golem.blockPosition();
    TestCompat.kill(golem, world);
    int cores = countNearbyDrops(world, deathPos, ModItems.INFECTED_CORE);
    if (cores != 1) {
      throw new AssertionError("expected 1 infected core drop, got " + cores);
    }
    int iron = countNearbyDrops(world, deathPos, Items.IRON_INGOT);
    if (iron < 2 || iron > 4) {
      throw new AssertionError("expected 2 to 4 iron ingots from a zombie golem, got " + iron);
    }
    clearTestEntities(helper);
    helper.succeed();
  }

  public void zombieGolemTargetsVillagers(GameTestHelper helper) {
    buildFloor(helper);
    clearTestEntities(helper);
    ServerLevel world = helper.getLevel();
    world.getServer().setDifficulty(Difficulty.NORMAL, true);
    Villager villager = helper.spawn(EntityType.VILLAGER, 5, 1, 3);
    villager.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000.0);
    villager.setHealth(1000.0F);
    ZombieGolemEntity golem = helper.spawn(ModEntities.ZOMBIE_GOLEM, 2, 1, 3);
    helper.runAfterDelay(
        60,
        () -> {
          if (golem.getTarget() != villager) {
            throw new AssertionError("zombie golem did not target the nearby villager");
          }
          clearTestEntities(helper);
          helper.succeed();
        });
  }

  public void zombieGolemTargetsIronGolems(GameTestHelper helper) {
    buildFloor(helper);
    clearTestEntities(helper);
    ServerLevel world = helper.getLevel();
    world.getServer().setDifficulty(Difficulty.NORMAL, true);
    IronGolem ironGolem = helper.spawn(EntityType.IRON_GOLEM, 5, 1, 3);
    ZombieGolemEntity golem = helper.spawn(ModEntities.ZOMBIE_GOLEM, 2, 1, 3);
    helper.runAfterDelay(
        60,
        () -> {
          if (golem.getTarget() != ironGolem) {
            throw new AssertionError("zombie golem did not target the nearby iron golem");
          }
          clearTestEntities(helper);
          helper.succeed();
        });
  }

  public void spawnEggCreatesAZombieGolem(GameTestHelper helper) {
    if (TestCompat.spawnEggItem(ModEntities.ZOMBIE_GOLEM) != ModItems.ZOMBIE_GOLEM_SPAWN_EGG) {
      throw new AssertionError("zombie golem spawn egg points at the wrong entity");
    }
    helper.succeed();
  }

  public void advancementsAreLoaded(GameTestHelper helper) {
    ServerLevel world = helper.getLevel();
    if (!TestCompat.advancementLoaded(
        world.getServer(), Ids.of("overworldodds", "zombie_golems/root"))) {
      throw new AssertionError("zombiegolems:root advancement is missing");
    }
    if (!TestCompat.advancementLoaded(
        world.getServer(), Ids.of("overworldodds", "zombie_golems/infected_core"))) {
      throw new AssertionError("zombiegolems:infected_core advancement is missing");
    }
    helper.succeed();
  }

  @SuppressWarnings("removal") // only a level-registered player counts for suppression
  public void infectedCoreInInventoryCutsHostileSpawns(GameTestHelper helper) {
    buildFloor(helper);
    clearTestEntities(helper);
    ServerLevel world = helper.getLevel();
    ServerPlayer player = TestCompat.mockServerPlayer(helper);
    BlockPos target = player.blockPosition();
    player.getInventory().clearContent();
    if (InfectedCoreSuppression.hasInfectedCore(player)) {
      throw new AssertionError("a new player should not carry an infected core");
    }
    if (InfectedCoreSuppression.suppressionChance(world, target, 32.0, 0.75) != 0.0) {
      throw new AssertionError("spawns should not be suppressed without a core");
    }
    player.getInventory().add(new ItemStack(ModItems.INFECTED_CORE));
    if (!InfectedCoreSuppression.hasInfectedCore(player)) {
      throw new AssertionError("player should carry the infected core");
    }
    double suppression = InfectedCoreSuppression.suppressionChance(world, target, 32.0, 0.75);
    if (Math.abs(suppression - 0.75) > 1.0e-9) {
      throw new AssertionError("expected 0.75 spawn suppression, got " + suppression);
    }
    if (InfectedCoreSuppression.suppressionChance(world, target.above(1000), 32.0, 0.75) != 0.0) {
      throw new AssertionError("a core should not suppress spawns outside its radius");
    }
    if (InfectedCoreSuppression.suppressionChance(world, target, 32.0, 0.0) != 0.0) {
      throw new AssertionError("zero reduction should not suppress spawns");
    }
    if (InfectedCoreSuppression.suppressionChance(world, target, 32.0, 2.0) != 1.0) {
      throw new AssertionError("suppression should never exceed full cancellation");
    }
    if (!GolemSpawnMath.rollsSpawn(0.5, suppression)) {
      throw new AssertionError("a roll under the suppression chance should be cancelled");
    }
    if (GolemSpawnMath.rollsSpawn(0.8, suppression)) {
      throw new AssertionError("a roll above the suppression chance should be allowed");
    }
    helper.succeed();
  }

  private static ZombieGolemEntity findZombieGolem(ServerLevel world, BlockPos near) {
    return world
        .getEntities(
            ModEntities.ZOMBIE_GOLEM,
            golem -> golem.isAlive() && golem.blockPosition().distSqr(near) <= 36.0)
        .stream()
        .findFirst()
        .orElse(null);
  }

  public void tagsLetOtherModsOptIn(GameTestHelper helper) {
    if (!Compat.entityTypeIs(EntityType.ZOMBIE_VILLAGER, ModTags.GOLEM_RAISERS)) {
      throw new AssertionError("zombie villagers should be in golem_raisers");
    }
    if (Compat.entityTypeIs(EntityType.ZOMBIE, ModTags.GOLEM_RAISERS)) {
      throw new AssertionError("plain zombies should not raise golems");
    }
    for (EntityType<?> infector :
        List.of(
            EntityType.ZOMBIE,
            EntityType.HUSK,
            EntityType.DROWNED,
            EntityType.ZOMBIE_VILLAGER,
            ModEntities.ZOMBIE_GOLEM)) {
      if (!Compat.entityTypeIs(infector, ModTags.GOLEM_INFECTORS)) {
        throw new AssertionError(infector + " should be in golem_infectors");
      }
    }
    if (!Compat.entityTypeIs(EntityType.IRON_GOLEM, ModTags.INFECTABLE_GOLEMS)) {
      throw new AssertionError("iron golems should be in infectable_golems");
    }
    if (!Items.GOLDEN_APPLE.getDefaultInstance().is(ModTags.GOLEM_CURES)
        || !Items.IRON_BLOCK.getDefaultInstance().is(ModTags.GOLEM_CURES)
        || Items.APPLE.getDefaultInstance().is(ModTags.GOLEM_CURES)) {
      throw new AssertionError("golem_cures should hold golden apples and iron blocks only");
    }
    buildFloor(helper);
    ZombieGolemEntity golem = helper.spawn(ModEntities.ZOMBIE_GOLEM, 2, 1, 2);
    Zombie zombie = helper.spawn(EntityType.ZOMBIE, 4, 1, 4);
    IronGolem ironGolem = helper.spawn(EntityType.IRON_GOLEM, 6, 1, 6);
    if (zombie.canAttack(golem)) {
      throw new AssertionError("golem_infectors should leave a zombie golem alone");
    }
    if (!zombie.canAttack(ironGolem) || !ironGolem.canAttack(golem)) {
      throw new AssertionError("zombies and iron golems should keep their other targets");
    }
    clearTestEntities(helper);
    helper.succeed();
  }

  public void mobsOutsideTheRaiserTagDoNotRaiseGolems(GameTestHelper helper) {
    buildFloor(helper);
    clearTestEntities(helper);
    ServerLevel world = helper.getLevel();
    world.getServer().setDifficulty(Difficulty.NORMAL, true);
    Zombie zombie = helper.spawn(EntityType.ZOMBIE, 3, 1, 3);
    if (GolemSpawner.trySpawn(world, zombie, FEATURE.config(), 0.0)) {
      throw new AssertionError("a plain zombie raised a zombie golem");
    }
    zombie.discard();
    helper.succeed();
  }

  public void weaknessAndAGoldenAppleCureAZombieGolem(GameTestHelper helper) {
    buildFloor(helper);
    clearTestEntities(helper);
    ServerLevel world = helper.getLevel();
    world.getServer().setDifficulty(Difficulty.NORMAL, true);
    Player player = TestCompat.mockPlayer(helper);
    ZombieGolemEntity golem = helper.spawn(ModEntities.ZOMBIE_GOLEM, 3, 1, 3);
    BlockPos start = golem.blockPosition();

    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GOLDEN_APPLE, 2));
    TestCompat.interactOn(player, golem, InteractionHand.MAIN_HAND);
    if (golem.isCuring()) {
      throw new AssertionError("a golden apple cured a golem that was not weakened");
    }
    golem.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 600));
    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.APPLE));
    TestCompat.interactOn(player, golem, InteractionHand.MAIN_HAND);
    if (golem.isCuring()) {
      throw new AssertionError("a plain apple cured a weakened golem");
    }
    golem.setTarget(player);
    golem.updatePersistentAnger(world, true);
    helper.assertTrue(golem.getPersistentAngerTarget() != null, "Expected a saved anger target");
    var angrySave = TestCompat.saveWithoutId(golem, world);

    ItemStack apples = new ItemStack(Items.GOLDEN_APPLE, 2);
    player.setItemInHand(InteractionHand.MAIN_HAND, apples);
    TestCompat.interactOn(player, golem, InteractionHand.MAIN_HAND);
    if (!golem.isCuring()) {
      throw new AssertionError("a golden apple did not start curing a weakened golem");
    }
    if (apples.getCount() != 1) {
      throw new AssertionError("curing should use one golden apple, left " + apples.getCount());
    }
    if (golem.hasEffect(MobEffects.WEAKNESS) || !golem.hasEffect(MobEffects.STRENGTH)) {
      throw new AssertionError("curing should swap weakness for strength like a zombie villager");
    }
    assertCalm(golem, player);

    var uncured = Compat.create(ModEntities.ZOMBIE_GOLEM, world);
    TestCompat.loadWithoutId(uncured, angrySave, world);
    helper.assertTrue(
        uncured.getPersistentAngerTarget() != null, "An uncured golem should remember its target");

    // Older saves can contain both a running cure and the original anger target.
    angrySave.putInt("CureTicks", 100);
    var restored = Compat.create(ModEntities.ZOMBIE_GOLEM, world);
    TestCompat.loadWithoutId(restored, angrySave, world);
    assertCalm(restored, player);
    var reloaded = Compat.create(ModEntities.ZOMBIE_GOLEM, world);
    TestCompat.loadWithoutId(reloaded, TestCompat.saveWithoutId(restored, world), world);
    assertCalm(reloaded, player);
    golem.startCuring(5);
    helper.runAfterDelay(
        20,
        () -> {
          if (!golem.isRemoved()) {
            throw new AssertionError("the cured zombie golem should be replaced");
          }
          if (findZombieGolem(world, start) != null) {
            throw new AssertionError("a zombie golem is still standing after the cure");
          }
          IronGolem cured =
              world
                  .getEntities(
                      EntityType.IRON_GOLEM, iron -> iron.blockPosition().distSqr(start) <= 36.0)
                  .stream()
                  .findFirst()
                  .orElseThrow(() -> new AssertionError("no iron golem after the cure"));
          if (cured instanceof Enemy) {
            throw new AssertionError("the cured golem should not be hostile");
          }
          clearTestEntities(helper);
          helper.succeed();
        });
  }

  public void ironGolemKilledByAZombieBecomesAZombieGolem(GameTestHelper helper) {
    buildFloor(helper);
    clearTestEntities(helper);
    ServerLevel world = helper.getLevel();
    world.getServer().setDifficulty(Difficulty.NORMAL, true);
    ZombieGolemsSettings config = FEATURE.config();
    double previous = config.ironGolemInfectionChance;
    try {
      config.ironGolemInfectionChance = 1.0;
      Zombie zombie = helper.spawn(EntityType.ZOMBIE, 2, 1, 2);
      IronGolem iron = helper.spawn(EntityType.IRON_GOLEM, 4, 1, 4);
      BlockPos spot = iron.blockPosition();
      Compat.hurt(world, iron, world.damageSources().mobAttack(zombie), 10000.0F);
      if (findZombieGolem(world, spot) == null) {
        throw new AssertionError("an iron golem killed by a zombie did not become a zombie golem");
      }
      if (!iron.isRemoved()) {
        throw new AssertionError("the original iron golem should be replaced");
      }
      ZombieGolemEntity infected = findZombieGolem(world, spot);
      Compat.hurt(world, infected, world.damageSources().mobAttack(zombie), 10000.0F);
      if (!infected.isDeadOrDying()) {
        throw new AssertionError("the zombie golem should die to the attack");
      }

      config.ironGolemInfectionChance = 0.0;
      IronGolem spared = helper.spawn(EntityType.IRON_GOLEM, 6, 1, 6);
      BlockPos sparedSpot = spared.blockPosition();
      Compat.hurt(world, spared, world.damageSources().mobAttack(zombie), 10000.0F);
      if (findZombieGolem(world, sparedSpot) != null) {
        throw new AssertionError("infection chance 0 should leave iron golems dead");
      }

      config.ironGolemInfectionChance = 1.0;
      IronGolem other = helper.spawn(EntityType.IRON_GOLEM, 6, 1, 2);
      BlockPos otherSpot = other.blockPosition();
      Compat.hurt(world, other, world.damageSources().magic(), 10000.0F);
      if (findZombieGolem(world, otherSpot) != null) {
        throw new AssertionError("an iron golem killed by something else became a zombie golem");
      }
    } finally {
      config.ironGolemInfectionChance = previous;
    }
    clearTestEntities(helper);
    helper.succeed();
  }

  public void villagerKilledByAZombieGolemBecomesAZombieVillager(GameTestHelper helper) {
    buildFloor(helper);
    clearTestEntities(helper);
    ServerLevel world = helper.getLevel();
    ZombieGolemsSettings config = FEATURE.config();
    ZombieGolemEntity golem = helper.spawn(ModEntities.ZOMBIE_GOLEM, 2, 1, 2);
    try {
      world.getServer().setDifficulty(Difficulty.EASY, true);
      Villager easy = helper.spawn(EntityType.VILLAGER, 4, 1, 4);
      BlockPos easySpot = easy.blockPosition();
      Compat.hurt(world, easy, world.damageSources().mobAttack(golem), 10000.0F);
      if (!world
          .getEntities(
              EntityType.ZOMBIE_VILLAGER,
              z -> z.isAlive() && z.blockPosition().distSqr(easySpot) <= 16.0)
          .isEmpty()) {
        throw new AssertionError("villagers should not be infected on Easy");
      }

      world.getServer().setDifficulty(Difficulty.HARD, true);
      Villager villager = helper.spawn(EntityType.VILLAGER, 4, 1, 4);
      BlockPos spot = villager.blockPosition();
      Compat.hurt(world, villager, world.damageSources().mobAttack(golem), 10000.0F);
      if (world
          .getEntities(EntityType.ZOMBIE_VILLAGER, z -> z.blockPosition().distSqr(spot) <= 16.0)
          .isEmpty()) {
        throw new AssertionError("a villager killed by a zombie golem on Hard did not turn");
      }
      clearTestEntities(helper);

      config.golemsInfectVillagers = false;
      ZombieGolemEntity second = helper.spawn(ModEntities.ZOMBIE_GOLEM, 2, 1, 2);
      Villager spared = helper.spawn(EntityType.VILLAGER, 4, 1, 4);
      BlockPos sparedSpot = spared.blockPosition();
      Compat.hurt(world, spared, world.damageSources().mobAttack(second), 10000.0F);
      if (!world
          .getEntities(
              EntityType.ZOMBIE_VILLAGER,
              z -> z.isAlive() && z.blockPosition().distSqr(sparedSpot) <= 16.0)
          .isEmpty()) {
        throw new AssertionError("golemsInfectVillagers=false should leave villagers dead");
      }
    } finally {
      config.golemsInfectVillagers = true;
      world.getServer().setDifficulty(Difficulty.NORMAL, true);
    }
    clearTestEntities(helper);
    helper.succeed();
  }

  public void switchedOffGolemsDoNotRiseOrInfect(GameTestHelper helper) {
    buildFloor(helper);
    clearTestEntities(helper);
    ServerLevel world = helper.getLevel();
    world.getServer().setDifficulty(Difficulty.HARD, true);
    ZombieGolemsSettings config = FEATURE.config();
    double previous = config.ironGolemInfectionChance;
    try {
      config.ironGolemInfectionChance = 1.0;
      FeatureSwitch.with(
          FEATURE,
          false,
          () -> {
            ZombieVillager villager = helper.spawn(EntityType.ZOMBIE_VILLAGER, 3, 1, 3);
            if (GolemSpawner.trySpawn(world, villager, config, 0.0)) {
              throw new AssertionError("a zombie golem rose while the feature was off");
            }
            Zombie zombie = helper.spawn(EntityType.ZOMBIE, 2, 1, 2);
            IronGolem iron = helper.spawn(EntityType.IRON_GOLEM, 4, 1, 4);
            BlockPos spot = iron.blockPosition();
            Compat.hurt(world, iron, world.damageSources().mobAttack(zombie), 10000.0F);
            if (findZombieGolem(world, spot) != null) {
              throw new AssertionError("an iron golem was infected while the feature was off");
            }
          });
    } finally {
      config.ironGolemInfectionChance = previous;
      world.getServer().setDifficulty(Difficulty.NORMAL, true);
    }
    clearTestEntities(helper);
    helper.succeed();
  }

  private static void assertCalm(ZombieGolemEntity golem, Player player) {
    if (!golem.isCuring()
        || golem.canAttack(player)
        || golem.getTarget() != null
        || golem.getPersistentAngerTarget() != null
        || golem.isAngry()) {
      throw new AssertionError("A curing golem should forget its target and stay calm");
    }
  }
}
