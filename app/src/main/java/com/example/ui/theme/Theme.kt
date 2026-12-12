package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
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

fun parseComposeColor(hex: String?, fallback: Color = Color(0xFFCBD5E1)): Color {
    if (hex.isNullOrBlank()) return fallback
    return try {
        Color(android.graphics.Color.parseColor(hex.trim()))
    } catch (_: Exception) {
        fallback
    }
}

fun qualityColor(quality: QualityTier?, isSuperior: Boolean = false): Color = when (quality) {
    QualityTier.LEGENDARY -> Color(0xFFF59E0B)
    QualityTier.MASTERWORK -> Color(0xFFC084FC)
    QualityTier.FINE -> Color(0xFF38BDF8)
    else -> if (isSuperior) Color(0xFF34D399) else Color(0xFFCBD5E1)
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
    val colorScheme = darkColorScheme(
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
    val resolvedShape = shape ?: RoundedCornerShape(t.radiusMd)
    Surface(
        modifier = modifier,
        shape = resolvedShape,
        color = if (elevated) t.bgElevated else t.bgSurface,
        border = BorderStroke(1.dp, if (accentBorder) t.accentBorder else t.borderDefault),
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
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
    val bg = accentColor ?: t.accent
    val fg = if (accentColor != null) Color.White else t.accentContrast
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.defaultMinSize(minWidth = 48.dp, minHeight = if (compact) 40.dp else 48.dp),
        shape = RoundedCornerShape(t.radiusSm),
        colors = ButtonDefaults.buttonColors(
            containerColor = bg,
            contentColor = fg,
            disabledContainerColor = t.bgElevated,
            disabledContentColor = t.textDim,
        ),
        contentPadding = PaddingValues(
            horizontal = if (compact) 12.dp else 16.dp,
            vertical = if (compact) 8.dp else 12.dp,
        ),
    ) {
        if (leadingIcon != null) {
            leadingIcon()
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text,
            fontFamily = JakartaFamily,
            fontWeight = FontWeight.Bold,
            fontSize = if (compact) 13.sp else 14.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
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
    val resolvedBorder = when {
        borderColor != null -> borderColor
        selected -> t.accentBorder
        else -> t.borderStrong
    }
    val resolvedBg = if (selected) t.accentSubtle else t.bgElevated
    val resolvedText = textColor ?: if (selected) t.accentText else t.textPrimary
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.defaultMinSize(minWidth = 48.dp, minHeight = if (compact) 40.dp else 48.dp),
        shape = RoundedCornerShape(t.radiusSm),
        border = BorderStroke(1.dp, if (enabled) resolvedBorder else t.borderSubtle),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = resolvedBg,
            contentColor = resolvedText,
            disabledContainerColor = t.bgSurface,
            disabledContentColor = t.textDim,
        ),
        contentPadding = PaddingValues(
            horizontal = if (compact) 10.dp else 14.dp,
            vertical = if (compact) 6.dp else 10.dp,
        ),
    ) {
        if (leadingIcon != null) {
            leadingIcon()
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = text,
            fontFamily = JakartaFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = if (compact) 12.5.sp else 14.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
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
    val c = color ?: t.accentText
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(t.radiusSm))
            .background(c.copy(alpha = 0.18f))
            .border(1.dp, c.copy(alpha = 0.5f), RoundedCornerShape(t.radiusSm))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = c,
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
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(999.dp))
            .background(trackColor ?: t.bgCanvas),
    ) {
        if (clamped > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(clamped)
                    .clip(RoundedCornerShape(999.dp))
                    .background(color),
            )
        }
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
    val shape = RoundedCornerShape(t.radiusSm)
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 40.dp)
            .clip(shape)
            .background(if (selected) t.accentSubtle else t.bgSurface)
            .border(1.dp, if (selected) t.accentBorder else t.borderSubtle, shape)
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(
            text = label,
            color = if (selected) t.accentText else t.textMuted,
            fontFamily = JakartaFamily,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 13.5.sp,
            maxLines = 1,
        )
        if (!badge.isNullOrEmpty()) {
            Text(
                text = badge,
                color = if (selected) t.accent else t.textDim,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.5.sp,
            )
        }
    }
}
