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
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.resources.ResourceLocation;

public final class MythicVillagesClient {
  private MythicVillagesClient() {}

  /** Registers the four guardian renderers. */
  public static void init() {
    EntityRendererRegistry.register(
        ModEntities.MINOTAUR,
        context ->
            new MythicMobRenderer<>(
                context, new MinotaurModel<Minotaur>(), 0.8f, texture("minotaur")));
    EntityRendererRegistry.register(
        ModEntities.FENRIR,
        context ->
            new MythicMobRenderer<Fenrir, MythicQuadrupedModel<Fenrir>>(
                context,
                new MythicQuadrupedModel<>(MythicQuadrupedModel.Variant.FENRIR),
                0.7f,
                texture("fenrir")));
    EntityRendererRegistry.register(
        ModEntities.SPHINX,
        context ->
            new MythicMobRenderer<Sphinx, MythicQuadrupedModel<Sphinx>>(
                context,
                new MythicQuadrupedModel<>(MythicQuadrupedModel.Variant.SPHINX),
                0.9f,
                texture("sphinx")));
    EntityRendererRegistry.register(
        ModEntities.KITSUNE,
        context ->
            new MythicMobRenderer<Kitsune, MythicQuadrupedModel<Kitsune>>(
                context,
                new MythicQuadrupedModel<>(MythicQuadrupedModel.Variant.KITSUNE),
                0.5f,
                texture("kitsune")));
  }

  private static ResourceLocation texture(String name) {
    return OverworldOdds.id("textures/entity/" + name + ".png");
  }
}
