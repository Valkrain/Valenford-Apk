package com.example.ui.modals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.CharacterTab
import com.example.game.GameUiSnapshot
import com.example.game.GameViewModel
import com.example.game.data.*
import com.example.game.model.*
import com.example.ui.canvas.ItemSpriteCanvas
import com.example.ui.canvas.SpellSigilCanvas
import com.example.ui.inspector.*
import com.example.ui.theme.*
import kotlin.math.roundToInt

private fun schoolColor(school: SpellSchool): Color = when (school) {
    SpellSchool.ELEMENTAL -> Color(0xFFFB923C)
    SpellSchool.LIGHT -> Color(0xFFFDE047)
    SpellSchool.SHADOW -> Color(0xFFC084FC)
    SpellSchool.UTILITY -> Color(0xFF38BDF8)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpellsGrimoireTab(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    val player = viewModel.session.player
    val magery = player.skills[SkillId.MAGERY] ?: 0.0
    val focus = getEquippedArcaneFocus(player)
    val focusPerk = getArcaneFocusPerk(focus?.visuals?.archetype)

    var selectedTier by remember { mutableStateOf<SpellTier?>(null) }
    var selectedSchool by remember { mutableStateOf<SpellSchool?>(null) }
    var targetSlotIdx by remember { mutableIntStateOf(0) }

    val filteredSpells = remember(selectedTier, selectedSchool) {
        SPELLS.filter { sp ->
            (selectedTier == null || sp.tier == selectedTier) &&
                (selectedSchool == null || sp.school == selectedSchool)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // 1. Equipped Mainhand Arcane Focus Banner + 3-Slot Active Spell Bar
        RpgPanelCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    if (focus != null) {
                        inspector.show(
                            buildItemDetail(
                                item = focus,
                                player = player,
                                subtitleOverride = "Equipped Arcane Focus · Mainhand",
                                extraRows = listOfNotNull(
                                    focusPerk?.let { DetailRow("Focus Resonance (${it.label})", it.perkSummary, DetailTone.MAGIC) },
                                ),
                            ),
                        )
                    } else {
                        inspector.show(
                            buildGenericInfoDetail(
                                title = "Arcane Focus Requirement",
                                subtitle = "Spellcasting Channeling Gear",
                                accentHex = "#C084FC",
                                monogram = "✦",
                                paragraphs = listOf(
                                    "To channel active spells onto the 3 HUD quick-cast buttons, equip a Wand, Crystal Orb, Scepter, Tome, or Arcane Staff in your Mainhand.",
                                ),
                                tipOrLore = "Different Arcane Focus archetypes grant unique perks such as mana conservation, cooldown haste, or reagent preservation.",
                            ),
                        )
                    }
                },
            accentBorder = focus != null,
            contentPadding = PaddingValues(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(t.radiusSm))
                        .background(t.bgCanvas)
                        .border(
                            1.2.dp,
                            if (focus != null) RpgColors.Violet else t.borderSubtle,
                            RoundedCornerShape(t.radiusSm),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (focus?.visuals != null) {
                        ItemSpriteCanvas(visuals = focus.visuals, modifier = Modifier.fillMaxSize())
                    } else {
                        Text("NO", fontFamily = JetBrainsMonoFamily, fontSize = 10.sp, color = t.textDim)
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = focus?.name ?: "No Mainhand Arcane Focus",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (focus != null) RpgColors.Violet else RpgColors.Orange,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Text(
                            text = "Magery ${String.format("%.1f", magery)} · ${uiState.knownSpells.size}/${SPELLS.size}",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 10.5.sp,
                            color = RpgColors.MpBright,
                        )
                    }
                    Text(
                        text = focusPerk?.let { "${it.label}: ${it.perkSummary}" }
                            ?: "Equip a Wand, Crystal Orb, Scepter, Tome, or Arcane Staff in Mainhand to unlock the 3 HUD spell buttons.",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (focus != null) RpgColors.EmeraldLight else t.textMuted,
                    )
                }
                if (focus == null) {
                    RpgOutlineButton(
                        text = "Pack",
                        compact = true,
                        onClick = { viewModel.setCharacterTab(CharacterTab.PACK) },
                        modifier = Modifier.testTag("grimoire_go_pack"),
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = "ACTIVE 3-SLOT SPELL BAR (Tap a slot, or tap S1/S2/S3 on any learned spell)",
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.5.sp,
                color = t.accentText,
            )
            Spacer(Modifier.height(5.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                for (slotIdx in 0 until 3) {
                    val assignedId = uiState.quickSpellSlots.getOrNull(slotIdx)
                    val assignedSpell = assignedId?.let { SPELL_MAP[it] }
                    val isTarget = targetSlotIdx == slotIdx
                    val spCol = assignedSpell?.let { parseComposeColor(it.color, RpgColors.MpBright) } ?: t.textDim
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("grimoire_quick_slot_$slotIdx")
                            .clickable { targetSlotIdx = slotIdx },
                        shape = RoundedCornerShape(t.radiusSm),
                        color = if (isTarget) spCol.copy(alpha = 0.22f) else t.bgCanvas.copy(alpha = 0.85f),
                        border = BorderStroke(if (isTarget) 1.6.dp else 1.dp, if (isTarget) RpgColors.Gold else spCol.copy(alpha = 0.55f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            if (assignedSpell != null) {
                                SpellSigilCanvas(spell = assignedSpell, modifier = Modifier.size(22.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "SLOT ${slotIdx + 1}",
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 8.5.sp,
                                    color = if (isTarget) RpgColors.Gold else t.textMuted,
                                )
                                Text(
                                    text = assignedSpell?.name ?: "Empty",
                                    color = if (assignedSpell != null) t.textPrimary else t.textDim,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Tier Filter Row
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            RpgTabPill(
                label = "All (${SPELLS.size})",
                selected = selectedTier == null,
                onClick = { selectedTier = null },
                modifier = Modifier.testTag("grimoire_tier_all"),
            )
            SpellTier.entries.forEach { tier ->
                val count = SPELLS.count { it.tier == tier && it.id in uiState.knownSpells }
                val total = SPELLS.count { it.tier == tier }
                RpgTabPill(
                    label = "${tier.label} ($count/$total)",
                    selected = selectedTier == tier,
                    onClick = { selectedTier = tier },
                    modifier = Modifier.testTag("grimoire_tier_${tier.name.lowercase()}"),
                )
            }
        }

        // 3. School Filter Row
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            RpgTabPill(
                label = "All Schools",
                selected = selectedSchool == null,
                onClick = { selectedSchool = null },
            )
            SpellSchool.entries.forEach { school ->
                RpgTabPill(
                    label = school.label,
                    selected = selectedSchool == school,
                    onClick = { selectedSchool = school },
                    modifier = Modifier.testTag("grimoire_school_${school.wire}"),
                )
            }
        }

        // 4. Scrollable Spell Cards
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            filteredSpells.forEach { spell ->
                val known = spell.id in uiState.knownSpells
                val isRareOrHidden = spell.availability != SpellAvailability.BASIC
                val isHinted = spell.id in uiState.hintedSpells
                val veiled = !known && isRareOrHidden && !isHinted

                val effMana = getEffectiveSpellManaCost(spell, player)
                val power = getSpellPower(spell, player)
                val savePct = (getEffectiveFocusReagentSave(spell, player) * 100).roundToInt()
                val spellColor = parseComposeColor(spell.color, RpgColors.MpBright)
                val assignedSlot = uiState.quickSpellSlots.indexOf(spell.id)

                RpgPanelCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("spell_card_${spell.id.wire}")
                        .clickable {
                            val actions = buildList {
                                if (known) {
                                    for (sIdx in 0 until 3) {
                                        val isInSlot = uiState.quickSpellSlots.getOrNull(sIdx) == spell.id
                                        add(
                                            DetailAction(
                                                label = if (isInSlot) "Slot ${sIdx + 1} ✓" else "Bind Slot ${sIdx + 1}",
                                                dismissOnClick = false,
                                            ) { viewModel.assignQuickSpell(sIdx, spell.id) },
                                        )
                                    }
                                    add(
                                        DetailAction(
                                            label = if (uiState.hasArcaneFocus) "Cast Now" else "Need Focus",
                                            isPrimary = true,
                                            enabled = uiState.hasArcaneFocus,
                                            accentColorHex = spell.color,
                                        ) {
                                            viewModel.selectActiveSpell(spell.id)
                                            viewModel.closeModal()
                                            viewModel.castSpell(spell.id)
                                        },
                                    )
                                } else if (!isRareOrHidden) {
                                    spell.researchCost?.let { rc ->
                                        add(
                                            DetailAction(
                                                label = "Research (${rc.gold}g)",
                                                isPrimary = true,
                                                enabled = magery >= spell.minMagery,
                                            ) { viewModel.researchSpell(spell.id, tutorGoldOnly = false) },
                                        )
                                    }
                                    spell.tutorCostGold?.let { fee ->
                                        add(
                                            DetailAction(
                                                label = "Guild Tuition (${fee}g)",
                                                enabled = magery >= spell.minMagery && uiState.gold >= fee,
                                            ) { viewModel.researchSpell(spell.id, tutorGoldOnly = true) },
                                        )
                                    }
                                }
                            }
                            inspector.show(
                                buildSpellDetail(
                                    spell = spell,
                                    player = player,
                                    known = known,
                                    veiled = veiled,
                                    assignedSlot = assignedSlot,
                                    actions = actions,
                                ),
                            )
                        },
                    accentBorder = assignedSlot >= 0,
                    contentPadding = PaddingValues(10.dp),
                ) {
                    if (veiled) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(t.radiusSm))
                                    .background(t.bgCanvas)
                                    .border(1.dp, t.borderSubtle, RoundedCornerShape(t.radiusSm)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text("?", fontFamily = CinzelFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = t.textDim)
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text("??? Sealed ${spell.tier.label} Art", style = MaterialTheme.typography.titleSmall, color = t.textMuted)
                                    RpgChipBadge(spell.school.label, color = schoolColor(spell.school).copy(alpha = 0.7f))
                                    RpgChipBadge(spell.availability.label, color = RpgColors.Violet)
                                }
                                Text(
                                    text = "Uncover via Lost Spell Scrolls, biome Waystones & Shrines, or ask scholars and merchants for Arcane Rumors.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = t.textDim,
                                )
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(t.radiusSm))
                                    .background(t.bgCanvas)
                                    .border(1.dp, spellColor.copy(alpha = 0.6f), RoundedCornerShape(t.radiusSm))
                                    .padding(4.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                SpellSigilCanvas(spell = spell, modifier = Modifier.fillMaxSize())
                            }

                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Text(spell.name, style = MaterialTheme.typography.titleSmall, color = spellColor)
                                    RpgChipBadge(spell.tier.label, color = spellColor)
                                    RpgChipBadge(spell.school.label, color = schoolColor(spell.school))
                                    if (isRareOrHidden) {
                                        RpgChipBadge(spell.availability.label, color = RpgColors.Gold)
                                    }
                                    if (assignedSlot >= 0) {
                                        RpgChipBadge("SLOT ${assignedSlot + 1}", color = RpgColors.Gold)
                                    }
                                }
                                Text(
                                    text = "$effMana MP · Est. $power · CD ${String.format("%.1f", getEffectiveSpellCooldown(spell, player))}s",
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 10.5.sp,
                                    color = RpgColors.MpBright,
                                )
                                Text(spell.description, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)

                                if (spell.castReagents.isNotEmpty()) {
                                    val regStr = spell.castReagents.joinToString(", ") { "${it.quantity}x ${getItemDisplayName(it.templateId)}" }
                                    Text(
                                        "Reagents: $regStr${if (known) " ($savePct% save chance)" else ""}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = t.textMuted,
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(6.dp))
                        if (known) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                for (sIdx in 0 until 3) {
                                    val isInSlot = uiState.quickSpellSlots.getOrNull(sIdx) == spell.id
                                    RpgOutlineButton(
                                        text = if (isInSlot) "Slot ${sIdx + 1} ✓" else "Slot ${sIdx + 1}",
                                        selected = isInSlot || targetSlotIdx == sIdx,
                                        compact = true,
                                        onClick = { viewModel.assignQuickSpell(sIdx, spell.id) },
                                        modifier = Modifier.testTag("assign_${spell.id.wire}_slot_$sIdx"),
                                    )
                                }
                                RpgPrimaryButton(
                                    text = if (uiState.hasArcaneFocus) "Cast Now" else "Need Focus",
                                    compact = true,
                                    enabled = uiState.hasArcaneFocus,
                                    accentColor = spellColor,
                                    onClick = {
                                        viewModel.selectActiveSpell(spell.id)
                                        viewModel.closeModal()
                                        viewModel.castSpell(spell.id)
                                    },
                                )
                            }
                        } else if (!isRareOrHidden) {
                            Text(
                                "Requires Magery ${spell.minMagery.toInt()} · ${spell.discoverySource}",
                                style = MaterialTheme.typography.labelSmall,
                                color = RpgColors.Gold,
                            )
                            Spacer(Modifier.height(5.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                spell.researchCost?.let { rc ->
                                    val reqs = rc.items.joinToString("+") { "${it.quantity} ${getItemDisplayName(it.templateId)}" }
                                    RpgPrimaryButton(
                                        text = "Research (${rc.gold}g${if (reqs.isNotEmpty()) " + $reqs" else ""})",
                                        compact = true,
                                        enabled = magery >= spell.minMagery,
                                        onClick = { viewModel.researchSpell(spell.id, tutorGoldOnly = false) },
                                    )
                                }
                                spell.tutorCostGold?.let { fee ->
                                    RpgOutlineButton(
                                        text = "Guild Tuition (${fee}g)",
                                        compact = true,
                                        enabled = magery >= spell.minMagery && uiState.gold >= fee,
                                        onClick = { viewModel.researchSpell(spell.id, tutorGoldOnly = true) },
                                    )
                                }
                            }
                        } else {
                            // Hinted rare/hidden spell
                            Text(
                                text = "Arcane Clue (Magery ${spell.minMagery.toInt()}+): ${spell.unlockHint.ifBlank { spell.discoverySource }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = RpgColors.Gold,
                            )
                        }
                    }
                }
            }
        }
    }
}
