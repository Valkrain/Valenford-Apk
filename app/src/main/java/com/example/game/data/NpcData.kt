package com.example.game.data

import com.example.game.model.BiomeId
import com.example.game.model.NpcDirectoryEntry
import java.util.Collections

/**
 * Immutable compiled registry of all 52 locked-in Valenford NPCs aligned with [GameSchemas.kt]
 * and LORE_BIBLE.md canon.
 * - Uses only the 10 canonical faction strings.
 * - Roaming NPCs anchor to [BiomeId.VALENFORD] with defaultLocationId = "roaming_valley_circuit".
 * - Preserves [NpcDirectoryEntry] links from [NPC_DIRECTORY] for the in-game People codex.
 */
object NpcData {
    private val directoryById: Map<String, NpcDirectoryEntry> by lazy {
        NPC_DIRECTORY.associateBy { it.id }
    }

    private val canonDefinitions: List<NpcDefinition> = listOf(
        // =========================================================================
        // TOWN OF VALENFORD (18 NPCs)
        // =========================================================================
        NpcDefinition(
            id = "npc_torin",
            name = "Master Torin",
            title = "Master of the First Anvil",
            faction = "Guild of the First Anvil",
            defaultLocationId = "valenford_guild_smithy",
            zoneId = BiomeId.VALENFORD,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("torin_default", DialogueCondition.Always, "torin_root", "Greeting, First Anvil craft, and Ember-Coal shortage."),
                NpcDialogueTreeDef("torin_accord_pledge", DialogueCondition.QuestAtStep("main_accord_saga", 6), "torin_pledge_guild", "Act VI Guild Compact pledge."),
                NpcDialogueTreeDef("torin_crown_fate", DialogueCondition.QuestAtStep("main_accord_saga", 9), "torin_shatter_crown", "Act IX choice to shatter the Pale Crown."),
                NpcDialogueTreeDef("torin_aftermath", DialogueCondition.HasFlag("aftermath_shatter_crown"), "torin_epilogue_shatter", "Epilogue reflection on Dunstan's anvil.")
            ),
            questIds = listOf("main_accord_saga", "fractured_anvil", "tanners_craft"),
            dispositionNote = "Great-grandson of Forgemaster Dunstan and former apprentice to Hermit Smith Borin. Blunt, proud of honest steel, and quietly regretful that he never brought Borin home from Caldera.",
            mannerism = "Tests a soot-darkened hammer against his scarred left palm while speaking."
        ),
        NpcDefinition(
            id = "npc_aldric",
            name = "Mayor Aldric III",
            title = "Mayor of Valenford",
            faction = "Valenford Civic Council",
            defaultLocationId = "valenford_town_hall",
            zoneId = BiomeId.VALENFORD,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("aldric_default", DialogueCondition.Always, "aldric_root", "Civic decrees, caravan tariffs, and Homestead Deeds."),
                NpcDialogueTreeDef("aldric_ledger", DialogueCondition.QuestActive("mayors_ledger"), "aldric_ledger_turnin", "Recovering the missing Sealed Tax Ledger."),
                NpcDialogueTreeDef("aldric_accord_pledge", DialogueCondition.QuestAtStep("main_accord_saga", 6), "aldric_pledge_guild", "Act VI Guild Compact pledge.")
            ),
            questIds = listOf("main_accord_saga", "mayors_ledger"),
            dispositionNote = "Grandson of Bursar Aldric I and son of Aldric II. Haunted by Malakor's betrayal on his father's watch; raised road tariffs out of fear of leaving the Square defenseless.",
            mannerism = "Fingers a worn brass signet beside stacks of unsealed tax writs."
        ),
        NpcDefinition(
            id = "npc_orin_archivist",
            name = "Chronicler Orin",
            title = "Keeper of the Accord",
            faction = "Valenford Civic Council",
            defaultLocationId = "valenford_town_hall",
            zoneId = BiomeId.VALENFORD,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("orin_default", DialogueCondition.Always, "orin_root", "Valley history, First Accord charter, and sanctum lore."),
                NpcDialogueTreeDef("orin_saga_seals", DialogueCondition.QuestActive("main_accord_saga"), "orin_saga_turnin", "Main Saga seal progression and Act I-IV turn-ins."),
                NpcDialogueTreeDef("orin_aftermath_arc", DialogueCondition.HasFlag("aftermath_arcanist_archived"), "orin_epilogue_caldris", "Comments on preserving Caldris's true archive.")
            ),
            questIds = listOf("main_accord_saga", "chronicle_of_stones", "sanctums_of_the_six"),
            dispositionNote = "Served as a young clerk under Aldric II during the Fracture. Believes honest memory heals old wounds and quietly champions Caldris's forgotten warnings.",
            mannerism = "Traces inked valley routes along parchment margins with a dry quill."
        ),
        NpcDefinition(
            id = "npc_mira",
            name = "Alchemist Mira",
            title = "Mistress of Tinctures",
            faction = "Silverwind Collegium",
            defaultLocationId = "valenford_apothecary",
            zoneId = BiomeId.VALENFORD,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("mira_default", DialogueCondition.Always, "mira_root", "Apothecary trade, Moonleaf reagents, and quiet pragmatism."),
                NpcDialogueTreeDef("mira_ledger_bribe", DialogueCondition.QuestActive("mayors_ledger"), "mira_buy_ledger", "Offers higher coin for the Sealed Tax Ledger."),
                NpcDialogueTreeDef("mira_accord_pledge", DialogueCondition.QuestAtStep("main_accord_saga", 6), "mira_pledge_arcane", "Act VI Arcane Covenant pledge."),
                NpcDialogueTreeDef("mira_crown_fate", DialogueCondition.QuestAtStep("main_accord_saga", 9), "mira_bind_crown", "Act IX choice to bind the Pale Crown's geometry."),
                NpcDialogueTreeDef("mira_aftermath", DialogueCondition.HasFlag("aftermath_bind_crown"), "mira_epilogue_bind", "Epilogue dialogue with trapped pale-fire wards.")
            ),
            questIds = listOf("main_accord_saga", "mayors_ledger", "apprentice_reagents"),
            dispositionNote = "Ex-Collegium researcher expelled for arguing Malakor's fear of decaying valley wards was valid. Pursues Moonleaf, Council leverage, and Pale Crown geometry to hold back Astral Rifts.",
            mannerism = "Swirls a stoppered violet vial slowly between pale, ink-stained fingers."
        ),
        NpcDefinition(
            id = "npc_healer_town",
            name = "Healer Elara",
            title = "Keeper of the Sanctuary",
            faction = "Order of Light",
            defaultLocationId = "valenford_sanctuary",
            zoneId = BiomeId.VALENFORD,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("elara_default", DialogueCondition.Always, "elara_root", "Sanctuary restoration and road healer blessings."),
                NpcDialogueTreeDef("elara_crown_fate", DialogueCondition.QuestAtStep("main_accord_saga", 9), "elara_seal_crown", "Act IX choice to sanctify and seal the Pale Crown."),
                NpcDialogueTreeDef("elara_aftermath", DialogueCondition.HasFlag("aftermath_seal_crown"), "elara_epilogue_seal", "Epilogue vigil blessing.")
            ),
            questIds = listOf("main_accord_saga", "sanctuary_vigil"),
            dispositionNote = "Mentor to Valenford's six wandering road healers. Took vows after tending southern garrison refugees 14 years ago; deeply wary of Alchemist Mira.",
            mannerism = "Rests both hands calmly atop a silvered oak staff beside the Sanctuary font."
        ),
        NpcDefinition(
            id = "npc_bramwell",
            name = "Innkeeper Bramwell",
            title = "Master of the Hearthstone",
            faction = "Free Road Guild",
            defaultLocationId = "valenford_hearthstone_tavern",
            zoneId = BiomeId.VALENFORD,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("bramwell_default", DialogueCondition.Always, "bramwell_root", "Rooms, stew, Crown & Bones tables, and road news.")
            ),
            questIds = listOf("hearth_and_grain"),
            dispositionNote = "Former Watch supply sergeant who served alongside Warden Hal. Remembers Chief Vane as a loyal quartermaster before Aldric's tariffs broke eastern morale.",
            mannerism = "Wipes an oak mug clean with a booming laugh while scanning every tavern door."
        ),
        NpcDefinition(
            id = "npc_barden_minstrel",
            name = "Minstrel Barden",
            title = "Hearthstone Balladeer",
            faction = "Free Road Guild",
            defaultLocationId = "valenford_hearthstone_tavern",
            zoneId = BiomeId.VALENFORD,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("barden_default", DialogueCondition.Always, "barden_root", "Hearthstone ballads and tavern gossip.")
            ),
            questIds = emptyList(),
            dispositionNote = "Friendly rival to traveling Bard Corvus; turns player deeds into song while quietly sharing indoor gossip with Herald Rowan.",
            mannerism = "Plucks three bright lute harmonics before answering any question."
        ),
        NpcDefinition(
            id = "npc_fenna",
            name = "Fenna the Tanner",
            title = "Mistress of Leather & Loom",
            faction = "Guild of the First Anvil",
            defaultLocationId = "valenford_tannery",
            zoneId = BiomeId.VALENFORD,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("fenna_default", DialogueCondition.Always, "fenna_root", "Hidework, tailoring, and smithy leather orders.")
            ),
            questIds = listOf("tanners_craft"),
            dispositionNote = "Trained by Sunlit Coast sail-stitchers before opening shop in Valenford. Brisk perfectionist loyal to Torin and practical craft.",
            mannerism = "Tests leather tension with a brass awl while sizing up a traveler's boots."
        ),
        NpcDefinition(
            id = "npc_barnaby",
            name = "Old Barnaby",
            title = "Silverwind Veteran Angler",
            faction = "Sunlit Mariners Guild",
            defaultLocationId = "valenford_angler_shack",
            zoneId = BiomeId.VALENFORD,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("barnaby_default", DialogueCondition.Always, "barnaby_root", "Brook fishing gear and sunken bridge lore."),
                NpcDialogueTreeDef("barnaby_bell_aftermath", DialogueCondition.HasFlag("aftermath_bell_restored"), "barnaby_epilogue_bell", "Speaks warmly of the restored Silverwind Bridge Bell.")
            ),
            questIds = listOf("bell_of_silverwind"),
            dispositionNote = "Fished from brook to outer reef for fifty years; recalls Tidewatcher Eamon's warning and spent decades hunting the drowned Bridge-Toll Bell.",
            mannerism = "Knots horsehair line by memory without glancing away from the river bend."
        ),
        NpcDefinition(
            id = "npc_lyra",
            name = "Captain Lyra",
            title = "Captain of the North Gate",
            faction = "Silverwind Rangers",
            defaultLocationId = "valenford_north_gate",
            zoneId = BiomeId.VALENFORD,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("lyra_default", DialogueCondition.Always, "lyra_root", "Northern woods patrols and blight threat."),
                NpcDialogueTreeDef("lyra_accord_pledge", DialogueCondition.QuestAtStep("main_accord_saga", 6), "lyra_pledge_frontier", "Act VI Frontier Charter pledge.")
            ),
            questIds = listOf("main_accord_saga", "whispering_blight", "hearth_and_grain"),
            dispositionNote = "Heir to Warden-Elder Elowen's ranger discipline. Distrusts Council delays and arcane secrecy alike; determined to stop Hollowroot's rot at the tree line.",
            mannerism = "Keeps one thumb hooked inside a faded green ranger cord while scanning the treeline."
        ),
        NpcDefinition(
            id = "npc_merrick",
            name = "Watchman Merrick",
            title = "South Gate Watchman",
            faction = "Valenford Civic Council",
            defaultLocationId = "valenford_south_gate",
            zoneId = BiomeId.VALENFORD,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("merrick_default", DialogueCondition.Always, "merrick_root", "South Gate vigilance and civic restitution fines.")
            ),
            questIds = emptyList(),
            dispositionNote = "Son of a garrison soldier slain beside Lord Marshal Vaelor. Steady, neighborly, and strict on bounty restitution while watching the haunted southern road.",
            mannerism = "Plants his halberd butt squarely on the flagstones before checking passes."
        ),
        NpcDefinition(
            id = "npc_crier",
            name = "Herald Rowan",
            title = "Voice of the Plaza",
            faction = "Valenford Civic Council",
            defaultLocationId = "valenford_plaza",
            zoneId = BiomeId.VALENFORD,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("rowan_default", DialogueCondition.Always, "rowan_root", "Square proclamations, caravan news, and civic rumors.")
            ),
            questIds = emptyList(),
            dispositionNote = "Quick-tongued crier who tracks every rumor in the Square and uses public bulletins to steer capable travelers toward stranded road patrols.",
            mannerism = "Snaps an ink-smudged broadsheet crisp before calling out the hour."
        ),
        NpcDefinition(
            id = "npc_aurelia_festival",
            name = "Steward Aurelia",
            title = "Keeper of the Seasonal Pavilion",
            faction = "Valenford Civic Council",
            defaultLocationId = "valenford_plaza",
            zoneId = BiomeId.VALENFORD,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("aurelia_default", DialogueCondition.Always, "aurelia_root", "Seasonal festivals, pavilion foods, and civic morale.")
            ),
            questIds = emptyList(),
            dispositionNote = "Treats seasonal feasts as vital medicine against winter despair; collaborates closely with Bramwell and Fenna to dress the Square.",
            mannerism = "Adjusts ribboned festival banners with brisk, cheerful precision."
        ),
        NpcDefinition(
            id = "npc_gareth_arena",
            name = "Arena Master Gareth",
            title = "Master of the Proving Grounds",
            faction = "Free Road Guild",
            defaultLocationId = "valenford_east_arena",
            zoneId = BiomeId.VALENFORD,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("gareth_default", DialogueCondition.Always, "gareth_root", "Three-tier Arena bouts and the legend of Kael-Vorn.")
            ),
            questIds = emptyList(),
            dispositionNote = "Ex-Ironcrag caravan champion who lost two fingers to a stone golem; founded the proving grounds to harden guards before frontier beasts reach the walls.",
            mannerism = "Crackles scarred knuckles while eyeing a challenger's stance and guard."
        ),
        NpcDefinition(
            id = "npc_vex_fence",
            name = "Vex \"Silkhand\" Locke",
            title = "Shadow Fence & Broker",
            faction = "The Silkhand Network",
            defaultLocationId = "valenford_hearthstone_alley",
            zoneId = BiomeId.VALENFORD,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("vex_default", DialogueCondition.Always, "vex_root", "Fencing contraband, forged watch writs, and discreet rumor.")
            ),
            questIds = emptyList(),
            dispositionNote = "Smooth-voiced ex-scribe who mastered forging Council tariff stamps. Runs Valenford's quiet alley trade behind the Hearthstone in coordination with Quartermaster Mirek.",
            mannerism = "Flips a filed copper coin smoothly across black leather knuckles."
        ),
        NpcDefinition(
            id = "npc_healer_val_field",
            name = "Wandering Healer Linnea",
            title = "Meadow Warden",
            faction = "Order of Light",
            defaultLocationId = "valenford_west_road",
            zoneId = BiomeId.VALENFORD,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("linnea_default", DialogueCondition.Always, "linnea_root", "Westfield road aid and Sanctuary vigil oil."),
                NpcDialogueTreeDef("linnea_vigil", DialogueCondition.QuestAtStep("sanctuary_vigil", 1), "linnea_vigil_oil", "Receives Consecrated Vigil Oil from Healer Elara.")
            ),
            questIds = listOf("sanctuary_vigil"),
            dispositionNote = "Former shepherdess who took Order vows after winter blight hit Westfield flocks. Tends travelers along the western road and swaps cider tips with Old Shepherd Tomas.",
            mannerism = "Shields a brass road-lantern inside her wool cloak against meadow gusts."
        ),
        NpcDefinition(
            id = "npc_tomas_shepherd",
            name = "Old Shepherd Tomas",
            title = "Westfield Freeholder",
            faction = "Valenford Civic Council",
            defaultLocationId = "valenford_westfield_shack",
            zoneId = BiomeId.VALENFORD,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("tomas_default", DialogueCondition.Always, "tomas_root", "Westfield pasture life, spiced cider, and wolf packs.")
            ),
            questIds = listOf("westfield_wolf_scare"),
            dispositionNote = "Stubborn elder holding his ancestral Westfield pasture despite growing wolf packs; remembers Bursar Aldric's sunken mint tales from his grandfather.",
            mannerism = "Leans heavily on a polished ash crook beside his bubbling cider pot."
        ),
        NpcDefinition(
            id = "npc_pip_clerk",
            name = "Archivist Pip",
            title = "Town Ledger Clerk",
            faction = "Valenford Civic Council",
            defaultLocationId = "valenford_town_hall",
            zoneId = BiomeId.VALENFORD,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("pip_default", DialogueCondition.Always, "pip_root", "Guild permits, Aldric's archive anxiety, and missing tax records.")
            ),
            questIds = emptyList(),
            dispositionNote = "Nervous junior clerk serving Mayor Aldric III and Chronicler Orin; accidentally overhears Council money troubles and frets over unpaid eastern escorts.",
            mannerism = "Balances three stacked ledgers under one chin while blinking behind brass spectacles."
        ),

        // =========================================================================
        // WHISPERING WOODS (5 NPCs)
        // =========================================================================
        NpcDefinition(
            id = "npc_yara_woods",
            name = "Trapper Yara",
            title = "Brookside Outfitter",
            faction = "Silverwind Rangers",
            defaultLocationId = "woods_brookside_camp",
            zoneId = BiomeId.WOODS,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("yara_default", DialogueCondition.Always, "yara_root", "Ethical trapping, taming lures, and Trapper Fennick's old camp.")
            ),
            questIds = listOf("trapper_snare_line"),
            dispositionNote = "Grew up near Trapper Fennick's Briarbrook camp before his disappearance. Prefers pines to stone walls and teaches snare discipline over needless slaughter.",
            mannerism = "Tests hemp snare cord between calloused thumbs while listening to birdcalls."
        ),
        NpcDefinition(
            id = "npc_kaelen_woods",
            name = "Watch-Scout Kaelen",
            title = "Timberwatch Sentinel",
            faction = "Silverwind Rangers",
            defaultLocationId = "woods_timberwatch_tower",
            zoneId = BiomeId.WOODS,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("kaelen_default", DialogueCondition.Always, "kaelen_root", "Hollowroot Warren watch and Fenris pack movements.")
            ),
            questIds = listOf("timberwatch_wolf_bane"),
            dispositionNote = "Captain Lyra's sharpest field lieutenant; has tracked Fenris the Gloom-Fang for months and watched root-rot poison local wolves.",
            mannerism = "Scans the dark canopy above Hollowroot with one hand resting on a nocked yew shaft."
        ),
        NpcDefinition(
            id = "npc_oswin_timberwatch",
            name = "Fletcher Oswin",
            title = "Timberwatch Master Fletcher",
            faction = "Silverwind Rangers",
            defaultLocationId = "woods_timberwatch_tower",
            zoneId = BiomeId.WOODS,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("oswin_default", DialogueCondition.Always, "oswin_root", "Yew shafts, venom arrows, and Timberwatch rest.")
            ),
            questIds = emptyList(),
            dispositionNote = "Quiet bowyer honoring Warden-Elder Elowen's pledge never to cut living green heartwood without need. Keeps Timberwatch armed against Hollowroot beasts.",
            mannerism = "Sights down an unfeathered yew arrow shaft with one squinted eye."
        ),
        NpcDefinition(
            id = "npc_garret_woodsman",
            name = "Old Woodsman Garret",
            title = "Fernhollow Elder",
            faction = "Silverwind Rangers",
            defaultLocationId = "woods_fernhollow_hut",
            zoneId = BiomeId.WOODS,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("garret_default", DialogueCondition.Always, "garret_root", "Healthy yew stands and defending Fernhollow.")
            ),
            questIds = listOf("fernhollow_yew_wards"),
            dispositionNote = "Oldest living forester in the northern pines; guards Fernhollow's healthy yew groves against both blight and reckless timber poachers.",
            mannerism = "Breathes slow pine-scented air while resting his wood-axe across one knee."
        ),
        NpcDefinition(
            id = "npc_healer_wandering_1",
            name = "Wandering Healer Galen",
            title = "Grove Pilgrim",
            faction = "Order of Light",
            defaultLocationId = "woods_pilgrim_post",
            zoneId = BiomeId.WOODS,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("galen_default", DialogueCondition.Always, "galen_root", "Grove healing and wolf-bite poultices."),
                NpcDialogueTreeDef("galen_vigil", DialogueCondition.QuestAtStep("sanctuary_vigil", 2), "galen_vigil_oil", "Receives the second Consecrated Vigil Oil flask.")
            ),
            questIds = listOf("sanctuary_vigil"),
            dispositionNote = "Ex-hunter who took Order vows after surviving a wolf mauling; believes living forests and the Order's Light draw from the same root.",
            mannerism = "Crushes dried yarrow and silverleaf cleanly inside a wooden mortar."
        ),

        // =========================================================================
        // IRONCRAG FOOTHILLS (6 NPCs)
        // =========================================================================
        NpcDefinition(
            id = "npc_vane",
            name = "Chief Vane",
            title = "Ironcrag Stockade Commander",
            faction = "Ironcrag Freebooters",
            defaultLocationId = "ironcrag_stockade",
            zoneId = BiomeId.IRONCRAG,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("vane_default", DialogueCondition.Always, "vane_root", "Highland tolls, Ember-Coal leverage, and Watch grievances."),
                NpcDialogueTreeDef(
                    "vane_accord_ally",
                    DialogueCondition.AllOf(
                        listOf(
                            DialogueCondition.QuestAtStep("main_accord_saga", 6),
                            DialogueCondition.HasFlag("choice_fractured_anvil_bandit_pact")
                        )
                    ),
                    "vane_pledge_frontier",
                    "Conditional Act VI Frontier Charter backing if previously allied."
                )
            ),
            questIds = listOf("main_accord_saga", "fractured_anvil"),
            dispositionNote = "Once listed on Warden Hal's Watch roster as a disciplined quartermaster. Mutinied over rising tariffs and abandoned southern guards; holds Ember-Coal as political leverage.",
            mannerism = "Taps a heavy steel gauntlet against a coal-crate lid while gauging a visitor's nerve."
        ),
        NpcDefinition(
            id = "npc_durn_ironcrag",
            name = "Prospector Durn",
            title = "Highland Claim-Seeker",
            faction = "Ironcrag Miners",
            defaultLocationId = "ironcrag_crossroads",
            zoneId = BiomeId.IRONCRAG,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("durn_default", DialogueCondition.Always, "durn_root", "Basalt seams, golem hazards, and Grandfather Roric's deed.")
            ),
            questIds = listOf("durns_mithril_claim"),
            dispositionNote = "Grandson of Prospector Roric. Refuses to kneel to Guild syndics or Vane's toll-takers alike, determined to reclaim his family's northern seam honestly.",
            mannerism = "Grinds basalt dust off his thumb while squinting up the northern crag trail."
        ),
        NpcDefinition(
            id = "npc_orla_ironcrag",
            name = "Quartermaster Orla",
            title = "Eastern Watchtower Smith",
            faction = "Guild of the First Anvil",
            defaultLocationId = "ironcrag_watchtower",
            zoneId = BiomeId.IRONCRAG,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("orla_default", DialogueCondition.Always, "orla_root", "Garrison smithing, highland patrols, and divided loyalties.")
            ),
            questIds = emptyList(),
            dispositionNote = "Torin-trained smith-soldier torn between Valenford duty and sympathy for unpaid highland miners; detests Vane's brigandry yet understands his fury.",
            mannerism = "Pings cold iron rivets with a tuning hammer before locking supply chests."
        ),
        NpcDefinition(
            id = "npc_halvard_assayer",
            name = "Retired Assayer Halvard",
            title = "Old Assay Mineralogist",
            faction = "Ironcrag Miners",
            defaultLocationId = "ironcrag_assay_office",
            zoneId = BiomeId.IRONCRAG,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("halvard_default", DialogueCondition.Always, "halvard_root", "Ore purity tests and Quarrymaster Thrain's evacuation.")
            ),
            questIds = listOf("assay_ore_samples"),
            dispositionNote = "Worked alongside Quarrymaster Thrain before runed golems shattered the quarry; still guards Thrain's evacuation tally inside a locked brass box.",
            mannerism = "Weighs ore lumps instinctively from palm to palm before speaking."
        ),
        NpcDefinition(
            id = "npc_healer_ironcrag",
            name = "Wandering Healer Dain",
            title = "Crag Confessor",
            faction = "Order of Light",
            defaultLocationId = "ironcrag_south_trail",
            zoneId = BiomeId.IRONCRAG,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("dain_default", DialogueCondition.Always, "dain_root", "Highland trauma care for miners and outlaws alike.")
            ),
            questIds = emptyList(),
            dispositionNote = "Stoic cleric treating battered prospectors and wounded freebooters alike, insisting cold stone and hunger are Ironcrag's true enemies.",
            mannerism = "Keeps clean linen bandages rolled tight inside a battered brass tin."
        ),
        NpcDefinition(
            id = "npc_brokk_envoy",
            name = "Brokk Coppervein",
            title = "Deep-Gate Factor",
            faction = "Ironcrag Miners",
            defaultLocationId = "ironcrag_mine_camp",
            zoneId = BiomeId.IRONCRAG,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("brokk_default", DialogueCondition.Always, "brokk_root", "Thane Dorak's ancient oath and why the Deep Gates remain sealed.")
            ),
            questIds = emptyList(),
            dispositionNote = "Sole dwarven trade factor remaining topside since Thane Dorak's clan sealed the lower gates after Guildmaster Roderic Mercer's caldera disaster.",
            mannerism = "Braids soot-darkened beard rings absentmindedly whenever surface mining is mentioned."
        ),

        // =========================================================================
        // SUNLIT COAST (7 NPCs)
        // =========================================================================
        NpcDefinition(
            id = "npc_corin",
            name = "Mariner Corin",
            title = "Harbor Chandlery Master",
            faction = "Sunlit Mariners Guild",
            defaultLocationId = "coast_harbor_chandlery",
            zoneId = BiomeId.COAST,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("corin_default", DialogueCondition.Always, "corin_root", "Harbor chandlery, sea-trade, and Cove rumors."),
                NpcDialogueTreeDef("corin_smugglers", DialogueCondition.QuestAtStep("smugglers_beacon", 2), "corin_smuggler_deal", "Offers coin and lures in exchange for the Smuggler Signal Cipher.")
            ),
            questIds = listOf("smugglers_beacon"),
            dispositionNote = "Pragmatic harbor quartermaster willing to bend Council customs rules if it keeps Saltreach families fed—putting him quietly at odds with Mirella.",
            mannerism = "Checks cargo manifests against a salt-warped brass scale."
        ),
        NpcDefinition(
            id = "npc_halia_harbor",
            name = "Quartermaster Halia",
            title = "Harbor Provisioner & Apothecary",
            faction = "Sunlit Mariners Guild",
            defaultLocationId = "coast_harbor_chandlery",
            zoneId = BiomeId.COAST,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("halia_default", DialogueCondition.Always, "halia_root", "Sea-mist salves, saffron bisque, and Great Squall lore.")
            ),
            questIds = emptyList(),
            dispositionNote = "Former ship's surgeon who turned to coastal alchemy after Commodore Barret's wrecks cursed the reef; exchanges discreet reagent notes with Alchemist Mira.",
            mannerism = "Crushes dried kelp crystals while simmering spiced harbor broth."
        ),
        NpcDefinition(
            id = "npc_mirella_coast",
            name = "Tide-Watch Mirella",
            title = "Cliffside Beacon Keeper",
            faction = "Sunlit Mariners Guild",
            defaultLocationId = "coast_tidewatch_tower",
            zoneId = BiomeId.COAST,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("mirella_default", DialogueCondition.Always, "mirella_root", "Signal lanterns, Admiral Isolde's code, and Cove smuggling."),
                NpcDialogueTreeDef("mirella_aftermath", DialogueCondition.HasFlag("aftermath_red_tide_broken"), "mirella_epilogue_beacon", "Celebrates restored gold beacon discipline.")
            ),
            questIds = listOf("smugglers_beacon"),
            dispositionNote = "Successor to Tidewatcher Eamon's cliff beacon. Incorruptible guardian of Isolde Tidecaller's lantern code against illicit Cove traffic.",
            mannerism = "Polishes a brass signal lens with a chamois rag without missing a wave break."
        ),
        NpcDefinition(
            id = "npc_maris_fisher",
            name = "Fisherwoman Maris",
            title = "Tide-Mouth Angler",
            faction = "Sunlit Mariners Guild",
            defaultLocationId = "coast_driftwood_hut",
            zoneId = BiomeId.COAST,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("maris_default", DialogueCondition.Always, "maris_root", "Mouth-of-Silverwind netting and aggressive reef crabs.")
            ),
            questIds = listOf("driftwood_tide_nets"),
            dispositionNote = "Sharp-tongued netmender at Silverwind Brook's mouth; old acquaintance of Barnaby who tracks violent sea-life driven ashore from the Sea-Cavern.",
            mannerism = "Draws tarred twine tight through a horn netting needle."
        ),
        NpcDefinition(
            id = "npc_mirek_fence",
            name = "Quartermaster Mirek",
            title = "Cove Smuggler Fence",
            faction = "The Silkhand Network",
            defaultLocationId = "coast_smugglers_cove",
            zoneId = BiomeId.COAST,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("mirek_default", DialogueCondition.Always, "mirek_root", "Cove salvage fencing, scarlet signal drops, and Barret wreck contraband."),
                NpcDialogueTreeDef("mirek_red_pact", DialogueCondition.HasFlag("aftermath_red_tide_pact"), "mirek_epilogue_pact", "Acknowledges Red Tide Cove protection.")
            ),
            questIds = emptyList(),
            dispositionNote = "Ex-harbor clerk ruined in a Council audit. Coordinates Cove lantern signals with Vex Locke and trades salvage pulled from Commodore Barret's sunken barques.",
            mannerism = "Keeps one boot braced on a salt-stained crate beside a shuttered scarlet lantern."
        ),
        NpcDefinition(
            id = "npc_healer_wandering_4",
            name = "Wandering Healer Bram",
            title = "Harbortide Almoner",
            faction = "Order of Light",
            defaultLocationId = "coast_harbor_road",
            zoneId = BiomeId.COAST,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("bram_default", DialogueCondition.Always, "bram_root", "Sailor cures and Tidewatcher Eamon's Abyssal Warning.")
            ),
            questIds = emptyList(),
            dispositionNote = "Sea-weathered cleric who lost a brother to drowned reef-horrors 19 years ago; warns newcomers never to ring haunted bells pulled from deep surf.",
            mannerism = "Sprinkles consecrated salt softly along the tide-line stones."
        ),
        NpcDefinition(
            id = "npc_renna_shipwright",
            name = "Shipwright Renna",
            title = "Reef-Hull Wright",
            faction = "Sunlit Mariners Guild",
            defaultLocationId = "coast_drydock_pier",
            zoneId = BiomeId.COAST,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("renna_default", DialogueCondition.Always, "renna_root", "Storm-hulled skiffs and humming bells dredged from Barret's reef.")
            ),
            questIds = emptyList(),
            dispositionNote = "Master ship-carpenter troubled by Eamon's Abyssal Warning after local divers hauled a clapperless brass ship-bell from the outer reef.",
            mannerism = "Taps oak hull planking with a caulking mallet to listen for hollow rot."
        ),

        // =========================================================================
        // ASHEN CALDERA (4 NPCs)
        // =========================================================================
        NpcDefinition(
            id = "npc_borin",
            name = "Hermit Smith Borin",
            title = "Volcanic Forgemaster",
            faction = "Guild of the First Anvil",
            defaultLocationId = "caldera_forge_outpost",
            zoneId = BiomeId.CALDERA,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("borin_default", DialogueCondition.Always, "borin_root", "Caldera penance, Torin's anvil, and volcanic tempering."),
                NpcDialogueTreeDef("borin_reforge", DialogueCondition.QuestAtStep("main_accord_saga", 5), "borin_anvil_core", "Act V forging of the Reforged Anvil Core.")
            ),
            questIds = listOf("main_accord_saga", "borins_obsidian_temper"),
            dispositionNote = "Master Torin's gruff mentor. Stayed at Caldera's vents in 42 years of penance after failing to stop Guildmaster Roderic Mercer from piercing magma.",
            mannerism = "Hisses hot tongs into an obsidian quench-trough before glancing up."
        ),
        NpcDefinition(
            id = "npc_talia_caldera",
            name = "Ember-Alchemist Talia",
            title = "Volcanic Blade-Oil Alchemist",
            faction = "Guild of the First Anvil",
            defaultLocationId = "caldera_forge_outpost",
            zoneId = BiomeId.CALDERA,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("talia_caldera_default", DialogueCondition.Always, "talia_caldera_root", "Rime Oil, frost wards, and anomalous cold vents.")
            ),
            questIds = emptyList(),
            dispositionNote = "Borin's fearless apprentice-partner who stayed in Caldera out of alchemical curiosity, distilling frost oils beside volcanic fissures.",
            mannerism = "Cools molten glass condensers directly against frost-warded stone."
        ),
        NpcDefinition(
            id = "npc_veylan_scout",
            name = "Ash-Scout Veylan",
            title = "Ashen Rim Pathfinder",
            faction = "Silverwind Rangers",
            defaultLocationId = "caldera_cinder_refuge",
            zoneId = BiomeId.CALDERA,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("veylan_default", DialogueCondition.Always, "veylan_root", "Volcanic vent routes, salamander nests, and Borin's safety.")
            ),
            questIds = listOf("caldera_salamander_watch"),
            dispositionNote = "Lyra's toughest high-altitude scout; charts shifting ash vents while quietly checking that elderly Borin still keeps water and rations.",
            mannerism = "Shakes fine gray cinder from a wrapped scarf before consulting charcoal maps."
        ),
        NpcDefinition(
            id = "npc_healer_wandering_3",
            name = "Wandering Healer Lyssa",
            title = "Ash-Road Sister",
            faction = "Order of Light",
            defaultLocationId = "caldera_ash_road",
            zoneId = BiomeId.CALDERA,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("lyssa_default", DialogueCondition.Always, "lyssa_root", "Ash-lung remedies and heat exhaustion care.")
            ),
            questIds = emptyList(),
            dispositionNote = "Stoic ash-road medic tending prospectors near caldera vents; respects Borin's silent penance far more than Valenford Council politics.",
            mannerism = "Steeps bitter lungwort tea inside a soot-blackened copper kettle."
        ),

        // =========================================================================
        // HAUNTED RUINS (5 NPCs)
        // =========================================================================
        NpcDefinition(
            id = "npc_vesper_ruins",
            name = "Relic Peddler Vesper",
            title = "Watchfire Reliquarian",
            faction = "Free Road Guild",
            defaultLocationId = "ruins_north_gate",
            zoneId = BiomeId.RUINS,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("vesper_default", DialogueCondition.Always, "vesper_root", "Watchfire trade and smuggling rations inward to Veyra.")
            ),
            questIds = emptyList(),
            dispositionNote = "Wry profiteer camping boldly outside the cursed gate; secretly slips lamp oil and dried rations inside to Scholar Veyra and Warden-Paladin Cassian.",
            mannerism = "Warms gloved palms over a blue-salted watchfire while eyeing the fog."
        ),
        NpcDefinition(
            id = "npc_veyra_ruins",
            name = "Scholar Veyra",
            title = "Archivist of the Sealed Wing",
            faction = "Silverwind Collegium",
            defaultLocationId = "ruins_sealed_scriptorium",
            zoneId = BiomeId.RUINS,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("veyra_default", DialogueCondition.Always, "veyra_root", "Malakor's fall, Apprentice Veren's warning, and Scriptorium seals."),
                NpcDialogueTreeDef("veyra_act_vii", DialogueCondition.QuestAtStep("main_accord_saga", 7), "veyra_citadel_wards", "Act VII unlocking the Pale Crown citadel wards.")
            ),
            questIds = listOf("main_accord_saga", "veyras_sealed_tomes"),
            dispositionNote = "Malakor's former peer who uncovered Caldris's true warning too late. Barricaded inside the Scriptorium for 14 years to keep Malakor's notes from reckless hands.",
            mannerism = "Presses a silver ward-key lightly against charred parchment bindings."
        ),
        NpcDefinition(
            id = "npc_cassian_ruins",
            name = "Warden-Paladin Cassian",
            title = "Order Vanguard",
            faction = "Order of Light",
            defaultLocationId = "ruins_sealed_scriptorium",
            zoneId = BiomeId.RUINS,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("cassian_default", DialogueCondition.Always, "cassian_root", "Holding the Scriptorium door and redeeming Lord Marshal Vaelor.")
            ),
            questIds = emptyList(),
            dispositionNote = "Swore 14 years ago to shield Veyra until the Pale Crown falls; once fought alongside Lord Marshal Vaelor and prays to free his old commander's soul.",
            mannerism = "Keeps an Argent-oiled longsword resting upright before his breastplate."
        ),
        NpcDefinition(
            id = "npc_pell_scout",
            name = "Scout-Initiate Pell",
            title = "Watch-Shack Initiate",
            faction = "Order of Light",
            defaultLocationId = "ruins_watch_shack",
            zoneId = BiomeId.RUINS,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("pell_default", DialogueCondition.Always, "pell_root", "Signal lanterns and the phantom bell of Bell-Keeper Alden.")
            ),
            questIds = listOf("ruins_signal_lanterns"),
            dispositionNote = "Youngest Order initiate inside the Ruins perimeter; haunted by Alden's phantom bell yet refuses to abandon his signal post while Cassian holds.",
            mannerism = "Checks the shutter on his silver-oil signal lantern every few heartbeats."
        ),
        NpcDefinition(
            id = "npc_healer_wandering_2",
            name = "Wandering Healer Soren",
            title = "Ruins Beacon Cleric",
            faction = "Order of Light",
            defaultLocationId = "ruins_beacon_road",
            zoneId = BiomeId.RUINS,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("soren_default", DialogueCondition.Always, "soren_root", "Cleansing bone-curses and guiding survivors north.")
            ),
            questIds = emptyList(),
            dispositionNote = "Unflinching exorcist-cleric stationed beneath cursed air along the southern highway, purifying undead wounds with silver oil.",
            mannerism = "Holds a warded censer aloft until its pale smoke settles straight."
        ),

        // =========================================================================
        // ROAMING VALLEY CIRCUIT (7 NPCs — anchored to BiomeId.VALENFORD)
        // =========================================================================
        NpcDefinition(
            id = "traveler_caravan_merchant",
            name = "Merchant Varik",
            title = "Silkroad Caravan Master",
            faction = "Free Road Guild",
            defaultLocationId = "roaming_valley_circuit",
            zoneId = BiomeId.VALENFORD,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("varik_default", DialogueCondition.Always, "varik_root", "Caravan Exchange stock and open-road tariff woes.")
            ),
            questIds = emptyList(),
            dispositionNote = "Migrates across all 6 realms. Shrewd caravan master trading rare gems, linings, and artificer cores between Vane's checkpoints and Harbor piers.",
            mannerism = "Checks pack-strap buckles instinctively before opening his velvet sample case."
        ),
        NpcDefinition(
            id = "traveler_wandering_scholar",
            name = "Scholar Lyris",
            title = "Itinerant Rune-Scholar",
            faction = "Silverwind Collegium",
            defaultLocationId = "roaming_valley_circuit",
            zoneId = BiomeId.VALENFORD,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("lyris_default", DialogueCondition.Always, "lyris_root", "Rare blueprints, Lore Shrines, and Caldris ley-lines.")
            ),
            questIds = emptyList(),
            dispositionNote = "Migrates across all 6 realms. Former pupil of Scholar Veyra tracing Caldris's pre-Accord ley-lines across the valley's six hidden Lore Shrines.",
            mannerism = "Sketches stone rune ratios onto slate tiles with chalk-dusted cuffs."
        ),
        NpcDefinition(
            id = "traveler_pilgrim_healer",
            name = "Pilgrim Mireth",
            title = "Wayfaring Sun-Pilgrim",
            faction = "Order of Light",
            defaultLocationId = "roaming_valley_circuit",
            zoneId = BiomeId.VALENFORD,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("mireth_default", DialogueCondition.Always, "mireth_root", "Free road blessings, Accord pilgrimage, and brook rest tips.")
            ),
            questIds = emptyList(),
            dispositionNote = "Migrates across all 6 realms. Elderly pilgrim walking the old Accord shrine trail to restore exhausted wayfarers without charge.",
            mannerism = "Bows gently over a sun-carved cedar staff before offering warm broth."
        ),
        NpcDefinition(
            id = "traveler_campfire_minstrel",
            name = "Bard Corvus",
            title = "Wandering Hearth-Minstrel",
            faction = "Free Road Guild",
            defaultLocationId = "roaming_valley_circuit",
            zoneId = BiomeId.VALENFORD,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("corvus_default", DialogueCondition.Always, "corvus_root", "Hearth ballads, dusk ghost tales, and pre-fall Malakor memories.")
            ),
            questIds = emptyList(),
            dispositionNote = "Migrates across all 6 realms. Quick-smiling road minstrel collecting dusk ghost stories at shrines and sharing bittersweet tales of Malakor before the Crown.",
            mannerism = "Tunes an ashwood lute softly beside every roadside campfire."
        ),
        NpcDefinition(
            id = "traveler_bounty_hunter",
            name = "Bounty-Tracker Kael",
            title = "Iron-Writ Hunter",
            faction = "Free Road Guild",
            defaultLocationId = "roaming_valley_circuit",
            zoneId = BiomeId.VALENFORD,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("kael_default", DialogueCondition.Always, "kael_root", "Fabled quarry tracks, Tactics notes, and Arena echoes.")
            ),
            questIds = emptyList(),
            dispositionNote = "Migrates across all 6 realms. Scarred hunter tracking the Six Fabled Beasts across frontier trails no Watch patrol dares follow.",
            mannerism = "Notches a bone tally-rod cleanly after reciting recent monster sightings."
        ),
        NpcDefinition(
            id = "traveler_rival_ranger",
            name = "Pathfinder Sera",
            title = "Dawnblade Rival",
            faction = "Free Road Guild",
            defaultLocationId = "roaming_valley_circuit",
            zoneId = BiomeId.VALENFORD,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("sera_default", DialogueCondition.Always, "sera_root", "Friendly cartography rivalry, sanctum rumors, and Tidewatch notes.")
            ),
            questIds = emptyList(),
            dispositionNote = "Migrates across all 6 realms. Spirited rival cartographer racing the player to chart every secret sanctum and waystone across the valley.",
            mannerism = "Snaps a rolled brass map-case shut with a competitive grin."
        ),
        NpcDefinition(
            id = "npc_malen_riftwatcher",
            name = "Rift-Seer Malen",
            title = "Astral Surveyor",
            faction = "Silverwind Collegium",
            defaultLocationId = "roaming_valley_circuit",
            zoneId = BiomeId.VALENFORD,
            dialogueTrees = listOf(
                NpcDialogueTreeDef("malen_default", DialogueCondition.Always, "malen_root", "Sky anomalies, Starfall glass, and Rift tremors tied to the Pale Crown.")
            ),
            questIds = emptyList(),
            dispositionNote = "Migrates across all 6 realms. Eccentric astronomer tracking Starfall, Blood Moon, and Ember-Storm anomalies as signs of thinning valley wards.",
            mannerism = "Peers briefly through a cracked smoked-glass astrolabe toward the horizon."
        )
    )

    val entries: Map<String, NpcDefinition> by lazy {
        val out = LinkedHashMap<String, NpcDefinition>(canonDefinitions.size)
        for (def in canonDefinitions) {
            out[def.id] = def.copy(directoryEntry = directoryById[def.id])
        }
        Collections.unmodifiableMap(out)
    }

    fun get(id: String): NpcDefinition? = entries[id]
}
