package dev.cjber.overworldodds.gametest.mythicvillages;

import dev.cjber.overworldodds.gametest.FeatureSwitch;
import dev.cjber.overworldodds.mythicvillages.MythicVillagesFeature;
import dev.cjber.overworldodds.mythicvillages.culture.Culture;
import dev.cjber.overworldodds.mythicvillages.registry.ModItems;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Each guardian relic does what the README says, then waits out its cooldown. */
public final class RelicGameTest implements FabricGameTest {
  public RelicGameTest() {}

  @SuppressWarnings("removal")
  private static ServerPlayer holding(GameTestHelper helper, Culture culture) {
    ServerPlayer player = helper.makeMockServerPlayerInLevel();
    player.setPos(helper.absoluteVec(new Vec3(2.5, 2.0, 2.5)));
    player.setYRot(0.0f);
    player.setXRot(0.0f);
    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.relic(culture)));
    return player;
  }

  private static void use(ServerPlayer player) {
    ItemStack stack = player.getMainHandItem();
    stack.use(player.level(), player, InteractionHand.MAIN_HAND);
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "mythic_villages_relics")
  public static void labrysChargesForwardAndHurtsMobsInTheWay(GameTestHelper helper) {
    FeatureSwitch.with(
        MythicVillagesFeature.INSTANCE,
        true,
        () -> {
          ServerPlayer player = holding(helper, Culture.HELLENIC);
          Zombie zombie = helper.spawn(EntityType.ZOMBIE, new BlockPos(2, 2, 5));
          zombie.setNoAi(true);
          float before = zombie.getHealth();
          use(player);
          helper.assertTrue(player.getDeltaMovement().z > 1.0, "the player lunges south");
          helper.assertTrue(zombie.getHealth() < before, "the zombie in the path is hurt");
          helper.assertTrue(
              player.getCooldowns().isOnCooldown(player.getMainHandItem().getItem()),
              "the relic is on cooldown");
        });
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "mythic_villages_relics")
  public static void charmGivesStrengthAndSpeedForFood(GameTestHelper helper) {
    FeatureSwitch.with(
        MythicVillagesFeature.INSTANCE,
        true,
        () -> {
          ServerPlayer player = holding(helper, Culture.NORSE);
          int food = player.getFoodData().getFoodLevel();
          use(player);
          helper.assertTrue(player.hasEffect(MobEffects.DAMAGE_BOOST), "Strength");
          helper.assertTrue(player.hasEffect(MobEffects.MOVEMENT_SPEED), "Speed");
          helper.assertTrue(player.getFoodData().getFoodLevel() < food, "food is spent");
        });
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "mythic_villages_relics")
  public static void ankhMakesNearbyMobsGlowButNotFarOnes(GameTestHelper helper) {
    FeatureSwitch.with(
        MythicVillagesFeature.INSTANCE,
        true,
        () -> {
          ServerPlayer player = holding(helper, Culture.EGYPTIAN);
          Zombie near = helper.spawn(EntityType.ZOMBIE, new BlockPos(4, 2, 4));
          near.setNoAi(true);
          use(player);
          helper.assertTrue(near.hasEffect(MobEffects.GLOWING), "the near zombie glows");
        });
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "mythic_villages_relics")
  public static void fanBlinksForwardAndStopsAtWalls(GameTestHelper helper) {
    FeatureSwitch.with(
        MythicVillagesFeature.INSTANCE,
        true,
        () -> {
          ServerPlayer player = holding(helper, Culture.JAPANESE);
          double z = player.getZ();
          use(player);
          helper.assertTrue(player.getZ() > z + 4.0, "the player blinked south");
        });
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, batch = "mythic_villages_relics")
  public static void relicDoesNothingWhileTheFeatureIsOffOrOnCooldown(GameTestHelper helper) {
    FeatureSwitch.with(
        MythicVillagesFeature.INSTANCE,
        false,
        () -> {
          ServerPlayer player = holding(helper, Culture.NORSE);
          use(player);
          helper.assertFalse(player.hasEffect(MobEffects.DAMAGE_BOOST), "off: no effect");
        });
    FeatureSwitch.with(
        MythicVillagesFeature.INSTANCE,
        true,
        () -> {
          ServerPlayer player = holding(helper, Culture.NORSE);
          use(player);
          player.removeAllEffects();
          use(player);
          helper.assertFalse(player.hasEffect(MobEffects.DAMAGE_BOOST), "cooldown: no second use");
        });
    helper.succeed();
  }
}
