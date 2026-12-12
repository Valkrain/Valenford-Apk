package com.example.game.engine

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.model.*
import org.json.JSONObject
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class UiThemePreset(
    val id: UiThemePresetId,
    val name: String,
    val tagline: String,
    val surfaceHue: Int,
    val surfaceSat: Int,
    val surfaceLight: Int,
    val borderContrast: Int,
    val bgOpacity: Int,
    val cornerStyle: UiCornerStyle,
    val fontStyle: UiFontStyle,
    val textTone: UiTextTone,
    val hue: Int,
    val sat: Int,
    val light: Int,
    val previewSurfaceColor: Color,
    val previewBorderColor: Color,
    val previewAccentColor: Color,
)

data class UiThemeTokens(
    val accent: Color,
    val accentHover: Color,
    val accentActive: Color,
    val accentBorder: Color,
    val accentSubtle: Color,
    val accentGlow: Color,
    val accentText: Color,
    val accentContrast: Color,
    val bgCanvas: Color,
    val bgCanvasAlpha: Color,
    val bgSurface: Color,
    val bgFrame: Color,
    val modalBg: Color,
    val bgElevated: Color,
    val bgHover: Color,
    val bgHud: Color,
    val bgHudSubtle: Color,
    val borderSubtle: Color,
    val borderDefault: Color,
    val borderStrong: Color,
    val borderHover: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val textDim: Color,
    val textTitle: Color,
    val radiusSm: Dp,
    val radiusMd: Dp,
    val radiusLg: Dp,
    val fontStyle: UiFontStyle,
    val displayUppercase: Boolean,
    val displayLetterSpacing: TextUnit,
)

object SettingsManager {
    private const val PREFS_NAME = "valenford_settings_prefs"
    private const val SETTINGS_KEY = "valenford_settings_v1"

    val UI_PRESETS: List<UiThemePreset> = listOf(
        UiThemePreset(
            id = UiThemePresetId.FANTASY,
            name = "High Fantasy",
            tagline = "Oiled walnut panels, burnished bronze borders, and gilded amber.",
            surfaceHue = 28, surfaceSat = 24, surfaceLight = 11, borderContrast = 58, bgOpacity = 92,
            cornerStyle = UiCornerStyle.BALANCED, fontStyle = UiFontStyle.CLASSIC, textTone = UiTextTone.IVORY,
            hue = 42, sat = 68, light = 53,
            previewSurfaceColor = Color(0xFF251D16),
            previewBorderColor = Color(0xFF594735),
            previewAccentColor = Color(0xFFD4A33B),
        ),
        UiThemePreset(
            id = UiThemePresetId.GRIMDARK,
            name = "Grimdark",
            tagline = "Ashen ironstone, stark chiseled edges, and dried crimson ember.",
            surfaceHue = 348, surfaceSat = 11, surfaceLight = 6, borderContrast = 72, bgOpacity = 95,
            cornerStyle = UiCornerStyle.SHARP, fontStyle = UiFontStyle.GOTHIC, textTone = UiTextTone.BONE,
            hue = 354, sat = 70, light = 47,
            previewSurfaceColor = Color(0xFF131012),
            previewBorderColor = Color(0xFF433539),
            previewAccentColor = Color(0xFFCB2436),
        ),
        UiThemePreset(
            id = UiThemePresetId.SLATE,
            name = "Slate",
            tagline = "Cool graphite surfaces, clean steel hairlines, and glacier sky.",
            surfaceHue = 215, surfaceSat = 18, surfaceLight = 13, borderContrast = 50, bgOpacity = 92,
            cornerStyle = UiCornerStyle.SHARP, fontStyle = UiFontStyle.MODERN, textTone = UiTextTone.SILVER,
            hue = 204, sat = 78, light = 58,
            previewSurfaceColor = Color(0xFF1D242D),
            previewBorderColor = Color(0xFF3C495A),
            previewAccentColor = Color(0xFF40B3E7),
        ),
        UiThemePreset(
            id = UiThemePresetId.VERDANT,
            name = "Verdant Grove",
            tagline = "Deep elderwood moss, forest bark frames, and luminous jade.",
            surfaceHue = 150, surfaceSat = 22, surfaceLight = 9, borderContrast = 54, bgOpacity = 92,
            cornerStyle = UiCornerStyle.BALANCED, fontStyle = UiFontStyle.CLASSIC, textTone = UiTextTone.SAGE,
            hue = 152, sat = 64, light = 48,
            previewSurfaceColor = Color(0xFF14201A),
            previewBorderColor = Color(0xFF304A3D),
            previewAccentColor = Color(0xFF2CC982),
        ),
        UiThemePreset(
            id = UiThemePresetId.ARCANE,
            name = "Arcane Sanctum",
            tagline = "Midnight astral indigo, vaulted frames, and shimmering amethyst.",
            surfaceHue = 248, surfaceSat = 28, surfaceLight = 11, borderContrast = 64, bgOpacity = 90,
            cornerStyle = UiCornerStyle.ORNATE, fontStyle = UiFontStyle.CLASSIC, textTone = UiTextTone.SILVER,
            hue = 274, sat = 74, light = 60,
            previewSurfaceColor = Color(0xFF191729),
            previewBorderColor = Color(0xFF413B67),
            previewAccentColor = Color(0xFFA552E5),
        ),
        UiThemePreset(
            id = UiThemePresetId.BLOODFORGE,
            name = "Bloodforge",
            tagline = "Volcanic basalt, blackened forge-iron, and molten copper.",
            surfaceHue = 12, surfaceSat = 24, surfaceLight = 8, borderContrast = 66, bgOpacity = 94,
            cornerStyle = UiCornerStyle.SHARP, fontStyle = UiFontStyle.GOTHIC, textTone = UiTextTone.IVORY,
            hue = 20, sat = 84, light = 54,
            previewSurfaceColor = Color(0xFF1D1412),
            previewBorderColor = Color(0xFF4B332E),
            previewAccentColor = Color(0xFFEA6C28),
        ),
        UiThemePreset(
            id = UiThemePresetId.CHRONICLE,
            name = "Chronicle Tome",
            tagline = "Warm umber vellum, soft rounded corners, and antique brass.",
            surfaceHue = 34, surfaceSat = 26, surfaceLight = 15, borderContrast = 60, bgOpacity = 94,
            cornerStyle = UiCornerStyle.ORNATE, fontStyle = UiFontStyle.CLASSIC, textTone = UiTextTone.IVORY,
            hue = 38, sat = 62, light = 58,
            previewSurfaceColor = Color(0xFF332B20),
            previewBorderColor = Color(0xFF665640),
            previewAccentColor = Color(0xFFD5A852),
        ),
    )

    fun hslColor(hueDeg: Float, satPct: Float, lightPct: Float, alpha: Float = 1f): Color {
        val h = ((hueDeg % 360f) + 360f) % 360f
        val s = (satPct / 100f).coerceIn(0f, 1f)
        val l = (lightPct / 100f).coerceIn(0f, 1f)
        val c = (1f - abs(2f * l - 1f)) * s
        val x = c * (1f - abs((h / 60f) % 2f - 1f))
        val m = l - c / 2f
        val (r1, g1, b1) = when {
            h < 60f -> Triple(c, x, 0f)
            h < 120f -> Triple(x, c, 0f)
            h < 180f -> Triple(0f, c, x)
            h < 240f -> Triple(0f, x, c)
            h < 300f -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }
        return Color(
            red = (r1 + m).coerceIn(0f, 1f),
            green = (g1 + m).coerceIn(0f, 1f),
            blue = (b1 + m).coerceIn(0f, 1f),
            alpha = alpha.coerceIn(0f, 1f),
        )
    }

    fun computeThemeTokens(settings: GameSettings): UiThemeTokens {
        val h = settings.uiAccentHue.toFloat()
        val s = settings.uiAccentSaturation.toFloat()
        val l = settings.uiAccentLightness.toFloat()
        val sh = settings.uiSurfaceHue.toFloat()
        val ss = settings.uiSurfaceSaturation.toFloat()
        val sl = settings.uiSurfaceLightness.toFloat()
        val bc = settings.uiBorderContrast.toFloat()
        val bgOp = (settings.uiBackgroundOpacity / 100f).coerceIn(0.60f, 1.0f)
        val hudOp = (bgOp * 0.96f).coerceIn(0.55f, 0.96f)

        val accent = hslColor(h, s, l)
        val accentHover = hslColor(h, min(100f, s + 6f), min(88f, l + 7f))
        val accentActive = hslColor(h, min(100f, s + 8f), max(18f, l - 6f))
        val accentBorder = hslColor(h, s, l, 0.65f)
        val accentSubtle = hslColor(h, s, l, 0.18f)
        val accentGlow = hslColor(h, s, l, 0.34f)
        val accentText = hslColor(h, min(92f, max(18f, s + 10f)), min(94f, max(84f, l + 28f)))
        val contrast = if (l > 56f) Color(0xFF0E1014) else Color.White

        val bgCanvas = hslColor(sh, max(0f, ss - 3f), max(3f, sl - 3.5f))
        val bgCanvasAlpha = hslColor(sh, max(0f, ss - 3f), max(3f, sl - 3.5f), min(0.94f, bgOp))
        val bgSurface = hslColor(sh, ss, max(4f, sl - 1.5f))
        val bgFrame = hslColor(sh, ss, min(29f, sl + 1.5f))
        val modalBg = hslColor(sh, ss, min(29f, sl + 1.5f), bgOp)
        val bgElevated = hslColor(sh, max(0f, ss - 2f), min(35f, sl + 5.5f))
        val bgHover = hslColor(sh, max(0f, ss - 1f), min(40f, sl + 9.5f))
        val bgHud = hslColor(sh, ss, max(4f, sl - 1f), hudOp)
        val bgHudSubtle = hslColor(sh, ss, max(4f, sl - 1f), max(0.42f, hudOp * 0.62f))

        val bFactor = 0.35f + (bc / 100f) * 0.9f
        val bSat = min(55f, (ss * 1.15f).roundToInt().toFloat())
        val borderSubtle = hslColor(sh, bSat, min(38f, (sl + 5f * bFactor).roundToInt().toFloat()))
        val borderDefault = hslColor(sh, bSat, min(46f, (sl + 10f * bFactor).roundToInt().toFloat()))
        val borderStrong = hslColor(sh, bSat, min(54f, (sl + 16f * bFactor).roundToInt().toFloat()))
        val borderHover = hslColor(h, min(85f, (s * 0.78f).roundToInt().toFloat()), min(74f, (l + 6f).roundToInt().toFloat()), 0.65f)

        val (th, ts) = when (settings.uiTextTone) {
            UiTextTone.AUTO -> sh to min(18f, (ss * 0.55f).roundToInt().toFloat())
            UiTextTone.IVORY -> 38f to 22f
            UiTextTone.SILVER -> 214f to 16f
            UiTextTone.BONE -> 34f to 10f
            UiTextTone.SAGE -> 142f to 15f
        }
        val textPrimary = hslColor(th, ts, 90f)
        val textSecondary = hslColor(th, max(3f, ts - 2f), 78f)
        val textMuted = hslColor(th, max(2f, ts - 4f), 63f)
        val textDim = hslColor(th, max(2f, ts - 5f), 49f)

        val (rSm, rMd, rLg) = when (settings.uiCornerStyle) {
            UiCornerStyle.SHARP -> Triple(2.dp, 2.dp, 3.dp)
            UiCornerStyle.BALANCED -> Triple(4.dp, 6.dp, 8.dp)
            UiCornerStyle.ORNATE -> Triple(6.dp, 10.dp, 14.dp)
        }

        val (displayUpper, tracking) = when (settings.uiFontStyle) {
            UiFontStyle.CLASSIC -> false to 0.2.sp
            UiFontStyle.MODERN -> false to (-0.15).sp
            UiFontStyle.GOTHIC -> true to 0.8.sp
        }

        return UiThemeTokens(
            accent = accent,
            accentHover = accentHover,
            accentActive = accentActive,
            accentBorder = accentBorder,
            accentSubtle = accentSubtle,
            accentGlow = accentGlow,
            accentText = accentText,
            accentContrast = contrast,
            bgCanvas = bgCanvas,
            bgCanvasAlpha = bgCanvasAlpha,
            bgSurface = bgSurface,
            bgFrame = bgFrame,
            modalBg = modalBg,
            bgElevated = bgElevated,
            bgHover = bgHover,
            bgHud = bgHud,
            bgHudSubtle = bgHudSubtle,
            borderSubtle = borderSubtle,
            borderDefault = borderDefault,
            borderStrong = borderStrong,
            borderHover = borderHover,
            textPrimary = textPrimary,
            textSecondary = textSecondary,
            textMuted = textMuted,
            textDim = textDim,
            textTitle = accentText,
            radiusSm = rSm,
            radiusMd = rMd,
            radiusLg = rLg,
            fontStyle = settings.uiFontStyle,
            displayUppercase = displayUpper,
            displayLetterSpacing = tracking,
        )
    }

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadStoredSettings(context: Context): GameSettings {
        val defaults = GameSettings()
        return try {
            val raw = prefs(context).getString(SETTINGS_KEY, null) ?: return defaults
            val p = JSONObject(raw)
            val presetId = UiThemePresetId.fromWire(p.optString("uiThemePreset", defaults.uiThemePreset.wire))
            val matched = UI_PRESETS.firstOrNull { it.id == presetId }
            val fallbackSH = matched?.surfaceHue ?: defaults.uiSurfaceHue
            val fallbackSS = matched?.surfaceSat ?: defaults.uiSurfaceSaturation
            val fallbackSL = matched?.surfaceLight ?: defaults.uiSurfaceLightness
            val fallbackBC = matched?.borderContrast ?: defaults.uiBorderContrast
            val fallbackCorner = matched?.cornerStyle ?: defaults.uiCornerStyle
            val fallbackFont = matched?.fontStyle ?: defaults.uiFontStyle
            val fallbackTone = matched?.textTone ?: defaults.uiTextTone

            GameSettings(
                masterVolume = p.optInt("masterVolume", defaults.masterVolume).coerceIn(0, 100),
                musicVolume = p.optInt("musicVolume", defaults.musicVolume).coerceIn(0, 100),
                sfxVolume = p.optInt("sfxVolume", defaults.sfxVolume).coerceIn(0, 100),
                ambientVolume = p.optInt("ambientVolume", defaults.ambientVolume).coerceIn(0, 100),
                musicEnabled = p.optBoolean("musicEnabled", defaults.musicEnabled),
                muted = p.optBoolean("muted", defaults.muted),
                lightingIntensity = p.optInt("lightingIntensity", defaults.lightingIntensity).coerceIn(50, 180),
                shadowOpacity = p.optInt("shadowOpacity", defaults.shadowOpacity).coerceIn(10, 90),
                renderDistance = p.optInt("renderDistance", defaults.renderDistance).coerceIn(12, 32),
                enableBloom = p.optBoolean("enableBloom", defaults.enableBloom),
                fastLighting = p.optBoolean("fastLighting", defaults.fastLighting),
                uiThemePreset = presetId,
                uiSurfaceHue = ((p.optInt("uiSurfaceHue", fallbackSH) % 360) + 360) % 360,
                uiSurfaceSaturation = p.optInt("uiSurfaceSaturation", fallbackSS).coerceIn(0, 48),
                uiSurfaceLightness = p.optInt("uiSurfaceLightness", fallbackSL).coerceIn(5, 24),
                uiBorderContrast = p.optInt("uiBorderContrast", fallbackBC).coerceIn(20, 100),
                uiBackgroundOpacity = p.optInt("uiBackgroundOpacity", defaults.uiBackgroundOpacity).coerceIn(60, 100),
                uiCornerStyle = UiCornerStyle.fromWire(p.optString("uiCornerStyle", fallbackCorner.wire)) ?: fallbackCorner,
                uiFontStyle = UiFontStyle.fromWire(p.optString("uiFontStyle", fallbackFont.wire)) ?: fallbackFont,
                uiTextTone = UiTextTone.fromWire(p.optString("uiTextTone", fallbackTone.wire)) ?: fallbackTone,
                uiAccentHue = ((p.optInt("uiAccentHue", defaults.uiAccentHue) % 360) + 360) % 360,
                uiAccentSaturation = p.optInt("uiAccentSaturation", defaults.uiAccentSaturation).coerceIn(20, 100),
                uiAccentLightness = p.optInt("uiAccentLightness", defaults.uiAccentLightness).coerceIn(30, 80),
                debugUnlocked = false,
                showHudInfoBoxes = p.optBoolean("showHudInfoBoxes", defaults.showHudInfoBoxes),
                showBeginnerTutorial = p.optBoolean("showBeginnerTutorial", defaults.showBeginnerTutorial),
            )
        } catch (_: Exception) {
            defaults
        }
    }

    fun saveStoredSettings(context: Context, settings: GameSettings) {
        try {
            val obj = JSONObject().apply {
                put("masterVolume", settings.masterVolume)
                put("musicVolume", settings.musicVolume)
                put("sfxVolume", settings.sfxVolume)
                put("ambientVolume", settings.ambientVolume)
                put("musicEnabled", settings.musicEnabled)
                put("muted", settings.muted)
                put("lightingIntensity", settings.lightingIntensity)
                put("shadowOpacity", settings.shadowOpacity)
                put("renderDistance", settings.renderDistance)
                put("enableBloom", settings.enableBloom)
                put("fastLighting", settings.fastLighting)
                put("uiThemePreset", settings.uiThemePreset.wire)
                put("uiSurfaceHue", settings.uiSurfaceHue)
                put("uiSurfaceSaturation", settings.uiSurfaceSaturation)
                put("uiSurfaceLightness", settings.uiSurfaceLightness)
                put("uiBorderContrast", settings.uiBorderContrast)
                put("uiBackgroundOpacity", settings.uiBackgroundOpacity)
                put("uiCornerStyle", settings.uiCornerStyle.wire)
                put("uiFontStyle", settings.uiFontStyle.wire)
                put("uiTextTone", settings.uiTextTone.wire)
                put("uiAccentHue", settings.uiAccentHue)
                put("uiAccentSaturation", settings.uiAccentSaturation)
                put("uiAccentLightness", settings.uiAccentLightness)
                put("debugUnlocked", false)
                put("showHudInfoBoxes", settings.showHudInfoBoxes)
                put("showBeginnerTutorial", settings.showBeginnerTutorial)
            }
            prefs(context).edit().putString(SETTINGS_KEY, obj.toString()).apply()
        } catch (_: Exception) {
            // ignore storage errors
        }
    }
}
