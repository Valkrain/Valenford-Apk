package com.example.game.data

import com.example.game.model.*
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

val SKILLS: List<SkillInfo> = listOf(
    SkillInfo(SkillId.SWORDSMANSHIP, "Swordsmanship", SkillCategory.COMBAT, "Increases melee weapon damage and critical strike chance."),
    SkillInfo(SkillId.ARCHERY, "Archery", SkillCategory.COMBAT, "Fires bows from range with [Space] / [Q] power arrows, boosting bolt velocity, piercing power, and crit chance."),
    SkillInfo(SkillId.TACTICS, "Tactics", SkillCategory.COMBAT, "Improves attack speed, max stamina, and combat readiness."),
    SkillInfo(SkillId.PARRYING, "Parrying", SkillCategory.COMBAT, "Reduces incoming damage when blocking with a shield or blade."),
    SkillInfo(SkillId.MAGERY, "Magery", SkillCategory.COMBAT, "Boosts arcane bolt damage, max mana, and mana recovery."),
    SkillInfo(SkillId.MINING, "Mining", SkillCategory.GATHERING, "Mines Copper through Star-Ore seams, uncovers gems & geodes, unlocks Gatherer Sense (15), Fracture Cleave (30), and Motherlode bursts (90)."),
    SkillInfo(SkillId.LUMBERJACKING, "Lumberjacking", SkillCategory.GATHERING, "Fells Oak, Ashwood, Yew, Ironbark & Elderwood groves. Unlocks Gatherer Sense (15), Heartwood Splitter (30), Hollow-Log Stashes (50), and Canopy Stride (70)."),
    SkillInfo(SkillId.FISHING, "Fishing", SkillCategory.GATHERING, "Cast into rivers, lakes, springs, and coastal waters (6+ nearby water tiles) to haul tiered fish, sunken relics, treasure maps, and rare aquatic foes."),
    SkillInfo(SkillId.BLACKSMITHING, "Blacksmithing", SkillCategory.CRAFTING, "Unlocks higher-tier metals and boosts Masterwork forging odds."),
    SkillInfo(SkillId.TAILORING, "Tailoring", SkillCategory.CRAFTING, "Crafts finer leather armor, bows & cloaks with bonus stamina and dodge."),
    SkillInfo(SkillId.ALCHEMY, "Alchemy", SkillCategory.CRAFTING, "Forages wild herbs & biome flora (Sunpetal to Astral Lotus), brews potions, elixirs, oils & bombs, and transmutes reagents. Unlocks Gatherer Sense (15), Clean Pruning (30), and Twin Batches (70)."),
    SkillInfo(SkillId.COOKING, "Cooking", SkillCategory.CRAFTING, "Prepares campfire meals and hearty feasts from fish, venison, and herbs that grant multi-minute stat buffs."),
    SkillInfo(SkillId.TINKERING, "Tinkering", SkillCategory.CRAFTING, "Crafts lockpicks, repair kits, arrows, and oils—and picks locked treasure chests across frontier dungeons."),
    SkillInfo(SkillId.RUNECRAFT, "Runecraft", SkillCategory.CRAFTING, "Identifies Unidentified Relics directly in your pack, levels from lore & shrines, and etches runes onto weapons & armor."),
    SkillInfo(SkillId.MERCANTILE, "Mercantile", SkillCategory.TRADE, "Improves merchant buy/sell exchange rates across Valenford."),
    SkillInfo(SkillId.TAMING, "Taming", SkillCategory.BEASTCRAFT, "Calms and bonds with non-human creatures across the realms. Higher skill unlocks rarer beasts and strengthens companions."),
    SkillInfo(SkillId.CARTOGRAPHY, "Cartography", SkillCategory.EXPLORATION, "Passively levels by clearing Fog of War and finding landmarks, dungeons, and secret areas. Expands reveal range, senses hidden entrances, and boosts Treasure Map & event finds."),
    SkillInfo(SkillId.ATHLETICS, "Athletics", SkillCategory.FIELDCRAFT, "Passively levels by dodging, blocking, and traveling under load. Boosts max carry weight (+0.5 lb/lv), softens encumbrance, and cuts dodge stamina cost."),
    SkillInfo(SkillId.SURVIVAL, "Survival", SkillCategory.FIELDCRAFT, "Levels from foraging, wild water, camping, weather endurance & skinning. Slows hunger/thirst decay, yields bonus hides/meat, and reveals nearby creature tracks."),
    SkillInfo(SkillId.SUBTERFUGE, "Subterfuge", SkillCategory.FIELDCRAFT, "Mastery of stealth, pickpocketing, silent burglary, and ambush backstabs. Unlocks Shadow Step, Ambush Strike (15), Silent Burglar (30), Master Cutpurse (50), Shadow Vanish (70), and Ghost of Valenford (90)."),
)

data class SkillRankTier(
    val min: Int,
    val title: String,
    val fameReward: Int,
    val perkHint: String,
)

val SKILL_RANK_TIERS: List<SkillRankTier> = listOf(
    SkillRankTier(0, "Apprentice", 0, "Foundation training"),
    SkillRankTier(25, "Journeyman", 15, "Steady form & mid-tier unlocks"),
    SkillRankTier(50, "Artisan", 30, "Proven craft & tier III mastery"),
    SkillRankTier(70, "Expert", 50, "Elite command & rare discoveries"),
    SkillRankTier(90, "Master", 85, "Renowned virtuoso across the realms"),
    SkillRankTier(100, "Grandmaster", 150, "Peak legend of Valenford"),
)

data class SkillRankInfo(
    val current: SkillRankTier,
    val next: SkillRankTier?,
)

fun getSkillRankInfo(value: Double): SkillRankInfo {
    var current = SKILL_RANK_TIERS[0]
    var next: SkillRankTier? = SKILL_RANK_TIERS[1]
    for (i in SKILL_RANK_TIERS.indices.reversed()) {
        if (value >= SKILL_RANK_TIERS[i].min) {
            current = SKILL_RANK_TIERS[i]
            next = SKILL_RANK_TIERS.getOrNull(i + 1)
            break
        }
    }
    return SkillRankInfo(current, next)
}

fun computeSkillDifficulty(level: Double): Double {
    val lv = level.coerceIn(0.0, 100.0)
    return 3.2 + lv * 0.085 + (lv * lv) / 1700.0
}

fun getSkillDisplayName(skillId: SkillId): String =
    SKILLS.firstOrNull { it.id == skillId }?.name ?: skillId.wire

fun getSkillMasterySummary(skillId: SkillId, level: Double): String {
    val lv = max(0.0, level)
    return when (skillId) {
        SkillId.SWORDSMANSHIP ->
            "+${floor(lv * 0.28).toInt()} Melee DMG · +${String.format("%.1f", lv * 0.15)}% Crit · +${floor(lv * 0.8).toInt()} Max HP"
        SkillId.ARCHERY ->
            "+${floor(lv * 0.34).toInt()} Bow DMG · +${String.format("%.1f", lv * 0.18)}% Ranged Crit · ${min(45.0, lv * 0.45).roundToInt()}% Ammo Reuse"
        SkillId.TACTICS ->
            "+${floor(lv * 0.12).toInt()} Weapon DMG · +${(lv * 0.4).roundToInt()}% ATK Speed · +${floor(lv * 0.6).toInt()} Max Stam"
        SkillId.PARRYING ->
            "${min(80.0, (45.0 + lv * 0.4)).roundToInt()}% Block Mitigation · +${floor(lv * 0.8).toInt()} Max HP"
        SkillId.MAGERY ->
            "+${(lv * 0.4).roundToInt()} Spell DMG · +${floor(lv * 1.2).toInt()} Max MP · +${String.format("%.1f", lv * 0.03)}/s MP Regen"
        SkillId.MINING -> {
            val mat = when {
                lv >= 80 -> "Star-Ore & Obsidian"
                lv >= 65 -> "Obsidian (Star-Ore @80)"
                lv >= 45 -> "Mithril (Obsidian @65)"
                lv >= 30 -> "Silver-Crystal (Mithril @45)"
                lv >= 15 -> "Iron (Silver-Crystal @30)"
                else -> "Copper (Iron @15)"
            }
            val perks = MINING_PERK_UNLOCKS.count { lv >= it.minSkill }
            "${12 + floor(lv * 0.4).toInt()} Pick Power · $mat · $perks/${MINING_PERK_UNLOCKS.size} Perks"
        }
        SkillId.LUMBERJACKING -> {
            val wood = when {
                lv >= 70 -> "Elderwood & Ironbark"
                lv >= 50 -> "Ironbark (Elderwood @70)"
                lv >= 30 -> "Yew (Ironbark @50)"
                lv >= 15 -> "Ashwood (Yew @30)"
                else -> "Oak (Ashwood @15)"
            }
            val perks = LUMBERJACKING_PERK_UNLOCKS.count { lv >= it.minSkill }
            "${12 + floor(lv * 0.4).toInt()} Chop Power · $wood · $perks/${LUMBERJACKING_PERK_UNLOCKS.size} Perks"
        }
        SkillId.BLACKSMITHING -> {
            val tierLabel = when {
                lv >= 80 -> "Obsidian"
                lv >= 65 -> "Mithril"
                lv >= 45 -> "Steel"
                lv >= 20 -> "Iron"
                else -> "Copper"
            }
            "Tier: $tierLabel · +15% Skill: Superior Craft · +30%+: Minor Enchant"
        }
        SkillId.TAILORING -> {
            val tierLabel = when {
                lv >= 80 -> "Obsidian"
                lv >= 65 -> "Mithril"
                lv >= 35 -> "Yew"
                else -> "Oak & Hide"
            }
            "Tier: $tierLabel · +15% Skill: Superior Craft · +30%+: Minor Enchant"
        }
        SkillId.ALCHEMY -> {
            val flora = when {
                lv >= 80 -> "Astral Lotus"
                lv >= 65 -> "Embercap (Lotus @80)"
                lv >= 50 -> "Frostbloom (Embercap @65)"
                lv >= 30 -> "Silverleaf (Frostbloom @50)"
                lv >= 15 -> "Sunpetal (Silverleaf @30)"
                else -> "Moonleaf (Sunpetal @15)"
            }
            val perks = ALCHEMY_PERK_UNLOCKS.count { lv >= it.minSkill }
            val durBonus = (lv * 0.5).roundToInt() + if (lv >= 90) 35 else 0
            "Flora: $flora · +$durBonus% Elixir Dur · $perks/${ALCHEMY_PERK_UNLOCKS.size} Perks"
        }
        SkillId.COOKING ->
            "+${(lv * 0.4).roundToInt()}% Meal Recovery · +${(lv * 0.5).roundToInt()}% Feast Duration"
        SkillId.TINKERING -> {
            val lockBonus = (lv * 0.65).roundToInt()
            val savePick = min(55.0, lv * 0.55).roundToInt()
            "+$lockBonus% Lockpick Odds · $savePick% Pick Save · +${(lv * 0.4).roundToInt()}% Repair Quality"
        }
        SkillId.RUNECRAFT -> {
            val disc = (lv * 0.4).roundToInt()
            val tierTxt = when {
                lv >= 55 -> "Grand Runes"
                lv >= 25 -> "Adept Runes"
                else -> "Minor Runes"
            }
            "Free In-Pack Relic ID · $tierTxt · +$disc% Rune Etch Potency"
        }
        SkillId.MERCANTILE -> {
            val buyDisc = min(24.0, lv * 0.25).roundToInt()
            val sellBonus = min(35.0, lv * 0.35).roundToInt()
            "-$buyDisc% Buy Prices · +$sellBonus% Sell Value"
        }
        SkillId.TAMING ->
            "+${(lv * 0.45).roundToInt()}% Companion Power · ${String.format("%.1f", 1.2 + lv * 0.025)} HP/s Regen"
        SkillId.CARTOGRAPHY -> {
            val radius = getCartographyRevealRadius(lv)
            val senseRange = getCartographySecretSenseRange(lv)
            val findPct = (getCartographyTreasureChance(lv) * 100).roundToInt()
            "Reveal ${radius}t · Secret Sense ${senseRange}t · $findPct% Treasure & Event Odds"
        }
        SkillId.FISHING -> {
            val tier = when {
                lv >= 75 -> "IV (Master)"
                lv >= 50 -> "III (Artisan)"
                lv >= 25 -> "II (Journeyman)"
                else -> "I (Apprentice)"
            }
            val treasurePct = String.format("%.0f", 3.0 + lv * 0.14)
            val speedPct = (lv * 0.35).roundToInt()
            "Tier $tier · +$speedPct% Bite Speed · $treasurePct% Treasure & Map Odds"
        }
        SkillId.ATHLETICS -> {
            val carryBonus = (lv * 0.5).roundToInt()
            val stamSave = min(35.0, lv * 0.35).roundToInt()
            "+$carryBonus lb Carry Cap · -$stamSave% Dodge Cost · Softer Encumbrance"
        }
        SkillId.SURVIVAL -> {
            val decaySave = min(40.0, lv * 0.4).roundToInt()
            val trackRange = (12.0 + lv * 0.25).roundToInt()
            val lootPct = (lv * 0.45).roundToInt()
            "-$decaySave% Needs Decay · +$lootPct% Skinning Yield · Track ${trackRange}t"
        }
        SkillId.SUBTERFUGE -> computeSubterfugeMasterySummary(lv)
    }
}

enum class ResourceGroup { TREE, ORE, HERB }

fun isResourceNodeKind(kind: NodeKind): Boolean = kind in HARVEST_NODE_SPECS

fun isDecorativeNodeKind(kind: NodeKind): Boolean = when (kind) {
    NodeKind.DECOR_WELL,
    NodeKind.DECOR_FOUNTAIN,
    NodeKind.DECOR_SIGNPOST,
    NodeKind.DECOR_FLOWERBED,
    NodeKind.DECOR_PLANTER,
    NodeKind.DECOR_HEDGE,
    NodeKind.DECOR_SHADE_TREE,
    NodeKind.DECOR_BLOSSOM_TREE,
    NodeKind.DECOR_BANNER,
    NodeKind.DECOR_BENCH,
    NodeKind.DECOR_BARRELS,
    NodeKind.DECOR_TABLE,
    NodeKind.DECOR_RACK_WEAPONS,
    NodeKind.DECOR_ARMOR_STAND,
    NodeKind.DECOR_BOOKCASE,
    NodeKind.DECOR_CANDELABRA,
    NodeKind.DECOR_PILLAR,
    NodeKind.DECOR_BONES,
    NodeKind.DECOR_RUBBLE,
    NodeKind.DECOR_CRYSTAL,
    NodeKind.DECOR_CAULDRON,
    NodeKind.DECOR_RUG,
    NodeKind.DECOR_SCONCE,
    NodeKind.DECOR_PEW,
    NodeKind.DECOR_CRATES -> true
    else -> false
}

fun isWalkableDecorativeNodeKind(kind: NodeKind): Boolean = when (kind) {
    NodeKind.DECOR_FLOWERBED,
    NodeKind.DECOR_RUG,
    NodeKind.DECOR_BONES,
    NodeKind.DECOR_RUBBLE,
    NodeKind.DECOR_SCONCE -> true
    else -> false
}

fun getResourceGroup(kind: NodeKind): ResourceGroup? = when (HARVEST_NODE_SPECS[kind]?.skillId) {
    SkillId.LUMBERJACKING -> ResourceGroup.TREE
    SkillId.MINING -> ResourceGroup.ORE
    SkillId.ALCHEMY -> ResourceGroup.HERB
    else -> null
}

fun getResourceBaseRespawnSeconds(kind: NodeKind): Int =
    HARVEST_NODE_SPECS[kind]?.respawnBaseSec ?: 35

data class NodeDepletionPenalty(
    val baseSeconds: Int,
    val recoveryRate: Double,
    val effectiveSeconds: Int,
    val localSameType: Int,
    val zoneSameType: Int,
    val totalPressure: Double,
)

fun computeNodeDepletionPenalty(
    target: WorldNode,
    respawningNodes: Iterable<WorldNode>,
): NodeDepletionPenalty {
    val baseSeconds = getResourceBaseRespawnSeconds(target.kind)
    val targetGroup = getResourceGroup(target.kind) ?: return NodeDepletionPenalty(
        baseSeconds = baseSeconds,
        recoveryRate = 1.0,
        effectiveSeconds = baseSeconds,
        localSameType = 0,
        zoneSameType = 0,
        totalPressure = 0.0,
    )

    var localSameType = 0
    var localOtherResource = 0
    var zoneSameType = 0
    val localRadiusSq = 20.0 * 20.0

    for (other in respawningNodes) {
        if (other === target || other.respawnTimer <= 0.0) continue
        if (other.biome != target.biome) continue
        val otherGroup = getResourceGroup(other.kind) ?: continue

        val dx = other.x - target.x
        val dy = other.y - target.y
        val inLocalArea = (dx * dx + dy * dy) <= localRadiusSq

        if (otherGroup == targetGroup) {
            zoneSameType++
            if (inLocalArea) localSameType++
        } else if (inLocalArea) {
            localOtherResource++
        }
    }

    val localPressure = localSameType * 0.42 + localOtherResource * 0.16
    val zonePressure = max(0, zoneSameType - localSameType) * 0.08
    val totalPressure = min(5.0, localPressure + zonePressure)
    val recoveryRate = 1.0 / (1.0 + totalPressure)

    return NodeDepletionPenalty(
        baseSeconds = baseSeconds,
        recoveryRate = recoveryRate,
        effectiveSeconds = (baseSeconds / recoveryRate).roundToInt(),
        localSameType = localSameType,
        zoneSameType = zoneSameType,
        totalPressure = totalPressure,
    )
}

data class ReputationTitle(val label: String, val colorHex: String)

fun getReputationTitle(rep: Int): ReputationTitle = when {
    rep >= 100 -> ReputationTitle("Paragon", "#34d399")
    rep >= 40 -> ReputationTitle("Renowned", "#6ee7b7")
    rep >= 10 -> ReputationTitle("Respected", "#86efac")
    rep <= -100 -> ReputationTitle("Dreaded", "#ef4444")
    rep <= -40 -> ReputationTitle("Notorious", "#f87171")
    rep <= -10 -> ReputationTitle("Disreputable", "#fb923c")
    else -> ReputationTitle("Neutral", "#a1a1aa")
}

data class CivicReputationPerks(
    val standingLabel: String,
    val civicTitle: String?,
    val colorHex: String,
    val buyPriceModifier: Double,
    val sellPriceModifier: Double,
    val freeInnStays: Boolean,
    val freeMinstrel: Boolean,
    val isWanted: Boolean,
    val restitutionFineGold: Int,
    val summary: String,
) {
    val freeMinstrelSongs: Boolean get() = freeMinstrel
    val summaryLine: String get() = summary
}

fun computeCivicRestitutionFine(reputation: Int): Int {
    if (reputation > -10) return 0
    val raw = (kotlin.math.abs(reputation) * 2).coerceIn(30, 220)
    return ((raw + 2) / 5) * 5
}

fun getCivicReputationPerks(reputation: Int): CivicReputationPerks {
    val repTitle = getReputationTitle(reputation)
    return when {
        reputation >= 100 -> CivicReputationPerks(
            standingLabel = repTitle.label,
            civicTitle = "Paragon of the Accord",
            colorHex = repTitle.colorHex,
            buyPriceModifier = -0.20,
            sellPriceModifier = 0.15,
            freeInnStays = true,
            freeMinstrel = true,
            isWanted = false,
            restitutionFineGold = 0,
            summary = "20% merchant discount · +15% sell prices · Free tavern & shelter stays · Free minstrel ballads",
        )
        reputation >= 40 -> CivicReputationPerks(
            standingLabel = repTitle.label,
            civicTitle = "Chartered Warden",
            colorHex = repTitle.colorHex,
            buyPriceModifier = -0.12,
            sellPriceModifier = 0.10,
            freeInnStays = true,
            freeMinstrel = true,
            isWanted = false,
            restitutionFineGold = 0,
            summary = "12% merchant discount · +10% sell prices · Free tavern & shelter stays · Free minstrel ballads",
        )
        reputation >= 10 -> CivicReputationPerks(
            standingLabel = repTitle.label,
            civicTitle = "Friend of the Watch",
            colorHex = repTitle.colorHex,
            buyPriceModifier = -0.05,
            sellPriceModifier = 0.05,
            freeInnStays = true,
            freeMinstrel = false,
            isWanted = false,
            restitutionFineGold = 0,
            summary = "5% merchant discount · +5% sell prices · Free tavern & shelter stays",
        )
        reputation <= -100 -> CivicReputationPerks(
            standingLabel = repTitle.label,
            civicTitle = null,
            colorHex = repTitle.colorHex,
            buyPriceModifier = 0.25,
            sellPriceModifier = -0.15,
            freeInnStays = false,
            freeMinstrel = false,
            isWanted = true,
            restitutionFineGold = computeCivicRestitutionFine(reputation),
            summary = "+25% merchant markup · -15% sell prices · Watch guards demand restitution",
        )
        reputation <= -40 -> CivicReputationPerks(
            standingLabel = repTitle.label,
            civicTitle = null,
            colorHex = repTitle.colorHex,
            buyPriceModifier = 0.18,
            sellPriceModifier = -0.10,
            freeInnStays = false,
            freeMinstrel = false,
            isWanted = true,
            restitutionFineGold = computeCivicRestitutionFine(reputation),
            summary = "+18% merchant markup · -10% sell prices · Watch guards issue fines",
        )
        reputation <= -10 -> CivicReputationPerks(
            standingLabel = repTitle.label,
            civicTitle = null,
            colorHex = repTitle.colorHex,
            buyPriceModifier = 0.12,
            sellPriceModifier = -0.05,
            freeInnStays = false,
            freeMinstrel = false,
            isWanted = true,
            restitutionFineGold = computeCivicRestitutionFine(reputation),
            summary = "+12% merchant markup · -5% sell prices · Pay watch fine to restore standing",
        )
        else -> CivicReputationPerks(
            standingLabel = repTitle.label,
            civicTitle = null,
            colorHex = repTitle.colorHex,
            buyPriceModifier = 0.0,
            sellPriceModifier = 0.0,
            freeInnStays = false,
            freeMinstrel = false,
            isWanted = false,
            restitutionFineGold = 0,
            summary = "Standard Valenford prices · Reach +10 Reputation (Respected) for Friend of the Watch & free inn stays",
        )
    }
}

data class FameTier(
    val min: Int,
    val label: String,
    val colorHex: String,
    val description: String,
)

val FAME_TIERS: List<FameTier> = listOf(
    FameTier(0, "Utterly Unknown", "#8f96a3", "No one beyond your own shadow knows your name."),
    FameTier(15, "Vaguely Rumored", "#cbd5e1", "A few road wardens and tavern-keepers have heard whispers."),
    FameTier(50, "Locally Known", "#a7f3d0", "Townsfolk and nearby traders recognize you on sight."),
    FameTier(120, "Noted Wanderer", "#93c5fd", "Stories of your deeds circulate along the frontier roads."),
    FameTier(250, "Talk of the Realm", "#38bdf8", "Bards and merchants speak your name from hearth to market."),
    FameTier(450, "Celebrated Name", "#c084fc", "Your exploits are recounted across every stronghold and ward."),
    FameTier(750, "Storied Legend", "#fbbf24", "Songs of your triumphs echo through distant mountain passes."),
    FameTier(1200, "Known Throughout All the Lands", "#f59e0b", "Your name is spoken in every corner of the realm."),
)

const val MAX_FAME_SCALE = 1200

data class FameInfo(
    val fame: Int,
    val tierIndex: Int,
    val label: String,
    val colorHex: String,
    val description: String,
    val tierMin: Int,
    val nextTierMin: Int?,
    val nextTierLabel: String?,
    val tierProgress: Double,
    val scaleProgress: Double,
)

fun getFameInfo(fame: Int): FameInfo {
    val safeFame = max(0, fame)
    var idx = 0
    for (i in FAME_TIERS.indices.reversed()) {
        if (safeFame >= FAME_TIERS[i].min) {
            idx = i
            break
        }
    }
    val current = FAME_TIERS[idx]
    val next = FAME_TIERS.getOrNull(idx + 1)
    val tierProgress = if (next != null) {
        ((safeFame - current.min).toDouble() / (next.min - current.min)).coerceIn(0.0, 1.0)
    } else {
        1.0
    }
    val maxStep = max(1, FAME_TIERS.size - 1)
    val scaleProgress = if (next != null) {
        ((idx + tierProgress) / maxStep).coerceIn(0.0, 1.0)
    } else {
        1.0
    }
    return FameInfo(
        fame = safeFame,
        tierIndex = idx,
        label = current.label,
        colorHex = current.colorHex,
        description = current.description,
        tierMin = current.min,
        nextTierMin = next?.min,
        nextTierLabel = next?.label,
        tierProgress = tierProgress,
        scaleProgress = scaleProgress,
    )
}

fun getFameGainForKill(alignment: Alignment, kindOrRole: String, isBoss: Boolean = false): Int {
    if (isBoss) return 40
    if (kindOrRole == "Mayor" || kindOrRole == "BanditChief") return 25
    if (kindOrRole in setOf("Blacksmith", "Ranger", "Healer", "Alchemist", "Merchant", "Hermit")) return 15
    if (kindOrRole == "golem" || kindOrRole == "ash_wyvern") return 8
    if (kindOrRole in setOf("thorn_sprite", "gloom_stalker", "tide_drake", "ember_salamander")) return 6
    if (alignment == Alignment.EVIL) return 5
    if (kindOrRole in setOf("hare", "seabird", "lumimoth", "moss_turtle")) return 1
    return 3
}

fun getEnemyAlignment(enemy: Enemy): Alignment {
    enemy.alignment?.let { return it }
    return when (enemy.disposition) {
        CreatureDisposition.FRIENDLY -> Alignment.GOOD
        CreatureDisposition.NEUTRAL -> Alignment.NEUTRAL
        else -> Alignment.EVIL
    }
}

fun getNpcAlignment(npc: NPC): Alignment {
    npc.alignment?.let { return it }
    return when (npc.role) {
        NpcRole.BANDIT_CHIEF -> Alignment.EVIL
        NpcRole.HERMIT -> Alignment.NEUTRAL
        else -> Alignment.GOOD
    }
}

fun getReputationDeltaForKill(alignment: Alignment, kindOrRole: String, isBoss: Boolean = false): Int {
    if (alignment == Alignment.NEUTRAL) return 0
    if (alignment == Alignment.GOOD) {
        return when (kindOrRole) {
            "Mayor" -> -25
            "Blacksmith", "Ranger" -> -20
            "Healer", "Scout" -> -18
            "Merchant", "Alchemist", "Herald", "Scholar" -> -15
            "star_fawn", "lantern_wisp", "lumimoth", "jelly_wisp" -> -8
            else -> -5
        }
    }
    if (isBoss) return 35
    if (kindOrRole == "BanditChief") return 20
    if (kindOrRole == "golem" || kindOrRole == "ash_wyvern") return 8
    if (kindOrRole == "thorn_sprite" || kindOrRole == "gloom_stalker") return 6
    return 5
}

fun ensureNpcCombatStats(npc: NPC) {
    if (npc.maxHp != null && npc.hp != null) return
    when (npc.role) {
        NpcRole.BANDIT_CHIEF -> {
            npc.maxHp = 135.0; npc.damage = 16.0; npc.speed = 2.65
            npc.aggroRange = 9.0; npc.attackRange = 1.55
            npc.goldDrop = 35 to 65
            npc.lootTable = listOf("dwarven_coal", "iron_ingot", "steel_ingot", "healing_potion")
        }
        NpcRole.BLACKSMITH -> {
            npc.maxHp = 130.0; npc.damage = 16.0; npc.speed = 2.4
            npc.aggroRange = 7.0; npc.attackRange = 1.5
            npc.goldDrop = 24 to 48
            npc.lootTable = listOf("steel_ingot", "iron_ingot", "copper_ingot")
        }
        NpcRole.RANGER, NpcRole.SCOUT -> {
            npc.maxHp = 120.0; npc.damage = 15.0; npc.speed = 2.75
            npc.aggroRange = 9.0; npc.attackRange = 5.8
            npc.goldDrop = 22 to 42
            npc.lootTable = listOf("cured_hide", "healing_potion", "trail_rations")
        }
        NpcRole.HERMIT -> {
            npc.maxHp = 115.0; npc.damage = 14.0; npc.speed = 2.3
            npc.aggroRange = 7.0; npc.attackRange = 1.5
            npc.goldDrop = 18 to 36
            npc.lootTable = listOf("obsidian_shard", "iron_ingot", "healing_potion")
        }
        NpcRole.MAYOR -> {
            npc.maxHp = 85.0; npc.damage = 10.0; npc.speed = 2.2
            npc.aggroRange = 7.0; npc.attackRange = 1.45
            npc.goldDrop = 45 to 85
            npc.lootTable = listOf("tax_ledger", "healing_potion", "spiced_cider")
        }
        NpcRole.ALCHEMIST, NpcRole.SCHOLAR -> {
            npc.maxHp = 85.0; npc.damage = 12.0; npc.speed = 2.3
            npc.aggroRange = 8.0; npc.attackRange = 5.4
            npc.goldDrop = 20 to 38
            npc.lootTable = listOf("healing_potion", "mana_potion", "arcane_herb")
        }
        NpcRole.MERCHANT -> {
            npc.maxHp = 95.0; npc.damage = 12.0; npc.speed = 2.4
            npc.aggroRange = 7.0; npc.attackRange = 1.5
            npc.goldDrop = 30 to 58
            npc.lootTable = listOf("trail_rations", "spring_waterskin", "iron_ingot")
        }
        NpcRole.HERALD -> {
            npc.maxHp = 95.0; npc.damage = 11.0; npc.speed = 2.4
            npc.aggroRange = 7.0; npc.attackRange = 1.5
            npc.goldDrop = 15 to 32
            npc.lootTable = listOf("hearth_bread", "spring_waterskin", "trail_rations")
        }
        NpcRole.HEALER -> {
            npc.maxHp = 90.0; npc.damage = 10.0; npc.speed = 2.35
            npc.aggroRange = 8.0; npc.attackRange = 5.0
            npc.goldDrop = 12 to 24
            npc.lootTable = listOf("healing_potion", "bandage", "arcane_herb")
        }
        NpcRole.INNKEEPER, NpcRole.ARTISAN, NpcRole.ANGLER, NpcRole.MINSTREL -> {
            npc.maxHp = 95.0; npc.damage = 11.0; npc.speed = 2.35
            npc.aggroRange = 7.0; npc.attackRange = 1.5
            npc.goldDrop = 18 to 36
            npc.lootTable = listOf("hearth_bread", "spiced_cider", "cured_hide")
        }
        NpcRole.GUARD -> {
            npc.maxHp = 130.0; npc.damage = 16.0; npc.speed = 2.65
            npc.aggroRange = 9.0; npc.attackRange = 1.6
            npc.goldDrop = 24 to 44
            npc.lootTable = listOf("iron_ingot", "healing_potion", "trail_rations")
        }
        NpcRole.FESTIVAL_STEWARD -> {
            npc.maxHp = 95.0; npc.damage = 11.0; npc.speed = 2.4
            npc.aggroRange = 7.0; npc.attackRange = 1.5
            npc.goldDrop = 20 to 40
            npc.lootTable = listOf("hearth_bread", "spiced_cider", "wild_berries")
        }
        NpcRole.ARENA_MASTER -> {
            npc.maxHp = 155.0; npc.damage = 19.0; npc.speed = 2.6
            npc.aggroRange = 9.0; npc.attackRange = 1.7
            npc.goldDrop = 32 to 60
            npc.lootTable = listOf("steel_ingot", "healing_potion", "repair_kit")
        }
        NpcRole.FENCE -> {
            npc.maxHp = 115.0; npc.damage = 15.0; npc.speed = 2.75
            npc.aggroRange = 8.0; npc.attackRange = 1.6
            npc.goldDrop = 40 to 85
            npc.lootTable = listOf(SMOKE_PELLET_TEMPLATE_ID, "lockpick", "gem_jade")
        }
    }
    npc.hp = npc.maxHp
    npc.dead = false
    npc.provoked = false
    npc.hitFlash = 0.0
    npc.attackCooldown = 0.0
    npc.windupTimer = 0.0
    npc.respawnTimer = 0.0
    npc.walkCycle = 0.0
    npc.aiState = AiState.IDLE
}
