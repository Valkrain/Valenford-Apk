package com.example.game.data

import com.example.game.model.*

/**
 * 15 Minor Ruins, Shacks, and Huts across the Six Realms (2–3 per biome):
 * - 15 dedicated World Chronicle entries logged on discovery/entry
 * - 15 readable Lore Books / Stone Tablets placed inside each site
 * - 6 Rumor Lead entries pointing to the 6 inhabited hermit/scout shacks & huts
 * - 6 short biome-specific side quests + NPC profiles + branching dialogues
 */

val MINOR_SITE_CHRONICLES: List<StoryChronicleEntry> = listOf(
    // --- Valenford (3) ---
    StoryChronicleEntry(
        id = "chronicle_minor_val_mill",
        chapter = "Field Survey I",
        title = "Silverwind Old Millhouse Ruins",
        era = "Accord Founding Era · Abandoned 38 Years",
        region = BiomeId.VALENFORD,
        excerpt = "Weathered water-wheel stones above Silverwind Brook that once ground grain for the valley's founding builders.",
        paragraphs = listOf(
            "Before Valenford raised its stone guildhalls, timber frames along the upper Silverwind bend drove an overshot millwheel feeding mason crews and road wardens alike. Spring rockslides cracked the sluice-race thirty-eight winters ago, leaving only mossy masonry and a sunken flour cellar.",
            "Carved mason marks along its lintel match the First Anvil plinth in Town Square—proof that Valenford's earliest prosperity began along these quiet banks.",
        ),
    ),
    StoryChronicleEntry(
        id = "chronicle_minor_val_shepherd",
        chapter = "Field Survey II",
        title = "Westfield Shepherd's Shack",
        era = "Living Homestead · Western Meadow",
        region = BiomeId.VALENFORD,
        excerpt = "Old Shepherd Tomas's turf-roofed stone cot watching over Valenford's outer grazing pastures.",
        paragraphs = listOf(
            "Standing well beyond the city's West Gate, this weathered timber-and-slate shepherd's hut keeps watch over Westfield's tall grasses and stray flocks. Smoke from Tomas's peat hearth serves as an informal lantern for dusk travelers.",
            "Whenever wolves venture south from Whispering Woods, Tomas rings a cracked brass bell hung by the door to warn meadow wardens along the brook.",
        ),
    ),
    StoryChronicleEntry(
        id = "chronicle_minor_val_leanto",
        chapter = "Field Survey III",
        title = "Mossbank Watchman's Lean-to",
        era = "Border Watch · Southeastern Road",
        region = BiomeId.VALENFORD,
        excerpt = "A half-forgotten road-warden shelter guarding the old cart track toward Ironcrag and Sunlit Coast.",
        paragraphs = listOf(
            "Built when trade wagons moved day and night between the southern harbor and eastern mines, this sturdy cedar lean-to sheltered patrolmen from sudden squalls. Its maintenance bench and spare lantern racks remain serviceable for passing wanderers.",
        ),
    ),
    // --- Whispering Woods (3) ---
    StoryChronicleEntry(
        id = "chronicle_minor_woods_hermit",
        chapter = "Field Survey IV",
        title = "Fernhollow Woodsman's Hut",
        era = "Ranger Outpost · Southwestern Canopy",
        region = BiomeId.WOODS,
        excerpt = "Woodsman Garret's moss-shingled cabin hidden amidst giant ferns and silver yew.",
        paragraphs = listOf(
            "Tucked beneath towering yew boughs away from the main northern highway, Fernhollow Hut smells of pine pitch and drying sage. Old Garret spent thirty seasons curing heartwood shafts for Valenford's rangers until dark sap began creeping from the northern hollows.",
        ),
    ),
    StoryChronicleEntry(
        id = "chronicle_minor_woods_shrine",
        chapter = "Field Survey V",
        title = "Sylvan Waystone Ruin",
        era = "Pre-Accord Relic · Southeastern Glade",
        region = BiomeId.WOODS,
        excerpt = "Root-wrapped flagstones surrounding an overgrown sylvan shrine guarded by thorny spirits.",
        paragraphs = listOf(
            "Long before Valenford's charters were inked, grove elders raised standing moss-stones here to anchor woodland ley-currents. Though vines have split the outer arch, the central altar still hums with brisk verdant vigor for travelers who brave its thorny warden.",
        ),
    ),
    StoryChronicleEntry(
        id = "chronicle_minor_woods_trapper",
        chapter = "Field Survey VI",
        title = "Briarbrook Trapper's Shack",
        era = "Abandoned Camp · Northwestern Thicket",
        region = BiomeId.WOODS,
        excerpt = "An empty peltry shack built by early Hollowroot fur-trappers who sealed a cellar behind stone.",
        paragraphs = listOf(
            "Rusting snare hooks and a well-oiled workbench remain inside this secluded northern shack. Scratched tally marks on the timber beam suggest the trapper bolted south when Hollowroot packs grew too bold—leaving an emergency root-cellar walled off in haste.",
        ),
    ),
    // --- Sunlit Coast (2) ---
    StoryChronicleEntry(
        id = "chronicle_minor_coast_fisher",
        chapter = "Field Survey VII",
        title = "Driftwood Fisher's Hut",
        era = "River-Mouth Stead · Northwestern Coast",
        region = BiomeId.COAST,
        excerpt = "A tarred driftwood cabin perched where fresh Silverwind currents meet tidal sandbars.",
        paragraphs = listOf(
            "Raised above spring storm tides on stout ironwood pilings, Fisherwoman Maris's hut marks the safest anchorage north of Smuggler's Cove. Hanging drying nets, a warm chowder stove, and fresh river-draw barrels welcome salt-weary travelers.",
        ),
    ),
    StoryChronicleEntry(
        id = "chronicle_minor_coast_chapel",
        chapter = "Field Survey VIII",
        title = "Sunken Sea-Chapel Ruin",
        era = "First Accord Era · Northeastern Headland",
        region = BiomeId.COAST,
        excerpt = "Salt-bleached arches housing a tide-blessed mariner shrine and a walled-up smugglers' niche.",
        paragraphs = listOf(
            "Before Cliffside Tidewatch Tower was erected, sailors lit oil bowls inside this seaside stone chapel to pray against coastal squalls. Time and surf battered down half its gable, yet the Tideward Shrine within still wards off frost and sharpens fortune.",
        ),
    ),
    // --- Ironcrag Foothills (2) ---
    StoryChronicleEntry(
        id = "chronicle_minor_ironcrag_assay",
        chapter = "Field Survey IX",
        title = "Old Assay Office Shack",
        era = "Mining Boom · Southwestern Crags",
        region = BiomeId.IRONCRAG,
        excerpt = "Retired Assayer Halvard's stone-and-timber claim house still fitted with a working assay forge.",
        paragraphs = listOf(
            "When Ironcrag's veins ran thick with copper and iron, every prospector weighed ingots across Halvard's brass scales before braving highway tolls. Even now, his forge bellows draw clean air and his field bunk shelters lone travelers from highland blizzards.",
        ),
    ),
    StoryChronicleEntry(
        id = "chronicle_minor_ironcrag_quarry",
        chapter = "Field Survey X",
        title = "Golem-Shattered Quarry Ruin",
        era = "Clan Strike Era · Northeastern Escarpment",
        region = BiomeId.IRONCRAG,
        excerpt = "A ruined dwarven quarry lodge haunted by an awakened stone warden and a sealed mithril vault.",
        paragraphs = listOf(
            "Cracked by runaway quarry automatons decades past, this high stone outpost still guards untouched mithril seams and the quarrymaster's blasted strongbox behind its eastern mortar wall.",
        ),
    ),
    // --- Ashen Caldera (2) ---
    StoryChronicleEntry(
        id = "chronicle_minor_caldera_scout",
        chapter = "Field Survey XI",
        title = "Cinder-Scout's Refuge Hut",
        era = "Frontier Watch · Southwestern Caldera",
        region = BiomeId.CALDERA,
        excerpt = "Ash-Scout Veylan's slate-shingled refuge keeping alchemy tonics and cool spring casks against volcanic heat.",
        paragraphs = listOf(
            "Constructed from heat-baked basalt timbers beneath the Caldera's western rim, this refuge marks the last safe camp before volcanic vents turn lethal. Veylan logs drake flights while keeping an alchemy bench and cool water barrel ready.",
        ),
    ),
    StoryChronicleEntry(
        id = "chronicle_minor_caldera_crucible",
        chapter = "Field Survey XII",
        title = "Sunken Dwarven Crucible Ruin",
        era = "The Ember Years · Southeastern Ridge",
        region = BiomeId.CALDERA,
        excerpt = "An ancient volcanic smith-shrine housing a dormant crucible anvil and a sealed cinder coffer.",
        paragraphs = listOf(
            "Forged around a natural thermal chimney before the Sundering, this basalt ruin preserves both a fiery Crucible Shrine and an ancestral anvil strong enough to shape Caldera metals far from Valenford.",
        ),
    ),
    // --- Haunted Ruins (3) ---
    StoryChronicleEntry(
        id = "chronicle_minor_ruins_watch",
        chapter = "Field Survey XIII",
        title = "Warden's Overrun Watch-Shack",
        era = "Fall of the Citadel · Northwestern Ruins",
        region = BiomeId.RUINS,
        excerpt = "A scarred timber watch-post along the northern ruins verge held by Scout-Initiate Pell.",
        paragraphs = listOf(
            "Once a checkpoint for couriers entering the southern ward-keep, this battered shack was hastily fortified with iron braces when Malakor's undead spilled across the outer courtyard. Pell keeps a maintenance bench and water cask hidden inside.",
        ),
    ),
    StoryChronicleEntry(
        id = "chronicle_minor_ruins_chapel",
        chapter = "Field Survey XIV",
        title = "Bell-Keeper's Shattered Chapel",
        era = "Pre-Fall Order · Southeastern Ruins",
        region = BiomeId.RUINS,
        excerpt = "A moss-choked stone belfry guarded by a wailing Bell-Tower Wraith and housing a Sanctified Shrine.",
        paragraphs = listOf(
            "The bronze bell that once rang dusk prayers over the southern garrison now lies silent beneath fallen masonry. Yet the Sanctified Shrine beside its cracked reliquary wall still answers travelers bold enough to banish the lingering wraith.",
        ),
    ),
    StoryChronicleEntry(
        id = "chronicle_minor_ruins_study",
        chapter = "Field Survey XV",
        title = "Shattered Arcanist's Study",
        era = "Pre-Fall Circle · Northeastern Ruins",
        region = BiomeId.RUINS,
        excerpt = "An abandoned stone tower annex once belonging to Malakor's apprentice researchers.",
        paragraphs = listOf(
            "Singed scrolls and cracked alembics litter this quiet northeastern stone study. Before Malakor sealed the Catacombs, his apprentices walled up dangerous crystal foci and reagents behind a fractured bookshelf alcove.",
        ),
    ),
)

val MINOR_SITE_LORE_BOOKS: Map<String, LoreBookEntry> = mapOf(
    "book_minor_val_mill" to LoreBookEntry(
        id = "book_minor_val_mill",
        title = "Silverwind Miller's Grain Tally",
        subtitle = "Stone Millhouse Lectern · Year 80",
        author = "Miller Hobb",
        location = "Silverwind Old Millhouse Ruins",
        unlocksChronicleId = "chronicle_minor_val_mill",
        insightSkill = SkillId.CARTOGRAPHY,
        pages = listOf(
            "Harvest Ledger, Year 80: Ground forty sacks of Westfield wheat for Torin's masons raising the North Gate arches. Waterwheel axle reinforced with ironcrag pins.",
            "Margin Note in Charcoal: 'Flooding cracked the lower sluice-wall. Sealed the spare coin-chest inside the dry stone cellar—any strong blow to the loose west mortar will clear the stones.'",
        ),
    ),
    "book_minor_val_shepherd" to LoreBookEntry(
        id = "book_minor_val_shepherd",
        title = "Westfield Pasture & Flock Log",
        subtitle = "Tallow-Stained Shepherd's Notebook",
        author = "Old Shepherd Tomas",
        location = "Westfield Shepherd's Shack",
        unlocksChronicleId = "chronicle_minor_val_shepherd",
        unlocksRumorId = "rumor_minor_val_shepherd",
        insightSkill = SkillId.SURVIVAL,
        pages = listOf(
            "Keep a kettle of broth hot and a dry wool cot ready for stray travelers caught west of the gate when fog rolls off Silverwind Brook.",
            "Pasture Warning: Bold red foxes and stray northern wolves circle the western fence near dusk—carry a torch or tame a hound if herding after sunset.",
        ),
    ),
    "book_minor_val_leanto" to LoreBookEntry(
        id = "book_minor_val_leanto",
        title = "Mossbank Road-Warden's Roster",
        subtitle = "Cedar Shelf Logbook",
        author = "Warden Hal",
        location = "Mossbank Watchman's Lean-to",
        unlocksChronicleId = "chronicle_minor_val_leanto",
        insightSkill = SkillId.TACTICS,
        pages = listOf(
            "Southeastern Milestone Check: Cart ruts hold firm toward Sunlit Harbor; ironstone wagons heading east from the Crossroads keep lanterns lit past dusk.",
            "Maintenance Rule: Leave spare timber straps on the bench and dry kindling by the bunk for the next relief patrol.",
            "Watch Roster Addendum: Quartermaster Vane served honorably under Warden Hal along the eastern road before tariff disputes fractured the highland detachments.",
        ),
    ),
    "book_minor_woods_hermit" to LoreBookEntry(
        id = "book_minor_woods_hermit",
        title = "Garret's Yew-Seasoning Notes",
        subtitle = "Resin-Scented Cabin Shelf",
        author = "Old Woodsman Garret",
        location = "Fernhollow Woodsman's Hut",
        unlocksChronicleId = "chronicle_minor_woods_hermit",
        unlocksRumorId = "rumor_minor_woods_hermit",
        insightSkill = SkillId.LUMBERJACKING,
        pages = listOf(
            "True bow-yew grows deep where canopy shadow stays damp. Let crimson heartwood dry beside low hearth smoke for seven nights before shaving bow staves.",
            "Lately dark sap oozes out of north-facing roots—carving ward-pegs from clean yew keeps stray crawlers away from the cabin sill.",
        ),
    ),
    "book_minor_woods_shrine" to LoreBookEntry(
        id = "book_minor_woods_shrine",
        title = "Stele of the Green Waystone",
        subtitle = "Moss-Carved Stone Lectern",
        author = "Elder Grove Wardens",
        location = "Sylvan Waystone Ruin",
        unlocksChronicleId = "chronicle_minor_woods_shrine",
        insightSkill = SkillId.SURVIVAL,
        pages = listOf(
            "Carved in flowing pre-Accord script: 'Whoever kneels before the Moss Shrine in peace carries the forest's swiftness in heel and keen eyes for wild Moonleaf.'",
            "Blight-Scratched Postscript: Thorned spirits cluster around old waystone shrines whenever foul aether rises from the south.",
        ),
    ),
    "book_minor_woods_trapper" to LoreBookEntry(
        id = "book_minor_woods_trapper",
        title = "Briarbrook Trapper's Tally",
        subtitle = "Scratched Peltry Journal",
        author = "Trapper Fennick",
        location = "Briarbrook Trapper's Shack",
        unlocksChronicleId = "chronicle_minor_woods_trapper",
        insightSkill = SkillId.CARTOGRAPHY,
        pages = listOf(
            "Autumn Catch: Twelve silver fox pelts, two wild boar tusks, and a strange rusted key fished out of Briarbrook.",
            "Final Entry: 'Wolves howled right outside the shutters three nights straight. Walled up my lockbox behind the cracked back stone and packed south for Valenford.'",
        ),
    ),
    "book_minor_coast_fisher" to LoreBookEntry(
        id = "book_minor_coast_fisher",
        title = "Maris's Tide-Net Almanac",
        subtitle = "Salt-Crusted Shack Shelf",
        author = "Fisherwoman Maris",
        location = "Driftwood Fisher's Hut",
        unlocksChronicleId = "chronicle_minor_coast_fisher",
        unlocksRumorId = "rumor_minor_coast_fisher",
        insightSkill = SkillId.FISHING,
        pages = listOf(
            "Where Silverwind's fresh mouth pushes silt into the warm bay, trout and snapper mingle on the turning tide.",
            "Watch for hard-shelled Coral Sandcrabs scavenging torn nets along the northwest shoal—clear 'em out before hauling baskets at dusk.",
        ),
    ),
    "book_minor_coast_chapel" to LoreBookEntry(
        id = "book_minor_coast_chapel",
        title = "Hymnal of the Tideward Arch",
        subtitle = "Barnacled Stone Lectern",
        author = "First Harbor Wardens",
        location = "Sunken Sea-Chapel Ruin",
        unlocksChronicleId = "chronicle_minor_coast_chapel",
        insightSkill = SkillId.CARTOGRAPHY,
        pages = listOf(
            "Prayer etched on salt-granite: 'Touch the Tideward Shrine before squalls break—calm seas to the keel, sharp sight for sunken coin.'",
            "Smuggler's Note Scratched Below: 'Pried open a loose slab on the inner arch wall—dry enough to stow prize crates until the cutter returns.'",
        ),
    ),
    "book_minor_ironcrag_assay" to LoreBookEntry(
        id = "book_minor_ironcrag_assay",
        title = "Halvard's Crag Assay Ledger",
        subtitle = "Soot-Blackened Scale Book",
        author = "Retired Assayer Halvard",
        location = "Old Assay Office Shack",
        unlocksChronicleId = "chronicle_minor_ironcrag_assay",
        unlocksRumorId = "rumor_minor_ironcrag_assay",
        insightSkill = SkillId.MINING,
        pages = listOf(
            "Ironcrag Southwestern Seam: High-grade hematite iron veins run deep near the western crags; mithril traces flicker north whenever basalt shifts.",
            "Assay Rule: Never smelt ungraded ore cold—use the shack anvil to test temper before hauling ingots across Vane's toll roads.",
        ),
    ),
    "book_minor_ironcrag_quarry" to LoreBookEntry(
        id = "book_minor_ironcrag_quarry",
        title = "Quarrymaster's Lockdown Order",
        subtitle = "Chiseled Slate Tablet",
        author = "Quarrymaster Thrain",
        location = "Golem-Shattered Quarry Ruin",
        unlocksChronicleId = "chronicle_minor_ironcrag_quarry",
        insightSkill = SkillId.BLACKSMITHING,
        pages = listOf(
            "Emergency Seal: 'Runed stone warden went rogue after miners struck the upper mithril pocket. Barricaded the eastern alcove behind fractured shale.'",
            "Note for Salvagers: Heavy warhammers or charged power strikes shatter cracked quarry stonework clean open.",
        ),
    ),
    "book_minor_caldera_scout" to LoreBookEntry(
        id = "book_minor_caldera_scout",
        title = "Veylan's Caldera Watch-Log",
        subtitle = "Ashen Leather Field Diary",
        author = "Ash-Scout Veylan",
        location = "Cinder-Scout's Refuge Hut",
        unlocksChronicleId = "chronicle_minor_caldera_scout",
        unlocksRumorId = "rumor_minor_caldera_scout",
        insightSkill = SkillId.ALCHEMY,
        pages = listOf(
            "Salamander & Wyvern Count: Three ember salamanders nesting along the western lava crust; keep Fire-Ward draughts brewed at all times.",
            "Refuge Standing Order: Any traveler reaching this hut may draw cool cask water, rest on the basalt bunk, and brew wards over my alchemical burner.",
        ),
    ),
    "book_minor_caldera_crucible" to LoreBookEntry(
        id = "book_minor_caldera_crucible",
        title = "Tablet of the Crucible Vow",
        subtitle = "Heat-Glazed Basalt Pedestal",
        author = "Dwarven Crucible Smiths",
        location = "Sunken Dwarven Crucible Ruin",
        unlocksChronicleId = "chronicle_minor_caldera_crucible",
        insightSkill = SkillId.BLACKSMITHING,
        pages = listOf(
            "Inscribed in molten gold wire: 'Lay thy hand upon the Crucible Flame Shrine to bear volcanic heat unburned and strike with furnace strength.'",
            "Lower Rune: 'Behind cracked cinder-brick rests our smith-guild reserve chest—guarded for dwarven heirs of Ironcrag and Valenford.'",
        ),
    ),
    "book_minor_ruins_watch" to LoreBookEntry(
        id = "book_minor_ruins_watch",
        title = "Outer Watch-Shack Field Orders",
        subtitle = "Blood-Stained Dispatch Clip",
        author = "Scout-Initiate Pell",
        location = "Warden's Overrun Watch-Shack",
        unlocksChronicleId = "chronicle_minor_ruins_watch",
        unlocksRumorId = "rumor_minor_ruins_watch",
        insightSkill = SkillId.PARRYING,
        pages = listOf(
            "Watch Log: 'Kept the shutter bolted while Risen Knights marched past the northern spring. Coat every arrow and sword in silver oil before stepping into the courtyards.'",
            "Signal Protocol: Lighting signal fires in the southeast belfry fails when the Bell-Tower Wraith prowls nearby—only steel and silver will quiet it.",
        ),
    ),
    "book_minor_ruins_chapel" to LoreBookEntry(
        id = "book_minor_ruins_chapel",
        title = "Bell-Keeper's Last Litany",
        subtitle = "Cracked Marble Lectern",
        author = "Bell-Keeper Alden",
        location = "Bell-Keeper's Shattered Chapel",
        unlocksChronicleId = "chronicle_minor_ruins_chapel",
        insightSkill = SkillId.MAGERY,
        pages = listOf(
            "Before the Pale Crown's darkness silenced our chimes, every toll of the Sanctuary Bell blessed travelers with arcane clarity and sharp resolve.",
            "Final Line: 'Should our Sanctified Shrine endure, kneel in peace—and shatter the cracked reliquary stone beside the altar for the Order's last warded treasure.'",
        ),
    ),
    "book_minor_ruins_study" to LoreBookEntry(
        id = "book_minor_ruins_study",
        title = "Apprentice's Warning on the Crown",
        subtitle = "Scorched Arcanist Folio",
        author = "Apprentice Veren",
        location = "Shattered Arcanist's Study",
        unlocksChronicleId = "chronicle_minor_ruins_study",
        insightSkill = SkillId.MAGERY,
        pages = listOf(
            "Night 12: 'Master Malakor no longer sleeps. He carries the star-obsidian band into the eastern catacombs and whispers to empty armor.'",
            "Final Marginalia: 'Veyra barred the Scriptorium southwest. I walled our reserve reagents behind the eastern masonry before fleeing—may someone wiser unseal them.'",
        ),
    ),
)

val MINOR_SITE_RUMORS: List<RumorEntry> = listOf(
    RumorEntry(
        id = "rumor_minor_val_shepherd",
        title = "Tomas's Shepherd Shack West of Valenford",
        category = RumorCategory.QUEST_LEAD,
        region = BiomeId.VALENFORD,
        questId = "westfield_wolf_scare",
        sourceHint = "Ask Herald Rowan, Innkeeper Bramwell, or Watchman Merrick",
        text = "Old Shepherd Tomas tends a stone-and-turf shack (64, 218) out in Westfield's western pastures. He's offering coin and farm provisions for help driving foxes and prowling wolves off his flock.",
    ),
    RumorEntry(
        id = "rumor_minor_woods_hermit",
        title = "Fernhollow Woodsman's Cabin",
        category = RumorCategory.QUEST_LEAD,
        region = BiomeId.WOODS,
        questId = "fernhollow_yew_wards",
        sourceHint = "Ask Trapper Yara or Captain Lyra",
        text = "Deep beneath the southwestern canopy of Whispering Woods (76, 274), Old Woodsman Garret maintains Fernhollow Hut—a quiet place to craft, warm up by the hearth, and trade fresh Yew Heartwood.",
    ),
    RumorEntry(
        id = "rumor_minor_coast_fisher",
        title = "Driftwood Hut by Silverwind Mouth",
        category = RumorCategory.QUEST_LEAD,
        region = BiomeId.COAST,
        questId = "driftwood_tide_nets",
        sourceHint = "Ask Mariner Corin or Old Barnaby",
        text = "Follow the northwestern Sunlit Coast river mouth to Driftwood Fisher's Hut (78, 120). Fisherwoman Maris rewards anglers and adventurers who clear aggressive Coral Sandcrabs tearing her tide nets.",
    ),
    RumorEntry(
        id = "rumor_minor_ironcrag_assay",
        title = "Halvard's Old Assay Office",
        category = RumorCategory.QUEST_LEAD,
        region = BiomeId.IRONCRAG,
        questId = "assay_ore_samples",
        sourceHint = "Ask Prospector Durn or Master Torin",
        text = "Out on Ironcrag Foothills' southwestern crags (78, 242), Retired Assayer Halvard still keeps a dry bunk and working assay forge—and pays well for fresh Iron Ore samples.",
    ),
    RumorEntry(
        id = "rumor_minor_caldera_scout",
        title = "Cinder-Scout's Refuge Below the Rim",
        category = RumorCategory.QUEST_LEAD,
        region = BiomeId.CALDERA,
        questId = "caldera_salamander_watch",
        sourceHint = "Ask Hermit Smith Borin or Order Healer Lyssa",
        text = "Southwest of Borin's anvil (86, 236), Ash-Scout Veylan holds Cinder-Scout's Refuge Hut with cool water casks, an alchemy table, and a bounty on Ember Salamanders.",
    ),
    RumorEntry(
        id = "rumor_minor_ruins_watch",
        title = "Scout Pell's Overrun Watch-Shack",
        category = RumorCategory.QUEST_LEAD,
        region = BiomeId.RUINS,
        questId = "ruins_signal_lanterns",
        sourceHint = "Ask Relic Peddler Vesper or Scholar Veyra",
        text = "Near the northwestern corner of Haunted Ruins (78, 86), Scout-Initiate Pell still holds an overrun watch-shack—desperate for someone to thin nearby undead and collect Spectral Ectoplasm.",
    ),
)

val MINOR_SITE_QUESTS: List<QuestProgress> = listOf(
    QuestProgress(
        id = "westfield_wolf_scare",
        title = "Wolves at Westfield Fold",
        giver = "Old Shepherd Tomas",
        stage = 0,
        category = QuestCategory.SIDE_QUEST,
        region = BiomeId.VALENFORD,
        summary = "Bold foxes and wolves straying from the northern ridge keep circling Old Shepherd Tomas's pasture shack.",
        objectives = mapOf(
            0 to "Visit Old Shepherd Tomas inside Westfield Shepherd's Shack in western Valenford (64, 218).",
            1 to "Drive off 3 Meadow Foxes, Wolves, or Boars across Valenford's outer pastures, then return to Tomas.",
            99 to "Westfield's grazing pastures are safe for Old Tomas's flock.",
        ),
        subGoal = 3,
    ),
    QuestProgress(
        id = "fernhollow_yew_wards",
        title = "Yew Stakes for Fernhollow",
        giver = "Old Woodsman Garret",
        stage = 0,
        category = QuestCategory.SIDE_QUEST,
        region = BiomeId.WOODS,
        summary = "Old Woodsman Garret needs seasoned Yew Heartwood to carve boundary wards around Fernhollow Hut.",
        objectives = mapOf(
            0 to "Seek out Old Woodsman Garret at Fernhollow Woodsman's Hut in SW Whispering Woods (76, 274).",
            1 to "Chop or gather 3x Yew Heartwood from Whispering Woods yew trees and deliver it to Garret.",
            99 to "Garret raised fresh yew-ward stakes around Fernhollow Hut.",
        ),
    ),
    QuestProgress(
        id = "driftwood_tide_nets",
        title = "Crabs in the Tide Nets",
        giver = "Fisherwoman Maris",
        stage = 0,
        category = QuestCategory.SIDE_QUEST,
        region = BiomeId.COAST,
        summary = "Snapping Coral Sandcrabs have been shredding Fisherwoman Maris's nets near the Silverwind river mouth.",
        objectives = mapOf(
            0 to "Visit Fisherwoman Maris inside Driftwood Fisher's Hut in NW Sunlit Coast (78, 120).",
            1 to "Defeat 3 Coral Sandcrabs or Reef Drakes along the coast, then return to Maris.",
            99 to "Maris's tide nets hang whole once more beside Silverwind mouth.",
        ),
        subGoal = 3,
    ),
    QuestProgress(
        id = "assay_ore_samples",
        title = "Highland Assay Weights",
        giver = "Retired Assayer Halvard",
        stage = 0,
        category = QuestCategory.SIDE_QUEST,
        region = BiomeId.IRONCRAG,
        summary = "Retired Assayer Halvard wants fresh Iron Ore samples weighed and tested at his southwestern crag office.",
        objectives = mapOf(
            0 to "Speak with Retired Assayer Halvard in the Old Assay Office Shack in SW Ironcrag (78, 242).",
            1 to "Mine or gather 3x Iron Ore across Ironcrag Foothills and deliver them to Halvard.",
            99 to "Halvard logged your Ironcrag vein samples and shared tempered guild steel.",
        ),
    ),
    QuestProgress(
        id = "caldera_salamander_watch",
        title = "Salamanders by the Rim",
        giver = "Ash-Scout Veylan",
        stage = 0,
        category = QuestCategory.SIDE_QUEST,
        region = BiomeId.CALDERA,
        summary = "Aggressive Ember Salamanders and Drakes are encroaching on the southwestern trail to Cinder-Scout's Refuge.",
        objectives = mapOf(
            0 to "Speak with Ash-Scout Veylan inside Cinder-Scout's Refuge Hut in SW Ashen Caldera (86, 236).",
            1 to "Slay 3 Ember Salamanders or Ash Wyverns in Ashen Caldera, then report to Veylan.",
            99 to "The southwestern Caldera approach is clear for travelers and couriers.",
        ),
        subGoal = 3,
    ),
    QuestProgress(
        id = "ruins_signal_lanterns",
        title = "Lanterns for the North Watch",
        giver = "Scout-Initiate Pell",
        stage = 0,
        category = QuestCategory.SIDE_QUEST,
        region = BiomeId.RUINS,
        summary = "Scout-Initiate Pell needs nearby undead thinned and Spectral Ectoplasm gathered to re-ignite silver ward-lamps.",
        objectives = mapOf(
            0 to "Speak with Scout-Initiate Pell inside Warden's Overrun Watch-Shack in NW Haunted Ruins (78, 86).",
            1 to "Defeat 3 Undead Skeletons or Wraiths in the Haunted Ruins and gather 2x Spectral Ectoplasm for Pell.",
            99 to "Silver ward-lanterns burn brightly again at Pell's northwestern watch-shack.",
        ),
        subGoal = 3,
    ),
)

val MINOR_SITE_QUEST_HINTS: Map<String, QuestLocationHint> = mapOf(
    "westfield_wolf_scare" to QuestLocationHint(
        patronLocation = "Westfield Shepherd's Shack — W Valenford (64, 218)",
        destinationHint = "Hunt 3 Meadow Foxes, Wolves, or Boars patrolling Westfield pastures just outside Tomas's door.",
        relatedRumors = listOf("rumor_minor_val_shepherd"),
    ),
    "fernhollow_yew_wards" to QuestLocationHint(
        patronLocation = "Fernhollow Woodsman's Hut — SW Whispering Woods (76, 274)",
        destinationHint = "Harvest 3x Yew Heartwood from tall emerald Yew Trees across Whispering Woods.",
        relatedRumors = listOf("rumor_minor_woods_hermit"),
    ),
    "driftwood_tide_nets" to QuestLocationHint(
        patronLocation = "Driftwood Fisher's Hut — NW Sunlit Coast (78, 120)",
        destinationHint = "Clear 3 Coral Sandcrabs or Reef Drakes scavenging the western & southern beaches.",
        relatedRumors = listOf("rumor_minor_coast_fisher"),
    ),
    "assay_ore_samples" to QuestLocationHint(
        patronLocation = "Old Assay Office Shack — SW Ironcrag Foothills (78, 242)",
        destinationHint = "Mine 3x Iron Ore from gray-banded Iron Veins along the crag paths.",
        relatedRumors = listOf("rumor_minor_ironcrag_assay"),
    ),
    "caldera_salamander_watch" to QuestLocationHint(
        patronLocation = "Cinder-Scout's Refuge Hut — SW Ashen Caldera (86, 236)",
        destinationHint = "Drive back 3 Ember Salamanders or Ash Wyverns hunting along Caldera's volcanic ridges.",
        relatedRumors = listOf("rumor_minor_caldera_scout"),
    ),
    "ruins_signal_lanterns" to QuestLocationHint(
        patronLocation = "Warden's Overrun Watch-Shack — NW Haunted Ruins (78, 86)",
        destinationHint = "Defeat 3 Risen Skeletons or the Bell-Tower Wraith and carry 2x Spectral Ectoplasm back to Pell.",
        relatedRumors = listOf("rumor_minor_ruins_watch"),
    ),
)

fun getMinorSiteQuestWaypoint(q: QuestProgress): CustomWaypoint? = when (q.id) {
    "westfield_wolf_scare" -> CustomWaypoint(BiomeId.VALENFORD, 64.0, 218.0, "Westfield Shepherd's Shack")
    "fernhollow_yew_wards" -> CustomWaypoint(BiomeId.WOODS, 76.0, 274.0, "Fernhollow Woodsman's Hut")
    "driftwood_tide_nets" -> CustomWaypoint(BiomeId.COAST, 78.0, 120.0, "Driftwood Fisher's Hut")
    "assay_ore_samples" -> CustomWaypoint(BiomeId.IRONCRAG, 78.0, 242.0, "Old Assay Office Shack")
    "caldera_salamander_watch" -> CustomWaypoint(BiomeId.CALDERA, 86.0, 236.0, "Cinder-Scout's Refuge Hut")
    "ruins_signal_lanterns" -> CustomWaypoint(BiomeId.RUINS, 78.0, 86.0, "Warden's Overrun Watch-Shack")
    else -> null
}

val MINOR_SITE_NPC_PROFILES: Map<String, NpcProfile> = mapOf(
    "npc_tomas_shepherd" to NpcProfile(
        id = "npc_tomas_shepherd",
        title = "Westfield Shepherd",
        faction = "Valenford Civic Council",
        dispositionNote = "Gentle old shepherd who knows every pasture trail west of Valenford.",
        mannerism = "Leans on an ash crook while warming spiced cider beside his small stove.",
        gender = CharacterGender.MALE,
        hairStyle = HairStyle.SHORT,
        facialHair = FacialHairStyle.FULL_BEARD,
        chestArchetype = ItemArchetype.TUNIC,
        chestMaterial = MaterialId.LEATHER,
        chestTrim = TrimStyle.BRASS,
        cloakColor = "#78716c",
        ambientBarks = NpcAmbientBarks(
            day = listOf("Rest on my spare cot anytime, traveler—just keep an eye out for wolves."),
            night = listOf("Latch the gate well after dusk; foxes and wolves sniff around the fold."),
        ),
    ),
    "npc_garret_woodsman" to NpcProfile(
        id = "npc_garret_woodsman",
        title = "Fernhollow Woodsman",
        faction = "Silverwind Rangers",
        dispositionNote = "Quiet woodsman who knows every old-growth yew stand in Whispering Woods.",
        mannerism = "Shaves curling ribbons off a crimson yew stave with a drawknife.",
        gender = CharacterGender.MALE,
        hairStyle = HairStyle.SWEPT,
        facialHair = FacialHairStyle.SHORT_BEARD,
        chestArchetype = ItemArchetype.JERKIN,
        chestMaterial = MaterialId.LEATHER,
        chestTrim = TrimStyle.NONE,
        cloakColor = "#14532d",
        weaponArchetype = ItemArchetype.BATTLEAXE,
        weaponMaterial = MaterialId.IRON,
        ambientBarks = NpcAmbientBarks(
            day = listOf("Need a dry bunk or bench under the canopy? Step right inside Fernhollow."),
            night = listOf("Darkness comes quick under tall yews—warm your boots by my hearth."),
        ),
    ),
    "npc_maris_fisher" to NpcProfile(
        id = "npc_maris_fisher",
        title = "Tide-Mouth Fisherwoman",
        faction = "Sunlit Mariners Guild",
        dispositionNote = "Salt-weathered netmender living where Silverwind Brook meets the surf.",
        mannerism = "Knots braided hemp twine while humming a coastal shanty.",
        gender = CharacterGender.FEMALE,
        hairStyle = HairStyle.BRAID,
        facialHair = FacialHairStyle.NONE,
        chestArchetype = ItemArchetype.TUNIC,
        chestMaterial = MaterialId.LEATHER,
        chestTrim = TrimStyle.AZURE,
        cloakColor = "#0284c7",
        ambientBarks = NpcAmbientBarks(
            day = listOf("Fresh river water in the cask and hot stove heat if the bay breeze chills you."),
            night = listOf("Keep clear of snapping crabs near the sandbar once tides turn."),
        ),
    ),
    "npc_halvard_assayer" to NpcProfile(
        id = "npc_halvard_assayer",
        title = "Retired Guild Assayer",
        faction = "Ironcrag Miners",
        dispositionNote = "Sharp-eyed old mineralogist who still tests ore purity for highland diggers.",
        mannerism = "Taps an iron nugget with a small brass assay hammer.",
        gender = CharacterGender.MALE,
        hairStyle = HairStyle.TONSURE,
        facialHair = FacialHairStyle.BRAIDED_BEARD,
        chestArchetype = ItemArchetype.HAUBERK,
        chestMaterial = MaterialId.IRON,
        chestTrim = TrimStyle.BRASS,
        cloakColor = "#44403c",
        ambientBarks = NpcAmbientBarks(
            day = listOf("My assay forge's open to anyone hauling ore down from the ridges."),
            night = listOf("Don't sleep out in a crag blizzard when there's a bunk inside my office."),
        ),
    ),
    "npc_veylan_scout" to NpcProfile(
        id = "npc_veylan_scout",
        title = "Ashen Rim Scout",
        faction = "Silverwind Rangers",
        dispositionNote = "Heat-hardened frontier scout charting volcanic vents and salamander nests.",
        mannerism = "Wraps a damp cloth over the neck while tending bubbling fire-ward vials.",
        gender = CharacterGender.MALE,
        hairStyle = HairStyle.PONYTAIL,
        facialHair = FacialHairStyle.STUBBLE,
        chestArchetype = ItemArchetype.JERKIN,
        chestMaterial = MaterialId.STEEL,
        chestTrim = TrimStyle.CRIMSON,
        cloakColor = "#9a3412",
        weaponArchetype = ItemArchetype.BOW,
        weaponMaterial = MaterialId.YEW,
        ambientBarks = NpcAmbientBarks(
            day = listOf("Fill your waterskin from the cool cask and brew Fire-Ward before climbing deeper."),
            night = listOf("Ash winds cool slightly at night, though drakes hunt closer to the trails."),
        ),
    ),
    "npc_pell_scout" to NpcProfile(
        id = "npc_pell_scout",
        title = "Watch-Shack Initiate",
        faction = "Order of Light",
        dispositionNote = "Young determined scout refusing to yield the northwestern Ruins watch-post.",
        mannerism = "Polishes silver arrowheads beside a shielded tallow lantern.",
        gender = CharacterGender.FEMALE,
        hairStyle = HairStyle.SHORT,
        facialHair = FacialHairStyle.NONE,
        chestArchetype = ItemArchetype.HAUBERK,
        chestMaterial = MaterialId.STEEL,
        chestTrim = TrimStyle.GOLD,
        cloakColor = "#312e81",
        weaponArchetype = ItemArchetype.SPEAR,
        weaponMaterial = MaterialId.STEEL,
        ambientBarks = NpcAmbientBarks(
            day = listOf("Rest on the cot if the Risen Knights press hard—these iron shutters hold."),
            night = listOf("Keep silver oil ready; wraiths drift closer when moonlight hits the ruins."),
        ),
    ),
)

val MINOR_SITE_NPC_DIRECTORY: List<NpcDirectoryEntry> = listOf(
    NpcDirectoryEntry(
        id = "npc_tomas_shepherd", name = "Old Shepherd Tomas", role = "Hermit Shepherd", zoneId = BiomeId.VALENFORD,
        location = "Westfield Shepherd's Shack (W Valenford)",
        services = listOf("Field Bunk", "Cooking Hearth", "Minor Errand"),
        questTitle = "Wolves at Westfield Fold",
        notes = "Watches Valenford's outer pastures; rewards help thinning foxes and wolves.",
    ),
    NpcDirectoryEntry(
        id = "npc_garret_woodsman", name = "Old Woodsman Garret", role = "Hermit Woodsman", zoneId = BiomeId.WOODS,
        location = "Fernhollow Woodsman's Hut (SW Woods)",
        services = listOf("Workshop Bench", "Cooking Hearth", "Minor Errand"),
        questTitle = "Yew Stakes for Fernhollow",
        notes = "Secluded bow-wood carver offering shelter and rewards for seasoned Yew Heartwood.",
    ),
    NpcDirectoryEntry(
        id = "npc_maris_fisher", name = "Fisherwoman Maris", role = "River-Mouth Angler", zoneId = BiomeId.COAST,
        location = "Driftwood Fisher's Hut (NW Coast)",
        services = listOf("Cooking Hearth", "Water Cask", "Minor Errand"),
        questTitle = "Crabs in the Tide Nets",
        notes = "Keeps nets along Silverwind mouth and rewards clearing Coral Sandcrabs.",
    ),
    NpcDirectoryEntry(
        id = "npc_halvard_assayer", name = "Retired Assayer Halvard", role = "Guild Assayer", zoneId = BiomeId.IRONCRAG,
        location = "Old Assay Office Shack (SW Ironcrag)",
        services = listOf("Assay Anvil", "Workshop Bench", "Minor Errand"),
        questTitle = "Highland Assay Weights",
        notes = "Maintains an active field forge in southwestern Ironcrag and buys Iron Ore samples.",
    ),
    NpcDirectoryEntry(
        id = "npc_veylan_scout", name = "Ash-Scout Veylan", role = "Rim Scout", zoneId = BiomeId.CALDERA,
        location = "Cinder-Scout's Refuge Hut (SW Caldera)",
        services = listOf("Alchemy Table", "Water Cask", "Minor Errand"),
        questTitle = "Salamanders by the Rim",
        notes = "Tracks volcanic salamanders and keeps cool water and alchemical stations ready.",
    ),
    NpcDirectoryEntry(
        id = "npc_pell_scout", name = "Scout-Initiate Pell", role = "Watch-Shack Scout", zoneId = BiomeId.RUINS,
        location = "Warden's Overrun Watch-Shack (NW Ruins)",
        services = listOf("Workshop Bench", "Field Bunk", "Minor Errand"),
        questTitle = "Lanterns for the North Watch",
        notes = "Holds the NW ruins watch-post and seeks Spectral Ectoplasm to keep silver lanterns burning.",
    ),
)

fun buildMinorSiteNpcDialogueTree(
    npcId: String,
    quests: List<QuestProgress>,
    ctx: DialogueContext,
): Map<String, DialogueNode>? {
    val charName = ctx.appearance?.name?.ifBlank { "Traveler" } ?: "Traveler"
    val qMap = quests.associateBy { it.id }

    return when (npcId) {
        "npc_tomas_shepherd" -> {
            val q = qMap["westfield_wolf_scare"]
            val prog = q?.subProgress ?: 0
            val choices = mutableListOf<DialogueChoice>()
            when (q?.stage ?: 0) {
                0 -> choices += DialogueChoice("[Errand] \"Need a hand keeping beasts off your pasture?\"", nextNodeId = "q_offer")
                1 -> {
                    if (prog >= 3) {
                        choices += DialogueChoice(
                            label = "[Errand] \"I drove off the prowlers ($prog/3) around Westfield.\"",
                            nextNodeId = "q_done",
                            effect = DialogueEffect(
                                questId = "westfield_wolf_scare",
                                setQuestStage = 99,
                                completeQuest = true,
                                giveGold = 110,
                                giveFame = 20,
                                giveReputation = 10,
                                giveItem = ItemQuantity("taming_treat", 3),
                                giveSkillXp = SkillId.SURVIVAL to 2.2,
                            ),
                        )
                    } else {
                        choices += DialogueChoice("[Errand] Prowlers driven off: $prog/3", nextNodeId = "q_prog")
                    }
                }
            }
            choices += DialogueChoice("Did your grandfather speak of the old mint-bridge?", nextNodeId = "tomas_aldric_story", effect = DialogueEffect(unlockChronicleId = "chronicle_sunken_mint"))
            choices += DialogueChoice("May I use your hearth, water cask, and spare cot?", nextNodeId = "shack_tour")
            choices += DialogueChoice("Watch your flock, Tomas.")
            mapOf(
                "root" to DialogueNode(
                    id = "root",
                    speaker = "Old Shepherd Tomas",
                    text = "Step out of the breeze, $charName. Not many folk hike this far west past the gatehouse, so my little shack stays open to weary wanderers.",
                    choices = choices,
                ),
                "q_offer" to DialogueNode(
                    id = "q_offer",
                    speaker = "Old Shepherd Tomas",
                    text = "Bless you! Bold foxes, boars, and stray wolves keep prowling around the western pasture fences. Drive off 3 of them out here in Valenford's outer meadows and I'll pay you 110 gold plus Savory Beast Treats!",
                    choices = listOf(
                        DialogueChoice("Accept \"Wolves at Westfield Fold\"", nextNodeId = "root", effect = DialogueEffect(questId = "westfield_wolf_scare", setQuestStage = 1)),
                        DialogueChoice("Maybe later, Tomas.", nextNodeId = "root"),
                    ),
                ),
                "q_prog" to DialogueNode(
                    id = "q_prog",
                    speaker = "Old Shepherd Tomas",
                    text = "Drive off ${3 - prog} more Meadow Foxes, Wolves, or Boars across Westfield's outer meadows, then step back in for your reward.",
                    choices = listOf(DialogueChoice("Back.", nextNodeId = "root")),
                ),
                "q_done" to DialogueNode(
                    id = "q_done",
                    speaker = "Old Shepherd Tomas",
                    text = "Quiet pasture at last—my ewes can graze without bolted pens! Take these 110 coins and three Beast Treats, and rest in my cot whenever the road wears you down.",
                    choices = listOf(DialogueChoice("Safe herding, Tomas.")),
                ),
                "shack_tour" to DialogueNode(
                    id = "shack_tour",
                    speaker = "Old Shepherd Tomas",
                    text = "Help yourself! Cook on the hearth stove, fill your waterskin from the cool cask, rest on the Shepherd's Bunk, or read my Pasture Log on the shelf.",
                    choices = listOf(DialogueChoice("Thank you, Tomas.", nextNodeId = "root")),
                ),
                "tomas_aldric_story" to DialogueNode(
                    id = "tomas_aldric_story",
                    speaker = "Old Shepherd Tomas",
                    text = "Aye, every winter over spiced cider! Grandfather swore Bursar Aldric I ran the Year 24 mint-bridge carts straight across Silverwind Brook before the spring flood cracked the keystone. The silver vanished in the silt, and Old Barnaby still fishes for the bronze Bridge-Toll Bell downstream.",
                    choices = listOf(DialogueChoice("Back.", nextNodeId = "root"), DialogueChoice("Fine tale over cider, Tomas.")),
                ),
            )
        }

        "npc_garret_woodsman" -> {
            val q = qMap["fernhollow_yew_wards"]
            val choices = mutableListOf<DialogueChoice>()
            when (q?.stage ?: 0) {
                0 -> choices += DialogueChoice("[Errand] \"Why are you carving stake wards around the hut?\"", nextNodeId = "q_offer")
                1 -> {
                    choices += DialogueChoice(
                        label = "[Errand] Deliver 3x Yew Heartwood to Garret",
                        nextNodeId = "q_done",
                        requiresItem = ItemQuantity("yew_timber", 3),
                        effect = DialogueEffect(
                            questId = "fernhollow_yew_wards",
                            setQuestStage = 99,
                            completeQuest = true,
                            takeItem = ItemQuantity("yew_timber", 3),
                            giveGold = 145,
                            giveFame = 28,
                            giveReputation = 12,
                            giveItem = ItemQuantity("silken_snare", 2),
                            giveSkillXp = SkillId.LUMBERJACKING to 2.8,
                        ),
                    )
                    choices += DialogueChoice("[Errand] Where do Yew trees grow around here?", nextNodeId = "q_hint")
                }
            }
            choices += DialogueChoice("Tell me about the hut's bench and Sylvan Ruins.", nextNodeId = "hut_info")
            choices += DialogueChoice("Walk quiet beneath the boughs.")
            mapOf(
                "root" to DialogueNode(
                    id = "root",
                    speaker = "Old Woodsman Garret",
                    text = "Easy on the floorboards, $charName—just swept out the pine needles. Fernhollow sits deep enough that only keen scouts or wandering beasts find my door.",
                    choices = choices,
                ),
                "q_offer" to DialogueNode(
                    id = "q_offer",
                    speaker = "Old Woodsman Garret",
                    text = "Dark sap's creeping southward from Hollowroot. Seasoned Yew Heartwood turns foul beasts back from the threshold—bring me 3x Yew Heartwood from the woodland groves and I'll trade 145 gold and two Silken Beast Snares.",
                    choices = listOf(
                        DialogueChoice("Accept \"Yew Stakes for Fernhollow\"", nextNodeId = "root", effect = DialogueEffect(questId = "fernhollow_yew_wards", setQuestStage = 1)),
                        DialogueChoice("Not right now, Garret.", nextNodeId = "root"),
                    ),
                ),
                "q_hint" to DialogueNode(
                    id = "q_hint",
                    speaker = "Old Woodsman Garret",
                    text = "Look for tall deep-green Yew trees scattered through Whispering Woods. Bring 3x Yew Heartwood back to my bench.",
                    choices = listOf(DialogueChoice("Back.", nextNodeId = "root")),
                ),
                "q_done" to DialogueNode(
                    id = "q_done",
                    speaker = "Old Woodsman Garret",
                    text = "Dense, resinous crimson heartwood—there's not a finer stave-tree in the valley! Take 145 gold and these braided Silken Snares. Use my bench and bunk anytime.",
                    choices = listOf(DialogueChoice("Glad to help, Garret.")),
                ),
                "hut_info" to DialogueNode(
                    id = "hut_info",
                    speaker = "Old Woodsman Garret",
                    text = "Use my Woodworking Bench to trim leather and craft gear, warm stew on the stove, or rest on the cot. Rumor also says an ancient mossy Sylvan Waystone Ruin hides deep in the southeastern woods.",
                    choices = listOf(DialogueChoice("Good to know.", nextNodeId = "root")),
                ),
            )
        }

        "npc_maris_fisher" -> {
            val q = qMap["driftwood_tide_nets"]
            val prog = q?.subProgress ?: 0
            val choices = mutableListOf<DialogueChoice>()
            when (q?.stage ?: 0) {
                0 -> choices += DialogueChoice("[Errand] \"Trouble with the nets along the river mouth?\"", nextNodeId = "q_offer")
                1 -> {
                    if (prog >= 3) {
                        choices += DialogueChoice(
                            label = "[Errand] \"Cleared 3 Coral Sandcrabs ($prog/3) off your shoal!\"",
                            nextNodeId = "q_done",
                            effect = DialogueEffect(
                                questId = "driftwood_tide_nets",
                                setQuestStage = 99,
                                completeQuest = true,
                                giveGold = 160,
                                giveFame = 30,
                                giveReputation = 12,
                                giveItem = ItemQuantity("lure_copper", 3),
                                giveSkillXp = SkillId.FISHING to 3.0,
                            ),
                        )
                    } else {
                        choices += DialogueChoice("[Errand] Coastal pests cleared: $prog/3", nextNodeId = "q_prog")
                    }
                }
            }
            choices += DialogueChoice("Tell me about the Driftwood Hut and Sea-Chapel.", nextNodeId = "coast_info")
            choices += DialogueChoice("Fair tides, Maris.")
            mapOf(
                "root" to DialogueNode(
                    id = "root",
                    speaker = "Fisherwoman Maris",
                    text = "Ahoy, $charName! Watch your boots—the Silverwind river mouth pushes brisk water right past my pilings. Step inside for stove warmth or fresh water anytime.",
                    choices = choices,
                ),
                "q_offer" to DialogueNode(
                    id = "q_offer",
                    speaker = "Fisherwoman Maris",
                    text = "Snapping Coral Sandcrabs—and an occasional Reef-Drake—have been slicing straight through my hemp tide nets! Clear 3 of them along the Sunlit Coast beaches and I'll pay 160 gold and three Copper Spinner Lures.",
                    choices = listOf(
                        DialogueChoice("Accept \"Crabs in the Tide Nets\"", nextNodeId = "root", effect = DialogueEffect(questId = "driftwood_tide_nets", setQuestStage = 1)),
                        DialogueChoice("Maybe next tide.", nextNodeId = "root"),
                    ),
                ),
                "q_prog" to DialogueNode(
                    id = "q_prog",
                    speaker = "Fisherwoman Maris",
                    text = "Thin out ${3 - prog} more Coral Sandcrabs or Reef-Drakes along the sandy shore, then duck back into the hut.",
                    choices = listOf(DialogueChoice("Back.", nextNodeId = "root")),
                ),
                "q_done" to DialogueNode(
                    id = "q_done",
                    speaker = "Fisherwoman Maris",
                    text = "Finally I can haul full baskets without crab claws snapping at my shins! Here's 160 gold and three Copper Spinner Lures—tight lines, traveler!",
                    choices = listOf(DialogueChoice("Happy hauling, Maris!")),
                ),
                "coast_info" to DialogueNode(
                    id = "coast_info",
                    speaker = "Fisherwoman Maris",
                    text = "Feel free to rest in my cot, cook fresh snapper on the hearth, and refill skins at my fresh-water cask. Old sailors also whisper of a shattered Sea-Chapel ruin tucked up on the northeast headland.",
                    choices = listOf(DialogueChoice("Back.", nextNodeId = "root")),
                ),
            )
        }

        "npc_halvard_assayer" -> {
            val q = qMap["assay_ore_samples"]
            val choices = mutableListOf<DialogueChoice>()
            when (q?.stage ?: 0) {
                0 -> choices += DialogueChoice("[Errand] \"Still assaying ore out on the southwestern crags?\"", nextNodeId = "q_offer")
                1 -> {
                    choices += DialogueChoice(
                        label = "[Errand] Deliver 3x Iron Ore samples to Halvard",
                        nextNodeId = "q_done",
                        requiresItem = ItemQuantity("iron_ore", 3),
                        effect = DialogueEffect(
                            questId = "assay_ore_samples",
                            setQuestStage = 99,
                            completeQuest = true,
                            takeItem = ItemQuantity("iron_ore", 3),
                            giveGold = 190,
                            giveFame = 35,
                            giveReputation = 14,
                            giveItem = ItemQuantity("steel_ingot", 2),
                            giveSkillXp = SkillId.MINING to 3.2,
                        ),
                    )
                    choices += DialogueChoice("[Errand] Any hints on Ironcrag veins?", nextNodeId = "q_hint")
                }
            }
            choices += DialogueChoice("Who ran the Ironcrag quarry before the golems woke?", nextNodeId = "halvard_thrain_roric")
            choices += DialogueChoice("Can I smelt at your Assay Anvil?", nextNodeId = "office_info")
            choices += DialogueChoice("Steady hammer, Halvard.")
            mapOf(
                "root" to DialogueNode(
                    id = "root",
                    speaker = "Retired Assayer Halvard",
                    text = "Step out of the mountain wind, $charName! Vane's pickets rarely bother climbing this far southwest, so my assay furnace still burns clean.",
                    choices = choices,
                ),
                "q_offer" to DialogueNode(
                    id = "q_offer",
                    speaker = "Retired Assayer Halvard",
                    text = "Before winter freezes the upper ledges, I want to grade the southern Ironcrag seams. Bring me 3x fresh Iron Ore and I'll trade 190 gold and two tempered Steel Ingots from my vault.",
                    choices = listOf(
                        DialogueChoice("Accept \"Highland Assay Weights\"", nextNodeId = "root", effect = DialogueEffect(questId = "assay_ore_samples", setQuestStage = 1)),
                        DialogueChoice("Not right now, Halvard.", nextNodeId = "root"),
                    ),
                ),
                "q_hint" to DialogueNode(
                    id = "q_hint",
                    speaker = "Retired Assayer Halvard",
                    text = "Mine 3x Iron Ore from gray-veined boulders scattered across Ironcrag Foothills, then bring them here to test on my scales.",
                    choices = listOf(DialogueChoice("Back.", nextNodeId = "root")),
                ),
                "q_done" to DialogueNode(
                    id = "q_done",
                    speaker = "Retired Assayer Halvard",
                    text = "Clean fracture, low slag—this ridge still holds prime Ironcrag ore! Take 190 gold and two Steel Ingots, and smelt on my Assay Anvil anytime you pass through.",
                    choices = listOf(DialogueChoice("Good assaying, Halvard!")),
                ),
                "office_info" to DialogueNode(
                    id = "office_info",
                    speaker = "Retired Assayer Halvard",
                    text = "My Assay Anvil, repair bench, and dry bunk cot are all yours to use. Beware the northeastern cliffs, though—an old Quarry Ruin there is haunted by an awakened Stone Warden.",
                    choices = listOf(DialogueChoice("Noted.", nextNodeId = "root")),
                ),
                "halvard_thrain_roric" to DialogueNode(
                    id = "halvard_thrain_roric",
                    speaker = "Retired Assayer Halvard",
                    text = "Quarrymaster Thrain ran the main face with fair weights—I still lock his evacuation tally inside my brass box so no syndic rewrites the dead. Up north, Prospector Roric held the cleanest basalt seam in Ironcrag; glad to hear his grandson Durn means to re-stake it honestly.",
                    choices = listOf(DialogueChoice("Back.", nextNodeId = "root"), DialogueChoice("Honest ledgers outlast stone.")),
                ),
            )
        }

        "npc_veylan_scout" -> {
            val q = qMap["caldera_salamander_watch"]
            val prog = q?.subProgress ?: 0
            val choices = mutableListOf<DialogueChoice>()
            when (q?.stage ?: 0) {
                0 -> choices += DialogueChoice("[Errand] \"Are Ember Salamanders threatening the southern Caldera pass?\"", nextNodeId = "q_offer")
                1 -> {
                    if (prog >= 3) {
                        choices += DialogueChoice(
                            label = "[Errand] \"Drove back 3 Caldera Salamanders/Wyverns ($prog/3)!\"",
                            nextNodeId = "q_done",
                            effect = DialogueEffect(
                                questId = "caldera_salamander_watch",
                                setQuestStage = 99,
                                completeQuest = true,
                                giveGold = 240,
                                giveFame = 45,
                                giveReputation = 15,
                                giveItem = ItemQuantity("elixir_fire_ward", 2),
                                giveSkillXp = SkillId.TACTICS to 3.5,
                            ),
                        )
                    } else {
                        choices += DialogueChoice("[Errand] Volcanic beasts cleared: $prog/3", nextNodeId = "q_prog")
                    }
                }
            }
            choices += DialogueChoice("How is Hermit Smith Borin holding up on the rim?", nextNodeId = "veylan_borin_watch")
            choices += DialogueChoice("Tell me about the Refuge stations and Crucible Ruin.", nextNodeId = "refuge_info")
            choices += DialogueChoice("Stay cool, Veylan.")
            mapOf(
                "root" to DialogueNode(
                    id = "root",
                    speaker = "Ash-Scout Veylan",
                    text = "Catch your breath in the shade, $charName! Ashen Caldera wears down anyone marching without Fire-Ward tonics—use my water cask, alchemy table, and bunk anytime.",
                    choices = choices,
                ),
                "q_offer" to DialogueNode(
                    id = "q_offer",
                    speaker = "Ash-Scout Veylan",
                    text = "Ember Salamanders and Ash Wyverns have been stalking closer to the southwestern pass, scorching supply runners heading for Borin's forge. Slay 3 of them across Ashen Caldera and I'll reward 240 gold and two Fire-Ward Draughts!",
                    choices = listOf(
                        DialogueChoice("Accept \"Salamanders by the Rim\"", nextNodeId = "root", effect = DialogueEffect(questId = "caldera_salamander_watch", setQuestStage = 1)),
                        DialogueChoice("Later, Veylan.", nextNodeId = "root"),
                    ),
                ),
                "q_prog" to DialogueNode(
                    id = "q_prog",
                    speaker = "Ash-Scout Veylan",
                    text = "Cull ${3 - prog} more Ember Salamanders or Ash Wyverns on the Caldera ash-flats, then return to the refuge.",
                    choices = listOf(DialogueChoice("Back.", nextNodeId = "root")),
                ),
                "q_done" to DialogueNode(
                    id = "q_done",
                    speaker = "Ash-Scout Veylan",
                    text = "That'll keep the sulfur smoke clear off the southern switchbacks! Take 240 gold and two Fire-Ward Draughts—may they keep Caldera's heat off your cloak.",
                    choices = listOf(DialogueChoice("Safe scouting, Veylan.")),
                ),
                "refuge_info" to DialogueNode(
                    id = "refuge_info",
                    speaker = "Ash-Scout Veylan",
                    text = "Brew tonics at the Alchemy Table, refill hydration at the Cool Water Cask, and rest up in the Refuge Cot. Scouts also spotted an old Dwarven Crucible Ruin half-buried in the southeast corner of the basin.",
                    choices = listOf(DialogueChoice("Good intel.", nextNodeId = "root")),
                ),
                "veylan_borin_watch" to DialogueNode(
                    id = "veylan_borin_watch",
                    speaker = "Ash-Scout Veylan",
                    text = "Stubborn as volcanic basalt! Captain Lyra tells me to sweep past his vents twice a week just to make sure the old smith's water cask isn't dry. Borin won't leave Caldera while he still blames himself for Mercer's collapse—and Ember-Alchemist Talia refuses to leave him up here alone.",
                    choices = listOf(DialogueChoice("Back.", nextNodeId = "root"), DialogueChoice("Good looking out for him, Veylan.")),
                ),
            )
        }

        "npc_pell_scout" -> {
            val q = qMap["ruins_signal_lanterns"]
            val prog = q?.subProgress ?: 0
            val choices = mutableListOf<DialogueChoice>()
            when (q?.stage ?: 0) {
                0 -> choices += DialogueChoice("[Errand] \"How long have you held this overrun watch-shack?\"", nextNodeId = "q_offer")
                1 -> {
                    if (prog >= 3) {
                        choices += DialogueChoice(
                            label = "[Errand] Report $prog/3 undead slain & turn in 2x Spectral Ectoplasm",
                            nextNodeId = "q_done",
                            requiresItem = ItemQuantity("ectoplasm", 2),
                            effect = DialogueEffect(
                                questId = "ruins_signal_lanterns",
                                setQuestStage = 99,
                                completeQuest = true,
                                takeItem = ItemQuantity("ectoplasm", 2),
                                giveGold = 280,
                                giveFame = 55,
                                giveReputation = 18,
                                giveItem = ItemQuantity("oil_silver", 2),
                                giveSkillXp = SkillId.PARRYING to 3.8,
                            ),
                        )
                    }
                    choices += DialogueChoice("[Errand] Undead cleared: $prog/3 (plus 2x Spectral Ectoplasm needed)", nextNodeId = "q_prog")
                }
            }
            choices += DialogueChoice("What bell keeps ringing through the southeastern fog?", nextNodeId = "pell_alden_bell", effect = DialogueEffect(unlockChronicleId = "chronicle_malakor"))
            choices += DialogueChoice("Any intel on the southeastern Bell Chapel or Study?", nextNodeId = "ruins_info")
            choices += DialogueChoice("Hold fast, Initiate.")
            mapOf(
                "root" to DialogueNode(
                    id = "root",
                    speaker = "Scout-Initiate Pell",
                    text = "Keep your blade up and step quick inside, $charName! Iron shutters kept Risen Knights off this post, though our ward-lanterns are guttering low.",
                    choices = choices,
                ),
                "q_offer" to DialogueNode(
                    id = "q_offer",
                    speaker = "Scout-Initiate Pell",
                    text = "If I can thin the restless dead nearby and steep silver lantern oil with 2x Spectral Ectoplasm, this northwestern road can stay open to Veyra's Scriptorium. Slay 3 Risen Skeletons or Wraiths in Haunted Ruins and bring 2x Spectral Ectoplasm—I'll reward 280 gold and two flasks of Silvered Bane Oil!",
                    choices = listOf(
                        DialogueChoice("Accept \"Lanterns for the North Watch\"", nextNodeId = "root", effect = DialogueEffect(questId = "ruins_signal_lanterns", setQuestStage = 1)),
                        DialogueChoice("Keep the door barred, Pell.", nextNodeId = "root"),
                    ),
                ),
                "q_prog" to DialogueNode(
                    id = "q_prog",
                    speaker = "Scout-Initiate Pell",
                    text = "Progress: $prog/3 Undead Skeletons or Wraiths slain across Haunted Ruins. Bring 2x Spectral Ectoplasm alongside that tally so we can ignite the silver ward-lamps.",
                    choices = listOf(DialogueChoice("Back.", nextNodeId = "root")),
                ),
                "q_done" to DialogueNode(
                    id = "q_done",
                    speaker = "Scout-Initiate Pell",
                    text = "Look at that clean silver flame catch! With the northern watch secured, take 280 gold and two flasks of Silvered Bane Oil—they slice straight through Risen Knights and Wraiths!",
                    choices = listOf(DialogueChoice("Light keep you, Pell!")),
                ),
                "ruins_info" to DialogueNode(
                    id = "ruins_info",
                    speaker = "Scout-Initiate Pell",
                    text = "Use my Maintenance Bench, Water Cask, and Watch Cot anytime. Word says a Wraith still haunts the Bell-Keeper's Shattered Chapel to the southeast, and an old Arcanist Study sits abandoned northeast of the ruins.",
                    choices = listOf(DialogueChoice("Watchful eyes, Pell.", nextNodeId = "root")),
                ),
                "pell_alden_bell" to DialogueNode(
                    id = "pell_alden_bell",
                    speaker = "Scout-Initiate Pell",
                    text = "That's Bell-Keeper Alden's phantom toll. Warden-Paladin Cassian says Alden stayed at his rope till Malakor's pale mist froze the southern garrison—ringing warning for townfolk who never heard him past the ridge. Every dusk I keep my silver shutter pointed south so he knows someone still answers the watch.",
                    choices = listOf(DialogueChoice("Back.", nextNodeId = "root"), DialogueChoice("Courage, Initiate.")),
                ),
            )
        }

        else -> null
    }
}
