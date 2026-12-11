package com.example.ui.modals

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameUiSnapshot
import com.example.game.GameViewModel
import com.example.game.data.*
import com.example.game.world.BIOME_META
import com.example.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun QuestsAndBountiesTab(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
) {
    val t = LocalUiTokens.current
    val player = viewModel.session.player
    val quests = viewModel.session.quests

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Story Quests
        Text(t.formatTitle("Chronicle Quests"), style = MaterialTheme.typography.titleSmall, color = t.textTitle)
        quests.forEach { q ->
            val hint = QUEST_LOCATION_HINTS[q.id]
            val statusColor = when {
                q.stage >= 99 -> RpgColors.EmeraldLight
                q.stage > 0 -> RpgColors.Gold
                else -> t.textMuted
            }
            val statusLabel = when {
                q.stage >= 99 -> "Completed"
                q.stage > 0 -> "Active (Stage ${q.stage})"
                else -> "Undiscovered"
            }
            RpgPanelCard(modifier = Modifier.fillMaxWidth(), accentBorder = q.stage in 1..98) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(q.title, style = MaterialTheme.typography.titleSmall, color = t.textPrimary)
                    RpgChipBadge(statusLabel, color = statusColor)
                }
                Text("Patron: ${q.giver}${q.branch?.let { " · Branch: $it" } ?: ""}", style = MaterialTheme.typography.labelSmall, color = t.textMuted)
                Spacer(Modifier.height(4.dp))
                Text(q.objectives[q.stage] ?: q.summary, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                if (hint != null && q.stage < 99) {
                    Spacer(Modifier.height(4.dp))
                    Text("Location: ${if (q.stage == 0) hint.patronLocation else hint.destinationHint}", style = MaterialTheme.typography.bodySmall, color = t.accentText)
                }
            }
        }

        // Guild Bounty Board Contracts
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(t.formatTitle("Guild Bounties"), style = MaterialTheme.typography.titleSmall, color = t.textTitle)
            RpgOutlineButton(
                text = "Refresh Board",
                compact = true,
                onClick = { viewModel.refreshContracts() },
                modifier = Modifier.testTag("refresh_bounties_button"),
            )
        }
        player.contracts.forEach { c ->
            RpgPanelCard(modifier = Modifier.fillMaxWidth(), accentBorder = c.completed && !c.claimed) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(c.title, style = MaterialTheme.typography.titleSmall, color = t.textPrimary)
                        Text("${c.targetLabel}: ${c.progress}/${c.goal}", style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                        Text("Reward: ${c.rewardGold}g · +${c.rewardFame} Fame · +${c.rewardXp} ${getSkillDisplayName(c.rewardSkill)}", style = MaterialTheme.typography.labelSmall, color = RpgColors.Gold)
                    }
                    when {
                        c.claimed -> RpgChipBadge("Claimed", color = t.textDim)
                        c.completed -> RpgPrimaryButton(
                            text = "Claim",
                            compact = true,
                            accentColor = RpgColors.Emerald,
                            onClick = { viewModel.claimContract(c.id) },
                        )
                        else -> RpgChipBadge("${((c.progress.toFloat() / c.goal.coerceAtLeast(1)) * 100).roundToInt()}%", color = t.accentText)
                    }
                }
                Spacer(Modifier.height(6.dp))
                RpgProgressBar(progress = (c.progress.toFloat() / c.goal.coerceAtLeast(1)), color = if (c.completed) RpgColors.Emerald else t.accent)
            }
        }

        // Elite Quarries
        Text(t.formatTitle("Elite Frontier Quarries (${player.defeatedElites.size}/${ELITE_QUARRY_DEFS.size})"), style = MaterialTheme.typography.titleSmall, color = t.textTitle)
        ELITE_QUARRY_DEFS.forEach { eq ->
            val defeated = eq.id in player.defeatedElites
            RpgPanelCard(modifier = Modifier.fillMaxWidth(), accentBorder = defeated) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(eq.name, style = MaterialTheme.typography.titleSmall, color = if (defeated) RpgColors.EmeraldLight else RpgColors.Orange)
                        Text("${eq.title} · ${BIOME_META[eq.zoneId]?.name ?: eq.zoneId.wire}", style = MaterialTheme.typography.labelSmall, color = t.textMuted)
                    }
                    RpgChipBadge(if (defeated) "Slain" else "+${eq.fameReward} Fame", color = if (defeated) RpgColors.EmeraldLight else RpgColors.Gold)
                }
                Spacer(Modifier.height(3.dp))
                Text(eq.lore, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                Text("Sighting: ${eq.locationHint}", style = MaterialTheme.typography.labelSmall, color = t.accentText)
            }
        }
    }
}

@Composable
fun LoreAndCompendiumTab(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
) {
    val t = LocalUiTokens.current
    val player = viewModel.session.player
    var subTab by remember { mutableStateOf("chronicles") }

    val subTabs = listOf(
        "chronicles" to "Chronicles",
        "rumors" to "Rumors (${player.knownRumors.size})",
        "angler" to "Angler (${player.fishingStats.species.size}/${FISHING_COMPENDIUM_SPECIES.size})",
        "npcs" to "People",
        "realms" to "Realms",
        "handbook" to "Handbook",
    )

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            subTabs.forEach { (id, label) ->
                RpgTabPill(label = label, selected = subTab == id, onClick = { subTab = id })
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            when (subTab) {
                "chronicles" -> {
                    WORLD_CHRONICLE_ENTRIES.forEach { ch ->
                        val unlocked = ch.id in player.knownChronicles || ch.id == "chronicle_accord" || ch.id == "chronicle_crossroads"
                        RpgPanelCard(modifier = Modifier.fillMaxWidth(), accentBorder = unlocked) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${ch.chapter}: ${ch.title}", style = MaterialTheme.typography.titleSmall, color = t.textTitle)
                                Text(ch.era, style = MaterialTheme.typography.labelSmall, color = t.textMuted)
                            }
                            Spacer(Modifier.height(4.dp))
                            if (unlocked) {
                                ch.paragraphs.forEach { p ->
                                    Text(p, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                                    Spacer(Modifier.height(4.dp))
                                }
                            } else {
                                Text(ch.excerpt, style = MaterialTheme.typography.bodySmall, color = t.textDim)
                                Text("Speak with scholars, wardens, or explore the frontier to record this chapter.", style = MaterialTheme.typography.labelSmall, color = t.accentText)
                            }
                        }
                    }
                }
                "rumors" -> {
                    val known = RUMOR_ENTRIES.filter { it.id in player.knownRumors }
                    if (known.isEmpty()) {
                        RpgPanelCard(modifier = Modifier.fillMaxWidth()) {
                            Text("No rumors logged yet. Speak with Herald Rowan, guildmasters, and frontier scouts to gather leads.", style = MaterialTheme.typography.bodySmall, color = t.textMuted)
                        }
                    } else {
                        known.forEach { r ->
                            RpgPanelCard(modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(r.title, style = MaterialTheme.typography.titleSmall, color = t.textPrimary)
                                    RpgChipBadge(r.category.label, color = t.accentText)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(r.text, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                            }
                        }
                    }
                }
                "angler" -> {
                    val stats = player.fishingStats
                    RpgPanelCard(modifier = Modifier.fillMaxWidth(), accentBorder = true) {
                        Text("Angler Compendium", style = MaterialTheme.typography.titleSmall, color = t.textTitle)
                        Text(
                            "Total Landed: ${stats.totalCaught} · Species: ${stats.species.size}/${FISHING_COMPENDIUM_SPECIES.size} · Coffers: ${stats.coffersOpened} · Maps: ${stats.mapsFished}",
                            style = MaterialTheme.typography.bodySmall,
                            color = t.textSecondary,
                        )
                        Spacer(Modifier.height(8.dp))
                        FISHING_MILESTONES.forEach { ms ->
                            val claimed = ms.speciesGoal in stats.claimedMilestones
                            val ready = stats.species.size >= ms.speciesGoal && !claimed
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${ms.label} (${ms.speciesGoal} species)", style = MaterialTheme.typography.labelMedium, color = t.textPrimary)
                                    Text("${ms.rewardGold}g · +${ms.rewardFame} Fame · ${ms.rewardQty}x ${getItemDisplayName(ms.rewardItem)}", style = MaterialTheme.typography.labelSmall, color = RpgColors.Gold)
                                }
                                when {
                                    claimed -> RpgChipBadge("Claimed", color = t.textDim)
                                    ready -> RpgPrimaryButton(text = "Claim", compact = true, accentColor = RpgColors.Emerald, onClick = { viewModel.claimFishingMilestone(ms.speciesGoal) })
                                    else -> RpgChipBadge("${stats.species.size}/${ms.speciesGoal}", color = t.textMuted)
                                }
                            }
                        }
                    }
                    FISHING_COMPENDIUM_SPECIES.forEach { sp ->
                        val rec = stats.species[sp.templateId]
                        RpgPanelCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text(if (rec != null) sp.name else "??? Tier ${sp.tier} Species", style = MaterialTheme.typography.titleSmall, color = if (rec != null) RpgColors.MpBright else t.textDim)
                                    Text("Waters: ${sp.regions}", style = MaterialTheme.typography.bodySmall, color = t.textMuted)
                                }
                                if (rec != null) {
                                    Text("Caught ${rec.count} · Record ${rec.heaviestLb} lb", fontFamily = JetBrainsMonoFamily, fontSize = 11.sp, color = RpgColors.Gold)
                                } else {
                                    RpgChipBadge("Tier ${sp.tier}", color = t.textDim)
                                }
                            }
                        }
                    }
                }
                "npcs" -> {
                    NPC_DIRECTORY.forEach { entry ->
                        val met = entry.id in player.metNpcs
                        RpgPanelCard(modifier = Modifier.fillMaxWidth(), accentBorder = met, contentPadding = PaddingValues(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(entry.name, style = MaterialTheme.typography.titleSmall, color = t.textPrimary)
                                RpgChipBadge(entry.role, color = if (met) RpgColors.EmeraldLight else t.textMuted)
                            }
                            Text("${entry.location} (${BIOME_META[entry.zoneId]?.shortName ?: entry.zoneId.wire})", style = MaterialTheme.typography.labelSmall, color = t.accentText)
                            Text(entry.notes, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                        }
                    }
                }
                "realms" -> {
                    REALM_LORE_ENTRIES.forEach { realm ->
                        val visited = realm.id in player.discoveredRealms || realm.id == viewModel.session.currentZone
                        RpgPanelCard(modifier = Modifier.fillMaxWidth(), accentBorder = visited) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(realm.name, style = MaterialTheme.typography.titleSmall, color = parseComposeColor(BIOME_META[realm.id]?.colorHex))
                                RpgChipBadge(realm.danger, color = t.textSecondary)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(realm.description, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                            Spacer(Modifier.height(4.dp))
                            Text("Resources: ${realm.resources.joinToString(" · ")}", style = MaterialTheme.typography.labelSmall, color = RpgColors.EmeraldLight)
                            Text("Routes: ${realm.routes.joinToString(" | ")}", style = MaterialTheme.typography.labelSmall, color = t.textMuted)
                        }
                    }
                }
                "handbook" -> {
                    GAME_HANDBOOK_SECTIONS.forEach { sec ->
                        RpgPanelCard(modifier = Modifier.fillMaxWidth()) {
                            Text(sec.title, style = MaterialTheme.typography.titleSmall, color = t.textTitle)
                            Text(sec.summary, style = MaterialTheme.typography.bodySmall, color = t.textMuted)
                            Spacer(Modifier.height(6.dp))
                            sec.bullets.forEach { b ->
                                Text("• ${b.label}: ${b.detail}", style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                                Spacer(Modifier.height(3.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
