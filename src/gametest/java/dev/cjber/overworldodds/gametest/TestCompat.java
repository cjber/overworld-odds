package dev.cjber.overworldodds.gametest;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import dev.cjber.overworldodds.config.FeatureEnabledCondition;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.gametest.framework.GameTestHelper;
//? if <1.21 {
/*import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.UUID;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
*///?}
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.AABB;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import java.util.function.Predicate;
import net.minecraft.core.registries.Registries;
//? if >=1.21 {
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.world.level.GameType;
//?} else {
/*import net.minecraft.resources.RegistryOps;
*///?}
//? if >=1.21.11 {
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
//?}

/** Version differences the gametests meet. */
public final class TestCompat {
  /** Test hook letting a map search run in the test server, which starts with structures off. */
  public static boolean forceStructures;

  private TestCompat() {}

  public static Player mockPlayer(GameTestHelper helper) {
//? if >=1.21 {
    return helper.makeMockPlayer(GameType.SURVIVAL);
//?} else {
/*    return helper.makeMockPlayer();
*///?}
  }

  /** A server-side mock player with a usable connection on every version's GameTest API. */
  @SuppressWarnings("removal")
  public static ServerPlayer mockServerPlayer(GameTestHelper helper) {
//? if <1.21 {
/*    GameProfile profile = new GameProfile(UUID.randomUUID(), "test-mock-player");
    ServerPlayer player =
        new ServerPlayer(helper.getLevel().getServer(), helper.getLevel(), profile) {
          @Override
          public boolean isSpectator() {
            return false;
          }

          @Override
          public boolean isCreative() {
            return true;
          }
        };
    Connection connection = new Connection(PacketFlow.SERVERBOUND);
    new EmbeddedChannel(connection);
    helper.getLevel().getServer().getPlayerList().placeNewPlayer(connection, player);
    return player;
*///?} else {
    return helper.makeMockServerPlayerInLevel();
//?}
  }

  /** Removes every entity of the class around the test. */
  public static void killAll(GameTestHelper helper, Class<? extends Entity> type) {
//? if >=1.21 {
    helper.killAllEntitiesOfClass(type);
//?} else {
/*    AABB area = new AABB(helper.absolutePos(BlockPos.ZERO)).inflate(32);
    helper.getLevel().getEntitiesOfClass(type, area).forEach(Entity::discard);
*///?}
  }

  /** The vanilla structures the haunted tag lists; trial chambers arrive in 1.21. */
  public static int hauntedStructures() {
//? if >=1.21 {
    return 6;
//?} else {
/*    return 5;
*///?}
  }

  /** The folder holding structure templates in a data pack. */
  public static String structureFolder() {
//? if >=1.21 {
    return "structure";
//?} else {
/*    return "structures";
*///?}
  }

  public static boolean advancementLoaded(MinecraftServer server, Identifier id) {
//? if >=1.21 {
    return server.getAdvancements().get(id) != null;
//?} else {
/*    return server.getAdvancements().getAdvancement(id) != null;
*///?}
  }

  public static List<String> advancementIds(MinecraftServer server) {
//? if >=1.21 {
    return server.getAdvancements().getAllAdvancements().stream()
        .map(holder -> holder.id().toString())
        .toList();
//?} else {
/*    return server.getAdvancements().getAllAdvancements().stream()
        .map(advancement -> advancement.getId().toString())
        .toList();
*///?}
  }

  /** The loot table with this id, or {@link LootTable#EMPTY} when none is loaded. */
  public static LootTable lootTable(MinecraftServer server, Identifier id) {
//? if >=1.21 {
    return server.reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, id));
//?} else {
/*    return server.getLootData().getLootTable(id);
*///?}
  }

  public static boolean conditionPasses(String feature) {
    return FeatureEnabledCondition.enabled(feature);
  }

  public static boolean eggMatches(SpawnEggItem egg, EntityType<?> type) {
//? if >=26.4.1 {
/*    return SpawnEggItem.spawnsEntity(new ItemStack(egg), type);
*///?} elif >=1.21 {
    return egg.getType(new ItemStack(egg)) == type;
//?} else {
/*    return egg.getType(null) == type;
*///?}
  }

  @SuppressWarnings("deprecation")
  public static Item spawnEggItem(EntityType<?> type) {
    for (Item item : net.minecraft.core.registries.BuiltInRegistries.ITEM) {
      if (item instanceof SpawnEggItem egg && eggMatches(egg, type)) return item;
    }
    return null;
  }

  public static Item costItemA(MerchantOffer offer) {
//? if >=1.21 {
    return offer.getItemCostA().item().value();
//?} else {
/*    return offer.getCostA().getItem();
*///?}
  }

  public static int costCountA(MerchantOffer offer) {
//? if >=1.21 {
    return offer.getItemCostA().count();
//?} else {
/*    return offer.getCostA().getCount();
*///?}
  }

  /** The item of the second cost, or null when the trade has one cost. */
  public static Item costItemB(MerchantOffer offer) {
//? if >=1.21 {
    return offer.getItemCostB().map(cost -> cost.item().value()).orElse(null);
//?} else {
/*    return offer.getCostB().isEmpty() ? null : offer.getCostB().getItem();
*///?}
  }

  /** What the recipe makes, or null when it is not loaded. */
  public static ItemStack recipeResult(ServerLevel level, Identifier id) {
//? if >=1.21.11 {
    var holder =
        level
            .getServer()
            .getRecipeManager()
            .byKey(ResourceKey.create(Registries.RECIPE, id))
            .orElse(null);
    if (holder == null) {
      return null;
    }
    var displays = holder.value().display();
    if (displays.isEmpty()) {
      return null;
    }
    return displays
        .get(0)
        .result()
        .resolveForFirstStack(
            net.minecraft.world.item.crafting.display.SlotDisplayContext.fromLevel(level));
//?} elif >=1.21 {
/*    var holder = level.getServer().getRecipeManager().byKey(id).orElse(null);
    return holder == null ? null : holder.value().getResultItem(level.registryAccess());
*///?} else {
/*    var recipe = level.getServer().getRecipeManager().byKey(id).orElse(null);
    return recipe == null ? null : recipe.getResultItem(level.registryAccess());
*///?}
  }

  public static void triggerInventoryChanged(ServerPlayer player, ItemStack stack) {
//? if >=26.4.1 {
/*    net.minecraft.advancements.triggers.CriteriaTriggers.INVENTORY_CHANGED.trigger(
        player, player.getInventory(), stack);
*///?} else {
    net.minecraft.advancements.CriteriaTriggers.INVENTORY_CHANGED.trigger(
        player, player.getInventory(), stack);
//?}
  }

  public static boolean recipeUnlocked(ServerPlayer player, Identifier recipe) {
//? if >=1.21.11 {
    return player.getRecipeBook().contains(ResourceKey.create(Registries.RECIPE, recipe));
//?} else {
/*    return player.getRecipeBook().contains(recipe);
*///?}
  }

  public static void setLimitedCrafting(ServerLevel level, boolean value) {
//? if >=1.21.11 {
    level.getGameRules().set(
        net.minecraft.world.level.gamerules.GameRules.LIMITED_CRAFTING, value, level.getServer());
//?} else {
/*    level
        .getGameRules()
        .getRule(net.minecraft.world.level.GameRules.RULE_LIMITED_CRAFTING)
        .set(value, level.getServer());
*///?}
  }

  /** The map's target marker in world coordinates, packed into one long. */
  public static long mapTarget(ServerLevel level, ItemStack stack) {
//? if >=1.21 {
    var decorations = stack.get(net.minecraft.core.component.DataComponents.MAP_DECORATIONS);
    if (decorations != null) {
      for (var entry : decorations.decorations().values()) {
        long x = Math.round(entry.x());
        long z = Math.round(entry.z());
        return (x << 32) ^ (z & 0xffffffffL);
      }
    }
//?} else {
/*    if (stack.hasTag() && stack.getTag().contains("Decorations", 9)) {
      var list = stack.getTag().getList("Decorations", 10);
      for (int i = 0; i < list.size(); i++) {
        CompoundTag tag = list.getCompound(i);
        if ("+".equals(tag.getString("id"))) {
          long x = Math.round(tag.getDouble("x"));
          long z = Math.round(tag.getDouble("z"));
          return (x << 32) ^ (z & 0xffffffffL);
        }
      }
    }
*///?}
    return Long.MIN_VALUE;
  }

  public static JsonObject encodePoolElement(ServerLevel level, StructurePoolElement element) {
//? if >=1.21 {
    return StructurePoolElement.CODEC
        .encodeStart(level.registryAccess().createSerializationContext(JsonOps.INSTANCE), element)
        .getOrThrow()
        .getAsJsonObject();
//?} else {
/*    return StructurePoolElement.CODEC
        .encodeStart(RegistryOps.create(JsonOps.INSTANCE, level.registryAccess()), element)
        .result()
        .orElseThrow()
        .getAsJsonObject();
*///?}
  }

  public static CompoundTag readTemplate(InputStream in) throws IOException {
//? if >=1.21 {
    return NbtIo.readCompressed(in, NbtAccounter.unlimitedHeap());
//?} else {
/*    return NbtIo.readCompressed(in);
*///?}
  }

  /** The entity fields as saved by the game, without the id. */
  public static CompoundTag saveWithoutId(Entity entity, ServerLevel level) {
//? if >=1.21.11 {
    TagValueOutput output =
        TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
    entity.saveWithoutId(output);
    return output.buildResult();
//?} else {
/*    CompoundTag tag = new CompoundTag();
    entity.saveWithoutId(tag);
    return tag;
*///?}
  }

  /** Loads the fields into the entity as the game does on a chunk load. */
  public static void loadWithoutId(Entity entity, CompoundTag tag, ServerLevel level) {
//? if >=1.21.11 {
    entity.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), tag));
//?} else {
/*    entity.load(tag);
*///?}
  }

  public static void kill(Entity entity, ServerLevel level) {
//? if >=1.21.11 {
    entity.kill(level);
//?} else {
/*    entity.kill();
*///?}
  }

  public static boolean mobGriefing(ServerLevel level) {
//? if >=1.21.11 {
    return level.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.MOB_GRIEFING);
//?} else {
/*    return level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING);
*///?}
  }

  public static void setMobGriefing(ServerLevel level, boolean value) {
//? if >=1.21.11 {
    level.getGameRules().set(
        net.minecraft.world.level.gamerules.GameRules.MOB_GRIEFING, value, level.getServer());
//?} else {
/*    level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING)
        .set(value, level.getServer());
*///?}
  }

  public static void setDayTime(GameTestHelper helper, int time) {
//? if >=26.4.1 {
/*    helper.setTime(time);
*///?} elif >=1.21.11 {
    helper.getLevel().setDayTime(time);
//?} else {
/*    helper.setDayTime(time);
*///?}
  }

  public static boolean isNight(ServerLevel level) {
//? if >=1.21.11 {
    return level.isDarkOutside();
//?} else {
/*    return level.isNight();
*///?}
  }

  public static boolean onCooldown(Player player) {
//? if >=1.21.11 {
    return player.getCooldowns().isOnCooldown(player.getMainHandItem());
//?} else {
/*    return player.getCooldowns().isOnCooldown(player.getMainHandItem().getItem());
*///?}
  }

  public static CompoundTag compound(CompoundTag tag, String key) {
//? if >=1.21.11 {
    return tag.getCompoundOrEmpty(key);
//?} else {
/*    return tag.getCompound(key);
*///?}
  }

  public static String string(CompoundTag tag, String key) {
//? if >=1.21.11 {
    return tag.getStringOr(key, "");
//?} else {
/*    return tag.getString(key);
*///?}
  }

  public static int integer(CompoundTag tag, String key) {
//? if >=1.21.11 {
    return tag.getIntOr(key, 0);
//?} else {
/*    return tag.getInt(key);
*///?}
  }

  public static ListTag list(CompoundTag tag, String key) {
//? if >=1.21.11 {
    return tag.getListOrEmpty(key);
//?} else {
/*    return tag.getList(key, Tag.TAG_COMPOUND);
*///?}
  }

  public static Set<String> keys(CompoundTag tag) {
//? if >=1.21.11 {
    return tag.keySet();
//?} else {
/*    return tag.getAllKeys();
*///?}
  }

  public static <T> T get(Registry<T> registry, Identifier id) {
//? if >=1.21.11 {
    return registry.getValue(id);
//?} else {
/*    return registry.get(id);
*///?}
  }

  public static <T> T get(Registry<T> registry, ResourceKey<T> key) {
//? if >=1.21.11 {
    return registry.getValue(key);
//?} else {
/*    return registry.get(key);
*///?}
  }

  public static <T> Holder<T> holder(Registry<T> registry, ResourceKey<T> key) {
//? if >=1.21.11 {
    return registry.getOrThrow(key);
//?} else {
/*    return registry.getHolderOrThrow(key);
*///?}
  }

  public static StructureStart generateStructure(
      ServerLevel level,
      Holder<Structure> holder,
      ChunkGenerator generator,
      BiomeSource biomes,
      RandomState noise,
      StructureTemplateManager templates,
      long seed,
      net.minecraft.world.level.ChunkPos chunk,
      int references,
      Predicate<Holder<Biome>> biomeFilter) {
//? if >=26.4.1 {
/*    net.minecraft.world.level.biome.Climate.Sampler sampler =
        noise.createClimateSampler(
            net.minecraft.world.level.levelgen.densityfunction.SamplerContext.builder()
                .enableCaches()
                .build());
    return holder.value().generate(
        holder,
        level.dimension(),
        level.registryAccess(),
        generator,
        biomes,
        sampler,
        noise,
        templates,
        seed,
        chunk,
        level,
        biomeFilter);
*///?} elif >=1.21.11 {
    return holder.value().generate(
        holder,
        level.dimension(),
        level.registryAccess(),
        generator,
        biomes,
        noise,
        templates,
        seed,
        chunk,
        references,
        level,
        biomeFilter);
//?} else {
/*    return holder.value().generate(
        level.registryAccess(),
        generator,
        biomes,
        noise,
        templates,
        seed,
        chunk,
        references,
        level,
        biomeFilter);
*///?}
  }

  public static net.minecraft.world.phys.Vec3 directionVec(net.minecraft.core.Direction direction) {
//? if >=1.21.11 {
    return direction.getUnitVec3();
//?} else {
/*    return net.minecraft.world.phys.Vec3.atLowerCornerOf(direction.getNormal());
*///?}
  }

  public static StructureTemplateManager structureTemplates(ServerLevel level) {
//? if >=26.4.1 {
/*    return level.getStructureTemplateManager();
*///?} else {
    return level.getStructureManager();
//?}
  }

  public static boolean checkSpawnRules(
      net.minecraft.world.entity.Mob mob, ServerLevel level, boolean fromEgg) {
//? if >=1.21.11 {
    return mob.checkSpawnRules(
        level, fromEgg ? net.minecraft.world.entity.EntitySpawnReason.SPAWN_ITEM_USE
            : net.minecraft.world.entity.EntitySpawnReason.NATURAL);
//?} else {
/*    return mob.checkSpawnRules(
        level, fromEgg ? net.minecraft.world.entity.MobSpawnType.SPAWN_EGG
            : net.minecraft.world.entity.MobSpawnType.NATURAL);
*///?}
  }

  public static boolean doHurtTarget(
      net.minecraft.world.entity.Mob mob, ServerLevel level, Entity target) {
//? if >=1.21.11 {
    return mob.doHurtTarget(level, target);
//?} else {
/*    return mob.doHurtTarget(target);
*///?}
  }

  public static net.minecraft.world.entity.npc.villager.VillagerProfession profession(
      net.minecraft.world.entity.npc.villager.VillagerData data) {
//? if >=1.21.11 {
    return data.profession().value();
//?} else {
/*    return data.getProfession();
*///?}
  }

  public static net.minecraft.world.entity.npc.villager.VillagerData withProfession(
      net.minecraft.world.entity.npc.villager.VillagerData data,
      net.minecraft.world.entity.npc.villager.VillagerProfession profession) {
//? if >=1.21.11 {
    return data.withProfession(
        net.minecraft.core.registries.BuiltInRegistries.VILLAGER_PROFESSION.wrapAsHolder(
            profession));
//?} else {
/*    return data.setProfession(profession);
*///?}
  }

  public static net.minecraft.world.entity.npc.villager.VillagerData withLevel(
      net.minecraft.world.entity.npc.villager.VillagerData data, int level) {
//? if >=1.21.11 {
    return data.withLevel(level);
//?} else {
/*    return data.setLevel(level);
*///?}
  }

  public static <T> int tagSize(Registry<T> registry, net.minecraft.tags.TagKey<T> tag) {
//? if >=1.21.11 {
    int size = 0;
    for (var ignored : registry.getTagOrEmpty(tag)) {
      size++;
    }
    return size;
//?} else {
/*    var set = registry.getTag(tag);
    int size = 0;
    if (set.isPresent()) {
      for (var ignored : set.get()) {
        size++;
      }
    }
    return size;
*///?}
  }

  public static net.minecraft.world.InteractionResult interact(
      Entity entity, Player player, net.minecraft.world.InteractionHand hand) {
//? if >=26.4.1 {
/*    return entity.interact(player, hand, player.position());
*///?} else {
    return entity.interact(player, hand);
//?}
  }

  public static net.minecraft.world.InteractionResult interactOn(
      Player player, Entity entity, net.minecraft.world.InteractionHand hand) {
//? if >=26.4.1 {
/*    return player.interactOn(entity, hand, entity.position());
*///?} else {
    return player.interactOn(entity, hand);
//?}
  }

  public static void resetInvulnerableTime(Entity entity) {
//? if >=26.4.1 {
/*    entity.setInvulnerableTime(0);
    if (entity instanceof net.minecraft.world.entity.LivingEntity living) {
      living.damageCooldownTime = 0;
    }
*///?} else {
    entity.invulnerableTime = 0;
//?}
  }

  public static boolean canAttackType(
      net.minecraft.world.entity.Mob mob, EntityType<?> type, ServerLevel level) {
//? if >=26.4.1 {
/*    Entity entity =
        type.create(level, net.minecraft.world.entity.EntitySpawnReason.MOB_SUMMONED);
    return entity instanceof net.minecraft.world.entity.LivingEntity living && mob.canAttack(living);
*///?} else {
    return mob.canAttackType(type);
//?}
  }

  public static RandomState randomState(
      RegistryAccess registries, NoiseGeneratorSettings settings, long seed) {
//? if >=26.4.1 {
/*    return RandomState.createForTesting(
        registries.lookup(Registries.NOISE).orElseThrow(), seed, settings);
*///?} else {
    return RandomState.create(settings, registries.lookup(Registries.NOISE).orElseThrow(), seed);
//?}
  }

  public static ChunkGeneratorStructureState structureState(
      RandomState noise, long seed, BiomeSource biomeSource, RegistryAccess registries) {
//? if >=26.4.1 {
/*    return ChunkGeneratorStructureState.createForNormal(
        noise,
        seed,
        dev.cjber.overworldodds.compat.Compat.chunkPos(BlockPos.ZERO),
        biomeSource,
        registries.lookup(Registries.STRUCTURE_SET).orElseThrow());
*///?} else {
    return ChunkGeneratorStructureState.createForNormal(
        noise, seed, biomeSource, registries.lookup(Registries.STRUCTURE_SET).orElseThrow());
//?}
  }

  public record CommandResult(boolean success, int value) {}

  public static CommandResult runCommand(CommandSourceStack source, String command) {
//? if >=26.4.1 {
/*    boolean[] success = {false};
    int[] value = {0};
    CommandSourceStack callbackSource =
        source.withCallback(
            (ran, result) -> {
              success[0] = ran;
              value[0] = result;
            });
    try {
      var parsed =
          source
              .getServer()
              .getCommands()
              .parseBox()
              .parse(command, net.minecraft.commands.ParseContext.of(callbackSource));
      parsed.unpack();
      net.minecraft.commands.Commands.performCommand(callbackSource, parsed, command);
    } catch (CommandSyntaxException error) {
      return new CommandResult(false, 0);
    }
    return new CommandResult(success[0], value[0]);
*///?} else {
    try {
      int value = source.getServer().getCommands().getDispatcher().execute(command, source);
      return new CommandResult(true, value);
    } catch (CommandSyntaxException error) {
      return new CommandResult(false, 0);
    }
//?}
  }
}
