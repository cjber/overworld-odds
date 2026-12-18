package dev.cjber.overworldodds.gametest;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import dev.cjber.overworldodds.config.FeatureEnabledCondition;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.storage.loot.LootTable;
//? if >=1.21 {
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.GameType;
//?} else {
/*import net.minecraft.resources.RegistryOps;
*///?}

/** Version differences the gametests meet. */
public final class TestCompat {
  private TestCompat() {}

  public static Player mockPlayer(GameTestHelper helper) {
//? if >=1.21 {
    return helper.makeMockPlayer(GameType.SURVIVAL);
//?} else {
/*    return helper.makeMockPlayer();
*///?}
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

  public static boolean advancementLoaded(MinecraftServer server, ResourceLocation id) {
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
  public static LootTable lootTable(MinecraftServer server, ResourceLocation id) {
//? if >=1.21 {
    return server.reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, id));
//?} else {
/*    return server.getLootData().getLootTable(id);
*///?}
  }

  public static boolean conditionPasses(String feature) {
//? if >=1.21 {
    return new FeatureEnabledCondition(feature).test(null);
//?} else {
/*    return FeatureEnabledCondition.enabled(feature);
*///?}
  }

  public static EntityType<?> eggType(SpawnEggItem egg) {
//? if >=1.21 {
    return egg.getType(new ItemStack(egg));
//?} else {
/*    return egg.getType(null);
*///?}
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
  public static ItemStack recipeResult(ServerLevel level, ResourceLocation id) {
//? if >=1.21 {
    var holder = level.getServer().getRecipeManager().byKey(id).orElse(null);
    return holder == null ? null : holder.value().getResultItem(level.registryAccess());
//?} else {
/*    var recipe = level.getServer().getRecipeManager().byKey(id).orElse(null);
    return recipe == null ? null : recipe.getResultItem(level.registryAccess());
*///?}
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
}
