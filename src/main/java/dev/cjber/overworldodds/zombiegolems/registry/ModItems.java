package dev.cjber.overworldodds.zombiegolems.registry;

import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.zombiegolems.item.InfectedCoreItem;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

public final class ModItems {
  public static final Item INFECTED_CORE =
      Registry.register(
          BuiltInRegistries.ITEM,
          OverworldOdds.id("infected_core"),
          new InfectedCoreItem(new Item.Properties().stacksTo(16)));

  public static final Item ZOMBIE_GOLEM_SPAWN_EGG =
      Registry.register(
          BuiltInRegistries.ITEM,
          OverworldOdds.id("zombie_golem_spawn_egg"),
          new SpawnEggItem(ModEntities.ZOMBIE_GOLEM, 0x4F7A3A, 0x1B2E1A, new Item.Properties()));

  private ModItems() {}

  /** Loading this class registers the items, so the feature calls it whether or not it is on. */
  public static void register() {}

  public static void addToCreativeTabs() {
    ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS)
        .register(entries -> entries.accept(INFECTED_CORE));
    ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.SPAWN_EGGS)
        .register(entries -> entries.accept(ZOMBIE_GOLEM_SPAWN_EGG));
  }
}
