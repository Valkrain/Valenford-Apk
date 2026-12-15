package com.example.ui.modals

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import com.example.game.ActiveModal
import com.example.game.CharacterTab
import com.example.game.GameUiSnapshot
import com.example.game.GameViewModel
import com.example.game.data.*
import com.example.game.model.*
import com.example.ui.inspector.*
import com.example.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun CharacterPanelModal(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
    onClose: () -> Unit,
) {
    val t = LocalUiTokens.current
    val player = viewModel.session.player

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(t.bgCanvas.copy(alpha = 0.78f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 780.dp)
                .fillMaxSize()
                .rpgThemedSurface(
                    tokens = t,
                    baseColor = t.modalBg,
                    borderColor = t.borderStrong,
                    kind = ThemedSurfaceKind.MODAL,
                    cornerRadius = t.radiusLg,
                    borderWidth = 1.5.dp,
                    accented = true,
                ),
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(t.bgSurface)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = t.formatTitle("${player.appearance.name} · Character Ledger"),
                        style = MaterialTheme.typography.titleMedium,
                        color = t.textTitle,
                    )
                    Text(
                        text = "${normalizeOriginToCurrent(player.appearance.origin).wire} · ${uiState.gold}g · ${uiState.carryWeightLb}/${uiState.maxCarryWeightLb} lb (${uiState.encumbrance.label})",
                        style = MaterialTheme.typography.bodySmall,
                        color = t.textMuted,
                    )
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(48.dp).testTag("close_character_modal"),
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close Character Ledger", tint = t.textPrimary)
                }
            }

            // Tab Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(t.bgCanvas)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                CharacterTab.entries.forEach { tab ->
                    val badge = when (tab) {
                        CharacterTab.PACK -> "${player.inventory.size}"
                        CharacterTab.COMPANIONS -> "${player.companions.size}"
                        CharacterTab.SPELLS -> "${player.knownSpells.size}/${SPELLS.size}"
                        CharacterTab.QUESTS -> "${viewModel.session.quests.count { it.stage in 1..98 }}"
                        CharacterTab.LORE -> if (uiState.claimableDeedsCount > 0) "${uiState.claimableDeedsCount}!" else null
                        else -> null
                    }
                    RpgTabPill(
                        label = tab.label,
                        badge = badge,
                        selected = uiState.characterTab == tab,
                        onClick = { viewModel.setCharacterTab(tab) },
                        modifier = Modifier.testTag("char_tab_${tab.name.lowercase()}"),
                    )
                }
            }

            // Tab Body
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(12.dp),
            ) {
                when (uiState.characterTab) {
                    CharacterTab.STATS -> StatsAndSkillsTab(viewModel, uiState)
                    CharacterTab.GEAR -> GearPaperdollTab(viewModel, uiState)
                    CharacterTab.PACK -> InventoryPackTab(viewModel, uiState)
                    CharacterTab.QUESTS -> QuestsAndBountiesTab(viewModel, uiState)
                    CharacterTab.COMPANIONS -> CompanionsAndBestiaryTab(viewModel, uiState)
                    CharacterTab.SPELLS -> SpellsGrimoireTab(viewModel, uiState)
                    CharacterTab.LORE -> LoreAndCompendiumTab(viewModel, uiState)
                }
            }
        }
    }
}

@Composable
private fun StatsAndSkillsTab(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    val player = viewModel.session.player
    val fameInfo = remember(uiState.fame) { getFameInfo(uiState.fame) }
    val repInfo = remember(uiState.reputation) { getReputationTitle(uiState.reputation) }
    val civicPerks = remember(uiState.reputation) { getCivicReputationPerks(uiState.reputation) }
    val totalArmor = player.equipment.values.sumOf { ((it.armor ?: 0) * getItemEffectiveMultiplier(it)).roundToInt() }
    val totalMagic = player.equipment.values.sumOf { ((it.magicBonus ?: 0) * getItemEffectiveMultiplier(it)).roundToInt() }
    val wepRange = getItemDamageRange(player.equipment[EquipSlot.WEAPON])
    var selectedCategory by remember { mutableStateOf<SkillCategory?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Overview Stats Row
        RpgPanelCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    inspector.show(
                        buildGenericInfoDetail(
                            title = "${player.appearance.name} · Combat & Renown",
                            subtitle = civicPerks.civicTitle?.let { "$it · ${fameInfo.label}" } ?: "${fameInfo.label} · ${repInfo.label}",
                            accentHex = fameInfo.colorHex,
                            monogram = "⚔",
                            badges = buildList {
                                add(DetailBadge("Fame ${uiState.fame}", fameInfo.colorHex))
                                add(DetailBadge("${repInfo.label} (${if (uiState.reputation > 0) "+" else ""}${uiState.reputation})", repInfo.colorHex))
                                civicPerks.civicTitle?.let { add(DetailBadge(it, "#34D399")) }
                            },
                            paragraphs = listOf(
                                "Your standing across the frontier realms reflects deeds, slain bosses, crafted masterpieces, and completed guild contracts.",
                            ),
                            sections = listOf(
                                DetailSection(
                                    heading = "Vitals & Combat Totals",
                                    rows = listOf(
                                        DetailRow("Health / Mana / Stamina", "${uiState.hp.roundToInt()}/${uiState.maxHp.roundToInt()} HP · ${uiState.mp.roundToInt()}/${uiState.maxMp.roundToInt()} MP · ${uiState.stamina.roundToInt()}/${uiState.maxStamina.roundToInt()} Stam", DetailTone.POSITIVE),
                                        DetailRow("Mainhand Weapon Damage", "${wepRange.first} – ${wepRange.second}", DetailTone.WARNING),
                                        DetailRow("Total Armor Defense", "$totalArmor", DetailTone.POSITIVE),
                                        DetailRow("Arcane Focus Bonus", "+$totalMagic", DetailTone.MAGIC),
                                        DetailRow("Career Tallies", "${player.kills} Foes Slain · ${player.itemsForged} Items Forged · ${player.totalPickpockets} Pickpockets · ${player.totalHeists} Heists", DetailTone.GOLD),
                                        DetailRow("Watch Bounty", if (uiState.bountyGold > 0) "${uiState.bountyGold}g Active Bounty (${uiState.stolenItemCount} Stolen in Pack)" else "No Active Watch Bounty", if (uiState.bountyGold > 0) DetailTone.DANGER else DetailTone.POSITIVE),
                                        DetailRow("Next Fame Rank", fameInfo.nextTierLabel?.let { "$it at ${fameInfo.nextTierMin} Fame" } ?: "Highest Renown Tier Reached", DetailTone.ACCENT),
                                    ),
                                ),
                                DetailSection(
                                    heading = "Valenford Civic Charter Perks",
                                    rows = listOf(
                                        DetailRow("Civic Rank", civicPerks.civicTitle ?: if (uiState.reputation < 0) "Wanted / Low Standing (${computeCivicRestitutionFine(uiState.reputation)}g Fine)" else "Citizen (+10 Rep for Friend of the Watch)", if (uiState.reputation < 0) DetailTone.DANGER else DetailTone.GOLD),
                                        DetailRow("Market Pricing", civicPerks.summaryLine, if (civicPerks.buyPriceModifier <= 0.0) DetailTone.POSITIVE else DetailTone.DANGER),
                                        DetailRow("Tavern & Outpost Lodging", if (civicPerks.freeInnStays) "Complimentary Stays Unlocked" else "15g Tavern / 10g Outpost (Free at +10 Rep)", if (civicPerks.freeInnStays) DetailTone.POSITIVE else DetailTone.NEUTRAL),
                                        DetailRow("Minstrel Ballads", if (civicPerks.freeMinstrelSongs) "Complimentary Ballads Unlocked" else "12g Tip (Free at +40 Rep)", if (civicPerks.freeMinstrelSongs) DetailTone.POSITIVE else DetailTone.NEUTRAL),
                                    ),
                                ),
                            ),
                        ),
                    )
                },
            accentBorder = true,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(fameInfo.label, style = MaterialTheme.typography.titleSmall, color = parseComposeColor(fameInfo.colorHex))
                    Text("Fame ${uiState.fame} · ${fameInfo.nextTierLabel?.let { "Next: $it (${fameInfo.nextTierMin})" } ?: "Max Tier"}", style = MaterialTheme.typography.bodySmall, color = t.textMuted)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (uiState.bountyGold > 0) {
                        RpgChipBadge(
                            text = "Bounty ${uiState.bountyGold}g",
                            color = RpgColors.HpBright,
                        )
                    }
                    RpgChipBadge(
                        text = "${repInfo.label} (${if (uiState.reputation > 0) "+" else ""}${uiState.reputation})",
                        color = parseComposeColor(repInfo.colorHex),
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = civicPerks.civicTitle?.let { "$it · ${civicPerks.summaryLine}" }
                    ?: if (uiState.reputation <= -10) "Low Standing (${computeCivicRestitutionFine(uiState.reputation)}g Watch Restitution) · ${civicPerks.summaryLine}"
                    else civicPerks.summaryLine,
                style = MaterialTheme.typography.bodySmall,
                color = when {
                    civicPerks.civicTitle != null -> RpgColors.EmeraldLight
                    uiState.reputation <= -10 -> RpgColors.HpBright
                    else -> t.textMuted
                },
            )
            Spacer(Modifier.height(6.dp))
            RpgProgressBar(progress = fameInfo.tierProgress.toFloat(), color = parseComposeColor(fameInfo.colorHex))
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatTile("HP", "${uiState.hp.roundToInt()}/${uiState.maxHp.roundToInt()}", RpgColors.HpBright, Modifier.weight(1f))
                StatTile("MP", "${uiState.mp.roundToInt()}/${uiState.maxMp.roundToInt()}", RpgColors.MpBright, Modifier.weight(1f))
                StatTile("Stam", "${uiState.stamina.roundToInt()}/${uiState.maxStamina.roundToInt()}", RpgColors.StamBright, Modifier.weight(1f))
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatTile("Weapon DMG", "${wepRange.first}-${wepRange.second}", RpgColors.Orange, Modifier.weight(1f))
                StatTile("Armor", "$totalArmor", RpgColors.EmeraldLight, Modifier.weight(1f))
                StatTile("Arcane", "+$totalMagic", RpgColors.Violet, Modifier.weight(1f))
                StatTile("Slain / Forged", "${player.kills} / ${player.itemsForged}", RpgColors.Gold, Modifier.weight(1f))
            }
            Spacer(Modifier.height(6.dp))
            val homesteadLabel = when {
                uiState.homesteadTier == 0 -> "Unclaimed"
                uiState.homesteadZone == null -> "Unplaced (Deed)"
                uiState.homesteadTier == 1 -> "Camp (${com.example.game.world.BIOME_META[uiState.homesteadZone]?.shortName ?: "Wild"})"
                uiState.homesteadTier == 2 -> "Cottage (${com.example.game.world.BIOME_META[uiState.homesteadZone]?.shortName ?: "Wild"})"
                else -> "Manor (${com.example.game.world.BIOME_META[uiState.homesteadZone]?.shortName ?: "Wild"})"
            }
            val arenaTitle = getArenaRankTitle(uiState.arenaBestWaveTier) ?: "Unranked"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatTile("Homestead", homesteadLabel, RpgColors.EmeraldLight, Modifier.weight(1f))
                StatTile("Arena ($arenaTitle)", "${uiState.arenaTokens} Marks", RpgColors.Gold, Modifier.weight(1f))
                StatTile("Rifts (${uiState.mythicRiftClears})", "${uiState.mythicSigils} Sigils", RpgColors.Violet, Modifier.weight(1f))
                StatTile("Festival", "${uiState.festivalRibbons} Ribbons", RpgColors.Cyan, Modifier.weight(1f))
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                RpgOutlineButton(
                    text = if (uiState.homesteadZone != null) "Open Homestead Ledger" else "Homestead Deed & Ledger",
                    compact = true,
                    onClick = { viewModel.openModal(ActiveModal.HOMESTEAD_BUILDER) },
                    modifier = Modifier.testTag("stats_open_homestead_button"),
                )
            }
        }

        // Survival & Carry Summary
        RpgPanelCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    inspector.show(
                        buildGenericInfoDetail(
                            title = "Survival & Pack Encumbrance",
                            subtitle = "${uiState.encumbrance.label} (${uiState.encumbrance.pct}%)",
                            accentHex = uiState.encumbrance.colorHex,
                            monogram = "⚖",
                            paragraphs = listOf(uiState.encumbrance.summary),
                            sections = listOf(
                                DetailSection(
                                    heading = "Survival Gauges",
                                    rows = listOf(
                                        DetailRow("Food (Nourishment)", "${uiState.hunger.roundToInt()}%", DetailTone.WARNING),
                                        DetailRow("Water (Hydration)", "${uiState.hydration.roundToInt()}%", DetailTone.ACCENT),
                                        DetailRow("Rest (Fatigue)", "${uiState.rest.roundToInt()}%", DetailTone.MAGIC),
                                        DetailRow("Carry Weight", "${uiState.carryWeightLb} / ${uiState.maxCarryWeightLb} lb", DetailTone.GOLD),
                                    ),
                                ),
                            ),
                            tipOrLore = "Eat cooked rations, drink purified water, rest at campfires or inns, and bank heavy ore or timber to stay Light and swift.",
                        ),
                    )
                },
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatTile("Food", "${uiState.hunger.roundToInt()}%", RpgColors.Orange, Modifier.weight(1f))
                StatTile("Water", "${uiState.hydration.roundToInt()}%", RpgColors.MpBright, Modifier.weight(1f))
                StatTile("Rest", "${uiState.rest.roundToInt()}%", RpgColors.Violet, Modifier.weight(1f))
                StatTile("Carry", "${uiState.carryWeightLb}/${uiState.maxCarryWeightLb} lb", parseComposeColor(uiState.encumbrance.colorHex), Modifier.weight(1f))
            }
            Spacer(Modifier.height(6.dp))
            Text(uiState.encumbrance.summary, style = MaterialTheme.typography.bodySmall, color = t.textMuted)
        }

        // Active Auto-Used Gathering Tools in Pack
        val activePackTools = remember(uiState.revision) { getActivePackTools(player) }
        RpgPanelCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pack_gathering_tools_card")
                .clickable {
                    inspector.show(buildPackGatheringToolsDetail(player))
                },
            contentPadding = PaddingValues(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Pack Gathering Tools", style = MaterialTheme.typography.titleSmall, color = t.textPrimary)
                RpgChipBadge("Auto-Used", color = readableInkColor(RpgColors.EmeraldLight, t.isLightSurface))
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                GatheringToolFamily.entries.forEach { fam ->
                    val spec = activePackTools[fam]
                    val col = if (spec != null) {
                        readableInkColor(parseComposeColor(spec.accentHex), t.isLightSurface)
                    } else {
                        t.textDim
                    }
                    StatTile(
                        label = fam.label.substringAfter(" "),
                        value = spec?.materialLabel ?: "None",
                        color = col,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Category Filter for Skills
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            RpgTabPill(label = "All ${SKILLS.size}", selected = selectedCategory == null, onClick = { selectedCategory = null })
            SkillCategory.entries.forEach { cat ->
                RpgTabPill(
                    label = cat.label,
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                )
            }
        }

        val filteredSkills = remember(selectedCategory) {
            if (selectedCategory == null) SKILLS else SKILLS.filter { it.category == selectedCategory }
        }

        filteredSkills.forEach { sk ->
            val lv = player.skills[sk.id] ?: 0.0
            val rank = getSkillRankInfo(lv)
            val isTracked = uiState.trackedSkill == sk.id
            RpgPanelCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        inspector.show(
                            buildSkillDetail(
                                skill = sk,
                                level = lv,
                                isTracked = isTracked,
                                actions = listOf(
                                    DetailAction(
                                        label = if (isTracked) "Tracked on HUD" else "Track on HUD",
                                        isPrimary = true,
                                        enabled = !isTracked,
                                    ) { viewModel.selectTrackedSkill(sk.id) },
                                ),
                                player = player,
                            ),
                        )
                    },
                accentBorder = isTracked,
                contentPadding = PaddingValues(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(sk.name, style = MaterialTheme.typography.titleSmall, color = t.textPrimary)
                            RpgChipBadge(rank.current.title, color = t.accentText)
                            Text(sk.category.label, style = MaterialTheme.typography.bodySmall, color = t.textDim)
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(getSkillMasterySummary(sk.id, lv), style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = String.format("%.1f / 100", lv),
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = t.accentText,
                        )
                        Spacer(Modifier.height(4.dp))
                        RpgOutlineButton(
                            text = if (isTracked) "Tracked" else "Track",
                            selected = isTracked,
                            compact = true,
                            onClick = { viewModel.selectTrackedSkill(sk.id) },
                            modifier = Modifier.testTag("track_skill_${sk.id.wire}"),
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                RpgProgressBar(progress = (lv / 100.0).toFloat(), color = if (isTracked) t.accent else RpgColors.Emerald)
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    val t = LocalUiTokens.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(t.radiusSm))
            .background(t.bgCanvas)
            .border(1.dp, t.borderSubtle, RoundedCornerShape(t.radiusSm))
            .padding(horizontal = 8.dp, vertical = 6.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp), color = t.textMuted)
        Text(value, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = color)
    }
}
