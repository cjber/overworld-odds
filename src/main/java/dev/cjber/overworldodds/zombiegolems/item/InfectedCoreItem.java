package dev.cjber.overworldodds.zombiegolems.item;

import dev.cjber.overworldodds.zombiegolems.ZombieGolemsFeature;
import dev.cjber.overworldodds.zombiegolems.ZombieGolemsSettings;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
//? if >=1.21 {

//?} else {
/*import net.minecraft.world.level.Level;
*///?}

public final class InfectedCoreItem extends Item {
  public InfectedCoreItem(Properties properties) {
    super(properties);
  }

  @Override
  public void appendHoverText(
//? if >=1.21 {
      ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
//?} else {
/*      ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
*///?}
    ZombieGolemsSettings settings = ZombieGolemsFeature.INSTANCE.config();
    tooltip.add(
        Component.translatable(
                "item.overworldodds.infected_core.tooltip",
                Math.round(settings.coreRadius),
                Math.round(settings.coreSpawnReduction * 100.0))
            .withStyle(ChatFormatting.GRAY));
  }
}
