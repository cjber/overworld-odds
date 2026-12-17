package dev.cjber.overworldodds.gametest.holdfasts;

import dev.cjber.overworldodds.Feature;
import dev.cjber.overworldodds.Features;
import dev.cjber.overworldodds.config.FeatureEnabledCondition;
import dev.cjber.overworldodds.gametest.FeatureSwitch;
import dev.cjber.overworldodds.holdfasts.HoldfastsFeature;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterLists;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

public final class FortWorldgenTests {
  /** The seed the vanilla test server gives its world. */
  private static final long FIXED_SEED = 0L;

  private static final int SPACING = 36;
  private static final int SEPARATION = 12;
  private static final int SEARCH_CELLS = 5;

  /** Each item the cache can hold, with the largest stack it can roll. */
  private static final Map<Item, Integer> CACHE_ITEMS =
      Map.ofEntries(
          Map.entry(Items.ARROW, 20),
          Map.entry(Items.BREAD, 5),
          Map.entry(Items.COAL, 6),
          Map.entry(Items.TORCH, 8),
          Map.entry(Items.IRON_INGOT, 3),
          Map.entry(Items.FLINT, 5),
          Map.entry(Items.FEATHER, 6),
          Map.entry(Items.STRING, 4),
          Map.entry(Items.LEATHER, 3),
          Map.entry(Items.BOW, 1),
          Map.entry(Items.CROSSBOW, 1),
          Map.entry(Items.SHIELD, 1),
          Map.entry(Items.IRON_SWORD, 1));

  private static final List<Item> ARMS =
      List.of(Items.BOW, Items.CROSSBOW, Items.SHIELD, Items.IRON_SWORD);

  private static ResourceLocation id(String path) {
    return ResourceLocation.fromNamespaceAndPath("overworldodds", "holdfasts/" + path);
  }

  /** The forts spawn on the spacing grid the structure set declares. */
  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
  public void fortsUseTheDeclaredSpacing(GameTestHelper test) {
    var set =
        test.getLevel().registryAccess().registryOrThrow(Registries.STRUCTURE_SET).get(id("forts"));
    test.assertTrue(set != null, "overworldodds:holdfasts/forts is not registered");
    test.assertTrue(
        set.structures().size() == FortTemplateTests.FORTS.size(),
        "overworldodds:holdfasts/forts must list every fort");
    test.assertTrue(
        set.placement() instanceof RandomSpreadStructurePlacement spread
            && spread.spacing() == SPACING
            && spread.separation() == SEPARATION,
        "overworldodds:holdfasts/forts does not use spacing "
            + SPACING
            + " and separation "
            + SEPARATION);
    test.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
  public void hillFortGeneratesNearSpawnOnFixedSeed(GameTestHelper test) {
    assertFortGenerates(test, "hill_fort");
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
  public void plainsFortGeneratesNearSpawnOnFixedSeed(GameTestHelper test) {
    assertFortGenerates(test, "plains_fort");
  }

  /**
   * The search {@code /locate structure} runs, on a full overworld generator with the fixed seed:
   * walk the start chunk of every spacing cell around the origin until one has the fort generate.
   * The test server itself only builds a flat world, so the generator is made here from the vanilla
   * overworld noise settings and biome parameters. On seed 0 the nearest hill fort is about 2200
   * blocks out, because windswept hills and meadows are rare near the origin.
   */
  private static void assertFortGenerates(GameTestHelper test, String fort) {
    ServerLevel world = test.getLevel();
    RegistryAccess registries = world.registryAccess();
    Structure structure = registries.registryOrThrow(Registries.STRUCTURE).get(id(fort));
    test.assertTrue(structure != null, "overworldodds:holdfasts/" + fort + " is not registered");
    var settings =
        registries
            .registryOrThrow(Registries.NOISE_SETTINGS)
            .getHolderOrThrow(NoiseGeneratorSettings.OVERWORLD);
    var biomes =
        MultiNoiseBiomeSource.createFromPreset(
            registries
                .registryOrThrow(Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST)
                .getHolderOrThrow(MultiNoiseBiomeSourceParameterLists.OVERWORLD));
    ChunkGenerator generator = new NoiseBasedChunkGenerator(biomes, settings);
    RandomState noise =
        RandomState.create(
            settings.value(), registries.lookupOrThrow(Registries.NOISE), FIXED_SEED);
    var spread =
        (RandomSpreadStructurePlacement)
            registries.registryOrThrow(Registries.STRUCTURE_SET).get(id("forts")).placement();
    boolean found = false;
    for (int cellX = -SEARCH_CELLS; cellX <= SEARCH_CELLS; cellX++) {
      for (int cellZ = -SEARCH_CELLS; cellZ <= SEARCH_CELLS; cellZ++) {
        ChunkPos chunk =
            spread.getPotentialStructureChunk(FIXED_SEED, cellX * SPACING, cellZ * SPACING);
        StructureStart start =
            structure.generate(
                registries,
                generator,
                biomes,
                noise,
                world.getStructureManager(),
                FIXED_SEED,
                chunk,
                0,
                world,
                structure.biomes()::contains);
        found |= start.isValid();
      }
    }
    test.assertTrue(
        found,
        "no "
            + fort
            + " within "
            + SEARCH_CELLS
            + " spacing cells of the origin on seed "
            + FIXED_SEED);
    test.succeed();
  }

  /** The cache always holds arrows, a few supplies and at most one weapon or shield. */
  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
  public void fortCacheHoldsModestSupplies(GameTestHelper test) {
    ServerLevel world = test.getLevel();
    LootTable table =
        world
            .getServer()
            .reloadableRegistries()
            .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, id("chests/fort_cache")));
    test.assertTrue(table != LootTable.EMPTY, "holdfasts/chests/fort_cache is missing");
    boolean sawArms = false;
    for (long seed = 0; seed < 64; seed++) {
      LootParams parameters =
          new LootParams.Builder(world)
              .withParameter(
                  LootContextParams.ORIGIN, Vec3.atCenterOf(test.absolutePos(BlockPos.ZERO)))
              .create(LootContextParamSets.CHEST);
      List<ItemStack> loot = table.getRandomItems(parameters, seed);
      test.assertTrue(
          loot.size() >= 3 && loot.size() <= 6,
          "seed " + seed + " rolled " + loot.size() + " stacks");
      test.assertTrue(
          loot.stream().anyMatch(stack -> stack.is(Items.ARROW)),
          "seed " + seed + " rolled no arrows");
      long arms = loot.stream().filter(stack -> ARMS.contains(stack.getItem())).count();
      test.assertTrue(arms <= 1, "seed " + seed + " rolled " + arms + " weapons");
      sawArms |= arms == 1;
      for (ItemStack stack : loot) {
        Integer most = CACHE_ITEMS.get(stack.getItem());
        test.assertTrue(most != null, "seed " + seed + " rolled " + stack);
        test.assertTrue(
            stack.getCount() <= most, "seed " + seed + " rolled " + stack.getCount() + " " + stack);
        test.assertTrue(!stack.isEnchanted(), "seed " + seed + " rolled an enchanted " + stack);
        test.assertTrue(
            !stack.isDamageableItem() || stack.isDamaged(),
            "seed " + seed + " rolled an unworn " + stack);
      }
    }
    test.assertTrue(sawArms, "64 rolls never gave a weapon or shield");
    test.succeed();
  }

  /**
   * The structure set loads only while the feature is on, so a switched-off feature adds no forts.
   */
  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE)
  public void fortsLoadOnlyWhileSwitchedOn(GameTestHelper test) {
    Feature<?> feature =
        Features.ALL.stream()
            .filter(candidate -> candidate.id().equals(HoldfastsFeature.ID))
            .findFirst()
            .orElseThrow();
    var condition = new FeatureEnabledCondition(HoldfastsFeature.ID);
    FeatureSwitch.with(
        feature, true, () -> test.assertTrue(condition.test(null), "the condition fails while on"));
    FeatureSwitch.with(
        feature,
        false,
        () -> test.assertTrue(!condition.test(null), "the condition passes while off"));
    test.succeed();
  }
}
