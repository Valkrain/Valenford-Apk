package com.example.game.data

import com.example.game.model.*
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Expanded Cartography & Grand Treasure Hunting Catalog:
 * - Standard Biomes, Cryptic Riddle Scrolls, Multi-Stage Expedition Chains, and Dungeon Vault Charts
 * - Realm Exploration Completion Milestones (25%, 50%, 80%, 100%) per Biome
 * - Cartographer Gear, Explorer Artifacts, and Craftable Survey Charts / Gear Recipes
 * - Guarded High-Tier Treasure Ambush Specs & Expanded Treasure Loot Tables
 */

val REALM_MILESTONE_TIERS: List<Int> = listOf(25, 50, 80, 100)

data class RealmMilestoneRewardDef(
    val zoneId: BiomeId,
    val tierPct: Int,
    val title: String,
    val gold: Int,
    val fame: Int,
    val cartographyXp: Double,
    val itemRewards: List<Pair<String, Int>>,
    val unlocksRecipeId: String? = null,
    val perkSummary: String,
)

fun milestoneKey(zoneId: BiomeId, tierPct: Int): String = "${zoneId.wire}:$tierPct"

fun getRealmMilestoneReward(zoneId: BiomeId, tierPct: Int): RealmMilestoneRewardDef {
    val tierMult = when (zoneId) {
        BiomeId.VALENFORD -> 1
        BiomeId.WOODS -> 2
        BiomeId.COAST -> 2
        BiomeId.IRONCRAG -> 3
        BiomeId.CALDERA -> 4
        BiomeId.RUINS -> 5
    }
    val realmTitle = when (zoneId) {
        BiomeId.VALENFORD -> "Valenford"
        BiomeId.WOODS -> "Whispering Woods"
        BiomeId.COAST -> "Moonstone Coast"
        BiomeId.IRONCRAG -> "Ironcrag Peaks"
        BiomeId.CALDERA -> "Obsidian Caldera"
        BiomeId.RUINS -> "Sunken Ruins"
    }
    return when (tierPct) {
        25 -> RealmMilestoneRewardDef(
            zoneId = zoneId,
            tierPct = 25,
            title = "$realmTitle Trailblazer",
            gold = 45 * tierMult,
            fame = 18 * tierMult,
            cartographyXp = 1.4,
            itemRewards = listOf("waystone_charge" to 2, "riddle_treasure_scroll" to 1),
            perkSummary = "+2 Overworld Reveal Radius in $realmTitle",
        )
        50 -> RealmMilestoneRewardDef(
            zoneId = zoneId,
            tierPct = 50,
            title = "$realmTitle Surveyor",
            gold = 85 * tierMult,
            fame = 35 * tierMult,
            cartographyXp = 2.2,
            itemRewards = listOf("dungeon_vault_chart" to 1, "blank_runestone" to 1),
            unlocksRecipeId = when (zoneId) {
                BiomeId.VALENFORD -> "craft_carto_compass"
                BiomeId.WOODS -> "craft_carto_cloak"
                BiomeId.COAST -> "craft_carto_spyglass"
                BiomeId.IRONCRAG -> "craft_carto_boots"
                BiomeId.CALDERA -> "craft_carto_coat"
                BiomeId.RUINS -> "craft_carto_signet"
            },
            perkSummary = "Unlocks Regional Cartographer Craft Blueprint",
        )
        80 -> RealmMilestoneRewardDef(
            zoneId = zoneId,
            tierPct = 80,
            title = "$realmTitle Pathfinder",
            gold = 140 * tierMult,
            fame = 60 * tierMult,
            cartographyXp = 3.2,
            itemRewards = listOf(
                "expedition_chain_ledger" to 1,
                (if (tierMult >= 4) "gem_opal" else "gem_sapphire") to 1,
            ),
            perkSummary = "+15% Treasure Gold & Gem Odds",
        )
        else -> RealmMilestoneRewardDef(
            zoneId = zoneId,
            tierPct = 100,
            title = "$realmTitle Grand Cartographer",
            gold = 240 * tierMult,
            fame = 110 * tierMult,
            cartographyXp = 5.0,
            itemRewards = listOf(
                when (zoneId) {
                    BiomeId.VALENFORD -> "carto_brass_compass"
                    BiomeId.WOODS -> "carto_horizon_cloak"
                    BiomeId.COAST -> "carto_aether_spyglass"
                    BiomeId.IRONCRAG -> "carto_winged_boots"
                    BiomeId.CALDERA -> "carto_chart_coat"
                    BiomeId.RUINS -> "carto_relic_signet"
                } to 1,
                "waystone_charge" to 3,
            ),
            perkSummary = "Permanent Mastery: +1 Spyglass Sweep & +6% Realm Loot Luck",
        )
    }
}

data class RiddleTreasureDef(
    val id: String,
    val title: String,
    val zoneId: BiomeId,
    val x: Int,
    val y: Int,
    val tier: Int,
    val hintLandmarkId: String,
    val riddleText: String,
    val guardianAmbush: Boolean = false,
)

val RIDDLE_TREASURE_DEFS: List<RiddleTreasureDef> = listOf(
    RiddleTreasureDef(
        "riddle_valen_meadow", "Westfield Shepherd's Lockbox", BiomeId.VALENFORD, 58, 184, 1,
        "lm_westfield",
        "Where clover fields kiss Valenford's western border, walk six paces east of the Westfield cairn.",
    ),
    RiddleTreasureDef(
        "riddle_valen_dock", "Barnaby's Tide-Stashed Jar", BiomeId.VALENFORD, 168, 263, 1,
        "lm_barnaby_brook",
        "Beside Old Barnaby's Silverwind dock, look six steps toward the rising sun beneath the reeds.",
    ),
    RiddleTreasureDef(
        "riddle_woods_shrine", "Moon-Grove Offering Stone", BiomeId.WOODS, 198, 56, 1,
        "lm_shrine",
        "Step northeast of the Ancient Grove Shrine until starlight meets mossy stone.",
    ),
    RiddleTreasureDef(
        "riddle_woods_brook", "Bridgekeeper's Mossy Satchel", BiomeId.WOODS, 183, 171, 1,
        "lm_brook_crossing",
        "Just southwest of Whispering Brook Bridge, dig where tree-roots drink the spray.",
    ),
    RiddleTreasureDef(
        "riddle_coast_tidewatch", "Lighthouse Keeper's Strongbox", BiomeId.COAST, 286, 172, 2,
        "lm_tidewatch",
        "South-west beneath the Cliffside Tidewatch lantern, where salt wind carves the chalk shelf.",
        guardianAmbush = true,
    ),
    RiddleTreasureDef(
        "riddle_coast_cove", "Corsair's High-Tide Booty", BiomeId.COAST, 54, 246, 2,
        "lm_smugglers",
        "Six paces inland from Smuggler's Cove, tucked behind the driftwood barricade.",
        guardianAmbush = true,
    ),
    RiddleTreasureDef(
        "riddle_iron_cross", "Warden's Cairn Reserves", BiomeId.IRONCRAG, 197, 184, 2,
        "lm_iron_crossroads",
        "Northeast of Ironcrag Crossroads, beneath a wind-scoured granite boulder.",
    ),
    RiddleTreasureDef(
        "riddle_iron_ridge", "Lookout's Mithril Stash", BiomeId.IRONCRAG, 330, 188, 2,
        "lm_east_ridge",
        "Six paces northwest of the Eastern Watchtower parapet, wedged between slate ridges.",
        guardianAmbush = true,
    ),
    RiddleTreasureDef(
        "riddle_caldera_tower", "Ashen Sentry's Reliquary", BiomeId.CALDERA, 118, 120, 3,
        "lm_ashen_tower",
        "Six strides southeast of the Ashen Watchtower, buried in warm obsidian ash.",
        guardianAmbush = true,
    ),
    RiddleTreasureDef(
        "riddle_caldera_forge", "Cinder-Smith's Hidden Crucible", BiomeId.CALDERA, 182, 191, 3,
        "lm_caldera",
        "Southwest of the Ashen Caldera Forge vents, cooled by basalt shade.",
        guardianAmbush = true,
    ),
    RiddleTreasureDef(
        "riddle_ruins_scriptorium", "Archivist's Cipher Chest", BiomeId.RUINS, 98, 276, 3,
        "lm_barrows",
        "Six paces northeast of the Scholar's Sealed Scriptorium, beneath cracked marble flagstones.",
        guardianAmbush = true,
    ),
    RiddleTreasureDef(
        "riddle_ruins_citadel", "Malakor's Forgotten Paychest", BiomeId.RUINS, 182, 198, 3,
        "lm_citadel",
        "Southwest of Malakor's Haunted Citadel gate, where pale banners cast shadow.",
        guardianAmbush = true,
    ),
)

data class DungeonTreasureDef(
    val id: String,
    val title: String,
    val zoneId: BiomeId,
    val interiorId: String,
    val dungeonName: String,
    val x: Int,
    val y: Int,
    val tier: Int,
    val riddleText: String,
    val guardianAmbush: Boolean = false,
)

val DUNGEON_TREASURE_DEFS: List<DungeonTreasureDef> = listOf(
    DungeonTreasureDef(
        "dgn_woods_wing", "Hollowroot Poacher's Burrow", BiomeId.WOODS, "interior_woods_warren",
        "Hollowroot Warren", 6, 17, 2,
        "Deep inside Hollowroot Warren's western puzzle chamber, concealed beneath gnarled moss.",
    ),
    DungeonTreasureDef(
        "dgn_woods_alcove", "Elderwood Starlight Cache", BiomeId.WOODS, "interior_woods_warren",
        "Hollowroot Warren", 22, 17, 2,
        "Behind the cracked eastern wall inside Hollowroot Warren's hidden alcove.",
        guardianAmbush = true,
    ),
    DungeonTreasureDef(
        "dgn_coast_wing", "Smuggler's Sunken Amphora", BiomeId.COAST, "interior_coast_cavern",
        "Sunken Sea-Cavern", 18, 18, 2,
        "In the eastern puzzle gallery of the Sunken Sea-Cavern, wedged beside brine-soaked stone.",
    ),
    DungeonTreasureDef(
        "dgn_coast_alcove", "Sea-King's Secret Coffer", BiomeId.COAST, "interior_coast_cavern",
        "Sunken Sea-Cavern", 2, 17, 3,
        "Breach the cracked western wall of Sunken Sea-Cavern to reach the hidden tide-vault.",
        guardianAmbush = true,
    ),
    DungeonTreasureDef(
        "dgn_iron_wing", "Prospector's Collapsed Satchel", BiomeId.IRONCRAG, "interior_ironcrag_mine",
        "Collapsed Mithril Mineshaft", 6, 21, 2,
        "Inside the western gallery of the Collapsed Mithril Mineshaft, beside the ancient ore carts.",
    ),
    DungeonTreasureDef(
        "dgn_iron_sanctum", "Colossus Master Ingot Vault", BiomeId.IRONCRAG, "interior_ironcrag_mine",
        "Collapsed Mithril Mineshaft", 15, 3, 3,
        "Within the Inner Sanctum north of the Colossus Arena in the Collapsed Mithril Mineshaft.",
        guardianAmbush = true,
    ),
    DungeonTreasureDef(
        "dgn_caldera_alcove", "Cinder-Mage Secret Alcove", BiomeId.CALDERA, "interior_caldera_sanctum",
        "Magma-Vein Sanctum", 2, 17, 3,
        "Shatter the cracked western masonry inside Magma-Vein Sanctum to claim the ember cache.",
        guardianAmbush = true,
    ),
    DungeonTreasureDef(
        "dgn_caldera_sanctum", "Obsidian Sovereign Coffer", BiomeId.CALDERA, "interior_caldera_sanctum",
        "Magma-Vein Sanctum", 9, 3, 3,
        "Inside the Inner Sanctum Vault at the northern heart of Magma-Vein Sanctum.",
        guardianAmbush = true,
    ),
    DungeonTreasureDef(
        "dgn_ruins_alcove", "Pale Crown Secret Ossuary", BiomeId.RUINS, "interior_ruins_catacombs",
        "Catacombs of the Pale Crown", 22, 17, 3,
        "Break through the cracked eastern tomb wall of the Catacombs of the Pale Crown.",
        guardianAmbush = true,
    ),
    DungeonTreasureDef(
        "dgn_ruins_sanctum", "Archon's Astral Reliquary", BiomeId.RUINS, "interior_ruins_catacombs",
        "Catacombs of the Pale Crown", 15, 3, 3,
        "At the northern Inner Sanctum dais of the Catacombs of the Pale Crown.",
        guardianAmbush = true,
    ),
)

data class TreasureChainStepDef(
    val title: String,
    val zoneId: BiomeId,
    val x: Int,
    val y: Int,
    val tier: Int,
    val interiorId: String? = null,
    val hintText: String,
    val guardianAmbush: Boolean = false,
)

data class TreasureChainDef(
    val chainId: String,
    val name: String,
    val minCartography: Double,
    val steps: List<TreasureChainStepDef>,
)

val TREASURE_CHAIN_DEFS: List<TreasureChainDef> = listOf(
    TreasureChainDef(
        chainId = "chain_tidecaller_meridian",
        name = "The Tidecaller's Meridian",
        minCartography = 0.0,
        steps = listOf(
            TreasureChainStepDef(
                "Meridian I: Driftwood Buoy", BiomeId.COAST, 258, 240, 1,
                hintText = "First bearing lands along Moonstone Coast's southeastern driftwood shoals.",
            ),
            TreasureChainStepDef(
                "Meridian II: Silverwind Spire", BiomeId.COAST, 134, 118, 2,
                hintText = "The half-map points north to the Silverwind Bend lookout cliff.",
                guardianAmbush = true,
            ),
            TreasureChainStepDef(
                "Meridian Finale: Sea-Cavern Trove", BiomeId.COAST, "interior_coast_cavern".let { 18 }, 18, 3,
                interiorId = "interior_coast_cavern",
                hintText = "Descend into the Sunken Sea-Cavern's eastern puzzle wing for the sealed Meridian Coffer!",
                guardianAmbush = true,
            ),
        ),
    ),
    TreasureChainDef(
        chainId = "chain_elderwood_survey",
        name = "Charter of the Silver Stag",
        minCartography = 0.0,
        steps = listOf(
            TreasureChainStepDef(
                "Silver Stag I: Mossbrook Trail", BiomeId.WOODS, 74, 210, 1,
                hintText = "Follow the ranger notch near Mossbrook Hollow in the Whispering Woods.",
            ),
            TreasureChainStepDef(
                "Silver Stag II: Elderwood Bough", BiomeId.WOODS, 266, 128, 2,
                hintText = "The second cipher directs east toward the towering Elderwood Boughs.",
            ),
            TreasureChainStepDef(
                "Silver Stag Finale: Warren Sanctum", BiomeId.WOODS, 9, 3, 3,
                interiorId = "interior_woods_warren",
                hintText = "Unlock Hollowroot Warren's Inner Sanctum to claim the Silver Stag's Sovereign Hoard!",
                guardianAmbush = true,
            ),
        ),
    ),
    TreasureChainDef(
        chainId = "chain_ironcrag_vault",
        name = "Durn's Lost Mithril Ledger",
        minCartography = 20.0,
        steps = listOf(
            TreasureChainStepDef(
                "Ledger I: Prospector's Cairn", BiomeId.IRONCRAG, 128, 214, 2,
                hintText = "Locate the rusted survey spike in southwestern Ironcrag Peaks.",
            ),
            TreasureChainStepDef(
                "Ledger II: Raider Pay-Cache", BiomeId.IRONCRAG, 246, 160, 2,
                hintText = "Intercept the bandit paymaster marker along the central Ironcrag pass.",
                guardianAmbush = true,
            ),
            TreasureChainStepDef(
                "Ledger Finale: Mithril Core Hoard", BiomeId.IRONCRAG, 15, 3, 3,
                interiorId = "interior_ironcrag_mine",
                hintText = "Break into the Inner Sanctum of the Collapsed Mithril Mineshaft for Durn's Master Coffer!",
                guardianAmbush = true,
            ),
        ),
    ),
    TreasureChainDef(
        chainId = "chain_archon_atlas",
        name = "The Pale Crown Grand Survey",
        minCartography = 35.0,
        steps = listOf(
            TreasureChainStepDef(
                "Survey I: Ashfall Obelisk", BiomeId.CALDERA, 144, 226, 2,
                hintText = "Begin at the scorched surveyor obelisk on Emberforge Caldera's ash slopes.",
            ),
            TreasureChainStepDef(
                "Survey II: Barrow Reliquary", BiomeId.RUINS, 268, 244, 3,
                hintText = "Cross into the Sunken Ruins and trace the southern barrow boundary.",
                guardianAmbush = true,
            ),
            TreasureChainStepDef(
                "Survey Finale: Archon's Crypt Vault", BiomeId.RUINS, 15, 3, 3,
                interiorId = "interior_ruins_catacombs",
                hintText = "Claim the Sovereign Trove inside the Inner Sanctum of the Catacombs of the Pale Crown!",
                guardianAmbush = true,
            ),
        ),
    ),
)

// --- CARTOGRAPHER GEAR, EXPLORER RELICS & SURVEY ITEMS ---

val CARTOGRAPHY_ITEM_TEMPLATES: Map<String, GameItem> = mapOf(
    "riddle_treasure_scroll" to GameItem(
        id = "tpl_riddle_treasure_scroll", templateId = "riddle_treasure_scroll", name = "Encrypted Riddle Scroll",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 38,
        description = "Use to decode a cryptic landmark riddle hunt. Solve near the landmark or reveal exact X with Survey Spyglass!",
    ),
    "expedition_chain_ledger" to GameItem(
        id = "tpl_expedition_chain_ledger", templateId = "expedition_chain_ledger", name = "Guild Expedition Ledger",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 65,
        description = "Use to begin a 3-stage multi-biome Treasure Chain culminating in a guarded Dungeon Vault Trove!",
    ),
    "dungeon_vault_chart" to GameItem(
        id = "tpl_dungeon_vault_chart", templateId = "dungeon_vault_chart", name = "Sealed Dungeon Vault Chart",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 52,
        description = "Use to chart a secret buried reliquary inside an outer-realm puzzle dungeon, visible on the Live Dungeon Map!",
    ),
    "guild_survey_chart" to GameItem(
        id = "tpl_guild_survey_chart", templateId = "guild_survey_chart", name = "Cartographer's Survey Chart",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 30,
        description = "Use to perform an instant wide Survey sweep, clear Spyglass cooldown, and reveal all active riddle spots in this zone.",
    ),
    "carto_brass_compass" to GameItem(
        id = "tpl_carto_brass_compass", templateId = "carto_brass_compass", name = "Wayfarer's Brass Compass",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.NECKLACE, stackable = false, quantity = 1, baseValue = 220,
        visuals = ItemVisuals(ItemArchetype.PENDANT, MaterialId.COPPER, VisualStyle.RUNED, TrimStyle.GOLD, "#b88b28"),
        quality = QualityTier.MASTERWORK, isSuperior = true,
        armor = 4, magicBonus = 6, critBonus = 0.08, speedMod = 1.05, durability = 160, maxDurability = 160,
        description = "Explorer Relic (+5% Speed, +8% Crit). Grants +4 Spyglass Sweep Radius & +12% Treasure Loot Luck while worn.",
    ),
    "carto_aether_spyglass" to GameItem(
        id = "tpl_carto_aether_spyglass", templateId = "carto_aether_spyglass", name = "Surveyor's Aether-Spyglass",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.OFFHAND, stackable = false, quantity = 1, baseValue = 260,
        visuals = ItemVisuals(ItemArchetype.TACKLE_CHARM, MaterialId.MITHRIL, VisualStyle.RUNED, TrimStyle.AZURE, "#28456c"),
        quality = QualityTier.MASTERWORK, isSuperior = true,
        armor = 6, magicBonus = 8, critBonus = 0.06, speedMod = 1.03, durability = 165, maxDurability = 165,
        description = "Explorer Offhand Artifact. Cuts Survey Spyglass cooldown by 35% & automatically reveals nearby secret alcoves.",
    ),
    "carto_chart_coat" to GameItem(
        id = "tpl_carto_chart_coat", templateId = "carto_chart_coat", name = "Trailblazer's Chart-Coat",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.CHEST, stackable = false, quantity = 1, baseValue = 290,
        visuals = ItemVisuals(ItemArchetype.JERKIN, MaterialId.LEATHER, VisualStyle.RUNED, TrimStyle.GOLD, "#2d5c3b"),
        quality = QualityTier.MASTERWORK, isSuperior = true,
        armor = 15, magicBonus = 6, critBonus = 0.05, speedMod = 1.06, durability = 175, maxDurability = 175,
        description = "Weather-proof Cartographer coat (+6% Move Speed, Climate Insulation & +2 Map Reveal Radius).",
    ),
    "carto_winged_boots" to GameItem(
        id = "tpl_carto_winged_boots", templateId = "carto_winged_boots", name = "Pathfinder's Winged Greaves",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.LEGS, stackable = false, quantity = 1, baseValue = 240,
        visuals = ItemVisuals(ItemArchetype.LEATHER_GREAVES, MaterialId.MITHRIL, VisualStyle.CLASSIC, TrimStyle.GOLD, "#28456c"),
        quality = QualityTier.MASTERWORK, isSuperior = true,
        armor = 11, critBonus = 0.05, speedMod = 1.08, durability = 165, maxDurability = 165,
        description = "Light mithril-buckled expedition greaves built for tireless cross-realm marches (+8% Move Speed).",
    ),
    "carto_horizon_cloak" to GameItem(
        id = "tpl_carto_horizon_cloak", templateId = "carto_horizon_cloak", name = "Horizon Master's Cloak",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.CLOAK, stackable = false, quantity = 1, baseValue = 250,
        visuals = ItemVisuals(ItemArchetype.CLOAK, MaterialId.LEATHER, VisualStyle.RUNED, TrimStyle.AZURE, "#28456c"),
        quality = QualityTier.MASTERWORK, isSuperior = true,
        armor = 9, magicBonus = 6, speedMod = 1.06, durability = 165, maxDurability = 165,
        description = "Star-charted explorer mantle shielding against storms and frost (+6% Speed & +3 Overworld Sight).",
    ),
    "carto_relic_signet" to GameItem(
        id = "tpl_carto_relic_signet", templateId = "carto_relic_signet", name = "Relic-Seeker's Signet",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.RING, stackable = false, quantity = 1, baseValue = 275,
        visuals = ItemVisuals(ItemArchetype.GEM_RING, MaterialId.MITHRIL, VisualStyle.RUNED, TrimStyle.GOLD, "#7c3aed"),
        quality = QualityTier.MASTERWORK, isSuperior = true,
        damage = 4, armor = 4, critBonus = 0.07, magicBonus = 6, durability = 160, maxDurability = 160,
        description = "Signet of the Guild Cartographers. Sharpens treasure instincts (+15% Gold & Gem Cache Odds).",
    ),
    "relic_meridian_astrolabe" to GameItem(
        id = "tpl_relic_meridian_astrolabe", templateId = "relic_meridian_astrolabe", name = "Ancient Meridian Astrolabe",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.BRACELET, stackable = false, quantity = 1, baseValue = 320,
        visuals = ItemVisuals(ItemArchetype.RUNED_BANGLE, MaterialId.MITHRIL, VisualStyle.RUNED, TrimStyle.GOLD, "#b88b28"),
        quality = QualityTier.LEGENDARY, isSuperior = true,
        damage = 3, armor = 5, magicBonus = 9, critBonus = 0.06, durability = 170, maxDurability = 170,
        description = "Sunken-era brass astrolabe strapped to the wrist (+9 Magery, +6% Crit & +20% Cartography XP).",
    ),
    "relic_sunken_sextant" to GameItem(
        id = "tpl_relic_sunken_sextant", templateId = "relic_sunken_sextant", name = "Gilded Tide-Sextant",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.NECKLACE, stackable = false, quantity = 1, baseValue = 310,
        visuals = ItemVisuals(ItemArchetype.AMULET, MaterialId.MITHRIL, VisualStyle.CRESCENT, TrimStyle.AZURE, "#28456c"),
        quality = QualityTier.LEGENDARY, isSuperior = true,
        armor = 6, magicBonus = 7, critBonus = 0.07, speedMod = 1.04, durability = 170, maxDurability = 170,
        description = "Forged for deep-sea navigators. Raises Fishing rare luck, Treasure yield & Move Speed.",
    ),
    "relic_chronicle_lodestone" to GameItem(
        id = "tpl_relic_chronicle_lodestone", templateId = "relic_chronicle_lodestone", name = "Archon's Chronicle Lodestone",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.RING, stackable = false, quantity = 1, baseValue = 360,
        visuals = ItemVisuals(ItemArchetype.SIGNET_RING, MaterialId.OBSIDIAN, VisualStyle.RUNED, TrimStyle.GOLD, "#2e2c36"),
        quality = QualityTier.LEGENDARY, isSuperior = true,
        damage = 5, armor = 5, magicBonus = 10, critBonus = 0.08, durability = 180, maxDurability = 180,
        description = "Magnetic obsidian-gold artifact humming near buried vaults (+5 DMG/ARM, +10 Magic, +8% Crit).",
    ),
)

val CARTOGRAPHY_ITEM_WEIGHTS: Map<String, Double> = mapOf(
    "riddle_treasure_scroll" to 0.15,
    "expedition_chain_ledger" to 0.25,
    "dungeon_vault_chart" to 0.2,
    "guild_survey_chart" to 0.15,
    "carto_brass_compass" to 0.6,
    "carto_aether_spyglass" to 1.4,
    "carto_chart_coat" to 4.5,
    "carto_winged_boots" to 3.2,
    "carto_horizon_cloak" to 2.2,
    "carto_relic_signet" to 0.2,
    "relic_meridian_astrolabe" to 0.7,
    "relic_sunken_sextant" to 0.6,
    "relic_chronicle_lodestone" to 0.25,
)

val CARTOGRAPHY_FIELD_CRAFT_RECIPES: List<FieldCraftRecipeDef> = listOf(
    FieldCraftRecipeDef(
        "craft_guild_survey_chart", "Cartographer's Survey Chart", "Cartography", "guild_survey_chart", 2, SkillId.CARTOGRAPHY, 0.0, 0.75,
        listOf(Triple("oak_timber", "Oak Timber", 1), Triple("arcane_herb", "Moonleaf Herb", 1)),
        "Draft 2 field survey charts: use to trigger a wide Spyglass pulse & reveal riddle coordinates in the zone.",
    ),
    FieldCraftRecipeDef(
        "craft_riddle_scroll_draft", "Bind Encrypted Riddle Scroll", "Cartography", "riddle_treasure_scroll", 1, SkillId.CARTOGRAPHY, 12.0, 0.9,
        listOf(Triple("treasure_map", "Chartered Treasure Map", 1), Triple("fey_dust", "Luminous Fey-Pollen", 1)),
        "Cross-reference a spare map with luminous ink to uncover a high-yield Landmark Riddle hunt.",
    ),
    FieldCraftRecipeDef(
        "craft_dungeon_chart_draft", "Draft Dungeon Vault Chart", "Cartography", "dungeon_vault_chart", 1, SkillId.CARTOGRAPHY, 22.0, 1.1,
        listOf(Triple("treasure_map", "Chartered Treasure Map", 1), Triple("coal", "Forge Coal", 2), Triple("iron_ingot", "Iron Ingot", 1)),
        "Triangulate subterranean bearings to pinpoint a sealed treasure cache inside an outer-realm dungeon.",
    ),
    FieldCraftRecipeDef(
        "craft_carto_compass", "Wayfarer's Brass Compass", "Explorer Gear", "carto_brass_compass", 1, SkillId.CARTOGRAPHY, 18.0, 1.5,
        listOf(Triple("copper_ingot", "Copper Ingot", 2), Triple("gem_jade", "Forest Jade", 1), Triple("blank_runestone", "Carved Runestone", 1)),
        "Unlocked via Valenford 50% Milestone or Cartography 18. Craft the Explorer Compass Necklace (+4 Spyglass Radius).",
    ),
    FieldCraftRecipeDef(
        "craft_carto_cloak", "Horizon Master's Cloak", "Explorer Gear", "carto_horizon_cloak", 1, SkillId.CARTOGRAPHY, 25.0, 1.7,
        listOf(Triple("cured_hide", "Cured Hide", 4), Triple("fey_dust", "Luminous Fey-Pollen", 1), Triple("gem_jade", "Forest Jade", 1)),
        "Tailor the Horizon Master's Cloak (+6% Speed, Climate Shield, +3 Sight Radius).",
    ),
    FieldCraftRecipeDef(
        "craft_carto_spyglass", "Surveyor's Aether-Spyglass", "Explorer Gear", "carto_aether_spyglass", 1, SkillId.CARTOGRAPHY, 30.0, 2.0,
        listOf(Triple("mithril_ingot", "Mithril Ingot", 1), Triple("copper_ingot", "Copper Ingot", 2), Triple("gem_sapphire", "Star Sapphire", 1)),
        "Telescope offhand (-35% Spyglass Cooldown & secret detection). Boosted by Moonstone Coast milestone!",
    ),
    FieldCraftRecipeDef(
        "craft_carto_boots", "Pathfinder's Winged Greaves", "Explorer Gear", "carto_winged_boots", 1, SkillId.CARTOGRAPHY, 32.0, 1.9,
        listOf(Triple("mithril_ingot", "Mithril Ingot", 2), Triple("cured_hide", "Cured Hide", 3), Triple("amber_resin", "Golden Amber Resin", 1)),
        "Forge agile mithril expedition greaves (+11 Armor, +8% Move Speed, +5% Crit).",
    ),
    FieldCraftRecipeDef(
        "craft_carto_coat", "Trailblazer's Chart-Coat", "Explorer Gear", "carto_chart_coat", 1, SkillId.CARTOGRAPHY, 38.0, 2.1,
        listOf(Triple("cured_hide", "Cured Hide", 5), Triple("gem_sunstone", "Caldera Sunstone", 1), Triple("steel_ingot", "Steel Ingot", 1)),
        "Craft the armored explorer coat (+15 Armor, +6% Move Speed & Climate Shield).",
    ),
    FieldCraftRecipeDef(
        "craft_carto_signet", "Relic-Seeker's Signet", "Explorer Gear", "carto_relic_signet", 1, SkillId.CARTOGRAPHY, 45.0, 2.4,
        listOf(Triple("mithril_ingot", "Mithril Ingot", 1), Triple("gem_opal", "Arcane Fire Opal", 1), Triple("obsidian_shard", "Obsidian Shard", 1)),
        "Socket an Arcane Fire Opal into the Guild Cartographer signet (+15% Gold & Gem Cache Odds).",
    ),
)

/**
 * Counts equipped Cartographer gear & claimed 100% realm masteries to boost exploration mechanics.
 */
data class CartographyGearBonuses(
    val revealRadiusBonus: Int = 0,
    val spyglassRadiusBonus: Int = 0,
    val spyglassCooldownMult: Double = 1.0,
    val treasureGoldMult: Double = 1.0,
    val treasureGemBonusChance: Double = 0.0,
    val cartoXpMult: Double = 1.0,
    val autoSecretSense: Boolean = false,
)

fun getCartographyGearBonuses(player: PlayerState, zoneId: BiomeId): CartographyGearBonuses {
    var revealBonus = 0
    var spyBonus = 0
    var spyCdMult = 1.0
    var goldMult = 1.0
    var gemBonus = 0.0
    var xpMult = 1.0
    var autoSecret = false

    val equippedIds = player.equipment.values.map { it.templateId }.toSet()
    if ("carto_brass_compass" in equippedIds) {
        spyBonus += 4
        gemBonus += 0.12
    }
    if ("carto_aether_spyglass" in equippedIds) {
        spyCdMult *= 0.65
        spyBonus += 3
        autoSecret = true
    }
    if ("carto_chart_coat" in equippedIds) {
        revealBonus += 2
    }
    if ("carto_horizon_cloak" in equippedIds) {
        revealBonus += 3
    }
    if ("carto_relic_signet" in equippedIds) {
        goldMult += 0.15
        gemBonus += 0.14
    }
    if ("relic_meridian_astrolabe" in equippedIds) {
        xpMult += 0.20
    }
    if ("relic_sunken_sextant" in equippedIds) {
        goldMult += 0.12
        gemBonus += 0.10
    }
    if ("relic_chronicle_lodestone" in equippedIds) {
        spyBonus += 3
        gemBonus += 0.12
    }

    if (milestoneKey(zoneId, 25) in player.claimedRealmMilestones) revealBonus += 2
    if (milestoneKey(zoneId, 80) in player.claimedRealmMilestones) {
        goldMult += 0.15
        gemBonus += 0.10
    }
    if (milestoneKey(zoneId, 100) in player.claimedRealmMilestones) {
        spyBonus += 2
        gemBonus += 0.08
    }

    return CartographyGearBonuses(
        revealRadiusBonus = revealBonus,
        spyglassRadiusBonus = spyBonus,
        spyglassCooldownMult = spyCdMult,
        treasureGoldMult = goldMult,
        treasureGemBonusChance = gemBonus,
        cartoXpMult = xpMult,
        autoSecretSense = autoSecret,
    )
}

fun rollExpandedTreasureLoot(
    tier: Int,
    zoneId: BiomeId,
    player: PlayerState,
    isDungeonOrChainFinale: Boolean = false,
): TreasureDigLoot {
    val cartoLv = player.skills[SkillId.CARTOGRAPHY] ?: 0.0
    val gearBonuses = getCartographyGearBonuses(player, zoneId)
    val baseGold = when (tier) {
        3 -> if (isDungeonOrChainFinale) 195 else 145
        2 -> if (isDungeonOrChainFinale) 120 else 85
        else -> 48
    }
    val rawGold = baseGold + Random.nextInt(max(1, tier * 42)) + (cartoLv * 0.95).roundToInt()
    val gold = (rawGold * gearBonuses.treasureGoldMult).roundToInt()

    val items = mutableListOf<GameItem>()
    val supplyPool = when (tier) {
        3 -> listOf("mithril_ingot", "obsidian_shard", "wyvern_scale", "ectoplasm", "blank_runestone", "waystone_charge", "elixir_archmage_surge")
        2 -> listOf("iron_ingot", "steel_ingot", "fey_dust", "spider_venom", "blank_runestone", "waystone_charge", "tonic_prospector_fortune")
        else -> listOf("copper_ingot", "yew_timber", "arcane_herb", "waystone_charge", "guild_survey_chart", "healing_potion")
    }
    val pickA = supplyPool.random()
    val pickB = supplyPool.random()
    items += createItemFromTemplate(pickA, if (tier == 3) 2 else 1)
    if (pickB != pickA) items += createItemFromTemplate(pickB, 1)

    // Guaranteed / boosted gem cache drop
    val gemChance = (0.45 + tier * 0.18 + gearBonuses.treasureGemBonusChance).coerceAtMost(0.98)
    if (isDungeonOrChainFinale || Random.nextDouble() < gemChance) {
        val gemPool = when (tier) {
            3 -> listOf("gem_opal", "gem_amethyst", "gem_sunstone", "gem_sapphire", "dewdrop_pearl")
            2 -> listOf("gem_sapphire", "gem_ruby", "gem_garnet", "gem_jade", "amber_resin")
            else -> listOf("gem_jade", "gem_garnet", "amber_resin")
        }
        items += createItemFromTemplate(gemPool.random(), 1)
    }

    // Rare follow-up map / riddle / dungeon chart / expedition ledger
    val chartRoll = Random.nextDouble()
    when {
        chartRoll < 0.08 + cartoLv * 0.0012 -> items += createItemFromTemplate("expedition_chain_ledger", 1)
        chartRoll < 0.18 + cartoLv * 0.0018 -> items += createItemFromTemplate("dungeon_vault_chart", 1)
        chartRoll < 0.28 + cartoLv * 0.0020 -> items += createItemFromTemplate("riddle_treasure_scroll", 1)
    }

    // Lost Spell Scroll odds in Tier 2/3 & Dungeon caches
    if (tier >= 2 || isDungeonOrChainFinale) {
        val scrollChance = if (isDungeonOrChainFinale) 0.45 else 0.18 + tier * 0.06
        rollLostSpellScrollDrop(zoneId, tier, player.knownSpells, scrollChance)?.let { items += it }
    }

    // Rare Explorer Artifact or Cartographer Gear drop on Tier 2+/Finale
    val explorerChance = when {
        isDungeonOrChainFinale -> 0.42
        tier >= 3 -> 0.24
        tier == 2 -> 0.10
        else -> 0.03
    } + gearBonuses.treasureGemBonusChance * 0.35
    if (Random.nextDouble() < explorerChance) {
        val artifactPool = if (tier >= 3 || isDungeonOrChainFinale) {
            listOf(
                "relic_meridian_astrolabe", "relic_sunken_sextant", "relic_chronicle_lodestone",
                "carto_aether_spyglass", "carto_chart_coat", "carto_relic_signet",
            )
        } else {
            listOf("carto_brass_compass", "carto_winged_boots", "carto_horizon_cloak")
        }
        val ownedTids = (player.equipment.values + player.inventory + player.bankItems).map { it.templateId }.toSet()
        val unowned = artifactPool.filter { it !in ownedTids }
        val chosenArtifact = (if (unowned.isNotEmpty()) unowned else artifactPool).random()
        items += createItemFromTemplate(chosenArtifact, 1)
    } else {
        // Rolled equipment relic scaled to biome & Cartography mastery
        val matPool = when {
            tier == 3 || zoneId == BiomeId.CALDERA || zoneId == BiomeId.RUINS ->
                if (cartoLv >= 50.0) listOf(MaterialId.MITHRIL, MaterialId.OBSIDIAN, MaterialId.STEEL)
                else listOf(MaterialId.STEEL, MaterialId.MITHRIL)
            tier == 2 || zoneId == BiomeId.IRONCRAG -> listOf(MaterialId.IRON, MaterialId.STEEL, MaterialId.YEW)
            else -> listOf(MaterialId.COPPER, MaterialId.IRON, MaterialId.LEATHER, MaterialId.OAK)
        }
        val candidateBps = FORGE_BLUEPRINTS.filter { bp -> bp.allowedMaterials.any { it in matPool } }
        if (candidateBps.isNotEmpty()) {
            val bp = candidateBps.random()
            val matId = bp.allowedMaterials.filter { it in matPool }.random()
            val style = listOf(VisualStyle.CLASSIC, VisualStyle.SERRATED, VisualStyle.CRESCENT, VisualStyle.RUNED).random()
            val trim = listOf(TrimStyle.BRASS, TrimStyle.GOLD, TrimStyle.CRIMSON, TrimStyle.AZURE).random()
            val effSkill = min(100.0, tier * 24.0 + (cartoLv * 0.65).roundToInt())
            val relic = rollCraftedEquipment(
                bp, matId, style, trim,
                when (tier) { 3 -> "#7c3aed"; 2 -> "#c89b3c"; else -> "#28456c" },
                effSkill, "Sunken Treasury",
            ).item
            relic.description = "Unearthed buried treasure (${zoneId.wire.replaceFirstChar { it.uppercase() }}). ${relic.description}"
            items += relic
        }
    }

    return TreasureDigLoot(gold, items)
}
