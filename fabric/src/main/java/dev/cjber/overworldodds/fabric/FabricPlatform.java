package dev.cjber.overworldodds.fabric;

import dev.cjber.overworldodds.compat.Compat;
import com.mojang.brigadier.CommandDispatcher;
//? if >=1.21 {
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
//?} else {
/*import net.minecraft.util.GsonHelper;
*///?}
import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.config.FeatureEnabledCondition;
import dev.cjber.overworldodds.platform.Platform;
import java.nio.file.Path;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.biome.v1.BiomeModificationContext;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
//? if >=26.4.1 {
/*import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
*///?} else {
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.fabricmc.fabric.api.object.builder.v1.world.poi.PointOfInterestHelper;
//?}
//? if >=1.21.11 {
import net.minecraft.client.renderer.entity.EntityRenderers;
//?} else {
/*import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
*///?}
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
//? if >=1.21 {
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
//?}
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
//? if >=1.21.11 {
import net.minecraft.resources.RegistryOps;
//?} else if >=1.21 {
/*import net.minecraft.core.HolderLookup;
*///?}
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
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
//? if <26.4.1 {
import net.minecraft.world.entity.npc.villager.VillagerTrades;
//?}
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
//? if <26.4.1 {
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;
//?}
import org.jetbrains.annotations.Nullable;

/** Fabric implementation of the loader surface. */
public final class FabricPlatform implements Platform {
  @Override
  public Path configDir() {
    return FabricLoader.getInstance().getConfigDir();
  }

  @Override
  public <T extends Item> void registerItem(Identifier id, Supplier<T> item) {
    Registry.register(BuiltInRegistries.ITEM, id, item.get());
  }

  @Override
  public SpawnEggItem spawnEgg(
      Supplier<? extends EntityType<? extends Mob>> type,
      Supplier<Item.Properties> properties,
      int primaryColor,
      int secondaryColor) {
//? if >=1.21.11 {
    return new SpawnEggItem(Compat.spawnEgg(properties.get(), type.get()));
//?} else {
/*    return new SpawnEggItem(type.get(), primaryColor, secondaryColor, properties.get());
*///?}
  }

  @Override
  public <T extends Block> void registerBlock(Identifier id, Supplier<T> block) {
    Registry.register(BuiltInRegistries.BLOCK, id, block.get());
  }

  @Override
  public <T extends Entity> void registerEntityType(
      Identifier id, Supplier<EntityType<T>> type) {
    Registry.register(BuiltInRegistries.ENTITY_TYPE, id, type.get());
  }

//? if >=26.4.1 {
/*  @Override
  public void registerStructurePlacement(
      Identifier id, MapCodec<? extends StructurePlacement> codec) {
    Registry.register(BuiltInRegistries.STRUCTURE_PLACEMENT, id, codec);
  }
*///?} else {
  @Override
  public void registerStructurePlacement(Identifier id, StructurePlacementType<?> type) {
    Registry.register(BuiltInRegistries.STRUCTURE_PLACEMENT, id, type);
  }
//?}

  @Override
  public void registerStructureType(Identifier id, StructureType<?> type) {
    Registry.register(BuiltInRegistries.STRUCTURE_TYPE, id, type);
  }

//? if >=26.4.1 {
/*  @Override
  public void registerFeature(Identifier id, Feature feature) {
    Registry.register(BuiltInRegistries.FEATURE_TYPE, id, feature.codec());
  }
*///?} else {
  @Override
  public void registerFeature(Identifier id, Feature<?> feature) {
    Registry.register(BuiltInRegistries.FEATURE, id, feature);
  }
//?}

//? if >=26.4.1 {
/*  @Override
  public void registerPoi(
      Identifier id, int maxTickets, int validRange, Supplier<? extends Block> block) {
    Set<BlockState> states = new HashSet<>();
    states.addAll(block.get().getStateDefinition().getPossibleStates());
    Registry.register(
        BuiltInRegistries.POINT_OF_INTEREST_TYPE,
        id,
        new PoiType(states, maxTickets, validRange));
  }
*///?} else {
  @Override
  public void registerPoi(
      Identifier id, int maxTickets, int validRange, Supplier<? extends Block> block) {
    PointOfInterestHelper.register(id, maxTickets, validRange, block.get());
  }
//?}

  @Override
  public void registerProfession(Identifier id, VillagerProfession profession) {
    Registry.register(BuiltInRegistries.VILLAGER_PROFESSION, id, profession);
  }

  @Override
  public void registerCreativeTab(
      Identifier id, Component title, Supplier<ItemStack> icon) {
//? if >=26.4.1 {
/*    Registry.register(
        BuiltInRegistries.CREATIVE_MODE_TAB,
        id,
        FabricCreativeModeTab.builder().title(title).icon(icon).build());
*///?} else {
    Registry.register(
        BuiltInRegistries.CREATIVE_MODE_TAB,
        id,
        FabricItemGroup.builder().title(title).icon(icon).build());
//?}
  }

  @Override
  public void registerAttributes(
      Supplier<EntityType<? extends LivingEntity>> type,
      Supplier<AttributeSupplier.Builder> attributes) {
    FabricDefaultAttributeRegistry.register(type.get(), attributes.get());
  }

  @Override
  public void registerFeatureCondition() {
    registerCondition();
  }

  @Override
  public void modifyCreativeTab(
      ResourceKey<CreativeModeTab> tab, Consumer<CreativeTabEntries> modifier) {
//? if >=26.4.1 {
/*    CreativeModeTabEvents.modifyOutputEvent(tab)
        .register(
            output ->
                modifier.accept(
                    new CreativeTabEntries() {
                      @Override
                      public void accept(Item item) {
                        output.accept(
                            new ItemStack(item),
                            CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
                      }
                    }));
*///?} else {
    ItemGroupEvents.modifyEntriesEvent(tab)
        .register(entries -> modifier.accept(items -> entries.accept(items)));
//?}
  }

//? if <26.4.1 {
//? if >=1.21.11 {
  @Override
  public void registerVillagerOffers(
      ResourceKey<VillagerProfession> profession,
      int level,
      Consumer<List<VillagerTrades.ItemListing>> listings) {
    TradeOfferHelper.registerVillagerOffers(profession, level, listings::accept);
  }
//?} else {
/*  @Override
  public void registerVillagerOffers(
      VillagerProfession profession,
      int level,
      Consumer<List<VillagerTrades.ItemListing>> listings) {
    TradeOfferHelper.registerVillagerOffers(profession, level, listings::accept);
  }
*///?}
//?}

  @Override
  public void addOverworldSpawn(
      MobCategory category, EntityType<?> type, int weight, int minCount, int maxCount) {
    BiomeModifications.addSpawn(
        BiomeSelectors.foundInOverworld(), category, type, weight, minCount, maxCount);
  }

  @Override
  public void addRegionalBiomeFeatures(
      Collection<Identifier> removedFeatures,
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
      BiomeModificationContext context, Collection<Identifier> removedFeatures) {
    for (Identifier location : removedFeatures) {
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
//? if >=26.4.1 {
/*    ServerTickEvents.END_LEVEL_TICK.register(listener::accept);
*///?} else {
    ServerTickEvents.END_WORLD_TICK.register(listener::accept);
//?}
  }

  @Override
  public void onAfterKilledOtherEntity(AfterKilledOther listener) {
//? if >=1.21.11 {
    ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register(
        (level, killer, killed, source) -> listener.afterKilled(level, killer, killed));
//?} else {
/*    ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register(
        (level, killer, killed) -> listener.afterKilled(level, killer, killed));
*///?}
  }

  @Override
  public <T extends Entity> void registerEntityRenderer(
      Supplier<EntityType<? extends T>> type, EntityRendererProvider<T> provider) {
//? if >=26.4.1 {
/*    EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, type.get(), provider);
*///?} else if >=1.21.11 {
    EntityRenderers.register(type.get(), provider);
//?} else {
/*    EntityRendererRegistry.register(type.get(), provider);
*///?}
  }

  @Override
  public void registerModelLayer(
      ModelLayerLocation location, Supplier<LayerDefinition> definition) {
//? if >=26.4.1 {
/*    ModelLayerRegistry.registerModelLayer(location, definition::get);
*///?} else {
    EntityModelLayerRegistry.registerModelLayer(location, definition::get);
//?}
  }

  private static void registerCondition() {
//? if >=1.21 {
    ResourceConditions.register(FabricFeatureCondition.TYPE);
//?} else {
/*    ResourceConditions.register(
        OverworldOdds.id("feature_enabled"),
        json -> FeatureEnabledCondition.enabled(GsonHelper.getAsString(json, "feature")));
*///?}
  }

//? if >=1.21 {
  /** Fabric's data pack condition {@code overworldodds:feature_enabled}. */
  public record FabricFeatureCondition(String feature) implements ResourceCondition {
    public static final MapCodec<FabricFeatureCondition> CODEC =
        RecordCodecBuilder.mapCodec(instance -> instance
            .group(Codec.STRING.fieldOf("feature").forGetter(FabricFeatureCondition::feature))
            .apply(instance, FabricFeatureCondition::new));

    public static final ResourceConditionType<FabricFeatureCondition> TYPE =
        ResourceConditionType.create(OverworldOdds.id("feature_enabled"), CODEC);

    @Override
    public ResourceConditionType<?> getType() {
      return TYPE;
    }

//? if >=26.4.1 {
/*    @Override
    public boolean test(net.minecraft.core.HolderGetter.Provider registries) {
*///?} else if >=1.21.11 {
    @Override
    public boolean test(RegistryOps.RegistryInfoLookup registries) {
//?} else if >=1.21 {
/*    @Override
    public boolean test(@Nullable HolderLookup.Provider registries) {
*///?}
      return FeatureEnabledCondition.enabled(feature);
    }
  }
//?}


  @Override
  public void runAfterContentRegistered(Runnable action) {
    action.run();
  }
}
