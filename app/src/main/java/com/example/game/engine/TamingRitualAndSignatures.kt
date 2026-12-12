package com.example.game.engine

import com.example.game.audio.CreatureAudioEvent
import com.example.game.audio.sfx
import com.example.game.data.*
import com.example.game.model.*
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Multi-step Calming & Bonding Taming Ritual + Unique 32-Species Companion Signature Abilities.
 */

fun startTamingRitual(
    session: GameWorldSession,
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player
    if (p.isDead) {
        setStatus(session, "Spirits cannot tame beasts — resurrect first.")
        return
    }

    // If a ritual is already active and target is still nearby, refocus/keep it open
    session.activeTaming?.let { existing ->
        val stillThere = session.getActiveEnemies().firstOrNull { !it.dead && it.id == existing.targetEnemyId }
        if (stillThere != null && hypot(stillThere.x - p.x, stillThere.y - p.y) <= 5.5) {
            setStatus(session, "Calming ${stillThere.name} (${existing.calmProgress.roundToInt()}% calm). Use Soothe, Bait, or Bind!")
            return
        } else {
            session.activeTaming = null
        }
    }

    val target = session.getActiveEnemies()
        .filter { !it.dead && hypot(it.x - p.x, it.y - p.y) <= 4.2 }
        .minByOrNull { hypot(it.x - p.x, it.y - p.y) }

    if (target == null) {
        setStatus(session, "Move within 4 tiles of a wild creature to begin a Taming Ritual.")
        return
    }

    val eval = evaluateTamingAttempt(target, p, requireLureUpfront = false)
    if (!eval.canAttempt) {
        sfx.tame(false)
        spawnFloatingText(session, target.x, target.y - 1.1, eval.shortTag, "#f87171", 1.3)
        setStatus(session, "Cannot tame ${target.name}: ${eval.missingReasons.joinToString(" · ")}")
        return
    }

    if (target.kind !in p.encounteredCreatures) {
        p.encounteredCreatures += target.kind
    }

    // Calculate starting calm from skill surplus and weakened state
    val tamingSkill = p.skills[SkillId.TAMING] ?: 0.0
    val surplus = max(0.0, tamingSkill - eval.spec.minTaming)
    val hpRatio = if (target.maxHp > 0.0) (target.hp / target.maxHp).coerceIn(0.0, 1.0) else 1.0
    val initialCalm = (12.0 + min(22.0, surplus * 0.45) + (1.0 - hpRatio) * 16.0).coerceIn(10.0, 46.0)

    target.provoked = false
    target.aiState = AiState.IDLE
    p.facing = computeFacingToward(p.x, p.y, target.x, target.y)
    session.lockedEnemyId = target.id

    val favoredLabel = eval.spec.favoredBaitId?.let { getItemDisplayName(it) }
    val hint = if (favoredLabel != null) {
        "Approach calmly or offer $favoredLabel for a Bond Synergy boost!"
    } else {
        "Soothe gently or offer a treat to raise Calm to 80%+ before Binding."
    }

    session.activeTaming = ActiveTamingSession(
        targetEnemyId = target.id,
        targetKind = target.kind,
        targetName = target.name,
        rarityLabel = eval.spec.rarityLabel,
        calmProgress = initialCalm,
        patience = eval.spec.maxPatience,
        maxPatience = eval.spec.maxPatience,
        stepsTaken = 0,
        baitsOffered = 0,
        favoredBaitUsed = false,
        lastFeedback = hint,
    )

    sfx.creatureSound(target.kind, CreatureAudioEvent.AMBIENT, calcAudioPan(target.x, p.x))
    spawnParticles(session, target.x, target.y, "#38bdf8", 8, 1.6)
    spawnFloatingText(session, target.x, target.y - 1.2, "Calming Ritual...", "#38bdf8", 1.2)
    setStatus(session, "Began calming ${target.name} (${eval.spec.rarityLabel.label}). Raise Calm to 80%+ to Bind!")
}

fun performTamingSoothe(
    session: GameWorldSession,
    callbacks: SimulationCallbacks? = null,
) {
    val active = session.activeTaming ?: return
    val p = session.player
    val target = session.getActiveEnemies().firstOrNull { !it.dead && it.id == active.targetEnemyId }
    if (target == null) {
        cancelTamingRitual(session, "Target is no longer nearby.")
        return
    }
    if (hypot(target.x - p.x, target.y - p.y) > 5.6) {
        cancelTamingRitual(session, "${target.name} moved too far away.")
        return
    }

    val spec = getCreatureTamingSpec(target)
    val tamingSkill = p.skills[SkillId.TAMING] ?: 0.0
    val surplus = max(0.0, tamingSkill - spec.minTaming)
    val baseGain = (88.0 / max(2, spec.calmSteps)) * (0.72 + min(0.45, surplus * 0.012))
    val jitter = Random.nextDouble(-5.0, 7.0)
    val resistChance = when (spec.rarityLabel) {
        CreatureRarity.COMMON -> 0.08
        CreatureRarity.WILD -> 0.16
        CreatureRarity.RARE -> 0.24
        CreatureRarity.MYTHIC -> 0.30
        CreatureRarity.APEX -> 0.36
    } - min(0.18, surplus * 0.004)

    p.facing = computeFacingToward(p.x, p.y, target.x, target.y)
    gainSkill(session, SkillId.TAMING, 0.22 + spec.minTaming * 0.004, spec.minTaming, callbacks)

    if (Random.nextDouble() < max(0.04, resistChance)) {
        val nextPatience = active.patience - 1
        val slightGain = max(4.0, baseGain * 0.35)
        val nextCalm = (active.calmProgress + slightGain).coerceAtMost(100.0)
        if (nextPatience <= 0) {
            failTamingRitual(session, target, "${target.name} lost patience and broke off!")
            return
        }
        session.activeTaming = active.copy(
            calmProgress = nextCalm,
            patience = nextPatience,
            stepsTaken = active.stepsTaken + 1,
            lastFeedback = "${target.name} bristled nervously! (+${slightGain.roundToInt()}% Calm, -1 Patience). Offer bait to steady it.",
        )
        sfx.creatureSound(target.kind, CreatureAudioEvent.AGGRO, calcAudioPan(target.x, p.x))
        spawnParticles(session, target.x, target.y, "#fb923c", 6, 1.8)
        spawnFloatingText(session, target.x, target.y - 1.1, "Restless (-1 Pat)", "#fb923c", 1.1)
    } else {
        val gain = max(12.0, baseGain + jitter)
        val nextCalm = (active.calmProgress + gain).coerceAtMost(100.0)
        val feedback = if (nextCalm >= 100.0) {
            "${target.name} is completely serene! Tap Bind Bond to seal your partnership."
        } else if (nextCalm >= 80.0) {
            "${target.name} trusts you (${nextCalm.roundToInt()}% Calm) — ready to Bind Bond!"
        } else {
            "Gentle tones soothe ${target.name} (+${gain.roundToInt()}% Calm)."
        }
        session.activeTaming = active.copy(
            calmProgress = nextCalm,
            stepsTaken = active.stepsTaken + 1,
            lastFeedback = feedback,
        )
        sfx.tame(true)
        spawnParticles(session, target.x, target.y, "#34d399", 8, 1.7)
        spawnFloatingText(session, target.x, target.y - 1.1, "+${gain.roundToInt()}% Calm", "#34d399", 1.1)
    }
}

fun performTamingOfferBait(
    session: GameWorldSession,
    callbacks: SimulationCallbacks? = null,
) {
    val active = session.activeTaming ?: return
    val p = session.player
    val target = session.getActiveEnemies().firstOrNull { !it.dead && it.id == active.targetEnemyId }
    if (target == null) {
        cancelTamingRitual(session, "Target is no longer nearby.")
        return
    }

    val spec = getCreatureTamingSpec(target)
    val picked = pickBestBaitForSpec(p, spec)
    if (picked == null) {
        val wanted = spec.favoredBaitId?.let { getItemDisplayName(it) } ?: "Beast Taming Treat"
        session.activeTaming = active.copy(
            lastFeedback = "No bait carried! Bring $wanted, Berries, or Treats to offer.",
        )
        sfx.tame(false)
        setStatus(session, "No bait/lures in pack. Carry $wanted or Beast Taming Treats.")
        return
    }

    val (baitInfo, isFavored) = picked
    consumeInventoryQty(p, baitInfo.templateId, 1)

    val calmGain = if (isFavored) baitInfo.baseCalmBoost * 1.45 + 10.0 else baitInfo.baseCalmBoost
    val nextCalm = (active.calmProgress + calmGain).coerceAtMost(100.0)
    val patienceBoost = baitInfo.patienceRestore + (if (isFavored) 1 else 0)
    val nextPatience = min(active.maxPatience, active.patience + patienceBoost)

    gainSkill(session, SkillId.TAMING, 0.35 + spec.minTaming * 0.005, spec.minTaming, callbacks)

    val feedback = if (isFavored) {
        "Favored Synergy! ${target.name} adores ${baitInfo.label} (+${calmGain.roundToInt()}% Calm, +Patience, +Bond bonus)!"
    } else {
        "Offered ${baitInfo.label} (+${calmGain.roundToInt()}% Calm, +Patience)."
    }

    session.activeTaming = active.copy(
        calmProgress = nextCalm,
        patience = nextPatience,
        stepsTaken = active.stepsTaken + 1,
        baitsOffered = active.baitsOffered + 1,
        favoredBaitUsed = active.favoredBaitUsed || isFavored,
        lastFeedback = feedback,
    )

    sfx.tame(true)
    spawnParticles(session, target.x, target.y, if (isFavored) "#fbbf24" else "#38bdf8", if (isFavored) 14 else 9, 2.1)
    spawnFloatingText(
        session,
        target.x,
        target.y - 1.15,
        if (isFavored) "Favored! +${calmGain.roundToInt()}%" else "+${calmGain.roundToInt()}% Calm",
        if (isFavored) "#fbbf24" else "#38bdf8",
        1.25,
    )
}

fun performTamingBind(
    session: GameWorldSession,
    callbacks: SimulationCallbacks? = null,
) {
    val active = session.activeTaming ?: return
    val p = session.player
    val target = session.getActiveEnemies().firstOrNull { !it.dead && it.id == active.targetEnemyId }
    if (target == null) {
        cancelTamingRitual(session, "Target is no longer nearby.")
        return
    }

    if (active.calmProgress < 80.0) {
        session.activeTaming = active.copy(
            lastFeedback = "Calm must reach at least 80% before Binding (now ${active.calmProgress.roundToInt()}%).",
        )
        sfx.tame(false)
        return
    }

    val spec = getCreatureTamingSpec(target)
    val reqItem = spec.requiredItem
    // If a special binding lure/seal is required and wasn't already offered during the ritual, check & consume it now
    if (reqItem != null && !active.favoredBaitUsed) {
        val owned = getInventoryResourceQty(p, reqItem.templateId)
        if (owned < reqItem.quantity) {
            val iName = getItemDisplayName(reqItem.templateId)
            session.activeTaming = active.copy(
                lastFeedback = "Binding ${target.name} requires ${reqItem.quantity}x $iName (craft or buy from merchants).",
            )
            sfx.tame(false)
            setStatus(session, "Need ${reqItem.quantity}x $iName to bind ${target.name}.")
            return
        }
        if (reqItem.consume) {
            consumeInventoryQty(p, reqItem.templateId, reqItem.quantity)
        }
    }

    val tamingSkill = p.skills[SkillId.TAMING] ?: 0.0
    val bindOdds = if (active.calmProgress >= 99.5) 1.0 else (0.76 + (active.calmProgress - 80.0) * 0.012 + (if (active.favoredBaitUsed) 0.08 else 0.0)).coerceIn(0.75, 1.0)
    val xpGain = 0.85 + spec.minTaming * 0.018

    if (Random.nextDouble() > bindOdds) {
        val nextPatience = active.patience - 1
        gainSkill(session, SkillId.TAMING, xpGain * 0.4, spec.minTaming, callbacks)
        if (nextPatience <= 0) {
            failTamingRitual(session, target, "${target.name} resisted the final bond and fled!")
            return
        }
        session.activeTaming = active.copy(
            calmProgress = max(62.0, active.calmProgress - 14.0),
            patience = nextPatience,
            lastFeedback = "${target.name} slipped the bond! Steady it to 100% Calm for a guaranteed bind.",
        )
        sfx.tame(false)
        spawnFloatingText(session, target.x, target.y - 1.1, "Bond Slipped!", "#fb923c", 1.2)
        return
    }

    // SUCCESSFUL BIND!
    session.activeTaming = null
    gainSkill(session, SkillId.TAMING, xpGain, spec.minTaming, callbacks)
    sfx.tame(true)

    val existing = p.companions.firstOrNull { it.kind == target.kind }
    if (existing != null) {
        val upgrade = applyDuplicateTameTraining(existing, tamingSkill)
        target.dead = true
        target.respawnTimer = 45.0
        val upgText = if (upgrade.upgraded) {
            "Trained! +${upgrade.hpGain.roundToInt()} HP, +${upgrade.dmgGain.roundToInt()} DMG"
        } else {
            "Bonded (${upgrade.tameCount}x · Bond Rk ${existing.bondRank})"
        }
        spawnParticles(session, target.x, target.y, "#fbbf24", 16, 2.5)
        spawnFloatingText(session, target.x, target.y - 1.2, upgText, "#34d399", 1.7)
        if (upgrade.bondRankUp) {
            sfx.skillUp()
            spawnFloatingText(session, target.x, target.y - 1.6, "Bond Rank ${existing.bondRank}!", "#fbbf24", 1.8)
        }
        setStatus(session, "Tame Mastery! ${existing.name} (#${upgrade.tameCount}): $upgText")
    } else {
        val maxActive = getMaxActiveCompanions(tamingSkill)
        val currentActiveCount = p.companions.count { it.active }
        val newComp = createCompanionFromEnemy(target, tamingSkill, session.currentZone, active.favoredBaitUsed)
        newComp.active = currentActiveCount < maxActive
        p.companions += newComp
        target.dead = true
        target.respawnTimer = 45.0
        awardFame(
            session,
            when (spec.rarityLabel) {
                CreatureRarity.APEX -> 40
                CreatureRarity.MYTHIC -> 26
                CreatureRarity.RARE -> 16
                CreatureRarity.WILD -> 10
                CreatureRarity.COMMON -> 6
            },
            "taming ${target.name}",
        )
        spawnParticles(session, target.x, target.y, "#34d399", 18, 2.8)
        spawnFloatingText(session, target.x, target.y - 1.2, "Bound ${target.name}!", "#34d399", 1.8)
        val slotNote = if (newComp.active) {
            "Joined your active formation (${currentActiveCount + 1}/$maxActive slots)!"
        } else {
            "Stabled in Character -> Pets (Active slots full: $currentActiveCount/$maxActive)."
        }
        setStatus(session, "Tamed ${target.name} (${spec.rarityLabel.label})! $slotNote")
    }
}

private fun failTamingRitual(session: GameWorldSession, target: Enemy, reason: String) {
    session.activeTaming = null
    if (target.disposition != CreatureDisposition.FRIENDLY) {
        target.provoked = true
        target.aiState = AiState.CHASE
    }
    sfx.tame(false)
    spawnParticles(session, target.x, target.y, "#ef4444", 10, 2.2)
    spawnFloatingText(session, target.x, target.y - 1.1, "Patience Lost!", "#ef4444", 1.3)
    setStatus(session, reason)
}

fun cancelTamingRitual(session: GameWorldSession, reason: String? = null) {
    if (session.activeTaming == null) return
    session.activeTaming = null
    if (reason != null) {
        setStatus(session, "Taming ritual ended: $reason")
    }
}

fun tickActiveTamingSession(session: GameWorldSession) {
    val active = session.activeTaming ?: return
    val p = session.player
    if (p.isDead) {
        session.activeTaming = null
        return
    }
    val target = session.getActiveEnemies().firstOrNull { !it.dead && it.id == active.targetEnemyId }
    if (target == null) {
        session.activeTaming = null
        return
    }
    if (hypot(target.x - p.x, target.y - p.y) > 6.2) {
        cancelTamingRitual(session, "Moved too far from ${target.name}.")
    }
}

/**
 * Executes a companion's unique species Signature Ability on cooldown.
 * Scales smoothly with companion level, Bond Rank (1..5), and Awakening Stage (0..3).
 */
fun triggerCompanionSignature(
    session: GameWorldSession,
    comp: TamedCompanion,
    targetEnemy: Enemy?,
    allEnemies: List<Enemy>,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val spec = getCreatureTamingSpec(comp.kind)
    val sig = spec.signature ?: return false
    val p = session.player
    val powerMult = 1.0 + (comp.bondRank - 1) * 0.08 + comp.awakeningStage * 0.18

    fun announce(label: String = sig.name) {
        spawnFloatingText(session, comp.x, comp.y - 1.25, "★ $label!", sig.accentHex, 1.35)
        spawnParticles(session, comp.x, comp.y, sig.accentHex, 10, 2.2)
    }

    fun hitAoe(radius: Double, dmgMult: Double, knockback: Boolean = false, slowSec: Double = 0.0) {
        val center = targetEnemy ?: return
        val dmg = comp.damage * dmgMult * powerMult
        for (en in allEnemies) {
            if (en.dead) continue
            if (en.disposition != CreatureDisposition.HOSTILE && !en.provoked && en.id != center.id) continue
            if (hypot(en.x - center.x, en.y - center.y) <= radius) {
                damageEnemy(session, en, dmg, dmgMult >= 1.5, knockback, slowSec, callbacks)
            }
        }
    }

    fun fireVolley(count: Int, dmgMult: Double, colorHex: String) {
        val tgt = targetEnemy ?: return
        val d = max(0.1, hypot(tgt.x - comp.x, tgt.y - comp.y))
        val baseAngle = kotlin.math.atan2(tgt.y - comp.y, tgt.x - comp.x)
        val spread = 0.18
        for (i in 0 until count) {
            val offset = (i - (count - 1) / 2.0) * spread
            val ang = baseAngle + offset
            session.projectiles += Projectile(
                id = "csig_${System.nanoTime()}_$i",
                x = comp.x,
                y = comp.y,
                vx = kotlin.math.cos(ang) * 11.5,
                vy = kotlin.math.sin(ang) * 11.5,
                damage = comp.damage * dmgMult * powerMult,
                fromPlayer = true,
                color = colorHex,
                radius = 0.45,
                ttl = 1.15,
            )
        }
    }

    // Decide whether support ability is currently useful or combat target is needed
    val isSupportStyle = sig.effect in setOf(
        PetSignatureEffect.SWIFT_BURROW,
        PetSignatureEffect.SCOUT_EYE,
        PetSignatureEffect.SHELL_GUARD,
        PetSignatureEffect.LUMEN_MEND,
        PetSignatureEffect.LANTERN_WARD,
        PetSignatureEffect.STARLIGHT_HEAL,
        PetSignatureEffect.PURIFY_PULSE,
        PetSignatureEffect.ASTRAL_AEGIS,
    )

    if (!isSupportStyle && targetEnemy == null) return false
    if (isSupportStyle && targetEnemy == null) {
        val playerNeedsHelp = p.hp < p.maxHp * 0.85 || p.mp < p.maxMp * 0.80 || p.stamina < p.maxStamina * 0.75
        if (!playerNeedsHelp) return false
    }

    when (sig.effect) {
        PetSignatureEffect.SWIFT_BURROW -> {
            val stamGain = 24.0 * powerMult
            val hpGain = (4.0 + comp.level * 0.4) * powerMult
            p.stamina = min(p.maxStamina, p.stamina + stamGain)
            p.hp = min(p.maxHp, p.hp + hpGain)
            sfx.heal()
            announce("Fleet Burrow +${stamGain.roundToInt()} Stamina")
        }
        PetSignatureEffect.SCOUT_EYE -> {
            p.stamina = min(p.maxStamina, p.stamina + 16.0 * powerMult)
            targetEnemy?.let { damageEnemy(session, it, comp.damage * 1.45 * powerMult, true, false, 1.8, callbacks) }
            sfx.swing(calcAudioPan(comp.x, p.x))
            announce()
        }
        PetSignatureEffect.SHELL_GUARD -> {
            val healAmt = (12.0 + comp.level * 1.6) * powerMult
            p.hp = min(p.maxHp, p.hp + healAmt)
            comp.hp = min(comp.maxHp, comp.hp + healAmt * 1.4)
            sfx.heal()
            announce("Verdant Shell +${healAmt.roundToInt()} HP")
        }
        PetSignatureEffect.SLY_POUNCE -> {
            val tgt = targetEnemy ?: return false
            damageEnemy(session, tgt, comp.damage * 1.75 * powerMult, true, false, 1.2, callbacks)
            p.gold += (2 + comp.awakeningStage * 2)
            sfx.hit(true, calcAudioPan(tgt.x, p.x))
            announce()
        }
        PetSignatureEffect.TALON_DIVE -> {
            val tgt = targetEnemy ?: return false
            damageEnemy(session, tgt, comp.damage * 1.95 * powerMult, true, true, 0.0, callbacks)
            sfx.swing(calcAudioPan(tgt.x, p.x))
            announce()
        }
        PetSignatureEffect.CARAPACE_THORNS -> {
            val tgt = targetEnemy ?: return false
            damageEnemy(session, tgt, comp.damage * 1.65 * powerMult, true, false, 3.0, callbacks)
            sfx.hit(true, calcAudioPan(tgt.x, p.x))
            announce()
        }
        PetSignatureEffect.LUMEN_MEND -> {
            val mpGain = (14.0 + comp.level * 1.4) * powerMult
            val hpGain = (9.0 + comp.level) * powerMult
            p.mp = min(p.maxMp, p.mp + mpGain)
            p.hp = min(p.maxHp, p.hp + hpGain)
            sfx.heal()
            announce("Lumen Pollen +${mpGain.roundToInt()} MP")
        }
        PetSignatureEffect.ANTLER_CHARGE -> {
            hitAoe(radius = 2.4, dmgMult = 1.60, knockback = true, slowSec = 1.2)
            p.stamina = min(p.maxStamina, p.stamina + 20.0 * powerMult)
            sfx.hit(true, calcAudioPan(comp.x, p.x))
            announce()
        }
        PetSignatureEffect.CRAG_BASH -> {
            hitAoe(radius = 2.5, dmgMult = 1.60, knockback = true, slowSec = 1.8)
            sfx.hit(true, calcAudioPan(comp.x, p.x))
            announce()
        }
        PetSignatureEffect.AETHER_SHOCK -> {
            fireVolley(count = 2, dmgMult = 1.25, colorHex = "#38bdf8")
            targetEnemy?.let { it.slowTimer = max(it.slowTimer, 2.5) }
            sfx.cast()
            announce()
        }
        PetSignatureEffect.TUSK_GORE -> {
            val tgt = targetEnemy ?: return false
            damageEnemy(session, tgt, comp.damage * 1.85 * powerMult, true, true, 0.0, callbacks)
            sfx.hit(true, calcAudioPan(tgt.x, p.x))
            announce()
        }
        PetSignatureEffect.PACK_HOWL -> {
            p.stamina = min(p.maxStamina, p.stamina + 25.0)
            targetEnemy?.let { damageEnemy(session, it, comp.damage * 1.65 * powerMult, true, false, 0.0, callbacks) }
            sfx.creatureSound(EnemyKind.WOLF, CreatureAudioEvent.AGGRO, calcAudioPan(comp.x, p.x))
            announce()
        }
        PetSignatureEffect.BEAR_ROAR -> {
            hitAoe(radius = 2.8, dmgMult = 1.70, knockback = true, slowSec = 2.2)
            sfx.hit(true, calcAudioPan(comp.x, p.x))
            announce()
        }
        PetSignatureEffect.LANTERN_WARD -> {
            val mpGain = (16.0 + comp.level * 1.5) * powerMult
            val hpGain = (14.0 + comp.level * 1.4) * powerMult
            p.mp = min(p.maxMp, p.mp + mpGain)
            p.hp = min(p.maxHp, p.hp + hpGain)
            fireVolley(count = 2, dmgMult = 0.90, colorHex = "#fde047")
            sfx.heal()
            announce("Lantern Ward")
        }
        PetSignatureEffect.STARLIGHT_HEAL -> {
            val hpGain = (18.0 + comp.level * 2.0) * powerMult
            val mpGain = (16.0 + comp.level * 1.6) * powerMult
            p.hp = min(p.maxHp, p.hp + hpGain)
            p.mp = min(p.maxMp, p.mp + mpGain)
            sfx.heal()
            announce("Starlight Veil")
        }
        PetSignatureEffect.BRINE_SURGE -> {
            fireVolley(count = 2, dmgMult = 1.35, colorHex = "#06b6d4")
            targetEnemy?.let { it.slowTimer = max(it.slowTimer, 3.0) }
            sfx.cast()
            announce()
        }
        PetSignatureEffect.PRISM_SHARD -> {
            fireVolley(count = 3, dmgMult = 1.05, colorHex = "#a855f7")
            sfx.cast()
            announce()
        }
        PetSignatureEffect.BRIAR_SNARE -> {
            hitAoe(radius = 3.0, dmgMult = 1.30, knockback = false, slowSec = 3.5)
            sfx.cast()
            announce()
        }
        PetSignatureEffect.CINDER_SPIT -> {
            hitAoe(radius = 2.8, dmgMult = 1.55, knockback = false, slowSec = 0.0)
            fireVolley(count = 2, dmgMult = 0.85, colorHex = "#fb923c")
            sfx.cast()
            announce()
        }
        PetSignatureEffect.BONE_CLEAVE -> {
            hitAoe(radius = 2.5, dmgMult = 1.65, knockback = true, slowSec = 0.0)
            sfx.swing(calcAudioPan(comp.x, p.x))
            announce()
        }
        PetSignatureEffect.GALE_SWOOP -> {
            hitAoe(radius = 3.4, dmgMult = 1.75, knockback = true, slowSec = 2.0)
            sfx.cast()
            announce()
        }
        PetSignatureEffect.SHADOW_AMBUSH -> {
            val tgt = targetEnemy ?: return false
            damageEnemy(session, tgt, comp.damage * 2.25 * powerMult, true, false, 2.0, callbacks)
            sfx.hit(true, calcAudioPan(tgt.x, p.x))
            announce()
        }
        PetSignatureEffect.FROST_QUILLS -> {
            fireVolley(count = 3, dmgMult = 1.15, colorHex = "#67e8f9")
            targetEnemy?.let { it.slowTimer = max(it.slowTimer, 3.5) }
            sfx.cast()
            announce()
        }
        PetSignatureEffect.WYVERN_BREATH -> {
            fireVolley(count = 3, dmgMult = 1.20, colorHex = "#f97316")
            hitAoe(radius = 3.0, dmgMult = 1.25, knockback = false, slowSec = 0.0)
            sfx.cast()
            announce()
        }
        PetSignatureEffect.RUNE_QUAKE -> {
            hitAoe(radius = 3.6, dmgMult = 1.80, knockback = true, slowSec = 2.5)
            comp.hp = min(comp.maxHp, comp.hp + comp.maxHp * 0.12)
            sfx.hit(true, calcAudioPan(comp.x, p.x))
            announce()
        }
        PetSignatureEffect.PURIFY_PULSE -> {
            val hpGain = (26.0 + comp.level * 2.4) * powerMult
            val mpGain = (22.0 + comp.level * 2.0) * powerMult
            p.hp = min(p.maxHp, p.hp + hpGain)
            p.mp = min(p.maxMp, p.mp + mpGain)
            p.stamina = min(p.maxStamina, p.stamina + 35.0)
            sfx.heal()
            announce("Purify Pulse +${hpGain.roundToInt()} HP")
        }
        PetSignatureEffect.PHOENIX_REBIRTH -> {
            hitAoe(radius = 3.6, dmgMult = 1.70, knockback = false, slowSec = 0.0)
            val heal = (20.0 + comp.level * 2.0) * powerMult
            p.hp = min(p.maxHp, p.hp + heal)
            comp.hp = min(comp.maxHp, comp.hp + heal)
            sfx.heal()
            announce("Phoenix Flare")
        }
        PetSignatureEffect.SOUL_DRAIN -> {
            fireVolley(count = 3, dmgMult = 1.25, colorHex = "#c084fc")
            val drain = (16.0 + comp.level * 1.6) * powerMult
            p.mp = min(p.maxMp, p.mp + drain)
            comp.hp = min(comp.maxHp, comp.hp + drain)
            sfx.cast()
            announce("Soul Drain")
        }
        PetSignatureEffect.TIDAL_CRUSH -> {
            hitAoe(radius = 3.8, dmgMult = 1.85, knockback = true, slowSec = 3.5)
            fireVolley(count = 2, dmgMult = 1.15, colorHex = "#0ea5e9")
            sfx.cast()
            announce()
        }
        PetSignatureEffect.MAGMA_SLAM -> {
            hitAoe(radius = 4.0, dmgMult = 2.15, knockback = true, slowSec = 2.0)
            sfx.hit(true, calcAudioPan(comp.x, p.x))
            announce()
        }
        PetSignatureEffect.ASTRAL_AEGIS -> {
            val heal = (28.0 + comp.level * 2.5) * powerMult
            val mpGain = (26.0 + comp.level * 2.0) * powerMult
            p.hp = min(p.maxHp, p.hp + heal)
            p.mp = min(p.maxMp, p.mp + mpGain)
            p.invulnTimer = max(p.invulnTimer, 1.5)
            fireVolley(count = 2, dmgMult = 1.05, colorHex = "#818cf8")
            sfx.heal()
            announce("Astral Aegis!")
        }
        PetSignatureEffect.VOID_RIFT -> {
            hitAoe(radius = 4.5, dmgMult = 2.25, knockback = true, slowSec = 2.5)
            fireVolley(count = 4, dmgMult = 1.10, colorHex = "#d946ef")
            sfx.cast()
            announce("VOID RIFT")
        }
    }

    // Cooldown slightly faster at higher Bond Rank & Awakening Stage
    val cdScale = (1.0 - (comp.bondRank - 1) * 0.03 - comp.awakeningStage * 0.04).coerceAtLeast(0.75)
    comp.signatureCooldown = sig.cooldownSec * cdScale
    return true
}
