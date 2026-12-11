package com.example.game.engine

import com.example.game.model.DayPhase
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor

const val TILE_W = 56.0
const val TILE_H = 28.0

data class IsoPoint(val ix: Double, val iy: Double)
data class WorldPoint(val wx: Double, val wy: Double)

fun rotateGrid(x: Double, y: Double, rot: Int): Pair<Double, Double> {
    val r = ((rot % 4) + 4) % 4
    return when (r) {
        1 -> -y to x
        2 -> -x to -y
        3 -> y to -x
        else -> x to y
    }
}

fun unrotateGrid(rx: Double, ry: Double, rot: Int): Pair<Double, Double> {
    val r = ((rot % 4) + 4) % 4
    return when (r) {
        1 -> ry to -rx
        2 -> -rx to -ry
        3 -> -ry to rx
        else -> rx to ry
    }
}

fun worldToIso(wx: Double, wy: Double): IsoPoint = IsoPoint(
    ix = (wx - wy) * (TILE_W * 0.5),
    iy = (wx + wy) * (TILE_H * 0.5),
)

fun isoToWorld(ix: Double, iy: Double): WorldPoint {
    val halfW = TILE_W * 0.5
    val halfH = TILE_H * 0.5
    val wx = (ix / halfW + iy / halfH) * 0.5
    val wy = (iy / halfH - ix / halfW) * 0.5
    return WorldPoint(wx, wy)
}

fun worldToIsoRot(wx: Double, wy: Double, rot: Int = 0): IsoPoint {
    val (rx, ry) = rotateGrid(wx, wy, rot)
    return IsoPoint(
        ix = (rx - ry) * (TILE_W * 0.5),
        iy = (rx + ry) * (TILE_H * 0.5),
    )
}

fun isoToWorldRot(ix: Double, iy: Double, rot: Int = 0): WorldPoint {
    val halfW = TILE_W * 0.5
    val halfH = TILE_H * 0.5
    val rx = (ix / halfW + iy / halfH) * 0.5
    val ry = (iy / halfH - ix / halfW) * 0.5
    val (wx, wy) = unrotateGrid(rx, ry, rot)
    return WorldPoint(wx, wy)
}

data class DayPhaseInfo(
    val phase: DayPhase,
    val clock: String,
    val darkness: Double,
)

fun getDayPhaseInfo(timeOfDay: Double): DayPhaseInfo {
    val t = ((timeOfDay % 1.0) + 1.0) % 1.0
    val totalMins = floor(t * 24.0 * 60.0).toInt()
    val hh = (totalMins / 60).toString().padStart(2, '0')
    val mm = (totalMins % 60).toString().padStart(2, '0')

    val phase = when {
        t < 0.2 || t >= 0.85 -> DayPhase.NIGHT
        t < 0.29 -> DayPhase.DAWN
        t >= 0.74 && t < 0.85 -> DayPhase.DUSK
        else -> DayPhase.DAY
    }

    val sunAngle = (t - 0.515) * PI * 2.0
    val sunHeight = cos(sunAngle)
    val darkness = (0.45 - sunHeight * 0.75).coerceIn(0.0, 1.0)

    return DayPhaseInfo(phase = phase, clock = "$hh:$mm", darkness = darkness)
}
