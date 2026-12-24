package dev.cjber.overworldodds.mixin.regionalresources;

import dev.cjber.overworldodds.regionalresources.RegionalResourcesFeature;
//? if <26.4.1 {
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.OreVeinifier;
//?} else {
/*import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.material.MaterialRuleContext;
import net.minecraft.world.level.levelgen.material.rule.OreVeinRule;
import net.minecraft.world.level.levelgen.material.rule.RuleEvaluator;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Keeps vanilla's large ore veins out while Regional Resources replaces their metal. Veins are part
 * of the noise terrain, not placed features, so no loader's biome modification can remove them.
 */
//? if <26.4.1 {
@Mixin(OreVeinifier.class)
public abstract class OreVeinMixin {
  @Inject(method = "create", at = @At("RETURN"), cancellable = true)
  private static void overworldodds$switchOffVeins(
      CallbackInfoReturnable<NoiseChunk.BlockStateFiller> cir) {
    boolean iron =
        RegionalResourcesFeature.INSTANCE.switchesOffVein(Blocks.DEEPSLATE_IRON_ORE);
    boolean copper = RegionalResourcesFeature.INSTANCE.switchesOffVein(Blocks.COPPER_ORE);
    if (!iron && !copper) {
      return;
    }
    NoiseChunk.BlockStateFiller veins = cir.getReturnValue();
    cir.setReturnValue(
        context -> {
          BlockState state = veins.calculate(context);
          if (state == null) {
            return null;
          }
          Block block = state.getBlock();
          boolean ironVein =
              block == Blocks.DEEPSLATE_IRON_ORE
                  || block == Blocks.RAW_IRON_BLOCK
                  || block == Blocks.TUFF;
          // A vein lays only iron or copper blocks, so what is not one is the other.
          return (ironVein ? iron : copper) ? null : state;
        });
  }
}
//?} else {
/*@Mixin(OreVeinRule.class)
public abstract class OreVeinMixin {
  @Shadow @Final private BlockState oreBlock;

  @Inject(method = "compile", at = @At("HEAD"), cancellable = true)
  private void overworldodds$switchOffVeins(
      MaterialRuleContext context, CallbackInfoReturnable<RuleEvaluator> cir) {
    if (RegionalResourcesFeature.INSTANCE.switchesOffVein(oreBlock.getBlock())) {
      cir.setReturnValue((x, y, z) -> null);
    }
  }
}
*///?}
