package dev.cjber.overworldodds.ghosts.item;

import dev.cjber.overworldodds.compat.Ids;
import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.ghosts.entity.ModEntities;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

public final class ModItems {
  private static final ResourceKey<CreativeModeTab> SPAWN_EGGS_TAB =
      ResourceKey.create(
          Registries.CREATIVE_MODE_TAB, Ids.minecraft("spawn_eggs"));

  public static Item GHOST_SPAWN_EGG;

  private ModItems() {}

  /** Registers the spawn egg; call after {@link ModEntities#register()}. */
  public static void register() {
    GHOST_SPAWN_EGG =
        Registry.register(
            BuiltInRegistries.ITEM,
            OverworldOdds.id("ghost_spawn_egg"),
            new SpawnEggItem(ModEntities.GHOST, 0xE6F2FF, 0x7C9CC9, new Item.Properties()));
  }

  public static void addToCreativeTab() {
    ItemGroupEvents.modifyEntriesEvent(SPAWN_EGGS_TAB)
        .register(entries -> entries.accept(GHOST_SPAWN_EGG));
  }
}
