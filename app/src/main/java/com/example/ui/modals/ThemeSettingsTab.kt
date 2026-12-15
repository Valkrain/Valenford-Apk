package com.example.ui.modals

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameViewModel
import com.example.game.audio.sfx
import com.example.game.engine.SettingsManager
import com.example.game.engine.UiThemePreset
import com.example.game.model.*
import com.example.ui.inspector.*
import com.example.ui.theme.*

@Composable
internal fun ThemeSettingsTab(viewModel: GameViewModel, settings: GameSettings) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    val darkPalettes = remember { SettingsManager.UI_PRESETS.filter { !it.isLight } }
    val lightPalettes = remember { SettingsManager.UI_PRESETS.filter { it.isLight } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 12.dp),
    ) {
        // 1. Live Interactive Preview Card
        item {
            LiveThemePreviewCard(
                settings = settings,
                onInspectStudio = {
                    inspector.show(
                        buildGenericInfoDetail(
                            title = "Visual Theme & Color Studio",
                            subtitle = "Separate Textures from Colors",
                            accentHex = "#C084FC",
                            monogram = "❖",
                            paragraphs = listOf(
                                "Visual Themes transform Valenford's surface materials, borders, corner ornaments, buttons, and progress bars (Standard, Parchment, Forged Iron, 16-Bit Pixel Bevel, Stitched Leather, and Arcane Crystal).",
                                "Color Palettes and sliders recolor your active theme across both dark and sunlit light surfaces with automatic ink contrast—without changing the theme's textures.",
                            ),
                            sections = listOf(
                                DetailSection(
                                    heading = "How Theme Layers Work",
                                    rows = listOf(
                                        DetailRow("Visual Themes", "Sets surface texture, border craft, and button graphics, plus applies that theme's signature palette.", DetailTone.GOLD),
                                        DetailRow("Color Palettes", "Recolors surfaces, borders, text ink, and accents while keeping your current theme's textures intact.", DetailTone.ACCENT),
                                        DetailRow("Light & Dark Surfaces", "Slide Surface Lightness above 50% for sunlit paper or alabaster with automatic dark-ink readability.", DetailTone.POSITIVE),
                                    ),
                                ),
                            ),
                        ),
                    )
                },
            )
        }

        // 2. Visual Themes Section (Look, Textures & Button Graphics)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = t.formatTitle("Visual Themes (Textures & Graphics)"),
                    color = t.accentText,
                    fontFamily = t.displayFontFamily(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                )
                Text(
                    text = "Changes panel materials, borders, bars, and button art—also applies each theme's default palette.",
                    color = t.textMuted,
                    fontSize = 11.5.sp,
                )
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                UiVisualTheme.entries.forEach { visualTheme ->
                    val selected = settings.uiVisualTheme == visualTheme
                    val swatchTokens = remember(visualTheme) {
                        val defPreset = SettingsManager.presetById(visualTheme.defaultPresetId)
                        SettingsManager.computeThemeTokens(
                            GameSettings(
                                uiVisualTheme = visualTheme,
                                uiThemePreset = defPreset.id,
                                uiSurfaceHue = defPreset.surfaceHue,
                                uiSurfaceSaturation = defPreset.surfaceSat,
                                uiSurfaceLightness = defPreset.surfaceLight,
                                uiBorderContrast = defPreset.borderContrast,
                                uiBackgroundOpacity = defPreset.bgOpacity,
                                uiCornerStyle = defPreset.cornerStyle,
                                uiFontStyle = defPreset.fontStyle,
                                uiTextTone = defPreset.textTone,
                                uiAccentHue = defPreset.hue,
                                uiAccentSaturation = defPreset.sat,
                                uiAccentLightness = defPreset.light,
                            ),
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("visual_theme_${visualTheme.wire}")
                            .rpgThemedSurface(
                                tokens = t,
                                baseColor = if (selected) t.accentSubtle else t.bgSurface,
                                borderColor = if (selected) t.accentBorder else t.borderDefault,
                                kind = ThemedSurfaceKind.CARD,
                                cornerRadius = t.radiusMd,
                                borderWidth = if (selected) 1.5.dp else 1.dp,
                                accented = selected,
                            )
                            .clickable { viewModel.applyVisualTheme(visualTheme) }
                            .padding(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            VisualThemeSwatchCanvas(
                                tokens = swatchTokens,
                                modifier = Modifier.size(width = 58.dp, height = 42.dp),
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = visualTheme.label,
                                        color = if (selected) t.accentText else t.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (selected) {
                                        RpgChipBadge("ACTIVE", color = t.accentText, fontSize = 10.sp)
                                    }
                                }
                                Text(
                                    text = visualTheme.tagline,
                                    color = t.textMuted,
                                    fontSize = 11.5.sp,
                                    lineHeight = 15.sp,
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected Visual Theme",
                                    tint = t.accentText,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Color Palettes Section (Colors Only — Keeps Active Theme!)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = t.formatTitle("Color Palettes (Colors Only)"),
                    color = t.accentText,
                    fontFamily = t.displayFontFamily(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                )
                Text(
                    text = "Recolors ${settings.uiVisualTheme.label} without changing its textures or button graphics.",
                    color = t.textMuted,
                    fontSize = 11.5.sp,
                )
            }
        }

        item {
            RpgPanelCard(contentPadding = PaddingValues(10.dp)) {
                Text(
                    text = "Light Palettes (Auto Dark Ink)",
                    color = t.textSecondary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp,
                )
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    lightPalettes.forEach { preset ->
                        ColorPaletteRow(
                            preset = preset,
                            selected = settings.uiThemePreset == preset.id,
                            onClick = { viewModel.applyThemePreset(preset) },
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Dark Palettes",
                    color = t.textSecondary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp,
                )
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    darkPalettes.forEach { preset ->
                        ColorPaletteRow(
                            preset = preset,
                            selected = settings.uiThemePreset == preset.id,
                            onClick = { viewModel.applyThemePreset(preset) },
                        )
                    }
                }
            }
        }

        // 4. Fine-Tune Colors & Typography
        item {
            RpgPanelCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = t.formatTitle("Fine-Tune Colors & Type"),
                        color = t.accentText,
                        fontFamily = t.displayFontFamily(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                    )
                    RpgChipBadge(
                        text = if (t.isLightSurface) "LIGHT INK" else "DARK MODE",
                        color = t.accentText,
                        fontSize = 10.sp,
                    )
                }
                Spacer(Modifier.height(6.dp))

                SettingSliderRow("Accent Hue", settings.uiAccentHue, 0..359, "°") { v ->
                    viewModel.updateSettings { it.copy(uiThemePreset = UiThemePresetId.CUSTOM, uiAccentHue = v) }
                }
                SettingSliderRow("Accent Saturation", settings.uiAccentSaturation, 20..100, "%") { v ->
                    viewModel.updateSettings { it.copy(uiThemePreset = UiThemePresetId.CUSTOM, uiAccentSaturation = v) }
                }
                SettingSliderRow("Accent Lightness", settings.uiAccentLightness, 30..80, "%") { v ->
                    viewModel.updateSettings { it.copy(uiThemePreset = UiThemePresetId.CUSTOM, uiAccentLightness = v) }
                }
                SettingSliderRow("Surface Hue", settings.uiSurfaceHue, 0..359, "°") { v ->
                    viewModel.updateSettings { it.copy(uiThemePreset = UiThemePresetId.CUSTOM, uiSurfaceHue = v) }
                }
                SettingSliderRow("Surface Saturation", settings.uiSurfaceSaturation, 0..60, "%") { v ->
                    viewModel.updateSettings { it.copy(uiThemePreset = UiThemePresetId.CUSTOM, uiSurfaceSaturation = v) }
                }
                SettingSliderRow(
                    label = if (settings.uiSurfaceLightness >= 50) "Surface Lightness (Light)" else "Surface Lightness (Dark)",
                    value = settings.uiSurfaceLightness,
                    range = 5..92,
                    suffix = "%",
                ) { v ->
                    viewModel.updateSettings { it.copy(uiThemePreset = UiThemePresetId.CUSTOM, uiSurfaceLightness = v) }
                }
                SettingSliderRow("Border Contrast", settings.uiBorderContrast, 20..100, "%") { v ->
                    viewModel.updateSettings { it.copy(uiThemePreset = UiThemePresetId.CUSTOM, uiBorderContrast = v) }
                }
                SettingSliderRow("Panel Opacity", settings.uiBackgroundOpacity, 60..100, "%") { v ->
                    viewModel.updateSettings { it.copy(uiBackgroundOpacity = v) }
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (settings.uiVisualTheme == UiVisualTheme.PIXEL_BEVEL) {
                        "Corner Geometry (Stepped pixels active in 16-Bit theme)"
                    } else {
                        "Corner Geometry"
                    },
                    color = t.textSecondary,
                    fontSize = 11.5.sp,
                )
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    UiCornerStyle.entries.forEach { cs ->
                        RpgOutlineButton(
                            text = cs.label,
                            selected = settings.uiCornerStyle == cs,
                            compact = true,
                            onClick = { viewModel.updateSettings { it.copy(uiCornerStyle = cs) } },
                            modifier = Modifier.testTag("corner_style_${cs.wire}"),
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text("Display Font Style", color = t.textSecondary, fontSize = 11.5.sp)
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    UiFontStyle.entries.forEach { fs ->
                        RpgOutlineButton(
                            text = fs.label,
                            selected = settings.uiFontStyle == fs,
                            compact = true,
                            onClick = { viewModel.updateSettings { it.copy(uiFontStyle = fs) } },
                            modifier = Modifier.testTag("font_style_${fs.wire}"),
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text("Text Ink Tone", color = t.textSecondary, fontSize = 11.5.sp)
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    UiTextTone.entries.forEach { tt ->
                        RpgOutlineButton(
                            text = tt.label,
                            selected = settings.uiTextTone == tt,
                            compact = true,
                            onClick = { viewModel.updateSettings { it.copy(uiTextTone = tt) } },
                            modifier = Modifier.testTag("text_tone_${tt.wire}"),
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                RpgOutlineButton(
                    text = "Reset ${settings.uiVisualTheme.label} Default Colors",
                    compact = true,
                    onClick = { viewModel.resetActiveThemeDefaults() },
                    leadingIcon = { Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.fillMaxWidth().testTag("reset_theme_defaults_button"),
                )
            }
        }
    }
}

@Composable
private fun LiveThemePreviewCard(
    settings: GameSettings,
    onInspectStudio: () -> Unit,
) {
    val t = LocalUiTokens.current
    RpgPanelCard(
        modifier = Modifier.fillMaxWidth().testTag("theme_live_preview_card"),
        accentBorder = true,
        contentPadding = PaddingValues(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = t.formatTitle("Live Preview · ${settings.uiVisualTheme.label}"),
                    color = t.textTitle,
                    fontFamily = t.displayFontFamily(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Sample parchment/frame texture, ink contrast, bars, and tactile buttons.",
                    color = t.textSecondary,
                    fontSize = 11.5.sp,
                )
            }
            InspectInfoButton(
                onClick = onInspectStudio,
                contentDescription = "Inspect Theme Studio",
                modifier = Modifier.testTag("settings_theme_info_button"),
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            RpgChipBadge("LV 24", color = t.accentText)
            RpgChipBadge("MASTERWORK", color = qualityColor(QualityTier.MASTERWORK, isLightSurface = t.isLightSurface))
            Box(modifier = Modifier.weight(1f)) {
                RpgProgressBar(progress = 0.74f, color = RpgColors.HpBright, height = 8.dp)
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            RpgPrimaryButton(
                text = "Primary Action",
                compact = true,
                onClick = { sfx.click() },
                modifier = Modifier.weight(1f).testTag("theme_preview_primary_btn"),
            )
            RpgOutlineButton(
                text = "Secondary",
                compact = true,
                onClick = { sfx.click() },
                modifier = Modifier.weight(1f).testTag("theme_preview_outline_btn"),
            )
        }
    }
}

@Composable
private fun ColorPaletteRow(
    preset: UiThemePreset,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val t = LocalUiTokens.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("theme_preset_${preset.id.wire}")
            .rpgThemedSurface(
                tokens = t,
                baseColor = if (selected) t.accentSubtle else t.bgElevated,
                borderColor = if (selected) t.accentBorder else t.borderSubtle,
                kind = ThemedSurfaceKind.CHIP,
                cornerRadius = t.radiusSm,
                borderWidth = if (selected) 1.4.dp else 1.dp,
                accented = selected,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(preset.previewSurfaceColor)
                        .border(1.5.dp, preset.previewBorderColor, CircleShape),
                )
                Box(
                    Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(preset.previewAccentColor)
                        .border(1.dp, t.borderDefault, CircleShape),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = preset.name,
                        color = if (selected) t.accentText else t.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                    )
                    if (preset.isLight) {
                        RpgChipBadge("LIGHT", color = t.textSecondary, fontSize = 9.5.sp)
                    }
                }
                Text(
                    text = preset.tagline,
                    color = t.textMuted,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Active Color Palette",
                    tint = t.accentText,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}
