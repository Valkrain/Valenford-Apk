package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.model.DifficultyMode
import com.example.game.model.SaveSlotSummary
import com.example.game.world.BIOME_META
import com.example.ui.canvas.PaperdollCanvas
import com.example.ui.inspector.*
import com.example.ui.theme.*

@Composable
fun SaveSlotChronicleList(
    slots: List<SaveSlotSummary>,
    activeSlot: Int,
    onContinueSlot: (Int) -> Unit,
    onNewInSlot: (Int) -> Unit,
    onRequestDeleteSlot: (Int) -> Unit,
) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    val normalizedSlots = if (slots.size == 3) {
        slots
    } else {
        (1..3).map { idx -> slots.firstOrNull { it.slotIndex == idx } ?: SaveSlotSummary(slotIndex = idx) }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        normalizedSlots.forEach { slot ->
            val isActive = slot.slotIndex == activeSlot
            RpgPanelCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_slot_card_${slot.slotIndex}"),
                accentBorder = slot.occupied && isActive,
                contentPadding = PaddingValues(12.dp),
            ) {
                if (slot.occupied) {
                    val diffColor = parseComposeColor(slot.difficulty.accentHex, t.accentText)
                    val realmLabel = BIOME_META[slot.biome]?.name ?: slot.biome.wire
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(t.radiusMd))
                                .background(t.bgCanvas)
                                .border(1.dp, t.borderDefault, RoundedCornerShape(t.radiusMd)),
                            contentAlignment = Alignment.Center,
                        ) {
                            slot.appearance?.let { app ->
                                PaperdollCanvas(
                                    appearance = app,
                                    equipment = slot.equipmentPreview,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = "Slot ${slot.slotIndex} · ${slot.characterName}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = t.textTitle,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                RpgChipBadge(
                                    text = slot.difficulty.label,
                                    color = diffColor,
                                    fontSize = 9.5.sp,
                                )
                            }
                            Text(
                                text = "${slot.origin.wire} · $realmLabel · Day ${slot.dayCount} (${slot.season.label})",
                                style = MaterialTheme.typography.bodySmall,
                                color = t.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RpgChipBadge("${slot.gold}g", RpgColors.Gold, fontSize = 10.sp)
                                if (slot.topSkillLabel.isNotBlank()) {
                                    Text(
                                        text = slot.topSkillLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = t.accentText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                if (slot.isDead) {
                                    RpgChipBadge("Spirit", RpgColors.Cyan, fontSize = 9.5.sp)
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (isActive) {
                            RpgPrimaryButton(
                                text = "Continue Slot ${slot.slotIndex}",
                                onClick = { onContinueSlot(slot.slotIndex) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("slot_${slot.slotIndex}_continue_button"),
                                leadingIcon = { Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp)) },
                            )
                        } else {
                            RpgOutlineButton(
                                text = "Load Slot ${slot.slotIndex}",
                                onClick = { onContinueSlot(slot.slotIndex) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("slot_${slot.slotIndex}_continue_button"),
                                leadingIcon = { Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            )
                        }
                        InspectInfoButton(
                            onClick = {
                                inspector.show(
                                    buildGenericInfoDetail(
                                        title = "Slot ${slot.slotIndex} · ${slot.characterName}",
                                        subtitle = "${slot.origin.wire} · $realmLabel · Day ${slot.dayCount} (${slot.season.label})",
                                        accentHex = slot.difficulty.accentHex,
                                        monogram = slot.characterName.take(2).uppercase(),
                                        badges = buildList {
                                            add(DetailBadge(slot.difficulty.label, slot.difficulty.accentHex))
                                            add(DetailBadge("${slot.gold}g", "#E5B94C"))
                                            if (slot.isDead) add(DetailBadge("Spirit Form", "#22D3EE"))
                                        },
                                        paragraphs = listOf(
                                            "${slot.difficulty.label} Chronicle: ${slot.difficulty.summary}",
                                        ),
                                        sections = buildList {
                                            add(
                                                DetailSection(
                                                    heading = "Chronicle Summary",
                                                    rows = buildList {
                                                        add(DetailRow("Location", realmLabel, DetailTone.ACCENT))
                                                        add(DetailRow("Season & Day", "Day ${slot.dayCount} (${slot.season.label})", DetailTone.GOLD))
                                                        if (slot.topSkillLabel.isNotBlank()) {
                                                            add(DetailRow("Highest Discipline", slot.topSkillLabel, DetailTone.POSITIVE))
                                                        }
                                                        add(DetailRow("Gold Purse", "${slot.gold}g", DetailTone.GOLD))
                                                    },
                                                ),
                                            )
                                            if (slot.equipmentPreview.isNotEmpty()) {
                                                add(
                                                    DetailSection(
                                                        heading = "Equipped Arms & Attire",
                                                        rows = slot.equipmentPreview.entries.map { (eqSlot, item) ->
                                                            DetailRow(eqSlot.wire.uppercase(), item.name, DetailTone.NEUTRAL)
                                                        },
                                                    ),
                                                )
                                            }
                                        },
                                        actions = listOf(
                                            DetailAction(
                                                label = if (isActive) "Continue Slot ${slot.slotIndex}" else "Load Slot ${slot.slotIndex}",
                                                isPrimary = true,
                                            ) {
                                                onContinueSlot(slot.slotIndex)
                                            },
                                        ),
                                    ),
                                )
                            },
                            contentDescription = "Inspect Slot ${slot.slotIndex}",
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(t.radiusMd))
                                .border(1.dp, t.borderDefault, RoundedCornerShape(t.radiusMd))
                                .testTag("slot_${slot.slotIndex}_inspect_button"),
                        )
                        IconButton(
                            onClick = { onRequestDeleteSlot(slot.slotIndex) },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(t.radiusMd))
                                .border(1.dp, RpgColors.HpRed.copy(alpha = 0.45f), RoundedCornerShape(t.radiusMd))
                                .testTag("slot_${slot.slotIndex}_delete_button"),
                        ) {
                            Icon(
                                Icons.Default.DeleteOutline,
                                contentDescription = "Delete Slot ${slot.slotIndex}",
                                tint = RpgColors.HpBright,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Slot ${slot.slotIndex} · Empty Chronicle",
                                style = MaterialTheme.typography.titleSmall,
                                color = t.textSecondary,
                            )
                            Text(
                                text = "Start a fresh journey with a new hero",
                                style = MaterialTheme.typography.bodySmall,
                                color = t.textMuted,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        RpgOutlineButton(
                            text = "Forge Hero",
                            onClick = { onNewInSlot(slot.slotIndex) },
                            modifier = Modifier.testTag("slot_${slot.slotIndex}_new_button"),
                            leadingIcon = { Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DifficultySelectorCard(
    selected: DifficultyMode,
    onSelect: (DifficultyMode) -> Unit,
) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    RpgPanelCard(modifier = Modifier.fillMaxWidth()) {
        Text("Difficulty Mode", style = MaterialTheme.typography.titleSmall, color = t.textTitle)
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Determines combat danger, climate exposure, and death recovery rules",
            style = MaterialTheme.typography.bodySmall,
            color = t.textMuted,
        )
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DifficultyMode.entries.forEach { mode ->
                val isSel = selected == mode
                val accent = parseComposeColor(mode.accentHex, t.accentText)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(t.radiusMd))
                        .clickable { onSelect(mode) }
                        .testTag("difficulty_${mode.wire}_card"),
                    shape = RoundedCornerShape(t.radiusMd),
                    color = if (isSel) accent.copy(alpha = 0.14f) else t.bgCanvas,
                    border = BorderStroke(
                        width = if (isSel) 1.5.dp else 1.dp,
                        color = if (isSel) accent else t.borderDefault,
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = mode.label,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = if (isSel) accent else t.textTitle,
                            )
                            Text(
                                text = mode.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = t.textSecondary,
                            )
                        }
                        if (isSel) {
                            Spacer(Modifier.width(8.dp))
                            RpgChipBadge("Selected", color = accent, fontSize = 10.sp)
                        }
                        InspectInfoButton(
                            onClick = {
                                inspector.show(
                                    buildGenericInfoDetail(
                                        title = "${mode.label} Difficulty",
                                        subtitle = "Chronicle Rules & Modifiers",
                                        accentHex = mode.accentHex,
                                        monogram = mode.label.take(1).uppercase(),
                                        paragraphs = listOf(mode.summary),
                                        sections = listOf(
                                            DetailSection(
                                                heading = "Gameplay Modifiers",
                                                rows = listOf(
                                                    DetailRow("Incoming Damage", "${mode.damageTakenMult}x", DetailTone.WARNING),
                                                    DetailRow("Climate Exposure Rate", "${mode.exposureRateMult}x", DetailTone.ACCENT),
                                                    DetailRow("Skill XP Gain", "${mode.xpMult}x", DetailTone.POSITIVE),
                                                    DetailRow("Gold Drop Multiplier", "${mode.goldBonusMult}x", DetailTone.GOLD),
                                                    DetailRow(
                                                        "On Death",
                                                        if (mode.keepInventoryOnDeath) "Keep all gear and supplies" else "Drop pack satchel at spirit-grave for corpse run",
                                                        DetailTone.NEUTRAL,
                                                    ),
                                                ),
                                            ),
                                        ),
                                        actions = listOf(
                                            DetailAction(
                                                label = if (isSel) "Selected" else "Select ${mode.label}",
                                                isPrimary = !isSel,
                                                enabled = !isSel,
                                            ) {
                                                onSelect(mode)
                                            },
                                        ),
                                    ),
                                )
                            },
                            contentDescription = "Inspect ${mode.label} rules",
                        )
                    }
                }
            }
        }
    }
}
