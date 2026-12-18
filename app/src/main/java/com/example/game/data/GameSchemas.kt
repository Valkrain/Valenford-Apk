package com.example.game.data

import com.example.game.model.BiomeId
import com.example.game.model.NpcDirectoryEntry
import com.example.game.model.QuestCategory
import com.example.game.model.SkillId

/**
 * Schema version persisted inside every save slot.
 * Any save missing this version, having a different version, or failing deserialization
 * is wiped automatically and replaced with a fresh default state.
 */
const val CURRENT_SAVE_SCHEMA_VERSION: Int = 1

/**
 * Typed objective specification for a single [QuestStep].
 */
sealed interface QuestStepObjective {
    data class TalkToNpc(
        val npcId: String,
        val locationHint: String = "",
    ) : QuestStepObjective

    data class CollectItem(
        val itemId: String,
        val quantity: Int = 1,
        val altItemId: String? = null,
        val altQuantity: Int = 1,
    ) : QuestStepObjective

    data class DefeatTarget(
        val targetId: String,
        val count: Int = 1,
        val label: String = "",
    ) : QuestStepObjective

    data class ReachLocation(
        val biomeId: BiomeId,
        val x: Double? = null,
        val y: Double? = null,
        val label: String = "",
    ) : QuestStepObjective

    data class SetFlag(
        val flagId: String,
        val label: String = "",
    ) : QuestStepObjective

    data class Composite(
        val objectives: List<QuestStepObjective>,
    ) : QuestStepObjective
}

/**
 * Immutable reward summary attached to a [QuestDefinition].
 */
data class QuestReward(
    val gold: Int = 0,
    val fame: Int = 0,
    val reputation: Int = 0,
    val items: Map<String, Int> = emptyMap(),
    val skillXp: Map<SkillId, Double> = emptyMap(),
    val unlockLoreIds: List<String> = emptyList(),
    val note: String = "",
)

/**
 * Immutable representation of an ordered step within a [QuestDefinition].
 */
data class QuestStep(
    val stepIndex: Int,
    val description: String,
    val objectiveType: QuestStepObjective,
    val completionFlag: String,
    val actLabel: String? = null,
)

/**
 * Immutable quest definition compiled into DEX bytecode.
 */
data class QuestDefinition(
    val id: String,
    val title: String,
    val giverNpcId: String?,
    val giverLabel: String,
    val category: QuestCategory,
    val region: BiomeId?,
    val summary: String,
    val prerequisiteQuestIds: List<String> = emptyList(),
    val requiredFlags: List<String> = emptyList(),
    val steps: List<QuestStep>,
    val subGoal: Int = 0,
    val rewards: QuestReward = QuestReward(),
    val locationHint: QuestLocationHint? = null,
)

/**
 * Declarative predicate for conditional NPC dialogue trees.
 */
sealed interface DialogueCondition {
    data object Always : DialogueCondition

    data class QuestAtStep(
        val questId: String,
        val stepIndex: Int,
    ) : DialogueCondition

    data class QuestActive(
        val questId: String,
    ) : DialogueCondition

    data class QuestCompleted(
        val questId: String,
    ) : DialogueCondition

    data class HasFlag(
        val flagId: String,
    ) : DialogueCondition

    data class AllOf(
        val conditions: List<DialogueCondition>,
    ) : DialogueCondition
}

/**
 * Declares a conditional dialogue tree branch owned by an [NpcDefinition].
 */
data class NpcDialogueTreeDef(
    val id: String,
    val condition: DialogueCondition,
    val rootNodeId: String = "root",
    val summary: String = "",
)

/**
 * Immutable NPC definition compiled into DEX bytecode.
 */
data class NpcDefinition(
    val id: String,
    val name: String,
    val title: String,
    val faction: String,
    val defaultLocationId: String,
    val zoneId: BiomeId,
    val dialogueTrees: List<NpcDialogueTreeDef> = emptyList(),
    val questIds: List<String> = emptyList(),
    val dispositionNote: String = "",
    val mannerism: String = "",
    val directoryEntry: NpcDirectoryEntry? = null,
)

/**
 * Category discriminator for compiled [LoreEntry] records.
 */
enum class LoreCategory {
    CHRONICLE,
    BOOK,
    RUMOR,
    REALM,
    LETTER,
    SHRINE,
}

/**
 * Immutable lore record compiled into DEX bytecode.
 */
data class LoreEntry(
    val id: String,
    val category: LoreCategory,
    val title: String,
    val bodyText: String,
    val unlockFlag: String,
    val subtitle: String = "",
    val author: String = "",
    val location: String = "",
    val region: BiomeId? = null,
    val pages: List<String> = emptyList(),
    val insightSkill: SkillId? = null,
    val sourceHint: String = "",
    val unlocksChronicleId: String? = null,
    val unlocksRumorId: String? = null,
)

/**
 * Lightweight progress-only save payload anchored to [CURRENT_SAVE_SCHEMA_VERSION].
 */
data class WorldSaveProgress(
    val saveSchemaVersion: Int = CURRENT_SAVE_SCHEMA_VERSION,
    val activeQuestSteps: Map<String, Int> = emptyMap(),
    val completedQuestIds: Set<String> = emptySet(),
    val unlockedLoreIds: Set<String> = emptySet(),
    val worldFlags: Set<String> = emptySet(),
)
