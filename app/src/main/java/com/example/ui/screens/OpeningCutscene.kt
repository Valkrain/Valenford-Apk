package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.audio.sfx
import com.example.ui.theme.CinzelFamily
import com.example.ui.theme.LocalUiTokens
import com.example.ui.theme.RpgOutlineButton
import com.example.ui.theme.RpgPrimaryButton
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

private data class CutsceneSpark(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float,
    var maxLife: Float,
    var size: Float,
    var color: Color,
)

private data class CutsceneShockwave(
    var radius: Float,
    var alpha: Float,
)

@Composable
fun OpeningCutscene(
    onFinish: () -> Unit,
) {
    val t = LocalUiTokens.current
    var elapsedSec by remember { mutableFloatStateOf(0f) }
    var strikeCount by remember { mutableIntStateOf(0) }
    var flashAlpha by remember { mutableFloatStateOf(0f) }

    val sparks = remember { mutableListOf<CutsceneSpark>() }
    val waves = remember { mutableListOf<CutsceneShockwave>() }

    // 3 timed anvil impacts synchronized with procedural hammer strikes
    val impactTimes = remember { floatArrayOf(1.15f, 2.55f, 3.95f) }

    LaunchedEffect(Unit) {
        sfx.warmUp()
        sfx.forgeHearthWarmth()
        var revealAudioPlayed = false
        val startNs = withFrameNanos { it }
        var prevNs = startNs
        while (true) {
            val nowNs = withFrameNanos { it }
            val dt = ((nowNs - prevNs) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
            prevNs = nowNs
            val nextT = (nowNs - startNs) / 1_000_000_000f
            elapsedSec = nextT

            if (strikeCount < impactTimes.size && nextT >= impactTimes[strikeCount]) {
                strikeCount += 1
                sfx.anvilStrike(strikeCount)
                flashAlpha = 0.65f + strikeCount * 0.1f
                waves += CutsceneShockwave(radius = 12f, alpha = 0.9f)
                val count = 24 + strikeCount * 14
                repeat(count) {
                    val angle = (-PI * 0.08 - Random.nextDouble() * PI * 0.84).toFloat()
                    val spd = (120f + Random.nextFloat() * 260f) * (0.8f + strikeCount * 0.14f)
                    val col = when (Random.nextInt(4)) {
                        0 -> Color(0xFFFFFBEB)
                        1 -> Color(0xFFFBBF24)
                        2 -> Color(0xFFFB923C)
                        else -> Color(0xFFEF4444)
                    }
                    sparks += CutsceneSpark(
                        x = 0f,
                        y = 0f,
                        vx = cos(angle) * spd,
                        vy = sin(angle) * spd,
                        life = 0.55f + Random.nextFloat() * 0.75f,
                        maxLife = 1.2f,
                        size = 2.5f + Random.nextFloat() * 3.5f,
                        color = col,
                    )
                }
            }

            if (!revealAudioPlayed && nextT >= 4.4f) {
                revealAudioPlayed = true
                sfx.cutsceneReveal()
                sfx.startMusic()
            }

            flashAlpha = (flashAlpha - dt * 1.9f).coerceAtLeast(0f)

            val spIter = sparks.iterator()
            while (spIter.hasNext()) {
                val sp = spIter.next()
                sp.x += sp.vx * dt
                sp.y += sp.vy * dt
                sp.vy += 420f * dt
                sp.vx *= (1f - dt * 0.5f)
                sp.life -= dt
                if (sp.life <= 0f) spIter.remove()
            }

            val wIter = waves.iterator()
            while (wIter.hasNext()) {
                val w = wIter.next()
                w.radius += 280f * dt
                w.alpha -= dt * 1.4f
                if (w.alpha <= 0f) wIter.remove()
            }

            if (nextT >= 7.6f) {
                onFinish()
                break
            }
        }
    }

    // Compute hammer swing angle relative to upcoming/past strike.
    // The handle extends left from the right-hand pivot, so positive clockwise degrees
    // lift the hammer head UP above the anvil and 0° slams it flat onto the glowing billet.
    val hammerAngleDeg = remember(elapsedSec) {
        var angle = 42f
        for (imp in impactTimes) {
            val rel = elapsedSec - imp
            if (rel in -0.55f..0.45f) {
                angle = if (rel < 0f) {
                    val p = ((rel + 0.55f) / 0.55f).coerceIn(0f, 1f)
                    if (p < 0.72f) {
                        42f + (p / 0.72f) * 32f
                    } else {
                        val slam = ((p - 0.72f) / 0.28f).pow(2.2f)
                        74f - slam * 74f
                    }
                } else {
                    val rec = (rel / 0.45f).coerceIn(0f, 1f)
                    rec * 42f
                }
                break
            }
        }
        angle
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A090B))
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val anvilY = size.height * 0.64f
            val u = (size.minDimension / 360f).coerceIn(0.9f, 2.2f)

            // Forge hearth ambient glow
            val glowAlpha = (0.28f + strikeCount * 0.1f + flashAlpha * 0.4f).coerceIn(0f, 0.85f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFB923C).copy(alpha = glowAlpha),
                        Color(0xFF9A3412).copy(alpha = glowAlpha * 0.45f),
                        Color.Transparent,
                    ),
                    center = Offset(cx, anvilY - 22f * u),
                    radius = size.minDimension * 0.52f,
                ),
                radius = size.minDimension * 0.52f,
                center = Offset(cx, anvilY - 22f * u),
            )

            // Shockwave rings centered at impact point on billet
            for (w in waves) {
                drawCircle(
                    color = Color(0xFFFBBF24).copy(alpha = w.alpha.coerceIn(0f, 1f)),
                    radius = w.radius * u,
                    center = Offset(cx, anvilY - 32f * u),
                    style = Stroke(width = 3.dp.toPx()),
                )
            }

            // Wooden anvil stump (bottom)
            drawRect(
                color = Color(0xFF3F281A),
                topLeft = Offset(cx - 56f * u, anvilY + 34f * u),
                size = Size(112f * u, 74f * u),
            )
            drawRect(
                color = Color(0xFF28170E),
                topLeft = Offset(cx - 56f * u, anvilY + 34f * u),
                size = Size(112f * u, 10f * u),
            )
            // Iron stump binding band
            drawRect(
                color = Color(0xFF1F2430),
                topLeft = Offset(cx - 58f * u, anvilY + 58f * u),
                size = Size(116f * u, 8f * u),
            )

            // Iron Anvil silhouette (base -> waist -> wide top face + right horn + left heel)
            drawRect(color = Color(0xFF272B36), topLeft = Offset(cx - 64f * u, anvilY + 18f * u), size = Size(128f * u, 18f * u))
            drawRect(color = Color(0xFF333947), topLeft = Offset(cx - 36f * u, anvilY - 4f * u), size = Size(72f * u, 24f * u))
            drawRect(color = Color(0xFF475063), topLeft = Offset(cx - 76f * u, anvilY - 26f * u), size = Size(152f * u, 24f * u))
            drawRect(color = Color(0xFF64748B), topLeft = Offset(cx - 76f * u, anvilY - 26f * u), size = Size(152f * u, 5f * u))
            // Left heel overhang
            drawRect(color = Color(0xFF3B4354), topLeft = Offset(cx - 94f * u, anvilY - 26f * u), size = Size(20f * u, 14f * u))
            // Right tapered anvil horn (flush with top face)
            drawRect(color = Color(0xFF475063), topLeft = Offset(cx + 74f * u, anvilY - 26f * u), size = Size(32f * u, 14f * u))
            drawRect(color = Color(0xFF64748B), topLeft = Offset(cx + 74f * u, anvilY - 26f * u), size = Size(32f * u, 4f * u))
            drawRect(color = Color(0xFF3B4354), topLeft = Offset(cx + 104f * u, anvilY - 24f * u), size = Size(18f * u, 8f * u))

            // Glowing hot steel billet resting on top of the anvil face
            val heatPulse = (0.7f + 0.3f * sin(elapsedSec * 7f)).coerceIn(0.4f, 1f)
            drawRect(
                color = Color(0xFFEA580C).copy(alpha = heatPulse),
                topLeft = Offset(cx - 38f * u, anvilY - 34f * u),
                size = Size(76f * u, 9f * u),
            )
            drawRect(
                color = Color(0xFFFDE047).copy(alpha = (0.55f + flashAlpha * 0.45f).coerceIn(0f, 1f)),
                topLeft = Offset(cx - 26f * u, anvilY - 32f * u),
                size = Size(52f * u, 5f * u),
            )

            // Blacksmith Hammer swinging down from upper-right onto the billet
            val pivot = Offset(cx + 112f * u, anvilY - 56f * u)
            rotate(degrees = hammerAngleDeg, pivot = pivot) {
                // Wooden handle
                drawRect(
                    color = Color(0xFF78350F),
                    topLeft = Offset(cx - 10f * u, anvilY - 62f * u),
                    size = Size(128f * u, 12f * u),
                )
                drawRect(
                    color = Color(0xFF92400E),
                    topLeft = Offset(cx - 10f * u, anvilY - 62f * u),
                    size = Size(128f * u, 4f * u),
                )
                // Forged iron hammer head (striking face flush with billet at 0°)
                drawRect(
                    color = Color(0xFF475569),
                    topLeft = Offset(cx - 24f * u, anvilY - 78f * u),
                    size = Size(38f * u, 44f * u),
                )
                // Top bevel highlight
                drawRect(
                    color = Color(0xFFCBD5E1),
                    topLeft = Offset(cx - 24f * u, anvilY - 78f * u),
                    size = Size(38f * u, 7f * u),
                )
                // Bottom striking face
                drawRect(
                    color = Color(0xFF94A3B8),
                    topLeft = Offset(cx - 22f * u, anvilY - 40f * u),
                    size = Size(34f * u, 6f * u),
                )
            }

            // Sparks erupting upward from billet impact
            for (sp in sparks) {
                val a = (sp.life / sp.maxLife).coerceIn(0f, 1f)
                val sz = sp.size * u
                drawRect(
                    color = sp.color.copy(alpha = a),
                    topLeft = Offset(cx + sp.x * u - sz * 0.5f, anvilY - 32f * u + sp.y * u - sz * 0.5f),
                    size = Size(sz, sz),
                )
            }

            // Impact flash
            if (flashAlpha > 0.01f) {
                drawRect(color = Color(0xFFFDE68A).copy(alpha = flashAlpha * 0.25f))
            }
        }

        // Timed Title Reveal
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 48.dp, start = 24.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                if (strikeCount >= 1) {
                    Text("FORGE", fontFamily = CinzelFamily, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = Color(0xFFFDE68A), letterSpacing = 4.sp)
                }
                if (strikeCount >= 2) {
                    Text("YOUR", fontFamily = CinzelFamily, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = Color(0xFFFB923C), letterSpacing = 4.sp)
                }
                if (strikeCount >= 3) {
                    Text("FATE", fontFamily = CinzelFamily, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = Color(0xFFF59E0B), letterSpacing = 4.sp)
                }
            }
            if (elapsedSec >= 4.4f) {
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "VALENFORD",
                    fontFamily = CinzelFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp,
                    color = t.textTitle,
                    letterSpacing = 5.sp,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "CHRONICLES OF THE ANVIL",
                    style = MaterialTheme.typography.labelLarge,
                    color = t.accent,
                    letterSpacing = 3.sp,
                    textAlign = TextAlign.Center,
                )
            }
        }

        // Skip / Enter Button
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
        ) {
            if (elapsedSec >= 4.4f) {
                RpgPrimaryButton(
                    text = "Enter Valenford",
                    onClick = {
                        sfx.click()
                        onFinish()
                    },
                    modifier = Modifier.testTag("cutscene_enter_button"),
                )
            } else {
                RpgOutlineButton(
                    text = "Skip Intro",
                    onClick = {
                        sfx.click()
                        onFinish()
                    },
                    modifier = Modifier.testTag("cutscene_skip_button"),
                )
            }
        }
    }
}
