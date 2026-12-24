package dev.cjber.overworldodds.gametest.regionalresources;

import net.minecraft.core.registries.BuiltInRegistries;
import dev.cjber.overworldodds.compat.Compat;
import dev.cjber.overworldodds.gametest.TestCompat;
import com.google.gson.JsonObject;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.compat.Ids;
import dev.cjber.overworldodds.config.ConfigFile;
import dev.cjber.overworldodds.gametest.FeatureSwitch;
import dev.cjber.overworldodds.regionalresources.RegionalResourcesFeature;
import dev.cjber.overworldodds.regionalresources.ResourceConfig;
import dev.cjber.overworldodds.regionalresources.Settings;
import dev.cjber.overworldodds.regionalresources.item.ProspectorsCompassItem;
import dev.cjber.overworldodds.regionalresources.world.RegionMath;
import dev.cjber.overworldodds.regionalresources.world.RegionSearch;
import java.io.IOException;
//? if <26.4.1 {
import java.lang.reflect.Method;
//?}
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.List;
import dev.cjber.overworldodds.platform.Platform;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
//? if <26.4.1 {
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.OreVeinifier;
//?} else {
/*import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunctions;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.material.MaterialRuleContext;
import net.minecraft.world.level.levelgen.material.rule.OreVeinRule;
import net.minecraft.world.level.levelgen.material.rule.RuleEvaluator;
*///?}

public final class RegionalGameTest {
  private static final RegionalResourcesFeature FEATURE = RegionalResourcesFeature.INSTANCE;

  public void regionalOreAndCropSpawning(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    Settings previous = FEATURE.config();
    try {
      int base = 1000 + (int) ((System.nanoTime() / 1_000_000L) % 1_000_000L);
      checkWorldgenRegistered(level);
      checkOreLocking(level, base);
      checkClusterSize(level, base + 100);
      checkCrops(level, base + 200);
      checkDeepslateVariant(level, base + 300);
      checkEmptyRegion(level, base + 400);
      checkBiomeFilter(level, base + 500);
      checkSweetBerryCrop(level, base + 600);
      checkMultipleClusters(level, base + 700);
      checkCommands(level);
      checkReload(level);
      checkVanillaOreVeins(level);
    } catch (AssertionError error) {
      FEATURE.setConfig(previous);
      helper.fail(String.valueOf(error.getMessage()));
      return;
    } catch (RuntimeException error) {
      FEATURE.setConfig(previous);
      helper.fail(String.valueOf(error.getMessage()));
      return;
    }
    FEATURE.setConfig(previous);
    helper.succeed();
  }

  public void netherRegionsAndCompass(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    Settings previous = FEATURE.config();
    try {
      int base = 5000 + (int) ((System.nanoTime() / 1_000_000L) % 1_000_000L);
      checkNetherResourceStaysInTheNether(level, base);
      checkOverworldMapIgnoresNetherResources(level);
      checkFindRadiusCap(level);
      checkFindRefusesOtherDimension(level);
      checkCompass(helper, level);
    } catch (AssertionError | RuntimeException error) {
      FEATURE.setConfig(previous);
      helper.fail(String.valueOf(error.getMessage()));
      return;
    }
    FEATURE.setConfig(previous);
    helper.succeed();
  }

  public void switchedOffLeavesTheWorldAlone(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    Settings previous = FEATURE.config();
    try {
      Settings config = new Settings();
      config.regionChunks = 1;
      config.salt = 81L;
      config.emptyWeight = 0.0;
      config.resources = List.of(ore("gold", "minecraft:gold_block", 4));
      config.normalize();
      FEATURE.setConfig(config);
      int base = 9000 + (int) ((System.nanoTime() / 1_000_000L) % 1_000_000L);
      ChunkPos chunk = new ChunkPos(base, base);
      fillStone(level, chunk);
      FeatureSwitch.with(
          FEATURE,
          false,
          () -> {
            require(
                !tryPlaceFeature(level, RegionalResourcesFeature.REGIONAL_ORE_KEY, chunk),
                "a switched-off feature places no ore");
            require(
                commandRefused(level, "odds regional_resources info"),
                "a switched-off feature has no command");
            ServerPlayer player = mockPlayer(helper);
            ItemStack stack = new ItemStack(RegionalResourcesFeature.PROSPECTORS_COMPASS);
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            stack.use(level, player, InteractionHand.MAIN_HAND);
            require(
                ProspectorsCompassItem.target(stack).isEmpty(),
                "a switched-off compass does not tune");
          });
      require(
          countInChunk(level, chunk, Blocks.GOLD_BLOCK) == 0, "no gold while the feature is off");
      placeFeature(level, RegionalResourcesFeature.REGIONAL_ORE_KEY, chunk);
      require(
          countInChunk(level, chunk, Blocks.GOLD_BLOCK) == 4,
          "the same chunk takes gold once the feature is back on");
    } catch (AssertionError | RuntimeException error) {
      FEATURE.setConfig(previous);
      helper.fail(String.valueOf(error.getMessage()));
      return;
    }
    FEATURE.setConfig(previous);
    helper.succeed();
  }

  private static boolean commandRefused(ServerLevel level, String command) {
    return !TestCompat.runCommand(level.getServer().createCommandSourceStack(), command).success();
  }

  @SuppressWarnings("removal") // the only server-side mock player in this GameTest API
  private static ServerPlayer mockPlayer(GameTestHelper helper) {
    return TestCompat.mockServerPlayer(helper);
  }

  private static ResourceConfig netherOre(String id, String block, int clusterSize) {
    ResourceConfig resource = ore(id, block, clusterSize);
    resource.dimension = ResourceConfig.NETHER;
    resource.minY = 40;
    resource.maxY = 42;
    return resource;
  }

  private static void checkNetherResourceStaysInTheNether(ServerLevel overworld, int base) {
    ServerLevel nether = overworld.getServer().getLevel(Level.NETHER);
    require(nether != null, "the Nether is loaded");
    Settings config = new Settings();
    config.regionChunks = 1;
    config.salt = 71L;
    config.emptyWeight = 0.0;
    config.resources = List.of(netherOre("glow", "minecraft:gold_block", 6));
    config.normalize();
    FEATURE.setConfig(config);
    ChunkPos chunk = new ChunkPos(base, base);
    nether.getChunk(Compat.chunkX(chunk), Compat.chunkZ(chunk));
    for (int x = 0; x < 16; x++) {
      for (int z = 0; z < 16; z++) {
        for (int y = 40; y <= 42; y++) {
          nether.setBlock(
              new BlockPos(chunk.getMinBlockX() + x, y, chunk.getMinBlockZ() + z),
              Blocks.NETHERRACK.defaultBlockState(),
              2);
        }
      }
    }
    placeFeature(nether, RegionalResourcesFeature.REGIONAL_ORE_KEY, chunk);
    int placed = 0;
    for (int x = 0; x < 16; x++) {
      for (int z = 0; z < 16; z++) {
        for (int y = 40; y <= 42; y++) {
          if (nether
              .getBlockState(new BlockPos(chunk.getMinBlockX() + x, y, chunk.getMinBlockZ() + z))
              .is(Blocks.GOLD_BLOCK)) {
            placed++;
          }
        }
      }
    }
    require(
        placed == 6, "a Nether resource fills 6 netherrack blocks in the Nether, found " + placed);

    ChunkPos overworldChunk = new ChunkPos(base, base + 10);
    fillStone(overworld, overworldChunk);
    boolean leaked =
        tryPlaceFeature(overworld, RegionalResourcesFeature.REGIONAL_ORE_KEY, overworldChunk);
    require(!leaked, "a Nether resource places nothing in the Overworld");
  }

  private static void checkOverworldMapIgnoresNetherResources(ServerLevel level) {
    Settings overworldOnly = new Settings();
    overworldOnly.salt = 99L;
    overworldOnly.resources =
        new ArrayList<>(
            List.of(
                ore("gold", "minecraft:gold_block", 4), ore("iron", "minecraft:iron_block", 4)));
    overworldOnly.normalize();
    Settings withNether = new Settings();
    withNether.salt = 99L;
    withNether.resources =
        new ArrayList<>(
            List.of(
                ore("gold", "minecraft:gold_block", 4),
                netherOre("quartz", "minecraft:quartz_block", 4),
                ore("iron", "minecraft:iron_block", 4)));
    withNether.normalize();
    List<RegionMath.WeightedResource> before =
        overworldOnly.weightedResources(ResourceConfig.OVERWORLD);
    List<RegionMath.WeightedResource> after =
        withNether.weightedResources(ResourceConfig.OVERWORLD);
    for (int x = -20; x <= 20; x++) {
      for (int z = -20; z <= 20; z++) {
        int a =
            RegionMath.selectResource(
                level.getSeed(), 99L, x, z, before, overworldOnly.emptyWeight);
        int b =
            RegionMath.selectResource(level.getSeed(), 99L, x, z, after, withNether.emptyWeight);
        String expected = a < 0 ? "empty" : overworldOnly.resources.get(a).id;
        String actual = b < 0 ? "empty" : withNether.resources.get(b).id;
        require(
            expected.equals(actual),
            "region " + x + "," + z + " keeps " + expected + " after adding a Nether resource");
      }
    }
  }

  private static void checkFindRadiusCap(ServerLevel level) {
    Settings config = new Settings();
    config.regionChunks = 8;
    config.salt = 61L;
    config.emptyWeight = 0.0;
    config.maxFindRadius = 4;
    config.resources = List.of(ore("gold", "minecraft:gold_block", 4));
    config.normalize();
    FEATURE.setConfig(config);
    require(
        runCommand(level, "odds regional_resources find gold 4") == 1, "find within the cap runs");
    require(
        runCommand(level, "odds regional_resources find gold 5") == 0,
        "find above the cap is refused");
    require(
        runCommand(level, "odds regional_resources find gold") == 1,
        "find without a radius stays inside the cap");
  }

  private static void checkFindRefusesOtherDimension(ServerLevel level) {
    Settings config = new Settings();
    config.salt = 62L;
    config.emptyWeight = 0.0;
    config.resources = List.of(netherOre("quartz", "minecraft:quartz_block", 4));
    config.normalize();
    FEATURE.setConfig(config);
    require(
        runCommand(level, "odds regional_resources find quartz") == 0,
        "find refuses a Nether resource from the Overworld");
  }

  private static void checkCompass(GameTestHelper helper, ServerLevel level) {
    Settings config = new Settings();
    config.salt = 63L;
    config.emptyWeight = 0.0;
    config.resources =
        new ArrayList<>(
            List.of(
                ore("gold", "minecraft:gold_block", 4),
                netherOre("quartz", "minecraft:quartz_block", 4),
                ore("iron", "minecraft:iron_block", 4)));
    config.normalize();
    FEATURE.setConfig(config);
    List<ResourceConfig> available = RegionSearch.resourcesIn(config, level);
    require(
        available.size() == 2,
        "the compass lists only Overworld resources, found " + available.size());
    require(
        ProspectorsCompassItem.next(available, "").id.equals("gold"),
        "an untuned compass picks the first resource");
    require(
        ProspectorsCompassItem.next(available, "gold").id.equals("iron"),
        "tuning moves to the next resource");
    require(ProspectorsCompassItem.next(available, "iron").id.equals("gold"), "tuning wraps round");

    ServerPlayer player = mockPlayer(helper);
    ItemStack stack = new ItemStack(RegionalResourcesFeature.PROSPECTORS_COMPASS);
    player.setItemInHand(InteractionHand.MAIN_HAND, stack);
    require(ProspectorsCompassItem.target(stack).isEmpty(), "a new compass is untuned");
    stack.use(level, player, InteractionHand.MAIN_HAND);
    require(ProspectorsCompassItem.target(stack).equals("gold"), "the first use tunes to gold");
    stack.use(level, player, InteractionHand.MAIN_HAND);
    require(
        ProspectorsCompassItem.target(stack).equals("gold"),
        "using a tuned compass reads it and keeps the target");
    player.setShiftKeyDown(true);
    stack.use(level, player, InteractionHand.MAIN_HAND);
    require(
        ProspectorsCompassItem.target(stack).equals("iron"),
        "sneak-use tunes to the next resource");
  }

  private static void checkWorldgenRegistered(ServerLevel level) {
    var registry = level.registryAccess().lookupOrThrow(Registries.PLACED_FEATURE);
    PlacedFeature regionalOre = TestCompat.get(registry, RegionalResourcesFeature.REGIONAL_ORE_KEY);
    PlacedFeature regionalCrop = TestCompat.get(registry, RegionalResourcesFeature.REGIONAL_CROP_KEY);
    require(regionalOre != null, "regional ore placed feature is registered");
    require(regionalCrop != null, "regional crop placed feature is registered");
//? if >=26.4.1 {
/*    require(
        BuiltInRegistries.FEATURE_TYPE.containsKey(OverworldOdds.id("regional_ore")),
        "regional ore feature type is registered");
    require(
        level
            .registryAccess()
            .lookupOrThrow(Registries.FEATURE)
            .containsKey(OverworldOdds.id("regional_ore")),
        "regional ore feature is registered");
*///?} else {
    var configured =
        TestCompat.get(
            level.registryAccess().lookupOrThrow(Registries.CONFIGURED_FEATURE),
            ResourceKey.create(
                Registries.CONFIGURED_FEATURE, OverworldOdds.id("regional_ore")));
    require(configured != null, "regional ore configured feature is registered");
//?}
    var biome = level.getBiome(new BlockPos(0, 64, 0));
    var settings = biome.value().getGenerationSettings();
    require(settings.hasFeature(regionalOre), "plains biome has the regional ore feature");
    require(settings.hasFeature(regionalCrop), "plains biome has the regional crop feature");
    PlacedFeature vanillaIron =
        TestCompat.get(
            registry,
            ResourceKey.create(Registries.PLACED_FEATURE, Ids.of("minecraft", "ore_iron_small")));
    require(
        vanillaIron == null || !settings.hasFeature(vanillaIron),
        "default config removes vanilla ore_iron_small from plains");
    PlacedFeature vanillaPumpkin =
        TestCompat.get(
            registry,
            ResourceKey.create(Registries.PLACED_FEATURE, Ids.of("minecraft", "patch_pumpkin")));
    require(
        vanillaPumpkin == null || !settings.hasFeature(vanillaPumpkin),
        "default config removes vanilla patch_pumpkin from plains");
  }

  private static void checkOreLocking(ServerLevel level, int base) {
    Settings config = new Settings();
    config.regionChunks = 2;
    config.salt = 77L;
    config.emptyWeight = 0.0;
    ResourceConfig gold = ore("gold", "minecraft:gold_block", 4);
    ResourceConfig diamond = ore("diamond", "minecraft:diamond_block", 4);
    config.resources = List.of(gold, diamond);
    config.normalize();
    FEATURE.setConfig(config);
    List<RegionMath.WeightedResource> weights = config.weightedResources(ResourceConfig.OVERWORLD);

    int regionBase = base / 4;
    RegionMath.RegionKey goldRegion = null;
    RegionMath.RegionKey diamondRegion = null;
    for (int x = regionBase;
        x < regionBase + 80 && (goldRegion == null || diamondRegion == null);
        x++) {
      int selected =
          RegionMath.selectResource(
              level.getSeed(), config.salt, x, regionBase, weights, config.emptyWeight);
      if (selected == 0 && goldRegion == null) {
        goldRegion = new RegionMath.RegionKey(x, regionBase);
      } else if (selected == 1 && diamondRegion == null) {
        diamondRegion = new RegionMath.RegionKey(x, regionBase);
      }
    }
    require(goldRegion != null, "a region is assigned gold");
    require(diamondRegion != null, "a region is assigned diamond");

    checkLockedRegion(
        level, goldRegion, config.regionChunks, Blocks.GOLD_BLOCK, Blocks.DIAMOND_BLOCK);
    checkLockedRegion(
        level, diamondRegion, config.regionChunks, Blocks.DIAMOND_BLOCK, Blocks.GOLD_BLOCK);
  }

  private static void checkLockedRegion(
      ServerLevel level,
      RegionMath.RegionKey region,
      int regionChunks,
      net.minecraft.world.level.block.Block expected,
      net.minecraft.world.level.block.Block forbidden) {
    int chunkX = region.x() * regionChunks;
    int chunkZ = region.z() * regionChunks;
    checkOreChunk(level, new ChunkPos(chunkX, chunkZ), expected, forbidden, 4);
    checkOreChunk(
        level,
        new ChunkPos(chunkX + regionChunks - 1, chunkZ + regionChunks - 1),
        expected,
        forbidden,
        4);
  }

  private static void checkClusterSize(ServerLevel level, int base) {
    Settings config = new Settings();
    config.regionChunks = 2;
    config.salt = 5L;
    config.emptyWeight = 0.0;
    config.resources = List.of(ore("gold", "minecraft:gold_block", 8));
    config.normalize();
    FEATURE.setConfig(config);
    ChunkPos chunk = new ChunkPos(base, base);
    fillStone(level, chunk);
    placeFeature(level, RegionalResourcesFeature.REGIONAL_ORE_KEY, chunk);
    int gold = countInChunk(level, chunk, Blocks.GOLD_BLOCK);
    require(gold == 8, "clusterSize 8 places 8 gold blocks, found " + gold);
  }

  private static void checkCrops(ServerLevel level, int base) {
    Settings config = new Settings();
    config.regionChunks = 1;
    config.salt = 3L;
    config.emptyWeight = 0.0;
    ResourceConfig pumpkin = new ResourceConfig();
    pumpkin.id = "pumpkin";
    pumpkin.type = "crop";
    pumpkin.block = "minecraft:pumpkin";
    pumpkin.weight = 1.0;
    pumpkin.clusterSize = 8;
    pumpkin.clustersPerChunk = 1;
    config.resources = List.of(pumpkin);
    config.normalize();
    FEATURE.setConfig(config);
    ChunkPos chunk = new ChunkPos(base, base);
    level.getChunk(Compat.chunkX(chunk), Compat.chunkZ(chunk));
    placeFeature(level, RegionalResourcesFeature.REGIONAL_CROP_KEY, chunk);
    int count = countInChunk(level, chunk, Blocks.PUMPKIN);
    require(count > 0 && count <= 8, "crop patch places between 1 and 8 pumpkins, found " + count);
    BlockPos found = findInChunk(level, chunk, Blocks.PUMPKIN);
    require(found != null, "pumpkin patch is present");
    BlockState ground = level.getBlockState(found.below());
    require(
        Compat.isSoil(ground) || ground.is(Blocks.FARMLAND),
        "pumpkins sit on dirt or farmland");
  }

  private static void checkDeepslateVariant(ServerLevel level, int base) {
    Settings config = new Settings();
    config.regionChunks = 1;
    config.salt = 13L;
    config.emptyWeight = 0.0;
    ResourceConfig gold = ore("gold", "minecraft:gold_block", 8);
    gold.deepslateBlock = "minecraft:diamond_block";
    config.resources = List.of(gold);
    config.normalize();
    FEATURE.setConfig(config);
    ChunkPos chunk = new ChunkPos(base, base);
    level.getChunk(Compat.chunkX(chunk), Compat.chunkZ(chunk));
    fillChunk(level, chunk, Blocks.DEEPSLATE.defaultBlockState());
    placeFeature(level, RegionalResourcesFeature.REGIONAL_ORE_KEY, chunk);
    int deepslatePlaced = countInChunk(level, chunk, Blocks.DIAMOND_BLOCK);
    int stonePlaced = countInChunk(level, chunk, Blocks.GOLD_BLOCK);
    require(
        deepslatePlaced == 8,
        "deepslate variant places 8 diamond blocks, found " + deepslatePlaced);
    require(stonePlaced == 0, "deepslate chunk places no stone variant, found " + stonePlaced);
  }

  private static void checkEmptyRegion(ServerLevel level, int base) {
    Settings config = new Settings();
    config.regionChunks = 1;
    config.salt = 21L;
    config.emptyWeight = 1.0;
    config.resources = List.of(ore("gold", "minecraft:gold_block", 4));
    config.normalize();
    FEATURE.setConfig(config);
    List<RegionMath.WeightedResource> weights = config.weightedResources(ResourceConfig.OVERWORLD);
    ChunkPos emptyChunk = null;
    for (int i = 0; i < 64 && emptyChunk == null; i++) {
      int chunkX = base + i;
      int chunkZ = base;
      if (RegionMath.selectResource(
              level.getSeed(), config.salt, chunkX, chunkZ, weights, config.emptyWeight)
          == -1) {
        emptyChunk = new ChunkPos(chunkX, chunkZ);
      }
    }
    require(emptyChunk != null, "an empty region is selected for the test");
    fillStone(level, emptyChunk);
    boolean placed = tryPlaceFeature(level, RegionalResourcesFeature.REGIONAL_ORE_KEY, emptyChunk);
    require(!placed, "empty region places no ore feature");
    require(
        countInChunk(level, emptyChunk, Blocks.GOLD_BLOCK) == 0,
        "empty region places no gold blocks");
  }

  private static void checkBiomeFilter(ServerLevel level, int base) {
    Settings config = new Settings();
    config.regionChunks = 1;
    config.salt = 31L;
    config.emptyWeight = 0.0;
    ResourceConfig gold = ore("gold", "minecraft:gold_block", 4);
    gold.biomes = List.of("#minecraft:is_nether");
    config.resources = List.of(gold);
    config.normalize();
    FEATURE.setConfig(config);
    ChunkPos chunk = new ChunkPos(base, base);
    fillStone(level, chunk);
    boolean blocked = tryPlaceFeature(level, RegionalResourcesFeature.REGIONAL_ORE_KEY, chunk);
    require(!blocked, "ore with a non-matching biome tag places nothing in the Overworld");
    require(
        countInChunk(level, chunk, Blocks.GOLD_BLOCK) == 0,
        "blocked biome filter places no gold blocks");
    gold.biomes = List.of("#minecraft:is_overworld");
    config.normalize();
    FEATURE.setConfig(config);
    fillStone(level, chunk);
    placeFeature(level, RegionalResourcesFeature.REGIONAL_ORE_KEY, chunk);
    require(
        countInChunk(level, chunk, Blocks.GOLD_BLOCK) == 4,
        "matching biome tag places 4 gold blocks");
  }

  private static void checkSweetBerryCrop(ServerLevel level, int base) {
    Settings config = new Settings();
    config.regionChunks = 1;
    config.salt = 41L;
    config.emptyWeight = 0.0;
    ResourceConfig berry = new ResourceConfig();
    berry.id = "sweet_berry";
    berry.type = "crop";
    berry.block = "minecraft:sweet_berry_bush";
    berry.weight = 1.0;
    berry.clusterSize = 8;
    berry.clustersPerChunk = 1;
    config.resources = List.of(berry);
    config.normalize();
    FEATURE.setConfig(config);
    ChunkPos chunk = new ChunkPos(base, base);
    level.getChunk(Compat.chunkX(chunk), Compat.chunkZ(chunk));
    placeFeature(level, RegionalResourcesFeature.REGIONAL_CROP_KEY, chunk);
    int count = countInChunk(level, chunk, Blocks.SWEET_BERRY_BUSH);
    require(
        count > 0 && count <= 8, "sweet berry patch places between 1 and 8 bushes, found " + count);
    BlockPos found = findInChunk(level, chunk, Blocks.SWEET_BERRY_BUSH);
    require(found != null, "sweet berry bush is present");
    BlockState state = level.getBlockState(found);
    require(
        state.getValue(SweetBerryBushBlock.AGE) == 3, "sweet berry bushes are placed fully grown");
    BlockState ground = level.getBlockState(found.below());
    require(
        Compat.isSoil(ground) || ground.is(Blocks.FARMLAND),
        "sweet berry bushes sit on dirt or farmland");
  }

  private static void checkMultipleClusters(ServerLevel level, int base) {
    Settings config = new Settings();
    config.regionChunks = 1;
    config.salt = 51L;
    config.emptyWeight = 0.0;
    ResourceConfig gold = ore("gold", "minecraft:gold_block", 1);
    gold.clustersPerChunk = 4;
    config.resources = List.of(gold);
    config.normalize();
    FEATURE.setConfig(config);
    ChunkPos chunk = new ChunkPos(base, base);
    fillStone(level, chunk);
    placeFeature(level, RegionalResourcesFeature.REGIONAL_ORE_KEY, chunk);
    int goldBlocks = countInChunk(level, chunk, Blocks.GOLD_BLOCK);
    require(
        goldBlocks > 1 && goldBlocks <= 4,
        "clustersPerChunk 4 places between 2 and 4 single-block veins, found " + goldBlocks);
  }

  private static void checkCommands(ServerLevel level) {
    Settings config = new Settings();
    config.regionChunks = 8;
    config.salt = 61L;
    config.emptyWeight = 0.0;
    config.resources = List.of(ore("gold", "minecraft:gold_block", 4));
    config.normalize();
    FEATURE.setConfig(config);
    int info = runCommand(level, "odds regional_resources info");
    require(info == 1, "odds regional_resources info runs");
    int find = runCommand(level, "odds regional_resources find gold");
    require(find == 1, "odds regional_resources find reports a configured resource");
    int missing = runCommand(level, "odds regional_resources find nope");
    require(missing == 0, "odds regional_resources find rejects an unknown resource");
  }

  private static int runCommand(ServerLevel level, String command) {
    var result = TestCompat.runCommand(level.getServer().createCommandSourceStack(), command);
    if (!result.success()) {
      throw new AssertionError("command failed: " + command);
    }
    return result.value();
  }

  /** Vanilla's large veins follow the mode's replacement of their metal. */
  private static void checkVanillaOreVeins(ServerLevel level) {
    Settings config = Settings.defaults();
    FEATURE.setConfig(config);
    Set<Block> iron = veinBlocks(level, false);
    require(iron.isEmpty(), "vanilla iron veins stay off while iron is regional, found " + iron);
    Set<Block> copper = veinBlocks(level, true);
    require(
        copper.isEmpty(), "vanilla copper veins stay off while copper is regional, found " + copper);

    config.resources.removeIf(resource -> resource.id.equals("iron"));
    require(
        veinBlocks(level, false).contains(Blocks.DEEPSLATE_IRON_ORE),
        "iron veins generate while iron is not a regional resource");
    require(veinBlocks(level, true).isEmpty(), "copper veins stay off on their own");

    FeatureSwitch.with(
        FEATURE,
        false,
        () -> {
          require(
              veinBlocks(level, false).contains(Blocks.DEEPSLATE_IRON_ORE),
              "a switched-off feature leaves iron veins alone");
          require(
              veinBlocks(level, true).contains(Blocks.COPPER_ORE),
              "a switched-off feature leaves copper veins alone");
        });
  }

  /** The blocks vanilla's vein generator lays in one chunk where its noise is all vein. */
  private static Set<Block> veinBlocks(ServerLevel level, boolean copper) {
    Set<Block> found = new HashSet<>();
//? if <26.4.1 {
    NoiseChunk.BlockStateFiller veins = veinFiller(level, copper);
//?} else {
/*    OreVeinRule.VeinType type =
        copper ? OreVeinRule.VeinType.COPPER : OreVeinRule.VeinType.IRON;
    DensityFunction all = DensityFunctions.constant(1.0F);
    RandomState random = level.getChunkSource().randomState();
    MaterialRuleContext context =
        new MaterialRuleContext(
            random.materialSystem(),
            random,
            new DensityVolume(16, 128, 16, 0, -64, 0),
            random.samplersWithContext(SamplerContext.EMPTY_UNCACHED),
            null,
            Set.of());
    // Vanilla skips the ore where the filler gap is not negative.
    RuleEvaluator veins =
        type.create(all, all, DensityFunctions.constant(-1.0F)).compile(context);
*///?}
    for (int x = 0; x < 16; x++) {
      for (int z = 0; z < 16; z++) {
        for (int y = -64; y < 64; y++) {
//? if <26.4.1 {
          BlockState state = veins.calculate(new DensityFunction.SinglePointContext(x, y, z));
//?} else {
/*          context.updateXZ(x, z, 0, 0);
          context.updateY(1, 1, Integer.MIN_VALUE, y);
          BlockState state = veins.tryApply(x, y, z);
*///?}
          if (state != null) {
            found.add(state.getBlock());
          }
        }
      }
    }
    return found;
  }

//? if <26.4.1 {
  private static NoiseChunk.BlockStateFiller veinFiller(ServerLevel level, boolean copper) {
    // Protected, and found by its shape so that every loader's names match.
    for (Method method : OreVeinifier.class.getDeclaredMethods()) {
      if (method.getReturnType() == NoiseChunk.BlockStateFiller.class) {
        try {
          method.setAccessible(true);
          return (NoiseChunk.BlockStateFiller)
              method.invoke(
                  null,
                  DensityFunctions.constant(copper ? 1.0 : -1.0),
                  DensityFunctions.constant(-1.0),
                  DensityFunctions.constant(1.0),
                  RandomSource.create(level.getSeed()).forkPositional());
        } catch (ReflectiveOperationException error) {
          throw new AssertionError(error);
        }
      }
    }
    throw new AssertionError("vanilla's vein generator is missing");
  }
//?}

  private static void checkReload(ServerLevel level) {
    Path path = Platform.get().configDir().resolve(ConfigFile.FILE_NAME);
    Settings previous = FEATURE.config();
    String original = null;
    try {
      if (Files.exists(path)) {
        original = Files.readString(path);
      }
      Settings next = new Settings();
      next.regionChunks = 4;
      next.salt = 1234L;
      next.emptyWeight = 0.0;
      next.resources = new ArrayList<>(List.of(ore("gold", "minecraft:gold_block", 4)));
      next.normalize();
      if (path.getParent() != null) {
        Files.createDirectories(path.getParent());
      }
      JsonObject root = new JsonObject();
      root.add(RegionalResourcesFeature.ID, Settings.write(next));
      Files.writeString(path, root.toString());
      int result = runCommand(level, "odds regional_resources reload");
      require(result == 1, "odds regional_resources reload succeeds with a valid config");
      require(
          FEATURE.config().salt == 1234L, "odds regional_resources reload applies the new salt");
      require(
          FEATURE.config().resources.size() == 1,
          "odds regional_resources reload applies the new resource list");
    } catch (IOException error) {
      throw new RuntimeException(error);
    } finally {
      try {
        if (original == null) {
          Files.deleteIfExists(path);
        } else {
          Files.writeString(path, original);
        }
      } catch (IOException error) {
        throw new RuntimeException(error);
      }
      FEATURE.setConfig(previous);
    }
  }

  private static void checkOreChunk(
      ServerLevel level,
      ChunkPos chunk,
      net.minecraft.world.level.block.Block expected,
      net.minecraft.world.level.block.Block forbidden,
      int expectedCount) {
    fillStone(level, chunk);
    placeFeature(level, RegionalResourcesFeature.REGIONAL_ORE_KEY, chunk);
    int expectedBlocks = countInChunk(level, chunk, expected);
    int forbiddenBlocks = countInChunk(level, chunk, forbidden);
    require(
        expectedBlocks == expectedCount,
        "chunk "
            + Compat.chunkX(chunk)
            + ","
            + Compat.chunkZ(chunk)
            + " places "
            + expectedCount
            + " of expected block, found "
            + expectedBlocks);
    require(
        forbiddenBlocks == 0,
        "chunk " + Compat.chunkX(chunk) + "," + Compat.chunkZ(chunk) + " has no other resource, found " + forbiddenBlocks);
  }

  private static void placeFeature(
      ServerLevel level, ResourceKey<PlacedFeature> key, ChunkPos chunk) {
    require(
        tryPlaceFeature(level, key, chunk),
        "placed feature " + key.identifier() + " placed blocks in " + chunk);
  }

  private static boolean tryPlaceFeature(
      ServerLevel level, ResourceKey<PlacedFeature> key, ChunkPos chunk) {
    PlacedFeature feature =
        TestCompat.get(level.registryAccess().lookupOrThrow(Registries.PLACED_FEATURE), key);
    require(feature != null, "placed feature " + key.identifier() + " is registered");
    BlockPos origin = new BlockPos(chunk.getMinBlockX(), 0, chunk.getMinBlockZ());
    return feature.place(
        level, level.getChunkSource().getGenerator(), RandomSource.create(1L), origin);
  }

  private static ResourceConfig ore(String id, String block, int clusterSize) {
    ResourceConfig resource = new ResourceConfig();
    resource.id = id;
    resource.type = "ore";
    resource.block = block;
    resource.deepslateBlock = block;
    resource.weight = 1.0;
    resource.minY = -63;
    resource.maxY = -61;
    resource.clusterSize = clusterSize;
    resource.clustersPerChunk = 1;
    return resource;
  }

  private static void fillStone(ServerLevel level, ChunkPos chunk) {
    fillChunk(level, chunk, Blocks.STONE.defaultBlockState());
  }

  private static void fillChunk(ServerLevel level, ChunkPos chunk, BlockState state) {
    level.getChunk(Compat.chunkX(chunk), Compat.chunkZ(chunk));
    for (int x = 0; x < 16; x++) {
      for (int z = 0; z < 16; z++) {
        for (int y = -63; y <= -61; y++) {
          level.setBlock(
              new BlockPos(chunk.getMinBlockX() + x, y, chunk.getMinBlockZ() + z), state, 2);
        }
      }
    }
  }

  private static int countInChunk(
      ServerLevel level, ChunkPos chunk, net.minecraft.world.level.block.Block block) {
    int count = 0;
    for (int x = 0; x < 16; x++) {
      for (int z = 0; z < 16; z++) {
        for (int y = -64; y <= -50; y++) {
          if (level
              .getBlockState(new BlockPos(chunk.getMinBlockX() + x, y, chunk.getMinBlockZ() + z))
              .is(block)) {
            count++;
          }
        }
      }
    }
    return count;
  }

  private static BlockPos findInChunk(
      ServerLevel level, ChunkPos chunk, net.minecraft.world.level.block.Block block) {
    for (int x = 0; x < 16; x++) {
      for (int z = 0; z < 16; z++) {
        for (int y = -64; y <= -50; y++) {
          BlockPos pos = new BlockPos(chunk.getMinBlockX() + x, y, chunk.getMinBlockZ() + z);
          if (level.getBlockState(pos).is(block)) {
            return pos;
          }
        }
      }
    }
    return null;
  }

  private static void require(boolean condition, String message) {
    if (!condition) {
      throw new AssertionError(message);
    }
  }
}
