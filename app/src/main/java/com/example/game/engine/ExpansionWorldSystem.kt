package com.example.game.engine

import com.example.game.audio.sfx
import com.example.game.data.*
import com.example.game.model.*
import kotlin.math.hypot
import kotlin.random.Random

/**
 * Unified runtime system for Valenford's Living World Expansion:
 * - Phase A: Mystery clue linking, moral choice resolution, Bestiary kills, Hearth-Letters
 * - Phase B: Dynamic World Anomaly director, lightning telegraphs, temporary relic/ore spawns
 * - Phase C: Throttled contextual overhead barks (townsfolk, companions, foes, bosses, explorer thoughts)
 * - Phase D: World aftermath checks (bell restored, wellspring purified, Red Tide outcome) & Era Chronicle
 */

// ── Phase A: Mysteries, Dispatches & Bestiary ──────────────────────────────

fun getOrCreateMysteryProgress(player: PlayerState, mysteryId: String): MysteryProgress =
    player.mysteryProgress.getOrPut(mysteryId) { MysteryProgress(mysteryId = mysteryId) }

fun discoverMysteryClue(
    session: GameWorldSession,
    mysteryId: String,
    clueId: String,
    silent: Boolean = false,
): Boolean {
    val def = getMysteryDef(mysteryId) ?: return false
    val clue = def.clues.firstOrNull { it.id == clueId } ?: return false
    val p = session.player
    val prog = getOrCreateMysteryProgress(p, mysteryId)
    if (prog.stage == MysteryStage.SOLVED || clueId in prog.foundClues) return false

    prog.foundClues += clueId
    val totalClues = def.clues.size
    val allFound = prog.foundClues.size >= totalClues
    prog.stage = if (allFound) MysteryStage.DECISION_READY else MysteryStage.INVESTIGATING

    if (!silent) {
        sfx.clueChime()
        spawnFloatingText(
            session,
            p.x,
            p.y - 1.7,
            if (allFound) "Mystery Choice Ready!" else "Clue Linked (${prog.foundClues.size}/$totalClues)",
            def.tone.accentHex,
            1.7,
        )
        setStatus(
            session,
            if (allFound) {
                "All clues gathered for \"${def.title}\"! Open Lore → Mysteries to make your choice."
            } else {
                "Clue linked (${prog.foundClues.size}/$totalClues) for \"${def.title}\": ${clue.title}."
            },
        )
    }
    return true
}

fun checkMysteryBookTriggers(session: GameWorldSession, bookId: String) {
    for (mystery in MYSTERY_DEFINITIONS) {
        for (clue in mystery.clues) {
            if (clue.triggerBookId == bookId) {
                discoverMysteryClue(session, mystery.id, clue.id)
            }
        }
    }
}

fun checkMysteryZoneTriggers(session: GameWorldSession, zoneId: BiomeId) {
    for (mystery in MYSTERY_DEFINITIONS) {
        for (clue in mystery.clues) {
            if (clue.triggerZone == zoneId && clue.triggerAnomaly == null) {
                discoverMysteryClue(session, mystery.id, clue.id)
            }
        }
    }
}

fun checkMysteryAnomalyTriggers(session: GameWorldSession, anomaly: WorldAnomalyKind) {
    for (mystery in MYSTERY_DEFINITIONS) {
        for (clue in mystery.clues) {
            if (clue.triggerAnomaly == anomaly) {
                discoverMysteryClue(session, mystery.id, clue.id)
            }
        }
    }
}

fun deliverHearthLetter(session: GameWorldSession, letterId: String, silent: Boolean = false): Boolean {
    val def = getHearthLetterDef(letterId) ?: return false
    val p = session.player
    if (letterId in p.receivedLetters) return false
    p.receivedLetters += letterId
    if (!silent) {
        sfx.parchmentRustle()
        spawnFloatingText(session, p.x, p.y - 1.5, "New Dispatch Received", def.accentHex, 1.5)
        setStatus(session, "New Hearth-Letter in Lore → Dispatches: \"${def.title}\" from ${def.sender}.")
    }
    return true
}

fun resolveMysteryChoice(
    session: GameWorldSession,
    mysteryId: String,
    choiceId: String,
): String {
    val def = getMysteryDef(mysteryId) ?: return "Mystery not found."
    val choice = def.choices.firstOrNull { it.id == choiceId } ?: return "Choice not available."
    val p = session.player
    val prog = getOrCreateMysteryProgress(p, mysteryId)
    if (prog.stage == MysteryStage.SOLVED) return "This mystery has already been resolved."
    if (prog.stage != MysteryStage.DECISION_READY) return "Gather all clues first to resolve this mystery."

    prog.stage = MysteryStage.SOLVED
    prog.chosenBranchId = choice.id
    prog.solvedDay = session.dayCount

    if (choice.aftermathTag !in p.worldAftermathTags) {
        p.worldAftermathTags += choice.aftermathTag
    }
    p.reputation = (p.reputation + choice.reputationDelta).coerceIn(-100, 200)
    p.fame += choice.fameDelta
    p.gold += choice.goldReward

    choice.skillBonus?.let { (skill, xp) ->
        gainSkill(session, skill, xp, null, null)
    }
    if (choice.rewardItemTemplate != null && choice.rewardItemQty > 0) {
        val created = createItemFromTemplate(choice.rewardItemTemplate, choice.rewardItemQty)
        if (created != null) {
            addInventoryItem(session, created)
        }
    }

    def.unlocksLetterId?.let { deliverHearthLetter(session, it, silent = true) }

    if (choice.aftermathTag == "bell_restored") {
        sfx.bellToll(0.95f)
    } else {
        sfx.clueChime()
    }
    spawnFloatingText(session, p.x, p.y - 1.9, "Mystery Solved!", def.tone.accentHex, 2.0)
    setStatus(session, "Solved \"${def.title}\" — ${choice.epilogueText}")
    return choice.epilogueText
}

fun recordBestiaryKill(session: GameWorldSession, kind: EnemyKind) {
    val p = session.player
    val key = kind.wire
    p.bestiaryKills[key] = (p.bestiaryKills[key] ?: 0) + 1
    if (kind !in p.encounteredCreatures) {
        p.encounteredCreatures += kind
    }
}

fun getNextMysteryWaypoint(player: PlayerState, mystery: MysteryDef): CustomWaypoint? {
    val prog = player.mysteryProgress[mystery.id]
    if (prog?.stage == MysteryStage.SOLVED) return null
    val nextClue = mystery.clues.firstOrNull { prog == null || it.id !in prog.foundClues }
    return nextClue?.waypoint
}

// ── Phase B: Dynamic World Anomaly Director ────────────────────────────────

fun recordAnomalySighting(session: GameWorldSession, kind: WorldAnomalyKind, biome: BiomeId) {
    val p = session.player
    val key = kind.wire
    val existing = p.discoveredAnomalies[key]
    if (existing != null) {
        existing.sightings += 1
    } else {
        p.discoveredAnomalies[key] = AnomalyDiscoveryRecord(
            kind = kind,
            firstSeenDay = session.dayCount,
            sightings = 1,
            firstBiome = biome,
        )
        spawnFloatingText(session, p.x, p.y - 2.0, "Codex: ${kind.label}", kind.accentHex, 1.8)
    }
    when (kind) {
        WorldAnomalyKind.STARFALL -> deliverHearthLetter(session, "letter_starfall_watcher", silent = true)
        WorldAnomalyKind.BLOOD_MOON -> deliverHearthLetter(session, "letter_blood_moon_vigil", silent = true)
        else -> {}
    }
    checkMysteryAnomalyTriggers(session, kind)
}

fun getAnomalyModifiers(session: GameWorldSession): AnomalyEffectMultipliers {
    val active = session.activeAnomaly ?: return AnomalyEffectMultipliers()
    if (session.currentInterior != null) return AnomalyEffectMultipliers()
    return when (active.kind) {
        WorldAnomalyKind.STARFALL -> AnomalyEffectMultipliers(
            mageryXpMult = 1.18,
            cartographyXpMult = 1.18,
        )
        WorldAnomalyKind.BLOOD_MOON -> AnomalyEffectMultipliers(
            enemyDamageMult = 1.15,
            lootLuckBonus = 0.30,
            combatXpMult = 1.15,
        )
        WorldAnomalyKind.KING_TIDE -> AnomalyEffectMultipliers(
            fishingRareMult = 1.25,
        )
        WorldAnomalyKind.BLOSSOM_DRIFT -> AnomalyEffectMultipliers(
            floraYieldMult = 1.25,
            staminaRegenMult = 1.20,
            tamingBonus = 0.15,
        )
        WorldAnomalyKind.THUNDER_CHARGE -> AnomalyEffectMultipliers(
            miningYieldMult = 1.35,
        )
        WorldAnomalyKind.EMBER_STORM -> AnomalyEffectMultipliers(
            smithingXpMult = 1.20,
            mildHeatPerSec = 0.6,
        )
    }
}

data class AnomalyEffectMultipliers(
    val mageryXpMult: Double = 1.0,
    val cartographyXpMult: Double = 1.0,
    val enemyDamageMult: Double = 1.0,
    val lootLuckBonus: Double = 0.0,
    val combatXpMult: Double = 1.0,
    val fishingRareMult: Double = 1.0,
    val floraYieldMult: Double = 1.0,
    val staminaRegenMult: Double = 1.0,
    val tamingBonus: Double = 0.0,
    val miningYieldMult: Double = 1.0,
    val smithingXpMult: Double = 1.0,
    val mildHeatPerSec: Double = 0.0,
)

fun startWorldAnomaly(session: GameWorldSession, kind: WorldAnomalyKind): Boolean {
    val def = getWorldAnomalyDef(kind) ?: return false
    clearActiveAnomaly(session, silent = true)
    session.activeAnomaly = ActiveWorldAnomaly(
        kind = kind,
        originZone = session.currentZone,
        remainingSec = def.durationSec,
        totalDurationSec = def.durationSec,
        lightningTimerSec = 9.0,
    )
    recordAnomalySighting(session, kind, session.currentZone)
    spawnAnomalyBonusLootOrNodes(session, kind)
    sfx.anomalyHerald(kind)
    setStatus(session, "Sky Anomaly: ${def.title} — ${def.effectSummary}")
    emitCompanionAnomalyReaction(session, kind)
    return true
}

fun clearActiveAnomaly(session: GameWorldSession, silent: Boolean = false) {
    val prev = session.activeAnomaly ?: return
    // Clean up temporary anomaly ground spawns so old relics don't accumulate
    if (session.anomalySpawnedNodeIds.isNotEmpty()) {
        val ids = session.anomalySpawnedNodeIds.toSet()
        session.groundLoot.removeAll { it.id in ids }
        session.anomalySpawnedNodeIds.clear()
    }
    session.activeAnomaly = null
    if (!silent) {
        setStatus(session, "${prev.kind.label} has faded from the horizon.")
    }
}

private fun spawnAnomalyBonusLootOrNodes(session: GameWorldSession, kind: WorldAnomalyKind) {
    if (session.currentInterior != null) return
    val p = session.player
    val dropSpec: Pair<String, Int>? = when (kind) {
        WorldAnomalyKind.STARFALL -> "fey_dust" to 2
        WorldAnomalyKind.KING_TIDE -> "fish_moonbass" to 1
        WorldAnomalyKind.EMBER_STORM -> "obsidian_shard" to 1
        WorldAnomalyKind.BLOSSOM_DRIFT -> "moonleaf_herb" to 2
        else -> null
    }
    if (dropSpec != null) {
        val count = 2
        repeat(count) { idx ->
            val angle = Random.nextDouble() * kotlin.math.PI * 2.0
            val dist = 4.5 + Random.nextDouble() * 5.0
            val tx = (p.x + kotlin.math.cos(angle) * dist).coerceIn(6.0, 314.0)
            val ty = (p.y + kotlin.math.sin(angle) * dist).coerceIn(6.0, 314.0)
            val item = createItemFromTemplate(dropSpec.first, dropSpec.second) ?: return@repeat
            val lootId = "anom_${kind.wire}_${session.dayCount}_${idx}_${Random.nextInt(1000, 9999)}"
            session.groundLoot += GroundLoot(
                id = lootId,
                x = tx,
                y = ty,
                gold = 0,
                items = mutableListOf(item),
                ttl = defDurationForLoot(kind),
                zoneId = session.currentZone,
            )
            session.anomalySpawnedNodeIds += lootId
        }
        session.activeAnomaly?.spawnedNodeCount = count
    }
}

private fun defDurationForLoot(kind: WorldAnomalyKind): Double =
    (getWorldAnomalyDef(kind)?.durationSec ?: 140.0) + 10.0

fun tickWorldAnomalyDirector(session: GameWorldSession, dt: Double, freezeTime: Boolean) {
    if (freezeTime || session.player.isDead) return

    val active = session.activeAnomaly
    if (active != null) {
        active.remainingSec -= dt
        // Gentle Ember-Storm heat exposure outdoors
        if (active.kind == WorldAnomalyKind.EMBER_STORM && session.currentInterior == null) {
            session.player.exposureHeat = (session.player.exposureHeat + dt * 0.55).coerceAtMost(100.0)
        }
        // Thunderhead lightning telegraph & strike loop outdoors
        if (active.kind == WorldAnomalyKind.THUNDER_CHARGE && session.currentInterior == null) {
            if (active.lightningTelegraphSec > 0.0) {
                active.lightningTelegraphSec -= dt
                if (active.lightningTelegraphSec <= 0.0) {
                    val tx = active.lightningTargetX
                    val ty = active.lightningTargetY
                    if (tx != null && ty != null) {
                        val d = hypot(session.player.x - tx, session.player.y - ty)
                        if (d <= 1.8) {
                            val dmg = 9.0
                            session.player.hp = (session.player.hp - dmg).coerceAtLeast(1.0)
                            spawnFloatingText(session, session.player.x, session.player.y - 1.3, "-${dmg.toInt()} Shock", "#c4b5fd", 1.1)
                        } else {
                            // Reward dodging a strike by dropping Charged Fulgarite ore!
                            if (Random.nextDouble() < 0.55) {
                                val item = createItemFromTemplate("iron_ore", 2)
                                if (item != null) {
                                    val lootId = "anom_fulgarite_${Random.nextInt(10000, 99999)}"
                                    session.groundLoot += GroundLoot(
                                        id = lootId,
                                        x = tx,
                                        y = ty,
                                        gold = 0,
                                        items = mutableListOf(item),
                                        ttl = 120.0,
                                        zoneId = session.currentZone,
                                    )
                                    session.anomalySpawnedNodeIds += lootId
                                }
                            }
                        }
                        spawnFloatingText(session, tx, ty - 0.8, "⚡", "#e9d5ff", 0.7)
                    }
                    active.lightningTargetX = null
                    active.lightningTargetY = null
                    active.lightningTimerSec = 10.0 + Random.nextDouble() * 6.0
                }
            } else {
                active.lightningTimerSec -= dt
                if (active.lightningTimerSec <= 0.0) {
                    val angle = Random.nextDouble() * kotlin.math.PI * 2.0
                    val dist = 1.6 + Random.nextDouble() * 3.8
                    active.lightningTargetX = (session.player.x + kotlin.math.cos(angle) * dist).coerceIn(4.0, 316.0)
                    active.lightningTargetY = (session.player.y + kotlin.math.sin(angle) * dist).coerceIn(4.0, 316.0)
                    active.lightningTelegraphSec = 2.1
                }
            }
        }
        // Subtle ambient Starfall chime occasionally
        if (active.kind == WorldAnomalyKind.STARFALL && session.currentInterior == null && Random.nextDouble() < dt * 0.14) {
            sfx.starfallChime()
        }
        if (active.remainingSec <= 0.0) {
            clearActiveAnomaly(session)
            session.anomalyCheckCooldownSec = 95.0 + Random.nextDouble() * 75.0
        }
        return
    }

    // Dynamic roll for a new anomaly (~every 1-2 in-game days)
    if (session.currentInterior != null) return
    session.anomalyCheckCooldownSec -= dt
    if (session.anomalyCheckCooldownSec > 0.0) return
    session.anomalyCheckCooldownSec = 70.0 + Random.nextDouble() * 55.0

    val phase = getDayPhaseInfo(session.timeOfDay).phase
    val isNight = phase == DayPhase.NIGHT || phase == DayPhase.DUSK
    val season = getSeasonForDay(session.dayCount)
    val candidates = WORLD_ANOMALY_DEFS.values.filter { def ->
        session.currentZone in def.validBiomes &&
            season in def.validSeasons &&
            (if (def.nightOnly) isNight else def.dayFriendly || isNight)
    }
    if (candidates.isNotEmpty() && Random.nextDouble() < 0.42) {
        val chosen = candidates[Random.nextInt(candidates.size)]
        startWorldAnomaly(session, chosen.kind)
    }
}

// ── Phase C: Contextual Overhead Barks ─────────────────────────────────────

fun emitOverheadBark(
    session: GameWorldSession,
    anchorType: String,
    anchorId: String,
    speakerName: String,
    text: String,
    tone: BarkTone,
    frequency: BarkFrequency,
    durationSec: Double = 3.8,
    minEntityCooldownMs: Long = 16000L,
    bypassGlobalCooldown: Boolean = false,
) {
    if (frequency == BarkFrequency.OFF) return
    val now = System.currentTimeMillis()
    val scaledGlobal = (6500L * frequency.cooldownScale).toLong()
    val scaledEntity = (minEntityCooldownMs * frequency.cooldownScale).toLong()
    if (!bypassGlobalCooldown && now - session.lastGlobalBarkAtMs < scaledGlobal) return
    val lastEntityAt = session.barkCooldownByEntity[anchorId] ?: 0L
    if (now - lastEntityAt < scaledEntity) return

    if (session.overheadBarks.size >= 2) {
        session.overheadBarks.removeAt(0)
    }
    session.overheadBarks += OverheadBark(
        id = "bark_${anchorId}_$now",
        anchorType = anchorType,
        anchorId = anchorId,
        speakerName = speakerName,
        text = text,
        tone = tone,
        remainingSec = durationSec,
        durationSec = durationSec,
    )
    session.lastGlobalBarkAtMs = now
    session.barkCooldownByEntity[anchorId] = now
}

fun emitPlayerAtmosphereThought(session: GameWorldSession, frequency: BarkFrequency) {
    if (frequency == BarkFrequency.OFF || session.currentInterior != null) return
    if (session.lastBiomeThoughtZone == session.currentZone) return
    session.lastBiomeThoughtZone = session.currentZone
    val line = BIOME_ARRIVAL_THOUGHTS[session.currentZone] ?: return
    emitOverheadBark(
        session = session,
        anchorType = "player",
        anchorId = "player",
        speakerName = session.player.appearance.name,
        text = line,
        tone = BarkTone.THOUGHT,
        frequency = frequency,
        durationSec = 4.0,
        minEntityCooldownMs = 30000L,
    )
}

private fun emitCompanionAnomalyReaction(session: GameWorldSession, kind: WorldAnomalyKind) {
    val activePet = session.player.companions.firstOrNull { it.active } ?: return
    val text = COMPANION_ANOMALY_BARKS[kind] ?: return
    emitOverheadBark(
        session = session,
        anchorType = "pet",
        anchorId = activePet.id,
        speakerName = activePet.name,
        text = text,
        tone = BarkTone.COMPANION,
        frequency = BarkFrequency.BALANCED,
        durationSec = 4.2,
        bypassGlobalCooldown = true,
    )
}

fun emitEnemyCombatBark(
    session: GameWorldSession,
    enemy: Enemy,
    isRetreat: Boolean,
    frequency: BarkFrequency,
) {
    if (frequency == BarkFrequency.OFF) return
    val line = when {
        enemy.isBoss && enemy.bossPhase >= 2 -> BOSS_PHASE_BARKS.random()
        isRetreat -> ENEMY_RETREAT_BARKS.random()
        enemy.kind == EnemyKind.BANDIT || enemy.kind == EnemyKind.BANDIT_ARCHER -> ENEMY_TAUNT_BARKS.random()
        else -> return
    }
    emitOverheadBark(
        session = session,
        anchorType = "enemy",
        anchorId = enemy.id,
        speakerName = enemy.name,
        text = line,
        tone = if (enemy.isBoss) BarkTone.DREAD else BarkTone.HOSTILE,
        frequency = frequency,
        durationSec = 3.2,
        minEntityCooldownMs = 22000L,
    )
}

fun tickOverheadBarks(
    session: GameWorldSession,
    dt: Double,
    frequency: BarkFrequency,
) {
    // Decay active overhead bubbles
    val iter = session.overheadBarks.iterator()
    while (iter.hasNext()) {
        val b = iter.next()
        b.remainingSec -= dt
        if (b.remainingSec <= 0.0) iter.remove()
    }

    if (frequency == BarkFrequency.OFF || session.player.isDead) return

    // Phase D: Dusk Silverwind Bell Chime when restored!
    if (hasBellRestored(session.player) &&
        session.currentZone == BiomeId.VALENFORD &&
        session.timeOfDay in 0.72..0.77 &&
        session.lastBellChimeDay != session.dayCount
    ) {
        session.lastBellChimeDay = session.dayCount
        sfx.bellToll(0.65f)
        emitOverheadBark(
            session = session,
            anchorType = "player",
            anchorId = "player_bell",
            speakerName = session.player.appearance.name,
            text = "The Silverwind bell rings clear across the square.",
            tone = BarkTone.WARM,
            frequency = frequency,
            durationSec = 4.2,
            bypassGlobalCooldown = true,
        )
    }

    session.barkTickTimerSec -= dt
    if (session.barkTickTimerSec > 0.0) return
    session.barkTickTimerSec = (7.5 + Random.nextDouble() * 5.0) * frequency.cooldownScale

    val p = session.player
    val zone = session.world[session.currentZone] ?: return

    // Prefer nearby visible NPC barks reacting to anomalies, aftermath, or weather
    val nearbyNpcs = zone.npcs.filter { npc ->
        npc.interiorId == session.currentInterior && hypot(npc.x - p.x, npc.y - p.y) <= 7.5
    }
    if (nearbyNpcs.isNotEmpty()) {
        val npc = nearbyNpcs.random()
        val activeAnom = session.activeAnomaly?.kind
        val aftermathTags = p.worldAftermathTags.filter { it in NPC_AFTERMATH_BARKS }
        val (line, tone) = when {
            activeAnom != null && Random.nextDouble() < 0.6 -> {
                (NPC_ANOMALY_BARKS[activeAnom]?.random() ?: "Strange skies today.") to
                    if (activeAnom == WorldAnomalyKind.BLOOD_MOON) BarkTone.DREAD else BarkTone.MYSTIC
            }
            aftermathTags.isNotEmpty() && Random.nextDouble() < 0.35 -> {
                val tag = aftermathTags.random()
                (NPC_AFTERMATH_BARKS[tag]?.random() ?: "Fair tidings, friend.") to BarkTone.WARM
            }
            else -> {
                (NPC_WEATHER_BARKS[session.weather]?.random() ?: "Fair winds.") to
                    if (session.weather == WeatherKind.CLEAR) BarkTone.WARM else BarkTone.WEATHER
            }
        }
        emitOverheadBark(session, "npc", npc.id, npc.name, line, tone, frequency)
        return
    }

    // Otherwise let the active companion chirp/react occasionally outdoors
    val pet = p.companions.firstOrNull { it.active }
    if (pet != null && Random.nextDouble() < 0.45) {
        val text = session.activeAnomaly?.let { COMPANION_ANOMALY_BARKS[it.kind] } ?: COMPANION_BARKS.random()
        emitOverheadBark(session, "pet", pet.id, pet.name, text, BarkTone.COMPANION, frequency)
    }
}

// ── Phase D: Living World Aftermath & Era Chronicle ────────────────────────

fun hasBellRestored(player: PlayerState): Boolean = "bell_restored" in player.worldAftermathTags
fun hasWellspringPurified(player: PlayerState): Boolean = "wellspring_purified" in player.worldAftermathTags
fun getRedTideOutcome(player: PlayerState): String? = when {
    "red_tide_broken" in player.worldAftermathTags -> "Harbor Watch Fortified"
    "red_tide_pact" in player.worldAftermathTags -> "Free-Road Quiet Pact"
    else -> null
}

fun buildEraChronicleEntries(session: GameWorldSession): List<EraChronicleEntry> {
    val p = session.player
    val out = mutableListOf<EraChronicleEntry>()

    out += EraChronicleEntry(
        id = "era_arrival",
        category = "Origin",
        title = "${p.appearance.name} Arrived in Valenford",
        detail = "Stepped through the capital gate carrying a traveler's pack and an unwritten legend.",
        accentHex = "#d4a33b",
        dayLabel = "Day 1",
    )

    for (mystery in MYSTERY_DEFINITIONS) {
        val prog = p.mysteryProgress[mystery.id] ?: continue
        if (prog.stage == MysteryStage.SOLVED) {
            val branch = mystery.choices.firstOrNull { it.id == prog.chosenBranchId }
            out += EraChronicleEntry(
                id = "era_mys_${mystery.id}",
                category = "Mystery",
                title = mystery.title,
                detail = branch?.epilogueText ?: "Resolved in the annals of Valenford.",
                accentHex = mystery.tone.accentHex,
                dayLabel = if (prog.solvedDay > 0) "Day ${prog.solvedDay}" else "Recorded",
            )
        }
    }

    for (rec in p.discoveredAnomalies.values.sortedBy { it.firstSeenDay }) {
        val def = getWorldAnomalyDef(rec.kind)
        out += EraChronicleEntry(
            id = "era_anom_${rec.kind.wire}",
            category = "Sky Event",
            title = "Witnessed ${rec.kind.label}",
            detail = "${def?.subtitle ?: "Rare atmospheric event"} (${rec.sightings} sighting${if (rec.sightings == 1) "" else "s"}).",
            accentHex = rec.kind.accentHex,
            dayLabel = "Day ${rec.firstSeenDay}",
        )
    }

    val mainQuest = session.quests.firstOrNull { it.id == "main_accord_saga" }
    if (mainQuest != null && mainQuest.stage >= 99) {
        out += EraChronicleEntry(
            id = "era_accord",
            category = "Main Saga",
            title = "The Accord Reforged",
            detail = "United the realm against Malakor and raised the wards of Valenford anew.",
            accentHex = "#fbbf24",
            dayLabel = "Day ${session.dayCount}",
        )
    }

    return out
}
