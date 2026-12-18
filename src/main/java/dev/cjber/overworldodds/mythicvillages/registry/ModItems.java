package dev.cjber.overworldodds.mythicvillages.registry;

import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.mythicvillages.culture.Culture;
import dev.cjber.overworldodds.mythicvillages.item.RelicItem;
import java.util.EnumMap;
import java.util.Map;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;

/** Registers the culture items, stall block items, spawn eggs and creative tab. */
public final class ModItems {
  public static final ResourceKey<CreativeModeTab> TAB =
      ResourceKey.create(Registries.CREATIVE_MODE_TAB, OverworldOdds.id("mythic_villages"));
  private static final Map<Culture, CultureItems> ITEMS = new EnumMap<>(Culture.class);

  public record CultureItems(
      Item currency, Item weapon, Item trophy, Item relic, SpawnEggItem spawnEgg) {}

  private ModItems() {}

  public static void register() {
    for (Culture culture : Culture.values()) {
      Item currency =
          Registry.register(
              BuiltInRegistries.ITEM,
              OverworldOdds.id(culture.currencyItem()),
              new Item(new Item.Properties()));
      Item weapon =
          Registry.register(
              BuiltInRegistries.ITEM,
              OverworldOdds.id(culture.weaponItem()),
//? if >=1.21 {
              culture == Culture.NORSE
                  ? new AxeItem(
                      Tiers.IRON,
                      new Item.Properties()
                          .durability(Tiers.IRON.getUses())
                          .attributes(AxeItem.createAttributes(Tiers.IRON, 5.0f, -3.0f)))
                  : new SwordItem(
                      Tiers.IRON,
                      new Item.Properties()
                          .durability(Tiers.IRON.getUses())
                          .attributes(SwordItem.createAttributes(Tiers.IRON, 3, -2.4f))));
//?} else {
/*              culture == Culture.NORSE
                  ? new AxeItem(Tiers.IRON, 5.0f, -3.0f, new Item.Properties())
                  : new SwordItem(Tiers.IRON, 3, -2.4f, new Item.Properties()));
*///?}
      Item trophy =
          Registry.register(
              BuiltInRegistries.ITEM,
              OverworldOdds.id(culture.trophyItem()),
              new Item(new Item.Properties().fireResistant()));
      Item relic =
          Registry.register(
              BuiltInRegistries.ITEM,
              OverworldOdds.id(culture.relicItem()),
              new RelicItem(culture, new Item.Properties().durability(32).fireResistant()));
      SpawnEggItem spawnEgg =
          Registry.register(
              BuiltInRegistries.ITEM,
              OverworldOdds.id(culture.creatureId() + "_spawn_egg"),
              new SpawnEggItem(
                  ModEntities.creature(culture),
                  spawnEggColor(culture),
                  spawnEggSpot(culture),
                  new Item.Properties()));
      Registry.register(
          BuiltInRegistries.ITEM,
          OverworldOdds.id(culture.stallId()),
          new BlockItem(ModBlocks.stall(culture), new Item.Properties()));
      ITEMS.put(culture, new CultureItems(currency, weapon, trophy, relic, spawnEgg));
    }

    Registry.register(
        BuiltInRegistries.CREATIVE_MODE_TAB,
        TAB.location(),
        FabricItemGroup.builder()
            .title(Component.translatable("itemGroup.overworldodds.mythic_villages"))
            .icon(() -> new ItemStack(currency(Culture.HELLENIC)))
            .build());
  }

  /** Fills the creative tab; called only while the feature is on. */
  public static void addToCreativeTab() {
    ItemGroupEvents.modifyEntriesEvent(TAB)
        .register(output -> {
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
    return ITEMS.get(culture);
  }

  public static Item currency(Culture culture) {
    return items(culture).currency();
  }

  public static Item weapon(Culture culture) {
    return items(culture).weapon();
  }

  public static Item trophy(Culture culture) {
    return items(culture).trophy();
  }

  public static Item relic(Culture culture) {
    return items(culture).relic();
  }

  public static SpawnEggItem spawnEgg(Culture culture) {
    return items(culture).spawnEgg();
  }
}
