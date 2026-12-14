package com.example.ui.canvas

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.game.data.TRIM_STYLES
import com.example.game.model.CampStyle
import com.example.game.model.HouseMaterial
import com.example.game.model.Season
import com.example.game.model.TrimStyle
import java.util.LinkedHashMap
import kotlin.math.roundToInt

const val TILE_WF = 56f
const val TILE_HF = 28f

object PixelRenderState {
    var shadowFactor: Float = 1.0f
    var lightIntensity: Float = 1.0f
    var resolvedLoreShrines: List<String> = emptyList()
    var currentSeason: Season = Season.SPRING
    var homesteadTier: Int = 0
    var campStyle: CampStyle = CampStyle.PAVILION
    var houseMaterial: HouseMaterial = HouseMaterial.TIMBER_THATCH
    var homesteadPrimaryColor: String = "#b45309"
    var homesteadRoofColor: String = "#7c2d12"
    var homesteadAccentColor: String = "#fbbf24"
    val homesteadRenderKey: String
        get() = "$homesteadTier:${campStyle.wire}:${houseMaterial.wire}:$homesteadPrimaryColor:$homesteadRoofColor:$homesteadAccentColor"
}

object PixelPaints {
    val fill = Paint().apply {
        style = Paint.Style.FILL
        isAntiAlias = false
        isFilterBitmap = false
    }
    val stroke = Paint().apply {
        style = Paint.Style.STROKE
        isAntiAlias = false
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    val bitmap = Paint().apply {
        isAntiAlias = false
        isFilterBitmap = false
    }
    val smoothBitmap = Paint().apply {
        isAntiAlias = true
        isFilterBitmap = true
    }
    val multiplyBitmap = Paint().apply {
        isAntiAlias = false
        isFilterBitmap = false
        xfermode = PorterDuffXfermode(PorterDuff.Mode.MULTIPLY)
    }
    val addBitmap = Paint().apply {
        isAntiAlias = false
        isFilterBitmap = false
        xfermode = PorterDuffXfermode(PorterDuff.Mode.ADD)
    }
    val screenPaint = Paint().apply {
        isAntiAlias = false
        xfermode = PorterDuffXfermode(PorterDuff.Mode.SCREEN)
    }
    val path = Path()
    val rectF = RectF()
    val tmpRectF = RectF()
}

private val hexColorCache = HashMap<String, Int>(256)

fun parseHexColor(hex: String?, fallback: Int = Color.WHITE): Int {
    if (hex.isNullOrBlank()) return fallback
    hexColorCache[hex]?.let { return it }
    val parsed = try {
        val trimmed = hex.trim()
        if (trimmed.startsWith("rgba(", ignoreCase = true) || trimmed.startsWith("rgb(", ignoreCase = true)) {
            val inner = trimmed.substringAfter('(').substringBefore(')').split(',')
            val r = inner.getOrNull(0)?.trim()?.toFloatOrNull()?.roundToInt()?.coerceIn(0, 255) ?: 255
            val g = inner.getOrNull(1)?.trim()?.toFloatOrNull()?.roundToInt()?.coerceIn(0, 255) ?: 255
            val b = inner.getOrNull(2)?.trim()?.toFloatOrNull()?.roundToInt()?.coerceIn(0, 255) ?: 255
            val a = inner.getOrNull(3)?.trim()?.toFloatOrNull()?.let { (it * 255f).roundToInt().coerceIn(0, 255) } ?: 255
            Color.argb(a, r, g, b)
        } else if (trimmed.startsWith("#")) {
            val clean = trimmed.substring(1)
            if (clean.length == 3) {
                val r = clean[0].toString().repeat(2).toInt(16)
                val g = clean[1].toString().repeat(2).toInt(16)
                val b = clean[2].toString().repeat(2).toInt(16)
                Color.rgb(r, g, b)
            } else {
                Color.parseColor(trimmed)
            }
        } else {
            Color.parseColor("#$trimmed")
        }
    } catch (_: Throwable) {
        fallback
    }
    if (hexColorCache.size < 1024) {
        hexColorCache[hex] = parsed
    }
    return parsed
}

fun argbWithAlpha(color: Int, alpha01: Float): Int {
    val a = (Color.alpha(color) * alpha01.coerceIn(0f, 1f)).roundToInt().coerceIn(0, 255)
    return Color.argb(a, Color.red(color), Color.green(color), Color.blue(color))
}

fun getTrimColorHex(trim: TrimStyle): String? {
    if (trim == TrimStyle.NONE) return null
    return TRIM_STYLES.firstOrNull { it.id == trim }?.colorHex
}

inline fun px(
    canvas: Canvas,
    ox: Float,
    oy: Float,
    p: Float,
    gx: Float,
    gy: Float,
    gw: Float,
    gh: Float,
    colorHex: String,
    alpha: Float = 1f,
) {
    pxColor(canvas, ox, oy, p, gx, gy, gw, gh, parseHexColor(colorHex), alpha)
}

fun pxColor(
    canvas: Canvas,
    ox: Float,
    oy: Float,
    p: Float,
    gx: Float,
    gy: Float,
    gw: Float,
    gh: Float,
    color: Int,
    alpha: Float = 1f,
) {
    val paint = PixelPaints.fill
    paint.color = if (alpha < 0.999f) argbWithAlpha(color, alpha) else color
    val l = (ox + gx * p).roundToInt().toFloat()
    val t = (oy + gy * p).roundToInt().toFloat()
    val w = (gw * p).roundToInt().toFloat()
    val h = (gh * p).roundToInt().toFloat()
    canvas.drawRect(l, t, l + w, t + h, paint)
}

fun drawEllipseFill(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    rx: Float,
    ry: Float,
    color: Int,
) {
    val paint = PixelPaints.fill
    paint.color = color
    PixelPaints.rectF.set(cx - rx, cy - ry, cx + rx, cy + ry)
    canvas.drawOval(PixelPaints.rectF, paint)
}

fun drawCircleFill(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    r: Float,
    color: Int,
) {
    val paint = PixelPaints.fill
    paint.color = color
    canvas.drawCircle(cx, cy, r, paint)
}

fun drawCircleStroke(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    r: Float,
    color: Int,
    strokeWidth: Float = 1.5f,
) {
    val paint = PixelPaints.stroke
    paint.color = color
    paint.strokeWidth = strokeWidth
    canvas.drawCircle(cx, cy, r, paint)
}

private data class AmbientStop(val t: Float, val r: Int, val g: Int, val b: Int)

private val AMBIENT_STOPS = listOf(
    AmbientStop(0.0f, 40, 52, 96),
    AmbientStop(0.18f, 52, 64, 112),
    AmbientStop(0.245f, 232, 162, 126),
    AmbientStop(0.31f, 255, 248, 234),
    AmbientStop(0.52f, 255, 253, 246),
    AmbientStop(0.73f, 252, 212, 152),
    AmbientStop(0.8f, 182, 110, 128),
    AmbientStop(0.86f, 48, 58, 106),
    AmbientStop(1.0f, 40, 52, 96),
)

fun getAmbientLightRgb(timeOfDay: Double, isDead: Boolean): Triple<Int, Int, Int> {
    val t = (((timeOfDay % 1.0) + 1.0) % 1.0).toFloat()
    var a = AMBIENT_STOPS.first()
    var b = AMBIENT_STOPS.last()
    for (i in 0 until AMBIENT_STOPS.lastIndex) {
        if (t >= AMBIENT_STOPS[i].t && t <= AMBIENT_STOPS[i + 1].t) {
            a = AMBIENT_STOPS[i]
            b = AMBIENT_STOPS[i + 1]
            break
        }
    }
    val span = (b.t - a.t).coerceAtLeast(0.0001f)
    val f = (t - a.t) / span
    var r = (a.r + (b.r - a.r) * f).roundToInt()
    var g = (a.g + (b.g - a.g) * f).roundToInt()
    var bl = (a.b + (b.b - a.b) * f).roundToInt()
    if (isDead) {
        r = maxOf(r, 110)
        g = maxOf(g, 118)
        bl = maxOf(bl, 134)
    }
    return Triple(r, g, bl)
}

private val radialLightSpriteCache = HashMap<Long, Bitmap>(64)

fun getRadialLightSprite(r: Int, g: Int, b: Int): Bitmap {
    val key = ((r.toLong() and 0xFF) shl 16) or ((g.toLong() and 0xFF) shl 8) or (b.toLong() and 0xFF)
    radialLightSpriteCache[key]?.let { return it }

    val size = 128
    val half = size / 2f
    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val grad = RadialGradient(
        half, half, half,
        intArrayOf(
            Color.argb(255, r, g, b),
            Color.argb(148, r, g, b),
            Color.argb(46, r, g, b),
            Color.argb(0, r, g, b),
        ),
        floatArrayOf(0f, 0.35f, 0.72f, 1f),
        Shader.TileMode.CLAMP,
    )
    val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = grad }
    c.drawRect(0f, 0f, size.toFloat(), size.toFloat(), p)
    radialLightSpriteCache[key] = bmp
    return bmp
}

private data class CachedLabelSprite(
    val bitmap: Bitmap,
    val w: Int,
    val h: Int,
    val baselineY: Float,
)

private const val MAX_CACHED_LABELS = 256
private val labelSpriteCache = object : LinkedHashMap<String, CachedLabelSprite>(128, 0.75f, true) {
    override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, CachedLabelSprite>?): Boolean {
        return size > MAX_CACHED_LABELS
    }
}

private val labelPaint = Paint().apply {
    isAntiAlias = false
    textAlign = Paint.Align.CENTER
}

fun drawCachedLabel(
    canvas: Canvas,
    text: String,
    x: Float,
    y: Float,
    colorHex: String,
    textSizePx: Float = 10f,
    bold: Boolean = true,
    shadowHex: String? = null,
    typeface: Typeface = Typeface.SANS_SERIF,
) {
    if (text.isBlank()) return
    val key = "$textSizePx|$bold|$colorHex|${shadowHex ?: ""}|$text"
    val entry = labelSpriteCache[key] ?: run {
        labelPaint.textSize = textSizePx
        labelPaint.typeface = if (bold) Typeface.create(typeface, Typeface.BOLD) else typeface
        val measured = labelPaint.measureText(text)
        val w = maxOf(8, (measured + 12f).toInt())
        val h = (textSizePx * 2.4f).toInt().coerceAtLeast(24)
        val baselineY = h * 0.72f
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val lc = Canvas(bmp)
        val cx = w * 0.5f
        if (shadowHex != null) {
            labelPaint.color = parseHexColor(shadowHex, Color.BLACK)
            lc.drawText(text, cx + 1f, baselineY + 1f, labelPaint)
        }
        labelPaint.color = parseHexColor(colorHex, Color.WHITE)
        lc.drawText(text, cx, baselineY, labelPaint)
        CachedLabelSprite(bmp, w, h, baselineY).also { labelSpriteCache[key] = it }
    }
    canvas.drawBitmap(
        entry.bitmap,
        (x - entry.w * 0.5f).roundToInt().toFloat(),
        (y - entry.baselineY).roundToInt().toFloat(),
        PixelPaints.bitmap,
    )
}
