package com.example.game.data

import com.example.game.model.*

val RUMOR_ENTRIES: List<RumorEntry> = listOf(
    RumorEntry(
        id = "valenford_halls",
        title = "The Four Guildhalls of Valenford",
        category = RumorCategory.REALM_LORE,
        region = BiomeId.VALENFORD,
        sourceHint = "Ask Herald Rowan in Valenford Square",
        text = "Around Valenford Capital Plaza stand four stone halls: the Guild Smithy (NW, Master Torin & Master Anvil), Town Hall & Armory (NE, Mayor Aldric III), Sanctuary of Light (SW, Healer Elara), and Mira’s Apothecary (SE, Alchemist Mira). Captain Lyra keeps watch by the North Gate.",
    ),
    RumorEntry(
        id = "frontier_highways",
        title = "Highways Across the Six Realms",
        category = RumorCategory.REALM_LORE,
        region = null,
        sourceHint = "Ask Herald Rowan in Valenford Square",
        text = "Valenford’s three gates lead to the Whispering Woods (North), Ironcrag Foothills (East), and Sunlit Coast (South). Beyond them, Ironcrag North or the Woods NE trail climb into Ashen Caldera, while Ironcrag South or Coast East descend into the Haunted Ruins.",
    ),
    RumorEntry(
        id = "ironcrag_vane_pact",
        title = "Chief Vane’s Iron Stockade Deal",
        category = RumorCategory.QUEST_LEAD,
        region = BiomeId.IRONCRAG,
        questId = "fractured_anvil",
        sourceHint = "Ask Master Torin, Herald Rowan, or Chief Vane",
        text = "Bandit Chief Vane holds the walled stockade northeast of Ironcrag Crossroads (285, 136). Instead of slaying his raiders for the Dwarven Ember-Coal, travelers carrying 3 Iron Ingots can strike a lucrative pact with Vane—though Valenford’s smithing prices will climb.",
    ),
    RumorEntry(
        id = "woods_shrine_choice",
        title = "Two Fates of the Grove Shrine",
        category = RumorCategory.QUEST_LEAD,
        region = BiomeId.WOODS,
        questId = "whispering_blight",
        sourceHint = "Ask Captain Lyra or Wandering Healer Galen",
        text = "At the far northern clearing of Whispering Woods (190, 52) stands the Ancient Grove Shrine. Channeling Magery (15+) purifies it for Ranger Yew Heartwood; cleaving it instead yields Blighted Heartwood and an Obsidian Shard.",
    ),
    RumorEntry(
        id = "mira_ledger_interest",
        title = "Mira’s Quiet Offer for the Ledger",
        category = RumorCategory.QUEST_LEAD,
        region = BiomeId.VALENFORD,
        questId = "mayors_ledger",
        sourceHint = "Ask Alchemist Mira or Herald Rowan",
        text = "Alchemist Mira in SE Valenford secretly pays 320 gold, healing tonics, and permanent potion discounts if Mayor Aldric III’s Sealed Tax Ledger is brought to her instead of Town Hall.",
    ),
    RumorEntry(
        id = "lich_citadel_ledger",
        title = "The Lich Lord’s Sealed Vault",
        category = RumorCategory.QUEST_LEAD,
        region = BiomeId.RUINS,
        questId = "mayors_ledger",
        sourceHint = "Ask Mayor Aldric III, Herald Rowan, or Healer Soren",
        text = "Malakor the Lich Lord commands Risen Knights inside the walled Haunted Citadel at the center of the Haunted Ruins (190, 190). Defeating Malakor drops the Sealed Tax Ledger and opens access to the Lich Lord Treasury inside the keep.",
    ),
    RumorEntry(
        id = "smugglers_cove_stash",
        title = "Smuggler’s Cove & Pier Lockbox",
        category = RumorCategory.SECRET_LOOT,
        region = BiomeId.COAST,
        sourceHint = "Ask Mariner Corin at Sunlit Harbor or Healer Bram",
        text = "Follow the sandy western shore from Sunlit Harbor to Smuggler’s Cove (42, 252) to find a guarded Smuggler’s Strongbox. Another Mariner Lockbox sits at the far southern end of the wooden Harbor Pier (190, 324).",
    ),
    RumorEntry(
        id = "caldera_volcanic_anvil",
        title = "Borin’s Volcanic Anvil & Mithril Spires",
        category = RumorCategory.TRADE_CRAFT,
        region = BiomeId.CALDERA,
        sourceHint = "Ask Hermit Smith Borin, Master Torin, or Healer Lyssa",
        text = "Deep in the Ashen Caldera (190, 182), Hermit Smith Borin tends an outpost forge surrounded by Mithril Veins and Obsidian Spires. High Mining and Blacksmithing let artisans turn those ores into Masterwork end-game gear.",
    ),
    RumorEntry(
        id = "taming_lures_secrets",
        title = "Lures, Weakening & Multi-Skill Taming",
        category = RumorCategory.TRADE_CRAFT,
        region = BiomeId.VALENFORD,
        sourceHint = "Ask Alchemist Mira, Captain Lyra, Trapper Yara, or Mariner Corin",
        text = "Any non-human creature can be tamed with [T]. Rare beasts need special lures—Taming Treats, Silken Snares, Rune Tethers, Ember Lures, or Soul Seals—crafted anywhere via Field Craft or bought from Mira, Corin, Yara, and Vesper.",
    ),
    RumorEntry(
        id = "resurrection_corpse_rules",
        title = "Spirit Form, Waystones & Corpse Recovery",
        category = RumorCategory.REALM_LORE,
        region = null,
        sourceHint = "Ask Healer Elara or any Frontier Healer",
        text = "Fallen adventurers enter Spirit Form and drop their pack gold and unequipped items at a red Corpse marker. Touch any glowing Waystone Shrine, speak to any Healer, or return to Valenford to revive—then reclaim your corpse safely.",
    ),
    RumorEntry(
        id = "reputation_fame_ways",
        title = "Alignment, Reputation & Fame Tiers",
        category = RumorCategory.REALM_LORE,
        region = null,
        sourceHint = "Ask Herald Rowan, Mayor Aldric III, or Chief Vane",
        text = "Every NPC and creature is attackable. Slaying good townsfolk or spirit fauna lowers Reputation; neutral wildlife leaves it unchanged; defeating raiders and monsters raises honor. Quests, kills, and forging grow Fame from Utterly Unknown to Known Throughout All the Lands.",
    ),
    RumorEntry(
        id = "survival_brook_rest",
        title = "Living Off the Land & Well-Kept Bonus",
        category = RumorCategory.TRADE_CRAFT,
        region = BiomeId.VALENFORD,
        sourceHint = "Ask Herald Rowan, Trapper Yara, or Wandering Healer Linnea",
        text = "Drink near any brook, river, or freshwater spring in any realm for free water (north Silverwind River on the Coast is fresh too). Open Field Craft anywhere for tailoring, potions, lures, and campfire smelting, and visit outdoor anvils and frontier peddlers across the wilds.",
    ),
    RumorEntry(
        id = "old_forge_accord",
        title = "The Accord of the First Anvil",
        category = RumorCategory.REALM_LORE,
        region = BiomeId.VALENFORD,
        sourceHint = "Ask Chronicler Orin inside Valenford Town Hall",
        text = "Long before Chief Vane or Malakor’s fall, dwarven smiths of Ironcrag, grove wardens, and Silverwind arcanists swore the Accord over Torin’s ancestor-anvil—binding valley trade with Dwarven Ember-Coal, seasoned yew, and coastal salt-silver.",
    ),
    RumorEntry(
        id = "timberwatch_hollowroot",
        title = "Timberwatch & the Hollowroot Beast",
        category = RumorCategory.SECRET_LOOT,
        region = BiomeId.WOODS,
        sourceHint = "Ask Watch-Scout Kaelen in Timberwatch Tower or Captain Lyra",
        text = "Watch-Scout Kaelen holds Timberwatch Ranger Tower (296, 108) on the eastern woods ridge. His scouts warn that dark sap has driven a hulking Alpha into Hollowroot Warren (96, 128)—and speak of unmapped glades tucked northwest.",
    ),
    RumorEntry(
        id = "tidewatch_lighthouse_notes",
        title = "Tidewatch Signals & Sunken Sea-Cavern",
        category = RumorCategory.SECRET_LOOT,
        region = BiomeId.COAST,
        sourceHint = "Ask Tide-Watch Mirella in Cliffside Tidewatch Tower",
        text = "From Cliffside Tidewatch Tower (292, 166), Mirella logs smugglers’ lantern signals west along Smuggler’s Cove and beneath Sunken Sea-Cavern (64, 212). Old mariners whisper of a tide-carved cave hidden somewhere along the southern cliffs.",
    ),
    RumorEntry(
        id = "veyra_malakor_notes",
        title = "Veyra’s Notes on Malakor’s Fall",
        category = RumorCategory.REALM_LORE,
        region = BiomeId.RUINS,
        sourceHint = "Ask Scholar Veyra or Chronicler Orin",
        text = "Before Malakor claimed the Pale Crown, he was Valenford’s own High Arcanist. Scholar Veyra remains barricaded inside the Sealed Scriptorium (92, 282), trading alchemical supplies and piecing together the Pale Crown Catacombs (264, 112).",
    ),
    RumorEntry(
        id = "tavern_crown_and_bones",
        title = "Crown & Bones at the Hearthstone",
        category = RumorCategory.SECRET_LOOT,
        region = BiomeId.VALENFORD,
        sourceHint = "Ask Innkeeper Bramwell or Minstrel Barden inside Hearthstone Tavern",
        text = "Every dusk, Valenford's scouts gather around the emerald felt Crown & Bones table inside The Hearthstone Tavern. Rolling a double-six Crown Roll pays 2.5x, and Tavern-Rested or renowned (120+ Fame) players earn one lucky die re-roll each round!",
    ),
    RumorEntry(
        id = "minstrel_hearth_ballads",
        title = "Barden's Hearthside Ballads",
        category = RumorCategory.REALM_LORE,
        region = BiomeId.VALENFORD,
        sourceHint = "Ask Minstrel Barden inside The Hearthstone Tavern",
        text = "Minstrel Barden strums traveling lays beside Bramwell's fireplace from dusk till dawn. A 12g Hearthside Ballad (+12% Speed, +20% Stamina/MP Regen, +8% Skill XP for 6 minutes) is waived outright once you reach Renowned (+40 Reputation).",
    ),
    RumorEntry(
        id = "night_watch_restitution",
        title = "Watchman's Lanterns & Civic Restitution",
        category = RumorCategory.REALM_LORE,
        region = BiomeId.VALENFORD,
        sourceHint = "Speak with Watchman Merrick during night patrol",
        text = "Watchman Merrick carries a ward-lantern along Valenford's South Gate cobbles after dusk. Should a wanderer fall into ill repute with the town, paying a civic restitution fine to Merrick, Captain Lyra, or Mayor Aldric III clears their standing back to Neutral.",
    ),
    RumorEntry(
        id = "valenford_civic_honors",
        title = "Honors of the Valenford Charter",
        category = RumorCategory.REALM_LORE,
        region = BiomeId.VALENFORD,
        sourceHint = "Speak with Mayor Aldric III, Innkeeper Bramwell, or Watchman Merrick",
        text = "Honest service unlocks formal civic rank across town: Friend of the Watch (+10 Rep) earns complimentary inn stays and 5% trade favor, Chartered Warden (+40 Rep) waives minstrel fees with 12% favor, and Paragon of the Accord (+100 Rep) grants a 20% discount across Valenford!",
    ),
    RumorEntry(
        id = "valenford_seasonal_festivals",
        title = "The Four Festivals of Valenford",
        category = RumorCategory.REALM_LORE,
        region = BiomeId.VALENFORD,
        sourceHint = "Speak with Steward Aurelia beside the Central Square Pavilion",
        text = "Every seven days the valley turns a new season—Spring Blossom Fair, Summer Sunfire Tourney, Autumn Lantern Harvest, and Winter Frosthearth Feast. Visit Steward Aurelia or the Festival Pavilion in Valenford Square to claim a 12-minute seasonal blessing, Festival Ribbons, and limited keepsakes.",
    ),
    RumorEntry(
        id = "valenford_proving_grounds",
        title = "East Gate Proving Grounds & Arena Marks",
        category = RumorCategory.SECRET_LOOT,
        region = BiomeId.VALENFORD,
        sourceHint = "Speak with Arena Master Gareth east of the wall",
        text = "Just beyond Valenford's East Gate stands the sand-ringed Proving Grounds. Arena Master Gareth hosts Initiate (3 waves), Gladiator (5 waves), and Champion (7 waves) trials with ringside Arena Healers guaranteeing safe evacuation and generous Arena Marks.",
    ),
    RumorEntry(
        id = "astral_rift_obelisks",
        title = "Astral Rift Obelisks & Awakened Quarries",
        category = RumorCategory.SECRET_LOOT,
        region = null,
        sourceHint = "Inspect the Astral Rift Obelisk in Sanctuary Courtyard or Ruins Scriptorium",
        text = "Glowing violet Obelisks in Valenford's Sanctuary Courtyard (174, 203) and the Ruins Scriptorium yard (97, 282) open Mythic I–III boss rematches with selectable affixes. Bounty Board Awakened Hunts also wake apex Elites for Mythic Sigils.",
    ),
    RumorEntry(
        id = "valenford_camp_homestead",
        title = "Homestead Land Deeds & Frontier Estates",
        category = RumorCategory.TRADE_CRAFT,
        region = BiomeId.VALENFORD,
        sourceHint = "Speak with Mayor Aldric III in Town Hall or check Field Craft (Tinkering 25+)",
        text = "Acquire a sealed Homestead Land Deed—purchased for 100,000g+ from Mayor Aldric III in Town Hall or Field-Crafted at Tinkering 25+ from bulk timber, steel, hides, coal, and jade—and use it outdoors to claim a private 9×9 plot anywhere outside the 9 formal settlement exclusion zones.",
    ),
) + MINOR_SITE_RUMORS + HIDDEN_SPELL_RUMORS.map { r ->
    RumorEntry(
        id = r.rumorId,
        title = r.rumorTitle,
        category = RumorCategory.SECRET_LOOT,
        region = null,
        sourceHint = "Ask Scholars, Alchemists, Hermits, or Frontier Merchants",
        text = r.rumorText,
    )
}

val STARTER_RUMOR_IDS: List<String> = emptyList()

data class OpeningIntroContent(val heading: String, val paragraphs: List<String>)

val OPENING_VALENFORD_INTRO = OpeningIntroContent(
    heading = "The Hearth Fires of Valenford Grow Cold",
    paragraphs = listOf(
        "For three generations, the old guild accords kept Valenford’s crossroads alive—highland ore feeding town hearths, northern timber bracing harbor hulls, and ancient stones standing quiet watch at the edges of the valley.",
        "Now winter threatens and every outer road carries uneasy murmurs. Caravan wagons stall along the eastern crags, strange rot stains the northern groves, and old curses stir beyond the southern cliffs.",
        "Your ledger opens blank upon the flagstones of Valenford Square. Seek out the guildhalls, speak with townsfolk and watchers, and uncover the truth of these realms firsthand.",
    ),
)

val WORLD_CHRONICLE_ENTRIES: List<StoryChronicleEntry> = listOf(
    StoryChronicleEntry(
        id = "chronicle_accord",
        chapter = "Chapter I",
        title = "The Accord of the First Anvil",
        era = "Founding Era · 118 Years Past",
        region = BiomeId.VALENFORD,
        excerpt = "How four guilds and three highland clans bound the valley in iron, yew, and warded stone.",
        paragraphs = listOf(
            "When the first settlers raised Valenford’s square beside Silverwind Brook, winter raids and caldera tremors threatened to scatter every steading. It was Forgemaster Dunstan—Master Torin’s great-grandfather—who dragged an ironstone block from the eastern crags and struck the First Anvil.",
            "Over that anvil, Thane Dorak Stone-Heart pledged shipments of blue-burning Ember-Coal, Warden-Elder Elowen vowed the Silverwind Rangers would shelter the timber roads, Admiral Isolde Tidecaller sealed the harbor lantern compact, and Silverwind Collegium arcanists etched protective runes into the four guildhall lintels.",
        ),
    ),
    StoryChronicleEntry(
        id = "chronicle_caldera",
        chapter = "Chapter II",
        title = "The Sundering of Ashen Caldera",
        era = "The Ember Years · 42 Years Past",
        region = BiomeId.CALDERA,
        excerpt = "Volcanic fire swallowed the northern deep-mines—and forged Borin’s solitary vigil.",
        paragraphs = listOf(
            "Greed drove Guildmaster Roderic Mercer's mining syndic too deep beneath the northern peaks against Hermit Smith Borin's warnings. One autumn night, a shaft pierced a chamber of living magma; ash choked the sky for seven days, waking stone golems and driving ember-scaled drakes from the fissures.",
            "The upper passes were sealed, save for one stubborn smith. Borin, once Torin’s own mentor, refused to abandon the volcanic vents in 42 years of penance where mithril and obsidian still run hot enough to shape legendary blades.",
        ),
    ),
    StoryChronicleEntry(
        id = "chronicle_malakor",
        chapter = "Chapter III",
        title = "Malakor and the Pale Crown",
        era = "The Fracture · 14 Years Past",
        region = BiomeId.RUINS,
        excerpt = "Valenford’s foremost mage sought an edge against death—and left the southern citadel in bone and shadow.",
        paragraphs = listOf(
            "Arch-Arcanist Malakor once sat beside Mayor Aldric II—Mayor Aldric III's father, grandson of Bursar Aldric I—on the civic council. Fearing the valley’s wards were fading, he descended into the Pale Crown Catacombs seeking pre-Accord sorcery that could preserve life indefinitely.",
            "Instead, the Pale Crown hollowed his humanity. When his apprentices tried to seal the scriptorium above him, Malakor’s risen knights overran the southern citadel—turning a thriving garrison town into the Haunted Ruins. Only Scholar Veyra still lingers inside the barricaded Scriptorium to record what remains.",
        ),
    ),
    StoryChronicleEntry(
        id = "chronicle_blight",
        chapter = "Chapter IV",
        title = "Shadows Over Whispering Woods",
        era = "Recent Months",
        region = BiomeId.WOODS,
        excerpt = "Corrupted aether seeping north twists the Ancient Grove Shrine and maddens the pack.",
        paragraphs = listOf(
            "Within the last season, rangers along Whispering Brook noticed dark sap weeping from oak bark and wolves howling through midday sun. The root-lines connecting the valley’s old waystones appear to carry foul residue from the Ruins straight up toward the Ancient Grove Shrine.",
            "Captain Lyra holds Valenford’s North Gate to keep stray beasts off the square, while Watch-Scout Kaelen mans Timberwatch Tower alone—watching both the blighted hollow and the mountain smugglers’ pass.",
        ),
    ),
    StoryChronicleEntry(
        id = "chronicle_ironcrag",
        chapter = "Chapter V",
        title = "Chief Vane’s Highland Toll",
        era = "This Turn of the Season",
        region = BiomeId.IRONCRAG,
        excerpt = "An ambitious quartermaster turns desperate miners into a rival power along the eastern pass.",
        paragraphs = listOf(
            "When Mayor Aldric III raised tariffs to cover missing revenue and castle guards marched south without returning, quartermaster Vane broke away with half the eastern wagon escort. From a timber stockade in Ironcrag Foothills, he now holds Torin’s Dwarven Ember-Coal hostage.",
            "To Valenford’s smiths, Vane is a highwayman starving the forge. To prospectors struggling in the crags, he is a pragmatist offering coin and obsidian to anyone sharp enough to deal.",
        ),
    ),
    StoryChronicleEntry(
        id = "chronicle_crossroads",
        chapter = "Chapter VI",
        title = "Strangers at the Square",
        era = "Today · Day 1",
        region = null,
        excerpt = "Every guild looks to uncommitted hands as three crises converge at once.",
        paragraphs = listOf(
            "Torin needs ember-coal before his quench troughs go dry. Lyra needs eyes on the northern shrine before winter closes the trails. Mayor Aldric III—and quietly, Alchemist Mira—both watch the southeastern road for word of a vanished courier carrying Valenford’s Sealed Tax Ledger.",
            "Whether you uphold the old guilds, broker your own fortune with frontier outlaws, chart every hidden sanctum across the six realms, or master spells and beasts alike, your ledger begins empty in Valenford square.",
        ),
    ),
    StoryChronicleEntry(
        id = "chronicle_accord_reforged",
        chapter = "Chapter VII · Epilogue",
        title = "The Reforged Accord of Valenford",
        era = "A New Age · Recorded in Your Hand",
        region = BiomeId.VALENFORD,
        excerpt = "Three lost seals reunited, a volcanic anvil rekindled, and the Pale Crown settled at last.",
        paragraphs = listOf(
            "From Whispering Woods to the reefs of Sunlit Coast, from Ironcrag's basalt heights to Borin's magma forge, the three forgotten seals of the First Accord were reclaimed and tempered into a new Anvil Core.",
            "With Malakor the Lich Lord defeated inside the Haunted Citadel and the Shattered Pale Crown's fate decided in Valenford, the bells of Silverwind rang out across all six realms—marking the dawn of an era shaped by your choices.",
        ),
    ),
    StoryChronicleEntry(
        id = "chronicle_sunken_storm_log",
        chapter = "Sunken Scroll I",
        title = "Harbormaster's Storm Log",
        era = "Recovered from the Depths · 63 Years Past",
        region = BiomeId.COAST,
        excerpt = "Water-stained ink from the last watch of the Sunlit Coast lighthouse before the Great Squall.",
        paragraphs = listOf(
            "Three merchant barques under Commodore Barret of the Gilded Gale weighed anchor before dusk, ignoring the scarlet tide-lanterns. By midnight, whitecaps swallowed the lower quay and carried copper chests, astrolabes, and whole racks of iron tackle into the outer reef.",
            "Old mariners still swear that when rain lashes the coast, the reef currents roll those sunken lockboxes right back toward shallow casting rocks.",
        ),
        author = "Commodore Barret",
    ),
    StoryChronicleEntry(
        id = "chronicle_sunken_mint",
        chapter = "Sunken Scroll II",
        title = "Ledger of the Drowned Mint",
        era = "Recovered from the Depths · 94 Years Past",
        region = BiomeId.VALENFORD,
        excerpt = "An early guild bursar's tally of gold doubloons lost when the old stone river-bridge collapsed.",
        paragraphs = listOf(
            "Before Valenford raised its vaulted bank, early coin-strikes were ferried down Silverwind Brook by barge. During a spring melt, a swollen current snapped the towlines and sent four ironbound strongboxes tumbling into the silt.",
            "Even a century later, magnetized hooks and sharp-eyed river anglers still haul up Tarnished Valenford Doubloons gleaming beside mossy boulders.",
        ),
    ),
    StoryChronicleEntry(
        id = "chronicle_sunken_koi",
        chapter = "Sunken Scroll III",
        title = "Ballad of the Astral Koi",
        era = "Recovered from the Depths · Timeless Folk Verse",
        region = BiomeId.WOODS,
        excerpt = "An angler's verse describing luminescent fish that gather where moonlight meets ancient waystone springs.",
        paragraphs = listOf(
            "When dusk settles silver over Whispering Woods and the Ruins moat, the Astral Koi and Whisperfin Grayling rise from hidden aquifers fed by runic leylines.",
            "Only lures dusted with Moonleaf pollen or mithril starlight can tempt them from their mirrored sanctuaries—and those who land one earn the blessing of the tides.",
        ),
    ),
    StoryChronicleEntry(
        id = "chronicle_sunken_abyss",
        chapter = "Sunken Scroll IV",
        title = "Tidewatcher's Abyssal Warning",
        era = "Recovered from the Depths · 19 Years Past",
        region = BiomeId.RUINS,
        excerpt = "A sealed cautionary note warning anglers against ringing drowned bells hauled from haunted waters.",
        paragraphs = listOf(
            "Not everything resting beneath Valenford's waves sleeps peacefully. Barnacle-encrusted idols, wailing amphorae, and bronze ship-bells carried down with lost crews still hum with siren resonance.",
            "Anglers bearing Mithril or Astral rods can ward off their hex and turn abyssal omens into rare fortune—yet reckless casters may wake drowned shades along the shore.",
        ),
        author = "Tidewatcher Eamon",
    ),
    StoryChronicleEntry(
        id = "chronicle_vaelith",
        chapter = "Pre-Accord Legend",
        title = "Vaelith, Sovereign of the Outer Rift",
        era = "Pre-Accord Legend · Haunted Ruins Outer Rim",
        region = BiomeId.RUINS,
        excerpt = "Before the First Accord raised four guildhalls, the primordial Elder Void-Dragon Vaelith circled the Starfall limestone south of Silverwind Brook.",
        paragraphs = listOf(
            "Unlike Ashen Caldera's ash-wyverns, Vaelith was never hatched from mountain magma. Pre-Accord stargazers carved warnings of a winged void-drake drawn to places where Starfall glass pierced deep limestone.",
            "When Magister Caldris etched the First Accord lintels, those runes anchored the southern veil and drove Vaelith beyond the outer ridge. Fourteen years past, when Arch-Arcanist Malakor forced the Pale Crown onto his brow, the shock cracked the outer rim—allowing Vaelith to reclaim the ruins at (312, 292).",
        ),
    ),
) + MINOR_SITE_CHRONICLES

fun getOriginStoryBlurb(appearance: CharacterAppearance): OriginStoryBlurb {
    val charName = appearance.name.trim().ifEmpty { "Traveler" }
    return when (normalizeOriginToCurrent(appearance.origin)) {
        CharacterOrigin.WARRIOR -> OriginStoryBlurb(
            origin = "Warrior",
            hookTitle = "Sellsword of the Open Road",
            arrivalReason = "You rode into Valenford at dawn with tempered iron and hard-won grit—drawn by whispers of stalled caravans, bold outlaws on highland trails, and work waiting for steady steel.",
            summary = "Trained for shield-wall skirmishes, highway raids, and close-quarters endurance.",
            firstLead = "Step out into Valenford Square to hear what trouble presses the town.",
        )
        CharacterOrigin.CASTER -> OriginStoryBlurb(
            origin = "Caster",
            hookTitle = "Initiate of Shifting Aether",
            arrivalReason = "Arcane tremors along Silverwind Brook drew you down the valley road. Rumor speaks of fraying old wards beyond the frontier—and rare Moonleaf and forgotten spellcraft awaiting diligent study.",
            summary = "Adept in early spellcraft, mana recovery, and reading shifting aether across the valley.",
            firstLead = "Explore the square and beyond to uncover arcane lore and rare reagents.",
        )
        CharacterOrigin.CRAFTER -> OriginStoryBlurb(
            origin = "Crafter",
            hookTitle = "Journeyman of the Guild Hammer",
            arrivalReason = "Word of cold hearths and scarce metal brought your pack tools to Valenford plaza. With mountain passes unsettled and frontier anvils waiting, skilled hands can forge a name across the valley.",
            summary = "Proven hands at mining veins, smelting bars, tailoring hide, and tempering field gear.",
            firstLead = "Seek out local hearths and frontier veins to put your hammer and needle to work.",
        )
        CharacterOrigin.MERCHANT -> OriginStoryBlurb(
            origin = "Merchant",
            hookTitle = "Factor of the Valley Charter",
            arrivalReason = "Where scarcity rattles town councils, sharp traders find fortune. Carrying a healthy purse and keen Mercantile instincts, you entered Valenford as shifting shortages began reshaping every counter.",
            summary = "Sharp-eyed broker able to bend market swings, sway tough bargains, and bond beasts of burden.",
            firstLead = "Survey the town’s stalls and listen closely before choosing where to invest your coin.",
        )
        else -> {
            val pair = appearance.customSkills ?: (SkillId.SWORDSMANSHIP to SkillId.TAMING)
            val skillNames = "${getSkillDisplayName(pair.first)} & ${getSkillDisplayName(pair.second)}"
            OriginStoryBlurb(
                origin = "Custom",
                hookTitle = "Drifter of $skillNames",
                arrivalReason = "$charName arrived at Valenford’s flagstones beholden to no single guild—carrying hard-won instincts in $skillNames and an open road stretching toward every frontier gate.",
                summary = "Self-forged wanderer blending $skillNames to carve an independent path.",
                firstLead = "Take your bearings in Valenford Square and chart your own path.",
            )
        }
    }
}

data class QuestLocationHint(
    val patronLocation: String,
    val destinationHint: String,
    val relatedRumors: List<String>,
)

val QUEST_LOCATION_HINTS: Map<String, QuestLocationHint> = mapOf(
    "fractured_anvil" to QuestLocationHint(
        patronLocation = "Valenford Guild Smithy — NW Capital Plaza (181, 183)",
        destinationHint = "Exit Valenford via the East Gate to Ironcrag Foothills. Raiders patrol the roads and Stockade (285, 136).",
        relatedRumors = listOf("ironcrag_vane_pact", "caldera_volcanic_anvil"),
    ),
    "whispering_blight" to QuestLocationHint(
        patronLocation = "Valenford North Gate — Outdoors (189, 176)",
        destinationHint = "Travel north from Valenford into Whispering Woods, cross the Brook Bridge, and head straight north to the Ancient Shrine (190, 52).",
        relatedRumors = listOf("woods_shrine_choice", "timberwatch_hollowroot"),
    ),
    "mayors_ledger" to QuestLocationHint(
        patronLocation = "Valenford Town Hall & Armory — NE Capital Plaza (199, 183)",
        destinationHint = "Reach Haunted Ruins (South from Ironcrag or East from Sunlit Coast) and breach Malakor’s Citadel (190, 190).",
        relatedRumors = listOf("lich_citadel_ledger", "mira_ledger_interest", "veyra_malakor_notes"),
    ),
) + EXPANDED_QUEST_LOCATION_HINTS + MINOR_SITE_QUEST_HINTS

val NPC_DIRECTORY: List<NpcDirectoryEntry> = listOf(
    NpcDirectoryEntry(
        id = "npc_crier", name = "Herald Rowan", role = "Town Herald", zoneId = BiomeId.VALENFORD,
        location = "Valenford Capital Plaza",
        services = listOf("Rumors", "Realm Directions", "Field Advice"),
        notes = "Stands beside the central plaza brazier; shares city layout, highway routes, and rumors around town.",
    ),
    NpcDirectoryEntry(
        id = "npc_torin", name = "Master Torin", role = "Guild Blacksmith", zoneId = BiomeId.VALENFORD,
        location = "Valenford Guild Smithy (NW Plaza)",
        services = listOf("Forge Anvil", "Smith Supply Market", "Contract"),
        questTitle = "The Fractured Anvil",
        notes = "Sells basic ores, ingots, timber, rations, and taming treats; houses the Guild Master Anvil.",
    ),
    NpcDirectoryEntry(
        id = "npc_aldric", name = "Mayor Aldric III", role = "Town Mayor", zoneId = BiomeId.VALENFORD,
        location = "Valenford Town Hall & Armory (NE Plaza)",
        services = listOf("Armory & Provisions Market", "Contract"),
        questTitle = "The Mayor's Missing Ledger",
        notes = "Sells armor pieces, steel/yew materials, bandages, snares, and ember lures.",
    ),
    NpcDirectoryEntry(
        id = "npc_orin_archivist", name = "Chronicler Orin", role = "Guild Archivist", zoneId = BiomeId.VALENFORD,
        location = "Valenford Town Hall & Armory (NE Plaza)",
        services = listOf("Valley History", "Cartography Tips", "Rumors"),
        notes = "Tends Town Hall’s archive shelves and records valley history and frontier scout reports.",
    ),
    NpcDirectoryEntry(
        id = "npc_mira", name = "Alchemist Mira", role = "Master Alchemist", zoneId = BiomeId.VALENFORD,
        location = "Mira's Apothecary (SE Plaza)",
        services = listOf("Apothecary & Lures Market", "Spell Counsel"),
        notes = "Sells potions, jewelry, grimoires, and rare taming lures (Rune Tether, Ember Lure, Soul Seal).",
    ),
    NpcDirectoryEntry(
        id = "npc_healer_town", name = "Healer Elara", role = "Sanctuary Healer", zoneId = BiomeId.VALENFORD,
        location = "Sanctuary of Light (SW Plaza)",
        services = listOf("Free Healing", "Resurrection", "Sanctuary Font"),
        notes = "Automatically mends wounds nearby and revives fallen spirits inside the Sanctuary.",
    ),
    NpcDirectoryEntry(
        id = "npc_lyra", name = "Captain Lyra", role = "Ranger Captain", zoneId = BiomeId.VALENFORD,
        location = "Valenford North Gate",
        services = listOf("Contract", "Woodland & Taming Advice"),
        questTitle = "Shadows in Whispering Woods",
        notes = "Guards the North Road leading into Whispering Woods and tracks woodland activity.",
    ),
    NpcDirectoryEntry(
        id = "npc_bramwell", name = "Innkeeper Bramwell", role = "Tavern Keeper", zoneId = BiomeId.VALENFORD,
        location = "The Hearthstone Tavern (West Plaza)",
        services = listOf("Tavern Provisions", "Private Lodging (Free at +10 Rep)", "Crown & Bones Dice", "Town Rumors"),
        questTitle = "Hearthbread for the Watch",
        notes = "Runs Valenford's warm hearth-tavern, offering private lodging, spiced cider, Crown & Bones tables, and evening rumors.",
    ),
    NpcDirectoryEntry(
        id = "npc_barden_minstrel", name = "Minstrel Barden", role = "Tavern Balladeer", zoneId = BiomeId.VALENFORD,
        location = "The Hearthstone Tavern (By the Hearth)",
        services = listOf("Hearthside Ballad Buff (6m)", "Crown & Bones Dice", "Evening Rumors"),
        notes = "Performs stirring road ballads inside The Hearthstone Tavern—complimentary for Chartered Wardens (+40 Rep).",
    ),
    NpcDirectoryEntry(
        id = "npc_fenna", name = "Fenna the Tanner", role = "Master Leatherworker", zoneId = BiomeId.VALENFORD,
        location = "Fenna's Leather & Loom Cottage (West Gate)",
        services = listOf("Tannery Goods", "Workshop Bench (+15% XP)", "Craft Tips"),
        questTitle = "Hides of the Meadow",
        notes = "Crafts weatherproof cloaks, leather armor, saddlebags, and snares at her workshop cottage.",
    ),
    NpcDirectoryEntry(
        id = "npc_barnaby", name = "Old Barnaby", role = "Silverwind Veteran Angler", zoneId = BiomeId.VALENFORD,
        location = "Old Barnaby's Angler Shack (SW Brookside)",
        services = listOf("Angler Tackle Shop", "Tackle Bench (+15% XP)", "Fishing Lore"),
        questTitle = "The Drowned Bridge Bell",
        notes = "Keeps an angler's shack overlooking Silverwind Brook; trades rods, lures, and river legends.",
    ),
    NpcDirectoryEntry(
        id = "npc_merrick", name = "Watchman Merrick", role = "Valenford Gate Guard", zoneId = BiomeId.VALENFORD,
        location = "Valenford South & East Plaza Patrol",
        services = listOf("Night Lantern Patrol", "Civic Restitution", "Road Safety Reports", "Town Guidance"),
        notes = "Patrols the South Gate and Hearthstone Tavern lane by lanternlight after dusk and settles civic fines for wayward travelers.",
    ),
    NpcDirectoryEntry(
        id = "npc_aurelia_festival", name = "Steward Aurelia", role = "Festival Steward", zoneId = BiomeId.VALENFORD,
        location = "Valenford Central Square Pavilion",
        services = listOf("Seasonal Blessings (12m)", "Festival Stall", "Seasonal Keepsakes & Treats"),
        notes = "Oversees Spring, Summer, Autumn & Winter festivals in Valenford Square, granting seasonal buffs and trading keepsakes for Festival Ribbons or Gold.",
    ),
    NpcDirectoryEntry(
        id = "npc_gareth_arena", name = "Arena Master Gareth", role = "Proving Grounds Master", zoneId = BiomeId.VALENFORD,
        location = "East Gate Proving Grounds Ring",
        services = listOf("Initiate / Gladiator / Champion Trials", "Arena Marks", "Safe Ringside Healers"),
        notes = "Commands the East Gate fighting ring just outside Valenford's eastern wall, awarding Gold, Fame, and Arena Marks across multi-wave gauntlets.",
    ),
    NpcDirectoryEntry(
        id = "npc_yara_woods", name = "Trapper Yara", role = "Frontier Outfitter", zoneId = BiomeId.WOODS,
        location = "Whispering Woods Brook Camp",
        services = listOf("Armory & Provisions Market", "Woodland Survival Tips"),
        notes = "Camps beside Whispering Brook; trades pelts, timber, snares, rations, waterskins, and leather gear.",
    ),
    NpcDirectoryEntry(
        id = "npc_kaelen_woods", name = "Watch-Scout Kaelen", role = "Tower Ranger", zoneId = BiomeId.WOODS,
        location = "Timberwatch Ranger Tower (NE Woods)",
        services = listOf("Frontier Intel", "Woodland Lore", "Rumors"),
        notes = "Watches the northern forest trails and eastern mountain passes from Timberwatch Tower.",
    ),
    NpcDirectoryEntry(
        id = "npc_vane", name = "Chief Vane", role = "Bandit Chief", zoneId = BiomeId.IRONCRAG,
        location = "Ironcrag Bandit Stockade",
        services = listOf("Outlaw Parley", "Highland Rumors"),
        notes = "Ex-guild quartermaster holding a fortified highland stockade in Ironcrag Foothills.",
    ),
    NpcDirectoryEntry(
        id = "npc_durn_ironcrag", name = "Prospector Durn", role = "Highland Peddler", zoneId = BiomeId.IRONCRAG,
        location = "Ironcrag Crossroads Camp",
        services = listOf("Smith Supply Market", "Outdoor Anvil Nearby", "Mining Tips"),
        notes = "Trades ores, ingots, coal, rations, and taming treats beside the open-air Highland Camp Anvil.",
    ),
    NpcDirectoryEntry(
        id = "npc_corin", name = "Mariner Corin", role = "Harbor Merchant", zoneId = BiomeId.COAST,
        location = "Sunlit Harbor Chandlery (South Pier)",
        services = listOf("Armory & Supply Market", "Harbor Rumors"),
        notes = "Stocks frontier armor, rations, waterskins, snares, and taming lures along the harbor.",
    ),
    NpcDirectoryEntry(
        id = "npc_mirella_coast", name = "Tide-Watch Mirella", role = "Lighthouse Keeper", zoneId = BiomeId.COAST,
        location = "Cliffside Tidewatch Tower (East Coast)",
        services = listOf("Coastal Charts", "Smuggler Signals", "Rumors"),
        notes = "Keeps the eastern cliff beacon watching coastal coves, reefs, and approaches to the east.",
    ),
    NpcDirectoryEntry(
        id = "npc_borin", name = "Hermit Smith Borin", role = "Master Hermit Smith", zoneId = BiomeId.CALDERA,
        location = "Caldera Forge Outpost",
        services = listOf("Outpost Anvil", "Smith Supply Market", "High-Tier Lore"),
        notes = "Maintains a volcanic anvil steps away from rich Mithril Veins and Obsidian Spires; once taught Master Torin.",
    ),
    NpcDirectoryEntry(
        id = "npc_vesper_ruins", name = "Relic Peddler Vesper", role = "Wandering Apothecary", zoneId = BiomeId.RUINS,
        location = "Ruins North Watchfire",
        services = listOf("Apothecary & Lures Market", "Outdoor Anvil Nearby"),
        notes = "Camps near the northern ruins spring; sells potions, bandages, jewelry, and high-tier taming lures.",
    ),
    NpcDirectoryEntry(
        id = "npc_veyra_ruins", name = "Scholar Veyra", role = "Arcane Chronicler", zoneId = BiomeId.RUINS,
        location = "Scholar's Sealed Scriptorium (SW Ruins)",
        services = listOf("Apothecary & Grimoire Market", "Arcane Lore", "Magery Counsel"),
        notes = "Barricaded inside the ruins archive studying Malakor’s notebooks and high-tier reagent spellcraft.",
    ),
    NpcDirectoryEntry(
        id = "healers_frontier", name = "Order of Light Healers", role = "Wandering Healers", zoneId = BiomeId.VALENFORD,
        location = "Patrolling main roads across the realms",
        services = listOf("Free Healing Aura", "Resurrection"),
        notes = "Wandering healers mend wounds for free and restore fallen spirits along realm highways.",
    ),
) + MINOR_SITE_NPC_DIRECTORY

val REALM_LORE_ENTRIES: List<RealmLoreEntry> = listOf(
    RealmLoreEntry(
        id = BiomeId.VALENFORD, name = "Town of Valenford", danger = "Sanctuary · Heart of the Accord",
        routes = listOf("North Gate → Whispering Woods", "East Gate → Ironcrag Foothills", "South Gate → Sunlit Coast"),
        resources = listOf("Oak Trees", "Copper Veins", "Moonleaf Patches", "Silverwind Brook"),
        sites = listOf("Silverwind Old Millhouse Ruins", "Westfield Shepherd's Shack", "Mossbank Watchman's Lean-to"),
        description = "Founded over a century ago around the First Anvil, Valenford’s walled square still anchors valley trade—though dwindling shipments and frontier rumors keep the guilds on edge.",
    ),
    RealmLoreEntry(
        id = BiomeId.WOODS, name = "Whispering Woods", danger = "Tier I · Woodland Frontier",
        routes = listOf("South → Valenford", "East → Ironcrag Foothills", "Northeast Pass → Ashen Caldera"),
        resources = listOf("Oak & Yew Trees", "Moonleaf Herbs", "Whispering Brook"),
        sites = listOf("Timberwatch Ranger Tower", "Hollowroot Warren", "Fernhollow Woodsman's Hut", "Sylvan Waystone Ruin", "Briarbrook Trapper's Shack"),
        description = "Old-growth woodland along Whispering Brook where rangers keep watch from Timberwatch Tower while strange blight seeps through the deeper thickets.",
    ),
    RealmLoreEntry(
        id = BiomeId.IRONCRAG, name = "Ironcrag Foothills", danger = "Tier II · Highland Mines",
        routes = listOf("West → Valenford", "Northwest → Whispering Woods", "North → Ashen Caldera", "South → Haunted Ruins"),
        resources = listOf("Copper, Iron & Mithril Veins", "Crossroads & Ridge Springs"),
        sites = listOf("Eastern Watchtower Garrison", "Collapsed Mithril Mineshaft", "Old Assay Office Shack", "Golem-Shattered Quarry Ruin"),
        description = "Craggy mineral ridge that once fed every forge in the Accord. Outlaw tolls and stone golems test prospectors along its windswept passes.",
    ),
    RealmLoreEntry(
        id = BiomeId.COAST, name = "Sunlit Coast", danger = "Tier I · Maritime Trade & Coves",
        routes = listOf("North → Valenford", "East → Haunted Ruins"),
        resources = listOf("Coastal Oaks", "Moonleaf Herbs", "Silverwind River"),
        sites = listOf("Sunlit Harbor Chandlery", "Cliffside Tidewatch Tower", "Sunken Sea-Cavern", "Driftwood Fisher's Hut", "Sunken Sea-Chapel Ruin"),
        description = "Wind-swept southern harbor where Silverwind Brook meets the bay, bordered by smuggling coves, sea caves, and a steep eastern cliff road.",
    ),
    RealmLoreEntry(
        id = BiomeId.CALDERA, name = "Ashen Caldera", danger = "Tier III · Volcanic Peaks",
        routes = listOf("South → Ironcrag Foothills", "West → Whispering Woods"),
        resources = listOf("Mithril Veins", "Obsidian Spires", "Caldera Oasis Spring"),
        sites = listOf("Caldera Forge Outpost", "Magma-Vein Sanctum", "Cinder-Scout's Refuge Hut", "Sunken Dwarven Crucible Ruin"),
        description = "Scarred volcanic basin left by deep-mine eruptions decades ago. Scorchwing Drakes and Obsidian Golems stalk ridges rich in pure Mithril and Obsidian.",
    ),
    RealmLoreEntry(
        id = BiomeId.RUINS, name = "Haunted Ruins", danger = "Tier IV · Lich Stronghold",
        routes = listOf("North → Ironcrag Foothills", "West → Sunlit Coast"),
        resources = listOf("Obsidian Spires", "Mithril Veins", "Ruins Springs"),
        sites = listOf("Scholar's Sealed Scriptorium", "Pale Crown Catacombs", "Haunted Citadel", "Warden's Overrun Watch-Shack", "Bell-Keeper's Shattered Chapel", "Shattered Arcanist's Study"),
        description = "Once Valenford’s southern arcane ward-keep, now fallen into bone and shadow where risen knights patrol shattered flagstones.",
    ),
)

val GAME_HANDBOOK_SECTIONS: List<HandbookSection> = listOf(
    HandbookSection(
        id = "controls_combat",
        title = "Movement & Combat Techniques",
        summary = "Responsive real-time melee, shielding, dodging, and arcane casting.",
        bullets = listOf(
            HandbookBullet("Move & Aim", "Use the left thumbstick or tap on the terrain to walk. Pinch or use camera buttons to zoom or rotate."),
            HandbookBullet("Quick Strike & Power", "Tap Strike for a fast swing or bow shot; tap Power to unleash a heavy Power Strike (stamina cost)."),
            HandbookBullet("Arcane Spells", "Tap Cast to invoke your active spell from the Grimoire, or research rarer spells using reagents and mastery."),
            HandbookBullet("Dodge, Block & Interact", "Tap Dodge to roll through telegraphed red enemy windups, hold Block to raise your shield, and tap Context Interact to talk, harvest, enter dungeons, or dig treasure."),
        ),
    ),
    HandbookSection(
        id = "dungeons_cartography",
        title = "Dungeons, Secret Areas & Cartography",
        summary = "Delve instanced caverns & watchtowers across all frontier biomes and train passive Cartography.",
        bullets = listOf(
            HandbookBullet("Passive Cartography", "Clearing Fog of War, charting landmarks, entering dungeons, and unearthing hidden shrines passively trains Cartography (0–100)."),
            HandbookBullet("Cartography Perks", "Higher Cartography widens your map reveal radius, grants passive Secret Sense near hidden areas, and improves Treasure Map & exploration event finds."),
            HandbookBullet("Dungeons & Watchtowers", "All five frontier realms contain enterable watchtowers, multi-room caverns/crypts with interior bosses & veins, and secret sanctums hidden off the beaten road."),
            HandbookBullet("Treasure Maps", "Use a Weathered Treasure Map from your pack to mark a golden X on your Atlas, then walk to the spot and tap Interact to dig scaled relics."),
        ),
    ),
    HandbookSection(
        id = "gathering_forging",
        title = "Field Craft, Gathering & Wilderness Anvils",
        summary = "Live completely off the land with camp crafting or visit anvils across every frontier.",
        bullets = listOf(
            HandbookBullet("Field Craft Anywhere", "Open Craft anywhere in the wild to sew Tailoring/Woodcraft gear, smelt Copper & Iron over campfires, and craft bandages, potions, rations, waterskins, and taming lures."),
            HandbookBullet("Wilderness Anvils", "Heavy Blacksmithing and Steel/Mithril alloys work at Torin’s Anvil (Valenford) as well as outdoor anvils at Ironcrag Crossroads, Sunlit Harbor Pier, Ruins North, and Borin’s Caldera Outpost."),
            HandbookBullet("Frontier Traders", "Train Mercantile and trade loot without entering town via Trapper Yara (Woods), Prospector Durn (Ironcrag), Mariner Corin (Coast), Hermit Borin (Caldera), and Peddler Vesper (Ruins)."),
            HandbookBullet("Sustainable Harvesting", "Clear-cutting groves or strip-mining one ridge slows nearby regrowth dramatically. Rotate across biomes so trees and veins recover cleanly."),
        ),
    ),
    HandbookSection(
        id = "skills_mastery",
        title = "Skills, Progression & Tracked Bar",
        summary = "All 19 skills level dynamically from 0.0 to 100.0 through action—no town trainers required.",
        bullets = listOf(
            HandbookBullet("Use-Based Growth", "Swinging blades trains Swordsmanship & Tactics; blocking trains Parrying; casting trains Magery; trading trains Mercantile; exploring trains Cartography; casting into deep water trains Fishing."),
            HandbookBullet("Fishing & Cross-Skill Gear", "Stand beside any river, lake, spring, or coast with 6+ nearby water tiles and tap Fish to cast and reel bites. Craft Angler Rods and lures for higher-tier fish, Treasure Maps, sunken relics, and rare aquatic foes."),
            HandbookBullet("HUD Skill Tracker", "Pin any skill in the Character sheet to monitor its live progress bar directly on your HUD."),
            HandbookBullet("Skill Synergies", "Higher skills unlock higher-tier materials, harder-to-tame beasts, rarer quality crafting, and richer treasure discoveries."),
        ),
    ),
    HandbookSection(
        id = "taming_companions",
        title = "Beastcraft, Taming & Companions",
        summary = "Every non-human creature across all realms can be tamed as a loyal companion.",
        bullets = listOf(
            HandbookBullet("How to Tame", "Stand beside a wild animal or fantastical creature and tap Tame. Humanoids cannot be tamed."),
            HandbookBullet("Requirements & Lures", "Starter wildlife needs only basic Taming; rarer beasts require supplemental skills, weakening their HP first, or carrying lures crafted in Field Craft or bought from traders."),
            HandbookBullet("Summoned Pet XP & Leveling", "While summoned, your active pet earns a share of your skill XP gains. Reaching 100 XP levels up the pet, boosting both its combat abilities and the passive bonus it grants you—but stabling, swapping pets, or dying resets unbanked XP toward the next level."),
            HandbookBullet("Repeat Taming & Bestiary", "Re-taming a species you already own rolls bonus stats on that pet. Open Companions to inspect your Bestiary, view pet levels/bonuses, or switch active companions."),
        ),
    ),
    HandbookSection(
        id = "survival_death",
        title = "Survival Needs, Waystones & Death",
        summary = "Sustain yourself indefinitely outdoors and revive cleanly anywhere if defeated.",
        bullets = listOf(
            HandbookBullet("Wild Water & Well-Kept Buff", "Use Drink beside brooks, Silverwind River, or springs in Ironcrag, Caldera, and Ruins to drink free water and refill a waterskin. Staying >60% Hunger/Water/Rest grants speed and regen bonuses."),
            HandbookBullet("Camp Supplies & Spirit Revival", "Use Rest away from enemies (short cooldown). Indoors or in Valenford takes 1 Food (or 8g); Campfires, Shrines, and Waystones take 1 Food; rough wilderness camping requires 1 Food + 1 Kindling (Survival 60+ forages kindling freely). At 0 HP you become a Spirit—touch any Waystone Shrine or Wandering Healer to revive."),
            HandbookBullet("Corpse Recovery", "Open your Atlas to spot your red Corpse marker across realms and interact over it to reclaim all dropped goods."),
        ),
    ),
    HandbookSection(
        id = "reputation_fame",
        title = "Alignment, Reputation, Fame & Markets",
        summary = "Every soul in the valley remembers your deeds—and prices shift with world events.",
        bullets = listOf(
            HandbookBullet("Attack Anyone", "Every NPC and creature is attackable. Slaying good citizens/spirits lowers Reputation; neutral beasts have no effect; slaying raiders/monsters earns honor."),
            HandbookBullet("Fame Scale", "Kills, quests, and forging grow Fame from Utterly Unknown through 8 tiers to Known Throughout All the Lands."),
            HandbookBullet("Living Market", "World events and quest choices shift supply & demand (0.6x–1.8x). Watch prices before unloading crafted stock at town or frontier peddlers."),
        ),
    ),
)
