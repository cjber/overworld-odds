package dev.cjber.overworldodds.gametest.mixin;

import dev.cjber.overworldodds.gametest.mythicvillages.VillageWorldgenTests;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The test server turns structures off. This lets the hills build the ones a test puts there. */
@Mixin(StructureManager.class)
public abstract class StructureManagerMixin {
  @Shadow @Final private LevelAccessor level;

  @Inject(method = "shouldGenerateStructures", at = @At("HEAD"), cancellable = true)
  private void overworldodds$buildInHills(CallbackInfoReturnable<Boolean> cir) {
    if (level instanceof ServerLevelAccessor server
        && server.getLevel().dimension() == VillageWorldgenTests.HILLS) {
      cir.setReturnValue(true);
    }
  }
}
