package com.example.game.data

import com.example.game.model.*
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Resource Harvesting & Skill Progression Expansion:
 * - Lv 0-100 milestone perk trees for Mining, Lumberjacking & Alchemy (Botanical Foraging + Brewing)
 * - Auto-used Copper-to-Obsidian pack tools (Pickaxes, Felling Hatchets, Botanical Sickles)
 * - 17 resource node specs across all six realms with enforced skill gates
 * - Biome botanicals, timbers, crystal/star ores, Cracked Geodes, and new Alchemy mixtures
 */

data class HarvestPerkUnlock(
    val minSkill: Int,
    val name: String,
    val summary: String,
)

val MINING_PERK_UNLOCKS: List<HarvestPerkUnlock> = listOf(
    HarvestPerkUnlock(0, "Prospector's Swing", "Mine Copper seams cleanly. Carrying any Pickaxe in your Pack boosts speed, power & ore yield automatically."),
    HarvestPerkUnlock(15, "Iron Veins & Stone Sense", "Unlocks Iron seams, enables Gatherer Sense pulse on HUD, and raises bonus Forge Coal drops."),
    HarvestPerkUnlock(30, "Fracture Cleave", "Unlocks Silver-Crystal seams. 20% chance on any strike to deliver a resonant 2x crack for faster mining."),
    HarvestPerkUnlock(50, "Gemcutter's Eye", "Unlocks Mithril seams cleanly, doubles rare gem & Cracked Geode discovery odds, and expands Gatherer Sense."),
    HarvestPerkUnlock(70, "Deep-Earth Yield", "Unlocks Obsidian & high-pressure seams with +1 guaranteed bonus ore on every depleted vein."),
    HarvestPerkUnlock(90, "Master of the Seam", "Unlocks Star-Ore veins. 25% chance a depleted vein erupts in a Motherlode burst with reduced local depletion."),
)

val LUMBERJACKING_PERK_UNLOCKS: List<HarvestPerkUnlock> = listOf(
    HarvestPerkUnlock(0, "Woodsman's Stroke", "Fell Oak trees cleanly. Carrying any Felling Hatchet in your Pack boosts chop power & timber yield."),
    HarvestPerkUnlock(15, "Forest Sense & Ashwood", "Unlocks Ashwood groves, enables Gatherer Sense pulse, and yields bonus seasoned kindling & bark."),
    HarvestPerkUnlock(30, "Heartwood Splitter", "Unlocks Yew timber. 20% chance per swing to shear a deep notch for double chop progress."),
    HarvestPerkUnlock(50, "Sap & Resin Tapper", "Unlocks Ironbark trees and greatly boosts Amber Resin, Heartwood, and Hollow-Log Stash finds."),
    HarvestPerkUnlock(70, "Canopy Stride", "Unlocks Elderwood groves. Felling any tree grants a swiftness & stamina recovery surge (18s)."),
    HarvestPerkUnlock(90, "Sovereign Forester", "+1 guaranteed bonus timber per felled tree and 25% chance to leave roots intact for rapid regrowth."),
)

val ALCHEMY_PERK_UNLOCKS: List<HarvestPerkUnlock> = listOf(
    HarvestPerkUnlock(0, "Root & Mortar", "Forage wild herbs/berries and brew potions & draughts. Carrying any Botanical Sickle boosts harvest yield."),
    HarvestPerkUnlock(15, "Botanical Sense & Tinctures", "Unlocks Sunpetal & Sea-Kelp flora, enables Gatherer Sense pulse, and strengthens brewed tonics."),
    HarvestPerkUnlock(30, "Clean Pruning", "Unlocks Silverleaf & Shadowcap flora. 22% chance to preserve a reagent when brewing alchemical mixtures."),
    HarvestPerkUnlock(50, "Dew-Bloom Harvest", "Unlocks Frostbloom flora, +1 bonus botanical yield, higher Fey-Pollen odds, and 25% 2x Transmutations."),
    HarvestPerkUnlock(70, "Master Apothecary", "Unlocks Embercap & Astral Lotus. 25% chance to brew a twin batch of elixirs, blade oils, or bombs."),
    HarvestPerkUnlock(90, "Grand Alchemist", "Brewed elixirs & tonics last +35% longer, pristine flora restores HP/MP/Stam, and 30% catalyst save on Transmute."),
)

fun getHarvestPerksForSkill(skillId: SkillId): List<HarvestPerkUnlock> = when (skillId) {
    SkillId.MINING -> MINING_PERK_UNLOCKS
    SkillId.LUMBERJACKING -> LUMBERJACKING_PERK_UNLOCKS
    SkillId.ALCHEMY -> ALCHEMY_PERK_UNLOCKS
    else -> emptyList()
}

enum class GatheringToolFamily(val label: String, val skillId: SkillId, val iconGlyph: String) {
    PICKAXE("Pickaxe", SkillId.MINING, "⛏"),
    HATCHET("Felling Hatchet", SkillId.LUMBERJACKING, "🪓"),
    SICKLE("Botanical Sickle", SkillId.ALCHEMY, "🌿"),
}

data class GatheringToolSpec(
    val templateId: String,
    val name: String,
    val family: GatheringToolFamily,
    val tier: Int, // 1=Copper .. 5=Obsidian
    val materialLabel: String,
    val accentHex: String,
    val powerMult: Double,
    val swingCooldownMult: Double,
    val extraYieldChance: Double,
    val rareFindBonus: Double,
    val skillGateGrace: Int, // Softens skill gate slightly when carrying higher-tier tools
    val baseValue: Int,
)

val GATHERING_TOOL_SPECS: List<GatheringToolSpec> = listOf(
    // Pickaxes (Mining)
    GatheringToolSpec("pickaxe_copper", "Copper Prospector Pickaxe", GatheringToolFamily.PICKAXE, 1, "Copper", "#d97a45", 1.18, 0.94, 0.10, 0.04, 2, 42),
    GatheringToolSpec("pickaxe_iron", "Iron Miner's Pickaxe", GatheringToolFamily.PICKAXE, 2, "Iron", "#9aa5b4", 1.38, 0.88, 0.22, 0.08, 4, 96),
    GatheringToolSpec("pickaxe_steel", "Tempered Steel Pickaxe", GatheringToolFamily.PICKAXE, 3, "Steel", "#cbd5e1", 1.62, 0.82, 0.35, 0.14, 7, 175),
    GatheringToolSpec("pickaxe_mithril", "Mithril Seam-Breaker Pick", GatheringToolFamily.PICKAXE, 4, "Mithril", "#5ec2e6", 1.92, 0.75, 0.50, 0.22, 10, 320),
    GatheringToolSpec("pickaxe_obsidian", "Obsidian Star-Cleave Pick", GatheringToolFamily.PICKAXE, 5, "Obsidian", "#c084fc", 2.25, 0.68, 0.68, 0.32, 14, 520),
    // Felling Hatchets (Lumberjacking)
    GatheringToolSpec("hatchet_copper", "Copper Woodsman Hatchet", GatheringToolFamily.HATCHET, 1, "Copper", "#d97a45", 1.18, 0.94, 0.10, 0.04, 2, 40),
    GatheringToolSpec("hatchet_iron", "Iron Felling Hatchet", GatheringToolFamily.HATCHET, 2, "Iron", "#9aa5b4", 1.38, 0.88, 0.22, 0.08, 4, 92),
    GatheringToolSpec("hatchet_steel", "Tempered Steel Hatchet", GatheringToolFamily.HATCHET, 3, "Steel", "#cbd5e1", 1.62, 0.82, 0.35, 0.14, 7, 170),
    GatheringToolSpec("hatchet_mithril", "Mithril Heartwood Hatchet", GatheringToolFamily.HATCHET, 4, "Mithril", "#5ec2e6", 1.92, 0.75, 0.50, 0.22, 10, 310),
    GatheringToolSpec("hatchet_obsidian", "Obsidian Elder-Bane Axe", GatheringToolFamily.HATCHET, 5, "Obsidian", "#c084fc", 2.25, 0.68, 0.68, 0.32, 14, 510),
    // Botanical Sickles (Alchemy Foraging)
    GatheringToolSpec("sickle_copper", "Copper Herbalist Sickle", GatheringToolFamily.SICKLE, 1, "Copper", "#d97a45", 1.15, 0.94, 0.14, 0.05, 2, 38),
    GatheringToolSpec("sickle_iron", "Iron Pruning Sickle", GatheringToolFamily.SICKLE, 2, "Iron", "#9aa5b4", 1.35, 0.88, 0.28, 0.10, 4, 88),
    GatheringToolSpec("sickle_steel", "Silvered Steel Sickle", GatheringToolFamily.SICKLE, 3, "Steel", "#cbd5e1", 1.55, 0.82, 0.44, 0.16, 7, 165),
    GatheringToolSpec("sickle_mithril", "Mithril Moon-Crescent Sickle", GatheringToolFamily.SICKLE, 4, "Mithril", "#5ec2e6", 1.85, 0.76, 0.62, 0.25, 10, 305),
    GatheringToolSpec("sickle_obsidian", "Obsidian Astral Sickle", GatheringToolFamily.SICKLE, 5, "Obsidian", "#c084fc", 2.15, 0.70, 0.82, 0.36, 14, 495),
)

val GATHERING_TOOL_BY_TEMPLATE: Map<String, GatheringToolSpec> =
    GATHERING_TOOL_SPECS.associateBy { it.templateId }

fun findBestPackTool(player: PlayerState, family: GatheringToolFamily): GatheringToolSpec? {
    var best: GatheringToolSpec? = null
    for (item in player.inventory) {
        val spec = GATHERING_TOOL_BY_TEMPLATE[item.templateId] ?: continue
        if (spec.family == family && (best == null || spec.tier > best.tier)) {
            best = spec
        }
    }
    return best
}

fun getActivePackTools(player: PlayerState): Map<GatheringToolFamily, GatheringToolSpec?> =
    GatheringToolFamily.entries.associateWith { findBestPackTool(player, it) }

data class HarvestNodeSpec(
    val kind: NodeKind,
    val displayName: String,
    val skillId: SkillId,
    val toolFamily: GatheringToolFamily,
    val minSkill: Int,
    val yieldTemplateId: String,
    val baseQty: Int,
    val baseXp: Double,
    val defaultMaxHp: Double,
    val respawnBaseSec: Int,
    val chipColorHex: String,
    val accentHex: String,
    val minimapHex: String,
    val trainingHint: String,
    val isHighTier: Boolean = false,
)

val HARVEST_NODE_SPECS: Map<NodeKind, HarvestNodeSpec> = mapOf(
    // Trees (Lumberjacking)
    NodeKind.TREE_OAK to HarvestNodeSpec(NodeKind.TREE_OAK, "Oak Tree", SkillId.LUMBERJACKING, GatheringToolFamily.HATCHET, 0, "oak_timber", 2, 0.58, 45.0, 35, "#a16207", "#4ade80", "#22c55e", "Valenford & Whispering Woods"),
    NodeKind.TREE_ASHWOOD to HarvestNodeSpec(NodeKind.TREE_ASHWOOD, "Silver Ashwood", SkillId.LUMBERJACKING, GatheringToolFamily.HATCHET, 15, "ashwood_timber", 2, 0.76, 54.0, 44, "#d6d3d1", "#86efac", "#86efac", "Valenford Groves & Sunlit Coast"),
    NodeKind.TREE_YEW to HarvestNodeSpec(NodeKind.TREE_YEW, "Ancient Yew", SkillId.LUMBERJACKING, GatheringToolFamily.HATCHET, 30, "yew_timber", 2, 0.96, 65.0, 55, "#b45309", "#2dd4bf", "#14b8a6", "Whispering Woods & Ironcrag", isHighTier = true),
    NodeKind.TREE_IRONBARK to HarvestNodeSpec(NodeKind.TREE_IRONBARK, "Ironbark Pine", SkillId.LUMBERJACKING, GatheringToolFamily.HATCHET, 50, "ironbark_timber", 2, 1.22, 80.0, 70, "#78716c", "#f59e0b", "#d97706", "Ironcrag & Caldera Rim", isHighTier = true),
    NodeKind.TREE_ELDERWOOD to HarvestNodeSpec(NodeKind.TREE_ELDERWOOD, "Elderwood Spire", SkillId.LUMBERJACKING, GatheringToolFamily.HATCHET, 70, "elderwood_timber", 1, 1.52, 95.0, 88, "#a855f7", "#c084fc", "#a855f7", "Deep Woods & Haunted Ruins", isHighTier = true),

    // Ores & Crystal Seams (Mining)
    NodeKind.ORE_COPPER to HarvestNodeSpec(NodeKind.ORE_COPPER, "Copper Vein", SkillId.MINING, GatheringToolFamily.PICKAXE, 0, "copper_ore", 2, 0.55, 45.0, 35, "#d97a45", "#fb923c", "#f97316", "Valenford & Whispering Woods"),
    NodeKind.ORE_IRON to HarvestNodeSpec(NodeKind.ORE_IRON, "Iron Seam", SkillId.MINING, GatheringToolFamily.PICKAXE, 15, "iron_ore", 2, 0.80, 60.0, 50, "#94a3b8", "#cbd5e1", "#94a3b8", "Woods, Coast & Ironcrag"),
    NodeKind.ORE_SILVER_CRYSTAL to HarvestNodeSpec(NodeKind.ORE_SILVER_CRYSTAL, "Silver-Crystal Seam", SkillId.MINING, GatheringToolFamily.PICKAXE, 30, "silver_crystal", 2, 1.02, 72.0, 62, "#7dd3fc", "#38bdf8", "#38bdf8", "Sunlit Coast & Ironcrag", isHighTier = true),
    NodeKind.ORE_MITHRIL to HarvestNodeSpec(NodeKind.ORE_MITHRIL, "Mithril Deposit", SkillId.MINING, GatheringToolFamily.PICKAXE, 45, "mithril_ore", 1, 1.28, 82.0, 75, "#38bdf8", "#5ec2e6", "#22d3ee", "Ironcrag & Caldera Wastes", isHighTier = true),
    NodeKind.ORE_OBSIDIAN to HarvestNodeSpec(NodeKind.ORE_OBSIDIAN, "Obsidian Spire", SkillId.MINING, GatheringToolFamily.PICKAXE, 65, "obsidian_shard", 1, 1.48, 96.0, 92, "#a855f7", "#c084fc", "#a855f7", "Caldera Wastes & Haunted Ruins", isHighTier = true),
    NodeKind.ORE_STAR_QUARTZ to HarvestNodeSpec(NodeKind.ORE_STAR_QUARTZ, "Star-Ore Geode Vein", SkillId.MINING, GatheringToolFamily.PICKAXE, 80, "star_ore", 1, 1.78, 112.0, 108, "#fde047", "#facc15", "#fde047", "Caldera Peaks & Haunted Ruins", isHighTier = true),

    // Botanical Flora & Fungi (Alchemy Foraging)
    NodeKind.HERB_PATCH to HarvestNodeSpec(NodeKind.HERB_PATCH, "Moonleaf & Berry Patch", SkillId.ALCHEMY, GatheringToolFamily.SICKLE, 0, "arcane_herb", 2, 0.58, 22.0, 30, "#4ade80", "#86efac", "#4ade80", "Valenford & Whispering Woods"),
    NodeKind.FLORA_SUNPETAL to HarvestNodeSpec(NodeKind.FLORA_SUNPETAL, "Sunpetal & Sea-Kelp", SkillId.ALCHEMY, GatheringToolFamily.SICKLE, 15, "sunpetal_leaf", 2, 0.78, 28.0, 40, "#fbbf24", "#fde047", "#fbbf24", "Valenford Meadows & Sunlit Coast"),
    NodeKind.FLORA_SILVERLEAF to HarvestNodeSpec(NodeKind.FLORA_SILVERLEAF, "Silverleaf & Shadowcap", SkillId.ALCHEMY, GatheringToolFamily.SICKLE, 30, "silverleaf_sprig", 2, 1.00, 34.0, 52, "#a5f3fc", "#67e8f9", "#67e8f9", "Whispering Woods & Ironcrag", isHighTier = true),
    NodeKind.FLORA_FROSTBLOOM to HarvestNodeSpec(NodeKind.FLORA_FROSTBLOOM, "Frostbloom Crystal Flora", SkillId.ALCHEMY, GatheringToolFamily.SICKLE, 50, "frostbloom_petal", 2, 1.25, 42.0, 68, "#bae6fd", "#38bdf8", "#38bdf8", "Ironcrag Mountains", isHighTier = true),
    NodeKind.FLORA_EMBERCAP to HarvestNodeSpec(NodeKind.FLORA_EMBERCAP, "Embercap Cinder-Moss", SkillId.ALCHEMY, GatheringToolFamily.SICKLE, 65, "embercap_spore", 2, 1.46, 48.0, 82, "#fb923c", "#f97316", "#f97316", "Caldera Wastes", isHighTier = true),
    NodeKind.FLORA_ASTRAL_LOTUS to HarvestNodeSpec(NodeKind.FLORA_ASTRAL_LOTUS, "Astral Lotus Bloom", SkillId.ALCHEMY, GatheringToolFamily.SICKLE, 80, "astral_lotus", 1, 1.75, 56.0, 96, "#e879f9", "#d946ef", "#e879f9", "Haunted Ruins", isHighTier = true),
)

fun getHarvestNodeSpec(kind: NodeKind): HarvestNodeSpec? = HARVEST_NODE_SPECS[kind]

fun isTreeNodeKind(kind: NodeKind): Boolean =
    HARVEST_NODE_SPECS[kind]?.skillId == SkillId.LUMBERJACKING

fun isOreNodeKind(kind: NodeKind): Boolean =
    HARVEST_NODE_SPECS[kind]?.skillId == SkillId.MINING

fun isFloraNodeKind(kind: NodeKind): Boolean =
    HARVEST_NODE_SPECS[kind]?.skillId == SkillId.ALCHEMY

data class GathererSenseStats(
    val unlocked: Boolean,
    val bestSkillName: String,
    val bestSkillLevel: Int,
    val radiusTiles: Double,
    val highlightDurationSec: Double,
    val cooldownSec: Double,
)

fun computeGathererSenseStats(player: PlayerState): GathererSenseStats {
    val mining = player.skills[SkillId.MINING] ?: 0.0
    val lumber = player.skills[SkillId.LUMBERJACKING] ?: 0.0
    val alchemy = player.skills[SkillId.ALCHEMY] ?: 0.0
    val bestPair = listOf(
        "Mining" to mining,
        "Lumberjacking" to lumber,
        "Alchemy" to alchemy,
    ).maxBy { it.second }
    val lv = bestPair.second.toInt()
    val unlocked = lv >= 15
    val radius = when {
        lv >= 90 -> 30.0
        lv >= 50 -> 24.0
        else -> 18.0
    }
    val duration = when {
        lv >= 90 -> 14.0
        lv >= 50 -> 11.5
        else -> 9.0
    }
    val cd = when {
        lv >= 90 -> 14.0
        lv >= 50 -> 18.0
        else -> 22.0
    }
    return GathererSenseStats(unlocked, bestPair.first, lv, radius, duration, cd)
}

private fun makeToolTemplate(spec: GatheringToolSpec): GameItem {
    val speedPct = ((1.0 - spec.swingCooldownMult) * 100.0).roundToInt()
    val powerPct = ((spec.powerMult - 1.0) * 100.0).roundToInt()
    val yieldPct = (spec.extraYieldChance * 100.0).roundToInt()
    val rarePct = (spec.rareFindBonus * 100.0).roundToInt()
    return GameItem(
        id = "tpl_${spec.templateId}",
        templateId = spec.templateId,
        name = spec.name,
        category = ItemCategory.RESOURCE,
        stackable = false,
        quantity = 1,
        baseValue = spec.baseValue,
        quality = when (spec.tier) {
            5 -> QualityTier.LEGENDARY
            4 -> QualityTier.MASTERWORK
            3 -> QualityTier.FINE
            else -> QualityTier.STANDARD
        },
        description = "Auto-used from Pack when harvesting (${spec.family.skillId.wire.replaceFirstChar { it.uppercase() }}). +$powerPct% Power, +$speedPct% Speed, +$yieldPct% Extra Yield, +$rarePct% Rare Odds, -${spec.skillGateGrace} Lv Gate Grace.",
    )
}

val HARVESTING_EXPANSION_ITEM_TEMPLATES: Map<String, GameItem> = buildMap {
    for (spec in GATHERING_TOOL_SPECS) {
        put(spec.templateId, makeToolTemplate(spec))
    }
    // New Biome Timbers
    put("ashwood_timber", GameItem("tpl_ashwood_timber", "ashwood_timber", "Silver Ashwood Timber", ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 16, description = "Pale, springy ash timber prized for supple tool hafts, coastal skiffs, and camp gear."))
    put("ironbark_timber", GameItem("tpl_ironbark_timber", "ironbark_timber", "Ironbark Hardwood", ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 30, description = "Dense highland heart-timber tough enough to withstand Caldera sparks and heavy war-tools."))
    put("elderwood_timber", GameItem("tpl_elderwood_timber", "elderwood_timber", "Elderwood Bough", ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 48, quality = QualityTier.FINE, description = "Ancient resonance-rich wood infused with centuries of frontier ley-mist."))

    // New Ores & Discoveries
    put("silver_crystal", GameItem("tpl_silver_crystal", "silver_crystal", "Silver-Crystal Shard", ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 26, description = "Faceted argent mineral vein used in silvered sickles, runic tools, and alchemical transmutation."))
    put("star_ore", GameItem("tpl_star_ore", "star_ore", "Star-Ore Fragment", ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 62, quality = QualityTier.MASTERWORK, description = "Luminous meteoric ore found in deep Ruins & Caldera seams. Fuels masterwork tools and arcane alloys."))
    put("cracked_geode", GameItem("tpl_cracked_geode", "cracked_geode", "Unopened Frontier Geode", ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 45, quality = QualityTier.FINE, description = "Heavy crystalline nodule unearthed while mining. Use from Pack to crack open for gems, ore shards, or Star-Ore!"))

    // New Biome Botanicals (Alchemy)
    put("sunpetal_leaf", GameItem("tpl_sunpetal_leaf", "sunpetal_leaf", "Sunpetal & Kelp Leaf", ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 14, description = "Golden coastal petals rich in restorative sap for vibrant Alchemy mixtures."))
    put("silverleaf_sprig", GameItem("tpl_silverleaf_sprig", "silverleaf_sprig", "Silverleaf & Shadowcap", ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 22, description = "Dusk-grown woodland botanicals prized for sharpening focus and brewing Harvester brews."))
    put("frostbloom_petal", GameItem("tpl_frostbloom_petal", "frostbloom_petal", "Frostbloom Crystal Petal", ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 34, quality = QualityTier.FINE, description = "Glacial alpine blossom that chills potions to crystalline purity."))
    put("embercap_spore", GameItem("tpl_embercap_spore", "embercap_spore", "Embercap Cinder-Spore", ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 42, quality = QualityTier.FINE, description = "Smoldering Caldera fungus radiating fierce alchemical potency."))
    put("astral_lotus", GameItem("tpl_astral_lotus", "astral_lotus", "Astral Lotus Blossom", ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 64, quality = QualityTier.MASTERWORK, description = "Rare spectral lotus blooming in Haunted Ruins. Base of sovereign grandmaster elixirs."))

    // New Specialized Biome Alchemy Mixtures
    put(
        "brew_verdant_harvester",
        GameItem(
            id = "tpl_brew_verdant_harvester",
            templateId = "brew_verdant_harvester",
            name = "Harvester's Verdant Brew",
            category = ItemCategory.CONSUMABLE,
            stackable = true,
            quantity = 1,
            baseValue = 58,
            healStam = 40,
            buffKind = BuffKind.BREW_VERDANT_HARVESTER,
            buffDurationSec = 240,
            buffLabel = "Verdant Harvest",
            description = "Restores 40 Stamina and grants +22% Harvest Speed, +30% Rare/Pristine Discovery & +10% Move Speed for 4m.",
        ),
    )
    put(
        "tonic_frostbloom_clarity",
        GameItem(
            id = "tpl_tonic_frostbloom_clarity",
            templateId = "tonic_frostbloom_clarity",
            name = "Frostbloom Clarity Tonic",
            category = ItemCategory.CONSUMABLE,
            stackable = true,
            quantity = 1,
            baseValue = 78,
            healMp = 65,
            buffKind = BuffKind.TONIC_FROSTBLOOM_CLARITY,
            buffDurationSec = 260,
            buffLabel = "Frostbloom Clarity",
            description = "Restores 65 MP and grants +24% Spell DMG, +35% MP Regen & Blizzard Immunity for 4m.",
        ),
    )
    put(
        "draught_embercap_fury",
        GameItem(
            id = "tpl_draught_embercap_fury",
            templateId = "draught_embercap_fury",
            name = "Embercap Fury Draught",
            category = ItemCategory.CONSUMABLE,
            stackable = true,
            quantity = 1,
            baseValue = 86,
            healHp = 50,
            buffKind = BuffKind.DRAUGHT_EMBERCAP_FURY,
            buffDurationSec = 260,
            buffLabel = "Embercap Fury",
            description = "Restores 50 HP and grants +22% Weapon/Bow DMG, +10% Attack Speed & Heatwave Immunity for 4m.",
        ),
    )
    put(
        "elixir_astral_lotus",
        GameItem(
            id = "tpl_elixir_astral_lotus",
            templateId = "elixir_astral_lotus",
            name = "Astral Lotus Sovereign Elixir",
            category = ItemCategory.CONSUMABLE,
            stackable = true,
            quantity = 1,
            baseValue = 135,
            quality = QualityTier.MASTERWORK,
            healHp = 75,
            healMp = 75,
            healStam = 50,
            buffKind = BuffKind.ELIXIR_ASTRAL_LOTUS,
            buffDurationSec = 320,
            buffLabel = "Astral Sovereign",
            description = "Restores 75 HP/MP & 50 Stam. Grants +16% All DMG, +25% Gather & Treasure Luck, and +12% Move Speed for 5m.",
        ),
    )
}

val HARVESTING_EXPANSION_ITEM_WEIGHTS: Map<String, Double> = buildMap {
    for (spec in GATHERING_TOOL_SPECS) {
        put(spec.templateId, when (spec.family) {
            GatheringToolFamily.PICKAXE -> 2.4
            GatheringToolFamily.HATCHET -> 2.1
            GatheringToolFamily.SICKLE -> 1.1
        })
    }
    put("ashwood_timber", 1.4)
    put("ironbark_timber", 1.9)
    put("elderwood_timber", 1.3)
    put("silver_crystal", 1.2)
    put("star_ore", 1.3)
    put("cracked_geode", 1.6)
    put("sunpetal_leaf", 0.2)
    put("silverleaf_sprig", 0.2)
    put("frostbloom_petal", 0.2)
    put("embercap_spore", 0.2)
    put("astral_lotus", 0.15)
    put("brew_verdant_harvester", 0.45)
    put("tonic_frostbloom_clarity", 0.45)
    put("draught_embercap_fury", 0.45)
    put("elixir_astral_lotus", 0.5)
}

val HARVESTING_FIELD_CRAFT_RECIPES: List<FieldCraftRecipeDef> = listOf(
    // Pickaxes
    FieldCraftRecipeDef("craft_pickaxe_copper", "Copper Prospector Pickaxe", "Gathering Tools", "pickaxe_copper", 1, SkillId.BLACKSMITHING, 0.0, 0.75, listOf(Triple("copper_ingot", "Copper Ingot", 2), Triple("oak_timber", "Oak Timber", 2)), "Auto-used from Pack for faster Copper & Iron mining."),
    FieldCraftRecipeDef("craft_pickaxe_iron", "Iron Miner's Pickaxe", "Gathering Tools", "pickaxe_iron", 1, SkillId.BLACKSMITHING, 15.0, 1.0, listOf(Triple("iron_ingot", "Iron Ingot", 3), Triple("ashwood_timber", "Silver Ashwood Timber", 2)), "Sturdy Iron mining pick auto-used from Pack (+38% Power, +22% Extra Yield)."),
    FieldCraftRecipeDef("craft_pickaxe_steel", "Tempered Steel Pickaxe", "Gathering Tools", "pickaxe_steel", 1, SkillId.BLACKSMITHING, 32.0, 1.25, listOf(Triple("steel_ingot", "Steel Ingot", 3), Triple("yew_timber", "Yew Heartwood", 2)), "High-carbon steel pick auto-used from Pack (+62% Power, +35% Extra Yield)."),
    FieldCraftRecipeDef("craft_pickaxe_mithril", "Mithril Seam-Breaker Pick", "Gathering Tools", "pickaxe_mithril", 1, SkillId.BLACKSMITHING, 52.0, 1.55, listOf(Triple("mithril_ingot", "Mithril Ingot", 3), Triple("ironbark_timber", "Ironbark Hardwood", 2), Triple("silver_crystal", "Silver-Crystal Shard", 1)), "Featherweight Mithril pick auto-used from Pack (+92% Power, +50% Extra Yield)."),
    FieldCraftRecipeDef("craft_pickaxe_obsidian", "Obsidian Star-Cleave Pick", "Gathering Tools", "pickaxe_obsidian", 1, SkillId.BLACKSMITHING, 72.0, 1.9, listOf(Triple("obsidian_shard", "Obsidian Shard", 3), Triple("elderwood_timber", "Elderwood Bough", 2), Triple("star_ore", "Star-Ore Fragment", 1)), "Grandmaster Obsidian pick auto-used from Pack (+125% Power, +68% Extra Yield)."),

    // Felling Hatchets
    FieldCraftRecipeDef("craft_hatchet_copper", "Copper Woodsman Hatchet", "Gathering Tools", "hatchet_copper", 1, SkillId.BLACKSMITHING, 0.0, 0.75, listOf(Triple("copper_ingot", "Copper Ingot", 2), Triple("oak_timber", "Oak Timber", 2)), "Auto-used from Pack for crisp Oak & Ashwood felling."),
    FieldCraftRecipeDef("craft_hatchet_iron", "Iron Felling Hatchet", "Gathering Tools", "hatchet_iron", 1, SkillId.BLACKSMITHING, 15.0, 1.0, listOf(Triple("iron_ingot", "Iron Ingot", 3), Triple("ashwood_timber", "Silver Ashwood Timber", 2)), "Balanced Iron felling hatchet auto-used from Pack (+38% Power, +22% Extra Yield)."),
    FieldCraftRecipeDef("craft_hatchet_steel", "Tempered Steel Hatchet", "Gathering Tools", "hatchet_steel", 1, SkillId.BLACKSMITHING, 32.0, 1.25, listOf(Triple("steel_ingot", "Steel Ingot", 3), Triple("yew_timber", "Yew Heartwood", 2)), "Razor steel hatchet auto-used from Pack (+62% Power, +35% Extra Yield)."),
    FieldCraftRecipeDef("craft_hatchet_mithril", "Mithril Heartwood Hatchet", "Gathering Tools", "hatchet_mithril", 1, SkillId.BLACKSMITHING, 52.0, 1.55, listOf(Triple("mithril_ingot", "Mithril Ingot", 3), Triple("ironbark_timber", "Ironbark Hardwood", 2)), "Gleaming Mithril hatchet auto-used from Pack (+92% Power, +50% Extra Yield)."),
    FieldCraftRecipeDef("craft_hatchet_obsidian", "Obsidian Elder-Bane Axe", "Gathering Tools", "hatchet_obsidian", 1, SkillId.BLACKSMITHING, 72.0, 1.9, listOf(Triple("obsidian_shard", "Obsidian Shard", 3), Triple("elderwood_timber", "Elderwood Bough", 2), Triple("star_ore", "Star-Ore Fragment", 1)), "Grandmaster Obsidian felling axe auto-used from Pack (+125% Power, +68% Extra Yield)."),

    // Botanical Sickles
    FieldCraftRecipeDef("craft_sickle_copper", "Copper Herbalist Sickle", "Gathering Tools", "sickle_copper", 1, SkillId.TINKERING, 0.0, 0.75, listOf(Triple("copper_ingot", "Copper Ingot", 1), Triple("oak_timber", "Oak Timber", 2)), "Auto-used from Pack for cleaner herb & berry harvesting."),
    FieldCraftRecipeDef("craft_sickle_iron", "Iron Pruning Sickle", "Gathering Tools", "sickle_iron", 1, SkillId.TINKERING, 15.0, 1.0, listOf(Triple("iron_ingot", "Iron Ingot", 2), Triple("ashwood_timber", "Silver Ashwood Timber", 2)), "Curved Iron botanical sickle auto-used from Pack (+28% Extra Yield, +10% Rare Odds)."),
    FieldCraftRecipeDef("craft_sickle_steel", "Silvered Steel Sickle", "Gathering Tools", "sickle_steel", 1, SkillId.TINKERING, 32.0, 1.25, listOf(Triple("steel_ingot", "Steel Ingot", 2), Triple("silver_crystal", "Silver-Crystal Shard", 1), Triple("yew_timber", "Yew Heartwood", 1)), "Silver-edged sickle auto-used from Pack (+44% Extra Yield, +16% Rare Odds)."),
    FieldCraftRecipeDef("craft_sickle_mithril", "Mithril Moon-Crescent Sickle", "Gathering Tools", "sickle_mithril", 1, SkillId.TINKERING, 52.0, 1.55, listOf(Triple("mithril_ingot", "Mithril Ingot", 2), Triple("ironbark_timber", "Ironbark Hardwood", 2)), "Luminous Mithril sickle auto-used from Pack (+62% Extra Yield, +25% Rare Odds)."),
    FieldCraftRecipeDef("craft_sickle_obsidian", "Obsidian Astral Sickle", "Gathering Tools", "sickle_obsidian", 1, SkillId.TINKERING, 72.0, 1.9, listOf(Triple("obsidian_shard", "Obsidian Shard", 2), Triple("elderwood_timber", "Elderwood Bough", 2), Triple("star_ore", "Star-Ore Fragment", 1)), "Grandmaster Astral sickle auto-used from Pack (+82% Extra Yield, +36% Rare Odds)."),

    // New Biome Alchemy Mixtures
    FieldCraftRecipeDef("craft_brew_verdant", "Harvester's Verdant Brew", "Alchemy", "brew_verdant_harvester", 2, SkillId.ALCHEMY, 15.0, 0.95, listOf(Triple("sunpetal_leaf", "Sunpetal & Kelp Leaf", 2), Triple("silverleaf_sprig", "Silverleaf & Shadowcap", 1)), "Steep golden coastal sap and dusk leaf for 4m +22% Gather Speed & +30% Rare Discovery."),
    FieldCraftRecipeDef("craft_tonic_frostbloom", "Frostbloom Clarity Tonic", "Alchemy", "tonic_frostbloom_clarity", 2, SkillId.ALCHEMY, 45.0, 1.25, listOf(Triple("frostbloom_petal", "Frostbloom Crystal Petal", 2), Triple("silver_crystal", "Silver-Crystal Shard", 1)), "Chilled alpine infusion granting +65 MP, +24% Spell DMG & Blizzard Immunity for 4m."),
    FieldCraftRecipeDef("craft_draught_embercap", "Embercap Fury Draught", "Alchemy", "draught_embercap_fury", 2, SkillId.ALCHEMY, 60.0, 1.45, listOf(Triple("embercap_spore", "Embercap Cinder-Spore", 2), Triple("coal", "Forge Coal", 2)), "Fiery fungal draught granting +50 HP, +22% Weapon/Bow DMG & Heatwave Immunity for 4m."),
    FieldCraftRecipeDef("craft_elixir_astral_lotus", "Astral Lotus Sovereign Elixir", "Alchemy", "elixir_astral_lotus", 2, SkillId.ALCHEMY, 78.0, 1.85, listOf(Triple("astral_lotus", "Astral Lotus Blossom", 2), Triple("star_ore", "Star-Ore Fragment", 1), Triple("fey_dust", "Luminous Fey-Pollen", 1)), "Grandmaster sovereign elixir restoring 75 HP/MP & granting +16% All DMG and +25% Gather/Treasure Luck."),

    // Practical Uses for New Biome Timbers & Crystals
    FieldCraftRecipeDef("craft_ironbark_repair_kit", "Ironbark Field Repair Kit", "Tinkering", "repair_kit", 4, SkillId.TINKERING, 40.0, 1.05, listOf(Triple("ironbark_timber", "Ironbark Hardwood", 1), Triple("iron_ingot", "Iron Ingot", 1)), "Bind dense Ironbark splints & iron rivets into a batch of 4 travel Repair Kits."),
    FieldCraftRecipeDef("craft_star_runestone", "Star-Forged Runestones (x4)", "Runecraft", "blank_runestone", 4, SkillId.RUNECRAFT, 55.0, 1.4, listOf(Triple("star_ore", "Star-Ore Fragment", 1), Triple("silver_crystal", "Silver-Crystal Shard", 1)), "Cleave Star-Ore & Silver-Crystal into 4 luminous Carved Runestones."),
    FieldCraftRecipeDef("craft_elderwood_arrows", "Elderwood Silver-Fletched Arrows", "Archery", "arrow_silver", 24, SkillId.ARCHERY, 55.0, 1.35, listOf(Triple("elderwood_timber", "Elderwood Bough", 1), Triple("silver_crystal", "Silver-Crystal Shard", 1)), "Fletch 24 sanctified silver broadheads from resonant Elderwood shafts."),
)
