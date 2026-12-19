package com.example.game.engine

import com.example.game.audio.sfx
import com.example.game.data.*
import com.example.game.model.*
import com.example.game.world.MAP_SIZE
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

fun getCurrentSeasonalFestival(session: GameWorldSession): SeasonalFestivalDef {
    val season = getSeasonForDay(session.dayCount)
    return SEASONAL_FESTIVALS.getValue(season)
}

fun claimSeasonalFestivalBlessing(
    session: GameWorldSession,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val p = session.player
    val fest = getCurrentSeasonalFestival(session)
    val seasonKey = fest.season.wire
    val firstSeasonAttendance = seasonKey !in p.festivalsAttended
    if (firstSeasonAttendance) {
        p.festivalsAttended += seasonKey
        p.reputation += 12
        awardFame(session, 16, "attending ${fest.title}")
    }

    val buffId = "buff_${fest.buffKind.wire}"
    p.activeBuffs.removeAll {
        it.kind == BuffKind.FESTIVAL_BLOOM ||
            it.kind == BuffKind.FESTIVAL_SUNFIRE ||
            it.kind == BuffKind.FESTIVAL_HARVEST ||
            it.kind == BuffKind.FESTIVAL_FROSTHEARTH
    }
    p.activeBuffs += TimedBuff(
        id = buffId,
        kind = fest.buffKind,
        label = fest.buffLabel,
        color = fest.accentHex,
        remainingSec = 720.0,
        durationSec = 720.0,
        summary = fest.buffSummary,
    )

    p.hp = min(p.maxHp, p.hp + 25.0)
    p.mp = min(p.maxMp, p.mp + 20.0)
    p.stamina = min(p.maxStamina, p.stamina + 30.0)

    val earnedRibbonToday = p.lastFestivalRibbonDay == session.dayCount
    val ribbonGain = when {
        firstSeasonAttendance -> 2
        !earnedRibbonToday -> 1
        else -> 0
    }
    if (ribbonGain > 0) {
        p.festivalRibbons += ribbonGain
        p.lastFestivalRibbonDay = session.dayCount
    }
    if (firstSeasonAttendance) {
        addInventoryItem(session, createItemFromTemplate(fest.treatTemplateId, 1))
    }

    sfx.skillUp()
    spawnParticles(session, p.x, p.y, fest.accentHex, 20, 3.0)
    spawnFloatingText(session, p.x, p.y - 1.5, "${fest.title} Blessing!", fest.accentHex, 2.0)
    val extraNote = when {
        firstSeasonAttendance -> " (+$ribbonGain Festival Ribbons, +12 Rep, +16 Fame, 1x Seasonal Treat!)"
        ribbonGain > 0 -> " (+1 Festival Ribbon & 12m blessing refreshed!)"
        else -> " (12m festival blessing refreshed!)"
    }
    setStatus(session, "Received ${fest.buffLabel} from ${fest.title}$extraNote")
    return true
}

fun interactFestivalShrine(
    session: GameWorldSession,
    node: WorldNode,
    callbacks: SimulationCallbacks? = null,
) {
    claimSeasonalFestivalBlessing(session, callbacks)
}

fun spawnRoadsideEventInZone(session: GameWorldSession): Boolean {
    val zone = session.getZone()
    if (zone.id == BiomeId.VALENFORD || session.currentInterior != null) return false
    if (session.activeRoadsideEvent != null) return false

    val p = session.player
    val map = zone.map
    val roadTiles = mutableListOf<Pair<Int, Int>>()
    val px = p.x.roundToInt()
    val py = p.y.roundToInt()
    for (y in max(14, py - 24)..min(MAP_SIZE - 15, py + 24)) {
        for (x in max(14, px - 24)..min(MAP_SIZE - 15, px + 24)) {
            val t = map.tiles[y][x]
            if (t != TileType.DIRT && t != TileType.SAND && t != TileType.COBBLE) continue
            val d = hypot((x - px).toDouble(), (y - py).toDouble())
            if (d in 9.0..20.0 && isWalkableInMap(session, map, x.toDouble(), y.toDouble(), null)) {
                roadTiles += x to y
            }
        }
    }
    if (roadTiles.isEmpty()) return false
    val (rx, ry) = roadTiles.random()

    val isCaravan = Random.nextDouble() < 0.65
    val eventId = "roadside_${System.nanoTime()}"
    val wagonNodeId = "node_wagon_${System.nanoTime()}"
    val kind = if (isCaravan) RoadsideEventKind.CARAVAN_ESCORT else RoadsideEventKind.SMUGGLER_CACHE
    val title = if (isCaravan) "Beleaguered Merchant Caravan" else "Smuggler Ambush Cache"

    zone.nodes += WorldNode(
        id = wagonNodeId,
        kind = NodeKind.CARAVAN_WAGON,
        name = if (isCaravan) "Valenford Supply Wagon" else "Overturned Smuggler Cart",
        x = rx.toDouble(),
        y = ry.toDouble(),
        hp = 100.0,
        maxHp = 100.0,
        biome = zone.id,
        blocksMovement = true,
        ttl = 240.0,
    )

    val raiderIds = mutableListOf<String>()
    val tier = when (zone.id) {
        BiomeId.WOODS -> 1
        BiomeId.COAST, BiomeId.IRONCRAG -> 2
        BiomeId.CALDERA, BiomeId.RUINS -> 3
        else -> 1
    }
    val raiderCount = if (isCaravan) 3 else 2
    val offsets = listOf(-1.8 to 0.9, 1.8 to -0.8, 0.2 to 2.0)
    for (idx in 0 until raiderCount) {
        val (ox, oy) = offsets[idx]
        val isArcher = idx == raiderCount - 1
        val enemyKind = when {
            isArcher -> EnemyKind.BANDIT_ARCHER
            zone.id == BiomeId.RUINS && !isCaravan -> EnemyKind.SKELETON
            else -> EnemyKind.BANDIT
        }
        val raiderDef = requireNotNull(WorldRegistry.enemy("enemy_valenford_road_raider"))
        val eId = "road_raider_${System.nanoTime()}_$idx"
        val baseHp = 52.0 + tier * 28.0
        val baseDmg = 9.0 + tier * 4.5
        zone.enemies += Enemy(
            id = eId,
            kind = enemyKind,
            name = if (isCaravan) raiderDef.name else "Smuggler Cutthroat",
            disposition = raiderDef.baseStats.disposition,
            alignment = raiderDef.baseStats.alignment,
            provoked = true,
            x = (rx + ox).coerceIn(4.0, MAP_SIZE - 5.0),
            y = (ry + oy).coerceIn(4.0, MAP_SIZE - 5.0),
            homeX = rx.toDouble(),
            homeY = ry.toDouble(),
            hp = baseHp,
            maxHp = baseHp,
            damage = baseDmg,
            speed = if (isArcher) 3.1 else raiderDef.baseStats.speed,
            aggroRange = raiderDef.baseStats.aggroRange,
            attackRange = if (isArcher) 6.5 else raiderDef.baseStats.attackRange,
            attackCooldown = raiderDef.baseStats.attackCooldown,
            lootTable = raiderDef.lootDropIds,
            goldDrop = (raiderDef.xpOrCurrencyRewards.goldMin * tier) to (raiderDef.xpOrCurrencyRewards.goldMax * tier),
            zoneId = zone.id,
            aiState = AiState.CHASE,
        )
        raiderIds += eId
    }

    session.activeRoadsideEvent = RoadsideEventState(
        id = eventId,
        kind = kind,
        title = title,
        zoneId = zone.id,
        x = rx.toDouble(),
        y = ry.toDouble(),
        wagonNodeId = wagonNodeId,
        raiderIds = raiderIds,
        ttlSec = 240.0,
        resolved = false,
    )
    session.lastRoadsideEventDay = session.dayCount
    session.rebuildPartition(zone.id)

    sfx.landmark()
    spawnParticles(session, rx.toDouble(), ry.toDouble(), "#fbbf24", 18, 2.8)
    spawnFloatingText(session, p.x, p.y - 1.5, "$title Ahead!", "#fbbf24", 2.2)
    setStatus(session, "Roadside Alert: $title spotted nearby (${rx}, ${ry}) — defeat the ${raiderIds.size} raiders!")
    return true
}

fun handleRoadsideEnemyDefeated(
    session: GameWorldSession,
    enemyId: String,
    callbacks: SimulationCallbacks? = null,
) {
    val ev = session.activeRoadsideEvent ?: return
    if (ev.resolved || enemyId !in ev.raiderIds) return
    ev.raiderIds.remove(enemyId)
    if (ev.raiderIds.isNotEmpty()) {
        setStatus(session, "${ev.title}: ${ev.raiderIds.size} raider(s) remaining!")
        return
    }

    ev.resolved = true
    val p = session.player
    val zoneScale = when (ev.zoneId) {
        BiomeId.WOODS -> 1
        BiomeId.COAST, BiomeId.IRONCRAG -> 2
        BiomeId.CALDERA, BiomeId.RUINS -> 3
        else -> 1
    }
    val goldReward = 45 + zoneScale * 25
    val fameReward = 20 + zoneScale * 6
    val repReward = if (ev.kind == RoadsideEventKind.CARAVAN_ESCORT) 10 else 6
    p.gold += goldReward
    p.reputation += repReward
    p.caravansRescued += 1
    awardFame(session, fameReward, "securing the ${ev.title}")

    val bonusItemId = when (ev.kind) {
        RoadsideEventKind.CARAVAN_ESCORT -> listOf("gem_jade", "steel_ingot", "spiced_cider", "guild_survey_chart").random()
        RoadsideEventKind.SMUGGLER_CACHE -> listOf("lockpick", "oil_fire", "riddle_treasure_scroll", "gem_garnet").random()
    }
    val bonusItem = createItemFromTemplate(bonusItemId, if (bonusItemId == "lockpick") 3 else 1)
    addInventoryItem(session, bonusItem)
    gainSkill(session, SkillId.MERCANTILE, 0.85, null, callbacks)

    sfx.skillUp()
    spawnParticles(session, ev.x, ev.y, "#4ade80", 24, 3.2)
    spawnFloatingText(session, p.x, p.y - 1.5, "Road Secured! +${goldReward}g", "#4ade80", 2.2)
    setStatus(
        session,
        "${ev.title} Secured! +${goldReward}g, +${repReward} Rep, +${fameReward} Fame & +${bonusItem.quantity}x ${bonusItem.name}.",
    )

    val zone = session.world[ev.zoneId]
    if (zone != null && ev.wagonNodeId != null) {
        zone.nodes.firstOrNull { it.id == ev.wagonNodeId }?.ttl = 18.0
        session.rebuildPartition(ev.zoneId)
    }
    session.activeRoadsideEvent = null
}

fun tickSeasonalFestivalAndRoadside(
    session: GameWorldSession,
    dt: Double,
    callbacks: SimulationCallbacks? = null,
) {
    val season = getSeasonForDay(session.dayCount)
    if (session.lastFestivalSeasonAnnounced == null) {
        session.lastFestivalSeasonAnnounced = season
    } else if (session.lastFestivalSeasonAnnounced != season) {
        session.lastFestivalSeasonAnnounced = season
        val fest = SEASONAL_FESTIVALS.getValue(season)
        setStatus(session, "Festival Begins in Valenford Square: ${fest.title} (${fest.buffLabel})!")
    }

    val ev = session.activeRoadsideEvent
    if (ev != null) {
        ev.ttlSec -= dt
        if (ev.ttlSec <= 0.0) {
            val z = session.world[ev.zoneId]
            if (z != null) {
                ev.wagonNodeId?.let { wid -> z.nodes.removeAll { it.id == wid } }
                z.enemies.removeAll { it.id in ev.raiderIds }
                session.rebuildPartition(ev.zoneId)
            }
            session.activeRoadsideEvent = null
            setStatus(session, "The roadside skirmish dispersed down the frontier road.")
        }
        return
    }

    val p = session.player
    if (
        !p.isDead &&
        session.currentZone != BiomeId.VALENFORD &&
        session.currentInterior == null &&
        session.activeArenaSession == null &&
        session.activeRiftTrial == null &&
        session.dayCount > session.lastRoadsideEventDay &&
        session.timeOfDay in 0.22..0.78
    ) {
        val tile = session.getActiveMap().tiles.getOrNull(p.y.roundToInt())?.getOrNull(p.x.roundToInt())
        if ((tile == TileType.DIRT || tile == TileType.SAND || tile == TileType.COBBLE) && Random.nextDouble() < dt * 0.085) {
            spawnRoadsideEventInZone(session)
        }
    }
}
