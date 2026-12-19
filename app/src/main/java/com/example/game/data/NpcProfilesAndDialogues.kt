package com.example.game.data

import com.example.game.model.*
import kotlin.random.Random

val NPC_PROFILES: Map<String, NpcProfile> = mapOf(
    "npc_crier" to NpcProfile(
        id = "npc_crier",
        title = "Voice of the Plaza",
        faction = "Valenford Civic Council",
        dispositionNote = "Quick-tongued, observant, always half-listening to caravan gossip.",
        mannerism = "Adjusts his rolled proclamation parchment and scans every approaching traveler.",
        gender = CharacterGender.MALE,
        hairStyle = HairStyle.SWEPT,
        facialHair = FacialHairStyle.NONE,
        chestArchetype = ItemArchetype.TUNIC,
        chestMaterial = MaterialId.LEATHER,
        chestTrim = TrimStyle.GOLD,
        headArchetype = ItemArchetype.CAP,
        headMaterial = MaterialId.LEATHER,
        headDye = "#9b7128",
        headTrim = TrimStyle.GOLD,
        cloakColor = "#6d4b18",
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "Hear ye! Coal shortage hits the Guild Smithy!",
                "North Gate to Woods, East to Ironcrag, South to the Coast!",
                "Keep your waterskin full and your map keen!",
            ),
            night = listOf(
                "Braziers lit till dawn—watch the gates after dusk!",
                "Quiet square tonight... though wolves howl north.",
            ),
            questHook = listOf("Have a word with Torin or Mayor Aldric if you want coin!"),
        ),
    ),
    "npc_torin" to NpcProfile(
        id = "npc_torin",
        title = "Master of the First Anvil",
        faction = "Guild of the First Anvil",
        dispositionNote = "Blunt, proud of honest steel, slow to forget broken bargains.",
        mannerism = "Tests the heft of a soot-darkened hammer against his scarred palm.",
        gender = CharacterGender.MALE,
        hairStyle = HairStyle.SHORT,
        facialHair = FacialHairStyle.BRAIDED_BEARD,
        chestArchetype = ItemArchetype.HAUBERK,
        chestMaterial = MaterialId.IRON,
        chestTrim = TrimStyle.BRASS,
        cloakColor = "#4c2c1b",
        weaponArchetype = ItemArchetype.BATTLEAXE,
        weaponMaterial = MaterialId.IRON,
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "Cold slag and thin coal... I need dwarven ember-stock.",
                "Good steel sings when quenched right.",
                "Use the guild anvil whenever your hammer arm is steady.",
            ),
            night = listOf("Forge fires never sleep when steel needs tempering."),
            questHook = listOf("Still waiting on word from the Ironcrag coal road..."),
        ),
    ),
    "npc_aldric" to NpcProfile(
        id = "npc_aldric",
        title = "Mayor of Valenford",
        faction = "Valenford Civic Council",
        dispositionNote = "Burdened by dwindling coffers, torn between law and survival.",
        mannerism = "Fingers a heavy brass signet beside stacks of unsealed tax writs.",
        gender = CharacterGender.MALE,
        hairStyle = HairStyle.SWEPT,
        facialHair = FacialHairStyle.GOATEE,
        chestArchetype = ItemArchetype.PLATE,
        chestMaterial = MaterialId.STEEL,
        chestTrim = TrimStyle.GOLD,
        headArchetype = ItemArchetype.CAP,
        headMaterial = MaterialId.STEEL,
        headDye = "#2b3d63",
        headTrim = TrimStyle.GOLD,
        cloakColor = "#25395e",
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "Every caravan late from the east drains the treasury further.",
                "Law and sturdy armor keep this valley standing.",
            ),
            night = listOf("Lantern oil costs double what it did last spring..."),
            questHook = listOf("A courier lost our tax ledger down in the Haunted Ruins..."),
        ),
    ),
    "npc_orin_archivist" to NpcProfile(
        id = "npc_orin_archivist",
        title = "Keeper of the Accord",
        faction = "Valenford Civic Council",
        dispositionNote = "Gentle scholar fascinated by maps, charters, and forgotten ruins.",
        mannerism = "Traces inked valley routes along a weathered parchment scroll.",
        gender = CharacterGender.MALE,
        hairStyle = HairStyle.SWEPT,
        facialHair = FacialHairStyle.GOATEE,
        chestArchetype = ItemArchetype.TUNIC,
        chestMaterial = MaterialId.OAK,
        chestTrim = TrimStyle.GOLD,
        cloakColor = "#3e335c",
        offhandArchetype = ItemArchetype.GRIMOIRE,
        offhandMaterial = MaterialId.YEW,
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "Every road in this valley still remembers the First Accord.",
                "Chart new hills—maps hold more truth than rumors.",
            ),
            night = listOf("Candlelight and old charters keep good company."),
        ),
    ),
    "npc_mira" to NpcProfile(
        id = "npc_mira",
        title = "Mistress of Tinctures",
        faction = "Silverwind Collegium",
        dispositionNote = "Silky-voiced pragmatist who prizes secrets above council etiquette.",
        mannerism = "Swirls a violet vial gently against the lantern glow.",
        gender = CharacterGender.FEMALE,
        hairStyle = HairStyle.LONG,
        facialHair = FacialHairStyle.NONE,
        chestArchetype = ItemArchetype.TUNIC,
        chestMaterial = MaterialId.LEATHER,
        chestTrim = TrimStyle.GOLD,
        cloakColor = "#4c265e",
        offhandArchetype = ItemArchetype.GRIMOIRE,
        offhandMaterial = MaterialId.OBSIDIAN,
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "Fresh Moonleaf, rune tethers, and quiet truths inside.",
                "Aldric frets over paper while beasts prowl the roads.",
            ),
            night = listOf("Night-brewed tonics settle sharper than morning draughts."),
            questHook = listOf("Should you find a certain ledger in the ruins... see me first."),
        ),
    ),
    "npc_healer_town" to NpcProfile(
        id = "npc_healer_town",
        title = "Keeper of the Sanctuary",
        faction = "Order of Light",
        dispositionNote = "Calm, steadfast, unshakable even before wounded spirits.",
        mannerism = "Holds a warm silvered oak staff beside the Sanctuary font.",
        gender = CharacterGender.FEMALE,
        hairStyle = HairStyle.LONG,
        facialHair = FacialHairStyle.NONE,
        chestArchetype = ItemArchetype.TUNIC,
        chestMaterial = MaterialId.YEW,
        chestTrim = TrimStyle.AZURE,
        cloakColor = "#cbd5e1",
        weaponArchetype = ItemArchetype.WARSTAFF,
        weaponMaterial = MaterialId.YEW,
        ambientBarks = NpcAmbientBarks(
            day = listOf("Step near the font—light mends both body and spirit."),
            night = listOf("The Sanctuary lamps stay lit for every wandering soul."),
        ),
    ),
    "npc_lyra" to NpcProfile(
        id = "npc_lyra",
        title = "Captain of the North Gate",
        faction = "Silverwind Rangers",
        dispositionNote = "Vigilant, crisp, deeply protective of the northern woods.",
        mannerism = "Scans the northern treeline with one gloved hand on her hilt.",
        gender = CharacterGender.FEMALE,
        hairStyle = HairStyle.PONYTAIL,
        facialHair = FacialHairStyle.NONE,
        chestArchetype = ItemArchetype.JERKIN,
        chestMaterial = MaterialId.LEATHER,
        chestTrim = TrimStyle.BRASS,
        headArchetype = ItemArchetype.HOOD,
        headMaterial = MaterialId.LEATHER,
        headDye = "#254f34",
        cloakColor = "#1f472d",
        weaponArchetype = ItemArchetype.SHORTSWORD,
        weaponMaterial = MaterialId.STEEL,
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "Eyes sharp on the North Road—wolves grow bolder by the hour.",
                "Stay near Whispering Brook if you need clean water.",
            ),
            night = listOf("Hear that howling? Even Timberwatch stays on double watch."),
            questHook = listOf("The northern Grove Shrine needs someone steady right now."),
        ),
    ),
    "npc_bramwell" to NpcProfile(
        id = "npc_bramwell",
        title = "Master of the Hearthstone",
        faction = "Free Road Guild",
        dispositionNote = "Booming laugh, generous ladle, keeps an ear on every caravan road.",
        mannerism = "Wipes a warm stoneware mug with a flour-dusted linen apron.",
        gender = CharacterGender.MALE,
        hairStyle = HairStyle.SHORT,
        facialHair = FacialHairStyle.SHORT_BEARD,
        chestArchetype = ItemArchetype.TUNIC,
        chestMaterial = MaterialId.LEATHER,
        chestTrim = TrimStyle.GOLD,
        cloakColor = "#713f12",
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "Fresh hearthloaves and spiced cider at The Hearthstone!",
                "Cook on my fireplace anytime—warms the bones and sharpens your craft!",
            ),
            night = listOf(
                "Come in from the night air—hearth fire's roaring till dawn!",
                "Hot stew beats cold trail rations every night of the week.",
            ),
            questHook = listOf("Captain Lyra's North Gate watch could use hot provisions!"),
        ),
    ),
    "npc_barden_minstrel" to NpcProfile(
        id = "npc_barden_minstrel",
        title = "Hearthstone Balladeer",
        faction = "Free Road Guild",
        dispositionNote = "Quick-witted lute player who turns frontier deeds and dice-table upsets into song.",
        mannerism = "Tunes a silver-pegged lute beside the crackling tavern fireplace.",
        gender = CharacterGender.MALE,
        hairStyle = HairStyle.SWEPT,
        facialHair = FacialHairStyle.GOATEE,
        chestArchetype = ItemArchetype.TUNIC,
        chestMaterial = MaterialId.LEATHER,
        chestTrim = TrimStyle.GOLD,
        headArchetype = ItemArchetype.CAP,
        headMaterial = MaterialId.LEATHER,
        headDye = "#6d28d9",
        headTrim = TrimStyle.GOLD,
        cloakColor = "#4c1d95",
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "Tuning fresh strings for tonight's Hearthstone crowd—care for a travel ballad?",
                "Every hero deserves a chorus before marching back into the mist.",
            ),
            night = listOf(
                "Come gather round the fire! A stirring ballad keeps fatigue off any road.",
                "Dice are rolling at the green felt table—and the lute's warm for a song!",
            ),
        ),
    ),
    "npc_fenna" to NpcProfile(
        id = "npc_fenna",
        title = "Valenford Master Tanner",
        faction = "Guild of the First Anvil",
        dispositionNote = "Brisk, perfectionist craftswoman who values durable stitching over ornament.",
        mannerism = "Tests the supple stretch of a newly oiled leather cloak seam.",
        gender = CharacterGender.FEMALE,
        hairStyle = HairStyle.PONYTAIL,
        facialHair = FacialHairStyle.NONE,
        chestArchetype = ItemArchetype.JERKIN,
        chestMaterial = MaterialId.LEATHER,
        chestTrim = TrimStyle.BRASS,
        cloakColor = "#7c2d12",
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "Good cloaks stop blizzards better than bravado!",
                "My Loom Bench is open if you've leather or snares to craft.",
            ),
            night = listOf("Wax pots stay warm past dusk when scouts need fresh straps."),
            questHook = listOf("Could use four clean Cured Hides to settle Torin's rivet ledger!"),
        ),
    ),
    "npc_barnaby" to NpcProfile(
        id = "npc_barnaby",
        title = "Silverwind Veteran Angler",
        faction = "Sunlit Mariners Guild",
        dispositionNote = "Weathered, twinkly-eyed storyteller who knows every eddy from brook to reef.",
        mannerism = "Ties a feathered spinner fly with calloused, nimble fingers.",
        gender = CharacterGender.MALE,
        hairStyle = HairStyle.SHORT,
        facialHair = FacialHairStyle.BRAIDED_BEARD,
        chestArchetype = ItemArchetype.TUNIC,
        chestMaterial = MaterialId.LEATHER,
        chestTrim = TrimStyle.AZURE,
        headArchetype = ItemArchetype.CAP,
        headMaterial = MaterialId.LEATHER,
        headDye = "#1e40af",
        headTrim = TrimStyle.BRASS,
        cloakColor = "#1e3a8a",
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "Trout are rising down along Silverwind Brook!",
                "Rain brings the big ones up—stock your lures before the clouds break!",
            ),
            night = listOf("Moonscale Bass wake when silver light hits the water."),
            questHook = listOf("Ever hear tell of the Drowned Bridge Bell beneath Silverwind Brook?"),
        ),
    ),
    "npc_merrick" to NpcProfile(
        id = "npc_merrick",
        title = "South Gate Watchman",
        faction = "Valenford Civic Council",
        dispositionNote = "Steady, neighborly sentry who knows every house and highway around town.",
        mannerism = "Rests a gauntleted hand on his iron pommel while greeting passersby.",
        gender = CharacterGender.MALE,
        hairStyle = HairStyle.SHORT,
        facialHair = FacialHairStyle.GOATEE,
        chestArchetype = ItemArchetype.HAUBERK,
        chestMaterial = MaterialId.IRON,
        chestTrim = TrimStyle.BRASS,
        headArchetype = ItemArchetype.CAP,
        headMaterial = MaterialId.IRON,
        headDye = "#334155",
        cloakColor = "#1e293b",
        weaponArchetype = ItemArchetype.SHORTSWORD,
        weaponMaterial = MaterialId.IRON,
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "Hearthstone Tavern right outside the South Gate—warm food inside!",
                "Fenna's Cottage sits past the West Gate; Barnaby's Shack down by the brook.",
            ),
            night = listOf(
                "South Gate's secure—stay close to the braziers after dusk!",
                "Quiet watch tonight... smells like hearth pie from Bramwell's chimney.",
            ),
        ),
    ),
    "npc_yara_woods" to NpcProfile(
        id = "npc_yara_woods",
        title = "Brookside Outfitter",
        faction = "Silverwind Rangers",
        dispositionNote = "Cheerfully self-reliant woodsman who prefers pines to stone walls.",
        mannerism = "Checks the tension on a bundled snare cord by her campfire.",
        gender = CharacterGender.FEMALE,
        hairStyle = HairStyle.PONYTAIL,
        facialHair = FacialHairStyle.NONE,
        chestArchetype = ItemArchetype.JERKIN,
        chestMaterial = MaterialId.LEATHER,
        chestTrim = TrimStyle.BRASS,
        headArchetype = ItemArchetype.HOOD,
        headMaterial = MaterialId.LEATHER,
        headDye = "#3f5c35",
        cloakColor = "#364d2b",
        weaponArchetype = ItemArchetype.DAGGER,
        weaponMaterial = MaterialId.IRON,
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "Brook’s running cold and clear today—refill your skins!",
                "Got pelts or yew logs? My camp pays fair coin.",
            ),
            night = listOf("Keep your fire small after dark in the deep woods."),
        ),
    ),
    "npc_kaelen_woods" to NpcProfile(
        id = "npc_kaelen_woods",
        title = "Timberwatch Sentinel",
        faction = "Silverwind Rangers",
        dispositionNote = "Weather-beaten scout who knows every hollow oak and warren track.",
        mannerism = "Peers out through the watchtower slit toward the northern ridges.",
        gender = CharacterGender.MALE,
        hairStyle = HairStyle.SHORT,
        facialHair = FacialHairStyle.SHORT_BEARD,
        chestArchetype = ItemArchetype.JERKIN,
        chestMaterial = MaterialId.LEATHER,
        chestTrim = TrimStyle.BRASS,
        headArchetype = ItemArchetype.HOOD,
        headMaterial = MaterialId.LEATHER,
        headDye = "#2b4730",
        cloakColor = "#233d27",
        weaponArchetype = ItemArchetype.BROADSWORD,
        weaponMaterial = MaterialId.STEEL,
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "Good roof overhead—Watchtower keeps the Timber Wolves out.",
                "Hollowroot Warren west of here stinks of dark sap.",
            ),
            night = listOf("Lanterns up—night mist creeps off the northeastern pass."),
        ),
    ),
    "npc_vane" to NpcProfile(
        id = "npc_vane",
        title = "Ironcrag Stockade Commander",
        faction = "Ironcrag Freebooters",
        dispositionNote = "Cynical tactician who respects steel, coin, and nerve equally.",
        mannerism = "Rests a notched broadsword across his shoulder while sizing you up.",
        gender = CharacterGender.MALE,
        hairStyle = HairStyle.SWEPT,
        facialHair = FacialHairStyle.SHORT_BEARD,
        chestArchetype = ItemArchetype.PLATE,
        chestMaterial = MaterialId.IRON,
        chestTrim = TrimStyle.CRIMSON,
        chestStyle = VisualStyle.SERRATED,
        cloakColor = "#591818",
        weaponArchetype = ItemArchetype.BROADSWORD,
        weaponMaterial = MaterialId.STEEL,
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "Another errand runner from Valenford? Let’s talk terms before blades.",
                "Town council pays copper for iron work—we pay real coin.",
            ),
            night = listOf("Keep clear of our stockade torches unless you come to trade."),
        ),
    ),
    "npc_durn_ironcrag" to NpcProfile(
        id = "npc_durn_ironcrag",
        title = "Highland Camp Prospector",
        faction = "Ironcrag Miners",
        dispositionNote = "Grit-toothed veteran who stayed behind at the crossroads anvil.",
        mannerism = "Knocks grey rock dust from his leather gloves.",
        gender = CharacterGender.MALE,
        hairStyle = HairStyle.SHORT,
        facialHair = FacialHairStyle.BRAIDED_BEARD,
        chestArchetype = ItemArchetype.HAUBERK,
        chestMaterial = MaterialId.IRON,
        chestTrim = TrimStyle.BRASS,
        headArchetype = ItemArchetype.CAP,
        headMaterial = MaterialId.IRON,
        headDye = "#6b4728",
        cloakColor = "#573a22",
        weaponArchetype = ItemArchetype.BATTLEAXE,
        weaponMaterial = MaterialId.IRON,
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "Anvil’s hot and the spring’s cold—no need to haul raw ore to town!",
                "Keep one eye north for Crag Golems if you dig high veins.",
            ),
            night = listOf("Firelight at the crossroads keeps the highwaymen honest."),
        ),
    ),
    "npc_corin" to NpcProfile(
        id = "npc_corin",
        title = "Harbor Chandlery Master",
        faction = "Sunlit Mariners Guild",
        dispositionNote = "Salt-seasoned quartermaster with a keen eye for smugglers.",
        mannerism = "Taps a brass harbor ledger against a coil of hemp line.",
        gender = CharacterGender.MALE,
        hairStyle = HairStyle.SWEPT,
        facialHair = FacialHairStyle.SHORT_BEARD,
        chestArchetype = ItemArchetype.JERKIN,
        chestMaterial = MaterialId.LEATHER,
        chestTrim = TrimStyle.AZURE,
        headArchetype = ItemArchetype.CAP,
        headMaterial = MaterialId.LEATHER,
        headDye = "#213d61",
        cloakColor = "#1b3454",
        weaponArchetype = ItemArchetype.SHORTSWORD,
        weaponMaterial = MaterialId.IRON,
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "Fresh rations, snares, and calm tides at the south pier!",
                "West beach smells of smuggler smoke again...",
            ),
            night = listOf("Harbor lanterns stay lit till the last cutter clears the bay."),
        ),
    ),
    "npc_mirella_coast" to NpcProfile(
        id = "npc_mirella_coast",
        title = "Cliffside Beacon Keeper",
        faction = "Sunlit Mariners Guild",
        dispositionNote = "Sharp-eyed watcher charting coves, tides, and eastern ruin patrols.",
        mannerism = "Polishes a brass spyglass beside the lighthouse parapet.",
        gender = CharacterGender.FEMALE,
        hairStyle = HairStyle.PONYTAIL,
        facialHair = FacialHairStyle.NONE,
        chestArchetype = ItemArchetype.JERKIN,
        chestMaterial = MaterialId.LEATHER,
        chestTrim = TrimStyle.AZURE,
        cloakColor = "#1d4466",
        weaponArchetype = ItemArchetype.SHORTSWORD,
        weaponMaterial = MaterialId.STEEL,
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "Low tide opens the Sunken Sea-Cavern across the western strand.",
                "Smugglers flash lanterns west of the pier after dusk.",
            ),
            night = listOf("Keep the beacon bright—eastern cliff fog hides undead patrols."),
        ),
    ),
    "npc_borin" to NpcProfile(
        id = "npc_borin",
        title = "Volcanic Forgemaster",
        faction = "Guild of the First Anvil",
        dispositionNote = "Gruff elder artisan who remembers the caldera before the Sundering.",
        mannerism = "Wipes ash from his white beard with a heat-blackened sleeve.",
        gender = CharacterGender.MALE,
        hairStyle = HairStyle.LONG,
        facialHair = FacialHairStyle.BRAIDED_BEARD,
        chestArchetype = ItemArchetype.PLATE,
        chestMaterial = MaterialId.MITHRIL,
        chestTrim = TrimStyle.CRIMSON,
        cloakColor = "#45281c",
        weaponArchetype = ItemArchetype.BATTLEAXE,
        weaponMaterial = MaterialId.MITHRIL,
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "Volcanic vents beat any coal hearth down in Valenford.",
                "If Torin sent you, tell him his hammer swing is still crooked.",
            ),
            night = listOf("Magma light turns Mithril seams silver in the dark."),
        ),
    ),
    "npc_vesper_ruins" to NpcProfile(
        id = "npc_vesper_ruins",
        title = "Watchfire Relic Peddler",
        faction = "Free Road Guild",
        dispositionNote = "Wry, unshakeable merchant who camps boldly beside the Ruins gate.",
        mannerism = "Counts obsidian shards with calm, ink-stained fingers.",
        gender = CharacterGender.FEMALE,
        hairStyle = HairStyle.LONG,
        facialHair = FacialHairStyle.NONE,
        chestArchetype = ItemArchetype.TUNIC,
        chestMaterial = MaterialId.OBSIDIAN,
        chestTrim = TrimStyle.CRIMSON,
        headArchetype = ItemArchetype.HOOD,
        headMaterial = MaterialId.LEATHER,
        headDye = "#3a2757",
        cloakColor = "#2d1e47",
        offhandArchetype = ItemArchetype.GRIMOIRE,
        offhandMaterial = MaterialId.OBSIDIAN,
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "Potions, tethers, and a working anvil right here—save your boots!",
                "Don’t march into Malakor’s courtyard dry on bandages.",
            ),
            night = listOf("Night falls colder in the Ruins than anywhere in the valley."),
        ),
    ),
    "npc_veyra_ruins" to NpcProfile(
        id = "npc_veyra_ruins",
        title = "Archivist of the Sealed Wing",
        faction = "Silverwind Collegium",
        dispositionNote = "Haunted but resolute mage preserving Malakor’s pre-fall chronicles.",
        mannerism = "Holds an obsidian-bound grimoire open over a faint ward rune.",
        gender = CharacterGender.FEMALE,
        hairStyle = HairStyle.LONG,
        facialHair = FacialHairStyle.NONE,
        chestArchetype = ItemArchetype.TUNIC,
        chestMaterial = MaterialId.OBSIDIAN,
        chestTrim = TrimStyle.AZURE,
        chestStyle = VisualStyle.RUNED,
        headArchetype = ItemArchetype.HOOD,
        headMaterial = MaterialId.OBSIDIAN,
        headDye = "#2b2747",
        cloakColor = "#241f3d",
        weaponArchetype = ItemArchetype.WARSTAFF,
        weaponMaterial = MaterialId.MITHRIL,
        offhandArchetype = ItemArchetype.GRIMOIRE,
        offhandMaterial = MaterialId.OBSIDIAN,
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "The Scriptorium seals hold—for now. Step lightly around old wards.",
                "Malakor was our teacher once, before he reached for the Pale Crown.",
            ),
            night = listOf("Hear those footsteps in the courtyard? The Risen Knights never rest."),
        ),
    ),
    "npc_healer_val_field" to NpcProfile(
        id = "npc_healer_val_field",
        title = "Meadow Warden",
        faction = "Order of Light",
        dispositionNote = "Warm-hearted traveler tending the road toward Westfield Waystone.",
        mannerism = "Pauses along the meadow track to bless passing travelers.",
        gender = CharacterGender.FEMALE,
        hairStyle = HairStyle.PONYTAIL,
        facialHair = FacialHairStyle.NONE,
        chestArchetype = ItemArchetype.TUNIC,
        chestMaterial = MaterialId.YEW,
        chestTrim = TrimStyle.AZURE,
        cloakColor = "#cbd5e1",
        weaponArchetype = ItemArchetype.WARSTAFF,
        weaponMaterial = MaterialId.OAK,
        ambientBarks = NpcAmbientBarks(
            day = listOf("Walk in peace across the western meadows."),
            night = listOf("Lantern light will see you home to Westfield Waystone."),
        ),
    ),
    "npc_healer_wandering_1" to NpcProfile(
        id = "npc_healer_wandering_1",
        title = "Grove Pilgrim",
        faction = "Order of Light",
        dispositionNote = "Gentle woodsman-cleric watching for timber wolf wounds.",
        mannerism = "Taps his yew staff softly along the mossy forest trail.",
        gender = CharacterGender.MALE,
        hairStyle = HairStyle.SHORT,
        facialHair = FacialHairStyle.GOATEE,
        chestArchetype = ItemArchetype.TUNIC,
        chestMaterial = MaterialId.YEW,
        chestTrim = TrimStyle.AZURE,
        cloakColor = "#cbd5e1",
        weaponArchetype = ItemArchetype.WARSTAFF,
        weaponMaterial = MaterialId.YEW,
        ambientBarks = NpcAmbientBarks(
            day = listOf("If the woodland wolves catch you unaware, return to my road."),
            night = listOf("Stay near the Brook lantern if darkness catches you."),
        ),
    ),
    "npc_healer_ironcrag" to NpcProfile(
        id = "npc_healer_ironcrag",
        title = "Crag Confessor",
        faction = "Order of Light",
        dispositionNote = "Stoic cleric tending battered prospectors on the Ironcrag road.",
        mannerism = "Cleans soot from his white stole against the highland wind.",
        gender = CharacterGender.MALE,
        hairStyle = HairStyle.SHORT,
        facialHair = FacialHairStyle.SHORT_BEARD,
        chestArchetype = ItemArchetype.TUNIC,
        chestMaterial = MaterialId.IRON,
        chestTrim = TrimStyle.AZURE,
        cloakColor = "#cbd5e1",
        weaponArchetype = ItemArchetype.WARSTAFF,
        weaponMaterial = MaterialId.IRON,
        ambientBarks = NpcAmbientBarks(
            day = listOf("Bandits strike hard up the pass—step close if you bleed."),
            night = listOf("Cold wind off the crags; stay warm beside my light."),
        ),
    ),
    "npc_healer_wandering_4" to NpcProfile(
        id = "npc_healer_wandering_4",
        title = "Harbortide Almoner",
        faction = "Order of Light",
        dispositionNote = "Seabreeze-weathered healer tending sailors and cove explorers.",
        mannerism = "Carries salt-bleached bandages beneath his white cloak.",
        gender = CharacterGender.MALE,
        hairStyle = HairStyle.SWEPT,
        facialHair = FacialHairStyle.NONE,
        chestArchetype = ItemArchetype.TUNIC,
        chestMaterial = MaterialId.YEW,
        chestTrim = TrimStyle.AZURE,
        cloakColor = "#cbd5e1",
        weaponArchetype = ItemArchetype.WARSTAFF,
        weaponMaterial = MaterialId.OAK,
        ambientBarks = NpcAmbientBarks(
            day = listOf("Fair tides and mended bones to all who walk the coast."),
            night = listOf("Beware the sea-cavern reefs after sundown."),
        ),
    ),
    "npc_healer_wandering_3" to NpcProfile(
        id = "npc_healer_wandering_3",
        title = "Ash-Road Sister",
        faction = "Order of Light",
        dispositionNote = "Courageous medic tending explorers braving the Caldera vents.",
        mannerism = "Wraps an ash-cloth around her brow as embers drift past.",
        gender = CharacterGender.FEMALE,
        hairStyle = HairStyle.LONG,
        facialHair = FacialHairStyle.NONE,
        chestArchetype = ItemArchetype.TUNIC,
        chestMaterial = MaterialId.YEW,
        chestTrim = TrimStyle.AZURE,
        cloakColor = "#e2e8f0",
        weaponArchetype = ItemArchetype.WARSTAFF,
        weaponMaterial = MaterialId.MITHRIL,
        ambientBarks = NpcAmbientBarks(
            day = listOf("Heat and ash wear down the strongest knight—rest beside me."),
            night = listOf("Watch the lava glow; drakes hunt near dusk."),
        ),
    ),
    "npc_healer_wandering_2" to NpcProfile(
        id = "npc_healer_wandering_2",
        title = "Ruins Beacon Cleric",
        faction = "Order of Light",
        dispositionNote = "Grimly devoted healer holding vigil inside the Haunted Ruins.",
        mannerism = "Keeps a bright ward-staff raised against the cursed air.",
        gender = CharacterGender.MALE,
        hairStyle = HairStyle.SHORT,
        facialHair = FacialHairStyle.SHORT_BEARD,
        chestArchetype = ItemArchetype.TUNIC,
        chestMaterial = MaterialId.STEEL,
        chestTrim = TrimStyle.AZURE,
        cloakColor = "#cbd5e1",
        weaponArchetype = ItemArchetype.WARSTAFF,
        weaponMaterial = MaterialId.MITHRIL,
        ambientBarks = NpcAmbientBarks(
            day = listOf("Stand beside my light if Malakor’s knights drive you back."),
            night = listOf("Even in these ruins, the Order refuses to abandon the fallen."),
        ),
    ),
    "npc_aurelia_festival" to NpcProfile(
        id = "npc_aurelia_festival",
        title = "Keeper of the Seasonal Pavilion",
        faction = "Valenford Civic Council",
        dispositionNote = "Radiant, welcoming organizer who dresses the square for every turn of the year.",
        mannerism = "Ties silk seasonal ribbons onto the pavilion posts and checks spiced hampers.",
        gender = CharacterGender.FEMALE,
        hairStyle = HairStyle.LONG,
        facialHair = FacialHairStyle.NONE,
        chestArchetype = ItemArchetype.TUNIC,
        chestMaterial = MaterialId.OAK,
        chestTrim = TrimStyle.GOLD,
        headArchetype = ItemArchetype.CROWNEDHELM,
        headMaterial = MaterialId.COPPER,
        headDye = "#ec4899",
        headTrim = TrimStyle.GOLD,
        cloakColor = "#be185d",
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "Step up to the Festival Pavilion for today's seasonal blessing!",
                "Seasonal keepsakes and Festival Ribbons await at my stall!",
            ),
            night = listOf(
                "Lanterns and garlands stay bright till dawn during the fair.",
                "Never march hungry when festival treats are baking in the square!",
            ),
        ),
    ),
    "npc_gareth_arena" to NpcProfile(
        id = "npc_gareth_arena",
        title = "Master of the Proving Grounds",
        faction = "Free Road Guild",
        dispositionNote = "Booming-voiced pit veteran who tests contenders fairly and keeps healers ringside.",
        mannerism = "Rests a notched steel halberd across his gauntlet and chalks wave tallies.",
        gender = CharacterGender.MALE,
        hairStyle = HairStyle.SHORT,
        facialHair = FacialHairStyle.SHORT_BEARD,
        chestArchetype = ItemArchetype.PLATE,
        chestMaterial = MaterialId.STEEL,
        chestTrim = TrimStyle.GOLD,
        cloakColor = "#7f1d1d",
        weaponArchetype = ItemArchetype.BROADSWORD,
        weaponMaterial = MaterialId.STEEL,
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "Step into the East Gate sand—three tiers of Proving Grounds await!",
                "Defeat waves cleanly, earn Arena Marks, and Arena Healers catch every fall.",
            ),
            night = listOf("Torches burn round the ring whenever challengers seek glory."),
        ),
    ),
    "npc_vex_fence" to NpcProfile(
        id = "npc_vex_fence",
        title = "Back-Alley Broker",
        faction = "The Silkhand Network",
        dispositionNote = "Velvet-voiced fixer who launders hot merchandise behind The Hearthstone and knows every bribed Watch clerk by name.",
        mannerism = "Turns a silver coin across gloved knuckles while watching the end of the tavern alley.",
        gender = CharacterGender.MALE,
        hairStyle = HairStyle.SWEPT,
        facialHair = FacialHairStyle.GOATEE,
        chestArchetype = ItemArchetype.JERKIN,
        chestMaterial = MaterialId.LEATHER,
        chestTrim = TrimStyle.AZURE,
        headArchetype = ItemArchetype.HOOD,
        headMaterial = MaterialId.LEATHER,
        headDye = "#1e1b4b",
        cloakColor = "#1e1b4b",
        weaponArchetype = ItemArchetype.DAGGER,
        weaponMaterial = MaterialId.STEEL,
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "Keep moving until the Watchman passes—then show me what fell off the wagon.",
                "Clean coin, scrubbed marks, no names on the ledger.",
            ),
            night = listOf(
                "Lanterns make good shadows behind Bramwell's corner.",
                "Bounty heat on your neck? My clerk at Town Hall takes quiet silver.",
            ),
        ),
    ),
    "npc_mirek_fence" to NpcProfile(
        id = "npc_mirek_fence",
        title = "Smuggler's Cove Quartermaster",
        faction = "The Silkhand Network",
        dispositionNote = "Salt-hardened contrabandist who moves hot cargo off Sunlit Coast long before the harbor bell rings.",
        mannerism = "Checks a waxed manifest against a shuttered red cove lantern.",
        gender = CharacterGender.MALE,
        hairStyle = HairStyle.SHORT,
        facialHair = FacialHairStyle.STUBBLE,
        chestArchetype = ItemArchetype.JERKIN,
        chestMaterial = MaterialId.LEATHER,
        chestTrim = TrimStyle.BRASS,
        headArchetype = ItemArchetype.CAP,
        headMaterial = MaterialId.LEATHER,
        headDye = "#1e1b4b",
        cloakColor = "#1e1b4b",
        weaponArchetype = ItemArchetype.SHORTSWORD,
        weaponMaterial = MaterialId.IRON,
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "No customs clerks down in Smuggler's Cove—just fair tides and quiet trade.",
                "Forged Watch Writs and fresh smoke pellets, straight off the skiff.",
            ),
            night = listOf(
                "Keep your lantern shuttered near the cove stones after dark.",
                "Best cargo lands when the fog hides Tidewatch's beam.",
            ),
        ),
    ),
    "npc_pip_clerk" to NpcProfile(
        id = "npc_pip_clerk",
        title = "Town Ledger Clerk",
        faction = "Valenford Civic Council",
        dispositionNote = "Nervous junior clerk serving Mayor Aldric III and Chronicler Orin; accidentally overhears Council money troubles and frets over unpaid eastern escorts.",
        mannerism = "Balances three stacked ledgers under one chin while blinking behind brass spectacles.",
        gender = CharacterGender.MALE,
        hairStyle = HairStyle.SWEPT,
        facialHair = FacialHairStyle.NONE,
        chestArchetype = ItemArchetype.TUNIC,
        chestMaterial = MaterialId.OAK,
        chestTrim = TrimStyle.BRASS,
        cloakColor = "#334155",
        offhandArchetype = ItemArchetype.GRIMOIRE,
        offhandMaterial = MaterialId.OAK,
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "Three copies, stamped twice—or Mayor Aldric III has me re-ink the whole roll!",
                "Mind the wet wax seals! Half the Ironcrag tariff sheets are still missing.",
            ),
            night = listOf(
                "Tallies never sleep when the eastern escort ledgers are three months overdue.",
                "If Chronicler Orin asks, I did NOT misplace the Year 24 bridge receipt.",
            ),
        ),
    ),
) + FRONTIER_NPC_PROFILES + MINOR_SITE_NPC_PROFILES + LIVING_WORLD_NPC_PROFILES

fun getNpcProfile(npc: NPC): NpcProfile? = NPC_PROFILES[npc.id]

data class NpcRenderSpec(
    val appearance: CharacterAppearance,
    val equipment: Map<EquipSlot, GameItem>,
)

private val npcRenderSpecCache = mutableMapOf<String, NpcRenderSpec>()

fun getNpcRenderSpec(npc: NPC): NpcRenderSpec {
    npcRenderSpecCache[npc.id]?.let { return it }

    val profile = NPC_PROFILES[npc.id]
    val isFemale = profile?.gender == CharacterGender.FEMALE ||
        listOf("lyra", "mira", "elara", "yara", "talia", "lyssa", "veyra", "mirella", "fenna", "maris", "pell")
            .any { npc.id.contains(it) }

    val gender = profile?.gender ?: if (isFemale) CharacterGender.FEMALE else CharacterGender.MALE
    val appearance = CharacterAppearance(
        name = npc.name,
        origin = CharacterOrigin.SQUIRE,
        gender = gender,
        skinColor = npc.skinColor,
        hairStyle = profile?.hairStyle ?: if (isFemale) {
            if (npc.role == NpcRole.RANGER) HairStyle.PONYTAIL else HairStyle.LONG
        } else {
            HairStyle.SHORT
        },
        hairColor = npc.hairColor,
        facialHair = profile?.facialHair ?: when {
            isFemale -> FacialHairStyle.NONE
            npc.role == NpcRole.BLACKSMITH || npc.role == NpcRole.HERMIT -> FacialHairStyle.BRAIDED_BEARD
            npc.role == NpcRole.MAYOR || npc.role == NpcRole.SCHOLAR -> FacialHairStyle.GOATEE
            npc.role == NpcRole.BANDIT_CHIEF -> FacialHairStyle.SHORT_BEARD
            else -> FacialHairStyle.NONE
        },
    )

    fun makeVisualItem(
        slot: EquipSlot,
        archetype: ItemArchetype,
        material: MaterialId,
        dyeColor: String,
        trim: TrimStyle = TrimStyle.GOLD,
        style: VisualStyle = VisualStyle.CLASSIC,
    ): GameItem = GameItem(
        id = "npc_vis_${npc.id}_${slot.wire}",
        templateId = "npc_${slot.wire}",
        name = archetype.wire,
        category = ItemCategory.EQUIPMENT,
        slot = slot,
        stackable = false,
        quantity = 1,
        baseValue = 0,
        description = "",
        visuals = ItemVisuals(
            archetype = archetype,
            material = material,
            style = style,
            trim = trim,
            dyeColor = dyeColor,
        ),
    )

    val equip = mutableMapOf<EquipSlot, GameItem>()
    equip[EquipSlot.CHEST] = makeVisualItem(
        slot = EquipSlot.CHEST,
        archetype = profile?.chestArchetype
            ?: if (npc.role == NpcRole.BLACKSMITH) ItemArchetype.HAUBERK else ItemArchetype.JERKIN,
        material = profile?.chestMaterial
            ?: if (npc.role == NpcRole.BLACKSMITH) MaterialId.IRON else MaterialId.LEATHER,
        dyeColor = npc.shirtColor,
        trim = profile?.chestTrim ?: TrimStyle.GOLD,
        style = profile?.chestStyle ?: VisualStyle.CLASSIC,
    )

    profile?.headArchetype?.let { headArch ->
        equip[EquipSlot.HEAD] = makeVisualItem(
            slot = EquipSlot.HEAD,
            archetype = headArch,
            material = profile.headMaterial ?: MaterialId.LEATHER,
            dyeColor = profile.headDye ?: npc.shirtColor,
            trim = profile.headTrim ?: TrimStyle.BRASS,
        )
    } ?: if (npc.role == NpcRole.FENCE) {
        equip[EquipSlot.HEAD] = makeVisualItem(
            slot = EquipSlot.HEAD,
            archetype = ItemArchetype.HOOD,
            material = MaterialId.LEATHER,
            dyeColor = "#1e1b4b",
            trim = TrimStyle.AZURE,
            style = VisualStyle.RUNED,
        )
    } else Unit
    profile?.cloakColor?.let { cloakCol ->
        equip[EquipSlot.CLOAK] = makeVisualItem(
            slot = EquipSlot.CLOAK,
            archetype = ItemArchetype.CLOAK,
            material = MaterialId.LEATHER,
            dyeColor = cloakCol,
            trim = profile.chestTrim,
        )
    } ?: if (npc.role == NpcRole.FENCE) {
        equip[EquipSlot.CLOAK] = makeVisualItem(
            slot = EquipSlot.CLOAK,
            archetype = ItemArchetype.CLOAK,
            material = MaterialId.LEATHER,
            dyeColor = "#312e81",
            trim = TrimStyle.AZURE,
        )
    } else Unit
    profile?.weaponArchetype?.let { wepArch ->
        equip[EquipSlot.WEAPON] = makeVisualItem(
            slot = EquipSlot.WEAPON,
            archetype = wepArch,
            material = profile.weaponMaterial ?: MaterialId.IRON,
            dyeColor = npc.shirtColor,
            trim = profile.chestTrim,
        )
    }
    profile?.offhandArchetype?.let { offArch ->
        equip[EquipSlot.OFFHAND] = makeVisualItem(
            slot = EquipSlot.OFFHAND,
            archetype = offArch,
            material = profile.offhandMaterial ?: MaterialId.YEW,
            dyeColor = npc.shirtColor,
            trim = profile.chestTrim,
        )
    }

    return NpcRenderSpec(appearance = appearance, equipment = equip).also {
        npcRenderSpecCache[npc.id] = it
    }
}

fun getNpcAmbientBark(
    npc: NPC,
    quests: List<QuestProgress>,
    dayPhase: DayPhase,
    weather: WeatherKind? = null,
    player: PlayerState? = null,
): String? {
    val profile = NPC_PROFILES[npc.id] ?: return null

    val hasOpenQuest = npc.questId != null && quests.any { it.id == npc.questId && it.stage == 0 }
    if (hasOpenQuest && profile.ambientBarks.questHook.isNotEmpty() && Random.nextDouble() < 0.45) {
        return profile.ambientBarks.questHook.random()
    }

    if (npc.scheduleState == NpcScheduleState.COMMUTING_IN && Random.nextDouble() < 0.7) {
        return listOf(
            "Dusk's drawing in—heading inside by the warm hearth for the night.",
            "Closing up my outdoor post till dawn; step inside if you need anything!",
            "Shadows stretch long across the valley—time to seek shelter indoors.",
        ).random()
    }

    if (npc.interiorId != null && npc.dayInteriorId == null &&
        (dayPhase == DayPhase.DUSK || dayPhase == DayPhase.NIGHT) &&
        Random.nextDouble() < 0.65
    ) {
        if (npc.role == NpcRole.MINSTREL) {
            return listOf(
                "Step up to the fire—my lute's tuned for a Hearthside Ballad or a round of Crown & Bones!",
                "Evening's young at The Hearthstone! Commission a song before you ride out at dawn.",
            ).random()
        }
        return listOf(
            "Glad you stepped out of the night chill—the fire's warm and my ledger's still open.",
            "Good company beats the dark outside. Need wares, lodging, or a rumor before dawn?",
            "Nothing like lanternlight and a sturdy roof while the night beasts prowl outside.",
        ).random()
    }

    if ((weather != null || player != null) && Random.nextDouble() < 0.42) {
        val dynamicPool = mutableListOf<String>()
        when (weather) {
            WeatherKind.RAIN -> dynamicPool += listOf(
                "Mind your footing on the cobblestones—this rain shows no sign of letting up.",
                "At least the rain keeps the hearth-smoke down and the cisterns brimming.",
            )
            WeatherKind.STORM -> dynamicPool += listOf(
                "Thunder over the ridge! Best keep your steel dry and your lantern lit.",
                "Storm winds like these stir up the deep-water leviathans along the coast.",
            )
            WeatherKind.BLIZZARD -> dynamicPool += listOf(
                "Biting squall today! Keep near a brazier or pack some Ironcrag Stone-Ale.",
                "The mountain frost will sap your stamina if you stray far from a fire.",
            )
            WeatherKind.HEATWAVE -> dynamicPool += listOf(
                "Cinder-wind off the Caldera today... keep a full waterskin at your belt.",
                "Even the stone feels hot to the touch. Drink plenty of spring water, traveler.",
            )
            WeatherKind.FOG -> dynamicPool += listOf(
                "Thick mist rolling through... keep your ears sharp for wolves in the gloom.",
                "Lantern oil is worth its weight in silver when the valley fog settles in.",
            )
            else -> Unit
        }

        if (player != null) {
            val activeComps = getActiveCompanions(player)
            if (activeComps.size >= 2) {
                dynamicPool += listOf(
                    "Two tamed beasts—${activeComps[0].name} and ${activeComps[1].name}—marching in formation! True Beastmastery.",
                    "Rare indeed to see a tamer command two companions at once without losing stride.",
                )
            } else if (activeComps.size == 1) {
                val activeComp = activeComps.first()
                dynamicPool += listOf(
                    "By the stars—that ${activeComp.name} walks right at your heel! Fine beastcraft.",
                    "Keep that ${activeComp.name} well fed with treats and it'll guard you through any storm.",
                )
            }
            if (player.fame >= 280) {
                dynamicPool += listOf(
                    "Word of ${player.appearance.name}'s deeds has reached every hall in the valley!",
                    "An honor to see a champion of your renown walking our roads.",
                )
            }
            val wepMat = player.equipment[EquipSlot.WEAPON]?.visuals?.material
            val chestMat = player.equipment[EquipSlot.CHEST]?.visuals?.material
            if (wepMat == MaterialId.MITHRIL || chestMat == MaterialId.MITHRIL) {
                dynamicPool += listOf(
                    "That silver-blue sheen... genuine Mithril craft! A rare sight indeed.",
                    "Mithril-forged arms! Not even the crag golems can dent workmanship like that.",
                )
            } else if (wepMat == MaterialId.OBSIDIAN || chestMat == MaterialId.OBSIDIAN) {
                dynamicPool += listOf(
                    "Volcanic Obsidian glass-steel! You must have braved the deep Caldera.",
                    "Careful with that Obsidian edge—it looks sharp enough to cleave shadow.",
                )
            }
            if (player.defeatedElites.size >= 3) {
                dynamicPool += listOf(
                    "They say you have felled the great Elite Quarry beasts of the frontier!",
                    "The bards are already trading verses about your hunts across the realms.",
                )
            }
        }

        if (dynamicPool.isNotEmpty()) {
            return dynamicPool.random()
        }
    }

    if (dayPhase == DayPhase.NIGHT && profile.ambientBarks.night.isNotEmpty()) {
        return profile.ambientBarks.night.random()
    }
    if (profile.ambientBarks.day.isEmpty()) return null
    return profile.ambientBarks.day.random()
}

fun getDialogueTree(
    npcId: String,
    quests: List<QuestProgress>,
    skills: Map<SkillId, Double>,
    ctx: DialogueContext? = null,
): Map<String, DialogueNode> = resolveExpandedDialogueTree(
    npcId = npcId,
    baseTreeProvider = { getBaseDialogueTree(npcId, quests, skills, ctx) },
    quests = quests,
    skills = skills,
    ctx = ctx ?: DialogueContext(),
)

private fun getBaseDialogueTree(
    npcId: String,
    quests: List<QuestProgress>,
    skills: Map<SkillId, Double>,
    ctx: DialogueContext? = null,
): Map<String, DialogueNode> {
    val anvilQuest = quests.firstOrNull { it.id == "fractured_anvil" }
        ?: QuestProgress("fractured_anvil", "The Fractured Anvil", "Master Torin", 0, null, "", emptyMap())
    val woodsQuest = quests.firstOrNull { it.id == "whispering_blight" }
        ?: QuestProgress("whispering_blight", "Shadows in Whispering Woods", "Captain Lyra", 0, null, "", emptyMap())
    val ledgerQuest = quests.firstOrNull { it.id == "mayors_ledger" }
        ?: QuestProgress("mayors_ledger", "The Mayor's Missing Ledger", "Mayor Aldric III", 0, null, "", emptyMap())

    val charName = ctx?.appearance?.name?.trim()?.ifEmpty { null } ?: "traveler"
    val origin = normalizeOriginToCurrent(ctx?.appearance?.origin ?: CharacterOrigin.WARRIOR)
    val rep = ctx?.reputation ?: 0
    val fame = ctx?.fame ?: 0
    val isNight = ctx?.dayPhase == DayPhase.NIGHT
    val fameInfo = getFameInfo(fame)
    val heroTone = rep >= 40
    val outlawTone = rep <= -25
    val cartographySkill = (skills[SkillId.CARTOGRAPHY] ?: 0.0).toInt()
    val magerySkill = (skills[SkillId.MAGERY] ?: 0.0).toInt()

    if (npcId == "npc_crier") {
        val crisisCount = listOf(anvilQuest, woodsQuest, ledgerQuest).count { it.stage == 99 }
        val greetingPrefix = when {
            isNight -> "Lanterns burn bright tonight, $charName!"
            crisisCount >= 2 -> "Huzzah—your deeds echo across the square, $charName!"
            heroTone -> "Good light on you, $charName—honest folk speak your name kindly."
            outlawTone -> "Easy now, $charName. Watch your step around Town Hall with blood on your ledger."
            else -> "Hail, $charName! Valenford stands open to bold hands and curious minds."
        }
        val originGreeting = when (origin) {
            CharacterOrigin.CRAFTER -> " Master Torin has been roaring about coal shortages—a pair of skilled hands like yours is sorely needed."
            CharacterOrigin.CASTER -> " Word says Alchemist Mira and Scholar Orin in Town Hall have both been asking for sharp arcane minds."
            CharacterOrigin.MERCHANT -> " Market swings are lively this week—check prices carefully before unloading packs."
            CharacterOrigin.WARRIOR -> " Keep your blade oiled; raiders hold the eastern ridge and beasts stir north."
            else -> ""
        }
        return mapOf(
            "root" to DialogueNode(
                id = "root",
                speaker = "Herald Rowan",
                text = "$greetingPrefix$originGreeting Whether you seek the four guildhalls, frontier roads, or whispers from the six realms, ask and I shall share what the town knows.",
                choices = listOf(
                    DialogueChoice("Where are Valenford’s buildings and key townsfolk?", nextNodeId = "town_guide", effect = DialogueEffect(unlockRumorId = "valenford_halls")),
                    DialogueChoice("How do the roads connect to the other realms?", nextNodeId = "realm_routes", effect = DialogueEffect(unlockRumorId = "frontier_highways")),
                    DialogueChoice("What rumors are circulating around the square?", nextNodeId = "rumor_hub", effect = DialogueEffect(unlockChronicleId = "chronicle_crossroads")),
                    DialogueChoice("Tell me the deeper story behind Valenford and the First Anvil.", nextNodeId = "valenford_story", effect = DialogueEffect(unlockRumorId = "old_forge_accord", unlockChronicleId = "chronicle_accord")),
                    DialogueChoice("Any practical survival, forging, or combat advice?", nextNodeId = "survival_tips", effect = DialogueEffect(unlockRumorId = "survival_brook_rest")),
                    DialogueChoice("Thank you, Herald."),
                ),
            ),
            "town_guide" to DialogueNode(
                id = "town_guide",
                speaker = "Herald Rowan",
                text = "Four stone halls frame this square: Guild Smithy in the NW (Master Torin & Anvil), Town Hall in the NE (Mayor Aldric & Chronicler Orin), Sanctuary of Light in the SW (Healer Elara), and Mira’s Apothecary in the SE. Captain Lyra watches the North Gate just above us.",
                choices = listOf(DialogueChoice("Tell me about something else.", nextNodeId = "root"), DialogueChoice("Farewell.")),
            ),
            "realm_routes" to DialogueNode(
                id = "realm_routes",
                speaker = "Herald Rowan",
                text = "Three highways leave Valenford: North to Whispering Woods (Tier I), East to Ironcrag Foothills (Tier II), and South to Sunlit Coast (Tier I). From Ironcrag you can climb North to Ashen Caldera (Tier III) or descend South to the Haunted Ruins (Tier IV). Open your Atlas anytime to chart the roads.",
                choices = listOf(DialogueChoice("Tell me about something else.", nextNodeId = "root"), DialogueChoice("Safe watch, Herald.")),
            ),
            "valenford_story" to DialogueNode(
                id = "valenford_story",
                speaker = "Herald Rowan",
                text = "Over a century ago, highland smiths, woodland rangers, and Silverwind arcanists sealed the Accord of the First Anvil right here on these flagstones. Today Chief Vane chokes the coal pass, dark sap fouls the northern trees, and Malakor’s shadow hangs over the southeast. Visit Chronicler Orin inside Town Hall for the full records.",
                choices = listOf(DialogueChoice("Back to other questions.", nextNodeId = "root"), DialogueChoice("Good to know.")),
            ),
            "rumor_hub" to DialogueNode(
                id = "rumor_hub",
                speaker = "Herald Rowan",
                text = "Caravans bring big tales this week: raiders holding Torin’s coal in Ironcrag, quiet offers surrounding Mayor Aldric III’s missing Tax Ledger, watchtowers manned on the frontiers, and how Fame shapes your standing.",
                choices = listOf(
                    DialogueChoice("Tell me about the Ironcrag raiders & Chief Vane.", nextNodeId = "rumor_vane", effect = DialogueEffect(unlockRumorId = "ironcrag_vane_pact", unlockChronicleId = "chronicle_ironcrag")),
                    DialogueChoice("What whispers surround the Mayor’s Tax Ledger?", nextNodeId = "rumor_ledger", effect = DialogueEffect(unlockRumorId = "mira_ledger_interest")),
                    DialogueChoice("Do any folk live in the meadows west of Valenford?", nextNodeId = "rumor_shepherd", effect = DialogueEffect(unlockRumorId = "rumor_minor_val_shepherd")),
                    DialogueChoice("How do Fame and Reputation work in these lands?", nextNodeId = "rumor_rep", effect = DialogueEffect(unlockRumorId = "reputation_fame_ways")),
                    DialogueChoice("Back to other questions.", nextNodeId = "root"),
                ),
            ),
            "rumor_shepherd" to DialogueNode(
                id = "rumor_shepherd",
                speaker = "Herald Rowan",
                text = "Old Shepherd Tomas tends Westfield Shepherd's Shack (64, 218) far out in the western pastures—look for his hearth smoke if you want a field rest cot or extra errand coin.",
                choices = listOf(DialogueChoice("Any other rumors?", nextNodeId = "rumor_hub"), DialogueChoice("Good to know.")),
            ),
            "rumor_vane" to DialogueNode(
                id = "rumor_vane",
                speaker = "Herald Rowan",
                text = "Chief Vane fortified an Ironcrag stockade northeast of the crossroads (285, 136). Word says Vane used to be a guild quartermaster—carry 3 Iron Ingots if you mean to strike terms rather than cross blades.",
                choices = listOf(DialogueChoice("Any other rumors?", nextNodeId = "rumor_hub"), DialogueChoice("Much obliged.")),
            ),
            "rumor_ledger" to DialogueNode(
                id = "rumor_ledger",
                speaker = "Herald Rowan",
                text = "Aldric’s courier never returned from Malakor’s Citadel in the Haunted Ruins—yet Alchemist Mira in SE Valenford has been quietly offering generous gold and tonic discounts to anyone who brings that Sealed Tax Ledger to her door first.",
                choices = listOf(DialogueChoice("Any other rumors?", nextNodeId = "rumor_hub"), DialogueChoice("Interesting...")),
            ),
            "rumor_rep" to DialogueNode(
                id = "rumor_rep",
                speaker = "Herald Rowan",
                text = "Right now word names you \"${fameInfo.label}\". Slaying good citizens or sacred spirits stains Reputation; hunting bandits, undead, and monsters builds honor—and every deed across the realms leaves a mark.",
                choices = listOf(DialogueChoice("Back to main questions.", nextNodeId = "root"), DialogueChoice("Farewell.")),
            ),
            "survival_tips" to DialogueNode(
                id = "survival_tips",
                speaker = "Herald Rowan",
                text = "Drink directly from Silverwind Brook (southwest meadow) or any river to stay hydrated for free. Keep Hunger, Hydration, and Rest above 60% for the Well-Kept bonus, and open Craft anywhere for Field Craft!",
                choices = listOf(DialogueChoice("Back to main questions.", nextNodeId = "root"), DialogueChoice("Good counsel, thank you.")),
            ),
        )
    }

    if (npcId == "npc_orin_archivist") {
        val resolvedList = mutableListOf<String>()
        if (anvilQuest.stage == 99) resolvedList += if (anvilQuest.branch == "bandit_pact") "Vane’s coal pact" else "Torin’s Ember-Coal"
        if (woodsQuest.stage == 99) resolvedList += if (woodsQuest.branch == "harvested") "the blighted heartwood harvest" else "the northern Grove purification"
        if (ledgerQuest.stage == 99) resolvedList += if (ledgerQuest.branch == "sold_to_mira") "the vanished tariff ledger" else "Malakor’s Citadel recovery"
        val statusLine = if (resolvedList.isNotEmpty()) {
            "I have already inked notes of ${resolvedList.joinToString(", ")} into the town register, $charName. "
        } else ""
        val intro = if (cartographySkill >= 15) {
            "Ah, a keen eye for ink and contour lines! With Cartography $cartographySkill, you’ve seen roads beyond town walls."
        } else {
            "Mind the parchment stacks, traveler. Someone must record how the Accord of the First Anvil holds together while the frontier frays."
        }
        return mapOf(
            "root" to DialogueNode(
                id = "root",
                speaker = "Chronicler Orin",
                text = "$statusLine$intro",
                choices = listOf(
                    DialogueChoice("Tell me about the Accord of the First Anvil.", nextNodeId = "accord_lore", effect = DialogueEffect(unlockRumorId = "old_forge_accord", unlockChronicleId = "chronicle_accord")),
                    DialogueChoice("Who were the Four Founding Champions?", nextNodeId = "founding_champions", effect = DialogueEffect(unlockChronicleId = "chronicle_accord")),
                    DialogueChoice("Who is Arch-Lich Malakor, and why is he in the Ruins?", nextNodeId = "malakor_lore", effect = DialogueEffect(unlockRumorId = "veyra_malakor_notes", unlockChronicleId = "chronicle_malakor")),
                    DialogueChoice("Have your scouts sent word from the frontier watchtowers?", nextNodeId = "scout_reports", effect = DialogueEffect(unlockRumorId = "timberwatch_hollowroot", unlockChronicleId = "chronicle_crossroads")),
                    DialogueChoice("[Cartography 15+] Compare frontier charts and hidden shrines.", nextNodeId = "chart_exchange", requiresSkill = SkillRequirement(SkillId.CARTOGRAPHY, 15.0), effect = DialogueEffect(unlockRumorId = "tidewatch_lighthouse_notes")),
                    DialogueChoice("Back to your ink, Chronicler."),
                ),
            ),
            "accord_lore" to DialogueNode(
                id = "accord_lore",
                speaker = "Chronicler Orin",
                text = "One hundred and eighteen years back, Forgemaster Dunstan, Thane Dorak Stone-Heart, Warden-Elder Elowen, and Admiral Isolde Tidecaller swore mutual supply over one anvil. Dwarven Ember-Coal kept hammers singing; Valenford kept the roads patrolled. Open your Journal → Chronicle anytime to read the valley charters in full.",
                choices = listOf(DialogueChoice("Ask about another chronicle.", nextNodeId = "root"), DialogueChoice("Thank you, Orin.")),
            ),
            "founding_champions" to DialogueNode(
                id = "founding_champions",
                speaker = "Chronicler Orin",
                text = "Four names anchor the First Accord charter: Forgemaster Dunstan of the First Anvil—Master Torin's great-grandfather; Thane Dorak Stone-Heart of the deep dwarven halls; Warden-Elder Elowen of the Silverwind Rangers; and Admiral Isolde Tidecaller, whose lantern codes still guide Sunlit Harbor. Their oaths bound steel, wood, tide, and mountain against the dark.",
                choices = listOf(DialogueChoice("Ask about another chronicle.", nextNodeId = "root"), DialogueChoice("Remarkable company.")),
            ),
            "malakor_lore" to DialogueNode(
                id = "malakor_lore",
                speaker = "Chronicler Orin",
                text = "Fourteen years back, I kept minutes under Mayor Aldric II when High Arcanist Malakor sat on our very council. He excavated the Pale Crown beneath the citadel against Magister Caldris's forgotten warnings—loosing the curse that broke Lord Marshal Vaelor's southern garrison. Scholar Veyra still holds the Sealed Scriptorium in southwest Haunted Ruins.",
                choices = listOf(DialogueChoice("Ask about another chronicle.", nextNodeId = "root"), DialogueChoice("A grim tale.")),
            ),
            "scout_reports" to DialogueNode(
                id = "scout_reports",
                speaker = "Chronicler Orin",
                text = "Watch-Scout Kaelen still mans Timberwatch Tower in northeast Whispering Woods, tracking creatures crawling out of Hollowroot Warren. On the coast, Tide-Watch Mirella watches smuggler lanterns from Cliffside Tidewatch Tower.",
                choices = listOf(DialogueChoice("Ask about another chronicle.", nextNodeId = "root"), DialogueChoice("I’ll look them up on my travels.")),
            ),
            "chart_exchange" to DialogueNode(
                id = "chart_exchange",
                speaker = "Chronicler Orin",
                text = "Splendid brushwork on your margins! Watch for unmapped gaps in cliff walls and groves—each frontier biome hides an ancient secret sanctum and sunken sea or vault grottos. Let your Cartography instincts guide you when the compass tingles.",
                choices = listOf(DialogueChoice("Ask about another chronicle.", nextNodeId = "root"), DialogueChoice("Fair winds and clear ink.")),
            ),
        )
    }

    if (npcId == "npc_torin") {
        val smithRespect = if (origin == CharacterOrigin.CRAFTER) "Another pair of calloused hands—welcome to the hearth, $charName. " else ""
        val dunstanChoice = DialogueChoice(
            "Tell me about Forgemaster Dunstan and your apprenticeship.",
            nextNodeId = "dunstan_lineage",
            effect = DialogueEffect(unlockRumorId = "old_forge_accord", unlockChronicleId = "chronicle_accord"),
        )
        val dunstanNode = DialogueNode(
            id = "dunstan_lineage",
            speaker = "Master Torin",
            text = "My great-grandfather Dunstan laid this very anvil beside Thane Dorak Stone-Heart when the First Accord was struck. I learned honest bevels up in Caldera under Hermit Smith Borin before Roderic Mercer cracked the deep magma shafts. I still wish I'd dragged Borin back down to Valenford instead of leaving him to forty-two years of ash and penance.",
            choices = listOf(DialogueChoice("Back to forge business.", nextNodeId = "root"), DialogueChoice("Honest steel remembers.")),
        )
        if (anvilQuest.stage == 0) {
            return mapOf(
                "root" to DialogueNode(
                    id = "root",
                    speaker = "Master Torin",
                    text = "${smithRespect}Hear the quench trough hissing? Barely. Raiders out in Ironcrag Foothills seized our Dwarven Ember-Coal wagon. Without blue coal, Valenford's steel dries up and old Hermit Borin up in the Caldera will laugh me out of the guild.",
                    choices = listOf(
                        DialogueChoice(
                            label = "I will recover your Ember-Coal from Ironcrag.",
                            nextNodeId = "accepted",
                            effect = DialogueEffect(
                                questId = "fractured_anvil",
                                setQuestStage = 1,
                                unlockChronicleId = "chronicle_ironcrag",
                                unlockRealmId = BiomeId.IRONCRAG,
                            ),
                        ),
                        DialogueChoice("Can I use your forge in the meantime?", nextNodeId = "forge_hint"),
                        DialogueChoice("You mentioned Hermit Borin—where can I mine Mithril or Obsidian?", nextNodeId = "metal_rumor", effect = DialogueEffect(unlockRumorId = "caldera_volcanic_anvil", unlockChronicleId = "chronicle_caldera")),
                        dunstanChoice,
                        DialogueChoice("Farewell."),
                    ),
                ),
                "accepted" to DialogueNode(
                    id = "accepted",
                    speaker = "Master Torin",
                    text = "Good steel in your spine. Follow the eastern road into Ironcrag Foothills. Bring back Dwarven Ember-Coal from raiders or Chief Vane’s stockade (285, 136)—and don’t let that smooth-talking ex-quartermaster buy you off. I pay 140 gold and tempered guild steel.",
                    choices = listOf(DialogueChoice("I am on my way.")),
                ),
                "forge_hint" to DialogueNode(
                    id = "forge_hint",
                    speaker = "Master Torin",
                    text = "The hearth is always lit for working hands. Tap the glowing Anvil beside me (or Open Forge above) to smelt ores, craft custom weapons and armor, or repair worn gear.",
                    choices = listOf(DialogueChoice("Anything else?", nextNodeId = "root"), DialogueChoice("Thank you, Master Torin.")),
                ),
                "metal_rumor" to DialogueNode(
                    id = "metal_rumor",
                    speaker = "Master Torin",
                    text = "Borin taught me half what I know before the deep-mine Sundering drove everyone down from Ashen Caldera. Only he stayed by the volcanic vents (190, 182), surrounded by Mithril Veins and Obsidian Spires. Tell him Torin’s forge still stands if you make it up there.",
                    choices = listOf(DialogueChoice("Back to other matters.", nextNodeId = "root"), DialogueChoice("Good to know.")),
                ),
                "dunstan_lineage" to dunstanNode,
            )
        }
        if (anvilQuest.stage == 1 || anvilQuest.stage == 2) {
            return mapOf(
                "root" to DialogueNode(
                    id = "root",
                    speaker = "Master Torin",
                    text = "Have you reclaimed the Dwarven Ember-Coal from those Ironcrag cutthroats?",
                    choices = listOf(
                        DialogueChoice(
                            label = "Here is the Ember-Coal. (Complete Quest)",
                            requiresItem = ItemQuantity("dwarven_coal", 1),
                            nextNodeId = "reward",
                            effect = DialogueEffect(
                                questId = "fractured_anvil",
                                completeQuest = true,
                                branchChoice = "guild_loyalist",
                                takeItem = ItemQuantity("dwarven_coal", 1),
                                giveGold = 140,
                                giveItem = ItemQuantity("steel_ingot", 3),
                                marketShift = mapOf("iron_ingot" to -0.15, "steel_ingot" to -0.2),
                                unlockChronicleId = "chronicle_accord",
                            ),
                        ),
                        DialogueChoice("Where exactly do the bandits camp in Ironcrag?", nextNodeId = "vane_hint", effect = DialogueEffect(unlockRumorId = "ironcrag_vane_pact", unlockChronicleId = "chronicle_ironcrag")),
                        dunstanChoice,
                        DialogueChoice("Still hunting them down."),
                    ),
                ),
                "vane_hint" to DialogueNode(
                    id = "vane_hint",
                    speaker = "Master Torin",
                    text = "Raiders patrol all along the Ironcrag Foothills road east of Valenford, and Chief Vane fortifies a timber stockade northeast of the crossroads (285, 136). Watch your step—Vane used to run Aldric’s wagon books, so he’ll try bargaining with Iron Ingots before drawing steel.",
                    choices = listOf(DialogueChoice("Back to business.", nextNodeId = "root"), DialogueChoice("I’ll track them down.")),
                ),
                "reward" to DialogueNode(
                    id = "reward",
                    speaker = "Master Torin",
                    text = "By the old hammers, you did it! Hear that coal crackle? Take this gold and tempered steel—ingot prices in town will ease now that the foundry roars again.",
                    choices = listOf(DialogueChoice("Glad to serve the guild.")),
                ),
                "dunstan_lineage" to dunstanNode,
            )
        }
        return mapOf(
            "root" to DialogueNode(
                id = "root",
                speaker = "Master Torin",
                text = if (anvilQuest.branch == "bandit_pact") {
                    "Word reached me you armed Vane's brigands instead of bringing back our coal. Use my anvil if you pay market price, but don't ask for favors."
                } else {
                    "The forge burns bright thanks to you, $charName. Strike true, and bring me Mithril when you brave the northern peaks!"
                },
                choices = listOf(
                    DialogueChoice("Where can I mine Mithril & Obsidian?", nextNodeId = "caldera_tip", effect = DialogueEffect(unlockRumorId = "caldera_volcanic_anvil", unlockChronicleId = "chronicle_caldera")),
                    dunstanChoice,
                    DialogueChoice("Back to work."),
                ),
            ),
            "caldera_tip" to DialogueNode(
                id = "caldera_tip",
                speaker = "Master Torin",
                text = "Take the northern road out of Ironcrag—or the northeast trail through Whispering Woods—into Ashen Caldera. Hermit Smith Borin tends an outpost anvil at the caldera center (190, 182) amidst Mithril and Obsidian deposits.",
                choices = listOf(DialogueChoice("Thanks, Master Torin.")),
            ),
            "dunstan_lineage" to dunstanNode,
        )
    }

    if (npcId == "npc_vane") {
        if (anvilQuest.stage == 1) {
            return mapOf(
                "root" to DialogueNode(
                    id = "root",
                    speaker = "Bandit Chief Vane",
                    text = "Hold your blade, $charName. Torin sent you for the blue coal, didn't he? Look around: Mayor Aldric bled every highland toll dry and left wagon guards to starve. Supply me 3 Iron Ingots instead, and we split the plunder like real professionals.",
                    choices = listOf(
                        DialogueChoice(
                            label = "Deal. Here are 3 Iron Ingots. (Side with Bandits)",
                            requiresItem = ItemQuantity("iron_ingot", 3),
                            nextNodeId = "pact_done",
                            effect = DialogueEffect(
                                questId = "fractured_anvil",
                                completeQuest = true,
                                branchChoice = "bandit_pact",
                                takeItem = ItemQuantity("iron_ingot", 3),
                                giveGold = 220,
                                giveItem = ItemQuantity("obsidian_shard", 2),
                                marketShift = mapOf("iron_ingot" to 0.3, "steel_ingot" to 0.3),
                                unlockRumorId = "ironcrag_vane_pact",
                                unlockChronicleId = "chronicle_ironcrag",
                            ),
                        ),
                        DialogueChoice(
                            label = "[Mercantile 25+] Double the gold or I take the coal by force.",
                            requiresSkill = SkillRequirement(SkillId.MERCANTILE, 25.0),
                            requiresItem = ItemQuantity("iron_ingot", 3),
                            nextNodeId = "pact_done",
                            effect = DialogueEffect(
                                questId = "fractured_anvil",
                                completeQuest = true,
                                branchChoice = "bandit_pact",
                                takeItem = ItemQuantity("iron_ingot", 3),
                                giveGold = 340,
                                giveItem = ItemQuantity("mithril_ingot", 2),
                                marketShift = mapOf("iron_ingot" to 0.35),
                                unlockRumorId = "ironcrag_vane_pact",
                                unlockChronicleId = "chronicle_ironcrag",
                            ),
                        ),
                        DialogueChoice("What else moves along the Ironcrag roads?", nextNodeId = "vane_rumors", effect = DialogueEffect(unlockRumorId = "reputation_fame_ways", unlockChronicleId = "chronicle_ironcrag")),
                        DialogueChoice("No bargains with thieves. Draw your steel!"),
                    ),
                ),
                "vane_rumors" to DialogueNode(
                    id = "vane_rumors",
                    speaker = "Bandit Chief Vane",
                    text = "North leads to the scorching Caldera where old Borin hammers Obsidian; south drops straight into Malakor’s Haunted Ruins. Remember—down here, nobody cares about town ribbons unless your steel backs up your Fame.",
                    choices = listOf(DialogueChoice("Back to our parley.", nextNodeId = "root"), DialogueChoice("I have heard enough.")),
                ),
                "pact_done" to DialogueNode(
                    id = "pact_done",
                    speaker = "Bandit Chief Vane",
                    text = "Pleasure doing business. Iron prices in Valenford will spike for weeks—sell your extra blades while Aldric sweats.",
                    choices = listOf(DialogueChoice("Until next time.")),
                ),
            )
        }
        return mapOf(
            "root" to DialogueNode(
                id = "root",
                speaker = "Bandit Chief Vane",
                text = if (anvilQuest.branch == "bandit_pact") {
                    "Our pact holds, $charName. Keep your hammer busy and your purse heavy."
                } else {
                    "You crossed the wrong stockade, Valenford lapdog."
                },
                choices = listOf(
                    DialogueChoice("Heard any rumors south or north of Ironcrag?", nextNodeId = "vane_intel", effect = DialogueEffect(unlockRumorId = "lich_citadel_ledger")),
                    DialogueChoice("Leave."),
                ),
            ),
            "vane_intel" to DialogueNode(
                id = "vane_intel",
                speaker = "Bandit Chief Vane",
                text = "Even my toughest raiders stay clear of the southern road into Haunted Ruins. Malakor the Lich Lord locks himself inside the center citadel (190, 190) hoarding Valenford’s stolen Tax Ledger and treasure.",
                choices = listOf(DialogueChoice("Noted.")),
            ),
        )
    }

    if (npcId == "npc_lyra") {
        val rangerGreeting = if (isNight) "Keep your torch steady, $charName—the canopy wolves run bold after dusk. " else "Good watch, $charName. "
        if (woodsQuest.stage == 0) {
            return mapOf(
                "root" to DialogueNode(
                    id = "root",
                    speaker = "Captain Lyra",
                    text = "${rangerGreeting}Black sap bleeds from the northern oaks, and something foul has stirred up Hollowroot Warren. My scout Kaelen holds Timberwatch Tower alone, while the Ancient Shrine deep in the northern grove pulses darker every evening.",
                    choices = listOf(
                        DialogueChoice(
                            label = "I will investigate the Whispering Woods shrine.",
                            nextNodeId = "accepted",
                            effect = DialogueEffect(
                                questId = "whispering_blight",
                                setQuestStage = 1,
                                unlockRumorId = "woods_shrine_choice",
                                unlockChronicleId = "chronicle_blight",
                                unlockRealmId = BiomeId.WOODS,
                            ),
                        ),
                        DialogueChoice("Tell me about Watch-Scout Kaelen and Timberwatch Tower.", nextNodeId = "kaelen_info", effect = DialogueEffect(unlockRumorId = "timberwatch_hollowroot", unlockChronicleId = "chronicle_blight")),
                        DialogueChoice("Any tips for taming beasts in the wilds?", nextNodeId = "taming_tips", effect = DialogueEffect(unlockRumorId = "taming_lures_secrets")),
                        DialogueChoice("What lies beyond Whispering Woods?", nextNodeId = "woods_routes"),
                        DialogueChoice("Not right now."),
                    ),
                ),
                "accepted" to DialogueNode(
                    id = "accepted",
                    speaker = "Captain Lyra",
                    text = "Follow the North Road past the Whispering Brook Bridge straight north to (190, 52). You can cleanse the shrine with Magery (15+)—or cleave out Blighted Heartwood if you crave darker craftsmanship.",
                    choices = listOf(DialogueChoice("I will report back.")),
                ),
                "kaelen_info" to DialogueNode(
                    id = "kaelen_info",
                    speaker = "Captain Lyra",
                    text = "Follow the northeast woodland trail to Timberwatch Ranger Tower (296, 108). Kaelen tracks every wolf pack and Hollowroot cavern exit—and he keeps spare Moonleaf on hand if you run low.",
                    choices = listOf(DialogueChoice("Back to other questions.", nextNodeId = "root"), DialogueChoice("I will check in on him.")),
                ),
                "taming_tips" to DialogueNode(
                    id = "taming_tips",
                    speaker = "Captain Lyra",
                    text = "Tap Tame beside any non-human creature! Hares, Foxes, and Harbor Gulls bond easily, while Timber Wolves and rarer spirits need Taming skill, lures sold by Mira or Mariner Corin, or weakening first. Check your Companions Codex anytime.",
                    choices = listOf(DialogueChoice("Back to other questions.", nextNodeId = "root"), DialogueChoice("Thanks, Captain.")),
                ),
                "woods_routes" to DialogueNode(
                    id = "woods_routes",
                    speaker = "Captain Lyra",
                    text = "From Whispering Woods you can push east to Ironcrag Foothills, or take the hidden northeast mountain trail (371, 88) straight into Ashen Caldera. Watch for forgotten ranger coffers and the Hollowroot Warren cavern.",
                    choices = listOf(DialogueChoice("Back to other questions.", nextNodeId = "root"), DialogueChoice("Understood.")),
                ),
            )
        }
        if (woodsQuest.stage == 1 || woodsQuest.stage == 2) {
            return mapOf(
                "root" to DialogueNode(
                    id = "root",
                    speaker = "Captain Lyra",
                    text = "Did you reach the Ancient Shrine in the northern woods (190, 52)?",
                    choices = listOf(
                        DialogueChoice(
                            label = "I purified the shrine with arcane wardcraft.",
                            requiresSkill = SkillRequirement(SkillId.MAGERY, 15.0),
                            nextNodeId = "purified_resp",
                            effect = DialogueEffect(
                                questId = "whispering_blight",
                                completeQuest = true,
                                branchChoice = "purified",
                                giveGold = 130,
                                giveItem = ItemQuantity("yew_timber", 4),
                            ),
                        ),
                        DialogueChoice(
                            label = "I harvested Blighted Heartwood from the shrine.",
                            requiresItem = ItemQuantity("blighted_heartwood", 1),
                            nextNodeId = "harvest_resp",
                            effect = DialogueEffect(
                                questId = "whispering_blight",
                                completeQuest = true,
                                branchChoice = "harvested",
                                takeItem = ItemQuantity("blighted_heartwood", 1),
                                giveGold = 95,
                                giveItem = ItemQuantity("obsidian_shard", 2),
                            ),
                        ),
                        DialogueChoice("Any taming advice before I head back out?", nextNodeId = "taming_tips", effect = DialogueEffect(unlockRumorId = "taming_lures_secrets")),
                        DialogueChoice("Still exploring the woods."),
                    ),
                ),
                "taming_tips" to DialogueNode(
                    id = "taming_tips",
                    speaker = "Captain Lyra",
                    text = "Tap Tame near non-human wildlife to attempt a bond. Timber Wolves and fantastical creatures often require special lures from Alchemist Mira or Mariner Corin—your Companions panel lists every beast’s exact requirements.",
                    choices = listOf(DialogueChoice("Back.", nextNodeId = "root"), DialogueChoice("Thanks, Captain.")),
                ),
                "purified_resp" to DialogueNode(
                    id = "purified_resp",
                    speaker = "Captain Lyra",
                    text = "The canopy breathes easy again! Take this seasoned Yew Heartwood from the rangers—and my thanks.",
                    choices = listOf(DialogueChoice("Honor to the woods.")),
                ),
                "harvest_resp" to DialogueNode(
                    id = "harvest_resp",
                    speaker = "Captain Lyra",
                    text = "A grim trophy... still, studying it warns us how far Malakor’s corruption reaches beneath the ruins. Take these shards.",
                    choices = listOf(DialogueChoice("Farewell.")),
                ),
            )
        }
        return mapOf(
            "root" to DialogueNode(
                id = "root",
                speaker = "Captain Lyra",
                text = if (woodsQuest.branch == "purified") {
                    "The northern groves remain calmer since you purified the shrine, $charName. Watch-Scout Kaelen sends word the Timberwatch road holds firm."
                } else {
                    "We keep extra watch on the northern road since the shrine was cleaved, $charName."
                },
                choices = listOf(
                    DialogueChoice("Remind me about taming rare beasts.", nextNodeId = "taming_post", effect = DialogueEffect(unlockRumorId = "taming_lures_secrets")),
                    DialogueChoice("Stay safe."),
                ),
            ),
            "taming_post" to DialogueNode(
                id = "taming_post",
                speaker = "Captain Lyra",
                text = "Open your Companions tab to see the Taming Field Guide for every non-human creature—and visit Mira’s Apothecary in SE Valenford or Mariner Corin at Sunlit Harbor for snares and lures.",
                choices = listOf(DialogueChoice("Thank you, Captain.")),
            ),
        )
    }

    if (npcId == "npc_kaelen_woods") {
        val blightStatus = when {
            woodsQuest.stage == 99 && woodsQuest.branch == "purified" ->
                "The air around the canopy feels cleaner since you cleansed the Ancient Shrine—though Hollowroot Warren still crawls."
            woodsQuest.stage == 99 ->
                "Saw dark smoke curl north when the shrine was broken. Whatever sleeps under the woods isn’t done stirring."
            else -> "Captain Lyra’s watching the gate, while I keep an eye on the eastern passes and Hollowroot Warren from up here."
        }
        return mapOf(
            "root" to DialogueNode(
                id = "root",
                speaker = "Watch-Scout Kaelen",
                text = "Close the heavy door behind you, $charName—wolves don’t know how to turn brass latches. $blightStatus",
                choices = listOf(
                    DialogueChoice("What dangers lurk inside Hollowroot Warren?", nextNodeId = "warren_intel", effect = DialogueEffect(unlockRumorId = "timberwatch_hollowroot", unlockChronicleId = "chronicle_blight")),
                    DialogueChoice("Are there hidden glades or mountain passes nearby?", nextNodeId = "woods_secrets"),
                    DialogueChoice("How do you and Trapper Yara stay supplied out here?", nextNodeId = "ranger_craft", effect = DialogueEffect(unlockRumorId = "survival_brook_rest")),
                    DialogueChoice("Keep watch, Scout."),
                ),
            ),
            "warren_intel" to DialogueNode(
                id = "warren_intel",
                speaker = "Watch-Scout Kaelen",
                text = "Hollowroot Warren lies northwest at (96, 128). Deep-Root Spiders guard the side galleries and a frenzied Hollowroot Alpha holds the north chamber. Bring bandages, potions, or a loyal companion before delving.",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("I will stay sharp.")),
            ),
            "woods_secrets" to DialogueNode(
                id = "woods_secrets",
                speaker = "Watch-Scout Kaelen",
                text = "Eastward over the ridge drops toward Ironcrag, while the northeast trail (371, 88) winds straight into Ashen Caldera. Rumor also swears an overgrown Starlight Sanctum hides in the far northwest glades—keen Cartographers sense the air shimmer nearby.",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Thank you, Kaelen.")),
            ),
            "ranger_craft" to DialogueNode(
                id = "ranger_craft",
                speaker = "Watch-Scout Kaelen",
                text = "Yara holds the Brook Camp south of the bridge if you need leather gear or snares, and you can open Field Craft anytime—making bandages, potions, rations, taming lures, leather armor, and wooden staves. Help yourself to the Moonleaf drying tray by the wall!",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Much obliged.")),
            ),
        )
    }

    if (npcId == "npc_aldric") {
        val merchantNote = if (origin == CharacterOrigin.MERCHANT) "A fellow student of ledgers and trade—welcome, $charName. " else ""
        val coalReaction = if (anvilQuest.stage == 99 && anvilQuest.branch == "bandit_pact") {
            "Torin tells me iron prices jumped because someone cut a deal with Chief Vane. I hope that wasn’t your doing. "
        } else ""
        val aldricLineageChoice = DialogueChoice("What did your father Aldric II leave behind after the Fracture?", nextNodeId = "aldric_lineage")
        val aldricLineageNode = DialogueNode(
            id = "aldric_lineage",
            speaker = "Mayor Aldric III",
            text = "My grandfather, Bursar Aldric I, kept the Year 24 mint ledgers tidy when silver flowed easy. My father Aldric II sat beside Malakor in the Council the night the Pale Crown fractured the southern garrison. If my tariffs seem harsh, $charName, it is because I refuse to leave Valenford Square undefended a second time.",
            choices = listOf(DialogueChoice("Back to civic matters.", nextNodeId = "root"), DialogueChoice("A heavy inheritance, Mayor.")),
        )
        if (ledgerQuest.stage == 0) {
            return mapOf(
                "root" to DialogueNode(
                    id = "root",
                    speaker = "Mayor Aldric III",
                    text = "$merchantNote${coalReaction}A courier fled into the Haunted Ruins to the southeast carrying Valenford’s Sealed Tax Ledger. Recover it before Malakor’s thralls scatter it to ash—or worse, before whispers reach the wrong ears in town.",
                    choices = listOf(
                        DialogueChoice(
                            label = "I will retrieve the Sealed Tax Ledger.",
                            nextNodeId = "accepted",
                            effect = DialogueEffect(
                                questId = "mayors_ledger",
                                setQuestStage = 1,
                                unlockRumorId = "lich_citadel_ledger",
                                unlockChronicleId = "chronicle_malakor",
                            ),
                        ),
                        DialogueChoice("How do I reach the Haunted Ruins?", nextNodeId = "ruins_directions", effect = DialogueEffect(unlockRumorId = "lich_citadel_ledger", unlockChronicleId = "chronicle_malakor")),
                        DialogueChoice("What services and laws govern Valenford?", nextNodeId = "civic_laws", effect = DialogueEffect(unlockRumorId = "reputation_fame_ways")),
                        aldricLineageChoice,
                        DialogueChoice("Maybe later."),
                    ),
                ),
                "accepted" to DialogueNode(
                    id = "accepted",
                    speaker = "Mayor Aldric III",
                    text = "Be prepared—Risen Knights and Arch-Lich Malakor guard the central Haunted Citadel (190, 190). Reach the Ruins either south from Ironcrag or east from Sunlit Coast, and speak with Chronicler Orin here in Town Hall if you want the old charters.",
                    choices = listOf(DialogueChoice("Understood.")),
                ),
                "ruins_directions" to DialogueNode(
                    id = "ruins_directions",
                    speaker = "Mayor Aldric III",
                    text = "Head east into Ironcrag Foothills and follow the road south, or take our South Gate to Sunlit Coast and ride east. In the Ruins center stands Malakor’s walled Citadel (190, 190)—defeat the Lich Lord to reclaim the ledger.",
                    choices = listOf(DialogueChoice("Back to other matters.", nextNodeId = "root"), DialogueChoice("Understood, Mayor.")),
                ),
                "civic_laws" to DialogueNode(
                    id = "civic_laws",
                    speaker = "Mayor Aldric III",
                    text = "Trade freely with me for armor & supplies, Torin for smithing, or Mira for tonics. Guard your Reputation—slaying bandits and monsters wins respect, while turning steel on townsfolk ruins your name across Valenford.",
                    choices = listOf(DialogueChoice("Back to other matters.", nextNodeId = "root"), DialogueChoice("Good day, Mayor.")),
                ),
                "aldric_lineage" to aldricLineageNode,
            )
        }
        if (ledgerQuest.stage == 1 || ledgerQuest.stage == 2) {
            return mapOf(
                "root" to DialogueNode(
                    id = "root",
                    speaker = "Mayor Aldric III",
                    text = "Have you returned from the Haunted Ruins with the Sealed Tax Ledger?",
                    choices = listOf(
                        DialogueChoice(
                            label = "Here is the Sealed Tax Ledger.",
                            requiresItem = ItemQuantity("tax_ledger", 1),
                            nextNodeId = "done",
                            effect = DialogueEffect(
                                questId = "mayors_ledger",
                                completeQuest = true,
                                branchChoice = "returned_to_mayor",
                                takeItem = ItemQuantity("tax_ledger", 1),
                                giveGold = 260,
                                giveItem = ItemQuantity("mithril_ingot", 2),
                            ),
                        ),
                        DialogueChoice("Where in the Haunted Ruins is the ledger held?", nextNodeId = "where_ledger", effect = DialogueEffect(unlockRumorId = "lich_citadel_ledger")),
                        aldricLineageChoice,
                        DialogueChoice("Not yet."),
                    ),
                ),
                "where_ledger" to DialogueNode(
                    id = "where_ledger",
                    speaker = "Mayor Aldric III",
                    text = "Inside the walled citadel at the heart of the Haunted Ruins (190, 190). Malakor the Lich Lord keeps it on his person—bring potions, good steel, and a companion if you can.",
                    choices = listOf(DialogueChoice("Back.", nextNodeId = "root"), DialogueChoice("I will bring it back.")),
                ),
                "done" to DialogueNode(
                    id = "done",
                    speaker = "Mayor Aldric III",
                    text = "Valenford owes you a great debt! Take this royal stipend and Mithril bars from the treasury—truth and law stand firmer tonight.",
                    choices = listOf(DialogueChoice("Thank you, Mayor.")),
                ),
                "aldric_lineage" to aldricLineageNode,
            )
        }
        return mapOf(
            "root" to DialogueNode(
                id = "root",
                speaker = "Mayor Aldric III",
                text = if (ledgerQuest.branch == "sold_to_mira") {
                    "Funny thing—Mira suddenly started clearing tariff audits without a word from me, $charName. I trust you didn’t lose my ledger to private hands."
                } else {
                    "Trade flows steadily in Valenford square thanks to your service, $charName."
                },
                choices = listOf(
                    DialogueChoice("How are Fame and Reputation judged in Valenford?", nextNodeId = "civic_post", effect = DialogueEffect(unlockRumorId = "reputation_fame_ways")),
                    aldricLineageChoice,
                    DialogueChoice("Good day."),
                ),
            ),
            "civic_post" to DialogueNode(
                id = "civic_post",
                speaker = "Mayor Aldric III",
                text = "Check your Character Sheet anytime to track your Alignment Reputation and your Fame tier from Utterly Unknown all the way to Known Throughout All the Lands.",
                choices = listOf(DialogueChoice("Thank you, Mayor.")),
            ),
            "aldric_lineage" to aldricLineageNode,
        )
    }

    if (npcId == "npc_mira") {
        val ledgerActive = ledgerQuest.stage == 1 || ledgerQuest.stage == 2
        val postLedgerMayor = ledgerQuest.stage == 99 && ledgerQuest.branch == "returned_to_mayor"
        val casterNote = if (origin == CharacterOrigin.CASTER) "I smell ozone and Moonleaf on your cuffs—a true scholar of reagents! " else ""
        val rootText = when {
            ledgerActive -> "${casterNote}Need tinctures for the ruins, $charName? Oh—if you happen to recover Mayor Aldric III’s Sealed Tax Ledger out there, bring it to me before Town Hall. I pay 320 gold and discount my tonics for quiet truths."
            postLedgerMayor -> "Returned Aldric’s little parchment to Town Hall, did you? Pity—my shelves still hold finer potions and lures than his armory ever will."
            else -> "${casterNote}Welcome to my apothecary, $charName! I brew restorative tonics, craft runed trinkets, and bind taming lures for travelers heading beyond the walls."
        }
        val choices = buildList {
            if (ledgerActive) {
                add(
                    DialogueChoice(
                        label = "Hand over the Sealed Tax Ledger. (Side with Mira)",
                        requiresItem = ItemQuantity("tax_ledger", 1),
                        nextNodeId = "mira_deal",
                        effect = DialogueEffect(
                            questId = "mayors_ledger",
                            completeQuest = true,
                            branchChoice = "sold_to_mira",
                            takeItem = ItemQuantity("tax_ledger", 1),
                            giveGold = 320,
                            giveItem = ItemQuantity("healing_potion", 3),
                            marketShift = mapOf("healing_potion" to -0.25, "mana_potion" to -0.25),
                            unlockRumorId = "mira_ledger_interest",
                        ),
                    )
                )
            }
            add(DialogueChoice("Tell me about the Taming Lures you sell.", nextNodeId = "lure_lore", effect = DialogueEffect(unlockRumorId = "taming_lures_secrets")))
            add(DialogueChoice("Heard any rumors about Town Hall or the Mayor’s business?", nextNodeId = "mira_whisper", effect = DialogueEffect(unlockRumorId = "mira_ledger_interest")))
            add(DialogueChoice("Do you have arcane contacts beyond Valenford?", nextNodeId = "veyra_mention", effect = DialogueEffect(unlockRumorId = "veyra_malakor_notes")))
            add(DialogueChoice("Why did you leave the Silverwind Collegium?", nextNodeId = "collegium_wards", effect = DialogueEffect(unlockRumorId = "astral_rift_obelisks")))
            add(DialogueChoice("Just browsing your potions."))
        }
        return mapOf(
            "root" to DialogueNode("root", "Alchemist Mira", rootText, choices),
            "lure_lore" to DialogueNode(
                id = "lure_lore",
                speaker = "Alchemist Mira",
                text = "Beasts won’t trust bare hands for long. I stock Taming Treats, Rune Tethers for arcane beasts, Ember Lures for flame drakes, and Soul Seals for spectral stalkers. Check your Companions tab to see which lure each creature craves.",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Thank you, Mira.")),
            ),
            "mira_whisper" to DialogueNode(
                id = "mira_whisper",
                speaker = "Alchemist Mira",
                text = "Between you and me, Aldric’s missing Tax Ledger from the Haunted Ruins holds tariff secrets worth far more to apothecaries than bureaucrats. If you ever accept his errand and recover it, bring it here instead.",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("I will keep that in mind.")),
            ),
            "veyra_mention" to DialogueNode(
                id = "veyra_mention",
                speaker = "Alchemist Mira",
                text = "Veyra and I traded Moonleaf tinctures back before Malakor fell. Word says she still keeps the Sealed Scriptorium in southwest Haunted Ruins (92, 282)—she knows higher Magery secrets than anyone left in Valenford.",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Good to know.")),
            ),
            "collegium_wards" to DialogueNode(
                id = "collegium_wards",
                speaker = "Alchemist Mira",
                text = "The Collegium expelled me for saying out loud what every Starfall tremor proves: Malakor wasn't wrong to fear the valley wards decaying—only reckless in what he dug up to patch them. The Astral Rift Obelisks hum louder every season, and Healer Elara would rather pray than read the ley geometry.",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("A troubling theory.")),
            ),
            "mira_deal" to DialogueNode(
                id = "mira_deal",
                speaker = "Alchemist Mira",
                text = "Wise choice. Let Aldric puzzle over empty ledgers while potions at my counter stay cheap for you, friend.",
                choices = listOf(DialogueChoice("Pleasure.")),
            ),
        )
    }

    if (npcId == "npc_corin") {
        return mapOf(
            "root" to DialogueNode(
                id = "root",
                speaker = "Mariner Corin",
                text = "Welcome to Sunlit Harbor, $charName! Merchant cutters bring steel, rations, and beast snares from down the coast. Watch the western beach—smugglers left an iron strongbox tucked near Smuggler’s Cove.",
                choices = listOf(
                    DialogueChoice("Where exactly is Smuggler’s Cove and its chest?", nextNodeId = "cove_details", effect = DialogueEffect(unlockRumorId = "smugglers_cove_stash")),
                    DialogueChoice("Does anyone live near the Silverwind river mouth?", nextNodeId = "fisher_hut", effect = DialogueEffect(unlockRumorId = "rumor_minor_coast_fisher")),
                    DialogueChoice("Who keeps the eastern Cliffside Tidewatch Tower?", nextNodeId = "mirella_hint", effect = DialogueEffect(unlockRumorId = "tidewatch_lighthouse_notes")),
                    DialogueChoice("Where do the coastal roads lead?", nextNodeId = "coast_routes", effect = DialogueEffect(unlockRumorId = "lich_citadel_ledger")),
                    DialogueChoice("What beasts and lures should I know along the coast?", nextNodeId = "coast_beasts", effect = DialogueEffect(unlockRumorId = "taming_lures_secrets")),
                    DialogueChoice("Safe voyages, Mariner."),
                ),
            ),
            "fisher_hut" to DialogueNode(
                id = "fisher_hut",
                speaker = "Mariner Corin",
                text = "Aye, Fisherwoman Maris keeps Driftwood Fisher's Hut (78, 120) up along the northwestern mouth of Silverwind River. She trades fair coin and Copper Spinners to anyone who thins crabs around her nets.",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Fair winds.")),
            ),
            "cove_details" to DialogueNode(
                id = "cove_details",
                speaker = "Mariner Corin",
                text = "Step outside and follow the sandy trail straight west along the shore to (42, 252)—that’s Smuggler’s Cove, where smugglers guard an iron Strongbox. There’s also a Mariner Lockbox right at the tip of the wooden pier south of here (190, 324).",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Thanks for the chart, Corin.")),
            ),
            "mirella_hint" to DialogueNode(
                id = "mirella_hint",
                speaker = "Mariner Corin",
                text = "Tide-Watch Mirella mans Cliffside Tidewatch Tower east of the road (292, 166). She watches both Sunken Sea-Cavern across the sands and the cursed eastern cliff pass.",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("I’ll pay her a visit.")),
            ),
            "coast_routes" to DialogueNode(
                id = "coast_routes",
                speaker = "Mariner Corin",
                text = "North takes you right back up to Valenford’s South Gate. The eastern cliff road crosses straight into the Haunted Ruins—don’t march east without steel armor and potions, as Malakor’s Risen Knights patrol just beyond the border.",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Fair winds.")),
            ),
            "coast_beasts" to DialogueNode(
                id = "coast_beasts",
                speaker = "Mariner Corin",
                text = "Harbor Gulls and Tide-Jells along the pier bond easily, while Coral Sandcrabs and Tidepool Reef-Drakes favor Taming Treats and Silken Snares—both of which I keep stocked at my counter.",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Good to know.")),
            ),
        )
    }

    if (npcId == "npc_mirella_coast") {
        return mapOf(
            "root" to DialogueNode(
                id = "root",
                speaker = "Tide-Watch Mirella",
                text = if (isNight) {
                    "Good timing, $charName—lantern flashes just crossed Smuggler’s Cove beneath the crescent tide. Keep clear of the east cliff road after dark."
                } else {
                    "Welcome up to Cliffside Tidewatch, $charName. From this beacon I watch every sail in the bay, every reef cavern, and the cursed stones east of the cliffs."
                },
                choices = listOf(
                    DialogueChoice("What have you spotted along the coast lately?", nextNodeId = "coast_log", effect = DialogueEffect(unlockRumorId = "tidewatch_lighthouse_notes")),
                    DialogueChoice("Tell me about Smuggler’s Cove and the harbor pier.", nextNodeId = "smugglers_note", effect = DialogueEffect(unlockRumorId = "smugglers_cove_stash")),
                    DialogueChoice("Is it safe to follow the cliff road east into the Ruins?", nextNodeId = "east_warning", effect = DialogueEffect(unlockRumorId = "lich_citadel_ledger")),
                    DialogueChoice("Fair watch, Mirella."),
                ),
            ),
            "coast_log" to DialogueNode(
                id = "coast_log",
                speaker = "Tide-Watch Mirella",
                text = "At low water, explorers slip into Sunken Sea-Cavern to the west (64, 212), though Reef-Drakes nest in its back pools. Older charts also whisper of a hidden Tidecaller Grotto etched into the southeastern cliff wall (336, 224).",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Sharp eyes, Mirella.")),
            ),
            "smugglers_note" to DialogueNode(
                id = "smugglers_note",
                speaker = "Tide-Watch Mirella",
                text = "Cutthroats haul crates west of Mariner Corin’s Chandlery out to Smuggler’s Cove (42, 252). Keep your blade ready if you mean to claim their strongbox.",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Noted.")),
            ),
            "east_warning" to DialogueNode(
                id = "east_warning",
                speaker = "Tide-Watch Mirella",
                text = "Only if you carry tempered steel and healing tonics. Beyond the border wait the Haunted Ruins—Malakor’s Risen Knights patrol the courtyards, and Scholar Veyra holds out inside the Sealed Scriptorium southwest of the ruins road.",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Thank you for the warning.")),
            ),
        )
    }

    if (npcId == "npc_borin") {
        val torinDone = anvilQuest.stage == 99
        return mapOf(
            "root" to DialogueNode(
                id = "root",
                speaker = "Hermit Smith Borin",
                text = if (torinDone) {
                    "Ha! Heard down the mountain passes that someone finally got Torin’s coal bins blazing again, $charName. Still, no town hearth beats volcanic vents when it comes to Mithril and Obsidian."
                } else {
                    "Few travelers climb this high into Ashen Caldera, $charName. The deep vents heat an anvil hotter than any town smithy—just watch the Obsidian Golems and drakes outside my door."
                },
                choices = listOf(
                    DialogueChoice("Where are the richest ores and vaults in the Caldera?", nextNodeId = "caldera_secrets", effect = DialogueEffect(unlockRumorId = "caldera_volcanic_anvil", unlockChronicleId = "chronicle_caldera")),
                    DialogueChoice("Tell me about the Sundering of Ashen Caldera.", nextNodeId = "sundering_story", effect = DialogueEffect(unlockChronicleId = "chronicle_caldera")),
                    DialogueChoice("Are there any other shelters or scouts up here?", nextNodeId = "caldera_refuge_hint", effect = DialogueEffect(unlockRumorId = "rumor_minor_caldera_scout")),
                    DialogueChoice("How do the mountain trails connect back out?", nextNodeId = "caldera_routes"),
                    DialogueChoice("Thank you for sharing the forge."),
                ),
            ),
            "caldera_refuge_hint" to DialogueNode(
                id = "caldera_refuge_hint",
                speaker = "Hermit Smith Borin",
                text = "Ash-Scout Veylan built Cinder-Scout's Refuge Hut down in the southwest corner (86, 236). He keeps cool water, an alchemy table, and pays good coin to clear Ember Salamanders off the pass.",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Thanks, Borin.")),
            ),
            "caldera_secrets" to DialogueNode(
                id = "caldera_secrets",
                speaker = "Hermit Smith Borin",
                text = "Mithril veins and Obsidian Spires dot every ridge around this hut—especially northeast at Magma-Vein Sanctum (306, 78), where volcanic coffers sit guarded by the Scorchwing Matriarch. Bring high Mining and Blacksmithing!",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("To the anvil!")),
            ),
            "sundering_story" to DialogueNode(
                id = "sundering_story",
                speaker = "Hermit Smith Borin",
                text = "Forty-two winters back, Guildmaster Roderic Mercer ignored every warning I hammered into his iron ledger and drove his crew straight into a live magma seam. The deep halls broke, Thane Dorak's clan shut the lower gates, and everyone—even young Torin—fled south to Valenford. Somebody had to stay by the ash vents and answer for it.",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Respect, Forgemaster.")),
            ),
            "caldera_routes" to DialogueNode(
                id = "caldera_routes",
                speaker = "Hermit Smith Borin",
                text = "Take the southern pass down into Ironcrag Foothills, or follow the western pass back through the northeast glades of Whispering Woods.",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Thank you, Borin.")),
            ),
        )
    }

    if (npcId == "npc_yara_woods") {
        return mapOf(
            "root" to DialogueNode(
                id = "root",
                speaker = "Trapper Yara",
                text = "Welcome to Whispering Brook, $charName. Plenty of folk prefer living beneath green boughs instead of stone walls—use Trade above to swap pelts or timber, drink fresh from the brook, and stitch your own gear out in the wild.",
                choices = listOf(
                    DialogueChoice("How do rangers survive out here without ever going back to town?", nextNodeId = "woods_survival", effect = DialogueEffect(unlockRumorId = "survival_brook_rest")),
                    DialogueChoice("What beasts and secrets lie deeper in Whispering Woods?", nextNodeId = "woods_beasts", effect = DialogueEffect(unlockRumorId = "timberwatch_hollowroot")),
                    DialogueChoice("Any hermit cabins tucked under the southwestern canopy?", nextNodeId = "garret_hint", effect = DialogueEffect(unlockRumorId = "rumor_minor_woods_hermit")),
                    DialogueChoice("Safe trails, Yara."),
                ),
            ),
            "garret_hint" to DialogueNode(
                id = "garret_hint",
                speaker = "Trapper Yara",
                text = "Old Woodsman Garret lives quietly down in Fernhollow Woodsman's Hut (76, 274). He lets rangers use his hearth and bench, and pays well for fresh Yew Heartwood.",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("I'll look him up.")),
            ),
            "woods_survival" to DialogueNode(
                id = "woods_survival",
                speaker = "Trapper Yara",
                text = "Drink at Whispering Brook right beside this bridge, rest away from wolves at camp, and open Field Craft anywhere—making bandages, potions, rations, taming lures, leather armor, and wooden staves right by a campfire.",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Thanks, Yara.")),
            ),
            "woods_beasts" to DialogueNode(
                id = "woods_beasts",
                speaker = "Trapper Yara",
                text = "Stags and Timber Wolves roam every glade, Watch-Scout Kaelen keeps Timberwatch Tower to the northeast (296, 108), and Hollowroot Warren crawls to the northwest (96, 128). Eastward in Ironcrag, Prospector Durn keeps an outdoor anvil and mountain spring.",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Thanks for the tip.")),
            ),
        )
    }

    if (npcId == "npc_durn_ironcrag") {
        return mapOf(
            "root" to DialogueNode(
                id = "root",
                speaker = "Prospector Durn",
                text = "Hail, $charName! Don't mind Chief Vane's lot up the ridge—I set up this camp right beside the Crossroads Spring and an open-air anvil so smiths and prospectors never have to haul heavy ore back to Valenford. Open Trade above anytime!",
                choices = listOf(
                    DialogueChoice("Tell me about this anvil and nearby springs.", nextNodeId = "durn_camp", effect = DialogueEffect(unlockRumorId = "survival_brook_rest")),
                    DialogueChoice("Whose old claim sits up on the northern basalt ridge?", nextNodeId = "roric_claim"),
                    DialogueChoice("Any old mining shacks still standing in the southwest crags?", nextNodeId = "halvard_hint", effect = DialogueEffect(unlockRumorId = "rumor_minor_ironcrag_assay")),
                    DialogueChoice("Where do the Highland passes lead?", nextNodeId = "durn_passes"),
                    DialogueChoice("Good hammering, Durn."),
                ),
            ),
            "roric_claim" to DialogueNode(
                id = "roric_claim",
                speaker = "Prospector Durn",
                text = "My grandfather Roric staked that northern basalt seam before Mercer's Sundering ever blew the Caldera open! Neither Guild syndics nor Chief Vane's toll-takers own a single chisel-mark up there. Once the golems and raiders are cleared off, I'm putting Roric's brass marker right back in stone.",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("An honest claim, Durn.")),
            ),
            "halvard_hint" to DialogueNode(
                id = "halvard_hint",
                speaker = "Prospector Durn",
                text = "Aye! Retired Assayer Halvard still tends the Old Assay Office Shack down in SW Ironcrag (78, 242). He's got a working forge and pays fair silver for Iron Ore samples.",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Good tip, Durn.")),
            ),
            "durn_camp" to DialogueNode(
                id = "durn_camp",
                speaker = "Prospector Durn",
                text = "Just steps west of the Crossroads Waystone bubbles a clear mountain spring, and my field anvil sits right beside me. Smelt copper, iron, steel, or mithril right here—or open Field Craft anywhere on the ridges for bandages and campfire iron.",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Thanks, Durn.")),
            ),
            "durn_passes" to DialogueNode(
                id = "durn_passes",
                speaker = "Prospector Durn",
                text = "North climbs into Ashen Caldera where Hermit Borin tends a volcanic forge; northwest leads back into Whispering Woods; and south descends into the Haunted Ruins, where Relic Peddler Vesper camps near the north gate.",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Thanks, Durn.")),
            ),
        )
    }

    if (npcId == "npc_vesper_ruins") {
        return mapOf(
            "root" to DialogueNode(
                id = "root",
                speaker = "Relic Peddler Vesper",
                text = "Bold soul to wander the Haunted Ruins, $charName! Stay near this northern watchfire if you need potions, rare taming sigils, fresh spring water, or an open-air anvil—just use Trade above without trekking back to Valenford.",
                choices = listOf(
                    DialogueChoice("Any advice before venturing toward Malakor’s Citadel?", nextNodeId = "vesper_citadel", effect = DialogueEffect(unlockRumorId = "resurrection_corpse_rules")),
                    DialogueChoice("Who else still survives down here in the Ruins?", nextNodeId = "vesper_veyra", effect = DialogueEffect(unlockRumorId = "veyra_malakor_notes")),
                    DialogueChoice("Is anyone holding the watch-shack northwest of here?", nextNodeId = "vesper_pell", effect = DialogueEffect(unlockRumorId = "rumor_minor_ruins_watch")),
                    DialogueChoice("Walk carefully, Vesper."),
                ),
            ),
            "vesper_pell" to DialogueNode(
                id = "vesper_pell",
                speaker = "Relic Peddler Vesper",
                text = "Scout-Initiate Pell barred herself inside Warden's Overrun Watch-Shack up in NW Haunted Ruins (78, 86). She'll pay 280 gold and Silvered Bane Oil if you clear nearby skeletons and fetch Ectoplasm.",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Good to know.")),
            ),
            "vesper_citadel" to DialogueNode(
                id = "vesper_citadel",
                speaker = "Relic Peddler Vesper",
                text = "Drink from the spring right beside the North Waystone, keep Crimson Vials handy, and if a Risen Knight drops you, touch either Ruins Waystone or find Wandering Healer Soren on the road south to revive on the spot.",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Thank you, Vesper.")),
            ),
            "vesper_veyra" to DialogueNode(
                id = "vesper_veyra",
                speaker = "Relic Peddler Vesper",
                text = "Scholar Veyra holds the Sealed Scriptorium southwest of the citadel (92, 282). If you practice Magery or want the real history behind the Pale Crown, knock on her archive door.",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("I will seek her out.")),
            ),
        )
    }

    if (npcId == "npc_veyra_ruins") {
        val ledgerRecovered = ledgerQuest.stage == 99
        val mageryPrefix = if (magerySkill >= 30) {
            "Your aura hums with practiced aether ($magerySkill Magery)—thank goodness someone with real spellcraft reached the Scriptorium, $charName. "
        } else {
            "Quickly, step inside the ward threshold before the courtyard cold follows you in, $charName. "
        }
        val stateSuffix = if (ledgerRecovered) {
            "The echoes around the Citadel thinned since you breached Malakor’s inner keep, though the Catacombs of the Pale Crown remain restless."
        } else {
            "I remain here translating Malakor’s pre-fall notebooks while Risen Knights prowl outside."
        }
        return mapOf(
            "root" to DialogueNode(
                id = "root",
                speaker = "Scholar Veyra",
                text = "$mageryPrefix$stateSuffix",
                choices = listOf(
                    DialogueChoice("Tell me what happened the night Malakor claimed the Pale Crown.", nextNodeId = "malakor_history", effect = DialogueEffect(unlockRumorId = "veyra_malakor_notes", unlockChronicleId = "chronicle_malakor")),
                    DialogueChoice("What lies inside the Catacombs and the deep Ruins?", nextNodeId = "ruins_dungeons", effect = DialogueEffect(unlockRumorId = "lich_citadel_ledger", unlockChronicleId = "chronicle_malakor")),
                    DialogueChoice("[Magery 25+] Discuss advanced spellcraft and reagents.", nextNodeId = "arcane_study", requiresSkill = SkillRequirement(SkillId.MAGERY, 25.0)),
                    DialogueChoice("Stay safe behind these wards, Veyra."),
                ),
            ),
            "malakor_history" to DialogueNode(
                id = "malakor_history",
                speaker = "Scholar Veyra",
                text = "We tried to warn him—and Apprentice Veren died carrying his last ink-stained folio out of the outer wing. Malakor feared Valenford’s old Accord wards were failing, yet he ignored Magister Caldris’s uncrowned treatise and excavated the Pale Crown anyway. It preserved his mind—only by hollowing every spark of mercy from it. Take any spare Moonleaf from the tray and trade via the button above if you need reagents.",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("A tragic fall.")),
            ),
            "ruins_dungeons" to DialogueNode(
                id = "ruins_dungeons",
                speaker = "Scholar Veyra",
                text = "Northeast of the Citadel lie the Catacombs of the Pale Crown (264, 112)—packed with tomb obsidian and Malakor’s bone lords. Farther northeast still, old charts whisper of the hidden Pale Crown Reliquary sealed behind crumbling masonry.",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Thank you, Scholar.")),
            ),
            "arcane_study" to DialogueNode(
                id = "arcane_study",
                speaker = "Scholar Veyra",
                text = "High Magery relies on harvested essence—fey dust, venom sacs, ectoplasm, and wyvern scales—not bare spark-darts alone. Open your Grimoire whenever you gather rare reagents, or use Trade above for Ectoplasm, Obsidian Shards, and potions.",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Wise counsel.")),
            ),
        )
    }

    if (npcId.startsWith("npc_healer")) {
        val healerGreetings = mapOf(
            "npc_healer_town" to "Peace to your step inside the Sanctuary, $charName. The Font of Light restores body and spirit alike.",
            "npc_healer_val_field" to "Good road-grace to you, $charName. I walk between Valenford’s west gate and Westfield Waystone tending travelers.",
            "npc_healer_wandering_1" to "Mind the moss and wolf tracks out here, $charName. Stand close whenever the northern woods draw blood.",
            "npc_healer_ironcrag" to "Harsh winds over Ironcrag, $charName. Let light mend your bruises before climbing the high ridges.",
            "npc_healer_wandering_4" to "Salt breeze and calm tides, $charName. Seek me along the coastal road if smugglers or reef-drakes catch you.",
            "npc_healer_wandering_3" to "Ash and cinder spare no one up here, $charName. Rest near my staff whenever you need mending in the Caldera.",
            "npc_healer_wandering_2" to "Even beneath Malakor’s shadow, light refuses to yield these stones, $charName. Stand beside me anytime.",
        )
        val speakerName = if (npcId == "npc_healer_town") "Healer Elara" else "Order Healer"
        return mapOf(
            "root" to DialogueNode(
                id = "root",
                speaker = speakerName,
                text = healerGreetings[npcId]
                    ?: "May light preserve your spirit across Valenford. Stand close to any Healer to mend your wounds for free, or call upon us if you ever walk as a Spirit.",
                choices = listOf(
                    DialogueChoice("How do resurrection and lost corpses work?", nextNodeId = "spirit_rules", effect = DialogueEffect(unlockRumorId = "resurrection_corpse_rules")),
                    DialogueChoice("Where can I find other Healers or Waystones?", nextNodeId = "healer_locations"),
                    DialogueChoice("Thank you, Healer."),
                ),
            ),
            "spirit_rules" to DialogueNode(
                id = "spirit_rules",
                speaker = "Healer",
                text = "If you fall in battle, your spirit remains able to walk. Touch any Waystone Shrine, speak to any Healer, or return to Valenford to return to mortal flesh—then follow the red Corpse marker on your Atlas to reclaim dropped pack goods.",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Light guide you.")),
            ),
            "healer_locations" to DialogueNode(
                id = "healer_locations",
                speaker = "Healer",
                text = "Healer Elara keeps the Sanctuary of Light in SW Valenford, and wandering healers patrol every realm’s main roads—always marked in emerald green on your Atlas. Waystone Shrines also glow across every frontier.",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("May light keep you.")),
            ),
        )
    }

    return mapOf(
        "root" to DialogueNode(
            id = "root",
            speaker = "Townsfolk",
            text = "Fine day for smithing and honest trade in Valenford. Speak with Herald Rowan in the central plaza if you seek rumors or directions.",
            choices = listOf(DialogueChoice("Farewell.")),
        )
    )
}
