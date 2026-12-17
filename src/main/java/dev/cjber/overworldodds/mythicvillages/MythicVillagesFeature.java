package dev.cjber.overworldodds.mythicvillages;

import com.google.gson.JsonObject;
import dev.cjber.overworldodds.Feature;
import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.mythicvillages.registry.ModBlocks;
import dev.cjber.overworldodds.mythicvillages.registry.ModEntities;
import dev.cjber.overworldodds.mythicvillages.registry.ModItems;
import dev.cjber.overworldodds.mythicvillages.registry.ModProfessions;
import dev.cjber.overworldodds.mythicvillages.worldgen.CulturePlacement;
import dev.cjber.overworldodds.mythicvillages.worldgen.VillageStructure;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * Four cultural villages, each with merchants, coins, a weapon and a mythic guardian. Content is
 * always registered; trades and creative tab entries are added only while the feature is on, and
 * the village structure sets, recipes and advancements carry a load condition.
 */
public final class MythicVillagesFeature extends Feature<Settings> {
  public static final String ID = "mythic_villages";
  public static final MythicVillagesFeature INSTANCE = new MythicVillagesFeature();

  private MythicVillagesFeature() {
    super(ID);
  }

  public static Settings settings() {
    return INSTANCE.config();
  }

  /** An id for data that is not a registry entry: it lives in this feature's data folder. */
  public static ResourceLocation data(String path) {
    return OverworldOdds.id(ID + "/" + path);
  }

  @Override
  public Settings defaults() {
    return Settings.defaults();
  }

  @Override
  public Settings parse(JsonObject section) {
    return Settings.fromJson(section);
  }

  @Override
  public JsonObject write(Settings config) {
    return config.toJson();
  }

  @Override
  public void register() {
    Registry.register(
        BuiltInRegistries.STRUCTURE_PLACEMENT,
        OverworldOdds.id("culture_spread"),
        CulturePlacement.TYPE);
    Registry.register(
        BuiltInRegistries.STRUCTURE_TYPE, OverworldOdds.id("village"), VillageStructure.TYPE);
    ModBlocks.register();
    ModEntities.register();
    ModItems.register();
    ModProfessions.register();
  }

  @Override
  public void enable() {
    ModItems.addToCreativeTab();
    ModProfessions.registerTrades();
  }
}
