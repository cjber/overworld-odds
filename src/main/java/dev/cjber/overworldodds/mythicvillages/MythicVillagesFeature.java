package dev.cjber.overworldodds.mythicvillages;

import com.google.gson.JsonObject;
import dev.cjber.overworldodds.Feature;
import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.mythicvillages.registry.ModBlocks;
import dev.cjber.overworldodds.mythicvillages.registry.ModEntities;
import dev.cjber.overworldodds.mythicvillages.registry.ModItems;
import dev.cjber.overworldodds.mythicvillages.registry.ModProfessions;
import dev.cjber.overworldodds.mythicvillages.worldgen.VillagePlacement;
import dev.cjber.overworldodds.mythicvillages.worldgen.VillageStructure;
import dev.cjber.overworldodds.platform.Platform;
import net.minecraft.resources.Identifier;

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
  public static Identifier data(String path) {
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
//? if >=26.4.1 {
/*    Platform.get().registerStructurePlacement(OverworldOdds.id("village_spread"), VillagePlacement.CODEC);
*///?} else {
    Platform.get().registerStructurePlacement(OverworldOdds.id("village_spread"), VillagePlacement.TYPE);
//?}
    Platform.get().registerStructureType(OverworldOdds.id("village"), VillageStructure.TYPE);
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
