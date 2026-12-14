package com.example.ui.modals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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
import com.example.game.SettingsTab
import com.example.game.audio.sfx
import com.example.game.engine.SettingsManager
import com.example.game.model.*
import com.example.ui.inspector.*
import com.example.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun SettingsModal(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
    settings: GameSettings,
    onClose: () -> Unit,
) {
    val t = LocalUiTokens.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
            shape = RoundedCornerShape(t.radiusLg),
            color = t.modalBg,
            border = BorderStroke(1.5.dp, t.accentBorder),
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = t.formatTitle("Settings & Interface"),
                        color = t.textTitle,
                        fontFamily = t.displayFontFamily(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onClose, modifier = Modifier.testTag("settings_close_button")) {
                        Icon(Icons.Default.Close, contentDescription = "Close Settings", tint = t.textSecondary)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SettingsTab.entries.forEach { tab ->
                        RpgTabPill(
                            label = tab.label,
                            selected = uiState.settingsTab == tab,
                            onClick = { viewModel.setSettingsTab(tab) },
                            modifier = Modifier.testTag("settings_tab_${tab.name.lowercase()}"),
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (uiState.settingsTab) {
                        SettingsTab.AUDIO -> AudioSettingsTab(viewModel, settings)
                        SettingsTab.GRAPHICS -> GraphicsSettingsTab(viewModel, settings)
                        SettingsTab.THEME -> ThemeSettingsTab(viewModel, settings)
                        SettingsTab.DEBUG -> DebugTabPanel(viewModel, uiState, settings)
                    }
                }
            }
        }
    }
}

@Composable
private fun AudioSettingsTab(viewModel: GameViewModel, settings: GameSettings) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            RpgPanelCard {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Audio & Adaptive Soundtrack",
                        color = t.accentText,
                        fontFamily = CinzelFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f),
                    )
                    InspectInfoButton(
                        onClick = {
                            inspector.show(
                                buildGenericInfoDetail(
                                    title = "Audio & Adaptive Soundtrack",
                                    subtitle = "Synthesized Sound Buses & Reactive Score",
                                    accentHex = "#67E8F9",
                                    monogram = "♫",
                                    paragraphs = listOf(
                                        "Realms of Valenford synthesizes its entire soundtrack, voice murmurs, combat impacts, and nature ambience in real time without pre-recorded audio bloat.",
                                    ),
                                    sections = listOf(
                                        DetailSection(
                                            heading = "Channel & Music Controls",
                                            rows = listOf(
                                                DetailRow("Master & Mute", "Global gain limiter across music, SFX, and world ambience.", DetailTone.ACCENT),
                                                DetailRow("Adaptive Harp & Strings", "Shifts seamlessly between Town Day/Night, 5 Frontier Biomes, Dungeons, Active Combat, and Boss Phases I–III.", DetailTone.GOLD),
                                                DetailRow("SFX Volume", "Controls sword clashes, spells, footsteps, anvil strikes, and UI chimes.", DetailTone.POSITIVE),
                                                DetailRow("Ambience Volume", "Adjusts wind, rain, coastal surf, tavern hearth crackle, and forest birdsong.", DetailTone.NEUTRAL),
                                            ),
                                        ),
                                    ),
                                ),
                            )
                        },
                        contentDescription = "Inspect Audio Settings",
                        modifier = Modifier.testTag("settings_audio_info_button"),
                    )
                }
                SettingSwitchRow("Mute All Audio", settings.muted, "settings_mute_switch") { v ->
                    viewModel.updateSettings { it.copy(muted = v) }
                }
                SettingSwitchRow("Procedural Harp Music", settings.musicEnabled, "settings_music_switch") { v ->
                    viewModel.updateSettings { it.copy(musicEnabled = v) }
                }
                SettingSliderRow("Master Volume", settings.masterVolume, 0..100, "%") { v ->
                    viewModel.updateSettings { it.copy(masterVolume = v) }
                }
                SettingSliderRow("Music Volume", settings.musicVolume, 0..100, "%") { v ->
                    viewModel.updateSettings { it.copy(musicVolume = v) }
                }
                SettingSliderRow("SFX Volume", settings.sfxVolume, 0..100, "%") { v ->
                    viewModel.updateSettings { it.copy(sfxVolume = v) }
                }
                SettingSliderRow("Ambience Volume", settings.ambientVolume, 0..100, "%") { v ->
                    viewModel.updateSettings { it.copy(ambientVolume = v) }
                }
                Spacer(Modifier.height(6.dp))
                RpgOutlineButton(
                    text = "Test Anvil Chime",
                    compact = true,
                    onClick = { sfx.anvilStrike(2) },
                    modifier = Modifier.testTag("settings_test_audio_button"),
                )
            }
        }
    }
}

@Composable
private fun GraphicsSettingsTab(viewModel: GameViewModel, settings: GameSettings) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            RpgPanelCard {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Lighting, Performance & HUD",
                        color = t.accentText,
                        fontFamily = CinzelFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f),
                    )
                    InspectInfoButton(
                        onClick = {
                            inspector.show(
                                buildGenericInfoDetail(
                                    title = "Graphics, Lighting & HUD",
                                    subtitle = "Visual Fidelity & Battery Optimization",
                                    accentHex = "#E5B94C",
                                    monogram = "☀",
                                    paragraphs = listOf(
                                        "Tune real-time lantern illumination, night shadow density, tile render horizon, and overlay visibility to suit your screen and battery budget.",
                                    ),
                                    sections = listOf(
                                        DetailSection(
                                            heading = "Display Controls",
                                            rows = listOf(
                                                DetailRow("Lighting Intensity & Bloom", "Scales torch/lantern glow and arcane spell highlights during dusk, night, and dungeon dives.", DetailTone.GOLD),
                                                DetailRow("Shadow Opacity", "Controls how deep twilight and night darkness render around unlit tiles.", DetailTone.NEUTRAL),
                                                DetailRow("Render Distance", "Adjusts active tile radius drawn around your hero (12–32 tiles).", DetailTone.ACCENT),
                                                DetailRow("Fast Lighting (Battery Mode)", "Uses lighter single-pass illumination to extend battery life on mobile devices.", DetailTone.POSITIVE),
                                                DetailRow("HUD Info Boxes & Tutorial", "Toggles the compact status vitals/tracked skill strip and beginner tutorial guide card.", DetailTone.NEUTRAL),
                                            ),
                                        ),
                                    ),
                                ),
                            )
                        },
                        contentDescription = "Inspect Graphics Settings",
                        modifier = Modifier.testTag("settings_graphics_info_button"),
                    )
                }
                SettingSliderRow("Lighting Intensity", settings.lightingIntensity, 50..180, "%") { v ->
                    viewModel.updateSettings { it.copy(lightingIntensity = v) }
                }
                SettingSliderRow("Shadow Opacity", settings.shadowOpacity, 10..90, "%") { v ->
                    viewModel.updateSettings { it.copy(shadowOpacity = v) }
                }
                SettingSliderRow("Render Distance", settings.renderDistance, 12..32, " tiles") { v ->
                    viewModel.updateSettings { it.copy(renderDistance = v) }
                }
                SettingSwitchRow("Lantern & Spell Bloom", settings.enableBloom, "settings_bloom_switch") { v ->
                    viewModel.updateSettings { it.copy(enableBloom = v) }
                }
                SettingSwitchRow("Fast Lighting (Battery Mode)", settings.fastLighting, "settings_fast_lighting_switch") { v ->
                    viewModel.updateSettings { it.copy(fastLighting = v) }
                }
                SettingSwitchRow("Show HUD Vitals & Tracked Skill", settings.showHudInfoBoxes, "settings_hud_boxes_switch") { v ->
                    viewModel.updateSettings { it.copy(showHudInfoBoxes = v) }
                }
                SettingSwitchRow("Show Beginner Tutorial", settings.showBeginnerTutorial, "settings_tutorial_switch") { v ->
                    viewModel.updateSettings { it.copy(showBeginnerTutorial = v) }
                }
            }
        }
    }
}

@Composable
private fun ThemeSettingsTab(viewModel: GameViewModel, settings: GameSettings) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "UI Theme Presets",
                    color = t.accentText,
                    fontFamily = CinzelFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f),
                )
                InspectInfoButton(
                    onClick = {
                        inspector.show(
                            buildGenericInfoDetail(
                                title = "UI Theme & Typography Studio",
                                subtitle = "Presets, Color Sliders & Window Geometry",
                                accentHex = "#C084FC",
                                monogram = "❖",
                                paragraphs = listOf(
                                    "Customize every panel, border, typography style, and popout dossier across Valenford with instant live preview.",
                                ),
                                sections = listOf(
                                    DetailSection(
                                        heading = "Customization Layers",
                                        rows = listOf(
                                            DetailRow("Theme Presets", "One-tap curated palettes (Obsidian Gold, Royal Sapphire, Sylvan Jade, Crimson Ember, etc.).", DetailTone.GOLD),
                                            DetailRow("Hue & Saturation", "Fine-tune accent trim and surface backdrop color temperatures.", DetailTone.ACCENT),
                                            DetailRow("Panel Opacity & Lightness", "Balance world-canvas see-through clarity against high-contrast text legibility.", DetailTone.POSITIVE),
                                            DetailRow("Corner, Font & Tone", "Switch between beveled/chamfered/crisp corners, Serif/Mono/Modern headings, and text warmth.", DetailTone.MAGIC),
                                        ),
                                    ),
                                ),
                            ),
                        )
                    },
                    contentDescription = "Inspect Theme Settings",
                    modifier = Modifier.testTag("settings_theme_info_button"),
                )
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SettingsManager.UI_PRESETS.forEach { preset ->
                    val selected = settings.uiThemePreset == preset.id
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("theme_preset_${preset.id.wire}")
                            .clickable { viewModel.applyThemePreset(preset) },
                        shape = RoundedCornerShape(t.radiusMd),
                        color = if (selected) t.accentSubtle else t.bgSurface,
                        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) t.accentBorder else t.borderDefault),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(Modifier.size(16.dp).clip(CircleShape).background(preset.previewSurfaceColor).border(1.dp, preset.previewBorderColor, CircleShape))
                                Box(Modifier.size(16.dp).clip(CircleShape).background(preset.previewAccentColor))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(preset.name, color = if (selected) t.accentText else t.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(preset.tagline, color = t.textMuted, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
        item {
            RpgPanelCard {
                Text("Fine-Tune Appearance", color = t.accentText, fontFamily = CinzelFamily, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                Spacer(Modifier.height(6.dp))
                SettingSliderRow("Accent Hue", settings.uiAccentHue, 0..359, "°") { v ->
                    viewModel.updateSettings { it.copy(uiAccentHue = v) }
                }
                SettingSliderRow("Accent Saturation", settings.uiAccentSaturation, 20..100, "%") { v ->
                    viewModel.updateSettings { it.copy(uiAccentSaturation = v) }
                }
                SettingSliderRow("Surface Hue", settings.uiSurfaceHue, 0..359, "°") { v ->
                    viewModel.updateSettings { it.copy(uiSurfaceHue = v) }
                }
                SettingSliderRow("Surface Lightness", settings.uiSurfaceLightness, 5..24, "%") { v ->
                    viewModel.updateSettings { it.copy(uiSurfaceLightness = v) }
                }
                SettingSliderRow("Panel Opacity", settings.uiBackgroundOpacity, 60..100, "%") { v ->
                    viewModel.updateSettings { it.copy(uiBackgroundOpacity = v) }
                }
                Spacer(Modifier.height(6.dp))
                Text("Corner Geometry", color = t.textSecondary, fontSize = 11.5.sp)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    UiCornerStyle.entries.forEach { cs ->
                        RpgOutlineButton(
                            text = cs.wire.replaceFirstChar { it.uppercase() },
                            selected = settings.uiCornerStyle == cs,
                            compact = true,
                            onClick = { viewModel.updateSettings { it.copy(uiCornerStyle = cs) } },
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text("Display Font Style", color = t.textSecondary, fontSize = 11.5.sp)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    UiFontStyle.entries.forEach { fs ->
                        RpgOutlineButton(
                            text = fs.wire.replaceFirstChar { it.uppercase() },
                            selected = settings.uiFontStyle == fs,
                            compact = true,
                            onClick = { viewModel.updateSettings { it.copy(uiFontStyle = fs) } },
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text("Text Tone", color = t.textSecondary, fontSize = 11.5.sp)
                Spacer(Modifier.height(4.dp))
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    UiTextTone.entries.forEach { tt ->
                        RpgOutlineButton(
                            text = tt.wire.replaceFirstChar { it.uppercase() },
                            selected = settings.uiTextTone == tt,
                            compact = true,
                            onClick = { viewModel.updateSettings { it.copy(uiTextTone = tt) } },
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun SettingSwitchRow(label: String, checked: Boolean, testTag: String, onCheckedChange: (Boolean) -> Unit) {
    val t = LocalUiTokens.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, color = t.textPrimary, fontSize = 12.5.sp, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange, modifier = Modifier.testTag(testTag))
    }
}

@Composable
internal fun SettingSliderRow(label: String, value: Int, range: IntRange, suffix: String, onValueChange: (Int) -> Unit) {
    val t = LocalUiTokens.current
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = t.textSecondary, fontSize = 12.sp)
            Text("$value$suffix", color = t.accentText, fontFamily = JetBrainsMonoFamily, fontSize = 11.sp)
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.roundToInt().coerceIn(range.first, range.last)) },
            valueRange = range.first.toFloat()..range.last.toFloat(),
        )
    }
}
