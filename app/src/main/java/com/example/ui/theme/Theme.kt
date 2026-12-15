package com.example.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.engine.SettingsManager
import com.example.game.engine.UiThemeTokens
import com.example.game.model.GameSettings
import com.example.game.model.QualityTier
import com.example.game.model.UiFontStyle

val CinzelFamily = FontFamily(
    Font(R.font.cinzel, FontWeight.SemiBold),
    Font(R.font.cinzel, FontWeight.Bold),
)

val JakartaFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold),
)

val JetBrainsMonoFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.SemiBold),
)

val LocalUiTokens = staticCompositionLocalOf<UiThemeTokens> {
    SettingsManager.computeThemeTokens(GameSettings())
}

// Semantic RPG Colors
object RpgColors {
    val HpRed = Color(0xFFDC2626)
    val HpBright = Color(0xFFEF4444)
    val MpBlue = Color(0xFF2563EB)
    val MpBright = Color(0xFF38BDF8)
    val StamAmber = Color(0xFFD97706)
    val StamBright = Color(0xFFF59E0B)
    val Gold = Color(0xFFE5B94C)
    val Emerald = Color(0xFF10B981)
    val EmeraldLight = Color(0xFF34D399)
    val Violet = Color(0xFFA855F7)
    val Rose = Color(0xFFF43F5E)
    val Orange = Color(0xFFFB923C)
    val Cyan = Color(0xFF67E8F9)
}

/**
 * Ensures bright semantic/accent ink hues remain sharply readable when displayed over light
 * surfaces (such as Sunlit Vellum parchment or Carved Alabaster).
 */
fun readableInkColor(color: Color, isLightSurface: Boolean): Color {
    if (!isLightSurface) return color
    val lum = color.luminance()
    if (lum <= 0.34f) return color
    val factor = when {
        lum > 0.72f -> 0.38f
        lum > 0.55f -> 0.48f
        else -> 0.62f
    }
    return Color(
        red = (color.red * factor).coerceIn(0f, 1f),
        green = (color.green * factor).coerceIn(0f, 1f),
        blue = (color.blue * factor).coerceIn(0f, 1f),
        alpha = color.alpha,
    )
}

fun parseComposeColor(hex: String?, fallback: Color = Color(0xFFCBD5E1)): Color {
    if (hex.isNullOrBlank()) return fallback
    return try {
        Color(android.graphics.Color.parseColor(hex.trim()))
    } catch (_: Exception) {
        fallback
    }
}

fun qualityColor(quality: QualityTier?, isSuperior: Boolean = false, isLightSurface: Boolean = false): Color {
    val base = when (quality) {
        QualityTier.LEGENDARY -> Color(0xFFF59E0B)
        QualityTier.MASTERWORK -> Color(0xFFC084FC)
        QualityTier.FINE -> Color(0xFF38BDF8)
        else -> if (isSuperior) Color(0xFF34D399) else Color(0xFFCBD5E1)
    }
    return readableInkColor(base, isLightSurface)
}

fun UiThemeTokens.displayFontFamily(): FontFamily = when (fontStyle) {
    UiFontStyle.MODERN -> JakartaFamily
    UiFontStyle.CLASSIC, UiFontStyle.GOTHIC -> CinzelFamily
}

fun UiThemeTokens.formatTitle(raw: String): String =
    if (displayUppercase) raw.uppercase() else raw

@Composable
fun ValenfordTheme(
    tokens: UiThemeTokens,
    content: @Composable () -> Unit,
) {
    val displayFont = tokens.displayFontFamily()
    val colorScheme = if (tokens.isLightSurface) {
        lightColorScheme(
            primary = tokens.accent,
            onPrimary = tokens.accentContrast,
            primaryContainer = tokens.accentSubtle,
            onPrimaryContainer = tokens.accentText,
            secondary = tokens.borderStrong,
            onSecondary = tokens.textPrimary,
            background = tokens.bgCanvas,
            onBackground = tokens.textPrimary,
            surface = tokens.bgFrame,
            onSurface = tokens.textPrimary,
            surfaceVariant = tokens.bgElevated,
            onSurfaceVariant = tokens.textSecondary,
            outline = tokens.borderDefault,
            outlineVariant = tokens.borderSubtle,
            error = RpgColors.HpRed,
            onError = Color.White,
        )
    } else {
        darkColorScheme(
            primary = tokens.accent,
            onPrimary = tokens.accentContrast,
            primaryContainer = tokens.accentSubtle,
            onPrimaryContainer = tokens.accentText,
            secondary = tokens.borderStrong,
            onSecondary = tokens.textPrimary,
            background = tokens.bgCanvas,
            onBackground = tokens.textPrimary,
            surface = tokens.bgFrame,
            onSurface = tokens.textPrimary,
            surfaceVariant = tokens.bgElevated,
            onSurfaceVariant = tokens.textSecondary,
            outline = tokens.borderDefault,
            outlineVariant = tokens.borderSubtle,
            error = RpgColors.HpBright,
            onError = Color.White,
        )
    }

    val typography = Typography(
        displaySmall = TextStyle(
            fontFamily = displayFont,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            lineHeight = 32.sp,
            letterSpacing = tokens.displayLetterSpacing,
        ),
        headlineSmall = TextStyle(
            fontFamily = displayFont,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            lineHeight = 26.sp,
            letterSpacing = tokens.displayLetterSpacing,
        ),
        titleLarge = TextStyle(
            fontFamily = displayFont,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            lineHeight = 24.sp,
            letterSpacing = tokens.displayLetterSpacing,
        ),
        titleMedium = TextStyle(
            fontFamily = displayFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 22.sp,
            letterSpacing = tokens.displayLetterSpacing,
        ),
        titleSmall = TextStyle(
            fontFamily = JakartaFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.5.sp,
            lineHeight = 20.sp,
        ),
        bodyMedium = TextStyle(
            fontFamily = JakartaFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 14.5.sp,
            lineHeight = 20.sp,
        ),
        bodySmall = TextStyle(
            fontFamily = JakartaFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 18.sp,
        ),
        labelMedium = TextStyle(
            fontFamily = JakartaFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.5.sp,
            lineHeight = 18.sp,
        ),
        labelSmall = TextStyle(
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            lineHeight = 16.sp,
        ),
    )

    CompositionLocalProvider(LocalUiTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content,
        )
    }
}

/**
 * Shared outer frame for gameplay modals and inspector popouts, rendering the active
 * Visual Theme's material texture, ornate borders, rivets/stitching/scroll curls/pixel steps.
 */
@Composable
fun RpgModalFrame(
    modifier: Modifier = Modifier,
    backgroundColor: Color? = null,
    borderColor: Color? = null,
    cornerRadius: Dp? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val t = LocalUiTokens.current
    val resolvedBg = backgroundColor ?: t.modalBg
    val resolvedBorder = borderColor ?: t.accentBorder
    val resolvedRadius = cornerRadius ?: t.radiusLg
    Box(
        modifier = modifier.rpgThemedSurface(
            tokens = t,
            baseColor = resolvedBg,
            borderColor = resolvedBorder,
            kind = ThemedSurfaceKind.MODAL,
            cornerRadius = resolvedRadius,
            borderWidth = 1.5.dp,
            accented = true,
        ),
    ) {
        CompositionLocalProvider(LocalContentColor provides t.textPrimary) {
            content()
        }
    }
}

/**
 * Shared themed surface for HUD header bars, floating panels, action pods, and overlays.
 */
@Composable
fun RpgHudSurface(
    modifier: Modifier = Modifier,
    backgroundColor: Color? = null,
    borderColor: Color? = null,
    cornerRadius: Dp? = null,
    borderWidth: Dp = 1.2.dp,
    accented: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val t = LocalUiTokens.current
    Box(
        modifier = modifier.rpgThemedSurface(
            tokens = t,
            baseColor = backgroundColor ?: t.bgHud,
            borderColor = borderColor ?: t.borderStrong,
            kind = ThemedSurfaceKind.HUD,
            cornerRadius = cornerRadius ?: t.radiusMd,
            borderWidth = borderWidth,
            accented = accented,
        ),
    ) {
        CompositionLocalProvider(LocalContentColor provides t.textPrimary) {
            content()
        }
    }
}

@Composable
fun RpgPanelCard(
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
    accentBorder: Boolean = false,
    shape: Shape? = null,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val t = LocalUiTokens.current
    val bg = if (elevated) t.bgElevated else t.bgSurface
    val border = if (accentBorder) t.accentBorder else t.borderDefault
    Box(
        modifier = modifier.rpgThemedSurface(
            tokens = t,
            baseColor = bg,
            borderColor = border,
            kind = ThemedSurfaceKind.CARD,
            cornerRadius = t.radiusMd,
            borderWidth = if (accentBorder) 1.3.dp else 1.dp,
            accented = accentBorder,
        ),
    ) {
        CompositionLocalProvider(LocalContentColor provides t.textPrimary) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    }
}

@Composable
fun RpgPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    compact: Boolean = false,
    accentColor: Color? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val t = LocalUiTokens.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val rawBg = accentColor ?: t.accent
    val bg = if (enabled) rawBg else t.bgElevated
    val fg = when {
        !enabled -> t.textDim
        accentColor != null -> if (accentColor.luminance() > 0.56f) Color(0xFF0E1014) else Color.White
        else -> t.accentContrast
    }
    val border = if (enabled) {
        if (accentColor != null) accentColor else t.accentBorder
    } else {
        t.borderSubtle
    }

    Row(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = if (compact) 40.dp else 48.dp)
            .rpgThemedButton(
                tokens = t,
                fillColor = bg,
                borderColor = border,
                kind = ThemedButtonKind.PRIMARY,
                pressed = pressed,
                selected = false,
                enabled = enabled,
                cornerRadius = t.radiusSm,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = fg),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(
                horizontal = if (compact) 12.dp else 16.dp,
                vertical = if (compact) 8.dp else 12.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides fg) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = text,
                color = fg,
                fontFamily = JakartaFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 13.sp else 14.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun RpgOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean = false,
    compact: Boolean = false,
    borderColor: Color? = null,
    textColor: Color? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    val t = LocalUiTokens.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val resolvedBorder = when {
        !enabled -> t.borderSubtle
        borderColor != null -> readableInkColor(borderColor, t.isLightSurface)
        selected -> t.accentBorder
        else -> t.borderStrong
    }
    val resolvedBg = when {
        !enabled -> t.bgSurface
        selected -> t.accentSubtle
        else -> t.bgElevated
    }
    val resolvedText = when {
        !enabled -> t.textDim
        textColor != null -> readableInkColor(textColor, t.isLightSurface)
        selected -> t.accentText
        else -> t.textPrimary
    }

    Row(
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = if (compact) 40.dp else 48.dp)
            .rpgThemedButton(
                tokens = t,
                fillColor = resolvedBg,
                borderColor = resolvedBorder,
                kind = ThemedButtonKind.OUTLINE,
                pressed = pressed,
                selected = selected,
                enabled = enabled,
                cornerRadius = t.radiusSm,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = resolvedText),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(
                horizontal = if (compact) 10.dp else 14.dp,
                vertical = if (compact) 6.dp else 10.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides resolvedText) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(Modifier.width(6.dp))
            }
            Text(
                text = text,
                color = resolvedText,
                fontFamily = JakartaFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = if (compact) 12.5.sp else 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun RpgChipBadge(
    text: String,
    color: Color? = null,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 12.sp,
) {
    val t = LocalUiTokens.current
    val raw = color ?: t.accentText
    val ink = readableInkColor(raw, t.isLightSurface)
    Box(
        modifier = modifier
            .rpgThemedSurface(
                tokens = t,
                baseColor = ink.copy(alpha = if (t.isLightSurface) 0.13f else 0.18f),
                borderColor = ink.copy(alpha = if (t.isLightSurface) 0.58f else 0.50f),
                kind = ThemedSurfaceKind.CHIP,
                cornerRadius = t.radiusSm,
                borderWidth = 1.dp,
            )
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = ink,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = fontSize,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun RpgProgressBar(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
    height: Dp = 7.dp,
    trackColor: Color? = null,
) {
    val t = LocalUiTokens.current
    val resolvedTrack = trackColor ?: t.bgCanvas
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
    ) {
        drawThemedProgressBar(
            tokens = t,
            progress = progress,
            fillColor = color,
            trackColor = resolvedTrack,
        )
    }
}

@Composable
fun RpgTabPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: String? = null,
) {
    val t = LocalUiTokens.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val fill = if (selected) t.accentSubtle else t.bgSurface
    val border = if (selected) t.accentBorder else t.borderSubtle
    val labelColor = if (selected) t.accentText else t.textMuted

    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 40.dp)
            .rpgThemedButton(
                tokens = t,
                fillColor = fill,
                borderColor = border,
                kind = ThemedButtonKind.TAB,
                pressed = pressed,
                selected = selected,
                enabled = true,
                cornerRadius = t.radiusSm,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = labelColor),
                role = Role.Tab,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(
            text = label,
            color = labelColor,
            fontFamily = JakartaFamily,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 13.5.sp,
            maxLines = 1,
        )
        if (!badge.isNullOrEmpty()) {
            Text(
                text = badge,
                color = if (selected) readableInkColor(t.accent, t.isLightSurface) else t.textDim,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.5.sp,
            )
        }
    }
}
