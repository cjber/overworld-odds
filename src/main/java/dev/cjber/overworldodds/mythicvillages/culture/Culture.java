package dev.cjber.overworldodds.mythicvillages.culture;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

/** One real-world inspired culture: its village, merchant, items and mythic creature. */
public enum Culture {
  HELLENIC("hellenic", "drachma", "hoplite_spear", "minotaur_horn", "minotaur"),
  NORSE("norse", "silver_arm_ring", "bearded_axe", "fenrir_fang", "fenrir"),
  EGYPTIAN("egyptian", "scarab_talisman", "khopesh", "sphinx_riddle_stone", "sphinx"),
  JAPANESE("japanese", "koban", "katana", "kitsune_tail", "kitsune");

  public static final Codec<Culture> CODEC =
      Codec.STRING.comapFlatMap(
          id -> {
            Culture culture = byId(id);
            return culture == null
                ? DataResult.error(() -> "Unknown culture " + id)
                : DataResult.success(culture);
          },
          Culture::id);

  private final String id;
  private final String currencyItem;
  private final String weaponItem;
  private final String trophyItem;
  private final String creatureId;

  Culture(String id, String currencyItem, String weaponItem, String trophyItem, String creatureId) {
    this.id = id;
    this.currencyItem = currencyItem;
    this.weaponItem = weaponItem;
    this.trophyItem = trophyItem;
    this.creatureId = creatureId;
  }

  /** The culture with this id, or null when none matches. */
  public static Culture byId(String id) {
    for (Culture culture : values()) {
      if (culture.id.equals(id)) {
        return culture;
      }
    }
    return null;
  }

  public String id() {
    return id;
  }

  public String currencyItem() {
    return currencyItem;
  }

  public String weaponItem() {
    return weaponItem;
  }

  public String trophyItem() {
    return trophyItem;
  }

  public String creatureId() {
    return creatureId;
  }

  public String stallId() {
    return id + "_stall";
  }

  public String villageStructureId() {
    return id + "_village";
  }
}
