package com.example.ui.canvas

import android.graphics.Canvas
import android.graphics.Color
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import com.example.game.data.MATERIALS
import com.example.game.model.ActionKind
import com.example.game.model.CharacterAppearance
import com.example.game.model.CharacterGender
import com.example.game.model.EquipSlot
import com.example.game.model.FacialHairStyle
import com.example.game.model.GameItem
import com.example.game.model.HairStyle
import com.example.game.model.ItemArchetype
import com.example.game.model.ItemVisuals
import com.example.game.model.MaterialId
import com.example.game.model.VisualStyle
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

fun drawPixelItem(
    canvas: Canvas,
    visuals: ItemVisuals,
    cx: Float,
    cy: Float,
    pixelSize: Float = 3f,
) {
    val mat = MATERIALS.getValue(visuals.material)
    val trimCol = getTrimColorHex(visuals.trim) ?: mat.highlightColor
    val p = pixelSize
    val ox = cx - 8f * p
    val oy = cy - 8f * p

    when (val arch = visuals.archetype) {
        ItemArchetype.DAGGER,
        ItemArchetype.SHORTSWORD,
        ItemArchetype.BROADSWORD,
        ItemArchetype.GREATSWORD -> {
            val isGreat = arch == ItemArchetype.GREATSWORD
            val isBroad = arch == ItemArchetype.BROADSWORD
            val isDagger = arch == ItemArchetype.DAGGER
            val bladeLen = if (isGreat) 10 else if (isDagger) 5 else 8
            val bladeW = if (isGreat || isBroad) 2f else 1.5f

            px(canvas, ox, oy, p, 3f, 12f, 2f, 2f, trimCol)
            px(canvas, ox, oy, p, 4f, 10f, 2f, 2f, visuals.dyeColor)
            px(canvas, ox, oy, p, 3f, 8f, 5f, 1.5f, trimCol)

            for (i in 0 until bladeLen) {
                val bx = 6f + i * 0.8f
                val by = 8f - i * 0.8f
                px(canvas, ox, oy, p, bx, by, bladeW, 1.4f, mat.primaryColor)
                px(canvas, ox, oy, p, bx, by, 0.8f, 1.0f, mat.highlightColor)
                if (visuals.style == VisualStyle.SERRATED && i % 2 == 1) {
                    px(canvas, ox, oy, p, bx + bladeW, by + 0.3f, 0.8f, 0.8f, mat.shadowColor)
                }
                if (visuals.style == VisualStyle.CRESCENT && i >= bladeLen - 2) {
                    px(canvas, ox, oy, p, bx + 1f, by - 0.8f, 1.2f, 1.2f, mat.highlightColor)
                }
                if (visuals.style == VisualStyle.RUNED && i % 2 == 0) {
                    px(canvas, ox, oy, p, bx + 0.5f, by + 0.3f, 0.7f, 0.7f, "#7dd3fc")
                }
            }
        }

        ItemArchetype.BATTLEAXE -> {
            for (i in 0 until 11) {
                px(canvas, ox, oy, p, 4f + i * 0.6f, 13f - i * 0.8f, 1.4f, 1.4f, "#6b4226")
            }
            px(canvas, ox, oy, p, 8f, 3f, 4f, 5f, mat.primaryColor)
            px(canvas, ox, oy, p, 11f, 2f, 2f, 6f, mat.highlightColor)
            if (visuals.style == VisualStyle.CRESCENT) {
                px(canvas, ox, oy, p, 12f, 1f, 2f, 8f, mat.highlightColor)
            }
            px(canvas, ox, oy, p, 9f, 4f, 2f, 2f, trimCol)
            if (visuals.style == VisualStyle.RUNED) {
                px(canvas, ox, oy, p, 10f, 5f, 1f, 2f, "#7dd3fc")
            }
        }

        ItemArchetype.SPEAR -> {
            // Long diagonal ash shaft with leather grip wrap and leaf-shaped steel head
            for (i in 0 until 12) {
                val col = if (i in 3..5) visuals.dyeColor else "#7c4f2b"
                px(canvas, ox, oy, p, 2.2f + i * 0.78f, 13.4f - i * 0.78f, 1.25f, 1.25f, col)
            }
            // Socket collar & tassel
            px(canvas, ox, oy, p, 9.8f, 4.6f, 2.0f, 1.8f, trimCol)
            px(canvas, ox, oy, p, 8.8f, 6.2f, 1.4f, 1.8f, visuals.dyeColor)
            // Leaf-bladed spearhead
            px(canvas, ox, oy, p, 10.6f, 2.6f, 3.0f, 3.0f, mat.primaryColor)
            px(canvas, ox, oy, p, 12.0f, 1.4f, 2.4f, 2.4f, mat.highlightColor)
            px(canvas, ox, oy, p, 13.4f, 0.8f, 1.5f, 1.5f, "#ffffff")
            if (visuals.style == VisualStyle.RUNED) {
                px(canvas, ox, oy, p, 11.4f, 3.2f, 1.2f, 1.2f, "#7dd3fc")
            }
        }

        ItemArchetype.WARHAMMER -> {
            // Thick reinforced haft with heavy flanged maul head & back-spike
            for (i in 0 until 10) {
                val col = if (i < 3) visuals.dyeColor else "#6b4226"
                px(canvas, ox, oy, p, 3.0f + i * 0.68f, 13.4f - i * 0.82f, 1.55f, 1.55f, col)
            }
            px(canvas, ox, oy, p, 2.2f, 13.2f, 1.8f, 1.6f, trimCol)
            // Massive hammer head
            px(canvas, ox, oy, p, 6.6f, 2.2f, 6.4f, 4.4f, mat.primaryColor)
            px(canvas, ox, oy, p, 6.6f, 2.2f, 6.4f, 1.5f, mat.highlightColor)
            px(canvas, ox, oy, p, 8.8f, 3.2f, 2.2f, 2.4f, trimCol)
            // Crushing face ribs & top spike
            px(canvas, ox, oy, p, 12.2f, 1.8f, 1.6f, 5.2f, mat.highlightColor)
            px(canvas, ox, oy, p, 9.2f, 0.9f, 1.4f, 1.6f, mat.highlightColor)
            if (visuals.style == VisualStyle.RUNED) {
                px(canvas, ox, oy, p, 9.3f, 3.8f, 1.2f, 1.2f, "#7dd3fc")
            }
        }

        ItemArchetype.WARSTAFF -> {
            for (i in 0 until 12) {
                px(canvas, ox, oy, p, 3f + i * 0.7f, 13f - i * 0.8f, 1.4f, 1.4f, mat.primaryColor)
            }
            px(canvas, ox, oy, p, 9.6f, 1.8f, 4.6f, 4.6f, trimCol)
            px(
                canvas,
                ox,
                oy,
                p,
                10.8f,
                3.0f,
                2.2f,
                2.2f,
                if (visuals.style == VisualStyle.RUNED) "#60a5fa" else visuals.dyeColor,
            )
            px(canvas, ox, oy, p, 11.4f, 3.4f, 1.0f, 1.0f, "#ffffff")
        }

        ItemArchetype.WAND -> {
            // Sleek tapered wand shaft with glowing star-tip & grip wrap
            px(canvas, ox, oy, p, 2.4f, 12.2f, 2.2f, 2.0f, trimCol)
            for (i in 0 until 10) {
                val w = if (i < 3) 1.5f else if (i < 7) 1.2f else 0.95f
                val col = if (i < 3) visuals.dyeColor else mat.primaryColor
                px(canvas, ox, oy, p, 3.6f + i * 0.82f, 11.8f - i * 0.85f, w, w, col)
            }
            val tipCol = if (visuals.style == VisualStyle.RUNED) "#38bdf8" else visuals.dyeColor
            px(canvas, ox, oy, p, 11.4f, 2.2f, 2.8f, 2.8f, tipCol)
            px(canvas, ox, oy, p, 12.1f, 2.9f, 1.4f, 1.4f, "#ffffff")
            px(canvas, ox, oy, p, 10.6f, 1.6f, 1.0f, 1.0f, trimCol)
            px(canvas, ox, oy, p, 13.8f, 4.6f, 1.0f, 1.0f, trimCol)
        }

        ItemArchetype.ARCANE_ORB -> {
            // Floating glowing crystal orb cradled in metallic filigree rings
            val glowCol = if (visuals.material == MaterialId.OBSIDIAN) "#c084fc" else visuals.dyeColor
            px(canvas, ox, oy, p, 3.4f, 3.4f, 9.2f, 9.2f, glowCol, alpha = 0.25f)
            px(canvas, ox, oy, p, 4.2f, 3.2f, 7.6f, 7.6f, glowCol)
            px(canvas, ox, oy, p, 3.4f, 4.2f, 9.2f, 5.6f, glowCol)
            px(canvas, ox, oy, p, 5.2f, 4.2f, 4.6f, 4.6f, mat.highlightColor)
            px(canvas, ox, oy, p, 5.8f, 4.6f, 2.2f, 2.2f, "#ffffff")
            // Filigree cradle pedestal underneath
            px(canvas, ox, oy, p, 4.2f, 10.6f, 7.6f, 1.6f, trimCol)
            px(canvas, ox, oy, p, 5.6f, 12.2f, 4.8f, 1.8f, mat.primaryColor)
            px(canvas, ox, oy, p, 3.6f, 8.8f, 1.2f, 2.2f, trimCol)
            px(canvas, ox, oy, p, 11.2f, 8.8f, 1.2f, 2.2f, trimCol)
        }

        ItemArchetype.SCEPTER -> {
            // Ornate ceremonial scepter with crescent crown & glowing jewel core
            px(canvas, ox, oy, p, 3.0f, 12.4f, 2.2f, 2.0f, trimCol)
            for (i in 0 until 9) {
                px(canvas, ox, oy, p, 4.2f + i * 0.72f, 11.6f - i * 0.80f, 1.6f, 1.6f, mat.primaryColor)
            }
            // Crowned scepter head
            px(canvas, ox, oy, p, 8.8f, 2.2f, 5.2f, 4.8f, trimCol)
            px(canvas, ox, oy, p, 9.8f, 1.2f, 3.2f, 1.4f, mat.highlightColor)
            px(canvas, ox, oy, p, 10.0f, 3.2f, 2.8f, 2.8f, visuals.dyeColor)
            px(canvas, ox, oy, p, 10.8f, 3.8f, 1.2f, 1.2f, "#ffffff")
        }

        ItemArchetype.JERKIN,
        ItemArchetype.HAUBERK,
        ItemArchetype.PLATE,
        ItemArchetype.TUNIC -> {
            px(canvas, ox, oy, p, 4f, 3f, 8f, 10f, mat.primaryColor)
            px(canvas, ox, oy, p, 2f, 4f, 2f, 5f, mat.shadowColor)
            px(canvas, ox, oy, p, 12f, 4f, 2f, 5f, mat.shadowColor)
            if (arch == ItemArchetype.PLATE) {
                px(canvas, ox, oy, p, 1f, 3f, 4f, 3f, mat.highlightColor)
                px(canvas, ox, oy, p, 11f, 3f, 4f, 3f, mat.highlightColor)
            }
            px(canvas, ox, oy, p, 6f, 4f, 4f, 8f, visuals.dyeColor)
            px(canvas, ox, oy, p, 4f, 9f, 8f, 1.5f, trimCol)
            if (visuals.style == VisualStyle.RUNED) {
                px(canvas, ox, oy, p, 7.5f, 5.5f, 1f, 2.5f, "#7dd3fc")
            }
        }

        ItemArchetype.HOOD -> {
            px(canvas, ox, oy, p, 4f, 2.5f, 8f, 9.5f, visuals.dyeColor)
            px(canvas, ox, oy, p, 3f, 5f, 10f, 8f, mat.primaryColor)
            px(canvas, ox, oy, p, 5.5f, 5f, 5f, 5.5f, "#14171f")
            px(canvas, ox, oy, p, 4f, 2.5f, 8f, 1.4f, trimCol)
            if (visuals.style == VisualStyle.RUNED) {
                px(canvas, ox, oy, p, 7.5f, 3f, 1f, 1.5f, "#7dd3fc")
            }
        }

        ItemArchetype.IRONHELM,
        ItemArchetype.GREATHELM,
        ItemArchetype.CROWNEDHELM,
        ItemArchetype.CAP -> {
            px(canvas, ox, oy, p, 4f, 4f, 8f, 8f, mat.primaryColor)
            px(canvas, ox, oy, p, 5f, 3f, 6f, 2f, mat.highlightColor)
            px(canvas, ox, oy, p, 5f, 8f, 6f, 1.5f, "#111317")
            px(canvas, ox, oy, p, 4f, 6f, 8f, 1f, trimCol)
            if (arch == ItemArchetype.CROWNEDHELM) {
                px(canvas, ox, oy, p, 4f, 1f, 1.5f, 2.5f, "#e5b94c")
                px(canvas, ox, oy, p, 7.2f, 0.5f, 1.6f, 3f, "#e5b94c")
                px(canvas, ox, oy, p, 10.5f, 1f, 1.5f, 2.5f, "#e5b94c")
            }
            if (visuals.style == VisualStyle.CRESCENT) {
                px(canvas, ox, oy, p, 2.5f, 3f, 1.5f, 3f, mat.highlightColor)
                px(canvas, ox, oy, p, 12f, 3f, 1.5f, 3f, mat.highlightColor)
            }
        }

        ItemArchetype.TROUSERS,
        ItemArchetype.LEATHER_GREAVES,
        ItemArchetype.CHAIN_LEGGINGS,
        ItemArchetype.PLATE_GREAVES -> {
            px(canvas, ox, oy, p, 3.5f, 2f, 9f, 2f, trimCol)
            px(canvas, ox, oy, p, 3.5f, 4f, 3.8f, 9.5f, mat.primaryColor)
            px(canvas, ox, oy, p, 8.7f, 4f, 3.8f, 9.5f, mat.primaryColor)
            px(canvas, ox, oy, p, 4.2f, 4.5f, 1.6f, 8.5f, mat.highlightColor)
            px(canvas, ox, oy, p, 9.4f, 4.5f, 1.6f, 8.5f, mat.highlightColor)
            if (arch == ItemArchetype.PLATE_GREAVES || arch == ItemArchetype.CHAIN_LEGGINGS) {
                px(canvas, ox, oy, p, 3.2f, 7.2f, 4.4f, 2.2f, mat.highlightColor)
                px(canvas, ox, oy, p, 8.4f, 7.2f, 4.4f, 2.2f, mat.highlightColor)
            }
            px(canvas, ox, oy, p, 3f, 12f, 4.4f, 2.5f, visuals.dyeColor)
            px(canvas, ox, oy, p, 8.6f, 12f, 4.4f, 2.5f, visuals.dyeColor)
            if (visuals.style == VisualStyle.RUNED) {
                px(canvas, ox, oy, p, 5f, 5.5f, 1f, 1.5f, "#7dd3fc")
                px(canvas, ox, oy, p, 10.2f, 5.5f, 1f, 1.5f, "#7dd3fc")
            }
        }

        ItemArchetype.BRACERS,
        ItemArchetype.CHAIN_GLOVES,
        ItemArchetype.PLATE_GAUNTLETS -> {
            px(canvas, ox, oy, p, 2.5f, 4f, 4.2f, 8.5f, mat.primaryColor)
            px(canvas, ox, oy, p, 9.3f, 4f, 4.2f, 8.5f, mat.primaryColor)
            px(canvas, ox, oy, p, 3.1f, 4.5f, 1.5f, 7f, mat.highlightColor)
            px(canvas, ox, oy, p, 9.9f, 4.5f, 1.5f, 7f, mat.highlightColor)
            px(canvas, ox, oy, p, 2.5f, 9.5f, 4.2f, 2.2f, trimCol)
            px(canvas, ox, oy, p, 9.3f, 9.5f, 4.2f, 2.2f, trimCol)
            if (arch == ItemArchetype.PLATE_GAUNTLETS) {
                px(canvas, ox, oy, p, 2f, 3.5f, 5f, 2f, mat.highlightColor)
                px(canvas, ox, oy, p, 9f, 3.5f, 5f, 2f, mat.highlightColor)
            } else {
                px(canvas, ox, oy, p, 3.2f, 6.2f, 2.8f, 2.2f, visuals.dyeColor)
                px(canvas, ox, oy, p, 10f, 6.2f, 2.8f, 2.2f, visuals.dyeColor)
            }
            if (visuals.style == VisualStyle.RUNED) {
                px(canvas, ox, oy, p, 4.1f, 6.5f, 1f, 1.8f, "#7dd3fc")
                px(canvas, ox, oy, p, 10.9f, 6.5f, 1f, 1.8f, "#7dd3fc")
            }
        }

        ItemArchetype.BUCKLER,
        ItemArchetype.KITESHIELD,
        ItemArchetype.TOWERSHIELD -> {
            val w = when (arch) {
                ItemArchetype.BUCKLER -> 7f
                ItemArchetype.KITESHIELD -> 8f
                else -> 9f
            }
            val h = when (arch) {
                ItemArchetype.BUCKLER -> 7f
                ItemArchetype.KITESHIELD -> 10f
                else -> 12f
            }
            val sx = 8f - w * 0.5f
            val sy = 8f - h * 0.5f
            px(canvas, ox, oy, p, sx, sy, w, h, trimCol)
            px(canvas, ox, oy, p, sx + 1f, sy + 1f, w - 2f, h - 2f, mat.primaryColor)
            px(canvas, ox, oy, p, sx + 2f, sy + 2f, w - 4f, h - 4f, visuals.dyeColor)
            px(canvas, ox, oy, p, 7.2f, sy + 2f, 1.6f, h - 4f, mat.highlightColor)
        }

        ItemArchetype.GRIMOIRE -> {
            px(canvas, ox, oy, p, 3.5f, 2.5f, 9f, 11f, mat.shadowColor)
            px(canvas, ox, oy, p, 4.2f, 3.2f, 7.8f, 9.6f, visuals.dyeColor)
            px(canvas, ox, oy, p, 3.5f, 2.5f, 1.6f, 11f, trimCol)
            px(canvas, ox, oy, p, 6.8f, 5.5f, 3f, 4.5f, trimCol)
            px(
                canvas,
                ox,
                oy,
                p,
                7.6f,
                6.5f,
                1.4f,
                2.5f,
                if (visuals.style == VisualStyle.RUNED) "#7dd3fc" else mat.highlightColor,
            )
        }

        ItemArchetype.PARRYBLADE -> {
            px(canvas, ox, oy, p, 4f, 11f, 2f, 2f, trimCol)
            px(canvas, ox, oy, p, 4.8f, 9.5f, 1.6f, 1.8f, visuals.dyeColor)
            px(canvas, ox, oy, p, 2.8f, 7.5f, 5.6f, 1.5f, trimCol)
            for (i in 0 until 6) {
                px(canvas, ox, oy, p, 6f + i * 0.85f, 7.5f - i * 0.85f, 1.3f, 1.3f, mat.primaryColor)
                px(canvas, ox, oy, p, 6f + i * 0.85f, 7.5f - i * 0.85f, 0.6f, 0.9f, mat.highlightColor)
            }
        }

        ItemArchetype.BOW -> {
            px(canvas, ox, oy, p, 4.2f, 2.2f, 2.4f, 1.5f, mat.primaryColor)
            px(canvas, ox, oy, p, 3.0f, 3.5f, 1.8f, 3.2f, mat.primaryColor)
            px(canvas, ox, oy, p, 2.6f, 6.5f, 1.8f, 3.0f, visuals.dyeColor)
            px(canvas, ox, oy, p, 3.0f, 9.5f, 1.8f, 3.2f, mat.primaryColor)
            px(canvas, ox, oy, p, 4.2f, 12.5f, 2.4f, 1.5f, mat.primaryColor)
            px(canvas, ox, oy, p, 6.2f, 2.4f, 1.0f, 1.1f, trimCol)
            px(canvas, ox, oy, p, 6.2f, 12.5f, 1.0f, 1.1f, trimCol)
            px(canvas, ox, oy, p, 6.6f, 3.5f, 0.55f, 9.0f, "#e2e8f0")
            px(canvas, ox, oy, p, 4.5f, 7.6f, 8.2f, 0.9f, "#cbd5e1")
            px(canvas, ox, oy, p, 12.2f, 7.1f, 1.8f, 1.9f, mat.highlightColor)
            px(canvas, ox, oy, p, 4.2f, 7.0f, 1.3f, 2.1f, "#f87171")
        }

        ItemArchetype.CROSSBOW -> {
            // Heavy timber stock + steel prod bow limbs + taut string + quarrel bolt
            px(canvas, ox, oy, p, 2.0f, 7.6f, 3.2f, 2.6f, visuals.dyeColor)
            px(canvas, ox, oy, p, 4.4f, 7.2f, 7.8f, 1.8f, "#7c4f2b")
            px(canvas, ox, oy, p, 6.4f, 8.9f, 1.4f, 1.2f, trimCol)
            // Transverse steel prod limbs
            px(canvas, ox, oy, p, 9.4f, 2.2f, 1.9f, 11.6f, mat.primaryColor)
            px(canvas, ox, oy, p, 10.6f, 2.0f, 1.1f, 12.0f, mat.highlightColor)
            px(canvas, ox, oy, p, 8.8f, 2.0f, 1.6f, 1.4f, trimCol)
            px(canvas, ox, oy, p, 8.8f, 12.6f, 1.6f, 1.4f, trimCol)
            // Drawn bowstring V
            px(canvas, ox, oy, p, 7.6f, 3.2f, 1.4f, 1.0f, "#e2e8f0")
            px(canvas, ox, oy, p, 6.8f, 4.4f, 1.2f, 7.2f, "#e2e8f0")
            px(canvas, ox, oy, p, 7.6f, 11.8f, 1.4f, 1.0f, "#e2e8f0")
            // Loaded steel quarrel bolt
            px(canvas, ox, oy, p, 7.2f, 7.5f, 6.4f, 1.1f, "#cbd5e1")
            px(canvas, ox, oy, p, 12.6f, 6.9f, 2.2f, 2.3f, mat.highlightColor)
        }

        ItemArchetype.FISHING_ROD -> {
            val isArcaneRod = visuals.style == VisualStyle.RUNED || visuals.material == MaterialId.MITHRIL || visuals.material == MaterialId.OBSIDIAN
            px(canvas, ox, oy, p, 2.2f, 11.8f, 2.6f, 2.2f, visuals.dyeColor)
            px(canvas, ox, oy, p, 4.3f, 10.2f, 2.0f, 2.0f, trimCol)
            px(canvas, ox, oy, p, 4.8f, 10.7f, 1.0f, 1.0f, mat.highlightColor)
            for (i in 0 until 10) {
                val w = if (i < 4) 1.3f else if (i < 8) 1.0f else 0.75f
                px(canvas, ox, oy, p, 3.8f + i * 0.85f, 11.2f - i * 0.92f, w, w, mat.primaryColor)
                if (i == 3 || i == 6) {
                    px(canvas, ox, oy, p, 4.1f + i * 0.85f, 10.9f - i * 0.92f, 0.7f, 0.7f, trimCol)
                }
            }
            px(canvas, ox, oy, p, 12.2f, 3.2f, 0.55f, 5.2f, if (isArcaneRod) "#7dd3fc" else "#e2e8f0")
            if (isArcaneRod) {
                px(canvas, ox, oy, p, 11.4f, 2.0f, 1.8f, 1.6f, if (visuals.material == MaterialId.OBSIDIAN) "#c084fc" else "#38bdf8")
            }
            px(canvas, ox, oy, p, 11.5f, 8.2f, 1.9f, 1.2f, if (visuals.material == MaterialId.OBSIDIAN) "#a855f7" else "#ef4444")
            px(canvas, ox, oy, p, 11.5f, 9.4f, 1.9f, 1.0f, "#f8fafc")
        }

        ItemArchetype.CLOAK -> {
            px(canvas, ox, oy, p, 4f, 3f, 8f, 11f, visuals.dyeColor)
            px(canvas, ox, oy, p, 3f, 6f, 10f, 8f, visuals.dyeColor)
            px(canvas, ox, oy, p, 4f, 3f, 8f, 2f, trimCol)
            px(canvas, ox, oy, p, 3f, 12f, 10f, 1.5f, trimCol)
        }

        ItemArchetype.SIGNET_RING,
        ItemArchetype.GEM_RING -> {
            px(canvas, ox, oy, p, 4.5f, 5.5f, 7f, 7f, mat.primaryColor)
            px(canvas, ox, oy, p, 5.8f, 6.8f, 4.4f, 4.4f, "#111317")
            px(canvas, ox, oy, p, 5.2f, 4.2f, 5.6f, 2.4f, trimCol)
            if (arch == ItemArchetype.GEM_RING) {
                px(canvas, ox, oy, p, 6.6f, 3.2f, 2.8f, 2.8f, if (visuals.style == VisualStyle.RUNED) "#7dd3fc" else visuals.dyeColor)
            } else {
                px(canvas, ox, oy, p, 6.8f, 4.4f, 2.4f, 1.8f, visuals.dyeColor)
            }
        }

        ItemArchetype.CUFF_BRACELET,
        ItemArchetype.RUNED_BANGLE -> {
            px(canvas, ox, oy, p, 3.5f, 5.5f, 9f, 5.5f, mat.primaryColor)
            px(canvas, ox, oy, p, 4.8f, 6.8f, 6.4f, 3.2f, "#111317")
            px(canvas, ox, oy, p, 3.5f, 5.2f, 9f, 1.6f, trimCol)
            px(canvas, ox, oy, p, 6.8f, 4.8f, 2.4f, 2.2f, if (visuals.style == VisualStyle.RUNED) "#7dd3fc" else visuals.dyeColor)
        }

        ItemArchetype.PENDANT,
        ItemArchetype.AMULET -> {
            px(canvas, ox, oy, p, 4f, 2.5f, 1.3f, 4.5f, trimCol)
            px(canvas, ox, oy, p, 10.7f, 2.5f, 1.3f, 4.5f, trimCol)
            px(canvas, ox, oy, p, 5.2f, 6.2f, 5.6f, 1.3f, trimCol)
            px(canvas, ox, oy, p, 5.6f, 7.5f, 4.8f, 5.2f, mat.primaryColor)
            px(canvas, ox, oy, p, 6.6f, 8.5f, 2.8f, 3.2f, if (arch == ItemArchetype.AMULET) "#7dd3fc" else visuals.dyeColor)
            px(canvas, ox, oy, p, 6.2f, 7.5f, 3.6f, 1f, mat.highlightColor)
        }

        ItemArchetype.ANGLER_HAT -> {
            when (visuals.style) {
                VisualStyle.RUNED -> { // Abyssal Lantern Crown
                    px(canvas, ox, oy, p, 3.2f, 8.0f, 9.6f, 2.2f, mat.primaryColor)
                    px(canvas, ox, oy, p, 3.5f, 5.0f, 1.8f, 3.2f, mat.highlightColor)
                    px(canvas, ox, oy, p, 7.1f, 3.8f, 1.8f, 4.4f, mat.highlightColor)
                    px(canvas, ox, oy, p, 10.7f, 5.0f, 1.8f, 3.2f, mat.highlightColor)
                    px(canvas, ox, oy, p, 6.6f, 8.3f, 2.8f, 2.6f, "#38bdf8")
                    px(canvas, ox, oy, p, 7.2f, 8.8f, 1.6f, 1.6f, "#e0f2fe")
                }
                VisualStyle.CRESCENT -> { // Tidecaller Bicorne
                    px(canvas, ox, oy, p, 1.8f, 8.2f, 12.4f, 2.6f, visuals.dyeColor)
                    px(canvas, ox, oy, p, 3.6f, 5.2f, 8.8f, 3.4f, visuals.dyeColor)
                    px(canvas, ox, oy, p, 5.5f, 4.2f, 5.0f, 1.4f, visuals.dyeColor)
                    px(canvas, ox, oy, p, 2.2f, 8.0f, 11.6f, 0.9f, trimCol)
                    px(canvas, ox, oy, p, 7.2f, 5.8f, 1.6f, 1.8f, "#fbbf24")
                }
                VisualStyle.SERRATED -> { // Waxed Oilskin Sou'wester
                    px(canvas, ox, oy, p, 2.0f, 9.2f, 12.0f, 2.4f, visuals.dyeColor)
                    px(canvas, ox, oy, p, 4.2f, 5.2f, 7.6f, 4.2f, visuals.dyeColor)
                    px(canvas, ox, oy, p, 4.2f, 8.2f, 7.6f, 1.1f, trimCol)
                    px(canvas, ox, oy, p, 10.4f, 9.8f, 2.6f, 2.6f, "#ca8a04")
                }
                else -> { // Woven Straw Angler Hat
                    px(canvas, ox, oy, p, 1.6f, 9.4f, 12.8f, 2.0f, visuals.dyeColor)
                    px(canvas, ox, oy, p, 4.4f, 5.6f, 7.2f, 4.0f, visuals.dyeColor)
                    px(canvas, ox, oy, p, 4.4f, 8.3f, 7.2f, 1.2f, trimCol)
                    px(canvas, ox, oy, p, 5.4f, 6.2f, 5.2f, 0.8f, "#fef08a")
                }
            }
        }

        ItemArchetype.WADER_BOOTS -> {
            px(canvas, ox, oy, p, 3.2f, 3.2f, 3.8f, 9.8f, visuals.dyeColor)
            px(canvas, ox, oy, p, 9.0f, 3.2f, 3.8f, 9.8f, visuals.dyeColor)
            px(canvas, ox, oy, p, 3.0f, 3.2f, 4.2f, 1.8f, trimCol)
            px(canvas, ox, oy, p, 8.8f, 3.2f, 4.2f, 1.8f, trimCol)
            px(canvas, ox, oy, p, 2.6f, 11.4f, 4.8f, 2.2f, mat.shadowColor)
            px(canvas, ox, oy, p, 8.6f, 11.4f, 4.8f, 2.2f, mat.shadowColor)
            if (visuals.style == VisualStyle.RUNED) {
                px(canvas, ox, oy, p, 4.4f, 6.6f, 1.4f, 2.0f, "#7dd3fc")
                px(canvas, ox, oy, p, 10.2f, 6.6f, 1.4f, 2.0f, "#7dd3fc")
            }
        }

        ItemArchetype.TACKLE_CHARM -> {
            px(canvas, ox, oy, p, 4.2f, 2.4f, 1.2f, 4.2f, trimCol)
            px(canvas, ox, oy, p, 10.6f, 2.4f, 1.2f, 4.2f, trimCol)
            px(canvas, ox, oy, p, 5.2f, 5.8f, 5.6f, 1.2f, trimCol)
            px(canvas, ox, oy, p, 5.5f, 7.0f, 5.0f, 2.8f, visuals.dyeColor)
            px(canvas, ox, oy, p, 5.5f, 9.8f, 5.0f, 2.6f, if (visuals.style == VisualStyle.RUNED) "#38bdf8" else "#f8fafc")
            px(canvas, ox, oy, p, 7.0f, 8.6f, 2.0f, 1.8f, trimCol)
        }
    }
}

data class CharacterDrawOptions(
    val time: Float = 0f,
    val walkPhase: Float = 0f,
    val moveBlend: Float = 0f,
    val attackProgress: Float = 0f,
    val actionKind: ActionKind = ActionKind.MELEE,
    val dodgeProgress: Float = 0f,
    val blocking: Boolean = false,
    val facingLeft: Boolean = false,
    val hitFlash: Boolean = false,
)

private const val RAD_TO_DEG = (180.0 / PI).toFloat()

fun drawPixelCharacter(
    canvas: Canvas,
    cx: Float,
    cy: Float,
    pixelSize: Float,
    appearance: CharacterAppearance,
    equipment: Map<EquipSlot, GameItem>,
    opts: CharacterDrawOptions = CharacterDrawOptions(),
) {
    val p = pixelSize
    val t = opts.time
    val walk = opts.walkPhase
    val moveBlend = opts.moveBlend.coerceIn(0f, 1f)
    val atkP = opts.attackProgress.coerceIn(0f, 1f)
    val actionKind = opts.actionKind
    val dodgeP = opts.dodgeProgress.coerceIn(0f, 1f)
    val dir = if (opts.facingLeft) -1f else 1f

    val idleWeight = (1f - moveBlend) * (if (atkP > 0f) 0.25f else 1f) * (if (dodgeP > 0f) 0f else 1f)
    val breath = sin(t * 2.6f) * idleWeight
    val chestBreathY = breath * 0.22f
    val headBreathY = sin(t * 2.6f - 0.55f) * 0.24f * idleWeight
    val cloakSway = sin(t * 2.0f) * 0.34f * idleWeight
    val isBlinking = t > 0f && (t % 4.6f) > 4.47f && atkP == 0f && dodgeP == 0f

    val stride = sin(walk) * moveBlend
    val liftA = maxOf(0f, cos(walk)) * moveBlend
    val liftB = maxOf(0f, -cos(walk)) * moveBlend
    val walkBobY = -abs(sin(walk)) * 0.65f * moveBlend
    val walkLeanX = dir * 0.35f * moveBlend

    val dashArc = if (dodgeP > 0f) sin(dodgeP * PI.toFloat()) else 0f
    val dodgeX = dir * 1.45f * dashArc
    val dodgeY = 1.35f * dashArc

    val blockDrop = if (opts.blocking && atkP == 0f) 0.65f else 0f
    val blockWidening = if (opts.blocking && atkP == 0f) 0.55f else 0f

    var lungeX = 0f
    var lungeY = 0f
    var mainArmLiftX = 0f
    var mainArmLiftY = 0f
    var offArmLiftX = 0f
    var offArmLiftY = 0f
    var swingAngle = dir * (-0.25f + breath * 0.05f + stride * 0.16f)
    var slashAlpha = 0f
    var slashSweep = 0f
    var castGlow = 0f

    if (atkP > 0f) {
        when (actionKind) {
            ActionKind.POWER -> {
                if (atkP < 0.34f) {
                    val u = atkP / 0.34f
                    lungeX = -dir * 1.0f * u
                    lungeY = 0.5f * u
                    mainArmLiftX = -dir * 0.7f * u
                    mainArmLiftY = -2.4f * u
                    offArmLiftX = dir * 0.4f * u
                    swingAngle = dir * (-0.35f - 1.55f * u)
                } else if (atkP < 0.68f) {
                    val u = (atkP - 0.34f) / 0.34f
                    val ease = 1f - (1f - u).pow(3)
                    lungeX = dir * (-1.0f + 3.1f * ease)
                    lungeY = 0.5f + 0.55f * sin(u * PI.toFloat())
                    mainArmLiftX = dir * (-0.7f + 2.9f * ease)
                    mainArmLiftY = -2.4f + 3.1f * ease
                    offArmLiftX = -dir * 0.6f * ease
                    swingAngle = dir * (-1.9f + 3.7f * ease)
                    slashAlpha = sin(u * PI.toFloat())
                    slashSweep = ease
                } else {
                    val u = (atkP - 0.68f) / 0.32f
                    val ease = 1f - u
                    lungeX = dir * 2.1f * ease
                    lungeY = 0.35f * ease
                    mainArmLiftX = dir * 2.2f * ease
                    mainArmLiftY = 0.7f * ease
                    swingAngle = dir * (-0.25f + 2.05f * ease)
                    slashAlpha = 0.35f * ease
                    slashSweep = 1f
                }
            }

            ActionKind.CAST -> {
                if (atkP < 0.38f) {
                    val u = atkP / 0.38f
                    lungeX = -dir * 0.45f * u
                    lungeY = -0.2f * u
                    mainArmLiftX = dir * 0.4f * u
                    mainArmLiftY = -1.6f * u
                    offArmLiftX = dir * 0.7f * u
                    offArmLiftY = -1.3f * u
                    swingAngle = dir * (0.15f * u - 0.25f * (1f - u))
                    castGlow = u * 0.75f
                } else {
                    val u = (atkP - 0.38f) / 0.62f
                    val snap = sin(minOf(1f, u * 2.2f) * (PI.toFloat() * 0.5f)) * (1f - u * 0.65f)
                    lungeX = dir * 1.15f * snap
                    lungeY = 0.25f * snap
                    mainArmLiftX = dir * 1.85f * snap
                    mainArmLiftY = -0.85f * snap
                    offArmLiftX = dir * 1.45f * snap
                    offArmLiftY = -0.95f * snap
                    swingAngle = dir * (0.95f * snap - 0.25f * (1f - snap))
                    castGlow = maxOf(0f, 1f - u * 1.3f)
                }
            }

            ActionKind.GATHER -> {
                if (atkP < 0.35f) {
                    val u = atkP / 0.35f
                    lungeX = -dir * 0.4f * u
                    mainArmLiftY = -2.1f * u
                    swingAngle = dir * (-0.35f - 1.45f * u)
                } else if (atkP < 0.68f) {
                    val u = (atkP - 0.35f) / 0.33f
                    val ease = 1f - (1f - u).pow(2)
                    lungeX = dir * 0.9f * ease
                    lungeY = 0.75f * ease
                    mainArmLiftX = dir * 1.1f * ease
                    mainArmLiftY = -2.1f + 2.8f * ease
                    swingAngle = dir * (-1.8f + 2.9f * ease)
                } else {
                    val u = (atkP - 0.68f) / 0.32f
                    val ease = 1f - u
                    lungeX = dir * 0.9f * ease
                    lungeY = 0.75f * ease
                    mainArmLiftX = dir * 1.1f * ease
                    mainArmLiftY = 0.7f * ease
                    swingAngle = dir * (-0.25f + 1.35f * ease)
                }
            }

            ActionKind.MELEE -> {
                if (atkP < 0.24f) {
                    val u = atkP / 0.24f
                    lungeX = -dir * 0.65f * u
                    lungeY = 0.15f * u
                    mainArmLiftX = -dir * 0.75f * u
                    mainArmLiftY = -1.55f * u
                    swingAngle = dir * (-0.3f - 1.15f * u)
                } else if (atkP < 0.60f) {
                    val u = (atkP - 0.24f) / 0.36f
                    val ease = 1f - (1f - u).pow(3)
                    lungeX = dir * (-0.65f + 2.2f * ease)
                    lungeY = 0.15f + 0.45f * sin(u * PI.toFloat())
                    mainArmLiftX = dir * (-0.75f + 2.4f * ease)
                    mainArmLiftY = -1.55f + 2.15f * ease
                    offArmLiftX = -dir * 0.55f * ease
                    swingAngle = dir * (-1.45f + 2.95f * ease)
                    slashAlpha = sin(u * PI.toFloat())
                    slashSweep = ease
                } else {
                    val u = (atkP - 0.60f) / 0.40f
                    val ease = 1f - u
                    lungeX = dir * 1.55f * ease
                    lungeY = 0.2f * ease
                    mainArmLiftX = dir * 1.65f * ease
                    mainArmLiftY = 0.6f * ease
                    swingAngle = dir * (-0.25f + 1.75f * ease)
                    slashAlpha = 0.28f * ease
                    slashSweep = 1f
                }
            }
        }
    }

    // Ground shadow
    val shadowScale = 1f - abs(sin(walk)) * 0.08f * moveBlend + dashArc * 0.14f
    val shadowAlpha = minOf(0.92f, (0.38f - dashArc * 0.08f) * PixelRenderState.shadowFactor)
    drawEllipseFill(
        canvas,
        cx + (walkLeanX + lungeX * 0.6f + dodgeX * 0.6f) * p,
        cy + 2f * p,
        6f * shadowScale * p,
        2.5f * p,
        Color.argb((shadowAlpha * 255f).roundToInt().coerceIn(0, 255), 0, 0, 0),
    )

    if (dashArc > 0.18f) {
        val ghostX = cx - dir * 5.2f * dashArc * p
        val ghostY = cy - 16f * p
        val paint = PixelPaints.fill
        paint.color = argbWithAlpha(parseHexColor("#93c5fd"), 0.22f * dashArc)
        canvas.drawRect(
            (ghostX - 3f * p).roundToInt().toFloat(),
            ghostY.roundToInt().toFloat(),
            (ghostX + 3f * p).roundToInt().toFloat(),
            (ghostY + 13f * p).roundToInt().toFloat(),
            paint,
        )
    }

    val baseOx = cx - 7f * p
    val baseOy = cy - 18f * p
    val bodyX = baseOx + (walkLeanX + lungeX + dodgeX) * p
    val bodyY = baseOy + (walkBobY + lungeY + dodgeY + blockDrop) * p
    val torsoY = bodyY + chestBreathY * p
    val headY = bodyY + (headBreathY + walkBobY * 0.12f) * p
    val cloakTrail = -dir * (1.05f * moveBlend + 2.2f * dashArc) + cloakSway - lungeX * 0.4f

    val cloak = equipment[EquipSlot.CLOAK]?.visuals
    val chest = equipment[EquipSlot.CHEST]?.visuals
    val legs = equipment[EquipSlot.LEGS]?.visuals
    val arms = equipment[EquipSlot.ARMS]?.visuals
    val helm = equipment[EquipSlot.HEAD]?.visuals
    val offhand = equipment[EquipSlot.OFFHAND]?.visuals
    val weapon = equipment[EquipSlot.WEAPON]?.visuals
    val ring = equipment[EquipSlot.RING]?.visuals
    val bracelet = equipment[EquipSlot.BRACELET]?.visuals
    val necklace = equipment[EquipSlot.NECKLACE]?.visuals

    // 1. Cloak
    if (cloak != null) {
        val trimCol = getTrimColorHex(cloak.trim) ?: "#c89b3c"
        px(canvas, bodyX, torsoY, p, 3f + cloakTrail * 0.25f, 6f, 8f, 5f, cloak.dyeColor)
        px(
            canvas,
            bodyX,
            torsoY,
            p,
            2f + cloakTrail * 0.75f,
            9.5f,
            10f + abs(cloakTrail) * 0.45f,
            6.5f - dashArc * 0.5f,
            cloak.dyeColor,
        )
        px(
            canvas,
            bodyX,
            torsoY,
            p,
            3f + cloakTrail * 0.9f,
            15f - dashArc * 0.5f,
            8f + abs(cloakTrail) * 0.35f,
            1f,
            trimCol,
        )
    }

    // 2. Legs & Boots
    val legSpread = blockWidening + abs(lungeX) * 0.45f + dashArc * 0.95f
    val leg1X = stride * 1.3f * dir - legSpread * 0.55f
    val leg1Y = -liftA * 1.05f
    val leg2X = -stride * 1.3f * dir + legSpread * 0.55f
    val leg2Y = -liftB * 1.05f
    val legsMat = legs?.let { MATERIALS[it.material] }
    val legColA = legsMat?.primaryColor ?: "#2b2f3a"
    val legColB = legsMat?.shadowColor ?: "#242730"
    val bootColA = legs?.dyeColor ?: "#4a3222"
    val bootColB = legsMat?.shadowColor ?: "#3b2619"

    px(canvas, bodyX, bodyY, p, 4.5f + leg1X, 13f + leg1Y * 0.75f, 2f, 4.5f, legColA)
    px(canvas, bodyX, bodyY, p, 7.5f + leg2X, 13f + leg2Y * 0.75f, 2f, 4.5f, legColB)
    if (legs != null && legs.archetype == ItemArchetype.WADER_BOOTS) {
        val wTrim = getTrimColorHex(legs.trim) ?: legsMat!!.highlightColor
        px(canvas, bodyX, bodyY, p, 4.2f + leg1X, 13.6f + leg1Y * 0.78f, 2.5f, 3.4f, legs.dyeColor)
        px(canvas, bodyX, bodyY, p, 7.3f + leg2X, 13.6f + leg2Y * 0.78f, 2.5f, 3.4f, legs.dyeColor)
        px(canvas, bodyX, bodyY, p, 4.0f + leg1X, 13.4f + leg1Y * 0.78f, 2.8f, 0.9f, wTrim)
        px(canvas, bodyX, bodyY, p, 7.2f + leg2X, 13.4f + leg2Y * 0.78f, 2.8f, 0.9f, wTrim)
        px(canvas, bodyX, bodyY, p, 4.0f + leg1X * 1.08f, 16.5f + leg1Y, 2.8f, 1.6f, "#1e293b")
        px(canvas, bodyX, bodyY, p, 7.2f + leg2X * 1.08f, 16.5f + leg2Y, 2.8f, 1.6f, "#1e293b")
        if (legs.style == VisualStyle.RUNED) {
            px(canvas, bodyX, bodyY, p, 5.0f + leg1X, 14.8f + leg1Y * 0.85f, 0.9f, 1.1f, "#7dd3fc")
            px(canvas, bodyX, bodyY, p, 8.1f + leg2X, 14.8f + leg2Y * 0.85f, 0.9f, 1.1f, "#7dd3fc")
        }
    } else {
        if (legs != null && (legs.archetype == ItemArchetype.PLATE_GREAVES || legs.archetype == ItemArchetype.CHAIN_LEGGINGS)) {
            val legTrim = getTrimColorHex(legs.trim) ?: legsMat!!.highlightColor
            px(canvas, bodyX, bodyY, p, 4.3f + leg1X, 14.3f + leg1Y * 0.85f, 2.3f, 1.1f, legTrim)
            px(canvas, bodyX, bodyY, p, 7.4f + leg2X, 14.3f + leg2Y * 0.85f, 2.3f, 1.1f, legTrim)
        }
        px(canvas, bodyX, bodyY, p, 4.2f + leg1X * 1.08f, 16.5f + leg1Y, 2.5f, 1.5f, bootColA)
        px(canvas, bodyX, bodyY, p, 7.3f + leg2X * 1.08f, 16.5f + leg2Y, 2.5f, 1.5f, bootColB)
    }

    // 3. Chest Armor
    val isFemale = appearance.gender == CharacterGender.FEMALE
    val chestMat = chest?.let { MATERIALS[it.material] }
    val chestColor = chestMat?.primaryColor ?: "#4f5d75"
    val chestHi = chestMat?.highlightColor ?: "#6c7c99"
    val chestTrim = chest?.let { getTrimColorHex(it.trim) }
    val dyeCol = chest?.dyeColor ?: "#3a4659"

    if (isFemale) {
        px(canvas, bodyX, torsoY, p, 4.2f, 7.0f, 5.6f, 2.8f, chestColor)
        px(canvas, bodyX, torsoY, p, 4.5f, 9.5f, 5.0f, 2.0f, chestColor)
        px(canvas, bodyX, torsoY, p, 4.1f, 11.2f, 5.8f, 2.3f, chestColor)
        px(canvas, bodyX, torsoY, p, 5.6f, 7.5f, 2.8f, 5.5f, dyeCol)
        px(canvas, bodyX, torsoY, p, 4.6f, 7.8f, 1.0f, 1.2f, chestHi)
        px(canvas, bodyX, torsoY, p, 8.4f, 7.8f, 1.0f, 1.2f, chestHi)
        px(canvas, bodyX, torsoY, p, 4.3f, 11.4f, 5.4f, 1.1f, chestTrim ?: "#3d291a")
    } else {
        px(canvas, bodyX, torsoY, p, 3.8f, 7f, 6.4f, 6.5f, chestColor)
        px(canvas, bodyX, torsoY, p, 5.5f, 7.5f, 3f, 5.5f, dyeCol)
        px(canvas, bodyX, torsoY, p, 3.8f, 11.5f, 6.4f, 1.2f, chestTrim ?: "#3d291a")
    }

    if (chest?.archetype == ItemArchetype.HAUBERK) {
        px(canvas, bodyX, torsoY, p, 4.5f, 8f, 1f, 1f, chestHi)
        px(canvas, bodyX, torsoY, p, 8.5f, 9f, 1f, 1f, chestHi)
        px(canvas, bodyX, torsoY, p, 4.5f, 10f, 1f, 1f, chestHi)
    }
    if (chest?.archetype == ItemArchetype.PLATE) {
        px(canvas, bodyX, torsoY, p, if (isFemale) 2.8f else 2.4f, 6.5f, 2.4f, 2.4f, chestHi)
        px(canvas, bodyX, torsoY, p, if (isFemale) 8.8f else 9.2f, 6.5f, 2.4f, 2.4f, chestHi)
        if (chestTrim != null) {
            px(canvas, bodyX, torsoY, p, if (isFemale) 2.8f else 2.4f, 8.2f, 2.4f, 0.8f, chestTrim)
            px(canvas, bodyX, torsoY, p, if (isFemale) 8.8f else 9.2f, 8.2f, 2.4f, 0.8f, chestTrim)
        }
    }
    if (chest?.style == VisualStyle.RUNED) {
        px(canvas, bodyX, torsoY, p, 6.5f, 8.5f, 1f, 2f, "#7dd3fc")
    }

    // 3b. Necklace / Pendant / Tackle Charm
    if (necklace != null) {
        val nMat = MATERIALS.getValue(necklace.material)
        val nTrim = getTrimColorHex(necklace.trim) ?: nMat.highlightColor
        px(canvas, bodyX, torsoY, p, 5.2f, 7.0f, 3.6f, 0.75f, nTrim)
        if (necklace.archetype == ItemArchetype.TACKLE_CHARM) {
            px(canvas, bodyX, torsoY, p, 6.1f, 7.6f, 1.8f, 1.1f, necklace.dyeColor)
            px(
                canvas, bodyX, torsoY, p, 6.1f, 8.7f, 1.8f, 0.9f,
                if (necklace.style == VisualStyle.RUNED) "#7dd3fc" else "#f8fafc",
            )
        } else {
            px(
                canvas,
                bodyX,
                torsoY,
                p,
                6.4f,
                7.6f,
                1.2f,
                1.2f,
                if (necklace.archetype == ItemArchetype.AMULET || necklace.style == VisualStyle.RUNED) "#7dd3fc" else necklace.dyeColor,
            )
        }
    }

    // Arms & Hands
    val leftWalkArmX = if (dir > 0f) -stride * 1.15f else stride * 1.05f
    val rightWalkArmX = if (dir > 0f) stride * 1.05f else -stride * 1.15f
    val leftArmX = leftWalkArmX + (if (dir > 0f) offArmLiftX else mainArmLiftX) - dashArc * dir * 0.8f
    val leftArmY = -abs(stride) * 0.25f + (if (dir > 0f) offArmLiftY else mainArmLiftY) + breath * 0.16f
    val rightArmX = rightWalkArmX + (if (dir > 0f) mainArmLiftX else offArmLiftX) - dashArc * dir * 0.8f
    val rightArmY = -abs(stride) * 0.25f + (if (dir > 0f) mainArmLiftY else offArmLiftY) + breath * 0.16f

    val armsMat = arms?.let { MATERIALS[it.material] }
    px(canvas, bodyX, torsoY, p, 2.8f + leftArmX, 7.5f + leftArmY, 1.5f, 4f, chestColor)
    px(canvas, bodyX, torsoY, p, 9.7f + rightArmX, 7.5f + rightArmY, 1.5f, 4f, chestColor)

    if (arms != null && armsMat != null) {
        val armTrim = getTrimColorHex(arms.trim) ?: armsMat.highlightColor
        px(canvas, bodyX, torsoY, p, 2.6f + leftArmX, 9.0f + leftArmY, 1.8f, 2.2f, armsMat.primaryColor)
        px(canvas, bodyX, torsoY, p, 9.6f + rightArmX, 9.0f + rightArmY, 1.8f, 2.2f, armsMat.primaryColor)
        px(canvas, bodyX, torsoY, p, 2.6f + leftArmX, 9.0f + leftArmY, 1.8f, 0.65f, armTrim)
        px(canvas, bodyX, torsoY, p, 9.6f + rightArmX, 9.0f + rightArmY, 1.8f, 0.65f, armTrim)
        val handCol = if (arms.archetype == ItemArchetype.BRACERS) appearance.skinColor else armsMat.highlightColor
        px(canvas, bodyX, torsoY, p, 2.8f + leftArmX, 11f + leftArmY, 1.5f, 1.2f, handCol)
        px(canvas, bodyX, torsoY, p, 9.7f + rightArmX, 11f + rightArmY, 1.5f, 1.2f, handCol)
    } else {
        px(canvas, bodyX, torsoY, p, 2.8f + leftArmX, 11f + leftArmY, 1.5f, 1.2f, appearance.skinColor)
        px(canvas, bodyX, torsoY, p, 9.7f + rightArmX, 11f + rightArmY, 1.5f, 1.2f, appearance.skinColor)
    }

    if (bracelet != null) {
        val bMat = MATERIALS.getValue(bracelet.material)
        val bCol = getTrimColorHex(bracelet.trim) ?: bMat.highlightColor
        val wristX = if (dir > 0f) 9.6f + rightArmX else 2.6f + leftArmX
        val wristY = 10.4f + (if (dir > 0f) rightArmY else leftArmY)
        px(canvas, bodyX, torsoY, p, wristX, wristY, 1.7f, 0.7f, bCol)
        if (bracelet.style == VisualStyle.RUNED) {
            px(canvas, bodyX, torsoY, p, wristX + 0.5f, wristY, 0.7f, 0.7f, "#7dd3fc")
        }
    }

    if (ring != null) {
        val rMat = MATERIALS.getValue(ring.material)
        val rCol = if (ring.archetype == ItemArchetype.GEM_RING || ring.style == VisualStyle.RUNED) {
            "#7dd3fc"
        } else {
            getTrimColorHex(ring.trim) ?: rMat.highlightColor
        }
        val ringX = if (dir > 0f) 10.1f + rightArmX else 3.0f + leftArmX
        val ringY = 11.4f + (if (dir > 0f) rightArmY else leftArmY)
        px(canvas, bodyX, torsoY, p, ringX, ringY, 0.75f, 0.75f, rCol)
    }

    // 4. Head, Eyes, Hair, Facial Hair & Helmet
    val hairTrail = cloakTrail * 0.35f
    val hairCol = appearance.hairColor.ifBlank { "#6b4226" }
    val hStyle = appearance.hairStyle
    val fHair = if (isFemale) FacialHairStyle.NONE else appearance.facialHair
    val eyeCol = appearance.eyeColor.ifBlank { "#18181b" }
    val isEnclosedHelm = helm?.archetype == ItemArchetype.GREATHELM

    if (!isEnclosedHelm) {
        when (hStyle) {
            HairStyle.LONG -> {
                px(canvas, bodyX, headY, p, 3.7f + hairTrail * 0.4f, 2.2f, 1.3f, 5.6f, hairCol)
                px(canvas, bodyX, headY, p, 9.0f + hairTrail * 0.4f, 2.2f, 1.3f, 5.6f, hairCol)
            }
            HairStyle.BRAID -> {
                px(canvas, bodyX, headY, p, 3.5f + hairTrail * 0.55f, 2.6f, 1.2f, 6.2f, hairCol)
                px(canvas, bodyX, headY, p, 3.5f + hairTrail * 0.65f, 8.1f, 1.2f, 0.7f, "#d49b35")
            }
            HairStyle.PONYTAIL -> {
                val tailX = if (dir > 0f) 3.2f + hairTrail * 0.55f else 9.6f + hairTrail * 0.55f
                px(canvas, bodyX, headY, p, tailX, 1.8f, 1.4f, 5.2f, hairCol)
                px(canvas, bodyX, headY, p, tailX + 0.1f, 1.8f, 1.2f, 0.7f, "#c89b3c")
            }
            HairStyle.CURLS -> {
                px(canvas, bodyX, headY, p, 3.6f, 2.0f, 1.3f, 4.4f, hairCol)
                px(canvas, bodyX, headY, p, 9.1f, 2.0f, 1.3f, 4.4f, hairCol)
            }
            else -> {}
        }
    }

    if (isFemale) {
        px(canvas, bodyX, headY, p, 4.6f, 2.0f, 4.8f, 4.3f, appearance.skinColor)
        px(canvas, bodyX, headY, p, 5.0f, 6.0f, 4.0f, 0.9f, appearance.skinColor)
    } else {
        px(canvas, bodyX, headY, p, 4.5f, 2.0f, 5.0f, 5.0f, appearance.skinColor)
    }

    val eyeOffset = if (dir > 0f) 1f else 0f
    val eyeH = if (isBlinking) 0.38f else 1.05f
    val eyeY = if (isBlinking) 4.4f else 3.95f
    px(canvas, bodyX, headY, p, 5.2f + eyeOffset, eyeY, 0.95f, eyeH, eyeCol)
    px(canvas, bodyX, headY, p, 7.2f + eyeOffset, eyeY, 0.95f, eyeH, eyeCol)
    if (isFemale && !isBlinking) {
        px(canvas, bodyX, headY, p, 5.0f + eyeOffset, 3.65f, 1.15f, 0.35f, "#18181b")
        px(canvas, bodyX, headY, p, 7.1f + eyeOffset, 3.65f, 1.15f, 0.35f, "#18181b")
    } else if (!isFemale && hStyle != HairStyle.BALD) {
        px(canvas, bodyX, headY, p, 5.0f + eyeOffset, 3.4f, 1.2f, 0.45f, hairCol)
        px(canvas, bodyX, headY, p, 7.0f + eyeOffset, 3.4f, 1.2f, 0.45f, hairCol)
    }

    if (!isFemale && fHair != FacialHairStyle.NONE && !isEnclosedHelm) {
        val faceShift = if (dir > 0f) 0.35f else -0.15f
        when (fHair) {
            FacialHairStyle.STUBBLE -> {
                px(canvas, bodyX, headY, p, 4.6f, 5.2f, 4.8f, 1.8f, hairCol, alpha = 0.42f)
            }
            FacialHairStyle.MUSTACHE -> {
                px(canvas, bodyX, headY, p, 5.1f + faceShift, 5.15f, 3.6f, 0.95f, hairCol)
                px(canvas, bodyX, headY, p, 4.8f + faceShift, 5.45f, 0.8f, 0.9f, hairCol)
                px(canvas, bodyX, headY, p, 8.2f + faceShift, 5.45f, 0.8f, 0.9f, hairCol)
            }
            FacialHairStyle.GOATEE -> {
                px(canvas, bodyX, headY, p, 5.3f + faceShift, 5.15f, 3.2f, 0.75f, hairCol)
                px(canvas, bodyX, headY, p, 5.8f + faceShift, 5.8f, 2.2f, 1.7f, hairCol)
                px(canvas, bodyX, headY, p, 6.2f + faceShift, 7.2f, 1.4f, 0.8f, hairCol)
            }
            FacialHairStyle.SHORT_BEARD -> {
                px(canvas, bodyX, headY, p, 4.5f, 4.9f, 0.9f, 2.1f, hairCol)
                px(canvas, bodyX, headY, p, 8.6f, 4.9f, 0.9f, 2.1f, hairCol)
                px(canvas, bodyX, headY, p, 5.1f + faceShift, 5.15f, 3.6f, 0.75f, hairCol)
                px(canvas, bodyX, headY, p, 4.7f, 5.85f, 4.6f, 1.65f, hairCol)
            }
            FacialHairStyle.FULL_BEARD -> {
                px(canvas, bodyX, headY, p, 4.4f, 4.7f, 1.0f, 2.6f, hairCol)
                px(canvas, bodyX, headY, p, 8.6f, 4.7f, 1.0f, 2.6f, hairCol)
                px(canvas, bodyX, headY, p, 4.9f + faceShift, 5.1f, 3.8f, 0.85f, hairCol)
                px(canvas, bodyX, headY, p, 4.6f, 5.8f, 4.8f, 2.7f, hairCol)
                px(canvas, bodyX, headY, p, 5.1f + hairTrail * 0.2f, 8.2f, 3.8f, 1.5f, hairCol)
            }
            FacialHairStyle.BRAIDED_BEARD -> {
                px(canvas, bodyX, headY, p, 4.4f, 4.7f, 1.0f, 2.5f, hairCol)
                px(canvas, bodyX, headY, p, 8.6f, 4.7f, 1.0f, 2.5f, hairCol)
                px(canvas, bodyX, headY, p, 4.9f + faceShift, 5.1f, 3.8f, 0.85f, hairCol)
                px(canvas, bodyX, headY, p, 4.7f, 5.8f, 4.6f, 2.1f, hairCol)
                px(canvas, bodyX, headY, p, 5.0f + hairTrail * 0.2f, 7.7f, 1.5f, 2.4f, hairCol)
                px(canvas, bodyX, headY, p, 7.5f + hairTrail * 0.2f, 7.7f, 1.5f, 2.4f, hairCol)
                px(canvas, bodyX, headY, p, 5.0f + hairTrail * 0.2f, 9.3f, 1.5f, 0.65f, "#e5b94c")
                px(canvas, bodyX, headY, p, 7.5f + hairTrail * 0.2f, 9.3f, 1.5f, 0.65f, "#e5b94c")
            }
            FacialHairStyle.NONE -> {}
        }
    }

    if (helm != null) {
        val hMat = MATERIALS.getValue(helm.material)
        val hTrim = getTrimColorHex(helm.trim) ?: hMat.highlightColor
        when (helm.archetype) {
            ItemArchetype.HOOD -> {
                px(canvas, bodyX, headY, p, 4.0f, 1.0f, 6.0f, 2.3f, helm.dyeColor)
                px(canvas, bodyX, headY, p, 3.8f, 2.2f, 1.1f, 4.2f, helm.dyeColor)
                px(canvas, bodyX, headY, p, 9.1f, 2.2f, 1.1f, 4.2f, helm.dyeColor)
                px(canvas, bodyX, headY, p, 4.0f, 2.6f, 6.0f, 0.65f, hTrim)
            }
            ItemArchetype.IRONHELM, ItemArchetype.CAP -> {
                px(canvas, bodyX, headY, p, 4f, 1.2f, 6f, 2.6f, hMat.primaryColor)
                px(canvas, bodyX, headY, p, 6.5f, 3f, 1f, 2.2f, hMat.shadowColor)
                px(canvas, bodyX, headY, p, 4f, 2.8f, 6f, 0.8f, hTrim)
            }
            ItemArchetype.GREATHELM -> {
                px(canvas, bodyX, headY, p, 4f, 1.2f, 6f, 5.8f, hMat.primaryColor)
                px(canvas, bodyX, headY, p, 5f, 3.8f, 4.2f, 1.1f, "#0f1115")
                px(canvas, bodyX, headY, p, 4f, 2.5f, 6f, 0.8f, hTrim)
            }
            ItemArchetype.CROWNEDHELM -> {
                px(canvas, bodyX, headY, p, 4f, 1.4f, 6f, 5.4f, hMat.primaryColor)
                px(canvas, bodyX, headY, p, 5f, 3.8f, 4.2f, 1f, "#0f1115")
                px(canvas, bodyX, headY, p, 4f, 0.2f, 1.2f, 1.5f, "#e5b94c")
                px(canvas, bodyX, headY, p, 6.4f, -0.3f, 1.2f, 2f, "#e5b94c")
                px(canvas, bodyX, headY, p, 8.8f, 0.2f, 1.2f, 1.5f, "#e5b94c")
            }
            ItemArchetype.ANGLER_HAT -> {
                when (helm.style) {
                    VisualStyle.RUNED -> { // Abyssal Lantern Crown
                        px(canvas, bodyX, headY, p, 3.8f, 1.5f, 6.4f, 1.4f, hMat.primaryColor)
                        px(canvas, bodyX, headY, p, 4.0f, 0.1f, 1.1f, 1.6f, hMat.highlightColor)
                        px(canvas, bodyX, headY, p, 6.45f, -0.5f, 1.1f, 2.2f, hMat.highlightColor)
                        px(canvas, bodyX, headY, p, 8.9f, 0.1f, 1.1f, 1.6f, hMat.highlightColor)
                        px(canvas, bodyX, headY, p, 6.2f, 1.6f, 1.6f, 1.4f, "#38bdf8")
                        px(canvas, bodyX, headY, p, 6.55f, 1.85f, 0.9f, 0.9f, "#e0f2fe")
                    }
                    VisualStyle.CRESCENT -> { // Tidecaller Bicorne
                        px(canvas, bodyX, headY, p, 2.0f, 1.4f, 10.0f, 1.7f, helm.dyeColor)
                        px(canvas, bodyX, headY, p, 3.6f, 0.1f, 6.8f, 1.6f, helm.dyeColor)
                        px(canvas, bodyX, headY, p, 2.2f, 1.3f, 9.6f, 0.6f, hTrim)
                        px(canvas, bodyX, headY, p, 6.4f, 0.5f, 1.2f, 1.1f, "#fbbf24")
                    }
                    VisualStyle.SERRATED -> { // Waxed Oilskin Sou'wester
                        px(canvas, bodyX, headY, p, 2.4f, 1.8f, 9.2f, 1.5f, helm.dyeColor)
                        px(canvas, bodyX, headY, p, 4.0f, 0.3f, 6.0f, 1.8f, helm.dyeColor)
                        px(canvas, bodyX, headY, p, 4.0f, 1.5f, 6.0f, 0.6f, hTrim)
                        px(canvas, bodyX, headY, p, if (dir > 0f) 2.2f else 9.8f, 2.6f, 2.0f, 1.8f, "#ca8a04")
                    }
                    else -> { // Woven Straw Angler Hat
                        px(canvas, bodyX, headY, p, 1.8f, 1.8f, 10.4f, 1.3f, helm.dyeColor)
                        px(canvas, bodyX, headY, p, 4.2f, 0.4f, 5.6f, 1.6f, helm.dyeColor)
                        px(canvas, bodyX, headY, p, 4.2f, 1.4f, 5.6f, 0.6f, hTrim)
                    }
                }
            }
            else -> {}
        }
        if (helm.style == VisualStyle.CRESCENT) {
            px(canvas, bodyX, headY, p, 3f, 0.8f, 1f, 2f, hMat.highlightColor)
            px(canvas, bodyX, headY, p, 10f, 0.8f, 1f, 2f, hMat.highlightColor)
        }
    } else {
        when (hStyle) {
            HairStyle.SHORT -> {
                px(canvas, bodyX, headY, p, 4.3f, 1.2f, 5.4f, 1.8f, hairCol)
                px(canvas, bodyX, headY, p, 4.2f, 2.0f, 1.0f, 2.0f, hairCol)
                px(canvas, bodyX, headY, p, 8.8f, 2.0f, 1.0f, 2.0f, hairCol)
            }
            HairStyle.SWEPT -> {
                px(canvas, bodyX, headY, p, 4.1f, 1.0f, 5.8f, 1.9f, hairCol)
                px(canvas, bodyX, headY, p, if (dir > 0f) 6.2f else 4.2f, 2.4f, 3.6f, 1.1f, hairCol)
                px(canvas, bodyX, headY, p, 4.0f, 2.0f, 1.1f, 2.5f, hairCol)
                px(canvas, bodyX, headY, p, 8.9f, 2.0f, 1.1f, 2.5f, hairCol)
            }
            HairStyle.LONG -> {
                px(canvas, bodyX, headY, p, 4.1f, 1.1f, 5.8f, 2.0f, hairCol)
                px(canvas, bodyX, headY, p, 4.0f, 2.0f, 1.2f, 3.4f, hairCol)
                px(canvas, bodyX, headY, p, 8.8f, 2.0f, 1.2f, 3.4f, hairCol)
            }
            HairStyle.BRAID -> {
                px(canvas, bodyX, headY, p, 4.3f, 1.2f, 5.4f, 1.8f, hairCol)
                px(canvas, bodyX, headY, p, 4.1f, 2.0f, 1.1f, 2.4f, hairCol)
                px(canvas, bodyX, headY, p, 8.8f, 2.0f, 1.1f, 2.4f, hairCol)
            }
            HairStyle.PONYTAIL -> {
                px(canvas, bodyX, headY, p, 4.3f, 1.2f, 5.4f, 1.7f, hairCol)
                px(canvas, bodyX, headY, p, 5.6f, 0.3f, 2.8f, 1.2f, hairCol)
            }
            HairStyle.TOPKNOT -> {
                px(canvas, bodyX, headY, p, 4.4f, 1.4f, 5.2f, 1.4f, hairCol)
                px(canvas, bodyX, headY, p, 5.8f, -0.3f, 2.4f, 1.8f, hairCol)
                px(canvas, bodyX, headY, p, 5.9f, 1.1f, 2.2f, 0.5f, "#c89b3c")
            }
            HairStyle.MOHAWK -> {
                px(canvas, bodyX, headY, p, 6.0f, -0.6f, 2.0f, 3.2f, hairCol)
                px(canvas, bodyX, headY, p, 5.6f, 0.2f, 2.8f, 1.8f, hairCol)
            }
            HairStyle.CURLS -> {
                px(canvas, bodyX, headY, p, 3.9f, 0.8f, 6.2f, 2.3f, hairCol)
                px(canvas, bodyX, headY, p, 3.6f, 1.8f, 1.5f, 3.2f, hairCol)
                px(canvas, bodyX, headY, p, 8.9f, 1.8f, 1.5f, 3.2f, hairCol)
                px(canvas, bodyX, headY, p, 4.8f, 0.4f, 4.4f, 1.0f, hairCol)
            }
            HairStyle.TONSURE -> {
                px(canvas, bodyX, headY, p, 4.1f, 2.0f, 1.3f, 2.2f, hairCol)
                px(canvas, bodyX, headY, p, 8.6f, 2.0f, 1.3f, 2.2f, hairCol)
                px(canvas, bodyX, headY, p, 4.2f, 2.1f, 5.6f, 0.85f, hairCol)
            }
            HairStyle.BALD -> {}
        }
    }

    // 5. Offhand Equipment
    if (offhand != null) {
        val sMat = MATERIALS.getValue(offhand.material)
        val sTrim = getTrimColorHex(offhand.trim) ?: sMat.highlightColor
        val offShiftX = if (dir > 0f) leftArmX else rightArmX
        val offShiftY = if (dir > 0f) leftArmY else rightArmY
        when (offhand.archetype) {
            ItemArchetype.GRIMOIRE -> {
                val gx = (if (opts.blocking) (if (dir > 0f) 5.2f else 4.2f) else if (dir > 0f) 1.4f else 9.8f) + offShiftX * 0.7f
                val gy = (if (opts.blocking) 7.2f else 9.0f) + offShiftY * 0.7f
                px(canvas, bodyX, torsoY, p, gx, gy, 2.8f, 3.4f, offhand.dyeColor)
                px(canvas, bodyX, torsoY, p, gx, gy, 0.7f, 3.4f, sTrim)
                px(
                    canvas,
                    bodyX,
                    torsoY,
                    p,
                    gx + 1.2f,
                    gy + 1.0f,
                    1.0f,
                    1.4f,
                    if (offhand.style == VisualStyle.RUNED) "#7dd3fc" else sMat.highlightColor,
                )
            }
            ItemArchetype.PARRYBLADE -> {
                val offHandX = bodyX + ((if (dir > 0f) 3.2f else 10.6f) + offShiftX) * p
                val offHandY = torsoY + (11f + offShiftY) * p
                canvas.save()
                canvas.translate(offHandX, offHandY)
                canvas.rotate((if (opts.blocking) dir * 0.45f else dir * -0.55f) * RAD_TO_DEG)
                px(canvas, 0f, 0f, p, -0.5f, -4.5f, 1.0f, 4.5f, sMat.primaryColor)
                px(canvas, 0f, 0f, p, -1.4f, -0.6f, 2.8f, 0.8f, sTrim)
                canvas.restore()
            }
            ItemArchetype.FISHING_ROD -> {
                val offHandX = bodyX + ((if (dir > 0f) 3.0f else 10.8f) + offShiftX) * p
                val offHandY = torsoY + (10.5f + offShiftY) * p
                val isArcane = offhand.style == VisualStyle.RUNED || offhand.material == MaterialId.MITHRIL || offhand.material == MaterialId.OBSIDIAN
                canvas.save()
                canvas.translate(offHandX, offHandY)
                canvas.rotate(dir * -0.48f * RAD_TO_DEG)
                px(canvas, 0f, 0f, p, -0.45f, -11.0f, 0.9f, 12.0f, sMat.primaryColor)
                px(canvas, 0f, 0f, p, -0.95f, -1.6f, 1.9f, 1.6f, sTrim)
                if (isArcane) {
                    px(canvas, 0f, 0f, p, -0.8f, -11.8f, 1.6f, 1.4f, if (offhand.material == MaterialId.OBSIDIAN) "#c084fc" else "#38bdf8")
                }
                canvas.restore()
            }
            else -> {
                val sx = (if (opts.blocking) (if (dir > 0f) 5.6f else 3.4f) else if (dir > 0f) 1.1f else 9.4f) + offShiftX * 0.65f
                val sy = (if (opts.blocking) 6.4f else 8f) + offShiftY * 0.65f
                val sw = when (offhand.archetype) {
                    ItemArchetype.BUCKLER -> 3.5f
                    ItemArchetype.KITESHIELD -> 4f
                    else -> 4.5f
                }
                val sh = when (offhand.archetype) {
                    ItemArchetype.BUCKLER -> 3.5f
                    ItemArchetype.KITESHIELD -> 5.5f
                    else -> 6.5f
                }
                px(canvas, bodyX, torsoY, p, sx, sy, sw, sh, sTrim)
                px(canvas, bodyX, torsoY, p, sx + 0.6f, sy + 0.6f, sw - 1.2f, sh - 1.2f, sMat.primaryColor)
                px(canvas, bodyX, torsoY, p, sx + 1.1f, sy + 1.1f, sw - 2.2f, sh - 2.2f, offhand.dyeColor)
            }
        }
    }

    // 6. Mainhand Weapon
    val mainShiftX = if (dir > 0f) rightArmX else leftArmX
    val mainShiftY = if (dir > 0f) rightArmY else leftArmY
    val handX = bodyX + ((if (dir > 0f) 10.5f else 3.2f) + mainShiftX) * p
    val handY = torsoY + (11f + mainShiftY) * p

    if (weapon != null) {
        val wMat = MATERIALS.getValue(weapon.material)
        val wTrim = getTrimColorHex(weapon.trim) ?: wMat.highlightColor
        val finalAngle = if (opts.blocking && atkP == 0f) dir * -0.52f else swingAngle

        canvas.save()
        canvas.translate(handX, handY)
        canvas.rotate(finalAngle * RAD_TO_DEG)

        when (weapon.archetype) {
            ItemArchetype.WARSTAFF -> {
                px(canvas, 0f, 0f, p, -0.6f, -11f, 1.2f, 13f, wMat.primaryColor)
                px(canvas, 0f, 0f, p, -1.6f, -13.2f, 3.2f, 3.2f, wTrim)
                px(canvas, 0f, 0f, p, -0.9f, -12.5f, 1.8f, 1.8f, if (weapon.style == VisualStyle.RUNED) "#60a5fa" else weapon.dyeColor)
                px(canvas, 0f, 0f, p, -0.4f, -12.1f, 0.8f, 0.8f, "#ffffff")
            }
            ItemArchetype.WAND -> {
                px(canvas, 0f, 0f, p, -0.45f, -7.2f, 0.9f, 8.2f, wMat.primaryColor)
                px(canvas, 0f, 0f, p, -0.6f, -0.8f, 1.2f, 1.8f, weapon.dyeColor)
                px(canvas, 0f, 0f, p, -1.0f, -8.8f, 2.0f, 2.0f, if (weapon.style == VisualStyle.RUNED) "#38bdf8" else weapon.dyeColor)
                px(canvas, 0f, 0f, p, -0.5f, -8.3f, 1.0f, 1.0f, "#ffffff")
            }
            ItemArchetype.ARCANE_ORB -> {
                val orbFloatY = -3.4f + sin(t * 4.5f) * 0.55f
                val orbCol = if (weapon.material == MaterialId.OBSIDIAN) "#c084fc" else weapon.dyeColor
                px(canvas, 0f, 0f, p, -2.0f, orbFloatY - 2.0f, 4.0f, 4.0f, orbCol, alpha = 0.28f)
                px(canvas, 0f, 0f, p, -1.4f, orbFloatY - 1.4f, 2.8f, 2.8f, orbCol)
                px(canvas, 0f, 0f, p, -0.8f, orbFloatY - 0.9f, 1.2f, 1.2f, "#ffffff")
                px(canvas, 0f, 0f, p, -1.3f, -1.0f, 2.6f, 1.0f, wTrim)
            }
            ItemArchetype.SCEPTER -> {
                px(canvas, 0f, 0f, p, -0.6f, -8.5f, 1.2f, 10.0f, wMat.primaryColor)
                px(canvas, 0f, 0f, p, -1.8f, -10.8f, 3.6f, 2.8f, wTrim)
                px(canvas, 0f, 0f, p, -1.0f, -10.2f, 2.0f, 1.8f, weapon.dyeColor)
                px(canvas, 0f, 0f, p, -0.5f, -9.8f, 1.0f, 0.9f, "#ffffff")
            }
            ItemArchetype.GRIMOIRE -> {
                val bookFloatY = -3.6f + sin(t * 3.8f) * 0.4f
                px(canvas, 0f, 0f, p, -1.8f, bookFloatY, 3.6f, 4.0f, weapon.dyeColor)
                px(canvas, 0f, 0f, p, -1.8f, bookFloatY, 0.8f, 4.0f, wTrim)
                px(canvas, 0f, 0f, p, -0.4f, bookFloatY + 0.9f, 1.6f, 2.2f, if (weapon.style == VisualStyle.RUNED) "#7dd3fc" else "#fef08a")
            }
            ItemArchetype.BOW -> {
                px(canvas, 0f, 0f, p, 0.8f, -9.5f, 1.2f, 10.5f, wMat.primaryColor)
                px(canvas, 0f, 0f, p, -0.6f, -10.8f, 1.8f, 1.6f, wTrim)
                px(canvas, 0f, 0f, p, -0.6f, 0.2f, 1.8f, 1.6f, wTrim)
                px(canvas, 0f, 0f, p, 0.6f, -4.5f, 1.5f, 2.2f, weapon.dyeColor)
                px(canvas, 0f, 0f, p, -1.0f, -9.2f, 0.45f, 9.6f, "#e2e8f0")
                if (atkP > 0f) {
                    px(canvas, 0f, 0f, p, -1.4f, -4.2f, 5.4f, 0.8f, "#e2e8f0")
                    px(canvas, 0f, 0f, p, 3.6f, -4.7f, 1.3f, 1.7f, wMat.highlightColor)
                }
            }
            ItemArchetype.CROSSBOW -> {
                // Horizontal stock + transverse steel prod limbs
                px(canvas, 0f, 0f, p, -1.4f, -1.2f, 5.8f, 1.6f, "#7c4f2b")
                px(canvas, 0f, 0f, p, -2.2f, -0.9f, 1.6f, 2.1f, weapon.dyeColor)
                px(canvas, 0f, 0f, p, 2.6f, -4.6f, 1.4f, 8.2f, wMat.primaryColor)
                px(canvas, 0f, 0f, p, 3.4f, -4.6f, 0.7f, 8.2f, wMat.highlightColor)
                px(canvas, 0f, 0f, p, 0.4f, -0.8f, 4.6f, 0.8f, "#e2e8f0")
                px(canvas, 0f, 0f, p, 4.4f, -1.3f, 1.4f, 1.8f, wMat.highlightColor)
            }
            ItemArchetype.SPEAR -> {
                px(canvas, 0f, 0f, p, -0.5f, -11.5f, 1.0f, 14.5f, "#7c4f2b")
                px(canvas, 0f, 0f, p, -0.65f, -2.2f, 1.3f, 2.8f, weapon.dyeColor)
                px(canvas, 0f, 0f, p, -0.9f, -11.2f, 1.8f, 1.2f, wTrim)
                px(canvas, 0f, 0f, p, -1.2f, -14.2f, 2.4f, 3.2f, wMat.primaryColor)
                px(canvas, 0f, 0f, p, -0.7f, -15.6f, 1.4f, 2.0f, wMat.highlightColor)
                if (weapon.style == VisualStyle.RUNED) {
                    px(canvas, 0f, 0f, p, -0.35f, -13.6f, 0.7f, 1.6f, "#7dd3fc")
                }
            }
            ItemArchetype.WARHAMMER -> {
                px(canvas, 0f, 0f, p, -0.65f, -9.8f, 1.3f, 11.8f, "#6b4226")
                px(canvas, 0f, 0f, p, -0.8f, -1.0f, 1.6f, 2.4f, weapon.dyeColor)
                px(canvas, 0f, 0f, p, -3.0f, -11.6f, 6.0f, 3.4f, wMat.primaryColor)
                px(canvas, 0f, 0f, p, -3.0f, -11.6f, 6.0f, 1.1f, wMat.highlightColor)
                px(canvas, 0f, 0f, p, -0.8f, -12.6f, 1.6f, 1.2f, wMat.highlightColor)
                px(canvas, 0f, 0f, p, -1.1f, -10.8f, 2.2f, 1.8f, wTrim)
            }
            ItemArchetype.BATTLEAXE -> {
                px(canvas, 0f, 0f, p, -0.6f, -9f, 1.2f, 11f, "#6b4226")
                px(canvas, 0f, 0f, p, 0f, -9f, 3.2f, 3.5f, wMat.primaryColor)
                px(canvas, 0f, 0f, p, 2.5f, -9.5f, 1.2f, 4.5f, wMat.highlightColor)
            }
            else -> {
                val len = when (weapon.archetype) {
                    ItemArchetype.GREATSWORD -> 11f
                    ItemArchetype.BROADSWORD -> 8.5f
                    ItemArchetype.DAGGER -> 4.5f
                    else -> 7f
                }
                val w = if (weapon.archetype == ItemArchetype.GREATSWORD || weapon.archetype == ItemArchetype.BROADSWORD) 1.6f else 1.2f
                px(canvas, 0f, 0f, p, -w * 0.5f, -len, w, len, wMat.primaryColor)
                px(canvas, 0f, 0f, p, -w * 0.5f, -len, w * 0.5f, len, wMat.highlightColor)
                px(canvas, 0f, 0f, p, -1.8f, -0.8f, 3.6f, 1f, wTrim)
                px(canvas, 0f, 0f, p, -0.6f, 0.2f, 1.2f, 1.8f, weapon.dyeColor)
                if (weapon.style == VisualStyle.RUNED) {
                    px(canvas, 0f, 0f, p, -0.3f, -len + 2f, 0.6f, len - 3.5f, "#7dd3fc")
                }
                if (weapon.style == VisualStyle.CRESCENT) {
                    px(canvas, 0f, 0f, p, w * 0.5f, -len, 1.2f, 1.5f, wMat.highlightColor)
                }
            }
        }
        canvas.restore()
    }

    // 7. Weapon Slash Crescent & Arcane Cast Aura VFX
    if (slashAlpha > 0.04f) {
        val alpha = minOf(0.85f, slashAlpha * (if (actionKind == ActionKind.POWER) 0.85f else 0.65f))
        val arcHex = when {
            actionKind == ActionKind.POWER -> "#fbbf24"
            weapon?.style == VisualStyle.RUNED -> "#7dd3fc"
            else -> "#f8fafc"
        }
        val paint = PixelPaints.stroke
        paint.color = argbWithAlpha(parseHexColor(arcHex), alpha)
        paint.strokeWidth = (if (actionKind == ActionKind.POWER) 3.2f else 2.1f) * (p / 2.4f)
        val arcR = (if (actionKind == ActionKind.POWER) 12.5f else 10f) * p
        val arcCx = bodyX + 7f * p + dir * 2.2f * p
        val arcCy = torsoY + 9.5f * p
        PixelPaints.rectF.set(arcCx - arcR, arcCy - arcR, arcCx + arcR, arcCy + arcR)
        val startDeg = if (dir > 0f) (-1.35f * RAD_TO_DEG) else ((PI.toFloat() + 1.35f) * RAD_TO_DEG)
        val sweepDeg = (if (dir > 0f) 1f else -1f) * slashSweep * 2.5f * RAD_TO_DEG
        canvas.drawArc(PixelPaints.rectF, startDeg, sweepDeg, false, paint)
    }

    if (castGlow > 0.04f) {
        val paint = PixelPaints.stroke
        paint.color = argbWithAlpha(parseHexColor("#60a5fa"), minOf(0.85f, castGlow * 0.85f))
        paint.strokeWidth = 2f
        val r = (2.5f + (1f - castGlow) * 3.5f) * p
        canvas.drawCircle(handX + dir * 2f * p, handY - 3f * p, r, paint)
    }

    if (opts.hitFlash) {
        pxColor(canvas, bodyX, torsoY, p, 3f, 2f, 8f, 14f, Color.argb(115, 255, 255, 255))
    }
}

@Composable
fun ItemSpriteCanvas(
    visuals: ItemVisuals?,
    modifier: Modifier = Modifier,
    pixelSize: Float? = null,
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val v = visuals ?: return@Canvas
        drawIntoCanvas { c ->
            val p = pixelSize ?: (minOf(size.width, size.height) / 18f).coerceAtLeast(1.5f)
            drawPixelItem(c.nativeCanvas, v, size.width * 0.5f, size.height * 0.5f, p)
        }
    }
}

@Composable
fun PaperdollCanvas(
    appearance: CharacterAppearance,
    equipment: Map<EquipSlot, GameItem>,
    modifier: Modifier = Modifier,
    animateIdle: Boolean = true,
) {
    var animTime by remember { mutableLongStateOf(0L) }
    if (animateIdle) {
        LaunchedEffect(Unit) {
            val startNs = withFrameNanos { it }
            while (true) {
                val nowNs = withFrameNanos { it }
                animTime = nowNs - startNs
            }
        }
    }
    Canvas(modifier = modifier.fillMaxSize()) {
        val tSec = animTime / 1_000_000_000f
        drawIntoCanvas { c ->
            val p = (minOf(size.width / 20f, size.height / 24f)).coerceIn(2.2f, 5.5f)
            drawPixelCharacter(
                canvas = c.nativeCanvas,
                cx = size.width * 0.5f,
                cy = size.height * 0.82f,
                pixelSize = p,
                appearance = appearance,
                equipment = equipment,
                opts = CharacterDrawOptions(time = tSec),
            )
        }
    }
}
