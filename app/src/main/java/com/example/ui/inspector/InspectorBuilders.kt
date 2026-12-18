package com.example.ui.inspector

import com.example.game.data.*
import com.example.game.engine.*
import com.example.game.model.*
import com.example.game.world.BIOME_META
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

private fun qualityHex(quality: QualityTier?, isSuperior: Boolean): String = when (quality) {
    QualityTier.LEGENDARY -> "#F59E0B"
    QualityTier.MASTERWORK -> "#C084FC"
    QualityTier.FINE -> "#38BDF8"
    else -> if (isSuperior) "#34D399" else "#CBD5E1"
}

fun buildItemDetail(
    item: GameItem,
    player: PlayerState? = null,
    subtitleOverride: String? = null,
    extraRows: List<DetailRow> = emptyList(),
    actions: List<DetailAction> = emptyList(),
): InspectableDetail {
    val badges = mutableListOf<DetailBadge>()
    if (item.isUnidentified) {
        badges += DetailBadge("Unidentified Relic", "#A855F7")
    } else {
        item.quality?.let { q ->
            badges += DetailBadge(q.wire, qualityHex(q, item.isSuperior))
        }
        if (item.isSuperior && item.quality == QualityTier.STANDARD) {
            badges += DetailBadge("Superior", "#34D399")
        }
    }
    badges += DetailBadge(item.category.wire.replaceFirstChar { it.uppercase() }, "#67E8F9")
    item.slot?.let { s ->
        badges += DetailBadge("Slot: ${s.wire.uppercase()}", "#E5B94C")
    }
    if (item.isStolen) {
        badges += DetailBadge("STOLEN", "#EF4444")
    }
    if (item.locked) {
        badges += DetailBadge("Locked", "#E5B94C")
    }
    if (item.quantity > 1) {
        badges += DetailBadge("Qty x${item.quantity}", "#CBD5E1")
    }

    val sections = mutableListOf<DetailSection>()

    // 1. Combat & Consumable Stats
    val statRows = mutableListOf<DetailRow>()
    val dmgRange = getItemDamageRange(item)
    if (dmgRange.second > 0) {
        statRows += DetailRow("Damage", "${dmgRange.first} – ${dmgRange.second}", DetailTone.WARNING)
    }
    if ((item.armor ?: 0) > 0) {
        statRows += DetailRow("Armor / Defense", "+${item.armor}", DetailTone.POSITIVE)
    }
    if ((item.magicBonus ?: 0) > 0) {
        statRows += DetailRow("Arcane Power", "+${item.magicBonus}", DetailTone.MAGIC)
    }
    if ((item.critBonus ?: 0.0) > 0.0) {
        statRows += DetailRow("Critical Strike", "+${(item.critBonus!! * 100).roundToInt()}%", DetailTone.GOLD)
    }
    if (item.speedMod != null && item.speedMod != 1.0) {
        val pct = ((item.speedMod - 1.0) * 100).roundToInt()
        statRows += DetailRow("Speed Modifier", "${if (pct >= 0) "+" else ""}$pct%", if (pct >= 0) DetailTone.POSITIVE else DetailTone.WARNING)
    }
    if (item.maxDurability != null) {
        val cur = item.durability ?: item.maxDurability!!
        val maxD = item.maxDurability!!
        val pct = if (maxD > 0) ((cur.toDouble() / maxD) * 100).roundToInt() else 100
        val worn = isItemWorn(item)
        statRows += DetailRow(
            label = "Durability",
            value = "$cur / $maxD ($pct%)${if (worn) " — WORN (-30% effectiveness)" else ""}",
            tone = when {
                worn -> DetailTone.DANGER
                pct < 35 -> DetailTone.WARNING
                else -> DetailTone.NEUTRAL
            },
        )
    }
    if (item.healHp != null) statRows += DetailRow("Restores Health", "+${item.healHp} HP", DetailTone.POSITIVE)
    if (item.healMp != null) statRows += DetailRow("Restores Mana", "+${item.healMp} MP", DetailTone.ACCENT)
    if (item.healStam != null) statRows += DetailRow("Restores Stamina", "+${item.healStam} Stamina", DetailTone.GOLD)
    if (item.restoreFood != null) statRows += DetailRow("Nourishment", "+${item.restoreFood} Food", DetailTone.WARNING)
    if (item.restoreWater != null) statRows += DetailRow("Hydration", "+${item.restoreWater} Water", DetailTone.ACCENT)
    if (item.restoreRest != null) statRows += DetailRow("Restfulness", "+${item.restoreRest} Rest", DetailTone.MAGIC)
    if (item.buffLabel != null) {
        val durStr = item.buffDurationSec?.let { " (${it}s)" } ?: ""
        val descStr = item.buffSummary?.takeIf { it.isNotBlank() }?.let { " — $it" } ?: ""
        statRows += DetailRow("Timed Buff", "${item.buffLabel}$durStr$descStr", DetailTone.MAGIC)
    }
    if (item.isStolen) {
        statRows += DetailRow("Ownership", "STOLEN — refused by lawful shops; sell or launder at a Black-Market Fence", DetailTone.DANGER)
    }
    statRows += extraRows

    if (statRows.isNotEmpty()) {
        sections += DetailSection("Statistics & Effects", rows = statRows)
    }

    // 2. Equipped Comparison
    if (player != null && item.slot != null && !item.isUnidentified) {
        val equipped = player.equipment[item.slot]
        val deltas = getItemComparisonDeltas(item, equipped)
        if (deltas != null && deltas.hasEquipped && equipped != null) {
            val compRows = mutableListOf<DetailRow>()
            compRows += DetailRow("Currently Equipped", equipped.name, DetailTone.NEUTRAL)
            if (deltas.dmgDelta != 0) {
                compRows += DetailRow(
                    "Damage Delta",
                    "${if (deltas.dmgDelta > 0) "+" else ""}${deltas.dmgDelta}",
                    if (deltas.dmgDelta > 0) DetailTone.POSITIVE else DetailTone.DANGER,
                )
            }
            if (deltas.armorDelta != 0) {
                compRows += DetailRow(
                    "Defense Delta",
                    "${if (deltas.armorDelta > 0) "+" else ""}${deltas.armorDelta}",
                    if (deltas.armorDelta > 0) DetailTone.POSITIVE else DetailTone.DANGER,
                )
            }
            if (deltas.magicDelta != 0) {
                compRows += DetailRow(
                    "Arcane Delta",
                    "${if (deltas.magicDelta > 0) "+" else ""}${deltas.magicDelta}",
                    if (deltas.magicDelta > 0) DetailTone.POSITIVE else DetailTone.DANGER,
                )
            }
            if (deltas.critDeltaPct != 0) {
                compRows += DetailRow(
                    "Crit Delta",
                    "${if (deltas.critDeltaPct > 0) "+" else ""}${deltas.critDeltaPct}%",
                    if (deltas.critDeltaPct > 0) DetailTone.POSITIVE else DetailTone.DANGER,
                )
            }
            sections += DetailSection("Comparison vs Equipped", rows = compRows)
        }
    }

    // 3. Augments, Enchantments, Gems, Quenching, Linings & Boss Sets
    val augRows = mutableListOf<DetailRow>()
    val focusEnum = ModularCraftFocus.fromWire(item.craftFocus)
    if (focusEnum != ModularCraftFocus.BALANCED) {
        augRows += DetailRow("Modular Craft Focus", "${focusEnum.label} (${focusEnum.summary})", DetailTone.ACCENT)
    }
    item.enchantment?.let { ench ->
        augRows += DetailRow("Runic Enchantment", "${ench.label}${if (!ench.procSummary.isNullOrBlank()) " · Proc: ${ench.procSummary}" else ""}", DetailTone.MAGIC)
    }
    item.quenchedElement?.let { qEl ->
        augRows += DetailRow("Quenched Edge", "$qEl Elemental Infusion", DetailTone.WARNING)
    }
    item.liningLabel?.let { lin ->
        val spec = item.liningId?.let { TAILORING_LININGS[it] }
        augRows += DetailRow("Tailored Lining", if (spec != null) "$lin (${spec.summary})" else lin, DetailTone.MAGIC)
    }
    if (item.sockets > 0) {
        for (i in 0 until item.sockets) {
            val gId = item.embeddedGems.getOrNull(i)
            if (gId != null) {
                val spec = SOCKETABLE_GEMS[gId]
                augRows += DetailRow("Socket #${i + 1}", if (spec != null) "${spec.name}: ${spec.bonusLabel}" else gId, DetailTone.GOLD)
            } else {
                augRows += DetailRow("Socket #${i + 1}", "Empty (Socket a cut gem at Masterwork Forge)", DetailTone.NEUTRAL)
            }
        }
    }
    item.setId?.let { sId ->
        val setDef = BOSS_SET_BY_ID[sId]
        if (setDef != null) {
            val eqCount = player?.equipment?.values?.count { it.setId == sId } ?: 0
            augRows += DetailRow("Boss Set", "${setDef.name} ($eqCount/${setDef.pieces.size} equipped)", DetailTone.GOLD)
            augRows += DetailRow("2-Piece Bonus", setDef.twoPieceSummary, if (eqCount >= 2) DetailTone.POSITIVE else DetailTone.NEUTRAL)
            augRows += DetailRow("4-Piece Bonus", setDef.fourPieceSummary, if (eqCount >= 4) DetailTone.GOLD else DetailTone.NEUTRAL)
        }
    }
    if (augRows.isNotEmpty()) {
        sections += DetailSection("Augments, Runes & Sets", rows = augRows)
    }

    // 3b. Auto-Used Gathering Tool Profile
    GATHERING_TOOL_BY_TEMPLATE[item.templateId]?.let { tool ->
        val speedPct = ((1.0 - tool.swingCooldownMult) * 100.0).roundToInt()
        val powerPct = ((tool.powerMult - 1.0) * 100.0).roundToInt()
        val yieldPct = (tool.extraYieldChance * 100.0).roundToInt()
        val rarePct = (tool.rareFindBonus * 100.0).roundToInt()
        badges += DetailBadge("Auto-Used Tool", tool.accentHex)
        sections += DetailSection(
            heading = "Gathering Tool (Auto-Used from Pack)",
            rows = listOf(
                DetailRow("Tool Family", "${tool.family.label} · Tier ${tool.tier} (${tool.materialLabel})", DetailTone.GOLD),
                DetailRow("Discipline", tool.family.skillId.name.lowercase().replaceFirstChar { it.uppercase() }, DetailTone.ACCENT),
                DetailRow("Harvest Power & Speed", "+${powerPct}% Power · +${speedPct}% Swing Speed", DetailTone.POSITIVE),
                DetailRow("Yield & Discovery", "+${yieldPct}% Bonus Yield · +${rarePct}% Rare Event / Geode Odds", DetailTone.POSITIVE),
                DetailRow("Skill-Gate Grace", "Softens higher-tier node gates by up to ${tool.skillGateGrace} Lv", DetailTone.MAGIC),
                DetailRow("Usage", "Keep in your Pack — Valenford automatically uses your best tool without equipping.", DetailTone.NEUTRAL),
            ),
        )
    }

    // 4. Appraisal & Provenance
    val unitWeight = getItemUnitWeight(item)
    val totalWeight = ((unitWeight * item.quantity) * 10.0).roundToInt() / 10.0
    val metaRows = mutableListOf(
        DetailRow("Weight", if (item.quantity > 1) "$unitWeight lb each · $totalWeight lb stack" else "$unitWeight lb", DetailTone.NEUTRAL),
        DetailRow("Base Appraisal", "${item.baseValue}g each", DetailTone.GOLD),
    )
    item.craftedBy?.takeIf { it.isNotBlank() }?.let { crafter ->
        metaRows += DetailRow("Provenance / Crafter", crafter, DetailTone.NEUTRAL)
    }
    sections += DetailSection("Appraisal & Provenance", rows = metaRows)

    val descText = item.description.ifBlank { "An item carried in your pack." }

    return InspectableDetail(
        title = if (item.quantity > 1) "${item.name} (x${item.quantity})" else item.name,
        subtitle = subtitleOverride ?: "${item.category.wire.replaceFirstChar { it.uppercase() }}${item.slot?.let { " · ${it.wire.uppercase()}" } ?: ""}",
        accentHex = if (item.isUnidentified) "#A855F7" else qualityHex(item.quality, item.isSuperior),
        visual = InspectVisual.ItemSprite(item.visuals, item.templateId),
        badges = badges,
        paragraphs = listOf(descText),
        sections = sections,
        tipOrLore = if (item.isUnidentified) {
            "Use 'Identify' from your Pack to break the ward using Runecraft and reveal full stats and sockets."
        } else null,
        actions = actions,
    )
}

fun buildFieldCraftRecipeDetail(
    recipe: FieldCraftRecipeDef,
    player: PlayerState,
    nearBank: Boolean,
    actions: List<DetailAction> = emptyList(),
    stationCtx: CraftingStationContext = CraftingStationContext(),
): InspectableDetail {
    val rule = getFieldCraftAccessRule(recipe)
    val elig = getFieldCraftEligibility(recipe, player, stationCtx)
    val sk = player.skills[recipe.skillUsed] ?: 0.0
    val blueprintUnlocked = recipe.id in player.unlockedCartographerRecipes
    val skillMet = elig.skillMet
    val previewItem = createItemFromTemplate(recipe.outputId, recipe.outputQty)

    val reqRows = mutableListOf<DetailRow>()
    reqRows += DetailRow(
        label = "Required Station",
        value = rule.stationRequirementLabel,
        tone = if (elig.stationMet || elig.wildMet) DetailTone.POSITIVE else DetailTone.WARNING,
    )
    reqRows += DetailRow(
        label = "Fieldcraft Tier",
        value = rule.tier.label,
        tone = if (elig.allowed) DetailTone.ACCENT else DetailTone.NEUTRAL,
    )
    reqRows += DetailRow(
        label = "Skill Requirement",
        value = if (blueprintUnlocked) {
            "Unlocked Cartography Blueprint (${getSkillDisplayName(recipe.skillUsed)} Lv.${sk.roundToInt()})"
        } else {
            "${getSkillDisplayName(recipe.skillUsed)} ${recipe.minSkill.toInt()}+ (You: ${sk.roundToInt()})"
        },
        tone = if (skillMet) DetailTone.POSITIVE else DetailTone.DANGER,
    )
    recipe.inputs.forEach { (tid, lbl, qty) ->
        val have = getAvailableResourceQty(player, tid, nearBank)
        reqRows += DetailRow(
            label = lbl,
            value = "$have owned / $qty required${if (nearBank) " (incl. Bank)" else ""}",
            tone = if (have >= qty) DetailTone.POSITIVE else DetailTone.DANGER,
        )
    }

    val outStats = buildList {
        previewItem.healHp?.let { add("+$it HP") }
        previewItem.healMp?.let { add("+$it MP") }
        previewItem.healStam?.let { add("+$it Stam") }
        previewItem.restoreFood?.let { add("+$it Food") }
        previewItem.restoreWater?.let { add("+$it Water") }
        previewItem.restoreRest?.let { add("+$it Rest") }
        previewItem.buffLabel?.let { add("Buff: $it${previewItem.buffDurationSec?.let { d -> " (${d}s)" } ?: ""}") }
        if ((previewItem.damage ?: 0) > 0) add("DMG ${previewItem.damage}")
        if ((previewItem.armor ?: 0) > 0) add("DEF +${previewItem.armor}")
    }

    val sections = mutableListOf(
        DetailSection("Requirements & Ingredients", rows = reqRows),
    )
    if (outStats.isNotEmpty() || previewItem.description.isNotBlank()) {
        sections += DetailSection(
            heading = "Output Item Preview (${previewItem.name} x${recipe.outputQty})",
            rows = if (outStats.isNotEmpty()) listOf(DetailRow("Effects / Stats", outStats.joinToString(" · "), DetailTone.ACCENT)) else emptyList(),
            prose = previewItem.description.takeIf { it.isNotBlank() && it != recipe.description },
        )
    }

    return InspectableDetail(
        title = "${recipe.name} (x${recipe.outputQty})",
        subtitle = "Field Craft · ${recipe.categoryLabel}",
        accentHex = "#E5B94C",
        visual = InspectVisual.ItemSprite(previewItem.visuals, recipe.outputId),
        badges = listOf(
            DetailBadge(recipe.categoryLabel, "#38BDF8"),
            DetailBadge("${getSkillDisplayName(recipe.skillUsed)} ${recipe.minSkill.toInt()}+", if (skillMet) "#34D399" else "#EF4444"),
        ),
        paragraphs = listOf(recipe.description),
        sections = sections,
        actions = actions,
    )
}

fun buildSmeltRecipeDetail(
    recipe: SmeltRecipeDef,
    player: PlayerState,
    nearBank: Boolean,
    actions: List<DetailAction> = emptyList(),
    stationCtx: CraftingStationContext = CraftingStationContext(),
): InspectableDetail {
    val bs = player.skills[SkillId.BLACKSMITHING] ?: 0.0
    val outputItem = createItemFromTemplate(recipe.outputId, 1)
    val reqStations = getSmeltRequiredStations()
    val stationMet = stationCtx.matchesAny(reqStations)
    val rows = mutableListOf(
        DetailRow(
            label = "Required Station",
            value = formatStationsLabel(reqStations),
            tone = if (stationMet) DetailTone.POSITIVE else DetailTone.WARNING,
        ),
        DetailRow(
            label = "Skill Requirement",
            value = "Blacksmithing ${recipe.minSkill.toInt()}+ (You: ${bs.roundToInt()})",
            tone = if (bs >= recipe.minSkill) DetailTone.POSITIVE else DetailTone.DANGER,
        ),
    )
    recipe.inputs.forEach { (tid, qty) ->
        val have = getAvailableResourceQty(player, tid, nearBank)
        rows += DetailRow(
            label = getItemDisplayName(tid),
            value = "$have owned / $qty required${if (nearBank) " (incl. Bank)" else ""}",
            tone = if (have >= qty) DetailTone.POSITIVE else DetailTone.DANGER,
        )
    }
    return InspectableDetail(
        title = recipe.name,
        subtitle = "Forge Smelting · Produces 1x ${outputItem.name}",
        accentHex = "#FB923C",
        visual = InspectVisual.ItemSprite(outputItem.visuals, recipe.outputId),
        badges = listOf(
            DetailBadge("Blacksmithing ${recipe.minSkill.toInt()}+", if (bs >= recipe.minSkill) "#34D399" else "#EF4444"),
            DetailBadge("Value ${outputItem.baseValue}g", "#E5B94C"),
        ),
        paragraphs = listOf(outputItem.description.ifBlank { "Refines raw ore and coal into forged metalwork ingots." }),
        sections = listOf(DetailSection("Smelting Requirements", rows = rows)),
        actions = actions,
    )
}

fun buildForgeBlueprintDetail(
    bp: ForgeBlueprintDef,
    selectedMat: MaterialId,
    player: PlayerState,
    nearBank: Boolean,
    isRare: Boolean = false,
    actions: List<DetailAction> = emptyList(),
    stationCtx: CraftingStationContext = CraftingStationContext(),
): InspectableDetail {
    val matDef = MATERIALS.getValue(selectedMat)
    val resId = MATERIAL_TO_RESOURCE_ID[selectedMat] ?: ""
    val resQty = getAvailableResourceQty(player, resId, nearBank)
    val sk = player.skills[bp.craftSkill] ?: 0.0
    val reqStations = getForgeBlueprintRequiredStations(bp)
    val stationMet = stationCtx.matchesAny(reqStations)
    val odds = getCraftingMasteryOdds(sk, matDef.skillRequired)
    val ranges = getBlueprintAttributeRanges(bp.archetype, selectedMat, VisualStyle.CLASSIC, odds.tierSteps)

    val statRows = mutableListOf<DetailRow>()
    if (ranges.normalMaxDmg.second > 0) {
        statRows += DetailRow("Normal Damage Range", "${ranges.normalMinDmg.first} – ${ranges.normalMaxDmg.second}", DetailTone.WARNING)
        statRows += DetailRow("Superior Damage Range", "${ranges.superiorMinDmg.first} – ${ranges.superiorMaxDmg.second}", DetailTone.GOLD)
    }
    if (ranges.normalArmor.second > 0) {
        statRows += DetailRow("Normal Defense Range", "${ranges.normalArmor.first} – ${ranges.normalArmor.second}", DetailTone.POSITIVE)
        statRows += DetailRow("Superior Defense Range", "${ranges.superiorArmor.first} – ${ranges.superiorArmor.second}", DetailTone.GOLD)
    }
    if (ranges.normalMagic.second > 0) {
        statRows += DetailRow("Arcane Power Range", "+${ranges.normalMagic.first} – +${ranges.normalMagic.second}", DetailTone.MAGIC)
    }
    statRows += DetailRow("Superior Quality Chance", "${(odds.superiorChance * 100).roundToInt()}%", DetailTone.ACCENT)
    statRows += DetailRow("Bonus Enchantment Chance", "${(odds.enchantChance * 100).roundToInt()}%", DetailTone.MAGIC)

    val matRows = mutableListOf(
        DetailRow(
            label = "Required Station",
            value = formatStationsLabel(reqStations),
            tone = if (stationMet) DetailTone.POSITIVE else DetailTone.WARNING,
        ),
        DetailRow(
            label = "Skill Required (${getSkillDisplayName(bp.craftSkill)})",
            value = "${matDef.skillRequired.toInt()}+ for ${matDef.name} (You: ${sk.roundToInt()})",
            tone = if (sk >= matDef.skillRequired) DetailTone.POSITIVE else DetailTone.DANGER,
        ),
        DetailRow(
            label = "Primary Material (${matDef.name})",
            value = "$resQty owned / ${bp.costQty} required",
            tone = if (resQty >= bp.costQty) DetailTone.POSITIVE else DetailTone.DANGER,
        ),
    )
    bp.secondaryRes?.let { (sid, sName, sQty) ->
        val have = getAvailableResourceQty(player, sid, nearBank)
        matRows += DetailRow(
            label = "Secondary ($sName)",
            value = "$have owned / $sQty required",
            tone = if (have >= sQty) DetailTone.POSITIVE else DetailTone.DANGER,
        )
    }

    return InspectableDetail(
        title = "${matDef.name} ${bp.name}",
        subtitle = "Forge Blueprint · ${bp.slot.wire.uppercase()} · ${getSkillDisplayName(bp.craftSkill)}",
        accentHex = matDef.highlightColor,
        visual = InspectVisual.ItemSprite(ItemVisuals(bp.archetype, selectedMat, VisualStyle.CLASSIC, TrimStyle.NONE)),
        badges = buildList {
            add(DetailBadge(bp.slot.wire.uppercase(), "#E5B94C"))
            if (isRare) add(DetailBadge("★ Rare Discovery", "#E5B94C"))
            add(DetailBadge(matDef.name, matDef.highlightColor))
        },
        paragraphs = listOf(bp.description),
        sections = listOf(
            DetailSection("Projected Forge Output", rows = statRows),
            DetailSection("Skill & Material Costs", rows = matRows),
        ),
        actions = actions,
    )
}

fun buildRuneRecipeDetail(
    recipe: RuneEtchRecipeDef,
    player: PlayerState,
    nearBank: Boolean,
    actions: List<DetailAction> = emptyList(),
    stationCtx: CraftingStationContext = CraftingStationContext(),
): InspectableDetail {
    val rcLevel = player.skills[SkillId.RUNECRAFT] ?: 0.0
    val blankStones = getAvailableResourceQty(player, "blank_runestone", nearBank)
    val extra = recipe.extraReagent
    val extraHave = extra?.let { getAvailableResourceQty(player, it.first, nearBank) } ?: 0
    val reqStations = getRunecraftRequiredStations()
    val stationMet = stationCtx.matchesAny(reqStations)

    val rows = mutableListOf(
        DetailRow("Target Equipment Type", recipe.targetType.replaceFirstChar { it.uppercase() }, DetailTone.ACCENT),
        DetailRow("Enchantment Bonus", recipe.enchantment.label, DetailTone.POSITIVE),
    )
    recipe.enchantment.procSummary?.let { proc ->
        rows += DetailRow("Special Rune Proc", proc, DetailTone.GOLD)
    }
    val costRows = mutableListOf(
        DetailRow(
            label = "Required Station",
            value = formatStationsLabel(reqStations),
            tone = if (stationMet) DetailTone.POSITIVE else DetailTone.WARNING,
        ),
        DetailRow(
            label = "Runecraft Level",
            value = "${recipe.minRunecraft.toInt()}+ required (You: ${rcLevel.roundToInt()})",
            tone = if (rcLevel >= recipe.minRunecraft) DetailTone.POSITIVE else DetailTone.DANGER,
        ),
        DetailRow(
            label = "Carved Runestone",
            value = "$blankStones owned / 1 required",
            tone = if (blankStones >= 1) DetailTone.POSITIVE else DetailTone.DANGER,
        ),
    )
    if (extra != null) {
        costRows += DetailRow(
            label = extra.second,
            value = "$extraHave owned / ${extra.third} required",
            tone = if (extraHave >= extra.third) DetailTone.POSITIVE else DetailTone.DANGER,
        )
    }
    return InspectableDetail(
        title = recipe.name,
        subtitle = "Runecraft Etching · ${recipe.category}",
        accentHex = "#C084FC",
        visual = InspectVisual.MonogramBadge("ᛟ", "#C084FC"),
        badges = listOf(
            DetailBadge(recipe.category, "#C084FC"),
            DetailBadge(recipe.targetType.uppercase(), "#67E8F9"),
        ),
        paragraphs = listOf("Etches permanent runic power onto eligible ${recipe.targetType} gear, appending '${recipe.enchantment.suffix}'."),
        sections = listOf(
            DetailSection("Rune Effects", rows = rows),
            DetailSection("Etching Requirements", rows = costRows),
        ),
        actions = actions,
    )
}

fun buildTransmuteDetail(
    rule: TransmuteRuleDef,
    player: PlayerState,
    nearBank: Boolean,
    actions: List<DetailAction> = emptyList(),
    stationCtx: CraftingStationContext = CraftingStationContext(),
): InspectableDetail {
    val alchLv = player.skills[SkillId.ALCHEMY] ?: 0.0
    val inHave = getAvailableResourceQty(player, rule.inputId, nearBank)
    val secHave = rule.secondaryId?.let { getAvailableResourceQty(player, it, nearBank) } ?: 0
    val outSample = createItemFromTemplate(rule.outputId, rule.outputQty)
    val reqStations = getTransmuteRequiredStations()
    val stationMet = stationCtx.matchesAny(reqStations)

    val rows = mutableListOf(
        DetailRow(
            label = "Required Station",
            value = formatStationsLabel(reqStations),
            tone = if (stationMet) DetailTone.POSITIVE else DetailTone.WARNING,
        ),
        DetailRow(
            label = "Alchemy Level",
            value = "${rule.minAlchemy.toInt()}+ required (You: ${alchLv.roundToInt()})",
            tone = if (alchLv >= rule.minAlchemy) DetailTone.POSITIVE else DetailTone.DANGER,
        ),
        DetailRow(
            label = rule.inputName,
            value = "$inHave owned / ${rule.inputQty} required",
            tone = if (inHave >= rule.inputQty) DetailTone.POSITIVE else DetailTone.DANGER,
        ),
    )
    if (rule.secondaryId != null) {
        rows += DetailRow(
            label = rule.secondaryName ?: rule.secondaryId,
            value = "$secHave owned / ${rule.secondaryQty} required",
            tone = if (secHave >= rule.secondaryQty) DetailTone.POSITIVE else DetailTone.DANGER,
        )
    }
    rows += DetailRow("Output", "${rule.outputQty}x ${outSample.name}", DetailTone.GOLD)

    return InspectableDetail(
        title = rule.title,
        subtitle = "Alchemical Transmutation · ${rule.category}",
        accentHex = "#A855F7",
        visual = InspectVisual.ItemSprite(outSample.visuals, rule.outputId),
        badges = listOf(DetailBadge(rule.category, "#A855F7")),
        paragraphs = listOf(
            rule.summary,
            outSample.description.ifBlank { "Refines raw reagents into higher-tier crafting materials." },
        ),
        sections = listOf(DetailSection("Transmutation Formula", rows = rows)),
        tipOrLore = "Alchemy 50 unlocks a 25% chance for double yield; Alchemy 100 preserves 30% of catalysts.",
        actions = actions,
    )
}

fun buildBossSetPieceDetail(
    setDef: BossSetDef,
    piece: BossSetPieceDef,
    player: PlayerState,
    nearBank: Boolean,
    actions: List<DetailAction> = emptyList(),
    stationCtx: CraftingStationContext = CraftingStationContext(),
): InspectableDetail {
    val sk = player.skills[piece.craftSkill] ?: 0.0
    val trophyQty = getAvailableResourceQty(player, setDef.trophyId, nearBank)
    val eqCount = player.equipment.values.count { it.setId == setDef.setId }
    val vis = ItemVisuals(piece.archetype, piece.material, VisualStyle.RUNED, piece.trim, piece.dyeColor)
    val reqStations = getBossSetPieceRequiredStations(piece)
    val stationMet = stationCtx.matchesAny(reqStations)

    val statRows = mutableListOf<DetailRow>()
    piece.damage?.let { statRows += DetailRow("Base Damage", "$it", DetailTone.WARNING) }
    piece.armor?.let { statRows += DetailRow("Defense", "+$it", DetailTone.POSITIVE) }
    piece.magicBonus?.let { statRows += DetailRow("Arcane Power", "+$it", DetailTone.MAGIC) }
    piece.critBonus?.let { statRows += DetailRow("Critical Chance", "+${(it * 100).roundToInt()}%", DetailTone.GOLD) }
    statRows += DetailRow("Max Durability", "${piece.durability}", DetailTone.NEUTRAL)

    val matRows = mutableListOf(
        DetailRow(
            label = "Required Station",
            value = formatStationsLabel(reqStations),
            tone = if (stationMet) DetailTone.POSITIVE else DetailTone.WARNING,
        ),
        DetailRow(
            label = "Skill Required",
            value = "${getSkillDisplayName(piece.craftSkill)} ${piece.minSkill.toInt()}+ (You: ${sk.roundToInt()})",
            tone = if (sk >= piece.minSkill) DetailTone.POSITIVE else DetailTone.DANGER,
        ),
        DetailRow(
            label = "Boss Trophy (${setDef.trophyName})",
            value = "$trophyQty owned / 1 required",
            tone = if (trophyQty >= 1) DetailTone.POSITIVE else DetailTone.DANGER,
        ),
    )
    piece.extraMaterials.forEach { (mid, label, q) ->
        val have = getAvailableResourceQty(player, mid, nearBank)
        matRows += DetailRow(
            label = label,
            value = "$have owned / $q required",
            tone = if (have >= q) DetailTone.POSITIVE else DetailTone.DANGER,
        )
    }

    return InspectableDetail(
        title = piece.name,
        subtitle = "${setDef.name} (${setDef.realmLabel}) · ${piece.slot.wire.uppercase()}",
        accentHex = setDef.accentHex,
        visual = InspectVisual.ItemSprite(vis),
        badges = listOf(
            DetailBadge(setDef.name, setDef.accentHex),
            DetailBadge("Set $eqCount/${setDef.pieces.size}", "#E5B94C"),
        ),
        paragraphs = listOf(piece.description),
        sections = listOf(
            DetailSection("Piece Stats", rows = statRows),
            DetailSection("Set Bonuses (${setDef.name})", rows = listOf(
                DetailRow("2-Piece Bonus", setDef.twoPieceSummary, if (eqCount >= 2) DetailTone.POSITIVE else DetailTone.NEUTRAL),
                DetailRow("4-Piece Bonus", setDef.fourPieceSummary, if (eqCount >= 4) DetailTone.GOLD else DetailTone.NEUTRAL),
                DetailRow("Trophy Source", setDef.trophySource, DetailTone.ACCENT),
            )),
            DetailSection("Forging Requirements", rows = matRows),
        ),
        actions = actions,
    )
}

fun buildSpellDetail(
    spell: SpellDef,
    player: PlayerState,
    known: Boolean,
    veiled: Boolean,
    assignedSlot: Int,
    actions: List<DetailAction> = emptyList(),
): InspectableDetail {
    if (veiled) {
        return InspectableDetail(
            title = "Sealed ${spell.tier.label} Art",
            subtitle = "${spell.school.label} School · ${spell.availability.label}",
            accentHex = "#A855F7",
            visual = InspectVisual.MonogramBadge("?", "#A855F7"),
            badges = listOf(
                DetailBadge(spell.tier.label, "#A855F7"),
                DetailBadge(spell.school.label, spell.school.colorHex),
                DetailBadge(spell.availability.label, "#E5B94C"),
            ),
            paragraphs = listOf(
                "This lost spell remains sealed from your Grimoire.",
                "Uncover forgotten spells via Lost Spell Scrolls in chests, attuning Biome Waystones & Lore Shrines, or asking scholars and merchants for Arcane Rumors.",
            ),
            actions = actions,
        )
    }

    val effMana = getEffectiveSpellManaCost(spell, player)
    val power = getSpellPower(spell, player)
    val cd = getEffectiveSpellCooldown(spell, player)
    val savePct = (getEffectiveFocusReagentSave(spell, player) * 100).roundToInt()
    val magery = player.skills[SkillId.MAGERY] ?: 0.0

    val rows = mutableListOf(
        DetailRow("Mana Cost", "$effMana MP (Base ${spell.manaCost} MP)", DetailTone.ACCENT),
        DetailRow("Estimated Power", "$power", DetailTone.GOLD),
        DetailRow("Cooldown", "${String.format("%.1f", cd)}s", DetailTone.NEUTRAL),
        DetailRow("Required Magery", "${spell.minMagery.toInt()}+ (You: ${magery.roundToInt()})", if (magery >= spell.minMagery) DetailTone.POSITIVE else DetailTone.DANGER),
    )
    if (spell.castReagents.isNotEmpty()) {
        val regs = spell.castReagents.joinToString(", ") { "${it.quantity}x ${getItemDisplayName(it.templateId)}" }
        rows += DetailRow("Cast Reagents", "$regs ($savePct% conservation chance)", DetailTone.MAGIC)
    }
    if (!known) {
        rows += DetailRow("Discovery / Unlock", spell.unlockHint.ifBlank { spell.discoverySource }, DetailTone.GOLD)
        spell.researchCost?.let { rc ->
            val itemsTxt = rc.items.joinToString(", ") { "${it.quantity}x ${getItemDisplayName(it.templateId)}" }
            rows += DetailRow("Research Tuition", "${rc.gold}g${if (itemsTxt.isNotBlank()) " + $itemsTxt" else ""}", DetailTone.ACCENT)
        }
        spell.tutorCostGold?.let { fee ->
            rows += DetailRow("Guild Tuition", "${fee}g", DetailTone.GOLD)
        }
    }

    return InspectableDetail(
        title = spell.name,
        subtitle = "${spell.tier.label} · ${spell.school.label} School",
        accentHex = spell.color,
        visual = InspectVisual.SpellSigil(spell),
        badges = buildList {
            add(DetailBadge(spell.tier.label, spell.color))
            add(DetailBadge(spell.school.label, spell.school.colorHex))
            if (spell.availability != SpellAvailability.BASIC) add(DetailBadge(spell.availability.label, "#E5B94C"))
            if (assignedSlot >= 0) add(DetailBadge("Quick Slot ${assignedSlot + 1}", "#E5B94C"))
            add(DetailBadge(if (known) "Learned" else "Unlearned", if (known) "#34D399" else "#FB923C"))
        },
        paragraphs = listOf(spell.description),
        sections = listOf(DetailSection("Spell Telemetry & Requirements", rows = rows)),
        actions = actions,
    )
}

fun buildSkillDetail(
    skill: SkillInfo,
    level: Double,
    isTracked: Boolean,
    actions: List<DetailAction> = emptyList(),
    player: PlayerState? = null,
): InspectableDetail {
    val rank = getSkillRankInfo(level)
    val mastery = getSkillMasterySummary(skill.id, level)
    val rankRows = SKILL_RANK_TIERS.map { tier ->
        val reached = level >= tier.min
        DetailRow(
            label = "${tier.title} (Lv ${tier.min})",
            value = "${tier.perkHint}${if (tier.fameReward > 0) " · +${tier.fameReward} Fame" else ""}",
            tone = if (reached) DetailTone.POSITIVE else DetailTone.NEUTRAL,
        )
    }
    val harvestPerks = getHarvestPerksForSkill(skill.id)

    return InspectableDetail(
        title = skill.name,
        subtitle = "${skill.category.label} Discipline · Level ${String.format("%.1f", level)} / 100",
        accentHex = if (isTracked) "#E5B94C" else "#38BDF8",
        visual = InspectVisual.MonogramBadge(skill.name.take(2).uppercase(), if (isTracked) "#E5B94C" else "#38BDF8"),
        badges = buildList {
            add(DetailBadge(rank.current.title, "#E5B94C"))
            add(DetailBadge(skill.category.label, "#67E8F9"))
            if (isTracked) add(DetailBadge("Tracked on HUD", "#34D399"))
        },
        paragraphs = listOf(skill.description),
        sections = buildList {
            add(
                DetailSection(
                    heading = "Current Mastery Bonuses",
                    rows = buildList {
                        add(DetailRow("Active Bonuses", mastery, DetailTone.ACCENT))
                        rank.next?.let { nxt ->
                            add(DetailRow("Next Rank", "${nxt.title} at Lv ${nxt.min} (+${nxt.fameReward} Fame)", DetailTone.GOLD))
                        } ?: add(DetailRow("Mastery Status", "Grandmaster Pinnacle Achieved", DetailTone.GOLD))
                    },
                ),
            )
            if (harvestPerks.isNotEmpty()) {
                add(
                    DetailSection(
                        heading = "${skill.name} Milestone Perks (Lv 0–90)",
                        rows = harvestPerks.map { perk ->
                            val unlocked = level >= perk.minSkill
                            DetailRow(
                                label = "Lv ${perk.minSkill} · ${perk.name}",
                                value = perk.summary,
                                tone = if (unlocked) DetailTone.POSITIVE else DetailTone.NEUTRAL,
                            )
                        },
                    ),
                )
                val matchingFamily = GatheringToolFamily.entries.firstOrNull { it.skillId == skill.id }
                val activeTool = if (player != null && matchingFamily != null) findBestPackTool(player, matchingFamily) else null
                val skillNodes = HARVEST_NODE_SPECS.values.filter { it.skillId == skill.id }.sortedBy { it.minSkill }
                add(
                    DetailSection(
                        heading = "Biome Resources & Active Pack Tool",
                        rows = buildList {
                            if (matchingFamily != null) {
                                val toolSummary = if (activeTool != null) {
                                    val spd = ((1.0 - activeTool.swingCooldownMult) * 100.0).roundToInt()
                                    val yld = (activeTool.extraYieldChance * 100.0).roundToInt()
                                    "${activeTool.name} (+${spd}% speed, +${yld}% yield, -${activeTool.skillGateGrace} Lv gate grace)"
                                } else {
                                    "None carried — buy Copper/Iron tools at Smiths or Alchemists, or craft higher tiers in Field Craft."
                                }
                                add(
                                    DetailRow(
                                        label = "Active ${matchingFamily.label}",
                                        value = toolSummary,
                                        tone = if (activeTool != null) DetailTone.GOLD else DetailTone.NEUTRAL,
                                    ),
                                )
                            }
                            skillNodes.forEach { ns ->
                                val grace = activeTool?.skillGateGrace ?: 0
                                val accessible = level >= (ns.minSkill - grace).coerceAtLeast(0)
                                add(
                                    DetailRow(
                                        label = "Lv ${ns.minSkill} · ${ns.displayName}",
                                        value = ns.trainingHint,
                                        tone = if (accessible) DetailTone.POSITIVE else DetailTone.NEUTRAL,
                                    ),
                                )
                            }
                        },
                    ),
                )
            }
            if (skill.id == SkillId.SUBTERFUGE) {
                add(
                    DetailSection(
                        heading = "Subterfuge Abilities & Unlocks",
                        rows = SUBTERFUGE_ABILITY_UNLOCKS.map { u ->
                            val unlocked = level >= u.minSkill
                            DetailRow(
                                label = "Lv ${u.minSkill} · ${u.name}",
                                value = u.summary,
                                tone = if (unlocked) DetailTone.POSITIVE else DetailTone.NEUTRAL,
                            )
                        },
                    ),
                )
            }
            add(DetailSection("Rank Progression Milestones", rows = rankRows))
        },
        actions = actions,
    )
}

fun buildPackGatheringToolsDetail(player: PlayerState): InspectableDetail {
    val activeTools = getActivePackTools(player)
    val senseStats = computeGathererSenseStats(player)
    return InspectableDetail(
        title = "Pack Gathering Tools",
        subtitle = "Auto-Used from Inventory · No Equip Slot Needed",
        accentHex = "#34D399",
        visual = InspectVisual.MonogramBadge("⛏", "#34D399"),
        badges = listOf(
            DetailBadge("Auto-Select Best Tier", "#34D399"),
            DetailBadge(
                if (senseStats.unlocked) "Sense Lv ${senseStats.bestSkillLevel}" else "Sense Unlocks Lv 15",
                if (senseStats.unlocked) "#E5B94C" else "#94A3B8",
            ),
        ),
        paragraphs = listOf(
            "Carry Pickaxes, Felling Hatchets, and Botanical Sickles anywhere in your Pack. Valenford automatically swings your highest-tier tool for each resource node without using weapon or armor slots.",
        ),
        sections = listOf(
            DetailSection(
                heading = "Active Carried Tools",
                rows = GatheringToolFamily.entries.map { fam ->
                    val tool = activeTools[fam]
                    if (tool != null) {
                        val spd = ((1.0 - tool.swingCooldownMult) * 100.0).roundToInt()
                        val pwr = ((tool.powerMult - 1.0) * 100.0).roundToInt()
                        val yld = (tool.extraYieldChance * 100.0).roundToInt()
                        DetailRow(
                            label = fam.label,
                            value = "${tool.name} (+${pwr}% power · +${spd}% speed · +${yld}% yield · -${tool.skillGateGrace} Lv gate)",
                            tone = DetailTone.POSITIVE,
                        )
                    } else {
                        DetailRow(
                            label = fam.label,
                            value = "Bare Hands / Basic Knife — buy Copper or Iron tools from Smiths & Alchemists, or craft in Field Craft.",
                            tone = DetailTone.NEUTRAL,
                        )
                    }
                },
            ),
            DetailSection(
                heading = "Gatherer Sense & Harvest Totals",
                rows = listOf(
                    DetailRow(
                        label = "Gatherer Sense Radar",
                        value = if (senseStats.unlocked) {
                            "Unlocked (${senseStats.bestSkillName} Lv ${senseStats.bestSkillLevel}) · ${senseStats.radiusTiles.roundToInt()}-tile sweep · ${senseStats.highlightDurationSec.roundToInt()}s beacons"
                        } else {
                            "Unlocks at Lv 15 Mining, Lumberjacking, or Alchemy"
                        },
                        tone = if (senseStats.unlocked) DetailTone.GOLD else DetailTone.NEUTRAL,
                    ),
                    DetailRow("Ore Seams Mined", "${player.totalNodesMined}", DetailTone.ACCENT),
                    DetailRow("Trees Felled", "${player.totalTreesFelled}", DetailTone.POSITIVE),
                    DetailRow("Botanicals Harvested", "${player.totalFloraHarvested}", DetailTone.MAGIC),
                    DetailRow("Rare Discoveries", "${player.totalRareHarvestEvents} Motherlodes / Stashes / Surges", DetailTone.GOLD),
                ),
            ),
            DetailSection(
                heading = "Material Tiers (Copper → Obsidian)",
                rows = listOf(
                    DetailRow("Tier 1 · Copper", "Sold by Smiths & Alchemists · +18% power, +6% speed, +10–14% bonus yield"),
                    DetailRow("Tier 2 · Iron", "Sold in towns or forged · +38% power, +12% speed, +22–28% bonus yield"),
                    DetailRow("Tier 3 · Tempered Steel", "Crafted in Field Craft · +62% power, +18% speed, +35–44% bonus yield"),
                    DetailRow("Tier 4 · Mithril", "Crafted in Field Craft · +92% power, +25% speed, +50–62% bonus yield"),
                    DetailRow("Tier 5 · Obsidian", "Masterwork Field Craft · +125% power, +32% speed, +68–82% bonus yield"),
                ),
            ),
        ),
        tipOrLore = "Higher-tier tools also soften skill gates slightly and raise your odds of cracking open Frontier Geodes, Hollow-Log Stashes, and Blooming Surges.",
    )
}

fun buildBuffDetail(
    buff: TimedBuff,
    actions: List<DetailAction> = emptyList(),
): InspectableDetail {
    val pctLeft = if (buff.durationSec > 0.0) ((buff.remainingSec / buff.durationSec) * 100).roundToInt().coerceIn(0, 100) else 100
    val channelLabel = when (getBuffChannel(buff.kind)) {
        BuffChannel.MEAL -> "Meal Channel (stacks with Elixir & Rested)"
        BuffChannel.ELIXIR -> "Elixir Channel (stacks with Meal & Rested)"
        BuffChannel.RESTED -> "Rested Channel (stacks with Meal & Elixir)"
        BuffChannel.INDEPENDENT -> "Independent Buff Channel"
    }
    return InspectableDetail(
        title = buff.label,
        subtitle = "Active Buff · ${ceil(buff.remainingSec).toInt()}s remaining ($pctLeft%)",
        accentHex = buff.color,
        visual = InspectVisual.MonogramBadge("✦", buff.color),
        badges = listOf(DetailBadge("${ceil(buff.remainingSec).toInt()}s left", buff.color)),
        paragraphs = listOf(buff.summary.ifBlank { "Provides an active timed enhancement." }),
        sections = listOf(
            DetailSection(
                heading = "Duration & Stacking",
                rows = listOf(
                    DetailRow("Remaining Duration", "${ceil(buff.remainingSec).toInt()}s / ${buff.durationSec.roundToInt()}s", DetailTone.ACCENT),
                    DetailRow("Stacking Channel", channelLabel, DetailTone.POSITIVE),
                ),
            ),
        ),
        actions = actions,
    )
}

fun buildStatusMessageDetail(
    statusMessage: String,
    zoneName: String,
    weatherLabel: String,
    clock: String,
    season: Season,
    actions: List<DetailAction> = emptyList(),
): InspectableDetail = InspectableDetail(
    title = "Field Chronicle Note",
    subtitle = "$zoneName · $clock · ${season.label} ($weatherLabel)",
    accentHex = season.accentHex,
    visual = InspectVisual.MonogramBadge("i", "#E5B94C"),
    badges = listOf(
        DetailBadge(season.label, season.accentHex),
        DetailBadge(weatherLabel, "#67E8F9"),
    ),
    paragraphs = listOf(statusMessage),
    tipOrLore = "${season.label}: ${season.summary}.",
    actions = actions,
)

fun buildCompanionDetail(
    comp: TamedCompanion,
    spec: CreatureTamingSpec,
    actions: List<DetailAction> = emptyList(),
): InspectableDetail {
    val bonuses = getCompanionPlayerBonuses(comp)
    val rows = mutableListOf(
        DetailRow("Vitality", "${comp.hp.roundToInt()} / ${comp.maxHp.roundToInt()} HP", DetailTone.POSITIVE),
        DetailRow("Attack Damage", "${comp.damage.roundToInt()} (${comp.companionRole.label})", DetailTone.WARNING),
        DetailRow("Bond Rank", "${comp.bondRank} / 5 (${comp.bondXp.roundToInt()}% to next)", DetailTone.GOLD),
        DetailRow("Awakening Stage", if (comp.awakeningStage > 0) "★".repeat(comp.awakeningStage) + " (${comp.awakeningStage}/3)" else "Unawakened (0/3)", DetailTone.MAGIC),
        DetailRow("Current Stance", comp.stance.label, DetailTone.ACCENT),
        DetailRow("Player Aura", bonuses.summary, DetailTone.POSITIVE),
    )
    spec.signature?.let { sig ->
        rows += DetailRow("Signature (${sig.name})", "${sig.description} (CD ${sig.cooldownSec.roundToInt()}s)", DetailTone.GOLD)
    }
    return InspectableDetail(
        title = comp.name,
        subtitle = "Level ${comp.level} ${comp.rarityLabel.label} Companion · ${comp.companionRole.label}",
        accentHex = spec.signature?.accentHex ?: "#34D399",
        visual = InspectVisual.CreatureArt(comp.kind, comp.rarityLabel, spec.habitats, comp.awakeningStage, silhouette = false),
        badges = buildList {
            add(DetailBadge("Lv ${comp.level}", "#E5B94C"))
            add(DetailBadge(comp.rarityLabel.label, "#34D399"))
            if (comp.active) add(DetailBadge("Summoned", "#38BDF8"))
        },
        paragraphs = listOf(spec.loreHint),
        sections = listOf(DetailSection("Companion Dossier & Aura", rows = rows)),
        actions = actions,
    )
}

fun buildBestiaryDetail(
    spec: CreatureTamingSpec,
    seen: Boolean,
    tamed: TamedCompanion?,
    actions: List<DetailAction> = emptyList(),
): InspectableDetail {
    val habitatStr = spec.habitats.joinToString(", ") { BIOME_META[it]?.name ?: it.wire }
    if (!seen) {
        return InspectableDetail(
            title = "Uncharted ${spec.rarityLabel.label} Beast",
            subtitle = "${spec.companionRole.label} · Taming ${spec.minTaming.toInt()}+",
            accentHex = "#94A3B8",
            visual = InspectVisual.CreatureArt(spec.kind, spec.rarityLabel, spec.habitats, silhouette = true),
            badges = listOf(
                DetailBadge(spec.rarityLabel.label, "#94A3B8"),
                DetailBadge("Uncharted", "#CBD5E1"),
            ),
            paragraphs = listOf(
                "Sightings place this creature around ${habitatStr.ifBlank { "the frontier realms" }}. Encounter or attempt to tame it in the wild to unlock its complete Bestiary dossier and favored bait notes.",
            ),
            actions = actions,
        )
    }

    val rows = mutableListOf(
        DetailRow("Taming Requirement", "Taming Lv.${spec.minTaming.toInt()}+", DetailTone.ACCENT),
        DetailRow("Habitats", habitatStr.ifBlank { "Frontier Realms" }, DetailTone.POSITIVE),
    )
    spec.favoredBaitId?.let { baitId ->
        rows += DetailRow("Favored Bait (Synergy)", getItemDisplayName(baitId), DetailTone.GOLD)
    }
    spec.supplementalSkills.forEach { sr ->
        rows += DetailRow("Supplemental Skill", "${getSkillDisplayName(sr.skill)} ${sr.min.toInt()}+", DetailTone.NEUTRAL)
    }
    spec.requiredItem?.let { req ->
        rows += DetailRow("Binding Focus Item", "${req.quantity}x ${getItemDisplayName(req.templateId)}", DetailTone.MAGIC)
    }
    spec.weakenBelowRatio?.let { ratio ->
        rows += DetailRow("Weakening Condition", "Lower target below ${(ratio * 100).roundToInt()}% HP before binding", DetailTone.WARNING)
    }
    spec.signature?.let { sig ->
        rows += DetailRow("Signature Ability: ${sig.name}", sig.description, DetailTone.GOLD)
    }

    return InspectableDetail(
        title = spec.label,
        subtitle = "${spec.rarityLabel.label} ${spec.companionRole.label}",
        accentHex = spec.signature?.accentHex ?: "#34D399",
        visual = InspectVisual.CreatureArt(spec.kind, spec.rarityLabel, spec.habitats, tamed?.awakeningStage ?: 0, silhouette = false),
        badges = buildList {
            add(DetailBadge(spec.rarityLabel.label, "#34D399"))
            add(DetailBadge(spec.companionRole.label, "#67E8F9"))
            if (tamed != null) add(DetailBadge("Tamed", "#E5B94C"))
        },
        paragraphs = listOf(spec.loreHint),
        sections = listOf(DetailSection("Taming & Habitat Notes", rows = rows)),
        actions = actions,
    )
}

fun buildQuestDetail(
    quest: QuestProgress,
    destinationHint: String?,
    actions: List<DetailAction> = emptyList(),
): InspectableDetail {
    val activeObj = quest.objectives[quest.stage] ?: quest.summary
    val rows = mutableListOf(
        DetailRow("Patron / Giver", quest.giver, DetailTone.ACCENT),
        DetailRow(
            label = "Status",
            value = when {
                quest.stage >= 99 -> "Completed"
                quest.stage == 0 -> "Not Started"
                else -> quest.actLabels[quest.stage] ?: "Stage ${quest.stage}"
            },
            tone = if (quest.stage >= 99) DetailTone.POSITIVE else DetailTone.GOLD,
        ),
    )
    quest.region?.let { r ->
        rows += DetailRow("Realm", BIOME_META[r]?.name ?: r.wire, DetailTone.NEUTRAL)
    }
    quest.branch?.let { b ->
        rows += DetailRow("Branch / Alliance", b, DetailTone.MAGIC)
    }
    if (quest.stage in 1..98 && quest.subGoal > 1) {
        rows += DetailRow("Objective Progress", "${quest.subProgress} / ${quest.subGoal}", DetailTone.POSITIVE)
    }
    destinationHint?.takeIf { it.isNotBlank() }?.let { hint ->
        rows += DetailRow("Destination Lead", hint, DetailTone.ACCENT)
    }

    return InspectableDetail(
        title = quest.title,
        subtitle = quest.category.label,
        accentHex = if (quest.stage >= 99) "#34D399" else "#E5B94C",
        visual = InspectVisual.MonogramBadge(if (quest.category == QuestCategory.MAIN_STORY) "★" else "Q", "#E5B94C"),
        badges = listOf(
            DetailBadge(quest.category.label, "#E5B94C"),
            DetailBadge(if (quest.stage >= 99) "Complete" else "Active", if (quest.stage >= 99) "#34D399" else "#38BDF8"),
        ),
        paragraphs = listOf(activeObj, if (activeObj != quest.summary) quest.summary else ""),
        sections = listOf(DetailSection("Chronicle Details", rows = rows)),
        actions = actions,
    )
}

fun buildFishSpeciesDetail(
    sp: FishSpeciesMeta,
    rec: FishCatchRecord,
): InspectableDetail = InspectableDetail(
    title = sp.name,
    subtitle = "Tier ${sp.tier} · ${sp.family.label}",
    accentHex = sp.family.colorHex,
    visual = InspectVisual.FishArt(sp),
    badges = listOf(
        DetailBadge("Tier ${sp.tier}", sp.family.colorHex),
        DetailBadge("Caught ${rec.count}", "#34D399"),
        DetailBadge("Best ${rec.heaviestLb} lb", "#E5B94C"),
    ),
    paragraphs = listOf(sp.loreNote.ifBlank { "A documented catch recorded in your Angler's Compendium." }),
    sections = listOf(
        DetailSection(
            heading = "Angler Field Notes",
            rows = listOf(
                DetailRow("Waters & Realms", sp.regions, DetailTone.ACCENT),
                DetailRow("Active Hours", sp.activeWindowLabel, DetailTone.GOLD),
                DetailRow("Recommended Lure", sp.recommendedLure, DetailTone.POSITIVE),
                DetailRow("Typical Weight Span", "${sp.minWeightLb} – ${sp.maxWeightLb} lb (Record: ${rec.heaviestLb} lb)", DetailTone.NEUTRAL),
                DetailRow("Min Fishing Skill", "Lv.${sp.minFishingLevel}", DetailTone.NEUTRAL),
            ),
        ),
    ),
)

fun buildTreasureClueDetail(
    clue: TreasureMapClue,
    zoneName: String,
    actions: List<DetailAction> = emptyList(),
): InspectableDetail {
    val kindColor = when (clue.kind) {
        TreasureClueKind.STANDARD -> "#E5B94C"
        TreasureClueKind.RIDDLE -> "#67E8F9"
        TreasureClueKind.CHAIN -> "#A855F7"
        TreasureClueKind.DUNGEON -> "#FB923C"
    }
    val locText = when {
        clue.coordsRevealed && clue.interiorId != null -> "$zoneName Dungeon (${clue.x}, ${clue.y})"
        clue.coordsRevealed -> "$zoneName (${clue.x}, ${clue.y})"
        else -> "$zoneName — Approach nearby landmark or pulse Survey Spyglass to triangulate coordinates."
    }
    return InspectableDetail(
        title = clue.title,
        subtitle = "${clue.kind.label} · Tier ${clue.tier}",
        accentHex = kindColor,
        visual = InspectVisual.MonogramBadge("X", kindColor),
        badges = buildList {
            add(DetailBadge("Tier ${clue.tier}", kindColor))
            if (clue.kind == TreasureClueKind.CHAIN) add(DetailBadge("Step ${clue.chainStep}/${clue.chainTotal}", "#A855F7"))
            if (clue.guardianAmbush) add(DetailBadge("Guarded Cache", "#EF4444"))
        },
        paragraphs = listOfNotNull(
            clue.riddleText?.takeIf { it.isNotBlank() }?.let { "\"$it\"" },
            "Follow this lead in $zoneName to unearth buried coin, gems, or rare expedition gear.",
        ),
        sections = listOf(
            DetailSection(
                heading = "Survey Telemetry",
                rows = listOf(
                    DetailRow("Target Region", zoneName, DetailTone.ACCENT),
                    DetailRow("Coordinates", locText, if (clue.coordsRevealed) DetailTone.POSITIVE else DetailTone.WARNING),
                    DetailRow("Danger", if (clue.guardianAmbush) "Guarded by treasure guardians upon excavation" else "Unwarded cache", if (clue.guardianAmbush) DetailTone.DANGER else DetailTone.NEUTRAL),
                ),
            ),
        ),
        actions = actions,
    )
}

fun buildRealmMilestoneDetail(
    zoneName: String,
    def: RealmMilestoneRewardDef,
    currentPct: Int,
    claimed: Boolean,
    actions: List<DetailAction> = emptyList(),
): InspectableDetail {
    val rewards = buildList {
        add(DetailRow("Gold & Fame", "+${def.gold}g · +${def.fame} Fame · +${def.cartographyXp.roundToInt()} Cartography XP", DetailTone.GOLD))
        if (def.itemRewards.isNotEmpty()) {
            add(DetailRow("Item Rewards", def.itemRewards.joinToString(", ") { "${it.second}x ${getItemDisplayName(it.first)}" }, DetailTone.POSITIVE))
        }
        add(DetailRow("Realm Perk", def.perkSummary, DetailTone.ACCENT))
        add(DetailRow("Progress", "$currentPct% / ${def.tierPct}%${if (claimed) " (Claimed)" else ""}", if (claimed || currentPct >= def.tierPct) DetailTone.POSITIVE else DetailTone.NEUTRAL))
    }
    return InspectableDetail(
        title = "${def.tierPct}% · ${def.title}",
        subtitle = "$zoneName Survey Milestone",
        accentHex = if (claimed) "#34D399" else "#E5B94C",
        visual = def.itemRewards.firstOrNull()?.first?.let { tid ->
            InspectVisual.ItemSprite(createItemFromTemplate(tid, 1).visuals, tid)
        },
        badges = listOf(
            DetailBadge("${def.tierPct}% Milestone", "#E5B94C"),
            DetailBadge(if (claimed) "Claimed" else if (currentPct >= def.tierPct) "Ready to Claim" else "In Progress", if (claimed) "#34D399" else "#38BDF8"),
        ),
        paragraphs = listOf(def.perkSummary),
        sections = listOf(DetailSection("Milestone Rewards", rows = rewards)),
        actions = actions,
    )
}

fun buildGenericInfoDetail(
    title: String,
    subtitle: String? = null,
    accentHex: String? = null,
    monogram: String? = null,
    badges: List<DetailBadge> = emptyList(),
    paragraphs: List<String> = emptyList(),
    sections: List<DetailSection> = emptyList(),
    tipOrLore: String? = null,
    actions: List<DetailAction> = emptyList(),
): InspectableDetail = InspectableDetail(
    title = title,
    subtitle = subtitle,
    accentHex = accentHex,
    visual = monogram?.let { InspectVisual.MonogramBadge(it, accentHex) },
    badges = badges,
    paragraphs = paragraphs,
    sections = sections,
    tipOrLore = tipOrLore,
    actions = actions,
)
