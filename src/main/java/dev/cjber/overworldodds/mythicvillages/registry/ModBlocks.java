package dev.cjber.overworldodds.mythicvillages.registry;

import dev.cjber.overworldodds.compat.Compat;
import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.mythicvillages.culture.Culture;
import dev.cjber.overworldodds.platform.Platform;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.level.block.Block;
//? if <26.4.1 {
import net.minecraft.world.level.block.SoundType;
//?}
import net.minecraft.world.level.block.state.BlockBehaviour;

/** The merchant workstation blocks, one per culture. */
public final class ModBlocks {
  private static final Map<Culture, Block> STALLS = new EnumMap<>(Culture.class);

  private ModBlocks() {}

  public static void register() {
    for (Culture culture : Culture.values()) {
      Platform.get()
          .registerBlock(
              OverworldOdds.id(culture.stallId()), () -> createStall(culture));
    }
  }

  private static Block createStall(Culture culture) {
    Block block =
        new Block(
            Compat.blockProperties(
                BlockBehaviour.Properties.of().strength(2.5f).sound(SoundType.WOOD),
                OverworldOdds.id(culture.stallId())));
    STALLS.put(culture, block);
    return block;
  }

  public static Block stall(Culture culture) {
    return STALLS.get(culture);
  }
}
