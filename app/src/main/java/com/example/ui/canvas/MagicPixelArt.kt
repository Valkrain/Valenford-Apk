package com.example.ui.canvas

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import com.example.game.data.SPELL_MAP
import com.example.game.data.SPELL_SCROLL_BY_TEMPLATE
import com.example.game.data.isSpellScrollTemplate
import com.example.game.model.ItemVisuals
import com.example.game.model.SpellDef
import com.example.game.model.SpellId
import com.example.game.model.SpellKind
import com.example.game.model.SpellSchool
import kotlin.math.min
import kotlin.math.roundToInt

private val mPaint = Paint().apply {
    style = Paint.Style.FILL
    isAntiAlias = false
}

private fun parseMagicHex(hex: String): Int = try {
    Color.parseColor(hex)
} catch (_: Throwable) {
    Color.rgb(192, 132, 252)
}

private fun mpx(
    canvas: Canvas,
    ox: Float,
    oy: Float,
    p: Float,
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    colorHex: String,
    alpha: Float = 1f,
) {
    val base = parseMagicHex(colorHex)
    mPaint.color = base
    mPaint.alpha = (alpha * 255f).roundToInt().coerceIn(0, 255)
    val l = (ox + x * p).roundToInt().toFloat()
    val t = (oy + y * p).roundToInt().toFloat()
    val r = (ox + (x + w) * p).roundToInt().toFloat()
    val b = (oy + (y + h) * p).roundToInt().toFloat()
    canvas.drawRect(l, t, r, b, mPaint)
}

private val CARTOGRAPHY_CHART_TEMPLATES = setOf(
    "riddle_treasure_scroll",
    "expedition_chain_ledger",
    "dungeon_vault_chart",
    "guild_survey_chart",
    "homestead_deed",
    "smoke_pellet",
    "forged_watch_writ",
)

fun hasCustomMagicSprite(templateId: String?): Boolean {
    if (templateId == null) return false
    return isSpellScrollTemplate(templateId) || templateId in CARTOGRAPHY_CHART_TEMPLATES
}

fun drawCartographyChartSprite(
    canvas: Canvas,
    templateId: String,
    ox: Float,
    oy: Float,
    p: Float,
) {
    when (templateId) {
        "riddle_treasure_scroll" -> {
            mpx(canvas, ox, oy, p, 2.2f, 2.4f, 11.6f, 1.8f, "#8b5a2b")
            mpx(canvas, ox, oy, p, 2.2f, 11.8f, 11.6f, 1.8f, "#8b5a2b")
            mpx(canvas, ox, oy, p, 3.2f, 4.0f, 9.6f, 8.0f, "#f5deb3")
            mpx(canvas, ox, oy, p, 3.2f, 4.0f, 1.2f, 8.0f, "#d2b48c")
            mpx(canvas, ox, oy, p, 6.2f, 5.2f, 3.6f, 1.0f, "#78350f")
            mpx(canvas, ox, oy, p, 8.6f, 6.2f, 1.2f, 1.6f, "#78350f")
            mpx(canvas, ox, oy, p, 7.2f, 7.6f, 1.6f, 1.4f, "#78350f")
            mpx(canvas, ox, oy, p, 7.4f, 9.6f, 1.2f, 1.2f, "#dc2626")
        }
        "expedition_chain_ledger" -> {
            mpx(canvas, ox, oy, p, 2.6f, 2.2f, 10.8f, 11.6f, "#5c3317")
            mpx(canvas, ox, oy, p, 3.6f, 3.0f, 8.8f, 10.0f, "#8d5b34")
            mpx(canvas, ox, oy, p, 2.6f, 2.2f, 1.6f, 11.6f, "#fbbf24")
            mpx(canvas, ox, oy, p, 5.2f, 4.4f, 5.8f, 1.4f, "#fef3c7")
            mpx(canvas, ox, oy, p, 5.8f, 7.2f, 4.4f, 4.2f, "#fbbf24")
            mpx(canvas, ox, oy, p, 6.8f, 8.2f, 2.4f, 2.2f, "#dc2626")
        }
        "dungeon_vault_chart" -> {
            mpx(canvas, ox, oy, p, 2.0f, 2.6f, 12.0f, 10.8f, "#475569")
            mpx(canvas, ox, oy, p, 3.0f, 3.6f, 10.0f, 8.8f, "#cbd5e1")
            mpx(canvas, ox, oy, p, 4.2f, 4.8f, 3.0f, 2.6f, "#334155")
            mpx(canvas, ox, oy, p, 8.8f, 4.8f, 3.0f, 2.6f, "#334155")
            mpx(canvas, ox, oy, p, 6.8f, 6.2f, 2.4f, 4.2f, "#334155")
            mpx(canvas, ox, oy, p, 9.4f, 9.2f, 2.2f, 2.2f, "#fbbf24")
        }
        "homestead_deed" -> {
            // Royal Homestead Land Deed: gilded rollers, warm vellum parchment, house emblem & crimson wax seal
            mpx(canvas, ox, oy, p, 1.8f, 2.0f, 12.4f, 1.8f, "#b45309")
            mpx(canvas, ox, oy, p, 2.4f, 2.0f, 11.2f, 1.0f, "#fbbf24")
            mpx(canvas, ox, oy, p, 1.8f, 12.2f, 12.4f, 1.8f, "#b45309")
            mpx(canvas, ox, oy, p, 2.4f, 12.2f, 11.2f, 1.0f, "#fbbf24")
            mpx(canvas, ox, oy, p, 2.8f, 3.8f, 10.4f, 8.4f, "#fef3c7")
            mpx(canvas, ox, oy, p, 2.8f, 3.8f, 1.2f, 8.4f, "#e7d3a3")
            // Small inked cottage roof & walls motif
            mpx(canvas, ox, oy, p, 5.4f, 5.2f, 4.4f, 1.0f, "#78350f")
            mpx(canvas, ox, oy, p, 6.2f, 4.4f, 2.8f, 0.9f, "#92400e")
            mpx(canvas, ox, oy, p, 6.0f, 6.2f, 3.2f, 2.4f, "#92400e")
            mpx(canvas, ox, oy, p, 7.2f, 7.2f, 0.9f, 1.4f, "#fef3c7")
            // Charter script lines
            mpx(canvas, ox, oy, p, 4.6f, 9.5f, 4.2f, 0.8f, "#a16207")
            mpx(canvas, ox, oy, p, 4.6f, 10.8f, 3.2f, 0.8f, "#a16207")
            // Crimson & gold royal wax seal
            mpx(canvas, ox, oy, p, 9.4f, 8.6f, 3.0f, 3.0f, "#b91c1c")
            mpx(canvas, ox, oy, p, 10.0f, 9.2f, 1.8f, 1.8f, "#ef4444")
            mpx(canvas, ox, oy, p, 10.4f, 9.6f, 1.0f, 1.0f, "#fde047")
        }
        "smoke_pellet" -> {
            // Shadow Smoke Pellet: soot-wrapped dark sphere with indigo & violet smoke wisps
            mpx(canvas, ox, oy, p, 3.0f, 5.2f, 10.0f, 8.2f, "#312e81", alpha = 0.28f)
            mpx(canvas, ox, oy, p, 4.4f, 6.0f, 7.2f, 7.2f, "#1e1b4b")
            mpx(canvas, ox, oy, p, 5.2f, 6.8f, 5.6f, 5.6f, "#312e81")
            mpx(canvas, ox, oy, p, 5.6f, 7.2f, 2.2f, 2.0f, "#818cf8")
            mpx(canvas, ox, oy, p, 6.0f, 7.6f, 1.0f, 1.0f, "#e0e7ff")
            // Twine wrap band
            mpx(canvas, ox, oy, p, 4.4f, 9.2f, 7.2f, 1.1f, "#64748b")
            // Rising curl of silver-violet smoke
            mpx(canvas, ox, oy, p, 7.0f, 4.4f, 2.2f, 1.8f, "#94a3b8")
            mpx(canvas, ox, oy, p, 8.4f, 2.8f, 2.6f, 1.8f, "#a5b4fc", alpha = 0.85f)
            mpx(canvas, ox, oy, p, 5.8f, 2.0f, 2.6f, 1.4f, "#cbd5e1", alpha = 0.72f)
        }
        "forged_watch_writ" -> {
            // Forged Watch Writ: official cream parchment with royal indigo ribbon & gold Watch emblem
            mpx(canvas, ox, oy, p, 2.4f, 2.2f, 11.2f, 11.6f, "#475569")
            mpx(canvas, ox, oy, p, 3.2f, 3.0f, 9.6f, 10.0f, "#fef3c7")
            mpx(canvas, ox, oy, p, 3.2f, 3.0f, 1.0f, 10.0f, "#e2c896")
            // Counterfeit Watch calligraphy lines
            mpx(canvas, ox, oy, p, 4.8f, 4.4f, 6.4f, 0.9f, "#334155")
            mpx(canvas, ox, oy, p, 4.8f, 6.0f, 5.4f, 0.9f, "#475569")
            mpx(canvas, ox, oy, p, 4.8f, 7.6f, 4.0f, 0.9f, "#475569")
            // Indigo silk ribbon & gilded Watch wax stamp
            mpx(canvas, ox, oy, p, 8.6f, 8.2f, 3.2f, 3.2f, "#4338ca")
            mpx(canvas, ox, oy, p, 9.2f, 8.8f, 2.0f, 2.0f, "#818cf8")
            mpx(canvas, ox, oy, p, 9.7f, 9.3f, 1.0f, 1.0f, "#fde047")
            mpx(canvas, ox, oy, p, 9.2f, 11.4f, 0.9f, 1.8f, "#312e81")
            mpx(canvas, ox, oy, p, 10.5f, 11.4f, 0.9f, 1.8f, "#312e81")
        }
        else -> {
            // guild_survey_chart
            mpx(canvas, ox, oy, p, 2.0f, 2.8f, 12.0f, 10.4f, "#0284c7")
            mpx(canvas, ox, oy, p, 2.8f, 3.6f, 10.4f, 8.8f, "#e0f2fe")
            mpx(canvas, ox, oy, p, 4.6f, 5.2f, 6.8f, 5.6f, "#38bdf8", alpha = 0.45f)
            mpx(canvas, ox, oy, p, 7.4f, 4.4f, 1.2f, 7.2f, "#0369a1")
            mpx(canvas, ox, oy, p, 4.4f, 7.4f, 7.2f, 1.2f, "#0369a1")
            mpx(canvas, ox, oy, p, 6.8f, 6.8f, 2.4f, 2.4f, "#fbbf24")
        }
    }
}

/**
 * Draws a 16x16 pixel-art Lost Spell Scroll with school-colored wax seal, ribbon, and glowing rune.
 */
fun drawSpellScrollSprite(
    canvas: Canvas,
    templateId: String,
    ox: Float,
    oy: Float,
    p: Float,
) {
    val spec = SPELL_SCROLL_BY_TEMPLATE[templateId]
    val sp = spec?.let { SPELL_MAP[it.spellId] }
    val sealColor = sp?.color ?: "#c084fc"
    val ribbonColor = when (sp?.school) {
        SpellSchool.ELEMENTAL -> "#f97316"
        SpellSchool.LIGHT -> "#fbbf24"
        SpellSchool.SHADOW -> "#9333ea"
        SpellSchool.UTILITY -> "#38bdf8"
        null -> "#a855f7"
    }
    val rollerColor = when (spec?.tier ?: 1) {
        5 -> "#fbbf24"
        4 -> "#e2e8f0"
        3 -> "#94a3b8"
        else -> "#92400e"
    }
    val paperBody = if ((spec?.tier ?: 1) >= 4) "#fef3c7" else "#fde68a"
    val paperShadow = if ((spec?.tier ?: 1) >= 4) "#f59e0b" else "#d97706"

    // Subtle arcane halo behind high-tier scrolls
    if ((spec?.tier ?: 1) >= 3) {
        mpx(canvas, ox, oy, p, 2.0f, 2.0f, 12.0f, 12.0f, sealColor, alpha = 0.22f)
    }

    // Top & bottom wooden/gilded rollers
    mpx(canvas, ox, oy, p, 2.2f, 2.2f, 11.6f, 2.0f, rollerColor)
    mpx(canvas, ox, oy, p, 1.6f, 2.5f, 1.2f, 1.4f, "#fef08a")
    mpx(canvas, ox, oy, p, 13.2f, 2.5f, 1.2f, 1.4f, "#fef08a")

    mpx(canvas, ox, oy, p, 2.2f, 11.8f, 11.6f, 2.0f, rollerColor)
    mpx(canvas, ox, oy, p, 1.6f, 12.1f, 1.2f, 1.4f, "#fef08a")
    mpx(canvas, ox, oy, p, 13.2f, 12.1f, 1.2f, 1.4f, "#fef08a")

    // Parchment body
    mpx(canvas, ox, oy, p, 3.2f, 4.0f, 9.6f, 8.0f, paperBody)
    mpx(canvas, ox, oy, p, 3.2f, 4.0f, 1.2f, 8.0f, paperShadow)
    mpx(canvas, ox, oy, p, 11.6f, 4.0f, 1.2f, 8.0f, paperShadow)

    // Inked arcane text lines
    mpx(canvas, ox, oy, p, 5.0f, 5.2f, 6.0f, 0.9f, "#78350f")
    mpx(canvas, ox, oy, p, 5.0f, 6.8f, 4.6f, 0.9f, "#78350f")
    mpx(canvas, ox, oy, p, 5.0f, 10.0f, 5.8f, 0.9f, "#78350f")

    // School ribbon & glowing wax seal
    mpx(canvas, ox, oy, p, 3.2f, 7.6f, 9.6f, 1.6f, ribbonColor)
    mpx(canvas, ox, oy, p, 6.6f, 6.8f, 2.8f, 3.2f, sealColor)
    mpx(canvas, ox, oy, p, 7.4f, 7.6f, 1.2f, 1.6f, "#ffffff")
}

/**
 * Draws a crisp 16x16 pixel-art Spell Sigil icon tailored by SpellSchool, SpellKind, and SpellId
 * for use on the 3 Quick Spell HUD buttons and Grimoire cards.
 */
fun drawSpellSigil(
    canvas: Canvas,
    spell: SpellDef,
    ox: Float,
    oy: Float,
    p: Float,
) {
    val mainCol = spell.color
    val hiCol = "#f8fafc"
    val schoolAccent = when (spell.school) {
        SpellSchool.ELEMENTAL -> "#fb923c"
        SpellSchool.LIGHT -> "#fef08a"
        SpellSchool.SHADOW -> "#c084fc"
        SpellSchool.UTILITY -> "#7dd3fc"
    }
    val darkCore = when (spell.school) {
        SpellSchool.ELEMENTAL -> "#9a3412"
        SpellSchool.LIGHT -> "#b45309"
        SpellSchool.SHADOW -> "#3b0764"
        SpellSchool.UTILITY -> "#1e3a8a"
    }

    // Soft pixel diamond aura behind sigil
    mpx(canvas, ox, oy, p, 4.0f, 2.5f, 8.0f, 11.0f, mainCol, alpha = 0.20f)
    mpx(canvas, ox, oy, p, 2.5f, 4.0f, 11.0f, 8.0f, mainCol, alpha = 0.20f)

    when (spell.kind) {
        SpellKind.SELF_HEAL -> {
            // Radiant pixel cross / chalice heart
            mpx(canvas, ox, oy, p, 6.2f, 2.2f, 3.6f, 11.6f, mainCol)
            mpx(canvas, ox, oy, p, 2.2f, 6.2f, 11.6f, 3.6f, mainCol)
            mpx(canvas, ox, oy, p, 7.0f, 3.4f, 2.0f, 9.2f, hiCol)
            mpx(canvas, ox, oy, p, 3.4f, 7.0f, 9.2f, 2.0f, hiCol)
            mpx(canvas, ox, oy, p, 2.4f, 2.4f, 1.8f, 1.8f, schoolAccent)
            mpx(canvas, ox, oy, p, 11.8f, 11.8f, 1.8f, 1.8f, schoolAccent)
        }
        SpellKind.WARD -> {
            // Arcane hexagonal shield barrier
            mpx(canvas, ox, oy, p, 3.2f, 2.2f, 9.6f, 6.8f, mainCol)
            mpx(canvas, ox, oy, p, 4.4f, 9.0f, 7.2f, 2.8f, mainCol)
            mpx(canvas, ox, oy, p, 6.0f, 11.8f, 4.0f, 2.0f, mainCol)
            mpx(canvas, ox, oy, p, 4.6f, 3.4f, 6.8f, 6.4f, darkCore)
            mpx(canvas, ox, oy, p, 6.6f, 4.4f, 2.8f, 5.4f, schoolAccent)
            mpx(canvas, ox, oy, p, 5.4f, 6.2f, 5.2f, 1.8f, hiCol)
        }
        SpellKind.BLINK_STEP -> {
            // Twin crescent teleportation streaks
            mpx(canvas, ox, oy, p, 2.0f, 7.4f, 4.5f, 1.6f, darkCore)
            mpx(canvas, ox, oy, p, 4.2f, 6.2f, 5.8f, 1.8f, mainCol)
            mpx(canvas, ox, oy, p, 7.2f, 4.0f, 5.4f, 2.4f, schoolAccent)
            mpx(canvas, ox, oy, p, 9.8f, 2.6f, 3.4f, 5.4f, mainCol)
            mpx(canvas, ox, oy, p, 10.6f, 3.8f, 2.0f, 3.0f, hiCol)
            mpx(canvas, ox, oy, p, 3.2f, 10.4f, 6.4f, 1.6f, mainCol)
            mpx(canvas, ox, oy, p, 11.6f, 9.6f, 2.2f, 2.2f, hiCol)
        }
        SpellKind.BUFF_AURA -> {
            // Ascending speed/wings sigil or hourglass
            mpx(canvas, ox, oy, p, 6.8f, 2.2f, 2.4f, 11.6f, mainCol)
            mpx(canvas, ox, oy, p, 4.4f, 4.2f, 7.2f, 2.0f, schoolAccent)
            mpx(canvas, ox, oy, p, 2.6f, 6.2f, 3.2f, 2.0f, mainCol)
            mpx(canvas, ox, oy, p, 10.2f, 6.2f, 3.2f, 2.0f, mainCol)
            mpx(canvas, ox, oy, p, 4.6f, 9.2f, 6.8f, 1.8f, schoolAccent)
            mpx(canvas, ox, oy, p, 7.2f, 3.4f, 1.6f, 7.0f, hiCol)
        }
        SpellKind.MULTI_PROJ -> {
            // 3-arrow fan volley of bolts
            mpx(canvas, ox, oy, p, 2.2f, 3.0f, 4.2f, 2.4f, mainCol)
            mpx(canvas, ox, oy, p, 4.8f, 2.4f, 2.0f, 2.0f, hiCol)
            mpx(canvas, ox, oy, p, 5.2f, 6.8f, 6.4f, 2.4f, mainCol)
            mpx(canvas, ox, oy, p, 10.4f, 6.2f, 2.8f, 3.6f, schoolAccent)
            mpx(canvas, ox, oy, p, 11.2f, 7.0f, 1.8f, 1.8f, hiCol)
            mpx(canvas, ox, oy, p, 2.2f, 10.8f, 4.6f, 2.4f, mainCol)
            mpx(canvas, ox, oy, p, 5.4f, 11.2f, 2.2f, 2.0f, hiCol)
        }
        SpellKind.CHAIN_PROJ -> {
            // Jagged lightning bolt
            mpx(canvas, ox, oy, p, 7.6f, 1.6f, 4.2f, 2.8f, schoolAccent)
            mpx(canvas, ox, oy, p, 5.4f, 4.2f, 4.6f, 2.8f, mainCol)
            mpx(canvas, ox, oy, p, 3.6f, 6.8f, 8.8f, 2.4f, mainCol)
            mpx(canvas, ox, oy, p, 7.0f, 9.0f, 4.2f, 2.8f, mainCol)
            mpx(canvas, ox, oy, p, 4.6f, 11.6f, 4.2f, 2.8f, schoolAccent)
            mpx(canvas, ox, oy, p, 6.4f, 5.0f, 3.2f, 4.4f, hiCol)
        }
        SpellKind.AOE_PROJ -> {
            // Blazing meteor / frost burst orb
            mpx(canvas, ox, oy, p, 4.0f, 4.0f, 8.0f, 8.0f, mainCol)
            mpx(canvas, ox, oy, p, 5.2f, 2.4f, 5.6f, 11.2f, mainCol)
            mpx(canvas, ox, oy, p, 2.4f, 5.2f, 11.2f, 5.6f, mainCol)
            mpx(canvas, ox, oy, p, 5.6f, 5.6f, 4.8f, 4.8f, schoolAccent)
            mpx(canvas, ox, oy, p, 6.8f, 6.8f, 2.4f, 2.4f, hiCol)
            mpx(canvas, ox, oy, p, 1.8f, 2.0f, 2.0f, 2.0f, schoolAccent)
            mpx(canvas, ox, oy, p, 12.2f, 12.0f, 2.0f, 2.0f, schoolAccent)
        }
        SpellKind.DRAIN_PROJ -> {
            // Shadow siphon spiral / crescent vortex
            mpx(canvas, ox, oy, p, 4.0f, 3.2f, 8.0f, 9.6f, darkCore)
            mpx(canvas, ox, oy, p, 2.8f, 5.0f, 10.4f, 6.0f, mainCol)
            mpx(canvas, ox, oy, p, 5.2f, 4.2f, 5.6f, 7.6f, mainCol)
            mpx(canvas, ox, oy, p, 6.2f, 5.6f, 3.6f, 4.8f, darkCore)
            mpx(canvas, ox, oy, p, 7.0f, 6.6f, 2.0f, 2.8f, "#f43f5e")
            mpx(canvas, ox, oy, p, 2.2f, 2.4f, 2.4f, 2.0f, schoolAccent)
            mpx(canvas, ox, oy, p, 11.4f, 11.6f, 2.4f, 2.0f, schoolAccent)
        }
        SpellKind.RADIANT_PULSE -> {
            // Concentric shockwave ring (Sunflare / Void Singularity / Frostbite Ring)
            mpx(canvas, ox, oy, p, 3.6f, 2.0f, 8.8f, 2.0f, mainCol)
            mpx(canvas, ox, oy, p, 3.6f, 12.0f, 8.8f, 2.0f, mainCol)
            mpx(canvas, ox, oy, p, 2.0f, 3.6f, 2.0f, 8.8f, mainCol)
            mpx(canvas, ox, oy, p, 12.0f, 3.6f, 2.0f, 8.8f, mainCol)
            mpx(canvas, ox, oy, p, 5.4f, 5.4f, 5.2f, 5.2f, if (spell.id == SpellId.VOID_SINGULARITY) darkCore else schoolAccent)
            mpx(canvas, ox, oy, p, 6.8f, 6.8f, 2.4f, 2.4f, hiCol)
        }
        SpellKind.NOVA_LANCE -> {
            // Celestial 8-point starburst nova
            mpx(canvas, ox, oy, p, 6.8f, 1.4f, 2.4f, 13.2f, mainCol)
            mpx(canvas, ox, oy, p, 1.4f, 6.8f, 13.2f, 2.4f, mainCol)
            mpx(canvas, ox, oy, p, 3.4f, 3.4f, 9.2f, 9.2f, schoolAccent)
            mpx(canvas, ox, oy, p, 5.2f, 5.2f, 5.6f, 5.6f, mainCol)
            mpx(canvas, ox, oy, p, 6.4f, 6.4f, 3.2f, 3.2f, hiCol)
        }
        SpellKind.PROJECTILE -> {
            // Crisp diagonal elemental/arcane bolt comet
            mpx(canvas, ox, oy, p, 2.0f, 11.0f, 3.2f, 2.6f, darkCore)
            mpx(canvas, ox, oy, p, 4.0f, 9.0f, 4.0f, 3.0f, mainCol)
            mpx(canvas, ox, oy, p, 6.6f, 6.4f, 4.6f, 3.8f, mainCol)
            mpx(canvas, ox, oy, p, 9.2f, 3.4f, 4.6f, 4.6f, schoolAccent)
            mpx(canvas, ox, oy, p, 10.6f, 4.6f, 2.2f, 2.2f, hiCol)
        }
    }
}

/**
 * Renders any equipment sprite, Lost Spell Scroll, OR custom fishing/lure/trash/sunken sprite
 * in a consistent 16x16 pixel-art grid.
 */
@Composable
fun MagicItemSpriteCanvas(
    visuals: ItemVisuals?,
    templateId: String?,
    modifier: Modifier = Modifier,
) {
    if (visuals != null) {
        ItemSpriteCanvas(visuals = visuals, modifier = modifier)
        return
    }
    if (templateId != null && hasCustomMagicSprite(templateId)) {
        ComposeCanvas(modifier = modifier) {
            val p = min(size.width, size.height) / 16f
            val ox = (size.width - p * 16f) * 0.5f
            val oy = (size.height - p * 16f) * 0.5f
            drawIntoCanvas { c ->
                if (templateId in CARTOGRAPHY_CHART_TEMPLATES) {
                    drawCartographyChartSprite(c.nativeCanvas, templateId, ox, oy, p)
                } else {
                    drawSpellScrollSprite(c.nativeCanvas, templateId, ox, oy, p)
                }
            }
        }
        return
    }
    FishingItemSpriteCanvas(visuals = visuals, templateId = templateId, modifier = modifier)
}

/**
 * Renders a crisp procedural pixel-art Spell Sigil icon for Quick Spell HUD buttons and Grimoire cards.
 */
@Composable
fun SpellSigilCanvas(
    spell: SpellDef,
    modifier: Modifier = Modifier,
) {
    ComposeCanvas(modifier = modifier) {
        val p = min(size.width, size.height) / 16f
        val ox = (size.width - p * 16f) * 0.5f
        val oy = (size.height - p * 16f) * 0.5f
        drawIntoCanvas { c ->
            drawSpellSigil(c.nativeCanvas, spell, ox, oy, p)
        }
    }
}
