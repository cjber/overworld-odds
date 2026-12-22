package dev.cjber.overworldodds.mixin.mythicvillages;

import dev.cjber.overworldodds.mythicvillages.trade.CultureMapTrade;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The loaders have no shared event after the merchant opens the shop with its saved offers. */
@Mixin(Villager.class)
public abstract class VillagerMixin {
//? if <26.4.1 {
  @Inject(method = "startTrading", at = @At("TAIL"))
  private void overworldodds$checkMap(Player player, CallbackInfo ci) {
    CultureMapTrade.onTradeOpened((Villager) (Object) this);
  }
//?}
}
