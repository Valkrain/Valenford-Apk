package com.example.ui.modals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameUiSnapshot
import com.example.game.GameViewModel
import com.example.game.data.*
import com.example.game.engine.*
import com.example.game.model.*
import com.example.ui.inspector.*
import com.example.ui.theme.*

@Composable
fun MysteriesCodexView(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
) {
    val t = LocalUiTokens.current
    val player = viewModel.session.player

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Link scattered clues from town books, anomalies, and frontier exploration to uncover Valenford's hidden stories.",
            style = MaterialTheme.typography.bodySmall,
            color = t.textSecondary,
        )
        MYSTERY_DEFINITIONS.forEach { mystery ->
            val prog = player.mysteryProgress[mystery.id]
            val stage = prog?.stage ?: MysteryStage.UNSEEN
            val foundCount = prog?.foundClues?.size ?: 0
            val totalCount = mystery.clues.size
            val accent = parseComposeColor(mystery.tone.accentHex)
            val nextWp = getNextMysteryWaypoint(player, mystery)

            RpgPanelCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mystery_card_${mystery.id}"),
                elevated = stage == MysteryStage.DECISION_READY,
                accentBorder = stage == MysteryStage.DECISION_READY || stage == MysteryStage.SOLVED,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = mystery.tone.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                        )
                        Text(
                            text = mystery.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = t.textTitle,
                        )
                    }
                    RpgChipBadge(
                        text = when (stage) {
                            MysteryStage.SOLVED -> "Solved"
                            MysteryStage.DECISION_READY -> "Decide Now"
                            MysteryStage.INVESTIGATING -> "$foundCount / $totalCount Clues"
                            MysteryStage.UNSEEN -> "Unopened"
                        },
                        color = when (stage) {
                            MysteryStage.SOLVED -> RpgColors.EmeraldLight
                            MysteryStage.DECISION_READY -> RpgColors.Gold
                            else -> accent
                        },
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = mystery.overview,
                    style = MaterialTheme.typography.bodySmall,
                    color = t.textSecondary,
                )
                Spacer(Modifier.height(6.dp))
                RpgProgressBar(
                    progress = (foundCount.toFloat() / totalCount.coerceAtLeast(1)).coerceIn(0f, 1f),
                    color = if (stage == MysteryStage.SOLVED) RpgColors.Emerald else accent,
                )
                Spacer(Modifier.height(6.dp))

                // Clue chain
                mystery.clues.forEach { clue ->
                    val found = prog?.foundClues?.contains(clue.id) == true
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = if (found) "◆" else "◇",
                            color = if (found) RpgColors.EmeraldLight else t.textMuted,
                            fontSize = 12.sp,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = clue.title,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (found) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (found) t.textPrimary else t.textMuted,
                            )
                            Text(
                                text = if (found) clue.summary else "Hint: ${clue.sourceHint}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (found) t.textSecondary else t.textDim,
                            )
                        }
                    }
                }

                // Pin Next Clue Action
                if (stage != MysteryStage.SOLVED && stage != MysteryStage.DECISION_READY && nextWp != null) {
                    Spacer(Modifier.height(6.dp))
                    RpgOutlineButton(
                        text = "Pin Next Clue: ${nextWp.label ?: mystery.primaryRegion.name}",
                        compact = true,
                        onClick = { viewModel.pinMysteryWaypoint(mystery.id) },
                        modifier = Modifier.testTag("mystery_pin_${mystery.id}"),
                    )
                }

                // Decision Buttons when all clues linked
                if (stage == MysteryStage.DECISION_READY) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Choose how this mystery ends:",
                        style = MaterialTheme.typography.labelMedium,
                        color = RpgColors.Gold,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(4.dp))
                    mystery.choices.forEach { choice ->
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(t.radiusSm))
                                .background(t.accentSubtle)
                                .border(BorderStroke(1.dp, t.accentBorder), RoundedCornerShape(t.radiusSm))
                                .clickable { viewModel.resolveMystery(mystery.id, choice.id) }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                .testTag("mystery_choice_${choice.id}"),
                        ) {
                            Column {
                                Text(choice.title, color = t.textTitle, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text(choice.description, color = t.textSecondary, fontSize = 11.5.sp)
                                Text(
                                    text = buildString {
                                        if (choice.goldReward > 0) append("+${choice.goldReward}g ")
                                        if (choice.fameDelta > 0) append("+${choice.fameDelta} Fame ")
                                        if (choice.reputationDelta != 0) {
                                            append(if (choice.reputationDelta > 0) "+${choice.reputationDelta} Rep " else "${choice.reputationDelta} Rep ")
                                        }
                                        choice.skillBonus?.let { (sk, xp) -> append("+${xp.toInt()} ${getSkillDisplayName(sk)}") }
                                    }.trim(),
                                    color = RpgColors.Gold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                    }
                }

                // Solved Epilogue
                if (stage == MysteryStage.SOLVED) {
                    val chosen = mystery.choices.firstOrNull { it.id == prog?.chosenBranchId }
                    if (chosen != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Resolution (Day ${prog?.solvedDay ?: 1}): ${chosen.title}",
                            style = MaterialTheme.typography.labelMedium,
                            color = RpgColors.EmeraldLight,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = chosen.epilogueText,
                            style = MaterialTheme.typography.bodySmall,
                            color = t.textSecondary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BestiaryCodexView(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
) {
    val t = LocalUiTokens.current
    val player = viewModel.session.player
    var rarityFilter by remember { mutableStateOf<CreatureRarity?>(null) }
    val allEntries = remember(uiState.revision, rarityFilter) {
        EXPANDED_CREATURE_DEFINITIONS.values
            .filter { rarityFilter == null || it.rarityLabel == rarityFilter }
            .sortedBy { it.minTaming }
    }
    val seenCount = EXPANDED_CREATURE_DEFINITIONS.keys.count { it in player.encounteredCreatures }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Field Bestiary · $seenCount / ${EXPANDED_CREATURE_DEFINITIONS.size} species recorded",
            style = MaterialTheme.typography.labelMedium,
            color = t.accentText,
        )
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            RpgTabPill("All", rarityFilter == null, { rarityFilter = null }, modifier = Modifier.testTag("bestiary_filter_all"))
            CreatureRarity.entries.forEach { r ->
                RpgTabPill(r.name.lowercase().replaceFirstChar { it.uppercase() }, rarityFilter == r, { rarityFilter = r }, modifier = Modifier.testTag("bestiary_filter_${r.name.lowercase()}"))
            }
        }
        allEntries.forEach { spec ->
            val seen = spec.kind in player.encounteredCreatures
            val kills = player.bestiaryKills[spec.kind.wire] ?: 0
            val tamed = player.companions.any { it.kind == spec.kind }
            RpgPanelCard(modifier = Modifier.fillMaxWidth(), accentBorder = tamed) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (seen) spec.label else "Undiscovered Creature",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (seen) t.textTitle else t.textMuted,
                    )
                    RpgChipBadge(
                        text = if (tamed) "Tamed" else if (seen) "Slain: $kills" else spec.rarityLabel.name,
                        color = if (tamed) RpgColors.EmeraldLight else if (seen) RpgColors.Gold else t.textDim,
                    )
                }
                if (seen) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "Habitat: ${spec.habitats.joinToString(", ") { it.name.lowercase().replaceFirstChar { c -> c.uppercase() } }} · Role: ${spec.companionRole.name.lowercase().replaceFirstChar { it.uppercase() }}",
                        style = MaterialTheme.typography.labelSmall,
                        color = RpgColors.Cyan,
                    )
                    Text(
                        text = spec.loreHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = t.textSecondary,
                    )
                } else {
                    Text(
                        text = "Explore ${spec.habitats.joinToString(" or ") { it.name.lowercase().replaceFirstChar { c -> c.uppercase() } }} to record this species.",
                        style = MaterialTheme.typography.labelSmall,
                        color = t.textDim,
                    )
                }
            }
        }
    }
}

@Composable
fun AnomaliesCodexView(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
) {
    val t = LocalUiTokens.current
    val player = viewModel.session.player

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val active = uiState.activeAnomaly
        if (active != null) {
            val def = getWorldAnomalyDef(active.kind)
            RpgPanelCard(modifier = Modifier.fillMaxWidth(), elevated = true, accentBorder = true) {
                Text(
                    text = "ACTIVE NOW · ${def?.title ?: active.kind.label}",
                    style = MaterialTheme.typography.labelMedium,
                    color = parseComposeColor(active.kind.accentHex),
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "${def?.effectSummary ?: ""} (${active.remainingSec.toInt()}s remaining)",
                    style = MaterialTheme.typography.bodySmall,
                    color = t.textSecondary,
                )
            }
        }
        Text(
            text = "Sky & Biome Anomalies (${player.discoveredAnomalies.size} / ${WORLD_ANOMALY_DEFS.size} witnessed)",
            style = MaterialTheme.typography.labelMedium,
            color = t.accentText,
        )
        WORLD_ANOMALY_DEFS.values.forEach { def ->
            val rec = player.discoveredAnomalies[def.kind.wire]
            val accent = parseComposeColor(def.kind.accentHex)
            RpgPanelCard(modifier = Modifier.fillMaxWidth(), accentBorder = rec != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (rec != null) def.title else "Unwitnessed Sky Event",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (rec != null) accent else t.textMuted,
                    )
                    RpgChipBadge(
                        text = if (rec != null) "${rec.sightings}x Seen · Day ${rec.firstSeenDay}" else "Rare",
                        color = if (rec != null) accent else t.textDim,
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = if (rec != null) def.loreNote else "Keep watch over the horizon across shifting seasons and nights.",
                    style = MaterialTheme.typography.bodySmall,
                    color = t.textSecondary,
                )
                if (rec != null) {
                    Spacer(Modifier.height(3.dp))
                    Text("Effect: ${def.effectSummary}", style = MaterialTheme.typography.labelSmall, color = RpgColors.EmeraldLight)
                    Text("Tip: ${def.shelterAdvice}", style = MaterialTheme.typography.labelSmall, color = t.textMuted)
                }
            }
        }
    }
}

@Composable
fun DispatchesCodexView(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    val player = viewModel.session.player
    val received = WorldRegistry.letters().filter { it.id in player.receivedLetters }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (received.isEmpty()) {
            RpgPanelCard(modifier = Modifier.fillMaxWidth()) {
                Text("No dispatches received yet.", style = MaterialTheme.typography.bodySmall, color = t.textMuted)
            }
        } else {
            received.forEach { letter ->
                val unread = letter.id !in player.readLetters
                val accent = parseComposeColor(letter.accentHex)
                RpgPanelCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            viewModel.markLetterRead(letter.id)
                            inspector.show(
                                buildGenericInfoDetail(
                                    title = letter.title,
                                    subtitle = "From ${letter.sender} · ${letter.tone.label}",
                                    accentHex = letter.accentHex,
                                    monogram = "✉",
                                    paragraphs = letter.body,
                                ),
                            )
                        }
                        .testTag("dispatch_card_${letter.id}"),
                    elevated = unread,
                    accentBorder = unread,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = if (unread) Icons.Default.Mail else Icons.Default.MarkEmailRead,
                            contentDescription = if (unread) "Unread dispatch" else "Read dispatch",
                            tint = if (unread) accent else t.textMuted,
                            modifier = Modifier.size(18.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(letter.title, style = MaterialTheme.typography.titleSmall, color = if (unread) t.textTitle else t.textPrimary)
                            Text("From ${letter.sender} · ${letter.excerpt}", style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                        }
                        if (unread) {
                            RpgChipBadge("New", color = accent)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EraChronicleView(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
) {
    val t = LocalUiTokens.current
    val player = viewModel.session.player
    val entries = remember(uiState.revision) { buildEraChronicleEntries(viewModel.session) }
    val redTideStatus = getRedTideOutcome(player) ?: "Unresolved"

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Living World Aftermath summary card
        RpgPanelCard(modifier = Modifier.fillMaxWidth(), elevated = true, accentBorder = true) {
            Text("LIVING WORLD STATE", style = MaterialTheme.typography.labelSmall, color = RpgColors.Gold)
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Silverwind Bell: ${if (hasBellRestored(player)) "Restored — Rings Each Dusk" else "Still Beneath the Brook"}",
                style = MaterialTheme.typography.bodySmall,
                color = if (hasBellRestored(player)) RpgColors.EmeraldLight else t.textSecondary,
            )
            Text(
                text = "Eastern Wellspring: ${if (hasWellspringPurified(player)) "Purified & Blooming" else if ("wellspring_exposed" in player.worldAftermathTags) "Guarded by Town Watch" else "Unresolved"}",
                style = MaterialTheme.typography.bodySmall,
                color = if (hasWellspringPurified(player) || "wellspring_exposed" in player.worldAftermathTags) RpgColors.EmeraldLight else t.textSecondary,
            )
            Text(
                text = "Sunlit Harbor Watch: $redTideStatus",
                style = MaterialTheme.typography.bodySmall,
                color = t.textSecondary,
            )
        }

        entries.forEach { e ->
            val accent = parseComposeColor(e.accentHex)
            RpgPanelCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(e.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = accent)
                    RpgChipBadge(e.dayLabel, color = t.textSecondary)
                }
                Text(e.title, style = MaterialTheme.typography.titleSmall, color = t.textTitle, fontWeight = FontWeight.Bold)
                Text(e.detail, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
            }
        }
    }
}
