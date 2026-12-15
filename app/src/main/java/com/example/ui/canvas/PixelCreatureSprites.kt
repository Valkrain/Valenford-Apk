package com.example.ui.canvas

import android.graphics.Canvas
import android.graphics.Color
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import com.example.game.data.getNpcRenderSpec
import com.example.game.model.AiState
import com.example.game.model.BiomeId
import com.example.game.model.CreatureDisposition
import com.example.game.model.Direction
import com.example.game.model.Enemy
import com.example.game.model.EnemyKind
import com.example.game.model.NPC
import com.example.game.model.NpcRole
import com.example.game.model.PlayerCorpse
import com.example.game.model.TamedCompanion
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

fun drawEnemy(
    canvas: Canvas,
    enemy: Enemy,
    sx: Float,
    sy: Float,
    time: Float = 0f,
    facingLeft: Boolean = false,
    companionMode: Boolean = false,
    drawOverlay: Boolean = true,
) {
    if (enemy.dead) return
    if (companionMode) {
        val stroke = PixelPaints.stroke
        stroke.color = Color.argb(184, 52, 211, 153)
        stroke.strokeWidth = 1.6f
        val rx = if (enemy.isBoss) 28f else 17f
        val ry = if (enemy.isBoss) 14f else 8f
        PixelPaints.rectF.set(sx - rx, sy + 2f - ry, sx + rx, sy + 2f + ry)
        canvas.drawOval(PixelPaints.rectF, stroke)
    } else if (enemy.mythicTier > 0) {
        val pulse = 0.65f + 0.35f * sin(time * 5.2f)
        val stroke = PixelPaints.stroke
        stroke.color = Color.argb((pulse * 255f).roundToInt().coerceIn(0, 255), 192, 132, 252)
        stroke.strokeWidth = 2.2f
        val rx = if (enemy.isBoss) 32f else 22f
        val ry = if (enemy.isBoss) 16f else 11f
        PixelPaints.rectF.set(sx - rx, sy + 2f - ry, sx + rx, sy + 2f + ry)
        canvas.drawOval(PixelPaints.rectF, stroke)
        stroke.color = Color.argb((pulse * 185f).roundToInt().coerceIn(0, 255), 56, 189, 248)
        stroke.strokeWidth = 1.2f
        PixelPaints.rectF.set(sx - (rx + 4f), sy + 2f - (ry + 2f), sx + (rx + 4f), sy + 2f + (ry + 2f))
        canvas.drawOval(PixelPaints.rectF, stroke)
    } else if (enemy.isAwakened) {
        val pulse = 0.65f + 0.35f * sin(time * 5.5f)
        val stroke = PixelPaints.stroke
        stroke.color = Color.argb((pulse * 255f).roundToInt().coerceIn(0, 255), 239, 68, 68)
        stroke.strokeWidth = 2.2f
        PixelPaints.rectF.set(sx - 25f, sy + 2f - 12.5f, sx + 25f, sy + 2f + 12.5f)
        canvas.drawOval(PixelPaints.rectF, stroke)
        stroke.color = Color.argb((pulse * 190f).roundToInt().coerceIn(0, 255), 251, 191, 36)
        stroke.strokeWidth = 1.2f
        PixelPaints.rectF.set(sx - 29f, sy + 2f - 14.5f, sx + 29f, sy + 2f + 14.5f)
        canvas.drawOval(PixelPaints.rectF, stroke)
    } else if (enemy.isElite) {
        val pulse = 0.6f + 0.35f * sin(time * 4.2f)
        val stroke = PixelPaints.stroke
        stroke.color = Color.argb((pulse * 255f).roundToInt().coerceIn(0, 255), 245, 158, 11)
        stroke.strokeWidth = 1.8f
        PixelPaints.rectF.set(sx - 22f, sy + 2f - 11f, sx + 22f, sy + 2f + 11f)
        canvas.drawOval(PixelPaints.rectF, stroke)
    }

    val smallKinds = enemy.kind == EnemyKind.HARE ||
        enemy.kind == EnemyKind.SEABIRD ||
        enemy.kind == EnemyKind.CRAB ||
        enemy.kind == EnemyKind.LUMIMOTH ||
        enemy.kind == EnemyKind.JELLY_WISP ||
        enemy.kind == EnemyKind.LANTERN_WISP ||
        enemy.kind == EnemyKind.PEREGRINE_FALCON
    val largeKinds = enemy.kind == EnemyKind.STAG ||
        enemy.kind == EnemyKind.STAR_FAWN ||
        enemy.kind == EnemyKind.TIDE_DRAKE ||
        enemy.kind == EnemyKind.ASH_WYVERN ||
        enemy.kind == EnemyKind.GOLEM ||
        enemy.kind == EnemyKind.IRONBACK_BEAR ||
        enemy.kind == EnemyKind.STORMCREST_GRIFFIN ||
        enemy.kind == EnemyKind.FROSTMANE_MANTICORE ||
        enemy.kind == EnemyKind.MOONVEIL_UNICORN ||
        enemy.kind == EnemyKind.CINDERBORN_PHOENIX ||
        enemy.kind == EnemyKind.TIDEBOUND_LEVIATHAN ||
        enemy.kind == EnemyKind.OBSIDIAN_BEHEMOTH ||
        enemy.kind == EnemyKind.ASTRAL_SENTINEL ||
        enemy.kind == EnemyKind.ELDER_VOID_DRAGON
    val p = when {
        enemy.isBoss -> 3.2f
        enemy.isElite -> 2.75f
        smallKinds -> 1.95f
        largeKinds -> 2.55f
        else -> 2.25f
    }
    val flash = enemy.hitFlash > 0.0

    var hoverY = 0f
    var bob = sin((enemy.walkCycle * 2.0).toFloat()) * 1.4f
    when (enemy.kind) {
        EnemyKind.HARE -> bob = -kotlin.math.abs(sin((enemy.walkCycle * 2.2).toFloat())) * 3.2f
        EnemyKind.LUMIMOTH, EnemyKind.SEABIRD, EnemyKind.PEREGRINE_FALCON -> {
            hoverY = -9f + sin(time * 4.2f + enemy.homeX.toFloat()) * 3.5f
            bob = 0f
        }
        EnemyKind.JELLY_WISP, EnemyKind.LANTERN_WISP, EnemyKind.ASTRAL_SENTINEL -> {
            hoverY = -8f + sin(time * 3.4f + enemy.homeY.toFloat()) * 3.8f
            bob = 0f
        }
        EnemyKind.ASH_WYVERN, EnemyKind.STORMCREST_GRIFFIN, EnemyKind.CINDERBORN_PHOENIX, EnemyKind.ELDER_VOID_DRAGON -> {
            hoverY = -7f + sin(time * 4.8f + enemy.homeX.toFloat()) * 3.0f
            bob = 0f
        }
        else -> {}
    }

    val shadowScale = if (hoverY < -3f) 0.72f else 1f
    val shAlpha = minOf(0.92f, 0.38f * PixelRenderState.shadowFactor)
    drawEllipseFill(
        canvas,
        sx,
        sy + 2f,
        7f * p * shadowScale,
        2.8f * p * shadowScale,
        Color.argb((shAlpha * 255f).roundToInt().coerceIn(0, 255), 0, 0, 0),
    )

    canvas.save()
    canvas.translate(sx, sy)
    if (facingLeft) canvas.scale(-1f, 1f)

    val ox = -6f * p
    val oy = -14f * p + bob + hoverY

    fun r(gx: Float, gy: Float, gw: Float, gh: Float, hex: String, alpha: Float = 1f) {
        val paint = PixelPaints.fill
        val col = parseHexColor(hex)
        paint.color = if (alpha < 0.999f) argbWithAlpha(col, alpha) else col
        canvas.drawRect(ox + gx * p, oy + gy * p, ox + (gx + gw) * p, oy + (gy + gh) * p, paint)
    }

    when (enemy.kind) {
        EnemyKind.HARE -> {
            val fur = if (flash) "#ffffff" else "#c7a47d"
            r(3f, 9f, 6f, 4f, fur)
            r(7f, 7f, 3.2f, 3.2f, fur)
            val ear = if (flash) "#ffffff" else "#b38b62"
            r(7.2f, 3.5f, 1.2f, 3.6f, ear)
            r(8.8f, 4.0f, 1.1f, 3.2f, ear)
            r(7.5f, 4.3f, 0.6f, 2.2f, "#f4a3b5")
            r(1.8f, 9.5f, 1.8f, 1.8f, "#f8fafc")
            r(9.2f, 8f, 0.9f, 0.9f, "#18181b")
            r(3.8f, 13f, 1.4f, 1.6f, "#a6825c")
            r(7.2f, 13f, 1.4f, 1.6f, "#a6825c")
        }
        EnemyKind.FOX -> {
            val coat = if (flash) "#ffffff" else "#d9622b"
            r(2.5f, 8f, 7.5f, 4f, coat)
            r(8.5f, 5.8f, 3.6f, 3.4f, coat)
            r(-1f, 7.5f, 4f, 2.4f, coat)
            r(-1.5f, 7.5f, 1.8f, 2.2f, "#f8fafc")
            r(9.2f, 8.2f, 2.6f, 1.2f, "#f8fafc")
            r(8.6f, 4f, 1.2f, 2f, coat)
            r(10.6f, 4.2f, 1.2f, 1.8f, coat)
            r(3f, 12f, 1.3f, 2.6f, "#292524")
            r(8.4f, 12f, 1.3f, 2.6f, "#292524")
            r(11.7f, 7.4f, 0.9f, 0.9f, "#292524")
            r(10.3f, 6.6f, 0.9f, 0.9f, "#fbbf24")
        }
        EnemyKind.SEABIRD -> {
            val flap = sin(time * 9f + enemy.homeY.toFloat()) * 2.4f
            val bodyCol = if (flash) "#ffffff" else "#f8fafc"
            r(3f, 7.5f, 6f, 3.4f, bodyCol)
            r(8f, 6f, 2.8f, 2.6f, bodyCol)
            r(3.5f, 5.5f + flap * 0.45f, 4.5f, 2.8f, if (flash) "#ffffff" else "#64748b")
            r(10.6f, 7f, 2.2f, 1f, "#f59e0b")
            r(9.4f, 6.6f, 0.8f, 0.8f, "#1e293b")
        }
        EnemyKind.MOSS_TURTLE -> {
            val skin = if (flash) "#ffffff" else "#84cc16"
            r(8.8f, 9.2f, 2.8f, 2.3f, skin)
            r(3f, 12.2f, 1.6f, 2f, skin)
            r(7.2f, 12.2f, 1.6f, 2f, skin)
            r(2f, 7.5f, 7.6f, 5f, if (flash) "#ffffff" else "#3f6212")
            r(3f, 6.4f, 5.6f, 2.2f, if (flash) "#ffffff" else "#65a30d")
            r(3.8f, 5.6f, 2f, 1.4f, "#4ade80")
            r(6.4f, 6.2f, 1.5f, 1.2f, "#4ade80")
            r(10.4f, 9.7f, 0.8f, 0.8f, "#18181b")
        }
        EnemyKind.STAG -> {
            val coat = if (flash) "#ffffff" else "#854d0e"
            r(1.8f, 6.5f, 8.2f, 4.6f, coat)
            r(8.2f, 3.5f, 2.6f, 4.2f, coat)
            r(8.8f, 2.4f, 3.4f, 2.6f, coat)
            r(1.2f, 7.2f, 1.3f, 2.2f, "#fef3c7")
            r(8.6f, -1.5f, 0.9f, 4f, "#e7e5e4")
            r(6.8f, -1f, 2f, 0.8f, "#e7e5e4")
            r(9.5f, -0.5f, 2f, 0.8f, "#e7e5e4")
            r(2.4f, 11f, 1.3f, 3.8f, "#5c3409")
            r(7.8f, 11f, 1.3f, 3.8f, "#5c3409")
            r(10.6f, 3.1f, 0.8f, 0.8f, "#18181b")
        }
        EnemyKind.BOAR -> {
            val hide = if (flash) "#ffffff" else "#573b26"
            r(1.6f, 6.8f, 8.8f, 5.4f, hide)
            r(8.6f, 7.2f, 3.4f, 3.8f, hide)
            r(2.5f, 5.8f, 6.5f, 1.5f, "#3f2a1d")
            r(2.4f, 12.2f, 1.6f, 2.4f, "#3f2a1d")
            r(8f, 12.2f, 1.6f, 2.4f, "#3f2a1d")
            r(11f, 8.6f, 1.5f, 1.1f, "#fef3c7")
            r(11.8f, 7.8f, 0.9f, 1.2f, "#fef3c7")
            r(10f, 7.9f, 0.9f, 0.9f, "#f59e0b")
        }
        EnemyKind.CRAB -> {
            val pinch = sin(time * 5.2f + enemy.homeX.toFloat()) * 1.1f
            r(2.2f, 8.5f, 7.6f, 4.2f, if (flash) "#ffffff" else "#e15b43")
            r(3.6f, 9.2f, 1.6f, 1.2f, "#fda4af")
            r(6.8f, 9.6f, 1.4f, 1.1f, "#fda4af")
            val claw = if (flash) "#ffffff" else "#c2410c"
            r(0.6f, 6.2f + pinch * 0.4f, 2f, 2.4f, claw)
            r(9.4f, 6.2f - pinch * 0.4f, 2f, 2.4f, claw)
            r(2.6f, 12.6f, 1.1f, 1.8f, claw)
            r(5.2f, 12.6f, 1.1f, 1.8f, claw)
            r(7.8f, 12.6f, 1.1f, 1.8f, claw)
            r(4.2f, 7.6f, 0.9f, 0.9f, "#18181b")
            r(7f, 7.6f, 0.9f, 0.9f, "#18181b")
        }
        EnemyKind.RAM -> {
            r(1.8f, 6.8f, 8f, 5.2f, if (flash) "#ffffff" else "#d6d3d1")
            val dark = if (flash) "#ffffff" else "#44403c"
            r(8.8f, 5.8f, 3.4f, 3.6f, dark)
            r(2.6f, 12f, 1.5f, 2.8f, dark)
            r(7.6f, 12f, 1.5f, 2.8f, dark)
            r(7.4f, 4.5f, 3.2f, 1.6f, "#a8a29e")
            r(7f, 5.8f, 1.6f, 2.2f, "#a8a29e")
            r(10.6f, 6.8f, 0.9f, 0.9f, "#fbbf24")
        }
        EnemyKind.LUMIMOTH -> {
            val flap = sin(time * 10f + enemy.homeX.toFloat()) * 2.2f
            val wingCol = if (flash) "#ffffff" else "#38bdf8"
            r(1f, 5f + flap * 0.35f, 4.4f, 5.5f, wingCol)
            r(6.6f, 5f - flap * 0.35f, 4.4f, 5.5f, wingCol)
            r(1.8f, 6.2f + flap * 0.35f, 2.5f, 2.5f, "#a78bfa")
            r(7.7f, 6.2f - flap * 0.35f, 2.5f, 2.5f, "#a78bfa")
            r(2.5f, 7f + flap * 0.35f, 1.1f, 1.1f, "#e0f2fe")
            r(8.4f, 7f - flap * 0.35f, 1.1f, 1.1f, "#e0f2fe")
            r(5f, 5.8f, 2f, 5.4f, "#f8fafc")
            r(4.4f, 3.8f, 0.8f, 2f, "#bae6fd")
            r(6.8f, 3.8f, 0.8f, 2f, "#bae6fd")
        }
        EnemyKind.STAR_FAWN -> {
            val body = if (flash) "#ffffff" else "#e0e7ff"
            r(2.2f, 7f, 7.6f, 4.2f, body)
            r(8.2f, 4.2f, 2.4f, 3.6f, body)
            r(8.6f, 3.2f, 3.2f, 2.4f, body)
            r(0.6f, 6.8f, 2f, 2.6f, "#67e8f9")
            r(7.6f, 4.5f, 1.2f, 3f, "#67e8f9")
            r(10.6f, 0.8f, 1f, 2.6f, "#fde047")
            r(4f, 8f, 1f, 1f, "#fde047")
            r(6.4f, 9f, 1f, 1f, "#fde047")
            r(2.8f, 11.2f, 1.2f, 3.4f, "#c7d2fe")
            r(7.8f, 11.2f, 1.2f, 3.4f, "#c7d2fe")
            r(10.2f, 3.9f, 0.8f, 0.8f, "#38bdf8")
        }
        EnemyKind.JELLY_WISP -> {
            val sway = sin(time * 5f + enemy.homeX.toFloat()) * 0.9f
            r(2.6f, 4.5f, 6.8f, 4.5f, if (flash) "#ffffff" else "#22d3ee")
            r(4.2f, 5.6f, 3.6f, 2.4f, "#a855f7")
            r(3.2f + sway * 0.5f, 9f, 1f, 4.2f, "#67e8f9")
            r(5.4f - sway * 0.5f, 9f, 1.1f, 4.8f, "#67e8f9")
            r(7.6f + sway * 0.5f, 9f, 1f, 3.9f, "#67e8f9")
        }
        EnemyKind.LANTERN_WISP -> {
            val orbit = cos(time * 4f + enemy.homeX.toFloat()) * 3.5f
            drawCircleFill(canvas, 0f, oy + 7.5f * p, 4.6f * p, Color.argb(90, 52, 211, 153))
            r(4f, 5.5f, 4f, 4f, if (flash) "#ffffff" else "#34d399")
            r(4.8f, 6.3f, 2.4f, 2.4f, "#fef08a")
            PixelPaints.fill.color = parseHexColor("#fef08a")
            canvas.drawRect((orbit - 0.8f) * p, oy + 4f * p, (orbit + 0.5f) * p, oy + 5.3f * p, PixelPaints.fill)
        }
        EnemyKind.CRYSTAL_FOX -> {
            val coat = if (flash) "#ffffff" else "#0284c7"
            r(2.6f, 7.8f, 7.2f, 4f, coat)
            r(8.5f, 5.5f, 3.6f, 3.4f, coat)
            r(8.6f, 3.8f, 1.2f, 2f, coat)
            r(10.6f, 4f, 1.2f, 1.8f, coat)
            r(4f, 5.8f, 1.4f, 2.2f, "#bae6fd")
            r(6.2f, 6.2f, 1.4f, 1.8f, "#bae6fd")
            r(-1.4f, 6.6f, 4.2f, 2.8f, "#67e8f9")
            r(-2f, 6.8f, 1.8f, 2f, "#c084fc")
            r(3f, 11.8f, 1.3f, 2.6f, "#0369a1")
            r(8.4f, 11.8f, 1.3f, 2.6f, "#0369a1")
            r(10.4f, 6.4f, 1f, 1f, "#e0f2fe")
        }
        EnemyKind.TIDE_DRAKE -> {
            val body = if (flash) "#ffffff" else "#0d9488"
            r(1.5f, 7.2f, 8.6f, 4.6f, body)
            r(8.4f, 4.4f, 3.8f, 3.8f, body)
            r(-2f, 8.6f, 3.8f, 2.2f, body)
            r(2.8f, 10.2f, 6.2f, 1.6f, "#5eead4")
            r(3.2f, 5.2f, 4.4f, 2.2f, "#fb7185")
            r(7.8f, 3f, 1.5f, 1.8f, "#fb7185")
            r(2.6f, 11.8f, 1.6f, 2.8f, "#115e59")
            r(8f, 11.8f, 1.6f, 2.8f, "#115e59")
            r(10.6f, 5.4f, 1f, 1f, "#fef08a")
        }
        EnemyKind.EMBER_SALAMANDER -> {
            val body = if (flash) "#ffffff" else "#7c2d12"
            r(1.4f, 8.4f, 8.6f, 3.6f, body)
            r(8.6f, 6.8f, 3.4f, 3.2f, body)
            r(-2.2f, 9.2f, 3.8f, 1.8f, body)
            r(2.4f, 7.6f, 5.8f, 1.4f, "#fb923c")
            r(-1.5f, 8.6f, 2.4f, 1f, "#fb923c")
            r(3.6f, 8f, 1.2f, 1f, "#fde047")
            r(6.2f, 8f, 1.2f, 1f, "#fde047")
            r(10.6f, 7.6f, 1f, 1f, "#fde047")
            r(2.4f, 12f, 1.4f, 2.2f, "#431407")
            r(8f, 12f, 1.4f, 2.2f, "#431407")
        }
        EnemyKind.THORN_SPRITE -> {
            val bark = if (flash) "#ffffff" else "#3f2e21"
            r(3f, 5f, 6f, 7.2f, bark)
            r(3.6f, 2f, 4.8f, 3.6f, bark)
            r(2.2f, 5.8f, 7.6f, 2.4f, "#166534")
            r(2.8f, 0.6f, 1.2f, 2.2f, "#166534")
            r(7.6f, 0.6f, 1.2f, 2.2f, "#166534")
            r(3.4f, 12.2f, 1.8f, 2.8f, "#292524")
            r(6.8f, 12.2f, 1.8f, 2.8f, "#292524")
            r(4.4f, 3.2f, 1.1f, 1.1f, "#a3e635")
            r(6.8f, 3.2f, 1.1f, 1.1f, "#a3e635")
        }
        EnemyKind.ASH_WYVERN -> {
            val wingY = sin(time * 9.5f + enemy.homeX.toFloat()) * 2.2f
            r(0.5f, 1.8f + wingY * 0.4f, 5.2f, 4.4f, if (flash) "#ffffff" else "#27272a")
            r(1.2f, 3.2f + wingY * 0.4f, 3.8f, 2.4f, "#ea580c")
            val body = if (flash) "#ffffff" else "#18181b"
            r(2.8f, 6.2f, 6.8f, 4.8f, body)
            r(8.6f, 3.6f, 3.8f, 3.4f, body)
            r(-1.2f, 7.8f, 4.2f, 1.8f, body)
            r(3.8f, 9.4f, 4.6f, 1.6f, "#f97316")
            r(7.8f, 2.2f, 1.2f, 1.6f, "#f97316")
            r(10.6f, 4.4f, 1.1f, 1f, "#facc15")
        }
        EnemyKind.GLOOM_STALKER -> {
            val body = if (flash) "#ffffff" else "#1e1b4b"
            r(1.2f, 6.8f, 9.4f, 4.8f, body)
            r(8.8f, 4.6f, 4f, 3.8f, body)
            r(-1.6f, 7f, 3.4f, 2.4f, "#7e22ce")
            r(2.8f, 5.6f, 5.2f, 1.4f, "#7e22ce")
            r(3.8f, 8f, 0.9f, 2.4f, "#c4b5fd")
            r(5.8f, 8f, 0.9f, 2.4f, "#c4b5fd")
            r(2.2f, 11.6f, 1.5f, 3f, "#312e81")
            r(8.6f, 11.6f, 1.5f, 3f, "#312e81")
            r(11f, 5.6f, 1.2f, 1.1f, "#e879f9")
        }
        EnemyKind.WOLF -> {
            val coat = if (flash) "#ffffff" else "#6e6a66"
            r(1f, 7f, 10f, 5f, coat)
            r(9f, 5f, 4f, 4f, coat)
            r(9f, 3.6f, 1.3f, 1.6f, coat)
            r(-1.2f, 7.4f, 2.6f, 1.8f, "#4d4a47")
            r(2.5f, 6.4f, 6f, 1.4f, "#4d4a47")
            r(11.4f, 6f, 1.2f, 1f, "#dc2626")
            r(2f, 12f, 1.6f, 3f, "#4d4a47")
            r(9f, 12f, 1.6f, 3f, "#4d4a47")
        }
        EnemyKind.GOLEM -> {
            r(1f, 2f, 10f, 11f, if (flash) "#ffffff" else "#5b6473")
            r(2f, 2f, 8f, 3f, "#8b95a6")
            r(4f, 4f, 1.5f, 1.2f, "#f59e0b")
            r(7f, 4f, 1.5f, 1.2f, "#f59e0b")
        }
        EnemyKind.LICH_LORD -> {
            r(2f, 4f, 8f, 11f, if (flash) "#ffffff" else "#321b47")
            r(3.5f, 0.5f, 5f, 4.5f, "#d4d4d8")
            r(3f, -1f, 6f, 1.5f, "#c89b3c")
            r(4.5f, 2f, 1.2f, 1.2f, "#a855f7")
            r(6.8f, 2f, 1.2f, 1.2f, "#a855f7")
        }
        EnemyKind.BANDIT, EnemyKind.BANDIT_ARCHER, EnemyKind.SKELETON -> {
            val isSkel = enemy.kind == EnemyKind.SKELETON
            val bodyCol = when {
                flash -> "#ffffff"
                isSkel -> "#78716c"
                enemy.kind == EnemyKind.BANDIT_ARCHER -> "#3f5e36"
                else -> "#7f2424"
            }
            val headCol = if (isSkel) "#e7e5e4" else "#c68c63"
            r(3f, 6f, 6f, 6.5f, bodyCol)
            r(3.8f, 1.5f, 4.4f, 4.4f, headCol)
            r(3.5f, 12.5f, 2f, 3f, "#27272a")
            r(6.5f, 12.5f, 2f, 3f, "#27272a")
            r(9.5f, 4f, 1.4f, 6f, if (enemy.kind == EnemyKind.BANDIT_ARCHER) "#8d5b34" else "#a1a1aa")
        }
        EnemyKind.PEREGRINE_FALCON,
        EnemyKind.IRONBACK_BEAR,
        EnemyKind.STORMCREST_GRIFFIN,
        EnemyKind.FROSTMANE_MANTICORE,
        EnemyKind.MOONVEIL_UNICORN,
        EnemyKind.CINDERBORN_PHOENIX,
        EnemyKind.TIDEBOUND_LEVIATHAN,
        EnemyKind.OBSIDIAN_BEHEMOTH,
        EnemyKind.ASTRAL_SENTINEL,
        EnemyKind.ELDER_VOID_DRAGON,
        -> drawExpandedCreatureKind(canvas, enemy, oy, p, time, flash, ::r)
    }

    canvas.restore()

    if (!drawOverlay) return

    val disp = enemy.disposition ?: CreatureDisposition.HOSTILE
    if (enemy.aiState == AiState.WINDUP) {
        val stroke = PixelPaints.stroke
        stroke.color = parseHexColor(
            when {
                companionMode -> "#34d399"
                disp == CreatureDisposition.NEUTRAL && !enemy.provoked -> "#eab308"
                else -> "#ef4444"
            },
        )
        stroke.strokeWidth = 2f
        val rx = if (enemy.isBoss) 48f else 26f
        val ry = if (enemy.isBoss) 24f else 13f
        PixelPaints.rectF.set(sx - rx, sy + 2f - ry, sx + rx, sy + 2f + ry)
        canvas.drawOval(PixelPaints.rectF, stroke)
    }

    if (!companionMode && enemy.shieldGuardActive) {
        val guardPulse = 0.62f + 0.28f * sin(time * 8f)
        val st = PixelPaints.stroke
        st.color = Color.argb((guardPulse * 235f).roundToInt().coerceIn(0, 255), 56, 189, 248)
        st.strokeWidth = 2.2f
        val rx = if (enemy.isBoss) 32f else 19f
        val ry = if (enemy.isBoss) 16f else 9.5f
        PixelPaints.rectF.set(sx - rx, sy + 2f - ry, sx + rx, sy + 2f + ry)
        canvas.drawOval(PixelPaints.rectF, st)
    }

    if (companionMode) {
        val bw = if (enemy.isBoss) 48 else 34
        val bx = (sx - bw * 0.5f).roundToInt().toFloat()
        val by = (sy - (if (enemy.isBoss) 54f else 42f) + hoverY * 0.4f).roundToInt().toFloat()
        drawCachedLabel(canvas, "★ ${enemy.name}", sx, by - 4f, "#6ee7b7", 10f, true)
        PixelPaints.fill.color = Color.argb(217, 15, 17, 21)
        canvas.drawRect(bx - 1f, by - 1f, bx + bw + 1f, by + 4f, PixelPaints.fill)
        val frac = (enemy.hp / enemy.maxHp.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
        PixelPaints.fill.color = parseHexColor("#10b981")
        canvas.drawRect(bx, by, bx + (frac * bw).roundToInt(), by + 3f, PixelPaints.fill)
    } else if (enemy.hp < enemy.maxHp || enemy.provoked || enemy.isBoss || enemy.isElite || enemy.shieldGuardActive || enemy.statusEffects.isNotEmpty()) {
        val bw = if (enemy.isBoss) 54 else if (enemy.isElite) 46 else 34
        val bx = (sx - bw * 0.5f).roundToInt().toFloat()
        val by = (sy - (if (enemy.isBoss) 56f else if (enemy.isElite) 48f else 42f) + hoverY * 0.4f).roundToInt().toFloat()
        PixelPaints.fill.color = Color.argb(217, 15, 17, 21)
        canvas.drawRect(bx - 1f, by - 1f, bx + bw + 1f, by + 5f, PixelPaints.fill)
        val barHex = when {
            enemy.isBoss && enemy.bossPhase >= 3 -> "#ef4444"
            enemy.isElite -> "#f59e0b"
            disp == CreatureDisposition.NEUTRAL && !enemy.provoked -> "#eab308"
            else -> "#dc2626"
        }
        val frac = (enemy.hp / enemy.maxHp.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
        PixelPaints.fill.color = parseHexColor(barHex)
        canvas.drawRect(bx, by, bx + (frac * bw).roundToInt(), by + 4f, PixelPaints.fill)

        // Shield-Guard pixel crest right of HP bar
        if (enemy.shieldGuardActive) {
            val gx = bx + bw + 4f
            val gy = by - 2f
            PixelPaints.fill.color = parseHexColor("#0f172a")
            canvas.drawRect(gx - 1f, gy - 1f, gx + 7f, gy + 8f, PixelPaints.fill)
            PixelPaints.fill.color = parseHexColor("#38bdf8")
            canvas.drawRect(gx, gy, gx + 6f, gy + 5f, PixelPaints.fill)
            canvas.drawRect(gx + 1f, gy + 5f, gx + 5f, gy + 6.5f, PixelPaints.fill)
            canvas.drawRect(gx + 2f, gy + 6.5f, gx + 4f, gy + 7.5f, PixelPaints.fill)
            PixelPaints.fill.color = parseHexColor("#e0f2fe")
            canvas.drawRect(gx + 1f, gy + 1f, gx + 2.5f, gy + 4f, PixelPaints.fill)
        }

        // Compact combat status pips (Bleed, Sunder, Stagger, Poison) beneath HP bar
        if (enemy.statusEffects.isNotEmpty()) {
            val activeStatuses = enemy.statusEffects.distinctBy { it.kind }.take(4)
            val pipW = 11f
            val gap = 2f
            val totalW = activeStatuses.size * pipW + (activeStatuses.size - 1) * gap
            var pxStart = sx - totalW * 0.5f
            val pyStatus = by + 7f
            for (st in activeStatuses) {
                PixelPaints.fill.color = Color.argb(225, 12, 14, 18)
                canvas.drawRect(pxStart - 0.5f, pyStatus - 0.5f, pxStart + pipW + 0.5f, pyStatus + 5.5f, PixelPaints.fill)
                PixelPaints.fill.color = parseHexColor(st.kind.colorHex)
                canvas.drawRect(pxStart, pyStatus, pxStart + pipW, pyStatus + 4.5f, PixelPaints.fill)
                pxStart += pipW + gap
            }
        }

        if (enemy.isBoss || enemy.isElite) {
            val phaseTag = when (enemy.bossPhase) {
                2 -> " [II]"
                3 -> " [III]"
                else -> ""
            }
            drawCachedLabel(
                canvas,
                (if (enemy.isElite) "♛ ${enemy.name}" else enemy.name) + phaseTag,
                sx,
                by - 4f,
                when {
                    enemy.bossPhase >= 3 -> "#fca5a5"
                    enemy.isElite -> "#fde68a"
                    else -> "#f5e6c4"
                },
                10f,
                true,
            )
        }
    }

    if (!companionMode && enemy.aiState == AiState.WINDUP) {
        val isRangedKind = enemy.kind == EnemyKind.BANDIT_ARCHER ||
            enemy.kind == EnemyKind.LICH_LORD ||
            enemy.kind == EnemyKind.CRYSTAL_FOX ||
            enemy.kind == EnemyKind.TIDE_DRAKE ||
            enemy.kind == EnemyKind.EMBER_SALAMANDER ||
            enemy.kind == EnemyKind.ASH_WYVERN ||
            enemy.kind == EnemyKind.FROSTMANE_MANTICORE ||
            enemy.kind == EnemyKind.CINDERBORN_PHOENIX ||
            enemy.kind == EnemyKind.TIDEBOUND_LEVIATHAN ||
            enemy.kind == EnemyKind.ELDER_VOID_DRAGON
        val wy = (sy - (if (enemy.isBoss) 70f else 52f) + hoverY * 0.4f + sin(time * 24f) * 1.5f).roundToInt().toFloat()
        when {
            isRangedKind -> {
                val pth = PixelPaints.path
                pth.reset()
                pth.moveTo(sx, wy - 7f)
                pth.lineTo(sx + 6f, wy)
                pth.lineTo(sx, wy + 7f)
                pth.lineTo(sx - 6f, wy)
                pth.close()
                PixelPaints.fill.color = if (enemy.kind == EnemyKind.LICH_LORD) {
                    Color.argb(72, 192, 132, 252)
                } else {
                    Color.argb(72, 245, 158, 11)
                }
                canvas.drawPath(pth, PixelPaints.fill)
                PixelPaints.stroke.color = parseHexColor(if (enemy.kind == EnemyKind.LICH_LORD) "#c084fc" else "#f59e0b")
                PixelPaints.stroke.strokeWidth = 1.6f
                canvas.drawPath(pth, PixelPaints.stroke)
            }
            enemy.isBoss -> {
                val st = PixelPaints.stroke
                st.color = parseHexColor("#ef4444")
                st.strokeWidth = 2.2f
                val pth = PixelPaints.path
                pth.reset()
                pth.moveTo(sx - 7f, wy + 4f)
                pth.lineTo(sx, wy - 5f)
                pth.lineTo(sx + 7f, wy + 4f)
                pth.moveTo(sx - 5f, wy + 8f)
                pth.lineTo(sx, wy)
                pth.lineTo(sx + 5f, wy + 8f)
                canvas.drawPath(pth, st)
            }
            else -> {
                val st = PixelPaints.stroke
                st.color = parseHexColor("#fb923c")
                st.strokeWidth = 2f
                val pth = PixelPaints.path
                pth.reset()
                pth.moveTo(sx - 6f, wy + 5f)
                pth.lineTo(sx + 6f, wy - 5f)
                pth.moveTo(sx + 1f, wy - 6f)
                pth.lineTo(sx + 6f, wy - 5f)
                pth.lineTo(sx + 5f, wy)
                canvas.drawPath(pth, st)
            }
        }
    }
}

fun drawCompanion(
    canvas: Canvas,
    comp: TamedCompanion,
    sx: Float,
    sy: Float,
    time: Float = 0f,
    facingLeft: Boolean = false,
) {
    val starPrefix = if (comp.awakeningStage > 0) "${"★".repeat(comp.awakeningStage)} " else ""
    if (comp.awakeningStage > 0) {
        val pulse = 0.55f + 0.35f * sin(time * 4.5f)
        val stroke = PixelPaints.stroke
        stroke.color = Color.argb((pulse * 220f).roundToInt().coerceIn(0, 255), 251, 191, 36)
        stroke.strokeWidth = 2.0f
        val rx = if (comp.isBoss) 32f else 21f
        val ry = if (comp.isBoss) 16f else 10f
        PixelPaints.rectF.set(sx - rx, sy + 2f - ry, sx + rx, sy + 2f + ry)
        canvas.drawOval(PixelPaints.rectF, stroke)
    }
    val proxy = Enemy(
        id = comp.id,
        kind = comp.kind,
        name = "$starPrefix${comp.name}",
        disposition = CreatureDisposition.FRIENDLY,
        x = comp.x,
        y = comp.y,
        homeX = comp.x,
        homeY = comp.y,
        facing = comp.facing,
        hp = comp.hp,
        maxHp = comp.maxHp,
        damage = comp.damage,
        speed = comp.speed,
        aggroRange = 6.0,
        attackRange = comp.attackRange,
        attackCooldown = comp.attackCooldown,
        windupTimer = comp.windupTimer,
        isBoss = comp.isBoss,
        hitFlash = comp.hitFlash,
        lootTable = emptyList(),
        goldDrop = 0 to 0,
        walkCycle = comp.walkCycle,
        aiState = comp.aiState,
        zoneId = comp.tamedAtZone ?: BiomeId.VALENFORD,
    )
    drawEnemy(canvas, proxy, sx, sy, time, facingLeft, companionMode = true)
}

fun drawNPC(
    canvas: Canvas,
    npc: NPC,
    sx: Float,
    sy: Float,
    hasQuestMarker: Boolean,
    time: Float,
    facingLeftOverride: Boolean? = null,
) {
    if (npc.dead) return
    val spec = getNpcRenderSpec(npc)
    val isNpcMoving = npc.aiState == AiState.CHASE || (npc.patrolRadius != null && npc.pauseTimer <= 0.0)
    drawPixelCharacter(
        canvas = canvas,
        cx = sx,
        cy = sy,
        pixelSize = 2.3f,
        appearance = spec.appearance,
        equipment = spec.equipment,
        opts = CharacterDrawOptions(
            time = time + ((npc.homeX ?: npc.x) * 0.37).toFloat(),
            walkPhase = npc.walkCycle.toFloat(),
            moveBlend = if (isNpcMoving) 1f else 0f,
            facingLeft = facingLeftOverride ?: (npc.facing == Direction.W || npc.facing == Direction.NW || npc.facing == Direction.SW),
            hitFlash = npc.hitFlash > 0.0,
        ),
    )

    if (npc.aiState == AiState.WINDUP) {
        val st = PixelPaints.stroke
        st.color = parseHexColor("#ef4444")
        st.strokeWidth = 2f
        PixelPaints.rectF.set(sx - 26f, sy + 2f - 13f, sx + 26f, sy + 2f + 13f)
        canvas.drawOval(PixelPaints.rectF, st)
    }

    val maxHp = npc.maxHp
    val hp = npc.hp
    val showHpBar = maxHp != null && hp != null && (hp < maxHp || npc.provoked)

    drawCachedLabel(
        canvas,
        npc.name,
        sx,
        sy - (if (showHpBar) 54f else 46f),
        if (npc.provoked) "#fca5a5" else "#f5e6c4",
        11f,
        true,
    )

    if (showHpBar && maxHp != null && hp != null) {
        val bw = 36
        val bx = (sx - bw * 0.5f).roundToInt().toFloat()
        val by = (sy - 48f).roundToInt().toFloat()
        PixelPaints.fill.color = Color.argb(217, 15, 17, 21)
        canvas.drawRect(bx - 1f, by - 1f, bx + bw + 1f, by + 5f, PixelPaints.fill)
        PixelPaints.fill.color = parseHexColor("#dc2626")
        val frac = (hp / maxHp.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
        canvas.drawRect(bx, by, bx + (frac * bw).roundToInt(), by + 4f, PixelPaints.fill)
    }

    if (npc.provoked) {
        drawCachedLabel(
            canvas,
            "!",
            sx,
            sy - (if (showHpBar) 66f else 58f),
            "#ef4444",
            15f,
            true,
        )
    } else if (npc.role == NpcRole.HEALER) {
        PixelPaints.fill.color = parseHexColor("#34d399")
        val off = if (showHpBar) 70f else 62f
        canvas.drawRect((sx - 1f).roundToInt().toFloat(), (sy - off).roundToInt().toFloat(), (sx + 1f).roundToInt().toFloat(), (sy - off + 8f).roundToInt().toFloat(), PixelPaints.fill)
        canvas.drawRect((sx - 4f).roundToInt().toFloat(), (sy - (off - 3f)).roundToInt().toFloat(), (sx + 4f).roundToInt().toFloat(), (sy - (off - 5f)).roundToInt().toFloat(), PixelPaints.fill)
    } else if (npc.role == NpcRole.FENCE) {
        val off = if (showHpBar) 66f else 58f
        PixelPaints.fill.color = parseHexColor("#a855f7")
        canvas.drawRect((sx - 3f).roundToInt().toFloat(), (sy - off).roundToInt().toFloat(), (sx + 3f).roundToInt().toFloat(), (sy - off + 6f).roundToInt().toFloat(), PixelPaints.fill)
        PixelPaints.fill.color = parseHexColor("#e9d5ff")
        canvas.drawRect((sx - 1f).roundToInt().toFloat(), (sy - off + 2f).roundToInt().toFloat(), (sx + 1f).roundToInt().toFloat(), (sy - off + 4f).roundToInt().toFloat(), PixelPaints.fill)
    } else if (hasQuestMarker) {
        drawCachedLabel(
            canvas,
            "!",
            sx,
            sy - (if (showHpBar) 66f else 58f),
            "#f59e0b",
            14f,
            true,
        )
    }
}

fun drawPlayerCorpse(
    canvas: Canvas,
    corpse: PlayerCorpse,
    sx: Float,
    sy: Float,
    time: Float,
) {
    val shAlpha = minOf(0.92f, 0.4f * PixelRenderState.shadowFactor)
    drawEllipseFill(canvas, sx, sy + 2f, 16f, 7f, Color.argb((shAlpha * 255f).roundToInt().coerceIn(0, 255), 0, 0, 0))

    PixelPaints.fill.color = parseHexColor("#4a3d35")
    canvas.drawRect((sx - 12f).roundToInt().toFloat(), (sy - 6f).roundToInt().toFloat(), (sx + 10f).roundToInt().toFloat(), (sy + 2f).roundToInt().toFloat(), PixelPaints.fill)
    PixelPaints.fill.color = parseHexColor("#d4d4d8")
    canvas.drawRect((sx - 15f).roundToInt().toFloat(), (sy - 8f).roundToInt().toFloat(), (sx - 8f).roundToInt().toFloat(), (sy - 1f).roundToInt().toFloat(), PixelPaints.fill)
    PixelPaints.fill.color = parseHexColor("#8d5b34")
    canvas.drawRect((sx + 2f).roundToInt().toFloat(), (sy - 9f).roundToInt().toFloat(), (sx + 11f).roundToInt().toFloat(), (sy - 1f).roundToInt().toFloat(), PixelPaints.fill)
    if (sin(time * 4f) > 0f) {
        PixelPaints.fill.color = parseHexColor("#e5b94c")
        canvas.drawRect((sx + 5f).roundToInt().toFloat(), (sy - 11f).roundToInt().toFloat(), (sx + 8f).roundToInt().toFloat(), (sy - 9f).roundToInt().toFloat(), PixelPaints.fill)
    }

    drawCachedLabel(canvas, "Corpse of ${corpse.name}", sx, sy - 16f, "#fca5a5", 10f, true)
}

@Composable
fun CreatureThumbnailCanvas(
    kind: EnemyKind,
    isBoss: Boolean = false,
    silhouette: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        drawIntoCanvas { c ->
            val proxy = Enemy(
                id = "thumb_${kind.wire}",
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
                isBoss = isBoss,
                lootTable = emptyList(),
                goldDrop = 0 to 0,
                zoneId = BiomeId.VALENFORD,
            )
            val nc = c.nativeCanvas
            if (silhouette) {
                val paint = android.graphics.Paint().apply {
                    colorFilter = android.graphics.PorterDuffColorFilter(
                        parseHexColor("#1e2533"),
                        android.graphics.PorterDuff.Mode.SRC_IN,
                    )
                }
                nc.saveLayer(0f, 0f, size.width, size.height, paint)
            } else {
                nc.save()
            }
            if (isBoss) {
                nc.translate(size.width * 0.5f, size.height * 0.5f)
                nc.scale(0.68f, 0.68f)
                drawEnemy(nc, proxy, 0f, 14f, 0.5f, facingLeft = false, companionMode = false, drawOverlay = false)
            } else {
                drawEnemy(nc, proxy, size.width * 0.5f, size.height * 0.5f + 12f, 0.5f, facingLeft = false, companionMode = false, drawOverlay = false)
            }
            nc.restore()
        }
    }
}
