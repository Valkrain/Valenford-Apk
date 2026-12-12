package com.example.game.data

import com.example.game.model.*

// ============================================================
// FISHING EXPANSION ITEM TEMPLATES & WEIGHTS
// (Merged into ITEM_TEMPLATES & ITEM_WEIGHTS in ItemsAndLoadouts.kt)
// ============================================================

val FISHING_EXPANSION_ITEM_TEMPLATES: Map<String, GameItem> = mapOf(
    // --- NEW FISH SPECIES (18 Added -> 30 Total across 5 Tiers) ---
    "fish_perch" to GameItem(
        id = "tpl_fish_perch", templateId = "fish_perch", name = "Pebble Perch",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 11,
        healHp = 12, restoreFood = 20,
        description = "Tier I Stream Catch. Striped gravel-bed perch; restores 20 Food & 12 HP.",
    ),
    "fish_dace" to GameItem(
        id = "tpl_fish_dace", templateId = "fish_dace", name = "Reed Dace",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 13,
        healHp = 12, healStam = 14, restoreFood = 22,
        description = "Tier I Marsh Catch. Agile woodland swimmer; restores 22 Food, 14 Stamina & 12 HP.",
    ),
    "fish_catfish" to GameItem(
        id = "tpl_fish_catfish", templateId = "fish_catfish", name = "Mudshell Catfish",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 15,
        healHp = 18, restoreFood = 30,
        description = "Tier I Marsh Catch. Hearty whiskered bottom-feeder; restores 30 Food & 18 HP.",
    ),
    "fish_walleye" to GameItem(
        id = "tpl_fish_walleye", templateId = "fish_walleye", name = "Copperhead Walleye",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 25,
        healHp = 22, healMp = 16, restoreFood = 38,
        description = "Tier II Highland Catch. Bright-eyed crag predator; restores 38 Food, 22 HP & 16 MP.",
    ),
    "fish_mackerel" to GameItem(
        id = "tpl_fish_mackerel", templateId = "fish_mackerel", name = "Tidal Mackerel",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 24,
        healHp = 18, healStam = 22, restoreFood = 36,
        description = "Tier II Coastal Catch. Fast pelagic swimmer; restores 36 Food, 22 Stamina & 18 HP.",
    ),
    "fish_lamprey" to GameItem(
        id = "tpl_fish_lamprey", templateId = "fish_lamprey", name = "Bog Lamprey",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 26,
        healHp = 16, healMp = 24, restoreFood = 34,
        description = "Tier II Marsh Catch. Twilight bog eel valued by alchemists; restores 34 Food & 24 MP.",
    ),
    "fish_salmon" to GameItem(
        id = "tpl_fish_salmon", templateId = "fish_salmon", name = "Silver-Gilled Salmon",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 42,
        healHp = 32, healStam = 26, restoreFood = 54,
        description = "Tier III Stream Catch. Rich pink river migrant; restores 54 Food, 32 HP & 26 Stamina.",
    ),
    "fish_barracuda" to GameItem(
        id = "tpl_fish_barracuda", templateId = "fish_barracuda", name = "Kelp-Back Barracuda",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 44,
        healHp = 30, healStam = 30, restoreFood = 52,
        description = "Tier III Coastal Catch. Fierce reef sprinter; restores 52 Food, 30 HP & 30 Stamina.",
    ),
    "fish_grayling" to GameItem(
        id = "tpl_fish_grayling", templateId = "fish_grayling", name = "Whisperfin Grayling",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 46,
        healHp = 22, healMp = 36, restoreFood = 48,
        description = "Tier III Mystic Catch. Fey-pollen sailfin; restores 48 Food, 36 MP & 22 HP.",
    ),
    "fish_sailfish" to GameItem(
        id = "tpl_fish_sailfish", templateId = "fish_sailfish", name = "Suncrest Sailfish",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 72,
        healHp = 44, healStam = 42, restoreFood = 68,
        description = "Tier IV Coastal Trophy. Blazing blue billfish prized by coastal lords.",
    ),
    "fish_coelacanth" to GameItem(
        id = "tpl_fish_coelacanth", templateId = "fish_coelacanth", name = "Magma-Scale Coelacanth",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 76,
        healHp = 52, healStam = 30, restoreFood = 66,
        description = "Tier IV Thermal Trophy. Basalt-armored living fossil from volcanic depths.",
    ),
    "fish_lanternfish" to GameItem(
        id = "tpl_fish_lanternfish", templateId = "fish_lanternfish", name = "Phantom Lanternfish",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 78,
        healHp = 32, healMp = 52, restoreFood = 58,
        description = "Tier IV Abyssal Trophy. Spectral deepwater catch glowing with trench-fire.",
    ),
    "fish_void_arowana" to GameItem(
        id = "tpl_fish_void_arowana", templateId = "fish_void_arowana", name = "Sovereign Void-Arowana",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 115,
        healHp = 48, healMp = 64, restoreFood = 78,
        description = "Tier V Apex Catch. Star-trailed mystic sovereign of shadowy pools.",
    ),
    "fish_kraken_spawn" to GameItem(
        id = "tpl_fish_kraken_spawn", templateId = "fish_kraken_spawn", name = "Tempest Kraken-Spawn",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 128,
        healHp = 60, healStam = 55, restoreFood = 82,
        description = "Tier V Apex Catch. Storm-born sea tentacled terror; coveted by grandmaster chefs.",
    ),
    "fish_star_oarfish" to GameItem(
        id = "tpl_fish_star_oarfish", templateId = "fish_star_oarfish", name = "Starforged Oarfish",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 136,
        healHp = 55, healMp = 65, restoreFood = 85,
        description = "Tier V Apex Catch. Silver-crested abyssal ribbon serpent gleaming like mithril.",
    ),
    "fish_caldera_wyrmeel" to GameItem(
        id = "tpl_fish_caldera_wyrmeel", templateId = "fish_caldera_wyrmeel", name = "Elder Caldera Wyrm-Eel",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 148,
        healHp = 68, healStam = 50, restoreFood = 86,
        description = "Tier V Apex Catch. Ember-shedding draconic eel from boiling caldera vents.",
    ),
    "fish_tide_emperor" to GameItem(
        id = "tpl_fish_tide_emperor", templateId = "fish_tide_emperor", name = "Crowned Tide-Emperor",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 165,
        healHp = 70, healMp = 55, healStam = 50, restoreFood = 92,
        description = "Tier V Apex Catch. Gilded sovereign of the Sunlit Coast bearing a coral crown.",
    ),
    "fish_celestial_leviathan" to GameItem(
        id = "tpl_fish_celestial_leviathan", templateId = "fish_celestial_leviathan", name = "Celestial Leviathan",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 220,
        healHp = 90, healMp = 90, healStam = 75, restoreFood = 100,
        description = "Tier V Pinnacle Apex Catch. Mythic firmament-scaled leviathan whispered of in Valenford ballads.",
    ),

    // --- 6 LEVEL-GATED FISHING RODS ---
    "oak_fishing_rod" to GameItem(
        id = "tpl_oak_fishing_rod", templateId = "oak_fishing_rod", name = "Oak Angler's Rod",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.OFFHAND, stackable = false, quantity = 1, baseValue = 24,
        visuals = ItemVisuals(ItemArchetype.FISHING_ROD, MaterialId.OAK, VisualStyle.CLASSIC, TrimStyle.NONE, "#8b5a2b"),
        quality = QualityTier.STANDARD, durability = 80, maxDurability = 80,
        description = "Requires Fishing Lv 0. Reliable carved oak rod (+8% Bite Speed, +6% Luck).",
    ),
    "copper_fishing_rod" to GameItem(
        id = "tpl_copper_fishing_rod", templateId = "copper_fishing_rod", name = "Copper-Reel River Rod",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.OFFHAND, stackable = false, quantity = 1, baseValue = 68,
        visuals = ItemVisuals(ItemArchetype.FISHING_ROD, MaterialId.COPPER, VisualStyle.CLASSIC, TrimStyle.BRASS, "#b45309"),
        quality = QualityTier.FINE, durability = 110, maxDurability = 110,
        description = "Requires Fishing Lv 15. Smooth copper-spooled rod (+14% Bite Speed, +12% Luck, -14% Trash).",
    ),
    "yew_fishing_rod" to GameItem(
        id = "tpl_yew_fishing_rod", templateId = "yew_fishing_rod", name = "Yew Tidecaster Rod",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.OFFHAND, stackable = false, quantity = 1, baseValue = 135,
        visuals = ItemVisuals(ItemArchetype.FISHING_ROD, MaterialId.YEW, VisualStyle.CRESCENT, TrimStyle.AZURE, "#0284c7"),
        quality = QualityTier.FINE, durability = 140, maxDurability = 140,
        description = "Requires Fishing Lv 30. Flexible yew coastal caster (+20% Bite Speed, +18% Luck, +14% Trophy Weight).",
    ),
    "steel_fishing_rod" to GameItem(
        id = "tpl_steel_fishing_rod", templateId = "steel_fishing_rod", name = "Steel-Spine Deep Rod",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.OFFHAND, stackable = false, quantity = 1, baseValue = 230,
        visuals = ItemVisuals(ItemArchetype.FISHING_ROD, MaterialId.STEEL, VisualStyle.SERRATED, TrimStyle.GOLD, "#1d4ed8"),
        quality = QualityTier.MASTERWORK, durability = 180, maxDurability = 180,
        description = "Requires Fishing Lv 45. Heavy-duty deepwater rod (+25% Bite Speed, +12% Sunken Treasure, -30% Trash).",
    ),
    "mithril_fishing_rod" to GameItem(
        id = "tpl_mithril_fishing_rod", templateId = "mithril_fishing_rod", name = "Mithril Runecaster Rod",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.OFFHAND, stackable = false, quantity = 1, baseValue = 410,
        visuals = ItemVisuals(ItemArchetype.FISHING_ROD, MaterialId.MITHRIL, VisualStyle.RUNED, TrimStyle.AZURE, "#38bdf8"),
        quality = QualityTier.MASTERWORK, isSuperior = true, durability = 230, maxDurability = 230,
        description = "Requires Fishing Lv 65. Rune-strung mithril rod (+31% Bite Speed, +32% Luck, Cursed-Hex Ward).",
    ),
    "astral_fishing_rod" to GameItem(
        id = "tpl_astral_fishing_rod", templateId = "astral_fishing_rod", name = "Astral Sovereign Rod",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.OFFHAND, stackable = false, quantity = 1, baseValue = 720,
        visuals = ItemVisuals(ItemArchetype.FISHING_ROD, MaterialId.OBSIDIAN, VisualStyle.RUNED, TrimStyle.GOLD, "#a855f7"),
        quality = QualityTier.LEGENDARY, isSuperior = true, durability = 300, maxDurability = 300,
        description = "Requires Fishing Lv 85. Obsidian-and-starlight pinnacle rod (+38% Bite Speed, +20% Apex Odds, Cursed-Hex Ward).",
    ),

    // --- 11 WEARABLE ANGLER ACCESSORIES (ALTER PLAYER SPRITE & PAPERDOLL) ---
    "angler_straw_hat" to GameItem(
        id = "tpl_angler_straw_hat", templateId = "angler_straw_hat", name = "Woven Straw Angler Hat",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.HEAD, stackable = false, quantity = 1, baseValue = 36,
        armor = 2,
        visuals = ItemVisuals(ItemArchetype.ANGLER_HAT, MaterialId.OAK, VisualStyle.CLASSIC, TrimStyle.CRIMSON, "#e3b857"),
        quality = QualityTier.STANDARD, durability = 70, maxDurability = 70,
        description = "Requires Fishing Lv 5. Wide-brimmed straw hat (+6% Bite Speed, +5% Luck, -8% Trash). Visible on character.",
    ),
    "angler_oilskin_hat" to GameItem(
        id = "tpl_angler_oilskin_hat", templateId = "angler_oilskin_hat", name = "Waxed Oilskin Sou'wester",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.HEAD, stackable = false, quantity = 1, baseValue = 98,
        armor = 5,
        visuals = ItemVisuals(ItemArchetype.ANGLER_HAT, MaterialId.LEATHER, VisualStyle.SERRATED, TrimStyle.BRASS, "#eab308"),
        quality = QualityTier.FINE, durability = 105, maxDurability = 105,
        description = "Requires Fishing Lv 25. Stormproof yellow rain hat (Rain/Storm Mastery, +10% Luck, +5% Treasure). Visible on character.",
    ),
    "angler_tidecaller_bicorne" to GameItem(
        id = "tpl_angler_tidecaller_bicorne", templateId = "angler_tidecaller_bicorne", name = "Tidecaller Bicorne",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.HEAD, stackable = false, quantity = 1, baseValue = 225,
        armor = 8,
        visuals = ItemVisuals(ItemArchetype.ANGLER_HAT, MaterialId.STEEL, VisualStyle.CRESCENT, TrimStyle.GOLD, "#1e3a8a"),
        quality = QualityTier.MASTERWORK, durability = 145, maxDurability = 145,
        description = "Requires Fishing Lv 50. Sea-captain's navy bicorne (+12% Sunken Treasure, +15% Luck, Coastal Boost). Visible on character.",
    ),
    "angler_abyssal_crown" to GameItem(
        id = "tpl_angler_abyssal_crown", templateId = "angler_abyssal_crown", name = "Abyssal Lantern Crown",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.HEAD, stackable = false, quantity = 1, baseValue = 440,
        armor = 12, magicBonus = 6,
        visuals = ItemVisuals(ItemArchetype.ANGLER_HAT, MaterialId.MITHRIL, VisualStyle.RUNED, TrimStyle.AZURE, "#38bdf8"),
        quality = QualityTier.LEGENDARY, isSuperior = true, durability = 190, maxDurability = 190,
        description = "Requires Fishing Lv 75. Luminous deepwater crown (Night/Mystic Mastery, +22% Luck, +16% Trophy Weight). Visible on character.",
    ),
    "angler_marsh_waders" to GameItem(
        id = "tpl_angler_marsh_waders", templateId = "angler_marsh_waders", name = "Leather Marsh Waders",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.LEGS, stackable = false, quantity = 1, baseValue = 52,
        armor = 4,
        visuals = ItemVisuals(ItemArchetype.WADER_BOOTS, MaterialId.LEATHER, VisualStyle.CLASSIC, TrimStyle.BRASS, "#4d7c0f"),
        quality = QualityTier.STANDARD, durability = 85, maxDurability = 85,
        description = "Requires Fishing Lv 10. Waterproof hip-waders (-18% Trash, +6% Bite Speed, Marsh/Lake Boost). Visible on character.",
    ),
    "angler_river_boots" to GameItem(
        id = "tpl_angler_river_boots", templateId = "angler_river_boots", name = "Iron-Studded River Boots",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.LEGS, stackable = false, quantity = 1, baseValue = 145,
        armor = 9,
        visuals = ItemVisuals(ItemArchetype.WADER_BOOTS, MaterialId.IRON, VisualStyle.SERRATED, TrimStyle.GOLD, "#1e40af"),
        quality = QualityTier.FINE, durability = 135, maxDurability = 135,
        description = "Requires Fishing Lv 35. Heavy-cleated wading boots (+16% Trophy Weight, -24% Trash, Stream Boost). Visible on character.",
    ),
    "angler_stormtide_waders" to GameItem(
        id = "tpl_angler_stormtide_waders", templateId = "angler_stormtide_waders", name = "Stormtide Scale Waders",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.LEGS, stackable = false, quantity = 1, baseValue = 320,
        armor = 15,
        visuals = ItemVisuals(ItemArchetype.WADER_BOOTS, MaterialId.MITHRIL, VisualStyle.RUNED, TrimStyle.AZURE, "#0e7490"),
        quality = QualityTier.MASTERWORK, isSuperior = true, durability = 190, maxDurability = 190,
        description = "Requires Fishing Lv 65. Sea-scale waders (Storm Surge, +16% Luck, -32% Trash, +12% Bite Speed). Visible on character.",
    ),
    "angler_bobber_charm" to GameItem(
        id = "tpl_angler_bobber_charm", templateId = "angler_bobber_charm", name = "Brass Bobber Charm",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.NECKLACE, stackable = false, quantity = 1, baseValue = 48,
        visuals = ItemVisuals(ItemArchetype.TACKLE_CHARM, MaterialId.COPPER, VisualStyle.CLASSIC, TrimStyle.BRASS, "#ef4444"),
        quality = QualityTier.STANDARD, durability = 90, maxDurability = 90,
        description = "Requires Fishing Lv 10. Enamel bobber necklace (+10% Bite Speed, +5% Luck). Visible on character.",
    ),
    "angler_seaglass_pendant" to GameItem(
        id = "tpl_angler_seaglass_pendant", templateId = "angler_seaglass_pendant", name = "Sea-Glass Luck Pendant",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.NECKLACE, stackable = false, quantity = 1, baseValue = 130,
        magicBonus = 3,
        visuals = ItemVisuals(ItemArchetype.TACKLE_CHARM, MaterialId.YEW, VisualStyle.CRESCENT, TrimStyle.AZURE, "#2dd4bf"),
        quality = QualityTier.FINE, durability = 120, maxDurability = 120,
        description = "Requires Fishing Lv 30. Frosted turquoise pendant (+14% Sunken Treasure & Bottles, +10% Luck). Visible on character.",
    ),
    "angler_kraken_talisman" to GameItem(
        id = "tpl_angler_kraken_talisman", templateId = "angler_kraken_talisman", name = "Kraken-Tooth Talisman",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.RING, stackable = false, quantity = 1, baseValue = 240,
        critBonus = 0.03,
        visuals = ItemVisuals(ItemArchetype.GEM_RING, MaterialId.STEEL, VisualStyle.SERRATED, TrimStyle.CRIMSON, "#c084fc"),
        quality = QualityTier.MASTERWORK, durability = 150, maxDurability = 150,
        description = "Requires Fishing Lv 55. Deep-sea fang band (+22% Trophy Weight, +14% Luck, +6% Haunted Catch Odds).",
    ),
    "angler_astral_locket" to GameItem(
        id = "tpl_angler_astral_locket", templateId = "angler_astral_locket", name = "Astral Compass Locket",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.NECKLACE, stackable = false, quantity = 1, baseValue = 490,
        magicBonus = 8,
        visuals = ItemVisuals(ItemArchetype.TACKLE_CHARM, MaterialId.MITHRIL, VisualStyle.RUNED, TrimStyle.GOLD, "#a855f7"),
        quality = QualityTier.LEGENDARY, isSuperior = true, durability = 220, maxDurability = 220,
        description = "Requires Fishing Lv 80. Star-dial navigator locket (+20% Luck, +14% Treasure, Apex & Cursed Fortune). Visible on character.",
    ),

    // --- 6 NEW SPECIALIZED LURES (10 Total with existing 4) ---
    "lure_cricket_paste" to GameItem(
        id = "tpl_lure_cricket_paste", templateId = "lure_cricket_paste", name = "Marsh Cricket Paste",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 11,
        description = "Fishing Lv 10 Lure. Targets Marsh & Lake fish (x2.4), +16% Bite Speed, -20% Trash.",
    ),
    "lure_sardine_plug" to GameItem(
        id = "tpl_lure_sardine_plug", templateId = "lure_sardine_plug", name = "Salted Sardine Plug",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 22,
        description = "Fishing Lv 25 Lure. Targets Coastal & Reef fish (x2.6), +20% Bite Speed, +16% Trophy Weight.",
    ),
    "lure_magnet_hook" to GameItem(
        id = "tpl_lure_magnet_hook", templateId = "lure_magnet_hook", name = "Magnetized Salvage Hook",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 28,
        description = "Fishing Lv 30 Lure. +24% Sunken Chests, Bottled Maps & Relics, +4% Lore Scrolls.",
    ),
    "lure_cinder_spoon" to GameItem(
        id = "tpl_lure_cinder_spoon", templateId = "lure_cinder_spoon", name = "Cinder-Ash Spoon",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 34,
        description = "Fishing Lv 40 Lure. Targets Thermal & Highland fish (x2.8), +22% Tier Luck, +16% Trophy Weight.",
    ),
    "lure_siren_chum" to GameItem(
        id = "tpl_lure_siren_chum", templateId = "lure_siren_chum", name = "Cursed Siren Chum",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 62,
        description = "Fishing Lv 70 Lure. +14% Haunted Catches, Mystic & Abyssal fish x2.6, +10% Apex Odds.",
    ),
    "lure_astral_star" to GameItem(
        id = "tpl_lure_astral_star", templateId = "lure_astral_star", name = "Astral Starlight Lure",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 88,
        description = "Fishing Lv 85 Pinnacle Lure. +22% Apex Tier V Fish, +36% Trophy Weight, +34% Bite Speed.",
    ),

    // --- 8 SALVAGEABLE FISHING TRASH ITEMS ---
    "trash_soggy_boot" to GameItem(
        id = "tpl_trash_soggy_boot", templateId = "trash_soggy_boot", name = "Waterlogged Boot",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 3,
        description = "Fishing Trash. Salvage in Field Craft into Cured Hide, or sell to merchants as junk.",
    ),
    "trash_rusty_tin" to GameItem(
        id = "tpl_trash_rusty_tin", templateId = "trash_rusty_tin", name = "Barnacle-Crusted Tin",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 3,
        description = "Fishing Trash. Salvage in Field Craft into Copper Ore, or sell as junk.",
    ),
    "trash_driftwood" to GameItem(
        id = "tpl_trash_driftwood", templateId = "trash_driftwood", name = "Soggy Driftwood",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 2,
        description = "Fishing Trash. Salvage in Field Craft into Oak Timber, or sell as junk.",
    ),
    "trash_tangled_net" to GameItem(
        id = "tpl_trash_tangled_net", templateId = "trash_tangled_net", name = "Tangled Fishing Net",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 4,
        description = "Fishing Trash. Salvage in Field Craft into Linen Bandages & Grub Bait, or sell as junk.",
    ),
    "trash_bent_hook" to GameItem(
        id = "tpl_trash_bent_hook", templateId = "trash_bent_hook", name = "Bent Iron Hook",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 4,
        description = "Fishing Trash. Salvage in Field Craft into Iron Ore, or sell as junk.",
    ),
    "trash_cracked_lantern" to GameItem(
        id = "tpl_trash_cracked_lantern", templateId = "trash_cracked_lantern", name = "Cracked Harbor Lantern",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 5,
        description = "Fishing Trash. Salvage in Field Craft into Lantern Oil & Copper Ore, or sell as junk.",
    ),
    "trash_kelp_bundle" to GameItem(
        id = "tpl_trash_kelp_bundle", templateId = "trash_kelp_bundle", name = "Tangled Kelp Bundle",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 2,
        description = "Fishing Trash. Salvage in Field Craft into Grub & Berry Bait, or sell as junk.",
    ),
    "trash_split_oar" to GameItem(
        id = "tpl_trash_split_oar", templateId = "trash_split_oar", name = "Split Oar Blade",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 4,
        description = "Fishing Trash. Salvage in Field Craft into Oak Timber & Forge Coal, or sell as junk.",
    ),

    // --- 4 TIERED SUNKEN CHESTS (USABLE FROM PACK) ---
    "sunken_crate" to GameItem(
        id = "tpl_sunken_crate", templateId = "sunken_crate", name = "Waterlogged Supply Crate",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 28,
        description = "Tier I Sunken Chest. Use from your Pack to pry open for gold, ancient coins, materials & lures.",
    ),
    "sunken_lockbox" to GameItem(
        id = "tpl_sunken_lockbox", templateId = "sunken_lockbox", name = "Barnacled Lockbox",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 58,
        description = "Tier II Sunken Chest. Use from your Pack to open for silver-era curios, ingots, lures & lost gear.",
    ),
    "sunken_sea_chest" to GameItem(
        id = "tpl_sunken_sea_chest", templateId = "sunken_sea_chest", name = "Gilded Sea Chest",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 115,
        description = "Tier III Sunken Chest. Use from your Pack to claim gilded relics, steel/mithril & angler gear.",
    ),
    "sunken_abyssal_coffer" to GameItem(
        id = "tpl_sunken_abyssal_coffer", templateId = "sunken_abyssal_coffer", name = "Abyssal Coffer",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 210,
        description = "Tier IV Pinnacle Sunken Chest. Use from your Pack for high-tier relics, rare lures & runed sunken gear.",
    ),

    // --- 4 ANCIENT COINS & SUNKEN RELICS (HIGH-VALUE CURIOS) ---
    "relic_valenford_doubloon" to GameItem(
        id = "tpl_relic_valenford_doubloon", templateId = "relic_valenford_doubloon", name = "Tarnished Valenford Doubloon",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 32,
        description = "Sunken Curio. Pre-Accord hammered gold coin fetched from riverbeds; sells handsomely to merchants.",
    ),
    "relic_pearl_chalice" to GameItem(
        id = "tpl_relic_pearl_chalice", templateId = "relic_pearl_chalice", name = "Pearl-Inlaid Chalice",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 64,
        description = "Sunken Curio. Salt-burnished goblet inlaid with coastal mother-of-pearl.",
    ),
    "relic_sunken_astrolabe" to GameItem(
        id = "tpl_relic_sunken_astrolabe", templateId = "relic_sunken_astrolabe", name = "Sunken Brass Astrolabe",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 110,
        description = "Sunken Curio. Intact mariner's star-wheel coveted by navigators and collectors.",
    ),
    "relic_coral_idol" to GameItem(
        id = "tpl_relic_coral_idol", templateId = "relic_coral_idol", name = "Coral-Crowned Idol",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 175,
        description = "Sunken Curio. Rare reef-encrusted statuette from an ancient sunken shrine.",
    ),

    // --- BOTTLED TREASURE MAP & 4 SUNKEN LORE SCROLLS (USABLE FROM PACK) ---
    "bottled_treasure_map" to GameItem(
        id = "tpl_bottled_treasure_map", templateId = "bottled_treasure_map", name = "Wax-Sealed Bottled Map",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 54,
        description = "Sunken Find. Uncork from your Pack to chart a buried treasure X-mark on your Atlas (+Cartography XP).",
    ),
    "scroll_storm_log" to GameItem(
        id = "tpl_scroll_storm_log", templateId = "scroll_storm_log", name = "Harbormaster's Storm Log",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 45,
        description = "Sunken Lore Scroll. Read from your Pack to record a lost coastal chronicle in your Journal.",
    ),
    "scroll_drowned_mint" to GameItem(
        id = "tpl_scroll_drowned_mint", templateId = "scroll_drowned_mint", name = "Ledger of the Drowned Mint",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 55,
        description = "Sunken Lore Scroll. Read from your Pack to uncover the tale of Valenford's lost river-mint.",
    ),
    "scroll_astral_koi" to GameItem(
        id = "tpl_scroll_astral_koi", templateId = "scroll_astral_koi", name = "Ballad of the Astral Koi",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 65,
        description = "Sunken Lore Scroll. Read from your Pack to chronicle the mythic spring-spirits of the valley.",
    ),
    "scroll_abyssal_warning" to GameItem(
        id = "tpl_scroll_abyssal_warning", templateId = "scroll_abyssal_warning", name = "Tidewatcher's Abyssal Warning",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 75,
        description = "Sunken Lore Scroll. Read from your Pack to record ancient warnings of the abyssal trenches.",
    ),

    // --- 4 CURSED / HAUNTED SUNKEN CATCHES (SELLABLE OR INVOKABLE IN PACK) ---
    "cursed_barnacle_idol" to GameItem(
        id = "tpl_cursed_barnacle_idol", templateId = "cursed_barnacle_idol", name = "Cursed Barnacle Idol",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 58,
        description = "Haunted Catch. Sell to alchemists for gold, or Use to shatter for Ectoplasm & Abyssal Fortune.",
    ),
    "cursed_wailing_amphora" to GameItem(
        id = "tpl_cursed_wailing_amphora", templateId = "cursed_wailing_amphora", name = "Wailing Sea-Amphora",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 82,
        description = "Haunted Catch. Unseal from Pack to release ghostly tide-winds (Abyssal Fortune + Ectoplasm), or sell.",
    ),
    "cursed_mariners_bell" to GameItem(
        id = "tpl_cursed_mariners_bell", templateId = "cursed_mariners_bell", name = "Drowned Mariner's Bell",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 115,
        description = "Haunted Catch. Ring from Pack to summon Siren's Hex (+Apex & Haunted Fish odds) + Ectoplasm, or sell.",
    ),
    "cursed_abyssal_orb" to GameItem(
        id = "tpl_cursed_abyssal_orb", templateId = "cursed_abyssal_orb", name = "Abyssal Gaze Orb",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 160,
        description = "Haunted Catch. Channel from Pack for potent Abyssal Fortune & 2x Ectoplasm, or sell to collectors.",
    ),
)

val FISHING_EXPANSION_ITEM_WEIGHTS: Map<String, Double> = mapOf(
    "fish_perch" to 0.5, "fish_dace" to 0.4, "fish_catfish" to 1.2,
    "fish_walleye" to 1.1, "fish_mackerel" to 0.9, "fish_lamprey" to 1.0,
    "fish_salmon" to 1.5, "fish_barracuda" to 1.6, "fish_grayling" to 1.1,
    "fish_sailfish" to 2.2, "fish_coelacanth" to 2.3, "fish_lanternfish" to 1.3,
    "fish_void_arowana" to 2.4, "fish_kraken_spawn" to 2.6, "fish_star_oarfish" to 2.8,
    "fish_caldera_wyrmeel" to 2.5, "fish_tide_emperor" to 3.0, "fish_celestial_leviathan" to 3.4,
    "lure_cricket_paste" to 0.1, "lure_sardine_plug" to 0.15, "lure_magnet_hook" to 0.25,
    "lure_cinder_spoon" to 0.15, "lure_siren_chum" to 0.2, "lure_astral_star" to 0.15,
    "trash_soggy_boot" to 1.2, "trash_rusty_tin" to 0.6, "trash_driftwood" to 1.1,
    "trash_tangled_net" to 0.9, "trash_bent_hook" to 0.4, "trash_cracked_lantern" to 0.8,
    "trash_kelp_bundle" to 0.5, "trash_split_oar" to 1.3,
    "sunken_crate" to 2.5, "sunken_lockbox" to 2.8, "sunken_sea_chest" to 3.4, "sunken_abyssal_coffer" to 3.8,
    "relic_valenford_doubloon" to 0.1, "relic_pearl_chalice" to 0.8, "relic_sunken_astrolabe" to 1.0, "relic_coral_idol" to 1.4,
    "bottled_treasure_map" to 0.35, "scroll_storm_log" to 0.2, "scroll_drowned_mint" to 0.2,
    "scroll_astral_koi" to 0.2, "scroll_abyssal_warning" to 0.2,
    "cursed_barnacle_idol" to 1.1, "cursed_wailing_amphora" to 1.5, "cursed_mariners_bell" to 1.4, "cursed_abyssal_orb" to 0.9,
)
