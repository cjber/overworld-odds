package dev.cjber.overworldodds.gametest.neoforge;

//? if >=1.21.11 {
import com.mojang.serialization.MapCodec;
import dev.cjber.overworldodds.compat.Ids;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.Rotation;
//?}
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

@Mod("overworldodds_test")
public final class OverworldOddsNeoForgeGameTests {
  public OverworldOddsNeoForgeGameTests(IEventBus modBus) {
    modBus.addListener(this::onRegisterGameTests);
  }

//? if >=1.21.11 {
  @SuppressWarnings({"rawtypes", "unchecked"})
  private void onRegisterGameTests(RegisterGameTestsEvent event) {
    Holder defaultEnv = event.registerEnvironment(Ids.parse("overworldodds_test:default"),
        new TestEnvironmentDefinition.AllOf());
    Holder ghosts_followEnv = event.registerEnvironment(Ids.parse("overworldodds_test:ghosts_follow"),
        new TestEnvironmentDefinition.AllOf());
    Holder ghosts_hostilesEnv = event.registerEnvironment(Ids.parse("overworldodds_test:ghosts_hostiles"),
        new TestEnvironmentDefinition.AllOf());
    Holder ghosts_switchEnv = event.registerEnvironment(Ids.parse("overworldodds_test:ghosts_switch"),
        new TestEnvironmentDefinition.AllOf());
    Holder mythic_villages_contentEnv = event.registerEnvironment(Ids.parse("overworldodds_test:mythic_villages_content"),
        new TestEnvironmentDefinition.AllOf());
    Holder mythic_villages_traitsEnv = event.registerEnvironment(Ids.parse("overworldodds_test:mythic_villages_traits"),
        new TestEnvironmentDefinition.AllOf());
    Holder mythic_villages_kitsuneEnv = event.registerEnvironment(Ids.parse("overworldodds_test:mythic_villages_kitsune"),
        new TestEnvironmentDefinition.AllOf());
    Holder mythic_villages_sphinxEnv = event.registerEnvironment(Ids.parse("overworldodds_test:mythic_villages_sphinx"),
        new TestEnvironmentDefinition.AllOf());
    Holder mythic_villages_dropsEnv = event.registerEnvironment(Ids.parse("overworldodds_test:mythic_villages_drops"),
        new TestEnvironmentDefinition.AllOf());
    Holder mythic_villages_coinsEnv = event.registerEnvironment(Ids.parse("overworldodds_test:mythic_villages_coins"),
        new TestEnvironmentDefinition.AllOf());
    Holder mythic_villages_bossbarEnv = event.registerEnvironment(Ids.parse("overworldodds_test:mythic_villages_bossbar"),
        new TestEnvironmentDefinition.AllOf());
    Holder mythic_villages_bossbar_leaveEnv = event.registerEnvironment(Ids.parse("overworldodds_test:mythic_villages_bossbar_leave"),
        new TestEnvironmentDefinition.AllOf());
    Holder mythic_villages_leashEnv = event.registerEnvironment(Ids.parse("overworldodds_test:mythic_villages_leash"),
        new TestEnvironmentDefinition.AllOf());
    Holder mythic_villages_placementEnv = event.registerEnvironment(Ids.parse("overworldodds_test:mythic_villages_placement"),
        new TestEnvironmentDefinition.AllOf());
    Holder mythic_villages_offEnv = event.registerEnvironment(Ids.parse("overworldodds_test:mythic_villages_off"),
        new TestEnvironmentDefinition.AllOf());
    Holder mythic_villages_stallsEnv = event.registerEnvironment(Ids.parse("overworldodds_test:mythic_villages_stalls"),
        new TestEnvironmentDefinition.AllOf());
    Holder mythic_villages_mapsEnv = event.registerEnvironment(Ids.parse("overworldodds_test:mythic_villages_maps"),
        new TestEnvironmentDefinition.AllOf());
    Holder mythic_villages_relicsEnv = event.registerEnvironment(Ids.parse("overworldodds_test:mythic_villages_relics"),
        new TestEnvironmentDefinition.AllOf());
    Holder mythic_villages_piecesEnv = event.registerEnvironment(Ids.parse("overworldodds_test:mythic_villages_pieces"),
        new TestEnvironmentDefinition.AllOf());
    Holder mythic_villages_seedsEnv = event.registerEnvironment(Ids.parse("overworldodds_test:mythic_villages_seeds"),
        new TestEnvironmentDefinition.AllOf());
    Holder mythic_villages_toggleEnv = event.registerEnvironment(Ids.parse("overworldodds_test:mythic_villages_toggle"),
        new TestEnvironmentDefinition.AllOf());
    Holder mythic_villages_flatEnv = event.registerEnvironment(Ids.parse("overworldodds_test:mythic_villages_flat"),
        new TestEnvironmentDefinition.AllOf());
    Holder mythic_villages_hillsEnv = event.registerEnvironment(Ids.parse("overworldodds_test:mythic_villages_hills"),
        new TestEnvironmentDefinition.AllOf());
    Holder zombie_golems_groupEnv = event.registerEnvironment(Ids.parse("overworldodds_test:zombie_golems_group"),
        new TestEnvironmentDefinition.AllOf());
    Holder zombie_golems_capEnv = event.registerEnvironment(Ids.parse("overworldodds_test:zombie_golems_cap"),
        new TestEnvironmentDefinition.AllOf());
    Holder zombie_golems_peacefulEnv = event.registerEnvironment(Ids.parse("overworldodds_test:zombie_golems_peaceful"),
        new TestEnvironmentDefinition.AllOf());
    Holder zombie_golems_existing_peacefulEnv = event.registerEnvironment(Ids.parse("overworldodds_test:zombie_golems_existing_peaceful"),
        new TestEnvironmentDefinition.AllOf());
    Holder zombie_golems_babyEnv = event.registerEnvironment(Ids.parse("overworldodds_test:zombie_golems_baby"),
        new TestEnvironmentDefinition.AllOf());
    Holder zombie_golems_lootEnv = event.registerEnvironment(Ids.parse("overworldodds_test:zombie_golems_loot"),
        new TestEnvironmentDefinition.AllOf());
    Holder zombie_golems_target_villagerEnv = event.registerEnvironment(Ids.parse("overworldodds_test:zombie_golems_target_villager"),
        new TestEnvironmentDefinition.AllOf());
    Holder zombie_golems_target_ironEnv = event.registerEnvironment(Ids.parse("overworldodds_test:zombie_golems_target_iron"),
        new TestEnvironmentDefinition.AllOf());
    Holder zombie_golems_spawn_eggEnv = event.registerEnvironment(Ids.parse("overworldodds_test:zombie_golems_spawn_egg"),
        new TestEnvironmentDefinition.AllOf());
    Holder zombie_golems_advancementsEnv = event.registerEnvironment(Ids.parse("overworldodds_test:zombie_golems_advancements"),
        new TestEnvironmentDefinition.AllOf());
    Holder zombie_golems_coreEnv = event.registerEnvironment(Ids.parse("overworldodds_test:zombie_golems_core"),
        new TestEnvironmentDefinition.AllOf());
    Holder zombie_golems_tagsEnv = event.registerEnvironment(Ids.parse("overworldodds_test:zombie_golems_tags"),
        new TestEnvironmentDefinition.AllOf());
    Holder zombie_golems_non_raiserEnv = event.registerEnvironment(Ids.parse("overworldodds_test:zombie_golems_non_raiser"),
        new TestEnvironmentDefinition.AllOf());
    Holder zombie_golems_cureEnv = event.registerEnvironment(Ids.parse("overworldodds_test:zombie_golems_cure"),
        new TestEnvironmentDefinition.AllOf());
    Holder zombie_golems_infect_ironEnv = event.registerEnvironment(Ids.parse("overworldodds_test:zombie_golems_infect_iron"),
        new TestEnvironmentDefinition.AllOf());
    Holder zombie_golems_infect_villagerEnv = event.registerEnvironment(Ids.parse("overworldodds_test:zombie_golems_infect_villager"),
        new TestEnvironmentDefinition.AllOf());
    Holder zombie_golems_offEnv = event.registerEnvironment(Ids.parse("overworldodds_test:zombie_golems_off"),
        new TestEnvironmentDefinition.AllOf());
    ConfigGameTest configGameTest = new ConfigGameTest();
    GhostsGameTest ghostsGameTest = new GhostsGameTest();
    FortTemplateTests fortTemplateTests = new FortTemplateTests();
    FortWorldgenTests fortWorldgenTests = new FortWorldgenTests();
    VillageWorldgenTests villageWorldgenTests = new VillageWorldgenTests();
    MythicVillagesGameTest mythicVillagesGameTest = new MythicVillagesGameTest();
    RelicGameTest relicGameTest = new RelicGameTest();
    RegionalGameTest regionalGameTest = new RegionalGameTest();
    RetrogenGameTest retrogenGameTest = new RetrogenGameTest();
    ZombieGolemsGameTest zombieGolemsGameTest = new ZombieGolemsGameTest();
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:config_game_test_config_lists_every_feature", 100,
        configGameTest::configListsEveryFeature);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:config_game_test_only_regional_resources_is_off_by_default", 100,
        configGameTest::onlyRegionalResourcesIsOffByDefault);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:ghosts_game_test_ghost_phases_through_blocks", 100,
        ghostsGameTest::ghostPhasesThroughBlocks);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:ghosts_game_test_ghost_moods_and_treats", 100,
        ghostsGameTest::ghostMoodsAndTreats);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:ghosts_game_test_playful_ghost_toggles_door_and_rings_bell", 100,
        ghostsGameTest::playfulGhostTogglesDoorAndRingsBell);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:ghosts_game_test_grumpy_ghost_extinguishes_campfire_and_closes_door", 100,
        ghostsGameTest::grumpyGhostExtinguishesCampfireAndClosesDoor);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:ghosts_game_test_playful_ghost_flips_lever_and_honours_radius", 100,
        ghostsGameTest::playfulGhostFlipsLeverAndHonoursRadius);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:ghosts_game_test_shy_ghost_hides_inside_wall", 300,
        ghostsGameTest::shyGhostHidesInsideWall);
    register(event, ghosts_followEnv, "minecraft:empty", "overworldodds_test:ghosts_game_test_curious_ghost_follows_through_wall", 300,
        ghostsGameTest::curiousGhostFollowsThroughWall);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:ghosts_game_test_pranks_cover_wooden_blocks_only", 100,
        ghostsGameTest::pranksCoverWoodenBlocksOnly);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:ghosts_game_test_ghost_drops_phantom_membrane", 100,
        ghostsGameTest::ghostDropsPhantomMembrane);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:ghosts_game_test_advancements_are_loaded", 100,
        ghostsGameTest::advancementsAreLoaded);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:ghosts_game_test_ghost_becomes_shy_when_stared_at", 120,
        ghostsGameTest::ghostBecomesShyWhenStaredAt);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:ghosts_game_test_mood_expires_on_its_own", 100,
        ghostsGameTest::moodExpiresOnItsOwn);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:ghosts_game_test_ghost_natural_spawn_rules", 100,
        ghostsGameTest::ghostNaturalSpawnRules);
    register(event, ghosts_switchEnv, "minecraft:empty", "overworldodds_test:ghosts_game_test_switched_off_ghosts_play_no_pranks_and_warn_of_nothing", 100,
        ghostsGameTest::switchedOffGhostsPlayNoPranksAndWarnOfNothing);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:ghosts_game_test_feeding_treats_befriends_the_ghost", 100,
        ghostsGameTest::feedingTreatsBefriendsTheGhost);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:ghosts_game_test_friend_follows_its_owner_across_the_world", 100,
        ghostsGameTest::friendFollowsItsOwnerAcrossTheWorld);
    register(event, ghosts_hostilesEnv, "minecraft:empty", "overworldodds_test:ghosts_game_test_friend_warns_of_hostile_mobs_only", 100,
        ghostsGameTest::friendWarnsOfHostileMobsOnly);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:ghosts_game_test_pranks_respect_mob_griefing_and_config", 100,
        ghostsGameTest::pranksRespectMobGriefingAndConfig);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:ghosts_game_test_tags_decide_what_ghosts_touch", 100,
        ghostsGameTest::tagsDecideWhatGhostsTouch);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:ghosts_game_test_playful_ghost_plays_note_blocks_and_turns_framed_items", 100,
        ghostsGameTest::playfulGhostPlaysNoteBlocksAndTurnsFramedItems);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:ghosts_game_test_ghost_entity_and_spawn_egg_registered", 100,
        ghostsGameTest::ghostEntityAndSpawnEggRegistered);
    register(event, defaultEnv, "overworldodds:holdfasts/hill_fort", "overworldodds_test:fort_template_tests_hill_fort_walls_resist_blasts", 100,
        fortTemplateTests::hillFortWallsResistBlasts);
    register(event, defaultEnv, "overworldodds:holdfasts/plains_fort", "overworldodds_test:fort_template_tests_plains_fort_walls_resist_blasts", 100,
        fortTemplateTests::plainsFortWallsResistBlasts);
    register(event, defaultEnv, "overworldodds:holdfasts/hill_fort", "overworldodds_test:fort_template_tests_hill_fort_slits_see_out", 100,
        fortTemplateTests::hillFortSlitsSeeOut);
    register(event, defaultEnv, "overworldodds:holdfasts/plains_fort", "overworldodds_test:fort_template_tests_plains_fort_slits_see_out", 100,
        fortTemplateTests::plainsFortSlitsSeeOut);
    register(event, defaultEnv, "overworldodds:holdfasts/hill_fort", "overworldodds_test:fort_template_tests_hill_fort_step_reachable_from_gate", 100,
        fortTemplateTests::hillFortStepReachableFromGate);
    register(event, defaultEnv, "overworldodds:holdfasts/plains_fort", "overworldodds_test:fort_template_tests_plains_fort_step_reachable_from_gate", 100,
        fortTemplateTests::plainsFortStepReachableFromGate);
    register(event, defaultEnv, "overworldodds:holdfasts/hill_fort", "overworldodds_test:fort_template_tests_hill_fort_is_unmanned_with_one_cache", 100,
        fortTemplateTests::hillFortIsUnmannedWithOneCache);
    register(event, defaultEnv, "overworldodds:holdfasts/plains_fort", "overworldodds_test:fort_template_tests_plains_fort_is_unmanned_with_one_cache", 100,
        fortTemplateTests::plainsFortIsUnmannedWithOneCache);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:fort_worldgen_tests_forts_use_the_declared_spacing", 100,
        fortWorldgenTests::fortsUseTheDeclaredSpacing);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:fort_worldgen_tests_hill_fort_generates_near_spawn_on_fixed_seed", 100,
        fortWorldgenTests::hillFortGeneratesNearSpawnOnFixedSeed);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:fort_worldgen_tests_plains_fort_generates_near_spawn_on_fixed_seed", 100,
        fortWorldgenTests::plainsFortGeneratesNearSpawnOnFixedSeed);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:fort_worldgen_tests_fort_cache_holds_modest_supplies", 100,
        fortWorldgenTests::fortCacheHoldsModestSupplies);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:fort_worldgen_tests_forts_load_only_while_switched_on", 100,
        fortWorldgenTests::fortsLoadOnlyWhileSwitchedOn);
    register(event, mythic_villages_contentEnv, "minecraft:empty", "overworldodds_test:mythic_villages_game_test_all_cultures_have_distinct_registered_content", 100,
        mythicVillagesGameTest::allCulturesHaveDistinctRegisteredContent);
    register(event, mythic_villages_contentEnv, "minecraft:empty", "overworldodds_test:mythic_villages_game_test_mythic_recipes_unlock_in_limited_crafting", 100,
        mythicVillagesGameTest::mythicRecipesUnlockInLimitedCrafting);
    register(event, mythic_villages_contentEnv, "minecraft:empty", "overworldodds_test:mythic_villages_game_test_merchants_have_translated_names", 100,
        mythicVillagesGameTest::merchantsHaveTranslatedNames);
    register(event, mythic_villages_stallsEnv, "minecraft:empty", "overworldodds_test:mythic_villages_game_test_villagers_take_market_stalls", dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.STALL_TIMEOUT_TICKS,
        mythicVillagesGameTest::villagersTakeMarketStalls);
    register(event, mythic_villages_contentEnv, "minecraft:empty", "overworldodds_test:mythic_villages_game_test_stalls_hire_only_while_switched_on", 100,
        mythicVillagesGameTest::stallsHireOnlyWhileSwitchedOn);

    register(event, mythic_villages_traitsEnv, "minecraft:empty", "overworldodds_test:mythic_villages_game_test_guardian_traits_match_the_readme", 100,
        mythicVillagesGameTest::guardianTraitsMatchTheReadme);
    register(event, mythic_villages_kitsuneEnv, "minecraft:empty", "overworldodds_test:mythic_villages_game_test_kitsune_teleports_when_hurt", 100,
        mythicVillagesGameTest::kitsuneTeleportsWhenHurt);
    register(event, mythic_villages_sphinxEnv, "minecraft:empty", "overworldodds_test:mythic_villages_game_test_sphinx_weakens_its_target", 100,
        mythicVillagesGameTest::sphinxWeakensItsTarget);
    register(event, mythic_villages_dropsEnv, "minecraft:empty", "overworldodds_test:mythic_villages_game_test_mythic_creature_drops_its_culture_trophy", 100,
        mythicVillagesGameTest::mythicCreatureDropsItsCultureTrophy);
    register(event, mythic_villages_coinsEnv, "minecraft:empty", "overworldodds_test:mythic_villages_game_test_mythic_creature_drops_coins", 100,
        mythicVillagesGameTest::mythicCreatureDropsCoins);
    register(event, mythic_villages_bossbarEnv, "minecraft:empty", "overworldodds_test:mythic_villages_game_test_guardian_boss_bar_tracks_health", 100,
        mythicVillagesGameTest::guardianBossBarTracksHealth);
    register(event, mythic_villages_bossbar_leaveEnv, "minecraft:empty", "overworldodds_test:mythic_villages_game_test_guardian_boss_bar_leaves_with_the_player", 100,
        mythicVillagesGameTest::guardianBossBarLeavesWithThePlayer);
    register(event, mythic_villages_leashEnv, "minecraft:empty", "overworldodds_test:mythic_villages_game_test_guardian_keeps_and_remembers_its_home", 100,
        mythicVillagesGameTest::guardianKeepsAndRemembersItsHome);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:mythic_villages_game_test_iron_golems_leave_guardians_alone", 100,
        mythicVillagesGameTest::ironGolemsLeaveGuardiansAlone);
    register(event, mythic_villages_placementEnv, "minecraft:empty", "overworldodds_test:mythic_villages_game_test_villages_share_one_placement", 100,
        mythicVillagesGameTest::villagesShareOnePlacement);
    register(event, mythic_villages_offEnv, "minecraft:empty", "overworldodds_test:mythic_villages_game_test_switched_off_no_villages_and_no_map_trades", 100,
        mythicVillagesGameTest::switchedOffNoVillagesAndNoMapTrades);
    register(event, mythic_villages_mapsEnv, "minecraft:empty", "overworldodds_test:mythic_villages_game_test_apprentice_map_search_does_not_block_the_server", dev.cjber.overworldodds.gametest.mythicvillages.MythicVillagesGameTest.MAP_TIMEOUT_TICKS,
        mythicVillagesGameTest::apprenticeMapSearchDoesNotBlockTheServer);
    register(event, mythic_villages_mapsEnv, "minecraft:empty", "overworldodds_test:mythic_villages_game_test_merchants_sell_maps_to_the_next_culture", 100,
        mythicVillagesGameTest::merchantsSellMapsToTheNextCulture);
    register(event, mythic_villages_relicsEnv, "minecraft:empty", "overworldodds_test:relic_game_test_labrys_charges_forward_and_hurts_mobs_in_the_way", 100,
        relicGameTest::labrysChargesForwardAndHurtsMobsInTheWay);
    register(event, mythic_villages_relicsEnv, "minecraft:empty", "overworldodds_test:relic_game_test_charm_gives_strength_and_speed_for_food", 100,
        relicGameTest::charmGivesStrengthAndSpeedForFood);
    register(event, mythic_villages_relicsEnv, "minecraft:empty", "overworldodds_test:relic_game_test_ankh_makes_nearby_mobs_glow", 100,
        relicGameTest::ankhMakesNearbyMobsGlow);
    register(event, mythic_villages_relicsEnv, "minecraft:empty", "overworldodds_test:relic_game_test_fan_blinks_forward", 100,
        relicGameTest::fanBlinksForward);
    register(event, mythic_villages_relicsEnv, "minecraft:empty", "overworldodds_test:relic_game_test_relic_does_nothing_while_the_feature_is_off_or_on_cooldown", 100,
        relicGameTest::relicDoesNothingWhileTheFeatureIsOffOrOnCooldown);
    register(event, mythic_villages_piecesEnv, "minecraft:empty", "overworldodds_test:village_worldgen_tests_every_piece_is_reachable_and_valid", 100,
        villageWorldgenTests::everyPieceIsReachableAndValid);
    register(event, mythic_villages_seedsEnv, "minecraft:empty", "overworldodds_test:village_worldgen_tests_villages_are_complete_and_varied_on_several_seeds", 400,
        villageWorldgenTests::villagesAreCompleteAndVariedOnSeveralSeeds);
    register(event, mythic_villages_toggleEnv, "minecraft:empty", "overworldodds_test:village_worldgen_tests_a_culture_switched_off_does_not_generate", 100,
        villageWorldgenTests::aCultureSwitchedOffDoesNotGenerate);
    register(event, mythic_villages_flatEnv, "minecraft:empty", "overworldodds_test:village_worldgen_tests_villages_stand_on_flat_ground", 1200,
        villageWorldgenTests::villagesStandOnFlatGround);
    register(event, mythic_villages_hillsEnv, "minecraft:empty", "overworldodds_test:village_worldgen_tests_villages_stand_on_natural_ground", 1200,
        villageWorldgenTests::villagesStandOnNaturalGround);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:regional_game_test_regional_ore_and_crop_spawning", 600,
        regionalGameTest::regionalOreAndCropSpawning);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:regional_game_test_nether_regions_and_compass", 600,
        regionalGameTest::netherRegionsAndCompass);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:regional_game_test_switched_off_leaves_the_world_alone", 600,
        regionalGameTest::switchedOffLeavesTheWorldAlone);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:retrogen_game_test_places_structure_with_loot_once", 200,
        retrogenGameTest::placesStructureWithLootOnce);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:retrogen_game_test_preview_does_not_modify_world", 200,
        retrogenGameTest::previewDoesNotModifyWorld);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:retrogen_game_test_skips_overlapping_structure_start", 200,
        retrogenGameTest::skipsOverlappingStructureStart);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:retrogen_game_test_settings_set_the_default_radius_and_placement_limit", 200,
        retrogenGameTest::settingsSetTheDefaultRadiusAndPlacementLimit);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:retrogen_game_test_settings_reject_large_radius_and_disabled_structure", 200,
        retrogenGameTest::settingsRejectLargeRadiusAndDisabledStructure);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:retrogen_game_test_status_list_and_help_work", 200,
        retrogenGameTest::statusListAndHelpWork);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:retrogen_game_test_unloaded_chunks_are_skipped", 200,
        retrogenGameTest::unloadedChunksAreSkipped);
    register(event, defaultEnv, "minecraft:empty", "overworldodds_test:retrogen_game_test_switched_off_feature_has_no_command", 200,
        retrogenGameTest::switchedOffFeatureHasNoCommand);
    register(event, zombie_golems_groupEnv, "minecraft:empty", "overworldodds_test:zombie_golems_game_test_group_of_zombie_villagers_raises_a_zombie_golem", 100,
        zombieGolemsGameTest::groupOfZombieVillagersRaisesAZombieGolem);
    register(event, zombie_golems_capEnv, "minecraft:empty", "overworldodds_test:zombie_golems_game_test_zombie_golem_stops_at_the_nearby_cap", 100,
        zombieGolemsGameTest::zombieGolemStopsAtTheNearbyCap);
    register(event, zombie_golems_peacefulEnv, "minecraft:empty", "overworldodds_test:zombie_golems_game_test_peaceful_difficulty_stops_golem_rising", 100,
        zombieGolemsGameTest::peacefulDifficultyStopsGolemRising);
    register(event, zombie_golems_existing_peacefulEnv, "minecraft:empty", "overworldodds_test:zombie_golems_game_test_existing_golems_stop_attacking_on_peaceful", 300,
        zombieGolemsGameTest::existingGolemsStopAttackingOnPeaceful);
    register(event, zombie_golems_babyEnv, "minecraft:empty", "overworldodds_test:zombie_golems_game_test_baby_zombie_villagers_do_not_raise_golems", 100,
        zombieGolemsGameTest::babyZombieVillagersDoNotRaiseGolems);
    register(event, zombie_golems_lootEnv, "minecraft:empty", "overworldodds_test:zombie_golems_game_test_zombie_golem_drops_an_infected_core_and_iron", 100,
        zombieGolemsGameTest::zombieGolemDropsAnInfectedCoreAndIron);
    register(event, zombie_golems_target_villagerEnv, "minecraft:empty", "overworldodds_test:zombie_golems_game_test_zombie_golem_targets_villagers", 200,
        zombieGolemsGameTest::zombieGolemTargetsVillagers);
    register(event, zombie_golems_target_ironEnv, "minecraft:empty", "overworldodds_test:zombie_golems_game_test_zombie_golem_targets_iron_golems", 200,
        zombieGolemsGameTest::zombieGolemTargetsIronGolems);
    register(event, zombie_golems_spawn_eggEnv, "minecraft:empty", "overworldodds_test:zombie_golems_game_test_spawn_egg_creates_a_zombie_golem", 100,
        zombieGolemsGameTest::spawnEggCreatesAZombieGolem);
    register(event, zombie_golems_advancementsEnv, "minecraft:empty", "overworldodds_test:zombie_golems_game_test_advancements_are_loaded", 100,
        zombieGolemsGameTest::advancementsAreLoaded);
    register(event, zombie_golems_coreEnv, "minecraft:empty", "overworldodds_test:zombie_golems_game_test_infected_core_in_inventory_cuts_hostile_spawns", 100,
        zombieGolemsGameTest::infectedCoreInInventoryCutsHostileSpawns);
    register(event, zombie_golems_tagsEnv, "minecraft:empty", "overworldodds_test:zombie_golems_game_test_tags_let_other_mods_opt_in", 100,
        zombieGolemsGameTest::tagsLetOtherModsOptIn);
    register(event, zombie_golems_non_raiserEnv, "minecraft:empty", "overworldodds_test:zombie_golems_game_test_mobs_outside_the_raiser_tag_do_not_raise_golems", 100,
        zombieGolemsGameTest::mobsOutsideTheRaiserTagDoNotRaiseGolems);
    register(event, zombie_golems_cureEnv, "minecraft:empty", "overworldodds_test:zombie_golems_game_test_weakness_and_a_golden_apple_cure_a_zombie_golem", 200,
        zombieGolemsGameTest::weaknessAndAGoldenAppleCureAZombieGolem);
    register(event, zombie_golems_infect_ironEnv, "minecraft:empty", "overworldodds_test:zombie_golems_game_test_iron_golem_killed_by_a_zombie_becomes_a_zombie_golem", 100,
        zombieGolemsGameTest::ironGolemKilledByAZombieBecomesAZombieGolem);
    register(event, zombie_golems_infect_villagerEnv, "minecraft:empty", "overworldodds_test:zombie_golems_game_test_villager_killed_by_a_zombie_golem_becomes_a_zombie_villager", 100,
        zombieGolemsGameTest::villagerKilledByAZombieGolemBecomesAZombieVillager);
    register(event, zombie_golems_offEnv, "minecraft:empty", "overworldodds_test:zombie_golems_game_test_switched_off_golems_do_not_rise_or_infect", 100,
        zombieGolemsGameTest::switchedOffGolemsDoNotRiseOrInfect);
  }

  @SuppressWarnings({"rawtypes", "unchecked"})
  private static void register(RegisterGameTestsEvent event, Holder environment, String structure,
      String name, int maxTicks, Consumer<GameTestHelper> body) {
    TestData data = new TestData(environment, Ids.parse(structure), maxTicks, 0, true, Rotation.NONE);
    event.registerTest(Ids.parse(name),
        testData -> new MethodGameTest(testData, body), data);
  }

  @SuppressWarnings({"rawtypes", "unchecked"})
  private static final class MethodGameTest extends GameTestInstance {
    private final Consumer<GameTestHelper> body;

    private MethodGameTest(TestData data, Consumer<GameTestHelper> body) {
      super(data);
      this.body = body;
    }

    @Override
    public void run(GameTestHelper helper) {
      body.accept(helper);
    }

    @Override
    public MapCodec<? extends GameTestInstance> codec() {
      return FunctionGameTestInstance.CODEC;
    }

    @Override
    protected MutableComponent typeDescription() {
      return Component.literal("Overworld Odds game test");
    }
  }
//?} else {
/*  private void onRegisterGameTests(RegisterGameTestsEvent event) {
    event.register(ConfigGameTest.class);
    event.register(GhostsGameTest.class);
    event.register(FortTemplateTests.class);
    event.register(FortWorldgenTests.class);
    event.register(MythicVillagesGameTest.class);
    event.register(RelicGameTest.class);
    event.register(VillageWorldgenTests.class);
    event.register(RegionalGameTest.class);
    event.register(RetrogenGameTest.class);
    event.register(ZombieGolemsGameTest.class);
  }
*///?}
}
