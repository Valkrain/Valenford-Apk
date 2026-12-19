package com.example.game.data

import com.example.game.model.Alignment
import com.example.game.model.BiomeId
import com.example.game.model.CompanionRole
import com.example.game.model.CreatureDisposition
import com.example.game.model.CreatureRarity
import com.example.game.model.CreatureTamingSpec
import com.example.game.model.EnemyKind
import com.example.game.model.NpcDirectoryEntry
import com.example.game.model.PetSignatureSpec
import com.example.game.model.QuestCategory
import com.example.game.model.SkillId
import com.example.game.model.SkillRequirement
import com.example.game.model.TameItemRequirement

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

/**
 * Immutable base combat and movement attributes for a tameable [BeastDefinition].
 */
data class BeastBaseStats(
    val hp: Double,
    val damage: Double,
    val speed: Double,
    val attackRange: Double,
    val aggroRange: Double,
    val wanderRadius: Double,
    val disposition: CreatureDisposition,
    val isRanged: Boolean = false,
    val projectileColor: String? = null,
    val companionRole: CompanionRole = CompanionRole.MELEE,
    val rarityLabel: CreatureRarity = CreatureRarity.COMMON,
)

/**
 * Immutable taming gate, bait, calming ritual, and threshold rules for a [BeastDefinition].
 */
data class BeastTamingRequirements(
    val tameable: Boolean = true,
    val minTaming: Double,
    val supplementalSkills: List<SkillRequirement> = emptyList(),
    val requiredItem: TameItemRequirement? = null,
    val favoredBaitId: String? = null,
    val weakenBelowRatio: Double? = null,
    val calmSteps: Int = 2,
    val maxPatience: Int = 4,
)

/**
 * Immutable compiled definition for a tameable beast species.
 * IDs follow the canonical `beast_<region>_<name>` format.
 */
data class BeastDefinition(
    val id: String,
    val name: String,
    val speciesOrType: String,
    val habitatLocationIds: List<String>,
    val baseStats: BeastBaseStats,
    val tamingRequirements: BeastTamingRequirements,
    val abilitiesOrSkills: List<String>,
    val lootDropIds: List<String>,
    val loreId: String,
    val enemyKind: EnemyKind,
    val goldDrop: Pair<Int, Int>,
    val signature: PetSignatureSpec? = null,
    val loreHint: String = "",
) {
    /** Projects this beast definition into the legacy [CreatureTamingSpec] runtime contract. */
    fun toTamingSpec(): CreatureTamingSpec = CreatureTamingSpec(
        kind = enemyKind,
        label = name,
        isHuman = false,
        tameable = tamingRequirements.tameable,
        isRanged = baseStats.isRanged,
        projectileColor = baseStats.projectileColor,
        minTaming = tamingRequirements.minTaming,
        supplementalSkills = tamingRequirements.supplementalSkills,
        requiredItem = tamingRequirements.requiredItem,
        favoredBaitId = tamingRequirements.favoredBaitId,
        weakenBelowRatio = tamingRequirements.weakenBelowRatio,
        rarityLabel = baseStats.rarityLabel,
        companionRole = baseStats.companionRole,
        habitats = habitatLocationIds.mapNotNull { loc ->
            BiomeId.entries.firstOrNull { it.wire == loc }
        },
        calmSteps = tamingRequirements.calmSteps,
        maxPatience = tamingRequirements.maxPatience,
        signature = signature,
        loreHint = loreHint,
    )
}

/**
 * Immutable base combat and AI stats for an [EnemyDefinition].
 */
data class EnemyBaseStats(
    val hp: Double,
    val damage: Double,
    val speed: Double,
    val aggroRange: Double,
    val attackRange: Double,
    val attackCooldown: Double = 0.0,
    val wanderRadius: Double? = null,
    val disposition: CreatureDisposition = CreatureDisposition.HOSTILE,
    val alignment: Alignment = Alignment.EVIL,
    val isRanged: Boolean = false,
    val isBoss: Boolean = false,
    val isElite: Boolean = false,
    val mythicTier: Int = 0,
)

/**
 * Immutable currency, fame, and skill XP rewards for defeating an [EnemyDefinition].
 */
data class EnemyRewards(
    val goldMin: Int,
    val goldMax: Int,
    val fameReward: Int = 0,
    val combatSkillXp: Double = 0.35,
    val tacticsSkillXp: Double = 0.25,
    val companionXpNote: String = "max(1.4, level * 0.45)",
) {
    val goldDrop: Pair<Int, Int> get() = goldMin to goldMax
}

/**
 * Optional Rift Trial Echo metadata attached to boss [EnemyDefinition] records.
 */
data class RiftBossStats(
    val title: String,
    val realmLabel: String,
    val unlockHint: String,
    val baseHp: Double,
    val baseDamage: Double,
    val speed: Double,
    val attackRange: Double,
)

/**
 * Immutable compiled definition for a hostile enemy archetype, named elite, boss, arena wave
 * challenger, or dynamic encounter creature.
 * IDs follow the canonical `enemy_<region>_<name>` format.
 */
data class EnemyDefinition(
    val id: String,
    val name: String,
    val factionOrType: String,
    val habitatLocationIds: List<String>,
    val baseStats: EnemyBaseStats,
    val behaviorOrAiPattern: String,
    val abilitiesOrSkills: List<String>,
    val lootDropIds: List<String>,
    val xpOrCurrencyRewards: EnemyRewards,
    val loreId: String,
    val enemyKind: EnemyKind,
    val primaryZoneId: BiomeId,
    val customId: String? = null,
    val eliteId: String? = null,
    val eliteTitle: String? = null,
    val interiorId: String? = null,
    val defaultX: Double? = null,
    val defaultY: Double? = null,
    val loreNote: String = "",
    val accentHex: String? = null,
    val riftStats: RiftBossStats? = null,
)
