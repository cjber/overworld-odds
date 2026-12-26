package dev.cjber.overworldodds.zombiegolems.item;

import dev.cjber.overworldodds.zombiegolems.ZombieGolemsFeature;
import dev.cjber.overworldodds.zombiegolems.ZombieGolemsSettings;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
//? if >=1.21.11 {
import net.minecraft.world.item.component.TooltipDisplay;
//?} else if <1.21 {
/*import net.minecraft.world.level.Level;
*///?}

public final class InfectedCoreItem extends Item {
  public InfectedCoreItem(Properties properties) {
    super(properties);
  }

  /** Two lines, because the game does not wrap a tooltip that is wider than the screen. */
  private static List<Component> description() {
    ZombieGolemsSettings settings = ZombieGolemsFeature.INSTANCE.config();
    return List.of(
        Component.translatable(
                "item.overworldodds.infected_core.tooltip", Math.round(settings.coreRadius))
            .withStyle(ChatFormatting.GRAY),
        Component.translatable(
                "item.overworldodds.infected_core.tooltip.chance",
                Math.round(settings.coreSpawnReduction * 100.0))
            .withStyle(ChatFormatting.GRAY));
  }

//? if >=1.21.11 {
  @Override
  @SuppressWarnings("deprecation")
  public void appendHoverText(
      ItemStack stack,
      TooltipContext context,
      TooltipDisplay display,
      Consumer<Component> tooltip,
      TooltipFlag flag) {
    description().forEach(tooltip);
  }
//?} else if >=1.21 {
/*  @Override
  public void appendHoverText(
      ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
    tooltip.addAll(description());
  }
*///?} else {
/*  @Override
  public void appendHoverText(
      ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
    tooltip.addAll(description());
  }
*///?}
}
