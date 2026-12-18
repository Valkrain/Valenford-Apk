package com.example.game.engine

import com.example.game.data.*
import com.example.game.model.*
import kotlin.math.max
import kotlin.math.roundToInt

enum class CraftingStationKind(
    val label: String,
    val shortLabel: String,
    val colorHex: String,
) {
    ANVIL("Blacksmith Anvil", "Anvil", "#FB923C"),
    COOKING_HEARTH("Cooking Hearth", "Hearth", "#F59E0B"),
    CAMPFIRE("Campfire", "Campfire", "#F97316"),
    ALCHEMY_TABLE("Alchemy Table", "Alchemy Table", "#A855F7"),
    WORKBENCH("Workshop Bench", "Workbench", "#38BDF8"),
}

enum class CraftAccessTier(val label: String) {
    WILD_BASIC("Field Essential (Lv 0+)"),
    WILD_MID("Mid-Tier Fieldcraft (Lv 20+)"),
    STATION_ONLY("Crafting Station Required"),
}

data class CraftingStationContext(
    val hasAnvil: Boolean = false,
    val hasCookingHearth: Boolean = false,
    val hasCampfire: Boolean = false,
    val hasAlchemyTable: Boolean = false,
    val hasWorkbench: Boolean = false,
    val nearBankAccess: Boolean = false,
) {
    val activeStations: Set<CraftingStationKind>
        get() = buildSet {
            if (hasAnvil) add(CraftingStationKind.ANVIL)
            if (hasCookingHearth) add(CraftingStationKind.COOKING_HEARTH)
            if (hasCampfire) add(CraftingStationKind.CAMPFIRE)
            if (hasAlchemyTable) add(CraftingStationKind.ALCHEMY_TABLE)
            if (hasWorkbench) add(CraftingStationKind.WORKBENCH)
        }

    val hasAnyStation: Boolean
        get() = hasAnvil || hasCookingHearth || hasCampfire || hasAlchemyTable || hasWorkbench

    val hasFullStation: Boolean
        get() = hasAnvil || hasCookingHearth || hasAlchemyTable || hasWorkbench

    fun withHouseStation(station: HouseStationKind?): CraftingStationContext = when (station) {
        HouseStationKind.COOKING_HEARTH -> copy(hasCookingHearth = true, nearBankAccess = true)
        HouseStationKind.ALCHEMY_TABLE -> copy(hasAlchemyTable = true, nearBankAccess = true)
        HouseStationKind.CRAFTING_BENCH -> copy(hasWorkbench = true, nearBankAccess = true)
        null -> this
    }

    fun matchesAny(required: Set<CraftingStationKind>): Boolean =
        required.isEmpty() || required.any { it in activeStations }

    fun stationSummaryText(): String {
        val names = activeStations.map { it.shortLabel }
        return if (names.isEmpty()) "Wilderness (No Station)" else names.joinToString(" + ")
    }

    fun bannerHeadline(player: PlayerState): String {
        val stations = activeStations
        return when {
            hasFullStation -> stations.joinToString(" · ") { it.label }
            hasCampfire -> "Campfire Lit · Camp Cooking & Survival Food"
            hasAnyWildMidUnlocked(player) -> "Wilderness · Mid-Tier Fieldcraft (Lv 20+)"
            else -> "Wilderness · Basic Essentials Only (Lv 0–19)"
        }
    }

    fun bannerSubtext(): String {
        return when {
            nearBankAccess -> "Linked to Guild Bank stash"
            hasCampfire -> "Portable Campfire (Pack materials · No Bank link)"
            else -> "Field Pack materials only · Visit a station for full crafting"
        }
    }
}

private fun hasAnyWildMidUnlocked(player: PlayerState): Boolean {
    val fieldSkills = listOf(
        SkillId.ALCHEMY,
        SkillId.MAGERY,
        SkillId.ARCHERY,
        SkillId.TINKERING,
        SkillId.TAILORING,
        SkillId.TAMING,
        SkillId.FISHING,
        SkillId.CARTOGRAPHY,
        SkillId.SUBTERFUGE,
        SkillId.RUNECRAFT,
    )
    return fieldSkills.any { (player.skills[it] ?: 0.0) >= 20.0 }
}

data class FieldCraftAccessRule(
    val tier: CraftAccessTier,
    val allowedStations: Set<CraftingStationKind>,
) {
    val stationRequirementLabel: String
        get() = when {
            tier == CraftAccessTier.WILD_BASIC -> "Anywhere (Lv 0+ Fieldcraft)"
            tier == CraftAccessTier.WILD_MID -> {
                val st = formatStationsLabel(allowedStations)
                if (st.isEmpty()) "Skill Lv 20+ in Wild" else "$st (or Skill Lv 20+ in Wild)"
            }
            else -> formatStationsLabel(allowedStations).ifEmpty { "Crafting Station" }
        }
}

fun formatStationsLabel(stations: Set<CraftingStationKind>): String =
    stations.joinToString(" or ") { it.shortLabel }

private val STATION_ANVIL = setOf(CraftingStationKind.ANVIL)
private val STATION_BENCH = setOf(CraftingStationKind.WORKBENCH)
private val STATION_ALCHEMY = setOf(CraftingStationKind.ALCHEMY_TABLE)
private val STATION_HEARTH = setOf(CraftingStationKind.COOKING_HEARTH)
private val STATION_COOK_ANY = setOf(CraftingStationKind.COOKING_HEARTH, CraftingStationKind.CAMPFIRE)
private val STATION_ALCHEMY_OR_HEARTH = setOf(CraftingStationKind.ALCHEMY_TABLE, CraftingStationKind.COOKING_HEARTH)
private val STATION_ANVIL_OR_BENCH = setOf(CraftingStationKind.ANVIL, CraftingStationKind.WORKBENCH)
private val STATION_ANVIL_OR_ALCHEMY = setOf(CraftingStationKind.ANVIL, CraftingStationKind.ALCHEMY_TABLE)
private val STATION_BENCH_OR_ALCHEMY = setOf(CraftingStationKind.WORKBENCH, CraftingStationKind.ALCHEMY_TABLE)
private val STATION_ALL_HEAVY = setOf(
    CraftingStationKind.ANVIL,
    CraftingStationKind.WORKBENCH,
    CraftingStationKind.ALCHEMY_TABLE,
)

private val FIELD_CRAFT_ACCESS_RULES: Map<String, FieldCraftAccessRule> = mapOf(
    // --- WILD_BASIC (Lv 0+ anywhere; stations also add +15% XP when matching) ---
    "craft_bandage" to FieldCraftAccessRule(CraftAccessTier.WILD_BASIC, STATION_BENCH),
    "craft_waterskin" to FieldCraftAccessRule(CraftAccessTier.WILD_BASIC, STATION_BENCH),
    "craft_rations" to FieldCraftAccessRule(CraftAccessTier.WILD_BASIC, STATION_COOK_ANY + STATION_BENCH),
    "craft_campfire_kit" to FieldCraftAccessRule(CraftAccessTier.WILD_BASIC, STATION_BENCH),
    "craft_taming_treat" to FieldCraftAccessRule(CraftAccessTier.WILD_BASIC, STATION_COOK_ANY + STATION_BENCH),
    "craft_fish_oil_treat" to FieldCraftAccessRule(CraftAccessTier.WILD_BASIC, STATION_COOK_ANY + STATION_BENCH),
    "craft_bait_grub" to FieldCraftAccessRule(CraftAccessTier.WILD_BASIC, STATION_BENCH),
    "craft_repair_kit" to FieldCraftAccessRule(CraftAccessTier.WILD_BASIC, STATION_ANVIL_OR_BENCH),
    "craft_waystone_charge" to FieldCraftAccessRule(CraftAccessTier.WILD_BASIC, STATION_ALCHEMY + CraftingStationKind.ANVIL),
    "craft_guild_survey_chart" to FieldCraftAccessRule(CraftAccessTier.WILD_BASIC, STATION_BENCH),
    // Trash Salvage
    "salvage_soggy_boot" to FieldCraftAccessRule(CraftAccessTier.WILD_BASIC, STATION_BENCH),
    "salvage_rusty_tin" to FieldCraftAccessRule(CraftAccessTier.WILD_BASIC, STATION_ANVIL_OR_BENCH),
    "salvage_driftwood" to FieldCraftAccessRule(CraftAccessTier.WILD_BASIC, STATION_BENCH),
    "salvage_tangled_net" to FieldCraftAccessRule(CraftAccessTier.WILD_BASIC, STATION_BENCH),
    "salvage_bent_hook" to FieldCraftAccessRule(CraftAccessTier.WILD_BASIC, STATION_ANVIL_OR_BENCH),
    "salvage_cracked_lantern" to FieldCraftAccessRule(CraftAccessTier.WILD_BASIC, STATION_BENCH),
    "salvage_kelp_bundle" to FieldCraftAccessRule(CraftAccessTier.WILD_BASIC, STATION_BENCH),
    "salvage_split_oar" to FieldCraftAccessRule(CraftAccessTier.WILD_BASIC, STATION_COOK_ANY + CraftingStationKind.ANVIL),

    // --- WILD_MID (Station immediately at minSkill, OR Skill Lv 20+ outdoors) ---
    "craft_healing_potion" to FieldCraftAccessRule(CraftAccessTier.WILD_MID, STATION_ALCHEMY),
    "craft_mana_potion" to FieldCraftAccessRule(CraftAccessTier.WILD_MID, STATION_ALCHEMY),
    "craft_fire_ward" to FieldCraftAccessRule(CraftAccessTier.WILD_MID, STATION_ALCHEMY),
    "craft_frost_skin" to FieldCraftAccessRule(CraftAccessTier.WILD_MID, STATION_ALCHEMY),
    "craft_stamina_surge" to FieldCraftAccessRule(CraftAccessTier.WILD_MID, STATION_ALCHEMY),
    "craft_venom_edge" to FieldCraftAccessRule(CraftAccessTier.WILD_MID, STATION_ALCHEMY),
    "craft_brew_verdant" to FieldCraftAccessRule(CraftAccessTier.WILD_MID, STATION_ALCHEMY),
    "craft_tonic_weather_balm" to FieldCraftAccessRule(CraftAccessTier.WILD_MID, STATION_ALCHEMY),
    "craft_oil_fire" to FieldCraftAccessRule(CraftAccessTier.WILD_MID, STATION_ALCHEMY),
    "craft_oil_frost" to FieldCraftAccessRule(CraftAccessTier.WILD_MID, STATION_ALCHEMY),
    "craft_oil_venom" to FieldCraftAccessRule(CraftAccessTier.WILD_MID, STATION_ALCHEMY),
    "craft_oil_silver" to FieldCraftAccessRule(CraftAccessTier.WILD_MID, STATION_ALCHEMY),
    "craft_copper_arrows" to FieldCraftAccessRule(CraftAccessTier.WILD_MID, STATION_ANVIL_OR_BENCH),
    "craft_iron_arrows" to FieldCraftAccessRule(CraftAccessTier.WILD_MID, STATION_ANVIL_OR_BENCH),
    "craft_arrow_fire" to FieldCraftAccessRule(CraftAccessTier.WILD_MID, STATION_BENCH),
    "craft_arrow_frost" to FieldCraftAccessRule(CraftAccessTier.WILD_MID, STATION_BENCH),
    "craft_arrow_venom" to FieldCraftAccessRule(CraftAccessTier.WILD_MID, STATION_BENCH),
    "craft_lockpicks" to FieldCraftAccessRule(CraftAccessTier.WILD_MID, STATION_ANVIL_OR_BENCH),
    "craft_rogue_lockpicks" to FieldCraftAccessRule(CraftAccessTier.WILD_MID, STATION_ANVIL_OR_BENCH),
    "craft_lantern_oil" to FieldCraftAccessRule(CraftAccessTier.WILD_MID, STATION_BENCH_OR_ALCHEMY),
    "craft_camp_bedroll" to FieldCraftAccessRule(CraftAccessTier.WILD_MID, STATION_BENCH),
    "craft_camp_brazier_kit" to FieldCraftAccessRule(CraftAccessTier.WILD_MID, STATION_ANVIL_OR_BENCH),
    "craft_saddlebag" to FieldCraftAccessRule(CraftAccessTier.WILD_MID, STATION_BENCH),
    "craft_lure_cricket" to FieldCraftAccessRule(CraftAccessTier.WILD_MID, STATION_BENCH),
    "craft_lure_copper" to FieldCraftAccessRule(CraftAccessTier.WILD_MID, STATION_BENCH),
    "craft_lure_sardine" to FieldCraftAccessRule(CraftAccessTier.WILD_MID, STATION_BENCH),
    "craft_lure_magnet" to FieldCraftAccessRule(CraftAccessTier.WILD_MID, STATION_ANVIL_OR_BENCH),
    "craft_silken_snare" to FieldCraftAccessRule(CraftAccessTier.WILD_MID, STATION_BENCH),
    "craft_rune_tether" to FieldCraftAccessRule(CraftAccessTier.WILD_MID, STATION_BENCH_OR_ALCHEMY),
    "craft_riddle_scroll_draft" to FieldCraftAccessRule(CraftAccessTier.WILD_MID, STATION_BENCH),
    "craft_smoke_pellet" to FieldCraftAccessRule(CraftAccessTier.WILD_MID, STATION_BENCH_OR_ALCHEMY),
    "craft_runestone" to FieldCraftAccessRule(CraftAccessTier.WILD_MID, STATION_ALL_HEAVY),
    "craft_ironbark_repair_kit" to FieldCraftAccessRule(CraftAccessTier.WILD_MID, STATION_ANVIL_OR_BENCH),

    // --- CAMPFIRE & COOKING HEARTH DISHES (Campfire unlocks Cooking & basic Survival food <= Lv 25) ---
    "craft_seared_fillet" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_COOK_ANY),
    "craft_harbor_chowder" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_COOK_ANY),
    "craft_cooked_steak_herb" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_COOK_ANY),
    "craft_cooked_sunfish_fillet" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_COOK_ANY),
    "craft_spiced_moonbass" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_COOK_ANY),
    "craft_meal_smoked_trout" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_COOK_ANY),
    "craft_meal_saltreach_seastew" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_COOK_ANY),
    "craft_valenford_pie" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_COOK_ANY),
    "craft_elderwood_stew" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_COOK_ANY),
    "craft_ironcrag_stout" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_COOK_ANY),
    "craft_sunlit_bisque" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_COOK_ANY),

    // --- GRAND FEASTS & HIGH COOKING (Cooking Hearth only, not Campfire) ---
    "craft_caldera_chili" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_HEARTH),
    "craft_angler_crown_chowder" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_HEARTH),
    "craft_feast_accord_banquet" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_HEARTH),
    "craft_feast_leviathan_roast" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_HEARTH),
    "craft_ruins_nectar" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ALCHEMY_OR_HEARTH),

    // --- TOP-TIER ALCHEMY, ELIXIRS, GEM OILS & BOMBS (Alchemy Table) ---
    "craft_moonscale_elixir" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ALCHEMY),
    "craft_treasure_luck" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ALCHEMY),
    "craft_elixir_keen_eye" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ALCHEMY),
    "craft_elixir_archmage" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ALCHEMY),
    "craft_elixir_ironbark" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ALCHEMY),
    "craft_elixir_berserk" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ALCHEMY),
    "craft_tonic_prospector" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ALCHEMY),
    "craft_tonic_frostbloom" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ALCHEMY),
    "craft_draught_embercap" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ALCHEMY),
    "craft_elixir_astral_lotus" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ALCHEMY),
    "craft_oil_fire_gem" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ALCHEMY),
    "craft_oil_venom_resin" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ALCHEMY),
    "craft_oil_silver_amethyst" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ALCHEMY),
    "craft_bomb_cinderblast" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ALCHEMY),
    "craft_bomb_rimeshatter" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ALCHEMY),
    "craft_bomb_blightcloud" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ALCHEMY),
    "craft_bomb_aethershock" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ALCHEMY),

    // --- HIGH TAMING, FISHING LURES & ANGLER GEAR ---
    "craft_ember_lure" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_BENCH_OR_ALCHEMY),
    "craft_soul_seal" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ANVIL_OR_ALCHEMY),
    "craft_lure_cinder" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_BENCH),
    "craft_lure_fey" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_BENCH_OR_ALCHEMY),
    "craft_lure_mithril" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ANVIL_OR_BENCH),
    "craft_lure_siren" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_BENCH_OR_ALCHEMY),
    "craft_lure_astral" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ANVIL_OR_BENCH),
    "craft_rod_oak" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_BENCH),
    "craft_rod_copper" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ANVIL_OR_BENCH),
    "craft_rod_yew" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_BENCH),
    "craft_rod_steel" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ANVIL_OR_BENCH),
    "craft_rod_mithril" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ANVIL_OR_BENCH),
    "craft_rod_astral" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ANVIL_OR_BENCH),
    "craft_angler_straw_hat" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_BENCH),
    "craft_angler_oilskin_hat" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_BENCH),
    "craft_angler_bicorne" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_BENCH),
    "craft_angler_marsh_waders" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_BENCH),
    "craft_angler_river_boots" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ANVIL_OR_BENCH),
    "craft_angler_bobber_charm" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_BENCH),
    "craft_angler_seaglass" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_BENCH),

    // --- TOP-TIER ARCHERY, TAILORING, ARTIFICE, TOOLS, CARTOGRAPHY & DEEDS ---
    "craft_mithril_arrows" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ANVIL_OR_BENCH),
    "craft_arrow_silver" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ANVIL_OR_BENCH),
    "craft_elderwood_arrows" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ANVIL_OR_BENCH),
    "craft_camp_tent" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_BENCH),
    "craft_lining_shadowweave" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_BENCH),
    "craft_lining_stormpelt" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_BENCH),
    "craft_lining_runesilk" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_BENCH_OR_ALCHEMY),
    "craft_artificer_ward" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ANVIL_OR_BENCH),
    "craft_construct_automaton" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ANVIL_OR_BENCH),
    "craft_star_runestone" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ANVIL_OR_ALCHEMY),
    "craft_dungeon_chart_draft" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_BENCH),
    "craft_carto_compass" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ANVIL_OR_BENCH),
    "craft_carto_cloak" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_BENCH),
    "craft_carto_spyglass" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ANVIL_OR_BENCH),
    "craft_carto_boots" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ANVIL_OR_BENCH),
    "craft_carto_coat" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_BENCH),
    "craft_carto_signet" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ANVIL_OR_BENCH),
    "craft_homestead_deed" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ANVIL_OR_BENCH),
    "craft_forged_watch_writ" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_BENCH_OR_ALCHEMY),

    // --- GATHERING TOOLS ---
    "craft_pickaxe_copper" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ANVIL),
    "craft_pickaxe_iron" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ANVIL),
    "craft_pickaxe_steel" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ANVIL),
    "craft_pickaxe_mithril" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ANVIL),
    "craft_pickaxe_obsidian" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ANVIL),
    "craft_hatchet_copper" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ANVIL),
    "craft_hatchet_iron" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ANVIL),
    "craft_hatchet_steel" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ANVIL),
    "craft_hatchet_mithril" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ANVIL),
    "craft_hatchet_obsidian" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ANVIL),
    "craft_sickle_copper" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ANVIL_OR_BENCH),
    "craft_sickle_iron" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ANVIL_OR_BENCH),
    "craft_sickle_steel" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ANVIL_OR_BENCH),
    "craft_sickle_mithril" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ANVIL_OR_BENCH),
    "craft_sickle_obsidian" to FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, STATION_ANVIL_OR_BENCH),
)

fun getFieldCraftAccessRule(recipe: FieldCraftRecipeDef): FieldCraftAccessRule {
    FIELD_CRAFT_ACCESS_RULES[recipe.id]?.let { return it }
    val inferredStations = when {
        recipe.categoryLabel in setOf("Cooking", "Grand Feasts", "Angler Fare", "Regional Fare") -> {
            if (recipe.minSkill <= 25.0 && recipe.categoryLabel != "Grand Feasts") STATION_COOK_ANY else STATION_HEARTH
        }
        recipe.skillUsed == SkillId.COOKING -> if (recipe.minSkill <= 25.0) STATION_COOK_ANY else STATION_HEARTH
        recipe.skillUsed == SkillId.ALCHEMY || recipe.categoryLabel in setOf("Alchemy", "Blade Oils", "Alchemical Bombs") -> STATION_ALCHEMY
        recipe.skillUsed == SkillId.BLACKSMITHING -> STATION_ANVIL
        else -> STATION_BENCH
    }
    return FieldCraftAccessRule(CraftAccessTier.STATION_ONLY, inferredStations)
}

data class CraftEligibility(
    val allowed: Boolean,
    val stationMet: Boolean,
    val wildMet: Boolean,
    val skillMet: Boolean,
    val denialReason: String? = null,
)

fun getFieldCraftEligibility(
    recipe: FieldCraftRecipeDef,
    player: PlayerState,
    ctx: CraftingStationContext,
): CraftEligibility {
    val rule = getFieldCraftAccessRule(recipe)
    val sk = player.skills[recipe.skillUsed] ?: 0.0
    val blueprintUnlocked = recipe.id in player.unlockedCartographerRecipes
    val baseSkillMet = sk >= recipe.minSkill || blueprintUnlocked
    val stationMatched = ctx.matchesAny(rule.allowedStations)

    return when (rule.tier) {
        CraftAccessTier.WILD_BASIC -> CraftEligibility(
            allowed = baseSkillMet,
            stationMet = true,
            wildMet = baseSkillMet,
            skillMet = baseSkillMet,
            denialReason = if (baseSkillMet) null else "Requires ${getSkillDisplayName(recipe.skillUsed)} ${recipe.minSkill.toInt()}.",
        )
        CraftAccessTier.WILD_MID -> {
            val wildReq = max(20.0, recipe.minSkill)
            val wildUnlocked = sk >= wildReq
            val allowed = (stationMatched && baseSkillMet) || wildUnlocked
            val reason = when {
                allowed -> null
                !stationMatched && !wildUnlocked ->
                    "Requires ${formatStationsLabel(rule.allowedStations)} (or ${getSkillDisplayName(recipe.skillUsed)} ${wildReq.toInt()}+ for field crafting)."
                !baseSkillMet ->
                    "Requires ${getSkillDisplayName(recipe.skillUsed)} ${recipe.minSkill.toInt()}."
                else -> "Requires ${formatStationsLabel(rule.allowedStations)}."
            }
            CraftEligibility(
                allowed = allowed,
                stationMet = stationMatched,
                wildMet = wildUnlocked,
                skillMet = baseSkillMet,
                denialReason = reason,
            )
        }
        CraftAccessTier.STATION_ONLY -> {
            val allowed = stationMatched && baseSkillMet
            val reason = when {
                allowed -> null
                !stationMatched -> "Requires ${formatStationsLabel(rule.allowedStations)} nearby for ${recipe.name}."
                else -> "Requires ${getSkillDisplayName(recipe.skillUsed)} ${recipe.minSkill.toInt()} for ${recipe.name}."
            }
            CraftEligibility(
                allowed = allowed,
                stationMet = stationMatched,
                wildMet = false,
                skillMet = baseSkillMet,
                denialReason = reason,
            )
        }
    }
}

fun isFieldCraftVisibleInTab(
    recipe: FieldCraftRecipeDef,
    player: PlayerState,
    ctx: CraftingStationContext,
): Boolean = getFieldCraftEligibility(recipe, player, ctx).allowed

// --- Heavy Tab & Station Requirements ---

fun getForgeBlueprintRequiredStations(bp: ForgeBlueprintDef): Set<CraftingStationKind> = when (bp.craftSkill) {
    SkillId.BLACKSMITHING -> STATION_ANVIL
    SkillId.TAILORING, SkillId.TINKERING, SkillId.RUNECRAFT -> STATION_ANVIL_OR_BENCH
    else -> STATION_ANVIL_OR_BENCH
}

fun getBossSetPieceRequiredStations(piece: BossSetPieceDef): Set<CraftingStationKind> = when (piece.craftSkill) {
    SkillId.BLACKSMITHING -> STATION_ANVIL
    SkillId.RUNECRAFT -> STATION_ALL_HEAVY
    else -> STATION_ANVIL_OR_BENCH
}

fun getSmeltRequiredStations(): Set<CraftingStationKind> = STATION_ANVIL

fun getRunecraftRequiredStations(): Set<CraftingStationKind> = STATION_ALL_HEAVY

fun getTransmuteRequiredStations(): Set<CraftingStationKind> = STATION_ALCHEMY

fun getRepairOrSalvageRequiredStations(): Set<CraftingStationKind> = STATION_ANVIL_OR_BENCH

fun getFilletFishRequiredStations(): Set<CraftingStationKind> = STATION_COOK_ANY

fun getPunchSocketRequiredStations(): Set<CraftingStationKind> = STATION_ANVIL_OR_BENCH

fun getSocketGemRequiredStations(): Set<CraftingStationKind> = STATION_ALL_HEAVY

fun getQuenchBladeRequiredStations(): Set<CraftingStationKind> = STATION_ANVIL_OR_ALCHEMY

fun getApplyLiningRequiredStations(): Set<CraftingStationKind> = STATION_ANVIL_OR_BENCH

// --- Recipe Book Unified Known Catalog ---

enum class KnownRecipeSourceKind(val label: String) {
    FIELD_CRAFT("Field Craft"),
    SMELT("Smelting"),
    FORGE_BLUEPRINT("Forge Blueprint"),
    BOSS_SET("Boss Set"),
    RUNE_ETCH("Runecraft"),
    TRANSMUTE("Transmute"),
}

sealed interface KnownRecipePayload {
    data class FieldCraft(val def: FieldCraftRecipeDef) : KnownRecipePayload
    data class Smelt(val def: SmeltRecipeDef) : KnownRecipePayload
    data class ForgeBlueprint(val def: ForgeBlueprintDef, val isRare: Boolean) : KnownRecipePayload
    data class BossSetPiece(val setDef: BossSetDef, val piece: BossSetPieceDef) : KnownRecipePayload
    data class RuneEtch(val def: RuneEtchRecipeDef) : KnownRecipePayload
    data class Transmute(val def: TransmuteRuleDef) : KnownRecipePayload
}

data class KnownRecipeCatalogEntry(
    val id: String,
    val title: String,
    val bookCategory: String,
    val subLabel: String,
    val outputTemplateId: String?,
    val outputVisuals: ItemVisuals?,
    val outputQty: Int,
    val skillId: SkillId,
    val minSkill: Int,
    val skillMet: Boolean,
    val requiredStations: Set<CraftingStationKind>,
    val stationRequirementLabel: String,
    val stationOrWildMet: Boolean,
    val hasMaterials: Boolean,
    val craftableHere: Boolean,
    val ingredientSummary: String,
    val summary: String,
    val payload: KnownRecipePayload,
)

val RECIPE_BOOK_CATEGORIES: List<String> = listOf(
    "All",
    "Cooking",
    "Alchemy",
    "Smithing & Smelt",
    "Tailoring & Fletching",
    "Tinkering & Tools",
    "Runecraft & Transmute",
    "Gear Blueprints",
    "Boss Sets",
)

fun buildKnownRecipesCatalog(
    player: PlayerState,
    ctx: CraftingStationContext,
): List<KnownRecipeCatalogEntry> {
    val nearBank = ctx.nearBankAccess
    val entries = mutableListOf<KnownRecipeCatalogEntry>()
    val rareNames = RARE_DISCOVERY_BLUEPRINTS.map { it.blueprint.name }.toSet()

    // 1. Field Craft Recipes (all standard + unlocked Cartography blueprints)
    for (rec in FIELD_CRAFT_RECIPES) {
        val rule = getFieldCraftAccessRule(rec)
        val elig = getFieldCraftEligibility(rec, player, ctx)
        val hasMats = rec.inputs.all { (tid, _, q) -> getAvailableResourceQty(player, tid, nearBank) >= q }
        val bookCat = when {
            rec.categoryLabel in setOf("Cooking", "Grand Feasts", "Angler Fare", "Regional Fare") -> "Cooking"
            rec.categoryLabel in setOf("Alchemy", "Blade Oils", "Alchemical Bombs") -> "Alchemy"
            rec.categoryLabel == "Runecraft" -> "Runecraft & Transmute"
            rec.categoryLabel in setOf("Archery", "Tailoring", "Survival", "Fishing Bait", "Angler Gear", "Taming Lure") &&
                rec.skillUsed != SkillId.TINKERING -> "Tailoring & Fletching"
            rec.categoryLabel == "Gathering Tools" && rec.skillUsed == SkillId.BLACKSMITHING -> "Smithing & Smelt"
            else -> "Tinkering & Tools"
        }
        val ingLine = rec.inputs.joinToString(" + ") { (tid, lbl, q) ->
            "${q}x $lbl (${getAvailableResourceQty(player, tid, nearBank)})"
        }
        entries += KnownRecipeCatalogEntry(
            id = "fc_${rec.id}",
            title = if (rec.outputQty > 1) "${rec.name} (x${rec.outputQty})" else rec.name,
            bookCategory = bookCat,
            subLabel = "${rec.categoryLabel} · ${getSkillDisplayName(rec.skillUsed)} ${rec.minSkill.toInt()}+",
            outputTemplateId = rec.outputId,
            outputVisuals = createItemFromTemplate(rec.outputId, 1).visuals,
            outputQty = rec.outputQty,
            skillId = rec.skillUsed,
            minSkill = rec.minSkill.roundToInt(),
            skillMet = elig.skillMet,
            requiredStations = rule.allowedStations,
            stationRequirementLabel = rule.stationRequirementLabel,
            stationOrWildMet = elig.allowed,
            hasMaterials = hasMats,
            craftableHere = elig.allowed && hasMats,
            ingredientSummary = ingLine,
            summary = rec.description,
            payload = KnownRecipePayload.FieldCraft(rec),
        )
    }

    // 2. Smelting Recipes
    val bsLv = player.skills[SkillId.BLACKSMITHING] ?: 0.0
    for (rec in SMELT_RECIPES) {
        val reqStations = getSmeltRequiredStations()
        val stationMet = ctx.matchesAny(reqStations)
        val skillMet = bsLv >= rec.minSkill
        val hasMats = rec.inputs.all { (tid, qty) -> getAvailableResourceQty(player, tid, nearBank) >= qty }
        val ingLine = rec.inputs.joinToString(" + ") { (tid, qty) ->
            "${qty}x ${getItemDisplayName(tid)} (${getAvailableResourceQty(player, tid, nearBank)})"
        }
        entries += KnownRecipeCatalogEntry(
            id = "sm_${rec.id}",
            title = rec.name,
            bookCategory = "Smithing & Smelt",
            subLabel = "Smelting · Blacksmithing ${rec.minSkill.toInt()}+",
            outputTemplateId = rec.outputId,
            outputVisuals = createItemFromTemplate(rec.outputId, 1).visuals,
            outputQty = 1,
            skillId = SkillId.BLACKSMITHING,
            minSkill = rec.minSkill.roundToInt(),
            skillMet = skillMet,
            requiredStations = reqStations,
            stationRequirementLabel = formatStationsLabel(reqStations),
            stationOrWildMet = stationMet && skillMet,
            hasMaterials = hasMats,
            craftableHere = stationMet && skillMet && hasMats,
            ingredientSummary = ingLine,
            summary = "Smelt raw ore and coal into refined ${getItemDisplayName(rec.outputId)}.",
            payload = KnownRecipePayload.Smelt(rec),
        )
    }

    // 3. Forge Blueprints (all standard + discovered rare blueprints)
    for (bp in getAvailableForgeBlueprints(player)) {
        val reqStations = getForgeBlueprintRequiredStations(bp)
        val stationMet = ctx.matchesAny(reqStations)
        val sk = player.skills[bp.craftSkill] ?: 0.0
        val defaultMat = bp.allowedMaterials.first()
        val matDef = MATERIALS.getValue(defaultMat)
        val resId = MATERIAL_TO_RESOURCE_ID[defaultMat] ?: "copper_ingot"
        val haveMain = getAvailableResourceQty(player, resId, nearBank)
        val haveSec = bp.secondaryRes?.let { getAvailableResourceQty(player, it.first, nearBank) } ?: 999
        val hasMats = haveMain >= bp.costQty && (bp.secondaryRes == null || haveSec >= bp.secondaryRes.third)
        val skillMet = sk >= matDef.skillRequired
        val isRare = bp.name in rareNames
        val ingLine = buildString {
            append("${bp.costQty}x ${getItemDisplayName(resId)} ($haveMain) [or ${bp.allowedMaterials.joinToString("/") { MATERIALS.getValue(it).name }}]")
            bp.secondaryRes?.let { (_, sName, sQty) -> append(" + ${sQty}x $sName ($haveSec)") }
        }
        entries += KnownRecipeCatalogEntry(
            id = "bp_${bp.archetype.wire}_${bp.name.lowercase().replace(' ', '_')}",
            title = bp.name,
            bookCategory = "Gear Blueprints",
            subLabel = "${if (isRare) "★ Rare · " else ""}${bp.slot.wire.uppercase()} · ${getSkillDisplayName(bp.craftSkill)} ${matDef.skillRequired.toInt()}+",
            outputTemplateId = null,
            outputVisuals = ItemVisuals(bp.archetype, defaultMat, VisualStyle.CLASSIC, TrimStyle.NONE),
            outputQty = 1,
            skillId = bp.craftSkill,
            minSkill = matDef.skillRequired.roundToInt(),
            skillMet = skillMet,
            requiredStations = reqStations,
            stationRequirementLabel = formatStationsLabel(reqStations),
            stationOrWildMet = stationMet && skillMet,
            hasMaterials = hasMats,
            craftableHere = stationMet && skillMet && hasMats,
            ingredientSummary = ingLine,
            summary = bp.description,
            payload = KnownRecipePayload.ForgeBlueprint(bp, isRare),
        )
    }

    // 4. Boss Set Pieces
    for (setDef in BOSS_LEGENDARY_SETS) {
        for (piece in setDef.pieces) {
            val reqStations = getBossSetPieceRequiredStations(piece)
            val stationMet = ctx.matchesAny(reqStations)
            val sk = player.skills[piece.craftSkill] ?: 0.0
            val skillMet = sk >= piece.minSkill
            val haveTrophy = getAvailableResourceQty(player, piece.trophyId, nearBank)
            val hasExtras = piece.extraMaterials.all { (mid, _, q) -> getAvailableResourceQty(player, mid, nearBank) >= q }
            val hasMats = haveTrophy >= 1 && hasExtras
            val ingLine = buildString {
                append("1x ${piece.trophyName} ($haveTrophy)")
                piece.extraMaterials.forEach { (mid, lbl, q) ->
                    append(" + ${q}x $lbl (${getAvailableResourceQty(player, mid, nearBank)})")
                }
            }
            entries += KnownRecipeCatalogEntry(
                id = "bs_${piece.id}",
                title = piece.name,
                bookCategory = "Boss Sets",
                subLabel = "${setDef.name} (${piece.slot.wire.uppercase()}) · ${getSkillDisplayName(piece.craftSkill)} ${piece.minSkill.toInt()}+",
                outputTemplateId = null,
                outputVisuals = ItemVisuals(piece.archetype, piece.material, VisualStyle.RUNED, piece.trim, piece.dyeColor),
                outputQty = 1,
                skillId = piece.craftSkill,
                minSkill = piece.minSkill.roundToInt(),
                skillMet = skillMet,
                requiredStations = reqStations,
                stationRequirementLabel = formatStationsLabel(reqStations),
                stationOrWildMet = stationMet && skillMet,
                hasMaterials = hasMats,
                craftableHere = stationMet && skillMet && hasMats,
                ingredientSummary = ingLine,
                summary = piece.description,
                payload = KnownRecipePayload.BossSetPiece(setDef, piece),
            )
        }
    }

    // 5. Runecraft Etchings
    val rcLv = player.skills[SkillId.RUNECRAFT] ?: 0.0
    val blankStones = getAvailableResourceQty(player, "blank_runestone", nearBank)
    for (rec in RUNE_ETCH_RECIPES) {
        val reqStations = getRunecraftRequiredStations()
        val stationMet = ctx.matchesAny(reqStations)
        val skillMet = rcLv >= rec.minRunecraft
        val extra = rec.extraReagent
        val extraHave = extra?.let { getAvailableResourceQty(player, it.first, nearBank) } ?: 999
        val hasMats = blankStones >= 1 && (extra == null || extraHave >= extra.third)
        val ingLine = buildString {
            append("1x Carved Runestone ($blankStones)")
            if (extra != null) append(" + ${extra.third}x ${extra.second} ($extraHave)")
        }
        entries += KnownRecipeCatalogEntry(
            id = "rc_${rec.id}",
            title = rec.name,
            bookCategory = "Runecraft & Transmute",
            subLabel = "Runecraft ${rec.minRunecraft.toInt()}+ · ${rec.targetType.replaceFirstChar { it.uppercase() }} Etching",
            outputTemplateId = "blank_runestone",
            outputVisuals = null,
            outputQty = 1,
            skillId = SkillId.RUNECRAFT,
            minSkill = rec.minRunecraft.roundToInt(),
            skillMet = skillMet,
            requiredStations = reqStations,
            stationRequirementLabel = formatStationsLabel(reqStations),
            stationOrWildMet = stationMet && skillMet,
            hasMaterials = hasMats,
            craftableHere = stationMet && skillMet && hasMats,
            ingredientSummary = ingLine,
            summary = "${rec.enchantment.label}${rec.enchantment.procSummary?.let { " · $it" } ?: ""}",
            payload = KnownRecipePayload.RuneEtch(rec),
        )
    }

    // 6. Alchemical Transmutations
    val alchLv = player.skills[SkillId.ALCHEMY] ?: 0.0
    for (rule in TRANSMUTE_RULES) {
        val reqStations = getTransmuteRequiredStations()
        val stationMet = ctx.matchesAny(reqStations)
        val skillMet = alchLv >= rule.minAlchemy
        val inHave = getAvailableResourceQty(player, rule.inputId, nearBank)
        val secHave = rule.secondaryId?.let { getAvailableResourceQty(player, it, nearBank) } ?: 999
        val hasMats = inHave >= rule.inputQty && (rule.secondaryId == null || secHave >= rule.secondaryQty)
        val ingLine = buildString {
            append("${rule.inputQty}x ${rule.inputName} ($inHave)")
            if (rule.secondaryId != null) append(" + ${rule.secondaryQty}x ${rule.secondaryName} ($secHave)")
        }
        entries += KnownRecipeCatalogEntry(
            id = "tr_${rule.id}",
            title = rule.title,
            bookCategory = "Runecraft & Transmute",
            subLabel = "Transmute (${rule.category}) · Alchemy ${rule.minAlchemy.toInt()}+",
            outputTemplateId = rule.outputId,
            outputVisuals = createItemFromTemplate(rule.outputId, 1).visuals,
            outputQty = rule.outputQty,
            skillId = SkillId.ALCHEMY,
            minSkill = rule.minAlchemy.roundToInt(),
            skillMet = skillMet,
            requiredStations = reqStations,
            stationRequirementLabel = formatStationsLabel(reqStations),
            stationOrWildMet = stationMet && skillMet,
            hasMaterials = hasMats,
            craftableHere = stationMet && skillMet && hasMats,
            ingredientSummary = ingLine,
            summary = rule.summary,
            payload = KnownRecipePayload.Transmute(rule),
        )
    }

    return entries
}
