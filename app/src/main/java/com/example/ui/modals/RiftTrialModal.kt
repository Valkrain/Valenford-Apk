package com.example.ui.modals

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameUiSnapshot
import com.example.game.GameViewModel
import com.example.game.data.RIFT_BOSS_PRESETS
import com.example.game.data.getRiftBossUnlockHint
import com.example.game.data.getRiftTierScalars
import com.example.game.model.RiftAffix
import com.example.ui.inspector.*
import com.example.ui.theme.*
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun RiftTrialModal(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
    onClose: () -> Unit,
) {
    BackHandler { onClose() }

    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    val unlockedBossIds = uiState.unlockedRiftBossIds

    var selectedBossId by remember {
        mutableStateOf(
            RIFT_BOSS_PRESETS.firstOrNull { it.bossId in unlockedBossIds }?.bossId
                ?: RIFT_BOSS_PRESETS.first().bossId,
        )
    }
    var selectedTier by remember { mutableIntStateOf(1) }
    var selectedAffixes by remember { mutableStateOf(setOf(RiftAffix.EMBER_WREATHED)) }

    val selectedBoss = remember(selectedBossId) {
        RIFT_BOSS_PRESETS.firstOrNull { it.bossId == selectedBossId } ?: RIFT_BOSS_PRESETS.first()
    }
    val selectedBossUnlocked = selectedBoss.bossId in unlockedBossIds
    val tierScalars = remember(selectedTier) { getRiftTierScalars(selectedTier) }
    val tierColor = parseComposeColor(tierScalars.colorHex, RpgColors.Violet)
    val extraAffixBonus = max(0, selectedAffixes.size - 1)
    val rewardSigils = tierScalars.baseSigils + extraAffixBonus
    val rewardGold = tierScalars.baseGold + extraAffixBonus * 35
    val rewardFame = tierScalars.baseFame + extraAffixBonus * 15
    val scaledHp = (selectedBoss.baseHp * tierScalars.hpMult * if (RiftAffix.IRONCLAD in selectedAffixes) 1.35 else 1.0).roundToInt()
    val scaledDmg = (selectedBoss.baseDamage * tierScalars.dmgMult).roundToInt()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.76f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 660.dp)
                .heightIn(max = 720.dp),
            shape = RoundedCornerShape(t.radiusLg),
            color = t.modalBg,
            border = BorderStroke(1.5.dp, RpgColors.Violet.copy(alpha = 0.75f)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Astral Rift Obelisk",
                        tint = RpgColors.Violet,
                        modifier = Modifier.size(24.dp),
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = t.formatTitle("Astral Rift Obelisk"),
                            color = t.textTitle,
                            fontFamily = t.displayFontFamily(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                        )
                        Text(
                            text = "Mythic Boss Crucible · Safe Evacuation on Defeat",
                            color = t.textSecondary,
                            fontFamily = JakartaFamily,
                            fontSize = 11.5.sp,
                        )
                    }
                    InspectInfoButton(
                        onClick = {
                            inspector.show(
                                buildGenericInfoDetail(
                                    title = "Astral Rift Trials",
                                    subtitle = "Endgame Mythic Boss Rematches",
                                    accentHex = "#C084FC",
                                    monogram = "✦",
                                    badges = listOf(
                                        DetailBadge("Mythic I – III", "#C084FC"),
                                        DetailBadge("Zero Item Loss", "#34D399"),
                                    ),
                                    paragraphs = listOf(
                                        "Channel the Valenford Obelisk to manifest mythic echoes of defeated realm guardians inside the Astral Sanctum.",
                                        "Each guardian must first be vanquished in its native dungeon or citadel before its Mythic Echo can be attuned here.",
                                        "Defeat inside an Astral Rift safely teleports you back to Valenford Square with partial vitals restored and zero lost gear.",
                                    ),
                                    sections = listOf(
                                        DetailSection(
                                            heading = "Affix & Tier Rewards",
                                            rows = listOf(
                                                DetailRow("Echo Attunement", "Defeat each realm boss in the world once to unlock its Mythic Rift rematch", DetailTone.POSITIVE),
                                                DetailRow("Mythic Scaling", "Higher tiers sharply raise boss HP, damage, speed, and base rewards", DetailTone.WARNING),
                                                DetailRow("Stacked Affixes", "Each affix beyond the first grants +1 Mythic Sigil, +35g, and +15 Fame", DetailTone.GOLD),
                                                DetailRow("Boss Echoes", "Mythic clears advance your Astral Rift Conqueror Heroic Deed", DetailTone.POSITIVE),
                                            ),
                                        ),
                                    ),
                                ),
                            )
                        },
                        contentDescription = "Astral Rift rules and rewards",
                        modifier = Modifier.testTag("rift_trial_info_button"),
                    )
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("rift_trial_close_button"),
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close Astral Rift Obelisk", tint = t.textSecondary)
                    }
                }

                // Standing & Currency Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RpgChipBadge("Echoes: ${unlockedBossIds.size}/${RIFT_BOSS_PRESETS.size}", RpgColors.Gold)
                    RpgChipBadge("Sigils: ${uiState.mythicSigils}", RpgColors.Violet)
                    RpgChipBadge("Clears: ${uiState.mythicRiftClears}", RpgColors.Cyan)
                }

                if (unlockedBossIds.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(t.radiusMd),
                        color = RpgColors.Gold.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, RpgColors.Gold.copy(alpha = 0.55f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Astral Rift Echoes Sealed",
                                tint = RpgColors.Gold,
                                modifier = Modifier.size(20.dp),
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Obelisk Unattuned — Defeat a Realm Boss First",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = RpgColors.Gold,
                                )
                                Text(
                                    text = "Venture into regional dungeons (starting with Hollowroot Warren in the Whispering Woods) and slay a Realm Guardian to attune its Mythic Echo.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = t.textSecondary,
                                )
                            }
                        }
                    }
                }

                // Active Rift Trial Banner
                uiState.activeRiftTrial?.let { active ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(t.radiusMd),
                        color = RpgColors.Violet.copy(alpha = 0.14f),
                        border = BorderStroke(1.2.dp, RpgColors.Violet),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "Active Rift Trial",
                                    tint = RpgColors.Gold,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "Active Trial: Mythic ${active.mythicTier} · ${active.bossName}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = t.textTitle,
                                )
                            }
                            Text(
                                text = if (active.affixes.isEmpty()) "No active affixes."
                                else "Affixes: ${active.affixes.joinToString(" · ") { it.label }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = t.textSecondary,
                            )
                            RpgOutlineButton(
                                text = "Evacuate Rift Safely",
                                onClick = { viewModel.evacuateRiftTrialAction() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("rift_trial_evacuate_button"),
                            )
                        }
                    }
                }

                // 1. Select Mythic Tier
                Text(
                    text = t.formatTitle("1. Select Mythic Tier"),
                    style = MaterialTheme.typography.titleSmall,
                    color = t.textTitle,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    for (tier in 1..3) {
                        val sc = getRiftTierScalars(tier)
                        val isSel = selectedTier == tier
                        val col = parseComposeColor(sc.colorHex, RpgColors.Violet)
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 56.dp)
                                .testTag("rift_tier_$tier")
                                .clickable { selectedTier = tier },
                            shape = RoundedCornerShape(t.radiusMd),
                            color = if (isSel) col.copy(alpha = 0.22f) else t.bgSurface,
                            border = BorderStroke(if (isSel) 1.6.dp else 1.dp, if (isSel) col else t.borderDefault),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = sc.label,
                                    fontFamily = t.displayFontFamily(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = if (isSel) col else t.textPrimary,
                                )
                                Text(
                                    text = "${(sc.hpMult * 100).roundToInt()}% HP · ${sc.baseSigils} Sigils",
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 10.sp,
                                    color = t.textSecondary,
                                )
                            }
                        }
                    }
                }

                // 2. Select Rift Affixes
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = t.formatTitle("2. Attune Rift Affixes (${selectedAffixes.size})"),
                        style = MaterialTheme.typography.titleSmall,
                        color = t.textTitle,
                    )
                    if (extraAffixBonus > 0) {
                        RpgChipBadge("+$extraAffixBonus Sigils · +${extraAffixBonus * 35}g Bonus", RpgColors.Gold)
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    RiftAffix.entries.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            pair.forEach { affix ->
                                val active = affix in selectedAffixes
                                val col = parseComposeColor(affix.colorHex, RpgColors.Violet)
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 58.dp)
                                        .testTag("rift_affix_${affix.wire}")
                                        .clickable {
                                            selectedAffixes = if (active) {
                                                selectedAffixes - affix
                                            } else {
                                                selectedAffixes + affix
                                            }
                                        },
                                    shape = RoundedCornerShape(t.radiusMd),
                                    color = if (active) col.copy(alpha = 0.18f) else t.bgSurface,
                                    border = BorderStroke(if (active) 1.5.dp else 1.dp, if (active) col else t.borderSubtle),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = affix.label,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (active) col else t.textPrimary,
                                            )
                                            Text(
                                                text = if (active) "ON" else "OFF",
                                                fontFamily = JetBrainsMonoFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.sp,
                                                color = if (active) col else t.textDim,
                                            )
                                        }
                                        Text(
                                            text = affix.summary,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontSize = 11.sp,
                                            color = t.textSecondary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Select Realm Guardian Echo
                Text(
                    text = t.formatTitle("3. Choose Guardian Echo (${unlockedBossIds.size}/${RIFT_BOSS_PRESETS.size} Unlocked)"),
                    style = MaterialTheme.typography.titleSmall,
                    color = t.textTitle,
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    RIFT_BOSS_PRESETS.forEach { preset ->
                        val isSel = preset.bossId == selectedBoss.bossId
                        val isUnlocked = preset.bossId in unlockedBossIds
                        val bossCol = parseComposeColor(preset.accentHex, RpgColors.Violet)
                        val previewHp = (preset.baseHp * tierScalars.hpMult * if (RiftAffix.IRONCLAD in selectedAffixes) 1.35 else 1.0).roundToInt()
                        val previewDmg = (preset.baseDamage * tierScalars.dmgMult).roundToInt()
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("rift_boss_${preset.bossId}")
                                .clickable { selectedBossId = preset.bossId },
                            shape = RoundedCornerShape(t.radiusMd),
                            color = when {
                                isSel && isUnlocked -> bossCol.copy(alpha = 0.16f)
                                isSel -> t.bgElevated
                                !isUnlocked -> t.bgSurface.copy(alpha = 0.65f)
                                else -> t.bgSurface
                            },
                            border = BorderStroke(
                                if (isSel) 1.6.dp else 1.dp,
                                when {
                                    isSel && isUnlocked -> bossCol
                                    isSel -> RpgColors.Gold.copy(alpha = 0.7f)
                                    else -> t.borderSubtle
                                },
                            ),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        if (!isUnlocked) {
                                            Icon(
                                                imageVector = Icons.Default.Lock,
                                                contentDescription = "Locked Guardian Echo",
                                                tint = t.textMuted,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = preset.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = when {
                                                    !isUnlocked -> t.textMuted
                                                    isSel -> bossCol
                                                    else -> t.textPrimary
                                                },
                                            )
                                            Text(
                                                text = "${preset.title} · ${preset.realmLabel}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = t.textMuted,
                                            )
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        if (isUnlocked) {
                                            RpgChipBadge("HP $previewHp · DMG $previewDmg", bossCol)
                                        } else {
                                            RpgChipBadge("SEALED", t.textMuted)
                                        }
                                    }
                                }
                                if (isUnlocked) {
                                    Text(
                                        text = preset.loreNote,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = t.textSecondary,
                                    )
                                } else {
                                    Text(
                                        text = "Unlock: ${getRiftBossUnlockHint(preset.bossId)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = RpgColors.Gold,
                                    )
                                }
                            }
                        }
                    }
                }

                // Reward Preview & Launch CTA
                RpgPanelCard(
                    modifier = Modifier.fillMaxWidth(),
                    elevated = true,
                    accentBorder = selectedBossUnlocked,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "${tierScalars.label} · ${selectedBoss.name}",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (selectedBossUnlocked) tierColor else t.textMuted,
                            )
                            Text(
                                text = "Est. Boss: $scaledHp HP · $scaledDmg DMG · ${selectedAffixes.size} Affix(es)",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.sp,
                                color = t.textSecondary,
                            )
                            if (selectedBossUnlocked) {
                                Text(
                                    text = "Victory Rewards: +$rewardSigils Mythic Sigils · +${rewardGold}g · +$rewardFame Fame",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RpgColors.Gold,
                                )
                            } else {
                                Text(
                                    text = "Locked: ${getRiftBossUnlockHint(selectedBoss.bossId)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RpgColors.Orange,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        RpgPrimaryButton(
                            text = if (selectedBossUnlocked) "Enter ${tierScalars.label} Rift" else "Defeat Boss to Unlock",
                            enabled = selectedBossUnlocked && uiState.activeRiftTrial == null && uiState.activeArenaSession == null && !uiState.isDead,
                            accentColor = if (selectedBossUnlocked) tierColor else t.textMuted,
                            onClick = {
                                viewModel.startRiftTrialAction(
                                    bossId = selectedBoss.bossId,
                                    mythicTier = selectedTier,
                                    affixes = selectedAffixes,
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("rift_trial_enter_button"),
                        )
                        RpgOutlineButton(
                            text = "Step Back",
                            onClick = onClose,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("rift_trial_step_back_button"),
                        )
                    }
                    if (uiState.activeArenaSession != null) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Finish or leave your active Proving Grounds bout before opening an Astral Rift.",
                            style = MaterialTheme.typography.labelSmall,
                            color = RpgColors.Orange,
                        )
                    }
                }
            }
        }
    }
}
