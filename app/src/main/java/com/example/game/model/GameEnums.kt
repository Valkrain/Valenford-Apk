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
    SURVIVAL("survival");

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
    SPARK_DART("spark_dart"),
    MEND_FLESH("mend_flesh"),
    ARCANE_BOLT("arcane_bolt"),
    FROST_SHARD("frost_shard"),
    VENOM_NOVA("venom_nova"),
    AETHER_WARD("aether_ward"),
    CHAIN_LIGHTNING("chain_lightning"),
    SOUL_DRAIN("soul_drain"),
    METEOR_CATACLYSM("meteor_cataclysm"),
    ASTRAL_SOVEREIGN("astral_sovereign");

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

enum class SpellKind(val wire: String) {
    PROJECTILE("projectile"),
    SELF_HEAL("self_heal"),
    AOE_PROJ("aoe_proj"),
    CHAIN_PROJ("chain_proj"),
    DRAIN_PROJ("drain_proj"),
    WARD("ward"),
    NOVA_LANCE("nova_lance");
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
    BOW("bow", true),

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
    GRIMOIRE("grimoire", false),
    PARRYBLADE("parryblade", false),
    FISHING_ROD("fishing_rod", false),
    CLOAK("cloak", false),
    SIGNET_RING("signet_ring", false),
    GEM_RING("gem_ring", false),
    CUFF_BRACELET("cuff_bracelet", false),
    RUNED_BANGLE("runed_bangle", false),
    PENDANT("pendant", false),
    AMULET("amulet", false);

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
    MANA_CLARITY("mana_clarity");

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
    CARPET("carpet");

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
    TREE_YEW("tree_yew"),
    ORE_COPPER("ore_copper"),
    ORE_IRON("ore_iron"),
    ORE_MITHRIL("ore_mithril"),
    ORE_OBSIDIAN("ore_obsidian"),
    HERB_PATCH("herb_patch"),
    ANVIL_FORGE("anvil_forge"),
    MARKET_STALL("market_stall"),
    SHRINE("shrine"),
    TREASURE_CHEST("treasure_chest"),
    WAYSTONE("waystone"),
    LANTERN("lantern"),
    BOUNTY_BOARD("bounty_board"),
    BANK_CHEST("bank_chest"),
    CAMPFIRE("campfire");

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
    GLOOM_STALKER("gloom_stalker");

    companion object {
        fun fromWire(v: String?): EnemyKind? =
            entries.firstOrNull { it.wire == v }
    }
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

    companion object {
        fun fromWire(v: String?): CreatureRarity =
            entries.firstOrNull { it.wire == v } ?: COMMON
    }
}

enum class CompanionRole(val wire: String) {
    MELEE("melee"),
    RANGED("ranged"),
    SUPPORT("support");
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
    SCOUT("Scout");

    companion object {
        fun fromWire(v: String?): NpcRole =
            entries.firstOrNull { it.wire == v } ?: MERCHANT
    }
}

enum class MarketKind(val wire: String) {
    SMITH_SUPPLY("smith_supply"),
    ARMORY("armory"),
    ALCHEMIST("alchemist");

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
    SECRET_SANCTUM("secret_sanctum");

    companion object {
        fun fromWire(v: String?): BuildingKind =
            entries.firstOrNull { it.wire == v } ?: SMITHY
    }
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

enum class UiThemePresetId(val wire: String) {
    FANTASY("fantasy"),
    GRIMDARK("grimdark"),
    SLATE("slate"),
    VERDANT("verdant"),
    ARCANE("arcane"),
    BLOODFORGE("bloodforge"),
    CHRONICLE("chronicle"),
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
