package dev.cjber.overworldodds.gametest.mythicvillages;

import dev.cjber.overworldodds.gametest.FeatureSwitch;
import dev.cjber.overworldodds.gametest.TestCompat;
import dev.cjber.overworldodds.mythicvillages.MythicVillagesFeature;
import dev.cjber.overworldodds.mythicvillages.culture.Culture;
import dev.cjber.overworldodds.mythicvillages.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Each guardian relic does what the README says, then waits out its cooldown. */
public final class RelicGameTest {
  public RelicGameTest() {}

  @SuppressWarnings("removal")
  private static ServerPlayer holding(GameTestHelper helper, Culture culture) {
    ServerPlayer player = TestCompat.mockServerPlayer(helper);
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
          helper.assertTrue(TestCompat.onCooldown(player), "the relic is on cooldown");
        });
    helper.succeed();
  }

  public static void charmGivesStrengthAndSpeedForFood(GameTestHelper helper) {
    FeatureSwitch.with(
        MythicVillagesFeature.INSTANCE,
        true,
        () -> {
          ServerPlayer player = holding(helper, Culture.NORSE);
          int food = player.getFoodData().getFoodLevel();
          use(player);
          helper.assertTrue(player.hasEffect(MobEffects.STRENGTH), "Strength");
          helper.assertTrue(player.hasEffect(MobEffects.SPEED), "Speed");
          helper.assertTrue(player.getFoodData().getFoodLevel() < food, "food is spent");
        });
    helper.succeed();
  }

  public static void ankhMakesNearbyMobsGlow(GameTestHelper helper) {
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

  public static void fanBlinksForward(GameTestHelper helper) {
    FeatureSwitch.with(
        MythicVillagesFeature.INSTANCE,
        true,
        () -> {
          ServerPlayer player = holding(helper, Culture.JAPANESE);
          // Start above the test enclosure so its barrier does not shorten the blink.
          player.setPos(helper.absoluteVec(new Vec3(2.5, 16.0, 2.5)));
          double z = player.getZ();
          use(player);
          double distance = player.getZ() - z;
          helper.assertTrue(distance == 8.0, "expected eight blocks south, travelled " + distance);
        });
    helper.succeed();
  }

  public static void relicDoesNothingWhileTheFeatureIsOffOrOnCooldown(GameTestHelper helper) {
    FeatureSwitch.with(
        MythicVillagesFeature.INSTANCE,
        false,
        () -> {
          ServerPlayer player = holding(helper, Culture.NORSE);
          use(player);
          helper.assertFalse(player.hasEffect(MobEffects.STRENGTH), "off: no effect");
        });
    FeatureSwitch.with(
        MythicVillagesFeature.INSTANCE,
        true,
        () -> {
          ServerPlayer player = holding(helper, Culture.NORSE);
          use(player);
          player.removeAllEffects();
          use(player);
          helper.assertFalse(player.hasEffect(MobEffects.STRENGTH), "cooldown: no second use");
        });
    helper.succeed();
  }
}
