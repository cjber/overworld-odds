package dev.cjber.overworldodds.zombiegolems.entity;

import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.compat.InteractionCompat;
import dev.cjber.overworldodds.zombiegolems.ZombieGolemsFeature;
import dev.cjber.overworldodds.zombiegolems.ZombieGolemsSettings;
import dev.cjber.overworldodds.zombiegolems.registry.ModTags;
import net.minecraft.core.particles.ParticleTypes;
//? if >=1.21.11 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?} else {
/*import net.minecraft.nbt.CompoundTag;
*///?}
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.GolemRandomStrollInVillageGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;

public class ZombieGolemEntity extends IronGolem implements Enemy {
  private static final String CURE_TICKS_KEY = "CureTicks";
//? if >=1.21 {
  private static final ResourceKey<LootTable> LOOT_TABLE =
      ResourceKey.create(
          net.minecraft.core.registries.Registries.LOOT_TABLE,
          OverworldOdds.id("zombie_golems/entities/zombie_golem"));
//?} else {
/*  private static final net.minecraft.resources.Identifier LOOT_TABLE =
      OverworldOdds.id("zombie_golems/entities/zombie_golem");
*///?}

  private int cureTicks;

  public ZombieGolemEntity(EntityType<? extends IronGolem> entityType, Level level) {
    super(entityType, level);
  }
//? if >=1.21 {

//?} else {
/*
  @Override
  public float maxUpStep() {
    return 1.0f;
  }
*///?}

  public static AttributeSupplier.Builder createZombieGolemAttributes() {
    ZombieGolemsSettings settings = ZombieGolemsFeature.INSTANCE.config();
    return Mob.createMobAttributes()
        .add(Attributes.MAX_HEALTH, settings.golemMaxHealth)
        .add(Attributes.MOVEMENT_SPEED, settings.golemMovementSpeed)
        .add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
//? if >=1.21 {
        .add(Attributes.ATTACK_DAMAGE, settings.golemAttackDamage)
        .add(Attributes.STEP_HEIGHT, 1.0);
//?} else {
/*        .add(Attributes.ATTACK_DAMAGE, settings.golemAttackDamage);
*///?}
  }

  @Override
  protected void registerGoals() {
    this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0, true));
    this.goalSelector.addGoal(2, new MoveTowardsTargetGoal(this, 0.9, 32.0F));
    this.goalSelector.addGoal(4, new GolemRandomStrollInVillageGoal(this, 0.6));
    this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
    this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Villager.class, true));
    this.targetSelector.addGoal(
        2,
        new NearestAttackableTargetGoal<>(
            this,
            IronGolem.class,
            10,
            true,
            false,
//? if >=1.21.11 {
            (entity, level) -> entity != this && !(entity instanceof ZombieGolemEntity)));
//?} else {
/*            entity -> entity != this && !(entity instanceof ZombieGolemEntity)));
*///?}
  }

  @Override
  protected SoundEvent getHurtSound(DamageSource source) {
    return SoundEvents.ZOMBIE_VILLAGER_HURT;
  }

  @Override
  protected SoundEvent getDeathSound() {
    return SoundEvents.ZOMBIE_VILLAGER_DEATH;
  }

//? if >=1.21.11 {
  @Override
  protected void dropFromLootTable(ServerLevel level, DamageSource source, boolean playerKilled) {
    this.dropFromLootTable(level, source, playerKilled, LOOT_TABLE);
  }
//?} else if >=1.21 {
/*  @Override
  public ResourceKey<LootTable> getDefaultLootTable() {
    return LOOT_TABLE;
  }
*///?} else {
/*  @Override
  public net.minecraft.resources.Identifier getDefaultLootTable() {
    return LOOT_TABLE;
  }
*///?}

  public boolean isCuring() {
    return cureTicks > 0;
  }

  /** Starts the cure: the golem calms down and turns back into an Iron Golem after the delay. */
  public void startCuring(int ticks) {
    cureTicks = Math.max(1, ticks);
    stopBeingAngry();
    removeEffect(MobEffects.WEAKNESS);
    addEffect(new MobEffectInstance(MobEffects.STRENGTH, cureTicks, 0));
    level()
        .playSound(
            null,
            blockPosition(),
            SoundEvents.ZOMBIE_VILLAGER_CURE,
            SoundSource.HOSTILE,
            1.0F,
            1.0F);
  }

  @Override
  public boolean canAttack(LivingEntity target) {
    return !isCuring()
        && level().getDifficulty() != Difficulty.PEACEFUL
        && super.canAttack(target);
  }
//? if <26.4.1 {

  /** An Iron Golem targets a monster it bumps into without asking canAttack; 26.4.1 asks here. */
  @Override
  public LivingEntity getTarget() {
    LivingEntity target = super.getTarget();
    return target != null && canAttack(target) ? target : null;
  }
//?}

  @Override
  public void tick() {
    super.tick();
    if (isCuring() && level() instanceof ServerLevel level && isAlive() && --cureTicks == 0) {
      finishCuring(level);
    }
  }

  private void finishCuring(ServerLevel level) {
    IronGolem cured =
        dev.cjber.overworldodds.compat.Compat.convert(this, EntityType.IRON_GOLEM, true);
    if (cured == null) {
      return;
    }
    cured.removeEffect(MobEffects.STRENGTH);
    level.playSound(
        null,
        cured.blockPosition(),
        SoundEvents.ZOMBIE_VILLAGER_CURE,
        SoundSource.NEUTRAL,
        1.0F,
        1.0F);
    level.sendParticles(
        ParticleTypes.HAPPY_VILLAGER,
        cured.getX(),
        cured.getY() + 1.5,
        cured.getZ(),
        20,
        0.6,
        0.9,
        0.6,
        0.0);
  }

//? if >=1.21.11 {
  @Override
  public void addAdditionalSaveData(ValueOutput output) {
    super.addAdditionalSaveData(output);
    output.putInt(CURE_TICKS_KEY, cureTicks);
  }

  @Override
  public void readAdditionalSaveData(ValueInput input) {
    super.readAdditionalSaveData(input);
    cureTicks = input.getIntOr(CURE_TICKS_KEY, 0);
    if (isCuring()) {
      stopBeingAngry();
    }
  }
//?} else {
/*  @Override
  public void addAdditionalSaveData(CompoundTag tag) {
    super.addAdditionalSaveData(tag);
    tag.putInt(CURE_TICKS_KEY, cureTicks);
  }

  @Override
  public void readAdditionalSaveData(CompoundTag tag) {
    super.readAdditionalSaveData(tag);
    cureTicks = tag.getInt(CURE_TICKS_KEY);
    if (isCuring()) {
      stopBeingAngry();
    }
  }
*///?}

  @Override
  protected InteractionResult mobInteract(Player player, InteractionHand hand) {
    ItemStack stack = player.getItemInHand(hand);
    if (isCuring() || !hasEffect(MobEffects.WEAKNESS) || !stack.is(ModTags.GOLEM_CURES)) {
      return InteractionResult.PASS;
    }
    if (!level().isClientSide()) {
//? if >=1.21 {
      stack.consume(1, player);
//?} else {
/*      if (!player.getAbilities().instabuild) stack.shrink(1);
*///?}
      startCuring(ZombieGolemsFeature.INSTANCE.config().cureTicks);
    }
    return InteractionCompat.sidedSuccess(level().isClientSide());
  }
}
