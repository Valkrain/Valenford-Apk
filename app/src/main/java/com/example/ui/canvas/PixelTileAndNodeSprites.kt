package com.example.ui.canvas

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import com.example.game.engine.rotateGrid
import com.example.game.engine.worldToIsoRot
import com.example.game.model.BuildingKind
import com.example.game.model.BuildingPortal
import com.example.game.model.NodeKind
import com.example.game.model.TileType
import com.example.game.model.WorldMap
import com.example.game.model.WorldNode
import com.example.game.model.ZonePortal
import java.util.LinkedHashMap
import java.util.WeakHashMap
import kotlin.math.PI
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
            strokeColor = Color.argb(56, 200, 155, 60)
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
    }
}

private fun getTileSprite(tile: TileType, hash: Int, waterPhase: Int, waterFrame: Int): Bitmap {
    val key = if (tile == TileType.WATER) {
        "water_${hash}_${waterPhase}_$waterFrame"
    } else {
        "${tile.wire}_$hash"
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
    val waterPhase = if (tile == TileType.WATER) (tx + ty) and 3 else 0
    val sprite = getTileSprite(tile, hash, waterPhase, if (tile == TileType.WATER) waterFrame else 0)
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
    val isYew = kind == NodeKind.TREE_YEW
    val bmp = Bitmap.createBitmap(42, 76, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)
    val ox = 21f
    val oy = 64f
    drawEllipseFill(c, ox, oy + 2f, 16f, 8f, Color.argb(82, 0, 0, 0))

    PixelPaints.fill.color = parseHexColor(if (isYew) "#4f271b" else "#5e3c23")
    c.drawRect(ox - 4f, oy - 26f, ox + 4f, oy + 2f, PixelPaints.fill)
    PixelPaints.fill.color = parseHexColor(if (isYew) "#703827" else "#7d5232")
    c.drawRect(ox - 3f, oy - 26f, ox, oy, PixelPaints.fill)

    val cDark = if (isYew) "#1d3b2b" else "#244a24"
    val cMid = if (isYew) "#2a543c" else "#31632f"
    val cLight = if (isYew) "#3b7353" else "#458240"

    PixelPaints.fill.color = parseHexColor(cDark)
    c.drawRect(ox - 18f, oy - 52f, ox + 18f, oy - 26f, PixelPaints.fill)
    PixelPaints.fill.color = parseHexColor(cMid)
    c.drawRect(ox - 15f, oy - 58f, ox + 15f, oy - 34f, PixelPaints.fill)
    PixelPaints.fill.color = parseHexColor(cLight)
    c.drawRect(ox - 10f, oy - 62f, ox + 8f, oy - 50f, PixelPaints.fill)
    if (isYew) {
        PixelPaints.fill.color = parseHexColor("#b93838")
        c.drawRect(ox - 6f, oy - 46f, ox - 3f, oy - 43f, PixelPaints.fill)
        c.drawRect(ox + 5f, oy - 52f, ox + 8f, oy - 49f, PixelPaints.fill)
    }
    treeSpriteCache[kind] = bmp
    return bmp
}

fun hasDepletedNodeGraphic(kind: NodeKind): Boolean = when (kind) {
    NodeKind.TREE_OAK,
    NodeKind.TREE_YEW,
    NodeKind.ORE_COPPER,
    NodeKind.ORE_IRON,
    NodeKind.ORE_MITHRIL,
    NodeKind.ORE_OBSIDIAN,
    NodeKind.HERB_PATCH -> true
    else -> false
}

private fun NodeKind.isOre(): Boolean =
    this == NodeKind.ORE_COPPER ||
        this == NodeKind.ORE_IRON ||
        this == NodeKind.ORE_MITHRIL ||
        this == NodeKind.ORE_OBSIDIAN

internal fun drawRectI(canvas: Canvas, x: Float, y: Float, w: Float, h: Float, colorHex: String) {
    PixelPaints.fill.color = parseHexColor(colorHex)
    val l = x.roundToInt().toFloat()
    val t = y.roundToInt().toFloat()
    canvas.drawRect(l, t, l + w.roundToInt(), t + h.roundToInt(), PixelPaints.fill)
}

private fun drawRectColorI(canvas: Canvas, x: Float, y: Float, w: Float, h: Float, color: Int) {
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
            node.kind == NodeKind.TREE_OAK || node.kind == NodeKind.TREE_YEW -> {
                val darkBark = if (node.kind == NodeKind.TREE_YEW) "#4b2a1f" else "#56361f"
                val midBark = if (node.kind == NodeKind.TREE_YEW) "#6c3c2c" else "#7b4d2b"
                val ringCol = if (node.kind == NodeKind.TREE_YEW) "#c57f61" else "#cfa26d"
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
                    NodeKind.ORE_MITHRIL -> "#408ba8"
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
            node.kind == NodeKind.HERB_PATCH -> {
                drawRectI(canvas, sx - 5f, sy - 3f, 10f, 4f, "#28362a")
                drawRectI(canvas, sx - 3f, sy - 4f, 2f, 2f, "#3b573b")
                drawRectI(canvas, sx + 1f, sy - 3f, 2f, 2f, "#3b573b")
            }
        }
        return
    }

    when (node.kind) {
        NodeKind.TREE_OAK, NodeKind.TREE_YEW -> {
            val sprite = getTreeSprite(node.kind)
            canvas.drawBitmap(sprite, (sx - 21f).roundToInt().toFloat(), (sy - 64f).roundToInt().toFloat(), PixelPaints.bitmap)
        }
        NodeKind.ORE_COPPER, NodeKind.ORE_IRON, NodeKind.ORE_MITHRIL, NodeKind.ORE_OBSIDIAN -> {
            val oreCol = when (node.kind) {
                NodeKind.ORE_COPPER -> "#d97a45"
                NodeKind.ORE_IRON -> "#9aa5b4"
                NodeKind.ORE_MITHRIL -> "#5ec2e6"
                else -> "#8b5cf6"
            }
            drawRectI(canvas, sx - 13f, sy - 12f, 26f, 14f, "#3f434d")
            drawRectI(canvas, sx - 10f, sy - 18f, 20f, 12f, "#565c69")
            drawRectI(canvas, sx - 7f, sy - 14f, 5f, 5f, oreCol)
            drawRectI(canvas, sx + 2f, sy - 16f, 6f, 5f, oreCol)
            drawRectI(canvas, sx - 1f, sy - 9f, 4f, 4f, oreCol)
        }
        NodeKind.HERB_PATCH -> {
            drawRectI(canvas, sx - 7f, sy - 6f, 14f, 7f, "#2d5c3b")
            drawRectI(canvas, sx - 4f, sy - 8f, 3f, 3f, "#9ee8ff")
            drawRectI(canvas, sx + 2f, sy - 7f, 3f, 3f, "#9ee8ff")
        }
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
            drawRectI(canvas, sx - 12f, sy - 28f, 24f, 30f, "#474e5c")
        }
        NodeKind.TREASURE_CHEST -> {
            drawEllipseFill(canvas, sx, sy + 2f, 12f, 6f, Color.argb(89, 0, 0, 0))
            drawRectI(canvas, sx - 10f, sy - 13f, 20f, 14f, "#6b3e1e")
            drawRectI(canvas, sx - 10f, sy - 15f, 20f, 5f, "#8c532a")
            drawRectI(canvas, sx - 10f, sy - 10f, 20f, 2f, "#e5b94c")
            drawRectI(canvas, sx - 2f, sy - 11f, 4f, 5f, "#e5b94c")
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
    }
}

fun drawWorldNodeDynamic(
    canvas: Canvas,
    node: WorldNode,
    sx: Float,
    sy: Float,
    time: Float,
    darkness: Float = 0f,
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
            val pulse = 0.6f + 0.4f * sin(time * 3f)
            drawRectColorI(canvas, sx - 5f, sy - 24f, 10f, 14f, argbWithAlpha(parseHexColor("#60a5fa"), pulse))
        }
        node.kind == NodeKind.TREASURE_CHEST || node.kind == NodeKind.BANK_CHEST -> {
            if (sin(time * 4f + node.x.toFloat()) > 0.5f) {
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
        node.kind == NodeKind.LANTERN && darkness > 0.08f -> {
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
    }
}

fun drawWorldNode(
    canvas: Canvas,
    node: WorldNode,
    sx: Float,
    sy: Float,
    time: Float,
    darkness: Float = 0f,
) {
    if (node.respawnTimer > 0.0) return
    drawWorldNodeStatic(canvas, node, sx, sy, darkness > 0.08f)
    drawWorldNodeDynamic(canvas, node, sx, sy, time, darkness)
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
)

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

    if (mode == BuildingDrawMode.OVERLAY) {
        val ridgeZ = 41f + 24f
        if (b.kind == BuildingKind.SMITHY || b.kind == BuildingKind.APOTHECARY || b.kind == BuildingKind.CALDERA_HUT) {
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

    val shN = isoPt(-1.55, -1.55)
    val shE = isoPt(1.65, -1.55)
    val shS = isoPt(1.65, 1.65)
    val shW = isoPt(-1.55, 1.65)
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

    val th = BUILDING_THEMES.getValue(b.kind)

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
    val pH = 7f
    val pExt = 1.42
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
    val wExt = 1.3
    val wallBaseZ = pH
    val wallTopZ = pH + 34f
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
    val rExt = 1.46
    val eaveZ = wallTopZ - 1f
    val ridgeZ = wallTopZ + 24f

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
    if (b.kind == BuildingKind.SMITHY || b.kind == BuildingKind.APOTHECARY || b.kind == BuildingKind.CALDERA_HUT) {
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
        if (mode == BuildingDrawMode.FULL) {
            val smokeRise = ((time * 12f) % 14f).roundToInt().toFloat()
            val smokeOrigin = isoPt(0.58, -0.35, chTopZ + 3f)
            PixelPaints.fill.color = Color.argb(107, 203, 213, 225)
            canvas.drawRect(smokeOrigin.first - 2f, smokeOrigin.second - smokeRise, smokeOrigin.first + 3f, smokeOrigin.second - smokeRise + 4f, PixelPaints.fill)
        }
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
        }
    }
    if (activeBuilding == null && buildings.isNotEmpty()) {
        sb.append("|b").append(buildings.size)
        for (b in buildings) {
            if (b.discovered) sb.append('d').append(b.id)
        }
    }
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
            val depth = if (node.respawnTimer > 0.0) rx + ry - 0.15 else rx + ry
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
