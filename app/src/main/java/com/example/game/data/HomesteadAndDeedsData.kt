package com.example.game.data

import com.example.game.engine.GameWorldSession
import com.example.game.model.*
import kotlin.math.min

const val HOMESTEAD_DEED_TEMPLATE_ID = "homestead_deed"
const val HOMESTEAD_DEED_MIN_GOLD_PRICE = 100_000
const val HOMESTEAD_DEED_BASE_CHARTER_GOLD = 120_000
const val HOMESTEAD_RELOCATION_GOLD_FEE = 25_000
const val HOMESTEAD_PLOT_RADIUS = 4 // 9x9 ground plot footprint (81 clear natural ground tiles)
const val HOMESTEAD_LANDMARK_EXCLUSION_RADIUS = 14.0

data class SettlementExclusionZone(
    val biome: BiomeId,
    val name: String,
    val x: Double,
    val y: Double,
    val radius: Double,
)

val FORMAL_SETTLEMENT_EXCLUSIONS: List<SettlementExclusionZone> = listOf(
    SettlementExclusionZone(BiomeId.VALENFORD, "Valenford Settlement", 190.0, 196.0, 52.0),
    SettlementExclusionZone(BiomeId.VALENFORD, "Silverwind Brookside", 162.0, 258.0, 18.0),
    SettlementExclusionZone(BiomeId.WOODS, "Timberwatch Outpost", 296.0, 108.0, 30.0),
    SettlementExclusionZone(BiomeId.WOODS, "Trapper's Glade Camp", 186.0, 174.0, 20.0),
    SettlementExclusionZone(BiomeId.IRONCRAG, "Ironcrag Garrison Watchtower", 336.0, 194.0, 30.0),
    SettlementExclusionZone(BiomeId.IRONCRAG, "Highland Prospector Camp", 194.0, 183.0, 20.0),
    SettlementExclusionZone(BiomeId.COAST, "Sunlit Harbor Settlement", 183.0, 264.0, 32.0),
    SettlementExclusionZone(BiomeId.CALDERA, "Caldera Frontier Outpost", 190.0, 180.0, 30.0),
    SettlementExclusionZone(BiomeId.RUINS, "Pale Ruins Scriptorium Outpost", 92.0, 280.0, 30.0),
)

val HOMESTEAD_ITEM_TEMPLATES: Map<String, GameItem> = mapOf(
    HOMESTEAD_DEED_TEMPLATE_ID to GameItem(
        id = "tpl_homestead_deed",
        templateId = HOMESTEAD_DEED_TEMPLATE_ID,
        name = "Homestead Land Deed",
        category = ItemCategory.CONSUMABLE,
        stackable = false,
        quantity = 1,
        baseValue = 2_400,
        quality = QualityTier.MASTERWORK,
        isSuperior = true,
        description = "Sealed Realm Charter granting ownership of a 9x9 wilderness plot in any of the Six Realms (outside formal settlement zones). Use from Pack outdoors to survey and claim your homestead, or to relocate an existing estate.",
    ),
)

val HOMESTEAD_ITEM_WEIGHTS: Map<String, Double> = mapOf(
    HOMESTEAD_DEED_TEMPLATE_ID to 0.4,
)

val HOMESTEAD_FIELD_CRAFT_RECIPES: List<FieldCraftRecipeDef> = listOf(
    FieldCraftRecipeDef(
        id = "craft_homestead_deed",
        name = "Homestead Land Deed",
        categoryLabel = "Homestead",
        outputId = HOMESTEAD_DEED_TEMPLATE_ID,
        outputQty = 1,
        skillUsed = SkillId.TINKERING,
        minSkill = 25.0,
        xpGain = 3.5,
        inputs = listOf(
            Triple("oak_timber", "Oak Timber", 80),
            Triple("yew_timber", "Yew Heartwood", 45),
            Triple("iron_ingot", "Iron Ingot", 60),
            Triple("steel_ingot", "Tempered Steel Ingot", 35),
            Triple("cured_hide", "Cured Hide", 45),
            Triple("coal", "Forge Coal", 30),
            Triple("gem_jade", "Jade Gem", 8),
        ),
        description = "Draft and seal a private Homestead Land Deed from a vast reserve of refined mid-tier timber, steel, hides, and jade. Use outdoors in any biome to claim a 9x9 plot.",
    ),
)

data class HomesteadColorSwatch(
    val hex: String,
    val label: String,
)

val HOMESTEAD_COLOR_SWATCHES: List<HomesteadColorSwatch> = listOf(
    HomesteadColorSwatch("#b45309", "Harvest Amber"),
    HomesteadColorSwatch("#1e4d38", "Sylvan Moss"),
    HomesteadColorSwatch("#1d4ed8", "Tidewater Cobalt"),
    HomesteadColorSwatch("#991b1b", "Crimson Banner"),
    HomesteadColorSwatch("#d6c5a3", "Natural Linen"),
    HomesteadColorSwatch("#581c87", "Astral Plum"),
    HomesteadColorSwatch("#475569", "Highland Slate"),
    HomesteadColorSwatch("#78350f", "Roasted Oak"),
)

data class HomesteadTierUpgradeCost(
    val targetTier: Int,
    val title: String,
    val subtitle: String,
    val goldCost: Int,
    val craftMaterials: List<ItemQuantity>,
    val requiredSkill: SkillId,
    val minSkill: Double,
    val summary: String,
)

val HOMESTEAD_TIER_COSTS: Map<Int, HomesteadTierUpgradeCost> = mapOf(
    1 to HomesteadTierUpgradeCost(
        targetTier = 1,
        title = "Claim Wayfarer Camp",
        subtitle = "Tier 1 · Claimed via Homestead Land Deed",
        goldCost = HOMESTEAD_DEED_MIN_GOLD_PRICE,
        craftMaterials = listOf(
            ItemQuantity("oak_timber", 80),
            ItemQuantity("yew_timber", 45),
            ItemQuantity("iron_ingot", 60),
            ItemQuantity("steel_ingot", 35),
            ItemQuantity("cured_hide", 45),
            ItemQuantity("coal", 30),
            ItemQuantity("gem_jade", 8),
        ),
        requiredSkill = SkillId.TINKERING,
        minSkill = 25.0,
        summary = "Acquire a Homestead Land Deed (100,000g+ from Mayor Aldric or crafted via Field Craft) and use it outdoors in any biome to stake a permanent 9x9 plot.",
    ),
    2 to HomesteadTierUpgradeCost(
        targetTier = 2,
        title = "Build Timber Cottage",
        subtitle = "Tier 2 · Full Walk-In Interior",
        goldCost = 240,
        craftMaterials = listOf(
            ItemQuantity("oak_timber", 14),
            ItemQuantity("iron_ingot", 8),
            ItemQuantity("cured_hide", 6),
            ItemQuantity("coal", 4),
        ),
        requiredSkill = SkillId.LUMBERJACKING,
        minSkill = 15.0,
        summary = "Raises a full timber cottage with customizable stone/wood material, colors, and up to 4 craft wings.",
    ),
    3 to HomesteadTierUpgradeCost(
        targetTier = 3,
        title = "Expand to Grand Manor",
        subtitle = "Tier 3 · Master Estate & Garden",
        goldCost = 580,
        craftMaterials = listOf(
            ItemQuantity("yew_timber", 12),
            ItemQuantity("steel_ingot", 10),
            ItemQuantity("mithril_ingot", 6),
            ItemQuantity("gem_jade", 4),
        ),
        requiredSkill = SkillId.BLACKSMITHING,
        minSkill = 30.0,
        summary = "Unlocks Ashlar & Mithril-Obsidian manor materials, the Tamed Beast Paddock, and +20% Homestead Mastery XP.",
    ),
)

val CAMP_DECOR_OPTIONS: List<CampDecorOptionDef> = listOf(
    CampDecorOptionDef(
        id = "lantern",
        label = "Brass Hearth Lantern",
        minTier = 1,
        goldCost = 18,
        craftLabel = "1x Copper Ingot, 1x Lantern Oil",
        craftItems = listOf(ItemQuantity("copper_ingot", 1), ItemQuantity("lantern_oil", 1)),
        description = "Casts warm amber light beside your camp tent or front porch at night.",
    ),
    CampDecorOptionDef(
        id = "planter",
        label = "Moonleaf Planter Box",
        minTier = 1,
        goldCost = 22,
        craftLabel = "3x Oak Timber, 2x Moonleaf",
        craftItems = listOf(ItemQuantity("oak_timber", 3), ItemQuantity("arcane_herb", 2)),
        description = "Freshly tended timber planter filled with fragrant Valenford herbs.",
    ),
    CampDecorOptionDef(
        id = "bench",
        label = "Carved Timber Bench",
        minTier = 1,
        goldCost = 20,
        craftLabel = "4x Oak Timber, 2x Cured Hide",
        craftItems = listOf(ItemQuantity("oak_timber", 4), ItemQuantity("cured_hide", 2)),
        description = "Sturdy oak resting bench beside the firepit for evening calm.",
    ),
    CampDecorOptionDef(
        id = "barrels",
        label = "Provision Casks & Crate",
        minTier = 1,
        goldCost = 24,
        craftLabel = "4x Oak Timber, 1x Iron Ingot",
        craftItems = listOf(ItemQuantity("oak_timber", 4), ItemQuantity("iron_ingot", 1)),
        description = "Banded storage casks stocked neatly along your plot edge.",
    ),
    CampDecorOptionDef(
        id = "banner",
        label = "Heraldic Yard Pennant",
        minTier = 1,
        goldCost = 30,
        craftLabel = "2x Cured Hide, 1x Copper Ingot, 1x Fey Dust",
        craftItems = listOf(ItemQuantity("cured_hide", 2), ItemQuantity("copper_ingot", 1), ItemQuantity("fey_dust", 1)),
        description = "Flies your chosen accent color above your camp or manor yard.",
    ),
)

val HOMESTEAD_UPGRADE_DEFS: List<HomesteadUpgradeDef> = listOf(
    HomesteadUpgradeDef(
        wing = HomesteadWing.HEARTH,
        goldCost = 90,
        craftMaterials = listOf(ItemQuantity("oak_timber", 6), ItemQuantity("iron_ingot", 4), ItemQuantity("coal", 2)),
        craftSkill = SkillId.COOKING,
        minSkill = 12.0,
        description = "Installs a full Cooking Hearth and plush Feather Bed (+15% Cooking XP & Hearth Feast rest).",
    ),
    HomesteadUpgradeDef(
        wing = HomesteadWing.ALCHEMY,
        goldCost = 110,
        craftMaterials = listOf(ItemQuantity("oak_timber", 6), ItemQuantity("arcane_herb", 4), ItemQuantity("fey_dust", 2)),
        craftSkill = SkillId.ALCHEMY,
        minSkill = 15.0,
        description = "Builds a Private Alchemist Table & Fresh Spring Basin indoors (+20% reagent conservation).",
    ),
    HomesteadUpgradeDef(
        wing = HomesteadWing.FORGE,
        goldCost = 125,
        craftMaterials = listOf(ItemQuantity("iron_ingot", 6), ItemQuantity("coal", 4), ItemQuantity("oak_timber", 4)),
        craftSkill = SkillId.BLACKSMITHING,
        minSkill = 18.0,
        description = "Adds a Private Master Anvil and Tailor's Crafting Bench inside your home.",
    ),
    HomesteadUpgradeDef(
        wing = HomesteadWing.TROPHY_VAULT,
        goldCost = 140,
        craftMaterials = listOf(ItemQuantity("yew_timber", 8), ItemQuantity("steel_ingot", 4), ItemQuantity("gem_garnet", 2)),
        craftSkill = SkillId.TINKERING,
        minSkill = 20.0,
        description = "Links a Private Bank Vault Chest and Boss Trophy Rack granting passive hero bonuses.",
    ),
    HomesteadUpgradeDef(
        wing = HomesteadWing.COMPANION_GARDEN,
        goldCost = 160,
        craftMaterials = listOf(ItemQuantity("yew_timber", 8), ItemQuantity("cured_hide", 4), ItemQuantity("taming_treat", 4)),
        craftSkill = SkillId.TAMING,
        minSkill = 20.0,
        description = "Adds an Arcane Scholar Desk and Companion Sanctuary healing tamed beasts on homestead rest.",
    ),
)

val HOMESTEAD_TROPHY_DEFS: List<HomesteadTrophyDef> = listOf(
    HomesteadTrophyDef("trophy_elderwood_antler", "Elderroot Alpha Antler", "Whispering Woods", "+6 Max HP · +1 Damage", "#4ade80"),
    HomesteadTrophyDef("trophy_abyssal_tidescale", "Abyssal Tide-Drake Crest", "Sunlit Coast", "+6 Max MP · +2 Armor", "#38bdf8"),
    HomesteadTrophyDef("trophy_ironcrag_core", "Mithril Colossus Core", "Ironcrag Mountains", "+10 Max HP · +3 Armor", "#94a3b8"),
    HomesteadTrophyDef("trophy_cinderheart_gland", "Scorchwing Cinderheart", "Caldera Wastes", "+3% Crit · +2 Damage", "#f97316"),
    HomesteadTrophyDef("trophy_palecrown_shard", "Pale Crown Obsidian Shard", "Haunted Ruins", "+10 Max MP · +3 Damage", "#c084fc"),
)

fun isHomesteadTrophyOwned(player: PlayerState, trophyTemplateId: String): Boolean =
    player.inventory.any { it.templateId == trophyTemplateId } ||
        player.bankItems.any { it.templateId == trophyTemplateId }

val HEROIC_DEEDS: List<HeroicDeedDef> = listOf(
    // Combat & Trials (6)
    HeroicDeedDef("deed_first_blood", "Valenford Defender", HeroicDeedCategory.COMBAT_TRIALS, "Defeat 25 hostile foes across the Six Realms.", 25, 65, 25, 8, "+6 Max HP", "#ef4444"),
    HeroicDeedDef("deed_veteran_slayer", "Scourge of Monsters", HeroicDeedCategory.COMBAT_TRIALS, "Defeat 150 foes in battle.", 150, 180, 75, 16, "+12 Max HP & +3% Damage", "#f97316"),
    HeroicDeedDef("deed_elite_hunter", "Apex Quarry Hunter", HeroicDeedCategory.COMBAT_TRIALS, "Track down and slay 3 named Elite Quarries.", 3, 210, 90, 20, "+3% Damage", "#fb923c"),
    HeroicDeedDef("deed_awakened_bane", "Awakened Slayer", HeroicDeedCategory.COMBAT_TRIALS, "Vanquish 1 Awakened Elite from the Guild Bounty Board.", 1, 240, 100, 22, "+4 Armor", "#f43f5e"),
    HeroicDeedDef("deed_arena_gladiator", "Proving Grounds Victor", HeroicDeedCategory.COMBAT_TRIALS, "Win the Gladiator (Tier 2+) Arena Trials at the East Gate.", 2, 220, 95, 18, "+10 Max Stamina & +2% Damage", "#fbbf24"),
    HeroicDeedDef("deed_rift_conqueror", "Astral Rift Conqueror", HeroicDeedCategory.COMBAT_TRIALS, "Clear 3 Mythic Astral Rift boss trials.", 3, 320, 150, 25, "+14 Max HP & +4% Damage", "#c084fc"),
    // Exploration & Lore (6)
    HeroicDeedDef("deed_realms_walker", "Six Realms Wanderer", HeroicDeedCategory.EXPLORATION_LORE, "Step foot into all 6 realms of the valley.", 6, 120, 55, 12, "+10 Max Stamina", "#34d399"),
    HeroicDeedDef("deed_waystone_network", "Waystone Keeper", HeroicDeedCategory.EXPLORATION_LORE, "Attune 5 ancient Waystone Shrines.", 5, 150, 65, 14, "+10 Max MP", "#38bdf8"),
    HeroicDeedDef("deed_scholar_books", "Archivist of Valenford", HeroicDeedCategory.EXPLORATION_LORE, "Read 8 town ledgers, chronicles, and field volumes.", 8, 130, 60, 15, "+8 Max MP", "#a78bfa"),
    HeroicDeedDef("deed_treasure_seeker", "Relic & Treasure Hunter", HeroicDeedCategory.EXPLORATION_LORE, "Dig up 3 charted Treasure Map caches.", 3, 160, 70, 12, "+6% Gather & Treasure Yield", "#fbbf24"),
    HeroicDeedDef("deed_sanctum_delver", "Vaults Unsealed", HeroicDeedCategory.EXPLORATION_LORE, "Claim 3 Regional Boss Sanctum Relic chests.", 3, 250, 110, 20, "+4 Armor & +8 Max MP", "#e879f9"),
    HeroicDeedDef("deed_accord_saga", "Savior of the Accord", HeroicDeedCategory.EXPLORATION_LORE, "Complete all 9 Acts of The Reforged Accord Main Saga.", 1, 450, 220, 40, "+18 Max HP, +12 Max MP & +4% Damage", "#fde047"),
    // Craft & Economy (6)
    HeroicDeedDef("deed_artisan_smith", "Master Forger", HeroicDeedCategory.CRAFT_ECONOMY, "Forge 10 custom weapons, tools, or armor pieces.", 10, 140, 55, 12, "+4% Craft Quality Odds", "#fb923c"),
    HeroicDeedDef("deed_renowned_hero", "Living Legend", HeroicDeedCategory.CRAFT_ECONOMY, "Earn 500 Fame across Valenford and the Frontier.", 500, 220, 80, 20, "+4% Trade Price Bonus", "#eab308"),
    HeroicDeedDef("deed_civic_pillar", "Pillar of Valenford", HeroicDeedCategory.CRAFT_ECONOMY, "Reach +60 Civic Reputation in Valenford.", 60, 160, 65, 15, "+4% Trade Price Bonus", "#34d399"),
    HeroicDeedDef("deed_master_angler", "Grand Angler", HeroicDeedCategory.CRAFT_ECONOMY, "Log 10 unique fish species in your Angler Compendium.", 10, 175, 75, 14, "+6% Gather Yield", "#38bdf8"),
    HeroicDeedDef("deed_caravan_guardian", "Road Warden", HeroicDeedCategory.CRAFT_ECONOMY, "Rescue 2 beleaguered caravans on frontier roads.", 2, 170, 70, 20, "+3 Armor & +8 Max Stamina", "#f59e0b"),
    HeroicDeedDef("deed_tavern_high_roller", "Crown & Bones Shark", HeroicDeedCategory.CRAFT_ECONOMY, "Win 3 games of Crown & Bones at the Hearthstone Tavern.", 3, 120, 45, 10, "+2% Trade Price Bonus", "#f472b6"),
    // Homestead & Mastery (6)
    HeroicDeedDef("deed_first_camp", "Stake Your Claim", HeroicDeedCategory.HOMESTEAD_COLLECTION, "Acquire a Homestead Land Deed and claim your own plot anywhere in the Six Realms.", 1, 120, 45, 14, "+8 Max HP", "#fb923c"),
    HeroicDeedDef("deed_cottage_owner", "Homeowner of the Realms", HeroicDeedCategory.HOMESTEAD_COLLECTION, "Upgrade your homestead into a Timber Cottage (Tier 2+).", 2, 150, 70, 18, "+8 Max Stamina & +3 Armor", "#a3e635"),
    HeroicDeedDef("deed_manor_lord", "Grand Manor Architect", HeroicDeedCategory.HOMESTEAD_COLLECTION, "Expand your homestead into a Grand Manor (Tier 3).", 3, 340, 150, 30, "+12 Max HP & +12 Max MP", "#c084fc"),
    HeroicDeedDef("deed_full_wings", "Master Estate", HeroicDeedCategory.HOMESTEAD_COLLECTION, "Build 3 specialized interior Homestead Wings.", 3, 210, 90, 20, "+6% Gather & Craft Bonus", "#2dd4bf"),
    HeroicDeedDef("deed_festival_soul", "Keeper of Seasons", HeroicDeedCategory.HOMESTEAD_COLLECTION, "Receive blessings at 2 different Seasonal Festivals.", 2, 140, 65, 16, "+8 Max Stamina & +2% Trade Bonus", "#f472b6"),
    HeroicDeedDef("deed_beast_tamer", "Beast-Speaker", HeroicDeedCategory.HOMESTEAD_COLLECTION, "Tame 2 wild companions across the realms.", 2, 145, 65, 12, "+8 Max HP & +8 Max Stamina", "#4ade80"),
    // Subterfuge & Underworld (3)
    HeroicDeedDef("deed_velvet_fingers", "Velvet Fingers", HeroicDeedCategory.CRAFT_ECONOMY, "Successfully pickpocket 10 targets without getting caught.", 10, 155, 60, 0, "+8 Max Stamina & +2% Trade Bonus", "#818cf8"),
    HeroicDeedDef("deed_phantom_burglar", "Night Burglar", HeroicDeedCategory.EXPLORATION_LORE, "Crack 3 town-owned strongboxes unseen without triggering an alarm.", 3, 195, 85, 0, "+10 Max Stamina & +3% Damage", "#6366f1"),
    HeroicDeedDef("deed_shadow_grandmaster", "Ghost of Valenford", HeroicDeedCategory.COMBAT_TRIALS, "Reach Subterfuge level 75 across stealth, ambushes, and heists.", 75, 280, 120, 0, "+12 Max Stamina & +4% Damage", "#a855f7"),
    // Resource Harvesting & Fieldcraft (4)
    HeroicDeedDef("deed_seam_breaker", "Deep-Seam Prospector", HeroicDeedCategory.CRAFT_ECONOMY, "Mine 35 ore & crystal veins across the Six Realms.", 35, 160, 65, 14, "+6% Gather Yield & +8 Max Stamina", "#38bdf8"),
    HeroicDeedDef("deed_timber_baron", "Sovereign Woodsman", HeroicDeedCategory.CRAFT_ECONOMY, "Fell 35 woodland and frontier trees.", 35, 160, 65, 14, "+6% Gather Yield & +8 Max HP", "#4ade80"),
    HeroicDeedDef("deed_master_botanist", "Verdant Apothecary", HeroicDeedCategory.CRAFT_ECONOMY, "Forage 35 wild herb and biome flora patches.", 35, 165, 70, 14, "+6% Gather Yield & +10 Max MP", "#c084fc"),
    HeroicDeedDef("deed_rare_discoveries", "Fortune of the Wilds", HeroicDeedCategory.EXPLORATION_LORE, "Trigger 10 rare Motherlode, Geode, Hollow-Log, or Blooming Surge discoveries.", 10, 220, 95, 20, "+8% Gather Yield & +4% Craft Quality", "#fbbf24"),
)

fun evaluateHeroicDeeds(session: GameWorldSession): List<HeroicDeedProgressEntry> {
    val p = session.player
    val sagaDone = if ((session.quests.firstOrNull { it.id == "main_accord_saga" }?.stage ?: 0) >= 99) 1 else 0
    return HEROIC_DEEDS.map { def ->
        val raw = when (def.id) {
            "deed_first_blood", "deed_veteran_slayer" -> p.kills
            "deed_elite_hunter" -> p.defeatedElites.size
            "deed_awakened_bane" -> p.awakenedElitesSlain
            "deed_arena_gladiator" -> p.arenaBestWaveTier
            "deed_rift_conqueror" -> p.mythicRiftClears
            "deed_realms_walker" -> p.discoveredRealms.size
            "deed_waystone_network" -> p.attunedWaystones.size
            "deed_scholar_books" -> p.readLoreBooks.size
            "deed_treasure_seeker" -> p.treasureHuntsCompleted
            "deed_sanctum_delver" -> p.claimedRelicChests.size
            "deed_accord_saga" -> sagaDone
            "deed_artisan_smith" -> p.itemsForged
            "deed_renowned_hero" -> p.fame
            "deed_civic_pillar" -> p.reputation.coerceAtLeast(0)
            "deed_master_angler" -> p.fishingStats.species.size
            "deed_caravan_guardian" -> p.caravansRescued
            "deed_tavern_high_roller" -> p.tavernDiceLifetimeWins
            "deed_first_camp", "deed_cottage_owner", "deed_manor_lord" -> p.homesteadTier
            "deed_full_wings" -> p.homesteadUpgrades.size
            "deed_festival_soul" -> p.festivalsAttended.size
            "deed_beast_tamer" -> p.companions.size
            "deed_velvet_fingers" -> p.totalPickpockets
            "deed_phantom_burglar" -> p.totalHeists
            "deed_shadow_grandmaster" -> (p.skills[SkillId.SUBTERFUGE] ?: 0.0).toInt()
            "deed_seam_breaker" -> p.totalNodesMined
            "deed_timber_baron" -> p.totalTreesFelled
            "deed_master_botanist" -> p.totalFloraHarvested
            "deed_rare_discoveries" -> p.totalRareHarvestEvents
            else -> 0
        }
        val capped = min(def.goal, raw.coerceAtLeast(0))
        HeroicDeedProgressEntry(
            def = def,
            progress = capped,
            completed = capped >= def.goal,
            claimed = def.id in p.claimedDeeds,
        )
    }
}

fun computeHeroicDeedMasteryBonuses(player: PlayerState): HeroicDeedMasteryBonus {
    var hp = 0.0
    var mp = 0.0
    var stam = 0.0
    var dmgPct = 0.0
    var armor = 0.0
    var gatherPct = 0.0
    var craftPct = 0.0
    var tradePct = 0.0

    for (id in player.claimedDeeds) {
        when (id) {
            "deed_first_blood" -> hp += 6.0
            "deed_veteran_slayer" -> { hp += 12.0; dmgPct += 0.03 }
            "deed_elite_hunter" -> dmgPct += 0.03
            "deed_awakened_bane" -> armor += 4.0
            "deed_arena_gladiator" -> { stam += 10.0; dmgPct += 0.02 }
            "deed_rift_conqueror" -> { hp += 14.0; dmgPct += 0.04 }
            "deed_realms_walker" -> stam += 10.0
            "deed_waystone_network" -> mp += 10.0
            "deed_scholar_books" -> mp += 8.0
            "deed_treasure_seeker" -> gatherPct += 0.06
            "deed_sanctum_delver" -> { armor += 4.0; mp += 8.0 }
            "deed_accord_saga" -> { hp += 18.0; mp += 12.0; dmgPct += 0.04 }
            "deed_artisan_smith" -> craftPct += 0.04
            "deed_renowned_hero" -> tradePct += 0.04
            "deed_civic_pillar" -> tradePct += 0.04
            "deed_master_angler" -> gatherPct += 0.06
            "deed_caravan_guardian" -> { armor += 3.0; stam += 8.0 }
            "deed_tavern_high_roller" -> tradePct += 0.02
            "deed_first_camp" -> hp += 8.0
            "deed_cottage_owner" -> { stam += 8.0; armor += 3.0 }
            "deed_manor_lord" -> { hp += 12.0; mp += 12.0 }
            "deed_full_wings" -> { gatherPct += 0.06; craftPct += 0.04 }
            "deed_festival_soul" -> { stam += 8.0; tradePct += 0.02 }
            "deed_beast_tamer" -> { hp += 8.0; stam += 8.0 }
            "deed_velvet_fingers" -> { stam += 8.0; tradePct += 0.02 }
            "deed_phantom_burglar" -> { stam += 10.0; dmgPct += 0.03 }
            "deed_shadow_grandmaster" -> { stam += 12.0; dmgPct += 0.04 }
            "deed_seam_breaker" -> { gatherPct += 0.06; stam += 8.0 }
            "deed_timber_baron" -> { gatherPct += 0.06; hp += 8.0 }
            "deed_master_botanist" -> { gatherPct += 0.06; mp += 10.0 }
            "deed_rare_discoveries" -> { gatherPct += 0.08; craftPct += 0.04 }
        }
    }

    // Add Trophy Vault passive bonuses if the Trophy Vault wing is constructed
    if (HomesteadWing.TROPHY_VAULT.wire in player.homesteadUpgrades) {
        for (trophy in HOMESTEAD_TROPHY_DEFS) {
            if (!isHomesteadTrophyOwned(player, trophy.bossId)) continue
            when (trophy.bossId) {
                "trophy_elderwood_antler" -> { hp += 6.0; dmgPct += 0.01 }
                "trophy_abyssal_tidescale" -> { mp += 6.0; armor += 2.0 }
                "trophy_ironcrag_core" -> { hp += 10.0; armor += 3.0 }
                "trophy_cinderheart_gland" -> { dmgPct += 0.02 }
                "trophy_palecrown_shard" -> { mp += 10.0; dmgPct += 0.03 }
            }
        }
    }

    return HeroicDeedMasteryBonus(
        bonusMaxHp = hp,
        bonusMaxMp = mp,
        bonusMaxStamina = stam,
        bonusDamagePct = dmgPct,
        bonusArmor = armor,
        bonusGatherYieldPct = gatherPct,
        bonusCraftQualityPct = craftPct,
        bonusTradeDiscountPct = tradePct,
        claimedCount = player.claimedDeeds.size,
    )
}
