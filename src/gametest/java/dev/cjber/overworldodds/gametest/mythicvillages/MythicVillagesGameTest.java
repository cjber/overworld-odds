package dev.cjber.overworldodds.gametest.mythicvillages;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.cjber.overworldodds.compat.Compat;
import dev.cjber.overworldodds.compat.Ids;
import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.gametest.FeatureSwitch;
import dev.cjber.overworldodds.gametest.TestCompat;
import dev.cjber.overworldodds.mythicvillages.MythicVillagesFeature;
import dev.cjber.overworldodds.mythicvillages.Settings;
import dev.cjber.overworldodds.mythicvillages.culture.Culture;
import dev.cjber.overworldodds.mythicvillages.entity.AbstractMythicCreature;
import dev.cjber.overworldodds.mythicvillages.entity.Kitsune;
import dev.cjber.overworldodds.mythicvillages.registry.ModBlocks;
import dev.cjber.overworldodds.mythicvillages.registry.ModEntities;
import dev.cjber.overworldodds.mythicvillages.registry.ModItems;
import dev.cjber.overworldodds.mythicvillages.registry.ModProfessions;
import dev.cjber.overworldodds.mythicvillages.trade.CultureMapTrade;
import dev.cjber.overworldodds.mythicvillages.worldgen.VillagePlacement;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.AABB;

/** Server-side game tests for every culture's village, trades, items and mythic creature. */
public final class MythicVillagesGameTest {
  private static final int STALL_WAIT_TICKS = 2400;

  /** Room for both waits, so a wait that runs out reports what the villagers did instead. */
  public static final int STALL_TIMEOUT_TICKS = 2 * STALL_WAIT_TICKS + 200;

  public MythicVillagesGameTest() {}

  @SuppressWarnings("deprecation")
  public static void allCulturesHaveDistinctRegisteredContent(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    Set<Item> currencies = new HashSet<>();
    Set<Item> weapons = new HashSet<>();
    Set<Item> trophies = new HashSet<>();
    for (Culture culture : Culture.values()) {
      Item currency = ModItems.currency(culture);
      Item weapon = ModItems.weapon(culture);
      Item trophy = ModItems.trophy(culture);
      currencies.add(currency);
      weapons.add(weapon);
      trophies.add(trophy);
      for (Item item : List.of(currency, weapon, trophy, ModItems.spawnEgg(culture))) {
        Identifier id = BuiltInRegistries.ITEM.getKey(item);
        assertTrue(
            id.getNamespace().equals("overworldodds"),
            culture + " item is not in the mod namespace: " + id);
      }
      assertTrue(
          BuiltInRegistries.BLOCK
              .getKey(ModBlocks.stall(culture))
              .getPath()
              .equals(culture.stallId()),
          culture + " stall block is not registered");
      ResourceKey<PoiType> poiKey =
          ResourceKey.create(
              Registries.POINT_OF_INTEREST_TYPE, OverworldOdds.id(culture.stallId()));
      assertTrue(
          level
              .registryAccess()
              .lookupOrThrow(Registries.POINT_OF_INTEREST_TYPE)
              .containsKey(poiKey),
          culture + " stall has no point of interest type");
      VillagerProfession profession = ModProfessions.profession(culture);
      assertTrue(profession != null, culture + " has no merchant profession");
      assertTrue(
          BuiltInRegistries.VILLAGER_PROFESSION
              .getKey(profession)
              .equals(OverworldOdds.id(culture.id())),
          culture + " profession is not registered under its culture id");

      Entity spawned = Compat.create(ModEntities.creature(culture), level);
      assertTrue(
          spawned instanceof AbstractMythicCreature creature && creature.culture() == culture,
          culture + " mythic creature has the wrong type");
      assertTrue(
          spawned instanceof LivingEntity living && living.getMaxHealth() >= 40.0f,
          culture + " mythic creature is too weak");
      assertTrue(spawned instanceof LivingEntity living, culture + " creature is not living");
      if (spawned instanceof LivingEntity living) {
        assertTrue(
            Math.abs(
                    living.getMaxHealth()
                        - MythicVillagesFeature.settings().scaledHealth(baseHealth(culture)))
                < 0.001f,
            culture + " creature health does not use the config multiplier");
        assertTrue(
            Math.abs(
                    living.getAttributeValue(Attributes.ATTACK_DAMAGE)
                        - MythicVillagesFeature.settings().scaledDamage(baseDamage(culture)))
                < 0.001,
            culture + " creature damage does not use the config multiplier");
      }
      assertTrue(
          TestCompat.eggMatches(ModItems.spawnEgg(culture), ModEntities.creature(culture)),
          culture + " spawn egg does not spawn its creature");

      List<MerchantOffer> noviceOffers = offersAtLevel(level, profession, 1);
      assertOffer(
          noviceOffers,
          currency,
          4,
          Items.EMERALD,
          1,
          culture + " does not buy four coin for an emerald");
      assertOffer(
          noviceOffers,
          Items.EMERALD,
          9,
          weapon,
          1,
          culture + " does not sell its weapon for nine emeralds");
      List<MerchantOffer> apprenticeOffers = offersAtLevel(level, profession, 2);
      assertOffer(
          apprenticeOffers,
          trophy,
          1,
          Items.EMERALD,
          6,
          culture + " does not buy its trophy for six emeralds");
      List<MerchantOffer> journeymanOffers = offersAtLevel(level, profession, 3);
      assertOffer(
          journeymanOffers,
          Items.EMERALD,
          14,
          trophy,
          1,
          culture + " does not sell its trophy for fourteen emeralds");

      Identifier stallRecipe = MythicVillagesFeature.data(culture.stallId());
      Identifier weaponRecipe = MythicVillagesFeature.data(culture.weaponItem());
      assertRecipe(level, stallRecipe, ModBlocks.stall(culture).asItem());
      assertRecipe(level, weaponRecipe, weapon);

      Identifier lootTable = MythicVillagesFeature.data("chests/" + culture.id());
      assertTrue(
          TestCompat.lootTable(level.getServer(), lootTable) != LootTable.EMPTY,
          culture + " chest loot table is not loaded");
      assertTrue(
          TestCompat.advancementLoaded(
              level.getServer(), MythicVillagesFeature.data("guardians/" + culture.creatureId())),
          culture + " guardian advancement is not loaded");
    }
    assertTrue(currencies.size() == 4, "currencies are not unique per culture");
    assertTrue(weapons.size() == 4, "weapons are not unique per culture");
    assertTrue(trophies.size() == 4, "trophies are not unique per culture");

    CreativeModeTab tab =
        TestCompat.get(BuiltInRegistries.CREATIVE_MODE_TAB, OverworldOdds.id("mythic_villages"));
    assertTrue(tab != null, "creative tab is not registered");
    tab.buildContents(
        new CreativeModeTab.ItemDisplayParameters(
            FeatureFlags.VANILLA_SET, true, level.registryAccess()));
    Set<Item> displayed = new HashSet<>();
    for (ItemStack stack : tab.getDisplayItems()) {
      displayed.add(stack.getItem());
    }
    for (Culture culture : Culture.values()) {
      for (Item item :
          List.of(
              ModItems.currency(culture),
              ModItems.weapon(culture),
              ModItems.trophy(culture),
              ModItems.spawnEgg(culture),
              ModBlocks.stall(culture).asItem())) {
        assertTrue(displayed.contains(item), culture + " item missing from creative tab: " + item);
      }
    }
    assertTrue(
        TestCompat.advancementLoaded(level.getServer(), MythicVillagesFeature.data("root")),
        "root advancement is not loaded");
    assertTrue(
        TestCompat.advancementLoaded(level.getServer(), MythicVillagesFeature.data("trophies")),
        "trophy advancement is not loaded");
    helper.succeed();
  }

  public static void mythicRecipesUnlockInLimitedCrafting(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    ServerPlayer player = TestCompat.mockServerPlayer(helper);
    TestCompat.setLimitedCrafting(level, true);
    try {
      Identifier axe = MythicVillagesFeature.data("bearded_axe");
      Identifier spear = MythicVillagesFeature.data("hoplite_spear");
      Identifier katana = MythicVillagesFeature.data("katana");
      Identifier khopesh = MythicVillagesFeature.data("khopesh");
      helper.assertTrue(!TestCompat.recipeUnlocked(player, axe), "a recipe starts unlocked");
      giveAndNotify(helper, player, Ids.parse("minecraft:iron_ingot"));
      helper.assertTrue(
          TestCompat.recipeUnlocked(player, axe), "iron did not unlock the bearded axe");
      helper.assertTrue(
          TestCompat.recipeUnlocked(player, spear), "iron did not unlock the hoplite spear");
      helper.assertTrue(
          TestCompat.recipeUnlocked(player, katana), "iron did not unlock the katana");
      helper.assertTrue(
          !TestCompat.recipeUnlocked(player, khopesh), "iron unlocked the khopesh");
      giveAndNotify(helper, player, Ids.parse("minecraft:gold_ingot"));
      helper.assertTrue(
          TestCompat.recipeUnlocked(player, khopesh), "gold did not unlock the khopesh");
      for (Culture culture : Culture.values()) {
        Identifier stall = MythicVillagesFeature.data(culture.stallId());
        Identifier relic = MythicVillagesFeature.data(culture.relicItem());
        helper.assertTrue(
            !TestCompat.recipeUnlocked(player, stall),
            culture + " stall recipe started unlocked");
        helper.assertTrue(
            !TestCompat.recipeUnlocked(player, relic),
            culture + " relic recipe started unlocked");
        giveAndNotify(helper, player, OverworldOdds.id(culture.currencyItem()));
        helper.assertTrue(
            TestCompat.recipeUnlocked(player, stall),
            culture + " coin did not unlock the stall recipe");
        helper.assertTrue(
            !TestCompat.recipeUnlocked(player, relic),
            culture + " coin unlocked the relic recipe");
        giveAndNotify(helper, player, OverworldOdds.id(culture.trophyItem()));
        helper.assertTrue(
            TestCompat.recipeUnlocked(player, relic),
            culture + " trophy did not unlock the relic recipe");
      }
    } finally {
      TestCompat.setLimitedCrafting(level, false);
      player.discard();
    }
    helper.succeed();
  }

  public static void merchantsHaveTranslatedNames(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    JsonObject lang = modLang();
    for (Culture culture : Culture.values()) {
      Villager villager = Compat.create(EntityType.VILLAGER, level);
      assertTrue(villager != null, "could not create a villager");
      var data =
          TestCompat.withProfession(
              villager.getVillagerData(), ModProfessions.profession(culture));
      villager.setVillagerData(TestCompat.withLevel(data, 1));
      var name = villager.getDisplayName();
      assertTrue(
          name.getContents() instanceof TranslatableContents,
          culture + " merchant name is not translatable: " + name);
      String key = ((TranslatableContents) name.getContents()).getKey();
      assertTrue(
          lang.has(key), culture + " merchant name key " + key + " is missing from en_us.json");
      villager.discard();
    }
    helper.succeed();
  }

  public static void villagersTakeMarketStalls(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    Map<BlockPos, BlockState> changed = new LinkedHashMap<>();
    List<Villager> spawned = new ArrayList<>();
    List<Villager> merchants = new ArrayList<>();

    buildCell(helper, changed, 0, 7, 0, 7, 0);
    BlockPos[] corners = {
      new BlockPos(2, 1, 2),
      new BlockPos(5, 1, 2),
      new BlockPos(2, 1, 5),
      new BlockPos(5, 1, 5)
    };
    int corner = 0;
    for (Culture culture : Culture.values()) {
      place(helper, changed, corners[corner++], ModBlocks.stall(culture).defaultBlockState());
    }
    buildCell(helper, changed, 0, 4, 0, 4, 60);
    place(helper, changed, new BlockPos(2, 61, 2), Blocks.FLETCHING_TABLE.defaultBlockState());

    float[][] spots = {
      {3.5f, 1.0f, 3.5f},
      {4.5f, 1.0f, 3.5f},
      {3.5f, 1.0f, 4.5f},
      {4.5f, 1.0f, 4.5f}
    };
    for (float[] spot : spots) {
      Villager merchant = helper.spawn(EntityType.VILLAGER, spot[0], spot[1], spot[2]);
      assertTrue(
          "none".equals(professionPath(merchant)), "a test merchant did not start unemployed");
      merchants.add(merchant);
      spawned.add(merchant);
    }
    Villager fletcher = helper.spawn(EntityType.VILLAGER, 2.5f, 61.0f, 3.5f);
    assertTrue(
        "none".equals(professionPath(fletcher)), "the control villager did not start unemployed");
    spawned.add(fletcher);

    TestCompat.setDayTime(helper, 6000);
    long start = helper.getTick();
    waitFor(
        helper,
        start,
        () -> {
          Set<Culture> held = EnumSet.noneOf(Culture.class);
          for (Villager merchant : merchants) {
            Culture culture = Culture.byId(professionPath(merchant));
            if (culture != null) held.add(culture);
          }
          return held.size() == Culture.values().length
              && "fletcher".equals(professionPath(fletcher));
        },
        () ->
            "villagers did not take the job sites: merchants "
                + professionPaths(merchants)
                + ", control "
                + professionPath(fletcher),
        () -> {
          Villager killed = merchants.get(0);
          Culture freed = Culture.byId(professionPath(killed));
          assertTrue(freed != null, "no merchant held a culture profession before the kill");
          assertTrue(
              Compat.hurt(level, killed, level.damageSources().generic(), 1000.0f)
                  && !killed.isAlive(),
              "the merchant did not die");
          killed.discard();
          Villager replacement = helper.spawn(EntityType.VILLAGER, 3.5f, 1.0f, 3.5f);
          spawned.add(replacement);
          long replacementStart = helper.getTick();
          waitFor(
              helper,
              replacementStart,
              () -> freed.id().equals(professionPath(replacement)),
              () ->
                  "the replacement villager did not take the "
                      + freed.id()
                      + " stall: "
                      + professionPath(replacement),
              () -> {
                for (Villager merchant : merchants) {
                  if (merchant != killed) {
                    assertTrue(
                        merchant.isAlive() && !freed.id().equals(professionPath(merchant)),
                        "another merchant changed profession when the "
                            + freed.id()
                            + " merchant died");
                  }
                }
                assertTrue(
                    "fletcher".equals(professionPath(fletcher)),
                    "the control villager left its profession");
                cleanup(helper, spawned, changed);
                helper.succeed();
              });
        });
  }

  public static void stallsHireOnlyWhileSwitchedOn(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    Map<BlockPos, BlockState> changed = new LinkedHashMap<>();
    List<Villager> spawned = new ArrayList<>();
    BlockPos stall = new BlockPos(1, 1, 1);
    BlockPos heldStall = new BlockPos(5, 1, 1);
    BlockPos table = new BlockPos(1, 1, 5);
    BlockState stallState = ModBlocks.stall(Culture.NORSE).defaultBlockState();
    place(helper, changed, stall, stallState);
    place(helper, changed, heldStall, stallState);
    place(helper, changed, table, Blocks.FLETCHING_TABLE.defaultBlockState());

    FeatureSwitch.with(
        MythicVillagesFeature.INSTANCE,
        false,
        () -> {
          Villager applicant = spawnBeside(helper, spawned, stall);
          tickAt(helper, applicant, MemoryModuleType.POTENTIAL_JOB_SITE, stall);
          assertTrue(
              "none".equals(professionPath(applicant)),
              "a stall hired a villager while Mythic Villages was off");

          Villager fletcher = spawnBeside(helper, spawned, table);
          tickAt(helper, fletcher, MemoryModuleType.POTENTIAL_JOB_SITE, table);
          assertTrue(
              "fletcher".equals(professionPath(fletcher)),
              "a vanilla job was refused while Mythic Villages was off");

          Villager merchant = spawnBeside(helper, spawned, heldStall);
          merchant.setVillagerData(
              TestCompat.withProfession(
                  merchant.getVillagerData(), ModProfessions.profession(Culture.NORSE)));
          merchant.refreshBrain(level);
          tickAt(helper, merchant, MemoryModuleType.JOB_SITE, heldStall);
          assertTrue(
              "norse".equals(professionPath(merchant))
                  && merchant.getBrain().hasMemoryValue(MemoryModuleType.JOB_SITE),
              "a merchant lost its job while Mythic Villages was off");
        });

    Villager applicant = spawnBeside(helper, spawned, stall);
    tickAt(helper, applicant, MemoryModuleType.POTENTIAL_JOB_SITE, stall);
    assertTrue(
        "norse".equals(professionPath(applicant)),
        "a stall hired nobody while Mythic Villages was on");
    cleanup(helper, spawned, changed);
    helper.succeed();
  }

  private static Villager spawnBeside(
      GameTestHelper helper, List<Villager> spawned, BlockPos jobSite) {
    Villager villager =
        helper.spawn(
            EntityType.VILLAGER, jobSite.getX() + 1.5f, jobSite.getY(), jobSite.getZ() + 0.5f);
    spawned.add(villager);
    return villager;
  }

  /** Runs one step of the villager's own behaviour with a job site in mind. */
  private static void tickAt(
      GameTestHelper helper,
      Villager villager,
      MemoryModuleType<GlobalPos> memory,
      BlockPos jobSite) {
    ServerLevel level = helper.getLevel();
    villager
        .getBrain()
        .setMemory(memory, GlobalPos.of(level.dimension(), helper.absolutePos(jobSite)));
    villager.getBrain().tick(level, villager);
  }

  private static JsonObject modLang() {
    try (InputStream stream =
        OverworldOdds.class.getResourceAsStream("/assets/overworldodds/lang/en_us.json")) {
      if (stream == null) {
        throw new AssertionError("missing mod language file");
      }
      return JsonParser.parseString(new String(stream.readAllBytes(), StandardCharsets.UTF_8))
          .getAsJsonObject();
    } catch (IOException error) {
      throw new AssertionError("could not read the mod language file", error);
    }
  }

  private static void buildCell(
      GameTestHelper helper,
      Map<BlockPos, BlockState> changed,
      int minX,
      int maxX,
      int minZ,
      int maxZ,
      int floorY) {
    int lidY = floorY + 4;
    for (int x = minX; x <= maxX; x++) {
      for (int z = minZ; z <= maxZ; z++) {
        place(helper, changed, new BlockPos(x, floorY, z), Blocks.STONE.defaultBlockState());
        place(helper, changed, new BlockPos(x, lidY, z), Blocks.STONE.defaultBlockState());
        boolean wall = x == minX || x == maxX || z == minZ || z == maxZ;
        if (!wall) continue;
        for (int y = floorY + 1; y < lidY; y++) {
          place(helper, changed, new BlockPos(x, y, z), Blocks.STONE.defaultBlockState());
        }
      }
    }
  }

  private static void place(
      GameTestHelper helper, Map<BlockPos, BlockState> changed, BlockPos pos, BlockState state) {
    changed.putIfAbsent(pos, helper.getBlockState(pos));
    helper.setBlock(pos, state);
  }

  private static void cleanup(
      GameTestHelper helper, List<Villager> villagers, Map<BlockPos, BlockState> changed) {
    for (Villager villager : villagers) {
      villager.discard();
    }
    for (Map.Entry<BlockPos, BlockState> entry : changed.entrySet()) {
      helper.setBlock(entry.getKey(), entry.getValue());
    }
  }

  private static void waitFor(
      GameTestHelper helper,
      long start,
      BooleanSupplier ready,
      Supplier<String> failure,
      Runnable next) {
    helper.runAfterDelay(
        20,
        () -> {
          TestCompat.setDayTime(helper, 6000);
          if (ready.getAsBoolean()) {
            next.run();
          } else if (helper.getTick() - start > STALL_WAIT_TICKS) {
            throw new AssertionError(failure.get());
          } else {
            waitFor(helper, start, ready, failure, next);
          }
        });
  }

  private static String professionPaths(List<Villager> villagers) {
    List<String> paths = new ArrayList<>();
    for (Villager villager : villagers) {
      paths.add(professionPath(villager));
    }
    return paths.toString();
  }

  @SuppressWarnings("deprecation")
  private static String professionPath(Villager villager) {
    return BuiltInRegistries.VILLAGER_PROFESSION
        .getKey(TestCompat.profession(villager.getVillagerData()))
        .getPath();
  }

  @SuppressWarnings("deprecation")
  private static void giveAndNotify(
      GameTestHelper helper, ServerPlayer player, Identifier itemId) {
    Item item = TestCompat.get(BuiltInRegistries.ITEM, itemId);
    ItemStack offered = new ItemStack(item);
    helper.assertTrue(player.getInventory().add(offered), "could not give " + itemId);
    TestCompat.triggerInventoryChanged(player, new ItemStack(item));
  }

  public static void guardianTraitsMatchTheReadme(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    BlockPos pos = helper.absolutePos(new BlockPos(4, 2, 4));
    for (Culture culture : Culture.values()) {
      AbstractMythicCreature creature = Compat.create(ModEntities.creature(culture), level);
      assertTrue(creature != null, "could not create the " + culture + " creature");
      creature.setPos(pos.getX(), pos.getY(), pos.getZ());
      level.addFreshEntity(creature);
      if (culture == Culture.HELLENIC) {
        assertTrue(
            creature.getAttributeValue(Attributes.ARMOR) >= 6.0, "the Minotaur should be armored");
        assertTrue(creature.getMaxHealth() >= 60.0f, "the Minotaur should be tough");
      }
      if (culture == Culture.NORSE) {
        assertTrue(creature.fireImmune(), "Fenrir should be immune to fire");
        assertTrue(
            !Compat.hurt(level, creature, level.damageSources().onFire(), 4.0f),
            "Fenrir should take no damage from fire");
        assertTrue(
            creature.getAttributeValue(Attributes.MOVEMENT_SPEED) >= 0.35, "Fenrir should be fast");
      }
      if (culture == Culture.EGYPTIAN) {
        assertTrue(
            creature.getAttributeValue(Attributes.ARMOR) >= 4.0,
            "the Sphinx should have some armor");
      }
      if (culture == Culture.JAPANESE) {
        assertTrue(creature.fireImmune(), "the Kitsune should be immune to fire");
        assertTrue(
            !Compat.hurt(level, creature, level.damageSources().onFire(), 4.0f),
            "the Kitsune should take no damage from fire");
      }
    }
    helper.succeed();
  }

  public static void kitsuneTeleportsWhenHurt(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    BlockPos pos = helper.absolutePos(new BlockPos(4, 2, 4));
    loadChunks(level, pos);
    Kitsune kitsune = Compat.create(ModEntities.KITSUNE, level);
    assertTrue(kitsune != null, "could not create a Kitsune");
    kitsune.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
    level.addFreshEntity(kitsune);
    boolean moved = false;
    double startX = kitsune.getX();
    double startZ = kitsune.getZ();
    for (int attempt = 0; attempt < 100 && !moved; attempt++) {
      kitsune.setHealth(kitsune.getMaxHealth());
      TestCompat.resetInvulnerableTime(kitsune);
      Compat.hurt(level, kitsune, level.damageSources().generic(), 1.0f);
      double dx = kitsune.getX() - startX;
      double dz = kitsune.getZ() - startZ;
      if (dx * dx + dz * dz > 1.0) {
        moved = true;
      }
    }
    assertTrue(moved, "the Kitsune did not teleport after repeated hits");
    helper.succeed();
  }

  public static void sphinxWeakensItsTarget(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    BlockPos pos = helper.absolutePos(new BlockPos(4, 2, 4));
    var sphinx = Compat.create(ModEntities.SPHINX, level);
    var target = Compat.create(EntityType.ZOMBIE, level);
    assertTrue(sphinx != null && target != null, "could not create test entities");
    sphinx.setPos(pos.getX(), pos.getY(), pos.getZ());
    target.setPos(pos.getX() + 1, pos.getY(), pos.getZ());
    target.setNoAi(true);
    level.addFreshEntity(sphinx);
    level.addFreshEntity(target);
    TestCompat.doHurtTarget(sphinx, level, target);
    assertTrue(
        target.hasEffect(MobEffects.WEAKNESS),
        "the Sphinx's hit did not apply weakness to its target");
    helper.succeed();
  }

  public static void mythicCreatureDropsItsCultureTrophy(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    for (Culture culture : Culture.values()) {
      verifyDrop(level, helper.absolutePos(new BlockPos(4, 2, 4)), culture);
    }
    helper.succeed();
  }

  public static void mythicCreatureDropsCoins(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    BlockPos pos = helper.absolutePos(new BlockPos(4, 2, 4));
    Culture culture = Culture.HELLENIC;
    AABB box = new AABB(pos).inflate(6.0, 4.0, 6.0);
    for (int kill = 0; kill < 25; kill++) {
      AbstractMythicCreature creature = Compat.create(ModEntities.creature(culture), level);
      assertTrue(creature != null, "could not create the " + culture + " creature");
      creature.setPos(pos.getX(), pos.getY(), pos.getZ());
      level.addFreshEntity(creature);
      Compat.hurt(level, creature, level.damageSources().generic(), 1000.0f);
    }
    int coins = 0;
    boolean countsMatch = true;
    for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, box)) {
      if (item.getItem().is(ModItems.currency(culture))) {
        coins += item.getItem().getCount();
        if (item.getItem().getCount() < 1 || item.getItem().getCount() > 3) {
          countsMatch = false;
        }
      }
    }
    assertTrue(coins > 0, culture + " creatures never dropped coins over 25 kills");
    assertTrue(countsMatch, "coin drops should be stacks of one to three");
    helper.succeed();
  }

  public static void guardianBossBarTracksHealth(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    BlockPos pos = helper.absolutePos(new BlockPos(4, 2, 4));
    AbstractMythicCreature guardian = Compat.create(ModEntities.creature(Culture.EGYPTIAN), level);
    assertTrue(guardian != null, "could not create the guardian");
    guardian.setPos(pos.getX(), pos.getY(), pos.getZ());
    level.addFreshEntity(guardian);
    guardian.aiStep();
    assertTrue(guardian.bossBar().getProgress() == 1.0f, "a fresh guardian has a full bar");
    assertTrue(guardian.bossBar().isVisible(), "the bar is shown by default");
    guardian.setHealth(guardian.getMaxHealth() / 2.0f);
    guardian.aiStep();
    assertTrue(
        Math.abs(guardian.bossBar().getProgress() - 0.5f) < 0.01f,
        "the bar follows the guardian's health");
    Settings original = MythicVillagesFeature.settings();
    try {
      MythicVillagesFeature.INSTANCE.setConfig(
          new Settings(
              1.0,
              1.0,
              0.6,
              1.0,
              Settings.DEFAULT_LEASH_RADIUS,
              false,
              Settings.DEFAULT_RELIC_COOLDOWN,
              EnumSet.allOf(Culture.class)));
      guardian.aiStep();
      assertTrue(!guardian.bossBar().isVisible(), "the guardianBossBar setting hides the bar");
    } finally {
      MythicVillagesFeature.INSTANCE.setConfig(original);
    }
    guardian.discard();
    helper.succeed();
  }

  @SuppressWarnings("removal")
  public static void guardianBossBarLeavesWithThePlayer(GameTestHelper helper) {
    ServerPlayer player = TestCompat.mockServerPlayer(helper);
    AbstractMythicCreature guardian =
        helper.spawn(ModEntities.creature(Culture.EGYPTIAN), new BlockPos(4, 2, 4));
    guardian.setNoAi(true);
    guardian.bossBar().addPlayer(player);
    guardian.stopSeenByPlayer(player);
    boolean cleared = guardian.bossBar().getPlayers().isEmpty();
    guardian.discard();
    player.discard();
    assertTrue(cleared, "a player who no longer sees the guardian loses its bar");
    helper.succeed();
  }

  public static void guardianKeepsAndRemembersItsHome(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    BlockPos pos = helper.absolutePos(new BlockPos(4, 2, 4));
    AbstractMythicCreature guardian = Compat.create(ModEntities.creature(Culture.NORSE), level);
    assertTrue(guardian != null, "could not create the guardian");
    guardian.setPos(pos.getX(), pos.getY(), pos.getZ());
    level.addFreshEntity(guardian);
    guardian.aiStep();
    assertTrue(pos.equals(guardian.home()), "the guardian's home is where it first stood");
    assertTrue(guardian.hasHome(), "the guardian is restricted to its home");
    assertTrue(
        guardian.getHomeRadius() == MythicVillagesFeature.settings().guardianLeashRadius(),
        "the leash radius comes from the config");
    assertTrue(
        guardian.isWithinHome(pos.offset(2, 0, 2)), "ground near home is inside the leash");
    assertTrue(
        !guardian.isWithinHome(pos.offset(200, 0, 0)), "far ground is outside the leash");

    CompoundTag saved = TestCompat.saveWithoutId(guardian, level);
    guardian.discard();
    AbstractMythicCreature reloaded = Compat.create(ModEntities.creature(Culture.NORSE), level);
    assertTrue(reloaded != null, "could not create the reloaded guardian");
    TestCompat.loadWithoutId(reloaded, saved, level);
    assertTrue(pos.equals(reloaded.home()), "the home survives a save and load");
    helper.succeed();
  }

  /** A village's golem would otherwise kill its guardian before any player arrives. */
  public static void ironGolemsLeaveGuardiansAlone(GameTestHelper helper) {
    IronGolem golem = Compat.create(EntityType.IRON_GOLEM, helper.getLevel());
    for (Culture culture : Culture.values()) {
      assertTrue(
          !TestCompat.canAttackType(golem, ModEntities.creature(culture), helper.getLevel()), "golems attack the " + culture);
    }
    assertTrue(TestCompat.canAttackType(golem, EntityType.ZOMBIE, helper.getLevel()), "golems no longer attack zombies");
    helper.succeed();
  }

  public static void villagesShareOnePlacement(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    var set = villageSet(level);
    assertTrue(set != null, "the villages have a structure set");
    assertTrue(
        set.placement() instanceof VillagePlacement, "the villages use the village placement");
    for (Culture culture : Culture.values()) {
      assertTrue(
          set.structures().stream()
              .anyMatch(entry ->
                  entry.structure().is(MythicVillagesFeature.data(culture.villageStructureId()))),
          culture + " villages are in the set");
    }
    assertTrue(placementChunks(level, set.placement()) > 0, "villages generate by default");
    helper.succeed();
  }

  public static void switchedOffNoVillagesAndNoMapTrades(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    var placement = villageSet(level).placement();
    FeatureSwitch.with(
        MythicVillagesFeature.INSTANCE,
        false,
        () -> {
          assertTrue(
              placementChunks(level, placement) == 0, "villages generate while the feature is off");
//? if >=26.4.1 {
/*          // Map trades are data, dropped at load by the feature_enabled condition.
          var tradeSets = loadTradeSets(level).lookupOrThrow(Registries.TRADE_SET);
          for (Culture culture : Culture.values()) {
            assertTrue(
                TestCompat.get(
                        tradeSets, MythicVillagesFeature.data(culture.id() + "_level_2"))
                    == null,
                culture + " map trade loads while the feature is off");
          }
*///?} else {
          for (Culture culture : Culture.values()) {
            Villager trader = new Villager(EntityType.VILLAGER, level);
            assertTrue(
                mapOffer(level, trader, culture) == null,
                culture + " map trade is offered while the feature is off");
          }
//?}
        });
//? if >=26.4.1 {
/*    // The same load with the switch restored on keeps the map trades.
    var tradeSets = loadTradeSets(level).lookupOrThrow(Registries.TRADE_SET);
    for (Culture culture : Culture.values()) {
      assertTrue(
          TestCompat.get(tradeSets, MythicVillagesFeature.data(culture.id() + "_level_2"))
              != null,
          culture + " map trade is missing from the loaded registry");
    }
*///?}
    helper.succeed();
  }

//? if >=26.4.1 {
/*  // Loads the data-driven trade sets from the server's resource packs under the current feature
  // switch, so the test checks the feature_enabled condition against a loaded registry.
  @SuppressWarnings("deprecation")
  private static net.minecraft.core.RegistryAccess.Frozen loadTradeSets(ServerLevel level) {
    var data =
        net.minecraft.resources.RegistryDataLoader.WORLD_REGISTRIES.stream()
            .filter(entry -> entry.key().equals(Registries.TRADE_SET))
            .toList();
    assertTrue(data.size() == 1, "trade sets are a loadable registry");
    return net.minecraft.resources.RegistryDataLoader.load(
            level.getServer().getResourceManager(),
            level.registryAccess().listRegistries().toList(),
            data,
            Runnable::run)
        .join();
  }
*///?}

//? if <26.4.1 {
  private static MerchantOffer mapOffer(ServerLevel level, Villager trader, Culture culture) {
//? if >=1.21.11 {
    return new CultureMapTrade(culture).getOffer(level, trader, level.getRandom());
//?} else {
/*    return new CultureMapTrade(culture).getOffer(trader, level.random);
*///?}
  }
//?}

  private static StructureSet villageSet(ServerLevel level) {
    return TestCompat.get(
        level.registryAccess().lookupOrThrow(Registries.STRUCTURE_SET),
        MythicVillagesFeature.data("villages"));
  }

  private static int placementChunks(ServerLevel level, StructurePlacement placement) {
    var state = level.getChunkSource().getGeneratorState();
    int chunks = 0;
    for (int x = 0; x < 96; x++) {
      for (int z = 0; z < 96; z++) {
        if (placement.isStructureChunk(state, x, z)) chunks++;
      }
    }
    return chunks;
  }

  // GameTest servers can run unthrottled while the map worker runs in real time.
  public static final int MAP_TIMEOUT_TICKS = 1500000;

  public static void apprenticeMapSearchDoesNotBlockTheServer(GameTestHelper helper) {
//? if <26.4.1 {
    ServerLevel hills = helper.getLevel().getServer().getLevel(VillageWorldgenTests.HILLS);
    assertTrue(hills != null, "the test world has no hills");
    Villager first = Compat.create(EntityType.VILLAGER, hills);
    assertTrue(first != null, "could not create the first test trader");
    long start = System.nanoTime();
    MerchantOffer immediate = mapOfferWithStructures(hills, first, Culture.HELLENIC);
    long millis = (System.nanoTime() - start) / 1_000_000L;
    assertTrue(millis < 200, "map search blocked the server for " + millis + " ms");
    assertTrue(immediate == null, "the map offer returned before the background search");
    waitForMap(
        helper,
        first,
        hills,
        start,
        () -> {
          Long firstTarget = mapTarget(first, hills);
          assertTrue(firstTarget != null, "the first map has no saved target");
          Villager second = Compat.create(EntityType.VILLAGER, hills);
          assertTrue(second != null, "could not create the second test trader");
          var data = TestCompat.withProfession(
              second.getVillagerData(), ModProfessions.profession(Culture.JAPANESE));
          // Keep the novice offers, as if the apprentice saved before the map arrived.
          second.setVillagerData(TestCompat.withLevel(data, 1));
          second.getOffers();
          second.setVillagerData(TestCompat.withLevel(data, 2));
          ServerPlayer buyer = TestCompat.mockServerPlayer(helper);
          buyer.addEffect(new MobEffectInstance(MobEffects.HERO_OF_THE_VILLAGE, MAP_TIMEOUT_TICKS));
          boolean previous = TestCompat.forceStructures;
          // The test server has structures off. A failed first attempt must allow a retry.
          TestCompat.interactOn(buyer, second, InteractionHand.MAIN_HAND);
          buyer.closeContainer();
          TestCompat.forceStructures = true;
          try {
            TestCompat.interactOn(buyer, second, InteractionHand.MAIN_HAND);
            buyer.closeContainer();
            TestCompat.interactOn(buyer, second, InteractionHand.MAIN_HAND);
          } finally {
            TestCompat.forceStructures = previous;
          }
          assertTrue(second.getTradingPlayer() == buyer, "the apprentice shop did not open");
          int[] quotes =
              second.getOffers().stream().mapToInt(MerchantOffer::getSpecialPriceDiff).toArray();
          waitForMap(
              helper,
              second,
              hills,
              System.nanoTime(),
              () -> {
                var offers = second.getOffers();
                assertTrue(offers.size() == quotes.length + 1, "expected one extra offer");
                assertTrue(offers.get(quotes.length).getSpecialPriceDiff() == -3,
                    "the new map missed the Hero I discount");
                for (int i = 0; i < quotes.length; i++) {
                  assertTrue(offers.get(i).getSpecialPriceDiff() == quotes[i],
                      "adding the map changed an existing quote");
                }
                buyer.closeContainer();
                TestCompat.interactOn(buyer, second, InteractionHand.MAIN_HAND);
                Long secondTarget = mapTarget(second, hills);
                assertTrue(secondTarget != null, "the second map has no saved target");
                assertTrue(
                    !firstTarget.equals(secondTarget),
                    "successive maps point at the same village: " + firstTarget);
                Villager missing = Compat.create(EntityType.VILLAGER, helper.getLevel());
                assertTrue(missing != null, "could not create the missing-destination trader");
                mapOfferWithStructures(helper.getLevel(), missing, Culture.EGYPTIAN);
                helper.runAfterDelay(
                    10,
                    () -> {
                      assertTrue(
                          mapTarget(missing, helper.getLevel()) == null,
                          "a map was offered when the destination culture has no village");
                      assertTrue(
                          second.getOffers().stream()
                                  .filter(offer -> offer.getResult().is(Items.FILLED_MAP))
                                  .count() == 1,
                          "reopening the shop duplicated the apprentice map");
                      helper.succeed();
                    });
              });
        });
//?} else {
/*    helper.succeed();
*///?}
  }

//? if <26.4.1 {
  // The test server starts with structures off; the search reads that flag synchronously before it
  // hands work to its worker.
  private static MerchantOffer mapOfferWithStructures(
      ServerLevel level, Villager trader, Culture culture) {
    boolean previous = TestCompat.forceStructures;
    TestCompat.forceStructures = true;
    try {
      return mapOffer(level, trader, culture);
    } finally {
      TestCompat.forceStructures = previous;
    }
  }
//?}

  private static void waitForMap(
      GameTestHelper helper, Villager trader, ServerLevel level, long start, Runnable next) {
    helper.runAfterDelay(
        10,
        () -> {
          if (mapTarget(trader, level) != null) {
            next.run();
          } else {
            assertTrue(System.nanoTime() - start < 60_000_000_000L, "map search exceeded one minute");
            waitForMap(helper, trader, level, start, next);
          }
        });
  }

  private static Long mapTarget(Villager trader, ServerLevel level) {
    for (MerchantOffer offer : trader.getOffers()) {
      if (offer.getResult().is(Items.FILLED_MAP)) {
        long target = TestCompat.mapTarget(level, offer.getResult());
        if (target != Long.MIN_VALUE) return target;
      }
    }
    return null;
  }

  public static void merchantsSellMapsToTheNextCulture(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    BlockPos target = helper.absolutePos(new BlockPos(40, 2, 40));
    var structures = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
    for (Culture culture : Culture.values()) {
      Culture next = CultureMapTrade.neighbour(culture);
      assertTrue(next != culture, "a merchant points to a different culture");
      assertTrue(
          TestCompat.tagSize(structures, CultureMapTrade.mapTag(next)) == 1,
          next + " has a map tag with its village");
//? if >=26.4.1 {
/*      // Trades are data here: the culture's level 2 trade set must hold the next culture's map.
      var tradeSet =
          TestCompat.get(
              level.registryAccess().lookupOrThrow(Registries.TRADE_SET),
              MythicVillagesFeature.data(culture.id() + "_level_2"));
      assertTrue(tradeSet != null, culture + " has a level 2 trade set");
      Identifier map = MythicVillagesFeature.data(next.id() + "/village_map");
      assertTrue(
          tradeSet.trades().stream().anyMatch(trade -> trade.is(map)),
          culture + " merchants sell the " + next + " village map");
*///?} else {
      MerchantOffer offer = CultureMapTrade.buildOffer(level, next, target);
      assertTrue(offer.getResult().is(Items.FILLED_MAP), "the map trade sells a filled map");
      assertTrue(TestCompat.costItemA(offer) == Items.EMERALD, "the map costs emeralds");
      assertTrue(TestCompat.costItemB(offer) == Items.COMPASS, "the map also costs a compass");
//?}
    }
    helper.succeed();
  }

  private static void verifyDrop(ServerLevel level, BlockPos pos, Culture culture) {
    AbstractMythicCreature creature = Compat.create(ModEntities.creature(culture), level);
    assertTrue(creature != null, "could not create the " + culture + " creature");
    creature.setPos(pos.getX(), pos.getY(), pos.getZ());
    level.addFreshEntity(creature);
    boolean hurt = Compat.hurt(level, creature, level.damageSources().generic(), 1000.0f);
    assertTrue(hurt && !creature.isAlive(), culture + " creature did not die from lethal damage");
    AABB box = new AABB(pos).inflate(6.0, 4.0, 6.0);
    boolean droppedTrophy = false;
    for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, box)) {
      if (item.getItem().is(ModItems.trophy(culture))) {
        droppedTrophy = true;
      }
    }
    assertTrue(droppedTrophy, culture + " creature did not drop its trophy");
  }

  private static float baseHealth(Culture culture) {
    return switch (culture) {
      case HELLENIC -> 60.0f;
      case NORSE -> 45.0f;
      case EGYPTIAN -> 50.0f;
      case JAPANESE -> 40.0f;
    };
  }

  private static double baseDamage(Culture culture) {
    return switch (culture) {
      case HELLENIC -> 8.0;
      case NORSE -> 7.0;
      case EGYPTIAN -> 6.0;
      case JAPANESE -> 6.0;
    };
  }

  private static void assertRecipe(ServerLevel level, Identifier id, Item result) {
    ItemStack stack = TestCompat.recipeResult(level, id);
    assertTrue(stack != null, "missing recipe " + id);
    assertTrue(stack.is(result), "recipe " + id + " does not make " + result);
  }

  private static void loadChunks(ServerLevel level, BlockPos pos) {
    int chunkX = pos.getX() >> 4;
    int chunkZ = pos.getZ() >> 4;
    for (int dz = -1; dz <= 1; dz++) {
      for (int dx = -1; dx <= 1; dx++) {
        level.setChunkForced(chunkX + dx, chunkZ + dz, true);
        level.getChunk(chunkX + dx, chunkZ + dz);
      }
    }
  }

  private static List<MerchantOffer> offersAtLevel(
      ServerLevel level, VillagerProfession profession, int professionLevel) {
    Villager villager = Compat.create(EntityType.VILLAGER, level);
    assertTrue(villager != null, "could not create a villager");
    var data = TestCompat.withProfession(villager.getVillagerData(), profession);
    villager.setVillagerData(TestCompat.withLevel(data, professionLevel));
    List<MerchantOffer> offers = villager.getOffers();
    assertTrue(!offers.isEmpty(), "merchant level " + professionLevel + " has no offers");
    return offers;
  }

  private static void assertOffer(
      List<MerchantOffer> offers,
      Item cost,
      int costCount,
      Item result,
      int resultCount,
      String message) {
    boolean found =
        offers.stream()
            .anyMatch(offer ->
                TestCompat.costItemA(offer) == cost
                    && TestCompat.costCountA(offer) == costCount
                    && offer.getResult().is(result)
                    && offer.getResult().getCount() == resultCount);
    assertTrue(found, message);
  }

  private static void assertTrue(boolean condition, String message) {
    if (!condition) {
      throw new AssertionError(message);
    }
  }
}
