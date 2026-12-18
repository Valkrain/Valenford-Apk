package com.example.game.engine

import android.graphics.Color
import com.example.game.data.*
import com.example.game.model.*
import com.example.game.storage.LoadedSaveBundle
import com.example.game.storage.SaveRepository
import com.example.game.world.BIOME_META
import com.example.game.world.BIOME_ORDER
import com.example.game.world.MAP_SIZE
import com.example.game.world.PLAYER_SPAWN
import com.example.game.world.generateWorld
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class ZoneScenePartition(
    val overworldNodes: List<WorldNode>,
    val interiorNodes: Map<String, List<WorldNode>>,
    val overworldNpcs: List<NPC>,
    val interiorNpcs: Map<String, List<NPC>>,
    val overworldEnemies: List<Enemy>,
    val interiorEnemies: Map<String, List<Enemy>>,
)

data class CachedAmbientSound(
    var kind: EnemyKind,
    var name: String,
    var x: Double,
    var y: Double,
    var dist: Double,
)

class GameWorldSession(
    var world: MutableMap<BiomeId, ZoneData> = mutableMapOf(),
    var player: PlayerState = createFreshPlayer(
        CharacterAppearance(
            name = "Alden",
            origin = CharacterOrigin.WARRIOR,
            gender = CharacterGender.MALE,
            skinColor = "#dfb08c",
            hairStyle = HairStyle.SHORT,
            hairColor = "#6b4226",
        ),
    ),
    var currentZone: BiomeId = BiomeId.VALENFORD,
    var currentInterior: String? = null,
    var overworldReturnPos: Pair<Double, Double> = PLAYER_SPAWN.first.toDouble() to PLAYER_SPAWN.second.toDouble(),
    var quests: MutableList<QuestProgress> = createInitialQuests(),
    var economy: EconomyState = createInitialEconomy(),
    val particles: MutableList<Particle> = mutableListOf(),
    val floatingTexts: MutableList<FloatingText> = mutableListOf(),
    val projectiles: MutableList<Projectile> = mutableListOf(),
    val groundTelegraphs: MutableList<GroundTelegraph> = mutableListOf(),
    val groundLoot: MutableList<GroundLoot> = mutableListOf(),
    val corpses: MutableList<PlayerCorpse> = mutableListOf(),
    val exploredByZone: MutableMap<BiomeId, Array<BooleanArray>> = SaveRepository.createEmptyExploredByZone(),
    val exploredRleCache: MutableMap<BiomeId, String> = mutableMapOf(),
    val openedChests: MutableSet<String> = mutableSetOf(),
    var timeOfDay: Double = 0.36,
    var worldTimeSec: Double = 0.0,
    var dayCount: Int = 1,
    var weather: WeatherKind = WeatherKind.CLEAR,
    var weatherTimer: Double = 140.0,
    var cameraZoom: Double = 1.0,
    var cameraRot: Int = 0,
    var lockedEnemyId: String? = null,
    var statusMessage: String = "Welcome to Valenford! Tap to move, chop/mine nearby resources, or speak with Master Torin.",
    var statusAge: Double = 0.0,
    var autoMarchActive: Boolean = false,
    var autoGatherTargetNodeId: String? = null,
    var bufferedAttack: Boolean = false,
    var isHoldingAttack: Boolean = false,
    var dodgeTapReady: Boolean = false,
    var dodgeTapX: Double = 0.0,
    var dodgeTapY: Double = 0.0,
    var stepAccumulator: Double = 0.0,
    var walkXpAccumulator: Double = 0.0,
    var lastRevealX: Int = -999,
    var lastRevealY: Int = -999,
    var lastRevealZone: BiomeId? = null,
    var minimapNeedsRebuild: Boolean = true,
    var worldTileChunkDirty: Boolean = true,
    var nearestNpcDist: Double = 999.0,
    var closestAmbientEnemy: CachedAmbientSound? = null,
    var lastAmbientBarkAt: Long = 0L,
    var lastAmbientCreatureAt: Long = 0L,
    var lastRandomEventDay: Int = 0,
    var randomEventAttemptedDay: Int = 0,
    var scheduledEventTod: Double = -1.0,
    var lastCartographyEventDay: Int = 0,
    var lastSurveyFindAt: Long = 0L,
    var survivalWarnAt: Long = 0L,
    var weatherHazardWarnAt: Long = 0L,
    var weatherHazardTick: Double = 0.0,
    var offzoneRespawnTick: Double = 0.0,
    var keenScentTimer: Double = 1.2,
    var guardShiftSpawned: Boolean = false,
    // Fishing session state
    var fishingPhase: String = "idle", // "idle" | "waiting" | "bite"
    var fishingTimer: Double = 0.0,
    var fishingSpotX: Double = 0.0,
    var fishingSpotY: Double = 0.0,
    var fishingWaterTileX: Int = 0,
    var fishingWaterTileY: Int = 0,
    var fishingZone: BiomeId = BiomeId.VALENFORD,
    var fishingBiteWindow: Double = 0.0,
    // Multi-step taming ritual state
    var activeTaming: ActiveTamingSession? = null,
    // Gathering streak & interactive lockpicking state
    var gatherStreak: Int = 0,
    var gatherStreakTimer: Double = 0.0,
    var activeLockpick: LockpickSessionState? = null,
    var activeTavernDice: TavernDiceSessionState? = null,
    // Pass 2 endgame trials, roadside event & dynamic homestead placement session state
    var activeArenaSession: ArenaSessionState? = null,
    var activeRiftTrial: RiftTrialSessionState? = null,
    var activeRoadsideEvent: RoadsideEventState? = null,
    var activeHomesteadPlacement: HomesteadPlacementState? = null,
    // Subterfuge, Stealth, Pickpocketing & Watch Confrontation session state
    var isSneaking: Boolean = false,
    var stealthVisibility: Double = 0.0,
    var stealthEyeState: StealthEyeState = StealthEyeState.HIDDEN,
    var stealthSmokeTimerSec: Double = 0.0,
    var stealthXpTickSec: Double = 0.0,
    var activePickpocket: PickpocketSessionState? = null,
    var activeWatchConfrontation: WatchConfrontationState? = null,
    var lastRoadsideEventDay: Int = 0,
    var lastFestivalSeasonAnnounced: Season? = null,
    // Cartography active ambushes & Spyglass visual pulse rings
    val pendingTreasureAmbushes: MutableList<PendingTreasureAmbush> = mutableListOf(),
    val spyglassPulses: MutableList<SpyglassPulseEffect> = mutableListOf(),
    // Gatherer Sense radar pulse rings & active node highlight window
    val gathererSensePulses: MutableList<GathererSensePulse> = mutableListOf(),
    var gathererSenseHighlightTimer: Double = 0.0,
    var gathererSenseRadius: Double = 18.0,
    // Dungeon encounters, Artificer constructs, Aether Ward & Living World state
    val dungeonEncounterCooldowns: MutableMap<String, Int> = mutableMapOf(),
    var activeConstructTimer: Double = 0.0,
    var activeConstructCooldown: Double = 0.0,
    var activeConstructName: String? = null,
    var activeAetherWardShield: Double = 0.0,
    var activeAetherWardMax: Double = 0.0,
    var activeAetherWardTimer: Double = 0.0,
    var lastTravelerRefreshDay: Int = -1,
    var lastTravelerRefreshBiome: BiomeId? = null,
    // Dynamic soundtrack hysteresis & boss phase tracking
    var combatMusicTimer: Double = 0.0,
    var activeBossPhase: Int = 0,
    // Day/night NPC schedule announcement tracker
    var lastScheduleSheltered: Boolean? = null,
    // Expansion Phases A–D transient runtime state
    var activeAnomaly: ActiveWorldAnomaly? = null,
    var anomalyCheckCooldownSec: Double = 36.0,
    val anomalySpawnedNodeIds: MutableList<String> = mutableListOf(),
    val overheadBarks: MutableList<OverheadBark> = mutableListOf(),
    val barkCooldownByEntity: MutableMap<String, Long> = mutableMapOf(),
    var lastGlobalBarkAtMs: Long = 0L,
    var barkTickTimerSec: Double = 4.5,
    var lastBellChimeDay: Int = 0,
    var lastBiomeThoughtZone: BiomeId? = null,
    // Cached partitions & collision grids per zone
    val partitions: MutableMap<BiomeId, ZoneScenePartition> = mutableMapOf(),
    val blockedOverworldGrids: MutableMap<BiomeId, ByteArray> = mutableMapOf(),
    val blockedInteriorGrids: MutableMap<String, Pair<Int, ByteArray>> = mutableMapOf(),
    val minimapArgbByZone: MutableMap<BiomeId, IntArray> = mutableMapOf(),
) {
    fun ensureWorldLoaded() {
        if (world.isEmpty()) {
            world = generateWorld().toMutableMap()
            world.values.forEach { rollPristineNodesForZone(it) }
            ensureLoreShrinesInSession(this)
            migrateLegacyHomesteadIfNeeded(this)
            syncHomesteadPlotAndInterior(this)
            syncTravelingNpcsForActiveZone(this)
        }
    }

    fun getZone(): ZoneData {
        ensureWorldLoaded()
        return world.getValue(currentZone)
    }

    fun rebuildPartition(zoneId: BiomeId = currentZone) {
        ensureWorldLoaded()
        val zone = world.getValue(zoneId)
        partitions[zoneId] = buildScenePartition(zone)
        rebuildBlockedNodeGridsForZone(zoneId)
    }

    fun rebuildBlockedNodeGridsForZone(zoneId: BiomeId = currentZone) {
        ensureWorldLoaded()
        val zone = world.getValue(zoneId)
        val overGrid = ByteArray(zone.map.width * zone.map.height)
        for (n in zone.nodes) {
            if (!n.blocksMovement || n.respawnTimer > 0.0 || n.interiorId != null) continue
            val gx = n.x.roundToInt()
            val gy = n.y.roundToInt()
            if (gx in 0 until zone.map.width && gy in 0 until zone.map.height) {
                overGrid[gy * zone.map.width + gx] = 1
            }
        }
        blockedOverworldGrids[zoneId] = overGrid

        for (b in zone.buildings) {
            val bw = b.interiorMap.width
            val bh = b.interiorMap.height
            val bGrid = ByteArray(bw * bh)
            for (n in zone.nodes) {
                if (!n.blocksMovement || n.respawnTimer > 0.0 || n.interiorId != b.interiorId) continue
                val gx = n.x.roundToInt()
                val gy = n.y.roundToInt()
                if (gx in 0 until bw && gy in 0 until bh) {
                    bGrid[gy * bw + gx] = 1
                }
            }
            blockedInteriorGrids[b.interiorId] = bw to bGrid
        }
    }

    fun getPartition(zoneId: BiomeId = currentZone): ZoneScenePartition {
        ensureWorldLoaded()
        return partitions[zoneId] ?: buildScenePartition(world.getValue(zoneId)).also {
            partitions[zoneId] = it
            rebuildBlockedNodeGridsForZone(zoneId)
        }
    }

    fun getActiveNodes(): List<WorldNode> {
        val part = getPartition()
        val intId = currentInterior
        return if (intId != null) part.interiorNodes[intId] ?: emptyList() else part.overworldNodes
    }

    fun getActiveNpcs(): List<NPC> {
        val part = getPartition()
        val intId = currentInterior
        return if (intId != null) part.interiorNpcs[intId] ?: emptyList() else part.overworldNpcs
    }

    fun getActiveEnemies(): List<Enemy> {
        val part = getPartition()
        val intId = currentInterior
        return if (intId != null) part.interiorEnemies[intId] ?: emptyList() else part.overworldEnemies
    }

    fun getActiveMap(): WorldMap {
        val zone = getZone()
        val intId = currentInterior ?: return zone.map
        return zone.buildings.firstOrNull { it.interiorId == intId }?.interiorMap ?: zone.map
    }

    fun getCurrentBuilding(): BuildingPortal? {
        val intId = currentInterior ?: return null
        return getZone().buildings.firstOrNull { it.interiorId == intId }
    }

    fun getOrCreateMinimapBuffer(zoneId: BiomeId = currentZone): IntArray {
        ensureWorldLoaded()
        return minimapArgbByZone[zoneId] ?: buildZoneMinimapTerrain(world.getValue(zoneId)).also {
            minimapArgbByZone[zoneId] = it
        }
    }
}

val MINIMAP_TILE_COLOR_INT: Map<TileType, Int> = mapOf(
    TileType.GRASS to Color.rgb(61, 94, 55),
    TileType.FOREST_FLOOR to Color.rgb(38, 64, 38),
    TileType.DIRT to Color.rgb(122, 90, 61),
    TileType.COBBLE to Color.rgb(99, 104, 115),
    TileType.FORGE_FLOOR to Color.rgb(122, 69, 54),
    TileType.STONE to Color.rgb(85, 89, 97),
    TileType.RUINS_FLOOR to Color.rgb(50, 55, 66),
    TileType.WATER to Color.rgb(43, 93, 130),
    TileType.SAND to Color.rgb(184, 154, 100),
    TileType.BRIDGE to Color.rgb(141, 91, 52),
    TileType.WOOD_FLOOR to Color.rgb(124, 88, 56),
    TileType.CARPET to Color.rgb(139, 38, 53),
    TileType.CHECKER_FLOOR to Color.rgb(120, 129, 145),
    TileType.MOSAIC_FLOOR to Color.rgb(69, 82, 114),
    TileType.MOSS_STONE to Color.rgb(66, 82, 68),
    TileType.WALL to Color.rgb(31, 34, 41),
)

fun buildZoneMinimapTerrain(zone: ZoneData): IntArray {
    val w = zone.map.width
    val h = zone.map.height
    val pixels = IntArray(w * h)
    for (y in 0 until h) {
        val row = zone.map.tiles[y]
        val offset = y * w
        for (x in 0 until w) {
            pixels[offset + x] = MINIMAP_TILE_COLOR_INT[row[x]] ?: Color.rgb(61, 94, 55)
        }
    }
    return pixels
}

fun buildScenePartition(zone: ZoneData): ZoneScenePartition {
    val overworldNodes = mutableListOf<WorldNode>()
    val interiorNodes = mutableMapOf<String, MutableList<WorldNode>>()
    for (n in zone.nodes) {
        val intId = n.interiorId
        if (intId != null) {
            interiorNodes.getOrPut(intId) { mutableListOf() }.add(n)
        } else {
            overworldNodes.add(n)
        }
    }

    val overworldNpcs = mutableListOf<NPC>()
    val interiorNpcs = mutableMapOf<String, MutableList<NPC>>()
    for (npc in zone.npcs) {
        val intId = npc.interiorId
        if (intId != null) {
            interiorNpcs.getOrPut(intId) { mutableListOf() }.add(npc)
        } else {
            overworldNpcs.add(npc)
        }
    }

    val overworldEnemies = mutableListOf<Enemy>()
    val interiorEnemies = mutableMapOf<String, MutableList<Enemy>>()
    for (en in zone.enemies) {
        val intId = en.interiorId
        if (intId != null) {
            interiorEnemies.getOrPut(intId) { mutableListOf() }.add(en)
        } else {
            overworldEnemies.add(en)
        }
    }

    return ZoneScenePartition(
        overworldNodes = overworldNodes,
        interiorNodes = interiorNodes,
        overworldNpcs = overworldNpcs,
        interiorNpcs = interiorNpcs,
        overworldEnemies = overworldEnemies,
        interiorEnemies = interiorEnemies,
    )
}

fun getCreatureLevel(enemy: Enemy): Int {
    var base = max(1, ((enemy.maxHp + enemy.damage * 2.5) / 10.0).roundToInt())
    if (enemy.isElite) base += 3
    if (enemy.isBoss) base += 5
    return min(50, base)
}

fun createInitialEconomy(): EconomyState {
    val first = MARKET_EVENTS.first()
    return EconomyState(
        supplyDemand = mutableMapOf(),
        activeEvent = MarketEvent(
            id = first.id,
            title = first.title,
            description = first.description,
            modifiers = first.modifiers,
            remainingSec = DAY_CYCLE_SECONDS,
        ),
        tickTimer = 0.0,
    )
}

fun createFreshPlayer(
    appearance: CharacterAppearance,
    difficulty: DifficultyMode = DifficultyMode.CLASSIC,
): PlayerState {
    val normalizedAppearance = appearance.copy(origin = normalizeOriginToCurrent(appearance.origin))
    val loadout = createStarterLoadout(normalizedAppearance)
    val starterSkills = SkillId.entries.associateWith { 0.0 }.toMutableMap()
    for ((k, v) in loadout.skills) {
        starterSkills[k] = v
    }
    val starterXp = SkillId.entries.associateWith { 0.0 }.toMutableMap()
    val tacticsVal = starterSkills[SkillId.TACTICS] ?: 0.0
    val maxStam = 100.0 + (tacticsVal * 0.6).toInt()
    val startKnown = getStarterKnownSpells(normalizedAppearance)
    val startActive = if (SpellId.ARCANE_BOLT in startKnown) SpellId.ARCANE_BOLT else SpellId.SPARK_DART

    val player = PlayerState(
        x = PLAYER_SPAWN.first.toDouble(),
        y = PLAYER_SPAWN.second.toDouble(),
        facing = Direction.S,
        hp = 100.0,
        maxHp = 100.0,
        mp = 50.0,
        maxMp = 50.0,
        stamina = maxStam,
        maxStamina = maxStam,
        gold = 65,
        difficulty = difficulty,
        appearance = normalizedAppearance,
        skills = starterSkills,
        skillXp = starterXp,
        equipment = loadout.equipment,
        altWeapon = null,
        altOffhand = null,
        inventory = loadout.inventory,
        bankItems = mutableListOf(
            createItemFromTemplate("iron_ingot", 4),
            createItemFromTemplate("oak_timber", 5),
            createItemFromTemplate("healing_potion", 2),
        ),
        saddlebagTier = 0,
        activeBuffs = mutableListOf(),
        fishingStats = createInitialFishingStats(),
        contracts = mutableListOf(),
        kills = 0,
        itemsForged = 0,
        reputation = 0,
        fame = 0,
        isDead = false,
        hunger = 100.0,
        hydration = 100.0,
        rest = 100.0,
        companions = mutableListOf(),
        encounteredCreatures = mutableListOf(),
        knownRumors = mutableListOf(),
        knownChronicles = mutableListOf(),
        discoveredRealms = mutableListOf(),
        metNpcs = mutableListOf(),
        knownSpells = startKnown,
        activeSpellId = startActive,
        pinnedSpells = startKnown.take(4).toMutableList(),
        treasureClues = mutableListOf(),
        discoveredStructures = mutableListOf(),
        attunedWaystones = mutableListOf("waystone_valenford_west"),
        customWaypoint = null,
        defeatedElites = mutableListOf(),
        defeatedBosses = mutableListOf(),
    )
    normalizePlayerEquipment(player)
    return player
}

fun applyLoadedSaveToSession(session: GameWorldSession, bundle: LoadedSaveBundle) {
    session.world = generateWorld().toMutableMap()
    session.gatherStreak = 0
    session.gatherStreakTimer = 0.0
    session.activeLockpick = null
    session.activeTavernDice = null
    session.player = bundle.player
    session.currentZone = bundle.currentZone
    session.currentInterior = bundle.currentInterior
    session.overworldReturnPos = bundle.overworldReturnPos
    session.quests = bundle.quests
    session.economy = bundle.economy
    session.corpses.clear()
    session.corpses.addAll(bundle.corpses)
    session.groundLoot.clear()
    session.groundLoot.addAll(bundle.groundLoot)
    session.particles.clear()
    session.floatingTexts.clear()
    session.projectiles.clear()

    session.exploredByZone.clear()
    session.exploredByZone.putAll(bundle.exploredByZone)
    session.exploredRleCache.clear()
    session.exploredRleCache.putAll(bundle.exploredRleCache)

    session.openedChests.clear()
    session.openedChests.addAll(bundle.openedChests)

    for (zoneId in BIOME_ORDER) {
        val zone = session.world.getValue(zoneId)
        for (lm in zone.landmarks) {
            bundle.landmarkDiscoveredById[lm.id]?.let { lm.discovered = it }
        }
        val depletedMap = bundle.depletedNodesByBiome[zoneId] ?: emptyMap()
        val pristineSet = bundle.pristineNodesByBiome[zoneId] ?: emptySet()
        val knownSet = bundle.knownResourceNodesByBiome[zoneId] ?: emptySet()
        val activeIter = zone.nodes.iterator()
        while (activeIter.hasNext()) {
            val n = activeIter.next()
            if ((n.kind == NodeKind.TREASURE_CHEST || n.kind == NodeKind.SUPPLY_CHEST) && n.id in bundle.openedChests) {
                activeIter.remove()
                continue
            }
            val savedTimer = depletedMap[n.id]
            if (savedTimer != null && savedTimer > 0.0) {
                n.hp = 0.0
                n.respawnTimer = savedTimer
                n.isPristine = false
            } else if (isGatherableResourceKind(n.kind)) {
                if (bundle.hasResourceBonusState && n.id in knownSet) {
                    n.isPristine = n.id in pristineSet
                } else {
                    rollPristineOnRespawn(n, bundle.player)
                }
            }
        }
    }

    session.timeOfDay = bundle.timeOfDay
    session.dayCount = bundle.dayCount
    session.weather = bundle.weather
    session.cameraZoom = bundle.cameraZoom
    session.cameraRot = bundle.cameraRot
    session.lastRandomEventDay = bundle.lastRandomEventDay
    session.randomEventAttemptedDay = bundle.randomEventAttemptedDay
    session.scheduledEventTod = bundle.scheduledEventTod
    session.lastCartographyEventDay = bundle.lastCartographyEventDay
    session.dungeonEncounterCooldowns.clear()
    session.dungeonEncounterCooldowns.putAll(bundle.dungeonEncounterCooldowns)
    session.activeConstructTimer = 0.0
    session.activeConstructCooldown = 0.0
    session.activeConstructName = null
    session.activeAetherWardShield = 0.0
    session.activeAetherWardMax = 0.0
    session.activeAetherWardTimer = 0.0
    session.lastTravelerRefreshDay = -1
    session.lastTravelerRefreshBiome = null
    session.lockedEnemyId = null
    session.fishingPhase = "idle"
    session.activeTaming = null
    session.activeArenaSession = null
    session.activeRiftTrial = null
    session.activeRoadsideEvent = null
    session.lastRoadsideEventDay = 0
    session.lastFestivalSeasonAnnounced = null
    session.partitions.clear()
    session.blockedOverworldGrids.clear()
    session.blockedInteriorGrids.clear()
    session.minimapArgbByZone.clear()
    session.minimapNeedsRebuild = true
    session.worldTileChunkDirty = true
    session.lastRevealX = -999
    session.lastRevealY = -999
    session.lastRevealZone = null

    if (session.currentInterior == null) {
        val zone = session.world.getValue(session.currentZone)
        val grid = session.exploredByZone[session.currentZone]
        if (grid != null) {
            revealAround(
                zone = zone,
                exploredGrid = grid,
                cx = session.player.x.roundToInt(),
                cy = session.player.y.roundToInt(),
                radius = getCartographyRevealRadius(session.player.skills[SkillId.CARTOGRAPHY] ?: 0.0),
            )
            session.lastRevealX = session.player.x.roundToInt()
            session.lastRevealY = session.player.y.roundToInt()
            session.lastRevealZone = session.currentZone
        }
    }
    applyPersistedDungeonStates(session)
    ensureLoreShrinesInSession(session)
    syncHomesteadPlotAndInterior(session)
    syncTravelingNpcsForActiveZone(session)
    session.rebuildPartition(session.currentZone)
}

fun findRestFood(player: PlayerState): GameItem? {
    val order = listOf(
        "angler_crown_chowder",
        "valenford_hearth_pie",
        "elderwood_venison_stew",
        "sunlit_saffron_bisque",
        "caldera_cinder_chili",
        "cooked_steak_herb",
        "harbor_chowder",
        "seared_fillet",
        "trail_rations",
        "hearth_bread",
        "roasted_venison",
        "wild_berries",
    )
    for (tid in order) {
        val found = player.inventory.firstOrNull { it.templateId == tid && it.quantity > 0 }
        if (found != null) return found
    }
    return player.inventory.firstOrNull { (it.restoreFood ?: 0) > 0 && it.quantity > 0 }
}

fun findRestKindling(player: PlayerState): GameItem? {
    val oak = player.inventory.firstOrNull { it.templateId == "oak_timber" && it.quantity > 0 }
    if (oak != null) return oak
    return player.inventory.firstOrNull { it.templateId == "yew_timber" && it.quantity > 0 }
}

fun isNearFreshWater(session: GameWorldSession, px: Double, py: Double, range: Double = 3.2): Boolean {
    val map = session.getActiveMap()
    val r = kotlin.math.ceil(range).toInt()
    val cx = px.roundToInt()
    val cy = py.roundToInt()
    for (dy in -r..r) {
        for (dx in -r..r) {
            val tx = cx + dx
            val ty = cy + dy
            if (tx !in 0 until map.width || ty !in 0 until map.height) continue
            if (map.tiles[ty][tx] == TileType.WATER && hypot(tx - px, ty - py) <= range) {
                return true
            }
        }
    }
    return false
}

fun isWalkableInMap(
    session: GameWorldSession,
    map: WorldMap,
    x: Double,
    y: Double,
    interiorId: String?,
): Boolean {
    val tx = x.roundToInt()
    val ty = y.roundToInt()
    if (tx < 0 || ty < 0 || tx >= map.width || ty >= map.height) return false
    val tile = map.tiles[ty][tx]
    if (tile == TileType.WALL || tile == TileType.WATER) return false

    if (interiorId != null) {
        val gridPair = session.blockedInteriorGrids[interiorId]
        if (gridPair != null) {
            val (w, grid) = gridPair
            if (tx < w && grid[ty * w + tx].toInt() == 1) return false
        }
        return true
    }

    val overGrid = session.blockedOverworldGrids[session.currentZone]
    if (overGrid != null) {
        if (overGrid[ty * map.width + tx].toInt() == 1) return false
    }

    val zone = session.getZone()
    for (b in zone.buildings) {
        if (abs(tx - b.overworldX) <= 1 && abs(ty - b.overworldY) <= 1) {
            if (!(tx == b.doorX && ty == b.doorY)) return false
        }
    }
    return true
}

fun isWalkableForEnemy(
    session: GameWorldSession,
    map: WorldMap,
    x: Double,
    y: Double,
    zone: ZoneData,
    interiorId: String?,
): Boolean {
    val tx = x.roundToInt()
    val ty = y.roundToInt()
    if (tx < 0 || ty < 0 || tx >= map.width || ty >= map.height) return false
    val tile = map.tiles[ty][tx]
    if (tile == TileType.WALL || tile == TileType.WATER) return false

    if (interiorId == null) {
        for (b in zone.buildings) {
            if (abs(tx - b.overworldX) <= 1 && abs(ty - b.overworldY) <= 1) return false
        }
        val overGrid = session.blockedOverworldGrids[zone.id]
        if (overGrid != null && overGrid[ty * map.width + tx].toInt() == 1) return false
    } else {
        val bGrid = session.blockedInteriorGrids[interiorId]
        if (bGrid != null && tx < bGrid.first && bGrid.second[ty * bGrid.first + tx].toInt() == 1) return false
    }
    return true
}

fun getFacingDistanceDiscount(facing: Direction, playerX: Double, playerY: Double, targetX: Double, targetY: Double): Double {
    val dx = targetX - playerX
    val dy = targetY - playerY
    val len = hypot(dx, dy)
    if (len < 0.1) return 0.0
    val fx = when (facing) { Direction.E -> 1.0; Direction.W -> -1.0; else -> 0.0 }
    val fy = when (facing) { Direction.S -> 1.0; Direction.N -> -1.0; else -> 0.0 }
    val dot = (dx / len) * fx + (dy / len) * fy
    return dot * 0.45
}

fun findClosestNpcInRange(session: GameWorldSession, maxRange: Double): NPC? {
    var best: NPC? = null
    var bestScore = Double.POSITIVE_INFINITY
    val p = session.player
    for (n in session.getActiveNpcs()) {
        if (n.dead) continue
        val dist = hypot(n.x - p.x, n.y - p.y)
        if (dist <= maxRange) {
            val score = dist - getFacingDistanceDiscount(p.facing, p.x, p.y, n.x, n.y)
            if (score < bestScore) {
                bestScore = score
                best = n
            }
        }
    }
    return best
}

fun findClosestNodeInRange(
    session: GameWorldSession,
    maxRange: Double,
    predicate: (WorldNode) -> Boolean,
): WorldNode? {
    var best: WorldNode? = null
    var bestScore = Double.POSITIVE_INFINITY
    val p = session.player
    for (n in session.getActiveNodes()) {
        if (n.respawnTimer > 0.0 || !predicate(n)) continue
        val dist = hypot(n.x - p.x, n.y - p.y)
        if (dist <= maxRange) {
            val score = dist - getFacingDistanceDiscount(p.facing, p.x, p.y, n.x, n.y)
            if (score < bestScore) {
                bestScore = score
                best = n
            }
        }
    }
    return best
}

fun revealAround(
    zone: ZoneData,
    exploredGrid: Array<BooleanArray>,
    cx: Int,
    cy: Int,
    radius: Int = 11,
): Boolean {
    var changed = false
    val r2 = radius * radius
    val yMin = max(0, cy - radius)
    val yMax = min(MAP_SIZE - 1, cy + radius)
    val xMin = max(0, cx - radius)
    val xMax = min(MAP_SIZE - 1, cx + radius)

    for (y in yMin..yMax) {
        val dy = y - cy
        val row = exploredGrid[y]
        for (x in xMin..xMax) {
            val dx = x - cx
            if (dx * dx + dy * dy <= r2 && !row[x]) {
                row[x] = true
                changed = true
            }
        }
    }
    return changed
}

fun calcAudioPan(entityX: Double, playerX: Double): Float {
    val rel = ((entityX - playerX) / 9.0).toFloat()
    return rel.coerceIn(-0.85f, 0.85f)
}

fun computeFacingToward(fromX: Double, fromY: Double, toX: Double, toY: Double): Direction {
    val dx = toX - fromX
    val dy = toY - fromY
    return if (abs(dx) >= abs(dy)) {
        if (dx >= 0) Direction.E else Direction.W
    } else {
        if (dy >= 0) Direction.S else Direction.N
    }
}

fun spawnFloatingText(session: GameWorldSession, x: Double, y: Double, text: String, colorHex: String, ttl: Double = 1.15) {
    session.floatingTexts += FloatingText(
        id = "ft_${System.nanoTime()}",
        x = x,
        y = y,
        text = text,
        color = colorHex,
        ttl = ttl,
        maxTtl = ttl,
    )
}

fun spawnParticles(
    session: GameWorldSession,
    x: Double,
    y: Double,
    colorHex: String,
    count: Int = 6,
    speed: Double = 2.0,
    z: Double = 0.4,
    size: Double = 3.0,
    ttl: Double = 0.55,
) {
    for (i in 0 until count) {
        val ang = Math.random() * Math.PI * 2.0
        val spd = speed * (0.4 + Math.random() * 0.8)
        session.particles += Particle(
            x = x,
            y = y,
            z = z,
            vx = kotlin.math.cos(ang) * spd,
            vy = kotlin.math.sin(ang) * spd,
            vz = 1.4 + Math.random() * 1.8,
            color = colorHex,
            size = size,
            ttl = ttl * (0.75 + Math.random() * 0.5),
        )
    }
}

fun setStatus(session: GameWorldSession, message: String) {
    session.statusMessage = message
    session.statusAge = 0.0
}

fun biomeName(zoneId: BiomeId): String = BIOME_META[zoneId]?.name ?: zoneId.wire
