package com.example.ui.modals

import androidx.compose.foundation.clickable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameUiSnapshot
import com.example.game.GameViewModel
import com.example.game.data.*
import com.example.game.model.HeroicDeedCategory
import com.example.game.model.QuestCategory
import com.example.game.world.BIOME_META
import com.example.ui.canvas.CompendiumFishIllustrationCanvas
import com.example.ui.inspector.*
import com.example.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun QuestsAndBountiesTab(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    val player = viewModel.session.player
    val allQuests = viewModel.session.quests
    val mainSaga = allQuests.firstOrNull { it.category == QuestCategory.MAIN_STORY }
    val discoveredSideQuests = allQuests.filter { it.category == QuestCategory.SIDE_QUEST && it.stage > 0 }
    val activeSideQuests = discoveredSideQuests.filter { it.stage in 1..98 }
    val completedSideQuests = discoveredSideQuests.filter { it.stage >= 99 }
    val knownElites = ELITE_QUARRY_DEFS.filter {
        it.id in player.defeatedElites || it.kind in player.encounteredCreatures
    }
    var filterTab by remember { mutableStateOf("all") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Filter Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            RpgTabPill("All", filterTab == "all", { filterTab = "all" }, modifier = Modifier.testTag("quests_filter_all"))
            RpgTabPill("Main & Side (${discoveredSideQuests.size + if ((mainSaga?.stage ?: 0) > 0) 1 else 0})", filterTab == "quests", { filterTab = "quests" }, modifier = Modifier.testTag("quests_filter_story"))
            RpgTabPill("Bounties (${player.contracts.size})", filterTab == "bounties", { filterTab = "bounties" }, modifier = Modifier.testTag("quests_filter_bounties"))
            if (knownElites.isNotEmpty()) {
                RpgTabPill("Elites (${player.defeatedElites.size}/${knownElites.size})", filterTab == "elites", { filterTab = "elites" }, modifier = Modifier.testTag("quests_filter_elites"))
            }
        }

        // Dedicated Main Saga Banner (The Reforged Accord)
        if ((filterTab == "all" || filterTab == "quests") && mainSaga != null) {
            val sagaStarted = mainSaga.stage > 0
            val sagaDone = mainSaga.stage >= 99
            val actNum = if (sagaDone) 9 else mainSaga.stage.coerceIn(0, 9)
            val actTitle = mainSaga.actLabels[mainSaga.stage] ?: if (sagaDone) "Epilogue: Accord Reforged" else "Speak with Chronicler Orin"
            val hint = WorldRegistry.questLocationHint(mainSaga.id)
            val stageWaypoint = if (sagaStarted && !sagaDone) getQuestStageWaypoint(mainSaga) else null

            RpgPanelCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val dest = if (stageWaypoint != null) {
                            stageWaypoint.label ?: BIOME_META[stageWaypoint.zoneId]?.shortName ?: ""
                        } else {
                            hint?.destinationHint ?: "Valenford Town Hall"
                        }
                        inspector.show(
                            buildQuestDetail(
                                quest = mainSaga,
                                destinationHint = dest,
                                actions = if (stageWaypoint != null) {
                                    listOf(
                                        DetailAction("Pin on Map", isPrimary = true) { viewModel.pinQuestWaypoint(mainSaga) },
                                    )
                                } else emptyList(),
                            ),
                        )
                    },
                elevated = true,
                accentBorder = true,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "MAIN SAGA · ${mainSaga.title.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = RpgColors.Gold,
                        )
                        Text(
                            text = actTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = t.textTitle,
                        )
                    }
                    RpgChipBadge(
                        text = when {
                            sagaDone -> "Complete"
                            !sagaStarted -> "Prologue"
                            else -> "Act $actNum / 9"
                        },
                        color = if (sagaDone) RpgColors.EmeraldLight else RpgColors.Gold,
                    )
                }
                Spacer(Modifier.height(4.dp))
                RpgProgressBar(
                    progress = (actNum.toFloat() / 9f).coerceIn(0f, 1f),
                    color = if (sagaDone) RpgColors.Emerald else RpgColors.Gold,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (sagaStarted) (mainSaga.objectives[mainSaga.stage] ?: mainSaga.summary)
                    else "Visit Chronicler Orin inside Valenford Town Hall to begin the 9-Act saga spanning all six realms.",
                    style = MaterialTheme.typography.bodySmall,
                    color = t.textSecondary,
                )
                if (mainSaga.branch != null) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "Guild Alliance: ${mainSaga.branch}",
                        style = MaterialTheme.typography.labelSmall,
                        color = RpgColors.Cyan,
                    )
                }
                if (!sagaDone) {
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (stageWaypoint != null) {
                                "Next: ${stageWaypoint.label ?: BIOME_META[stageWaypoint.zoneId]?.shortName ?: ""}"
                            } else {
                                hint?.destinationHint ?: "Valenford Town Hall"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = t.accentText,
                            modifier = Modifier.weight(1f),
                        )
                        if (stageWaypoint != null) {
                            RpgOutlineButton(
                                text = "Pin on Map",
                                compact = true,
                                onClick = { viewModel.pinQuestWaypoint(mainSaga) },
                                modifier = Modifier.testTag("pin_main_saga_button"),
                            )
                        }
                    }
                }
            }
        }

        // Discovered Side Quests
        if (filterTab == "all" || filterTab == "quests") {
            Text(
                text = t.formatTitle("Lore Quests (${activeSideQuests.size} Active · ${completedSideQuests.size} Done)"),
                style = MaterialTheme.typography.titleSmall,
                color = t.textTitle,
            )
            if (discoveredSideQuests.isEmpty()) {
                RpgPanelCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No side quests acquired yet. Speak with townsfolk in Valenford — Torin, Lyra, Aldric, Bramwell, Fenna, Old Barnaby, Merrick — and realm wardens to uncover tasks.",
                        style = MaterialTheme.typography.bodySmall,
                        color = t.textMuted,
                    )
                }
            } else {
                val sortedSide = activeSideQuests + completedSideQuests
                sortedSide.forEach { q ->
                    val hint = WorldRegistry.questLocationHint(q.id)
                    val wp = if (q.stage in 1..98) getQuestStageWaypoint(q) else null
                    val statusColor = if (q.stage >= 99) RpgColors.EmeraldLight else RpgColors.Gold
                    val statusLabel = if (q.stage >= 99) "Completed" else "Stage ${q.stage}"
                    RpgPanelCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                inspector.show(
                                    buildQuestDetail(
                                        quest = q,
                                        destinationHint = hint?.destinationHint ?: wp?.label,
                                        actions = if (wp != null && q.stage < 99) {
                                            listOf(DetailAction("Pin on Map", isPrimary = true) { viewModel.pinQuestWaypoint(q) })
                                        } else emptyList(),
                                    ),
                                )
                            },
                        accentBorder = q.stage in 1..98,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(q.title, style = MaterialTheme.typography.titleSmall, color = t.textPrimary)
                                Text(
                                    text = "Patron: ${q.giver}${q.region?.let { r -> " · ${BIOME_META[r]?.shortName ?: r.wire}" } ?: ""}${q.branch?.let { " · $it" } ?: ""}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = t.textMuted,
                                )
                            }
                            RpgChipBadge(statusLabel, color = statusColor)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(q.objectives[q.stage] ?: q.summary, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                        if (q.stage in 1..98 && q.subGoal > 1 && q.stage == 1) {
                            Spacer(Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("Progress", style = MaterialTheme.typography.labelSmall, color = t.textMuted)
                                Text("${q.subProgress}/${q.subGoal}", style = MaterialTheme.typography.labelSmall, color = RpgColors.Gold)
                            }
                            RpgProgressBar(
                                progress = (q.subProgress.toFloat() / q.subGoal.coerceAtLeast(1)).coerceIn(0f, 1f),
                                color = RpgColors.Emerald,
                            )
                        }
                        if (q.stage < 99 && (hint != null || wp != null)) {
                            Spacer(Modifier.height(5.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = hint?.destinationHint ?: wp?.label ?: "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = t.accentText,
                                    modifier = Modifier.weight(1f),
                                )
                                if (wp != null) {
                                    RpgOutlineButton(
                                        text = "Pin",
                                        compact = true,
                                        onClick = { viewModel.pinQuestWaypoint(q) },
                                        modifier = Modifier.testTag("pin_quest_${q.id}"),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Guild Bounty Board Contracts
        if (filterTab == "all" || filterTab == "bounties") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = t.formatTitle("Guild Bounties (${player.contracts.size})"),
                    style = MaterialTheme.typography.titleSmall,
                    color = t.textTitle,
                )
                if (player.contracts.isNotEmpty()) {
                    RpgOutlineButton(
                        text = "Refresh Board",
                        compact = true,
                        onClick = { viewModel.refreshContracts() },
                        modifier = Modifier.testTag("refresh_bounties_button"),
                    )
                }
            }
            if (player.contracts.isEmpty()) {
                RpgPanelCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No guild bounties accepted yet. Visit the Guild Bounty Board in Valenford Square to pick up contracts.",
                        style = MaterialTheme.typography.bodySmall,
                        color = t.textMuted,
                    )
                }
            } else {
                player.contracts.forEach { c ->
                    RpgPanelCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                inspector.show(
                                    buildGenericInfoDetail(
                                        title = c.title,
                                        subtitle = "Guild Bounty Contract",
                                        accentHex = if (c.completed) "#34D399" else "#E5B94C",
                                        monogram = "📜",
                                        badges = listOf(
                                            DetailBadge(
                                                when {
                                                    c.claimed -> "Claimed"
                                                    c.completed -> "Ready to Claim"
                                                    else -> "In Progress (${c.progress}/${c.goal})"
                                                },
                                                if (c.completed) "#34D399" else "#38BDF8",
                                            ),
                                        ),
                                        paragraphs = listOf("Complete this guild contract to earn coin, renown, and discipline mastery."),
                                        sections = listOf(
                                            DetailSection(
                                                heading = "Contract Terms & Rewards",
                                                rows = listOf(
                                                    DetailRow("Target Objective", "${c.targetLabel}: ${c.progress} / ${c.goal}", DetailTone.ACCENT),
                                                    DetailRow("Gold Bounty", "${c.rewardGold}g", DetailTone.GOLD),
                                                    DetailRow("Fame Reward", "+${c.rewardFame} Fame", DetailTone.GOLD),
                                                    DetailRow("Skill Experience", "+${c.rewardXp} ${getSkillDisplayName(c.rewardSkill)} XP", DetailTone.POSITIVE),
                                                ),
                                            ),
                                        ),
                                        actions = buildList {
                                            if (c.completed && !c.claimed) {
                                                add(DetailAction("Claim Bounty", isPrimary = true, accentColorHex = "#10B981") { viewModel.claimContract(c.id) })
                                            } else if (c.isAwakenedHunt && !c.claimed && c.eliteId != null) {
                                                add(DetailAction("Awaken & Pin Quarry", isPrimary = true, accentColorHex = "#F43F5E") { viewModel.summonAwakenedEliteAction(c.eliteId) })
                                            }
                                        },
                                    ),
                                )
                            },
                        accentBorder = (c.completed && !c.claimed) || (c.isAwakenedHunt && !c.claimed),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = c.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (c.isAwakenedHunt) RpgColors.HpBright else t.textPrimary,
                                    )
                                    if (c.isAwakenedHunt) {
                                        RpgChipBadge("Awakened", color = RpgColors.HpBright)
                                    }
                                }
                                Text("${c.targetLabel}: ${c.progress}/${c.goal}", style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                                Text(
                                    text = "Reward: ${c.rewardGold}g · +${c.rewardFame} Fame · +${c.rewardXp} ${getSkillDisplayName(c.rewardSkill)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RpgColors.Gold,
                                )
                            }
                            when {
                                c.claimed -> RpgChipBadge("Claimed", color = t.textDim)
                                c.completed -> RpgPrimaryButton(
                                    text = "Claim",
                                    compact = true,
                                    accentColor = RpgColors.Emerald,
                                    onClick = { viewModel.claimContract(c.id) },
                                )
                                c.isAwakenedHunt && c.eliteId != null -> RpgOutlineButton(
                                    text = "Awaken",
                                    compact = true,
                                    onClick = { viewModel.summonAwakenedEliteAction(c.eliteId) },
                                    modifier = Modifier.testTag("awaken_bounty_${c.eliteId}"),
                                )
                                else -> RpgChipBadge("${((c.progress.toFloat() / c.goal.coerceAtLeast(1)) * 100).roundToInt()}%", color = t.accentText)
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        RpgProgressBar(
                            progress = (c.progress.toFloat() / c.goal.coerceAtLeast(1)),
                            color = if (c.completed) RpgColors.Emerald else if (c.isAwakenedHunt) RpgColors.HpBright else t.accent,
                        )
                    }
                }
            }
        }

        // Elite Quarries
        if ((filterTab == "all" || filterTab == "elites") && knownElites.isNotEmpty()) {
            Text(
                text = t.formatTitle("Elite Quarries (${player.defeatedElites.size} Slain)"),
                style = MaterialTheme.typography.titleSmall,
                color = t.textTitle,
            )
            knownElites.forEach { eq ->
                val defeated = eq.id in player.defeatedElites
                RpgPanelCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            inspector.show(
                                buildGenericInfoDetail(
                                    title = eq.name,
                                    subtitle = "${eq.title} · ${BIOME_META[eq.zoneId]?.name ?: eq.zoneId.wire}",
                                    accentHex = if (defeated) "#34D399" else "#FB923C",
                                    monogram = "☠",
                                    badges = listOf(
                                        DetailBadge(if (defeated) "Slain" else "Active Quarry", if (defeated) "#34D399" else "#FB923C"),
                                        DetailBadge("+${eq.fameReward} Fame", "#E5B94C"),
                                    ),
                                    paragraphs = listOf(eq.lore),
                                    sections = listOf(
                                        DetailSection(
                                            heading = "Quarry Hunting Dossier",
                                            rows = listOf(
                                                DetailRow("Hunting Grounds", BIOME_META[eq.zoneId]?.name ?: eq.zoneId.wire, DetailTone.ACCENT),
                                                DetailRow("Bounty Renown", "+${eq.fameReward} Fame", DetailTone.GOLD),
                                                DetailRow("Status", if (defeated) "Slain in combat" else "Prowling the realm", if (defeated) DetailTone.POSITIVE else DetailTone.DANGER),
                                            ),
                                        ),
                                    ),
                                ),
                            )
                        },
                    accentBorder = defeated,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(eq.name, style = MaterialTheme.typography.titleSmall, color = if (defeated) RpgColors.EmeraldLight else RpgColors.Orange)
                            Text("${eq.title} · ${BIOME_META[eq.zoneId]?.name ?: eq.zoneId.wire}", style = MaterialTheme.typography.labelSmall, color = t.textMuted)
                        }
                        RpgChipBadge(if (defeated) "Slain" else "+${eq.fameReward} Fame", color = if (defeated) RpgColors.EmeraldLight else RpgColors.Gold)
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(eq.lore, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                }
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
    val inspector = LocalInspectorController.current
    val player = viewModel.session.player
    var subTab by remember { mutableStateOf(if (uiState.claimableDeedsCount > 0) "deeds" else "chronicles") }
    var deedCatFilter by remember { mutableStateOf<HeroicDeedCategory?>(null) }

    val discoveredChronicles = WorldRegistry.chronicles().filter { it.id in player.knownChronicles }
    val knownRumors = WorldRegistry.rumors().filter { it.id in player.knownRumors }
    val allBooks = WorldRegistry.books()
    val readBooks = allBooks.values.filter { it.id in player.readLoreBooks }
    val metPeople = WorldRegistry.npcDirectory().filter { it.id in player.metNpcs }
    val knownRealms = WorldRegistry.realms().filter { it.id in player.discoveredRealms }

    val subTabs = listOf(
        "mysteries" to "Mysteries (${uiState.solvedMysteriesCount}/${MYSTERY_DEFINITIONS.size})${if (uiState.readyMysteriesCount > 0) " ★" else ""}",
        "era" to "Era",
        "anomalies" to "Skies (${player.discoveredAnomalies.size}/${WORLD_ANOMALY_DEFS.size})",
        "bestiary" to "Bestiary (${player.encounteredCreatures.size})",
        "dispatches" to "Letters (${player.receivedLetters.size})${if (uiState.unreadLettersCount > 0) " •" else ""}",
        "chronicles" to "Chronicles (${1 + discoveredChronicles.size})",
        "deeds" to "Deeds (${uiState.claimedDeeds.size}/${HEROIC_DEEDS.size})${if (uiState.claimableDeedsCount > 0) " ★" else ""}",
        "books" to "Books (${readBooks.size}/${allBooks.size})",
        "rumors" to "Rumors (${knownRumors.size})",
        "angler" to "Angler (${player.fishingStats.species.size})",
        "npcs" to "People (${metPeople.size})",
        "realms" to "Realms (${knownRealms.size})",
    )

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            subTabs.forEach { (id, label) ->
                RpgTabPill(
                    label = label,
                    selected = subTab == id,
                    onClick = { subTab = id },
                    modifier = Modifier.testTag("lore_subtab_$id"),
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            when (subTab) {
                "mysteries" -> MysteriesCodexView(viewModel, uiState)
                "bestiary" -> BestiaryCodexView(viewModel, uiState)
                "anomalies" -> AnomaliesCodexView(viewModel, uiState)
                "dispatches" -> DispatchesCodexView(viewModel, uiState)
                "era" -> EraChronicleView(viewModel, uiState)
                "deeds" -> {
                    val deedsList = remember(uiState.revision) { evaluateHeroicDeeds(viewModel.session) }
                    val mastery = remember(uiState.revision) { computeHeroicDeedMasteryBonuses(player) }
                    val filteredDeeds = remember(deedsList, deedCatFilter) {
                        deedsList
                            .filter { deedCatFilter == null || it.def.category == deedCatFilter }
                            .sortedWith(
                                compareBy<com.example.game.model.HeroicDeedProgressEntry>(
                                    { if (it.completed && !it.claimed) 0 else if (!it.claimed) 1 else 2 },
                                    { -((it.progress.toDouble() / it.def.goal.coerceAtLeast(1))) },
                                ),
                            )
                    }

                    // Passive Mastery Summary Card
                    RpgPanelCard(
                        modifier = Modifier.fillMaxWidth(),
                        elevated = true,
                        accentBorder = true,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Grandmaster Deeds Ledger", style = MaterialTheme.typography.titleSmall, color = t.textTitle)
                            RpgChipBadge("${uiState.claimedDeeds.size} / ${HEROIC_DEEDS.size} Claimed", RpgColors.Gold)
                        }
                        Spacer(Modifier.height(4.dp))
                        RpgProgressBar(
                            progress = (uiState.claimedDeeds.size.toFloat() / HEROIC_DEEDS.size.coerceAtLeast(1)).coerceIn(0f, 1f),
                            color = RpgColors.Gold,
                        )
                        Spacer(Modifier.height(6.dp))
                        val perkParts = buildList {
                            if (mastery.bonusMaxHp > 0.0) add("+${mastery.bonusMaxHp.roundToInt()} HP")
                            if (mastery.bonusMaxMp > 0.0) add("+${mastery.bonusMaxMp.roundToInt()} MP")
                            if (mastery.bonusMaxStamina > 0.0) add("+${mastery.bonusMaxStamina.roundToInt()} Stam")
                            if (mastery.bonusDamagePct > 0.0) add("+${(mastery.bonusDamagePct * 100).roundToInt()}% DMG")
                            if (mastery.bonusArmor > 0.0) add("+${mastery.bonusArmor.roundToInt()} Armor")
                            if (mastery.bonusGatherYieldPct > 0.0) add("+${(mastery.bonusGatherYieldPct * 100).roundToInt()}% Gather")
                            if (mastery.bonusCraftQualityPct > 0.0) add("+${(mastery.bonusCraftQualityPct * 100).roundToInt()}% Craft")
                            if (mastery.bonusTradeDiscountPct > 0.0) add("+${(mastery.bonusTradeDiscountPct * 100).roundToInt()}% Trade")
                        }
                        Text(
                            text = if (perkParts.isEmpty()) {
                                "Claim completed Heroic Deeds and mount Boss Trophies to accumulate permanent hero mastery bonuses."
                            } else {
                                "Active Passive Bonuses: ${perkParts.joinToString(" · ")}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (perkParts.isEmpty()) t.textMuted else RpgColors.EmeraldLight,
                        )
                    }

                    // Category filter bar
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        RpgTabPill(
                            label = "All (${HEROIC_DEEDS.size})",
                            selected = deedCatFilter == null,
                            onClick = { deedCatFilter = null },
                            modifier = Modifier.testTag("deeds_cat_all"),
                        )
                        HeroicDeedCategory.entries.forEach { cat ->
                            val countInCat = deedsList.count { it.def.category == cat && it.claimed }
                            val totalInCat = deedsList.count { it.def.category == cat }
                            RpgTabPill(
                                label = "${cat.label} ($countInCat/$totalInCat)",
                                selected = deedCatFilter == cat,
                                onClick = { deedCatFilter = cat },
                                modifier = Modifier.testTag("deeds_cat_${cat.wire}"),
                            )
                        }
                    }

                    filteredDeeds.forEach { entry ->
                        val def = entry.def
                        val accentCol = parseComposeColor(def.accentHex, RpgColors.Gold)
                        RpgPanelCard(
                            modifier = Modifier.fillMaxWidth(),
                            accentBorder = entry.completed && !entry.claimed,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = def.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (entry.claimed) RpgColors.EmeraldLight else if (entry.completed) RpgColors.Gold else t.textPrimary,
                                    )
                                    Text(def.description, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                                    Text(
                                        text = "Perk: ${def.perkSummary} · +${def.rewardGold}g · +${def.rewardFame} Fame",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accentCol,
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                when {
                                    entry.claimed -> RpgChipBadge("Claimed", RpgColors.EmeraldLight)
                                    entry.completed -> RpgPrimaryButton(
                                        text = "Claim",
                                        compact = true,
                                        accentColor = RpgColors.Emerald,
                                        onClick = { viewModel.claimHeroicDeedAction(def.id) },
                                        modifier = Modifier.testTag("claim_deed_${def.id}"),
                                    )
                                    else -> RpgChipBadge("${entry.progress}/${def.goal}", t.accentText)
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            RpgProgressBar(
                                progress = (entry.progress.toFloat() / def.goal.coerceAtLeast(1)).coerceIn(0f, 1f),
                                color = if (entry.claimed) RpgColors.Emerald else if (entry.completed) RpgColors.Gold else accentCol,
                            )
                        }
                    }
                }

                "chronicles" -> {
                    // Opening Intro Lore (the only entry recorded at the start of a new journey)
                    RpgPanelCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                inspector.show(
                                    buildGenericInfoDetail(
                                        title = "Prologue: ${OPENING_VALENFORD_INTRO.heading}",
                                        subtitle = "Opening Chronicle · Valenford",
                                        accentHex = "#E5B94C",
                                        monogram = "📖",
                                        paragraphs = OPENING_VALENFORD_INTRO.paragraphs,
                                    ),
                                )
                            },
                        accentBorder = true,
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Prologue: ${OPENING_VALENFORD_INTRO.heading}", style = MaterialTheme.typography.titleSmall, color = t.textTitle)
                            Text("Opening Lore", style = MaterialTheme.typography.labelSmall, color = t.accentText)
                        }
                        Spacer(Modifier.height(6.dp))
                        OPENING_VALENFORD_INTRO.paragraphs.forEach { p ->
                            Text(p, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                            Spacer(Modifier.height(4.dp))
                        }
                    }

                    if (discoveredChronicles.isEmpty()) {
                        RpgPanelCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Additional chronicle chapters will be recorded here as you speak with scholars, wardens, and explore the realms.",
                                style = MaterialTheme.typography.bodySmall,
                                color = t.textMuted,
                            )
                        }
                    } else {
                        discoveredChronicles.forEach { ch ->
                            RpgPanelCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        inspector.show(
                                            buildGenericInfoDetail(
                                                title = "${ch.chapter}: ${ch.title}",
                                                subtitle = "World Chronicle · ${ch.era}",
                                                accentHex = "#E5B94C",
                                                monogram = "📖",
                                                paragraphs = ch.paragraphs,
                                            ),
                                        )
                                    },
                                accentBorder = true,
                            ) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${ch.chapter}: ${ch.title}", style = MaterialTheme.typography.titleSmall, color = t.textTitle)
                                    Text(ch.era, style = MaterialTheme.typography.labelSmall, color = t.textMuted)
                                }
                                Spacer(Modifier.height(4.dp))
                                ch.paragraphs.forEach { p ->
                                    Text(p, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                                    Spacer(Modifier.height(4.dp))
                                }
                            }
                        }
                    }
                }

                "books" -> {
                    if (readBooks.isEmpty()) {
                        RpgPanelCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "No town books or records read yet. Inspect bookshelves and lore lecterns inside Valenford's guildhalls, tavern, and cottages to archive them here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = t.textMuted,
                            )
                        }
                    } else {
                        readBooks.forEach { bk ->
                            RpgPanelCard(modifier = Modifier.fillMaxWidth(), accentBorder = true) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(bk.title, style = MaterialTheme.typography.titleSmall, color = t.textPrimary)
                                        Text("By ${bk.author} · ${bk.location}", style = MaterialTheme.typography.labelSmall, color = t.accentText)
                                    }
                                    RpgOutlineButton(
                                        text = "Read",
                                        compact = true,
                                        onClick = { viewModel.openLoreBookById(bk.id) },
                                        modifier = Modifier.testTag("reread_book_${bk.id}"),
                                    )
                                }
                            }
                        }
                    }
                }

                "rumors" -> {
                    if (knownRumors.isEmpty()) {
                        RpgPanelCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "No rumors recorded yet. Speak with townsfolk, guildmasters, and frontier scouts to gather leads.",
                                style = MaterialTheme.typography.bodySmall,
                                color = t.textMuted,
                            )
                        }
                    } else {
                        knownRumors.forEach { r ->
                            RpgPanelCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        inspector.show(
                                            buildGenericInfoDetail(
                                                title = r.title,
                                                subtitle = "Recorded Rumor · ${r.category.label}",
                                                accentHex = "#38BDF8",
                                                monogram = "💬",
                                                badges = listOf(DetailBadge(r.category.label, "#38BDF8")),
                                                paragraphs = listOf(r.text),
                                            ),
                                        )
                                    },
                            ) {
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
                    var selectedTier by remember { mutableIntStateOf(0) } // 0 = All, 1..5 = Tier
                    val caughtSpecies = FISHING_COMPENDIUM_SPECIES.filter { stats.species.containsKey(it.templateId) }
                    val filteredCaught = if (selectedTier == 0) caughtSpecies else caughtSpecies.filter { it.tier == selectedTier }

                    if (stats.totalCaught == 0 && caughtSpecies.isEmpty() && stats.trashCaught == 0 && stats.coffersOpened == 0) {
                        RpgPanelCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "No catches logged yet. Cast a line near streams, lakes, or coastal waters to record fish species, sunken finds, and trophy weights here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = t.textMuted,
                            )
                        }
                    } else {
                        RpgPanelCard(modifier = Modifier.fillMaxWidth(), accentBorder = true) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("Angler's Compendium", style = MaterialTheme.typography.titleSmall, color = t.textTitle)
                                RpgChipBadge("${stats.species.size} / ${FISHING_COMPENDIUM_SPECIES.size} Species", color = RpgColors.MpBright)
                            }
                            Spacer(Modifier.height(4.dp))
                            RpgProgressBar(
                                progress = (stats.species.size.toFloat() / FISHING_COMPENDIUM_SPECIES.size.coerceAtLeast(1)).coerceIn(0f, 1f),
                                color = RpgColors.MpBright,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Fish Landed: ${stats.totalCaught} · Coffers: ${stats.coffersOpened} · Maps: ${stats.mapsFished} · Scrolls: ${stats.loreScrollsFound}",
                                style = MaterialTheme.typography.bodySmall,
                                color = t.textSecondary,
                            )
                            Text(
                                text = "Trash Snagged: ${stats.trashCaught} · Salvaged: ${stats.trashSalvaged} · Haunted Catches: ${stats.cursedCaught}",
                                style = MaterialTheme.typography.labelSmall,
                                color = t.textMuted,
                            )

                            val unlockedMilestones = FISHING_MILESTONES.filter {
                                stats.species.size >= it.speciesGoal || it.speciesGoal in stats.claimedMilestones
                            }
                            if (unlockedMilestones.isNotEmpty()) {
                                Spacer(Modifier.height(8.dp))
                                unlockedMilestones.forEach { ms ->
                                    val claimed = ms.speciesGoal in stats.claimedMilestones
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${ms.label} (${ms.speciesGoal} species)", style = MaterialTheme.typography.labelMedium, color = t.textPrimary)
                                            Text(
                                                text = "${ms.rewardGold}g · +${ms.rewardFame} Fame · ${ms.rewardQty}x ${getItemDisplayName(ms.rewardItem)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = RpgColors.Gold,
                                            )
                                        }
                                        if (claimed) {
                                            RpgChipBadge("Claimed", color = t.textDim)
                                        } else {
                                            RpgPrimaryButton(
                                                text = "Claim",
                                                compact = true,
                                                accentColor = RpgColors.Emerald,
                                                onClick = { viewModel.claimFishingMilestone(ms.speciesGoal) },
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Tier filter bar (All / Tier I..V with discovered count)
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            RpgTabPill(
                                label = "All (${caughtSpecies.size}/${FISHING_COMPENDIUM_SPECIES.size})",
                                selected = selectedTier == 0,
                                onClick = { selectedTier = 0 },
                            )
                            for (tier in 1..5) {
                                val tierTotal = FISHING_COMPENDIUM_SPECIES.count { it.tier == tier }
                                val tierCaught = caughtSpecies.count { it.tier == tier }
                                val tierLabel = when (tier) {
                                    1 -> "I Common"
                                    2 -> "II Wild"
                                    3 -> "III Rare"
                                    4 -> "IV Mythic"
                                    else -> "V Apex"
                                }
                                RpgTabPill(
                                    label = "$tierLabel ($tierCaught/$tierTotal)",
                                    selected = selectedTier == tier,
                                    onClick = { selectedTier = tier },
                                )
                            }
                        }

                        if (filteredCaught.isEmpty()) {
                            RpgPanelCard(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "No catches recorded in this tier yet. Upgrade your rod, wear angler gear, and try specialized lures to discover new species.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = t.textMuted,
                                )
                            }
                        } else {
                            filteredCaught.forEach { sp ->
                                val rec = stats.species[sp.templateId] ?: return@forEach
                                val tierColor = when (sp.tier) {
                                    5 -> RpgColors.Gold
                                    4 -> RpgColors.Violet
                                    3 -> RpgColors.MpBright
                                    2 -> RpgColors.EmeraldLight
                                    else -> t.accentText
                                }
                                RpgPanelCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            inspector.show(buildFishSpeciesDetail(sp, rec))
                                        },
                                    accentBorder = sp.tier >= 4,
                                    contentPadding = PaddingValues(10.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        Box(modifier = Modifier.size(width = 72.dp, height = 58.dp)) {
                                            CompendiumFishIllustrationCanvas(species = sp)
                                        }
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Text(sp.name, style = MaterialTheme.typography.titleSmall, color = tierColor)
                                                RpgChipBadge("Tier ${sp.tier}", color = tierColor)
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                RpgChipBadge(sp.family.label, color = parseComposeColor(sp.family.colorHex))
                                                Text(
                                                    text = "Caught ${rec.count} · Best ${rec.heaviestLb} lb",
                                                    fontFamily = JetBrainsMonoFamily,
                                                    fontSize = 11.sp,
                                                    color = RpgColors.Gold,
                                                )
                                            }
                                            Text(
                                                text = "Waters: ${sp.regions} · Peak: ${sp.activeWindowLabel}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = t.textSecondary,
                                            )
                                            Text(
                                                text = "Preferred Lure: ${sp.recommendedLure}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = RpgColors.EmeraldLight,
                                            )
                                            if (sp.loreNote.isNotBlank()) {
                                                Text(sp.loreNote, style = MaterialTheme.typography.bodySmall, color = t.textMuted)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "npcs" -> {
                    if (metPeople.isEmpty()) {
                        RpgPanelCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "You haven't met anyone yet. Speak with townsfolk and travelers to record them in your journal.",
                                style = MaterialTheme.typography.bodySmall,
                                color = t.textMuted,
                            )
                        }
                    } else {
                        metPeople.forEach { entry ->
                            RpgPanelCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        inspector.show(
                                            buildGenericInfoDetail(
                                                title = entry.name,
                                                subtitle = "${entry.role} · ${entry.location}",
                                                accentHex = "#34D399",
                                                monogram = entry.name.take(2).uppercase(),
                                                badges = listOf(
                                                    DetailBadge(entry.role, "#34D399"),
                                                    DetailBadge(BIOME_META[entry.zoneId]?.name ?: entry.zoneId.wire, "#67E8F9"),
                                                ),
                                                paragraphs = listOf(entry.notes),
                                                sections = listOf(
                                                    DetailSection(
                                                        heading = "Directory Entry",
                                                        rows = listOf(
                                                            DetailRow("Residence / Post", "${entry.location} (${BIOME_META[entry.zoneId]?.name ?: entry.zoneId.wire})", DetailTone.ACCENT),
                                                            DetailRow("Vocation / Role", entry.role, DetailTone.POSITIVE),
                                                        ),
                                                    ),
                                                ),
                                            ),
                                        )
                                    },
                                accentBorder = true,
                                contentPadding = PaddingValues(10.dp),
                            ) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(entry.name, style = MaterialTheme.typography.titleSmall, color = t.textPrimary)
                                    RpgChipBadge(entry.role, color = RpgColors.EmeraldLight)
                                }
                                Text(
                                    text = "${entry.location} (${BIOME_META[entry.zoneId]?.shortName ?: entry.zoneId.wire})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = t.accentText,
                                )
                                Text(entry.notes, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                            }
                        }
                    }
                }

                "realms" -> {
                    if (knownRealms.isEmpty()) {
                        RpgPanelCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "No realm notes recorded yet. Speak with scouts or venture beyond the gates to chronicle the lands.",
                                style = MaterialTheme.typography.bodySmall,
                                color = t.textMuted,
                            )
                        }
                    } else {
                        knownRealms.forEach { realm ->
                            val climate = getBiomeClimateProfile(realm.id)
                            val weatherSummary = getBiomeWeatherBreakdown(realm.id).joinToString(" · ") { (w, pct) ->
                                "${getBiomeWeatherMeta(realm.id, w).label} ($pct%)"
                            }
                            val minorSites = viewModel.session.world[realm.id]?.buildings?.filter { it.isMinorSite }.orEmpty()
                            val discoveredSites = minorSites.filter { it.discovered || it.id in player.discoveredStructures }
                            RpgPanelCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        inspector.show(
                                            buildGenericInfoDetail(
                                                title = realm.name,
                                                subtitle = "Realm Gazetteer · ${realm.danger}",
                                                accentHex = BIOME_META[realm.id]?.colorHex,
                                                monogram = realm.name.take(2).uppercase(),
                                                badges = listOf(
                                                    DetailBadge(realm.danger, "#FB923C"),
                                                    DetailBadge(climate.climateLabel, "#67E8F9"),
                                                ),
                                                paragraphs = listOf(realm.description),
                                                sections = listOf(
                                                    DetailSection(
                                                        heading = "Ecology, Climate & Routes",
                                                        rows = listOf(
                                                            DetailRow("Climate & Weather Odds", "${climate.climateLabel}: $weatherSummary", DetailTone.ACCENT),
                                                            DetailRow("Primary Resources", realm.resources.joinToString(", "), DetailTone.POSITIVE),
                                                            DetailRow("Border Routes", realm.routes.joinToString(" | "), DetailTone.NEUTRAL),
                                                            DetailRow(
                                                                "Minor Ruins & Huts",
                                                                if (minorSites.isEmpty()) "None"
                                                                else "${discoveredSites.size}/${minorSites.size} charted" +
                                                                    if (discoveredSites.isNotEmpty()) ": ${discoveredSites.joinToString(", ") { it.name }}" else "",
                                                                DetailTone.GOLD,
                                                            ),
                                                        ),
                                                    ),
                                                ),
                                            ),
                                        )
                                    },
                                accentBorder = true,
                            ) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(realm.name, style = MaterialTheme.typography.titleSmall, color = parseComposeColor(BIOME_META[realm.id]?.colorHex))
                                    RpgChipBadge(realm.danger, color = t.textSecondary)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(realm.description, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                                Spacer(Modifier.height(4.dp))
                                Text("Climate (${climate.climateLabel}): $weatherSummary", style = MaterialTheme.typography.labelSmall, color = RpgColors.Cyan)
                                Text("Resources: ${realm.resources.joinToString(" · ")}", style = MaterialTheme.typography.labelSmall, color = RpgColors.EmeraldLight)
                                Text("Routes: ${realm.routes.joinToString(" | ")}", style = MaterialTheme.typography.labelSmall, color = t.textMuted)
                                if (minorSites.isNotEmpty()) {
                                    Text(
                                        text = "Minor Ruins & Huts (${discoveredSites.size}/${minorSites.size}): " +
                                            if (discoveredSites.isEmpty()) "Follow rumors or sweep Spyglass to chart."
                                            else discoveredSites.joinToString(", ") { it.name },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = RpgColors.Gold,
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
