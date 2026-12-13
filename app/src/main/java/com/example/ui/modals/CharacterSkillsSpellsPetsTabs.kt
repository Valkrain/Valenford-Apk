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

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.graphics.Color
import com.example.game.world.BIOME_META
import com.example.ui.canvas.BestiaryPixelIllustrationCanvas
import com.example.ui.inspector.*

private fun rarityAccentColor(rarity: CreatureRarity): Color = when (rarity) {
    CreatureRarity.COMMON -> Color(0xFF94A3B8)
    CreatureRarity.WILD -> RpgColors.EmeraldLight
    CreatureRarity.RARE -> RpgColors.Cyan
    CreatureRarity.MYTHIC -> RpgColors.Violet
    CreatureRarity.APEX -> RpgColors.Gold
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompanionsAndBestiaryTab(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    val player = viewModel.session.player
    val tamingSkill = player.skills[SkillId.TAMING] ?: 0.0
    val maxSlots = getMaxActiveCompanions(tamingSkill)
    val activeList = getActiveCompanions(player)
    val combinedAura = getCombinedCompanionPlayerBonuses(activeList)

    var subTab by remember { mutableStateOf("roster") } // "roster" | "bestiary"
    var selectedTier by remember { mutableStateOf<CreatureRarity?>(null) } // null = All
    var expandedKind by remember { mutableStateOf<EnemyKind?>(null) }

    val discoveredCount = TAMEABLE_CREATURE_SPECS.count { spec ->
        spec.kind in player.encounteredCreatures || player.companions.any { it.kind == spec.kind }
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            RpgTabPill(
                label = "Tamed Roster (${player.companions.size})",
                selected = subTab == "roster",
                onClick = { subTab = "roster" },
                modifier = Modifier.testTag("pets_subtab_roster"),
            )
            RpgTabPill(
                label = "Bestiary Codex ($discoveredCount/${TAMEABLE_CREATURE_SPECS.size})",
                selected = subTab == "bestiary",
                onClick = { subTab = "bestiary" },
                modifier = Modifier.testTag("pets_subtab_bestiary"),
            )
        }

        if (subTab == "bestiary") {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                RpgTabPill(
                    label = "All (${TAMEABLE_CREATURE_SPECS.size})",
                    selected = selectedTier == null,
                    onClick = { selectedTier = null },
                    modifier = Modifier.testTag("bestiary_filter_all"),
                )
                CreatureRarity.entries.forEach { tier ->
                    val tierSpecs = getTameableSpecsByTier(tier)
                    val tierTamed = tierSpecs.count { sp -> player.companions.any { it.kind == sp.kind } }
                    RpgTabPill(
                        label = "${tier.label} ($tierTamed/${tierSpecs.size})",
                        selected = selectedTier == tier,
                        onClick = { selectedTier = tier },
                        modifier = Modifier.testTag("bestiary_filter_${tier.wire}"),
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (subTab == "roster") {
                // Active Formation & Combined Aura Banner
                RpgPanelCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            inspector.show(
                                buildGenericInfoDetail(
                                    title = "Companion Formation & Bonding",
                                    subtitle = "Active Slots: ${activeList.size} / $maxSlots",
                                    accentHex = "#34D399",
                                    monogram = "🐾",
                                    paragraphs = listOf(
                                        if (activeList.isNotEmpty()) "Active Combined Aura: ${combinedAura.summary}"
                                        else "Summon tamed companions to gain passive combat & carry weight auras while fighting together.",
                                    ),
                                    sections = listOf(
                                        DetailSection(
                                            heading = "Taming & Awakening Progression",
                                            rows = listOf(
                                                DetailRow("Taming Skill", "Lv.${tamingSkill.roundToInt()} / 100", DetailTone.ACCENT),
                                                DetailRow("Formation Capacity", if (maxSlots >= 2) "2 Active Companions Unlocked" else "1 Active Slot (Unlocks 2nd slot at Taming 50)", DetailTone.GOLD),
                                                DetailRow("Bond Ranks", "Feed treats and fight alongside companions to raise Bond up to Rank 5.", DetailTone.POSITIVE),
                                                DetailRow("Awakening", "Reach ★ to ★★★ Awakening stages using rare essences to empower stats and signature skills.", DetailTone.MAGIC),
                                            ),
                                        ),
                                    ),
                                ),
                            )
                        },
                    accentBorder = true,
                    contentPadding = PaddingValues(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Active Formation: ${activeList.size} / $maxSlots Slots",
                            style = MaterialTheme.typography.titleSmall,
                            color = t.textTitle,
                        )
                        RpgChipBadge(
                            text = if (maxSlots >= 2) "Dual-Slot Unlocked" else "Slot 2 at Taming 50",
                            color = if (maxSlots >= 2) RpgColors.Gold else t.textMuted,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (activeList.isNotEmpty()) {
                            "Combined Aura: ${combinedAura.summary}"
                        } else {
                            "Summon up to $maxSlots companion${if (maxSlots > 1) "s" else ""} to fight beside you and grant passive combat & carry auras."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (activeList.isNotEmpty()) RpgColors.EmeraldLight else t.textSecondary,
                    )
                }

                if (player.companions.isEmpty()) {
                    RpgPanelCard(modifier = Modifier.fillMaxWidth()) {
                        Text("No Tamed Companions Yet", style = MaterialTheme.typography.titleSmall, color = t.textTitle)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Approach any wild beast and tap Tame to begin a Calming & Bonding Ritual. Soothe the creature, offer its favored bait or lure for Synergy, and Bind your bond at 80%+ Calm!",
                            style = MaterialTheme.typography.bodySmall,
                            color = t.textSecondary,
                        )
                    }
                } else {
                    player.companions.forEach { comp ->
                        val spec = getCreatureTamingSpec(comp.kind)
                        val bonuses = getCompanionPlayerBonuses(comp)
                        val (canAwaken, awakenLabel) = canAwakenCompanion(comp, player)
                        val tierColor = rarityAccentColor(comp.rarityLabel)
                        val starStr = if (comp.awakeningStage > 0) "★".repeat(comp.awakeningStage) else "Unawakened"

                        RpgPanelCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    inspector.show(
                                        buildCompanionDetail(
                                            comp = comp,
                                            spec = spec,
                                            actions = buildList {
                                                add(
                                                    DetailAction(
                                                        label = if (comp.active) "Stable" else "Summon",
                                                        isPrimary = true,
                                                    ) { viewModel.toggleCompanionActive(comp.id) },
                                                )
                                                add(
                                                    DetailAction("Feed (+Bond)") { viewModel.healCompanion(comp.id) },
                                                )
                                                if (comp.awakeningStage < 3) {
                                                    add(
                                                        DetailAction(
                                                            label = awakenLabel,
                                                            enabled = canAwaken,
                                                            accentColorHex = "#E5B94C",
                                                        ) { viewModel.awakenCompanion(comp.id) },
                                                    )
                                                }
                                                add(
                                                    DetailAction(
                                                        label = "Release",
                                                        accentColorHex = "#EF4444",
                                                    ) { viewModel.releaseCompanion(comp.id) },
                                                )
                                            },
                                        ),
                                    )
                                },
                            accentBorder = comp.active,
                            contentPadding = PaddingValues(10.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(modifier = Modifier.size(68.dp)) {
                                    BestiaryPixelIllustrationCanvas(
                                        kind = comp.kind,
                                        rarity = comp.rarityLabel,
                                        habitats = spec.habitats,
                                        awakeningStage = comp.awakeningStage,
                                        animated = comp.active,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = comp.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (comp.active) t.accentText else t.textPrimary,
                                        )
                                        RpgChipBadge("Lv ${comp.level}", color = RpgColors.Gold)
                                        RpgChipBadge(comp.rarityLabel.label, color = tierColor)
                                        RpgChipBadge(comp.companionRole.label, color = t.textSecondary)
                                        if (comp.awakeningStage > 0) {
                                            RpgChipBadge(starStr, color = RpgColors.Gold)
                                        }
                                    }
                                    Text(
                                        text = "HP ${comp.hp.roundToInt()}/${comp.maxHp.roundToInt()} · DMG ${comp.damage.roundToInt()} · Bond Rk ${comp.bondRank}/5 (${comp.bondXp.roundToInt()}%)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = t.textSecondary,
                                    )
                                    Text(
                                        text = "Aura: ${bonuses.summary}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = RpgColors.EmeraldLight,
                                    )
                                }
                            }

                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("Vitality", style = MaterialTheme.typography.labelSmall, color = t.textMuted)
                                    RpgProgressBar(progress = (comp.hp / comp.maxHp.coerceAtLeast(1.0)).toFloat(), color = RpgColors.Emerald, height = 5.dp)
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("Bond Rank ${comp.bondRank}/5", style = MaterialTheme.typography.labelSmall, color = RpgColors.Gold)
                                    RpgProgressBar(progress = (comp.bondXp / 100.0).toFloat(), color = RpgColors.Gold, height = 5.dp)
                                }
                            }

                            spec.signature?.let { sig ->
                                Spacer(Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(t.radiusSm))
                                        .background(t.bgCanvas.copy(alpha = 0.72f))
                                        .border(1.dp, parseComposeColor(sig.accentHex, RpgColors.Gold).copy(alpha = 0.4f), RoundedCornerShape(t.radiusSm))
                                        .padding(horizontal = 8.dp, vertical = 5.dp),
                                ) {
                                    Text(
                                        text = "★ Signature · ${sig.name}: ${sig.description}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = parseComposeColor(sig.accentHex, RpgColors.Gold),
                                    )
                                }
                            }

                            Spacer(Modifier.height(8.dp))
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                RpgPrimaryButton(
                                    text = if (comp.active) "Stable" else "Summon",
                                    compact = true,
                                    accentColor = if (comp.active) t.bgHover else t.accent,
                                    onClick = { viewModel.toggleCompanionActive(comp.id) },
                                )
                                RpgOutlineButton(
                                    text = "Feed (+Bond)",
                                    compact = true,
                                    onClick = { viewModel.healCompanion(comp.id) },
                                )
                                if (comp.awakeningStage < 3) {
                                    RpgPrimaryButton(
                                        text = awakenLabel,
                                        compact = true,
                                        enabled = canAwaken,
                                        accentColor = RpgColors.Gold,
                                        onClick = { viewModel.awakenCompanion(comp.id) },
                                    )
                                } else {
                                    RpgChipBadge("★★★ Max Awakened", color = RpgColors.Gold)
                                }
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
                // Bestiary Codex (All 32 Tameable Pets, Tier-Filtered, High-Clarity Pixel Art)
                val displayedSpecs = if (selectedTier == null) TAMEABLE_CREATURE_SPECS else getTameableSpecsByTier(selectedTier!!)
                displayedSpecs.forEach { spec ->
                    val seen = spec.kind in player.encounteredCreatures || player.companions.any { it.kind == spec.kind }
                    val tamed = player.companions.firstOrNull { it.kind == spec.kind }
                    val isExpanded = expandedKind == spec.kind
                    val tierColor = rarityAccentColor(spec.rarityLabel)

                    RpgPanelCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bestiary_card_${spec.kind.wire}")
                            .clickable { expandedKind = if (isExpanded) null else spec.kind },
                        accentBorder = tamed != null || isExpanded,
                        contentPadding = PaddingValues(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(modifier = Modifier.size(if (isExpanded) 108.dp else 76.dp)) {
                                BestiaryPixelIllustrationCanvas(
                                    kind = spec.kind,
                                    rarity = spec.rarityLabel,
                                    habitats = spec.habitats,
                                    awakeningStage = tamed?.awakeningStage ?: 0,
                                    silhouette = !seen,
                                    animated = isExpanded && seen,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    FlowRow(
                                        modifier = Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        verticalArrangement = Arrangement.spacedBy(3.dp),
                                    ) {
                                        Text(
                                            text = if (seen) spec.label else "??? Unknown ${spec.rarityLabel.label}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (tamed != null) RpgColors.EmeraldLight else t.textPrimary,
                                        )
                                        RpgChipBadge(spec.rarityLabel.label, color = tierColor)
                                        RpgChipBadge(spec.companionRole.label, color = t.textSecondary)
                                        RpgChipBadge("Taming ${spec.minTaming.toInt()}+", color = t.accentText)
                                        if (tamed != null) {
                                            RpgChipBadge("Tamed", color = RpgColors.EmeraldLight)
                                        }
                                    }
                                    InspectInfoButton(
                                        onClick = { inspector.show(buildBestiaryDetail(spec, seen, tamed)) },
                                        contentDescription = "Inspect Bestiary Dossier",
                                    )
                                }

                                if (seen) {
                                    Text(spec.loreHint, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                                    val habitatStr = spec.habitats.joinToString(", ") { BIOME_META[it]?.name ?: it.wire }
                                    if (habitatStr.isNotBlank()) {
                                        Text("Habitats: $habitatStr", style = MaterialTheme.typography.labelSmall, color = RpgColors.Cyan)
                                    }
                                    spec.favoredBaitId?.let { baitId ->
                                        Text(
                                            text = "Favored Bait: ${getItemDisplayName(baitId)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = RpgColors.EmeraldLight,
                                        )
                                    }
                                    val reqParts = mutableListOf<String>()
                                    spec.supplementalSkills.forEach { reqParts += "${getSkillDisplayName(it.skill)} ${it.min.toInt()}+" }
                                    spec.requiredItem?.let { reqParts += "Bind: ${it.quantity}x ${getItemDisplayName(it.templateId)}" }
                                    spec.weakenBelowRatio?.let { reqParts += "Weaken <${(it * 100).roundToInt()}% HP" }
                                    if (reqParts.isNotEmpty()) {
                                        Text("Requirements: ${reqParts.joinToString(" · ")}", style = MaterialTheme.typography.labelSmall, color = RpgColors.Gold)
                                    }
                                    spec.signature?.let { sig ->
                                        Text(
                                            text = "★ ${sig.name}: ${sig.description}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = parseComposeColor(sig.accentHex, RpgColors.Gold),
                                        )
                                    }
                                } else {
                                    val habitatHint = spec.habitats.firstOrNull()?.let { BIOME_META[it]?.name } ?: "the frontier realms"
                                    Text(
                                        text = "Uncharted species sighted around $habitatHint. Encounter or attempt to tame it to unlock its full Bestiary illustration & dossier.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = t.textDim,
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
