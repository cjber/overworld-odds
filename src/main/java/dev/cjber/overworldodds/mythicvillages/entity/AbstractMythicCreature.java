package dev.cjber.overworldodds.mythicvillages.entity;

import dev.cjber.overworldodds.compat.Compat;
import dev.cjber.overworldodds.mythicvillages.MythicVillagesFeature;
import dev.cjber.overworldodds.mythicvillages.culture.Culture;
import dev.cjber.overworldodds.mythicvillages.registry.ModItems;
import net.minecraft.core.BlockPos;
//? if >=1.21.11 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?} else {
/*import net.minecraft.nbt.CompoundTag;
*///?}
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Shared behaviour for the four culture guardians: hostile village protectors that stay near the
 * place they were spawned and show a boss bar to players close by.
 */
public abstract class AbstractMythicCreature extends Monster {
  /** Players this close to a guardian see its boss bar. */
  public static final double BOSS_BAR_RANGE = 32.0;

  private static final String HOME_KEY = "Home";

  private final ServerBossEvent bossBar;
  private BlockPos home;

  protected AbstractMythicCreature(
      EntityType<? extends AbstractMythicCreature> entityType, Level level) {
    super(entityType, level);
//? if >=26.4.1 {
/*    this.bossBar =
        new ServerBossEvent(
            java.util.UUID.randomUUID(),
            Component.empty(),
            BossEvent.BossBarColor.WHITE,
            BossEvent.BossBarOverlay.PROGRESS);
*///?} else {
    this.bossBar =
        new ServerBossEvent(
            Component.empty(), BossEvent.BossBarColor.WHITE, BossEvent.BossBarOverlay.PROGRESS);
//?}
  }

  public abstract Culture culture();

  public ServerBossEvent bossBar() {
    return bossBar;
  }

  /** The point the guardian protects; null until it first ticks. */
  public BlockPos home() {
    return home;
  }

  @Override
  protected void registerGoals() {
    this.goalSelector.addGoal(0, new FloatGoal(this));
    this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
    this.goalSelector.addGoal(4, new MoveTowardsRestrictionGoal(this, 1.0));
    this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
    this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0f));
    this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    // A player who leaves the guardian's ground is no longer a target.
    this.targetSelector.addGoal(
        1,
        new NearestAttackableTargetGoal<>(
            this,
            Player.class,
            10,
            true,
            false,
//? if >=1.21.11 {
            (player, level) -> isWithinHome(player.blockPosition())));
//?} else {
/*            player -> isWithinHome(player.blockPosition())));
*///?}
  }

  @Override
  public void aiStep() {
    super.aiStep();
    if (this.level() instanceof ServerLevel level && this.isAlive()) {
      if (home == null) {
        home = this.blockPosition();
      }
      if (!this.hasHome()) {
        this.setHomeTo(home, MythicVillagesFeature.settings().guardianLeashRadius());
      }
      updateBossBar(level);
    }
  }

  private void updateBossBar(ServerLevel level) {
    boolean enabled = MythicVillagesFeature.settings().guardianBossBar();
    bossBar.setVisible(enabled);
    bossBar.setName(this.getDisplayName());
    bossBar.setColor(bossBarColor());
    bossBar.setProgress(Math.max(0.0f, Math.min(1.0f, this.getHealth() / this.getMaxHealth())));
    if (this.tickCount % 10 != 0) {
      return;
    }
    for (ServerPlayer player : level.players()) {
      boolean near = player.distanceToSqr(this) <= BOSS_BAR_RANGE * BOSS_BAR_RANGE;
      if (near && !bossBar.getPlayers().contains(player)) {
        bossBar.addPlayer(player);
      } else if (!near && bossBar.getPlayers().contains(player)) {
        bossBar.removePlayer(player);
      }
    }
  }

  private BossEvent.BossBarColor bossBarColor() {
    return switch (culture()) {
      case HELLENIC -> BossEvent.BossBarColor.BLUE;
      case NORSE -> BossEvent.BossBarColor.WHITE;
      case EGYPTIAN -> BossEvent.BossBarColor.YELLOW;
      case JAPANESE -> BossEvent.BossBarColor.RED;
    };
  }

  /** Covers a player who changes dimension, or goes so far that the guardian stops ticking. */
  @Override
  public void stopSeenByPlayer(ServerPlayer player) {
    super.stopSeenByPlayer(player);
    bossBar.removePlayer(player);
  }

  @Override
  public void remove(RemovalReason reason) {
    bossBar.removeAllPlayers();
    super.remove(reason);
  }

//? if >=1.21.11 {
  @Override
  public void addAdditionalSaveData(ValueOutput output) {
    super.addAdditionalSaveData(output);
    if (home != null) {
      output.putIntArray(HOME_KEY, new int[] {home.getX(), home.getY(), home.getZ()});
    }
  }

  @Override
  public void readAdditionalSaveData(ValueInput input) {
    super.readAdditionalSaveData(input);
    input
        .getIntArray(HOME_KEY)
        .filter(saved -> saved.length == 3)
        .ifPresent(saved -> home = new BlockPos(saved[0], saved[1], saved[2]));
  }
//?} else {
/*  @Override
  public void addAdditionalSaveData(CompoundTag tag) {
    super.addAdditionalSaveData(tag);
    if (home != null) {
      tag.putIntArray(HOME_KEY, new int[] {home.getX(), home.getY(), home.getZ()});
    }
  }

  @Override
  public void readAdditionalSaveData(CompoundTag tag) {
    super.readAdditionalSaveData(tag);
    int[] saved = tag.getIntArray(HOME_KEY);
    if (saved.length == 3) {
      home = new BlockPos(saved[0], saved[1], saved[2]);
    }
  }
*///?}

  @Override
//? if >=1.21 {
  protected void dropCustomDeathLoot(
      ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
    super.dropCustomDeathLoot(level, damageSource, recentlyHit);
//?} else {
/*  protected void dropCustomDeathLoot(DamageSource damageSource, int looting, boolean recentlyHit) {
    super.dropCustomDeathLoot(damageSource, looting, recentlyHit);
*///?}
    ServerLevel serverLevel = (ServerLevel) this.level();
    Culture culture = culture();
    Compat.dropAtLocation(serverLevel, this, new ItemStack(ModItems.trophy(culture)));
    if (this.random.nextFloat() < MythicVillagesFeature.settings().coinDropChance()) {
      Compat.dropAtLocation(
          serverLevel, this, new ItemStack(ModItems.currency(culture), 1 + this.random.nextInt(3)));
    }
  }

  @Override
  public boolean removeWhenFarAway(double distanceToClosestPlayer) {
    return false;
  }
}
