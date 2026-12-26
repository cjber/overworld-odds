package dev.cjber.overworldodds.mythicvillages;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.cjber.overworldodds.mythicvillages.culture.Culture;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

class ContentDataTest {
  private static InputStream resource(String path) {
    InputStream stream = ContentDataTest.class.getResourceAsStream(path);
    assertNotNull(stream, "missing resource " + path);
    return stream;
  }

  private static JsonObject json(String path) throws IOException {
    try (InputStream stream = resource(path)) {
      return JsonParser.parseString(new String(stream.readAllBytes(), StandardCharsets.UTF_8))
          .getAsJsonObject();
    }
  }

  @Test
  void everyCultureHasLocalisationModelsAndTextures() throws IOException {
    JsonObject lang = json("/assets/overworldodds/lang/en_us.json");
    for (Culture culture : Culture.values()) {
      for (String itemId :
          List.of(
              culture.currencyItem(),
              culture.weaponItem(),
              culture.trophyItem(),
              culture.creatureId() + "_spawn_egg")) {
        assertTrue(lang.has("item.overworldodds." + itemId), "missing name for item " + itemId);
        json("/assets/overworldodds/models/item/" + itemId + ".json");
        resource("/assets/overworldodds/textures/item/" + itemId + ".png").close();
      }
      assertTrue(
          lang.has("block.overworldodds." + culture.stallId()),
          "missing block name for " + culture.stallId());
      assertTrue(
          lang.has("item.overworldodds." + culture.stallId()),
          "missing item name for " + culture.stallId());
      json("/assets/overworldodds/blockstates/" + culture.stallId() + ".json");
      json("/assets/overworldodds/models/block/" + culture.stallId() + ".json");
      json("/assets/overworldodds/models/item/" + culture.stallId() + ".json");
      resource("/assets/overworldodds/textures/block/" + culture.stallId() + ".png").close();
      assertTrue(
          lang.has("entity.overworldodds." + culture.creatureId()),
          "missing creature name for " + culture.creatureId());
      String merchantKey = "entity.minecraft.villager." + culture.id();
      String namespacedMerchantKey = "entity.minecraft.villager.overworldodds." + culture.id();
      assertTrue(lang.has(merchantKey), "missing merchant name " + merchantKey);
      assertTrue(lang.has(namespacedMerchantKey), "missing merchant name " + namespacedMerchantKey);
      assertEquals(
          lang.get(merchantKey),
          lang.get(namespacedMerchantKey),
          "merchant names differ for " + culture.id());
      resource("/assets/overworldodds/textures/entity/" + culture.creatureId() + ".png").close();
    }
    assertTrue(lang.has("itemGroup.overworldodds.mythic_villages"), "missing creative tab name");
  }

  @Test
  void merchantOverlaysLeaveTheFaceClear() throws IOException {
    for (Culture culture : Culture.values()) {
      for (String villager : List.of("villager", "zombie_villager")) {
        String path =
            "/assets/overworldodds/textures/entity/"
                + villager
                + "/profession/"
                + culture.id()
                + ".png";
        try (InputStream stream = resource(path)) {
          BufferedImage overlay = ImageIO.read(stream);
          assertClear(overlay, path + " face", 8, 8, 8, 10);
          assertClear(overlay, path + " nose", 24, 0, 8, 6);
          assertClear(overlay, path + " hat over the eyes", 40, 12, 8, 6);
        }
      }
    }
  }

  private static void assertClear(
      BufferedImage image, String part, int left, int top, int width, int height) {
    for (int y = top; y < top + height; y++) {
      for (int x = left; x < left + width; x++) {
        assertEquals(0, image.getRGB(x, y) >>> 24, part + " is covered at " + x + "," + y);
      }
    }
  }

  @Test
  void everyCultureHasAChestLootTableAndItemRecipes() throws IOException {
    for (Culture culture : Culture.values()) {
      JsonObject loot =
          json("/data/overworldodds/loot_table/mythic_villages/chests/" + culture.id() + ".json");
      assertEquals("minecraft:chest", loot.get("type").getAsString());
      JsonArray pools = loot.getAsJsonArray("pools");
      assertTrue(pools != null && !pools.isEmpty(), culture + " has no loot pools");
      JsonArray entries = pools.get(0).getAsJsonObject().getAsJsonArray("entries");
      assertTrue(entries != null && entries.size() >= 4, culture + " loot table is too sparse");
      for (JsonElement entry : entries) {
        String name = entry.getAsJsonObject().get("name").getAsString();
        assertTrue(
            name.startsWith("minecraft:") || name.startsWith("overworldodds:"),
            "loot entry is not a game item id: " + name);
      }

      JsonObject stallRecipe =
          json("/data/overworldodds/recipe/mythic_villages/" + culture.stallId() + ".json");
      assertEquals(
          "overworldodds:" + culture.stallId(),
          stallRecipe.getAsJsonObject("result").get("id").getAsString());

      JsonObject weaponRecipe =
          json("/data/overworldodds/recipe/mythic_villages/" + culture.weaponItem() + ".json");
      assertEquals(
          "overworldodds:" + culture.weaponItem(),
          weaponRecipe.getAsJsonObject("result").get("id").getAsString());
    }
  }

  @Test
  void everyMythicRecipeUnlocksFromItsIngredients() throws IOException {
    Map<String, String> triggers =
        Map.ofEntries(
            Map.entry("bearded_axe", "minecraft:iron_ingot"),
            Map.entry("egyptian_stall", "overworldodds:scarab_talisman"),
            Map.entry("fenrir_charm", "overworldodds:fenrir_fang"),
            Map.entry("hellenic_stall", "overworldodds:drachma"),
            Map.entry("hoplite_spear", "minecraft:iron_ingot"),
            Map.entry("japanese_stall", "overworldodds:koban"),
            Map.entry("katana", "minecraft:iron_ingot"),
            Map.entry("khopesh", "minecraft:gold_ingot"),
            Map.entry("kitsune_fan", "overworldodds:kitsune_tail"),
            Map.entry("minotaur_labrys", "overworldodds:minotaur_horn"),
            Map.entry("norse_stall", "overworldodds:silver_arm_ring"),
            Map.entry("sphinx_ankh", "overworldodds:sphinx_riddle_stone"));
    for (Map.Entry<String, String> entry : triggers.entrySet()) {
      String recipe = "overworldodds:mythic_villages/" + entry.getKey();
      JsonObject advancement =
          json(
              "/data/overworldodds/advancement/mythic_villages/recipes/"
                  + entry.getKey()
                  + ".json");
      assertEquals("minecraft:recipes/root", advancement.get("parent").getAsString());
      JsonObject criteria = advancement.getAsJsonObject("criteria");
      JsonObject unlock = criteria.getAsJsonObject("has_the_recipe");
      assertEquals("minecraft:recipe_unlocked", unlock.get("trigger").getAsString());
      JsonObject conditions = unlock.getAsJsonObject("conditions");
      JsonElement unlockRecipe =
          conditions.has("recipe") ? conditions.get("recipe") : conditions.get("recipes");
      assertEquals(recipe, unlockRecipe.getAsString());
      JsonObject ingredient = criteria.getAsJsonObject("has_ingredient");
      assertEquals("minecraft:inventory_changed", ingredient.get("trigger").getAsString());
      assertEquals(
          entry.getValue(),
          ingredient
              .getAsJsonObject("conditions")
              .getAsJsonArray("items")
              .get(0)
              .getAsJsonObject()
              .get("items")
              .getAsString());
      assertEquals(
          recipe,
          advancement.getAsJsonObject("rewards").getAsJsonArray("recipes").get(0).getAsString());
      assertEquals(
          "mythic_villages",
          advancement
              .getAsJsonArray("fabric:load_conditions")
              .get(0)
              .getAsJsonObject()
              .get("feature")
              .getAsString());
      assertEquals(
          "mythic_villages",
          advancement
              .getAsJsonArray("neoforge:conditions")
              .get(0)
              .getAsJsonObject()
              .get("feature")
              .getAsString());
      assertEquals(
          "mythic_villages",
          advancement
              .getAsJsonArray("forge:conditions")
              .get(0)
              .getAsJsonObject()
              .get("feature")
              .getAsString());
      assertEquals(
          "mythic_villages",
          advancement
              .getAsJsonArray("conditions")
              .get(0)
              .getAsJsonObject()
              .get("feature")
              .getAsString());
    }
  }

  @Test
  void advancementPathHasRootGuardiansAndTrophyChallenge() throws IOException {
    JsonObject root = json("/data/overworldodds/advancement/mythic_villages/root.json");
    assertNotNull(root.getAsJsonObject("criteria").get("started"));
    for (Culture culture : Culture.values()) {
      JsonObject guardian =
          json(
              "/data/overworldodds/advancement/mythic_villages/guardians/"
                  + culture.creatureId()
                  + ".json");
      assertEquals("overworldodds:mythic_villages/root", guardian.get("parent").getAsString());
      JsonObject killed = guardian.getAsJsonObject("criteria").getAsJsonObject("killed");
      assertEquals("minecraft:player_killed_entity", killed.get("trigger").getAsString());
      String icon =
          guardian.getAsJsonObject("display").getAsJsonObject("icon").get("id").getAsString();
      assertEquals("overworldodds:" + culture.trophyItem(), icon);
    }
    JsonObject trophies = json("/data/overworldodds/advancement/mythic_villages/trophies.json");
    assertEquals(4, trophies.getAsJsonObject("criteria").size());
    assertEquals(4, trophies.getAsJsonArray("requirements").size());

    JsonObject lang = json("/assets/overworldodds/lang/en_us.json");
    assertTrue(lang.has("advancements.overworldodds.mythic_villages.root.title"));
    assertTrue(lang.has("advancements.overworldodds.mythic_villages.trophies.description"));
    for (Culture culture : Culture.values()) {
      String base = "advancements.overworldodds.mythic_villages.guardians." + culture.creatureId();
      assertTrue(lang.has(base + ".title"), "missing advancement title for " + culture);
      assertTrue(lang.has(base + ".description"), "missing advancement text for " + culture);
    }
  }

  @Test
  void villageBiomeTagsMatchTheReadme() throws IOException {
    Map<String, List<String>> expected =
        Map.of(
            "hellenic",
            List.of(
                "minecraft:plains",
                "minecraft:sunflower_plains",
                "minecraft:meadow",
                "minecraft:forest"),
            "norse",
            List.of(
                "minecraft:taiga",
                "minecraft:old_growth_pine_taiga",
                "minecraft:old_growth_spruce_taiga",
                "minecraft:snowy_plains"),
            "egyptian",
            List.of("minecraft:desert", "minecraft:badlands", "minecraft:savanna"),
            "japanese",
            List.of(
                "minecraft:cherry_grove",
                "minecraft:birch_forest",
                "minecraft:old_growth_birch_forest",
                "minecraft:flower_forest"));
    for (Map.Entry<String, List<String>> entry : expected.entrySet()) {
      JsonObject tag =
          json(
              "/data/overworldodds/tags/worldgen/biome/mythic_villages/has_structure/"
                  + entry.getKey()
                  + "_village.json");
      Set<String> values = new java.util.HashSet<>();
      for (JsonElement value : tag.getAsJsonArray("values")) {
        values.add(value.getAsString());
      }
      for (String biome : entry.getValue()) {
        assertTrue(values.contains(biome), entry.getKey() + " village tag misses " + biome);
      }
    }
  }

  private static Set<String> tagValues(String path) throws IOException {
    Set<String> values = new java.util.HashSet<>();
    for (JsonElement value : json(path).getAsJsonArray("values")) {
      values.add(value.getAsString());
    }
    return values;
  }

  @Test
  void compatibilityTagsListEveryCultureItemAndGuardian() throws IOException {
    Set<String> coins = new java.util.HashSet<>();
    Set<String> weapons = new java.util.HashSet<>();
    Set<String> trophies = new java.util.HashSet<>();
    Set<String> guardians = new java.util.HashSet<>();
    for (Culture culture : Culture.values()) {
      coins.add("overworldodds:" + culture.currencyItem());
      weapons.add("overworldodds:" + culture.weaponItem());
      trophies.add("overworldodds:" + culture.trophyItem());
      guardians.add("overworldodds:" + culture.creatureId());
    }
    assertEquals(coins, tagValues("/data/overworldodds/tags/item/mythic_villages/coins.json"));
    assertEquals(weapons, tagValues("/data/overworldodds/tags/item/mythic_villages/weapons.json"));
    assertEquals(
        trophies, tagValues("/data/overworldodds/tags/item/mythic_villages/trophies.json"));
    assertEquals(
        guardians,
        tagValues("/data/overworldodds/tags/entity_type/mythic_villages/guardians.json"));
    Set<String> vanillaMelee = new java.util.HashSet<>();
    vanillaMelee.addAll(tagValues("/data/minecraft/tags/item/swords.json"));
    vanillaMelee.addAll(tagValues("/data/minecraft/tags/item/axes.json"));
    assertEquals(weapons, vanillaMelee);
  }

  @Test
  void jobSiteTagListsEveryStall() throws IOException {
    JsonObject tag = json("/data/minecraft/tags/point_of_interest_type/acquirable_job_site.json");
    assertEquals(false, tag.get("replace").getAsBoolean());
    Set<String> stalls = new java.util.HashSet<>();
    for (Culture culture : Culture.values()) {
      stalls.add("overworldodds:" + culture.stallId());
    }
    assertEquals(
        stalls, tagValues("/data/minecraft/tags/point_of_interest_type/acquirable_job_site.json"));
  }

  @Test
  void villagesShareTheConfigurablePlacementAndHaveMapTags() throws IOException {
    JsonObject lang = json("/assets/overworldodds/lang/en_us.json");
    JsonObject set =
        json("/data/overworldodds/worldgen/structure_set/mythic_villages/villages.json");
    JsonObject placement = set.getAsJsonObject("placement");
    assertEquals("overworldodds:village_spread", placement.get("type").getAsString());
    assertTrue(placement.get("avoid").toString().contains("stillborough:cities"));
    assertTrue(placement.get("separation").getAsInt() < placement.get("spacing").getAsInt());
    Set<String> inSet = new java.util.HashSet<>();
    set.getAsJsonArray("structures")
        .forEach(entry -> inSet.add(entry.getAsJsonObject().get("structure").getAsString()));
    Set<String> all = new java.util.HashSet<>();
    for (Culture culture : Culture.values()) {
      String village = culture.villageStructureId();
      assertEquals(
          culture.id(),
          json("/data/overworldodds/worldgen/structure/mythic_villages/" + village + ".json")
              .get("culture")
              .getAsString());
      assertEquals(
          Set.of("overworldodds:mythic_villages/" + village),
          tagValues(
              "/data/overworldodds/tags/worldgen/structure/mythic_villages/on_"
                  + village
                  + "_maps.json"));
      assertTrue(
          lang.has("filled_map.overworldodds.mythic_villages." + village),
          "map name for " + village);
      all.add("overworldodds:mythic_villages/" + village);
    }
    assertEquals(all, inSet);
    assertEquals(
        all,
        tagValues("/data/overworldodds/tags/worldgen/structure/mythic_villages/villages.json"));
  }
}
