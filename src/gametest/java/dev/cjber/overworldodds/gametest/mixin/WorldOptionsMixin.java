package dev.cjber.overworldodds.gametest.mixin;

import dev.cjber.overworldodds.gametest.TestCompat;
import net.minecraft.world.level.levelgen.WorldOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Lets a test run structure searches in the test server, which starts with structures off. */
@Mixin(WorldOptions.class)
public abstract class WorldOptionsMixin {
  @Inject(method = "generateStructures", at = @At("HEAD"), cancellable = true)
  private void overworldodds$forceStructures(CallbackInfoReturnable<Boolean> cir) {
    if (TestCompat.forceStructures) cir.setReturnValue(true);
  }
}
