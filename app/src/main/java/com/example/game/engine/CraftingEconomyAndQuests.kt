package com.example.game.engine

import com.example.game.audio.sfx
import com.example.game.data.*
import com.example.game.model.*
import com.example.game.world.BIOME_META
import com.example.game.world.BIOME_ORDER
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

data class SmeltRecipeDef(
    val id: String,
    val name: String,
    val outputId: String,
    val minSkill: Double,
    val xpGain: Double,
    val inputs: List<Pair<String, Int>>,
)

val SMELT_RECIPES: List<SmeltRecipeDef> = listOf(
    SmeltRecipeDef("smelt_copper", "Smelt Copper Ingot", "copper_ingot", 0.0, 0.45, listOf("copper_ore" to 2)),
    SmeltRecipeDef("smelt_iron", "Smelt Iron Ingot", "iron_ingot", 12.0, 0.7, listOf("iron_ore" to 2)),
    SmeltRecipeDef("smelt_steel", "Smelt Tempered Steel Ingot", "steel_ingot", 32.0, 1.0, listOf("iron_ingot" to 1, "coal" to 2)),
    SmeltRecipeDef("smelt_mithril", "Smelt Mithril Ingot", "mithril_ingot", 55.0, 1.4, listOf("mithril_ore" to 2, "coal" to 2)),
)

fun getEffectiveBuyPrice(session: GameWorldSession, item: GameItem, merchantId: String? = null): Int {
    val p = session.player
    val mercantile = p.skills[SkillId.MERCANTILE] ?: 0.0
    val sd = session.economy.supplyDemand[item.templateId] ?: 1.0
    val evtMod = session.economy.activeEvent?.modifiers?.let { mods ->
        mods[item.templateId] ?: mods[item.category.wire] ?: 0.0
    } ?: 0.0
    val repPerks = getCivicReputationPerks(p.reputation)
    val deedBonus = computeHeroicDeedMasteryBonuses(p)
    val miraQuest = session.quests.firstOrNull { it.id == "mayors_ledger" }
    val miraDiscount = if (merchantId == "npc_mira" && miraQuest?.branch == "sold_to_mira") -0.15 else 0.0
    val mercDisc = min(0.24, mercantile * 0.0024)
    val mult = (sd + evtMod + repPerks.buyPriceModifier + miraDiscount - mercDisc - deedBonus.bonusTradeDiscountPct).coerceIn(0.45, 2.35)
    if (item.templateId == HOMESTEAD_DEED_TEMPLATE_ID) {
        return max(HOMESTEAD_DEED_MIN_GOLD_PRICE, (HOMESTEAD_DEED_BASE_CHARTER_GOLD * mult).roundToInt())
    }
    return max(1, (item.baseValue * 1.4 * mult).roundToInt())
}

fun getEffectiveSellPrice(session: GameWorldSession, item: GameItem, merchantId: String? = null): Int {
    val p = session.player
    val mercantile = p.skills[SkillId.MERCANTILE] ?: 0.0
    val sd = session.economy.supplyDemand[item.templateId] ?: 1.0
    val evtMod = session.economy.activeEvent?.modifiers?.let { mods ->
        mods[item.templateId] ?: mods[item.category.wire] ?: 0.0
    } ?: 0.0
    val repPerks = getCivicReputationPerks(p.reputation)
    val deedBonus = computeHeroicDeedMasteryBonuses(p)
    val mercBonus = min(0.32, mercantile * 0.0032)
    val miraQuest = session.quests.firstOrNull { it.id == "mayors_ledger" }
    val miraBonus = if (merchantId == "npc_mira" && miraQuest?.branch == "sold_to_mira") 0.12 else 0.0
    val isFence = isFenceMerchantId(session, merchantId)
    val fenceBonus = if (isFence) min(0.24, (p.skills[SkillId.SUBTERFUGE] ?: 0.0) * 0.0024) else 0.0
    val mult = (sd + evtMod + repPerks.sellPriceModifier + mercBonus + miraBonus + fenceBonus + deedBonus.bonusTradeDiscountPct).coerceIn(0.40, 2.35)
    if (item.templateId == HOMESTEAD_DEED_TEMPLATE_ID) {
        return min(2_500, max(500, (item.baseValue * 0.65 * mult).roundToInt()))
    }
    val baseRate = if (isFence && item.isStolen) 0.58 else 0.65
    return max(1, (item.baseValue * baseRate * mult).roundToInt())
}

fun isFenceMerchantId(session: GameWorldSession, merchantId: String?): Boolean {
    if (merchantId == null) return false
    if (merchantId == "npc_vex_fence" || merchantId == "npc_mirek_fence") return true
    return session.world.values.any { z ->
        z.npcs.any { it.id == merchantId && (it.role == NpcRole.FENCE || it.opensMarket == MarketKind.BLACK_MARKET_FENCE) }
    }
}

fun handleSmelt(
    session: GameWorldSession,
    recipeId: String,
    nearAnvilOrBank: Boolean,
    callbacks: SimulationCallbacks? = null,
    stationCtx: CraftingStationContext = CraftingStationContext(),
): Boolean {
    val p = session.player
    val rec = SMELT_RECIPES.firstOrNull { it.id == recipeId } ?: return false
    val reqStations = getSmeltRequiredStations()
    if (!stationCtx.matchesAny(reqStations)) {
        setStatus(session, "Requires ${formatStationsLabel(reqStations)} nearby to smelt ${rec.name}.")
        return false
    }
    val bs = p.skills[SkillId.BLACKSMITHING] ?: 0.0
    if (bs < rec.minSkill) {
        setStatus(session, "Requires Blacksmithing ${rec.minSkill.toInt()} to smelt ${rec.name}.")
        return false
    }
    for ((tid, qty) in rec.inputs) {
        if (getAvailableResourceQty(p, tid, nearAnvilOrBank) < qty) {
            setStatus(session, "Missing materials for ${rec.name}.")
            return false
        }
    }
    for ((tid, qty) in rec.inputs) {
        consumeCraftingResourceQty(p, tid, qty, nearAnvilOrBank)
    }
    val out = createItemFromTemplate(rec.outputId, 1)
    addInventoryItem(session, out)
    gainSkill(session, SkillId.BLACKSMITHING, rec.xpGain, rec.minSkill, callbacks)
    advanceBountyProgress(session, ContractKind.CRAFT, "ingot", 1)
    sfx.smelt()
    setStatus(session, "Smelted 1x ${out.name}!")
    return true
}

fun handleCraftSupply(
    session: GameWorldSession,
    recipeId: String,
    nearAnvilOrBank: Boolean,
    callbacks: SimulationCallbacks? = null,
    activeStation: HouseStationKind? = null,
    stationCtx: CraftingStationContext = CraftingStationContext(),
): Boolean {
    val p = session.player
    val rec = FIELD_CRAFT_RECIPES.firstOrNull { it.id == recipeId } ?: return false
    val effectiveCtx = stationCtx.withHouseStation(activeStation)
    val elig = getFieldCraftEligibility(rec, p, effectiveCtx)
    if (!elig.allowed) {
        setStatus(session, elig.denialReason ?: "Cannot craft ${rec.name} here.")
        return false
    }
    for ((tid, _, qty) in rec.inputs) {
        if (getAvailableResourceQty(p, tid, nearAnvilOrBank) < qty) {
            setStatus(session, "Missing ingredients for ${rec.name}.")
            return false
        }
    }
    val rule = getFieldCraftAccessRule(rec)
    val stationMatches = rule.allowedStations.any {
        it != CraftingStationKind.CAMPFIRE && it in effectiveCtx.activeStations
    } || when (activeStation) {
        HouseStationKind.COOKING_HEARTH -> rec.skillUsed == SkillId.COOKING || rec.skillUsed == SkillId.SURVIVAL || rec.categoryLabel.contains("Food", true) || rec.categoryLabel.contains("Camp", true)
        HouseStationKind.ALCHEMY_TABLE -> rec.skillUsed == SkillId.ALCHEMY || rec.skillUsed == SkillId.MAGERY || rec.skillUsed == SkillId.RUNECRAFT
        HouseStationKind.CRAFTING_BENCH -> rec.skillUsed in setOf(SkillId.TAILORING, SkillId.LUMBERJACKING, SkillId.TINKERING, SkillId.BLACKSMITHING, SkillId.SURVIVAL)
        null -> false
    }
    val alchLv = p.skills[SkillId.ALCHEMY] ?: 0.0
    val isAlchemyRecipe = rec.skillUsed == SkillId.ALCHEMY || rec.categoryLabel == "Alchemy" || rec.categoryLabel == "Blade Oils" || rec.categoryLabel == "Alchemical Bombs"
    var savedReagentName: String? = null
    for ((idx, inp) in rec.inputs.withIndex()) {
        val (tid, name, qty) = inp
        val stationSave = effectiveCtx.hasAlchemyTable && stationMatches && idx == 0 && qty == 1 && Random.nextDouble() < 0.20
        val cleanPruningSave = isAlchemyRecipe && alchLv >= 30.0 && idx == 0 && qty == 1 && Random.nextDouble() < 0.22
        if (stationSave || cleanPruningSave) {
            savedReagentName = name
            continue
        }
        consumeCraftingResourceQty(p, tid, qty, nearAnvilOrBank)
    }
    val twinBatchOdds = when {
        isAlchemyRecipe && alchLv >= 70.0 -> 0.30
        isAlchemyRecipe && alchLv >= 50.0 -> 0.20
        else -> 0.0
    }
    val doubleAlchemyYield = twinBatchOdds > 0.0 && Random.nextDouble() < twinBatchOdds
    val finalOutputQty = if (doubleAlchemyYield) rec.outputQty * 2 else rec.outputQty
    val out = createItemFromTemplate(rec.outputId, finalOutputQty)
    addInventoryItem(session, out)
    if (rec.categoryLabel == "Trash Salvage") {
        p.fishingStats.trashSalvaged += 1
    } else if (rec.categoryLabel == "Gathering Tools") {
        p.totalToolsCrafted += 1
    }
    val finalXp = if (stationMatches) rec.xpGain * 1.15 else rec.xpGain
    gainSkill(session, rec.skillUsed, finalXp, rec.minSkill, callbacks)
    advanceBountyProgress(session, ContractKind.CRAFT, "consumable", 1)
    if (rec.skillUsed == SkillId.ALCHEMY || rec.skillUsed == SkillId.MAGERY) sfx.alchemy() else sfx.forge()
    val bonusSuffix = buildString {
        if (stationMatches) append(" (+15% Station XP)")
        if (doubleAlchemyYield) append(" · Twin Batch 2x!")
        if (savedReagentName != null) append(" · Clean Pruning saved $savedReagentName!")
    }
    setStatus(session, (if (rec.categoryLabel == "Trash Salvage") "Salvaged ${finalOutputQty}x ${out.name}!" else "Crafted ${finalOutputQty}x ${out.name}!") + bonusSuffix)
    return true
}

fun handleForgeCustomItem(
    session: GameWorldSession,
    blueprint: ForgeBlueprintDef,
    materialId: MaterialId,
    style: VisualStyle,
    trim: TrimStyle,
    dyeColor: String,
    customName: String?,
    nearAnvilOrBank: Boolean,
    callbacks: SimulationCallbacks? = null,
    focus: ModularCraftFocus = ModularCraftFocus.BALANCED,
    stationCtx: CraftingStationContext = CraftingStationContext(),
): GameItem? {
    val p = session.player
    val reqStations = getForgeBlueprintRequiredStations(blueprint)
    if (!stationCtx.matchesAny(reqStations)) {
        setStatus(session, "Requires ${formatStationsLabel(reqStations)} nearby to forge ${blueprint.name}.")
        return null
    }
    if (materialId !in blueprint.allowedMaterials) return null
    val matDef = MATERIALS.getValue(materialId)
    val sk = p.skills[blueprint.craftSkill] ?: 0.0
    if (sk < matDef.skillRequired) {
        setStatus(session, "Requires ${getSkillDisplayName(blueprint.craftSkill)} ${matDef.skillRequired.toInt()} to work ${matDef.name}.")
        return null
    }
    val mainResId = MATERIAL_TO_RESOURCE_ID[materialId] ?: return null
    if (getAvailableResourceQty(p, mainResId, nearAnvilOrBank) < blueprint.costQty) {
        setStatus(session, "Need ${blueprint.costQty}x ${getItemDisplayName(mainResId)}.")
        return null
    }
    blueprint.secondaryRes?.let { (secId, secName, secQty) ->
        if (getAvailableResourceQty(p, secId, nearAnvilOrBank) < secQty) {
            setStatus(session, "Need ${secQty}x $secName.")
            return null
        }
    }

    consumeCraftingResourceQty(p, mainResId, blueprint.costQty, nearAnvilOrBank)
    blueprint.secondaryRes?.let { (secId, _, secQty) ->
        consumeCraftingResourceQty(p, secId, secQty, nearAnvilOrBank)
    }

    val bsLv = p.skills[SkillId.BLACKSMITHING] ?: 0.0
    val tinkLv = p.skills[SkillId.TINKERING] ?: 0.0
    val deedCraftBonus = computeHeroicDeedMasteryBonuses(p).bonusCraftQualityPct
    val masterworkBonus = (if (sk >= 75.0) 0.14 else 0.0) + deedCraftBonus
    val extraSockets = (if (bsLv >= 100.0 || tinkLv >= 100.0) 1 else 0) +
        (if (bsLv >= 50.0 && Random.nextDouble() < 0.35) 1 else 0)

    val rolled = rollCraftedEquipment(
        bp = blueprint,
        materialId = materialId,
        style = style,
        trim = trim,
        dyeColor = dyeColor,
        skillLevel = sk,
        crafterName = p.appearance.name,
        customName = customName,
        focus = focus,
        masterworkBonusChance = masterworkBonus,
        extraSocketBonus = extraSockets,
    )
    addInventoryItem(session, rolled.item)
    p.itemsForged += 1

    val xpGain = 0.75 + matDef.tier * 0.45 + (if (rolled.isSuperior) 0.45 else 0.0)
    gainSkill(session, blueprint.craftSkill, xpGain, matDef.skillRequired, callbacks)
    awardFame(session, if (rolled.isSuperior) 8 else 3, "forging ${rolled.item.name}")
    advanceBountyProgress(session, ContractKind.CRAFT, "ingot", 1)

    sfx.forge()
    spawnParticles(session, p.x, p.y, "#fb923c", 12, 2.4)
    val badge = if (rolled.isSuperior) " (${rolled.item.quality?.wire ?: "Superior"}!)" else ""
    setStatus(session, "Forged ${rolled.item.name}$badge!")
    return rolled.item
}

fun handleEquipItem(session: GameWorldSession, item: GameItem, asSecondary: Boolean = false) {
    val p = session.player
    if (item.category != ItemCategory.EQUIPMENT || item.slot == null) return
    if (item.isUnidentified) {
        setStatus(session, "Identify ${item.name} first (Runecraft) before equipping!")
        return
    }
    val minFishLv = getFishingItemMinLevel(item.templateId)
    val playerFishLv = (p.skills[SkillId.FISHING] ?: 0.0).toInt()
    if (minFishLv > 0 && playerFishLv < minFishLv) {
        setStatus(session, "${item.name} requires Fishing Lv $minFishLv (currently Lv $playerFishLv).")
        return
    }
    val targetSlot = if (isArcaneFocusItem(item)) EquipSlot.WEAPON else item.slot
    val normalizedItem = if (item.slot != targetSlot) item.copy(slot = targetSlot) else item
    p.inventory.removeAll { it.id == item.id }
    if (asSecondary && (targetSlot == EquipSlot.WEAPON || targetSlot == EquipSlot.OFFHAND)) {
        val prevAlt = if (targetSlot == EquipSlot.WEAPON) p.altWeapon else p.altOffhand
        if (prevAlt != null) addInventoryItem(session, prevAlt)
        if (targetSlot == EquipSlot.WEAPON) p.altWeapon = normalizedItem else p.altOffhand = normalizedItem
        sfx.equip()
        setStatus(session, "Assigned ${normalizedItem.name} as Secondary ${targetSlot.wire}.")
        return
    }
    val prev = p.equipment[targetSlot]
    if (prev != null) addInventoryItem(session, prev)
    p.equipment[targetSlot] = normalizedItem
    ensureQuickSpellSlotsValid(p)
    sfx.equip()
    val focusNote = if (isArcaneFocusItem(normalizedItem)) {
        val perk = getArcaneFocusPerk(normalizedItem.visuals?.archetype)
        if (perk != null) " (${perk.badge} — 3 Quick Spell Slots active!)" else " (3 Quick Spell Slots active!)"
    } else ""
    setStatus(session, "Equipped ${normalizedItem.name}$focusNote.")
}

fun handleUnequipSlot(session: GameWorldSession, slot: EquipSlot, fromSecondary: Boolean = false) {
    val p = session.player
    if (fromSecondary) {
        val alt = if (slot == EquipSlot.WEAPON) p.altWeapon else if (slot == EquipSlot.OFFHAND) p.altOffhand else null
        if (alt != null) {
            if (slot == EquipSlot.WEAPON) p.altWeapon = null else p.altOffhand = null
            addInventoryItem(session, alt)
            sfx.equip()
            setStatus(session, "Returned ${alt.name} to Pack.")
        }
        return
    }
    val cur = p.equipment.remove(slot) ?: return
    addInventoryItem(session, cur)
    sfx.equip()
    setStatus(session, "Unequipped ${cur.name}.")
}

fun handleDropItem(session: GameWorldSession, item: GameItem) {
    val p = session.player
    if (item.locked) {
        setStatus(session, "${item.name} is locked! Unlock it before dropping.")
        return
    }
    p.inventory.removeAll { it.id == item.id }
    session.groundLoot += GroundLoot(
        id = "drop_${System.nanoTime()}",
        x = p.x + 0.5,
        y = p.y + 0.5,
        gold = 0,
        items = mutableListOf(item),
        ttl = 120.0,
        pickupCooldown = 2.0,
        zoneId = session.currentZone,
        interiorId = session.currentInterior,
    )
    setStatus(session, "Dropped ${item.name}.")
    syncEncumbranceStatus(session)
}

fun handleUseItemFromPack(session: GameWorldSession, item: GameItem, callbacks: SimulationCallbacks? = null) {
    val p = session.player
    if (item.isUnidentified) {
        handleIdentifyRelic(session, item, callbacks)
        return
    }
    if (item.category == ItemCategory.EQUIPMENT) {
        handleEquipItem(session, item, false)
        return
    }
    if (p.isDead) {
        setStatus(session, "Spirits cannot use pack items — resurrect first.")
        return
    }

    // Blade Oils — coat equipped melee weapon for 3 minutes
    BladeOilKind.fromTemplateId(item.templateId)?.let { oilKind ->
        applyBladeOilFromPack(session, oilKind)
        return
    }

    // Throwable Alchemical Bombs — hurl immediately for burst AoE damage + status
    if (ALCHEMICAL_BOMB_SPECS.containsKey(item.templateId)) {
        throwAlchemicalBomb(session, item.templateId, callbacks)
        return
    }

    // Lost Spell Scrolls — permanently learn rare/hidden spells
    val scrollSpec = SPELL_SCROLL_BY_TEMPLATE[item.templateId]
    if (scrollSpec != null) {
        val sp = SPELL_MAP[scrollSpec.spellId]
        if (sp == null) return
        if (sp.id in p.knownSpells) {
            setStatus(session, "You have already mastered ${sp.name} (scroll can be sold to merchants).")
            return
        }
        val magery = p.skills[SkillId.MAGERY] ?: 0.0
        if (magery < sp.minMagery) {
            if (sp.id !in p.hintedSpells) p.hintedSpells += sp.id
            setStatus(session, "Deciphering ${sp.name} requires Magery ${sp.minMagery.toInt()} (currently ${magery.toInt()}). Scroll preserved in Pack!")
            return
        }
        consumeInventoryQty(p, item.templateId, 1)
        p.knownSpells += sp.id
        if (sp.id !in p.hintedSpells) p.hintedSpells += sp.id
        p.activeSpellId = sp.id
        if (p.pinnedSpells.size < 4 && sp.id !in p.pinnedSpells) p.pinnedSpells += sp.id
        val emptyIdx = p.quickSpellSlots.indexOfFirst { it == null }
        if (emptyIdx in 0..2) {
            p.quickSpellSlots[emptyIdx] = sp.id
        }
        ensureQuickSpellSlotsValid(p)
        gainSkill(session, SkillId.MAGERY, 1.45, sp.minMagery, callbacks)
        awardFame(session, 15, "deciphering ${sp.name}")
        sfx.skillUp()
        spawnParticles(session, p.x, p.y, sp.color, 18, 2.8)
        spawnFloatingText(session, p.x, p.y - 1.5, "Learned: ${sp.name}!", sp.color, 2.0)
        setStatus(session, "Deciphered Lost Scroll & learned ${sp.name} (+15 Fame)!")
        return
    }

    when (item.templateId) {
        "treasure_map", "bottled_treasure_map" -> {
            consumeInventoryQty(p, item.templateId, 1)
            val clue = generateTreasureClue(p.skills[SkillId.CARTOGRAPHY] ?: 0.0, p.treasureClues, session.currentZone)
            p.treasureClues += clue
            gainSkill(session, SkillId.CARTOGRAPHY, 0.55, null, callbacks)
            if (item.templateId == "bottled_treasure_map") p.gold += 14
            sfx.landmark()
            setStatus(session, "Uncorked & Charted Treasure Clue: ${clue.title} in ${biomeName(clue.zoneId)} (${clue.x}, ${clue.y})!")
            return
        }
        "riddle_treasure_scroll" -> {
            consumeInventoryQty(p, item.templateId, 1)
            val clue = startRiddleHunt(session)
            gainSkill(session, SkillId.CARTOGRAPHY, 0.65, null, callbacks)
            sfx.landmark()
            setStatus(session, "Decoded Riddle Scroll: \"${clue.title}\" (${biomeName(clue.zoneId)})! Approach its landmark or use Survey Spyglass.")
            return
        }
        "expedition_chain_ledger" -> {
            consumeInventoryQty(p, item.templateId, 1)
            val clue = startExpeditionChain(session)
            gainSkill(session, SkillId.CARTOGRAPHY, 0.85, null, callbacks)
            sfx.landmark()
            setStatus(session, "Started 3-Stage Chain Hunt: ${clue.title} in ${biomeName(clue.zoneId)} (${clue.x}, ${clue.y})!")
            return
        }
        "dungeon_vault_chart" -> {
            consumeInventoryQty(p, item.templateId, 1)
            val clue = startDungeonVaultHunt(session)
            gainSkill(session, SkillId.CARTOGRAPHY, 0.75, null, callbacks)
            sfx.landmark()
            setStatus(session, "Charted Dungeon Cache: ${clue.title} inside ${biomeName(clue.zoneId)} dungeon!")
            return
        }
        "guild_survey_chart" -> {
            if (performSurveySpyglass(session, isChartItem = true, callbacks = callbacks)) {
                consumeInventoryQty(p, item.templateId, 1)
            }
            return
        }
        HOMESTEAD_DEED_TEMPLATE_ID -> {
            beginHomesteadPlacementMode(
                session = session,
                isRelocation = hasPlacedHomestead(p),
                usesGoldRelocationFee = false,
            )
            return
        }
        SMOKE_PELLET_TEMPLATE_ID -> {
            useSmokePellet(session, callbacks)
            return
        }
        FORGED_WRIT_TEMPLATE_ID -> {
            useForgedWatchWrit(session, callbacks)
            return
        }
        "sunken_crate", "sunken_lockbox", "sunken_sea_chest", "sunken_abyssal_coffer" -> {
            consumeInventoryQty(p, item.templateId, 1)
            val loot = openSunkenChestLoot(item.templateId, p.skills[SkillId.FISHING] ?: 0.0)
            p.gold += loot.gold
            awardFame(session, loot.fame, "opened ${item.name}")
            loot.items.forEach { addInventoryItem(session, it) }
            sfx.chest()
            spawnParticles(session, p.x, p.y, "#38bdf8", 14, 2.4)
            setStatus(session, "Opened ${item.name}: ${loot.summary}!")
            syncEncumbranceStatus(session)
            return
        }
        "scroll_storm_log", "scroll_drowned_mint", "scroll_astral_koi", "scroll_abyssal_warning" -> {
            consumeInventoryQty(p, item.templateId, 1)
            val pair = SUNKEN_SCROLL_CHRONICLES[item.templateId]
            if (pair != null) {
                val alreadyKnown = pair.first in p.knownChronicles
                if (!alreadyKnown) p.knownChronicles += pair.first
                awardFame(session, if (alreadyKnown) 4 else 14, "sunken chronicle")
                gainSkill(session, SkillId.CARTOGRAPHY, 0.45, null, callbacks)
                sfx.landmark()
                setStatus(
                    session,
                    if (alreadyKnown) "Re-read ${pair.second} (already recorded in Journal Chronicles)."
                    else "Recorded new Sunken Chronicle in Journal: \"${pair.second}\" (+14 Fame)!",
                )
            }
            return
        }
        "cursed_barnacle_idol", "cursed_wailing_amphora", "cursed_mariners_bell", "cursed_abyssal_orb" -> {
            consumeInventoryQty(p, item.templateId, 1)
            val ectoQty = if (item.templateId == "cursed_abyssal_orb") 2 else 1
            addInventoryItem(session, createItemFromTemplate("ectoplasm", ectoQty))
            val isHex = item.templateId == "cursed_mariners_bell"
            val buff = if (isHex) {
                TimedBuff(
                    id = "buff_sirens_hex_${System.nanoTime()}",
                    kind = BuffKind.SIRENS_HEX,
                    label = "Siren's Hex",
                    color = "#c084fc",
                    remainingSec = 180.0,
                    durationSec = 180.0,
                    summary = "+16% Haunted & +10% Apex Abyssal Fish, -4 Armor (3m)",
                )
            } else {
                TimedBuff(
                    id = "buff_abyssal_fortune_${System.nanoTime()}",
                    kind = BuffKind.ABYSSAL_FORTUNE,
                    label = "Abyssal Fortune",
                    color = "#38bdf8",
                    remainingSec = 210.0,
                    durationSec = 210.0,
                    summary = "+25% Rare/Apex Fish & +20% Sunken Treasure Odds (3.5m)",
                )
            }
            p.activeBuffs.removeAll { it.kind == buff.kind }
            p.activeBuffs += buff
            sfx.cast()
            spawnParticles(session, p.x, p.y, buff.color, 14, 2.4)
            setStatus(session, "Channeled ${item.name}: +${ectoQty}x Spectral Ectoplasm & ${buff.label}!")
            return
        }
        "leather_saddlebag" -> {
            if (p.saddlebagTier >= 3) {
                setStatus(session, "Maximum Saddlebag capacity (+54 lb) already fitted!")
                return
            }
            consumeInventoryQty(p, "leather_saddlebag", 1)
            p.saddlebagTier += 1
            sfx.equip()
            setStatus(session, "Fitted Reinforced Saddlebag Tier ${p.saddlebagTier} (+18 lb Carry Capacity)!")
            return
        }
        "repair_kit" -> {
            val wornTarget = p.equipment.values.filter { it.maxDurability != null && (it.durability ?: 0) < it.maxDurability!! }
                .minByOrNull { (it.durability ?: 0).toDouble() / max(1, it.maxDurability ?: 1) }
            if (wornTarget == null) {
                setStatus(session, "All equipped gear is already at full durability!")
                return
            }
            consumeInventoryQty(p, "repair_kit", 1)
            val maxD = wornTarget.maxDurability ?: 100
            wornTarget.durability = min(maxD, (wornTarget.durability ?: 0) + 45)
            gainSkill(session, SkillId.TINKERING, 0.45, null, callbacks)
            sfx.repair()
            setStatus(session, "Repaired ${wornTarget.name} (${wornTarget.durability}/$maxD Durability).")
            return
        }
        "campfire_kit" -> {
            if (session.currentInterior != null) {
                setStatus(session, "Step outdoors before pitching a Campfire & Bedroll Kit.")
                return
            }
            consumeInventoryQty(p, "campfire_kit", 1)
            session.getZone().nodes += WorldNode(
                id = "camp_${System.nanoTime()}",
                kind = NodeKind.CAMPFIRE,
                name = "Field Campfire & Bedroll",
                x = p.x + 1.0,
                y = p.y + 0.5,
                hp = 999.0,
                maxHp = 999.0,
                biome = session.currentZone,
                blocksMovement = false,
                ttl = 180.0,
            )
            session.rebuildPartition(session.currentZone)
            p.rest = min(100.0, p.rest + 45.0)
            p.stamina = min(p.maxStamina, p.stamina + 30.0)
            gainSkill(session, SkillId.SURVIVAL, 0.5, null, callbacks)
            sfx.heal()
            setStatus(session, "Lit a 3m Field Campfire (use Forge/Cook nearby, +45 Rest).")
            return
        }
        "waystone_charge" -> {
            setStatus(session, "Open your World Atlas to spend Waystone Charges for fast travel!")
            return
        }
        "artificer_ward_core" -> {
            deployArtificerWard(session, callbacks)
            return
        }
        "construct_automaton_core" -> {
            summonArtificerConstruct(session, callbacks)
            return
        }
    }

    if (item.category == ItemCategory.CONSUMABLE) {
        applyConsumableItem(session, item)
    }
}

fun handleRepairItem(
    session: GameWorldSession,
    item: GameItem,
    callbacks: SimulationCallbacks? = null,
    stationCtx: CraftingStationContext = CraftingStationContext(),
): Boolean {
    val reqStations = getRepairOrSalvageRequiredStations()
    if (!stationCtx.matchesAny(reqStations)) {
        setStatus(session, "Requires ${formatStationsLabel(reqStations)} nearby to repair gear (or use a Whetstone Repair Kit from Pack).")
        return false
    }
    val p = session.player
    val maxD = item.maxDurability ?: return false
    val curD = item.durability ?: maxD
    if (curD >= maxD) return false
    val cost = max(2, ((maxD - curD) * 0.25).roundToInt())
    if (p.gold < cost) {
        setStatus(session, "Need ${cost}g to repair ${item.name}.")
        return false
    }
    p.gold -= cost
    item.durability = maxD
    gainSkill(session, SkillId.BLACKSMITHING, 0.3, null, callbacks)
    sfx.repair()
    setStatus(session, "Repaired ${item.name} (-${cost}g).")
    return true
}

fun handleRepairAll(
    session: GameWorldSession,
    callbacks: SimulationCallbacks? = null,
    stationCtx: CraftingStationContext = CraftingStationContext(),
): Int {
    val reqStations = getRepairOrSalvageRequiredStations()
    if (!stationCtx.matchesAny(reqStations)) {
        setStatus(session, "Requires ${formatStationsLabel(reqStations)} nearby for batch repairs.")
        return 0
    }
    val p = session.player
    var repairedCount = 0
    val allGear = p.equipment.values + p.inventory.filter { it.category == ItemCategory.EQUIPMENT }
    for (g in allGear) {
        val maxD = g.maxDurability ?: continue
        val curD = g.durability ?: maxD
        if (curD < maxD) {
            if (handleRepairItem(session, g, callbacks, stationCtx)) repairedCount++ else break
        }
    }
    if (repairedCount > 0) setStatus(session, "Repaired $repairedCount item(s) to full durability.")
    return repairedCount
}

fun handleToggleLockItem(session: GameWorldSession, item: GameItem) {
    item.locked = !item.locked
    sfx.click()
}

fun handleSalvageItem(
    session: GameWorldSession,
    item: GameItem,
    callbacks: SimulationCallbacks? = null,
    stationCtx: CraftingStationContext = CraftingStationContext(),
): Boolean {
    val reqStations = getRepairOrSalvageRequiredStations()
    if (!stationCtx.matchesAny(reqStations)) {
        setStatus(session, "Requires ${formatStationsLabel(reqStations)} nearby to salvage gear.")
        return false
    }
    val p = session.player
    if (item.locked || item.category != ItemCategory.EQUIPMENT || item.isUnidentified) return false
    if (!p.inventory.removeAll { it.id == item.id }) return false
    val res = rollGearSalvage(item)
    res.items.forEach { addInventoryItem(session, it) }
    gainSkill(session, res.skillId, res.xpGain, null, callbacks)
    sfx.smelt()
    setStatus(session, "Salvaged ${item.name} -> ${res.items.joinToString { "${it.quantity}x ${it.name}" }}.")
    return true
}

fun handleSalvageBatch(
    session: GameWorldSession,
    mode: String,
    callbacks: SimulationCallbacks? = null,
    stationCtx: CraftingStationContext = CraftingStationContext(),
): Int {
    val reqStations = getRepairOrSalvageRequiredStations()
    if (!stationCtx.matchesAny(reqStations)) {
        setStatus(session, "Requires ${formatStationsLabel(reqStations)} nearby to salvage gear.")
        return 0
    }
    val p = session.player
    val targets = p.inventory.filter { it ->
        it.category == ItemCategory.EQUIPMENT && !it.locked && !it.isUnidentified &&
            (mode == "all" || it.quality == QualityTier.STANDARD || it.quality == null)
    }
    var count = 0
    for (item in targets) {
        if (handleSalvageItem(session, item, callbacks, stationCtx)) count++
    }
    if (count > 0) setStatus(session, "Batch-salvaged $count piece(s) of gear.")
    return count
}

fun handleIdentifyRelic(session: GameWorldSession, relic: GameItem, callbacks: SimulationCallbacks? = null): GameItem? {
    val p = session.player
    if (!relic.isUnidentified) return null
    val idx = p.inventory.indexOfFirst { it.id == relic.id }
    if (idx < 0) return null
    val runecraft = p.skills[SkillId.RUNECRAFT] ?: 0.0
    val res = identifyRelicItem(relic, runecraft)
    p.inventory[idx] = res.identified
    gainSkill(session, SkillId.RUNECRAFT, res.xpGain, null, callbacks)
    awardFame(session, 5, "identifying ${res.identified.name}")
    sfx.cast()
    setStatus(session, "Identified ${res.identified.name} (+${res.xpGain} Runecraft)!")
    return res.identified
}

fun handleEtchRune(
    session: GameWorldSession,
    targetItem: GameItem,
    recipe: RuneEtchRecipeDef,
    nearAnvilOrBank: Boolean,
    callbacks: SimulationCallbacks? = null,
    stationCtx: CraftingStationContext = CraftingStationContext(),
): Boolean {
    val reqStations = getRunecraftRequiredStations()
    if (!stationCtx.matchesAny(reqStations)) {
        setStatus(session, "Requires ${formatStationsLabel(reqStations)} nearby to etch runes.")
        return false
    }
    val p = session.player
    val rc = p.skills[SkillId.RUNECRAFT] ?: 0.0
    if (rc < recipe.minRunecraft) {
        setStatus(session, "Requires Runecraft ${recipe.minRunecraft.toInt()} to etch ${recipe.name}.")
        return false
    }
    if (getAvailableResourceQty(p, "blank_runestone", nearAnvilOrBank) < 1) {
        setStatus(session, "Requires 1x Carved Runestone.")
        return false
    }
    recipe.extraReagent?.let { (rid, rname, rqty) ->
        if (getAvailableResourceQty(p, rid, nearAnvilOrBank) < rqty) {
            setStatus(session, "Requires ${rqty}x $rname.")
            return false
        }
    }
    val isWeapon = targetItem.slot == EquipSlot.WEAPON || targetItem.visuals?.archetype == ItemArchetype.PARRYBLADE
    if ((recipe.targetType == "weapon" && !isWeapon) || (recipe.targetType == "armor" && isWeapon)) {
        setStatus(session, "${recipe.name} can only be etched onto ${recipe.targetType}.")
        return false
    }

    consumeCraftingResourceQty(p, "blank_runestone", 1, nearAnvilOrBank)
    recipe.extraReagent?.let { (rid, _, rqty) -> consumeCraftingResourceQty(p, rid, rqty, nearAnvilOrBank) }

    val ench = recipe.enchantment
    val newMaxDur = (targetItem.maxDurability ?: 60) + ench.durabilityBonus
    val etched = targetItem.copy(
        name = if (targetItem.name.contains(ench.suffix)) targetItem.name else "${targetItem.name} ${ench.suffix}",
        minDamage = targetItem.minDamage?.let { it + ench.minDmgBonus },
        maxDamage = targetItem.maxDamage?.let { it + ench.maxDmgBonus },
        damage = targetItem.damage?.let { it + (ench.minDmgBonus + ench.maxDmgBonus + 1) / 2 },
        armor = targetItem.armor?.let { it + ench.armorBonus },
        magicBonus = (targetItem.magicBonus ?: 0) + ench.magicBonus,
        critBonus = (targetItem.critBonus ?: 0.0) + ench.critBonus,
        speedMod = (targetItem.speedMod ?: 1.0) + ench.speedBonus,
        maxDurability = newMaxDur,
        durability = newMaxDur,
        enchantment = ench,
        description = "${targetItem.description} · Runecrafted: ${ench.label}${if (ench.procSummary != null) " (${ench.procSummary})" else ""}.",
    )

    // Replace in equipment or inventory
    var replaced = false
    val slot = etched.slot
    if (slot != null && p.equipment[slot]?.id == targetItem.id) {
        p.equipment[slot] = etched
        replaced = true
    } else {
        val invIdx = p.inventory.indexOfFirst { it.id == targetItem.id }
        if (invIdx >= 0) {
            p.inventory[invIdx] = etched
            replaced = true
        }
    }
    if (!replaced) return false

    gainSkill(session, SkillId.RUNECRAFT, 1.35, recipe.minRunecraft, callbacks)
    awardFame(session, 6, "etching ${recipe.name}")
    sfx.cast()
    setStatus(session, "Etched ${recipe.name} onto ${etched.name}!")
    return true
}

fun handleDepositBank(session: GameWorldSession, item: GameItem) {
    val p = session.player
    if (item.locked) {
        setStatus(session, "Unlock ${item.name} before depositing.")
        return
    }
    p.inventory.removeAll { it.id == item.id }
    if (item.stackable) {
        val ex = p.bankItems.firstOrNull { it.templateId == item.templateId }
        if (ex != null) ex.quantity += item.quantity else p.bankItems += item.copy()
    } else {
        p.bankItems += item
    }
    sfx.equip()
    setStatus(session, "Stored ${item.quantity}x ${item.name} in Bank Vault.")
}

fun handleWithdrawBank(session: GameWorldSession, item: GameItem) {
    val p = session.player
    p.bankItems.removeAll { it.id == item.id }
    addInventoryItem(session, item)
    sfx.equip()
    setStatus(session, "Withdrew ${item.quantity}x ${item.name} from Bank Vault.")
}

fun handleDepositAllMaterials(session: GameWorldSession): Int {
    val p = session.player
    val mats = p.inventory.filter { !it.locked && it.category == ItemCategory.RESOURCE }.toList()
    for (m in mats) handleDepositBank(session, m)
    return mats.size
}

fun handleDepositMatchingStacks(session: GameWorldSession): Int {
    val p = session.player
    val bankTids = p.bankItems.filter { it.stackable }.map { it.templateId }.toSet()
    val matching = p.inventory.filter { !it.locked && it.stackable && it.templateId in bankTids }.toList()
    for (m in matching) handleDepositBank(session, m)
    return matching.size
}

fun handleBuyMarket(
    session: GameWorldSession,
    templateId: String,
    qty: Int,
    merchantId: String?,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val p = session.player
    val sample = createItemFromTemplate(templateId, 1)
    val unitPrice = getEffectiveBuyPrice(session, sample, merchantId)
    val total = unitPrice * qty
    if (p.gold < total) {
        setStatus(session, "Need ${total}g to buy ${qty}x ${sample.name}.")
        return false
    }
    p.gold -= total
    addInventoryItem(session, createItemFromTemplate(templateId, qty))
    session.economy.supplyDemand[templateId] = ((session.economy.supplyDemand[templateId] ?: 1.0) + 0.03 * qty).coerceAtMost(1.6)
    gainSkill(session, SkillId.MERCANTILE, 0.25 + qty * 0.05, null, callbacks)
    sfx.coin()
    setStatus(session, "Purchased ${qty}x ${sample.name} for ${total}g.")
    return true
}

fun handleSellMarket(
    session: GameWorldSession,
    item: GameItem,
    qty: Int,
    merchantId: String?,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val p = session.player
    if (item.locked) {
        setStatus(session, "Unlock ${item.name} before selling.")
        return false
    }
    val isFence = isFenceMerchantId(session, merchantId)
    if (item.isStolen && !isFence) {
        sfx.click()
        setStatus(session, "Lawful merchants refuse stolen ${item.name}! Sell or launder it through a Shadow Fence.")
        return false
    }
    val sellQty = min(qty, item.quantity)
    if (sellQty <= 0) return false
    val unitPrice = getEffectiveSellPrice(session, item, merchantId)
    val total = unitPrice * sellQty
    if (item.stackable) {
        if (sellQty >= item.quantity) p.inventory.removeAll { it.id == item.id }
        else item.quantity -= sellQty
    } else {
        p.inventory.removeAll { it.id == item.id }
    }
    p.gold += total
    session.economy.supplyDemand[item.templateId] = ((session.economy.supplyDemand[item.templateId] ?: 1.0) - 0.025 * sellQty).coerceAtLeast(0.6)
    gainSkill(session, SkillId.MERCANTILE, 0.3 + sellQty * 0.05, null, callbacks)
    if (isFence && item.isStolen) {
        gainSkill(session, SkillId.SUBTERFUGE, 0.35 + sellQty * 0.08, null, callbacks)
    }
    sfx.coin()
    setStatus(session, if (isFence && item.isStolen) "Fenced ${sellQty}x ${item.name} for +${total}g." else "Sold ${sellQty}x ${item.name} for +${total}g.")
    return true
}

fun handleSellMarketBatch(
    session: GameWorldSession,
    filter: String, // "fish" | "standard_gear" | "junk" | "stolen"
    merchantId: String?,
    callbacks: SimulationCallbacks? = null,
): Int {
    val p = session.player
    val isFence = isFenceMerchantId(session, merchantId)
    val candidates = p.inventory.filter { it ->
        !it.locked && !it.isUnidentified && (isFence || !it.isStolen) && when (filter) {
            "fish" -> it.templateId.startsWith("fish_")
            "trash" -> isFishingTrash(it.templateId)
            "curios" -> isSunkenCurio(it.templateId)
            "stolen" -> it.isStolen
            "standard_gear" -> it.category == ItemCategory.EQUIPMENT && (it.quality == QualityTier.STANDARD || it.quality == null)
            else -> false
        }
    }
    var soldCount = 0
    for (item in candidates) {
        if (handleSellMarket(session, item, item.quantity, merchantId, callbacks)) soldCount++
    }
    return soldCount
}

fun handleWaystoneFastTravel(session: GameWorldSession, waystoneNode: WorldNode, callbacks: SimulationCallbacks? = null): Boolean {
    val p = session.player
    if (waystoneNode.id !in p.attunedWaystones) {
        setStatus(session, "Touch ${waystoneNode.name} in person first to attune it.")
        return false
    }
    if (getInventoryResourceQty(p, "waystone_charge") < 1) {
        setStatus(session, "Requires 1x Waystone Aether-Charge (craft via Field Craft -> Runecraft or buy from merchants).")
        return false
    }
    consumeInventoryQty(p, "waystone_charge", 1)
    val prevZone = session.currentZone
    session.currentZone = waystoneNode.biome
    session.currentInterior = null
    p.x = waystoneNode.x
    p.y = waystoneNode.y + 1.4
    p.targetX = null
    p.targetY = null
    session.activeTaming = null
    unlockRealmLore(session, waystoneNode.biome)
    val shiftedWeather = syncWeatherForBiomeTransition(session, prevZone, waystoneNode.biome)
    getActiveCompanions(p).forEachIndexed { idx, comp ->
        comp.x = p.x + if (idx == 0) 1.0 else -1.0
        comp.y = p.y + 0.6
    }
    session.worldTileChunkDirty = true
    session.minimapNeedsRebuild = true
    session.lastRevealX = -999
    session.rebuildPartition(session.currentZone)
    gainSkill(session, SkillId.RUNECRAFT, 0.35, null, callbacks)
    sfx.cast()
    spawnParticles(session, p.x, p.y, "#38bdf8", 16, 2.8)
    val weatherSuffix = if (shiftedWeather != null) " · ${shiftedWeather.label}" else ""
    setStatus(session, "Waystone Leap -> ${waystoneNode.name} (${biomeName(waystoneNode.biome)})$weatherSuffix.")
    return true
}

fun handleClaimFishingMilestone(session: GameWorldSession, goal: Int): Boolean {
    val p = session.player
    val def = FISHING_MILESTONES.firstOrNull { it.speciesGoal == goal } ?: return false
    if (goal in p.fishingStats.claimedMilestones || p.fishingStats.species.size < goal) return false
    p.fishingStats.claimedMilestones += goal
    p.gold += def.rewardGold
    awardFame(session, def.rewardFame, "Fishing Milestone: ${def.label}")
    addInventoryItem(session, createItemFromTemplate(def.rewardItem, def.rewardQty))
    sfx.chest()
    setStatus(session, "Claimed Angler Milestone \"${def.label}\": +${def.rewardGold}g, +${def.rewardFame} Fame!")
    return true
}

fun handleClaimContract(session: GameWorldSession, contractId: String, callbacks: SimulationCallbacks? = null): Boolean {
    val p = session.player
    val c = p.contracts.firstOrNull { it.id == contractId } ?: return false
    if (!c.completed || c.claimed) return false
    c.claimed = true
    p.gold += c.rewardGold
    p.reputation += c.rewardRep
    awardFame(session, c.rewardFame, "completing ${c.title}")
    gainSkill(session, c.rewardSkill, c.rewardXp, null, callbacks)
    sfx.chest()
    setStatus(session, "Claimed \"${c.title}\": +${c.rewardGold}g, +${c.rewardFame} Fame!")
    return true
}

fun handleRefreshContracts(session: GameWorldSession) {
    val p = session.player
    val existing = p.contracts.map { it.id }
    p.contracts.clear()
    p.contracts.addAll(rollBountyContracts(existing, p.defeatedElites))
    val awakenedSpawned = p.contracts.count { c ->
        c.isAwakenedHunt && c.eliteId != null && spawnAwakenedElite(session, c.eliteId)
    }
    sfx.click()
    val suffix = if (awakenedSpawned > 0) " ($awakenedSpawned Awakened Elite contract posted!)" else ""
    setStatus(session, "Posted ${p.contracts.size} fresh Valenford Guild Contracts$suffix!")
}

fun handleReadLoreBook(
    session: GameWorldSession,
    bookId: String,
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player
    val book = WorldRegistry.book(bookId) ?: return
    sfx.parchmentRustle()
    val firstRead = bookId !in p.readLoreBooks
    if (firstRead) {
        p.readLoreBooks += bookId
        gainSkill(session, book.insightSkill, 0.65, null, callbacks)
        book.unlocksChronicleId?.let { unlockChronicle(session, it) }
        book.unlocksRumorId?.let { rid ->
            if (rid !in p.knownRumors) {
                p.knownRumors += rid
            }
        }
        spawnFloatingText(session, p.x, p.y - 1.25, "Read: ${book.title}", "#fde68a", 1.6)
        setStatus(session, "Studied '${book.title}' (+${getSkillDisplayName(book.insightSkill)} insight).")
    } else {
        setStatus(session, "Opened '${book.title}'.")
    }
    checkMysteryBookTriggers(session, bookId)
    // Check quests unlocked or advanced by town records
    if (bookId == "book_town_toll_ledger") {
        val bellQ = session.quests.firstOrNull { it.id == "bell_of_silverwind" }
        if (bellQ != null && bellQ.stage == 2) {
            bellQ.stage = 3
            sfx.skillUp()
            spawnFloatingText(session, p.x, p.y - 1.5, "Quest Updated: Toll Bell!", "#fbbf24", 1.8)
            setStatus(session, "The Toll Ledger confirms Master Torin's grandfather cast the bell! Return to Old Barnaby.")
        }
    }
}

fun handleDialogueChoice(
    session: GameWorldSession,
    choice: DialogueChoice,
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player
    val eff = choice.effect ?: return

    eff.takeGold?.let { cost ->
        if (p.gold < cost) {
            setStatus(session, "You need ${cost}g to accept this offer.")
            return
        }
    }

    eff.giveGold?.let { p.gold += it; sfx.coin() }
    eff.takeGold?.let { p.gold = max(0, p.gold - it) }
    eff.giveItem?.let { addInventoryItem(session, createItemFromTemplate(it.templateId, it.quantity)) }
    eff.takeItem?.let { consumeInventoryQty(p, it.templateId, it.quantity) }
    eff.giveFame?.let { awardFame(session, it, "deeds in Valenford") }
    eff.giveReputation?.let { p.reputation += it }
    eff.giveSkillXp?.let { (sk, xp) -> gainSkill(session, sk, xp, null, callbacks) }
    if (eff.teachRareBlueprint) {
        val bp = tryUnlockRareBlueprint(session, "Scholar Lyris")
        if (bp == null) {
            gainSkill(session, SkillId.RUNECRAFT, 1.2, null, callbacks)
            val gem = createItemFromTemplate("gem_jade", 1)
            addInventoryItem(session, gem)
            setStatus(session, "All Rare Blueprints already mastered! Gained Runecraft insight & +1x ${gem.name}.")
        }
    }
    if (eff.healAndRestore) {
        p.hp = p.maxHp
        p.mp = p.maxMp
        p.stamina = p.maxStamina
        p.rest = min(100.0, p.rest + 20.0)
        p.hydration = min(100.0, p.hydration + 15.0)
        sfx.heal()
        spawnParticles(session, p.x, p.y, "#34d399", 12, 2.4)
        spawnFloatingText(session, p.x, p.y - 1.25, "Restored!", "#34d399", 1.5)
    }
    if (eff.grantCampSongBuff) {
        p.rest = min(100.0, p.rest + 24.0)
        p.stamina = min(p.maxStamina, p.stamina + 35.0)
        p.activeBuffs.removeAll { it.kind == BuffKind.RESTED_OUTPOST }
        p.activeBuffs += TimedBuff(
            id = "buff_minstrel_ballad",
            kind = BuffKind.RESTED_OUTPOST,
            label = "Roadside Ballad",
            color = "#f472b6",
            remainingSec = 240.0,
            durationSec = 240.0,
            summary = "+10% Speed & +15% Stam Regen (4m)",
        )
        sfx.heal()
        spawnFloatingText(session, p.x, p.y - 1.25, "Roadside Ballad!", "#f472b6", 1.5)
        setStatus(session, "Inspired by the hearth ballad (+Rest, +Stam & Roadside Ballad buff).")
    }
    eff.markLoreShrineId?.let { shrineId ->
        if (shrineId !in p.resolvedLoreShrines) {
            p.resolvedLoreShrines += shrineId
        }
        applyRegionalShrineBlessing(session, session.currentZone, "Lore Shrine")
    }
    eff.pinWaypoint?.let { wp ->
        p.customWaypoint = wp
        setStatus(session, "Pinned waypoint: ${wp.label ?: biomeName(wp.zoneId)} in ${biomeName(wp.zoneId)}.")
    }
    eff.unlockRumorId?.let { rid ->
        if (rid !in p.knownRumors) {
            p.knownRumors += rid
            spawnFloatingText(session, p.x, p.y - 1.3, "New Rumor Learned", "#fbbf24", 1.3)
        }
    }
    eff.unlockChronicleId?.let { unlockChronicle(session, it) }
    eff.unlockRealmId?.let { unlockRealmLore(session, it) }
    eff.marketShift?.forEach { (k, v) ->
        session.economy.supplyDemand[k] = ((session.economy.supplyDemand[k] ?: 1.0) + v).coerceIn(0.55, 1.8)
    }

    if (eff.questId != null) {
        val q = session.quests.firstOrNull { it.id == eff.questId }
        if (q != null) {
            eff.setQuestStage?.let {
                q.stage = it
                q.subProgress = 0
                if (it in 1..98) {
                    getQuestStageWaypoint(q)?.let { wp -> p.customWaypoint = wp }
                }
            }
            eff.branchChoice?.let { q.branch = it }
            if (eff.completeQuest) {
                q.stage = 99
                awardFame(session, if (q.category == QuestCategory.MAIN_STORY) 120 else 35, "completing ${q.title}")
                p.reputation += if (q.branch == "bandit_pact" || q.branch == "harvested" || q.branch == "sold_to_mira" || q.branch == "shadow_broker") -10 else 15
                sfx.skillUp()
                setStatus(session, "Quest Complete: ${q.title}!")
            }
        }
    }
    if (eff.clearWantedFine) {
        settleCivicRestitutionFine(session)
    }
    if (eff.bookTavernLodging) {
        bookTavernOrOutpostLodging(session, callbacks)
    }
    if (eff.commissionMinstrelBuff) {
        commissionMinstrelBallad(session, callbacks)
    }
    if (eff.grantFestivalBlessing) {
        claimSeasonalFestivalBlessing(session, callbacks)
    }
    if (eff.openHomesteadBuilder) {
        callbacks?.onOpenHomesteadBuilder()
    }
    if (eff.openRiftTrialModal) {
        callbacks?.onOpenRiftTrial()
    }
    eff.startArenaTier?.let { tier ->
        startArenaBout(session, tier, callbacks)
    }
    if (eff.spawnGuardShift && !session.guardShiftSpawned) {
        session.guardShiftSpawned = true
        setStatus(session, "Captain Lyra dispatched Valenford scouts toward Ironcrag pass.")
    }
}

fun handleShrineResolution(session: GameWorldSession, purify: Boolean, callbacks: SimulationCallbacks? = null) {
    val p = session.player
    val q = session.quests.firstOrNull { it.id == "whispering_blight" }
    if (q != null && q.stage == 0) q.stage = 1
    if (q != null && q.stage < 2) {
        q.stage = 2
        q.branch = if (purify) "purified" else "harvested"
    }
    if (purify) {
        p.reputation += 14
        p.hp = p.maxHp
        p.mp = p.maxMp
        gainSkill(session, SkillId.MAGERY, 1.2, null, callbacks)
        sfx.heal()
        setStatus(session, "Purified the Ancient Grove Shrine! Report back to Captain Lyra.")
    } else {
        p.reputation -= 12
        addInventoryItem(session, createItemFromTemplate("fey_dust", 3))
        addInventoryItem(session, createItemFromTemplate("arcane_herb", 3))
        gainSkill(session, SkillId.MAGERY, 1.4, null, callbacks)
        sfx.cast()
        setStatus(session, "Harvested the dark sap (+3 Fey-Pollen, +3 Moonleaf). Report to Captain Lyra.")
    }
}

fun handleCompanionToggleActive(session: GameWorldSession, compId: String) {
    val p = session.player
    val target = p.companions.firstOrNull { it.id == compId } ?: return
    val tamingSkill = p.skills[SkillId.TAMING] ?: 0.0
    val maxSlots = getMaxActiveCompanions(tamingSkill)

    if (target.active) {
        target.active = false
        setStatus(session, "${target.name} stabled cleanly.")
    } else {
        val currentActive = p.companions.filter { it.active }
        if (currentActive.size >= maxSlots) {
            // Stable the earliest active companion to free a slot
            currentActive.first().active = false
        }
        target.active = true
        val slotIdx = p.companions.filter { it.active }.indexOf(target).coerceAtLeast(0)
        target.x = p.x + if (slotIdx == 0) 1.0 else -1.0
        target.y = p.y + 0.8
        target.hp = max(1.0, min(target.maxHp, target.hp))
        val activeNow = p.companions.count { it.active }
        setStatus(session, "${target.name} summoned to your side ($activeNow/$maxSlots active slots)!")
    }
    sfx.click()
}

fun handleCompanionSetStance(session: GameWorldSession, compId: String, stance: CompanionStance) {
    val comp = session.player.companions.firstOrNull { it.id == compId } ?: return
    comp.stance = stance
    sfx.click()
}

fun handleCompanionHeal(session: GameWorldSession, compId: String): Boolean {
    val p = session.player
    val comp = p.companions.firstOrNull { it.id == compId } ?: return false
    val spec = getCreatureTamingSpec(comp.kind)
    if (comp.hp >= comp.maxHp && comp.bondRank >= 5) {
        setStatus(session, "${comp.name} is already at full health and max Bond Rank.")
        return false
    }
    val preferred = listOfNotNull(
        spec.favoredBaitId,
        "taming_treat",
        "roasted_venison",
        "seared_fillet",
        "wild_berries",
    ).distinct()
    val food = preferred.firstOrNull { getInventoryResourceQty(p, it) > 0 }
    if (food == null) {
        setStatus(session, "Carry a Beast Treat, Venison, Fillet, or Berries to feed & bond with ${comp.name}.")
        return false
    }
    val isFavored = food == spec.favoredBaitId
    consumeInventoryQty(p, food, 1)
    comp.hp = min(comp.maxHp, comp.hp + max(25.0, comp.maxHp * 0.48))
    val bondGain = if (isFavored) 32.0 else 18.0
    val bondUp = awardCompanionBondXp(comp, bondGain)
    sfx.heal()
    if (bondUp) {
        sfx.skillUp()
        spawnFloatingText(session, comp.x, comp.y - 1.3, "${comp.name} Bond Rank ${comp.bondRank}!", "#fbbf24", 1.7)
        setStatus(session, "Fed ${getItemDisplayName(food)} to ${comp.name} — Bond Rank rose to ${comp.bondRank}/5!")
    } else {
        setStatus(session, "Fed ${getItemDisplayName(food)} to ${comp.name} (HP ${comp.hp.roundToInt()}/${comp.maxHp.roundToInt()}, +${bondGain.roundToInt()} Bond).")
    }
    return true
}

fun handleCompanionAwaken(
    session: GameWorldSession,
    compId: String,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val p = session.player
    val comp = p.companions.firstOrNull { it.id == compId } ?: return false
    val req = getAwakeningRequirement(comp) ?: run {
        setStatus(session, "${comp.name} has already reached Maximum Awakening (★★★)!")
        return false
    }
    val (canDo, reason) = canAwakenCompanion(comp, p)
    if (!canDo) {
        sfx.tame(false)
        setStatus(session, "Cannot awaken ${comp.name}: $reason.")
        return false
    }

    consumeInventoryQty(p, req.itemTemplateId, req.itemQuantity)
    comp.awakeningStage = req.nextStage
    val baseHp = comp.baseMaxHp ?: comp.maxHp
    val baseDmg = comp.baseDamage ?: comp.damage
    val hpBoost = max(10.0, (baseHp * 0.16).roundToInt().toDouble())
    val dmgBoost = max(2.0, (baseDmg * 0.16).roundToInt().toDouble())
    comp.maxHp += hpBoost
    comp.hp = comp.maxHp
    comp.damage += dmgBoost
    comp.bonusHp += hpBoost
    comp.bonusDamage += dmgBoost
    comp.speed = ((comp.speed + 0.12) * 100.0).roundToInt() / 100.0
    comp.bonusSpeed = ((comp.bonusSpeed + 0.12) * 100.0).roundToInt() / 100.0

    gainSkill(session, SkillId.TAMING, 1.4, req.minTamingSkill, callbacks)
    awardFame(session, 12 * req.nextStage, "awakening ${comp.name}")
    sfx.skillUp()
    spawnParticles(session, comp.x, comp.y, "#fbbf24", 20, 2.9)
    val stars = "★".repeat(comp.awakeningStage)
    spawnFloatingText(session, comp.x, comp.y - 1.4, "$stars Awakened! $stars", "#fbbf24", 2.0)
    setStatus(session, "${comp.name} Awakened to $stars! (+${hpBoost.roundToInt()} HP, +${dmgBoost.roundToInt()} DMG, enhanced Signature!)")
    return true
}

fun handleCompanionRelease(session: GameWorldSession, compId: String) {
    val p = session.player
    val removed = p.companions.firstOrNull { it.id == compId } ?: return
    p.companions.removeAll { it.id == compId }
    setStatus(session, "Released ${removed.name} back into the wilds.")
    sfx.click()
}

fun handleResearchSpell(session: GameWorldSession, spellId: SpellId, tutorGoldOnly: Boolean = false, callbacks: SimulationCallbacks? = null): Boolean {
    val p = session.player
    val sp = SPELL_MAP[spellId] ?: return false
    if (sp.id in p.knownSpells) return false
    val magery = p.skills[SkillId.MAGERY] ?: 0.0
    if (magery < sp.minMagery) {
        setStatus(session, "Requires Magery ${sp.minMagery.toInt()} to master ${sp.name}.")
        return false
    }

    if (tutorGoldOnly && sp.tutorCostGold != null) {
        if (p.gold < sp.tutorCostGold) {
            setStatus(session, "Need ${sp.tutorCostGold}g tuition for ${sp.name}.")
            return false
        }
        p.gold -= sp.tutorCostGold
    } else {
        val rc = sp.researchCost ?: return false
        if (p.gold < rc.gold) {
            setStatus(session, "Need ${rc.gold}g to research ${sp.name}.")
            return false
        }
        for (req in rc.items) {
            if (getInventoryResourceQty(p, req.templateId) < req.quantity) {
                setStatus(session, "Requires ${req.quantity}x ${getItemDisplayName(req.templateId)} to transcribe ${sp.name}.")
                return false
            }
        }
        p.gold -= rc.gold
        for (req in rc.items) consumeInventoryQty(p, req.templateId, req.quantity)
    }

    p.knownSpells += sp.id
    p.activeSpellId = sp.id
    if (p.pinnedSpells.size < 4 && sp.id !in p.pinnedSpells) p.pinnedSpells += sp.id
    val emptySlot = p.quickSpellSlots.indexOfFirst { it == null }
    if (emptySlot in 0..2) {
        p.quickSpellSlots[emptySlot] = sp.id
    }
    ensureQuickSpellSlotsValid(p)
    gainSkill(session, SkillId.MAGERY, 1.1, sp.minMagery, callbacks)
    awardFame(session, 10, "learning ${sp.name}")
    sfx.skillUp()
    setStatus(session, "Learned Spell: ${sp.name}!")
    return true
}

fun handleLearnSecretTutorSpell(
    session: GameWorldSession,
    npc: NPC,
    spellId: SpellId,
    callbacks: SimulationCallbacks? = null,
): Boolean {
    val p = session.player
    val spec = SECRET_TUTOR_SPELL_MAP[spellId] ?: return false
    val sp = SPELL_MAP[spellId] ?: return false
    if (npc.role !in spec.allowedRoles) return false
    if (spellId in p.knownSpells) {
        setStatus(session, "You already know ${sp.name}.")
        return false
    }
    val magery = p.skills[SkillId.MAGERY] ?: 0.0
    if (magery < spec.minMagery) {
        if (spellId !in p.hintedSpells) p.hintedSpells += spellId
        setStatus(session, "${npc.name} says: \"Return when your Magery reaches ${spec.minMagery.toInt()} to learn ${sp.name}.\"")
        return false
    }
    if (p.fame < spec.minFame) {
        if (spellId !in p.hintedSpells) p.hintedSpells += spellId
        setStatus(session, "${npc.name} requires Fame ${spec.minFame}+ before entrusting ${sp.name}.")
        return false
    }
    if (p.gold < spec.goldCost) {
        setStatus(session, "Need ${spec.goldCost}g tuition for ${npc.name} to teach ${sp.name}.")
        return false
    }
    p.gold -= spec.goldCost
    p.knownSpells += sp.id
    if (sp.id !in p.hintedSpells) p.hintedSpells += sp.id
    p.activeSpellId = sp.id
    val emptySlot = p.quickSpellSlots.indexOfFirst { it == null }
    if (emptySlot in 0..2) p.quickSpellSlots[emptySlot] = sp.id
    ensureQuickSpellSlotsValid(p)
    gainSkill(session, SkillId.MAGERY, 1.5, spec.minMagery, callbacks)
    awardFame(session, 16, "secret arcane tutelage: ${sp.name}")
    sfx.skillUp()
    spawnParticles(session, p.x, p.y, sp.color, 18, 2.6)
    spawnFloatingText(session, p.x, p.y - 1.5, "Secret Art: ${sp.name}!", sp.color, 2.0)
    setStatus(session, "${npc.name} imparted the secret art of ${sp.name} (-${spec.goldCost}g)!")
    return true
}

fun handleHearHiddenSpellRumor(session: GameWorldSession, npc: NPC): Boolean {
    val p = session.player
    val magery = p.skills[SkillId.MAGERY] ?: 0.0
    val targetMaxTier = when {
        magery >= 65.0 -> 5
        magery >= 40.0 -> 4
        magery >= 20.0 -> 3
        magery >= 8.0 -> 2
        else -> 2
    }
    val unlearnedNew = HIDDEN_SPELL_RUMORS.filter {
        it.rumorId !in p.knownRumors && it.spellId !in p.knownSpells && it.minMageryOrTier <= targetMaxTier
    }
    val fallbackNew = HIDDEN_SPELL_RUMORS.filter { it.rumorId !in p.knownRumors && it.spellId !in p.knownSpells }
    val anyNew = HIDDEN_SPELL_RUMORS.filter { it.rumorId !in p.knownRumors }
    val picked = unlearnedNew.randomOrNull() ?: fallbackNew.randomOrNull() ?: anyNew.randomOrNull()
    if (picked == null) {
        setStatus(session, "${npc.name} smiles: \"You already know every arcane rumor whispered across Valenford.\"")
        sfx.click()
        return false
    }
    p.knownRumors += picked.rumorId
    if (picked.spellId !in p.hintedSpells) p.hintedSpells += picked.spellId
    sfx.landmark()
    spawnFloatingText(session, p.x, p.y - 1.4, "Arcane Rumor Recorded!", "#c084fc", 1.8)
    setStatus(session, "${npc.name} whispers (${picked.rumorTitle}): \"${picked.rumorText}\"")
    return true
}

fun handleTogglePinSpell(session: GameWorldSession, spellId: SpellId) {
    val p = session.player
    if (spellId !in p.knownSpells) return
    if (spellId in p.pinnedSpells) {
        p.pinnedSpells.removeAll { it == spellId }
    } else {
        if (p.pinnedSpells.size >= 4) p.pinnedSpells.removeAt(0)
        p.pinnedSpells += spellId
    }
    sfx.click()
}
