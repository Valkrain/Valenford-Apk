package com.example.game.data

import com.example.game.model.*
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.random.Random

// ============================================================
// EXPANDED FISHING CATALOG — 30 SPECIES, 6 RODS, 10 LURES,
// 11 WEARABLE ANGLER ITEMS, TRASH, SUNKEN CHESTS & CURSED CATCHES
// ============================================================

data class FishSpeciesSpec(
    val templateId: String,
    val name: String,
    val tier: Int, // 1..5
    val minFishingLevel: Int,
    val family: FishFamily,
    val minWeightLb: Double,
    val maxWeightLb: Double,
    val preferredBiomes: Set<BiomeId>,
    val preferredPhases: Set<DayPhase> = emptySet(), // empty = any time
    val regions: String,
    val activeWindowLabel: String,
    val recommendedLure: String,
    val loreNote: String,
)

val EXPANDED_FISH_SPECIES: List<FishSpeciesSpec> = listOf(
    // --- TIER I: COMMON (Lv 0 - 18) ---
    FishSpeciesSpec(
        "fish_minnow", "Silverwind Minnow", 1, 0, FishFamily.STREAM, 0.2, 0.9,
        setOf(BiomeId.VALENFORD, BiomeId.WOODS), emptySet(),
        "Valenford & Woods Brooks", "All Hours", "Grub & Berry Bait",
        "Darting silver fry that school near stone footbridges and mill wheels.",
    ),
    FishSpeciesSpec(
        "fish_trout", "Brook Trout", 1, 0, FishFamily.STREAM, 0.8, 3.6,
        setOf(BiomeId.VALENFORD, BiomeId.WOODS), setOf(DayPhase.DAWN, DayPhase.DAY),
        "Valenford & Whispering Woods", "Dawn & Day", "Grub & Berry Bait",
        "Speckled freshwater trout prized in tavern skillets across the valley.",
    ),
    FishSpeciesSpec(
        "fish_sunfish", "Spotted Sunfish", 1, 0, FishFamily.MARSH_LAKE, 0.5, 2.4,
        setOf(BiomeId.VALENFORD, BiomeId.COAST), setOf(DayPhase.DAY),
        "Valenford Ponds & Coast", "Daylight", "Marsh Cricket Paste",
        "Bright amber-gold panfish that bask near warm reeds and shallow coves.",
    ),
    FishSpeciesSpec(
        "fish_perch", "Pebble Perch", 1, 5, FishFamily.STREAM, 0.7, 2.9,
        setOf(BiomeId.VALENFORD, BiomeId.IRONCRAG), emptySet(),
        "Valenford & Ironcrag Streams", "All Hours", "Grub & Berry Bait",
        "Striped bottom-grazer that hugs gravelly riffles and mossy boulders.",
    ),
    FishSpeciesSpec(
        "fish_dace", "Reed Dace", 1, 10, FishFamily.MARSH_LAKE, 0.6, 2.6,
        setOf(BiomeId.WOODS, BiomeId.VALENFORD), setOf(DayPhase.DAWN, DayPhase.DUSK),
        "Whispering Woods & Valenford", "Dawn & Dusk", "Marsh Cricket Paste",
        "Nimble olive-backed swimmer leaping for midges over still woodland pools.",
    ),
    FishSpeciesSpec(
        "fish_catfish", "Mudshell Catfish", 1, 14, FishFamily.MARSH_LAKE, 2.2, 8.8,
        setOf(BiomeId.WOODS, BiomeId.RUINS, BiomeId.VALENFORD), setOf(DayPhase.DUSK, DayPhase.NIGHT),
        "Deep Banks & Ruins Moat", "Dusk & Night", "Marsh Cricket Paste",
        "Whiskered bottom-feeder with tough bronze plates along its gill crests.",
    ),

    // --- TIER II: WILD (Lv 20 - 38) ---
    FishSpeciesSpec(
        "fish_pike", "River Pike", 2, 20, FishFamily.STREAM, 2.8, 12.2,
        setOf(BiomeId.WOODS, BiomeId.IRONCRAG), setOf(DayPhase.DAWN, DayPhase.DAY),
        "Whispering Woods & Ironcrag", "Dawn & Day", "Copper Spinner Lure",
        "Ambush predator with needle teeth that strikes flashing copper spoons.",
    ),
    FishSpeciesSpec(
        "fish_snapper", "Coastal Snapper", 2, 20, FishFamily.COAST_REEF, 2.2, 10.4,
        setOf(BiomeId.COAST), emptySet(),
        "Sunlit Coast", "All Hours", "Salted Sardine Plug",
        "Crimson-finned harbor snapper prized by Sunlit Coast mariners.",
    ),
    FishSpeciesSpec(
        "fish_carp", "Amber Carp", 2, 24, FishFamily.MARSH_LAKE, 3.0, 14.0,
        setOf(BiomeId.VALENFORD, BiomeId.WOODS), setOf(DayPhase.DAY, DayPhase.DUSK),
        "Valenford & Whispering Woods", "Day & Dusk", "Marsh Cricket Paste",
        "Broad golden-scaled carp said to bring fortune to patient anglers.",
    ),
    FishSpeciesSpec(
        "fish_walleye", "Copperhead Walleye", 2, 28, FishFamily.THERMAL_HIGHLAND, 2.5, 11.2,
        setOf(BiomeId.IRONCRAG, BiomeId.CALDERA), setOf(DayPhase.DUSK, DayPhase.NIGHT),
        "Ironcrag & Caldera Springs", "Dusk & Night", "Copper Spinner Lure",
        "Reflective-eyed highland predator thriving in mineral-rich runoff.",
    ),
    FishSpeciesSpec(
        "fish_mackerel", "Tidal Mackerel", 2, 32, FishFamily.COAST_REEF, 1.8, 7.6,
        setOf(BiomeId.COAST), setOf(DayPhase.DAWN, DayPhase.DAY),
        "Sunlit Coast Shoals", "Dawn & Day", "Salted Sardine Plug",
        "Steel-blue pelagic runner chasing silver shoals along the outer breakers.",
    ),
    FishSpeciesSpec(
        "fish_lamprey", "Bog Lamprey", 2, 36, FishFamily.MARSH_LAKE, 2.4, 9.5,
        setOf(BiomeId.WOODS, BiomeId.RUINS), setOf(DayPhase.NIGHT),
        "Whispering Woods & Ruins", "Night", "Marsh Cricket Paste",
        "Slick twilight eel clinging to sunken roots and crumbling bridge piers.",
    ),

    // --- TIER III: RARE (Lv 40 - 58) ---
    FishSpeciesSpec(
        "fish_moonbass", "Moonscale Bass", 3, 40, FishFamily.MYSTIC_ABYSSAL, 4.5, 17.5,
        setOf(BiomeId.WOODS, BiomeId.COAST, BiomeId.RUINS), setOf(DayPhase.DUSK, DayPhase.NIGHT),
        "Woods, Coast & Ruins", "Dusk & Night", "Luminous Fey-Fly",
        "Pale silver bass whose scales drink moonlight and distill into mana tonics.",
    ),
    FishSpeciesSpec(
        "fish_reefeel", "Crimson Reef-Eel", 3, 42, FishFamily.COAST_REEF, 4.0, 19.0,
        setOf(BiomeId.COAST), emptySet(),
        "Sunlit Coast Reefs", "All Hours", "Salted Sardine Plug",
        "Coiling scarlet reef-hunter lurking beside coral arches and wrecked hulls.",
    ),
    FishSpeciesSpec(
        "fish_cinderloach", "Cinder-Fin Loach", 3, 44, FishFamily.THERMAL_HIGHLAND, 3.4, 15.2,
        setOf(BiomeId.IRONCRAG, BiomeId.CALDERA), emptySet(),
        "Ironcrag & Ashen Caldera", "All Hours", "Cinder-Ash Spoon",
        "Ember-veined loach that basks in steaming volcanic fissures.",
    ),
    FishSpeciesSpec(
        "fish_salmon", "Silver-Gilled Salmon", 3, 48, FishFamily.STREAM, 6.2, 24.5,
        setOf(BiomeId.VALENFORD, BiomeId.WOODS, BiomeId.IRONCRAG), setOf(DayPhase.DAWN, DayPhase.DAY),
        "Valenford, Woods & Ironcrag", "Dawn & Day", "Copper Spinner Lure",
        "Powerfully muscled migrant leaping waterfalls toward highland headwaters.",
    ),
    FishSpeciesSpec(
        "fish_barracuda", "Kelp-Back Barracuda", 3, 52, FishFamily.COAST_REEF, 7.5, 28.0,
        setOf(BiomeId.COAST), setOf(DayPhase.DAY, DayPhase.DUSK),
        "Sunlit Coast", "Day & Dusk", "Salted Sardine Plug",
        "Razor-jawed coastal torpedo that snaps carelessly knotted lines.",
    ),
    FishSpeciesSpec(
        "fish_grayling", "Whisperfin Grayling", 3, 56, FishFamily.MYSTIC_ABYSSAL, 3.8, 14.8,
        setOf(BiomeId.WOODS, BiomeId.RUINS), setOf(DayPhase.DAWN, DayPhase.DUSK),
        "Whispering Woods & Ruins", "Dawn & Dusk", "Luminous Fey-Fly",
        "Sail-finned fey fish whose translucent dorsal shimmers with violet pollen.",
    ),

    // --- TIER IV: MYTHIC (Lv 60 - 78) ---
    FishSpeciesSpec(
        "fish_sturgeon", "Gilded Leviathan Sturgeon", 4, 60, FishFamily.STREAM, 18.0, 62.0,
        setOf(BiomeId.VALENFORD, BiomeId.COAST, BiomeId.IRONCRAG), emptySet(),
        "Deep Rivers & Sunlit Coast", "All Hours", "Mithril Deep-Jig",
        "Ancient scute-armored monarch bearing gold-rimmed scales from a century of currents.",
    ),
    FishSpeciesSpec(
        "fish_astralkoi", "Astral Koi", 4, 64, FishFamily.MYSTIC_ABYSSAL, 9.5, 34.0,
        setOf(BiomeId.WOODS, BiomeId.RUINS, BiomeId.VALENFORD), setOf(DayPhase.NIGHT, DayPhase.DAWN),
        "Sacred Springs & Ruins", "Night & Dawn", "Luminous Fey-Fly",
        "Star-flecked spirit carp trailing ribbons of cobalt aether through still pools.",
    ),
    FishSpeciesSpec(
        "fish_abyssray", "Obsidian Abyss-Ray", 4, 68, FishFamily.MYSTIC_ABYSSAL, 20.0, 68.0,
        setOf(BiomeId.COAST, BiomeId.RUINS), setOf(DayPhase.DUSK, DayPhase.NIGHT),
        "Deep Coast & Haunted Ruins", "Dusk & Night", "Mithril Deep-Jig",
        "Gliding ink-black mantle ray with bioluminescent runic veins along its wings.",
    ),
    FishSpeciesSpec(
        "fish_sailfish", "Suncrest Sailfish", 4, 70, FishFamily.COAST_REEF, 24.0, 78.0,
        setOf(BiomeId.COAST), setOf(DayPhase.DAY),
        "Sunlit Coast Open Waters", "Daylight", "Salted Sardine Plug",
        "Blazing sapphire billfish with a sun-gold crest that slices across open swells.",
    ),
    FishSpeciesSpec(
        "fish_coelacanth", "Magma-Scale Coelacanth", 4, 74, FishFamily.THERMAL_HIGHLAND, 22.0, 72.0,
        setOf(BiomeId.CALDERA, BiomeId.IRONCRAG), emptySet(),
        "Ashen Caldera & Ironcrag", "All Hours", "Cinder-Ash Spoon",
        "Living fossil armored in basalt-crusted lobes that glows faintly like cooled slag.",
    ),
    FishSpeciesSpec(
        "fish_lanternfish", "Phantom Lanternfish", 4, 76, FishFamily.MYSTIC_ABYSSAL, 8.0, 26.0,
        setOf(BiomeId.RUINS, BiomeId.COAST), setOf(DayPhase.NIGHT),
        "Haunted Ruins & Deep Coast", "Night", "Cursed Siren Chum",
        "Spectral trench-dweller dangling a pale turquoise lure before its glassy jaws.",
    ),

    // --- TIER V: APEX (Lv 80 - 98) ---
    FishSpeciesSpec(
        "fish_void_arowana", "Sovereign Void-Arowana", 5, 80, FishFamily.MYSTIC_ABYSSAL, 28.0, 86.0,
        setOf(BiomeId.RUINS, BiomeId.WOODS), setOf(DayPhase.NIGHT, DayPhase.DUSK),
        "Haunted Ruins & Woods", "Dusk & Night", "Astral Starlight Lure",
        "Ribbon-bodied sovereign of dark waters trailing indigo starlight from its barbels.",
    ),
    FishSpeciesSpec(
        "fish_kraken_spawn", "Tempest Kraken-Spawn", 5, 84, FishFamily.COAST_REEF, 36.0, 118.0,
        setOf(BiomeId.COAST), emptySet(),
        "Sunlit Coast Depths", "Storms & All Hours", "Cursed Siren Chum",
        "Storm-born cephalopod hatchling whose thrashing tentacles churn whitecaps.",
    ),
    FishSpeciesSpec(
        "fish_star_oarfish", "Starforged Oarfish", 5, 86, FishFamily.MYSTIC_ABYSSAL, 42.0, 140.0,
        setOf(BiomeId.COAST, BiomeId.RUINS), setOf(DayPhase.DAWN, DayPhase.NIGHT),
        "Sunlit Coast & Ruins", "Dawn & Night", "Astral Starlight Lure",
        "Mythic silver-ribbon serpent crowned in crimson plumes and mithril gleams.",
    ),
    FishSpeciesSpec(
        "fish_caldera_wyrmeel", "Elder Caldera Wyrm-Eel", 5, 90, FishFamily.THERMAL_HIGHLAND, 34.0, 106.0,
        setOf(BiomeId.CALDERA), emptySet(),
        "Ashen Caldera Thermal Pools", "All Hours", "Cinder-Ash Spoon",
        "Draconic magma-pool sovereign shedding sparks as it breaches scalding springs.",
    ),
    FishSpeciesSpec(
        "fish_tide_emperor", "Crowned Tide-Emperor", 5, 93, FishFamily.COAST_REEF, 48.0, 152.0,
        setOf(BiomeId.COAST, BiomeId.VALENFORD), setOf(DayPhase.DAY, DayPhase.DAWN),
        "Sunlit Coast & Deep Estuaries", "Dawn & Day", "Mithril Deep-Jig",
        "Gilded royal sea-monarch with a coral-crested crown revered by harbor guilds.",
    ),
    FishSpeciesSpec(
        "fish_celestial_leviathan", "Celestial Leviathan", 5, 96, FishFamily.MYSTIC_ABYSSAL, 65.0, 210.0,
        setOf(BiomeId.RUINS, BiomeId.COAST, BiomeId.CALDERA), setOf(DayPhase.NIGHT),
        "Abyssal Depths (All Frontier)", "Night", "Astral Starlight Lure",
        "Pinnacle astral sovereign of Valenford’s waters; legends say its scales mirror the firmament.",
    ),
)

// ============================================================
// LEVEL-GATED FISHING RODS (6 TIERS)
// ============================================================

data class FishingRodSpec(
    val templateId: String,
    val name: String,
    val tier: Int, // 1..6
    val minFishingLevel: Int,
    val speedBonus: Double,
    val tierLuckBonus: Double,
    val trashReduction: Double,
    val treasureBonus: Double,
    val trophyWeightBonus: Double,
    val cursedWard: Boolean = false,
    val apexBonus: Double = 0.0,
    val perkSummary: String,
)

val FISHING_ROD_SPECS: List<FishingRodSpec> = listOf(
    FishingRodSpec("oak_fishing_rod", "Oak Angler's Rod", 1, 0, 0.08, 0.06, 0.05, 0.02, 0.04, false, 0.0, "+8% Bite Speed, +6% Luck"),
    FishingRodSpec("copper_fishing_rod", "Copper-Reel River Rod", 2, 15, 0.14, 0.12, 0.14, 0.04, 0.08, false, 0.0, "+14% Bite Speed, -14% Trash"),
    FishingRodSpec("yew_fishing_rod", "Yew Tidecaster Rod", 3, 30, 0.20, 0.18, 0.22, 0.07, 0.14, false, 0.0, "+20% Bite Speed, +14% Trophy Weight"),
    FishingRodSpec("steel_fishing_rod", "Steel-Spine Deep Rod", 4, 45, 0.25, 0.24, 0.30, 0.12, 0.20, false, 0.04, "+12% Sunken Treasure, Heavy Pull"),
    FishingRodSpec("mithril_fishing_rod", "Mithril Runecaster Rod", 5, 65, 0.31, 0.32, 0.40, 0.16, 0.28, true, 0.10, "Cursed-Hex Ward, +32% Luck, Mystic Pull"),
    FishingRodSpec("astral_fishing_rod", "Astral Sovereign Rod", 6, 85, 0.38, 0.42, 0.55, 0.22, 0.38, true, 0.20, "Cursed-Hex Ward, +20% Apex Odds, Peak Speed"),
)

// ============================================================
// LEVEL-GATED WEARABLE ANGLER GEAR (HATS, WADERS, CHARMS)
// ============================================================

data class AnglerAccessorySpec(
    val templateId: String,
    val name: String,
    val slot: EquipSlot,
    val minFishingLevel: Int,
    val speedBonus: Double = 0.0,
    val tierLuckBonus: Double = 0.0,
    val trashReduction: Double = 0.0,
    val treasureBonus: Double = 0.0,
    val trophyWeightBonus: Double = 0.0,
    val cursedBonus: Double = 0.0,
    val familyBonus: FishFamily? = null,
    val weatherBoost: Boolean = false,
    val nightBoost: Boolean = false,
    val perkSummary: String,
)

val ANGLER_ACCESSORY_SPECS: List<AnglerAccessorySpec> = listOf(
    // Head (Angler Hats)
    AnglerAccessorySpec("angler_straw_hat", "Woven Straw Angler Hat", EquipSlot.HEAD, 5, speedBonus = 0.06, tierLuckBonus = 0.05, trashReduction = 0.08, perkSummary = "+6% Bite Speed, -8% Trash"),
    AnglerAccessorySpec("angler_oilskin_hat", "Waxed Oilskin Sou'wester", EquipSlot.HEAD, 25, speedBonus = 0.08, tierLuckBonus = 0.10, treasureBonus = 0.05, weatherBoost = true, perkSummary = "Rain/Storm Mastery, +10% Luck"),
    AnglerAccessorySpec("angler_tidecaller_bicorne", "Tidecaller Bicorne", EquipSlot.HEAD, 50, tierLuckBonus = 0.15, treasureBonus = 0.12, familyBonus = FishFamily.COAST_REEF, perkSummary = "+12% Sunken Treasure, Coastal Boost"),
    AnglerAccessorySpec("angler_abyssal_crown", "Abyssal Lantern Crown", EquipSlot.HEAD, 75, tierLuckBonus = 0.22, trophyWeightBonus = 0.16, familyBonus = FishFamily.MYSTIC_ABYSSAL, nightBoost = true, perkSummary = "Night/Mystic Mastery, +22% Luck"),
    // Legs (Wader Boots)
    AnglerAccessorySpec("angler_marsh_waders", "Leather Marsh Waders", EquipSlot.LEGS, 10, speedBonus = 0.06, trashReduction = 0.18, familyBonus = FishFamily.MARSH_LAKE, perkSummary = "-18% Trash, Marsh/Lake Boost"),
    AnglerAccessorySpec("angler_river_boots", "Iron-Studded River Boots", EquipSlot.LEGS, 35, speedBonus = 0.08, trashReduction = 0.24, trophyWeightBonus = 0.16, familyBonus = FishFamily.STREAM, perkSummary = "+16% Trophy Weight, -24% Trash"),
    AnglerAccessorySpec("angler_stormtide_waders", "Stormtide Scale Waders", EquipSlot.LEGS, 65, speedBonus = 0.12, tierLuckBonus = 0.16, trashReduction = 0.32, weatherBoost = true, perkSummary = "Storm Surge, +16% Luck, -32% Trash"),
    // Necklace / Ring (Tackle Charms)
    AnglerAccessorySpec("angler_bobber_charm", "Brass Bobber Charm", EquipSlot.NECKLACE, 10, speedBonus = 0.10, tierLuckBonus = 0.05, perkSummary = "+10% Bite Speed, +5% Luck"),
    AnglerAccessorySpec("angler_seaglass_pendant", "Sea-Glass Luck Pendant", EquipSlot.NECKLACE, 30, tierLuckBonus = 0.10, treasureBonus = 0.14, perkSummary = "+14% Sunken Treasure & Bottles"),
    AnglerAccessorySpec("angler_kraken_talisman", "Kraken-Tooth Talisman", EquipSlot.RING, 55, tierLuckBonus = 0.14, trophyWeightBonus = 0.22, cursedBonus = 0.06, perkSummary = "+22% Trophy Weight, Deep Sea Pull"),
    AnglerAccessorySpec("angler_astral_locket", "Astral Compass Locket", EquipSlot.NECKLACE, 80, speedBonus = 0.10, tierLuckBonus = 0.20, treasureBonus = 0.14, cursedBonus = 0.08, perkSummary = "Apex Affinity, +14% Treasure & Relics"),
)

// ============================================================
// LEVEL-GATED SPECIALIZED LURES (10 TYPES)
// ============================================================

data class FishingLureSpec(
    val templateId: String,
    val name: String,
    val minFishingLevel: Int,
    val speedBonus: Double,
    val tierLuckBonus: Double,
    val trashReduction: Double,
    val treasureBonus: Double,
    val trophyWeightBonus: Double,
    val targetFamily: FishFamily? = null,
    val familyWeightMult: Double = 1.0,
    val cursedChanceBonus: Double = 0.0,
    val loreScrollBonus: Double = 0.0,
    val enemyChanceBonus: Double = 0.0,
    val apexChanceBonus: Double = 0.0,
    val modifierSummary: String,
)

val FISHING_LURE_SPECS: List<FishingLureSpec> = listOf(
    FishingLureSpec("bait_grub", "Grub & Berry Bait", 0, 0.14, 0.08, 0.12, 0.02, 0.04, FishFamily.STREAM, 2.2, modifierSummary = "Lv 0 · Stream Fish x2.2, +14% Bite Speed"),
    FishingLureSpec("lure_cricket_paste", "Marsh Cricket Paste", 10, 0.16, 0.12, 0.20, 0.03, 0.06, FishFamily.MARSH_LAKE, 2.4, modifierSummary = "Lv 10 · Marsh & Lake x2.4, -20% Trash"),
    FishingLureSpec("lure_copper", "Copper Spinner Lure", 15, 0.18, 0.16, 0.22, 0.06, 0.10, FishFamily.STREAM, 1.9, modifierSummary = "Lv 15 · Wild/Rare +16%, Stream x1.9"),
    FishingLureSpec("lure_sardine_plug", "Salted Sardine Plug", 25, 0.20, 0.20, 0.26, 0.06, 0.16, FishFamily.COAST_REEF, 2.6, modifierSummary = "Lv 25 · Coastal & Reef x2.6, +16% Weight"),
    FishingLureSpec("lure_magnet_hook", "Magnetized Salvage Hook", 30, 0.14, 0.10, 0.15, 0.24, 0.05, null, 1.0, loreScrollBonus = 0.04, modifierSummary = "Lv 30 · +24% Sunken Chests, Maps & Relics"),
    FishingLureSpec("lure_cinder_spoon", "Cinder-Ash Spoon", 40, 0.22, 0.22, 0.28, 0.08, 0.16, FishFamily.THERMAL_HIGHLAND, 2.8, modifierSummary = "Lv 40 · Thermal & Highland x2.8, +22% Luck"),
    FishingLureSpec("lure_fey", "Luminous Fey-Fly", 45, 0.24, 0.26, 0.32, 0.10, 0.18, FishFamily.MYSTIC_ABYSSAL, 2.5, loreScrollBonus = 0.05, enemyChanceBonus = 0.01, modifierSummary = "Lv 45 · Mystic & Night x2.5, +Lore Scrolls"),
    FishingLureSpec("lure_mithril", "Mithril Deep-Jig", 60, 0.28, 0.34, 0.38, 0.16, 0.26, null, 1.0, enemyChanceBonus = 0.02, apexChanceBonus = 0.08, modifierSummary = "Lv 60 · Mythic/Apex +34%, +16% Relics"),
    FishingLureSpec("lure_siren_chum", "Cursed Siren Chum", 70, 0.26, 0.32, 0.35, 0.14, 0.24, FishFamily.MYSTIC_ABYSSAL, 2.6, cursedChanceBonus = 0.14, enemyChanceBonus = 0.03, apexChanceBonus = 0.10, modifierSummary = "Lv 70 · +14% Haunted Catches & Abyssal x2.6"),
    FishingLureSpec("lure_astral_star", "Astral Starlight Lure", 85, 0.34, 0.44, 0.50, 0.18, 0.36, FishFamily.MYSTIC_ABYSSAL, 2.2, loreScrollBonus = 0.04, apexChanceBonus = 0.22, modifierSummary = "Lv 85 · Peak Apex Tier V (+22%), +36% Weight"),
)

val FISHING_TRASH_IDS: Set<String> = setOf(
    "trash_soggy_boot",
    "trash_rusty_tin",
    "trash_driftwood",
    "trash_tangled_net",
    "trash_bent_hook",
    "trash_cracked_lantern",
    "trash_kelp_bundle",
    "trash_split_oar",
)

val SUNKEN_CHEST_IDS: Set<String> = setOf(
    "sunken_crate",
    "sunken_lockbox",
    "sunken_sea_chest",
    "sunken_abyssal_coffer",
)

val SUNKEN_CURIO_IDS: Set<String> = setOf(
    "relic_valenford_doubloon",
    "relic_pearl_chalice",
    "relic_sunken_astrolabe",
    "relic_coral_idol",
)

val SUNKEN_SCROLL_CHRONICLES: Map<String, Pair<String, String>> = mapOf(
    "scroll_storm_log" to ("chronicle_sunken_storm_log" to "Harbormaster's Storm Log"),
    "scroll_drowned_mint" to ("chronicle_sunken_mint" to "Ledger of the Drowned Mint"),
    "scroll_astral_koi" to ("chronicle_sunken_koi" to "Ballad of the Astral Koi"),
    "scroll_abyssal_warning" to ("chronicle_sunken_abyss" to "Tidewatcher's Abyssal Warning"),
)

val CURSED_CATCH_IDS: Set<String> = setOf(
    "cursed_barnacle_idol",
    "cursed_wailing_amphora",
    "cursed_mariners_bell",
    "cursed_abyssal_orb",
)

fun isFishingTrash(templateId: String): Boolean = templateId in FISHING_TRASH_IDS
fun isSunkenCurio(templateId: String): Boolean = templateId in SUNKEN_CURIO_IDS
fun isCursedCatchItem(templateId: String): Boolean = templateId in CURSED_CATCH_IDS

fun getFishingItemMinLevel(templateId: String): Int {
    FISHING_ROD_SPECS.firstOrNull { it.templateId == templateId }?.let { return it.minFishingLevel }
    ANGLER_ACCESSORY_SPECS.firstOrNull { it.templateId == templateId }?.let { return it.minFishingLevel }
    FISHING_LURE_SPECS.firstOrNull { it.templateId == templateId }?.let { return it.minFishingLevel }
    return 0
}

fun getRodSpecForItem(item: GameItem?): FishingRodSpec? {
    if (item == null) return null
    FISHING_ROD_SPECS.firstOrNull { it.templateId == item.templateId }?.let { return it }
    if (item.visuals?.archetype == ItemArchetype.FISHING_ROD) {
        return when (item.visuals.material) {
            MaterialId.OBSIDIAN -> FISHING_ROD_SPECS[5]
            MaterialId.MITHRIL -> FISHING_ROD_SPECS[4]
            MaterialId.STEEL -> FISHING_ROD_SPECS[3]
            MaterialId.YEW -> FISHING_ROD_SPECS[2]
            MaterialId.COPPER -> FISHING_ROD_SPECS[1]
            else -> FISHING_ROD_SPECS[0]
        }
    }
    return null
}

fun getPlayerOwnedRods(player: PlayerState): List<Pair<GameItem, Boolean>> {
    val result = mutableListOf<Pair<GameItem, Boolean>>()
    val seen = mutableSetOf<String>()
    for (slot in listOf(EquipSlot.OFFHAND, EquipSlot.WEAPON)) {
        val it = player.equipment[slot]
        if (it != null && getRodSpecForItem(it) != null && seen.add(it.id)) {
            result += it to true
        }
    }
    for (it in player.inventory) {
        if (getRodSpecForItem(it) != null && seen.add(it.id)) {
            result += it to false
        }
    }
    return result.sortedByDescending { getRodSpecForItem(it.first)?.tier ?: 0 }
}

fun getPlayerOwnedLures(player: PlayerState): List<Pair<FishingLureSpec, Int>> {
    val counts = mutableMapOf<String, Int>()
    for (it in player.inventory) {
        if (it.quantity > 0) counts[it.templateId] = (counts[it.templateId] ?: 0) + it.quantity
    }
    return FISHING_LURE_SPECS.mapNotNull { spec ->
        val qty = counts[spec.templateId] ?: 0
        if (qty > 0) spec to qty else null
    }
}

fun getEffectiveAnglerLoadout(
    player: PlayerState,
    weather: WeatherKind = WeatherKind.CLEAR,
    dayPhase: DayPhase = DayPhase.DAY,
): FishingGearAndBaitInfo {
    val fishLv = (player.skills[SkillId.FISHING] ?: 0.0).toInt()
    val ownedRods = getPlayerOwnedRods(player)
    val eligibleRods = ownedRods.filter { (item, _) -> (getRodSpecForItem(item)?.minFishingLevel ?: 0) <= fishLv }

    val preferredRodKey = player.fishingStats.preferredRodId
    val chosenRodPair = if (preferredRodKey != null) {
        eligibleRods.firstOrNull { (it, _) -> it.templateId == preferredRodKey || it.id == preferredRodKey }
            ?: eligibleRods.firstOrNull()
    } else {
        eligibleRods.firstOrNull { it.second } ?: eligibleRods.firstOrNull()
    }

    val rodSpec = getRodSpecForItem(chosenRodPair?.first)
    val rodEquipped = chosenRodPair?.second == true
    val rodMult = if (rodEquipped) 1.0 else 0.78

    var speedBonus = (rodSpec?.speedBonus ?: 0.0) * rodMult
    var tierLuck = (rodSpec?.tierLuckBonus ?: 0.0) * rodMult
    var trashRed = (rodSpec?.trashReduction ?: 0.0) * rodMult
    var treasureBonus = (rodSpec?.treasureBonus ?: 0.0) * rodMult
    var trophyWeight = (rodSpec?.trophyWeightBonus ?: 0.0) * rodMult
    var cursedWard = rodSpec?.cursedWard == true
    var apexBonus = (rodSpec?.apexBonus ?: 0.0) * rodMult
    var cursedChanceBonus = 0.0
    var loreScrollBonus = 0.0
    var enemyChanceBonus = 0.0
    val familyMultipliers = mutableMapOf<FishFamily, Double>()

    // Aggregate worn angler accessories (hats, waders, charms)
    val wornAnglerNames = mutableListOf<String>()
    for ((_, eqItem) in player.equipment) {
        val acc = ANGLER_ACCESSORY_SPECS.firstOrNull { it.templateId == eqItem.templateId } ?: continue
        if (fishLv < acc.minFishingLevel) continue
        wornAnglerNames += acc.name
        val condMult = when {
            acc.weatherBoost && (weather == WeatherKind.RAIN || weather == WeatherKind.STORM) -> 1.45
            acc.nightBoost && (dayPhase == DayPhase.DUSK || dayPhase == DayPhase.NIGHT) -> 1.45
            else -> 1.0
        }
        speedBonus += acc.speedBonus * condMult
        tierLuck += acc.tierLuckBonus * condMult
        trashRed += acc.trashReduction
        treasureBonus += acc.treasureBonus * condMult
        trophyWeight += acc.trophyWeightBonus * condMult
        cursedChanceBonus += acc.cursedBonus
        if (acc.familyBonus != null) {
            familyMultipliers[acc.familyBonus] = (familyMultipliers[acc.familyBonus] ?: 1.0) * 1.45
        }
    }

    // Active buffs affecting fishing
    for (b in player.activeBuffs) {
        if (b.remainingSec <= 0.0) continue
        when (b.kind) {
            BuffKind.TREASURE_LUCK -> {
                treasureBonus += 0.14
                tierLuck += 0.08
            }
            BuffKind.ABYSSAL_FORTUNE -> {
                tierLuck += 0.25
                treasureBonus += 0.20
                apexBonus += 0.12
            }
            BuffKind.SIRENS_HEX -> {
                cursedChanceBonus += 0.16
                apexBonus += 0.10
                familyMultipliers[FishFamily.MYSTIC_ABYSSAL] = (familyMultipliers[FishFamily.MYSTIC_ABYSSAL] ?: 1.0) * 1.6
            }
            else -> Unit
        }
    }

    // Choose active lure (respecting explicit user preference and Fishing level requirement)
    val ownedLures = getPlayerOwnedLures(player)
    val eligibleLures = ownedLures.filter { (spec, _) -> spec.minFishingLevel <= fishLv }
    val prefLure = player.fishingStats.preferredLureId
    val chosenLurePair: Pair<FishingLureSpec, Int>? = when (prefLure) {
        "none" -> null
        null -> eligibleLures.maxByOrNull { it.first.minFishingLevel }
        else -> eligibleLures.firstOrNull { it.first.templateId == prefLure }
            ?: eligibleLures.maxByOrNull { it.first.minFishingLevel }
    }
    val lureSpec = chosenLurePair?.first
    if (lureSpec != null) {
        speedBonus += lureSpec.speedBonus
        tierLuck += lureSpec.tierLuckBonus
        trashRed += lureSpec.trashReduction
        treasureBonus += lureSpec.treasureBonus
        trophyWeight += lureSpec.trophyWeightBonus
        cursedChanceBonus += lureSpec.cursedChanceBonus
        loreScrollBonus += lureSpec.loreScrollBonus
        enemyChanceBonus += lureSpec.enemyChanceBonus
        apexBonus += lureSpec.apexChanceBonus
        if (lureSpec.targetFamily != null) {
            familyMultipliers[lureSpec.targetFamily] =
                (familyMultipliers[lureSpec.targetFamily] ?: 1.0) * lureSpec.familyWeightMult
        }
    }

    return FishingGearAndBaitInfo(
        rodTier = rodSpec?.tier ?: 0,
        rodName = chosenRodPair?.first?.name,
        rodTemplateId = chosenRodPair?.first?.templateId,
        rodEquipped = rodEquipped,
        speedBonus = speedBonus.coerceAtMost(0.68),
        tierLuckBonus = tierLuck,
        trashReduction = trashRed.coerceAtMost(0.85),
        treasureBonus = treasureBonus,
        trophyWeightBonus = trophyWeight,
        cursedWard = cursedWard,
        apexBonus = apexBonus,
        cursedChanceBonus = cursedChanceBonus,
        loreScrollBonus = loreScrollBonus,
        enemyChanceBonus = enemyChanceBonus,
        familyMultipliers = familyMultipliers,
        baitId = lureSpec?.templateId,
        baitName = lureSpec?.name,
        baitQty = chosenLurePair?.second ?: 0,
        wornAnglerCount = wornAnglerNames.size,
    )
}

data class SunkenChestLootResult(
    val gold: Int,
    val fame: Int,
    val items: List<GameItem>,
    val summary: String,
)

fun openSunkenChestLoot(chestTemplateId: String, fishingLevel: Double): SunkenChestLootResult {
    val tier = when (chestTemplateId) {
        "sunken_abyssal_coffer" -> 4
        "sunken_sea_chest" -> 3
        "sunken_lockbox" -> 2
        else -> 1
    }
    val lv = fishingLevel.coerceIn(0.0, 100.0)
    val gold = (tier * 24) + Random.nextInt(18 * tier + 10) + (lv * 0.55).roundToInt()
    val items = mutableListOf<GameItem>()

    val curioPool = when (tier) {
        4 -> listOf("relic_coral_idol", "relic_sunken_astrolabe", "relic_pearl_chalice")
        3 -> listOf("relic_sunken_astrolabe", "relic_pearl_chalice", "relic_valenford_doubloon")
        2 -> listOf("relic_pearl_chalice", "relic_valenford_doubloon")
        else -> listOf("relic_valenford_doubloon")
    }
    items += createItemFromTemplate(curioPool.random(), if (tier == 1) 1 else Random.nextInt(1, 3))

    val matAndLurePool = when (tier) {
        4 -> listOf("mithril_ingot", "obsidian_shard", "ectoplasm", "lure_astral_star", "lure_siren_chum", "lure_mithril")
        3 -> listOf("steel_ingot", "mithril_ingot", "fey_dust", "lure_mithril", "lure_fey", "lure_cinder_spoon")
        2 -> listOf("iron_ingot", "yew_timber", "lure_sardine_plug", "lure_magnet_hook", "lure_copper", "healing_potion")
        else -> listOf("copper_ingot", "oak_timber", "cured_hide", "bait_grub", "lure_cricket_paste", "mana_potion")
    }
    items += createItemFromTemplate(matAndLurePool.random(), if (tier >= 3) 2 else 1)

    // Chance to find wearable angler accessories or sunken forged weapons/armor
    if (Random.nextDouble() < 0.24 + tier * 0.14) {
        val anglerCandidates = ANGLER_ACCESSORY_SPECS.filter { it.minFishingLevel <= lv + 15 && it.minFishingLevel >= (tier - 1) * 18 }
        if (anglerCandidates.isNotEmpty() && Random.nextDouble() < 0.52) {
            items += createItemFromTemplate(anglerCandidates.random().templateId, 1)
        } else {
            val matOpts = when (tier) {
                4 -> setOf(MaterialId.MITHRIL, MaterialId.OBSIDIAN)
                3 -> setOf(MaterialId.MITHRIL, MaterialId.STEEL, MaterialId.YEW)
                2 -> setOf(MaterialId.IRON, MaterialId.STEEL, MaterialId.YEW)
                else -> setOf(MaterialId.COPPER, MaterialId.OAK, MaterialId.LEATHER)
            }
            val cands = FORGE_BLUEPRINTS.filter { bp -> bp.allowedMaterials.any { it in matOpts } }
            if (cands.isNotEmpty()) {
                val bp = cands.random()
                val matId = bp.allowedMaterials.filter { it in matOpts }.random()
                val relic = rollCraftedEquipment(
                    bp, matId,
                    if (tier >= 3 && Random.nextDouble() < 0.45) VisualStyle.RUNED else VisualStyle.CLASSIC,
                    if (tier >= 3) TrimStyle.GOLD else TrimStyle.AZURE,
                    "#0284c7", min(100.0, lv + tier * 6.0), "Sunken Depths",
                ).item
                relic.description = "Salt-worn sunken relic recovered from a sea chest. ${relic.description}"
                items += relic
            }
        }
    }

    val itemNames = items.joinToString(", ") { if (it.quantity > 1) "${it.quantity}x ${it.name}" else it.name }
    return SunkenChestLootResult(
        gold = gold,
        fame = tier * 6,
        items = items,
        summary = "+${gold}g, $itemNames",
    )
}
