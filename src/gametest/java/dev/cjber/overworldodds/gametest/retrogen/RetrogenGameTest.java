package dev.cjber.overworldodds.gametest.retrogen;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.gametest.FeatureSwitch;
import dev.cjber.overworldodds.retrogen.PlacedStructures;
import dev.cjber.overworldodds.retrogen.RetrogenFeature;
import dev.cjber.overworldodds.retrogen.Settings;
import dev.cjber.overworldodds.retrogen.StructureRetrogen;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.chunk.ChunkAccess;
//? if >=1.21 {
import net.minecraft.world.level.chunk.status.ChunkStatus;
//?} else {
/*import net.minecraft.world.level.chunk.ChunkStatus;
*///?}
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.Vec3;

public final class RetrogenGameTest {
  private static final ResourceLocation DUNGEON_ID = OverworldOdds.id("retrogen/test_dungeon");
  private static final String DUNGEON = DUNGEON_ID.toString();
  private static final String BLOCKER = OverworldOdds.id("retrogen/test_blocker").toString();

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
  public void placesStructureWithLootOnce(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    int chunkX = chunkX(helper, 64);
    int chunkZ = chunkZ(helper, 64);
    // Generate the chunks first so the test mirrors a world made before the structure existed.
    prepareChunks(level, chunkX, chunkZ);

    Structure structure = dungeon(level);
    helper.assertTrue(structure != null, "test structure should be registered");
    ChunkAccess chunk = chunk(level, chunkX, chunkZ);
    helper.assertTrue(!hasStart(chunk, structure), "structure should not exist before retrogen");

    CommandSourceStack source = source(level, chunkX, chunkZ);
    helper.assertTrue(exec(source, "odds retrogen list") > 0, "list should report structures");
    int placed = exec(source, "odds retrogen run " + DUNGEON + " 0");
    helper.assertTrue(placed == 1, "first run should place one structure, got " + placed);

    StructureStart start = chunk(level, chunkX, chunkZ).getStartForStructure(structure);
    helper.assertTrue(start != null && start.isValid(), "start should be saved in the chunk");
    BoundingBox box = start.getBoundingBox();
    helper.assertTrue(hasBlock(level, box, Blocks.GOLD_BLOCK), "structure blocks should be placed");
    BlockPos chestPos = find(level, box, Blocks.CHEST);
    helper.assertTrue(chestPos != null, "structure chest should be placed");
    BlockEntity entity = level.getBlockEntity(chestPos);
    helper.assertTrue(entity instanceof ChestBlockEntity, "chest block entity should exist");
    ChestBlockEntity chest = (ChestBlockEntity) entity;
    chest.unpackLootTable(null);
    boolean hasDiamond = false;
    for (int slot = 0; slot < chest.getContainerSize(); slot++) {
      hasDiamond |= chest.getItem(slot).is(Items.DIAMOND);
    }
    helper.assertTrue(hasDiamond, "chest should hold loot from its loot table");

    helper.assertTrue(
        PlacedStructures.get(level)
            .contains(PlacedStructures.key(level, DUNGEON_ID, chunkX, chunkZ)),
        "placement should be recorded");
    int second = exec(source, "odds retrogen run " + DUNGEON + " 0");
    helper.assertTrue(second == 0, "second run should place nothing, got " + second);
    helper.assertTrue(
        chunk(level, chunkX, chunkZ).getStartForStructure(structure) == start,
        "second run must not replace the existing start");
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
  public void previewDoesNotModifyWorld(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    int chunkX = chunkX(helper, 72);
    int chunkZ = chunkZ(helper, 72);
    prepareChunks(level, chunkX, chunkZ);
    CommandSourceStack source = source(level, chunkX, chunkZ);

    int previewed = exec(source, "odds retrogen preview " + DUNGEON + " 0");
    helper.assertTrue(previewed == 1, "preview should report one structure, got " + previewed);
    helper.assertTrue(
        !hasStart(chunk(level, chunkX, chunkZ), dungeon(level)), "preview must not add a start");
    helper.assertTrue(
        !PlacedStructures.get(level)
            .contains(PlacedStructures.key(level, DUNGEON_ID, chunkX, chunkZ)),
        "preview must not record a placement");
    helper.assertTrue(
        !hasBlockNear(level, chunkX, chunkZ, Blocks.CHEST), "preview must not place blocks");

    int placed = exec(source, "odds retrogen run " + DUNGEON + " 0");
    helper.assertTrue(placed == 1, "run after preview should place one structure, got " + placed);
    StructureStart after = chunk(level, chunkX, chunkZ).getStartForStructure(dungeon(level));
    helper.assertTrue(after != null && after.isValid(), "run should add the start");
    helper.assertTrue(
        hasBlock(level, after.getBoundingBox(), Blocks.GOLD_BLOCK), "run should place the blocks");
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
  public void skipsOverlappingStructureStart(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    int chunkX = chunkX(helper, 80);
    int chunkZ = chunkZ(helper, 80);
    prepareChunks(level, chunkX, chunkZ);
    CommandSourceStack source = source(level, chunkX, chunkZ);

    int blocker = exec(source, "odds retrogen run " + BLOCKER + " 0");
    helper.assertTrue(blocker == 1, "blocker should be placed first, got " + blocker);

    StructureRetrogen.Result result =
        StructureRetrogen.run(
            level, DUNGEON_ID, 0, centre(chunkX, chunkZ), false, RetrogenFeature.INSTANCE.config());
    helper.assertTrue(result.placed() == 0, "overlapping dungeon must not be placed");
    helper.assertTrue(
        result.overlaps() == 1, "overlap should be counted, got " + result.overlaps());
    helper.assertTrue(
        !hasStart(chunk(level, chunkX, chunkZ), dungeon(level)),
        "no dungeon start should be added");
    helper.assertTrue(
        !PlacedStructures.get(level)
            .contains(PlacedStructures.key(level, DUNGEON_ID, chunkX, chunkZ)),
        "overlapping dungeon must not be recorded");
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
  public void settingsSetTheDefaultRadiusAndPlacementLimit(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    int chunkX = chunkX(helper, 88);
    int chunkZ = chunkZ(helper, 88);
    prepareChunks(level, chunkX, chunkZ);
    CommandSourceStack source = source(level, chunkX, chunkZ);

    withSettings(
        new Settings(0, 1, List.of(), 0),
        () -> {
          int placed = exec(source, "odds retrogen run " + DUNGEON);
          helper.assertTrue(placed == 1, "default radius 0 should place one, got " + placed);
        });

    int before = PlacedStructures.get(level).size();
    withSettings(
        new Settings(8, 32, List.of(), 1),
        () -> {
          StructureRetrogen.Result preview =
              StructureRetrogen.run(
                  level, null, 1, centre(chunkX, chunkZ), true, RetrogenFeature.INSTANCE.config());
          helper.assertTrue(
              preview.placed() == 1, "limit should stop after one: " + preview.placed());
          helper.assertTrue(preview.limitReached(), "limit should be reported");
        });
    helper.assertTrue(PlacedStructures.get(level).size() == before, "preview must not record");
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
  public void settingsRejectLargeRadiusAndDisabledStructure(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    int chunkX = chunkX(helper, 96);
    int chunkZ = chunkZ(helper, 96);
    prepareChunks(level, chunkX, chunkZ);
    CommandSourceStack source = source(level, chunkX, chunkZ);
    String run = "odds retrogen run " + DUNGEON;

    withSettings(
        new Settings(8, 1, List.of(), 0),
        () ->
            helper.assertTrue(exec(source, run + " 2") == 0, "radius above maxRadius is rejected"));
    withSettings(
        new Settings(8, 32, List.of(DUNGEON), 0),
        () -> {
          helper.assertTrue(exec(source, run + " 0") == 0, "disabled structure is rejected");
          StructureRetrogen.Result direct =
              StructureRetrogen.run(
                  level,
                  DUNGEON_ID,
                  0,
                  centre(chunkX, chunkZ),
                  false,
                  RetrogenFeature.INSTANCE.config());
          helper.assertTrue(direct.placed() == 0, "the engine must skip a disabled structure");
        });
    helper.assertTrue(
        !hasStart(chunk(level, chunkX, chunkZ), dungeon(level)), "nothing should be placed yet");
    helper.assertTrue(exec(source, run + " 0") == 1, "places once no longer disabled");
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
  public void statusListAndHelpWork(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    int chunkX = chunkX(helper, 104);
    int chunkZ = chunkZ(helper, 104);
    prepareChunks(level, chunkX, chunkZ);
    CommandSourceStack source = source(level, chunkX, chunkZ);

    exec(source, "odds retrogen run " + DUNGEON + " 0");
    helper.assertTrue(exec(source, "odds retrogen status") > 0, "status counts the placement");
    helper.assertTrue(exec(source, "odds retrogen list") > 0, "list reports structures");
    helper.assertTrue(exec(source, "odds retrogen list 9999") == 0, "a missing page fails");
    helper.assertTrue(exec(source, "odds retrogen") == 1, "the root command shows help");
    helper.assertTrue(exec(source, "odds retrogen run all 0") >= 0, "run all executes");
    helper.succeed();
  }

  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
  public void unloadedChunksAreSkipped(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    BlockPos centre = new BlockPos(100000, 100, 100000);
    ChunkPos centreChunk = new ChunkPos(centre);
    helper.assertTrue(
        level.getChunkSource().getChunk(centreChunk.x, centreChunk.z, ChunkStatus.FULL, false)
            == null,
        "test chunk should start unloaded");

    StructureRetrogen.Result result =
        StructureRetrogen.run(level, null, 0, centre, false, RetrogenFeature.INSTANCE.config());
    helper.assertTrue(result.placed() == 0, "an unloaded centre places nothing");
    helper.assertTrue(result.unloadedChunks() == 1, "the unloaded centre is counted");
    helper.assertTrue(
        level.getChunkSource().getChunk(centreChunk.x, centreChunk.z, ChunkStatus.FULL, false)
            == null,
        "run must not generate new terrain");
    helper.succeed();
  }

  /** A switched-off feature has no command and places nothing, even for an operator. */
  @GameTest(template = FabricGameTest.EMPTY_STRUCTURE, timeoutTicks = 200)
  public void switchedOffFeatureHasNoCommand(GameTestHelper helper) {
    ServerLevel level = helper.getLevel();
    int chunkX = chunkX(helper, 112);
    int chunkZ = chunkZ(helper, 112);
    prepareChunks(level, chunkX, chunkZ);
    CommandSourceStack source = source(level, chunkX, chunkZ);

    FeatureSwitch.with(
        RetrogenFeature.INSTANCE,
        false,
        () -> {
          helper.assertTrue(
              exec(source, "odds retrogen run " + DUNGEON + " 0") == 0,
              "the command is unavailable");
          helper.assertTrue(exec(source, "odds retrogen status") == 0, "status is unavailable");
        });
    helper.assertTrue(
        !hasStart(chunk(level, chunkX, chunkZ), dungeon(level)), "nothing should be placed");
    helper.assertTrue(
        exec(source, "odds retrogen run " + DUNGEON + " 0") == 1, "switching back on restores it");
    helper.succeed();
  }

  private static void withSettings(Settings settings, Runnable body) {
    Settings saved = RetrogenFeature.INSTANCE.config();
    RetrogenFeature.INSTANCE.setConfig(settings);
    try {
      body.run();
    } finally {
      RetrogenFeature.INSTANCE.setConfig(saved);
    }
  }

  /** The command's result, or 0 when it does not exist, is not allowed or fails. */
  private static int exec(CommandSourceStack source, String command) {
    try {
      return source.getServer().getCommands().getDispatcher().execute(command, source);
    } catch (CommandSyntaxException e) {
      return 0;
    }
  }

  private static int chunkX(GameTestHelper helper, int offset) {
    return (helper.absolutePos(BlockPos.ZERO).getX() >> 4) + offset;
  }

  private static int chunkZ(GameTestHelper helper, int offset) {
    return (helper.absolutePos(BlockPos.ZERO).getZ() >> 4) + offset;
  }

  private static BlockPos centre(int chunkX, int chunkZ) {
    return new ChunkPos(chunkX, chunkZ).getWorldPosition().offset(8, 100, 8);
  }

  private static CommandSourceStack source(ServerLevel level, int chunkX, int chunkZ) {
    return level
        .getServer()
        .createCommandSourceStack()
        .withLevel(level)
        .withPosition(Vec3.atCenterOf(centre(chunkX, chunkZ)));
  }

  private static Structure dungeon(ServerLevel level) {
    return level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(DUNGEON_ID);
  }

  private static ChunkAccess chunk(ServerLevel level, int chunkX, int chunkZ) {
    return level.getChunkSource().getChunk(chunkX, chunkZ, ChunkStatus.FULL, false);
  }

  private static boolean hasStart(ChunkAccess chunk, Structure structure) {
    StructureStart start = chunk.getStartForStructure(structure);
    return start != null && start.isValid();
  }

  private static void prepareChunks(ServerLevel level, int chunkX, int chunkZ) {
    for (int dx = -1; dx <= 1; dx++) {
      for (int dz = -1; dz <= 1; dz++) {
        level.getChunkSource().getChunk(chunkX + dx, chunkZ + dz, ChunkStatus.FULL, true);
      }
    }
  }

  private static boolean hasBlockNear(ServerLevel level, int chunkX, int chunkZ, Block block) {
    BoundingBox around =
        new BoundingBox(
            (chunkX - 1) * 16,
            80,
            (chunkZ - 1) * 16,
            (chunkX + 2) * 16 - 1,
            120,
            (chunkZ + 2) * 16 - 1);
    return hasBlock(level, around, block);
  }

  private static boolean hasBlock(ServerLevel level, BoundingBox box, Block block) {
    return find(level, box, block) != null;
  }

  private static BlockPos find(ServerLevel level, BoundingBox box, Block block) {
    for (BlockPos pos :
        BlockPos.betweenClosed(
            box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
      if (level.getBlockState(pos).is(block)) return pos.immutable();
    }
    return null;
  }
}
