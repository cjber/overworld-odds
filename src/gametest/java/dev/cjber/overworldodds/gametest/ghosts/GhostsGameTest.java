package dev.cjber.overworldodds.gametest.ghosts;

import dev.cjber.overworldodds.compat.Compat;
import dev.cjber.overworldodds.gametest.FeatureSwitch;
import dev.cjber.overworldodds.gametest.TestCompat;
import dev.cjber.overworldodds.ghosts.PhaseGhostFeature;
import dev.cjber.overworldodds.ghosts.entity.GhostEmotion;
import dev.cjber.overworldodds.ghosts.entity.ModEntities;
import dev.cjber.overworldodds.ghosts.entity.PhaseGhost;
import dev.cjber.overworldodds.ghosts.item.ModItems;
import dev.cjber.overworldodds.ghosts.mischief.Mischief;
import dev.cjber.overworldodds.ghosts.mischief.MischiefTags;
import java.util.List;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

public final class GhostsGameTest {

  public void ghostPhasesThroughBlocks(GameTestHelper helper) {
    helper.setBlock(2, 2, 3, Blocks.STONE);
    helper.setBlock(2, 3, 3, Blocks.STONE);
    helper.setBlock(2, 4, 3, Blocks.STONE);
    PhaseGhost ghost = helper.spawn(ModEntities.GHOST, 1.5F, 2.0F, 3.5F);
    double startX = ghost.getX();
    ghost.move(MoverType.SELF, new Vec3(3.0, 0.0, 0.0));
    helper.assertTrue(
        ghost.getX() > startX + 2.9,
        "Ghost should move straight through a stone wall, moved " + (ghost.getX() - startX));
    helper.assertTrue(!ghost.isInWall(), "Ghost inside blocks should not count as in a wall");
    helper.assertBlockPresent(Blocks.STONE, 2, 3, 3);
    helper.succeed();
  }

  public void ghostMoodsAndTreats(GameTestHelper helper) {
    PhaseGhost ghost = helper.spawn(ModEntities.GHOST, 2.0F, 2.0F, 2.0F);
    helper.assertTrue(ghost.getEmotion() == GhostEmotion.CURIOUS, "Ghost should start Curious");

    Player player = TestCompat.mockPlayer(helper);
    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLOW_BERRIES, 2));
    InteractionResult result = TestCompat.interact(ghost, player, InteractionHand.MAIN_HAND);
    helper.assertTrue(result.consumesAction(), "Feeding the Ghost should interact");
    helper.assertTrue(
        ghost.getEmotion() == GhostEmotion.PLAYFUL, "A treat should make the Ghost Playful");
    helper.assertTrue(player.getMainHandItem().getCount() == 1, "Feeding should use one treat");

    float healthBefore = ghost.getHealth();
    helper.assertTrue(
        !Compat.hurt(helper.getLevel(), ghost, helper.getLevel().damageSources().drown(), 4.0F),
        "Drowning should not hurt the Ghost");
    helper.assertTrue(
        !Compat.hurt(helper.getLevel(), ghost, helper.getLevel().damageSources().generic(), 4.0F),
        "Environmental damage should not hurt the Ghost");
    helper.assertTrue(
        !Compat.hurt(helper.getLevel(), ghost, helper.getLevel().damageSources().onFire(), 4.0F),
        "Fire should not hurt the Ghost");
    helper.assertTrue(
        !Compat.hurt(helper.getLevel(), ghost, helper.getLevel().damageSources().freeze(), 4.0F),
        "Freezing should not hurt the Ghost");
    helper.assertTrue(
        !Compat.hurt(helper.getLevel(), ghost, helper.getLevel().damageSources().lava(), 4.0F),
        "Lava should not hurt the Ghost");
    helper.assertTrue(
        ghost.getHealth() == healthBefore, "Environment should leave the Ghost at full health");
    helper.assertTrue(
        ghost.getEmotion() == GhostEmotion.PLAYFUL,
        "Environmental damage should not make the Ghost Grumpy");
    helper.assertTrue(
        Compat.hurt(
            helper.getLevel(), ghost, helper.getLevel().damageSources().playerAttack(player), 1.0F),
        "A player hit should hurt the Ghost");
    helper.assertTrue(
        ghost.getEmotion() == GhostEmotion.GRUMPY, "A player hit should make the Ghost Grumpy");

    CompoundTag tag = TestCompat.saveWithoutId(ghost, helper.getLevel());
    helper.assertTrue(
        "grumpy".equals(TestCompat.string(tag, "Emotion")), "Saved emotion should be grumpy");
    PhaseGhost copy = helper.spawn(ModEntities.GHOST, 4.0F, 2.0F, 4.0F);
    TestCompat.loadWithoutId(copy, tag, helper.getLevel());
    helper.assertTrue(
        copy.getEmotion() == GhostEmotion.GRUMPY, "Loaded emotion should match the saved one");

    ghost.setEmotion(GhostEmotion.SHY, 200);
    helper.assertTrue(ghost.getEmotion() == GhostEmotion.SHY, "Ghost should be able to become Shy");
    helper.assertTrue(PhaseGhost.isTreat(new ItemStack(Items.COOKIE)), "Cookies should be treats");
    helper.assertTrue(
        PhaseGhost.isTreat(new ItemStack(Items.SWEET_BERRIES)), "Sweet berries should be treats");
    helper.assertTrue(
        PhaseGhost.isTreat(new ItemStack(Items.AMETHYST_SHARD)), "Amethyst should be treats");
    helper.assertTrue(
        !PhaseGhost.isTreat(new ItemStack(Items.STONE)), "Stone should not be a treat");
    helper.succeed();
  }

  public void playfulGhostTogglesDoorAndRingsBell(GameTestHelper helper) {
    helper.setBlock(3, 2, 3, Blocks.OAK_DOOR);
    PhaseGhost ghost = helper.spawn(ModEntities.GHOST, 1.5F, 2.0F, 3.5F);
    ghost.setEmotion(GhostEmotion.PLAYFUL, 1000);
    BlockPos doorPos = new BlockPos(3, 2, 3);
    helper.assertTrue(
        !helper.getBlockState(doorPos).getValue(BlockStateProperties.OPEN), "Door starts closed");
    helper.assertTrue(ghost.tryMischief(helper.getLevel()), "Playful Ghost should find a prank");
    helper.assertTrue(
        helper.getBlockState(doorPos).getValue(BlockStateProperties.OPEN), "Door should open");
    helper.assertTrue(
        ghost.tryMischief(helper.getLevel()), "Playful Ghost should find another prank");
    helper.assertTrue(
        !helper.getBlockState(doorPos).getValue(BlockStateProperties.OPEN), "Door should close");

    helper.setBlock(3, 2, 3, Blocks.AIR);
    helper.setBlock(3, 3, 3, Blocks.BELL);
    helper.assertTrue(ghost.tryMischief(helper.getLevel()), "Playful Ghost should ring the bell");
    helper.assertBlockPresent(Blocks.BELL, 3, 3, 3);
    helper.succeed();
  }

  public void grumpyGhostExtinguishesCampfireAndClosesDoor(GameTestHelper helper) {
    BlockPos pos = new BlockPos(3, 2, 3);
    helper.setBlock(
        3, 2, 3, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, Boolean.TRUE));
    PhaseGhost ghost = helper.spawn(ModEntities.GHOST, 1.5F, 2.0F, 3.5F);
    ghost.setEmotion(GhostEmotion.GRUMPY, 1000);
    helper.assertTrue(ghost.tryMischief(helper.getLevel()), "Grumpy Ghost should find a prank");
    helper.assertTrue(
        !helper.getBlockState(pos).getValue(CampfireBlock.LIT), "Campfire should go out");

    helper.setBlock(3, 2, 3, Blocks.AIR);
    helper.setBlock(
        3,
        2,
        3,
        Blocks.OAK_DOOR.defaultBlockState().setValue(BlockStateProperties.OPEN, Boolean.TRUE));
    helper.assertTrue(
        ghost.tryMischief(helper.getLevel()), "Grumpy Ghost should find the open door");
    helper.assertTrue(
        !helper.getBlockState(pos).getValue(BlockStateProperties.OPEN), "Door should close");

    helper.setBlock(3, 2, 3, Blocks.AIR);
    helper.setBlock(
        3,
        2,
        3,
        Blocks.SOUL_CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, Boolean.TRUE));
    ghost.setEmotion(GhostEmotion.GRUMPY, 1000);
    helper.assertTrue(ghost.tryMischief(helper.getLevel()), "Grumpy Ghost should snuff soul fire");
    helper.assertTrue(
        !helper.getBlockState(pos).getValue(CampfireBlock.LIT), "Soul campfire should go out");

    helper.setBlock(3, 2, 3, Blocks.AIR);
    helper.setBlock(
        3,
        2,
        3,
        Blocks.CANDLE_CAKE.defaultBlockState().setValue(BlockStateProperties.LIT, Boolean.TRUE));
    ghost.setEmotion(GhostEmotion.GRUMPY, 1000);
    helper.assertTrue(
        ghost.tryMischief(helper.getLevel()), "Grumpy Ghost should snuff the candle cake");
    helper.assertTrue(
        !helper.getBlockState(pos).getValue(BlockStateProperties.LIT), "Candle cake should go out");
    helper.succeed();
  }

  public void playfulGhostFlipsLeverAndHonoursRadius(GameTestHelper helper) {
    BlockPos leverPos = new BlockPos(3, 2, 3);
    helper.setBlock(3, 2, 3, Blocks.LEVER);
    PhaseGhost ghost = helper.spawn(ModEntities.GHOST, 1.5F, 2.0F, 3.5F);
    ghost.setEmotion(GhostEmotion.PLAYFUL, 1000);
    helper.assertTrue(
        !helper.getBlockState(leverPos).getValue(BlockStateProperties.POWERED), "Lever starts off");
    helper.assertTrue(ghost.tryMischief(helper.getLevel()), "Playful Ghost should flip the lever");
    helper.assertTrue(
        helper.getBlockState(leverPos).getValue(BlockStateProperties.POWERED),
        "Lever should flip on");
    helper.assertBlockPresent(Blocks.LEVER, 3, 2, 3);

    helper.setBlock(3, 2, 3, Blocks.AIR);
    helper.setBlock(6, 2, 3, Blocks.LEVER);
    BlockPos worldCenter = helper.absolutePos(new BlockPos(3, 2, 3));
    helper.assertTrue(
        !Mischief.playful(helper.getLevel(), worldCenter, RandomSource.create(1L), 2),
        "A lever outside the prank radius should be ignored");
    helper.assertTrue(
        Mischief.playful(helper.getLevel(), worldCenter, RandomSource.create(1L), 3),
        "A lever inside the prank radius should be toggled");
    helper.succeed();
  }

  public void shyGhostHidesInsideWall(GameTestHelper helper) {
    for (int y = 1; y <= 4; y++) {
      for (int z = 1; z <= 6; z++) {
        helper.setBlock(3, y, z, Blocks.STONE);
      }
    }
    helper.setBlock(0, 1, 3, Blocks.STONE);
    helper.spawnWithNoFreeWill(EntityType.VILLAGER, 0.5F, 2.0F, 3.5F);
    PhaseGhost ghost = helper.spawn(ModEntities.GHOST, 1.5F, 2.0F, 3.5F);
    ghost.setEmotion(GhostEmotion.SHY, 2000);
    helper.runAfterDelay(
        100,
        () -> {
          BlockPos pos = ghost.blockPosition();
          helper.assertTrue(
              Compat.solidRender(helper.getLevel().getBlockState(pos), helper.getLevel(), pos),
              "Shy Ghost should hide inside a solid block, ended at " + pos);
          helper.succeed();
        });
  }

  public void curiousGhostFollowsThroughWall(GameTestHelper helper) {
    for (int y = 1; y <= 4; y++) {
      for (int z = 0; z <= 7; z++) {
        helper.setBlock(2, y, z, Blocks.STONE);
      }
    }
    helper.setBlock(7, 1, 3, Blocks.STONE);
    // Put the villager near the far edge of the test area so the approach crosses the wall.
    helper.spawnWithNoFreeWill(EntityType.VILLAGER, 7.5F, 2.0F, 3.5F);
    PhaseGhost ghost = helper.spawn(ModEntities.GHOST, 1.5F, 2.0F, 3.5F);
    ghost.setEmotion(GhostEmotion.CURIOUS, 2000);
    int wallExitX = helper.absolutePos(new BlockPos(3, 2, 3)).getX();
    // Passing the wall at any point within the timeout proves it followed through the stone.
    helper.succeedWhen(() -> {
      helper.assertTrue(
          ghost.getX() >= wallExitX,
          "Curious Ghost should follow through the wall, x="
              + ghost.getX()
              + " want >= "
              + wallExitX);
      helper.assertBlockPresent(Blocks.STONE, 2, 2, 3);
    });
  }

  public void pranksCoverWoodenBlocksOnly(GameTestHelper helper) {
    BlockPos pos = new BlockPos(2, 2, 3);
    helper.setBlock(2, 2, 3, Blocks.OAK_TRAPDOOR);
    PhaseGhost ghost = helper.spawn(ModEntities.GHOST, 1.5F, 2.0F, 3.5F);
    ghost.setEmotion(GhostEmotion.PLAYFUL, 2000);
    helper.assertTrue(
        ghost.tryMischief(helper.getLevel()), "Playful Ghost should toggle the trapdoor");
    helper.assertTrue(
        helper.getBlockState(pos).getValue(BlockStateProperties.OPEN), "Trapdoor should open");

    helper.setBlock(2, 2, 3, Blocks.OAK_FENCE_GATE);
    helper.assertTrue(
        ghost.tryMischief(helper.getLevel()), "Playful Ghost should toggle the fence gate");
    helper.assertTrue(
        helper.getBlockState(pos).getValue(BlockStateProperties.OPEN), "Fence gate should open");

    helper.setBlock(2, 2, 3, Blocks.AIR);
    helper.setBlock(3, 2, 3, Blocks.IRON_DOOR);
    helper.assertTrue(
        !ghost.tryMischief(helper.getLevel()), "Playful Ghost should ignore iron doors");
    helper.assertTrue(
        !helper.getBlockState(new BlockPos(3, 2, 3)).getValue(BlockStateProperties.OPEN),
        "Iron door should stay closed");
    helper.setBlock(3, 2, 3, Blocks.AIR);

    helper.setBlock(
        2, 2, 3, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.LIT, Boolean.TRUE));
    ghost.setEmotion(GhostEmotion.GRUMPY, 2000);
    helper.assertTrue(ghost.tryMischief(helper.getLevel()), "Grumpy Ghost should snuff the candle");
    helper.assertTrue(!helper.getBlockState(pos).getValue(CandleBlock.LIT), "Candle should go out");

    helper.setBlock(2, 2, 3, Blocks.AIR);
    helper.setBlock(
        2,
        2,
        3,
        Blocks.OAK_TRAPDOOR.defaultBlockState().setValue(BlockStateProperties.OPEN, Boolean.TRUE));
    helper.assertTrue(
        ghost.tryMischief(helper.getLevel()), "Grumpy Ghost should close the open trapdoor");
    helper.assertTrue(
        !helper.getBlockState(pos).getValue(BlockStateProperties.OPEN), "Trapdoor should close");

    helper.setBlock(2, 2, 3, Blocks.AIR);
    helper.setBlock(
        2,
        2,
        3,
        Blocks.OAK_FENCE_GATE
            .defaultBlockState()
            .setValue(BlockStateProperties.OPEN, Boolean.TRUE));
    helper.assertTrue(
        ghost.tryMischief(helper.getLevel()), "Grumpy Ghost should close the open fence gate");
    helper.assertTrue(
        !helper.getBlockState(pos).getValue(BlockStateProperties.OPEN), "Fence gate should close");
    helper.succeed();
  }

  public void ghostDropsPhantomMembrane(GameTestHelper helper) {
    PhaseGhost ghost = helper.spawn(ModEntities.GHOST, 3.0F, 2.0F, 3.0F);
    helper.assertTrue(
        Compat.hurt(
            helper.getLevel(), ghost, helper.getLevel().damageSources().genericKill(), 100.0F),
        "The kill command damage should hurt the Ghost");
    helper.assertTrue(!ghost.isAlive(), "Ghost should die from a lethal hit");
    List<ItemEntity> drops =
        helper
            .getLevel()
            .getEntitiesOfClass(
                ItemEntity.class,
                ghost.getBoundingBox().inflate(2.0),
                item -> item.getItem().is(Items.PHANTOM_MEMBRANE));
    helper.assertTrue(!drops.isEmpty(), "Ghost should drop a phantom membrane");
    helper.succeed();
  }

  public void advancementsAreLoaded(GameTestHelper helper) {
    MinecraftServer server = helper.getLevel().getServer();
    List<String> ids = TestCompat.advancementIds(server);
    helper.assertTrue(
        ids.contains("overworldodds:ghosts/befriend_ghost"), "Befriending advancement loads");
    helper.assertTrue(
        ids.contains("overworldodds:ghosts/ruffled_ghost"), "Ruffled advancement loads");
    helper.succeed();
  }

  @SuppressWarnings("removal")
  public void ghostBecomesShyWhenStaredAt(GameTestHelper helper) {
    PhaseGhost ghost = helper.spawnWithNoFreeWill(ModEntities.GHOST, 3.0F, 2.0F, 3.0F);
    ghost.setEmotion(GhostEmotion.CURIOUS, 2000);
    ServerPlayer player = TestCompat.mockServerPlayer(helper);
    Vec3 ghostPos = ghost.position();
    Compat.moveTo(player, ghostPos.x, ghostPos.y, ghostPos.z - 4.0, 0.0F, 0.0F);
    player.lookAt(EntityAnchorArgument.Anchor.EYES, ghost.getEyePosition());
    helper.runAfterDelay(
        30,
        () -> {
          helper.assertTrue(
              ghost.getEmotion() == GhostEmotion.SHY,
              "Staring should make the Ghost Shy, got " + ghost.getEmotion());
          helper.succeed();
        });
  }

  public void moodExpiresOnItsOwn(GameTestHelper helper) {
    PhaseGhost ghost = helper.spawnWithNoFreeWill(ModEntities.GHOST, 2.0F, 2.0F, 2.0F);
    ghost.setEmotion(GhostEmotion.PLAYFUL, 1);
    int delay = 5;
    helper.runAfterDelay(
        delay,
        () -> {
          // The new mood has already counted down for up to the delay's ticks.
          helper.assertTrue(
              ghost.getEmotionTicks() >= PhaseGhostFeature.settings().minMoodTicks - delay,
              "An expired mood should choose a new duration, got " + ghost.getEmotionTicks());
          helper.succeed();
        });
  }

  public void ghostNaturalSpawnRules(GameTestHelper helper) {
    for (int x = 2; x <= 4; x++) {
      for (int y = 2; y <= 4; y++) {
        for (int z = 2; z <= 4; z++) {
          if (x == 3 && y == 3 && z == 3) {
            continue;
          }
          helper.setBlock(x, y, z, Blocks.STONE);
        }
      }
    }
    PhaseGhost ghost = helper.spawn(ModEntities.GHOST, 3.0F, 3.0F, 3.0F);
    ServerLevel level = helper.getLevel();
    TestCompat.runCommand(
        level.getServer().createCommandSourceStack().withLevel(level), "weather clear");
    TestCompat.setDayTime(helper, 6000);
    helper.runAfterDelay(
        2,
        () -> {
          helper.assertTrue(
              TestCompat.checkSpawnRules(ghost, helper.getLevel(), true),
              "Spawn eggs should always spawn a Ghost");
          helper.assertTrue(
              !TestCompat.checkSpawnRules(ghost, helper.getLevel(), false),
              "Ghosts should not spawn naturally by day");
          TestCompat.setDayTime(helper, 18000);
          helper.runAfterDelay(
              5,
              () -> {
                helper.assertTrue(
                    TestCompat.isNight(helper.getLevel()), "Test time should be night");
                helper.assertTrue(
                    TestCompat.checkSpawnRules(ghost, helper.getLevel(), false),
                    "Ghosts should spawn naturally at night in the dark");
                FeatureSwitch.with(
                    PhaseGhostFeature.INSTANCE,
                    false,
                    () ->
                        helper.assertTrue(
                            !TestCompat.checkSpawnRules(ghost, helper.getLevel(), false),
                            "A switched-off feature should stop natural spawns"));
                helper.succeed();
              });
        });
  }

  public void switchedOffGhostsPlayNoPranksAndWarnOfNothing(GameTestHelper helper) {
    BlockPos pos = new BlockPos(3, 2, 3);
    helper.setBlock(pos, Blocks.OAK_TRAPDOOR);
    PhaseGhost ghost = helper.spawn(ModEntities.GHOST, 1.5F, 2.0F, 3.5F);
    ghost.setEmotion(GhostEmotion.PLAYFUL, 2000);
    ghost.befriend(TestCompat.mockPlayer(helper));
    Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, 5.0F, 2.0F, 5.0F);
    FeatureSwitch.with(
        PhaseGhostFeature.INSTANCE,
        false,
        () -> {
          helper.assertTrue(!ghost.tryMischief(helper.getLevel()), "No pranks while switched off");
          helper.assertTrue(
              !helper.getBlockState(pos).getValue(BlockStateProperties.OPEN),
              "The trapdoor should stay shut while switched off");
          helper.assertTrue(
              ghost.warnOfHostiles(helper.getLevel()) == 0, "No warnings while switched off");
          helper.assertTrue(!zombie.hasEffect(MobEffects.GLOWING), "No glow while switched off");
        });
    helper.assertTrue(ghost.tryMischief(helper.getLevel()), "Pranks resume once switched on");
    helper.assertTrue(ghost.warnOfHostiles(helper.getLevel()) >= 1, "Warnings resume too");
    helper.assertTrue(zombie.hasEffect(MobEffects.GLOWING), "The zombie should glow again");
    helper.succeed();
  }

  public void feedingTreatsBefriendsTheGhost(GameTestHelper helper) {
    PhaseGhost ghost = helper.spawn(ModEntities.GHOST, 2.0F, 2.0F, 2.0F);
    Player player = TestCompat.mockPlayer(helper);
    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COOKIE, 5));
    int needed = PhaseGhostFeature.settings().treatsToBefriend;
    for (int fed = 1; fed < needed; fed++) {
      TestCompat.interact(ghost, player, InteractionHand.MAIN_HAND);
      helper.assertTrue(!ghost.isBefriended(), "Ghost should not bond after " + fed + " treats");
      helper.assertTrue(ghost.getTreatsFed() == fed, "Treats fed should count up");
    }
    TestCompat.interact(ghost, player, InteractionHand.MAIN_HAND);
    helper.assertTrue(ghost.isBefriended(), "Ghost should bond after " + needed + " treats");
    helper.assertTrue(ghost.isPersistenceRequired(), "A friend should never despawn");

    CompoundTag tag = TestCompat.saveWithoutId(ghost, helper.getLevel());
    PhaseGhost copy = helper.spawn(ModEntities.GHOST, 4.0F, 2.0F, 4.0F);
    TestCompat.loadWithoutId(copy, tag, helper.getLevel());
    helper.assertTrue(copy.isBefriended(), "The bond should survive a save and reload");
    helper.assertTrue(copy.getTreatsFed() == needed, "The treat count should survive a reload");

    helper.assertTrue(
        !Compat.hurt(
            helper.getLevel(), ghost, helper.getLevel().damageSources().playerAttack(player), 2.0F),
        "A friend should not be hurt by its owner");
    Player stranger = TestCompat.mockPlayer(helper);
    helper.assertTrue(
        Compat.hurt(
            helper.getLevel(),
            ghost,
            helper.getLevel().damageSources().playerAttack(stranger),
            1.0F),
        "Other players can still hit a friend");
    helper.succeed();
  }

  @SuppressWarnings("removal")
  public void friendFollowsItsOwnerAcrossTheWorld(GameTestHelper helper) {
    PhaseGhost ghost = helper.spawnWithNoFreeWill(ModEntities.GHOST, 2.0F, 2.0F, 2.0F);
    ServerPlayer owner = TestCompat.mockServerPlayer(helper);
    owner.setPos(helper.absoluteVec(new Vec3(2.0, 2.0, 40.0)));
    ghost.befriend(owner);
    helper.assertTrue(
        ghost.findNearestTarget(16.0) == owner,
        "A friend should pick its owner as the target even beyond the usual range");
    for (int roll = 0; roll < 30; roll++) {
      ghost.chooseNextEmotion();
      helper.assertTrue(
          ghost.getEmotion() == GhostEmotion.PLAYFUL || ghost.getEmotion() == GhostEmotion.CURIOUS,
          "A friend should stay cheerful, got " + ghost.getEmotion());
    }
    helper.succeed();
  }

  public void friendWarnsOfHostileMobsOnly(GameTestHelper helper) {
    PhaseGhost wild = helper.spawn(ModEntities.GHOST, 2.0F, 2.0F, 2.0F);
    Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, 5.0F, 2.0F, 5.0F);
    var cow = helper.spawnWithNoFreeWill(EntityType.COW, 4.0F, 2.0F, 4.0F);
    helper.assertTrue(wild.warnOfHostiles(helper.getLevel()) == 0, "A wild Ghost never warns");
    helper.assertTrue(!zombie.hasEffect(MobEffects.GLOWING), "A wild Ghost should not light mobs");

    wild.befriend(TestCompat.mockPlayer(helper));
    helper.assertTrue(wild.warnOfHostiles(helper.getLevel()) >= 1, "A hostile is in range");
    helper.assertTrue(zombie.hasEffect(MobEffects.GLOWING), "The zombie should glow");
    helper.assertTrue(!cow.hasEffect(MobEffects.GLOWING), "Peaceful mobs should not glow");

    zombie.removeEffect(MobEffects.GLOWING);
    var far = helper.spawnWithNoFreeWill(EntityType.SKELETON, 2.0F, 2.0F, 2.0F);
    far.setPos(
        wild.getX() + PhaseGhostFeature.settings().warnRadius + 6.0, wild.getY(), wild.getZ());
    wild.warnOfHostiles(helper.getLevel());
    helper.assertTrue(!far.hasEffect(MobEffects.GLOWING), "A distant hostile should not glow");
    helper.succeed();
  }

  public void pranksRespectMobGriefingAndConfig(GameTestHelper helper) {
    BlockPos pos = new BlockPos(3, 2, 3);
    helper.setBlock(pos, Blocks.OAK_TRAPDOOR);
    PhaseGhost ghost = helper.spawn(ModEntities.GHOST, 1.5F, 2.0F, 3.5F);
    ghost.setEmotion(GhostEmotion.PLAYFUL, 2000);
    boolean before = TestCompat.mobGriefing(helper.getLevel());
    boolean configBefore = PhaseGhostFeature.settings().pranksEnabled;
    try {
      TestCompat.setMobGriefing(helper.getLevel(), false);
      helper.assertTrue(!ghost.tryMischief(helper.getLevel()), "No pranks with mobGriefing off");
      helper.assertTrue(
          !helper.getBlockState(pos).getValue(BlockStateProperties.OPEN),
          "The trapdoor should stay shut with mobGriefing off");
      TestCompat.setMobGriefing(helper.getLevel(), true);
      PhaseGhostFeature.settings().pranksEnabled = false;
      helper.assertTrue(!ghost.tryMischief(helper.getLevel()), "No pranks when config disables");
      PhaseGhostFeature.settings().pranksEnabled = true;
      helper.assertTrue(ghost.tryMischief(helper.getLevel()), "Pranks run once both allow it");
    } finally {
      TestCompat.setMobGriefing(helper.getLevel(), before);
      PhaseGhostFeature.settings().pranksEnabled = configBefore;
    }
    helper.succeed();
  }

  public void tagsDecideWhatGhostsTouch(GameTestHelper helper) {
    helper.assertTrue(
        Blocks.OAK_DOOR.defaultBlockState().is(MischiefTags.OPENABLES), "Wooden doors are in");
    helper.assertTrue(
        !Blocks.IRON_DOOR.defaultBlockState().is(MischiefTags.OPENABLES), "Iron doors are out");
    helper.assertTrue(
        Blocks.BIRCH_DOOR.defaultBlockState().is(MischiefTags.OFF_LIMITS),
        "The test datapack lists the birch door as off limits");

    helper.setBlock(2, 2, 3, Blocks.BIRCH_DOOR);
    PhaseGhost ghost = helper.spawn(ModEntities.GHOST, 1.5F, 2.0F, 3.5F);
    ghost.setEmotion(GhostEmotion.PLAYFUL, 2000);
    helper.assertTrue(
        !ghost.tryMischief(helper.getLevel()), "An off-limits door should be left alone");
    helper.assertTrue(
        !helper.getBlockState(new BlockPos(2, 2, 3)).getValue(BlockStateProperties.OPEN),
        "The off-limits door should stay closed");
    helper.setBlock(2, 2, 3, Blocks.OAK_DOOR);
    helper.assertTrue(ghost.tryMischief(helper.getLevel()), "An ordinary door is still fair game");

    var registry = helper.getLevel().registryAccess().lookupOrThrow(Registries.STRUCTURE);
    helper.assertTrue(
        TestCompat.tagSize(registry, MischiefTags.HAUNTED) == TestCompat.hauntedStructures(),
        "The haunted structure tag should list the vanilla haunted structures");
    helper.succeed();
  }

  public void playfulGhostPlaysNoteBlocksAndTurnsFramedItems(GameTestHelper helper) {
    BlockPos notePos = new BlockPos(3, 2, 3);
    helper.setBlock(notePos, Blocks.NOTE_BLOCK);
    PhaseGhost ghost = helper.spawn(ModEntities.GHOST, 1.5F, 2.0F, 3.5F);
    helper.assertTrue(
        Mischief.playful(
            helper.getLevel(),
            helper.absolutePos(new BlockPos(1, 2, 3)),
            RandomSource.create(1L),
            4),
        "A note block with open air above should be played");
    helper.assertTrue(
        helper.getBlockState(notePos).getBlock() instanceof NoteBlock
            && helper.getBlockState(notePos).getValue(NoteBlock.NOTE) == 0,
        "Playing a note block should not retune it");

    helper.setBlock(3, 3, 3, Blocks.STONE);
    helper.assertTrue(
        !helper.getBlockState(notePos).getValue(NoteBlock.INSTRUMENT).worksAboveNoteBlock(),
        "The covered note block is not a mob head instrument");
    helper.assertTrue(
        !Mischief.playful(
            helper.getLevel(),
            helper.absolutePos(new BlockPos(1, 2, 3)),
            RandomSource.create(1L),
            4),
        "A covered note block cannot sound, so it is not a prank");
    helper.setBlock(notePos, Blocks.AIR);
    helper.setBlock(3, 3, 3, Blocks.AIR);

    BlockPos wall = new BlockPos(3, 2, 3);
    helper.setBlock(wall, Blocks.STONE);
    ItemFrame frame =
        new ItemFrame(
            helper.getLevel(),
            helper.absolutePos(new BlockPos(2, 2, 3)),
            net.minecraft.core.Direction.WEST);
    helper.getLevel().addFreshEntity(frame);
    helper.assertTrue(
        !Mischief.playful(
            helper.getLevel(),
            helper.absolutePos(new BlockPos(1, 2, 3)),
            RandomSource.create(1L),
            4),
        "An empty frame is not a prank");
    frame.setItem(new ItemStack(Items.COMPASS));
    ghost.setEmotion(GhostEmotion.PLAYFUL, 2000);
    int turn = frame.getRotation();
    helper.assertTrue(ghost.tryMischief(helper.getLevel()), "A framed item should be turned");
    helper.assertTrue(
        frame.getRotation() == Math.floorMod(turn + 1, 8), "The framed item turns one step");
    helper.succeed();
  }

  @SuppressWarnings("deprecation")
  public void ghostEntityAndSpawnEggRegistered(GameTestHelper helper) {
    helper.assertTrue(
        "overworldodds:ghost"
            .equals(BuiltInRegistries.ENTITY_TYPE.getKey(ModEntities.GHOST).toString()),
        "Ghost entity should be registered");
    helper.assertTrue(
        ModItems.GHOST_SPAWN_EGG instanceof SpawnEggItem, "Spawn egg should be registered");
    helper.succeed();
  }
}
