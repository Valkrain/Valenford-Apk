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
    val isLight: Boolean = false,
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
    val visualTheme: UiVisualTheme,
    val isLightSurface: Boolean,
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
    val surfaceHighlight: Color,
    val surfaceShadow: Color,
    val textureInk: Color,
    val metalTrim: Color,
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
        // Dark Curated Palettes
        UiThemePreset(
            id = UiThemePresetId.FANTASY,
            name = "High Fantasy",
            tagline = "Oiled walnut panels, burnished bronze borders, and gilded amber.",
            isLight = false,
            surfaceHue = 28, surfaceSat = 24, surfaceLight = 11, borderContrast = 58, bgOpacity = 92,
            cornerStyle = UiCornerStyle.BALANCED, fontStyle = UiFontStyle.CLASSIC, textTone = UiTextTone.IVORY,
            hue = 42, sat = 68, light = 53,
            previewSurfaceColor = Color(0xFF251D16),
            previewBorderColor = Color(0xFF594735),
            previewAccentColor = Color(0xFFD4A33B),
        ),
        UiThemePreset(
            id = UiThemePresetId.SADDLE_LEATHER,
            name = "Burnished Saddle",
            tagline = "Rich chestnut leather, warm oak trim, and antique brass.",
            isLight = false,
            surfaceHue = 24, surfaceSat = 36, surfaceLight = 14, borderContrast = 66, bgOpacity = 95,
            cornerStyle = UiCornerStyle.BALANCED, fontStyle = UiFontStyle.CLASSIC, textTone = UiTextTone.IVORY,
            hue = 38, sat = 72, light = 52,
            previewSurfaceColor = Color(0xFF302016),
            previewBorderColor = Color(0xFF6B4B33),
            previewAccentColor = Color(0xFFDC9B2E),
        ),
        UiThemePreset(
            id = UiThemePresetId.CLASSIC_REALM,
            name = "Classic Realm",
            tagline = "Midnight royal navy, chiseled steel edges, and sovereign gold.",
            isLight = false,
            surfaceHue = 226, surfaceSat = 34, surfaceLight = 14, borderContrast = 76, bgOpacity = 96,
            cornerStyle = UiCornerStyle.SHARP, fontStyle = UiFontStyle.CLASSIC, textTone = UiTextTone.IVORY,
            hue = 45, sat = 84, light = 56,
            previewSurfaceColor = Color(0xFF171E30),
            previewBorderColor = Color(0xFF42527A),
            previewAccentColor = Color(0xFFEDBC31),
        ),
        UiThemePreset(
            id = UiThemePresetId.GRIMDARK,
            name = "Grimdark",
            tagline = "Ashen ironstone, stark chiseled edges, and dried crimson ember.",
            isLight = false,
            surfaceHue = 348, surfaceSat = 11, surfaceLight = 6, borderContrast = 72, bgOpacity = 95,
            cornerStyle = UiCornerStyle.SHARP, fontStyle = UiFontStyle.GOTHIC, textTone = UiTextTone.BONE,
            hue = 354, sat = 70, light = 47,
            previewSurfaceColor = Color(0xFF131012),
            previewBorderColor = Color(0xFF433539),
            previewAccentColor = Color(0xFFCB2436),
        ),
        UiThemePreset(
            id = UiThemePresetId.SLATE,
            name = "Glacier Slate",
            tagline = "Cool graphite surfaces, clean steel hairlines, and glacier sky.",
            isLight = false,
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
            isLight = false,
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
            isLight = false,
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
            isLight = false,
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
            isLight = false,
            surfaceHue = 34, surfaceSat = 26, surfaceLight = 15, borderContrast = 60, bgOpacity = 94,
            cornerStyle = UiCornerStyle.ORNATE, fontStyle = UiFontStyle.CLASSIC, textTone = UiTextTone.IVORY,
            hue = 38, sat = 62, light = 58,
            previewSurfaceColor = Color(0xFF332B20),
            previewBorderColor = Color(0xFF665640),
            previewAccentColor = Color(0xFFD5A852),
        ),
        // Light Curated Palettes (auto-ink contrast!)
        UiThemePreset(
            id = UiThemePresetId.SUNLIT_VELLUM,
            name = "Sunlit Vellum",
            tagline = "Warm aged cream paper, dark sepia ink, and crimson-gold wax seal.",
            isLight = true,
            surfaceHue = 38, surfaceSat = 38, surfaceLight = 86, borderContrast = 68, bgOpacity = 96,
            cornerStyle = UiCornerStyle.ORNATE, fontStyle = UiFontStyle.CLASSIC, textTone = UiTextTone.BONE,
            hue = 14, sat = 66, light = 42,
            previewSurfaceColor = Color(0xFFE8DEC9),
            previewBorderColor = Color(0xFF8C7351),
            previewAccentColor = Color(0xFFB34324),
        ),
        UiThemePreset(
            id = UiThemePresetId.ALABASTER,
            name = "Carved Alabaster",
            tagline = "Bright limestone ivory, charcoal ink, and royal sapphire trim.",
            isLight = true,
            surfaceHue = 212, surfaceSat = 14, surfaceLight = 89, borderContrast = 62, bgOpacity = 96,
            cornerStyle = UiCornerStyle.BALANCED, fontStyle = UiFontStyle.MODERN, textTone = UiTextTone.SILVER,
            hue = 218, sat = 68, light = 44,
            previewSurfaceColor = Color(0xFFE0E4E9),
            previewBorderColor = Color(0xFF6F7B8A),
            previewAccentColor = Color(0xFF245DC0),
        ),
        UiThemePreset(
            id = UiThemePresetId.ROSE_IVORY,
            name = "Illuminated Manuscript",
            tagline = "Warm parchment linen, deep ink, and imperial burgundy accents.",
            isLight = true,
            surfaceHue = 28, surfaceSat = 30, surfaceLight = 88, borderContrast = 64, bgOpacity = 96,
            cornerStyle = UiCornerStyle.ORNATE, fontStyle = UiFontStyle.CLASSIC, textTone = UiTextTone.IVORY,
            hue = 342, sat = 62, light = 42,
            previewSurfaceColor = Color(0xFFECE1D5),
            previewBorderColor = Color(0xFF8C725E),
            previewAccentColor = Color(0xFFAD294D),
        ),
    )

    fun presetById(id: UiThemePresetId): UiThemePreset =
        UI_PRESETS.firstOrNull { it.id == id } ?: UI_PRESETS.first()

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
        val sl = settings.uiSurfaceLightness.toFloat().coerceIn(5f, 92f)
        val bc = settings.uiBorderContrast.toFloat()
        val bgOp = (settings.uiBackgroundOpacity / 100f).coerceIn(0.60f, 1.0f)
        val hudOp = (bgOp * 0.96f).coerceIn(0.55f, 0.96f)
        val isLight = sl >= 50f

        val effectiveAccentLight = if (isLight) l.coerceIn(28f, 52f) else l
        val accent = hslColor(h, s, effectiveAccentLight)
        val accentHover = hslColor(h, min(100f, s + 6f), if (isLight) max(20f, effectiveAccentLight - 6f) else min(88f, l + 7f))
        val accentActive = hslColor(h, min(100f, s + 8f), max(16f, effectiveAccentLight - 10f))
        val accentBorder = hslColor(
            h,
            s,
            if (isLight) max(24f, effectiveAccentLight - 6f) else l,
            if (isLight) 0.78f else 0.65f,
        )
        val accentSubtle = hslColor(h, s, effectiveAccentLight, if (isLight) 0.14f else 0.18f)
        val accentGlow = hslColor(h, s, effectiveAccentLight, if (isLight) 0.24f else 0.34f)
        val accentText = if (isLight) {
            hslColor(h, min(92f, max(32f, s + 10f)), min(36f, max(20f, effectiveAccentLight - 10f)))
        } else {
            hslColor(h, min(92f, max(18f, s + 10f)), min(94f, max(84f, l + 28f)))
        }
        val contrast = if (effectiveAccentLight > 56f) Color(0xFF0E1014) else Color.White

        val bFactor = 0.35f + (bc / 100f) * 0.9f
        val bSat = min(58f, (ss * 1.15f).roundToInt().toFloat())

        val bgCanvas: Color
        val bgCanvasAlpha: Color
        val bgSurface: Color
        val bgFrame: Color
        val modalBg: Color
        val bgElevated: Color
        val bgHover: Color
        val bgHud: Color
        val bgHudSubtle: Color
        val borderSubtle: Color
        val borderDefault: Color
        val borderStrong: Color
        val borderHover: Color
        val surfaceHighlight: Color
        val surfaceShadow: Color
        val textureInk: Color
        val metalTrim: Color

        if (isLight) {
            bgCanvas = hslColor(sh, min(60f, ss + 3f), max(42f, sl - 8f))
            bgCanvasAlpha = hslColor(sh, min(60f, ss + 3f), max(42f, sl - 8f), min(0.96f, bgOp))
            bgSurface = hslColor(sh, ss, sl)
            bgFrame = hslColor(sh, max(0f, ss - 2f), min(95f, sl + 2.5f))
            modalBg = hslColor(sh, max(0f, ss - 2f), min(95f, sl + 2.5f), bgOp)
            bgElevated = hslColor(sh, max(0f, ss - 5f), min(97f, sl + 5.5f))
            bgHover = hslColor(sh, min(60f, ss + 2f), max(44f, sl - 4.5f))
            bgHud = hslColor(sh, ss, min(94f, sl + 1f), hudOp)
            bgHudSubtle = hslColor(sh, ss, min(94f, sl + 1f), max(0.54f, hudOp * 0.72f))

            borderSubtle = hslColor(sh, bSat, max(26f, sl - 14f * bFactor))
            borderDefault = hslColor(sh, bSat, max(20f, sl - 25f * bFactor))
            borderStrong = hslColor(sh, bSat, max(14f, sl - 37f * bFactor))
            borderHover = hslColor(h, min(85f, s * 0.85f), max(22f, effectiveAccentLight - 6f), 0.82f)

            surfaceHighlight = hslColor(sh, max(0f, ss - 10f), min(98.5f, sl + 9f))
            surfaceShadow = hslColor(sh, min(60f, ss + 6f), max(22f, sl - 22f))
            textureInk = hslColor(sh, min(42f, ss + 8f), max(16f, sl - 48f))
            metalTrim = hslColor(h, min(58f, s * 0.65f), max(26f, effectiveAccentLight - 4f))
        } else {
            bgCanvas = hslColor(sh, max(0f, ss - 3f), max(3f, sl - 3.5f))
            bgCanvasAlpha = hslColor(sh, max(0f, ss - 3f), max(3f, sl - 3.5f), min(0.94f, bgOp))
            bgSurface = hslColor(sh, ss, max(4f, sl - 1.5f))
            bgFrame = hslColor(sh, ss, min(46f, sl + 1.5f))
            modalBg = hslColor(sh, ss, min(46f, sl + 1.5f), bgOp)
            bgElevated = hslColor(sh, max(0f, ss - 2f), min(49f, sl + 5.5f))
            bgHover = hslColor(sh, max(0f, ss - 1f), min(52f, sl + 9.5f))
            bgHud = hslColor(sh, ss, max(4f, sl - 1f), hudOp)
            bgHudSubtle = hslColor(sh, ss, max(4f, sl - 1f), max(0.42f, hudOp * 0.62f))

            borderSubtle = hslColor(sh, bSat, min(58f, (sl + 5f * bFactor).roundToInt().toFloat()))
            borderDefault = hslColor(sh, bSat, min(64f, (sl + 10f * bFactor).roundToInt().toFloat()))
            borderStrong = hslColor(sh, bSat, min(72f, (sl + 16f * bFactor).roundToInt().toFloat()))
            borderHover = hslColor(h, min(85f, (s * 0.78f).roundToInt().toFloat()), min(74f, (l + 6f).roundToInt().toFloat()), 0.65f)

            surfaceHighlight = hslColor(sh, max(0f, ss - 4f), min(64f, sl + 18f))
            surfaceShadow = hslColor(sh, ss, max(2f, sl - 7f))
            textureInk = hslColor(sh, min(36f, ss + 4f), min(72f, sl + 26f))
            metalTrim = hslColor(h, min(58f, s * 0.58f), min(78f, max(54f, l + 8f)))
        }

        val (th, ts) = when (settings.uiTextTone) {
            UiTextTone.AUTO -> sh to min(22f, (ss * 0.55f).roundToInt().toFloat())
            UiTextTone.IVORY -> 36f to 24f
            UiTextTone.SILVER -> 214f to 18f
            UiTextTone.BONE -> 32f to 16f
            UiTextTone.SAGE -> 144f to 18f
        }
        val textPrimary: Color
        val textSecondary: Color
        val textMuted: Color
        val textDim: Color
        if (isLight) {
            textPrimary = hslColor(th, min(32f, ts + 6f), 13f)
            textSecondary = hslColor(th, min(28f, ts + 2f), 25f)
            textMuted = hslColor(th, max(4f, ts - 2f), 39f)
            textDim = hslColor(th, max(4f, ts - 4f), 51f)
        } else {
            textPrimary = hslColor(th, ts, 90f)
            textSecondary = hslColor(th, max(3f, ts - 2f), 78f)
            textMuted = hslColor(th, max(2f, ts - 4f), 63f)
            textDim = hslColor(th, max(2f, ts - 5f), 49f)
        }

        val (rSm, rMd, rLg) = when (settings.uiVisualTheme) {
            UiVisualTheme.PIXEL_BEVEL -> Triple(0.dp, 0.dp, 0.dp)
            else -> when (settings.uiCornerStyle) {
                UiCornerStyle.SHARP -> Triple(2.dp, 2.dp, 3.dp)
                UiCornerStyle.BALANCED -> Triple(4.dp, 6.dp, 8.dp)
                UiCornerStyle.ORNATE -> Triple(6.dp, 10.dp, 14.dp)
            }
        }

        val (displayUpper, tracking) = when (settings.uiFontStyle) {
            UiFontStyle.CLASSIC -> false to 0.2.sp
            UiFontStyle.MODERN -> false to (-0.15).sp
            UiFontStyle.GOTHIC -> true to 0.8.sp
        }

        return UiThemeTokens(
            visualTheme = settings.uiVisualTheme,
            isLightSurface = isLight,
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
            surfaceHighlight = surfaceHighlight,
            surfaceShadow = surfaceShadow,
            textureInk = textureInk,
            metalTrim = metalTrim,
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
            val visualTheme = UiVisualTheme.fromWire(p.optString("uiVisualTheme", defaults.uiVisualTheme.wire))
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
                hearthVolume = p.optInt("hearthVolume", defaults.hearthVolume).coerceIn(0, 100),
                anomalyVolume = p.optInt("anomalyVolume", defaults.anomalyVolume).coerceIn(0, 100),
                barkFrequency = BarkFrequency.fromWire(p.optString("barkFrequency", defaults.barkFrequency.wire)),
                musicEnabled = p.optBoolean("musicEnabled", defaults.musicEnabled),
                muted = p.optBoolean("muted", defaults.muted),
                lightingIntensity = p.optInt("lightingIntensity", defaults.lightingIntensity).coerceIn(50, 180),
                shadowOpacity = p.optInt("shadowOpacity", defaults.shadowOpacity).coerceIn(10, 90),
                renderDistance = p.optInt("renderDistance", defaults.renderDistance).coerceIn(12, 32),
                enableBloom = p.optBoolean("enableBloom", defaults.enableBloom),
                fastLighting = p.optBoolean("fastLighting", defaults.fastLighting),
                uiVisualTheme = visualTheme,
                uiThemePreset = presetId,
                uiSurfaceHue = ((p.optInt("uiSurfaceHue", fallbackSH) % 360) + 360) % 360,
                uiSurfaceSaturation = p.optInt("uiSurfaceSaturation", fallbackSS).coerceIn(0, 60),
                uiSurfaceLightness = p.optInt("uiSurfaceLightness", fallbackSL).coerceIn(5, 92),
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
                put("hearthVolume", settings.hearthVolume)
                put("anomalyVolume", settings.anomalyVolume)
                put("barkFrequency", settings.barkFrequency.wire)
                put("musicEnabled", settings.musicEnabled)
                put("muted", settings.muted)
                put("lightingIntensity", settings.lightingIntensity)
                put("shadowOpacity", settings.shadowOpacity)
                put("renderDistance", settings.renderDistance)
                put("enableBloom", settings.enableBloom)
                put("fastLighting", settings.fastLighting)
                put("uiVisualTheme", settings.uiVisualTheme.wire)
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
