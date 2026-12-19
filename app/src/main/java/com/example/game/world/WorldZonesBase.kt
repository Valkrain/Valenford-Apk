package com.example.game.world

import com.example.game.data.WorldRegistry
import com.example.game.model.*
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

const val MAP_SIZE = 380
val PLAYER_SPAWN: Pair<Int, Int> = 190 to 190

val BIOME_ORDER: List<BiomeId> = listOf(
    BiomeId.VALENFORD,
    BiomeId.WOODS,
    BiomeId.IRONCRAG,
    BiomeId.COAST,
    BiomeId.CALDERA,
    BiomeId.RUINS,
)

data class BiomeMeta(
    val name: String,
    val shortName: String,
    val danger: String,
    val colorHex: String,
)

val BIOME_META: Map<BiomeId, BiomeMeta> = mapOf(
    BiomeId.VALENFORD to BiomeMeta("Town of Valenford", "Valenford", "Sanctuary", "#c89b3c"),
    BiomeId.WOODS to BiomeMeta("Whispering Woods", "Woods", "Tier I", "#34d399"),
    BiomeId.IRONCRAG to BiomeMeta("Ironcrag Foothills", "Ironcrag", "Tier II", "#fbbf24"),
    BiomeId.COAST to BiomeMeta("Sunlit Coast", "Coast", "Tier I", "#38bdf8"),
    BiomeId.CALDERA to BiomeMeta("Ashen Caldera", "Caldera", "Tier III", "#fb923c"),
    BiomeId.RUINS to BiomeMeta("Haunted Ruins", "Ruins", "Tier IV", "#c084fc"),
)

internal class SeededRng(seed: Int) {
    private var s: Long = (seed % 2147483647L).let { if (it <= 0L) it + 2147483646L else it }

    fun next(): Double {
        s = (s * 16807L) % 2147483647L
        return (s - 1L).toDouble() / 2147483646.0
    }
}

internal enum class DungeonVariant { WATCHTOWER, CAVERN, CRYPT, SANCTUM }

internal fun createInteriorMap(
    width: Int,
    height: Int,
    floorTile: TileType,
    runnerTile: TileType?,
    biome: BiomeId,
): WorldMap {
    val cx = width / 2
    val tiles = Array(height) { y ->
        Array(width) { x ->
            val isBorder = x == 0 || y == 0 || x == width - 1 || y == height - 1
            val isExitDoor = y == height - 1 && x == cx
            when {
                isBorder && !isExitDoor -> TileType.WALL
                isExitDoor -> TileType.WOOD_FLOOR
                runnerTile != null && abs(x - cx) <= 1 && y in 2..(height - 2) -> runnerTile
                else -> floorTile
            }
        }
    }
    val biomes = Array(height) { Array(width) { biome } }
    return WorldMap(width, height, tiles, biomes)
}

internal fun createDungeonInteriorMap(
    biome: BiomeId,
    variant: DungeonVariant,
    secretOnEast: Boolean = true,
): WorldMap {
    if (variant == DungeonVariant.WATCHTOWER || variant == DungeonVariant.SANCTUM) {
        val width = 15
        val height = 15
        val floorTile = if (variant == DungeonVariant.WATCHTOWER) TileType.WOOD_FLOOR else TileType.RUINS_FLOOR
        val runnerTile = if (variant == DungeonVariant.WATCHTOWER) TileType.STONE else TileType.CARPET
        val map = createInteriorMap(width, height, floorTile, runnerTile, biome)
        val pillars = listOf(4 to 4, 10 to 4, 4 to 10, 10 to 10)
        for ((px, py) in pillars) {
            map.tiles[py][px] = TileType.WALL
        }
        if (variant == DungeonVariant.SANCTUM) {
            map.tiles[2][2] = TileType.WATER
            map.tiles[2][3] = TileType.WATER
            map.tiles[2][11] = TileType.WATER
            map.tiles[2][12] = TileType.WATER
        }
        return map
    }

    return createMultiChamberDungeonMap(biome, variant, secretOnEast)
}

internal fun createMinorSiteInteriorMap(
    biome: BiomeId,
    isRuin: Boolean,
    hasHiddenAlcove: Boolean,
): WorldMap {
    val floorTile = if (isRuin) TileType.RUINS_FLOOR else TileType.WOOD_FLOOR
    val runnerTile = if (isRuin) TileType.COBBLE else TileType.CARPET
    if (!hasHiddenAlcove) {
        val map = createInteriorMap(13, 13, floorTile, runnerTile, biome)
        if (isRuin) {
            map.tiles[5][2] = TileType.WALL
            map.tiles[5][10] = TileType.WALL
        }
        return map
    }

    val width = 15
    val height = 13
    val tiles = Array(height) { Array(width) { TileType.WALL } }
    val biomes = Array(height) { Array(width) { biome } }

    for (y in 1 until height - 1) {
        for (x in 1..10) {
            tiles[y][x] = if (abs(x - 7) <= 1 && y in 2..(height - 2)) runnerTile else floorTile
        }
    }
    // Exit doorway at (7, 12)
    tiles[12][7] = TileType.WOOD_FLOOR

    // Hidden alcove chamber behind x = 11 wall, breached through CRACKED_WALL at (11, 6)
    for (y in 4..8) {
        for (x in 12..13) {
            tiles[y][x] = runnerTile
        }
    }
    tiles[6][11] = floorTile // Occupied by CRACKED_WALL node

    if (isRuin) {
        tiles[5][2] = TileType.WALL
        tiles[5][9] = TileType.WALL
    }
    return WorldMap(width, height, tiles, biomes)
}

internal fun carveSecretEnclosure(
    tiles: Array<Array<TileType>>,
    cx: Int,
    cy: Int,
    floorTile: TileType,
    openingDir: PortalDirection,
) {
    val r = 7
    for (dy in -r..r) {
        for (dx in -r..r) {
            val tx = cx + dx
            val ty = cy + dy
            if (tx <= 2 || ty <= 2 || tx >= MAP_SIZE - 3 || ty >= MAP_SIZE - 3) continue
            val onPerimeter = abs(dx) == r || abs(dy) == r
            if (onPerimeter) {
                val isGap =
                    (openingDir == PortalDirection.N && dy == -r && abs(dx) <= 1) ||
                    (openingDir == PortalDirection.S && dy == r && abs(dx) <= 1) ||
                    (openingDir == PortalDirection.W && dx == -r && abs(dy) <= 1) ||
                    (openingDir == PortalDirection.E && dx == r && abs(dy) <= 1)
                tiles[ty][tx] = if (isGap) floorTile else TileType.WALL
            } else {
                tiles[ty][tx] = floorTile
            }
        }
    }
}

internal inline fun createBlankBiomeGrid(
    biome: BiomeId,
    rng: SeededRng,
    pickTile: (x: Int, y: Int, r: Double) -> TileType,
): Pair<Array<Array<TileType>>, Array<Array<BiomeId>>> {
    val tiles = Array(MAP_SIZE) { y ->
        Array(MAP_SIZE) { x -> pickTile(x, y, rng.next()) }
    }
    val biomes = Array(MAP_SIZE) { Array(MAP_SIZE) { biome } }
    return tiles to biomes
}

internal fun addBorderWalls(tiles: Array<Array<TileType>>) {
    for (i in 0 until MAP_SIZE) {
        tiles[0][i] = TileType.WALL
        tiles[MAP_SIZE - 1][i] = TileType.WALL
        tiles[i][0] = TileType.WALL
        tiles[i][MAP_SIZE - 1] = TileType.WALL
    }
}

internal fun carveWindingRoad(
    tiles: Array<Array<TileType>>,
    x0: Int,
    y0: Int,
    x1: Int,
    y1: Int,
    wobbleSeed: Double,
    roadTile: TileType = TileType.DIRT,
    roadMask: BooleanArray? = null,
) {
    val steps = max(abs(x1 - x0), abs(y1 - y0)) * 2
    if (steps <= 0) return
    val dx = (x1 - x0).toDouble()
    val dy = (y1 - y0).toDouble()
    val len = hypot(dx, dy).let { if (it == 0.0) 1.0 else it }
    val px = -dy / len
    val py = dx / len

    for (i in 0..steps) {
        val t = i.toDouble() / steps
        val envelope = sin(t * PI)
        val offset = sin(t * PI * 5.0 + wobbleSeed) * 3.5 * envelope
        val cx = (x0 + dx * t + px * offset).roundToInt()
        val cy = (y0 + dy * t + py * offset).roundToInt()
        for (oy in -1..1) {
            for (ox in -1..1) {
                if (abs(ox) + abs(oy) > 1) continue
                val tx = cx + ox
                val ty = cy + oy
                if (tx <= 0 || ty <= 0 || tx >= MAP_SIZE - 1 || ty >= MAP_SIZE - 1) continue
                tiles[ty][tx] = if (tiles[ty][tx] == TileType.WATER) TileType.BRIDGE else roadTile
                if (roadMask != null) {
                    roadMask[ty * MAP_SIZE + tx] = true
                }
            }
        }
    }
}

private val RANGED_ENEMY_KINDS = setOf(
    EnemyKind.BANDIT_ARCHER,
    EnemyKind.LICH_LORD,
    EnemyKind.CRYSTAL_FOX,
    EnemyKind.TIDE_DRAKE,
    EnemyKind.EMBER_SALAMANDER,
    EnemyKind.ASH_WYVERN,
)

internal class ZoneBuilder(
    val zoneId: BiomeId,
    val tiles: Array<Array<TileType>>,
    val biomes: Array<Array<BiomeId>>,
    val rng: SeededRng,
    private val roadMask: BooleanArray = BooleanArray(MAP_SIZE * MAP_SIZE),
) {
    val nodes = mutableListOf<WorldNode>()
    val npcs = mutableListOf<NPC>()
    val enemies = mutableListOf<Enemy>()
    val landmarks = mutableListOf<Landmark>()
    val buildings = mutableListOf<BuildingPortal>()
    val portals = mutableListOf<ZonePortal>()
    private val occupied = HashSet<Long>(16384)
    private val wildBufferMask = BooleanArray(MAP_SIZE * MAP_SIZE)

    private fun packKey(x: Int, y: Int): Long = (x.toLong() shl 16) or (y.toLong() and 0xFFFFL)

    fun markOcc(x: Double, y: Double) {
        occupied.add(packKey(x.roundToInt(), y.roundToInt()))
    }

    fun markOcc(x: Int, y: Int) {
        occupied.add(packKey(x, y))
    }

    fun markRoadTile(x: Int, y: Int) {
        if (x in 0 until MAP_SIZE && y in 0 until MAP_SIZE) {
            roadMask[y * MAP_SIZE + x] = true
        }
    }

    fun markWildResourceBuffer(cx: Int, cy: Int, radius: Int) {
        val x0 = max(0, cx - radius)
        val x1 = min(MAP_SIZE - 1, cx + radius)
        val y0 = max(0, cy - radius)
        val y1 = min(MAP_SIZE - 1, cy + radius)
        for (ty in y0..y1) {
            val rowOff = ty * MAP_SIZE
            for (tx in x0..x1) {
                wildBufferMask[rowOff + tx] = true
            }
        }
    }

    private fun isNearRoadOrPlaza(x: Int, y: Int, setback: Int = 2): Boolean {
        val x0 = max(0, x - setback)
        val x1 = min(MAP_SIZE - 1, x + setback)
        val y0 = max(0, y - setback)
        val y1 = min(MAP_SIZE - 1, y + setback)
        for (ty in y0..y1) {
            val rowOff = ty * MAP_SIZE
            val row = tiles[ty]
            for (tx in x0..x1) {
                if (roadMask[rowOff + tx]) return true
                val nt = row[tx]
                if (nt == TileType.COBBLE || nt == TileType.BRIDGE || nt == TileType.FORGE_FLOOR) {
                    return true
                }
            }
        }
        return false
    }

    fun isClear(x: Int, y: Int): Boolean {
        if (x <= 4 || y <= 4 || x >= MAP_SIZE - 5 || y >= MAP_SIZE - 5) return false
        val t = tiles[y][x]
        if (
            t == TileType.WALL ||
            t == TileType.WATER ||
            t == TileType.COBBLE ||
            t == TileType.FORGE_FLOOR ||
            t == TileType.BRIDGE ||
            t == TileType.DIRT
        ) return false
        if (occupied.contains(packKey(x, y))) return false
        if (wildBufferMask[y * MAP_SIZE + x]) return false
        if (isNearRoadOrPlaza(x, y, setback = 2)) return false
        return true
    }

    fun isTileFreeForDecor(x: Int, y: Int): Boolean {
        if (x <= 5 || y <= 5 || x >= MAP_SIZE - 6 || y >= MAP_SIZE - 6) return false
        val t = tiles[y][x]
        if (t == TileType.WALL || t == TileType.WATER) return false
        return !occupied.contains(packKey(x, y))
    }

    fun addPortal(p: ZonePortal) {
        portals += p
        val edgeStartX = when (p.direction) {
            PortalDirection.W -> 0
            PortalDirection.E -> p.x
            else -> p.x - 1
        }
        val edgeEndX = when (p.direction) {
            PortalDirection.E -> MAP_SIZE - 1
            PortalDirection.W -> p.x
            else -> p.x + 1
        }
        val edgeStartY = when (p.direction) {
            PortalDirection.N -> 0
            PortalDirection.S -> p.y
            else -> p.y - 1
        }
        val edgeEndY = when (p.direction) {
            PortalDirection.S -> MAP_SIZE - 1
            PortalDirection.N -> p.y
            else -> p.y + 1
        }
        for (ty in max(0, edgeStartY)..min(MAP_SIZE - 1, edgeEndY)) {
            for (tx in max(0, edgeStartX)..min(MAP_SIZE - 1, edgeEndX)) {
                tiles[ty][tx] = TileType.DIRT
                markOcc(tx, ty)
                markRoadTile(tx, ty)
            }
        }
        for (dy in -2..2) {
            for (dx in -2..2) {
                val tx = p.x + dx
                val ty = p.y + dy
                if (tx in 1 until (MAP_SIZE - 1) && ty in 1 until (MAP_SIZE - 1)) {
                    if (abs(dx) <= 1 && abs(dy) <= 1) {
                        tiles[ty][tx] = TileType.COBBLE
                    } else if (tiles[ty][tx] == TileType.WALL) {
                        tiles[ty][tx] = TileType.DIRT
                    }
                    markOcc(tx, ty)
                    markRoadTile(tx, ty)
                }
            }
        }
        markWildResourceBuffer(p.x, p.y, 4)
        val bxOff = if (p.direction == PortalDirection.N || p.direction == PortalDirection.S) 2 else 0
        val byOff = if (p.direction == PortalDirection.E || p.direction == PortalDirection.W) 2 else 0
        val spots = listOf((p.x - bxOff) to (p.y - byOff), (p.x + bxOff) to (p.y + byOff))
        spots.forEachIndexed { idx, (sx, sy) ->
            nodes += WorldNode(
                id = "lantern_${p.id}_$idx",
                kind = NodeKind.LANTERN,
                name = "Gate Brazier",
                x = sx.toDouble(),
                y = sy.toDouble(),
                hp = 999.0,
                maxHp = 999.0,
                biome = zoneId,
                blocksMovement = true,
            )
            markOcc(sx, sy)
        }
    }

    fun addBuilding(b: BuildingPortal) {
        buildings += b
        val fallbackTile = when (zoneId) {
            BiomeId.COAST -> TileType.SAND
            BiomeId.CALDERA, BiomeId.RUINS -> TileType.RUINS_FLOOR
            else -> TileType.DIRT
        }
        for (dy in -1..1) {
            for (dx in -1..1) {
                val tx = b.overworldX + dx
                val ty = b.overworldY + dy
                val cur = tiles.getOrNull(ty)?.getOrNull(tx)
                if (cur == TileType.WALL || cur == TileType.WATER) {
                    tiles[ty][tx] = fallbackTile
                }
                markOcc(tx, ty)
            }
        }
        markOcc(b.doorX, b.doorY)
        tiles.getOrNull(b.doorY)?.getOrNull(b.doorX)?.let { cur ->
            if (cur == TileType.WALL || cur == TileType.WATER) tiles[b.doorY][b.doorX] = TileType.DIRT
        }
        tiles.getOrNull(b.doorY + 1)?.getOrNull(b.doorX)?.let { cur ->
            if (cur == TileType.WALL || cur == TileType.WATER) tiles[b.doorY + 1][b.doorX] = TileType.DIRT
        }
        markOcc(b.doorX, b.doorY + 1)
        markRoadTile(b.doorX, b.doorY)
        markRoadTile(b.doorX, b.doorY + 1)
        if (b.isSecret) {
            markWildResourceBuffer(b.overworldX, b.overworldY, 2)
            markWildResourceBuffer(b.doorX, b.doorY, 2)
        } else {
            markWildResourceBuffer(b.overworldX, b.overworldY, 5)
            markWildResourceBuffer(b.doorX, b.doorY + 1, 5)
        }

        val iw = b.interiorMap.width
        val ih = b.interiorMap.height
        val leftBrazier = if (b.isDungeon) (iw / 2 - 2) to (ih - 3) else 2 to 3
        val rightBrazier = if (b.isDungeon) (iw / 2 + 2) to (ih - 3) else (iw - 3) to 3

        val leftTile = b.interiorMap.tiles.getOrNull(leftBrazier.second)?.getOrNull(leftBrazier.first)
        if (leftTile != null && leftTile != TileType.WALL && leftTile != TileType.WATER) {
            nodes += WorldNode(
                id = "brazier_${b.interiorId}_l",
                kind = NodeKind.LANTERN,
                name = if (b.isDungeon) "Dungeon Torch" else "Iron Brazier",
                x = leftBrazier.first.toDouble(),
                y = leftBrazier.second.toDouble(),
                hp = 999.0,
                maxHp = 999.0,
                biome = zoneId,
                blocksMovement = true,
                interiorId = b.interiorId,
            )
        }
        val rightTile = b.interiorMap.tiles.getOrNull(rightBrazier.second)?.getOrNull(rightBrazier.first)
        if (rightTile != null && rightTile != TileType.WALL && rightTile != TileType.WATER) {
            nodes += WorldNode(
                id = "brazier_${b.interiorId}_r",
                kind = NodeKind.LANTERN,
                name = if (b.isDungeon) "Dungeon Torch" else "Iron Brazier",
                x = rightBrazier.first.toDouble(),
                y = rightBrazier.second.toDouble(),
                hp = 999.0,
                maxHp = 999.0,
                biome = zoneId,
                blocksMovement = true,
                interiorId = b.interiorId,
            )
        }
    }

    private fun isTileWalkableForSpawn(sx: Double, sy: Double, interiorId: String?): Boolean {
        val tx = sx.roundToInt()
        val ty = sy.roundToInt()
        if (interiorId != null) {
            val host = buildings.firstOrNull { it.interiorId == interiorId } ?: return false
            if (tx <= 0 || ty <= 0 || tx >= host.interiorMap.width - 1 || ty >= host.interiorMap.height - 1) return false
            val t = host.interiorMap.tiles.getOrNull(ty)?.getOrNull(tx) ?: return false
            if (t == TileType.WALL || t == TileType.WATER) return false
            if (hypot(sx - host.exitDoorX, sy - host.exitDoorY) <= 3.2) return false
            return true
        }
        if (tx <= 3 || ty <= 3 || tx >= MAP_SIZE - 4 || ty >= MAP_SIZE - 4) return false
        val t = tiles.getOrNull(ty)?.getOrNull(tx) ?: return false
        if (t == TileType.WALL || t == TileType.WATER) return false
        for (b in buildings) {
            if (abs(sx - b.overworldX) <= 1.8 && abs(sy - b.overworldY) <= 1.8) return false
        }
        return true
    }

    private fun findSafeSpawn(x: Double, y: Double, interiorId: String?): Pair<Double, Double>? {
        if (isTileWalkableForSpawn(x, y, interiorId)) return x to y
        val maxR = if (interiorId != null) 4 else 6
        for (r in 1..maxR) {
            for (dy in -r..r) {
                for (dx in -r..r) {
                    if (abs(dx) != r && abs(dy) != r) continue
                    if (isTileWalkableForSpawn(x + dx, y + dy, interiorId)) return (x + dx) to (y + dy)
                }
            }
        }
        return null
    }

    fun spawnEnemy(
        kind: EnemyKind,
        name: String,
        x: Double,
        y: Double,
        hp: Double,
        damage: Double,
        speed: Double,
        lootTable: List<String>,
        goldDrop: Pair<Int, Int>,
        isBoss: Boolean = false,
        disposition: CreatureDisposition? = null,
        aggroRange: Double? = null,
        attackRange: Double? = null,
        wanderRadius: Double? = null,
        interiorId: String? = null,
        isElite: Boolean = false,
        eliteId: String? = null,
        eliteTitle: String? = null,
        customId: String? = null,
    ) {
        val spot = findSafeSpawn(x, y, interiorId) ?: return
        val (sx, sy) = spot
        val disp = disposition ?: CreatureDisposition.HOSTILE
        enemies += Enemy(
            id = customId ?: eliteId ?: "enemy_${zoneId.wire}_${enemies.size + 1}",
            kind = kind,
            name = name,
            disposition = disp,
            provoked = false,
            isElite = isElite,
            eliteId = eliteId,
            eliteTitle = eliteTitle,
            x = sx,
            y = sy,
            homeX = sx,
            homeY = sy,
            facing = if (rng.next() < 0.5) Direction.E else Direction.W,
            hp = hp,
            maxHp = hp,
            damage = damage,
            speed = speed,
            aggroRange = aggroRange ?: when {
                isBoss || isElite -> 9.5
                disp == CreatureDisposition.FRIENDLY -> 0.0
                else -> 6.5
            },
            attackRange = attackRange ?: if (kind in RANGED_ENEMY_KINDS) 5.2 else 1.45,
            attackCooldown = 0.0,
            isBoss = isBoss,
            lootTable = lootTable,
            goldDrop = goldDrop,
            walkCycle = rng.next() * PI * 2.0,
            aiState = AiState.IDLE,
            zoneId = zoneId,
            interiorId = interiorId,
            wanderRadius = wanderRadius ?: when (disp) {
                CreatureDisposition.FRIENDLY -> 5.5
                CreatureDisposition.NEUTRAL -> 4.8
                CreatureDisposition.HOSTILE -> 3.2
            },
            wanderTimer = rng.next() * 3.0,
        )
    }

    fun spawnFromRegistry(
        enemyDefId: String,
        x: Double? = null,
        y: Double? = null,
        interiorId: String? = null,
        wanderRadiusOverride: Double? = null,
    ) {
        val def = requireNotNull(WorldRegistry.enemy(enemyDefId)) {
            "Missing enemy definition in WorldRegistry: $enemyDefId"
        }
        spawnEnemy(
            kind = def.enemyKind,
            name = def.name,
            x = x ?: requireNotNull(def.defaultX) { "No defaultX for $enemyDefId" },
            y = y ?: requireNotNull(def.defaultY) { "No defaultY for $enemyDefId" },
            hp = def.baseStats.hp,
            damage = def.baseStats.damage,
            speed = def.baseStats.speed,
            lootTable = def.lootDropIds,
            goldDrop = def.xpOrCurrencyRewards.goldDrop,
            isBoss = def.baseStats.isBoss,
            disposition = def.baseStats.disposition,
            attackRange = def.baseStats.attackRange,
            wanderRadius = wanderRadiusOverride ?: def.baseStats.wanderRadius,
            interiorId = interiorId ?: def.interiorId,
            isElite = def.baseStats.isElite,
            eliteId = def.eliteId,
            eliteTitle = def.eliteTitle,
            customId = def.customId,
        )
    }

    fun spawnBeastFromRegistry(
        beastDefId: String,
        x: Double,
        y: Double,
        nameOverride: String? = null,
        interiorId: String? = null,
        wanderRadiusOverride: Double? = null,
        isBoss: Boolean = false,
    ) {
        val def = requireNotNull(WorldRegistry.beast(beastDefId)) {
            "Missing beast definition in WorldRegistry: $beastDefId"
        }
        spawnEnemy(
            kind = def.enemyKind,
            name = nameOverride ?: def.name,
            x = x,
            y = y,
            hp = def.baseStats.hp,
            damage = def.baseStats.damage,
            speed = def.baseStats.speed,
            lootTable = def.lootDropIds,
            goldDrop = def.goldDrop,
            isBoss = isBoss,
            disposition = def.baseStats.disposition,
            attackRange = def.baseStats.attackRange,
            wanderRadius = wanderRadiusOverride ?: def.baseStats.wanderRadius,
            interiorId = interiorId,
        )
    }

    fun build(): ZoneData = ZoneData(
        id = zoneId,
        name = BIOME_META.getValue(zoneId).name,
        map = WorldMap(MAP_SIZE, MAP_SIZE, tiles, biomes),
        nodes = nodes,
        npcs = npcs,
        enemies = enemies,
        landmarks = landmarks,
        buildings = buildings,
        portals = portals,
    )
}
