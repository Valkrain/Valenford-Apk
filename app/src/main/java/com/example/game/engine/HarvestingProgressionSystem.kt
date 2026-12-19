package com.example.game.engine

import com.example.game.audio.sfx
import com.example.game.data.*
import com.example.game.model.*
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Resource Harvesting Engine:
 * - Enforced skill gates with auto-used Pack Tool tier grace & bonuses
 * - Relaxed auto-swing strike rhythm, hit wobble, fracture/cleave perks & debris particles
 * - Mining, Lumberjacking & Alchemy Lv 0-100 milestone perks
 * - Rare world harvesting events (Motherlode, Cracked Geode, Hollow-Log Stash, Blooming Surge, Guardian Flush)
 * - Active Gatherer Sense radar pulse & highlighted node detection
 */

fun computeAutoGatherCooldown(player: PlayerState, node: WorldNode): Double {
    val spec = getHarvestNodeSpec(node.kind) ?: return 0.34
    val tool = findBestPackTool(player, spec.toolFamily)
    val toolMult = tool?.swingCooldownMult ?: 1.04
    val hasVerdantBrew = player.activeBuffs.any { it.kind == BuffKind.BREW_VERDANT_HARVESTER && it.remainingSec > 0.0 }
    val brewMult = if (hasVerdantBrew) 0.80 else 1.0
    val base = if (spec.skillId == SkillId.ALCHEMY) 0.30 else 0.36
    return (base * toolMult * brewMult).coerceIn(0.20, 0.42)
}

fun performResourceNodeHarvest(
    session: GameWorldSession,
    node: WorldNode,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val p = session.player
    val spec = getHarvestNodeSpec(node.kind) ?: return false
    val gatherSkill = spec.skillId
    val skillVal = p.skills[gatherSkill] ?: 0.0
    val bestTool = findBestPackTool(p, spec.toolFamily)
    val toolGrace = bestTool?.skillGateGrace ?: 0
    val effectiveSkill = skillVal + toolGrace

    // 1. Enforced Skill Gate Check
    if (effectiveSkill < spec.minSkill) {
        session.autoGatherTargetNodeId = null
        node.hitShakeSec = 0.14
        node.lastHitAccentHex = "#ef4444"
        when (gatherSkill) {
            SkillId.LUMBERJACKING -> sfx.chop(calcAudioPan(node.x, p.x))
            SkillId.MINING -> sfx.mine(calcAudioPan(node.x, p.x))
            else -> sfx.herb(calcAudioPan(node.x, p.x))
        }
        spawnParticles(session, node.x, node.y, "#f87171", 5, 1.5)
        spawnFloatingText(
            session,
            node.x,
            node.y - 1.05,
            "Needs ${getSkillDisplayName(gatherSkill)} ${spec.minSkill}",
            "#f87171",
            1.4,
        )
        val graceHint = if (bestTool != null) " (${bestTool.name} gives +$toolGrace grace)" else " (Carry a ${spec.toolFamily.label} for grace & speed)"
        setStatus(
            session,
            "${spec.displayName} requires ${getSkillDisplayName(gatherSkill)} ${spec.minSkill} (You: ${skillVal.toInt()})$graceHint. Train in ${spec.trainingHint}.",
        )
        return false
    }

    // 2. Auto-Swing Strike Power, Visual Recoil & Lv 30 Strike Perks
    val isDark = getDayPhaseInfo(session.timeOfDay).darkness > 0.35
    val buffs = getEffectiveBuffModifiers(p.activeBuffs, isDark)
    val streakSpeedMult = 1.0 + session.gatherStreak * 0.08
    val toolPowerMult = bestTool?.powerMult ?: 1.0
    val hasVerdantBrew = p.activeBuffs.any { it.kind == BuffKind.BREW_VERDANT_HARVESTER && it.remainingSec > 0.0 }
    val brewPowerMult = if (hasVerdantBrew) 1.22 else 1.0

    var hitPower = if (gatherSkill == SkillId.ALCHEMY) {
        (16.0 + skillVal * 0.48) * toolPowerMult * streakSpeedMult * brewPowerMult
    } else {
        (13.0 + skillVal * 0.38) * toolPowerMult * streakSpeedMult * brewPowerMult
    }

    var strikePerkLabel: String? = null
    if (gatherSkill == SkillId.MINING && skillVal >= 30.0 && Random.nextDouble() < 0.20) {
        hitPower *= 2.0
        strikePerkLabel = "Fracture Cleave!"
    } else if (gatherSkill == SkillId.LUMBERJACKING && skillVal >= 30.0 && Random.nextDouble() < 0.20) {
        hitPower *= 2.0
        strikePerkLabel = "Heartwood Split!"
    }

    node.hp -= hitPower
    node.hitShakeSec = if (strikePerkLabel != null) 0.28 else 0.20
    node.lastHitAccentHex = bestTool?.accentHex ?: spec.accentHex

    when (gatherSkill) {
        SkillId.LUMBERJACKING -> sfx.chop(calcAudioPan(node.x, p.x))
        SkillId.MINING -> sfx.mine(calcAudioPan(node.x, p.x))
        else -> sfx.herb(calcAudioPan(node.x, p.x))
    }

    val chipCount = when {
        strikePerkLabel != null -> 12
        node.isPristine -> 10
        else -> 7
    }
    spawnParticles(
        session,
        node.x,
        node.y,
        if (node.isPristine) "#fde047" else spec.chipColorHex,
        chipCount,
        if (strikePerkLabel != null) 2.5 else 1.9,
    )
    if (bestTool != null) {
        spawnParticles(session, node.x, node.y - 0.15, bestTool.accentHex, 4, 2.2)
    }

    if (node.hp > 0.0) {
        gainSkill(session, gatherSkill, 0.14, spec.minSkill.toDouble(), callbacks)
        if (strikePerkLabel != null) {
            spawnFloatingText(session, node.x, node.y - 1.15, "$strikePerkLabel -${hitPower.roundToInt()}", "#fde047", 1.0)
        } else {
            spawnFloatingText(session, node.x, node.y - 0.9, "-${hitPower.roundToInt()}", bestTool?.accentHex ?: "#cbd5e1", 0.72)
        }
        session.autoGatherTargetNodeId = node.id
        return false
    }

    // 3. Node Depleted — Respawn & Lv 90 Rapid Regrowth / Seam Mastery
    session.autoGatherTargetNodeId = null
    val penalty = computeNodeDepletionPenalty(node, session.getZone().nodes)
    var effectiveRespawnSec = penalty.effectiveSeconds.toDouble()
    var regrowthTag = ""
    if (gatherSkill == SkillId.LUMBERJACKING && skillVal >= 90.0 && Random.nextDouble() < 0.25) {
        effectiveRespawnSec *= 0.55
        regrowthTag = " [Roots Intact]"
    } else if (gatherSkill == SkillId.MINING && skillVal >= 90.0 && Random.nextDouble() < 0.25) {
        effectiveRespawnSec = spec.respawnBaseSec.toDouble()
    }
    node.hp = 0.0
    node.respawnTimer = effectiveRespawnSec
    session.rebuildBlockedNodeGridsForZone(session.currentZone)

    // Career counters
    when (gatherSkill) {
        SkillId.MINING -> p.totalNodesMined += 1
        SkillId.LUMBERJACKING -> p.totalTreesFelled += 1
        SkillId.ALCHEMY -> p.totalFloraHarvested += 1
        else -> Unit
    }

    // 4. Compute Yield & Seasonal / Skill / Tool Bonuses
    val season = getSeasonForDay(session.dayCount)
    val isBerryPatch = node.kind == NodeKind.HERB_PATCH &&
        (node.name.contains("Berry", ignoreCase = true) || Random.nextDouble() < 0.35)
    val herbBoost = if (gatherSkill == SkillId.ALCHEMY) {
        getSeasonalHerbBoost(season, isBerryPatch)
    } else {
        null
    }

    val yieldTemplate = if (isBerryPatch) "wild_berries" else spec.yieldTemplateId
    var baseQty = spec.baseQty + (herbBoost?.bonusHerbQty ?: 0)
    // Skill scaling bonus
    if (skillVal >= spec.minSkill + 25 && Random.nextDouble() < 0.45) {
        baseQty += 1
    }
    // Tool bonus extra yield
    if (bestTool != null && Random.nextDouble() < bestTool.extraYieldChance) {
        baseQty += 1
    }
    // High-level milestone guaranteed bonus
    if (gatherSkill == SkillId.MINING && skillVal >= 70.0) baseQty += 1
    if (gatherSkill == SkillId.LUMBERJACKING && skillVal >= 90.0) baseQty += 1
    if (gatherSkill == SkillId.ALCHEMY && skillVal >= 50.0) baseQty += 1

    val baseXp = if (isBerryPatch) 0.42 else spec.baseXp
    val outcome = applyGatherStreakAndRareDrops(session, node, baseQty, baseXp, callbacks)
    var qty = outcome.finalQty
    val xp = outcome.finalXp

    // 5. Discipline-Specific Side Drops & Perks
    val extraNotes = mutableListOf<String>()
    if (gatherSkill == SkillId.MINING) {
        val coalChance = if (skillVal >= 15.0) 0.42 else 0.24
        if (Random.nextDouble() < coalChance) {
            addInventoryItem(session, createItemFromTemplate("coal", 1))
            extraNotes += "+Coal"
        }
    } else if (gatherSkill == SkillId.LUMBERJACKING) {
        if (skillVal >= 15.0 && node.kind != NodeKind.TREE_OAK && Random.nextDouble() < 0.30) {
            addInventoryItem(session, createItemFromTemplate("oak_timber", 1))
            extraNotes += "+Kindling"
        }
        if (skillVal >= 50.0 && Random.nextDouble() < 0.24) {
            val sapId = if (Random.nextDouble() < 0.55) "amber_resin" else "gnarled_heartwood"
            val sapItem = createItemFromTemplate(sapId, 1)
            addInventoryItem(session, sapItem)
            extraNotes += "+${sapItem.name}"
        }
        if (skillVal >= 70.0) {
            p.stamina = min(p.maxStamina, p.stamina + 14.0)
            p.activeBuffs.removeAll { it.kind == BuffKind.CANOPY_STRIDE }
            p.activeBuffs += TimedBuff(
                id = "buff_canopy_stride_${System.nanoTime()}",
                kind = BuffKind.CANOPY_STRIDE,
                label = "Canopy Stride",
                color = "#4ade80",
                remainingSec = 18.0,
                durationSec = 18.0,
                summary = "+16% Move Speed · +40% Stam Regen",
            )
            extraNotes += "Canopy Stride"
        }
    } else if (gatherSkill == SkillId.ALCHEMY) {
        val feyChance = 0.16 + (if (skillVal >= 50.0) 0.14 else 0.0) + (herbBoost?.bonusFeyDustChance ?: 0.0)
        if (Random.nextDouble() < feyChance) {
            addInventoryItem(session, createItemFromTemplate("fey_dust", 1))
            extraNotes += "+Fey-Pollen"
        }
        val amberChance = herbBoost?.bonusAmberChance ?: 0.0
        if (amberChance > 0.0 && Random.nextDouble() < amberChance) {
            addInventoryItem(session, createItemFromTemplate("amber_resin", 1))
            extraNotes += "+Amber Resin"
        }
        if (skillVal >= 90.0 && outcome.wasPristine) {
            p.hp = min(p.maxHp, p.hp + 25.0)
            p.mp = min(p.maxMp, p.mp + 25.0)
            p.stamina = min(p.maxStamina, p.stamina + 25.0)
            spawnParticles(session, p.x, p.y, "#34d399", 14, 2.5)
            extraNotes += "Verdant Aura (+25 Vitals)"
        }
    }

    // 6. Rare Harvesting World Events
    val rareEventChance = (0.09 + (bestTool?.rareFindBonus ?: 0.0) * 0.45 +
        (if (outcome.wasPristine) 0.18 else 0.0) +
        (if (session.gatherStreak >= 3) 0.06 else 0.0) +
        buffs.gatherLuckBonus * 0.20 +
        when {
            gatherSkill == SkillId.MINING && skillVal >= 90.0 -> 0.16
            gatherSkill == SkillId.MINING && skillVal >= 50.0 -> 0.08
            gatherSkill == SkillId.LUMBERJACKING && skillVal >= 50.0 -> 0.09
            gatherSkill == SkillId.ALCHEMY && skillVal >= 50.0 -> 0.08
            else -> 0.0
        }).coerceAtMost(0.45)

    var eventNote = ""
    if (Random.nextDouble() < rareEventChance) {
        p.totalRareHarvestEvents += 1
        when (gatherSkill) {
            SkillId.MINING -> {
                if (Random.nextDouble() < 0.52) {
                    // Motherlode Burst
                    qty += 2
                    val gemId = listOf("gem_garnet", "gem_sapphire", "gem_sunstone", "gem_amethyst").random()
                    val gem = createItemFromTemplate(gemId, 1)
                    addInventoryItem(session, gem)
                    sfx.landmark()
                    spawnParticles(session, node.x, node.y, "#fde047", 18, 3.0)
                    spawnFloatingText(session, node.x, node.y - 1.45, "★ MOTHERLODE BURST!", "#fde047", 1.7)
                    eventNote = " ★ Motherlode (+2 ore & ${gem.name})!"
                } else {
                    // Unearthed Frontier Geode
                    addInventoryItem(session, createItemFromTemplate("cracked_geode", 1))
                    sfx.skillUp()
                    spawnParticles(session, node.x, node.y, "#38bdf8", 16, 2.8)
                    spawnFloatingText(session, node.x, node.y - 1.45, "★ Unearthed Geode!", "#38bdf8", 1.6)
                    eventNote = " ★ Unearthed Frontier Geode (crack in Pack)!"
                }
            }
            SkillId.LUMBERJACKING -> {
                // Hollow-Log Stash
                val coins = 14 + Random.nextInt(18) + (spec.minSkill / 3)
                p.gold += coins
                val stashId = listOf("amber_resin", "gnarled_heartwood", "iron_arrow", "copper_arrow").random()
                val stashQty = if (stashId.endsWith("_arrow")) 8 else 1
                val stashItem = createItemFromTemplate(stashId, stashQty)
                addInventoryItem(session, stashItem)
                sfx.landmark()
                spawnParticles(session, node.x, node.y, "#fbbf24", 16, 2.6)
                spawnFloatingText(session, node.x, node.y - 1.45, "★ Hollow-Log Stash!", "#fbbf24", 1.6)
                eventNote = " ★ Hollow-Log Stash (+${coins}g & ${stashQty}x ${stashItem.name})!"
            }
            SkillId.ALCHEMY -> {
                // Blooming Surge
                qty += 2
                addInventoryItem(session, createItemFromTemplate("fey_dust", 1))
                p.mp = min(p.maxMp, p.mp + 18.0)
                p.stamina = min(p.maxStamina, p.stamina + 18.0)
                sfx.alchemy()
                spawnParticles(session, node.x, node.y, "#e879f9", 18, 2.8)
                spawnFloatingText(session, node.x, node.y - 1.45, "★ Blooming Surge!", "#e879f9", 1.6)
                eventNote = " ★ Blooming Surge (+2 bloom, Fey-Pollen & +18 MP/Stam)!"
            }
            else -> Unit
        }
        awardFame(session, 4, "rare harvesting discovery")
    }

    // Rare frontier guardian flush on wild high-tier veins/groves (never in town or interiors, never if low HP)
    val isWildFrontier = session.currentInterior == null &&
        session.currentZone != BiomeId.VALENFORD &&
        spec.isHighTier &&
        p.hp > p.maxHp * 0.45
    if (isWildFrontier && Random.nextDouble() < 0.055) {
        val guardDefId = if (gatherSkill == SkillId.MINING) {
            "enemy_valenford_harvest_guardian_golem"
        } else {
            "enemy_woods_harvest_bramble_sprite"
        }
        val guardDef = requireNotNull(WorldRegistry.enemy(guardDefId))
        val guardKind = guardDef.enemyKind
        val guardName = guardDef.name
        val zone = session.getZone()
        val gx = (node.x + (if (Random.nextBoolean()) 1.2 else -1.2)).coerceIn(4.0, (zone.map.width - 5).toDouble())
        val gy = (node.y + (if (Random.nextBoolean()) 1.2 else -1.2)).coerceIn(4.0, (zone.map.height - 5).toDouble())
        val guardHp = guardDef.baseStats.hp + spec.minSkill * 1.15
        zone.enemies += Enemy(
            id = "harvest_guard_${System.nanoTime()}",
            kind = guardKind,
            name = guardName,
            disposition = guardDef.baseStats.disposition,
            alignment = guardDef.baseStats.alignment,
            provoked = true,
            x = gx,
            y = gy,
            homeX = gx,
            homeY = gy,
            hp = guardHp,
            maxHp = guardHp,
            damage = guardDef.baseStats.damage + spec.minSkill * 0.14,
            speed = guardDef.baseStats.speed,
            aggroRange = guardDef.baseStats.aggroRange,
            attackRange = guardDef.baseStats.attackRange,
            attackCooldown = guardDef.baseStats.attackCooldown,
            lootTable = listOf(spec.yieldTemplateId) + guardDef.lootDropIds,
            goldDrop = (guardDef.xpOrCurrencyRewards.goldMin + spec.minSkill / 2) to (guardDef.xpOrCurrencyRewards.goldMax + spec.minSkill),
            zoneId = session.currentZone,
        )
        session.rebuildPartition(session.currentZone)
        spawnParticles(session, gx, gy, spec.accentHex, 16, 2.8)
        spawnFloatingText(session, gx, gy - 1.2, "Awakened $guardName!", "#fb923c", 1.7)
        eventNote += " Disturbed a $guardName!"
    }

    val item = createItemFromTemplate(yieldTemplate, qty)
    addInventoryItem(session, item)
    gainSkill(session, gatherSkill, xp, spec.minSkill.toDouble(), callbacks)

    val streakTag = if (outcome.streakLevel >= 2) " (Streak x${outcome.streakLevel})" else ""
    val pristineTag = if (outcome.wasPristine) "Pristine " else ""
    val rareTag = outcome.rareDropName?.let { " + ★ $it" } ?: ""
    val extraJoined = if (extraNotes.isNotEmpty()) " (${extraNotes.joinToString(", ")})" else ""
    val toolTag = bestTool?.let { " [${it.materialLabel} ${it.family.label}]" } ?: ""
    val seasonTag = if (herbBoost != null && herbBoost.bonusHerbQty > 0) herbBoost.note?.let { " [$it]" } ?: "" else ""

    spawnFloatingText(
        session,
        node.x,
        node.y - 1.0,
        "+${qty}x ${item.name}",
        if (outcome.wasPristine) "#38bdf8" else spec.accentHex,
        1.25,
    )
    setStatus(
        session,
        "Harvested ${pristineTag}${qty}x ${item.name}$extraJoined$toolTag$streakTag$rareTag$seasonTag$regrowthTag$eventNote",
    )
    return true
}

fun crackGeodeItem(
    session: GameWorldSession,
    item: GameItem,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val p = session.player
    consumeInventoryQty(p, item.templateId, 1)
    val miningLv = p.skills[SkillId.MINING] ?: 0.0

    val gemPool = when {
        miningLv >= 65.0 -> listOf("gem_opal", "gem_amethyst", "gem_sunstone", "gem_ruby")
        miningLv >= 35.0 -> listOf("gem_sapphire", "gem_ruby", "gem_sunstone", "gem_jade")
        else -> listOf("gem_garnet", "gem_jade", "gem_sapphire")
    }
    val gem1 = createItemFromTemplate(gemPool.random(), 1)
    addInventoryItem(session, gem1)

    val shardId = when {
        miningLv >= 70.0 && Random.nextDouble() < 0.45 -> "star_ore"
        miningLv >= 45.0 && Random.nextDouble() < 0.55 -> "mithril_ore"
        else -> "silver_crystal"
    }
    val shardQty = if (miningLv >= 50.0 && Random.nextBoolean()) 2 else 1
    val shard = createItemFromTemplate(shardId, shardQty)
    addInventoryItem(session, shard)

    gainSkill(session, SkillId.MINING, 0.85, null, callbacks)
    sfx.mine(0f)
    sfx.landmark()
    spawnParticles(session, p.x, p.y, "#38bdf8", 16, 2.6)
    spawnFloatingText(session, p.x, p.y - 1.2, "Cracked Geode: ${gem1.name}!", "#38bdf8", 1.55)
    setStatus(session, "Cracked open ${item.name} → ${gem1.name} + ${shardQty}x ${shard.name}!")
    syncEncumbranceStatus(session)
    return true
}

fun triggerGathererSense(session: GameWorldSession): Boolean {
    val p = session.player
    if (p.isDead) {
        setStatus(session, "Spirits cannot channel Gatherer Sense.")
        return false
    }
    val stats = computeGathererSenseStats(p)
    if (!stats.unlocked) {
        setStatus(
            session,
            "Gatherer Sense unlocks at Lv.15 in Mining, Lumberjacking, or Alchemy (Highest: ${stats.bestSkillName} ${stats.bestSkillLevel}).",
        )
        return false
    }
    if (p.gathererSenseCooldownSec > 0.0) {
        setStatus(session, "Gatherer Sense recharging (${p.gathererSenseCooldownSec.roundToInt()}s).")
        return false
    }

    p.gathererSenseCooldownSec = stats.cooldownSec
    session.gathererSenseHighlightTimer = stats.highlightDurationSec
    session.gathererSenseRadius = stats.radiusTiles
    session.gathererSensePulses += GathererSensePulse(
        x = p.x,
        y = p.y,
        maxRadius = stats.radiusTiles,
        elapsedSec = 0.0,
        durationSec = 1.35,
        highlightDurationSec = stats.highlightDurationSec,
        colorHex = "#34d399",
    )

    val activeNodes = session.getActiveNodes()
    var pristineCount = 0
    var richCount = 0
    var totalResourceCount = 0
    for (n in activeNodes) {
        if (n.respawnTimer > 0.0) continue
        val spec = getHarvestNodeSpec(n.kind) ?: continue
        val d = hypot(n.x - p.x, n.y - p.y)
        if (d <= stats.radiusTiles) {
            totalResourceCount++
            if (n.isPristine) pristineCount++
            else if (spec.isHighTier) richCount++
        }
    }

    sfx.cast()
    spawnParticles(session, p.x, p.y, "#34d399", 14, 2.6)
    val headline = when {
        pristineCount > 0 -> "Sense: $pristineCount Pristine, $richCount Rich!"
        richCount > 0 -> "Sense: $richCount High-Tier Nodes!"
        totalResourceCount > 0 -> "Sense: $totalResourceCount Nodes Nearby"
        else -> "Sense: No Nodes in ${stats.radiusTiles.toInt()}t"
    }
    spawnFloatingText(session, p.x, p.y - 1.35, headline, "#34d399", 1.5)
    setStatus(
        session,
        "Gatherer Sense (${stats.radiusTiles.toInt()}t radius): $pristineCount Pristine, $richCount High-Tier, $totalResourceCount total resource nodes highlighted for ${stats.highlightDurationSec.toInt()}s.",
    )
    return true
}
