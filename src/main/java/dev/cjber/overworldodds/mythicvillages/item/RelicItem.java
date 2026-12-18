package dev.cjber.overworldodds.mythicvillages.item;

import dev.cjber.overworldodds.mythicvillages.MythicVillagesFeature;
import dev.cjber.overworldodds.mythicvillages.culture.Culture;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** A guardian relic: one ability per culture, used with right-click and limited by a cooldown. */
public final class RelicItem extends Item {
  public static final double CHARGE_DISTANCE = 8.0;
  public static final double REVEAL_RADIUS = 24.0;
  public static final double BLINK_DISTANCE = 8.0;
  public static final int EFFECT_TICKS = 400;
  public static final int FURY_FOOD_COST = 4;
  public static final float CHARGE_DAMAGE = 6.0f;

  private final Culture culture;

  public RelicItem(Culture culture, Properties properties) {
    super(properties);
    this.culture = culture;
  }

  public Culture culture() {
    return culture;
  }

  @Override
  public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
    ItemStack stack = player.getItemInHand(hand);
    if (!MythicVillagesFeature.INSTANCE.enabled() || player.getCooldowns().isOnCooldown(this)) {
      return InteractionResultHolder.pass(stack);
    }
    if (level instanceof ServerLevel server) {
      boolean used =
          switch (culture) {
            case HELLENIC -> charge(server, player);
            case NORSE -> fury(player);
            case EGYPTIAN -> reveal(server, player);
            case JAPANESE -> blink(server, player);
          };
      if (!used) {
        return InteractionResultHolder.fail(stack);
      }
      player
          .getCooldowns()
          .addCooldown(this, MythicVillagesFeature.settings().relicCooldownTicks());
//? if >=1.21 {
      stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
//?} else {
/*      stack.hurtAndBreak(1, player, broken -> broken.broadcastBreakEvent(hand));
*///?}
    }
    return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
  }

  /** Dashes along the horizontal look direction, hurting and knocking back mobs on the way. */
  private static boolean charge(ServerLevel level, Player player) {
    Vec3 look = player.getLookAngle();
    Vec3 dir = new Vec3(look.x, 0.0, look.z);
    if (player.isPassenger() || dir.lengthSqr() < 1.0E-4) {
      return false;
    }
    dir = dir.normalize();
    Vec3 start = player.position();
    AABB path =
        player.getBoundingBox().expandTowards(dir.scale(CHARGE_DISTANCE)).inflate(1.0, 0.5, 1.0);
    DamageSource source = level.damageSources().playerAttack(player);
    for (LivingEntity target :
        level.getEntitiesOfClass(LivingEntity.class, path, e -> e != player && e.isAlive())) {
      target.hurt(source, CHARGE_DAMAGE);
      target.knockback(1.2, -dir.x, -dir.z);
    }
    player.setDeltaMovement(dir.x * 1.8, 0.25, dir.z * 1.8);
    player.hurtMarked = true;
    level.sendParticles(
        ParticleTypes.CLOUD, start.x, start.y + 0.2, start.z, 12, 0.4, 0.1, 0.4, 0.02);
    level.playSound(
        null, start.x, start.y, start.z, SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 0.6f, 1.2f);
    return true;
  }

  /** Strength and Speed for a while, paid for in food. */
  private static boolean fury(Player player) {
    player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, EFFECT_TICKS, 0));
    player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, EFFECT_TICKS, 0));
    player
        .getFoodData()
        .setFoodLevel(Math.max(0, player.getFoodData().getFoodLevel() - FURY_FOOD_COST));
    player
        .level()
        .playSound(
            null, player.blockPosition(), SoundEvents.WOLF_GROWL, SoundSource.PLAYERS, 1.0f, 0.7f);
    return true;
  }

  /** Makes every living thing around the player glow. */
  private static boolean reveal(ServerLevel level, Player player) {
    AABB area = player.getBoundingBox().inflate(REVEAL_RADIUS);
    for (LivingEntity target :
        level.getEntitiesOfClass(LivingEntity.class, area, e -> e != player && e.isAlive())) {
      if (target.distanceToSqr(player) <= REVEAL_RADIUS * REVEAL_RADIUS) {
        target.addEffect(new MobEffectInstance(MobEffects.GLOWING, EFFECT_TICKS, 0));
      }
    }
    level.sendParticles(
        ParticleTypes.ENCHANT,
        player.getX(),
        player.getEyeY(),
        player.getZ(),
        30,
        0.6,
        0.6,
        0.6,
        0.5);
    level.playSound(
        null,
        player.blockPosition(),
        SoundEvents.AMETHYST_BLOCK_RESONATE,
        SoundSource.PLAYERS,
        1.0f,
        0.8f);
    return true;
  }

  /** Teleports along the line of sight to the last free spot, up to the blink distance. */
  private static boolean blink(ServerLevel level, Player player) {
    if (player.isPassenger()) {
      return false;
    }
    Vec3 eye = player.getEyePosition();
    Vec3 look = player.getLookAngle();
    Vec3 end = eye.add(look.scale(BLINK_DISTANCE));
    var hit =
        level.clip(
            new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
    double reach =
        hit.getType() == HitResult.Type.MISS ? BLINK_DISTANCE : eye.distanceTo(hit.getLocation());
    for (double d = reach - 0.5; d >= 1.0; d -= 0.5) {
      Vec3 offset = look.scale(d);
      if (level.noCollision(player, player.getBoundingBox().move(offset))) {
        Vec3 from = player.position();
        level.sendParticles(
            ParticleTypes.FLAME, from.x, from.y + 1.0, from.z, 20, 0.3, 0.5, 0.3, 0.02);
        player.teleportTo(from.x + offset.x, from.y + offset.y, from.z + offset.z);
        level.sendParticles(
            ParticleTypes.FLAME,
            player.getX(),
            player.getY() + 1.0,
            player.getZ(),
            20,
            0.3,
            0.5,
            0.3,
            0.02);
        level.playSound(
            null,
            player.blockPosition(),
            SoundEvents.FOX_TELEPORT,
            SoundSource.PLAYERS,
            1.0f,
            1.0f);
        return true;
      }
    }
    return false;
  }

  @Override
  public void appendHoverText(
//? if >=1.21 {
      ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
//?} else {
/*      ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
*///?}
    tooltip.add(
        Component.translatable("item.overworldodds." + culture.relicItem() + ".tooltip")
            .withStyle(net.minecraft.ChatFormatting.GRAY));
  }
}
