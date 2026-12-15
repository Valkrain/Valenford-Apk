package com.example.game.engine

import com.example.game.audio.sfx
import com.example.game.data.*
import com.example.game.model.*
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Full weather exposure & gear insulation tick (runs outdoors & indoors inside stepWorldSimulation).
 * Drives Wetness, Chill, and Heat Stress (0..100) mitigated by equipped gear insulation,
 * shelter (interiors or pitched Waxed Canvas Tents), nearby fires/hearths, and Survival skill.
 */
fun tickWeatherExposureAndInsulation(
    session: GameWorldSession,
    dt: Double,
    buffs: EffectiveBuffModifiers,
    isDarkHours: Boolean,
    nowMs: Long,
) {
    val p = session.player
    if (p.isDead) return

    // Decay active gathering streak timer smoothly
    if (session.gatherStreakTimer > 0.0) {
        session.gatherStreakTimer = max(0.0, session.gatherStreakTimer - dt)
        if (session.gatherStreakTimer <= 0.0) {
            session.gatherStreak = 0
        }
    }

    session.weatherHazardTick += dt
    if (session.weatherHazardTick < 1.0) return
    val stepSec = session.weatherHazardTick
    session.weatherHazardTick = 0.0

    val insulation = computeGearInsulation(p)
    val isIndoors = session.currentInterior != null
    val activeNodes = session.getActiveNodes()

    val nearTent = !isIndoors && activeNodes.any {
        it.kind == NodeKind.CAMP_TENT && hypot(it.x - p.x, it.y - p.y) <= 4.4
    }
    val nearFire = activeNodes.any {
        (it.kind == NodeKind.LANTERN || it.kind == NodeKind.CAMPFIRE || it.kind == NodeKind.ANVIL_FORGE || it.kind == NodeKind.COOKING_HEARTH) &&
            hypot(it.x - p.x, it.y - p.y) <= 5.2
    }
    val nearWater = !isIndoors && isNearFreshWater(session, p.x, p.y, 2.2)
    val dryBoost = if (insulation.hasBrazierKit && nearFire) 1.55 else 1.0

    val rainMit = (1.0 - insulation.rainPct / 100.0).coerceIn(0.10, 1.0)
    val coldMit = (1.0 - insulation.coldPct / 100.0).coerceIn(0.10, 1.0)
    val heatMit = (1.0 - insulation.heatPct / 100.0).coerceIn(0.10, 1.0)

    // 1. Wetness (0..100)
    var wetDelta = 0.0
    if (isIndoors || nearTent) {
        wetDelta = -12.0 * dryBoost
    } else {
        when (session.weather) {
            WeatherKind.STORM -> wetDelta = 5.8 * rainMit
            WeatherKind.RAIN -> wetDelta = 3.5 * rainMit
            WeatherKind.FOG -> wetDelta = 0.7 * rainMit
            WeatherKind.HEATWAVE -> wetDelta = -5.5
            WeatherKind.CLEAR -> wetDelta = -2.4
            WeatherKind.BLIZZARD -> wetDelta = 0.9 * rainMit
        }
        if (nearFire) wetDelta = min(wetDelta, -13.5 * dryBoost)
    }
    val expMult = p.difficulty.exposureRateMult
    val adjWetDelta = if (wetDelta > 0.0) wetDelta * expMult else wetDelta
    p.exposureWet = (p.exposureWet + adjWetDelta * stepSec).coerceIn(0.0, 100.0)

    // 2. Chill / Cold Exposure (0..100)
    var coldDelta = 0.0
    if (isIndoors || nearTent || nearFire) {
        coldDelta = -14.0 * dryBoost
    } else if (buffs.frostImmune) {
        coldDelta = -10.0
    } else {
        val wetChillPenalty = if (p.exposureWet >= 50.0) 1.35 else 0.0
        val coldBiomeNight = isDarkHours && (session.currentZone == BiomeId.IRONCRAG || session.currentZone == BiomeId.RUINS)
        coldDelta = when {
            session.weather == WeatherKind.BLIZZARD -> (5.2 + wetChillPenalty) * coldMit
            session.currentZone == BiomeId.IRONCRAG && (session.weather == WeatherKind.RAIN || session.weather == WeatherKind.STORM) ->
                (2.8 + wetChillPenalty) * coldMit
            coldBiomeNight -> (1.9 + wetChillPenalty) * coldMit
            session.weather == WeatherKind.STORM && p.exposureWet >= 60.0 -> 1.8 * coldMit
            session.weather == WeatherKind.HEATWAVE || session.currentZone == BiomeId.CALDERA -> -7.5
            else -> -3.8
        }
    }
    val adjColdDelta = if (coldDelta > 0.0) coldDelta * expMult else coldDelta
    p.exposureCold = (p.exposureCold + adjColdDelta * stepSec).coerceIn(0.0, 100.0)

    // 3. Heat Stress (0..100)
    var heatDelta = 0.0
    if (isIndoors || nearTent || buffs.fireImmune) {
        heatDelta = -11.0
    } else {
        val calderaDay = session.currentZone == BiomeId.CALDERA && !isDarkHours
        heatDelta = when {
            session.weather == WeatherKind.HEATWAVE -> (4.9 + if (session.currentZone == BiomeId.CALDERA) 1.4 else 0.0) * heatMit
            calderaDay && session.weather == WeatherKind.CLEAR -> 2.3 * heatMit
            session.weather == WeatherKind.RAIN || session.weather == WeatherKind.STORM || session.weather == WeatherKind.BLIZZARD -> -8.0
            else -> -4.2
        }
        if (nearWater) heatDelta -= 4.5
    }
    val adjHeatDelta = if (heatDelta > 0.0) heatDelta * expMult else heatDelta
    p.exposureHeat = (p.exposureHeat + adjHeatDelta * stepSec).coerceIn(0.0, 100.0)

    // 4. Gradual, fair gameplay penalties when exposure crosses thresholds
    if (p.exposureCold >= 45.0) {
        val drain = (0.95 + (p.exposureCold - 45.0) * 0.032) * stepSec
        p.stamina = max(0.0, p.stamina - drain)
        if (p.exposureCold >= 70.0 && nowMs - session.weatherHazardWarnAt > 20000L) {
            session.weatherHazardWarnAt = nowMs
            setStatus(session, "Chilled (${p.exposureCold.roundToInt()}%)! Warm beside a fire, pitch a Canvas Tent, or wear Cold-insulated gear (${insulation.coldPct}%).")
        }
    }
    if (p.exposureHeat >= 45.0) {
        val thirst = (0.38 + (p.exposureHeat - 45.0) * 0.016) * stepSec
        p.hydration = max(0.0, p.hydration - thirst)
        if (p.exposureHeat >= 70.0 && nowMs - session.weatherHazardWarnAt > 20000L) {
            session.weatherHazardWarnAt = nowMs
            setStatus(session, "Overheated (${p.exposureHeat.roundToInt()}%)! Drink water, seek shade indoors/tent, or drink Fire-Ward (${insulation.heatPct}% Heat Resist).")
        }
    }
    if (p.exposureWet >= 55.0) {
        p.rest = max(0.0, p.rest - 0.14 * stepSec)
        if (p.exposureWet >= 78.0 && nowMs - session.weatherHazardWarnAt > 22000L) {
            session.weatherHazardWarnAt = nowMs
            setStatus(session, "Soaked (${p.exposureWet.roundToInt()}%)! Dry off by a campfire or indoors; cloaks & oilskin boost Rainproofing (${insulation.rainPct}%).")
        }
    }
}

/**
 * Applies a mutually-exclusive Rested comfort buff tier:
 * - Tier 1 (RESTED_CAMP): +8% Skill XP · +12% Stam Regen (6m + Bedroll bonus)
 * - Tier 2 (RESTED_OUTPOST): +15% Skill XP · +20% Stam/MP Regen · +10 Max HP · +8% Weather Resist (10m)
 * - Tier 3 (RESTED_TAVERN): +22% Skill XP · +25% Stam/MP Regen · +20 Max HP · +12% Loot Luck · +12% Weather Resist (15m)
 */
fun applyTieredRestBuff(
    session: GameWorldSession,
    tier: Int,
    extraDurationSec: Double = 0.0,
) {
    val p = session.player
    val existingTavern = p.activeBuffs.firstOrNull { it.kind == BuffKind.RESTED_TAVERN && it.remainingSec > 120.0 }
    val existingOutpost = p.activeBuffs.firstOrNull { it.kind == BuffKind.RESTED_OUTPOST && it.remainingSec > 120.0 }
    // Never downgrade a stronger remaining rest buff unless resting at same or higher tier
    if (tier == 1 && (existingTavern != null || existingOutpost != null)) return
    if (tier == 2 && existingTavern != null) return

    p.activeBuffs.removeAll {
        it.kind == BuffKind.RESTED_CAMP || it.kind == BuffKind.RESTED_OUTPOST || it.kind == BuffKind.RESTED_TAVERN
    }
    val buff = when {
        tier >= 3 -> TimedBuff(
            id = "buff_rested_tavern",
            kind = BuffKind.RESTED_TAVERN,
            label = "Tavern-Rested",
            color = "#fde047",
            remainingSec = 900.0 + extraDurationSec,
            durationSec = 900.0 + extraDurationSec,
            summary = "+22% XP · +25% Stam/MP Regen · +20 HP · +12% Luck",
        )
        tier == 2 -> TimedBuff(
            id = "buff_rested_outpost",
            kind = BuffKind.RESTED_OUTPOST,
            label = "Outpost-Rested",
            color = "#34d399",
            remainingSec = 600.0 + extraDurationSec,
            durationSec = 600.0 + extraDurationSec,
            summary = "+15% XP · +20% Stam/MP Regen · +10 HP · +8% Resist",
        )
        else -> TimedBuff(
            id = "buff_rested_camp",
            kind = BuffKind.RESTED_CAMP,
            label = "Camp-Rested",
            color = "#fbbf24",
            remainingSec = 360.0 + extraDurationSec,
            durationSec = 360.0 + extraDurationSec,
            summary = "+8% XP · +12% Stam Regen",
        )
    }
    p.activeBuffs += buff
}

/**
 * Handles resting on a REST_BED inside Valenford's Hearthstone Tavern (Tier III)
 * or any of the five Frontier Outpost Hubs (Tier II).
 */
fun restAtBedNode(
    session: GameWorldSession,
    node: WorldNode,
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player
    val nearbyThreat = session.getActiveEnemies().any {
        !it.dead && it.disposition == CreatureDisposition.HOSTILE && hypot(it.x - p.x, it.y - p.y) <= 6.5
    }
    if (nearbyThreat) {
        setStatus(session, "Cannot rest on ${node.name} while hostile foes are nearby!")
        return
    }
    if (node.id.startsWith("homestead_")) {
        restAtPlayerHomestead(session, callbacks)
        return
    }

    val isTavern = node.interiorId == "interior_tavern" || node.id == "node_tavern_rest_bed"
    val perks = getCivicReputationPerks(p.reputation)
    p.rest = 100.0
    p.exposureWet = 0.0
    p.exposureCold = 0.0
    p.exposureHeat = 0.0

    if (isTavern) {
        val paidOrFree = if (perks.freeInnStays) {
            true
        } else if (p.gold >= 15) {
            p.gold -= 15
            sfx.coin()
            true
        } else {
            false
        }
        if (paidOrFree) {
            p.hp = p.maxHp
            p.mp = p.maxMp
            p.stamina = p.maxStamina
            p.hunger = max(p.hunger, 85.0)
            p.hydration = max(p.hydration, 85.0)
            applyTieredRestBuff(session, tier = 3)
            gainSkill(session, SkillId.SURVIVAL, 0.55, null, callbacks)
            sfx.heal()
            spawnParticles(session, p.x, p.y, "#fde047", 18, 2.5)
            spawnFloatingText(session, p.x, p.y - 1.35, "Tavern-Rested! (Tier III)", "#fde047", 1.8)
            val stayTag = if (perks.freeInnStays) "Complimentary Stay (${perks.civicTitle})" else "15g Tavern Stay"
            setStatus(session, "$stayTag in ${node.name}: Full HP/MP/Stam/Rest, Exposure cleared & 15m Tavern-Rested (+22% XP, +20 HP, +12% Luck)!")
        } else {
            // Complimentary hearthside bench rest when carrying < 15g so players never soft-lock survival rest
            p.hp = min(p.maxHp, p.hp + p.maxHp * 0.55)
            p.mp = min(p.maxMp, p.mp + p.maxMp * 0.55)
            p.stamina = p.maxStamina
            applyTieredRestBuff(session, tier = 2)
            gainSkill(session, SkillId.SURVIVAL, 0.35, null, callbacks)
            sfx.heal()
            spawnParticles(session, p.x, p.y, "#34d399", 12, 2.0)
            spawnFloatingText(session, p.x, p.y - 1.2, "Hearthside Nap (Free)", "#34d399", 1.5)
            setStatus(session, "Bramwell spotted you a free hearthside bench (need 15g or +10 Rep for full Featherbed): Rest 100% & 10m Outpost-Rested.")
        }
    } else {
        p.hp = min(p.maxHp, p.hp + p.maxHp * 0.65)
        p.mp = min(p.maxMp, p.mp + p.maxMp * 0.65)
        p.stamina = p.maxStamina
        applyTieredRestBuff(session, tier = 2)
        gainSkill(session, SkillId.SURVIVAL, 0.45, null, callbacks)
        sfx.heal()
        spawnParticles(session, p.x, p.y, "#34d399", 14, 2.2)
        spawnFloatingText(session, p.x, p.y - 1.25, "Outpost-Rested! (Tier II)", "#34d399", 1.6)
        setStatus(session, "Rested on ${node.name}: +Rest 100%, +HP/MP/Stam, Exposure cleared & 10m Outpost-Rested (+15% XP, +10 HP)!")
    }
}

/**
 * Enhanced Wilderness Campfire Rest supporting craftable expedition upgrades:
 * - Wool Expedition Bedroll (camp_bedroll): +22 HP, +14 MP, +3m buff duration
 * - Waxed Canvas Tent (camp_tent): pitches a visual CAMP_TENT, clears all exposure, upgrades to Tier II Outpost-Rested
 * - Hearth Brazier Kit (camp_brazier_kit): 5m campfire burn & rapid exposure clearing
 */
fun performEnhancedCampRest(
    session: GameWorldSession,
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player
    if (p.isDead) return

    val nearbyThreat = session.getActiveEnemies().any {
        !it.dead && it.disposition == CreatureDisposition.HOSTILE && hypot(it.x - p.x, it.y - p.y) <= 7.0
    }
    if (nearbyThreat) {
        setStatus(session, "Enemies nearby! Clear threats within 7 tiles before making camp.")
        return
    }

    val insulation = computeGearInsulation(p)
    val nearWarmth = session.getActiveNodes().any {
        (it.kind == NodeKind.LANTERN || it.kind == NodeKind.CAMPFIRE || it.kind == NodeKind.ANVIL_FORGE || it.kind == NodeKind.COOKING_HEARTH) &&
            hypot(it.x - p.x, it.y - p.y) <= 4.5
    }
    val food = p.inventory.firstOrNull {
        it.category == ItemCategory.CONSUMABLE && (it.restoreFood ?: 0) > 0 && it.quantity > 0
    }
    val kindling = if (!nearWarmth && session.currentInterior == null) {
        p.inventory.firstOrNull { it.templateId in setOf("oak_timber", "yew_timber", "coal") && it.quantity > 0 }
    } else null

    if (food != null) applyConsumableItem(session, food)

    val zone = session.getZone()
    var spawnedProps = false
    if (session.currentInterior == null && (kindling != null || insulation.hasBrazierKit)) {
        if (!nearWarmth && kindling != null && !insulation.hasBrazierKit) {
            consumeInventoryQty(p, kindling.templateId, 1)
        }
        if (!nearWarmth) {
            zone.nodes += WorldNode(
                id = "camp_${System.nanoTime()}",
                kind = NodeKind.CAMPFIRE,
                name = if (insulation.hasBrazierKit) "Expedition Brazier Fire" else "Traveler's Campfire",
                x = p.x + 1.1,
                y = p.y + 0.4,
                hp = 999.0,
                maxHp = 999.0,
                biome = session.currentZone,
                blocksMovement = false,
                ttl = if (insulation.hasBrazierKit) 300.0 else 150.0,
            )
            spawnedProps = true
        }
    }

    if (session.currentInterior == null && insulation.hasTent) {
        val alreadyHasTent = zone.nodes.any {
            it.interiorId == null && it.kind == NodeKind.CAMP_TENT && hypot(it.x - p.x, it.y - p.y) <= 5.0
        }
        if (!alreadyHasTent) {
            zone.nodes += WorldNode(
                id = "tent_${System.nanoTime()}",
                kind = NodeKind.CAMP_TENT,
                name = "Waxed Canvas Tent",
                x = p.x - 1.25,
                y = p.y - 0.55,
                hp = 999.0,
                maxHp = 999.0,
                biome = session.currentZone,
                blocksMovement = false,
                ttl = 240.0,
            )
            spawnedProps = true
        }
    }
    if (spawnedProps) session.rebuildPartition(session.currentZone)

    val hpGain = 38.0 + (if (insulation.hasBedroll) 22.0 else 0.0) + (if (insulation.hasTent) 18.0 else 0.0)
    val mpGain = 28.0 + (if (insulation.hasBedroll) 14.0 else 0.0) + (if (insulation.hasTent) 14.0 else 0.0)
    p.hp = min(p.maxHp, p.hp + hpGain)
    p.mp = min(p.maxMp, p.mp + mpGain)
    p.stamina = p.maxStamina
    p.rest = 100.0
    if (isNearFreshWater(session, p.x, p.y, 4.0)) {
        p.hydration = min(100.0, p.hydration + 35.0)
    }

    // Clear weather exposure based on camp gear
    val clearFactor = when {
        insulation.hasTent -> 1.0
        insulation.hasBrazierKit -> 0.85
        else -> 0.55
    }
    p.exposureWet = max(0.0, p.exposureWet * (1.0 - clearFactor))
    p.exposureCold = max(0.0, p.exposureCold * (1.0 - clearFactor))
    p.exposureHeat = max(0.0, p.exposureHeat * (1.0 - clearFactor))

    val restTier = if (insulation.hasTent) 2 else 1
    val extraDur = if (insulation.hasBedroll) 180.0 else 0.0
    applyTieredRestBuff(session, tier = restTier, extraDurationSec = extraDur)

    gainSkill(session, SkillId.SURVIVAL, 0.55 + if (insulation.hasTent) 0.25 else 0.0, null, callbacks)
    sfx.heal()
    val kits = buildList {
        if (insulation.hasTent) add("Canvas Tent")
        if (insulation.hasBedroll) add("Wool Bedroll")
        if (insulation.hasBrazierKit) add("Brazier Kit")
    }
    val kitNote = if (kits.isNotEmpty()) " [${kits.joinToString(" + ")}]" else ""
    val tierLabel = if (restTier >= 2) "Outpost-Rested (Tier II)" else "Camp-Rested (Tier I)"
    spawnParticles(session, p.x, p.y, if (restTier >= 2) "#34d399" else "#fb923c", 14, 2.3)
    spawnFloatingText(session, p.x, p.y - 1.25, tierLabel, if (restTier >= 2) "#34d399" else "#fbbf24", 1.6)
    setStatus(session, "Made camp$kitNote (+Rest 100%, +${hpGain.roundToInt()} HP, $tierLabel).")
}

// =========================================================================
// PRISTINE RESOURCE NODES, GATHERING STREAKS & RARE GEM / CURIO DROPS
// =========================================================================

fun isGatherableResourceKind(kind: NodeKind): Boolean = kind in HARVEST_NODE_SPECS

fun rollPristineNodesForZone(zone: ZoneData) {
    val biomeBonus = when (zone.id) {
        BiomeId.CALDERA, BiomeId.RUINS -> 0.02
        BiomeId.IRONCRAG, BiomeId.COAST -> 0.01
        else -> 0.0
    }
    val chance = 0.055 + biomeBonus
    for (n in zone.nodes) {
        if (isGatherableResourceKind(n.kind) && n.respawnTimer <= 0.0) {
            n.isPristine = Random.nextDouble() < chance
        } else {
            n.isPristine = false
        }
    }
}

fun rollPristineOnRespawn(node: WorldNode, player: PlayerState) {
    val spec = getHarvestNodeSpec(node.kind)
    if (spec == null) {
        node.isPristine = false
        return
    }
    val surv = player.skills[SkillId.SURVIVAL] ?: 0.0
    val discLv = player.skills[spec.skillId] ?: 0.0
    val perkBoost = if (discLv >= 50.0) 0.025 else 0.0
    val chance = (0.045 + surv * 0.0004 + perkBoost).coerceAtMost(0.11)
    node.isPristine = Random.nextDouble() < chance
}

data class GatherBonusOutcome(
    val finalQty: Int,
    val finalXp: Double,
    val wasPristine: Boolean,
    val streakLevel: Int,
    val rareDropName: String?,
)

fun applyGatherStreakAndRareDrops(
    session: GameWorldSession,
    node: WorldNode,
    baseQty: Int,
    baseXp: Double,
    callbacks: SimulationCallbacks? = null,
): GatherBonusOutcome {
    val p = session.player
    val wasPristine = node.isPristine
    node.isPristine = false

    // Advance Gathering Streak (1..5), lasts 35 seconds per harvest
    session.gatherStreak = min(5, session.gatherStreak + 1)
    session.gatherStreakTimer = 35.0
    val streak = session.gatherStreak

    val buffs = getEffectiveBuffModifiers(p.activeBuffs, getDayPhaseInfo(session.timeOfDay).darkness > 0.35)
    var qty = baseQty
    var xp = baseXp

    if (wasPristine) {
        qty *= 2
        xp *= 1.65
    }
    // Streak & Deed Mastery bonus extra material chance
    val deedBonus = computeHeroicDeedMasteryBonuses(p)
    if (streak >= 2 && Random.nextDouble() < (streak - 1) * 0.15) {
        qty += 1
    }
    if (deedBonus.bonusGatherYieldPct > 0.0 && Random.nextDouble() < deedBonus.bonusGatherYieldPct) {
        qty += 1
    }

    // Rare Gem & Curio drop chance (boosted by active Pack Tool & Lv 50 perks)
    val spec = getHarvestNodeSpec(node.kind)
    val bestTool = spec?.let { findBestPackTool(p, it.toolFamily) }
    val skillLv = spec?.let { p.skills[it.skillId] ?: 0.0 } ?: 0.0
    val perkRareMult = if (spec?.skillId == SkillId.MINING && skillLv >= 50.0) 1.55 else 1.0
    val baseRareOdds = (0.08 + (streak - 1) * 0.05 + (if (wasPristine) 0.42 else 0.0) +
        (bestTool?.rareFindBonus ?: 0.0) * 0.65 +
        buffs.treasureLuckBonus * 0.35 + buffs.gatherLuckBonus * 0.65) * perkRareMult
    var rareName: String? = null
    if (Random.nextDouble() < baseRareOdds.coerceAtMost(0.92)) {
        val rareId = when (node.kind) {
            NodeKind.ORE_COPPER -> if (Random.nextDouble() < 0.35) "gem_jade" else "gem_garnet"
            NodeKind.ORE_IRON -> when {
                Random.nextDouble() < 0.35 -> "gem_ruby"
                Random.nextDouble() < 0.50 -> "gem_sapphire"
                else -> "gem_garnet"
            }
            NodeKind.ORE_SILVER_CRYSTAL -> when {
                Random.nextDouble() < 0.42 -> "gem_sapphire"
                Random.nextDouble() < 0.72 -> "gem_amethyst"
                else -> "gem_jade"
            }
            NodeKind.ORE_MITHRIL -> when {
                wasPristine && Random.nextDouble() < 0.28 -> "gem_opal"
                Random.nextDouble() < 0.38 -> "gem_sunstone"
                Random.nextDouble() < 0.65 -> "gem_ruby"
                else -> "gem_sapphire"
            }
            NodeKind.ORE_OBSIDIAN -> when {
                Random.nextDouble() < 0.38 -> "gem_opal"
                Random.nextDouble() < 0.65 -> "gem_amethyst"
                else -> "gem_sunstone"
            }
            NodeKind.ORE_STAR_QUARTZ -> when {
                Random.nextDouble() < 0.45 -> "gem_opal"
                Random.nextDouble() < 0.75 -> "gem_sunstone"
                else -> "gem_amethyst"
            }
            NodeKind.TREE_OAK, NodeKind.TREE_ASHWOOD -> if (Random.nextDouble() < 0.40) "gem_jade" else "amber_resin"
            NodeKind.TREE_YEW, NodeKind.TREE_IRONBARK -> when {
                Random.nextDouble() < 0.45 -> "gnarled_heartwood"
                Random.nextDouble() < 0.72 -> "gem_jade"
                else -> "amber_resin"
            }
            NodeKind.TREE_ELDERWOOD -> when {
                Random.nextDouble() < 0.50 -> "gnarled_heartwood"
                Random.nextDouble() < 0.78 -> "gem_amethyst"
                else -> "amber_resin"
            }
            NodeKind.HERB_PATCH, NodeKind.FLORA_SUNPETAL -> if (Random.nextDouble() < 0.28) "gem_jade" else "dewdrop_pearl"
            NodeKind.FLORA_SILVERLEAF, NodeKind.FLORA_FROSTBLOOM -> if (Random.nextDouble() < 0.45) "dewdrop_pearl" else "gem_sapphire"
            NodeKind.FLORA_EMBERCAP -> if (Random.nextDouble() < 0.45) "gem_sunstone" else "amber_resin"
            NodeKind.FLORA_ASTRAL_LOTUS -> if (Random.nextDouble() < 0.45) "gem_opal" else "gem_amethyst"
            else -> null
        }
        if (rareId != null) {
            val gem = createItemFromTemplate(rareId, 1)
            addInventoryItem(session, gem)
            rareName = gem.name
            sfx.coin()
            spawnParticles(session, node.x, node.y, "#fde047", 14, 2.6)
            spawnFloatingText(session, node.x, node.y - 1.5, "★ Rare: ${gem.name}!", "#fde047", 1.8)
            gainSkill(session, SkillId.SURVIVAL, 0.25, null, callbacks)
        }
    }

    if (wasPristine) {
        spawnParticles(session, node.x, node.y, "#38bdf8", 12, 2.4)
        spawnFloatingText(session, node.x, node.y - 1.85, "PRISTINE HARVEST (2x)!", "#38bdf8", 1.65)
    }

    return GatherBonusOutcome(
        finalQty = qty,
        finalXp = xp,
        wasPristine = wasPristine,
        streakLevel = streak,
        rareDropName = rareName,
    )
}

// =========================================================================
// SWEET-SPOT DIAL LOCKPICKING MINIGAME + FORCE PRY
// =========================================================================

fun startLockpickSessionForNode(
    session: GameWorldSession,
    node: WorldNode,
): LockpickSessionState {
    val p = session.player
    val tier = (node.lockDifficulty ?: 1).coerceIn(1, 3)
    val tinkering = p.skills[SkillId.TINKERING] ?: 0.0
    val tactics = p.skills[SkillId.TACTICS] ?: 0.0
    val picks = p.inventory.filter { it.templateId == "lockpick" }.sumOf { it.quantity }
    val width = (38f - tier * 7f + (tinkering * 0.22).toFloat()).coerceIn(14f, 52f)
    val pryOdds = ((0.38 + tactics * 0.004 - tier * 0.08).coerceIn(0.20, 0.88) * 100.0).roundToInt()

    val state = LockpickSessionState(
        nodeId = node.id,
        chestName = node.name,
        tier = tier,
        chambersTotal = tier,
        chambersUnlocked = 0,
        sweetSpotAngle = Random.nextFloat() * 160f - 80f,
        sweetSpotWidth = width,
        pickAngle = 0f,
        cylinderTurn = 0f,
        pickStress = 0f,
        lockpicksOwned = picks,
        tinkeringLevel = tinkering.roundToInt(),
        forcePryOddsPct = pryOdds,
        isTownOwned = node.isTownOwned,
        feedbackText = if (picks > 0) {
            "Rotate the pick along the brass dial and tap Turn Cylinder to feel for the sweet spot."
        } else {
            "No Lockpicks in pack! Craft Tempered Lockpicks or use Force Pry (18 Stamina)."
        },
        feedbackColorHex = if (picks > 0) "#cbd5e1" else "#fb923c",
        lastResultKind = "idle",
    )
    session.activeLockpick = state
    return state
}

fun setLockpickDialAngle(session: GameWorldSession, angleDeg: Float) {
    val lp = session.activeLockpick ?: return
    val clamped = angleDeg.coerceIn(-90f, 90f)
    session.activeLockpick = lp.copy(
        pickAngle = clamped,
        cylinderTurn = (lp.cylinderTurn * 0.25f),
    )
}

fun nudgeLockpickDialAngle(session: GameWorldSession, deltaDeg: Float) {
    val lp = session.activeLockpick ?: return
    setLockpickDialAngle(session, lp.pickAngle + deltaDeg)
}

/**
 * Tests the lock cylinder at the current pick angle.
 * Returns true if the final chamber unlocked and the chest was automatically opened.
 */
fun testLockpickCylinder(
    session: GameWorldSession,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val lp = session.activeLockpick ?: return false
    val p = session.player
    val picks = p.inventory.filter { it.templateId == "lockpick" }.sumOf { it.quantity }
    if (picks <= 0) {
        sfx.lockpick(false)
        session.activeLockpick = lp.copy(
            lockpicksOwned = 0,
            feedbackText = "Out of Lockpicks! Use Force Pry (18 Stam) or craft more Tempered Lockpicks.",
            feedbackColorHex = "#f87171",
            lastResultKind = "bind",
        )
        return false
    }

    val targetNode = session.getActiveNodes().firstOrNull { it.id == lp.nodeId && it.respawnTimer <= 0.0 }
    if (targetNode == null) {
        session.activeLockpick = null
        return false
    }

    val delta = abs(lp.pickAngle - lp.sweetSpotAngle)
    val halfSweet = lp.sweetSpotWidth * 0.5f
    val stressReduction = (1.0 - (p.skills[SkillId.TINKERING] ?: 0.0) * 0.0035).coerceIn(0.62, 1.0)

    if (delta <= halfSweet) {
        // Sweet spot hit!
        val nextUnlocked = lp.chambersUnlocked + 1
        gainSkill(session, SkillId.TINKERING, 0.55 + lp.tier * 0.35, lp.tier * 18.0, callbacks)
        sfx.lockpick(true)
        if (nextUnlocked >= lp.chambersTotal) {
            targetNode.unlocked = true
            session.activeLockpick = null
            spawnFloatingText(session, targetNode.x, targetNode.y - 1.2, "Lock Picked!", "#fde047", 1.5)
            lootTreasureChestNode(session, targetNode, callbacks)
            return true
        } else {
            val nextSweet = Random.nextFloat() * 160f - 80f
            session.activeLockpick = lp.copy(
                chambersUnlocked = nextUnlocked,
                sweetSpotAngle = nextSweet,
                cylinderTurn = 1f,
                pickStress = max(0f, lp.pickStress - 30f),
                lockpicksOwned = picks,
                tinkeringLevel = (p.skills[SkillId.TINKERING] ?: 0.0).roundToInt(),
                feedbackText = "CLICK! Chamber $nextUnlocked/${lp.chambersTotal} set! Probe the dial for the next tumbler.",
                feedbackColorHex = "#34d399",
                lastResultKind = "click",
            )
            return false
        }
    }

    val (turnAmt, baseStress, msg, col, kind) = when {
        delta <= halfSweet * 2.4f -> Quintuple(
            0.70f,
            14f,
            "So close! The cylinder turned most of the way—nudge gently nearby.",
            "#fde047",
            "close",
        )
        delta <= halfSweet * 4.4f -> Quintuple(
            0.38f,
            24f,
            "Warm—felt the pin catch softly. Keep sweeping around this side.",
            "#38bdf8",
            "warm",
        )
        else -> Quintuple(
            0.12f,
            36f,
            "Hard bind! The pick strained sharply—try a different sector.",
            "#fb923c",
            "bind",
        )
    }

    val newStress = lp.pickStress + (baseStress * stressReduction).toFloat()
    gainSkill(session, SkillId.TINKERING, 0.14, lp.tier * 18.0, callbacks)
    sfx.lockpick(false)

    if (newStress >= 100f) {
        consumeInventoryQty(p, "lockpick", 1)
        val remainingPicks = p.inventory.filter { it.templateId == "lockpick" }.sumOf { it.quantity }
        session.activeLockpick = lp.copy(
            cylinderTurn = turnAmt,
            pickStress = 0f,
            lockpicksOwned = remainingPicks,
            feedbackText = if (remainingPicks > 0) {
                "Pick snapped! Loaded a fresh lockpick ($remainingPicks left). Adjust angle before turning."
            } else {
                "Last lockpick snapped! Try Force Pry (18 Stamina) or step back to craft more."
            },
            feedbackColorHex = "#f87171",
            lastResultKind = "snapped",
        )
    } else {
        session.activeLockpick = lp.copy(
            cylinderTurn = turnAmt,
            pickStress = newStress.coerceAtMost(99f),
            lockpicksOwned = picks,
            feedbackText = msg,
            feedbackColorHex = col,
            lastResultKind = kind,
        )
    }
    return false
}

/**
 * Warrior Force Pry option right inside the lockpicking modal.
 * Returns true if the chest burst open and was looted.
 */
fun forcePryLockpickModal(
    session: GameWorldSession,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val lp = session.activeLockpick ?: return false
    val p = session.player
    val targetNode = session.getActiveNodes().firstOrNull { it.id == lp.nodeId && it.respawnTimer <= 0.0 }
    if (targetNode == null) {
        session.activeLockpick = null
        return false
    }
    if (p.stamina < 18.0) {
        sfx.lockpick(false)
        session.activeLockpick = lp.copy(
            feedbackText = "Not enough Stamina to Force Pry (requires 18 Stamina).",
            feedbackColorHex = "#fb923c",
            lastResultKind = "bind",
        )
        return false
    }
    p.stamina -= 18.0
    val pryOdds = lp.forcePryOddsPct / 100.0
    if (Random.nextDouble() < pryOdds) {
        targetNode.unlocked = true
        session.activeLockpick = null
        sfx.lockpick(true)
        spawnFloatingText(session, targetNode.x, targetNode.y - 1.2, "Pried Open!", "#fbbf24", 1.4)
        lootTreasureChestNode(session, targetNode, callbacks)
        return true
    } else {
        sfx.lockpick(false)
        session.activeLockpick = lp.copy(
            cylinderTurn = 0.15f,
            feedbackText = "Pry slipped (-18 Stam)! Lock held firm—try again or pick the tumblers.",
            feedbackColorHex = "#fb923c",
            lastResultKind = "bind",
        )
        return false
    }
}

private data class Quintuple<A, B, C, D, E>(val a: A, val b: B, val c: C, val d: D, val e: E)
