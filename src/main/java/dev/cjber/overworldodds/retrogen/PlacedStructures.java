package dev.cjber.overworldodds.retrogen;

import dev.cjber.overworldodds.OverworldOdds;
import java.util.HashSet;
import java.util.Set;
//? if >=1.21.11 {
import com.mojang.serialization.Codec;
import java.util.ArrayList;
//?} else if >=1.21 {
/*import net.minecraft.core.HolderLookup;
*///?} else {
/*
*///?}
//? if <1.21.11 {
/*import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
*///?}
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
//? if >=1.21 {
import net.minecraft.util.datafix.DataFixTypes;
//?} else {
/*
*///?}
import net.minecraft.world.level.saveddata.SavedData;
//? if >=1.21.11 {
import net.minecraft.world.level.saveddata.SavedDataType;
//?}

/**
 * Records every structure start placed by retrogen, so a second run never places the same structure
 * in the same chunk again, even if a chunk's generated data was copied or restored without the
 * start.
 */
public final class PlacedStructures extends SavedData {
  private static final String STORAGE_KEY = "overworldodds_retrogen_placed";
  private static final String LIST_KEY = "placements";
//? if >=1.21.11 {
  private static final Codec<PlacedStructures> CODEC =
      Codec.STRING
          .listOf()
          .xmap(
              list -> new PlacedStructures(new HashSet<>(list)),
              state -> new ArrayList<>(state.placements));
  private static final SavedDataType<PlacedStructures> TYPE =
      new SavedDataType<>(
//? if >=26.4.1 {
/*          OverworldOdds.id(STORAGE_KEY), PlacedStructures::new, CODEC, DataFixTypes.LEVEL);
*///?} else {
          STORAGE_KEY, PlacedStructures::new, CODEC, DataFixTypes.LEVEL);
//?}
//?} else if >=1.21 {
/*  private static final SavedData.Factory<PlacedStructures> FACTORY =
      new SavedData.Factory<>(PlacedStructures::new, PlacedStructures::load, DataFixTypes.LEVEL);
*///?} else {
/*
*///?}

  private final Set<String> placements = new HashSet<>();

  private PlacedStructures() {}

  private PlacedStructures(Set<String> placements) {
    this.placements.addAll(placements);
  }

  public static PlacedStructures get(ServerLevel level) {
//? if >=1.21.11 {
    return level.getDataStorage().computeIfAbsent(TYPE);
//?} else if >=1.21 {
/*    return level.getDataStorage().computeIfAbsent(FACTORY, STORAGE_KEY);
*///?} else {
/*    return level.getDataStorage().computeIfAbsent(PlacedStructures::load, PlacedStructures::new, STORAGE_KEY);
*///?}
  }

  public static String key(
      ServerLevel level, Identifier structureId, int chunkX, int chunkZ) {
    return level.dimension().identifier() + "|" + structureId + "|" + chunkX + "," + chunkZ;
  }

  public boolean contains(String key) {
    return placements.contains(key);
  }

  public void record(String key) {
    if (placements.add(key)) setDirty();
  }

  public int size() {
    return placements.size();
  }

//? if <1.21.11 {
  /*@Override
//? if >=1.21 {
  public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
//?} else {
/^  public CompoundTag save(CompoundTag tag) {
^///?}
    ListTag list = new ListTag();
    for (String key : placements) list.add(StringTag.valueOf(key));
    tag.put(LIST_KEY, list);
    return tag;
  }

//? if >=1.21 {
  private static PlacedStructures load(CompoundTag tag, HolderLookup.Provider registries) {
//?} else {
/^  private static PlacedStructures load(CompoundTag tag) {
^///?}
    PlacedStructures state = new PlacedStructures();
    ListTag list = tag.getList(LIST_KEY, Tag.TAG_STRING);
    for (int i = 0; i < list.size(); i++) state.placements.add(list.getString(i));
    return state;
  }
*///?}
}
