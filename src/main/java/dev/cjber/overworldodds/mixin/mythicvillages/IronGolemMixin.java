package dev.cjber.overworldodds.mixin.mythicvillages;

import dev.cjber.overworldodds.mythicvillages.registry.ModEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.IronGolem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Keeps iron golems from attacking guardians. A village's own golem would otherwise kill its
 * guardian before any player arrives, and what a golem may attack is fixed in this method.
 */
@Mixin(IronGolem.class)
public abstract class IronGolemMixin {
  @Inject(method = "canAttackType", at = @At("HEAD"), cancellable = true)
  private void overworldodds$spareGuardians(
      EntityType<?> type, CallbackInfoReturnable<Boolean> cir) {
    if (type.is(ModEntities.GUARDIANS)) cir.setReturnValue(false);
  }
}
