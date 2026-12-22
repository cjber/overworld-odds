package dev.cjber.overworldodds.mixin.zombiegolems;

import dev.cjber.overworldodds.compat.Compat;
import dev.cjber.overworldodds.zombiegolems.entity.ZombieGolemEntity;
import dev.cjber.overworldodds.zombiegolems.registry.ModTags;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Keeps the golem infectors from targeting a Zombie Golem. It is an Iron Golem subclass, so their
 * vanilla Iron Golem goal picks it and it kills them in return. Fabric API has no event that can
 * veto a mob's target, and this is the check every targeting goal makes.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
  @Inject(
      method = "canAttack(Lnet/minecraft/world/entity/LivingEntity;)Z",
      at = @At("HEAD"),
      cancellable = true)
  private void overworldodds$spareZombieGolems(
      LivingEntity target, CallbackInfoReturnable<Boolean> cir) {
    if (target instanceof ZombieGolemEntity
        && Compat.entityTypeIs(((LivingEntity) (Object) this).getType(), ModTags.GOLEM_INFECTORS)) {
      cir.setReturnValue(false);
    }
  }
}
