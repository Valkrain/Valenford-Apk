package com.example.game.data

import com.example.game.model.*
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.random.Random

private fun round1(v: Double): Double = (v * 10.0).roundToInt() / 10.0
private fun round2(v: Double): Double = (v * 100.0).roundToInt() / 100.0

val CREATURE_DEFINITIONS: Map<EnemyKind, CreatureTamingSpec> = mapOf(
    EnemyKind.BANDIT to CreatureTamingSpec(
        EnemyKind.BANDIT, "Bandit Marauder", isHuman = true, tameable = false, minTaming = 999.0,
        rarityLabel = CreatureRarity.COMMON, companionRole = CompanionRole.MELEE,
        loreHint = "Human brigands cannot be tamed as animal companions.",
    ),
    EnemyKind.BANDIT_ARCHER to CreatureTamingSpec(
        EnemyKind.BANDIT_ARCHER, "Bandit Marksman", isHuman = true, tameable = false,
        isRanged = true, projectileColor = "#f59e0b", minTaming = 999.0,
        rarityLabel = CreatureRarity.COMMON, companionRole = CompanionRole.RANGED,
        loreHint = "Human archers cannot be tamed as animal companions.",
    ),
    EnemyKind.HARE to CreatureTamingSpec(
        EnemyKind.HARE, "Meadow Hare", isHuman = false, tameable = true, minTaming = 0.0,
        rarityLabel = CreatureRarity.COMMON, companionRole = CompanionRole.SUPPORT,
        loreHint = "Gentle starter companion. Easily calmed with patience alone.",
    ),
    EnemyKind.SEABIRD to CreatureTamingSpec(
        EnemyKind.SEABIRD, "Coastal Gull", isHuman = false, tameable = true, minTaming = 5.0,
        rarityLabel = CreatureRarity.COMMON, companionRole = CompanionRole.SUPPORT,
        loreHint = "Quick coastal scout that swoops beside travelers.",
    ),
    EnemyKind.MOSS_TURTLE to CreatureTamingSpec(
        EnemyKind.MOSS_TURTLE, "Mossback Turtle", isHuman = false, tameable = true, minTaming = 10.0,
        rarityLabel = CreatureRarity.COMMON, companionRole = CompanionRole.MELEE,
        loreHint = "Sturdy shelled companion that shrugs off early skirmishes.",
    ),
    EnemyKind.FOX to CreatureTamingSpec(
        EnemyKind.FOX, "Red Fox", isHuman = false, tameable = true, minTaming = 14.0,
        rarityLabel = CreatureRarity.COMMON, companionRole = CompanionRole.MELEE,
        loreHint = "Nimble woodland hunter loyal once earned.",
    ),
    EnemyKind.CRAB to CreatureTamingSpec(
        EnemyKind.CRAB, "Reef Pinchcrab", isHuman = false, tameable = true, minTaming = 18.0,
        rarityLabel = CreatureRarity.COMMON, companionRole = CompanionRole.MELEE,
        loreHint = "Snapping tidepool crustacean with armored claws.",
    ),
    EnemyKind.STAG to CreatureTamingSpec(
        EnemyKind.STAG, "Sylvan Stag", isHuman = false, tameable = true, minTaming = 22.0,
        requiredItem = TameItemRequirement("wild_berries", 2, consume = true),
        rarityLabel = CreatureRarity.WILD, companionRole = CompanionRole.MELEE,
        loreHint = "Proud antlered guardian coaxed with fresh Wild Berries.",
    ),
    EnemyKind.RAM to CreatureTamingSpec(
        EnemyKind.RAM, "Craghorn Ram", isHuman = false, tameable = true, minTaming = 25.0,
        supplementalSkills = listOf(SkillRequirement(SkillId.TACTICS, 15.0)),
        requiredItem = TameItemRequirement("taming_treat", 1, consume = true),
        rarityLabel = CreatureRarity.WILD, companionRole = CompanionRole.MELEE,
        loreHint = "Headstrong mountain charger; respects firm tactics and a Savory Beast Treat.",
    ),
    EnemyKind.BOAR to CreatureTamingSpec(
        EnemyKind.BOAR, "Tusked Boar", isHuman = false, tameable = true, minTaming = 30.0,
        supplementalSkills = listOf(SkillRequirement(SkillId.TACTICS, 18.0)),
        requiredItem = TameItemRequirement("taming_treat", 1, consume = true),
        rarityLabel = CreatureRarity.WILD, companionRole = CompanionRole.MELEE,
        loreHint = "Fierce charging brawler drawn by Savory Beast Treats.",
    ),
    EnemyKind.WOLF to CreatureTamingSpec(
        EnemyKind.WOLF, "Timber Wolf", isHuman = false, tameable = true, minTaming = 35.0,
        supplementalSkills = listOf(SkillRequirement(SkillId.TACTICS, 20.0)),
        requiredItem = TameItemRequirement("taming_treat", 1, consume = true),
        rarityLabel = CreatureRarity.WILD, companionRole = CompanionRole.MELEE,
        loreHint = "Pack predator that respects tactical command and a Savory Beast Treat.",
    ),
    EnemyKind.LUMIMOTH to CreatureTamingSpec(
        EnemyKind.LUMIMOTH, "Lumimoth", isHuman = false, tameable = true, minTaming = 12.0,
        supplementalSkills = listOf(SkillRequirement(SkillId.MAGERY, 8.0)),
        rarityLabel = CreatureRarity.WILD, companionRole = CompanionRole.SUPPORT,
        loreHint = "Luminous twilight moth attuned to gentle arcane resonance.",
    ),
    EnemyKind.JELLY_WISP to CreatureTamingSpec(
        EnemyKind.JELLY_WISP, "Aether Jelly", isHuman = false, tameable = true, minTaming = 28.0,
        supplementalSkills = listOf(SkillRequirement(SkillId.MAGERY, 15.0)),
        requiredItem = TameItemRequirement("arcane_herb", 1, consume = true),
        rarityLabel = CreatureRarity.WILD, companionRole = CompanionRole.SUPPORT,
        loreHint = "Floating coastal spirit soothed by Moonleaf Herb.",
    ),
    EnemyKind.LANTERN_WISP to CreatureTamingSpec(
        EnemyKind.LANTERN_WISP, "Lantern Wisp", isHuman = false, tameable = true, minTaming = 32.0,
        supplementalSkills = listOf(SkillRequirement(SkillId.MAGERY, 20.0)),
        requiredItem = TameItemRequirement("arcane_herb", 1, consume = true),
        rarityLabel = CreatureRarity.RARE, companionRole = CompanionRole.SUPPORT,
        loreHint = "Wandering forest sprite lured by Moonleaf Herb.",
    ),
    EnemyKind.STAR_FAWN to CreatureTamingSpec(
        EnemyKind.STAR_FAWN, "Starlight Fawn", isHuman = false, tameable = true, minTaming = 40.0,
        supplementalSkills = listOf(SkillRequirement(SkillId.MAGERY, 25.0)),
        requiredItem = TameItemRequirement("arcane_herb", 2, consume = true),
        rarityLabel = CreatureRarity.RARE, companionRole = CompanionRole.SUPPORT,
        loreHint = "Celestial stag-kin requiring pure arcane affinity and Moonleaf Herbs.",
    ),
    EnemyKind.TIDE_DRAKE to CreatureTamingSpec(
        EnemyKind.TIDE_DRAKE, "Tidepool Drake", isHuman = false, tameable = true,
        isRanged = true, projectileColor = "#38bdf8", minTaming = 46.0,
        supplementalSkills = listOf(SkillRequirement(SkillId.TACTICS, 28.0)),
        requiredItem = TameItemRequirement("silken_snare", 1, consume = true),
        weakenBelowRatio = 0.65,
        rarityLabel = CreatureRarity.RARE, companionRole = CompanionRole.RANGED,
        loreHint = "Spits pressurized brine bolts. Weaken and secure with a Silken Beast Snare.",
    ),
    EnemyKind.CRYSTAL_FOX to CreatureTamingSpec(
        EnemyKind.CRYSTAL_FOX, "Crystal Vulpine", isHuman = false, tameable = true,
        isRanged = true, projectileColor = "#67e8f9", minTaming = 52.0,
        supplementalSkills = listOf(SkillRequirement(SkillId.MAGERY, 35.0)),
        requiredItem = TameItemRequirement("mithril_ore", 1, consume = true),
        rarityLabel = CreatureRarity.RARE, companionRole = CompanionRole.RANGED,
        loreHint = "Fires prismatic shards; craves raw Mithril Ore and arcane focus.",
    ),
    EnemyKind.THORN_SPRITE to CreatureTamingSpec(
        EnemyKind.THORN_SPRITE, "Thornbound Bramble", isHuman = false, tameable = true, minTaming = 54.0,
        supplementalSkills = listOf(SkillRequirement(SkillId.LUMBERJACKING, 30.0), SkillRequirement(SkillId.MAGERY, 25.0)),
        requiredItem = TameItemRequirement("rune_tether", 1, consume = true),
        rarityLabel = CreatureRarity.RARE, companionRole = CompanionRole.MELEE,
        loreHint = "Living briar guardian tamed via woodland lore, Magery, and a Runed Binding Sigil.",
    ),
    EnemyKind.EMBER_SALAMANDER to CreatureTamingSpec(
        EnemyKind.EMBER_SALAMANDER, "Ember Salamander", isHuman = false, tameable = true,
        isRanged = true, projectileColor = "#fb923c", minTaming = 58.0,
        supplementalSkills = listOf(SkillRequirement(SkillId.MINING, 30.0)),
        requiredItem = TameItemRequirement("ember_lure", 1, consume = true),
        weakenBelowRatio = 0.65,
        rarityLabel = CreatureRarity.RARE, companionRole = CompanionRole.RANGED,
        loreHint = "Volcanic fire-spitter calmed with an Ember-Spice Lure after weakening.",
    ),
    EnemyKind.SKELETON to CreatureTamingSpec(
        EnemyKind.SKELETON, "Risen Skeleton", isHuman = false, tameable = true, minTaming = 62.0,
        supplementalSkills = listOf(SkillRequirement(SkillId.MAGERY, 42.0)),
        requiredItem = TameItemRequirement("rune_tether", 1, consume = true),
        weakenBelowRatio = 0.6,
        rarityLabel = CreatureRarity.RARE, companionRole = CompanionRole.MELEE,
        loreHint = "Animate bone warrior bound back to service using Magery and a Runed Binding Sigil.",
    ),
    EnemyKind.GLOOM_STALKER to CreatureTamingSpec(
        EnemyKind.GLOOM_STALKER, "Gloom Stalker", isHuman = false, tameable = true, minTaming = 68.0,
        supplementalSkills = listOf(SkillRequirement(SkillId.MAGERY, 45.0), SkillRequirement(SkillId.TACTICS, 35.0)),
        requiredItem = TameItemRequirement("rune_tether", 1, consume = true),
        weakenBelowRatio = 0.55,
        rarityLabel = CreatureRarity.MYTHIC, companionRole = CompanionRole.MELEE,
        loreHint = "Shadow-realm prowler demanding strong Magery, Tactics, and a Runed Binding Sigil.",
    ),
    EnemyKind.ASH_WYVERN to CreatureTamingSpec(
        EnemyKind.ASH_WYVERN, "Ashwing Wyvern", isHuman = false, tameable = true,
        isRanged = true, projectileColor = "#f97316", minTaming = 75.0,
        supplementalSkills = listOf(SkillRequirement(SkillId.SWORDSMANSHIP, 50.0), SkillRequirement(SkillId.TACTICS, 45.0)),
        requiredItem = TameItemRequirement("ember_lure", 1, consume = true),
        weakenBelowRatio = 0.5,
        rarityLabel = CreatureRarity.MYTHIC, companionRole = CompanionRole.RANGED,
        loreHint = "Apex cinder-drake. Prove martial prowess, weaken below 50% HP, and offer an Ember-Spice Lure.",
    ),
    EnemyKind.GOLEM to CreatureTamingSpec(
        EnemyKind.GOLEM, "Runed Stone Golem", isHuman = false, tameable = true, minTaming = 78.0,
        supplementalSkills = listOf(SkillRequirement(SkillId.MINING, 55.0), SkillRequirement(SkillId.BLACKSMITHING, 45.0)),
        requiredItem = TameItemRequirement("mithril_ingot", 1, consume = true),
        weakenBelowRatio = 0.5,
        rarityLabel = CreatureRarity.MYTHIC, companionRole = CompanionRole.MELEE,
        loreHint = "Ancient forge colossus. Re-key its rune core with a Mithril Ingot once battered.",
    ),
    EnemyKind.LICH_LORD to CreatureTamingSpec(
        EnemyKind.LICH_LORD, "Lich Lord", isHuman = false, tameable = true,
        isRanged = true, projectileColor = "#c084fc", minTaming = 85.0,
        supplementalSkills = listOf(SkillRequirement(SkillId.MAGERY, 70.0), SkillRequirement(SkillId.TACTICS, 55.0)),
        requiredItem = TameItemRequirement("soul_seal", 1, consume = true),
        weakenBelowRatio = 0.35,
        rarityLabel = CreatureRarity.APEX, companionRole = CompanionRole.RANGED,
        loreHint = "Sovereign necromancer. Shatter below 35% HP and bind with a Sovereign Soul-Seal.",
    ),
)

val TAMEABLE_CREATURE_SPECS: List<CreatureTamingSpec> =
    CREATURE_DEFINITIONS.values.filter { it.tameable && !it.isHuman }.sortedBy { it.minTaming }

fun isHumanCreatureKind(kind: EnemyKind): Boolean =
    CREATURE_DEFINITIONS[kind]?.isHuman ?: (kind == EnemyKind.BANDIT || kind == EnemyKind.BANDIT_ARCHER)

fun getCreatureTamingSpec(enemy: Enemy): CreatureTamingSpec =
    CREATURE_DEFINITIONS.getValue(enemy.kind)

fun getCreatureTamingSpec(kind: EnemyKind): CreatureTamingSpec =
    CREATURE_DEFINITIONS.getValue(kind)

data class TamingCheckResult(
    val canAttempt: Boolean,
    val spec: CreatureTamingSpec,
    val missingReasons: List<String>,
    val shortTag: String,
    val successChance: Double,
)

fun evaluateTamingAttempt(enemy: Enemy, player: PlayerState): TamingCheckResult {
    val spec = getCreatureTamingSpec(enemy)
    val missing = mutableListOf<String>()
    var shortTag = "Ready"

    if (spec.isHuman || !spec.tameable) {
        return TamingCheckResult(false, spec, listOf("Humans cannot be tamed."), "Human (Untameable)", 0.0)
    }

    val playerTaming = player.skills[SkillId.TAMING] ?: 0.0
    if (playerTaming < spec.minTaming) {
        missing += "Taming ${spec.minTaming.toInt()} (have ${String.format("%.1f", playerTaming)})"
        if (shortTag == "Ready") shortTag = "Need Taming ${spec.minTaming.toInt()}"
    }

    for (req in spec.supplementalSkills) {
        val value = player.skills[req.skill] ?: 0.0
        if (value < req.min) {
            val sName = getSkillDisplayName(req.skill)
            missing += "$sName ${req.min.toInt()} (have ${String.format("%.1f", value)})"
            if (shortTag == "Ready") shortTag = "Need $sName ${req.min.toInt()}"
        }
    }

    spec.requiredItem?.let { reqItem ->
        val owned = player.inventory.filter { it.templateId == reqItem.templateId }.sumOf { it.quantity }
        if (owned < reqItem.quantity) {
            val iName = getItemDisplayName(reqItem.templateId)
            missing += "${reqItem.quantity}x $iName"
            if (shortTag == "Ready") shortTag = "Need $iName"
        }
    }

    val hpRatio = if (enemy.maxHp > 0.0) enemy.hp / enemy.maxHp else 1.0
    spec.weakenBelowRatio?.let { threshold ->
        if (hpRatio > threshold) {
            val pct = (threshold * 100.0).roundToInt()
            missing += "Weaken below $pct% HP (now ${(hpRatio * 100.0).roundToInt()}%)"
            if (shortTag == "Ready") shortTag = "Weaken <$pct% HP"
        }
    }

    val skillMargin = max(0.0, playerTaming - spec.minTaming)
    val baseChance = when {
        spec.minTaming <= 15.0 -> 0.78
        spec.minTaming <= 40.0 -> 0.64
        else -> 0.52
    }
    val hpBonus = (1.0 - hpRatio.coerceIn(0.0, 1.0)) * 0.25
    val successChance = (baseChance + skillMargin * 0.012 + hpBonus).coerceIn(0.45, 0.98)

    return TamingCheckResult(missing.isEmpty(), spec, missing, shortTag, successChance)
}

fun createCompanionFromEnemy(
    enemy: Enemy,
    tamingLevel: Double,
    zoneId: BiomeId,
): TamedCompanion {
    val spec = getCreatureTamingSpec(enemy)
    val scaleMult = 1.0 + max(0.0, tamingLevel - spec.minTaming) * 0.006
    val baseHp = max(45.0, (enemy.maxHp * 1.15 * scaleMult).roundToInt().toDouble())
    val baseDamage = when {
        enemy.damage > 0.0 -> max(4.0, (enemy.damage * 0.92 * scaleMult).roundToInt().toDouble())
        spec.companionRole == CompanionRole.SUPPORT -> max(3.0, (4.0 + tamingLevel * 0.08).roundToInt().toDouble())
        else -> 6.0
    }

    return TamedCompanion(
        id = "comp_${enemy.kind.wire}_${System.currentTimeMillis()}_${Random.nextInt(1000, 9999)}",
        kind = enemy.kind,
        name = enemy.name,
        x = enemy.x,
        y = enemy.y,
        facing = enemy.facing,
        hp = baseHp,
        maxHp = baseHp,
        damage = baseDamage,
        speed = max(2.9, enemy.speed * 1.08),
        attackRange = if (spec.isRanged) max(4.8, enemy.attackRange) else max(1.5, enemy.attackRange),
        attackCooldown = 0.0,
        stance = CompanionStance.ASSIST,
        active = true,
        isBoss = enemy.isBoss,
        rarityLabel = spec.rarityLabel,
        companionRole = spec.companionRole,
        isRanged = spec.isRanged,
        projectileColor = spec.projectileColor,
        tamedAtZone = zoneId,
        tameCount = 1,
        upgradeCount = 0,
        baseMaxHp = baseHp,
        baseDamage = baseDamage,
        level = 1,
        xp = 0.0,
    )
}

fun getDuplicateTameUpgradeChance(existing: TamedCompanion, tamingSkill: Double): Double {
    val raw = 0.52 + min(0.38, max(0.0, tamingSkill) * 0.0038) - existing.upgradeCount * 0.035
    return raw.coerceIn(0.25, 0.92)
}

data class DuplicateTameResult(
    val upgraded: Boolean,
    val hpGain: Double,
    val dmgGain: Double,
    val spdGain: Double,
    val upgradeChance: Double,
    val tameCount: Int,
    val upgradeCount: Int,
)

fun applyDuplicateTameTraining(existing: TamedCompanion, tamingSkill: Double): DuplicateTameResult {
    val prevTameCount = existing.tameCount
    val upgrades = existing.upgradeCount
    val baseHp = existing.baseMaxHp ?: existing.maxHp
    val baseDmg = existing.baseDamage ?: existing.damage
    existing.tameCount = prevTameCount + 1

    val upgradeChance = getDuplicateTameUpgradeChance(existing, tamingSkill)
    val upgraded = Random.nextDouble() < upgradeChance

    if (upgraded) {
        val hpGain = max(5.0, (baseHp * 0.09).roundToInt().toDouble())
        val dmgGain = if (upgrades % 2 == 0 || baseDmg >= 12.0) max(1.0, (baseDmg * 0.09).roundToInt().toDouble()) else 1.0
        val spdGain = if (existing.bonusSpeed < 1.2 && upgrades % 3 == 2) 0.15 else 0.0

        existing.maxHp += hpGain
        existing.hp = min(existing.maxHp, existing.hp + hpGain + (existing.maxHp * 0.2).roundToInt())
        existing.damage += dmgGain
        if (spdGain > 0.0) existing.speed = round2(existing.speed + spdGain)
        existing.upgradeCount = upgrades + 1
        existing.bonusHp += hpGain
        existing.bonusDamage += dmgGain
        existing.bonusSpeed = round2(existing.bonusSpeed + spdGain)

        return DuplicateTameResult(true, hpGain, dmgGain, spdGain, upgradeChance, existing.tameCount, existing.upgradeCount)
    }

    existing.hp = min(existing.maxHp, existing.hp + max(6.0, (existing.maxHp * 0.15).roundToInt().toDouble()))
    return DuplicateTameResult(false, 0.0, 0.0, 0.0, upgradeChance, existing.tameCount, upgrades)
}

data class CompanionPlayerBonus(
    val damageBonus: Int,
    val armorBonus: Int,
    val magicBonus: Int,
    val critBonus: Double,
    val hpRegenBonus: Double,
    val mpRegenBonus: Double,
    val carryBonusLb: Int,
    val summary: String,
)

fun getCompanionPlayerBonuses(comp: TamedCompanion?): CompanionPlayerBonus {
    if (comp == null) return CompanionPlayerBonus(0, 0, 0, 0.0, 0.0, 0.0, 0, "None")
    val lv = max(1, comp.level)
    return when (comp.companionRole) {
        CompanionRole.RANGED -> {
            val dmg = 1 + floor(lv * 0.75).toInt()
            val mag = 1 + floor(lv * 0.85).toInt()
            val crit = min(0.12, round2((1 + floor(lv * 0.65).toInt()) * 0.01))
            val carry = 6 + lv
            CompanionPlayerBonus(
                dmg, floor(lv * 0.35).toInt(), mag, crit, 0.0, round2(0.15 + lv * 0.12), carry,
                "+$dmg DMG · +$mag MAG · +${(crit * 100).roundToInt()}% CRIT · +$carry lb",
            )
        }
        CompanionRole.SUPPORT -> {
            val arm = 1 + floor(lv * 0.75).toInt()
            val mag = 1 + floor(lv * 0.85).toInt()
            val hpReg = round2(0.35 + lv * 0.25)
            val mpReg = round2(0.4 + lv * 0.28)
            val carry = 8 + lv * 2
            CompanionPlayerBonus(
                floor(lv * 0.45).toInt(), arm, mag,
                min(0.08, round2(floor(lv * 0.4).toInt() * 0.01)),
                hpReg, mpReg, carry,
                "+$arm ARM · +$mag MAG · +$hpReg/s Regen · +$carry lb",
            )
        }
        CompanionRole.MELEE -> {
            val dmg = 1 + floor(lv * 0.9).toInt()
            val arm = 1 + floor(lv * 0.65).toInt()
            val crit = min(0.1, round2(floor(lv * 0.55).toInt() * 0.01))
            val carry = 10 + lv * 2
            CompanionPlayerBonus(
                dmg, arm, floor(lv * 0.3).toInt(), crit, round2(0.15 + lv * 0.1), 0.0, carry,
                "+$dmg DMG · +$arm ARM${if (crit > 0.0) " · +${(crit * 100).roundToInt()}% CRIT" else ""} · +$carry lb",
            )
        }
    }
}

data class CompanionXpGainResult(
    val xpAdded: Double,
    val levelsGained: Int,
    val newLevel: Int,
    val hpGain: Double,
    val dmgGain: Double,
)

fun awardActiveCompanionXp(comp: TamedCompanion, playerRawXpGain: Double): CompanionXpGainResult {
    val curLevel = max(1, comp.level)
    val curXp = max(0.0, comp.xp)
    val levelDivisor = 1.0 + (curLevel - 1) * 0.14
    val xpAdded = max(0.2, round2((playerRawXpGain * 3.6) / levelDivisor))

    var nextXp = curXp + xpAdded
    var nextLevel = curLevel
    var levelsGained = 0
    var totalHpGain = 0.0
    var totalDmgGain = 0.0

    while (nextXp >= 100.0) {
        nextXp -= 100.0
        nextLevel += 1
        levelsGained += 1

        val baseHp = comp.baseMaxHp ?: comp.maxHp
        val baseDmg = comp.baseDamage ?: comp.damage
        val hpStep = max(4.0, (baseHp * 0.065).roundToInt().toDouble())
        val dmgStep = if (comp.companionRole == CompanionRole.SUPPORT) 1.0 else max(1.0, (baseDmg * 0.075).roundToInt().toDouble())

        comp.maxHp += hpStep
        comp.hp = comp.maxHp
        comp.damage += dmgStep
        comp.bonusHp += hpStep
        comp.bonusDamage += dmgStep

        if (!comp.isRanged && comp.bonusSpeed < 1.2 && nextLevel % 3 == 0) {
            comp.speed = round2(comp.speed + 0.1)
            comp.bonusSpeed = round2(comp.bonusSpeed + 0.1)
        }

        totalHpGain += hpStep
        totalDmgGain += dmgStep
    }

    comp.level = nextLevel
    comp.xp = round1(nextXp)
    return CompanionXpGainResult(xpAdded, levelsGained, nextLevel, totalHpGain, totalDmgGain)
}

// ============================================================
// FISHING SYSTEM
// ============================================================

data class FishableWaterSpot(val wx: Int, val wy: Int, val otherWaterCount: Int)

fun findFishableWaterSpot(
    wx: Double,
    wy: Double,
    tiles: Array<Array<TileType>>,
    isIndoors: Boolean,
): FishableWaterSpot? {
    if (isIndoors || tiles.isEmpty()) return null
    val h = tiles.size
    val w = tiles[0].size
    val px = floor(wx + 0.5).toInt()
    val py = floor(wy + 0.5).toInt()

    var best: FishableWaterSpot? = null
    var bestDistSq = 999.0

    for (dy in -2..2) {
        for (dx in -2..2) {
            val tx = px + dx
            val ty = py + dy
            if (tx !in 0 until w || ty !in 0 until h) continue
            if (tiles[ty][tx] != TileType.WATER) continue
            val distSq = (tx - wx) * (tx - wx) + (ty - wy) * (ty - wy)
            if (distSq > 7.2) continue

            var otherWaterCount = 0
            loop@ for (ny in -3..3) {
                val wy2 = ty + ny
                if (wy2 !in 0 until h) continue
                val row = tiles[wy2]
                for (nx in -3..3) {
                    if (nx == 0 && ny == 0) continue
                    val wx2 = tx + nx
                    if (wx2 !in 0 until w) continue
                    if (row[wx2] == TileType.WATER) {
                        otherWaterCount++
                        if (otherWaterCount >= 6 && distSq >= bestDistSq) break@loop
                    }
                }
            }
            if (otherWaterCount >= 6 && distSq < bestDistSq) {
                bestDistSq = distSq
                best = FishableWaterSpot(tx, ty, otherWaterCount)
            }
        }
    }
    return best
}

data class FishingGearAndBaitInfo(
    val rodTier: Int,
    val rodName: String?,
    val rodEquipped: Boolean,
    val speedBonus: Double,
    val tierLuckBonus: Double,
    val treasureBonus: Double,
    val baitId: String?,
    val baitName: String?,
)

private data class BaitTierDef(val id: String, val name: String, val speedBonus: Double, val tierLuckBonus: Double, val treasureBonus: Double)

private val BAIT_PRIORITY = listOf(
    BaitTierDef("lure_mithril", "Mithril Deep-Jig", 0.30, 0.32, 0.15),
    BaitTierDef("lure_fey", "Luminous Fey-Fly", 0.25, 0.24, 0.10),
    BaitTierDef("lure_copper", "Copper Spinner Lure", 0.20, 0.16, 0.06),
    BaitTierDef("bait_grub", "Grub & Berry Bait", 0.15, 0.10, 0.02),
)

fun getPlayerFishingGearAndBait(player: PlayerState): FishingGearAndBaitInfo {
    fun matTier(it: GameItem?): Int {
        if (it?.visuals?.archetype != ItemArchetype.FISHING_ROD) return 0
        return when (it.visuals.material) {
            MaterialId.MITHRIL, MaterialId.OBSIDIAN -> 3
            MaterialId.YEW, MaterialId.STEEL -> 2
            else -> 1
        }
    }

    var bestTier = 0
    var rodName: String? = null
    var rodEquipped = false

    val offTier = matTier(player.equipment[EquipSlot.OFFHAND])
    val wepTier = matTier(player.equipment[EquipSlot.WEAPON])
    if (offTier >= wepTier && offTier > 0) {
        bestTier = offTier
        rodName = player.equipment[EquipSlot.OFFHAND]?.name
        rodEquipped = true
    } else if (wepTier > 0) {
        bestTier = wepTier
        rodName = player.equipment[EquipSlot.WEAPON]?.name
        rodEquipped = true
    }

    for (item in player.inventory) {
        val t = matTier(item)
        if (t > bestTier) {
            bestTier = t
            rodName = item.name
            rodEquipped = false
        }
    }

    val rodMult = if (rodEquipped) 1.0 else 0.7
    val rodSpeed = bestTier * 0.09 * rodMult
    val rodLuck = bestTier * 0.08 * rodMult
    val rodTreasure = bestTier * 0.035 * rodMult

    val chosenBait = BAIT_PRIORITY.firstOrNull { b ->
        player.inventory.any { it.templateId == b.id && it.quantity > 0 }
    }

    return FishingGearAndBaitInfo(
        rodTier = bestTier,
        rodName = rodName,
        rodEquipped = rodEquipped,
        speedBonus = rodSpeed + (chosenBait?.speedBonus ?: 0.0),
        tierLuckBonus = rodLuck + (chosenBait?.tierLuckBonus ?: 0.0),
        treasureBonus = rodTreasure + (chosenBait?.treasureBonus ?: 0.0),
        baitId = chosenBait?.id,
        baitName = chosenBait?.name,
    )
}

data class SpawnedEncounterSpec(
    val kind: EnemyKind,
    val name: String,
    val hp: Double,
    val damage: Double,
    val speed: Double,
    val disposition: CreatureDisposition,
    val isRanged: Boolean = false,
    val attackRange: Double = 1.5,
    val goldDrop: Pair<Int, Int>,
    val lootTable: List<String>,
)

enum class FishingCatchKind { FISH, TREASURE_MAP, SUNKEN_TREASURE, RARE_ENEMY }

data class FishingCatchResult(
    val kind: FishingCatchKind,
    val tier: Int,
    val xpGain: Double,
    val gold: Int,
    val fame: Int,
    val items: List<GameItem>,
    val title: String,
    val floatText: String,
    val statusMessage: String,
    val colorHex: String,
    val spawnEnemy: SpawnedEncounterSpec? = null,
)

fun rollFishingCatch(
    fishingLevel: Double,
    cartographyLevel: Double,
    zoneId: BiomeId,
    dayPhase: DayPhase,
    gear: FishingGearAndBaitInfo,
): FishingCatchResult {
    val lv = fishingLevel.coerceIn(0.0, 100.0)
    val enemyChance = (if (lv >= 20) 0.015 else 0.006) + lv * 0.0004 +
        when (gear.baitId) {
            "lure_mithril" -> 0.025
            "lure_fey" -> 0.01
            else -> 0.0
        }

    if (Random.nextDouble() < enemyChance) {
        val spec = when (zoneId) {
            BiomeId.VALENFORD -> SpawnedEncounterSpec(
                EnemyKind.CRAB, "Giant Snapping River-Crab",
                (52 + lv * 0.45).roundToInt().toDouble(), (9 + lv * 0.1).roundToInt().toDouble(), 2.5,
                CreatureDisposition.HOSTILE, false, 1.5, 18 to 36, listOf("fish_pike", "fish_trout", "copper_ingot", "treasure_map"),
            )
            BiomeId.WOODS -> SpawnedEncounterSpec(
                EnemyKind.JELLY_WISP, "Luminous Brook-Wisp",
                (62 + lv * 0.5).roundToInt().toDouble(), (12 + lv * 0.12).roundToInt().toDouble(), 2.75,
                CreatureDisposition.HOSTILE, true, 4.8, 22 to 42, listOf("fey_dust", "fish_moonbass", "mana_potion", "lure_fey"),
            )
            BiomeId.IRONCRAG -> SpawnedEncounterSpec(
                EnemyKind.CRAB, "Iron-Shell Mire-Crab",
                (82 + lv * 0.6).roundToInt().toDouble(), (14 + lv * 0.14).roundToInt().toDouble(), 2.45,
                CreatureDisposition.HOSTILE, false, 1.5, 28 to 50, listOf("iron_ore", "fish_cinderloach", "steel_ingot", "treasure_map"),
            )
            BiomeId.COAST -> SpawnedEncounterSpec(
                EnemyKind.TIDE_DRAKE, "Reef-Tide Drake",
                (88 + lv * 0.65).roundToInt().toDouble(), (15 + lv * 0.15).roundToInt().toDouble(), 3.05,
                CreatureDisposition.HOSTILE, true, 5.0, 30 to 56, listOf("fish_snapper", "fish_reefeel", "silken_snare", "treasure_map"),
            )
            BiomeId.CALDERA -> SpawnedEncounterSpec(
                EnemyKind.EMBER_SALAMANDER, "Thermal Oasis Salamander",
                (108 + lv * 0.7).roundToInt().toDouble(), (19 + lv * 0.16).roundToInt().toDouble(), 3.15,
                CreatureDisposition.HOSTILE, true, 5.2, 36 to 68, listOf("wyvern_scale", "fish_cinderloach", "obsidian_shard", "ember_lure"),
            )
            BiomeId.RUINS -> SpawnedEncounterSpec(
                EnemyKind.SKELETON, "Drowned Crypt-Knight",
                (112 + lv * 0.75).roundToInt().toDouble(), (20 + lv * 0.16).roundToInt().toDouble(), 2.95,
                CreatureDisposition.HOSTILE, false, 1.6, 40 to 74, listOf("ectoplasm", "fish_abyssray", "mithril_ingot", "treasure_map"),
            )
        }
        val bonusFish = createItemFromTemplate(if (lv >= 50) "fish_reefeel" else "fish_pike", 1)
        val tier = when { lv >= 75 -> 4; lv >= 50 -> 3; lv >= 25 -> 2; else -> 1 }
        return FishingCatchResult(
            FishingCatchKind.RARE_ENEMY, tier, round2(1.1 + lv * 0.015), 0, 8, listOf(bonusFish),
            "Hooked ${spec.name}!", "Hooked: ${spec.name}!",
            "Your line thrashes violently—a ${spec.name} surges onto the bank!", "#ef4444", spec,
        )
    }

    val mapChance = (if (lv >= 15) 0.018 else 0.005) + lv * 0.00095 + cartographyLevel * 0.00035 + gear.treasureBonus * 0.55
    if (Random.nextDouble() < mapChance) {
        val mapItem = createItemFromTemplate("treasure_map", 1)
        return FishingCatchResult(
            FishingCatchKind.TREASURE_MAP, if (lv >= 60) 3 else 2, round2(1.05 + lv * 0.012),
            (8 + lv * 0.2).roundToInt(), 10, listOf(mapItem),
            "Bottle & Treasure Map", "Reeled in: Weathered Treasure Map!",
            "You haul up a wax-sealed bottle containing a Weathered Treasure Map!", "#fbbf24",
        )
    }

    val sunkenChance = 0.025 + lv * 0.0014 + gear.treasureBonus
    if (Random.nextDouble() < sunkenChance) {
        val t = when { lv >= 65 -> 3; lv >= 30 -> 2; else -> 1 }
        val gold = (when (t) { 3 -> 58; 2 -> 34; else -> 18 }) + Random.nextInt(18 * t) + (lv * 0.45).roundToInt()
        val items = mutableListOf<GameItem>()
        val matPool = when (t) {
            3 -> listOf("mithril_ingot", "obsidian_shard", "fey_dust", "ectoplasm", "lure_mithril")
            2 -> listOf("iron_ingot", "steel_ingot", "yew_timber", "lure_fey", "healing_potion")
            else -> listOf("copper_ingot", "oak_timber", "lure_copper", "mana_potion")
        }
        items += createItemFromTemplate(matPool.random(), 1)
        var relicName = ""
        if (lv >= 30 && Random.nextDouble() < 0.35 + lv * 0.004) {
            val matOpts = if (t == 3) setOf(MaterialId.MITHRIL, MaterialId.STEEL, MaterialId.YEW) else setOf(MaterialId.IRON, MaterialId.COPPER, MaterialId.OAK, MaterialId.LEATHER)
            val cands = FORGE_BLUEPRINTS.filter { bp -> bp.allowedMaterials.any { it in matOpts } }
            if (cands.isNotEmpty()) {
                val bp = cands.random()
                val matId = bp.allowedMaterials.filter { it in matOpts }.random()
                val relic = rollCraftedEquipment(
                    bp, matId, if (Random.nextDouble() < 0.35) VisualStyle.RUNED else VisualStyle.CLASSIC,
                    TrimStyle.GOLD, "#0284c7", min(100.0, lv + 10.0), "Sunken Depths",
                ).item
                relic.description = "Barnacle-worn relic salvaged while fishing. ${relic.description}"
                items += relic
                relicName = " + ${relic.name}"
            }
        }
        return FishingCatchResult(
            FishingCatchKind.SUNKEN_TREASURE, t, round2(0.95 + t * 0.25), gold, 6 * t, items,
            "Sunken Coffer", "Sunken Coffer: +${gold}g$relicName!",
            "You snag a waterlogged coffer holding ${gold}g, ${items[0].name}$relicName!", "#38bdf8",
        )
    }

    val nightBonus = if (dayPhase == DayPhase.DUSK || dayPhase == DayPhase.NIGHT) 0.08 else 0.0
    val luck = gear.tierLuckBonus + nightBonus
    var fishTier = 1
    if (lv >= 75 && Random.nextDouble() < min(0.45, 0.14 + (lv - 75) * 0.008 + luck * 0.45)) fishTier = 4
    else if (lv >= 50 && Random.nextDouble() < min(0.55, 0.22 + (lv - 50) * 0.007 + luck * 0.5)) fishTier = 3
    else if (lv >= 25 && Random.nextDouble() < min(0.7, 0.36 + (lv - 25) * 0.008 + luck * 0.55)) fishTier = 2

    val pool = when (fishTier) {
        4 -> if (zoneId == BiomeId.COAST || zoneId == BiomeId.RUINS) listOf("fish_abyssray", "fish_sturgeon", "fish_astralkoi") else listOf("fish_sturgeon", "fish_astralkoi", "fish_abyssray")
        3 -> when (zoneId) {
            BiomeId.CALDERA, BiomeId.IRONCRAG -> listOf("fish_cinderloach", "fish_moonbass", "fish_reefeel")
            BiomeId.COAST -> listOf("fish_reefeel", "fish_moonbass", "fish_cinderloach")
            else -> listOf("fish_moonbass", "fish_reefeel", "fish_cinderloach")
        }
        2 -> if (zoneId == BiomeId.COAST) listOf("fish_snapper", "fish_pike", "fish_carp") else listOf("fish_pike", "fish_carp", "fish_snapper")
        else -> listOf("fish_minnow", "fish_trout", "fish_sunfish")
    }
    val pickedId = pool.random()
    val qty = if (fishTier == 1 && Random.nextDouble() < min(0.4, 0.1 + lv * 0.004)) 2 else 1
    val fishItem = createItemFromTemplate(pickedId, qty)
    val tierColor = when (fishTier) { 4 -> "#c084fc"; 3 -> "#38bdf8"; 2 -> "#34d399"; else -> "#93c5fd" }
    return FishingCatchResult(
        FishingCatchKind.FISH, fishTier, round2(0.45 + fishTier * 0.28), 0,
        if (fishTier >= 3) fishTier else 0, listOf(fishItem),
        fishItem.name, "Caught ${if (qty > 1) "${qty}x " else ""}${fishItem.name}!",
        "Landed ${if (qty > 1) "${qty}x " else ""}${fishItem.name} (Tier $fishTier Catch).", tierColor,
    )
}

data class FishSpeciesMeta(
    val templateId: String,
    val name: String,
    val tier: Int,
    val minWeightLb: Double,
    val maxWeightLb: Double,
    val regions: String,
)

val FISHING_COMPENDIUM_SPECIES: List<FishSpeciesMeta> = listOf(
    FishSpeciesMeta("fish_minnow", "Silverwind Minnow", 1, 0.2, 0.9, "All fresh streams"),
    FishSpeciesMeta("fish_trout", "Brook Trout", 1, 0.8, 3.4, "Valenford & Woods"),
    FishSpeciesMeta("fish_sunfish", "Spotted Sunfish", 1, 0.5, 2.2, "Valenford & Coast"),
    FishSpeciesMeta("fish_pike", "River Pike", 2, 2.8, 11.5, "Woods & Ironcrag"),
    FishSpeciesMeta("fish_snapper", "Coastal Snapper", 2, 2.2, 9.8, "Sunlit Coast"),
    FishSpeciesMeta("fish_carp", "Amber Carp", 2, 3.0, 13.0, "Valenford & Woods"),
    FishSpeciesMeta("fish_moonbass", "Moonscale Bass", 3, 4.5, 16.5, "Woods, Coast & Ruins"),
    FishSpeciesMeta("fish_reefeel", "Crimson Reef-Eel", 3, 3.8, 18.2, "Sunlit Coast"),
    FishSpeciesMeta("fish_cinderloach", "Cinder-Fin Loach", 3, 3.2, 14.4, "Ironcrag & Caldera"),
    FishSpeciesMeta("fish_sturgeon", "Gilded Leviathan Sturgeon", 4, 16.0, 58.0, "Deep Rivers & Coast"),
    FishSpeciesMeta("fish_astralkoi", "Astral Koi", 4, 9.0, 32.0, "Sacred Springs & Ruins"),
    FishSpeciesMeta("fish_abyssray", "Obsidian Abyss-Ray", 4, 18.0, 64.0, "Deep Coast & Ruins"),
)

data class FishingMilestoneDef(
    val speciesGoal: Int,
    val label: String,
    val rewardGold: Int,
    val rewardFame: Int,
    val rewardItem: String,
    val rewardQty: Int,
)

val FISHING_MILESTONES: List<FishingMilestoneDef> = listOf(
    FishingMilestoneDef(3, "River Apprentice", 45, 20, "lure_copper", 3),
    FishingMilestoneDef(6, "Coastline Journeyman", 95, 40, "lure_fey", 3),
    FishingMilestoneDef(9, "Deepwater Artisan", 160, 75, "lure_mithril", 4),
    FishingMilestoneDef(12, "Grandmaster Angler of Valenford", 320, 150, "angler_crown_chowder", 3),
)

fun rollFishCatchWeightLb(templateId: String, fishingLevel: Double): Double {
    val meta = FISHING_COMPENDIUM_SPECIES.firstOrNull { it.templateId == templateId } ?: return 1.0
    val skillBoost = min(0.45, max(0.0, fishingLevel) * 0.0045)
    val roll = min(1.0, Random.nextDouble().pow(1.15 - skillBoost))
    return round1(meta.minWeightLb + (meta.maxWeightLb - meta.minWeightLb) * roll)
}

fun createInitialFishingStats(): FishingStats = FishingStats()
