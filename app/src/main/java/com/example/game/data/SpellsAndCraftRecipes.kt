package com.example.game.data

import com.example.game.model.*
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

val SPELLS: List<SpellDef> = EXPANDED_SPELLS_LIST

val SPELL_MAP: Map<SpellId, SpellDef> = SPELLS.associateBy { it.id }

fun getStarterKnownSpells(appearance: CharacterAppearance): MutableList<SpellId> {
    val base = mutableListOf(SpellId.SPARK_DART, SpellId.MEND_FLESH)
    val isCaster = appearance.origin == CharacterOrigin.CASTER ||
        appearance.origin == CharacterOrigin.APPRENTICE ||
        (appearance.origin == CharacterOrigin.CUSTOM &&
            (appearance.customSkills?.first == SkillId.MAGERY || appearance.customSkills?.second == SkillId.MAGERY))
    if (isCaster) {
        base += SpellId.EMBER_FLICK
        base += SpellId.ARCANE_BOLT
    }
    return base
}

fun getSpellPower(spell: SpellDef, player: PlayerState): Int {
    val equipMagic = player.equipment.values.sumOf { it.magicBonus ?: 0 } +
        getPlayerEquippedAugmentTotals(player).magicBonus
    val activeCompBonus = getCombinedCompanionPlayerBonuses(getActiveCompanions(player))
    val focusMult = getEffectiveFocusPowerMult(spell, player)
    return ((spell.basePower +
        (player.skills[SkillId.MAGERY] ?: 0.0) * spell.mageryScale +
        (equipMagic + activeCompBonus.magicBonus) * spell.equipScale) * focusMult).roundToInt()
}

fun getSpellReagentSaveChance(spell: SpellDef, magerySkill: Double): Double {
    if (spell.castReagents.isEmpty()) return 1.0
    val surplus = max(0.0, magerySkill - spell.minMagery)
    return min(0.55, surplus * 0.01)
}

data class BonusReagentDrop(val templateId: String, val chance: Double)

fun getBonusMonsterReagentDrop(kind: EnemyKind, isBoss: Boolean = false): BonusReagentDrop? = when (kind) {
    EnemyKind.CRAB -> BonusReagentDrop("spider_venom", if (isBoss) 1.0 else 0.62)
    EnemyKind.LUMIMOTH, EnemyKind.STAR_FAWN, EnemyKind.THORN_SPRITE, EnemyKind.CRYSTAL_FOX ->
        BonusReagentDrop("fey_dust", if (isBoss) 1.0 else 0.6)
    EnemyKind.SKELETON, EnemyKind.LICH_LORD, EnemyKind.JELLY_WISP, EnemyKind.LANTERN_WISP, EnemyKind.GLOOM_STALKER ->
        BonusReagentDrop("ectoplasm", if (isBoss) 1.0 else 0.65)
    EnemyKind.EMBER_SALAMANDER, EnemyKind.ASH_WYVERN, EnemyKind.TIDE_DRAKE ->
        BonusReagentDrop("wyvern_scale", if (isBoss) 1.0 else 0.68)
    else -> null
}

data class FieldCraftRecipeDef(
    val id: String,
    val name: String,
    val categoryLabel: String,
    val outputId: String,
    val outputQty: Int,
    val skillUsed: SkillId,
    val minSkill: Double,
    val xpGain: Double,
    val inputs: List<Triple<String, String, Int>>,
    val description: String,
)

val FIELD_CRAFT_RECIPES: List<FieldCraftRecipeDef> = listOf(
    FieldCraftRecipeDef(
        "craft_bandage", "Linen Bandage", "Survival", "bandage", 2, SkillId.TAILORING, 0.0, 0.4,
        listOf(Triple("cured_hide", "Cured Hide", 1)),
        "Cut and bind clean strips from cured pelts to dress wounds in the wild.",
    ),
    FieldCraftRecipeDef(
        "craft_waterskin", "Spring Waterskin", "Survival", "spring_waterskin", 1, SkillId.TAILORING, 0.0, 0.4,
        listOf(Triple("cured_hide", "Cured Hide", 1)),
        "Stitch a supple hide flask ready for springs and long marches.",
    ),
    FieldCraftRecipeDef(
        "craft_rations", "Trail Rations", "Survival", "trail_rations", 2, SkillId.TAILORING, 0.0, 0.45,
        listOf(Triple("roasted_venison", "Roasted Venison", 1), Triple("wild_berries", "Wild Berries", 2)),
        "Dry and pack salted meat with tart berries into long-lasting rations.",
    ),
    FieldCraftRecipeDef(
        "craft_healing_potion", "Crimson Vial", "Alchemy", "healing_potion", 1, SkillId.MAGERY, 0.0, 0.5,
        listOf(Triple("arcane_herb", "Moonleaf Herb", 2), Triple("wild_berries", "Wild Berries", 1)),
        "Steep Moonleaf and crushed berries over camp embers into a healing tonic.",
    ),
    FieldCraftRecipeDef(
        "craft_mana_potion", "Sapphire Draught", "Alchemy", "mana_potion", 1, SkillId.MAGERY, 5.0, 0.55,
        listOf(Triple("arcane_herb", "Moonleaf Herb", 3)),
        "Distill concentrated Moonleaf essence to replenish arcane reserves.",
    ),
    FieldCraftRecipeDef(
        "craft_taming_treat", "Savory Beast Treat", "Taming Lure", "taming_treat", 2, SkillId.TAMING, 0.0, 0.4,
        listOf(Triple("wild_berries", "Wild Berries", 2)),
        "Press sweet trail berries into aromatic bites that calm timid beasts.",
    ),
    FieldCraftRecipeDef(
        "craft_silken_snare", "Silken Beast Snare", "Taming Lure", "silken_snare", 1, SkillId.TAMING, 15.0, 0.65,
        listOf(Triple("cured_hide", "Cured Hide", 2), Triple("oak_timber", "Oak Timber", 1)),
        "Braid supple hide cord onto a stave toggle to tame swift predators.",
    ),
    FieldCraftRecipeDef(
        "craft_rune_tether", "Runed Binding Sigil", "Taming Lure", "rune_tether", 1, SkillId.TAMING, 30.0, 0.85,
        listOf(Triple("yew_timber", "Yew Heartwood", 1), Triple("arcane_herb", "Moonleaf Herb", 2)),
        "Carve Yew Heartwood and anoint it with Moonleaf to bind fey or shadow beasts.",
    ),
    FieldCraftRecipeDef(
        "craft_ember_lure", "Ember-Spice Lure", "Taming Lure", "ember_lure", 1, SkillId.TAMING, 40.0, 0.95,
        listOf(Triple("coal", "Forge Coal", 2), Triple("arcane_herb", "Moonleaf Herb", 1)),
        "Blend smoldering coal dust with fragrant leaf to entice salamanders and drakes.",
    ),
    FieldCraftRecipeDef(
        "craft_soul_seal", "Sovereign Soul-Seal", "Taming Lure", "soul_seal", 1, SkillId.TAMING, 55.0, 1.25,
        listOf(Triple("mithril_ingot", "Mithril Ingot", 1), Triple("obsidian_shard", "Obsidian Shard", 1), Triple("arcane_herb", "Moonleaf Herb", 1)),
        "Etch a mithril-obsidian sigil capable of binding apex arcane sovereigns.",
    ),
    FieldCraftRecipeDef(
        "craft_bait_grub", "Grub & Berry Bait", "Fishing Bait", "bait_grub", 4, SkillId.FISHING, 0.0, 0.35,
        listOf(Triple("wild_berries", "Wild Berries", 2), Triple("cured_hide", "Cured Hide", 1)),
        "Lv 0 Lure. Boosts Stream & Brook fish (x2.2) and +14% Bite Speed.",
    ),
    FieldCraftRecipeDef(
        "craft_lure_cricket", "Marsh Cricket Paste", "Fishing Bait", "lure_cricket_paste", 4, SkillId.FISHING, 10.0, 0.45,
        listOf(Triple("wild_berries", "Wild Berries", 2), Triple("arcane_herb", "Moonleaf Herb", 1)),
        "Lv 10 Lure. Targets Marsh & Lake fish (x2.4), +16% Bite Speed & -20% Trash.",
    ),
    FieldCraftRecipeDef(
        "craft_lure_copper", "Copper Spinner Lure", "Fishing Bait", "lure_copper", 3, SkillId.FISHING, 15.0, 0.65,
        listOf(Triple("copper_ingot", "Copper Ingot", 1), Triple("oak_timber", "Oak Timber", 1)),
        "Lv 15 Lure. Flashing copper spoons (+16% Wild/Rare Luck, Stream x1.9).",
    ),
    FieldCraftRecipeDef(
        "craft_lure_sardine", "Salted Sardine Plug", "Fishing Bait", "lure_sardine_plug", 4, SkillId.FISHING, 25.0, 0.72,
        listOf(Triple("fish_minnow", "Silverwind Minnow", 2), Triple("oak_timber", "Oak Timber", 1)),
        "Lv 25 Lure. Targets Coastal & Reef fish (x2.6) and +16% Trophy Weight.",
    ),
    FieldCraftRecipeDef(
        "craft_lure_magnet", "Magnetized Salvage Hook", "Fishing Bait", "lure_magnet_hook", 3, SkillId.TINKERING, 20.0, 0.80,
        listOf(Triple("iron_ingot", "Iron Ingot", 1), Triple("copper_ingot", "Copper Ingot", 1)),
        "Lv 30 Lure. +24% Sunken Chests, Bottled Maps & Relics, +4% Lore Scrolls.",
    ),
    FieldCraftRecipeDef(
        "craft_lure_cinder", "Cinder-Ash Spoon", "Fishing Bait", "lure_cinder_spoon", 3, SkillId.FISHING, 40.0, 0.88,
        listOf(Triple("coal", "Forge Coal", 2), Triple("iron_ingot", "Iron Ingot", 1)),
        "Lv 40 Lure. Targets Thermal & Highland fish (x2.8) with +22% Tier Luck.",
    ),
    FieldCraftRecipeDef(
        "craft_lure_fey", "Luminous Fey-Fly", "Fishing Bait", "lure_fey", 3, SkillId.FISHING, 45.0, 0.92,
        listOf(Triple("fey_dust", "Luminous Fey-Pollen", 1), Triple("yew_timber", "Yew Heartwood", 1)),
        "Lv 45 Lure. Attracts Mystic & Dusk/Night fish (x2.5) and Sunken Lore Scrolls.",
    ),
    FieldCraftRecipeDef(
        "craft_lure_mithril", "Mithril Deep-Jig", "Fishing Bait", "lure_mithril", 3, SkillId.FISHING, 60.0, 1.15,
        listOf(Triple("mithril_ingot", "Mithril Ingot", 1), Triple("taming_treat", "Savory Beast Treat", 1)),
        "Lv 60 Lure. Heavy mithril jig (+34% Mythic/Apex Luck, +16% Sunken Relics).",
    ),
    FieldCraftRecipeDef(
        "craft_lure_siren", "Cursed Siren Chum", "Fishing Bait", "lure_siren_chum", 3, SkillId.FISHING, 70.0, 1.25,
        listOf(Triple("ectoplasm", "Spectral Ectoplasm", 1), Triple("fish_moonbass", "Moonscale Bass", 1)),
        "Lv 70 Lure. +14% Haunted Sunken Catches, Abyssal fish x2.6 & +10% Apex Odds.",
    ),
    FieldCraftRecipeDef(
        "craft_lure_astral", "Astral Starlight Lure", "Fishing Bait", "lure_astral_star", 3, SkillId.FISHING, 85.0, 1.45,
        listOf(Triple("mithril_ingot", "Mithril Ingot", 1), Triple("obsidian_shard", "Obsidian Shard", 1), Triple("fey_dust", "Luminous Fey-Pollen", 1)),
        "Lv 85 Pinnacle Lure. +22% Apex Tier V Fish, +36% Trophy Weight & +34% Bite Speed.",
    ),

    // --- ANGLER GEAR & LEVEL-GATED RODS ---
    FieldCraftRecipeDef(
        "craft_rod_oak", "Oak Angler's Rod", "Angler Gear", "oak_fishing_rod", 1, SkillId.FISHING, 0.0, 0.50,
        listOf(Triple("oak_timber", "Oak Timber", 2), Triple("cured_hide", "Cured Hide", 1)),
        "Lv 0 Rod. Starter Oak rod (+8% Bite Speed, +6% Luck).",
    ),
    FieldCraftRecipeDef(
        "craft_rod_copper", "Copper-Reel River Rod", "Angler Gear", "copper_fishing_rod", 1, SkillId.FISHING, 15.0, 0.85,
        listOf(Triple("oak_timber", "Oak Timber", 2), Triple("copper_ingot", "Copper Ingot", 2)),
        "Lv 15 Rod. Copper-spooled rod (+14% Bite Speed, -14% Trash).",
    ),
    FieldCraftRecipeDef(
        "craft_rod_yew", "Yew Tidecaster Rod", "Angler Gear", "yew_fishing_rod", 1, SkillId.FISHING, 30.0, 1.15,
        listOf(Triple("yew_timber", "Yew Heartwood", 2), Triple("iron_ingot", "Iron Ingot", 2)),
        "Lv 30 Rod. Coastal caster (+20% Bite Speed, +14% Trophy Weight).",
    ),
    FieldCraftRecipeDef(
        "craft_rod_steel", "Steel-Spine Deep Rod", "Angler Gear", "steel_fishing_rod", 1, SkillId.FISHING, 45.0, 1.45,
        listOf(Triple("yew_timber", "Yew Heartwood", 2), Triple("steel_ingot", "Steel Ingot", 2)),
        "Lv 45 Rod. Deepwater rod (+25% Bite Speed, +12% Sunken Treasure, -30% Trash).",
    ),
    FieldCraftRecipeDef(
        "craft_rod_mithril", "Mithril Runecaster Rod", "Angler Gear", "mithril_fishing_rod", 1, SkillId.FISHING, 65.0, 1.85,
        listOf(Triple("mithril_ingot", "Mithril Ingot", 2), Triple("yew_timber", "Yew Heartwood", 2), Triple("fey_dust", "Luminous Fey-Pollen", 1)),
        "Lv 65 Rod. Runed mithril rod (+31% Speed, +32% Luck, Cursed-Hex Ward).",
    ),
    FieldCraftRecipeDef(
        "craft_rod_astral", "Astral Sovereign Rod", "Angler Gear", "astral_fishing_rod", 1, SkillId.FISHING, 85.0, 2.35,
        listOf(Triple("obsidian_shard", "Obsidian Shard", 2), Triple("mithril_ingot", "Mithril Ingot", 2), Triple("ectoplasm", "Spectral Ectoplasm", 2)),
        "Lv 85 Pinnacle Rod. (+38% Speed, +20% Apex Odds, Cursed-Hex Ward).",
    ),
    FieldCraftRecipeDef(
        "craft_angler_straw_hat", "Woven Straw Angler Hat", "Angler Gear", "angler_straw_hat", 1, SkillId.TAILORING, 5.0, 0.65,
        listOf(Triple("oak_timber", "Oak Timber", 1), Triple("cured_hide", "Cured Hide", 1)),
        "Fishing Lv 5 Headgear. Wide-brimmed angler hat (+6% Speed, -8% Trash). Visible on sprite.",
    ),
    FieldCraftRecipeDef(
        "craft_angler_oilskin_hat", "Waxed Oilskin Sou'wester", "Angler Gear", "angler_oilskin_hat", 1, SkillId.TAILORING, 20.0, 1.05,
        listOf(Triple("cured_hide", "Cured Hide", 3), Triple("lantern_oil", "Refined Lantern Oil", 1)),
        "Fishing Lv 25 Headgear. Stormproof rain hat (Rain/Storm Mastery, +10% Luck). Visible on sprite.",
    ),
    FieldCraftRecipeDef(
        "craft_angler_bicorne", "Tidecaller Bicorne", "Angler Gear", "angler_tidecaller_bicorne", 1, SkillId.TAILORING, 40.0, 1.45,
        listOf(Triple("cured_hide", "Cured Hide", 3), Triple("steel_ingot", "Steel Ingot", 1), Triple("fey_dust", "Luminous Fey-Pollen", 1)),
        "Fishing Lv 50 Headgear. Sea-captain hat (+12% Sunken Treasure, Coastal Boost). Visible on sprite.",
    ),
    FieldCraftRecipeDef(
        "craft_angler_marsh_waders", "Leather Marsh Waders", "Angler Gear", "angler_marsh_waders", 1, SkillId.TAILORING, 10.0, 0.80,
        listOf(Triple("cured_hide", "Cured Hide", 3), Triple("copper_ingot", "Copper Ingot", 1)),
        "Fishing Lv 10 Legs. Waterproof hip-waders (-18% Trash, Marsh Boost). Visible on sprite.",
    ),
    FieldCraftRecipeDef(
        "craft_angler_river_boots", "Iron-Studded River Boots", "Angler Gear", "angler_river_boots", 1, SkillId.BLACKSMITHING, 30.0, 1.25,
        listOf(Triple("cured_hide", "Cured Hide", 2), Triple("iron_ingot", "Iron Ingot", 2)),
        "Fishing Lv 35 Legs. Heavy wading boots (+16% Trophy Weight, -24% Trash). Visible on sprite.",
    ),
    FieldCraftRecipeDef(
        "craft_angler_bobber_charm", "Brass Bobber Charm", "Angler Gear", "angler_bobber_charm", 1, SkillId.TINKERING, 10.0, 0.75,
        listOf(Triple("copper_ingot", "Copper Ingot", 1), Triple("oak_timber", "Oak Timber", 1)),
        "Fishing Lv 10 Necklace. Bobber pendant (+10% Bite Speed, +5% Luck). Visible on sprite.",
    ),
    FieldCraftRecipeDef(
        "craft_angler_seaglass", "Sea-Glass Luck Pendant", "Angler Gear", "angler_seaglass_pendant", 1, SkillId.TINKERING, 25.0, 1.15,
        listOf(Triple("yew_timber", "Yew Heartwood", 1), Triple("fey_dust", "Luminous Fey-Pollen", 1), Triple("copper_ingot", "Copper Ingot", 1)),
        "Fishing Lv 30 Necklace. Sea-glass charm (+14% Sunken Treasure & Bottles). Visible on sprite.",
    ),

    // --- TRASH SALVAGE & RECYCLING RECIPES ---
    FieldCraftRecipeDef(
        "salvage_soggy_boot", "Salvage Waterlogged Boot", "Trash Salvage", "cured_hide", 1, SkillId.TAILORING, 0.0, 0.35,
        listOf(Triple("trash_soggy_boot", "Waterlogged Boot", 1)),
        "Strip usable leather panels from a fished-up Waterlogged Boot into 1x Cured Hide.",
    ),
    FieldCraftRecipeDef(
        "salvage_rusty_tin", "Melt Barnacle-Crusted Tin", "Trash Salvage", "copper_ore", 1, SkillId.TINKERING, 0.0, 0.35,
        listOf(Triple("trash_rusty_tin", "Barnacle-Crusted Tin", 1)),
        "Scrape barnacles and reclaim 1x Copper Ore scrap from a rusty tin.",
    ),
    FieldCraftRecipeDef(
        "salvage_driftwood", "Mill Soggy Driftwood", "Trash Salvage", "oak_timber", 1, SkillId.LUMBERJACKING, 0.0, 0.35,
        listOf(Triple("trash_driftwood", "Soggy Driftwood", 1)),
        "Dry and split Soggy Driftwood into 1x serviceable Oak Timber.",
    ),
    FieldCraftRecipeDef(
        "salvage_tangled_net", "Unravel Tangled Net", "Trash Salvage", "bandage", 2, SkillId.TAILORING, 0.0, 0.40,
        listOf(Triple("trash_tangled_net", "Tangled Fishing Net", 1)),
        "Wash and reweave hemp net cordage into 2x Linen Bandages.",
    ),
    FieldCraftRecipeDef(
        "salvage_bent_hook", "Reclaim Bent Iron Hook", "Trash Salvage", "iron_ore", 1, SkillId.BLACKSMITHING, 0.0, 0.40,
        listOf(Triple("trash_bent_hook", "Bent Iron Hook", 1)),
        "Straighten and smelt Bent Iron Hooks back into 1x Iron Ore.",
    ),
    FieldCraftRecipeDef(
        "salvage_cracked_lantern", "Drain Cracked Lantern", "Trash Salvage", "lantern_oil", 1, SkillId.TINKERING, 0.0, 0.45,
        listOf(Triple("trash_cracked_lantern", "Cracked Harbor Lantern", 1)),
        "Filter residual harbor oil from a Cracked Lantern into 1x Refined Lantern Oil.",
    ),
    FieldCraftRecipeDef(
        "salvage_kelp_bundle", "Mash Kelp Into Bait", "Trash Salvage", "bait_grub", 3, SkillId.FISHING, 0.0, 0.35,
        listOf(Triple("trash_kelp_bundle", "Tangled Kelp Bundle", 1)),
        "Shake river-grubs from wet kelp and mash into 3x Grub & Berry Bait.",
    ),
    FieldCraftRecipeDef(
        "salvage_split_oar", "Char Split Oar Blade", "Trash Salvage", "coal", 2, SkillId.BLACKSMITHING, 0.0, 0.40,
        listOf(Triple("trash_split_oar", "Split Oar Blade", 1)),
        "Char hardwood oar splinters into 2x Forge Coal for smelting.",
    ),
    FieldCraftRecipeDef(
        "craft_seared_fillet", "Seared River Fillet", "Angler Fare", "seared_fillet", 2, SkillId.FISHING, 0.0, 0.45,
        listOf(Triple("fish_trout", "Brook Trout", 1), Triple("wild_berries", "Wild Berries", 1)),
        "Pan-sear freshly landed trout with tart berries into hearty camp fillets.",
    ),
    FieldCraftRecipeDef(
        "craft_harbor_chowder", "Spiced Harbor Chowder", "Angler Fare", "harbor_chowder", 2, SkillId.FISHING, 25.0, 0.75,
        listOf(Triple("fish_pike", "River Pike", 1), Triple("spring_waterskin", "Spring Waterskin", 1), Triple("wild_berries", "Wild Berries", 1)),
        "Simmer River Pike in spring water and wild herbs for heavy Health, Mana, Food & Water restoration.",
    ),
    FieldCraftRecipeDef(
        "craft_fish_oil_treat", "Fish-Oil Beast Treats", "Taming Lure", "taming_treat", 3, SkillId.TAMING, 5.0, 0.5,
        listOf(Triple("fish_minnow", "Silverwind Minnow", 2)),
        "Smoke Silverwind Minnows into fragrant jerky treats beloved by wolves, crabs, and drakes.",
    ),
    FieldCraftRecipeDef(
        "craft_moonscale_elixir", "Moonscale Mana Infusion", "Alchemy", "mana_potion", 2, SkillId.ALCHEMY, 20.0, 0.9,
        listOf(Triple("fish_moonbass", "Moonscale Bass", 1), Triple("arcane_herb", "Moonleaf Herb", 1)),
        "Extract luminous Moonscale essence with Moonleaf into potent Sapphire Draughts.",
    ),
    FieldCraftRecipeDef(
        "craft_fire_ward", "Fire-Ward Draught", "Alchemy", "elixir_fire_ward", 1, SkillId.ALCHEMY, 5.0, 0.7,
        listOf(Triple("arcane_herb", "Moonleaf Herb", 2), Triple("coal", "Forge Coal", 1)),
        "Steep cooling herbs over ember-ash to negate Caldera heatwaves & cut elemental damage.",
    ),
    FieldCraftRecipeDef(
        "craft_frost_skin", "Frost-Skin Tonic", "Alchemy", "elixir_frost_skin", 1, SkillId.ALCHEMY, 15.0, 0.85,
        listOf(Triple("arcane_herb", "Moonleaf Herb", 2), Triple("iron_ore", "Iron Ore", 1)),
        "Mineral frost suspension resisting blizzards and granting +8 Defense for 3.5m.",
    ),
    FieldCraftRecipeDef(
        "craft_stamina_surge", "Windstrider Elixir", "Alchemy", "elixir_stamina_surge", 1, SkillId.ALCHEMY, 0.0, 0.6,
        listOf(Triple("wild_berries", "Wild Berries", 2), Triple("arcane_herb", "Moonleaf Herb", 1)),
        "Tart herbal stimulant granting +14% Move Speed & +45% Stamina Regen for 3m.",
    ),
    FieldCraftRecipeDef(
        "craft_venom_edge", "Venom-Edge Phial", "Alchemy", "elixir_venom_edge", 1, SkillId.ALCHEMY, 25.0, 0.95,
        listOf(Triple("spider_venom", "Venomous Fang Sac", 1), Triple("arcane_herb", "Moonleaf Herb", 1)),
        "Distilled weapon coating adding +22% Weapon/Bow DMG and slowing targets for 3m.",
    ),
    FieldCraftRecipeDef(
        "craft_treasure_luck", "Gilded Seeker Draught", "Alchemy", "elixir_treasure_luck", 1, SkillId.ALCHEMY, 35.0, 1.15,
        listOf(Triple("fey_dust", "Luminous Fey-Pollen", 1), Triple("fish_carp", "Amber Carp", 1)),
        "Golden seeker brew boosting Fishing tier luck, treasure map & relic odds for 4m.",
    ),
    FieldCraftRecipeDef(
        "craft_cooked_steak_herb", "Herb-Crusted Venison", "Cooking", "cooked_steak_herb", 2, SkillId.COOKING, 0.0, 0.65,
        listOf(Triple("roasted_venison", "Roasted Venison", 1), Triple("arcane_herb", "Moonleaf Herb", 1)),
        "Sear venison with fragrant herbs for 85 Food + 4m +15 Max HP & +12% DMG buff.",
    ),
    FieldCraftRecipeDef(
        "craft_cooked_sunfish_fillet", "Pan-Seared Sunfish", "Cooking", "seared_fillet", 2, SkillId.COOKING, 0.0, 0.55,
        listOf(Triple("fish_sunfish", "Spotted Sunfish", 1), Triple("wild_berries", "Wild Berries", 1)),
        "Crisp camp fillets from Spotted Sunfish and berries.",
    ),
    FieldCraftRecipeDef(
        "craft_spiced_moonbass", "Spiced Moonbass Platter", "Cooking", "spiced_moonbass_plate", 2, SkillId.COOKING, 20.0, 0.9,
        listOf(Triple("fish_moonbass", "Moonscale Bass", 1), Triple("arcane_herb", "Moonleaf Herb", 1)),
        "Poach Moonscale Bass in aromatic leaf for 45 MP + 4m Spell Power & Clarity buff.",
    ),
    FieldCraftRecipeDef(
        "craft_angler_crown_chowder", "Captain's Feast Chowder", "Cooking", "angler_crown_chowder", 2, SkillId.COOKING, 45.0, 1.35,
        listOf(Triple("fish_sturgeon", "Gilded Leviathan Sturgeon", 1), Triple("spring_waterskin", "Spring Waterskin", 1), Triple("arcane_herb", "Moonleaf Herb", 1)),
        "Trophy sturgeon feast granting full Food/Water, +25 lb Carry Cap, +10% All DMG & Storm Ward for 5m.",
    ),
    FieldCraftRecipeDef(
        "craft_copper_arrows", "Copper-Tipped Arrows", "Archery", "copper_arrow", 15, SkillId.ARCHERY, 0.0, 0.5,
        listOf(Triple("oak_timber", "Oak Timber", 1), Triple("copper_ingot", "Copper Ingot", 1)),
        "Fletch 15 copper-tipped hunting arrows (+4 Bow DMG).",
    ),
    FieldCraftRecipeDef(
        "craft_iron_arrows", "Bodkin Iron Arrows", "Archery", "iron_arrow", 15, SkillId.ARCHERY, 20.0, 0.8,
        listOf(Triple("oak_timber", "Oak Timber", 1), Triple("iron_ingot", "Iron Ingot", 1)),
        "Fletch 15 armor-piercing iron bodkins (+8 Bow DMG).",
    ),
    FieldCraftRecipeDef(
        "craft_mithril_arrows", "Mithril Broadheads", "Archery", "mithril_arrow", 15, SkillId.ARCHERY, 50.0, 1.2,
        listOf(Triple("yew_timber", "Yew Heartwood", 1), Triple("mithril_ingot", "Mithril Ingot", 1)),
        "Fletch 15 razor-winged mithril arrows (+14 Bow/Crossbow DMG & +5% Ranged Crit).",
    ),
    FieldCraftRecipeDef(
        "craft_arrow_fire", "Ember-Tipped Arrows", "Archery", "arrow_fire", 12, SkillId.ARCHERY, 10.0, 0.7,
        listOf(Triple("oak_timber", "Oak Timber", 1), Triple("coal", "Forge Coal", 1), Triple("copper_ingot", "Copper Ingot", 1)),
        "Fletch 12 pitch-ember arrows (+10 DMG & fiery splash burst on impact).",
    ),
    FieldCraftRecipeDef(
        "craft_arrow_frost", "Rime-Tipped Arrows", "Archery", "arrow_frost", 12, SkillId.ARCHERY, 15.0, 0.75,
        listOf(Triple("oak_timber", "Oak Timber", 1), Triple("arcane_herb", "Moonleaf Herb", 1), Triple("iron_ore", "Iron Ore", 1)),
        "Fletch 12 frosted arrowheads (+9 DMG, chills foes & inflicts Armor Sunder).",
    ),
    FieldCraftRecipeDef(
        "craft_arrow_venom", "Venom-Tipped Arrows", "Archery", "arrow_venom", 12, SkillId.ARCHERY, 20.0, 0.85,
        listOf(Triple("oak_timber", "Oak Timber", 1), Triple("spider_venom", "Venomous Fang Sac", 1)),
        "Fletch 12 grooved toxin arrows (+9 DMG & inflicts stacking Poison DoT).",
    ),
    FieldCraftRecipeDef(
        "craft_arrow_silver", "Silvered Bane Arrows", "Archery", "arrow_silver", 12, SkillId.ARCHERY, 30.0, 1.0,
        listOf(Triple("yew_timber", "Yew Heartwood", 1), Triple("fey_dust", "Luminous Fey-Pollen", 1), Triple("iron_ingot", "Iron Ingot", 1)),
        "Fletch 12 sanctified silver arrows (+11 DMG, +45% vs Undead & Spectral foes).",
    ),
    FieldCraftRecipeDef(
        "craft_oil_fire", "Cinder-Flame Blade Oil", "Blade Oils", "oil_fire", 2, SkillId.ALCHEMY, 5.0, 0.7,
        listOf(Triple("coal", "Forge Coal", 1), Triple("arcane_herb", "Moonleaf Herb", 1)),
        "Distill 2 phials of fiery blade oil (+18% melee DMG & ember bursts for 3m).",
    ),
    FieldCraftRecipeDef(
        "craft_oil_frost", "Rime-Frost Blade Oil", "Blade Oils", "oil_frost", 2, SkillId.ALCHEMY, 12.0, 0.8,
        listOf(Triple("arcane_herb", "Moonleaf Herb", 1), Triple("iron_ore", "Iron Ore", 1)),
        "Distill 2 phials of rime oil (+14% melee DMG, chill slow & Armor Sunder for 3m).",
    ),
    FieldCraftRecipeDef(
        "craft_oil_venom", "Viper-Venom Blade Oil", "Blade Oils", "oil_venom", 2, SkillId.ALCHEMY, 18.0, 0.85,
        listOf(Triple("spider_venom", "Venomous Fang Sac", 1), Triple("arcane_herb", "Moonleaf Herb", 1)),
        "Distill 2 phials of toxin oil (+12% melee DMG & stacking Poison DoT for 3m).",
    ),
    FieldCraftRecipeDef(
        "craft_oil_silver", "Silvered Bane Oil", "Blade Oils", "oil_silver", 2, SkillId.ALCHEMY, 25.0, 1.0,
        listOf(Triple("fey_dust", "Luminous Fey-Pollen", 1), Triple("iron_ingot", "Iron Ingot", 1)),
        "Distill 2 phials of sanctified silver oil (+15% DMG; +45% vs Undead & Spectral foes for 3m).",
    ),
    FieldCraftRecipeDef(
        "craft_lockpicks", "Tempered Lockpicks", "Tinkering", "lockpick", 4, SkillId.TINKERING, 0.0, 0.55,
        listOf(Triple("iron_ingot", "Iron Ingot", 1)),
        "File 4 spring-steel lockpicks for opening locked dungeon & frontier chests.",
    ),
    FieldCraftRecipeDef(
        "craft_repair_kit", "Whetstone Repair Kit", "Tinkering", "repair_kit", 2, SkillId.TINKERING, 0.0, 0.65,
        listOf(Triple("copper_ingot", "Copper Ingot", 1), Triple("cured_hide", "Cured Hide", 1)),
        "Assemble 2 travel repair kits that restore +45 Durability to equipped or Worn gear.",
    ),
    FieldCraftRecipeDef(
        "craft_lantern_oil", "Sun-Glow Lantern Oil", "Tinkering", "lantern_oil", 2, SkillId.TINKERING, 10.0, 0.65,
        listOf(Triple("fish_minnow", "Silverwind Minnow", 1), Triple("coal", "Forge Coal", 1)),
        "Render clear fish-oil fuel for bright night vision and +12% nocturnal Crit.",
    ),
    FieldCraftRecipeDef(
        "craft_saddlebag", "Reinforced Saddlebags", "Tinkering", "leather_saddlebag", 1, SkillId.TINKERING, 15.0, 1.0,
        listOf(Triple("cured_hide", "Cured Hide", 4), Triple("iron_ingot", "Iron Ingot", 1)),
        "Use from Pack to permanently raise Carry Weight capacity (+18 lb per tier, up to +54 lb).",
    ),
    FieldCraftRecipeDef(
        "craft_runestone", "Carved Runestone", "Runecraft", "blank_runestone", 2, SkillId.RUNECRAFT, 0.0, 0.8,
        listOf(Triple("fey_dust", "Luminous Fey-Pollen", 1), Triple("iron_ore", "Iron Ore", 1)),
        "Channel Fey-Pollen into dressed ironstone for permanent Runecraft weapon & armor etching.",
    ),
    FieldCraftRecipeDef(
        "craft_waystone_charge", "Waystone Aether-Charge", "Runecraft", "waystone_charge", 2, SkillId.RUNECRAFT, 0.0, 0.65,
        listOf(Triple("arcane_herb", "Moonleaf Herb", 1), Triple("copper_ore", "Copper Ore", 1)),
        "Condense Moonleaf essence into copper ley-sparks. Consumed 1 per fast-travel jump between Attuned Waystones.",
    ),
    FieldCraftRecipeDef(
        "craft_campfire_kit", "Frontier Campfire & Bedroll Kit", "Survival", "campfire_kit", 1, SkillId.TAILORING, 0.0, 0.6,
        listOf(Triple("oak_timber", "Oak Timber", 2), Triple("cured_hide", "Cured Hide", 1)),
        "Bundle seasoned kindling and a hide bedroll. Deploy outdoors for a 3m campfire (smelting, cooking, warmth & rest).",
    ),
    FieldCraftRecipeDef(
        "craft_valenford_pie", "Valenford Golden Hearth-Pie", "Regional Fare", "valenford_hearth_pie", 2, SkillId.COOKING, 5.0, 0.75,
        listOf(Triple("hearth_bread", "Hearth Bread", 1), Triple("roasted_venison", "Roasted Venison", 1)),
        "Valenford tavern favorite granting +42 HP, 75 Food, 22 Rest & 8m Hearth-Feast (+15 HP, +12% DMG).",
    ),
    FieldCraftRecipeDef(
        "craft_elderwood_stew", "Elderwood Moon-Herb Stew", "Regional Fare", "elderwood_venison_stew", 2, SkillId.COOKING, 10.0, 0.8,
        listOf(Triple("roasted_venison", "Roasted Venison", 1), Triple("arcane_herb", "Moonleaf Herb", 1), Triple("wild_berries", "Wild Berries", 1)),
        "Whispering Woods ranger stew granting +38 HP, +30 Stam, 70 Food & 8m Sylvan Stride (+14% Speed, +45% Stam Regen).",
    ),
    FieldCraftRecipeDef(
        "craft_ironcrag_stout", "Ironcrag Malt & Stone-Ale", "Regional Fare", "ironcrag_miner_stout", 2, SkillId.COOKING, 15.0, 0.85,
        listOf(Triple("spring_waterskin", "Spring Waterskin", 1), Triple("hearth_bread", "Hearth Bread", 1), Triple("wild_berries", "Wild Berries", 1)),
        "Highland miner stout granting +30 HP, 65 Water & 8m Highland Grit (+8 Defense & Blizzard Immunity).",
    ),
    FieldCraftRecipeDef(
        "craft_sunlit_bisque", "Sunlit Harbor Saffron Bisque", "Regional Fare", "sunlit_saffron_bisque", 2, SkillId.COOKING, 20.0, 0.9,
        listOf(Triple("fish_snapper", "Coastal Snapper", 1), Triple("spring_waterskin", "Spring Waterskin", 1), Triple("arcane_herb", "Moonleaf Herb", 1)),
        "Sunlit Harbor delicacy granting +36 HP, +32 MP, 65 Food & 8m Mariner's Fortune (+35% Fishing & Treasure Luck).",
    ),
    FieldCraftRecipeDef(
        "craft_caldera_chili", "Caldera Cinder-Pepper Roast", "Regional Fare", "caldera_cinder_chili", 2, SkillId.COOKING, 30.0, 1.05,
        listOf(Triple("roasted_venison", "Roasted Venison", 1), Triple("fish_cinderloach", "Cinder-Fin Loach", 1)),
        "Volcanic outpost roast granting +46 HP, 75 Food & 8m Basalt Ward (Heatwave Immunity & -35% Fire DMG).",
    ),
    FieldCraftRecipeDef(
        "craft_ruins_nectar", "Sanctum Astral Nectar", "Regional Fare", "ruins_astral_nectar", 2, SkillId.ALCHEMY, 30.0, 1.1,
        listOf(Triple("fey_dust", "Luminous Fey-Pollen", 1), Triple("spring_waterskin", "Spring Waterskin", 1), Triple("arcane_herb", "Moonleaf Herb", 1)),
        "Luminous archivist draught granting +55 MP, 65 Water & 8m Astral Clarity (+20% Spell DMG & +50% MP Regen).",
    ),
) + SURVIVAL_CAMP_CRAFT_RECIPES + CRAFTING_SYNERGY_RECIPES + CARTOGRAPHY_FIELD_CRAFT_RECIPES + HOMESTEAD_FIELD_CRAFT_RECIPES + SUBTERFUGE_FIELD_CRAFT_RECIPES + HARVESTING_FIELD_CRAFT_RECIPES
