package com.example.game.data

import com.example.game.model.*
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Mainhand Arcane Focus perks & 40-spell Grimoire Expansion.
 * Every magic-able item is strictly a Mainhand (EquipSlot.WEAPON) equip,
 * preventing simultaneous melee and spellcasting.
 */
data class ArcaneFocusPerk(
    val archetype: ItemArchetype,
    val label: String,
    val badge: String,
    val cooldownMult: Double = 1.0,
    val manaCostMult: Double = 1.0,
    val critBonus: Double = 0.0,
    val aoeRadiusMult: Double = 1.0,
    val allPowerMult: Double = 1.0,
    val elementalShadowPowerMult: Double = 1.0,
    val lightUtilityPowerMult: Double = 1.0,
    val reagentSaveBonus: Double = 0.0,
    val mageryXpMult: Double = 1.0,
    val bonusMaxMana: Int = 0,
    val perkSummary: String,
)

val ARCANE_FOCUS_PERKS: Map<ItemArchetype, ArcaneFocusPerk> = mapOf(
    ItemArchetype.WAND to ArcaneFocusPerk(
        archetype = ItemArchetype.WAND,
        label = "Arcane Wand",
        badge = "Swift Cast",
        cooldownMult = 0.80,
        critBonus = 0.15,
        perkSummary = "-20% Spell Cooldown · +15% Spell Crit",
    ),
    ItemArchetype.ARCANE_ORB to ArcaneFocusPerk(
        archetype = ItemArchetype.ARCANE_ORB,
        label = "Crystal Orb",
        badge = "Resonant",
        manaCostMult = 0.82,
        aoeRadiusMult = 1.15,
        perkSummary = "-18% Mana Cost · +15% AoE & Chain Reach",
    ),
    ItemArchetype.SCEPTER to ArcaneFocusPerk(
        archetype = ItemArchetype.SCEPTER,
        label = "Runed Scepter",
        badge = "Sanctified",
        lightUtilityPowerMult = 1.18,
        reagentSaveBonus = 0.12,
        perkSummary = "+18% Light & Utility Power · +12% Reagent Save",
    ),
    ItemArchetype.GRIMOIRE to ArcaneFocusPerk(
        archetype = ItemArchetype.GRIMOIRE,
        label = "Magic Tome",
        badge = "Scholarly",
        allPowerMult = 1.15,
        reagentSaveBonus = 0.25,
        mageryXpMult = 1.15,
        perkSummary = "+15% Spell Power · +25% Reagent Save · +15% Magery XP",
    ),
    ItemArchetype.WARSTAFF to ArcaneFocusPerk(
        archetype = ItemArchetype.WARSTAFF,
        label = "Arcane Staff",
        badge = "Channeling",
        elementalShadowPowerMult = 1.24,
        bonusMaxMana = 25,
        perkSummary = "+24% Elemental & Shadow Power · +25 Max Mana",
    ),
)

val ARCANE_FOCUS_ARCHETYPES: Set<ItemArchetype> = ARCANE_FOCUS_PERKS.keys

fun isArcaneFocusArchetype(archetype: ItemArchetype?): Boolean =
    archetype != null && archetype in ARCANE_FOCUS_ARCHETYPES

fun isArcaneFocusItem(item: GameItem?): Boolean =
    item != null && isArcaneFocusArchetype(item.visuals?.archetype)

fun getEquippedArcaneFocus(player: PlayerState): GameItem? {
    val main = player.equipment[EquipSlot.WEAPON]
    return if (isArcaneFocusItem(main)) main else null
}

fun hasEquippedArcaneFocus(player: PlayerState): Boolean =
    getEquippedArcaneFocus(player) != null

fun getArcaneFocusPerk(player: PlayerState): ArcaneFocusPerk? =
    getEquippedArcaneFocus(player)?.visuals?.archetype?.let { ARCANE_FOCUS_PERKS[it] }

fun getArcaneFocusPerk(archetype: ItemArchetype?): ArcaneFocusPerk? =
    if (archetype != null) ARCANE_FOCUS_PERKS[archetype] else null

fun getEffectiveSpellManaCost(spell: SpellDef, player: PlayerState): Int {
    val perk = getArcaneFocusPerk(player)
    val mult = perk?.manaCostMult ?: 1.0
    return max(1, (spell.manaCost * mult).roundToInt())
}

fun getEffectiveSpellCooldown(spell: SpellDef, player: PlayerState): Double {
    val perk = getArcaneFocusPerk(player)
    val spdMod = (player.equipment[EquipSlot.WEAPON]?.speedMod ?: 1.0).coerceIn(0.8, 1.35)
    val mult = perk?.cooldownMult ?: 1.0
    return max(0.20, (spell.cooldown * mult) / spdMod)
}

fun getEffectiveSpellCritChance(player: PlayerState): Double {
    val magery = player.skills[SkillId.MAGERY] ?: 0.0
    val focusCrit = getArcaneFocusPerk(player)?.critBonus ?: 0.0
    val gearCrit = player.equipment.values.sumOf { it.critBonus ?: 0.0 }
    return (0.06 + magery * 0.0018 + focusCrit + gearCrit * 0.5).coerceIn(0.05, 0.55)
}

fun getEffectiveSpellAoeRadius(baseRadius: Double?, player: PlayerState): Double? {
    if (baseRadius == null) return null
    val mult = getArcaneFocusPerk(player)?.aoeRadiusMult ?: 1.0
    return baseRadius * mult
}

fun getEffectiveFocusPowerMult(spell: SpellDef, player: PlayerState): Double {
    val perk = getArcaneFocusPerk(player) ?: return 1.0
    val schoolMult = when (spell.school) {
        SpellSchool.ELEMENTAL, SpellSchool.SHADOW -> perk.elementalShadowPowerMult
        SpellSchool.LIGHT, SpellSchool.UTILITY -> perk.lightUtilityPowerMult
    }
    return perk.allPowerMult * schoolMult
}

fun getEffectiveFocusReagentSave(spell: SpellDef, player: PlayerState): Double {
    if (spell.castReagents.isEmpty()) return 1.0
    val magery = player.skills[SkillId.MAGERY] ?: 0.0
    val base = getSpellReagentSaveChance(spell, magery)
    val focusBonus = getArcaneFocusPerk(player)?.reagentSaveBonus ?: 0.0
    return min(0.82, base + focusBonus)
}

fun getEffectiveFocusXpMult(player: PlayerState): Double =
    getArcaneFocusPerk(player)?.mageryXpMult ?: 1.0

fun getFocusBonusMaxMana(player: PlayerState): Int =
    getArcaneFocusPerk(player)?.bonusMaxMana ?: 0

/** Ensures player.quickSpellSlots always has exactly 3 slots synced with knownSpells. */
fun ensureQuickSpellSlotsValid(player: PlayerState) {
    while (player.quickSpellSlots.size < 3) player.quickSpellSlots += null
    while (player.quickSpellSlots.size > 3) player.quickSpellSlots.removeAt(player.quickSpellSlots.lastIndex)
    for (i in 0 until 3) {
        val sp = player.quickSpellSlots[i]
        if (sp != null && sp !in player.knownSpells) {
            player.quickSpellSlots[i] = null
        }
    }
    // If all 3 slots are empty (fresh char or legacy save), populate gracefully
    if (player.quickSpellSlots.all { it == null } && player.knownSpells.isNotEmpty()) {
        val seed = buildList {
            if (player.activeSpellId in player.knownSpells) add(player.activeSpellId)
            for (p in player.pinnedSpells) {
                if (p in player.knownSpells && p !in this) add(p)
            }
            for (k in player.knownSpells) {
                if (k !in this) add(k)
            }
        }
        for (i in 0 until min(3, seed.size)) {
            player.quickSpellSlots[i] = seed[i]
        }
    }
}

fun assignQuickSpellSlot(player: PlayerState, slotIndex: Int, spellId: SpellId?): Boolean {
    if (slotIndex !in 0..2) return false
    ensureQuickSpellSlotsValid(player)
    if (spellId != null && spellId !in player.knownSpells) return false
    player.quickSpellSlots[slotIndex] = spellId
    if (spellId != null) {
        player.activeSpellId = spellId
    }
    return true
}

/**
 * 40 Spells across 5 Tiers (8 per tier: 5 Basic + 3 Rare/Hidden)
 * spanning Elemental, Light, Shadow, and Utility schools.
 */
val EXPANDED_SPELLS_LIST: List<SpellDef> = listOf(
    // ======================== TIER I: CANTRIP (Lv 0-4) ========================
    SpellDef(
        id = SpellId.SPARK_DART, name = "Spark Dart", tier = SpellTier.CANTRIP, kind = SpellKind.PROJECTILE,
        school = SpellSchool.UTILITY, availability = SpellAvailability.BASIC,
        minMagery = 0.0, manaCost = 6, cooldown = 0.36, basePower = 9, mageryScale = 0.28, equipScale = 0.58,
        color = "#38bdf8", starterKnown = true, castReagents = emptyList(),
        discoverySource = "Innate Cantrip (Known by all adventurers)",
        description = "Fires a swift spark of raw aether with zero reagent cost. Reliable for early Magery training.",
    ),
    SpellDef(
        id = SpellId.EMBER_FLICK, name = "Ember Flick", tier = SpellTier.CANTRIP, kind = SpellKind.PROJECTILE,
        school = SpellSchool.ELEMENTAL, availability = SpellAvailability.BASIC,
        minMagery = 0.0, manaCost = 7, cooldown = 0.42, basePower = 11, mageryScale = 0.30, equipScale = 0.62,
        color = "#fb923c", casterOriginKnown = true, castReagents = emptyList(),
        researchCost = SpellResearchCost(0.0, 18, listOf(ItemQuantity("coal", 1))),
        tutorCostGold = 20,
        discoverySource = "Known by Casters · Research at Magery 0 or learn from Valenford Tutors",
        description = "Snaps a searing coal-spark forward for brisk fire damage.",
    ),
    SpellDef(
        id = SpellId.FROST_NIP, name = "Frost Nip", tier = SpellTier.CANTRIP, kind = SpellKind.PROJECTILE,
        school = SpellSchool.ELEMENTAL, availability = SpellAvailability.BASIC,
        minMagery = 2.0, manaCost = 8, cooldown = 0.46, basePower = 10, mageryScale = 0.28, equipScale = 0.60,
        color = "#67e8f9", slowDuration = 2.0, castReagents = emptyList(),
        researchCost = SpellResearchCost(2.0, 22, listOf(ItemQuantity("arcane_herb", 1))),
        tutorCostGold = 24,
        discoverySource = "Research at Magery 2 or taught by Elara & Settlement Healers",
        description = "Flicks a shard of rime that bites flesh and chills foes for 2s.",
    ),
    SpellDef(
        id = SpellId.MEND_FLESH, name = "Lesser Mend", tier = SpellTier.CANTRIP, kind = SpellKind.SELF_HEAL,
        school = SpellSchool.LIGHT, availability = SpellAvailability.BASIC,
        minMagery = 0.0, manaCost = 13, cooldown = 1.9, basePower = 20, mageryScale = 0.40, equipScale = 0.62,
        color = "#34d399", starterKnown = true, castReagents = emptyList(),
        discoverySource = "Innate Cantrip Orison (Known by all adventurers)",
        description = "Weaves gentle restorative light to mend minor wounds immediately without reagents.",
    ),
    SpellDef(
        id = SpellId.UMBRAL_PIN, name = "Umbral Pin", tier = SpellTier.CANTRIP, kind = SpellKind.DRAIN_PROJ,
        school = SpellSchool.SHADOW, availability = SpellAvailability.BASIC,
        minMagery = 3.0, manaCost = 9, cooldown = 0.48, basePower = 10, mageryScale = 0.30, equipScale = 0.62,
        color = "#c084fc", lifeStealRatio = 0.20, castReagents = emptyList(),
        researchCost = SpellResearchCost(3.0, 24, listOf(ItemQuantity("arcane_herb", 1))),
        tutorCostGold = 28,
        discoverySource = "Research at Magery 3 or taught by Scholars & Alchemists",
        description = "Sends a needle of dusk that steals 20% of damage dealt as Health.",
    ),
    // Rare/Hidden Tier I
    SpellDef(
        id = SpellId.LUMINA_ORB, name = "Lumina Orb", tier = SpellTier.CANTRIP, kind = SpellKind.BUFF_AURA,
        school = SpellSchool.UTILITY, availability = SpellAvailability.HIDDEN_SHRINE,
        minMagery = 2.0, manaCost = 10, cooldown = 3.0, basePower = 12, mageryScale = 0.25, equipScale = 0.45,
        color = "#fef08a", buffKind = BuffKind.NIGHT_SIGHT, buffDurationSec = 75.0,
        unlockHint = "Whispered to awaken when meditating at the Valenford West Waystone (Magery 2+).",
        discoverySource = "Hidden Shrine Art · Meditate at Valenford West Waystone (Magery 2+)",
        description = "Summons a floating lantern-sigil granting Night Sight, +12% night crit, and piercing darkness for 75s.",
    ),
    SpellDef(
        id = SpellId.PEBBLE_LASH, name = "Pebble Lash", tier = SpellTier.CANTRIP, kind = SpellKind.PROJECTILE,
        school = SpellSchool.ELEMENTAL, availability = SpellAvailability.RARE_SCROLL,
        minMagery = 2.0, manaCost = 8, cooldown = 0.44, basePower = 13, mageryScale = 0.34, equipScale = 0.66,
        color = "#d6a46c", knockbackPower = 5.5,
        unlockHint = "Sealed on a Lost Scroll tucked inside early Woods or Coast chests.",
        discoverySource = "Lost Spell Scroll · Found in Watchtower Footlockers & Woods Chests",
        description = "Whips a stone-shard missile that slams foes backward with heavy concussive knockback.",
    ),
    SpellDef(
        id = SpellId.WHISPER_STEP, name = "Whisper Step", tier = SpellTier.CANTRIP, kind = SpellKind.BLINK_STEP,
        school = SpellSchool.UTILITY, availability = SpellAvailability.SECRET_TUTOR,
        minMagery = 4.0, manaCost = 11, cooldown = 1.6, basePower = 10, mageryScale = 0.20, equipScale = 0.30,
        color = "#2dd4bf", blinkDistance = 3.2, wardDuration = 0.45,
        unlockHint = "Known only to wandering Hermits and Rangers who trust your stride (Magery 4+).",
        discoverySource = "Secret Tutor Art · Taught by Hermits & Scholars (Magery 4+)",
        description = "Blinks 3.2 tiles along your facing direction in a veil of mist, granting brief invulnerability.",
    ),

    // ======================== TIER II: INITIATE (Lv 5-16) ========================
    SpellDef(
        id = SpellId.ARCANE_BOLT, name = "Arcane Bolt", tier = SpellTier.INITIATE, kind = SpellKind.PROJECTILE,
        school = SpellSchool.UTILITY, availability = SpellAvailability.BASIC,
        minMagery = 6.0, manaCost = 12, cooldown = 0.44, basePower = 16, mageryScale = 0.42, equipScale = 0.85,
        color = "#60a5fa", casterOriginKnown = true, castReagents = emptyList(),
        researchCost = SpellResearchCost(6.0, 28, listOf(ItemQuantity("arcane_herb", 1))),
        tutorCostGold = 32,
        discoverySource = "Known by Casters · Research at Magery 6 or learn from Elara / Healers",
        description = "Focused bolt of condensed aether dealing crisp single-target damage with no reagents.",
    ),
    SpellDef(
        id = SpellId.CINDER_LOB, name = "Cinder Lob", tier = SpellTier.INITIATE, kind = SpellKind.AOE_PROJ,
        school = SpellSchool.ELEMENTAL, availability = SpellAvailability.BASIC,
        minMagery = 8.0, manaCost = 15, cooldown = 0.68, basePower = 19, mageryScale = 0.45, equipScale = 0.90,
        color = "#f97316", aoeRadius = 2.1,
        castReagents = listOf(ItemQuantity("coal", 1)),
        researchCost = SpellResearchCost(8.0, 36, listOf(ItemQuantity("coal", 2), ItemQuantity("arcane_herb", 1))),
        tutorCostGold = 45,
        discoverySource = "Research at Magery 8 or learn from Alchemists & Scholars",
        description = "Arcs an unstable firebrand that bursts across 2.1 tiles in hot cinders.",
    ),
    SpellDef(
        id = SpellId.GALE_PUSH, name = "Gale Push", tier = SpellTier.INITIATE, kind = SpellKind.RADIANT_PULSE,
        school = SpellSchool.ELEMENTAL, availability = SpellAvailability.BASIC,
        minMagery = 10.0, manaCost = 14, cooldown = 1.25, basePower = 17, mageryScale = 0.42, equipScale = 0.80,
        color = "#93c5fd", aoeRadius = 3.0, knockbackPower = 7.8,
        researchCost = SpellResearchCost(10.0, 42, listOf(ItemQuantity("arcane_herb", 2))),
        tutorCostGold = 52,
        discoverySource = "Research at Magery 10 or learn from Coastal & Woods Tutors",
        description = "Unleashes a violent gust ring around you, damaging and hurling surrounding foes away.",
    ),
    SpellDef(
        id = SpellId.SANCTUARY_GRACE, name = "Sanctuary Grace", tier = SpellTier.INITIATE, kind = SpellKind.SELF_HEAL,
        school = SpellSchool.LIGHT, availability = SpellAvailability.BASIC,
        minMagery = 11.0, manaCost = 18, cooldown = 2.4, basePower = 32, mageryScale = 0.55, equipScale = 0.85,
        color = "#fbbf24",
        researchCost = SpellResearchCost(11.0, 45, listOf(ItemQuantity("arcane_herb", 2))),
        tutorCostGold = 55,
        discoverySource = "Research at Magery 11 or learn from Sanctuary Healers",
        description = "Bathes the caster in golden light, restoring generous Health and soothing Stamina.",
    ),
    SpellDef(
        id = SpellId.SIPHON_DART, name = "Siphon Dart", tier = SpellTier.INITIATE, kind = SpellKind.DRAIN_PROJ,
        school = SpellSchool.SHADOW, availability = SpellAvailability.BASIC,
        minMagery = 13.0, manaCost = 14, cooldown = 0.58, basePower = 18, mageryScale = 0.46, equipScale = 0.90,
        color = "#a855f7", lifeStealRatio = 0.25, manaRestore = 8,
        castReagents = listOf(ItemQuantity("arcane_herb", 1)),
        researchCost = SpellResearchCost(13.0, 50, listOf(ItemQuantity("arcane_herb", 2), ItemQuantity("spider_venom", 1))),
        tutorCostGold = 62,
        discoverySource = "Research at Magery 13 or learn from Ruins & Alchemist Tutors",
        description = "Tears vitality from the target, returning both Health and 8 Mana on cast.",
    ),
    // Rare/Hidden Tier II
    SpellDef(
        id = SpellId.SUNFLARE_RING, name = "Sunflare Ring", tier = SpellTier.INITIATE, kind = SpellKind.RADIANT_PULSE,
        school = SpellSchool.LIGHT, availability = SpellAvailability.HIDDEN_SHRINE,
        minMagery = 10.0, manaCost = 16, cooldown = 1.6, basePower = 22, mageryScale = 0.48, equipScale = 0.92,
        color = "#fde047", aoeRadius = 3.2, slowDuration = 3.0,
        unlockHint = "Awakened by meditating at the Ancient Grove Shrine or Whispering Woods Waystone (Magery 10+).",
        discoverySource = "Hidden Shrine Art · Whispering Woods Shrine / Waystone (Magery 10+)",
        description = "Ignites a dazzling golden halo that sears nearby foes and blinds/slows them for 3s.",
    ),
    SpellDef(
        id = SpellId.BONE_VOLLEY, name = "Bone Spike Volley", tier = SpellTier.INITIATE, kind = SpellKind.MULTI_PROJ,
        school = SpellSchool.SHADOW, availability = SpellAvailability.RARE_SCROLL,
        minMagery = 12.0, manaCost = 17, cooldown = 0.72, basePower = 14, mageryScale = 0.36, equipScale = 0.72,
        color = "#e2e8f0", multiCount = 3,
        unlockHint = "Inscribed on a Lost Scroll dropped by Warren/Cavern bosses and locked dungeon chests.",
        discoverySource = "Lost Spell Scroll · Dungeon Bosses & Tier 1-2 Locked Chests",
        description = "Launches a fan of 3 razor pale-bone splinters that shred clustered foes.",
    ),
    SpellDef(
        id = SpellId.AETHER_STRIDE, name = "Aether Stride", tier = SpellTier.INITIATE, kind = SpellKind.BUFF_AURA,
        school = SpellSchool.UTILITY, availability = SpellAvailability.SECRET_TUTOR,
        minMagery = 14.0, manaCost = 16, cooldown = 4.0, basePower = 16, mageryScale = 0.30, equipScale = 0.50,
        color = "#38bdf8", buffKind = BuffKind.AETHER_STRIDE, buffDurationSec = 45.0,
        unlockHint = "Taught in secret by Frontier Scholars or Scouts once your Magery reaches 14.",
        discoverySource = "Secret Tutor Art · Scholars & Scouts across the Frontier (Magery 14+)",
        description = "Wraps your boots in wind-runes for 45s (+20% Move Speed, +35% Stamina & Mana Regen).",
    ),

    // ======================== TIER III: ADEPT (Lv 18-36) ========================
    SpellDef(
        id = SpellId.FROST_SHARD, name = "Glacial Lance", tier = SpellTier.ADEPT, kind = SpellKind.PROJECTILE,
        school = SpellSchool.ELEMENTAL, availability = SpellAvailability.BASIC,
        minMagery = 18.0, manaCost = 17, cooldown = 0.60, basePower = 26, mageryScale = 0.54, equipScale = 1.02,
        color = "#67e8f9", slowDuration = 3.5,
        castReagents = listOf(ItemQuantity("arcane_herb", 1)),
        researchCost = SpellResearchCost(18.0, 60, listOf(ItemQuantity("arcane_herb", 3))),
        tutorCostGold = 75,
        discoverySource = "Research at Magery 18 or taught by Apothecary Elara & Healers",
        description = "Hurls a crystalline ice spear that pierces armor and Chills targets for 3.5s.",
    ),
    SpellDef(
        id = SpellId.VENOM_NOVA, name = "Blighted Miasma", tier = SpellTier.ADEPT, kind = SpellKind.AOE_PROJ,
        school = SpellSchool.ELEMENTAL, availability = SpellAvailability.BASIC,
        minMagery = 23.0, manaCost = 20, cooldown = 0.92, basePower = 30, mageryScale = 0.58, equipScale = 1.08,
        color = "#a3e635", aoeRadius = 2.7, slowDuration = 2.8,
        castReagents = listOf(ItemQuantity("spider_venom", 1)),
        researchCost = SpellResearchCost(23.0, 85, listOf(ItemQuantity("spider_venom", 2), ItemQuantity("arcane_herb", 2))),
        tutorCostGold = 110,
        discoverySource = "Research with Venomous Fang Sacs or learn from Woods Hermits",
        description = "Launches a volatile marsh globe that explodes across 2.7 tiles, poisoning and slowing foes.",
    ),
    SpellDef(
        id = SpellId.AETHER_WARD, name = "Runic Aegis", tier = SpellTier.ADEPT, kind = SpellKind.WARD,
        school = SpellSchool.UTILITY, availability = SpellAvailability.BASIC,
        minMagery = 28.0, manaCost = 24, cooldown = 3.4, basePower = 36, mageryScale = 0.62, equipScale = 0.92,
        color = "#c084fc", wardDuration = 2.0,
        castReagents = listOf(ItemQuantity("fey_dust", 1)),
        researchCost = SpellResearchCost(28.0, 115, listOf(ItemQuantity("fey_dust", 2), ItemQuantity("arcane_herb", 2))),
        tutorCostGold = 145,
        discoverySource = "Research with Fey-Pollen or learn from Waystone Scholars",
        description = "Restores Health & Stamina while erecting an impenetrable 2s Runic Barrier that repels nearby foes.",
    ),
    SpellDef(
        id = SpellId.RADIANT_LANCE, name = "Radiant Lance", tier = SpellTier.ADEPT, kind = SpellKind.CHAIN_PROJ,
        school = SpellSchool.LIGHT, availability = SpellAvailability.BASIC,
        minMagery = 31.0, manaCost = 22, cooldown = 0.78, basePower = 33, mageryScale = 0.64, equipScale = 1.10,
        color = "#fbbf24", chainTargets = 2,
        castReagents = listOf(ItemQuantity("fey_dust", 1)),
        researchCost = SpellResearchCost(31.0, 130, listOf(ItemQuantity("fey_dust", 2), ItemQuantity("arcane_herb", 2))),
        tutorCostGold = 165,
        discoverySource = "Research at Magery 31 or taught by Sanctuary Healers",
        description = "Pierces with golden sunfire that refracts into 2 additional nearby enemies.",
    ),
    SpellDef(
        id = SpellId.DUSK_GRASP, name = "Dusk Grasp", tier = SpellTier.ADEPT, kind = SpellKind.DRAIN_PROJ,
        school = SpellSchool.SHADOW, availability = SpellAvailability.BASIC,
        minMagery = 34.0, manaCost = 24, cooldown = 0.88, basePower = 35, mageryScale = 0.66, equipScale = 1.15,
        color = "#f43f5e", lifeStealRatio = 0.35, slowDuration = 2.2,
        castReagents = listOf(ItemQuantity("ectoplasm", 1)),
        researchCost = SpellResearchCost(34.0, 145, listOf(ItemQuantity("ectoplasm", 2), ItemQuantity("spider_venom", 1))),
        tutorCostGold = 180,
        discoverySource = "Research with Ectoplasm or learn from Ruins & Alchemist Tutors",
        description = "Snares a foe in spectral claws, slowing them while siphoning 35% of damage as Health.",
    ),
    // Rare/Hidden Tier III
    SpellDef(
        id = SpellId.PHASE_BLINK, name = "Phase Blink", tier = SpellTier.ADEPT, kind = SpellKind.BLINK_STEP,
        school = SpellSchool.UTILITY, availability = SpellAvailability.HIDDEN_SHRINE,
        minMagery = 24.0, manaCost = 18, cooldown = 1.5, basePower = 26, mageryScale = 0.50, equipScale = 0.80,
        color = "#818cf8", blinkDistance = 4.6, aoeRadius = 2.2, wardDuration = 0.7,
        unlockHint = "Hidden within the Tidewatch Coast Waystone's mist-mirrors (Magery 24+).",
        discoverySource = "Hidden Shrine Art · Meditate at Silverwind Coast Waystone (Magery 24+)",
        description = "Teleports 4.6 tiles instantaneously, bursting with arcane shock at arrival and granting 0.7s invulnerability.",
    ),
    SpellDef(
        id = SpellId.MIRROR_WARD, name = "Mirror Ward", tier = SpellTier.ADEPT, kind = SpellKind.BUFF_AURA,
        school = SpellSchool.UTILITY, availability = SpellAvailability.SECRET_TUTOR,
        minMagery = 30.0, manaCost = 23, cooldown = 4.5, basePower = 24, mageryScale = 0.45, equipScale = 0.75,
        color = "#38bdf8", buffKind = BuffKind.MIRROR_WARD, buffDurationSec = 35.0, wardDuration = 1.2,
        unlockHint = "Whispered of by master Alchemists & Scholars to mages of Magery 30+ and Fame 40+.",
        discoverySource = "Secret Tutor Art · Alchemists & Scholars (Magery 30+, Fame 40+)",
        description = "Weaves prismatic refraction for 35s (+12 Armor, +20% Spell Power, +25% Elemental Resist) plus 1.2s Ward.",
    ),
    SpellDef(
        id = SpellId.FROSTBITE_RING, name = "Frostbite Ring", tier = SpellTier.ADEPT, kind = SpellKind.RADIANT_PULSE,
        school = SpellSchool.ELEMENTAL, availability = SpellAvailability.RARE_SCROLL,
        minMagery = 26.0, manaCost = 21, cooldown = 1.3, basePower = 34, mageryScale = 0.62, equipScale = 1.05,
        color = "#38bdf8", aoeRadius = 3.5, slowDuration = 4.0, knockbackPower = 4.5,
        unlockHint = "Sealed on a Lost Scroll guarded inside Ironcrag & Secret Sanctum coffers.",
        discoverySource = "Lost Spell Scroll · Secret Sanctum Chests & Ironcrag Bosses",
        description = "Shatters a 3.5-tile ring of permafrost around you, freezing foes in place for 4s.",
    ),

    // ======================== TIER IV: MASTER (Lv 40-64) ========================
    SpellDef(
        id = SpellId.CHAIN_LIGHTNING, name = "Stormcall Arc", tier = SpellTier.MASTER, kind = SpellKind.CHAIN_PROJ,
        school = SpellSchool.ELEMENTAL, availability = SpellAvailability.BASIC,
        minMagery = 42.0, manaCost = 28, cooldown = 1.0, basePower = 44, mageryScale = 0.78, equipScale = 1.28,
        color = "#fde047", chainTargets = 3,
        castReagents = listOf(ItemQuantity("fey_dust", 1), ItemQuantity("arcane_herb", 1)),
        researchCost = SpellResearchCost(42.0, 185, listOf(ItemQuantity("fey_dust", 3), ItemQuantity("ectoplasm", 2))),
        tutorCostGold = 230,
        discoverySource = "Research at Magery 42 or taught by Mystic Mentors",
        description = "Unleashes a high-voltage bolt that arcs across up to 3 additional nearby enemies.",
    ),
    SpellDef(
        id = SpellId.SOUL_DRAIN, name = "Wraith Harvest", tier = SpellTier.MASTER, kind = SpellKind.DRAIN_PROJ,
        school = SpellSchool.SHADOW, availability = SpellAvailability.BASIC,
        minMagery = 48.0, manaCost = 31, cooldown = 1.15, basePower = 52, mageryScale = 0.88, equipScale = 1.40,
        color = "#f43f5e", lifeStealRatio = 0.45,
        castReagents = listOf(ItemQuantity("ectoplasm", 1)),
        researchCost = SpellResearchCost(48.0, 240, listOf(ItemQuantity("ectoplasm", 4), ItemQuantity("spider_venom", 2))),
        tutorCostGold = 290,
        discoverySource = "Research from Spectral Ectoplasm or learn in the Haunted Ruins",
        description = "Fires a ravenous necrotic bolt restoring 45% of all damage dealt directly to Health.",
    ),
    SpellDef(
        id = SpellId.SOLAR_PILLAR, name = "Solar Pillar", tier = SpellTier.MASTER, kind = SpellKind.AOE_PROJ,
        school = SpellSchool.LIGHT, availability = SpellAvailability.BASIC,
        minMagery = 52.0, manaCost = 32, cooldown = 1.25, basePower = 56, mageryScale = 0.90, equipScale = 1.42,
        color = "#fbbf24", aoeRadius = 3.2,
        castReagents = listOf(ItemQuantity("fey_dust", 1)),
        researchCost = SpellResearchCost(52.0, 265, listOf(ItemQuantity("fey_dust", 3), ItemQuantity("arcane_herb", 3))),
        tutorCostGold = 320,
        discoverySource = "Research at Magery 52 or taught by High Healers & Scholars",
        description = "Calls down a blazing column of dawnfire across 3.2 tiles, scorching darkness and undead.",
    ),
    SpellDef(
        id = SpellId.TEMPEST_BARRAGE, name = "Tempest Barrage", tier = SpellTier.MASTER, kind = SpellKind.MULTI_PROJ,
        school = SpellSchool.ELEMENTAL, availability = SpellAvailability.BASIC,
        minMagery = 56.0, manaCost = 33, cooldown = 1.05, basePower = 26, mageryScale = 0.50, equipScale = 0.92,
        color = "#38bdf8", multiCount = 5, slowDuration = 2.0,
        castReagents = listOf(ItemQuantity("fey_dust", 1)),
        researchCost = SpellResearchCost(56.0, 290, listOf(ItemQuantity("fey_dust", 3), ItemQuantity("coal", 3))),
        tutorCostGold = 350,
        discoverySource = "Research at Magery 56 or learn from Frontier Arcane Masters",
        description = "Fires a sweeping volley of 5 howling frost-storm bolts that chill every target struck.",
    ),
    SpellDef(
        id = SpellId.MANA_CONDUIT, name = "Mana Conduit", tier = SpellTier.MASTER, kind = SpellKind.BUFF_AURA,
        school = SpellSchool.UTILITY, availability = SpellAvailability.BASIC,
        minMagery = 60.0, manaCost = 10, cooldown = 6.5, basePower = 40, mageryScale = 0.65, equipScale = 0.80,
        color = "#60a5fa", buffKind = BuffKind.MANA_CLARITY, buffDurationSec = 45.0, manaRestore = 55,
        researchCost = SpellResearchCost(60.0, 310, listOf(ItemQuantity("fey_dust", 2), ItemQuantity("ectoplasm", 2))),
        tutorCostGold = 370,
        discoverySource = "Research at Magery 60 or learn from Grand Scholars",
        description = "Draws raw ley-energy to immediately restore 55 Mana and grant Mana Clarity (+25% MP Regen, +12% Spell Power) for 45s.",
    ),
    // Rare/Hidden Tier IV
    SpellDef(
        id = SpellId.ECLIPSE_RAY, name = "Eclipse Ray", tier = SpellTier.MASTER, kind = SpellKind.DRAIN_PROJ,
        school = SpellSchool.SHADOW, availability = SpellAvailability.RARE_SCROLL,
        minMagery = 46.0, manaCost = 30, cooldown = 1.05, basePower = 58, mageryScale = 0.92, equipScale = 1.48,
        color = "#c084fc", aoeRadius = 2.4, lifeStealRatio = 0.30, manaRestore = 12,
        unlockHint = "A Lost Scroll sealed inside the Haunted Ruins Scriptorium or Boss Sarcophagus.",
        discoverySource = "Lost Spell Scroll · Haunted Ruins Bosses & Archmage Coffers",
        description = "Lances twilight fire that detonates on impact, stealing both Health and Mana.",
    ),
    SpellDef(
        id = SpellId.SANCTIFIED_NOVA, name = "Sanctified Nova", tier = SpellTier.MASTER, kind = SpellKind.RADIANT_PULSE,
        school = SpellSchool.LIGHT, availability = SpellAvailability.HIDDEN_SHRINE,
        minMagery = 50.0, manaCost = 34, cooldown = 2.4, basePower = 54, mageryScale = 0.86, equipScale = 1.35,
        color = "#fef08a", aoeRadius = 4.0, knockbackPower = 8.0,
        unlockHint = "Awakens when meditating at the Ironcrag Highlands Waystone (Magery 50+).",
        discoverySource = "Hidden Shrine Art · Meditate at Ironcrag Waystone (Magery 50+)",
        description = "Erupts in a 4-tile wave of consecrated gold, blasting foes back while healing you for 48 HP.",
    ),
    SpellDef(
        id = SpellId.CHRONOSTASIS_PULSE, name = "Chronostasis Pulse", tier = SpellTier.MASTER, kind = SpellKind.RADIANT_PULSE,
        school = SpellSchool.UTILITY, availability = SpellAvailability.SECRET_TUTOR,
        minMagery = 58.0, manaCost = 32, cooldown = 3.2, basePower = 44, mageryScale = 0.72, equipScale = 1.15,
        color = "#818cf8", aoeRadius = 4.4, slowDuration = 5.5, buffKind = BuffKind.AETHER_STRIDE, buffDurationSec = 18.0,
        unlockHint = "A forbidden temporal art known only to Elder Scholars once Magery 58+ and Fame 90+.",
        discoverySource = "Secret Tutor Art · Elder Scholars & Hermits (Magery 58+, Fame 90+)",
        description = "Suspends time across 4.4 tiles, slowing enemies for 5.5s while accelerating your own stride.",
    ),

    // ======================== TIER V: ARCHMAGE (Lv 70-94) ========================
    SpellDef(
        id = SpellId.METEOR_CATACLYSM, name = "Caldera Cataclysm", tier = SpellTier.ARCHMAGE, kind = SpellKind.AOE_PROJ,
        school = SpellSchool.ELEMENTAL, availability = SpellAvailability.BASIC,
        minMagery = 70.0, manaCost = 40, cooldown = 1.55, basePower = 76, mageryScale = 1.16, equipScale = 1.78,
        color = "#fb923c", aoeRadius = 3.6,
        castReagents = listOf(ItemQuantity("wyvern_scale", 1), ItemQuantity("coal", 1)),
        researchCost = SpellResearchCost(70.0, 360, listOf(ItemQuantity("wyvern_scale", 3), ItemQuantity("obsidian_shard", 2))),
        tutorCostGold = 440,
        discoverySource = "Research using Cinderheart Scales & Obsidian Shards or Caldera Mentors",
        description = "Hurls a miniature volcanic star that detonates across 3.6 tiles in searing magma.",
    ),
    SpellDef(
        id = SpellId.SERAPHIC_DAWN, name = "Seraphic Dawn", tier = SpellTier.ARCHMAGE, kind = SpellKind.WARD,
        school = SpellSchool.LIGHT, availability = SpellAvailability.BASIC,
        minMagery = 74.0, manaCost = 42, cooldown = 3.6, basePower = 82, mageryScale = 1.15, equipScale = 1.65,
        color = "#fef08a", aoeRadius = 4.0, wardDuration = 2.6, knockbackPower = 9.0,
        castReagents = listOf(ItemQuantity("fey_dust", 2)),
        researchCost = SpellResearchCost(74.0, 410, listOf(ItemQuantity("fey_dust", 4), ItemQuantity("mithril_ingot", 2))),
        tutorCostGold = 490,
        discoverySource = "Research at Magery 74 or learn from Grand Sanctuary Healers",
        description = "Calls down blinding dawnlight that heals massively, shields you for 2.6s, and sears surrounding foes.",
    ),
    SpellDef(
        id = SpellId.ABYSSAL_RIFT, name = "Abyssal Rift", tier = SpellTier.ARCHMAGE, kind = SpellKind.DRAIN_PROJ,
        school = SpellSchool.SHADOW, availability = SpellAvailability.BASIC,
        minMagery = 78.0, manaCost = 44, cooldown = 1.6, basePower = 84, mageryScale = 1.22, equipScale = 1.85,
        color = "#a855f7", aoeRadius = 3.4, lifeStealRatio = 0.40, slowDuration = 3.2,
        castReagents = listOf(ItemQuantity("ectoplasm", 2)),
        researchCost = SpellResearchCost(78.0, 450, listOf(ItemQuantity("ectoplasm", 4), ItemQuantity("obsidian_shard", 2))),
        tutorCostGold = 540,
        discoverySource = "Research at Magery 78 or learn from Haunted Ruins Sages",
        description = "Tears open an umbral rift across 3.4 tiles, slowing foes and harvesting 40% of damage as Health.",
    ),
    SpellDef(
        id = SpellId.STARFALL_VOLLEY, name = "Starfall Volley", tier = SpellTier.ARCHMAGE, kind = SpellKind.MULTI_PROJ,
        school = SpellSchool.ELEMENTAL, availability = SpellAvailability.BASIC,
        minMagery = 82.0, manaCost = 44, cooldown = 1.35, basePower = 38, mageryScale = 0.68, equipScale = 1.15,
        color = "#38bdf8", multiCount = 7, aoeRadius = 1.8,
        castReagents = listOf(ItemQuantity("fey_dust", 1), ItemQuantity("obsidian_shard", 1)),
        researchCost = SpellResearchCost(82.0, 490, listOf(ItemQuantity("fey_dust", 4), ItemQuantity("obsidian_shard", 3))),
        tutorCostGold = 580,
        discoverySource = "Research at Magery 82 or learn from Archmage Tutors",
        description = "Unleashes a sweeping crescent of 7 explosive starlight meteors.",
    ),
    SpellDef(
        id = SpellId.ASTRAL_SOVEREIGN, name = "Astral Nova", tier = SpellTier.ARCHMAGE, kind = SpellKind.NOVA_LANCE,
        school = SpellSchool.UTILITY, availability = SpellAvailability.BASIC,
        minMagery = 86.0, manaCost = 48, cooldown = 2.0, basePower = 94, mageryScale = 1.36, equipScale = 2.0,
        color = "#e879f9", aoeRadius = 3.9,
        castReagents = listOf(ItemQuantity("ectoplasm", 1), ItemQuantity("wyvern_scale", 1)),
        researchCost = SpellResearchCost(86.0, 540, listOf(ItemQuantity("ectoplasm", 3), ItemQuantity("wyvern_scale", 3), ItemQuantity("fey_dust", 3))),
        tutorCostGold = 640,
        discoverySource = "Archmage Research using Ectoplasm, Cinderheart Scales & Fey-Pollen",
        description = "Detonates a celestial supernova around the caster while launching an astral lance and healing 45 HP.",
    ),
    // Rare/Hidden Tier V
    SpellDef(
        id = SpellId.VOID_SINGULARITY, name = "Void Singularity", tier = SpellTier.ARCHMAGE, kind = SpellKind.RADIANT_PULSE,
        school = SpellSchool.SHADOW, availability = SpellAvailability.RARE_SCROLL,
        minMagery = 76.0, manaCost = 46, cooldown = 2.2, basePower = 92, mageryScale = 1.32, equipScale = 1.95,
        color = "#7c3aed", aoeRadius = 4.8, pullRadius = 5.5, slowDuration = 4.0,
        unlockHint = "A Lost Scroll guarded by the Lich Lord, Elder Dragons, and Tier-3 Secret Vaults.",
        discoverySource = "Lost Spell Scroll · Lich Lord, Caldera Reliquary & Tier-3 Vaults",
        description = "Collapses gravity across 5.5 tiles, dragging enemies inward before crushing them in void fire.",
    ),
    SpellDef(
        id = SpellId.PHOENIX_ASCENSION, name = "Phoenix Ascension", tier = SpellTier.ARCHMAGE, kind = SpellKind.WARD,
        school = SpellSchool.LIGHT, availability = SpellAvailability.HIDDEN_SHRINE,
        minMagery = 82.0, manaCost = 50, cooldown = 4.5, basePower = 96, mageryScale = 1.34, equipScale = 1.90,
        color = "#fb923c", aoeRadius = 4.5, wardDuration = 3.0, buffKind = BuffKind.PHOENIX_AEGIS, buffDurationSec = 40.0,
        unlockHint = "Awakens when meditating at the Obsidian Caldera Waystone (Magery 82+).",
        discoverySource = "Hidden Shrine Art · Meditate at Obsidian Caldera Waystone (Magery 82+)",
        description = "Ignites solar phoenix wings: heals hugely, blasts foes in 4.5 tiles, grants 3s immunity & 40s Phoenix Aegis (+25% Spell Power, Fire Immunity).",
    ),
    SpellDef(
        id = SpellId.SOVEREIGN_OMNICAST, name = "Sovereign Omnicast", tier = SpellTier.ARCHMAGE, kind = SpellKind.NOVA_LANCE,
        school = SpellSchool.UTILITY, availability = SpellAvailability.HIDDEN_SHRINE,
        minMagery = 90.0, manaCost = 56, cooldown = 2.5, basePower = 112, mageryScale = 1.50, equipScale = 2.20,
        color = "#e879f9", aoeRadius = 4.6, chainTargets = 4, multiCount = 3,
        unlockHint = "The crowning secret of the Haunted Ruins Waystone (Magery 90+, Fame 150+).",
        discoverySource = "Hidden Shrine Art · Meditate at Haunted Ruins Waystone (Magery 90+)",
        description = "Converges Elemental, Light, and Shadow into a triple-lance celestial storm that chains across 4 foes and restores 55 HP.",
    ),
)

// ==================== LOST SPELL SCROLLS (All 15 Rare/Hidden Spells) ====================

data class SpellScrollSpec(
    val templateId: String,
    val spellId: SpellId,
    val name: String,
    val baseValue: Int,
    val tier: Int,
    val description: String,
)

val SPELL_SCROLL_SPECS: List<SpellScrollSpec> = listOf(
    SpellScrollSpec("scroll_pebble_lash", SpellId.PEBBLE_LASH, "Lost Scroll: Pebble Lash", 45, 1, "Dusty earth-rune scroll. Read from Pack to permanently learn Pebble Lash (Cantrip)."),
    SpellScrollSpec("scroll_lumina_orb", SpellId.LUMINA_ORB, "Lost Scroll: Lumina Orb", 48, 1, "Glow-inked vellum scroll. Read from Pack to learn Lumina Orb (Cantrip)."),
    SpellScrollSpec("scroll_whisper_step", SpellId.WHISPER_STEP, "Lost Scroll: Whisper Step", 55, 1, "Silver-ribbon scout scroll. Read from Pack to learn Whisper Step (Cantrip)."),
    SpellScrollSpec("scroll_bone_volley", SpellId.BONE_VOLLEY, "Lost Scroll: Bone Spike Volley", 95, 2, "Pale-sealed crypt parchment. Read from Pack to learn Bone Spike Volley (Initiate)."),
    SpellScrollSpec("scroll_sunflare_ring", SpellId.SUNFLARE_RING, "Lost Scroll: Sunflare Ring", 100, 2, "Sun-gilded prayer scroll. Read from Pack to learn Sunflare Ring (Initiate)."),
    SpellScrollSpec("scroll_aether_stride", SpellId.AETHER_STRIDE, "Lost Scroll: Aether Stride", 110, 2, "Azure wind-sigil scroll. Read from Pack to learn Aether Stride (Initiate)."),
    SpellScrollSpec("scroll_frostbite_ring", SpellId.FROSTBITE_RING, "Lost Scroll: Frostbite Ring", 185, 3, "Rime-etched glacier scroll. Read from Pack to learn Frostbite Ring (Adept)."),
    SpellScrollSpec("scroll_phase_blink", SpellId.PHASE_BLINK, "Lost Scroll: Phase Blink", 195, 3, "Shimmering indigo fold. Read from Pack to learn Phase Blink (Adept)."),
    SpellScrollSpec("scroll_mirror_ward", SpellId.MIRROR_WARD, "Lost Scroll: Mirror Ward", 210, 3, "Prism-sealed ward treatise. Read from Pack to learn Mirror Ward (Adept)."),
    SpellScrollSpec("scroll_eclipse_ray", SpellId.ECLIPSE_RAY, "Lost Scroll: Eclipse Ray", 340, 4, "Twilight-wax archive scroll. Read from Pack to learn Eclipse Ray (Master)."),
    SpellScrollSpec("scroll_sanctified_nova", SpellId.SANCTIFIED_NOVA, "Lost Scroll: Sanctified Nova", 360, 4, "Gilded cathedral scroll. Read from Pack to learn Sanctified Nova (Master)."),
    SpellScrollSpec("scroll_chronostasis_pulse", SpellId.CHRONOSTASIS_PULSE, "Lost Scroll: Chronostasis Pulse", 390, 4, "Hourglass-stamped parchment. Read from Pack to learn Chronostasis Pulse (Master)."),
    SpellScrollSpec("scroll_void_singularity", SpellId.VOID_SINGULARITY, "Lost Scroll: Void Singularity", 620, 5, "Obsidian-wax forbidden scroll. Read from Pack to learn Void Singularity (Archmage)."),
    SpellScrollSpec("scroll_phoenix_ascension", SpellId.PHOENIX_ASCENSION, "Lost Scroll: Phoenix Ascension", 660, 5, "Cinder-woven sun scroll. Read from Pack to learn Phoenix Ascension (Archmage)."),
    SpellScrollSpec("scroll_sovereign_omnicast", SpellId.SOVEREIGN_OMNICAST, "Lost Scroll: Sovereign Omnicast", 780, 5, "Astral-gold imperial codex page. Read from Pack to learn Sovereign Omnicast (Archmage)."),
)

val SPELL_SCROLL_BY_TEMPLATE: Map<String, SpellScrollSpec> = SPELL_SCROLL_SPECS.associateBy { it.templateId }
val SPELL_SCROLL_BY_SPELL: Map<SpellId, SpellScrollSpec> = SPELL_SCROLL_SPECS.associateBy { it.spellId }

fun isSpellScrollTemplate(templateId: String): Boolean = templateId in SPELL_SCROLL_BY_TEMPLATE

// ==================== BIOME SHRINE / WAYSTONE SPELL MYSTERIES ====================

data class ShrineSpellUnlockSpec(
    val biome: BiomeId,
    val spellId: SpellId,
    val minMagery: Double,
    val minFame: Int = 0,
    val flavorText: String,
)

val SHRINE_WAYSTONE_SPELL_UNLOCKS: List<ShrineSpellUnlockSpec> = listOf(
    ShrineSpellUnlockSpec(BiomeId.VALENFORD, SpellId.LUMINA_ORB, 2.0, 0, "The Valenford Waystone's pale lantern-runes resonate with your mind!"),
    ShrineSpellUnlockSpec(BiomeId.WOODS, SpellId.SUNFLARE_RING, 10.0, 0, "Sunbeams pierce the Whispering canopy, etching Sunflare Ring into your Grimoire!"),
    ShrineSpellUnlockSpec(BiomeId.COAST, SpellId.PHASE_BLINK, 24.0, 0, "Tidewatch sea-mist folds space around you—awakening Phase Blink!"),
    ShrineSpellUnlockSpec(BiomeId.IRONCRAG, SpellId.SANCTIFIED_NOVA, 50.0, 0, "Ancient dwarven ward-pillars blaze with gold—Sanctified Nova is yours!"),
    ShrineSpellUnlockSpec(BiomeId.CALDERA, SpellId.PHOENIX_ASCENSION, 82.0, 0, "Volcanic solar currents surge through your veins—Phoenix Ascension awakens!"),
    ShrineSpellUnlockSpec(BiomeId.RUINS, SpellId.SOVEREIGN_OMNICAST, 90.0, 100, "The Pale Crown's broken ley-nexus bows before you—Sovereign Omnicast unlocked!"),
)

// ==================== SECRET ARCANE TUTORS & HIGH-TIER RUMORS ====================

data class SecretTutorSpellSpec(
    val spellId: SpellId,
    val allowedRoles: Set<NpcRole>,
    val minMagery: Double,
    val minFame: Int,
    val goldCost: Int,
    val note: String,
)

val SECRET_TUTOR_SPELLS: List<SecretTutorSpellSpec> = listOf(
    SecretTutorSpellSpec(SpellId.WHISPER_STEP, setOf(NpcRole.HERMIT, NpcRole.RANGER, NpcRole.SCOUT, NpcRole.SCHOLAR), 4.0, 0, 55, "Secret stride art"),
    SecretTutorSpellSpec(SpellId.AETHER_STRIDE, setOf(NpcRole.SCHOLAR, NpcRole.SCOUT, NpcRole.ALCHEMIST), 14.0, 15, 115, "Wind-runner secret"),
    SecretTutorSpellSpec(SpellId.MIRROR_WARD, setOf(NpcRole.ALCHEMIST, NpcRole.SCHOLAR, NpcRole.HEALER), 30.0, 40, 210, "Prismatic ward art"),
    SecretTutorSpellSpec(SpellId.CHRONOSTASIS_PULSE, setOf(NpcRole.SCHOLAR, NpcRole.HERMIT, NpcRole.HEALER), 58.0, 90, 420, "Forbidden temporal rite"),
)

val SECRET_TUTOR_SPELL_MAP: Map<SpellId, SecretTutorSpellSpec> = SECRET_TUTOR_SPELLS.associateBy { it.spellId }

data class HiddenSpellRumorSpec(
    val rumorId: String,
    val spellId: SpellId,
    val minMageryOrTier: Int,
    val rumorTitle: String,
    val rumorText: String,
)

val HIDDEN_SPELL_RUMORS: List<HiddenSpellRumorSpec> = listOf(
    HiddenSpellRumorSpec("rumor_spell_lumina", SpellId.LUMINA_ORB, 1, "Waystone Lantern-Rune", "Scholars say meditating at the Valenford West Waystone with modest Magery awakens the lost Lumina Orb cantrip."),
    HiddenSpellRumorSpec("rumor_spell_pebble", SpellId.PEBBLE_LASH, 1, "Earth-Binder's Scroll", "Bandit scouts stashed a lost Pebble Lash scroll inside footlockers around the Whispering Woods and Coast."),
    HiddenSpellRumorSpec("rumor_spell_sunflare", SpellId.SUNFLARE_RING, 2, "Grove Sun-Rite", "Adept mages (Magery 10+) who commune with the Whispering Woods shrine or waystone awaken the dazzling Sunflare Ring."),
    HiddenSpellRumorSpec("rumor_spell_bone", SpellId.BONE_VOLLEY, 2, "Crypt Volley Parchment", "Dungeon alphas and locked cave strongboxes sometimes hide the pale-sealed scroll of Bone Spike Volley."),
    HiddenSpellRumorSpec("rumor_spell_phase", SpellId.PHASE_BLINK, 3, "Tidewatch Mirage", "At Magery 24, meditating beside the Silverwind Coast Waystone unveils the Phase Blink teleportation art."),
    HiddenSpellRumorSpec("rumor_spell_frostbite", SpellId.FROSTBITE_RING, 3, "Glacier Ring Scroll", "Smugglers locked a Frostbite Ring scroll inside Ironcrag and Secret Sanctum strongboxes."),
    HiddenSpellRumorSpec("rumor_spell_eclipse", SpellId.ECLIPSE_RAY, 4, "Scriptorium Twilight Page", "The Archmage Archive in the Haunted Ruins holds lost scrolls of Eclipse Ray for bold delvers."),
    HiddenSpellRumorSpec("rumor_spell_sanctified", SpellId.SANCTIFIED_NOVA, 4, "Highland Sun-Pillar", "High Magery (50+) at the Ironcrag Waystone awakens the consecrated blast of Sanctified Nova."),
    HiddenSpellRumorSpec("rumor_spell_chrono", SpellId.CHRONOSTASIS_PULSE, 4, "Elder's Temporal Secret", "Renowned mages (Magery 58+, Fame 90+) can persuade Elder Scholars or Hermits to impart Chronostasis Pulse."),
    HiddenSpellRumorSpec("rumor_spell_void", SpellId.VOID_SINGULARITY, 5, "Grimoire of the Singularity", "The Lich Lord and Tier-3 frontier vaults guard the forbidden scroll of Void Singularity."),
    HiddenSpellRumorSpec("rumor_spell_phoenix", SpellId.PHOENIX_ASCENSION, 5, "Caldera Phoenix Rite", "True Archmages (Magery 82+) who meditate at the Obsidian Caldera Waystone ignite Phoenix Ascension."),
    HiddenSpellRumorSpec("rumor_spell_omnicast", SpellId.SOVEREIGN_OMNICAST, 5, "Crown of the Omnicast", "Legends tell that Magery 90+ and high renown at the Haunted Ruins Waystone unlock the Sovereign Omnicast."),
)

/** Roll a Lost Spell Scroll drop from chests or dungeon bosses scaled by biome & lock/boss tier. */
fun rollLostSpellScrollDrop(
    biome: BiomeId,
    tier: Int,
    knownSpells: Collection<SpellId>,
    chance: Double,
): GameItem? {
    if (kotlin.random.Random.nextDouble() > chance) return null
    val maxScrollTier = when {
        biome == BiomeId.RUINS || biome == BiomeId.CALDERA || tier >= 3 -> 5
        biome == BiomeId.IRONCRAG || tier == 2 -> 4
        biome == BiomeId.COAST -> 3
        else -> 2
    }
    val preferredPool = SPELL_SCROLL_SPECS.filter {
        it.tier <= maxScrollTier && it.spellId !in knownSpells
    }
    val pool = preferredPool.ifEmpty {
        SPELL_SCROLL_SPECS.filter { it.tier <= maxScrollTier }
    }.ifEmpty { SPELL_SCROLL_SPECS }
    val picked = pool.random()
    return createItemFromTemplate(picked.templateId, 1)
}

// ==================== CURATED MAINHAND ARCANE FOCUS & SCROLL TEMPLATES ====================

val MAGIC_EXPANSION_ITEM_TEMPLATES: Map<String, GameItem> = buildMap {
    // 15 Lost Spell Scrolls
    for (sc in SPELL_SCROLL_SPECS) {
        put(
            sc.templateId,
            GameItem(
                id = "tpl_${sc.templateId}",
                templateId = sc.templateId,
                name = sc.name,
                category = ItemCategory.CONSUMABLE,
                stackable = true,
                quantity = 1,
                baseValue = sc.baseValue,
                description = sc.description,
            ),
        )
    }

    // Curated Mainhand Arcane Focuses (Wands, Orbs, Scepters, Tomes, Staves)
    put(
        "oak_wand",
        GameItem(
            id = "tpl_oak_wand", templateId = "oak_wand", name = "Oak Spark-Wand", category = ItemCategory.EQUIPMENT,
            slot = EquipSlot.WEAPON, stackable = false, quantity = 1, baseValue = 36,
            visuals = ItemVisuals(ItemArchetype.WAND, MaterialId.OAK, VisualStyle.RUNED, TrimStyle.AZURE, "#38bdf8"),
            quality = QualityTier.STANDARD, damage = 4, minDamage = 3, maxDamage = 5,
            magicBonus = 8, critBonus = 0.08, speedMod = 1.12, durability = 55, maxDurability = 55,
            description = "Mainhand Arcane Focus (Wand). Perk: -20% Spell Cooldown & +15% Spell Crit.",
        ),
    )
    put(
        "yew_wand",
        GameItem(
            id = "tpl_yew_wand", templateId = "yew_wand", name = "Yew Gale-Wand", category = ItemCategory.EQUIPMENT,
            slot = EquipSlot.WEAPON, stackable = false, quantity = 1, baseValue = 115,
            visuals = ItemVisuals(ItemArchetype.WAND, MaterialId.YEW, VisualStyle.RUNED, TrimStyle.GOLD, "#38bdf8"),
            quality = QualityTier.FINE, damage = 7, minDamage = 5, maxDamage = 9,
            magicBonus = 15, critBonus = 0.12, speedMod = 1.18, durability = 85, maxDurability = 85,
            description = "Mainhand Arcane Focus (Wand). Perk: -20% Spell Cooldown & +15% Spell Crit.",
        ),
    )
    put(
        "mithril_wand",
        GameItem(
            id = "tpl_mithril_wand", templateId = "mithril_wand", name = "Mithril Star-Wand", category = ItemCategory.EQUIPMENT,
            slot = EquipSlot.WEAPON, stackable = false, quantity = 1, baseValue = 310,
            visuals = ItemVisuals(ItemArchetype.WAND, MaterialId.MITHRIL, VisualStyle.RUNED, TrimStyle.AZURE, "#e879f9"),
            quality = QualityTier.MASTERWORK, damage = 11, minDamage = 9, maxDamage = 14,
            magicBonus = 24, critBonus = 0.16, speedMod = 1.22, durability = 130, maxDurability = 130,
            description = "Mainhand Arcane Focus (Wand). Perk: -20% Spell Cooldown & +15% Spell Crit.",
        ),
    )
    put(
        "crystal_orb_focus",
        GameItem(
            id = "tpl_crystal_orb_focus", templateId = "crystal_orb_focus", name = "Moonquartz Crystal Orb", category = ItemCategory.EQUIPMENT,
            slot = EquipSlot.WEAPON, stackable = false, quantity = 1, baseValue = 78,
            visuals = ItemVisuals(ItemArchetype.ARCANE_ORB, MaterialId.COPPER, VisualStyle.RUNED, TrimStyle.AZURE, "#60a5fa"),
            quality = QualityTier.STANDARD, damage = 3, minDamage = 2, maxDamage = 4,
            magicBonus = 11, critBonus = 0.04, speedMod = 1.04, durability = 70, maxDurability = 70,
            description = "Mainhand Arcane Focus (Crystal Orb). Perk: -18% Mana Cost & +15% AoE/Chain Reach.",
        ),
    )
    put(
        "mithril_orb_focus",
        GameItem(
            id = "tpl_mithril_orb_focus", templateId = "mithril_orb_focus", name = "Astral Resonance Orb", category = ItemCategory.EQUIPMENT,
            slot = EquipSlot.WEAPON, stackable = false, quantity = 1, baseValue = 325,
            visuals = ItemVisuals(ItemArchetype.ARCANE_ORB, MaterialId.MITHRIL, VisualStyle.RUNED, TrimStyle.GOLD, "#818cf8"),
            quality = QualityTier.MASTERWORK, damage = 8, minDamage = 6, maxDamage = 10,
            magicBonus = 25, critBonus = 0.08, speedMod = 1.08, durability = 140, maxDurability = 140,
            description = "Mainhand Arcane Focus (Crystal Orb). Perk: -18% Mana Cost & +15% AoE/Chain Reach.",
        ),
    )
    put(
        "obsidian_orb_focus",
        GameItem(
            id = "tpl_obsidian_orb_focus", templateId = "obsidian_orb_focus", name = "Voidglass Singularity Orb", category = ItemCategory.EQUIPMENT,
            slot = EquipSlot.WEAPON, stackable = false, quantity = 1, baseValue = 540,
            visuals = ItemVisuals(ItemArchetype.ARCANE_ORB, MaterialId.OBSIDIAN, VisualStyle.RUNED, TrimStyle.CRIMSON, "#c084fc"),
            quality = QualityTier.LEGENDARY, damage = 12, minDamage = 9, maxDamage = 15,
            magicBonus = 34, critBonus = 0.12, speedMod = 1.12, durability = 175, maxDurability = 175,
            description = "Mainhand Arcane Focus (Crystal Orb). Perk: -18% Mana Cost & +15% AoE/Chain Reach.",
        ),
    )
    put(
        "copper_scepter",
        GameItem(
            id = "tpl_copper_scepter", templateId = "copper_scepter", name = "Dawn-Etched Scepter", category = ItemCategory.EQUIPMENT,
            slot = EquipSlot.WEAPON, stackable = false, quantity = 1, baseValue = 82,
            visuals = ItemVisuals(ItemArchetype.SCEPTER, MaterialId.COPPER, VisualStyle.RUNED, TrimStyle.GOLD, "#fbbf24"),
            quality = QualityTier.STANDARD, damage = 6, minDamage = 4, maxDamage = 8,
            magicBonus = 12, critBonus = 0.04, speedMod = 1.02, durability = 80, maxDurability = 80,
            description = "Mainhand Arcane Focus (Scepter). Perk: +18% Light & Utility Power · +12% Reagent Save.",
        ),
    )
    put(
        "mithril_scepter",
        GameItem(
            id = "tpl_mithril_scepter", templateId = "mithril_scepter", name = "Seraphic Sovereign Scepter", category = ItemCategory.EQUIPMENT,
            slot = EquipSlot.WEAPON, stackable = false, quantity = 1, baseValue = 360,
            visuals = ItemVisuals(ItemArchetype.SCEPTER, MaterialId.MITHRIL, VisualStyle.RUNED, TrimStyle.GOLD, "#fef08a"),
            quality = QualityTier.MASTERWORK, damage = 12, minDamage = 10, maxDamage = 15,
            magicBonus = 27, critBonus = 0.08, speedMod = 1.06, durability = 155, maxDurability = 155,
            description = "Mainhand Arcane Focus (Scepter). Perk: +18% Light & Utility Power · +12% Reagent Save.",
        ),
    )
    put(
        "yew_grimoire",
        GameItem(
            id = "tpl_yew_grimoire", templateId = "yew_grimoire", name = "Heartwood Spell Tome", category = ItemCategory.EQUIPMENT,
            slot = EquipSlot.WEAPON, stackable = false, quantity = 1, baseValue = 165,
            visuals = ItemVisuals(ItemArchetype.GRIMOIRE, MaterialId.YEW, VisualStyle.RUNED, TrimStyle.GOLD, "#6366f1"),
            quality = QualityTier.FINE, damage = 5, minDamage = 4, maxDamage = 7,
            magicBonus = 18, critBonus = 0.05, speedMod = 1.04, durability = 95, maxDurability = 95,
            description = "Mainhand Arcane Focus (Tome). Perk: +15% Spell Power · +25% Reagent Save · +15% Magery XP.",
        ),
    )
    put(
        "obsidian_grimoire",
        GameItem(
            id = "tpl_obsidian_grimoire", templateId = "obsidian_grimoire", name = "Archmage Obsidian Codex", category = ItemCategory.EQUIPMENT,
            slot = EquipSlot.WEAPON, stackable = false, quantity = 1, baseValue = 520,
            visuals = ItemVisuals(ItemArchetype.GRIMOIRE, MaterialId.OBSIDIAN, VisualStyle.RUNED, TrimStyle.CRIMSON, "#a855f7"),
            quality = QualityTier.LEGENDARY, damage = 10, minDamage = 8, maxDamage = 13,
            magicBonus = 33, critBonus = 0.10, speedMod = 1.08, durability = 170, maxDurability = 170,
            description = "Mainhand Arcane Focus (Tome). Perk: +15% Spell Power · +25% Reagent Save · +15% Magery XP.",
        ),
    )
    put(
        "yew_warstaff",
        GameItem(
            id = "tpl_yew_warstaff", templateId = "yew_warstaff", name = "Yew Runestaff", category = ItemCategory.EQUIPMENT,
            slot = EquipSlot.WEAPON, stackable = false, quantity = 1, baseValue = 175,
            visuals = ItemVisuals(ItemArchetype.WARSTAFF, MaterialId.YEW, VisualStyle.RUNED, TrimStyle.AZURE, "#38bdf8"),
            quality = QualityTier.FINE, damage = 10, minDamage = 8, maxDamage = 13,
            magicBonus = 19, critBonus = 0.06, speedMod = 1.0, durability = 105, maxDurability = 105,
            description = "Mainhand Arcane Focus (Staff). Perk: +24% Elemental & Shadow Power · +25 Max Mana.",
        ),
    )
    put(
        "obsidian_warstaff",
        GameItem(
            id = "tpl_obsidian_warstaff", templateId = "obsidian_warstaff", name = "Caldera Archstaff", category = ItemCategory.EQUIPMENT,
            slot = EquipSlot.WEAPON, stackable = false, quantity = 1, baseValue = 560,
            visuals = ItemVisuals(ItemArchetype.WARSTAFF, MaterialId.OBSIDIAN, VisualStyle.RUNED, TrimStyle.GOLD, "#fb923c"),
            quality = QualityTier.LEGENDARY, damage = 16, minDamage = 13, maxDamage = 20,
            magicBonus = 36, critBonus = 0.10, speedMod = 1.02, durability = 185, maxDurability = 185,
            description = "Mainhand Arcane Focus (Staff). Perk: +24% Elemental & Shadow Power · +25 Max Mana.",
        ),
    )
}

val MAGIC_EXPANSION_ITEM_WEIGHTS: Map<String, Double> = buildMap {
    for (sc in SPELL_SCROLL_SPECS) put(sc.templateId, 0.2)
    put("oak_wand", 1.2)
    put("yew_wand", 1.3)
    put("mithril_wand", 1.5)
    put("crystal_orb_focus", 2.0)
    put("mithril_orb_focus", 2.2)
    put("obsidian_orb_focus", 2.5)
    put("copper_scepter", 2.8)
    put("mithril_scepter", 3.0)
    put("yew_grimoire", 2.4)
    put("obsidian_grimoire", 3.0)
    put("yew_warstaff", 4.2)
    put("obsidian_warstaff", 5.0)
}
