package com.example.ui.inspector

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.ui.canvas.BestiaryPixelIllustrationCanvas
import com.example.ui.canvas.CompendiumFishIllustrationCanvas
import com.example.ui.canvas.MagicItemSpriteCanvas
import com.example.ui.canvas.SpellSigilCanvas
import com.example.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InspectorPopoutOverlay(
    controller: InspectorController,
    modifier: Modifier = Modifier,
) {
    val detail = controller.currentDetail ?: return
    val t = LocalUiTokens.current
    val accent = parseComposeColor(detail.accentHex, t.accentText)

    BackHandler(enabled = true) {
        controller.dismiss()
    }

    val scrimInteraction = remember { MutableInteractionSource() }
    val cardInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .zIndex(99f)
            .background(Color.Black.copy(alpha = 0.74f))
            .clickable(
                interactionSource = scrimInteraction,
                indication = null,
                onClick = { controller.dismiss() },
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            val maxDialogHeight = maxHeight * 0.88f
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .heightIn(max = maxDialogHeight)
                    .testTag("inspector_popout_dialog")
                    .clickable(
                        interactionSource = cardInteraction,
                        indication = null,
                        onClick = {},
                    ),
                shape = RoundedCornerShape(t.radiusLg),
                color = t.modalBg,
                border = BorderStroke(1.5.dp, accent.copy(alpha = 0.75f)),
                shadowElevation = 14.dp,
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(t.bgSurface)
                            .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        detail.visual?.let { vis ->
                            InspectorVisualBox(visual = vis, accent = accent)
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = detail.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = accent,
                                lineHeight = 22.sp,
                            )
                            detail.subtitle?.takeIf { it.isNotBlank() }?.let { sub ->
                                Text(
                                    text = sub,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = t.textSecondary,
                                    lineHeight = 18.sp,
                                )
                            }
                            if (detail.badges.isNotEmpty()) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    detail.badges.forEach { badge ->
                                        RpgChipBadge(
                                            text = badge.text,
                                            color = parseComposeColor(badge.colorHex, t.accentText),
                                            fontSize = 11.sp,
                                        )
                                    }
                                }
                            }
                        }

                        IconButton(
                            onClick = { controller.dismiss() },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("inspector_close_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close Inspector",
                                tint = t.textPrimary,
                            )
                        }
                    }

                    HorizontalDivider(color = t.borderSubtle)

                    // Scrollable Full-Text Body
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        detail.paragraphs
                            .filter { it.isNotBlank() }
                            .forEach { para ->
                                Text(
                                    text = para,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = t.textPrimary,
                                    fontSize = 14.5.sp,
                                    lineHeight = 21.sp,
                                )
                            }

                        detail.sections.forEach { section ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(t.radiusMd))
                                    .background(t.bgCanvas.copy(alpha = 0.78f))
                                    .border(1.dp, t.borderSubtle, RoundedCornerShape(t.radiusMd))
                                    .padding(11.dp),
                                verticalArrangement = Arrangement.spacedBy(7.dp),
                            ) {
                                Text(
                                    text = t.formatTitle(section.heading),
                                    fontFamily = t.displayFontFamily(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = t.accentText,
                                )
                                section.prose?.takeIf { it.isNotBlank() }?.let { prose ->
                                    Text(
                                        text = prose,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = t.textSecondary,
                                        fontSize = 13.5.sp,
                                        lineHeight = 19.sp,
                                    )
                                }
                                section.rows.forEach { row ->
                                    val rowColor = when (row.tone) {
                                        DetailTone.ACCENT -> t.accentText
                                        DetailTone.POSITIVE -> RpgColors.EmeraldLight
                                        DetailTone.WARNING -> RpgColors.Orange
                                        DetailTone.DANGER -> RpgColors.HpBright
                                        DetailTone.MAGIC -> RpgColors.Violet
                                        DetailTone.GOLD -> RpgColors.Gold
                                        DetailTone.NEUTRAL -> t.textPrimary
                                    }
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(1.dp),
                                    ) {
                                        Text(
                                            text = row.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = t.textMuted,
                                            fontSize = 11.sp,
                                        )
                                        Text(
                                            text = row.value,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = rowColor,
                                            fontSize = 13.sp,
                                            lineHeight = 18.sp,
                                        )
                                    }
                                }
                            }
                        }

                        detail.tipOrLore?.takeIf { it.isNotBlank() }?.let { tip ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(t.radiusMd))
                                    .background(accent.copy(alpha = 0.12f))
                                    .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(t.radiusMd))
                                    .padding(11.dp),
                            ) {
                                Text(
                                    text = tip,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = t.textPrimary,
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp,
                                )
                            }
                        }
                    }

                    // Footer Action Bar
                    HorizontalDivider(color = t.borderSubtle)
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(t.bgSurface)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        detail.actions.forEach { act ->
                            val mod = if (act.testTag != null) Modifier.testTag(act.testTag) else Modifier
                            val btnAccent = act.accentColorHex?.let { parseComposeColor(it) }
                            val handleClick = {
                                act.onClick()
                                if (act.dismissOnClick) controller.dismiss()
                            }
                            if (act.isPrimary) {
                                RpgPrimaryButton(
                                    text = act.label,
                                    enabled = act.enabled,
                                    compact = true,
                                    accentColor = btnAccent,
                                    onClick = handleClick,
                                    modifier = mod,
                                )
                            } else {
                                RpgOutlineButton(
                                    text = act.label,
                                    enabled = act.enabled,
                                    compact = true,
                                    borderColor = btnAccent,
                                    textColor = btnAccent,
                                    onClick = handleClick,
                                    modifier = mod,
                                )
                            }
                        }
                        RpgOutlineButton(
                            text = "Close",
                            compact = true,
                            onClick = { controller.dismiss() },
                            modifier = Modifier.testTag("inspector_footer_close_button"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InspectorVisualBox(
    visual: InspectVisual,
    accent: Color,
) {
    val t = LocalUiTokens.current
    val boxSize = when (visual) {
        is InspectVisual.CreatureArt -> 78.dp
        is InspectVisual.FishArt -> 74.dp
        else -> 54.dp
    }
    Box(
        modifier = Modifier
            .size(boxSize)
            .clip(RoundedCornerShape(t.radiusMd))
            .background(t.bgCanvas)
            .border(1.2.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(t.radiusMd))
            .padding(4.dp),
        contentAlignment = Alignment.Center,
    ) {
        when (visual) {
            is InspectVisual.ItemSprite -> {
                MagicItemSpriteCanvas(
                    visuals = visual.visuals,
                    templateId = visual.templateId,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            is InspectVisual.SpellSigil -> {
                SpellSigilCanvas(
                    spell = visual.spell,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            is InspectVisual.CreatureArt -> {
                BestiaryPixelIllustrationCanvas(
                    kind = visual.kind,
                    rarity = visual.rarity,
                    habitats = visual.habitats,
                    awakeningStage = visual.awakeningStage,
                    silhouette = visual.silhouette,
                    animated = !visual.silhouette,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            is InspectVisual.FishArt -> {
                CompendiumFishIllustrationCanvas(
                    species = visual.species,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            is InspectVisual.MonogramBadge -> {
                val badgeCol = parseComposeColor(visual.colorHex, accent)
                Text(
                    text = visual.text,
                    fontFamily = CinzelFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = badgeCol,
                )
            }
        }
    }
}

@Composable
fun InspectInfoButton(
    onClick: () -> Unit,
    contentDescription: String = "View full details",
    modifier: Modifier = Modifier,
    tint: Color? = null,
) {
    val t = LocalUiTokens.current
    IconButton(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
    ) {
        Icon(
            imageVector = Icons.Outlined.Info,
            contentDescription = contentDescription,
            tint = tint ?: t.accentText.copy(alpha = 0.85f),
            modifier = Modifier.size(19.dp),
        )
    }
}
