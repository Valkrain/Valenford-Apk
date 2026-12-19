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

private fun humanSpecFromRegistry(enemyDefId: String, projectileColor: String? = null): CreatureTamingSpec {
    val def = requireNotNull(WorldRegistry.enemy(enemyDefId)) {
        "Missing human enemy definition in WorldRegistry: $enemyDefId"
    }
    return CreatureTamingSpec(
        kind = def.enemyKind,
        label = def.name,
        isHuman = true,
        tameable = false,
        isRanged = def.baseStats.isRanged,
        projectileColor = projectileColor,
        minTaming = 999.0,
        rarityLabel = CreatureRarity.COMMON,
        companionRole = if (def.baseStats.isRanged) CompanionRole.RANGED else CompanionRole.MELEE,
        habitats = def.habitatLocationIds.mapNotNull { loc -> BiomeId.entries.firstOrNull { it.wire == loc } },
        loreHint = def.loreNote,
    )
}

val CREATURE_DEFINITIONS: Map<EnemyKind, CreatureTamingSpec> by lazy {
    val map = LinkedHashMap<EnemyKind, CreatureTamingSpec>()
    map[EnemyKind.BANDIT] = humanSpecFromRegistry("enemy_ironcrag_raider")
    map[EnemyKind.BANDIT_ARCHER] = humanSpecFromRegistry("enemy_ironcrag_crossbowman", projectileColor = "#f59e0b")
    for (beast in WorldRegistry.beasts.values) {
        map[beast.enemyKind] = beast.toTamingSpec()
    }
    map
}

val TAMEABLE_CREATURE_SPECS: List<CreatureTamingSpec> by lazy {
    WorldRegistry.beasts.values
        .filter { it.tamingRequirements.tameable }
        .sortedBy { it.tamingRequirements.minTaming }
        .map { it.toTamingSpec() }
}

fun getTameableSpecsByTier(tier: CreatureRarity): List<CreatureTamingSpec> =
    TAMEABLE_CREATURE_SPECS.filter { it.rarityLabel == tier }

fun getMaxActiveCompanions(tamingSkill: Double): Int =
    if (tamingSkill >= 50.0) 2 else 1

fun getActiveCompanions(player: PlayerState): List<TamedCompanion> =
    player.companions.filter { it.active }

fun isHumanCreatureKind(kind: EnemyKind): Boolean =
    CREATURE_DEFINITIONS[kind]?.isHuman ?: (kind == EnemyKind.BANDIT || kind == EnemyKind.BANDIT_ARCHER)

fun getCreatureTamingSpec(enemy: Enemy): CreatureTamingSpec =
    CREATURE_DEFINITIONS[enemy.kind] ?: CREATURE_DEFINITIONS.getValue(EnemyKind.HARE)

fun getCreatureTamingSpec(kind: EnemyKind): CreatureTamingSpec =
    CREATURE_DEFINITIONS[kind] ?: CREATURE_DEFINITIONS.getValue(EnemyKind.HARE)

data class TamingCheckResult(
    val canAttempt: Boolean,
    val spec: CreatureTamingSpec,
    val missingReasons: List<String>,
    val shortTag: String,
    val successChance: Double,
)

fun evaluateTamingAttempt(enemy: Enemy, player: PlayerState, requireLureUpfront: Boolean = false): TamingCheckResult {
    val spec = getCreatureTamingSpec(enemy)
    val missing = mutableListOf<String>()
    var shortTag = "Ready"

    if (spec.isHuman) {
        return TamingCheckResult(false, spec, listOf("Humans cannot be tamed."), "Human (Untameable)", 0.0)
    }
    if (!spec.tameable) {
        return TamingCheckResult(false, spec, listOf("Sentient sovereigns cannot be tamed."), "Untameable", 0.0)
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

    if (requireLureUpfront) {
        spec.requiredItem?.let { reqItem ->
            val owned = player.inventory.filter { it.templateId == reqItem.templateId }.sumOf { it.quantity }
            if (owned < reqItem.quantity) {
                val iName = getItemDisplayName(reqItem.templateId)
                missing += "${reqItem.quantity}x $iName"
                if (shortTag == "Ready") shortTag = "Need $iName"
            }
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
        spec.minTaming <= 18.0 -> 0.78
        spec.minTaming <= 45.0 -> 0.66
        else -> 0.54
    }
    val hpBonus = (1.0 - hpRatio.coerceIn(0.0, 1.0)) * 0.25
    val successChance = (baseChance + skillMargin * 0.012 + hpBonus).coerceIn(0.45, 0.98)

    return TamingCheckResult(missing.isEmpty(), spec, missing, shortTag, successChance)
}

data class TamingBaitInfo(
    val templateId: String,
    val label: String,
    val baseCalmBoost: Double,
    val patienceRestore: Int,
)

val TAMING_BAIT_ITEMS: List<TamingBaitInfo> by lazy {
    listOf(
        TamingBaitInfo("wild_berries", getItemDisplayName("wild_berries"), 26.0, 1),
        TamingBaitInfo("fish_snapper", getItemDisplayName("fish_snapper"), 28.0, 1),
        TamingBaitInfo("roasted_venison", getItemDisplayName("roasted_venison"), 32.0, 1),
        TamingBaitInfo("arcane_herb", getItemDisplayName("arcane_herb"), 32.0, 1),
        TamingBaitInfo("taming_treat", getItemDisplayName("taming_treat"), 38.0, 1),
        TamingBaitInfo("fey_dust", getItemDisplayName("fey_dust"), 38.0, 1),
        TamingBaitInfo("silken_snare", getItemDisplayName("silken_snare"), 40.0, 1),
        TamingBaitInfo("mithril_ore", getItemDisplayName("mithril_ore"), 40.0, 1),
        TamingBaitInfo("ember_lure", getItemDisplayName("ember_lure"), 42.0, 1),
        TamingBaitInfo("rune_tether", getItemDisplayName("rune_tether"), 42.0, 1),
        TamingBaitInfo("mithril_ingot", getItemDisplayName("mithril_ingot"), 44.0, 1),
        TamingBaitInfo("soul_seal", getItemDisplayName("soul_seal"), 48.0, 2),
    )
}

/** Picks the best carried bait/lure for a given species during a calming ritual (preferring required/favored bait). */
fun pickBestBaitForSpec(player: PlayerState, spec: CreatureTamingSpec): Pair<TamingBaitInfo, Boolean>? {
    val ownedIds = player.inventory.filter { it.quantity > 0 }.map { it.templateId }.toSet()
    val preferredIds = listOfNotNull(spec.requiredItem?.templateId, spec.favoredBaitId)
    for (prefId in preferredIds) {
        if (prefId in ownedIds) {
            val info = TAMING_BAIT_ITEMS.firstOrNull { it.templateId == prefId }
                ?: TamingBaitInfo(prefId, getItemDisplayName(prefId), 34.0, 1)
            return info to true
        }
    }
    val fallback = TAMING_BAIT_ITEMS.lastOrNull { it.templateId in ownedIds } ?: return null
    return fallback to false
}

fun createCompanionFromEnemy(
    enemy: Enemy,
    tamingLevel: Double,
    zoneId: BiomeId,
    favoredBaitBonus: Boolean = false,
): TamedCompanion {
    val spec = getCreatureTamingSpec(enemy)
    val tierMult = when (spec.rarityLabel) {
        CreatureRarity.COMMON -> 1.00
        CreatureRarity.WILD -> 1.08
        CreatureRarity.RARE -> 1.16
        CreatureRarity.MYTHIC -> 1.24
        CreatureRarity.APEX -> 1.32
    }
    val scaleMult = (1.0 + max(0.0, tamingLevel - spec.minTaming) * 0.006) * tierMult
    val baseHp = max(48.0, (enemy.maxHp * 1.15 * scaleMult).roundToInt().toDouble())
    val baseDamage = when {
        enemy.damage > 0.0 -> max(4.0, (enemy.damage * 0.94 * scaleMult).roundToInt().toDouble())
        spec.companionRole == CompanionRole.SUPPORT -> max(4.0, (4.0 + tamingLevel * 0.09).roundToInt().toDouble())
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
        attackRange = if (spec.isRanged) max(5.0, enemy.attackRange) else max(1.5, enemy.attackRange),
        attackCooldown = 0.0,
        stance = CompanionStance.ASSIST,
        active = true,
        isBoss = enemy.isBoss || spec.rarityLabel == CreatureRarity.APEX,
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
        bondRank = 1,
        bondXp = if (favoredBaitBonus) 35.0 else 0.0,
        awakeningStage = 0,
        signatureCooldown = 2.0,
    )
}

fun getDuplicateTameUpgradeChance(existing: TamedCompanion, tamingSkill: Double): Double {
    val raw = 0.56 + min(0.36, max(0.0, tamingSkill) * 0.0038) - existing.upgradeCount * 0.03
    return raw.coerceIn(0.28, 0.95)
}

data class DuplicateTameResult(
    val upgraded: Boolean,
    val hpGain: Double,
    val dmgGain: Double,
    val spdGain: Double,
    val upgradeChance: Double,
    val tameCount: Int,
    val upgradeCount: Int,
    val bondRankUp: Boolean,
)

fun applyDuplicateTameTraining(existing: TamedCompanion, tamingSkill: Double): DuplicateTameResult {
    val prevTameCount = existing.tameCount
    val upgrades = existing.upgradeCount
    val baseHp = existing.baseMaxHp ?: existing.maxHp
    val baseDmg = existing.baseDamage ?: existing.damage
    existing.tameCount = prevTameCount + 1

    val bondRankUp = awardCompanionBondXp(existing, 45.0)
    val upgradeChance = getDuplicateTameUpgradeChance(existing, tamingSkill)
    val upgraded = Random.nextDouble() < upgradeChance

    if (upgraded) {
        val hpGain = max(6.0, (baseHp * 0.09).roundToInt().toDouble())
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

        return DuplicateTameResult(true, hpGain, dmgGain, spdGain, upgradeChance, existing.tameCount, existing.upgradeCount, bondRankUp)
    }

    existing.hp = min(existing.maxHp, existing.hp + max(8.0, (existing.maxHp * 0.2).roundToInt().toDouble()))
    return DuplicateTameResult(false, 0.0, 0.0, 0.0, upgradeChance, existing.tameCount, upgrades, bondRankUp)
}

/** Raises companion Bond XP (Rank 1..5). Returns true if Bond Rank increased. */
fun awardCompanionBondXp(comp: TamedCompanion, amount: Double): Boolean {
    if (comp.bondRank >= 5) {
        comp.bondXp = 100.0
        return false
    }
    var rankedUp = false
    var nextXp = comp.bondXp + amount
    while (nextXp >= 100.0 && comp.bondRank < 5) {
        nextXp -= 100.0
        comp.bondRank += 1
        rankedUp = true
        val hpStep = max(5.0, ((comp.baseMaxHp ?: comp.maxHp) * 0.06).roundToInt().toDouble())
        val dmgStep = max(1.0, ((comp.baseDamage ?: comp.damage) * 0.06).roundToInt().toDouble())
        comp.maxHp += hpStep
        comp.hp = min(comp.maxHp, comp.hp + hpStep)
        comp.damage += dmgStep
        comp.bonusHp += hpStep
        comp.bonusDamage += dmgStep
    }
    comp.bondXp = if (comp.bondRank >= 5) 100.0 else round1(nextXp)
    return rankedUp
}

data class AwakeningRequirement(
    val nextStage: Int, // 1, 2, or 3
    val minBondRank: Int,
    val minTamingSkill: Double,
    val itemTemplateId: String,
    val itemQuantity: Int,
)

fun getAwakeningRequirement(comp: TamedCompanion): AwakeningRequirement? {
    val nextStage = comp.awakeningStage + 1
    if (nextStage > 3) return null
    val spec = getCreatureTamingSpec(comp.kind)
    val minBond = when (nextStage) {
        1 -> 2
        2 -> 3
        else -> 5
    }
    val itemId = when (comp.rarityLabel) {
        CreatureRarity.COMMON -> if (nextStage == 1) "wild_berries" else "taming_treat"
        CreatureRarity.WILD -> if (nextStage <= 2) "taming_treat" else "arcane_herb"
        CreatureRarity.RARE -> if (nextStage == 1) "arcane_herb" else "rune_tether"
        CreatureRarity.MYTHIC -> if (nextStage <= 2) "rune_tether" else "mithril_ingot"
        CreatureRarity.APEX -> if (nextStage == 1) "mithril_ingot" else "soul_seal"
    }
    val qty = when {
        comp.rarityLabel == CreatureRarity.APEX && nextStage >= 2 -> 1
        nextStage == 3 -> 2
        else -> 1
    }
    val reqTaming = max(spec.minTaming, spec.minTaming + (nextStage - 1) * 5.0).coerceAtMost(99.0)
    return AwakeningRequirement(nextStage, minBond, reqTaming, itemId, qty)
}

fun canAwakenCompanion(comp: TamedCompanion, player: PlayerState): Pair<Boolean, String> {
    val req = getAwakeningRequirement(comp) ?: return false to "Max Awakening (★★★)"
    if (comp.bondRank < req.minBondRank) {
        return false to "Need Bond Rank ${req.minBondRank}"
    }
    val taming = player.skills[SkillId.TAMING] ?: 0.0
    if (taming < req.minTamingSkill) {
        return false to "Need Taming ${req.minTamingSkill.toInt()}"
    }
    val owned = player.inventory.filter { it.templateId == req.itemTemplateId }.sumOf { it.quantity }
    if (owned < req.itemQuantity) {
        return false to "Need ${req.itemQuantity}x ${getItemDisplayName(req.itemTemplateId)}"
    }
    return true to "Awaken ★${req.nextStage} (${req.itemQuantity}x ${getItemDisplayName(req.itemTemplateId)})"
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
    val tierScale = when (comp.rarityLabel) {
        CreatureRarity.COMMON -> 1.00
        CreatureRarity.WILD -> 1.12
        CreatureRarity.RARE -> 1.25
        CreatureRarity.MYTHIC -> 1.40
        CreatureRarity.APEX -> 1.58
    }
    val bondAwakenScale = 1.0 + (comp.bondRank - 1) * 0.07 + comp.awakeningStage * 0.14
    val mult = tierScale * bondAwakenScale

    return when (comp.companionRole) {
        CompanionRole.RANGED -> {
            val dmg = max(1, ((1 + floor(lv * 0.75)) * mult).roundToInt())
            val mag = max(1, ((1 + floor(lv * 0.85)) * mult).roundToInt())
            val arm = floor(lv * 0.35 * mult).toInt()
            val crit = min(0.16, round2((1 + floor(lv * 0.65)) * 0.01 * mult))
            val carry = ((6 + lv) * (1.0 + comp.awakeningStage * 0.12)).roundToInt()
            CompanionPlayerBonus(
                dmg, arm, mag, crit, 0.0, round2((0.15 + lv * 0.12) * mult), carry,
                "+$dmg DMG · +$mag MAG · +${(crit * 100).roundToInt()}% CRIT · +$carry lb",
            )
        }
        CompanionRole.SUPPORT -> {
            val arm = max(1, ((1 + floor(lv * 0.75)) * mult).roundToInt())
            val mag = max(1, ((1 + floor(lv * 0.85)) * mult).roundToInt())
            val dmg = floor(lv * 0.45 * mult).toInt()
            val hpReg = round2((0.35 + lv * 0.25) * mult)
            val mpReg = round2((0.40 + lv * 0.28) * mult)
            val carry = ((8 + lv * 2) * (1.0 + comp.awakeningStage * 0.12)).roundToInt()
            CompanionPlayerBonus(
                dmg, arm, mag,
                min(0.10, round2(floor(lv * 0.4) * 0.01 * mult)),
                hpReg, mpReg, carry,
                "+$arm ARM · +$mag MAG · +$hpReg/s Regen · +$carry lb",
            )
        }
        CompanionRole.MELEE -> {
            val dmg = max(1, ((1 + floor(lv * 0.9)) * mult).roundToInt())
            val arm = max(1, ((1 + floor(lv * 0.65)) * mult).roundToInt())
            val mag = floor(lv * 0.3 * mult).toInt()
            val crit = min(0.14, round2(floor(lv * 0.55) * 0.01 * mult))
            val carry = ((10 + lv * 2) * (1.0 + comp.awakeningStage * 0.12)).roundToInt()
            CompanionPlayerBonus(
                dmg, arm, mag, crit, round2((0.15 + lv * 0.1) * mult), 0.0, carry,
                "+$dmg DMG · +$arm ARM${if (crit > 0.0) " · +${(crit * 100).roundToInt()}% CRIT" else ""} · +$carry lb",
            )
        }
    }
}

/** Aggregates passive player bonuses across 1 or 2 active companions (secondary stacks at 65%). */
fun getCombinedCompanionPlayerBonuses(activeCompanions: List<TamedCompanion>): CompanionPlayerBonus {
    if (activeCompanions.isEmpty()) return CompanionPlayerBonus(0, 0, 0, 0.0, 0.0, 0.0, 0, "None")
    if (activeCompanions.size == 1) return getCompanionPlayerBonuses(activeCompanions.first())
    var dmg = 0; var arm = 0; var mag = 0; var carry = 0
    var crit = 0.0; var hpReg = 0.0; var mpReg = 0.0
    activeCompanions.forEachIndexed { idx, comp ->
        val b = getCompanionPlayerBonuses(comp)
        val w = if (idx == 0) 1.0 else 0.65
        dmg += (b.damageBonus * w).roundToInt()
        arm += (b.armorBonus * w).roundToInt()
        mag += (b.magicBonus * w).roundToInt()
        crit += b.critBonus * w
        hpReg += b.hpRegenBonus * w
        mpReg += b.mpRegenBonus * w
        carry += (b.carryBonusLb * w).roundToInt()
    }
    crit = min(0.24, round2(crit))
    hpReg = round2(hpReg)
    mpReg = round2(mpReg)
    val parts = buildList {
        if (dmg > 0) add("+$dmg DMG")
        if (arm > 0) add("+$arm ARM")
        if (mag > 0) add("+$mag MAG")
        if (crit > 0.0) add("+${(crit * 100).roundToInt()}% CRIT")
        if (carry > 0) add("+$carry lb")
    }
    return CompanionPlayerBonus(dmg, arm, mag, crit, hpReg, mpReg, carry, parts.joinToString(" · "))
}

data class CompanionXpGainResult(
    val xpAdded: Double,
    val levelsGained: Int,
    val newLevel: Int,
    val hpGain: Double,
    val dmgGain: Double,
    val bondRankUp: Boolean = false,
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
    val bondUp = awardCompanionBondXp(comp, max(0.5, playerRawXpGain * 1.15))
    return CompanionXpGainResult(xpAdded, levelsGained, nextLevel, totalHpGain, totalDmgGain, bondUp)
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
    val rodTemplateId: String? = null,
    val rodEquipped: Boolean,
    val speedBonus: Double,
    val tierLuckBonus: Double,
    val trashReduction: Double = 0.0,
    val treasureBonus: Double,
    val trophyWeightBonus: Double = 0.0,
    val cursedWard: Boolean = false,
    val apexBonus: Double = 0.0,
    val cursedChanceBonus: Double = 0.0,
    val loreScrollBonus: Double = 0.0,
    val enemyChanceBonus: Double = 0.0,
    val familyMultipliers: Map<FishFamily, Double> = emptyMap(),
    val baitId: String?,
    val baitName: String?,
    val baitQty: Int = 0,
    val wornAnglerCount: Int = 0,
)

fun getPlayerFishingGearAndBait(
    player: PlayerState,
    weather: WeatherKind = WeatherKind.CLEAR,
    dayPhase: DayPhase = DayPhase.DAY,
): FishingGearAndBaitInfo = getEffectiveAnglerLoadout(player, weather, dayPhase)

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

enum class FishingCatchKind {
    FISH,
    TRASH,
    TREASURE_MAP,
    SUNKEN_TREASURE,
    LORE_SCROLL,
    CURSED_CATCH,
    RARE_ENEMY,
}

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
    val grantedBuff: TimedBuff? = null,
    val triggerStorm: Boolean = false,
)

fun rollFishingCatch(
    fishingLevel: Double,
    cartographyLevel: Double,
    zoneId: BiomeId,
    dayPhase: DayPhase,
    gear: FishingGearAndBaitInfo,
    knownChronicles: List<String> = emptyList(),
    season: Season = Season.SPRING,
): FishingCatchResult {
    val lv = fishingLevel.coerceIn(0.0, 100.0)
    val isDark = dayPhase == DayPhase.DUSK || dayPhase == DayPhase.NIGHT
    val seasonalBonus = getSeasonalFishingBonus(season)

    // 1. Cursed / Haunted Sunken Catches (interactive surprises!)
    val baseCursed = (if (lv >= 15) 0.018 else 0.005) + (if (isDark) 0.014 else 0.0) +
        (if (zoneId == BiomeId.RUINS || zoneId == BiomeId.COAST) 0.012 else 0.0) + gear.cursedChanceBonus
    if (Random.nextDouble() < baseCursed.coerceAtMost(0.24)) {
        val cursedId = when {
            lv >= 70 -> listOf("cursed_abyssal_orb", "cursed_mariners_bell").random()
            lv >= 40 -> listOf("cursed_mariners_bell", "cursed_wailing_amphora").random()
            else -> listOf("cursed_barnacle_idol", "cursed_wailing_amphora").random()
        }
        val curio = createItemFromTemplate(cursedId, 1)
        val bonusItems = mutableListOf(curio)
        if (lv >= 35 && Random.nextDouble() < 0.55) {
            bonusItems += createItemFromTemplate("ectoplasm", 1)
        }
        val surpriseRoll = Random.nextDouble()
        val tier = when { lv >= 75 -> 5; lv >= 55 -> 4; lv >= 35 -> 3; else -> 2 }
        return when {
            surpriseRoll < 0.38 -> {
                val baseDef = WorldRegistry.enemy("enemy_coast_drowned_wraith")
                val spec = SpawnedEncounterSpec(
                    kind = if (zoneId == BiomeId.COAST) (baseDef?.enemyKind ?: EnemyKind.TIDE_DRAKE) else EnemyKind.SKELETON,
                    name = if (lv >= 60) (baseDef?.name ?: "Drowned Abyss-Wraith") else "Haunted Mariner Shade",
                    hp = ((baseDef?.baseStats?.hp ?: 78.0) + lv * 0.72).roundToInt().toDouble(),
                    damage = ((baseDef?.baseStats?.damage ?: 13.0) + lv * 0.14).roundToInt().toDouble(),
                    speed = baseDef?.baseStats?.speed ?: 2.85,
                    disposition = baseDef?.baseStats?.disposition ?: CreatureDisposition.HOSTILE,
                    isRanged = zoneId == BiomeId.COAST,
                    attackRange = if (zoneId == BiomeId.COAST) (baseDef?.baseStats?.attackRange ?: 4.8) else 1.6,
                    goldDrop = ((baseDef?.xpOrCurrencyRewards?.goldMin ?: 28) + lv.roundToInt() / 2) to ((baseDef?.xpOrCurrencyRewards?.goldMax ?: 52) + lv.roundToInt()),
                    lootTable = baseDef?.lootDropIds ?: listOf("ectoplasm", "relic_valenford_doubloon", "lure_siren_chum", "sunken_lockbox"),
                )
                FishingCatchResult(
                    kind = FishingCatchKind.CURSED_CATCH,
                    tier = tier,
                    xpGain = round2(1.45 + lv * 0.018),
                    gold = 0,
                    fame = 12,
                    items = bonusItems,
                    title = "Haunted Catch: ${curio.name}",
                    floatText = "Haunted: ${curio.name}!",
                    statusMessage = "An eerie chill grips your line! You haul up ${curio.name} — a ${spec.name} rises from the deep!",
                    colorHex = "#a855f7",
                    spawnEnemy = spec,
                    triggerStorm = Random.nextDouble() < 0.45,
                )
            }
            surpriseRoll < 0.74 || gear.cursedWard -> {
                val buff = TimedBuff(
                    id = "buff_abyssal_fortune_${System.nanoTime()}",
                    kind = BuffKind.ABYSSAL_FORTUNE,
                    label = "Abyssal Fortune",
                    color = "#38bdf8",
                    remainingSec = 180.0,
                    durationSec = 180.0,
                    summary = "+25% Rare/Apex Fish & +20% Sunken Treasure Odds (3m)",
                )
                FishingCatchResult(
                    kind = FishingCatchKind.CURSED_CATCH,
                    tier = tier,
                    xpGain = round2(1.25 + lv * 0.016),
                    gold = 16 + tier * 10,
                    fame = 10,
                    items = bonusItems,
                    title = "Abyssal Blessing: ${curio.name}",
                    floatText = "Abyssal Fortune!",
                    statusMessage = "You reel in ${curio.name}${if (gear.cursedWard) " — your runed rod purifies its hex" else ""} and gain Abyssal Fortune (+25% Rare Fish & +20% Sunken Treasure)!",
                    colorHex = "#38bdf8",
                    grantedBuff = buff,
                )
            }
            else -> {
                val hex = TimedBuff(
                    id = "buff_sirens_hex_${System.nanoTime()}",
                    kind = BuffKind.SIRENS_HEX,
                    label = "Siren's Hex",
                    color = "#c084fc",
                    remainingSec = 150.0,
                    durationSec = 150.0,
                    summary = "+16% Haunted & +10% Apex Abyssal Fish, -4 Armor (2.5m)",
                )
                FishingCatchResult(
                    kind = FishingCatchKind.CURSED_CATCH,
                    tier = tier,
                    xpGain = round2(1.35 + lv * 0.017),
                    gold = 22 + tier * 12,
                    fame = 12,
                    items = bonusItems,
                    title = "Cursed Catch: ${curio.name}",
                    floatText = "Siren's Hex!",
                    statusMessage = "${curio.name} whispers from the foam! Siren's Hex grips you (-4 Armor, but Abyssal & Haunted fish surge to your hook)!",
                    colorHex = "#c084fc",
                    grantedBuff = hex,
                    triggerStorm = true,
                )
            }
        }
    }

    // 2. Aquatic Rare Monster Encounter
    val enemyChance = (if (lv >= 20) 0.014 else 0.005) + lv * 0.00035 + gear.enemyChanceBonus
    if (Random.nextDouble() < enemyChance) {
        val (defId, hpScale, dmgScale) = when (zoneId) {
            BiomeId.VALENFORD -> Triple("enemy_valenford_river_crab", 0.45, 0.10)
            BiomeId.WOODS -> Triple("enemy_woods_brook_wisp", 0.50, 0.12)
            BiomeId.IRONCRAG -> Triple("enemy_ironcrag_mire_crab", 0.60, 0.14)
            BiomeId.COAST -> Triple("enemy_coast_reef_tide_drake", 0.65, 0.15)
            BiomeId.CALDERA -> Triple("enemy_caldera_oasis_salamander", 0.70, 0.16)
            BiomeId.RUINS -> Triple("enemy_ruins_drowned_crypt_knight", 0.75, 0.16)
        }
        val def = WorldRegistry.enemy(defId)!!
        val spec = SpawnedEncounterSpec(
            kind = def.enemyKind,
            name = def.name,
            hp = (def.baseStats.hp + lv * hpScale).roundToInt().toDouble(),
            damage = (def.baseStats.damage + lv * dmgScale).roundToInt().toDouble(),
            speed = def.baseStats.speed,
            disposition = def.baseStats.disposition,
            isRanged = def.baseStats.isRanged,
            attackRange = def.baseStats.attackRange,
            goldDrop = def.xpOrCurrencyRewards.goldDrop,
            lootTable = def.lootDropIds,
        )
        val bonusFish = createItemFromTemplate(if (lv >= 50) "fish_reefeel" else "fish_pike", 1)
        val tier = when { lv >= 80 -> 5; lv >= 60 -> 4; lv >= 40 -> 3; lv >= 20 -> 2; else -> 1 }
        return FishingCatchResult(
            FishingCatchKind.RARE_ENEMY, tier, round2(1.15 + lv * 0.015), 0, 8, listOf(bonusFish),
            "Hooked ${spec.name}!", "Hooked: ${spec.name}!",
            "Your line thrashes violently—a ${spec.name} surges onto the bank!", "#ef4444", spec,
        )
    }

    // 3. Rare Sunken Lore Scrolls (prefer undiscovered scrolls first!)
    val undiscoveredScrolls = SUNKEN_SCROLL_CHRONICLES.entries.filter { (_, pair) -> pair.first !in knownChronicles }
    val scrollChance = (if (undiscoveredScrolls.isNotEmpty()) 0.016 else 0.005) + gear.loreScrollBonus + gear.treasureBonus * 0.12
    if (Random.nextDouble() < scrollChance.coerceAtMost(0.11)) {
        val scrollId = if (undiscoveredScrolls.isNotEmpty()) undiscoveredScrolls.random().key else SUNKEN_SCROLL_CHRONICLES.keys.random()
        val scrollItem = createItemFromTemplate(scrollId, 1)
        return FishingCatchResult(
            FishingCatchKind.LORE_SCROLL, 3, round2(1.15 + lv * 0.012),
            12, 10, listOf(scrollItem),
            "Sunken Lore Scroll", "Fished: ${scrollItem.name}!",
            "You pull up a watertight bronze scroll-case holding ${scrollItem.name}! Read it from your Pack to add it to your Journal.",
            "#f59e0b",
        )
    }

    // 4. Rare Bottled Treasure Maps
    val mapChance = (if (lv >= 12) 0.018 else 0.006) + lv * 0.0008 + cartographyLevel * 0.00035 + gear.treasureBonus * 0.45
    if (Random.nextDouble() < mapChance.coerceAtMost(0.15)) {
        val bottle = createItemFromTemplate("bottled_treasure_map", 1)
        return FishingCatchResult(
            FishingCatchKind.TREASURE_MAP, if (lv >= 60) 3 else 2, round2(1.05 + lv * 0.012),
            (8 + lv * 0.2).roundToInt(), 10, listOf(bottle),
            "Bottled Treasure Map", "Reeled in: Bottled Treasure Map!",
            "You haul up a wax-sealed bottle containing a charted Treasure Map! Open it in your Pack.",
            "#fbbf24",
        )
    }

    // 5. Tiered Sunken Chests, Ancient Coins & Relics
    val sunkenChance = (0.032 + lv * 0.0012 + gear.treasureBonus).coerceAtMost(0.32)
    if (Random.nextDouble() < sunkenChance) {
        val chestTier = when {
            lv >= 75 && Random.nextDouble() < 0.42 + gear.treasureBonus -> 4
            lv >= 50 && Random.nextDouble() < 0.52 + gear.treasureBonus -> 3
            lv >= 22 && Random.nextDouble() < 0.65 + gear.treasureBonus -> 2
            else -> 1
        }
        val chestId = when (chestTier) {
            4 -> "sunken_abyssal_coffer"
            3 -> "sunken_sea_chest"
            2 -> "sunken_lockbox"
            else -> "sunken_crate"
        }
        val chestItem = createItemFromTemplate(chestId, 1)
        val bonusItems = mutableListOf(chestItem)
        val bonusCoin = if (Random.nextDouble() < 0.40 + gear.treasureBonus) {
            createItemFromTemplate("relic_valenford_doubloon", Random.nextInt(1, 3)).also { bonusItems += it }
        } else null
        val extraText = if (bonusCoin != null) " + ${bonusCoin.quantity}x ${bonusCoin.name}" else ""
        return FishingCatchResult(
            FishingCatchKind.SUNKEN_TREASURE, chestTier, round2(0.95 + chestTier * 0.28),
            0, 5 * chestTier, bonusItems,
            chestItem.name, "Snagged ${chestItem.name}!",
            "You haul up a ${chestItem.name}$extraText! Open the chest from your Pack to claim its sunken loot.",
            "#38bdf8",
        )
    }

    // 6. Salvageable Trash & Junk (higher at low level / bare hook, drops sharply with skill, rods, waders, lures)
    val baseTrashChance = max(0.03, 0.22 - lv * 0.0016)
    val trashChance = (baseTrashChance * (1.0 - gear.trashReduction)).coerceIn(0.015, 0.24)
    if (Random.nextDouble() < trashChance) {
        val trashId = FISHING_TRASH_IDS.random()
        val trashItem = createItemFromTemplate(trashId, 1)
        return FishingCatchResult(
            FishingCatchKind.TRASH, 1, round2(0.28 + lv * 0.002),
            0, 0, listOf(trashItem),
            trashItem.name, "Snagged ${trashItem.name}",
            "Your hook snags a ${trashItem.name}. Salvage it in Field Craft for materials or sell it as junk.",
            "#94a3b8",
        )
    }

    // 7. Expanded 5-Tier Weighted Fish Catch Roll (30 Species)
    val nightBonus = if (isDark) 0.07 else 0.0
    val luck = gear.tierLuckBonus + nightBonus + seasonalBonus.tierLuckBonus
    var fishTier = 1
    if (lv >= 80 && Random.nextDouble() < min(0.42, 0.10 + (lv - 80) * 0.008 + luck * 0.32 + gear.apexBonus)) {
        fishTier = 5
    } else if (lv >= 60 && Random.nextDouble() < min(0.50, 0.16 + (lv - 60) * 0.007 + luck * 0.42)) {
        fishTier = 4
    } else if (lv >= 40 && Random.nextDouble() < min(0.58, 0.22 + (lv - 40) * 0.007 + luck * 0.48)) {
        fishTier = 3
    } else if (lv >= 20 && Random.nextDouble() < min(0.68, 0.34 + (lv - 20) * 0.008 + luck * 0.52)) {
        fishTier = 2
    }

    val eligibleInTier = EXPANDED_FISH_SPECIES.filter { it.tier == fishTier && it.minFishingLevel <= lv + 2 }
    val candidates = eligibleInTier.ifEmpty {
        EXPANDED_FISH_SPECIES.filter { it.tier <= fishTier && it.minFishingLevel <= lv + 2 }
            .ifEmpty { EXPANDED_FISH_SPECIES.filter { it.tier == 1 } }
    }

    // Weighted selection using Biome affinity, Time-of-Day window, Season, and Lure/Gear Fish-Family modifiers!
    val weighted = candidates.map { sp ->
        var w = 1.0
        if (zoneId in sp.preferredBiomes) w *= 2.4 else w *= 0.65
        if (sp.preferredPhases.isEmpty() || dayPhase in sp.preferredPhases) w *= 1.35 else w *= 0.72
        w *= (gear.familyMultipliers[sp.family] ?: 1.0)
        if (sp.family == seasonalBonus.preferredFamily) w *= seasonalBonus.familyMult
        sp to w
    }
    val totalWeight = weighted.sumOf { it.second }
    var roll = Random.nextDouble() * totalWeight
    var chosen = weighted.last().first
    for ((sp, w) in weighted) {
        roll -= w
        if (roll <= 0.0) {
            chosen = sp
            break
        }
    }

    val qty = if (chosen.tier == 1 && Random.nextDouble() < min(0.42, 0.10 + lv * 0.004)) 2 else 1
    val fishItem = createItemFromTemplate(chosen.templateId, qty)
    val tierColor = when (chosen.tier) {
        5 -> "#fbbf24"
        4 -> "#c084fc"
        3 -> "#38bdf8"
        2 -> "#34d399"
        else -> "#93c5fd"
    }
    val tierLabel = when (chosen.tier) {
        5 -> "Apex Tier V"
        4 -> "Mythic Tier IV"
        3 -> "Rare Tier III"
        2 -> "Wild Tier II"
        else -> "Tier I"
    }
    val seasonTag = if (chosen.tier >= 3 || chosen.family == seasonalBonus.preferredFamily) " · ${seasonalBonus.label}" else ""
    return FishingCatchResult(
        FishingCatchKind.FISH, chosen.tier, round2(0.45 + chosen.tier * 0.30), 0,
        if (chosen.tier >= 3) chosen.tier * 2 else 0, listOf(fishItem),
        fishItem.name, "Caught ${if (qty > 1) "${qty}x " else ""}${fishItem.name}!",
        "Landed ${if (qty > 1) "${qty}x " else ""}${fishItem.name} ($tierLabel · ${chosen.family.label}$seasonTag).", tierColor,
    )
}

data class FishSpeciesMeta(
    val templateId: String,
    val name: String,
    val tier: Int,
    val minWeightLb: Double,
    val maxWeightLb: Double,
    val regions: String,
    val family: FishFamily = FishFamily.STREAM,
    val minFishingLevel: Int = 0,
    val activeWindowLabel: String = "All Hours",
    val recommendedLure: String = "Grub & Berry Bait",
    val loreNote: String = "",
)

val FISHING_COMPENDIUM_SPECIES: List<FishSpeciesMeta> = EXPANDED_FISH_SPECIES.map {
    FishSpeciesMeta(
        templateId = it.templateId,
        name = it.name,
        tier = it.tier,
        minWeightLb = it.minWeightLb,
        maxWeightLb = it.maxWeightLb,
        regions = it.regions,
        family = it.family,
        minFishingLevel = it.minFishingLevel,
        activeWindowLabel = it.activeWindowLabel,
        recommendedLure = it.recommendedLure,
        loreNote = it.loreNote,
    )
}

data class FishingMilestoneDef(
    val speciesGoal: Int,
    val label: String,
    val rewardGold: Int,
    val rewardFame: Int,
    val rewardItem: String,
    val rewardQty: Int,
)

val FISHING_MILESTONES: List<FishingMilestoneDef> = listOf(
    FishingMilestoneDef(3, "River Apprentice", 45, 20, "lure_cricket_paste", 4),
    FishingMilestoneDef(6, "Brook Journeyman", 95, 40, "lure_copper", 4),
    FishingMilestoneDef(10, "Coastline Castmaster", 160, 70, "lure_sardine_plug", 4),
    FishingMilestoneDef(15, "Deepwater Salvager", 240, 110, "lure_magnet_hook", 4),
    FishingMilestoneDef(20, "Mythic Tide-Tracker", 360, 165, "lure_mithril", 4),
    FishingMilestoneDef(25, "Abyssal Sovereign", 520, 240, "lure_astral_star", 4),
    FishingMilestoneDef(30, "Grandmaster Angler of Valenford", 850, 400, "angler_crown_chowder", 5),
)

fun rollFishCatchWeightLb(templateId: String, fishingLevel: Double, trophyWeightBonus: Double = 0.0): Double {
    val meta = FISHING_COMPENDIUM_SPECIES.firstOrNull { it.templateId == templateId } ?: return 1.0
    val skillBoost = min(0.58, max(0.0, fishingLevel) * 0.0042 + trophyWeightBonus * 0.65)
    val roll = min(1.0, Random.nextDouble().pow(max(0.45, 1.15 - skillBoost)))
    return round1(meta.minWeightLb + (meta.maxWeightLb - meta.minWeightLb) * roll)
}

fun createInitialFishingStats(): FishingStats = FishingStats()

