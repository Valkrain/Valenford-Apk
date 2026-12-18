package com.example.game.data

import com.example.game.model.*
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

private fun round2(v: Double): Double = (v * 100.0).roundToInt() / 100.0
private fun round3(v: Double): Double = (v * 1000.0).roundToInt() / 1000.0

fun getCartographyRevealRadius(level: Double): Int =
    11 + floor(level.coerceIn(0.0, 100.0) / 18.0).toInt()

fun getCartographySecretSenseRange(level: Double): Int =
    11 + floor(level.coerceIn(0.0, 100.0) * 0.14).toInt()

fun getCartographyTreasureChance(level: Double): Double =
    round3(0.04 + min(0.24, max(0.0, level) * 0.0024))

private data class CuratedTreasureSpot(
    val title: String,
    val zoneId: BiomeId,
    val x: Int,
    val y: Int,
    val tier: Int,
)

private val CURATED_TREASURE_SPOTS = listOf(
    CuratedTreasureSpot("Buried Ranger Stash", BiomeId.WOODS, 118, 274, 1),
    CuratedTreasureSpot("Mossbrook Hollow Cache", BiomeId.WOODS, 76, 208, 1),
    CuratedTreasureSpot("Elderwood Bough Stash", BiomeId.WOODS, 266, 126, 1),
    CuratedTreasureSpot("Pirate Tide-Chest", BiomeId.COAST, 112, 242, 1),
    CuratedTreasureSpot("Driftwood Smuggler Cache", BiomeId.COAST, 264, 242, 1),
    CuratedTreasureSpot("Silverwind Bend Coffer", BiomeId.COAST, 132, 116, 1),
    CuratedTreasureSpot("Prospector's Lost Strongbox", BiomeId.IRONCRAG, 128, 214, 2),
    CuratedTreasureSpot("Raider Paymaster Coffer", BiomeId.IRONCRAG, 244, 162, 2),
    CuratedTreasureSpot("Highland Vein Lockbox", BiomeId.IRONCRAG, 318, 238, 2),
    CuratedTreasureSpot("Cinder-Vault Strongbox", BiomeId.CALDERA, 142, 228, 3),
    CuratedTreasureSpot("Obsidian Hermit Cache", BiomeId.CALDERA, 248, 134, 3),
    CuratedTreasureSpot("Ashfall Reliquary Chest", BiomeId.CALDERA, 268, 262, 3),
    CuratedTreasureSpot("Sunken Catacomb Coffer", BiomeId.RUINS, 126, 148, 3),
    CuratedTreasureSpot("Barrow Warden Strongbox", BiomeId.RUINS, 268, 246, 3),
    CuratedTreasureSpot("Forgotten Reliquary Cache", BiomeId.RUINS, 148, 312, 3),
)

fun generateTreasureClue(
    cartographyLevel: Double,
    existingClues: List<TreasureMapClue> = emptyList(),
    preferredZone: BiomeId? = null,
): TreasureMapClue {
    val activeKeys = existingClues.map { "${it.zoneId.wire}:${it.x},${it.y}" }.toSet()
    val maxTier = when {
        cartographyLevel >= 45.0 -> 3
        cartographyLevel >= 18.0 -> 2
        else -> 1
    }

    var pool = CURATED_TREASURE_SPOTS.filter { sp ->
        sp.tier <= maxTier && !activeKeys.contains("${sp.zoneId.wire}:${sp.x},${sp.y}")
    }
    if (pool.isEmpty()) {
        pool = CURATED_TREASURE_SPOTS.filter { sp -> !activeKeys.contains("${sp.zoneId.wire}:${sp.x},${sp.y}") }
    }
    if (pool.isEmpty()) pool = CURATED_TREASURE_SPOTS

    if (preferredZone != null && preferredZone != BiomeId.VALENFORD) {
        val localPool = pool.filter { it.zoneId == preferredZone }
        if (localPool.isNotEmpty() && Random.nextDouble() < 0.65) {
            pool = localPool
        }
    }

    val picked = pool.random()
    return TreasureMapClue(
        id = "clue_${System.currentTimeMillis()}_${Random.nextInt(1000, 9999)}",
        title = picked.title,
        zoneId = picked.zoneId,
        x = picked.x,
        y = picked.y,
        tier = picked.tier,
    )
}

const val DAY_CYCLE_SECONDS = 2400.0

data class ExplorationEventFind(
    val label: String,
    val gold: Int,
    val items: List<GameItem>,
    val colorHex: String,
)

fun rollExplorationEventDrop(
    zoneId: BiomeId,
    cartographyLevel: Double,
    dayPhase: DayPhase = DayPhase.DAY,
): ExplorationEventFind? {
    if (zoneId == BiomeId.VALENFORD) return null
    val triggerChance = 0.03 + min(0.05, max(0.0, cartographyLevel) * 0.0005)
    if (Random.nextDouble() > triggerChance) return null

    val mapChance = getCartographyTreasureChance(cartographyLevel)
    if (Random.nextDouble() < mapChance) {
        val chartRoll = Random.nextDouble()
        val (tplId, label) = when {
            chartRoll < 0.18 && cartographyLevel >= 12.0 -> "dungeon_vault_chart" to "Dungeon Vault Chart"
            chartRoll < 0.44 -> "riddle_treasure_scroll" to "Encrypted Riddle Scroll"
            chartRoll < 0.62 -> "guild_survey_chart" to "Surveyor's Chart"
            else -> "treasure_map" to (if (dayPhase == DayPhase.NIGHT) "Starlit Treasure Map" else "Chartered Treasure Map")
        }
        val mapItem = createItemFromTemplate(tplId, 1)
        return ExplorationEventFind(
            label = label,
            gold = 8 + Random.nextInt(14),
            items = listOf(mapItem),
            colorHex = "#fbbf24",
        )
    }

    val byZone = when (zoneId) {
        BiomeId.WOODS -> listOf("arcane_herb", "fey_dust", "yew_timber", "taming_treat", "mana_potion")
        BiomeId.COAST -> listOf("arcane_herb", "spiced_cider", "silken_snare", "copper_ingot", "healing_potion")
        BiomeId.IRONCRAG -> listOf("iron_ore", "coal", "mithril_ore", "bandage", "ember_lure")
        BiomeId.CALDERA -> listOf("mithril_ore", "obsidian_shard", "wyvern_scale", "healing_potion", "ember_lure")
        BiomeId.RUINS -> listOf("ectoplasm", "obsidian_shard", "mithril_ore", "mana_potion", "rune_tether")
        BiomeId.VALENFORD -> emptyList()
    }
    val phasePool = when (dayPhase) {
        DayPhase.DAWN -> listOf("arcane_herb", "spring_waterskin", "fey_dust")
        DayPhase.DAY -> listOf("trail_rations", "iron_ingot", "bandage")
        DayPhase.DUSK -> listOf("spiced_cider", "silken_snare", "ember_lure")
        DayPhase.NIGHT -> listOf("ectoplasm", "fey_dust", "rune_tether", "mana_potion")
    }
    val table = if (Random.nextDouble() < 0.3) phasePool else byZone
    val templateId = table.random()
    val qty = if (Random.nextDouble() < 0.25 + cartographyLevel * 0.003) 2 else 1
    val item = createItemFromTemplate(templateId, qty)
    val gold = (if (zoneId == BiomeId.RUINS || zoneId == BiomeId.CALDERA) 18 else if (zoneId == BiomeId.IRONCRAG) 12 else 8) + Random.nextInt(15)
    val color = when (dayPhase) {
        DayPhase.NIGHT -> "#a78bfa"
        DayPhase.DUSK -> "#fb923c"
        else -> "#34d399"
    }
    return ExplorationEventFind(item.name, gold, listOf(item), color)
}

enum class TimeRealmEventKind { LOOT_DROP, VITAL_BOON, MARKET_SHIFT, SIGHTING, SURVEY_CLEAR }

data class TimeRealmEventResult(
    val id: String,
    val phase: DayPhase,
    val kind: TimeRealmEventKind,
    val title: String,
    val floatText: String,
    val statusMessage: String,
    val colorHex: String,
    val gold: Int = 0,
    val items: List<GameItem> = emptyList(),
    val restoreHp: Int = 0,
    val restoreMp: Int = 0,
    val restoreStam: Int = 0,
    val restoreWater: Int = 0,
    val restoreRest: Int = 0,
    val skillBonus: Pair<SkillId, Double>? = null,
    val revealBonusRadius: Int = 0,
    val marketShift: Map<String, Double>? = null,
    val spawnCreature: SpawnedEncounterSpec? = null,
)

fun rollTimeSpecificRealmEvent(
    zoneId: BiomeId,
    dayPhase: DayPhase,
    cartographyLevel: Double,
    mercantileLevel: Double,
    isIndoors: Boolean,
    hpRatio: Double,
): TimeRealmEventResult? {
    val candidates = mutableListOf<() -> TimeRealmEventResult>()
    when (dayPhase) {
        DayPhase.DAWN -> {
            if (zoneId != BiomeId.CALDERA) {
                candidates += {
                    val rare = Random.nextDouble() < 0.32 + cartographyLevel * 0.002
                    val it = createItemFromTemplate(if (rare) "fey_dust" else "arcane_herb", 1)
                    TimeRealmEventResult(
                        "dawn_herbal_dew", DayPhase.DAWN, TimeRealmEventKind.VITAL_BOON, "Morning Dew Bloom",
                        "Dawn Dew: +Stam & Moonleaf",
                        "Dawn Event — Cool morning dew revives your stride and reveals wild Moonleaf.",
                        "#f6ad7b", items = listOf(it), restoreStam = 20, restoreWater = 16,
                        skillBonus = SkillId.CARTOGRAPHY to 0.25,
                    )
                }
            }
            candidates += {
                val it = createItemFromTemplate(if (Random.nextBoolean()) "hearth_bread" else "trail_rations", 1)
                TimeRealmEventResult(
                    "dawn_caravan_dispatch", DayPhase.DAWN, TimeRealmEventKind.MARKET_SHIFT, "First-Light Caravan",
                    "Dawn Caravan Shift!",
                    "Dawn Event — Early supply wagons roll along the valley road, shifting trade rates and leaving a stray parcel.",
                    "#fbbf24", gold = 10 + Random.nextInt(14), items = listOf(it),
                    marketShift = mapOf("coal" to -0.14, "iron_ingot" to -0.1, "copper_ingot" to 0.12),
                )
            }
            if (!isIndoors) {
                candidates += {
                    TimeRealmEventResult(
                        "dawn_horizon_clear", DayPhase.DAWN, TimeRealmEventKind.SURVEY_CLEAR, "Crisp Dawn Sightline",
                        "Dawn Mist Lifts!",
                        "Dawn Event — Rising sunlight scatters the mist, expanding your horizon and sharpening your bearings.",
                        "#fde68a", restoreMp = 18, revealBonusRadius = 19,
                        skillBonus = SkillId.CARTOGRAPHY to 0.45,
                    )
                }
            }
            if (!isIndoors && (zoneId == BiomeId.WOODS || zoneId == BiomeId.COAST)) {
                candidates += {
                    TimeRealmEventResult(
                        "dawn_star_fawn", DayPhase.DAWN, TimeRealmEventKind.SIGHTING, "Dawn-Strider Sighting",
                        "A Star Fawn appears at dawn!",
                        "Dawn Event — A shy Star Fawn steps into the first light nearby (Tame).",
                        "#f9a8d4",
                        spawnCreature = SpawnedEncounterSpec(
                            EnemyKind.STAR_FAWN, "Dawn Star-Fawn", 48.0, 6.0, 3.1,
                            CreatureDisposition.FRIENDLY, false, 1.5, 6 to 14, listOf("arcane_herb", "fey_dust", "cured_hide"),
                        ),
                    )
                }
            }
        }
        DayPhase.DAY -> {
            candidates += {
                val picked = listOf("bandage", "spring_waterskin", "taming_treat", "copper_ingot").random()
                val it = createItemFromTemplate(picked, 1)
                TimeRealmEventResult(
                    "day_tinker_satchel", DayPhase.DAY, TimeRealmEventKind.LOOT_DROP, "Passing Tinker Satchel",
                    "Road Tinker Parcel!",
                    "Daylight Event — A hurried road caravan dropped a travel satchel nearby.",
                    "#f5e6c4", gold = 14 + Random.nextInt(16), items = listOf(it),
                )
            }
            if (!isIndoors && zoneId != BiomeId.VALENFORD) {
                candidates += {
                    val findMap = Random.nextDouble() < min(0.32, 0.08 + cartographyLevel * 0.0025)
                    val tpl = when {
                        findMap -> "treasure_map"
                        zoneId == BiomeId.CALDERA -> "obsidian_shard"
                        zoneId == BiomeId.RUINS -> "mithril_ore"
                        zoneId == BiomeId.IRONCRAG -> "iron_ore"
                        else -> "yew_timber"
                    }
                    val it = createItemFromTemplate(tpl, 1)
                    TimeRealmEventResult(
                        "day_sunlit_glint", DayPhase.DAY, TimeRealmEventKind.LOOT_DROP, "High-Sun Glint",
                        if (findMap) "Sun-Glint: Treasure Map!" else "Sun-Glint Cache!",
                        "Daylight Event — Midday glare catches a ${it.name} just off the path.",
                        "#fbbf24", gold = 12 + Random.nextInt(18), items = listOf(it),
                    )
                }
            }
            candidates += {
                val dividend = if (mercantileLevel >= 15.0) 14 + floor(mercantileLevel * 0.25).toInt() else 0
                TimeRealmEventResult(
                    "day_midday_trade", DayPhase.DAY, TimeRealmEventKind.MARKET_SHIFT, "Midday Market Bell",
                    if (dividend > 0) "Trade Surge (+${dividend}g)" else "Midday Market Surge",
                    if (dividend > 0) "Daylight Event — Guild demand surges across Valenford; your trade ties yield +${dividend}g."
                    else "Daylight Event — Midday guild bells shift demand for forged goods and timber across the realm.",
                    "#34d399", gold = dividend,
                    marketShift = mapOf("iron_ingot" to 0.16, "yew_timber" to 0.14, "healing_potion" to 0.12),
                    skillBonus = SkillId.MERCANTILE to 0.3,
                )
            }
        }
        DayPhase.DUSK -> {
            if (zoneId == BiomeId.COAST || zoneId == BiomeId.IRONCRAG || zoneId == BiomeId.RUINS) {
                candidates += {
                    val mapRoll = Random.nextDouble() < min(0.34, 0.1 + cartographyLevel * 0.0025)
                    val it = createItemFromTemplate(
                        if (mapRoll) "treasure_map" else if (zoneId == BiomeId.COAST) "silken_snare" else "spiced_cider", 1,
                    )
                    TimeRealmEventResult(
                        "dusk_smuggler_drift", DayPhase.DUSK, TimeRealmEventKind.LOOT_DROP, "Twilight Smuggler Cache",
                        "Dusk Stash Spotted!",
                        "Dusk Event — Long twilight shadows reveal a ${it.name} nearby.",
                        "#fb923c", gold = 18 + Random.nextInt(18), items = listOf(it),
                    )
                }
            }
            if (zoneId == BiomeId.CALDERA || zoneId == BiomeId.IRONCRAG) {
                candidates += {
                    val it = createItemFromTemplate(if (zoneId == BiomeId.CALDERA) "mithril_ore" else "coal", 2)
                    TimeRealmEventResult(
                        "dusk_ember_vent", DayPhase.DUSK, TimeRealmEventKind.LOOT_DROP, "Cooling Vent Seam",
                        "Twilight Ore Seam!",
                        "Dusk Event — Cooling evening air cracks a shallow seam, spilling ore nearby.",
                        "#f97316", gold = 10 + Random.nextInt(14), items = listOf(it),
                    )
                }
            }
            candidates += {
                val items = if (Random.nextDouble() < 0.45) listOf(createItemFromTemplate("spiced_cider", 1)) else emptyList()
                TimeRealmEventResult(
                    "dusk_lantern_vigil", DayPhase.DUSK, TimeRealmEventKind.VITAL_BOON, "Dusk Brazier Vigil",
                    "Dusk Warmth: +Rest & MP",
                    "Dusk Event — As twilight settles, hearth-warmth steadies your breath and spirit.",
                    "#e8886f", items = items, restoreRest = 18, restoreMp = 16,
                )
            }
            if (!isIndoors && (zoneId == BiomeId.WOODS || zoneId == BiomeId.CALDERA)) {
                candidates += {
                    TimeRealmEventResult(
                        "dusk_lantern_wisp", DayPhase.DUSK, TimeRealmEventKind.SIGHTING, "Twilight Wisp Drift",
                        "A Lantern Wisp drifts by!",
                        "Dusk Event — A glowing Lantern Wisp floats out of the twilight brush (Tame).",
                        "#fbbf24",
                        spawnCreature = SpawnedEncounterSpec(
                            EnemyKind.LANTERN_WISP, "Twilight Lantern-Wisp", 58.0, 11.0, 2.9,
                            CreatureDisposition.NEUTRAL, true, 4.8, 12 to 24, listOf("fey_dust", "arcane_herb", "rune_tether"),
                        ),
                    )
                }
            }
        }
        DayPhase.NIGHT -> {
            candidates += {
                val tpl = if (zoneId == BiomeId.RUINS) "ectoplasm" else if (Random.nextBoolean()) "fey_dust" else "arcane_herb"
                val it = createItemFromTemplate(tpl, 1)
                TimeRealmEventResult(
                    "night_starfall_wisp", DayPhase.NIGHT, TimeRealmEventKind.VITAL_BOON, "Starfall Aether Convergence",
                    "Starfall Boon: +MP & Magery",
                    "Night Event — Pale starlight pools around you, surging Mana and arcane focus.",
                    "#93c5fd", items = listOf(it), restoreMp = 30, skillBonus = SkillId.MAGERY to 0.45,
                )
            }
            if (zoneId != BiomeId.VALENFORD) {
                candidates += {
                    val tpl = when (zoneId) {
                        BiomeId.RUINS -> "ectoplasm"
                        BiomeId.CALDERA -> "wyvern_scale"
                        else -> "rune_tether"
                    }
                    val it = createItemFromTemplate(tpl, 1)
                    TimeRealmEventResult(
                        "night_pale_reliquary", DayPhase.NIGHT, TimeRealmEventKind.LOOT_DROP, "Moonlit Reliquary Find",
                        "Moonlit Cache Uncovered!",
                        "Night Event — Cold moonlight catches a forgotten ${it.name} nearby.",
                        "#c084fc", gold = 20 + Random.nextInt(20), items = listOf(it),
                    )
                }
            }
            if (!isIndoors && (zoneId == BiomeId.WOODS || zoneId == BiomeId.COAST)) {
                candidates += {
                    TimeRealmEventResult(
                        "night_lumimoth_flight", DayPhase.NIGHT, TimeRealmEventKind.SIGHTING, "Nocturnal Lumimoth",
                        "A Rare Lumimoth flutters near!",
                        "Night Event — A radiant Lumimoth glides through the night air (Tame).",
                        "#a78bfa",
                        spawnCreature = SpawnedEncounterSpec(
                            EnemyKind.LUMIMOTH, "Moonwing Lumimoth", 52.0, 9.0, 3.2,
                            CreatureDisposition.FRIENDLY, true, 4.5, 10 to 20, listOf("fey_dust", "arcane_herb"),
                        ),
                    )
                }
            }
            if (!isIndoors && zoneId != BiomeId.VALENFORD && hpRatio >= 0.35) {
                candidates += {
                    val spec = when (zoneId) {
                        BiomeId.WOODS -> SpawnedEncounterSpec(
                            EnemyKind.WOLF, "Night-Stalker Wolf", 64.0, 13.0, 3.55,
                            CreatureDisposition.HOSTILE, false, 1.5, 12 to 24, listOf("cured_hide", "taming_treat", "roasted_venison"),
                        )
                        BiomeId.COAST -> SpawnedEncounterSpec(
                            EnemyKind.TIDE_DRAKE, "Moon-Tide Drake", 86.0, 16.0, 3.2,
                            CreatureDisposition.HOSTILE, true, 5.0, 18 to 32, listOf("silken_snare", "spiced_cider", "mana_potion"),
                        )
                        BiomeId.IRONCRAG -> SpawnedEncounterSpec(
                            EnemyKind.BANDIT_ARCHER, "Midnight Highwayman", 76.0, 15.0, 3.15,
                            CreatureDisposition.HOSTILE, true, 5.6, 22 to 38, listOf("iron_ore", "bandage", "treasure_map"),
                        )
                        BiomeId.CALDERA -> SpawnedEncounterSpec(
                            EnemyKind.EMBER_SALAMANDER, "Night-Cinder Salamander", 105.0, 20.0, 3.35,
                            CreatureDisposition.HOSTILE, true, 5.2, 26 to 44, listOf("wyvern_scale", "obsidian_shard", "ember_lure"),
                        )
                        else -> SpawnedEncounterSpec(
                            EnemyKind.SKELETON, "Midnight Bone-Reaver", 108.0, 21.0, 3.1,
                            CreatureDisposition.HOSTILE, false, 1.5, 28 to 46, listOf("ectoplasm", "mana_potion", "rune_tether"),
                        )
                    }
                    TimeRealmEventResult(
                        "night_nocturnal_prowl", DayPhase.NIGHT, TimeRealmEventKind.SIGHTING, "Nocturnal Prowler",
                        "${spec.name} stalks the night!",
                        "Night Event — A ${spec.name} emerges from the darkness nearby!",
                        "#ef4444", spawnCreature = spec,
                    )
                }
            }
        }
    }
    if (candidates.isEmpty()) return null
    return candidates.random().invoke()
}

data class TreasureDigLoot(val gold: Int, val items: List<GameItem>)

fun rollTreasureDigLoot(
    tier: Int,
    zoneId: BiomeId,
    cartographyLevel: Double,
): TreasureDigLoot {
    val baseGold = when (tier) { 3 -> 130; 2 -> 75; else -> 42 }
    val gold = baseGold + Random.nextInt(max(1, tier * 35)) + (cartographyLevel * 0.8).roundToInt()

    val items = mutableListOf<GameItem>()
    val supplyPool = when (tier) {
        3 -> listOf("mithril_ingot", "obsidian_shard", "wyvern_scale", "ectoplasm", "soul_seal", "healing_potion", "mana_potion")
        2 -> listOf("iron_ingot", "steel_ingot", "fey_dust", "spider_venom", "rune_tether", "healing_potion")
        else -> listOf("copper_ingot", "yew_timber", "arcane_herb", "taming_treat", "healing_potion", "mana_potion")
    }
    val pickA = supplyPool.random()
    val pickB = supplyPool.random()
    items += createItemFromTemplate(pickA, if (tier == 3) 2 else 1)
    if (pickB != pickA) items += createItemFromTemplate(pickB, 1)

    if (Random.nextDouble() < 0.14 + cartographyLevel * 0.0025) {
        items += createItemFromTemplate("treasure_map", 1)
    }

    val matPool = when {
        tier == 3 || zoneId == BiomeId.CALDERA || zoneId == BiomeId.RUINS ->
            if (cartographyLevel >= 55.0) listOf(MaterialId.MITHRIL, MaterialId.OBSIDIAN, MaterialId.STEEL)
            else listOf(MaterialId.STEEL, MaterialId.MITHRIL)
        tier == 2 || zoneId == BiomeId.IRONCRAG -> listOf(MaterialId.IRON, MaterialId.STEEL, MaterialId.YEW)
        else -> listOf(MaterialId.COPPER, MaterialId.IRON, MaterialId.LEATHER, MaterialId.OAK)
    }
    val candidateBps = FORGE_BLUEPRINTS.filter { bp -> bp.allowedMaterials.any { it in matPool } }
    if (candidateBps.isNotEmpty()) {
        val bp = candidateBps.random()
        val matId = bp.allowedMaterials.filter { it in matPool }.random()
        val style = listOf(VisualStyle.CLASSIC, VisualStyle.SERRATED, VisualStyle.CRESCENT, VisualStyle.RUNED).random()
        val trim = listOf(TrimStyle.BRASS, TrimStyle.GOLD, TrimStyle.CRIMSON, TrimStyle.AZURE).random()
        val effSkill = min(100.0, tier * 24.0 + (cartographyLevel * 0.65).roundToInt())
        val relic = rollCraftedEquipment(
            bp, matId, style, trim,
            when (tier) { 3 -> "#7c3aed"; 2 -> "#c89b3c"; else -> "#28456c" },
            effSkill, "Sunken Treasury",
        ).item
        val biomeLabel = when (zoneId) {
            BiomeId.VALENFORD -> "Valenford"
            BiomeId.WOODS -> "Elderwood Weald"
            BiomeId.COAST -> "Moonstone Coast"
            BiomeId.IRONCRAG -> "Ironcrag Peaks"
            BiomeId.CALDERA -> "Emberforge Caldera"
            BiomeId.RUINS -> "Sunken Ruins"
        }
        relic.description = "Unearthed buried treasure ($biomeLabel). ${relic.description}"
        items += relic
    }
    return TreasureDigLoot(gold, items)
}

data class BiomeWeatherMeta(val label: String, val colorHex: String, val hint: String)

val BIOME_WEATHER_META: Map<WeatherKind, BiomeWeatherMeta> = mapOf(
    WeatherKind.CLEAR to BiomeWeatherMeta("Clear Skies", "#cbd5e1", "Calm travel & steady stamina recovery."),
    WeatherKind.RAIN to BiomeWeatherMeta("Silver Rain", "#38bdf8", "+22% Fishing bite speed & gentle mist."),
    WeatherKind.STORM to BiomeWeatherMeta("Tempest", "#60a5fa", "+35% Fishing rare odds · Wear a Cloak or Feast/Ward to shield speed."),
    WeatherKind.FOG to BiomeWeatherMeta("Dense Fog", "#94a3b8", "Softly narrows view · Lantern Oil cuts right through the mist."),
    WeatherKind.BLIZZARD to BiomeWeatherMeta("Highland Blizzard", "#bae6fd", "Biting wind taxes stamina unless wearing a Cloak, Armor or Frost-Skin Tonic."),
    WeatherKind.HEATWAVE to BiomeWeatherMeta("Caldera Heatwave", "#fb923c", "Scorching air increases thirst unless cooled by Fire-Ward Draught or Feast."),
)

data class BiomeClimateProfile(
    val biomeId: BiomeId,
    val climateLabel: String,
    val climateSummary: String,
    val baseWeights: Map<WeatherKind, Int>,
    val dayPhaseModifiers: Map<Pair<DayPhase, WeatherKind>, Int> = emptyMap(),
    val durationMinSec: Double = 105.0,
    val durationMaxSec: Double = 185.0,
    val dominantWeather: WeatherKind,
)

val BIOME_CLIMATE_PROFILES: Map<BiomeId, BiomeClimateProfile> = mapOf(
    BiomeId.VALENFORD to BiomeClimateProfile(
        biomeId = BiomeId.VALENFORD,
        climateLabel = "Temperate Meadow",
        climateSummary = "Sheltered valley with mostly clear skies, gentle showers, and rare storms. Never sees blizzards.",
        baseWeights = mapOf(
            WeatherKind.CLEAR to 52,
            WeatherKind.RAIN to 26,
            WeatherKind.FOG to 14,
            WeatherKind.STORM to 6,
            WeatherKind.HEATWAVE to 2,
        ),
        dayPhaseModifiers = mapOf(
            (DayPhase.DAWN to WeatherKind.FOG) to 10,
            (DayPhase.DAY to WeatherKind.CLEAR) to 8,
            (DayPhase.NIGHT to WeatherKind.HEATWAVE) to -2,
        ),
        durationMinSec = 125.0,
        durationMaxSec = 210.0,
        dominantWeather = WeatherKind.CLEAR,
    ),
    BiomeId.WOODS to BiomeClimateProfile(
        biomeId = BiomeId.WOODS,
        climateLabel = "Misty Woodland",
        climateSummary = "Damp forest canopy that traps frequent rainfall and creeping morning mist. Ideal for angling.",
        baseWeights = mapOf(
            WeatherKind.RAIN to 36,
            WeatherKind.FOG to 28,
            WeatherKind.CLEAR to 26,
            WeatherKind.STORM to 10,
        ),
        dayPhaseModifiers = mapOf(
            (DayPhase.DAWN to WeatherKind.FOG) to 14,
            (DayPhase.NIGHT to WeatherKind.FOG) to 10,
            (DayPhase.DUSK to WeatherKind.RAIN) to 8,
        ),
        durationMinSec = 105.0,
        durationMaxSec = 180.0,
        dominantWeather = WeatherKind.RAIN,
    ),
    BiomeId.COAST to BiomeClimateProfile(
        biomeId = BiomeId.COAST,
        climateLabel = "Maritime Squalls",
        climateSummary = "Wind-swept shoreline battered by frequent tempests and sea rain, especially after dusk.",
        baseWeights = mapOf(
            WeatherKind.STORM to 32,
            WeatherKind.RAIN to 28,
            WeatherKind.CLEAR to 24,
            WeatherKind.FOG to 16,
        ),
        dayPhaseModifiers = mapOf(
            (DayPhase.DUSK to WeatherKind.STORM) to 10,
            (DayPhase.NIGHT to WeatherKind.STORM) to 12,
            (DayPhase.DAWN to WeatherKind.FOG) to 10,
            (DayPhase.DAY to WeatherKind.CLEAR) to 8,
        ),
        durationMinSec = 85.0,
        durationMaxSec = 155.0,
        dominantWeather = WeatherKind.STORM,
    ),
    BiomeId.IRONCRAG to BiomeClimateProfile(
        biomeId = BiomeId.IRONCRAG,
        climateLabel = "Alpine Frostpeaks",
        climateSummary = "Freezing mountain ridges dominated by fierce blizzards and icy fog. Never experiences heatwaves.",
        baseWeights = mapOf(
            WeatherKind.BLIZZARD to 38,
            WeatherKind.FOG to 22,
            WeatherKind.CLEAR to 20,
            WeatherKind.STORM to 12,
            WeatherKind.RAIN to 8,
        ),
        dayPhaseModifiers = mapOf(
            (DayPhase.NIGHT to WeatherKind.BLIZZARD) to 14,
            (DayPhase.DUSK to WeatherKind.BLIZZARD) to 8,
            (DayPhase.DAY to WeatherKind.CLEAR) to 8,
        ),
        durationMinSec = 100.0,
        durationMaxSec = 180.0,
        dominantWeather = WeatherKind.BLIZZARD,
    ),
    BiomeId.CALDERA to BiomeClimateProfile(
        biomeId = BiomeId.CALDERA,
        climateLabel = "Volcanic Inferno",
        climateSummary = "Blistering magma basin plagued by heatwaves, ash-lightning storms, and volcanic haze. Never rains or snows.",
        baseWeights = mapOf(
            WeatherKind.HEATWAVE to 48,
            WeatherKind.STORM to 24,
            WeatherKind.CLEAR to 18,
            WeatherKind.FOG to 10,
        ),
        dayPhaseModifiers = mapOf(
            (DayPhase.DAY to WeatherKind.HEATWAVE) to 14,
            (DayPhase.NIGHT to WeatherKind.HEATWAVE) to -8,
            (DayPhase.NIGHT to WeatherKind.STORM) to 10,
        ),
        durationMinSec = 90.0,
        durationMaxSec = 165.0,
        dominantWeather = WeatherKind.HEATWAVE,
    ),
    BiomeId.RUINS to BiomeClimateProfile(
        biomeId = BiomeId.RUINS,
        climateLabel = "Haunted Miasma",
        climateSummary = "Perpetually shrouded in eerie fog and brooding tempests, with rare spectral frost squalls.",
        baseWeights = mapOf(
            WeatherKind.FOG to 44,
            WeatherKind.STORM to 24,
            WeatherKind.RAIN to 16,
            WeatherKind.CLEAR to 12,
            WeatherKind.BLIZZARD to 4,
        ),
        dayPhaseModifiers = mapOf(
            (DayPhase.NIGHT to WeatherKind.FOG) to 14,
            (DayPhase.DUSK to WeatherKind.FOG) to 10,
            (DayPhase.NIGHT to WeatherKind.BLIZZARD) to 4,
            (DayPhase.DAY to WeatherKind.CLEAR) to 6,
        ),
        durationMinSec = 110.0,
        durationMaxSec = 185.0,
        dominantWeather = WeatherKind.FOG,
    ),
)

fun getBiomeClimateProfile(zoneId: BiomeId): BiomeClimateProfile =
    BIOME_CLIMATE_PROFILES[zoneId] ?: BIOME_CLIMATE_PROFILES.getValue(BiomeId.VALENFORD)

fun getBiomeWeatherMeta(zoneId: BiomeId, weather: WeatherKind): BiomeWeatherMeta {
    val base = BIOME_WEATHER_META[weather] ?: BIOME_WEATHER_META.getValue(WeatherKind.CLEAR)
    return when {
        zoneId == BiomeId.CALDERA && weather == WeatherKind.STORM ->
            base.copy(label = "Ash Tempest")
        zoneId == BiomeId.CALDERA && weather == WeatherKind.FOG ->
            base.copy(label = "Volcanic Haze")
        zoneId == BiomeId.VALENFORD && weather == WeatherKind.HEATWAVE ->
            base.copy(label = "Summer Heatwave")
        zoneId == BiomeId.RUINS && weather == WeatherKind.BLIZZARD ->
            base.copy(label = "Spectral Frost")
        zoneId == BiomeId.COAST && weather == WeatherKind.STORM ->
            base.copy(label = "Coastal Squall")
        zoneId == BiomeId.IRONCRAG && weather == WeatherKind.RAIN ->
            base.copy(label = "Freezing Sleet")
        else -> base
    }
}

fun getBiomeWeatherBreakdown(zoneId: BiomeId): List<Pair<WeatherKind, Int>> =
    getBiomeClimateProfile(zoneId).baseWeights
        .filterValues { it > 0 }
        .entries
        .sortedByDescending { it.value }
        .map { it.key to it.value }

fun getWeatherLikelihoodTier(percent: Int): String = when {
    percent >= 30 -> "Common"
    percent >= 15 -> "Frequent"
    percent >= 7 -> "Uncommon"
    else -> "Rare"
}

fun getEffectiveWeatherWeights(zoneId: BiomeId, dayPhase: DayPhase? = null): Map<WeatherKind, Int> {
    val profile = getBiomeClimateProfile(zoneId)
    val out = LinkedHashMap<WeatherKind, Int>()
    for ((weather, baseWeight) in profile.baseWeights) {
        if (baseWeight <= 0) continue
        val mod = if (dayPhase != null) profile.dayPhaseModifiers[dayPhase to weather] ?: 0 else 0
        out[weather] = max(1, baseWeight + mod)
    }
    return out
}

private fun pickWeightedWeather(weights: Map<WeatherKind, Double>): WeatherKind {
    val total = weights.values.sum()
    if (total <= 0.0) return WeatherKind.CLEAR
    var roll = Random.nextDouble() * total
    for ((weather, w) in weights) {
        roll -= w
        if (roll <= 0.0) return weather
    }
    return weights.keys.last()
}

fun rollNextWeather(zoneId: BiomeId, prevWeather: WeatherKind, dayPhase: DayPhase? = null): WeatherKind {
    val profile = getBiomeClimateProfile(zoneId)
    val effective = getEffectiveWeatherWeights(zoneId, dayPhase)
    val adjusted = LinkedHashMap<WeatherKind, Double>()
    for ((weather, weight) in effective) {
        val factor = when {
            weather != prevWeather -> 1.0
            weather == profile.dominantWeather -> 0.72
            weather == WeatherKind.CLEAR -> 0.65
            else -> 0.45
        }
        adjusted[weather] = weight * factor
    }
    return pickWeightedWeather(adjusted)
}

fun adaptWeatherForBiomeEntry(zoneId: BiomeId, currentWeather: WeatherKind, dayPhase: DayPhase? = null): WeatherKind {
    val profile = getBiomeClimateProfile(zoneId)
    val baseWeight = profile.baseWeights[currentWeather] ?: 0
    // Weather impossible in destination biome (e.g. Blizzard in Caldera) always shifts immediately
    if (baseWeight <= 0) {
        val effective = getEffectiveWeatherWeights(zoneId, dayPhase).mapValues { it.value.toDouble() }
        return pickWeightedWeather(effective)
    }
    // Otherwise carry over current weather proportional to how typical it is in the destination biome
    val keepChance = (baseWeight / 100.0 * 0.85).coerceIn(0.10, 0.55)
    if (Random.nextDouble() < keepChance) return currentWeather
    return rollNextWeather(zoneId, currentWeather, dayPhase)
}

fun rollWeatherDuration(zoneId: BiomeId, weather: WeatherKind): Double {
    val profile = getBiomeClimateProfile(zoneId)
    val base = profile.durationMinSec + Random.nextDouble() * (profile.durationMaxSec - profile.durationMinSec)
    val weight = profile.baseWeights[weather] ?: 0
    // Rare weather spells pass a bit faster; signature regional weather lingers naturally
    val paceMult = when {
        weather == profile.dominantWeather -> 1.12
        weight in 1..10 -> 0.78
        else -> 1.0
    }
    return (base * paceMult).coerceIn(60.0, 240.0)
}

data class EffectiveBuffModifiers(
    val dmgMult: Double = 1.0,
    val spellMult: Double = 1.0,
    val armorBonus: Int = 0,
    val maxHpBonus: Int = 0,
    val speedMult: Double = 1.0,
    val stamRegenMult: Double = 1.0,
    val mpRegenMult: Double = 1.0,
    val critBonus: Double = 0.0,
    val treasureLuckBonus: Double = 0.0,
    val carryWeightBonus: Int = 0,
    val elementalResist: Double = 0.0,
    val fireImmune: Boolean = false,
    val frostImmune: Boolean = false,
    val nightSight: Boolean = false,
    val venomSlow: Boolean = false,
    val xpBonusMult: Double = 1.0,
    val thornsRatio: Double = 0.0,
    val gatherLuckBonus: Double = 0.0,
    val spellCooldownMult: Double = 1.0,
    val attackSpeedMult: Double = 1.0,
)

fun getEffectiveBuffModifiers(buffs: List<TimedBuff>?, isDarkHours: Boolean = false): EffectiveBuffModifiers {
    if (buffs.isNullOrEmpty()) return EffectiveBuffModifiers()
    var dmgMult = 1.0
    var spellMult = 1.0
    var armorBonus = 0
    var maxHpBonus = 0
    var speedMult = 1.0
    var stamRegenMult = 1.0
    var mpRegenMult = 1.0
    var critBonus = 0.0
    var treasureLuckBonus = 0.0
    var carryWeightBonus = 0
    var elementalResist = 0.0
    var fireImmune = false
    var frostImmune = false
    var nightSight = false
    var venomSlow = false
    var xpBonusMult = 1.0
    var thornsRatio = 0.0
    var gatherLuckBonus = 0.0
    var spellCooldownMult = 1.0
    var attackSpeedMult = 1.0

    for (b in buffs) {
        if (b.remainingSec <= 0.0) continue
        when (b.kind) {
            BuffKind.FIRE_WARD -> { fireImmune = true; elementalResist += 0.25 }
            BuffKind.FROST_SKIN -> { frostImmune = true; armorBonus += 8 }
            BuffKind.STAMINA_SURGE -> { speedMult += 0.14; stamRegenMult += 0.45 }
            BuffKind.NIGHT_SIGHT -> { nightSight = true; if (isDarkHours) critBonus += 0.12 }
            BuffKind.VENOM_EDGE -> { dmgMult += 0.22; venomSlow = true }
            BuffKind.TREASURE_LUCK -> { treasureLuckBonus += 0.2 }
            BuffKind.IRON_STOMACH -> { maxHpBonus += 15; dmgMult += 0.12 }
            BuffKind.MANA_CLARITY -> { mpRegenMult += 0.25; spellMult += 0.12 }
            BuffKind.WELL_FED_FEAST -> {
                carryWeightBonus += 25; dmgMult += 0.1; spellMult += 0.1
                fireImmune = true; frostImmune = true
            }
            BuffKind.ABYSSAL_FORTUNE -> {
                treasureLuckBonus += 0.25
            }
            BuffKind.SIRENS_HEX -> {
                armorBonus -= 4
                treasureLuckBonus += 0.18
            }
            BuffKind.AETHER_STRIDE -> {
                speedMult += 0.20
                stamRegenMult += 0.35
                mpRegenMult += 0.35
            }
            BuffKind.MIRROR_WARD -> {
                armorBonus += 12
                spellMult += 0.20
                elementalResist += 0.25
            }
            BuffKind.PHOENIX_AEGIS -> {
                spellMult += 0.25
                fireImmune = true
                elementalResist += 0.30
                maxHpBonus += 25
            }
            BuffKind.RESTED_CAMP -> {
                xpBonusMult += 0.08
                stamRegenMult += 0.12
            }
            BuffKind.RESTED_OUTPOST -> {
                xpBonusMult += 0.15
                stamRegenMult += 0.20
                mpRegenMult += 0.20
                maxHpBonus += 10
            }
            BuffKind.RESTED_TAVERN -> {
                xpBonusMult += 0.22
                stamRegenMult += 0.25
                mpRegenMult += 0.25
                maxHpBonus += 20
                treasureLuckBonus += 0.12
            }
            BuffKind.HEARTH_BALLAD -> {
                speedMult += 0.12
                stamRegenMult += 0.20
                mpRegenMult += 0.20
                xpBonusMult += 0.08
            }
            BuffKind.MEAL_SAVORY -> {
                maxHpBonus += 18
                dmgMult += 0.12
                armorBonus += 4
                stamRegenMult += 0.20
            }
            BuffKind.MEAL_ARCANE -> {
                spellMult += 0.15
                mpRegenMult += 0.30
                critBonus += 0.05
            }
            BuffKind.MEAL_FEAST -> {
                maxHpBonus += 30
                dmgMult += 0.14
                spellMult += 0.14
                armorBonus += 6
                xpBonusMult += 0.10
                carryWeightBonus += 20
                stamRegenMult += 0.20
                mpRegenMult += 0.20
            }
            BuffKind.ELIXIR_KEEN_EYE -> {
                critBonus += 0.14
                attackSpeedMult *= 1.10
            }
            BuffKind.ELIXIR_ARCHMAGE -> {
                spellMult += 0.22
                spellCooldownMult *= 0.85
                mpRegenMult += 0.20
            }
            BuffKind.ELIXIR_IRONBARK -> {
                armorBonus += 12
                elementalResist += 0.15
                thornsRatio += 0.15
            }
            BuffKind.ELIXIR_BERSERK -> {
                dmgMult += 0.24
                attackSpeedMult *= 1.16
                critBonus += 0.08
                armorBonus -= 6
            }
            BuffKind.ARTIFICER_WARD -> {
                elementalResist += 0.12
            }
            BuffKind.TONIC_PROSPECTOR -> {
                gatherLuckBonus += 0.35
                treasureLuckBonus += 0.20
                speedMult += 0.08
            }
            BuffKind.TONIC_WEATHER_BALM -> {
                speedMult += 0.10
                fireImmune = true
                frostImmune = true
                elementalResist += 0.15
            }
            BuffKind.SHRINE_SYLVAN -> {
                speedMult += 0.10
                stamRegenMult += 0.25
                gatherLuckBonus += 0.20
            }
            BuffKind.SHRINE_TIDEWARD -> {
                elementalResist += 0.20
                frostImmune = true
                treasureLuckBonus += 0.18
            }
            BuffKind.SHRINE_CRUCIBLE -> {
                dmgMult += 0.12
                fireImmune = true
                armorBonus += 6
            }
            BuffKind.SHRINE_SANCTIFIED -> {
                spellMult += 0.14
                mpRegenMult += 0.25
                critBonus += 0.08
                elementalResist += 0.15
            }
            BuffKind.FESTIVAL_BLOOM -> {
                gatherLuckBonus += 0.22
                treasureLuckBonus += 0.12
                stamRegenMult += 0.15
            }
            BuffKind.FESTIVAL_SUNFIRE -> {
                dmgMult += 0.12
                spellMult += 0.12
                critBonus += 0.08
                fireImmune = true
            }
            BuffKind.FESTIVAL_HARVEST -> {
                xpBonusMult += 0.18
                treasureLuckBonus += 0.18
                carryWeightBonus += 18
            }
            BuffKind.FESTIVAL_FROSTHEARTH -> {
                maxHpBonus += 25
                armorBonus += 10
                mpRegenMult += 0.25
                frostImmune = true
            }
            BuffKind.HOMESTEAD_COMFORT -> {
                xpBonusMult += 0.16
                stamRegenMult += 0.22
                mpRegenMult += 0.22
                maxHpBonus += 18
                treasureLuckBonus += 0.10
            }
            BuffKind.BREW_VERDANT_HARVESTER -> {
                gatherLuckBonus += 0.30
                speedMult += 0.10
                stamRegenMult += 0.20
                attackSpeedMult *= 1.12
            }
            BuffKind.TONIC_FROSTBLOOM_CLARITY -> {
                spellMult += 0.24
                mpRegenMult += 0.35
                frostImmune = true
                elementalResist += 0.12
            }
            BuffKind.DRAUGHT_EMBERCAP_FURY -> {
                dmgMult += 0.22
                attackSpeedMult *= 1.10
                fireImmune = true
                elementalResist += 0.12
            }
            BuffKind.ELIXIR_ASTRAL_LOTUS -> {
                dmgMult += 0.16
                spellMult += 0.16
                gatherLuckBonus += 0.25
                treasureLuckBonus += 0.25
                speedMult += 0.12
            }
            BuffKind.CANOPY_STRIDE -> {
                speedMult += 0.16
                stamRegenMult += 0.40
            }
        }
    }
    return EffectiveBuffModifiers(
        dmgMult = dmgMult,
        spellMult = spellMult,
        armorBonus = armorBonus,
        maxHpBonus = maxHpBonus,
        speedMult = speedMult,
        stamRegenMult = stamRegenMult,
        mpRegenMult = mpRegenMult,
        critBonus = critBonus,
        treasureLuckBonus = treasureLuckBonus,
        carryWeightBonus = carryWeightBonus,
        elementalResist = elementalResist,
        fireImmune = fireImmune,
        frostImmune = frostImmune,
        nightSight = nightSight,
        venomSlow = venomSlow,
        xpBonusMult = xpBonusMult,
        thornsRatio = thornsRatio,
        gatherLuckBonus = gatherLuckBonus,
        spellCooldownMult = spellCooldownMult,
        attackSpeedMult = attackSpeedMult,
    )
}

data class LockpickAttemptResult(
    val success: Boolean,
    val pickBroken: Boolean,
    val chancePct: Int,
    val xpGain: Double,
)

fun attemptLockpick(lockTier: Int, tinkeringSkill: Double): LockpickAttemptResult {
    val baseOdds = when (lockTier) { 1 -> 0.62; 2 -> 0.42; else -> 0.25 }
    val skillBoost = min(0.68, tinkeringSkill * 0.0068)
    val chance = (baseOdds + skillBoost).coerceIn(0.18, 0.96)
    val success = Random.nextDouble() < chance
    val keepPickChance = min(0.65, 0.2 + tinkeringSkill * 0.0055)
    val pickBroken = !success && Random.nextDouble() >= keepPickChance
    return LockpickAttemptResult(
        success = success,
        pickBroken = pickBroken,
        chancePct = (chance * 100.0).roundToInt(),
        xpGain = round2((if (success) 0.95 else 0.35) + lockTier * 0.4),
    )
}

fun createInitialQuests(): MutableList<QuestProgress> = WorldRegistry.createInitialQuests()

fun rollBountyContracts(
    existingIds: List<String> = emptyList(),
    defeatedElites: List<String> = emptyList(),
): MutableList<GuildContract> =
    rollExpandedBountyContracts(existingIds, defeatedElites)

data class EliteQuarrySpec(
    val id: String,
    val name: String,
    val title: String,
    val kind: EnemyKind,
    val zoneId: BiomeId,
    val locationHint: String,
    val x: Int,
    val y: Int,
    val hp: Double,
    val damage: Double,
    val fameReward: Int,
    val goldDrop: Pair<Int, Int>,
    val lootTable: List<String>,
    val lore: String,
)

val ELITE_QUARRY_DEFS: List<EliteQuarrySpec> = listOf(
    EliteQuarrySpec(
        "elite_aurelius_stag", "Aurelius the Gilded Monarch", "Sovereign of the Outer Meadows",
        EnemyKind.STAG, BiomeId.VALENFORD, "Northwest Silverwind Highlands (78, 96)", 78, 96, 135.0, 14.0, 35,
        32 to 55, listOf("valenford_hearth_pie", "cured_hide", "fey_dust", "waystone_charge"),
        "A towering twelve-point stag whose antlers gleam with old-world gold leaf.",
    ),
    EliteQuarrySpec(
        "elite_fenris_alpha", "Fenris the Gloom-Fang", "Apex Terror of Whispering Woods",
        EnemyKind.WOLF, BiomeId.WOODS, "Deep Northwest Bramble Glade (82, 74)", 82, 74, 175.0, 17.0, 45,
        42 to 72, listOf("elderwood_venison_stew", "fey_dust", "treasure_map", "silken_snare"),
        "Battle-scarred dire wolf leader that stalks the northern moonleaf thickets.",
    ),
    EliteQuarrySpec(
        "elite_grimjaw_golem", "Grimjaw the Mithril-Breaker", "Runed Colossus of Ironcrag",
        EnemyKind.GOLEM, BiomeId.IRONCRAG, "Northern Basalt Escarpment (168, 46)", 168, 46, 240.0, 23.0, 60,
        58 to 96, listOf("mithril_ingot", "ironcrag_miner_stout", "blank_runestone", "treasure_map"),
        "An ancient dwarven siege-automaton overloaded with raw mithril resonance.",
    ),
    EliteQuarrySpec(
        "elite_razortide_drake", "Razortide the Reef Sovereign", "Scourge of the Sunken Shoals",
        EnemyKind.TIDE_DRAKE, BiomeId.COAST, "Eastern Tidepool Cliffs (316, 236)", 316, 236, 195.0, 19.0, 50,
        48 to 84, listOf("sunlit_saffron_bisque", "lure_mithril", "treasure_map", "fey_dust"),
        "A crested sea-drake wreathed in bioluminescent spray and barnacled ship-plate.",
    ),
    EliteQuarrySpec(
        "elite_ignis_wyvern", "Ignis the Cinder-Tyrant", "Winged Sovereign of the Rim",
        EnemyKind.ASH_WYVERN, BiomeId.CALDERA, "Northeast Magma Ridge (274, 88)", 274, 88, 280.0, 25.0, 75,
        75 to 125, listOf("caldera_cinder_chili", "wyvern_scale", "mithril_ingot", "obsidian_shard"),
        "An elder volcanic wyvern whose wings scatter white-hot basalt embers.",
    ),
    EliteQuarrySpec(
        "elite_vaelor_knight", "Lord Marshal Vaelor", "Undying Champion of the Pale Crown",
        EnemyKind.SKELETON, BiomeId.RUINS, "Southern Barrow Courtyard (188, 258)", 188, 258, 265.0, 24.0, 75,
        72 to 120, listOf("ruins_astral_nectar", "mithril_ingot", "ectoplasm", "soul_seal"),
        "Malakor’s undefeated field marshal, still guarding the outer causeway in runed plate.",
    ),
)
