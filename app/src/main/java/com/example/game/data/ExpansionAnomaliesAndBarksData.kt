package com.example.game.data

import com.example.game.model.*

/**
 * Phase B & C data:
 * - 6 World Anomalies layered over existing WeatherKind & Season
 * - Contextual overhead bark lines for Townsfolk, Companions, Foes, Bosses, and Player thoughts
 */

val WORLD_ANOMALY_DEFS: Map<WorldAnomalyKind, WorldAnomalyDef> = mapOf(
    WorldAnomalyKind.STARFALL to WorldAnomalyDef(
        kind = WorldAnomalyKind.STARFALL,
        title = "Starfall Shower",
        subtitle = "Celestial Streaks Across Clear Skies",
        loreNote = "High-altitude silver streaks descend over clear nights, seeding warm shards of astral glass along ridges and meadows.",
        effectSummary = "+18% Magery & Cartography XP · Rare Star-Glass outcrops spawn nearby",
        shelterAdvice = "Safe outdoors — roam open clearings to gather glowing Star-Glass before dawn.",
        validBiomes = setOf(BiomeId.VALENFORD, BiomeId.WOODS, BiomeId.IRONCRAG, BiomeId.CALDERA, BiomeId.RUINS),
        validSeasons = Season.entries.toSet(),
        nightOnly = true,
        dayFriendly = false,
        durationSec = 140.0,
        tintColorRgb = Triple(147, 197, 253),
        tintAlpha = 0.08f,
        rareDropTemplateId = "fey_dust",
        rareDropLabel = "Star-Glass Shards",
    ),
    WorldAnomalyKind.BLOOD_MOON to WorldAnomalyDef(
        kind = WorldAnomalyKind.BLOOD_MOON,
        title = "Blood Moon Vigil",
        subtitle = "Crimson Sky · Restless Dead & Bold Beasts",
        loreNote = "When the moon reddens, predators grow emboldened and ancient shades drift closer to mortal roads. Townfolk shutter early.",
        effectSummary = "Foes strike +15% harder · +30% Rare Loot & +25% Essence drops · +15% Combat XP",
        shelterAdvice = "Keep lanterns and bandages handy, or shelter inside Valenford until morning.",
        validBiomes = setOf(BiomeId.VALENFORD, BiomeId.WOODS, BiomeId.RUINS, BiomeId.IRONCRAG, BiomeId.COAST),
        validSeasons = setOf(Season.AUTUMN, Season.WINTER, Season.SPRING),
        nightOnly = true,
        dayFriendly = false,
        durationSec = 125.0,
        tintColorRgb = Triple(225, 29, 72),
        tintAlpha = 0.14f,
        rareDropTemplateId = "ectoplasm",
        rareDropLabel = "Crimson Essence",
    ),
    WorldAnomalyKind.KING_TIDE to WorldAnomalyDef(
        kind = WorldAnomalyKind.KING_TIDE,
        title = "King Tide & Singing Mist",
        subtitle = "Receding Reefs & Echoing Bells",
        loreNote = "Unusual tides draw shallow water back from Sunlit Harbor and stir deep riverbeds along Silverwind Brook, revealing old brass and tide-chests.",
        effectSummary = "+25% Rare Fishing catch rate · Tide-Pool relics surface · Advances coastal bell clues",
        shelterAdvice = "Check shorelines and estuaries now before the mist rolls out.",
        validBiomes = setOf(BiomeId.COAST, BiomeId.VALENFORD),
        validSeasons = Season.entries.toSet(),
        nightOnly = false,
        dayFriendly = true,
        durationSec = 150.0,
        tintColorRgb = Triple(45, 212, 191),
        tintAlpha = 0.09f,
        rareDropTemplateId = "fish_moonbass",
        rareDropLabel = "Tide-Pool Pearl & Relic",
    ),
    WorldAnomalyKind.BLOSSOM_DRIFT to WorldAnomalyDef(
        kind = WorldAnomalyKind.BLOSSOM_DRIFT,
        title = "Amber Blossom Drift",
        subtitle = "Luminous Petals & Golden Pollen",
        loreNote = "Warm valley currents lift fragrant blossom petals and golden spores across the roads, gentling wildlife and brightening herbal yields.",
        effectSummary = "+25% Flora & Apothecary yield · +20% Stamina Regen · +15% Taming Calm",
        shelterAdvice = "Ideal cozy hour for gathering, taming companions, or traveling light.",
        validBiomes = setOf(BiomeId.VALENFORD, BiomeId.WOODS),
        validSeasons = setOf(Season.SPRING, Season.AUTUMN),
        nightOnly = false,
        dayFriendly = true,
        durationSec = 160.0,
        tintColorRgb = Triple(251, 191, 36),
        tintAlpha = 0.08f,
        rareDropTemplateId = "arcane_herb",
        rareDropLabel = "Gilded Pollen & Moonleaf",
    ),
    WorldAnomalyKind.THUNDER_CHARGE to WorldAnomalyDef(
        kind = WorldAnomalyKind.THUNDER_CHARGE,
        title = "Thunderhead Charge",
        subtitle = "Crackling Strikes & Fulgarite Veins",
        loreNote = "Dry mountain lightning arcs dangerously low over Ironcrag and open vales—sometimes fusing ordinary ore into glittering Fulgarite.",
        effectSummary = "Dodge crackling rings · Lightning charges nearby nodes for +35% Mining yield",
        shelterAdvice = "Step out of violet ground rings immediately; harvest newly charged veins after the flash.",
        validBiomes = setOf(BiomeId.IRONCRAG, BiomeId.COAST, BiomeId.VALENFORD, BiomeId.WOODS),
        validSeasons = setOf(Season.SUMMER, Season.AUTUMN, Season.SPRING),
        nightOnly = false,
        dayFriendly = true,
        durationSec = 120.0,
        tintColorRgb = Triple(167, 139, 250),
        tintAlpha = 0.09f,
        rareDropTemplateId = "mithril_ore",
        rareDropLabel = "Charged Fulgarite Ore",
    ),
    WorldAnomalyKind.EMBER_STORM to WorldAnomalyDef(
        kind = WorldAnomalyKind.EMBER_STORM,
        title = "Cinder Ember-Storm",
        subtitle = "Volcanic Ash & Forge-Hot Air",
        loreNote = "High winds lift glittering cinders from Caldera vents—stinging exposed skin yet warming outdoor metal enough for effortless tempering.",
        effectSummary = "+20% Blacksmithing & Smelting XP · Rare obsidian shards drift loose · Mild heat exposure",
        shelterAdvice = "Wear fire-warded cloaks or sip cold spring water while gathering embers.",
        validBiomes = setOf(BiomeId.CALDERA, BiomeId.IRONCRAG),
        validSeasons = setOf(Season.SUMMER, Season.SPRING, Season.AUTUMN),
        nightOnly = false,
        dayFriendly = true,
        durationSec = 135.0,
        tintColorRgb = Triple(249, 115, 22),
        tintAlpha = 0.12f,
        rareDropTemplateId = "obsidian_shard",
        rareDropLabel = "Volcanic Cinder Shard",
    ),
)

// ── Contextual Overhead Bark Pools (Phase C & D) ───────────────────────────

val NPC_WEATHER_BARKS: Map<WeatherKind, List<String>> = mapOf(
    WeatherKind.RAIN to listOf(
        "Mind the cobbles—getting slick out!",
        "Good rain for the herb beds.",
        "Wish I'd waxed my cloak twice.",
    ),
    WeatherKind.STORM to listOf(
        "Hear that rumble? Step under the eaves!",
        "Rough squall brewing east of the square.",
        "Keep dry, traveler—bad night on the road.",
    ),
    WeatherKind.BLIZZARD to listOf(
        "Bitter draft off Ironcrag today!",
        "Stay near the hearth if you can.",
        "Snow's drifting knee-deep by the gate.",
    ),
    WeatherKind.FOG to listOf(
        "Thick soup rolling off the brook.",
        "Keep your lantern lit in this mist.",
        "Hardly see the guild sign from here.",
    ),
    WeatherKind.HEATWAVE to listOf(
        "Hot enough to bake loaves on stone.",
        "Drink from the brook before heading out.",
        "Shaded side of the plaza today!",
    ),
    WeatherKind.CLEAR to listOf(
        "Fine day for a turn past the stalls.",
        "Clear sky over Valenford—rare blessing.",
        "Good wind for traveling light.",
    ),
)

val NPC_ANOMALY_BARKS: Map<WorldAnomalyKind, List<String>> = mapOf(
    WorldAnomalyKind.STARFALL to listOf(
        "Look up—silver streaks over the ridge!",
        "Count the fallen stars before dawn!",
        "Orin says sky-glass holds old wards.",
    ),
    WorldAnomalyKind.BLOOD_MOON to listOf(
        "Crimson moon… bar the shutters early!",
        "Stay inside the ward-lights tonight.",
        "Even the hounds are uneasy under red sky.",
    ),
    WorldAnomalyKind.KING_TIDE to listOf(
        "Did you hear that ringing in the mist?",
        "Tide's pulled way back past the pilings.",
        "Old Barnaby's going to lose his hat!",
    ),
    WorldAnomalyKind.BLOSSOM_DRIFT to listOf(
        "Golden drift makes the air smell sweet.",
        "Best afternoon for herb gathering.",
        "Even the foxes seem tame today.",
    ),
    WorldAnomalyKind.THUNDER_CHARGE to listOf(
        "Watch those violet rings on the stone!",
        "Hair's standing right up on my neck!",
        "Lightning's kissing the iron ridge again.",
    ),
    WorldAnomalyKind.EMBER_STORM to listOf(
        "Ash blowing all the way down from Caldera!",
        "Breathe through your scarf out there.",
        "Borin must love forging in heat like this.",
    ),
)

val NPC_AFTERMATH_BARKS: Map<String, List<String>> = mapOf(
    "bell_restored" to listOf(
        "Grand sound, that Silverwind bell at dusk.",
        "Whole valley feels steadier with it ringing.",
    ),
    "wellspring_purified" to listOf(
        "Spring water tastes sweet as cider again!",
        "Fresh petals by the eastern well—lovely sight.",
    ),
    "wellspring_exposed" to listOf(
        "Good thing somebody checked that trade seal.",
        "Mayor's lantern watch keeps the ditch honest now.",
    ),
    "red_tide_broken" to listOf(
        "Blue watch lights along the reefs—safe sailing!",
    ),
    "red_tide_pact" to listOf(
        "Odd how foggy nights feel quieter since your harbor talk.",
    ),
    "arcanist_archived" to listOf(
        "Orin's new ward-page in Town Hall gives me chills.",
    ),
    "wellspring_concealed" to listOf(
        "Odd hush over the eastern ditch lately—nobody asks about the seal.",
        "Funny how quickly those ledger clerks moved on from the spring.",
    ),
    "bell_salvaged" to listOf(
        "Shame that old Silverwind bell went to scrap—the valley feels quieter.",
        "No evening chime off the brook anymore, just wind through the reeds.",
    ),
    "arcanist_absorbed" to listOf(
        "Blue sparks still prickle the air near the square after your study.",
        "They say you carry a spark of old Caldris's lore right in your stride.",
    ),
)

val COMPANION_BARKS: List<String> = listOf(
    "*ears perk toward the horizon*",
    "*pads close beside your heel*",
    "*sniffs faint trails in the breeze*",
    "*soft reassuring chirp*",
    "*scans the brush attentively*",
)

val COMPANION_ANOMALY_BARKS: Map<WorldAnomalyKind, String> = mapOf(
    WorldAnomalyKind.STARFALL to "*watches the silver streaks in awe*",
    WorldAnomalyKind.BLOOD_MOON to "*low wary growl toward the crimson moon*",
    WorldAnomalyKind.KING_TIDE to "*listens closely to the misty echo*",
    WorldAnomalyKind.BLOSSOM_DRIFT to "*snaps playfully at drifting petals*",
    WorldAnomalyKind.THUNDER_CHARGE to "*flattens ears as sparks snap overhead*",
    WorldAnomalyKind.EMBER_STORM to "*shakes warm ash from its coat*",
)

val ENEMY_TAUNT_BARKS: List<String> = listOf(
    "Coin or steel, wanderer!",
    "Wrong road to walk alone!",
    "Your pack looks heavy!",
    "Stand and answer!",
)

val ENEMY_RETREAT_BARKS: List<String> = listOf(
    "Blast it—fall back!",
    "Enough! Keep your teeth!",
    "I'm bleeding out—run!",
)

val BOSS_PHASE_BARKS: List<String> = listOf(
    "You dare test ancient stone and ash?",
    "Let the veil break around you!",
    "Kneel beneath the weight of the Accord!",
)

val BIOME_ARRIVAL_THOUGHTS: Map<BiomeId, String> = mapOf(
    BiomeId.VALENFORD to "Warm smoke, lantern oil, and familiar stone.",
    BiomeId.WOODS to "Pine needles hush every footstep beneath the canopy.",
    BiomeId.COAST to "Salt wind rolls clear off the white reefs.",
    BiomeId.IRONCRAG to "Cold iron and echoing ridge wind.",
    BiomeId.CALDERA to "The air hums with deep volcanic heat.",
    BiomeId.RUINS to "Old masonry remembers quieter centuries.",
)

fun getWorldAnomalyDef(kind: WorldAnomalyKind): WorldAnomalyDef? = WORLD_ANOMALY_DEFS[kind]
