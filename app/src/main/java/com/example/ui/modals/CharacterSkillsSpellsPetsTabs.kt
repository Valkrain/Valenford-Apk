package com.example.ui.modals

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameUiSnapshot
import com.example.game.GameViewModel
import com.example.game.data.*
import com.example.game.model.*
import com.example.ui.canvas.CreatureThumbnailCanvas
import com.example.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun CompanionsAndBestiaryTab(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
) {
    val t = LocalUiTokens.current
    val player = viewModel.session.player
    var subTab by remember { mutableStateOf("roster") } // "roster" | "bestiary"

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RpgTabPill(
                label = "Tamed Roster (${player.companions.size})",
                selected = subTab == "roster",
                onClick = { subTab = "roster" },
                modifier = Modifier.testTag("pets_subtab_roster"),
            )
            RpgTabPill(
                label = "Bestiary Codex (${player.encounteredCreatures.size}/${TAMEABLE_CREATURE_SPECS.size})",
                selected = subTab == "bestiary",
                onClick = { subTab = "bestiary" },
                modifier = Modifier.testTag("pets_subtab_bestiary"),
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (subTab == "roster") {
                if (player.companions.isEmpty()) {
                    RpgPanelCard(modifier = Modifier.fillMaxWidth()) {
                        Text("No Tamed Companions Yet", style = MaterialTheme.typography.titleSmall, color = t.textTitle)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Approach any non-human wild creature across the realms and tap Tame. Starter animals like Meadow Hares and Coastal Gulls can be tamed at low Taming skill without special lures!",
                            style = MaterialTheme.typography.bodySmall,
                            color = t.textSecondary,
                        )
                    }
                } else {
                    player.companions.forEach { comp ->
                        val bonuses = getCompanionPlayerBonuses(comp)
                        RpgPanelCard(
                            modifier = Modifier.fillMaxWidth(),
                            accentBorder = comp.active,
                            contentPadding = PaddingValues(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(t.radiusSm))
                                        .background(t.bgCanvas)
                                        .border(1.dp, if (comp.active) t.accentBorder else t.borderSubtle, RoundedCornerShape(t.radiusSm)),
                                ) {
                                    CreatureThumbnailCanvas(kind = comp.kind, isBoss = comp.isBoss, modifier = Modifier.fillMaxSize())
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(comp.name, style = MaterialTheme.typography.titleSmall, color = if (comp.active) t.accentText else t.textPrimary)
                                        RpgChipBadge("Lv ${comp.level}", color = RpgColors.Gold)
                                        RpgChipBadge(comp.rarityLabel.wire, color = RpgColors.Cyan)
                                    }
                                    Text(
                                        "HP ${comp.hp.roundToInt()}/${comp.maxHp.roundToInt()} · DMG ${comp.damage.roundToInt()} · XP ${comp.xp.roundToInt()}/100 · Tames ${comp.tameCount}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = t.textSecondary,
                                    )
                                    Text("Player Aura: ${bonuses.summary}", style = MaterialTheme.typography.bodySmall, color = RpgColors.EmeraldLight)
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            RpgProgressBar(progress = (comp.hp / comp.maxHp.coerceAtLeast(1.0)).toFloat(), color = RpgColors.Emerald)
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RpgPrimaryButton(
                                    text = if (comp.active) "Stable" else "Summon",
                                    compact = true,
                                    accentColor = if (comp.active) t.bgHover else t.accent,
                                    onClick = { viewModel.toggleCompanionActive(comp.id) },
                                )
                                RpgOutlineButton(
                                    text = "Feed",
                                    compact = true,
                                    onClick = { viewModel.healCompanion(comp.id) },
                                )
                                CompanionStance.entries.forEach { st ->
                                    RpgOutlineButton(
                                        text = st.label,
                                        compact = true,
                                        selected = comp.stance == st,
                                        onClick = { viewModel.setCompanionStance(comp.id, st) },
                                    )
                                }
                                RpgOutlineButton(
                                    text = "Release",
                                    compact = true,
                                    textColor = RpgColors.HpBright,
                                    onClick = { viewModel.releaseCompanion(comp.id) },
                                )
                            }
                        }
                    }
                }
            } else {
                // Bestiary Codex
                TAMEABLE_CREATURE_SPECS.forEach { spec ->
                    val seen = spec.kind in player.encounteredCreatures || player.companions.any { it.kind == spec.kind }
                    val tamed = player.companions.firstOrNull { it.kind == spec.kind }
                    RpgPanelCard(
                        modifier = Modifier.fillMaxWidth(),
                        accentBorder = tamed != null,
                        contentPadding = PaddingValues(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(t.radiusSm))
                                    .background(t.bgCanvas)
                                    .border(1.dp, t.borderSubtle, RoundedCornerShape(t.radiusSm)),
                            ) {
                                CreatureThumbnailCanvas(
                                    kind = spec.kind,
                                    isBoss = spec.rarityLabel == CreatureRarity.APEX,
                                    silhouette = !seen,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(if (seen) spec.label else "??? Unknown Beast", style = MaterialTheme.typography.titleSmall, color = t.textPrimary)
                                    RpgChipBadge(spec.rarityLabel.wire, color = if (tamed != null) RpgColors.EmeraldLight else t.textMuted)
                                    RpgChipBadge("Taming ${spec.minTaming.toInt()}+", color = t.accentText)
                                }
                                if (seen) {
                                    Text(spec.loreHint, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                                    val reqParts = mutableListOf<String>()
                                    spec.supplementalSkills.forEach { reqParts += "${getSkillDisplayName(it.skill)} ${it.min.toInt()}+" }
                                    spec.requiredItem?.let { reqParts += "${it.quantity}x ${getItemDisplayName(it.templateId)}" }
                                    spec.weakenBelowRatio?.let { reqParts += "Weaken <${(it * 100).roundToInt()}% HP" }
                                    if (reqParts.isNotEmpty()) {
                                        Text("Requirements: ${reqParts.joinToString(" · ")}", style = MaterialTheme.typography.labelSmall, color = RpgColors.Gold)
                                    }
                                } else {
                                    Text("Encounter this species across the frontier realms to log its Bestiary notes.", style = MaterialTheme.typography.bodySmall, color = t.textDim)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SpellsGrimoireTab(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
) {
    val t = LocalUiTokens.current
    val player = viewModel.session.player
    val magery = player.skills[SkillId.MAGERY] ?: 0.0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        RpgPanelCard(modifier = Modifier.fillMaxWidth(), accentBorder = true, contentPadding = PaddingValues(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Arcane Grimoire · Magery ${String.format("%.1f", magery)}", style = MaterialTheme.typography.titleSmall, color = t.textTitle)
                Text("Pinned: ${uiState.pinnedSpells.size}/4", style = MaterialTheme.typography.labelSmall, color = RpgColors.MpBright)
            }
            Text("Equip an active spell or pin up to 4 spells for rapid HUD casting. Higher Magery grants up to 55% reagent conservation.", style = MaterialTheme.typography.bodySmall, color = t.textMuted)
        }

        SPELLS.forEach { spell ->
            val known = spell.id in uiState.knownSpells
            val active = uiState.activeSpellId == spell.id
            val pinned = spell.id in uiState.pinnedSpells
            val power = getSpellPower(spell, player)
            val savePct = (getSpellReagentSaveChance(spell, magery) * 100).roundToInt()
            val spellColor = parseComposeColor(spell.color)

            RpgPanelCard(
                modifier = Modifier.fillMaxWidth(),
                accentBorder = active,
                contentPadding = PaddingValues(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(spell.name, style = MaterialTheme.typography.titleSmall, color = spellColor)
                        RpgChipBadge(spell.tier.label, color = spellColor)
                        if (active) RpgChipBadge("ACTIVE", color = RpgColors.Gold)
                    }
                    Text("${spell.manaCost} MP · Est. $power", fontFamily = JetBrainsMonoFamily, fontSize = 11.sp, color = RpgColors.MpBright)
                }

                Spacer(Modifier.height(4.dp))
                Text(spell.description, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)

                if (spell.castReagents.isNotEmpty()) {
                    val regStr = spell.castReagents.joinToString(", ") { "${it.quantity}x ${getItemDisplayName(it.templateId)}" }
                    Text(
                        "Cast Reagents: $regStr${if (known) " ($savePct% save chance)" else ""}",
                        style = MaterialTheme.typography.labelSmall,
                        color = t.textMuted,
                    )
                }

                Spacer(Modifier.height(6.dp))
                if (known) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        RpgPrimaryButton(
                            text = if (active) "Selected" else "Select",
                            compact = true,
                            enabled = !active,
                            onClick = { viewModel.selectActiveSpell(spell.id) },
                        )
                        RpgOutlineButton(
                            text = if (pinned) "Unpin HUD" else "Pin HUD",
                            selected = pinned,
                            compact = true,
                            onClick = { viewModel.togglePinSpell(spell.id) },
                        )
                        RpgOutlineButton(
                            text = "Cast Now",
                            compact = true,
                            textColor = spellColor,
                            onClick = {
                                viewModel.selectActiveSpell(spell.id)
                                viewModel.closeModal()
                                viewModel.castSpell(spell.id)
                            },
                        )
                    }
                } else {
                    Text(
                        "Requires Magery ${spell.minMagery.toInt()} · ${spell.discoverySource}",
                        style = MaterialTheme.typography.bodySmall,
                        color = RpgColors.Gold,
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        spell.researchCost?.let { rc ->
                            val reqs = rc.items.joinToString("+") { "${it.quantity} ${getItemDisplayName(it.templateId)}" }
                            RpgPrimaryButton(
                                text = "Research (${rc.gold}g + $reqs)",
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
                }
            }
        }
    }
}
