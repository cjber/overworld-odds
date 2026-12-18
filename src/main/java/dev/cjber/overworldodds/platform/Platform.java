package dev.cjber.overworldodds.platform;

import com.mojang.brigadier.CommandDispatcher;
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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;

/**
 * The small surface each loader implements. Everything that differs between Fabric, Forge and
 * NeoForge goes through here, so the features and their rules stay in shared code.
 */
public interface Platform {
  static Platform get() {
    return Holder.instance;
  }

  static void set(Platform platform) {
    Holder.instance = platform;
  }

  final class Holder {
    private static Platform instance;

    private Holder() {}
  }

  Path configDir();

  <T extends Item> T registerItem(ResourceLocation id, T item);

  <T extends Block> T registerBlock(ResourceLocation id, T block);

  <T extends Entity> EntityType<T> registerEntityType(ResourceLocation id, EntityType<T> type);

  void registerStructurePlacement(ResourceLocation id, StructurePlacementType<?> type);

  void registerStructureType(ResourceLocation id, StructureType<?> type);

  void registerFeature(ResourceLocation id, Feature<?> feature);

  void registerPoi(ResourceLocation id, int maxTickets, int validRange, Block... blocks);

  VillagerProfession registerProfession(ResourceLocation id, VillagerProfession profession);

  void registerCreativeTab(ResourceLocation id, Component title, Supplier<ItemStack> icon);

  void registerAttributes(
      EntityType<? extends LivingEntity> type, AttributeSupplier.Builder attributes);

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

  void registerVillagerOffers(
      VillagerProfession profession,
      int level,
      Consumer<List<VillagerTrades.ItemListing>> listings);

  void addOverworldSpawn(
      MobCategory category, EntityType<?> type, int weight, int minCount, int maxCount);

  void addRegionalBiomeFeatures(
      Collection<ResourceLocation> removedFeatures,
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
      EntityType<? extends T> type, EntityRendererProvider<T> provider);

  void registerModelLayer(ModelLayerLocation location, Supplier<LayerDefinition> definition);
}
