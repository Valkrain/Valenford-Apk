package com.example.game.storage

import android.content.Context
import com.example.game.data.*
import com.example.game.model.*
import com.example.game.world.BIOME_ORDER
import com.example.game.world.MAP_SIZE
import com.example.game.world.PLAYER_SPAWN
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.max
import kotlin.math.min

data class LoadedSaveBundle(
    val player: PlayerState,
    val currentZone: BiomeId,
    val currentInterior: String?,
    val overworldReturnPos: Pair<Double, Double>,
    val quests: MutableList<QuestProgress>,
    val economy: EconomyState,
    val corpses: MutableList<PlayerCorpse>,
    val exploredByZone: Map<BiomeId, Array<BooleanArray>>,
    val exploredRleCache: MutableMap<BiomeId, String>,
    val landmarkDiscoveredById: Map<String, Boolean>,
    val openedChests: Set<String>,
    val depletedNodesByBiome: Map<BiomeId, Map<String, Double>>,
    val hasResourceBonusState: Boolean = false,
    val pristineNodesByBiome: Map<BiomeId, Set<String>> = emptyMap(),
    val knownResourceNodesByBiome: Map<BiomeId, Set<String>> = emptyMap(),
    val groundLoot: MutableList<GroundLoot>,
    val timeOfDay: Double,
    val dayCount: Int,
    val weather: WeatherKind,
    val cameraZoom: Double,
    val cameraRot: Int,
    val lastRandomEventDay: Int = 0,
    val randomEventAttemptedDay: Int = 0,
    val scheduledEventTod: Double = -1.0,
    val lastCartographyEventDay: Int = 0,
    val dungeonEncounterCooldowns: Map<String, Int> = emptyMap(),
)

object SaveRepository {
    const val SAVE_SCHEMA_VERSION: Int = CURRENT_SAVE_SCHEMA_VERSION
    const val MAX_SAVE_SLOTS = 3
    private const val PREFS_NAME = "valenford_saves_v1"
    private const val ACTIVE_SLOT_KEY = "valenford_active_save_slot_v1"
    private const val TRACKED_SKILL_KEY = "valenford_tracked_skill_v1"
    private const val OPENING_CUTSCENE_SEEN_KEY = "valenford_opening_cutscene_seen_v1"

    private fun slotKey(slotIndex: Int): String =
        "valenford_rpg_save_slot_${slotIndex.coerceIn(1, MAX_SAVE_SLOTS)}"

    private fun slotMetaKey(slotIndex: Int): String =
        "valenford_rpg_meta_slot_${slotIndex.coerceIn(1, MAX_SAVE_SLOTS)}"

    private fun clearSlotRaw(prefs: android.content.SharedPreferences, slotIndex: Int) {
        val sIdx = slotIndex.coerceIn(1, MAX_SAVE_SLOTS)
        prefs.edit()
            .remove(slotKey(sIdx))
            .remove(slotMetaKey(sIdx))
            .apply()
    }

    private fun hasValidSchema(raw: String): Boolean = try {
        JSONObject(raw).optInt("saveSchemaVersion", -1) == SAVE_SCHEMA_VERSION
    } catch (_: Throwable) {
        false
    }

    fun getActiveSlotIndex(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getInt(ACTIVE_SLOT_KEY, 1)
        return raw.coerceIn(1, MAX_SAVE_SLOTS)
    }

    fun setActiveSlotIndex(context: Context, slotIndex: Int) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(ACTIVE_SLOT_KEY, slotIndex.coerceIn(1, MAX_SAVE_SLOTS))
            .apply()
    }

    fun hasSave(context: Context, slotIndex: Int = getActiveSlotIndex(context)): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val sIdx = slotIndex.coerceIn(1, MAX_SAVE_SLOTS)
        val raw = prefs.getString(slotKey(sIdx), null) ?: return false
        if (!hasValidSchema(raw)) {
            clearSlotRaw(prefs, sIdx)
            return false
        }
        return true
    }

    fun hasAnySave(context: Context): Boolean =
        (1..MAX_SAVE_SLOTS).any { hasSave(context, it) }

    fun loadAllSlotSummaries(context: Context): List<SaveSlotSummary> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return (1..MAX_SAVE_SLOTS).map { idx ->
            val rawSave = prefs.getString(slotKey(idx), null)
            if (rawSave == null) {
                SaveSlotSummary(slotIndex = idx, occupied = false)
            } else if (!hasValidSchema(rawSave)) {
                clearSlotRaw(prefs, idx)
                SaveSlotSummary(slotIndex = idx, occupied = false)
            } else {
                val metaRaw = prefs.getString(slotMetaKey(idx), null)
                val parsedMeta = metaRaw?.let { runCatching { decodeSlotSummaryJson(idx, JSONObject(it)) }.getOrNull() }
                if (parsedMeta != null) {
                    parsedMeta
                } else {
                    val rebuilt = buildSlotMetaFromRawJson(idx, rawSave)
                    if (rebuilt != null) {
                        prefs.edit().putString(slotMetaKey(idx), rebuilt.toString()).apply()
                        decodeSlotSummaryJson(idx, rebuilt)
                    } else {
                        clearSlotRaw(prefs, idx)
                        SaveSlotSummary(slotIndex = idx, occupied = false)
                    }
                }
            }
        }
    }

    fun hasSeenOpeningCutscene(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(OPENING_CUTSCENE_SEEN_KEY, false)

    fun markOpeningCutsceneSeen(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(OPENING_CUTSCENE_SEEN_KEY, true)
            .apply()
    }

    fun clearSave(context: Context, slotIndex: Int = getActiveSlotIndex(context)) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        clearSlotRaw(prefs, slotIndex)
    }

    fun loadTrackedSkill(context: Context): SkillId {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(TRACKED_SKILL_KEY, null)
        return SkillId.fromWire(raw) ?: SkillId.SWORDSMANSHIP
    }

    fun saveTrackedSkill(context: Context, skillId: SkillId) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(TRACKED_SKILL_KEY, skillId.wire)
            .apply()
    }

    fun createEmptyExplored(): Array<BooleanArray> =
        Array(MAP_SIZE) { BooleanArray(MAP_SIZE) }

    fun createEmptyExploredByZone(): MutableMap<BiomeId, Array<BooleanArray>> =
        BIOME_ORDER.associateWith { createEmptyExplored() }.toMutableMap()

    fun encodeExplored(grid: Array<BooleanArray>): String {
        val sb = StringBuilder(4096)
        var curr = false
        var run = 0
        var first = true
        for (y in 0 until MAP_SIZE) {
            val row = grid[y]
            for (x in 0 until MAP_SIZE) {
                val v = row[x]
                if (run == 0) {
                    curr = v
                    run = 1
                } else if (v == curr) {
                    run++
                } else {
                    if (!first) sb.append(',')
                    first = false
                    sb.append(if (curr) '1' else '0').append(':').append(run)
                    curr = v
                    run = 1
                }
            }
        }
        if (run > 0) {
            if (!first) sb.append(',')
            sb.append(if (curr) '1' else '0').append(':').append(run)
        }
        return sb.toString()
    }

    fun decodeExplored(raw: String?): Array<BooleanArray> {
        val grid = createEmptyExplored()
        if (raw.isNullOrEmpty()) return grid
        val tokens = raw.split(',')
        var idx = 0
        val maxCells = MAP_SIZE * MAP_SIZE
        for (tok in tokens) {
            val colon = tok.indexOf(':')
            if (colon <= 0) continue
            val flag = tok.substring(0, colon) == "1"
            val count = tok.substring(colon + 1).toIntOrNull() ?: 0
            if (flag) {
                var k = 0
                while (k < count && idx < maxCells) {
                    val y = idx / MAP_SIZE
                    val x = idx % MAP_SIZE
                    grid[y][x] = true
                    idx++
                    k++
                }
            } else {
                idx += count
            }
        }
        return grid
    }

    fun saveGame(
        context: Context,
        player: PlayerState,
        currentZone: BiomeId,
        currentInterior: String?,
        overworldReturnPos: Pair<Double, Double>,
        quests: List<QuestProgress>,
        economy: EconomyState,
        corpses: List<PlayerCorpse>,
        exploredByZoneRle: Map<BiomeId, String>,
        landmarks: List<Landmark>,
        openedChests: Set<String>,
        respawningNodes: Iterable<WorldNode>,
        groundLoot: List<GroundLoot>,
        timeOfDay: Double,
        dayCount: Int,
        weather: WeatherKind,
        cameraZoom: Double,
        cameraRot: Int,
        lastRandomEventDay: Int = 0,
        randomEventAttemptedDay: Int = 0,
        scheduledEventTod: Double = -1.0,
        lastCartographyEventDay: Int = 0,
        dungeonEncounterCooldowns: Map<String, Int> = emptyMap(),
        slotIndex: Int = getActiveSlotIndex(context),
    ): Boolean {
        return try {
            val sIdx = slotIndex.coerceIn(1, MAX_SAVE_SLOTS)
            val progress = WorldRegistry.buildSaveProgress(player, quests)
            val root = JSONObject().apply {
                put("saveSchemaVersion", progress.saveSchemaVersion)
                put("activeQuestSteps", JSONObject().apply {
                    for ((qId, stepIdx) in progress.activeQuestSteps) put(qId, stepIdx)
                })
                put("completedQuestIds", JSONArray().apply {
                    for (qId in progress.completedQuestIds) put(qId)
                })
                put("unlockedLoreIds", JSONArray().apply {
                    for (lId in progress.unlockedLoreIds) put(lId)
                })
                put("worldFlags", JSONArray().apply {
                    for (flag in progress.worldFlags) put(flag)
                })
                put("worldFormat", "separated_biomes_v1")
                put("mapSize", MAP_SIZE)
                put("player", encodePlayer(player))
                put("currentZone", currentZone.wire)
                if (currentInterior != null) put("currentInterior", currentInterior)
                else put("currentInterior", JSONObject.NULL)
                put("overworldReturnPos", JSONObject().apply {
                    put("x", overworldReturnPos.first)
                    put("y", overworldReturnPos.second)
                })
                put("quests", JSONArray().apply {
                    for (q in quests) put(encodeQuest(q))
                })
                put("economy", encodeEconomy(economy))
                put("corpses", JSONArray().apply {
                    for (c in corpses) put(encodeCorpse(c))
                })
                put("exploredByZoneRle", JSONObject().apply {
                    for (id in BIOME_ORDER) {
                        put(id.wire, exploredByZoneRle[id] ?: "")
                    }
                })
                put("landmarks", JSONArray().apply {
                    for (lm in landmarks) {
                        put(JSONObject().apply {
                            put("id", lm.id)
                            put("discovered", lm.discovered)
                        })
                    }
                })
                put("openedChests", JSONArray().apply {
                    for (cid in openedChests) put(cid)
                })
                val pristineByBiome = BIOME_ORDER.associateWith { StringBuilder(512) }
                val knownByBiome = BIOME_ORDER.associateWith { StringBuilder(8192) }
                put("depletedNodes", JSONArray().apply {
                    for (n in respawningNodes) {
                        if (!isResourceNodeKind(n.kind)) continue
                        knownByBiome[n.biome]?.let { sb ->
                            if (sb.isNotEmpty()) sb.append(',')
                            sb.append(n.id)
                        }
                        if (n.respawnTimer > 0.0) {
                            put(JSONObject().apply {
                                put("id", n.id)
                                put("biome", n.biome.wire)
                                put("respawnTimer", (n.respawnTimer * 10.0).toInt() / 10.0)
                            })
                        } else if (n.isPristine) {
                            pristineByBiome[n.biome]?.let { sb ->
                                if (sb.isNotEmpty()) sb.append(',')
                                sb.append(n.id)
                            }
                        }
                    }
                })
                put("pristineNodesByBiome", JSONObject().apply {
                    for (id in BIOME_ORDER) {
                        put(id.wire, pristineByBiome[id]?.toString() ?: "")
                    }
                })
                put("knownResourceNodesByBiome", JSONObject().apply {
                    for (id in BIOME_ORDER) {
                        put(id.wire, knownByBiome[id]?.toString() ?: "")
                    }
                })
                put("groundLoot", JSONArray().apply {
                    for (g in groundLoot) put(encodeGroundLoot(g))
                })
                put("timeOfDay", timeOfDay)
                put("dayCount", dayCount)
                put("weather", weather.wire)
                put("cameraZoom", cameraZoom)
                put("cameraRot", cameraRot)
                put("lastRandomEventDay", lastRandomEventDay)
                put("randomEventAttemptedDay", randomEventAttemptedDay)
                put("scheduledEventTod", scheduledEventTod)
                put("lastCartographyEventDay", lastCartographyEventDay)
                put("dungeonEncounterCooldowns", JSONObject().apply {
                    for ((k, v) in dungeonEncounterCooldowns) put(k, v)
                })
            }

            val metaJson = buildSlotMetaJson(player, currentZone, dayCount, System.currentTimeMillis())
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(slotKey(sIdx), root.toString())
                .putString(slotMetaKey(sIdx), metaJson.toString())
                .putInt(ACTIVE_SLOT_KEY, sIdx)
                .commit()
            true
        } catch (_: Throwable) {
            false
        }
    }

    fun loadSave(context: Context, slotIndex: Int = getActiveSlotIndex(context)): LoadedSaveBundle? {
        val sIdx = slotIndex.coerceIn(1, MAX_SAVE_SLOTS)
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return try {
            val raw = prefs.getString(slotKey(sIdx), null) ?: return null
            val root = JSONObject(raw)
            // Strict schema check: wipe outdated/incompatible saves cleanly with no legacy migration.
            if (root.optInt("saveSchemaVersion", -1) != SAVE_SCHEMA_VERSION) {
                clearSlotRaw(prefs, sIdx)
                return null
            }
            prefs.edit().putInt(ACTIVE_SLOT_KEY, sIdx).apply()
            val playerObj = root.optJSONObject("player") ?: run {
                clearSlotRaw(prefs, sIdx)
                return null
            }
            val player = decodePlayer(playerObj)

            val savedZone = BiomeId.fromWire(root.optString("currentZone", "valenford"))
            val savedInterior = if (root.isNull("currentInterior")) null else root.optString("currentInterior", "").ifEmpty { null }
            val retObj = root.optJSONObject("overworldReturnPos")
            val retPos = if (retObj != null) {
                retObj.optDouble("x", PLAYER_SPAWN.first.toDouble()) to retObj.optDouble("y", PLAYER_SPAWN.second.toDouble())
            } else {
                player.x to player.y
            }

            val isSeparatedSave = root.optString("worldFormat") == "separated_biomes_v1" &&
                root.optInt("mapSize", 0) == MAP_SIZE

            val exploredByZone = createEmptyExploredByZone()
            val exploredRleCache = mutableMapOf<BiomeId, String>()
            if (isSeparatedSave) {
                val rleObj = root.optJSONObject("exploredByZoneRle")
                if (rleObj != null) {
                    for (id in BIOME_ORDER) {
                        val rleStr = rleObj.optString(id.wire, "")
                        if (rleStr.isNotEmpty()) {
                            exploredByZone[id] = decodeExplored(rleStr)
                            exploredRleCache[id] = rleStr
                        }
                    }
                }
            }

            val landmarkMap = mutableMapOf<String, Boolean>()
            val lmArr = root.optJSONArray("landmarks")
            if (lmArr != null) {
                for (i in 0 until lmArr.length()) {
                    val o = lmArr.optJSONObject(i) ?: continue
                    val id = o.optString("id")
                    if (id.isNotEmpty()) landmarkMap[id] = o.optBoolean("discovered", false)
                }
            }

            val openedChests = mutableSetOf<String>()
            val chestArr = root.optJSONArray("openedChests")
            if (chestArr != null) {
                for (i in 0 until chestArr.length()) {
                    chestArr.optString(i).takeIf { it.isNotEmpty() }?.let { openedChests.add(it) }
                }
            }

            val depletedByBiome = BIOME_ORDER.associateWith { mutableMapOf<String, Double>() }
            val depArr = root.optJSONArray("depletedNodes")
            if (depArr != null) {
                for (i in 0 until depArr.length()) {
                    val o = depArr.optJSONObject(i) ?: continue
                    val id = o.optString("id")
                    val b = BiomeId.fromWire(o.optString("biome"))
                    val t = o.optDouble("respawnTimer", 0.0)
                    if (id.isNotEmpty() && t > 0.0) {
                        depletedByBiome[b]?.put(id, min(600.0, t))
                    }
                }
            }

            val hasResourceBonusState = isSeparatedSave &&
                root.has("pristineNodesByBiome") &&
                root.has("knownResourceNodesByBiome")
            val pristineNodesByBiome = BIOME_ORDER.associateWith { HashSet<String>() }
            val knownResourceNodesByBiome = BIOME_ORDER.associateWith { HashSet<String>() }
            if (hasResourceBonusState) {
                val pristineObj = root.optJSONObject("pristineNodesByBiome")
                val knownObj = root.optJSONObject("knownResourceNodesByBiome")
                for (id in BIOME_ORDER) {
                    val pRaw = pristineObj?.optString(id.wire, "").orEmpty()
                    if (pRaw.isNotEmpty()) {
                        val pSet = pristineNodesByBiome.getValue(id)
                        for (tok in pRaw.split(',')) {
                            if (tok.isNotEmpty()) pSet.add(tok)
                        }
                    }
                    val kRaw = knownObj?.optString(id.wire, "").orEmpty()
                    if (kRaw.isNotEmpty()) {
                        val kSet = knownResourceNodesByBiome.getValue(id)
                        for (tok in kRaw.split(',')) {
                            if (tok.isNotEmpty()) kSet.add(tok)
                        }
                    }
                }
            }

            val quests = WorldRegistry.createInitialQuests()
            val questById = quests.associateBy { it.id }

            // Rehydrate lightweight ID/step progress from the canonical schema arrays.
            root.optJSONObject("activeQuestSteps")?.let { stepObj ->
                val keys = stepObj.keys()
                while (keys.hasNext()) {
                    val qId = keys.next()
                    questById[qId]?.stage = stepObj.optInt(qId, 0)
                }
            }
            root.optJSONArray("completedQuestIds")?.let { doneArr ->
                for (i in 0 until doneArr.length()) {
                    val qId = doneArr.optString(i)
                    questById[qId]?.stage = 99
                }
            }
            val qArr = root.optJSONArray("quests")
            if (qArr != null) {
                for (i in 0 until qArr.length()) {
                    val o = qArr.optJSONObject(i) ?: continue
                    val qId = o.optString("id")
                    val target = questById[qId] ?: continue
                    target.branch = if (o.isNull("branch")) null else o.optString("branch", "").ifEmpty { null }
                    target.subProgress = o.optInt("subProgress", 0)
                }
            }

            val economy = decodeEconomy(root.optJSONObject("economy"))

            val corpses = mutableListOf<PlayerCorpse>()
            val cArr = root.optJSONArray("corpses")
            if (cArr != null) {
                for (i in 0 until cArr.length()) {
                    val o = cArr.optJSONObject(i) ?: continue
                    corpses += decodeCorpse(o, isSeparatedSave)
                }
            }

            val groundLoot = mutableListOf<GroundLoot>()
            if (isSeparatedSave) {
                val gArr = root.optJSONArray("groundLoot")
                if (gArr != null) {
                    for (i in 0 until gArr.length()) {
                        val o = gArr.optJSONObject(i) ?: continue
                        groundLoot += decodeGroundLoot(o)
                    }
                }
            }

                val dungeonCooldowns = mutableMapOf<String, Int>()
                root.optJSONObject("dungeonEncounterCooldowns")?.let { obj ->
                    val keys = obj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        dungeonCooldowns[k] = obj.optInt(k, 0)
                    }
                }
                LoadedSaveBundle(
                    player = player,
                    currentZone = if (isSeparatedSave) savedZone else BiomeId.VALENFORD,
                    currentInterior = if (isSeparatedSave) savedInterior else null,
                    overworldReturnPos = if (isSeparatedSave) retPos else (PLAYER_SPAWN.first.toDouble() to PLAYER_SPAWN.second.toDouble()),
                    quests = quests,
                    economy = economy,
                    corpses = corpses,
                    exploredByZone = exploredByZone,
                    exploredRleCache = exploredRleCache,
                    landmarkDiscoveredById = landmarkMap,
                    openedChests = openedChests,
                    depletedNodesByBiome = depletedByBiome,
                    hasResourceBonusState = hasResourceBonusState,
                    pristineNodesByBiome = pristineNodesByBiome,
                    knownResourceNodesByBiome = knownResourceNodesByBiome,
                    groundLoot = groundLoot,
                    timeOfDay = root.optDouble("timeOfDay", 0.36).let { if (it.isFinite()) it else 0.36 },
                    dayCount = max(1, root.optInt("dayCount", 1)),
                    weather = WeatherKind.fromWire(root.optString("weather", "clear")),
                    cameraZoom = root.optDouble("cameraZoom", 1.0).coerceIn(0.55, 2.2),
                    cameraRot = ((root.optInt("cameraRot", 0) % 4) + 4) % 4,
                    lastRandomEventDay = root.optInt("lastRandomEventDay", 0),
                    randomEventAttemptedDay = root.optInt("randomEventAttemptedDay", 0),
                    scheduledEventTod = root.optDouble("scheduledEventTod", -1.0),
                    lastCartographyEventDay = root.optInt("lastCartographyEventDay", 0),
                    dungeonEncounterCooldowns = dungeonCooldowns,
                )
        } catch (_: Throwable) {
            clearSlotRaw(prefs, sIdx)
            null
        }
    }

    private fun encodePlayer(p: PlayerState): JSONObject = JSONObject().apply {
        put("x", p.x)
        put("y", p.y)
        put("facing", p.facing.wire)
        put("hp", p.hp)
        put("maxHp", p.maxHp)
        put("mp", p.mp)
        put("maxMp", p.maxMp)
        put("stamina", p.stamina)
        put("maxStamina", p.maxStamina)
        put("gold", p.gold)
        put("appearance", encodeAppearance(p.appearance))
        put("skills", JSONObject().apply {
            for (s in SkillId.entries) put(s.wire, p.skills[s] ?: 0.0)
        })
        put("skillXp", JSONObject().apply {
            for (s in SkillId.entries) put(s.wire, p.skillXp[s] ?: 0.0)
        })
        put("equipment", JSONObject().apply {
            for ((slot, item) in p.equipment) put(slot.wire, encodeItem(item))
        })
        put("altWeapon", p.altWeapon?.let { encodeItem(it) } ?: JSONObject.NULL)
        put("altOffhand", p.altOffhand?.let { encodeItem(it) } ?: JSONObject.NULL)
        put("inventory", JSONArray().apply { p.inventory.forEach { put(encodeItem(it)) } })
        put("bankItems", JSONArray().apply { p.bankItems.forEach { put(encodeItem(it)) } })
        put("saddlebagTier", p.saddlebagTier)
        put("activeBuffs", JSONArray().apply {
            p.activeBuffs.forEach { b ->
                put(JSONObject().apply {
                    put("id", b.id)
                    put("kind", b.kind.wire)
                    put("label", b.label)
                    put("color", b.color)
                    put("remainingSec", b.remainingSec)
                    put("durationSec", b.durationSec)
                    put("summary", b.summary)
                })
            }
        })
        put("fishingStats", encodeFishingStats(p.fishingStats))
        put("contracts", JSONArray().apply { p.contracts.forEach { put(encodeContract(it)) } })
        put("kills", p.kills)
        put("itemsForged", p.itemsForged)
        put("reputation", p.reputation)
        put("fame", p.fame)
        put("isDead", p.isDead)
        put("hunger", p.hunger)
        put("hydration", p.hydration)
        put("rest", p.rest)
        put("exposureWet", p.exposureWet)
        put("exposureCold", p.exposureCold)
        put("exposureHeat", p.exposureHeat)
        put("companions", JSONArray().apply { p.companions.forEach { put(encodeCompanion(it)) } })
        put("encounteredCreatures", JSONArray().apply { p.encounteredCreatures.forEach { put(it.wire) } })
        put("knownRumors", JSONArray().apply { p.knownRumors.forEach { put(it) } })
        put("knownChronicles", JSONArray().apply { p.knownChronicles.forEach { put(it) } })
        put("discoveredRealms", JSONArray().apply { p.discoveredRealms.forEach { put(it.wire) } })
        put("metNpcs", JSONArray().apply { p.metNpcs.forEach { put(it) } })
        put("knownSpells", JSONArray().apply { p.knownSpells.forEach { put(it.wire) } })
        put("activeSpellId", p.activeSpellId.wire)
        put("pinnedSpells", JSONArray().apply { p.pinnedSpells.forEach { put(it.wire) } })
        put("quickSpellSlots", JSONArray().apply {
            for (i in 0 until 3) {
                val sp = p.quickSpellSlots.getOrNull(i)
                if (sp != null) put(sp.wire) else put(JSONObject.NULL)
            }
        })
        put("hintedSpells", JSONArray().apply { p.hintedSpells.forEach { put(it.wire) } })
        put("attunedWaystones", JSONArray().apply { p.attunedWaystones.forEach { put(it) } })
        put("customWaypoint", p.customWaypoint?.let { wp ->
            JSONObject().apply {
                put("zoneId", wp.zoneId.wire)
                put("x", wp.x)
                put("y", wp.y)
                if (wp.label != null) put("label", wp.label)
            }
        } ?: JSONObject.NULL)
        put("defeatedElites", JSONArray().apply { p.defeatedElites.forEach { put(it) } })
        put("defeatedBosses", JSONArray().apply { p.defeatedBosses.forEach { put(it) } })
        put("treasureClues", JSONArray().apply {
            p.treasureClues.forEach { tc ->
                put(JSONObject().apply {
                    put("id", tc.id)
                    put("title", tc.title)
                    put("zoneId", tc.zoneId.wire)
                    put("x", tc.x)
                    put("y", tc.y)
                    put("tier", tc.tier)
                    put("kind", tc.kind.wire)
                    if (tc.riddleText != null) put("riddleText", tc.riddleText)
                    if (tc.hintLandmarkId != null) put("hintLandmarkId", tc.hintLandmarkId)
                    put("coordsRevealed", tc.coordsRevealed)
                    if (tc.chainId != null) put("chainId", tc.chainId)
                    put("chainStep", tc.chainStep)
                    put("chainTotal", tc.chainTotal)
                    if (tc.interiorId != null) put("interiorId", tc.interiorId)
                    put("guardianAmbush", tc.guardianAmbush)
                    put("revealedBySpyglass", tc.revealedBySpyglass)
                })
            }
        })
        put("claimedRealmMilestones", JSONArray().apply { p.claimedRealmMilestones.forEach { put(it) } })
        put("unlockedCartographerRecipes", JSONArray().apply { p.unlockedCartographerRecipes.forEach { put(it) } })
        put("treasureHuntsCompleted", p.treasureHuntsCompleted)
        put("spyglassCooldownSec", p.spyglassCooldownSec)
        put("discoveredStructures", JSONArray().apply { p.discoveredStructures.forEach { put(it) } })
        put("readLoreBooks", JSONArray().apply { p.readLoreBooks.forEach { put(it) } })
        put("unlockedMechanisms", JSONArray().apply { p.unlockedMechanisms.forEach { put(it) } })
        put("claimedRelicChests", JSONArray().apply { p.claimedRelicChests.forEach { put(it) } })
        put("combatStance", p.combatStance.wire)
        put("activeBladeOil", p.activeBladeOil.wire)
        put("bladeOilRemainingSec", p.bladeOilRemainingSec)
        put("activeAmmoKind", p.activeAmmoKind.wire)
        put("discoveredBlueprints", JSONArray().apply { p.discoveredBlueprints.forEach { put(it) } })
        put("unlockedCraftingPerks", JSONArray().apply { p.unlockedCraftingPerks.forEach { put(it) } })
        put("resolvedLoreShrines", JSONArray().apply { p.resolvedLoreShrines.forEach { put(it) } })
        put("difficulty", p.difficulty.wire)
        put("lastLodgingBonusDay", p.lastLodgingBonusDay)
        put("tavernDiceWinsDay", p.tavernDiceWinsDay)
        put("tavernDiceWinsCount", p.tavernDiceWinsCount)
        put("tavernDiceLifetimeWins", p.tavernDiceLifetimeWins)
        put("lastFestivalRibbonDay", p.lastFestivalRibbonDay)
        put("homesteadTier", p.homesteadTier)
        p.homesteadZone?.let { put("homesteadZone", it.wire) }
        p.homesteadX?.let { put("homesteadX", it) }
        p.homesteadY?.let { put("homesteadY", it) }
        put("campStyle", p.campStyle.wire)
        put("houseMaterial", p.houseMaterial.wire)
        put("homesteadPrimaryColor", p.homesteadPrimaryColor)
        put("homesteadRoofColor", p.homesteadRoofColor)
        put("homesteadAccentColor", p.homesteadAccentColor)
        put("campDecorUnlocked", JSONArray().apply { p.campDecorUnlocked.forEach { put(it) } })
        put("homesteadUpgrades", JSONArray().apply { p.homesteadUpgrades.forEach { put(it) } })
        put("arenaBestWaveTier", p.arenaBestWaveTier)
        put("arenaTokens", p.arenaTokens)
        put("mythicSigils", p.mythicSigils)
        put("mythicRiftClears", p.mythicRiftClears)
        put("awakenedElitesSlain", p.awakenedElitesSlain)
        put("festivalRibbons", p.festivalRibbons)
        put("festivalsAttended", JSONArray().apply { p.festivalsAttended.forEach { put(it) } })
        put("caravansRescued", p.caravansRescued)
        put("claimedDeeds", JSONArray().apply { p.claimedDeeds.forEach { put(it) } })
        put("bountyGold", p.bountyGold)
        put("crimeHeat", p.crimeHeat)
        put("totalPickpockets", p.totalPickpockets)
        put("totalHeists", p.totalHeists)
        put("lifetimeStolenValue", p.lifetimeStolenValue)
        put("pickpocketCooldowns", JSONObject().apply {
            for ((k, v) in p.pickpocketCooldowns) put(k, v)
        })
        put("totalNodesMined", p.totalNodesMined)
        put("totalTreesFelled", p.totalTreesFelled)
        put("totalFloraHarvested", p.totalFloraHarvested)
        put("totalRareHarvestEvents", p.totalRareHarvestEvents)
        put("totalToolsCrafted", p.totalToolsCrafted)
        put("gathererSenseCooldownSec", p.gathererSenseCooldownSec)
        put("mysteryProgress", JSONObject().apply {
            for ((k, mp) in p.mysteryProgress) {
                put(k, JSONObject().apply {
                    put("stage", mp.stage.wire)
                    put("foundClues", JSONArray().apply { mp.foundClues.forEach { put(it) } })
                    mp.chosenBranchId?.let { put("chosenBranchId", it) }
                    put("solvedDay", mp.solvedDay)
                })
            }
        })
        put("bestiaryKills", JSONObject().apply {
            for ((k, v) in p.bestiaryKills) put(k, v)
        })
        put("discoveredAnomalies", JSONObject().apply {
            for ((k, rec) in p.discoveredAnomalies) {
                put(k, JSONObject().apply {
                    put("kind", rec.kind.wire)
                    put("firstSeenDay", rec.firstSeenDay)
                    put("sightings", rec.sightings)
                    put("firstBiome", rec.firstBiome.wire)
                })
            }
        })
        put("receivedLetters", JSONArray().apply { p.receivedLetters.forEach { put(it) } })
        put("readLetters", JSONArray().apply { p.readLetters.forEach { put(it) } })
        put("worldAftermathTags", JSONArray().apply { p.worldAftermathTags.forEach { put(it) } })
    }

    private fun buildSlotMetaJson(
        player: PlayerState,
        zone: BiomeId,
        dayCount: Int,
        savedAtMs: Long,
    ): JSONObject {
        val topSkill = player.skills.entries.maxByOrNull { it.value }
        val topSkillLabel = if (topSkill != null && topSkill.value >= 1.0) {
            "${getSkillDisplayName(topSkill.key)} ${topSkill.value.toInt()}"
        } else {
            "Novice Adventurer"
        }
        return JSONObject().apply {
            put("characterName", player.appearance.name)
            put("origin", player.appearance.origin.wire)
            put("difficulty", player.difficulty.wire)
            put("biome", zone.wire)
            put("dayCount", max(1, dayCount))
            put("gold", player.gold)
            put("fame", player.fame)
            put("isDead", player.isDead)
            put("topSkillLabel", topSkillLabel)
            put("lastSavedAtMs", savedAtMs)
            put("appearance", encodeAppearance(player.appearance))
            put("equipmentVisuals", JSONObject().apply {
                for ((slot, item) in player.equipment) {
                    item.visuals?.let { v ->
                        put(slot.wire, JSONObject().apply {
                            put("archetype", v.archetype.wire)
                            put("material", v.material.wire)
                            put("style", v.style.wire)
                            put("trim", v.trim.wire)
                            put("dyeColor", v.dyeColor)
                        })
                    }
                }
            })
        }
    }

    private fun buildSlotMetaFromRawJson(slotIndex: Int, rawJson: String): JSONObject? = try {
        val root = JSONObject(rawJson)
        val pObj = root.optJSONObject("player") ?: return null
        val app = decodeAppearance(pObj.optJSONObject("appearance"))
        val skillsObj = pObj.optJSONObject("skills")
        var bestSkillName = "Novice Adventurer"
        var bestSkillVal = 0.0
        if (skillsObj != null) {
            for (s in SkillId.entries) {
                val v = skillsObj.optDouble(s.wire, 0.0)
                if (v > bestSkillVal) {
                    bestSkillVal = v
                    bestSkillName = "${getSkillDisplayName(s)} ${v.toInt()}"
                }
            }
        }
        val eqVis = JSONObject()
        val eqObj = pObj.optJSONObject("equipment")
        if (eqObj != null) {
            val keys = eqObj.keys()
            while (keys.hasNext()) {
                val rk = keys.next()
                val slot = normalizeEquipSlot(rk) ?: continue
                val vo = eqObj.optJSONObject(rk)?.optJSONObject("visuals") ?: continue
                eqVis.put(slot.wire, vo)
            }
        }
        JSONObject().apply {
            put("characterName", app.name)
            put("origin", app.origin.wire)
            put("difficulty", pObj.optString("difficulty", "classic"))
            put("biome", root.optString("currentZone", "valenford"))
            put("dayCount", max(1, root.optInt("dayCount", 1)))
            put("gold", pObj.optInt("gold", 0))
            put("fame", pObj.optInt("fame", 0))
            put("isDead", pObj.optBoolean("isDead", false))
            put("topSkillLabel", bestSkillName)
            put("lastSavedAtMs", System.currentTimeMillis())
            put("appearance", encodeAppearance(app))
            put("equipmentVisuals", eqVis)
        }
    } catch (_: Throwable) {
        null
    }

    private fun decodeSlotSummaryJson(slotIndex: Int, o: JSONObject): SaveSlotSummary {
        val dayCount = max(1, o.optInt("dayCount", 1))
        val eqPreview = mutableMapOf<EquipSlot, GameItem>()
        val eqObj = o.optJSONObject("equipmentVisuals")
        if (eqObj != null) {
            val keys = eqObj.keys()
            while (keys.hasNext()) {
                val rk = keys.next()
                val slot = normalizeEquipSlot(rk) ?: continue
                val vo = eqObj.optJSONObject(rk) ?: continue
                val vis = ItemVisuals(
                    archetype = ItemArchetype.fromWire(vo.optString("archetype", "broadsword")) ?: ItemArchetype.BROADSWORD,
                    material = MaterialId.fromWire(vo.optString("material", "iron")),
                    style = VisualStyle.fromWire(vo.optString("style", "classic")),
                    trim = TrimStyle.fromWire(vo.optString("trim", "none")),
                    dyeColor = vo.optString("dyeColor", "#4b5563"),
                )
                eqPreview[slot] = GameItem(
                    id = "preview_${slot.wire}",
                    templateId = "preview_${slot.wire}",
                    name = "",
                    category = ItemCategory.EQUIPMENT,
                    slot = slot,
                    visuals = vis,
                )
            }
        }
        return SaveSlotSummary(
            slotIndex = slotIndex,
            occupied = true,
            characterName = o.optString("characterName", "Adventurer"),
            origin = CharacterOrigin.fromWire(o.optString("origin", "Warrior")),
            difficulty = DifficultyMode.fromWire(o.optString("difficulty", "classic")),
            biome = BiomeId.fromWire(o.optString("biome", "valenford")),
            dayCount = dayCount,
            season = getSeasonForDay(dayCount),
            gold = o.optInt("gold", 0),
            fame = o.optInt("fame", 0),
            isDead = o.optBoolean("isDead", false),
            topSkillLabel = o.optString("topSkillLabel", ""),
            lastSavedAtMs = o.optLong("lastSavedAtMs", 0L),
            appearance = decodeAppearance(o.optJSONObject("appearance")),
            equipmentPreview = eqPreview,
        )
    }

    private fun decodePlayer(o: JSONObject): PlayerState {
        val appearance = decodeAppearance(o.optJSONObject("appearance"))
        val skills = SkillId.entries.associateWith { 0.0 }.toMutableMap()
        val sObj = o.optJSONObject("skills")
        if (sObj != null) {
            for (s in SkillId.entries) {
                skills[s] = sObj.optDouble(s.wire, 0.0).coerceIn(0.0, 100.0)
            }
        }
        val skillXp = SkillId.entries.associateWith { 0.0 }.toMutableMap()
        val xpObj = o.optJSONObject("skillXp")
        if (xpObj != null) {
            for (s in SkillId.entries) {
                skillXp[s] = xpObj.optDouble(s.wire, 0.0).coerceAtLeast(0.0)
            }
        }

        val equipment = mutableMapOf<EquipSlot, GameItem>()
        val eqObj = o.optJSONObject("equipment")
        if (eqObj != null) {
            val keys = eqObj.keys()
            while (keys.hasNext()) {
                val rawKey = keys.next()
                val slot = normalizeEquipSlot(rawKey) ?: continue
                val itemObj = eqObj.optJSONObject(rawKey) ?: continue
                equipment[slot] = decodeItem(itemObj).copy(slot = slot)
            }
        }

        val inventory = decodeItemList(o.optJSONArray("inventory"))
        val bankItems = decodeItemList(o.optJSONArray("bankItems"))
        val companions = mutableListOf<TamedCompanion>()
        val compArr = o.optJSONArray("companions")
        if (compArr != null) {
            for (i in 0 until compArr.length()) {
                compArr.optJSONObject(i)?.let { decodeCompanion(it) }?.let { companions += it }
            }
        }

        val buffs = mutableListOf<TimedBuff>()
        val bArr = o.optJSONArray("activeBuffs")
        if (bArr != null) {
            for (i in 0 until bArr.length()) {
                val bo = bArr.optJSONObject(i) ?: continue
                val kind = BuffKind.fromWire(bo.optString("kind")) ?: continue
                buffs += TimedBuff(
                    id = bo.optString("id", "buff_$i"),
                    kind = kind,
                    label = bo.optString("label", kind.wire),
                    color = bo.optString("color", "#fbbf24"),
                    remainingSec = bo.optDouble("remainingSec", 60.0),
                    durationSec = bo.optDouble("durationSec", 60.0),
                    summary = bo.optString("summary", ""),
                )
            }
        }

        val contracts = mutableListOf<GuildContract>()
        val ctArr = o.optJSONArray("contracts")
        if (ctArr != null) {
            for (i in 0 until ctArr.length()) {
                ctArr.optJSONObject(i)?.let { contracts += decodeContract(it) }
            }
        }
        if (contracts.isEmpty()) contracts.addAll(rollBountyContracts())

        val encountered = mutableSetOf<EnemyKind>()
        o.optJSONArray("encounteredCreatures")?.let { arr ->
            for (i in 0 until arr.length()) {
                EnemyKind.fromWire(arr.optString(i))?.let { encountered += it }
            }
        }
        companions.forEach { encountered += it.kind }

        val rumors = mutableSetOf<String>().apply { addAll(STARTER_RUMOR_IDS) }
        o.optJSONArray("knownRumors")?.let { arr ->
            for (i in 0 until arr.length()) {
                arr.optString(i).takeIf { it.isNotEmpty() }?.let { rumors += it }
            }
        }

        val chronicles = mutableListOf<String>()
        o.optJSONArray("knownChronicles")?.let { arr ->
            for (i in 0 until arr.length()) {
                val id = arr.optString(i)
                if (id.isNotEmpty() && id !in chronicles) chronicles += id
            }
        }

        val realms = mutableListOf<BiomeId>()
        o.optJSONArray("discoveredRealms")?.let { arr ->
            for (i in 0 until arr.length()) {
                val b = BiomeId.fromWire(arr.optString(i))
                if (b !in realms) realms += b
            }
        }

        val metNpcs = mutableListOf<String>()
        o.optJSONArray("metNpcs")?.let { arr ->
            for (i in 0 until arr.length()) {
                val id = arr.optString(i)
                if (id.isNotEmpty() && id !in metNpcs) metNpcs += id
            }
        }

        val starterSpells = getStarterKnownSpells(appearance)
        val knownSpells = starterSpells.toMutableSet()
        o.optJSONArray("knownSpells")?.let { arr ->
            for (i in 0 until arr.length()) {
                SpellId.fromWire(arr.optString(i))?.let { knownSpells += it }
            }
        }

        var activeSpell = SpellId.fromWire(o.optString("activeSpellId"))
        if (activeSpell == null || activeSpell !in knownSpells) {
            activeSpell = if (SpellId.ARCANE_BOLT in knownSpells) SpellId.ARCANE_BOLT else SpellId.SPARK_DART
        }

        val pinnedSpells = mutableListOf<SpellId>()
        o.optJSONArray("pinnedSpells")?.let { arr ->
            for (i in 0 until arr.length()) {
                val sp = SpellId.fromWire(arr.optString(i))
                if (sp != null && sp !in pinnedSpells) pinnedSpells += sp
            }
        }
        if (pinnedSpells.isEmpty()) pinnedSpells.addAll(knownSpells.take(4))

        val quickSpellSlots = mutableListOf<SpellId?>(null, null, null)
        o.optJSONArray("quickSpellSlots")?.let { arr ->
            for (i in 0 until min(3, arr.length())) {
                if (!arr.isNull(i)) {
                    val sp = SpellId.fromWire(arr.optString(i))
                    if (sp != null && sp in knownSpells) quickSpellSlots[i] = sp
                }
            }
        }

        val hintedSpells = mutableListOf<SpellId>()
        o.optJSONArray("hintedSpells")?.let { arr ->
            for (i in 0 until arr.length()) {
                val sp = SpellId.fromWire(arr.optString(i))
                if (sp != null && sp !in hintedSpells) hintedSpells += sp
            }
        }

        val attunedWaystones = mutableListOf("waystone_valenford_west")
        o.optJSONArray("attunedWaystones")?.let { arr ->
            for (i in 0 until arr.length()) {
                val id = arr.optString(i)
                if (id.isNotEmpty() && id !in attunedWaystones) attunedWaystones += id
            }
        }

        val customWp = o.optJSONObject("customWaypoint")?.let { w ->
            CustomWaypoint(
                zoneId = BiomeId.fromWire(w.optString("zoneId")),
                x = w.optDouble("x", PLAYER_SPAWN.first.toDouble()),
                y = w.optDouble("y", PLAYER_SPAWN.second.toDouble()),
                label = if (w.has("label") && !w.isNull("label")) w.optString("label") else null,
            )
        }

        val defeatedElites = mutableListOf<String>()
        o.optJSONArray("defeatedElites")?.let { arr ->
            for (i in 0 until arr.length()) {
                val id = arr.optString(i)
                if (id.isNotEmpty() && id !in defeatedElites) defeatedElites += id
            }
        }
        val defeatedBosses = mutableListOf<String>()
        o.optJSONArray("defeatedBosses")?.let { arr ->
            for (i in 0 until arr.length()) {
                val id = arr.optString(i)
                if (id.isNotEmpty() && id !in defeatedBosses) defeatedBosses += id
            }
        }

        val treasureClues = mutableListOf<TreasureMapClue>()
        o.optJSONArray("treasureClues")?.let { arr ->
            for (i in 0 until arr.length()) {
                val to = arr.optJSONObject(i) ?: continue
                treasureClues += TreasureMapClue(
                    id = to.optString("id", "clue_$i"),
                    title = to.optString("title", "Buried Cache"),
                    zoneId = BiomeId.fromWire(to.optString("zoneId")),
                    x = to.optInt("x", 100),
                    y = to.optInt("y", 100),
                    tier = to.optInt("tier", 1),
                    kind = TreasureClueKind.fromWire(to.optString("kind", "standard")),
                    riddleText = to.optString("riddleText", "").takeIf { it.isNotEmpty() },
                    hintLandmarkId = to.optString("hintLandmarkId", "").takeIf { it.isNotEmpty() },
                    coordsRevealed = to.optBoolean("coordsRevealed", true),
                    chainId = to.optString("chainId", "").takeIf { it.isNotEmpty() },
                    chainStep = to.optInt("chainStep", 1),
                    chainTotal = to.optInt("chainTotal", 1),
                    interiorId = to.optString("interiorId", "").takeIf { it.isNotEmpty() },
                    guardianAmbush = to.optBoolean("guardianAmbush", false),
                    revealedBySpyglass = to.optBoolean("revealedBySpyglass", false),
                )
            }
        }
        val claimedRealmMilestones = mutableListOf<String>()
        o.optJSONArray("claimedRealmMilestones")?.let { arr ->
            for (i in 0 until arr.length()) {
                val id = arr.optString(i)
                if (id.isNotEmpty() && id !in claimedRealmMilestones) claimedRealmMilestones += id
            }
        }
        val unlockedCartographerRecipes = mutableListOf<String>()
        o.optJSONArray("unlockedCartographerRecipes")?.let { arr ->
            for (i in 0 until arr.length()) {
                val id = arr.optString(i)
                if (id.isNotEmpty() && id !in unlockedCartographerRecipes) unlockedCartographerRecipes += id
            }
        }

        val discoveredStructures = mutableListOf<String>()
        o.optJSONArray("discoveredStructures")?.let { arr ->
            for (i in 0 until arr.length()) {
                val id = arr.optString(i)
                if (id.isNotEmpty() && id !in discoveredStructures) discoveredStructures += id
            }
        }

        val readLoreBooks = mutableListOf<String>()
        o.optJSONArray("readLoreBooks")?.let { arr ->
            for (i in 0 until arr.length()) {
                val id = arr.optString(i)
                if (id.isNotEmpty() && id !in readLoreBooks) readLoreBooks += id
            }
        }
        val unlockedMechanisms = mutableListOf<String>()
        o.optJSONArray("unlockedMechanisms")?.let { arr ->
            for (i in 0 until arr.length()) {
                val id = arr.optString(i)
                if (id.isNotEmpty() && id !in unlockedMechanisms) unlockedMechanisms += id
            }
        }
        val claimedRelicChests = mutableListOf<String>()
        o.optJSONArray("claimedRelicChests")?.let { arr ->
            for (i in 0 until arr.length()) {
                val id = arr.optString(i)
                if (id.isNotEmpty() && id !in claimedRelicChests) claimedRelicChests += id
            }
        }
        val discoveredBlueprints = mutableListOf<String>()
        o.optJSONArray("discoveredBlueprints")?.let { arr ->
            for (i in 0 until arr.length()) {
                val id = arr.optString(i)
                if (id.isNotEmpty() && id !in discoveredBlueprints) discoveredBlueprints += id
            }
        }
        val unlockedCraftingPerks = mutableListOf<String>()
        o.optJSONArray("unlockedCraftingPerks")?.let { arr ->
            for (i in 0 until arr.length()) {
                val id = arr.optString(i)
                if (id.isNotEmpty() && id !in unlockedCraftingPerks) unlockedCraftingPerks += id
            }
        }
        val resolvedLoreShrines = mutableListOf<String>()
        o.optJSONArray("resolvedLoreShrines")?.let { arr ->
            for (i in 0 until arr.length()) {
                val id = arr.optString(i)
                if (id.isNotEmpty() && id !in resolvedLoreShrines) resolvedLoreShrines += id
            }
        }
        val campDecorUnlocked = mutableListOf<String>()
        o.optJSONArray("campDecorUnlocked")?.let { arr ->
            for (i in 0 until arr.length()) {
                val id = arr.optString(i)
                if (id.isNotEmpty() && id !in campDecorUnlocked) campDecorUnlocked += id
            }
        }
        val homesteadUpgrades = mutableListOf<String>()
        o.optJSONArray("homesteadUpgrades")?.let { arr ->
            for (i in 0 until arr.length()) {
                val id = arr.optString(i)
                if (id.isNotEmpty() && id !in homesteadUpgrades) homesteadUpgrades += id
            }
        }
        val festivalsAttended = mutableListOf<String>()
        o.optJSONArray("festivalsAttended")?.let { arr ->
            for (i in 0 until arr.length()) {
                val id = arr.optString(i)
                if (id.isNotEmpty() && id !in festivalsAttended) festivalsAttended += id
            }
        }
        val claimedDeeds = mutableListOf<String>()
        o.optJSONArray("claimedDeeds")?.let { arr ->
            for (i in 0 until arr.length()) {
                val id = arr.optString(i)
                if (id.isNotEmpty() && id !in claimedDeeds) claimedDeeds += id
            }
        }
        val pickpocketCooldowns = mutableMapOf<String, Int>()
        o.optJSONObject("pickpocketCooldowns")?.let { ppObj ->
            val keys = ppObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                pickpocketCooldowns[k] = ppObj.optInt(k, 0)
            }
        }

        val tacticsStam = 100.0 + ((skills[SkillId.TACTICS] ?: 0.0) * 0.6).toInt()
        val maxStam = max(o.optDouble("maxStamina", 100.0), tacticsStam)
        val maxHp = o.optDouble("maxHp", 100.0)
        val maxMp = o.optDouble("maxMp", 50.0)
        val kills = o.optInt("kills", 0)
        val itemsForged = o.optInt("itemsForged", 0)
        val fame = if (o.has("fame")) o.optInt("fame", 0) else kills * 4 + itemsForged * 3

        val player = PlayerState(
            x = o.optDouble("x", PLAYER_SPAWN.first.toDouble()),
            y = o.optDouble("y", PLAYER_SPAWN.second.toDouble()),
            facing = Direction.fromWire(o.optString("facing", "S")),
            hp = o.optDouble("hp", maxHp).coerceIn(0.0, maxHp),
            maxHp = maxHp,
            mp = o.optDouble("mp", maxMp).coerceIn(0.0, maxMp),
            maxMp = maxMp,
            stamina = o.optDouble("stamina", maxStam).coerceIn(0.0, maxStam),
            maxStamina = maxStam,
            gold = o.optInt("gold", 65),
            appearance = appearance,
            skills = skills,
            skillXp = skillXp,
            equipment = equipment,
            altWeapon = o.optJSONObject("altWeapon")?.let { decodeItem(it) },
            altOffhand = o.optJSONObject("altOffhand")?.let { decodeItem(it) },
            inventory = inventory,
            bankItems = bankItems,
            saddlebagTier = o.optInt("saddlebagTier", 0),
            activeBuffs = buffs,
            fishingStats = decodeFishingStats(o.optJSONObject("fishingStats")),
            contracts = contracts,
            kills = kills,
            itemsForged = itemsForged,
            reputation = o.optInt("reputation", 0),
            fame = fame,
            isDead = o.optBoolean("isDead", false),
            hunger = o.optDouble("hunger", 100.0).coerceIn(0.0, 100.0),
            hydration = o.optDouble("hydration", 100.0).coerceIn(0.0, 100.0),
            rest = o.optDouble("rest", 100.0).coerceIn(0.0, 100.0),
            exposureWet = o.optDouble("exposureWet", 0.0).coerceIn(0.0, 100.0),
            exposureCold = o.optDouble("exposureCold", 0.0).coerceIn(0.0, 100.0),
            exposureHeat = o.optDouble("exposureHeat", 0.0).coerceIn(0.0, 100.0),
            companions = companions,
            encounteredCreatures = encountered.toMutableList(),
            knownRumors = rumors.toMutableList(),
            knownChronicles = chronicles,
            discoveredRealms = realms,
            metNpcs = metNpcs,
            knownSpells = knownSpells.toMutableList(),
            activeSpellId = activeSpell,
            treasureClues = treasureClues,
            discoveredStructures = discoveredStructures,
            attunedWaystones = attunedWaystones,
            pinnedSpells = pinnedSpells,
            quickSpellSlots = quickSpellSlots,
            hintedSpells = hintedSpells,
            customWaypoint = customWp,
            defeatedElites = defeatedElites,
            defeatedBosses = defeatedBosses,
            readLoreBooks = readLoreBooks,
            unlockedMechanisms = unlockedMechanisms,
            claimedRelicChests = claimedRelicChests,
            combatStance = CombatStance.fromWire(o.optString("combatStance", "balanced")),
            activeBladeOil = BladeOilKind.fromWire(o.optString("activeBladeOil", "none")),
            bladeOilRemainingSec = o.optDouble("bladeOilRemainingSec", 0.0).coerceAtLeast(0.0),
            activeAmmoKind = SpecialAmmoKind.fromWire(o.optString("activeAmmoKind", "standard")),
            claimedRealmMilestones = claimedRealmMilestones,
            unlockedCartographerRecipes = unlockedCartographerRecipes,
            treasureHuntsCompleted = o.optInt("treasureHuntsCompleted", 0),
            spyglassCooldownSec = o.optDouble("spyglassCooldownSec", 0.0).coerceAtLeast(0.0),
            discoveredBlueprints = discoveredBlueprints,
            unlockedCraftingPerks = unlockedCraftingPerks,
            resolvedLoreShrines = resolvedLoreShrines,
            lastLodgingBonusDay = o.optInt("lastLodgingBonusDay", 0),
            tavernDiceWinsDay = o.optInt("tavernDiceWinsDay", 0),
            tavernDiceWinsCount = o.optInt("tavernDiceWinsCount", 0),
            tavernDiceLifetimeWins = max(o.optInt("tavernDiceLifetimeWins", 0), o.optInt("tavernDiceWinsCount", 0)),
            lastFestivalRibbonDay = o.optInt("lastFestivalRibbonDay", 0),
            difficulty = DifficultyMode.fromWire(o.optString("difficulty", "classic")),
            homesteadTier = o.optInt("homesteadTier", 0).coerceIn(0, 3),
            homesteadZone = o.optString("homesteadZone", "").takeIf { it.isNotBlank() }?.let { BiomeId.fromWire(it) },
            homesteadX = if (o.has("homesteadX") && !o.isNull("homesteadX")) o.optInt("homesteadX") else null,
            homesteadY = if (o.has("homesteadY") && !o.isNull("homesteadY")) o.optInt("homesteadY") else null,
            campStyle = CampStyle.fromWire(o.optString("campStyle", "pavilion")),
            houseMaterial = HouseMaterial.fromWire(o.optString("houseMaterial", "timber_thatch")),
            homesteadPrimaryColor = o.optString("homesteadPrimaryColor", "#b45309"),
            homesteadRoofColor = o.optString("homesteadRoofColor", "#7c2d12"),
            homesteadAccentColor = o.optString("homesteadAccentColor", "#fbbf24"),
            campDecorUnlocked = campDecorUnlocked,
            homesteadUpgrades = homesteadUpgrades,
            arenaBestWaveTier = o.optInt("arenaBestWaveTier", 0).coerceAtLeast(0),
            arenaTokens = o.optInt("arenaTokens", 0).coerceAtLeast(0),
            mythicSigils = o.optInt("mythicSigils", 0).coerceAtLeast(0),
            mythicRiftClears = o.optInt("mythicRiftClears", 0).coerceAtLeast(0),
            awakenedElitesSlain = o.optInt("awakenedElitesSlain", 0).coerceAtLeast(0),
            festivalRibbons = o.optInt("festivalRibbons", 0).coerceAtLeast(0),
            festivalsAttended = festivalsAttended,
            caravansRescued = o.optInt("caravansRescued", 0).coerceAtLeast(0),
            claimedDeeds = claimedDeeds,
            bountyGold = o.optInt("bountyGold", 0).coerceAtLeast(0),
            crimeHeat = o.optDouble("crimeHeat", 0.0).coerceIn(0.0, 100.0),
            totalPickpockets = o.optInt("totalPickpockets", 0).coerceAtLeast(0),
            totalHeists = o.optInt("totalHeists", 0).coerceAtLeast(0),
            lifetimeStolenValue = o.optInt("lifetimeStolenValue", 0).coerceAtLeast(0),
            pickpocketCooldowns = pickpocketCooldowns,
            totalNodesMined = o.optInt("totalNodesMined", 0).coerceAtLeast(0),
            totalTreesFelled = o.optInt("totalTreesFelled", 0).coerceAtLeast(0),
            totalFloraHarvested = o.optInt("totalFloraHarvested", 0).coerceAtLeast(0),
            totalRareHarvestEvents = o.optInt("totalRareHarvestEvents", 0).coerceAtLeast(0),
            totalToolsCrafted = o.optInt("totalToolsCrafted", 0).coerceAtLeast(0),
            gathererSenseCooldownSec = o.optDouble("gathererSenseCooldownSec", 0.0).coerceAtLeast(0.0),
            mysteryProgress = mutableMapOf<String, MysteryProgress>().apply {
                o.optJSONObject("mysteryProgress")?.let { obj ->
                    val keys = obj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        val mObj = obj.optJSONObject(k) ?: continue
                        val clues = mutableListOf<String>()
                        mObj.optJSONArray("foundClues")?.let { arr ->
                            for (i in 0 until arr.length()) arr.optString(i).takeIf { it.isNotBlank() }?.let { clues += it }
                        }
                        val chosen = mObj.optString("chosenBranchId", "").takeIf { it.isNotBlank() }
                        this[k] = MysteryProgress(
                            mysteryId = k,
                            stage = MysteryStage.fromWire(mObj.optString("stage", "unseen")),
                            foundClues = clues,
                            chosenBranchId = chosen,
                            solvedDay = mObj.optInt("solvedDay", 0).coerceAtLeast(0),
                        )
                    }
                }
            },
            bestiaryKills = mutableMapOf<String, Int>().apply {
                o.optJSONObject("bestiaryKills")?.let { obj ->
                    val keys = obj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        this[k] = obj.optInt(k, 0).coerceAtLeast(0)
                    }
                }
            },
            discoveredAnomalies = mutableMapOf<String, AnomalyDiscoveryRecord>().apply {
                o.optJSONObject("discoveredAnomalies")?.let { obj ->
                    val keys = obj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        val aObj = obj.optJSONObject(k) ?: continue
                        val kind = WorldAnomalyKind.fromWire(aObj.optString("kind", k)) ?: continue
                        val biome = BiomeId.fromWire(aObj.optString("firstBiome", BiomeId.VALENFORD.wire)) ?: BiomeId.VALENFORD
                        this[k] = AnomalyDiscoveryRecord(
                            kind = kind,
                            firstSeenDay = aObj.optInt("firstSeenDay", 1).coerceAtLeast(1),
                            sightings = aObj.optInt("sightings", 1).coerceAtLeast(1),
                            firstBiome = biome,
                        )
                    }
                }
            },
            receivedLetters = mutableListOf<String>().apply {
                val arr = o.optJSONArray("receivedLetters")
                if (arr != null) {
                    for (i in 0 until arr.length()) arr.optString(i).takeIf { it.isNotBlank() }?.let { add(it) }
                } else {
                    add("letter_bramwell_welcome")
                }
            },
            readLetters = mutableListOf<String>().apply {
                o.optJSONArray("readLetters")?.let { arr ->
                    for (i in 0 until arr.length()) arr.optString(i).takeIf { it.isNotBlank() }?.let { add(it) }
                }
            },
            worldAftermathTags = mutableListOf<String>().apply {
                o.optJSONArray("worldAftermathTags")?.let { arr ->
                    for (i in 0 until arr.length()) arr.optString(i).takeIf { it.isNotBlank() }?.let { add(it) }
                }
            },
        )
        normalizePlayerEquipment(player)
        return player
    }

    private fun encodeAppearance(a: CharacterAppearance): JSONObject = JSONObject().apply {
        put("name", a.name)
        put("origin", a.origin.wire)
        a.customSkills?.let { pair ->
            put("customSkills", JSONArray().apply {
                put(pair.first.wire)
                put(pair.second.wire)
            })
        }
        put("gender", a.gender.wire)
        put("skinColor", a.skinColor)
        put("hairStyle", a.hairStyle.wire)
        put("hairColor", a.hairColor)
        put("facialHair", a.facialHair.wire)
        put("eyeColor", a.eyeColor)
    }

    private fun decodeAppearance(o: JSONObject?): CharacterAppearance {
        if (o == null) {
            return CharacterAppearance(
                name = "Alden",
                origin = CharacterOrigin.WARRIOR,
                skinColor = "#dfb08c",
                hairStyle = HairStyle.SHORT,
                hairColor = "#6b4226",
            )
        }
        var customPair: Pair<SkillId, SkillId>? = null
        o.optJSONArray("customSkills")?.let { arr ->
            if (arr.length() >= 2) {
                val s1 = SkillId.fromWire(arr.optString(0))
                val s2 = SkillId.fromWire(arr.optString(1))
                if (s1 != null && s2 != null) customPair = s1 to s2
            }
        }
        return CharacterAppearance(
            name = o.optString("name", "Alden"),
            origin = CharacterOrigin.fromWire(o.optString("origin", "Warrior")),
            customSkills = customPair,
            gender = CharacterGender.fromWire(o.optString("gender", "male")),
            skinColor = o.optString("skinColor", "#dfb08c"),
            hairStyle = HairStyle.fromWire(o.optString("hairStyle", "short")),
            hairColor = o.optString("hairColor", "#6b4226"),
            facialHair = FacialHairStyle.fromWire(o.optString("facialHair", "none")),
            eyeColor = o.optString("eyeColor", "#3a2518"),
        )
    }

    private fun encodeItem(it: GameItem): JSONObject = JSONObject().apply {
        put("id", it.id)
        put("templateId", it.templateId)
        put("name", it.name)
        put("category", it.category.wire)
        if (it.slot != null) put("slot", it.slot.wire)
        put("stackable", it.stackable)
        put("quantity", it.quantity)
        put("baseValue", it.baseValue)
        if (it.weight != null) put("weight", it.weight)
        put("description", it.description)
        it.visuals?.let { v ->
            put("visuals", JSONObject().apply {
                put("archetype", v.archetype.wire)
                put("material", v.material.wire)
                put("style", v.style.wire)
                put("trim", v.trim.wire)
                put("dyeColor", v.dyeColor)
            })
        }
        it.quality?.let { put("quality", it.wire) }
        if (it.isSuperior) put("isSuperior", true)
        if (it.isUnidentified) put("isUnidentified", true)
        it.damage?.let { put("damage", it) }
        it.minDamage?.let { put("minDamage", it) }
        it.maxDamage?.let { put("maxDamage", it) }
        it.armor?.let { put("armor", it) }
        it.critBonus?.let { put("critBonus", it) }
        it.magicBonus?.let { put("magicBonus", it) }
        it.speedMod?.let { put("speedMod", it) }
        it.durability?.let { put("durability", it) }
        it.maxDurability?.let { put("maxDurability", it) }
        it.craftedBy?.let { put("craftedBy", it) }
        it.enchantment?.let { e ->
            put("enchantment", JSONObject().apply {
                put("id", e.id)
                put("suffix", e.suffix)
                put("label", e.label)
                put("minDmgBonus", e.minDmgBonus)
                put("maxDmgBonus", e.maxDmgBonus)
                put("armorBonus", e.armorBonus)
                put("magicBonus", e.magicBonus)
                put("critBonus", e.critBonus)
                put("speedBonus", e.speedBonus)
                put("durabilityBonus", e.durabilityBonus)
                e.procId?.let { put("procId", it) }
                e.procSummary?.let { put("procSummary", it) }
            })
        }
        it.statRollInfo?.let { s ->
            put("statRollInfo", JSONObject().apply {
                s.normalMinDmg?.let { put("normalMinDmg", JSONArray().apply { put(it.first); put(it.second) }) }
                s.normalMaxDmg?.let { put("normalMaxDmg", JSONArray().apply { put(it.first); put(it.second) }) }
                s.normalArmor?.let { put("normalArmor", JSONArray().apply { put(it.first); put(it.second) }) }
                s.normalMagic?.let { put("normalMagic", JSONArray().apply { put(it.first); put(it.second) }) }
                put("overLevelPct", s.overLevelPct)
                put("tierSteps", s.tierSteps)
            })
        }
        it.healHp?.let { put("healHp", it) }
        it.healMp?.let { put("healMp", it) }
        it.healStam?.let { put("healStam", it) }
        it.restoreFood?.let { put("restoreFood", it) }
        it.restoreWater?.let { put("restoreWater", it) }
        it.restoreRest?.let { put("restoreRest", it) }
        it.buffKind?.let { put("buffKind", it.wire) }
        it.buffDurationSec?.let { put("buffDurationSec", it) }
        it.buffLabel?.let { put("buffLabel", it) }
        it.buffSummary?.let { put("buffSummary", it) }
        it.buffColor?.let { put("buffColor", it) }
        it.setId?.let { put("setId", it) }
        if (it.locked) put("locked", true)
        if (it.isStolen) put("isStolen", true)
        if (it.sockets > 0) put("sockets", it.sockets)
        if (it.embeddedGems.isNotEmpty()) {
            put("embeddedGems", JSONArray().apply { it.embeddedGems.forEach { gem -> put(gem) } })
        }
        it.quenchedElement?.let { put("quenchedElement", it) }
        it.enchantmentBonus?.let { put("enchantmentBonus", it) }
        it.liningId?.let { put("liningId", it) }
        it.liningLabel?.let { put("liningLabel", it) }
        it.craftFocus?.let { put("craftFocus", it) }
    }

    private fun decodeItem(o: JSONObject): GameItem {
        val visuals = o.optJSONObject("visuals")?.let { v ->
            ItemVisuals(
                archetype = ItemArchetype.fromWire(v.optString("archetype")) ?: ItemArchetype.SHORTSWORD,
                material = MaterialId.fromWire(v.optString("material")),
                style = VisualStyle.fromWire(v.optString("style")),
                trim = TrimStyle.fromWire(v.optString("trim")),
                dyeColor = v.optString("dyeColor", "#ffffff"),
            )
        }
        val enchant = o.optJSONObject("enchantment")?.let { e ->
            ItemEnchantment(
                id = e.optString("id"),
                suffix = e.optString("suffix"),
                label = e.optString("label"),
                minDmgBonus = e.optInt("minDmgBonus", 0),
                maxDmgBonus = e.optInt("maxDmgBonus", 0),
                armorBonus = e.optInt("armorBonus", 0),
                magicBonus = e.optInt("magicBonus", 0),
                critBonus = e.optDouble("critBonus", 0.0),
                speedBonus = e.optDouble("speedBonus", 0.0),
                durabilityBonus = e.optInt("durabilityBonus", 0),
                procId = if (e.has("procId") && !e.isNull("procId")) e.optString("procId") else null,
                procSummary = if (e.has("procSummary") && !e.isNull("procSummary")) e.optString("procSummary") else null,
            )
        }
        fun optPair(arr: JSONArray?): Pair<Int, Int>? =
            if (arr != null && arr.length() >= 2) arr.optInt(0) to arr.optInt(1) else null

        val rollInfo = o.optJSONObject("statRollInfo")?.let { s ->
            ItemStatRollInfo(
                normalMinDmg = optPair(s.optJSONArray("normalMinDmg")),
                normalMaxDmg = optPair(s.optJSONArray("normalMaxDmg")),
                normalArmor = optPair(s.optJSONArray("normalArmor")),
                normalMagic = optPair(s.optJSONArray("normalMagic")),
                overLevelPct = s.optInt("overLevelPct", 0),
                tierSteps = s.optInt("tierSteps", 0),
            )
        }
        val embeddedGems = mutableListOf<String>()
        o.optJSONArray("embeddedGems")?.let { arr ->
            for (i in 0 until arr.length()) {
                val g = arr.optString(i)
                if (g.isNotEmpty()) embeddedGems += g
            }
        }
        val slotStr = if (o.has("slot") && !o.isNull("slot")) o.optString("slot") else null
        return GameItem(
            id = o.optString("id", "item_${System.nanoTime()}"),
            templateId = o.optString("templateId", "misc"),
            name = o.optString("name", "Item"),
            category = ItemCategory.fromWire(o.optString("category")),
            slot = normalizeEquipSlot(slotStr),
            stackable = o.optBoolean("stackable", false),
            quantity = max(1, o.optInt("quantity", 1)),
            baseValue = o.optInt("baseValue", 1),
            weight = if (o.has("weight") && !o.isNull("weight")) o.optDouble("weight") else null,
            description = o.optString("description", ""),
            visuals = visuals,
            quality = if (o.has("quality") && !o.isNull("quality")) QualityTier.fromWire(o.optString("quality")) else null,
            isSuperior = o.optBoolean("isSuperior", false),
            isUnidentified = o.optBoolean("isUnidentified", false),
            damage = if (o.has("damage") && !o.isNull("damage")) o.optInt("damage") else null,
            minDamage = if (o.has("minDamage") && !o.isNull("minDamage")) o.optInt("minDamage") else null,
            maxDamage = if (o.has("maxDamage") && !o.isNull("maxDamage")) o.optInt("maxDamage") else null,
            armor = if (o.has("armor") && !o.isNull("armor")) o.optInt("armor") else null,
            critBonus = if (o.has("critBonus") && !o.isNull("critBonus")) o.optDouble("critBonus") else null,
            magicBonus = if (o.has("magicBonus") && !o.isNull("magicBonus")) o.optInt("magicBonus") else null,
            speedMod = if (o.has("speedMod") && !o.isNull("speedMod")) o.optDouble("speedMod") else null,
            durability = if (o.has("durability") && !o.isNull("durability")) o.optInt("durability") else null,
            maxDurability = if (o.has("maxDurability") && !o.isNull("maxDurability")) o.optInt("maxDurability") else null,
            craftedBy = if (o.has("craftedBy") && !o.isNull("craftedBy")) o.optString("craftedBy") else null,
            enchantment = enchant,
            statRollInfo = rollInfo,
            sockets = o.optInt("sockets", 0).coerceIn(0, 3),
            embeddedGems = embeddedGems,
            quenchedElement = if (o.has("quenchedElement") && !o.isNull("quenchedElement")) o.optString("quenchedElement") else null,
            enchantmentBonus = if (o.has("enchantmentBonus") && !o.isNull("enchantmentBonus")) o.optDouble("enchantmentBonus") else null,
            liningId = if (o.has("liningId") && !o.isNull("liningId")) o.optString("liningId") else null,
            liningLabel = if (o.has("liningLabel") && !o.isNull("liningLabel")) o.optString("liningLabel") else null,
            craftFocus = if (o.has("craftFocus") && !o.isNull("craftFocus")) o.optString("craftFocus") else null,
            healHp = if (o.has("healHp") && !o.isNull("healHp")) o.optInt("healHp") else null,
            healMp = if (o.has("healMp") && !o.isNull("healMp")) o.optInt("healMp") else null,
            healStam = if (o.has("healStam") && !o.isNull("healStam")) o.optInt("healStam") else null,
            restoreFood = if (o.has("restoreFood") && !o.isNull("restoreFood")) o.optInt("restoreFood") else null,
            restoreWater = if (o.has("restoreWater") && !o.isNull("restoreWater")) o.optInt("restoreWater") else null,
            restoreRest = if (o.has("restoreRest") && !o.isNull("restoreRest")) o.optInt("restoreRest") else null,
            buffKind = if (o.has("buffKind") && !o.isNull("buffKind")) BuffKind.fromWire(o.optString("buffKind")) else null,
            buffDurationSec = if (o.has("buffDurationSec") && !o.isNull("buffDurationSec")) o.optInt("buffDurationSec") else null,
            buffLabel = if (o.has("buffLabel") && !o.isNull("buffLabel")) o.optString("buffLabel") else null,
            buffSummary = if (o.has("buffSummary") && !o.isNull("buffSummary")) o.optString("buffSummary") else null,
            buffColor = if (o.has("buffColor") && !o.isNull("buffColor")) o.optString("buffColor") else null,
            setId = if (o.has("setId") && !o.isNull("setId")) o.optString("setId") else null,
            locked = o.optBoolean("locked", false),
            isStolen = o.optBoolean("isStolen", false),
        )
    }

    private fun decodeItemList(arr: JSONArray?): MutableList<GameItem> {
        val list = mutableListOf<GameItem>()
        if (arr == null) return list
        for (i in 0 until arr.length()) {
            arr.optJSONObject(i)?.let { list += decodeItem(it) }
        }
        return list
    }

    private fun encodeFishingStats(f: FishingStats): JSONObject = JSONObject().apply {
        put("totalCaught", f.totalCaught)
        put("coffersOpened", f.coffersOpened)
        put("mapsFished", f.mapsFished)
        put("monstersHooked", f.monstersHooked)
        put("trashCaught", f.trashCaught)
        put("trashSalvaged", f.trashSalvaged)
        put("cursedCaught", f.cursedCaught)
        put("loreScrollsFound", f.loreScrollsFound)
        put("preferredLureId", f.preferredLureId ?: JSONObject.NULL)
        put("preferredRodId", f.preferredRodId ?: JSONObject.NULL)
        put("species", JSONObject().apply {
            for ((k, rec) in f.species) {
                put(k, JSONObject().apply {
                    put("count", rec.count)
                    put("heaviestLb", rec.heaviestLb)
                })
            }
        })
        put("claimedMilestones", JSONArray().apply { f.claimedMilestones.forEach { put(it) } })
    }

    private fun decodeFishingStats(o: JSONObject?): FishingStats {
        if (o == null) return createInitialFishingStats()
        val species = mutableMapOf<String, FishCatchRecord>()
        o.optJSONObject("species")?.let { spObj ->
            val keys = spObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val r = spObj.optJSONObject(k) ?: continue
                species[k] = FishCatchRecord(
                    count = r.optInt("count", 0),
                    heaviestLb = r.optDouble("heaviestLb", 0.0),
                )
            }
        }
        val milestones = mutableListOf<Int>()
        o.optJSONArray("claimedMilestones")?.let { arr ->
            for (i in 0 until arr.length()) milestones += arr.optInt(i)
        }
        return FishingStats(
            totalCaught = o.optInt("totalCaught", 0),
            coffersOpened = o.optInt("coffersOpened", 0),
            mapsFished = o.optInt("mapsFished", 0),
            monstersHooked = o.optInt("monstersHooked", 0),
            trashCaught = o.optInt("trashCaught", 0),
            trashSalvaged = o.optInt("trashSalvaged", 0),
            cursedCaught = o.optInt("cursedCaught", 0),
            loreScrollsFound = o.optInt("loreScrollsFound", 0),
            preferredLureId = o.optString("preferredLureId", "").ifBlank { null },
            preferredRodId = o.optString("preferredRodId", "").ifBlank { null },
            species = species,
            claimedMilestones = milestones,
        )
    }

    private fun encodeContract(c: GuildContract): JSONObject = JSONObject().apply {
        put("id", c.id)
        put("title", c.title)
        put("kind", c.kind.wire)
        put("targetKey", c.targetKey)
        put("targetLabel", c.targetLabel)
        put("progress", c.progress)
        put("goal", c.goal)
        put("rewardGold", c.rewardGold)
        put("rewardFame", c.rewardFame)
        put("rewardRep", c.rewardRep)
        put("rewardSkill", c.rewardSkill.wire)
        put("rewardXp", c.rewardXp)
        put("completed", c.completed)
        put("claimed", c.claimed)
        if (c.isAwakenedHunt) put("isAwakenedHunt", true)
        c.eliteId?.let { put("eliteId", it) }
    }

    private fun decodeContract(o: JSONObject): GuildContract = GuildContract(
        id = o.optString("id", "contract"),
        title = o.optString("title", "Bounty Contract"),
        kind = ContractKind.fromWire(o.optString("kind")),
        targetKey = o.optString("targetKey", "wolf"),
        targetLabel = o.optString("targetLabel", "Creatures"),
        progress = o.optInt("progress", 0),
        goal = max(1, o.optInt("goal", 3)),
        rewardGold = o.optInt("rewardGold", 45),
        rewardFame = o.optInt("rewardFame", 15),
        rewardRep = o.optInt("rewardRep", 5),
        rewardSkill = SkillId.fromWire(o.optString("rewardSkill")) ?: SkillId.SWORDSMANSHIP,
        rewardXp = o.optDouble("rewardXp", 1.5),
        completed = o.optBoolean("completed", false),
        claimed = o.optBoolean("claimed", false),
        isAwakenedHunt = o.optBoolean("isAwakenedHunt", false),
        eliteId = if (o.has("eliteId") && !o.isNull("eliteId")) o.optString("eliteId") else null,
    )

    private fun encodeCompanion(c: TamedCompanion): JSONObject = JSONObject().apply {
        put("id", c.id)
        put("kind", c.kind.wire)
        put("name", c.name)
        put("x", c.x)
        put("y", c.y)
        put("facing", c.facing.wire)
        put("hp", c.hp)
        put("maxHp", c.maxHp)
        put("damage", c.damage)
        put("speed", c.speed)
        put("attackRange", c.attackRange)
        put("stance", c.stance.wire)
        put("active", c.active)
        put("isBoss", c.isBoss)
        put("rarityLabel", c.rarityLabel.wire)
        put("companionRole", c.companionRole.wire)
        put("isRanged", c.isRanged)
        c.projectileColor?.let { put("projectileColor", it) }
        c.tamedAtZone?.let { put("tamedAtZone", it.wire) }
        put("tameCount", c.tameCount)
        put("upgradeCount", c.upgradeCount)
        put("bonusHp", c.bonusHp)
        put("bonusDamage", c.bonusDamage)
        put("bonusSpeed", c.bonusSpeed)
        c.baseMaxHp?.let { put("baseMaxHp", it) }
        c.baseDamage?.let { put("baseDamage", it) }
        put("level", c.level)
        put("xp", c.xp)
        put("bondRank", c.bondRank)
        put("bondXp", c.bondXp)
        put("awakeningStage", c.awakeningStage)
    }

    private fun decodeCompanion(o: JSONObject): TamedCompanion? {
        val kind = EnemyKind.fromWire(o.optString("kind")) ?: return null
        return TamedCompanion(
            id = o.optString("id", "comp_${System.nanoTime()}"),
            kind = kind,
            name = o.optString("name", kind.wire),
            x = o.optDouble("x", PLAYER_SPAWN.first.toDouble()),
            y = o.optDouble("y", PLAYER_SPAWN.second.toDouble()),
            facing = Direction.fromWire(o.optString("facing", "S")),
            hp = o.optDouble("hp", 40.0),
            maxHp = o.optDouble("maxHp", 40.0),
            damage = o.optDouble("damage", 8.0),
            speed = o.optDouble("speed", 3.6),
            attackRange = o.optDouble("attackRange", 1.3),
            attackCooldown = 0.0,
            stance = CompanionStance.fromWire(o.optString("stance", "assist")),
            active = o.optBoolean("active", false),
            isBoss = o.optBoolean("isBoss", false),
            rarityLabel = CreatureRarity.fromWire(o.optString("rarityLabel")),
            companionRole = CompanionRole.entries.firstOrNull { it.wire == o.optString("companionRole") } ?: CompanionRole.MELEE,
            isRanged = o.optBoolean("isRanged", false),
            projectileColor = if (o.has("projectileColor") && !o.isNull("projectileColor")) o.optString("projectileColor") else null,
            tamedAtZone = if (o.has("tamedAtZone") && !o.isNull("tamedAtZone")) BiomeId.fromWire(o.optString("tamedAtZone")) else null,
            tameCount = max(1, o.optInt("tameCount", 1)),
            upgradeCount = o.optInt("upgradeCount", 0),
            bonusHp = o.optDouble("bonusHp", 0.0),
            bonusDamage = o.optDouble("bonusDamage", 0.0),
            bonusSpeed = o.optDouble("bonusSpeed", 0.0),
            baseMaxHp = if (o.has("baseMaxHp") && !o.isNull("baseMaxHp")) o.optDouble("baseMaxHp") else null,
            baseDamage = if (o.has("baseDamage") && !o.isNull("baseDamage")) o.optDouble("baseDamage") else null,
            level = max(1, o.optInt("level", 1)),
            xp = o.optDouble("xp", 0.0),
            bondRank = o.optInt("bondRank", 1).coerceIn(1, 5),
            bondXp = o.optDouble("bondXp", 0.0).coerceIn(0.0, 100.0),
            awakeningStage = o.optInt("awakeningStage", 0).coerceIn(0, 3),
        )
    }

    private fun encodeQuest(q: QuestProgress): JSONObject = JSONObject().apply {
        put("id", q.id)
        put("stage", q.stage)
        if (q.branch != null) put("branch", q.branch) else put("branch", JSONObject.NULL)
        put("subProgress", q.subProgress)
    }

    private fun encodeEconomy(e: EconomyState): JSONObject = JSONObject().apply {
        put("supplyDemand", JSONObject().apply {
            for ((k, v) in e.supplyDemand) put(k, v)
        })
        e.activeEvent?.let { evt ->
            put("activeEvent", JSONObject().apply {
                put("id", evt.id)
                put("title", evt.title)
                put("description", evt.description)
                put("remainingSec", evt.remainingSec)
                put("modifiers", JSONObject().apply {
                    for ((k, v) in evt.modifiers) put(k, v)
                })
            })
        }
        put("tickTimer", e.tickTimer)
    }

    private fun decodeEconomy(o: JSONObject?): EconomyState {
        val firstEvt = MARKET_EVENTS.first()
        if (o == null) {
            return EconomyState(
                supplyDemand = mutableMapOf(),
                activeEvent = MarketEvent(firstEvt.id, firstEvt.title, firstEvt.description, firstEvt.modifiers, 95.0),
                tickTimer = 0.0,
            )
        }
        val sd = mutableMapOf<String, Double>()
        o.optJSONObject("supplyDemand")?.let { sdObj ->
            val keys = sdObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                sd[k] = sdObj.optDouble(k, 1.0)
            }
        }
        val evt = o.optJSONObject("activeEvent")?.let { eo ->
            val mods = mutableMapOf<String, Double>()
            eo.optJSONObject("modifiers")?.let { mo ->
                val keys = mo.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    mods[k] = mo.optDouble(k, 0.0)
                }
            }
            MarketEvent(
                id = eo.optString("id", firstEvt.id),
                title = eo.optString("title", firstEvt.title),
                description = eo.optString("description", firstEvt.description),
                modifiers = mods,
                remainingSec = eo.optDouble("remainingSec", 95.0),
            )
        } ?: MarketEvent(firstEvt.id, firstEvt.title, firstEvt.description, firstEvt.modifiers, 95.0)
        return EconomyState(
            supplyDemand = sd,
            activeEvent = evt,
            tickTimer = o.optDouble("tickTimer", 0.0),
        )
    }

    private fun encodeCorpse(c: PlayerCorpse): JSONObject = JSONObject().apply {
        put("id", c.id)
        put("x", c.x)
        put("y", c.y)
        put("name", c.name)
        put("gold", c.gold)
        put("items", JSONArray().apply { c.items.forEach { put(encodeItem(it)) } })
        c.zoneId?.let { put("zoneId", it.wire) }
        c.interiorId?.let { put("interiorId", it) }
    }

    private fun decodeCorpse(o: JSONObject, isSeparated: Boolean): PlayerCorpse = PlayerCorpse(
        id = o.optString("id", "corpse_${System.nanoTime()}"),
        x = if (isSeparated) o.optDouble("x", PLAYER_SPAWN.first.toDouble()) else PLAYER_SPAWN.first.toDouble() + 2.0,
        y = if (isSeparated) o.optDouble("y", PLAYER_SPAWN.second.toDouble()) else PLAYER_SPAWN.second.toDouble() + 2.0,
        name = o.optString("name", "Traveler"),
        gold = o.optInt("gold", 0),
        items = decodeItemList(o.optJSONArray("items")),
        zoneId = if (isSeparated) BiomeId.fromWire(o.optString("zoneId")) else BiomeId.VALENFORD,
        interiorId = if (isSeparated && o.has("interiorId") && !o.isNull("interiorId")) o.optString("interiorId") else null,
    )

    private fun encodeGroundLoot(g: GroundLoot): JSONObject = JSONObject().apply {
        put("id", g.id)
        put("x", g.x)
        put("y", g.y)
        put("gold", g.gold)
        put("items", JSONArray().apply { g.items.forEach { put(encodeItem(it)) } })
        put("ttl", g.ttl)
        put("pickupCooldown", g.pickupCooldown)
        g.zoneId?.let { put("zoneId", it.wire) }
        g.interiorId?.let { put("interiorId", it) }
    }

    private fun decodeGroundLoot(o: JSONObject): GroundLoot = GroundLoot(
        id = o.optString("id", "loot_${System.nanoTime()}"),
        x = o.optDouble("x", PLAYER_SPAWN.first.toDouble()),
        y = o.optDouble("y", PLAYER_SPAWN.second.toDouble()),
        gold = o.optInt("gold", 0),
        items = decodeItemList(o.optJSONArray("items")),
        ttl = o.optDouble("ttl", 120.0),
        pickupCooldown = o.optDouble("pickupCooldown", 0.0),
        zoneId = BiomeId.fromWire(o.optString("zoneId")),
        interiorId = if (o.has("interiorId") && !o.isNull("interiorId")) o.optString("interiorId") else null,
    )
}
