package com.example.game.data

import com.example.game.model.*

/**
 * Named regional Relic gear awarded from each outer-realm dungeon's Boss-Sealed Inner Sanctum.
 * Merged into ITEM_TEMPLATES in ItemsAndLoadouts.kt.
 */
val DUNGEON_RELIC_TEMPLATES: Map<String, GameItem> = mapOf(
    "relic_elderroot_spear" to GameItem(
        id = "tpl_relic_elderroot_spear",
        templateId = "relic_elderroot_spear",
        name = "Elderroot Hunting Spear",
        category = ItemCategory.EQUIPMENT,
        slot = EquipSlot.WEAPON,
        stackable = false,
        quantity = 1,
        baseValue = 280,
        damage = 24,
        critBonus = 0.14,
        speedMod = 1.07,
        durability = 135,
        maxDurability = 135,
        quality = QualityTier.MASTERWORK,
        visuals = ItemVisuals(
            archetype = ItemArchetype.SPEAR,
            material = MaterialId.STEEL,
            style = VisualStyle.RUNED,
            trim = TrimStyle.GOLD,
            dyeColor = "#15803d",
        ),
        description = "Sylvan Relic from Hollowroot Warren's Inner Sanctum. Ash-hafted mithril-veined spear balanced for long-reach Impale strikes.",
    ),
    "relic_tidecaller_crossbow" to GameItem(
        id = "tpl_relic_tidecaller_crossbow",
        templateId = "relic_tidecaller_crossbow",
        name = "Tidecaller Boarding Crossbow",
        category = ItemCategory.EQUIPMENT,
        slot = EquipSlot.WEAPON,
        stackable = false,
        quantity = 1,
        baseValue = 320,
        damage = 28,
        critBonus = 0.16,
        speedMod = 1.04,
        durability = 140,
        maxDurability = 140,
        quality = QualityTier.MASTERWORK,
        visuals = ItemVisuals(
            archetype = ItemArchetype.CROSSBOW,
            material = MaterialId.STEEL,
            style = VisualStyle.RUNED,
            trim = TrimStyle.AZURE,
            dyeColor = "#0369a1",
        ),
        description = "Maritime Relic from Sunken Sea-Cavern's Inner Sanctum. Salt-proofed steel prod crossbow prized by Accord harbor wardens.",
    ),
    "relic_ironcrag_warhammer" to GameItem(
        id = "tpl_relic_ironcrag_warhammer",
        templateId = "relic_ironcrag_warhammer",
        name = "Ironcrag Breaker Warhammer",
        category = ItemCategory.EQUIPMENT,
        slot = EquipSlot.WEAPON,
        stackable = false,
        quantity = 1,
        baseValue = 420,
        damage = 34,
        critBonus = 0.12,
        speedMod = 0.96,
        durability = 160,
        maxDurability = 160,
        quality = QualityTier.MASTERWORK,
        visuals = ItemVisuals(
            archetype = ItemArchetype.WARHAMMER,
            material = MaterialId.MITHRIL,
            style = VisualStyle.RUNED,
            trim = TrimStyle.GOLD,
            dyeColor = "#b45309",
        ),
        description = "Highland Relic from the Collapsed Mithril Mineshaft Sanctum. Shatters stone armor and guard stances with seismic force.",
    ),
    "relic_cinderheart_greatsword" to GameItem(
        id = "tpl_relic_cinderheart_greatsword",
        templateId = "relic_cinderheart_greatsword",
        name = "Cinderheart Runed Greatsword",
        category = ItemCategory.EQUIPMENT,
        slot = EquipSlot.WEAPON,
        stackable = false,
        quantity = 1,
        baseValue = 540,
        damage = 40,
        critBonus = 0.15,
        magicBonus = 6,
        speedMod = 0.98,
        durability = 175,
        maxDurability = 175,
        quality = QualityTier.MASTERWORK,
        visuals = ItemVisuals(
            archetype = ItemArchetype.GREATSWORD,
            material = MaterialId.OBSIDIAN,
            style = VisualStyle.RUNED,
            trim = TrimStyle.CRIMSON,
            dyeColor = "#c2410c",
        ),
        description = "Volcanic Relic from Magma-Vein Sanctum. Forged in Caldera vents with ember-etched channels that cleave through heavy plate.",
    ),
    "relic_palecrown_signet" to GameItem(
        id = "tpl_relic_palecrown_signet",
        templateId = "relic_palecrown_signet",
        name = "Pale Crown Accord Signet",
        category = ItemCategory.EQUIPMENT,
        slot = EquipSlot.RING,
        stackable = false,
        quantity = 1,
        baseValue = 620,
        damage = 8,
        armor = 7,
        critBonus = 0.12,
        magicBonus = 14,
        speedMod = 1.05,
        durability = 200,
        maxDurability = 200,
        quality = QualityTier.MASTERWORK,
        visuals = ItemVisuals(
            archetype = ItemArchetype.GEM_RING,
            material = MaterialId.OBSIDIAN,
            style = VisualStyle.RUNED,
            trim = TrimStyle.GOLD,
            dyeColor = "#9333ea",
        ),
        description = "Ancient Relic from the Catacombs of the Pale Crown. Pre-fall Arcanist seal granting martial precision, armor, and arcane power.",
    ),
)

/**
 * 15 readable lore books & Inner Sanctum Saga tablets across all five outer-realm hubs and dungeons.
 * Merged into LORE_BOOKS in QuestsAndLoreBooksData.kt.
 */
val FRONTIER_LORE_BOOKS: Map<String, LoreBookEntry> = mapOf(
    // --- Timberwatch Ranger Tower (Whispering Woods) ---
    "book_timberwatch_patrol_log" to LoreBookEntry(
        id = "book_timberwatch_patrol_log",
        title = "Timberwatch Ranger Patrol Log",
        subtitle = "Leather-Bound Watchtower Ledger",
        author = "Watch-Scout Kaelen",
        location = "Timberwatch Ranger Tower",
        unlocksChronicleId = "chronicle_accord",
        unlocksRumorId = "timberwatch_hollowroot",
        insightSkill = SkillId.ARCHERY,
        pages = listOf(
            "14th of Leaf-Fall: Wolf packs driven south from the Hollowroot ravine no longer flee torchlight. Trackers spotted moss-grown iron portcullises deep inside the warren—relics of the Old Accord ranger caches.",
            "21st of Leaf-Fall: Fletcher Oswin tested yew-shaft venom arrows along the northern creek. Remind all recruits: hold your bow draw until the golden Sweet-Spot glint before releasing, and never march into the warren without checking the east and west wall alcoves.",
        ),
    ),
    "book_hollowroot_field_notes" to LoreBookEntry(
        id = "book_hollowroot_field_notes",
        title = "Field Notes on the Hollowroot Warren",
        subtitle = "Pinned Survey Folio",
        author = "Fletcher Oswin",
        location = "Timberwatch Ranger Tower",
        unlocksRumorId = "woods_shrine_choice",
        insightSkill = SkillId.SURVIVAL,
        pages = listOf(
            "Whoever carved Hollowroot Warren built two iron seal levers into the flanking caves—west and east—to keep timber beasts out of the north lair. Both must be thrown before the Alpha's gate lifts.",
            "Note on stonework: The old mortar on the eastern root-wall is spiderwebbed with cracks. One solid heavy strike or spear thrust should cave it in and open the smuggled ranger alcove behind it.",
        ),
    ),
    // --- Sunlit Harbor & Tidewatch (Sunlit Coast) ---
    "book_saltreach_tide_ledger" to LoreBookEntry(
        id = "book_saltreach_tide_ledger",
        title = "Saltreach Tide & Wreckage Ledger",
        subtitle = "Brine-Stained Chandlery Logbook",
        author = "Quartermaster Halia",
        location = "Sunlit Harbor Chandlery",
        unlocksRumorId = "smugglers_cove_stash",
        insightSkill = SkillId.MERCANTILE,
        pages = listOf(
            "Spring Neap Tide: Three merchant cutters bound for Valenford veered toward Smuggler's Cove after false amber lanterns flickered along the west shoal. Mariner Corin insists the reef freebooters haul their prize chests straight into the Sunken Sea-Cavern.",
            "Provision Note: Keep salt-cod stew hot on the chandlery hearth and brine-salve stocked on the alchemy table—travelers stepping off the pier arrive chilled to the bone after coastal squalls.",
        ),
    ),
    "book_tidewatch_signal_manual" to LoreBookEntry(
        id = "book_tidewatch_signal_manual",
        title = "Tidewatch Beacon & Sea-Cavern Charts",
        subtitle = "Brass-Clasped Lighthouse Manual",
        author = "Tide-Watch Mirella",
        location = "Cliffside Tidewatch Tower",
        unlocksRumorId = "tidewatch_lighthouse_notes",
        insightSkill = SkillId.CARTOGRAPHY,
        pages = listOf(
            "One steady white flame signals clear passage into Sunlit Harbor; two pulsing amber flares warn of Leviathan surf or smuggler raiders in the western cove.",
            "Chart Addendum: The Sunken Sea-Cavern hides twin tidal pressure seals behind dart-trapped corridors. Time your dodge-roll through the dart jets, depress the runes, and check the weakened sea-wall on the western flank.",
        ),
    ),
    // --- Ironcrag Eastern Watchtower (Ironcrag Foothills) ---
    "book_ironcrag_garrison_roll" to LoreBookEntry(
        id = "book_ironcrag_garrison_roll",
        title = "Ironcrag Highland Garrison Roll",
        subtitle = "Iron-Bound Outpost Register",
        author = "Quartermaster Orla",
        location = "Eastern Watchtower Garrison",
        unlocksRumorId = "ironcrag_vane_pact",
        insightSkill = SkillId.TACTICS,
        pages = listOf(
            "Garrison Standing Order: Every soldier patrolling the basalt passes must carry a heavy bludgeon or warhammer—raider shield-bearers and stone golems laugh off glancing light cuts unless you shatter their guard.",
            "Outpost Amenity Notice: The barracks field anvil, rivet bench, stew hearth, and bunk cots remain open to any sworn courier of the Valenford Accord.",
        ),
    ),
    "book_mithril_shaft_survey" to LoreBookEntry(
        id = "book_mithril_shaft_survey",
        title = "Survey of the Collapsed Mithril Shaft",
        subtitle = "Dwarven-Ink Mining Blueprint",
        author = "Prospector Durn",
        location = "Eastern Watchtower Garrison",
        unlocksChronicleId = "chronicle_caldera",
        insightSkill = SkillId.MINING,
        pages = listOf(
            "Before the tremor sealed Level Two, our foremen installed twin counterweight levers and spiked corridor wards to deter Ironcrag raiders from looting the mithril vault.",
            "Foreman's Secret Mark: A fissured seam of shale on the east gallery conceals our emergency blasting stash—break through the cracked masonry and you'll find rich mithril ore and a locked foreman's coffer.",
        ),
    ),
    // --- Caldera Forge Outpost (Ashen Caldera) ---
    "book_borin_obsidian_notes" to LoreBookEntry(
        id = "book_borin_obsidian_notes",
        title = "Borin's Obsidian Tempering Notes",
        subtitle = "Charred Copper-Plate Folio",
        author = "Hermit Smith Borin",
        location = "Caldera Forge Outpost",
        unlocksChronicleId = "chronicle_caldera",
        unlocksRumorId = "caldera_volcanic_anvil",
        insightSkill = SkillId.BLACKSMITHING,
        pages = listOf(
            "Volcanic obsidian shatters under dry cold steel, yet when quenched beside Frost Oil and welded with mithril flux in Caldera vent air, it yields blades that hold an edge for a century.",
            "To Torin, should he ever climb this ridge: I left my bunk cot warm and Ember-Alchemist Talia tending the distillation bench. The Magma-Vein Sanctum still holds the First Accord's fire-seal behind the Matriarch's roost.",
        ),
    ),
    "book_magma_vein_seal_chronicle" to LoreBookEntry(
        id = "book_magma_vein_seal_chronicle",
        title = "Chronicle of the Magma-Vein Seal",
        subtitle = "Ash-Etched Alchemical Ledger",
        author = "Ember-Alchemist Talia",
        location = "Caldera Forge Outpost",
        insightSkill = SkillId.ALCHEMY,
        pages = listOf(
            "The floor grates inside Magma-Vein Sanctum vent superheated gas on a rhythmic three-second pulse. Watch the amber glow before the flames erupt—a swift dodge-roll clears the grate unscathed.",
            "Rime Oil and Frost Arrows slow Ash Wyverns and Salamanders mid-swoop. Search the fractured basalt wall in the west wing for an ancient smith's obsidian alcove.",
        ),
    ),
    // --- Scholar's Sealed Scriptorium (Haunted Ruins) ---
    "book_pale_crown_treatise" to LoreBookEntry(
        id = "book_pale_crown_treatise",
        title = "Treatise on the Pale Crown & Bone-Wards",
        subtitle = "Silver-Ward Archive Volume",
        author = "Scholar Veyra",
        location = "Scholar's Sealed Scriptorium",
        unlocksChronicleId = "chronicle_malakor",
        unlocksRumorId = "veyra_malakor_notes",
        insightSkill = SkillId.MAGERY,
        pages = listOf(
            "Malakor forged the Pale Crown from a shard of pre-Accord star-obsidian buried beneath the Catacombs. Its aura binds fallen captains to eternal service and projects lethal rune-zones across the stone floor.",
            "Silver Blade Oil and Silver Arrows disrupt spectral armor and Risen Knights by nearly half again their normal bite. Coat your steel before descending into the Catacombs.",
        ),
    ),
    "book_scriptorium_last_dispatches" to LoreBookEntry(
        id = "book_scriptorium_last_dispatches",
        title = "Last Dispatches Before the Citadel Fell",
        subtitle = "Order of Light War Diary",
        author = "Warden-Paladin Cassian",
        location = "Scholar's Sealed Scriptorium",
        unlocksRumorId = "lich_citadel_ledger",
        insightSkill = SkillId.PARRYING,
        pages = listOf(
            "Day 41 of the Siege: Lord Marshal Vaelor stood at the inner bridge until Malakor's pale halo broke his will. Our surviving vanguard withdrew to Veyra's Scriptorium, lighting blessed braziers to keep the undead at bay.",
            "Tactical Entry: Inside the Pale Crown Catacombs, two bone-ward seals guard the crypt warden's hall. Strike the cracked ossuary brickwork on the east flank to recover the Order's hidden reliquary.",
        ),
    ),
    // --- 5 Boss-Sealed Inner Sanctum Main Saga Lore Tablets ---
    "book_sanctum_hollowroot_tablet" to LoreBookEntry(
        id = "book_sanctum_hollowroot_tablet",
        title = "Tablet of the Sylvan Accord",
        subtitle = "Inner Sanctum Pillar · Hollowroot Warren",
        author = "Warden-Elder Elowen",
        location = "Hollowroot Warren Inner Sanctum",
        unlocksChronicleId = "chronicle_accord",
        insightSkill = SkillId.ARCHERY,
        pages = listOf(
            "Carved in living heartwood: 'Here the Rangers of Whispering Woods swore their bow and spear to Valenford's First Anvil. While root drinks rain, no shadow from the south shall cross the brook unchallenged.'",
            "Saga Clue: Beneath the carved vow lies an etching of three interlocking seals—Root, Tide, and Crag—pointing toward Sunlit Coast's Sunken Sea-Cavern for the second pillar of the Accord.",
        ),
    ),
    "book_sanctum_seacavern_tablet" to LoreBookEntry(
        id = "book_sanctum_seacavern_tablet",
        title = "Tablet of the Maritime Oath",
        subtitle = "Inner Sanctum Pillar · Sunken Sea-Cavern",
        author = "Admiral Isolde Tidecaller",
        location = "Sunken Sea-Cavern Inner Sanctum",
        unlocksChronicleId = "chronicle_sunken_mint",
        insightSkill = SkillId.CARTOGRAPHY,
        pages = listOf(
            "Chiseled into salt-blue granite: 'By lantern, keel, and tide-chart, Sunlit Harbor binds its coin and steel to the Valenford Accord. Smugglers may claim our coves for a season, never our vault.'",
            "Saga Clue: The tide-seal bears the mason's mark of Ironcrag's deep mithril miners—linking the coastal mint directly to the highland vaults east of Valenford.",
        ),
    ),
    "book_sanctum_mithrilmine_tablet" to LoreBookEntry(
        id = "book_sanctum_mithrilmine_tablet",
        title = "Tablet of the Highland Forge-Vow",
        subtitle = "Inner Sanctum Pillar · Collapsed Mithril Mine",
        author = "Thane Dorak Stone-Heart",
        location = "Collapsed Mithril Mineshaft Inner Sanctum",
        unlocksChronicleId = "chronicle_caldera",
        insightSkill = SkillId.BLACKSMITHING,
        pages = listOf(
            "Stamped in silver-inlaid basalt: 'From this seam came the mithril veins poured into Valenford's First Anvil. When war strikes the lowlands, the mountain hammers answer.'",
            "Saga Clue: An engraved arrow points north toward the Ashen Caldera, noting that only Master Borin's volcanic forge retains the heat to reunite the three broken Accord Seals.",
        ),
    ),
    "book_sanctum_magmavein_tablet" to LoreBookEntry(
        id = "book_sanctum_magmavein_tablet",
        title = "Tablet of the Volcanic Quench",
        subtitle = "Inner Sanctum Pillar · Magma-Vein Sanctum",
        author = "Hermit Smith Borin",
        location = "Magma-Vein Sanctum Inner Sanctum",
        unlocksChronicleId = "chronicle_caldera",
        insightSkill = SkillId.ALCHEMY,
        pages = listOf(
            "Burned cleanly into obsidian glass: 'Fire breaks lesser iron and proves true Accord steel. Here we tempered the ward-core meant to outlast our children's children.'",
            "Saga Clue: A final verse warns that Arch-Arcanist Malakor copied these tempering runes in secret—twisting them to crown himself inside the southern Catacombs.",
        ),
    ),
    "book_sanctum_catacombs_tablet" to LoreBookEntry(
        id = "book_sanctum_catacombs_tablet",
        title = "Tablet of the Uncrowned Arcanist",
        subtitle = "Inner Sanctum Pillar · Pale Crown Catacombs",
        author = "Magister Caldris & Pre-Fall Malakor",
        location = "Catacombs of the Pale Crown Inner Sanctum",
        unlocksChronicleId = "chronicle_malakor",
        insightSkill = SkillId.MAGERY,
        pages = listOf(
            "Etched in trembling script: 'If this crown claims my mind as it claimed its makers, let whoever unseals this sanctum carry my signet back to Valenford's First Anvil—shatter the crown, or seal it deeper than I dared.'",
            "Saga Clue: You have uncovered the final Inner Sanctum testimony across the Six Realms. Armed with this knowledge and relic power, face Malakor in the Haunted Citadel.",
        ),
    ),
)

/**
 * 5 new local frontier hub NPCs with bespoke visual appearances and ambient day/night barks.
 * Merged into NPC_PROFILES in NpcProfilesAndDialogues.kt.
 */
val FRONTIER_NPC_PROFILES: Map<String, NpcProfile> = mapOf(
    "npc_oswin_timberwatch" to NpcProfile(
        id = "npc_oswin_timberwatch",
        title = "Timberwatch Master Fletcher",
        faction = "Silverwind Rangers",
        dispositionNote = "Keen-eyed bowyer who carves yew shafts and tracks every hidden trail in the woods.",
        mannerism = "Feathers a fresh venom-tipped arrow beside the watchtower bench.",
        gender = CharacterGender.MALE,
        hairStyle = HairStyle.SHORT,
        facialHair = FacialHairStyle.STUBBLE,
        chestArchetype = ItemArchetype.JERKIN,
        chestMaterial = MaterialId.LEATHER,
        chestTrim = TrimStyle.BRASS,
        headArchetype = ItemArchetype.HOOD,
        headMaterial = MaterialId.LEATHER,
        headDye = "#166534",
        cloakColor = "#14532d",
        weaponArchetype = ItemArchetype.BOW,
        weaponMaterial = MaterialId.YEW,
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "Need special arrows or a balanced spear before delving Hollowroot?",
                "My workbench and the tower cot are open to every Accord scout!",
            ),
            night = listOf("Warm your boots by the Timberwatch hearth—wolves prowl thick after dusk."),
        ),
    ),
    "npc_halia_harbor" to NpcProfile(
        id = "npc_halia_harbor",
        title = "Harbor Provisioner & Apothecary",
        faction = "Sunlit Mariners Guild",
        dispositionNote = "Warm, salt-savvy quartermaster who brews sea-mist salves and hot fish chowder.",
        mannerism = "Stirs a copper pot of saffron bisque while tallying harbor barrels.",
        gender = CharacterGender.FEMALE,
        hairStyle = HairStyle.PONYTAIL,
        facialHair = FacialHairStyle.NONE,
        chestArchetype = ItemArchetype.TUNIC,
        chestMaterial = MaterialId.LEATHER,
        chestTrim = TrimStyle.AZURE,
        cloakColor = "#0369a1",
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "Fresh brine-oils, galley stew, and a dry hammock right inside the Chandlery!",
                "Careful in the Sunken Sea-Cavern—smugglers wired dart traps down both flanks.",
            ),
            night = listOf("Harbor lamps stay lit till dawn for late boats and weary travelers."),
        ),
    ),
    "npc_orla_ironcrag" to NpcProfile(
        id = "npc_orla_ironcrag",
        title = "Highland Garrison Quartermaster",
        faction = "Guild of the First Anvil",
        dispositionNote = "No-nonsense veteran smith-soldier keeping the Eastern Watchtower armed and supplied.",
        mannerism = "Tests the balance of a heavy steel warhammer against her gauntlet.",
        gender = CharacterGender.FEMALE,
        hairStyle = HairStyle.SHORT,
        facialHair = FacialHairStyle.NONE,
        chestArchetype = ItemArchetype.HAUBERK,
        chestMaterial = MaterialId.STEEL,
        chestTrim = TrimStyle.BRASS,
        headArchetype = ItemArchetype.IRONHELM,
        headMaterial = MaterialId.STEEL,
        headDye = "#7f1d1d",
        cloakColor = "#7f1d1d",
        weaponArchetype = ItemArchetype.WARHAMMER,
        weaponMaterial = MaterialId.STEEL,
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "Garrison anvil's hot and the barracks cot is dry—gear up before the Mithril Mine!",
                "Bring a warhammer or Fury stance if Ironcrag shield-bearers block your path.",
            ),
            night = listOf("Highland winds bite hard at night; step inside the watchtower."),
        ),
    ),
    "npc_talia_caldera" to NpcProfile(
        id = "npc_talia_caldera",
        title = "Volcanic Blade-Oil Alchemist",
        faction = "Guild of the First Anvil",
        dispositionNote = "Intense, inventive alchemist distilling frost-wards and ember-oils beside Borin's anvil.",
        mannerism = "Swirls a glowing vial of azure Rime Oil over the stone distillation rack.",
        gender = CharacterGender.FEMALE,
        hairStyle = HairStyle.LONG,
        facialHair = FacialHairStyle.NONE,
        chestArchetype = ItemArchetype.TUNIC,
        chestMaterial = MaterialId.OBSIDIAN,
        chestTrim = TrimStyle.CRIMSON,
        chestStyle = VisualStyle.RUNED,
        cloakColor = "#9a3412",
        offhandArchetype = ItemArchetype.ARCANE_ORB,
        offhandMaterial = MaterialId.OBSIDIAN,
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "Coat your steel in Rime Oil before stepping into Magma-Vein Sanctum!",
                "Watch the amber glow on those volcanic floor grates—dodge-roll right through the blast.",
            ),
            night = listOf("Caldera vents glow brightest after dark—ideal light for distilling."),
        ),
    ),
    "npc_cassian_ruins" to NpcProfile(
        id = "npc_cassian_ruins",
        title = "Order of Light Vanguard",
        faction = "Order of Light",
        dispositionNote = "Steadfast paladin guarding Scholar Veyra's Scriptorium against the Citadel undead.",
        mannerism = "Wipes gleaming Argent Silver Oil along the edge of his broadsword.",
        gender = CharacterGender.MALE,
        hairStyle = HairStyle.SHORT,
        facialHair = FacialHairStyle.SHORT_BEARD,
        chestArchetype = ItemArchetype.PLATE,
        chestMaterial = MaterialId.MITHRIL,
        chestTrim = TrimStyle.GOLD,
        cloakColor = "#312e81",
        weaponArchetype = ItemArchetype.BROADSWORD,
        weaponMaterial = MaterialId.MITHRIL,
        offhandArchetype = ItemArchetype.KITESHIELD,
        offhandMaterial = MaterialId.MITHRIL,
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "Silver steel and steady parries break Malakor's knights—rest here whenever you must.",
                "Two bone-ward seals lock the Pale Crown Catacombs; seek the cracked wall on the east flank.",
            ),
            night = listOf("Hold fast to the Scriptorium light; dawn always returns."),
        ),
    ),
    "npc_brokk_envoy" to NpcProfile(
        id = "npc_brokk_envoy",
        title = "Deep-Gate Factor",
        faction = "Ironcrag Miners",
        dispositionNote = "Sole dwarven trade factor remaining topside since Thane Dorak's clan sealed the lower gates after Guildmaster Roderic Mercer's caldera disaster.",
        mannerism = "Braids soot-darkened beard rings absentmindedly whenever surface mining is mentioned.",
        gender = CharacterGender.MALE,
        hairStyle = HairStyle.SHORT,
        facialHair = FacialHairStyle.BRAIDED_BEARD,
        chestArchetype = ItemArchetype.HAUBERK,
        chestMaterial = MaterialId.IRON,
        chestTrim = TrimStyle.BRASS,
        cloakColor = "#44403c",
        weaponArchetype = ItemArchetype.WARHAMMER,
        weaponMaterial = MaterialId.IRON,
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "One clean ton of ember-coal above ground is worth ten broken vows below.",
                "Surface guilds forget why Thane Dorak hammered the Deep Gates shut.",
            ),
            night = listOf("Basalt holds its cold longer than dwarven stone holds a grudge."),
        ),
    ),
    "npc_renna_shipwright" to NpcProfile(
        id = "npc_renna_shipwright",
        title = "Reef-Hull Wright",
        faction = "Sunlit Mariners Guild",
        dispositionNote = "Master ship-carpenter troubled by Eamon's Abyssal Warning after local divers hauled a clapperless brass ship-bell from the outer reef.",
        mannerism = "Taps oak hull planking with a caulking mallet to listen for hollow rot.",
        gender = CharacterGender.FEMALE,
        hairStyle = HairStyle.BRAID,
        facialHair = FacialHairStyle.NONE,
        chestArchetype = ItemArchetype.JERKIN,
        chestMaterial = MaterialId.LEATHER,
        chestTrim = TrimStyle.AZURE,
        cloakColor = "#155e75",
        ambientBarks = NpcAmbientBarks(
            day = listOf(
                "Double-caulked oak and tarred hemp—Barret's reef doesn't forgive thin hulls!",
                "Never haul bronze off the outer shoal unless Tide-Watch Mirella blesses it.",
            ),
            night = listOf("Hear that low brass hum when the tide turns? I swear it isn't the wind."),
        ),
    ),
)

/**
 * Multi-branch, weather- and Main-Saga-aware dialogues for the 5 new outer-realm hub NPCs.
 */
fun buildFrontierNpcDialogueTree(
    npcId: String,
    quests: List<QuestProgress>,
    ctx: DialogueContext,
): Map<String, DialogueNode>? {
    val charName = ctx.appearance?.name?.ifBlank { "Traveler" } ?: "Traveler"
    val sagaStage = quests.firstOrNull { it.id == "main_accord_saga" }?.stage ?: 0
    val perks = getCivicReputationPerks(ctx.reputation)
    val roomFeeLabel = if (perks.freeInnStays) "Complimentary · ${perks.civicTitle ?: "Respected"}" else "10g"
    val songFeeLabel = if (perks.freeMinstrelSongs) "Complimentary · ${perks.civicTitle ?: "Renowned"}" else "12g"
    val civicAck = perks.civicTitle?.let { "An honor hosting a $it out here on the frontier! " } ?: ""
    val weatherLine = when (ctx.weather) {
        WeatherKind.STORM -> "Wild storm outside—glad you made it indoors. "
        WeatherKind.RAIN -> "Steady rain drumming on the roof today. "
        WeatherKind.FOG -> "Thick mist creeping along the frontier road. "
        WeatherKind.BLIZZARD -> "Freezing gusts off the ridges—warm yourself by the hearth! "
        WeatherKind.HEATWAVE -> "Blistering air out there; fill your waterskin before marching on. "
        WeatherKind.CLEAR -> when (ctx.dayPhase) {
            DayPhase.NIGHT -> "Quiet watch under the stars tonight. "
            DayPhase.DUSK -> "Dusk settles fast out on the frontier. "
            else -> ""
        }
    }

    fun shelterEveningChoices(rumorId: String): List<DialogueChoice> = listOf(
        DialogueChoice(
            label = "Reserve an outpost bunk & hot ration ($roomFeeLabel)",
            nextNodeId = "shelter_lodging",
            effect = DialogueEffect(bookTavernLodging = true),
        ),
        DialogueChoice(
            label = "Share a Hearthside Ballad & travel chorus ($songFeeLabel — 6m buff)",
            nextNodeId = "shelter_ballad",
            effect = DialogueEffect(commissionMinstrelBuff = true),
        ),
        DialogueChoice(
            label = "Roll travel dice (Crown & Bones)",
            nextNodeId = "__OPEN_DICE__",
            effect = DialogueEffect(unlockRumorId = rumorId),
        ),
    )

    fun shelterEveningNodes(speaker: String, flavorStay: String, flavorSong: String): Map<String, DialogueNode> = mapOf(
        "shelter_lodging" to DialogueNode(
            id = "shelter_lodging",
            speaker = speaker,
            text = if (perks.freeInnStays) {
                "$flavorStay On Valenford's Accord charter, no ${perks.civicTitle ?: "friend of the Watch"} pays for shelter under our roof."
            } else {
                "$flavorStay Fair coin for warm soup, dry blankets, and a full night's recovery."
            },
            choices = listOf(DialogueChoice("Back to other topics.", nextNodeId = "root"), DialogueChoice("Rest well.")),
        ),
        "shelter_ballad" to DialogueNode(
            id = "shelter_ballad",
            speaker = speaker,
            text = "$flavorSong Nothing lifts trail weariness faster than good timber, steady fire, and an old Accord chorus (+12% Speed, +20% Regen & +8% Skill XP for 6m).",
            choices = listOf(DialogueChoice("Back to other topics.", nextNodeId = "root"), DialogueChoice("Onward with lighter boots!")),
        ),
    )

    return when (npcId) {
        "npc_oswin_timberwatch" -> mapOf(
            "root" to DialogueNode(
                id = "root",
                speaker = "Fletcher Oswin",
                text = "${weatherLine}${civicAck}Welcome to Timberwatch Ranger Tower, $charName. Kaelen watches the northern trails while I keep our fletching bench, stew hearth, and bunk cot ready for any scout braving Whispering Woods.",
                choices = listOf(
                    DialogueChoice("What awaits inside Hollowroot Warren?", nextNodeId = "warren_tips", effect = DialogueEffect(unlockRumorId = "timberwatch_hollowroot")),
                    DialogueChoice("Tell me about the tower's working stations.", nextNodeId = "hub_tour"),
                    DialogueChoice("How do I get the most out of bows and spears?", nextNodeId = "martial_tips"),
                ) + shelterEveningChoices("tavern_crown_and_bones") + listOf(
                    DialogueChoice("Safe watch, Oswin."),
                ),
            ),
            "warren_tips" to DialogueNode(
                id = "warren_tips",
                speaker = "Fletcher Oswin",
                text = "Hollowroot Warren's been expanded by the old Accord tunnels: pull the West Lever and step on the East Pressure Rune to raise the northern Boss Vault gate! Watch for timed floor spikes in the wing passages, and strike the cracked eastern stone wall—there's a hidden smuggler alcove behind it. Once the Elderroot Alpha falls, the Inner Sanctum behind its lair will unseal!",
                choices = listOf(
                    DialogueChoice("Pin Hollowroot Warren on my Atlas.", nextNodeId = "root", effect = DialogueEffect(pinWaypoint = CustomWaypoint(BiomeId.WOODS, 96.0, 128.0, "Hollowroot Warren"))),
                    DialogueChoice("Back to other questions.", nextNodeId = "root"),
                ),
            ),
            "hub_tour" to DialogueNode(
                id = "hub_tour",
                speaker = "Fletcher Oswin",
                text = "Feel free to use everything here: my Fletching Bench crafts special arrows and leather gear (+15% XP), the Ranger Hearth cooks hot rations, the Rain Barrel refills hydration, and the Ranger Bunk Cot lets you rest right here without hiking back to Valenford. Read our Patrol Log and Field Notes on the shelves too!",
                choices = listOf(DialogueChoice("Appreciated, Oswin.", nextNodeId = "root")),
            ),
            "martial_tips" to DialogueNode(
                id = "martial_tips",
                speaker = "Fletcher Oswin",
                text = "Hold Strike with a bow until the golden Sweet-Spot bar shines—that weak-spot release punches straight through armor! And if you find the Elderroot Spear hidden in the Warren's Inner Sanctum, its Skewer technique pierces whole packs in a line.",
                choices = listOf(DialogueChoice("Good advice.", nextNodeId = "root")),
            ),
        ) + shelterEveningNodes(
            speaker = "Fletcher Oswin",
            flavorStay = "Our dry cedar bunks and hot venison broth are ready beside the arrow-hearth.",
            flavorSong = "My scouts still whistle Minstrel Barden's Border Ranger Ballad while stringing yew bows!",
        )

        "npc_halia_harbor" -> mapOf(
            "root" to DialogueNode(
                id = "root",
                speaker = "Quartermaster Halia",
                text = "${weatherLine}${civicAck}Step into Sunlit Harbor Chandlery, $charName! Corin handles arms and gear while I tend the galley hearth, brine-alchemy table, and dry hammocks for travelers working the Sunlit Coast.",
                choices = listOf(
                    DialogueChoice("Any tips for surviving the Sunken Sea-Cavern?", nextNodeId = "cavern_tips", effect = DialogueEffect(unlockRumorId = "smugglers_cove_stash")),
                    DialogueChoice("What stations can I use in the Chandlery?", nextNodeId = "hub_tour"),
                    DialogueChoice("Any word on the Accord and the Coast?", nextNodeId = "saga_note", effect = DialogueEffect(unlockRumorId = "tidewatch_lighthouse_notes")),
                ) + shelterEveningChoices("tavern_crown_and_bones") + listOf(
                    DialogueChoice("Fair winds, Halia."),
                ),
            ),
            "cavern_tips" to DialogueNode(
                id = "cavern_tips",
                speaker = "Quartermaster Halia",
                text = "Freebooters rigged venom-dart floor traps down both flanks of the Sunken Sea-Cavern—watch the green telegraph shimmer and Dodge-Roll right across! Throw the West Lever and step on the East Rune Plate to lift the Boss Gate. And give the cracked western cave wall a solid strike—smugglers walled up a treasure alcove there. Defeating the Abyssal Tide-Drake unseals the Inner Sanctum!",
                choices = listOf(
                    DialogueChoice("Pin Sunken Sea-Cavern on my Atlas.", nextNodeId = "root", effect = DialogueEffect(pinWaypoint = CustomWaypoint(BiomeId.COAST, 64.0, 212.0, "Sunken Sea-Cavern"))),
                    DialogueChoice("Back to other questions.", nextNodeId = "root"),
                ),
            ),
            "hub_tour" to DialogueNode(
                id = "hub_tour",
                speaker = "Quartermaster Halia",
                text = "Our Galley Hearth is hot for cooking coastal fish, my Brine Alchemy Table brews potions and blade oils (+15% Alchemy XP), the Rigging Bench crafts cordage and gear, and the Sailor's Hammock restores your Rest and Health. Don't miss the Tide Ledger on the counter!",
                choices = listOf(DialogueChoice("Thank you, Halia.", nextNodeId = "root")),
            ),
            "saga_note" to DialogueNode(
                id = "saga_note",
                speaker = "Quartermaster Halia",
                text = if (sagaStage >= 3) "Word reached the pier that you're rebuilding the First Accord! The inner sanctum behind the Sea-Cavern's boss still guards an old Maritime Oath tablet and the Tidecaller Boarding Crossbow." else "Old harbor charts say the First Accord sealed a relic vault deep behind the Sunken Sea-Cavern—only sailors brave enough to best its Tide-Drake ever see the inside.",
                choices = listOf(DialogueChoice("I'll see it unsealed.", nextNodeId = "root")),
            ),
        ) + shelterEveningNodes(
            speaker = "Quartermaster Halia",
            flavorStay = "A dry canvas hammock by the galley stove will chase the sea-damp right out of your boots.",
            flavorSong = "Every skipper along Sunlit Coast keeps time to Barden's Tidecaller Shanty!",
        )

        "npc_orla_ironcrag" -> mapOf(
            "root" to DialogueNode(
                id = "root",
                speaker = "Quartermaster Orla",
                text = "${weatherLine}${civicAck}Stand tall, $charName—welcome to the Eastern Watchtower Garrison. Between Chief Vane's raiders and the Collapsed Mithril Mineshaft, we keep this fortress stocked with a working forge anvil, hot stew, and dry cots.",
                choices = listOf(
                    DialogueChoice("Brief me on the Collapsed Mithril Mineshaft.", nextNodeId = "mine_tips", effect = DialogueEffect(unlockRumorId = "ironcrag_vane_pact")),
                    DialogueChoice("What garrison facilities can I use here?", nextNodeId = "hub_tour"),
                    DialogueChoice("How do I break highland shield-bearers and golems?", nextNodeId = "tactics_tips"),
                ) + shelterEveningChoices("minstrel_hearth_ballads") + listOf(
                    DialogueChoice("Hold the ridge, Quartermaster."),
                ),
            ),
            "mine_tips" to DialogueNode(
                id = "mine_tips",
                speaker = "Quartermaster Orla",
                text = "The dwarven miners wired counterweight levers and pressure seals into the West and East galleries to lock down the deep vault. Spike traps guard the cross-tunnels—time your dash between thrusts. Keep an eye on the east gallery for a cracked shale wall hiding the foreman's mithril alcove, and slay the Shaft Boss to unseal the Inner Sanctum and claim the Ironcrag Breaker Warhammer!",
                choices = listOf(
                    DialogueChoice("Pin Collapsed Mithril Mineshaft on my Atlas.", nextNodeId = "root", effect = DialogueEffect(pinWaypoint = CustomWaypoint(BiomeId.IRONCRAG, 108.0, 66.0, "Collapsed Mithril Mineshaft"))),
                    DialogueChoice("Back to other questions.", nextNodeId = "root"),
                ),
            ),
            "hub_tour" to DialogueNode(
                id = "hub_tour",
                speaker = "Quartermaster Orla",
                text = "Smelt and repair at our Garrison Field Anvil, craft straps and kits at the Siege Workbench, cook on the Mess Hearth, stash extra ore in the Courier Vault, and grab full rest on the Barracks Cot. Check our Garrison Roll and Durn's Mine Survey on the shelves too.",
                choices = listOf(DialogueChoice("Solid outpost, Orla.", nextNodeId = "root")),
            ),
            "tactics_tips" to DialogueNode(
                id = "tactics_tips",
                speaker = "Quartermaster Orla",
                text = "When an Ironcrag Raider raises a glowing cyan shield guard, switch to Fury Stance or unleash your Weapon Technique to shatter their guard and Sunder their armor. Better yet, tap Parry right as a heavy blow lands to stun them for a massive Riposte!",
                choices = listOf(DialogueChoice("I'll put that to use.", nextNodeId = "root")),
            ),
        ) + shelterEveningNodes(
            speaker = "Quartermaster Orla",
            flavorStay = "A warm garrison cot out of the highland sleet and fresh hearthloaf from the mess kettle.",
            flavorSong = "The whole watch bangs tankards to the Hammer-Chorus of Ironcrag Ridge!",
        )

        "npc_talia_caldera" -> mapOf(
            "root" to DialogueNode(
                id = "root",
                speaker = "Ember-Alchemist Talia",
                text = "${weatherLine}${civicAck}Careful of the flasks, $charName! While Master Borin hammers obsidian at the anvil, I keep the Caldera Outpost supplied with Rime Oils, flame-wards, hot rations, and a cool ash-cloth cot.",
                choices = listOf(
                    DialogueChoice("What hazards wait inside Magma-Vein Sanctum?", nextNodeId = "sanctum_tips", effect = DialogueEffect(unlockRumorId = "caldera_volcanic_anvil")),
                    DialogueChoice("Show me what I can craft or use in this outpost.", nextNodeId = "hub_tour"),
                    DialogueChoice("Which oils and arrows work best in the Caldera?", nextNodeId = "oil_tips"),
                ) + shelterEveningChoices("valenford_civic_honors") + listOf(
                    DialogueChoice("Stay cool, Talia."),
                ),
            ),
            "sanctum_tips" to DialogueNode(
                id = "sanctum_tips",
                speaker = "Ember-Alchemist Talia",
                text = "Magma-Vein Sanctum vents rhythmic flame floor grates across both puzzle wings—watch for the orange ember warning before flames erupt! Throw the West Lever and depress the East Pressure Rune to lift the Matriarch's Vault Gate, and smash the cracked western basalt wall for a hidden obsidian chamber. Slay the Scorchwing Matriarch to unseal the Inner Sanctum holding the Cinderheart Runed Greatsword!",
                choices = listOf(
                    DialogueChoice("Pin Magma-Vein Sanctum on my Atlas.", nextNodeId = "root", effect = DialogueEffect(pinWaypoint = CustomWaypoint(BiomeId.CALDERA, 306.0, 76.0, "Magma-Vein Sanctum"))),
                    DialogueChoice("Back to other questions.", nextNodeId = "root"),
                ),
            ),
            "hub_tour" to DialogueNode(
                id = "hub_tour",
                speaker = "Ember-Alchemist Talia",
                text = "Borin's Anvil handles obsidian smithing, my Volcanic Alchemy Table brews Blade Oils and Elixirs (+15% Alchemy XP), the Cinder Hearth cooks spicy Caldera meals, the Quench Basin cools your thirst, and the Outpost Cot lets you recover right here on the rim.",
                choices = listOf(DialogueChoice("Thank you, Talia.", nextNodeId = "root")),
            ),
            "oil_tips" to DialogueNode(
                id = "oil_tips",
                speaker = "Ember-Alchemist Talia",
                text = "Coat melee weapons in Rime (Frost) Oil or load Frost Arrows to chill Ash Wyverns and slow their swoops. If you're heading south to the Haunted Ruins next, stock up on Argent Silver Oil—undead dread silver!",
                choices = listOf(DialogueChoice("Noted!", nextNodeId = "root")),
            ),
        ) + shelterEveningNodes(
            speaker = "Ember-Alchemist Talia",
            flavorStay = "Cool ash-linen blankets and chilled spring water—everything a scorched climber needs.",
            flavorSong = "Even Borin hums along to that old Accord forge-ballad when the magma vents settle!",
        )

        "npc_cassian_ruins" -> mapOf(
            "root" to DialogueNode(
                id = "root",
                speaker = "Warden-Paladin Cassian",
                text = "${weatherLine}${civicAck}Light preserve you, $charName. Scholar Veyra and I hold this Sealed Scriptorium as the last bright sanctuary in the Haunted Ruins. Rest, brew silver wards, and prepare before facing the Catacombs or Malakor's Citadel.",
                choices = listOf(
                    DialogueChoice("Tell me what lies inside the Pale Crown Catacombs.", nextNodeId = "catacombs_tips", effect = DialogueEffect(unlockRumorId = "veyra_malakor_notes")),
                    DialogueChoice("What sanctuary stations are inside the Scriptorium?", nextNodeId = "hub_tour"),
                    DialogueChoice("How do I prepare for Malakor and the undead?", nextNodeId = "citadel_tips", effect = DialogueEffect(unlockRumorId = "lich_citadel_ledger")),
                ) + shelterEveningChoices("night_watch_restitution") + listOf(
                    DialogueChoice("Walk in the Light, Cassian."),
                ),
            ),
            "catacombs_tips" to DialogueNode(
                id = "catacombs_tips",
                speaker = "Warden-Paladin Cassian",
                text = "The Catacombs of the Pale Crown guard Malakor's oldest pre-fall vault. Timed flame and spike traps line both ossuary wings—use Dodge-Roll i-frames to slip past them. Activate the West Lever and East Pressure Seal to unlock the Crypt Warden's chamber, shatter the cracked ossuary wall on the east flank for the Order's hidden stash, and defeat the boss to open the Inner Sanctum holding the Pale Crown Accord Signet!",
                choices = listOf(
                    DialogueChoice("Pin Pale Crown Catacombs on my Atlas.", nextNodeId = "root", effect = DialogueEffect(pinWaypoint = CustomWaypoint(BiomeId.RUINS, 264.0, 112.0, "Pale Crown Catacombs"))),
                    DialogueChoice("Back to other questions.", nextNodeId = "root"),
                ),
            ),
            "hub_tour" to DialogueNode(
                id = "hub_tour",
                speaker = "Warden-Paladin Cassian",
                text = "Use our Sanctified Alchemy Table to distill Silver Oils and Astral Nectar, repair kits at the Runic Workbench, warm rations at the Vigil Hearth, drink from the Blessed Basin, and recover fully on the Sanctuary Cot. Read Veyra's Treatise and my Last Dispatches on the lecterns.",
                choices = listOf(DialogueChoice("Gratitude, Paladin.", nextNodeId = "root")),
            ),
            "citadel_tips" to DialogueNode(
                id = "citadel_tips",
                speaker = "Warden-Paladin Cassian",
                text = if (sagaStage >= 7) "With the Reforged Anvil Core near completion, coat your weapon in Argent Silver Oil—it deals 45% bonus damage to undead and spectral foes! Watch Malakor's multi-phase ground telegraphs and keep Dodge ready when his phase bar hits 62% and 30%." else "Coat your blades in Argent Silver Oil and carry Silver Arrows against Risen Knights. Parrying a skeleton's heavy cleave staggers them wide open for a golden Riposte!",
                choices = listOf(DialogueChoice("I'll be ready.", nextNodeId = "root")),
            ),
        ) + shelterEveningNodes(
            speaker = "Warden-Paladin Cassian",
            flavorStay = "Take the sanctified cot behind our ward-brazier—not even Malakor's shades cross these thresholds.",
            flavorSong = "A quiet hymn of the First Accord keeps fear from freezing the blood in the Ruins.",
        )

        "npc_brokk_envoy" -> mapOf(
            "root" to DialogueNode(
                id = "root",
                speaker = "Brokk Coppervein",
                text = "${weatherLine}${civicAck}Hold your pick quiet a moment, $charName. I am Brokk Coppervein, last dwarven trade factor working topside beside Ironcrag's surface shafts.",
                choices = listOf(
                    DialogueChoice("Why did Thane Dorak seal the Deep Gates?", nextNodeId = "brokk_dorak_oath", effect = DialogueEffect(unlockChronicleId = "chronicle_caldera")),
                    DialogueChoice("What keeps you trading with the surface miners?", nextNodeId = "brokk_trade"),
                    DialogueChoice("Stone keep you, Brokk."),
                ),
            ),
            "brokk_dorak_oath" to DialogueNode(
                id = "brokk_dorak_oath",
                speaker = "Brokk Coppervein",
                text = "Thane Dorak Stone-Heart swore the Ember-Coal Oath beside Forgemaster Dunstan over a hundred winters back. Then forty-two years ago, Guildmaster Roderic Mercer ignored Hermit Smith Borin's warnings and pierced a live magma seam beneath Caldera. Our clan rolled the basalt doors shut—swearing they stay barred until honest hammers honor the mountain again.",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("An oath worth remembering.")),
            ),
            "brokk_trade" to DialogueNode(
                id = "brokk_trade",
                speaker = "Brokk Coppervein",
                text = "Prospector Durn and Old Halvard swing honest picks—not like Mercer's syndics or Chief Vane's toll-takers. So long as honest steel flows south to Valenford, I keep the Ember-Coal tally balanced on my slate.",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Fair weight, Brokk.")),
            ),
        )

        "npc_renna_shipwright" -> mapOf(
            "root" to DialogueNode(
                id = "root",
                speaker = "Shipwright Renna",
                text = "${weatherLine}${civicAck}Mind the oak shavings and tar pots, $charName! Every cutter sailing past Sunlit Harbor needs double-caulked strakes before braving the outer reef.",
                choices = listOf(
                    DialogueChoice("What did divers pull off Commodore Barret's reef?", nextNodeId = "renna_bell", effect = DialogueEffect(unlockChronicleId = "chronicle_sunken_abyss")),
                    DialogueChoice("Any advice on hullwork or coastal weather?", nextNodeId = "renna_hulls", effect = DialogueEffect(unlockChronicleId = "chronicle_sunken_storm_log")),
                    DialogueChoice("Steady mallet, Renna."),
                ),
            ),
            "renna_bell" to DialogueNode(
                id = "renna_bell",
                speaker = "Shipwright Renna",
                text = "A clapperless brass ship-bell slick with cold green barnacles—just like Tidewatcher Eamon warned in his Abyssal notes! Even with no tongue inside, it hums whenever fog rolls past the drydock pier. I locked it behind oak wedges until someone smarter than me decides what to do with it.",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Best left silent.")),
            ),
            "renna_hulls" to DialogueNode(
                id = "renna_hulls",
                speaker = "Shipwright Renna",
                text = "Commodore Barret ignored Admiral Isolde's scarlet storm lanterns and split the Gilded Gale across the teeth out west. Respect the harbor beacon, seal every seam with pine pitch, and keep dry wool cloaks below deck.",
                choices = listOf(DialogueChoice("Ask something else.", nextNodeId = "root"), DialogueChoice("Fair winds, Renna.")),
            ),
        )

        else -> null
    }
}

