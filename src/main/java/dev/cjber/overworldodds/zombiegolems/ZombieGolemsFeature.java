package dev.cjber.overworldodds.zombiegolems;

import com.google.gson.JsonObject;
import dev.cjber.overworldodds.Feature;
import dev.cjber.overworldodds.zombiegolems.registry.ModEntities;
import dev.cjber.overworldodds.zombiegolems.registry.ModItems;
import dev.cjber.overworldodds.zombiegolems.server.GolemSpawner;
import dev.cjber.overworldodds.zombiegolems.server.Infection;

/**
 * Zombie villagers raise hostile Zombie Golems, which spread to Iron Golems and villagers and can
 * be cured; an Infected Core cuts hostile spawns near the player carrying it.
 */
public final class ZombieGolemsFeature extends Feature<ZombieGolemsSettings> {
  public static final ZombieGolemsFeature INSTANCE = new ZombieGolemsFeature();

  private ZombieGolemsFeature() {
    super("zombie_golems");
  }

  @Override
  public ZombieGolemsSettings defaults() {
    return new ZombieGolemsSettings();
  }

  @Override
  public ZombieGolemsSettings parse(JsonObject section) {
    return ZombieGolemsSettings.parse(section);
  }

  @Override
  public JsonObject write(ZombieGolemsSettings config) {
    return config.write();
  }

  @Override
  public void register() {
    ModEntities.register();
    ModItems.register();
  }

  @Override
  public void enable() {
    ModItems.addToCreativeTabs();
    GolemSpawner.register();
    Infection.register();
  }
}
