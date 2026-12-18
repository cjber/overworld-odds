package dev.cjber.overworldodds.zombiegolems.registry;

import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.compat.Compat;
import dev.cjber.overworldodds.compat.Ids;
import dev.cjber.overworldodds.platform.Platform;
import dev.cjber.overworldodds.zombiegolems.item.InfectedCoreItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

public final class ModItems {
  private static final ResourceKey<CreativeModeTab> INGREDIENTS_TAB =
      ResourceKey.create(Registries.CREATIVE_MODE_TAB, Ids.minecraft("ingredients"));
  private static final ResourceKey<CreativeModeTab> SPAWN_EGGS_TAB =
      ResourceKey.create(Registries.CREATIVE_MODE_TAB, Ids.minecraft("spawn_eggs"));

  public static Item INFECTED_CORE;
  public static Item ZOMBIE_GOLEM_SPAWN_EGG;

  private ModItems() {}

  /** Registers the items; call after {@link dev.cjber.overworldodds.zombiegolems.registry.ModEntities#register()}. */
  public static void register() {
    Platform.get()
        .registerItem(OverworldOdds.id("infected_core"), ModItems::createInfectedCore);
    Platform.get()
        .registerItem(
            OverworldOdds.id("zombie_golem_spawn_egg"), ModItems::createSpawnEgg);
  }

  private static Item createInfectedCore() {
    return INFECTED_CORE =
        new InfectedCoreItem(
            Compat.itemProperties(
                new Item.Properties().stacksTo(16), OverworldOdds.id("infected_core")));
  }

  private static Item createSpawnEgg() {
    return ZOMBIE_GOLEM_SPAWN_EGG =
//? if >=1.21.11 {
        new SpawnEggItem(
            Compat.spawnEgg(
                Compat.itemProperties(
                    new Item.Properties(),
                    OverworldOdds.id("zombie_golem_spawn_egg")),
                ModEntities.ZOMBIE_GOLEM));
//?} else {
/*        new SpawnEggItem(ModEntities.ZOMBIE_GOLEM, 0x4F7A3A, 0x1B2E1A, new Item.Properties());
*///?}
  }

  public static void addToCreativeTabs() {
    Platform.get()
        .modifyCreativeTab(INGREDIENTS_TAB, entries -> entries.accept(INFECTED_CORE));
    Platform.get()
        .modifyCreativeTab(
            SPAWN_EGGS_TAB, entries -> entries.accept(ZOMBIE_GOLEM_SPAWN_EGG));
  }
}
