package dev.cjber.overworldodds.mythicvillages.registry;

import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.mythicvillages.MythicVillagesFeature;
import dev.cjber.overworldodds.mythicvillages.Settings;
import dev.cjber.overworldodds.mythicvillages.culture.Culture;
import dev.cjber.overworldodds.mythicvillages.entity.AbstractMythicCreature;
import dev.cjber.overworldodds.mythicvillages.entity.Fenrir;
import dev.cjber.overworldodds.mythicvillages.entity.Kitsune;
import dev.cjber.overworldodds.mythicvillages.entity.Minotaur;
import dev.cjber.overworldodds.mythicvillages.entity.Sphinx;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/** Registers the four mythic creatures and their attributes. */
public final class ModEntities {
  public static final TagKey<EntityType<?>> GUARDIANS =
      TagKey.create(Registries.ENTITY_TYPE, MythicVillagesFeature.data("guardians"));

  public static final EntityType<Minotaur> MINOTAUR =
      Registry.register(
          BuiltInRegistries.ENTITY_TYPE,
          OverworldOdds.id("minotaur"),
          EntityType.Builder.of(Minotaur::new, MobCategory.MONSTER)
              .sized(0.9f, 2.2f)
              .clientTrackingRange(8)
              .build(OverworldOdds.id("minotaur").toString()));

  public static final EntityType<Fenrir> FENRIR =
      Registry.register(
          BuiltInRegistries.ENTITY_TYPE,
          OverworldOdds.id("fenrir"),
          EntityType.Builder.of(Fenrir::new, MobCategory.MONSTER)
              .sized(1.0f, 1.3f)
              .fireImmune()
              .clientTrackingRange(8)
              .build(OverworldOdds.id("fenrir").toString()));

  public static final EntityType<Sphinx> SPHINX =
      Registry.register(
          BuiltInRegistries.ENTITY_TYPE,
          OverworldOdds.id("sphinx"),
          EntityType.Builder.of(Sphinx::new, MobCategory.MONSTER)
              .sized(1.2f, 1.5f)
              .clientTrackingRange(8)
              .build(OverworldOdds.id("sphinx").toString()));

  public static final EntityType<Kitsune> KITSUNE =
      Registry.register(
          BuiltInRegistries.ENTITY_TYPE,
          OverworldOdds.id("kitsune"),
          EntityType.Builder.of(Kitsune::new, MobCategory.MONSTER)
              .sized(0.7f, 0.8f)
              .fireImmune()
              .clientTrackingRange(8)
              .build(OverworldOdds.id("kitsune").toString()));

  private ModEntities() {}

  public static void register() {
    Settings config = MythicVillagesFeature.settings();
    FabricDefaultAttributeRegistry.register(MINOTAUR, Minotaur.createAttributes(config));
    FabricDefaultAttributeRegistry.register(FENRIR, Fenrir.createAttributes(config));
    FabricDefaultAttributeRegistry.register(SPHINX, Sphinx.createAttributes(config));
    FabricDefaultAttributeRegistry.register(KITSUNE, Kitsune.createAttributes(config));
  }

  public static EntityType<? extends AbstractMythicCreature> creature(Culture culture) {
    return switch (culture) {
      case HELLENIC -> MINOTAUR;
      case NORSE -> FENRIR;
      case EGYPTIAN -> SPHINX;
      case JAPANESE -> KITSUNE;
    };
  }
}
