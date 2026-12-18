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
import dev.cjber.overworldodds.platform.Platform;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/** Registers the four mythic creatures and their attributes. */
public final class ModEntities {
  public static final TagKey<EntityType<?>> GUARDIANS =
      TagKey.create(Registries.ENTITY_TYPE, MythicVillagesFeature.data("guardians"));

  public static EntityType<Minotaur> MINOTAUR;
  public static EntityType<Fenrir> FENRIR;
  public static EntityType<Sphinx> SPHINX;
  public static EntityType<Kitsune> KITSUNE;

  private ModEntities() {}

  public static void register() {
    MINOTAUR =
        Platform.get()
            .registerEntityType(
                OverworldOdds.id("minotaur"),
                EntityType.Builder.of(Minotaur::new, MobCategory.MONSTER)
                    .sized(0.9f, 2.2f)
                    .clientTrackingRange(8)
                    //? if >=1.21.11 {
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, OverworldOdds.id("minotaur"))));
//?} else {
/*                    .build(OverworldOdds.id("minotaur").toString()));
*///?}
    FENRIR =
        Platform.get()
            .registerEntityType(
                OverworldOdds.id("fenrir"),
                EntityType.Builder.of(Fenrir::new, MobCategory.MONSTER)
                    .sized(1.0f, 1.3f)
                    .fireImmune()
                    .clientTrackingRange(8)
                    //? if >=1.21.11 {
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, OverworldOdds.id("fenrir"))));
//?} else {
/*                    .build(OverworldOdds.id("fenrir").toString()));
*///?}
    SPHINX =
        Platform.get()
            .registerEntityType(
                OverworldOdds.id("sphinx"),
                EntityType.Builder.of(Sphinx::new, MobCategory.MONSTER)
                    .sized(1.2f, 1.5f)
                    .clientTrackingRange(8)
                    //? if >=1.21.11 {
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, OverworldOdds.id("sphinx"))));
//?} else {
/*                    .build(OverworldOdds.id("sphinx").toString()));
*///?}
    KITSUNE =
        Platform.get()
            .registerEntityType(
                OverworldOdds.id("kitsune"),
                EntityType.Builder.of(Kitsune::new, MobCategory.MONSTER)
                    .sized(0.7f, 0.8f)
                    .fireImmune()
                    .clientTrackingRange(8)
                    //? if >=1.21.11 {
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, OverworldOdds.id("kitsune"))));
//?} else {
/*                    .build(OverworldOdds.id("kitsune").toString()));
*///?}
    Settings config = MythicVillagesFeature.settings();
    Platform.get().registerAttributes(MINOTAUR, Minotaur.createAttributes(config));
    Platform.get().registerAttributes(FENRIR, Fenrir.createAttributes(config));
    Platform.get().registerAttributes(SPHINX, Sphinx.createAttributes(config));
    Platform.get().registerAttributes(KITSUNE, Kitsune.createAttributes(config));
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
