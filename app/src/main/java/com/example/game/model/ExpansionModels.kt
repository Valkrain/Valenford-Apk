package com.example.game.model

/**
 * Expansion models spanning:
 * - Phase A: Lore Mysteries, Field Codex, Rumor Web, Bestiary & Hearth-Letters
 * - Phase B: Dynamic Weather Events & Biome Anomalies
 * - Phase C: Soundscape Mixer & Contextual Overhead Barks
 * - Phase D: Living World Aftermath & Era Chronicle
 */

// ── Phase A: Mysteries, Dispatches & Bestiary ──────────────────────────────

enum class MysteryStage(val wire: String, val label: String) {
    UNSEEN("unseen", "Unseen"),
    INVESTIGATING("investigating", "Investigating"),
    DECISION_READY("decision_ready", "Choice Ready"),
    SOLVED("solved", "Solved");

    companion object {
        fun fromWire(raw: String?): MysteryStage =
            entries.firstOrNull { it.wire == raw } ?: UNSEEN
    }
}

enum class MysteryTone(val label: String, val accentHex: String) {
    GROUNDED_MYSTERY("Grounded Mystery", "#d97706"),
    COZY_ADVENTURE("Frontier Tale", "#10b981"),
    DARK_INTRIGUE("Dark Intrigue", "#e11d48"),
    MYTHIC_LORE("Mythic Lore", "#8b5cf6"),
}

data class MysteryClueDef(
    val id: String,
    val title: String,
    val summary: String,
    val sourceHint: String,
    val waypoint: CustomWaypoint? = null,
    val triggerBookId: String? = null,
    val triggerZone: BiomeId? = null,
    val triggerAnomaly: WorldAnomalyKind? = null,
    val triggerNpcId: String? = null,
)

data class MysteryChoiceDef(
    val id: String,
    val title: String,
    val description: String,
    val reputationDelta: Int = 0,
    val fameDelta: Int = 0,
    val goldReward: Int = 0,
    val skillBonus: Pair<SkillId, Double>? = null,
    val rewardItemTemplate: String? = null,
    val rewardItemQty: Int = 0,
    val aftermathTag: String,
    val epilogueText: String,
)

data class MysteryDef(
    val id: String,
    val title: String,
    val subtitle: String,
    val tone: MysteryTone,
    val primaryRegion: BiomeId,
    val overview: String,
    val clues: List<MysteryClueDef>,
    val choices: List<MysteryChoiceDef>,
    val unlocksLetterId: String? = null,
)

data class MysteryProgress(
    val mysteryId: String,
    var stage: MysteryStage = MysteryStage.UNSEEN,
    val foundClues: MutableList<String> = mutableListOf(),
    var chosenBranchId: String? = null,
    var solvedDay: Int = 0,
)

data class HearthLetterDef(
    val id: String,
    val title: String,
    val sender: String,
    val tone: MysteryTone,
    val excerpt: String,
    val body: List<String>,
    val accentHex: String = "#d97706",
)

// ── Phase B: Dynamic Weather Events & Biome Anomalies ──────────────────────

enum class WorldAnomalyKind(val wire: String, val label: String, val accentHex: String) {
    STARFALL("starfall", "Starfall Shower", "#93c5fd"),
    BLOOD_MOON("blood_moon", "Blood Moon Vigil", "#f43f5e"),
    KING_TIDE("king_tide", "King Tide & Singing Mist", "#2dd4bf"),
    BLOSSOM_DRIFT("blossom_drift", "Amber Blossom Drift", "#fbbf24"),
    THUNDER_CHARGE("thunder_charge", "Thunderhead Charge", "#a78bfa"),
    EMBER_STORM("ember_storm", "Cinder Ember-Storm", "#fb923c");

    companion object {
        fun fromWire(raw: String?): WorldAnomalyKind? =
            entries.firstOrNull { it.wire == raw }
    }
}

data class WorldAnomalyDef(
    val kind: WorldAnomalyKind,
    val title: String,
    val subtitle: String,
    val loreNote: String,
    val effectSummary: String,
    val shelterAdvice: String,
    val validBiomes: Set<BiomeId>,
    val validSeasons: Set<Season>,
    val nightOnly: Boolean = false,
    val dayFriendly: Boolean = true,
    val durationSec: Double = 140.0,
    val tintColorRgb: Triple<Int, Int, Int>,
    val tintAlpha: Float,
    val rareDropTemplateId: String? = null,
    val rareDropLabel: String? = null,
)

data class ActiveWorldAnomaly(
    val kind: WorldAnomalyKind,
    val originZone: BiomeId,
    var remainingSec: Double,
    val totalDurationSec: Double,
    var spawnedNodeCount: Int = 0,
    var lightningTimerSec: Double = 8.0,
    var lightningTargetX: Double? = null,
    var lightningTargetY: Double? = null,
    var lightningTelegraphSec: Double = 0.0,
)

data class AnomalyDiscoveryRecord(
    val kind: WorldAnomalyKind,
    val firstSeenDay: Int,
    var sightings: Int = 1,
    val firstBiome: BiomeId = BiomeId.VALENFORD,
)

// ── Phase C: Audio Preferences & Overhead Barks ────────────────────────────

enum class BarkFrequency(val wire: String, val label: String, val cooldownScale: Double) {
    FREQUENT("frequent", "Frequent", 0.55),
    BALANCED("balanced", "Balanced", 1.0),
    QUIET("quiet", "Quiet", 1.9),
    OFF("off", "Off", 9999.0);

    companion object {
        fun fromWire(raw: String?): BarkFrequency =
            entries.firstOrNull { it.wire == raw } ?: BALANCED
    }
}

enum class BarkTone(val accentHex: String) {
    WARM("#fbbf24"),
    WEATHER("#7dd3fc"),
    DREAD("#fb7185"),
    MYSTIC("#c4b5fd"),
    COMPANION("#4ade80"),
    HOSTILE("#f97316"),
    THOUGHT("#e2e8f0"),
}

data class OverheadBark(
    val id: String,
    val anchorType: String, // "player" | "npc" | "pet" | "enemy"
    val anchorId: String,
    val speakerName: String,
    val text: String,
    val tone: BarkTone,
    var remainingSec: Double = 3.8,
    val durationSec: Double = 3.8,
)

// ── Phase D: Era Chronicle & World Aftermath ───────────────────────────────

data class EraChronicleEntry(
    val id: String,
    val category: String,
    val title: String,
    val detail: String,
    val accentHex: String,
    val dayLabel: String,
)
