package dev.cjber.overworldodds.retrogen;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Records every structure start placed by retrogen, so a second run never places the same structure
 * in the same chunk again, even if a chunk's generated data was copied or restored without the
 * start.
 */
public final class PlacedStructures extends SavedData {
  private static final String STORAGE_KEY = "overworldodds_retrogen_placed";
  private static final String LIST_KEY = "placements";
  private static final SavedData.Factory<PlacedStructures> FACTORY =
      new SavedData.Factory<>(PlacedStructures::new, PlacedStructures::load, DataFixTypes.LEVEL);

  private final Set<String> placements = new HashSet<>();

  public static PlacedStructures get(ServerLevel level) {
    return level.getDataStorage().computeIfAbsent(FACTORY, STORAGE_KEY);
  }

  public static String key(
      ServerLevel level, ResourceLocation structureId, int chunkX, int chunkZ) {
    return level.dimension().location() + "|" + structureId + "|" + chunkX + "," + chunkZ;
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

  @Override
  public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
    ListTag list = new ListTag();
    for (String key : placements) list.add(StringTag.valueOf(key));
    tag.put(LIST_KEY, list);
    return tag;
  }

  private static PlacedStructures load(CompoundTag tag, HolderLookup.Provider registries) {
    PlacedStructures state = new PlacedStructures();
    ListTag list = tag.getList(LIST_KEY, Tag.TAG_STRING);
    for (int i = 0; i < list.size(); i++) state.placements.add(list.getString(i));
    return state;
  }
}
