package com.example.game.engine

import com.example.game.audio.sfx
import com.example.game.data.*
import com.example.game.model.*
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/**
 * Cross-system gameplay engine for:
 * - Quick Fish Filleting (30 fish species -> Fresh / Choice / Apex fillets)
 * - Multi-channel consumable buff stacking (Rested + Meal + Combat Elixir + Independent wards)
 * - Throwable Alchemical Bombs (AoE burst damage + statuses + Alchemy XP)
 * - Boss Trophy drops, 2- & 4-piece Legendary Set Bonuses, and Boss-Tier Forging
 * - Realm Proc Runes & Gem-Infused Grand Rune triggers in combat
 */

private val FISH_TIER_BY_TEMPLATE: Map<String, Int> by lazy {
    EXPANDED_FISH_SPECIES.associate { it.templateId to it.tier }
}

fun getFilletTemplateForFish(templateId: String): String? {
    val tier = FISH_TIER_BY_TEMPLATE[templateId] ?: return null
    return when {
        tier >= 5 -> "fillet_apex"
        tier >= 3 -> "fillet_choice"
        else -> "fillet_fresh"
    }
}

fun countFilletableFish(player: PlayerState): Int {
    var total = 0
    for (item in player.inventory) {
        if (item.locked) continue
        if (FISH_TIER_BY_TEMPLATE.containsKey(item.templateId)) {
            total += max(0, item.quantity)
        }
    }
    return total
}

fun filletAllSurplusFish(
    session: GameWorldSession,
    activeStation: HouseStationKind? = null,
    callbacks: SimulationCallbacks? = null,
    stationCtx: CraftingStationContext = CraftingStationContext(),
): Int {
    val effectiveCtx = stationCtx.withHouseStation(activeStation)
    val reqStations = getFilletFishRequiredStations()
    if (!effectiveCtx.matchesAny(reqStations)) {
        setStatus(session, "Requires ${formatStationsLabel(reqStations)} nearby to fillet fish.")
        return 0
    }
    val p = session.player
    var freshOut = 0
    var choiceOut = 0
    var apexOut = 0
    var totalFish = 0

    val iter = p.inventory.iterator()
    while (iter.hasNext()) {
        val item = iter.next()
        if (item.locked) continue
        val tier = FISH_TIER_BY_TEMPLATE[item.templateId] ?: continue
        val qty = max(1, item.quantity)
        totalFish += qty
        when {
            tier >= 5 -> apexOut += qty * 2 // Apex fish yield 2 prime cuts
            tier >= 3 -> choiceOut += qty
            else -> freshOut += qty
        }
        iter.remove()
    }

    if (totalFish <= 0) {
        setStatus(session, "No unlocked fish in your Pack to fillet.")
        return 0
    }

    if (freshOut > 0) addInventoryItem(session, createItemFromTemplate("fillet_fresh", freshOut))
    if (choiceOut > 0) addInventoryItem(session, createItemFromTemplate("fillet_choice", choiceOut))
    if (apexOut > 0) addInventoryItem(session, createItemFromTemplate("fillet_apex", apexOut))

    val hasHearth = effectiveCtx.hasCookingHearth || activeStation == HouseStationKind.COOKING_HEARTH
    val hearthBonus = if (hasHearth) 1.15 else 1.0
    val xpGain = min(3.5, (0.28 + totalFish * 0.14) * hearthBonus)
    gainSkill(session, SkillId.COOKING, xpGain, 0.0, callbacks)
    sfx.forge()

    val parts = buildList {
        if (freshOut > 0) add("${freshOut}x Fresh")
        if (choiceOut > 0) add("${choiceOut}x Choice")
        if (apexOut > 0) add("${apexOut}x Apex")
    }.joinToString(", ")
    val stationNote = if (hasHearth) " (+15% Hearth XP)" else ""
    spawnFloatingText(session, p.x, p.y - 1.25, "Filleted $totalFish fish!", "#fbbf24", 1.35)
    setStatus(session, "Filleted $totalFish fish into $parts Fillets!$stationNote")
    return totalFish
}

/**
 * Applies a consumable's timed buff using dedicated stacking channels so:
 * - 1 Meal buff (Savory / Arcane / Hearth Feast)
 * - 1 Combat Elixir (Keen-Eye / Archmage / Ironbark)
 * - 1 Rested buff (Camp / Outpost / Tavern)
 * - Any number of independent wards / utility tonics (Fire Ward, Weather Balm, Prospector, etc.)
 * can all be active simultaneously!
 */
fun applyStackedConsumableBuff(player: PlayerState, item: GameItem) {
    val kind = item.buffKind ?: return
    val alchLv = player.skills[SkillId.ALCHEMY] ?: 0.0
    val channel = getBuffChannel(kind)
    val isAlchemicalBrew = channel == BuffChannel.ELIXIR ||
        item.templateId.startsWith("elixir_") ||
        item.templateId.startsWith("tonic_") ||
        item.templateId.startsWith("brew_") ||
        item.templateId.startsWith("draught_")
    val durMult = if (isAlchemicalBrew) {
        1.0 + (if (alchLv >= 15.0) 0.15 else 0.0) + (if (alchLv >= 50.0) 0.15 else 0.0) + (if (alchLv >= 90.0) 0.35 else 0.0)
    } else 1.0
    val duration = (item.buffDurationSec ?: 300).toDouble() * durMult

    if (channel == BuffChannel.INDEPENDENT) {
        player.activeBuffs.removeAll { it.kind == kind }
    } else {
        player.activeBuffs.removeAll { getBuffChannel(it.kind) == channel }
    }

    player.activeBuffs += TimedBuff(
        id = "buff_${kind.wire}_${System.nanoTime()}",
        kind = kind,
        label = item.buffLabel ?: item.name,
        color = item.buffColor ?: "#fbbf24",
        remainingSec = duration,
        durationSec = duration,
        summary = item.buffSummary ?: item.description,
    )

    if (kind == BuffKind.TONIC_WEATHER_BALM) {
        player.exposureWet = 0.0
        player.exposureCold = 0.0
        player.exposureHeat = 0.0
    } else if (kind == BuffKind.MEAL_FEAST || kind == BuffKind.MEAL_SAVORY) {
        player.exposureCold = max(0.0, player.exposureCold - 25.0)
        player.exposureWet = max(0.0, player.exposureWet - 15.0)
    }
}

fun getOwnedBombCount(player: PlayerState): Int {
    var total = 0
    for (item in player.inventory) {
        if (ALCHEMICAL_BOMB_SPECS.containsKey(item.templateId)) {
            total += max(0, item.quantity)
        }
    }
    return total
}

fun getPrimaryOwnedBomb(player: PlayerState): AlchemicalBombSpec? {
    // Prefer higher-tier bombs first if carried
    val priority = listOf("bomb_aethershock", "bomb_cinderblast", "bomb_rimeshatter", "bomb_blightcloud")
    for (tid in priority) {
        if (getInventoryResourceQty(player, tid) > 0) {
            return ALCHEMICAL_BOMB_SPECS[tid]
        }
    }
    return null
}

fun throwAlchemicalBomb(
    session: GameWorldSession,
    templateId: String? = null,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val p = session.player
    if (p.isDead) return false
    val spec = if (templateId != null && getInventoryResourceQty(p, templateId) > 0) {
        ALCHEMICAL_BOMB_SPECS[templateId]
    } else {
        getPrimaryOwnedBomb(p)
    }
    if (spec == null) {
        setStatus(session, "No Alchemical Bombs in Pack — craft them under Field Craft -> Alchemical Bombs.")
        return false
    }

    if (p.attackCooldown > 0.15) {
        return false
    }

    val alchLv = p.skills[SkillId.ALCHEMY] ?: 0.0
    val buffs = getEffectiveBuffModifiers(p.activeBuffs)
    val setBonuses = getEffectiveSetBonuses(p)

    // Pick impact coordinates: locked hostile enemy, or nearest hostile enemy within 8.5 tiles, else 4 tiles ahead
    val activeEnemies = session.getActiveEnemies()
    val locked = session.lockedEnemyId?.let { id ->
        activeEnemies.firstOrNull { it.id == id && !it.dead }
    }
    val nearestHostile = activeEnemies
        .filter { !it.dead && (it.disposition == CreatureDisposition.HOSTILE || it.provoked) }
        .minByOrNull { hypot(it.x - p.x, it.y - p.y) }
        ?.takeIf { hypot(it.x - p.x, it.y - p.y) <= 8.5 }

    val targetEnemy = locked?.takeIf { hypot(it.x - p.x, it.y - p.y) <= 9.5 } ?: nearestHostile
    val impactX: Double
    val impactY: Double
    if (targetEnemy != null) {
        impactX = targetEnemy.x
        impactY = targetEnemy.y
        p.facing = computeFacingToward(p.x, p.y, impactX, impactY)
    } else {
        val (dx, dy) = when (p.facing) {
            Direction.N -> 0.0 to -1.0
            Direction.S -> 0.0 to 1.0
            Direction.E -> 1.0 to 0.0
            Direction.W -> -1.0 to 0.0
            Direction.NE -> 0.707 to -0.707
            Direction.NW -> -0.707 to -0.707
            Direction.SE -> 0.707 to 0.707
            Direction.SW -> -0.707 to 0.707
        }
        impactX = p.x + dx * 4.0
        impactY = p.y + dy * 4.0
    }

    consumeInventoryQty(p, spec.templateId, 1)
    syncEncumbranceStatus(session)
    p.attackCooldown = 0.65

    // Visual trail from player to impact + dramatic AoE detonation
    val steps = 6
    for (s in 1..steps) {
        val t = s.toDouble() / steps
        spawnParticles(
            session,
            p.x + (impactX - p.x) * t,
            p.y + (impactY - p.y) * t,
            spec.colorHex,
            count = 2,
            speed = 0.9,
            z = 0.55 + sin(t * Math.PI) * 0.6,
            size = 2.6,
            ttl = 0.30,
        )
    }
    spawnParticles(session, impactX, impactY, spec.colorHex, count = 20, speed = 4.6, z = 0.45, size = 4.2, ttl = 0.65)
    spawnParticles(session, impactX, impactY, "#fef08a", count = 8, speed = 3.2, z = 0.55, size = 3.0, ttl = 0.45)
    spawnFloatingText(session, impactX, impactY - 1.25, "${spec.name.substringBefore(' ')}!", spec.colorHex, 1.25)
    sfx.cast()

    val volatileBonus = if (alchLv >= 75.0) 1.25 else 1.0
    val dmgScale = (1.0 + alchLv * 0.014) * volatileBonus * buffs.spellMult * setBonuses.spellMult
    var hitCount = 0
    val victims = activeEnemies.filter {
        !it.dead &&
            hypot(it.x - impactX, it.y - impactY) <= spec.radius &&
            (it.disposition == CreatureDisposition.HOSTILE || it.provoked || it.id == targetEnemy?.id)
    }

    for (en in victims) {
        hitCount++
        en.provoked = true
        val undeadMult = if (spec.bonusVsUndead && isUndeadOrSpectral(en.kind)) 1.4 else 1.0
        val dmg = max(6.0, (spec.damage * dmgScale * undeadMult * (0.92 + Random.nextDouble() * 0.16)))
        en.hp = max(0.0, en.hp - dmg)
        en.hitFlash = 0.25
        spawnFloatingText(session, en.x, en.y - 1.0, "-${dmg.roundToInt()}", spec.colorHex, 1.05)

        val status = spec.statusKind
        if (status != null && en.hp > 0.0) {
            val dotDps = when (status) {
                CombatStatusKind.BURN -> 4.5 + alchLv * 0.08
                CombatStatusKind.POISON -> 4.2 + alchLv * 0.09
                else -> 0.0
            }
            applyCombatStatusToEnemy(session, en, status, spec.statusDurationSec, dotDps, spec.name)
        }

        if (en.hp <= 0.0) {
            handleEnemyDeath(session, en, callbacks)
        }
    }

    gainSkill(session, SkillId.ALCHEMY, if (hitCount > 0) 0.55 + min(0.6, hitCount * 0.15) else 0.15, 20.0, callbacks)
    if (hitCount > 0) {
        setStatus(session, "Hurled ${spec.name} — blasted $hitCount foe${if (hitCount == 1) "" else "s"}!")
    } else {
        setStatus(session, "Hurled ${spec.name} across the ground!")
    }
    return true
}

fun rollBossTrophyDrop(enemy: Enemy): GameItem? {
    val dropChance = when {
        enemy.isBoss -> 1.0
        enemy.isElite -> 0.38
        else -> return null
    }
    if (Random.nextDouble() > dropChance) return null

    val trophyId = when (enemy.zoneId) {
        BiomeId.WOODS -> "trophy_elderwood_antler"
        BiomeId.COAST -> "trophy_abyssal_tidescale"
        BiomeId.IRONCRAG -> "trophy_ironcrag_core"
        BiomeId.CALDERA -> "trophy_cinderheart_gland"
        BiomeId.RUINS -> "trophy_palecrown_shard"
        BiomeId.VALENFORD -> "trophy_elderwood_antler"
    }
    return createItemFromTemplate(trophyId, 1)
}

data class EffectiveSetBonuses(
    val dmgMult: Double = 1.0,
    val spellMult: Double = 1.0,
    val armorBonus: Int = 0,
    val maxHpBonus: Int = 0,
    val maxMpBonus: Int = 0,
    val mpRegenMult: Double = 1.0,
    val speedMult: Double = 1.0,
    val attackSpeedMult: Double = 1.0,
    val critBonus: Double = 0.0,
    val spellCooldownMult: Double = 1.0,
    val hasWoods4pc: Boolean = false,
    val hasCoast4pc: Boolean = false,
    val hasIroncrag4pc: Boolean = false,
    val hasCaldera4pc: Boolean = false,
    val hasRuins4pc: Boolean = false,
)

fun computeActiveSetBonuses(player: PlayerState): List<ActiveSetBonusInfo> {
    val counts = linkedMapOf<String, Int>()
    for (item in player.equipment.values) {
        val sid = item.setId ?: continue
        counts[sid] = (counts[sid] ?: 0) + 1
    }
    if (counts.isEmpty()) return emptyList()
    return counts.mapNotNull { (setId, count) ->
        val def = BOSS_SET_BY_ID[setId] ?: return@mapNotNull null
        ActiveSetBonusInfo(
            setId = def.setId,
            setName = def.name,
            realmLabel = def.realmLabel,
            accentHex = def.accentHex,
            equippedCount = count,
            totalPieces = def.pieces.size,
            twoPieceSummary = def.twoPieceSummary,
            fourPieceSummary = def.fourPieceSummary,
            twoPieceActive = count >= 2,
            fourPieceActive = count >= 4,
        )
    }.sortedByDescending { it.equippedCount }
}

fun getEffectiveSetBonuses(player: PlayerState): EffectiveSetBonuses {
    val counts = mutableMapOf<String, Int>()
    for (item in player.equipment.values) {
        val sid = item.setId ?: continue
        counts[sid] = (counts[sid] ?: 0) + 1
    }
    if (counts.isEmpty()) return EffectiveSetBonuses()

    var dmgMult = 1.0
    var spellMult = 1.0
    var armorBonus = 0
    var maxHpBonus = 0
    var maxMpBonus = 0
    var mpRegenMult = 1.0
    var speedMult = 1.0
    var attackSpeedMult = 1.0
    var critBonus = 0.0
    var spellCooldownMult = 1.0

    val woods = counts["set_woods_warden"] ?: 0
    if (woods >= 2) {
        speedMult += 0.12
        critBonus += 0.14
    }

    val coast = counts["set_coast_corsair"] ?: 0
    if (coast >= 2) {
        attackSpeedMult *= 1.14
        critBonus += 0.08
    }

    val ironcrag = counts["set_ironcrag_juggernaut"] ?: 0
    if (ironcrag >= 2) {
        armorBonus += 14
        maxHpBonus += 30
    }

    val caldera = counts["set_caldera_cinderlord"] ?: 0
    if (caldera >= 2) {
        dmgMult += 0.18
        spellMult += 0.18
    }

    val ruins = counts["set_ruins_arcanist"] ?: 0
    if (ruins >= 2) {
        spellMult += 0.24
        maxMpBonus += 45
        mpRegenMult += 0.35
    }
    if (ruins >= 4) {
        spellCooldownMult *= 0.80
    }

    return EffectiveSetBonuses(
        dmgMult = dmgMult,
        spellMult = spellMult,
        armorBonus = armorBonus,
        maxHpBonus = maxHpBonus,
        maxMpBonus = maxMpBonus,
        mpRegenMult = mpRegenMult,
        speedMult = speedMult,
        attackSpeedMult = attackSpeedMult,
        critBonus = critBonus,
        spellCooldownMult = spellCooldownMult,
        hasWoods4pc = woods >= 4,
        hasCoast4pc = coast >= 4,
        hasIroncrag4pc = ironcrag >= 4,
        hasCaldera4pc = caldera >= 4,
        hasRuins4pc = ruins >= 4,
    )
}

fun forgeBossSetPiece(
    session: GameWorldSession,
    pieceId: String,
    nearAnvilOrBank: Boolean,
    callbacks: SimulationCallbacks? = null,
    stationCtx: CraftingStationContext = CraftingStationContext(),
): GameItem? {
    val p = session.player
    val piece = BOSS_LEGENDARY_SETS.flatMap { it.pieces }.firstOrNull { it.id == pieceId } ?: return null
    val setDef = BOSS_SET_BY_ID[piece.setId] ?: return null
    val reqStations = getBossSetPieceRequiredStations(piece)
    if (!stationCtx.matchesAny(reqStations)) {
        setStatus(session, "Requires ${formatStationsLabel(reqStations)} nearby to forge ${piece.name}.")
        return null
    }

    val sk = p.skills[piece.craftSkill] ?: 0.0
    if (sk < piece.minSkill) {
        setStatus(session, "Requires ${getSkillDisplayName(piece.craftSkill)} ${piece.minSkill.toInt()} to forge ${piece.name}.")
        return null
    }
    if (getAvailableResourceQty(p, piece.trophyId, nearAnvilOrBank) < 1) {
        setStatus(session, "Requires 1x ${piece.trophyName} (from ${setDef.trophySource}).")
        return null
    }
    for ((matId, matName, qty) in piece.extraMaterials) {
        if (getAvailableResourceQty(p, matId, nearAnvilOrBank) < qty) {
            setStatus(session, "Missing ${qty}x $matName for ${piece.name}.")
            return null
        }
    }

    consumeCraftingResourceQty(p, piece.trophyId, 1, nearAnvilOrBank)
    for ((matId, _, qty) in piece.extraMaterials) {
        consumeCraftingResourceQty(p, matId, qty, nearAnvilOrBank)
    }

    val minDmg = piece.damage?.let { max(1, (it * 0.82).roundToInt()) }
    val maxDmg = piece.damage?.let { max((minDmg ?: 1) + 2, (it * 1.18).roundToInt()) }

    val forged = GameItem(
        id = "boss_set_${piece.id}_${System.currentTimeMillis()}_${Random.nextInt(100, 999)}",
        templateId = piece.id,
        name = piece.name,
        category = ItemCategory.EQUIPMENT,
        slot = piece.slot,
        stackable = false,
        quantity = 1,
        baseValue = piece.baseValue,
        description = "[${setDef.name} Set] ${piece.description}",
        visuals = ItemVisuals(
            archetype = piece.archetype,
            material = piece.material,
            style = VisualStyle.RUNED,
            trim = piece.trim,
            dyeColor = piece.dyeColor,
        ),
        quality = QualityTier.LEGENDARY,
        isSuperior = true,
        damage = piece.damage,
        minDamage = minDmg,
        maxDamage = maxDmg,
        armor = piece.armor,
        critBonus = piece.critBonus,
        magicBonus = piece.magicBonus,
        speedMod = piece.speedMod,
        durability = piece.durability,
        maxDurability = piece.durability,
        craftedBy = p.appearance.name,
        sockets = if (piece.slot in setOf(EquipSlot.WEAPON, EquipSlot.CHEST, EquipSlot.OFFHAND, EquipSlot.HEAD)) 3 else 2,
        setId = piece.setId,
    )
    val finalItem = forged.copy(weight = getItemUnitWeight(forged))
    addInventoryItem(session, finalItem)
    p.itemsForged += 1

    gainSkill(session, piece.craftSkill, 2.2, piece.minSkill, callbacks)
    awardFame(session, 15, "Forging ${piece.name}")
    advanceBountyProgress(session, ContractKind.CRAFT, "equipment", 1)
    sfx.skillUp()
    spawnParticles(session, p.x, p.y, setDef.accentHex, count = 16, speed = 3.2, z = 0.6, size = 3.4, ttl = 0.7)
    spawnFloatingText(session, p.x, p.y - 1.4, "Forged ${piece.name}!", setDef.accentHex, 1.8)
    setStatus(session, "Forged Legendary Set piece: ${piece.name} (${setDef.name})!")
    return finalItem
}

/**
 * Fires active weapon/focus Proc Runes and 4-piece Legendary Set offensive procs on melee, bow, or spell hits.
 */
fun triggerOnHitRuneAndSetProcs(
    session: GameWorldSession,
    target: Enemy,
    dealtDamage: Double,
    isCrit: Boolean,
    isSpell: Boolean,
    callbacks: SimulationCallbacks? = null,
) {
    if (dealtDamage <= 0.0) return
    val p = session.player
    val setBonuses = getEffectiveSetBonuses(p)

    // 1. Collect weapon + offhand rune procIds
    val procIds = buildList {
        p.equipment[EquipSlot.WEAPON]?.enchantment?.procId?.let { add(it) }
        p.equipment[EquipSlot.OFFHAND]?.enchantment?.procId?.let { add(it) }
    }

    for (procId in procIds) {
        when (procId) {
            "proc_sylvan_leech" -> {
                if (Random.nextDouble() < 0.24) {
                    val heal = 8.0 + (p.skills[SkillId.RUNECRAFT] ?: 0.0) * 0.06
                    p.hp = min(p.maxHp, p.hp + heal)
                    spawnParticles(session, p.x, p.y, "#34d399", count = 6, speed = 1.6)
                    spawnFloatingText(session, p.x, p.y - 1.1, "+${heal.roundToInt()} HP (Briar)", "#34d399", 0.95)
                }
            }
            "proc_stormchain" -> {
                if (Random.nextDouble() < 0.25) {
                    val boltDmg = max(7.0, dealtDamage * 0.45)
                    val nearby = session.getActiveEnemies().filter {
                        !it.dead && it.id != target.id &&
                            hypot(it.x - target.x, it.y - target.y) <= 3.6 &&
                            (it.disposition == CreatureDisposition.HOSTILE || it.provoked)
                    }.take(2)
                    for (other in nearby) {
                        other.provoked = true
                        other.hp = max(0.0, other.hp - boltDmg)
                        other.hitFlash = 0.2
                        spawnParticles(session, other.x, other.y, "#38bdf8", count = 6, speed = 2.4)
                        spawnFloatingText(session, other.x, other.y - 1.0, "-${boltDmg.roundToInt()} Arc", "#38bdf8", 0.95)
                        if (other.hp <= 0.0) handleEnemyDeath(session, other, callbacks)
                    }
                }
            }
            "proc_frost_shatter" -> {
                if (!target.dead && Random.nextDouble() < 0.26) {
                    applyCombatStatusToEnemy(session, target, CombatStatusKind.SUNDER, 5.5, 0.0, "Glacier Rune")
                    spawnParticles(session, target.x, target.y, "#7dd3fc", count = 8, speed = 2.1)
                }
            }
            "proc_magma_ignition" -> {
                if (!target.dead && Random.nextDouble() < 0.30) {
                    val burnDps = 5.0 + (p.skills[SkillId.RUNECRAFT] ?: 0.0) * 0.06
                    applyCombatStatusToEnemy(session, target, CombatStatusKind.BURN, 5.0, burnDps, "Magma Rune")
                    spawnParticles(session, target.x, target.y, "#f97316", count = 7, speed = 2.2)
                }
            }
            "proc_soul_siphon" -> {
                if (Random.nextDouble() < 0.26) {
                    val mana = 9.0 + (p.skills[SkillId.RUNECRAFT] ?: 0.0) * 0.08
                    p.mp = min(p.maxMp, p.mp + mana)
                    spawnParticles(session, p.x, p.y, "#c084fc", count = 5, speed = 1.6)
                    spawnFloatingText(session, p.x, p.y - 1.25, "+${mana.roundToInt()} MP", "#c084fc", 0.95)
                }
            }
            "proc_garnet_execute" -> {
                if (!target.dead && target.hp > 0.0 && target.hp / max(1.0, target.maxHp) < 0.35) {
                    val execDmg = max(6.0, dealtDamage * 0.28)
                    target.hp = max(0.0, target.hp - execDmg)
                    spawnParticles(session, target.x, target.y, "#ef4444", count = 8, speed = 2.5)
                    spawnFloatingText(session, target.x, target.y - 1.3, "EXECUTE -${execDmg.roundToInt()}", "#ef4444", 1.1)
                    if (target.hp <= 0.0) handleEnemyDeath(session, target, callbacks)
                }
            }
        }
    }

    // 2. 4-Piece Legendary Set Procs
    if (setBonuses.hasWoods4pc && Random.nextDouble() < 0.24) {
        p.hp = min(p.maxHp, p.hp + 10.0)
        p.statusEffects.removeAll { it.kind == CombatStatusKind.POISON }
        spawnParticles(session, p.x, p.y, "#4ade80", count = 7, speed = 1.8)
        spawnFloatingText(session, p.x, p.y - 1.2, "+10 HP (Sylvan)", "#4ade80", 1.0)
    }

    if (setBonuses.hasCoast4pc && isCrit) {
        val waveDmg = max(8.0, dealtDamage * 0.38)
        val nearby = session.getActiveEnemies().filter {
            !it.dead && it.id != target.id &&
                hypot(it.x - target.x, it.y - target.y) <= 3.2 &&
                (it.disposition == CreatureDisposition.HOSTILE || it.provoked)
        }
        if (nearby.isNotEmpty()) {
            spawnParticles(session, target.x, target.y, "#38bdf8", count = 12, speed = 3.6)
            spawnFloatingText(session, target.x, target.y - 1.45, "Tidal Cleave!", "#38bdf8", 1.1)
            for (other in nearby) {
                other.provoked = true
                other.hp = max(0.0, other.hp - waveDmg)
                other.hitFlash = 0.2
                spawnFloatingText(session, other.x, other.y - 1.0, "-${waveDmg.roundToInt()}", "#38bdf8", 0.95)
                if (other.hp <= 0.0) handleEnemyDeath(session, other, callbacks)
            }
        }
    }

    if (setBonuses.hasCaldera4pc && !target.dead && Random.nextDouble() < 0.35) {
        applyCombatStatusToEnemy(session, target, CombatStatusKind.BURN, 4.5, 6.0, "Cinderlord Set")
    }

    if (setBonuses.hasRuins4pc && isSpell) {
        val siphon = max(4.0, dealtDamage * 0.10)
        p.mp = min(p.maxMp, p.mp + siphon)
        spawnFloatingText(session, p.x, p.y - 1.35, "+${siphon.roundToInt()} MP", "#c084fc", 0.85)
    }
}

fun triggerOnKillSetProcs(
    session: GameWorldSession,
    deadEnemy: Enemy,
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player
    val setBonuses = getEffectiveSetBonuses(p)
    if (setBonuses.hasCaldera4pc) {
        val novaDmg = 28.0 + (p.skills[SkillId.TACTICS] ?: 0.0) * 0.25
        spawnParticles(session, deadEnemy.x, deadEnemy.y, "#f97316", count = 18, speed = 4.4, size = 3.8, ttl = 0.6)
        spawnFloatingText(session, deadEnemy.x, deadEnemy.y - 1.35, "Magma Nova!", "#fb923c", 1.25)
        val nearby = session.getActiveEnemies().filter {
            !it.dead && it.id != deadEnemy.id &&
                hypot(it.x - deadEnemy.x, it.y - deadEnemy.y) <= 3.0 &&
                (it.disposition == CreatureDisposition.HOSTILE || it.provoked)
        }
        for (other in nearby) {
            other.provoked = true
            other.hp = max(0.0, other.hp - novaDmg)
            other.hitFlash = 0.25
            applyCombatStatusToEnemy(session, other, CombatStatusKind.BURN, 4.5, 5.5, "Magma Nova")
            spawnFloatingText(session, other.x, other.y - 1.0, "-${novaDmg.roundToInt()}", "#f97316", 1.0)
            if (other.hp <= 0.0) handleEnemyDeath(session, other, callbacks)
        }
    }
}

fun triggerOnPlayerStruckProcs(
    session: GameWorldSession,
    attacker: Enemy?,
    incomingDmg: Double,
    wasBlocked: Boolean,
    buffs: EffectiveBuffModifiers,
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player
    if (p.isDead || incomingDmg <= 0.0) return
    val setBonuses = getEffectiveSetBonuses(p)

    // Collect armor rune procIds across defensive slots
    val armorProcs = p.equipment.values.mapNotNull { it.enchantment?.procId }
    var totalReflectRatio = buffs.thornsRatio

    for (procId in armorProcs) {
        when (procId) {
            "proc_aegis_ward" -> {
                if (Random.nextDouble() < 0.20) {
                    val ward = 12.0
                    p.hp = min(p.maxHp, p.hp + ward)
                    spawnParticles(session, p.x, p.y, "#fbbf24", count = 8, speed = 2.0)
                    spawnFloatingText(session, p.x, p.y - 1.3, "Aegis Ward +12", "#fbbf24", 1.05)
                }
            }
            "proc_archon_mana" -> {
                if (Random.nextDouble() < 0.25) {
                    val restore = 12.0
                    p.mp = min(p.maxMp, p.mp + restore)
                    spawnParticles(session, p.x, p.y, "#c084fc", count = 6, speed = 1.8)
                    spawnFloatingText(session, p.x, p.y - 1.25, "Archon +12 MP", "#c084fc", 0.95)
                }
            }
            "proc_heartwood_thorns" -> {
                totalReflectRatio += 0.22
            }
        }
    }

    if (setBonuses.hasIroncrag4pc && (wasBlocked || incomingDmg >= 10.0)) {
        totalReflectRatio += 0.40
        spawnParticles(session, p.x, p.y, "#f59e0b", count = 12, speed = 3.4)
        spawnFloatingText(session, p.x, p.y - 1.45, "Seismic Bulwark!", "#f59e0b", 1.15)
        val nearby = session.getActiveEnemies().filter {
            !it.dead &&
                hypot(it.x - p.x, it.y - p.y) <= 2.8 &&
                (it.disposition == CreatureDisposition.HOSTILE || it.provoked)
        }
        for (en in nearby) {
            applyCombatStatusToEnemy(session, en, CombatStatusKind.STAGGER, 1.8, 0.0, "Seismic Bulwark")
        }
    }

    if (totalReflectRatio > 0.0 && attacker != null && !attacker.dead) {
        val reflectDmg = max(3.0, incomingDmg * totalReflectRatio)
        attacker.hp = max(0.0, attacker.hp - reflectDmg)
        attacker.hitFlash = 0.2
        spawnFloatingText(session, attacker.x, attacker.y - 1.0, "Reflect -${reflectDmg.roundToInt()}", "#fbbf24", 0.95)
        if (attacker.hp <= 0.0) {
            handleEnemyDeath(session, attacker, callbacks)
        }
    }
}
