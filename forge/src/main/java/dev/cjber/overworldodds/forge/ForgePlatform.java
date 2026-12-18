package dev.cjber.overworldodds.forge;

import com.google.gson.JsonObject;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.serialization.Codec;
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
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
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
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.common.crafting.conditions.IConditionSerializer;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ModifiableBiomeInfo;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.village.VillagerTradesEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** Forge implementation of the loader surface. */
public final class ForgePlatform implements Platform {
  private final DeferredRegister<Item> items;
  private final DeferredRegister<Block> blocks;
  private final DeferredRegister<EntityType<?>> entityTypes;
  private final DeferredRegister<StructurePlacementType<?>> structurePlacements;
  private final DeferredRegister<StructureType<?>> structureTypes;
  private final DeferredRegister<Feature<?>> features;
  private final DeferredRegister<net.minecraft.world.entity.ai.village.poi.PoiType> poiTypes;
  private final DeferredRegister<VillagerProfession> professions;
  private final DeferredRegister<CreativeModeTab> creativeTabs;
  private final DeferredRegister<Codec<? extends BiomeModifier>> biomeModifierCodecs;

  private record AttributeRegistration(
      Supplier<EntityType<? extends LivingEntity>> type,
      Supplier<AttributeSupplier.Builder> attributes) {}

  private final List<AttributeRegistration> attributes = new ArrayList<>();
  private final Map<ResourceKey<CreativeModeTab>, List<Consumer<CreativeTabEntries>>> tabEntries =
      new HashMap<>();
  private final List<OfferRegistration> offers = new ArrayList<>();
  private final List<Consumer<CommandDispatcher<CommandSourceStack>>> commands = new ArrayList<>();
  private final List<Consumer<ServerLevel>> ticks = new ArrayList<>();
  private final List<AfterKilledOther> afterKills = new ArrayList<>();
  private final List<Consumer<EntityRenderersEvent.RegisterRenderers>> renderers =
      new ArrayList<>();
  private final IEventBus modBus;
  private final List<Consumer<EntityRenderersEvent.RegisterLayerDefinitions>> layers =
      new ArrayList<>();

  private record OfferRegistration(
      VillagerProfession profession,
      int level,
      Consumer<List<VillagerTrades.ItemListing>> listener) {}

  public ForgePlatform(IEventBus modBus) {
    this.modBus = modBus;
    items = DeferredRegister.create(ForgeRegistries.ITEMS, OverworldOdds.MOD_ID);
    blocks = DeferredRegister.create(ForgeRegistries.BLOCKS, OverworldOdds.MOD_ID);
    entityTypes = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, OverworldOdds.MOD_ID);
    structurePlacements =
        DeferredRegister.create(Registries.STRUCTURE_PLACEMENT, OverworldOdds.MOD_ID);
    structureTypes = DeferredRegister.create(Registries.STRUCTURE_TYPE, OverworldOdds.MOD_ID);
    features = DeferredRegister.create(ForgeRegistries.FEATURES, OverworldOdds.MOD_ID);
    poiTypes = DeferredRegister.create(ForgeRegistries.POI_TYPES, OverworldOdds.MOD_ID);
    professions =
        DeferredRegister.create(ForgeRegistries.VILLAGER_PROFESSIONS, OverworldOdds.MOD_ID);
    creativeTabs = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, OverworldOdds.MOD_ID);
    biomeModifierCodecs =
        DeferredRegister.create(
            ForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, OverworldOdds.MOD_ID);

    for (DeferredRegister<?> register :
        List.of(
            items,
            blocks,
            entityTypes,
            structurePlacements,
            structureTypes,
            features,
            poiTypes,
            professions,
            creativeTabs,
            biomeModifierCodecs)) {
      register.register(modBus);
    }

    biomeModifierCodecs.register("config", () -> ConfigBiomeModifier.CODEC);

    modBus.addListener((EntityAttributeCreationEvent event) ->
        attributes.forEach(registration ->
            event.put(registration.type().get(), registration.attributes().get().build())));
    modBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
      for (Consumer<CreativeTabEntries> modifier :
          tabEntries.getOrDefault(event.getTabKey(), List.of())) {
        modifier.accept(item -> event.accept(() -> item));
      }
    });
    MinecraftForge.EVENT_BUS.addListener((VillagerTradesEvent event) -> {
      for (OfferRegistration registration : offers) {
        if (registration.profession() == event.getType()) {
          List<VillagerTrades.ItemListing> listings = event.getTrades().get(registration.level());
          if (listings != null) {
            registration.listener().accept(listings);
          }
        }
      }
    });
    MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent event) ->
        commands.forEach(command -> command.accept(event.getDispatcher())));
    MinecraftForge.EVENT_BUS.addListener((TickEvent.LevelTickEvent event) -> {
      if (event.phase == TickEvent.Phase.END && event.level instanceof ServerLevel level) {
        ticks.forEach(tick -> tick.accept(level));
      }
    });
    // Fabric's after-kill hook runs once the killer's killedEntity has returned, just before the
    // loot drops. LivingDropsEvent fires at that point; LivingDeathEvent fires before die() checks
    // isRemoved(), so a victim converted there would skip its kill credit and loot.
    MinecraftForge.EVENT_BUS.addListener((LivingDropsEvent event) -> {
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
  public <T extends Item> void registerItem(ResourceLocation id, Supplier<T> item) {
    items.register(id.getPath(), item);
  }

  @Override
  public SpawnEggItem spawnEgg(
      Supplier<? extends EntityType<? extends Mob>> type,
      Supplier<Item.Properties> properties,
      int primaryColor,
      int secondaryColor) {
    return new net.minecraftforge.common.ForgeSpawnEggItem(
        type, primaryColor, secondaryColor, properties.get());
  }

  @Override
  public <T extends Block> void registerBlock(ResourceLocation id, Supplier<T> block) {
    blocks.register(id.getPath(), block);
  }

  @Override
  public <T extends Entity> void registerEntityType(
      ResourceLocation id, Supplier<EntityType<T>> type) {
    entityTypes.register(id.getPath(), type);
  }

  @Override
  public void registerStructurePlacement(ResourceLocation id, StructurePlacementType<?> type) {
    structurePlacements.register(id.getPath(), () -> type);
  }

  @Override
  public void registerStructureType(ResourceLocation id, StructureType<?> type) {
    structureTypes.register(id.getPath(), () -> type);
  }

  @Override
  public void registerFeature(ResourceLocation id, Feature<?> feature) {
    features.register(id.getPath(), () -> feature);
  }

  @Override
  public void registerPoi(
      ResourceLocation id, int maxTickets, int validRange, Supplier<? extends Block> block) {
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
  public void registerProfession(ResourceLocation id, VillagerProfession profession) {
    professions.register(id.getPath(), () -> profession);
  }

  @Override
  public void registerCreativeTab(ResourceLocation id, Component title, Supplier<ItemStack> icon) {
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
    CraftingHelper.register(new FeatureCondition.Serializer());
  }

  @Override
  public void modifyCreativeTab(
      ResourceKey<CreativeModeTab> tab, Consumer<CreativeTabEntries> modifier) {
    tabEntries.computeIfAbsent(tab, key -> new ArrayList<>()).add(modifier);
  }

  @Override
  public void registerVillagerOffers(
      VillagerProfession profession,
      int level,
      Consumer<List<VillagerTrades.ItemListing>> listings) {
    offers.add(new OfferRegistration(profession, level, listings));
  }

  @Override
  public void addOverworldSpawn(
      MobCategory category, EntityType<?> type, int weight, int minCount, int maxCount) {
    // Applied by the config biome modifier in data/overworldodds/forge/biome_modifier.
  }

  @Override
  public void addRegionalBiomeFeatures(
      Collection<ResourceLocation> removedFeatures,
      ResourceKey<PlacedFeature> oreFeature,
      ResourceKey<PlacedFeature> cropFeature) {
    // Applied by the config biome modifier in data/overworldodds/forge/biome_modifier.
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
    renderers.add(event -> event.registerEntityRenderer(type.get(), provider));
  }

  @Override
  public void registerModelLayer(
      ModelLayerLocation location, Supplier<LayerDefinition> definition) {
    layers.add(event -> event.registerLayerDefinition(location, definition));
  }

  List<Consumer<EntityRenderersEvent.RegisterRenderers>> renderers() {
    return renderers;
  }

  List<Consumer<EntityRenderersEvent.RegisterLayerDefinitions>> layers() {
    return layers;
  }

  /** Forge's data pack condition {@code overworldodds:feature_enabled}. */
  public record FeatureCondition(String feature) implements ICondition {
    public static final ResourceLocation ID = OverworldOdds.id("feature_enabled");

    @Override
    public ResourceLocation getID() {
      return ID;
    }

    @Override
    public boolean test(IContext context) {
      return FeatureEnabledCondition.enabled(feature);
    }

    public static final class Serializer implements IConditionSerializer<FeatureCondition> {
      @Override
      public void write(JsonObject json, FeatureCondition condition) {
        json.addProperty("feature", condition.feature());
      }

      @Override
      public FeatureCondition read(JsonObject json) {
        return new FeatureCondition(GsonHelper.getAsString(json, "feature"));
      }

      @Override
      public ResourceLocation getID() {
        return FeatureCondition.ID;
      }
    }
  }

  /** The one biome modifier codec, driven by the live config. */
  public record ConfigBiomeModifier(
      HolderSet<Biome> biomes,
      String goal,
      Optional<HolderSet<PlacedFeature>> features,
      Optional<GenerationStep.Decoration> step)
      implements BiomeModifier {
    public static final Codec<ConfigBiomeModifier> CODEC =
        RecordCodecBuilder.create(instance ->
            instance
                .group(
                    Biome.LIST_CODEC.fieldOf("biomes").forGetter(ConfigBiomeModifier::biomes),
                    Codec.STRING.fieldOf("goal").forGetter(ConfigBiomeModifier::goal),
                    PlacedFeature.LIST_CODEC
                        .optionalFieldOf("features")
                        .forGetter(ConfigBiomeModifier::features),
                    GenerationStep.Decoration.CODEC
                        .optionalFieldOf("step")
                        .forGetter(ConfigBiomeModifier::step))
                .apply(instance, ConfigBiomeModifier::new));

    @Override
    public void modify(
        Holder<Biome> biome,
        BiomeModifier.Phase phase,
        ModifiableBiomeInfo.BiomeInfo.Builder builder) {
      if (!biomes.contains(biome)) {
        return;
      }
      switch (goal) {
        case "ghosts" -> {
          if (phase == BiomeModifier.Phase.ADD
              && PhaseGhostFeature.INSTANCE.enabled()
              && PhaseGhostFeature.settings().naturalSpawns
              && PhaseGhostFeature.settings().spawnWeight > 0
              && ModEntities.GHOST != null) {
            builder
                .getMobSpawnSettings()
                .addSpawn(
                    MobCategory.AMBIENT,
                    new MobSpawnSettings.SpawnerData(
                        ModEntities.GHOST, PhaseGhostFeature.settings().spawnWeight, 1, 1));
          }
        }
        case "features" -> {
          if (phase == BiomeModifier.Phase.ADD
              && RegionalResourcesFeature.INSTANCE.enabled()
              && features.isPresent()
              && step.isPresent()) {
            for (Holder<PlacedFeature> feature : features.get()) {
              builder.getGenerationSettings().addFeature(step.get(), feature);
            }
          }
        }
        case "remove" -> {
          if (phase == BiomeModifier.Phase.REMOVE && RegionalResourcesFeature.INSTANCE.enabled()) {
            Set<ResourceLocation> removed = new HashSet<>();
            for (ResourceConfig resource : RegionalResourcesFeature.INSTANCE.config().resources) {
              for (String replaced : resource.replace) {
                ResourceLocation id = ResourceLocation.tryParse(replaced);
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
                    .removeIf(holder ->
                        holder
                            .unwrapKey()
                            .map(key -> removed.contains(key.location()))
                            .orElse(false));
              }
            }
          }
        }
        default -> {}
      }
    }

    @Override
    public Codec<? extends BiomeModifier> codec() {
      return CODEC;
    }
  }

  @Override
  public void runAfterContentRegistered(Runnable action) {
    modBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(action));
  }
}
