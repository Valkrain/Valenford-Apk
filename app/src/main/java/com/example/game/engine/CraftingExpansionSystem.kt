package com.example.game.engine

import com.example.game.audio.sfx
import com.example.game.data.*
import com.example.game.model.*
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

data class SocketEnhancementResult(
    val success: Boolean,
    val message: String,
)

data class GemSocketSpec(
    val templateId: String,
    val name: String,
    val shortTag: String,
    val colorHex: String,
    val bonusLabel: String,
)

val SOCKETABLE_GEMS: Map<String, GemSocketSpec> = linkedMapOf(
    "gem_garnet" to GemSocketSpec("gem_garnet", "Rough Garnet", "Garnet", "#f43f5e", "+3 DMG · +3% Crit"),
    "gem_jade" to GemSocketSpec("gem_jade", "Forest Jade", "Jade", "#4ade80", "+4% Speed · +15 Max Stam"),
    "gem_sapphire" to GemSocketSpec("gem_sapphire", "Star Sapphire", "Sapphire", "#38bdf8", "+5 Arcane · +15 Max MP"),
    "gem_ruby" to GemSocketSpec("gem_ruby", "Blood Ruby", "Ruby", "#ef4444", "+4 DMG · +18 Max HP"),
    "gem_sunstone" to GemSocketSpec("gem_sunstone", "Caldera Sunstone", "Sunstone", "#fb923c", "+4 DMG · +4 Arcane · +2% Crit"),
    "gem_amethyst" to GemSocketSpec("gem_amethyst", "Void Amethyst", "Amethyst", "#c084fc", "+7 Arcane · +20 MP · +10% MP Regen"),
    "gem_opal" to GemSocketSpec("gem_opal", "Arcane Fire Opal", "Opal", "#f472b6", "+6 Arcane · +3% Crit · +20 Max MP"),
    "amber_resin" to GemSocketSpec("amber_resin", "Golden Amber Resin", "Amber", "#f59e0b", "+3 DEF · +12 Max Stam"),
    "dewdrop_pearl" to GemSocketSpec("dewdrop_pearl", "Dewdrop Pearl", "Pearl", "#bae6fd", "+4 DEF · +12 Max HP · +10% MP Regen"),
)

data class TailoringLiningSpec(
    val templateId: String,
    val name: String,
    val shortLabel: String,
    val colorHex: String,
    val summary: String,
)

val TAILORING_LININGS: Map<String, TailoringLiningSpec> = linkedMapOf(
    "lining_shadowweave" to TailoringLiningSpec(
        "lining_shadowweave",
        "Shadowweave Lining Kit",
        "Shadowweave",
        "#a855f7",
        "+6% Crit · +5% Move Speed · +12% Cold/Rain Insulation",
    ),
    "lining_stormpelt" to TailoringLiningSpec(
        "lining_stormpelt",
        "Stormpelt Thermal Lining",
        "Stormpelt",
        "#38bdf8",
        "+4 DEF · +15 Max HP · +22% Cold & +16% Rain Insulation",
    ),
    "lining_runesilk" to TailoringLiningSpec(
        "lining_runesilk",
        "Runesilk Aether Lining",
        "Runesilk",
        "#f472b6",
        "+10 Arcane · +15 Max MP · +15% MP Regen · +10% Climate Resist",
    ),
)

val ARMOR_LINING_SLOTS: Set<EquipSlot> = setOf(
    EquipSlot.HEAD,
    EquipSlot.CHEST,
    EquipSlot.LEGS,
    EquipSlot.ARMS,
    EquipSlot.CLOAK,
)

data class TransmuteRuleDef(
    val id: String,
    val title: String,
    val category: String,
    val inputId: String,
    val inputName: String,
    val inputQty: Int,
    val secondaryId: String? = null,
    val secondaryName: String? = null,
    val secondaryQty: Int = 0,
    val outputId: String,
    val outputQty: Int,
    val minAlchemy: Double,
    val summary: String,
)

val TRANSMUTE_RULES: List<TransmuteRuleDef> = listOf(
    TransmuteRuleDef("trans_copper_iron", "Transmute Copper -> Iron Ore", "Ore Synthesis", "copper_ore", "Copper Ore", 3, outputId = "iron_ore", outputQty = 1, minAlchemy = 10.0, summary = "3x Copper Ore -> 1x Iron Ore"),
    TransmuteRuleDef("trans_iron_mithril", "Transmute Iron -> Mithril Ore", "Ore Synthesis", "iron_ore", "Iron Ore", 3, "coal", "Forge Coal", 1, outputId = "mithril_ore", outputQty = 1, minAlchemy = 35.0, summary = "3x Iron Ore + 1x Coal -> 1x Mithril Ore"),
    TransmuteRuleDef("trans_mithril_obsidian", "Crystallize Mithril -> Obsidian", "Ore Synthesis", "mithril_ore", "Mithril Ore", 2, "coal", "Forge Coal", 2, outputId = "obsidian_shard", outputQty = 1, minAlchemy = 55.0, summary = "2x Mithril Ore + 2x Coal -> 1x Obsidian Shard"),
    TransmuteRuleDef("trans_garnet_jade", "Refine Garnet -> Forest Jade", "Gem Ladder", "gem_garnet", "Rough Garnet", 2, outputId = "gem_jade", outputQty = 1, minAlchemy = 15.0, summary = "2x Rough Garnet -> 1x Forest Jade"),
    TransmuteRuleDef("trans_jade_sapphire", "Refine Jade -> Star Sapphire", "Gem Ladder", "gem_jade", "Forest Jade", 2, outputId = "gem_sapphire", outputQty = 1, minAlchemy = 25.0, summary = "2x Forest Jade -> 1x Star Sapphire"),
    TransmuteRuleDef("trans_sapphire_ruby", "Refine Sapphire -> Blood Ruby", "Gem Ladder", "gem_sapphire", "Star Sapphire", 2, outputId = "gem_ruby", outputQty = 1, minAlchemy = 35.0, summary = "2x Star Sapphire -> 1x Blood Ruby"),
    TransmuteRuleDef("trans_ruby_sunstone", "Refine Ruby -> Caldera Sunstone", "Gem Ladder", "gem_ruby", "Blood Ruby", 2, outputId = "gem_sunstone", outputQty = 1, minAlchemy = 45.0, summary = "2x Blood Ruby -> 1x Caldera Sunstone"),
    TransmuteRuleDef("trans_sunstone_amethyst", "Refine Sunstone -> Void Amethyst", "Gem Ladder", "gem_sunstone", "Caldera Sunstone", 2, outputId = "gem_amethyst", outputQty = 1, minAlchemy = 55.0, summary = "2x Caldera Sunstone -> 1x Void Amethyst"),
    TransmuteRuleDef("trans_amethyst_opal", "Condense Amethyst -> Fire Opal", "Gem Ladder", "gem_amethyst", "Void Amethyst", 2, "fey_dust", "Fey-Pollen", 1, outputId = "gem_opal", outputQty = 1, minAlchemy = 65.0, summary = "2x Void Amethyst + 1x Fey-Pollen -> 1x Arcane Fire Opal"),
    TransmuteRuleDef("trans_herbs_feydust", "Distill Herbs -> Fey-Pollen", "Essence", "arcane_herb", "Moonleaf Herb", 3, outputId = "fey_dust", outputQty = 1, minAlchemy = 18.0, summary = "3x Moonleaf Herb -> 1x Luminous Fey-Pollen"),
    TransmuteRuleDef("trans_volatile_berserk", "Synthesize Berserk Draught", "Essence", "arcane_herb", "Moonleaf Herb", 3, "wild_berries", "Wild Berries", 4, outputId = "elixir_berserk", outputQty = 1, minAlchemy = 30.0, summary = "3x Moonleaf + 4x Berries -> 1x Frenzy Berserk Elixir"),
)

data class CraftingMilestonePerk(
    val id: String,
    val skillId: SkillId,
    val requiredLevel: Int,
    val title: String,
    val summary: String,
)

val CRAFTING_MILESTONE_PERKS: List<CraftingMilestonePerk> = listOf(
    CraftingMilestonePerk("bs_25", SkillId.BLACKSMITHING, 25, "Tempered Quench", "+25% Blade Quench elemental bonus"),
    CraftingMilestonePerk("bs_50", SkillId.BLACKSMITHING, 50, "Socket Forger", "+1 bonus socket chance on forged gear"),
    CraftingMilestonePerk("bs_75", SkillId.BLACKSMITHING, 75, "Masterwork Anvil", "+14% Masterwork/Superior forge roll"),
    CraftingMilestonePerk("bs_100", SkillId.BLACKSMITHING, 100, "Living Forge", "+1 guaranteed socket on all forged gear"),
    CraftingMilestonePerk("tailor_25", SkillId.TAILORING, 25, "Reinforced Seams", "+15% Tailoring Lining armor efficiency"),
    CraftingMilestonePerk("tailor_50", SkillId.TAILORING, 50, "Weatherproof Weave", "+10% Cold, Heat & Rain insulation"),
    CraftingMilestonePerk("tailor_75", SkillId.TAILORING, 75, "Silk-Rune Thread", "+14% Masterwork tailoring roll"),
    CraftingMilestonePerk("tailor_100", SkillId.TAILORING, 100, "Grand Couturier", "+5% Move Speed from tailored mastery"),
    CraftingMilestonePerk("alch_25", SkillId.ALCHEMY, 25, "Potent Distillate", "+25% Elixir & Tonic duration"),
    CraftingMilestonePerk("alch_50", SkillId.ALCHEMY, 50, "Catalyst Alchemist", "25% double yield on transmutation & brews"),
    CraftingMilestonePerk("alch_75", SkillId.ALCHEMY, 75, "Volatile Mastery", "+25% Alchemical Bomb blast damage"),
    CraftingMilestonePerk("alch_100", SkillId.ALCHEMY, 100, "Philosopher's Touch", "30% chance to preserve transmutation catalysts"),
    CraftingMilestonePerk("tink_25", SkillId.TINKERING, 25, "Precision Gears", "+15s Artificer Ward & Construct duration"),
    CraftingMilestonePerk("tink_50", SkillId.TINKERING, 50, "Master Locksmith", "+20% Aether Ward shield strength"),
    CraftingMilestonePerk("tink_75", SkillId.TINKERING, 75, "Clockwork Overclock", "+30% Clockwork Sentinel bolt damage"),
    CraftingMilestonePerk("tink_100", SkillId.TINKERING, 100, "Grand Artificer", "+14% Tinkering Masterwork roll & socket"),
    CraftingMilestonePerk("rc_25", SkillId.RUNECRAFT, 25, "Aether Resonance", "+15% embedded gem socket stats"),
    CraftingMilestonePerk("rc_50", SkillId.RUNECRAFT, 50, "Twin-Sigil Etcher", "+15% Proc Rune trigger odds"),
    CraftingMilestonePerk("rc_75", SkillId.RUNECRAFT, 75, "Arcane Preservation", "+15% Spell Reagent conservation"),
    CraftingMilestonePerk("rc_100", SkillId.RUNECRAFT, 100, "Grand Runesmith", "+6 Arcane Power & +14% Runecraft crit roll"),
)

fun syncCraftingMilestonePerks(session: GameWorldSession) {
    val p = session.player
    for (perk in CRAFTING_MILESTONE_PERKS) {
        val lv = (p.skills[perk.skillId] ?: 0.0).toInt()
        if (lv >= perk.requiredLevel && perk.id !in p.unlockedCraftingPerks) {
            p.unlockedCraftingPerks += perk.id
            spawnFloatingText(session, p.x, p.y - 1.55, "Perk: ${perk.title}!", "#fbbf24", 2.0)
            setStatus(session, "Crafting Perk Unlocked: ${perk.title} (${getSkillDisplayName(perk.skillId)} ${perk.requiredLevel}) — ${perk.summary}")
            sfx.skillUp()
        }
    }
}

fun tryUnlockRareBlueprint(session: GameWorldSession, sourceLabel: String): RareBlueprintDiscoveryDef? {
    val p = session.player
    val locked = RARE_DISCOVERY_BLUEPRINTS.filter { it.blueprintId !in p.discoveredBlueprints }
    if (locked.isEmpty()) return null
    val picked = locked[Random.nextInt(locked.size)]
    p.discoveredBlueprints += picked.blueprintId
    awardFame(session, 14, "uncovering ${picked.blueprint.name}")
    sfx.landmark()
    spawnParticles(session, p.x, p.y, "#fbbf24", 14, 2.6)
    spawnFloatingText(session, p.x, p.y - 1.55, "Blueprint: ${picked.blueprint.name}!", "#fbbf24", 2.1)
    setStatus(session, "Discovered Rare Forge Blueprint from $sourceLabel: ${picked.blueprint.name}!")
    return picked
}

private fun replaceEquipmentInstance(player: PlayerState, oldId: String, updated: GameItem): Boolean {
    val slot = updated.slot
    if (slot != null && player.equipment[slot]?.id == oldId) {
        player.equipment[slot] = updated
        return true
    }
    if (player.altWeapon?.id == oldId) {
        player.altWeapon = updated
        return true
    }
    if (player.altOffhand?.id == oldId) {
        player.altOffhand = updated
        return true
    }
    val idx = player.inventory.indexOfFirst { it.id == oldId }
    if (idx >= 0) {
        player.inventory[idx] = updated
        return true
    }
    return false
}

fun socketItemWithGem(
    session: GameWorldSession,
    equipmentItem: GameItem,
    gemTemplateId: String,
    nearAnvilOrBank: Boolean = false,
    callbacks: SimulationCallbacks? = null,
    stationCtx: CraftingStationContext = CraftingStationContext(),
): SocketEnhancementResult {
    val p = session.player
    val reqStations = getSocketGemRequiredStations()
    if (!stationCtx.matchesAny(reqStations)) {
        val msg = "Requires ${formatStationsLabel(reqStations)} nearby to socket gems."
        setStatus(session, msg)
        return SocketEnhancementResult(false, msg)
    }
    if (equipmentItem.category != ItemCategory.EQUIPMENT || equipmentItem.isUnidentified) {
        return SocketEnhancementResult(false, "Select identified equipment to socket.")
    }
    if (equipmentItem.sockets <= 0) {
        return SocketEnhancementResult(false, "${equipmentItem.name} has no sockets — Punch a Socket first.")
    }
    if (equipmentItem.embeddedGems.size >= equipmentItem.sockets) {
        return SocketEnhancementResult(false, "All ${equipmentItem.sockets} socket(s) on ${equipmentItem.name} are filled.")
    }
    val spec = SOCKETABLE_GEMS[gemTemplateId]
        ?: return SocketEnhancementResult(false, "Selected item cannot be socketed into gear.")
    if (getAvailableResourceQty(p, gemTemplateId, nearAnvilOrBank) < 1) {
        return SocketEnhancementResult(false, "Requires 1x ${spec.name}.")
    }

    consumeCraftingResourceQty(p, gemTemplateId, 1, nearAnvilOrBank)
    val nextGems = equipmentItem.embeddedGems + gemTemplateId
    val updated = equipmentItem.copy(
        embeddedGems = nextGems,
        maxDurability = (equipmentItem.maxDurability ?: 60) + 10,
        durability = min((equipmentItem.maxDurability ?: 60) + 10, (equipmentItem.durability ?: 60) + 15),
    )
    if (!replaceEquipmentInstance(p, equipmentItem.id, updated)) {
        return SocketEnhancementResult(false, "Could not locate target equipment.")
    }

    gainSkill(session, SkillId.RUNECRAFT, 0.85, null, callbacks)
    syncCraftingMilestonePerks(session)
    sfx.cast()
    spawnParticles(session, p.x, p.y, spec.colorHex, 12, 2.4)
    val msg = "Socketed ${spec.name} into ${updated.name} (${spec.bonusLabel})!"
    setStatus(session, msg)
    syncEncumbranceStatus(session)
    return SocketEnhancementResult(true, msg)
}

fun punchEquipmentSocket(
    session: GameWorldSession,
    equipmentItem: GameItem,
    nearAnvilOrBank: Boolean = false,
    callbacks: SimulationCallbacks? = null,
    stationCtx: CraftingStationContext = CraftingStationContext(),
): SocketEnhancementResult {
    val p = session.player
    val reqStations = getPunchSocketRequiredStations()
    if (!stationCtx.matchesAny(reqStations)) {
        val msg = "Requires ${formatStationsLabel(reqStations)} nearby to punch gear sockets."
        setStatus(session, msg)
        return SocketEnhancementResult(false, msg)
    }
    if (equipmentItem.category != ItemCategory.EQUIPMENT || equipmentItem.isUnidentified) {
        return SocketEnhancementResult(false, "Select identified equipment.")
    }
    if (equipmentItem.sockets >= 3) {
        return SocketEnhancementResult(false, "${equipmentItem.name} already has the maximum 3 sockets.")
    }
    val bsLv = p.skills[SkillId.BLACKSMITHING] ?: 0.0
    val tinkLv = p.skills[SkillId.TINKERING] ?: 0.0
    val masterLv = max(bsLv, tinkLv)
    val reqLv = when (equipmentItem.sockets) {
        0 -> 15.0
        1 -> 35.0
        else -> 55.0
    }
    if (masterLv < reqLv) {
        return SocketEnhancementResult(false, "Requires Blacksmithing or Tinkering ${reqLv.toInt()} for Socket #${equipmentItem.sockets + 1}.")
    }
    val metalId = if (equipmentItem.sockets >= 2) "mithril_ingot" else "steel_ingot"
    val metalName = if (equipmentItem.sockets >= 2) "Mithril Ingot" else "Steel Ingot"
    val coalQty = if (bsLv >= 50.0) 1 else 2

    if (getAvailableResourceQty(p, metalId, nearAnvilOrBank) < 1 || getAvailableResourceQty(p, "coal", nearAnvilOrBank) < coalQty) {
        return SocketEnhancementResult(false, "Requires 1x $metalName and ${coalQty}x Forge Coal.")
    }

    consumeCraftingResourceQty(p, metalId, 1, nearAnvilOrBank)
    consumeCraftingResourceQty(p, "coal", coalQty, nearAnvilOrBank)
    val updated = equipmentItem.copy(sockets = equipmentItem.sockets + 1)
    if (!replaceEquipmentInstance(p, equipmentItem.id, updated)) {
        return SocketEnhancementResult(false, "Could not locate target equipment.")
    }

    val trainSkill = if (bsLv >= tinkLv) SkillId.BLACKSMITHING else SkillId.TINKERING
    gainSkill(session, trainSkill, 0.95, reqLv, callbacks)
    syncCraftingMilestonePerks(session)
    sfx.anvilStrike(2)
    spawnParticles(session, p.x, p.y, "#fb923c", 10, 2.2)
    val msg = "Forged Socket #${updated.sockets} into ${updated.name}!"
    setStatus(session, msg)
    syncEncumbranceStatus(session)
    return SocketEnhancementResult(true, msg)
}

fun quenchEquipment(
    session: GameWorldSession,
    equipmentItem: GameItem,
    oilTemplateId: String,
    nearAnvilOrBank: Boolean = false,
    callbacks: SimulationCallbacks? = null,
    stationCtx: CraftingStationContext = CraftingStationContext(),
): SocketEnhancementResult {
    val p = session.player
    val reqStations = getQuenchBladeRequiredStations()
    if (!stationCtx.matchesAny(reqStations)) {
        val msg = "Requires ${formatStationsLabel(reqStations)} nearby to permanently quench blades."
        setStatus(session, msg)
        return SocketEnhancementResult(false, msg)
    }
    if (equipmentItem.category != ItemCategory.EQUIPMENT || equipmentItem.isUnidentified) {
        return SocketEnhancementResult(false, "Select identified weapons or offhands to quench.")
    }
    val isWeapon = equipmentItem.slot == EquipSlot.WEAPON || equipmentItem.visuals?.archetype == ItemArchetype.PARRYBLADE
    if (!isWeapon) {
        return SocketEnhancementResult(false, "Only Weapons or Parrying Blades can be oil-quenched.")
    }
    val oilKind = BladeOilKind.fromTemplateId(oilTemplateId)
        ?: return SocketEnhancementResult(false, "Select a valid Blade Oil (Ember, Rime, Viper, or Silver).")
    if (getAvailableResourceQty(p, oilTemplateId, nearAnvilOrBank) < 1) {
        return SocketEnhancementResult(false, "Requires 1x ${oilKind.label}.")
    }

    val element = when (oilKind) {
        BladeOilKind.FIRE -> "Fire"
        BladeOilKind.FROST -> "Frost"
        BladeOilKind.VENOM -> "Venom"
        BladeOilKind.SILVER -> "Silver"
        BladeOilKind.NONE -> "Aether"
    }
    consumeCraftingResourceQty(p, oilTemplateId, 1, nearAnvilOrBank)
    val updated = equipmentItem.copy(
        quenchedElement = element,
        enchantmentBonus = if (element == "Fire" || element == "Silver") 5.0 else 4.0,
    )
    if (!replaceEquipmentInstance(p, equipmentItem.id, updated)) {
        return SocketEnhancementResult(false, "Could not locate target weapon.")
    }

    gainSkill(session, SkillId.BLACKSMITHING, 0.75, null, callbacks)
    syncCraftingMilestonePerks(session)
    sfx.smelt()
    spawnParticles(session, p.x, p.y, oilKind.colorHex, 12, 2.4)
    val msg = "Permanently quenched ${updated.name} in $element Oil!"
    setStatus(session, msg)
    syncEncumbranceStatus(session)
    return SocketEnhancementResult(true, msg)
}

fun applyTailoringLining(
    session: GameWorldSession,
    equipmentItem: GameItem,
    liningTemplateId: String,
    nearAnvilOrBank: Boolean = false,
    callbacks: SimulationCallbacks? = null,
    stationCtx: CraftingStationContext = CraftingStationContext(),
): SocketEnhancementResult {
    val p = session.player
    val reqStations = getApplyLiningRequiredStations()
    if (!stationCtx.matchesAny(reqStations)) {
        val msg = "Requires ${formatStationsLabel(reqStations)} nearby to sew armor linings."
        setStatus(session, msg)
        return SocketEnhancementResult(false, msg)
    }
    if (equipmentItem.category != ItemCategory.EQUIPMENT || equipmentItem.isUnidentified) {
        return SocketEnhancementResult(false, "Select identified armor or a cloak to reinforce.")
    }
    if (equipmentItem.slot !in ARMOR_LINING_SLOTS) {
        return SocketEnhancementResult(false, "Linings fit Head, Chest, Legs, Arms, or Cloak gear.")
    }
    val spec = TAILORING_LININGS[liningTemplateId]
        ?: return SocketEnhancementResult(false, "Select a crafted Tailoring Lining Kit.")
    if (getAvailableResourceQty(p, liningTemplateId, nearAnvilOrBank) < 1) {
        return SocketEnhancementResult(false, "Requires 1x ${spec.name}.")
    }

    consumeCraftingResourceQty(p, liningTemplateId, 1, nearAnvilOrBank)
    val updated = equipmentItem.copy(
        liningId = spec.templateId,
        liningLabel = spec.shortLabel,
    )
    if (!replaceEquipmentInstance(p, equipmentItem.id, updated)) {
        return SocketEnhancementResult(false, "Could not locate target armor.")
    }

    gainSkill(session, SkillId.TAILORING, 0.90, null, callbacks)
    syncCraftingMilestonePerks(session)
    sfx.forge()
    spawnParticles(session, p.x, p.y, spec.colorHex, 12, 2.3)
    val msg = "Sewed ${spec.shortLabel} Lining into ${updated.name} (${spec.summary})!"
    setStatus(session, msg)
    syncEncumbranceStatus(session)
    return SocketEnhancementResult(true, msg)
}

fun transmuteMaterials(
    session: GameWorldSession,
    ruleId: String,
    nearAnvilOrBank: Boolean = false,
    callbacks: SimulationCallbacks? = null,
    stationCtx: CraftingStationContext = CraftingStationContext(),
): GameItem? {
    val p = session.player
    val rule = TRANSMUTE_RULES.firstOrNull { it.id == ruleId } ?: return null
    val reqStations = getTransmuteRequiredStations()
    if (!stationCtx.matchesAny(reqStations)) {
        setStatus(session, "Requires ${formatStationsLabel(reqStations)} nearby for ${rule.title}.")
        return null
    }
    val alch = p.skills[SkillId.ALCHEMY] ?: 0.0
    if (alch < rule.minAlchemy) {
        setStatus(session, "Requires Alchemy ${rule.minAlchemy.toInt()} for ${rule.title}.")
        return null
    }
    if (getAvailableResourceQty(p, rule.inputId, nearAnvilOrBank) < rule.inputQty) {
        setStatus(session, "Need ${rule.inputQty}x ${rule.inputName}.")
        return null
    }
    if (rule.secondaryId != null && rule.secondaryQty > 0) {
        if (getAvailableResourceQty(p, rule.secondaryId, nearAnvilOrBank) < rule.secondaryQty) {
            setStatus(session, "Need ${rule.secondaryQty}x ${rule.secondaryName}.")
            return null
        }
    }

    val preserveChance = if (alch >= 100.0) 0.30 else 0.0
    if (preserveChance <= 0.0 || Random.nextDouble() >= preserveChance) {
        consumeCraftingResourceQty(p, rule.inputId, rule.inputQty, nearAnvilOrBank)
        if (rule.secondaryId != null && rule.secondaryQty > 0) {
            consumeCraftingResourceQty(p, rule.secondaryId, rule.secondaryQty, nearAnvilOrBank)
        }
    }

    val bonusDouble = alch >= 50.0 && Random.nextDouble() < 0.25
    val finalQty = rule.outputQty * (if (bonusDouble) 2 else 1)
    val outItem = createItemFromTemplate(rule.outputId, finalQty)
    addInventoryItem(session, outItem)
    gainSkill(session, SkillId.ALCHEMY, 0.85, rule.minAlchemy, callbacks)
    syncCraftingMilestonePerks(session)
    sfx.alchemy()
    spawnParticles(session, p.x, p.y, "#c084fc", 12, 2.4)
    setStatus(session, "Transmuted ${finalQty}x ${outItem.name}${if (bonusDouble) " (Catalyst Double Yield!)" else ""}!")
    return outItem
}

fun deployArtificerWard(
    session: GameWorldSession,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val p = session.player
    if (p.isDead) {
        setStatus(session, "Spirits cannot deploy Artificer Wards.")
        return false
    }
    if (getInventoryResourceQty(p, "artificer_ward_core") < 1) {
        setStatus(session, "Requires 1x Aether Ward Core in your Pack.")
        return false
    }
    val tink = p.skills[SkillId.TINKERING] ?: 0.0
    val rc = p.skills[SkillId.RUNECRAFT] ?: 0.0
    val shieldMult = if (tink >= 50.0) 1.20 else 1.0
    val durBonus = if (tink >= 25.0) 15.0 else 0.0
    val shieldAmt = ((75.0 + tink * 0.65 + rc * 0.35) * shieldMult).roundToInt().toDouble()
    val durSec = 60.0 + durBonus

    consumeInventoryQty(p, "artificer_ward_core", 1)
    session.activeAetherWardShield = shieldAmt
    session.activeAetherWardMax = shieldAmt
    session.activeAetherWardTimer = durSec

    p.activeBuffs.removeAll { it.kind == BuffKind.ARTIFICER_WARD }
    p.activeBuffs += TimedBuff(
        id = "buff_artificer_ward_${System.nanoTime()}",
        kind = BuffKind.ARTIFICER_WARD,
        label = "Aether Ward (${shieldAmt.toInt()} HP)",
        color = "#38bdf8",
        remainingSec = durSec,
        durationSec = durSec,
        summary = "Absorbs up to ${shieldAmt.toInt()} incoming damage (${durSec.toInt()}s)",
    )
    gainSkill(session, SkillId.TINKERING, 0.75, null, callbacks)
    syncCraftingMilestonePerks(session)
    sfx.cast()
    spawnParticles(session, p.x, p.y, "#38bdf8", 16, 2.8)
    spawnFloatingText(session, p.x, p.y - 1.4, "Aether Ward (+${shieldAmt.toInt()} Shield)!", "#38bdf8", 1.8)
    setStatus(session, "Deployed Aether Ward (${shieldAmt.toInt()} Shield for ${durSec.toInt()}s)!")
    syncEncumbranceStatus(session)
    return true
}

fun summonArtificerConstruct(
    session: GameWorldSession,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val p = session.player
    if (p.isDead) {
        setStatus(session, "Spirits cannot activate Clockwork Constructs.")
        return false
    }
    if (getInventoryResourceQty(p, "construct_automaton_core") < 1) {
        setStatus(session, "Requires 1x Clockwork Sentinel Core in your Pack.")
        return false
    }
    val tink = p.skills[SkillId.TINKERING] ?: 0.0
    val durBonus = if (tink >= 25.0) 15.0 else 0.0
    val durSec = 45.0 + durBonus

    consumeInventoryQty(p, "construct_automaton_core", 1)
    session.activeConstructTimer = durSec
    session.activeConstructCooldown = 0.4
    session.activeConstructName = "Clockwork Sentinel"

    gainSkill(session, SkillId.TINKERING, 1.05, null, callbacks)
    syncCraftingMilestonePerks(session)
    sfx.forge()
    spawnParticles(session, p.x, p.y, "#fbbf24", 18, 3.0)
    spawnFloatingText(session, p.x, p.y - 1.4, "Clockwork Sentinel Active!", "#fbbf24", 1.9)
    setStatus(session, "Activated Clockwork Sentinel (${durSec.toInt()}s combat support)!")
    syncEncumbranceStatus(session)
    return true
}

fun tickArtificerConstructAndWard(
    session: GameWorldSession,
    dt: Double,
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player
    if (session.activeAetherWardTimer > 0.0) {
        session.activeAetherWardTimer = max(0.0, session.activeAetherWardTimer - dt)
        if (session.activeAetherWardTimer <= 0.0 || session.activeAetherWardShield <= 0.0) {
            session.activeAetherWardShield = 0.0
            session.activeAetherWardMax = 0.0
            session.activeAetherWardTimer = 0.0
            p.activeBuffs.removeAll { it.kind == BuffKind.ARTIFICER_WARD }
        }
    }

    if (session.activeConstructTimer > 0.0) {
        session.activeConstructTimer = max(0.0, session.activeConstructTimer - dt)
        session.activeConstructCooldown = max(0.0, session.activeConstructCooldown - dt)
        if (!p.isDead && session.activeConstructCooldown <= 0.0) {
            val target = session.getActiveEnemies()
                .filter { !it.dead && it.disposition != CreatureDisposition.FRIENDLY && hypot(it.x - p.x, it.y - p.y) <= 7.8 }
                .minByOrNull { hypot(it.x - p.x, it.y - p.y) }
            if (target != null) {
                val tink = p.skills[SkillId.TINKERING] ?: 0.0
                val rc = p.skills[SkillId.RUNECRAFT] ?: 0.0
                val overclockMult = if (tink >= 75.0) 1.30 else 1.0
                val boltDmg = (18.0 + tink * 0.32 + rc * 0.20) * overclockMult
                val sx = p.x + 0.55
                val sy = p.y - 0.35
                val dx = target.x - sx
                val dy = target.y - sy
                val len = max(0.1, hypot(dx, dy))
                session.projectiles += Projectile(
                    id = "construct_${System.nanoTime()}_${Random.nextInt(999)}",
                    x = sx,
                    y = sy,
                    vx = (dx / len) * 14.5,
                    vy = (dy / len) * 14.5,
                    damage = boltDmg,
                    fromPlayer = true,
                    color = "#fbbf24",
                    radius = 0.44,
                    ttl = 0.85,
                    isCrit = Random.nextDouble() < 0.16,
                )
                spawnParticles(session, sx, sy, "#fbbf24", 5, 1.6)
                session.activeConstructCooldown = 1.35
            } else {
                session.activeConstructCooldown = 0.45
            }
        }
        if (session.activeConstructTimer <= 0.0) {
            session.activeConstructName = null
            setStatus(session, "Your Clockwork Sentinel powered down.")
        }
    }
}
