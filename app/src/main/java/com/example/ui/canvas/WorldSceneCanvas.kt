package com.example.ui.canvas

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableLongState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import com.example.game.data.HOMESTEAD_PLOT_RADIUS
import com.example.game.data.getSeasonForDay
import com.example.game.data.getWorldAnomalyDef
import com.example.game.data.isFloraNodeKind
import com.example.game.engine.TrapPhase
import com.example.game.engine.getDayPhaseInfo
import com.example.game.engine.getTrapPhase
import com.example.game.model.GameSettings
import com.example.game.model.WorldAnomalyKind
import com.example.game.engine.GameWorldSession
import com.example.game.engine.isoToWorldRot
import com.example.game.engine.rotateGrid
import com.example.game.engine.worldToIsoRot
import com.example.game.model.BiomeId
import com.example.game.model.BladeOilKind
import com.example.game.model.BuffKind
import com.example.game.model.BuildingPortal
import com.example.game.model.CharacterAppearance
import com.example.game.model.CharacterGender
import com.example.game.model.CharacterOrigin
import com.example.game.model.CreatureDisposition
import com.example.game.model.Direction
import com.example.game.model.Enemy
import com.example.game.model.EquipSlot
import com.example.game.model.GameItem
import com.example.game.model.HairStyle
import com.example.game.model.ItemCategory
import com.example.game.model.ItemVisuals
import com.example.game.model.MaterialId
import com.example.game.model.NPC
import com.example.game.model.NodeKind
import com.example.game.model.NpcRole
import com.example.game.model.PlayerCorpse
import com.example.game.model.Season
import com.example.game.model.SkillId
import com.example.game.model.SpecialAmmoKind
import com.example.game.model.StealthEyeState
import com.example.game.model.TamedCompanion
import com.example.game.model.TelegraphShape
import com.example.game.model.TileType
import com.example.game.model.VisualStyle
import com.example.game.model.WeatherKind
import com.example.game.model.WorldNode
import com.example.game.model.ZonePortal
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

private data class FishingBobberState(
    val x: Double,
    val y: Double,
    val biteReady: Boolean,
)

private sealed class RenderItem(val depth: Double) {
    class Wall(depth: Double, val sx: Float, val sy: Float) : RenderItem(depth)
    class NodeFull(depth: Double, val sx: Float, val sy: Float, val node: WorldNode) : RenderItem(depth)
    class NodeOverlay(depth: Double, val sx: Float, val sy: Float, val node: WorldNode) : RenderItem(depth)
    class Exit(depth: Double, val sx: Float, val sy: Float) : RenderItem(depth)
    class Portal(depth: Double, val sx: Float, val sy: Float, val portal: ZonePortal) : RenderItem(depth)
    class BuildingFull(depth: Double, val sx: Float, val sy: Float, val building: BuildingPortal) : RenderItem(depth)
    class BuildingOverlay(depth: Double, val sx: Float, val sy: Float, val building: BuildingPortal) : RenderItem(depth)
    class NpcItem(depth: Double, val sx: Float, val sy: Float, val npc: NPC, val facingLeft: Boolean) : RenderItem(depth)
    class EnemyItem(depth: Double, val sx: Float, val sy: Float, val enemy: Enemy, val facingLeft: Boolean) : RenderItem(depth)
    class CompanionItem(depth: Double, val sx: Float, val sy: Float, val companion: TamedCompanion, val facingLeft: Boolean) : RenderItem(depth)
    class CorpseItem(depth: Double, val sx: Float, val sy: Float, val corpse: PlayerCorpse) : RenderItem(depth)
    class PlayerItem(depth: Double, val sx: Float, val sy: Float) : RenderItem(depth)
}

private data class DynEntityPos(
    val wx: Double,
    val wy: Double,
    val depth: Double,
    val ix: Float,
    val iy: Float,
)

private val renderQueue = ArrayList<RenderItem>(128)
private val visibleChunksScratch = ArrayList<StaticWorldChunk>(24)
private val dynamicEntitiesScratch = ArrayList<DynEntityPos>(64)
private val occluderKeysScratch = HashSet<Int>(128)
private val questMapScratch = HashMap<String, com.example.game.model.QuestProgress>(32)
private val questMarkersScratch = HashMap<String, Boolean>(24)
private val activeCluesScratch = ArrayList<com.example.game.model.TreasureMapClue>(8)
private var cachedLightBitmap: Bitmap? = null

private fun getLightBitmap(w: Int, h: Int): Bitmap {
    val existing = cachedLightBitmap
    if (existing != null && existing.width == w && existing.height == h) return existing
    return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also { cachedLightBitmap = it }
}

private val GHOST_SHROUD_EQUIP: Map<EquipSlot, GameItem> = mapOf(
    EquipSlot.CLOAK to GameItem(
        id = "ghost_shroud",
        templateId = "ghost_shroud",
        name = "Spirit Shroud",
        category = ItemCategory.EQUIPMENT,
        stackable = false,
        quantity = 1,
        baseValue = 0,
        description = "",
        visuals = ItemVisuals(
            archetype = com.example.game.model.ItemArchetype.CLOAK,
            material = MaterialId.OAK,
            style = VisualStyle.CLASSIC,
            trim = com.example.game.model.TrimStyle.NONE,
            dyeColor = "#e4e4e7",
        ),
    ),
)

private val dashTargetPaint = Paint().apply {
    style = Paint.Style.STROKE
    strokeWidth = 1.8f
    isAntiAlias = false
    pathEffect = DashPathEffect(floatArrayOf(4f, 3f), 0f)
    color = Color.argb(219, 245, 158, 11)
}

private val floatTextPaint = Paint().apply {
    isAntiAlias = false
    textAlign = Paint.Align.CENTER
    typeface = Typeface.MONOSPACE
    textSize = 12f
    isFakeBoldText = true
}

private val lightAdditivePaint = Paint().apply {
    isAntiAlias = true
    isFilterBitmap = true
    xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.ADD)
}

private fun isFacingLeftRotated(facing: Direction, rot: Int): Boolean {
    val fx = when (facing) {
        Direction.E, Direction.NE, Direction.SE -> 1.0
        Direction.W, Direction.NW, Direction.SW -> -1.0
        else -> 0.0
    }
    val fy = when (facing) {
        Direction.S, Direction.SE, Direction.SW -> 1.0
        Direction.N, Direction.NE, Direction.NW -> -1.0
        else -> 0.0
    }
    val (rx, ry) = rotateGrid(fx, fy, rot)
    val ix = rx - ry
    return if (ix != 0.0) ix < 0.0 else (rx + ry) < 0.0
}

private fun drawRadialLight(
    canvas: Canvas,
    x: Float,
    y: Float,
    radius: Float,
    r: Int,
    g: Int,
    b: Int,
    alpha: Float,
    additivePaint: Paint = lightAdditivePaint,
) {
    val effAlpha = minOf(1f, alpha * PixelRenderState.lightIntensity)
    val effRadius = radius * sqrt(PixelRenderState.lightIntensity)
    if (effAlpha <= 0.01f || effRadius <= 1f) return
    val cw = canvas.width
    val ch = canvas.height
    if (x + effRadius < 0f || x - effRadius > cw || y + effRadius < 0f || y - effRadius > ch) return
    val sprite = getRadialLightSprite(r, g, b)
    additivePaint.alpha = (effAlpha * 255f).roundToInt().coerceIn(0, 255)
    PixelPaints.tmpRectF.set(x - effRadius, y - effRadius, x + effRadius, y + effRadius)
    canvas.drawBitmap(sprite, null, PixelPaints.tmpRectF, additivePaint)
}

@Composable
fun WorldSceneCanvas(
    session: GameWorldSession,
    renderTick: MutableLongState,
    settings: GameSettings,
    onTapWorld: (Double, Double) -> Unit,
    onPinchZoom: (Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    var tapMarkerWorld by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    var tapMarkerUntilMs by remember { mutableLongStateOf(0L) }
    val animStartMs = remember { System.currentTimeMillis() }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                awaitEachGesture {
                    while (true) {
                        val event = awaitPointerEvent()
                        if (event.changes.count { it.pressed } >= 2) {
                            val zoomChange = event.calculateZoom()
                            if (abs(zoomChange - 1f) > 0.004f) {
                                onPinchZoom(zoomChange.toDouble())
                            }
                            event.changes.forEach { it.consume() }
                        }
                        if (event.changes.all { !it.pressed }) break
                    }
                }
            }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val zoom = session.cameraZoom.coerceIn(0.55, 2.2).toFloat()
                    val rot = ((session.cameraRot % 4) + 4) % 4
                    val p = session.player
                    val camIso = worldToIsoRot(p.x + 0.5, p.y + 0.5, rot)
                    val ix = (offset.x - size.width * 0.5f) / zoom + camIso.ix.toFloat()
                    val iy = (offset.y - size.height * 0.5f) / zoom + camIso.iy.toFloat()
                    val worldPt = isoToWorldRot(ix.toDouble(), iy.toDouble(), rot)
                    val wx = worldPt.wx - 0.5
                    val wy = worldPt.wy - 0.5
                    tapMarkerWorld = wx to wy
                    tapMarkerUntilMs = System.currentTimeMillis() + 650L
                    onTapWorld(wx, wy)
                }
            },
    ) {
        // Read renderTick so Canvas redraws at 60Hz cleanly without recomposing outer UI
        @Suppress("UNUSED_VARIABLE")
        val tick = renderTick.longValue
        val time = ((System.currentTimeMillis() - animStartMs) / 1000.0).toFloat()

        val zone = session.getZone()
        val map = session.getActiveMap()
        val activeBuilding = session.getCurrentBuilding()
        val nodes = session.getActiveNodes()
        val npcs = session.getActiveNpcs()
        val enemies = session.getActiveEnemies()

        if (session.worldTileChunkDirty) {
            invalidateMapChunks(zone.map)
            activeBuilding?.let { invalidateMapChunks(it.interiorMap) }
            invalidateNodeChunkCache(zone.nodes)
            invalidateNodeChunkCache(nodes)
            session.worldTileChunkDirty = false
        }

        questMapScratch.clear()
        for (q in session.quests) {
            questMapScratch[q.id] = q
        }
        questMarkersScratch.clear()
        for (n in npcs) {
            val qid = n.questId ?: continue
            val q = questMapScratch[qid]
            if (q != null && q.stage < 99) questMarkersScratch[n.id] = true
        }
        if (activeBuilding == null) {
            for (b in zone.buildings) {
                var hasQ = false
                for (n in zone.npcs) {
                    if (n.interiorId == b.interiorId && n.questId != null && (questMapScratch[n.questId]?.stage ?: 99) < 99) {
                        hasQ = true
                        break
                    }
                }
                if (hasQ) questMarkersScratch[b.id] = true
            }
        }
        val questMarkers = questMarkersScratch

        val hoverPos = if (System.currentTimeMillis() < tapMarkerUntilMs) tapMarkerWorld else null
        val fishingBobber = if (session.fishingPhase != "idle" && activeBuilding == null) {
            FishingBobberState(
                x = session.fishingSpotX,
                y = session.fishingSpotY,
                biteReady = session.fishingPhase == "bite",
            )
        } else null

        activeCluesScratch.clear()
        for (clue in session.player.treasureClues) {
            if (clue.zoneId == session.currentZone && clue.interiorId == session.currentInterior && clue.coordsRevealed) {
                activeCluesScratch.add(clue)
            }
        }
        val activeClues = activeCluesScratch

        val hasNightSight = session.player.activeBuffs.any { it.kind == BuffKind.NIGHT_SIGHT && it.remainingSec > 0.0 }
        val survLv = session.player.skills[SkillId.SURVIVAL] ?: 0.0

        val width = size.width.toInt().coerceAtLeast(1)
        val height = size.height.toInt().coerceAtLeast(1)

        drawIntoCanvas { composeCanvas ->
            val canvas = composeCanvas.nativeCanvas
            PixelRenderState.shadowFactor = (settings.shadowOpacity / 40f).coerceIn(0.2f, 2.5f)
            PixelRenderState.lightIntensity = (settings.lightingIntensity / 100f).coerceIn(0.4f, 2.2f)
            PixelRenderState.resolvedLoreShrines = session.player.resolvedLoreShrines
            PixelRenderState.currentSeason = getSeasonForDay(session.dayCount)
            PixelRenderState.homesteadTier = session.player.homesteadTier
            PixelRenderState.campStyle = session.player.campStyle
            PixelRenderState.houseMaterial = session.player.houseMaterial
            PixelRenderState.homesteadPrimaryColor = session.player.homesteadPrimaryColor
            PixelRenderState.homesteadRoofColor = session.player.homesteadRoofColor
            PixelRenderState.homesteadAccentColor = session.player.homesteadAccentColor

            val dayInfo = getDayPhaseInfo(session.timeOfDay)
            val darkness = if (activeBuilding != null) 0.55f else dayInfo.darkness.toFloat()
            val nightLit = darkness > 0.1f
            val zoom = session.cameraZoom.coerceIn(0.55, 2.2).toFloat()
            val rot = ((session.cameraRot % 4) + 4) % 4

            canvas.drawColor(parseHexColor("#0f1115"))

            val p = session.player
            val rawCamIso = worldToIsoRot(p.x + 0.5, p.y + 0.5, rot)
            val camIsoX = rawCamIso.ix.toFloat()
            val camIsoY = rawCamIso.iy.toFloat()
            val halfW = TILE_WF * 0.5f
            val halfH = TILE_HF * 0.5f

            fun rotDepth(wx: Double, wy: Double): Double {
                val (rx, ry) = rotateGrid(wx + 0.5, wy + 0.5, rot)
                return rx + ry
            }

            fun entityIsoF(wx: Double, wy: Double): Pair<Float, Float> {
                val pt = worldToIsoRot(wx + 0.5, wy + 0.5, rot)
                return pt.ix.toFloat() to pt.iy.toFloat()
            }

            canvas.save()
            canvas.translate((width * 0.5f).roundToInt().toFloat(), (height * 0.5f).roundToInt().toFloat())
            canvas.scale(zoom, zoom)
            canvas.translate(-camIsoX, -camIsoY)

            val viewHalfW = width / (2f * zoom) + 8f
            val viewHalfH = height / (2f * zoom) + 8f
            val cullW = viewHalfW + TILE_WF * 1.4f
            val cullTop = viewHalfH + TILE_HF * 2.5f
            val cullBot = viewHalfH + TILE_HF * 4.5f

            val userRenderDist = settings.renderDistance.coerceIn(12, 32)
            val viewportNeeded = ceil((viewHalfW / TILE_WF + viewHalfH / TILE_HF) * 1.05f).toInt() + 2
            val visRad = min(userRenderDist, max(12, viewportNeeded))
            val minX = max(0, floor(p.x - visRad).toInt())
            val maxX = min(map.width - 1, ceil(p.x + visRad).toInt())
            val minY = max(0, floor(p.y - visRad).toInt())
            val maxY = min(map.height - 1, ceil(p.y + visRad).toInt())
            val waterFrame = (time * 2.4f).toInt() and 3

            // 1. Gather visible terrain & static-object chunks
            val cMinX = max(0, floor(minX.toDouble() / NODE_CHUNK_SIZE).toInt())
            val cMaxX = min(floor((map.width - 1).toDouble() / NODE_CHUNK_SIZE).toInt(), floor(maxX.toDouble() / NODE_CHUNK_SIZE).toInt())
            val cMinY = max(0, floor(minY.toDouble() / NODE_CHUNK_SIZE).toInt())
            val cMaxY = min(floor((map.height - 1).toDouble() / NODE_CHUNK_SIZE).toInt(), floor(maxY.toDouble() / NODE_CHUNK_SIZE).toInt())

            visibleChunksScratch.clear()
            for (cy in cMinY..cMaxY) {
                for (cx in cMinX..cMaxX) {
                    val chunk = getWorldChunk(map, cx, cy, rot)
                    if (chunk.originX + chunk.width < camIsoX - viewHalfW ||
                        chunk.originX > camIsoX + viewHalfW ||
                        chunk.originY + chunk.height < camIsoY - viewHalfH ||
                        chunk.originY > camIsoY + viewHalfH
                    ) continue
                    visibleChunksScratch.add(chunk)
                }
            }
            visibleChunksScratch.sortBy { it.centerDepth }

            // 1a. Ground tile chunks
            for (chunk in visibleChunksScratch) {
                val bmp = getChunkGroundBitmap(map, chunk, waterFrame)
                canvas.drawBitmap(bmp, chunk.originX.toFloat(), chunk.originY.toFloat(), PixelPaints.bitmap)
            }

            // Tap target indicator diamond
            if (hoverPos != null) {
                val hx = floor(hoverPos.first + 0.5).toInt()
                val hy = floor(hoverPos.second + 0.5).toInt()
                if (hx in 0 until map.width && hy in 0 until map.height) {
                    val (ix, rawIy) = entityIsoF(hx.toDouble(), hy.toDouble())
                    val iy = rawIy - halfH
                    val pth = PixelPaints.path
                    pth.reset()
                    pth.moveTo(ix, iy)
                    pth.lineTo(ix + halfW, iy + halfH)
                    pth.lineTo(ix, iy + TILE_HF)
                    pth.lineTo(ix - halfW, iy + halfH)
                    pth.close()
                    PixelPaints.stroke.color = Color.argb(140, 200, 155, 60)
                    PixelPaints.stroke.strokeWidth = 1.5f
                    canvas.drawPath(pth, PixelPaints.stroke)
                }
            }

            // 1b. Static object chunks
            val nodeChunkMap = getNodeChunkMap(nodes)
            val buildings = zone.buildings
            for (chunk in visibleChunksScratch) {
                val chunkNodes = nodeChunkMap[(chunk.cy shl 10) or chunk.cx]
                val objBmp = getChunkObjectsBitmap(map, chunk, chunkNodes, buildings, activeBuilding, nightLit)
                if (objBmp != null) {
                    canvas.drawBitmap(objBmp, chunk.originX.toFloat(), chunk.originY.toFloat(), PixelPaints.bitmap)
                }
            }

            // 2. Treasure X-marks, Spyglass Pulses & Ground Loot
            if (activeClues.isNotEmpty()) {
                val pulse = 0.65f + 0.35f * sin(time * 3.6f)
                for (clue in activeClues) {
                    if (clue.x < minX - 2 || clue.x > maxX + 2 || clue.y < minY - 2 || clue.y > maxY + 2) continue
                    val (cx, cy) = entityIsoF(clue.x.toDouble(), clue.y.toDouble())
                    PixelPaints.stroke.color = Color.argb((0.85f * pulse * 255f).roundToInt(), 251, 191, 36)
                    PixelPaints.stroke.strokeWidth = 3f
                    canvas.drawLine(cx - 9f, cy - 5f, cx + 9f, cy + 5f, PixelPaints.stroke)
                    canvas.drawLine(cx + 9f, cy - 5f, cx - 9f, cy + 5f, PixelPaints.stroke)
                    PixelPaints.stroke.color = Color.argb((0.6f * pulse * 255f).roundToInt(), 254, 243, 199)
                    PixelPaints.stroke.strokeWidth = 1f
                    PixelPaints.rectF.set(cx - 14f, cy - 7f, cx + 14f, cy + 7f)
                    canvas.drawOval(PixelPaints.rectF, PixelPaints.stroke)
                    drawCachedLabel(canvas, clue.title, cx, cy - 12f, "#fde68a", 10f, true, "#0f1115")
                }
            }
            for (sp in session.spyglassPulses) {
                if (sp.zoneId != session.currentZone || sp.interiorId != session.currentInterior) continue
                val frac = (sp.elapsed / sp.duration).toFloat().coerceIn(0f, 1f)
                val (sx, sy) = entityIsoF(sp.x, sp.y)
                val rx = (sp.radius.toFloat() * frac * halfW * 0.65f).coerceAtLeast(12f)
                val ry = rx * 0.5f
                val alpha = ((1f - frac) * 210f).roundToInt().coerceIn(0, 255)
                PixelPaints.stroke.color = Color.argb(alpha, 56, 189, 248)
                PixelPaints.stroke.strokeWidth = 2.4f
                PixelPaints.rectF.set(sx - rx, sy - ry, sx + rx, sy + ry)
                canvas.drawOval(PixelPaints.rectF, PixelPaints.stroke)
                PixelPaints.stroke.color = Color.argb((alpha * 0.65f).roundToInt(), 251, 191, 36)
                PixelPaints.stroke.strokeWidth = 1.4f
                PixelPaints.rectF.set(sx - rx * 0.72f, sy - ry * 0.72f, sx + rx * 0.72f, sy + ry * 0.72f)
                canvas.drawOval(PixelPaints.rectF, PixelPaints.stroke)
            }
            for (gp in session.gathererSensePulses) {
                val frac = (gp.elapsedSec / gp.durationSec.coerceAtLeast(0.05)).toFloat().coerceIn(0f, 1f)
                val (sx, sy) = entityIsoF(gp.x, gp.y)
                val rx = (gp.maxRadius.toFloat() * frac * halfW * 0.68f).coerceAtLeast(14f)
                val ry = rx * 0.5f
                val alpha = ((1f - frac) * 225f).roundToInt().coerceIn(0, 255)
                PixelPaints.stroke.color = Color.argb(alpha, 52, 211, 153)
                PixelPaints.stroke.strokeWidth = 2.6f
                PixelPaints.rectF.set(sx - rx, sy - ry, sx + rx, sy + ry)
                canvas.drawOval(PixelPaints.rectF, PixelPaints.stroke)
                PixelPaints.stroke.color = Color.argb((alpha * 0.7f).roundToInt(), 253, 224, 71)
                PixelPaints.stroke.strokeWidth = 1.4f
                PixelPaints.rectF.set(sx - rx * 0.78f, sy - ry * 0.78f, sx + rx * 0.78f, sy + ry * 0.78f)
                canvas.drawOval(PixelPaints.rectF, PixelPaints.stroke)
            }

            for (bag in session.groundLoot) {
                if (bag.zoneId != session.currentZone || bag.interiorId != session.currentInterior) continue
                val (bx, by) = entityIsoF(bag.x, bag.y)
                PixelPaints.fill.color = parseHexColor("#8d5b34")
                val l = (bx - 6f).roundToInt().toFloat()
                val t = (by - 8f).roundToInt().toFloat()
                canvas.drawRect(l, t, l + 12f, t + 10f, PixelPaints.fill)
                PixelPaints.fill.color = parseHexColor("#e5b94c")
                val l2 = (bx - 3f).roundToInt().toFloat()
                val t2 = (by - 10f).roundToInt().toFloat()
                canvas.drawRect(l2, t2, l2 + 6f, t2 + 3f, PixelPaints.fill)
            }

            // 3. Layer Dynamic Elements & Occluding Foreground Props
            renderQueue.clear()
            dynamicEntitiesScratch.clear()
            occluderKeysScratch.clear()

            val visibleNodes = getVisibleNodes(nodes, minX - 4, maxX + 4, minY - 4, maxY + 4)

            if (activeBuilding != null) {
                val (ex, ey) = entityIsoF(activeBuilding.exitDoorX, activeBuilding.exitDoorY)
                renderQueue.add(RenderItem.Exit(rotDepth(activeBuilding.exitDoorX, activeBuilding.exitDoorY) - 0.1, ex, ey))
            } else {
                for (portal in zone.portals) {
                    if (portal.x < minX - 4 || portal.x > maxX + 4 || portal.y < minY - 4 || portal.y > maxY + 4) continue
                    val (pxP, pyP) = entityIsoF(portal.x.toDouble(), portal.y.toDouble())
                    renderQueue.add(RenderItem.Portal(rotDepth(portal.x.toDouble(), portal.y.toDouble()) - 0.2, pxP, pyP, portal))
                }
            }

            for (npc in npcs) {
                if (npc.dead) continue
                if (npc.x < minX - 2 || npc.x > maxX + 2 || npc.y < minY - 2 || npc.y > maxY + 2) continue
                val (nx, ny) = entityIsoF(npc.x, npc.y)
                val depth = rotDepth(npc.x, npc.y)
                dynamicEntitiesScratch.add(DynEntityPos(npc.x, npc.y, depth, nx, ny))
                renderQueue.add(RenderItem.NpcItem(depth, nx, ny, npc, isFacingLeftRotated(npc.facing, rot)))
            }

            for (enemy in enemies) {
                if (enemy.dead) continue
                if (enemy.x < minX - 2 || enemy.x > maxX + 2 || enemy.y < minY - 2 || enemy.y > maxY + 2) continue
                val (ex, ey) = entityIsoF(enemy.x, enemy.y)
                val dx = ex - camIsoX
                val dy = ey - camIsoY
                if (dx < -cullW - 24f || dx > cullW + 24f || dy < -cullTop - 40f || dy > cullBot + 64f) continue
                val depth = rotDepth(enemy.x, enemy.y)
                dynamicEntitiesScratch.add(DynEntityPos(enemy.x, enemy.y, depth, ex, ey))
                renderQueue.add(RenderItem.EnemyItem(depth, ex, ey, enemy, isFacingLeftRotated(enemy.facing, rot)))
            }

            for (corpse in session.corpses) {
                if (corpse.zoneId != session.currentZone || corpse.interiorId != session.currentInterior) continue
                val (cx, cy) = entityIsoF(corpse.x, corpse.y)
                val depth = rotDepth(corpse.x, corpse.y)
                dynamicEntitiesScratch.add(DynEntityPos(corpse.x, corpse.y, depth, cx, cy))
                renderQueue.add(RenderItem.CorpseItem(depth, cx, cy, corpse))
            }

            if (!p.isDead) {
                for (activeCompanion in p.companions) {
                    if (!activeCompanion.active) continue
                    val (cx, cy) = entityIsoF(activeCompanion.x, activeCompanion.y)
                    val cDepth = rotDepth(activeCompanion.x, activeCompanion.y)
                    dynamicEntitiesScratch.add(DynEntityPos(activeCompanion.x, activeCompanion.y, cDepth, cx, cy))
                    renderQueue.add(
                        RenderItem.CompanionItem(
                            cDepth,
                            cx,
                            cy,
                            activeCompanion,
                            isFacingLeftRotated(activeCompanion.facing, rot),
                        ),
                    )
                }
            }

            val (pIx, pIy) = entityIsoF(p.x, p.y)
            val playerDepth = rotDepth(p.x, p.y)
            dynamicEntitiesScratch.add(DynEntityPos(p.x, p.y, playerDepth, pIx, pIy))
            renderQueue.add(RenderItem.PlayerItem(playerDepth, pIx, pIy))

            // 2.5D Occluders immediately in front of dynamic entities
            for (ent in dynamicEntitiesScratch) {
                val ex0 = max(0, floor(ent.wx - 2.0).toInt())
                val ex1 = min(map.width - 1, ceil(ent.wx + 2.0).toInt())
                val ey0 = max(0, floor(ent.wy - 2.0).toInt())
                val ey1 = min(map.height - 1, ceil(ent.wy + 2.0).toInt())

                for (ty in ey0..ey1) {
                    val row = map.tiles[ty]
                    for (tx in ex0..ex1) {
                        if (row[tx] != TileType.WALL) continue
                        val wDepth = rotDepth(tx.toDouble(), ty.toDouble())
                        if (wDepth <= ent.depth) continue
                        val (wx, wy) = entityIsoF(tx.toDouble(), ty.toDouble())
                        if (abs(wx - ent.ix) > 42f || wy < ent.iy - 8f || wy > ent.iy + 52f) continue
                        val oKey = 10_000_000 + (ty shl 10) + tx
                        if (occluderKeysScratch.add(oKey)) {
                            renderQueue.add(RenderItem.Wall(wDepth, wx, wy - halfH))
                        }
                    }
                }

                if (activeBuilding == null) {
                    for (bIdx in buildings.indices) {
                        val b = buildings[bIdx]
                        if (abs(b.overworldX - ent.wx) > 3.5 || abs(b.overworldY - ent.wy) > 3.5) continue
                        val bDepth = rotDepth(b.overworldX.toDouble(), b.overworldY.toDouble()) + 0.05
                        if (bDepth <= ent.depth) continue
                        val (bx, by) = entityIsoF(b.overworldX.toDouble(), b.overworldY.toDouble())
                        if (abs(bx - ent.ix) > 96f || by < ent.iy - 14f || by > ent.iy + 125f) continue
                        val oKey = 20_000_000 + bIdx
                        if (occluderKeysScratch.add(oKey)) {
                            renderQueue.add(RenderItem.BuildingFull(bDepth, bx, by, b))
                        }
                    }
                }
            }

            for (nIdx in visibleNodes.indices) {
                val node = visibleNodes[nIdx]
                if (node.respawnTimer > 0.0 ||
                    isFloraNodeKind(node.kind) ||
                    node.kind == NodeKind.DECOR_FLOWERBED ||
                    node.kind == NodeKind.DECOR_RUG ||
                    node.kind == NodeKind.DECOR_BONES ||
                    node.kind == NodeKind.DECOR_RUBBLE ||
                    node.kind == NodeKind.PRESSURE_PLATE ||
                    node.kind == NodeKind.TRAP_SPIKE ||
                    node.kind == NodeKind.TRAP_DART ||
                    node.kind == NodeKind.TRAP_FLAME ||
                    (node.kind == NodeKind.CRACKED_WALL && node.unlocked) ||
                    (node.kind == NodeKind.DUNGEON_GATE && node.unlocked)
                ) continue
                val nDepth = rotDepth(node.x, node.y)
                var occludesAny = false
                var computed = false
                var nIx = 0f
                var nIy = 0f
                for (ent in dynamicEntitiesScratch) {
                    if (nDepth <= ent.depth) continue
                    if (abs(node.x - ent.wx) > 2.6 || abs(node.y - ent.wy) > 2.6) continue
                    if (!computed) {
                        val (ix, iy) = entityIsoF(node.x, node.y)
                        nIx = ix
                        nIy = iy
                        computed = true
                    }
                    if (abs(nIx - ent.ix) <= 38f && nIy >= ent.iy - 6f && nIy <= ent.iy + 74f) {
                        occludesAny = true
                        break
                    }
                }
                if (occludesAny) {
                    occluderKeysScratch.add(30_000_000 + nIdx)
                    renderQueue.add(RenderItem.NodeFull(nDepth, nIx, nIy, node))
                }
            }

            if (activeBuilding == null) {
                for (bIdx in buildings.indices) {
                    val b = buildings[bIdx]
                    if (b.overworldX < minX - 4 || b.overworldX > maxX + 4 || b.overworldY < minY - 4 || b.overworldY > maxY + 4) continue
                    if (occluderKeysScratch.contains(20_000_000 + bIdx)) continue
                    val hasSmoke = b.kind == com.example.game.model.BuildingKind.SMITHY ||
                        b.kind == com.example.game.model.BuildingKind.APOTHECARY ||
                        b.kind == com.example.game.model.BuildingKind.CALDERA_HUT ||
                        b.kind == com.example.game.model.BuildingKind.TAVERN ||
                        b.kind == com.example.game.model.BuildingKind.COTTAGE ||
                        b.kind == com.example.game.model.BuildingKind.HERMIT_SHACK ||
                        b.kind == com.example.game.model.BuildingKind.WOODLAND_HUT
                    if (!hasSmoke && questMarkers[b.id] != true) continue
                    val (bx, by) = entityIsoF(b.overworldX.toDouble(), b.overworldY.toDouble())
                    renderQueue.add(RenderItem.BuildingOverlay(rotDepth(b.overworldX.toDouble(), b.overworldY.toDouble()) + 0.06, bx, by, b))
                }
            }

            val senseActive = session.gathererSenseHighlightTimer > 0.0
            for (nIdx in visibleNodes.indices) {
                val node = visibleNodes[nIdx]
                if (node.respawnTimer > 0.0) continue
                val resSpec = com.example.game.data.getHarvestNodeSpec(node.kind)
                if (senseActive && resSpec != null) {
                    val distToPlayer = hypot(node.x - p.x, node.y - p.y)
                    if (distToPlayer <= session.gathererSenseRadius) {
                        val (bx, by) = entityIsoF(node.x, node.y)
                        val pulse = 0.65f + 0.35f * sin(time * 7.5f + node.x.toFloat())
                        val beaconColor = when {
                            node.isPristine -> parseHexColor("#fde047")
                            resSpec.isHighTier -> parseHexColor(resSpec.accentHex)
                            else -> parseHexColor("#34d399")
                        }
                        val ringW = if (node.isPristine) 19f else if (resSpec.isHighTier) 16f else 13f
                        val ringH = ringW * 0.5f
                        PixelPaints.stroke.color = argbWithAlpha(beaconColor, (0.55f + 0.38f * pulse))
                        PixelPaints.stroke.strokeWidth = if (node.isPristine) 2.2f else 1.6f
                        PixelPaints.rectF.set(bx - ringW, by - ringH, bx + ringW, by + ringH)
                        canvas.drawOval(PixelPaints.rectF, PixelPaints.stroke)
                        if (node.isPristine || resSpec.isHighTier) {
                            val pipY = by - (if (com.example.game.data.isTreeNodeKind(node.kind)) 48f else 24f) - sin(time * 5f + node.y.toFloat()) * 2.5f
                            PixelPaints.fill.color = argbWithAlpha(beaconColor, 0.92f)
                            canvas.drawRect(bx - 2f, pipY - 4f, bx + 2f, pipY + 2f, PixelPaints.fill)
                            canvas.drawRect(bx - 4f, pipY - 2f, bx + 4f, pipY, PixelPaints.fill)
                        }
                    }
                }
                if (occluderKeysScratch.contains(30_000_000 + nIdx)) continue
                if (node.x < minX - 2 || node.x > maxX + 2 || node.y < minY - 2 || node.y > maxY + 2) continue
                val needsHarvestDynamic = resSpec != null && (node.isPristine || node.hitShakeSec > 0.0 || node.hp < node.maxHp)
                if ((resSpec != null && !needsHarvestDynamic) ||
                    node.kind == NodeKind.REST_BED ||
                    node.kind == NodeKind.DECOR_WELL ||
                    node.kind == NodeKind.DECOR_SIGNPOST ||
                    node.kind == NodeKind.DECOR_PLANTER ||
                    node.kind == NodeKind.DECOR_HEDGE ||
                    node.kind == NodeKind.DECOR_SHADE_TREE ||
                    node.kind == NodeKind.DECOR_BENCH ||
                    node.kind == NodeKind.DECOR_BARRELS ||
                    node.kind == NodeKind.DECOR_TABLE ||
                    node.kind == NodeKind.DECOR_RACK_WEAPONS ||
                    node.kind == NodeKind.DECOR_ARMOR_STAND ||
                    node.kind == NodeKind.DECOR_BOOKCASE ||
                    node.kind == NodeKind.DECOR_PILLAR ||
                    node.kind == NodeKind.DECOR_BONES ||
                    node.kind == NodeKind.DECOR_RUBBLE ||
                    node.kind == NodeKind.DECOR_RUG ||
                    node.kind == NodeKind.DECOR_PEW ||
                    node.kind == NodeKind.DECOR_CRATES ||
                    (node.kind == NodeKind.LANTERN && darkness <= 0.08f && node.interiorId == null) ||
                    (node.kind == NodeKind.CRACKED_WALL && node.unlocked)
                ) continue
                val (nx, ny) = entityIsoF(node.x, node.y)
                val dx = nx - camIsoX
                val dy = ny - camIsoY
                if (dx < -cullW - 24f || dx > cullW + 24f || dy < -cullTop - 40f || dy > cullBot + 72f) continue
                val overlayDepthOffset = when (node.kind) {
                    NodeKind.PRESSURE_PLATE -> -0.25
                    NodeKind.TRAP_SPIKE, NodeKind.TRAP_DART, NodeKind.TRAP_FLAME ->
                        if (getTrapPhase(node, session.worldTimeSec) == TrapPhase.ACTIVE) 0.04 else -0.22
                    else -> 0.002
                }
                renderQueue.add(RenderItem.NodeOverlay(rotDepth(node.x, node.y) + overlayDepthOffset, nx, ny, node))
            }

            // Ground-Telegraphed Heavy Attacks & Boss AoE Zones (underneath entities)
            for (tg in session.groundTelegraphs) {
                if (tg.resolved || tg.zoneId != session.currentZone || tg.interiorId != session.currentInterior) continue
                val prog = (tg.elapsed / tg.duration.coerceAtLeast(0.05)).toFloat().coerceIn(0f, 1f)
                val baseColor = parseHexColor(tg.colorHex)
                val borderAlpha = 0.65f + 0.3f * sin(time * 16f)
                val fillPaint = PixelPaints.fill
                val strokePaint = PixelPaints.stroke
                val pth = PixelPaints.path

                when (tg.shape) {
                    TelegraphShape.CIRCLE -> {
                        val steps = 20
                        pth.reset()
                        for (s in 0..steps) {
                            val ang = (s.toDouble() / steps) * (PI * 2.0)
                            val (vx, vy) = entityIsoF(tg.targetX + cos(ang) * tg.radius, tg.targetY + sin(ang) * tg.radius)
                            if (s == 0) pth.moveTo(vx, vy + 2f) else pth.lineTo(vx, vy + 2f)
                        }
                        pth.close()
                        fillPaint.color = argbWithAlpha(baseColor, 0.17f)
                        canvas.drawPath(pth, fillPaint)
                        strokePaint.color = argbWithAlpha(baseColor, borderAlpha)
                        strokePaint.strokeWidth = 2.0f
                        canvas.drawPath(pth, strokePaint)

                        // Progress-filling inner circle
                        val innerR = tg.radius * prog.toDouble().coerceAtLeast(0.06)
                        pth.reset()
                        for (s in 0..steps) {
                            val ang = (s.toDouble() / steps) * (PI * 2.0)
                            val (vx, vy) = entityIsoF(tg.targetX + cos(ang) * innerR, tg.targetY + sin(ang) * innerR)
                            if (s == 0) pth.moveTo(vx, vy + 2f) else pth.lineTo(vx, vy + 2f)
                        }
                        pth.close()
                        fillPaint.color = argbWithAlpha(baseColor, 0.24f + prog * 0.28f)
                        canvas.drawPath(pth, fillPaint)
                    }
                    TelegraphShape.CONE -> {
                        val halfArc = tg.arcWidth * 0.5
                        val segs = 12
                        val (oxIso, oyIso) = entityIsoF(tg.x, tg.y)
                        pth.reset()
                        pth.moveTo(oxIso, oyIso + 2f)
                        for (s in 0..segs) {
                            val ang = tg.angle - halfArc + (s.toDouble() / segs) * tg.arcWidth
                            val (vx, vy) = entityIsoF(tg.x + cos(ang) * tg.radius, tg.y + sin(ang) * tg.radius)
                            pth.lineTo(vx, vy + 2f)
                        }
                        pth.close()
                        fillPaint.color = argbWithAlpha(baseColor, 0.16f)
                        canvas.drawPath(pth, fillPaint)
                        strokePaint.color = argbWithAlpha(baseColor, borderAlpha)
                        strokePaint.strokeWidth = 2.0f
                        canvas.drawPath(pth, strokePaint)

                        val innerR = tg.radius * prog.toDouble().coerceAtLeast(0.08)
                        pth.reset()
                        pth.moveTo(oxIso, oyIso + 2f)
                        for (s in 0..segs) {
                            val ang = tg.angle - halfArc + (s.toDouble() / segs) * tg.arcWidth
                            val (vx, vy) = entityIsoF(tg.x + cos(ang) * innerR, tg.y + sin(ang) * innerR)
                            pth.lineTo(vx, vy + 2f)
                        }
                        pth.close()
                        fillPaint.color = argbWithAlpha(baseColor, 0.24f + prog * 0.30f)
                        canvas.drawPath(pth, fillPaint)
                    }
                    TelegraphShape.LINE -> {
                        val ldx = tg.targetX - tg.x
                        val ldy = tg.targetY - tg.y
                        val len = hypot(ldx, ldy).coerceAtLeast(0.2)
                        val nx = -ldy / len * tg.radius
                        val ny = ldx / len * tg.radius
                        val (a1x, a1y) = entityIsoF(tg.x + nx, tg.y + ny)
                        val (a2x, a2y) = entityIsoF(tg.x - nx, tg.y - ny)
                        val (b2x, b2y) = entityIsoF(tg.targetX - nx, tg.targetY - ny)
                        val (b1x, b1y) = entityIsoF(tg.targetX + nx, tg.targetY + ny)
                        pth.reset()
                        pth.moveTo(a1x, a1y + 2f)
                        pth.lineTo(a2x, a2y + 2f)
                        pth.lineTo(b2x, b2y + 2f)
                        pth.lineTo(b1x, b1y + 2f)
                        pth.close()
                        fillPaint.color = argbWithAlpha(baseColor, 0.16f)
                        canvas.drawPath(pth, fillPaint)
                        strokePaint.color = argbWithAlpha(baseColor, borderAlpha)
                        strokePaint.strokeWidth = 2.0f
                        canvas.drawPath(pth, strokePaint)

                        val fillEndX = tg.x + ldx * prog.toDouble()
                        val fillEndY = tg.y + ldy * prog.toDouble()
                        val (f2x, f2y) = entityIsoF(fillEndX - nx, fillEndY - ny)
                        val (f1x, f1y) = entityIsoF(fillEndX + nx, fillEndY + ny)
                        pth.reset()
                        pth.moveTo(a1x, a1y + 2f)
                        pth.lineTo(a2x, a2y + 2f)
                        pth.lineTo(f2x, f2y + 2f)
                        pth.lineTo(f1x, f1y + 2f)
                        pth.close()
                        fillPaint.color = argbWithAlpha(baseColor, 0.25f + prog * 0.30f)
                        canvas.drawPath(pth, fillPaint)
                    }
                }
            }

            // Live 2.5D Homestead Deed Placement Footprint Survey Grid (9x9 plot, 3x3 foundation core, doorway marker)
            session.activeHomesteadPlacement?.takeIf {
                session.currentInterior == null && it.zoneId == session.currentZone
            }?.let { hp ->
                val fillPaint = PixelPaints.fill
                val strokePaint = PixelPaints.stroke
                val pth = PixelPaints.path
                val r = HOMESTEAD_PLOT_RADIUS
                val side = r * 2 + 1
                val pulse = 0.72f + 0.28f * sin(time * 6.5f)
                val emeraldCol = 0xFF10B981.toInt()
                val crimsonCol = 0xFFEF4444.toInt()
                val goldCol = 0xFFFBBF24.toInt()
                val cyanCol = 0xFF22D3EE.toInt()

                // 1. Per-tile isometric diamond fill & thin grid stroke
                var idx = 0
                for (dy in -r..r) {
                    for (dx in -r..r) {
                        val tx = (hp.centerX + dx).toDouble()
                        val ty = (hp.centerY + dy).toDouble()
                        val tileOk = hp.tileValidity.getOrElse(idx) { false }
                        idx++
                        val (c0x, c0y) = entityIsoF(tx - 0.48, ty - 0.48)
                        val (c1x, c1y) = entityIsoF(tx + 0.48, ty - 0.48)
                        val (c2x, c2y) = entityIsoF(tx + 0.48, ty + 0.48)
                        val (c3x, c3y) = entityIsoF(tx - 0.48, ty + 0.48)
                        pth.reset()
                        pth.moveTo(c0x, c0y + 2f)
                        pth.lineTo(c1x, c1y + 2f)
                        pth.lineTo(c2x, c2y + 2f)
                        pth.lineTo(c3x, c3y + 2f)
                        pth.close()
                        val tileCol = if (tileOk) emeraldCol else crimsonCol
                        val fillAlpha = if (tileOk) 0.22f else 0.34f
                        fillPaint.color = argbWithAlpha(tileCol, fillAlpha)
                        canvas.drawPath(pth, fillPaint)
                        strokePaint.color = argbWithAlpha(tileCol, if (tileOk) 0.45f else 0.65f)
                        strokePaint.strokeWidth = 1.0f
                        canvas.drawPath(pth, strokePaint)
                    }
                }

                // 2. Inner 3x3 Foundation Core outline (where tent/cottage/manor rises)
                val (f0x, f0y) = entityIsoF(hp.centerX - 1.5, hp.centerY - 1.5)
                val (f1x, f1y) = entityIsoF(hp.centerX + 1.5, hp.centerY - 1.5)
                val (f2x, f2y) = entityIsoF(hp.centerX + 1.5, hp.centerY + 1.5)
                val (f3x, f3y) = entityIsoF(hp.centerX - 1.5, hp.centerY + 1.5)
                pth.reset()
                pth.moveTo(f0x, f0y + 2f)
                pth.lineTo(f1x, f1y + 2f)
                pth.lineTo(f2x, f2y + 2f)
                pth.lineTo(f3x, f3y + 2f)
                pth.close()
                val coreCol = if (hp.valid) goldCol else crimsonCol
                fillPaint.color = argbWithAlpha(coreCol, 0.14f)
                canvas.drawPath(pth, fillPaint)
                strokePaint.color = argbWithAlpha(coreCol, 0.85f)
                strokePaint.strokeWidth = 2.0f
                canvas.drawPath(pth, strokePaint)

                // 3. Pulsing 9x9 outer perimeter frame
                val half = r + 0.5
                val (p0x, p0y) = entityIsoF(hp.centerX - half, hp.centerY - half)
                val (p1x, p1y) = entityIsoF(hp.centerX + half, hp.centerY - half)
                val (p2x, p2y) = entityIsoF(hp.centerX + half, hp.centerY + half)
                val (p3x, p3y) = entityIsoF(hp.centerX - half, hp.centerY + half)
                pth.reset()
                pth.moveTo(p0x, p0y + 2f)
                pth.lineTo(p1x, p1y + 2f)
                pth.lineTo(p2x, p2y + 2f)
                pth.lineTo(p3x, p3y + 2f)
                pth.close()
                strokePaint.color = argbWithAlpha(if (hp.valid) goldCol else crimsonCol, pulse)
                strokePaint.strokeWidth = 2.8f
                canvas.drawPath(pth, strokePaint)

                // 4. Front Door / Entry Mat marker at (centerX, centerY + 2)
                val doorX = hp.centerX.toDouble()
                val doorY = (hp.centerY + 2).toDouble()
                val (d0x, d0y) = entityIsoF(doorX - 0.45, doorY - 0.45)
                val (d1x, d1y) = entityIsoF(doorX + 0.45, doorY - 0.45)
                val (d2x, d2y) = entityIsoF(doorX + 0.45, doorY + 0.45)
                val (d3x, d3y) = entityIsoF(doorX - 0.45, doorY + 0.45)
                pth.reset()
                pth.moveTo(d0x, d0y + 2f)
                pth.lineTo(d1x, d1y + 2f)
                pth.lineTo(d2x, d2y + 2f)
                pth.lineTo(d3x, d3y + 2f)
                pth.close()
                fillPaint.color = argbWithAlpha(cyanCol, 0.38f)
                canvas.drawPath(pth, fillPaint)
                strokePaint.color = argbWithAlpha(cyanCol, pulse)
                strokePaint.strokeWidth = 2.2f
                canvas.drawPath(pth, strokePaint)
                // Keep side referenced for clarity
                if (side <= 0) Unit
            }

            // Target Lock Ring
            if (!p.isDead && session.lockedEnemyId != null) {
                val lockedTarget = enemies.firstOrNull { it.id == session.lockedEnemyId && !it.dead }
                if (lockedTarget != null) {
                    val (lx, ly) = entityIsoF(lockedTarget.x, lockedTarget.y)
                    val pulse = 1f + sin(time * 7f) * 0.08f
                    val rx = (if (lockedTarget.isBoss) 28f else 17f) * pulse
                    val ry = (if (lockedTarget.isBoss) 14f else 8.5f) * pulse
                    PixelPaints.rectF.set(lx - rx, ly + 2f - ry, lx + rx, ly + 2f + ry)
                    canvas.drawOval(PixelPaints.rectF, dashTargetPaint)
                }
            }

            renderQueue.sortBy { it.depth }
            val playerFacingLeft = isFacingLeftRotated(p.facing, rot)
            for (r in renderQueue) {
                when (r) {
                    is RenderItem.Wall -> drawWallBlock(canvas, r.sx, r.sy)
                    is RenderItem.NodeFull -> drawWorldNode(canvas, r.node, r.sx, r.sy, time, darkness, session.worldTimeSec)
                    is RenderItem.NodeOverlay -> drawWorldNodeDynamic(canvas, r.node, r.sx, r.sy, time, darkness, session.worldTimeSec)
                    is RenderItem.Exit -> drawInteriorExitMat(canvas, r.sx, r.sy, time)
                    is RenderItem.Portal -> drawZonePortal(canvas, r.portal, r.sx, r.sy, time)
                    is RenderItem.BuildingFull -> drawOverworldBuilding(canvas, r.building, r.sx, r.sy, darkness, time, questMarkers[r.building.id] == true, rot, BuildingDrawMode.FULL)
                    is RenderItem.BuildingOverlay -> drawOverworldBuilding(canvas, r.building, r.sx, r.sy, darkness, time, questMarkers[r.building.id] == true, rot, BuildingDrawMode.OVERLAY)
                    is RenderItem.NpcItem -> drawNPC(canvas, r.npc, r.sx, r.sy, questMarkers[r.npc.id] == true, time, r.facingLeft)
                    is RenderItem.EnemyItem -> drawEnemy(canvas, r.enemy, r.sx, r.sy, time, r.facingLeft)
                    is RenderItem.CompanionItem -> drawCompanion(canvas, r.companion, r.sx, r.sy, time, r.facingLeft)
                    is RenderItem.CorpseItem -> drawPlayerCorpse(canvas, r.corpse, r.sx, r.sy, time)
                    is RenderItem.PlayerItem -> {
                        if (p.isDead) {
                            val floatY = sin(time * 3f) * 3f
                            val ghostApp = CharacterAppearance(
                                name = "Spirit",
                                origin = CharacterOrigin.SQUIRE,
                                gender = p.appearance.gender,
                                skinColor = "#d4d4d8",
                                hairStyle = p.appearance.hairStyle,
                                hairColor = "#a1a1aa",
                                facialHair = p.appearance.facialHair,
                            )
                            canvas.saveLayerAlpha(null, (0.62f * 255f).roundToInt())
                            drawPixelCharacter(
                                canvas,
                                r.sx,
                                r.sy + floatY,
                                2.4f,
                                ghostApp,
                                GHOST_SHROUD_EQUIP,
                                CharacterDrawOptions(
                                    time = time,
                                    walkPhase = p.walkCycle.toFloat(),
                                    moveBlend = p.moveBlend.toFloat(),
                                    facingLeft = playerFacingLeft,
                                ),
                            )
                            canvas.restore()
                        } else {
                            val actDur = p.actionDuration ?: 0.25
                            // Parry Window & Counter-Riposte ground aura rings
                            if (p.parryWindowSec > 0.0) {
                                val st = PixelPaints.stroke
                                st.color = Color.argb(235, 125, 211, 252)
                                st.strokeWidth = 2.6f
                                PixelPaints.rectF.set(r.sx - 20f, r.sy + 2f - 10f, r.sx + 20f, r.sy + 2f + 10f)
                                canvas.drawOval(PixelPaints.rectF, st)
                            }
                            if (p.riposteReadySec > 0.0) {
                                val pulse = 1f + sin(time * 18f) * 0.1f
                                val st = PixelPaints.stroke
                                st.color = Color.argb(245, 251, 191, 36)
                                st.strokeWidth = 2.6f
                                PixelPaints.rectF.set(r.sx - 22f * pulse, r.sy + 2f - 11f * pulse, r.sx + 22f * pulse, r.sy + 2f + 11f * pulse)
                                canvas.drawOval(PixelPaints.rectF, st)
                            }
                            // Aether Ward translucent arcane shield ring
                            if (session.activeAetherWardTimer > 0.0 && session.activeAetherWardShield > 0.0) {
                                val wardFrac = if (session.activeAetherWardMax > 0.0) {
                                    (session.activeAetherWardShield / session.activeAetherWardMax).toFloat().coerceIn(0.2f, 1f)
                                } else 1f
                                val pulse = 1f + sin(time * 5.2f) * 0.05f
                                val rx = 24f * pulse
                                val ry = 12.5f * pulse
                                PixelPaints.fill.color = Color.argb((42f * wardFrac).roundToInt(), 56, 189, 248)
                                PixelPaints.rectF.set(r.sx - rx, r.sy + 1f - ry, r.sx + rx, r.sy + 1f + ry)
                                canvas.drawOval(PixelPaints.rectF, PixelPaints.fill)
                                val st = PixelPaints.stroke
                                st.color = Color.argb((190f * wardFrac + 35f).roundToInt().coerceIn(0, 255), 103, 232, 249)
                                st.strokeWidth = 2.1f
                                canvas.drawOval(PixelPaints.rectF, st)
                                // Orbiting rune sparks on the ward perimeter
                                for (k in 0..3) {
                                    val ang = time * 2.6f + k * (PI.toFloat() * 0.5f)
                                    val wx = r.sx + cos(ang) * rx
                                    val wy = r.sy - 10f + sin(ang) * (ry * 0.72f)
                                    PixelPaints.fill.color = Color.argb(215, 165, 243, 252)
                                    canvas.drawRect(wx - 1.5f, wy - 1.5f, wx + 1.5f, wy + 1.5f, PixelPaints.fill)
                                }
                            }
                            // Stealth shadow aura ring & crouched alpha silhouette
                            val isPlayerSneaking = session.isSneaking
                            if (isPlayerSneaking) {
                                val ringCol = when (session.stealthEyeState) {
                                    StealthEyeState.HIDDEN -> Color.argb(190, 129, 140, 248)
                                    StealthEyeState.SUSPICIOUS -> Color.argb(220, 251, 191, 36)
                                    StealthEyeState.SPOTTED -> Color.argb(235, 239, 68, 68)
                                }
                                val fillCol = when (session.stealthEyeState) {
                                    StealthEyeState.HIDDEN -> Color.argb(56, 49, 46, 129)
                                    StealthEyeState.SUSPICIOUS -> Color.argb(48, 180, 83, 9)
                                    StealthEyeState.SPOTTED -> Color.argb(56, 153, 27, 27)
                                }
                                val spulse = 1f + sin(time * 4.2f) * 0.04f
                                PixelPaints.rectF.set(
                                    r.sx - 21f * spulse,
                                    r.sy + 3f - 10.5f * spulse,
                                    r.sx + 21f * spulse,
                                    r.sy + 3f + 10.5f * spulse,
                                )
                                PixelPaints.fill.color = fillCol
                                canvas.drawOval(PixelPaints.rectF, PixelPaints.fill)
                                val st = PixelPaints.stroke
                                st.color = ringCol
                                st.strokeWidth = 1.9f
                                canvas.drawOval(PixelPaints.rectF, st)
                            }

                            val sneakAlpha = when {
                                session.stealthSmokeTimerSec > 0.0 -> 0.52f
                                isPlayerSneaking && session.stealthEyeState == StealthEyeState.HIDDEN -> 0.72f
                                isPlayerSneaking && session.stealthEyeState == StealthEyeState.SUSPICIOUS -> 0.86f
                                else -> 1.0f
                            }
                            val crouchOffsetY = if (isPlayerSneaking) 2.5f else 0f
                            if (sneakAlpha < 0.99f) {
                                canvas.saveLayerAlpha(null, (sneakAlpha * 255f).roundToInt().coerceIn(0, 255))
                            }
                            drawPixelCharacter(
                                canvas,
                                r.sx,
                                r.sy + crouchOffsetY,
                                2.4f,
                                p.appearance,
                                p.equipment,
                                CharacterDrawOptions(
                                    time = time,
                                    walkPhase = p.walkCycle.toFloat(),
                                    moveBlend = p.moveBlend.toFloat(),
                                    attackProgress = if (p.attackTimer > 0.0) (1.0 - p.attackTimer / actDur).toFloat() else 0f,
                                    actionKind = p.actionKind ?: com.example.game.model.ActionKind.MELEE,
                                    dodgeProgress = if (p.dodgeTimer > 0.0) (1.0 - p.dodgeTimer / 0.28).toFloat() else 0f,
                                    blocking = p.blocking,
                                    facingLeft = playerFacingLeft,
                                    hitFlash = p.hitFlash > 0.0,
                                ),
                            )
                            if (sneakAlpha < 0.99f) {
                                canvas.restore()
                            }

                            // Swirling Shadow Smoke Pellet puffs when vanished
                            if (session.stealthSmokeTimerSec > 0.0) {
                                for (k in 0..5) {
                                    val ang = time * 3.1f + k * (PI.toFloat() / 3f)
                                    val rad = 11f + (k % 3) * 5.5f
                                    val px = r.sx + cos(ang) * rad
                                    val py = r.sy - 8f - (k % 3) * 6f + sin(ang * 1.4f) * 4f
                                    PixelPaints.fill.color = if (k % 2 == 0) {
                                        Color.argb(145, 49, 46, 129)
                                    } else {
                                        Color.argb(125, 100, 116, 139)
                                    }
                                    canvas.drawCircle(px, py, 6.5f + (k % 2) * 2.5f, PixelPaints.fill)
                                }
                            }

                            // Crisp overhead pixel-art Stealth Eye glyph when sneaking
                            if (isPlayerSneaking) {
                                val ex = r.sx
                                val ey = r.sy - 56f
                                when (session.stealthEyeState) {
                                    StealthEyeState.HIDDEN -> {
                                        // Closed indigo stealth slit
                                        PixelPaints.fill.color = Color.argb(230, 15, 23, 42)
                                        canvas.drawRect(ex - 9f, ey - 3f, ex + 9f, ey + 3f, PixelPaints.fill)
                                        PixelPaints.fill.color = Color.argb(255, 129, 140, 248)
                                        canvas.drawRect(ex - 7f, ey - 1f, ex + 7f, ey + 1f, PixelPaints.fill)
                                        PixelPaints.fill.color = Color.argb(255, 199, 210, 254)
                                        canvas.drawRect(ex - 2f, ey - 1f, ex + 2f, ey + 1f, PixelPaints.fill)
                                    }
                                    StealthEyeState.SUSPICIOUS -> {
                                        // Half-open amber eye
                                        PixelPaints.fill.color = Color.argb(235, 28, 25, 23)
                                        canvas.drawRect(ex - 9f, ey - 4f, ex + 9f, ey + 4f, PixelPaints.fill)
                                        PixelPaints.fill.color = Color.argb(255, 251, 191, 36)
                                        canvas.drawRect(ex - 7f, ey - 2f, ex + 7f, ey + 2f, PixelPaints.fill)
                                        PixelPaints.fill.color = Color.argb(255, 30, 27, 75)
                                        canvas.drawRect(ex - 2f, ey - 2f, ex + 2f, ey + 2f, PixelPaints.fill)
                                    }
                                    StealthEyeState.SPOTTED -> {
                                        // Wide-open crimson eye
                                        PixelPaints.fill.color = Color.argb(240, 42, 12, 12)
                                        canvas.drawRect(ex - 10f, ey - 5f, ex + 10f, ey + 5f, PixelPaints.fill)
                                        PixelPaints.fill.color = Color.argb(255, 248, 113, 113)
                                        canvas.drawRect(ex - 8f, ey - 3f, ex + 8f, ey + 3f, PixelPaints.fill)
                                        PixelPaints.fill.color = Color.argb(255, 254, 242, 242)
                                        canvas.drawRect(ex - 4f, ey - 2f, ex + 4f, ey + 2f, PixelPaints.fill)
                                        PixelPaints.fill.color = Color.argb(255, 127, 29, 29)
                                        canvas.drawRect(ex - 1.5f, ey - 2f, ex + 1.5f, ey + 2f, PixelPaints.fill)
                                    }
                                }
                            }
                            // Clockwork Sentinel hovering brass drone construct
                            if (session.activeConstructTimer > 0.0) {
                                val orbit = time * 1.9f
                                val bob = sin(time * 4.5f) * 3.0f
                                val dx = r.sx + cos(orbit) * 22f
                                val dy = r.sy - 26f + sin(orbit) * 6.5f + bob
                                val shY = r.sy + 2f + sin(orbit) * 4.5f
                                drawEllipseFill(canvas, dx, shY, 5.5f, 2.5f, Color.argb(88, 0, 0, 0))
                                // Rotating brass gear wings
                                val gearAng = time * 5.2f
                                PixelPaints.fill.color = parseHexColor("#d97706")
                                for (g in 0..3) {
                                    val ga = gearAng + g * (PI.toFloat() * 0.5f)
                                    val gx = dx + cos(ga) * 6.5f
                                    val gy = dy + sin(ga) * 6.5f
                                    canvas.drawRect(gx - 1.5f, gy - 1.5f, gx + 1.5f, gy + 1.5f, PixelPaints.fill)
                                }
                                // Brass hull & glowing cyan optic
                                drawRectI(canvas, dx - 5f, dy - 5f, 10f, 10f, "#78350f")
                                drawRectI(canvas, dx - 4f, dy - 4f, 8f, 8f, "#d97706")
                                drawRectI(canvas, dx - 3f, dy - 3f, 6f, 2f, "#fbbf24")
                                drawRectI(canvas, dx - 2f, dy - 1f, 4f, 4f, "#0f172a")
                                val eyePulse = 0.7f + 0.3f * sin(time * 9f)
                                drawRectColorI(canvas, dx - 1.5f, dy - 0.5f, 3f, 3f, argbWithAlpha(parseHexColor("#38bdf8"), eyePulse))
                                if (sin(time * 16f) > 0f) {
                                    drawRectI(canvas, dx - 1f, dy + 5f, 2f, 2f, "#fde047")
                                }
                            }
                            // Active Blade Oil elemental shimmer specks around weapon side
                            if (p.activeBladeOil != BladeOilKind.NONE && p.bladeOilRemainingSec > 0.0) {
                                val oilColor = parseHexColor(p.activeBladeOil.colorHex)
                                val handSign = if (playerFacingLeft) -1f else 1f
                                for (k in 0..2) {
                                    val ang = time * 5.2f + k * 2.1f
                                    val ox = r.sx + handSign * 11f + cos(ang) * 4.5f
                                    val oy = r.sy - 18f + sin(ang * 1.3f) * 5.5f
                                    PixelPaints.fill.color = argbWithAlpha(oilColor, 0.85f)
                                    canvas.drawRect(ox - 1.3f, oy - 1.3f, ox + 1.3f, oy + 1.3f, PixelPaints.fill)
                                }
                            }
                            // Bow Draw-Charge gauge with Sweet-Spot highlight (0.50s..0.96s)
                            if (p.bowDrawing) {
                                val maxDraw = 1.20f
                                val drawFrac = (p.bowDrawSec.toFloat() / maxDraw).coerceIn(0f, 1f)
                                val inSweetSpot = p.bowDrawSec in 0.50..0.96
                                val barW = 36f
                                val bx = r.sx - barW * 0.5f
                                val by = r.sy - 48f
                                PixelPaints.fill.color = Color.argb(225, 14, 17, 23)
                                canvas.drawRect(bx - 1.5f, by - 1.5f, bx + barW + 1.5f, by + 5.5f, PixelPaints.fill)
                                // Sweet-spot zone backdrop
                                val sStart = bx + (0.50f / maxDraw) * barW
                                val sEnd = bx + (0.96f / maxDraw) * barW
                                PixelPaints.fill.color = Color.argb(120, 251, 191, 36)
                                canvas.drawRect(sStart, by, sEnd, by + 4f, PixelPaints.fill)
                                // Current draw fill
                                PixelPaints.fill.color = parseHexColor(if (inSweetSpot) "#fde047" else "#e2e8f0")
                                canvas.drawRect(bx, by, bx + barW * drawFrac, by + 4f, PixelPaints.fill)
                                if (inSweetSpot) {
                                    drawCachedLabel(canvas, "★", r.sx, by - 3f, "#fde047", 10f, true)
                                }
                            }
                        }
                    }
                }
            }
            renderQueue.clear()

            // 4. Projectiles & Particles
            for (proj in session.projectiles) {
                val (pxP, pyP) = entityIsoF(proj.x, proj.y)
                if (proj.isArrow) {
                    val (tx, ty) = entityIsoF(proj.x + proj.vx * 0.06, proj.y + proj.vy * 0.06)
                    val angDeg = (atan2((ty - pyP).toDouble(), (tx - pxP).toDouble()) * (180.0 / PI)).toFloat()
                    val ammoCol = if (proj.ammoKind != SpecialAmmoKind.STANDARD) proj.ammoKind.colorHex else proj.color.ifBlank { "#f8fafc" }
                    val heavyBolt = proj.piercing || proj.isWeakSpot
                    canvas.save()
                    canvas.translate(pxP, pyP - 14f)
                    canvas.rotate(angDeg)
                    if (heavyBolt || proj.ammoKind != SpecialAmmoKind.STANDARD) {
                        PixelPaints.fill.color = argbWithAlpha(parseHexColor(ammoCol), if (heavyBolt) 0.52f else 0.35f)
                        canvas.drawRect(-14f, -2.5f, 8f, 2.5f, PixelPaints.fill)
                    }
                    PixelPaints.fill.color = parseHexColor(if (heavyBolt) "#fef08a" else "#d6d3d1")
                    canvas.drawRect(if (heavyBolt) -9f else -7f, -1.1f, 5f, 1.1f, PixelPaints.fill)
                    PixelPaints.fill.color = parseHexColor(if (proj.isWeakSpot || proj.isCrit) "#fbbf24" else if (proj.ammoKind != SpecialAmmoKind.STANDARD) ammoCol else "#f87171")
                    canvas.drawRect(-10f, -2.3f, -6f, 2.3f, PixelPaints.fill)
                    PixelPaints.fill.color = parseHexColor(ammoCol)
                    canvas.drawRect(4f, -2.2f, if (heavyBolt) 9.5f else 8f, 2.2f, PixelPaints.fill)
                    canvas.restore()
                } else {
                    val colInt = parseHexColor(proj.color.ifBlank { "#38bdf8" })
                    val r = proj.radius.toFloat().coerceAtLeast(3.5f)
                    val cy = pyP - 12f
                    val (tx, ty) = entityIsoF(proj.x - proj.vx * 0.045, proj.y - proj.vy * 0.045)
                    // Pixel trailing spark
                    PixelPaints.fill.color = argbWithAlpha(colInt, 0.45f)
                    canvas.drawRect(tx - r * 0.65f, (ty - 12f) - r * 0.65f, tx + r * 0.65f, (ty - 12f) + r * 0.65f, PixelPaints.fill)
                    when (proj.school) {
                        com.example.game.model.SpellSchool.LIGHT -> {
                            // Crisp golden 4-point pixel star & white core
                            PixelPaints.fill.color = colInt
                            canvas.drawRect(pxP - r * 1.4f, cy - r * 0.45f, pxP + r * 1.4f, cy + r * 0.45f, PixelPaints.fill)
                            canvas.drawRect(pxP - r * 0.45f, cy - r * 1.4f, pxP + r * 0.45f, cy + r * 1.4f, PixelPaints.fill)
                            PixelPaints.fill.color = parseHexColor("#ffffff")
                            canvas.drawRect(pxP - r * 0.45f, cy - r * 0.45f, pxP + r * 0.45f, cy + r * 0.45f, PixelPaints.fill)
                        }
                        com.example.game.model.SpellSchool.SHADOW -> {
                            // Pulsing void ring around dark obsidian core
                            PixelPaints.fill.color = argbWithAlpha(colInt, 0.72f)
                            canvas.drawRect(pxP - r * 1.25f, cy - r * 1.25f, pxP + r * 1.25f, cy + r * 1.25f, PixelPaints.fill)
                            PixelPaints.fill.color = parseHexColor("#1e0936")
                            canvas.drawRect(pxP - r * 0.68f, cy - r * 0.68f, pxP + r * 0.68f, cy + r * 0.68f, PixelPaints.fill)
                            PixelPaints.fill.color = colInt
                            canvas.drawRect(pxP - r * 0.3f, cy - r * 0.3f, pxP + r * 0.3f, cy + r * 0.3f, PixelPaints.fill)
                        }
                        com.example.game.model.SpellSchool.UTILITY -> {
                            // Rotating cyan/indigo rune diamond
                            canvas.save()
                            canvas.translate(pxP, cy)
                            canvas.rotate(45f + time * 180f)
                            PixelPaints.fill.color = colInt
                            canvas.drawRect(-r, -r, r, r, PixelPaints.fill)
                            PixelPaints.fill.color = parseHexColor("#e0f2fe")
                            canvas.drawRect(-r * 0.45f, -r * 0.45f, r * 0.45f, r * 0.45f, PixelPaints.fill)
                            canvas.restore()
                        }
                        else -> {
                            // Elemental pixel orb with blazing highlight core
                            drawCircleFill(canvas, pxP, cy, r * 1.1f, colInt)
                            PixelPaints.fill.color = parseHexColor("#fef9c3")
                            canvas.drawRect(pxP - r * 0.45f, cy - r * 0.45f, pxP + r * 0.45f, cy + r * 0.45f, PixelPaints.fill)
                        }
                    }
                }
            }

            for (ptPart in session.particles) {
                val (pxP, pyP) = entityIsoF(ptPart.x, ptPart.y)
                PixelPaints.fill.color = parseHexColor(ptPart.color)
                val l = pxP
                val t = pyP - ptPart.z.toFloat()
                val s = ptPart.size.toFloat()
                canvas.drawRect(l, t, l + s, t + s, PixelPaints.fill)
            }

            // Fishing Bobber & Line
            if (fishingBobber != null && activeBuilding == null && !p.isDead) {
                val (casterX, casterY) = entityIsoF(p.x, p.y)
                val (bobX, bobY) = entityIsoF(fishingBobber.x, fishingBobber.y)
                val bobOsc = if (fishingBobber.biteReady) sin(time * 24f) * 3.2f + 1.5f else sin(time * 3.4f) * 1.1f

                val rippleSpeed = if (fishingBobber.biteReady) 2.4f else 0.9f
                for (r in 0..1) {
                    val phase = (time * rippleSpeed + r * 0.5f) % 1f
                    val rx = 5f + phase * (if (fishingBobber.biteReady) 16f else 11f)
                    val ry = rx * 0.52f
                    PixelPaints.stroke.color = if (fishingBobber.biteReady) {
                        Color.argb(((1f - phase) * 0.9f * 255f).roundToInt(), 125, 211, 252)
                    } else {
                        Color.argb(((1f - phase) * 0.55f * 255f).roundToInt(), 186, 230, 253)
                    }
                    PixelPaints.stroke.strokeWidth = if (fishingBobber.biteReady) 1.8f else 1.1f
                    PixelPaints.rectF.set(bobX - rx, bobY + 2f - ry, bobX + rx, bobY + 2f + ry)
                    canvas.drawOval(PixelPaints.rectF, PixelPaints.stroke)
                }

                val rodTipX = casterX + (if (playerFacingLeft) -10f else 10f)
                val rodTipY = casterY - 28f
                val midX = (rodTipX + bobX) * 0.5f
                val midY = max(rodTipY, bobY) * 0.35f + (rodTipY + bobY) * 0.32f + (if (fishingBobber.biteReady) 1f else 6f)
                val pth = PixelPaints.path
                pth.reset()
                pth.moveTo(rodTipX, rodTipY)
                pth.quadTo(midX, midY, bobX, bobY + bobOsc)
                PixelPaints.stroke.color = Color.argb(184, 226, 232, 240)
                PixelPaints.stroke.strokeWidth = 1f
                canvas.drawPath(pth, PixelPaints.stroke)

                drawRectI(canvas, bobX - 2f, bobY + bobOsc - 1f, 4f, 3f, "#f8fafc")
                drawRectI(canvas, bobX - 2f, bobY + bobOsc - 4f, 4f, 3f, if (fishingBobber.biteReady) "#fbbf24" else "#ef4444")
            }

            canvas.restore()

            // 5. Dynamic Day/Night & Point-Source Lightmap Compositing
            val rawAmb = if (activeBuilding != null) {
                val (ar, ag, ab) = activeBuilding.ambientRgb
                if (p.isDead) Triple(max(ar, 130), max(ag, 135), max(ab, 150)) else activeBuilding.ambientRgb
            } else {
                getAmbientLightRgb(session.timeOfDay, p.isDead)
            }
            val ambR = if (hasNightSight) max(rawAmb.first, 198) else rawAmb.first
            val ambG = if (hasNightSight) max(rawAmb.second, 212) else rawAmb.second
            val ambB = if (hasNightSight) max(rawAmb.third, 224) else rawAmb.third
            val needsLighting = ambR < 252 || ambG < 250 || ambB < 245 || darkness > 0.05f

            if (needsLighting && settings.fastLighting) {
                val lum = (ambR * 0.3f + ambG * 0.5f + ambB * 0.2f) / 255f
                val veilAlpha = min(0.72f, max(0.05f, (1f - lum) * 0.92f))
                PixelPaints.fill.color = Color.argb(
                    (veilAlpha * 255f).roundToInt(),
                    (ambR * 0.2f).roundToInt(),
                    (ambG * 0.2f).roundToInt(),
                    (ambB * 0.28f).roundToInt(),
                )
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), PixelPaints.fill)

                fun toScreenX(wx: Double, wy: Double): Float = width * 0.5f + (entityIsoF(wx, wy).first - camIsoX) * zoom
                fun toScreenY(wx: Double, wy: Double, zOff: Float = 0f): Float = height * 0.5f + (entityIsoF(wx, wy).second + zOff - camIsoY) * zoom
                val haloScale = zoom * 0.85f
                val pFlicker = 1f + sin(time * 7.3f) * 0.035f
                val pxS = toScreenX(p.x, p.y)
                val pyS = toScreenY(p.x, p.y, -16f)
                if (p.isDead) {
                    drawRadialLight(canvas, pxS, pyS, 140f * haloScale, 145, 200, 235, 0.26f)
                } else {
                    drawRadialLight(canvas, pxS, pyS, (140f + darkness * 45f) * haloScale * pFlicker, 255, 198, 128, 0.14f + darkness * 0.26f)
                }
                if (activeBuilding == null) {
                    for (portal in zone.portals) {
                        if (portal.x < minX - 4 || portal.x > maxX + 4 || portal.y < minY - 4 || portal.y > maxY + 4) continue
                        drawRadialLight(canvas, toScreenX(portal.x.toDouble(), portal.y.toDouble()), toScreenY(portal.x.toDouble(), portal.y.toDouble(), -8f), (96f + darkness * 28f) * haloScale, 82, 220, 175, 0.16f + darkness * 0.22f)
                    }
                }
                for (node in visibleNodes) {
                    if (node.respawnTimer > 0.0) continue
                    if (node.x < minX - 4 || node.x > maxX + 4 || node.y < minY - 4 || node.y > maxY + 4) continue
                    when (node.kind) {
                        NodeKind.LANTERN -> if (darkness > 0.05f || activeBuilding != null) drawRadialLight(canvas, toScreenX(node.x, node.y), toScreenY(node.x, node.y, -26f), (120f + darkness * 40f) * haloScale, 255, 176, 88, 0.18f + darkness * 0.28f)
                        NodeKind.ANVIL_FORGE -> drawRadialLight(canvas, toScreenX(node.x, node.y) - 8f * zoom, toScreenY(node.x, node.y, -20f), (125f + darkness * 30f) * haloScale, 255, 138, 62, 0.2f + darkness * 0.24f)
                        NodeKind.WAYSTONE, NodeKind.SHRINE -> drawRadialLight(canvas, toScreenX(node.x, node.y), toScreenY(node.x, node.y, -20f), 100f * haloScale, if (node.kind == NodeKind.WAYSTONE) 52 else 96, if (node.kind == NodeKind.WAYSTONE) 211 else 165, if (node.kind == NodeKind.WAYSTONE) 153 else 250, 0.18f + darkness * 0.22f)
                        NodeKind.CAMPFIRE -> drawRadialLight(canvas, toScreenX(node.x, node.y), toScreenY(node.x, node.y, -12f), (135f + darkness * 38f) * haloScale, 255, 164, 76, 0.22f + darkness * 0.3f)
                        NodeKind.CAMP_TENT -> drawRadialLight(canvas, toScreenX(node.x, node.y), toScreenY(node.x, node.y, -10f), (112f + darkness * 32f) * haloScale, 255, 188, 96, 0.18f + darkness * 0.26f)
                        NodeKind.RIFT_OBELISK -> drawRadialLight(canvas, toScreenX(node.x, node.y), toScreenY(node.x, node.y, -30f), (118f + darkness * 34f) * haloScale, 192, 132, 252, 0.22f + darkness * 0.28f)
                        NodeKind.ARENA_TOTEM -> drawRadialLight(canvas, toScreenX(node.x, node.y), toScreenY(node.x, node.y, -26f), (115f + darkness * 32f) * haloScale, 251, 146, 60, 0.22f + darkness * 0.28f)
                        NodeKind.FESTIVAL_SHRINE -> drawRadialLight(canvas, toScreenX(node.x, node.y), toScreenY(node.x, node.y, -22f), (125f + darkness * 36f) * haloScale, 253, 210, 118, 0.20f + darkness * 0.26f)
                        NodeKind.CARAVAN_WAGON -> drawRadialLight(canvas, toScreenX(node.x, node.y), toScreenY(node.x, node.y, -16f), (96f + darkness * 28f) * haloScale, 255, 188, 96, 0.18f + darkness * 0.24f)
                        NodeKind.COOKING_HEARTH -> drawRadialLight(canvas, toScreenX(node.x, node.y), toScreenY(node.x, node.y, -14f), (130f + darkness * 32f) * haloScale, 255, 152, 68, 0.22f + darkness * 0.26f)
                        NodeKind.DICE_TABLE -> drawRadialLight(canvas, toScreenX(node.x, node.y), toScreenY(node.x, node.y, -22f), (86f + darkness * 24f) * haloScale, 255, 204, 118, 0.18f + darkness * 0.22f)
                        NodeKind.ALCHEMY_TABLE -> drawRadialLight(canvas, toScreenX(node.x, node.y), toScreenY(node.x, node.y, -20f), 85f * haloScale, 168, 85, 247, 0.16f + darkness * 0.18f)
                        NodeKind.LORE_LECTERN -> drawRadialLight(canvas, toScreenX(node.x, node.y), toScreenY(node.x, node.y, -24f), 72f * haloScale, 253, 224, 71, 0.14f + darkness * 0.18f)
                        NodeKind.DUNGEON_LEVER -> drawRadialLight(canvas, toScreenX(node.x, node.y), toScreenY(node.x, node.y, -16f), 68f * haloScale, if (node.triggered) 52 else 251, if (node.triggered) 211 else 191, if (node.triggered) 153 else 36, 0.16f + darkness * 0.18f)
                        NodeKind.PRESSURE_PLATE -> if (node.triggered) drawRadialLight(canvas, toScreenX(node.x, node.y), toScreenY(node.x, node.y, -2f), 74f * haloScale, 34, 211, 238, 0.22f + darkness * 0.20f)
                        NodeKind.DUNGEON_GATE -> {
                            val (r, g, b) = when {
                                node.unlocked -> Triple(255, 196, 88)
                                node.requiresBossId != null -> Triple(192, 132, 252)
                                else -> Triple(251, 146, 60)
                            }
                            drawRadialLight(canvas, toScreenX(node.x, node.y), toScreenY(node.x, node.y, -22f), 96f * haloScale, r, g, b, 0.18f + darkness * 0.22f)
                        }
                        NodeKind.TRAP_FLAME -> {
                            when (getTrapPhase(node, session.worldTimeSec)) {
                                TrapPhase.TELEGRAPH -> drawRadialLight(canvas, toScreenX(node.x, node.y), toScreenY(node.x, node.y, -6f), 78f * haloScale, 249, 115, 22, 0.24f)
                                TrapPhase.ACTIVE -> drawRadialLight(canvas, toScreenX(node.x, node.y), toScreenY(node.x, node.y, -14f), 118f * haloScale, 255, 145, 48, 0.34f + darkness * 0.22f)
                                TrapPhase.IDLE -> Unit
                            }
                        }
                        NodeKind.TREASURE_CHEST -> if (node.relicLootId != null) drawRadialLight(canvas, toScreenX(node.x, node.y), toScreenY(node.x, node.y, -14f), 88f * haloScale, 253, 224, 71, 0.24f + darkness * 0.20f)
                        NodeKind.DECOR_SCONCE -> {
                            val iid = node.interiorId.orEmpty()
                            val (sr, sg, sb) = when {
                                iid.contains("ruins") || iid.contains("catacombs") || iid.contains("chapel") -> Triple(192, 132, 252)
                                iid.contains("coast") || iid.contains("secret") -> Triple(56, 189, 248)
                                else -> Triple(255, 178, 86)
                            }
                            drawRadialLight(canvas, toScreenX(node.x, node.y), toScreenY(node.x, node.y, -28f), 108f * haloScale, sr, sg, sb, 0.20f + darkness * 0.24f)
                        }
                        NodeKind.DECOR_CANDELABRA -> drawRadialLight(canvas, toScreenX(node.x, node.y), toScreenY(node.x, node.y, -30f), 96f * haloScale, 255, 206, 112, 0.18f + darkness * 0.22f)
                        NodeKind.DECOR_CRYSTAL -> {
                            val (cr, cg, cb) = when (node.biome) {
                                BiomeId.WOODS -> Triple(52, 211, 153)
                                BiomeId.CALDERA -> Triple(251, 146, 60)
                                BiomeId.RUINS -> Triple(192, 132, 252)
                                else -> Triple(56, 189, 248)
                            }
                            drawRadialLight(canvas, toScreenX(node.x, node.y), toScreenY(node.x, node.y, -16f), 88f * haloScale, cr, cg, cb, 0.18f + darkness * 0.20f)
                        }
                        NodeKind.DECOR_CAULDRON -> {
                            val (cr, cg, cb) = if (node.biome == BiomeId.CALDERA) Triple(251, 146, 60) else Triple(52, 211, 153)
                            drawRadialLight(canvas, toScreenX(node.x, node.y), toScreenY(node.x, node.y, -14f), 82f * haloScale, cr, cg, cb, 0.18f + darkness * 0.18f)
                        }
                        else -> {}
                    }
                    if (node.isPristine) {
                        val (pr, pg, pb) = when (node.kind) {
                            NodeKind.HERB_PATCH, NodeKind.ORE_MITHRIL, NodeKind.ORE_SILVER_CRYSTAL, NodeKind.FLORA_FROSTBLOOM -> Triple(56, 189, 248)
                            NodeKind.ORE_OBSIDIAN, NodeKind.FLORA_ASTRAL_LOTUS, NodeKind.TREE_ELDERWOOD -> Triple(192, 132, 252)
                            NodeKind.FLORA_EMBERCAP -> Triple(251, 146, 60)
                            NodeKind.FLORA_SILVERLEAF -> Triple(110, 231, 183)
                            else -> Triple(253, 224, 71)
                        }
                        drawRadialLight(canvas, toScreenX(node.x, node.y), toScreenY(node.x, node.y, -16f), 76f * haloScale, pr, pg, pb, 0.20f + darkness * 0.16f)
                    }
                }
                if (darkness > 0.12f) {
                    for (npc in npcs) {
                        if (npc.dead || npc.role != NpcRole.GUARD) continue
                        if (npc.x < minX - 4 || npc.x > maxX + 4 || npc.y < minY - 4 || npc.y > maxY + 4) continue
                        drawRadialLight(canvas, toScreenX(npc.x, npc.y), toScreenY(npc.x, npc.y, -18f), (96f + darkness * 26f) * haloScale, 255, 198, 112, 0.16f + darkness * 0.22f)
                    }
                }
                for (proj in session.projectiles) {
                    drawRadialLight(canvas, toScreenX(proj.x, proj.y), toScreenY(proj.x, proj.y, -12f), 68f * haloScale, if (proj.fromPlayer) 96 else 251, if (proj.fromPlayer) 175 else 146, if (proj.fromPlayer) 255 else 60, 0.32f)
                }
            } else if (needsLighting) {
                val ls = 0.33f
                val lw = max(120, ceil(width * ls).toInt())
                val lh = max(90, ceil(height * ls).toInt())
                val lBmp = getLightBitmap(lw, lh)
                val lCanvas = Canvas(lBmp)
                lBmp.eraseColor(Color.rgb(ambR, ambG, ambB))

                fun toLightX(wx: Double, wy: Double): Float = (width * 0.5f + (entityIsoF(wx, wy).first - camIsoX) * zoom) * ls
                fun toLightY(wx: Double, wy: Double, zOff: Float = 0f): Float = (height * 0.5f + (entityIsoF(wx, wy).second + zOff - camIsoY) * zoom) * ls
                val lightScale = zoom * ls

                val pFlicker = 1f + sin(time * 7.3f) * 0.035f + cos(time * 13.1f) * 0.02f
                val pxL = toLightX(p.x, p.y)
                val pyL = toLightY(p.x, p.y, -16f)
                if (p.isDead) {
                    drawRadialLight(lCanvas, pxL, pyL, 145f * lightScale, 145, 200, 235, 0.7f)
                } else {
                    drawRadialLight(lCanvas, pxL, pyL, (145f + darkness * 45f) * lightScale * pFlicker, 255, 198, 128, 0.25f + darkness * 0.72f)
                    val hasRuned = p.equipment[EquipSlot.WEAPON]?.visuals?.style == VisualStyle.RUNED ||
                        p.equipment[EquipSlot.CHEST]?.visuals?.style == VisualStyle.RUNED ||
                        p.equipment[EquipSlot.OFFHAND]?.visuals?.style == VisualStyle.RUNED ||
                        p.equipment[EquipSlot.NECKLACE]?.visuals?.style == VisualStyle.RUNED ||
                        p.equipment[EquipSlot.RING]?.visuals?.style == VisualStyle.RUNED ||
                        p.equipment[EquipSlot.WEAPON]?.visuals?.material == MaterialId.MITHRIL
                    if (hasRuned && darkness > 0.1f) {
                        drawRadialLight(lCanvas, pxL, pyL, 85f * lightScale, 125, 211, 252, 0.28f * darkness)
                    }
                }

                if (activeBuilding == null) {
                    for (portal in zone.portals) {
                        if (portal.x < minX - 4 || portal.x > maxX + 4 || portal.y < minY - 4 || portal.y > maxY + 4) continue
                        drawRadialLight(lCanvas, toLightX(portal.x.toDouble(), portal.y.toDouble()), toLightY(portal.x.toDouble(), portal.y.toDouble(), -8f), (105f + darkness * 35f) * lightScale, 82, 220, 175, 0.25f + darkness * 0.45f)
                    }
                    if (darkness > 0.1f) {
                        for (b in buildings) {
                            if (b.id == "bldg_homestead" && p.homesteadTier < 2) continue
                            if (b.overworldX < minX - 4 || b.overworldX > maxX + 4 || b.overworldY < minY - 4 || b.overworldY > maxY + 4) continue
                            val bx = toLightX(b.doorX.toDouble(), b.doorY - 0.35)
                            val by = toLightY(b.doorX.toDouble(), b.doorY - 0.35, -14f)
                            val sxSide = toLightX(b.overworldX + 1.8, b.overworldY.toDouble())
                            val sySide = toLightY(b.overworldX + 1.8, b.overworldY.toDouble(), -14f)
                            val (lr, lg, lb) = when (b.kind) {
                                com.example.game.model.BuildingKind.APOTHECARY -> Triple(125, 211, 252)
                                com.example.game.model.BuildingKind.SANCTUARY,
                                com.example.game.model.BuildingKind.CAVE_GROTTO -> Triple(110, 231, 183)
                                com.example.game.model.BuildingKind.DUNGEON_CRYPT -> Triple(192, 132, 252)
                                com.example.game.model.BuildingKind.SECRET_SANCTUM -> Triple(103, 232, 249)
                                com.example.game.model.BuildingKind.STONE_RUIN -> Triple(163, 230, 53)
                                else -> Triple(255, 192, 112)
                            }
                            drawRadialLight(lCanvas, bx, by, (115f + darkness * 42f) * lightScale, lr, lg, lb, 0.48f * darkness)
                            drawRadialLight(lCanvas, sxSide, sySide, (82f + darkness * 28f) * lightScale, lr, lg, lb, 0.32f * darkness)
                        }
                    }
                }
                if (darkness > 0.12f) {
                    for (npc in npcs) {
                        if (npc.dead || npc.role != NpcRole.GUARD) continue
                        if (npc.x < minX - 4 || npc.x > maxX + 4 || npc.y < minY - 4 || npc.y > maxY + 4) continue
                        val gFlk = 1f + sin(time * 8.4f + npc.x.toFloat()) * 0.04f
                        drawRadialLight(lCanvas, toLightX(npc.x, npc.y), toLightY(npc.x, npc.y, -18f), (104f + darkness * 30f) * lightScale * gFlk, 255, 198, 112, 0.34f + darkness * 0.42f)
                    }
                }

                for (node in visibleNodes) {
                    if (node.respawnTimer > 0.0) continue
                    if (node.x < minX - 4 || node.x > maxX + 4 || node.y < minY - 4 || node.y > maxY + 4) continue
                    val nx = toLightX(node.x, node.y)
                    val ny = toLightY(node.x, node.y, -20f)
                    when (node.kind) {
                        NodeKind.LANTERN -> if (darkness > 0.05f || activeBuilding != null) {
                            val flk = 1f + sin(time * 9.5f + node.x.toFloat() * 1.9f + node.y.toFloat()) * 0.055f
                            drawRadialLight(lCanvas, nx, ny - 6f * lightScale, (130f + darkness * 48f) * lightScale * flk, 255, 176, 88, 0.3f + darkness * 0.65f)
                        }
                        NodeKind.ANVIL_FORGE -> {
                            val flk = 1f + sin(time * 11f + node.x.toFloat()) * 0.06f
                            drawRadialLight(lCanvas, nx - 8f * lightScale, ny, (135f + darkness * 35f) * lightScale * flk, 255, 138, 62, 0.45f + darkness * 0.5f)
                        }
                        NodeKind.WAYSTONE -> {
                            val pulse = 0.75f + 0.25f * sin(time * 2.8f + node.x.toFloat())
                            drawRadialLight(lCanvas, nx, ny, (105f + darkness * 35f) * lightScale, 52, 211, 153, (0.28f + darkness * 0.55f) * pulse)
                        }
                        NodeKind.SHRINE -> {
                            val pulse = 0.75f + 0.25f * sin(time * 3f)
                            drawRadialLight(lCanvas, nx, ny, (115f + darkness * 40f) * lightScale, 96, 165, 250, (0.3f + darkness * 0.58f) * pulse)
                        }
                        NodeKind.TREASURE_CHEST -> {
                            if (node.relicLootId != null) {
                                val pulse = 0.8f + 0.2f * sin(time * 4.5f)
                                drawRadialLight(lCanvas, nx, ny + 4f * lightScale, 95f * lightScale * pulse, 253, 224, 71, 0.48f + darkness * 0.36f)
                            } else if (darkness > 0.15f) {
                                drawRadialLight(lCanvas, nx, ny + 8f * lightScale, 55f * lightScale, 250, 204, 85, 0.35f * darkness)
                            }
                        }
                        NodeKind.ORE_MITHRIL, NodeKind.ORE_SILVER_CRYSTAL -> if (darkness > 0.12f) drawRadialLight(lCanvas, nx, ny + 6f * lightScale, 58f * lightScale, 94, 194, 230, 0.42f * darkness)
                        NodeKind.ORE_OBSIDIAN, NodeKind.TREE_ELDERWOOD -> if (darkness > 0.12f) drawRadialLight(lCanvas, nx, ny + 6f * lightScale, 58f * lightScale, 155, 108, 246, 0.45f * darkness)
                        NodeKind.ORE_STAR_QUARTZ -> if (darkness > 0.10f) drawRadialLight(lCanvas, nx, ny + 6f * lightScale, 68f * lightScale, 253, 224, 71, 0.48f * darkness)
                        NodeKind.HERB_PATCH, NodeKind.FLORA_FROSTBLOOM -> if (darkness > 0.2f) drawRadialLight(lCanvas, nx, ny + 10f * lightScale, 44f * lightScale, 158, 232, 255, 0.30f * darkness)
                        NodeKind.FLORA_EMBERCAP -> if (darkness > 0.15f) drawRadialLight(lCanvas, nx, ny + 10f * lightScale, 48f * lightScale, 251, 146, 60, 0.36f * darkness)
                        NodeKind.FLORA_ASTRAL_LOTUS -> if (darkness > 0.12f) drawRadialLight(lCanvas, nx, ny + 10f * lightScale, 54f * lightScale, 232, 121, 249, 0.42f * darkness)
                        NodeKind.CAMPFIRE -> {
                            val flk = 1f + sin(time * 11.5f + node.x.toFloat()) * 0.06f
                            drawRadialLight(lCanvas, nx, ny + 6f * lightScale, (138f + darkness * 42f) * lightScale * flk, 255, 162, 74, 0.42f + darkness * 0.55f)
                        }
                        NodeKind.CAMP_TENT -> {
                            val flk = 1f + sin(time * 8.5f + node.x.toFloat()) * 0.04f
                            drawRadialLight(lCanvas, nx, ny + 8f * lightScale, (118f + darkness * 34f) * lightScale * flk, 255, 192, 102, 0.34f + darkness * 0.46f)
                        }
                        NodeKind.RIFT_OBELISK -> {
                            val pulse = 0.8f + 0.2f * sin(time * 4.5f + node.x.toFloat())
                            drawRadialLight(lCanvas, nx, ny - 10f * lightScale, (124f + darkness * 38f) * lightScale * pulse, 192, 132, 252, 0.36f + darkness * 0.50f)
                        }
                        NodeKind.ARENA_TOTEM -> {
                            val flk = 1f + sin(time * 11f + node.x.toFloat()) * 0.06f
                            drawRadialLight(lCanvas, nx, ny - 8f * lightScale, (124f + darkness * 36f) * lightScale * flk, 255, 148, 64, 0.38f + darkness * 0.52f)
                        }
                        NodeKind.FESTIVAL_SHRINE -> {
                            val pulse = 0.85f + 0.15f * sin(time * 3.8f)
                            drawRadialLight(lCanvas, nx, ny - 4f * lightScale, (132f + darkness * 40f) * lightScale * pulse, 255, 212, 122, 0.34f + darkness * 0.48f)
                        }
                        NodeKind.CARAVAN_WAGON -> {
                            val flk = 1f + sin(time * 9f + node.x.toFloat()) * 0.04f
                            drawRadialLight(lCanvas, nx + 6f * lightScale, ny + 2f * lightScale, (104f + darkness * 30f) * lightScale * flk, 255, 188, 96, 0.32f + darkness * 0.46f)
                        }
                        NodeKind.COOKING_HEARTH -> {
                            val flk = 1f + sin(time * 10.5f + node.x.toFloat()) * 0.05f
                            drawRadialLight(lCanvas, nx, ny + 5f * lightScale, (135f + darkness * 36f) * lightScale * flk, 255, 152, 68, 0.46f + darkness * 0.48f)
                        }
                        NodeKind.DICE_TABLE -> {
                            val flk = 1f + sin(time * 11.2f + node.x.toFloat()) * 0.045f
                            drawRadialLight(lCanvas, nx - 6f * lightScale, ny - 2f * lightScale, (88f + darkness * 26f) * lightScale * flk, 255, 206, 118, 0.38f + darkness * 0.34f)
                        }
                        NodeKind.ALCHEMY_TABLE -> {
                            val pulse = 0.8f + 0.2f * sin(time * 4.2f)
                            drawRadialLight(lCanvas, nx, ny, 88f * lightScale * pulse, 168, 85, 247, 0.28f + darkness * 0.32f)
                        }
                        NodeKind.LORE_LECTERN -> {
                            drawRadialLight(lCanvas, nx, ny - 4f * lightScale, 74f * lightScale, 253, 224, 71, 0.25f + darkness * 0.35f)
                        }
                        NodeKind.DUNGEON_LEVER -> {
                            val pulse = 0.8f + 0.2f * sin(time * 5.2f)
                            val (r, g, b) = if (node.triggered) Triple(52, 211, 153) else Triple(251, 191, 36)
                            drawRadialLight(lCanvas, nx, ny + 4f * lightScale, 72f * lightScale * pulse, r, g, b, 0.32f + darkness * 0.34f)
                        }
                        NodeKind.PRESSURE_PLATE -> {
                            if (node.triggered) {
                                val pulse = 0.82f + 0.18f * sin(time * 5.0f)
                                drawRadialLight(lCanvas, nx, ny + 18f * lightScale, 80f * lightScale * pulse, 34, 211, 238, 0.42f + darkness * 0.32f)
                            }
                        }
                        NodeKind.DUNGEON_GATE -> {
                            val pulse = 0.85f + 0.15f * sin(time * 6f)
                            val (r, g, b) = when {
                                node.unlocked -> Triple(255, 196, 88)
                                node.requiresBossId != null -> Triple(192, 132, 252)
                                else -> Triple(251, 146, 60)
                            }
                            drawRadialLight(lCanvas, nx, ny - 2f * lightScale, 108f * lightScale * pulse, r, g, b, 0.38f + darkness * 0.38f)
                        }
                        NodeKind.TRAP_FLAME -> {
                            when (getTrapPhase(node, session.worldTimeSec)) {
                                TrapPhase.TELEGRAPH -> drawRadialLight(lCanvas, nx, ny + 14f * lightScale, 82f * lightScale, 249, 115, 22, 0.48f)
                                TrapPhase.ACTIVE -> {
                                    val flk = 1f + sin(time * 18f + node.x.toFloat()) * 0.08f
                                    drawRadialLight(lCanvas, nx, ny + 6f * lightScale, 128f * lightScale * flk, 255, 145, 48, 0.72f + darkness * 0.25f)
                                }
                                TrapPhase.IDLE -> Unit
                            }
                        }
                        NodeKind.TRAP_DART -> {
                            if (getTrapPhase(node, session.worldTimeSec) == TrapPhase.ACTIVE) {
                                drawRadialLight(lCanvas, nx, ny + 12f * lightScale, 68f * lightScale, 74, 222, 128, 0.46f)
                            }
                        }
                        NodeKind.DECOR_SCONCE -> {
                            val iid = node.interiorId.orEmpty()
                            val flk = 1f + sin(time * 10.4f + node.x.toFloat() * 1.7f + node.y.toFloat()) * 0.055f
                            val (sr, sg, sb) = when {
                                iid.contains("ruins") || iid.contains("catacombs") || iid.contains("chapel") -> Triple(192, 132, 252)
                                iid.contains("coast") || iid.contains("secret") -> Triple(56, 189, 248)
                                else -> Triple(255, 178, 86)
                            }
                            drawRadialLight(lCanvas, nx, ny - 10f * lightScale, 118f * lightScale * flk, sr, sg, sb, 0.36f + darkness * 0.56f)
                        }
                        NodeKind.DECOR_CANDELABRA -> {
                            val flk = 1f + cos(time * 9.2f + node.x.toFloat() + node.y.toFloat()) * 0.045f
                            drawRadialLight(lCanvas, nx, ny - 12f * lightScale, 108f * lightScale * flk, 255, 206, 112, 0.34f + darkness * 0.52f)
                        }
                        NodeKind.DECOR_CRYSTAL -> {
                            val pulse = 0.84f + 0.16f * sin(time * 3.4f + node.x.toFloat())
                            val (cr, cg, cb) = when (node.biome) {
                                BiomeId.WOODS -> Triple(52, 211, 153)
                                BiomeId.CALDERA -> Triple(251, 146, 60)
                                BiomeId.RUINS -> Triple(192, 132, 252)
                                else -> Triple(56, 189, 248)
                            }
                            drawRadialLight(lCanvas, nx, ny + 4f * lightScale, 92f * lightScale * pulse, cr, cg, cb, 0.34f + darkness * 0.44f)
                        }
                        NodeKind.DECOR_CAULDRON -> {
                            val flk = 0.88f + 0.12f * sin(time * 6.5f + node.x.toFloat())
                            val (cr, cg, cb) = if (node.biome == BiomeId.CALDERA) Triple(251, 146, 60) else Triple(52, 211, 153)
                            drawRadialLight(lCanvas, nx, ny + 5f * lightScale, 84f * lightScale * flk, cr, cg, cb, 0.32f + darkness * 0.40f)
                        }
                        else -> {}
                    }
                    if (node.isPristine) {
                        val pulse = 0.78f + 0.22f * sin(time * 4.8f + node.x.toFloat())
                        val (pr, pg, pb) = when (node.kind) {
                            NodeKind.HERB_PATCH, NodeKind.ORE_MITHRIL, NodeKind.ORE_SILVER_CRYSTAL, NodeKind.FLORA_FROSTBLOOM -> Triple(56, 189, 248)
                            NodeKind.ORE_OBSIDIAN, NodeKind.FLORA_ASTRAL_LOTUS, NodeKind.TREE_ELDERWOOD -> Triple(192, 132, 252)
                            NodeKind.FLORA_EMBERCAP -> Triple(251, 146, 60)
                            NodeKind.FLORA_SILVERLEAF -> Triple(110, 231, 183)
                            else -> Triple(253, 224, 71)
                        }
                        drawRadialLight(lCanvas, nx, ny + 4f * lightScale, 84f * lightScale * pulse, pr, pg, pb, 0.36f + darkness * 0.34f)
                    }
                }

                if (darkness > 0.15f) {
                    for (npc in npcs) {
                        if (npc.dead) continue
                        if (npc.x < minX - 2 || npc.x > maxX + 2 || npc.y < minY - 2 || npc.y > maxY + 2) continue
                        val nx = toLightX(npc.x, npc.y)
                        val ny = toLightY(npc.x, npc.y, -16f)
                        if (npc.role == NpcRole.HEALER) {
                            drawRadialLight(lCanvas, nx, ny, 92f * lightScale, 74, 222, 168, 0.48f * darkness)
                        } else {
                            drawRadialLight(lCanvas, nx, ny, 60f * lightScale, 255, 205, 140, 0.25f * darkness)
                        }
                    }
                }

                for (en in enemies) {
                    if (en.dead) continue
                    if (en.x < minX - 3 || en.x > maxX + 3 || en.y < minY - 3 || en.y > maxY + 3) continue
                    val lx = toLightX(en.x, en.y)
                    val ly = toLightY(en.x, en.y, -14f)
                    when (en.kind) {
                        com.example.game.model.EnemyKind.LICH_LORD -> drawRadialLight(lCanvas, lx, toLightY(en.x, en.y, -18f), 115f * lightScale, 168, 85, 247, 0.55f + darkness * 0.35f)
                        com.example.game.model.EnemyKind.LUMIMOTH -> if (darkness > 0.1f) drawRadialLight(lCanvas, lx, ly, 62f * lightScale, 125, 211, 252, 0.38f * max(0.25f, darkness))
                        com.example.game.model.EnemyKind.STAR_FAWN -> if (darkness > 0.1f) drawRadialLight(lCanvas, lx, ly, 76f * lightScale, 253, 224, 71, 0.42f * max(0.25f, darkness))
                        com.example.game.model.EnemyKind.JELLY_WISP -> if (darkness > 0.1f) drawRadialLight(lCanvas, lx, ly, 66f * lightScale, 34, 211, 238, 0.48f * max(0.3f, darkness))
                        com.example.game.model.EnemyKind.LANTERN_WISP -> drawRadialLight(lCanvas, lx, ly, 78f * lightScale, 74, 222, 128, 0.42f + darkness * 0.34f)
                        com.example.game.model.EnemyKind.CRYSTAL_FOX -> if (darkness > 0.1f) drawRadialLight(lCanvas, lx, ly, 64f * lightScale, 103, 232, 249, 0.35f * max(0.25f, darkness))
                        com.example.game.model.EnemyKind.EMBER_SALAMANDER -> drawRadialLight(lCanvas, lx, ly, 62f * lightScale, 251, 146, 60, 0.36f + darkness * 0.34f)
                        com.example.game.model.EnemyKind.ASH_WYVERN -> drawRadialLight(lCanvas, lx, ly, 86f * lightScale, 249, 115, 22, 0.42f + darkness * 0.38f)
                        com.example.game.model.EnemyKind.GLOOM_STALKER -> if (darkness > 0.1f) drawRadialLight(lCanvas, lx, ly, 66f * lightScale, 168, 85, 247, 0.44f * max(0.25f, darkness))
                        com.example.game.model.EnemyKind.THORN_SPRITE -> if (darkness > 0.1f) drawRadialLight(lCanvas, lx, ly, 50f * lightScale, 132, 204, 22, 0.3f * max(0.2f, darkness))
                        com.example.game.model.EnemyKind.STORMCREST_GRIFFIN -> if (darkness > 0.1f) drawRadialLight(lCanvas, lx, ly, 76f * lightScale, 56, 189, 248, 0.36f * max(0.25f, darkness))
                        com.example.game.model.EnemyKind.FROSTMANE_MANTICORE -> if (darkness > 0.1f) drawRadialLight(lCanvas, lx, ly, 72f * lightScale, 103, 232, 249, 0.36f * max(0.25f, darkness))
                        com.example.game.model.EnemyKind.MOONVEIL_UNICORN -> drawRadialLight(lCanvas, lx, ly, 96f * lightScale, 196, 181, 253, 0.44f + darkness * 0.34f)
                        com.example.game.model.EnemyKind.CINDERBORN_PHOENIX -> drawRadialLight(lCanvas, lx, ly, 112f * lightScale, 249, 115, 22, 0.54f + darkness * 0.36f)
                        com.example.game.model.EnemyKind.TIDEBOUND_LEVIATHAN -> drawRadialLight(lCanvas, lx, ly, 98f * lightScale, 34, 211, 238, 0.46f + darkness * 0.34f)
                        com.example.game.model.EnemyKind.OBSIDIAN_BEHEMOTH -> drawRadialLight(lCanvas, lx, ly, 94f * lightScale, 251, 146, 60, 0.48f + darkness * 0.34f)
                        com.example.game.model.EnemyKind.ASTRAL_SENTINEL -> drawRadialLight(lCanvas, lx, ly, 108f * lightScale, 56, 189, 248, 0.50f + darkness * 0.35f)
                        com.example.game.model.EnemyKind.ELDER_VOID_DRAGON -> drawRadialLight(lCanvas, lx, toLightY(en.x, en.y, -20f), 126f * lightScale, 217, 70, 239, 0.58f + darkness * 0.36f)
                        else -> {}
                    }
                }
                for (corpse in session.corpses) {
                    if (corpse.zoneId != session.currentZone || corpse.interiorId != session.currentInterior) continue
                    drawRadialLight(lCanvas, toLightX(corpse.x, corpse.y), toLightY(corpse.x, corpse.y, -4f), 85f * lightScale, 248, 113, 113, 0.35f + darkness * 0.45f)
                }
                for (proj in session.projectiles) {
                    val pxL2 = toLightX(proj.x, proj.y)
                    val pyL2 = toLightY(proj.x, proj.y, -12f)
                    if (proj.fromPlayer) drawRadialLight(lCanvas, pxL2, pyL2, 76f * lightScale, 96, 175, 255, 0.72f)
                    else drawRadialLight(lCanvas, pxL2, pyL2, 64f * lightScale, 251, 146, 60, 0.65f)
                }
                for (ptPart in session.particles) {
                    drawRadialLight(lCanvas, toLightX(ptPart.x, ptPart.y), toLightY(ptPart.x, ptPart.y, -ptPart.z.toFloat()), 28f * lightScale, 255, 210, 140, 0.28f * min(1f, ptPart.ttl.toFloat() * 2f))
                }

                PixelPaints.tmpRectF.set(0f, 0f, width.toFloat(), height.toFloat())
                canvas.drawBitmap(lBmp, null, PixelPaints.tmpRectF, PixelPaints.multiplyBitmap)
            }

            // 6. Subtle Additive Bloom & 7. Floating Combat / Skill Text
            canvas.save()
            canvas.translate((width * 0.5f).roundToInt().toFloat(), (height * 0.5f).roundToInt().toFloat())
            canvas.scale(zoom, zoom)
            canvas.translate(-camIsoX, -camIsoY)

            if (settings.enableBloom && darkness > 0.25f && !p.isDead) {
                val warmBloom = getRadialLightSprite(255, 170, 65)
                val blueProjBloom = getRadialLightSprite(125, 211, 252)
                val redProjBloom = getRadialLightSprite(248, 113, 113)
                lightAdditivePaint.alpha = (0.28f * darkness * 255f).roundToInt().coerceIn(0, 255)
                for (node in visibleNodes) {
                    if (node.respawnTimer > 0.0) continue
                    if (node.x < minX - 2 || node.x > maxX + 2 || node.y < minY - 2 || node.y > maxY + 2) continue
                    val isFlameActive = node.kind == NodeKind.TRAP_FLAME && getTrapPhase(node, session.worldTimeSec) == TrapPhase.ACTIVE
                    val isOpenGateBeacon = node.kind == NodeKind.DUNGEON_GATE && node.unlocked
                    if (node.kind == NodeKind.LANTERN ||
                        node.kind == NodeKind.ANVIL_FORGE ||
                        node.kind == NodeKind.COOKING_HEARTH ||
                        node.kind == NodeKind.DECOR_SCONCE ||
                        node.kind == NodeKind.DECOR_CANDELABRA ||
                        isFlameActive ||
                        isOpenGateBeacon
                    ) {
                        val (nx, ny) = entityIsoF(node.x, node.y)
                        val lx = if (node.kind == NodeKind.ANVIL_FORGE) nx - 10f else nx
                        val ly = ny - (when (node.kind) {
                            NodeKind.ANVIL_FORGE -> 18f
                            NodeKind.COOKING_HEARTH -> 12f
                            NodeKind.TRAP_FLAME -> 16f
                            NodeKind.DUNGEON_GATE -> 35f
                            NodeKind.DECOR_CANDELABRA -> 36f
                            NodeKind.DECOR_SCONCE -> 32f
                            else -> 33f
                        })
                        val r = when {
                            isFlameActive -> 46f
                            node.kind == NodeKind.LANTERN || node.kind == NodeKind.DECOR_SCONCE -> 36f
                            node.kind == NodeKind.DECOR_CANDELABRA -> 32f
                            else -> 42f
                        }
                        PixelPaints.tmpRectF.set(lx - r, ly - r, lx + r, ly + r)
                        canvas.drawBitmap(warmBloom, null, PixelPaints.tmpRectF, lightAdditivePaint)
                    }
                }
                lightAdditivePaint.alpha = (0.42f * 255f).roundToInt()
                for (proj in session.projectiles) {
                    val (pxP, pyP) = entityIsoF(proj.x, proj.y)
                    PixelPaints.tmpRectF.set(pxP - 22f, pyP - 34f, pxP + 22f, pyP + 10f)
                    canvas.drawBitmap(if (proj.fromPlayer) blueProjBloom else redProjBloom, null, PixelPaints.tmpRectF, lightAdditivePaint)
                }
            }

            for (ft in session.floatingTexts) {
                val (fx, fy) = entityIsoF(ft.x, ft.y)
                val lift = (1f - (ft.ttl / ft.maxTtl.coerceAtLeast(0.01)).toFloat()) * 26f
                val alpha = (min(1f, ft.ttl.toFloat() * 2f) * 255f).roundToInt().coerceIn(0, 255)
                floatTextPaint.color = Color.argb(alpha, 0, 0, 0)
                canvas.drawText(ft.text, fx + 1f, fy - 42f - lift + 1f, floatTextPaint)
                floatTextPaint.color = argbWithAlpha(parseHexColor(ft.color), alpha / 255f)
                canvas.drawText(ft.text, fx, fy - 42f - lift, floatTextPaint)
            }

            // Phase C: Contextual Overhead Speech-Bubble Barks
            if (session.overheadBarks.isNotEmpty()) {
                val zoneRef = session.getZone()
                val activeEnemies = session.getActiveEnemies()
                for (bark in session.overheadBarks) {
                    val anchorPos: Pair<Double, Double>? = when (bark.anchorType) {
                        "player" -> p.x to p.y
                        "npc" -> zoneRef.npcs.firstOrNull { it.id == bark.anchorId }?.let { it.x to it.y }
                        "pet" -> p.companions.firstOrNull { it.id == bark.anchorId }?.let { it.x to it.y }
                        "enemy" -> activeEnemies.firstOrNull { it.id == bark.anchorId && !it.dead }?.let { it.x to it.y }
                        else -> null
                    }
                    if (anchorPos != null) {
                        val (bx, by) = entityIsoF(anchorPos.first, anchorPos.second)
                        val lifeRatio = (bark.remainingSec / bark.durationSec.coerceAtLeast(0.1)).toFloat().coerceIn(0f, 1f)
                        val alpha = (min(1f, min(lifeRatio * 4f, (1f - lifeRatio) * 10f + 0.1f)) * 235f).roundToInt().coerceIn(0, 235)
                        val textW = floatTextPaint.measureText(bark.text).coerceAtLeast(48f)
                        val padX = 10f
                        val bubbleH = 22f
                        val topY = by - 76f
                        PixelPaints.tmpRectF.set(bx - textW * 0.5f - padX, topY - bubbleH, bx + textW * 0.5f + padX, topY)
                        PixelPaints.fill.color = Color.argb((alpha * 0.85f).roundToInt(), 18, 16, 22)
                        canvas.drawRoundRect(PixelPaints.tmpRectF, 8f, 8f, PixelPaints.fill)
                        PixelPaints.stroke.color = argbWithAlpha(parseHexColor(bark.tone.accentHex), alpha / 255f)
                        PixelPaints.stroke.strokeWidth = 1.4f
                        canvas.drawRoundRect(PixelPaints.tmpRectF, 8f, 8f, PixelPaints.stroke)
                        floatTextPaint.color = argbWithAlpha(parseHexColor(bark.tone.accentHex), alpha / 255f)
                        canvas.drawText(bark.text, bx, topY - 7f, floatTextPaint)
                    }
                }
            }

            // Phase B: Thunderhead Lightning Telegraph Ring
            val anomRing = session.activeAnomaly
            if (activeBuilding == null && anomRing != null && anomRing.lightningTelegraphSec > 0.0) {
                val tx = anomRing.lightningTargetX
                val ty = anomRing.lightningTargetY
                if (tx != null && ty != null) {
                    val (lx, ly) = entityIsoF(tx, ty)
                    val pulse = 0.65f + 0.35f * sin(time * 18f)
                    PixelPaints.stroke.color = Color.argb((pulse * 220f).roundToInt(), 196, 181, 253)
                    PixelPaints.stroke.strokeWidth = 2.5f
                    PixelPaints.tmpRectF.set(lx - 38f, ly - 20f, lx + 38f, ly + 20f)
                    canvas.drawOval(PixelPaints.tmpRectF, PixelPaints.stroke)
                }
            }
            canvas.restore()

            // 8. Dynamic Weather Overlay (outdoors) or Atmospheric Motes (indoors)
            if (activeBuilding != null && !p.isDead) {
                val bKind = activeBuilding.kind
                val iid = activeBuilding.interiorId
                val fw = width.toFloat().coerceAtLeast(1f)
                val fh = height.toFloat().coerceAtLeast(1f)
                val isForgeAir = bKind == com.example.game.model.BuildingKind.SMITHY ||
                    bKind == com.example.game.model.BuildingKind.CALDERA_HUT ||
                    iid.contains("caldera") ||
                    iid.contains("crucible")
                val isMysticAir = bKind == com.example.game.model.BuildingKind.APOTHECARY ||
                    bKind == com.example.game.model.BuildingKind.SECRET_SANCTUM ||
                    iid.contains("secret") ||
                    iid.contains("sanctum") ||
                    iid.contains("woods")
                val isCryptAir = activeBuilding.isDungeon ||
                    bKind == com.example.game.model.BuildingKind.DUNGEON_CRYPT ||
                    bKind == com.example.game.model.BuildingKind.CAVE_GROTTO ||
                    bKind == com.example.game.model.BuildingKind.STONE_RUIN ||
                    iid.contains("ruins")
                val moteCount = if (isForgeAir || isCryptAir) 26 else 20
                for (i in 0 until moteCount) {
                    val speedX = 10f + (i % 5) * 4f
                    val speedY = if (isForgeAir) -(22f + (i % 4) * 9f) else (6f + (i % 4) * 3.5f)
                    val mx = (((i * 211f + time * speedX + sin(time * 0.9f + i) * 24f) % fw) + fw) % fw
                    val my = (((i * 157f + time * speedY + cos(time * 0.7f + i * 1.3f) * 14f) % fh) + fh) % fh
                    val pulse = (0.35f + 0.45f * sin(time * (if (isForgeAir) 4.2f else 1.8f) + i * 1.7f)).coerceIn(0.12f, 0.78f)
                    val sz = if (i % 4 == 0) 3f else 2f
                    PixelPaints.fill.color = when {
                        isForgeAir -> Color.argb((pulse * 195).roundToInt(), 251, 146 + (i % 3) * 30, 60)
                        isMysticAir -> Color.argb((pulse * 155).roundToInt(), 110 + (i % 3) * 40, 231, 183)
                        isCryptAir -> Color.argb((pulse * 145).roundToInt(), 196, 181, 253)
                        else -> Color.argb((pulse * 130).roundToInt(), 253, 230, 138)
                    }
                    val rx = mx.roundToInt().toFloat()
                    val ry = my.roundToInt().toFloat()
                    canvas.drawRect(rx, ry, rx + sz, ry + sz, PixelPaints.fill)
                }
            }
            val weather = if (activeBuilding == null) session.weather else WeatherKind.CLEAR
            if (weather != WeatherKind.CLEAR && !p.isDead) {
                when (weather) {
                    WeatherKind.RAIN, WeatherKind.STORM -> {
                        val dropCount = if (weather == WeatherKind.STORM) 95 else 58
                        PixelPaints.stroke.color = if (weather == WeatherKind.STORM) Color.argb(87, 148, 197, 255) else Color.argb(64, 165, 210, 255)
                        PixelPaints.stroke.strokeWidth = 1.2f
                        val pth = PixelPaints.path
                        pth.reset()
                        val wSpan = width + 80f
                        val hSpan = height + 60f
                        val dxDrop = if (weather == WeatherKind.STORM) -7f else -3f
                        val dyDrop = if (weather == WeatherKind.STORM) 16f else 11f
                        for (i in 0 until dropCount) {
                            val rx = (((i * 197f + time * 210f + (i % 7) * 31f) % wSpan) + wSpan) % wSpan - 40f
                            val ry = (((i * 313f + time * 680f + (i % 5) * 47f) % hSpan) + hSpan) % hSpan - 30f
                            pth.moveTo(rx, ry)
                            pth.lineTo(rx + dxDrop, ry + dyDrop)
                        }
                        canvas.drawPath(pth, PixelPaints.stroke)
                        if (weather == WeatherKind.STORM && sin(time * 7.7f) > 0.985f && cos(time * 13.3f) > 0.7f) {
                            PixelPaints.fill.color = Color.argb(36, 219, 234, 254)
                            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), PixelPaints.fill)
                        }
                    }
                    WeatherKind.BLIZZARD -> {
                        PixelPaints.fill.color = Color.argb(148, 241, 245, 249)
                        val fw = width.toFloat()
                        val fh = height.toFloat()
                        for (i in 0 until 65) {
                            val sx = (((i * 223f + time * 135f + sin(time * 2f + i) * 18f) % fw) + fw) % fw
                            val sy = (((i * 277f + time * 175f) % fh) + fh) % fh
                            val sz = (i % 3) + 1.5f
                            val rx = sx.roundToInt().toFloat()
                            val ry = sy.roundToInt().toFloat()
                            canvas.drawRect(rx, ry, rx + sz, ry + sz, PixelPaints.fill)
                        }
                    }
                    WeatherKind.FOG -> {
                        PixelPaints.fill.color = Color.argb(14, 203, 213, 225)
                        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), PixelPaints.fill)
                        val mist = getRadialLightSprite(206, 218, 232)
                        val spanX = width + 360f
                        val spanY = height + 260f
                        for (b in 0 until 10) {
                            val rx = (220f + (b % 3) * 90f) * max(0.85f, width / 1100f)
                            val ry = rx * 0.62f
                            val mx = (((b * 271f + time * (16f + (b % 3) * 5f)) % spanX) + spanX) % spanX - 180f
                            val my = (((b * 179f + sin(time * 0.35f + b * 1.4f) * 28f) % spanY) + spanY) % spanY - 130f
                            PixelPaints.smoothBitmap.alpha = ((0.075f + sin(time * 0.5f + b) * 0.02f) * 255f).roundToInt().coerceIn(0, 255)
                            PixelPaints.tmpRectF.set(mx - rx, my - ry, mx + rx, my + ry)
                            canvas.drawBitmap(mist, null, PixelPaints.tmpRectF, PixelPaints.smoothBitmap)
                        }
                        PixelPaints.smoothBitmap.alpha = 255
                    }
                    WeatherKind.HEATWAVE -> {
                        val a = ((0.06f + sin(time * 2.2f) * 0.025f) * 255f).roundToInt().coerceIn(0, 255)
                        PixelPaints.fill.color = Color.argb(a, 249, 115, 22)
                        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), PixelPaints.fill)
                    }
                    WeatherKind.CLEAR -> {}
                }
            }

            // 8b. Seasonal Outdoor Atmospheric Tints & Particles
            if (activeBuilding == null && !p.isDead) {
                val season = getSeasonForDay(session.dayCount)
                val fw = width.toFloat()
                val fh = height.toFloat()
                when (season) {
                    Season.SPRING -> {
                        for (i in 0 until 22) {
                            val pxS = (((i * 211f + time * 26f + sin(time * 1.4f + i) * 24f) % fw) + fw) % fw
                            val pyS = (((i * 257f + time * 22f + cos(time * 1.1f + i) * 10f) % fh) + fh) % fh
                            PixelPaints.fill.color = if (i % 3 == 0) Color.argb(145, 187, 247, 208) else Color.argb(155, 251, 207, 232)
                            canvas.drawRect(pxS.roundToInt().toFloat(), pyS.roundToInt().toFloat(), pxS.roundToInt() + 2.5f, pyS.roundToInt() + 2f, PixelPaints.fill)
                        }
                    }
                    Season.SUMMER -> {
                        PixelPaints.fill.color = Color.argb(10, 251, 191, 36)
                        canvas.drawRect(0f, 0f, fw, fh, PixelPaints.fill)
                        for (i in 0 until 18) {
                            val pxS = (((i * 239f + sin(time * 0.7f + i * 1.3f) * 28f) % fw) + fw) % fw
                            val pyS = (((i * 193f - time * 10f + cos(time * 0.9f + i) * 14f) % fh) + fh) % fh
                            val a = (75f + 55f * sin(time * 2.5f + i)).roundToInt().coerceIn(30, 150)
                            PixelPaints.fill.color = Color.argb(a, 253, 230, 138)
                            canvas.drawRect(pxS.roundToInt().toFloat(), pyS.roundToInt().toFloat(), pxS.roundToInt() + 2f, pyS.roundToInt() + 2f, PixelPaints.fill)
                        }
                    }
                    Season.AUTUMN -> {
                        PixelPaints.fill.color = Color.argb(13, 217, 119, 6)
                        canvas.drawRect(0f, 0f, fw, fh, PixelPaints.fill)
                        for (i in 0 until 26) {
                            val pxS = (((i * 227f + time * 42f + sin(time * 1.8f + i) * 26f) % fw) + fw) % fw
                            val pyS = (((i * 271f + time * 32f + cos(time * 1.3f + i) * 12f) % fh) + fh) % fh
                            PixelPaints.fill.color = when (i % 3) {
                                0 -> Color.argb(175, 249, 115, 22)
                                1 -> Color.argb(165, 220, 38, 38)
                                else -> Color.argb(170, 234, 179, 8)
                            }
                            val rx = pxS.roundToInt().toFloat()
                            val ry = pyS.roundToInt().toFloat()
                            canvas.drawRect(rx, ry, rx + 3f, ry + 2f, PixelPaints.fill)
                        }
                    }
                    Season.WINTER -> {
                        PixelPaints.fill.color = Color.argb(14, 186, 230, 253)
                        canvas.drawRect(0f, 0f, fw, fh, PixelPaints.fill)
                        if (weather != WeatherKind.BLIZZARD) {
                            PixelPaints.fill.color = Color.argb(135, 224, 242, 254)
                            for (i in 0 until 30) {
                                val pxS = (((i * 241f + time * 18f + sin(time * 1.5f + i) * 18f) % fw) + fw) % fw
                                val pyS = (((i * 283f + time * 36f) % fh) + fh) % fh
                                val sz = if (i % 4 == 0) 2.5f else 2f
                                val rx = pxS.roundToInt().toFloat()
                                val ry = pyS.roundToInt().toFloat()
                                canvas.drawRect(rx, ry, rx + sz, ry + sz, PixelPaints.fill)
                            }
                        }
                    }
                }
            }

            // 8c. Phase B: Dynamic World Anomaly Atmospheric Overlay
            val activeAnom = if (activeBuilding == null) session.activeAnomaly else null
            if (activeAnom != null && !p.isDead) {
                val aDef = getWorldAnomalyDef(activeAnom.kind)
                if (aDef != null) {
                    val (r, g, b) = aDef.tintColorRgb
                    PixelPaints.fill.color = Color.argb((aDef.tintAlpha * 255f).roundToInt().coerceIn(0, 120), r, g, b)
                    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), PixelPaints.fill)
                }
                val fw = width.toFloat()
                val fh = height.toFloat()
                when (activeAnom.kind) {
                    WorldAnomalyKind.STARFALL -> {
                        PixelPaints.stroke.color = Color.argb(190, 224, 242, 254)
                        PixelPaints.stroke.strokeWidth = 2f
                        for (i in 0 until 6) {
                            val tCycle = (time * 0.55f + i * 0.31f) % 1.4f
                            if (tCycle < 0.45f) {
                                val sx = (((i * 277f + 80f) % (fw * 0.85f)) + tCycle * 320f)
                                val sy = (((i * 113f) % (fh * 0.55f)) + tCycle * 220f)
                                canvas.drawLine(sx, sy, sx - 36f, sy - 22f, PixelPaints.stroke)
                            }
                        }
                    }
                    WorldAnomalyKind.BLOSSOM_DRIFT -> {
                        for (i in 0 until 26) {
                            val bx = (((i * 199f + time * 48f + sin(time * 1.4f + i) * 28f) % fw) + fw) % fw
                            val by = (((i * 241f + time * 26f) % fh) + fh) % fh
                            PixelPaints.fill.color = if (i % 2 == 0) Color.argb(175, 253, 224, 71) else Color.argb(165, 251, 207, 232)
                            canvas.drawRect(bx, by, bx + 3.2f, by + 2.4f, PixelPaints.fill)
                        }
                    }
                    WorldAnomalyKind.EMBER_STORM -> {
                        for (i in 0 until 32) {
                            val ex = (((i * 163f + time * 85f) % fw) + fw) % fw
                            val ey = (((i * 229f - time * 64f) % fh) + fh) % fh
                            PixelPaints.fill.color = Color.argb(190, 251, 146, 60)
                            canvas.drawRect(ex, ey, ex + 2.6f, ey + 2.6f, PixelPaints.fill)
                        }
                    }
                    WorldAnomalyKind.KING_TIDE -> {
                        for (i in 0 until 14) {
                            val kx = (((i * 251f + time * 24f) % fw) + fw) % fw
                            val ky = (((i * 187f + sin(time * 0.8f + i) * 18f) % fh) + fh) % fh
                            PixelPaints.fill.color = Color.argb(72, 94, 234, 212)
                            canvas.drawCircle(kx, ky, 4.5f, PixelPaints.fill)
                        }
                    }
                    else -> {}
                }
            }

            // 9. Survival Tracking Edge Pips
            if (activeBuilding == null && !p.isDead && survLv >= 10.0) {
                val trackRange = 12.0 + survLv * 0.25
                val cxScreen = width * 0.5f
                val cyScreen = height * 0.5f
                val edgeRx = max(80f, width * 0.44f)
                val edgeRy = max(70f, height * 0.41f)
                for (en in enemies) {
                    if (en.dead) continue
                    val dist = hypot(en.x - p.x, en.y - p.y)
                    if (dist > trackRange || dist < 3.5) continue
                    val (eIx, eIy) = entityIsoF(en.x, en.y)
                    val sx = cxScreen + (eIx - camIsoX) * zoom
                    val sy = cyScreen + (eIy - camIsoY) * zoom
                    if (sx in 24f..(width - 24f) && sy in 24f..(height - 24f)) continue
                    val dx = sx - cxScreen
                    val dy = sy - cyScreen
                    val norm = hypot(dx / edgeRx, dy / edgeRy).coerceAtLeast(1f)
                    val pipX = cxScreen + dx / norm
                    val pipY = cyScreen + dy / norm
                    val colHex = when {
                        en.isBoss -> "#f43f5e"
                        (en.disposition ?: CreatureDisposition.HOSTILE) == CreatureDisposition.HOSTILE -> "#fb923c"
                        else -> "#34d399"
                    }
                    drawCircleFill(canvas, pipX, pipY, if (en.isBoss) 5f else 3.5f, parseHexColor(colHex))
                }
            }

            if (p.isDead) {
                PixelPaints.fill.color = Color.argb(36, 12, 16, 24)
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), PixelPaints.fill)
            }
        }
    }
}
