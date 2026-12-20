package dev.cjber.overworldodds.platform;

import dev.cjber.overworldodds.ghosts.PhaseGhostFeature;
import dev.cjber.overworldodds.ghosts.entity.ModEntities;
import dev.cjber.overworldodds.regionalresources.RegionalResourcesFeature;
import dev.cjber.overworldodds.regionalresources.ResourceConfig;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/** The config-driven rules shared by Forge and NeoForge's biome modifiers. */
public final class BiomeModifierRules {
  private BiomeModifierRules() {}

  /** The loader's biome builder operations the rules ask for. */
  public interface Sink {
    void addGhostSpawn(int weight);

    void addFeature(GenerationStep.Decoration step, Holder<PlacedFeature> feature);

    void removeFeatures(Set<Identifier> removed);
  }

  public static void apply(
      String goal,
      boolean adding,
      boolean removing,
      Optional<HolderSet<PlacedFeature>> features,
      Optional<GenerationStep.Decoration> step,
      Sink sink) {
    switch (goal) {
      case "ghosts" -> {
        if (adding
            && PhaseGhostFeature.INSTANCE.enabled()
            && PhaseGhostFeature.settings().naturalSpawns
            && PhaseGhostFeature.settings().spawnWeight > 0
            && ModEntities.GHOST != null) {
          sink.addGhostSpawn(PhaseGhostFeature.settings().spawnWeight);
        }
      }
      case "features" -> {
        if (adding
            && RegionalResourcesFeature.INSTANCE.enabled()
            && features.isPresent()
            && step.isPresent()) {
          for (Holder<PlacedFeature> feature : features.get()) {
            sink.addFeature(step.get(), feature);
          }
        }
      }
      case "remove" -> {
        if (removing && RegionalResourcesFeature.INSTANCE.enabled()) {
          Set<Identifier> removed = new HashSet<>();
          for (ResourceConfig resource : RegionalResourcesFeature.INSTANCE.config().resources) {
            for (String replaced : resource.replace) {
              Identifier id = Identifier.tryParse(replaced);
              if (id != null) {
                removed.add(id);
              }
            }
          }
          if (!removed.isEmpty()) {
            sink.removeFeatures(removed);
          }
        }
      }
      default -> {}
    }
  }
}
