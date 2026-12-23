package dev.cjber.overworldodds.regionalresources;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.cjber.overworldodds.Feature;
import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.compat.Compat;
import dev.cjber.overworldodds.compat.Ids;
import dev.cjber.overworldodds.config.ConfigFile;
import dev.cjber.overworldodds.platform.Platform;
import dev.cjber.overworldodds.regionalresources.command.RegionalCommands;
import dev.cjber.overworldodds.regionalresources.item.ProspectorsCompassItem;
import dev.cjber.overworldodds.regionalresources.world.RegionalFeature;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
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

  /** The ore and deepslate ore of each metal vanilla also lays in large veins. */
  private static final List<Set<String>> VEIN_METALS =
      List.of(
          Set.of("minecraft:iron_ore", "minecraft:deepslate_iron_ore"),
          Set.of("minecraft:copper_ore", "minecraft:deepslate_copper_ore"));

  private static final ResourceKey<CreativeModeTab> TOOLS_TAB =
      ResourceKey.create(Registries.CREATIVE_MODE_TAB, Ids.minecraft("tools_and_utilities"));
  public static final Identifier PROSPECTORS_COMPASS_ID = OverworldOdds.id("prospectors_compass");
  public static Item PROSPECTORS_COMPASS;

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
    Platform.get()
        .registerFeature(
            OverworldOdds.id("regional_ore"), new RegionalFeature(RegionalFeature.Kind.ORE));
    Platform.get()
        .registerFeature(
            OverworldOdds.id("regional_crop"), new RegionalFeature(RegionalFeature.Kind.CROP));
    Platform.get().registerItem(PROSPECTORS_COMPASS_ID, RegionalResourcesFeature::createCompass);
  }

  private static Item createCompass() {
    return PROSPECTORS_COMPASS =
        new ProspectorsCompassItem(
            Compat.itemProperties(new Item.Properties().stacksTo(1), PROSPECTORS_COMPASS_ID));
  }

  @Override
  public void enable() {
    registerBiomeModifications();
    Platform.get().modifyCreativeTab(TOOLS_TAB, entries -> entries.accept(PROSPECTORS_COMPASS));
    Platform.get().registerCommands(RegionalCommands::register);
  }

  private void registerBiomeModifications() {
    List<Identifier> removed = new ArrayList<>();
    for (ResourceConfig resource : config().resources) {
      for (String replaced : resource.replace) {
        Identifier location = Identifier.tryParse(replaced);
        if (location != null) {
          removed.add(location);
        }
      }
    }
    Platform.get().addRegionalBiomeFeatures(removed, REGIONAL_ORE_KEY, REGIONAL_CROP_KEY);
  }

  /**
   * Whether vanilla's large veins of this ore stay off: the mode replaces the metal's vanilla
   * generation, and veins come from the noise settings, out of reach of biome modifications.
   */
  public boolean switchesOffVein(Block veinOre) {
    if (!enabled()) {
      return false;
    }
    String id = BuiltInRegistries.BLOCK.getKey(veinOre).toString();
    return VEIN_METALS.stream()
        .filter(metal -> metal.contains(id))
        .anyMatch(
            metal ->
                config().resources.stream()
                    .anyMatch(
                        resource ->
                            resource.isOre()
                                && ResourceConfig.OVERWORLD.equals(resource.dimension)
                                && !resource.replace.isEmpty()
                                && (metal.contains(resource.block)
                                    || metal.contains(resource.deepslateBlock))));
  }

  /**
   * Re-reads this feature's section of config/overworldodds.json for {@code /odds
   * regional_resources reload}. The switch is left alone because it only takes effect at start-up.
   */
  public boolean reloadConfig() {
    Path path = Platform.get().configDir().resolve(ConfigFile.FILE_NAME);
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
