package com.example.game.data

import com.example.game.model.*
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Unified Subterfuge skill progression, rogue equipment/consumables,
 * Field Craft recipes, Pickpocket target wealth tables, and Crime/Fence constants.
 */

const val SMOKE_PELLET_TEMPLATE_ID = "smoke_pellet"
const val FORGED_WRIT_TEMPLATE_ID = "forged_watch_writ"
const val CUTPURSE_GLOVES_TEMPLATE_ID = "cutpurse_gloves"
const val SHADOW_HOOD_TEMPLATE_ID = "shadow_hood"
const val SHADOW_CLOAK_TEMPLATE_ID = "shadow_cloak"

data class SubterfugeAbilityUnlock(
    val minSkill: Int,
    val name: String,
    val summary: String,
)

val SUBTERFUGE_ABILITY_UNLOCKS: List<SubterfugeAbilityUnlock> = listOf(
    SubterfugeAbilityUnlock(
        0,
        "Shadow Step & Light Fingers",
        "Toggle Sneak to slip past patrols and pickpocket nearby targets from behind.",
    ),
    SubterfugeAbilityUnlock(
        15,
        "Ambush Strike",
        "Attacking from Hidden stealth guarantees a critical hit (1.75x-2.60x DMG, boosted from behind).",
    ),
    SubterfugeAbilityUnlock(
        30,
        "Silent Burglar",
        "Unwitnessed lockpicking of town coffers avoids Bounty & Reputation loss; craft Smoke Pellets.",
    ),
    SubterfugeAbilityUnlock(
        50,
        "Master Cutpurse",
        "+35% wider sweet spot on wealthy Cutpurse timing rolls and improved rare pocket loot.",
    ),
    SubterfugeAbilityUnlock(
        70,
        "Shadow Vanish",
        "Smoke Pellets break combat aggro for 5s, snap you into Hidden stealth, and grant +25% escape speed.",
    ),
    SubterfugeAbilityUnlock(
        90,
        "Ghost of Valenford",
        "Zero stealth noise penalty from light/medium armor and half laundering fees at Shadow Fences.",
    ),
)

fun computeAmbushMultiplier(subterfugeLv: Double, fromBehind: Boolean): Double {
    val lv = subterfugeLv.coerceIn(0.0, 100.0)
    if (lv < 15.0) return if (fromBehind) 1.45 else 1.28
    val base = 1.75 + ((lv - 15.0) / 85.0) * 0.85
    return if (fromBehind) base + 0.22 else base
}

fun computeSubterfugeMasterySummary(lv: Double): String {
    val clamped = lv.coerceIn(0.0, 100.0)
    val aggroCut = min(62, (26.0 + clamped * 0.36).roundToInt())
    val ambushPct = ((computeAmbushMultiplier(clamped, true) - 1.0) * 100.0).roundToInt()
    val unlockedCount = SUBTERFUGE_ABILITY_UNLOCKS.count { clamped >= it.minSkill }
    return "-$aggroCut% Enemy Detection · +$ambushPct% Backstab Crit · $unlockedCount/${SUBTERFUGE_ABILITY_UNLOCKS.size} Rogue Perks"
}

val SUBTERFUGE_ITEM_TEMPLATES: Map<String, GameItem> = mapOf(
    SMOKE_PELLET_TEMPLATE_ID to GameItem(
        id = "tpl_smoke_pellet",
        templateId = SMOKE_PELLET_TEMPLATE_ID,
        name = "Shadow Smoke Pellet",
        category = ItemCategory.CONSUMABLE,
        stackable = true,
        quantity = 1,
        baseValue = 28,
        description = "Alchemical soot-and-chalk sphere. Detonates in a blinding cloud that clears enemy chase lock and plunges you into Hidden stealth for 4.5s (5.5s & +25% speed at Subterfuge 70+).",
    ),
    FORGED_WRIT_TEMPLATE_ID to GameItem(
        id = "tpl_forged_watch_writ",
        templateId = FORGED_WRIT_TEMPLATE_ID,
        name = "Forged Watch Writ",
        category = ItemCategory.CONSUMABLE,
        stackable = true,
        quantity = 1,
        baseValue = 165,
        description = "Counterfeit Valenford magistrate pardon sealed with pilfered wax. Present to a Watch guard during arrest—or use from Pack—to erase up to 150g Bounty and cool Watch Heat without forfeiting stolen goods.",
    ),
    CUTPURSE_GLOVES_TEMPLATE_ID to GameItem(
        id = "tpl_cutpurse_gloves",
        templateId = CUTPURSE_GLOVES_TEMPLATE_ID,
        name = "Velvet Cutpurse Gloves",
        category = ItemCategory.EQUIPMENT,
        slot = EquipSlot.ARMS,
        stackable = false,
        quantity = 1,
        baseValue = 135,
        damage = 2,
        armor = 4,
        critBonus = 0.05,
        durability = 55,
        maxDurability = 55,
        quality = QualityTier.FINE,
        visuals = ItemVisuals(ItemArchetype.BRACERS, MaterialId.LEATHER, VisualStyle.CLASSIC, TrimStyle.AZURE, "#1e1b4b"),
        description = "Supple dark-dyed kidskin gloves tailored for silent hands. Grants +12% Pickpocket & Cutpurse timing precision and +5% Crit Chance.",
    ),
    SHADOW_HOOD_TEMPLATE_ID to GameItem(
        id = "tpl_shadow_hood",
        templateId = SHADOW_HOOD_TEMPLATE_ID,
        name = "Nightstalker Hood",
        category = ItemCategory.EQUIPMENT,
        slot = EquipSlot.HEAD,
        stackable = false,
        quantity = 1,
        baseValue = 160,
        armor = 5,
        critBonus = 0.04,
        durability = 60,
        maxDurability = 60,
        quality = QualityTier.FINE,
        visuals = ItemVisuals(ItemArchetype.HOOD, MaterialId.LEATHER, VisualStyle.RUNED, TrimStyle.AZURE, "#1e1b4b"),
        description = "Deep-cowled midnight leather hood favored by Valenford's shadows. Reduces stealth visibility by 18% and sharpens Ambush crits.",
    ),
    SHADOW_CLOAK_TEMPLATE_ID to GameItem(
        id = "tpl_shadow_cloak",
        templateId = SHADOW_CLOAK_TEMPLATE_ID,
        name = "Silkhand Shadow Cloak",
        category = ItemCategory.EQUIPMENT,
        slot = EquipSlot.CLOAK,
        stackable = false,
        quantity = 1,
        baseValue = 220,
        armor = 5,
        speedMod = 0.06,
        critBonus = 0.04,
        durability = 68,
        maxDurability = 68,
        quality = QualityTier.MASTERWORK,
        isSuperior = true,
        visuals = ItemVisuals(ItemArchetype.CLOAK, MaterialId.LEATHER, VisualStyle.RUNED, TrimStyle.AZURE, "#17153b"),
        description = "Sound-muffling mantle woven with dusk-dyed wool. Reduces stealth detection by 22% and boosts sneaking agility.",
    ),
)

val SUBTERFUGE_ITEM_WEIGHTS: Map<String, Double> = mapOf(
    SMOKE_PELLET_TEMPLATE_ID to 0.2,
    FORGED_WRIT_TEMPLATE_ID to 0.1,
    CUTPURSE_GLOVES_TEMPLATE_ID to 1.1,
    SHADOW_HOOD_TEMPLATE_ID to 1.0,
    SHADOW_CLOAK_TEMPLATE_ID to 1.4,
)

val SUBTERFUGE_FIELD_CRAFT_RECIPES: List<FieldCraftRecipeDef> = listOf(
    FieldCraftRecipeDef(
        id = "craft_smoke_pellet",
        name = "Shadow Smoke Pellet",
        categoryLabel = "Subterfuge",
        outputId = SMOKE_PELLET_TEMPLATE_ID,
        outputQty = 2,
        skillUsed = SkillId.SUBTERFUGE,
        minSkill = 15.0,
        xpGain = 1.1,
        inputs = listOf(
            Triple("coal", "Forge Coal", 2),
            Triple("arcane_herb", "Moonleaf Herb", 1),
            Triple("cured_hide", "Cured Hide", 1),
        ),
        description = "Pack crushed charcoal and Moonleaf ash into quick-burst smoke spheres for instant combat escapes and stealth resets.",
    ),
    FieldCraftRecipeDef(
        id = "craft_rogue_lockpicks",
        name = "Shadow-Filed Lockpicks",
        categoryLabel = "Subterfuge",
        outputId = "lockpick",
        outputQty = 3,
        skillUsed = SkillId.SUBTERFUGE,
        minSkill = 10.0,
        xpGain = 0.85,
        inputs = listOf(
            Triple("iron_ingot", "Iron Ingot", 1),
            Triple("coal", "Forge Coal", 1),
        ),
        description = "File blackened, quiet-turning lockpicks designed for breaking into town coffers and dungeon strongboxes.",
    ),
    FieldCraftRecipeDef(
        id = "craft_forged_watch_writ",
        name = "Forged Watch Writ",
        categoryLabel = "Subterfuge",
        outputId = FORGED_WRIT_TEMPLATE_ID,
        outputQty = 1,
        skillUsed = SkillId.SUBTERFUGE,
        minSkill = 45.0,
        xpGain = 2.0,
        inputs = listOf(
            Triple("cured_hide", "Cured Hide", 2),
            Triple("fey_dust", "Luminous Fey-Pollen", 2),
            Triple("coal", "Forge Coal", 2),
        ),
        description = "Draft a convincing forged Watch pardon that erases up to 150g of Bounty and cools Guard suspicion on presentation.",
    ),
)

data class PickpocketTargetProfile(
    val isRichTarget: Boolean,
    val wealthLabel: String,
    val baseGoldRange: IntRange,
    val lootPool: List<String>,
    val rareLootPool: List<String>,
    val baseDifficulty: Double, // 0.0..1.0 higher = harder
    val bountyOnFail: Int,
    val repHitOnFail: Int,
)

fun getPickpocketTargetProfile(npc: NPC): PickpocketTargetProfile = when (npc.role) {
    NpcRole.MAYOR, NpcRole.SCHOLAR -> PickpocketTargetProfile(
        isRichTarget = true,
        wealthLabel = "Noble Coffer",
        baseGoldRange = 36..88,
        lootPool = listOf("gem_jade", "gem_garnet", "blank_runestone", "waystone_charge", "spiced_cider"),
        rareLootPool = listOf("gem_sapphire", "gem_ruby", "riddle_treasure_scroll", FORGED_WRIT_TEMPLATE_ID),
        baseDifficulty = 0.56,
        bountyOnFail = 75,
        repHitOnFail = 10,
    )
    NpcRole.MERCHANT, NpcRole.BLACKSMITH, NpcRole.ALCHEMIST, NpcRole.INNKEEPER, NpcRole.FESTIVAL_STEWARD -> PickpocketTargetProfile(
        isRichTarget = true,
        wealthLabel = "Merchant Purse",
        baseGoldRange = 28..72,
        lootPool = listOf("healing_potion", "mana_potion", "lockpick", "gem_garnet", "oil_fire", "steel_ingot"),
        rareLootPool = listOf("gem_jade", "gem_sapphire", "elixir_treasure_luck", "guild_survey_chart"),
        baseDifficulty = 0.46,
        bountyOnFail = 55,
        repHitOnFail = 8,
    )
    NpcRole.ARENA_MASTER, NpcRole.GUARD, NpcRole.RANGER -> PickpocketTargetProfile(
        isRichTarget = true,
        wealthLabel = "Watch / Captain Satchel",
        baseGoldRange = 32..76,
        lootPool = listOf("steel_ingot", "oil_silver", "repair_kit", "healing_potion", "iron_arrow"),
        rareLootPool = listOf("mithril_ingot", "gem_ruby", SMOKE_PELLET_TEMPLATE_ID, FORGED_WRIT_TEMPLATE_ID),
        baseDifficulty = 0.62,
        bountyOnFail = 90,
        repHitOnFail = 12,
    )
    NpcRole.FENCE -> PickpocketTargetProfile(
        isRichTarget = true,
        wealthLabel = "Shadow Broker",
        baseGoldRange = 45..110,
        lootPool = listOf(SMOKE_PELLET_TEMPLATE_ID, "lockpick", "gem_jade"),
        rareLootPool = listOf(FORGED_WRIT_TEMPLATE_ID, "gem_sapphire", "gem_sunstone"),
        baseDifficulty = 0.72,
        bountyOnFail = 40,
        repHitOnFail = 4,
    )
    else -> PickpocketTargetProfile(
        isRichTarget = false,
        wealthLabel = "Everyday Pocket",
        baseGoldRange = 10..30,
        lootPool = listOf("hearth_bread", "wild_berries", "bandage", "spiced_cider", "copper_arrow", "bait_grub", "arcane_herb"),
        rareLootPool = listOf("lockpick", "waystone_charge", "gem_garnet", "treasure_map"),
        baseDifficulty = 0.24,
        bountyOnFail = 28,
        repHitOnFail = 5,
    )
}

fun getEnemyPickpocketProfile(enemy: Enemy): PickpocketTargetProfile = PickpocketTargetProfile(
    isRichTarget = enemy.isElite || enemy.isBoss,
    wealthLabel = if (enemy.isElite || enemy.isBoss) "Raider Captain Satchel" else "Outlaw Belt Pouch",
    baseGoldRange = if (enemy.isElite || enemy.isBoss) 38..95 else 14..38,
    lootPool = listOf("lockpick", "bandage", "trail_rations", "iron_arrow", "oil_venom", SMOKE_PELLET_TEMPLATE_ID),
    rareLootPool = listOf("gem_garnet", "gem_jade", "treasure_map", "elixir_stamina_surge"),
    baseDifficulty = if (enemy.isElite || enemy.isBoss) 0.54 else 0.30,
    bountyOnFail = 0, // Outlaws fight you instead of reporting to the Watch
    repHitOnFail = 0,
)

fun isHumanoidPickpocketableEnemy(kind: EnemyKind): Boolean = when (kind) {
    EnemyKind.BANDIT,
    EnemyKind.BANDIT_ARCHER -> true
    else -> false
}
