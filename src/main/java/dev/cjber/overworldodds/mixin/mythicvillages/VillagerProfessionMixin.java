package dev.cjber.overworldodds.mixin.mythicvillages;

import dev.cjber.overworldodds.mythicvillages.registry.ModProfessions;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * An unemployed villager takes any job in the vanilla job site tag. Tags carry no load condition
 * and the loaders have no event for choosing a job, so the feature switch is checked here.
 */
@Mixin(VillagerProfession.class)
public abstract class VillagerProfessionMixin {
  @Shadow @Final public static Predicate<Holder<PoiType>> ALL_ACQUIRABLE_JOBS;

  @Inject(method = "acquirableJobSite", at = @At("RETURN"), cancellable = true)
  private void overworldodds$skipStallsWhileOff(
      CallbackInfoReturnable<Predicate<Holder<PoiType>>> cir) {
    if (cir.getReturnValue() == ALL_ACQUIRABLE_JOBS) {
      cir.setReturnValue(ALL_ACQUIRABLE_JOBS.and(ModProfessions::hiring));
    }
  }
}
