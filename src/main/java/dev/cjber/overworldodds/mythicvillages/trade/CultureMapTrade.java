package dev.cjber.overworldodds.mythicvillages.trade;

import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.compat.Compat;
import dev.cjber.overworldodds.mixin.mythicvillages.VillagerPrices;
import dev.cjber.overworldodds.mythicvillages.MythicVillagesFeature;
import dev.cjber.overworldodds.mythicvillages.culture.Culture;
import dev.cjber.overworldodds.mythicvillages.registry.ModProfessions;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
//? if >=1.21 {
import net.minecraft.core.component.DataComponents;
//?} else {
/*
*///?}
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
//? if <26.4.1 {
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerTrades;
//?}
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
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
  private final Identifier expectedProfession;

  public CultureMapTrade(Culture destination) {
    this(destination, null);
  }

  public CultureMapTrade(Culture destination, Identifier expectedProfession) {
    this.destination = destination;
    this.expectedProfession = expectedProfession;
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
    requestOffer(level, trader);
    return null;
  }
//?} else {
/*  @Override
  public MerchantOffer getOffer(Entity trader, RandomSource random) {
    if (!(trader.level() instanceof ServerLevel level)) {
      return null;
    }
    requestOffer(level, trader);
    return null;
  }
*///?}

  // Only culture merchants have a guaranteed map. Cartographers roll their listings at random.
  // An unloaded merchant loses the search, but keeps any offer that already reached the shop.
  // A full miss can scan 40,401 candidates. Let other shops use the single worker before
  // retrying this merchant, without making a temporary failure permanent.
  private static final long RETRY_TICKS = 60 * 20;
  private static final long CHARTING = Long.MAX_VALUE;
  private static final Map<Villager, Long> NEXT_SEARCH =
      Collections.synchronizedMap(new WeakHashMap<>());

  public static CultureMapTrade forMerchant(Culture culture) {
    return new CultureMapTrade(neighbour(culture), OverworldOdds.id(culture.id()));
  }

  public static void onTradeOpened(Villager villager) {
    if (!(villager.level() instanceof ServerLevel level)
        || !MythicVillagesFeature.INSTANCE.enabled()
        || Compat.villagerLevel(villager.getVillagerData()) < 2) return;
    var profession = Compat.villagerProfession(villager.getVillagerData());
    for (Culture culture : Culture.values()) {
      if (profession != ModProfessions.profession(culture)) continue;
      CultureMapTrade trade = forMerchant(culture);
      if (villager.getOffers().stream().anyMatch(trade::isCultureMapOffer)) return;
      trade.requestOffer(level, villager);
      if (NEXT_SEARCH.getOrDefault(villager, 0L) == CHARTING) tell(villager, "charting");
      return;
    }
  }

  private static void tell(Villager villager, String key) {
    if (villager.getTradingPlayer() instanceof ServerPlayer player) {
      player.sendSystemMessage(Component.translatable("message.overworldodds.mythic_villages." + key));
    }
  }

  private void requestOffer(ServerLevel level, Entity trader) {
    if (!(trader instanceof Villager villager)
        || !MythicVillagesFeature.INSTANCE.enabled()
        || !MythicVillagesFeature.settings().cultureEnabled(destination)) return;
    boolean merchant = expectedProfession != null
        && !expectedProfession.equals(Compat.cartographerProfessionId());
    if (merchant) {
      long next = NEXT_SEARCH.getOrDefault(villager, 0L);
      if (next == CHARTING) return;
      if (level.getGameTime() < next) {
        tell(villager, "unavailable");
        return;
      }
      NEXT_SEARCH.put(villager, CHARTING);
    }
    boolean started = false;
    try {
      started =
          CultureMapSearch.find(
              level,
              villager.blockPosition(),
              destination,
              target -> {
                if (target == null) {
                  if (merchant) {
                    NEXT_SEARCH.put(villager, level.getGameTime() + RETRY_TICKS);
                    tell(villager, "unavailable");
                  }
                  return false;
                }
                if (merchant) NEXT_SEARCH.remove(villager);
                if (!publishOffer(level, villager, target)) return false;
                if (merchant) tell(villager, "ready");
                return true;
              });
    } finally {
      if (merchant && !started) {
        NEXT_SEARCH.remove(villager);
        tell(villager, "unavailable");
      }
    }
  }

  private boolean publishOffer(ServerLevel level, Villager villager, BlockPos target) {
    if (!MythicVillagesFeature.INSTANCE.enabled()
        || !MythicVillagesFeature.settings().cultureEnabled(destination)) {
      return false;
    }
    if (!villager.isAlive()
        || villager.isRemoved()
        || villager.level() != level) {
      return false;
    }
    if (expectedProfession != null
        && !expectedProfession.equals(
            Compat.villagerProfessionId(
                Compat.villagerProfession(villager.getVillagerData())))) {
      return false;
    }
    MerchantOffers offers = villager.getOffers();
    for (MerchantOffer offer : offers) {
      if (isCultureMapOffer(offer)) return false;
    }
    offers.add(buildOffer(level, destination, target));
    if (villager.getTradingPlayer() instanceof ServerPlayer player) {
      // Vanilla adjusts every offer additively. Keep the quotes the player already saw.
      int[] prices =
          offers.stream()
              .limit(offers.size() - 1)
              .mapToInt(MerchantOffer::getSpecialPriceDiff)
              .toArray();
      ((VillagerPrices) villager).overworldodds$updateSpecialPrices(player);
      for (int i = 0; i < prices.length; i++) offers.get(i).setSpecialPriceDiff(prices[i]);
      Compat.resendVillagerOffers(player, villager, offers);
    }
    return true;
  }

  private boolean isCultureMapOffer(MerchantOffer offer) {
    ItemStack result = offer.getResult();
    return result.is(Items.FILLED_MAP)
        && result
            .getHoverName()
            .equals(
                Component.translatable(
                    "filled_map.overworldodds.mythic_villages."
                        + destination.villageStructureId()));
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
