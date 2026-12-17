package dev.cjber.overworldodds.zombiegolems.item;

import dev.cjber.overworldodds.zombiegolems.ZombieGolemsFeature;
import dev.cjber.overworldodds.zombiegolems.ZombieGolemsSettings;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public final class InfectedCoreItem extends Item {
  public InfectedCoreItem(Properties properties) {
    super(properties);
  }

  @Override
  public void appendHoverText(
      ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
    ZombieGolemsSettings settings = ZombieGolemsFeature.INSTANCE.config();
    tooltip.add(
        Component.translatable(
                "item.overworldodds.infected_core.tooltip",
                Math.round(settings.coreRadius),
                Math.round(settings.coreSpawnReduction * 100.0))
            .withStyle(ChatFormatting.GRAY));
  }
}
