package dev.cjber.overworldodds.mythicvillages.registry;

import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.compat.Compat;
import dev.cjber.overworldodds.mythicvillages.culture.Culture;
import dev.cjber.overworldodds.mythicvillages.item.RelicItem;
import dev.cjber.overworldodds.platform.Platform;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
//? if <26.4.1 {
import net.minecraft.world.item.AxeItem;
//?}
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
//? if >=1.21.11 {
import net.minecraft.world.item.ToolMaterial;
//?} else {
/*import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
*///?}

/** Registers the culture items, stall block items, spawn eggs and creative tab. */
public final class ModItems {
  public static final ResourceKey<CreativeModeTab> TAB =
      ResourceKey.create(Registries.CREATIVE_MODE_TAB, OverworldOdds.id("mythic_villages"));
  private static final Map<Culture, Slots> SLOTS = new EnumMap<>(Culture.class);

  public record CultureItems(
      Item currency, Item weapon, Item trophy, Item relic, SpawnEggItem spawnEgg) {}

  private static final class Slots {
    Item currency;
    Item weapon;
    Item trophy;
    Item relic;
    SpawnEggItem spawnEgg;
  }

  private ModItems() {}

  public static void register() {
    for (Culture culture : Culture.values()) {
      SLOTS.put(culture, new Slots());
      Platform.get()
          .registerItem(
              OverworldOdds.id(culture.currencyItem()), () -> createCurrency(culture));
      Platform.get()
          .registerItem(OverworldOdds.id(culture.weaponItem()), () -> createWeapon(culture));
      Platform.get()
          .registerItem(OverworldOdds.id(culture.trophyItem()), () -> createTrophy(culture));
      Platform.get()
          .registerItem(OverworldOdds.id(culture.relicItem()), () -> createRelic(culture));
      Platform.get()
          .registerItem(
              OverworldOdds.id(culture.creatureId() + "_spawn_egg"),
              () -> createSpawnEgg(culture));
      Platform.get()
          .registerItem(OverworldOdds.id(culture.stallId()), () -> createStallItem(culture));
    }

    Platform.get()
        .registerCreativeTab(
            TAB.identifier(),
            Component.translatable("itemGroup.overworldodds.mythic_villages"),
            () -> new ItemStack(currency(Culture.HELLENIC)));
  }

  private static Slots slots(Culture culture) {
    return SLOTS.get(culture);
  }

  private static Item createCurrency(Culture culture) {
    return slots(culture).currency =
        new Item(
            Compat.itemProperties(
                new Item.Properties(), OverworldOdds.id(culture.currencyItem())));
  }

  private static Item createWeapon(Culture culture) {
    return slots(culture).weapon =
//? if >=26.4.1 {
/*        culture == Culture.NORSE
            ? new Item(
                Compat.itemProperties(
                        new Item.Properties(), OverworldOdds.id(culture.weaponItem()))
                    .axe(ToolMaterial.IRON, 5.0f, -3.0f))
            : new Item(
                Compat.itemProperties(
                        new Item.Properties(), OverworldOdds.id(culture.weaponItem()))
                    .sword(ToolMaterial.IRON, 3.0f, -2.4f));
*///?} else if >=1.21.11 {
        culture == Culture.NORSE
            ? new AxeItem(
                ToolMaterial.IRON,
                5.0f,
                -3.0f,
                Compat.itemProperties(
                    new Item.Properties(), OverworldOdds.id(culture.weaponItem())))
            : new Item(
                Compat.itemProperties(
                        new Item.Properties(), OverworldOdds.id(culture.weaponItem()))
                    .sword(ToolMaterial.IRON, 3.0f, -2.4f));
//?} else if >=1.21 {
/*        culture == Culture.NORSE
            ? new AxeItem(
                Tiers.IRON,
                Compat.itemProperties(
                    new Item.Properties(), OverworldOdds.id(culture.weaponItem()))
                    .durability(Tiers.IRON.getUses())
                    .attributes(AxeItem.createAttributes(Tiers.IRON, 5.0f, -3.0f)))
            : new SwordItem(
                Tiers.IRON,
                Compat.itemProperties(
                    new Item.Properties(), OverworldOdds.id(culture.weaponItem()))
                    .durability(Tiers.IRON.getUses())
                    .attributes(SwordItem.createAttributes(Tiers.IRON, 3, -2.4f)));
*///?} else {
/*        culture == Culture.NORSE
            ? new IronAxe(
                Compat.itemProperties(
                    new Item.Properties(), OverworldOdds.id(culture.weaponItem())))
            : new IronSword(
                Compat.itemProperties(
                    new Item.Properties(), OverworldOdds.id(culture.weaponItem())));
*///?}
  }

  private static Item createTrophy(Culture culture) {
    return slots(culture).trophy =
        new Item(
            Compat.itemProperties(
                new Item.Properties().fireResistant(),
                OverworldOdds.id(culture.trophyItem())));
  }

  private static Item createRelic(Culture culture) {
    return slots(culture).relic =
        new RelicItem(
            culture,
            Compat.itemProperties(
                new Item.Properties().durability(32).fireResistant(),
                OverworldOdds.id(culture.relicItem())));
  }

  private static SpawnEggItem createSpawnEgg(Culture culture) {
    return slots(culture).spawnEgg =
//? if >=1.21.11 {
        new SpawnEggItem(
            Compat.spawnEgg(
                Compat.itemProperties(
                    new Item.Properties(),
                    OverworldOdds.id(culture.creatureId() + "_spawn_egg")),
                ModEntities.creature(culture)));
//?} else {
/*        new SpawnEggItem(
            ModEntities.creature(culture),
            spawnEggColor(culture),
            spawnEggSpot(culture),
            new Item.Properties());
*///?}
  }

  private static BlockItem createStallItem(Culture culture) {
    return new BlockItem(
        ModBlocks.stall(culture),
        Compat.itemProperties(new Item.Properties(), OverworldOdds.id(culture.stallId())));
  }

  /** Fills the creative tab; called only while the feature is on. */
  public static void addToCreativeTab() {
    Platform.get()
        .modifyCreativeTab(
            TAB,
            output -> {
          for (Culture culture : Culture.values()) {
            output.accept(currency(culture));
            output.accept(weapon(culture));
            output.accept(trophy(culture));
            output.accept(relic(culture));
            output.accept(spawnEgg(culture));
            output.accept(ModBlocks.stall(culture));
          }
        });
  }

//? if <1.21 {
/*  private static final class IronAxe extends AxeItem {
    IronAxe(Item.Properties properties) {
      super(Tiers.IRON, 5.0f, -3.0f, properties);
    }
  }

  private static final class IronSword extends SwordItem {
    IronSword(Item.Properties properties) {
      super(Tiers.IRON, 3, -2.4f, properties);
    }
  }
*///?}

  private static int spawnEggColor(Culture culture) {
    return switch (culture) {
      case HELLENIC -> 0x6E4836;
      case NORSE -> 0x585F6E;
      case EGYPTIAN -> 0xD6B46E;
      case JAPANESE -> 0xE8DED2;
    };
  }

  private static int spawnEggSpot(Culture culture) {
    return switch (culture) {
      case HELLENIC -> 0xE8C45A;
      case NORSE -> 0xCED8E2;
      case EGYPTIAN -> 0x368A7E;
      case JAPANESE -> 0xC44C3E;
    };
  }

  public static CultureItems items(Culture culture) {
    Slots slots = slots(culture);
    return new CultureItems(
        slots.currency, slots.weapon, slots.trophy, slots.relic, slots.spawnEgg);
  }

  public static Item currency(Culture culture) {
    return slots(culture).currency;
  }

  public static Item weapon(Culture culture) {
    return slots(culture).weapon;
  }

  public static Item trophy(Culture culture) {
    return slots(culture).trophy;
  }

  public static Item relic(Culture culture) {
    return slots(culture).relic;
  }

  public static SpawnEggItem spawnEgg(Culture culture) {
    return slots(culture).spawnEgg;
  }
}
