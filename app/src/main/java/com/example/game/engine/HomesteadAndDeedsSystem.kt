package com.example.game.engine

import com.example.game.audio.sfx
import com.example.game.data.*
import com.example.game.model.*
import com.example.game.world.createInteriorMap
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Dynamic multi-biome Homestead Deed placement, settlement exclusion validation,
 * estate relocation, tier upgrades, interior wing synchronization, and Grandmaster Deeds.
 */

fun isNaturalHomesteadGroundTile(tile: TileType): Boolean = when (tile) {
    TileType.GRASS,
    TileType.FOREST_FLOOR,
    TileType.DIRT,
    TileType.SAND,
    TileType.STONE,
    TileType.MOSS_STONE,
    TileType.RUINS_FLOOR -> true
    else -> false
}

fun isPlayerNearOwnHomestead(session: GameWorldSession, range: Double = 7.5): Boolean {
    val p = session.player
    if (session.currentInterior == "interior_homestead") return true
    val hz = p.homesteadZone ?: return false
    val hx = p.homesteadX ?: return false
    val hy = p.homesteadY ?: return false
    return p.homesteadTier >= 1 &&
        session.currentZone == hz &&
        hypot(p.x - hx.toDouble(), p.y - hy.toDouble()) <= range
}

fun hasPlacedHomestead(player: PlayerState): Boolean =
    player.homesteadTier >= 1 &&
        player.homesteadZone != null &&
        player.homesteadX != null &&
        player.homesteadY != null

/**
 * Backward-compatible migration for older saves that owned the removed fixed
 * Southeast Valenford homestead plot: preserves tier, style, colors, decor & wings,
 * safely moves the player outside if they saved inside `interior_homestead`, and
 * grants 1 complimentary Homestead Land Deed so they can place their estate anywhere.
 */
fun migrateLegacyHomesteadIfNeeded(session: GameWorldSession) {
    val p = session.player
    if (p.homesteadTier < 1 || hasPlacedHomestead(p)) return

    val alreadyHasDeed = p.inventory.any { it.templateId == HOMESTEAD_DEED_TEMPLATE_ID } ||
        p.bankItems.any { it.templateId == HOMESTEAD_DEED_TEMPLATE_ID }
    if (!alreadyHasDeed) {
        addInventoryItem(session, createItemFromTemplate(HOMESTEAD_DEED_TEMPLATE_ID, 1))
    }
    if (session.currentInterior == "interior_homestead") {
        session.currentInterior = null
        session.currentZone = BiomeId.VALENFORD
        p.x = 190.0
        p.y = 196.0
        p.targetX = null
        p.targetY = null
    }
    setStatus(
        session,
        "Homestead Rework: Your Tier ${p.homesteadTier} estate & wings were packed with a complimentary Homestead Land Deed — use it outdoors anywhere to claim your plot!",
    )
}

fun evaluateHomesteadPlacement(
    session: GameWorldSession,
    zone: ZoneData,
    centerX: Int,
    centerY: Int,
    isRelocation: Boolean,
    usesGoldRelocationFee: Boolean,
): HomesteadPlacementState {
    val r = HOMESTEAD_PLOT_RADIUS
    val side = r * 2 + 1
    val totalTiles = side * side
    val tileStates = MutableList(totalTiles) { false }

    if (session.currentInterior != null) {
        return HomesteadPlacementState(
            isRelocation = isRelocation,
            usesGoldRelocationFee = usesGoldRelocationFee,
            zoneId = zone.id,
            centerX = centerX,
            centerY = centerY,
            valid = false,
            clearTileCount = 0,
            requiredTileCount = totalTiles,
            statusReason = "Step outdoors to survey a homestead plot.",
            tileValidity = tileStates,
        )
    }

    val map = zone.map
    val borderMargin = 12
    var blockerReason: String? = null

    if (centerX !in borderMargin until (map.width - borderMargin) ||
        centerY !in borderMargin until (map.height - borderMargin)
    ) {
        blockerReason = "Too close to the realm border — move further inland."
    }

    // 1. Formal settlement large exclusion zones
    var nearestSettName: String? = null
    var nearestSettDist = 999
    var nearestSettReq = 0
    for (excl in FORMAL_SETTLEMENT_EXCLUSIONS) {
        if (excl.biome != zone.id) continue
        val dist = hypot(centerX - excl.x, centerY - excl.y)
        val distInt = dist.roundToInt()
        if (distInt < nearestSettDist) {
            nearestSettDist = distInt
            nearestSettName = excl.name
            nearestSettReq = excl.radius.roundToInt()
        }
        if (blockerReason == null && dist < excl.radius) {
            blockerReason = "Too close to ${excl.name} (${distInt}/${excl.radius.roundToInt()} tiles)"
        }
    }

    // 2. Other buildings, minor sites & dungeons
    if (blockerReason == null) {
        for (b in zone.buildings) {
            if (b.id == "bldg_homestead") continue
            val d = hypot((centerX - b.overworldX).toDouble(), (centerY - b.overworldY).toDouble())
            if (d < HOMESTEAD_LANDMARK_EXCLUSION_RADIUS) {
                blockerReason = "Too close to ${b.name} (${d.roundToInt()}/${HOMESTEAD_LANDMARK_EXCLUSION_RADIUS.roundToInt()} tiles)"
                break
            }
        }
    }

    // 3. Biome portals
    if (blockerReason == null) {
        for (portal in zone.portals) {
            val d = hypot((centerX - portal.x).toDouble(), (centerY - portal.y).toDouble())
            if (d < HOMESTEAD_LANDMARK_EXCLUSION_RADIUS) {
                blockerReason = "Too close to ${biomeName(portal.toZone)} border gate."
                break
            }
        }
    }

    // 4. Waystones, shrines, arena/rift totems & civic fixtures
    if (blockerReason == null) {
        for (n in zone.nodes) {
            if (n.interiorId != null || n.id.startsWith("homestead_plot_")) continue
            val isLandmark = when (n.kind) {
                NodeKind.WAYSTONE,
                NodeKind.SHRINE,
                NodeKind.FESTIVAL_SHRINE,
                NodeKind.ARENA_TOTEM,
                NodeKind.RIFT_OBELISK,
                NodeKind.BOUNTY_BOARD,
                NodeKind.CARAVAN_WAGON,
                NodeKind.BANK_CHEST,
                NodeKind.ANVIL_FORGE -> true
                else -> false
            }
            if (isLandmark && hypot(centerX - n.x, centerY - n.y) < 12.0) {
                blockerReason = "Too close to ${n.name} (12 tiles clearance required)."
                break
            }
        }
    }

    // 5. NPC clearance inside the plot footprint
    if (blockerReason == null) {
        val blockedNpc = zone.npcs.firstOrNull { npc ->
            npc.interiorId == null && !npc.dead &&
                abs(npc.x - centerX) <= (r + 1.5) && abs(npc.y - centerY) <= (r + 1.5)
        }
        if (blockedNpc != null) {
            blockerReason = "Too close to ${blockedNpc.name}."
        }
    }

    // 6. Per-tile 9x9 natural empty ground check
    // Gather nearby overworld nodes once so the 81-tile loop stays fast
    val nearbyNodes = zone.nodes.filter { n ->
        n.interiorId == null &&
            !n.id.startsWith("homestead_plot_") &&
            n.respawnTimer <= 0.0 &&
            abs(n.x - centerX) <= (r + 1.5) &&
            abs(n.y - centerY) <= (r + 1.5) &&
            (n.blocksMovement || isResourceNodeKind(n.kind) ||
                n.kind == NodeKind.TREASURE_CHEST || n.kind == NodeKind.SUPPLY_CHEST)
    }

    var clearCount = 0
    var terrainBlocked = 0
    var nodeBlocked = 0
    for (dy in -r..r) {
        val ty = centerY + dy
        for (dx in -r..r) {
            val tx = centerX + dx
            val idx = (dy + r) * side + (dx + r)
            val inBounds = tx in 2 until (map.width - 2) && ty in 2 until (map.height - 2)
            val groundOk = inBounds && isNaturalHomesteadGroundTile(map.tiles[ty][tx])
            if (!groundOk) {
                terrainBlocked++
                tileStates[idx] = false
                continue
            }
            val hitNode = nearbyNodes.any { abs(it.x - tx) <= 0.85 && abs(it.y - ty) <= 0.85 }
            if (hitNode) {
                nodeBlocked++
                tileStates[idx] = false
                continue
            }
            val outsideGlobalExclusion = blockerReason == null
            tileStates[idx] = outsideGlobalExclusion
            clearCount++
        }
    }

    val valid = blockerReason == null && clearCount == totalTiles
    val reason = when {
        valid -> "$clearCount/$totalTiles Clear Ground — Ready to Claim!"
        blockerReason != null -> blockerReason
        terrainBlocked > 0 && nodeBlocked > 0 -> "Blocked by water, cliffs, roads, or obstacles (${totalTiles - clearCount} tiles)."
        terrainBlocked > 0 -> "Requires $totalTiles clear natural ground tiles ($clearCount/$totalTiles open)."
        else -> "Clear trees, rocks, or structures from plot ($clearCount/$totalTiles empty)."
    }

    return HomesteadPlacementState(
        isRelocation = isRelocation,
        usesGoldRelocationFee = usesGoldRelocationFee,
        zoneId = zone.id,
        centerX = centerX,
        centerY = centerY,
        valid = valid,
        clearTileCount = clearCount,
        requiredTileCount = totalTiles,
        statusReason = reason,
        nearestSettlementName = nearestSettName,
        nearestSettlementDist = nearestSettDist,
        nearestSettlementReq = nearestSettReq,
        tileValidity = tileStates,
    )
}

fun beginHomesteadPlacementMode(
    session: GameWorldSession,
    isRelocation: Boolean = false,
    usesGoldRelocationFee: Boolean = false,
): Boolean {
    val p = session.player
    if (p.isDead) {
        setStatus(session, "Spirits cannot stake a homestead claim — resurrect first.")
        return false
    }
    if (session.currentInterior != null) {
        setStatus(session, "Step outdoors into the open world to survey a homestead plot.")
        return false
    }
    if (session.activeArenaSession != null || session.activeRiftTrial != null) {
        setStatus(session, "Cannot survey a homestead plot during an active trial.")
        return false
    }

    val relocating = isRelocation || hasPlacedHomestead(p)
    if (usesGoldRelocationFee) {
        if (!hasPlacedHomestead(p)) {
            setStatus(session, "You must own an active homestead before paying a relocation fee.")
            return false
        }
        if (p.gold < HOMESTEAD_RELOCATION_GOLD_FEE) {
            setStatus(session, "Relocating by charter requires ${HOMESTEAD_RELOCATION_GOLD_FEE}g (or a Homestead Land Deed).")
            return false
        }
    } else {
        if (getInventoryResourceQty(p, HOMESTEAD_DEED_TEMPLATE_ID) < 1) {
            setStatus(session, "Requires a Homestead Land Deed in your Pack (craft via Field Craft or purchase from Mayor Aldric III).")
            return false
        }
    }

    val (fx, fy) = directionToUnitVector(p.facing)
    val cx = (p.x + fx * 5.0).roundToInt()
    val cy = (p.y + fy * 5.0).roundToInt()
    val eval = evaluateHomesteadPlacement(
        session = session,
        zone = session.getZone(),
        centerX = cx,
        centerY = cy,
        isRelocation = relocating,
        usesGoldRelocationFee = usesGoldRelocationFee,
    )
    session.activeHomesteadPlacement = eval
    sfx.click()
    setStatus(
        session,
        if (relocating) "Relocation Survey active — walk to an open 9x9 clearing and tap Claim Plot."
        else "Homestead Survey active — walk to an open 9x9 clearing outside settlements and tap Claim Plot.",
    )
    return true
}

fun updateHomesteadPlacementPreview(session: GameWorldSession) {
    val cur = session.activeHomesteadPlacement ?: return
    val p = session.player
    if (p.isDead || session.currentInterior != null ||
        session.activeArenaSession != null || session.activeRiftTrial != null
    ) {
        session.activeHomesteadPlacement = null
        return
    }
    val (fx, fy) = directionToUnitVector(p.facing)
    val cx = (p.x + fx * 5.0).roundToInt()
    val cy = (p.y + fy * 5.0).roundToInt()
    if (cur.zoneId == session.currentZone && cur.centerX == cx && cur.centerY == cy) {
        return
    }
    session.activeHomesteadPlacement = evaluateHomesteadPlacement(
        session = session,
        zone = session.getZone(),
        centerX = cx,
        centerY = cy,
        isRelocation = cur.isRelocation,
        usesGoldRelocationFee = cur.usesGoldRelocationFee,
    )
}

fun cancelHomesteadPlacementMode(
    session: GameWorldSession,
    message: String = "Homestead survey cancelled — your deed remains safely in your pack.",
) {
    if (session.activeHomesteadPlacement != null) {
        session.activeHomesteadPlacement = null
        sfx.click()
        setStatus(session, message)
    }
}

fun confirmHomesteadPlacement(
    session: GameWorldSession,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val cur = session.activeHomesteadPlacement ?: return false
    val p = session.player
    val zone = session.getZone()
    val eval = evaluateHomesteadPlacement(
        session = session,
        zone = zone,
        centerX = cur.centerX,
        centerY = cur.centerY,
        isRelocation = cur.isRelocation,
        usesGoldRelocationFee = cur.usesGoldRelocationFee,
    )
    session.activeHomesteadPlacement = eval
    if (!eval.valid) {
        sfx.click()
        setStatus(session, "Cannot claim plot here: ${eval.statusReason}")
        return false
    }

    if (cur.usesGoldRelocationFee) {
        if (p.gold < HOMESTEAD_RELOCATION_GOLD_FEE) {
            setStatus(session, "Need ${HOMESTEAD_RELOCATION_GOLD_FEE}g to pay the Relocation Charter fee.")
            return false
        }
        p.gold -= HOMESTEAD_RELOCATION_GOLD_FEE
    } else {
        if (consumeInventoryQty(p, HOMESTEAD_DEED_TEMPLATE_ID, 1) < 1) {
            setStatus(session, "Homestead Land Deed not found in your Pack.")
            session.activeHomesteadPlacement = null
            return false
        }
    }

    val wasFirstClaim = p.homesteadTier < 1
    p.homesteadZone = zone.id
    p.homesteadX = eval.centerX
    p.homesteadY = eval.centerY
    if (wasFirstClaim) {
        p.homesteadTier = 1
    }

    session.activeHomesteadPlacement = null
    syncHomesteadPlotAndInterior(session)

    // Gently keep player & companions clear of the newly raised structure core
    if (abs(p.x - eval.centerX) <= 2.2 && abs(p.y - eval.centerY) <= 2.2) {
        p.x = eval.centerX.toDouble()
        p.y = (eval.centerY + 3.4).coerceAtMost((zone.map.height - 4).toDouble())
        p.targetX = null
        p.targetY = null
    }
    getActiveCompanions(p).forEachIndexed { idx, comp ->
        if (abs(comp.x - eval.centerX) <= 2.5 && abs(comp.y - eval.centerY) <= 2.5) {
            comp.x = eval.centerX + if (idx == 0) -1.6 else 1.6
            comp.y = eval.centerY + 3.4
        }
    }

    val fameGain = if (wasFirstClaim) 35 else 10
    awardFame(session, fameGain, if (wasFirstClaim) "claiming a Homestead Plot" else "relocating Homestead")
    if (wasFirstClaim) {
        p.reputation += 6
        gainSkill(session, SkillId.SURVIVAL, 1.5, null, callbacks)
    }

    sfx.skillUp()
    spawnParticles(session, eval.centerX.toDouble(), eval.centerY.toDouble(), "#fbbf24", 28, 3.6)
    spawnFloatingText(
        session,
        eval.centerX.toDouble(),
        eval.centerY - 1.5,
        if (cur.isRelocation && !wasFirstClaim) "HOMESTEAD RELOCATED!" else "HOMESTEAD CLAIMED!",
        "#fbbf24",
        2.4,
    )
    val label = if (cur.isRelocation && !wasFirstClaim) "Relocated" else "Claimed"
    setStatus(
        session,
        "$label your Homestead in ${biomeName(zone.id)} (${eval.centerX}, ${eval.centerY})! Inspect the Architect Sign to expand & customize.",
    )
    return true
}

/**
 * Dynamically synchronizes the player's claimed homestead building, yard props,
 * and `interior_homestead` room across whichever biome they claimed with a Deed.
 */
fun syncHomesteadPlotAndInterior(session: GameWorldSession) {
    val p = session.player
    val dirtyZones = mutableSetOf<BiomeId>()

    // 1. Purge any previous homestead building/nodes across all 6 realms
    for ((zId, zone) in session.world) {
        val removedBldg = zone.buildings.removeAll { it.id == "bldg_homestead" }
        val removedNodes = zone.nodes.removeAll {
            it.id.startsWith("homestead_plot_") || it.interiorId == "interior_homestead"
        }
        if (removedBldg || removedNodes) {
            dirtyZones += zId
        }
    }

    // 2. If the player has claimed a plot, spawn it dynamically at (homesteadX, homesteadY)
    val targetBiome = p.homesteadZone
    val hx = p.homesteadX
    val hy = p.homesteadY
    if (p.homesteadTier >= 1 && targetBiome != null && hx != null && hy != null) {
        val zone = session.world[targetBiome]
        if (zone != null) {
            val bldgName = when {
                p.homesteadTier >= 3 -> "Grand ${biomeName(targetBiome)} Manor"
                p.homesteadTier == 2 -> "${biomeName(targetBiome)} Timber Cottage"
                else -> "Wayfarer Camp"
            }
            val bldgKind = if (p.homesteadTier >= 3) BuildingKind.MANOR else BuildingKind.COTTAGE

            // Clear small decorative ground clutter inside the new yard footprint
            zone.nodes.removeAll { n ->
                n.interiorId == null &&
                    isDecorativeNodeKind(n.kind) &&
                    abs(n.x - hx) <= 4.2 &&
                    abs(n.y - hy) <= 4.2
            }

            zone.buildings += BuildingPortal(
                id = "bldg_homestead",
                name = bldgName,
                subtitle = "${biomeName(targetBiome)} Private Estate",
                kind = bldgKind,
                interiorId = "interior_homestead",
                zoneId = targetBiome,
                overworldX = hx,
                overworldY = hy,
                doorX = hx,
                doorY = hy + 2,
                interiorMap = createInteriorMap(13, 13, TileType.WOOD_FLOOR, TileType.CARPET, targetBiome),
                spawnX = 6.0,
                spawnY = 10.2,
                exitDoorX = 6.0,
                exitDoorY = 12.0,
                ambientRgb = Triple(168, 146, 120),
                discovered = true,
            )

            // Architect sign beside the plot entrance
            val signLabel = when {
                p.homesteadTier >= 3 -> "Manor Architect Sign"
                p.homesteadTier == 2 -> "Cottage Architect Sign"
                else -> "Camp Architect Sign"
            }
            zone.nodes += WorldNode(
                id = "homestead_plot_deed_sign",
                kind = NodeKind.HOMESTEAD_DEED_SIGN,
                name = signLabel,
                x = hx - 2.2,
                y = hy + 2.6,
                hp = 999.0,
                maxHp = 999.0,
                biome = targetBiome,
                blocksMovement = false,
            )

            if (p.homesteadTier == 1) {
                zone.nodes += WorldNode(
                    id = "homestead_plot_camp_fire",
                    kind = NodeKind.CAMPFIRE,
                    name = "Camp Hearth Firepit",
                    x = hx + 1.6,
                    y = hy + 2.4,
                    hp = 999.0,
                    maxHp = 999.0,
                    biome = targetBiome,
                    blocksMovement = false,
                )
                zone.nodes += WorldNode(
                    id = "homestead_plot_camp_bed",
                    kind = NodeKind.REST_BED,
                    name = "Camp Canvas Bedroll",
                    x = hx - 0.6,
                    y = hy + 0.8,
                    hp = 999.0,
                    maxHp = 999.0,
                    biome = targetBiome,
                    blocksMovement = false,
                )
                zone.nodes += WorldNode(
                    id = "homestead_plot_camp_stash",
                    kind = NodeKind.BANK_CHEST,
                    name = "Camp Pack Stash",
                    x = hx + 2.6,
                    y = hy + 0.8,
                    hp = 999.0,
                    maxHp = 999.0,
                    biome = targetBiome,
                    blocksMovement = false,
                )
            }

            // Unlocked yard decor around the plot
            if ("lantern" in p.campDecorUnlocked) {
                zone.nodes += WorldNode(
                    id = "homestead_plot_decor_lantern",
                    kind = NodeKind.LANTERN,
                    name = "Brass Yard Lantern",
                    x = hx + 2.8,
                    y = hy + 2.6,
                    hp = 999.0,
                    maxHp = 999.0,
                    biome = targetBiome,
                    blocksMovement = false,
                )
            }
            if ("planter" in p.campDecorUnlocked) {
                zone.nodes += WorldNode(
                    id = "homestead_plot_decor_planter",
                    kind = NodeKind.DECOR_FLOWERBED,
                    name = "Moonleaf Planter Box",
                    x = hx - 2.2,
                    y = hy + 0.2,
                    hp = 999.0,
                    maxHp = 999.0,
                    biome = targetBiome,
                    blocksMovement = false,
                )
            }
            if ("bench" in p.campDecorUnlocked) {
                zone.nodes += WorldNode(
                    id = "homestead_plot_decor_bench",
                    kind = NodeKind.DECOR_BENCH,
                    name = "Carved Timber Bench",
                    x = hx + 3.4,
                    y = hy + 1.4,
                    hp = 999.0,
                    maxHp = 999.0,
                    biome = targetBiome,
                    blocksMovement = false,
                )
            }
            if ("barrels" in p.campDecorUnlocked) {
                zone.nodes += WorldNode(
                    id = "homestead_plot_decor_barrels",
                    kind = NodeKind.DECOR_BARRELS,
                    name = "Supply Casks",
                    x = hx - 2.4,
                    y = hy - 1.0,
                    hp = 999.0,
                    maxHp = 999.0,
                    biome = targetBiome,
                    blocksMovement = false,
                )
            }
            if ("banner" in p.campDecorUnlocked) {
                zone.nodes += WorldNode(
                    id = "homestead_plot_decor_banner",
                    kind = NodeKind.DECOR_SIGNPOST,
                    name = "Heraldic Pennant",
                    x = hx + 3.5,
                    y = hy - 0.6,
                    hp = 999.0,
                    maxHp = 999.0,
                    biome = targetBiome,
                    blocksMovement = false,
                )
            }

            // Interior nodes for Tier 2+ walk-in Cottage / Grand Manor
            zone.nodes += WorldNode(
                id = "homestead_int_bed",
                kind = NodeKind.REST_BED,
                name = if (p.homesteadTier >= 3) "Master Canopy Bed" else "Cottage Feather Bed",
                x = 2.6,
                y = 3.0,
                hp = 999.0,
                maxHp = 999.0,
                biome = targetBiome,
                interiorId = "interior_homestead",
                blocksMovement = false,
            )
            zone.nodes += WorldNode(
                id = "homestead_int_architect",
                kind = NodeKind.HOMESTEAD_DEED_SIGN,
                name = "Architect's Blueprint Desk",
                x = 7.0,
                y = 2.6,
                hp = 999.0,
                maxHp = 999.0,
                biome = targetBiome,
                interiorId = "interior_homestead",
                blocksMovement = false,
            )
            zone.nodes += WorldNode(
                id = "homestead_int_lantern",
                kind = NodeKind.LANTERN,
                name = "Homestead Hearth Brazier",
                x = 10.6,
                y = 3.0,
                hp = 999.0,
                maxHp = 999.0,
                biome = targetBiome,
                interiorId = "interior_homestead",
                blocksMovement = false,
            )
            if (HomesteadWing.HEARTH.wire in p.homesteadUpgrades) {
                zone.nodes += WorldNode(
                    id = "homestead_int_hearth",
                    kind = NodeKind.COOKING_HEARTH,
                    name = "Homestead Hearth & Oven",
                    x = 11.2,
                    y = 5.4,
                    hp = 999.0,
                    maxHp = 999.0,
                    biome = targetBiome,
                    interiorId = "interior_homestead",
                    blocksMovement = false,
                )
            }
            if (HomesteadWing.ALCHEMY.wire in p.homesteadUpgrades) {
                zone.nodes += WorldNode(
                    id = "homestead_int_alchemy",
                    kind = NodeKind.ALCHEMY_TABLE,
                    name = "Private Alchemist Study",
                    x = 2.6,
                    y = 6.2,
                    hp = 999.0,
                    maxHp = 999.0,
                    biome = targetBiome,
                    interiorId = "interior_homestead",
                    blocksMovement = false,
                )
                zone.nodes += WorldNode(
                    id = "homestead_int_basin",
                    kind = NodeKind.WATER_BASIN,
                    name = "Spring Cistern Basin",
                    x = 4.6,
                    y = 2.6,
                    hp = 999.0,
                    maxHp = 999.0,
                    biome = targetBiome,
                    interiorId = "interior_homestead",
                    blocksMovement = false,
                )
            }
            if (HomesteadWing.FORGE.wire in p.homesteadUpgrades) {
                zone.nodes += WorldNode(
                    id = "homestead_int_forge",
                    kind = NodeKind.ANVIL_FORGE,
                    name = "Homestead Master Anvil",
                    x = 11.2,
                    y = 7.6,
                    hp = 999.0,
                    maxHp = 999.0,
                    biome = targetBiome,
                    interiorId = "interior_homestead",
                    blocksMovement = false,
                )
                zone.nodes += WorldNode(
                    id = "homestead_int_bench",
                    kind = NodeKind.CRAFTING_BENCH,
                    name = "Artisan Joinery Bench",
                    x = 9.0,
                    y = 7.6,
                    hp = 999.0,
                    maxHp = 999.0,
                    biome = targetBiome,
                    interiorId = "interior_homestead",
                    blocksMovement = false,
                )
            }
            if (HomesteadWing.TROPHY_VAULT.wire in p.homesteadUpgrades) {
                zone.nodes += WorldNode(
                    id = "homestead_int_bank",
                    kind = NodeKind.BANK_CHEST,
                    name = "Private Vault Chest",
                    x = 5.2,
                    y = 7.6,
                    hp = 999.0,
                    maxHp = 999.0,
                    biome = targetBiome,
                    interiorId = "interior_homestead",
                    blocksMovement = false,
                )
                zone.nodes += WorldNode(
                    id = "homestead_int_trophy_rack",
                    kind = NodeKind.HOMESTEAD_TROPHY_RACK,
                    name = "Hall of Boss Trophies",
                    x = 9.0,
                    y = 2.6,
                    hp = 999.0,
                    maxHp = 999.0,
                    biome = targetBiome,
                    interiorId = "interior_homestead",
                    blocksMovement = false,
                )
            }
            if (HomesteadWing.COMPANION_GARDEN.wire in p.homesteadUpgrades) {
                zone.nodes += WorldNode(
                    id = "homestead_int_bookcase",
                    kind = NodeKind.BOOKSHELF,
                    name = "Estate Study & Codex",
                    x = 2.6,
                    y = 8.4,
                    hp = 999.0,
                    maxHp = 999.0,
                    biome = targetBiome,
                    interiorId = "interior_homestead",
                    loreBookId = "book_valenford_founding",
                    blocksMovement = false,
                )
            }

            dirtyZones += targetBiome
        }
    }

    for (zId in dirtyZones) {
        session.rebuildBlockedNodeGridsForZone(zId)
        session.rebuildPartition(zId)
        session.minimapArgbByZone.remove(zId)
    }
    if (dirtyZones.isNotEmpty()) {
        session.worldTileChunkDirty = true
        session.minimapNeedsRebuild = true
    }
}

fun claimOrUpgradeHomesteadTier(
    session: GameWorldSession,
    useCrafting: Boolean,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val p = session.player
    if (!hasPlacedHomestead(p)) {
        setStatus(
            session,
            "Acquire a Homestead Land Deed (craft via Field Craft or buy for 100,000g+ from Mayor Aldric III) and use it outdoors to claim your plot first!",
        )
        return false
    }
    val nextTier = (p.homesteadTier + 1).coerceIn(2, 3)
    if (p.homesteadTier >= 3) {
        setStatus(session, "Your Grand Manor is already at maximum architectural tier!")
        return false
    }
    val cost = HOMESTEAD_TIER_COSTS[nextTier] ?: return false

    if (useCrafting) {
        val sk = p.skills[cost.requiredSkill] ?: 0.0
        if (sk < cost.minSkill) {
            setStatus(session, "Crafting ${cost.title} requires ${getSkillDisplayName(cost.requiredSkill)} ${cost.minSkill.toInt()}+ (currently ${sk.toInt()}).")
            return false
        }
        val allowBank = true
        for (req in cost.craftMaterials) {
            if (getAvailableResourceQty(p, req.templateId, allowBank) < req.quantity) {
                setStatus(session, "Missing materials: need ${req.quantity}x ${getItemDisplayName(req.templateId)}.")
                return false
            }
        }
        for (req in cost.craftMaterials) {
            consumeCraftingResourceQty(p, req.templateId, req.quantity, allowBank)
        }
        gainSkill(session, cost.requiredSkill, 1.8 + nextTier * 0.6, cost.minSkill, callbacks)
    } else {
        if (p.gold < cost.goldCost) {
            setStatus(session, "Need ${cost.goldCost}g to commission ${cost.title} (or switch to Craft Materials).")
            return false
        }
        p.gold -= cost.goldCost
    }

    p.homesteadTier = nextTier
    if (nextTier == 2 && p.houseMaterial.minTier > 2) {
        p.houseMaterial = HouseMaterial.TIMBER_THATCH
    }
    syncHomesteadPlotAndInterior(session)
    awardFame(session, nextTier * 20, cost.title)
    p.reputation += nextTier * 4
    sfx.skillUp()
    spawnParticles(session, p.x, p.y, "#fbbf24", 24, 3.2)
    spawnFloatingText(session, p.x, p.y - 1.5, "${cost.title}!", "#fbbf24", 2.2)
    setStatus(session, "${cost.title} complete! Customize style, colors & decor anytime from your Homestead Architect.")
    return true
}

fun customizeHomesteadVisuals(
    session: GameWorldSession,
    campStyle: CampStyle? = null,
    houseMaterial: HouseMaterial? = null,
    primaryColor: String? = null,
    roofColor: String? = null,
    accentColor: String? = null,
) {
    val p = session.player
    if (!hasPlacedHomestead(p)) {
        setStatus(session, "Claim a plot with a Homestead Land Deed first before customizing its appearance.")
        return
    }
    campStyle?.let { p.campStyle = it }
    houseMaterial?.let { mat ->
        if (p.homesteadTier >= mat.minTier) {
            p.houseMaterial = mat
        } else {
            setStatus(session, "${mat.label} requires Homestead Tier ${mat.minTier} (Grand Manor).")
            return
        }
    }
    primaryColor?.let { p.homesteadPrimaryColor = it }
    roofColor?.let { p.homesteadRoofColor = it }
    accentColor?.let { p.homesteadAccentColor = it }
    session.worldTileChunkDirty = true
    session.minimapNeedsRebuild = true
    sfx.click()
    setStatus(session, "Updated Homestead visual style and pigment palette!")
}

fun unlockCampDecorOption(
    session: GameWorldSession,
    decorId: String,
    useCrafting: Boolean,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val p = session.player
    if (!hasPlacedHomestead(p)) {
        setStatus(session, "Claim a plot with a Homestead Land Deed first before placing yard decor.")
        return false
    }
    if (decorId in p.campDecorUnlocked) {
        setStatus(session, "That yard decor is already placed on your plot.")
        return false
    }
    val def = CAMP_DECOR_OPTIONS.firstOrNull { it.id == decorId } ?: return false
    if (useCrafting) {
        val allowBank = true
        for (req in def.craftItems) {
            if (getAvailableResourceQty(p, req.templateId, allowBank) < req.quantity) {
                setStatus(session, "Need ${req.quantity}x ${getItemDisplayName(req.templateId)} to craft ${def.label}.")
                return false
            }
        }
        for (req in def.craftItems) {
            consumeCraftingResourceQty(p, req.templateId, req.quantity, allowBank)
        }
        gainSkill(session, SkillId.LUMBERJACKING, 0.75, null, callbacks)
    } else {
        if (p.gold < def.goldCost) {
            setStatus(session, "Need ${def.goldCost}g for ${def.label}.")
            return false
        }
        p.gold -= def.goldCost
    }
    p.campDecorUnlocked += def.id
    syncHomesteadPlotAndInterior(session)
    sfx.forge()
    setStatus(session, "Placed ${def.label} in your homestead yard!")
    return true
}

fun buildHomesteadWing(
    session: GameWorldSession,
    wing: HomesteadWing,
    useCrafting: Boolean,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val p = session.player
    if (!hasPlacedHomestead(p)) {
        setStatus(session, "Claim a Homestead plot outdoors with a Homestead Land Deed first!")
        return false
    }
    if (p.homesteadTier < wing.minTier) {
        setStatus(session, "${wing.label} requires Homestead Tier ${wing.minTier} (${if (wing.minTier >= 3) "Grand Manor" else "Timber Cottage"}). Expand your camp first!")
        return false
    }
    if (wing.wire in p.homesteadUpgrades) {
        setStatus(session, "${wing.label} is already built.")
        return false
    }
    val def = HOMESTEAD_UPGRADE_DEFS.firstOrNull { it.wing == wing } ?: return false
    if (useCrafting) {
        val sk = p.skills[def.craftSkill] ?: 0.0
        if (sk < def.minSkill) {
            setStatus(session, "Crafting ${wing.label} requires ${getSkillDisplayName(def.craftSkill)} ${def.minSkill.toInt()}+.")
            return false
        }
        for (req in def.craftMaterials) {
            if (getAvailableResourceQty(p, req.templateId, true) < req.quantity) {
                setStatus(session, "Need ${req.quantity}x ${getItemDisplayName(req.templateId)} for ${wing.label}.")
                return false
            }
        }
        for (req in def.craftMaterials) {
            consumeCraftingResourceQty(p, req.templateId, req.quantity, true)
        }
        gainSkill(session, def.craftSkill, 1.5, def.minSkill, callbacks)
    } else {
        if (p.gold < def.goldCost) {
            setStatus(session, "Need ${def.goldCost}g to build ${wing.label}.")
            return false
        }
        p.gold -= def.goldCost
    }

    p.homesteadUpgrades += wing.wire
    syncHomesteadPlotAndInterior(session)
    awardFame(session, 18, "building ${wing.label}")
    sfx.skillUp()
    spawnFloatingText(session, p.x, p.y - 1.4, "Built: ${wing.label}!", "#34d399", 2.0)
    setStatus(session, "Constructed ${wing.label} inside your Homestead!")
    return true
}

fun restAtPlayerHomestead(
    session: GameWorldSession,
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player
    p.hp = p.maxHp
    p.mp = p.maxMp
    p.stamina = p.maxStamina
    p.hunger = min(100.0, max(p.hunger, if (HomesteadWing.HEARTH.wire in p.homesteadUpgrades) 100.0 else 85.0))
    p.hydration = min(100.0, max(p.hydration, 88.0))
    p.rest = 100.0
    p.exposureWet = 0.0
    p.exposureCold = 0.0
    p.exposureHeat = 0.0

    p.activeBuffs.removeAll { it.kind == BuffKind.HOMESTEAD_COMFORT }
    val tier = p.homesteadTier.coerceAtLeast(1)
    p.activeBuffs += TimedBuff(
        id = "buff_homestead_comfort",
        kind = BuffKind.HOMESTEAD_COMFORT,
        label = if (tier >= 3) "Grand Manor Rest" else if (tier == 2) "Hearth & Timber Rest" else "Camp Hearth Rest",
        color = "#fb923c",
        remainingSec = 360.0 + tier * 90.0,
        durationSec = 360.0 + tier * 90.0,
        summary = "+${8 + tier * 4} Max HP, +15% Stam/Mana Regen & +${10 + tier * 5}% Gather/XP (${(6 + tier * 1.5).toInt()}m)",
    )

    if (HomesteadWing.COMPANION_GARDEN.wire in p.homesteadUpgrades) {
        for (c in p.companions) {
            c.hp = c.maxHp
        }
    }

    sfx.heal()
    spawnParticles(session, p.x, p.y, "#fb923c", 16, 2.5)
    spawnFloatingText(session, p.x, p.y - 1.35, "Home Rested!", "#fb923c", 1.8)
    val zoneLabel = p.homesteadZone?.let { biomeName(it) } ?: "private"
    setStatus(session, "Rested soundly at your $zoneLabel homestead — full vitals & Homestead Comfort buff!")
}

fun claimHeroicDeed(
    session: GameWorldSession,
    deedId: String,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val p = session.player
    if (deedId in p.claimedDeeds) return false
    val entry = evaluateHeroicDeeds(session).firstOrNull { it.def.id == deedId } ?: return false
    if (!entry.completed) {
        setStatus(session, "${entry.def.title} is not yet complete (${entry.progress}/${entry.def.goal}).")
        return false
    }

    p.claimedDeeds += deedId
    p.gold += entry.def.rewardGold
    p.reputation += entry.def.rewardRep
    awardFame(session, entry.def.rewardFame, "completing Deed: ${entry.def.title}")
    sfx.skillUp()
    spawnParticles(session, p.x, p.y, entry.def.accentHex, 20, 2.8)
    spawnFloatingText(session, p.x, p.y - 1.5, "Deed Claimed: ${entry.def.title}!", entry.def.accentHex, 2.0)
    setStatus(
        session,
        "Grandmaster Deed Claimed: ${entry.def.title} (+${entry.def.rewardGold}g, +${entry.def.rewardFame} Fame, Passive: ${entry.def.perkSummary})!",
    )
    return true
}
