package dev.cjber.overworldodds.mythicvillages.registry;

import com.google.common.collect.ImmutableSet;
import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.compat.Compat;
import dev.cjber.overworldodds.mythicvillages.MythicVillagesFeature;
import dev.cjber.overworldodds.mythicvillages.culture.Culture;
import dev.cjber.overworldodds.mythicvillages.trade.CultureMapTrade;
import dev.cjber.overworldodds.platform.Platform;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
//? if >=1.21.11 {
import net.minecraft.network.chat.Component;
//?}
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
//? if >=26.4.1 {
/*import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.world.item.trading.TradeSet;
*///?} else {
import net.minecraft.world.entity.npc.villager.VillagerTrades;
//?}
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Registers each culture's stall point of interest and merchant profession, and its trades. */
public final class ModProfessions {
  private static final Map<Culture, VillagerProfession> PROFESSIONS = new EnumMap<>(Culture.class);
  private static final Map<Culture, ResourceKey<VillagerProfession>> PROFESSION_KEYS =
      new EnumMap<>(Culture.class);

  private ModProfessions() {}

  public static void register() {
    for (Culture culture : Culture.values()) {
      Platform.get()
          .registerPoi(
              OverworldOdds.id(culture.stallId()), 1, 1, () -> ModBlocks.stall(culture));
      ResourceKey<PoiType> poiKey =
          ResourceKey.create(
              Registries.POINT_OF_INTEREST_TYPE, OverworldOdds.id(culture.stallId()));
      ResourceKey<VillagerProfession> professionKey =
          ResourceKey.create(Registries.VILLAGER_PROFESSION, OverworldOdds.id(culture.id()));
      VillagerProfession profession =
          new VillagerProfession(
//? if >=1.21.11 {
              Component.translatable(
                  "entity.minecraft.villager.overworldodds." + culture.id()),
//?} else {
/*              culture.id(),
*///?}
              holder -> holder.is(poiKey),
              holder -> holder.is(poiKey),
              ImmutableSet.of(),
              ImmutableSet.of(),
//? if >=26.4.1 {
/*              SoundEvents.VILLAGER_WORK_CARTOGRAPHER,
              tradeSets(culture));
*///?} else {
              SoundEvents.VILLAGER_WORK_CARTOGRAPHER);
//?}
      Platform.get().registerProfession(professionKey.identifier(), profession);
      PROFESSIONS.put(culture, profession);
      PROFESSION_KEYS.put(culture, professionKey);
    }
  }

  /** Adds every merchant's trades and the cartographer map trades; called only while on. */
  public static void registerTrades() {
//? if <26.4.1 {
    for (Culture culture : Culture.values()) {
      registerTrades(culture);
    }
    // Cartographers also chart all four cultures, as their vanilla maps chart other structures.
    Platform.get()
        .registerVillagerOffers(
            VillagerProfession.CARTOGRAPHER,
            4,
            listings -> {
              for (Culture culture : Culture.values()) {
                listings.add(new CultureMapTrade(culture, Compat.cartographerProfessionId()));
              }
            });
//?}
  }

//? if <26.4.1 {
  private static void registerTrades(Culture culture) {
    Item currency = ModItems.currency(culture);
    Item weapon = ModItems.weapon(culture);
    Item trophy = ModItems.trophy(culture);
//? if <1.21.11 {
/*    VillagerProfession profession = profession(culture);
*///?}

    Platform.get()
        .registerVillagerOffers(
//? if >=1.21.11 {
            professionKey(culture),
//?} else {
/*            profession,
*///?}
            1,
            listings -> {
              // The merchant buys local coin for emeralds and sells the culture's weapon.
              listings.add(singleOffer(currency, 4, new ItemStack(Items.EMERALD), 16, 2, 0.05f));
              listings.add(singleOffer(Items.EMERALD, 9, new ItemStack(weapon), 3, 5, 0.05f));
            });
    Platform.get()
        .registerVillagerOffers(
//? if >=1.21.11 {
            professionKey(culture),
//?} else {
/*            profession,
*///?}
            2,
            listings -> {
              listings.add(singleOffer(trophy, 1, new ItemStack(Items.EMERALD, 6), 8, 5, 0.05f));
              // A merchant knows the road to the next culture's village.
              listings.add(CultureMapTrade.forMerchant(culture));
            });
    Platform.get()
        .registerVillagerOffers(
//? if >=1.21.11 {
            professionKey(culture),
//?} else {
/*            profession,
*///?}
            3,
            listings ->
                listings.add(
                    singleOffer(Items.EMERALD, 14, new ItemStack(trophy), 2, 10, 0.05f)));
  }

  private static VillagerTrades.ItemListing singleOffer(
      Item cost, int count, ItemStack result, int maxUses, int xp, float multiplier) {
//? if >=1.21.11 {
    return (level, trader, random) ->
        Compat.offer(cost, count, result, maxUses, xp, multiplier);
//?} else {
/*    return (trader, random) -> Compat.offer(cost, count, result, maxUses, xp, multiplier);
*///?}
  }

//?}

//? if >=26.4.1 {
/*  private static Int2ObjectMap<ResourceKey<TradeSet>> tradeSets(Culture culture) {
    Int2ObjectMap<ResourceKey<TradeSet>> sets = new Int2ObjectArrayMap<>();
    for (int level = 1; level <= 3; level++) {
      sets.put(
          level,
          ResourceKey.create(
              Registries.TRADE_SET,
              OverworldOdds.id("mythic_villages/" + culture.id() + "_level_" + level)));
    }
    return sets;
  }
*///?}

  /** Whether an unemployed villager may take this job: a stall hires only while there are trades. */
  public static boolean hiring(Holder<PoiType> job) {
    return MythicVillagesFeature.INSTANCE.enabled()
        || PROFESSIONS.values().stream().noneMatch(merchant -> merchant.heldJobSite().test(job));
  }

  public static VillagerProfession profession(Culture culture) {
    return PROFESSIONS.get(culture);
  }

//? if >=1.21.11 {
  public static ResourceKey<VillagerProfession> professionKey(Culture culture) {
    return PROFESSION_KEYS.get(culture);
  }
//?}
}
