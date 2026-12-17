package dev.cjber.overworldodds.zombiegolems;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

class ZombieGolemsSettingsTest {
  private static final double EPSILON = 1.0e-9;

  private static JsonObject json(String text) {
    return JsonParser.parseString(text).getAsJsonObject();
  }

  @Test
  void emptySectionGivesTheDefaults() {
    ZombieGolemsSettings s = ZombieGolemsSettings.parse(new JsonObject());
    assertEquals(100, s.spawnIntervalTicks);
    assertEquals(16.0, s.villagerScanRadius, EPSILON);
    assertEquals(0.01, s.baseSpawnChance, EPSILON);
    assertEquals(0.01, s.perExtraVillagerChance, EPSILON);
    assertEquals(0.10, s.maxSpawnChance, EPSILON);
    assertEquals(2, s.maxGolemsNearby);
    assertEquals(32.0, s.golemCheckRadius, EPSILON);
    assertEquals(100.0, s.golemMaxHealth, EPSILON);
    assertEquals(15.0, s.golemAttackDamage, EPSILON);
    assertEquals(0.25, s.golemMovementSpeed, EPSILON);
    assertEquals(32.0, s.coreRadius, EPSILON);
    assertEquals(0.75, s.coreSpawnReduction, EPSILON);
    assertEquals(3600, s.cureTicks);
    assertEquals(0.5, s.ironGolemInfectionChance, EPSILON);
    assertTrue(s.golemsInfectVillagers);
  }

  @Test
  void outOfRangeValuesAreClamped() {
    ZombieGolemsSettings s =
        ZombieGolemsSettings.parse(
            json(
                """
                {"spawnIntervalTicks": 0, "villagerScanRadius": 500, "baseSpawnChance": -1,
                 "perExtraVillagerChance": 4, "maxSpawnChance": 1.5, "maxGolemsNearby": -5,
                 "golemCheckRadius": 0, "golemMaxHealth": 0, "golemAttackDamage": -10,
                 "golemMovementSpeed": 99, "coreRadius": 999, "coreSpawnReduction": -0.5,
                 "cureTicks": 0, "ironGolemInfectionChance": 3}
                """));
    assertEquals(1, s.spawnIntervalTicks);
    assertEquals(64.0, s.villagerScanRadius, EPSILON);
    assertEquals(0.0, s.baseSpawnChance, EPSILON);
    assertEquals(1.0, s.perExtraVillagerChance, EPSILON);
    assertEquals(1.0, s.maxSpawnChance, EPSILON);
    assertEquals(0, s.maxGolemsNearby);
    assertEquals(1.0, s.golemCheckRadius, EPSILON);
    assertEquals(1.0, s.golemMaxHealth, EPSILON);
    assertEquals(0.0, s.golemAttackDamage, EPSILON);
    assertEquals(2.0, s.golemMovementSpeed, EPSILON);
    assertEquals(128.0, s.coreRadius, EPSILON);
    assertEquals(0.0, s.coreSpawnReduction, EPSILON);
    assertEquals(1, s.cureTicks);
    assertEquals(1.0, s.ironGolemInfectionChance, EPSILON);
  }

  @Test
  void wrongTypesAndNonFiniteValuesKeepTheDefaults() {
    ZombieGolemsSettings s =
        ZombieGolemsSettings.parse(
            json(
                """
                {"villagerScanRadius": "NaN", "golemMaxHealth": "wide", "cureTicks": true,
                 "golemsInfectVillagers": "no", "coreRadius": null}
                """));
    assertEquals(16.0, s.villagerScanRadius, EPSILON);
    assertEquals(100.0, s.golemMaxHealth, EPSILON);
    assertEquals(3600, s.cureTicks);
    assertTrue(s.golemsInfectVillagers);
    assertEquals(32.0, s.coreRadius, EPSILON);
  }

  @Test
  void writtenSettingsParseBackToTheSame() {
    ZombieGolemsSettings s = new ZombieGolemsSettings();
    s.spawnIntervalTicks = 40;
    s.golemMaxHealth = 250.0;
    s.coreSpawnReduction = 0.5;
    s.golemsInfectVillagers = false;
    JsonObject written = s.write();
    assertEquals(15, written.size());
    ZombieGolemsSettings back = ZombieGolemsSettings.parse(written);
    assertEquals(40, back.spawnIntervalTicks);
    assertEquals(250.0, back.golemMaxHealth, EPSILON);
    assertEquals(0.5, back.coreSpawnReduction, EPSILON);
    assertFalse(back.golemsInfectVillagers);
  }
}
