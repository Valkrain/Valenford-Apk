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

private fun biomeShelterInteriorAndSlots(biome: BiomeId): Pair<String, List<Pair<Double, Double>>> = when (biome) {
    BiomeId.VALENFORD -> "interior_tavern" to listOf(5.2 to 8.0, 7.8 to 8.0)
    BiomeId.WOODS -> "interior_woods_tower" to listOf(9.4 to 9.4, 5.4 to 10.2)
    BiomeId.IRONCRAG -> "interior_ironcrag_tower" to listOf(9.4 to 9.2, 5.4 to 10.2)
    BiomeId.COAST -> "interior_harbor" to listOf(4.6 to 7.2, 8.0 to 7.8)
    BiomeId.CALDERA -> "interior_caldera" to listOf(4.8 to 8.5, 8.0 to 7.5)
    BiomeId.RUINS -> "interior_ruins_scriptorium" to listOf(9.4 to 9.6, 5.0 to 10.4)
}

fun shouldNpcShelterIndoors(dayPhase: DayPhase): Boolean =
    dayPhase == DayPhase.DUSK || dayPhase == DayPhase.NIGHT

fun reconcileNpcSchedulesInstant(session: GameWorldSession) {
    val phase = getDayPhaseInfo(session.timeOfDay).phase
    val wantsShelter = shouldNpcShelterIndoors(phase)
    for ((zoneId, zone) in session.world) {
        var changed = false
        for (npc in zone.npcs) {
            if (npc.nightInteriorId == null || npc.dead || npc.provoked) continue
            if (wantsShelter) {
                if (npc.interiorId != npc.nightInteriorId) {
                    val b = zone.buildings.firstOrNull { it.interiorId == npc.nightInteriorId }
                    npc.interiorId = npc.nightInteriorId
                    npc.x = npc.nightX ?: (b?.spawnX ?: npc.x)
                    npc.y = npc.nightY ?: ((b?.spawnY ?: npc.y) - 1.5)
                    npc.homeX = npc.x
                    npc.homeY = npc.y
                    changed = true
                }
                npc.scheduleState = NpcScheduleState.NIGHT_SHELTER
                npc.scheduleCommuteTimer = 0.0
            } else {
                if (npc.interiorId != npc.dayInteriorId || npc.scheduleState != NpcScheduleState.DAY_POST) {
                    npc.interiorId = npc.dayInteriorId
                    npc.x = npc.dayPostX ?: npc.x
                    npc.y = npc.dayPostY ?: npc.y
                    npc.homeX = npc.dayPostX ?: npc.x
                    npc.homeY = npc.dayPostY ?: npc.y
                    changed = true
                }
                npc.scheduleState = NpcScheduleState.DAY_POST
                npc.scheduleCommuteTimer = 0.0
            }
        }
        if (changed || zoneId == session.currentZone) {
            session.rebuildPartition(zoneId)
        }
    }
    session.lastScheduleSheltered = wantsShelter
}

fun updateNpcSchedules(
    session: GameWorldSession,
    zone: ZoneData,
    dayPhase: DayPhase,
    dt: Double,
) {
    val wantsShelter = shouldNpcShelterIndoors(dayPhase)
    val prevAnnounced = session.lastScheduleSheltered
    if (prevAnnounced != null && prevAnnounced != wantsShelter) {
        val hasScheduledLocal = zone.npcs.any { it.nightInteriorId != null && !it.dead }
        if (hasScheduledLocal) {
            setStatus(
                session,
                if (wantsShelter) {
                    "Dusk settles — outdoor merchants & travelers are heading inside taverns and shelters."
                } else {
                    "Dawn breaks — townsfolk & merchants are returning to their posts."
                },
            )
        }
    }
    session.lastScheduleSheltered = wantsShelter

    var partitionDirty = false
    for (npc in zone.npcs) {
        val nightInt = npc.nightInteriorId ?: continue
        if (npc.dead || npc.provoked) continue

        val building = zone.buildings.firstOrNull { it.interiorId == nightInt } ?: continue

        if (wantsShelter) {
            if (npc.interiorId == nightInt) {
                npc.scheduleState = NpcScheduleState.NIGHT_SHELTER
                npc.scheduleCommuteTimer = 0.0
                continue
            }
            if (npc.interiorId == null) {
                npc.scheduleState = NpcScheduleState.COMMUTING_IN
                npc.scheduleCommuteTimer += dt
                val doorX = building.doorX.toDouble()
                val doorY = building.doorY.toDouble()
                val dx = doorX - npc.x
                val dy = doorY - npc.y
                val dist = hypot(dx, dy)

                if (dist <= 2.6 || npc.scheduleCommuteTimer >= 15.0) {
                    if (hypot(npc.x - session.player.x, npc.y - session.player.y) <= 18.0 && session.currentInterior == null) {
                        spawnParticles(session, npc.x, npc.y, "#fde68a", 4, 1.2)
                    }
                    npc.interiorId = nightInt
                    npc.x = npc.nightX ?: building.spawnX
                    npc.y = npc.nightY ?: (building.spawnY - 1.5)
                    npc.homeX = npc.x
                    npc.homeY = npc.y
                    npc.facing = Direction.S
                    npc.scheduleState = NpcScheduleState.NIGHT_SHELTER
                    npc.scheduleCommuteTimer = 0.0
                    partitionDirty = true
                } else {
                    val spd = 2.35
                    val ux = dx / dist
                    val uy = dy / dist
                    val nx = npc.x + ux * spd * dt
                    val ny = npc.y + uy * spd * dt
                    if (isWalkableForEnemy(session, zone.map, nx, ny, zone, null)) {
                        npc.x = nx
                        npc.y = ny
                    } else {
                        // Slide perpendicular if blocked by fence/brazier
                        val perpX = npc.x - uy * spd * dt
                        val perpY = npc.y + ux * spd * dt
                        if (isWalkableForEnemy(session, zone.map, perpX, perpY, zone, null)) {
                            npc.x = perpX
                            npc.y = perpY
                        }
                    }
                    npc.facing = computeFacingToward(npc.x, npc.y, doorX, doorY)
                    npc.walkCycle += dt * spd * 2.2
                }
            }
        } else {
            if (npc.interiorId == nightInt && npc.dayInteriorId == null) {
                // Step outside the shelter doorway at dawn and walk back to daytime post
                npc.interiorId = null
                val startX = building.doorX.toDouble()
                val startY = (building.doorY + 1.5).coerceAtMost((zone.map.height - 4).toDouble())
                npc.x = startX
                npc.y = startY
                npc.homeX = npc.dayPostX ?: startX
                npc.homeY = npc.dayPostY ?: startY
                npc.scheduleState = NpcScheduleState.COMMUTING_OUT
                npc.scheduleCommuteTimer = 0.0
                partitionDirty = true
            } else if (npc.scheduleState == NpcScheduleState.COMMUTING_OUT && npc.interiorId == null) {
                val postX = npc.dayPostX ?: npc.x
                val postY = npc.dayPostY ?: npc.y
                npc.scheduleCommuteTimer += dt
                val dx = postX - npc.x
                val dy = postY - npc.y
                val dist = hypot(dx, dy)
                if (dist <= 0.65 || npc.scheduleCommuteTimer >= 15.0) {
                    npc.x = postX
                    npc.y = postY
                    npc.homeX = postX
                    npc.homeY = postY
                    npc.scheduleState = NpcScheduleState.DAY_POST
                    npc.scheduleCommuteTimer = 0.0
                } else {
                    val spd = 2.35
                    val ux = dx / dist
                    val uy = dy / dist
                    val nx = npc.x + ux * spd * dt
                    val ny = npc.y + uy * spd * dt
                    if (isWalkableForEnemy(session, zone.map, nx, ny, zone, null)) {
                        npc.x = nx
                        npc.y = ny
                    } else {
                        val perpX = npc.x - uy * spd * dt
                        val perpY = npc.y + ux * spd * dt
                        if (isWalkableForEnemy(session, zone.map, perpX, perpY, zone, null)) {
                            npc.x = perpX
                            npc.y = perpY
                        }
                    }
                    npc.facing = computeFacingToward(npc.x, npc.y, postX, postY)
                    npc.walkCycle += dt * spd * 2.2
                }
            }
        }
    }

    if (partitionDirty) {
        session.rebuildPartition(zone.id)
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
    val (shelterInterior, shelterSlots) = biomeShelterInteriorAndSlots(activeBiome)
    visiting.forEachIndexed { idx, spec ->
        val offsetAnchorX = anchor.first + (idx * 2.5)
        val offsetAnchorY = anchor.second + (idx % 2) * 1.5
        val (nx, ny) = findSafeOverworldPoint(session, activeZone, offsetAnchorX, offsetAnchorY, maxRadius = 16)
        val seat = shelterSlots.getOrElse(idx % shelterSlots.size) { 5.2 to 8.0 }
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
            dayPostX = nx,
            dayPostY = ny,
            dayInteriorId = null,
            nightInteriorId = shelterInterior,
            nightX = seat.first,
            nightY = seat.second,
        )
    }

    session.lastTravelerRefreshDay = session.dayCount
    session.lastTravelerRefreshBiome = activeBiome
    reconcileNpcSchedulesInstant(session)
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
