package dev.cjber.overworldodds.retrogen;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
//? if >=26.4.1 {
/*import net.minecraft.commands.arguments.ResourceArgument;
*///?} else {
import net.minecraft.commands.arguments.ResourceKeyArgument;
//?}
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import dev.cjber.overworldodds.compat.Compat;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import org.jetbrains.annotations.Nullable;

/** {@code /odds retrogen}: list, run and preview structure placement, and show the record. */
final class RetrogenCommand {
  private static final String ROOT = "/odds retrogen";

  private static final SimpleCommandExceptionType NO_STRUCTURE_SET =
      new SimpleCommandExceptionType(error("no_structure_set"));

  private final RetrogenFeature feature;

  RetrogenCommand(RetrogenFeature feature) {
    this.feature = feature;
  }

  void register(CommandDispatcher<CommandSourceStack> dispatcher) {
    dispatcher.register(
        Commands.literal("odds")
            .then(
                Commands.literal("retrogen")
                    .requires(source -> feature.enabled() && Compat.hasPermission(source, 2))
                    .executes(this::showHelp)
                    .then(
                        Commands.literal("list")
                            .executes(context -> list(context, 1))
                            .then(
                                Commands.argument("page", IntegerArgumentType.integer(1))
                                    .executes(context ->
                                        list(
                                            context,
                                            IntegerArgumentType.getInteger(context, "page")))))
                    .then(Commands.literal("status").executes(this::status))
                    .then(placement("run", false))
                    .then(placement("preview", true))));
  }

  private LiteralArgumentBuilder<CommandSourceStack> placement(String name, boolean preview) {
    return Commands.literal(name)
        .then(withRadius(Commands.literal("all"), context -> null, preview))
        .then(
            withRadius(
                Commands.argument(
                    "structure",
//? if >=26.4.1 {
/*                    ResourceArgument.resource(Registries.STRUCTURE)),
*///?} else {
                    ResourceKeyArgument.key(Registries.STRUCTURE)),
//?}
                RetrogenCommand::structureId,
                preview));
  }

  /** Runs at the default radius, or at the radius argument that follows. */
  private <T extends ArgumentBuilder<CommandSourceStack, T>> T withRadius(
      T node, Target target, boolean preview) {
    return node.executes(
            context -> run(context, target.of(context), feature.config().defaultRadius(), preview))
        .then(
            Commands.argument("radius", IntegerArgumentType.integer(0, Settings.MAX_RADIUS))
                .executes(context ->
                    run(
                        context,
                        target.of(context),
                        IntegerArgumentType.getInteger(context, "radius"),
                        preview)));
  }

  /** The structure a command targets, or null for every structure. */
  @FunctionalInterface
  private interface Target {
    @Nullable
    Identifier of(CommandContext<CommandSourceStack> context) throws CommandSyntaxException;
  }

  private int showHelp(CommandContext<CommandSourceStack> context) {
    CommandSourceStack source = context.getSource();
    Settings settings = feature.config();
    source.sendSuccess(() -> help("title"), false);
    source.sendSuccess(() -> help("list", ROOT), false);
    source.sendSuccess(
        () -> help("run", ROOT, settings.defaultRadius(), settings.maxRadius()), false);
    source.sendSuccess(
        () -> help("preview", ROOT, settings.defaultRadius(), settings.maxRadius()), false);
    source.sendSuccess(() -> help("status", ROOT), false);
    return 1;
  }

  private int list(CommandContext<CommandSourceStack> context, int page)
      throws CommandSyntaxException {
    CommandSourceStack source = context.getSource();
    ServerLevel level = source.getLevel();
    Settings settings = feature.config();
    Set<String> ids = new TreeSet<>();
    for (StructureSet set : level.registryAccess().lookupOrThrow(Registries.STRUCTURE_SET)) {
      if (!hasValidBiome(set, level)) continue;
      for (StructureSet.StructureSelectionEntry entry : set.structures()) {
        entry
            .structure()
            .unwrapKey()
            .map(key -> key.identifier().toString())
            .filter(id -> !settings.isDisabled(id))
            .ifPresent(ids::add);
      }
    }
    if (ids.isEmpty()) {
      source.sendSuccess(() -> Component.translatable("overworldodds.retrogen.list.empty"), false);
      return 0;
    }
    List<String> all = new ArrayList<>(ids);
    int pages = ListPage.pageCount(all.size(), ListPage.DEFAULT_PAGE_SIZE);
    if (page > pages) {
      throw new SimpleCommandExceptionType(error("page_out_of_range", page, pages)).create();
    }
    source.sendSuccess(
        () -> Component.translatable("overworldodds.retrogen.list.header", all.size(), page, pages),
        false);
    for (String id : ListPage.slice(all, page, ListPage.DEFAULT_PAGE_SIZE)) {
      MutableComponent line =
          Component.literal(id)
              .withStyle(ChatFormatting.GREEN)
              .withStyle(style ->
                  style
                      .withClickEvent(
                          Compat.suggestCommand(
                              ROOT + " run " + id + " " + settings.defaultRadius()))
                      .withHoverEvent(
                          Compat.showText(
                              Component.translatable("overworldodds.retrogen.list.hover"))));
      source.sendSuccess(() -> line, false);
    }
    return all.size();
  }

  private int status(CommandContext<CommandSourceStack> context) {
    CommandSourceStack source = context.getSource();
    int count = PlacedStructures.get(source.getLevel()).size();
    source.sendSuccess(() -> Component.translatable("overworldodds.retrogen.status", count), false);
    return count;
  }

  private static Identifier structureId(CommandContext<CommandSourceStack> context)
      throws CommandSyntaxException {
//? if >=26.4.1 {
/*    return ResourceArgument.getStructure(context, "structure").key().identifier();
*///?} else {
    return ResourceKeyArgument.getStructure(context, "structure").key().identifier();
//?}
  }

  private int run(
      CommandContext<CommandSourceStack> context,
      @Nullable Identifier target,
      int radius,
      boolean preview)
      throws CommandSyntaxException {
    CommandSourceStack source = context.getSource();
    ServerLevel level = source.getLevel();
    Settings settings = feature.config();
    if (radius > settings.maxRadius()) {
      throw new SimpleCommandExceptionType(error("radius_too_large", radius, settings.maxRadius()))
          .create();
    }
    if (target != null && settings.isDisabled(target.toString())) {
      throw new SimpleCommandExceptionType(error("disabled_structure", target.toString())).create();
    }
    StructureRetrogen.Result result =
        StructureRetrogen.run(
            level, target, radius, BlockPos.containing(source.getPosition()), preview, settings);

    if (target != null
        && result.placed() == 0
        && result.alreadyRecorded() == 0
        && result.existingStarts() == 0
        && result.unloadedChunks() == 0
        && result.incomplete() == 0
        && result.overlaps() == 0
        && !hasStructureSet(level, target)) {
      throw NO_STRUCTURE_SET.create();
    }

    Component what =
        target == null
            ? Component.translatable("overworldodds.retrogen.target.all")
            : Component.literal(target.toString());
    source.sendSuccess(
        () ->
            Component.translatable(
                preview
                    ? "overworldodds.retrogen.preview.summary"
                    : "overworldodds.retrogen.run.summary",
                what,
                radius,
                result.placed(),
                result.alreadyRecorded(),
                result.existingStarts(),
                result.incomplete(),
                result.overlaps(),
                result.unloadedChunks()),
        !preview);

    if (result.limitReached()) {
      source.sendSuccess(
          () ->
              Component.translatable(
                  "overworldodds.retrogen.limit_reached", settings.placementLimit()),
          false);
    }

    List<String> names = result.placedNames();
    if (!names.isEmpty()) {
      List<String> shown = names.subList(0, Math.min(8, names.size()));
      MutableComponent list = Component.literal(String.join("; ", shown));
      int more = names.size() - shown.size();
      if (more > 0) {
        list.append("; ").append(Component.translatable("overworldodds.retrogen.more", more));
      }
      source.sendSuccess(
          () ->
              Component.translatable(
                  preview
                      ? "overworldodds.retrogen.names.preview"
                      : "overworldodds.retrogen.names.placed",
                  list),
          false);
    }
    return result.placed();
  }

  private static boolean hasStructureSet(ServerLevel level, Identifier target) {
    for (StructureSet set : level.registryAccess().lookupOrThrow(Registries.STRUCTURE_SET)) {
      for (StructureSet.StructureSelectionEntry entry : set.structures()) {
        if (entry.structure().unwrapKey().map(key -> key.identifier().equals(target)).orElse(false)) {
          return true;
        }
      }
    }
    return false;
  }

  private static boolean hasValidBiome(StructureSet set, ServerLevel level) {
    var biomes = level.getChunkSource().getGenerator().getBiomeSource().possibleBiomes();
    for (StructureSet.StructureSelectionEntry entry : set.structures()) {
      if (entry.structure().value().biomes().stream().anyMatch(biomes::contains)) return true;
    }
    return false;
  }

  private static Component help(String key, Object... args) {
    return Component.translatable("overworldodds.retrogen.help." + key, args);
  }

  private static Component error(String key, Object... args) {
    return Component.translatable("overworldodds.retrogen.error." + key, args);
  }
}
