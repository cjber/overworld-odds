package dev.cjber.overworldodds.gametest.holdfasts;

import dev.cjber.overworldodds.compat.Ids;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Each test runs on a fort template placed by the gametest framework, so every check reads the
 * blocks a player would find in the world.
 */
public final class FortTemplateTests {
  static final List<String> FORTS = List.of("hill_fort", "plains_fort");

  private static final String HILL = "overworldodds:holdfasts/hill_fort";
  private static final String PLAINS = "overworldodds:holdfasts/plains_fort";

  /**
   * Template size and the heights the layout promises (see scripts/holdfasts/make_templates.py).
   */
  private static final int SIZE = 17;

  /**
   * The gametest framework places a test template one block above the test origin, so template
   * position (x, y, z) is test position (x, y + 1, z). Every helper below takes template positions.
   */
  private static final BlockPos PLACED = new BlockPos(0, 1, 0);

  private static final int LAST = SIZE - 1;
  private static final int WALL_TOP = 5;
  private static final int SLIT_Y = 4;
  private static final int STEP_FEET = 3;

  /** Stone, cobblestone and stone bricks all resist explosions at 6. */
  private static final float STONE_BLAST_RESISTANCE = 6.0f;

  /** How far past the wall a shot from a slit must fly before it can leave the template. */
  private static final double SIGHT_RANGE = 16.0;

  private static final double EYE_HEIGHT = 1.62;

  /** The highest rise a player walks up without jumping, as a stair or slab allows. */
  private static final double STEP_UP = 0.6;

  private static final ResourceLocation LOOT_TABLE =
      Ids.of("overworldodds", "holdfasts/chests/fort_cache");

  @GameTest(template = HILL)
  public void hillFortWallsResistBlasts(GameTestHelper test) {
    wallsResistBlasts(test);
  }

  @GameTest(template = PLAINS)
  public void plainsFortWallsResistBlasts(GameTestHelper test) {
    wallsResistBlasts(test);
  }

  @GameTest(template = HILL)
  public void hillFortSlitsSeeOut(GameTestHelper test) {
    slitsSeeOut(test);
  }

  @GameTest(template = PLAINS)
  public void plainsFortSlitsSeeOut(GameTestHelper test) {
    slitsSeeOut(test);
  }

  @GameTest(template = HILL)
  public void hillFortStepReachableFromGate(GameTestHelper test) {
    stepReachableFromGate(test);
  }

  @GameTest(template = PLAINS)
  public void plainsFortStepReachableFromGate(GameTestHelper test) {
    stepReachableFromGate(test);
  }

  @GameTest(template = HILL)
  public void hillFortIsUnmannedWithOneCache(GameTestHelper test) {
    unmannedWithOneCache(test, "hill_fort");
  }

  @GameTest(template = PLAINS)
  public void plainsFortIsUnmannedWithOneCache(GameTestHelper test) {
    unmannedWithOneCache(test, "plains_fort");
  }

  /** Every wall block except the gate leaves resists explosions like stone. */
  private static void wallsResistBlasts(GameTestHelper test) {
    int checked = 0;
    for (BlockPos pos : wallRing()) {
      for (int y = 1; y <= WALL_TOP + 1; y++) {
        BlockPos at = pos.atY(y);
        BlockState state = state(test, at);
        if (state.isAir() || state.getBlock() instanceof FenceGateBlock) {
          continue;
        }
        float resistance = state.getBlock().getExplosionResistance();
        test.assertTrue(
            resistance >= STONE_BLAST_RESISTANCE,
            state.getBlock().getName().getString()
                + " at "
                + at
                + " has blast resistance "
                + resistance);
        checked++;
      }
    }
    test.assertTrue(checked > 4 * LAST * 4, "the wall has only " + checked + " blocks");
    test.succeed();
  }

  /**
   * Every slit has a defender's standing spot behind it on the firing step, and a straight shot
   * from that defender's eyes through the slit leaves the fort without touching a block. Slits face
   * all four sides, with no stretch of wall wider than four blocks left uncovered.
   */
  private static void slitsSeeOut(GameTestHelper test) {
    List<BlockPos> slits = slits(test);
    for (Direction side : Direction.Plane.HORIZONTAL) {
      List<Integer> along = new ArrayList<>();
      for (BlockPos slit : slits) {
        if (outward(slit) == side) {
          along.add(side.getAxis() == Direction.Axis.Z ? slit.getX() : slit.getZ());
        }
      }
      test.assertTrue(along.size() >= 4, side + " wall has " + along.size() + " slits");
      along.sort(Integer::compare);
      for (int i = 1; i < along.size(); i++) {
        int gap = along.get(i) - along.get(i - 1);
        // The gate sits between two slits on the south side and is covered from both of them.
        boolean acrossGate = side == Direction.SOUTH && along.get(i - 1) < 8 && along.get(i) > 8;
        test.assertTrue(gap <= 3 || acrossGate, side + " wall leaves " + gap + " blocks uncovered");
      }
    }
    for (BlockPos slit : slits) {
      Direction out = outward(slit);
      BlockPos stand = slit.relative(out.getOpposite()).atY(STEP_FEET);
      test.assertTrue(standable(test, stand), "no firing step behind the slit at " + slit);
      Vec3 eye =
          test.absoluteVec(Vec3.atBottomCenterOf(PLACED.offset(stand)).add(0, EYE_HEIGHT, 0));
      Vec3 target = eye.add(Vec3.atLowerCornerOf(out.getNormal()).scale(SIGHT_RANGE));
      BlockHitResult hit = firstCollision(test, eye, target);
      test.assertTrue(
          hit == null || !insideTemplate(test, hit.getBlockPos()),
          "the shot from the slit at "
              + slit
              + " hits "
              + (hit == null ? "" : templatePos(test, hit.getBlockPos())));
    }
    test.succeed();
  }

  /**
   * With the gate open, a player walking in from the gate can climb onto the firing step behind
   * every slit. Walking means stepping to a neighbouring spot with a floor below and two free
   * blocks of headroom, rising no more than a stair step, so no jump is needed.
   */
  private static void stepReachableFromGate(GameTestHelper test) {
    BlockPos gate = null;
    for (int x = 0; x < SIZE; x++) {
      BlockPos pos = new BlockPos(x, 1, LAST);
      BlockState state = state(test, pos);
      if (state.getBlock() instanceof FenceGateBlock) {
        test.setBlock(PLACED.offset(pos), state.setValue(FenceGateBlock.OPEN, true));
        gate = pos;
      }
    }
    test.assertTrue(gate != null, "the south wall has no gate");
    Set<BlockPos> reached = new HashSet<>();
    ArrayDeque<BlockPos> queue = new ArrayDeque<>();
    reached.add(gate);
    queue.add(gate);
    while (!queue.isEmpty()) {
      BlockPos at = queue.poll();
      for (Direction direction : Direction.Plane.HORIZONTAL) {
        for (int climb = -1; climb <= 1; climb++) {
          BlockPos next = at.relative(direction).above(climb);
          if (!insideFootprint(next) || reached.contains(next) || !standable(test, next)) {
            continue;
          }
          // A stair is climbed half by half: first onto its near half, then onto its top.
          double near = nearFeet(test, next, direction);
          if (near - feet(test, at) > STEP_UP || feet(test, next) - near > STEP_UP) {
            continue;
          }
          // Climbing needs headroom above the starting spot, dropping needs it above the next.
          if (climb > 0 && !free(test, at.above(2))) {
            continue;
          }
          if (climb < 0 && !free(test, next.above(2))) {
            continue;
          }
          reached.add(next);
          queue.add(next);
        }
      }
    }
    for (BlockPos slit : slits(test)) {
      BlockPos stand = slit.relative(outward(slit).getOpposite()).atY(STEP_FEET);
      test.assertTrue(
          reached.contains(stand),
          "the firing step behind the slit at " + slit + " cannot be reached from the gate");
    }
    test.succeed();
  }

  /** No mobs come with the fort, and its one chest draws from the fort cache loot table. */
  private static void unmannedWithOneCache(GameTestHelper test, String fort) {
    AABB box =
        AABB.of(
            BoundingBox.fromCorners(
                absolute(test, BlockPos.ZERO), absolute(test, new BlockPos(SIZE, 8, SIZE))));
    List<Entity> entities =
        test.getLevel().getEntities((Entity) null, box, entity -> !(entity instanceof Player));
    test.assertTrue(entities.isEmpty(), fort + " comes with entities: " + entities);
    var template =
        test.getLevel()
            .getStructureManager()
            .get(Ids.of("overworldodds", "holdfasts/" + fort))
            .orElseThrow();
    var chests = template.filterBlocks(BlockPos.ZERO, new StructurePlaceSettings(), Blocks.CHEST);
    test.assertTrue(chests.size() == 1, fort + " has " + chests.size() + " chests");
    var nbt = chests.get(0).nbt();
    test.assertTrue(
        nbt != null && LOOT_TABLE.toString().equals(nbt.getString("LootTable")),
        fort + " chest does not use " + LOOT_TABLE);
    test.assertBlockPresent(Blocks.CHEST, PLACED.offset(chests.get(0).pos()));
    test.succeed();
  }

  private static List<BlockPos> wallRing() {
    List<BlockPos> ring = new ArrayList<>();
    for (int x = 0; x < SIZE; x++) {
      for (int z = 0; z < SIZE; z++) {
        if (x == 0 || z == 0 || x == LAST || z == LAST) {
          ring.add(new BlockPos(x, 0, z));
        }
      }
    }
    return ring;
  }

  /** Slits are the open gaps at slit height in the wall, between solid blocks above and below. */
  private static List<BlockPos> slits(GameTestHelper test) {
    List<BlockPos> slits = new ArrayList<>();
    for (BlockPos pos : wallRing()) {
      BlockPos at = pos.atY(SLIT_Y);
      if (free(test, at) && !free(test, at.below()) && !free(test, at.above())) {
        slits.add(at);
      }
    }
    return slits;
  }

  private static Direction outward(BlockPos wall) {
    if (wall.getZ() == 0) {
      return Direction.NORTH;
    }
    if (wall.getZ() == LAST) {
      return Direction.SOUTH;
    }
    return wall.getX() == 0 ? Direction.WEST : Direction.EAST;
  }

  private static boolean free(GameTestHelper test, BlockPos pos) {
    return state(test, pos).getCollisionShape(test.getLevel(), absolute(test, pos)).isEmpty();
  }

  /**
   * A player's feet fit at {@code pos}: a floor at least half a block tall below, two free blocks.
   */
  private static boolean standable(GameTestHelper test, BlockPos pos) {
    return feet(test, pos) >= pos.getY() - 0.5 && free(test, pos) && free(test, pos.above());
  }

  /**
   * The height a player standing at {@code pos} has their feet at, or minus infinity with no floor.
   */
  private static double feet(GameTestHelper test, BlockPos pos) {
    BlockPos below = pos.below();
    var floor = state(test, below).getCollisionShape(test.getLevel(), absolute(test, below));
    return floor.isEmpty() ? Double.NEGATIVE_INFINITY : below.getY() + floor.max(Direction.Axis.Y);
  }

  /**
   * The feet height on the half of {@code pos} a player walking in {@code direction} reaches first.
   */
  private static double nearFeet(GameTestHelper test, BlockPos pos, Direction direction) {
    BlockPos below = pos.below();
    double low = direction.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 0.0 : 0.5;
    double top = Double.NEGATIVE_INFINITY;
    for (AABB box :
        state(test, below).getCollisionShape(test.getLevel(), absolute(test, below)).toAabbs()) {
      if (box.max(direction.getAxis()) > low && box.min(direction.getAxis()) < low + 0.5) {
        top = Math.max(top, below.getY() + box.maxY);
      }
    }
    return top;
  }

  private static boolean insideFootprint(BlockPos pos) {
    return pos.getX() >= 0
        && pos.getX() < SIZE
        && pos.getZ() >= 0
        && pos.getZ() < SIZE
        && pos.getY() >= 1;
  }

  private static boolean insideTemplate(GameTestHelper test, BlockPos absolute) {
    return insideFootprint(templatePos(test, absolute));
  }

  private static BlockHitResult firstCollision(GameTestHelper test, Vec3 from, Vec3 to) {
    BlockGetter world = test.getLevel();
    return BlockGetter.traverseBlocks(
        from,
        to,
        world,
        (view, pos) -> view.getBlockState(pos).getCollisionShape(view, pos).clip(from, to, pos),
        view -> null);
  }

  private static BlockState state(GameTestHelper test, BlockPos pos) {
    return test.getBlockState(PLACED.offset(pos));
  }

  private static BlockPos absolute(GameTestHelper test, BlockPos pos) {
    return test.absolutePos(PLACED.offset(pos));
  }

  private static BlockPos templatePos(GameTestHelper test, BlockPos absolute) {
    return test.relativePos(absolute).subtract(PLACED);
  }
}
