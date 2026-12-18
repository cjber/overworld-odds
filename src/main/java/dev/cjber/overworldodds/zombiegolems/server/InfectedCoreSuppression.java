package dev.cjber.overworldodds.zombiegolems.server;

import dev.cjber.overworldodds.zombiegolems.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public final class InfectedCoreSuppression {
  private InfectedCoreSuppression() {}

  public static boolean hasInfectedCore(Player player) {
//? if >=1.21 {
    return player.getInventory().contains(stack -> stack.is(ModItems.INFECTED_CORE));
//?} else {
/*    return player.getInventory().hasAnyMatching(stack -> stack.is(ModItems.INFECTED_CORE));
*///?}
  }

  public static double suppressionChance(
      ServerLevel level, BlockPos pos, double radius, double reduction) {
    if (reduction <= 0.0) {
      return 0.0;
    }
    double radiusSquared = radius * radius;
    double x = pos.getX() + 0.5;
    double y = pos.getY() + 0.5;
    double z = pos.getZ() + 0.5;
    for (ServerPlayer player : level.players()) {
      if (!player.isAlive() || player.isSpectator()) {
        continue;
      }
      if (player.distanceToSqr(x, y, z) > radiusSquared) {
        continue;
      }
      if (hasInfectedCore(player)) {
        return Math.min(1.0, reduction);
      }
    }
    return 0.0;
  }
}
