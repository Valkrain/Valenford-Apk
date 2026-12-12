package com.example.game.engine

import com.example.game.audio.sfx
import com.example.game.data.EffectiveBuffModifiers
import com.example.game.data.createItemFromTemplate
import com.example.game.model.*
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

enum class TrapPhase { IDLE, TELEGRAPH, ACTIVE }

data class DungeonDelveHudInfo(
    val dungeonName: String,
    val sealsActivated: Int,
    val sealsTotal: Int,
    val secretsFound: Int,
    val secretsTotal: Int,
    val bossVaultOpen: Boolean,
    val sanctumOpen: Boolean,
)

/**
 * Deterministic trap timing cycle shared by simulation and 2.5D canvas renderer.
 * - 0.00 .. 0.52 : IDLE (safe)
 * - 0.52 .. 0.74 : TELEGRAPH (amber/emerald glint warning before firing)
 * - 0.74 .. 1.00 : ACTIVE (lethal hazard — Dodge-Roll i-frames evade cleanly)
 */
fun getTrapPhase(node: WorldNode, worldTimeSec: Double): TrapPhase {
    val cycle = max(1.2, node.trapCycleSec)
    val raw = ((worldTimeSec + node.trapOffsetSec) % cycle + cycle) % cycle
    val frac = raw / cycle
    return when {
        frac < 0.52 -> TrapPhase.IDLE
        frac < 0.74 -> TrapPhase.TELEGRAPH
        else -> TrapPhase.ACTIVE
    }
}

/**
 * Applies persisted mechanism unlocks (levers, pressure plates, vault/sanctum gates, cracked walls)
 * across all loaded zones and rebuilds interior collision grids.
 */
fun applyPersistedDungeonStates(session: GameWorldSession) {
    if (session.world.isEmpty()) return
    val unlocked = session.player.unlockedMechanisms.toSet()
    if (unlocked.isEmpty()) return

    val touchedZones = mutableSetOf<BiomeId>()
    for ((zoneId, zone) in session.world) {
        var changed = false
        for (n in zone.nodes) {
            if (n.id in unlocked) {
                when (n.kind) {
                    NodeKind.DUNGEON_LEVER, NodeKind.PRESSURE_PLATE -> {
                        n.triggered = true
                        n.unlocked = true
                        changed = true
                    }
                    NodeKind.DUNGEON_GATE -> {
                        n.triggered = true
                        n.unlocked = true
                        n.blocksMovement = false
                        changed = true
                    }
                    NodeKind.CRACKED_WALL -> {
                        n.triggered = true
                        n.unlocked = true
                        n.blocksMovement = false
                        n.hp = 0.0
                        changed = true
                    }
                    else -> Unit
                }
            }
        }
        // Also ensure any trigger-gated portcullis opens if all triggers in its group were already saved
        val gates = zone.nodes.filter { it.kind == NodeKind.DUNGEON_GATE && it.mechanismGroupId != null && !it.unlocked }
        for (gate in gates) {
            val gid = gate.mechanismGroupId ?: continue
            val triggers = zone.nodes.filter {
                it.interiorId == gate.interiorId &&
                    it.mechanismGroupId == gid &&
                    (it.kind == NodeKind.DUNGEON_LEVER || it.kind == NodeKind.PRESSURE_PLATE)
            }
            if (triggers.isNotEmpty() && triggers.all { it.triggered }) {
                gate.triggered = true
                gate.unlocked = true
                gate.blocksMovement = false
                if (gate.id !in session.player.unlockedMechanisms) {
                    session.player.unlockedMechanisms += gate.id
                }
                changed = true
            }
        }
        if (changed) touchedZones += zoneId
    }
    for (zoneId in touchedZones) {
        session.rebuildBlockedNodeGridsForZone(zoneId)
    }
}

/**
 * Per-frame dungeon tick:
 * - Detects player stepping onto untriggered PRESSURE_PLATE switches
 * - Evaluates active timed floor traps (TRAP_SPIKE, TRAP_DART, TRAP_FLAME) with Dodge Roll i-frame synergy
 */
fun tickDungeonMechanismsAndTraps(
    session: GameWorldSession,
    dt: Double,
    buffs: EffectiveBuffModifiers,
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player
    if (session.currentInterior == null || p.isDead) return

    val activeNodes = session.getActiveNodes()
    if (activeNodes.isEmpty()) return

    for (node in activeNodes) {
        when (node.kind) {
            NodeKind.PRESSURE_PLATE -> {
                if (!node.triggered && hypot(p.x - node.x, p.y - node.y) <= 0.85) {
                    triggerMechanismNode(session, node)
                }
            }
            NodeKind.TRAP_SPIKE, NodeKind.TRAP_DART, NodeKind.TRAP_FLAME -> {
                if (node.trapCooldownSec > 0.0) {
                    node.trapCooldownSec = max(0.0, node.trapCooldownSec - dt)
                }
                if (node.trapCooldownSec <= 0.0 && getTrapPhase(node, session.worldTimeSec) == TrapPhase.ACTIVE) {
                    if (hypot(p.x - node.x, p.y - node.y) <= 0.82) {
                        if (p.dodgeTimer > 0.0 || p.invulnTimer > 0.0) {
                            node.trapCooldownSec = 0.78
                            spawnFloatingText(session, p.x, p.y - 1.25, "EVADED!", "#38bdf8", 0.95)
                            spawnParticles(session, node.x, node.y, "#38bdf8", 6, 1.9)
                            gainSkill(session, SkillId.ATHLETICS, 0.25, null, callbacks)
                        } else {
                            node.trapCooldownSec = 0.95
                            val isElemental = node.kind == NodeKind.TRAP_FLAME
                            applyDamageToPlayer(session, node.trapDamage, node.name, isElemental, buffs, callbacks)
                            if (!p.isDead) {
                                when (node.kind) {
                                    NodeKind.TRAP_SPIKE -> {
                                        applyCombatStatusToPlayer(session, CombatStatusKind.BLEED, 3.5, 2.5, "Floor Spikes")
                                        spawnParticles(session, node.x, node.y, "#ef4444", 10, 2.3)
                                    }
                                    NodeKind.TRAP_DART -> {
                                        applyCombatStatusToPlayer(session, CombatStatusKind.POISON, 4.5, 2.5, "Venom Dart")
                                        spawnParticles(session, node.x, node.y, "#22c55e", 10, 2.3)
                                    }
                                    NodeKind.TRAP_FLAME -> {
                                        applyCombatStatusToPlayer(session, CombatStatusKind.SUNDER, 4.0, 0.0, "Flame Grate")
                                        spawnParticles(session, node.x, node.y, "#fb923c", 12, 2.5)
                                    }
                                    else -> Unit
                                }
                            }
                        }
                    }
                }
            }
            else -> Unit
        }
    }
}

fun triggerMechanismNode(session: GameWorldSession, node: WorldNode) {
    if (node.triggered) return
    node.triggered = true
    node.unlocked = true
    if (node.id !in session.player.unlockedMechanisms) {
        session.player.unlockedMechanisms += node.id
    }
    sfx.lockpick(true)
    val label = if (node.kind == NodeKind.PRESSURE_PLATE) "Rune Plate Activated!" else "Lever Pulled!"
    val color = if (node.kind == NodeKind.PRESSURE_PLATE) "#38bdf8" else "#fbbf24"
    spawnParticles(session, node.x, node.y, color, 12, 2.4)
    spawnFloatingText(session, node.x, node.y - 1.15, label, color, 1.4)
    evaluateMechanismGroup(session, node.mechanismGroupId)
}

fun evaluateMechanismGroup(session: GameWorldSession, groupId: String?) {
    if (groupId == null) return
    val activeNodes = session.getActiveNodes()
    val triggers = activeNodes.filter {
        it.mechanismGroupId == groupId &&
            (it.kind == NodeKind.DUNGEON_LEVER || it.kind == NodeKind.PRESSURE_PLATE)
    }
    if (triggers.isEmpty()) return
    val done = triggers.count { it.triggered }
    val total = triggers.size

    if (done >= total) {
        var openedAny = false
        for (gate in activeNodes) {
            if (gate.kind == NodeKind.DUNGEON_GATE && gate.mechanismGroupId == groupId && !gate.unlocked) {
                gate.triggered = true
                gate.unlocked = true
                gate.blocksMovement = false
                if (gate.id !in session.player.unlockedMechanisms) {
                    session.player.unlockedMechanisms += gate.id
                }
                spawnParticles(session, gate.x, gate.y, "#fde047", 18, 3.0)
                spawnFloatingText(session, gate.x, gate.y - 1.35, "VAULT GATE UNSEALED!", "#fde047", 2.0)
                openedAny = true
            }
        }
        if (openedAny) {
            session.rebuildBlockedNodeGridsForZone(session.currentZone)
            sfx.landmark()
            setStatus(session, "All dungeon seals ($done/$total) triggered! The northern Boss Vault Portcullis grinds open!")
        }
    } else {
        setStatus(session, "Dungeon Seal Activated ($done/$total) — locate the remaining wing trigger to open the Boss Vault!")
    }
}

fun damageCrackedWall(session: GameWorldSession, node: WorldNode, damage: Double): Boolean {
    if (node.kind != NodeKind.CRACKED_WALL || node.unlocked) return false
    node.hp = max(0.0, node.hp - max(8.0, damage))
    sfx.mine(calcAudioPan(node.x, session.player.x))
    spawnParticles(session, node.x, node.y, "#a8a29e", 10, 2.3)

    if (node.hp <= 0.0) {
        node.triggered = true
        node.unlocked = true
        node.blocksMovement = false
        if (node.id !in session.player.unlockedMechanisms) {
            session.player.unlockedMechanisms += node.id
        }
        session.rebuildBlockedNodeGridsForZone(session.currentZone)
        sfx.landmark()
        awardFame(session, 12, "uncovering a hidden dungeon alcove")
        spawnParticles(session, node.x, node.y, "#fbbf24", 16, 2.9)
        spawnFloatingText(session, node.x, node.y - 1.3, "SECRET ALCOVE OPENED!", "#fbbf24", 1.9)
        setStatus(session, "Cracked stone collapses — a hidden treasure alcove lies open before you!")
    } else {
        spawnFloatingText(session, node.x, node.y - 1.05, "CRACKED! (${node.hp.roundToInt()}/${node.maxHp.roundToInt()})", "#e2e8f0", 1.0)
        setStatus(session, "The cracked masonry fractures further! Strike it again to break through.")
    }
    return true
}

fun tryDamageCrackedWallsInArc(
    session: GameWorldSession,
    originX: Double,
    originY: Double,
    range: Double,
    damage: Double,
): Boolean {
    if (session.currentInterior == null) return false
    var hitAny = false
    for (node in session.getActiveNodes()) {
        if (node.kind == NodeKind.CRACKED_WALL && !node.unlocked && hypot(node.x - originX, node.y - originY) <= range) {
            if (damageCrackedWall(session, node, damage)) hitAny = true
        }
    }
    return hitAny
}

fun tryDamageCrackedWallAtPoint(
    session: GameWorldSession,
    x: Double,
    y: Double,
    damage: Double,
): Boolean {
    if (session.currentInterior == null) return false
    val wall = session.getActiveNodes().firstOrNull {
        it.kind == NodeKind.CRACKED_WALL && !it.unlocked && hypot(it.x - x, it.y - y) <= 0.95
    } ?: return false
    return damageCrackedWall(session, wall, damage)
}

/**
 * Auto-unseals any Boss-Sealed Inner Sanctum Gate bound to the defeated boss.
 */
fun onDungeonBossDefeated(session: GameWorldSession, enemy: Enemy) {
    val zone = session.world[enemy.zoneId] ?: return
    var openedAny = false
    for (node in zone.nodes) {
        if (node.kind == NodeKind.DUNGEON_GATE && node.requiresBossId == enemy.id && !node.unlocked) {
            node.triggered = true
            node.unlocked = true
            node.blocksMovement = false
            if (node.id !in session.player.unlockedMechanisms) {
                session.player.unlockedMechanisms += node.id
            }
            spawnParticles(session, node.x, node.y, "#fde047", 24, 3.4)
            spawnFloatingText(session, node.x, node.y - 1.4, "INNER SANCTUM UNSEALED!", "#fde047", 2.3)
            openedAny = true
        }
    }
    if (openedAny) {
        session.rebuildBlockedNodeGridsForZone(enemy.zoneId)
        sfx.skillUp()
        setStatus(session, "${enemy.name} vanquished! The Boss-Sealed Inner Sanctum north of the arena is now OPEN!")
    }
}

/**
 * Handles direct player interaction with dungeon mechanisms and hub rest cots.
 */
fun interactWithDungeonNode(
    session: GameWorldSession,
    node: WorldNode,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val p = session.player
    return when (node.kind) {
        NodeKind.DUNGEON_LEVER -> {
            if (node.triggered) {
                setStatus(session, "${node.name} is already pulled down.")
            } else {
                triggerMechanismNode(session, node)
            }
            true
        }
        NodeKind.PRESSURE_PLATE -> {
            if (node.triggered) {
                setStatus(session, "${node.name} glows steady and locked.")
            } else {
                triggerMechanismNode(session, node)
            }
            true
        }
        NodeKind.CRACKED_WALL -> {
            if (!node.unlocked) {
                damageCrackedWall(session, node, 14.0)
            }
            true
        }
        NodeKind.DUNGEON_GATE -> {
            if (node.unlocked) {
                setStatus(session, "${node.name} stands open.")
            } else if (node.requiresBossId != null) {
                setStatus(session, "${node.name} is sealed by the dungeon guardian! Defeat the boss in this chamber to unseal the Inner Sanctum.")
                sfx.lockpick(false)
            } else {
                val gid = node.mechanismGroupId
                val triggers = session.getActiveNodes().filter {
                    it.mechanismGroupId == gid && (it.kind == NodeKind.DUNGEON_LEVER || it.kind == NodeKind.PRESSURE_PLATE)
                }
                val done = triggers.count { it.triggered }
                setStatus(session, "${node.name} is locked ($done/${triggers.size} wing seals active). Activate the West Lever and East Pressure Plate!")
                sfx.lockpick(false)
            }
            true
        }
        NodeKind.REST_BED -> {
            val nearbyThreat = session.getActiveEnemies().any {
                !it.dead && it.disposition == CreatureDisposition.HOSTILE && hypot(it.x - p.x, it.y - p.y) <= 6.5
            }
            if (nearbyThreat) {
                setStatus(session, "Cannot rest on ${node.name} while hostile foes are nearby!")
                return true
            }
            p.rest = 100.0
            p.hp = min(p.maxHp, p.hp + p.maxHp * 0.55)
            p.mp = min(p.maxMp, p.mp + p.maxMp * 0.50)
            p.stamina = p.maxStamina
            p.statusEffects.clear()
            gainSkill(session, SkillId.SURVIVAL, 0.45, null, callbacks)
            sfx.heal()
            spawnParticles(session, node.x, node.y, "#fbbf24", 12, 2.2)
            spawnFloatingText(session, p.x, p.y - 1.25, "Well Rested! (Rest 100%)", "#fbbf24", 1.55)
            setStatus(session, "Rested on ${node.name} — Rest 100%, HP/MP/Stamina restored, and combat ailments cleansed!")
            true
        }
        else -> false
    }
}

/**
 * Grants the guaranteed regional named Relic item the first time a player opens an Inner Sanctum chest.
 */
fun grantRelicChestLootIfEligible(session: GameWorldSession, chest: WorldNode): String {
    val relicId = chest.relicLootId ?: return ""
    val p = session.player
    if (relicId in p.claimedRelicChests) return ""
    p.claimedRelicChests += relicId
    val relic = createItemFromTemplate(relicId, 1)
    addInventoryItem(session, relic)
    p.gold += 65
    awardFame(session, 25, "claiming ${relic.name}")
    sfx.skillUp()
    spawnParticles(session, chest.x, chest.y, "#fde047", 22, 3.3)
    spawnFloatingText(session, chest.x, chest.y - 1.55, "RELIC: ${relic.name}!", "#fde047", 2.2)
    return " + REGIONAL RELIC: ${relic.name} (+65g)"
}

/**
 * Computes live delve progress for the compact dungeon HUD strip when inside any dungeon interior.
 */
fun computeDungeonDelveHudInfo(session: GameWorldSession): DungeonDelveHudInfo? {
    val bldg = session.getCurrentBuilding() ?: return null
    if (!bldg.isDungeon) return null
    val nodes = session.getActiveNodes()
    val triggers = nodes.filter { it.kind == NodeKind.DUNGEON_LEVER || it.kind == NodeKind.PRESSURE_PLATE }
    val secrets = nodes.filter { it.kind == NodeKind.CRACKED_WALL }
    val vaultGate = nodes.firstOrNull { it.kind == NodeKind.DUNGEON_GATE && it.mechanismGroupId != null }
    val sanctumGate = nodes.firstOrNull { it.kind == NodeKind.DUNGEON_GATE && it.requiresBossId != null }

    if (triggers.isEmpty() && secrets.isEmpty() && sanctumGate == null) return null

    return DungeonDelveHudInfo(
        dungeonName = bldg.name,
        sealsActivated = triggers.count { it.triggered },
        sealsTotal = triggers.size,
        secretsFound = secrets.count { it.unlocked },
        secretsTotal = secrets.size,
        bossVaultOpen = vaultGate?.unlocked ?: true,
        sanctumOpen = sanctumGate?.unlocked ?: false,
    )
}
