package com.example.game.engine

import com.example.game.audio.CreatureAudioEvent
import com.example.game.audio.sfx
import com.example.game.data.*
import com.example.game.model.*
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

data class WeaponTechniqueSpec(
    val id: String,
    val name: String,
    val shortLabel: String,
    val staminaCost: Double,
    val cooldownSec: Double,
    val accentHex: String,
    val summary: String,
)

data class StanceCombatMods(
    val dmgMult: Double,
    val speedMult: Double,
    val stamCostMult: Double,
    val parryWindowSec: Double,
    val critBonus: Double,
    val reachBonus: Double,
    val armorBreak: Boolean,
)

data class ResolvedAmmoShot(
    val ammoKind: SpecialAmmoKind,
    val templateId: String?,
    val bonusDmg: Int,
    val critBonus: Double,
    val colorHex: String,
    val statusKind: CombatStatusKind?,
    val statusDuration: Double,
    val slowDuration: Double?,
    val aoeRadius: Double?,
)

fun isRangedWeaponArchetype(arch: ItemArchetype?): Boolean =
    arch == ItemArchetype.BOW || arch == ItemArchetype.CROSSBOW

fun isUndeadOrSpectral(kind: EnemyKind): Boolean =
    kind in setOf(
        EnemyKind.SKELETON,
        EnemyKind.LICH_LORD,
        EnemyKind.GLOOM_STALKER,
        EnemyKind.LANTERN_WISP,
        EnemyKind.ASTRAL_SENTINEL,
        EnemyKind.ELDER_VOID_DRAGON,
    )

fun hasCombatStatus(list: List<CombatStatusEffect>, kind: CombatStatusKind): Boolean =
    list.any { it.kind == kind && it.remainingSec > 0.0 }

fun getStanceCombatMods(stance: CombatStance): StanceCombatMods = when (stance) {
    CombatStance.BALANCED -> StanceCombatMods(
        dmgMult = 1.0,
        speedMult = 1.0,
        stamCostMult = 1.0,
        parryWindowSec = 0.36,
        critBonus = 0.02,
        reachBonus = 0.0,
        armorBreak = false,
    )
    CombatStance.AGGRESSIVE -> StanceCombatMods(
        dmgMult = 1.32,
        speedMult = 0.88,
        stamCostMult = 1.25,
        parryWindowSec = 0.24,
        critBonus = 0.07,
        reachBonus = 0.15,
        armorBreak = true,
    )
    CombatStance.DEFENSIVE -> StanceCombatMods(
        dmgMult = 0.88,
        speedMult = 1.18,
        stamCostMult = 0.82,
        parryWindowSec = 0.48,
        critBonus = 0.0,
        reachBonus = 0.0,
        armorBreak = false,
    )
}

fun getWeaponTechniqueSpec(arch: ItemArchetype?): WeaponTechniqueSpec = when (arch) {
    ItemArchetype.DAGGER -> WeaponTechniqueSpec(
        id = "shadow_lunge",
        name = "Shadow Lunge",
        shortLabel = "Lunge",
        staminaCost = 18.0,
        cooldownSec = 4.5,
        accentHex = "#c084fc",
        summary = "Dash through a foe, inflicting deep Bleed and flank Crit.",
    )
    ItemArchetype.SHORTSWORD, ItemArchetype.BROADSWORD -> WeaponTechniqueSpec(
        id = "twin_slash",
        name = "Twin Slash",
        shortLabel = "Twin",
        staminaCost = 20.0,
        cooldownSec = 5.0,
        accentHex = "#fbbf24",
        summary = "Rapid cross-cut striking twice and staggering your target.",
    )
    ItemArchetype.BATTLEAXE -> WeaponTechniqueSpec(
        id = "rending_cleave",
        name = "Rending Cleave",
        shortLabel = "Cleave",
        staminaCost = 24.0,
        cooldownSec = 5.5,
        accentHex = "#f87171",
        summary = "Wide 140° arc that inflicts Bleed and Sunders enemy armor.",
    )
    ItemArchetype.GREATSWORD -> WeaponTechniqueSpec(
        id = "executioners_arc",
        name = "Executioner's Arc",
        shortLabel = "Execute",
        staminaCost = 26.0,
        cooldownSec = 6.5,
        accentHex = "#fb923c",
        summary = "Colossal sweep dealing +35% damage to wounded foes (<40% HP).",
    )
    ItemArchetype.SPEAR -> WeaponTechniqueSpec(
        id = "phalanx_skewer",
        name = "Phalanx Skewer",
        shortLabel = "Skewer",
        staminaCost = 20.0,
        cooldownSec = 5.0,
        accentHex = "#38bdf8",
        summary = "3.4-tile piercing line thrust driving enemies back with Sunder.",
    )
    ItemArchetype.WARHAMMER -> WeaponTechniqueSpec(
        id = "earthshaker_slam",
        name = "Earthshaker Slam",
        shortLabel = "Slam",
        staminaCost = 26.0,
        cooldownSec = 6.5,
        accentHex = "#f59e0b",
        summary = "Crushing AoE shockwave that shatters shields, Sunders & Staggers.",
    )
    ItemArchetype.BOW -> WeaponTechniqueSpec(
        id = "hunters_volley",
        name = "Hunter's Volley",
        shortLabel = "Volley",
        staminaCost = 22.0,
        cooldownSec = 5.5,
        accentHex = "#34d399",
        summary = "Loose a 3-arrow fan using your active arrow type.",
    )
    ItemArchetype.CROSSBOW -> WeaponTechniqueSpec(
        id = "siege_bolt",
        name = "Siege Bolt",
        shortLabel = "Siege",
        staminaCost = 22.0,
        cooldownSec = 6.0,
        accentHex = "#60a5fa",
        summary = "Piercing heavy bolt that shatters shields and staggers casters.",
    )
    else -> WeaponTechniqueSpec(
        id = "vanguard_strike",
        name = "Power Strike",
        shortLabel = "Strike",
        staminaCost = 20.0,
        cooldownSec = 5.0,
        accentHex = "#fbbf24",
        summary = "Focused heavy strike that knocks back and staggers foes.",
    )
}

fun getEnemyCombatArchetype(en: Enemy): EnemyCombatArchetype {
    if (en.isBoss || en.isElite || en.kind == EnemyKind.LICH_LORD || en.kind == EnemyKind.ELDER_VOID_DRAGON || en.kind == EnemyKind.OBSIDIAN_BEHEMOTH) {
        return EnemyCombatArchetype.BOSS
    }
    if (en.attackRange > 2.2 || en.kind in setOf(
            EnemyKind.BANDIT_ARCHER,
            EnemyKind.THORN_SPRITE,
            EnemyKind.ASH_WYVERN,
            EnemyKind.TIDE_DRAKE,
            EnemyKind.LANTERN_WISP,
            EnemyKind.CINDERBORN_PHOENIX,
            EnemyKind.ASTRAL_SENTINEL,
        )
    ) {
        return EnemyCombatArchetype.RANGED_CASTER
    }
    if (en.kind in setOf(
            EnemyKind.WOLF,
            EnemyKind.FOX,
            EnemyKind.GLOOM_STALKER,
            EnemyKind.PEREGRINE_FALCON,
            EnemyKind.CRYSTAL_FOX,
            EnemyKind.STORMCREST_GRIFFIN,
            EnemyKind.FROSTMANE_MANTICORE,
        )
    ) {
        return EnemyCombatArchetype.FLANKER
    }
    if (en.kind in setOf(
            EnemyKind.SKELETON,
            EnemyKind.CRAB,
            EnemyKind.MOSS_TURTLE,
        ) || (en.kind == EnemyKind.BANDIT && (en.zoneId == BiomeId.IRONCRAG || en.zoneId == BiomeId.RUINS || en.name.contains("Vanguard", true) || en.name.contains("Shield", true) || en.name.contains("Captain", true)))
    ) {
        return EnemyCombatArchetype.SHIELD_BEARER
    }
    return EnemyCombatArchetype.BRUISER
}

fun applyCombatStatusToEnemy(
    session: GameWorldSession,
    en: Enemy,
    kind: CombatStatusKind,
    durationSec: Double,
    dps: Double = 0.0,
    sourceName: String = "",
) {
    if (en.dead) return
    val effDur = if (en.isBoss || en.isElite) {
        if (kind == CombatStatusKind.STAGGER) durationSec * 0.6 else durationSec * 0.85
    } else durationSec
    val existing = en.statusEffects.firstOrNull { it.kind == kind }
    if (existing != null) {
        existing.remainingSec = max(existing.remainingSec, effDur)
    } else {
        en.statusEffects += CombatStatusEffect(
            kind = kind,
            remainingSec = effDur,
            durationSec = effDur,
            dps = dps,
            sourceName = sourceName,
        )
        spawnFloatingText(session, en.x, en.y - 1.35, kind.label.uppercase(), kind.colorHex, 1.0)
    }
    if (kind == CombatStatusKind.STAGGER) {
        en.windupTimer = 0.0
        en.attackCooldown = max(en.attackCooldown, effDur * 0.75)
        if (en.shieldGuardActive) {
            en.shieldGuardActive = false
            en.shieldGuardCooldown = 5.5
            spawnFloatingText(session, en.x, en.y - 1.55, "GUARD BROKEN!", "#fde047", 1.25)
        }
        // Interrupt pending telegraphs cast by this enemy
        session.groundTelegraphs.removeAll { it.sourceEnemyId == en.id && !it.resolved }
    }
}

fun applyCombatStatusToPlayer(
    session: GameWorldSession,
    kind: CombatStatusKind,
    durationSec: Double,
    dps: Double = 0.0,
    sourceName: String = "",
) {
    val p = session.player
    if (p.isDead) return
    val existing = p.statusEffects.firstOrNull { it.kind == kind }
    if (existing != null) {
        existing.remainingSec = max(existing.remainingSec, durationSec)
    } else {
        p.statusEffects += CombatStatusEffect(
            kind = kind,
            remainingSec = durationSec,
            durationSec = durationSec,
            dps = dps,
            sourceName = sourceName,
        )
        spawnFloatingText(session, p.x, p.y - 1.35, "${kind.label}!", kind.colorHex, 1.1)
    }
}

fun getActiveAmmoCount(player: PlayerState, kind: SpecialAmmoKind): Int {
    val tid = kind.templateId
    if (tid != null) {
        return getInventoryResourceQty(player, tid)
    }
    val best = getBestCarriedArrows(player.inventory)
    return if (best.templateId == null) 999 else best.quantity
}

fun resolveSpecialAmmoShot(player: PlayerState): ResolvedAmmoShot {
    val requested = player.activeAmmoKind
    if (requested != SpecialAmmoKind.STANDARD && requested.templateId != null) {
        val qty = getInventoryResourceQty(player, requested.templateId)
        if (qty > 0) {
            return when (requested) {
                SpecialAmmoKind.FIRE -> ResolvedAmmoShot(
                    ammoKind = SpecialAmmoKind.FIRE,
                    templateId = requested.templateId,
                    bonusDmg = 10,
                    critBonus = 0.03,
                    colorHex = "#fb923c",
                    statusKind = null,
                    statusDuration = 0.0,
                    slowDuration = null,
                    aoeRadius = 1.65,
                )
                SpecialAmmoKind.FROST -> ResolvedAmmoShot(
                    ammoKind = SpecialAmmoKind.FROST,
                    templateId = requested.templateId,
                    bonusDmg = 9,
                    critBonus = 0.02,
                    colorHex = "#38bdf8",
                    statusKind = CombatStatusKind.SUNDER,
                    statusDuration = 6.0,
                    slowDuration = 3.2,
                    aoeRadius = null,
                )
                SpecialAmmoKind.VENOM -> ResolvedAmmoShot(
                    ammoKind = SpecialAmmoKind.VENOM,
                    templateId = requested.templateId,
                    bonusDmg = 9,
                    critBonus = 0.02,
                    colorHex = "#4ade80",
                    statusKind = CombatStatusKind.POISON,
                    statusDuration = 6.5,
                    slowDuration = 1.8,
                    aoeRadius = null,
                )
                SpecialAmmoKind.SILVER -> ResolvedAmmoShot(
                    ammoKind = SpecialAmmoKind.SILVER,
                    templateId = requested.templateId,
                    bonusDmg = 11,
                    critBonus = 0.05,
                    colorHex = "#e2e8f0",
                    statusKind = CombatStatusKind.STAGGER,
                    statusDuration = 1.1,
                    slowDuration = null,
                    aoeRadius = null,
                )
                SpecialAmmoKind.STANDARD -> ResolvedAmmoShot(SpecialAmmoKind.STANDARD, null, 0, 0.0, "#fde68a", null, 0.0, null, null)
            }
        }
    }
    val std = getBestCarriedArrows(player.inventory)
    return ResolvedAmmoShot(
        ammoKind = SpecialAmmoKind.STANDARD,
        templateId = std.templateId,
        bonusDmg = std.bonusDmg,
        critBonus = std.critBonus,
        colorHex = if (std.templateId == "mithril_arrow") "#67e8f9" else "#fde68a",
        statusKind = null,
        statusDuration = 0.0,
        slowDuration = null,
        aoeRadius = null,
    )
}

fun cycleCombatStance(session: GameWorldSession) {
    val p = session.player
    p.combatStance = p.combatStance.next()
    sfx.click()
    spawnFloatingText(session, p.x, p.y - 1.35, "${p.combatStance.label} Stance", p.combatStance.colorHex, 1.3)
    setStatus(session, "${p.combatStance.label} Stance: ${p.combatStance.summary}")
}

fun cycleSpecialAmmo(session: GameWorldSession) {
    val p = session.player
    // Cycle to the next ammo kind that the player has in pack (always includes STANDARD)
    var candidate = p.activeAmmoKind
    for (i in 0 until SpecialAmmoKind.entries.size) {
        candidate = candidate.next()
        if (candidate == SpecialAmmoKind.STANDARD || getActiveAmmoCount(p, candidate) > 0) {
            break
        }
    }
    p.activeAmmoKind = candidate
    sfx.click()
    val countLabel = if (candidate == SpecialAmmoKind.STANDARD) {
        val std = getBestCarriedArrows(p.inventory)
        if (std.templateId == null) "∞ Light" else "${std.quantity}x ${std.name}"
    } else {
        "${getActiveAmmoCount(p, candidate)}x ${candidate.label}"
    }
    spawnFloatingText(session, p.x, p.y - 1.25, "Quiver: ${candidate.shortLabel}", candidate.colorHex, 1.2)
    setStatus(session, "Active Ammunition: $countLabel.")
}

fun applyBladeOilFromPack(session: GameWorldSession, oilKind: BladeOilKind): Boolean {
    val p = session.player
    val tid = oilKind.templateId ?: return false
    if (getInventoryResourceQty(p, tid) <= 0) {
        setStatus(session, "No ${oilKind.label} left in your Pack.")
        return false
    }
    val wep = p.equipment[EquipSlot.WEAPON]
    if (wep != null && (isArcaneFocusItem(wep) || isRangedWeaponArchetype(wep.visuals?.archetype))) {
        setStatus(session, "Equip a melee weapon to coat it with ${oilKind.label}!")
        return false
    }
    consumeInventoryQty(p, tid, 1)
    p.activeBladeOil = oilKind
    p.bladeOilRemainingSec = 180.0
    sfx.alchemy()
    spawnParticles(session, p.x, p.y, oilKind.colorHex, 12, 2.2)
    spawnFloatingText(session, p.x, p.y - 1.35, "Coated: ${oilKind.label}!", oilKind.colorHex, 1.5)
    setStatus(session, "Coated ${wep?.name ?: "weapon"} in ${oilKind.label} for 3 minutes!")
    return true
}

fun quickApplyNextBladeOil(session: GameWorldSession) {
    val p = session.player
    val ownedOils = listOf(BladeOilKind.FIRE, BladeOilKind.FROST, BladeOilKind.VENOM, BladeOilKind.SILVER)
        .filter { it.templateId != null && getInventoryResourceQty(p, it.templateId) > 0 }
    if (ownedOils.isEmpty()) {
        setStatus(session, "No Blade Oils in Pack — brew them in Field Craft or buy from Valenford merchants.")
        sfx.click()
        return
    }
    val curIdx = ownedOils.indexOf(p.activeBladeOil)
    val nextOil = ownedOils[(curIdx + 1) % ownedOils.size]
    applyBladeOilFromPack(session, nextOil)
}

fun setPlayerBlockingWithParry(session: GameWorldSession, blocking: Boolean) {
    val p = session.player
    if (p.isDead) {
        p.blocking = false
        p.parryWindowSec = 0.0
        return
    }
    val wasBlocking = p.blocking
    p.blocking = blocking
    if (blocking && !wasBlocking && p.stamina >= 6.0) {
        val stanceMods = getStanceCombatMods(p.combatStance)
        val parryBonus = if (p.equipment[EquipSlot.OFFHAND]?.visuals?.archetype == ItemArchetype.PARRYBLADE) 0.10 else 0.0
        val skillBonus = min(0.12, (p.skills[SkillId.PARRYING] ?: 0.0) * 0.0012)
        p.parryWindowSec = stanceMods.parryWindowSec + parryBonus + skillBonus
        sfx.click()
    } else if (!blocking) {
        p.parryWindowSec = 0.0
    }
}

fun triggerPerfectParry(
    session: GameWorldSession,
    attacker: Enemy?,
    attackerName: String,
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player
    p.parryWindowSec = 0.0
    p.invulnTimer = max(p.invulnTimer, 0.55)
    p.riposteReadySec = 2.8
    p.stamina = min(p.maxStamina, p.stamina + 18.0)
    sfx.parry(0f)
    sfx.anvilStrike(2)
    spawnParticles(session, p.x, p.y, "#fde047", 18, 3.2)
    spawnFloatingText(session, p.x, p.y - 1.4, "PERFECT PARRY!", "#fde047", 1.55)
    gainSkill(session, SkillId.PARRYING, 0.85, null, callbacks)
    gainSkill(session, SkillId.TACTICS, 0.35, null, callbacks)

    if (attacker != null && !attacker.dead) {
        applyCombatStatusToEnemy(session, attacker, CombatStatusKind.STAGGER, 1.9, 0.0, "Perfect Parry")
        val kbMult = when {
            attacker.mythicTier > 0 -> 0.25
            attacker.isBoss -> 0.45
            else -> 1.0
        }
        val dx = attacker.x - p.x
        val dy = attacker.y - p.y
        val len = max(0.1, hypot(dx, dy))
        attacker.knockbackVx = (dx / len) * 5.2 * kbMult
        attacker.knockbackVy = (dy / len) * 5.2 * kbMult
    }
    setStatus(session, "Perfect Parry vs $attackerName! Staggered foe — strike now for a 1.85x Counter-Riposte!")
}

fun performDodgeRoll(
    session: GameWorldSession,
    inputDx: Double,
    inputDy: Double,
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player
    if (p.isDead) return
    if (p.dodgeCooldown > 0.0 || p.dodgeTimer > 0.0) return

    val encumbrance = getEncumbranceInfo(
        getInventoryWeight(p.inventory),
        getPlayerMaxCarryWeight(p).toDouble(),
        p.skills[SkillId.ATHLETICS] ?: 0.0,
    )
    if (!encumbrance.canDodge) {
        setStatus(session, "Too Overburdened to Dodge Roll! Drop weight or train Athletics 40.")
        return
    }
    val stanceMods = getStanceCombatMods(p.combatStance)
    val stamCost = (18.0 * encumbrance.stamCostMult * stanceMods.stamCostMult).roundToInt().toDouble()
    if (p.stamina < stamCost) {
        setStatus(session, "Need ${stamCost.toInt()} Stamina to Dodge Roll!")
        return
    }

    var dx = inputDx
    var dy = inputDy
    val mag = hypot(dx, dy)
    if (mag > 0.1) {
        dx /= mag
        dy /= mag
    } else {
        val (fx, fy) = directionToUnitVector(p.facing)
        dx = fx
        dy = fy
    }

    p.stamina -= stamCost
    p.blocking = false
    p.bowDrawing = false
    p.bowDrawSec = 0.0
    p.dodgeDirX = dx
    p.dodgeDirY = dy
    p.dodgeTimer = 0.28
    p.invulnTimer = max(p.invulnTimer, 0.42)
    p.dodgeCooldown = 1.05
    p.targetX = null
    p.targetY = null
    session.dodgeTapReady = true
    session.dodgeTapX = dx
    session.dodgeTapY = dy

    sfx.dodge(0f)
    spawnParticles(session, p.x, p.y, "#e2e8f0", 10, 2.2)
    spawnFloatingText(session, p.x, p.y - 1.15, "DODGE", "#bae6fd", 0.75)
    gainSkill(session, SkillId.ATHLETICS, 0.22, null, callbacks)
}

fun directionToUnitVector(dir: Direction): Pair<Double, Double> = when (dir) {
    Direction.N -> 0.0 to -1.0
    Direction.S -> 0.0 to 1.0
    Direction.E -> 1.0 to 0.0
    Direction.W -> -1.0 to 0.0
    Direction.NE -> 0.707 to -0.707
    Direction.NW -> -0.707 to -0.707
    Direction.SE -> 0.707 to 0.707
    Direction.SW -> -0.707 to 0.707
}

fun startBowOrCrossbowHold(session: GameWorldSession, callbacks: SimulationCallbacks? = null) {
    val p = session.player
    if (p.isDead) return
    val arch = p.equipment[EquipSlot.WEAPON]?.visuals?.archetype
    if (arch == ItemArchetype.BOW) {
        if (p.attackCooldown > 0.0) return
        p.bowDrawing = true
        p.bowDrawSec = 0.0
        p.blocking = false
    } else if (arch == ItemArchetype.CROSSBOW) {
        fireRangedShot(session, drawSec = 0.7, isVolley = false, isSiegeBolt = false, callbacks = callbacks)
    } else {
        performMeleeAttack(session, false, callbacks)
    }
}

fun releaseBowOrCrossbowShot(session: GameWorldSession, callbacks: SimulationCallbacks? = null) {
    val p = session.player
    val arch = p.equipment[EquipSlot.WEAPON]?.visuals?.archetype
    if (arch == ItemArchetype.BOW && p.bowDrawing) {
        val held = p.bowDrawSec
        p.bowDrawing = false
        p.bowDrawSec = 0.0
        fireRangedShot(session, drawSec = held, isVolley = false, isSiegeBolt = false, callbacks = callbacks)
    }
}

fun fireRangedShot(
    session: GameWorldSession,
    drawSec: Double,
    isVolley: Boolean,
    isSiegeBolt: Boolean,
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player
    if (p.isDead) return
    val wep = p.equipment[EquipSlot.WEAPON] ?: return
    val arch = wep.visuals?.archetype
    if (!isRangedWeaponArchetype(arch)) return
    if (!isVolley && !isSiegeBolt) {
        if (arch == ItemArchetype.CROSSBOW && p.crossbowReloadSec > 0.0) {
            setStatus(session, "Reloading Crossbow (${String.format("%.1f", p.crossbowReloadSec)}s)...")
            return
        }
        if (p.attackCooldown > 0.0) return
    }

    val ammo = resolveSpecialAmmoShot(p)
    val buffs = getEffectiveBuffModifiers(p.activeBuffs, getDayPhaseInfo(session.timeOfDay).darkness > 0.35)
    val stanceMods = getStanceCombatMods(p.combatStance)
    val archSkill = p.skills[SkillId.ARCHERY] ?: 0.0
    val (minD, maxD) = getItemDamageRange(wep)
    val wepBase = if (maxD > 0) minD + Random.nextInt(maxD - minD + 1) else 10

    val isSweetSpot = arch == ItemArchetype.BOW && !isVolley && drawSec in 0.50..0.96
    val drawMult = when {
        arch == ItemArchetype.CROSSBOW -> if (isSiegeBolt) 1.58 else 1.24
        isVolley -> 0.84
        isSweetSpot -> 1.55
        drawSec >= 0.96 -> 1.30
        drawSec >= 0.28 -> 1.0 + (drawSec - 0.28) * 0.75
        else -> 0.85
    }

    val riposteBonus = if (p.riposteReadySec > 0.0) {
        p.riposteReadySec = 0.0
        1.55
    } else 1.0

    val augTotals = getPlayerEquippedAugmentTotals(p)
    val quenchBonus = when (wep.quenchedElement) {
        "Fire", "Silver" -> 5.0
        "Frost", "Venom" -> 4.0
        else -> 0.0
    }
    val rawDmg = (wepBase + ammo.bonusDmg + augTotals.damageBonus + quenchBonus + archSkill * 0.30) *
        getItemEffectiveMultiplier(wep) *
        buffs.dmgMult *
        stanceMods.dmgMult *
        drawMult *
        riposteBonus

    val wasHidden = isPlayerHiddenInStealth(session)
    val subLv = (p.skills[SkillId.SUBTERFUGE] ?: 0.0).coerceIn(0.0, 100.0)
    val stealthMult = if (wasHidden) computeAmbushMultiplier(subLv, false) else 1.0
    val critChance = 0.08 + (wep.critBonus ?: 0.0) + ammo.critBonus + stanceMods.critBonus + archSkill * 0.0025 + buffs.critBonus + augTotals.critBonus
    val isCrit = wasHidden || isSweetSpot || riposteBonus > 1.0 || Random.nextDouble() < critChance
    val finalDmg = (if (isCrit) rawDmg * (if (isSweetSpot) 1.68 else 1.55) else rawDmg) * (if (wasHidden) (stealthMult / 1.55).coerceAtLeast(1.12) else 1.0)
    if (wasHidden) {
        breakStealth(session)
        gainSkill(session, SkillId.SUBTERFUGE, 0.95, null, callbacks)
        spawnFloatingText(session, p.x, p.y - 1.45, "SHADOW SHOT!", "#c084fc", 1.45)
        spawnParticles(session, p.x, p.y, "#a855f7", 10, 2.2)
    }

    val (dirX, dirY) = resolveCombatAimVector(session, 12.0)
    val baseAngle = atan2(dirY, dirX)
    val angles = if (isVolley) listOf(baseAngle - 0.22, baseAngle, baseAngle + 0.22) else listOf(baseAngle)
    val shotSpeed = when {
        isSiegeBolt -> 21.0
        arch == ItemArchetype.CROSSBOW -> 19.0
        isSweetSpot -> 18.5
        else -> 15.5
    }

    if (ammo.templateId != null) {
        consumeInventoryQty(p, ammo.templateId, 1)
    }

    for (ang in angles) {
        val vx = cos(ang) * shotSpeed
        val vy = sin(ang) * shotSpeed
        session.projectiles += Projectile(
            id = "ranged_${System.nanoTime()}_${Random.nextInt(999)}",
            x = p.x + cos(ang) * 0.55,
            y = p.y + sin(ang) * 0.55,
            vx = vx,
            vy = vy,
            damage = finalDmg,
            fromPlayer = true,
            color = if (isSweetSpot || isSiegeBolt) "#fde047" else ammo.colorHex,
            radius = if (isSiegeBolt) 0.58 else 0.48,
            ttl = if (arch == ItemArchetype.CROSSBOW) 1.15 else 1.05,
            isArrow = true,
            isCrit = isCrit,
            aoeRadius = ammo.aoeRadius,
            slowDuration = ammo.slowDuration ?: if (buffs.venomSlow) 2.4 else null,
            knockback = if (isSiegeBolt) 6.5 else if (isSweetSpot) 3.5 else 0.0,
            ammoKind = ammo.ammoKind,
            piercing = isSiegeBolt,
            isWeakSpot = isSweetSpot || isSiegeBolt,
            statusKind = if (isSiegeBolt) CombatStatusKind.STAGGER else ammo.statusKind,
            statusDuration = if (isSiegeBolt) 1.8 else ammo.statusDuration,
        )
    }

    if (isSweetSpot) {
        spawnParticles(session, p.x, p.y, "#fde047", 10, 2.2)
        spawnFloatingText(session, p.x, p.y - 1.35, "SWEET SPOT!", "#fde047", 1.15)
    } else if (isSiegeBolt) {
        spawnParticles(session, p.x, p.y, "#60a5fa", 12, 2.4)
        spawnFloatingText(session, p.x, p.y - 1.35, "SIEGE BOLT!", "#60a5fa", 1.2)
    } else if (isVolley) {
        spawnFloatingText(session, p.x, p.y - 1.35, "HUNTER'S VOLLEY!", "#34d399", 1.2)
    }

    p.actionKind = if (isVolley || isSiegeBolt) ActionKind.POWER else ActionKind.MELEE
    p.attackTimer = 0.26
    p.actionDuration = 0.26
    val augSpd = getPlayerEquippedAugmentTotals(p).speedBonus
    val spd = (wep.speedMod ?: 1.0) * stanceMods.speedMult * (1.0 + augSpd)
    if (arch == ItemArchetype.CROSSBOW) {
        p.crossbowReloadSec = max(0.55, 0.92 / spd)
        p.attackCooldown = p.crossbowReloadSec
    } else {
        p.attackCooldown = max(0.26, 0.52 / spd)
    }
    consumeWeaponDurability(session)
    sfx.bowLoose(0f)
}

fun performWeaponTechnique(session: GameWorldSession, callbacks: SimulationCallbacks? = null) {
    val p = session.player
    if (p.isDead) {
        setStatus(session, "Spirits cannot use weapon techniques — resurrect first.")
        return
    }
    val wep = p.equipment[EquipSlot.WEAPON]
    if (isArcaneFocusItem(wep)) {
        setStatus(session, "Wielding an Arcane Focus — cast with your 3 Spell Slots.")
        return
    }
    if (p.techniqueCooldown > 0.0) {
        setStatus(session, "Technique recharging (${String.format("%.1f", p.techniqueCooldown)}s)...")
        return
    }

    val arch = wep?.visuals?.archetype
    val spec = getWeaponTechniqueSpec(arch)
    val encumbrance = getEncumbranceInfo(getInventoryWeight(p.inventory), getPlayerMaxCarryWeight(p).toDouble(), p.skills[SkillId.ATHLETICS] ?: 0.0)
    val stanceMods = getStanceCombatMods(p.combatStance)
    val stamCost = (spec.staminaCost * encumbrance.stamCostMult * stanceMods.stamCostMult).roundToInt().toDouble()
    if (p.stamina < stamCost) {
        setStatus(session, "Need ${stamCost.toInt()} Stamina for ${spec.name}!")
        return
    }

    p.stamina -= stamCost
    p.techniqueCooldown = spec.cooldownSec
    p.blocking = false
    p.bowDrawing = false
    p.bowDrawSec = 0.0

    // Ranged Weapon Techniques
    if (arch == ItemArchetype.BOW) {
        fireRangedShot(session, drawSec = 0.72, isVolley = true, isSiegeBolt = false, callbacks = callbacks)
        return
    }
    if (arch == ItemArchetype.CROSSBOW) {
        fireRangedShot(session, drawSec = 0.85, isVolley = false, isSiegeBolt = true, callbacks = callbacks)
        return
    }

    // Melee Weapon Techniques
    val buffs = getEffectiveBuffModifiers(p.activeBuffs, getDayPhaseInfo(session.timeOfDay).darkness > 0.35)
    val swordSkill = p.skills[SkillId.SWORDSMANSHIP] ?: 0.0
    val tacticsSkill = p.skills[SkillId.TACTICS] ?: 0.0
    val (minD, maxD) = getItemDamageRange(wep)
    val wepRoll = if (maxD > 0) minD + Random.nextInt(maxD - minD + 1) else 8
    val basePower = (wepRoll + swordSkill * 0.28 + tacticsSkill * 0.14) *
        getItemEffectiveMultiplier(wep) *
        buffs.dmgMult *
        stanceMods.dmgMult

    val (dirX, dirY) = resolveCombatAimVector(session, 5.5)
    val aimAngle = atan2(dirY, dirX)
    val activeEnemies = session.getActiveEnemies().filter { !it.dead && it.disposition != CreatureDisposition.FRIENDLY }

    p.actionKind = ActionKind.POWER
    tryDamageCrackedWallsInArc(session, p.x, p.y, 2.9, basePower * 1.45)
    p.attackTimer = 0.34
    p.actionDuration = 0.34
    p.attackCooldown = 0.45
    sfx.swing(0f)
    spawnFloatingText(session, p.x, p.y - 1.45, "${spec.name.uppercase()}!", spec.accentHex, 1.3)

    when (arch) {
        ItemArchetype.DAGGER -> {
            // Shadow Lunge: dash forward up to 2.4 tiles, pierce & bleed enemies along path
            val map = session.getActiveMap()
            val startX = p.x
            val startY = p.y
            var bestX = startX
            var bestY = startY
            for (step in 1..6) {
                val tx = startX + dirX * (step * 0.4)
                val ty = startY + dirY * (step * 0.4)
                if (isWalkableInMap(session, map, tx, ty, session.currentInterior)) {
                    bestX = tx; bestY = ty
                } else break
            }
            p.x = bestX; p.y = bestY
            p.invulnTimer = max(p.invulnTimer, 0.32)
            sfx.dodge(0f)
            spawnParticles(session, p.x, p.y, spec.accentHex, 14, 2.5)
            for (en in activeEnemies) {
                if (distancePointToSegment(en.x, en.y, startX, startY, bestX, bestY) <= 1.35) {
                    val dmg = computeMartialHitDamage(session, en, basePower * 1.45, isCrit = true, armorBreak = true)
                    damageEnemy(session, en, dmg, true, false, 0.0, callbacks)
                    applyCombatStatusToEnemy(session, en, CombatStatusKind.BLEED, 6.0, max(3.5, basePower * 0.18), "Shadow Lunge")
                    applyActiveBladeOilOnHit(session, en, basePower)
                }
            }
        }
        ItemArchetype.SPEAR -> {
            // Phalanx Skewer: 3.4-tile piercing line thrust + Sunder + Knockback
            val endX = p.x + dirX * 3.4
            val endY = p.y + dirY * 3.4
            spawnParticles(session, p.x + dirX * 1.7, p.y + dirY * 1.7, spec.accentHex, 14, 2.6)
            for (en in activeEnemies) {
                if (distancePointToSegment(en.x, en.y, p.x, p.y, endX, endY) <= 1.05) {
                    val dmg = computeMartialHitDamage(session, en, basePower * 1.55, isCrit = Random.nextDouble() < 0.35, armorBreak = true)
                    damageEnemy(session, en, dmg, true, true, 0.0, callbacks)
                    applyCombatStatusToEnemy(session, en, CombatStatusKind.SUNDER, 6.5, 0.0, "Phalanx Skewer")
                    applyActiveBladeOilOnHit(session, en, basePower)
                }
            }
        }
        ItemArchetype.WARHAMMER -> {
            // Earthshaker Slam: 2.5-tile AoE shockwave + Shatter shields + Sunder + Stagger
            sfx.anvilStrike(3)
            spawnParticles(session, p.x + dirX * 0.8, p.y + dirY * 0.8, spec.accentHex, 22, 3.6)
            for (en in activeEnemies) {
                if (hypot(en.x - p.x, en.y - p.y) <= 2.65) {
                    if (en.shieldGuardActive) {
                        en.shieldGuardActive = false
                        en.shieldGuardCooldown = 6.0
                        spawnFloatingText(session, en.x, en.y - 1.55, "SHIELD SHATTERED!", "#fde047", 1.35)
                    }
                    val dmg = computeMartialHitDamage(session, en, basePower * 1.72, isCrit = Random.nextDouble() < 0.25, armorBreak = true)
                    damageEnemy(session, en, dmg, true, true, 1.5, callbacks)
                    applyCombatStatusToEnemy(session, en, CombatStatusKind.SUNDER, 7.0, 0.0, "Earthshaker")
                    applyCombatStatusToEnemy(session, en, CombatStatusKind.STAGGER, 1.8, 0.0, "Earthshaker")
                    applyActiveBladeOilOnHit(session, en, basePower)
                }
            }
        }
        ItemArchetype.BATTLEAXE -> {
            // Rending Cleave: wide 140° arc + Bleed & Sunder
            spawnParticles(session, p.x + dirX * 1.2, p.y + dirY * 1.2, spec.accentHex, 16, 2.8)
            for (en in activeEnemies) {
                val d = hypot(en.x - p.x, en.y - p.y)
                if (d <= 2.5 && angleDiffAbs(atan2(en.y - p.y, en.x - p.x), aimAngle) <= 1.25) {
                    val dmg = computeMartialHitDamage(session, en, basePower * 1.62, isCrit = Random.nextDouble() < 0.3, armorBreak = true)
                    damageEnemy(session, en, dmg, true, true, 0.0, callbacks)
                    applyCombatStatusToEnemy(session, en, CombatStatusKind.BLEED, 6.0, max(4.0, basePower * 0.20), "Rending Cleave")
                    applyCombatStatusToEnemy(session, en, CombatStatusKind.SUNDER, 5.5, 0.0, "Rending Cleave")
                    applyActiveBladeOilOnHit(session, en, basePower)
                }
            }
        }
        ItemArchetype.GREATSWORD -> {
            // Executioner's Arc: wide 2.8-tile sweep + +35% execute bonus below 40% HP
            spawnParticles(session, p.x + dirX * 1.4, p.y + dirY * 1.4, spec.accentHex, 18, 3.1)
            for (en in activeEnemies) {
                val d = hypot(en.x - p.x, en.y - p.y)
                if (d <= 2.85 && angleDiffAbs(atan2(en.y - p.y, en.x - p.x), aimAngle) <= 1.35) {
                    val execMult = if (en.hp / max(1.0, en.maxHp) <= 0.40) 1.35 else 1.0
                    val dmg = computeMartialHitDamage(session, en, basePower * 1.75 * execMult, isCrit = execMult > 1.0 || Random.nextDouble() < 0.32, armorBreak = true)
                    damageEnemy(session, en, dmg, true, true, 0.0, callbacks)
                    applyCombatStatusToEnemy(session, en, CombatStatusKind.STAGGER, 1.35, 0.0, "Executioner's Arc")
                    applyActiveBladeOilOnHit(session, en, basePower)
                }
            }
        }
        else -> {
            // Twin Slash (Shortsword / Broadsword / Unarmed)
            spawnParticles(session, p.x + dirX * 1.1, p.y + dirY * 1.1, spec.accentHex, 14, 2.5)
            val targets = activeEnemies.filter {
                hypot(it.x - p.x, it.y - p.y) <= 2.35 && angleDiffAbs(atan2(it.y - p.y, it.x - p.x), aimAngle) <= 1.1
            }
            for (en in targets) {
                val hit1 = computeMartialHitDamage(session, en, basePower * 0.92, isCrit = false, armorBreak = false)
                val hit2 = computeMartialHitDamage(session, en, basePower * 1.08, isCrit = true, armorBreak = true)
                damageEnemy(session, en, hit1, false, false, 0.0, callbacks)
                if (!en.dead) {
                    damageEnemy(session, en, hit2, true, true, 0.0, callbacks)
                    applyCombatStatusToEnemy(session, en, CombatStatusKind.STAGGER, 1.1, 0.0, "Twin Slash")
                    applyActiveBladeOilOnHit(session, en, basePower)
                }
            }
        }
    }

    consumeWeaponDurability(session)
    gainSkill(session, SkillId.SWORDSMANSHIP, 0.32, null, callbacks)
    gainSkill(session, SkillId.TACTICS, 0.28, null, callbacks)
}

fun computeMartialHitDamage(
    session: GameWorldSession,
    en: Enemy,
    baseDamage: Double,
    isCrit: Boolean,
    armorBreak: Boolean,
): Double {
    val p = session.player
    var dmg = baseDamage

    // Blade Oil bonus (temporary) + Permanent Forge Quench bonus
    if (p.activeBladeOil != BladeOilKind.NONE && p.bladeOilRemainingSec > 0.0) {
        dmg += p.activeBladeOil.bonusDamage
        if (p.activeBladeOil == BladeOilKind.SILVER && isUndeadOrSpectral(en.kind)) {
            dmg *= p.activeBladeOil.undeadBonusMult
        }
    }
    val wepQuench = p.equipment[EquipSlot.WEAPON]?.quenchedElement
    if (wepQuench != null) {
        val bsMult = if ((p.skills[SkillId.BLACKSMITHING] ?: 0.0) >= 25.0) 1.25 else 1.0
        dmg += (if (wepQuench == "Fire" || wepQuench == "Silver") 5.0 else 4.0) * bsMult
        if (wepQuench == "Silver" && isUndeadOrSpectral(en.kind)) {
            dmg *= 1.35
        }
    }

    // Status amplifiers on target
    if (hasCombatStatus(en.statusEffects, CombatStatusKind.SUNDER)) dmg *= 1.25
    if (hasCombatStatus(en.statusEffects, CombatStatusKind.STAGGER)) dmg *= 1.25

    // Shield-Bearer frontal guard mitigation (broken by armorBreak / Warhammer / Fury / Techniques)
    if (en.shieldGuardActive) {
        if (armorBreak) {
            en.shieldGuardActive = false
            en.shieldGuardCooldown = 5.5
            spawnFloatingText(session, en.x, en.y - 1.5, "GUARD CRUSHED!", "#fde047", 1.2)
            sfx.parry(calcAudioPan(en.x, p.x))
        } else {
            dmg *= 0.45
            spawnFloatingText(session, en.x, en.y - 1.3, "GUARDED", "#93c5fd", 0.9)
            sfx.parry(calcAudioPan(en.x, p.x))
        }
    }

    if (isCrit) dmg *= 1.58
    return max(2.0, dmg)
}

fun applyActiveBladeOilOnHit(session: GameWorldSession, en: Enemy, baseRefDmg: Double) {
    val p = session.player
    if (en.dead) return
    if (p.activeBladeOil != BladeOilKind.NONE && p.bladeOilRemainingSec > 0.0) {
        when (p.activeBladeOil) {
            BladeOilKind.FIRE -> {
                spawnParticles(session, en.x, en.y, "#fb923c", 7, 2.0)
                if (Random.nextDouble() < 0.35) {
                    applyCombatStatusToEnemy(session, en, CombatStatusKind.BURN, 4.0, max(3.0, baseRefDmg * 0.14), "Ember Oil")
                }
            }
            BladeOilKind.FROST -> {
                en.slowTimer = max(en.slowTimer, 2.6)
                spawnParticles(session, en.x, en.y, "#38bdf8", 7, 1.9)
                if (Random.nextDouble() < 0.42) {
                    applyCombatStatusToEnemy(session, en, CombatStatusKind.SUNDER, 5.5, 0.0, "Rime Oil")
                }
            }
            BladeOilKind.VENOM -> {
                spawnParticles(session, en.x, en.y, "#4ade80", 7, 1.9)
                applyCombatStatusToEnemy(session, en, CombatStatusKind.POISON, 6.0, max(3.2, baseRefDmg * 0.15), "Viper Oil")
            }
            BladeOilKind.SILVER -> {
                spawnParticles(session, en.x, en.y, "#e2e8f0", 8, 2.1)
                if (isUndeadOrSpectral(en.kind) && Random.nextDouble() < 0.45) {
                    applyCombatStatusToEnemy(session, en, CombatStatusKind.SUNDER, 6.0, 0.0, "Silver Oil")
                }
            }
            BladeOilKind.NONE -> {}
        }
    }
    when (p.equipment[EquipSlot.WEAPON]?.quenchedElement) {
        "Fire" -> if (Random.nextDouble() < 0.24) {
            spawnParticles(session, en.x, en.y, "#fb923c", 5, 1.8)
            applyCombatStatusToEnemy(session, en, CombatStatusKind.BURN, 3.5, max(2.8, baseRefDmg * 0.12), "Fire Quench")
        }
        "Frost" -> if (Random.nextDouble() < 0.28) {
            en.slowTimer = max(en.slowTimer, 2.2)
            applyCombatStatusToEnemy(session, en, CombatStatusKind.SUNDER, 4.5, 0.0, "Frost Quench")
        }
        "Venom" -> if (Random.nextDouble() < 0.30) {
            applyCombatStatusToEnemy(session, en, CombatStatusKind.POISON, 5.0, max(2.8, baseRefDmg * 0.12), "Venom Quench")
        }
        "Silver" -> if (isUndeadOrSpectral(en.kind) && Random.nextDouble() < 0.35) {
            applyCombatStatusToEnemy(session, en, CombatStatusKind.SUNDER, 5.0, 0.0, "Silver Quench")
        }
    }
}

fun resolveCombatAimVector(session: GameWorldSession, maxRange: Double): Pair<Double, Double> {
    val p = session.player
    val locked = session.lockedEnemyId?.let { id -> session.getActiveEnemies().firstOrNull { it.id == id && !it.dead } }
    val target = locked ?: session.getActiveEnemies()
        .filter { !it.dead && it.disposition != CreatureDisposition.FRIENDLY && hypot(it.x - p.x, it.y - p.y) <= maxRange }
        .minByOrNull { hypot(it.x - p.x, it.y - p.y) }
    if (target != null) {
        val dx = target.x - p.x
        val dy = target.y - p.y
        val len = hypot(dx, dy)
        if (len > 0.05) {
            p.facing = computeFacingToward(p.x, p.y, target.x, target.y)
            return (dx / len) to (dy / len)
        }
    }
    return directionToUnitVector(p.facing)
}

fun tickMartialCombatTimersAndStatuses(
    session: GameWorldSession,
    dt: Double,
    buffs: EffectiveBuffModifiers,
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player
    if (p.techniqueCooldown > 0.0) p.techniqueCooldown = max(0.0, p.techniqueCooldown - dt)
    if (p.parryWindowSec > 0.0) p.parryWindowSec = max(0.0, p.parryWindowSec - dt)
    if (p.riposteReadySec > 0.0) p.riposteReadySec = max(0.0, p.riposteReadySec - dt)
    if (p.crossbowReloadSec > 0.0) p.crossbowReloadSec = max(0.0, p.crossbowReloadSec - dt)

    if (p.bowDrawing) {
        if (p.isDead || p.equipment[EquipSlot.WEAPON]?.visuals?.archetype != ItemArchetype.BOW) {
            p.bowDrawing = false
            p.bowDrawSec = 0.0
        } else {
            p.bowDrawSec = min(1.5, p.bowDrawSec + dt)
        }
    }

    if (p.bladeOilRemainingSec > 0.0) {
        p.bladeOilRemainingSec = max(0.0, p.bladeOilRemainingSec - dt)
        if (p.bladeOilRemainingSec <= 0.0 && p.activeBladeOil != BladeOilKind.NONE) {
            val expired = p.activeBladeOil.label
            p.activeBladeOil = BladeOilKind.NONE
            setStatus(session, "$expired has worn off your weapon.")
        }
    }

    // Tick player status effects (snapshot to avoid ConcurrentModificationException on evacuation/clear)
    if (p.statusEffects.isNotEmpty() && !p.isDead) {
        val startZone = session.currentZone
        val startInterior = session.currentInterior
        val expiredPlayerStatuses = mutableListOf<CombatStatusEffect>()
        for (st in p.statusEffects.toList()) {
            if (p.isDead || p.statusEffects.isEmpty() || session.currentZone != startZone || session.currentInterior != startInterior) {
                break
            }
            st.remainingSec -= dt
            if (st.dps > 0.0) {
                st.tickAccumulator += dt
                if (st.tickAccumulator >= 1.0) {
                    st.tickAccumulator -= 1.0
                    val dot = max(1.0, st.dps)
                    p.hp = max(0.0, p.hp - dot)
                    spawnFloatingText(session, p.x, p.y - 1.1, "-${dot.roundToInt()} ${st.kind.shortTag}", st.kind.colorHex, 0.85)
                    if (p.hp <= 0.0) {
                        triggerPlayerDeath(session, st.sourceName.ifBlank { st.kind.label }, callbacks)
                        break
                    }
                }
            }
            if (st.remainingSec <= 0.0) expiredPlayerStatuses += st
        }
        if (expiredPlayerStatuses.isNotEmpty() && p.statusEffects.isNotEmpty()) {
            p.statusEffects.removeAll(expiredPlayerStatuses)
        }
    } else if (p.isDead) {
        p.statusEffects.clear()
    }

    // Tick enemy status effects (snapshot to stay safe if boss death/evacuation mutates lists)
    val statusStartZone = session.currentZone
    val statusStartInterior = session.currentInterior
    for (en in session.getActiveEnemies().toList()) {
        if (session.currentZone != statusStartZone || session.currentInterior != statusStartInterior) break
        if (en.dead) {
            if (en.statusEffects.isNotEmpty()) en.statusEffects.clear()
            continue
        }
        if (en.shieldGuardCooldown > 0.0) en.shieldGuardCooldown = max(0.0, en.shieldGuardCooldown - dt)
        if (en.specialCooldown > 0.0) en.specialCooldown = max(0.0, en.specialCooldown - dt)
        if (en.statusEffects.isNotEmpty()) {
            val expiredEnemyStatuses = mutableListOf<CombatStatusEffect>()
            for (st in en.statusEffects.toList()) {
                if (en.dead || en.statusEffects.isEmpty()) break
                st.remainingSec -= dt
                if (st.dps > 0.0) {
                    st.tickAccumulator += dt
                    if (st.tickAccumulator >= 1.0) {
                        st.tickAccumulator -= 1.0
                        val dot = max(1.0, st.dps)
                        en.hp -= dot
                        en.hitFlash = 0.12
                        spawnFloatingText(session, en.x, en.y - 1.0, "-${dot.roundToInt()} ${st.kind.shortTag}", st.kind.colorHex, 0.75)
                        if (en.hp <= 0.0) {
                            handleEnemyDeath(session, en, callbacks)
                            break
                        }
                    }
                }
                if (st.remainingSec <= 0.0) expiredEnemyStatuses += st
            }
            if (expiredEnemyStatuses.isNotEmpty() && en.statusEffects.isNotEmpty()) {
                en.statusEffects.removeAll(expiredEnemyStatuses)
            }
        }
    }
}

fun tickGroundTelegraphs(
    session: GameWorldSession,
    dt: Double,
    buffs: EffectiveBuffModifiers,
    callbacks: SimulationCallbacks? = null,
) {
    if (session.groundTelegraphs.isEmpty()) return
    val p = session.player
    val startZone = session.currentZone
    val startInterior = session.currentInterior
    val snapshot = session.groundTelegraphs.toList()
    val toRemoveIds = HashSet<String>()

    for (tg in snapshot) {
        if (session.groundTelegraphs.isEmpty() || session.currentZone != startZone || session.currentInterior != startInterior) {
            break
        }
        if (tg.resolved || tg.zoneId != session.currentZone || tg.interiorId != session.currentInterior) {
            toRemoveIds += tg.id
            continue
        }
        tg.elapsed += dt
        if (tg.elapsed >= tg.duration) {
            tg.resolved = true
            toRemoveIds += tg.id
            // Resolve impact visuals
            spawnParticles(session, tg.targetX, tg.targetY, tg.colorHex, 16, 3.2)
            sfx.hit(true, calcAudioPan(tg.targetX, p.x))

            // Check if player is inside the telegraph zone
            if (!p.isDead && isPointInTelegraph(p.x, p.y, tg)) {
                val sourceEn = session.getActiveEnemies().firstOrNull { it.id == tg.sourceEnemyId && !it.dead }
                if (p.parryWindowSec > 0.0 && !tg.isElemental) {
                    triggerPerfectParry(session, sourceEn, tg.sourceName, callbacks)
                } else if (p.invulnTimer <= 0.0 && p.dodgeTimer <= 0.0) {
                    applyDamageToPlayer(session, tg.damage, tg.sourceName, tg.isElemental, buffs, callbacks, attackerEnemy = sourceEn)
                    val stillInSameArena = session.currentZone == startZone && session.currentInterior == startInterior
                    if (stillInSameArena && tg.statusKind != null && tg.statusDuration > 0.0 && !p.isDead) {
                        val dot = when (tg.statusKind) {
                            CombatStatusKind.BLEED, CombatStatusKind.POISON, CombatStatusKind.BURN -> max(2.5, tg.damage * 0.14)
                            else -> 0.0
                        }
                        applyCombatStatusToPlayer(session, tg.statusKind, tg.statusDuration, dot, tg.sourceName)
                    }
                } else {
                    spawnFloatingText(session, p.x, p.y - 1.25, "EVADED!", "#bae6fd", 0.9)
                }
            }
        }
    }
    if (toRemoveIds.isNotEmpty() && session.groundTelegraphs.isNotEmpty()) {
        session.groundTelegraphs.removeAll { it.id in toRemoveIds }
    }
}

private fun isPointInTelegraph(px: Double, py: Double, tg: GroundTelegraph): Boolean = when (tg.shape) {
    TelegraphShape.CIRCLE -> hypot(px - tg.targetX, py - tg.targetY) <= tg.radius + 0.35
    TelegraphShape.CONE -> {
        val d = hypot(px - tg.x, py - tg.y)
        if (d > tg.radius + 0.35) false
        else angleDiffAbs(atan2(py - tg.y, px - tg.x), tg.angle) <= (tg.arcWidth * 0.5 + 0.12)
    }
    TelegraphShape.LINE -> distancePointToSegment(px, py, tg.x, tg.y, tg.targetX, tg.targetY) <= tg.radius + 0.35
}

fun stepEnemyArchetypeAndBossAi(
    session: GameWorldSession,
    en: Enemy,
    dist: Double,
    effSpeed: Double,
    slowMult: Double,
    dt: Double,
    buffs: EffectiveBuffModifiers,
    currentMap: WorldMap,
    zone: ZoneData,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val p = session.player
    // Staggered enemies cannot move or wind up attacks
    if (hasCombatStatus(en.statusEffects, CombatStatusKind.STAGGER)) {
        return true
    }

    val archetype = getEnemyCombatArchetype(en)

    // Multi-Phase Boss transitions for Elites & Bosses (including Malakor)
    if (archetype == EnemyCombatArchetype.BOSS) {
        val hpRatio = en.hp / max(1.0, en.maxHp)
        if (en.bossPhase == 1 && hpRatio <= 0.62) {
            en.bossPhase = 2
            en.specialCooldown = 1.4
            sfx.creatureSound(en.kind, CreatureAudioEvent.AGGRO, calcAudioPan(en.x, p.x))
            spawnParticles(session, en.x, en.y, "#f59e0b", 24, 3.8)
            spawnFloatingText(session, en.x, en.y - 1.6, "PHASE II — ENRAGED!", "#fbbf24", 2.0)
            setStatus(session, "${en.name} enters Phase II! Watch for ground telegraphs!")
            // Phase transition quake ring
            session.groundTelegraphs += GroundTelegraph(
                id = "tg_p2_${System.nanoTime()}",
                x = en.x, y = en.y, targetX = en.x, targetY = en.y,
                radius = 3.2, shape = TelegraphShape.CIRCLE,
                duration = 1.05, colorHex = "#f59e0b",
                damage = en.damage * 1.35,
                statusKind = CombatStatusKind.STAGGER, statusDuration = 1.2,
                sourceEnemyId = en.id, sourceName = en.name,
                isElemental = en.kind == EnemyKind.LICH_LORD || en.kind == EnemyKind.ASH_WYVERN,
                zoneId = session.currentZone, interiorId = session.currentInterior,
            )
            // Malakor summons skeletal vanguard in Phase II
            if (en.kind == EnemyKind.LICH_LORD && session.getActiveEnemies().count { !it.dead && it.kind == EnemyKind.SKELETON } < 2) {
                spawnBossMinionSkeleton(session, en.x + 2.2, en.y + 1.2, zone)
            }
        } else if (en.bossPhase == 2 && hpRatio <= 0.30) {
            en.bossPhase = 3
            en.specialCooldown = 1.1
            sfx.creatureSound(en.kind, CreatureAudioEvent.AGGRO, calcAudioPan(en.x, p.x))
            spawnParticles(session, en.x, en.y, "#ef4444", 28, 4.2)
            spawnFloatingText(session, en.x, en.y - 1.6, "PHASE III — DESPERATE FURY!", "#ef4444", 2.2)
            setStatus(session, "${en.name} unleashes Phase III fury!")
            session.groundTelegraphs += GroundTelegraph(
                id = "tg_p3_${System.nanoTime()}",
                x = en.x, y = en.y, targetX = p.x, targetY = p.y,
                radius = 2.6, shape = TelegraphShape.CIRCLE,
                duration = 0.95, colorHex = "#ef4444",
                damage = en.damage * 1.55,
                statusKind = CombatStatusKind.SUNDER, statusDuration = 6.0,
                sourceEnemyId = en.id, sourceName = en.name,
                isElemental = true,
                zoneId = session.currentZone, interiorId = session.currentInterior,
            )
            if (en.kind == EnemyKind.LICH_LORD && session.getActiveEnemies().count { !it.dead && it.kind == EnemyKind.SKELETON } < 3) {
                spawnBossMinionSkeleton(session, en.x - 2.0, en.y + 1.5, zone)
            }
        }

        // Boss telegraphed heavy specials
        if (en.specialCooldown <= 0.0 && dist <= 7.8) {
            val baseCadence = when (en.bossPhase) {
                3 -> 3.6
                2 -> 4.6
                else -> 5.8
            }
            val mythicCadenceMult = if (en.mythicTier > 0) (1.0 - en.mythicTier * 0.09).coerceAtLeast(0.70) else 1.0
            en.specialCooldown = baseCadence * mythicCadenceMult
            en.attackCooldown = max(en.attackCooldown, if (en.mythicTier > 0) 0.95 else 1.1)
            val ang = atan2(p.y - en.y, p.x - en.x)
            val roll = Random.nextInt(3)
            when (roll) {
                0 -> {
                    // Ground slam / arcane Nova circle on player's position
                    session.groundTelegraphs += GroundTelegraph(
                        id = "tg_bc_${System.nanoTime()}",
                        x = en.x, y = en.y, targetX = p.x, targetY = p.y,
                        radius = if (en.bossPhase >= 3) 2.5 else 2.1,
                        shape = TelegraphShape.CIRCLE,
                        duration = if (en.bossPhase >= 3) 0.88 else 1.05,
                        colorHex = if (en.kind == EnemyKind.LICH_LORD) "#c084fc" else "#ef4444",
                        damage = en.damage * (1.28 + en.bossPhase * 0.14),
                        statusKind = if (en.kind == EnemyKind.LICH_LORD) CombatStatusKind.SUNDER else CombatStatusKind.BLEED,
                        statusDuration = 5.0,
                        sourceEnemyId = en.id, sourceName = en.name,
                        isElemental = en.kind in setOf(EnemyKind.LICH_LORD, EnemyKind.ASH_WYVERN, EnemyKind.TIDE_DRAKE, EnemyKind.EMBER_SALAMANDER),
                        zoneId = session.currentZone, interiorId = session.currentInterior,
                    )
                }
                1 -> {
                    // Sweeping Cone Cleave
                    session.groundTelegraphs += GroundTelegraph(
                        id = "tg_bcone_${System.nanoTime()}",
                        x = en.x, y = en.y, targetX = en.x + cos(ang) * 3.4, targetY = en.y + sin(ang) * 3.4,
                        radius = 3.5, angle = ang, arcWidth = 1.35,
                        shape = TelegraphShape.CONE,
                        duration = if (en.bossPhase >= 3) 0.85 else 1.0,
                        colorHex = "#fb923c",
                        damage = en.damage * (1.35 + en.bossPhase * 0.12),
                        statusKind = CombatStatusKind.SUNDER, statusDuration = 5.5,
                        sourceEnemyId = en.id, sourceName = en.name,
                        isElemental = false,
                        zoneId = session.currentZone, interiorId = session.currentInterior,
                    )
                }
                else -> {
                    // Charging Line Lance
                    val reach = 5.2
                    session.groundTelegraphs += GroundTelegraph(
                        id = "tg_bline_${System.nanoTime()}",
                        x = en.x, y = en.y,
                        targetX = en.x + cos(ang) * reach,
                        targetY = en.y + sin(ang) * reach,
                        radius = 0.85, angle = ang,
                        shape = TelegraphShape.LINE,
                        duration = if (en.bossPhase >= 3) 0.82 else 0.98,
                        colorHex = if (en.kind == EnemyKind.LICH_LORD) "#a855f7" else "#f87171",
                        damage = en.damage * (1.30 + en.bossPhase * 0.15),
                        statusKind = CombatStatusKind.BLEED, statusDuration = 5.0,
                        sourceEnemyId = en.id, sourceName = en.name,
                        isElemental = en.kind == EnemyKind.LICH_LORD,
                        zoneId = session.currentZone, interiorId = session.currentInterior,
                    )
                }
            }
            spawnFloatingText(session, en.x, en.y - 1.35, "HEAVY STRIKE!", "#fb923c", 0.95)
        }
        return false
    }

    // Shield-Bearer AI: periodically raises shield guard for 3.2s
    if (archetype == EnemyCombatArchetype.SHIELD_BEARER) {
        if (!en.shieldGuardActive && en.shieldGuardCooldown <= 0.0 && dist <= 4.5) {
            en.shieldGuardActive = true
            en.shieldGuardCooldown = 8.5
            spawnFloatingText(session, en.x, en.y - 1.3, "SHIELD UP", "#93c5fd", 0.95)
        } else if (en.shieldGuardActive && en.shieldGuardCooldown <= 5.2) {
            en.shieldGuardActive = false
        }
        if (en.specialCooldown <= 0.0 && dist <= 2.6) {
            en.specialCooldown = 6.2
            val ang = atan2(p.y - en.y, p.x - en.x)
            session.groundTelegraphs += GroundTelegraph(
                id = "tg_sb_${System.nanoTime()}",
                x = en.x, y = en.y, targetX = en.x + cos(ang) * 2.5, targetY = en.y + sin(ang) * 2.5,
                radius = 2.6, angle = ang, arcWidth = 1.2,
                shape = TelegraphShape.CONE, duration = 0.95,
                colorHex = "#f59e0b", damage = en.damage * 1.3,
                statusKind = CombatStatusKind.STAGGER, statusDuration = 1.0,
                sourceEnemyId = en.id, sourceName = en.name,
                isElemental = false, zoneId = session.currentZone, interiorId = session.currentInterior,
            )
        }
        return false
    }

    // Flanker AI: strafes sideways around player when closing in & telegraphs a line pounce
    if (archetype == EnemyCombatArchetype.FLANKER) {
        if (en.specialCooldown <= 0.0 && dist in 2.1..4.6) {
            en.specialCooldown = 5.4
            en.flankDir = if (Random.nextBoolean()) 1.0 else -1.0
            val ang = atan2(p.y - en.y, p.x - en.x)
            session.groundTelegraphs += GroundTelegraph(
                id = "tg_fl_${System.nanoTime()}",
                x = en.x, y = en.y, targetX = en.x + cos(ang) * 4.0, targetY = en.y + sin(ang) * 4.0,
                radius = 0.72, angle = ang,
                shape = TelegraphShape.LINE, duration = 0.85,
                colorHex = "#ef4444", damage = en.damage * 1.28,
                statusKind = CombatStatusKind.BLEED, statusDuration = 5.0,
                sourceEnemyId = en.id, sourceName = en.name,
                isElemental = false, zoneId = session.currentZone, interiorId = session.currentInterior,
            )
        }
        if (dist in (en.attackRange + 0.1)..3.8) {
            val toX = (p.x - en.x) / max(0.1, dist)
            val toY = (p.y - en.y) / max(0.1, dist)
            val perpX = -toY * en.flankDir
            val perpY = toX * en.flankDir
            val mixX = toX * 0.65 + perpX * 0.75
            val mixY = toY * 0.65 + perpY * 0.75
            val mLen = max(0.1, hypot(mixX, mixY))
            val nx = en.x + (mixX / mLen) * effSpeed * dt
            val ny = en.y + (mixY / mLen) * effSpeed * dt
            if (isWalkableForEnemy(session, currentMap, nx, ny, zone, session.currentInterior)) {
                en.x = nx; en.y = ny
                en.facing = computeFacingToward(en.x, en.y, p.x, p.y)
                en.walkCycle += dt * effSpeed * 2.1
                return true
            }
        }
        return false
    }

    // Ranged Caster / Archer AI: kites backward if player rushes too close, drops AoE zone
    if (archetype == EnemyCombatArchetype.RANGED_CASTER) {
        if (en.specialCooldown <= 0.0 && dist <= 7.2) {
            en.specialCooldown = 5.8
            session.groundTelegraphs += GroundTelegraph(
                id = "tg_rc_${System.nanoTime()}",
                x = en.x, y = en.y, targetX = p.x, targetY = p.y,
                radius = 1.75, shape = TelegraphShape.CIRCLE, duration = 1.05,
                colorHex = if (en.kind == EnemyKind.THORN_SPRITE) "#4ade80" else "#fb923c",
                damage = en.damage * 1.25,
                statusKind = if (en.kind == EnemyKind.THORN_SPRITE) CombatStatusKind.POISON else null,
                statusDuration = 5.0,
                sourceEnemyId = en.id, sourceName = en.name,
                isElemental = en.kind != EnemyKind.BANDIT_ARCHER,
                zoneId = session.currentZone, interiorId = session.currentInterior,
            )
        }
        if (dist < 2.6 && en.attackCooldown > 0.35) {
            val awayX = (en.x - p.x) / max(0.1, dist)
            val awayY = (en.y - p.y) / max(0.1, dist)
            val nx = en.x + awayX * effSpeed * 0.85 * dt
            val ny = en.y + awayY * effSpeed * 0.85 * dt
            if (isWalkableForEnemy(session, currentMap, nx, ny, zone, session.currentInterior)) {
                en.x = nx; en.y = ny
                en.facing = computeFacingToward(en.x, en.y, p.x, p.y)
                en.walkCycle += dt * effSpeed * 1.8
                return true
            }
        }
        return false
    }

    // Bruiser heavy telegraph occasionally
    if (en.specialCooldown <= 0.0 && dist <= 2.4 && (en.kind == EnemyKind.GOLEM || en.kind == EnemyKind.IRONBACK_BEAR || en.kind == EnemyKind.BOAR || en.kind == EnemyKind.BANDIT)) {
        en.specialCooldown = 6.5
        val ang = atan2(p.y - en.y, p.x - en.x)
        session.groundTelegraphs += GroundTelegraph(
            id = "tg_br_${System.nanoTime()}",
            x = en.x, y = en.y, targetX = en.x + cos(ang) * 2.4, targetY = en.y + sin(ang) * 2.4,
            radius = 2.4, angle = ang, arcWidth = 1.15,
            shape = TelegraphShape.CONE, duration = 0.98,
            colorHex = "#ef4444", damage = en.damage * 1.35,
            statusKind = CombatStatusKind.SUNDER, statusDuration = 5.0,
            sourceEnemyId = en.id, sourceName = en.name,
            isElemental = false, zoneId = session.currentZone, interiorId = session.currentInterior,
        )
    }
    return false
}

private fun spawnBossMinionSkeleton(session: GameWorldSession, sx: Double, sy: Double, zone: ZoneData) {
    val def = requireNotNull(WorldRegistry.enemy("enemy_ruins_risen_guard_summon"))
    val minion = Enemy(
        id = "boss_skel_${System.nanoTime()}",
        kind = def.enemyKind,
        name = def.name,
        disposition = def.baseStats.disposition,
        x = sx, y = sy, homeX = sx, homeY = sy,
        hp = def.baseStats.hp, maxHp = def.baseStats.hp, damage = def.baseStats.damage, speed = def.baseStats.speed,
        aggroRange = def.baseStats.aggroRange, attackRange = def.baseStats.attackRange, attackCooldown = def.baseStats.attackCooldown,
        lootTable = def.lootDropIds, goldDrop = def.xpOrCurrencyRewards.goldDrop,
        zoneId = session.currentZone, interiorId = session.currentInterior,
        aiState = AiState.CHASE, provoked = true,
    )
    zone.enemies.add(minion)
    session.rebuildPartition(session.currentZone)
    spawnParticles(session, sx, sy, "#c084fc", 12, 2.5)
    spawnFloatingText(session, sx, sy - 1.1, "RISEN GUARD!", "#c084fc", 1.3)
}

fun findActiveEngagedBoss(session: GameWorldSession): Enemy? {
    val p = session.player
    return session.getActiveEnemies()
        .filter { !it.dead && (it.isBoss || it.isElite || it.kind == EnemyKind.LICH_LORD) }
        .filter {
            val d = hypot(it.x - p.x, it.y - p.y)
            d <= 14.5 && (it.aiState == AiState.CHASE || it.provoked || it.hp < it.maxHp || d <= 10.5)
        }
        .minByOrNull { hypot(it.x - p.x, it.y - p.y) }
}

private fun angleDiffAbs(a: Double, b: Double): Double {
    var diff = (a - b) % (2.0 * PI)
    if (diff > PI) diff -= 2.0 * PI
    if (diff < -PI) diff += 2.0 * PI
    return abs(diff)
}

private fun distancePointToSegment(px: Double, py: Double, ax: Double, ay: Double, bx: Double, by: Double): Double {
    val dx = bx - ax
    val dy = by - ay
    val lenSq = dx * dx + dy * dy
    if (lenSq <= 1e-6) return hypot(px - ax, py - ay)
    val t = (((px - ax) * dx + (py - ay) * dy) / lenSq).coerceIn(0.0, 1.0)
    val cx = ax + t * dx
    val cy = ay + t * dy
    return hypot(px - cx, py - cy)
}
