package com.example.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.game.engine.UiThemeTokens
import com.example.game.model.UiVisualTheme
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.roundToInt

enum class ThemedSurfaceKind {
    MODAL,
    CARD,
    HUD,
    CHIP,
}

enum class ThemedButtonKind {
    PRIMARY,
    OUTLINE,
    TAB,
}

fun themedShapeFor(tokens: UiThemeTokens, radius: Dp): Shape =
    if (tokens.visualTheme == UiVisualTheme.PIXEL_BEVEL) {
        RoundedCornerShape(0.dp)
    } else {
        RoundedCornerShape(radius)
    }

/**
 * Deterministic fast hash for repeatable procedural grain without allocating Random instances per frame.
 */
private fun hash01(seed: Int): Float {
    var x = seed * 747796405 + 289133645
    x = ((x ushr ((x ushr 28) + 4)) xor x) * 277803737
    x = (x ushr 22) xor x
    return ((x and 0x7FFFFFFF).toFloat() / 0x7FFFFFFF.toFloat())
}

/**
 * Applies the active Visual Theme's procedural surface texture, border craft, and corner ornaments.
 * All geometry/patterns are cached via drawWithCache and tinted strictly from [tokens] so changing
 * colors recolors the material without altering its texture or geometry.
 */
fun Modifier.rpgThemedSurface(
    tokens: UiThemeTokens,
    baseColor: Color,
    borderColor: Color,
    kind: ThemedSurfaceKind,
    cornerRadius: Dp = when (kind) {
        ThemedSurfaceKind.MODAL -> tokens.radiusLg
        ThemedSurfaceKind.CARD, ThemedSurfaceKind.HUD -> tokens.radiusMd
        ThemedSurfaceKind.CHIP -> tokens.radiusSm
    },
    borderWidth: Dp = if (kind == ThemedSurfaceKind.MODAL) 1.5.dp else 1.dp,
    accented: Boolean = false,
): Modifier {
    val clipShape = themedShapeFor(tokens, cornerRadius)
    return this
        .clip(clipShape)
        .drawWithCache {
            val cr = if (tokens.visualTheme == UiVisualTheme.PIXEL_BEVEL) 0f else cornerRadius.toPx()
            val bw = borderWidth.toPx()
            onDrawBehind {
                drawThemedSurfaceInternal(
                    tokens = tokens,
                    baseColor = baseColor,
                    borderColor = borderColor,
                    kind = kind,
                    cornerPx = cr,
                    borderPx = bw,
                    accented = accented,
                )
            }
        }
}

/**
 * Applies the active Visual Theme's button texture, tactile bevel/stamp chrome, and pressed depth.
 */
fun Modifier.rpgThemedButton(
    tokens: UiThemeTokens,
    fillColor: Color,
    borderColor: Color,
    kind: ThemedButtonKind,
    pressed: Boolean = false,
    selected: Boolean = false,
    enabled: Boolean = true,
    cornerRadius: Dp = tokens.radiusSm,
): Modifier {
    val clipShape = themedShapeFor(tokens, cornerRadius)
    return this
        .clip(clipShape)
        .drawWithCache {
            val cr = if (tokens.visualTheme == UiVisualTheme.PIXEL_BEVEL) 0f else cornerRadius.toPx()
            onDrawBehind {
                drawThemedButtonInternal(
                    tokens = tokens,
                    fillColor = fillColor,
                    borderColor = borderColor,
                    kind = kind,
                    pressed = pressed,
                    selected = selected,
                    enabled = enabled,
                    cornerPx = cr,
                )
            }
        }
}

/**
 * Full-screen atmospheric backdrop texture for the Title screen so the entire landing experience
 * reflects the chosen material theme and color palette.
 */
fun Modifier.rpgThemedBackdrop(tokens: UiThemeTokens): Modifier =
    this.drawWithCache {
        val topCol = tokens.bgCanvas
        val midCol = tokens.bgSurface
        val botCol = tokens.bgCanvas
        val grad = Brush.verticalGradient(colors = listOf(topCol, midCol, botCol))
        onDrawBehind {
            drawRect(brush = grad)
            when (tokens.visualTheme) {
                UiVisualTheme.STANDARD -> Unit
                UiVisualTheme.PARCHMENT -> {
                    drawParchmentGrain(tokens, dense = true, alphaScale = 1.0f)
                    drawVignetteFrame(tokens.surfaceShadow.copy(alpha = if (tokens.isLightSurface) 0.22f else 0.34f))
                }
                UiVisualTheme.IRON_STONE -> {
                    drawStoneMasonryGrain(tokens, showSeams = true, alphaScale = 0.85f)
                    drawVignetteFrame(tokens.surfaceShadow.copy(alpha = 0.35f))
                }
                UiVisualTheme.PIXEL_BEVEL -> {
                    drawPixelDitherBand(tokens, alphaScale = 0.65f)
                }
                UiVisualTheme.LEATHER_WOOD -> {
                    drawLeatherGrain(tokens, alphaScale = 0.9f)
                    drawVignetteFrame(tokens.surfaceShadow.copy(alpha = 0.30f))
                }
                UiVisualTheme.ARCANE_CRYSTAL -> {
                    drawCrystalFacets(tokens, alphaScale = 0.85f)
                }
            }
        }
    }

/**
 * Renders a themed progress bar track + fill consistent with the active Visual Theme.
 */
fun DrawScope.drawThemedProgressBar(
    tokens: UiThemeTokens,
    progress: Float,
    fillColor: Color,
    trackColor: Color,
) {
    val w = size.width
    val h = size.height
    if (w <= 1f || h <= 1f) return
    val clamped = progress.coerceIn(0f, 1f)

    when (tokens.visualTheme) {
        UiVisualTheme.STANDARD -> {
            val r = CornerRadius(h / 2f, h / 2f)
            drawRoundRect(color = trackColor, cornerRadius = r)
            if (clamped > 0f) {
                drawRoundRect(
                    color = fillColor,
                    size = Size((w * clamped).coerceAtLeast(h * 0.6f).coerceAtMost(w), h),
                    cornerRadius = r,
                )
            }
        }

        UiVisualTheme.PARCHMENT -> {
            val r = CornerRadius(h * 0.35f, h * 0.35f)
            drawRoundRect(color = trackColor, cornerRadius = r)
            // Inked paper track rule
            drawRoundRect(
                color = tokens.borderStrong.copy(alpha = 0.65f),
                cornerRadius = r,
                style = Stroke(width = 1.dp.toPx()),
            )
            if (clamped > 0f) {
                val fillW = (w * clamped).coerceAtMost(w)
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(
                            fillColor.copy(alpha = 0.92f),
                            fillColor,
                            tokens.surfaceShadow.copy(alpha = 0.25f).compositeOverSafe(fillColor),
                        ),
                    ),
                    topLeft = Offset(1f, 1f),
                    size = Size((fillW - 2f).coerceAtLeast(2f), (h - 2f).coerceAtLeast(1f)),
                    cornerRadius = CornerRadius(h * 0.25f, h * 0.25f),
                )
                // Fine ink nib tip line
                if (fillW > 4f && clamped < 0.98f) {
                    drawLine(
                        color = tokens.textureInk.copy(alpha = 0.6f),
                        start = Offset(fillW, 1f),
                        end = Offset(fillW, h - 1f),
                        strokeWidth = 1.dp.toPx(),
                    )
                }
            }
        }

        UiVisualTheme.IRON_STONE -> {
            val r = CornerRadius(2.dp.toPx(), 2.dp.toPx())
            drawRoundRect(color = trackColor, cornerRadius = r)
            // Recessed trough top shadow
            drawLine(
                color = Color.Black.copy(alpha = 0.45f),
                start = Offset(1f, 1f),
                end = Offset(w - 1f, 1f),
                strokeWidth = 1.2.dp.toPx(),
            )
            if (clamped > 0f) {
                val fillW = (w * clamped).coerceAtMost(w)
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.28f).compositeOverSafe(fillColor),
                            fillColor,
                            Color.Black.copy(alpha = 0.28f).compositeOverSafe(fillColor),
                        ),
                    ),
                    topLeft = Offset(1.5f, 1.5f),
                    size = Size((fillW - 3f).coerceAtLeast(2f), (h - 3f).coerceAtLeast(1f)),
                )
            }
            drawRoundRect(
                color = tokens.borderStrong.copy(alpha = 0.85f),
                cornerRadius = r,
                style = Stroke(width = 1.2.dp.toPx()),
            )
        }

        UiVisualTheme.PIXEL_BEVEL -> {
            val px = (1.5.dp.toPx()).roundToInt().coerceAtLeast(2).toFloat()
            drawRect(color = trackColor)
            // 1px dark outer pixel border
            drawRect(color = tokens.surfaceShadow.copy(alpha = 0.9f), style = Stroke(width = px))
            if (clamped > 0f) {
                val innerW = (w - px * 2f).coerceAtLeast(0f)
                val innerH = (h - px * 2f).coerceAtLeast(1f)
                val fillW = floor(innerW * clamped)
                if (fillW > 0f) {
                    drawRect(
                        color = fillColor,
                        topLeft = Offset(px, px),
                        size = Size(fillW, innerH),
                    )
                    // 1px bright pixel top gleam
                    drawRect(
                        color = Color.White.copy(alpha = 0.34f),
                        topLeft = Offset(px, px),
                        size = Size(fillW, (px * 0.7f).coerceAtMost(innerH * 0.4f)),
                    )
                    // Subtle retro block ticks every 8px
                    val step = (px * 4f).coerceAtLeast(6f)
                    var sx = px + step
                    while (sx < px + fillW - 1f) {
                        drawRect(
                            color = Color.Black.copy(alpha = 0.16f),
                            topLeft = Offset(sx, px),
                            size = Size(1f, innerH),
                        )
                        sx += step
                    }
                }
            }
        }

        UiVisualTheme.LEATHER_WOOD -> {
            val r = CornerRadius(h * 0.45f, h * 0.45f)
            drawRoundRect(color = trackColor, cornerRadius = r)
            if (clamped > 0f) {
                val fillW = (w * clamped).coerceAtMost(w)
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.18f).compositeOverSafe(fillColor),
                            fillColor,
                            Color.Black.copy(alpha = 0.22f).compositeOverSafe(fillColor),
                        ),
                    ),
                    topLeft = Offset(1f, 1f),
                    size = Size((fillW - 2f).coerceAtLeast(2f), (h - 2f).coerceAtLeast(1f)),
                    cornerRadius = r,
                )
            }
            drawRoundRect(
                color = tokens.borderStrong.copy(alpha = 0.75f),
                cornerRadius = r,
                style = Stroke(width = 1.dp.toPx()),
            )
        }

        UiVisualTheme.ARCANE_CRYSTAL -> {
            val r = CornerRadius(h * 0.45f, h * 0.45f)
            drawRoundRect(color = trackColor, cornerRadius = r)
            if (clamped > 0f) {
                val fillW = (w * clamped).coerceAtMost(w)
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        listOf(
                            fillColor.copy(alpha = 0.85f),
                            Color.White.copy(alpha = 0.24f).compositeOverSafe(fillColor),
                            fillColor,
                        ),
                    ),
                    topLeft = Offset(1f, 1f),
                    size = Size((fillW - 2f).coerceAtLeast(2f), (h - 2f).coerceAtLeast(1f)),
                    cornerRadius = r,
                )
            }
            drawRoundRect(
                color = tokens.accentBorder.copy(alpha = 0.65f),
                cornerRadius = r,
                style = Stroke(width = 1.dp.toPx()),
            )
        }
    }
}

private fun Color.compositeOverSafe(dst: Color): Color {
    val a = this.alpha
    val inv = 1f - a
    return Color(
        red = (this.red * a + dst.red * inv).coerceIn(0f, 1f),
        green = (this.green * a + dst.green * inv).coerceIn(0f, 1f),
        blue = (this.blue * a + dst.blue * inv).coerceIn(0f, 1f),
        alpha = dst.alpha,
    )
}

private fun DrawScope.drawThemedSurfaceInternal(
    tokens: UiThemeTokens,
    baseColor: Color,
    borderColor: Color,
    kind: ThemedSurfaceKind,
    cornerPx: Float,
    borderPx: Float,
    accented: Boolean,
) {
    val w = size.width
    val h = size.height
    if (w <= 1f || h <= 1f) return
    val cr = CornerRadius(cornerPx, cornerPx)

    when (tokens.visualTheme) {
        UiVisualTheme.STANDARD -> {
            drawRoundRect(color = baseColor, cornerRadius = cr)
            drawRoundRect(
                color = borderColor,
                cornerRadius = cr,
                style = Stroke(width = borderPx),
            )
        }

        UiVisualTheme.PARCHMENT -> {
            // 1. Subtle warm vellum paper tonal gradient
            val topTone = tokens.surfaceHighlight.copy(alpha = if (tokens.isLightSurface) 0.26f else 0.12f)
                .compositeOverSafe(baseColor)
            val botTone = tokens.surfaceShadow.copy(alpha = if (tokens.isLightSurface) 0.16f else 0.22f)
                .compositeOverSafe(baseColor)
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(topTone, baseColor, botTone)),
                cornerRadius = cr,
            )

            // 2. Aged parchment edge mottling & pulp grain fibers
            drawParchmentGrain(
                tokens = tokens,
                dense = kind == ThemedSurfaceKind.MODAL || kind == ThemedSurfaceKind.CARD,
                alphaScale = if (kind == ThemedSurfaceKind.CHIP) 0.65f else 1f,
            )

            // 3. Soft aged deckle edge wash around perimeter
            val edgeAlpha = if (tokens.isLightSurface) 0.16f else 0.24f
            drawRoundRect(
                color = tokens.surfaceShadow.copy(alpha = edgeAlpha),
                cornerRadius = cr,
                style = Stroke(width = (if (kind == ThemedSurfaceKind.MODAL) 7.dp else 4.dp).toPx()),
            )

            // 4. Outer ink-ruled border
            drawRoundRect(
                color = borderColor.copy(alpha = 0.92f),
                cornerRadius = cr,
                style = Stroke(width = (borderPx * 1.15f).coerceAtLeast(1.2.dp.toPx())),
            )

            // 5. Inner fine ink double-rule + corner scroll flourishes on Cards & Modals
            if (kind == ThemedSurfaceKind.MODAL || kind == ThemedSurfaceKind.CARD) {
                val inset = if (kind == ThemedSurfaceKind.MODAL) 4.dp.toPx() else 3.dp.toPx()
                if (w > inset * 4f && h > inset * 4f) {
                    val innerR = (cornerPx - inset * 0.5f).coerceAtLeast(1f)
                    drawRoundRect(
                        color = (if (accented) tokens.accentBorder else tokens.textureInk).copy(
                            alpha = if (tokens.isLightSurface) 0.34f else 0.28f,
                        ),
                        topLeft = Offset(inset, inset),
                        size = Size(w - inset * 2f, h - inset * 2f),
                        cornerRadius = CornerRadius(innerR, innerR),
                        style = Stroke(width = 0.85.dp.toPx()),
                    )
                    drawParchmentCornerFlourishes(
                        color = (if (accented) tokens.accentBorder else borderColor).copy(alpha = 0.72f),
                        inset = inset + 2.dp.toPx(),
                        arm = if (kind == ThemedSurfaceKind.MODAL) 10.dp.toPx() else 6.5.dp.toPx(),
                    )
                }
            }
        }

        UiVisualTheme.IRON_STONE -> {
            // 1. Forged chiseled stone/iron gradient
            val topTone = tokens.surfaceHighlight.copy(alpha = if (tokens.isLightSurface) 0.24f else 0.18f)
                .compositeOverSafe(baseColor)
            val botTone = tokens.surfaceShadow.copy(alpha = if (tokens.isLightSurface) 0.18f else 0.30f)
                .compositeOverSafe(baseColor)
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(topTone, baseColor, botTone)),
                cornerRadius = cr,
            )

            // 2. Chiseled stone speckle & subtle masonry seams
            drawStoneMasonryGrain(
                tokens = tokens,
                showSeams = kind == ThemedSurfaceKind.MODAL || kind == ThemedSurfaceKind.CARD,
                alphaScale = if (kind == ThemedSurfaceKind.CHIP) 0.6f else 1f,
            )

            // 3. Heavy top/left bevel highlight & bottom/right drop shadow
            val bevelInset = borderPx.coerceAtLeast(1.5.dp.toPx())
            drawLine(
                color = tokens.surfaceHighlight.copy(alpha = if (tokens.isLightSurface) 0.65f else 0.42f),
                start = Offset(cornerPx.coerceAtLeast(2f), bevelInset),
                end = Offset(w - cornerPx.coerceAtLeast(2f), bevelInset),
                strokeWidth = 1.2.dp.toPx(),
            )
            drawLine(
                color = tokens.surfaceShadow.copy(alpha = 0.62f),
                start = Offset(cornerPx.coerceAtLeast(2f), h - bevelInset),
                end = Offset(w - cornerPx.coerceAtLeast(2f), h - bevelInset),
                strokeWidth = 1.4.dp.toPx(),
            )

            // 4. Forged iron outer border
            drawRoundRect(
                color = borderColor,
                cornerRadius = cr,
                style = Stroke(width = (borderPx * 1.4f).coerceAtLeast(1.6.dp.toPx())),
            )

            // 5. Corner iron rivets on Modal, Card & HUD panels
            if (kind != ThemedSurfaceKind.CHIP && w > 28.dp.toPx() && h > 24.dp.toPx()) {
                val rOff = if (kind == ThemedSurfaceKind.MODAL) 7.dp.toPx() else 5.5.dp.toPx()
                val rRad = if (kind == ThemedSurfaceKind.MODAL) 2.6.dp.toPx() else 1.9.dp.toPx()
                drawIronRivets(
                    rivetColor = if (accented) tokens.metalTrim else tokens.borderStrong,
                    highlight = tokens.surfaceHighlight,
                    shadow = tokens.surfaceShadow,
                    offset = rOff,
                    radius = rRad,
                )
            }
        }

        UiVisualTheme.PIXEL_BEVEL -> {
            val px = (if (kind == ThemedSurfaceKind.CHIP) 1.5.dp else 2.dp).toPx().roundToInt().coerceAtLeast(2).toFloat()
            // 1. Crisp stepped pixel panel fill (notched 1px corners)
            drawRect(color = baseColor, topLeft = Offset(px, 0f), size = Size((w - px * 2f).coerceAtLeast(0f), h))
            drawRect(color = baseColor, topLeft = Offset(0f, px), size = Size(w, (h - px * 2f).coerceAtLeast(0f)))

            // 2. Subtle pixel dither accent strip along top/bottom
            if (kind != ThemedSurfaceKind.CHIP) {
                drawPixelDitherBand(tokens, alphaScale = if (kind == ThemedSurfaceKind.MODAL) 0.75f else 0.55f)
            }

            // 3. Classic 16-bit 3D pixel bevels (light top/left, dark bottom/right)
            val hiCol = tokens.surfaceHighlight.copy(alpha = if (tokens.isLightSurface) 0.85f else 0.62f)
            val loCol = tokens.surfaceShadow.copy(alpha = if (tokens.isLightSurface) 0.55f else 0.85f)
            // Outer border edges
            drawRect(color = borderColor, topLeft = Offset(px, 0f), size = Size((w - px * 2f).coerceAtLeast(0f), px))
            drawRect(color = borderColor, topLeft = Offset(px, h - px), size = Size((w - px * 2f).coerceAtLeast(0f), px))
            drawRect(color = borderColor, topLeft = Offset(0f, px), size = Size(px, (h - px * 2f).coerceAtLeast(0f)))
            drawRect(color = borderColor, topLeft = Offset(w - px, px), size = Size(px, (h - px * 2f).coerceAtLeast(0f)))
            // Stepped corner notch pixels
            val cornerGem = if (accented) tokens.accent else borderColor
            drawRect(color = cornerGem, topLeft = Offset(px, px), size = Size(px, px))
            drawRect(color = cornerGem, topLeft = Offset(w - px * 2f, px), size = Size(px, px))
            drawRect(color = cornerGem, topLeft = Offset(px, h - px * 2f), size = Size(px, px))
            drawRect(color = cornerGem, topLeft = Offset(w - px * 2f, h - px * 2f), size = Size(px, px))

            // Inner 1px raised bevel
            if (w > px * 6f && h > px * 6f) {
                drawRect(color = hiCol, topLeft = Offset(px * 2f, px), size = Size(w - px * 4f, px))
                drawRect(color = hiCol, topLeft = Offset(px, px * 2f), size = Size(px, h - px * 4f))
                drawRect(color = loCol, topLeft = Offset(px * 2f, h - px * 2f), size = Size(w - px * 4f, px))
                drawRect(color = loCol, topLeft = Offset(w - px * 2f, px * 2f), size = Size(px, h - px * 4f))
            }
        }

        UiVisualTheme.LEATHER_WOOD -> {
            // 1. Warm burnished leather gradient
            val topTone = tokens.surfaceHighlight.copy(alpha = if (tokens.isLightSurface) 0.22f else 0.14f)
                .compositeOverSafe(baseColor)
            val botTone = tokens.surfaceShadow.copy(alpha = if (tokens.isLightSurface) 0.16f else 0.26f)
                .compositeOverSafe(baseColor)
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(topTone, baseColor, botTone)),
                cornerRadius = cr,
            )

            // 2. Pebbled hide & subtle burnished woodgrain bands
            drawLeatherGrain(tokens, alphaScale = if (kind == ThemedSurfaceKind.CHIP) 0.6f else 1f)

            // 3. Outer burnished edge
            drawRoundRect(
                color = borderColor,
                cornerRadius = cr,
                style = Stroke(width = (borderPx * 1.3f).coerceAtLeast(1.4.dp.toPx())),
            )

            // 4. Inset dashed saddle-stitch seam
            val stitchInset = if (kind == ThemedSurfaceKind.MODAL) 5.dp.toPx() else 3.5.dp.toPx()
            if (w > stitchInset * 4f && h > stitchInset * 4f) {
                val dashLen = if (kind == ThemedSurfaceKind.CHIP) 3.dp.toPx() else 4.5.dp.toPx()
                val gapLen = if (kind == ThemedSurfaceKind.CHIP) 2.5.dp.toPx() else 3.5.dp.toPx()
                val stitchColor = (if (accented) tokens.metalTrim else tokens.textureInk).copy(
                    alpha = if (tokens.isLightSurface) 0.45f else 0.42f,
                )
                drawRoundRect(
                    color = stitchColor,
                    topLeft = Offset(stitchInset, stitchInset),
                    size = Size(w - stitchInset * 2f, h - stitchInset * 2f),
                    cornerRadius = CornerRadius((cornerPx - stitchInset * 0.5f).coerceAtLeast(1f)),
                    style = Stroke(
                        width = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashLen, gapLen), 0f),
                    ),
                )
            }

            // 5. Burnished brass corner studs on Modals & Cards
            if ((kind == ThemedSurfaceKind.MODAL || kind == ThemedSurfaceKind.CARD) && w > 30.dp.toPx() && h > 26.dp.toPx()) {
                val off = if (kind == ThemedSurfaceKind.MODAL) 8.dp.toPx() else 6.dp.toPx()
                drawBrassStuds(tokens.metalTrim, tokens.surfaceHighlight, off, if (kind == ThemedSurfaceKind.MODAL) 2.4.dp.toPx() else 1.7.dp.toPx())
            }
        }

        UiVisualTheme.ARCANE_CRYSTAL -> {
            // 1. Translucent crystalline base + diagonal facet sheen
            val topTone = tokens.surfaceHighlight.copy(alpha = if (tokens.isLightSurface) 0.30f else 0.16f)
                .compositeOverSafe(baseColor)
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(topTone, baseColor, tokens.surfaceShadow.copy(alpha = 0.18f).compositeOverSafe(baseColor)),
                    start = Offset.Zero,
                    end = Offset(w, h),
                ),
                cornerRadius = cr,
            )

            // 2. Faceted crystalline shimmer planes
            drawCrystalFacets(tokens, alphaScale = if (kind == ThemedSurfaceKind.CHIP) 0.55f else 1f)

            // 3. Outer metallic rim + glowing inner hairline
            drawRoundRect(
                color = borderColor,
                cornerRadius = cr,
                style = Stroke(width = borderPx.coerceAtLeast(1.1.dp.toPx())),
            )
            if (kind == ThemedSurfaceKind.MODAL || kind == ThemedSurfaceKind.CARD) {
                val inset = 3.5.dp.toPx()
                if (w > inset * 4f && h > inset * 4f) {
                    val glowCol = (if (accented) tokens.accent else tokens.metalTrim).copy(
                        alpha = if (tokens.isLightSurface) 0.42f else 0.38f,
                    )
                    drawRoundRect(
                        color = glowCol,
                        topLeft = Offset(inset, inset),
                        size = Size(w - inset * 2f, h - inset * 2f),
                        cornerRadius = CornerRadius((cornerPx - inset * 0.5f).coerceAtLeast(1f)),
                        style = Stroke(width = 0.85.dp.toPx()),
                    )
                    drawArcaneCornerDiamonds(
                        color = glowCol.copy(alpha = 0.85f),
                        inset = inset + 2.5.dp.toPx(),
                        radius = if (kind == ThemedSurfaceKind.MODAL) 3.4.dp.toPx() else 2.4.dp.toPx(),
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawThemedButtonInternal(
    tokens: UiThemeTokens,
    fillColor: Color,
    borderColor: Color,
    kind: ThemedButtonKind,
    pressed: Boolean,
    selected: Boolean,
    enabled: Boolean,
    cornerPx: Float,
) {
    val w = size.width
    val h = size.height
    if (w <= 1f || h <= 1f) return
    val cr = CornerRadius(cornerPx, cornerPx)
    val effectiveFill = if (pressed && enabled) {
        tokens.surfaceShadow.copy(alpha = 0.22f).compositeOverSafe(fillColor)
    } else {
        fillColor
    }

    when (tokens.visualTheme) {
        UiVisualTheme.STANDARD -> {
            drawRoundRect(color = effectiveFill, cornerRadius = cr)
            if (kind != ThemedButtonKind.PRIMARY || !enabled) {
                drawRoundRect(
                    color = borderColor,
                    cornerRadius = cr,
                    style = Stroke(width = 1.dp.toPx()),
                )
            }
        }

        UiVisualTheme.PARCHMENT -> {
            // Wax-seal / folded paper button
            val topLift = Color.White.copy(alpha = if (pressed) 0.04f else 0.16f).compositeOverSafe(effectiveFill)
            val botShade = Color.Black.copy(alpha = if (pressed) 0.18f else 0.10f).compositeOverSafe(effectiveFill)
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(topLift, effectiveFill, botShade)),
                cornerRadius = cr,
            )
            // Fine paper pulp flecks across button
            drawParchmentGrain(tokens, dense = false, alphaScale = if (kind == ThemedButtonKind.PRIMARY) 0.45f else 0.85f)
            // Outer hand-inked border
            val outerStroke = if (kind == ThemedButtonKind.PRIMARY) {
                Color.Black.copy(alpha = 0.34f).compositeOverSafe(effectiveFill)
            } else {
                borderColor
            }
            drawRoundRect(
                color = outerStroke,
                cornerRadius = cr,
                style = Stroke(width = 1.25.dp.toPx()),
            )
            // Inner stamped ink rule (double-bordered parchment slip!)
            val inset = 2.8.dp.toPx()
            if (w > inset * 4f && h > inset * 4f) {
                val innerRuleColor = if (kind == ThemedButtonKind.PRIMARY) {
                    tokens.accentContrast.copy(alpha = 0.34f)
                } else {
                    (if (selected) tokens.accentBorder else tokens.textureInk).copy(alpha = 0.32f)
                }
                drawRoundRect(
                    color = innerRuleColor,
                    topLeft = Offset(inset, inset),
                    size = Size(w - inset * 2f, h - inset * 2f),
                    cornerRadius = CornerRadius((cornerPx - 1.5f).coerceAtLeast(1f)),
                    style = Stroke(width = 0.8.dp.toPx()),
                )
                // Side wax/ink pips on primary button
                if (kind == ThemedButtonKind.PRIMARY && w > 64.dp.toPx()) {
                    val pipR = 1.6.dp.toPx()
                    drawCircle(innerRuleColor.copy(alpha = 0.55f), pipR, Offset(inset + 4.dp.toPx(), h / 2f))
                    drawCircle(innerRuleColor.copy(alpha = 0.55f), pipR, Offset(w - inset - 4.dp.toPx(), h / 2f))
                }
            }
        }

        UiVisualTheme.IRON_STONE -> {
            // Forged hammered metal plate button
            val topCol = Color.White.copy(alpha = if (pressed) 0.04f else 0.24f).compositeOverSafe(effectiveFill)
            val botCol = Color.Black.copy(alpha = if (pressed) 0.32f else 0.24f).compositeOverSafe(effectiveFill)
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(topCol, effectiveFill, botCol)),
                cornerRadius = cr,
            )
            drawStoneMasonryGrain(tokens, showSeams = false, alphaScale = 0.55f)
            // Beveled forged rim (inverts on press!)
            val topRim = if (pressed) Color.Black.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.36f)
            val botRim = if (pressed) Color.White.copy(alpha = 0.20f) else Color.Black.copy(alpha = 0.50f)
            drawLine(topRim, Offset(2f, 1.5f), Offset(w - 2f, 1.5f), 1.3.dp.toPx())
            drawLine(botRim, Offset(2f, h - 1.5f), Offset(w - 2f, h - 1.5f), 1.5.dp.toPx())
            drawRoundRect(
                color = if (kind == ThemedButtonKind.PRIMARY) tokens.surfaceShadow.copy(alpha = 0.72f) else borderColor,
                cornerRadius = cr,
                style = Stroke(width = 1.4.dp.toPx()),
            )
            // Side forged rivets
            if (w > 56.dp.toPx() && h >= 28.dp.toPx()) {
                val r = 1.5.dp.toPx()
                val rx = 5.5.dp.toPx()
                val rCol = if (kind == ThemedButtonKind.PRIMARY) tokens.accentContrast.copy(alpha = 0.42f) else tokens.borderStrong
                drawCircle(rCol, r, Offset(rx, h / 2f))
                drawCircle(rCol, r, Offset(w - rx, h / 2f))
            }
        }

        UiVisualTheme.PIXEL_BEVEL -> {
            val px = (2.dp.toPx()).roundToInt().coerceAtLeast(2).toFloat()
            // Stepped pixel fill
            drawRect(color = effectiveFill, topLeft = Offset(px, 0f), size = Size((w - px * 2f).coerceAtLeast(0f), h))
            drawRect(color = effectiveFill, topLeft = Offset(0f, px), size = Size(w, (h - px * 2f).coerceAtLeast(0f)))

            val hi = if (pressed) Color.Black.copy(alpha = 0.38f) else Color.White.copy(alpha = 0.36f)
            val lo = if (pressed) Color.White.copy(alpha = 0.18f) else Color.Black.copy(alpha = 0.42f)
            val outCol = if (kind == ThemedButtonKind.PRIMARY) tokens.surfaceShadow.copy(alpha = 0.85f) else borderColor

            // Outer 1px stepped outline
            drawRect(color = outCol, topLeft = Offset(px, 0f), size = Size((w - px * 2f).coerceAtLeast(0f), px))
            drawRect(color = outCol, topLeft = Offset(px, h - px), size = Size((w - px * 2f).coerceAtLeast(0f), px))
            drawRect(color = outCol, topLeft = Offset(0f, px), size = Size(px, (h - px * 2f).coerceAtLeast(0f)))
            drawRect(color = outCol, topLeft = Offset(w - px, px), size = Size(px, (h - px * 2f).coerceAtLeast(0f)))
            // Inner 1px classic 3D pixel bevel
            if (w > px * 5f && h > px * 5f) {
                drawRect(color = hi, topLeft = Offset(px, px), size = Size(w - px * 2f, px))
                drawRect(color = hi, topLeft = Offset(px, px), size = Size(px, h - px * 2f))
                drawRect(color = lo, topLeft = Offset(px, h - px * 2f), size = Size(w - px * 2f, px))
                drawRect(color = lo, topLeft = Offset(w - px * 2f, px), size = Size(px, h - px * 2f))
            }
        }

        UiVisualTheme.LEATHER_WOOD -> {
            // Embossed stitched leather strap button
            val topCol = Color.White.copy(alpha = if (pressed) 0.04f else 0.16f).compositeOverSafe(effectiveFill)
            val botCol = Color.Black.copy(alpha = if (pressed) 0.25f else 0.20f).compositeOverSafe(effectiveFill)
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(topCol, effectiveFill, botCol)),
                cornerRadius = cr,
            )
            drawLeatherGrain(tokens, alphaScale = 0.65f)
            drawRoundRect(
                color = if (kind == ThemedButtonKind.PRIMARY) tokens.surfaceShadow.copy(alpha = 0.55f) else borderColor,
                cornerRadius = cr,
                style = Stroke(width = 1.3.dp.toPx()),
            )
            // Inset dashed saddle stitching
            val inset = 2.8.dp.toPx()
            if (w > inset * 4f && h > inset * 4f) {
                val stitch = if (kind == ThemedButtonKind.PRIMARY) {
                    tokens.accentContrast.copy(alpha = 0.42f)
                } else {
                    (if (selected) tokens.metalTrim else tokens.textureInk).copy(alpha = 0.42f)
                }
                drawRoundRect(
                    color = stitch,
                    topLeft = Offset(inset, inset),
                    size = Size(w - inset * 2f, h - inset * 2f),
                    cornerRadius = CornerRadius((cornerPx - 1.5f).coerceAtLeast(1f)),
                    style = Stroke(
                        width = 0.9.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.5.dp.toPx(), 2.8.dp.toPx()), 0f),
                    ),
                )
            }
        }

        UiVisualTheme.ARCANE_CRYSTAL -> {
            // Faceted crystal gem button
            val topCol = Color.White.copy(alpha = if (pressed) 0.06f else 0.26f).compositeOverSafe(effectiveFill)
            val botCol = Color.Black.copy(alpha = if (pressed) 0.22f else 0.14f).compositeOverSafe(effectiveFill)
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(topCol, effectiveFill, botCol),
                    start = Offset(0f, 0f),
                    end = Offset(w, h),
                ),
                cornerRadius = cr,
            )
            // Diagonal crystal gleam band
            val sheen = Path().apply {
                moveTo(w * 0.12f, 0f)
                lineTo(w * 0.36f, 0f)
                lineTo(w * 0.18f, h)
                lineTo(0f, h)
                close()
            }
            drawPath(sheen, color = Color.White.copy(alpha = if (pressed) 0.04f else 0.10f))
            drawRoundRect(
                color = if (kind == ThemedButtonKind.PRIMARY) tokens.accentHighlightFallback(effectiveFill) else borderColor,
                cornerRadius = cr,
                style = Stroke(width = 1.15.dp.toPx()),
            )
            // Inner luminous filigree hairline
            val inset = 2.5.dp.toPx()
            if (w > inset * 4f && h > inset * 4f) {
                drawRoundRect(
                    color = (if (kind == ThemedButtonKind.PRIMARY) tokens.accentContrast else tokens.accentBorder).copy(alpha = 0.32f),
                    topLeft = Offset(inset, inset),
                    size = Size(w - inset * 2f, h - inset * 2f),
                    cornerRadius = CornerRadius((cornerPx - 1.5f).coerceAtLeast(1f)),
                    style = Stroke(width = 0.75.dp.toPx()),
                )
            }
        }
    }
}

private fun UiThemeTokens.accentHighlightFallback(base: Color): Color =
    Color.White.copy(alpha = if (isLightSurface) 0.35f else 0.45f).compositeOverSafe(base)

// =====================================================================
// Procedural Material Pattern Drawers (Deterministic, Zero Per-Frame Alloc)
// =====================================================================

private fun DrawScope.drawParchmentGrain(
    tokens: UiThemeTokens,
    dense: Boolean,
    alphaScale: Float,
) {
    val w = size.width
    val h = size.height
    val area = (w * h).coerceAtLeast(1f)
    val baseCount = if (dense) 58 else 26
    val count = (baseCount * (area / 55_000f).coerceIn(0.45f, 2.2f)).roundToInt().coerceIn(14, 110)

    val darkFleck = tokens.textureInk.copy(alpha = (if (tokens.isLightSurface) 0.11f else 0.10f) * alphaScale)
    val lightFiber = tokens.surfaceHighlight.copy(alpha = (if (tokens.isLightSurface) 0.24f else 0.08f) * alphaScale)
    val mottle = tokens.surfaceShadow.copy(alpha = (if (tokens.isLightSurface) 0.055f else 0.10f) * alphaScale)

    // Soft organic paper cloud mottling
    val mottleCount = if (dense) 7 else 3
    for (i in 0 until mottleCount) {
        val cx = hash01(i * 31 + 7) * w
        val cy = hash01(i * 47 + 13) * h
        val rad = (min(w, h) * (0.24f + hash01(i * 19 + 3) * 0.32f)).coerceAtLeast(12f)
        drawCircle(color = mottle, radius = rad, center = Offset(cx, cy))
    }

    // Fine horizontal/slight-angled paper fibers and age flecks
    for (i in 0 until count) {
        val x = hash01(i * 17 + 101) * w
        val y = hash01(i * 29 + 211) * h
        if (i % 3 == 0) {
            val len = 4f + hash01(i * 13 + 5) * 14f
            val dy = (hash01(i * 23 + 9) - 0.5f) * 2.5f
            drawLine(
                color = if (i % 6 == 0) lightFiber else darkFleck,
                start = Offset(x, y),
                end = Offset(x + len, y + dy),
                strokeWidth = 1f,
            )
        } else {
            val r = 0.8f + hash01(i * 37 + 11) * 1.4f
            drawCircle(color = darkFleck, radius = r, center = Offset(x, y))
        }
    }
}

private fun DrawScope.drawParchmentCornerFlourishes(
    color: Color,
    inset: Float,
    arm: Float,
) {
    val w = size.width
    val h = size.height
    val sw = 1.1.dp.toPx()
    val dotR = 1.25.dp.toPx()
    // Top-left
    drawLine(color, Offset(inset, inset + arm), Offset(inset, inset), sw)
    drawLine(color, Offset(inset, inset), Offset(inset + arm, inset), sw)
    drawCircle(color, dotR, Offset(inset + arm * 0.42f, inset + arm * 0.42f))
    // Top-right
    drawLine(color, Offset(w - inset - arm, inset), Offset(w - inset, inset), sw)
    drawLine(color, Offset(w - inset, inset), Offset(w - inset, inset + arm), sw)
    drawCircle(color, dotR, Offset(w - inset - arm * 0.42f, inset + arm * 0.42f))
    // Bottom-left
    drawLine(color, Offset(inset, h - inset - arm), Offset(inset, h - inset), sw)
    drawLine(color, Offset(inset, h - inset), Offset(inset + arm, h - inset), sw)
    drawCircle(color, dotR, Offset(inset + arm * 0.42f, h - inset - arm * 0.42f))
    // Bottom-right
    drawLine(color, Offset(w - inset - arm, h - inset), Offset(w - inset, h - inset), sw)
    drawLine(color, Offset(w - inset, h - inset - arm), Offset(w - inset, h - inset), sw)
    drawCircle(color, dotR, Offset(w - inset - arm * 0.42f, h - inset - arm * 0.42f))
}

private fun DrawScope.drawStoneMasonryGrain(
    tokens: UiThemeTokens,
    showSeams: Boolean,
    alphaScale: Float,
) {
    val w = size.width
    val h = size.height
    val hiSpeck = tokens.surfaceHighlight.copy(alpha = (if (tokens.isLightSurface) 0.25f else 0.12f) * alphaScale)
    val loSpeck = tokens.surfaceShadow.copy(alpha = (if (tokens.isLightSurface) 0.14f else 0.28f) * alphaScale)

    // Subtle ashlar stone horizontal course seams on larger panels
    if (showSeams && h > 56.dp.toPx()) {
        val step = 36.dp.toPx()
        var y = step
        var row = 0
        while (y < h - 10f) {
            drawLine(loSpeck, Offset(4f, y), Offset(w - 4f, y), 1f)
            drawLine(hiSpeck.copy(alpha = hiSpeck.alpha * 0.7f), Offset(4f, y + 1f), Offset(w - 4f, y + 1f), 1f)
            // Staggered vertical stone joint
            val jointX = ((row % 3) * 0.31f + 0.18f) * w
            drawLine(loSpeck, Offset(jointX, y - step), Offset(jointX, y), 1f)
            y += step
            row++
        }
    }

    // Chiseled mineral speckles
    val count = ((w * h) / 1400f).roundToInt().coerceIn(18, 95)
    for (i in 0 until count) {
        val x = hash01(i * 41 + 17) * w
        val y = hash01(i * 53 + 29) * h
        val sz = 1.2f + hash01(i * 11 + 7) * 1.6f
        drawRect(
            color = if (i % 2 == 0) loSpeck else hiSpeck,
            topLeft = Offset(x, y),
            size = Size(sz, sz),
        )
    }
}

private fun DrawScope.drawIronRivets(
    rivetColor: Color,
    highlight: Color,
    shadow: Color,
    offset: Float,
    radius: Float,
) {
    val w = size.width
    val h = size.height
    val points = listOf(
        Offset(offset, offset),
        Offset(w - offset, offset),
        Offset(offset, h - offset),
        Offset(w - offset, h - offset),
    )
    for (pt in points) {
        drawCircle(shadow.copy(alpha = 0.65f), radius + 0.6f, Offset(pt.x + 0.8f, pt.y + 0.9f))
        drawCircle(rivetColor, radius, pt)
        drawCircle(highlight.copy(alpha = 0.65f), radius * 0.42f, Offset(pt.x - radius * 0.28f, pt.y - radius * 0.28f))
    }
}

private fun DrawScope.drawPixelDitherBand(
    tokens: UiThemeTokens,
    alphaScale: Float,
) {
    val w = size.width
    val h = size.height
    val px = (2.dp.toPx()).roundToInt().coerceAtLeast(2).toFloat()
    val ditherHi = tokens.surfaceHighlight.copy(alpha = (if (tokens.isLightSurface) 0.18f else 0.08f) * alphaScale)
    val ditherLo = tokens.surfaceShadow.copy(alpha = (if (tokens.isLightSurface) 0.08f else 0.16f) * alphaScale)

    // Crisp 2-row retro pixel checker along top & bottom edge
    val cols = (w / px).toInt().coerceAtMost(240)
    for (c in 1 until (cols - 1)) {
        val x = c * px
        if (c % 2 == 0) {
            drawRect(ditherHi, topLeft = Offset(x, px * 2f), size = Size(px, px))
        } else {
            drawRect(ditherHi.copy(alpha = ditherHi.alpha * 0.5f), topLeft = Offset(x, px * 3f), size = Size(px, px))
        }
        if (h > px * 8f) {
            if (c % 2 == 1) {
                drawRect(ditherLo, topLeft = Offset(x, h - px * 3f), size = Size(px, px))
            }
        }
    }
}

private fun DrawScope.drawLeatherGrain(
    tokens: UiThemeTokens,
    alphaScale: Float,
) {
    val w = size.width
    val h = size.height
    val darkPore = tokens.surfaceShadow.copy(alpha = (if (tokens.isLightSurface) 0.12f else 0.22f) * alphaScale)
    val lightSheen = tokens.surfaceHighlight.copy(alpha = (if (tokens.isLightSurface) 0.22f else 0.09f) * alphaScale)

    // Subtle horizontal wood/leather burnish bands
    val bands = 6
    val bandH = h / bands
    for (b in 0 until bands) {
        val y = b * bandH + hash01(b * 23 + 3) * (bandH * 0.5f)
        drawLine(
            color = if (b % 2 == 0) darkPore.copy(alpha = darkPore.alpha * 0.65f) else lightSheen,
            start = Offset(0f, y),
            end = Offset(w, y),
            strokeWidth = 1.6f,
        )
    }

    // Fine pebbled leather dimples
    val count = ((w * h) / 1300f).roundToInt().coerceIn(20, 100)
    for (i in 0 until count) {
        val x = hash01(i * 31 + 19) * w
        val y = hash01(i * 61 + 7) * h
        val r = 0.9f + hash01(i * 17 + 13) * 1.2f
        drawCircle(if (i % 3 == 0) lightSheen else darkPore, r, Offset(x, y))
    }
}

private fun DrawScope.drawBrassStuds(
    brassColor: Color,
    highlight: Color,
    offset: Float,
    radius: Float,
) {
    val w = size.width
    val h = size.height
    val pts = listOf(
        Offset(offset, offset),
        Offset(w - offset, offset),
        Offset(offset, h - offset),
        Offset(w - offset, h - offset),
    )
    for (p in pts) {
        drawCircle(Color.Black.copy(alpha = 0.35f), radius + 0.5f, Offset(p.x + 0.6f, p.y + 0.7f))
        drawCircle(brassColor, radius, p)
        drawCircle(highlight.copy(alpha = 0.7f), radius * 0.38f, Offset(p.x - radius * 0.25f, p.y - radius * 0.25f))
    }
}

private fun DrawScope.drawCrystalFacets(
    tokens: UiThemeTokens,
    alphaScale: Float,
) {
    val w = size.width
    val h = size.height
    val facetLight = tokens.surfaceHighlight.copy(alpha = (if (tokens.isLightSurface) 0.24f else 0.10f) * alphaScale)
    val facetAccent = tokens.accent.copy(alpha = (if (tokens.isLightSurface) 0.06f else 0.08f) * alphaScale)

    // Upper-left crystalline prism facet
    val p1 = Path().apply {
        moveTo(0f, 0f)
        lineTo(w * 0.58f, 0f)
        lineTo(w * 0.24f, h * 0.62f)
        lineTo(0f, h * 0.38f)
        close()
    }
    drawPath(p1, color = facetLight)

    // Lower-right accent facet
    val p2 = Path().apply {
        moveTo(w, h)
        lineTo(w * 0.42f, h)
        lineTo(w * 0.76f, h * 0.34f)
        lineTo(w, h * 0.55f)
        close()
    }
    drawPath(p2, color = facetAccent)

    // Fine diagonal crystal reflection edge
    drawLine(
        color = facetLight.copy(alpha = facetLight.alpha * 1.4f),
        start = Offset(w * 0.58f, 0f),
        end = Offset(w * 0.24f, h * 0.62f),
        strokeWidth = 1f,
    )
}

private fun DrawScope.drawArcaneCornerDiamonds(
    color: Color,
    inset: Float,
    radius: Float,
) {
    val w = size.width
    val h = size.height
    val centers = listOf(
        Offset(inset, inset),
        Offset(w - inset, inset),
        Offset(inset, h - inset),
        Offset(w - inset, h - inset),
    )
    for (c in centers) {
        val diamond = Path().apply {
            moveTo(c.x, c.y - radius)
            lineTo(c.x + radius, c.y)
            lineTo(c.x, c.y + radius)
            lineTo(c.x - radius, c.y)
            close()
        }
        drawPath(diamond, color = color)
    }
}

private fun DrawScope.drawVignetteFrame(color: Color) {
    val w = size.width
    val h = size.height
    val edge = (min(w, h) * 0.08f).coerceIn(12f, 44f)
    drawRect(
        brush = Brush.verticalGradient(listOf(color, Color.Transparent), startY = 0f, endY = edge),
        size = Size(w, edge),
    )
    drawRect(
        brush = Brush.verticalGradient(listOf(Color.Transparent, color), startY = h - edge, endY = h),
        topLeft = Offset(0f, h - edge),
        size = Size(w, edge),
    )
}

/**
 * Miniature procedural preview tile showing a Visual Theme's distinct surface texture, border craft,
 * and mini button chrome inside the Settings -> Theme Studio selector cards.
 */
@Composable
fun VisualThemeSwatchCanvas(
    tokens: UiThemeTokens,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cr = if (tokens.visualTheme == UiVisualTheme.PIXEL_BEVEL) 0f else 6.dp.toPx()
        drawThemedSurfaceInternal(
            tokens = tokens,
            baseColor = tokens.bgSurface,
            borderColor = tokens.borderStrong,
            kind = ThemedSurfaceKind.CARD,
            cornerPx = cr,
            borderPx = 1.4.dp.toPx(),
            accented = true,
        )
        // Mini header line
        val pad = 7.dp.toPx()
        drawLine(
            color = tokens.textTitle.copy(alpha = 0.85f),
            start = Offset(pad, pad + 3.dp.toPx()),
            end = Offset(w * 0.56f, pad + 3.dp.toPx()),
            strokeWidth = 2.dp.toPx(),
        )
        // Mini body rule
        drawLine(
            color = tokens.textMuted.copy(alpha = 0.65f),
            start = Offset(pad, pad + 9.dp.toPx()),
            end = Offset(w * 0.78f, pad + 9.dp.toPx()),
            strokeWidth = 1.3.dp.toPx(),
        )
        // Mini button chip in bottom-right of swatch
        val btnW = (w * 0.44f).coerceAtLeast(18.dp.toPx())
        val btnH = 11.dp.toPx()
        val bx = w - pad - btnW
        val by = h - pad - btnH
        drawRoundRect(
            color = tokens.accent,
            topLeft = Offset(bx, by),
            size = Size(btnW, btnH),
            cornerRadius = CornerRadius(if (tokens.visualTheme == UiVisualTheme.PIXEL_BEVEL) 0f else 3.dp.toPx()),
        )
        if (tokens.visualTheme == UiVisualTheme.PARCHMENT || tokens.visualTheme == UiVisualTheme.LEATHER_WOOD) {
            drawRoundRect(
                color = tokens.accentContrast.copy(alpha = 0.45f),
                topLeft = Offset(bx + 1.5.dp.toPx(), by + 1.5.dp.toPx()),
                size = Size(btnW - 3.dp.toPx(), btnH - 3.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx()),
                style = Stroke(width = 0.7.dp.toPx()),
            )
        }
    }
}
