package dev.cjber.overworldodds.ghosts.mischief;

import dev.cjber.overworldodds.OverworldOdds;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.Structure;

/** Tags that let datapacks and other mods choose what Ghosts touch, notice and haunt. */
public final class MischiefTags {
  public static final TagKey<Block> OPENABLES = block("ghosts/openables");
  public static final TagKey<Block> LEVERS = block("ghosts/levers");
  public static final TagKey<Block> BELLS = block("ghosts/bells");
  public static final TagKey<Block> NOTE_BLOCKS = block("ghosts/note_blocks");
  public static final TagKey<Block> SNUFFABLES = block("ghosts/snuffables");
  public static final TagKey<Block> OFF_LIMITS = block("ghosts/off_limits");
  public static final TagKey<EntityType<?>> IGNORED_ENTITIES =
      TagKey.create(Registries.ENTITY_TYPE, OverworldOdds.id("ghosts/ignores"));
  public static final TagKey<Structure> HAUNTED =
      TagKey.create(Registries.STRUCTURE, OverworldOdds.id("ghosts/haunted"));

  private MischiefTags() {}

  private static TagKey<Block> block(String path) {
    return TagKey.create(Registries.BLOCK, OverworldOdds.id(path));
  }
}
