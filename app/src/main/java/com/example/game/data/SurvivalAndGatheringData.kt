package com.example.game.data

import com.example.game.model.*
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Expedition camp upgrades (reusable pack gear that automatically enhances wilderness camps)
 * and rare gems / curios dropped from Pristine nodes and high Gathering Streaks.
 */
val SURVIVAL_GATHERING_ITEM_TEMPLATES: Map<String, GameItem> = mapOf(
    "camp_bedroll" to GameItem(
        id = "tpl_camp_bedroll",
        templateId = "camp_bedroll",
        name = "Wool Expedition Bedroll",
        category = ItemCategory.RESOURCE,
        stackable = false,
        quantity = 1,
        baseValue = 68,
        description = "Reusable Camp Gear. Carry in your pack to upgrade Wilderness Camps (+60 HP, +42 MP, and +3m longer Camp-Rested buff).",
    ),
    "camp_tent" to GameItem(
        id = "tpl_camp_tent",
        templateId = "camp_tent",
        name = "Waxed Canvas Tent",
        category = ItemCategory.RESOURCE,
        stackable = false,
        quantity = 1,
        baseValue = 135,
        description = "Reusable Camp Gear. Carry in your pack to pitch a weatherproof canvas tent at Wilderness Camps, shielding Rain/Blizzard/Heat and upgrading rest to Outpost-Rested (Tier II).",
    ),
    "camp_brazier_kit" to GameItem(
        id = "tpl_camp_brazier_kit",
        templateId = "camp_brazier_kit",
        name = "Hearth Brazier Kit",
        category = ItemCategory.RESOURCE,
        stackable = false,
        quantity = 1,
        baseValue = 115,
        description = "Reusable Camp Gear. Carry in your pack to stoke a long-burning bronze brazier beside Wilderness Camps (clears Wet/Chill 2x faster & lasts 5m).",
    ),
    "gem_garnet" to GameItem(
        id = "tpl_gem_garnet",
        templateId = "gem_garnet",
        name = "Rough Garnet",
        category = ItemCategory.RESOURCE,
        stackable = true,
        quantity = 1,
        baseValue = 42,
        description = "Warm crimson gemstone chipped from Copper & Iron veins. Prized by merchants and jewelers.",
    ),
    "gem_sapphire" to GameItem(
        id = "tpl_gem_sapphire",
        templateId = "gem_sapphire",
        name = "Star Sapphire",
        category = ItemCategory.RESOURCE,
        stackable = true,
        quantity = 1,
        baseValue = 78,
        description = "Deep highland sapphire pulsing with pale starlight. Found in rich Iron and Mithril veins.",
    ),
    "gem_sunstone" to GameItem(
        id = "tpl_gem_sunstone",
        templateId = "gem_sunstone",
        name = "Caldera Sunstone",
        category = ItemCategory.RESOURCE,
        stackable = true,
        quantity = 1,
        baseValue = 110,
        description = "Radiant volcanic crystal warm to the touch. Uncovered in Mithril and Obsidian seams.",
    ),
    "gem_amethyst" to GameItem(
        id = "tpl_gem_amethyst",
        templateId = "gem_amethyst",
        name = "Void Amethyst",
        category = ItemCategory.RESOURCE,
        stackable = true,
        quantity = 1,
        baseValue = 145,
        description = "Rare violet prism resonating with ancient aether. Discovered inside pristine Obsidian veins.",
    ),
    "amber_resin" to GameItem(
        id = "tpl_amber_resin",
        templateId = "amber_resin",
        name = "Golden Amber Resin",
        category = ItemCategory.RESOURCE,
        stackable = true,
        quantity = 1,
        baseValue = 48,
        description = "Fossilized golden tree sap harvested from pristine oaks and yews. Commands a fine price at market.",
    ),
    "gnarled_heartwood" to GameItem(
        id = "tpl_gnarled_heartwood",
        templateId = "gnarled_heartwood",
        name = "Gnarled Heartwood",
        category = ItemCategory.RESOURCE,
        stackable = true,
        quantity = 1,
        baseValue = 72,
        description = "Dense, aromatic inner timber cut from ancient trees. Coveted by master bowyers and wandsmiths.",
    ),
    "dewdrop_pearl" to GameItem(
        id = "tpl_dewdrop_pearl",
        templateId = "dewdrop_pearl",
        name = "Dewdrop Pearl",
        category = ItemCategory.RESOURCE,
        stackable = true,
        quantity = 1,
        baseValue = 64,
        description = "Crystallized morning dew sphere formed inside luminous herb clusters. Sought by apothecaries.",
    ),
    "gem_jade" to GameItem(
        id = "tpl_gem_jade",
        templateId = "gem_jade",
        name = "Forest Jade",
        category = ItemCategory.RESOURCE,
        stackable = true,
        quantity = 1,
        baseValue = 52,
        description = "Translucent emerald-green jade found in pristine forest oaks, copper seams, and moss beds. Socketable (+4% Move Speed & +15 Max Stamina).",
    ),
    "gem_ruby" to GameItem(
        id = "tpl_gem_ruby",
        templateId = "gem_ruby",
        name = "Blood Ruby",
        category = ItemCategory.RESOURCE,
        stackable = true,
        quantity = 1,
        baseValue = 94,
        description = "Fiery crimson ruby mined from deep Iron and Mithril veins. Socketable (+4 Weapon DMG & +18 Max HP).",
    ),
    "gem_opal" to GameItem(
        id = "tpl_gem_opal",
        templateId = "gem_opal",
        name = "Arcane Fire Opal",
        category = ItemCategory.RESOURCE,
        stackable = true,
        quantity = 1,
        baseValue = 168,
        description = "Iridescent prism crystal formed in Obsidian Caldera and Ruin vaults. Socketable (+6 Arcane Power, +2% Crit & +20 Max MP).",
    ),
    "lining_shadowweave" to GameItem(
        id = "tpl_lining_shadowweave",
        templateId = "lining_shadowweave",
        name = "Shadowweave Lining Kit",
        category = ItemCategory.RESOURCE,
        stackable = true,
        quantity = 1,
        baseValue = 78,
        description = "Tailoring Upgrade: Sew into armor or cloaks at the Forge for +6% Crit, +5% Move Speed, and +12% Cold/Rain insulation.",
    ),
    "lining_stormpelt" to GameItem(
        id = "tpl_lining_stormpelt",
        templateId = "lining_stormpelt",
        name = "Stormpelt Thermal Lining",
        category = ItemCategory.RESOURCE,
        stackable = true,
        quantity = 1,
        baseValue = 82,
        description = "Tailoring Upgrade: Sew into armor or cloaks at the Forge for +4 Armor, +22% Cold, and +16% Rain insulation.",
    ),
    "lining_runesilk" to GameItem(
        id = "tpl_lining_runesilk",
        templateId = "lining_runesilk",
        name = "Runesilk Aether Lining",
        category = ItemCategory.RESOURCE,
        stackable = true,
        quantity = 1,
        baseValue = 96,
        description = "Tailoring Upgrade: Sew into armor or cloaks at the Forge for +10 Arcane Power, +15% MP Regen, and +10% All-Weather insulation.",
    ),
    "artificer_ward_core" to GameItem(
        id = "tpl_artificer_ward_core",
        templateId = "artificer_ward_core",
        name = "Aether Ward Core",
        category = ItemCategory.CONSUMABLE,
        stackable = true,
        quantity = 1,
        baseValue = 85,
        description = "Artificer Device: Deploy from Pack or Forge to raise a shimmering 75-HP Aether Ward shield for 60s.",
    ),
    "construct_automaton_core" to GameItem(
        id = "tpl_construct_automaton_core",
        templateId = "construct_automaton_core",
        name = "Clockwork Sentinel Core",
        category = ItemCategory.CONSUMABLE,
        stackable = true,
        quantity = 1,
        baseValue = 115,
        description = "Artificer Construct: Activate from Pack or Forge to deploy an automated Clockwork Sentinel firing arcane bolts at nearby foes for 45s.",
    ),
)

val SURVIVAL_GATHERING_ITEM_WEIGHTS: Map<String, Double> = mapOf(
    "camp_bedroll" to 1.8,
    "camp_tent" to 2.6,
    "camp_brazier_kit" to 2.2,
    "gem_garnet" to 0.25,
    "gem_sapphire" to 0.25,
    "gem_sunstone" to 0.30,
    "gem_amethyst" to 0.30,
    "amber_resin" to 0.30,
    "gnarled_heartwood" to 1.2,
    "dewdrop_pearl" to 0.15,
    "gem_jade" to 0.25,
    "gem_ruby" to 0.25,
    "gem_opal" to 0.25,
    "lining_shadowweave" to 0.45,
    "lining_stormpelt" to 0.65,
    "lining_runesilk" to 0.35,
    "artificer_ward_core" to 0.70,
    "construct_automaton_core" to 1.15,
)

val SURVIVAL_CAMP_CRAFT_RECIPES: List<FieldCraftRecipeDef> = listOf(
    FieldCraftRecipeDef(
        "craft_camp_bedroll",
        "Wool Expedition Bedroll",
        "Survival",
        "camp_bedroll",
        1,
        SkillId.TAILORING,
        10.0,
        0.95,
        listOf(Triple("cured_hide", "Cured Hide", 3), Triple("wild_berries", "Wild Berries", 2)),
        "Reusable pack gear: upgrades Wilderness Camp rest recovery (+60 HP, +42 MP) and extends Camp-Rested duration by 3m.",
    ),
    FieldCraftRecipeDef(
        "craft_camp_tent",
        "Waxed Canvas Tent",
        "Survival",
        "camp_tent",
        1,
        SkillId.TAILORING,
        25.0,
        1.45,
        listOf(
            Triple("cured_hide", "Cured Hide", 5),
            Triple("oak_timber", "Oak Timber", 3),
            Triple("lantern_oil", "Refined Lantern Oil", 1),
        ),
        "Reusable pack gear: pitches a stormproof canvas tent when camping outdoors, clearing all exposure and elevating camp rest to Outpost-Rested (Tier II).",
    ),
    FieldCraftRecipeDef(
        "craft_camp_brazier_kit",
        "Hearth Brazier Kit",
        "Survival",
        "camp_brazier_kit",
        1,
        SkillId.TINKERING,
        20.0,
        1.25,
        listOf(
            Triple("iron_ingot", "Iron Ingot", 2),
            Triple("coal", "Forge Coal", 3),
            Triple("lantern_oil", "Refined Lantern Oil", 1),
        ),
        "Reusable pack gear: deploys a long-burning brazier beside Wilderness Camps (5m burn, dries Wet & Chill 2x faster).",
    ),
    FieldCraftRecipeDef(
        "craft_lining_shadowweave",
        "Shadowweave Lining Kit",
        "Tailoring",
        "lining_shadowweave",
        1,
        SkillId.TAILORING,
        24.0,
        1.15,
        listOf(
            Triple("cured_hide", "Cured Hide", 3),
            Triple("spider_venom", "Venomous Fang Sac", 1),
            Triple("gem_jade", "Forest Jade", 1),
        ),
        "Armor/Cloak Lining: +6% Crit, +5% Move Speed & +12% Cold/Rain insulation when sewn at the Forge.",
    ),
    FieldCraftRecipeDef(
        "craft_lining_stormpelt",
        "Stormpelt Thermal Lining",
        "Tailoring",
        "lining_stormpelt",
        1,
        SkillId.TAILORING,
        22.0,
        1.15,
        listOf(
            Triple("cured_hide", "Cured Hide", 4),
            Triple("amber_resin", "Golden Amber Resin", 1),
            Triple("lantern_oil", "Refined Lantern Oil", 1),
        ),
        "Armor/Cloak Lining: +4 Armor, +22% Cold & +16% Rain insulation when sewn at the Forge.",
    ),
    FieldCraftRecipeDef(
        "craft_lining_runesilk",
        "Runesilk Aether Lining",
        "Tailoring",
        "lining_runesilk",
        1,
        SkillId.TAILORING,
        36.0,
        1.35,
        listOf(
            Triple("cured_hide", "Cured Hide", 2),
            Triple("fey_dust", "Luminous Fey-Pollen", 2),
            Triple("dewdrop_pearl", "Dewdrop Pearl", 1),
        ),
        "Armor/Cloak Lining: +10 Arcane Power, +15% MP Regen & +10% All-Weather insulation when sewn at the Forge.",
    ),
    FieldCraftRecipeDef(
        "craft_artificer_ward",
        "Aether Ward Core",
        "Artificing",
        "artificer_ward_core",
        1,
        SkillId.TINKERING,
        28.0,
        1.25,
        listOf(
            Triple("steel_ingot", "Steel Ingot", 2),
            Triple("blank_runestone", "Carved Runestone", 1),
            Triple("gem_sapphire", "Star Sapphire", 1),
        ),
        "Deployable Artifice: Raises a 75-HP Aether Ward shield that absorbs incoming hits for 60s.",
    ),
    FieldCraftRecipeDef(
        "craft_construct_automaton",
        "Clockwork Sentinel Core",
        "Artificing",
        "construct_automaton_core",
        1,
        SkillId.TINKERING,
        42.0,
        1.55,
        listOf(
            Triple("mithril_ingot", "Mithril Ingot", 2),
            Triple("blank_runestone", "Carved Runestone", 2),
            Triple("gem_sunstone", "Caldera Sunstone", 1),
        ),
        "Deployable Construct: Summons an automated Clockwork Sentinel turret fighting beside you for 45s.",
    ),
)

/**
 * Computes live Cold, Heat, and Rain insulation percentages (0..90%) from the player's equipped
 * garments, materials, angler rainwear, active buffs, and Survival skill, alongside pack camp gear.
 */
fun computeGearInsulation(player: PlayerState): GearInsulationProfile {
    var cold = 0.0
    var heat = 0.0
    var rain = 0.0

    val survLv = player.skills[SkillId.SURVIVAL] ?: 0.0
    cold += survLv * 0.22
    heat += survLv * 0.22
    rain += survLv * 0.18

    for ((slot, item) in player.equipment) {
        val arch = item.visuals?.archetype
        val mat = item.visuals?.material
        val tpl = item.templateId
        val slotWeight = when (slot) {
            EquipSlot.CLOAK -> 1.4
            EquipSlot.CHEST -> 1.15
            EquipSlot.HEAD -> 0.85
            EquipSlot.LEGS -> 0.90
            EquipSlot.ARMS -> 0.60
            else -> 0.25
        }

        // Cloak & specialized angler rainwear shine against weather
        if (slot == EquipSlot.CLOAK) {
            cold += 26.0
            rain += 30.0
            heat += 14.0
        }
        if (tpl == "angler_oilskin_hat") {
            rain += 38.0
            cold += 12.0
        } else if (tpl == "angler_straw_hat" || tpl == "angler_tidecaller_bicorne") {
            heat += 20.0
            rain += 14.0
        } else if (tpl == "angler_marsh_waders" || tpl == "angler_river_boots") {
            rain += 28.0
            cold += 14.0
        }

        // Base material insulation curves
        when (mat) {
            MaterialId.LEATHER -> {
                cold += 14.0 * slotWeight
                rain += 16.0 * slotWeight
                heat += 10.0 * slotWeight
            }
            MaterialId.OAK, MaterialId.YEW -> {
                cold += 8.0 * slotWeight
                heat += 14.0 * slotWeight
                rain += 8.0 * slotWeight
            }
            MaterialId.COPPER, MaterialId.IRON -> {
                cold += 9.0 * slotWeight
                rain += 10.0 * slotWeight
                heat += 4.0 * slotWeight
            }
            MaterialId.STEEL -> {
                cold += 12.0 * slotWeight
                rain += 12.0 * slotWeight
                heat += 8.0 * slotWeight
            }
            MaterialId.MITHRIL -> {
                cold += 18.0 * slotWeight
                heat += 20.0 * slotWeight
                rain += 16.0 * slotWeight
            }
            MaterialId.OBSIDIAN -> {
                cold += 14.0 * slotWeight
                heat += 28.0 * slotWeight
                rain += 14.0 * slotWeight
            }
            null -> {
                if (arch == ItemArchetype.TUNIC || arch == ItemArchetype.HOOD) {
                    cold += 10.0 * slotWeight
                    heat += 12.0 * slotWeight
                    rain += 8.0 * slotWeight
                }
            }
        }

        // Enchanted elemental gear wards add natural climate resilience
        val enchId = item.enchantment?.id?.lowercase().orEmpty()
        if (enchId.isNotEmpty()) {
            when {
                enchId.contains("frost") || enchId.contains("ice") || enchId.contains("winter") -> cold += 14.0
                enchId.contains("ember") || enchId.contains("fire") || enchId.contains("flame") || enchId.contains("sun") -> heat += 14.0
                enchId.contains("ward") || enchId.contains("aegis") || enchId.contains("guard") -> {
                    cold += 8.0
                    heat += 8.0
                    rain += 10.0
                }
            }
        }

        // Tailoring Lining insulation bonuses
        when (item.liningId) {
            "lining_stormpelt" -> {
                cold += 22.0
                rain += 16.0
            }
            "lining_shadowweave" -> {
                cold += 12.0
                rain += 12.0
            }
            "lining_runesilk" -> {
                cold += 10.0
                heat += 10.0
                rain += 10.0
            }
        }
    }

    // Tailoring Lv 50 Weatherproof Seams milestone perk
    if ((player.skills[SkillId.TAILORING] ?: 0.0) >= 50.0) {
        cold += 10.0
        heat += 10.0
        rain += 10.0
    }

    // Active elemental tonics & feasts
    for (b in player.activeBuffs) {
        if (b.remainingSec <= 0.0) continue
        when (b.kind) {
            BuffKind.FROST_SKIN -> cold += 45.0
            BuffKind.FIRE_WARD, BuffKind.PHOENIX_AEGIS -> heat += 45.0
            BuffKind.WELL_FED_FEAST -> {
                cold += 25.0
                heat += 25.0
                rain += 15.0
            }
            BuffKind.RESTED_TAVERN -> {
                cold += 12.0
                heat += 12.0
                rain += 12.0
            }
            BuffKind.RESTED_OUTPOST -> {
                cold += 8.0
                heat += 8.0
                rain += 8.0
            }
            BuffKind.TONIC_WEATHER_BALM -> {
                cold += 40.0
                heat += 40.0
                rain += 40.0
            }
            BuffKind.MEAL_FEAST -> {
                cold += 15.0
                heat += 15.0
                rain += 15.0
            }
            BuffKind.FESTIVAL_FROSTHEARTH -> {
                cold += 50.0
                rain += 15.0
            }
            BuffKind.FESTIVAL_SUNFIRE -> {
                heat += 50.0
            }
            BuffKind.HOMESTEAD_COMFORT -> {
                cold += 18.0
                heat += 18.0
                rain += 18.0
            }
            else -> Unit
        }
    }

    // 2-piece Boss Set climate insulation bonuses
    val setCounts = mutableMapOf<String, Int>()
    for (item in player.equipment.values) {
        val sid = item.setId ?: continue
        setCounts[sid] = (setCounts[sid] ?: 0) + 1
    }
    if ((setCounts["set_coast_corsair"] ?: 0) >= 2) rain += 25.0
    if ((setCounts["set_ironcrag_juggernaut"] ?: 0) >= 2) cold += 25.0
    if ((setCounts["set_caldera_cinderlord"] ?: 0) >= 2) heat += 35.0

    val hasBedroll = player.inventory.any { it.templateId == "camp_bedroll" && it.quantity > 0 }
    val hasTent = player.inventory.any { it.templateId == "camp_tent" && it.quantity > 0 }
    val hasBrazierKit = player.inventory.any { it.templateId == "camp_brazier_kit" && it.quantity > 0 }

    return GearInsulationProfile(
        coldPct = min(92, cold.roundToInt()).coerceAtLeast(0),
        heatPct = min(92, heat.roundToInt()).coerceAtLeast(0),
        rainPct = min(92, rain.roundToInt()).coerceAtLeast(0),
        hasBedroll = hasBedroll,
        hasTent = hasTent,
        hasBrazierKit = hasBrazierKit,
    )
}
