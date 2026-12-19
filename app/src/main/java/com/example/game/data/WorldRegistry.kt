package com.example.game.data

import android.util.Log
import com.example.game.model.*

/**
 * Result of [WorldRegistry.validateIntegrity] executed in debug builds.
 */
data class RegistryIntegrityReport(
    val errors: List<String>,
    val warnings: List<String>,
    val npcCount: Int,
    val questCount: Int,
    val loreCount: Int,
    val beastCount: Int = 0,
    val enemyCount: Int = 0,
) {
    val isHealthy: Boolean get() = errors.isEmpty()
}

/**
 * Single compiled runtime entry point for NPCs, quests, lore records,
 * and lightweight save progress extraction.
 */
object WorldRegistry {
    private const val TAG = "WorldRegistry"

    // --- NPC lookups ---
    val npcs: Map<String, NpcDefinition> get() = NpcData.entries
    fun npc(id: String): NpcDefinition? = NpcData.get(id)
    fun npcDirectory(): List<NpcDirectoryEntry> =
        NpcData.entries.values.mapNotNull { it.directoryEntry }

    // --- Quest lookups & instantiation ---
    val quests: Map<String, QuestDefinition> get() = QuestData.entries
    fun quest(id: String): QuestDefinition? = QuestData.get(id)
    fun questLocationHint(questId: String): QuestLocationHint? = QuestData.get(questId)?.locationHint
    fun createInitialQuests(): MutableList<QuestProgress> =
        QuestData.entries.values.map { QuestData.instantiateProgress(it) }.toMutableList()

    // --- Lore lookups ---
    val lore: Map<String, LoreEntry> get() = LoreData.entries
    fun loreByCategory(category: LoreCategory): List<LoreEntry> = LoreData.byCategory(category)
    fun loreEntry(category: LoreCategory, rawId: String): LoreEntry? = LoreData.get(category, rawId)

    fun books(): Map<String, LoreBookEntry> = LORE_BOOKS
    fun book(bookId: String): LoreBookEntry? =
        if (LoreData.get(LoreCategory.BOOK, bookId) != null) LORE_BOOKS[bookId] else null

    fun chronicles(): List<StoryChronicleEntry> = WORLD_CHRONICLE_ENTRIES
    fun chronicle(chronicleId: String): StoryChronicleEntry? =
        if (LoreData.get(LoreCategory.CHRONICLE, chronicleId) != null) {
            WORLD_CHRONICLE_ENTRIES.firstOrNull { it.id == chronicleId }
        } else null

    fun rumors(): List<RumorEntry> = RUMOR_ENTRIES
    fun rumor(rumorId: String): RumorEntry? =
        if (LoreData.get(LoreCategory.RUMOR, rumorId) != null) {
            RUMOR_ENTRIES.firstOrNull { it.id == rumorId }
        } else null

    fun realms(): List<RealmLoreEntry> = REALM_LORE_ENTRIES
    fun realm(zoneId: BiomeId): RealmLoreEntry? =
        if (LoreData.get(LoreCategory.REALM, zoneId.wire) != null) {
            REALM_LORE_ENTRIES.firstOrNull { it.id == zoneId }
        } else null

    fun letters(): List<HearthLetterDef> = HEARTH_LETTERS
    fun letter(letterId: String): HearthLetterDef? =
        if (LoreData.get(LoreCategory.LETTER, letterId) != null) {
            HEARTH_LETTERS.firstOrNull { it.id == letterId }
        } else null

    fun shrines(): List<HiddenLoreShrineSpec> = HIDDEN_LORE_SHRINES
    fun shrine(shrineId: String): HiddenLoreShrineSpec? =
        if (LoreData.get(LoreCategory.SHRINE, shrineId) != null) {
            HIDDEN_LORE_SHRINES.firstOrNull { it.id == shrineId }
        } else null

    // --- Bestiary & Enemy lookups ---
    val beasts: Map<String, BeastDefinition> get() = BeastData.entries
    fun beast(id: String): BeastDefinition? = BeastData.get(id)
    fun beastByKind(kind: EnemyKind): BeastDefinition? = BeastData.byKind(kind)

    val enemies: Map<String, EnemyDefinition> get() = EnemyData.entries
    fun enemy(id: String): EnemyDefinition? = EnemyData.get(id)
    fun enemiesByKind(kind: EnemyKind): List<EnemyDefinition> = EnemyData.byKind(kind)
    fun enemyByCustomOrEliteId(id: String): EnemyDefinition? = EnemyData.byCustomOrEliteId(id)

    // --- Lightweight save progress projection ---
    fun buildSaveProgress(
        player: PlayerState,
        quests: List<QuestProgress>,
    ): WorldSaveProgress {
        val activeSteps = LinkedHashMap<String, Int>()
        val completedIds = LinkedHashSet<String>()
        for (q in quests) {
            if (q.stage >= 99) {
                completedIds += q.id
            } else if (q.stage > 0) {
                activeSteps[q.id] = q.stage
            }
        }
        val unlockedLore = LinkedHashSet<String>().apply {
            player.knownChronicles.forEach { add(LoreData.keyFor(LoreCategory.CHRONICLE, it)) }
            player.readLoreBooks.forEach { add(LoreData.keyFor(LoreCategory.BOOK, it)) }
            player.knownRumors.forEach { add(LoreData.keyFor(LoreCategory.RUMOR, it)) }
            player.discoveredRealms.forEach { add(LoreData.keyFor(LoreCategory.REALM, it.wire)) }
            player.receivedLetters.forEach { add(LoreData.keyFor(LoreCategory.LETTER, it)) }
        }
        val flags = LinkedHashSet<String>().apply {
            player.metNpcs.forEach { add("met:$it") }
            player.defeatedElites.forEach { add("defeated:$it") }
            player.attunedWaystones.forEach { add("waystone:$it") }
            player.discoveredStructures.forEach { add("structure:$it") }
            player.readLoreBooks.forEach { add("read:$it") }
            player.readLetters.forEach { add("read_letter:$it") }
            player.claimedDeeds.forEach { add("deed:$it") }
            for (q in quests) {
                if (!q.branch.isNullOrBlank()) {
                    add("quest_branch:${q.id}:${q.branch}")
                }
            }
        }
        return WorldSaveProgress(
            saveSchemaVersion = CURRENT_SAVE_SCHEMA_VERSION,
            activeQuestSteps = activeSteps,
            completedQuestIds = completedIds,
            unlockedLoreIds = unlockedLore,
            worldFlags = flags,
        )
    }

    /**
     * Debug-only integrity audit across [NpcData], [QuestData], and [LoreData].
     * Verifies all prerequisite IDs, NPC references, quest links, and lore unlock flags.
     */
    fun validateIntegrity(isDebug: Boolean): RegistryIntegrityReport {
        if (!isDebug) {
            return RegistryIntegrityReport(emptyList(), emptyList(), 0, 0, 0, 0, 0)
        }
        val errors = mutableListOf<String>()
        val warnings = mutableListOf<String>()
        val npcMap = NpcData.entries
        val questMap = QuestData.entries
        val loreMap = LoreData.entries
        val beastMap = BeastData.entries
        val enemyMap = EnemyData.entries
        val validBiomes = BiomeId.entries.map { it.wire }.toSet()

        val validEnemyKinds = EnemyKind.entries.map { it.wire }.toSet()
        val validEnemyIds = buildSet {
            addAll(validEnemyKinds)
            addAll(RIFT_BOSS_PRESET_IDS)
            for (e in enemyMap.values) {
                add(e.id)
                e.customId?.let { add(it) }
                e.eliteId?.let { add(it) }
            }
        }

        // Check QuestData references
        for ((qId, q) in questMap) {
            for (prereq in q.prerequisiteQuestIds) {
                if (prereq !in questMap) {
                    errors += "Quest '$qId' references unknown prerequisite quest '$prereq'."
                }
            }
            if (q.giverNpcId != null && q.giverNpcId !in npcMap) {
                errors += "Quest '$qId' references unknown giverNpcId '${q.giverNpcId}'."
            }
            for ((itemId, _) in q.rewards.items) {
                if (itemId !in RESOURCE_ITEMS) {
                    errors += "Quest '$qId' reward references unknown item ID '$itemId'."
                }
            }
            if (q.steps.isEmpty()) {
                errors += "Quest '$qId' has no steps defined."
            }
            val seenIndices = HashSet<Int>()
            for (step in q.steps) {
                if (!seenIndices.add(step.stepIndex)) {
                    errors += "Quest '$qId' has duplicate stepIndex ${step.stepIndex}."
                }
                if (step.completionFlag.isBlank()) {
                    errors += "Quest '$qId' step ${step.stepIndex} has blank completionFlag."
                }
                validateObjectiveRefs(qId, step.stepIndex, step.objectiveType, npcMap, validEnemyIds, errors)
            }
        }

        // Check NpcData references
        for ((nId, n) in npcMap) {
            for (linkedQuest in n.questIds) {
                if (linkedQuest !in questMap) {
                    errors += "NPC '$nId' links to unknown quest '$linkedQuest'."
                }
            }
            for (tree in n.dialogueTrees) {
                validateDialogueCondition(nId, tree.id, tree.condition, questMap, errors)
            }
        }

        // Check LoreData references & unlock flags
        for ((lKey, entry) in loreMap) {
            if (entry.unlockFlag.isBlank()) {
                errors += "Lore entry '$lKey' has blank unlockFlag."
            }
            entry.unlocksChronicleId?.let { cid ->
                if (LoreData.keyFor(LoreCategory.CHRONICLE, cid) !in loreMap) {
                    warnings += "Lore entry '$lKey' references unknown unlocksChronicleId '$cid'."
                }
            }
            entry.unlocksRumorId?.let { rid ->
                if (LoreData.keyFor(LoreCategory.RUMOR, rid) !in loreMap) {
                    warnings += "Lore entry '$lKey' references unknown unlocksRumorId '$rid'."
                }
            }
        }

        // Check BeastData IDs, habitats, loot/bait item IDs, and loreId references
        for ((bId, b) in beastMap) {
            if (!bId.startsWith("beast_") || bId != b.id) {
                errors += "Beast '$bId' violates canonical 'beast_<region>_<name>' key/id contract."
            }
            if (b.habitatLocationIds.isEmpty()) {
                errors += "Beast '$bId' has empty habitatLocationIds."
            }
            for (hab in b.habitatLocationIds) {
                if (hab !in validBiomes && !hab.startsWith("interior_")) {
                    errors += "Beast '$bId' references unknown habitat location '$hab'."
                }
            }
            for (itemId in b.lootDropIds) {
                if (itemId !in RESOURCE_ITEMS) {
                    errors += "Beast '$bId' references unknown loot item ID '$itemId'."
                }
            }
            b.tamingRequirements.favoredBaitId?.let { baitId ->
                if (baitId !in RESOURCE_ITEMS) {
                    errors += "Beast '$bId' references unknown favoredBaitId '$baitId'."
                }
            }
            b.tamingRequirements.requiredItem?.let { req ->
                if (req.templateId !in RESOURCE_ITEMS) {
                    errors += "Beast '$bId' references unknown required tame item '${req.templateId}'."
                }
            }
            if (b.loreId !in loreMap) {
                errors += "Beast '$bId' references unknown loreId '${b.loreId}'."
            }
        }

        // Check EnemyData IDs, habitats, loot item IDs, and loreId references
        for ((eId, e) in enemyMap) {
            if (!eId.startsWith("enemy_") || eId != e.id) {
                errors += "Enemy '$eId' violates canonical 'enemy_<region>_<name>' key/id contract."
            }
            if (e.habitatLocationIds.isEmpty()) {
                errors += "Enemy '$eId' has empty habitatLocationIds."
            }
            for (hab in e.habitatLocationIds) {
                if (hab !in validBiomes && !hab.startsWith("interior_")) {
                    errors += "Enemy '$eId' references unknown habitat location '$hab'."
                }
            }
            for (itemId in e.lootDropIds) {
                if (itemId !in RESOURCE_ITEMS) {
                    errors += "Enemy '$eId' references unknown loot item ID '$itemId'."
                }
            }
            if (e.loreId !in loreMap) {
                errors += "Enemy '$eId' references unknown loreId '${e.loreId}'."
            }
        }

        if (errors.isEmpty() && warnings.isEmpty()) {
            Log.i(
                TAG,
                "Integrity check passed: ${npcMap.size} NPCs, ${questMap.size} quests, ${loreMap.size} lore entries, ${beastMap.size} beasts, ${enemyMap.size} enemies.",
            )
        } else {
            errors.forEach { Log.e(TAG, "INTEGRITY ERROR: $it") }
            warnings.forEach { Log.w(TAG, "INTEGRITY WARNING: $it") }
        }
        return RegistryIntegrityReport(
            errors = errors,
            warnings = warnings,
            npcCount = npcMap.size,
            questCount = questMap.size,
            loreCount = loreMap.size,
            beastCount = beastMap.size,
            enemyCount = enemyMap.size,
        )
    }

    private fun validateObjectiveRefs(
        questId: String,
        stepIndex: Int,
        objective: QuestStepObjective,
        npcMap: Map<String, NpcDefinition>,
        validEnemyIds: Set<String>,
        errors: MutableList<String>,
    ) {
        when (objective) {
            is QuestStepObjective.TalkToNpc -> {
                if (objective.npcId !in npcMap) {
                    errors += "Quest '$questId' step $stepIndex TalkToNpc references unknown NPC '${objective.npcId}'."
                }
            }
            is QuestStepObjective.CollectItem -> {
                if (objective.itemId !in RESOURCE_ITEMS) {
                    errors += "Quest '$questId' step $stepIndex CollectItem references unknown item '${objective.itemId}'."
                }
                objective.altItemId?.let { altId ->
                    if (altId !in RESOURCE_ITEMS) {
                        errors += "Quest '$questId' step $stepIndex CollectItem references unknown altItemId '$altId'."
                    }
                }
            }
            is QuestStepObjective.DefeatTarget -> {
                if (objective.targetId !in validEnemyIds) {
                    errors += "Quest '$questId' step $stepIndex DefeatTarget references unknown target '${objective.targetId}'."
                }
            }
            is QuestStepObjective.Composite -> {
                for (sub in objective.objectives) {
                    validateObjectiveRefs(questId, stepIndex, sub, npcMap, validEnemyIds, errors)
                }
            }
            else -> Unit
        }
    }

    private fun validateDialogueCondition(
        npcId: String,
        treeId: String,
        condition: DialogueCondition,
        questMap: Map<String, QuestDefinition>,
        errors: MutableList<String>,
    ) {
        when (condition) {
            is DialogueCondition.QuestAtStep -> {
                val q = questMap[condition.questId]
                if (q == null) {
                    errors += "NPC '$npcId' tree '$treeId' references unknown quest '${condition.questId}'."
                } else if (q.steps.none { it.stepIndex == condition.stepIndex }) {
                    errors += "NPC '$npcId' tree '$treeId' references missing step ${condition.stepIndex} on quest '${condition.questId}'."
                }
            }
            is DialogueCondition.QuestActive -> {
                if (condition.questId !in questMap) {
                    errors += "NPC '$npcId' tree '$treeId' references unknown quest '${condition.questId}'."
                }
            }
            is DialogueCondition.QuestCompleted -> {
                if (condition.questId !in questMap) {
                    errors += "NPC '$npcId' tree '$treeId' references unknown quest '${condition.questId}'."
                }
            }
            is DialogueCondition.AllOf -> {
                for (sub in condition.conditions) {
                    validateDialogueCondition(npcId, treeId, sub, questMap, errors)
                }
            }
            DialogueCondition.Always, is DialogueCondition.HasFlag -> Unit
        }
    }
}
