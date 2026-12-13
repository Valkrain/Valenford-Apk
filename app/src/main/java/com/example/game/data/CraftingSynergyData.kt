package com.example.game.data

import com.example.game.model.*

/**
 * Cross-System Synergy Data:
 * - Universal Fish Fillets (Tier I-II Fresh, Tier III-IV Choice, Tier V Apex)
 * - Regional Fish Dishes & Grand Hearth Feasts (dedicated stacking Meal buff channel)
 * - Expanded Alchemy: Combat Elixirs, Gem Blade Oils, Utility Tonics & Throwable Alchemical Bombs
 * - 5 Realm Boss Trophies & 5 Boss-Tier Legendary Forge Sets (4 pieces each, 2pc & 4pc bonuses)
 * - 6 Realm-Themed Proc Runes + 4 Gem-Infused Grand Runes
 */

enum class BuffChannel {
    MEAL,
    ELIXIR,
    RESTED,
    INDEPENDENT,
}

fun getBuffChannel(kind: BuffKind): BuffChannel = when (kind) {
    BuffKind.MEAL_SAVORY,
    BuffKind.MEAL_ARCANE,
    BuffKind.MEAL_FEAST,
    BuffKind.IRON_STOMACH,
    BuffKind.WELL_FED_FEAST -> BuffChannel.MEAL

    BuffKind.ELIXIR_KEEN_EYE,
    BuffKind.ELIXIR_ARCHMAGE,
    BuffKind.ELIXIR_IRONBARK,
    BuffKind.ELIXIR_BERSERK -> BuffChannel.ELIXIR

    BuffKind.RESTED_CAMP,
    BuffKind.RESTED_OUTPOST,
    BuffKind.RESTED_TAVERN -> BuffChannel.RESTED

    else -> BuffChannel.INDEPENDENT
}

data class AlchemicalBombSpec(
    val templateId: String,
    val name: String,
    val damage: Double,
    val radius: Double,
    val colorHex: String,
    val statusKind: CombatStatusKind?,
    val statusDurationSec: Double,
    val bonusVsUndead: Boolean = false,
    val summary: String,
)

val ALCHEMICAL_BOMB_SPECS: Map<String, AlchemicalBombSpec> = mapOf(
    "bomb_cinderblast" to AlchemicalBombSpec(
        templateId = "bomb_cinderblast",
        name = "Cinderblast Flask",
        damage = 38.0,
        radius = 3.2,
        colorHex = "#f97316",
        statusKind = CombatStatusKind.BURN,
        statusDurationSec = 5.5,
        summary = "38 Fire AoE DMG + Burn",
    ),
    "bomb_rimeshatter" to AlchemicalBombSpec(
        templateId = "bomb_rimeshatter",
        name = "Rime-Shatter Flask",
        damage = 32.0,
        radius = 3.4,
        colorHex = "#38bdf8",
        statusKind = CombatStatusKind.SUNDER,
        statusDurationSec = 6.5,
        summary = "32 Frost AoE DMG + Armor Sunder",
    ),
    "bomb_blightcloud" to AlchemicalBombSpec(
        templateId = "bomb_blightcloud",
        name = "Blight-Cloud Vial",
        damage = 28.0,
        radius = 3.6,
        colorHex = "#4ade80",
        statusKind = CombatStatusKind.POISON,
        statusDurationSec = 7.5,
        summary = "28 Venom AoE DMG + Heavy Poison",
    ),
    "bomb_aethershock" to AlchemicalBombSpec(
        templateId = "bomb_aethershock",
        name = "Aether-Shock Flask",
        damage = 46.0,
        radius = 3.5,
        colorHex = "#c084fc",
        statusKind = CombatStatusKind.STAGGER,
        statusDurationSec = 3.0,
        bonusVsUndead = true,
        summary = "46 Arcane AoE DMG + Stagger (+40% vs Undead)",
    ),
)

data class BossSetPieceDef(
    val id: String,
    val setId: String,
    val name: String,
    val slot: EquipSlot,
    val archetype: ItemArchetype,
    val material: MaterialId,
    val trim: TrimStyle,
    val dyeColor: String,
    val minSkill: Double,
    val craftSkill: SkillId,
    val damage: Int? = null,
    val armor: Int? = null,
    val magicBonus: Int? = null,
    val critBonus: Double? = null,
    val speedMod: Double = 1.0,
    val durability: Int = 180,
    val baseValue: Int = 340,
    val trophyId: String,
    val trophyName: String,
    val extraMaterials: List<Triple<String, String, Int>>,
    val description: String,
)

data class BossSetDef(
    val setId: String,
    val name: String,
    val realm: BiomeId,
    val realmLabel: String,
    val accentHex: String,
    val trophyId: String,
    val trophyName: String,
    val trophySource: String,
    val twoPieceSummary: String,
    val fourPieceSummary: String,
    val pieces: List<BossSetPieceDef>,
)

val BOSS_LEGENDARY_SETS: List<BossSetDef> = listOf(
    BossSetDef(
        setId = "set_woods_warden",
        name = "Warden of the Woods",
        realm = BiomeId.WOODS,
        realmLabel = "Whispering Woods",
        accentHex = "#34d399",
        trophyId = "trophy_elderwood_antler",
        trophyName = "Elderwood Antler Crown",
        trophySource = "Whispering Woods Bosses & Rootbound Warren Alpha",
        twoPieceSummary = "+12% Move Speed · +14% Crit Chance",
        fourPieceSummary = "Sylvan Mending: 24% on hit to heal 10 HP & cleanse Poison",
        pieces = listOf(
            BossSetPieceDef(
                "boss_woods_bow", "set_woods_warden", "Heartwood Gale-Bow", EquipSlot.WEAPON,
                ItemArchetype.BOW, MaterialId.YEW, TrimStyle.GOLD, "#15803d",
                35.0, SkillId.BLACKSMITHING, damage = 30, critBonus = 0.16, speedMod = 1.08, durability = 165, baseValue = 330,
                trophyId = "trophy_elderwood_antler", trophyName = "Elderwood Antler Crown",
                extraMaterials = listOf(Triple("yew_timber", "Yew Heartwood", 4), Triple("gnarled_heartwood", "Gnarled Heartwood", 1)),
                description = "Antler-tipped yew recurve shaped for rapid forest ambushes.",
            ),
            BossSetPieceDef(
                "boss_woods_jerkin", "set_woods_warden", "Sylvan Ranger Brigandine", EquipSlot.CHEST,
                ItemArchetype.JERKIN, MaterialId.LEATHER, TrimStyle.BRASS, "#166534",
                30.0, SkillId.TAILORING, armor = 16, critBonus = 0.06, speedMod = 1.04, durability = 170, baseValue = 300,
                trophyId = "trophy_elderwood_antler", trophyName = "Elderwood Antler Crown",
                extraMaterials = listOf(Triple("cured_hide", "Cured Hide", 5), Triple("amber_resin", "Golden Amber Resin", 1)),
                description = "Resin-cured woodland brigandine stitched with elderwood sinew.",
            ),
            BossSetPieceDef(
                "boss_woods_hood", "set_woods_warden", "Antler-Crest Stalker Hood", EquipSlot.HEAD,
                ItemArchetype.HOOD, MaterialId.LEATHER, TrimStyle.GOLD, "#14532d",
                25.0, SkillId.TAILORING, armor = 10, critBonus = 0.08, durability = 155, baseValue = 260,
                trophyId = "trophy_elderwood_antler", trophyName = "Elderwood Antler Crown",
                extraMaterials = listOf(Triple("cured_hide", "Cured Hide", 3), Triple("fey_dust", "Luminous Fey-Pollen", 1)),
                description = "Silent forest cowl crowned with miniature silvered antler pins.",
            ),
            BossSetPieceDef(
                "boss_woods_cloak", "set_woods_warden", "Mantle of the Whispering Canopy", EquipSlot.CLOAK,
                ItemArchetype.CLOAK, MaterialId.LEATHER, TrimStyle.GOLD, "#166534",
                25.0, SkillId.TAILORING, armor = 8, magicBonus = 6, speedMod = 1.05, durability = 160, baseValue = 275,
                trophyId = "trophy_elderwood_antler", trophyName = "Elderwood Antler Crown",
                extraMaterials = listOf(Triple("cured_hide", "Cured Hide", 3), Triple("arcane_herb", "Moonleaf Herb", 3)),
                description = "Leaf-woven ranger cloak that sheds rain and masks every footfall.",
            ),
        ),
    ),
    BossSetDef(
        setId = "set_coast_corsair",
        name = "Tidebreaker Corsair",
        realm = BiomeId.COAST,
        realmLabel = "Sunlit Coast",
        accentHex = "#38bdf8",
        trophyId = "trophy_abyssal_tidescale",
        trophyName = "Abyssal Tide-Scale",
        trophySource = "Sunlit Coast Bosses & Sunken Sea-Cavern Guardian",
        twoPieceSummary = "+14% Attack Speed · +25% Rain Insulation · +8% Crit",
        fourPieceSummary = "Tidal Cleave: Critical hits unleash a splash wave hitting nearby foes for 38% bonus DMG",
        pieces = listOf(
            BossSetPieceDef(
                "boss_coast_blade", "set_coast_corsair", "Tidebreaker Cutlass", EquipSlot.WEAPON,
                ItemArchetype.BROADSWORD, MaterialId.STEEL, TrimStyle.AZURE, "#0369a1",
                40.0, SkillId.BLACKSMITHING, damage = 33, critBonus = 0.14, speedMod = 1.12, durability = 175, baseValue = 365,
                trophyId = "trophy_abyssal_tidescale", trophyName = "Abyssal Tide-Scale",
                extraMaterials = listOf(Triple("steel_ingot", "Steel Ingot", 4), Triple("gem_sapphire", "Star Sapphire", 1)),
                description = "Salt-quenched curved saber etched with cresting wave channels.",
            ),
            BossSetPieceDef(
                "boss_coast_coat", "set_coast_corsair", "Storm-Scale Captain Hauberk", EquipSlot.CHEST,
                ItemArchetype.HAUBERK, MaterialId.STEEL, TrimStyle.AZURE, "#075985",
                38.0, SkillId.BLACKSMITHING, armor = 19, critBonus = 0.05, speedMod = 1.04, durability = 180, baseValue = 340,
                trophyId = "trophy_abyssal_tidescale", trophyName = "Abyssal Tide-Scale",
                extraMaterials = listOf(Triple("steel_ingot", "Steel Ingot", 4), Triple("cured_hide", "Cured Hide", 3)),
                description = "Sea-scale laminated coat built for deck brawls and coastal squalls.",
            ),
            BossSetPieceDef(
                "boss_coast_helm", "set_coast_corsair", "Abyssal Corsair Bicorne", EquipSlot.HEAD,
                ItemArchetype.CROWNEDHELM, MaterialId.STEEL, TrimStyle.GOLD, "#0c4a6e",
                35.0, SkillId.TAILORING, armor = 12, critBonus = 0.07, durability = 165, baseValue = 295,
                trophyId = "trophy_abyssal_tidescale", trophyName = "Abyssal Tide-Scale",
                extraMaterials = listOf(Triple("cured_hide", "Cured Hide", 3), Triple("dewdrop_pearl", "Dewdrop Pearl", 1)),
                description = "Pearl-pinned sea-raider helm prized along Saltreach Harbor.",
            ),
            BossSetPieceDef(
                "boss_coast_offhand", "set_coast_corsair", "Riptide Parry-Dirk", EquipSlot.OFFHAND,
                ItemArchetype.PARRYBLADE, MaterialId.STEEL, TrimStyle.AZURE, "#0284c7",
                35.0, SkillId.BLACKSMITHING, damage = 11, armor = 7, critBonus = 0.08, speedMod = 1.06, durability = 170, baseValue = 310,
                trophyId = "trophy_abyssal_tidescale", trophyName = "Abyssal Tide-Scale",
                extraMaterials = listOf(Triple("steel_ingot", "Steel Ingot", 2), Triple("iron_ingot", "Iron Ingot", 2)),
                description = "Hooked main-gauche forged to snag blades and riposte in a flash.",
            ),
        ),
    ),
    BossSetDef(
        setId = "set_ironcrag_juggernaut",
        name = "Ironcrag Juggernaut",
        realm = BiomeId.IRONCRAG,
        realmLabel = "Ironcrag Highlands",
        accentHex = "#f59e0b",
        trophyId = "trophy_ironcrag_core",
        trophyName = "Ironcrag Runed Core",
        trophySource = "Ironcrag Bosses & Collapsed Mithril Mineshaft Warden",
        twoPieceSummary = "+14 Armor · +30 Max HP · +25% Cold Insulation",
        fourPieceSummary = "Seismic Bulwark: Blocking or taking heavy blows reflects 40% DMG & staggers nearby foes",
        pieces = listOf(
            BossSetPieceDef(
                "boss_ironcrag_maul", "set_ironcrag_juggernaut", "Mountain-Splitter Maul", EquipSlot.WEAPON,
                ItemArchetype.WARHAMMER, MaterialId.MITHRIL, TrimStyle.GOLD, "#b45309",
                50.0, SkillId.BLACKSMITHING, damage = 40, armor = 5, critBonus = 0.10, speedMod = 0.96, durability = 210, baseValue = 450,
                trophyId = "trophy_ironcrag_core", trophyName = "Ironcrag Runed Core",
                extraMaterials = listOf(Triple("mithril_ingot", "Mithril Ingot", 4), Triple("gem_garnet", "Rough Garnet", 1)),
                description = "Core-weighted mithril warhammer that shakes stone foundations.",
            ),
            BossSetPieceDef(
                "boss_ironcrag_plate", "set_ironcrag_juggernaut", "Highland Bastion Cuirass", EquipSlot.CHEST,
                ItemArchetype.PLATE, MaterialId.MITHRIL, TrimStyle.GOLD, "#78350f",
                50.0, SkillId.BLACKSMITHING, armor = 26, durability = 225, baseValue = 440,
                trophyId = "trophy_ironcrag_core", trophyName = "Ironcrag Runed Core",
                extraMaterials = listOf(Triple("mithril_ingot", "Mithril Ingot", 5), Triple("steel_ingot", "Steel Ingot", 3)),
                description = "Heavy dwarven-style mithril plate insulated with highland wool.",
            ),
            BossSetPieceDef(
                "boss_ironcrag_helm", "set_ironcrag_juggernaut", "Runecore Greathelm", EquipSlot.HEAD,
                ItemArchetype.GREATHELM, MaterialId.MITHRIL, TrimStyle.GOLD, "#92400e",
                45.0, SkillId.BLACKSMITHING, armor = 16, durability = 200, baseValue = 380,
                trophyId = "trophy_ironcrag_core", trophyName = "Ironcrag Runed Core",
                extraMaterials = listOf(Triple("mithril_ingot", "Mithril Ingot", 3), Triple("coal", "Forge Coal", 3)),
                description = "Visored bastion helm forged to weather avalanches and club swings.",
            ),
            BossSetPieceDef(
                "boss_ironcrag_shield", "set_ironcrag_juggernaut", "Cragwall Tower Shield", EquipSlot.OFFHAND,
                ItemArchetype.TOWERSHIELD, MaterialId.MITHRIL, TrimStyle.GOLD, "#b45309",
                48.0, SkillId.BLACKSMITHING, armor = 22, durability = 230, baseValue = 410,
                trophyId = "trophy_ironcrag_core", trophyName = "Ironcrag Runed Core",
                extraMaterials = listOf(Triple("mithril_ingot", "Mithril Ingot", 4), Triple("iron_ingot", "Iron Ingot", 3)),
                description = "Immovable mithril bulwark inlaid with a humming golem keystone.",
            ),
        ),
    ),
    BossSetDef(
        setId = "set_caldera_cinderlord",
        name = "Cinderlord Sovereign",
        realm = BiomeId.CALDERA,
        realmLabel = "Obsidian Caldera",
        accentHex = "#f97316",
        trophyId = "trophy_cinderheart_gland",
        trophyName = "Cinderheart Magma Gland",
        trophySource = "Caldera Bosses, Ash Wyverns & Magma-Vein Sovereign",
        twoPieceSummary = "+18% All Damage · +35% Heat Insulation",
        fourPieceSummary = "Infernal Sovereign: Attacks ignite Searing Burn & slain foes erupt in a fiery Magma Nova",
        pieces = listOf(
            BossSetPieceDef(
                "boss_caldera_blade", "set_caldera_cinderlord", "Ember-Sovereign Claymore", EquipSlot.WEAPON,
                ItemArchetype.GREATSWORD, MaterialId.OBSIDIAN, TrimStyle.CRIMSON, "#c2410c",
                60.0, SkillId.BLACKSMITHING, damage = 46, magicBonus = 10, critBonus = 0.14, speedMod = 0.99, durability = 215, baseValue = 540,
                trophyId = "trophy_cinderheart_gland", trophyName = "Cinderheart Magma Gland",
                extraMaterials = listOf(Triple("obsidian_shard", "Obsidian Shard", 4), Triple("gem_sunstone", "Caldera Sunstone", 1)),
                description = "Volcanic glass greatsword veined with molten sunstone conduits.",
            ),
            BossSetPieceDef(
                "boss_caldera_plate", "set_caldera_cinderlord", "Obsidian Drake-Plate", EquipSlot.CHEST,
                ItemArchetype.PLATE, MaterialId.OBSIDIAN, TrimStyle.CRIMSON, "#9a3412",
                60.0, SkillId.BLACKSMITHING, armor = 24, damage = 6, magicBonus = 8, durability = 220, baseValue = 520,
                trophyId = "trophy_cinderheart_gland", trophyName = "Cinderheart Magma Gland",
                extraMaterials = listOf(Triple("obsidian_shard", "Obsidian Shard", 4), Triple("wyvern_scale", "Scorched Wyvern Scale", 2)),
                description = "Wyvern-scale obsidian harness radiating controllable furnace heat.",
            ),
            BossSetPieceDef(
                "boss_caldera_helm", "set_caldera_cinderlord", "Cinder-Crown Visor", EquipSlot.HEAD,
                ItemArchetype.CROWNEDHELM, MaterialId.OBSIDIAN, TrimStyle.CRIMSON, "#ea580c",
                55.0, SkillId.BLACKSMITHING, armor = 15, critBonus = 0.08, durability = 195, baseValue = 460,
                trophyId = "trophy_cinderheart_gland", trophyName = "Cinderheart Magma Gland",
                extraMaterials = listOf(Triple("obsidian_shard", "Obsidian Shard", 3), Triple("coal", "Forge Coal", 4)),
                description = "Horned volcanic crown forged from quenched magma glass.",
            ),
            BossSetPieceDef(
                "boss_caldera_cloak", "set_caldera_cinderlord", "Ash-Wyvern Mantle", EquipSlot.CLOAK,
                ItemArchetype.CLOAK, MaterialId.OBSIDIAN, TrimStyle.GOLD, "#7c2d12",
                52.0, SkillId.TAILORING, armor = 11, damage = 5, magicBonus = 8, durability = 190, baseValue = 450,
                trophyId = "trophy_cinderheart_gland", trophyName = "Cinderheart Magma Gland",
                extraMaterials = listOf(Triple("wyvern_scale", "Scorched Wyvern Scale", 2), Triple("cured_hide", "Cured Hide", 3)),
                description = "Fireproof wyvern-wing mantle trailing embers in battle.",
            ),
        ),
    ),
    BossSetDef(
        setId = "set_ruins_arcanist",
        name = "Pale Crown Arcanist",
        realm = BiomeId.RUINS,
        realmLabel = "Haunted Ruins",
        accentHex = "#c084fc",
        trophyId = "trophy_palecrown_shard",
        trophyName = "Pale Crown Phylactery Shard",
        trophySource = "Haunted Ruins Bosses, Lich Lord & Catacombs Sovereign",
        twoPieceSummary = "+24 Arcane Power · +35 Max MP · +25% MP Regen",
        fourPieceSummary = "Aether Siphon: Spells siphon 8% damage as HP & MP and cut spell cooldowns by 18%",
        pieces = listOf(
            BossSetPieceDef(
                "boss_ruins_staff", "set_ruins_arcanist", "Scepter of the Pale Crown", EquipSlot.WEAPON,
                ItemArchetype.SCEPTER, MaterialId.OBSIDIAN, TrimStyle.GOLD, "#7e22ce",
                60.0, SkillId.RUNECRAFT, damage = 24, magicBonus = 34, critBonus = 0.14, speedMod = 1.04, durability = 210, baseValue = 580,
                trophyId = "trophy_palecrown_shard", trophyName = "Pale Crown Phylactery Shard",
                extraMaterials = listOf(Triple("obsidian_shard", "Obsidian Shard", 3), Triple("gem_amethyst", "Void Amethyst", 1)),
                description = "Pre-Fall Archmage focus channeling sovereign void-light.",
            ),
            BossSetPieceDef(
                "boss_ruins_robe", "set_ruins_arcanist", "Archivist Vestments of Eternity", EquipSlot.CHEST,
                ItemArchetype.TUNIC, MaterialId.MITHRIL, TrimStyle.GOLD, "#581c87",
                56.0, SkillId.TAILORING, armor = 18, magicBonus = 22, durability = 200, baseValue = 510,
                trophyId = "trophy_palecrown_shard", trophyName = "Pale Crown Phylactery Shard",
                extraMaterials = listOf(Triple("mithril_ingot", "Mithril Ingot", 3), Triple("ectoplasm", "Spectral Ectoplasm", 3)),
                description = "Mithril-threaded arcane robes woven from preserved Sanctum silk.",
            ),
            BossSetPieceDef(
                "boss_ruins_cowl", "set_ruins_arcanist", "Diadem of the Shattered Veil", EquipSlot.HEAD,
                ItemArchetype.CROWNEDHELM, MaterialId.MITHRIL, TrimStyle.GOLD, "#6b21a8",
                54.0, SkillId.RUNECRAFT, armor = 12, magicBonus = 18, critBonus = 0.08, durability = 190, baseValue = 475,
                trophyId = "trophy_palecrown_shard", trophyName = "Pale Crown Phylactery Shard",
                extraMaterials = listOf(Triple("mithril_ingot", "Mithril Ingot", 2), Triple("fey_dust", "Luminous Fey-Pollen", 2)),
                description = "Crystalline circlet amplifying spellweave resonance across realms.",
            ),
            BossSetPieceDef(
                "boss_ruins_ring", "set_ruins_arcanist", "Phylactery Aether-Band", EquipSlot.RING,
                ItemArchetype.GEM_RING, MaterialId.OBSIDIAN, TrimStyle.GOLD, "#9333ea",
                55.0, SkillId.RUNECRAFT, armor = 6, magicBonus = 18, critBonus = 0.07, durability = 220, baseValue = 490,
                trophyId = "trophy_palecrown_shard", trophyName = "Pale Crown Phylactery Shard",
                extraMaterials = listOf(Triple("obsidian_shard", "Obsidian Shard", 2), Triple("ectoplasm", "Spectral Ectoplasm", 2)),
                description = "Purified ring housing a captive spark of the Pale Crown.",
            ),
        ),
    ),
)

val BOSS_SET_BY_ID: Map<String, BossSetDef> = BOSS_LEGENDARY_SETS.associateBy { it.setId }

/**
 * Expanded Runecraft Etchings:
 * 6 Realm-Themed Proc Runes + 4 Gem-Infused Grand Runes.
 */
val EXPANDED_RUNE_ETCH_RECIPES: List<RuneEtchRecipeDef> = listOf(
    // --- 6 REALM-THEMED PROC RUNES ---
    RuneEtchRecipeDef(
        id = "rune_sylvan_leech",
        name = "Rune of Sylvan Leech",
        minRunecraft = 20.0,
        targetType = "weapon",
        enchantment = ItemEnchantment(
            id = "sylvan_leech",
            suffix = "of Sylvan Leech",
            label = "+3–5 DMG · Proc: 22% on-hit drain 8 HP",
            minDmgBonus = 3,
            maxDmgBonus = 5,
            procId = "proc_sylvan_leech",
            procSummary = "22% on-hit: Heal 8 HP (Sylvan Leech)",
        ),
        extraReagent = Triple("amber_resin", "Golden Amber Resin", 1),
        category = "Realm Procs",
    ),
    RuneEtchRecipeDef(
        id = "rune_stormchain",
        name = "Rune of Stormchain",
        minRunecraft = 30.0,
        targetType = "weapon",
        enchantment = ItemEnchantment(
            id = "stormchain",
            suffix = "of the Stormchain",
            label = "+3–6 DMG, +4% Crit · Proc: 24% lightning arc",
            minDmgBonus = 3,
            maxDmgBonus = 6,
            critBonus = 0.04,
            procId = "proc_stormchain",
            procSummary = "24% on-hit: Lightning arcs to a nearby foe",
        ),
        extraReagent = Triple("gem_sapphire", "Star Sapphire", 1),
        category = "Realm Procs",
    ),
    RuneEtchRecipeDef(
        id = "rune_frost_shatter",
        name = "Rune of Frostbite Shatter",
        minRunecraft = 35.0,
        targetType = "weapon",
        enchantment = ItemEnchantment(
            id = "frost_shatter",
            suffix = "of Rime-Shatter",
            label = "+4–6 DMG, +6 Arcane · Proc: Chills & shatters",
            minDmgBonus = 4,
            maxDmgBonus = 6,
            magicBonus = 6,
            procId = "proc_frost_shatter",
            procSummary = "Chills foes; +22% shatter DMG vs chilled/sundered targets",
        ),
        extraReagent = Triple("gem_sapphire", "Star Sapphire", 1),
        category = "Realm Procs",
    ),
    RuneEtchRecipeDef(
        id = "rune_magma_ignition",
        name = "Rune of Magma Ignition",
        minRunecraft = 45.0,
        targetType = "weapon",
        enchantment = ItemEnchantment(
            id = "magma_ignition",
            suffix = "of Magma Ignition",
            label = "+5–8 DMG, +5% Crit · Proc: 25% ember splash",
            minDmgBonus = 5,
            maxDmgBonus = 8,
            critBonus = 0.05,
            procId = "proc_magma_ignition",
            procSummary = "25% on-hit: Fiery ember blast + Burn AoE",
        ),
        extraReagent = Triple("gem_sunstone", "Caldera Sunstone", 1),
        category = "Realm Procs",
    ),
    RuneEtchRecipeDef(
        id = "rune_soul_siphon",
        name = "Rune of Soul Siphon",
        minRunecraft = 45.0,
        targetType = "weapon",
        enchantment = ItemEnchantment(
            id = "soul_siphon",
            suffix = "of Soul Siphon",
            label = "+4–6 DMG, +10 Arcane · Proc: +6 MP & Undead Bane",
            minDmgBonus = 4,
            maxDmgBonus = 6,
            magicBonus = 10,
            procId = "proc_soul_siphon",
            procSummary = "25% on-hit: Restore 6 MP (+20% vs Undead/Spectral)",
        ),
        extraReagent = Triple("gem_amethyst", "Void Amethyst", 1),
        category = "Realm Procs",
    ),
    RuneEtchRecipeDef(
        id = "rune_valenford_aegis",
        name = "Rune of Valenford Aegis",
        minRunecraft = 28.0,
        targetType = "armor",
        enchantment = ItemEnchantment(
            id = "valenford_aegis",
            suffix = "of Valenford Aegis",
            label = "+5 DEF, +30 Dur · Proc: 20% ward heal when struck",
            armorBonus = 5,
            durabilityBonus = 30,
            procId = "proc_aegis_ward",
            procSummary = "20% when struck: Ward restores 12 HP & 10 Stam",
        ),
        extraReagent = Triple("dewdrop_pearl", "Dewdrop Pearl", 1),
        category = "Realm Procs",
    ),

    // --- 4 GEM-INFUSED GRAND RUNES ---
    RuneEtchRecipeDef(
        id = "rune_grand_garnet",
        name = "Grand Garnet Executioner",
        minRunecraft = 55.0,
        targetType = "weapon",
        enchantment = ItemEnchantment(
            id = "grand_garnet",
            suffix = "of the Garnet Executioner",
            label = "+7–11 DMG, +7% Crit · Proc: Bleed & Execute",
            minDmgBonus = 7,
            maxDmgBonus = 11,
            critBonus = 0.07,
            procId = "proc_garnet_execute",
            procSummary = "+25% DMG vs foes below 35% HP & inflicts Bleed",
        ),
        extraReagent = Triple("gem_garnet", "Rough Garnet", 2),
        category = "Grand Gems",
    ),
    RuneEtchRecipeDef(
        id = "rune_grand_sunstone",
        name = "Grand Sunstone Solarcore",
        minRunecraft = 65.0,
        targetType = "weapon",
        enchantment = ItemEnchantment(
            id = "grand_sunstone",
            suffix = "of the Solarcore",
            label = "+8–12 DMG, +12 Arcane, +6% Crit · Proc: Solar Flare",
            minDmgBonus = 8,
            maxDmgBonus = 12,
            magicBonus = 12,
            critBonus = 0.06,
            procId = "proc_magma_ignition",
            procSummary = "30% on-hit: Radiant fire burst + Burn AoE",
        ),
        extraReagent = Triple("gem_sunstone", "Caldera Sunstone", 2),
        category = "Grand Gems",
    ),
    RuneEtchRecipeDef(
        id = "rune_grand_amethyst",
        name = "Grand Amethyst Archon",
        minRunecraft = 65.0,
        targetType = "armor",
        enchantment = ItemEnchantment(
            id = "grand_amethyst",
            suffix = "of the Amethyst Archon",
            label = "+6 DEF, +16 Arcane, +5% Speed · Proc: Mana Pulse",
            armorBonus = 6,
            magicBonus = 16,
            speedBonus = 0.05,
            durabilityBonus = 40,
            procId = "proc_archon_mana",
            procSummary = "22% when struck: Restore 14 MP & shock attacker",
        ),
        extraReagent = Triple("gem_amethyst", "Void Amethyst", 2),
        category = "Grand Gems",
    ),
    RuneEtchRecipeDef(
        id = "rune_grand_heartwood",
        name = "Grand Heartwood Bastion",
        minRunecraft = 58.0,
        targetType = "armor",
        enchantment = ItemEnchantment(
            id = "grand_heartwood",
            suffix = "of the Ironwood Bastion",
            label = "+9 DEF, +50 Durability · Proc: Living Bark Thorns",
            armorBonus = 9,
            durabilityBonus = 50,
            procId = "proc_heartwood_thorns",
            procSummary = "Reflects 16 thorns DMG & heals 5 HP when struck",
        ),
        extraReagent = Triple("gnarled_heartwood", "Gnarled Heartwood", 2),
        category = "Grand Gems",
    ),
)

val CRAFTING_SYNERGY_ITEM_TEMPLATES: Map<String, GameItem> = mapOf(
    // --- UNIVERSAL FISH FILLETS ---
    "fillet_fresh" to GameItem(
        id = "tpl_fillet_fresh", templateId = "fillet_fresh", name = "Fresh Fish Fillet",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 12,
        description = "Cleanly filleted Tier I–II fish cut ready for savory regional dishes and stews.",
    ),
    "fillet_choice" to GameItem(
        id = "tpl_fillet_choice", templateId = "fillet_choice", name = "Choice Marbled Fillet",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 28,
        description = "Rich Tier III–IV fillet prized for spiced coastal platters and Grand Hearth Feasts.",
    ),
    "fillet_apex" to GameItem(
        id = "tpl_fillet_apex", templateId = "fillet_apex", name = "Apex Leviathan Cut",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 65,
        description = "Exquisite Tier V trophy fish cut used in Sovereign Banquets and Archmage broths.",
    ),

    // --- REGIONAL FISH DISHES & GRAND HEARTH FEASTS (MEAL CHANNEL — STACKS WITH RESTED & ELIXIRS!) ---
    "meal_smoked_trout_platter" to GameItem(
        id = "tpl_meal_smoked_trout_platter", templateId = "meal_smoked_trout_platter", name = "Timberwatch Herb-Smoked Fillet",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 26,
        healHp = 34, healStam = 35, restoreFood = 72,
        buffKind = BuffKind.MEAL_SAVORY, buffDurationSec = 420, buffLabel = "Savory Meal",
        buffSummary = "+12% Weapon DMG · +18 Max HP · +15% Stam Regen (7m · Stacks w/ Rest & Elixir)",
        buffColor = "#f59e0b",
        description = "Fragrant smoked fish fillet seasoned with forest herbs. Meal buff stacks alongside Rested and Elixirs.",
    ),
    "meal_saltreach_seastew" to GameItem(
        id = "tpl_meal_saltreach_seastew", templateId = "meal_saltreach_seastew", name = "Saltreach Spiced Sea-Stew",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 44,
        healHp = 45, healMp = 38, restoreFood = 80, restoreWater = 55,
        buffKind = BuffKind.MEAL_ARCANE, buffDurationSec = 480, buffLabel = "Arcane Sea-Meal",
        buffSummary = "+18% Spell DMG · +30% MP Regen · +8% Crit (8m · Stacks w/ Rest & Elixir)",
        buffColor = "#38bdf8",
        description = "Choice fish fillets simmered with Moonleaf and sea-salt. Meal buff stacks cleanly with Rested and Elixirs.",
    ),
    "meal_accord_banquet" to GameItem(
        id = "tpl_meal_accord_banquet", templateId = "meal_accord_banquet", name = "Grand Accord Hearth Banquet",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 95,
        healHp = 75, healMp = 60, healStam = 60, restoreFood = 100, restoreWater = 70, restoreRest = 25,
        buffKind = BuffKind.MEAL_FEAST, buffDurationSec = 720, buffLabel = "Grand Hearth Feast",
        buffSummary = "+16% All DMG & Spell · +25 Max HP · +10% Crit · +20 lb Carry · +15% Climate Resist (12m)",
        buffColor = "#fde047",
        description = "Sumptuous hearth banquet of Choice Fish, Venison, and Amber Spice. Stacks cleanly with Rested and Elixirs!",
    ),
    "meal_leviathan_feast" to GameItem(
        id = "tpl_meal_leviathan_feast", templateId = "meal_leviathan_feast", name = "Sovereign Leviathan Roast",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 145,
        healHp = 100, healMp = 80, healStam = 80, restoreFood = 100, restoreWater = 85, restoreRest = 35,
        buffKind = BuffKind.MEAL_FEAST, buffDurationSec = 900, buffLabel = "Sovereign Feast",
        buffSummary = "+16% All DMG & Spell · +25 Max HP · +10% Crit · +20 lb Carry · +15% Climate Resist (15m)",
        buffColor = "#fde047",
        description = "Apex Leviathan feast baked over hearth embers with Dewdrop Pearl glaze. Lasts 15m and stacks with Rested & Elixirs.",
    ),

    // --- EXPANDED ALCHEMY: COMBAT ELIXIRS (ELIXIR CHANNEL) & UTILITY TONICS ---
    "elixir_keen_eye" to GameItem(
        id = "tpl_elixir_keen_eye", templateId = "elixir_keen_eye", name = "Assassin's Keen-Eye Elixir",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 58,
        healStam = 30,
        buffKind = BuffKind.ELIXIR_KEEN_EYE, buffDurationSec = 360, buffLabel = "Keen-Eye Elixir",
        buffSummary = "+15% Crit Chance · +12% Attack Speed · +10% Weapon DMG (6m)",
        buffColor = "#f43f5e",
        description = "Garnet-clarified combat elixir sharpening strike precision. Stacks cleanly alongside Meal and Rested buffs.",
    ),
    "elixir_archmage_surge" to GameItem(
        id = "tpl_elixir_archmage_surge", templateId = "elixir_archmage_surge", name = "Archmage's Surge Tonic",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 68,
        healMp = 45,
        buffKind = BuffKind.ELIXIR_ARCHMAGE, buffDurationSec = 360, buffLabel = "Archmage Surge",
        buffSummary = "+26% Spell Power · +40% MP Regen · -12% Spell Cooldown (6m)",
        buffColor = "#c084fc",
        description = "Sapphire-infused arcane draught elevating spellwork. Stacks cleanly alongside Meal and Rested buffs.",
    ),
    "elixir_ironbark_bulwark" to GameItem(
        id = "tpl_elixir_ironbark_bulwark", templateId = "elixir_ironbark_bulwark", name = "Ironbark Bulwark Draught",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 62,
        healHp = 35,
        buffKind = BuffKind.ELIXIR_IRONBARK, buffDurationSec = 360, buffLabel = "Ironbark Bulwark",
        buffSummary = "+12 Armor · +20 Max HP · 22% Thorns Reflect (6m)",
        buffColor = "#10b981",
        description = "Heartwood-bark elixir hardening skin against blades and reflecting damage back at attackers.",
    ),
    "elixir_berserk" to GameItem(
        id = "tpl_elixir_berserk", templateId = "elixir_berserk", name = "Frenzy Berserk Elixir",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 74,
        healStam = 45,
        buffKind = BuffKind.ELIXIR_BERSERK, buffDurationSec = 300, buffLabel = "Berserk Frenzy",
        buffSummary = "+24% Weapon DMG · +16% Attack Speed · +8% Crit · -6 Armor (5m)",
        buffColor = "#ef4444",
        description = "Volatile ruby-distilled battle draught trading defense for ferocious weapon fury. Stacks with Meals & Rested.",
    ),
    "tonic_prospector_fortune" to GameItem(
        id = "tpl_tonic_prospector_fortune", templateId = "tonic_prospector_fortune", name = "Prospector's Fortune Tonic",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 54,
        healStam = 25,
        buffKind = BuffKind.TONIC_PROSPECTOR, buffDurationSec = 420, buffLabel = "Prospector Fortune",
        buffSummary = "+30% Rare Gem & Curio Luck · +12% Move Speed · +15% Gathering XP (7m)",
        buffColor = "#fde047",
        description = "Amber-distilled utility tonic favored by miners, herbalists, and treasure seekers.",
    ),
    "tonic_weather_balm" to GameItem(
        id = "tpl_tonic_weather_balm", templateId = "tonic_weather_balm", name = "Tempest-Proof Weather Balm",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 48,
        restoreWater = 25,
        buffKind = BuffKind.TONIC_WEATHER_BALM, buffDurationSec = 420, buffLabel = "Weather Balm",
        buffSummary = "+40% Cold, Heat & Rain Insulation · Clears Exposure (7m)",
        buffColor = "#38bdf8",
        description = "Waxed herbal salve shielding travelers from Ironcrag blizzards, coastal storms, and Caldera heat.",
    ),

    // --- THROWABLE ALCHEMICAL BOMBS ---
    "bomb_cinderblast" to GameItem(
        id = "tpl_bomb_cinderblast", templateId = "bomb_cinderblast", name = "Cinderblast Flask",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 32,
        description = "Throwable Combat Bomb: 38 Fire AoE DMG + Burn. Throw from Pack or Combat Belt!",
    ),
    "bomb_rimeshatter" to GameItem(
        id = "tpl_bomb_rimeshatter", templateId = "bomb_rimeshatter", name = "Rime-Shatter Flask",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 36,
        description = "Throwable Combat Bomb: 32 Frost AoE DMG + Armor Sunder. Throw from Pack or Combat Belt!",
    ),
    "bomb_blightcloud" to GameItem(
        id = "tpl_bomb_blightcloud", templateId = "bomb_blightcloud", name = "Blight-Cloud Vial",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 34,
        description = "Throwable Combat Bomb: 28 Venom AoE DMG + Heavy Poison DoT. Throw from Pack or Combat Belt!",
    ),
    "bomb_aethershock" to GameItem(
        id = "tpl_bomb_aethershock", templateId = "bomb_aethershock", name = "Aether-Shock Flask",
        category = ItemCategory.CONSUMABLE, stackable = true, quantity = 1, baseValue = 48,
        description = "Throwable Combat Bomb: 46 Arcane AoE DMG + Stagger (+40% vs Undead). Throw from Pack or Combat Belt!",
    ),

    // --- 5 REALM BOSS TROPHIES ---
    "trophy_elderwood_antler" to GameItem(
        id = "tpl_trophy_elderwood_antler", templateId = "trophy_elderwood_antler", name = "Elderwood Antler Crown",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 160,
        description = "Boss Trophy from Whispering Woods guardians. Unlocks the Warden of the Woods set at the Forge.",
    ),
    "trophy_abyssal_tidescale" to GameItem(
        id = "tpl_trophy_abyssal_tidescale", templateId = "trophy_abyssal_tidescale", name = "Abyssal Tide-Scale",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 190,
        description = "Boss Trophy from Sunlit Coast guardians. Unlocks the Tidebreaker Corsair set at the Forge.",
    ),
    "trophy_ironcrag_core" to GameItem(
        id = "tpl_trophy_ironcrag_core", templateId = "trophy_ironcrag_core", name = "Ironcrag Runed Core",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 230,
        description = "Boss Trophy from Ironcrag Highlands guardians. Unlocks the Ironcrag Juggernaut set at the Forge.",
    ),
    "trophy_cinderheart_gland" to GameItem(
        id = "tpl_trophy_cinderheart_gland", templateId = "trophy_cinderheart_gland", name = "Cinderheart Magma Gland",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 270,
        description = "Boss Trophy from Obsidian Caldera guardians. Unlocks the Cinderlord Sovereign set at the Forge.",
    ),
    "trophy_palecrown_shard" to GameItem(
        id = "tpl_trophy_palecrown_shard", templateId = "trophy_palecrown_shard", name = "Pale Crown Phylactery Shard",
        category = ItemCategory.RESOURCE, stackable = true, quantity = 1, baseValue = 300,
        description = "Boss Trophy from Haunted Ruins sovereigns. Unlocks the Pale Crown Arcanist set at the Forge.",
    ),
)

val CRAFTING_SYNERGY_ITEM_WEIGHTS: Map<String, Double> = mapOf(
    "fillet_fresh" to 0.35,
    "fillet_choice" to 0.45,
    "fillet_apex" to 0.65,
    "meal_smoked_trout_platter" to 0.6,
    "meal_saltreach_seastew" to 0.75,
    "meal_accord_banquet" to 1.1,
    "meal_leviathan_feast" to 1.2,
    "elixir_keen_eye" to 0.4,
    "elixir_archmage_surge" to 0.4,
    "elixir_ironbark_bulwark" to 0.45,
    "elixir_berserk" to 0.45,
    "tonic_prospector_fortune" to 0.4,
    "tonic_weather_balm" to 0.35,
    "bomb_cinderblast" to 0.5,
    "bomb_rimeshatter" to 0.5,
    "bomb_blightcloud" to 0.45,
    "bomb_aethershock" to 0.5,
    "trophy_elderwood_antler" to 1.2,
    "trophy_abyssal_tidescale" to 1.2,
    "trophy_ironcrag_core" to 1.8,
    "trophy_cinderheart_gland" to 1.4,
    "trophy_palecrown_shard" to 0.8,
)

val CRAFTING_SYNERGY_RECIPES: List<FieldCraftRecipeDef> = listOf(
    // --- REGIONAL FISH DISHES & GRAND HEARTH FEASTS ---
    FieldCraftRecipeDef(
        "craft_meal_smoked_trout", "Timberwatch Herb-Smoked Fillet", "Cooking", "meal_smoked_trout_platter", 2, SkillId.COOKING, 5.0, 0.75,
        listOf(Triple("fillet_fresh", "Fresh Fish Fillet", 2), Triple("arcane_herb", "Moonleaf Herb", 1)),
        "Savory Meal (+12% DMG, +18 Max HP, +15% Stam Regen for 7m). Stacks with Rested & Elixirs.",
    ),
    FieldCraftRecipeDef(
        "craft_meal_saltreach_seastew", "Saltreach Spiced Sea-Stew", "Cooking", "meal_saltreach_seastew", 2, SkillId.COOKING, 22.0, 1.05,
        listOf(Triple("fillet_choice", "Choice Marbled Fillet", 2), Triple("spring_waterskin", "Spring Waterskin", 1), Triple("arcane_herb", "Moonleaf Herb", 1)),
        "Arcane Sea-Meal (+18% Spell DMG, +30% MP Regen, +8% Crit for 8m). Stacks with Rested & Elixirs.",
    ),
    FieldCraftRecipeDef(
        "craft_feast_accord_banquet", "Grand Accord Hearth Banquet", "Grand Feasts", "meal_accord_banquet", 2, SkillId.COOKING, 38.0, 1.55,
        listOf(
            Triple("fillet_choice", "Choice Marbled Fillet", 2),
            Triple("roasted_venison", "Roasted Venison", 2),
            Triple("amber_resin", "Golden Amber Resin", 1),
        ),
        "12m Grand Feast: +16% All DMG/Spell, +25 Max HP, +10% Crit, +20 lb Carry & +15% Climate Resist.",
    ),
    FieldCraftRecipeDef(
        "craft_feast_leviathan_roast", "Sovereign Leviathan Roast", "Grand Feasts", "meal_leviathan_feast", 2, SkillId.COOKING, 55.0, 2.0,
        listOf(
            Triple("fillet_apex", "Apex Leviathan Cut", 1),
            Triple("dewdrop_pearl", "Dewdrop Pearl", 1),
            Triple("arcane_herb", "Moonleaf Herb", 2),
        ),
        "15m Sovereign Feast: Full Food/HP/MP + Grand Feast bonuses. Stacks cleanly with Rested & Elixirs.",
    ),

    // --- EXPANDED ALCHEMY: COMBAT ELIXIRS & UTILITY TONICS ---
    FieldCraftRecipeDef(
        "craft_elixir_keen_eye", "Assassin's Keen-Eye Elixir", "Alchemy", "elixir_keen_eye", 2, SkillId.ALCHEMY, 20.0, 1.05,
        listOf(Triple("gem_garnet", "Rough Garnet", 1), Triple("arcane_herb", "Moonleaf Herb", 2)),
        "6m Combat Elixir: +15% Crit, +12% Attack Speed & +10% Weapon DMG. Stacks with Meals & Rested.",
    ),
    FieldCraftRecipeDef(
        "craft_elixir_archmage", "Archmage's Surge Tonic", "Alchemy", "elixir_archmage_surge", 2, SkillId.ALCHEMY, 32.0, 1.25,
        listOf(Triple("gem_sapphire", "Star Sapphire", 1), Triple("fey_dust", "Luminous Fey-Pollen", 1), Triple("arcane_herb", "Moonleaf Herb", 1)),
        "6m Combat Elixir: +26% Spell Power, +40% MP Regen & -12% Spell Cooldown.",
    ),
    FieldCraftRecipeDef(
        "craft_elixir_ironbark", "Ironbark Bulwark Draught", "Alchemy", "elixir_ironbark_bulwark", 2, SkillId.ALCHEMY, 28.0, 1.15,
        listOf(Triple("gnarled_heartwood", "Gnarled Heartwood", 1), Triple("arcane_herb", "Moonleaf Herb", 2)),
        "6m Combat Elixir: +12 Armor, +20 Max HP & 22% Thorns damage reflection.",
    ),
    FieldCraftRecipeDef(
        "craft_elixir_berserk", "Frenzy Berserk Elixir", "Alchemy", "elixir_berserk", 2, SkillId.ALCHEMY, 36.0, 1.30,
        listOf(Triple("gem_ruby", "Blood Ruby", 1), Triple("arcane_herb", "Moonleaf Herb", 2), Triple("spider_venom", "Venomous Fang Sac", 1)),
        "5m Combat Elixir: +24% Weapon DMG, +16% Attack Speed, +8% Crit (-6 Armor). Stacks with Meals & Rested.",
    ),
    FieldCraftRecipeDef(
        "craft_tonic_prospector", "Prospector's Fortune Tonic", "Alchemy", "tonic_prospector_fortune", 2, SkillId.ALCHEMY, 18.0, 0.95,
        listOf(Triple("amber_resin", "Golden Amber Resin", 1), Triple("wild_berries", "Wild Berries", 2)),
        "7m Utility Tonic: +30% Rare Gem & Curio Luck, +12% Move Speed & +15% Gathering XP.",
    ),
    FieldCraftRecipeDef(
        "craft_tonic_weather_balm", "Tempest-Proof Weather Balm", "Alchemy", "tonic_weather_balm", 2, SkillId.ALCHEMY, 14.0, 0.85,
        listOf(Triple("lantern_oil", "Refined Lantern Oil", 1), Triple("arcane_herb", "Moonleaf Herb", 2)),
        "7m Utility Salve: +40% Cold, Heat & Rain Insulation & instantly dries/warms exposure.",
    ),

    // --- GEM-INFUSED BLADE OILS (HIGH-YIELD BATCHES USING RARE GEMS) ---
    FieldCraftRecipeDef(
        "craft_oil_fire_gem", "Sunstone Scorch Oil (Batch x4)", "Blade Oils", "oil_fire", 4, SkillId.ALCHEMY, 30.0, 1.25,
        listOf(Triple("gem_sunstone", "Caldera Sunstone", 1), Triple("arcane_herb", "Moonleaf Herb", 1)),
        "Distill 4 potent phials of Cinder-Flame Blade Oil using crushed Caldera Sunstone.",
    ),
    FieldCraftRecipeDef(
        "craft_oil_venom_resin", "Amber-Sap Viper Oil (Batch x4)", "Blade Oils", "oil_venom", 4, SkillId.ALCHEMY, 24.0, 1.15,
        listOf(Triple("amber_resin", "Golden Amber Resin", 1), Triple("spider_venom", "Venomous Fang Sac", 1)),
        "Distill 4 sticky phials of Viper-Venom Blade Oil suspended in Golden Amber Resin.",
    ),
    FieldCraftRecipeDef(
        "craft_oil_silver_amethyst", "Void-Amethyst Bane Oil (Batch x4)", "Blade Oils", "oil_silver", 4, SkillId.ALCHEMY, 36.0, 1.35,
        listOf(Triple("gem_amethyst", "Void Amethyst", 1), Triple("ectoplasm", "Spectral Ectoplasm", 1)),
        "Distill 4 phials of Silvered Bane Oil supercharged with Void Amethyst dust.",
    ),

    // --- THROWABLE ALCHEMICAL BOMBS ---
    FieldCraftRecipeDef(
        "craft_bomb_cinderblast", "Cinderblast Flask", "Alchemical Bombs", "bomb_cinderblast", 3, SkillId.ALCHEMY, 10.0, 0.85,
        listOf(Triple("coal", "Forge Coal", 2), Triple("lantern_oil", "Refined Lantern Oil", 1)),
        "Craft 3 throwable fire bombs (38 Fire AoE DMG + Burn). Throw in combat via Belt or Pack!",
    ),
    FieldCraftRecipeDef(
        "craft_bomb_rimeshatter", "Rime-Shatter Flask", "Alchemical Bombs", "bomb_rimeshatter", 3, SkillId.ALCHEMY, 18.0, 0.95,
        listOf(Triple("iron_ore", "Iron Ore", 2), Triple("arcane_herb", "Moonleaf Herb", 2)),
        "Craft 3 throwable frost bombs (32 Frost AoE DMG + Armor Sunder).",
    ),
    FieldCraftRecipeDef(
        "craft_bomb_blightcloud", "Blight-Cloud Vial", "Alchemical Bombs", "bomb_blightcloud", 3, SkillId.ALCHEMY, 22.0, 1.0,
        listOf(Triple("spider_venom", "Venomous Fang Sac", 1), Triple("arcane_herb", "Moonleaf Herb", 2)),
        "Craft 3 throwable toxin vials (28 Venom AoE DMG + Heavy Poison cloud).",
    ),
    FieldCraftRecipeDef(
        "craft_bomb_aethershock", "Aether-Shock Flask", "Alchemical Bombs", "bomb_aethershock", 3, SkillId.ALCHEMY, 35.0, 1.3,
        listOf(Triple("fey_dust", "Luminous Fey-Pollen", 1), Triple("ectoplasm", "Spectral Ectoplasm", 1), Triple("copper_ore", "Copper Ore", 1)),
        "Craft 3 throwable arcane bombs (46 Arcane AoE DMG + Stagger, +40% vs Undead).",
    ),
)
