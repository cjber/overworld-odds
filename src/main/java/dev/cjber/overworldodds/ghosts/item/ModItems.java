package dev.cjber.overworldodds.ghosts.item;

import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.compat.Compat;
import dev.cjber.overworldodds.compat.Ids;
import dev.cjber.overworldodds.ghosts.entity.ModEntities;
import dev.cjber.overworldodds.platform.Platform;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;

public final class ModItems {
  private static final ResourceKey<CreativeModeTab> SPAWN_EGGS_TAB =
      ResourceKey.create(Registries.CREATIVE_MODE_TAB, Ids.minecraft("spawn_eggs"));

  public static Item GHOST_SPAWN_EGG;

  private ModItems() {}

  /** Registers the spawn egg; call after {@link ModEntities#register()}. */
  public static void register() {
    Platform.get().registerItem(OverworldOdds.id("ghost_spawn_egg"), ModItems::createSpawnEgg);
  }

  private static Item createSpawnEgg() {
    return GHOST_SPAWN_EGG =
        Platform.get()
            .spawnEgg(
                () -> ModEntities.GHOST,
                () ->
                    Compat.itemProperties(
                        new Item.Properties(), OverworldOdds.id("ghost_spawn_egg")),
                0xE6F2FF,
                0x7C9CC9);
  }

  public static void addToCreativeTab() {
    Platform.get().modifyCreativeTab(SPAWN_EGGS_TAB, entries -> entries.accept(GHOST_SPAWN_EGG));
  }
}
