package com.example.game.data

import com.example.game.model.*
import kotlin.random.Random

/**
 * Curated readable books, guild charters, almanacs, and records placed on Bookshelves & Lore Lecterns
 * across Valenford's guildhalls and resident cottages.
 */
val LORE_BOOKS: Map<String, LoreBookEntry> = mapOf(
    "book_accord_charter" to LoreBookEntry(
        id = "book_accord_charter",
        title = "Charter of the First Accord",
        subtitle = "Official Town Hall Lectern · Sealed 118 Years Past",
        author = "Founding Council of Valenford",
        location = "Valenford Town Hall & Armory",
        unlocksChronicleId = "chronicle_accord",
        unlocksRumorId = "old_forge_accord",
        insightSkill = SkillId.CARTOGRAPHY,
        pages = listOf(
            "Clause I — By iron drawn from Ironcrag, yew felled along Whispering Brook, salt-silver weighed at Sunlit Harbor, and runes etched into the First Anvil, the free halls of Valenford bind themselves in mutual defense.",
            "Clause II — Three Accord Seals were struck from the First Anvil's parent stone: the Sylvan Seal entrusted to the northern grove wardens, the Tidecaller Seal kept beside Sunlit Harbor, and the Highland Stone-Heart carried east into Ironcrag.",
            "Archivist Orin's Margin Note: All three seals vanished during the last fourteen winters since Arch-Arcanist Malakor fell in the southern citadel. Should they ever be reunited and tempered anew at Borin's Caldera Anvil, the Accord's wards could be raised once more.",
        ),
    ),
    "book_town_toll_ledger" to LoreBookEntry(
        id = "book_town_toll_ledger",
        title = "Silverwind River-Bridge & Tariff Roll",
        subtitle = "Municipal Record Shelf · Years 24–112",
        author = "Bursar Aldric I",
        location = "Valenford Town Hall Archive",
        unlocksChronicleId = "chronicle_sunken_mint",
        unlocksRumorId = "mira_ledger_interest",
        insightSkill = SkillId.MERCANTILE,
        pages = listOf(
            "Spring Melt, Year 24: The old stone bridge across Silverwind Brook collapsed under floodwaters. Four ironbound mint coffers and the bronze Bridge-Toll Bell sank downstream toward Westfield bend.",
            "Autumn Audit, Year 116 (in Mayor Aldric III's hand): Uncollected tariffs from the eastern Ironcrag road now exceed 1,400 crowns. Dispatched a sealed ledger south with an armed courier—no word has returned from the Haunted Ruins border.",
            "Handwritten Slip Tucked Inside: Old Barnaby down by the brook swears the bronze toll bell still rings beneath the current whenever rain swells Silverwind Brook.",
        ),
    ),
    "book_smithy_alloy_manual" to LoreBookEntry(
        id = "book_smithy_alloy_manual",
        title = "Torin & Borin's Treatise on Ember-Steel",
        subtitle = "Soot-Stained Guild Forge Manual",
        author = "Master Borin & Master Torin",
        location = "Valenford Guild Smithy",
        unlocksChronicleId = "chronicle_caldera",
        unlocksRumorId = "caldera_volcanic_anvil",
        insightSkill = SkillId.BLACKSMITHING,
        pages = listOf(
            "Ordinary charcoal heats iron well enough for horseshoes and camp blades, but true Accord-grade steel demands blue-burning Dwarven Ember-Coal hauled from the Ironcrag foothills.",
            "Master Borin's Final Margin Note before departing north: 'Mithril refuses cold hammers, Torin. Only volcanic air in the Ashen Caldera keeps obsidian and mithril supple enough to weld an Anvil Core without cracking.'",
        ),
    ),
    "book_sanctuary_hymnal" to LoreBookEntry(
        id = "book_sanctuary_hymnal",
        title = "Vigil of the Order of Light",
        subtitle = "Illuminated Sanctuary Lectern",
        author = "Preceptor Elara",
        location = "Sanctuary of Light",
        unlocksRumorId = "resurrection_corpse_rules",
        insightSkill = SkillId.MAGERY,
        pages = listOf(
            "When mortal breath falters along the outer roads, the soul does not scatter—it lingers in pale Spirit Form beside the Waystones raised during the First Accord.",
            "Six wandering healers walk the six realms bearing silvered oak staves: Linnea in Valenford's western meadow, Galen in Whispering Woods, Bram along Sunlit Coast, Dain in Ironcrag, Lyssa in Ashen Caldera, and Soren upon the Haunted Ruins verge.",
            "Consecrated lantern oil burned before any shrine or brazier pushes back creeping blight and strengthens the veil against Malakor's undead.",
        ),
    ),
    "book_mira_herbarium" to LoreBookEntry(
        id = "book_mira_herbarium",
        title = "Mira's Compendium of Night-Tinctures",
        subtitle = "Violet-Inked Apothecary Shelf",
        author = "Alchemist Mira",
        location = "Mira's Apothecary",
        unlocksRumorId = "taming_lures_secrets",
        insightSkill = SkillId.ALCHEMY,
        pages = listOf(
            "Moonleaf harvested near dawn yields twice the clarity when steeped over an Alchemy Table rather than a rough trail fire. Pair with Ectoplasm for Mana Clarity, or Wyvern Scale for Fire-Ward Draughts before crossing into Ashen Caldera.",
            "Note on Beastcraft: Wild creatures answer scents before steel. Taming Treats calm meadow fauna, Silken Snares hold agile forest stalkers, Rune Tethers bind arcane wisps, Ember Lures draw volcanic drakes, and Soul Seals answer the dead.",
            "Private Postscript: The eastern wellspring outside Valenford tastes faintly metallic of late—bitter as spider venom and ash. Someone is dumping refuse upstream or blight is seeping under the hills.",
        ),
    ),
    "book_tavern_almanac" to LoreBookEntry(
        id = "book_tavern_almanac",
        title = "The Hearthstone Traveler's Almanac",
        subtitle = "Dog-Eared Bar Counter Chronicle",
        author = "Innkeeper Bramwell & Road Patrons",
        location = "The Hearthstone Tavern",
        unlocksRumorId = "frontier_highways",
        insightSkill = SkillId.COOKING,
        pages = listOf(
            "Bramwell's Kitchen Rule: Never cross Ironcrag in a blizzard on an empty stomach. A hot Valenford Hearth Pie or Roasted Venison cooked over a proper hearth keeps stamina steady when frost bites through wool.",
            "Caravan Chalkboard Notes: Chief Vane's freebooters charge steep passage east of Ironcrag Crossroads, but travelers carrying forged iron can still parley. Watch-Scout Kaelen up in Timberwatch Tower pays well for news of Hollowroot Warren.",
            "Scribbled in Charcoal by a Sailor: 'Tide-Watch Mirella saw crimson lantern flashes west of Sunlit Harbor three nights running. Smuggler's Cove isn't abandoned after all.'",
        ),
    ),
    "book_tanners_pattern_book" to LoreBookEntry(
        id = "book_tanners_pattern_book",
        title = "Fenna's Guide to Hide, Loom & Rivet",
        subtitle = "Stitched Leather Workshop Manual",
        author = "Fenna the Tanner",
        location = "Fenna's Leather & Loom Cottage",
        unlocksRumorId = "survival_brook_rest",
        insightSkill = SkillId.TAILORING,
        pages = listOf(
            "Good leather begins with clean curing and waxed oak-bark stitching. A workshop bench doubles precision when trimming ranger hoods, saddlebags, and storm-proof cloaks.",
            "A well-oiled cloak shields travelers from highland blizzards and coastal squalls alike—do not leave Valenford Square without one when winter winds rise.",
        ),
    ),
    "book_silverwind_tide_almanac" to LoreBookEntry(
        id = "book_silverwind_tide_almanac",
        title = "Barnaby's Silverwind & Reef Angler's Log",
        subtitle = "Salt-Stained Fishing Almanac",
        author = "Old Barnaby",
        location = "Old Barnaby's Angler Shack",
        unlocksChronicleId = "chronicle_sunken_koi",
        unlocksRumorId = "smugglers_cove_stash",
        insightSkill = SkillId.FISHING,
        pages = listOf(
            "Silverwind Brook flows clear along southwestern Valenford—ideal for Brook Trout, Spotted Sunfish, and the occasional sunken doubloon washed down from the collapsed mint bridge.",
            "Rain speeds bites by more than a fifth, and coastal tempests draw rare deepwater fish and sunken chests toward the piers. Match your lure to the water: Grub Bait for brooks, Copper Spinners for rivers, Luminous Fey-Flies for moonlit woods, and Mithril Deep-Jigs for reef and abyssal waters.",
        ),
    ),
    "book_malakor_fall_record" to LoreBookEntry(
        id = "book_malakor_fall_record",
        title = "Scholar Veyra's Dispatches on the Pale Crown",
        subtitle = "Sealed Archive Folio",
        author = "Scholar Veyra",
        location = "Town Hall / Sealed Scriptorium",
        unlocksChronicleId = "chronicle_malakor",
        unlocksRumorId = "veyra_malakor_notes",
        insightSkill = SkillId.MAGERY,
        pages = listOf(
            "Arch-Arcanist Malakor did not begin as a tyrant. Fourteen years past, fearing the Accord's wards were guttering out, he entered the Pale Crown Catacombs to unlock pre-Accord immortality.",
            "The Pale Crown drank his warmth and bound his guard captain, Lord Marshal Vaelor, in undying oaths. Only an Anvil-tempered relic carrying the Three Accord Seals can pierce the bone-wards sealing his Citadel.",
        ),
    ),
    "book_astral_rift_echoes" to LoreBookEntry(
        id = "book_astral_rift_echoes",
        title = "On Rift Echoes and Mythic Resonances",
        subtitle = "Field Treatise of the Fractured Firmament",
        author = "Rift-Seer Malen",
        location = "Roaming Valley Circuit · Town Hall Archive",
        unlocksRumorId = "astral_rift_obelisks",
        insightSkill = SkillId.MAGERY,
        pages = listOf(
            "Do not mistake a Rift Echo for mere resurrection. Whenever Elderroot Alpha, Abyssal Tide-Drake, Mithril Core Colossus, Scorchwing Matriarch, Pale Crown Warden, or Malakor himself falls in mortal combat, the valley's Starfall stone remembers the weight of their malice.",
            "An Astral Rift Obelisk folds that memory into living pressure—sharpening speed, strike force, and arcane resonance across Mythic I, II, and III tiers. Those who conquer the Echoes draw Rift Sigils straight from the stabilized ley-current.",
        ),
    ),
) + FRONTIER_LORE_BOOKS + MINOR_SITE_LORE_BOOKS

val EXPANDED_QUEST_LOCATION_HINTS: Map<String, QuestLocationHint> = mapOf(
    "main_accord_saga" to QuestLocationHint(
        patronLocation = "Valenford Town Hall (Chronicler Orin) & Guild Smithy (Master Torin)",
        destinationHint = "Follow the active Act marker across Valenford, Whispering Woods, Sunlit Coast, Ironcrag, Ashen Caldera, and Haunted Ruins.",
        relatedRumors = listOf("old_forge_accord", "caldera_volcanic_anvil", "veyra_malakor_notes"),
    ),
    "hearth_and_grain" to QuestLocationHint(
        patronLocation = "The Hearthstone Tavern — South Gate Terrace (182, 214)",
        destinationHint = "Cook Hearthloaf Bread or Roasted Venison at a Cooking Hearth, then deliver provisions to Captain Lyra at the North Gate (189, 176).",
        relatedRumors = listOf("valenford_halls", "survival_brook_rest"),
    ),
    "tanners_craft" to QuestLocationHint(
        patronLocation = "Fenna's Leather & Loom Cottage — West Gate Road (166, 185)",
        destinationHint = "Gather Cured Hide & Oak Timber across Valenford meadows or Whispering Woods, craft at Fenna's Workshop Bench, and speak with Master Torin.",
        relatedRumors = listOf("valenford_halls", "survival_brook_rest"),
    ),
    "bell_of_silverwind" to QuestLocationHint(
        patronLocation = "Old Barnaby's Angler Shack — SW Silverwind Brook (162, 260)",
        destinationHint = "Fish along Silverwind Brook (SW Valenford) and inspect the Silverwind River-Bridge Record inside Valenford Town Hall.",
        relatedRumors = listOf("smugglers_cove_stash"),
    ),
    "apprentice_reagents" to QuestLocationHint(
        patronLocation = "Mira's Apothecary — SE Capital Plaza (199, 200)",
        destinationHint = "Harvest Moonleaf herbs, brew tonics at Mira's Alchemy Table, and track venomous woodland threats north of Valenford.",
        relatedRumors = listOf("mira_ledger_interest", "taming_lures_secrets"),
    ),
    "sanctuary_vigil" to QuestLocationHint(
        patronLocation = "Sanctuary of Light — SW Capital Plaza (181, 200)",
        destinationHint = "Read the Vigil Lectern in the Sanctuary, carry Consecrated Oil to Wandering Healer Linnea (West Valenford, 102, 186) & Healer Galen (Whispering Woods, 180, 228).",
        relatedRumors = listOf("resurrection_corpse_rules"),
    ),
    "chronicle_of_stones" to QuestLocationHint(
        patronLocation = "Valenford Town Hall Archive — Chronicler Orin (199, 183)",
        destinationHint = "Attune at least 4 Waystones across the six realms and study 3 Lore Bookshelves/Lecterns anywhere in the realms, then report to Chronicler Orin.",
        relatedRumors = listOf("frontier_highways", "old_forge_accord"),
    ),
    "timberwatch_wolf_bane" to QuestLocationHint(
        patronLocation = "Timberwatch Ranger Tower — NE Whispering Woods (296, 108)",
        destinationHint = "Delve Hollowroot Warren (96, 128) or hunt Fenris the Gloom-Fang in NW Whispering Woods (82, 74), then report to Watch-Scout Kaelen.",
        relatedRumors = listOf("timberwatch_hollowroot", "woods_shrine_choice"),
    ),
    "trapper_snare_line" to QuestLocationHint(
        patronLocation = "Brookside Camp — Central Whispering Woods (186, 174)",
        destinationHint = "Bond at least 1 tamed companion and deliver either 3x Cured Hide (170g + 3x Silken Snare) or 2x Fey Dust (210g + 2x Rune Tether) to Trapper Yara.",
        relatedRumors = listOf("taming_lures_secrets"),
    ),
    "smugglers_beacon" to QuestLocationHint(
        patronLocation = "Cliffside Tidewatch Tower — East Sunlit Coast (292, 166)",
        destinationHint = "Raid Smuggler's Cove (48, 252) & Sunken Sea-Cavern (64, 212), then report to Tide-Watch Mirella or Mariner Corin.",
        relatedRumors = listOf("tidewatch_lighthouse_notes", "smugglers_cove_stash"),
    ),
    "durns_mithril_claim" to QuestLocationHint(
        patronLocation = "Ironcrag Crossroads Camp — Central Ironcrag (194, 183)",
        destinationHint = "Clear Ironcrag Golems & Raiders along the northern basalt ridge (168, 46) and bring Iron or Mithril Ingots to Prospector Durn.",
        relatedRumors = listOf("ironcrag_vane_pact", "caldera_volcanic_anvil"),
    ),
    "borins_obsidian_temper" to QuestLocationHint(
        patronLocation = "Caldera Forge Outpost — Central Ashen Caldera (190, 182)",
        destinationHint = "Gather 1x Cinderheart Scale—or defeat Ignis the Cinder-Tyrant (274, 88) and bring 2x Obsidian Shards—to Hermit Smith Borin.",
        relatedRumors = listOf("caldera_volcanic_anvil"),
    ),
    "veyras_sealed_tomes" to QuestLocationHint(
        patronLocation = "Scholar's Sealed Scriptorium — SW Haunted Ruins (92, 282)",
        destinationHint = "Venture into the Pale Crown Catacombs (264, 112) in Haunted Ruins and return Malakor's Pre-Fall Notes to Scholar Veyra.",
        relatedRumors = listOf("veyra_malakor_notes", "lich_citadel_ledger"),
    ),
    "sanctums_of_the_six" to QuestLocationHint(
        patronLocation = "Valenford Town Hall Archive — Chronicler Orin (199, 183)",
        destinationHint = "Train Cartography and uncover at least 2 hidden Secret Sanctums tucked off the main roads across the frontier biomes.",
        relatedRumors = listOf("timberwatch_hollowroot", "tidewatch_lighthouse_notes"),
    ),
)

/**
 * Resolves an actionable Map Waypoint for the player's current quest stage so the Quest Journal
 * can offer a 1-tap "Pin Objective" button across every act and side quest.
 */
fun getQuestStageWaypoint(q: QuestProgress): CustomWaypoint? {
    if (q.stage <= 0 || q.stage >= 99) return null
    return when (q.id) {
        "main_accord_saga" -> when (q.stage) {
            1 -> CustomWaypoint(BiomeId.VALENFORD, 199.0, 183.0, "Town Hall Accord Lectern")
            2 -> CustomWaypoint(BiomeId.WOODS, 190.0, 52.0, "Act II: Ancient Grove Shrine / Hollowroot")
            3 -> CustomWaypoint(BiomeId.COAST, 64.0, 212.0, "Act III: Sunken Sea-Cavern & Cove")
            4 -> CustomWaypoint(BiomeId.IRONCRAG, 168.0, 46.0, "Act IV: Grimjaw / Ironcrag Ridge")
            5 -> CustomWaypoint(BiomeId.CALDERA, 190.0, 182.0, "Act V: Borin's Caldera Forge")
            6 -> CustomWaypoint(BiomeId.VALENFORD, 190.0, 190.0, "Act VI: Valenford Accord Council")
            7 -> CustomWaypoint(BiomeId.RUINS, 92.0, 282.0, "Act VII: Veyra & Pale Crown Catacombs")
            8 -> CustomWaypoint(BiomeId.RUINS, 190.0, 190.0, "Act VIII: Malakor's Haunted Citadel")
            9 -> CustomWaypoint(BiomeId.VALENFORD, 181.0, 183.0, "Act IX: Valenford Reckoning")
            else -> null
        }
        "fractured_anvil" -> if (q.stage == 1) CustomWaypoint(BiomeId.IRONCRAG, 285.0, 136.0, "Ironcrag Stockade")
            else CustomWaypoint(BiomeId.VALENFORD, 181.0, 183.0, "Master Torin's Smithy")
        "whispering_blight" -> if (q.stage == 1) CustomWaypoint(BiomeId.WOODS, 190.0, 52.0, "Ancient Grove Shrine")
            else CustomWaypoint(BiomeId.VALENFORD, 189.0, 176.0, "Captain Lyra (North Gate)")
        "mayors_ledger" -> if (q.stage == 1) CustomWaypoint(BiomeId.RUINS, 190.0, 190.0, "Malakor's Citadel")
            else CustomWaypoint(BiomeId.VALENFORD, 199.0, 183.0, "Mayor Aldric / Alchemist Mira")
        "hearth_and_grain" -> if (q.stage == 1) CustomWaypoint(BiomeId.VALENFORD, 189.0, 176.0, "Deliver Provisions to Capt. Lyra")
            else CustomWaypoint(BiomeId.VALENFORD, 182.0, 214.0, "Hearthstone Tavern (Bramwell)")
        "tanners_craft" -> if (q.stage == 1) CustomWaypoint(BiomeId.VALENFORD, 166.0, 185.0, "Fenna's Leather Cottage")
            else CustomWaypoint(BiomeId.VALENFORD, 181.0, 183.0, "Master Torin / Fenna")
        "bell_of_silverwind" -> if (q.stage == 1) CustomWaypoint(BiomeId.VALENFORD, 142.0, 272.0, "Silverwind Brook Fishing")
            else if (q.stage == 2) CustomWaypoint(BiomeId.VALENFORD, 199.0, 183.0, "Town Hall Tariff Roll")
            else CustomWaypoint(BiomeId.VALENFORD, 162.0, 260.0, "Old Barnaby's Shack")
        "apprentice_reagents" -> if (q.stage == 1) CustomWaypoint(BiomeId.VALENFORD, 199.0, 200.0, "Mira's Apothecary Lab")
            else CustomWaypoint(BiomeId.VALENFORD, 199.0, 200.0, "Report to Alchemist Mira")
        "sanctuary_vigil" -> when (q.stage) {
            1 -> CustomWaypoint(BiomeId.VALENFORD, 102.0, 186.0, "Wandering Healer Linnea")
            2 -> CustomWaypoint(BiomeId.WOODS, 180.0, 228.0, "Wandering Healer Galen")
            else -> CustomWaypoint(BiomeId.VALENFORD, 181.0, 200.0, "Healer Elara (Sanctuary)")
        }
        "chronicle_of_stones" -> CustomWaypoint(BiomeId.VALENFORD, 199.0, 183.0, "Chronicler Orin (Town Hall)")
        "timberwatch_wolf_bane" -> if (q.stage == 1) CustomWaypoint(BiomeId.WOODS, 82.0, 74.0, "Fenris / Hollowroot Warren")
            else CustomWaypoint(BiomeId.WOODS, 296.0, 108.0, "Watch-Scout Kaelen")
        "trapper_snare_line" -> CustomWaypoint(BiomeId.WOODS, 186.0, 174.0, "Trapper Yara's Brook Camp")
        "smugglers_beacon" -> if (q.stage == 1) CustomWaypoint(BiomeId.COAST, 64.0, 212.0, "Sunken Sea-Cavern & Cove")
            else CustomWaypoint(BiomeId.COAST, 292.0, 166.0, "Mirella / Mariner Corin")
        "durns_mithril_claim" -> if (q.stage == 1) CustomWaypoint(BiomeId.IRONCRAG, 168.0, 46.0, "Northern Basalt Veins")
            else CustomWaypoint(BiomeId.IRONCRAG, 194.0, 183.0, "Prospector Durn")
        "borins_obsidian_temper" -> if (q.stage == 1) CustomWaypoint(BiomeId.CALDERA, 274.0, 88.0, "Northeast Magma Ridge")
            else CustomWaypoint(BiomeId.CALDERA, 190.0, 182.0, "Hermit Smith Borin")
        "veyras_sealed_tomes" -> if (q.stage == 1) CustomWaypoint(BiomeId.RUINS, 264.0, 112.0, "Pale Crown Catacombs")
            else CustomWaypoint(BiomeId.RUINS, 92.0, 282.0, "Scholar Veyra's Scriptorium")
        "sanctums_of_the_six" -> CustomWaypoint(BiomeId.WOODS, 62.0, 46.0, "Explore Secret Sanctums")
        else -> getMinorSiteQuestWaypoint(q)
    }
}

fun buildExpandedInitialQuests(): MutableList<QuestProgress> = mutableListOf(
    // === EPIC 9-ACT MAP-SPANNING MAIN SAGA ===
    QuestProgress(
        id = "main_accord_saga",
        title = "The Reforged Accord",
        giver = "Chronicler Orin & Master Torin",
        stage = 0,
        category = QuestCategory.MAIN_STORY,
        region = BiomeId.VALENFORD,
        summary = "Unite the three lost Accord Seals across the six realms, reforge the First Anvil's heart in Ashen Caldera, broker the Valley's alliance, and confront Malakor the Lich Lord.",
        actLabels = mapOf(
            0 to "Prologue",
            1 to "Act I · Embers of the Accord",
            2 to "Act II · The Sylvan Seal",
            3 to "Act III · Tides of Silverwind",
            4 to "Act IV · The Ironcrag Oath",
            5 to "Act V · The Mentor's Anvil",
            6 to "Act VI · Council of Valenford",
            7 to "Act VII · Pale Crown Wards",
            8 to "Act VIII · Reckoning at the Citadel",
            9 to "Act IX · Fate of the Crown",
            99 to "Epilogue · Legend of Valenford",
        ),
        objectives = mapOf(
            0 to "Speak with Chronicler Orin in Valenford Town Hall or Master Torin in the Guild Smithy to begin the Accord Saga.",
            1 to "Read the Charter of the First Accord on the Town Hall Lectern, then report back to Chronicler Orin to trace the three lost Accord Seals.",
            2 to "Journey north into Whispering Woods. Delve Hollowroot Warren (or settle the Ancient Grove Shrine) to recover the Sylvan Accord Seal, then speak with Captain Lyra or Orin.",
            3 to "Travel south to Sunlit Coast. Raid Sunken Sea-Cavern (or Smuggler's Cove) and speak with Mariner Corin or Mirella to claim the Tidecaller Navigation Seal.",
            4 to "Venture east into Ironcrag Foothills. Defeat Grimjaw the Mithril-Breaker (or strike a highland accord with Chief Vane) to secure the Highland Stone-Heart.",
            5 to "Ascend into Ashen Caldera. Gather 2x Mithril Ingots & 2x Obsidian Shards (or slay Ignis the Cinder-Tyrant), then visit Hermit Smith Borin to temper the Reforged Anvil Core.",
            6 to "Return to Valenford Square with the Reforged Anvil Core. Pledge the Accord to one faction: Guild Compact (Mayor Aldric / Torin), Arcane Covenant (Alchemist Mira), or Frontier Charter (Captain Lyra / Chief Vane).",
            7 to "Enter the Haunted Ruins. Consult Scholar Veyra in the Sealed Scriptorium, penetrate the Pale Crown Catacombs, and vanquish Lord Marshal Vaelor to shatter the Citadel's outer bone-wards.",
            8 to "Storm the central Haunted Citadel (190, 190) bearing the Reforged Anvil Core and defeat Malakor the Lich Lord to seize the Shattered Pale Crown.",
            9 to "Return to Valenford to decide the Shattered Pale Crown's fate: shatter it on Torin's First Anvil, seal it with Healer Elara at the Sanctuary, or bind its power with Alchemist Mira.",
            99 to "The Reforged Accord stands complete. Your legend echoes across all six realms of Valenford.",
        ),
    ),

    // === ORIGINAL 3 CORE REGIONAL QUESTS ===
    QuestProgress(
        id = "fractured_anvil",
        title = "The Fractured Anvil",
        giver = "Master Torin",
        stage = 0,
        category = QuestCategory.SIDE_QUEST,
        region = BiomeId.IRONCRAG,
        summary = "Bandits in the Ironcrag Foothills hijacked a shipment of Dwarven Ember-Coal.",
        objectives = mapOf(
            0 to "Speak with Master Torin at the Valenford Guild Smithy.",
            1 to "Head east to Ironcrag Foothills to recover Dwarven Ember-Coal from Bandits, or parley with Chief Vane at the Stockade.",
            2 to "Return to Master Torin with the Ember-Coal, or deliver forged Iron blades to Vane.",
            99 to "Resolved the Ember-Coal crisis.",
        ),
    ),
    QuestProgress(
        id = "whispering_blight",
        title = "Shadows in Whispering Woods",
        giver = "Captain Lyra",
        stage = 0,
        category = QuestCategory.SIDE_QUEST,
        region = BiomeId.WOODS,
        summary = "A creeping blight twists the northern grove. Purify the shrine or claim its dark power.",
        objectives = mapOf(
            0 to "Speak with Ranger Captain Lyra near Valenford's North Gate.",
            1 to "Venture north into Whispering Woods and locate the Ancient Grove Shrine (190, 52).",
            2 to "Report your choice at the Shrine to Captain Lyra.",
            99 to "The Whispering Woods shrine has been settled.",
        ),
    ),
    QuestProgress(
        id = "mayors_ledger",
        title = "The Mayor's Missing Ledger",
        giver = "Mayor Aldric III",
        stage = 0,
        category = QuestCategory.SIDE_QUEST,
        region = BiomeId.RUINS,
        summary = "A tax ledger vanished into the Haunted Ruins to the southeast.",
        objectives = mapOf(
            0 to "Speak with Mayor Aldric in Valenford Town Hall.",
            1 to "Defeat the Lich Lord or search the Haunted Ruins in the southeast for the Sealed Tax Ledger.",
            2 to "Return the Sealed Tax Ledger to Mayor Aldric (or secretly trade it to Alchemist Mira).",
            99 to "The matter of the Valenford Tax Ledger is closed.",
        ),
    ),

    // === 13 NEW HARD-CODED LORE SIDE QUESTS ===
    QuestProgress(
        id = "hearth_and_grain",
        title = "Hearthbread for the Watch",
        giver = "Innkeeper Bramwell",
        stage = 0,
        category = QuestCategory.SIDE_QUEST,
        region = BiomeId.VALENFORD,
        summary = "Bramwell's tavern ovens are short-handed while winter chills the North Gate watch.",
        objectives = mapOf(
            0 to "Visit Innkeeper Bramwell inside The Hearthstone Tavern in Valenford Square.",
            1 to "Cook or bring 2x Hearthloaf Bread or Roasted Venison (try Bramwell's Cooking Hearth for +15% XP) and deliver them to Captain Lyra at the North Gate.",
            2 to "Return to Innkeeper Bramwell at The Hearthstone Tavern for your hearth-share reward.",
            99 to "The North Gate watch is fed and Bramwell's hearth burns bright.",
        ),
    ),
    QuestProgress(
        id = "tanners_craft",
        title = "Hides of the Meadow",
        giver = "Fenna the Tanner",
        stage = 0,
        category = QuestCategory.SIDE_QUEST,
        region = BiomeId.VALENFORD,
        summary = "Fenna needs quality hides and oak timber to outfit Valenford's scouts and settle an old iron-rivet debt with Torin.",
        objectives = mapOf(
            0 to "Speak with Fenna the Tanner inside Fenna's Leather & Loom Cottage on Valenford's west side.",
            1 to "Collect 4x Cured Hide and 2x Oak Timber (or craft leather gear at Fenna's Workshop Bench), then return to Fenna.",
            2 to "Deliver Fenna's finished leather apron bundle to Master Torin in the Guild Smithy, then inform Fenna.",
            99 to "Fenna's leatherwork guild debt is settled and Valenford scouts wear fresh cloaks.",
        ),
    ),
    QuestProgress(
        id = "bell_of_silverwind",
        title = "The Drowned Bridge Bell",
        giver = "Old Barnaby",
        stage = 0,
        category = QuestCategory.SIDE_QUEST,
        region = BiomeId.VALENFORD,
        summary = "Old Barnaby believes the bronze toll-bell from Valenford's collapsed mint bridge still lies beneath Silverwind Brook.",
        objectives = mapOf(
            0 to "Speak with Old Barnaby at his Angler Shack by Silverwind Brook in southwestern Valenford.",
            1 to "Cast your line in Silverwind Brook (catch 3 fish or haul up a sunken relic) until the bronze Silverwind Toll Bell catches on your hook.",
            2 to "Cross-check the Silverwind River-Bridge & Tariff Roll on the bookshelf inside Valenford Town Hall.",
            3 to "Bring the Silverwind Toll Bell and archive verification back to Old Barnaby.",
            99 to "The Drowned Bridge Bell hangs proudly over Barnaby's dock, confirming the Mint legend.",
        ),
        subGoal = 3,
    ),
    QuestProgress(
        id = "apprentice_reagents",
        title = "Moonleaf & Mortar",
        giver = "Alchemist Mira",
        stage = 0,
        category = QuestCategory.SIDE_QUEST,
        region = BiomeId.VALENFORD,
        summary = "Bitter taint creeps into Valenford's eastern spring; Mira needs Moonleaf draughts brewed at her laboratory table.",
        objectives = mapOf(
            0 to "Speak with Alchemist Mira inside Mira's Apothecary (SE Valenford Square).",
            1 to "Read Mira's Compendium on her shelf, gather 3x Moonleaf (Arcane Herb), and brew or carry 2x Healing or Mana Potions at her Alchemy Table.",
            2 to "Deliver the freshly brewed reagent draughts to Alchemist Mira.",
            99 to "Mira neutralized the eastern wellspring taint and shared her apothecary secrets.",
        ),
    ),
    QuestProgress(
        id = "sanctuary_vigil",
        title = "Lanterns Against the Dusk",
        giver = "Healer Elara",
        stage = 0,
        category = QuestCategory.SIDE_QUEST,
        region = BiomeId.VALENFORD,
        summary = "Healer Elara asks you to carry consecrated lantern oil to the Order's wandering healers along the outer roads.",
        objectives = mapOf(
            0 to "Speak with Healer Elara inside the Sanctuary of Light (SW Valenford Square).",
            1 to "Deliver Consecrated Oil to Wandering Healer Linnea along Valenford's western road (102, 186).",
            2 to "Carry the remaining Consecrated Oil north to Wandering Healer Galen in Whispering Woods (180, 228).",
            3 to "Return to Healer Elara inside Valenford's Sanctuary of Light.",
            99 to "The Order's highway lanterns burn steadily across the valley and northern woods.",
        ),
    ),
    QuestProgress(
        id = "chronicle_of_stones",
        title = "Echoes of the Six Waystones",
        giver = "Chronicler Orin",
        stage = 0,
        category = QuestCategory.SIDE_QUEST,
        region = BiomeId.VALENFORD,
        summary = "Chronicler Orin is compiling a new valley atlas and needs Waystone attunements and library transcriptions.",
        objectives = mapOf(
            0 to "Speak with Chronicler Orin inside Valenford Town Hall.",
            1 to "Attune at least 4 Waystones across the realms and read 3 lore bookshelves/lecterns anywhere in the realms.",
            2 to "Bring your completed cartography findings back to Chronicler Orin.",
            99 to "Orin inscribed your surveys into the Great Valenford Atlas.",
        ),
    ),
    QuestProgress(
        id = "timberwatch_wolf_bane",
        title = "Howls of Hollowroot",
        giver = "Watch-Scout Kaelen",
        stage = 0,
        category = QuestCategory.SIDE_QUEST,
        region = BiomeId.WOODS,
        summary = "Maddened timber wolves pour out of Hollowroot Warren under the alpha Fenris the Gloom-Fang.",
        objectives = mapOf(
            0 to "Visit Watch-Scout Kaelen inside Timberwatch Ranger Tower in NE Whispering Woods (296, 108).",
            1 to "Hunt 4 Timber Wolves/Bramble Drifters or slay Fenris the Gloom-Fang (82, 74) / raid Hollowroot Warren (96, 128).",
            2 to "Report the culled pack to Watch-Scout Kaelen at Timberwatch Tower.",
            99 to "The Timberwatch trails are clear of Fenris's blighted pack.",
        ),
        subGoal = 4,
    ),
    QuestProgress(
        id = "trapper_snare_line",
        title = "Furs & Fey-Dust",
        giver = "Trapper Yara",
        stage = 0,
        category = QuestCategory.SIDE_QUEST,
        region = BiomeId.WOODS,
        summary = "Trapper Yara wants proof of true woodland craft: a tamed companion at your side and hides or fey-dust.",
        objectives = mapOf(
            0 to "Speak with Trapper Yara at Whispering Brook Camp (186, 174).",
            1 to "Tame at least 1 wild creature companion and carry either 3x Cured Hide (Silken Snare reward) or 2x Fey Dust (Rune Tether reward).",
            2 to "Return to Trapper Yara to trade woodland lore and collect your ranger bounty.",
            99 to "Yara welcomed you among the free trappers of Whispering Brook.",
        ),
    ),
    QuestProgress(
        id = "smugglers_beacon",
        title = "Lanterns of Smuggler's Cove",
        giver = "Tide-Watch Mirella",
        stage = 0,
        category = QuestCategory.SIDE_QUEST,
        region = BiomeId.COAST,
        summary = "False red beacon lanterns draw merchant cutters onto the reefs near Smuggler's Cove and Sunken Sea-Cavern.",
        objectives = mapOf(
            0 to "Climb Cliffside Tidewatch Tower on eastern Sunlit Coast (292, 166) and speak with Tide-Watch Mirella.",
            1 to "Defeat Cove Smugglers or loot the hoard inside Sunken Sea-Cavern (64, 212) to seize the Smuggler Signal Cipher.",
            2 to "Deliver the Smuggler Signal Cipher to Tide-Watch Mirella (for Harbor Honor) or sell it quietly to Mariner Corin.",
            99 to "The Sunlit Coast beacon signals are safe once more.",
        ),
    ),
    QuestProgress(
        id = "durns_mithril_claim",
        title = "The Lost Claim of Ironcrag",
        giver = "Prospector Durn",
        stage = 0,
        category = QuestCategory.SIDE_QUEST,
        region = BiomeId.IRONCRAG,
        summary = "Stone golems and raiders drove Prospector Durn off his family's rich basalt vein north of Ironcrag Crossroads.",
        objectives = mapOf(
            0 to "Speak with Prospector Durn beside the Ironcrag Crossroads Anvil (194, 183).",
            1 to "Slay 3 Ironcrag Golems or Raiders on the northern ridge (or defeat Grimjaw) and smelt/bring 2x Iron Ingots.",
            2 to "Return to Prospector Durn with the reclaimed northern vein deed.",
            99 to "Durn's highland vein is humming again with open-air forge fire.",
        ),
        subGoal = 3,
    ),
    QuestProgress(
        id = "borins_obsidian_temper",
        title = "Trial of the Volcanic Anvil",
        giver = "Hermit Smith Borin",
        stage = 0,
        category = QuestCategory.SIDE_QUEST,
        region = BiomeId.CALDERA,
        summary = "Master Torin's old mentor challenges you to claim a Cinderheart Scale—or slay Ignis and bring volcanic obsidian—under Caldera heat.",
        objectives = mapOf(
            0 to "Seek out Hermit Smith Borin at the Caldera Forge Outpost (190, 182).",
            1 to "Deliver 1x Cinderheart Scale, OR defeat Ignis the Cinder-Tyrant (274, 88) and bring 2x Obsidian Shards.",
            2 to "Present the volcanic trophies to Hermit Smith Borin at his outpost anvil.",
            99 to "Borin acknowledged your mastery of volcanic tempering.",
        ),
    ),
    QuestProgress(
        id = "veyras_sealed_tomes",
        title = "Pages of the Fallen Arcanist",
        giver = "Scholar Veyra",
        stage = 0,
        category = QuestCategory.SIDE_QUEST,
        region = BiomeId.RUINS,
        summary = "Barricaded in the Haunted Ruins Scriptorium, Veyra seeks Malakor's pre-fall journals from the Pale Crown Catacombs.",
        objectives = mapOf(
            0 to "Speak with Scholar Veyra inside the Sealed Scriptorium in SW Haunted Ruins (92, 282).",
            1 to "Delve into the Pale Crown Catacombs (264, 112) or vanquish Risen Knights / Lord Marshal Vaelor to recover Malakor's Pre-Fall Journal.",
            2 to "Bring Malakor's Pre-Fall Journal back to Scholar Veyra.",
            99 to "Veyra preserved Malakor's true history and unlocked a hidden ward-scroll for you.",
        ),
    ),
    QuestProgress(
        id = "sanctums_of_the_six",
        title = "Vaults Beyond the Map",
        giver = "Chronicler Orin",
        stage = 0,
        category = QuestCategory.SIDE_QUEST,
        region = null,
        summary = "Old Accord architects hid secret sanctums off the frontier roads. Chart them with keen Cartography.",
        objectives = mapOf(
            0 to "Ask Chronicler Orin in Valenford Town Hall about hidden sanctums beyond the charted trails.",
            1 to "Discover at least 2 hidden Secret Sanctums across the frontier biomes (watch for Cartography Secret Sense clues).",
            2 to "Return to Chronicler Orin to register the hidden vaults in Valenford's master charter.",
            99 to "You mapped the forgotten Secret Sanctums of the Six Realms.",
        ),
    ),
).apply { addAll(MINOR_SITE_QUESTS) }

fun rollExpandedBountyContracts(
    existingIds: List<String> = emptyList(),
    defeatedElites: List<String> = emptyList(),
): MutableList<GuildContract> {
    val pool = listOf(
        GuildContract("bounty_wolves", "Cull Timber Wolves", ContractKind.HUNT, "wolf", "Timber / Coastal Wolves", 0, 4, 65, 20, 6, SkillId.TACTICS, 1.5),
        GuildContract("bounty_bandits", "Break Highway Raiders", ContractKind.HUNT, "bandit", "Ironcrag Bandits / Smugglers", 0, 4, 95, 28, 10, SkillId.SWORDSMANSHIP, 1.8),
        GuildContract("bounty_skeletons", "Purge Risen Knights", ContractKind.HUNT, "skeleton", "Haunted Ruins Undead", 0, 4, 135, 40, 12, SkillId.ARCHERY, 2.0),
        GuildContract("bounty_golems", "Crack Basalt Golems", ContractKind.HUNT, "golem", "Crag / Obsidian Golems", 0, 3, 145, 44, 14, SkillId.BLACKSMITHING, 2.0),
        GuildContract("bounty_drakes", "Drive Back Rim Drakes", ContractKind.HUNT, "ash_wyvern", "Wyverns & Tide Drakes", 0, 2, 165, 52, 15, SkillId.MAGERY, 2.1),
        GuildContract("bounty_sprites", "Prune Bramble Drifters", ContractKind.HUNT, "thorn_sprite", "Bramble Husk-Drifters", 0, 3, 85, 26, 8, SkillId.LUMBERJACKING, 1.7),
        GuildContract("bounty_trout", "Valenford Mess Hall Catch", ContractKind.FISH, "fish_trout", "Brook Trout (or any Fish)", 0, 4, 60, 18, 5, SkillId.FISHING, 1.6),
        GuildContract("bounty_snapper", "Harbor Tavern Fish Order", ContractKind.FISH, "fish_snapper", "Coastal & Reef Fish", 0, 3, 95, 28, 7, SkillId.FISHING, 1.8),
        GuildContract("bounty_moonbass", "Apothecary Moonscale Order", ContractKind.FISH, "fish_moonbass", "Tier II+ Fish Caught", 0, 3, 110, 32, 8, SkillId.ALCHEMY, 1.8),
        GuildContract("bounty_forge_ingots", "Garrison Armory Supply", ContractKind.CRAFT, "ingot", "Ingots Smelted / Items Forged", 0, 3, 85, 24, 8, SkillId.BLACKSMITHING, 1.7),
        GuildContract("bounty_field_brews", "Frontier Relief Tonics", ContractKind.CRAFT, "consumable", "Potions, Meals or Kits Crafted", 0, 3, 75, 22, 8, SkillId.COOKING, 1.6),
        GuildContract("bounty_hearth_feast", "Hearthstone Kitchen Order", ContractKind.CRAFT, "consumable", "Hearth Meals & Potions", 0, 4, 100, 30, 9, SkillId.COOKING, 1.9),
        GuildContract("bounty_guild_tailor", "Scout Cloak & Tackle Stock", ContractKind.CRAFT, "consumable", "Crafted Gear, Lures or Kits", 0, 3, 90, 26, 8, SkillId.TAILORING, 1.8),
    )
    val awakenedPool = buildAwakenedEliteBountyContracts(defeatedElites, existingIds)
    val awakenedPicked = awakenedPool.take(if (defeatedElites.size >= 3) 2 else 1)
    val regularCount = (4 - awakenedPicked.size).coerceAtLeast(2)
    val regularPicked = pool.sortedWith(
        compareBy<GuildContract> { if (it.id in existingIds) 1 else 0 }.thenBy { Random.nextDouble() }
    ).take(regularCount).map { it.copy(progress = 0, completed = false, claimed = false) }
    return (awakenedPicked + regularPicked).toMutableList()
}
