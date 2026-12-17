package dev.cjber.overworldodds.regionalresources;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.cjber.overworldodds.Feature;
import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.config.ConfigFile;
import dev.cjber.overworldodds.regionalresources.command.RegionalCommands;
import dev.cjber.overworldodds.regionalresources.item.ProspectorsCompassItem;
import dev.cjber.overworldodds.regionalresources.world.RegionalFeature;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.fabric.api.biome.v1.BiomeModificationContext;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/**
 * Locks configured ores and wild crops to seeded chunk regions, so each region is known for one
 * resource and larger clusters of it. Off by default: it replaces vanilla ore generation, which
 * nobody should lose by installing the mod for another feature.
 */
public final class RegionalResourcesFeature extends Feature<Settings> {
  public static final String ID = "regional_resources";
  public static final RegionalResourcesFeature INSTANCE = new RegionalResourcesFeature();

  public static final ResourceKey<PlacedFeature> REGIONAL_ORE_KEY =
      ResourceKey.create(Registries.PLACED_FEATURE, OverworldOdds.id("regional_ore"));
  public static final ResourceKey<PlacedFeature> REGIONAL_CROP_KEY =
      ResourceKey.create(Registries.PLACED_FEATURE, OverworldOdds.id("regional_crop"));

  public static final ResourceLocation PROSPECTORS_COMPASS_ID =
      OverworldOdds.id("prospectors_compass");
  public static final Item PROSPECTORS_COMPASS =
      new ProspectorsCompassItem(new Item.Properties().stacksTo(1));

  private RegionalResourcesFeature() {
    super(ID, false);
  }

  @Override
  public Settings defaults() {
    return Settings.defaults();
  }

  @Override
  public Settings parse(JsonObject section) {
    return Settings.parse(section);
  }

  @Override
  public JsonObject write(Settings config) {
    return Settings.write(config);
  }

  @Override
  public void register() {
    Registry.register(
        BuiltInRegistries.FEATURE,
        OverworldOdds.id("regional_ore"),
        new RegionalFeature(RegionalFeature.Kind.ORE));
    Registry.register(
        BuiltInRegistries.FEATURE,
        OverworldOdds.id("regional_crop"),
        new RegionalFeature(RegionalFeature.Kind.CROP));
    Registry.register(BuiltInRegistries.ITEM, PROSPECTORS_COMPASS_ID, PROSPECTORS_COMPASS);
  }

  @Override
  public void enable() {
    registerBiomeModifications();
    ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
        .register(entries -> entries.accept(PROSPECTORS_COMPASS));
    CommandRegistrationCallback.EVENT.register(
        (dispatcher, registryAccess, environment) -> RegionalCommands.register(dispatcher));
  }

  private void registerBiomeModifications() {
    BiomeModifications.create(OverworldOdds.id("regional_resources"))
        .add(
            ModificationPhase.REMOVALS,
            BiomeSelectors.foundInOverworld().or(BiomeSelectors.foundInTheNether()),
            this::removeReplacedFeatures)
        .add(
            ModificationPhase.ADDITIONS,
            BiomeSelectors.foundInOverworld().or(BiomeSelectors.foundInTheNether()),
            context ->
                context
                    .getGenerationSettings()
                    .addFeature(GenerationStep.Decoration.UNDERGROUND_ORES, REGIONAL_ORE_KEY))
        .add(
            ModificationPhase.ADDITIONS,
            BiomeSelectors.foundInOverworld(),
            context ->
                context
                    .getGenerationSettings()
                    .addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, REGIONAL_CROP_KEY));
  }

  private void removeReplacedFeatures(BiomeModificationContext context) {
    for (ResourceConfig resource : config().resources) {
      for (String replaced : resource.replace) {
        ResourceLocation location = ResourceLocation.tryParse(replaced);
        if (location != null) {
          context
              .getGenerationSettings()
              .removeFeature(ResourceKey.create(Registries.PLACED_FEATURE, location));
        }
      }
    }
  }

  /**
   * Re-reads this feature's section of config/overworldodds.json for {@code /odds
   * regional_resources reload}. The switch is left alone because it only takes effect at start-up.
   */
  public boolean reloadConfig() {
    Path path = FabricLoader.getInstance().getConfigDir().resolve(ConfigFile.FILE_NAME);
    try {
      JsonObject root = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
      var section = root.get(ID);
      Settings loaded =
          Settings.parse(
              section != null && section.isJsonObject()
                  ? section.getAsJsonObject()
                  : new JsonObject());
      setConfig(loaded);
      OverworldOdds.LOGGER.info(
          "Reloaded {} with {} regional resources", path, loaded.resources.size());
      return true;
    } catch (Exception exception) {
      OverworldOdds.LOGGER.error("Could not reload {}", path, exception);
      return false;
    }
  }
}
