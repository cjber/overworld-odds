package dev.cjber.overworldodds.ghosts;

import com.google.gson.JsonObject;
import dev.cjber.overworldodds.Feature;
import dev.cjber.overworldodds.ghosts.entity.ModEntities;
import dev.cjber.overworldodds.ghosts.entity.PhaseGhost;
import dev.cjber.overworldodds.ghosts.item.ModItems;
import dev.cjber.overworldodds.ghosts.world.ModSpawns;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;

/**
 * The Ghost mob: drifts through blocks, plays harmless pranks by mood and can be befriended. The
 * entity and its spawn egg always register; spawning and the creative tab entry need the switch.
 */
public final class PhaseGhostFeature extends Feature<Settings> {
  public static final PhaseGhostFeature INSTANCE = new PhaseGhostFeature();

  private PhaseGhostFeature() {
    super("ghosts");
  }

  public static Settings settings() {
    return INSTANCE.config();
  }

  @Override
  public Settings defaults() {
    return Settings.defaults();
  }

  @Override
  public Settings parse(JsonObject section) {
    return Settings.parse(section);
  }

  @Override
  public JsonObject write(Settings config) {
    return config.write();
  }

  @Override
  public void register() {
    ModEntities.register();
    ModItems.register();
    FabricDefaultAttributeRegistry.register(ModEntities.GHOST, PhaseGhost.createAttributes());
  }

  @Override
  public void enable() {
    ModItems.addToCreativeTab();
    ModSpawns.addNaturalSpawns();
  }
}
