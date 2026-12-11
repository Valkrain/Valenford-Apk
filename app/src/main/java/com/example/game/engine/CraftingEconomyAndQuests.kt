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
    val repDiscount = if (p.reputation >= 40) -0.06 else if (p.reputation <= -25) 0.12 else 0.0
    val miraQuest = session.quests.firstOrNull { it.id == "mayors_ledger" }
    val miraDiscount = if (merchantId == "npc_mira" && miraQuest?.branch == "sold_to_mira") -0.15 else 0.0
    val mercDisc = min(0.24, mercantile * 0.0024)
    val mult = (sd + evtMod + repDiscount + miraDiscount - mercDisc).coerceIn(0.55, 2.2)
    return max(1, (item.baseValue * 1.4 * mult).roundToInt())
}

fun getEffectiveSellPrice(session: GameWorldSession, item: GameItem, merchantId: String? = null): Int {
    val p = session.player
    val mercantile = p.skills[SkillId.MERCANTILE] ?: 0.0
    val sd = session.economy.supplyDemand[item.templateId] ?: 1.0
    val evtMod = session.economy.activeEvent?.modifiers?.let { mods ->
        mods[item.templateId] ?: mods[item.category.wire] ?: 0.0
    } ?: 0.0
    val mercBonus = min(0.32, mercantile * 0.0032)
    val miraQuest = session.quests.firstOrNull { it.id == "mayors_ledger" }
    val miraBonus = if (merchantId == "npc_mira" && miraQuest?.branch == "sold_to_mira") 0.12 else 0.0
    val mult = (sd + evtMod + mercBonus + miraBonus).coerceIn(0.45, 2.1)
    return max(1, (item.baseValue * 0.65 * mult).roundToInt())
}

fun handleSmelt(session: GameWorldSession, recipeId: String, nearAnvilOrBank: Boolean, callbacks: SimulationCallbacks? = null): Boolean {
    val p = session.player
    val rec = SMELT_RECIPES.firstOrNull { it.id == recipeId } ?: return false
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

fun handleCraftSupply(session: GameWorldSession, recipeId: String, nearAnvilOrBank: Boolean, callbacks: SimulationCallbacks? = null): Boolean {
    val p = session.player
    val rec = FIELD_CRAFT_RECIPES.firstOrNull { it.id == recipeId } ?: return false
    val sk = p.skills[rec.skillUsed] ?: 0.0
    if (sk < rec.minSkill) {
        setStatus(session, "Requires ${getSkillDisplayName(rec.skillUsed)} ${rec.minSkill.toInt()} for ${rec.name}.")
        return false
    }
    for ((tid, _, qty) in rec.inputs) {
        if (getAvailableResourceQty(p, tid, nearAnvilOrBank) < qty) {
            setStatus(session, "Missing ingredients for ${rec.name}.")
            return false
        }
    }
    for ((tid, _, qty) in rec.inputs) {
        consumeCraftingResourceQty(p, tid, qty, nearAnvilOrBank)
    }
    val out = createItemFromTemplate(rec.outputId, rec.outputQty)
    addInventoryItem(session, out)
    gainSkill(session, rec.skillUsed, rec.xpGain, rec.minSkill, callbacks)
    advanceBountyProgress(session, ContractKind.CRAFT, "consumable", 1)
    if (rec.skillUsed == SkillId.ALCHEMY || rec.skillUsed == SkillId.MAGERY) sfx.alchemy() else sfx.forge()
    setStatus(session, "Crafted ${rec.outputQty}x ${out.name}!")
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
): GameItem? {
    val p = session.player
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

    val rolled = rollCraftedEquipment(
        bp = blueprint,
        materialId = materialId,
        style = style,
        trim = trim,
        dyeColor = dyeColor,
        skillLevel = sk,
        crafterName = p.appearance.name,
        customName = customName,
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
    p.inventory.removeAll { it.id == item.id }
    if (asSecondary && (item.slot == EquipSlot.WEAPON || item.slot == EquipSlot.OFFHAND)) {
        val prevAlt = if (item.slot == EquipSlot.WEAPON) p.altWeapon else p.altOffhand
        if (prevAlt != null) addInventoryItem(session, prevAlt)
        if (item.slot == EquipSlot.WEAPON) p.altWeapon = item else p.altOffhand = item
        sfx.equip()
        setStatus(session, "Assigned ${item.name} as Secondary ${item.slot.wire}.")
        return
    }
    val prev = p.equipment[item.slot]
    if (prev != null) addInventoryItem(session, prev)
    p.equipment[item.slot] = item
    sfx.equip()
    setStatus(session, "Equipped ${item.name}.")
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

    when (item.templateId) {
        "treasure_map" -> {
            consumeInventoryQty(p, "treasure_map", 1)
            val clue = generateTreasureClue(p.skills[SkillId.CARTOGRAPHY] ?: 0.0, p.treasureClues, session.currentZone)
            p.treasureClues += clue
            gainSkill(session, SkillId.CARTOGRAPHY, 0.5, null, callbacks)
            sfx.landmark()
            setStatus(session, "Charted Treasure Clue: ${clue.title} in ${biomeName(clue.zoneId)} (${clue.x}, ${clue.y})!")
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
    }

    if (item.category == ItemCategory.CONSUMABLE) {
        applyConsumableItem(session, item)
    }
}

fun handleRepairItem(session: GameWorldSession, item: GameItem, callbacks: SimulationCallbacks? = null): Boolean {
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

fun handleRepairAll(session: GameWorldSession, callbacks: SimulationCallbacks? = null): Int {
    val p = session.player
    var repairedCount = 0
    val allGear = p.equipment.values + p.inventory.filter { it.category == ItemCategory.EQUIPMENT }
    for (g in allGear) {
        val maxD = g.maxDurability ?: continue
        val curD = g.durability ?: maxD
        if (curD < maxD) {
            if (handleRepairItem(session, g, callbacks)) repairedCount++ else break
        }
    }
    if (repairedCount > 0) setStatus(session, "Repaired $repairedCount item(s) to full durability.")
    return repairedCount
}

fun handleToggleLockItem(session: GameWorldSession, item: GameItem) {
    item.locked = !item.locked
    sfx.click()
}

fun handleSalvageItem(session: GameWorldSession, item: GameItem, callbacks: SimulationCallbacks? = null): Boolean {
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

fun handleSalvageBatch(session: GameWorldSession, mode: String, callbacks: SimulationCallbacks? = null): Int {
    val p = session.player
    val targets = p.inventory.filter { it ->
        it.category == ItemCategory.EQUIPMENT && !it.locked && !it.isUnidentified &&
            (mode == "all" || it.quality == QualityTier.STANDARD || it.quality == null)
    }
    var count = 0
    for (item in targets) {
        if (handleSalvageItem(session, item, callbacks)) count++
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
): Boolean {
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
        description = "${targetItem.description} · Runecrafted: ${ench.label}.",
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
    sfx.coin()
    setStatus(session, "Sold ${sellQty}x ${item.name} for +${total}g.")
    return true
}

fun handleSellMarketBatch(
    session: GameWorldSession,
    filter: String, // "fish" | "standard_gear" | "junk"
    merchantId: String?,
    callbacks: SimulationCallbacks? = null,
): Int {
    val p = session.player
    val candidates = p.inventory.filter { it ->
        !it.locked && !it.isUnidentified && when (filter) {
            "fish" -> it.templateId.startsWith("fish_")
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
    session.currentZone = waystoneNode.biome
    session.currentInterior = null
    p.x = waystoneNode.x
    p.y = waystoneNode.y + 1.4
    p.targetX = null
    p.targetY = null
    unlockRealmLore(session, waystoneNode.biome)
    p.companions.firstOrNull { it.active }?.let {
        it.x = p.x + 1.0; it.y = p.y + 0.6
    }
    session.worldTileChunkDirty = true
    session.minimapNeedsRebuild = true
    session.lastRevealX = -999
    session.rebuildPartition(session.currentZone)
    gainSkill(session, SkillId.RUNECRAFT, 0.35, null, callbacks)
    sfx.cast()
    spawnParticles(session, p.x, p.y, "#38bdf8", 16, 2.8)
    setStatus(session, "Waystone Leap -> ${waystoneNode.name} (${biomeName(waystoneNode.biome)}).")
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
    p.contracts.addAll(rollBountyContracts(existing))
    sfx.click()
    setStatus(session, "Posted 3 fresh Valenford Guild Contracts!")
}

fun handleDialogueChoice(
    session: GameWorldSession,
    choice: DialogueChoice,
    callbacks: SimulationCallbacks? = null,
) {
    val p = session.player
    val eff = choice.effect ?: return

    eff.giveGold?.let { p.gold += it; sfx.coin() }
    eff.takeGold?.let { p.gold = max(0, p.gold - it) }
    eff.giveItem?.let { addInventoryItem(session, createItemFromTemplate(it.templateId, it.quantity)) }
    eff.takeItem?.let { consumeInventoryQty(p, it.templateId, it.quantity) }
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
            eff.setQuestStage?.let { q.stage = it }
            eff.branchChoice?.let { q.branch = it }
            if (eff.completeQuest) {
                q.stage = 99
                awardFame(session, 35, "completing ${q.title}")
                p.reputation += if (q.branch == "bandit_pact" || q.branch == "harvested" || q.branch == "sold_to_mira") -10 else 15
                sfx.skillUp()
                setStatus(session, "Quest Complete: ${q.title}!")
            }
        }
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
    val becomingActive = !target.active
    p.companions.forEach { it.active = false }
    if (becomingActive) {
        target.active = true
        target.x = p.x + 1.0
        target.y = p.y + 0.8
        target.hp = max(1.0, min(target.maxHp, target.hp))
        setStatus(session, "${target.name} summoned to your side!")
    } else {
        setStatus(session, "${target.name} stabled cleanly.")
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
    if (comp.hp >= comp.maxHp) return false
    val food = listOf("taming_treat", "roasted_venison", "seared_fillet", "wild_berries").firstOrNull { getInventoryResourceQty(p, it) > 0 }
    if (food == null) {
        setStatus(session, "Carry a Beast Treat, Venison, Fillet, or Berries to mend ${comp.name}.")
        return false
    }
    consumeInventoryQty(p, food, 1)
    comp.hp = min(comp.maxHp, comp.hp + max(25.0, comp.maxHp * 0.45))
    sfx.heal()
    setStatus(session, "Fed ${getItemDisplayName(food)} to ${comp.name} (HP: ${comp.hp.roundToInt()}/${comp.maxHp.roundToInt()}).")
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
    gainSkill(session, SkillId.MAGERY, 1.1, sp.minMagery, callbacks)
    awardFame(session, 10, "learning ${sp.name}")
    sfx.skillUp()
    setStatus(session, "Learned Spell: ${sp.name}!")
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
