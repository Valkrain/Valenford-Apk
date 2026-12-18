package com.example.game.data

import com.example.game.model.BiomeId
import com.example.game.model.NpcDirectoryEntry

/**
 * Immutable compiled registry of all 48 Valenford NPCs, keyed by canonical NPC ID.
 * Pulls descriptive metadata from the existing compiled [NPC_PROFILES] and [NPC_DIRECTORY]
 * so there is a single source of truth compiled directly into DEX bytecode.
 */
object NpcData {
    private data class NpcSeed(
        val id: String,
        val name: String,
        val zoneId: BiomeId,
        val defaultLocationId: String,
        val questIds: List<String> = emptyList(),
        val extraTrees: List<NpcDialogueTreeDef> = emptyList(),
    )

    private val seeds: List<NpcSeed> = listOf(
        // === Valenford Capital & Surroundings ===
        NpcSeed(
            id = "npc_crier",
            name = "Herald Rowan",
            zoneId = BiomeId.VALENFORD,
            defaultLocationId = "valenford_central_plaza",
            extraTrees = listOf(
                NpcDialogueTreeDef("rumors_and_news", DialogueCondition.Always, "rumors", "Share rumors and road alerts across the six realms."),
            ),
        ),
        NpcSeed(
            id = "npc_torin",
            name = "Master Torin",
            zoneId = BiomeId.VALENFORD,
            defaultLocationId = "valenford_guild_smithy",
            questIds = listOf("fractured_anvil", "main_accord_saga", "tanners_craft"),
            extraTrees = listOf(
                NpcDialogueTreeDef("anvil_quest", DialogueCondition.QuestActive("fractured_anvil"), "root", "Ember-Coal recovery and Vane pact resolution."),
                NpcDialogueTreeDef("accord_council", DialogueCondition.QuestAtStep("main_accord_saga", 6), "root", "Guild Compact pledge and Crown reforging."),
                NpcDialogueTreeDef("crown_fate", DialogueCondition.QuestAtStep("main_accord_saga", 9), "root", "Shatter the Pale Crown on the First Anvil."),
            ),
        ),
        NpcSeed(
            id = "npc_aldric",
            name = "Mayor Aldric",
            zoneId = BiomeId.VALENFORD,
            defaultLocationId = "valenford_town_hall",
            questIds = listOf("mayors_ledger", "main_accord_saga"),
            extraTrees = listOf(
                NpcDialogueTreeDef("ledger_quest", DialogueCondition.QuestActive("mayors_ledger"), "root", "Sealed Tax Ledger turn-in."),
                NpcDialogueTreeDef("accord_compact", DialogueCondition.QuestAtStep("main_accord_saga", 6), "root", "Pledge the Accord to the Guild Compact."),
                NpcDialogueTreeDef("homestead_deeds", DialogueCondition.Always, "root", "Homestead Land Deed sales and civic charters."),
            ),
        ),
        NpcSeed(
            id = "npc_orin_archivist",
            name = "Chronicler Orin",
            zoneId = BiomeId.VALENFORD,
            defaultLocationId = "valenford_town_hall",
            questIds = listOf("main_accord_saga", "chronicle_of_stones", "sanctums_of_the_six"),
            extraTrees = listOf(
                NpcDialogueTreeDef("saga_charter", DialogueCondition.QuestAtStep("main_accord_saga", 1), "root", "Verify the Charter of the First Accord."),
                NpcDialogueTreeDef("saga_seals", DialogueCondition.QuestActive("main_accord_saga"), "root", "Track and deliver the three lost Accord Seals."),
                NpcDialogueTreeDef("waystones", DialogueCondition.QuestActive("chronicle_of_stones"), "root", "Waystone attunement and lore book atlas check."),
                NpcDialogueTreeDef("sanctums", DialogueCondition.QuestActive("sanctums_of_the_six"), "root", "Register discovered Secret Sanctums."),
            ),
        ),
        NpcSeed(
            id = "npc_mira",
            name = "Alchemist Mira",
            zoneId = BiomeId.VALENFORD,
            defaultLocationId = "valenford_apothecary",
            questIds = listOf("apprentice_reagents", "mayors_ledger", "main_accord_saga"),
            extraTrees = listOf(
                NpcDialogueTreeDef("ledger_bribe", DialogueCondition.QuestActive("mayors_ledger"), "root", "Secret alternate turn-in for the Tax Ledger."),
                NpcDialogueTreeDef("arcane_covenant", DialogueCondition.QuestAtStep("main_accord_saga", 6), "root", "Pledge the Accord to the Arcane Covenant."),
                NpcDialogueTreeDef("bind_crown", DialogueCondition.QuestAtStep("main_accord_saga", 9), "root", "Bind the Shattered Pale Crown's magic."),
            ),
        ),
        NpcSeed(
            id = "npc_healer_town",
            name = "Healer Elara",
            zoneId = BiomeId.VALENFORD,
            defaultLocationId = "valenford_sanctuary",
            questIds = listOf("sanctuary_vigil", "main_accord_saga"),
            extraTrees = listOf(
                NpcDialogueTreeDef("vigil_oil", DialogueCondition.QuestActive("sanctuary_vigil"), "root", "Deliver Consecrated Oil to wandering healers."),
                NpcDialogueTreeDef("seal_crown", DialogueCondition.QuestAtStep("main_accord_saga", 9), "root", "Seal the Shattered Pale Crown in the Sanctuary."),
            ),
        ),
        NpcSeed(
            id = "npc_lyra",
            name = "Captain Lyra",
            zoneId = BiomeId.VALENFORD,
            defaultLocationId = "valenford_north_gate",
            questIds = listOf("whispering_blight", "hearth_and_grain", "main_accord_saga"),
            extraTrees = listOf(
                NpcDialogueTreeDef("blight_report", DialogueCondition.QuestActive("whispering_blight"), "root", "Report the Ancient Grove Shrine's fate."),
                NpcDialogueTreeDef("sylvan_seal", DialogueCondition.QuestAtStep("main_accord_saga", 2), "root", "Confirm the Sylvan Accord Seal recovery."),
                NpcDialogueTreeDef("frontier_charter", DialogueCondition.QuestAtStep("main_accord_saga", 6), "root", "Pledge the Accord to the Frontier Charter."),
            ),
        ),
        NpcSeed(
            id = "npc_bramwell",
            name = "Innkeeper Bramwell",
            zoneId = BiomeId.VALENFORD,
            defaultLocationId = "valenford_hearthstone_tavern",
            questIds = listOf("hearth_and_grain"),
            extraTrees = listOf(
                NpcDialogueTreeDef("hearthbread", DialogueCondition.QuestActive("hearth_and_grain"), "root", "Collect provisions for the North Gate watch."),
            ),
        ),
        NpcSeed(
            id = "npc_barden_minstrel",
            name = "Minstrel Barden",
            zoneId = BiomeId.VALENFORD,
            defaultLocationId = "valenford_hearthstone_tavern",
        ),
        NpcSeed(
            id = "npc_fenna",
            name = "Fenna the Tanner",
            zoneId = BiomeId.VALENFORD,
            defaultLocationId = "valenford_tannery_cottage",
            questIds = listOf("tanners_craft"),
        ),
        NpcSeed(
            id = "npc_barnaby",
            name = "Old Barnaby",
            zoneId = BiomeId.VALENFORD,
            defaultLocationId = "valenford_angler_shack",
            questIds = listOf("bell_of_silverwind"),
        ),
        NpcSeed(
            id = "npc_merrick",
            name = "Watchman Merrick",
            zoneId = BiomeId.VALENFORD,
            defaultLocationId = "valenford_east_gate",
        ),
        NpcSeed(
            id = "npc_aurelia_festival",
            name = "Steward Aurelia",
            zoneId = BiomeId.VALENFORD,
            defaultLocationId = "valenford_festival_pavilion",
        ),
        NpcSeed(
            id = "npc_gareth_arena",
            name = "Arena Master Gareth",
            zoneId = BiomeId.VALENFORD,
            defaultLocationId = "valenford_proving_arena",
        ),
        NpcSeed(
            id = "npc_vex_fence",
            name = "Vex \"Silkhand\" Locke",
            zoneId = BiomeId.VALENFORD,
            defaultLocationId = "valenford_tavern_alley",
        ),
        NpcSeed(
            id = "npc_tomas_shepherd",
            name = "Old Shepherd Tomas",
            zoneId = BiomeId.VALENFORD,
            defaultLocationId = "valenford_westfield_shack",
            questIds = listOf("westfield_wolf_scare"),
        ),
        // === Whispering Woods ===
        NpcSeed(
            id = "npc_yara_woods",
            name = "Trapper Yara",
            zoneId = BiomeId.WOODS,
            defaultLocationId = "woods_brook_camp",
            questIds = listOf("trapper_snare_line"),
        ),
        NpcSeed(
            id = "npc_kaelen_woods",
            name = "Watch-Scout Kaelen",
            zoneId = BiomeId.WOODS,
            defaultLocationId = "woods_timberwatch_tower",
            questIds = listOf("timberwatch_wolf_bane"),
        ),
        NpcSeed(
            id = "npc_rowan_timberwatch",
            name = "Fletcher Oswin",
            zoneId = BiomeId.WOODS,
            defaultLocationId = "woods_timberwatch_tower",
        ),
        NpcSeed(
            id = "npc_garret_woodsman",
            name = "Old Woodsman Garret",
            zoneId = BiomeId.WOODS,
            defaultLocationId = "woods_fernhollow_hut",
            questIds = listOf("fernhollow_yew_wards"),
        ),
        // === Sunlit Coast ===
        NpcSeed(
            id = "npc_corin",
            name = "Mariner Corin",
            zoneId = BiomeId.COAST,
            defaultLocationId = "coast_sunlit_harbor",
            questIds = listOf("smugglers_beacon", "main_accord_saga"),
            extraTrees = listOf(
                NpcDialogueTreeDef("tidecaller_seal", DialogueCondition.QuestAtStep("main_accord_saga", 3), "root", "Lead on the Tidecaller Navigation Seal."),
                NpcDialogueTreeDef("cipher_sale", DialogueCondition.QuestAtStep("smugglers_beacon", 2), "root", "Quietly trade the Smuggler Signal Cipher."),
            ),
        ),
        NpcSeed(
            id = "npc_mirella_coast",
            name = "Tide-Watch Mirella",
            zoneId = BiomeId.COAST,
            defaultLocationId = "coast_tidewatch_tower",
            questIds = listOf("smugglers_beacon", "main_accord_saga"),
        ),
        NpcSeed(
            id = "npc_halia_harbor",
            name = "Quartermaster Halia",
            zoneId = BiomeId.COAST,
            defaultLocationId = "coast_sunlit_harbor",
        ),
        NpcSeed(
            id = "npc_mirek_fence",
            name = "Quartermaster Mirek",
            zoneId = BiomeId.COAST,
            defaultLocationId = "coast_smugglers_cove",
        ),
        NpcSeed(
            id = "npc_maris_fisher",
            name = "Fisherwoman Maris",
            zoneId = BiomeId.COAST,
            defaultLocationId = "coast_driftwood_hut",
            questIds = listOf("driftwood_tide_nets"),
        ),
        // === Ironcrag Foothills ===
        NpcSeed(
            id = "npc_vane",
            name = "Chief Vane",
            zoneId = BiomeId.IRONCRAG,
            defaultLocationId = "ironcrag_bandit_stockade",
            questIds = listOf("fractured_anvil", "main_accord_saga"),
            extraTrees = listOf(
                NpcDialogueTreeDef("coal_pact", DialogueCondition.QuestActive("fractured_anvil"), "root", "Trade 3 Iron Ingots for the Dwarven Ember-Coal."),
                NpcDialogueTreeDef("highland_oath", DialogueCondition.QuestAtStep("main_accord_saga", 4), "root", "Highland accord for the Stone-Heart."),
                NpcDialogueTreeDef("frontier_charter_vane", DialogueCondition.QuestAtStep("main_accord_saga", 6), "root", "Pledge the Accord to Vane's Frontier Charter."),
            ),
        ),
        NpcSeed(
            id = "npc_durn_ironcrag",
            name = "Prospector Durn",
            zoneId = BiomeId.IRONCRAG,
            defaultLocationId = "ironcrag_crossroads",
            questIds = listOf("durns_mithril_claim"),
        ),
        NpcSeed(
            id = "npc_orla_ironcrag",
            name = "Quartermaster Orla",
            zoneId = BiomeId.IRONCRAG,
            defaultLocationId = "ironcrag_crossroads",
        ),
        NpcSeed(
            id = "npc_halvard_assayer",
            name = "Retired Assayer Halvard",
            zoneId = BiomeId.IRONCRAG,
            defaultLocationId = "ironcrag_assay_office",
            questIds = listOf("assay_ore_samples"),
        ),
        // === Ashen Caldera ===
        NpcSeed(
            id = "npc_borin",
            name = "Hermit Smith Borin",
            zoneId = BiomeId.CALDERA,
            defaultLocationId = "caldera_forge_outpost",
            questIds = listOf("borins_obsidian_temper", "main_accord_saga"),
            extraTrees = listOf(
                NpcDialogueTreeDef("reforge_core", DialogueCondition.QuestAtStep("main_accord_saga", 5), "root", "Temper the Reforged Anvil Core."),
            ),
        ),
        NpcSeed(
            id = "npc_talia_caldera",
            name = "Ember-Alchemist Talia",
            zoneId = BiomeId.CALDERA,
            defaultLocationId = "caldera_forge_outpost",
        ),
        NpcSeed(
            id = "npc_veylan_scout",
            name = "Ash-Scout Veylan",
            zoneId = BiomeId.CALDERA,
            defaultLocationId = "caldera_cinder_refuge",
            questIds = listOf("caldera_salamander_watch"),
        ),
        // === Haunted Ruins ===
        NpcSeed(
            id = "npc_vesper_ruins",
            name = "Relic Peddler Vesper",
            zoneId = BiomeId.RUINS,
            defaultLocationId = "ruins_scriptorium_camp",
        ),
        NpcSeed(
            id = "npc_veyra_ruins",
            name = "Scholar Veyra",
            zoneId = BiomeId.RUINS,
            defaultLocationId = "ruins_sealed_scriptorium",
            questIds = listOf("veyras_sealed_tomes", "main_accord_saga"),
            extraTrees = listOf(
                NpcDialogueTreeDef("pale_crown_wards", DialogueCondition.QuestAtStep("main_accord_saga", 7), "root", "Decode the Pale Crown Catacomb bone-wards."),
            ),
        ),
        NpcSeed(
            id = "npc_cassian_ruins",
            name = "Warden-Paladin Cassian",
            zoneId = BiomeId.RUINS,
            defaultLocationId = "ruins_vigil_outpost",
        ),
        NpcSeed(
            id = "npc_pell_scout",
            name = "Scout-Initiate Pell",
            zoneId = BiomeId.RUINS,
            defaultLocationId = "ruins_north_watch_shack",
            questIds = listOf("ruins_signal_lanterns"),
        ),
        // === Wandering Healers ===
        NpcSeed(
            id = "npc_healer_val_field",
            name = "Wandering Healer Linnea",
            zoneId = BiomeId.VALENFORD,
            defaultLocationId = "valenford_west_road",
            questIds = listOf("sanctuary_vigil"),
        ),
        NpcSeed(
            id = "npc_healer_wandering_1",
            name = "Wandering Healer Galen",
            zoneId = BiomeId.WOODS,
            defaultLocationId = "woods_south_trail",
            questIds = listOf("sanctuary_vigil"),
        ),
        NpcSeed(
            id = "npc_healer_ironcrag",
            name = "Wandering Healer Dain",
            zoneId = BiomeId.IRONCRAG,
            defaultLocationId = "ironcrag_west_road",
        ),
        NpcSeed(
            id = "npc_healer_wandering_2",
            name = "Wandering Healer Soren",
            zoneId = BiomeId.RUINS,
            defaultLocationId = "ruins_west_verge",
        ),
        NpcSeed(
            id = "npc_healer_wandering_3",
            name = "Wandering Healer Lyssa",
            zoneId = BiomeId.CALDERA,
            defaultLocationId = "caldera_south_trail",
        ),
        NpcSeed(
            id = "npc_healer_wandering_4",
            name = "Wandering Healer Bram",
            zoneId = BiomeId.COAST,
            defaultLocationId = "coast_north_road",
        ),
        // === Roaming Road Travelers ===
        NpcSeed("traveler_caravan_merchant", "Merchant Varik", BiomeId.VALENFORD, "roaming_highways"),
        NpcSeed("traveler_wandering_scholar", "Scholar Lyris", BiomeId.VALENFORD, "roaming_highways"),
        NpcSeed("traveler_pilgrim_healer", "Pilgrim Mireth", BiomeId.VALENFORD, "roaming_highways"),
        NpcSeed("traveler_campfire_minstrel", "Bard Corvus", BiomeId.VALENFORD, "roaming_highways"),
        NpcSeed("traveler_bounty_hunter", "Bounty-Tracker Kael", BiomeId.IRONCRAG, "roaming_highways"),
        NpcSeed("traveler_rival_ranger", "Pathfinder Sera", BiomeId.WOODS, "roaming_highways"),
    )

    private val directoryById: Map<String, NpcDirectoryEntry> by lazy {
        NPC_DIRECTORY.associateBy { it.id }
    }

    val entries: Map<String, NpcDefinition> by lazy {
        val out = LinkedHashMap<String, NpcDefinition>(seeds.size)
        for (seed in seeds) {
            val profile = NPC_PROFILES[seed.id]
            val dir = directoryById[seed.id]
            val trees = buildList {
                add(NpcDialogueTreeDef("greeting", DialogueCondition.Always, "root", "Default greeting and services."))
                addAll(seed.extraTrees)
            }
            out[seed.id] = NpcDefinition(
                id = seed.id,
                name = dir?.name ?: seed.name,
                title = profile?.title ?: dir?.role ?: "Resident",
                faction = profile?.faction ?: "Valenford Civic Council",
                defaultLocationId = seed.defaultLocationId,
                zoneId = dir?.zoneId ?: seed.zoneId,
                dialogueTrees = trees,
                questIds = seed.questIds,
                dispositionNote = profile?.dispositionNote ?: "",
                mannerism = profile?.mannerism ?: "",
                directoryEntry = dir,
            )
        }
        java.util.Collections.unmodifiableMap(out)
    }

    fun get(id: String): NpcDefinition? = entries[id]
}
