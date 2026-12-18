package dev.cjber.overworldodds.compat;

import net.minecraft.world.InteractionResult;
import net.minecraft.server.level.ServerLevel;
//? if >=1.21.11 {
import net.minecraft.world.level.gamerules.GameRules;
//?} else {
/*import net.minecraft.world.level.gamerules.GameRules;
*///?}

/** Version helpers for interaction results and game rules. */
public final class InteractionCompat {
  private InteractionCompat() {}

  public static InteractionResult sidedSuccess(boolean clientSide) {
//? if >=1.21.11 {
    return clientSide ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER;
//?} else {
/*    return InteractionResult.sidedSuccess(clientSide);
*///?}
  }

  public static boolean mobGriefing(ServerLevel level) {
//? if >=1.21.11 {
    return level.getGameRules().get(GameRules.MOB_GRIEFING);
//?} else {
/*    return level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
*///?}
  }

  public static boolean spawnMobs(ServerLevel level) {
//? if >=1.21.11 {
    return level.getGameRules().get(GameRules.SPAWN_MOBS);
//?} else {
/*    return level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING);
*///?}
  }
}
