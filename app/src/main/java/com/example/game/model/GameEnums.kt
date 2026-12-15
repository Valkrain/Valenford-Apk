package com.example.game.model

enum class GameScreen(val wire: String) {
    TITLE("TITLE"),
    PLAYING("PLAYING"),
    DEFEATED("DEFEATED");

    companion object {
        fun fromWire(v: String?): GameScreen =
            entries.firstOrNull { it.wire.equals(v, ignoreCase = true) } ?: TITLE
    }
}

enum class SkillId(val wire: String) {
    SWORDSMANSHIP("swordsmanship"),
    TACTICS("tactics"),
    PARRYING("parrying"),
    MAGERY("magery"),
    ARCHERY("archery"),
    MINING("mining"),
    LUMBERJACKING("lumberjacking"),
    BLACKSMITHING("blacksmithing"),
    TAILORING("tailoring"),
    ALCHEMY("alchemy"),
    COOKING("cooking"),
    TINKERING("tinkering"),
    RUNECRAFT("runecraft"),
    MERCANTILE("mercantile"),
    TAMING("taming"),
    CARTOGRAPHY("cartography"),
    FISHING("fishing"),
    ATHLETICS("athletics"),
    SURVIVAL("survival"),
    SUBTERFUGE("subterfuge");

    companion object {
        fun fromWire(v: String?): SkillId? =
            entries.firstOrNull { it.wire == v }
    }
}

enum class SkillCategory(val label: String) {
    COMBAT("Combat"),
    GATHERING("Gathering"),
    CRAFTING("Crafting"),
    TRADE("Trade"),
    BEASTCRAFT("Beastcraft"),
    EXPLORATION("Exploration"),
    FIELDCRAFT("Fieldcraft");
}

enum class SpellId(val wire: String) {
    // Tier I — Cantrip (5 Basic + 3 Rare/Hidden)
    SPARK_DART("spark_dart"),
    EMBER_FLICK("ember_flick"),
    FROST_NIP("frost_nip"),
    MEND_FLESH("mend_flesh"),
    UMBRAL_PIN("umbral_pin"),
    LUMINA_ORB("lumina_orb"),
    PEBBLE_LASH("pebble_lash"),
    WHISPER_STEP("whisper_step"),

    // Tier II — Initiate (5 Basic + 3 Rare/Hidden)
    ARCANE_BOLT("arcane_bolt"),
    CINDER_LOB("cinder_lob"),
    GALE_PUSH("gale_push"),
    SANCTUARY_GRACE("sanctuary_grace"),
    SIPHON_DART("siphon_dart"),
    SUNFLARE_RING("sunflare_ring"),
    BONE_VOLLEY("bone_volley"),
    AETHER_STRIDE("aether_stride"),

    // Tier III — Adept (5 Basic + 3 Rare/Hidden)
    FROST_SHARD("frost_shard"),
    VENOM_NOVA("venom_nova"),
    AETHER_WARD("aether_ward"),
    RADIANT_LANCE("radiant_lance"),
    DUSK_GRASP("dusk_grasp"),
    PHASE_BLINK("phase_blink"),
    MIRROR_WARD("mirror_ward"),
    FROSTBITE_RING("frostbite_ring"),

    // Tier IV — Master (5 Basic + 3 Rare/Hidden)
    CHAIN_LIGHTNING("chain_lightning"),
    SOUL_DRAIN("soul_drain"),
    SOLAR_PILLAR("solar_pillar"),
    TEMPEST_BARRAGE("tempest_barrage"),
    MANA_CONDUIT("mana_conduit"),
    ECLIPSE_RAY("eclipse_ray"),
    SANCTIFIED_NOVA("sanctified_nova"),
    CHRONOSTASIS_PULSE("chronostasis_pulse"),

    // Tier V — Archmage (5 Basic + 3 Rare/Hidden)
    METEOR_CATACLYSM("meteor_cataclysm"),
    ASTRAL_SOVEREIGN("astral_sovereign"),
    SERAPHIC_DAWN("seraphic_dawn"),
    ABYSSAL_RIFT("abyssal_rift"),
    STARFALL_VOLLEY("starfall_volley"),
    VOID_SINGULARITY("void_singularity"),
    PHOENIX_ASCENSION("phoenix_ascension"),
    SOVEREIGN_OMNICAST("sovereign_omnicast");

    companion object {
        fun fromWire(v: String?): SpellId? =
            entries.firstOrNull { it.wire == v }
    }
}

enum class SpellTier(val label: String) {
    CANTRIP("Cantrip"),
    INITIATE("Initiate"),
    ADEPT("Adept"),
    MASTER("Master"),
    ARCHMAGE("Archmage");
}

enum class SpellSchool(val wire: String, val label: String, val colorHex: String) {
    ELEMENTAL("elemental", "Elemental", "#fb923c"),
    LIGHT("light", "Light", "#fbbf24"),
    SHADOW("shadow", "Shadow", "#c084fc"),
    UTILITY("utility", "Utility", "#38bdf8");

    companion object {
        fun fromWire(v: String?): SpellSchool =
            entries.firstOrNull { it.wire == v } ?: UTILITY
    }
}

enum class SpellAvailability(val wire: String, val label: String) {
    BASIC("basic", "Basic"),
    RARE_SCROLL("rare_scroll", "Lost Scroll"),
    HIDDEN_SHRINE("hidden_shrine", "Shrine Mystery"),
    SECRET_TUTOR("secret_tutor", "Secret Art");
}

enum class SpellKind(val wire: String) {
    PROJECTILE("projectile"),
    MULTI_PROJ("multi_proj"),
    SELF_HEAL("self_heal"),
    AOE_PROJ("aoe_proj"),
    CHAIN_PROJ("chain_proj"),
    DRAIN_PROJ("drain_proj"),
    WARD("ward"),
    NOVA_LANCE("nova_lance"),
    BLINK_STEP("blink_step"),
    BUFF_AURA("buff_aura"),
    RADIANT_PULSE("radiant_pulse");
}

enum class MaterialId(val wire: String) {
    OAK("oak"),
    YEW("yew"),
    LEATHER("leather"),
    COPPER("copper"),
    IRON("iron"),
    STEEL("steel"),
    MITHRIL("mithril"),
    OBSIDIAN("obsidian");

    companion object {
        fun fromWire(v: String?): MaterialId =
            entries.firstOrNull { it.wire == v } ?: IRON
    }
}

enum class EquipSlot(val wire: String) {
    HEAD("head"),
    CHEST("chest"),
    LEGS("legs"),
    ARMS("arms"),
    CLOAK("cloak"),
    WEAPON("weapon"),
    OFFHAND("offhand"),
    RING("ring"),
    BRACELET("bracelet"),
    NECKLACE("necklace");

    companion object {
        fun fromWire(v: String?): EquipSlot? =
            entries.firstOrNull { it.wire == v }
    }
}

enum class ItemArchetype(val wire: String, val isWeapon: Boolean) {
    // Weapons
    DAGGER("dagger", true),
    SHORTSWORD("shortsword", true),
    BROADSWORD("broadsword", true),
    BATTLEAXE("battleaxe", true),
    GREATSWORD("greatsword", true),
    WARSTAFF("warstaff", true),
    WAND("wand", true),
    ARCANE_ORB("arcane_orb", true),
    SCEPTER("scepter", true),
    BOW("bow", true),
    SPEAR("spear", true),
    WARHAMMER("warhammer", true),
    CROSSBOW("crossbow", true),

    // Armor & Gear
    TUNIC("tunic", false),
    JERKIN("jerkin", false),
    HAUBERK("hauberk", false),
    PLATE("plate", false),
    CAP("cap", false),
    HOOD("hood", false),
    IRONHELM("ironhelm", false),
    GREATHELM("greathelm", false),
    CROWNEDHELM("crownedhelm", false),
    TROUSERS("trousers", false),
    LEATHER_GREAVES("leather_greaves", false),
    CHAIN_LEGGINGS("chain_leggings", false),
    PLATE_GREAVES("plate_greaves", false),
    BRACERS("bracers", false),
    CHAIN_GLOVES("chain_gloves", false),
    PLATE_GAUNTLETS("plate_gauntlets", false),
    BUCKLER("buckler", false),
    KITESHIELD("kiteshield", false),
    TOWERSHIELD("towershield", false),
    GRIMOIRE("grimoire", true),
    PARRYBLADE("parryblade", false),
    FISHING_ROD("fishing_rod", false),
    CLOAK("cloak", false),
    SIGNET_RING("signet_ring", false),
    GEM_RING("gem_ring", false),
    CUFF_BRACELET("cuff_bracelet", false),
    RUNED_BANGLE("runed_bangle", false),
    PENDANT("pendant", false),
    AMULET("amulet", false),
    ANGLER_HAT("angler_hat", false),
    WADER_BOOTS("wader_boots", false),
    TACKLE_CHARM("tackle_charm", false);

    companion object {
        fun fromWire(v: String?): ItemArchetype? =
            entries.firstOrNull { it.wire == v }
    }
}

enum class VisualStyle(val wire: String) {
    CLASSIC("classic"),
    SERRATED("serrated"),
    CRESCENT("crescent"),
    RUNED("runed");

    companion object {
        fun fromWire(v: String?): VisualStyle =
            entries.firstOrNull { it.wire == v } ?: CLASSIC
    }
}

enum class TrimStyle(val wire: String) {
    NONE("none"),
    BRASS("brass"),
    GOLD("gold"),
    CRIMSON("crimson"),
    AZURE("azure");

    companion object {
        fun fromWire(v: String?): TrimStyle =
            entries.firstOrNull { it.wire == v } ?: NONE
    }
}

enum class QualityTier(val wire: String) {
    STANDARD("Standard"),
    FINE("Fine"),
    MASTERWORK("Masterwork"),
    LEGENDARY("Legendary");

    companion object {
        fun fromWire(v: String?): QualityTier =
            entries.firstOrNull { it.wire == v } ?: STANDARD
    }
}

enum class ItemCategory(val wire: String) {
    EQUIPMENT("equipment"),
    RESOURCE("resource"),
    CONSUMABLE("consumable"),
    QUEST("quest");

    companion object {
        fun fromWire(v: String?): ItemCategory =
            entries.firstOrNull { it.wire == v } ?: RESOURCE
    }
}

enum class BuffKind(val wire: String) {
    FIRE_WARD("fire_ward"),
    FROST_SKIN("frost_skin"),
    STAMINA_SURGE("stamina_surge"),
    NIGHT_SIGHT("night_sight"),
    VENOM_EDGE("venom_edge"),
    TREASURE_LUCK("treasure_luck"),
    IRON_STOMACH("iron_stomach"),
    WELL_FED_FEAST("well_fed_feast"),
    MANA_CLARITY("mana_clarity"),
    ABYSSAL_FORTUNE("abyssal_fortune"),
    SIRENS_HEX("sirens_hex"),
    AETHER_STRIDE("aether_stride"),
    MIRROR_WARD("mirror_ward"),
    PHOENIX_AEGIS("phoenix_aegis"),
    RESTED_CAMP("rested_camp"),
    RESTED_OUTPOST("rested_outpost"),
    RESTED_TAVERN("rested_tavern"),
    HEARTH_BALLAD("hearth_ballad"),
    MEAL_SAVORY("meal_savory"),
    MEAL_ARCANE("meal_arcane"),
    MEAL_FEAST("meal_feast"),
    ELIXIR_KEEN_EYE("elixir_keen_eye"),
    ELIXIR_ARCHMAGE("elixir_archmage"),
    ELIXIR_IRONBARK("elixir_ironbark"),
    ELIXIR_BERSERK("elixir_berserk"),
    ARTIFICER_WARD("artificer_ward"),
    TONIC_PROSPECTOR("tonic_prospector"),
    TONIC_WEATHER_BALM("tonic_weather_balm"),
    SHRINE_SYLVAN("shrine_sylvan"),
    SHRINE_TIDEWARD("shrine_tideward"),
    SHRINE_CRUCIBLE("shrine_crucible"),
    SHRINE_SANCTIFIED("shrine_sanctified"),
    FESTIVAL_BLOOM("festival_bloom"),
    FESTIVAL_SUNFIRE("festival_sunfire"),
    FESTIVAL_HARVEST("festival_harvest"),
    FESTIVAL_FROSTHEARTH("festival_frosthearth"),
    HOMESTEAD_COMFORT("homestead_comfort"),
    BREW_VERDANT_HARVESTER("brew_verdant_harvester"),
    TONIC_FROSTBLOOM_CLARITY("tonic_frostbloom_clarity"),
    DRAUGHT_EMBERCAP_FURY("draught_embercap_fury"),
    ELIXIR_ASTRAL_LOTUS("elixir_astral_lotus"),
    CANOPY_STRIDE("canopy_stride");

    companion object {
        fun fromWire(v: String?): BuffKind? =
            entries.firstOrNull { it.wire == v }
    }
}

enum class CharacterOrigin(val wire: String) {
    WARRIOR("Warrior"),
    CASTER("Caster"),
    CRAFTER("Crafter"),
    MERCHANT("Merchant"),
    CUSTOM("Custom"),
    SQUIRE("Squire"),
    MINER("Miner"),
    APPRENTICE("Apprentice"),
    PEDDLER("Peddler");

    companion object {
        fun fromWire(v: String?): CharacterOrigin =
            entries.firstOrNull { it.wire == v } ?: WARRIOR
    }
}

enum class CharacterGender(val wire: String) {
    MALE("male"),
    FEMALE("female");

    companion object {
        fun fromWire(v: String?): CharacterGender =
            entries.firstOrNull { it.wire == v } ?: MALE
    }
}

enum class HairStyle(val wire: String, val label: String) {
    SHORT("short", "Short"),
    SWEPT("swept", "Swept"),
    LONG("long", "Long"),
    BRAID("braid", "Braid"),
    PONYTAIL("ponytail", "Ponytail"),
    TOPKNOT("topknot", "Topknot"),
    MOHAWK("mohawk", "Mohawk"),
    CURLS("curls", "Curls"),
    TONSURE("tonsure", "Tonsure"),
    BALD("bald", "Bald");

    companion object {
        fun fromWire(v: String?): HairStyle =
            entries.firstOrNull { it.wire == v } ?: SHORT
    }
}

enum class FacialHairStyle(val wire: String, val label: String) {
    NONE("none", "Clean"),
    STUBBLE("stubble", "Stubble"),
    MUSTACHE("mustache", "Mustache"),
    GOATEE("goatee", "Goatee"),
    SHORT_BEARD("short_beard", "Short Beard"),
    FULL_BEARD("full_beard", "Full Beard"),
    BRAIDED_BEARD("braided_beard", "Braided Beard");

    companion object {
        fun fromWire(v: String?): FacialHairStyle =
            entries.firstOrNull { it.wire == v } ?: NONE
    }
}

enum class Direction(val wire: String) {
    S("S"),
    SE("SE"),
    E("E"),
    NE("NE"),
    N("N"),
    NW("NW"),
    W("W"),
    SW("SW");

    companion object {
        fun fromWire(v: String?): Direction =
            entries.firstOrNull { it.wire == v } ?: S
    }
}

enum class WeatherKind(val wire: String, val label: String) {
    CLEAR("clear", "Clear"),
    RAIN("rain", "Rain"),
    STORM("storm", "Tempest"),
    FOG("fog", "Mist"),
    BLIZZARD("blizzard", "Snowfall"),
    HEATWAVE("heatwave", "Scorch");

    companion object {
        fun fromWire(v: String?): WeatherKind =
            entries.firstOrNull { it.wire == v } ?: CLEAR
    }
}

enum class ContractKind(val wire: String) {
    HUNT("hunt"),
    FISH("fish"),
    CRAFT("craft");

    companion object {
        fun fromWire(v: String?): ContractKind =
            entries.firstOrNull { it.wire == v } ?: HUNT
    }
}

enum class ActionKind(val wire: String) {
    MELEE("melee"),
    POWER("power"),
    CAST("cast"),
    GATHER("gather");

    companion object {
        fun fromWire(v: String?): ActionKind? =
            entries.firstOrNull { it.wire == v }
    }
}

enum class TileType(val wire: String) {
    GRASS("grass"),
    DIRT("dirt"),
    COBBLE("cobble"),
    FOREST_FLOOR("forest_floor"),
    STONE("stone"),
    WATER("water"),
    RUINS_FLOOR("ruins_floor"),
    WALL("wall"),
    FORGE_FLOOR("forge_floor"),
    SAND("sand"),
    BRIDGE("bridge"),
    WOOD_FLOOR("wood_floor"),
    CARPET("carpet"),
    CHECKER_FLOOR("checker_floor"),
    MOSAIC_FLOOR("mosaic_floor"),
    MOSS_STONE("moss_stone");

    companion object {
        fun fromWire(v: String?): TileType =
            entries.firstOrNull { it.wire == v } ?: GRASS
    }
}

enum class BiomeId(val wire: String) {
    VALENFORD("valenford"),
    WOODS("woods"),
    IRONCRAG("ironcrag"),
    RUINS("ruins"),
    COAST("coast"),
    CALDERA("caldera");

    companion object {
        fun fromWire(v: String?): BiomeId =
            entries.firstOrNull { it.wire == v } ?: VALENFORD
    }
}

enum class NodeKind(val wire: String) {
    TREE_OAK("tree_oak"),
    TREE_ASHWOOD("tree_ashwood"),
    TREE_YEW("tree_yew"),
    TREE_IRONBARK("tree_ironbark"),
    TREE_ELDERWOOD("tree_elderwood"),
    ORE_COPPER("ore_copper"),
    ORE_IRON("ore_iron"),
    ORE_SILVER_CRYSTAL("ore_silver_crystal"),
    ORE_MITHRIL("ore_mithril"),
    ORE_OBSIDIAN("ore_obsidian"),
    ORE_STAR_QUARTZ("ore_star_quartz"),
    HERB_PATCH("herb_patch"),
    FLORA_SUNPETAL("flora_sunpetal"),
    FLORA_SILVERLEAF("flora_silverleaf"),
    FLORA_FROSTBLOOM("flora_frostbloom"),
    FLORA_EMBERCAP("flora_embercap"),
    FLORA_ASTRAL_LOTUS("flora_astral_lotus"),
    ANVIL_FORGE("anvil_forge"),
    MARKET_STALL("market_stall"),
    SHRINE("shrine"),
    TREASURE_CHEST("treasure_chest"),
    WAYSTONE("waystone"),
    LANTERN("lantern"),
    BOUNTY_BOARD("bounty_board"),
    BANK_CHEST("bank_chest"),
    CAMPFIRE("campfire"),
    COOKING_HEARTH("cooking_hearth"),
    ALCHEMY_TABLE("alchemy_table"),
    CRAFTING_BENCH("crafting_bench"),
    WATER_BASIN("water_basin"),
    BOOKSHELF("bookshelf"),
    LORE_LECTERN("lore_lectern"),
    SUPPLY_CHEST("supply_chest"),
    DUNGEON_LEVER("dungeon_lever"),
    PRESSURE_PLATE("pressure_plate"),
    DUNGEON_GATE("dungeon_gate"),
    CRACKED_WALL("cracked_wall"),
    TRAP_SPIKE("trap_spike"),
    TRAP_DART("trap_dart"),
    TRAP_FLAME("trap_flame"),
    REST_BED("rest_bed"),
    DICE_TABLE("dice_table"),
    CAMP_TENT("camp_tent"),
    DECOR_WELL("decor_well"),
    DECOR_FOUNTAIN("decor_fountain"),
    DECOR_SIGNPOST("decor_signpost"),
    DECOR_FLOWERBED("decor_flowerbed"),
    DECOR_PLANTER("decor_planter"),
    DECOR_HEDGE("decor_hedge"),
    DECOR_SHADE_TREE("decor_shade_tree"),
    DECOR_BLOSSOM_TREE("decor_blossom_tree"),
    DECOR_BANNER("decor_banner"),
    DECOR_BENCH("decor_bench"),
    DECOR_BARRELS("decor_barrels"),
    DECOR_TABLE("decor_table"),
    DECOR_RACK_WEAPONS("decor_rack_weapons"),
    DECOR_ARMOR_STAND("decor_armor_stand"),
    DECOR_BOOKCASE("decor_bookcase"),
    DECOR_CANDELABRA("decor_candelabra"),
    DECOR_PILLAR("decor_pillar"),
    DECOR_BONES("decor_bones"),
    DECOR_RUBBLE("decor_rubble"),
    DECOR_CRYSTAL("decor_crystal"),
    DECOR_CAULDRON("decor_cauldron"),
    DECOR_RUG("decor_rug"),
    DECOR_SCONCE("decor_sconce"),
    DECOR_PEW("decor_pew"),
    DECOR_CRATES("decor_crates"),
    ARENA_TOTEM("arena_totem"),
    RIFT_OBELISK("rift_obelisk"),
    FESTIVAL_SHRINE("festival_shrine"),
    HOMESTEAD_TROPHY_RACK("homestead_trophy_rack"),
    HOMESTEAD_DEED_SIGN("homestead_deed_sign"),
    CARAVAN_WAGON("caravan_wagon");

    companion object {
        fun fromWire(v: String?): NodeKind? =
            entries.firstOrNull { it.wire == v }
    }
}

enum class Alignment(val wire: String) {
    GOOD("good"),
    NEUTRAL("neutral"),
    EVIL("evil");

    companion object {
        fun fromWire(v: String?): Alignment =
            entries.firstOrNull { it.wire == v } ?: NEUTRAL
    }
}

enum class CreatureDisposition(val wire: String) {
    FRIENDLY("friendly"),
    NEUTRAL("neutral"),
    HOSTILE("hostile");

    companion object {
        fun fromWire(v: String?): CreatureDisposition =
            entries.firstOrNull { it.wire == v } ?: HOSTILE
    }
}

enum class EnemyKind(val wire: String) {
    WOLF("wolf"),
    BANDIT("bandit"),
    BANDIT_ARCHER("bandit_archer"),
    GOLEM("golem"),
    SKELETON("skeleton"),
    LICH_LORD("lich_lord"),
    HARE("hare"),
    FOX("fox"),
    SEABIRD("seabird"),
    MOSS_TURTLE("moss_turtle"),
    STAG("stag"),
    BOAR("boar"),
    CRAB("crab"),
    RAM("ram"),
    LUMIMOTH("lumimoth"),
    STAR_FAWN("star_fawn"),
    JELLY_WISP("jelly_wisp"),
    LANTERN_WISP("lantern_wisp"),
    CRYSTAL_FOX("crystal_fox"),
    TIDE_DRAKE("tide_drake"),
    EMBER_SALAMANDER("ember_salamander"),
    THORN_SPRITE("thorn_sprite"),
    ASH_WYVERN("ash_wyvern"),
    GLOOM_STALKER("gloom_stalker"),
    // Expanded Tier Roster (Common, Wild, Mythic, Apex)
    PEREGRINE_FALCON("peregrine_falcon"),
    IRONBACK_BEAR("ironback_bear"),
    STORMCREST_GRIFFIN("stormcrest_griffin"),
    FROSTMANE_MANTICORE("frostmane_manticore"),
    MOONVEIL_UNICORN("moonveil_unicorn"),
    CINDERBORN_PHOENIX("cinderborn_phoenix"),
    TIDEBOUND_LEVIATHAN("tidebound_leviathan"),
    OBSIDIAN_BEHEMOTH("obsidian_behemoth"),
    ASTRAL_SENTINEL("astral_sentinel"),
    ELDER_VOID_DRAGON("elder_void_dragon");

    companion object {
        fun fromWire(v: String?): EnemyKind? =
            entries.firstOrNull { it.wire == v }
    }
}

enum class PetSignatureEffect(val wire: String) {
    SWIFT_BURROW("swift_burrow"),
    SCOUT_EYE("scout_eye"),
    SHELL_GUARD("shell_guard"),
    SLY_POUNCE("sly_pounce"),
    TALON_DIVE("talon_dive"),
    CARAPACE_THORNS("carapace_thorns"),
    LUMEN_MEND("lumen_mend"),
    ANTLER_CHARGE("antler_charge"),
    CRAG_BASH("crag_bash"),
    AETHER_SHOCK("aether_shock"),
    TUSK_GORE("tusk_gore"),
    PACK_HOWL("pack_howl"),
    BEAR_ROAR("bear_roar"),
    LANTERN_WARD("lantern_ward"),
    STARLIGHT_HEAL("starlight_heal"),
    BRINE_SURGE("brine_surge"),
    PRISM_SHARD("prism_shard"),
    BRIAR_SNARE("briar_snare"),
    CINDER_SPIT("cinder_spit"),
    BONE_CLEAVE("bone_cleave"),
    GALE_SWOOP("gale_swoop"),
    SHADOW_AMBUSH("shadow_ambush"),
    FROST_QUILLS("frost_quills"),
    WYVERN_BREATH("wyvern_breath"),
    RUNE_QUAKE("rune_quake"),
    PURIFY_PULSE("purify_pulse"),
    PHOENIX_REBIRTH("phoenix_rebirth"),
    SOUL_DRAIN("soul_drain"),
    TIDAL_CRUSH("tidal_crush"),
    MAGMA_SLAM("magma_slam"),
    ASTRAL_AEGIS("astral_aegis"),
    VOID_RIFT("void_rift");
}

enum class AiState(val wire: String) {
    IDLE("idle"),
    CHASE("chase"),
    WINDUP("windup"),
    RECOVER("recover");

    companion object {
        fun fromWire(v: String?): AiState =
            entries.firstOrNull { it.wire == v } ?: IDLE
    }
}

enum class CompanionStance(val wire: String, val label: String) {
    ASSIST("assist", "Assist"),
    GUARD("guard", "Guard"),
    PASSIVE("passive", "Passive");

    companion object {
        fun fromWire(v: String?): CompanionStance =
            entries.firstOrNull { it.wire == v } ?: ASSIST
    }
}

enum class CreatureRarity(val wire: String) {
    COMMON("Common"),
    WILD("Wild"),
    RARE("Rare"),
    MYTHIC("Mythic"),
    APEX("Apex");

    val label: String get() = wire

    companion object {
        fun fromWire(v: String?): CreatureRarity =
            entries.firstOrNull { it.wire == v } ?: COMMON
    }
}

enum class CompanionRole(val wire: String, val label: String) {
    MELEE("melee", "Melee"),
    RANGED("ranged", "Ranged"),
    SUPPORT("support", "Support");
}

enum class FishFamily(val wire: String, val label: String, val colorHex: String) {
    STREAM("stream", "Stream & Brook", "#60a5fa"),
    MARSH_LAKE("marsh_lake", "Marsh & Lake", "#34d399"),
    COAST_REEF("coast_reef", "Coastal & Reef", "#38bdf8"),
    THERMAL_HIGHLAND("thermal_highland", "Thermal & Highland", "#fb923c"),
    MYSTIC_ABYSSAL("mystic_abyssal", "Mystic & Abyssal", "#c084fc");

    companion object {
        fun fromWire(v: String?): FishFamily =
            entries.firstOrNull { it.wire == v } ?: STREAM
    }
}

enum class NpcRole(val wire: String) {
    BLACKSMITH("Blacksmith"),
    MERCHANT("Merchant"),
    RANGER("Ranger"),
    MAYOR("Mayor"),
    BANDIT_CHIEF("BanditChief"),
    ALCHEMIST("Alchemist"),
    HERMIT("Hermit"),
    HEALER("Healer"),
    HERALD("Herald"),
    SCHOLAR("Scholar"),
    SCOUT("Scout"),
    INNKEEPER("Innkeeper"),
    ARTISAN("Artisan"),
    ANGLER("Angler"),
    GUARD("Guard"),
    MINSTREL("Minstrel"),
    FESTIVAL_STEWARD("FestivalSteward"),
    ARENA_MASTER("ArenaMaster"),
    FENCE("Fence");

    companion object {
        fun fromWire(v: String?): NpcRole =
            entries.firstOrNull { it.wire == v } ?: MERCHANT
    }
}

enum class MarketKind(val wire: String) {
    SMITH_SUPPLY("smith_supply"),
    ARMORY("armory"),
    ALCHEMIST("alchemist"),
    TAVERN_PROVISIONS("tavern_provisions"),
    TANNERY_GOODS("tannery_goods"),
    ANGLER_TACKLE("angler_tackle"),
    CARAVAN_EXCHANGE("caravan_exchange"),
    FESTIVAL_STALL("festival_stall"),
    BLACK_MARKET_FENCE("black_market_fence");

    companion object {
        fun fromWire(v: String?): MarketKind? =
            entries.firstOrNull { it.wire == v }
    }
}

enum class BuildingKind(val wire: String) {
    SMITHY("smithy"),
    TOWNHALL("townhall"),
    APOTHECARY("apothecary"),
    SANCTUARY("sanctuary"),
    HARBOR("harbor"),
    CALDERA_HUT("caldera_hut"),
    DUNGEON_CRYPT("dungeon_crypt"),
    WATCHTOWER("watchtower"),
    CAVE_GROTTO("cave_grotto"),
    SECRET_SANCTUM("secret_sanctum"),
    TAVERN("tavern"),
    COTTAGE("cottage"),
    MANOR("manor"),
    ANGLER_SHACK("angler_shack"),
    STONE_RUIN("stone_ruin"),
    HERMIT_SHACK("hermit_shack"),
    WOODLAND_HUT("woodland_hut");

    companion object {
        fun fromWire(v: String?): BuildingKind =
            entries.firstOrNull { it.wire == v } ?: SMITHY
    }
}

enum class QuestCategory(val wire: String, val label: String) {
    MAIN_STORY("main_story", "Main Saga"),
    SIDE_QUEST("side_quest", "Side Quest");

    companion object {
        fun fromWire(v: String?): QuestCategory =
            entries.firstOrNull { it.wire == v } ?: SIDE_QUEST
    }
}

enum class HouseStationKind(val wire: String, val label: String, val craftTab: String, val bonusLabel: String) {
    COOKING_HEARTH("cooking_hearth", "Cooking Hearth", "cooking", "+15% Hearth Mastery XP"),
    ALCHEMY_TABLE("alchemy_table", "Alchemy Table", "alchemy", "+15% Lab XP & Reagent Save"),
    CRAFTING_BENCH("crafting_bench", "Workshop Bench", "tailoring", "+15% Workshop Craft XP");
}

enum class PortalDirection(val wire: String) {
    N("N"),
    S("S"),
    E("E"),
    W("W");
}

enum class RumorCategory(val label: String) {
    QUEST_LEAD("Quest Lead"),
    SECRET_LOOT("Secret & Loot"),
    REALM_LORE("Realm Lore"),
    TRADE_CRAFT("Trade & Craft");
}

enum class DayPhase(val label: String) {
    DAWN("Dawn"),
    DAY("Day"),
    DUSK("Dusk"),
    NIGHT("Night");
}

enum class UiVisualTheme(
    val wire: String,
    val label: String,
    val tagline: String,
    val defaultPresetId: UiThemePresetId,
) {
    STANDARD(
        wire = "standard",
        label = "Standard",
        tagline = "Clean Valenford panels, crisp hairline borders, and smooth buttons.",
        defaultPresetId = UiThemePresetId.FANTASY,
    ),
    PARCHMENT(
        wire = "parchment",
        label = "Parchment & Paper",
        tagline = "Textured vellum grain, ink-ruled scroll frames, and wax-stamped buttons.",
        defaultPresetId = UiThemePresetId.SUNLIT_VELLUM,
    ),
    IRON_STONE(
        wire = "iron_stone",
        label = "Forged Iron & Stone",
        tagline = "Chiseled masonry grain, riveted iron borders, and hammered plate buttons.",
        defaultPresetId = UiThemePresetId.BLOODFORGE,
    ),
    PIXEL_BEVEL(
        wire = "pixel_bevel",
        label = "16-Bit Pixel Bevel",
        tagline = "Crisp stepped pixel corners, classic RPG 3D bevels, and dithered frames.",
        defaultPresetId = UiThemePresetId.CLASSIC_REALM,
    ),
    LEATHER_WOOD(
        wire = "leather_wood",
        label = "Stitched Leather & Wood",
        tagline = "Pebbled hide texture, saddle-stitch seams, brass studs, and strap buttons.",
        defaultPresetId = UiThemePresetId.SADDLE_LEATHER,
    ),
    ARCANE_CRYSTAL(
        wire = "arcane_crystal",
        label = "Arcane Crystal & Filigree",
        tagline = "Faceted crystal sheen, luminous hairlines, and starlight corner filigree.",
        defaultPresetId = UiThemePresetId.ARCANE,
    );

    companion object {
        fun fromWire(v: String?): UiVisualTheme =
            entries.firstOrNull { it.wire == v } ?: STANDARD
    }
}

enum class UiThemePresetId(val wire: String) {
    FANTASY("fantasy"),
    SUNLIT_VELLUM("sunlit_vellum"),
    ALABASTER("alabaster"),
    ROSE_IVORY("rose_ivory"),
    CHRONICLE("chronicle"),
    SADDLE_LEATHER("saddle_leather"),
    CLASSIC_REALM("classic_realm"),
    GRIMDARK("grimdark"),
    SLATE("slate"),
    VERDANT("verdant"),
    ARCANE("arcane"),
    BLOODFORGE("bloodforge"),
    CUSTOM("custom");

    companion object {
        private val legacyMap = mapOf(
            "valenford" to FANTASY,
            "crimson" to BLOODFORGE,
            "emerald" to VERDANT,
            "sapphire" to SLATE,
            "amethyst" to ARCANE,
            "obsidian" to GRIMDARK,
        )

        fun fromWire(v: String?): UiThemePresetId {
            if (v == null) return FANTASY
            legacyMap[v]?.let { return it }
            return entries.firstOrNull { it.wire == v } ?: FANTASY
        }
    }
}

enum class UiCornerStyle(val wire: String, val label: String) {
    SHARP("sharp", "Sharp"),
    BALANCED("balanced", "Balanced"),
    ORNATE("ornate", "Ornate");

    companion object {
        fun fromWire(v: String?): UiCornerStyle? =
            entries.firstOrNull { it.wire == v }
    }
}

enum class UiFontStyle(val wire: String, val label: String) {
    CLASSIC("classic", "Classic Serif"),
    MODERN("modern", "Clean Sans"),
    GOTHIC("gothic", "Gothic Display");

    companion object {
        fun fromWire(v: String?): UiFontStyle? =
            entries.firstOrNull { it.wire == v }
    }
}

enum class UiTextTone(val wire: String, val label: String) {
    AUTO("auto", "Auto"),
    IVORY("ivory", "Ivory"),
    SILVER("silver", "Silver"),
    BONE("bone", "Bone"),
    SAGE("sage", "Sage");

    companion object {
        fun fromWire(v: String?): UiTextTone? =
            entries.firstOrNull { it.wire == v }
    }
}

enum class CombatStance(
    val wire: String,
    val label: String,
    val shortTag: String,
    val colorHex: String,
    val summary: String,
) {
    BALANCED("balanced", "Vanguard", "VAN", "#fbbf24", "Balanced strikes, steady stamina & speed."),
    AGGRESSIVE("aggressive", "Fury", "FURY", "#f87171", "+32% DMG, heavy stagger & armor break (+25% Stam)."),
    DEFENSIVE("defensive", "Guard", "GRD", "#38bdf8", "Faster swings, +18% combat speed & wider Parry window.");

    fun next(): CombatStance = when (this) {
        BALANCED -> AGGRESSIVE
        AGGRESSIVE -> DEFENSIVE
        DEFENSIVE -> BALANCED
    }

    companion object {
        fun fromWire(v: String?): CombatStance =
            entries.firstOrNull { it.wire == v } ?: BALANCED
    }
}

enum class BladeOilKind(
    val wire: String,
    val label: String,
    val shortLabel: String,
    val templateId: String?,
    val colorHex: String,
    val bonusDamage: Double,
    val undeadBonusMult: Double = 1.0,
) {
    NONE("none", "No Oil", "None", null, "#94a3b8", 0.0),
    FIRE("fire", "Ember Oil", "Fire", "oil_fire", "#fb923c", 7.0),
    FROST("frost", "Rime Oil", "Frost", "oil_frost", "#38bdf8", 6.0),
    VENOM("venom", "Viper Oil", "Venom", "oil_venom", "#4ade80", 5.0),
    SILVER("silver", "Argent Silver Oil", "Silver", "oil_silver", "#e2e8f0", 5.0, undeadBonusMult = 1.45);

    companion object {
        fun fromWire(v: String?): BladeOilKind =
            entries.firstOrNull { it.wire == v } ?: NONE

        fun fromTemplateId(tid: String): BladeOilKind? =
            entries.firstOrNull { it.templateId == tid }
    }
}

enum class SpecialAmmoKind(
    val wire: String,
    val label: String,
    val shortLabel: String,
    val templateId: String?,
    val colorHex: String,
    val bonusDamage: Double,
    val undeadBonusMult: Double = 1.0,
) {
    STANDARD("standard", "Iron Arrows", "Std", null, "#fde68a", 0.0),
    FIRE("fire", "Fire Arrows", "Fire", "arrow_fire", "#fb923c", 7.0),
    FROST("frost", "Frost Arrows", "Frost", "arrow_frost", "#38bdf8", 6.0),
    VENOM("venom", "Venom Arrows", "Venom", "arrow_venom", "#4ade80", 5.0),
    SILVER("silver", "Silver Arrows", "Silver", "arrow_silver", "#e2e8f0", 6.0, undeadBonusMult = 1.45);

    fun next(): SpecialAmmoKind = entries[(ordinal + 1) % entries.size]

    companion object {
        fun fromWire(v: String?): SpecialAmmoKind =
            entries.firstOrNull { it.wire == v } ?: STANDARD
    }
}

enum class CombatStatusKind(
    val wire: String,
    val label: String,
    val shortTag: String,
    val colorHex: String,
) {
    BLEED("bleed", "Bleeding", "BLD", "#ef4444"),
    BURN("burn", "Burning", "BRN", "#f97316"),
    SUNDER("sunder", "Sundered", "SND", "#f59e0b"),
    STAGGER("stagger", "Staggered", "STG", "#fde047"),
    POISON("poison", "Poisoned", "PSN", "#4ade80");
}

enum class EnemyCombatArchetype(val label: String) {
    BRUISER("Bruiser"),
    FLANKER("Flanker"),
    SHIELD_BEARER("Shield-Bearer"),
    RANGED_CASTER("Ranged"),
    BOSS("Boss");
}

enum class TelegraphShape {
    CIRCLE,
    CONE,
    LINE,
}

enum class TreasureClueKind(val wire: String, val label: String) {
    STANDARD("standard", "Charted Map"),
    RIDDLE("riddle", "Riddle Scroll"),
    CHAIN("chain", "Expedition Chain"),
    DUNGEON("dungeon", "Dungeon Chart");

    companion object {
        fun fromWire(v: String?): TreasureClueKind =
            entries.firstOrNull { it.wire == v } ?: STANDARD
    }
}

enum class MapPinFilter(val wire: String, val label: String) {
    WAYSTONES("waystones", "Portals & Waystones"),
    LANDMARKS("landmarks", "Landmarks & Secrets"),
    RESOURCES("resources", "Veins & Nodes"),
    NPCS("npcs", "NPCs & Shrines"),
    TREASURES("treasures", "Treasures & Drops");
}

enum class Season(
    val wire: String,
    val label: String,
    val accentHex: String,
    val summary: String,
) {
    SPRING("spring", "Spring", "#4ade80", "Mild rains & lush herb blooms"),
    SUMMER("summer", "Summer", "#fbbf24", "Bright skies & warmer highland winds"),
    AUTUMN("autumn", "Autumn", "#fb923c", "Rolling mists & brisk forest gales"),
    WINTER("winter", "Winter", "#38bdf8", "Early frosts & sharp mountain snows");

    companion object {
        fun fromWire(v: String?): Season =
            entries.firstOrNull { it.wire == v } ?: SPRING
    }
}

enum class ModularCraftFocus(
    val wire: String,
    val label: String,
    val summary: String,
) {
    BALANCED("balanced", "Balanced", "Standard stat distribution"),
    KEEN_EDGE("keen_edge", "Keen-Edge", "+15% DMG & +4% Crit, -10% DEF"),
    REINFORCED("reinforced", "Reinforced", "+18% DEF & +25% Dur, -5% Speed"),
    ARCANE_TUNED("arcane_tuned", "Arcane-Tuned", "+40% Magic Power, -10% Phys DMG");

    companion object {
        fun fromWire(v: String?): ModularCraftFocus =
            entries.firstOrNull { it.wire == v } ?: BALANCED
    }
}

enum class DifficultyMode(
    val wire: String,
    val label: String,
    val accentHex: String,
    val summary: String,
    val damageTakenMult: Double,
    val exposureRateMult: Double,
    val xpMult: Double,
    val goldBonusMult: Double,
    val keepInventoryOnDeath: Boolean,
) {
    STORY(
        wire = "story",
        label = "Story",
        accentHex = "#4ade80",
        summary = "0.65x Damage · +25% XP · Keep Gear on Death",
        damageTakenMult = 0.65,
        exposureRateMult = 0.70,
        xpMult = 1.25,
        goldBonusMult = 1.0,
        keepInventoryOnDeath = true,
    ),
    CLASSIC(
        wire = "classic",
        label = "Classic",
        accentHex = "#fbbf24",
        summary = "Balanced Damage, Exposure & Corpse-Run Rules",
        damageTakenMult = 1.0,
        exposureRateMult = 1.0,
        xpMult = 1.0,
        goldBonusMult = 1.0,
        keepInventoryOnDeath = false,
    ),
    HARDCORE(
        wire = "hardcore",
        label = "Hardcore",
        accentHex = "#ef4444",
        summary = "1.35x Damage · Harsh Climate · +20% XP & Gold",
        damageTakenMult = 1.35,
        exposureRateMult = 1.30,
        xpMult = 1.20,
        goldBonusMult = 1.20,
        keepInventoryOnDeath = false,
    );

    companion object {
        fun fromWire(v: String?): DifficultyMode =
            entries.firstOrNull { it.wire == v } ?: CLASSIC
    }
}

enum class CampStyle(
    val wire: String,
    val label: String,
    val summary: String,
) {
    LEAN_TO("lean_to", "Scout Lean-To", "Light weathered frame ideal for quick frontier packing."),
    PAVILION("pavilion", "Canvas Pavilion", "Sturdy peaked awning with twin guy-lines and warm interior."),
    RIDGE_TENT("ridge_tent", "Wayfarer Ridge Tent", "Reinforced ridgepole shelter with wide front flap.");

    companion object {
        fun fromWire(v: String?): CampStyle =
            entries.firstOrNull { it.wire == v } ?: PAVILION
    }
}

enum class HouseMaterial(
    val wire: String,
    val label: String,
    val minTier: Int,
    val wallBaseHex: String,
    val timberTrimHex: String,
    val roofBaseHex: String,
    val summary: String,
) {
    TIMBER_THATCH(
        wire = "timber_thatch",
        label = "Oak Timber & Thatch",
        minTier = 2,
        wallBaseHex = "#cbb18a",
        timberTrimHex = "#6b4226",
        roofBaseHex = "#9a7b4f",
        summary = "Warm rough-hewn Valenford oak and bound golden reed thatch.",
    ),
    TUDOR_SLATE(
        wire = "tudor_slate",
        label = "Tudor Plaster & Slate",
        minTier = 2,
        wallBaseHex = "#e2ddd0",
        timberTrimHex = "#4b3621",
        roofBaseHex = "#475569",
        summary = "Limewashed half-timbered plaster crowned with blue-grey slate.",
    ),
    LIMESTONE_TILE(
        wire = "limestone_tile",
        label = "Sunstone & Clay Tile",
        minTier = 2,
        wallBaseHex = "#d6ccba",
        timberTrimHex = "#785a40",
        roofBaseHex = "#9f3a2e",
        summary = "Dressed pale quarry limestone with fired terracotta roof tiles.",
    ),
    ASHLAR_COPPER(
        wire = "ashlar_copper",
        label = "Ironcrag Ashlar & Copper",
        minTier = 3,
        wallBaseHex = "#949aa6",
        timberTrimHex = "#334155",
        roofBaseHex = "#3c8d7a",
        summary = "Cut mountain granite reinforced with verdigris copper plating.",
    ),
    MITHRIL_OBSIDIAN(
        wire = "mithril_obsidian",
        label = "Mithril & Obsidian Manor",
        minTier = 3,
        wallBaseHex = "#334155",
        timberTrimHex = "#38bdf8",
        roofBaseHex = "#1e1b4b",
        summary = "Volcanic ashlar inlaid with arcane mithril trim and dark slate.",
    );

    companion object {
        fun fromWire(v: String?): HouseMaterial =
            entries.firstOrNull { it.wire == v } ?: TIMBER_THATCH
    }
}

enum class HomesteadWing(
    val wire: String,
    val label: String,
    val minTier: Int,
    val bonusSummary: String,
) {
    HEARTH("hearth", "Hearth & Pantry", 2, "+20% Cooking XP & full Hearth Feast rest"),
    ALCHEMY("alchemy", "Herbary & Alchemist Study", 2, "+20% Alchemy XP & reagent craft savings"),
    FORGE("forge", "Private Anvil & Bench", 2, "+20% Smithing/Tailoring XP & free repairs"),
    TROPHY_VAULT("trophy_vault", "Hall of Trophies & Vault", 2, "Bank Stash Chest + Boss Trophy Display bonuses"),
    COMPANION_GARDEN("companion_garden", "Tamed Beast Paddock", 3, "Companions recover vitals & earn Bond XP at home");

    companion object {
        fun fromWire(v: String?): HomesteadWing? =
            entries.firstOrNull { it.wire == v }
    }
}

enum class RiftAffix(
    val wire: String,
    val label: String,
    val colorHex: String,
    val summary: String,
) {
    EMBER_WREATHED("ember_wreathed", "Ember-Wreathed", "#f97316", "Boss strikes inflict Burn & periodic cinder rings."),
    RIMEBOUND("rimebound", "Rimebound", "#38bdf8", "Chill aura slows footing; frost spikes erupt mid-fight."),
    FRENZIED("frenzied", "Frenzied", "#ef4444", "+22% attack speed & shorter telegraph recovery."),
    IRONCLAD("ironclad", "Ironclad", "#94a3b8", "+35% max HP & periodic stone ward shield.");

    companion object {
        fun fromWire(v: String?): RiftAffix? =
            entries.firstOrNull { it.wire == v }
    }
}

enum class ArenaTier(
    val wire: String,
    val label: String,
    val waves: Int,
    val recommendedPower: String,
    val entryGold: Int,
    val rewardTokens: Int,
    val rewardGold: Int,
    val rewardFame: Int,
    val colorHex: String,
) {
    INITIATE("initiate", "Initiate Bout", 3, "Skills 10+", 0, 2, 75, 35, "#4ade80"),
    GLADIATOR("gladiator", "Gladiator Trials", 5, "Skills 28+", 20, 5, 180, 90, "#fbbf24"),
    CHAMPION("champion", "Grand Champion", 7, "Skills 45+", 45, 10, 360, 185, "#c084fc");

    companion object {
        fun fromWire(v: String?): ArenaTier =
            entries.firstOrNull { it.wire == v } ?: INITIATE
    }
}

enum class HeroicDeedCategory(val wire: String, val label: String) {
    COMBAT_TRIALS("combat_trials", "Combat & Trials"),
    EXPLORATION_LORE("exploration_lore", "Exploration & Lore"),
    CRAFT_ECONOMY("craft_economy", "Craft & Economy"),
    HOMESTEAD_COLLECTION("homestead_collection", "Homestead & Mastery");
}

enum class RoadsideEventKind(val wire: String, val label: String) {
    CARAVAN_ESCORT("caravan_escort", "Beleaguered Merchant Caravan"),
    SMUGGLER_CACHE("smuggler_cache", "Ambush & Smuggler Cache");
}


