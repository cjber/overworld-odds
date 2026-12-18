package dev.cjber.overworldodds.neoforge;

import dev.cjber.overworldodds.compat.Compat;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.config.FeatureEnabledCondition;
import dev.cjber.overworldodds.ghosts.PhaseGhostFeature;
import dev.cjber.overworldodds.ghosts.entity.ModEntities;
import dev.cjber.overworldodds.platform.Platform;
import dev.cjber.overworldodds.regionalresources.RegionalResourcesFeature;
import dev.cjber.overworldodds.regionalresources.ResourceConfig;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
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
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.StructureType;
//? if <26.4.1 {
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;
//?}
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
//? if >=26.4.1 {
/*import net.minecraft.client.core.registries.ClientRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
*///?}
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
//? if <26.4.1 {
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
//?}
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jetbrains.annotations.Nullable;

/** NeoForge implementation of the loader surface. */
public final class NeoForgePlatform implements Platform {
  private final DeferredRegister<Item> items;
  private final DeferredRegister<Block> blocks;
  private final DeferredRegister<EntityType<?>> entityTypes;
//? if >=26.4.1 {
/*  private final DeferredRegister<MapCodec<? extends StructurePlacement>> structurePlacements;
*///?} else {
  private final DeferredRegister<StructurePlacementType<?>> structurePlacements;
//?}
  private final DeferredRegister<StructureType<?>> structureTypes;
//? if >=26.4.1 {
/*  private final DeferredRegister<MapCodec<? extends Feature>> featureTypes;
*///?} else {
  private final DeferredRegister<Feature<?>> features;
//?}
  private final DeferredRegister<net.minecraft.world.entity.ai.village.poi.PoiType> poiTypes;
  private final DeferredRegister<VillagerProfession> professions;
  private final DeferredRegister<CreativeModeTab> creativeTabs;
  private final DeferredRegister<MapCodec<? extends ICondition>> conditionCodecs;
  private final DeferredRegister<MapCodec<? extends BiomeModifier>> biomeModifierCodecs;

  private record AttributeRegistration(
      Supplier<EntityType<? extends LivingEntity>> type,
      Supplier<AttributeSupplier.Builder> attributes) {}

  private final List<AttributeRegistration> attributes = new ArrayList<>();
  private final Map<ResourceKey<CreativeModeTab>, List<Consumer<CreativeTabEntries>>> tabEntries =
      new HashMap<>();
//? if <26.4.1 {
  private final List<OfferRegistration> offers = new ArrayList<>();
//?}
  private final List<Consumer<CommandDispatcher<CommandSourceStack>>> commands = new ArrayList<>();
  private final List<Consumer<ServerLevel>> ticks = new ArrayList<>();
  private final List<AfterKilledOther> afterKills = new ArrayList<>();
//? if <26.4.1 {
  private final List<Consumer<EntityRenderersEvent.RegisterRenderers>> renderers =
      new ArrayList<>();
//?}
  private final List<Consumer<EntityRenderersEvent.RegisterLayerDefinitions>> layers =
      new ArrayList<>();
  private final IEventBus modBus;

//? if <26.4.1 {
  private record OfferRegistration(
//? if >=1.21.11 {
      ResourceKey<VillagerProfession> profession,
//?} else {
/*      VillagerProfession profession,
*///?}
      int level,
      Consumer<List<VillagerTrades.ItemListing>> listener) {}
//?}

  public NeoForgePlatform(IEventBus modBus) {
    this.modBus = modBus;
    items = DeferredRegister.create(Registries.ITEM, OverworldOdds.MOD_ID);
    blocks = DeferredRegister.create(Registries.BLOCK, OverworldOdds.MOD_ID);
    entityTypes = DeferredRegister.create(Registries.ENTITY_TYPE, OverworldOdds.MOD_ID);
    structurePlacements =
        DeferredRegister.create(Registries.STRUCTURE_PLACEMENT, OverworldOdds.MOD_ID);
    structureTypes = DeferredRegister.create(Registries.STRUCTURE_TYPE, OverworldOdds.MOD_ID);
//? if >=26.4.1 {
/*    featureTypes = DeferredRegister.create(Registries.FEATURE_TYPE, OverworldOdds.MOD_ID);
*///?} else {
    features = DeferredRegister.create(Registries.FEATURE, OverworldOdds.MOD_ID);
//?}
    poiTypes =
        DeferredRegister.create(Registries.POINT_OF_INTEREST_TYPE, OverworldOdds.MOD_ID);
    professions =
        DeferredRegister.create(Registries.VILLAGER_PROFESSION, OverworldOdds.MOD_ID);
    creativeTabs = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, OverworldOdds.MOD_ID);
    conditionCodecs =
        DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, OverworldOdds.MOD_ID);
    biomeModifierCodecs =
        DeferredRegister.create(
            NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, OverworldOdds.MOD_ID);

    for (DeferredRegister<?> register :
        List.of(
            items,
            blocks,
            entityTypes,
            structurePlacements,
            structureTypes,
//? if >=26.4.1 {
/*            featureTypes,
*///?} else {
            features,
//?}
            poiTypes,
            professions,
            creativeTabs,
            conditionCodecs,
            biomeModifierCodecs)) {
      register.register(modBus);
    }

    biomeModifierCodecs.register("config", () -> ConfigBiomeModifier.CODEC);

    modBus.addListener(
        EntityAttributeCreationEvent.class,
        event ->
            attributes.forEach(
                registration ->
                    event.put(
                        registration.type().get(), registration.attributes().get().build())));
    modBus.addListener(
        BuildCreativeModeTabContentsEvent.class,
        event -> {
          for (Consumer<CreativeTabEntries> modifier :
              tabEntries.getOrDefault(event.getTabKey(), List.of())) {
            modifier.accept(
                new CreativeTabEntries() {
                  @Override
                  public void accept(Item item) {
                    event.accept(
                        new ItemStack(item), CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
                  }
                });
          }
        });
//? if <26.4.1 {
    NeoForge.EVENT_BUS.addListener(
        VillagerTradesEvent.class,
        event -> {
          for (OfferRegistration registration : offers) {
            if (registration.profession() == event.getType()) {
              List<VillagerTrades.ItemListing> listings =
                  event.getTrades().get(registration.level());
              if (listings != null) {
                registration.listener().accept(listings);
              }
            }
          }
        });
//?}
    NeoForge.EVENT_BUS.addListener(
        RegisterCommandsEvent.class,
        event -> commands.forEach(command -> command.accept(event.getDispatcher())));
    NeoForge.EVENT_BUS.addListener(
        LevelTickEvent.Post.class,
        event -> {
          if (event.getLevel() instanceof ServerLevel level) {
            ticks.forEach(tick -> tick.accept(level));
          }
        });
    // Fabric's after-kill hook runs once the killer's killedEntity has returned, just before the
    // loot drops. LivingDropsEvent fires at that point; LivingDeathEvent fires before die() checks
    // isRemoved(), so a victim converted there would skip its kill credit and loot.
    NeoForge.EVENT_BUS.addListener(
        LivingDropsEvent.class,
        event -> {
          Entity killer = event.getSource().getEntity();
          if (killer != null && event.getEntity().level() instanceof ServerLevel level) {
            afterKills.forEach(afterKill -> afterKill.afterKilled(level, killer, event.getEntity()));
          }
        });
  }

  @Override
  public Path configDir() {
    return FMLPaths.CONFIGDIR.get();
  }

  @Override
  public <T extends Item> void registerItem(Identifier id, Supplier<T> item) {
    items.register(id.getPath(), item);
  }

  @Override
  public SpawnEggItem spawnEgg(
      Supplier<? extends EntityType<? extends Mob>> type,
      Supplier<Item.Properties> properties,
      int primaryColor,
      int secondaryColor) {
//? if <1.21.11 {
/*    return new net.neoforged.neoforge.common.DeferredSpawnEggItem(
        type, primaryColor, secondaryColor, properties.get());
*///?} else {
    return new SpawnEggItem(Compat.spawnEgg(properties.get(), type.get()));
//?}
  }

  @Override
  public <T extends Block> void registerBlock(Identifier id, Supplier<T> block) {
    blocks.register(id.getPath(), block);
  }

  @Override
  public <T extends Entity> void registerEntityType(
      Identifier id, Supplier<EntityType<T>> type) {
    entityTypes.register(id.getPath(), type);
  }

//? if >=26.4.1 {
/*  @Override
  public void registerStructurePlacement(
      Identifier id, MapCodec<? extends StructurePlacement> codec) {
    structurePlacements.register(id.getPath(), () -> codec);
  }
*///?} else {
  @Override
  public void registerStructurePlacement(Identifier id, StructurePlacementType<?> type) {
    structurePlacements.register(id.getPath(), () -> type);
  }
//?}

  @Override
  public void registerStructureType(Identifier id, StructureType<?> type) {
    structureTypes.register(id.getPath(), () -> type);
  }

//? if >=26.4.1 {
/*  @Override
  public void registerFeature(Identifier id, Feature feature) {
    featureTypes.register(id.getPath(), feature::codec);
  }
*///?} else {
  @Override
  public void registerFeature(Identifier id, Feature<?> feature) {
    features.register(id.getPath(), () -> feature);
  }
//?}

  @Override
  public void registerPoi(
      Identifier id, int maxTickets, int validRange, Supplier<? extends Block> block) {
    poiTypes.register(
        id.getPath(),
        () -> {
          Set<BlockState> states = new HashSet<>();
          states.addAll(block.get().getStateDefinition().getPossibleStates());
          return new net.minecraft.world.entity.ai.village.poi.PoiType(
              states, maxTickets, validRange);
        });
  }

  @Override
  public void registerProfession(Identifier id, VillagerProfession profession) {
    professions.register(id.getPath(), () -> profession);
  }

  @Override
  public void registerCreativeTab(Identifier id, Component title, Supplier<ItemStack> icon) {
    creativeTabs.register(
        id.getPath(), () -> CreativeModeTab.builder().title(title).icon(icon).build());
  }

  @Override
  public void registerAttributes(
      Supplier<EntityType<? extends LivingEntity>> type,
      Supplier<AttributeSupplier.Builder> attributes) {
    this.attributes.add(new AttributeRegistration(type, attributes));
  }

  @Override
  public void registerFeatureCondition() {
    conditionCodecs.register("feature_enabled", () -> FeatureCondition.CODEC);
  }

  @Override
  public void modifyCreativeTab(
      ResourceKey<CreativeModeTab> tab, Consumer<CreativeTabEntries> modifier) {
    tabEntries.computeIfAbsent(tab, key -> new ArrayList<>()).add(modifier);
  }

//? if <26.4.1 {
//? if >=1.21.11 {
  @Override
  public void registerVillagerOffers(
      ResourceKey<VillagerProfession> profession,
      int level,
      Consumer<List<VillagerTrades.ItemListing>> listings) {
    offers.add(new OfferRegistration(profession, level, listings));
  }
//?} else {
/*  @Override
  public void registerVillagerOffers(
      VillagerProfession profession,
      int level,
      Consumer<List<VillagerTrades.ItemListing>> listings) {
    offers.add(new OfferRegistration(profession, level, listings));
  }
*///?}
//?}

  @Override
  public void addOverworldSpawn(
      MobCategory category, EntityType<?> type, int weight, int minCount, int maxCount) {
    // Applied by the config biome modifier in data/overworldodds/neoforge/biome_modifier.
  }

  @Override
  public void addRegionalBiomeFeatures(
      Collection<Identifier> removedFeatures,
      ResourceKey<PlacedFeature> oreFeature,
      ResourceKey<PlacedFeature> cropFeature) {
    // Applied by the config biome modifier in data/overworldodds/neoforge/biome_modifier.
  }

  @Override
  public void registerCommands(Consumer<CommandDispatcher<CommandSourceStack>> commands) {
    this.commands.add(commands);
  }

  @Override
  public void onServerLevelTick(Consumer<ServerLevel> listener) {
    ticks.add(listener);
  }

  @Override
  public void onAfterKilledOtherEntity(AfterKilledOther listener) {
    afterKills.add(listener);
  }

  @Override
  public <T extends Entity> void registerEntityRenderer(
      Supplier<EntityType<? extends T>> type, EntityRendererProvider<T> provider) {
//? if >=26.4.1 {
/*    modBus.addListener(
        RegisterEvent.class,
        event ->
            event.register(
                ClientRegistries.ENTITY_RENDERER,
                helper ->
                    helper.register(
                        net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(
                            type.get()),
                        provider)));
*///?} else {
    renderers.add(event -> event.registerEntityRenderer(type.get(), provider));
//?}
  }

  @Override
  public void registerModelLayer(
      ModelLayerLocation location, Supplier<LayerDefinition> definition) {
    layers.add(event -> event.registerLayerDefinition(location, definition));
  }

//? if <26.4.1 {
  List<Consumer<EntityRenderersEvent.RegisterRenderers>> renderers() {
    return renderers;
  }
//?}

  List<Consumer<EntityRenderersEvent.RegisterLayerDefinitions>> layers() {
    return layers;
  }

  /** NeoForge's data pack condition {@code overworldodds:feature_enabled}. */
  public record FeatureCondition(String feature) implements ICondition {
    public static final MapCodec<FeatureCondition> CODEC =
        RecordCodecBuilder.mapCodec(instance -> instance
            .group(Codec.STRING.fieldOf("feature").forGetter(FeatureCondition::feature))
            .apply(instance, FeatureCondition::new));

    @Override
    public boolean test(ICondition.IContext context) {
      return FeatureEnabledCondition.enabled(feature);
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
      return CODEC;
    }
  }

  /**
   * The one biome modifier codec: it applies the config-driven spawns, regional features and
   * feature removal, so switching a feature or changing its settings takes effect at the next
   * world load.
   */
  public record ConfigBiomeModifier(
      HolderSet<Biome> biomes,
      String goal,
      Optional<HolderSet<PlacedFeature>> features,
      Optional<GenerationStep.Decoration> step)
      implements BiomeModifier {
    public static final MapCodec<ConfigBiomeModifier> CODEC =
        RecordCodecBuilder.mapCodec(instance -> instance
            .group(
                Biome.LIST_CODEC.fieldOf("biomes").forGetter(ConfigBiomeModifier::biomes),
                Codec.STRING.fieldOf("goal").forGetter(ConfigBiomeModifier::goal),
                PlacedFeature.LIST_CODEC.optionalFieldOf("features")
                    .forGetter(ConfigBiomeModifier::features),
                GenerationStep.Decoration.CODEC.optionalFieldOf("step")
                    .forGetter(ConfigBiomeModifier::step))
            .apply(instance, ConfigBiomeModifier::new));

//? if >=26.4.1 {
/*    @Override
    public void modify(
        net.minecraft.core.RegistryAccess registryAccess,
        Holder<Biome> biome,
        Phase phase,
        ModifiableBiomeInfo.BiomeInfo.Builder builder) {
*///?} else {
    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
//?}
      if (!biomes.contains(biome)) {
        return;
      }
      switch (goal) {
        case "ghosts" -> {
          if (phase == Phase.ADD
              && PhaseGhostFeature.INSTANCE.enabled()
              && PhaseGhostFeature.settings().naturalSpawns
              && PhaseGhostFeature.settings().spawnWeight > 0
              && ModEntities.GHOST != null) {
//? if >=26.4.1 {
/*            builder
                .getMobSpawnSettings()
                .getSpawner(MobCategory.AMBIENT)
                .add(
                    new MobSpawnSettings.SpawnerData(
                        ModEntities.GHOST, net.minecraft.util.valueproviders.ConstantInt.of(1)),
                    PhaseGhostFeature.settings().spawnWeight);
*///?} else if >=1.21.11 {
            builder
                .getMobSpawnSettings()
                .addSpawn(
                    MobCategory.AMBIENT,
                    PhaseGhostFeature.settings().spawnWeight,
                    new MobSpawnSettings.SpawnerData(ModEntities.GHOST, 1, 1));
//?} else {
/*            builder
                .getMobSpawnSettings()
                .addSpawn(
                    MobCategory.AMBIENT,
                    new MobSpawnSettings.SpawnerData(
                        ModEntities.GHOST, PhaseGhostFeature.settings().spawnWeight, 1, 1));
*///?}
          }
        }
        case "features" -> {
          if (phase == Phase.ADD
              && RegionalResourcesFeature.INSTANCE.enabled()
              && features.isPresent()
              && step.isPresent()) {
            for (Holder<PlacedFeature> feature : features.get()) {
              builder.getGenerationSettings().addFeature(step.get(), feature);
            }
          }
        }
        case "remove" -> {
          if (phase == Phase.REMOVE && RegionalResourcesFeature.INSTANCE.enabled()) {
            Set<Identifier> removed = new HashSet<>();
            for (ResourceConfig resource : RegionalResourcesFeature.INSTANCE.config().resources) {
              for (String replaced : resource.replace) {
                Identifier id = Identifier.tryParse(replaced);
                if (id != null) {
                  removed.add(id);
                }
              }
            }
            if (!removed.isEmpty()) {
              for (GenerationStep.Decoration decoration : GenerationStep.Decoration.values()) {
                builder
                    .getGenerationSettings()
                    .getFeatures(decoration)
                    .removeIf(
                        holder ->
                            holder
                                .unwrapKey()
                                .map(key -> removed.contains(key.identifier()))
                                .orElse(false));
              }
            }
          }
        }
        default -> {}
      }
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() {
      return CODEC;
    }
  }

  @Override
  public void runAfterContentRegistered(Runnable action) {
    modBus.addListener(
        FMLCommonSetupEvent.class, event -> event.enqueueWork(action));
  }
}
