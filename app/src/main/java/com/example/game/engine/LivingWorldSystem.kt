package com.example.game.engine

import com.example.game.audio.sfx
import com.example.game.data.*
import com.example.game.model.*
import com.example.game.world.BIOME_ORDER
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private fun findSafeOverworldPoint(
    session: GameWorldSession,
    zone: ZoneData,
    anchorX: Double,
    anchorY: Double,
    maxRadius: Int = 18,
): Pair<Double, Double> {
    val map = zone.map
    val overGrid = session.blockedOverworldGrids[zone.id]

    fun isFree(x: Double, y: Double): Boolean {
        val tx = x.roundToInt()
        val ty = y.roundToInt()
        if (tx !in 4 until (map.width - 4) || ty !in 4 until (map.height - 4)) return false
        val tile = map.tiles[ty][tx]
        if (tile == TileType.WALL || tile == TileType.WATER) return false
        if (overGrid != null && overGrid[ty * map.width + tx].toInt() == 1) return false
        if (zone.buildings.any { abs(tx - it.overworldX) <= 2 && abs(ty - it.overworldY) <= 2 }) return false
        if (zone.portals.any { hypot(tx - it.x.toDouble(), ty - it.y.toDouble()) < 3.0 }) return false
        if (zone.nodes.any { it.interiorId == null && hypot(it.x - x, it.y - y) < 2.2 }) return false
        return true
    }

    if (isFree(anchorX, anchorY)) return anchorX to anchorY
    for (r in 1..maxRadius) {
        for (step in 0 until 16) {
            val angle = (step.toDouble() / 16.0) * Math.PI * 2.0
            val tx = (anchorX + cos(angle) * r).roundToInt().toDouble()
            val ty = (anchorY + sin(angle) * r).roundToInt().toDouble()
            if (isFree(tx, ty)) return tx to ty
        }
    }
    return anchorX to anchorY
}

fun ensureLoreShrinesInSession(session: GameWorldSession) {
    for (spec in HIDDEN_LORE_SHRINES) {
        val zone = session.world[spec.biome] ?: continue
        if (zone.nodes.any { it.id == spec.id }) continue
        val (sx, sy) = findSafeOverworldPoint(session, zone, spec.anchorX, spec.anchorY, maxRadius = 20)
        zone.nodes += WorldNode(
            id = spec.id,
            kind = NodeKind.SHRINE,
            name = spec.name,
            x = sx,
            y = sy,
            hp = 999.0,
            maxHp = 999.0,
            respawnTimer = 0.0,
            biome = spec.biome,
            blocksMovement = true,
        )
        if (spec.biome == session.currentZone) {
            session.rebuildPartition(spec.biome)
        }
    }
}

fun syncTravelingNpcsForActiveZone(session: GameWorldSession) {
    val activeBiome = session.currentZone
    val activeZone = session.world[activeBiome] ?: return

    // Remove previous transient travelers from all zones cleanly
    for (zone in session.world.values) {
        zone.npcs.removeAll { it.id.startsWith("traveler_") }
    }

    val dayBucket = (session.dayCount - 1).coerceAtLeast(0)
    val biomeCount = BIOME_ORDER.size
    val visiting = TRAVELING_NPC_SPECS.filter { spec ->
        val scheduledBiome = BIOME_ORDER[(dayBucket + spec.routeOffset) % biomeCount]
        scheduledBiome == activeBiome
    }

    val anchor = TRAVELER_ROUTE_ANCHORS[activeBiome] ?: (180.0 to 180.0)
    visiting.forEachIndexed { idx, spec ->
        val offsetAnchorX = anchor.first + (idx * 2.5)
        val offsetAnchorY = anchor.second + (idx % 2) * 1.5
        val (nx, ny) = findSafeOverworldPoint(session, activeZone, offsetAnchorX, offsetAnchorY, maxRadius = 16)
        activeZone.npcs += NPC(
            id = spec.id,
            name = spec.name,
            title = spec.title,
            role = spec.role,
            alignment = Alignment.GOOD,
            x = nx,
            y = ny,
            homeX = nx,
            homeY = ny,
            patrolRadius = 2.4,
            facing = Direction.S,
            shirtColor = spec.shirtColor,
            hairColor = spec.hairColor,
            skinColor = spec.skinColor,
            opensMarket = spec.opensMarket,
            opensForge = spec.opensForge,
            interiorId = null,
            zoneId = activeBiome,
        )
    }

    session.lastTravelerRefreshDay = session.dayCount
    session.lastTravelerRefreshBiome = activeBiome
    session.rebuildPartition(activeBiome)
}

fun applyRegionalShrineBlessing(session: GameWorldSession, biome: BiomeId, sourceName: String) {
    val p = session.player
    p.hp = min(p.maxHp, p.hp + p.maxHp * 0.28)
    p.mp = min(p.maxMp, p.mp + p.maxMp * 0.35)
    p.stamina = min(p.maxStamina, p.stamina + p.maxStamina * 0.35)
    val (bKind, bLabel, bColor, bSummary) = when (biome) {
        BiomeId.WOODS -> listOf(BuffKind.SHRINE_SYLVAN, "Sylvan Waystone Grace", "#34d399", "+14% Speed, +8% Crit, +MP Regen (5m)")
        BiomeId.COAST -> listOf(BuffKind.SHRINE_TIDEWARD, "Tideward Mariner's Grace", "#38bdf8", "+18% Cold Res, +18% Harvest/Loot Luck, +Stam Regen (5m)")
        BiomeId.CALDERA -> listOf(BuffKind.SHRINE_CRUCIBLE, "Dwarven Crucible Vow", "#fb923c", "+22% Fire Res, +16% Melee Dmg, +8 DEF (5m)")
        else -> listOf(BuffKind.SHRINE_SANCTIFIED, "Sanctified Light Ward", "#c084fc", "+22% Magic Dmg, +10 DEF, +MP Regen (5m)")
    }
    val kind = bKind as BuffKind
    val label = bLabel as String
    val color = bColor as String
    val summary = bSummary as String
    p.activeBuffs.removeAll { it.kind == kind }
    p.activeBuffs += TimedBuff(
        id = "buff_${kind.name.lowercase()}",
        kind = kind,
        label = label,
        color = color,
        remainingSec = 300.0,
        durationSec = 300.0,
        summary = summary,
    )
    sfx.heal()
    spawnParticles(session, p.x, p.y, color, 14, 2.6)
    spawnFloatingText(session, p.x, p.y - 1.35, "Blessed: $label!", color, 1.85)
    setStatus(session, "$sourceName restored vitals and granted $label ($summary)!")
}

fun interactWithLoreShrine(
    session: GameWorldSession,
    node: WorldNode,
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player
    val spec = HIDDEN_LORE_SHRINES.firstOrNull { it.id == node.id }
    val firstDiscovery = node.id !in p.resolvedLoreShrines
    if (firstDiscovery) {
        p.resolvedLoreShrines += node.id
        awardFame(session, 15, "unearthing ${node.name}")
        gainSkill(session, SkillId.CARTOGRAPHY, 0.85, null, callbacks)
        gainSkill(session, SkillId.RUNECRAFT, 0.65, null, callbacks)
        if (spec != null) {
            unlockChronicle(session, spec.chronicleId)
            if (spec.rumorId !in p.knownRumors) p.knownRumors += spec.rumorId
        }
        if (Random.nextDouble() < 0.45) {
            tryUnlockRareBlueprint(session, node.name)
        }
        sfx.landmark()
        spawnFloatingText(session, node.x, node.y - 1.45, "Lore Shrine Discovered!", "#fbbf24", 1.9)
    }

    applyRegionalShrineBlessing(session, node.biome, node.name)

    if (spec != null) {
        callbacks?.onOpenDialogue(
            NPC(
                id = "__${spec.id}",
                name = spec.name,
                title = "Ancient Lore Shrine",
                role = NpcRole.SCHOLAR,
                x = node.x,
                y = node.y,
                shirtColor = "#312e81",
                hairColor = "#e2e8f0",
                skinColor = "#cbd5e1",
                zoneId = node.biome,
            ),
        )
    }
}
