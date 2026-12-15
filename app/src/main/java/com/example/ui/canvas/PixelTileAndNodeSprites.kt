package com.example.ui.canvas

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import com.example.game.engine.TrapPhase
import com.example.game.engine.getTrapPhase
import com.example.game.engine.rotateGrid
import com.example.game.engine.worldToIsoRot
import com.example.game.model.BiomeId
import com.example.game.model.BuildingKind
import com.example.game.model.BuildingPortal
import com.example.game.model.CampStyle
import com.example.game.model.HouseMaterial
import com.example.game.model.NodeKind
import com.example.game.model.Season
import com.example.game.model.TileType
import com.example.game.model.WorldMap
import com.example.game.model.WorldNode
import com.example.game.model.ZonePortal
import java.util.LinkedHashMap
import java.util.WeakHashMap
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

const val NODE_CHUNK_SIZE = 16
private const val CHUNK_PAD_X = 96
private const val CHUNK_PAD_TOP = 136
private const val CHUNK_PAD_BOT = 40
private const val MAX_CACHED_CHUNKS_PER_MAP = 72

private val tileSpriteCache = HashMap<String, Bitmap>(128)
private var cachedWallSprite: Bitmap? = null
private val treeSpriteCache = HashMap<NodeKind, Bitmap>(2)

private fun paintTileDiamond(
    canvas: Canvas,
    sx: Float,
    sy: Float,
    tile: TileType,
    hash: Int,
    waterPhase: Int,
    waterFrame: Int,
) {
    val hw = TILE_WF * 0.5f
    val hh = TILE_HF * 0.5f

    var topHex = "#3d5e37"
    var strokeColor = Color.argb(20, 0, 0, 0)

    when (tile) {
        TileType.GRASS -> topHex = if (hash < 3) "#43693b" else if (hash < 6) "#3d6136" else "#4a7040"
        TileType.FOREST_FLOOR -> topHex = if (hash < 3) "#2c472c" else if (hash < 6) "#263f27" else "#324f31"
        TileType.DIRT -> topHex = if (hash < 4) "#6e5239" else "#634932"
        TileType.COBBLE -> {
            topHex = if (hash < 3) "#595e69" else if (hash < 6) "#505560" else "#636873"
            strokeColor = Color.argb(71, 15, 17, 21)
        }
        TileType.FORGE_FLOOR -> {
            topHex = if (hash < 4) "#4a3b37" else "#57433d"
            strokeColor = Color.argb(41, 200, 100, 40)
        }
        TileType.STONE -> topHex = if (hash < 4) "#555961" else "#4a4e57"
        TileType.RUINS_FLOOR -> {
            topHex = if (hash < 4) "#363b45" else "#2e333c"
            strokeColor = Color.argb(31, 120, 140, 180)
        }
        TileType.WATER -> {
            topHex = if (((waterFrame + waterPhase) and 3) < 2) "#2b5d82" else "#265375"
        }
        TileType.SAND -> topHex = if (hash < 3) "#c2a670" else if (hash < 6) "#b89a64" else "#ccb078"
        TileType.BRIDGE -> {
            topHex = if (hash < 4) "#784e2d" else "#694326"
            strokeColor = Color.argb(89, 20, 12, 6)
        }
        TileType.WOOD_FLOOR -> {
            topHex = if (hash < 3) "#593c26" else if (hash < 6) "#4f3521" else "#63442b"
            strokeColor = Color.argb(71, 18, 10, 4)
        }
        TileType.CARPET -> {
            topHex = if (hash < 4) "#75292e" else "#662227"
            strokeColor = Color.argb(76, 200, 155, 60)
        }
        TileType.CHECKER_FLOOR -> {
            topHex = if ((waterPhase and 1) == 0) {
                if (hash < 4) "#9ca6b8" else "#8b95a8"
            } else {
                if (hash < 4) "#374151" else "#2d3544"
            }
            strokeColor = Color.argb(72, 15, 23, 42)
        }
        TileType.MOSAIC_FLOOR -> {
            topHex = if (hash < 4) "#2a354d" else "#232c40"
            strokeColor = Color.argb(66, 200, 155, 60)
        }
        TileType.MOSS_STONE -> {
            topHex = if (hash < 3) "#3c4a40" else if (hash < 6) "#344038" else "#445247"
            strokeColor = Color.argb(62, 17, 24, 19)
        }
        TileType.WALL -> topHex = "#373b44"
    }

    val pth = PixelPaints.path
    pth.reset()
    pth.moveTo(sx, sy)
    pth.lineTo(sx + hw, sy + hh)
    pth.lineTo(sx, sy + TILE_HF)
    pth.lineTo(sx - hw, sy + hh)
    pth.close()

    PixelPaints.fill.color = parseHexColor(topHex)
    canvas.drawPath(pth, PixelPaints.fill)
    PixelPaints.stroke.color = strokeColor
    PixelPaints.stroke.strokeWidth = 1f
    canvas.drawPath(pth, PixelPaints.stroke)

    if (tile == TileType.GRASS && hash == 1) {
        PixelPaints.fill.color = parseHexColor("#5c8a4f")
        val rx1 = (sx - 4f).roundToInt().toFloat()
        val ry1 = (sy + hh - 2f).roundToInt().toFloat()
        canvas.drawRect(rx1, ry1, rx1 + 2f, ry1 + 2f, PixelPaints.fill)
        val rx2 = (sx + 2f).roundToInt().toFloat()
        val ry2 = (sy + hh + 2f).roundToInt().toFloat()
        canvas.drawRect(rx2, ry2, rx2 + 2f, ry2 + 2f, PixelPaints.fill)
    } else if (tile == TileType.WATER && hash % 2 == 0) {
        PixelPaints.fill.color = parseHexColor("#5ca4d4")
        val shimmerOff = (sin(((waterFrame + waterPhase) / 4.0) * PI * 2.0) * 3.0).roundToInt().toFloat()
        val rx = (sx - 6f + shimmerOff).roundToInt().toFloat()
        val ry = (sy + hh).roundToInt().toFloat()
        canvas.drawRect(rx, ry, rx + 6f, ry + 2f, PixelPaints.fill)
    } else if (tile == TileType.BRIDGE || (tile == TileType.WOOD_FLOOR && hash % 2 == 0)) {
        PixelPaints.fill.color = parseHexColor("#3b2414")
        val rx = (sx - 10f).roundToInt().toFloat()
        val ry = (sy + hh - 1f).roundToInt().toFloat()
        canvas.drawRect(rx, ry, rx + 20f, ry + 2f, PixelPaints.fill)
    } else if (tile == TileType.CARPET && hash % 2 == 0) {
        PixelPaints.fill.color = parseHexColor("#a16207")
        canvas.drawRect((sx - 4f).roundToInt().toFloat(), (sy + hh - 1f).roundToInt().toFloat(), (sx + 4f).roundToInt().toFloat(), (sy + hh + 1f).roundToInt().toFloat(), PixelPaints.fill)
    } else if (tile == TileType.MOSAIC_FLOOR) {
        PixelPaints.fill.color = parseHexColor("#c89b3c")
        canvas.drawRect((sx - 3f).roundToInt().toFloat(), (sy + hh - 1.5f).roundToInt().toFloat(), (sx + 3f).roundToInt().toFloat(), (sy + hh + 1.5f).roundToInt().toFloat(), PixelPaints.fill)
        if (hash % 2 == 0) {
            PixelPaints.fill.color = parseHexColor("#38bdf8")
            canvas.drawRect((sx - 1f).roundToInt().toFloat(), (sy + hh - 1f).roundToInt().toFloat(), (sx + 1f).roundToInt().toFloat(), (sy + hh + 1f).roundToInt().toFloat(), PixelPaints.fill)
        }
    } else if (tile == TileType.MOSS_STONE && hash % 2 == 1) {
        PixelPaints.fill.color = parseHexColor("#4d7c0f")
        canvas.drawRect((sx - 6f).roundToInt().toFloat(), (sy + hh - 2f).roundToInt().toFloat(), (sx - 2f).roundToInt().toFloat(), (sy + hh).roundToInt().toFloat(), PixelPaints.fill)
        canvas.drawRect((sx + 3f).roundToInt().toFloat(), (sy + hh + 1f).roundToInt().toFloat(), (sx + 6f).roundToInt().toFloat(), (sy + hh + 3f).roundToInt().toFloat(), PixelPaints.fill)
    }
}

private fun getTileSprite(tile: TileType, hash: Int, waterPhase: Int, waterFrame: Int): Bitmap {
    val key = when (tile) {
        TileType.WATER -> "water_${hash}_${waterPhase}_$waterFrame"
        TileType.CHECKER_FLOOR -> "checker_${hash}_$waterPhase"
        else -> "${tile.wire}_$hash"
    }
    tileSpriteCache[key]?.let { return it }

    val bmp = Bitmap.createBitmap(TILE_WF.toInt() + 2, TILE_HF.toInt() + 2, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    paintTileDiamond(c, TILE_WF * 0.5f + 1f, 1f, tile, hash, waterPhase, waterFrame)
    tileSpriteCache[key] = bmp
    return bmp
}

fun drawTileDiamond(
    canvas: Canvas,
    sx: Float,
    sy: Float,
    tile: TileType,
    tx: Int,
    ty: Int,
    waterFrame: Int,
) {
    val hash = ((tx * 73856093) xor (ty * 19349663)) and 7
    val phase = when (tile) {
        TileType.WATER -> (tx + ty) and 3
        TileType.CHECKER_FLOOR -> (tx + ty) and 1
        else -> 0
    }
    val sprite = getTileSprite(tile, hash, phase, if (tile == TileType.WATER) waterFrame else 0)
    canvas.drawBitmap(
        sprite,
        (sx - TILE_WF * 0.5f - 1f).roundToInt().toFloat(),
        (sy - 1f).roundToInt().toFloat(),
        PixelPaints.bitmap,
    )
}

private fun getWallBlockSprite(): Bitmap {
    cachedWallSprite?.let { return it }
    val hw = TILE_WF * 0.5f
    val hh = TILE_HF * 0.5f
    val wallH = 26f
    val bmp = Bitmap.createBitmap(TILE_WF.toInt() + 2, TILE_HF.toInt() + wallH.toInt() + 2, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val sx = hw + 1f
    val sy = wallH + 1f
    val pth = PixelPaints.path

    // Top face
    pth.reset()
    pth.moveTo(sx, sy - wallH)
    pth.lineTo(sx + hw, sy + hh - wallH)
    pth.lineTo(sx, sy + TILE_HF - wallH)
    pth.lineTo(sx - hw, sy + hh - wallH)
    pth.close()
    PixelPaints.fill.color = parseHexColor("#575d6b")
    c.drawPath(pth, PixelPaints.fill)

    // Left face
    pth.reset()
    pth.moveTo(sx - hw, sy + hh - wallH)
    pth.lineTo(sx, sy + TILE_HF - wallH)
    pth.lineTo(sx, sy + TILE_HF)
    pth.lineTo(sx - hw, sy + hh)
    pth.close()
    PixelPaints.fill.color = parseHexColor("#3d424d")
    c.drawPath(pth, PixelPaints.fill)

    // Right face
    pth.reset()
    pth.moveTo(sx + hw, sy + hh - wallH)
    pth.lineTo(sx, sy + TILE_HF - wallH)
    pth.lineTo(sx, sy + TILE_HF)
    pth.lineTo(sx + hw, sy + hh)
    pth.close()
    PixelPaints.fill.color = parseHexColor("#2d313a")
    c.drawPath(pth, PixelPaints.fill)

    // Masonry stone-course lines & bevel highlight for architectural depth
    PixelPaints.stroke.color = Color.argb(84, 15, 23, 42)
    PixelPaints.stroke.strokeWidth = 1f
    c.drawLine(sx - hw + 2f, sy + hh - wallH * 0.5f, sx, sy + TILE_HF - wallH * 0.5f, PixelPaints.stroke)
    c.drawLine(sx, sy + TILE_HF - wallH * 0.5f, sx + hw - 2f, sy + hh - wallH * 0.5f, PixelPaints.stroke)
    PixelPaints.stroke.color = Color.argb(64, 148, 163, 184)
    c.drawLine(sx, sy - wallH + 1f, sx + hw - 1f, sy + hh - wallH, PixelPaints.stroke)
    c.drawLine(sx, sy - wallH + 1f, sx - hw + 1f, sy + hh - wallH, PixelPaints.stroke)

    cachedWallSprite = bmp
    return bmp
}

fun drawWallBlock(canvas: Canvas, sx: Float, sy: Float) {
    val sprite = getWallBlockSprite()
    canvas.drawBitmap(
        sprite,
        (sx - TILE_WF * 0.5f - 1f).roundToInt().toFloat(),
        (sy - 27f).roundToInt().toFloat(),
        PixelPaints.bitmap,
    )
}

private fun getTreeSprite(kind: NodeKind): Bitmap {
    treeSpriteCache[kind]?.let { return it }
    val bmp = Bitmap.createBitmap(42, 76, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val ox = 21f
    val oy = 64f
    drawEllipseFill(c, ox, oy + 2f, 16f, 8f, Color.argb(82, 0, 0, 0))

    val (trunkDark, trunkLight, cDark, cMid, cLight) = when (kind) {
        NodeKind.TREE_ASHWOOD -> listOf("#9ca3af", "#e5e7eb", "#365314", "#4d7c0f", "#84cc16")
        NodeKind.TREE_YEW -> listOf("#4f271b", "#703827", "#1d3b2b", "#2a543c", "#3b7353")
        NodeKind.TREE_IRONBARK -> listOf("#292524", "#57534e", "#1c2e26", "#2c4a3a", "#4b7556")
        NodeKind.TREE_ELDERWOOD -> listOf("#312e81", "#4f46e5", "#3b0764", "#581c87", "#9333ea")
        else -> listOf("#5e3c23", "#7d5232", "#244a24", "#31632f", "#458240")
    }

    // Trunk
    PixelPaints.fill.color = parseHexColor(trunkDark)
    c.drawRect(ox - 4f, oy - 26f, ox + 4f, oy + 2f, PixelPaints.fill)
    PixelPaints.fill.color = parseHexColor(trunkLight)
    c.drawRect(ox - 3f, oy - 26f, ox, oy, PixelPaints.fill)
    if (kind == NodeKind.TREE_ASHWOOD) {
        // Horizontal birch/ash bark striations
        PixelPaints.fill.color = parseHexColor("#4b5563")
        c.drawRect(ox - 3f, oy - 20f, ox + 2f, oy - 18f, PixelPaints.fill)
        c.drawRect(ox - 2f, oy - 12f, ox + 3f, oy - 10f, PixelPaints.fill)
        c.drawRect(ox - 3f, oy - 5f, ox + 1f, oy - 3f, PixelPaints.fill)
    } else if (kind == NodeKind.TREE_IRONBARK) {
        // Gnarled buttress roots
        PixelPaints.fill.color = parseHexColor("#1c1917")
        c.drawRect(ox - 7f, oy - 4f, ox + 7f, oy + 2f, PixelPaints.fill)
        PixelPaints.fill.color = parseHexColor("#d97706")
        c.drawRect(ox - 1f, oy - 15f, ox + 1f, oy - 11f, PixelPaints.fill)
    }

    // Canopy silhouette tailored to species
    if (kind == NodeKind.TREE_IRONBARK) {
        // Layered highland conifer silhouette
        PixelPaints.fill.color = parseHexColor(cDark)
        c.drawRect(ox - 18f, oy - 36f, ox + 18f, oy - 22f, PixelPaints.fill)
        PixelPaints.fill.color = parseHexColor(cMid)
        c.drawRect(ox - 14f, oy - 48f, ox + 14f, oy - 32f, PixelPaints.fill)
        PixelPaints.fill.color = parseHexColor(cLight)
        c.drawRect(ox - 9f, oy - 58f, ox + 9f, oy - 44f, PixelPaints.fill)
        c.drawRect(ox - 4f, oy - 65f, ox + 4f, oy - 56f, PixelPaints.fill)
        // Warm amber cones
        PixelPaints.fill.color = parseHexColor("#f59e0b")
        c.drawRect(ox - 9f, oy - 31f, ox - 6f, oy - 28f, PixelPaints.fill)
        c.drawRect(ox + 6f, oy - 42f, ox + 9f, oy - 39f, PixelPaints.fill)
    } else {
        PixelPaints.fill.color = parseHexColor(cDark)
        c.drawRect(ox - 18f, oy - 52f, ox + 18f, oy - 26f, PixelPaints.fill)
        PixelPaints.fill.color = parseHexColor(cMid)
        c.drawRect(ox - 15f, oy - 58f, ox + 15f, oy - 34f, PixelPaints.fill)
        PixelPaints.fill.color = parseHexColor(cLight)
        c.drawRect(ox - 10f, oy - 62f, ox + 8f, oy - 50f, PixelPaints.fill)
    }

    when (kind) {
        NodeKind.TREE_YEW -> {
            PixelPaints.fill.color = parseHexColor("#b93838")
            c.drawRect(ox - 6f, oy - 46f, ox - 3f, oy - 43f, PixelPaints.fill)
            c.drawRect(ox + 5f, oy - 52f, ox + 8f, oy - 49f, PixelPaints.fill)
        }
        NodeKind.TREE_ASHWOOD -> {
            PixelPaints.fill.color = parseHexColor("#d9f99d")
            c.drawRect(ox - 11f, oy - 49f, ox - 7f, oy - 46f, PixelPaints.fill)
            c.drawRect(ox + 4f, oy - 55f, ox + 8f, oy - 52f, PixelPaints.fill)
        }
        NodeKind.TREE_ELDERWOOD -> {
            // Luminous ley-blossoms in Elderwood crown
            PixelPaints.fill.color = parseHexColor("#67e8f9")
            c.drawRect(ox - 10f, oy - 48f, ox - 7f, oy - 45f, PixelPaints.fill)
            c.drawRect(ox + 6f, oy - 54f, ox + 9f, oy - 51f, PixelPaints.fill)
            PixelPaints.fill.color = parseHexColor("#f0abfc")
            c.drawRect(ox - 2f, oy - 58f, ox + 2f, oy - 55f, PixelPaints.fill)
            c.drawRect(ox + 1f, oy - 39f, ox + 4f, oy - 36f, PixelPaints.fill)
        }
        else -> Unit
    }
    treeSpriteCache[kind] = bmp
    return bmp
}

private fun getOrnamentalTreeSprite(kind: NodeKind): Bitmap {
    treeSpriteCache[kind]?.let { return it }
    val isBlossom = kind == NodeKind.DECOR_BLOSSOM_TREE
    val bmp = Bitmap.createBitmap(44, 78, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val ox = 22f
    val oy = 65f
    drawEllipseFill(c, ox, oy + 3f, 16f, 8f, Color.argb(80, 0, 0, 0))

    // Stone town tree-well curb so players instantly recognize ornamental vs choppable timber
    drawEllipseFill(c, ox, oy + 1f, 11f, 5.5f, parseHexColor("#64748b"))
    drawEllipseFill(c, ox, oy, 9.5f, 4.5f, parseHexColor("#94a3b8"))
    drawEllipseFill(c, ox, oy, 7.5f, 3.2f, parseHexColor("#452c1d"))

    // Trunk (warm walnut or gnarled plum-bark)
    PixelPaints.fill.color = parseHexColor(if (isBlossom) "#4a2c2a" else "#5c3a21")
    c.drawRect(ox - 3.5f, oy - 26f, ox + 3.5f, oy + 1f, PixelPaints.fill)
    PixelPaints.fill.color = parseHexColor(if (isBlossom) "#6d413e" else "#7c5230")
    c.drawRect(ox - 2.5f, oy - 26f, ox, oy, PixelPaints.fill)
    // Forking limbs
    c.drawRect(ox - 8f, oy - 31f, ox - 2f, oy - 24f, PixelPaints.fill)
    c.drawRect(ox + 2f, oy - 32f, ox + 8f, oy - 24f, PixelPaints.fill)

    val cDark = if (isBlossom) "#be185d" else "#1e4620"
    val cMid = if (isBlossom) "#ec4899" else "#2d6a30"
    val cBright = if (isBlossom) "#f9a8d4" else "#468c44"
    val cTip = if (isBlossom) "#fce7f3" else "#6bb35e"

    // Rounded billowing ornamental canopy (distinct rounded silhouette vs boxy oak/yew)
    drawEllipseFill(c, ox, oy - 38f, 18f, 13f, parseHexColor(cDark))
    drawEllipseFill(c, ox - 5f, oy - 43f, 13f, 11f, parseHexColor(cMid))
    drawEllipseFill(c, ox + 6f, oy - 41f, 11f, 10f, parseHexColor(cMid))
    drawEllipseFill(c, ox - 2f, oy - 50f, 12f, 9f, parseHexColor(cBright))
    drawEllipseFill(c, ox - 5f, oy - 53f, 7f, 5f, parseHexColor(cTip))
    if (isBlossom) {
        PixelPaints.fill.color = parseHexColor("#fff1f2")
        c.drawRect(ox - 11f, oy - 44f, ox - 8f, oy - 41f, PixelPaints.fill)
        c.drawRect(ox + 5f, oy - 49f, ox + 8f, oy - 46f, PixelPaints.fill)
        c.drawRect(ox - 2f, oy - 37f, ox + 1f, oy - 34f, PixelPaints.fill)
    }
    treeSpriteCache[kind] = bmp
    return bmp
}

fun hasDepletedNodeGraphic(kind: NodeKind): Boolean =
    kind in com.example.game.data.HARVEST_NODE_SPECS

private fun NodeKind.isTree(): Boolean =
    com.example.game.data.isTreeNodeKind(this)

private fun NodeKind.isOre(): Boolean =
    com.example.game.data.isOreNodeKind(this)

private fun NodeKind.isFlora(): Boolean =
    com.example.game.data.isFloraNodeKind(this)

internal fun drawRectI(canvas: Canvas, x: Float, y: Float, w: Float, h: Float, colorHex: String) {
    PixelPaints.fill.color = parseHexColor(colorHex)
    val l = x.roundToInt().toFloat()
    val t = y.roundToInt().toFloat()
    canvas.drawRect(l, t, l + w.roundToInt(), t + h.roundToInt(), PixelPaints.fill)
}

internal fun drawRectColorI(canvas: Canvas, x: Float, y: Float, w: Float, h: Float, color: Int) {
    PixelPaints.fill.color = color
    val l = x.roundToInt().toFloat()
    val t = y.roundToInt().toFloat()
    canvas.drawRect(l, t, l + w.roundToInt(), t + h.roundToInt(), PixelPaints.fill)
}

fun drawWorldNodeStatic(
    canvas: Canvas,
    node: WorldNode,
    sx: Float,
    sy: Float,
    nightLit: Boolean,
) {
    if (node.respawnTimer > 0.0) {
        when {
            node.kind.isTree() -> {
                val (darkBark, midBark, ringCol) = when (node.kind) {
                    NodeKind.TREE_ASHWOOD -> Triple("#9ca3af", "#d1d5db", "#f3f4f6")
                    NodeKind.TREE_YEW -> Triple("#4b2a1f", "#6c3c2c", "#c57f61")
                    NodeKind.TREE_IRONBARK -> Triple("#292524", "#57534e", "#a8a29e")
                    NodeKind.TREE_ELDERWOOD -> Triple("#312e81", "#4f46e5", "#c4b5fd")
                    else -> Triple("#56361f", "#7b4d2b", "#cfa26d")
                }
                drawRectColorI(canvas, sx - 8f, sy - 2f, 16f, 6f, Color.argb(71, 0, 0, 0))
                drawRectI(canvas, sx - 6f, sy - 7f, 12f, 8f, darkBark)
                drawRectI(canvas, sx - 8f, sy - 2f, 3f, 3f, darkBark)
                drawRectI(canvas, sx + 5f, sy - 2f, 3f, 3f, darkBark)
                drawRectI(canvas, sx - 4f, sy - 7f, 8f, 6f, midBark)
                drawRectI(canvas, sx - 5f, sy - 9f, 10f, 4f, ringCol)
                drawRectI(canvas, sx - 2f, sy - 8f, 4f, 2f, "#9b7245")
                drawRectI(canvas, sx - 10f, sy + 2f, 3f, 2f, ringCol)
                drawRectI(canvas, sx + 7f, sy + 1f, 3f, 2f, ringCol)
            }
            node.kind.isOre() -> {
                val fleckCol = when (node.kind) {
                    NodeKind.ORE_COPPER -> "#a85a32"
                    NodeKind.ORE_IRON -> "#778191"
                    NodeKind.ORE_SILVER_CRYSTAL -> "#7dd3fc"
                    NodeKind.ORE_MITHRIL -> "#408ba8"
                    NodeKind.ORE_STAR_QUARTZ -> "#fde047"
                    else -> "#64449e"
                }
                drawRectColorI(canvas, sx - 11f, sy - 4f, 22f, 7f, Color.argb(71, 0, 0, 0))
                drawRectI(canvas, sx - 10f, sy - 6f, 20f, 7f, "#2d313a")
                drawRectI(canvas, sx - 8f, sy - 7f, 7f, 4f, "#474c58")
                drawRectI(canvas, sx + 2f, sy - 6f, 6f, 4f, "#474c58")
                drawRectI(canvas, sx - 3f, sy - 3f, 5f, 3f, "#474c58")
                drawRectI(canvas, sx - 6f, sy - 5f, 2f, 2f, fleckCol)
                drawRectI(canvas, sx + 4f, sy - 4f, 2f, 2f, fleckCol)
            }
            node.kind.isFlora() -> {
                drawRectI(canvas, sx - 5f, sy - 3f, 10f, 4f, "#28362a")
                drawRectI(canvas, sx - 3f, sy - 4f, 2f, 2f, "#3b573b")
                drawRectI(canvas, sx + 1f, sy - 3f, 2f, 2f, "#3b573b")
            }
        }
        return
    }

    when {
        node.kind.isTree() -> {
            val sprite = getTreeSprite(node.kind)
            canvas.drawBitmap(sprite, (sx - 21f).roundToInt().toFloat(), (sy - 64f).roundToInt().toFloat(), PixelPaints.bitmap)
        }
        node.kind.isOre() -> {
            val rockBase = if (node.kind == NodeKind.ORE_STAR_QUARTZ || node.kind == NodeKind.ORE_OBSIDIAN) "#252433" else "#3f434d"
            val rockTop = if (node.kind == NodeKind.ORE_STAR_QUARTZ || node.kind == NodeKind.ORE_OBSIDIAN) "#38354c" else "#565c69"
            val oreCol = when (node.kind) {
                NodeKind.ORE_COPPER -> "#d97a45"
                NodeKind.ORE_IRON -> "#9aa5b4"
                NodeKind.ORE_SILVER_CRYSTAL -> "#bae6fd"
                NodeKind.ORE_MITHRIL -> "#5ec2e6"
                NodeKind.ORE_STAR_QUARTZ -> "#fde047"
                else -> "#8b5cf6"
            }
            drawRectI(canvas, sx - 13f, sy - 12f, 26f, 14f, rockBase)
            drawRectI(canvas, sx - 10f, sy - 18f, 20f, 12f, rockTop)
            if (node.kind == NodeKind.ORE_SILVER_CRYSTAL || node.kind == NodeKind.ORE_STAR_QUARTZ) {
                // Crystalline mineral spires jutting from rock
                val hiCol = if (node.kind == NodeKind.ORE_STAR_QUARTZ) "#fef9c3" else "#e0f2fe"
                drawRectI(canvas, sx - 8f, sy - 21f, 4f, 10f, oreCol)
                drawRectI(canvas, sx - 7f, sy - 23f, 2f, 4f, hiCol)
                drawRectI(canvas, sx + 1f, sy - 24f, 5f, 13f, oreCol)
                drawRectI(canvas, sx + 2f, sy - 26f, 3f, 5f, hiCol)
                drawRectI(canvas, sx + 7f, sy - 17f, 4f, 8f, oreCol)
            } else {
                drawRectI(canvas, sx - 7f, sy - 14f, 5f, 5f, oreCol)
                drawRectI(canvas, sx + 2f, sy - 16f, 6f, 5f, oreCol)
                drawRectI(canvas, sx - 1f, sy - 9f, 4f, 4f, oreCol)
            }
        }
        node.kind.isFlora() -> {
            when (node.kind) {
                NodeKind.FLORA_SUNPETAL -> {
                    drawRectI(canvas, sx - 8f, sy - 6f, 16f, 7f, "#365314")
                    drawRectI(canvas, sx - 6f, sy - 10f, 4f, 4f, "#facc15")
                    drawRectI(canvas, sx + 2f, sy - 9f, 4f, 4f, "#fbbf24")
                    drawRectI(canvas, sx - 1f, sy - 7f, 3f, 3f, "#fef08a")
                }
                NodeKind.FLORA_SILVERLEAF -> {
                    drawRectI(canvas, sx - 8f, sy - 6f, 16f, 7f, "#1e3a3a")
                    drawRectI(canvas, sx - 5f, sy - 10f, 5f, 4f, "#67e8f9")
                    drawRectI(canvas, sx + 1f, sy - 8f, 4f, 4f, "#a5f3fc")
                    drawRectI(canvas, sx - 3f, sy - 6f, 2f, 3f, "#cbd5e1")
                }
                NodeKind.FLORA_FROSTBLOOM -> {
                    drawRectI(canvas, sx - 8f, sy - 6f, 16f, 7f, "#1e3a5f")
                    drawRectI(canvas, sx - 6f, sy - 11f, 4f, 6f, "#7dd3fc")
                    drawRectI(canvas, sx + 1f, sy - 12f, 5f, 7f, "#38bdf8")
                    drawRectI(canvas, sx + 2f, sy - 13f, 3f, 3f, "#e0f2fe")
                }
                NodeKind.FLORA_EMBERCAP -> {
                    drawRectI(canvas, sx - 8f, sy - 5f, 16f, 6f, "#3b1d14")
                    drawRectI(canvas, sx - 6f, sy - 11f, 6f, 4f, "#ea580c")
                    drawRectI(canvas, sx - 4f, sy - 7f, 2f, 4f, "#fed7aa")
                    drawRectI(canvas, sx + 1f, sy - 10f, 6f, 4f, "#f97316")
                    drawRectI(canvas, sx + 3f, sy - 6f, 2f, 3f, "#fde68a")
                    drawRectI(canvas, sx - 4f, sy - 10f, 2f, 2f, "#fef08a")
                }
                NodeKind.FLORA_ASTRAL_LOTUS -> {
                    drawRectI(canvas, sx - 9f, sy - 6f, 18f, 7f, "#3b0764")
                    drawRectI(canvas, sx - 7f, sy - 10f, 5f, 5f, "#d946ef")
                    drawRectI(canvas, sx + 2f, sy - 10f, 5f, 5f, "#e879f9")
                    drawRectI(canvas, sx - 2f, sy - 13f, 5f, 7f, "#f0abfc")
                    drawRectI(canvas, sx - 1f, sy - 12f, 3f, 3f, "#fef08a")
                }
                else -> {
                    drawRectI(canvas, sx - 7f, sy - 6f, 14f, 7f, "#2d5c3b")
                    drawRectI(canvas, sx - 4f, sy - 8f, 3f, 3f, "#9ee8ff")
                    drawRectI(canvas, sx + 2f, sy - 7f, 3f, 3f, "#9ee8ff")
                }
            }
        }
        else -> when (node.kind) {
        NodeKind.ANVIL_FORGE -> {
            drawRectI(canvas, sx - 18f, sy - 20f, 16f, 18f, "#332926")
            drawRectI(canvas, sx + 2f, sy - 10f, 14f, 6f, "#4f5561")
            drawRectI(canvas, sx - 1f, sy - 14f, 19f, 5f, "#798191")
        }
        NodeKind.MARKET_STALL -> {
            drawEllipseFill(canvas, sx, sy + 2f, 16f, 7f, Color.argb(85, 0, 0, 0))
            drawRectI(canvas, sx - 13f, sy - 24f, 3f, 25f, "#5c3419")
            drawRectI(canvas, sx + 10f, sy - 24f, 3f, 25f, "#5c3419")
            drawRectI(canvas, sx - 14f, sy - 12f, 28f, 11f, "#7c4a24")
            drawRectI(canvas, sx - 16f, sy - 28f, 32f, 8f, "#991b1b")
            drawRectI(canvas, sx - 10f, sy - 28f, 5f, 8f, "#f5e6c4")
            drawRectI(canvas, sx + 2f, sy - 28f, 5f, 8f, "#f5e6c4")
            drawRectI(canvas, sx - 9f, sy - 15f, 6f, 4f, "#e5b94c")
            drawRectI(canvas, sx + 2f, sy - 15f, 7f, 4f, "#38bdf8")
        }
        NodeKind.SHRINE -> {
            if (node.id.startsWith("lore_shrine_")) {
                // Carved basalt Lore Stele with stepped plinth and pyramidion capstone
                drawEllipseFill(canvas, sx, sy + 2f, 15f, 7f, Color.argb(105, 0, 0, 0))
                drawRectI(canvas, sx - 14f, sy - 4f, 28f, 6f, "#1e293b")
                drawRectI(canvas, sx - 12f, sy - 7f, 24f, 4f, "#334155")
                drawRectI(canvas, sx - 9f, sy - 30f, 18f, 24f, "#18181b")
                drawRectI(canvas, sx - 7f, sy - 29f, 14f, 22f, "#27272a")
                drawRectI(canvas, sx - 7f, sy - 34f, 14f, 5f, "#3f3f46")
                drawRectI(canvas, sx - 4f, sy - 37f, 8f, 4f, "#52525b")
                drawRectI(canvas, sx - 9f, sy - 27f, 18f, 2f, "#b45309")
                drawRectI(canvas, sx - 9f, sy - 9f, 18f, 2f, "#b45309")
            } else {
                drawEllipseFill(canvas, sx, sy + 2f, 14f, 6f, Color.argb(95, 0, 0, 0))
                drawRectI(canvas, sx - 13f, sy - 5f, 26f, 7f, "#334155")
                drawRectI(canvas, sx - 11f, sy - 28f, 22f, 24f, "#474e5c")
                drawRectI(canvas, sx - 12f, sy - 31f, 24f, 4f, "#64748b")
                drawRectI(canvas, sx - 7f, sy - 25f, 14f, 17f, "#1e293b")
            }
        }
        NodeKind.TREASURE_CHEST -> {
            val isRelic = node.relicLootId != null
            drawEllipseFill(canvas, sx, sy + 2f, if (isRelic) 14f else 12f, 6f, Color.argb(95, 0, 0, 0))
            if (isRelic) {
                // Ornate Masterwork Relic Coffer (gilded obsidian-wood + mithril filigree)
                drawRectI(canvas, sx - 12f, sy - 15f, 24f, 16f, "#3b2314")
                drawRectI(canvas, sx - 12f, sy - 18f, 24f, 6f, "#5c3419")
                drawRectI(canvas, sx - 12f, sy - 15f, 3f, 16f, "#f59e0b")
                drawRectI(canvas, sx + 9f, sy - 15f, 3f, 16f, "#f59e0b")
                drawRectI(canvas, sx - 12f, sy - 12f, 24f, 2f, "#fde047")
                drawRectI(canvas, sx - 12f, sy - 18f, 24f, 2f, "#fbbf24")
                drawRectI(canvas, sx - 3f, sy - 13f, 6f, 6f, "#fde047")
                drawRectI(canvas, sx - 1f, sy - 11f, 2f, 2f, "#38bdf8")
            } else {
                drawRectI(canvas, sx - 10f, sy - 13f, 20f, 14f, "#6b3e1e")
                drawRectI(canvas, sx - 10f, sy - 15f, 20f, 5f, "#8c532a")
                drawRectI(canvas, sx - 10f, sy - 10f, 20f, 2f, "#e5b94c")
                drawRectI(canvas, sx - 2f, sy - 11f, 4f, 5f, "#e5b94c")
            }
            val diff = node.lockDifficulty
            if (diff != null && diff > 0 && !node.unlocked) {
                drawRectI(canvas, sx - 2f, sy - 13f, 4f, 2f, "#e2e8f0")
                val lockCol = if (diff >= 3) "#f87171" else if (diff == 2) "#fbbf24" else "#94a3b8"
                drawRectI(canvas, sx - 3f, sy - 11f, 6f, 5f, lockCol)
            }
        }
        NodeKind.BANK_CHEST -> {
            drawEllipseFill(canvas, sx, sy + 2f, 14f, 7f, Color.argb(97, 0, 0, 0))
            drawRectI(canvas, sx - 12f, sy - 16f, 24f, 17f, "#334155")
            drawRectI(canvas, sx - 12f, sy - 18f, 24f, 5f, "#475569")
            drawRectI(canvas, sx - 12f, sy - 13f, 24f, 2f, "#f59e0b")
            drawRectI(canvas, sx - 3f, sy - 14f, 6f, 6f, "#f59e0b")
            drawRectI(canvas, sx - 1f, sy - 12f, 2f, 3f, "#fde68a")
        }
        NodeKind.BOUNTY_BOARD -> {
            drawEllipseFill(canvas, sx, sy + 2f, 14f, 6f, Color.argb(87, 0, 0, 0))
            drawRectI(canvas, sx - 11f, sy - 24f, 3f, 25f, "#5c3419")
            drawRectI(canvas, sx + 8f, sy - 24f, 3f, 25f, "#5c3419")
            drawRectI(canvas, sx - 13f, sy - 28f, 26f, 16f, "#7c4a24")
            drawRectI(canvas, sx - 14f, sy - 30f, 28f, 3f, "#4a2b13")
            drawRectI(canvas, sx - 10f, sy - 25f, 6f, 8f, "#f5e6c4")
            drawRectI(canvas, sx - 2f, sy - 24f, 6f, 9f, "#f5e6c4")
            drawRectI(canvas, sx + 5f, sy - 25f, 5f, 7f, "#f5e6c4")
            drawRectI(canvas, sx - 8f, sy - 25f, 2f, 2f, "#dc2626")
            drawRectI(canvas, sx, sy - 24f, 2f, 2f, "#dc2626")
            drawRectI(canvas, sx + 7f, sy - 25f, 2f, 2f, "#dc2626")
        }
        NodeKind.WAYSTONE -> {
            drawRectI(canvas, sx - 8f, sy - 30f, 16f, 32f, "#3f4552")
            drawRectI(canvas, sx - 6f, sy - 34f, 12f, 6f, "#5a6273")
        }
        NodeKind.LANTERN -> {
            drawEllipseFill(canvas, sx, sy + 2f, 10f, 5f, Color.argb(87, 0, 0, 0))
            drawRectI(canvas, sx - 6f, sy - 5f, 12f, 6f, "#474c57")
            drawRectI(canvas, sx - 2f, sy - 25f, 4f, 21f, "#272a33")
            drawRectI(canvas, sx - 6f, sy - 28f, 12f, 5f, "#3b404d")
            if (!nightLit) {
                drawRectI(canvas, sx - 4f, sy - 30f, 8f, 2f, "#92400e")
            }
        }
        NodeKind.CAMPFIRE -> {
            drawEllipseFill(canvas, sx, sy + 2f, 16f, 8f, Color.argb(87, 0, 0, 0))
            drawRectI(canvas, sx + 6f, sy - 4f, 11f, 6f, "#5c3c24")
            drawRectI(canvas, sx + 7f, sy - 5f, 9f, 4f, "#8b5e3c")
            drawRectI(canvas, sx - 10f, sy - 4f, 16f, 6f, "#4b5563")
            drawRectI(canvas, sx - 8f, sy - 6f, 12f, 3f, "#4a2b13")
            drawRectI(canvas, sx - 6f, sy - 8f, 8f, 3f, "#6b3e1e")
        }
        NodeKind.COOKING_HEARTH -> {
            drawEllipseFill(canvas, sx, sy + 3f, 17f, 8f, Color.argb(95, 0, 0, 0))
            // Stone hearth base & chimney hood
            drawRectI(canvas, sx - 15f, sy - 24f, 30f, 25f, "#57534e")
            drawRectI(canvas, sx - 13f, sy - 28f, 26f, 6f, "#78716c")
            drawRectI(canvas, sx - 11f, sy - 33f, 22f, 6f, "#44403c")
            // Firebox arch
            drawRectI(canvas, sx - 10f, sy - 14f, 20f, 13f, "#1c1917")
            drawRectI(canvas, sx - 8f, sy - 4f, 16f, 3f, "#5c3419")
            // Hanging iron stew pot
            drawRectI(canvas, sx - 1f, sy - 16f, 2f, 5f, "#334155")
            drawRectI(canvas, sx - 5f, sy - 11f, 10f, 7f, "#1e293b")
            drawRectI(canvas, sx - 4f, sy - 12f, 8f, 2f, "#475569")
            drawRectI(canvas, sx - 3f, sy - 11f, 6f, 2f, "#d97706")
        }
        NodeKind.ALCHEMY_TABLE -> {
            drawEllipseFill(canvas, sx, sy + 2f, 16f, 7f, Color.argb(88, 0, 0, 0))
            // Oak table legs & tabletop
            drawRectI(canvas, sx - 13f, sy - 10f, 3f, 11f, "#452c1d")
            drawRectI(canvas, sx + 10f, sy - 10f, 3f, 11f, "#452c1d")
            drawRectI(canvas, sx - 15f, sy - 16f, 30f, 8f, "#6b4226")
            drawRectI(canvas, sx - 14f, sy - 17f, 28f, 3f, "#8b5a2b")
            // Potion flasks & brass alembic
            drawRectI(canvas, sx - 10f, sy - 23f, 5f, 7f, "#38bdf8")
            drawRectI(canvas, sx - 9f, sy - 25f, 3f, 2f, "#e2e8f0")
            drawRectI(canvas, sx - 2f, sy - 24f, 6f, 8f, "#a855f7")
            drawRectI(canvas, sx - 1f, sy - 27f, 4f, 3f, "#d97706")
            drawRectI(canvas, sx + 6f, sy - 22f, 5f, 6f, "#34d399")
            drawRectI(canvas, sx + 7f, sy - 24f, 3f, 2f, "#e2e8f0")
        }
        NodeKind.CRAFTING_BENCH -> {
            drawEllipseFill(canvas, sx, sy + 2f, 16f, 7f, Color.argb(88, 0, 0, 0))
            // Heavy timber legs & lower shelf
            drawRectI(canvas, sx - 14f, sy - 12f, 4f, 13f, "#4a2b13")
            drawRectI(canvas, sx + 10f, sy - 12f, 4f, 13f, "#4a2b13")
            drawRectI(canvas, sx - 11f, sy - 5f, 22f, 3f, "#5c3419")
            // Benchtop
            drawRectI(canvas, sx - 16f, sy - 17f, 32f, 7f, "#854d0e")
            drawRectI(canvas, sx - 15f, sy - 18f, 30f, 3f, "#a16207")
            // Draped leather hide & iron vise/tools
            drawRectI(canvas, sx - 11f, sy - 19f, 10f, 8f, "#9a5b32")
            drawRectI(canvas, sx + 2f, sy - 20f, 9f, 3f, "#94a3b8")
            drawRectI(canvas, sx + 11f, sy - 19f, 4f, 5f, "#475569")
        }
        NodeKind.WATER_BASIN -> {
            drawEllipseFill(canvas, sx, sy + 2f, 13f, 6f, Color.argb(88, 0, 0, 0))
            // Carved stone pedestal & basin rim
            drawRectI(canvas, sx - 6f, sy - 10f, 12f, 11f, "#64748b")
            drawRectI(canvas, sx - 12f, sy - 17f, 24f, 9f, "#94a3b8")
            drawRectI(canvas, sx - 10f, sy - 18f, 20f, 4f, "#cbd5e1")
            // Sparkling spring water pool
            drawRectI(canvas, sx - 9f, sy - 16f, 18f, 5f, "#0284c7")
            drawRectI(canvas, sx - 7f, sy - 15f, 12f, 3f, "#38bdf8")
            // Copper ladle resting on rim
            drawRectI(canvas, sx + 7f, sy - 19f, 5f, 2f, "#d97706")
        }
        NodeKind.BOOKSHELF -> {
            drawEllipseFill(canvas, sx, sy + 2f, 14f, 6f, Color.argb(92, 0, 0, 0))
            // Tall oak cabinet
            drawRectI(canvas, sx - 13f, sy - 32f, 26f, 33f, "#5c3419")
            drawRectI(canvas, sx - 11f, sy - 30f, 22f, 28f, "#3b2110")
            // Shelf dividers
            drawRectI(canvas, sx - 12f, sy - 21f, 24f, 2f, "#7c4a24")
            drawRectI(canvas, sx - 12f, sy - 12f, 24f, 2f, "#7c4a24")
            // Colorful leather book spines
            drawRectI(canvas, sx - 10f, sy - 29f, 4f, 8f, "#b91c1c")
            drawRectI(canvas, sx - 5f, sy - 28f, 4f, 7f, "#1d4ed8")
            drawRectI(canvas, sx + 0f, sy - 29f, 4f, 8f, "#15803d")
            drawRectI(canvas, sx + 5f, sy - 28f, 5f, 7f, "#b45309")
            drawRectI(canvas, sx - 9f, sy - 19f, 5f, 7f, "#6d28d9")
            drawRectI(canvas, sx - 3f, sy - 19f, 4f, 7f, "#ca8a04")
            drawRectI(canvas, sx + 2f, sy - 18f, 4f, 6f, "#991b1b")
            drawRectI(canvas, sx + 7f, sy - 19f, 3f, 7f, "#0f766e")
            drawRectI(canvas, sx - 10f, sy - 10f, 6f, 7f, "#a16207")
            drawRectI(canvas, sx - 2f, sy - 10f, 5f, 7f, "#1e3a8a")
            drawRectI(canvas, sx + 4f, sy - 9f, 6f, 6f, "#7f1d1d")
        }
        NodeKind.LORE_LECTERN -> {
            drawEllipseFill(canvas, sx, sy + 2f, 10f, 5f, Color.argb(85, 0, 0, 0))
            // Pedestal stand
            drawRectI(canvas, sx - 7f, sy - 4f, 14f, 5f, "#4a2b13")
            drawRectI(canvas, sx - 3f, sy - 20f, 6f, 17f, "#6b3e1e")
            // Angled desk & open parchment book
            drawRectI(canvas, sx - 10f, sy - 25f, 20f, 7f, "#7c4a24")
            drawRectI(canvas, sx - 8f, sy - 27f, 7f, 6f, "#fef3c7")
            drawRectI(canvas, sx + 1f, sy - 27f, 7f, 6f, "#fde68a")
            drawRectI(canvas, sx - 1f, sy - 27f, 2f, 7f, "#dc2626")
        }
        NodeKind.SUPPLY_CHEST -> {
            drawEllipseFill(canvas, sx, sy + 2f, 12f, 6f, Color.argb(86, 0, 0, 0))
            drawRectI(canvas, sx - 10f, sy - 13f, 20f, 14f, "#7c4a24")
            drawRectI(canvas, sx - 10f, sy - 15f, 20f, 4f, "#9a5b32")
            drawRectI(canvas, sx - 10f, sy - 10f, 20f, 2f, "#64748b")
            drawRectI(canvas, sx - 6f, sy - 14f, 2f, 14f, "#475569")
            drawRectI(canvas, sx + 4f, sy - 14f, 2f, 14f, "#475569")
            drawRectI(canvas, sx - 2f, sy - 11f, 4f, 4f, "#cbd5e1")
        }
        NodeKind.DICE_TABLE -> {
            drawEllipseFill(canvas, sx, sy + 2f, 16f, 7f, Color.argb(90, 0, 0, 0))
            // Sturdy tavern oak table legs & apron
            drawRectI(canvas, sx - 13f, sy - 10f, 3f, 11f, "#452c1d")
            drawRectI(canvas, sx + 10f, sy - 10f, 3f, 11f, "#452c1d")
            drawRectI(canvas, sx - 15f, sy - 16f, 30f, 8f, "#6b4226")
            drawRectI(canvas, sx - 14f, sy - 17f, 28f, 3f, "#8b5a2b")
            // Emerald dice felt mat
            drawRectI(canvas, sx - 10f, sy - 17f, 18f, 4f, "#166534")
            drawRectI(canvas, sx - 9f, sy - 16f, 16f, 2f, "#22c55e")
            // Two ivory dice
            drawRectI(canvas, sx - 6f, sy - 20f, 4f, 4f, "#f8fafc")
            drawRectI(canvas, sx - 5f, sy - 19f, 1.5f, 1.5f, "#0f172a")
            drawRectI(canvas, sx + 0f, sy - 19f, 4f, 4f, "#fef3c7")
            drawRectI(canvas, sx + 1f, sy - 18f, 1.5f, 1.5f, "#0f172a")
            // Brass dice cup & tallow candle holder
            drawRectI(canvas, sx + 7f, sy - 22f, 4f, 6f, "#b45309")
            drawRectI(canvas, sx + 8f, sy - 22f, 2f, 2f, "#fbbf24")
            drawRectI(canvas, sx - 12f, sy - 21f, 3f, 5f, "#e2e8f0")
            drawRectI(canvas, sx - 13f, sy - 17f, 5f, 2f, "#d97706")
        }
        NodeKind.DUNGEON_LEVER -> {
            drawEllipseFill(canvas, sx, sy + 2f, 10f, 5f, Color.argb(90, 0, 0, 0))
            // Carved stone pedestal
            drawRectI(canvas, sx - 8f, sy - 11f, 16f, 12f, "#334155")
            drawRectI(canvas, sx - 7f, sy - 13f, 14f, 4f, "#475569")
            drawRectI(canvas, sx - 6f, sy - 9f, 12f, 2f, "#64748b")
            // Front status rune
            drawRectI(canvas, sx - 2f, sy - 6f, 4f, 4f, if (node.triggered) "#34d399" else "#ef4444")
            // Iron lever slot & arm
            drawRectI(canvas, sx - 4f, sy - 14f, 8f, 3f, "#0f172a")
            if (node.triggered) {
                // Pulled right
                drawRectI(canvas, sx + 1f, sy - 22f, 3f, 9f, "#94a3b8")
                drawRectI(canvas, sx + 3f, sy - 25f, 3f, 5f, "#cbd5e1")
                drawRectI(canvas, sx + 3f, sy - 28f, 5f, 4f, "#fbbf24")
            } else {
                // Upright / tilted left
                drawRectI(canvas, sx - 4f, sy - 22f, 3f, 9f, "#94a3b8")
                drawRectI(canvas, sx - 6f, sy - 25f, 3f, 5f, "#cbd5e1")
                drawRectI(canvas, sx - 8f, sy - 28f, 5f, 4f, "#d97706")
            }
        }
        NodeKind.PRESSURE_PLATE -> {
            // Flat floor rune slab
            drawRectI(canvas, sx - 12f, sy - 6f, 24f, 12f, "#1e293b")
            if (node.triggered) {
                drawRectI(canvas, sx - 10f, sy - 4f, 20f, 8f, "#0f172a")
                drawRectI(canvas, sx - 8f, sy - 3f, 16f, 6f, "#164e63")
                drawRectI(canvas, sx - 5f, sy - 1f, 10f, 2f, "#22d3ee")
                drawRectI(canvas, sx - 1f, sy - 3f, 2f, 6f, "#22d3ee")
            } else {
                drawRectI(canvas, sx - 10f, sy - 7f, 20f, 10f, "#475569")
                drawRectI(canvas, sx - 9f, sy - 8f, 18f, 4f, "#64748b")
                drawRectI(canvas, sx - 5f, sy - 4f, 10f, 2f, "#334155")
                drawRectI(canvas, sx - 1f, sy - 6f, 2f, 6f, "#334155")
            }
        }
        NodeKind.DUNGEON_GATE -> {
            val isBossGate = node.requiresBossId != null
            val pillarCol = if (isBossGate) "#3b2f4a" else "#3f4552"
            val trimCol = if (isBossGate) "#6d4c91" else "#64748b"
            if (node.unlocked) {
                // Open archway threshold + flanking pillars with golden capstones
                drawRectI(canvas, sx - 14f, sy - 3f, 28f, 6f, "#334155")
                drawRectI(canvas, sx - 18f, sy - 28f, 6f, 29f, pillarCol)
                drawRectI(canvas, sx - 19f, sy - 31f, 8f, 4f, trimCol)
                drawRectI(canvas, sx + 12f, sy - 28f, 6f, 29f, pillarCol)
                drawRectI(canvas, sx + 11f, sy - 31f, 8f, 4f, trimCol)
                drawRectI(canvas, sx - 17f, sy - 33f, 4f, 2f, "#fbbf24")
                drawRectI(canvas, sx + 13f, sy - 33f, 4f, 2f, "#fbbf24")
            } else {
                drawEllipseFill(canvas, sx, sy + 2f, 19f, 7f, Color.argb(100, 0, 0, 0))
                // Left & right stone pillars + lintel arch
                drawRectI(canvas, sx - 18f, sy - 32f, 6f, 33f, pillarCol)
                drawRectI(canvas, sx + 12f, sy - 32f, 6f, 33f, pillarCol)
                drawRectI(canvas, sx - 19f, sy - 36f, 38f, 6f, trimCol)
                // Heavy iron portcullis bars
                drawRectI(canvas, sx - 12f, sy - 30f, 24f, 29f, "#0f172a")
                drawRectI(canvas, sx - 10f, sy - 30f, 3f, 29f, "#475569")
                drawRectI(canvas, sx - 4f, sy - 30f, 3f, 29f, "#475569")
                drawRectI(canvas, sx + 2f, sy - 30f, 3f, 29f, "#475569")
                drawRectI(canvas, sx + 8f, sy - 30f, 3f, 29f, "#475569")
                // Iron crossbars
                drawRectI(canvas, sx - 12f, sy - 22f, 24f, 3f, "#64748b")
                drawRectI(canvas, sx - 12f, sy - 11f, 24f, 3f, "#64748b")
                // Center seal emblem
                drawRectI(canvas, sx - 5f, sy - 21f, 10f, 10f, if (isBossGate) "#4c1d95" else "#7c2d12")
                drawRectI(canvas, sx - 3f, sy - 19f, 6f, 6f, if (isBossGate) "#c084fc" else "#f59e0b")
            }
        }
        NodeKind.CRACKED_WALL -> {
            if (node.unlocked) {
                // Shattered masonry rubble along floor margins (passable!)
                drawRectI(canvas, sx - 13f, sy - 3f, 6f, 4f, "#475569")
                drawRectI(canvas, sx - 11f, sy - 5f, 4f, 2f, "#64748b")
                drawRectI(canvas, sx + 8f, sy - 2f, 6f, 4f, "#334155")
                drawRectI(canvas, sx + 10f, sy - 4f, 3f, 2f, "#64748b")
                drawRectI(canvas, sx - 3f, sy + 2f, 5f, 3f, "#475569")
            } else {
                // Dungeon masonry wall block with unmistakable dark fissures
                drawEllipseFill(canvas, sx, sy + 2f, 16f, 7f, Color.argb(95, 0, 0, 0))
                drawRectI(canvas, sx - 15f, sy - 30f, 30f, 31f, "#3f4552")
                drawRectI(canvas, sx - 15f, sy - 33f, 30f, 5f, "#5a6273")
                // Stone brick mortar lines
                drawRectI(canvas, sx - 14f, sy - 21f, 28f, 2f, "#272b35")
                drawRectI(canvas, sx - 14f, sy - 11f, 28f, 2f, "#272b35")
                drawRectI(canvas, sx - 2f, sy - 30f, 2f, 9f, "#272b35")
                drawRectI(canvas, sx + 6f, sy - 20f, 2f, 9f, "#272b35")
                // Jagged dark fracture cracks across front
                drawRectI(canvas, sx - 4f, sy - 27f, 3f, 6f, "#090d16")
                drawRectI(canvas, sx - 2f, sy - 22f, 4f, 6f, "#090d16")
                drawRectI(canvas, sx + 1f, sy - 17f, 3f, 7f, "#090d16")
                drawRectI(canvas, sx - 7f, sy - 18f, 5f, 3f, "#0f172a")
                drawRectI(canvas, sx + 3f, sy - 13f, 5f, 3f, "#0f172a")
                drawRectI(canvas, sx - 1f, sy - 10f, 3f, 7f, "#090d16")
                // Loose gravel chips at base
                drawRectI(canvas, sx - 9f, sy - 1f, 4f, 3f, "#64748b")
                drawRectI(canvas, sx + 5f, sy, 4f, 2f, "#64748b")
            }
        }
        NodeKind.TRAP_SPIKE -> {
            // Iron spike floor plate with 4 dark holes
            drawRectI(canvas, sx - 12f, sy - 6f, 24f, 12f, "#334155")
            drawRectI(canvas, sx - 11f, sy - 5f, 22f, 10f, "#1e293b")
            drawRectI(canvas, sx - 8f, sy - 3f, 4f, 3f, "#090d16")
            drawRectI(canvas, sx + 4f, sy - 3f, 4f, 3f, "#090d16")
            drawRectI(canvas, sx - 8f, sy + 1f, 4f, 3f, "#090d16")
            drawRectI(canvas, sx + 4f, sy + 1f, 4f, 3f, "#090d16")
            // Corner rivets
            drawRectI(canvas, sx - 10f, sy - 4f, 2f, 2f, "#64748b")
            drawRectI(canvas, sx + 8f, sy - 4f, 2f, 2f, "#64748b")
        }
        NodeKind.TRAP_DART -> {
            // Mossy bronze dart nozzle grate
            drawRectI(canvas, sx - 12f, sy - 6f, 24f, 12f, "#44403c")
            drawRectI(canvas, sx - 10f, sy - 5f, 20f, 10f, "#292524")
            drawRectI(canvas, sx - 8f, sy - 4f, 16f, 2f, "#14532d")
            drawRectI(canvas, sx - 7f, sy - 1f, 4f, 3f, "#0c0a09")
            drawRectI(canvas, sx - 2f, sy - 1f, 4f, 3f, "#0c0a09")
            drawRectI(canvas, sx + 3f, sy - 1f, 4f, 3f, "#0c0a09")
        }
        NodeKind.TRAP_FLAME -> {
            // Volcanic iron flame grate
            drawRectI(canvas, sx - 13f, sy - 6f, 26f, 13f, "#292524")
            drawRectI(canvas, sx - 11f, sy - 5f, 22f, 10f, "#0c0a09")
            drawRectI(canvas, sx - 9f, sy - 5f, 2f, 10f, "#57534e")
            drawRectI(canvas, sx - 3f, sy - 5f, 2f, 10f, "#57534e")
            drawRectI(canvas, sx + 3f, sy - 5f, 2f, 10f, "#57534e")
            drawRectI(canvas, sx + 8f, sy - 5f, 2f, 10f, "#57534e")
        }
        NodeKind.REST_BED -> {
            val iid = node.interiorId.orEmpty()
            val (blanketDark, blanketLight) = when {
                iid.contains("woods") -> "#166534" to "#22c55e"
                iid.contains("harbor") || iid.contains("coast") -> "#075985" to "#38bdf8"
                iid.contains("ironcrag") -> "#991b1b" to "#ef4444"
                iid.contains("caldera") -> "#9a3412" to "#f97316"
                iid.contains("ruins") -> "#4c1d95" to "#8b5cf6"
                else -> "#92400e" to "#d97706"
            }
            drawEllipseFill(canvas, sx, sy + 3f, 17f, 8f, Color.argb(90, 0, 0, 0))
            // Timber bed frame & headboard posts
            drawRectI(canvas, sx - 15f, sy - 18f, 4f, 19f, "#4a2b13")
            drawRectI(canvas, sx + 11f, sy - 14f, 4f, 15f, "#4a2b13")
            drawRectI(canvas, sx - 15f, sy - 15f, 30f, 12f, "#6b3e1e")
            // Mattress & linen pillow
            drawRectI(canvas, sx - 13f, sy - 14f, 26f, 9f, "#e2e8f0")
            drawRectI(canvas, sx - 12f, sy - 15f, 8f, 6f, "#f8fafc")
            drawRectI(canvas, sx - 11f, sy - 13f, 6f, 2f, "#cbd5e1")
            // Regional woven blanket
            drawRectI(canvas, sx - 4f, sy - 15f, 17f, 10f, blanketDark)
            drawRectI(canvas, sx - 3f, sy - 15f, 15f, 4f, blanketLight)
            drawRectI(canvas, sx - 4f, sy - 10f, 17f, 2f, "#fde68a")
        }
        NodeKind.CAMP_TENT -> {
            // 2.5D Pitched Waxed Canvas Expedition Tent
            drawEllipseFill(canvas, sx, sy + 4f, 22f, 10f, Color.argb(95, 0, 0, 0))
            // Guy-ropes & timber stakes
            drawRectI(canvas, sx - 21f, sy + 2f, 2f, 5f, "#5c3a21")
            drawRectI(canvas, sx + 19f, sy + 2f, 2f, 5f, "#5c3a21")
            drawRectI(canvas, sx - 19f, sy - 3f, 2f, 6f, "#a8a29e")
            drawRectI(canvas, sx + 17f, sy - 3f, 2f, 6f, "#a8a29e")
            // Back shaded tent flank & timber poles
            drawRectI(canvas, sx - 17f, sy - 12f, 34f, 16f, "#4a4f2d")
            drawRectI(canvas, sx - 15f, sy - 18f, 30f, 9f, "#5f653a")
            drawRectI(canvas, sx - 12f, sy - 23f, 24f, 7f, "#737a47")
            drawRectI(canvas, sx - 9f, sy - 27f, 18f, 5f, "#889155")
            // Sunlit canvas slope highlight & stitched wax seams
            drawRectI(canvas, sx - 13f, sy - 18f, 12f, 14f, "#7d854e")
            drawRectI(canvas, sx - 10f, sy - 24f, 10f, 8f, "#99a363")
            drawRectI(canvas, sx - 1f, sy - 29f, 2f, 32f, "#5c3a21")
            drawRectI(canvas, sx - 9f, sy - 28f, 18f, 3f, "#6b4423")
            // Open triangular flap & dark sheltered interior
            drawRectI(canvas, sx - 7f, sy - 14f, 14f, 18f, "#1c1510")
            drawRectI(canvas, sx - 5f, sy - 19f, 10f, 6f, "#291f17")
            // Rolled wool bedroll & small lantern tucked inside
            drawRectI(canvas, sx - 5f, sy - 4f, 10f, 6f, "#92400e")
            drawRectI(canvas, sx - 4f, sy - 4f, 8f, 3f, "#d97706")
            drawRectI(canvas, sx + 2f, sy - 10f, 3f, 4f, "#fbbf24")
            // Tied-back flap canvas folds
            drawRectI(canvas, sx - 10f, sy - 13f, 3f, 16f, "#a3ad6b")
            drawRectI(canvas, sx + 7f, sy - 13f, 3f, 16f, "#575d35")
            // Hem trim
            drawRectI(canvas, sx - 17f, sy + 2f, 10f, 2f, "#3b3f24")
            drawRectI(canvas, sx + 7f, sy + 2f, 10f, 2f, "#3b3f24")
        }
        NodeKind.DECOR_WELL -> {
            drawEllipseFill(canvas, sx, sy + 2f, 16f, 8f, Color.argb(92, 0, 0, 0))
            // Circular stone well curb & moss accents
            drawRectI(canvas, sx - 13f, sy - 11f, 26f, 12f, "#475569")
            drawRectI(canvas, sx - 11f, sy - 13f, 22f, 11f, "#64748b")
            drawRectI(canvas, sx - 12f, sy - 15f, 24f, 4f, "#94a3b8")
            drawRectI(canvas, sx - 9f, sy - 14f, 18f, 3f, "#0369a1")
            drawRectI(canvas, sx - 6f, sy - 14f, 8f, 2f, "#38bdf8")
            drawRectI(canvas, sx - 10f, sy - 4f, 4f, 3f, "#4d7c0f")
            drawRectI(canvas, sx + 6f, sy - 9f, 3f, 2f, "#4d7c0f")
            // Oak roof posts, crossbar windlass & rope bucket
            drawRectI(canvas, sx - 10f, sy - 32f, 3f, 19f, "#5c3419")
            drawRectI(canvas, sx + 7f, sy - 32f, 3f, 19f, "#5c3419")
            drawRectI(canvas, sx - 10f, sy - 23f, 20f, 2f, "#7c4a24")
            drawRectI(canvas, sx - 1f, sy - 22f, 2f, 7f, "#d6d3d1")
            drawRectI(canvas, sx - 3f, sy - 17f, 6f, 4f, "#92400e")
            // Shingled peaked canopy roof
            drawRectI(canvas, sx - 15f, sy - 35f, 30f, 5f, "#7c2d12")
            drawRectI(canvas, sx - 12f, sy - 40f, 24f, 6f, "#9a3412")
            drawRectI(canvas, sx - 8f, sy - 44f, 16f, 5f, "#c2410c")
            drawRectI(canvas, sx - 3f, sy - 46f, 6f, 3f, "#7c4a24")
        }
        NodeKind.DECOR_FOUNTAIN -> {
            drawEllipseFill(canvas, sx, sy + 3f, 22f, 10f, Color.argb(95, 0, 0, 0))
            // Wide stone octagonal basin
            drawRectI(canvas, sx - 19f, sy - 10f, 38f, 12f, "#475569")
            drawRectI(canvas, sx - 17f, sy - 13f, 34f, 12f, "#64748b")
            drawRectI(canvas, sx - 18f, sy - 14f, 36f, 4f, "#cbd5e1")
            // Sparkling azure water pool
            drawRectI(canvas, sx - 15f, sy - 12f, 30f, 7f, "#0284c7")
            drawRectI(canvas, sx - 12f, sy - 11f, 22f, 4f, "#0ea5e9")
            // Central pedestal, upper chalice bowl & gilded finial
            drawRectI(canvas, sx - 4f, sy - 28f, 8f, 18f, "#64748b")
            drawRectI(canvas, sx - 9f, sy - 27f, 18f, 5f, "#94a3b8")
            drawRectI(canvas, sx - 7f, sy - 28f, 14f, 3f, "#38bdf8")
            drawRectI(canvas, sx - 2f, sy - 36f, 4f, 8f, "#94a3b8")
            drawRectI(canvas, sx - 3f, sy - 39f, 6f, 4f, "#c89b3c")
            drawRectI(canvas, sx - 1f, sy - 41f, 2f, 2f, "#fde047")
        }
        NodeKind.DECOR_SIGNPOST -> {
            drawEllipseFill(canvas, sx, sy + 2f, 9f, 4.5f, Color.argb(80, 0, 0, 0))
            drawRectI(canvas, sx - 5f, sy - 4f, 10f, 5f, "#57534e")
            drawRectI(canvas, sx - 2f, sy - 32f, 4f, 29f, "#5c3419")
            drawRectI(canvas, sx - 1f, sy - 32f, 2f, 28f, "#7c4a24")
            // Upper board pointing right
            drawRectI(canvas, sx - 4f, sy - 29f, 17f, 6f, "#92400e")
            drawRectI(canvas, sx + 12f, sy - 28f, 3f, 4f, "#92400e")
            drawRectI(canvas, sx - 2f, sy - 27f, 11f, 2f, "#fef3c7")
            // Lower board pointing left
            drawRectI(canvas, sx - 13f, sy - 21f, 17f, 6f, "#b45309")
            drawRectI(canvas, sx - 15f, sy - 20f, 3f, 4f, "#b45309")
            drawRectI(canvas, sx - 10f, sy - 19f, 11f, 2f, "#fef3c7")
        }
        NodeKind.DECOR_FLOWERBED -> {
            val seed = ((node.x * 7 + node.y * 13).roundToInt()).let { if (it < 0) -it else it }
            drawEllipseFill(canvas, sx, sy, 13f, 6.5f, parseHexColor("#1f3b22"))
            drawRectI(canvas, sx - 10f, sy - 4f, 20f, 6f, "#2d5a32")
            drawRectI(canvas, sx - 8f, sy - 6f, 4f, 3f, "#4ade80")
            drawRectI(canvas, sx + 4f, sy - 5f, 4f, 3f, "#4ade80")
            val c1 = arrayOf("#f43f5e", "#facc15", "#38bdf8", "#e879f9")[seed % 4]
            val c2 = arrayOf("#fbbf24", "#fb7185", "#c084fc", "#fef08a")[(seed + 1) % 4]
            drawRectI(canvas, sx - 8f, sy - 6f, 3f, 3f, c1)
            drawRectI(canvas, sx - 2f, sy - 7f, 3f, 3f, c2)
            drawRectI(canvas, sx + 5f, sy - 6f, 3f, 3f, c1)
            drawRectI(canvas, sx - 5f, sy - 2f, 3f, 3f, c2)
            drawRectI(canvas, sx + 2f, sy - 1f, 3f, 3f, c1)
        }
        NodeKind.DECOR_PLANTER -> {
            drawEllipseFill(canvas, sx, sy + 2f, 14f, 6f, Color.argb(86, 0, 0, 0))
            // Stone brick raised box
            drawRectI(canvas, sx - 12f, sy - 10f, 24f, 11f, "#475569")
            drawRectI(canvas, sx - 11f, sy - 12f, 22f, 5f, "#64748b")
            drawRectI(canvas, sx - 12f, sy - 13f, 24f, 2f, "#94a3b8")
            drawRectI(canvas, sx - 9f, sy - 13f, 18f, 3f, "#452c1d")
            // Overflowing greenery & blossoms
            drawRectI(canvas, sx - 10f, sy - 17f, 20f, 6f, "#15803d")
            drawRectI(canvas, sx - 8f, sy - 19f, 16f, 4f, "#22c55e")
            drawRectI(canvas, sx - 7f, sy - 20f, 4f, 3f, "#fbbf24")
            drawRectI(canvas, sx - 1f, sy - 21f, 4f, 4f, "#ef4444")
            drawRectI(canvas, sx + 5f, sy - 19f, 4f, 3f, "#60a5fa")
        }
        NodeKind.DECOR_HEDGE -> {
            drawEllipseFill(canvas, sx, sy + 2f, 15f, 7f, Color.argb(88, 0, 0, 0))
            drawRectI(canvas, sx - 13f, sy - 16f, 26f, 17f, "#14532d")
            drawRectI(canvas, sx - 12f, sy - 20f, 24f, 15f, "#166534")
            drawRectI(canvas, sx - 10f, sy - 22f, 20f, 7f, "#22c55e")
            drawRectI(canvas, sx - 7f, sy - 23f, 12f, 3f, "#4ade80")
            drawRectI(canvas, sx - 7f, sy - 15f, 3f, 2f, "#fde047")
            drawRectI(canvas, sx + 4f, sy - 18f, 3f, 2f, "#fda4af")
        }
        NodeKind.DECOR_SHADE_TREE, NodeKind.DECOR_BLOSSOM_TREE -> {
            val sprite = getOrnamentalTreeSprite(node.kind)
            canvas.drawBitmap(sprite, (sx - 22f).roundToInt().toFloat(), (sy - 65f).roundToInt().toFloat(), PixelPaints.bitmap)
        }
        NodeKind.DECOR_BANNER -> {
            drawEllipseFill(canvas, sx, sy + 2f, 9f, 4.5f, Color.argb(82, 0, 0, 0))
            val (clothMain, clothTrim) = when (node.biome) {
                BiomeId.WOODS -> "#15803d" to "#fbbf24"
                BiomeId.IRONCRAG -> "#1d4ed8" to "#cbd5e1"
                BiomeId.COAST -> "#0284c7" to "#fef3c7"
                BiomeId.CALDERA -> "#c2410c" to "#fde047"
                BiomeId.RUINS -> "#6d28d9" to "#e2e8f0"
                else -> "#991b1b" to "#c89b3c"
            }
            // Stone plinth & tall iron-bound timber standard
            drawRectI(canvas, sx - 5f, sy - 4f, 10f, 5f, "#475569")
            drawRectI(canvas, sx - 2f, sy - 44f, 4f, 41f, "#334155")
            drawRectI(canvas, sx - 1f, sy - 47f, 2f, 4f, "#fbbf24")
            drawRectI(canvas, sx - 9f, sy - 41f, 18f, 3f, "#7c4a24")
            // Draped heraldic banner cloth with gold emblem
            drawRectI(canvas, sx - 7f, sy - 38f, 14f, 22f, clothMain)
            drawRectI(canvas, sx - 7f, sy - 16f, 5f, 4f, clothMain)
            drawRectI(canvas, sx + 2f, sy - 16f, 5f, 4f, clothMain)
            drawRectI(canvas, sx - 7f, sy - 38f, 14f, 2f, clothTrim)
            drawRectI(canvas, sx - 3f, sy - 31f, 6f, 6f, clothTrim)
        }
        NodeKind.DECOR_BENCH -> {
            drawEllipseFill(canvas, sx, sy + 2f, 15f, 6f, Color.argb(84, 0, 0, 0))
            // Wrought iron legs & timber bench slats
            drawRectI(canvas, sx - 12f, sy - 8f, 3f, 9f, "#272a33")
            drawRectI(canvas, sx + 9f, sy - 8f, 3f, 9f, "#272a33")
            drawRectI(canvas, sx - 14f, sy - 10f, 28f, 5f, "#6b3e1e")
            drawRectI(canvas, sx - 13f, sy - 11f, 26f, 3f, "#9a5b32")
            drawRectI(canvas, sx - 12f, sy - 19f, 3f, 9f, "#452c1d")
            drawRectI(canvas, sx + 9f, sy - 19f, 3f, 9f, "#452c1d")
            drawRectI(canvas, sx - 14f, sy - 18f, 28f, 5f, "#7c4a24")
            drawRectI(canvas, sx - 13f, sy - 19f, 26f, 2f, "#b45309")
        }
        NodeKind.DECOR_BARRELS -> {
            drawEllipseFill(canvas, sx, sy + 2f, 16f, 7f, Color.argb(88, 0, 0, 0))
            // Rear barrel
            drawRectI(canvas, sx - 12f, sy - 19f, 12f, 16f, "#6b3e1e")
            drawRectI(canvas, sx - 11f, sy - 20f, 10f, 3f, "#9a5b32")
            drawRectI(canvas, sx - 12f, sy - 15f, 12f, 2f, "#334155")
            drawRectI(canvas, sx - 12f, sy - 8f, 12f, 2f, "#334155")
            // Front barrel
            drawRectI(canvas, sx - 2f, sy - 15f, 12f, 16f, "#7c4a24")
            drawRectI(canvas, sx - 1f, sy - 16f, 10f, 3f, "#b45309")
            drawRectI(canvas, sx - 2f, sy - 11f, 12f, 2f, "#475569")
            drawRectI(canvas, sx - 2f, sy - 4f, 12f, 2f, "#475569")
            // Side supply crate
            drawRectI(canvas, sx + 6f, sy - 10f, 9f, 10f, "#854d0e")
            drawRectI(canvas, sx + 7f, sy - 11f, 7f, 2f, "#ca8a04")
        }
        NodeKind.RIFT_OBELISK -> {
            drawEllipseFill(canvas, sx, sy + 3f, 18f, 8f, Color.argb(104, 15, 23, 42))
            // Stepped dark basalt dais
            drawRectI(canvas, sx - 15f, sy - 5f, 30f, 7f, "#1e293b")
            drawRectI(canvas, sx - 13f, sy - 8f, 26f, 5f, "#334155")
            drawRectI(canvas, sx - 10f, sy - 10f, 20f, 3f, "#475569")
            // Tall obsidian monolith spire
            drawRectI(canvas, sx - 7f, sy - 38f, 14f, 30f, "#0f172a")
            drawRectI(canvas, sx - 6f, sy - 38f, 7f, 29f, "#1e1b4b")
            drawRectI(canvas, sx - 5f, sy - 43f, 10f, 6f, "#312e81")
            // Carved violet/cyan rune channels & silver cradle
            drawRectI(canvas, sx - 2f, sy - 34f, 4f, 21f, "#581c87")
            drawRectI(canvas, sx - 1f, sy - 32f, 2f, 17f, "#a855f7")
            drawRectI(canvas, sx - 6f, sy - 45f, 3f, 4f, "#94a3b8")
            drawRectI(canvas, sx + 3f, sy - 45f, 3f, 4f, "#94a3b8")
        }
        NodeKind.ARENA_TOTEM -> {
            drawEllipseFill(canvas, sx, sy + 3f, 16f, 7f, Color.argb(95, 0, 0, 0))
            // Sandstone & iron pedestal
            drawRectI(canvas, sx - 13f, sy - 7f, 26f, 9f, "#57534e")
            drawRectI(canvas, sx - 11f, sy - 10f, 22f, 5f, "#78716c")
            drawRectI(canvas, sx - 9f, sy - 12f, 18f, 3f, "#a8a29e")
            // Twin crossed steel halberd shafts
            drawRectI(canvas, sx - 9f, sy - 41f, 3f, 32f, "#475569")
            drawRectI(canvas, sx + 6f, sy - 41f, 3f, 32f, "#475569")
            drawRectI(canvas, sx - 11f, sy - 44f, 5f, 6f, "#cbd5e1")
            drawRectI(canvas, sx + 6f, sy - 44f, 5f, 6f, "#cbd5e1")
            // Crimson & gold tournament pennant + central iron brazier
            drawRectI(canvas, sx - 6f, sy - 36f, 12f, 15f, "#991b1b")
            drawRectI(canvas, sx - 6f, sy - 36f, 12f, 2f, "#fbbf24")
            drawRectI(canvas, sx - 2f, sy - 31f, 4f, 5f, "#fbbf24")
            drawRectI(canvas, sx - 7f, sy - 23f, 14f, 6f, "#1e293b")
            drawRectI(canvas, sx - 5f, sy - 25f, 10f, 3f, "#475569")
        }
        NodeKind.FESTIVAL_SHRINE -> {
            val (canopyMain, canopyLight, trimHex) = when (PixelRenderState.currentSeason) {
                Season.SPRING -> Triple("#db2777", "#f472b6", "#86efac")
                Season.SUMMER -> Triple("#d97706", "#fbbf24", "#dc2626")
                Season.AUTUMN -> Triple("#c2410c", "#fb923c", "#facc15")
                Season.WINTER -> Triple("#0284c7", "#38bdf8", "#e2e8f0")
            }
            drawEllipseFill(canvas, sx, sy + 4f, 22f, 10f, Color.argb(95, 0, 0, 0))
            // Timber festival stage & 4 carved pillars
            drawRectI(canvas, sx - 18f, sy - 7f, 36f, 9f, "#5c3419")
            drawRectI(canvas, sx - 16f, sy - 9f, 32f, 4f, "#854d0e")
            drawRectI(canvas, sx - 14f, sy - 32f, 3f, 24f, "#6b3e1e")
            drawRectI(canvas, sx + 11f, sy - 32f, 3f, 24f, "#6b3e1e")
            drawRectI(canvas, sx - 7f, sy - 28f, 2f, 20f, "#452c1d")
            drawRectI(canvas, sx + 5f, sy - 28f, 2f, 20f, "#452c1d")
            // Central seasonal altar & offering bowl
            drawRectI(canvas, sx - 6f, sy - 16f, 12f, 8f, "#475569")
            drawRectI(canvas, sx - 4f, sy - 18f, 8f, 3f, trimHex)
            // Draped canopy & seasonal garlands
            drawRectI(canvas, sx - 19f, sy - 35f, 38f, 6f, canopyMain)
            drawRectI(canvas, sx - 15f, sy - 40f, 30f, 6f, canopyLight)
            drawRectI(canvas, sx - 9f, sy - 44f, 18f, 5f, canopyMain)
            drawRectI(canvas, sx - 18f, sy - 30f, 36f, 3f, trimHex)
            drawRectI(canvas, sx - 2f, sy - 47f, 4f, 4f, "#fbbf24")
        }
        NodeKind.HOMESTEAD_DEED_SIGN -> {
            drawEllipseFill(canvas, sx, sy + 2f, 11f, 5f, Color.argb(82, 0, 0, 0))
            drawRectI(canvas, sx - 5f, sy - 3f, 10f, 4f, "#57534e")
            drawRectI(canvas, sx - 2f, sy - 26f, 4f, 24f, "#5c3419")
            // Pinned blueprint board with oak shingle hood
            drawRectI(canvas, sx - 11f, sy - 29f, 22f, 13f, "#7c4a24")
            drawRectI(canvas, sx - 9f, sy - 27f, 18f, 9f, "#fef3c7")
            drawRectI(canvas, sx - 7f, sy - 25f, 8f, 5f, "#2563eb")
            drawRectI(canvas, sx + 2f, sy - 25f, 5f, 2f, "#92400e")
            drawRectI(canvas, sx + 2f, sy - 21f, 5f, 2f, "#92400e")
            drawRectI(canvas, sx - 12f, sy - 32f, 24f, 4f, "#452c1d")
            drawRectI(canvas, sx + 10f, sy - 28f, 3f, 5f, "#c89b3c")
        }
        NodeKind.HOMESTEAD_TROPHY_RACK -> {
            drawEllipseFill(canvas, sx, sy + 2f, 17f, 6.5f, Color.argb(90, 0, 0, 0))
            // Carved oak display rack & crimson velvet backing
            drawRectI(canvas, sx - 16f, sy - 32f, 32f, 32f, "#452c1d")
            drawRectI(canvas, sx - 14f, sy - 30f, 28f, 26f, "#6b3e1e")
            drawRectI(canvas, sx - 12f, sy - 28f, 24f, 20f, "#7f1d1d")
            drawRectI(canvas, sx - 16f, sy - 33f, 32f, 3f, "#c89b3c")
            // 3 mounted boss trophy plaques across rack
            drawRectI(canvas, sx - 10f, sy - 24f, 5f, 6f, "#fde68a")
            drawRectI(canvas, sx - 2f, sy - 25f, 5f, 7f, "#38bdf8")
            drawRectI(canvas, sx + 6f, sy - 24f, 5f, 6f, "#f97316")
            drawRectI(canvas, sx - 13f, sy - 11f, 26f, 3f, "#92400e")
        }
        NodeKind.CARAVAN_WAGON -> {
            drawEllipseFill(canvas, sx, sy + 4f, 22f, 9f, Color.argb(98, 0, 0, 0))
            // Rear & front spoked timber wheels
            drawRectI(canvas, sx - 15f, sy - 9f, 9f, 10f, "#334155")
            drawRectI(canvas, sx - 13f, sy - 7f, 5f, 6f, "#7c4a24")
            drawRectI(canvas, sx + 6f, sy - 7f, 9f, 10f, "#334155")
            drawRectI(canvas, sx + 8f, sy - 5f, 5f, 6f, "#7c4a24")
            // Slatted wagon bed & tongue shaft
            drawRectI(canvas, sx - 18f, sy - 16f, 34f, 9f, "#6b3e1e")
            drawRectI(canvas, sx - 17f, sy - 15f, 32f, 3f, "#92400e")
            drawRectI(canvas, sx + 15f, sy - 11f, 7f, 2f, "#5c3419")
            // Curved cream-linen hooped canvas cover
            drawRectI(canvas, sx - 16f, sy - 28f, 30f, 13f, "#d6ccb4")
            drawRectI(canvas, sx - 14f, sy - 33f, 26f, 6f, "#e7dec8")
            drawRectI(canvas, sx - 9f, sy - 35f, 16f, 3f, "#f5efe0")
            drawRectI(canvas, sx - 8f, sy - 32f, 2f, 16f, "#a89c84")
            drawRectI(canvas, sx + 4f, sy - 32f, 2f, 16f, "#a89c84")
            // Hanging front lantern bracket
            drawRectI(canvas, sx + 13f, sy - 24f, 3f, 3f, "#334155")
        }
            else -> drawInteriorDecorStatic(canvas, node, sx, sy, nightLit)
        }
    }
}

fun drawWorldNodeDynamic(
    canvas: Canvas,
    node: WorldNode,
    sx: Float,
    sy: Float,
    time: Float,
    darkness: Float = 0f,
    worldTimeSec: Double = time.toDouble(),
) {
    if (node.respawnTimer > 0.0) return

    when {
        node.kind.isOre() -> {
            if (sin(time * 4f + node.x.toFloat()) > 0.4f) {
                drawRectI(canvas, sx + 3f, sy - 15f, 2f, 2f, "#ffffff")
            }
        }
        node.kind == NodeKind.ANVIL_FORGE -> {
            val flicker = if (sin(time * 10f) > 0f) "#f59e0b" else "#ef4444"
            drawRectI(canvas, sx - 15f, sy - 22f, 10f, 8f, flicker)
        }
        node.kind == NodeKind.SHRINE -> {
            if (node.id.startsWith("lore_shrine_")) {
                val discovered = node.id in PixelRenderState.resolvedLoreShrines
                if (discovered) {
                    val calm = 0.55f + 0.15f * sin(time * 1.8f + node.x.toFloat())
                    val teal = argbWithAlpha(parseHexColor("#2dd4bf"), calm)
                    drawRectColorI(canvas, sx - 4f, sy - 24f, 8f, 3f, teal)
                    drawRectColorI(canvas, sx - 2f, sy - 19f, 4f, 7f, teal)
                    drawRectColorI(canvas, sx - 3f, sy - 35f, 6f, 2f, teal)
                } else {
                    val pulse = 0.55f + 0.45f * sin(time * 4.2f + node.x.toFloat())
                    val goldCol = argbWithAlpha(parseHexColor("#fbbf24"), pulse)
                    val arcaneCol = argbWithAlpha(parseHexColor("#c084fc"), 0.5f + 0.5f * cos(time * 4.2f))
                    drawRectColorI(canvas, sx - 5f, sy - 24f, 10f, 3f, goldCol)
                    drawRectColorI(canvas, sx - 2f, sy - 20f, 4f, 9f, arcaneCol)
                    drawRectColorI(canvas, sx - 5f, sy - 14f, 10f, 2f, goldCol)
                    val hoverY = sin(time * 3.5f + node.y.toFloat()) * 2.5f
                    drawRectColorI(canvas, sx - 2f, sy - 43f + hoverY, 4f, 4f, goldCol)
                }
            } else {
                val pulse = 0.6f + 0.4f * sin(time * 3f)
                drawRectColorI(canvas, sx - 5f, sy - 24f, 10f, 14f, argbWithAlpha(parseHexColor("#60a5fa"), pulse))
            }
        }
        node.kind == NodeKind.TREASURE_CHEST || node.kind == NodeKind.BANK_CHEST -> {
            if (node.relicLootId != null) {
                val pulse = 0.65f + 0.35f * sin(time * 5.2f)
                drawRectColorI(canvas, sx - 3f, sy - 21f, 6f, 3f, argbWithAlpha(parseHexColor("#fde047"), pulse))
                if (sin(time * 6f + node.x.toFloat()) > 0.2f) {
                    drawRectI(canvas, sx + 5f, sy - 20f, 3f, 3f, "#7dd3fc")
                }
            } else if (sin(time * 4f + node.x.toFloat()) > 0.5f) {
                drawRectI(
                    canvas,
                    sx + 4f,
                    sy - 17f,
                    2f,
                    2f,
                    if (node.kind == NodeKind.BANK_CHEST) "#fde68a" else "#fef08a",
                )
            }
        }
        node.kind == NodeKind.BOUNTY_BOARD -> {
            if (sin(time * 3.5f) > 0.2f) {
                drawRectI(canvas, sx - 1f, sy - 33f, 2f, 2f, "#fbbf24")
            }
        }
        node.kind == NodeKind.WAYSTONE -> {
            val pulse = 0.55f + 0.45f * sin(time * 2.8f + node.x.toFloat())
            drawRectColorI(canvas, sx - 2f, sy - 26f, 4f, 16f, argbWithAlpha(parseHexColor("#34d399"), pulse))
        }
        node.kind == NodeKind.LANTERN && (darkness > 0.08f || node.interiorId != null) -> {
            val flicker = sin(time * 11f + node.x.toFloat() * 1.7f + node.y.toFloat()) * 1.5f
            drawRectI(canvas, sx - 4f, sy - 34f, 8f, 6f, "#ef4444")
            drawRectI(canvas, sx - 3f, sy - 36f - flicker * 0.4f, 6f, 6f, "#f59e0b")
            drawRectI(canvas, sx - 1.5f, sy - 35f - flicker * 0.6f, 3f, 4f, "#fde047")
        }
        node.kind == NodeKind.CAMPFIRE -> {
            val flicker = sin(time * 13f + node.x.toFloat()) * 1.6f
            drawRectI(canvas, sx - 6f, sy - 12f, 8f, 6f, "#ef4444")
            drawRectI(canvas, sx - 5f, sy - 15f - flicker * 0.4f, 6f, 6f, "#f59e0b")
            drawRectI(canvas, sx - 3f, sy - 14f - flicker * 0.7f, 3f, 4f, "#fde047")
        }
        node.kind == NodeKind.COOKING_HEARTH -> {
            val flicker = sin(time * 12f + node.x.toFloat()) * 1.4f
            drawRectI(canvas, sx - 7f, sy - 7f, 14f, 5f, "#ef4444")
            drawRectI(canvas, sx - 5f, sy - 9f - flicker * 0.3f, 10f, 4f, "#f59e0b")
            drawRectI(canvas, sx - 2f, sy - 8f - flicker * 0.5f, 4f, 3f, "#fde047")
            val steamY = ((time * 9f) % 8f).roundToInt().toFloat()
            drawRectColorI(canvas, sx - 2f, sy - 15f - steamY, 3f, 3f, Color.argb(120, 226, 232, 240))
        }
        node.kind == NodeKind.ALCHEMY_TABLE -> {
            val pulse = 0.5f + 0.5f * sin(time * 4.5f + node.x.toFloat())
            drawRectColorI(canvas, sx - 1f, sy - 28f, 3f, 3f, argbWithAlpha(parseHexColor("#c084fc"), pulse))
            if (sin(time * 6f) > 0.3f) {
                drawRectI(canvas, sx - 8f, sy - 26f, 2f, 2f, "#7dd3fc")
            }
        }
        node.kind == NodeKind.WATER_BASIN -> {
            if (sin(time * 3.8f + node.y.toFloat()) > 0.25f) {
                drawRectI(canvas, sx - 4f, sy - 15f, 3f, 2f, "#e0f2fe")
            }
        }
        node.kind == NodeKind.LORE_LECTERN -> {
            val pulse = 0.65f + 0.35f * sin(time * 8f)
            drawRectColorI(canvas, sx + 6f, sy - 29f, 3f, 3f, argbWithAlpha(parseHexColor("#fde047"), pulse))
        }
        node.kind == NodeKind.SUPPLY_CHEST -> {
            if (sin(time * 3.5f + node.x.toFloat()) > 0.55f) {
                drawRectI(canvas, sx + 3f, sy - 16f, 2f, 2f, "#e2e8f0")
            }
        }
        node.kind == NodeKind.DICE_TABLE -> {
            val flicker = sin(time * 12f + node.x.toFloat()) * 1.1f
            drawRectI(canvas, sx - 12f, sy - 25f - flicker * 0.4f, 3f, 4f, "#f59e0b")
            drawRectI(canvas, sx - 11.5f, sy - 26f - flicker * 0.6f, 2f, 2.5f, "#fef08a")
            if (sin(time * 4.5f + node.y.toFloat()) > 0.55f) {
                drawRectI(canvas, sx - 5f, sy - 21f, 2f, 2f, "#ffffff")
            }
        }
        node.kind == NodeKind.DUNGEON_LEVER -> {
            val pulse = 0.55f + 0.45f * sin(time * 6f + node.x.toFloat())
            val col = if (node.triggered) "#34d399" else "#fbbf24"
            val px = if (node.triggered) sx + 4f else sx - 7f
            drawRectColorI(canvas, px, sy - 30f, 3f, 3f, argbWithAlpha(parseHexColor(col), pulse))
        }
        node.kind == NodeKind.PRESSURE_PLATE -> {
            val pulse = 0.55f + 0.45f * sin(time * 5.5f)
            if (node.triggered) {
                drawRectColorI(canvas, sx - 6f, sy - 2f, 12f, 4f, argbWithAlpha(parseHexColor("#67e8f9"), pulse))
            } else if (sin(time * 3.2f) > 0.3f) {
                drawRectI(canvas, sx - 2f, sy - 5f, 4f, 2f, "#94a3b8")
            }
        }
        node.kind == NodeKind.DUNGEON_GATE -> {
            val pulse = 0.6f + 0.4f * sin(time * 5.5f)
            if (node.unlocked) {
                val flk = sin(time * 12f + node.x.toFloat()) * 1.2f
                drawRectI(canvas, sx - 17f, sy - 38f - flk * 0.4f, 4f, 5f, "#f59e0b")
                drawRectI(canvas, sx - 16f, sy - 39f - flk * 0.6f, 2f, 3f, "#fef08a")
                drawRectI(canvas, sx + 13f, sy - 38f - flk * 0.4f, 4f, 5f, "#f59e0b")
                drawRectI(canvas, sx + 14f, sy - 39f - flk * 0.6f, 2f, 3f, "#fef08a")
            } else {
                val sigilCol = if (node.requiresBossId != null) "#e879f9" else "#fbbf24"
                drawRectColorI(canvas, sx - 3f, sy - 19f, 6f, 6f, argbWithAlpha(parseHexColor(sigilCol), pulse))
            }
        }
        node.kind == NodeKind.CRACKED_WALL && !node.unlocked -> {
            if (sin(time * 2.6f + node.x.toFloat() * 1.3f) > 0.65f) {
                drawRectI(canvas, sx - 1f, sy - 20f, 2f, 4f, "#fef08a")
                drawRectI(canvas, sx + 2f, sy - 14f, 2f, 2f, "#e2e8f0")
            }
        }
        node.kind == NodeKind.TRAP_SPIKE -> {
            when (getTrapPhase(node, worldTimeSec)) {
                TrapPhase.IDLE -> Unit
                TrapPhase.TELEGRAPH -> {
                    val blink = 0.55f + 0.45f * sin(time * 22f)
                    drawRectColorI(canvas, sx - 12f, sy - 6f, 24f, 2f, argbWithAlpha(parseHexColor("#f59e0b"), blink))
                    drawRectColorI(canvas, sx - 12f, sy + 4f, 24f, 2f, argbWithAlpha(parseHexColor("#f59e0b"), blink))
                    // Glinting tips emerging
                    drawRectI(canvas, sx - 7f, sy - 6f, 2f, 4f, "#e2e8f0")
                    drawRectI(canvas, sx + 5f, sy - 6f, 2f, 4f, "#e2e8f0")
                    drawRectI(canvas, sx - 7f, sy - 2f, 2f, 4f, "#e2e8f0")
                    drawRectI(canvas, sx + 5f, sy - 2f, 2f, 4f, "#e2e8f0")
                }
                TrapPhase.ACTIVE -> {
                    val offsets = arrayOf(-7f to -2f, 5f to -2f, -7f to 2f, 5f to 2f)
                    for ((ox, oy) in offsets) {
                        drawRectI(canvas, sx + ox - 1f, sy + oy - 13f, 4f, 13f, "#94a3b8")
                        drawRectI(canvas, sx + ox, sy + oy - 16f, 2f, 14f, "#f1f5f9")
                        drawRectI(canvas, sx + ox, sy + oy - 17f, 2f, 3f, "#dc2626")
                    }
                }
            }
        }
        node.kind == NodeKind.TRAP_DART -> {
            when (getTrapPhase(node, worldTimeSec)) {
                TrapPhase.IDLE -> Unit
                TrapPhase.TELEGRAPH -> {
                    val blink = 0.55f + 0.45f * sin(time * 20f)
                    drawRectColorI(canvas, sx - 8f, sy - 2f, 16f, 4f, argbWithAlpha(parseHexColor("#84cc16"), blink))
                    drawRectI(canvas, sx - 6f, sy - 1f, 2f, 2f, "#bef264")
                    drawRectI(canvas, sx - 1f, sy - 1f, 2f, 2f, "#bef264")
                    drawRectI(canvas, sx + 4f, sy - 1f, 2f, 2f, "#bef264")
                }
                TrapPhase.ACTIVE -> {
                    val shift = ((time * 32f) % 14f).roundToInt().toFloat()
                    drawRectColorI(canvas, sx - 11f, sy - 12f, 22f, 12f, Color.argb(125, 34, 197, 94))
                    drawRectI(canvas, sx - 7f, sy - 5f - shift, 2f, 7f, "#bef264")
                    drawRectI(canvas, sx - 1f, sy - 8f - (shift * 0.7f), 2f, 8f, "#4ade80")
                    drawRectI(canvas, sx + 5f, sy - 4f - shift, 2f, 7f, "#bef264")
                }
            }
        }
        node.kind == NodeKind.TRAP_FLAME -> {
            when (getTrapPhase(node, worldTimeSec)) {
                TrapPhase.IDLE -> {
                    drawRectColorI(canvas, sx - 8f, sy - 2f, 16f, 4f, Color.argb(90, 153, 27, 27))
                }
                TrapPhase.TELEGRAPH -> {
                    val blink = 0.65f + 0.35f * sin(time * 24f)
                    drawRectColorI(canvas, sx - 10f, sy - 4f, 20f, 8f, argbWithAlpha(parseHexColor("#ea580c"), blink))
                    drawRectColorI(canvas, sx - 7f, sy - 3f, 14f, 5f, argbWithAlpha(parseHexColor("#fbbf24"), blink))
                    val sparkY = ((time * 18f) % 10f).roundToInt().toFloat()
                    drawRectI(canvas, sx - 4f, sy - 6f - sparkY, 2f, 2f, "#fef08a")
                    drawRectI(canvas, sx + 3f, sy - 4f - sparkY * 0.8f, 2f, 2f, "#fb923c")
                }
                TrapPhase.ACTIVE -> {
                    val flk = sin(time * 22f + node.x.toFloat()) * 2.5f
                    drawRectI(canvas, sx - 10f, sy - 16f, 20f, 16f, "#dc2626")
                    drawRectI(canvas, sx - 8f, sy - 22f - flk * 0.4f, 16f, 18f, "#f97316")
                    drawRectI(canvas, sx - 5f, sy - 25f - flk * 0.6f, 10f, 16f, "#facc15")
                    drawRectI(canvas, sx - 2f, sy - 20f - flk * 0.5f, 4f, 11f, "#fef9c3")
                }
            }
        }
        node.kind == NodeKind.CAMP_TENT -> {
            val flk = 0.65f + 0.35f * sin(time * 9.5f + node.x.toFloat())
            drawRectColorI(canvas, sx + 1f, sy - 11f, 5f, 5f, argbWithAlpha(parseHexColor("#fbbf24"), flk))
            drawRectColorI(canvas, sx + 2f, sy - 10f, 3f, 3f, argbWithAlpha(parseHexColor("#fef08a"), flk))
        }
        node.kind == NodeKind.DECOR_FOUNTAIN -> {
            val spray = ((time * 16f) % 8f).roundToInt().toFloat()
            drawRectI(canvas, sx - 2f, sy - 44f - spray * 0.4f, 4f, 5f, "#7dd3fc")
            drawRectI(canvas, sx - 1f, sy - 47f - spray * 0.5f, 2f, 4f, "#e0f2fe")
            val arc = ((time * 12f) % 6f).roundToInt().toFloat()
            drawRectColorI(canvas, sx - 9f, sy - 24f + arc, 2f, 3f, Color.argb(180, 125, 211, 252))
            drawRectColorI(canvas, sx + 7f, sy - 23f + arc, 2f, 3f, Color.argb(180, 125, 211, 252))
            if (sin(time * 4.2f + node.x.toFloat()) > 0.1f) {
                drawRectI(canvas, sx - 11f, sy - 9f, 5f, 2f, "#e0f2fe")
                drawRectI(canvas, sx + 6f, sy - 11f, 4f, 2f, "#bae6fd")
            }
        }
        node.kind == NodeKind.DECOR_BLOSSOM_TREE -> {
            val phase = node.x.toFloat() * 1.7f + node.y.toFloat()
            val fall1 = (time * 8f + phase * 3f) % 24f
            val fall2 = (time * 6.5f + phase * 5f + 11f) % 24f
            val sway1 = sin(time * 2.2f + phase) * 3f
            val sway2 = cos(time * 1.9f + phase) * 3f
            drawRectColorI(canvas, sx - 7f + sway1, sy - 38f + fall1, 2f, 2f, Color.argb(185, 251, 207, 232))
            drawRectColorI(canvas, sx + 6f + sway2, sy - 34f + fall2, 2f, 2f, Color.argb(165, 249, 168, 212))
        }
        node.kind == NodeKind.DECOR_BANNER -> {
            val sway = if (sin(time * 3.8f + node.x.toFloat()) > 0f) 1f else -1f
            val clothCol = when (node.biome) {
                BiomeId.WOODS -> "#16a34a"
                BiomeId.IRONCRAG -> "#2563eb"
                BiomeId.COAST -> "#0ea5e9"
                BiomeId.CALDERA -> "#ea580c"
                BiomeId.RUINS -> "#7c3aed"
                else -> "#b91c1c"
            }
            drawRectI(canvas, sx - 6f + sway, sy - 14f, 3f, 3f, clothCol)
            drawRectI(canvas, sx + 3f + sway, sy - 14f, 3f, 3f, clothCol)
        }
        node.kind == NodeKind.DECOR_FLOWERBED -> {
            val phase = node.x.toFloat() * 2.3f + node.y.toFloat()
            if (sin(time * 2.4f + phase) > 0.35f) {
                val fx = sx + sin(time * 3.5f + phase) * 5f
                val fy = sy - 8f + cos(time * 4.2f + phase) * 2f
                drawRectI(canvas, fx, fy, 2f, 2f, "#fef08a")
            }
        }
        node.kind == NodeKind.RIFT_OBELISK -> {
            val pulse = 0.55f + 0.45f * sin(time * 4.5f + node.x.toFloat())
            val hoverY = sin(time * 3.1f + node.y.toFloat()) * 3f
            val violet = argbWithAlpha(parseHexColor("#c084fc"), pulse)
            val cyan = argbWithAlpha(parseHexColor("#38bdf8"), 0.5f + 0.5f * cos(time * 3.8f))
            // Glowing rune strip
            drawRectColorI(canvas, sx - 1f, sy - 32f, 2f, 17f, violet)
            // Levitating Astral Prism at apex
            drawRectColorI(canvas, sx - 3f, sy - 54f + hoverY, 6f, 8f, cyan)
            drawRectColorI(canvas, sx - 1f, sy - 56f + hoverY, 2f, 12f, argbWithAlpha(Color.WHITE, pulse))
            val orbX = sx + cos(time * 3.4f) * 9f
            val orbY = sy - 46f + sin(time * 3.4f) * 3f
            drawRectColorI(canvas, orbX - 1.5f, orbY - 1.5f, 3f, 3f, violet)
        }
        node.kind == NodeKind.ARENA_TOTEM -> {
            val flicker = sin(time * 13f + node.x.toFloat()) * 1.8f
            drawRectI(canvas, sx - 5f, sy - 29f, 10f, 6f, "#dc2626")
            drawRectI(canvas, sx - 4f, sy - 33f - flicker * 0.45f, 8f, 7f, "#f97316")
            drawRectI(canvas, sx - 2f, sy - 34f - flicker * 0.7f, 4f, 5f, "#fde047")
        }
        node.kind == NodeKind.FESTIVAL_SHRINE -> {
            val particleHex = when (PixelRenderState.currentSeason) {
                Season.SPRING -> "#fbcfe8"
                Season.SUMMER -> "#fef08a"
                Season.AUTUMN -> "#fb923c"
                Season.WINTER -> "#e0f2fe"
            }
            val glow = 0.55f + 0.45f * sin(time * 4.2f)
            drawRectColorI(canvas, sx - 2f, sy - 22f, 4f, 4f, argbWithAlpha(parseHexColor(particleHex), glow))
            // Swaying lanterns under eaves
            val sway = sin(time * 2.8f) * 1.4f
            drawRectI(canvas, sx - 13f + sway, sy - 29f, 3f, 4f, "#fbbf24")
            drawRectI(canvas, sx + 10f + sway, sy - 29f, 3f, 4f, "#fbbf24")
            val fall = (time * 9f) % 18f
            drawRectColorI(canvas, sx - 8f + sin(time * 2f) * 4f, sy - 38f + fall, 2f, 2f, parseHexColor(particleHex))
            drawRectColorI(canvas, sx + 7f + cos(time * 2.3f) * 4f, sy - 34f + ((fall + 9f) % 18f), 2f, 2f, parseHexColor(particleHex))
        }
        node.kind == NodeKind.HOMESTEAD_DEED_SIGN -> {
            val flicker = 0.65f + 0.35f * sin(time * 8f)
            drawRectColorI(canvas, sx + 10f, sy - 24f, 3f, 4f, argbWithAlpha(parseHexColor("#fbbf24"), flicker))
            drawRectColorI(canvas, sx + 10.5f, sy - 23f, 2f, 2f, argbWithAlpha(parseHexColor("#fef08a"), flicker))
        }
        node.kind == NodeKind.HOMESTEAD_TROPHY_RACK -> {
            if (sin(time * 3.8f + node.x.toFloat()) > 0.35f) {
                drawRectI(canvas, sx - 1f, sy - 24f, 2f, 2f, "#fef08a")
                drawRectI(canvas, sx + 7f, sy - 22f, 2f, 2f, "#ffffff")
            }
        }
        node.kind == NodeKind.CARAVAN_WAGON -> {
            val flicker = 0.65f + 0.35f * sin(time * 10f + node.x.toFloat())
            drawRectColorI(canvas, sx + 13f, sy - 21f, 4f, 5f, argbWithAlpha(parseHexColor("#f59e0b"), flicker))
            drawRectColorI(canvas, sx + 14f, sy - 20f, 2f, 3f, argbWithAlpha(parseHexColor("#fef08a"), flicker))
        }
        else -> drawInteriorDecorDynamic(canvas, node, sx, sy, time)
    }

    // Harvest Strike Impact Wobble, Progressive Crack/Notch Overlay & Compact Progress Bar
    if (node.respawnTimer <= 0.0 && (node.hitShakeSec > 0.0 || (node.hp < node.maxHp && node.kind in com.example.game.data.HARVEST_NODE_SPECS))) {
        val fracDamaged = (1.0 - (node.hp / node.maxHp.coerceAtLeast(1.0))).toFloat().coerceIn(0f, 1f)
        val shakeOffset = if (node.hitShakeSec > 0.0) {
            (sin(node.hitShakeSec.toFloat() * 68f) * 2.5f).roundToInt().toFloat()
        } else 0f
        val accentCol = node.lastHitAccentHex ?: com.example.game.data.getHarvestNodeSpec(node.kind)?.accentHex ?: "#fde047"

        // Progressive chop notch / ore crack / botanical shear indicator
        when {
            node.kind.isTree() -> {
                if (fracDamaged > 0.15f) {
                    val notchW = (3f + fracDamaged * 4f).roundToInt().toFloat()
                    drawRectI(canvas, sx - 3f + shakeOffset, sy - 11f, notchW, 3f, "#1c1917")
                    drawRectI(canvas, sx - 2f + shakeOffset, sy - 10f, (notchW - 1f).coerceAtLeast(1f), 2f, "#e7c99b")
                }
            }
            node.kind.isOre() -> {
                if (fracDamaged > 0.15f) {
                    drawRectI(canvas, sx - 5f + shakeOffset, sy - 14f, 2f, (4f + fracDamaged * 6f), "#0f172a")
                    if (fracDamaged > 0.45f) {
                        drawRectI(canvas, sx + 2f + shakeOffset, sy - 16f, 2f, 7f, "#0f172a")
                        drawRectI(canvas, sx - 3f + shakeOffset, sy - 11f, 6f, 2f, accentCol)
                    }
                }
            }
            node.kind.isFlora() -> {
                if (node.hitShakeSec > 0.0) {
                    drawRectColorI(canvas, sx - 6f + shakeOffset, sy - 11f, 12f, 2f, argbWithAlpha(parseHexColor(accentCol), 0.85f))
                }
            }
        }

        // Crisp impact recoil glint burst on strike
        if (node.hitShakeSec > 0.0) {
            val hitAlpha = (node.hitShakeSec.toFloat() / 0.24f).coerceIn(0f, 1f)
            val hitY = if (node.kind.isTree()) sy - 14f else if (node.kind.isOre()) sy - 12f else sy - 7f
            drawRectColorI(canvas, sx - 5f + shakeOffset, hitY, 10f, 2f, argbWithAlpha(parseHexColor(accentCol), hitAlpha))
            drawRectColorI(canvas, sx - 1f + shakeOffset, hitY - 4f, 2f, 10f, argbWithAlpha(Color.WHITE, hitAlpha * 0.9f))
        }

        // Compact pixel harvest HP bar while partially harvested
        if (fracDamaged > 0.01f && node.hp > 0.0) {
            val barY = if (node.kind.isTree()) sy - 66f else if (node.kind.isOre()) sy - 28f else sy - 18f
            val barW = 24f
            val remainW = ((1f - fracDamaged) * (barW - 2f)).coerceAtLeast(1f)
            drawRectColorI(canvas, sx - barW * 0.5f, barY, barW, 4f, Color.argb(190, 10, 12, 18))
            drawRectI(canvas, sx - barW * 0.5f + 1f, barY + 1f, remainW, 2f, accentCol)
        }
    }

    // Pristine Resource Node Shimmering Pixel Sparkles (2x yield + rare gems/curios)
    if (node.isPristine) {
        val phase = node.x.toFloat() * 1.9f + node.y.toFloat() * 1.3f
        val baseH = when {
            node.kind.isTree() -> 34f
            node.kind.isFlora() -> 12f
            else -> 18f
        }
        val primaryCol = com.example.game.data.getHarvestNodeSpec(node.kind)?.accentHex ?: "#fde047"
        val rise1 = ((time * 12f + phase * 3f) % 16f)
        val rise2 = ((time * 10f + phase * 5f + 7f) % 16f)
        val pulse1 = 0.45f + 0.55f * sin(time * 6.5f + phase)
        val pulse2 = 0.45f + 0.55f * sin(time * 5.2f + phase + 2.1f)
        val sx1 = sx - 7f + sin(time * 2.4f + phase) * 3f
        val sy1 = sy - baseH * 0.5f - rise1
        val sx2 = sx + 6f + cos(time * 2.1f + phase) * 3f
        val sy2 = sy - baseH * 0.4f - rise2
        // Cross pixel star glint 1
        drawRectColorI(canvas, sx1 - 1f, sy1 - 3f, 2f, 6f, argbWithAlpha(parseHexColor(primaryCol), pulse1))
        drawRectColorI(canvas, sx1 - 3f, sy1 - 1f, 6f, 2f, argbWithAlpha(parseHexColor(primaryCol), pulse1))
        drawRectColorI(canvas, sx1 - 1f, sy1 - 1f, 2f, 2f, argbWithAlpha(Color.WHITE, pulse1))
        // Diamond glint 2
        drawRectColorI(canvas, sx2 - 1f, sy2 - 2f, 2f, 4f, argbWithAlpha(parseHexColor("#fef9c3"), pulse2))
        drawRectColorI(canvas, sx2 - 2f, sy2 - 1f, 4f, 2f, argbWithAlpha(parseHexColor("#fef9c3"), pulse2))
    }
}

fun drawWorldNode(
    canvas: Canvas,
    node: WorldNode,
    sx: Float,
    sy: Float,
    time: Float,
    darkness: Float = 0f,
    worldTimeSec: Double = time.toDouble(),
) {
    if (node.respawnTimer > 0.0) return
    drawWorldNodeStatic(canvas, node, sx, sy, darkness > 0.08f || node.interiorId != null)
    drawWorldNodeDynamic(canvas, node, sx, sy, time, darkness, worldTimeSec)
}

private data class BuildingTheme(
    val wallL: String,
    val wallR: String,
    val timber: String,
    val roofTop: String,
    val roofHi: String,
    val roofSide: String,
    val roofDark: String,
    val trim: String,
    val win: String,
)

private val BUILDING_THEMES: Map<BuildingKind, BuildingTheme> = mapOf(
    BuildingKind.SMITHY to BuildingTheme("#b8a68e", "#8a7b66", "#452c1d", "#6b3e2e", "#7d4936", "#543023", "#3d2219", "#d97706", "#fb923c"),
    BuildingKind.TOWNHALL to BuildingTheme("#c4b89f", "#948974", "#3f2a1d", "#33486b", "#425d8a", "#293a57", "#1e2b42", "#e5b94c", "#fde047"),
    BuildingKind.APOTHECARY to BuildingTheme("#b9afbf", "#8b8191", "#3a2736", "#563866", "#6b4680", "#442c52", "#311e3b", "#60a5fa", "#7dd3fc"),
    BuildingKind.SANCTUARY to BuildingTheme("#8a919e", "#656b78", "#474c57", "#586273", "#737f94", "#47505e", "#353c47", "#34d399", "#a7f3d0"),
    BuildingKind.HARBOR to BuildingTheme("#a68259", "#7d6040", "#472f1c", "#355469", "#456d87", "#2a4354", "#1e303d", "#c89b3c", "#fde68a"),
    BuildingKind.CALDERA_HUT to BuildingTheme("#635652", "#473d3a", "#2b201c", "#4d302a", "#664038", "#3b2420", "#291815", "#f59e0b", "#fb923c"),
    BuildingKind.WATCHTOWER to BuildingTheme("#7d8696", "#5c6370", "#2b303a", "#334155", "#475569", "#273242", "#1a222e", "#f59e0b", "#fde047"),
    BuildingKind.CAVE_GROTTO to BuildingTheme("#596159", "#3e453e", "#3d2e22", "#354a38", "#466149", "#293b2c", "#1c291e", "#34d399", "#6ee7b7"),
    BuildingKind.DUNGEON_CRYPT to BuildingTheme("#544f61", "#3b3745", "#231f2b", "#3a2f4d", "#4d3e66", "#2c233b", "#1c1626", "#a855f7", "#c084fc"),
    BuildingKind.SECRET_SANCTUM to BuildingTheme("#7e8e9c", "#596673", "#28323d", "#264d59", "#34697a", "#1d3c47", "#12262e", "#38bdf8", "#67e8f9"),
    BuildingKind.TAVERN to BuildingTheme("#ccb693", "#9c8767", "#4d2f18", "#7c2d23", "#963b2f", "#612119", "#451510", "#f59e0b", "#fde047"),
    BuildingKind.COTTAGE to BuildingTheme("#bfaf96", "#91836c", "#47301d", "#435946", "#56735a", "#334536", "#223024", "#d97706", "#fcd34d"),
    BuildingKind.ANGLER_SHACK to BuildingTheme("#9a8b76", "#736655", "#3d2c1e", "#2f5763", "#3e7080", "#24434d", "#182f36", "#38bdf8", "#bae6fd"),
    BuildingKind.STONE_RUIN to BuildingTheme("#7d8278", "#5a5e56", "#363832", "#4d544c", "#5e665c", "#3b403a", "#282b27", "#84cc16", "#bef264"),
    BuildingKind.HERMIT_SHACK to BuildingTheme("#9c8870", "#736451", "#3d2817", "#5e4630", "#75583d", "#453322", "#2e2116", "#d97706", "#fbbf24"),
    BuildingKind.WOODLAND_HUT to BuildingTheme("#8c7d65", "#665a48", "#332517", "#2e4f38", "#3d6649", "#223b29", "#16261b", "#ca8a04", "#fde047"),
    BuildingKind.MANOR to BuildingTheme("#d6ccba", "#a39885", "#472f1d", "#273b59", "#37527a", "#1e2e47", "#141f30", "#fbbf24", "#fef08a"),
)

private fun shadeHexColor(hex: String, factor: Float): String {
    val c = parseHexColor(hex)
    val r = (Color.red(c) * factor).roundToInt().coerceIn(0, 255)
    val g = (Color.green(c) * factor).roundToInt().coerceIn(0, 255)
    val b = (Color.blue(c) * factor).roundToInt().coerceIn(0, 255)
    return String.format("#%02x%02x%02x", r, g, b)
}

enum class BuildingDrawMode { STATIC, OVERLAY, FULL }

fun drawOverworldBuilding(
    canvas: Canvas,
    b: BuildingPortal,
    sx: Float,
    sy: Float,
    darkness: Float,
    time: Float,
    hasQuestMarker: Boolean,
    rot: Int = 0,
    mode: BuildingDrawMode = BuildingDrawMode.FULL,
) {
    val hw = TILE_WF * 0.5f
    val hh = TILE_HF * 0.5f

    fun isoPt(dx: Double, dy: Double, z: Float = 0f): Pair<Float, Float> {
        val (rdx, rdy) = rotateGrid(dx, dy, rot)
        val pxVal = (sx + (rdx - rdy) * hw).roundToInt().toFloat()
        val pyVal = (sy + (rdx + rdy) * hh - z).roundToInt().toFloat()
        return pxVal to pyVal
    }

    val isHomestead = b.id == "bldg_homestead"
    val hTier = if (isHomestead) PixelRenderState.homesteadTier else 2

    if (mode == BuildingDrawMode.OVERLAY) {
        val ridgeZ = when {
            isHomestead && hTier == 0 -> 14f
            isHomestead && hTier == 1 -> 34f
            isHomestead && hTier >= 3 -> 74f
            else -> 41f + 24f
        }
        val showSmoke = if (isHomestead) {
            hTier >= 2
        } else {
            b.kind == BuildingKind.SMITHY || b.kind == BuildingKind.APOTHECARY || b.kind == BuildingKind.CALDERA_HUT || b.kind == BuildingKind.TAVERN || b.kind == BuildingKind.COTTAGE || b.kind == BuildingKind.HERMIT_SHACK || b.kind == BuildingKind.WOODLAND_HUT || b.kind == BuildingKind.MANOR
        }
        if (showSmoke) {
            val chTopZ = ridgeZ + 12f
            val smokeRise = ((time * 12f) % 14f).roundToInt().toFloat()
            val smokeOrigin = isoPt(0.58, -0.35, chTopZ + 3f)
            PixelPaints.fill.color = Color.argb(107, 203, 213, 225)
            canvas.drawRect(smokeOrigin.first - 2f, smokeOrigin.second - smokeRise, smokeOrigin.first + 3f, smokeOrigin.second - smokeRise + 4f, PixelPaints.fill)
        }
        if (hasQuestMarker) {
            val labelPt = isoPt(0.0, 0.0, ridgeZ + 18f)
            drawCachedLabel(canvas, "!", labelPt.first, labelPt.second - 13f, "#f59e0b", 15f, true)
        }
        return
    }

    // Custom Tier 0 (Staked Plot) & Tier 1 (Customizable Camp) rendering for Player Homestead
    if (isHomestead && hTier == 0) {
        // Survey stakes marking the claimable camp corner plot
        val corners = listOf(isoPt(-1.1, -1.1), isoPt(1.1, -1.1), isoPt(1.1, 1.1), isoPt(-1.1, 1.1))
        PixelPaints.stroke.color = Color.argb(160, 217, 119, 6)
        PixelPaints.stroke.strokeWidth = 1.5f
        for (i in corners.indices) {
            val a = corners[i]
            val cPt = corners[(i + 1) % corners.size]
            canvas.drawLine(a.first, a.second - 6f, cPt.first, cPt.second - 6f, PixelPaints.stroke)
        }
        for (pt in corners) {
            drawRectI(canvas, pt.first - 2f, pt.second - 11f, 4f, 12f, "#7c4a24")
            drawRectI(canvas, pt.first - 2f, pt.second - 12f, 4f, 3f, "#fbbf24")
        }
        // Rolled canvas & supply crate at plot center
        drawEllipseFill(canvas, sx, sy + 2f, 14f, 6f, Color.argb(80, 0, 0, 0))
        drawRectI(canvas, sx - 9f, sy - 6f, 14f, 7f, "#c7b28a")
        drawRectI(canvas, sx - 7f, sy - 7f, 10f, 3f, "#e7dec8")
        drawRectI(canvas, sx + 4f, sy - 8f, 8f, 8f, "#854d0e")
        val labelPt = isoPt(0.0, 0.0, 22f)
        drawCachedLabel(canvas, "Homestead Plot (60g / Craft)", labelPt.first, labelPt.second, "#fde68a", 10f, true, "#0f1115")
        return
    }

    if (isHomestead && hTier == 1) {
        val primary = PixelRenderState.homesteadPrimaryColor
        val primaryMid = shadeHexColor(primary, 0.82f)
        val primaryDark = shadeHexColor(primary, 0.62f)
        val accent = PixelRenderState.homesteadAccentColor
        drawEllipseFill(canvas, sx, sy + 4f, 27f, 12f, Color.argb(102, 0, 0, 0))
        // Timber guy-stakes
        drawRectI(canvas, sx - 26f, sy + 1f, 3f, 6f, "#5c3419")
        drawRectI(canvas, sx + 23f, sy + 1f, 3f, 6f, "#5c3419")
        when (PixelRenderState.campStyle) {
            CampStyle.LEAN_TO -> {
                // Wooden A-frame poles + angled waxed tarp shelter
                drawRectI(canvas, sx - 20f, sy - 20f, 3f, 24f, "#5c3419")
                drawRectI(canvas, sx + 17f, sy - 20f, 3f, 24f, "#5c3419")
                drawRectI(canvas, sx - 21f, sy - 22f, 42f, 4f, "#7c4a24")
                drawRectI(canvas, sx - 20f, sy - 18f, 40f, 10f, primary)
                drawRectI(canvas, sx - 18f, sy - 10f, 36f, 10f, primaryMid)
                drawRectI(canvas, sx - 20f, sy - 20f, 40f, 3f, accent)
                drawRectI(canvas, sx - 11f, sy - 7f, 22f, 9f, "#1c1510")
                drawRectI(canvas, sx - 8f, sy - 3f, 16f, 5f, "#d97706")
            }
            CampStyle.PAVILION -> {
                // High peaked festive pavilion tent with decorative pennant & rolled door
                drawRectI(canvas, sx - 22f, sy - 14f, 44f, 18f, primaryDark)
                drawRectI(canvas, sx - 20f, sy - 22f, 40f, 11f, primaryMid)
                drawRectI(canvas, sx - 15f, sy - 29f, 30f, 9f, primary)
                drawRectI(canvas, sx - 8f, sy - 35f, 16f, 7f, primary)
                drawRectI(canvas, sx - 22f, sy - 16f, 44f, 3f, accent)
                drawRectI(canvas, sx - 1f, sy - 42f, 2f, 44f, "#7c4a24")
                drawRectI(canvas, sx + 1f, sy - 41f, 8f, 5f, accent)
                drawRectI(canvas, sx - 8f, sy - 16f, 16f, 20f, "#1c1510")
                drawRectI(canvas, sx - 11f, sy - 15f, 4f, 18f, accent)
                drawRectI(canvas, sx + 7f, sy - 15f, 4f, 18f, accent)
            }
            CampStyle.RIDGE_TENT -> {
                // Reinforced ridgepole shelter with wide awning & striped trim
                drawRectI(canvas, sx - 23f, sy - 13f, 46f, 17f, primaryDark)
                drawRectI(canvas, sx - 20f, sy - 21f, 40f, 10f, primaryMid)
                drawRectI(canvas, sx - 15f, sy - 27f, 30f, 7f, primary)
                drawRectI(canvas, sx - 16f, sy - 29f, 32f, 3f, "#6b4423")
                drawRectI(canvas, sx - 23f, sy + 1f, 46f, 3f, accent)
                drawRectI(canvas, sx - 9f, sy - 16f, 18f, 20f, "#1c1510")
                drawRectI(canvas, sx - 6f, sy - 21f, 12f, 6f, "#291f17")
                drawRectI(canvas, sx - 7f, sy - 5f, 14f, 7f, "#92400e")
                drawRectI(canvas, sx - 5f, sy - 5f, 10f, 3f, accent)
            }
        }
        val labelPt = isoPt(0.0, 0.0, 44f)
        drawCachedLabel(canvas, "Wayfarer Camp", labelPt.first, labelPt.second, "#f5e6c4", 10f, true, "#0f1115")
        return
    }

    val shScale = if (isHomestead && hTier >= 3) 1.15 else 1.0
    val shN = isoPt(-1.55 * shScale, -1.55 * shScale)
    val shE = isoPt(1.65 * shScale, -1.55 * shScale)
    val shS = isoPt(1.65 * shScale, 1.65 * shScale)
    val shW = isoPt(-1.55 * shScale, 1.65 * shScale)
    val shAlpha = minOf(0.92f, 0.36f * PixelRenderState.shadowFactor)
    val pth = PixelPaints.path
    pth.reset()
    pth.moveTo(shN.first, shN.second)
    pth.lineTo(shE.first, shE.second)
    pth.lineTo(shS.first, shS.second)
    pth.lineTo(shW.first, shW.second)
    pth.close()
    PixelPaints.fill.color = Color.argb((shAlpha * 255f).roundToInt().coerceIn(0, 255), 0, 0, 0)
    canvas.drawPath(pth, PixelPaints.fill)

    val th = if (isHomestead) {
        val mat = PixelRenderState.houseMaterial
        val wallBase = PixelRenderState.homesteadPrimaryColor
        val roofBase = PixelRenderState.homesteadRoofColor
        val trimCol = PixelRenderState.homesteadAccentColor
        val winGlow = if (mat == HouseMaterial.MITHRIL_OBSIDIAN) "#38bdf8" else "#fde047"
        BuildingTheme(
            wallL = shadeHexColor(wallBase, 1.0f),
            wallR = shadeHexColor(wallBase, 0.76f),
            timber = mat.timberTrimHex,
            roofTop = shadeHexColor(roofBase, 0.92f),
            roofHi = shadeHexColor(roofBase, 1.08f),
            roofSide = shadeHexColor(roofBase, 0.78f),
            roofDark = shadeHexColor(roofBase, 0.56f),
            trim = trimCol,
            win = winGlow,
        )
    } else {
        BUILDING_THEMES.getValue(b.kind)
    }

    fun fillQuad(
        a: Pair<Float, Float>,
        bPt: Pair<Float, Float>,
        c: Pair<Float, Float>,
        d: Pair<Float, Float>,
        colorHex: String,
        strokeHex: String? = null,
        alpha: Float = 1f,
    ) {
        pth.reset()
        pth.moveTo(a.first, a.second)
        pth.lineTo(bPt.first, bPt.second)
        pth.lineTo(c.first, c.second)
        pth.lineTo(d.first, d.second)
        pth.close()
        val col = parseHexColor(colorHex)
        PixelPaints.fill.color = if (alpha < 0.999f) argbWithAlpha(col, alpha) else col
        canvas.drawPath(pth, PixelPaints.fill)
        if (strokeHex != null) {
            PixelPaints.stroke.color = parseHexColor(strokeHex)
            PixelPaints.stroke.strokeWidth = 1f
            canvas.drawPath(pth, PixelPaints.stroke)
        }
    }

    fun faceVis(nx: Int, ny: Int): String? {
        val (rnx, rny) = rotateGrid(nx.toDouble(), ny.toDouble(), rot)
        return when {
            rny > 0.5 -> "left"
            rnx > 0.5 -> "right"
            else -> null
        }
    }

    // Threshold step
    fillQuad(isoPt(-0.36, 1.42, 3f), isoPt(0.36, 1.42, 3f), isoPt(0.36, 1.78, 0f), isoPt(-0.36, 1.78, 0f), "#646b7a", "#2d313a")

    // Stone Foundation Plinth
    val isManor = isHomestead && hTier >= 3
    val pH = if (isManor) 9f else 7f
    val pExt = if (isManor) 1.56 else 1.42
    val pTopMM = isoPt(-pExt, -pExt, pH)
    val pTopPM = isoPt(pExt, -pExt, pH)
    val pTopPP = isoPt(pExt, pExt, pH)
    val pTopMP = isoPt(-pExt, pExt, pH)
    fillQuad(pTopMM, pTopPM, pTopPP, pTopMP, "#575d6b")

    val plinthFaces = listOf(
        Triple(0 to 1, pTopMP to pTopPP, isoPt(pExt, pExt, 0f) to isoPt(-pExt, pExt, 0f)),
        Triple(1 to 0, pTopPP to pTopPM, isoPt(pExt, -pExt, 0f) to isoPt(pExt, pExt, 0f)),
        Triple(0 to -1, pTopPM to pTopMM, isoPt(-pExt, -pExt, 0f) to isoPt(pExt, -pExt, 0f)),
        Triple(-1 to 0, pTopMM to pTopMP, isoPt(-pExt, pExt, 0f) to isoPt(-pExt, -pExt, 0f)),
    )
    for ((n, tops, bots) in plinthFaces) {
        val vis = faceVis(n.first, n.second) ?: continue
        fillQuad(tops.first, tops.second, bots.first, bots.second, if (vis == "left") "#3d424d" else "#2d313a")
    }

    // Isometric Timber-Framed Walls
    val wExt = if (isManor) 1.44 else 1.3
    val wallBaseZ = pH
    val wallTopZ = pH + if (isManor) 38f else 34f
    val winCol = if (darkness > 0.1f) th.win else "#28303d"
    val winAlpha = if (darkness > 0.1f) 0.78f + sin(time * 4f + b.overworldX.toFloat()) * 0.12f else 1f

    fun drawWallPanel(nx: Int, ny: Int, hasDoor: Boolean) {
        val vis = faceVis(nx, ny) ?: return
        val wallColor = if (vis == "left") th.wallL else th.wallR
        val tx = ny.toDouble()
        val ty = -nx.toDouble()
        fun wallPt(u: Double, z: Float): Pair<Float, Float> =
            isoPt(nx * wExt + tx * u, ny * wExt + ty * u, z)

        fillQuad(wallPt(-wExt, wallTopZ), wallPt(wExt, wallTopZ), wallPt(wExt, wallBaseZ), wallPt(-wExt, wallBaseZ), wallColor)
        val posts = if (hasDoor) listOf(-wExt, -0.52, 0.42, wExt - 0.1) else listOf(-wExt, -0.1, wExt - 0.1)
        for (u in posts) {
            fillQuad(wallPt(u, wallTopZ), wallPt(u + 0.1, wallTopZ), wallPt(u + 0.1, wallBaseZ), wallPt(u, wallBaseZ), th.timber)
        }
        fillQuad(wallPt(-wExt, wallTopZ), wallPt(wExt, wallTopZ), wallPt(wExt, wallTopZ - 4f), wallPt(-wExt, wallTopZ - 4f), th.timber)

        val winCenters = if (hasDoor) listOf(-0.92, 0.92) else listOf(-0.65, 0.65)
        for (cu in winCenters) {
            fillQuad(wallPt(cu - 0.22, wallBaseZ + 23f), wallPt(cu + 0.22, wallBaseZ + 23f), wallPt(cu + 0.22, wallBaseZ + 11f), wallPt(cu - 0.22, wallBaseZ + 11f), th.timber)
            fillQuad(wallPt(cu - 0.16, wallBaseZ + 21f), wallPt(cu + 0.16, wallBaseZ + 21f), wallPt(cu + 0.16, wallBaseZ + 13f), wallPt(cu - 0.16, wallBaseZ + 13f), winCol, alpha = winAlpha)
        }

        if (hasDoor) {
            val doorH = 22f
            fillQuad(wallPt(-0.34, wallBaseZ + doorH + 2f), wallPt(0.34, wallBaseZ + doorH + 2f), wallPt(0.34, wallBaseZ), wallPt(-0.34, wallBaseZ), "#2b1b12")
            fillQuad(wallPt(-0.26, wallBaseZ + doorH), wallPt(0.26, wallBaseZ + doorH), wallPt(0.26, wallBaseZ), wallPt(-0.26, wallBaseZ), "#5c3822")
            val latch = wallPt(0.14, wallBaseZ + 10f)
            PixelPaints.fill.color = parseHexColor(th.trim)
            canvas.drawRect(latch.first - 1f, latch.second - 1f, latch.first + 2f, latch.second + 2f, PixelPaints.fill)
            fillQuad(wallPt(-0.2, wallBaseZ + doorH + 9f), wallPt(0.2, wallBaseZ + doorH + 9f), wallPt(0.2, wallBaseZ + doorH + 4f), wallPt(-0.2, wallBaseZ + doorH + 4f), th.trim)
        }
    }

    drawWallPanel(0, 1, true)
    drawWallPanel(1, 0, false)
    drawWallPanel(0, -1, false)
    drawWallPanel(-1, 0, false)

    // Pitched Hipped Roof
    val rExt = if (isManor) 1.62 else 1.46
    val eaveZ = wallTopZ - 1f
    val ridgeZ = wallTopZ + if (isManor) 28f else 24f

    val rMM = isoPt(-rExt, -rExt, eaveZ)
    val rPM = isoPt(rExt, -rExt, eaveZ)
    val rPP = isoPt(rExt, rExt, eaveZ)
    val rMP = isoPt(-rExt, rExt, eaveZ)
    val ridgeW = isoPt(-0.62, 0.0, ridgeZ)
    val ridgeE = isoPt(0.62, 0.0, ridgeZ)

    fun roofDepth(cx: Double, cy: Double): Double {
        val (rcx, rcy) = rotateGrid(cx, cy, rot)
        return rcx + rcy
    }

    fun roofColor(nx: Double, ny: Double): String {
        val (rnx, rny) = rotateGrid(nx, ny, rot)
        return when {
            rny > 0.5 -> th.roofHi
            rnx > 0.5 -> th.roofSide
            rnx < -0.5 -> th.roofDark
            else -> th.roofTop
        }
    }

    val roofPlanes = listOf(
        roofDepth(0.0, 0.73) to {
            fillQuad(rMP, rPP, ridgeE, ridgeW, roofColor(0.0, 1.0), th.roofDark)
            PixelPaints.stroke.color = parseHexColor(th.roofDark)
            PixelPaints.stroke.strokeWidth = 1f
            for (frac in doubleArrayOf(0.34, 0.68)) {
                val a = isoPt(-rExt + frac * (rExt - 0.62), rExt * (1.0 - frac), eaveZ + frac.toFloat() * (ridgeZ - eaveZ))
                val c = isoPt(rExt - frac * (rExt - 0.62), rExt * (1.0 - frac), eaveZ + frac.toFloat() * (ridgeZ - eaveZ))
                canvas.drawLine(a.first, a.second, c.first, c.second, PixelPaints.stroke)
            }
        },
        roofDepth(0.0, -0.73) to {
            fillQuad(rMM, rPM, ridgeE, ridgeW, roofColor(0.0, -1.0), th.roofDark)
        },
        roofDepth(1.04, 0.0) to {
            pth.reset()
            pth.moveTo(rPP.first, rPP.second)
            pth.lineTo(rPM.first, rPM.second)
            pth.lineTo(ridgeE.first, ridgeE.second)
            pth.close()
            PixelPaints.fill.color = parseHexColor(roofColor(1.0, 0.0))
            canvas.drawPath(pth, PixelPaints.fill)
            PixelPaints.stroke.color = parseHexColor(th.roofDark)
            PixelPaints.stroke.strokeWidth = 1f
            canvas.drawPath(pth, PixelPaints.stroke)
        },
        roofDepth(-1.04, 0.0) to {
            pth.reset()
            pth.moveTo(rMM.first, rMM.second)
            pth.lineTo(rMP.first, rMP.second)
            pth.lineTo(ridgeW.first, ridgeW.second)
            pth.close()
            PixelPaints.fill.color = parseHexColor(roofColor(-1.0, 0.0))
            canvas.drawPath(pth, PixelPaints.fill)
            PixelPaints.stroke.color = parseHexColor(th.roofDark)
            PixelPaints.stroke.strokeWidth = 1f
            canvas.drawPath(pth, PixelPaints.stroke)
        },
    ).sortedBy { it.first }

    for ((_, drawPlane) in roofPlanes) drawPlane()

    // Ridge beam cap
    PixelPaints.stroke.color = parseHexColor(th.trim)
    PixelPaints.stroke.strokeWidth = 2f
    canvas.drawLine(ridgeW.first, ridgeW.second, ridgeE.first, ridgeE.second, PixelPaints.stroke)

    // Chimney / Spirelet
    if (b.kind == BuildingKind.SMITHY || b.kind == BuildingKind.APOTHECARY || b.kind == BuildingKind.CALDERA_HUT || b.kind == BuildingKind.TAVERN || b.kind == BuildingKind.COTTAGE || b.kind == BuildingKind.HERMIT_SHACK || b.kind == BuildingKind.WOODLAND_HUT || b.kind == BuildingKind.MANOR) {
        val chBaseZ = ridgeZ - 6f
        val chTopZ = ridgeZ + 12f
        val x0 = 0.42
        val x1 = 0.76
        val y0 = -0.52
        val y1 = -0.18
        val cMM = isoPt(x0, y0, chTopZ)
        val cPM = isoPt(x1, y0, chTopZ)
        val cPP = isoPt(x1, y1, chTopZ)
        val cMP = isoPt(x0, y1, chTopZ)
        fillQuad(cMM, cPM, cPP, cMP, "#575d6b")
        val chFaces = listOf(
            Triple(0 to 1, cMP to cPP, isoPt(x1, y1, chBaseZ) to isoPt(x0, y1, chBaseZ)),
            Triple(1 to 0, cPP to cPM, isoPt(x1, y0, chBaseZ) to isoPt(x1, y1, chBaseZ)),
            Triple(0 to -1, cPM to cMM, isoPt(x0, y0, chBaseZ) to isoPt(x1, y0, chBaseZ)),
            Triple(-1 to 0, cMM to cMP, isoPt(x0, y1, chBaseZ) to isoPt(x0, y0, chBaseZ)),
        )
        for ((n, tops, bots) in chFaces) {
            val vis = faceVis(n.first, n.second) ?: continue
            fillQuad(tops.first, tops.second, bots.first, bots.second, if (vis == "left") "#3d424d" else "#2d313a")
        }
        if (isManor) {
            val spBase = isoPt(0.0, 0.0, ridgeZ)
            PixelPaints.fill.color = parseHexColor(th.trim)
            canvas.drawRect(spBase.first - 5f, spBase.second - 6f, spBase.first + 5f, spBase.second, PixelPaints.fill)
            canvas.drawRect(spBase.first - 2f, spBase.second - 13f, spBase.first + 2f, spBase.second - 5f, PixelPaints.fill)
        }
        if (mode == BuildingDrawMode.FULL) {
            val smokeRise = ((time * 12f) % 14f).roundToInt().toFloat()
            val smokeOrigin = isoPt(0.58, -0.35, chTopZ + 3f)
            PixelPaints.fill.color = Color.argb(107, 203, 213, 225)
            canvas.drawRect(smokeOrigin.first - 2f, smokeOrigin.second - smokeRise, smokeOrigin.first + 3f, smokeOrigin.second - smokeRise + 4f, PixelPaints.fill)
        }
    } else if (b.kind == BuildingKind.STONE_RUIN) {
        val spBase = isoPt(0.0, 0.0, ridgeZ)
        PixelPaints.fill.color = parseHexColor("#4d544c")
        canvas.drawRect(spBase.first - 9f, spBase.second - 6f, spBase.first + 9f, spBase.second, PixelPaints.fill)
        PixelPaints.fill.color = parseHexColor("#3b403a")
        canvas.drawRect(spBase.first - 10f, spBase.second - 11f, spBase.first - 5f, spBase.second - 5f, PixelPaints.fill)
        canvas.drawRect(spBase.first + 4f, spBase.second - 9f, spBase.first + 9f, spBase.second - 5f, PixelPaints.fill)
        PixelPaints.fill.color = parseHexColor(th.trim)
        canvas.drawRect(spBase.first - 2f, spBase.second - 5f, spBase.first + 2f, spBase.second - 2f, PixelPaints.fill)
    } else if (b.kind == BuildingKind.SANCTUARY) {
        val spBase = isoPt(0.0, 0.0, ridgeZ)
        PixelPaints.fill.color = parseHexColor(th.trim)
        canvas.drawRect(spBase.first - 2f, spBase.second - 12f, spBase.first + 2f, spBase.second, PixelPaints.fill)
        canvas.drawRect(spBase.first - 5f, spBase.second - 9f, spBase.first + 5f, spBase.second - 6f, PixelPaints.fill)
    } else if (b.kind == BuildingKind.WATCHTOWER) {
        val spBase = isoPt(0.0, 0.0, ridgeZ)
        PixelPaints.fill.color = parseHexColor("#334155")
        canvas.drawRect(spBase.first - 8f, spBase.second - 10f, spBase.first + 8f, spBase.second, PixelPaints.fill)
        PixelPaints.fill.color = parseHexColor("#1e293b")
        canvas.drawRect(spBase.first - 9f, spBase.second - 13f, spBase.first - 5f, spBase.second - 9f, PixelPaints.fill)
        canvas.drawRect(spBase.first - 2f, spBase.second - 13f, spBase.first + 2f, spBase.second - 9f, PixelPaints.fill)
        canvas.drawRect(spBase.first + 5f, spBase.second - 13f, spBase.first + 9f, spBase.second - 9f, PixelPaints.fill)
        PixelPaints.fill.color = parseHexColor("#f59e0b")
        canvas.drawRect(spBase.first - 2f, spBase.second - 16f, spBase.first + 2f, spBase.second - 13f, PixelPaints.fill)
    } else if (b.kind == BuildingKind.DUNGEON_CRYPT || b.kind == BuildingKind.CAVE_GROTTO || b.kind == BuildingKind.SECRET_SANCTUM) {
        val spBase = isoPt(0.0, 0.0, ridgeZ)
        pth.reset()
        pth.moveTo(spBase.first, spBase.second - 14f)
        pth.lineTo(spBase.first + 5f, spBase.second - 8f)
        pth.lineTo(spBase.first, spBase.second - 2f)
        pth.lineTo(spBase.first - 5f, spBase.second - 8f)
        pth.close()
        PixelPaints.fill.color = parseHexColor(th.trim)
        canvas.drawPath(pth, PixelPaints.fill)
    }

    val labelPt = isoPt(0.0, 0.0, ridgeZ + 18f)
    val displayName = if (b.isSecret && !b.discovered) "Mysterious Sealed Shrine" else b.name
    val nameColor = when {
        b.isDungeon -> "#fda4af"
        b.isSecret -> "#67e8f9"
        else -> "#f5e6c4"
    }
    drawCachedLabel(canvas, displayName, labelPt.first, labelPt.second, nameColor, 10f, true, "#0f1115")
    if (mode == BuildingDrawMode.FULL && hasQuestMarker) {
        drawCachedLabel(canvas, "!", labelPt.first, labelPt.second - 13f, "#f59e0b", 15f, true)
    }
}

fun drawInteriorExitMat(canvas: Canvas, sx: Float, sy: Float, time: Float) {
    val pulse = 0.65f + 0.35f * sin(time * 3.5f)
    drawRectI(canvas, sx - 16f, sy - 4f, 32f, 12f, "#5c3822")
    drawRectColorI(canvas, sx - 12f, sy - 2f, 24f, 8f, Color.argb((0.45f * pulse * 255f).roundToInt(), 245, 196, 81))
    drawCachedLabel(canvas, "Exit Door", sx, sy - 10f, "#f5e6c4", 10f, true)
}

fun drawZonePortal(canvas: Canvas, portal: ZonePortal, sx: Float, sy: Float, time: Float) {
    val pulse = 0.68f + 0.32f * sin(time * 3.2f + portal.x.toFloat())
    val pth = PixelPaints.path
    pth.reset()
    pth.moveTo(sx, sy - 11f)
    pth.lineTo(sx + 22f, sy)
    pth.lineTo(sx, sy + 11f)
    pth.lineTo(sx - 22f, sy)
    pth.close()
    PixelPaints.fill.color = Color.argb((0.26f * pulse * 255f).roundToInt(), 52, 211, 153)
    canvas.drawPath(pth, PixelPaints.fill)
    PixelPaints.stroke.color = Color.argb((0.72f * pulse * 255f).roundToInt(), 245, 196, 81)
    PixelPaints.stroke.strokeWidth = 1.5f
    canvas.drawPath(pth, PixelPaints.stroke)

    pth.reset()
    pth.moveTo(sx, sy - 6f)
    pth.lineTo(sx + 12f, sy)
    pth.lineTo(sx, sy + 6f)
    pth.lineTo(sx - 12f, sy)
    pth.close()
    PixelPaints.fill.color = Color.argb((0.38f * pulse * 255f).roundToInt(), 125, 211, 252)
    canvas.drawPath(pth, PixelPaints.fill)

    drawCachedLabel(canvas, "→ ${portal.label}", sx, sy - 20f, "#fde68a", 10f, true, "#0f1115")
}

// =========================================================================
// Chunked Node Index + Offscreen 16x16 Terrain & Object Chunk Cache
// =========================================================================

private val nodeChunkCache = WeakHashMap<List<WorldNode>, Map<Int, List<WorldNode>>>()

fun invalidateNodeChunkCache(nodes: List<WorldNode>) {
    nodeChunkCache.remove(nodes)
}

fun getNodeChunkMap(nodes: List<WorldNode>): Map<Int, List<WorldNode>> {
    nodeChunkCache[nodes]?.let { return it }
    val chunks = HashMap<Int, MutableList<WorldNode>>()
    for (n in nodes) {
        val cx = kotlin.math.floor(n.x / NODE_CHUNK_SIZE).toInt()
        val cy = kotlin.math.floor(n.y / NODE_CHUNK_SIZE).toInt()
        val key = (cy shl 10) or cx
        chunks.getOrPut(key) { ArrayList(8) }.add(n)
    }
    nodeChunkCache[nodes] = chunks
    return chunks
}

fun getVisibleNodes(nodes: List<WorldNode>, minX: Int, maxX: Int, minY: Int, maxY: Int): List<WorldNode> {
    val chunks = getNodeChunkMap(nodes)
    val cMinX = maxOf(0, kotlin.math.floor(minX.toDouble() / NODE_CHUNK_SIZE).toInt())
    val cMaxX = kotlin.math.floor(maxX.toDouble() / NODE_CHUNK_SIZE).toInt()
    val cMinY = maxOf(0, kotlin.math.floor(minY.toDouble() / NODE_CHUNK_SIZE).toInt())
    val cMaxY = kotlin.math.floor(maxY.toDouble() / NODE_CHUNK_SIZE).toInt()
    val result = ArrayList<WorldNode>(64)
    for (cy in cMinY..cMaxY) {
        for (cx in cMinX..cMaxX) {
            chunks[(cy shl 10) or cx]?.let { result.addAll(it) }
        }
    }
    return result
}

class StaticWorldChunk(
    val key: String,
    val cx: Int,
    val cy: Int,
    val rot: Int,
    val x0: Int,
    val y0: Int,
    val x1: Int,
    val y1: Int,
    val originX: Int,
    val originY: Int,
    val width: Int,
    val height: Int,
    val centerDepth: Double,
    val hasWater: Boolean,
    val groundFrames: Array<Bitmap?>,
    var objectsBitmap: Bitmap? = null,
    var objectsStateKey: String = "",
)

private val worldChunkStoreCache = WeakHashMap<WorldMap, LinkedHashMap<String, StaticWorldChunk>>()

fun invalidateMapChunks(map: WorldMap) {
    worldChunkStoreCache.remove(map)
}

private sealed class StaticBakeItem(val depth: Double) {
    class Wall(depth: Double, val sx: Float, val sy: Float) : StaticBakeItem(depth)
    class NodeItem(depth: Double, val sx: Float, val sy: Float, val node: WorldNode) : StaticBakeItem(depth)
    class BuildingItem(depth: Double, val sx: Float, val sy: Float, val building: BuildingPortal) : StaticBakeItem(depth)
}

private val staticBakeQueue = ArrayList<StaticBakeItem>(128)

fun getWorldChunk(map: WorldMap, cx: Int, cy: Int, rot: Int): StaticWorldChunk {
    val store = worldChunkStoreCache.getOrPut(map) {
        object : LinkedHashMap<String, StaticWorldChunk>(MAX_CACHED_CHUNKS_PER_MAP, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, StaticWorldChunk>?): Boolean {
                return size > MAX_CACHED_CHUNKS_PER_MAP
            }
        }
    }
    val key = "$rot:$cx:$cy"
    store[key]?.let { return it }

    val x0 = cx * NODE_CHUNK_SIZE
    val y0 = cy * NODE_CHUNK_SIZE
    val x1 = minOf(map.width - 1, x0 + NODE_CHUNK_SIZE - 1)
    val y1 = minOf(map.height - 1, y0 + NODE_CHUNK_SIZE - 1)

    val p00 = worldToIsoRot(x0 + 0.5, y0 + 0.5, rot)
    val p10 = worldToIsoRot(x1 + 0.5, y0 + 0.5, rot)
    val p01 = worldToIsoRot(x0 + 0.5, y1 + 0.5, rot)
    val p11 = worldToIsoRot(x1 + 0.5, y1 + 0.5, rot)

    val minIx = minOf(p00.ix, p10.ix, p01.ix, p11.ix)
    val maxIx = maxOf(p00.ix, p10.ix, p01.ix, p11.ix)
    val minIy = minOf(p00.iy, p10.iy, p01.iy, p11.iy)
    val maxIy = maxOf(p00.iy, p10.iy, p01.iy, p11.iy)

    val originX = minIx.roundToInt() - CHUNK_PAD_X
    val originY = minIy.roundToInt() - CHUNK_PAD_TOP
    val width = kotlin.math.ceil(maxIx - minIx).toInt() + CHUNK_PAD_X * 2
    val height = kotlin.math.ceil(maxIy - minIy).toInt() + CHUNK_PAD_TOP + CHUNK_PAD_BOT

    var hasWater = false
    for (y in y0..y1) {
        val row = map.tiles[y]
        for (x in x0..x1) {
            if (row[x] == TileType.WATER) {
                hasWater = true
                break
            }
        }
        if (hasWater) break
    }

    val (crx, cry) = rotateGrid((x0 + x1) * 0.5 + 0.5, (y0 + y1) * 0.5 + 0.5, rot)
    val chunk = StaticWorldChunk(
        key = key,
        cx = cx,
        cy = cy,
        rot = rot,
        x0 = x0,
        y0 = y0,
        x1 = x1,
        y1 = y1,
        originX = originX,
        originY = originY,
        width = width.coerceAtLeast(1),
        height = height.coerceAtLeast(1),
        centerDepth = crx + cry,
        hasWater = hasWater,
        groundFrames = if (hasWater) arrayOfNulls(4) else arrayOfNulls(1),
    )
    store[key] = chunk
    return chunk
}

fun getChunkGroundBitmap(map: WorldMap, chunk: StaticWorldChunk, waterFrame: Int): Bitmap {
    val frameIdx = if (chunk.hasWater) waterFrame else 0
    chunk.groundFrames[frameIdx]?.let { return it }

    val bmp = Bitmap.createBitmap(chunk.width, chunk.height, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val halfH = TILE_HF * 0.5f
    val ox = chunk.originX.toFloat()
    val oy = chunk.originY.toFloat()
    for (y in chunk.y0..chunk.y1) {
        val row = map.tiles[y]
        for (x in chunk.x0..chunk.x1) {
            val pt = worldToIsoRot(x + 0.5, y + 0.5, chunk.rot)
            drawTileDiamond(c, pt.ix.toFloat() - ox, pt.iy.toFloat() - halfH - oy, row[x], x, y, frameIdx)
        }
    }
    chunk.groundFrames[frameIdx] = bmp
    return bmp
}

fun getChunkObjectsBitmap(
    map: WorldMap,
    chunk: StaticWorldChunk,
    chunkNodes: List<WorldNode>?,
    buildings: List<BuildingPortal>,
    activeBuilding: BuildingPortal?,
    nightLit: Boolean,
): Bitmap? {
    val sb = StringBuilder(48)
    sb.append(if (nightLit) "1:" else "0:")
    if (chunkNodes != null) {
        sb.append('n').append(chunkNodes.size).append(':')
        for (i in chunkNodes.indices) {
            val n = chunkNodes[i]
            if (n.respawnTimer > 0.0) sb.append(i).append(',')
            if (n.unlocked) sb.append('u').append(i).append(',')
            if (n.triggered) sb.append('t').append(i).append(',')
            if (n.isPristine) sb.append('p').append(i).append(',')
        }
    }
    if (activeBuilding == null && buildings.isNotEmpty()) {
        sb.append("|b").append(buildings.size)
        for (b in buildings) {
            if (b.discovered) sb.append('d').append(b.id)
        }
    }
    sb.append("|s:").append(PixelRenderState.currentSeason.wire)
        .append("|h:").append(PixelRenderState.homesteadRenderKey)
    val stateKey = sb.toString()
    if (chunk.objectsStateKey == stateKey) {
        return chunk.objectsBitmap
    }

    staticBakeQueue.clear()
    val halfH = TILE_HF * 0.5f
    val ox = chunk.originX.toFloat()
    val oy = chunk.originY.toFloat()
    val rot = chunk.rot

    for (y in chunk.y0..chunk.y1) {
        val row = map.tiles[y]
        for (x in chunk.x0..chunk.x1) {
            if (row[x] == TileType.WALL) {
                val pt = worldToIsoRot(x + 0.5, y + 0.5, rot)
                val (rx, ry) = rotateGrid(x + 0.5, y + 0.5, rot)
                staticBakeQueue.add(
                    StaticBakeItem.Wall(rx + ry, pt.ix.toFloat() - ox, pt.iy.toFloat() - halfH - oy),
                )
            }
        }
    }

    if (chunkNodes != null) {
        for (node in chunkNodes) {
            if (node.respawnTimer > 0.0 && !hasDepletedNodeGraphic(node.kind)) continue
            val pt = worldToIsoRot(node.x + 0.5, node.y + 0.5, rot)
            val (rx, ry) = rotateGrid(node.x + 0.5, node.y + 0.5, rot)
            val isFloorProp = node.kind == NodeKind.PRESSURE_PLATE ||
                node.kind == NodeKind.DECOR_FLOWERBED ||
                node.kind == NodeKind.DECOR_RUG ||
                node.kind == NodeKind.DECOR_BONES ||
                node.kind == NodeKind.DECOR_RUBBLE ||
                node.kind == NodeKind.TRAP_SPIKE ||
                node.kind == NodeKind.TRAP_DART ||
                node.kind == NodeKind.TRAP_FLAME ||
                (node.kind == NodeKind.CRACKED_WALL && node.unlocked)
            val depth = when {
                isFloorProp -> rx + ry - 0.35
                node.respawnTimer > 0.0 -> rx + ry - 0.15
                else -> rx + ry
            }
            staticBakeQueue.add(
                StaticBakeItem.NodeItem(depth, pt.ix.toFloat() - ox, pt.iy.toFloat() - oy, node),
            )
        }
    }

    if (activeBuilding == null) {
        for (b in buildings) {
            if (kotlin.math.floor(b.overworldX.toDouble() / NODE_CHUNK_SIZE).toInt() != chunk.cx ||
                kotlin.math.floor(b.overworldY.toDouble() / NODE_CHUNK_SIZE).toInt() != chunk.cy
            ) continue
            val pt = worldToIsoRot(b.overworldX + 0.5, b.overworldY + 0.5, rot)
            val (rx, ry) = rotateGrid(b.overworldX + 0.5, b.overworldY + 0.5, rot)
            staticBakeQueue.add(
                StaticBakeItem.BuildingItem(rx + ry + 0.05, pt.ix.toFloat() - ox, pt.iy.toFloat() - oy, b),
            )
        }
    }

    chunk.objectsStateKey = stateKey
    if (staticBakeQueue.isEmpty()) {
        chunk.objectsBitmap = null
        return null
    }

    staticBakeQueue.sortBy { it.depth }
    val bmp = chunk.objectsBitmap?.takeIf { it.width == chunk.width && it.height == chunk.height }
        ?: Bitmap.createBitmap(chunk.width, chunk.height, Bitmap.Config.ARGB_8888).also { chunk.objectsBitmap = it }
    val oc = Canvas(bmp)
    bmp.eraseColor(Color.TRANSPARENT)
    for (item in staticBakeQueue) {
        when (item) {
            is StaticBakeItem.Wall -> drawWallBlock(oc, item.sx, item.sy)
            is StaticBakeItem.NodeItem -> drawWorldNodeStatic(oc, item.node, item.sx, item.sy, nightLit)
            is StaticBakeItem.BuildingItem -> drawOverworldBuilding(
                oc,
                item.building,
                item.sx,
                item.sy,
                if (nightLit) 0.5f else 0f,
                0f,
                hasQuestMarker = false,
                rot = rot,
                mode = BuildingDrawMode.STATIC,
            )
        }
    }
    staticBakeQueue.clear()
    return bmp
}
