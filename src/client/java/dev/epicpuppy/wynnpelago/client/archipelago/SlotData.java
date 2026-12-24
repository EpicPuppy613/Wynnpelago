package dev.epicpuppy.wynnpelago.client.archipelago;

import com.google.gson.annotations.SerializedName;

public record SlotData(
        @SerializedName("goal_type") int goalType,
        @SerializedName("goal_level") int goalLevel,
        @SerializedName("goal_dungeon") String goalDungeon,
        @SerializedName("goal_quest") String goalQuest,
        @SerializedName("goal_raid") String goalRaid,
        @SerializedName("extra_content_levels") int extraContentLevels,

        @SerializedName("region_lock_mode") int regionLockMode,
        @SerializedName("locked_region_enforcement") int lockedRegionEnforcement,
        @SerializedName("locked_region_countdown") int lockedRegionCountdown,

        @SerializedName("starting_max_level") int startingMaxLevel,
        @SerializedName("level_increment") int levelIncrement,
        @SerializedName("gear_lock_mode") int gearLockMode,
        @SerializedName("gear_rarity_mode") int gearRarityMode,
        @SerializedName("single_gear_rarity") int singleGearRarity,
        @SerializedName("starting_gear_level") int startingGearLevel,
        @SerializedName("gear_level_increment") int gearLevelIncrement,

        @SerializedName("quest_checks") int questChecks,
        @SerializedName("mini_quest_checks") int miniQuestChecks,
        @SerializedName("cave_checks") int caveChecks,
        @SerializedName("dungeon_checks") int dungeonChecks,
        @SerializedName("corrupted_dungeon_checks") int corruptedDungeonChecks,
        @SerializedName("level_checks") int levelChecks,
        @SerializedName("territory_checks") int territoryChecks,
        @SerializedName("secret_checks") int secretChecks,
        @SerializedName("boss_checks") int bossChecks,
        @SerializedName("raid_checks") int raidChecks,
        @SerializedName("world_event_checks") int worldEventChecks,
        @SerializedName("lootrun_checks") int lootrunChecks,

        @SerializedName("early_territory_levels") int earlyTerritoryLevels,
        @SerializedName("logical_levels") int logicalLevels,
        @SerializedName("logical_gear_levels") int logicalGearLevels,
        @SerializedName("logical_grind_spots") int logicalGrindSpots,
        @SerializedName("logical_mounts") int logicalMounts,
        @SerializedName("dungeon_quests") int dungeonQuests,

        @SerializedName("trap_duration") int trapSeconds,

        @SerializedName("death_link") int deathLink,

        @SerializedName("world_version") String worldVersion) {}
