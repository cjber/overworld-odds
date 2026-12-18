package dev.cjber.overworldodds.platform;

import com.mojang.brigadier.CommandDispatcher;
//? if >=26.4.1 {
/*import com.mojang.serialization.MapCodec;
*///?}
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
//? if <26.4.1 {
import net.minecraft.world.entity.npc.villager.VillagerTrades;
//?}
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
//? if <26.4.1 {
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;
//?}

/**
 * The small surface each loader implements. Everything that differs between Fabric, Forge and
 * NeoForge goes through here, so the features and their rules stay in shared code.
 */
public interface Platform {
  static Platform get() {
    return State.instance;
  }

  static void set(Platform platform) {
    State.instance = platform;
  }

  final class State {
    private static Platform instance;

    private State() {}
  }

  Path configDir();

  <T extends Item> void registerItem(Identifier id, Supplier<T> item);

  <T extends Block> void registerBlock(Identifier id, Supplier<T> block);

  <T extends Entity> void registerEntityType(Identifier id, Supplier<EntityType<T>> type);

  SpawnEggItem spawnEgg(
      Supplier<? extends EntityType<? extends Mob>> type,
      Supplier<Item.Properties> properties,
      int primaryColor,
      int secondaryColor);

//? if >=26.4.1 {
/*  void registerStructurePlacement(
      Identifier id, MapCodec<? extends StructurePlacement> codec);
*///?} else {
  void registerStructurePlacement(Identifier id, StructurePlacementType<?> type);
//?}

  void registerStructureType(Identifier id, StructureType<?> type);

//? if >=26.4.1 {
/*  void registerFeature(Identifier id, Feature feature);
*///?} else {
  void registerFeature(Identifier id, Feature<?> feature);
//?}

  void registerPoi(Identifier id, int maxTickets, int validRange, Supplier<? extends Block> block);

  void registerProfession(Identifier id, VillagerProfession profession);

  void registerCreativeTab(Identifier id, Component title, Supplier<ItemStack> icon);

  void registerAttributes(
      Supplier<EntityType<? extends LivingEntity>> type,
      Supplier<AttributeSupplier.Builder> attributes);

  void registerFeatureCondition();

  void modifyCreativeTab(ResourceKey<CreativeModeTab> tab, Consumer<CreativeTabEntries> modifier);

  interface CreativeTabEntries {
    void accept(Item item);

    default void accept(Block block) {
      accept(block.asItem());
    }

    default void accept(ItemStack stack) {
      accept(stack.getItem());
    }
  }

//? if <26.4.1 {
//? if >=1.21.11 {
  void registerVillagerOffers(
      ResourceKey<VillagerProfession> profession,
      int level,
      Consumer<List<VillagerTrades.ItemListing>> listings);
//?} else {
/*  void registerVillagerOffers(
      VillagerProfession profession,
      int level,
      Consumer<List<VillagerTrades.ItemListing>> listings);
*///?}
//?}

  void addOverworldSpawn(
      MobCategory category, EntityType<?> type, int weight, int minCount, int maxCount);

  void addRegionalBiomeFeatures(
      Collection<Identifier> removedFeatures,
      ResourceKey<PlacedFeature> oreFeature,
      ResourceKey<PlacedFeature> cropFeature);

  void registerCommands(Consumer<CommandDispatcher<CommandSourceStack>> commands);

  void onServerLevelTick(Consumer<ServerLevel> listener);

  void onAfterKilledOtherEntity(AfterKilledOther listener);

  @FunctionalInterface
  interface AfterKilledOther {
    void afterKilled(ServerLevel level, Entity killer, LivingEntity killed);
  }

  <T extends Entity> void registerEntityRenderer(
      Supplier<EntityType<? extends T>> type, EntityRendererProvider<T> provider);

  void registerModelLayer(ModelLayerLocation location, Supplier<LayerDefinition> definition);

  /** Runs work once every loader registration event is complete. */
  void runAfterContentRegistered(Runnable action);
}
