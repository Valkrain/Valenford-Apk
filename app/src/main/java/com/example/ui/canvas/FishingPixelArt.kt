package com.example.ui.canvas

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import com.example.game.data.FishSpeciesMeta
import com.example.game.model.GameItem
import com.example.game.model.ItemVisuals
import kotlin.math.min

// ============================================================
// COHESIVE PROCEDURAL PIXEL-ART SPRITES & COMPENDIUM ART
// FOR ALL 30 FISH, 10 LURES, 8 TRASH, SUNKEN CHESTS, RELICS,
// BOTTLED MAPS, LORE SCROLLS & CURSED CATCHES
// ============================================================

private enum class FishShape {
    SLEEK,       // minnow, trout, pike, salmon, barracuda, walleye, mackerel, dace, perch
    BROAD,       // sunfish, snapper, carp, astralkoi, tide_emperor, moonbass
    WHISKERED,   // catfish, sturgeon, coelacanth
    SERPENT,     // reefeel, cinderloach, lamprey, star_oarfish, caldera_wyrmeel
    RAY,         // abyssray
    SAILFIN,     // sailfish, grayling, void_arowana
    LANTERN,     // lanternfish
    KRAKEN,      // kraken_spawn
    LEVIATHAN,   // celestial_leviathan
}

private data class FishArtSpec(
    val shape: FishShape,
    val primary: String,
    val belly: String,
    val fin: String,
    val accent: String,
    val eye: String = "#fef08a",
    val glow: String? = null,
)

private val FISH_ART_SPECS: Map<String, FishArtSpec> = mapOf(
    // Tier I
    "fish_minnow" to FishArtSpec(FishShape.SLEEK, "#94a3b8", "#f1f5f9", "#cbd5e1", "#38bdf8"),
    "fish_trout" to FishArtSpec(FishShape.SLEEK, "#4d7c59", "#fde68a", "#fb923c", "#f43f5e"),
    "fish_sunfish" to FishArtSpec(FishShape.BROAD, "#f59e0b", "#fef08a", "#ea580c", "#38bdf8"),
    "fish_perch" to FishArtSpec(FishShape.SLEEK, "#65a30d", "#ecfccb", "#f97316", "#1e293b"),
    "fish_dace" to FishArtSpec(FishShape.SLEEK, "#64748b", "#e2e8f0", "#84cc16", "#a3e635"),
    "fish_catfish" to FishArtSpec(FishShape.WHISKERED, "#57534e", "#d6d3d1", "#78716c", "#b45309"),
    // Tier II
    "fish_pike" to FishArtSpec(FishShape.SLEEK, "#15803d", "#dcfce7", "#84cc16", "#fef08a"),
    "fish_snapper" to FishArtSpec(FishShape.BROAD, "#e11d48", "#ffe4e6", "#fb7185", "#fbbf24"),
    "fish_carp" to FishArtSpec(FishShape.BROAD, "#d97706", "#fef3c7", "#f59e0b", "#ffffff"),
    "fish_walleye" to FishArtSpec(FishShape.SLEEK, "#854d0e", "#fef08a", "#ca8a04", "#38bdf8", "#e0f2fe"),
    "fish_mackerel" to FishArtSpec(FishShape.SLEEK, "#0284c7", "#e0f2fe", "#38bdf8", "#1e3a8a"),
    "fish_lamprey" to FishArtSpec(FishShape.SERPENT, "#4c1d95", "#a78bfa", "#6d28d9", "#22c55e"),
    // Tier III
    "fish_moonbass" to FishArtSpec(FishShape.BROAD, "#3b82f6", "#dbeafe", "#818cf8", "#e0f2fe", "#7dd3fc", "#38bdf8"),
    "fish_reefeel" to FishArtSpec(FishShape.SERPENT, "#dc2626", "#fecaca", "#f59e0b", "#7f1d1d"),
    "fish_cinderloach" to FishArtSpec(FishShape.SERPENT, "#7c2d12", "#fdba74", "#f97316", "#fde047", "#fef08a", "#fb923c"),
    "fish_salmon" to FishArtSpec(FishShape.SLEEK, "#0ea5e9", "#fbcfe8", "#f43f5e", "#e2e8f0"),
    "fish_barracuda" to FishArtSpec(FishShape.SLEEK, "#0f766e", "#ccfbf1", "#2dd4bf", "#0f172a"),
    "fish_grayling" to FishArtSpec(FishShape.SAILFIN, "#6366f1", "#e0e7ff", "#c084fc", "#f0abfc", "#fef08a", "#c084fc"),
    // Tier IV
    "fish_sturgeon" to FishArtSpec(FishShape.WHISKERED, "#a16207", "#fef08a", "#eab308", "#fde047", "#ffffff", "#fbbf24"),
    "fish_astralkoi" to FishArtSpec(FishShape.BROAD, "#1d4ed8", "#f8fafc", "#a855f7", "#38bdf8", "#fef08a", "#7dd3fc"),
    "fish_abyssray" to FishArtSpec(FishShape.RAY, "#1e1b4b", "#312e81", "#6366f1", "#38bdf8", "#7dd3fc", "#38bdf8"),
    "fish_sailfish" to FishArtSpec(FishShape.SAILFIN, "#0369a1", "#e0f2fe", "#f59e0b", "#38bdf8", "#fef08a"),
    "fish_coelacanth" to FishArtSpec(FishShape.WHISKERED, "#292524", "#78716c", "#f97316", "#ef4444", "#fde047", "#f97316"),
    "fish_lanternfish" to FishArtSpec(FishShape.LANTERN, "#0f172a", "#334155", "#22d3ee", "#67e8f9", "#e0f2fe", "#22d3ee"),
    // Tier V Apex
    "fish_void_arowana" to FishArtSpec(FishShape.SAILFIN, "#3b0764", "#c084fc", "#e879f9", "#38bdf8", "#fef08a", "#c084fc"),
    "fish_kraken_spawn" to FishArtSpec(FishShape.KRAKEN, "#9f1239", "#fda4af", "#be123c", "#38bdf8", "#fde047", "#f43f5e"),
    "fish_star_oarfish" to FishArtSpec(FishShape.SERPENT, "#cbd5e1", "#f8fafc", "#ef4444", "#38bdf8", "#fef08a", "#7dd3fc"),
    "fish_caldera_wyrmeel" to FishArtSpec(FishShape.SERPENT, "#991b1b", "#fb923c", "#facc15", "#fef08a", "#ffffff", "#f97316"),
    "fish_tide_emperor" to FishArtSpec(FishShape.BROAD, "#0284c7", "#fef08a", "#f59e0b", "#fbbf24", "#ffffff", "#fbbf24"),
    "fish_celestial_leviathan" to FishArtSpec(FishShape.LEVIATHAN, "#1e1b4b", "#818cf8", "#fbbf24", "#38bdf8", "#fef08a", "#e879f9"),
)

private val fPaint = Paint().apply { isAntiAlias = false }
private val fishHexCache = HashMap<String, Int>(64)

private fun parseFishHex(hex: String): Int =
    fishHexCache.getOrPut(hex) { android.graphics.Color.parseColor(hex) }

private fun fpx(
    canvas: Canvas,
    ox: Float,
    oy: Float,
    p: Float,
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    hex: String,
    alpha: Float = 1f,
) {
    fPaint.color = parseFishHex(hex)
    fPaint.alpha = (alpha.coerceIn(0f, 1f) * 255f).toInt()
    canvas.drawRect(ox + x * p, oy + y * p, ox + (x + w) * p, oy + (y + h) * p, fPaint)
}

/** Draw a fish onto a 16x16 logical pixel grid at (ox, oy) with pixel unit p. */
private fun drawFishPixelBody(canvas: Canvas, ox: Float, oy: Float, p: Float, spec: FishArtSpec) {
    when (spec.shape) {
        FishShape.SLEEK -> {
            // Tail
            fpx(canvas, ox, oy, p, 1.2f, 5.4f, 2.2f, 2.0f, spec.fin)
            fpx(canvas, ox, oy, p, 1.2f, 8.6f, 2.2f, 2.0f, spec.fin)
            fpx(canvas, ox, oy, p, 2.4f, 6.8f, 1.8f, 2.4f, spec.primary)
            // Body
            fpx(canvas, ox, oy, p, 3.8f, 5.6f, 8.2f, 4.8f, spec.primary)
            fpx(canvas, ox, oy, p, 4.6f, 8.4f, 7.0f, 2.0f, spec.belly)
            fpx(canvas, ox, oy, p, 11.4f, 6.4f, 2.6f, 3.2f, spec.primary)
            // Dorsal & pelvic fins
            fpx(canvas, ox, oy, p, 6.0f, 3.8f, 3.8f, 1.8f, spec.fin)
            fpx(canvas, ox, oy, p, 6.6f, 10.4f, 2.4f, 1.4f, spec.fin)
            // Stripes/spots
            fpx(canvas, ox, oy, p, 6.0f, 6.2f, 1.0f, 2.0f, spec.accent)
            fpx(canvas, ox, oy, p, 8.2f, 6.2f, 1.0f, 2.0f, spec.accent)
            fpx(canvas, ox, oy, p, 10.0f, 6.6f, 0.9f, 1.5f, spec.accent)
            // Eye
            fpx(canvas, ox, oy, p, 11.8f, 6.8f, 1.2f, 1.2f, spec.eye)
            fpx(canvas, ox, oy, p, 12.2f, 7.1f, 0.6f, 0.6f, "#0f172a")
        }
        FishShape.BROAD -> {
            // Tail
            fpx(canvas, ox, oy, p, 1.2f, 5.0f, 2.4f, 6.0f, spec.fin)
            // Round full body
            fpx(canvas, ox, oy, p, 3.6f, 4.0f, 8.6f, 8.0f, spec.primary)
            fpx(canvas, ox, oy, p, 5.0f, 8.6f, 6.6f, 3.2f, spec.belly)
            fpx(canvas, ox, oy, p, 11.8f, 5.6f, 2.4f, 4.8f, spec.primary)
            // Crown/dorsal & ventral fins
            fpx(canvas, ox, oy, p, 5.2f, 2.2f, 5.2f, 2.0f, spec.fin)
            fpx(canvas, ox, oy, p, 5.8f, 11.8f, 3.8f, 1.8f, spec.fin)
            // Scales/crest accents
            fpx(canvas, ox, oy, p, 6.2f, 5.2f, 1.6f, 1.6f, spec.accent)
            fpx(canvas, ox, oy, p, 8.6f, 5.8f, 1.6f, 1.6f, spec.accent)
            fpx(canvas, ox, oy, p, 7.2f, 7.6f, 1.6f, 1.4f, spec.accent)
            // Eye
            fpx(canvas, ox, oy, p, 11.6f, 6.4f, 1.4f, 1.4f, spec.eye)
            fpx(canvas, ox, oy, p, 12.1f, 6.8f, 0.7f, 0.7f, "#0f172a")
        }
        FishShape.WHISKERED -> {
            // Heavy armored tail & body
            fpx(canvas, ox, oy, p, 1.0f, 5.2f, 2.6f, 5.4f, spec.fin)
            fpx(canvas, ox, oy, p, 3.2f, 5.0f, 9.4f, 6.0f, spec.primary)
            fpx(canvas, ox, oy, p, 4.4f, 8.8f, 8.0f, 2.2f, spec.belly)
            fpx(canvas, ox, oy, p, 12.0f, 6.2f, 2.2f, 3.8f, spec.primary)
            // Armored scutes along back
            fpx(canvas, ox, oy, p, 4.6f, 4.0f, 1.6f, 1.2f, spec.accent)
            fpx(canvas, ox, oy, p, 7.2f, 3.8f, 1.8f, 1.4f, spec.accent)
            fpx(canvas, ox, oy, p, 9.8f, 4.2f, 1.6f, 1.2f, spec.accent)
            // Whiskers / barbels
            fpx(canvas, ox, oy, p, 13.4f, 9.4f, 1.6f, 0.7f, spec.accent)
            fpx(canvas, ox, oy, p, 12.6f, 10.2f, 1.8f, 0.7f, spec.accent)
            // Eye
            fpx(canvas, ox, oy, p, 11.8f, 6.8f, 1.2f, 1.2f, spec.eye)
            fpx(canvas, ox, oy, p, 12.2f, 7.1f, 0.6f, 0.6f, "#0f172a")
        }
        FishShape.SERPENT -> {
            // S-curve serpentine eel/oarfish/wyrm
            fpx(canvas, ox, oy, p, 1.2f, 9.2f, 2.8f, 2.4f, spec.fin)
            fpx(canvas, ox, oy, p, 3.0f, 8.2f, 3.4f, 3.0f, spec.primary)
            fpx(canvas, ox, oy, p, 5.4f, 5.6f, 3.6f, 3.4f, spec.primary)
            fpx(canvas, ox, oy, p, 8.2f, 6.6f, 3.6f, 3.4f, spec.primary)
            fpx(canvas, ox, oy, p, 11.0f, 5.4f, 3.4f, 3.6f, spec.primary)
            // Belly & dorsal crest
            fpx(canvas, ox, oy, p, 5.8f, 7.8f, 2.8f, 1.2f, spec.belly)
            fpx(canvas, ox, oy, p, 8.6f, 8.8f, 2.8f, 1.2f, spec.belly)
            fpx(canvas, ox, oy, p, 5.2f, 3.8f, 3.2f, 1.8f, spec.fin)
            fpx(canvas, ox, oy, p, 10.8f, 3.2f, 2.4f, 2.2f, spec.fin)
            fpx(canvas, ox, oy, p, 7.0f, 6.4f, 1.2f, 1.2f, spec.accent)
            fpx(canvas, ox, oy, p, 9.8f, 7.4f, 1.2f, 1.2f, spec.accent)
            // Eye
            fpx(canvas, ox, oy, p, 12.4f, 6.2f, 1.2f, 1.2f, spec.eye)
            fpx(canvas, ox, oy, p, 12.8f, 6.5f, 0.6f, 0.6f, "#0f172a")
        }
        FishShape.RAY -> {
            // Winged manta / abyss-ray
            fpx(canvas, ox, oy, p, 1.0f, 7.4f, 4.0f, 1.2f, spec.fin)
            fpx(canvas, ox, oy, p, 4.4f, 3.0f, 6.4f, 10.0f, spec.primary)
            fpx(canvas, ox, oy, p, 6.2f, 1.8f, 3.2f, 12.4f, spec.primary)
            fpx(canvas, ox, oy, p, 10.4f, 5.4f, 3.6f, 5.2f, spec.primary)
            // Bioluminescent wing veins
            fpx(canvas, ox, oy, p, 6.8f, 3.2f, 1.4f, 2.6f, spec.accent)
            fpx(canvas, ox, oy, p, 6.8f, 10.2f, 1.4f, 2.6f, spec.accent)
            fpx(canvas, ox, oy, p, 8.8f, 6.4f, 2.2f, 3.2f, spec.belly)
            // Eyes
            fpx(canvas, ox, oy, p, 11.4f, 5.8f, 1.2f, 1.1f, spec.eye)
            fpx(canvas, ox, oy, p, 11.4f, 9.1f, 1.2f, 1.1f, spec.eye)
        }
        FishShape.SAILFIN -> {
            // Dramatic tall sail fin + sleek/bill body
            fpx(canvas, ox, oy, p, 1.0f, 5.6f, 2.2f, 5.2f, spec.fin)
            fpx(canvas, ox, oy, p, 3.2f, 6.2f, 8.4f, 4.2f, spec.primary)
            fpx(canvas, ox, oy, p, 4.4f, 8.8f, 6.6f, 1.6f, spec.belly)
            fpx(canvas, ox, oy, p, 11.4f, 7.2f, 3.6f, 1.8f, spec.accent) // bill/barbels
            // Tall fan sail
            fpx(canvas, ox, oy, p, 4.6f, 2.2f, 6.2f, 4.2f, spec.fin)
            fpx(canvas, ox, oy, p, 5.6f, 3.0f, 1.0f, 3.0f, spec.accent)
            fpx(canvas, ox, oy, p, 8.0f, 2.8f, 1.0f, 3.2f, spec.accent)
            fpx(canvas, ox, oy, p, 10.8f, 6.8f, 1.2f, 1.2f, spec.eye)
            fpx(canvas, ox, oy, p, 11.2f, 7.1f, 0.6f, 0.6f, "#0f172a")
        }
        FishShape.LANTERN -> {
            fpx(canvas, ox, oy, p, 1.4f, 6.2f, 2.2f, 4.0f, spec.fin)
            fpx(canvas, ox, oy, p, 3.4f, 5.4f, 7.8f, 5.8f, spec.primary)
            fpx(canvas, ox, oy, p, 4.8f, 9.0f, 5.6f, 2.0f, spec.belly)
            // Glowing angler stalk & bulb
            fpx(canvas, ox, oy, p, 9.2f, 3.2f, 3.8f, 0.9f, spec.fin)
            fpx(canvas, ox, oy, p, 12.4f, 3.6f, 1.0f, 2.0f, spec.fin)
            fpx(canvas, ox, oy, p, 11.8f, 5.4f, 2.2f, 2.2f, spec.accent)
            fpx(canvas, ox, oy, p, 12.3f, 5.9f, 1.2f, 1.2f, "#ffffff")
            // Fangs & eye
            fpx(canvas, ox, oy, p, 10.4f, 9.4f, 0.7f, 1.2f, "#f8fafc")
            fpx(canvas, ox, oy, p, 9.2f, 6.4f, 1.3f, 1.3f, spec.eye)
        }
        FishShape.KRAKEN -> {
            // Mantle head + thrashing tentacles
            fpx(canvas, ox, oy, p, 4.4f, 2.2f, 7.2f, 6.2f, spec.primary)
            fpx(canvas, ox, oy, p, 5.8f, 3.0f, 4.4f, 2.2f, spec.belly)
            fpx(canvas, ox, oy, p, 5.6f, 5.6f, 1.4f, 1.4f, spec.eye)
            fpx(canvas, ox, oy, p, 9.0f, 5.6f, 1.4f, 1.4f, spec.eye)
            // Tentacles
            fpx(canvas, ox, oy, p, 2.4f, 8.2f, 2.0f, 5.0f, spec.fin)
            fpx(canvas, ox, oy, p, 5.2f, 8.2f, 2.0f, 5.8f, spec.primary)
            fpx(canvas, ox, oy, p, 8.6f, 8.2f, 2.0f, 5.8f, spec.primary)
            fpx(canvas, ox, oy, p, 11.4f, 8.2f, 2.0f, 5.0f, spec.fin)
            fpx(canvas, ox, oy, p, 6.0f, 10.2f, 0.9f, 0.9f, spec.accent)
            fpx(canvas, ox, oy, p, 9.4f, 11.2f, 0.9f, 0.9f, spec.accent)
        }
        FishShape.LEVIATHAN -> {
            // Majestic cosmic sea-dragon fish with twin star ribbons
            fpx(canvas, ox, oy, p, 1.0f, 4.0f, 2.8f, 8.0f, spec.fin)
            fpx(canvas, ox, oy, p, 3.4f, 4.8f, 9.0f, 6.4f, spec.primary)
            fpx(canvas, ox, oy, p, 4.6f, 8.4f, 7.2f, 2.6f, spec.belly)
            fpx(canvas, ox, oy, p, 11.8f, 5.6f, 3.0f, 4.6f, spec.primary)
            // Crown & celestial fins
            fpx(canvas, ox, oy, p, 5.0f, 2.0f, 6.0f, 2.8f, spec.fin)
            fpx(canvas, ox, oy, p, 11.4f, 3.4f, 2.4f, 2.2f, spec.fin)
            // Starlight flecks
            fpx(canvas, ox, oy, p, 5.4f, 6.2f, 1.4f, 1.4f, spec.accent)
            fpx(canvas, ox, oy, p, 8.0f, 5.8f, 1.6f, 1.6f, "#ffffff")
            fpx(canvas, ox, oy, p, 10.0f, 7.4f, 1.2f, 1.2f, spec.accent)
            fpx(canvas, ox, oy, p, 12.2f, 6.6f, 1.4f, 1.4f, spec.eye)
        }
    }
}

/** Draw non-equipment fishing sprites (fish, lures, trash, chests, relics, scrolls, cursed). */
fun drawFishingTemplateSprite(canvas: Canvas, templateId: String, ox: Float, oy: Float, p: Float): Boolean {
    FISH_ART_SPECS[templateId]?.let { spec ->
        drawFishPixelBody(canvas, ox, oy, p, spec)
        return true
    }

    when (templateId) {
        // --- 10 LURES & BAITS ---
        "bait_grub" -> {
            fpx(canvas, ox, oy, p, 3.5f, 9.0f, 4.2f, 3.2f, "#e2c499")
            fpx(canvas, ox, oy, p, 6.5f, 7.0f, 4.2f, 3.2f, "#f5d7a8")
            fpx(canvas, ox, oy, p, 9.4f, 8.6f, 3.0f, 3.0f, "#dc2626")
            fpx(canvas, ox, oy, p, 4.4f, 6.2f, 2.6f, 2.6f, "#991b1b")
        }
        "lure_cricket_paste" -> {
            fpx(canvas, ox, oy, p, 4.0f, 5.5f, 8.0f, 7.5f, "#3f6212")
            fpx(canvas, ox, oy, p, 4.8f, 4.0f, 6.4f, 2.0f, "#a16207")
            fpx(canvas, ox, oy, p, 5.2f, 7.2f, 5.6f, 4.2f, "#84cc16")
            fpx(canvas, ox, oy, p, 6.5f, 8.2f, 3.0f, 1.8f, "#d9f99d")
        }
        "lure_copper" -> {
            fpx(canvas, ox, oy, p, 5.4f, 3.2f, 5.2f, 7.2f, "#d97706")
            fpx(canvas, ox, oy, p, 6.4f, 4.2f, 2.2f, 4.8f, "#fde68a")
            fpx(canvas, ox, oy, p, 7.4f, 10.2f, 1.2f, 3.2f, "#94a3b8")
            fpx(canvas, ox, oy, p, 5.6f, 12.2f, 2.4f, 1.2f, "#cbd5e1")
            fpx(canvas, ox, oy, p, 8.0f, 12.2f, 2.4f, 1.2f, "#cbd5e1")
        }
        "lure_sardine_plug" -> {
            fpx(canvas, ox, oy, p, 2.6f, 6.2f, 9.8f, 4.0f, "#38bdf8")
            fpx(canvas, ox, oy, p, 3.4f, 8.2f, 8.2f, 2.0f, "#f8fafc")
            fpx(canvas, ox, oy, p, 11.4f, 6.8f, 2.2f, 2.6f, "#ef4444")
            fpx(canvas, ox, oy, p, 6.0f, 10.2f, 1.2f, 2.4f, "#94a3b8")
            fpx(canvas, ox, oy, p, 9.6f, 10.2f, 1.2f, 2.4f, "#94a3b8")
        }
        "lure_magnet_hook" -> {
            fpx(canvas, ox, oy, p, 3.6f, 4.0f, 2.4f, 7.6f, "#dc2626")
            fpx(canvas, ox, oy, p, 10.0f, 4.0f, 2.4f, 7.6f, "#2563eb")
            fpx(canvas, ox, oy, p, 3.6f, 9.8f, 8.8f, 2.4f, "#64748b")
            fpx(canvas, ox, oy, p, 3.6f, 3.2f, 2.4f, 1.8f, "#e2e8f0")
            fpx(canvas, ox, oy, p, 10.0f, 3.2f, 2.4f, 1.8f, "#e2e8f0")
        }
        "lure_cinder_spoon" -> {
            fpx(canvas, ox, oy, p, 5.2f, 3.0f, 5.6f, 7.4f, "#ea580c")
            fpx(canvas, ox, oy, p, 6.4f, 4.2f, 3.2f, 4.8f, "#facc15")
            fpx(canvas, ox, oy, p, 7.2f, 10.2f, 1.6f, 3.2f, "#475569")
            fpx(canvas, ox, oy, p, 5.4f, 12.2f, 5.2f, 1.2f, "#94a3b8")
        }
        "lure_fey" -> {
            fpx(canvas, ox, oy, p, 3.2f, 4.2f, 4.2f, 3.2f, "#c084fc")
            fpx(canvas, ox, oy, p, 8.6f, 4.2f, 4.2f, 3.2f, "#38bdf8")
            fpx(canvas, ox, oy, p, 6.6f, 5.0f, 2.8f, 6.4f, "#a855f7")
            fpx(canvas, ox, oy, p, 7.2f, 6.2f, 1.6f, 2.4f, "#fef08a")
            fpx(canvas, ox, oy, p, 7.4f, 11.2f, 1.2f, 2.2f, "#cbd5e1")
        }
        "lure_mithril" -> {
            fpx(canvas, ox, oy, p, 4.6f, 3.4f, 6.8f, 6.8f, "#38bdf8")
            fpx(canvas, ox, oy, p, 5.8f, 4.4f, 3.6f, 4.6f, "#e0f2fe")
            fpx(canvas, ox, oy, p, 6.2f, 10.0f, 3.6f, 3.0f, "#0284c7")
            fpx(canvas, ox, oy, p, 10.6f, 8.8f, 2.2f, 3.2f, "#94a3b8")
        }
        "lure_siren_chum" -> {
            fpx(canvas, ox, oy, p, 3.6f, 5.6f, 8.8f, 7.2f, "#581c87")
            fpx(canvas, ox, oy, p, 4.8f, 4.0f, 6.4f, 2.4f, "#a855f7")
            fpx(canvas, ox, oy, p, 5.2f, 7.2f, 5.6f, 3.8f, "#22d3ee")
            fpx(canvas, ox, oy, p, 6.8f, 8.2f, 2.4f, 1.8f, "#f0abfc")
        }
        "lure_astral_star" -> {
            fpx(canvas, ox, oy, p, 7.0f, 2.0f, 2.0f, 12.0f, "#fbbf24")
            fpx(canvas, ox, oy, p, 2.0f, 7.0f, 12.0f, 2.0f, "#fbbf24")
            fpx(canvas, ox, oy, p, 4.6f, 4.6f, 6.8f, 6.8f, "#a855f7")
            fpx(canvas, ox, oy, p, 6.2f, 6.2f, 3.6f, 3.6f, "#e0f2fe")
        }

        // --- 8 SALVAGEABLE TRASH ITEMS ---
        "trash_soggy_boot" -> {
            fpx(canvas, ox, oy, p, 4.6f, 3.0f, 4.6f, 8.4f, "#78350f")
            fpx(canvas, ox, oy, p, 4.6f, 9.6f, 8.2f, 3.4f, "#78350f")
            fpx(canvas, ox, oy, p, 4.4f, 12.2f, 8.6f, 1.4f, "#1e293b")
            fpx(canvas, ox, oy, p, 6.2f, 4.6f, 2.2f, 1.4f, "#22c55e") // moss patch
        }
        "trash_rusty_tin" -> {
            fpx(canvas, ox, oy, p, 4.2f, 4.2f, 7.6f, 8.6f, "#9a3412")
            fpx(canvas, ox, oy, p, 4.6f, 3.4f, 6.8f, 1.6f, "#64748b")
            fpx(canvas, ox, oy, p, 5.6f, 6.6f, 4.8f, 3.0f, "#cbd5e1")
            fpx(canvas, ox, oy, p, 4.6f, 9.4f, 2.2f, 1.8f, "#c2410c")
        }
        "trash_driftwood" -> {
            fpx(canvas, ox, oy, p, 2.0f, 7.2f, 12.0f, 3.2f, "#854d0e")
            fpx(canvas, ox, oy, p, 4.0f, 5.4f, 3.2f, 2.0f, "#a16207")
            fpx(canvas, ox, oy, p, 8.8f, 9.8f, 2.8f, 1.8f, "#713f12")
            fpx(canvas, ox, oy, p, 5.2f, 8.0f, 5.0f, 1.0f, "#4d7c0f")
        }
        "trash_tangled_net" -> {
            fpx(canvas, ox, oy, p, 3.0f, 4.0f, 10.0f, 8.4f, "#92400e")
            fpx(canvas, ox, oy, p, 4.2f, 5.2f, 2.2f, 2.2f, "#1e293b")
            fpx(canvas, ox, oy, p, 8.4f, 5.2f, 2.2f, 2.2f, "#1e293b")
            fpx(canvas, ox, oy, p, 6.2f, 8.4f, 2.6f, 2.2f, "#1e293b")
            fpx(canvas, ox, oy, p, 9.8f, 8.8f, 2.2f, 2.2f, "#15803d")
        }
        "trash_bent_hook" -> {
            fpx(canvas, ox, oy, p, 7.4f, 2.6f, 1.6f, 7.6f, "#64748b")
            fpx(canvas, ox, oy, p, 4.6f, 9.8f, 4.4f, 1.8f, "#64748b")
            fpx(canvas, ox, oy, p, 4.0f, 7.2f, 1.8f, 3.2f, "#9a3412")
            fpx(canvas, ox, oy, p, 6.8f, 2.2f, 2.8f, 1.4f, "#94a3b8")
        }
        "trash_cracked_lantern" -> {
            fpx(canvas, ox, oy, p, 5.2f, 2.4f, 5.6f, 2.0f, "#475569")
            fpx(canvas, ox, oy, p, 4.4f, 4.4f, 7.2f, 6.8f, "#94a3b8")
            fpx(canvas, ox, oy, p, 5.6f, 5.4f, 4.8f, 4.8f, "#fde68a", alpha = 0.65f)
            fpx(canvas, ox, oy, p, 6.4f, 5.4f, 1.0f, 4.8f, "#0f172a")
            fpx(canvas, ox, oy, p, 4.2f, 11.2f, 7.6f, 2.2f, "#334155")
        }
        "trash_kelp_bundle" -> {
            fpx(canvas, ox, oy, p, 3.2f, 3.8f, 3.0f, 9.4f, "#15803d")
            fpx(canvas, ox, oy, p, 6.4f, 2.8f, 3.2f, 10.4f, "#166534")
            fpx(canvas, ox, oy, p, 9.8f, 4.4f, 3.0f, 8.6f, "#22c55e")
            fpx(canvas, ox, oy, p, 4.0f, 7.4f, 8.0f, 1.6f, "#854d0e")
        }
        "trash_split_oar" -> {
            fpx(canvas, ox, oy, p, 2.4f, 11.0f, 3.6f, 2.4f, "#a16207")
            fpx(canvas, ox, oy, p, 4.8f, 8.6f, 3.2f, 2.8f, "#854d0e")
            fpx(canvas, ox, oy, p, 7.2f, 6.2f, 2.4f, 2.8f, "#a16207")
            fpx(canvas, ox, oy, p, 9.2f, 3.2f, 3.8f, 3.8f, "#713f12")
        }

        // --- 4 TIERED SUNKEN CHESTS ---
        "sunken_crate", "sunken_lockbox", "sunken_sea_chest", "sunken_abyssal_coffer" -> {
            val bodyCol = when (templateId) {
                "sunken_abyssal_coffer" -> "#312e81"
                "sunken_sea_chest" -> "#9a3412"
                "sunken_lockbox" -> "#475569"
                else -> "#854d0e"
            }
            val trimCol = when (templateId) {
                "sunken_abyssal_coffer" -> "#38bdf8"
                "sunken_sea_chest" -> "#fbbf24"
                "sunken_lockbox" -> "#cbd5e1"
                else -> "#a16207"
            }
            fpx(canvas, ox, oy, p, 2.4f, 4.6f, 11.2f, 8.4f, bodyCol)
            fpx(canvas, ox, oy, p, 2.4f, 4.6f, 11.2f, 1.4f, trimCol)
            fpx(canvas, ox, oy, p, 2.4f, 8.0f, 11.2f, 1.2f, trimCol)
            fpx(canvas, ox, oy, p, 2.4f, 11.8f, 11.2f, 1.2f, trimCol)
            fpx(canvas, ox, oy, p, 6.8f, 7.4f, 2.4f, 2.8f, "#fde047")
        }

        // --- 4 ANCIENT COINS & RELICS ---
        "relic_valenford_doubloon" -> {
            fpx(canvas, ox, oy, p, 4.2f, 4.2f, 7.6f, 7.6f, "#eab308")
            fpx(canvas, ox, oy, p, 5.4f, 5.4f, 5.2f, 5.2f, "#fef08a")
            fpx(canvas, ox, oy, p, 6.8f, 6.2f, 2.4f, 3.6f, "#ca8a04")
        }
        "relic_pearl_chalice" -> {
            fpx(canvas, ox, oy, p, 4.0f, 3.0f, 8.0f, 4.8f, "#eab308")
            fpx(canvas, ox, oy, p, 6.8f, 7.8f, 2.4f, 3.4f, "#ca8a04")
            fpx(canvas, ox, oy, p, 4.6f, 11.0f, 6.8f, 2.0f, "#eab308")
            fpx(canvas, ox, oy, p, 6.8f, 4.2f, 2.4f, 2.4f, "#f8fafc")
        }
        "relic_sunken_astrolabe" -> {
            fpx(canvas, ox, oy, p, 3.4f, 3.4f, 9.2f, 9.2f, "#d97706")
            fpx(canvas, ox, oy, p, 5.0f, 5.0f, 6.0f, 6.0f, "#0f172a")
            fpx(canvas, ox, oy, p, 4.2f, 7.4f, 7.6f, 1.2f, "#fbbf24")
            fpx(canvas, ox, oy, p, 7.4f, 4.2f, 1.2f, 7.6f, "#fbbf24")
            fpx(canvas, ox, oy, p, 6.8f, 6.8f, 2.4f, 2.4f, "#38bdf8")
        }
        "relic_coral_idol" -> {
            fpx(canvas, ox, oy, p, 5.2f, 2.6f, 5.6f, 4.4f, "#fb7185")
            fpx(canvas, ox, oy, p, 4.2f, 6.8f, 7.6f, 6.2f, "#e11d48")
            fpx(canvas, ox, oy, p, 6.0f, 4.2f, 1.2f, 1.2f, "#fde047")
            fpx(canvas, ox, oy, p, 8.8f, 4.2f, 1.2f, 1.2f, "#fde047")
            fpx(canvas, ox, oy, p, 5.4f, 8.6f, 5.2f, 2.4f, "#fbbf24")
        }

        // --- BOTTLED MAP & 4 SUNKEN LORE SCROLLS ---
        "bottled_treasure_map", "treasure_map" -> {
            fpx(canvas, ox, oy, p, 5.0f, 4.8f, 6.0f, 8.4f, "#38bdf8", alpha = 0.72f)
            fpx(canvas, ox, oy, p, 6.4f, 2.4f, 3.2f, 2.6f, "#7dd3fc")
            fpx(canvas, ox, oy, p, 6.6f, 1.8f, 2.8f, 1.2f, "#dc2626")
            fpx(canvas, ox, oy, p, 6.0f, 6.0f, 4.0f, 6.0f, "#fde68a")
            fpx(canvas, ox, oy, p, 7.2f, 7.6f, 1.6f, 1.6f, "#ef4444")
        }
        "scroll_storm_log", "scroll_drowned_mint", "scroll_astral_koi", "scroll_abyssal_warning" -> {
            val seal = when (templateId) {
                "scroll_astral_koi" -> "#38bdf8"
                "scroll_abyssal_warning" -> "#a855f7"
                "scroll_drowned_mint" -> "#fbbf24"
                else -> "#ef4444"
            }
            fpx(canvas, ox, oy, p, 3.4f, 3.0f, 9.2f, 2.2f, "#b45309")
            fpx(canvas, ox, oy, p, 4.2f, 5.0f, 7.6f, 6.2f, "#fef3c7")
            fpx(canvas, ox, oy, p, 3.4f, 11.0f, 9.2f, 2.2f, "#b45309")
            fpx(canvas, ox, oy, p, 6.6f, 7.0f, 2.8f, 2.4f, seal)
        }

        // --- 4 CURSED / HAUNTED SUNKEN CATCHES ---
        "cursed_barnacle_idol" -> {
            fpx(canvas, ox, oy, p, 4.8f, 2.8f, 6.4f, 10.4f, "#334155")
            fpx(canvas, ox, oy, p, 5.8f, 4.6f, 1.4f, 1.4f, "#c084fc")
            fpx(canvas, ox, oy, p, 8.8f, 4.6f, 1.4f, 1.4f, "#c084fc")
            fpx(canvas, ox, oy, p, 4.2f, 8.8f, 2.2f, 2.2f, "#22c55e")
            fpx(canvas, ox, oy, p, 9.6f, 7.4f, 2.2f, 2.2f, "#22c55e")
        }
        "cursed_wailing_amphora" -> {
            fpx(canvas, ox, oy, p, 5.6f, 2.8f, 4.8f, 2.4f, "#4c1d95")
            fpx(canvas, ox, oy, p, 3.8f, 5.2f, 8.4f, 7.8f, "#581c87")
            fpx(canvas, ox, oy, p, 5.8f, 7.2f, 4.4f, 3.4f, "#38bdf8")
            fpx(canvas, ox, oy, p, 6.8f, 1.4f, 2.4f, 1.6f, "#c084fc")
        }
        "cursed_mariners_bell" -> {
            fpx(canvas, ox, oy, p, 6.4f, 2.4f, 3.2f, 2.0f, "#fbbf24")
            fpx(canvas, ox, oy, p, 4.2f, 4.4f, 7.6f, 6.2f, "#0f766e")
            fpx(canvas, ox, oy, p, 3.0f, 10.2f, 10.0f, 2.2f, "#14b8a6")
            fpx(canvas, ox, oy, p, 7.0f, 12.2f, 2.0f, 1.8f, "#c084fc")
        }
        "cursed_abyssal_orb" -> {
            fpx(canvas, ox, oy, p, 3.6f, 3.6f, 8.8f, 8.8f, "#1e1b4b")
            fpx(canvas, ox, oy, p, 4.8f, 4.8f, 6.4f, 6.4f, "#7e22ce")
            fpx(canvas, ox, oy, p, 6.2f, 6.2f, 3.6f, 3.6f, "#38bdf8")
            fpx(canvas, ox, oy, p, 7.4f, 6.4f, 1.2f, 3.2f, "#0f172a")
        }
        else -> return false
    }
    return true
}

fun hasCustomFishingSprite(templateId: String?): Boolean {
    if (templateId == null) return false
    return FISH_ART_SPECS.containsKey(templateId) || templateId in setOf(
        "bait_grub", "lure_cricket_paste", "lure_copper", "lure_sardine_plug", "lure_magnet_hook",
        "lure_cinder_spoon", "lure_fey", "lure_mithril", "lure_siren_chum", "lure_astral_star",
        "trash_soggy_boot", "trash_rusty_tin", "trash_driftwood", "trash_tangled_net",
        "trash_bent_hook", "trash_cracked_lantern", "trash_kelp_bundle", "trash_split_oar",
        "sunken_crate", "sunken_lockbox", "sunken_sea_chest", "sunken_abyssal_coffer",
        "relic_valenford_doubloon", "relic_pearl_chalice", "relic_sunken_astrolabe", "relic_coral_idol",
        "bottled_treasure_map", "treasure_map",
        "scroll_storm_log", "scroll_drowned_mint", "scroll_astral_koi", "scroll_abyssal_warning",
        "cursed_barnacle_idol", "cursed_wailing_amphora", "cursed_mariners_bell", "cursed_abyssal_orb",
    )
}

/**
 * Renders any equipment sprite OR custom fishing/lure/trash/sunken/cursed pixel sprite
 * in a consistent 16x16 pixel-art grid.
 */
@Composable
fun FishingItemSpriteCanvas(
    visuals: ItemVisuals?,
    templateId: String?,
    modifier: Modifier = Modifier,
) {
    if (visuals != null) {
        ItemSpriteCanvas(visuals = visuals, modifier = modifier)
        return
    }
    ComposeCanvas(modifier = modifier) {
        if (templateId == null) return@ComposeCanvas
        val p = min(size.width, size.height) / 16f
        val ox = (size.width - p * 16f) * 0.5f
        val oy = (size.height - p * 16f) * 0.5f
        drawIntoCanvas { c ->
            drawFishingTemplateSprite(c.nativeCanvas, templateId, ox, oy, p)
        }
    }
}

/**
 * High-Clarity Framed Pixel-Art Fish Illustration for the Angler's Compendium.
 * Mirrors BestiaryPixelIllustrationCanvas with aquatic depth backdrop, crisp dark-ink outline,
 * bioluminescent sparkles, and tier-colored frame.
 */
@Composable
fun CompendiumFishIllustrationCanvas(
    species: FishSpeciesMeta,
    modifier: Modifier = Modifier,
) {
    val spec = FISH_ART_SPECS[species.templateId] ?: FISH_ART_SPECS.getValue("fish_minnow")
    val borderColor = when (species.tier) {
        5 -> androidx.compose.ui.graphics.Color(0xFFFBBF24)
        4 -> androidx.compose.ui.graphics.Color(0xFFC084FC)
        3 -> androidx.compose.ui.graphics.Color(0xFF38BDF8)
        2 -> androidx.compose.ui.graphics.Color(0xFF34D399)
        else -> androidx.compose.ui.graphics.Color(0xFF93C5FD)
    }
    val outlinePaint = remember {
        Paint().apply {
            colorFilter = PorterDuffColorFilter(Color.rgb(10, 14, 24), PorterDuff.Mode.SRC_IN)
        }
    }

    ComposeCanvas(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(8.dp))
            .border(1.5.dp, borderColor.copy(alpha = 0.78f), RoundedCornerShape(8.dp)),
    ) {
        val w = size.width
        val h = size.height
        val p = min(w, h) / 18f
        val ox = (w - p * 16f) * 0.5f
        val oy = (h - p * 16f) * 0.5f

        drawIntoCanvas { c ->
            val nc = c.nativeCanvas
            // Water depth pixel vignette backdrop
            val bgTop = when (species.tier) {
                5 -> "#1e1b4b"
                4 -> "#172554"
                3 -> "#0c4a6e"
                2 -> "#0f3d4c"
                else -> "#0f2d3f"
            }
            val bgMid = when (species.tier) {
                5 -> "#0f172a"
                4 -> "#0f172a"
                else -> "#0a2230"
            }
            fPaint.color = parseFishHex(bgTop)
            fPaint.alpha = 255
            nc.drawRect(0f, 0f, w, h * 0.58f, fPaint)
            fPaint.color = parseFishHex(bgMid)
            nc.drawRect(0f, h * 0.58f, w, h, fPaint)

            // Subtle pixel water ripples & bubbles
            fpx(nc, 0f, 0f, p, 1.5f, 2.2f, 4.5f, 0.7f, "#7dd3fc", alpha = 0.22f)
            fpx(nc, 0f, 0f, p, 10.5f, 3.6f, 5.0f, 0.7f, "#7dd3fc", alpha = 0.18f)
            fpx(nc, 0f, 0f, p, 2.2f, 14.5f, 6.0f, 0.7f, "#38bdf8", alpha = 0.16f)
            fpx(nc, 0f, 0f, p, 14.2f, 12.6f, 1.1f, 1.1f, "#e0f2fe", alpha = 0.45f)
            fpx(nc, 0f, 0f, p, 15.2f, 10.8f, 0.8f, 0.8f, "#e0f2fe", alpha = 0.35f)

            // Optional bioluminescent halo for mystic/apex species
            spec.glow?.let { glowHex ->
                fpx(nc, ox, oy, p, 3.0f, 4.0f, 10.0f, 8.0f, glowHex, alpha = 0.16f)
            }

            // Crisp 1px dark-ink outline around the fish silhouette (matches BestiaryPixelIllustration)
            val outlineOffset = maxOf(1.2f, p * 0.42f)
            val dirs = arrayOf(
                -outlineOffset to 0f,
                outlineOffset to 0f,
                0f to -outlineOffset,
                0f to outlineOffset,
            )
            for ((dx, dy) in dirs) {
                val save = nc.saveLayer(0f, 0f, w, h, outlinePaint)
                drawFishPixelBody(nc, ox + dx, oy + dy, p, spec)
                nc.restoreToCount(save)
            }

            // Full-clarity fish pixel illustration
            drawFishPixelBody(nc, ox, oy, p, spec)
        }
    }
}
