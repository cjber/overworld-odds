package dev.cjber.overworldodds.client.mythicvillages;

import dev.cjber.overworldodds.OverworldOdds;
import dev.cjber.overworldodds.client.mythicvillages.render.MinotaurModel;
import dev.cjber.overworldodds.client.mythicvillages.render.MythicMobRenderer;
import dev.cjber.overworldodds.client.mythicvillages.render.MythicQuadrupedModel;
import dev.cjber.overworldodds.mythicvillages.entity.Fenrir;
import dev.cjber.overworldodds.mythicvillages.entity.Kitsune;
import dev.cjber.overworldodds.mythicvillages.entity.Minotaur;
import dev.cjber.overworldodds.mythicvillages.entity.Sphinx;
import dev.cjber.overworldodds.mythicvillages.registry.ModEntities;
import dev.cjber.overworldodds.platform.Platform;
import net.minecraft.resources.Identifier;

public final class MythicVillagesClient {
  private MythicVillagesClient() {}

  /** Registers the four guardian renderers. */
  public static void init() {
    Platform.get()
        .registerEntityRenderer(
            () -> ModEntities.MINOTAUR,
            context ->
                new MythicMobRenderer<>(
                    context, new MinotaurModel<Minotaur>(), 0.8f, texture("minotaur")));
    Platform.get()
        .registerEntityRenderer(
            () -> ModEntities.FENRIR,
            context ->
                new MythicMobRenderer<Fenrir, MythicQuadrupedModel<Fenrir>>(
                    context,
                    new MythicQuadrupedModel<>(MythicQuadrupedModel.Variant.FENRIR),
                    0.7f,
                    texture("fenrir")));
    Platform.get()
        .registerEntityRenderer(
            () -> ModEntities.SPHINX,
            context ->
                new MythicMobRenderer<Sphinx, MythicQuadrupedModel<Sphinx>>(
                    context,
                    new MythicQuadrupedModel<>(MythicQuadrupedModel.Variant.SPHINX),
                    0.9f,
                    texture("sphinx")));
    Platform.get()
        .registerEntityRenderer(
            () -> ModEntities.KITSUNE,
            context ->
                new MythicMobRenderer<Kitsune, MythicQuadrupedModel<Kitsune>>(
                    context,
                    new MythicQuadrupedModel<>(MythicQuadrupedModel.Variant.KITSUNE),
                    0.5f,
                    texture("kitsune")));
  }

  private static Identifier texture(String name) {
    return OverworldOdds.id("textures/entity/" + name + ".png");
  }
}
