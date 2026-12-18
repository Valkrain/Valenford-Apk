package com.example.ui.modals

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameUiSnapshot
import com.example.game.GameViewModel
import com.example.game.data.*
import com.example.game.engine.SOCKETABLE_GEMS
import com.example.game.engine.getRepairOrSalvageRequiredStations
import com.example.game.model.*
import com.example.ui.canvas.ItemSpriteCanvas
import com.example.ui.canvas.MagicItemSpriteCanvas
import com.example.ui.canvas.PaperdollCanvas
import com.example.ui.canvas.hasCustomFishingSprite
import com.example.ui.canvas.hasCustomMagicSprite
import com.example.ui.inspector.*
import com.example.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun GearPaperdollTab(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    val player = viewModel.session.player
    val slots = EquipSlot.entries

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Paperdoll + Secondary Loadout Swap
        RpgPanelCard(modifier = Modifier.fillMaxWidth(), accentBorder = true) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(136.dp)
                        .clip(RoundedCornerShape(t.radiusMd))
                        .background(t.bgCanvas)
                        .border(1.dp, t.borderDefault, RoundedCornerShape(t.radiusMd)),
                ) {
                    PaperdollCanvas(
                        appearance = player.appearance,
                        equipment = player.equipment,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(t.formatTitle("Equipped Arsenal"), style = MaterialTheme.typography.titleSmall, color = t.textTitle)
                    Text("Secondary Loadout (Quick Swap)", style = MaterialTheme.typography.labelMedium, color = t.textMuted)
                    Text(
                        "Alt Weapon: ${player.altWeapon?.name ?: "None"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (player.altWeapon != null) t.accentText else t.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = if (player.altWeapon != null) {
                            Modifier.clickable {
                                player.altWeapon?.let { alt ->
                                    inspector.show(
                                        buildItemDetail(
                                            item = alt,
                                            player = player,
                                            subtitleOverride = "Secondary Loadout · Mainhand",
                                            actions = listOf(
                                                DetailAction("Swap to Active", isPrimary = true) { viewModel.swapLoadout() },
                                                DetailAction("Remove Alt") { viewModel.unequipSlot(EquipSlot.WEAPON, fromSecondary = true) },
                                            ),
                                        ),
                                    )
                                }
                            }
                        } else Modifier,
                    )
                    Text(
                        "Alt Offhand: ${player.altOffhand?.name ?: "None"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (player.altOffhand != null) t.accentText else t.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = if (player.altOffhand != null) {
                            Modifier.clickable {
                                player.altOffhand?.let { alt ->
                                    inspector.show(
                                        buildItemDetail(
                                            item = alt,
                                            player = player,
                                            subtitleOverride = "Secondary Loadout · Offhand",
                                            actions = listOf(
                                                DetailAction("Swap to Active", isPrimary = true) { viewModel.swapLoadout() },
                                                DetailAction("Remove Alt") { viewModel.unequipSlot(EquipSlot.OFFHAND, fromSecondary = true) },
                                            ),
                                        ),
                                    )
                                }
                            }
                        } else Modifier,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        RpgPrimaryButton(
                            text = "Swap Loadout",
                            compact = true,
                            onClick = { viewModel.swapLoadout() },
                            leadingIcon = { Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(15.dp)) },
                            modifier = Modifier.testTag("gear_swap_loadout"),
                        )
                        if (player.altWeapon != null) {
                            RpgOutlineButton(
                                text = "Clear Alt Wep",
                                compact = true,
                                onClick = { viewModel.unequipSlot(EquipSlot.WEAPON, fromSecondary = true) },
                            )
                        }
                    }
                }
            }
        }

        // Climate Insulation & Reusable Expedition Kit Summary
        val ins = uiState.gearInsulation
        RpgPanelCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("gear_climate_insulation_card")
                .clickable {
                    inspector.show(
                        buildGenericInfoDetail(
                            title = "Climate Insulation & Expedition Kit",
                            subtitle = "Environmental Survival Protection",
                            accentHex = "#38BDF8",
                            monogram = "❄",
                            badges = listOf(
                                DetailBadge("Cold ${ins.coldPct}%", "#93C5FD"),
                                DetailBadge("Heat ${ins.heatPct}%", "#FB923C"),
                                DetailBadge("Rain ${ins.rainPct}%", "#38BDF8"),
                            ),
                            paragraphs = listOf(
                                "Woven cloaks, linings, and climate-rated armor mitigate Chill, Heatstroke, and Soaked penalties across harsh realms.",
                            ),
                            sections = listOf(
                                DetailSection(
                                    heading = "Insulation & Exposure",
                                    rows = listOf(
                                        DetailRow("Cold Resistance", "${ins.coldPct}% (Current Chill: ${uiState.exposureCold.roundToInt()}%)", DetailTone.ACCENT),
                                        DetailRow("Heat Resistance", "${ins.heatPct}% (Current Heat: ${uiState.exposureHeat.roundToInt()}%)", DetailTone.WARNING),
                                        DetailRow("Rain Proofing", "${ins.rainPct}% (Current Wet: ${uiState.exposureWet.roundToInt()}%)", DetailTone.ACCENT),
                                        DetailRow("Wool Bedroll", if (ins.hasBedroll) "Packed — Improves camp rest recovery" else "Not owned (Field Craft)", if (ins.hasBedroll) DetailTone.POSITIVE else DetailTone.NEUTRAL),
                                        DetailRow("Canvas Tent", if (ins.hasTent) "Packed — Shields camp from rain & snow" else "Not owned (Field Craft)", if (ins.hasTent) DetailTone.POSITIVE else DetailTone.NEUTRAL),
                                        DetailRow("Brazier Kit", if (ins.hasBrazierKit) "Packed — Portable warmth against blizzards" else "Not owned (Field Craft)", if (ins.hasBrazierKit) DetailTone.POSITIVE else DetailTone.NEUTRAL),
                                    ),
                                ),
                            ),
                            tipOrLore = "Tailor leather linings at the Masterwork Forge to boost Cold, Heat, and Rain insulation on chest, cloak, and boot slots.",
                        ),
                    )
                },
            contentPadding = PaddingValues(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = t.formatTitle("Climate Insulation & Camp Kit"),
                        style = MaterialTheme.typography.titleSmall,
                        color = t.textTitle,
                    )
                    val expTag = when {
                        uiState.exposureCold >= 35.0 -> "Chilled ${uiState.exposureCold.roundToInt()}%"
                        uiState.exposureHeat >= 35.0 -> "Hot ${uiState.exposureHeat.roundToInt()}%"
                        uiState.exposureWet >= 35.0 -> "Wet ${uiState.exposureWet.roundToInt()}%"
                        else -> "Balanced"
                    }
                    val expCol = when {
                        uiState.exposureCold >= 35.0 -> Color(0xFF93C5FD)
                        uiState.exposureHeat >= 35.0 -> Color(0xFFFB923C)
                        uiState.exposureWet >= 35.0 -> Color(0xFF38BDF8)
                        else -> RpgColors.EmeraldLight
                    }
                    RpgChipBadge(expTag, expCol)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    InsulationStatMeter(
                        label = "Cold",
                        pct = ins.coldPct,
                        color = Color(0xFF93C5FD),
                        icon = Icons.Default.AcUnit,
                        modifier = Modifier.weight(1f),
                    )
                    InsulationStatMeter(
                        label = "Heat",
                        pct = ins.heatPct,
                        color = Color(0xFFFB923C),
                        icon = Icons.Default.Whatshot,
                        modifier = Modifier.weight(1f),
                    )
                    InsulationStatMeter(
                        label = "Rain",
                        pct = ins.rainPct,
                        color = Color(0xFF38BDF8),
                        icon = Icons.Default.WaterDrop,
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ExpeditionKitChip("Bedroll", ins.hasBedroll)
                    ExpeditionKitChip("Canvas Tent", ins.hasTent)
                    ExpeditionKitChip("Brazier Kit", ins.hasBrazierKit)
                }
            }
        }

        if (uiState.activeSetBonuses.isNotEmpty()) {
            RpgPanelCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("gear_active_set_bonuses_card"),
                accentBorder = uiState.activeSetBonuses.any { it.twoPieceActive },
                contentPadding = PaddingValues(10.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "LEGENDARY BOSS SETS",
                            style = MaterialTheme.typography.titleSmall,
                            color = RpgColors.Gold,
                        )
                        RpgChipBadge(
                            "${uiState.activeSetBonuses.count { it.twoPieceActive }} Active",
                            if (uiState.activeSetBonuses.any { it.fourPieceActive }) RpgColors.Gold else RpgColors.EmeraldLight,
                        )
                    }
                    uiState.activeSetBonuses.forEach { bonus ->
                        val setCol = parseComposeColor(bonus.accentHex, RpgColors.Gold)
                        val matchedSet = BOSS_LEGENDARY_SETS.find { it.name == bonus.setName }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(t.radiusSm))
                                .background(t.bgCanvas.copy(alpha = 0.72f))
                                .border(
                                    width = 1.dp,
                                    color = if (bonus.twoPieceActive) setCol.copy(alpha = 0.65f) else t.borderSubtle,
                                    shape = RoundedCornerShape(t.radiusSm),
                                )
                                .clickable {
                                    inspector.show(
                                        buildGenericInfoDetail(
                                            title = bonus.setName,
                                            subtitle = "Legendary Boss Set · ${bonus.realmLabel}",
                                            accentHex = bonus.accentHex,
                                            monogram = "★",
                                            badges = listOf(
                                                DetailBadge("${bonus.equippedCount}/${bonus.totalPieces} Equipped", bonus.accentHex),
                                            ),
                                            paragraphs = listOfNotNull(
                                                matchedSet?.trophySource?.let { "Trophy Source: $it" },
                                                "Equip 2 pieces for the Lesser Set Resonance and all 4 pieces to awaken the full Legendary Set Bonus.",
                                            ),
                                            sections = listOfNotNull(
                                                DetailSection(
                                                    heading = "Set Bonus Thresholds",
                                                    rows = listOf(
                                                        DetailRow("2-Piece Bonus", bonus.twoPieceSummary, if (bonus.twoPieceActive) DetailTone.POSITIVE else DetailTone.NEUTRAL),
                                                        DetailRow("4-Piece Bonus", bonus.fourPieceSummary, if (bonus.fourPieceActive) DetailTone.GOLD else DetailTone.NEUTRAL),
                                                    ),
                                                ),
                                                matchedSet?.let { sDef ->
                                                    DetailSection(
                                                        heading = "Set Pieces",
                                                        rows = sDef.pieces.map { p ->
                                                            val eq = player.equipment[p.slot]?.setId == sDef.setId && player.equipment[p.slot]?.name == p.name
                                                            DetailRow(p.slot.wire.uppercase(), "${p.name}${if (eq) " (Equipped)" else ""}", if (eq) DetailTone.POSITIVE else DetailTone.NEUTRAL)
                                                        },
                                                    )
                                                },
                                            ),
                                        ),
                                    )
                                }
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${bonus.setName} (${bonus.realmLabel})",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = setCol,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                RpgChipBadge(
                                    "${bonus.equippedCount}/${bonus.totalPieces}",
                                    if (bonus.fourPieceActive) RpgColors.Gold else if (bonus.twoPieceActive) setCol else t.textMuted,
                                )
                            }
                            Text(
                                text = "2pc: ${bonus.twoPieceSummary}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (bonus.twoPieceActive) RpgColors.EmeraldLight else t.textDim,
                            )
                            Text(
                                text = "4pc: ${bonus.fourPieceSummary}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (bonus.fourPieceActive) RpgColors.Gold else t.textDim,
                            )
                        }
                    }
                }
            }
        }

        // All 10 Equipment Slots
        val canStationRepair = uiState.stationContext.matchesAny(getRepairOrSalvageRequiredStations())
        slots.forEach { slot ->
            val item = player.equipment[slot]
            val worn = isItemWorn(item)
            RpgPanelCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (item != null) {
                            inspector.show(
                                buildItemDetail(
                                    item = item,
                                    player = player,
                                    subtitleOverride = "Equipped · ${slot.wire.uppercase()}",
                                    actions = buildList {
                                        if (item.maxDurability != null && (item.durability ?: item.maxDurability!!) < item.maxDurability!!) {
                                            add(
                                                DetailAction(
                                                    label = if (canStationRepair) "Repair" else "Repair (Needs Anvil/Bench)",
                                                    isPrimary = true,
                                                    enabled = canStationRepair,
                                                ) { viewModel.repairItem(item) },
                                            )
                                        }
                                        add(
                                            DetailAction("Remove to Pack", accentColorHex = "#FB923C") {
                                                viewModel.unequipSlot(slot, fromSecondary = false)
                                            },
                                        )
                                    },
                                ),
                            )
                        } else {
                            inspector.show(
                                buildGenericInfoDetail(
                                    title = "${slot.wire.replaceFirstChar { it.uppercase() }} Slot",
                                    subtitle = "Empty Equipment Slot",
                                    accentHex = "#94A3B8",
                                    monogram = slot.wire.take(2).uppercase(),
                                    paragraphs = listOf("No gear is currently worn in this slot. Forge new equipment or equip an item from your Pack."),
                                ),
                            )
                        }
                    },
                accentBorder = worn,
                contentPadding = PaddingValues(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(t.radiusSm))
                            .background(t.bgCanvas)
                            .border(1.dp, if (item != null) qualityColor(item.quality, item.isSuperior).copy(alpha = 0.6f) else t.borderSubtle, RoundedCornerShape(t.radiusSm)),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (item?.visuals != null) {
                            ItemSpriteCanvas(visuals = item.visuals, modifier = Modifier.fillMaxSize())
                        } else {
                            Text(slot.wire.take(3).uppercase(), fontFamily = JetBrainsMonoFamily, fontSize = 10.sp, color = t.textDim)
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(slot.wire.uppercase(), style = MaterialTheme.typography.labelSmall, color = t.textDim)
                            if (item != null) {
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = qualityColor(item.quality, item.isSuperior),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            } else {
                                Text("Empty Slot", style = MaterialTheme.typography.bodySmall, color = t.textDim)
                            }
                        }
                        if (item != null) {
                            val stats = buildItemStatsLine(item)
                            if (stats.isNotEmpty()) {
                                Text(stats, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                            }
                            if (item.maxDurability != null) {
                                val dur = item.durability ?: item.maxDurability!!
                                val durColor = if (worn) RpgColors.HpBright else if (dur < item.maxDurability!! * 0.35) RpgColors.Orange else t.textMuted
                                Text(
                                    "Durability: $dur/${item.maxDurability}${if (worn) " (WORN -30%)" else ""}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = durColor,
                                )
                            }
                            item.enchantment?.let { ench ->
                                Text("Enchant: ${ench.label}", style = MaterialTheme.typography.bodySmall, color = RpgColors.Violet)
                                if (!ench.procSummary.isNullOrBlank()) {
                                    Text("Rune Proc: ${ench.procSummary}", style = MaterialTheme.typography.labelSmall, color = RpgColors.Cyan)
                                }
                            }
                            ItemAugmentMetadataLines(item)
                            item.setId?.let { sId ->
                                val setDef = BOSS_LEGENDARY_SETS.find { it.setId == sId }
                                if (setDef != null) {
                                    Text(
                                        text = "Set: ${setDef.name}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = parseComposeColor(setDef.accentHex, RpgColors.Gold),
                                    )
                                }
                            }
                        }
                    }

                    if (item != null) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (item.maxDurability != null && (item.durability ?: item.maxDurability!!) < item.maxDurability!!) {
                                RpgOutlineButton(
                                    text = if (canStationRepair) "Repair" else "Needs Anvil",
                                    enabled = canStationRepair,
                                    compact = true,
                                    onClick = { viewModel.repairItem(item) },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                )
                            }
                            RpgOutlineButton(
                                text = "Remove",
                                compact = true,
                                onClick = { viewModel.unequipSlot(slot, fromSecondary = false) },
                                modifier = Modifier.testTag("unequip_${slot.wire}"),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InventoryPackTab(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    val player = viewModel.session.player
    var filter by remember { mutableStateOf("all") }

    val filters = listOf(
        "all" to "All (${player.inventory.size})",
        "equipment" to "Gear",
        "consumable" to "Consumables",
        "resource" to "Materials",
        "quest" to "Quest",
    )

    val shown = player.inventory.filter { item ->
        when (filter) {
            "equipment" -> item.category == ItemCategory.EQUIPMENT
            "consumable" -> item.category == ItemCategory.CONSUMABLE
            "resource" -> item.category == ItemCategory.RESOURCE
            "quest" -> item.category == ItemCategory.QUEST
            else -> true
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Carry Weight Bar + Filters
        RpgPanelCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Pack Weight: ${uiState.carryWeightLb} / ${uiState.maxCarryWeightLb} lb",
                    style = MaterialTheme.typography.labelMedium,
                    color = parseComposeColor(uiState.encumbrance.colorHex),
                )
                RpgChipBadge("${uiState.encumbrance.label} (${uiState.encumbrance.pct}%)", color = parseComposeColor(uiState.encumbrance.colorHex))
            }
            Spacer(Modifier.height(5.dp))
            RpgProgressBar(
                progress = uiState.encumbrance.ratio.toFloat().coerceAtMost(1f),
                color = parseComposeColor(uiState.encumbrance.colorHex),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            filters.forEach { (key, label) ->
                RpgTabPill(label = label, selected = filter == key, onClick = { filter = key })
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (shown.isEmpty()) {
                RpgPanelCard(modifier = Modifier.fillMaxWidth()) {
                    Text("No items in this pack category.", style = MaterialTheme.typography.bodyMedium, color = t.textMuted)
                }
            } else {
                shown.forEach { item ->
                    val equippedInSlot = item.slot?.let { player.equipment[it] }
                    val deltas = getItemComparisonDeltas(item, equippedInSlot)
                    val unitWeight = getItemUnitWeight(item)
                    val totalWeight = ((unitWeight * item.quantity) * 10.0).roundToInt() / 10.0

                    RpgPanelCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                inspector.show(
                                    buildItemDetail(
                                        item = item,
                                        player = player,
                                        actions = buildList {
                                            when {
                                                item.isUnidentified -> add(
                                                    DetailAction("Identify Relic", isPrimary = true, accentColorHex = "#A855F7") {
                                                        viewModel.identifyRelic(item)
                                                    },
                                                )
                                                item.category == ItemCategory.EQUIPMENT -> {
                                                    add(
                                                        DetailAction("Equip", isPrimary = true) {
                                                            viewModel.equipItem(item, asSecondary = false)
                                                        },
                                                    )
                                                    if (item.slot == EquipSlot.WEAPON || item.slot == EquipSlot.OFFHAND) {
                                                        add(
                                                            DetailAction("Equip Alt") {
                                                                viewModel.equipItem(item, asSecondary = true)
                                                            },
                                                        )
                                                    }
                                                }
                                                item.category == ItemCategory.CONSUMABLE -> {
                                                    val isScroll = isSpellScrollTemplate(item.templateId)
                                                    val isHomesteadDeed = item.templateId == HOMESTEAD_DEED_TEMPLATE_ID
                                                    add(
                                                        DetailAction(
                                                            label = when {
                                                                isHomesteadDeed -> "Survey & Place Plot"
                                                                isScroll -> "Read Scroll"
                                                                else -> "Use Item"
                                                            },
                                                            isPrimary = true,
                                                            accentColorHex = when {
                                                                isHomesteadDeed -> "#E5B94C"
                                                                isScroll -> "#A855F7"
                                                                else -> "#10B981"
                                                            },
                                                        ) { viewModel.usePackItem(item) },
                                                    )
                                                }
                                            }
                                            add(
                                                DetailAction(
                                                    label = if (item.locked) "Unlock" else "Lock",
                                                    accentColorHex = "#E5B94C",
                                                ) { viewModel.toggleLockItem(item) },
                                            )
                                            if (!item.locked && item.category != ItemCategory.QUEST) {
                                                add(
                                                    DetailAction("Drop", accentColorHex = "#EF4444") {
                                                        viewModel.dropItem(item)
                                                    },
                                                )
                                            }
                                        },
                                    ),
                                )
                            },
                        accentBorder = item.isUnidentified || item.locked,
                        contentPadding = PaddingValues(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(t.radiusSm))
                                    .background(t.bgCanvas)
                                    .border(1.dp, qualityColor(item.quality, item.isSuperior).copy(alpha = 0.55f), RoundedCornerShape(t.radiusSm)),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (item.visuals != null || hasCustomFishingSprite(item.templateId) || hasCustomMagicSprite(item.templateId)) {
                                    MagicItemSpriteCanvas(
                                        visuals = item.visuals,
                                        templateId = item.templateId,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                } else {
                                    Text(
                                        text = if (item.stackable) "x${item.quantity}" else item.category.wire.take(3).uppercase(),
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = t.accentText,
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = if (item.quantity > 1) "${item.name} x${item.quantity}" else item.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (item.isUnidentified) RpgColors.Violet else qualityColor(item.quality, item.isSuperior),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    if (item.isStolen) {
                                        RpgChipBadge("STOLEN", RpgColors.HpBright, fontSize = 9.5.sp)
                                    }
                                    Text("${totalWeight} lb", style = MaterialTheme.typography.labelSmall, color = t.textDim)
                                }

                                val stats = buildItemStatsLine(item)
                                if (stats.isNotEmpty()) {
                                    Text(stats, style = MaterialTheme.typography.bodySmall, color = t.textPrimary)
                                }
                                if (item.category == ItemCategory.EQUIPMENT) {
                                    ItemAugmentMetadataLines(item)
                                }

                                if (deltas != null && deltas.hasEquipped) {
                                    val parts = mutableListOf<String>()
                                    if (deltas.dmgDelta != 0) parts += "DMG ${if (deltas.dmgDelta > 0) "+" else ""}${deltas.dmgDelta}"
                                    if (deltas.armorDelta != 0) parts += "ARM ${if (deltas.armorDelta > 0) "+" else ""}${deltas.armorDelta}"
                                    if (deltas.magicDelta != 0) parts += "MAG ${if (deltas.magicDelta > 0) "+" else ""}${deltas.magicDelta}"
                                    if (parts.isNotEmpty()) {
                                        val positive = (deltas.dmgDelta + deltas.armorDelta + deltas.magicDelta) >= 0
                                        Text(
                                            "vs Equipped: ${parts.joinToString(" · ")}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (positive) RpgColors.EmeraldLight else RpgColors.Orange,
                                        )
                                    }
                                }

                                Text(item.description, style = MaterialTheme.typography.bodySmall, color = t.textMuted, maxLines = 2, overflow = TextOverflow.Ellipsis)

                                Spacer(Modifier.height(4.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    when {
                                        item.isUnidentified -> {
                                            RpgPrimaryButton(
                                                text = "Identify",
                                                compact = true,
                                                accentColor = RpgColors.Violet,
                                                onClick = { viewModel.identifyRelic(item) },
                                            )
                                        }
                                        item.category == ItemCategory.EQUIPMENT -> {
                                            RpgPrimaryButton(
                                                text = "Equip",
                                                compact = true,
                                                onClick = { viewModel.equipItem(item, asSecondary = false) },
                                            )
                                            if (item.slot == EquipSlot.WEAPON || item.slot == EquipSlot.OFFHAND) {
                                                RpgOutlineButton(
                                                    text = "Alt",
                                                    compact = true,
                                                    onClick = { viewModel.equipItem(item, asSecondary = true) },
                                                )
                                            }
                                        }
                                        item.category == ItemCategory.CONSUMABLE -> {
                                            val isScroll = isSpellScrollTemplate(item.templateId)
                                            val isHomesteadDeed = item.templateId == HOMESTEAD_DEED_TEMPLATE_ID
                                            val isSmoke = item.templateId == SMOKE_PELLET_TEMPLATE_ID
                                            val isWrit = item.templateId == FORGED_WRIT_TEMPLATE_ID
                                            RpgPrimaryButton(
                                                text = when {
                                                    isHomesteadDeed -> "Place Plot"
                                                    isSmoke -> "Smoke Vanish"
                                                    isWrit -> "Use Writ"
                                                    isScroll -> "Read Scroll"
                                                    else -> "Use"
                                                },
                                                compact = true,
                                                accentColor = when {
                                                    isHomesteadDeed -> RpgColors.Gold
                                                    isSmoke || isWrit -> Color(0xFF6366F1)
                                                    isScroll -> RpgColors.Violet
                                                    else -> RpgColors.Emerald
                                                },
                                                onClick = { viewModel.usePackItem(item) },
                                            )
                                        }
                                        else -> Unit
                                    }

                                    IconButton(
                                        onClick = { viewModel.toggleLockItem(item) },
                                        modifier = Modifier.size(40.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (item.locked) Icons.Default.Lock else Icons.Default.LockOpen,
                                            contentDescription = if (item.locked) "Unlock Item" else "Lock Item",
                                            tint = if (item.locked) RpgColors.Gold else t.textDim,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }

                                    if (!item.locked && item.category != ItemCategory.QUEST) {
                                        RpgOutlineButton(
                                            text = "Drop",
                                            compact = true,
                                            textColor = RpgColors.HpBright,
                                            onClick = { viewModel.dropItem(item) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

fun buildItemStatsLine(item: GameItem): String {
    val parts = mutableListOf<String>()
    val range = getItemDamageRange(item)
    if (range.second > 0) parts += "DMG ${range.first}-${range.second}"
    if ((item.armor ?: 0) > 0) parts += "ARM +${item.armor}"
    if ((item.magicBonus ?: 0) > 0) parts += "MAG +${item.magicBonus}"
    if ((item.critBonus ?: 0.0) > 0.0) parts += "CRIT +${(item.critBonus!! * 100).roundToInt()}%"
    if (item.healHp != null) parts += "+${item.healHp} HP"
    if (item.healMp != null) parts += "+${item.healMp} MP"
    if (item.restoreFood != null) parts += "+${item.restoreFood} Food"
    if (item.restoreWater != null) parts += "+${item.restoreWater} Water"
    if (item.buffLabel != null) parts += "Buff: ${item.buffLabel}"
    return parts.joinToString(" · ")
}

@Composable
private fun ItemAugmentMetadataLines(item: GameItem) {
    val focusEnum = ModularCraftFocus.fromWire(item.craftFocus)
    val badges = buildList<Pair<String, Color>> {
        if (focusEnum != ModularCraftFocus.BALANCED) {
            add(focusEnum.label to RpgColors.Cyan)
        }
        item.quenchedElement?.let { el ->
            add("Quenched: $el" to RpgColors.Orange)
        }
        item.liningLabel?.let { lin ->
            add("Lining: $lin" to RpgColors.Violet)
        }
    }
    if (badges.isNotEmpty()) {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            badges.forEach { (label, col) ->
                RpgChipBadge(label, col, fontSize = 10.sp)
            }
        }
    }
    if (item.sockets > 0) {
        val pips = (0 until item.sockets).joinToString(" ") { idx ->
            val gId = item.embeddedGems.getOrNull(idx)
            if (gId != null) "[${SOCKETABLE_GEMS[gId]?.shortTag ?: "Gem"}]" else "[Empty]"
        }
        Text(
            text = "Sockets: $pips",
            style = MaterialTheme.typography.labelSmall,
            color = RpgColors.Gold,
        )
    }
}

@Composable
private fun InsulationStatMeter(
    label: String,
    pct: Int,
    color: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    val t = LocalUiTokens.current
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = "$label Insulation",
                    tint = color,
                    modifier = Modifier.size(12.dp),
                )
                Text(label, fontFamily = JakartaFamily, fontSize = 11.sp, color = t.textSecondary)
            }
            Text(
                text = "$pct%",
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = color,
            )
        }
        LinearProgressIndicator(
            progress = { (pct / 90f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = color,
            trackColor = t.bgCanvas,
        )
    }
}

@Composable
private fun ExpeditionKitChip(
    label: String,
    owned: Boolean,
) {
    val t = LocalUiTokens.current
    val fg = if (owned) RpgColors.EmeraldLight else t.textDim
    val border = if (owned) RpgColors.EmeraldLight.copy(alpha = 0.55f) else t.borderSubtle
    val bg = if (owned) RpgColors.EmeraldLight.copy(alpha = 0.12f) else t.bgCanvas.copy(alpha = 0.65f)
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (owned) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "$label Owned",
                tint = fg,
                modifier = Modifier.size(12.dp),
            )
        }
        Text(
            text = if (owned) label else "$label (Craft)",
            color = fg,
            fontFamily = JakartaFamily,
            fontWeight = if (owned) FontWeight.SemiBold else FontWeight.Normal,
            fontSize = 10.5.sp,
            maxLines = 1,
        )
    }
}
