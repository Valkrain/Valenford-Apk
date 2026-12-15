package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.data.getCreatureTamingSpec
import com.example.game.data.getItemDisplayName
import com.example.game.data.getSkillDisplayName
import com.example.game.data.pickBestBaitForSpec
import com.example.game.model.ActiveTamingSession
import com.example.game.model.CreatureRarity
import com.example.game.model.PlayerState
import com.example.ui.canvas.BestiaryPixelIllustrationCanvas
import com.example.ui.inspector.*
import com.example.ui.theme.*
import kotlin.math.roundToInt

/**
 * Compact live HUD overlay for the multi-step Calming & Bonding Taming Ritual.
 * Positioned strictly inside the bounded safe viewport so it never overlaps any action buttons.
 */
@Composable
fun TamingRitualOverlay(
    taming: ActiveTamingSession,
    player: PlayerState,
    onSoothe: () -> Unit,
    onOfferBait: () -> Unit,
    onBind: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    val spec = getCreatureTamingSpec(taming.targetKind)
    val bestBait = pickBestBaitForSpec(player, spec)
    val calmPct = taming.calmProgress.roundToInt().coerceIn(0, 100)
    val readyToBind = taming.calmProgress >= 80.0

    val tierColor = when (taming.rarityLabel) {
        CreatureRarity.COMMON -> Color(0xFF94A3B8)
        CreatureRarity.WILD -> RpgColors.EmeraldLight
        CreatureRarity.RARE -> RpgColors.Cyan
        CreatureRarity.MYTHIC -> RpgColors.Violet
        CreatureRarity.APEX -> RpgColors.Gold
    }
    val tierHex = when (taming.rarityLabel) {
        CreatureRarity.COMMON -> "#94A3B8"
        CreatureRarity.WILD -> "#34D399"
        CreatureRarity.RARE -> "#67E8F9"
        CreatureRarity.MYTHIC -> "#C084FC"
        CreatureRarity.APEX -> "#E5B94C"
    }

    fun openTamingDossier() {
        val baitName = spec.favoredBaitId?.let(::getItemDisplayName) ?: "Standard Taming Treats"
        val reqItemName = spec.requiredItem?.let { "${it.quantity}x ${getItemDisplayName(it.templateId)}" }
        val supSkills = spec.supplementalSkills.joinToString(", ") { "${getSkillDisplayName(it.skill)} ${it.min.roundToInt()}" }
        inspector.show(
            InspectableDetail(
                title = taming.targetName,
                subtitle = "${taming.rarityLabel.label} ${spec.companionRole.label} · Taming Ritual",
                accentHex = if (readyToBind) "#E5B94C" else tierHex,
                visual = InspectVisual.CreatureArt(
                    kind = taming.targetKind,
                    rarity = taming.rarityLabel,
                    habitats = spec.habitats,
                ),
                badges = buildList {
                    add(DetailBadge(taming.rarityLabel.label, tierHex))
                    add(DetailBadge("Calm $calmPct%", if (readyToBind) "#E5B94C" else "#34D399"))
                    add(DetailBadge("Patience ${taming.patience}/${taming.maxPatience}", if (taming.patience <= 1) "#EF4444" else "#67E8F9"))
                    if (taming.favoredBaitUsed) add(DetailBadge("Favored Bait Synergy", "#E5B94C"))
                },
                paragraphs = listOf(taming.lastFeedback),
                sections = listOf(
                    DetailSection(
                        heading = "Bonding Telemetry & Requirements",
                        rows = buildList {
                            add(DetailRow("Calming Progress", "$calmPct% (Bind Ready at 80%+)", if (readyToBind) DetailTone.GOLD else DetailTone.POSITIVE))
                            add(DetailRow("Remaining Patience", "${taming.patience} / ${taming.maxPatience}", if (taming.patience <= 1) DetailTone.DANGER else DetailTone.NEUTRAL))
                            add(DetailRow("Taming Requirement", "Lv.${spec.minTaming.roundToInt()}", DetailTone.ACCENT))
                            if (supSkills.isNotBlank()) {
                                add(DetailRow("Supplemental Skills", supSkills, DetailTone.ACCENT))
                            }
                            add(DetailRow("Favored Bait", baitName, if (taming.favoredBaitUsed) DetailTone.GOLD else DetailTone.POSITIVE))
                            if (reqItemName != null) {
                                add(DetailRow("Required Lure", reqItemName, DetailTone.WARNING))
                            }
                            if (spec.weakenBelowRatio != null) {
                                add(DetailRow("Weaken Threshold", "Below ${(spec.weakenBelowRatio * 100).roundToInt()}% HP", DetailTone.WARNING))
                            }
                            spec.signature?.let { sig ->
                                add(DetailRow("Bond Signature", "${sig.name} — ${sig.description}", DetailTone.MAGIC))
                            }
                        },
                    ),
                ),
                tipOrLore = spec.loreHint,
                actions = listOfNotNull(
                    DetailAction("Soothe", testTag = "taming_inspector_soothe") { onSoothe() },
                    if (bestBait != null) {
                        DetailAction(
                            label = if (bestBait.second) "★ Offer ${bestBait.first.label}" else "Offer ${bestBait.first.label}",
                            accentColorHex = if (bestBait.second) "#E5B94C" else "#34D399",
                            testTag = "taming_inspector_bait",
                        ) { onOfferBait() }
                    } else null,
                    DetailAction(
                        label = if (readyToBind) "Bind Bond" else "Need 80% Calm",
                        isPrimary = true,
                        enabled = readyToBind,
                        testTag = "taming_inspector_bind",
                    ) { onBind() },
                ),
            ),
        )
    }

    RpgModalFrame(
        modifier = modifier
            .widthIn(min = 270.dp, max = 360.dp)
            .testTag("taming_ritual_overlay"),
        backgroundColor = t.bgFrame.copy(alpha = 0.95f),
        borderColor = if (readyToBind) readableInkColor(RpgColors.Gold, t.isLightSurface) else tierColor.copy(alpha = 0.8f),
        cornerRadius = t.radiusMd,
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            // Top Row: Pixel Illustration + Target Name + Patience Pips + Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.size(54.dp)) {
                    BestiaryPixelIllustrationCanvas(
                        kind = taming.targetKind,
                        rarity = taming.rarityLabel,
                        habitats = spec.habitats,
                        animated = true,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text(
                            text = taming.targetName,
                            color = t.textTitle,
                            fontFamily = JakartaFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        RpgChipBadge(taming.rarityLabel.label, tierColor, fontSize = 10.sp)
                    }

                    // Patience Pips
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "Patience",
                            color = t.textMuted,
                            fontFamily = JakartaFamily,
                            fontSize = 11.sp,
                        )
                        for (i in 1..taming.maxPatience) {
                            val filled = i <= taming.patience
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (filled) {
                                            if (taming.patience <= 1) RpgColors.HpBright else RpgColors.EmeraldLight
                                        } else {
                                            t.bgElevated
                                        },
                                    )
                                    .border(1.dp, if (filled) Color.White.copy(alpha = 0.35f) else t.borderSubtle, CircleShape),
                            )
                        }
                        if (taming.favoredBaitUsed) {
                            RpgChipBadge("★ Synergy", RpgColors.Gold, fontSize = 10.sp)
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    InspectInfoButton(
                        onClick = ::openTamingDossier,
                        contentDescription = "Inspect Taming Ritual",
                        modifier = Modifier.testTag("taming_info_button"),
                    )
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(t.radiusSm))
                            .background(t.bgElevated)
                            .border(1.dp, t.borderSubtle, RoundedCornerShape(t.radiusSm))
                            .testTag("taming_cancel_button")
                            .clickable(onClick = onCancel),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Cancel Taming", tint = t.textSecondary, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Calm Progress Bar (0..100%, Bind Ready at 80%+)
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = if (readyToBind) "Trust Ready — Bind Bond!" else "Calming Progress (Bind at 80%+)",
                        color = if (readyToBind) RpgColors.Gold else t.textSecondary,
                        fontFamily = JakartaFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp,
                    )
                    Text(
                        text = "$calmPct%",
                        color = if (readyToBind) RpgColors.Gold else RpgColors.EmeraldLight,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                    )
                }
                RpgProgressBar(
                    progress = (taming.calmProgress / 100.0).toFloat(),
                    color = if (readyToBind) RpgColors.Gold else RpgColors.EmeraldLight,
                    height = 7.dp,
                )
            }

            // Concise Ritual Feedback (tap to read full dossier)
            Text(
                text = taming.lastFeedback,
                color = t.textPrimary,
                fontFamily = JakartaFamily,
                fontSize = 11.5.sp,
                lineHeight = 15.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { openTamingDossier() },
            )

            // 3 Tactile Ritual Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                // 1. Soothe
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("taming_soothe_button")
                        .clickable(onClick = onSoothe),
                    shape = RoundedCornerShape(t.radiusSm),
                    color = RpgColors.Cyan.copy(alpha = 0.16f),
                    border = BorderStroke(1.2.dp, RpgColors.Cyan.copy(alpha = 0.65f)),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(Icons.Default.Favorite, contentDescription = "Soothe", tint = RpgColors.Cyan, modifier = Modifier.size(15.dp))
                        Text("Soothe", color = RpgColors.Cyan, fontFamily = JakartaFamily, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                    }
                }

                // 2. Offer Bait / Lure
                val baitAvailable = bestBait != null
                val isFavoredBait = bestBait?.second == true
                val baitTint = when {
                    isFavoredBait -> RpgColors.Gold
                    baitAvailable -> RpgColors.EmeraldLight
                    else -> t.textDim
                }
                val baitShortName = bestBait?.first?.label?.split(" ")?.lastOrNull() ?: "No Bait"
                Surface(
                    modifier = Modifier
                        .weight(1.15f)
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("taming_bait_button")
                        .clickable(enabled = baitAvailable, onClick = onOfferBait),
                    shape = RoundedCornerShape(t.radiusSm),
                    color = if (baitAvailable) baitTint.copy(alpha = 0.16f) else t.bgElevated.copy(alpha = 0.55f),
                    border = BorderStroke(1.2.dp, if (baitAvailable) baitTint.copy(alpha = 0.7f) else t.borderSubtle),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            if (isFavoredBait) Icons.Default.AutoAwesome else Icons.Default.Restaurant,
                            contentDescription = "Offer Bait",
                            tint = baitTint,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = if (isFavoredBait) "★ $baitShortName" else baitShortName,
                            color = baitTint,
                            fontFamily = JakartaFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                // 3. Bind Bond
                Surface(
                    modifier = Modifier
                        .weight(1.1f)
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("taming_bind_button")
                        .clickable(enabled = readyToBind, onClick = onBind),
                    shape = RoundedCornerShape(t.radiusSm),
                    color = if (readyToBind) RpgColors.Gold.copy(alpha = 0.28f) else t.bgElevated.copy(alpha = 0.45f),
                    border = BorderStroke(1.4.dp, if (readyToBind) RpgColors.Gold else t.borderSubtle),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            Icons.Default.Pets,
                            contentDescription = "Bind Bond",
                            tint = if (readyToBind) RpgColors.Gold else t.textDim,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = if (readyToBind) "Bind Bond" else "Need 80%",
                            color = if (readyToBind) RpgColors.Gold else t.textDim,
                            fontFamily = JakartaFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
