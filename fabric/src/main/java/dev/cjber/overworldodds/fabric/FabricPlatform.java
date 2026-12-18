package dev.cjber.overworldodds.fabric;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.config.FeatureEnabledCondition;
import dev.cjber.overworldodds.platform.Platform;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.biome.v1.BiomeModificationContext;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.fabricmc.fabric.api.object.builder.v1.world.poi.PointOfInterestHelper;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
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
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;
import org.jetbrains.annotations.Nullable;

/** Fabric implementation of the loader surface. */
public final class FabricPlatform implements Platform {
  @Override
  public Path configDir() {
    return FabricLoader.getInstance().getConfigDir();
  }

  @Override
  public <T extends Item> T registerItem(ResourceLocation id, T item) {
    return Registry.register(BuiltInRegistries.ITEM, id, item);
  }

  @Override
  public <T extends Block> T registerBlock(ResourceLocation id, T block) {
    return Registry.register(BuiltInRegistries.BLOCK, id, block);
  }

  @Override
  public <T extends Entity> EntityType<T> registerEntityType(
      ResourceLocation id, EntityType<T> type) {
    return Registry.register(BuiltInRegistries.ENTITY_TYPE, id, type);
  }

  @Override
  public void registerStructurePlacement(ResourceLocation id, StructurePlacementType<?> type) {
    Registry.register(BuiltInRegistries.STRUCTURE_PLACEMENT, id, type);
  }

  @Override
  public void registerStructureType(ResourceLocation id, StructureType<?> type) {
    Registry.register(BuiltInRegistries.STRUCTURE_TYPE, id, type);
  }

  @Override
  public void registerFeature(ResourceLocation id, Feature<?> feature) {
    Registry.register(BuiltInRegistries.FEATURE, id, feature);
  }

  @Override
  public void registerPoi(ResourceLocation id, int maxTickets, int validRange, Block... blocks) {
    PointOfInterestHelper.register(id, maxTickets, validRange, blocks);
  }

  @Override
  public VillagerProfession registerProfession(ResourceLocation id, VillagerProfession profession) {
    return Registry.register(BuiltInRegistries.VILLAGER_PROFESSION, id, profession);
  }

  @Override
  public void registerCreativeTab(
      ResourceLocation id, Component title, Supplier<ItemStack> icon) {
    Registry.register(
        BuiltInRegistries.CREATIVE_MODE_TAB,
        id,
        FabricItemGroup.builder().title(title).icon(icon).build());
  }

  @Override
  public void registerAttributes(
      EntityType<? extends LivingEntity> type, AttributeSupplier.Builder attributes) {
    FabricDefaultAttributeRegistry.register(type, attributes);
  }

  @Override
  public void registerFeatureCondition() {
    FabricFeatureCondition.register();
  }

  @Override
  public void modifyCreativeTab(
      ResourceKey<CreativeModeTab> tab, Consumer<CreativeTabEntries> modifier) {
    ItemGroupEvents.modifyEntriesEvent(tab)
        .register(entries -> modifier.accept(items -> entries.accept(items)));
  }

  @Override
  public void registerVillagerOffers(
      VillagerProfession profession,
      int level,
      Consumer<List<VillagerTrades.ItemListing>> listings) {
    TradeOfferHelper.registerVillagerOffers(profession, level, listings::accept);
  }

  @Override
  public void addOverworldSpawn(
      MobCategory category, EntityType<?> type, int weight, int minCount, int maxCount) {
    BiomeModifications.addSpawn(
        BiomeSelectors.foundInOverworld(), category, type, weight, minCount, maxCount);
  }

  @Override
  public void addRegionalBiomeFeatures(
      Collection<ResourceLocation> removedFeatures,
      ResourceKey<PlacedFeature> oreFeature,
      ResourceKey<PlacedFeature> cropFeature) {
    BiomeModifications.create(OverworldOdds.id("regional_resources"))
        .add(
            ModificationPhase.REMOVALS,
            BiomeSelectors.foundInOverworld().or(BiomeSelectors.foundInTheNether()),
            context -> removeFeatures(context, removedFeatures))
        .add(
            ModificationPhase.ADDITIONS,
            BiomeSelectors.foundInOverworld().or(BiomeSelectors.foundInTheNether()),
            context ->
                context
                    .getGenerationSettings()
                    .addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, oreFeature))
        .add(
            ModificationPhase.ADDITIONS,
            BiomeSelectors.foundInOverworld(),
            context ->
                context
                    .getGenerationSettings()
                    .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, cropFeature));
  }

  private static void removeFeatures(
      BiomeModificationContext context, Collection<ResourceLocation> removedFeatures) {
    for (ResourceLocation location : removedFeatures) {
      context
          .getGenerationSettings()
          .removeFeature(ResourceKey.create(Registries.PLACED_FEATURE, location));
    }
  }

  @Override
  public void registerCommands(Consumer<CommandDispatcher<CommandSourceStack>> commands) {
    CommandRegistrationCallback.EVENT.register(
        (dispatcher, registryAccess, environment) -> commands.accept(dispatcher));
  }

  @Override
  public void onServerLevelTick(Consumer<ServerLevel> listener) {
    ServerTickEvents.END_WORLD_TICK.register(listener::accept);
  }

  @Override
  public void onAfterKilledOtherEntity(AfterKilledOther listener) {
    ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register(
        (level, killer, killed) -> listener.afterKilled(level, killer, killed));
  }

  @Override
  public <T extends Entity> void registerEntityRenderer(
      EntityType<? extends T> type, EntityRendererProvider<T> provider) {
    EntityRendererRegistry.register(type, provider);
  }

  @Override
  public void registerModelLayer(
      ModelLayerLocation location, Supplier<LayerDefinition> definition) {
    EntityModelLayerRegistry.registerModelLayer(location, definition::get);
  }

  /** Fabric's data pack condition {@code overworldodds:feature_enabled}. */
  public record FabricFeatureCondition(String feature) implements ResourceCondition {
    public static final MapCodec<FabricFeatureCondition> CODEC =
        RecordCodecBuilder.mapCodec(instance -> instance
            .group(Codec.STRING.fieldOf("feature").forGetter(FabricFeatureCondition::feature))
            .apply(instance, FabricFeatureCondition::new));

    public static final ResourceConditionType<FabricFeatureCondition> TYPE =
        ResourceConditionType.create(OverworldOdds.id("feature_enabled"), CODEC);

    public static void register() {
      ResourceConditions.register(TYPE);
    }

    @Override
    public ResourceConditionType<?> getType() {
      return TYPE;
    }

    @Override
    public boolean test(@Nullable HolderLookup.Provider registries) {
      return FeatureEnabledCondition.enabled(feature);
    }
  }
}
