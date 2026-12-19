package com.example.ui.canvas

import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import com.example.game.data.getCreatureTamingSpec
import com.example.game.model.BiomeId
import com.example.game.model.CreatureDisposition
import com.example.game.model.CreatureRarity
import com.example.game.model.Direction
import com.example.game.model.Enemy
import com.example.game.model.EnemyKind
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Dedicated High-Clarity Pixel-Art Bestiary Illustration Canvas for all 31 tameable pets (plus untameable Lich Lord).
 * Renders a biome-themed pixel vignette backdrop, crisp 1px dark-ink outline around the creature,
 * full-clarity scaled pixel sprite, elemental sparkles, and Awakening star accents.
 */
@Composable
fun BestiaryPixelIllustrationCanvas(
    kind: EnemyKind,
    rarity: CreatureRarity = getCreatureTamingSpec(kind).rarityLabel,
    habitats: List<BiomeId> = getCreatureTamingSpec(kind).habitats,
    awakeningStage: Int = 0,
    silhouette: Boolean = false,
    animated: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val primaryBiome = habitats.firstOrNull() ?: BiomeId.VALENFORD
    val borderColor = when {
        silhouette -> androidx.compose.ui.graphics.Color(0xFF334155)
        awakeningStage >= 3 -> androidx.compose.ui.graphics.Color(0xFFFBBF24)
        rarity == CreatureRarity.APEX -> androidx.compose.ui.graphics.Color(0xFFE879F9)
        rarity == CreatureRarity.MYTHIC -> androidx.compose.ui.graphics.Color(0xFFC084FC)
        rarity == CreatureRarity.RARE -> androidx.compose.ui.graphics.Color(0xFF38BDF8)
        rarity == CreatureRarity.WILD -> androidx.compose.ui.graphics.Color(0xFF34D399)
        else -> androidx.compose.ui.graphics.Color(0xFF94A3B8)
    }

    val animPhase: Float = if (animated) {
        val transition = rememberInfiniteTransition(label = "bestiary_anim_${kind.wire}")
        val phase by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "phase",
        )
        phase
    } else {
        0.55f
    }

    val outlinePaint = remember {
        Paint().apply {
            colorFilter = PorterDuffColorFilter(Color.rgb(12, 16, 26), PorterDuff.Mode.SRC_IN)
        }
    }
    val silhouettePaint = remember {
        Paint().apply {
            colorFilter = PorterDuffColorFilter(Color.rgb(24, 32, 48), PorterDuff.Mode.SRC_IN)
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(8.dp))
            .border(1.5.dp, borderColor.copy(alpha = 0.72f), RoundedCornerShape(8.dp)),
    ) {
        val w = size.width
        val h = size.height
        if (w <= 2f || h <= 2f) return@Canvas

        drawIntoCanvas { c ->
            val nc = c.nativeCanvas
            val cell = (min(w, h) / 24f).coerceAtLeast(2f)

            // 1. Biome Pixel Vignette Backdrop (sky band + horizon + grounded pixel meadow/stone)
            val (skyTop, skyMid, groundTop, groundBot, accentHex) = when (primaryBiome) {
                BiomeId.VALENFORD -> Quint("#1e3a5f", "#335c81", "#2f5d3a", "#1f3d28", "#fbbf24")
                BiomeId.WOODS -> Quint("#0f2a2e", "#1d4d4f", "#1e4620", "#122b16", "#6ee7b7")
                BiomeId.IRONCRAG -> Quint("#1f2937", "#374151", "#4b5563", "#27272a", "#93c5fd")
                BiomeId.COAST -> Quint("#0c4a6e", "#0284c7", "#0e7490", "#a16207", "#67e8f9")
                BiomeId.CALDERA -> Quint("#2c1215", "#7c2d12", "#451a03", "#1c1917", "#fb923c")
                BiomeId.RUINS -> Quint("#111024", "#2e1065", "#1e1b4b", "#0f172a", "#c084fc")
            }

            val fill = PixelPaints.fill
            fill.color = parseHexColor(if (silhouette) "#0f172a" else skyTop)
            nc.drawRect(0f, 0f, w, h * 0.42f, fill)
            fill.color = parseHexColor(if (silhouette) "#162033" else skyMid)
            nc.drawRect(0f, h * 0.42f, w, h * 0.68f, fill)
            fill.color = parseHexColor(if (silhouette) "#111827" else groundTop)
            nc.drawRect(0f, h * 0.68f, w, h * 0.85f, fill)
            fill.color = parseHexColor(if (silhouette) "#0b1120" else groundBot)
            nc.drawRect(0f, h * 0.85f, w, h, fill)

            // Subtle pixel stars/motes in sky for mystical clarity
            if (!silhouette) {
                val starCol = parseHexColor(accentHex)
                val pulseA = (130 + (sin(animPhase) * 65f).roundToInt()).coerceIn(60, 220)
                fill.color = Color.argb(pulseA, Color.red(starCol), Color.green(starCol), Color.blue(starCol))
                nc.drawRect(w * 0.14f, h * 0.16f, w * 0.14f + cell, h * 0.16f + cell, fill)
                nc.drawRect(w * 0.80f, h * 0.18f, w * 0.80f + cell, h * 0.18f + cell, fill)
                nc.drawRect(w * 0.66f, h * 0.10f, w * 0.66f + cell * 0.8f, h * 0.10f + cell * 0.8f, fill)
                if (rarity == CreatureRarity.MYTHIC || rarity == CreatureRarity.APEX || awakeningStage > 0) {
                    nc.drawRect(w * 0.24f, h * 0.30f, w * 0.24f + cell * 0.9f, h * 0.30f + cell * 0.9f, fill)
                    nc.drawRect(w * 0.85f, h * 0.36f, w * 0.85f + cell * 0.9f, h * 0.36f + cell * 0.9f, fill)
                }
            }

            // Soft tier glow behind creature
            if (!silhouette) {
                val glowRgb = when (rarity) {
                    CreatureRarity.APEX -> Triple(232, 121, 249)
                    CreatureRarity.MYTHIC -> Triple(192, 132, 252)
                    CreatureRarity.RARE -> Triple(56, 189, 248)
                    CreatureRarity.WILD -> Triple(52, 211, 153)
                    CreatureRarity.COMMON -> Triple(226, 232, 240)
                }
                drawCircleFill(
                    nc,
                    w * 0.5f,
                    h * 0.54f,
                    min(w, h) * 0.36f,
                    Color.argb(if (rarity == CreatureRarity.APEX) 68 else 44, glowRgb.first, glowRgb.second, glowRgb.third),
                )
            }

            val isBossScaled = rarity == CreatureRarity.APEX
            val proxy = Enemy(
                id = "bestiary_${kind.wire}",
                kind = kind,
                name = "",
                disposition = CreatureDisposition.NEUTRAL,
                x = 0.0,
                y = 0.0,
                homeX = 0.0,
                homeY = 0.0,
                facing = Direction.E,
                hp = 100.0,
                maxHp = 100.0,
                damage = 0.0,
                speed = 1.0,
                aggroRange = 0.0,
                attackRange = 1.0,
                attackCooldown = 0.0,
                isBoss = isBossScaled,
                lootTable = emptyList(),
                goldDrop = 0 to 0,
                zoneId = primaryBiome,
            )

            // Compute consistent framing scale so small, medium, and apex creatures all fill the illustration cleanly
            val baseScale = min(w, h) / 62f
            val spriteScale = when {
                isBossScaled -> baseScale * 0.72f
                kind == EnemyKind.HARE || kind == EnemyKind.SEABIRD || kind == EnemyKind.CRAB ||
                    kind == EnemyKind.LUMIMOTH || kind == EnemyKind.JELLY_WISP ||
                    kind == EnemyKind.LANTERN_WISP || kind == EnemyKind.PEREGRINE_FALCON -> baseScale * 1.15f
                else -> baseScale * 0.94f
            }
            val cx = w * 0.5f
            val cy = h * 0.77f

            fun drawScaledSprite(dx: Float, dy: Float) {
                nc.save()
                nc.translate(cx + dx, cy + dy)
                nc.scale(spriteScale, spriteScale)
                drawEnemy(
                    canvas = nc,
                    enemy = proxy,
                    sx = 0f,
                    sy = 0f,
                    time = animPhase,
                    facingLeft = false,
                    companionMode = false,
                    drawOverlay = false,
                )
                nc.restore()
            }

            if (silhouette) {
                nc.saveLayer(0f, 0f, w, h, silhouettePaint)
                drawScaledSprite(0f, 0f)
                nc.restore()
                drawCachedLabel(nc, "?", w * 0.5f, h * 0.56f, "#64748b", min(w, h) * 0.28f, true)
            } else {
                // 2. Crisp 1px-grid dark ink outline pass for illustration clarity
                val outOff = (cell * 0.65f).coerceIn(1.5f, 3.0f)
                nc.saveLayer(0f, 0f, w, h, outlinePaint)
                drawScaledSprite(-outOff, 0f)
                drawScaledSprite(outOff, 0f)
                drawScaledSprite(0f, -outOff)
                drawScaledSprite(0f, outOff)
                nc.restore()

                // 3. Main vibrant pixel creature illustration
                drawScaledSprite(0f, 0f)
            }

            // 4. Awakening star pips along top-right of frame
            if (awakeningStage > 0 && !silhouette) {
                val starSize = (cell * 1.4f).coerceIn(3.5f, 7f)
                for (i in 0 until awakeningStage.coerceAtMost(3)) {
                    val sx = w - 6f - (awakeningStage - i) * (starSize + 3f)
                    val sy = 6f
                    fill.color = Color.rgb(15, 23, 42)
                    nc.drawRect(sx - 1f, sy - 1f, sx + starSize + 1f, sy + starSize + 1f, fill)
                    fill.color = Color.rgb(251, 191, 36)
                    nc.drawRect(sx, sy, sx + starSize, sy + starSize, fill)
                }
            }
        }
    }
}

private data class Quint(
    val a: String,
    val b: String,
    val c: String,
    val d: String,
    val e: String,
)
