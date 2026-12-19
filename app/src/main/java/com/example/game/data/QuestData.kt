package com.example.game.data

import com.example.game.model.BiomeId
import com.example.game.model.QuestCategory
import com.example.game.model.QuestProgress
import com.example.game.model.SkillId

/**
 * Immutable compiled registry of all 23 Valenford quests (Main Saga + 16 Side Quests + 6 Minor Site Quests).
 * Keeps every quest step, objective type, completion flag, prerequisite, and reward compiled into DEX bytecode.
 */
object QuestData {
    private data class QuestMeta(
        val giverNpcId: String?,
        val prerequisiteQuestIds: List<String> = emptyList(),
        val requiredFlags: List<String> = emptyList(),
        val rewards: QuestReward = QuestReward(),
        val stepObjectives: Map<Int, QuestStepObjective> = emptyMap(),
    )

    private val metadataById: Map<String, QuestMeta> = mapOf(
        "main_accord_saga" to QuestMeta(
            giverNpcId = "npc_orin_archivist",
            rewards = QuestReward(
                gold = 1000,
                fame = 250,
                note = "Branch-dependent Act VI alliance & Act IX Shattered Pale Crown resolution.",
            ),
            stepObjectives = mapOf(
                0 to QuestStepObjective.TalkToNpc("npc_orin_archivist", "Valenford Town Hall"),
                1 to QuestStepObjective.Composite(
                    listOf(
                        QuestStepObjective.SetFlag("read:book_accord_charter", "Read Charter of the First Accord"),
                        QuestStepObjective.TalkToNpc("npc_orin_archivist", "Valenford Town Hall"),
                    )
                ),
                2 to QuestStepObjective.Composite(
                    listOf(
                        QuestStepObjective.ReachLocation(BiomeId.WOODS, 190.0, 52.0, "Hollowroot Warren / Grove Shrine"),
                        QuestStepObjective.CollectItem("sylvan_accord_seal", 1),
                        QuestStepObjective.TalkToNpc("npc_lyra", "North Gate or Town Hall"),
                    )
                ),
                3 to QuestStepObjective.Composite(
                    listOf(
                        QuestStepObjective.ReachLocation(BiomeId.COAST, 64.0, 212.0, "Sunken Sea-Cavern / Smuggler's Cove"),
                        QuestStepObjective.CollectItem("tidecaller_nav_seal", 1),
                        QuestStepObjective.TalkToNpc("npc_orin_archivist", "Valenford Town Hall"),
                    )
                ),
                4 to QuestStepObjective.Composite(
                    listOf(
                        QuestStepObjective.DefeatTarget("elite_grimjaw_golem", 1, "Grimjaw the Mithril-Breaker (or Vane accord)"),
                        QuestStepObjective.CollectItem("highland_stone_heart", 1),
                        QuestStepObjective.TalkToNpc("npc_orin_archivist", "Valenford Town Hall"),
                    )
                ),
                5 to QuestStepObjective.Composite(
                    listOf(
                        QuestStepObjective.CollectItem("mithril_ingot", 2),
                        QuestStepObjective.CollectItem("obsidian_shard", 2),
                        QuestStepObjective.TalkToNpc("npc_borin", "Caldera Forge Outpost"),
                    )
                ),
                6 to QuestStepObjective.SetFlag("accord_faction_pledged", "Pledge the Reforged Accord"),
                7 to QuestStepObjective.Composite(
                    listOf(
                        QuestStepObjective.TalkToNpc("npc_veyra_ruins", "Sealed Scriptorium"),
                        QuestStepObjective.DefeatTarget("elite_vaelor_knight", 1, "Lord Marshal Vaelor"),
                    )
                ),
                8 to QuestStepObjective.Composite(
                    listOf(
                        QuestStepObjective.DefeatTarget("boss_malakor", 1, "Malakor the Lich Lord"),
                        QuestStepObjective.CollectItem("shattered_pale_crown", 1),
                    )
                ),
                9 to QuestStepObjective.SetFlag("pale_crown_resolved", "Shatter with Torin, seal with Elara, or bind with Mira"),
            ),
        ),
        "fractured_anvil" to QuestMeta(
            giverNpcId = "npc_torin",
            rewards = QuestReward(gold = 180, fame = 40, note = "Deliver Ember-Coal to Torin or strike a pact with Chief Vane."),
            stepObjectives = mapOf(
                0 to QuestStepObjective.TalkToNpc("npc_torin", "Valenford Guild Smithy"),
                1 to QuestStepObjective.CollectItem("dwarven_coal", 1, altItemId = "iron_ingot", altQuantity = 3),
                2 to QuestStepObjective.TalkToNpc("npc_torin", "Valenford Guild Smithy or Chief Vane's Stockade"),
            ),
        ),
        "whispering_blight" to QuestMeta(
            giverNpcId = "npc_lyra",
            rewards = QuestReward(gold = 160, fame = 45, note = "Purify for Ranger Yew Heartwood or cleave for Blighted Heartwood."),
            stepObjectives = mapOf(
                0 to QuestStepObjective.TalkToNpc("npc_lyra", "Valenford North Gate"),
                1 to QuestStepObjective.ReachLocation(BiomeId.WOODS, 190.0, 52.0, "Ancient Grove Shrine"),
                2 to QuestStepObjective.TalkToNpc("npc_lyra", "Valenford North Gate"),
            ),
        ),
        "mayors_ledger" to QuestMeta(
            giverNpcId = "npc_aldric",
            rewards = QuestReward(gold = 260, fame = 50, note = "Or sell privately to Alchemist Mira for 320g and discounts."),
            stepObjectives = mapOf(
                0 to QuestStepObjective.TalkToNpc("npc_aldric", "Valenford Town Hall"),
                1 to QuestStepObjective.CollectItem("tax_ledger", 1),
                2 to QuestStepObjective.TalkToNpc("npc_aldric", "Town Hall (or Alchemist Mira)"),
            ),
        ),
        "hearth_and_grain" to QuestMeta(
            giverNpcId = "npc_bramwell",
            rewards = QuestReward(gold = 95, fame = 20, skillXp = mapOf(SkillId.COOKING to 2.0)),
            stepObjectives = mapOf(
                0 to QuestStepObjective.TalkToNpc("npc_bramwell", "The Hearthstone Tavern"),
                1 to QuestStepObjective.Composite(
                    listOf(
                        QuestStepObjective.CollectItem("hearth_bread", 2, altItemId = "roasted_venison", altQuantity = 2),
                        QuestStepObjective.TalkToNpc("npc_lyra", "Valenford North Gate"),
                    )
                ),
                2 to QuestStepObjective.TalkToNpc("npc_bramwell", "The Hearthstone Tavern"),
            ),
        ),
        "tanners_craft" to QuestMeta(
            giverNpcId = "npc_fenna",
            rewards = QuestReward(gold = 110, fame = 24, skillXp = mapOf(SkillId.TAILORING to 2.2)),
            stepObjectives = mapOf(
                0 to QuestStepObjective.TalkToNpc("npc_fenna", "Fenna's Leather & Loom Cottage"),
                1 to QuestStepObjective.Composite(
                    listOf(
                        QuestStepObjective.CollectItem("cured_hide", 4),
                        QuestStepObjective.CollectItem("oak_timber", 2),
                    )
                ),
                2 to QuestStepObjective.TalkToNpc("npc_torin", "Valenford Guild Smithy"),
            ),
        ),
        "bell_of_silverwind" to QuestMeta(
            giverNpcId = "npc_barnaby",
            rewards = QuestReward(gold = 125, fame = 30, skillXp = mapOf(SkillId.FISHING to 2.5)),
            stepObjectives = mapOf(
                0 to QuestStepObjective.TalkToNpc("npc_barnaby", "Silverwind Angler Shack"),
                1 to QuestStepObjective.SetFlag("fish:silverwind_toll_bell", "Catch 3 fish or dredge the Silverwind Toll Bell"),
                2 to QuestStepObjective.SetFlag("read:book_town_toll_ledger", "Cross-check Silverwind River-Bridge & Tariff Roll"),
                3 to QuestStepObjective.TalkToNpc("npc_barnaby", "Silverwind Angler Shack"),
            ),
        ),
        "apprentice_reagents" to QuestMeta(
            giverNpcId = "npc_mira",
            rewards = QuestReward(gold = 120, fame = 25, skillXp = mapOf(SkillId.ALCHEMY to 2.5)),
            stepObjectives = mapOf(
                0 to QuestStepObjective.TalkToNpc("npc_mira", "Mira's Apothecary"),
                1 to QuestStepObjective.CollectItem("arcane_herb", 3),
                2 to QuestStepObjective.TalkToNpc("npc_mira", "Mira's Apothecary"),
            ),
        ),
        "sanctuary_vigil" to QuestMeta(
            giverNpcId = "npc_healer_town",
            rewards = QuestReward(
                gold = 165,
                fame = 35,
                reputation = 22,
                items = mapOf("healing_potion" to 3),
                skillXp = mapOf(SkillId.MAGERY to 2.5),
            ),
            stepObjectives = mapOf(
                0 to QuestStepObjective.TalkToNpc("npc_healer_town", "Sanctuary of Light"),
                1 to QuestStepObjective.TalkToNpc("npc_healer_val_field", "West Road (102, 186)"),
                2 to QuestStepObjective.TalkToNpc("npc_healer_wandering_1", "Whispering Woods (180, 228)"),
                3 to QuestStepObjective.TalkToNpc("npc_healer_town", "Valenford Sanctuary"),
            ),
        ),
        "chronicle_of_stones" to QuestMeta(
            giverNpcId = "npc_orin_archivist",
            rewards = QuestReward(gold = 180, fame = 50, skillXp = mapOf(SkillId.CARTOGRAPHY to 3.0)),
            stepObjectives = mapOf(
                0 to QuestStepObjective.TalkToNpc("npc_orin_archivist", "Valenford Town Hall"),
                1 to QuestStepObjective.SetFlag("waystones_4_and_books_3", "Attune 4+ Waystones and read 3+ lore books"),
                2 to QuestStepObjective.TalkToNpc("npc_orin_archivist", "Valenford Town Hall"),
            ),
        ),
        "timberwatch_wolf_bane" to QuestMeta(
            giverNpcId = "npc_kaelen_woods",
            rewards = QuestReward(gold = 175, fame = 45, skillXp = mapOf(SkillId.ARCHERY to 2.2)),
            stepObjectives = mapOf(
                0 to QuestStepObjective.TalkToNpc("npc_kaelen_woods", "Timberwatch Ranger Tower"),
                1 to QuestStepObjective.DefeatTarget("wolf", 4, "Timber Wolves, Bramble Drifters, or Fenris"),
                2 to QuestStepObjective.TalkToNpc("npc_kaelen_woods", "Timberwatch Ranger Tower"),
            ),
        ),
        "trapper_snare_line" to QuestMeta(
            giverNpcId = "npc_yara_woods",
            rewards = QuestReward(
                gold = 170,
                fame = 35,
                items = mapOf("silken_snare" to 3),
                skillXp = mapOf(SkillId.TAMING to 3.2),
                note = "Fey-Dust turn-in grants 210g, 40 Fame, 2x rune_tether, and +3.8 Taming XP.",
            ),
            stepObjectives = mapOf(
                0 to QuestStepObjective.TalkToNpc("npc_yara_woods", "Whispering Brook Camp"),
                1 to QuestStepObjective.CollectItem("cured_hide", 3, altItemId = "fey_dust", altQuantity = 2),
                2 to QuestStepObjective.TalkToNpc("npc_yara_woods", "Whispering Brook Camp"),
            ),
        ),
        "smugglers_beacon" to QuestMeta(
            giverNpcId = "npc_mirella_coast",
            rewards = QuestReward(gold = 220, fame = 48, note = "Turn in to Mirella for Harbor Honor or sell to Mariner Corin."),
            stepObjectives = mapOf(
                0 to QuestStepObjective.TalkToNpc("npc_mirella_coast", "Cliffside Tidewatch Tower"),
                1 to QuestStepObjective.CollectItem("smuggler_cipher", 1),
                2 to QuestStepObjective.TalkToNpc("npc_mirella_coast", "Tidewatch Tower (or Mariner Corin)"),
            ),
        ),
        "durns_mithril_claim" to QuestMeta(
            giverNpcId = "npc_durn_ironcrag",
            rewards = QuestReward(gold = 240, fame = 52, skillXp = mapOf(SkillId.MINING to 2.8)),
            stepObjectives = mapOf(
                0 to QuestStepObjective.TalkToNpc("npc_durn_ironcrag", "Ironcrag Crossroads"),
                1 to QuestStepObjective.Composite(
                    listOf(
                        QuestStepObjective.DefeatTarget("golem", 3, "Ironcrag Golems, Raiders, or Grimjaw"),
                        QuestStepObjective.CollectItem("iron_ingot", 2),
                    )
                ),
                2 to QuestStepObjective.TalkToNpc("npc_durn_ironcrag", "Ironcrag Crossroads"),
            ),
        ),
        "borins_obsidian_temper" to QuestMeta(
            giverNpcId = "npc_borin",
            rewards = QuestReward(
                gold = 320,
                fame = 65,
                items = mapOf("caldera_cinder_chili" to 2),
                skillXp = mapOf(SkillId.BLACKSMITHING to 4.5),
            ),
            stepObjectives = mapOf(
                0 to QuestStepObjective.TalkToNpc("npc_borin", "Caldera Forge Outpost"),
                1 to QuestStepObjective.Composite(
                    listOf(
                        QuestStepObjective.CollectItem("obsidian_shard", 2),
                        QuestStepObjective.DefeatTarget("elite_ignis_wyvern", 1, "Ignis the Cinder-Tyrant"),
                    )
                ),
                2 to QuestStepObjective.TalkToNpc("npc_borin", "Caldera Forge Outpost"),
            ),
        ),
        "veyras_sealed_tomes" to QuestMeta(
            giverNpcId = "npc_veyra_ruins",
            rewards = QuestReward(gold = 300, fame = 72, skillXp = mapOf(SkillId.RUNECRAFT to 3.2)),
            stepObjectives = mapOf(
                0 to QuestStepObjective.TalkToNpc("npc_veyra_ruins", "Sealed Scriptorium"),
                1 to QuestStepObjective.CollectItem("malakor_journal", 1),
                2 to QuestStepObjective.TalkToNpc("npc_veyra_ruins", "Sealed Scriptorium"),
            ),
        ),
        "sanctums_of_the_six" to QuestMeta(
            giverNpcId = "npc_orin_archivist",
            rewards = QuestReward(gold = 280, fame = 90, skillXp = mapOf(SkillId.CARTOGRAPHY to 4.0)),
            stepObjectives = mapOf(
                0 to QuestStepObjective.TalkToNpc("npc_orin_archivist", "Valenford Town Hall"),
                1 to QuestStepObjective.SetFlag("secret_sanctums_2", "Discover at least 2 Secret Sanctums across the frontier"),
                2 to QuestStepObjective.TalkToNpc("npc_orin_archivist", "Valenford Town Hall"),
            ),
        ),
        "westfield_wolf_scare" to QuestMeta(
            giverNpcId = "npc_tomas_shepherd",
            rewards = QuestReward(gold = 85, fame = 18),
            stepObjectives = mapOf(
                0 to QuestStepObjective.TalkToNpc("npc_tomas_shepherd", "Westfield Shepherd's Shack"),
                1 to QuestStepObjective.DefeatTarget("wolf", 3, "Meadow Foxes, Wolves, or Boars"),
            ),
        ),
        "fernhollow_yew_wards" to QuestMeta(
            giverNpcId = "npc_garret_woodsman",
            rewards = QuestReward(gold = 110, fame = 24, skillXp = mapOf(SkillId.LUMBERJACKING to 2.0)),
            stepObjectives = mapOf(
                0 to QuestStepObjective.TalkToNpc("npc_garret_woodsman", "Fernhollow Woodsman's Hut"),
                1 to QuestStepObjective.CollectItem("yew_timber", 3),
            ),
        ),
        "driftwood_tide_nets" to QuestMeta(
            giverNpcId = "npc_maris_fisher",
            rewards = QuestReward(gold = 120, fame = 26, skillXp = mapOf(SkillId.FISHING to 2.0)),
            stepObjectives = mapOf(
                0 to QuestStepObjective.TalkToNpc("npc_maris_fisher", "Driftwood Fisher's Hut"),
                1 to QuestStepObjective.DefeatTarget("crab", 3, "Coral Sandcrabs or Reef Drakes"),
            ),
        ),
        "assay_ore_samples" to QuestMeta(
            giverNpcId = "npc_halvard_assayer",
            rewards = QuestReward(gold = 140, fame = 30, skillXp = mapOf(SkillId.MINING to 2.2)),
            stepObjectives = mapOf(
                0 to QuestStepObjective.TalkToNpc("npc_halvard_assayer", "Old Assay Office Shack"),
                1 to QuestStepObjective.CollectItem("iron_ore", 3),
            ),
        ),
        "caldera_salamander_watch" to QuestMeta(
            giverNpcId = "npc_veylan_scout",
            rewards = QuestReward(gold = 220, fame = 48),
            stepObjectives = mapOf(
                0 to QuestStepObjective.TalkToNpc("npc_veylan_scout", "Cinder-Scout's Refuge Hut"),
                1 to QuestStepObjective.DefeatTarget("ember_salamander", 3, "Ember Salamanders or Ash Wyverns"),
            ),
        ),
        "ruins_signal_lanterns" to QuestMeta(
            giverNpcId = "npc_pell_scout",
            rewards = QuestReward(gold = 230, fame = 54),
            stepObjectives = mapOf(
                0 to QuestStepObjective.TalkToNpc("npc_pell_scout", "Warden's Overrun Watch-Shack"),
                1 to QuestStepObjective.Composite(
                    listOf(
                        QuestStepObjective.DefeatTarget("skeleton", 3, "Undead Skeletons or Wraiths"),
                        QuestStepObjective.CollectItem("ectoplasm", 2),
                    )
                ),
            ),
        ),
    )

    val entries: Map<String, QuestDefinition> by lazy {
        val rawQuests = buildExpandedInitialQuests()
        val out = LinkedHashMap<String, QuestDefinition>(rawQuests.size)
        for (q in rawQuests) {
            val meta = metadataById[q.id]
            val steps = q.objectives.entries
                .sortedBy { it.key }
                .map { (stepIdx, desc) ->
                    val objective = meta?.stepObjectives?.get(stepIdx)
                        ?: if (stepIdx >= 99) {
                            QuestStepObjective.SetFlag("quest:${q.id}:complete", desc)
                        } else {
                            QuestStepObjective.SetFlag("quest:${q.id}:step_$stepIdx", desc)
                        }
                    val patchedStep = when {
                        q.id == "main_accord_saga" && stepIdx == 6 -> QuestStep(
                            stepIndex = 6,
                            actLabel = "Act VI · Council of Valenford",
                            description = "Pledge the Reforged Anvil Core to Guild Compact (Torin or Aldric), Arcane Covenant (Mira), or Frontier Charter (Captain Lyra—or Chief Vane if already allied).",
                            objectiveType = QuestStepObjective.SetFlag(
                                flagId = "accord_faction_pledged",
                                label = "Pledge the Reforged Accord",
                            ),
                            completionFlag = "main_accord_act6_complete",
                        )
                        q.id == "sanctuary_vigil" && stepIdx == 1 -> QuestStep(
                            stepIndex = 1,
                            description = "Deliver 1x Consecrated Vigil Oil to Wandering Healer Linnea on the western meadow road.",
                            objectiveType = objective,
                            completionFlag = "sanctuary_vigil_step1",
                        )
                        q.id == "sanctuary_vigil" && stepIdx == 2 -> QuestStep(
                            stepIndex = 2,
                            description = "Deliver 1x Consecrated Vigil Oil to Wandering Healer Galen in Whispering Woods.",
                            objectiveType = objective,
                            completionFlag = "sanctuary_vigil_step2",
                        )
                        q.id == "sanctuary_vigil" && stepIdx == 3 -> QuestStep(
                            stepIndex = 3,
                            description = "Return to Healer Elara inside the Sanctuary of Light.",
                            objectiveType = objective,
                            completionFlag = "sanctuary_vigil_complete",
                        )
                        q.id == "trapper_snare_line" && stepIdx == 1 -> QuestStep(
                            stepIndex = 1,
                            description = "Bring 3x Cured Hide OR 2x Luminous Fey-Pollen to Trapper Yara.",
                            objectiveType = objective,
                            completionFlag = "trapper_snare_line_complete",
                        )
                        q.id == "borins_obsidian_temper" && stepIdx == 1 -> QuestStep(
                            stepIndex = 1,
                            description = "Gather 2x Obsidian Shard and slay Ignis the Cinder-Tyrant (or bring a Cinderheart Scale) for Hermit Smith Borin.",
                            objectiveType = objective,
                            completionFlag = "borins_obsidian_temper_complete",
                        )
                        else -> QuestStep(
                            stepIndex = stepIdx,
                            description = desc,
                            objectiveType = objective,
                            completionFlag = if (stepIdx >= 99) "quest:${q.id}:complete" else "quest:${q.id}:step_$stepIdx",
                            actLabel = q.actLabels[stepIdx],
                        )
                    }
                    patchedStep
                }
            val patchedSummary = when (q.id) {
                "sanctuary_vigil" -> "Carry Healer Elara's Consecrated Vigil Oil to Wandering Healer Linnea on the west road and Wandering Healer Galen in Whispering Woods."
                "trapper_snare_line" -> "Supply Trapper Yara with either 3x Cured Hide for snare leather or 2x Luminous Fey-Pollen for rune-tethers."
                "borins_obsidian_temper" -> "Bring 2x Obsidian Shard and prove your mettle against Ignis the Cinder-Tyrant so Hermit Smith Borin can test volcanic temper."
                else -> q.summary
            }
            out[q.id] = QuestDefinition(
                id = q.id,
                title = q.title,
                giverNpcId = meta?.giverNpcId,
                giverLabel = q.giver,
                category = q.category,
                region = q.region,
                summary = patchedSummary,
                prerequisiteQuestIds = meta?.prerequisiteQuestIds.orEmpty(),
                requiredFlags = meta?.requiredFlags.orEmpty(),
                steps = steps,
                subGoal = q.subGoal,
                rewards = meta?.rewards ?: QuestReward(),
                locationHint = QUEST_LOCATION_HINTS[q.id],
            )
        }
        java.util.Collections.unmodifiableMap(out)
    }

    fun get(id: String): QuestDefinition? = entries[id]

    fun instantiateProgress(def: QuestDefinition): QuestProgress = QuestProgress(
        id = def.id,
        title = def.title,
        giver = def.giverLabel,
        stage = 0,
        branch = null,
        summary = def.summary,
        objectives = def.steps.associate { it.stepIndex to it.description },
        category = def.category,
        region = def.region,
        actLabels = def.steps.mapNotNull { s -> s.actLabel?.let { s.stepIndex to it } }.toMap(),
        subProgress = 0,
        subGoal = def.subGoal,
    )
}
