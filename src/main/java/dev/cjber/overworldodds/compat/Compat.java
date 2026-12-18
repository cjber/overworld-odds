package dev.cjber.overworldodds.compat;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
//? if >=1.21.11 {
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.EntitySpawnReason;
//?}
//? if >=1.21 {
import java.util.Optional;
import net.minecraft.world.item.trading.ItemCost;
//?} else {
/*
*///?}

/** Version differences that more than one class meets. */
public final class Compat {
  private Compat() {}

  /** A trade that takes {@code count} of one item for {@code result}. */
  public static MerchantOffer offer(
      Item cost, int count, ItemStack result, int maxUses, int xp, float priceMultiplier) {
//? if >=1.21 {
    return new MerchantOffer(
        new ItemCost(cost, count), result, maxUses, xp, priceMultiplier);
//?} else {
/*    return new MerchantOffer(new ItemStack(cost, count), result, maxUses, xp, priceMultiplier);
*///?}
  }

  /** A trade that takes {@code count} of one item and one of another for {@code result}. */
  public static MerchantOffer offer(
      Item cost,
      int count,
      Item secondCost,
      ItemStack result,
      int maxUses,
      int xp,
      float priceMultiplier) {
//? if >=1.21 {
    return new MerchantOffer(
        new ItemCost(cost, count),
        Optional.of(new ItemCost(secondCost)),
        result,
        maxUses,
        xp,
        priceMultiplier);
//?} else {
/*    return new MerchantOffer(
        new ItemStack(cost, count),
        new ItemStack(secondCost),
        result,
        maxUses,
        xp,
        priceMultiplier);
*///?}
  }

  public static ClickEvent suggestCommand(String command) {
//? if >=1.21.11 {
    return new ClickEvent.SuggestCommand(command);
//?} else {
/*    return new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, command);
*///?}
  }

  public static HoverEvent showText(Component text) {
//? if >=1.21.11 {
    return new HoverEvent.ShowText(text);
//?} else {
/*    return new HoverEvent(HoverEvent.Action.SHOW_TEXT, text);
*///?}
  }

  public static <T extends Entity> T create(EntityType<T> type, ServerLevel level) {
//? if >=1.21.11 {
    return type.create(level, EntitySpawnReason.MOB_SUMMONED);
//?} else {
/*    return type.create(level);
*///?}
  }

  public static <T extends Mob> T convert(Mob source, EntityType<T> type, boolean keepEquipment) {
//? if >=1.21.11 {
    return source.convertTo(
        type,
        ConversionParams.single(source, keepEquipment, false),
        EntitySpawnReason.CONVERSION,
        after -> {});
//?} else {
/*    return source.convertTo(type, keepEquipment);
*///?}
  }

  public static void moveTo(
      Entity entity, double x, double y, double z, float yRot, float xRot) {
//? if >=1.21.11 {
    entity.snapTo(x, y, z, yRot, xRot);
//?} else {
/*    entity.moveTo(x, y, z, yRot, xRot);
*///?}
  }

  public static boolean solidRender(BlockState state, Level level, BlockPos pos) {
//? if >=1.21.11 {
    return state.isSolidRender();
//?} else {
/*    return state.isSolidRender(level, pos);
*///?}
  }

  public static void dropAtLocation(ServerLevel level, Entity entity, ItemStack stack) {
//? if >=1.21.11 {
    entity.spawnAtLocation(level, stack);
//?} else {
/*    entity.spawnAtLocation(stack);
*///?}
  }

  public static boolean hurt(ServerLevel level, net.minecraft.world.entity.LivingEntity target, DamageSource source, float amount) {
//? if >=1.21.11 {
    return target.hurtServer(level, source, amount);
//?} else {
/*    return target.hurt(source, amount);
*///?}
  }

  public static boolean hasPermission(CommandSourceStack source, int level) {
//? if >=1.21.11 {
    return switch (level) {
      case 0 -> true;
      case 1 -> source.permissions().hasPermission(Permissions.COMMANDS_MODERATOR);
      case 2 -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER);
      case 3 -> source.permissions().hasPermission(Permissions.COMMANDS_ADMIN);
      default -> source.permissions().hasPermission(Permissions.COMMANDS_OWNER);
    };
//?} else {
/*    return source.hasPermission(level);
*///?}
  }

  public static DustParticleOptions dust(float red, float green, float blue, float scale) {
//? if >=1.21.11 {
    int color = ((int) (red * 255.0f) << 16) | ((int) (green * 255.0f) << 8) | (int) (blue * 255.0f);
    return new DustParticleOptions(color, scale);
//?} else {
/*    return new DustParticleOptions(new org.joml.Vector3f(red, green, blue), scale);
*///?}
  }

  public static void sendMessage(Player player, Component message, boolean overlay) {
//? if >=26.4.1 {
/*    if (player instanceof ServerPlayer serverPlayer) {
      serverPlayer.sendSystemMessage(message, overlay);
    } else {
      player.sendSystemMessage(message);
    }
*///?} else {
    player.displayClientMessage(message, overlay);
//?}
  }

  public static int chunkX(ChunkPos pos) {
//? if >=26.4.1 {
/*    return pos.x();
*///?} else {
    return pos.x;
//?}
  }

  public static int chunkZ(ChunkPos pos) {
//? if >=26.4.1 {
/*    return pos.z();
*///?} else {
    return pos.z;
//?}
  }

  public static ChunkPos chunkPos(BlockPos pos) {
//? if >=26.4.1 {
/*    return ChunkPos.containing(pos);
*///?} else {
    return new ChunkPos(pos);
//?}
  }

  public static ChunkPos chunkPos(long packed) {
//? if >=26.4.1 {
/*    return ChunkPos.unpack(packed);
*///?} else {
    return new ChunkPos(packed);
//?}
  }

  public static long packChunkPos(ChunkPos pos) {
//? if >=26.4.1 {
/*    return pos.pack();
*///?} else {
    return pos.toLong();
//?}
  }

  public static boolean structureValid(StructureStart start) {
//? if >=26.4.1 {
/*    return !start.getPieces().isEmpty();
*///?} else {
    return start.isValid();
//?}
  }

  public static boolean entityTypeIs(EntityType<?> type, TagKey<EntityType<?>> tag) {
//? if >=26.4.1 {
/*    return BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(type).is(tag);
*///?} else {
    return type.is(tag);
//?}
  }

//? if >=1.21.11 {
  public static Item.Properties spawnEgg(Item.Properties properties, EntityType<?> type) {
//? if >=26.4.1 {
/*    return properties.spawns(type);
*///?} else {
    return properties.spawnEgg(type);
//?}
  }
//?}

  public static boolean randomTeleport(
      LivingEntity entity, double x, double y, double z, boolean showParticles) {
//? if >=26.4.1 {
/*    return entity.randomTeleport(x, y, z, showParticles, BlockTags.DANGEROUS_FOR_TELEPORTATION);
*///?} else {
    return entity.randomTeleport(x, y, z, showParticles);
//?}
  }

  public static void knockback(
      LivingEntity target,
      double strength,
      double xRatio,
      double zRatio,
      DamageSource source,
      float damage) {
//? if >=26.4.1 {
/*    target.knockback(strength, xRatio, zRatio, source, damage);
*///?} else {
    target.knockback(strength, xRatio, zRatio);
//?}
  }

  public static Item.Properties itemProperties(Item.Properties properties, Identifier id) {
//? if >=1.21.11 {
    return properties.setId(ResourceKey.create(Registries.ITEM, id));
//?} else {
/*    return properties;
*///?}
  }

  public static BlockBehaviour.Properties blockProperties(
      BlockBehaviour.Properties properties, Identifier id) {
//? if >=1.21.11 {
    return properties.setId(ResourceKey.create(Registries.BLOCK, id));
//?} else {
/*    return properties;
*///?}
  }
}
