package com.example.game.engine

import com.example.game.audio.sfx
import com.example.game.data.*
import com.example.game.model.*
import com.example.game.storage.SaveRepository
import com.example.game.world.BIOME_META
import com.example.game.world.BIOME_ORDER
import com.example.game.world.MAP_SIZE
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

fun performSurveySpyglass(
    session: GameWorldSession,
    isChartItem: Boolean = false,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val p = session.player
    if (p.isDead) {
        setStatus(session, "Cannot survey while in Spirit Form.")
        return false
    }
    if (!isChartItem && p.spyglassCooldownSec > 0.0) {
        setStatus(session, "Survey Spyglass recharging (${String.format("%.1f", p.spyglassCooldownSec)}s).")
        return false
    }

    val cartoLv = p.skills[SkillId.CARTOGRAPHY] ?: 0.0
    val gear = getCartographyGearBonuses(p, session.currentZone)
    if (isChartItem) {
        p.spyglassCooldownSec = 0.0
    } else {
        p.spyglassCooldownSec = (18.0 * gear.spyglassCooldownMult).coerceAtLeast(6.0)
    }

    val zone = session.getZone()
    val intId = session.currentInterior

    if (intId == null) {
        val baseReveal = getCartographyRevealRadius(cartoLv)
        val sweepRadius = (baseReveal + 11 + gear.spyglassRadiusBonus + (if (isChartItem) 10 else 0)).coerceIn(14, 46)
        val tx = p.x.roundToInt()
        val ty = p.y.roundToInt()
        val exploredGrid = session.exploredByZone.getOrPut(session.currentZone) { SaveRepository.createEmptyExplored() }
        val fogCleared = revealAround(zone, exploredGrid, tx, ty, sweepRadius)
        if (fogCleared) {
            session.minimapNeedsRebuild = true
            session.exploredRleCache.remove(session.currentZone)
        }

        var landmarksFound = 0
        for (lm in zone.landmarks) {
            if (!lm.discovered && hypot(lm.x - p.x, lm.y - p.y) <= sweepRadius + (if (lm.isSecret) 4.0 else 8.0)) {
                lm.discovered = true
                landmarksFound += 1
                gainSkill(session, SkillId.CARTOGRAPHY, (if (lm.isSecret) 1.5 else 0.75) * gear.cartoXpMult, null, callbacks)
                awardFame(session, if (lm.isSecret) 18 else 8, "charting ${lm.name}")
            }
        }

        var structuresFound = 0
        for (b in zone.buildings) {
            if (!b.discovered && hypot(b.doorX - p.x, b.doorY - p.y) <= sweepRadius + 6.0) {
                if (discoverStructureAndChronicle(session, b, entered = false, callbacks = callbacks)) {
                    structuresFound += 1
                }
            }
        }

        var pristinePinged = 0
        for (n in session.getActiveNodes()) {
            if (n.isPristine && n.respawnTimer <= 0.0 && hypot(n.x - p.x, n.y - p.y) <= sweepRadius) {
                pristinePinged += 1
                spawnParticles(session, n.x, n.y, "#38bdf8", 8, 2.0)
                spawnFloatingText(session, n.x, n.y - 1.1, "✦ Pristine!", "#38bdf8", 1.8)
            }
        }

        var riddlesRevealed = 0
        val riddleRange = if (isChartItem) 9999.0 else (sweepRadius + 24).toDouble()
        for (idx in p.treasureClues.indices) {
            val c = p.treasureClues[idx]
            if (!c.coordsRevealed && c.zoneId == session.currentZone && c.interiorId == null) {
                if (hypot(c.x - p.x, c.y - p.y) <= riddleRange) {
                    p.treasureClues[idx] = c.copy(coordsRevealed = true, revealedBySpyglass = true)
                    riddlesRevealed += 1
                }
            }
        }

        val nearestUnrevealed = p.treasureClues
            .filter { !it.coordsRevealed && it.zoneId == session.currentZone && it.interiorId == null }
            .minByOrNull { hypot(it.x - p.x, it.y - p.y) }

        val nearestUnchartedSite = if (nearestUnrevealed == null) {
            zone.buildings
                .filter { it.isMinorSite && !it.discovered && it.id !in p.discoveredStructures }
                .map { it to hypot(it.doorX - p.x, it.doorY - p.y) }
                .filter { (_, dist) -> dist <= 65.0 }
                .minByOrNull { (_, dist) -> dist }
        } else null

        val bearingNote = when {
            nearestUnrevealed != null -> {
                val d = hypot(nearestUnrevealed.x - p.x, nearestUnrevealed.y - p.y).roundToInt()
                val dir = compassBearingLabel(p.x, p.y, nearestUnrevealed.x.toDouble(), nearestUnrevealed.y.toDouble())
                " · Riddle bearing: ~$d tiles $dir"
            }
            nearestUnchartedSite != null -> {
                val (site, dist) = nearestUnchartedSite
                val dir = compassBearingLabel(p.x, p.y, site.doorX.toDouble(), site.doorY.toDouble())
                " · Faint ruin/smoke trace: ~${dist.roundToInt()}t $dir"
            }
            else -> ""
        }

        session.spyglassPulses += SpyglassPulseEffect(
            id = "spy_${System.nanoTime()}",
            x = p.x,
            y = p.y,
            radius = sweepRadius.toDouble(),
            zoneId = session.currentZone,
            interiorId = null,
            elapsed = 0.0,
            duration = 1.35,
        )

        val xpAmt = (if (isChartItem) 0.65 else 0.45) * gear.cartoXpMult
        gainSkill(session, SkillId.CARTOGRAPHY, xpAmt, null, callbacks)
        sfx.landmark()
        spawnParticles(session, p.x, p.y, "#38bdf8", 14, 3.0)
        spawnFloatingText(session, p.x, p.y - 1.35, "Spyglass Sweep!", "#38bdf8", 1.55)

        val highlights = buildList {
            if (riddlesRevealed > 0) add("decoded $riddlesRevealed Riddle X")
            if (landmarksFound > 0) add("$landmarksFound Landmark(s)")
            if (structuresFound > 0) add("$structuresFound Site(s)")
            if (pristinePinged > 0) add("$pristinePinged Pristine Node(s)")
        }
        val summary = if (highlights.isNotEmpty()) {
            "Survey Sweep (${sweepRadius}t): ${highlights.joinToString(", ")}!$bearingNote"
        } else {
            "Survey Spyglass cleared ${sweepRadius}-tile horizon in ${biomeName(session.currentZone)}.$bearingNote"
        }
        setStatus(session, summary)
    } else {
        // Indoor Dungeon Surveying: spot cracked secret walls, traps, levers, chests & dungeon X marks
        val indoorRange = 14.0 + gear.spyglassRadiusBonus + (if (isChartItem) 10.0 else 0.0)
        var crackedFound = 0
        var trapsFound = 0
        var mechanismsFound = 0
        var chestsFound = 0
        for (n in session.getActiveNodes()) {
            if (hypot(n.x - p.x, n.y - p.y) > indoorRange) continue
            when {
                n.kind == NodeKind.CRACKED_WALL && !n.unlocked -> {
                    crackedFound += 1
                    spawnParticles(session, n.x, n.y, "#fbbf24", 10, 2.2)
                    spawnFloatingText(session, n.x, n.y - 1.0, "Secret Wall!", "#fbbf24", 2.0)
                }
                (n.kind == NodeKind.TRAP_SPIKE || n.kind == NodeKind.TRAP_DART) -> {
                    trapsFound += 1
                    spawnParticles(session, n.x, n.y, "#ef4444", 6, 1.8)
                    spawnFloatingText(session, n.x, n.y - 0.9, "Trap!", "#fca5a5", 1.7)
                }
                (n.kind == NodeKind.DUNGEON_LEVER && !n.triggered) || (n.kind == NodeKind.PRESSURE_PLATE && !n.triggered) -> {
                    mechanismsFound += 1
                    spawnParticles(session, n.x, n.y, "#38bdf8", 8, 2.0)
                    spawnFloatingText(session, n.x, n.y - 0.9, "Mechanism!", "#38bdf8", 1.8)
                }
                (n.kind == NodeKind.TREASURE_CHEST || n.kind == NodeKind.SUPPLY_CHEST) && !n.unlocked -> {
                    chestsFound += 1
                    spawnParticles(session, n.x, n.y, "#fde047", 8, 2.0)
                    spawnFloatingText(session, n.x, n.y - 0.9, "Vault Chest!", "#fde047", 1.8)
                }
            }
        }
        var dungeonCluesRevealed = 0
        for (idx in p.treasureClues.indices) {
            val c = p.treasureClues[idx]
            if (c.interiorId == intId && !c.coordsRevealed) {
                p.treasureClues[idx] = c.copy(coordsRevealed = true, revealedBySpyglass = true)
                dungeonCluesRevealed += 1
            }
        }
        session.spyglassPulses += SpyglassPulseEffect(
            id = "spy_${System.nanoTime()}",
            x = p.x,
            y = p.y,
            radius = indoorRange,
            zoneId = session.currentZone,
            interiorId = intId,
            elapsed = 0.0,
            duration = 1.25,
        )
        gainSkill(session, SkillId.CARTOGRAPHY, 0.40 * gear.cartoXpMult, null, callbacks)
        sfx.landmark()
        spawnParticles(session, p.x, p.y, "#38bdf8", 10, 2.4)
        spawnFloatingText(session, p.x, p.y - 1.3, "Dungeon Survey!", "#38bdf8", 1.5)
        val parts = buildList {
            if (crackedFound > 0) add("$crackedFound Cracked Wall(s)")
            if (mechanismsFound > 0) add("$mechanismsFound Lever/Plate(s)")
            if (chestsFound > 0) add("$chestsFound Vault Chest(s)")
            if (trapsFound > 0) add("$trapsFound Trap(s)")
            if (dungeonCluesRevealed > 0) add("$dungeonCluesRevealed Buried X")
        }
        setStatus(
            session,
            if (parts.isNotEmpty()) "Dungeon Survey revealed: ${parts.joinToString(", ")}!"
            else "Dungeon Survey swept nearby chambers — check World Atlas Live Floor Map!",
        )
    }
    return true
}

private fun compassBearingLabel(fromX: Double, fromY: Double, toX: Double, toY: Double): String {
    val deg = Math.toDegrees(atan2(toY - fromY, toX - fromX))
    return when {
        deg in -22.5..22.5 -> "E"
        deg in 22.5..67.5 -> "SE"
        deg in 67.5..112.5 -> "S"
        deg in 112.5..157.5 -> "SW"
        deg > 157.5 || deg < -157.5 -> "W"
        deg in -157.5..-112.5 -> "NW"
        deg in -112.5..-67.5 -> "N"
        else -> "NE"
    }
}

fun startRiddleHunt(
    session: GameWorldSession,
): TreasureMapClue {
    val p = session.player
    val activeKeys = p.treasureClues.map { "${it.zoneId.wire}:${it.x},${it.y}" }.toSet()
    val cartoLv = p.skills[SkillId.CARTOGRAPHY] ?: 0.0
    val maxTier = when {
        cartoLv >= 40.0 -> 3
        cartoLv >= 15.0 -> 2
        else -> 1
    }
    var pool = RIDDLE_TREASURE_DEFS.filter { it.tier <= maxTier && "${it.zoneId.wire}:${it.x},${it.y}" !in activeKeys }
    if (pool.isEmpty()) pool = RIDDLE_TREASURE_DEFS.filter { "${it.zoneId.wire}:${it.x},${it.y}" !in activeKeys }
    if (pool.isEmpty()) pool = RIDDLE_TREASURE_DEFS

    val local = pool.filter { it.zoneId == session.currentZone }
    val chosen = if (local.isNotEmpty() && Random.nextDouble() < 0.72) local.random() else pool.random()

    val clue = TreasureMapClue(
        id = "riddle_${System.currentTimeMillis()}_${Random.nextInt(1000, 9999)}",
        title = chosen.title,
        zoneId = chosen.zoneId,
        x = chosen.x,
        y = chosen.y,
        tier = chosen.tier,
        kind = TreasureClueKind.RIDDLE,
        riddleText = chosen.riddleText,
        hintLandmarkId = chosen.hintLandmarkId,
        coordsRevealed = false,
        guardianAmbush = chosen.guardianAmbush,
    )
    p.treasureClues += clue
    return clue
}

fun startExpeditionChain(
    session: GameWorldSession,
): TreasureMapClue {
    val p = session.player
    val cartoLv = p.skills[SkillId.CARTOGRAPHY] ?: 0.0
    val activeChainIds = p.treasureClues.mapNotNull { it.chainId }.toSet()
    var pool = TREASURE_CHAIN_DEFS.filter { it.minCartography <= cartoLv && it.chainId !in activeChainIds }
    if (pool.isEmpty()) pool = TREASURE_CHAIN_DEFS.filter { it.chainId !in activeChainIds }
    if (pool.isEmpty()) pool = TREASURE_CHAIN_DEFS

    val chain = pool.random()
    val first = chain.steps.first()
    val clue = TreasureMapClue(
        id = "chain_${chain.chainId}_1_${System.nanoTime() % 100000}",
        title = first.title,
        zoneId = first.zoneId,
        x = first.x,
        y = first.y,
        tier = first.tier,
        kind = TreasureClueKind.CHAIN,
        riddleText = "${chain.name} (Stage 1/${chain.steps.size}): ${first.hintText}",
        coordsRevealed = true,
        chainId = chain.chainId,
        chainStep = 1,
        chainTotal = chain.steps.size,
        interiorId = first.interiorId,
        guardianAmbush = first.guardianAmbush,
    )
    p.treasureClues += clue
    return clue
}

fun startDungeonVaultHunt(
    session: GameWorldSession,
): TreasureMapClue {
    val p = session.player
    val activeKeys = p.treasureClues.map { "${it.interiorId}:${it.x},${it.y}" }.toSet()
    var pool = DUNGEON_TREASURE_DEFS.filter { "${it.interiorId}:${it.x},${it.y}" !in activeKeys }
    if (pool.isEmpty()) pool = DUNGEON_TREASURE_DEFS
    val local = pool.filter { it.zoneId == session.currentZone }
    val chosen = if (local.isNotEmpty() && Random.nextDouble() < 0.7) local.random() else pool.random()

    val clue = TreasureMapClue(
        id = "dgn_clue_${System.currentTimeMillis()}_${Random.nextInt(1000, 9999)}",
        title = chosen.title,
        zoneId = chosen.zoneId,
        x = chosen.x,
        y = chosen.y,
        tier = chosen.tier,
        kind = TreasureClueKind.DUNGEON,
        riddleText = "[${chosen.dungeonName}] ${chosen.riddleText}",
        coordsRevealed = true,
        interiorId = chosen.interiorId,
        guardianAmbush = chosen.guardianAmbush,
    )
    p.treasureClues += clue
    return clue
}

fun checkRiddleLandmarkProximity(
    session: GameWorldSession,
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player
    if (session.currentInterior != null || p.isDead) return
    val zone = session.getZone()
    val gear = getCartographyGearBonuses(p, session.currentZone)

    for (idx in p.treasureClues.indices) {
        val c = p.treasureClues[idx]
        if (c.coordsRevealed || c.zoneId != session.currentZone || c.interiorId != null) continue
        val lm = c.hintLandmarkId?.let { id -> zone.landmarks.firstOrNull { it.id == id } }
        val nearLandmark = lm != null && hypot(lm.x - p.x, lm.y - p.y) <= (lm.radius + 6.0)
        val nearCache = hypot(c.x - p.x, c.y - p.y) <= (if (gear.autoSecretSense) 26.0 else 16.0)
        if (nearLandmark || nearCache) {
            p.treasureClues[idx] = c.copy(coordsRevealed = true)
            gainSkill(session, SkillId.CARTOGRAPHY, 0.35 * gear.cartoXpMult, null, callbacks)
            sfx.landmark()
            spawnParticles(session, p.x, p.y, "#fbbf24", 12, 2.4)
            spawnFloatingText(session, p.x, p.y - 1.35, "Riddle Decoded: X Marked!", "#fbbf24", 1.9)
            setStatus(session, "Riddle Solved! \"${c.title}\" marked on your Atlas at (${c.x}, ${c.y})!")
            break
        }
    }
}

fun executeExpandedTreasureDig(
    session: GameWorldSession,
    clue: TreasureMapClue,
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player
    if (p.isDead) return
    val zone = session.getZone()
    val gear = getCartographyGearBonuses(p, clue.zoneId)

    p.treasureClues.removeAll { it.id == clue.id }

    val nextChainClue = advanceChainIfApplicable(clue)
    if (nextChainClue != null) {
        p.treasureClues += nextChainClue
    }

    if (clue.guardianAmbush) {
        val ambushId = "ambush_${System.nanoTime()}"
        val guardianIds = spawnTreasureGuardians(session, zone, clue, ambushId)
        session.pendingTreasureAmbushes += PendingTreasureAmbush(
            id = ambushId,
            clueTitle = clue.title,
            tier = clue.tier,
            zoneId = clue.zoneId,
            interiorId = clue.interiorId,
            chestX = clue.x.toDouble(),
            chestY = clue.y.toDouble(),
            guardianIds = guardianIds,
        )
        sfx.hit(heavy = true, pan = 0f)
        spawnParticles(session, clue.x.toDouble(), clue.y.toDouble(), "#ef4444", 18, 3.2)
        spawnFloatingText(session, p.x, p.y - 1.4, "Relic Guardians Ambush!", "#ef4444", 2.1)
        val chainSuffix = if (nextChainClue != null) " · Next Chain Clue Added!" else ""
        setStatus(session, "Ambush at \"${clue.title}\"! Slay the Relic Guardians to unseal the Master Trove!$chainSuffix")
        return
    }

    val isFinale = clue.kind == TreasureClueKind.DUNGEON || (clue.kind == TreasureClueKind.CHAIN && clue.chainStep >= clue.chainTotal)
    val loot = rollExpandedTreasureLoot(clue.tier, clue.zoneId, p, isDungeonOrChainFinale = isFinale)
    p.gold += loot.gold
    for (it in loot.items) addInventoryItem(session, it)
    p.treasureHuntsCompleted += 1
    gainSkill(session, SkillId.CARTOGRAPHY, (1.25 + clue.tier * 0.45) * gear.cartoXpMult, null, callbacks)
    awardFame(session, 16 * clue.tier + (if (isFinale) 18 else 0), "unearthing ${clue.title}")
    sfx.chest()
    spawnParticles(session, p.x, p.y, "#fbbf24", 20, 3.2)
    spawnFloatingText(session, p.x, p.y - 1.35, "Treasure Unearthed! +${loot.gold}g", "#fbbf24", 2.0)

    val chainMsg = if (nextChainClue != null) {
        " · Next stage charted: ${nextChainClue.title}!"
    } else ""
    setStatus(session, "Unearthed \"${clue.title}\"! +${loot.gold}g & ${loot.items.joinToString { "${it.quantity}x ${it.name}" }}$chainMsg")
    syncEncumbranceStatus(session)
}

private fun advanceChainIfApplicable(clue: TreasureMapClue): TreasureMapClue? {
    val cid = clue.chainId ?: return null
    if (clue.chainStep >= clue.chainTotal) return null
    val chain = TREASURE_CHAIN_DEFS.firstOrNull { it.chainId == cid } ?: return null
    val nextIdx = clue.chainStep // 1-based current step -> next index in 0-based list
    val nextDef = chain.steps.getOrNull(nextIdx) ?: return null
    val nextNum = clue.chainStep + 1
    return TreasureMapClue(
        id = "chain_${cid}_${nextNum}_${System.nanoTime() % 100000}",
        title = nextDef.title,
        zoneId = nextDef.zoneId,
        x = nextDef.x,
        y = nextDef.y,
        tier = nextDef.tier,
        kind = TreasureClueKind.CHAIN,
        riddleText = "${chain.name} (Stage $nextNum/${chain.steps.size}): ${nextDef.hintText}",
        coordsRevealed = true,
        chainId = cid,
        chainStep = nextNum,
        chainTotal = chain.steps.size,
        interiorId = nextDef.interiorId,
        guardianAmbush = nextDef.guardianAmbush,
    )
}

private fun spawnTreasureGuardians(
    session: GameWorldSession,
    zone: ZoneData,
    clue: TreasureMapClue,
    ambushId: String,
): MutableList<String> {
    val activeMap = session.getActiveMap()
    val count = if (clue.tier >= 3 || clue.kind == TreasureClueKind.DUNGEON) 3 else 2
    val ids = mutableListOf<String>()

    val (kind, baseName, hp, dmg, spd, loot) = when (clue.zoneId) {
        BiomeId.WOODS -> GuardianSpec(EnemyKind.GLOOM_STALKER, "Relic Warden Stalker", 95.0, 14.0, 3.3, listOf("fey_dust", "yew_timber", "healing_potion"))
        BiomeId.COAST -> GuardianSpec(EnemyKind.TIDE_DRAKE, "Sunken Reef Guardian", 105.0, 15.0, 3.1, listOf("silken_snare", "gem_sapphire", "mana_potion"))
        BiomeId.IRONCRAG -> GuardianSpec(EnemyKind.GOLEM, "Vault Sentinel Golem", 130.0, 17.0, 2.5, listOf("iron_ingot", "mithril_ore", "blank_runestone"))
        BiomeId.CALDERA -> GuardianSpec(EnemyKind.EMBER_SALAMANDER, "Cinder-Vault Drake", 155.0, 20.0, 3.2, listOf("wyvern_scale", "obsidian_shard", "gem_sunstone"))
        BiomeId.RUINS -> GuardianSpec(EnemyKind.SKELETON, "Pale Crown Custodian", 150.0, 19.0, 3.0, listOf("ectoplasm", "mithril_ingot", "soul_seal"))
        BiomeId.VALENFORD -> GuardianSpec(EnemyKind.BANDIT_ARCHER, "Tomb Raider Ambush", 72.0, 12.0, 3.1, listOf("copper_ingot", "lockpick", "bandage"))
    }

    for (i in 0 until count) {
        val ang = (Math.PI * 2.0 / count) * i + 0.5
        val rawX = clue.x + cos(ang) * 2.3
        val rawY = clue.y + sin(ang) * 2.3
        val sx = rawX.coerceIn(2.0, activeMap.width - 3.0)
        val sy = rawY.coerceIn(2.0, activeMap.height - 3.0)
        val eid = "tr_guard_${System.nanoTime()}_$i"
        ids += eid
        zone.enemies += Enemy(
            id = eid,
            kind = kind,
            name = if (i == 0) "$baseName Captain" else baseName,
            disposition = CreatureDisposition.HOSTILE,
            alignment = Alignment.EVIL,
            provoked = true,
            isElite = i == 0 && clue.tier >= 3,
            x = sx,
            y = sy,
            homeX = clue.x.toDouble(),
            homeY = clue.y.toDouble(),
            hp = if (i == 0) hp * 1.25 else hp,
            maxHp = if (i == 0) hp * 1.25 else hp,
            damage = dmg,
            speed = spd,
            aggroRange = 10.0,
            attackRange = if (kind == EnemyKind.BANDIT_ARCHER || kind == EnemyKind.TIDE_DRAKE) 4.8 else 1.7,
            attackCooldown = 1.15,
            isBoss = false,
            lootTable = loot,
            goldDrop = (18 * clue.tier) to (32 * clue.tier),
            zoneId = clue.zoneId,
            interiorId = clue.interiorId,
            treasureAmbushId = ambushId,
        )
    }
    session.rebuildPartition(clue.zoneId)
    return ids
}

private data class GuardianSpec(
    val kind: EnemyKind,
    val name: String,
    val hp: Double,
    val dmg: Double,
    val speed: Double,
    val loot: List<String>,
)

fun onTreasureGuardianSlain(
    session: GameWorldSession,
    enemy: Enemy,
    callbacks: SimulationCallbacks? = null,
) {
    val ambushId = enemy.treasureAmbushId ?: return
    val ambush = session.pendingTreasureAmbushes.firstOrNull { it.id == ambushId } ?: return
    val zone = session.world[ambush.zoneId] ?: return
    val anyLeft = zone.enemies.any { !it.dead && it.treasureAmbushId == ambushId }
    if (anyLeft) return

    session.pendingTreasureAmbushes.removeAll { it.id == ambushId }
    val p = session.player
    val gear = getCartographyGearBonuses(p, ambush.zoneId)
    val loot = rollExpandedTreasureLoot(ambush.tier, ambush.zoneId, p, isDungeonOrChainFinale = true)

    session.groundLoot += GroundLoot(
        id = "trove_${System.nanoTime()}",
        x = ambush.chestX,
        y = ambush.chestY,
        gold = loot.gold,
        items = loot.items.toMutableList(),
        ttl = 240.0,
        pickupCooldown = 0.2,
        zoneId = ambush.zoneId,
        interiorId = ambush.interiorId,
    )

    p.treasureHuntsCompleted += 1
    gainSkill(session, SkillId.CARTOGRAPHY, (1.6 + ambush.tier * 0.5) * gear.cartoXpMult, null, callbacks)
    awardFame(session, 24 * ambush.tier, "clearing guardians of ${ambush.clueTitle}")
    sfx.chest()
    spawnParticles(session, ambush.chestX, ambush.chestY, "#fbbf24", 24, 3.4)
    spawnFloatingText(session, ambush.chestX, ambush.chestY - 1.45, "Master Trove Unsealed!", "#fbbf24", 2.2)
    setStatus(session, "Guardians defeated! Master Trove for \"${ambush.clueTitle}\" (+${loot.gold}g & ${loot.items.size} relics) unsealed!")
}

fun computeRealmExplorationSummary(
    session: GameWorldSession,
    zoneId: BiomeId,
): RealmExplorationSummary {
    val zone = session.world[zoneId]
    val meta = BIOME_META[zoneId]
    val grid = session.exploredByZone[zoneId]
    val totalTiles = MAP_SIZE * MAP_SIZE
    var exploredCount = 0
    if (grid != null) {
        for (row in grid) {
            for (cell in row) {
                if (cell) exploredCount += 1
            }
        }
    }
    // ~68% of map grid covers all reachable overworld zones cleanly without corner pixel-hunting
    val targetCoverageTiles = (totalTiles * 0.68).roundToInt().coerceAtLeast(1)
    val tilePct = ((exploredCount.toDouble() / targetCoverageTiles) * 100.0).roundToInt().coerceIn(0, 100)

    val lms = zone?.landmarks ?: emptyList()
    val lmDisc = lms.count { it.discovered }
    val lmTotal = lms.size

    val structs = zone?.buildings ?: emptyList()
    val stDisc = structs.count { it.discovered || it.id in session.player.discoveredStructures }
    val stTotal = structs.size

    val waystones = zone?.nodes?.filter { it.interiorId == null && it.kind == NodeKind.WAYSTONE } ?: emptyList()
    val wsAttuned = waystones.count { it.id in session.player.attunedWaystones }
    val wsTotal = waystones.size

    val tileRatio = (exploredCount.toDouble() / targetCoverageTiles).coerceIn(0.0, 1.0)
    val lmRatio = if (lmTotal > 0) lmDisc.toDouble() / lmTotal else 1.0
    val stRatio = if (stTotal > 0) stDisc.toDouble() / stTotal else 1.0
    val wsRatio = if (wsTotal > 0) wsAttuned.toDouble() / wsTotal else 1.0

    val completionPct = ((tileRatio * 0.45 + lmRatio * 0.25 + stRatio * 0.15 + wsRatio * 0.15) * 100.0)
        .roundToInt()
        .coerceIn(0, 100)

    val claimed = REALM_MILESTONE_TIERS.filter { milestoneKey(zoneId, it) in session.player.claimedRealmMilestones }
    val nextClaimable = REALM_MILESTONE_TIERS.firstOrNull { tier ->
        completionPct >= tier && milestoneKey(zoneId, tier) !in session.player.claimedRealmMilestones
    }

    return RealmExplorationSummary(
        zoneId = zoneId,
        realmName = meta?.name ?: zoneId.wire,
        accentHex = meta?.colorHex ?: "#c89b3c",
        exploredTiles = exploredCount,
        totalTiles = totalTiles,
        tilePct = tilePct,
        landmarksDiscovered = lmDisc,
        landmarksTotal = lmTotal,
        structuresDiscovered = stDisc,
        structuresTotal = stTotal,
        waystonesAttuned = wsAttuned,
        waystonesTotal = wsTotal,
        completionPct = completionPct,
        claimedTiers = claimed,
        nextClaimableTier = nextClaimable,
    )
}

fun claimRealmMilestone(
    session: GameWorldSession,
    zoneId: BiomeId,
    tierPct: Int,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    if (tierPct !in REALM_MILESTONE_TIERS) return false
    val p = session.player
    val key = milestoneKey(zoneId, tierPct)
    if (key in p.claimedRealmMilestones) {
        setStatus(session, "${biomeName(zoneId)} $tierPct% Milestone already claimed.")
        return false
    }
    val summary = computeRealmExplorationSummary(session, zoneId)
    if (summary.completionPct < tierPct) {
        setStatus(session, "Explore ${biomeName(zoneId)} to $tierPct% (currently ${summary.completionPct}%) to claim.")
        return false
    }

    val def = getRealmMilestoneReward(zoneId, tierPct)
    p.claimedRealmMilestones += key
    p.gold += def.gold
    def.itemRewards.forEach { (tpl, qty) ->
        addInventoryItem(session, createItemFromTemplate(tpl, qty))
    }
    def.unlocksRecipeId?.let { rid ->
        if (rid !in p.unlockedCartographerRecipes) p.unlockedCartographerRecipes += rid
    }
    val gear = getCartographyGearBonuses(p, zoneId)
    gainSkill(session, SkillId.CARTOGRAPHY, def.cartographyXp * gear.cartoXpMult, null, callbacks)
    awardFame(session, def.fame, "${def.title} ($tierPct%)")
    sfx.skillUp()
    spawnParticles(session, p.x, p.y, "#fbbf24", 22, 3.2)
    spawnFloatingText(session, p.x, p.y - 1.4, "Milestone: ${def.title}!", "#fbbf24", 2.2)
    setStatus(session, "Claimed ${def.title} ($tierPct%): +${def.gold}g, +${def.fame} Fame, ${def.perkSummary}!")
    syncEncumbranceStatus(session)
    return true
}

fun getAllRealmSummaries(session: GameWorldSession): List<RealmExplorationSummary> =
    BIOME_ORDER.map { computeRealmExplorationSummary(session, it) }
