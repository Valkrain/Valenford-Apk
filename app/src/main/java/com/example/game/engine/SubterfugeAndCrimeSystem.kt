package com.example.game.engine

import com.example.game.audio.VoiceEmotion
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
 * Core Subterfuge engine: Stealth visibility & night/armor concealment,
 * enemy aggro suppression & Ambush Backstab hooks, hybrid Pickpocketing
 * (instant roll + Cutpurse timing minigame), Witness detection, Bounty Heat,
 * Watch Guard confrontations, Smoke Vanish, and Shadow Fence laundering.
 */

data class PickpocketCandidate(
    val id: String,
    val name: String,
    val x: Double,
    val y: Double,
    val facing: Direction,
    val isEnemy: Boolean,
    val profile: PickpocketTargetProfile,
    val npc: NPC? = null,
    val enemy: Enemy? = null,
)

fun isPlayerHiddenInStealth(session: GameWorldSession): Boolean {
    if (session.player.isDead) return false
    if (session.stealthSmokeTimerSec > 0.0) return true
    return session.isSneaking && session.stealthEyeState == StealthEyeState.HIDDEN
}

fun hasShadowGearBonus(player: PlayerState): Double {
    var bonus = 0.0
    if (player.equipment[EquipSlot.HEAD]?.templateId == SHADOW_HOOD_TEMPLATE_ID) bonus += 0.18
    if (player.equipment[EquipSlot.CLOAK]?.templateId == SHADOW_CLOAK_TEMPLATE_ID) bonus += 0.22
    if (player.equipment.values.any { it.liningId == "lining_shadowweave" }) bonus += 0.12
    return bonus
}

fun hasCutpurseGloves(player: PlayerState): Boolean =
    player.equipment[EquipSlot.ARMS]?.templateId == CUTPURSE_GLOVES_TEMPLATE_ID

fun computeArmorStealthNoisePenalty(player: PlayerState): Double {
    val subLv = player.skills[SkillId.SUBTERFUGE] ?: 0.0
    var noise = 0.0
    for ((slot, item) in player.equipment) {
        val arch = item.visuals?.archetype ?: continue
        val mat = item.visuals.material
        val isHeavy = arch in setOf(
            ItemArchetype.PLATE,
            ItemArchetype.PLATE_GREAVES,
            ItemArchetype.PLATE_GAUNTLETS,
            ItemArchetype.GREATHELM,
            ItemArchetype.TOWERSHIELD,
        )
        val isMedium = arch in setOf(
            ItemArchetype.HAUBERK,
            ItemArchetype.CHAIN_LEGGINGS,
            ItemArchetype.CHAIN_GLOVES,
            ItemArchetype.IRONHELM,
            ItemArchetype.KITESHIELD,
        )
        if (isHeavy) {
            noise += if (slot == EquipSlot.CHEST) 0.22 else 0.10
        } else if (isMedium && subLv < 90.0) {
            noise += if (slot == EquipSlot.CHEST) 0.10 else 0.05
        } else if (mat in setOf(MaterialId.IRON, MaterialId.STEEL, MaterialId.OBSIDIAN) && slot in setOf(EquipSlot.CHEST, EquipSlot.LEGS, EquipSlot.HEAD) && subLv < 90.0) {
            noise += 0.04
        }
    }
    return (noise - hasShadowGearBonus(player)).coerceIn(-0.30, 0.48)
}

fun computeStealthSpeedMultiplier(player: PlayerState, smokeActive: Boolean): Double {
    val subLv = (player.skills[SkillId.SUBTERFUGE] ?: 0.0).coerceIn(0.0, 100.0)
    val base = 0.72 + (subLv / 100.0) * 0.22
    val vanishBoost = if (smokeActive && subLv >= 70.0) 0.25 else if (smokeActive) 0.10 else 0.0
    return (base + vanishBoost).coerceIn(0.68, 1.25)
}

private fun directionUnitVector(dir: Direction): Pair<Double, Double> = when (dir) {
    Direction.N -> 0.0 to -1.0
    Direction.S -> 0.0 to 1.0
    Direction.E -> 1.0 to 0.0
    Direction.W -> -1.0 to 0.0
    Direction.NE -> 0.707 to -0.707
    Direction.NW -> -0.707 to -0.707
    Direction.SE -> 0.707 to 0.707
    Direction.SW -> -0.707 to 0.707
}

fun isPositionBehindEntity(
    targetX: Double,
    targetY: Double,
    targetFacing: Direction,
    actorX: Double,
    actorY: Double,
): Boolean {
    val dx = actorX - targetX
    val dy = actorY - targetY
    val len = hypot(dx, dy)
    if (len < 0.05) return false
    val (fx, fy) = directionUnitVector(targetFacing)
    val dot = (dx / len) * fx + (dy / len) * fy
    return dot <= -0.15
}

fun isEntityFacingPosition(
    watcherX: Double,
    watcherY: Double,
    watcherFacing: Direction,
    targetX: Double,
    targetY: Double,
): Boolean {
    val dx = targetX - watcherX
    val dy = targetY - watcherY
    val len = hypot(dx, dy)
    if (len < 0.05) return true
    val (fx, fy) = directionUnitVector(watcherFacing)
    val dot = (dx / len) * fx + (dy / len) * fy
    return dot >= 0.20
}

fun computeEffectiveEnemyAggroRange(
    session: GameWorldSession,
    enemy: Enemy,
    baseRange: Double,
    dayPhase: DayPhase,
): Double {
    if (session.stealthSmokeTimerSec > 0.0) return 0.0
    if (!session.isSneaking) return baseRange
    val p = session.player
    val subLv = (p.skills[SkillId.SUBTERFUGE] ?: 0.0).coerceIn(0.0, 100.0)
    val skillCut = (0.26 + (subLv / 100.0) * 0.36).coerceIn(0.24, 0.64)
    val nightCut = when (dayPhase) {
        DayPhase.NIGHT -> 0.20
        DayPhase.DUSK, DayPhase.DAWN -> 0.10
        DayPhase.DAY -> 0.0
    }
    val behindCut = if (isPositionBehindEntity(enemy.x, enemy.y, enemy.facing, p.x, p.y)) 0.22 else 0.0
    val armorPenalty = computeArmorStealthNoisePenalty(p)
    val stealthMult = (1.0 - skillCut - nightCut - behindCut + armorPenalty).coerceIn(0.22, 0.92)
    val minDetect = if (enemy.isBoss) 2.2 else 1.45
    return max(minDetect, baseRange * stealthMult)
}

fun togglePlayerSneak(session: GameWorldSession): Boolean {
    val p = session.player
    if (p.isDead) return false
    if (session.isSneaking) {
        session.isSneaking = false
        session.stealthVisibility = 0.0
        session.stealthEyeState = StealthEyeState.SPOTTED
        session.activePickpocket = null
        sfx.click()
        setStatus(session, "Stepped out of stealth.")
        return false
    }
    session.isSneaking = true
    session.stealthVisibility = 0.0
    session.stealthEyeState = StealthEyeState.HIDDEN
    session.activeHomesteadPlacement = null
    sfx.dodge()
    spawnParticles(session, p.x, p.y, "#6366f1", 6, 1.4, z = 0.15, size = 2.0, ttl = 0.45)
    setStatus(session, "Entered Shadow Step (Sneak). Slip behind foes for Ambush Crits or approach NPCs to Pickpocket.")
    return true
}

fun breakStealth(session: GameWorldSession, reason: String? = null) {
    if (!session.isSneaking && session.stealthSmokeTimerSec <= 0.0) return
    session.isSneaking = false
    session.stealthSmokeTimerSec = 0.0
    session.stealthVisibility = 1.0
    session.stealthEyeState = StealthEyeState.SPOTTED
    session.activePickpocket = null
    if (!reason.isNullOrBlank()) {
        setStatus(session, reason)
    }
}

fun stepStealthAndCrimeTick(
    session: GameWorldSession,
    dt: Double,
    dayInfo: DayPhaseInfo,
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player

    // 1. Decay Smoke Pellet timer
    if (session.stealthSmokeTimerSec > 0.0) {
        session.stealthSmokeTimerSec = max(0.0, session.stealthSmokeTimerSec - dt)
    }

    // 2. Decay Crime Heat gradually when not actively chased by a guard
    if (p.crimeHeat > 0.0) {
        val guardNearby = session.getActiveNpcs().any {
            !it.dead && (it.role == NpcRole.GUARD || it.role == NpcRole.RANGER) && hypot(it.x - p.x, it.y - p.y) <= 7.0
        }
        val decayRate = if (guardNearby) 0.18 else 0.75
        p.crimeHeat = max(0.0, p.crimeHeat - dt * decayRate)
    }

    // 3. Step active Cutpurse timing needle
    session.activePickpocket?.let { pp ->
        if (p.isDead || !session.isSneaking) {
            session.activePickpocket = null
        } else {
            val targetPos = if (pp.isEnemyTarget) {
                session.getActiveEnemies().firstOrNull { it.id == pp.targetId && !it.dead }?.let { it.x to it.y }
            } else {
                session.getActiveNpcs().firstOrNull { it.id == pp.targetId && !it.dead }?.let { it.x to it.y }
            }
            if (targetPos == null || hypot(targetPos.first - p.x, targetPos.second - p.y) > 3.4) {
                session.activePickpocket = null
                setStatus(session, "Target moved out of reach — pickpocket aborted.")
            } else {
                var nextPos = pp.cursorPos + pp.cursorDir * pp.cursorSpeed * dt
                var nextDir = pp.cursorDir
                if (nextPos >= 1.0) {
                    nextPos = 1.0 - (nextPos - 1.0)
                    nextDir = -1
                } else if (nextPos <= 0.0) {
                    nextPos = -nextPos
                    nextDir = 1
                }
                session.activePickpocket = pp.copy(
                    cursorPos = nextPos.coerceIn(0.0, 1.0),
                    cursorDir = nextDir,
                )
            }
        }
    }

    // 4. Update Stealth Visibility & Eye State
    if (!session.isSneaking) {
        session.stealthVisibility = 0.0
        session.stealthEyeState = StealthEyeState.SPOTTED
        return
    }
    if (session.stealthSmokeTimerSec > 0.0) {
        session.stealthVisibility = 0.0
        session.stealthEyeState = StealthEyeState.HIDDEN
        return
    }

    val subLv = (p.skills[SkillId.SUBTERFUGE] ?: 0.0).coerceIn(0.0, 100.0)
    val nightMult = when (dayInfo.phase) {
        DayPhase.NIGHT -> 0.58
        DayPhase.DUSK, DayPhase.DAWN -> 0.78
        DayPhase.DAY -> 1.0
    }
    val armorPenalty = 1.0 + computeArmorStealthNoisePenalty(p)
    val skillDivisor = 1.0 + (subLv / 100.0) * 1.15
    var maxPressure = 0.0
    var nearObliviousHostileOrGuard = false

    // Check hostile enemies
    for (en in session.getActiveEnemies()) {
        if (en.dead || en.disposition == CreatureDisposition.FRIENDLY) continue
        val dist = hypot(en.x - p.x, en.y - p.y)
        if (dist > 10.0) continue
        if (en.aiState == AiState.CHASE || en.provoked) {
            maxPressure = max(maxPressure, 1.15)
            continue
        }
        val effAggro = computeEffectiveEnemyAggroRange(session, en, en.aggroRange, dayInfo.phase)
        if (dist <= effAggro + 2.8) {
            val facingPlayer = isEntityFacingPosition(en.x, en.y, en.facing, p.x, p.y)
            val coneMult = if (facingPlayer) 1.25 else 0.55
            val raw = ((effAggro + 2.5 - dist) / (effAggro + 2.5)).coerceIn(0.0, 1.0) * coneMult * nightMult * armorPenalty / skillDivisor
            maxPressure = max(maxPressure, raw * 1.45)
            if (raw < 0.55) nearObliviousHostileOrGuard = true
        }
    }

    // Check NPCs & Watch Guards
    for (npc in session.getActiveNpcs()) {
        if (npc.dead || npc.role == NpcRole.FENCE) continue
        val dist = hypot(npc.x - p.x, npc.y - p.y)
        val watchRadius = if (npc.role == NpcRole.GUARD || npc.role == NpcRole.RANGER) 7.5 else 5.2
        if (dist > watchRadius) continue
        if (npc.provoked) {
            maxPressure = max(maxPressure, 1.15)
            continue
        }
        val facingPlayer = isEntityFacingPosition(npc.x, npc.y, npc.facing, p.x, p.y)
        val heatBoost = 1.0 + (p.crimeHeat / 100.0) * 0.45 + (if (p.bountyGold > 0 && (npc.role == NpcRole.GUARD || npc.role == NpcRole.RANGER)) 0.35 else 0.0)
        val coneMult = if (facingPlayer) 1.15 else if (dist <= 1.8) 0.50 else 0.18
        val raw = ((watchRadius - dist) / watchRadius).coerceIn(0.0, 1.0) * coneMult * nightMult * armorPenalty * heatBoost / skillDivisor
        maxPressure = max(maxPressure, raw * 1.30)
        if ((npc.role == NpcRole.GUARD || npc.role == NpcRole.RANGER) && raw < 0.55) {
            nearObliviousHostileOrGuard = true
        }
    }

    val targetVis = maxPressure.coerceIn(0.0, 1.0)
    val smoothSpeed = if (targetVis > session.stealthVisibility) 1.9 else 1.25
    session.stealthVisibility = (session.stealthVisibility + (targetVis - session.stealthVisibility) * min(1.0, dt * smoothSpeed)).coerceIn(0.0, 1.0)

    session.stealthEyeState = when {
        session.stealthVisibility >= 0.82 -> StealthEyeState.SPOTTED
        session.stealthVisibility >= 0.34 -> StealthEyeState.SUSPICIOUS
        else -> StealthEyeState.HIDDEN
    }

    // Gentle passive Subterfuge XP while sneaking past unaware guards/hostiles
    if (nearObliviousHostileOrGuard && session.stealthEyeState == StealthEyeState.HIDDEN) {
        session.stealthXpTickSec += dt
        if (session.stealthXpTickSec >= 4.0) {
            session.stealthXpTickSec = 0.0
            gainSkill(session, SkillId.SUBTERFUGE, 0.22, null, callbacks)
        }
    }
}

fun findCrimeWitnesses(
    session: GameWorldSession,
    radius: Double = 8.5,
    excludeNpcId: String? = null,
): List<NPC> {
    val p = session.player
    val dayPhase = getDayPhaseInfo(session.timeOfDay).phase
    val subLv = (p.skills[SkillId.SUBTERFUGE] ?: 0.0).coerceIn(0.0, 100.0)
    val nightScale = if (dayPhase == DayPhase.NIGHT) 0.72 else if (dayPhase == DayPhase.DUSK) 0.86 else 1.0
    val effRadius = max(3.6, radius * nightScale * (1.0 - (subLv / 100.0) * 0.25))
    val closeHearRadius = max(1.9, (3.2 - (subLv / 100.0) * 1.0) * nightScale)

    return session.getActiveNpcs().filter { npc ->
        if (npc.dead || npc.id == excludeNpcId || npc.role == NpcRole.FENCE) return@filter false
        val d = hypot(npc.x - p.x, npc.y - p.y)
        if (d > effRadius) return@filter false
        val inSight = isEntityFacingPosition(npc.x, npc.y, npc.facing, p.x, p.y)
        inSight || d <= closeHearRadius
    }
}

fun recordWitnessedCrime(
    session: GameWorldSession,
    crimeLabel: String,
    bountyAdd: Int,
    repLoss: Int,
    witness: NPC?,
    provokeWitness: Boolean = false,
) {
    val p = session.player
    p.bountyGold = (p.bountyGold + bountyAdd).coerceAtMost(25_000)
    p.crimeHeat = (p.crimeHeat + 28.0 + bountyAdd * 0.22).coerceIn(0.0, 100.0)
    p.reputation = (p.reputation - repLoss).coerceAtLeast(-150)

    if (witness != null) {
        witness.facing = computeFacingToward(witness.x, witness.y, p.x, p.y)
        spawnFloatingText(session, witness.x, witness.y - 1.55, "! Witness: $crimeLabel", "#ef4444", 2.4)
        sfx.humanVoice(sfx.getNpcVoiceProfile(witness.role.wire), VoiceEmotion.WARN, sfx.getNpcPitchBias(witness.id), calcAudioPan(witness.x, p.x))
        if (provokeWitness && (witness.role == NpcRole.GUARD || witness.role == NpcRole.RANGER)) {
            witness.provoked = true
        }
    }
    breakStealth(session)
    spawnFloatingText(session, p.x, p.y - 1.45, "+${bountyAdd}g Bounty · -$repLoss Rep", "#f87171", 2.2)
    val witnessStr = witness?.name ?: "The Watch"
    setStatus(session, "$witnessStr caught you ($crimeLabel)! Bounty is now ${p.bountyGold}g (Rep ${p.reputation}).")
}

fun findNearbyPickpocketCandidate(session: GameWorldSession): PickpocketCandidate? {
    val p = session.player
    if (p.isDead || !session.isSneaking || session.activePickpocket != null) return null

    // 1. Friendly/town NPCs within 2.5 tiles
    val nearNpc = session.getActiveNpcs()
        .filter { npc ->
            !npc.dead &&
                !npc.provoked &&
                hypot(npc.x - p.x, npc.y - p.y) <= 2.55 &&
                (p.pickpocketCooldowns[npc.id] ?: -999) < session.dayCount
        }
        .minByOrNull { hypot(it.x - p.x, it.y - p.y) }
    if (nearNpc != null) {
        return PickpocketCandidate(
            id = nearNpc.id,
            name = nearNpc.name,
            x = nearNpc.x,
            y = nearNpc.y,
            facing = nearNpc.facing,
            isEnemy = false,
            profile = getPickpocketTargetProfile(nearNpc),
            npc = nearNpc,
        )
    }

    // 2. Unaware humanoid bandits/goblins/orcs within 2.5 tiles
    val nearHumanoid = session.getActiveEnemies()
        .filter { en ->
            !en.dead &&
                en.aiState != AiState.CHASE &&
                !en.provoked &&
                isHumanoidPickpocketableEnemy(en.kind) &&
                hypot(en.x - p.x, en.y - p.y) <= 2.55 &&
                (p.pickpocketCooldowns[en.id] ?: -999) < session.dayCount
        }
        .minByOrNull { hypot(it.x - p.x, it.y - p.y) }
    if (nearHumanoid != null) {
        return PickpocketCandidate(
            id = nearHumanoid.id,
            name = nearHumanoid.name,
            x = nearHumanoid.x,
            y = nearHumanoid.y,
            facing = nearHumanoid.facing,
            isEnemy = true,
            profile = getEnemyPickpocketProfile(nearHumanoid),
            enemy = nearHumanoid,
        )
    }
    return null
}

fun computePickpocketSuccessChance(
    session: GameWorldSession,
    candidate: PickpocketCandidate,
): Int {
    val p = session.player
    val subLv = (p.skills[SkillId.SUBTERFUGE] ?: 0.0).coerceIn(0.0, 100.0)
    val behind = isPositionBehindEntity(candidate.x, candidate.y, candidate.facing, p.x, p.y)
    val dayPhase = getDayPhaseInfo(session.timeOfDay).phase
    val nightBonus = when (dayPhase) {
        DayPhase.NIGHT -> 0.14
        DayPhase.DUSK, DayPhase.DAWN -> 0.06
        DayPhase.DAY -> 0.0
    }
    val glovesBonus = if (hasCutpurseGloves(p)) 0.12 else 0.0
    val gearNoise = computeArmorStealthNoisePenalty(p).coerceAtLeast(0.0)
    val raw = 0.44 + (subLv / 100.0) * 0.46 + (if (behind) 0.22 else -0.14) + nightBonus + glovesBonus - candidate.profile.baseDifficulty * 0.62 - gearNoise * 0.45
    return (raw * 100.0).roundToInt().coerceIn(12, 96)
}

fun attemptPickpocketTarget(
    session: GameWorldSession,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val p = session.player
    if (p.isDead) return false
    if (!session.isSneaking) {
        setStatus(session, "Toggle Sneak first before attempting to pick pockets.")
        return false
    }
    val cand = findNearbyPickpocketCandidate(session)
    if (cand == null) {
        setStatus(session, "No fresh pickpocket target within reach (pockets refill each dawn).")
        return false
    }

    val odds = computePickpocketSuccessChance(session, cand)
    val behind = isPositionBehindEntity(cand.x, cand.y, cand.facing, p.x, p.y)
    val dayPhase = getDayPhaseInfo(session.timeOfDay).phase
    val isNight = dayPhase == DayPhase.NIGHT || dayPhase == DayPhase.DUSK
    val witnesses = if (cand.isEnemy) emptyList() else findCrimeWitnesses(session, radius = 7.2, excludeNpcId = cand.id)

    // Rich target -> Interactive Cutpurse Timing Minigame
    if (cand.profile.isRichTarget) {
        val subLv = (p.skills[SkillId.SUBTERFUGE] ?: 0.0).coerceIn(0.0, 100.0)
        val masterBonus = if (subLv >= 50.0) 1.35 else 1.0
        val gloveBonus = if (hasCutpurseGloves(p)) 1.15 else 1.0
        val sweetWidth = ((0.16 + (subLv / 100.0) * 0.16 + (if (behind) 0.06 else 0.0) + (if (isNight) 0.04 else 0.0) - cand.profile.baseDifficulty * 0.10) * masterBonus * gloveBonus)
            .coerceIn(0.11, 0.46)
        val jackpotWidth = (sweetWidth * 0.34).coerceIn(0.04, 0.14)
        val center = (0.32 + Random.nextDouble() * 0.36)
        val speed = (0.68 + cand.profile.baseDifficulty * 0.48 - (subLv / 100.0) * 0.22).coerceIn(0.55, 1.18)

        session.activePickpocket = PickpocketSessionState(
            targetId = cand.id,
            targetName = cand.name,
            isEnemyTarget = cand.isEnemy,
            wealthLabel = cand.profile.wealthLabel,
            cursorPos = 0.05,
            cursorDir = 1,
            cursorSpeed = speed,
            sweetStart = (center - sweetWidth * 0.5).coerceIn(0.08, 0.85),
            sweetEnd = (center + sweetWidth * 0.5).coerceIn(0.18, 0.94),
            jackpotStart = (center - jackpotWidth * 0.5).coerceIn(0.10, 0.88),
            jackpotEnd = (center + jackpotWidth * 0.5).coerceIn(0.14, 0.92),
            attemptsLeft = 2,
            successOddsPct = odds,
            behindBonus = behind,
            nightBonus = isNight,
            witnessRiskCount = witnesses.size,
            statusNote = if (witnesses.isNotEmpty()) "${witnesses.size} witness nearby — hit the sweet spot cleanly!" else "Tap Lift Pouch inside the emerald/gold zone!",
        )
        sfx.click()
        return true
    }

    // Everyday target -> Instant Sleight-of-Hand Roll
    val roll = Random.nextInt(100)
    if (roll < odds) {
        awardPickpocketSuccess(session, cand, isJackpot = roll < (odds / 4), witnesses = witnesses, callbacks = callbacks)
        return true
    }
    handlePickpocketFailure(session, cand, witnesses)
    return false
}

fun strikePickpocketTiming(
    session: GameWorldSession,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val pp = session.activePickpocket ?: return false
    val cand = if (pp.isEnemyTarget) {
        val en = session.getActiveEnemies().firstOrNull { it.id == pp.targetId && !it.dead } ?: run {
            session.activePickpocket = null
            return false
        }
        PickpocketCandidate(en.id, en.name, en.x, en.y, en.facing, true, getEnemyPickpocketProfile(en), enemy = en)
    } else {
        val npc = session.getActiveNpcs().firstOrNull { it.id == pp.targetId && !it.dead } ?: run {
            session.activePickpocket = null
            return false
        }
        PickpocketCandidate(npc.id, npc.name, npc.x, npc.y, npc.facing, false, getPickpocketTargetProfile(npc), npc = npc)
    }

    val witnesses = if (cand.isEnemy) emptyList() else findCrimeWitnesses(session, radius = 7.2, excludeNpcId = cand.id)
    val inJackpot = pp.cursorPos in pp.jackpotStart..pp.jackpotEnd
    val inSweet = pp.cursorPos in pp.sweetStart..pp.sweetEnd

    if (inSweet) {
        session.activePickpocket = null
        awardPickpocketSuccess(session, cand, isJackpot = inJackpot, witnesses = witnesses, callbacks = callbacks)
        return true
    }

    val remaining = pp.attemptsLeft - 1
    if (remaining > 0) {
        sfx.click()
        session.activePickpocket = pp.copy(
            attemptsLeft = remaining,
            cursorSpeed = (pp.cursorSpeed * 1.12).coerceAtMost(1.32),
            statusNote = "Slipped! $remaining attempt left — steady your hand!",
        )
        return false
    }

    session.activePickpocket = null
    handlePickpocketFailure(session, cand, witnesses)
    return false
}

fun cancelPickpocketSession(session: GameWorldSession) {
    if (session.activePickpocket != null) {
        session.activePickpocket = null
        sfx.click()
        setStatus(session, "Withdrew your hand quietly.")
    }
}

private fun awardPickpocketSuccess(
    session: GameWorldSession,
    cand: PickpocketCandidate,
    isJackpot: Boolean,
    witnesses: List<NPC>,
    callbacks: SimulationCallbacks?,
) {
    val p = session.player
    val subLv = (p.skills[SkillId.SUBTERFUGE] ?: 0.0).coerceIn(0.0, 100.0)
    p.pickpocketCooldowns[cand.id] = session.dayCount
    p.totalPickpockets += 1

    val goldMult = (if (isJackpot) 1.55 else 1.0) * (1.0 + subLv * 0.008)
    val rawGold = Random.nextInt(cand.profile.baseGoldRange.first, cand.profile.baseGoldRange.last + 1)
    val stolenGold = (rawGold * goldMult).roundToInt().coerceAtLeast(6)
    p.gold += stolenGold
    p.lifetimeStolenValue += stolenGold

    val rareChance = (if (isJackpot) 0.72 else 0.16) + (if (subLv >= 50.0) 0.14 else 0.0)
    val pool = if (Random.nextDouble() < rareChance && cand.profile.rareLootPool.isNotEmpty()) {
        cand.profile.rareLootPool
    } else {
        cand.profile.lootPool
    }
    var liftedItemName: String? = null
    if (pool.isNotEmpty() && (isJackpot || Random.nextDouble() < 0.72)) {
        val tplId = pool[Random.nextInt(pool.size)]
        val item = createItemFromTemplate(tplId, 1).apply {
            isStolen = !cand.isEnemy
        }
        addInventoryItem(session, item)
        p.lifetimeStolenValue += item.baseValue
        liftedItemName = item.name
    }

    val xpGain = (if (cand.profile.isRichTarget) 1.85 else 1.05) + (if (isJackpot) 0.65 else 0.0)
    gainSkill(session, SkillId.SUBTERFUGE, xpGain, cand.profile.baseDifficulty * 55.0, callbacks)

    sfx.coin()
    spawnParticles(session, cand.x, cand.y, if (isJackpot) "#fbbf24" else "#818cf8", 12, 2.0)
    val itemSuffix = liftedItemName?.let { " + $it (STOLEN)" } ?: ""
    val jackpotPrefix = if (isJackpot) "JACKPOT! " else ""
    spawnFloatingText(session, p.x, p.y - 1.35, "${jackpotPrefix}Lifted ${stolenGold}g$itemSuffix", "#fbbf24", 1.8)

    // Even on a successful lift, if a nearby witness has clear line of sight and spots you, raise a minor alarm
    val spottedWitness = witnesses.firstOrNull { w ->
        val spotChance = (0.38 - (subLv / 100.0) * 0.28).coerceIn(0.06, 0.38)
        Random.nextDouble() < spotChance
    }
    if (spottedWitness != null) {
        recordWitnessedCrime(
            session = session,
            crimeLabel = "Spotted Pickpocketing",
            bountyAdd = max(18, cand.profile.bountyOnFail / 2),
            repLoss = max(3, cand.profile.repHitOnFail / 2),
            witness = spottedWitness,
        )
    } else {
        setStatus(session, "${jackpotPrefix}Silently lifted ${stolenGold}g$itemSuffix from ${cand.name}!")
    }
}

private fun handlePickpocketFailure(
    session: GameWorldSession,
    cand: PickpocketCandidate,
    witnesses: List<NPC>,
) {
    val p = session.player
    p.pickpocketCooldowns[cand.id] = session.dayCount
    breakStealth(session)

    if (cand.isEnemy && cand.enemy != null) {
        cand.enemy.provoked = true
        cand.enemy.aiState = AiState.CHASE
        cand.enemy.facing = computeFacingToward(cand.enemy.x, cand.enemy.y, p.x, p.y)
        spawnFloatingText(session, cand.x, cand.y - 1.4, "Caught! Outlaw Attacks!", "#ef4444", 1.8)
        setStatus(session, "${cand.name} caught your hand in their pouch and lunged!")
        return
    }

    val witness = witnesses.firstOrNull() ?: cand.npc
    recordWitnessedCrime(
        session = session,
        crimeLabel = "Pickpocket Attempt",
        bountyAdd = cand.profile.bountyOnFail.coerceAtLeast(25),
        repLoss = cand.profile.repHitOnFail.coerceAtLeast(4),
        witness = witness,
        provokeWitness = cand.npc?.role == NpcRole.GUARD || cand.npc?.role == NpcRole.RANGER,
    )
}

fun useSmokePellet(
    session: GameWorldSession,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val p = session.player
    if (p.isDead) return false
    if (consumeInventoryQty(p, SMOKE_PELLET_TEMPLATE_ID, 1) < 1) {
        setStatus(session, "No Shadow Smoke Pellets left! Craft them under Field Craft → Subterfuge or buy from a Fence.")
        return false
    }
    val subLv = (p.skills[SkillId.SUBTERFUGE] ?: 0.0).coerceIn(0.0, 100.0)
    val dur = if (subLv >= 70.0) 5.5 else 4.5
    session.stealthSmokeTimerSec = dur
    session.isSneaking = true
    session.stealthVisibility = 0.0
    session.stealthEyeState = StealthEyeState.HIDDEN
    session.activeWatchConfrontation = null

    // Drop aggro on nearby enemies and calm nearby guards temporarily
    for (en in session.getActiveEnemies()) {
        if (!en.dead && hypot(en.x - p.x, en.y - p.y) <= 10.0) {
            en.aiState = AiState.IDLE
            en.provoked = false
        }
    }
    for (npc in session.getActiveNpcs()) {
        if (!npc.dead && hypot(npc.x - p.x, npc.y - p.y) <= 10.0) {
            npc.provoked = false
            npc.warningCooldownSec = max(npc.warningCooldownSec, 12.0)
        }
    }

    gainSkill(session, SkillId.SUBTERFUGE, 0.6, null, callbacks)
    sfx.dodge()
    spawnParticles(session, p.x, p.y, "#94a3b8", 24, 3.2, z = 0.3, size = 4.2, ttl = 0.9)
    spawnParticles(session, p.x, p.y, "#6366f1", 14, 2.5, z = 0.2, size = 3.0, ttl = 0.7)
    spawnFloatingText(session, p.x, p.y - 1.45, "SHADOW VANISH (${String.format("%.1f", dur)}s)!", "#818cf8", 1.9)
    setStatus(session, "Detonated a Shadow Smoke Pellet! Enemies lost sight and you vanished into Hidden stealth.")
    return true
}

fun useForgedWatchWrit(
    session: GameWorldSession,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val p = session.player
    if (p.bountyGold <= 0 && p.reputation >= 0 && p.crimeHeat <= 0.0) {
        setStatus(session, "Your Watch record is already spotless — save your Forged Watch Writ for when you have a Bounty.")
        return false
    }
    if (consumeInventoryQty(p, FORGED_WRIT_TEMPLATE_ID, 1) < 1) {
        setStatus(session, "You don't have a Forged Watch Writ in your Pack.")
        return false
    }
    val cleared = min(p.bountyGold, 150)
    p.bountyGold = max(0, p.bountyGold - 150)
    p.crimeHeat = max(0.0, p.crimeHeat - 55.0)
    if (p.reputation < 0) {
        p.reputation = min(0, p.reputation + 10)
    }
    session.activeWatchConfrontation = null
    for (zone in session.world.values) {
        for (npc in zone.npcs) {
            if (npc.role == NpcRole.GUARD || npc.role == NpcRole.RANGER) {
                npc.provoked = false
                npc.warningCooldownSec = max(npc.warningCooldownSec, 18.0)
            }
        }
    }
    gainSkill(session, SkillId.SUBTERFUGE, 0.85, null, callbacks)
    sfx.coin()
    spawnParticles(session, p.x, p.y, "#fbbf24", 14, 2.2)
    spawnFloatingText(session, p.x, p.y - 1.45, "Forged Writ Accepted! (-${cleared}g Bounty)", "#fbbf24", 2.0)
    setStatus(session, "Presented a Forged Watch Writ! Cleared ${cleared}g Bounty & cooled Watch Heat without losing stolen goods.")
    return true
}

fun triggerWatchConfrontationIfNeeded(
    session: GameWorldSession,
    guardNpc: NPC,
): Boolean {
    val p = session.player
    if (p.isDead || session.activeWatchConfrontation != null) return false
    if (isPlayerHiddenInStealth(session)) return false
    val totalOwed = p.bountyGold + computeCivicRestitutionFine(p.reputation)
    if (totalOwed <= 0) return false

    guardNpc.warningCooldownSec = 26.0
    guardNpc.facing = computeFacingToward(guardNpc.x, guardNpc.y, p.x, p.y)
    p.targetX = null
    p.targetY = null

    val stolenCount = p.inventory.filter { it.isStolen }.sumOf { it.quantity }
    val hasWrit = p.inventory.any { it.templateId == FORGED_WRIT_TEMPLATE_ID && it.quantity > 0 }
    session.activeWatchConfrontation = WatchConfrontationState(
        guardNpcId = guardNpc.id,
        guardName = guardNpc.name,
        bountyGold = totalOwed,
        stolenItemCount = stolenCount,
        hasForgedWrit = hasWrit,
        reputation = p.reputation,
        summary = "${guardNpc.name} blocks your path: \"Hold it right there! You owe ${totalOwed}g to the Valenford Watch. Settle your bounty and surrender any stolen goods, or answer to steel!\"",
    )
    sfx.humanVoice(sfx.getNpcVoiceProfile(guardNpc.role.wire), VoiceEmotion.WARN, sfx.getNpcPitchBias(guardNpc.id), calcAudioPan(guardNpc.x, p.x))
    spawnFloatingText(session, guardNpc.x, guardNpc.y - 1.5, "Halt! (${totalOwed}g Bounty)", "#fca5a5", 2.4)
    return true
}

fun resolveWatchPayAndSurrender(session: GameWorldSession): Boolean {
    val conf = session.activeWatchConfrontation ?: return false
    val p = session.player
    val owed = conf.bountyGold
    if (p.gold < owed) {
        setStatus(session, "You only have ${p.gold}g (need ${owed}g) — flee, use a Smoke Pellet, or present a Forged Writ!")
        return false
    }
    p.gold -= owed
    val confiscated = p.inventory.filter { it.isStolen }.sumOf { it.quantity }
    p.inventory.removeAll { it.isStolen }
    p.bountyGold = 0
    p.crimeHeat = 0.0
    if (p.reputation < 0) p.reputation = 0
    session.activeWatchConfrontation = null
    for (zone in session.world.values) {
        for (npc in zone.npcs) {
            if (npc.role == NpcRole.GUARD || npc.role == NpcRole.RANGER) {
                npc.provoked = false
                npc.warningCooldownSec = 20.0
            }
        }
    }
    syncEncumbranceStatus(session)
    sfx.coin()
    spawnParticles(session, p.x, p.y, "#34d399", 14, 2.2)
    val confMsg = if (confiscated > 0) " and surrendered $confiscated stolen item(s)" else ""
    spawnFloatingText(session, p.x, p.y - 1.4, "Bounty Cleared!", "#34d399", 1.9)
    setStatus(session, "Paid ${owed}g to ${conf.guardName}$confMsg. Your Watch record is clear.")
    return true
}

fun resolveWatchFlee(
    session: GameWorldSession,
    useSmoke: Boolean,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val conf = session.activeWatchConfrontation ?: return false
    if (useSmoke) {
        return useSmokePellet(session, callbacks)
    }
    session.activeWatchConfrontation = null
    val guard = session.getActiveNpcs().firstOrNull { it.id == conf.guardNpcId && !it.dead }
    if (guard != null) {
        guard.provoked = true
        guard.warningCooldownSec = 14.0
    }
    session.player.crimeHeat = min(100.0, session.player.crimeHeat + 20.0)
    sfx.dodge()
    spawnFloatingText(session, session.player.x, session.player.y - 1.4, "Broke Arrest — Flee!", "#ef4444", 1.9)
    setStatus(session, "You broke away from ${conf.guardName}! Outrun the Watch or vanish with a Smoke Pellet!")
    return true
}

fun computeLaunderFee(player: PlayerState, item: GameItem): Int {
    val subLv = (player.skills[SkillId.SUBTERFUGE] ?: 0.0).coerceIn(0.0, 100.0)
    val rate = if (subLv >= 90.0) 0.12 else 0.25
    return max(5, (item.baseValue * item.quantity * rate).roundToInt())
}

fun handleLaunderStolenItem(
    session: GameWorldSession,
    item: GameItem,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val p = session.player
    if (!item.isStolen) {
        setStatus(session, "${item.name} is already clean.")
        return false
    }
    val fee = computeLaunderFee(p, item)
    if (p.gold < fee) {
        setStatus(session, "Laundering ${item.name} costs ${fee}g (you have ${p.gold}g).")
        return false
    }
    p.gold -= fee
    p.inventory.remove(item)
    val cleaned = item.copy(isStolen = false)
    addInventoryItem(session, cleaned)
    gainSkill(session, SkillId.SUBTERFUGE, 0.35, null, callbacks)
    sfx.coin()
    spawnFloatingText(session, p.x, p.y - 1.35, "Laundered: ${item.name}", "#34d399", 1.5)
    setStatus(session, "Fence laundered ${item.name} for ${fee}g — STOLEN mark removed!")
    return true
}

fun computeFenceBribeCost(player: PlayerState): Int {
    val total = player.bountyGold + computeCivicRestitutionFine(player.reputation)
    if (total <= 0) return 0
    val subLv = (player.skills[SkillId.SUBTERFUGE] ?: 0.0).coerceIn(0.0, 100.0)
    val mult = if (subLv >= 90.0) 0.50 else 0.65
    return max(25, (total * mult).roundToInt())
}

fun handleFenceBribeBounty(session: GameWorldSession): Boolean {
    val p = session.player
    val fee = computeFenceBribeCost(p)
    if (fee <= 0) {
        setStatus(session, "You have no active Watch Bounty to erase.")
        return false
    }
    if (p.gold < fee) {
        setStatus(session, "Bribing the Watch ledger through the Fence costs ${fee}g (you have ${p.gold}g).")
        return false
    }
    p.gold -= fee
    p.bountyGold = 0
    p.crimeHeat = 0.0
    if (p.reputation < 0) p.reputation = min(0, p.reputation + 15)
    for (zone in session.world.values) {
        for (npc in zone.npcs) {
            if (npc.role == NpcRole.GUARD || npc.role == NpcRole.RANGER) {
                npc.provoked = false
            }
        }
    }
    sfx.coin()
    spawnParticles(session, p.x, p.y, "#a855f7", 14, 2.2)
    spawnFloatingText(session, p.x, p.y - 1.4, "Watch Ledger Wiped!", "#a855f7", 1.9)
    setStatus(session, "Paid ${fee}g in underworld grease — Bounty erased and your stolen haul stays safe!")
    return true
}
