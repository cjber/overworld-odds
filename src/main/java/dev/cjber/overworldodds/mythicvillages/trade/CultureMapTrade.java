package dev.cjber.overworldodds.mythicvillages.trade;

import dev.cjber.overworldodds.compat.Compat;
import dev.cjber.overworldodds.mythicvillages.MythicVillagesFeature;
import dev.cjber.overworldodds.mythicvillages.culture.Culture;
import net.minecraft.core.BlockPos;
//? if >=1.21 {
import net.minecraft.core.component.DataComponents;
//?} else {
/*
*///?}
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
//? if <26.4.1 {
import net.minecraft.world.entity.npc.villager.VillagerTrades;
//?}
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.levelgen.structure.Structure;
//? if >=1.21 {
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
//?} else {
/*import net.minecraft.world.level.saveddata.maps.MapDecoration;
*///?}
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

/**
 * Sells an explorer map to the nearest village of one culture for emeralds and a compass. On
 * 26.4.1 the trade itself is data ({@code villager_trade/mythic_villages}), so only the culture
 * ring and map tags remain here.
 */
//? if >=26.4.1 {
/*public final class CultureMapTrade {
*///?} else {
public final class CultureMapTrade implements VillagerTrades.ItemListing {
//?}
//? if <26.4.1 {
  public static final int SEARCH_RADIUS = 100;
  private static final int EMERALD_COST = 10;
  private static final int MAX_USES = 12;
  private static final int VILLAGER_XP = 5;

  private final Culture destination;

  public CultureMapTrade(Culture destination) {
    this.destination = destination;
  }
//?}

  public static TagKey<Structure> mapTag(Culture culture) {
    return TagKey.create(
        Registries.STRUCTURE,
        MythicVillagesFeature.data("on_" + culture.villageStructureId() + "_maps"));
  }

  /** The culture a merchant of this culture points players to: the next one in the ring. */
  public static Culture neighbour(Culture culture) {
    Culture[] all = Culture.values();
    return all[(culture.ordinal() + 1) % all.length];
  }

//? if <26.4.1 {
//? if >=1.21.11 {
  @Override
  public MerchantOffer getOffer(ServerLevel level, Entity trader, RandomSource random) {
    return findOffer(level, trader);
  }
//?} else {
/*  @Override
  public MerchantOffer getOffer(Entity trader, RandomSource random) {
    if (!(trader.level() instanceof ServerLevel level)) {
      return null;
    }
    return findOffer(level, trader);
  }
*///?}

  private MerchantOffer findOffer(ServerLevel level, Entity trader) {
    if (!MythicVillagesFeature.INSTANCE.enabled()
        || !MythicVillagesFeature.settings().cultureEnabled(destination)) {
      return null;
    }
    BlockPos target =
        level.findNearestMapStructure(
            mapTag(destination), trader.blockPosition(), SEARCH_RADIUS, true);
    return target == null ? null : buildOffer(level, destination, target);
  }

  /** The offer for a map that points at {@code target}. */
  public static MerchantOffer buildOffer(ServerLevel level, Culture destination, BlockPos target) {
    ItemStack map = MapItem.create(level, target.getX(), target.getZ(), (byte) 2, true, true);
    MapItem.renderBiomePreviewMap(level, map);
//? if >=1.21 {
    MapItemSavedData.addTargetDecoration(map, target, "+", MapDecorationTypes.RED_X);
    map.set(
        DataComponents.ITEM_NAME,
        Component.translatable(
            "filled_map.overworldodds.mythic_villages." + destination.villageStructureId()));
//?} else {
/*    MapItemSavedData.addTargetDecoration(map, target, "+", MapDecoration.Type.RED_X);
    map.setHoverName(
        Component.translatable(
            "filled_map.overworldodds.mythic_villages." + destination.villageStructureId()));
*///?}
    return Compat.offer(Items.EMERALD, EMERALD_COST, Items.COMPASS, map, MAX_USES, VILLAGER_XP, 0.2f);
  }
//?}
}
