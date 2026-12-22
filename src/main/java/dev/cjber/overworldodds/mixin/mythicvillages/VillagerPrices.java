package dev.cjber.overworldodds.mixin.mythicvillages;

import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** No loader exposes vanilla reputation and Hero pricing for a trade added to an open shop. */
@Mixin(Villager.class)
public interface VillagerPrices {
//? if <26.4.1 {
  @Invoker("updateSpecialPrices")
  void overworldodds$updateSpecialPrices(Player player);
//?}
}
