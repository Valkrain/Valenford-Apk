package com.example.game.data

import com.example.game.model.*
import kotlin.math.max
import kotlin.math.round
import kotlin.math.roundToInt
import kotlin.random.Random

val RESOURCE_ITEMS: Map<String, GameItem> = mapOf(
    "copper_ore" to GameItem(
        id = "tpl_copper_ore", templateId = "copper_ore", name = "Copper Ore",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 6,
        description = "Raw greenish-orange ore mined from Ironcrag veins. Smelt into Copper Ingots.",
    ),
    "iron_ore" to GameItem(
        id = "tpl_iron_ore", templateId = "iron_ore", name = "Iron Ore",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 11,
        description = "Dense grey ore ready for the smelter.",
    ),
    "mithril_ore" to GameItem(
        id = "tpl_mithril_ore", templateId = "mithril_ore", name = "Mithril Ore",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 28,
        description = "Luminous silver-blue ore prized by Grandmaster smiths.",
    ),
    "obsidian_shard" to GameItem(
        id = "tpl_obsidian_shard", templateId = "obsidian_shard", name = "Obsidian Shard",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 42,
        description = "Razor-sharp volcanic glass pulsing with dark heat.",
    ),
    "copper_ingot" to GameItem(
        id = "tpl_copper_ingot", templateId = "copper_ingot", name = "Copper Ingot",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 10,
        description = "Refined copper bar used in early weapon and armor smithing.",
    ),
    "iron_ingot" to GameItem(
        id = "tpl_iron_ingot", templateId = "iron_ingot", name = "Iron Ingot",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 18,
        description = "Sturdy forged iron bar.",
    ),
    "steel_ingot" to GameItem(
        id = "tpl_steel_ingot", templateId = "steel_ingot", name = "Steel Ingot",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 30,
        description = "Carbon-hardened iron smelted with coal.",
    ),
    "mithril_ingot" to GameItem(
        id = "tpl_mithril_ingot", templateId = "mithril_ingot", name = "Mithril Ingot",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 52,
        description = "Featherweight, shimmering bar of mythic strength.",
    ),
    "oak_timber" to GameItem(
        id = "tpl_oak_timber", templateId = "oak_timber", name = "Oak Timber",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 7,
        description = "Seasoned hardwood logs chopped in Whispering Woods.",
    ),
    "yew_timber" to GameItem(
        id = "tpl_yew_timber", templateId = "yew_timber", name = "Yew Heartwood",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 20,
        description = "Resilient crimson-grained wood ideal for staves and shields.",
    ),
    "cured_hide" to GameItem(
        id = "tpl_cured_hide", templateId = "cured_hide", name = "Cured Hide",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 12,
        description = "Tanned wolf and beast pelts used in leatherwork and hilts.",
    ),
    "arcane_herb" to GameItem(
        id = "tpl_arcane_herb", templateId = "arcane_herb", name = "Moonleaf Herb",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 14,
        description = "Silvery woodland herb used for alchemical tonics, staves, and Adept spellcraft.",
    ),
    "fey_dust" to GameItem(
        id = "tpl_fey_dust", templateId = "fey_dust", name = "Luminous Fey-Pollen",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 24,
        description = "Shimmering spore-dust gathered from rare Moonleaf blooms and woodland fey creatures. Required for Adept & Master spells.",
    ),
    "spider_venom" to GameItem(
        id = "tpl_spider_venom", templateId = "spider_venom", name = "Venomous Fang Sac",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 22,
        description = "Potent toxin gland harvested from giant spiders, scuttlers, and marsh lurkers. Channelled in Blighted Miasma.",
    ),
    "ectoplasm" to GameItem(
        id = "tpl_ectoplasm", templateId = "ectoplasm", name = "Spectral Ectoplasm",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 44,
        description = "Chilled ethereal residue dropped by wraiths, skeletal mages, and undead knights in the Haunted Ruins.",
    ),
    "wyvern_scale" to GameItem(
        id = "tpl_wyvern_scale", templateId = "wyvern_scale", name = "Cinderheart Scale",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 68,
        description = "Incandescent draconic scale shed by Ash Wyverns, Salamanders, and Caldera Golems. Used in Archmage incantations.",
    ),
    "coal" to GameItem(
        id = "tpl_coal", templateId = "coal", name = "Forge Coal",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 9,
        description = "High-heat coal required to alloy Iron into Tempered Steel.",
    ),
    "taming_treat" to GameItem(
        id = "tpl_taming_treat", templateId = "taming_treat", name = "Savory Beast Treat",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 12,
        description = "Honeyed jerky biscuit used to coax wild beasts into bonding.",
    ),
    "silken_snare" to GameItem(
        id = "tpl_silken_snare", templateId = "silken_snare", name = "Silken Beast Snare",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 26,
        description = "Supple braided tether that calms swift coastal and mountain predators.",
    ),
    "rune_tether" to GameItem(
        id = "tpl_rune_tether", templateId = "rune_tether", name = "Runed Binding Sigil",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 58,
        description = "Etched arcane talisman used when taming fey, shadow, and undead creatures.",
    ),
    "ember_lure" to GameItem(
        id = "tpl_ember_lure", templateId = "ember_lure", name = "Ember-Spice Lure",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 64,
        description = "Fiery volcanic spice charm prized by salamanders, drakes, and ash wyverns.",
    ),
    "soul_seal" to GameItem(
        id = "tpl_soul_seal", templateId = "soul_seal", name = "Sovereign Soul-Seal",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 140,
        description = "Ancient reliquary seal required to bind apex arcane sovereigns.",
    ),
    "healing_potion" to GameItem(
        id = "tpl_healing_potion", templateId = "healing_potion", name = "Crimson Vial",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 22,
        healHp = 45, restoreWater = 15,
        description = "Restores 45 Health and 15 Hydration immediately.",
    ),
    "mana_potion" to GameItem(
        id = "tpl_mana_potion", templateId = "mana_potion", name = "Sapphire Draught",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 24,
        healMp = 40, restoreWater = 20,
        description = "Restores 40 Mana and 20 Hydration immediately.",
    ),
    "bandage" to GameItem(
        id = "tpl_bandage", templateId = "bandage", name = "Linen Bandage",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 10,
        healHp = 22, healStam = 20,
        description = "Binds wounds for 22 Health and 20 Stamina.",
    ),
    "wild_berries" to GameItem(
        id = "tpl_wild_berries", templateId = "wild_berries", name = "Wild Berries",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 5,
        healHp = 8, restoreFood = 22, restoreWater = 10,
        description = "Sweet foraged berries. Restores 22 Food, 10 Water, and 8 HP.",
    ),
    "hearth_bread" to GameItem(
        id = "tpl_hearth_bread", templateId = "hearth_bread", name = "Hearthloaf Bread",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 8,
        healHp = 12, restoreFood = 40,
        description = "Crusty baked loaf from Valenford ovens. Restores 40 Food and 12 HP.",
    ),
    "trail_rations" to GameItem(
        id = "tpl_trail_rations", templateId = "trail_rations", name = "Trail Rations",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 14,
        healHp = 12, healStam = 18, restoreFood = 55,
        description = "Salted journey provisions. Restores 55 Food, 18 Stamina, and 12 HP.",
    ),
    "roasted_venison" to GameItem(
        id = "tpl_roasted_venison", templateId = "roasted_venison", name = "Roasted Venison",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 22,
        healHp = 25, healStam = 25, restoreFood = 75,
        description = "Savory seared cut. Restores 75 Food, 25 HP, and 25 Stamina.",
    ),
    "spring_waterskin" to GameItem(
        id = "tpl_spring_waterskin", templateId = "spring_waterskin", name = "Spring Waterskin",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 9,
        healStam = 15, restoreWater = 65,
        description = "Cool spring water. Restores 65 Water and 15 Stamina.",
    ),
    "spiced_cider" to GameItem(
        id = "tpl_spiced_cider", templateId = "spiced_cider", name = "Valenford Spiced Cider",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 16,
        healMp = 18, restoreFood = 18, restoreWater = 55, restoreRest = 12,
        description = "Warm spiced cider. Restores 55 Water, 18 Food, 12 Rest, and 18 MP.",
    ),
    "treasure_map" to GameItem(
        id = "tpl_treasure_map", templateId = "treasure_map", name = "Weathered Treasure Map",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 48,
        description = "Use from your pack to chart a buried treasure X-mark onto your Atlas. Cartography raises the odds of finding high-tier caches.",
    ),
    "bait_grub" to GameItem(
        id = "tpl_bait_grub", templateId = "bait_grub", name = "Grub & Berry Bait",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 6,
        description = "Fresh river-grub and crushed berry bait. Auto-consumed on Fishing casts (+15% Bite Speed, +10% Tier Luck).",
    ),
    "lure_copper" to GameItem(
        id = "tpl_lure_copper", templateId = "lure_copper", name = "Copper Spinner Lure",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 16,
        description = "Glinting copper spoon-lure forged by smiths. Auto-consumed on cast (+20% Bite Speed, +16% Tier II–III & +6% Treasure Odds).",
    ),
    "lure_fey" to GameItem(
        id = "tpl_lure_fey", templateId = "lure_fey", name = "Luminous Fey-Fly",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 30,
        description = "Glowing Moonleaf-pollen fly tied onto yew hooks. Auto-consumed on cast (+25% Bite Speed, +24% Tier III–IV & +10% Map/Treasure Odds).",
    ),
    "lure_mithril" to GameItem(
        id = "tpl_lure_mithril", templateId = "lure_mithril", name = "Mithril Deep-Jig",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 54,
        description = "Weighted silver-blue deepwater jig. Auto-consumed on cast (+30% Bite Speed, +32% Trophy Fish, +15% Sunken Relic & Rare Encounter Odds).",
    ),
    "fish_minnow" to GameItem(
        id = "tpl_fish_minnow", templateId = "fish_minnow", name = "Silverwind Minnow",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 7,
        healHp = 8, restoreFood = 14,
        description = "Tier I Catch. Brisk silver stream fish; eat raw or dress into fillets and beast-oil treats.",
    ),
    "fish_trout" to GameItem(
        id = "tpl_fish_trout", templateId = "fish_trout", name = "Brook Trout",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 11,
        healHp = 14, restoreFood = 24,
        description = "Tier I Catch. Speckled freshwater trout prized along Valenford brooks.",
    ),
    "fish_sunfish" to GameItem(
        id = "tpl_fish_sunfish", templateId = "fish_sunfish", name = "Spotted Sunfish",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 10,
        healHp = 10, healStam = 14, restoreFood = 22,
        description = "Tier I Catch. Warm-water panfish that restores 22 Food, 14 Stamina, and 10 HP.",
    ),
    "fish_pike" to GameItem(
        id = "tpl_fish_pike", templateId = "fish_pike", name = "River Pike",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 20,
        healHp = 20, healStam = 15, restoreFood = 36,
        description = "Tier II Catch. Fierce green river hunter; restores 36 Food, 20 HP, and 15 Stamina.",
    ),
    "fish_snapper" to GameItem(
        id = "tpl_fish_snapper", templateId = "fish_snapper", name = "Coastal Snapper",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 22,
        healHp = 22, restoreFood = 38,
        description = "Tier II Catch. Saltwater harbor snapper sought by Sunlit Coast cooks.",
    ),
    "fish_carp" to GameItem(
        id = "tpl_fish_carp", templateId = "fish_carp", name = "Amber Carp",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 21,
        healHp = 14, healMp = 18, restoreFood = 34,
        description = "Tier II Catch. Golden-scaled carp; restores 34 Food, 18 MP, and 14 HP.",
    ),
    "fish_moonbass" to GameItem(
        id = "tpl_fish_moonbass", templateId = "fish_moonbass", name = "Moonscale Bass",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 36,
        healHp = 18, healMp = 28, restoreFood = 48,
        description = "Tier III Catch. Shimmering dusk-feeder; restores 48 Food, 28 MP, and 18 HP or distills into arcane tonics.",
    ),
    "fish_reefeel" to GameItem(
        id = "tpl_fish_reefeel", templateId = "fish_reefeel", name = "Crimson Reef-Eel",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 38,
        healHp = 26, healStam = 24, restoreFood = 46,
        description = "Tier III Catch. Wiry deepwater eel; restores 46 Food, 26 HP, and 24 Stamina.",
    ),
    "fish_cinderloach" to GameItem(
        id = "tpl_fish_cinderloach", templateId = "fish_cinderloach", name = "Cinder-Fin Loach",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 40,
        healHp = 30, healStam = 20, restoreFood = 45,
        description = "Tier III Catch. Heat-hardened loach thriving in volcanic and highland springs.",
    ),
    "fish_sturgeon" to GameItem(
        id = "tpl_fish_sturgeon", templateId = "fish_sturgeon", name = "Gilded Leviathan Sturgeon",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 68,
        healHp = 45, healStam = 35, restoreFood = 70,
        description = "Tier IV Trophy Catch. Ancient armored sturgeon prized by guild nobles and frontier cooks alike.",
    ),
    "fish_astralkoi" to GameItem(
        id = "tpl_fish_astralkoi", templateId = "fish_astralkoi", name = "Astral Koi",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 74,
        healHp = 35, healMp = 50, restoreFood = 60,
        description = "Tier IV Trophy Catch. Star-flecked mystic koi; restores 60 Food, 50 MP, and 35 HP.",
    ),
    "fish_abyssray" to GameItem(
        id = "tpl_fish_abyssray", templateId = "fish_abyssray", name = "Obsidian Abyss-Ray",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 82,
        healHp = 45, healStam = 40, restoreFood = 65,
        description = "Tier IV Trophy Catch. Velvet-black abyssal ray fetching top coin from any merchant.",
    ),
    "seared_fillet" to GameItem(
        id = "tpl_seared_fillet", templateId = "seared_fillet", name = "Seared River Fillet",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 24,
        healHp = 34, healStam = 24, restoreFood = 65,
        description = "Crisp herb-seared catch. Restores 65 Food, 34 HP, and 24 Stamina.",
    ),
    "harbor_chowder" to GameItem(
        id = "tpl_harbor_chowder", templateId = "harbor_chowder", name = "Spiced Harbor Chowder",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 38,
        healHp = 45, healMp = 28, restoreFood = 80, restoreWater = 45,
        description = "Rich coastal fish stew. Restores 80 Food, 45 Water, 45 HP, and 28 MP.",
    ),
    "copper_arrow" to GameItem(
        id = "tpl_copper_arrow", templateId = "copper_arrow", name = "Copper-Tipped Arrows",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 4, damage = 4,
        description = "Feathered oak shafts tipped in copper (+4 Bow DMG when carried; arrows fall back to light shafts at 0).",
    ),
    "iron_arrow" to GameItem(
        id = "tpl_iron_arrow", templateId = "iron_arrow", name = "Bodkin Iron Arrows",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 8, damage = 8,
        description = "Armor-piercing iron bodkins (+8 Bow DMG when carried).",
    ),
    "mithril_arrow" to GameItem(
        id = "tpl_mithril_arrow", templateId = "mithril_arrow", name = "Mithril Broadheads",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 18, damage = 14,
        description = "Razor-winged mithril hunting arrows (+14 Bow/Crossbow DMG & +5% Ranged Crit).",
    ),
    "arrow_fire" to GameItem(
        id = "tpl_arrow_fire", templateId = "arrow_fire", name = "Ember-Tipped Arrows",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 12, damage = 10,
        description = "Pitch-and-ember arrowheads (+10 DMG, ignites targets with searing splash & extra damage vs frost/beasts).",
    ),
    "arrow_frost" to GameItem(
        id = "tpl_arrow_frost", templateId = "arrow_frost", name = "Rime-Tipped Arrows",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 12, damage = 9,
        description = "Frost-alchemical arrowheads (+9 DMG, chills movement and inflicts Armor Sunder).",
    ),
    "arrow_venom" to GameItem(
        id = "tpl_arrow_venom", templateId = "arrow_venom", name = "Venom-Tipped Arrows",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 13, damage = 9,
        description = "Toxin-grooved arrowheads (+9 DMG, inflicts stacking Poison DoT that drains enemy vigor).",
    ),
    "arrow_silver" to GameItem(
        id = "tpl_arrow_silver", templateId = "arrow_silver", name = "Silvered Bane Arrows",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 16, damage = 11,
        description = "Sanctified silver arrowheads (+11 DMG, +45% bonus damage & stagger vs Undead and Spectral foes).",
    ),
    "oil_fire" to GameItem(
        id = "tpl_oil_fire", templateId = "oil_fire", name = "Cinder-Flame Blade Oil",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 28,
        description = "Coats your melee weapon in alchemical fire for 3m (+18% DMG and searing ember bursts on hit).",
    ),
    "oil_frost" to GameItem(
        id = "tpl_oil_frost", templateId = "oil_frost", name = "Rime-Frost Blade Oil",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 28,
        description = "Coats your melee weapon in brittle rime for 3m (+14% DMG, slows struck foes, and applies Sunder).",
    ),
    "oil_venom" to GameItem(
        id = "tpl_oil_venom", templateId = "oil_venom", name = "Viper-Venom Blade Oil",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 30,
        description = "Coats your melee weapon in distilled toxin for 3m (+12% DMG and inflicts stacking Poison).",
    ),
    "oil_silver" to GameItem(
        id = "tpl_oil_silver", templateId = "oil_silver", name = "Silvered Bane Oil",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 36,
        description = "Sanctified quicksilver coating for 3m (+15% DMG; +45% bonus damage & armor break vs Undead & Spectral foes).",
    ),
    "lockpick" to GameItem(
        id = "tpl_lockpick", templateId = "lockpick", name = "Tempered Lockpick",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 9,
        description = "Spring-steel pick used with Tinkering to crack locked dungeon & smuggler chests.",
    ),
    "repair_kit" to GameItem(
        id = "tpl_repair_kit", templateId = "repair_kit", name = "Whetstone Repair Kit",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 22,
        description = "Use from Pack to restore +45 Durability to equipped or Worn gear anywhere on the road.",
    ),
    "lantern_oil" to GameItem(
        id = "tpl_lantern_oil", templateId = "lantern_oil", name = "Sun-Glow Lantern Oil",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 18,
        restoreRest = 12,
        buffKind = BuffKind.NIGHT_SIGHT, buffDurationSec = 210, buffLabel = "Night-Sight",
        buffSummary = "Brighter night vision & +12% Crit at dusk/night", buffColor = "#fde047",
        description = "Brightens darkness & fog around you and grants +12% Crit during dusk/night for 3.5m.",
    ),
    "blank_runestone" to GameItem(
        id = "tpl_blank_runestone", templateId = "blank_runestone", name = "Carved Runestone",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 30,
        description = "Inscribed stone wafer used with Runecrafting to etch permanent enchantments onto gear.",
    ),
    "leather_saddlebag" to GameItem(
        id = "tpl_leather_saddlebag", templateId = "leather_saddlebag", name = "Reinforced Saddlebags",
        category = ItemCategory.CONSUMABLE, stackable = false, quantity = 1, baseValue = 68,
        description = "Use from Pack to permanently expand your Carry Weight capacity (+18 lb per upgrade tier, up to +54 lb).",
    ),
    "elixir_fire_ward" to GameItem(
        id = "tpl_elixir_fire_ward", templateId = "elixir_fire_ward", name = "Fire-Ward Draught",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 28,
        healHp = 18, restoreWater = 25,
        buffKind = BuffKind.FIRE_WARD, buffDurationSec = 210, buffLabel = "Fire Ward",
        buffSummary = "Negates Caldera heatwaves & -25% fire/magic damage", buffColor = "#fb923c",
        description = "Chilled tonic guarding against Caldera heatwaves & reducing elemental damage by 25% for 3.5m.",
    ),
    "elixir_frost_skin" to GameItem(
        id = "tpl_elixir_frost_skin", templateId = "elixir_frost_skin", name = "Frost-Skin Tonic",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 30,
        healHp = 20, restoreWater = 20,
        buffKind = BuffKind.FROST_SKIN, buffDurationSec = 210, buffLabel = "Frost-Skin",
        buffSummary = "Resists blizzards & grants +8 Defense", buffColor = "#38bdf8",
        description = "Hardens skin with mineral rime: resists blizzards and grants +8 DEF for 3.5m.",
    ),
    "elixir_stamina_surge" to GameItem(
        id = "tpl_elixir_stamina_surge", templateId = "elixir_stamina_surge", name = "Windstrider Elixir",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 26,
        healStam = 55, restoreWater = 30, restoreRest = 15,
        buffKind = BuffKind.STAMINA_SURGE, buffDurationSec = 180, buffLabel = "Windstrider",
        buffSummary = "+14% Move Speed & +45% Stamina Regen", buffColor = "#34d399",
        description = "Brisk herbal draught granting +14% Move Speed and +45% Stamina Regen for 3m.",
    ),
    "elixir_venom_edge" to GameItem(
        id = "tpl_elixir_venom_edge", templateId = "elixir_venom_edge", name = "Venom-Edge Phial",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 34,
        buffKind = BuffKind.VENOM_EDGE, buffDurationSec = 180, buffLabel = "Venom Edge",
        buffSummary = "+22% Weapon & Bow Damage + Slows struck foes", buffColor = "#a3e635",
        description = "Alchemical blade & arrowhead oil adding +22% Weapon/Bow DMG and slowing targets for 3m.",
    ),
    "elixir_treasure_luck" to GameItem(
        id = "tpl_elixir_treasure_luck", templateId = "elixir_treasure_luck", name = "Gilded Seeker Draught",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 40,
        restoreWater = 20,
        buffKind = BuffKind.TREASURE_LUCK, buffDurationSec = 240, buffLabel = "Seeker Luck",
        buffSummary = "+20% Fishing Tier, Treasure & Relic Odds", buffColor = "#fbbf24",
        description = "Shimmering golden tonic boosting Fishing tier luck, treasure maps, and rare drop odds for 4m.",
    ),
    "cooked_steak_herb" to GameItem(
        id = "tpl_cooked_steak_herb", templateId = "cooked_steak_herb", name = "Herb-Crusted Venison",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 28,
        healHp = 38, healStam = 35, restoreFood = 85,
        buffKind = BuffKind.IRON_STOMACH, buffDurationSec = 240, buffLabel = "Hearty Cut",
        buffSummary = "+15 Max HP & +12% Melee/Bow DMG", buffColor = "#f87171",
        description = "Savory Moonleaf-seared roast. Restores 85 Food, 38 HP & grants +15 Max HP and +12% DMG for 4m.",
    ),
    "spiced_moonbass_plate" to GameItem(
        id = "tpl_spiced_moonbass_plate", templateId = "spiced_moonbass_plate", name = "Spiced Moonbass Platter",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 46,
        healHp = 42, healMp = 45, restoreFood = 85,
        buffKind = BuffKind.MANA_CLARITY, buffDurationSec = 240, buffLabel = "Arcane Clarity",
        buffSummary = "+25% MP Regen & +12% Spell Power", buffColor = "#60a5fa",
        description = "Delicate poached Moonscale Bass. Restores 45 MP, 85 Food & empowers spellcraft for 4m.",
    ),
    "angler_crown_chowder" to GameItem(
        id = "tpl_angler_crown_chowder", templateId = "angler_crown_chowder", name = "Captain's Feast Chowder",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 64,
        healHp = 60, healMp = 35, healStam = 45, restoreFood = 100, restoreWater = 60, restoreRest = 20,
        buffKind = BuffKind.WELL_FED_FEAST, buffDurationSec = 300, buffLabel = "Royal Feast",
        buffSummary = "+25 lb Carry Cap, +10% All DMG & Storm Ward", buffColor = "#c084fc",
        description = "Grand celebratory sturgeon stew: fills Food/Water, boosts Carry Weight +25 lb & shields from harsh weather for 5m.",
    ),
    "dwarven_coal" to GameItem(
        id = "tpl_dwarven_coal", templateId = "dwarven_coal", name = "Dwarven Ember-Coal",
        category = ItemCategory.QUEST, stackable = true, quantity = 1, baseValue = 0,
        description = "Rare blue-burning coal sought by Master Torin of Valenford.",
    ),
    "blighted_heartwood" to GameItem(
        id = "tpl_blighted_heartwood", templateId = "blighted_heartwood", name = "Blighted Heartwood",
        category = ItemCategory.QUEST, stackable = true, quantity = 1, baseValue = 0,
        description = "Dark sap-infused wood pulsing with ancient forest magic.",
    ),
    "tax_ledger" to GameItem(
        id = "tpl_tax_ledger", templateId = "tax_ledger", name = "Sealed Tax Ledger",
        category = ItemCategory.QUEST, stackable = false, quantity = 1, baseValue = 0,
        description = "Contains incriminating tariff records from Valenford Market.",
    ),
    "sylvan_accord_seal" to GameItem(
        id = "tpl_sylvan_accord_seal", templateId = "sylvan_accord_seal", name = "Sylvan Accord Seal",
        category = ItemCategory.QUEST, stackable = false, quantity = 1, baseValue = 0,
        description = "Carved emerald-yew seal of the First Accord recovered from Whispering Woods.",
    ),
    "tidecaller_nav_seal" to GameItem(
        id = "tpl_tidecaller_nav_seal", templateId = "tidecaller_nav_seal", name = "Tidecaller Navigation Seal",
        category = ItemCategory.QUEST, stackable = false, quantity = 1, baseValue = 0,
        description = "Salt-silver mariner astrolabe seal of the First Accord recovered from Sunlit Coast.",
    ),
    "highland_stone_heart" to GameItem(
        id = "tpl_highland_stone_heart", templateId = "highland_stone_heart", name = "Highland Stone-Heart",
        category = ItemCategory.QUEST, stackable = false, quantity = 1, baseValue = 0,
        description = "Runed dwarven ironstone seal of the First Accord claimed in Ironcrag Foothills.",
    ),
    "reforged_anvil_core" to GameItem(
        id = "tpl_reforged_anvil_core", templateId = "reforged_anvil_core", name = "Reforged Anvil Core",
        category = ItemCategory.QUEST, stackable = false, quantity = 1, baseValue = 0,
        description = "All three Accord Seals tempered with Caldera mithril and obsidian by Hermit Smith Borin. Shatters Malakor's bone-wards.",
    ),
    "shattered_pale_crown" to GameItem(
        id = "tpl_shattered_pale_crown", templateId = "shattered_pale_crown", name = "Shattered Pale Crown",
        category = ItemCategory.QUEST, stackable = false, quantity = 1, baseValue = 0,
        description = "The cracked bone-and-obsidian diadem wrenched from Malakor the Lich Lord. Its fate rests in your hands.",
    ),
    "consecrated_oil" to GameItem(
        id = "tpl_consecrated_oil", templateId = "consecrated_oil", name = "Consecrated Vigil Oil",
        category = ItemCategory.QUEST, stackable = true, quantity = 1, baseValue = 0,
        description = "Blessed lantern oil from Healer Elara meant for the Order of Light's wandering road healers.",
    ),
    "silverwind_toll_bell" to GameItem(
        id = "tpl_silverwind_toll_bell", templateId = "silverwind_toll_bell", name = "Silverwind Bridge Bell",
        category = ItemCategory.QUEST, stackable = false, quantity = 1, baseValue = 0,
        description = "A verdigris-stained bronze bell hauled from Silverwind Brook, stamped with Valenford's founding mint seal.",
    ),
    "smuggler_cipher" to GameItem(
        id = "tpl_smuggler_cipher", templateId = "smuggler_cipher", name = "Smuggler Signal Cipher",
        category = ItemCategory.QUEST, stackable = false, quantity = 1, baseValue = 0,
        description = "Coded coastal lantern tables used by Cove Smugglers to lure merchant cutters toward hidden shoals.",
    ),
    "durn_survey_deed" to GameItem(
        id = "tpl_durn_survey_deed", templateId = "durn_survey_deed", name = "Durn's Basalt Claim Deed",
        category = ItemCategory.QUEST, stackable = false, quantity = 1, baseValue = 0,
        description = "Iron-bound mining charter proving Prospector Durn's grandfather staked Ironcrag's northern mithril seam.",
    ),
    "malakor_journal" to GameItem(
        id = "tpl_malakor_journal", templateId = "malakor_journal", name = "Malakor's Pre-Fall Journal",
        category = ItemCategory.QUEST, stackable = false, quantity = 1, baseValue = 0,
        description = "Faded arcane notes written before Malakor claimed the Pale Crown, sought by Scholar Veyra.",
    ),
    "fenna_leather_bundle" to GameItem(
        id = "tpl_fenna_leather_bundle", templateId = "fenna_leather_bundle", name = "Fenna's Smithy Apron Bundle",
        category = ItemCategory.QUEST, stackable = false, quantity = 1, baseValue = 0,
        description = "Heavy oiled leather forge aprons stitched by Fenna to settle her iron-rivet debt with Master Torin.",
    ),
    "accord_sovereign_signet" to GameItem(
        id = "tpl_accord_sovereign_signet", templateId = "accord_sovereign_signet", name = "Signet of the Reforged Accord",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.RING, stackable = false, quantity = 1, baseValue = 480,
        quality = QualityTier.LEGENDARY, armor = 10, magicBonus = 18, critBonus = 0.08, speedMod = 1.05,
        durability = 180, maxDurability = 180,
        visuals = ItemVisuals(ItemArchetype.SIGNET_RING, MaterialId.MITHRIL, VisualStyle.RUNED, TrimStyle.GOLD, "#fbbf24"),
        description = "Legendary heirloom forged to honor the hero who united Valenford's Six Realms and settled the Pale Crown.",
    ),
    "ranger_hood" to GameItem(
        id = "tpl_ranger_hood", templateId = "ranger_hood", name = "Ranger Leather Hood",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.HEAD, stackable = false, quantity = 1, baseValue = 32,
        quality = QualityTier.STANDARD, armor = 4, magicBonus = 2, critBonus = 0.02, speedMod = 1.02,
        durability = 60, maxDurability = 60,
        visuals = ItemVisuals(ItemArchetype.HOOD, MaterialId.LEATHER, VisualStyle.CLASSIC, TrimStyle.BRASS, "#2d5c3b"),
        description = "Supple forest hood guarding head and neck.",
    ),
    "traveler_trousers" to GameItem(
        id = "tpl_traveler_trousers", templateId = "traveler_trousers", name = "Stitched Hide Leggings",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.LEGS, stackable = false, quantity = 1, baseValue = 30,
        quality = QualityTier.STANDARD, armor = 4, speedMod = 1.02,
        durability = 65, maxDurability = 65,
        visuals = ItemVisuals(ItemArchetype.LEATHER_GREAVES, MaterialId.LEATHER, VisualStyle.CLASSIC, TrimStyle.NONE, "#28456c"),
        description = "Reinforced traveler leggings built for rough trails.",
    ),
    "iron_greaves" to GameItem(
        id = "tpl_iron_greaves", templateId = "iron_greaves", name = "Iron Chain Leggings",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.LEGS, stackable = false, quantity = 1, baseValue = 64,
        quality = QualityTier.FINE, armor = 9, speedMod = 1.0,
        durability = 90, maxDurability = 90,
        visuals = ItemVisuals(ItemArchetype.CHAIN_LEGGINGS, MaterialId.IRON, VisualStyle.CLASSIC, TrimStyle.BRASS, "#28456c"),
        description = "Linked iron leggings favored by Valenford road wardens.",
    ),
    "leather_bracers" to GameItem(
        id = "tpl_leather_bracers", templateId = "leather_bracers", name = "Cured Hide Vambraces",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.ARMS, stackable = false, quantity = 1, baseValue = 28,
        quality = QualityTier.STANDARD, damage = 1, armor = 4, critBonus = 0.02, speedMod = 1.02,
        durability = 60, maxDurability = 60,
        visuals = ItemVisuals(ItemArchetype.BRACERS, MaterialId.LEATHER, VisualStyle.CLASSIC, TrimStyle.BRASS, "#8f2929"),
        description = "Padded forearm guards with brass buckles.",
    ),
    "iron_gauntlets" to GameItem(
        id = "tpl_iron_gauntlets", templateId = "iron_gauntlets", name = "Iron Mail Gauntlets",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.ARMS, stackable = false, quantity = 1, baseValue = 58,
        quality = QualityTier.FINE, damage = 2, armor = 7, critBonus = 0.02,
        durability = 90, maxDurability = 90,
        visuals = ItemVisuals(ItemArchetype.CHAIN_GLOVES, MaterialId.IRON, VisualStyle.CLASSIC, TrimStyle.GOLD, "#28456c"),
        description = "Articulated iron gauntlets lending heft to sword strikes.",
    ),
    "apprentice_grimoire" to GameItem(
        id = "tpl_apprentice_grimoire", templateId = "apprentice_grimoire", name = "Moonleaf Grimoire",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.WEAPON, stackable = false, quantity = 1, baseValue = 58,
        quality = QualityTier.FINE, damage = 4, armor = 2, magicBonus = 11, critBonus = 0.03,
        durability = 75, maxDurability = 75,
        visuals = ItemVisuals(ItemArchetype.GRIMOIRE, MaterialId.OAK, VisualStyle.RUNED, TrimStyle.AZURE, "#28456c"),
        description = "Mainhand Arcane Focus (Tome). Perk: +15% Spell Power · +25% Reagent Save · +15% Magery XP.",
    ),
    "parry_dirk" to GameItem(
        id = "tpl_parry_dirk", templateId = "parry_dirk", name = "Iron Main-Gauche",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.OFFHAND, stackable = false, quantity = 1, baseValue = 52,
        quality = QualityTier.FINE, damage = 5, armor = 4, critBonus = 0.06, speedMod = 1.03,
        durability = 85, maxDurability = 85,
        visuals = ItemVisuals(ItemArchetype.PARRYBLADE, MaterialId.IRON, VisualStyle.CLASSIC, TrimStyle.BRASS, "#8f2929"),
        description = "Offhand parrying blade built for swift counter-strikes and wider Perfect Parry timing.",
    ),
    "iron_spear" to GameItem(
        id = "tpl_iron_spear", templateId = "iron_spear", name = "Iron War Spear",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.WEAPON, stackable = false, quantity = 1, baseValue = 78,
        quality = QualityTier.STANDARD, damage = 14, minDamage = 10, maxDamage = 18, armor = 1, critBonus = 0.10, speedMod = 1.04,
        durability = 88, maxDurability = 88,
        visuals = ItemVisuals(ItemArchetype.SPEAR, MaterialId.IRON, VisualStyle.CLASSIC, TrimStyle.BRASS, "#28456c"),
        description = "Long-shafted Valenford war spear with extended reach and Phalanx Skewer piercing thrust.",
    ),
    "steel_spear" to GameItem(
        id = "tpl_steel_spear", templateId = "steel_spear", name = "Tempered Steel Halberd-Spear",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.WEAPON, stackable = false, quantity = 1, baseValue = 132,
        quality = QualityTier.FINE, damage = 19, minDamage = 14, maxDamage = 24, armor = 2, critBonus = 0.12, speedMod = 1.05,
        durability = 115, maxDurability = 115,
        visuals = ItemVisuals(ItemArchetype.SPEAR, MaterialId.STEEL, VisualStyle.CRESCENT, TrimStyle.GOLD, "#8f2929"),
        description = "Tempered polearm favored by frontier pike-captains. Pierces lined foes with Phalanx Skewer.",
    ),
    "mithril_spear" to GameItem(
        id = "tpl_mithril_spear", templateId = "mithril_spear", name = "Mithril Dawn-Spear",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.WEAPON, stackable = false, quantity = 1, baseValue = 235,
        quality = QualityTier.MASTERWORK, damage = 26, minDamage = 20, maxDamage = 32, armor = 3, critBonus = 0.14, speedMod = 1.08,
        durability = 155, maxDurability = 155,
        visuals = ItemVisuals(ItemArchetype.SPEAR, MaterialId.MITHRIL, VisualStyle.RUNED, TrimStyle.AZURE, "#3b82c4"),
        description = "Feather-light mithril war spear built for blistering Phalanx Skewer lunges.",
    ),
    "iron_warhammer" to GameItem(
        id = "tpl_iron_warhammer", templateId = "iron_warhammer", name = "Iron Siege Warhammer",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.WEAPON, stackable = false, quantity = 1, baseValue = 94,
        quality = QualityTier.STANDARD, damage = 18, minDamage = 13, maxDamage = 23, armor = 1, critBonus = 0.08, speedMod = 0.80,
        durability = 96, maxDurability = 96,
        visuals = ItemVisuals(ItemArchetype.WARHAMMER, MaterialId.IRON, VisualStyle.CLASSIC, TrimStyle.BRASS, "#5c381c"),
        description = "Heavy iron maul that shatters enemy shields and unleashes Earthshaker Slams.",
    ),
    "steel_warhammer" to GameItem(
        id = "tpl_steel_warhammer", templateId = "steel_warhammer", name = "Ironcrag Steel Maul",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.WEAPON, stackable = false, quantity = 1, baseValue = 156,
        quality = QualityTier.FINE, damage = 24, minDamage = 18, maxDamage = 30, armor = 2, critBonus = 0.10, speedMod = 0.82,
        durability = 125, maxDurability = 125,
        visuals = ItemVisuals(ItemArchetype.WARHAMMER, MaterialId.STEEL, VisualStyle.SERRATED, TrimStyle.GOLD, "#8f2929"),
        description = "Flanged dwarven-pattern warhammer that sunders plate and staggers heavy brutes.",
    ),
    "mithril_warhammer" to GameItem(
        id = "tpl_mithril_warhammer", templateId = "mithril_warhammer", name = "Mithril Anvil-Breaker",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.WEAPON, stackable = false, quantity = 1, baseValue = 268,
        quality = QualityTier.MASTERWORK, damage = 31, minDamage = 24, maxDamage = 38, armor = 3, critBonus = 0.12, speedMod = 0.86,
        durability = 165, maxDurability = 165,
        visuals = ItemVisuals(ItemArchetype.WARHAMMER, MaterialId.MITHRIL, VisualStyle.RUNED, TrimStyle.GOLD, "#28456c"),
        description = "Mythic forge-maul whose Earthshaker Slam cracks shields and bone-wards alike.",
    ),
    "oak_crossbow" to GameItem(
        id = "tpl_oak_crossbow", templateId = "oak_crossbow", name = "Oak Militia Crossbow",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.WEAPON, stackable = false, quantity = 1, baseValue = 76,
        quality = QualityTier.STANDARD, damage = 15, minDamage = 11, maxDamage = 19, critBonus = 0.11, speedMod = 0.88,
        durability = 78, maxDurability = 78,
        visuals = ItemVisuals(ItemArchetype.CROSSBOW, MaterialId.OAK, VisualStyle.CLASSIC, TrimStyle.BRASS, "#2d5c3b"),
        description = "Geared militia crossbow firing heavy bolts and shield-piercing Siege Bolts.",
    ),
    "yew_crossbow" to GameItem(
        id = "tpl_yew_crossbow", templateId = "yew_crossbow", name = "Yew Heavy Arbalest",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.WEAPON, stackable = false, quantity = 1, baseValue = 138,
        quality = QualityTier.FINE, damage = 21, minDamage = 16, maxDamage = 26, critBonus = 0.13, speedMod = 0.90,
        durability = 105, maxDurability = 105,
        visuals = ItemVisuals(ItemArchetype.CROSSBOW, MaterialId.YEW, VisualStyle.CRESCENT, TrimStyle.GOLD, "#8f2929"),
        description = "High-tension yew arbalest delivering punishing bolts and staggering Siege Bolts.",
    ),
    "mithril_crossbow" to GameItem(
        id = "tpl_mithril_crossbow", templateId = "mithril_crossbow", name = "Mithril Repeating Arbalest",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.WEAPON, stackable = false, quantity = 1, baseValue = 252,
        quality = QualityTier.MASTERWORK, damage = 28, minDamage = 22, maxDamage = 34, critBonus = 0.16, speedMod = 0.96,
        durability = 150, maxDurability = 150,
        visuals = ItemVisuals(ItemArchetype.CROSSBOW, MaterialId.MITHRIL, VisualStyle.RUNED, TrimStyle.AZURE, "#3b82c4"),
        description = "Precision mithril-prodded arbalest with rapid reload and piercing Siege Bolts.",
    ),
    "copper_ring" to GameItem(
        id = "tpl_copper_ring", templateId = "copper_ring", name = "Guild Copper Signet",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.RING, stackable = false, quantity = 1, baseValue = 36,
        quality = QualityTier.STANDARD, damage = 2, armor = 2, critBonus = 0.04, magicBonus = 2,
        durability = 80, maxDurability = 80,
        visuals = ItemVisuals(ItemArchetype.SIGNET_RING, MaterialId.COPPER, VisualStyle.CLASSIC, TrimStyle.GOLD, "#b88b28"),
        description = "Engraved merchant-guild signet ring.",
    ),
    "mithril_ring" to GameItem(
        id = "tpl_mithril_ring", templateId = "mithril_ring", name = "Mithril Moonstone Ring",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.RING, stackable = false, quantity = 1, baseValue = 110,
        quality = QualityTier.MASTERWORK, damage = 2, armor = 3, critBonus = 0.05, magicBonus = 9,
        durability = 140, maxDurability = 140,
        visuals = ItemVisuals(ItemArchetype.GEM_RING, MaterialId.MITHRIL, VisualStyle.RUNED, TrimStyle.AZURE, "#3b82c4"),
        description = "Luminous mithril band set with a shimmering Moonstone.",
    ),
    "silver_bracelet" to GameItem(
        id = "tpl_silver_bracelet", templateId = "silver_bracelet", name = "Steel Wrist Cuff",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.BRACELET, stackable = false, quantity = 1, baseValue = 48,
        quality = QualityTier.FINE, damage = 2, armor = 3, critBonus = 0.03, speedMod = 1.03,
        durability = 95, maxDurability = 95,
        visuals = ItemVisuals(ItemArchetype.CUFF_BRACELET, MaterialId.STEEL, VisualStyle.CLASSIC, TrimStyle.GOLD, "#28456c"),
        description = "Polished wrist cuff that steadies parry and swing.",
    ),
    "warded_bangle" to GameItem(
        id = "tpl_warded_bangle", templateId = "warded_bangle", name = "Yew Warded Bangle",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.BRACELET, stackable = false, quantity = 1, baseValue = 62,
        quality = QualityTier.FINE, armor = 3, magicBonus = 7, critBonus = 0.02, speedMod = 1.03,
        durability = 90, maxDurability = 90,
        visuals = ItemVisuals(ItemArchetype.RUNED_BANGLE, MaterialId.YEW, VisualStyle.RUNED, TrimStyle.AZURE, "#2d5c3b"),
        description = "Carved yew bangle pulsing with protective woodland wards.",
    ),
    "amber_pendant" to GameItem(
        id = "tpl_amber_pendant", templateId = "amber_pendant", name = "Sun-Amber Pendant",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.NECKLACE, stackable = false, quantity = 1, baseValue = 52,
        quality = QualityTier.STANDARD, damage = 1, armor = 3, critBonus = 0.03, magicBonus = 5,
        durability = 85, maxDurability = 85,
        visuals = ItemVisuals(ItemArchetype.PENDANT, MaterialId.COPPER, VisualStyle.CLASSIC, TrimStyle.GOLD, "#b88b28"),
        description = "Warm amber talisman worn over armor.",
    ),
    "arcane_amulet" to GameItem(
        id = "tpl_arcane_amulet", templateId = "arcane_amulet", name = "Mithril Archmage Amulet",
        category = ItemCategory.EQUIPMENT, slot = EquipSlot.NECKLACE, stackable = false, quantity = 1, baseValue = 128,
        quality = QualityTier.MASTERWORK, armor = 4, critBonus = 0.03, magicBonus = 13, speedMod = 1.02,
        durability = 145, maxDurability = 145,
        visuals = ItemVisuals(ItemArchetype.AMULET, MaterialId.MITHRIL, VisualStyle.RUNED, TrimStyle.AZURE, "#28456c"),
        description = "Ancient spellward medallion overflowing with arcane potency.",
    ),
    "waystone_charge" to GameItem(
        id = "tpl_waystone_charge", templateId = "waystone_charge", name = "Waystone Aether-Charge",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 26,
        description = "Crystallized ley-spark used to traverse the Attuned Waystone Network across the realms.",
    ),
    "campfire_kit" to GameItem(
        id = "tpl_campfire_kit", templateId = "campfire_kit", name = "Frontier Campfire & Bedroll Kit",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 24,
        description = "Use outdoors to pitch a crackling 3-minute campfire for field smelting, cooking, warmth regen, and camping until Dawn or Dusk.",
    ),
    "valenford_hearth_pie" to GameItem(
        id = "tpl_valenford_hearth_pie", templateId = "valenford_hearth_pie", name = "Valenford Golden Hearth-Pie",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 34,
        healHp = 42, restoreFood = 75, restoreRest = 22,
        buffKind = BuffKind.WELL_FED_FEAST, buffDurationSec = 480, buffLabel = "Valenford Hearth-Feast",
        buffSummary = "+15 Max HP · +12% Melee & Bow DMG (8m)", buffColor = "#f59e0b",
        description = "Valenford signature crust baked with spiced game and hearth herbs. Grants +15 Max HP & +12% Physical DMG for 8m.",
    ),
    "elderwood_venison_stew" to GameItem(
        id = "tpl_elderwood_venison_stew", templateId = "elderwood_venison_stew", name = "Elderwood Moon-Herb Stew",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 36,
        healHp = 38, healStam = 30, restoreFood = 70, restoreWater = 30,
        buffKind = BuffKind.STAMINA_SURGE, buffDurationSec = 480, buffLabel = "Sylvan Stride",
        buffSummary = "+14% Move Speed · +45% Stamina Regen (8m)", buffColor = "#10b981",
        description = "Whispering Woods ranger pot simmered with Moonleaf and wild berries. Grants +14% Move Speed & +45% Stamina Regen for 8m.",
    ),
    "ironcrag_miner_stout" to GameItem(
        id = "tpl_ironcrag_miner_stout", templateId = "ironcrag_miner_stout", name = "Ironcrag Malt & Stone-Ale",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 35,
        healHp = 30, restoreFood = 35, restoreWater = 65,
        buffKind = BuffKind.FROST_SKIN, buffDurationSec = 480, buffLabel = "Highland Grit",
        buffSummary = "+8 Defense · Blizzard Immunity (8m)", buffColor = "#38bdf8",
        description = "Dark highland brew aged in iron-hooped casks. Grants +8 Defense and negates blizzard chill for 8m.",
    ),
    "sunlit_saffron_bisque" to GameItem(
        id = "tpl_sunlit_saffron_bisque", templateId = "sunlit_saffron_bisque", name = "Sunlit Harbor Saffron Bisque",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 38,
        healHp = 36, healMp = 32, restoreFood = 65, restoreWater = 45,
        buffKind = BuffKind.TREASURE_LUCK, buffDurationSec = 480, buffLabel = "Mariner's Fortune",
        buffSummary = "+35% Fishing Luck · Higher Map & Coffer Odds (8m)", buffColor = "#fbbf24",
        description = "Creamy coastal bisque steeped with sea-saffron and coastal catch. Boosts Fishing tier luck & treasure odds for 8m.",
    ),
    "caldera_cinder_chili" to GameItem(
        id = "tpl_caldera_cinder_chili", templateId = "caldera_cinder_chili", name = "Caldera Cinder-Pepper Roast",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 40,
        healHp = 46, healStam = 25, restoreFood = 75,
        buffKind = BuffKind.FIRE_WARD, buffDurationSec = 480, buffLabel = "Basalt Ward",
        buffSummary = "Heatwave Immunity · -35% Fire & Burn DMG (8m)", buffColor = "#f97316",
        description = "Volcanic game roast seasoned with ember-peppers. Grants Heatwave Immunity & -35% Fire/Elemental DMG for 8m.",
    ),
    "ruins_astral_nectar" to GameItem(
        id = "tpl_ruins_astral_nectar", templateId = "ruins_astral_nectar", name = "Sanctum Astral Nectar",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 42,
        healHp = 25, healMp = 55, restoreWater = 65, restoreRest = 25,
        buffKind = BuffKind.MANA_CLARITY, buffDurationSec = 480, buffLabel = "Astral Clarity",
        buffSummary = "+20% Spell DMG · +50% MP Regen (8m)", buffColor = "#a855f7",
        description = "Luminous draught distilled from Fey-Pollen and sacred spring water. Grants +20% Spell Power & +50% Mana Regen for 8m.",
    ),
) + FISHING_EXPANSION_ITEM_TEMPLATES + MAGIC_EXPANSION_ITEM_TEMPLATES + DUNGEON_RELIC_TEMPLATES + SURVIVAL_GATHERING_ITEM_TEMPLATES + CRAFTING_SYNERGY_ITEM_TEMPLATES + CARTOGRAPHY_ITEM_TEMPLATES + SEASONAL_ITEM_TEMPLATES + HOMESTEAD_ITEM_TEMPLATES + SUBTERFUGE_ITEM_TEMPLATES + HARVESTING_EXPANSION_ITEM_TEMPLATES

val ITEM_WEIGHTS: Map<String, Double> = mapOf(
    "copper_ore" to 1.5, "iron_ore" to 1.8, "mithril_ore" to 1.4, "obsidian_shard" to 1.6,
    "copper_ingot" to 2.0, "iron_ingot" to 2.2, "steel_ingot" to 2.0, "mithril_ingot" to 1.2,
    "oak_timber" to 1.6, "yew_timber" to 1.4, "cured_hide" to 0.9, "coal" to 0.8,
    "arcane_herb" to 0.2, "fey_dust" to 0.1, "spider_venom" to 0.3, "ectoplasm" to 0.2, "wyvern_scale" to 0.8,
    "taming_treat" to 0.2, "silken_snare" to 0.4, "rune_tether" to 0.3, "ember_lure" to 0.4, "soul_seal" to 0.5,
    "healing_potion" to 0.5, "mana_potion" to 0.5, "bandage" to 0.2, "wild_berries" to 0.2,
    "hearth_bread" to 0.5, "trail_rations" to 0.6, "roasted_venison" to 0.8, "spring_waterskin" to 1.0,
    "spiced_cider" to 0.9, "treasure_map" to 0.2,
    "bait_grub" to 0.1, "lure_copper" to 0.15, "lure_fey" to 0.1, "lure_mithril" to 0.2,
    "fish_minnow" to 0.3, "fish_trout" to 0.6, "fish_sunfish" to 0.5, "fish_pike" to 1.1,
    "fish_snapper" to 1.0, "fish_carp" to 1.1, "fish_moonbass" to 1.3, "fish_reefeel" to 1.4,
    "fish_cinderloach" to 1.2, "fish_sturgeon" to 2.2, "fish_astralkoi" to 1.6, "fish_abyssray" to 2.0,
    "seared_fillet" to 0.6, "harbor_chowder" to 0.9,
    "copper_arrow" to 0.05, "iron_arrow" to 0.06, "mithril_arrow" to 0.04,
    "arrow_fire" to 0.06, "arrow_frost" to 0.06, "arrow_venom" to 0.05, "arrow_silver" to 0.05,
    "oil_fire" to 0.35, "oil_frost" to 0.35, "oil_venom" to 0.35, "oil_silver" to 0.35,
    "lockpick" to 0.05, "repair_kit" to 0.8, "lantern_oil" to 0.5, "blank_runestone" to 0.4,
    "leather_saddlebag" to 1.5,
    "elixir_fire_ward" to 0.45, "elixir_frost_skin" to 0.45, "elixir_stamina_surge" to 0.45,
    "elixir_venom_edge" to 0.4, "elixir_treasure_luck" to 0.45,
    "cooked_steak_herb" to 0.7, "spiced_moonbass_plate" to 0.7, "angler_crown_chowder" to 1.0,
    "waystone_charge" to 0.2, "campfire_kit" to 1.4,
    "valenford_hearth_pie" to 0.7, "elderwood_venison_stew" to 0.8, "ironcrag_miner_stout" to 0.8,
    "sunlit_saffron_bisque" to 0.8, "caldera_cinder_chili" to 0.8, "ruins_astral_nectar" to 0.6,
    "dwarven_coal" to 0.5, "blighted_heartwood" to 0.8, "tax_ledger" to 0.4,
    "accord_sovereign_signet" to 0.2, "sylvan_accord_seal" to 0.3, "tidecaller_nav_seal" to 0.3,
    "highland_stone_heart" to 1.2, "reforged_anvil_core" to 1.8, "shattered_pale_crown" to 0.9,
    "consecrated_oil" to 0.35, "silverwind_toll_bell" to 1.4, "smuggler_cipher" to 0.2,
    "durn_survey_deed" to 0.2, "malakor_journal" to 0.6, "fenna_leather_bundle" to 1.8,
) + FISHING_EXPANSION_ITEM_WEIGHTS + MAGIC_EXPANSION_ITEM_WEIGHTS + SURVIVAL_GATHERING_ITEM_WEIGHTS + CRAFTING_SYNERGY_ITEM_WEIGHTS + CARTOGRAPHY_ITEM_WEIGHTS + SEASONAL_ITEM_WEIGHTS + HOMESTEAD_ITEM_WEIGHTS + SUBTERFUGE_ITEM_WEIGHTS + HARVESTING_EXPANSION_ITEM_WEIGHTS

private val EQUIPMENT_BASE_WEIGHTS: Map<ItemArchetype, Double> = mapOf(
    ItemArchetype.DAGGER to 1.5, ItemArchetype.SHORTSWORD to 3.0, ItemArchetype.BROADSWORD to 4.5,
    ItemArchetype.BATTLEAXE to 6.0, ItemArchetype.GREATSWORD to 8.5, ItemArchetype.SPEAR to 5.0,
    ItemArchetype.WARHAMMER to 8.0, ItemArchetype.WARSTAFF to 4.0,
    ItemArchetype.WAND to 1.2, ItemArchetype.ARCANE_ORB to 2.0, ItemArchetype.SCEPTER to 2.8,
    ItemArchetype.BOW to 2.6, ItemArchetype.CROSSBOW to 4.8, ItemArchetype.TUNIC to 3.0, ItemArchetype.JERKIN to 4.5,
    ItemArchetype.HAUBERK to 9.0, ItemArchetype.PLATE to 14.0, ItemArchetype.CAP to 1.0,
    ItemArchetype.HOOD to 1.2, ItemArchetype.IRONHELM to 3.2, ItemArchetype.GREATHELM to 4.8,
    ItemArchetype.CROWNEDHELM to 4.2, ItemArchetype.TROUSERS to 2.0, ItemArchetype.LEATHER_GREAVES to 2.8,
    ItemArchetype.CHAIN_LEGGINGS to 5.5, ItemArchetype.PLATE_GREAVES to 8.0, ItemArchetype.BRACERS to 1.6,
    ItemArchetype.CHAIN_GLOVES to 2.6, ItemArchetype.PLATE_GAUNTLETS to 3.8, ItemArchetype.BUCKLER to 2.8,
    ItemArchetype.KITESHIELD to 5.5, ItemArchetype.TOWERSHIELD to 9.5, ItemArchetype.GRIMOIRE to 2.2,
    ItemArchetype.PARRYBLADE to 1.8, ItemArchetype.FISHING_ROD to 1.6, ItemArchetype.CLOAK to 1.8,
    ItemArchetype.SIGNET_RING to 0.2, ItemArchetype.GEM_RING to 0.2, ItemArchetype.CUFF_BRACELET to 0.4,
    ItemArchetype.RUNED_BANGLE to 0.4, ItemArchetype.PENDANT to 0.3, ItemArchetype.AMULET to 0.4,
    ItemArchetype.ANGLER_HAT to 0.9, ItemArchetype.WADER_BOOTS to 2.6, ItemArchetype.TACKLE_CHARM to 0.3,
)

private val MATERIAL_WEIGHT_MULT: Map<MaterialId, Double> = mapOf(
    MaterialId.OAK to 0.9, MaterialId.YEW to 0.85, MaterialId.LEATHER to 0.85,
    MaterialId.COPPER to 1.05, MaterialId.IRON to 1.15, MaterialId.STEEL to 1.05,
    MaterialId.MITHRIL to 0.55, MaterialId.OBSIDIAN to 1.2,
)

private fun round1(v: Double): Double = (v * 10.0).roundToInt() / 10.0
private fun round2(v: Double): Double = (v * 100.0).roundToInt() / 100.0
private fun round3(v: Double): Double = (v * 1000.0).roundToInt() / 1000.0

fun getItemUnitWeight(item: GameItem?): Double {
    if (item == null) return 0.0
    item.weight?.let { w -> if (w.isFinite() && w > 0.0) return round1(w) }
    ITEM_WEIGHTS[item.templateId]?.let { return it }
    item.visuals?.let { vis ->
        val base = EQUIPMENT_BASE_WEIGHTS[vis.archetype] ?: 2.5
        val mult = MATERIAL_WEIGHT_MULT[vis.material] ?: 1.0
        return max(0.1, round1(base * mult))
    }
    if (item.category == ItemCategory.EQUIPMENT) return 3.0
    if (item.category == ItemCategory.QUEST) return 0.4
    return 0.5
}

fun getInventoryWeight(inventory: List<GameItem>?): Double {
    if (inventory.isNullOrEmpty()) return 0.0
    var total = 0.0
    for (it in inventory) {
        total += getItemUnitWeight(it) * max(1, it.quantity)
    }
    return round1(total)
}

fun getMaxCarryWeight(
    maxHp: Double,
    maxStamina: Double,
    athleticsLevel: Double = 0.0,
    saddlebagTier: Int = 0,
    companionBonusLb: Int = 0,
    buffBonusLb: Int = 0,
): Int {
    val base = maxHp * 0.4 + maxStamina * 0.6
    val ath = max(0.0, athleticsLevel) * 0.5
    val bag = max(0, saddlebagTier) * 18
    return max(50.0, base + ath + bag + companionBonusLb + buffBonusLb).roundToInt()
}

enum class EncumbranceTier(val wire: String) {
    NORMAL("normal"),
    BURDENED("burdened"),
    ENCUMBERED("encumbered"),
    OVERBURDENED("overburdened"),
}

data class EncumbranceInfo(
    val tier: EncumbranceTier,
    val label: String,
    val colorHex: String,
    val ratio: Double,
    val pct: Int,
    val moveMult: Double,
    val stamRegenMult: Double,
    val stamCostMult: Double,
    val attackCooldownMult: Double,
    val moveStamDrainPerSec: Double,
    val canDodge: Boolean,
    val dodgeSpeedMult: Double,
    val exertionMult: Double,
    val summary: String,
)

fun getPlayerMaxCarryWeight(player: PlayerState): Int {
    val compBonus = getCombinedCompanionPlayerBonuses(getActiveCompanions(player)).carryBonusLb
    val buffBonus = getEffectiveBuffModifiers(player.activeBuffs).carryWeightBonus
    return getMaxCarryWeight(
        player.maxHp,
        player.maxStamina,
        player.skills[SkillId.ATHLETICS] ?: 0.0,
        player.saddlebagTier,
        compBonus,
        buffBonus,
    )
}

fun getEncumbranceInfo(
    currentWeight: Double,
    maxWeight: Double,
    athleticsLevel: Double = 0.0,
): EncumbranceInfo {
    val safeMax = max(1.0, maxWeight)
    val ratio = max(0.0, currentWeight / safeMax)
    val pct = (ratio * 100.0).roundToInt()
    val athMit = kotlin.math.min(0.35, max(0.0, athleticsLevel) * 0.0035)
    fun softenPenalty(mult: Double) = round3(mult + (1.0 - mult) * athMit)
    fun softenIncrease(mult: Double) = round3(mult - (mult - 1.0) * athMit)

    return when {
        ratio >= 1.25 -> EncumbranceInfo(
            tier = EncumbranceTier.OVERBURDENED,
            label = "Overburdened",
            colorHex = "#ef4444",
            ratio = ratio,
            pct = pct,
            moveMult = softenPenalty(0.45),
            stamRegenMult = softenPenalty(0.2),
            stamCostMult = softenIncrease(1.6),
            attackCooldownMult = softenIncrease(1.3),
            moveStamDrainPerSec = round2(7.5 * (1.0 - athMit)),
            canDodge = athleticsLevel >= 40.0,
            dodgeSpeedMult = if (athleticsLevel >= 40.0) 0.5 else 0.0,
            exertionMult = softenIncrease(1.35),
            summary = if (athleticsLevel >= 40.0) {
                "-55% Move Speed (Athletics mitigated) · Heavy Stamina Drain & Swing Delay."
            } else {
                "-55% Move Speed · -80% Stamina Regen · Cannot Dodge · Heavy Stamina Drain & +30% Swing Delay."
            },
        )
        ratio >= 1.0 -> EncumbranceInfo(
            tier = EncumbranceTier.ENCUMBERED,
            label = "Encumbered",
            colorHex = "#fb923c",
            ratio = ratio,
            pct = pct,
            moveMult = softenPenalty(0.68),
            stamRegenMult = softenPenalty(0.45),
            stamCostMult = softenIncrease(1.5),
            attackCooldownMult = softenIncrease(1.15),
            moveStamDrainPerSec = round2(3.5 * (1.0 - athMit)),
            canDodge = true,
            dodgeSpeedMult = softenPenalty(0.75),
            exertionMult = softenIncrease(1.2),
            summary = "-32% Move Speed · -55% Stamina Regen · Moving Drains Stamina · +50% Dodge/Power Cost · +15% Swing Delay.",
        )
        ratio >= 0.75 -> EncumbranceInfo(
            tier = EncumbranceTier.BURDENED,
            label = "Burdened",
            colorHex = "#fbbf24",
            ratio = ratio,
            pct = pct,
            moveMult = softenPenalty(0.88),
            stamRegenMult = softenPenalty(0.75),
            stamCostMult = softenIncrease(1.25),
            attackCooldownMult = 1.0,
            moveStamDrainPerSec = 0.0,
            canDodge = true,
            dodgeSpeedMult = softenPenalty(0.9),
            exertionMult = softenIncrease(1.08),
            summary = "-12% Move Speed · -25% Stamina Regen · +25% Dodge & Power Strike Stamina Cost.",
        )
        else -> EncumbranceInfo(
            tier = EncumbranceTier.NORMAL,
            label = "Light",
            colorHex = "#34d399",
            ratio = ratio,
            pct = pct,
            moveMult = 1.0,
            stamRegenMult = 1.0,
            stamCostMult = 1.0,
            attackCooldownMult = 1.0,
            moveStamDrainPerSec = 0.0,
            canDodge = true,
            dodgeSpeedMult = 1.0,
            exertionMult = 1.0,
            summary = "Unburdened — full movement agility and stamina recovery.",
        )
    }
}

fun createItemFromTemplate(
    templateId: String,
    quantity: Int = 1,
    nameOverride: String? = null,
    descriptionOverride: String? = null,
): GameItem {
    val uid = "${templateId}_${Random.nextInt(100000, 999999)}"
    val tpl = RESOURCE_ITEMS[templateId]
    if (tpl != null) {
        val base = tpl.copy(
            id = uid,
            quantity = quantity,
            name = nameOverride ?: tpl.name,
            description = descriptionOverride ?: tpl.description,
        )
        return base.copy(weight = getItemUnitWeight(base))
    }
    val fallback = GameItem(
        id = uid,
        templateId = templateId,
        name = nameOverride ?: templateId,
        category = ItemCategory.RESOURCE,
        stackable = true,
        quantity = quantity,
        baseValue = 5,
        description = descriptionOverride ?: "Trade goods.",
    )
    return fallback.copy(weight = getItemUnitWeight(fallback))
}

fun getItemDisplayName(templateId: String): String =
    RESOURCE_ITEMS[templateId]?.name ?: templateId

data class ArchetypeDef(
    val origin: CharacterOrigin,
    val title: String,
    val subtitle: String,
    val gold: Int,
    val skillBonuses: Map<SkillId, Double>,
    val starterPack: List<ItemQuantity>,
)

val ARCHETYPE_LOADOUTS: Map<CharacterOrigin, ArchetypeDef> = mapOf(
    CharacterOrigin.WARRIOR to ArchetypeDef(
        origin = CharacterOrigin.WARRIOR,
        title = "Warrior",
        subtitle = "Heavy vanguard trained in swordplay, shield defense, and battlefield tactics.",
        gold = 65,
        skillBonuses = mapOf(SkillId.SWORDSMANSHIP to 20.0, SkillId.PARRYING to 16.0, SkillId.TACTICS to 14.0),
        starterPack = listOf(
            ItemQuantity("bandage", 5),
            ItemQuantity("healing_potion", 2),
            ItemQuantity("trail_rations", 3),
            ItemQuantity("spring_waterskin", 2),
            ItemQuantity("copper_ingot", 2),
        ),
    ),
    CharacterOrigin.CASTER to ArchetypeDef(
        origin = CharacterOrigin.CASTER,
        title = "Caster",
        subtitle = "Arcane initiate wielding runed focus staves, grimoires, and woodland herbs.",
        gold = 75,
        skillBonuses = mapOf(SkillId.MAGERY to 20.0, SkillId.TAILORING to 10.0, SkillId.TACTICS to 8.0),
        starterPack = listOf(
            ItemQuantity("mana_potion", 3),
            ItemQuantity("healing_potion", 1),
            ItemQuantity("arcane_herb", 4),
            ItemQuantity("bandage", 2),
            ItemQuantity("hearth_bread", 2),
            ItemQuantity("spring_waterskin", 2),
        ),
    ),
    CharacterOrigin.CRAFTER to ArchetypeDef(
        origin = CharacterOrigin.CRAFTER,
        title = "Crafter",
        subtitle = "Workshop artisan fluent in smelting ore, hewing timber, smithing, and leatherwork.",
        gold = 75,
        skillBonuses = mapOf(
            SkillId.BLACKSMITHING to 18.0, SkillId.MINING to 16.0,
            SkillId.TAILORING to 12.0, SkillId.LUMBERJACKING to 12.0,
        ),
        starterPack = listOf(
            ItemQuantity("copper_ore", 6),
            ItemQuantity("iron_ore", 4),
            ItemQuantity("coal", 4),
            ItemQuantity("copper_ingot", 4),
            ItemQuantity("oak_timber", 6),
            ItemQuantity("cured_hide", 4),
            ItemQuantity("trail_rations", 2),
            ItemQuantity("spring_waterskin", 2),
            ItemQuantity("bandage", 2),
        ),
    ),
    CharacterOrigin.MERCHANT to ArchetypeDef(
        origin = CharacterOrigin.MERCHANT,
        title = "Merchant",
        subtitle = "Caravan broker starting with deep coffers, trade stock, and travel gear.",
        gold = 195,
        skillBonuses = mapOf(SkillId.MERCANTILE to 20.0, SkillId.TAMING to 10.0, SkillId.TACTICS to 8.0),
        starterPack = listOf(
            ItemQuantity("copper_ingot", 3),
            ItemQuantity("oak_timber", 3),
            ItemQuantity("cured_hide", 3),
            ItemQuantity("arcane_herb", 2),
            ItemQuantity("spiced_cider", 2),
            ItemQuantity("taming_treat", 3),
            ItemQuantity("bandage", 2),
            ItemQuantity("healing_potion", 1),
        ),
    ),
)

private fun makeStarterItem(
    idSuffix: String,
    templateId: String,
    name: String,
    slot: EquipSlot,
    visuals: ItemVisuals,
    baseValue: Int,
    description: String,
    damage: Int? = null,
    armor: Int? = null,
    critBonus: Double? = null,
    magicBonus: Int? = null,
    speedMod: Double? = null,
    durability: Int = 60,
): GameItem {
    val ranges = getBlueprintAttributeRanges(visuals.archetype, visuals.material, visuals.style)
    val hasWeaponDmg = (damage ?: 0) > 0 || ranges.normalMaxDmg.second > 0
    val minDmg = when {
        ranges.normalMaxDmg.second > 0 -> ((ranges.normalMinDmg.first + ranges.normalMinDmg.second) / 2.0).roundToInt()
        hasWeaponDmg -> max(1, ((damage ?: 2) * 0.35).toInt())
        else -> null
    }
    val maxDmg = when {
        ranges.normalMaxDmg.second > 0 -> ((ranges.normalMaxDmg.first + ranges.normalMaxDmg.second) / 2.0).roundToInt()
        hasWeaponDmg -> max((minDmg ?: 1) + 2, kotlin.math.ceil((damage ?: 4) * 0.65).toInt())
        else -> null
    }
    val armorVal = if (ranges.normalArmor.second > 0 && (armor ?: 0) > 0) {
        ((ranges.normalArmor.first + ranges.normalArmor.second) / 2.0).roundToInt()
    } else (armor ?: 0)

    val item = GameItem(
        id = "starter_$idSuffix",
        templateId = templateId,
        name = name,
        category = ItemCategory.EQUIPMENT,
        slot = slot,
        stackable = false,
        quantity = 1,
        baseValue = baseValue,
        description = description,
        visuals = visuals,
        quality = QualityTier.STANDARD,
        damage = if (minDmg != null && maxDmg != null) ((minDmg + maxDmg) / 2.0).roundToInt() else (damage ?: 0),
        minDamage = minDmg,
        maxDamage = maxDmg,
        armor = armorVal,
        critBonus = critBonus,
        magicBonus = magicBonus,
        speedMod = speedMod,
        durability = durability,
        maxDurability = durability,
        statRollInfo = ItemStatRollInfo(
            normalMinDmg = if (ranges.normalMaxDmg.second > 0) ranges.normalMinDmg else null,
            normalMaxDmg = if (ranges.normalMaxDmg.second > 0) ranges.normalMaxDmg else null,
            normalArmor = if (ranges.normalArmor.second > 0) ranges.normalArmor else null,
            normalMagic = if (ranges.normalMagic.second > 0) ranges.normalMagic else null,
        ),
    )
    return item.copy(weight = getItemUnitWeight(item))
}

data class SkillStarterGrant(
    val skill: SkillId,
    val bonus: Double,
    val bonusGold: Int = 0,
    val summary: String,
    val equipment: List<GameItem>,
    val pack: List<ItemQuantity>,
)

val SKILL_STARTER_GRANTS: Map<SkillId, SkillStarterGrant> = mapOf(
    SkillId.SWORDSMANSHIP to SkillStarterGrant(
        SkillId.SWORDSMANSHIP, 15.0, 0, "Broadsword, copper bracers & healing bandages",
        listOf(
            makeStarterItem("skill_sword_wep", "copper_broadsword", "Copper Arming Broadsword", EquipSlot.WEAPON,
                ItemVisuals(ItemArchetype.BROADSWORD, MaterialId.COPPER, VisualStyle.CLASSIC, TrimStyle.BRASS, "#28456c"),
                38, "Balanced Valenford militia broadsword.", damage = 14, critBonus = 0.06, speedMod = 1.05),
            makeStarterItem("skill_sword_arms", "copper_bracers", "Copper Militia Bracers", EquipSlot.ARMS,
                ItemVisuals(ItemArchetype.BRACERS, MaterialId.COPPER, VisualStyle.CLASSIC, TrimStyle.BRASS, "#28456c"),
                24, "Sturdy forearm guards for swordplay.", damage = 1, armor = 4),
        ),
        listOf(ItemQuantity("bandage", 3), ItemQuantity("healing_potion", 1)),
    ),
    SkillId.TACTICS to SkillStarterGrant(
        SkillId.TACTICS, 15.0, 0, "Scout hood, swift hide greaves & trail rations",
        listOf(
            makeStarterItem("skill_tactics_head", "ranger_hood", "Pathfinder Hood", EquipSlot.HEAD,
                ItemVisuals(ItemArchetype.HOOD, MaterialId.LEATHER, VisualStyle.CLASSIC, TrimStyle.BRASS, "#28456c"),
                28, "Supple scout hood offering clear sightlines.", armor = 4, critBonus = 0.02, speedMod = 1.02),
            makeStarterItem("skill_tactics_legs", "traveler_trousers", "Swift Hide Greaves", EquipSlot.LEGS,
                ItemVisuals(ItemArchetype.LEATHER_GREAVES, MaterialId.LEATHER, VisualStyle.CLASSIC, TrimStyle.NONE, "#28456c"),
                28, "Fitted trail greaves cut for nimble footwork.", armor = 4, speedMod = 1.03),
        ),
        listOf(ItemQuantity("trail_rations", 2), ItemQuantity("bandage", 2)),
    ),
    SkillId.PARRYING to SkillStarterGrant(
        SkillId.PARRYING, 15.0, 0, "Oak buckler, copper chain hauberk & repair ingots",
        listOf(
            makeStarterItem("skill_parry_off", "oak_buckler", "Oak Militia Buckler", EquipSlot.OFFHAND,
                ItemVisuals(ItemArchetype.BUCKLER, MaterialId.OAK, VisualStyle.CLASSIC, TrimStyle.BRASS, "#28456c"),
                28, "Light shield painted in Valenford colors.", armor = 6),
            makeStarterItem("skill_parry_chest", "copper_hauberk", "Copper Chain Hauberk", EquipSlot.CHEST,
                ItemVisuals(ItemArchetype.HAUBERK, MaterialId.COPPER, VisualStyle.CLASSIC, TrimStyle.BRASS, "#28456c"),
                38, "Riveted copper mail shirt.", armor = 9),
        ),
        listOf(ItemQuantity("copper_ingot", 2), ItemQuantity("bandage", 2)),
    ),
    SkillId.MAGERY to SkillStarterGrant(
        SkillId.MAGERY, 15.0, 0, "Apprentice staff, spare oak wand & mana draughts",
        listOf(
            makeStarterItem("skill_mage_wep", "oak_warstaff", "Oak Apprentice Staff", EquipSlot.WEAPON,
                ItemVisuals(ItemArchetype.WARSTAFF, MaterialId.OAK, VisualStyle.RUNED, TrimStyle.AZURE, "#28456c"),
                36, "Mainhand Arcane Focus (Staff). Perk: +24% Elemental & Shadow Power · +25 Max Mana.", damage = 11, magicBonus = 12, speedMod = 1.04),
            makeStarterItem("skill_mage_tome", "apprentice_grimoire", "Novice Spell Grimoire", EquipSlot.WEAPON,
                ItemVisuals(ItemArchetype.GRIMOIRE, MaterialId.OAK, VisualStyle.RUNED, TrimStyle.AZURE, "#28456c"),
                36, "Mainhand Arcane Focus (Tome). Perk: +15% Spell Power · +25% Reagent Save · +15% Magery XP.", damage = 4, armor = 2, magicBonus = 10),
        ),
        listOf(ItemQuantity("mana_potion", 3), ItemQuantity("arcane_herb", 3)),
    ),
    SkillId.MINING to SkillStarterGrant(
        SkillId.MINING, 15.0, 0, "Iron mining cleaver, miner helm & ore satchel",
        listOf(
            makeStarterItem("skill_mine_wep", "iron_cleaver", "Iron Mining Cleaver", EquipSlot.WEAPON,
                ItemVisuals(ItemArchetype.BATTLEAXE, MaterialId.IRON, VisualStyle.CLASSIC, TrimStyle.BRASS, "#8f2929"),
                40, "Hefty iron cleaver forged for rock and foe alike.", damage = 15, critBonus = 0.05, speedMod = 0.94),
            makeStarterItem("skill_mine_head", "miner_cap", "Iron-Brimmed Miner Cap", EquipSlot.HEAD,
                ItemVisuals(ItemArchetype.IRONHELM, MaterialId.COPPER, VisualStyle.CLASSIC, TrimStyle.BRASS, "#8f2929"),
                28, "Reinforced helm built to deflect falling stone.", armor = 5),
        ),
        listOf(ItemQuantity("copper_ore", 5), ItemQuantity("iron_ore", 3), ItemQuantity("coal", 3)),
    ),
    SkillId.LUMBERJACKING to SkillStarterGrant(
        SkillId.LUMBERJACKING, 15.0, 0, "Woodsman hand-axe, ranger hood & seasoned timber",
        listOf(
            makeStarterItem("skill_lumber_wep", "copper_battleaxe", "Woodsman Hand-Axe", EquipSlot.WEAPON,
                ItemVisuals(ItemArchetype.BATTLEAXE, MaterialId.COPPER, VisualStyle.CLASSIC, TrimStyle.BRASS, "#2d5c3b"),
                34, "Balanced felling axe that splits oak and shields.", damage = 13, critBonus = 0.05, speedMod = 1.0),
            makeStarterItem("skill_lumber_head", "ranger_hood", "Forester Wool Hood", EquipSlot.HEAD,
                ItemVisuals(ItemArchetype.HOOD, MaterialId.LEATHER, VisualStyle.CLASSIC, TrimStyle.NONE, "#2d5c3b"),
                24, "Moss-green hood worn by woodland timberwrights.", armor = 4),
        ),
        listOf(ItemQuantity("oak_timber", 6), ItemQuantity("yew_timber", 2), ItemQuantity("wild_berries", 3)),
    ),
    SkillId.BLACKSMITHING to SkillStarterGrant(
        SkillId.BLACKSMITHING, 15.0, 0, "Forge apron hauberk, smith bracers & smelted ingots",
        listOf(
            makeStarterItem("skill_smith_chest", "forge_jerkin", "Forgemaster Apron", EquipSlot.CHEST,
                ItemVisuals(ItemArchetype.HAUBERK, MaterialId.COPPER, VisualStyle.CLASSIC, TrimStyle.BRASS, "#8f2929"),
                36, "Thick forge apron studded with copper plates.", armor = 8),
            makeStarterItem("skill_smith_arms", "leather_bracers", "Heavy Smith Bracers", EquipSlot.ARMS,
                ItemVisuals(ItemArchetype.BRACERS, MaterialId.LEATHER, VisualStyle.CLASSIC, TrimStyle.BRASS, "#2e2c36"),
                22, "Heat-resistant leather wrist guards.", damage = 1, armor = 4),
        ),
        listOf(ItemQuantity("copper_ingot", 4), ItemQuantity("iron_ingot", 2), ItemQuantity("coal", 3)),
    ),
    SkillId.TAILORING to SkillStarterGrant(
        SkillId.TAILORING, 15.0, 0, "Tailored traveler cloak, hide leggings & cured hides",
        listOf(
            makeStarterItem("skill_tailor_cloak", "traveler_cloak", "Artisan Woven Mantle", EquipSlot.CLOAK,
                ItemVisuals(ItemArchetype.CLOAK, MaterialId.LEATHER, VisualStyle.CLASSIC, TrimStyle.GOLD, "#28456c"),
                30, "Finely stitched mantle offering wind protection.", armor = 3, magicBonus = 3, speedMod = 1.02),
            makeStarterItem("skill_tailor_legs", "traveler_trousers", "Cured Hide Leggings", EquipSlot.LEGS,
                ItemVisuals(ItemArchetype.LEATHER_GREAVES, MaterialId.LEATHER, VisualStyle.CLASSIC, TrimStyle.BRASS, "#2d5c3b"),
                26, "Supple hand-tailored leather leggings.", armor = 5),
        ),
        listOf(ItemQuantity("cured_hide", 5), ItemQuantity("oak_timber", 2), ItemQuantity("arcane_herb", 2)),
    ),
    SkillId.MERCANTILE to SkillStarterGrant(
        SkillId.MERCANTILE, 15.0, 75, "Merchant signet ring, copper cuff, cider & +75 Gold",
        listOf(
            makeStarterItem("skill_merc_ring", "copper_ring", "Merchant Guild Signet", EquipSlot.RING,
                ItemVisuals(ItemArchetype.SIGNET_RING, MaterialId.COPPER, VisualStyle.CLASSIC, TrimStyle.GOLD, "#b88b28"),
                34, "Licensed road-trader signet ring.", damage = 1, armor = 1, critBonus = 0.03, magicBonus = 2),
            makeStarterItem("skill_merc_bracelet", "copper_bracelet", "Guild Copper Cuff", EquipSlot.BRACELET,
                ItemVisuals(ItemArchetype.CUFF_BRACELET, MaterialId.COPPER, VisualStyle.CLASSIC, TrimStyle.GOLD, "#b88b28"),
                28, "Stamped caravan wrist cuff.", armor = 2, magicBonus = 2),
        ),
        listOf(ItemQuantity("spiced_cider", 2), ItemQuantity("hearth_bread", 2)),
    ),
    SkillId.TAMING to SkillStarterGrant(
        SkillId.TAMING, 15.0, 0, "Beastcaller cloak, amber charm, 5x beast treats & 2x snares",
        listOf(
            makeStarterItem("skill_tame_cloak", "traveler_cloak", "Beastcaller Mantle", EquipSlot.CLOAK,
                ItemVisuals(ItemArchetype.CLOAK, MaterialId.LEATHER, VisualStyle.CLASSIC, TrimStyle.BRASS, "#2d5c3b"),
                30, "Earth-scented woodland cloak that calms wary creatures.", armor = 3, magicBonus = 3),
            makeStarterItem("skill_tame_neck", "amber_pendant", "Sun-Amber Beast Charm", EquipSlot.NECKLACE,
                ItemVisuals(ItemArchetype.PENDANT, MaterialId.COPPER, VisualStyle.CLASSIC, TrimStyle.GOLD, "#b88b28"),
                34, "Warm resin pendant carried by Valenford tamers.", armor = 2, magicBonus = 4),
        ),
        listOf(ItemQuantity("taming_treat", 5), ItemQuantity("silken_snare", 2), ItemQuantity("wild_berries", 3)),
    ),
    SkillId.CARTOGRAPHY to SkillStarterGrant(
        SkillId.CARTOGRAPHY, 15.0, 0, "Pathfinder hood, traveler cloak, treasure map & trail provisions",
        listOf(
            makeStarterItem("skill_carto_head", "ranger_hood", "Surveyor Pathfinder Hood", EquipSlot.HEAD,
                ItemVisuals(ItemArchetype.HOOD, MaterialId.LEATHER, VisualStyle.CLASSIC, TrimStyle.BRASS, "#2d5c3b"),
                28, "Weathered surveyor hood shaded for long frontier marches.", armor = 4, speedMod = 1.02),
            makeStarterItem("skill_carto_cloak", "traveler_cloak", "Wayfarer Chart Cloak", EquipSlot.CLOAK,
                ItemVisuals(ItemArchetype.CLOAK, MaterialId.LEATHER, VisualStyle.CLASSIC, TrimStyle.GOLD, "#28456c"),
                32, "Pockets lined with brass compasses and waxed parchment.", armor = 3, magicBonus = 2, speedMod = 1.03),
        ),
        listOf(ItemQuantity("treasure_map", 1), ItemQuantity("trail_rations", 2), ItemQuantity("spring_waterskin", 2)),
    ),
    SkillId.FISHING to SkillStarterGrant(
        SkillId.FISHING, 15.0, 0, "Oak angler's rod, grub bait, cured hides & river trout",
        listOf(
            makeStarterItem("skill_fish_rod", "oak_fishing_rod", "Oak Angler's Rod", EquipSlot.OFFHAND,
                ItemVisuals(ItemArchetype.FISHING_ROD, MaterialId.OAK, VisualStyle.CLASSIC, TrimStyle.BRASS, "#28456c"),
                38, "Supple oak rod fitted with brass line rings.", damage = 2, armor = 1, critBonus = 0.04, magicBonus = 2, speedMod = 1.04),
            makeStarterItem("skill_fish_cloak", "traveler_cloak", "Shoreline Oilskin Mantle", EquipSlot.CLOAK,
                ItemVisuals(ItemArchetype.CLOAK, MaterialId.LEATHER, VisualStyle.CLASSIC, TrimStyle.AZURE, "#28456c"),
                30, "Waxed coastal mantle built for misty mornings by the water.", armor = 3, magicBonus = 2),
        ),
        listOf(ItemQuantity("bait_grub", 6), ItemQuantity("fish_trout", 2), ItemQuantity("spring_waterskin", 2)),
    ),
    SkillId.ARCHERY to SkillStarterGrant(
        SkillId.ARCHERY, 15.0, 0, "Oak Recurve Bow, copper arrows & ranger hood",
        listOf(
            makeStarterItem("skill_arch_bow", "oak_recurve_bow", "Oak Recurve Bow", EquipSlot.WEAPON,
                ItemVisuals(ItemArchetype.BOW, MaterialId.OAK, VisualStyle.CLASSIC, TrimStyle.BRASS, "#2d5c3b"),
                44, "Crisp laminated bow firing swift arrows at range.", damage = 13, critBonus = 0.08, speedMod = 1.06),
            makeStarterItem("skill_arch_hood", "ranger_hood", "Fletcher Hood", EquipSlot.HEAD,
                ItemVisuals(ItemArchetype.HOOD, MaterialId.LEATHER, VisualStyle.CLASSIC, TrimStyle.BRASS, "#2d5c3b"),
                26, "Trim leather hood keeping wind from the eye.", armor = 4, critBonus = 0.02),
        ),
        listOf(ItemQuantity("copper_arrow", 24), ItemQuantity("trail_rations", 2), ItemQuantity("bandage", 2)),
    ),
    SkillId.ALCHEMY to SkillStarterGrant(
        SkillId.ALCHEMY, 15.0, 0, "Moonleaf satchel, Windstrider & Fire-Ward draughts",
        listOf(
            makeStarterItem("skill_alch_chest", "scholar_tunic", "Apothecary Herbal Coat", EquipSlot.CHEST,
                ItemVisuals(ItemArchetype.TUNIC, MaterialId.LEATHER, VisualStyle.RUNED, TrimStyle.AZURE, "#2d5c3b"),
                34, "Pocketed leather coat lined for reagent phials.", armor = 5, magicBonus = 4),
        ),
        listOf(
            ItemQuantity("arcane_herb", 5), ItemQuantity("wild_berries", 4),
            ItemQuantity("elixir_stamina_surge", 2), ItemQuantity("elixir_fire_ward", 1),
            ItemQuantity("healing_potion", 2),
        ),
    ),
    SkillId.COOKING to SkillStarterGrant(
        SkillId.COOKING, 15.0, 0, "Herb-crusted venison, brook trout & feast ingredients",
        listOf(
            makeStarterItem("skill_cook_cloak", "traveler_cloak", "Hearthkeeper Mantle", EquipSlot.CLOAK,
                ItemVisuals(ItemArchetype.CLOAK, MaterialId.LEATHER, VisualStyle.CLASSIC, TrimStyle.BRASS, "#8f2929"),
                30, "Heavy wool-lined traveler cloak spiced with camp smoke.", armor = 3, magicBonus = 2),
        ),
        listOf(
            ItemQuantity("cooked_steak_herb", 2), ItemQuantity("roasted_venison", 2),
            ItemQuantity("fish_trout", 2), ItemQuantity("spring_waterskin", 2),
        ),
    ),
    SkillId.TINKERING to SkillStarterGrant(
        SkillId.TINKERING, 15.0, 0, "Lockpicks, whetstone repair kits & lantern oil",
        listOf(
            makeStarterItem("skill_tink_arms", "leather_bracers", "Artisan Tool Bracers", EquipSlot.ARMS,
                ItemVisuals(ItemArchetype.BRACERS, MaterialId.COPPER, VisualStyle.CLASSIC, TrimStyle.BRASS, "#b88b28"),
                28, "Reinforced wrist cuffs fitted with pick sleeves.", damage = 1, armor = 4),
        ),
        listOf(
            ItemQuantity("lockpick", 6), ItemQuantity("repair_kit", 2),
            ItemQuantity("lantern_oil", 2), ItemQuantity("copper_ingot", 2),
        ),
    ),
    SkillId.RUNECRAFT to SkillStarterGrant(
        SkillId.RUNECRAFT, 15.0, 0, "Carved runestones, warded bangle & arcane reagents",
        listOf(
            makeStarterItem("skill_rune_brac", "warded_bangle", "Runed Carver Bangle", EquipSlot.BRACELET,
                ItemVisuals(ItemArchetype.RUNED_BANGLE, MaterialId.YEW, VisualStyle.RUNED, TrimStyle.AZURE, "#28456c"),
                42, "Etched yew bangle resonating with spell-stone harmonics.", armor = 3, magicBonus = 6),
        ),
        listOf(ItemQuantity("blank_runestone", 2), ItemQuantity("fey_dust", 2), ItemQuantity("mana_potion", 2)),
    ),
    SkillId.ATHLETICS to SkillStarterGrant(
        SkillId.ATHLETICS, 15.0, 0, "Swift leather greaves, saddlebags & windstrider tonic",
        listOf(
            makeStarterItem("skill_ath_legs", "traveler_trousers", "Strider Hide Greaves", EquipSlot.LEGS,
                ItemVisuals(ItemArchetype.LEATHER_GREAVES, MaterialId.LEATHER, VisualStyle.CLASSIC, TrimStyle.BRASS, "#28456c"),
                34, "Nimble trail greaves tailored for tireless marches.", armor = 5, speedMod = 1.05),
        ),
        listOf(ItemQuantity("leather_saddlebag", 1), ItemQuantity("elixir_stamina_surge", 2), ItemQuantity("spring_waterskin", 2)),
    ),
    SkillId.SURVIVAL to SkillStarterGrant(
        SkillId.SURVIVAL, 15.0, 0, "Ranger hood, lantern oil, trail rations & berries",
        listOf(
            makeStarterItem("skill_surv_cloak", "traveler_cloak", "Storm-Waxed Ranger Cloak", EquipSlot.CLOAK,
                ItemVisuals(ItemArchetype.CLOAK, MaterialId.LEATHER, VisualStyle.CLASSIC, TrimStyle.BRASS, "#2d5c3b"),
                34, "Oiled weather-proof cloak turning rain and blizzard gale.", armor = 4, speedMod = 1.02),
        ),
        listOf(
            ItemQuantity("lantern_oil", 2), ItemQuantity("trail_rations", 3),
            ItemQuantity("wild_berries", 4), ItemQuantity("bandage", 3),
        ),
    ),
)

data class StarterLoadout(
    val skills: MutableMap<SkillId, Double>,
    val skillXp: MutableMap<SkillId, Double>,
    val gold: Int,
    val equipment: MutableMap<EquipSlot, GameItem>,
    val inventory: MutableList<GameItem>,
)

fun normalizeOriginToCurrent(origin: CharacterOrigin): CharacterOrigin = when (origin) {
    CharacterOrigin.SQUIRE -> CharacterOrigin.WARRIOR
    CharacterOrigin.APPRENTICE -> CharacterOrigin.CASTER
    CharacterOrigin.MINER -> CharacterOrigin.CRAFTER
    CharacterOrigin.PEDDLER -> CharacterOrigin.MERCHANT
    else -> origin
}

fun createStarterLoadout(appearance: CharacterAppearance): StarterLoadout {
    val skills = SkillId.entries.associateWith { 0.0 }.toMutableMap()
    val skillXp = SkillId.entries.associateWith { 0.0 }.toMutableMap()
    val resolvedOrigin = normalizeOriginToCurrent(appearance.origin)
    val equipment = mutableMapOf<EquipSlot, GameItem>()
    val packCounts = linkedMapOf<String, Int>()
    val extraUnstackableGear = mutableListOf<GameItem>()
    var gold = 65

    fun addPack(tid: String, qty: Int) {
        packCounts[tid] = (packCounts[tid] ?: 0) + qty
    }
    addPack("lockpick", 2)

    if (resolvedOrigin == CharacterOrigin.CUSTOM) {
        val picked = appearance.customSkills ?: (SkillId.SWORDSMANSHIP to SkillId.TAMING)
        val uniquePicks = listOf(picked.first, picked.second).distinct()
        for (sid in uniquePicks) {
            val grant = SKILL_STARTER_GRANTS.getValue(sid)
            skills[sid] = minOf(100.0, (skills[sid] ?: 0.0) + grant.bonus)
            if (grant.bonusGold > 0) gold += grant.bonusGold
            for (eq in grant.equipment) {
                val slot = eq.slot ?: continue
                if (!equipment.containsKey(slot)) {
                    equipment[slot] = eq.copy()
                } else {
                    extraUnstackableGear += eq.copy(id = "${eq.id}_pack")
                }
            }
            for (pItem in grant.pack) addPack(pItem.templateId, pItem.quantity)
        }
        if (!equipment.containsKey(EquipSlot.WEAPON)) {
            equipment[EquipSlot.WEAPON] = makeStarterItem(
                "custom_base_wep", "copper_shortsword", "Copper Shortsword", EquipSlot.WEAPON,
                ItemVisuals(ItemArchetype.SHORTSWORD, MaterialId.COPPER, VisualStyle.CLASSIC, TrimStyle.BRASS, "#28456c"),
                32, "Dependable travel blade.", damage = 12, critBonus = 0.05, speedMod = 1.08,
            )
        }
        if (!equipment.containsKey(EquipSlot.CHEST)) {
            equipment[EquipSlot.CHEST] = makeStarterItem(
                "custom_base_chest", "starter_tunic", "Cured Leather Jerkin", EquipSlot.CHEST,
                ItemVisuals(ItemArchetype.JERKIN, MaterialId.LEATHER, VisualStyle.CLASSIC, TrimStyle.NONE, "#28456c"),
                30, "Sturdy traveler attire.", armor = 6,
            )
        }
        if (!equipment.containsKey(EquipSlot.LEGS)) {
            equipment[EquipSlot.LEGS] = makeStarterItem(
                "custom_base_legs", "traveler_trousers", "Stitched Traveler Leggings", EquipSlot.LEGS,
                ItemVisuals(ItemArchetype.TROUSERS, MaterialId.LEATHER, VisualStyle.CLASSIC, TrimStyle.NONE, "#28456c"),
                26, "Dependable lower-body protection.", armor = 4, speedMod = 1.02,
            )
        }
        addPack("spring_waterskin", 2)
        addPack("trail_rations", 1)
        if (!packCounts.containsKey("healing_potion")) addPack("healing_potion", 1)
    } else {
        val def = ARCHETYPE_LOADOUTS[resolvedOrigin] ?: ARCHETYPE_LOADOUTS.getValue(CharacterOrigin.WARRIOR)
        gold = def.gold
        for ((sid, amt) in def.skillBonuses) {
            skills[sid] = minOf(100.0, (skills[sid] ?: 0.0) + amt)
        }
        for (pItem in def.starterPack) addPack(pItem.templateId, pItem.quantity)

        when (resolvedOrigin) {
            CharacterOrigin.WARRIOR -> {
                equipment[EquipSlot.WEAPON] = makeStarterItem(
                    "war_wep", "copper_broadsword", "Vanguard Broadsword", EquipSlot.WEAPON,
                    ItemVisuals(ItemArchetype.BROADSWORD, MaterialId.IRON, VisualStyle.CLASSIC, TrimStyle.BRASS, "#28456c"),
                    44, "Heavy iron arming sword carried by Valenford warriors.", damage = 15, critBonus = 0.06, speedMod = 1.04,
                )
                equipment[EquipSlot.OFFHAND] = makeStarterItem(
                    "war_off", "oak_buckler", "Oak Militia Buckler", EquipSlot.OFFHAND,
                    ItemVisuals(ItemArchetype.BUCKLER, MaterialId.OAK, VisualStyle.CLASSIC, TrimStyle.BRASS, "#28456c"),
                    26, "Light shield painted in Valenford colors.", armor = 6,
                )
                equipment[EquipSlot.HEAD] = makeStarterItem(
                    "war_head", "copper_helm", "Warden Iron Helm", EquipSlot.HEAD,
                    ItemVisuals(ItemArchetype.IRONHELM, MaterialId.COPPER, VisualStyle.CLASSIC, TrimStyle.BRASS, "#28456c"),
                    30, "Open-faced militia helm.", armor = 5,
                )
                equipment[EquipSlot.CHEST] = makeStarterItem(
                    "war_chest", "copper_hauberk", "Copper Chain Hauberk", EquipSlot.CHEST,
                    ItemVisuals(ItemArchetype.HAUBERK, MaterialId.COPPER, VisualStyle.CLASSIC, TrimStyle.BRASS, "#28456c"),
                    38, "Riveted chain mail tunic.", armor = 9,
                )
                equipment[EquipSlot.LEGS] = makeStarterItem(
                    "war_legs", "chain_leggings", "Copper Chain Leggings", EquipSlot.LEGS,
                    ItemVisuals(ItemArchetype.CHAIN_LEGGINGS, MaterialId.COPPER, VisualStyle.CLASSIC, TrimStyle.BRASS, "#28456c"),
                    30, "Linked copper leggings.", armor = 6,
                )
                equipment[EquipSlot.ARMS] = makeStarterItem(
                    "war_arms", "copper_bracers", "Copper Militia Bracers", EquipSlot.ARMS,
                    ItemVisuals(ItemArchetype.BRACERS, MaterialId.COPPER, VisualStyle.CLASSIC, TrimStyle.BRASS, "#28456c"),
                    24, "Sturdy copper forearm guards.", damage = 1, armor = 4,
                )
            }
            CharacterOrigin.CASTER -> {
                equipment[EquipSlot.WEAPON] = makeStarterItem(
                    "cast_wep", "oak_warstaff", "Oak Apprentice Staff", EquipSlot.WEAPON,
                    ItemVisuals(ItemArchetype.WARSTAFF, MaterialId.OAK, VisualStyle.RUNED, TrimStyle.AZURE, "#28456c"),
                    38, "Mainhand Arcane Focus (Staff). Perk: +24% Elemental & Shadow Power · +25 Max Mana.", damage = 11, critBonus = 0.05, magicBonus = 13, speedMod = 1.05,
                )
                extraUnstackableGear += makeStarterItem(
                    "cast_tome_pack", "apprentice_grimoire", "Novice Spell Grimoire", EquipSlot.WEAPON,
                    ItemVisuals(ItemArchetype.GRIMOIRE, MaterialId.OAK, VisualStyle.RUNED, TrimStyle.AZURE, "#28456c"),
                    36, "Mainhand Arcane Focus (Tome). Perk: +15% Spell Power · +25% Reagent Save · +15% Magery XP.", damage = 4, armor = 2, magicBonus = 10,
                )
                equipment[EquipSlot.HEAD] = makeStarterItem(
                    "cast_head", "scholar_hood", "Scholar Hood", EquipSlot.HEAD,
                    ItemVisuals(ItemArchetype.HOOD, MaterialId.LEATHER, VisualStyle.RUNED, TrimStyle.AZURE, "#28456c"),
                    26, "Lined hood favored by grove initiates.", armor = 3, magicBonus = 3,
                )
                equipment[EquipSlot.CHEST] = makeStarterItem(
                    "cast_chest", "scholar_tunic", "Runed Apprentice Robe", EquipSlot.CHEST,
                    ItemVisuals(ItemArchetype.TUNIC, MaterialId.LEATHER, VisualStyle.RUNED, TrimStyle.AZURE, "#28456c"),
                    34, "Supple stitched vestments woven for casting.", armor = 5, magicBonus = 4,
                )
                equipment[EquipSlot.LEGS] = makeStarterItem(
                    "cast_legs", "traveler_trousers", "Woven Scholar Trousers", EquipSlot.LEGS,
                    ItemVisuals(ItemArchetype.TROUSERS, MaterialId.LEATHER, VisualStyle.CLASSIC, TrimStyle.AZURE, "#28456c"),
                    26, "Light linen-trimmed travel trousers.", armor = 4, magicBonus = 2, speedMod = 1.02,
                )
                equipment[EquipSlot.NECKLACE] = makeStarterItem(
                    "cast_neck", "amber_pendant", "Apprentice Focus Pendant", EquipSlot.NECKLACE,
                    ItemVisuals(ItemArchetype.PENDANT, MaterialId.COPPER, VisualStyle.RUNED, TrimStyle.AZURE, "#28456c"),
                    30, "Warm focus pendant hung over robes.", armor = 2, magicBonus = 5,
                )
            }
            CharacterOrigin.CRAFTER -> {
                equipment[EquipSlot.WEAPON] = makeStarterItem(
                    "craft_wep", "iron_cleaver", "Iron Forging Axe", EquipSlot.WEAPON,
                    ItemVisuals(ItemArchetype.BATTLEAXE, MaterialId.IRON, VisualStyle.CLASSIC, TrimStyle.BRASS, "#8f2929"),
                    40, "Balanced iron axe suited for timber and combat.", damage = 14, critBonus = 0.05, speedMod = 0.96,
                )
                equipment[EquipSlot.HEAD] = makeStarterItem(
                    "craft_head", "miner_cap", "Iron-Brimmed Miner Cap", EquipSlot.HEAD,
                    ItemVisuals(ItemArchetype.IRONHELM, MaterialId.COPPER, VisualStyle.CLASSIC, TrimStyle.BRASS, "#8f2929"),
                    28, "Reinforced helm built to deflect falling stone.", armor = 5,
                )
                equipment[EquipSlot.CHEST] = makeStarterItem(
                    "craft_chest", "forge_jerkin", "Artisan Forge Apron", EquipSlot.CHEST,
                    ItemVisuals(ItemArchetype.JERKIN, MaterialId.LEATHER, VisualStyle.CLASSIC, TrimStyle.BRASS, "#8f2929"),
                    34, "Thick cured-hide smithing apron.", armor = 7,
                )
                equipment[EquipSlot.LEGS] = makeStarterItem(
                    "craft_legs", "traveler_trousers", "Reinforced Work Leggings", EquipSlot.LEGS,
                    ItemVisuals(ItemArchetype.LEATHER_GREAVES, MaterialId.LEATHER, VisualStyle.CLASSIC, TrimStyle.BRASS, "#2e2c36"),
                    28, "Heavy stitched leggings for mine and workshop.", armor = 5,
                )
                equipment[EquipSlot.ARMS] = makeStarterItem(
                    "craft_arms", "leather_bracers", "Heavy Artisan Bracers", EquipSlot.ARMS,
                    ItemVisuals(ItemArchetype.BRACERS, MaterialId.LEATHER, VisualStyle.CLASSIC, TrimStyle.BRASS, "#2e2c36"),
                    22, "Thick leather wrist guards for swinging heavy tools.", damage = 1, armor = 4,
                )
            }
            else -> {
                equipment[EquipSlot.WEAPON] = makeStarterItem(
                    "merc_wep", "copper_shortsword", "Guild Traveler Shortsword", EquipSlot.WEAPON,
                    ItemVisuals(ItemArchetype.SHORTSWORD, MaterialId.COPPER, VisualStyle.CLASSIC, TrimStyle.GOLD, "#2d5c3b"),
                    35, "Trim sidearm carried along trade roads.", damage = 12, critBonus = 0.06, speedMod = 1.1,
                )
                equipment[EquipSlot.CHEST] = makeStarterItem(
                    "merc_chest", "starter_tunic", "Emerald Guild Tunic", EquipSlot.CHEST,
                    ItemVisuals(ItemArchetype.JERKIN, MaterialId.LEATHER, VisualStyle.CLASSIC, TrimStyle.GOLD, "#2d5c3b"),
                    34, "Fine cured-leather merchant coat.", armor = 6,
                )
                equipment[EquipSlot.LEGS] = makeStarterItem(
                    "merc_legs", "traveler_trousers", "Traveler Riding Trousers", EquipSlot.LEGS,
                    ItemVisuals(ItemArchetype.TROUSERS, MaterialId.LEATHER, VisualStyle.CLASSIC, TrimStyle.NONE, "#2d5c3b"),
                    28, "Supple trousers tailored for long caravan roads.", armor = 4, speedMod = 1.03,
                )
                equipment[EquipSlot.CLOAK] = makeStarterItem(
                    "merc_cloak", "traveler_cloak", "Merchant Mantle", EquipSlot.CLOAK,
                    ItemVisuals(ItemArchetype.CLOAK, MaterialId.LEATHER, VisualStyle.CLASSIC, TrimStyle.GOLD, "#8f2929"),
                    32, "Fine woven traveling cloak.", armor = 4, magicBonus = 4,
                )
                equipment[EquipSlot.RING] = makeStarterItem(
                    "merc_ring", "copper_ring", "Merchant Guild Signet", EquipSlot.RING,
                    ItemVisuals(ItemArchetype.SIGNET_RING, MaterialId.COPPER, VisualStyle.CLASSIC, TrimStyle.GOLD, "#b88b28"),
                    34, "Stamped copper signet worn by licensed road traders.", damage = 1, armor = 1, critBonus = 0.03, magicBonus = 2,
                )
                equipment[EquipSlot.BRACELET] = makeStarterItem(
                    "merc_bracelet", "copper_bracelet", "Guild Copper Cuff", EquipSlot.BRACELET,
                    ItemVisuals(ItemArchetype.CUFF_BRACELET, MaterialId.COPPER, VisualStyle.CLASSIC, TrimStyle.GOLD, "#b88b28"),
                    26, "Gilded merchant wrist cuff.", armor = 2, magicBonus = 2,
                )
            }
        }
    }

    val inventory = mutableListOf<GameItem>()
    for ((tid, qty) in packCounts) inventory += createItemFromTemplate(tid, qty)
    inventory += extraUnstackableGear

    return StarterLoadout(skills, skillXp, gold, equipment, inventory)
}

fun createStarterEquipment(appearance: CharacterAppearance): MutableMap<EquipSlot, GameItem> =
    createStarterLoadout(appearance).equipment

fun normalizeEquipSlot(rawSlot: String?): EquipSlot? = when (rawSlot) {
    null -> null
    "helm" -> EquipSlot.HEAD
    "shield" -> EquipSlot.OFFHAND
    else -> EquipSlot.fromWire(rawSlot)
}

fun normalizePlayerEquipment(player: PlayerState) {
    val entries = player.equipment.entries.toList()
    val normalized = mutableMapOf<EquipSlot, GameItem>()
    val displacedFocuses = mutableListOf<GameItem>()
    for ((k, item) in entries) {
        val isFocus = isArcaneFocusItem(item)
        val mapped = if (isFocus) EquipSlot.WEAPON else (item.slot ?: k)
        val fixed = item.copy(slot = mapped)
        if (isFocus && normalized.containsKey(EquipSlot.WEAPON)) {
            displacedFocuses += fixed
        } else {
            normalized[mapped] = fixed
        }
    }
    player.equipment.clear()
    player.equipment.putAll(normalized)
    // Also normalize any legacy offhand Grimoires sitting in inventory/altOffhand
    for (i in player.inventory.indices) {
        val it = player.inventory[i]
        if (isArcaneFocusItem(it) && it.slot != EquipSlot.WEAPON) {
            player.inventory[i] = it.copy(slot = EquipSlot.WEAPON)
        }
    }
    player.altOffhand?.let { off ->
        if (isArcaneFocusItem(off)) {
            val fixed = off.copy(slot = EquipSlot.WEAPON)
            player.altOffhand = null
            if (player.altWeapon == null) player.altWeapon = fixed else displacedFocuses += fixed
        }
    }
    if (displacedFocuses.isNotEmpty()) {
        player.inventory.addAll(displacedFocuses)
    }
    ensureQuickSpellSlotsValid(player)
}

data class MarketEventTemplate(
    val id: String,
    val title: String,
    val description: String,
    val modifiers: Map<String, Double>,
)

val MARKET_EVENTS: List<MarketEventTemplate> = listOf(
    MarketEventTemplate(
        "border_skirmish", "Border Garrison Alert",
        "Militia patrols are buying blades and plate armor at +30% premium.",
        mapOf("weapon" to 0.3, "armor" to 0.25, "iron_ingot" to 0.2, "steel_ingot" to 0.25),
    ),
    MarketEventTemplate(
        "caravan_arrival", "Southern Caravan Arrived",
        "Surplus timber and hides lower raw wood & leather prices by 20%.",
        mapOf("oak_timber" to -0.2, "cured_hide" to -0.2, "copper_ingot" to -0.15),
    ),
    MarketEventTemplate(
        "guild_smelt", "Guild Smelting Rush",
        "Artisans bid heavily for raw ores and coal (+25%).",
        mapOf("copper_ore" to 0.25, "iron_ore" to 0.25, "mithril_ore" to 0.3, "coal" to 0.3),
    ),
    MarketEventTemplate(
        "alchemist_boom", "Plague Scare Rumors",
        "Tonics, bandages, and Moonleaf Herbs fetch +30% in the square.",
        mapOf("healing_potion" to 0.3, "mana_potion" to 0.25, "bandage" to 0.3, "arcane_herb" to 0.25),
    ),
)

val MERCHANT_CATALOGS: Map<MarketKind, List<String>> = mapOf(
    MarketKind.SMITH_SUPPLY to listOf(
        "pickaxe_copper", "hatchet_copper", "sickle_copper",
        "pickaxe_iron", "hatchet_iron",
        "copper_ore", "iron_ore", "coal", "copper_ingot", "iron_ingot", "oak_timber", "cured_hide",
        "iron_spear", "iron_warhammer", "oak_crossbow",
        "hearth_bread", "spring_waterskin", "taming_treat", "oak_wand",
        "oak_fishing_rod", "copper_fishing_rod", "steel_fishing_rod",
        "angler_straw_hat", "angler_bobber_charm",
        "bait_grub", "lure_cricket_paste", "lure_copper", "lure_magnet_hook", "lure_cinder_spoon",
        "copper_arrow", "arrow_fire", "arrow_frost", "oil_fire",
        "lockpick", "repair_kit", "campfire_kit", "waystone_charge",
        "valenford_hearth_pie", "ironcrag_miner_stout", "caldera_cinder_chili",
    ),
    MarketKind.ARMORY to listOf(
        HOMESTEAD_DEED_TEMPLATE_ID,
        "iron_spear", "steel_spear", "iron_warhammer", "steel_warhammer", "oak_crossbow", "yew_crossbow",
        "ranger_hood", "traveler_trousers", "iron_greaves", "leather_bracers", "iron_gauntlets", "parry_dirk",
        "oak_wand", "copper_scepter", "yew_warstaff",
        "yew_fishing_rod", "angler_oilskin_hat", "angler_tidecaller_bicorne",
        "angler_marsh_waders", "angler_river_boots", "angler_stormtide_waders",
        "iron_ingot", "steel_ingot", "cured_hide", "yew_timber", "bandage", "trail_rations",
        "spring_waterskin", "taming_treat", "silken_snare", "ember_lure",
        "bait_grub", "lure_copper", "lure_sardine_plug", "lure_magnet_hook", "lure_mithril",
        "copper_arrow", "iron_arrow", "arrow_fire", "arrow_frost", "arrow_venom", "arrow_silver",
        "oil_fire", "oil_frost", "oil_venom", "oil_silver",
        "lockpick", "repair_kit", "leather_saddlebag",
        "campfire_kit", "waystone_charge", "valenford_hearth_pie", "elderwood_venison_stew", "sunlit_saffron_bisque",
    ),
    MarketKind.ALCHEMIST to listOf(
        "oak_wand", "yew_wand", "mithril_wand",
        "crystal_orb_focus", "mithril_orb_focus", "obsidian_orb_focus",
        "copper_scepter", "mithril_scepter",
        "apprentice_grimoire", "yew_grimoire", "obsidian_grimoire",
        "yew_warstaff", "obsidian_warstaff",
        "copper_ring", "silver_bracelet", "amber_pendant",
        "mithril_fishing_rod", "astral_fishing_rod",
        "angler_seaglass_pendant", "angler_kraken_talisman", "angler_abyssal_crown", "angler_astral_locket",
        "healing_potion", "mana_potion", "bandage", "arcane_herb", "fey_dust", "spider_venom",
        "ectoplasm", "wyvern_scale", "obsidian_shard", "spiced_cider", "trail_rations", "wild_berries",
        "taming_treat", "rune_tether", "ember_lure", "soul_seal",
        "lure_fey", "lure_siren_chum", "lure_astral_star", "treasure_map",
        "elixir_fire_ward", "elixir_frost_skin", "elixir_stamina_surge", "elixir_venom_edge",
        "oil_fire", "oil_frost", "oil_venom", "oil_silver", "arrow_silver",
        "lantern_oil", "blank_runestone", "waystone_charge", "campfire_kit", "ruins_astral_nectar",
        "sickle_copper", "sickle_iron", "brew_verdant_harvester",
        "guild_survey_chart", "riddle_treasure_scroll",
    ),
    MarketKind.TAVERN_PROVISIONS to listOf(
        "hearth_bread", "trail_rations", "roasted_venison", "wild_berries",
        "spring_waterskin", "spiced_cider", "valenford_hearth_pie",
        "elderwood_venison_stew", "ironcrag_miner_stout", "sunlit_saffron_bisque",
        "campfire_kit", "lantern_oil", "taming_treat", "bandage",
    ),
    MarketKind.TANNERY_GOODS to listOf(
        "cured_hide", "oak_timber", "yew_timber", "oak_crossbow", "ranger_hood", "traveler_trousers",
        "leather_bracers", "leather_saddlebag", "angler_river_boots", "angler_marsh_waders",
        "silken_snare", "taming_treat", "repair_kit", "lockpick", "copper_arrow", "iron_arrow",
        "arrow_fire", "arrow_venom", "guild_survey_chart",
    ),
    MarketKind.ANGLER_TACKLE to listOf(
        "oak_fishing_rod", "copper_fishing_rod", "yew_fishing_rod", "steel_fishing_rod",
        "bait_grub", "lure_cricket_paste", "lure_copper", "lure_sardine_plug",
        "lure_magnet_hook", "lure_fey", "lure_cinder_spoon", "lure_mithril",
        "angler_straw_hat", "angler_oilskin_hat", "angler_bobber_charm", "angler_seaglass_pendant",
        "spring_waterskin", "spiced_cider", "treasure_map", "guild_survey_chart", "riddle_treasure_scroll",
    ),
    MarketKind.CARAVAN_EXCHANGE to listOf(
        "gem_garnet", "gem_jade", "gem_sapphire", "gem_ruby", "gem_sunstone",
        "lining_shadowweave", "lining_stormpelt", "lining_runesilk",
        "artificer_ward_core", "construct_automaton_core",
        "blank_runestone", "oil_fire", "oil_frost", "oil_venom", "oil_silver",
        "arrow_silver", "elixir_berserk", "repair_kit", "lockpick",
        "waystone_charge", "bandage", "trail_rations", "spring_waterskin",
        "guild_survey_chart", "riddle_treasure_scroll",
    ),
    MarketKind.FESTIVAL_STALL to listOf(
        "fest_blossom_tart", "fest_sunfire_skewer", "fest_harvest_cider", "fest_frosthearth_pudding",
        "fest_blossom_garland", "fest_sunfire_crest", "fest_harvest_bangle", "fest_frost_amulet",
        "spiced_cider", "valenford_hearth_pie", "taming_treat", "lantern_oil",
        "treasure_map", "guild_survey_chart",
    ),
    MarketKind.BLACK_MARKET_FENCE to listOf(
        SMOKE_PELLET_TEMPLATE_ID,
        FORGED_WRIT_TEMPLATE_ID,
        "lockpick",
        CUTPURSE_GLOVES_TEMPLATE_ID,
        SHADOW_HOOD_TEMPLATE_ID,
        SHADOW_CLOAK_TEMPLATE_ID,
        "parry_dirk",
        "oil_venom",
        "arrow_venom",
        "elixir_stamina_surge",
        "elixir_treasure_luck",
        "lining_shadowweave",
        "riddle_treasure_scroll",
    ),
)

data class CarriedArrowInfo(
    val templateId: String?,
    val name: String,
    val bonusDmg: Int,
    val critBonus: Double,
    val quantity: Int,
)

fun getBestCarriedArrows(inventory: List<GameItem>): CarriedArrowInfo {
    data class Tier(val id: String, val name: String, val dmg: Int, val crit: Double)
    val tiers = listOf(
        Tier("mithril_arrow", "Mithril Broadhead", 14, 0.05),
        Tier("iron_arrow", "Bodkin Iron Arrow", 8, 0.02),
        Tier("copper_arrow", "Copper Arrow", 4, 0.0),
    )
    for (t in tiers) {
        val qty = inventory.filter { it.templateId == t.id && it.quantity > 0 }.sumOf { it.quantity }
        if (qty > 0) return CarriedArrowInfo(t.id, t.name, t.dmg, t.crit, qty)
    }
    return CarriedArrowInfo(null, "Light Training Arrow", 0, 0.0, 999)
}
