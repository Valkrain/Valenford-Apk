package com.example.ui.canvas

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Rect
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableLongState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import com.example.game.data.getNpcAlignment
import com.example.game.engine.GameWorldSession
import com.example.game.engine.MINIMAP_TILE_COLOR_INT
import com.example.game.model.Alignment
import com.example.game.model.BiomeId
import com.example.game.model.NodeKind
import com.example.game.model.NpcRole
import com.example.game.model.WorldMap
import com.example.game.world.MAP_SIZE
import java.util.WeakHashMap
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

private val interiorMinimapCache = WeakHashMap<WorldMap, Bitmap>()

@Composable
fun MinimapCanvas(
    session: GameWorldSession,
    renderTick: MutableLongState,
    modifier: Modifier = Modifier,
) {
    val zoneBitmaps = remember { HashMap<BiomeId, Bitmap>(6) }
    val zonePixelScratch = remember { IntArray(MAP_SIZE * MAP_SIZE) }
    val srcRect = remember { Rect() }
    val dstRect = remember { Rect() }

    Canvas(modifier = modifier.fillMaxSize()) {
        @Suppress("UNUSED_VARIABLE")
        val tick = renderTick.longValue

        drawIntoCanvas { composeCanvas ->
            val canvas = composeCanvas.nativeCanvas
            val mmW = size.width.toInt().coerceAtLeast(1)
            val mmH = size.height.toInt().coerceAtLeast(1)

            canvas.drawColor(Color.rgb(13, 15, 20))

            val zone = session.getZone()
            val p = session.player
            val activeBuilding = session.getCurrentBuilding()
            val sceneNpcs = session.getActiveNpcs()
            val sceneEnemies = session.getActiveEnemies()

            if (activeBuilding != null) {
                val imap = activeBuilding.interiorMap
                val cell = size.width / imap.width.toFloat()
                val bg = interiorMinimapCache[imap] ?: run {
                    val bmp = Bitmap.createBitmap(imap.width, imap.height, Bitmap.Config.ARGB_8888)
                    val px = IntArray(imap.width * imap.height)
                    for (ty in 0 until imap.height) {
                        val row = imap.tiles[ty]
                        val off = ty * imap.width
                        for (tx in 0 until imap.width) {
                            px[off + tx] = MINIMAP_TILE_COLOR_INT[row[tx]] ?: Color.rgb(124, 88, 56)
                        }
                    }
                    bmp.setPixels(px, 0, imap.width, 0, 0, imap.width, imap.height)
                    interiorMinimapCache[imap] = bmp
                    bmp
                }
                srcRect.set(0, 0, imap.width, imap.height)
                dstRect.set(0, 0, mmW, mmH)
                canvas.drawBitmap(bg, srcRect, dstRect, PixelPaints.bitmap)

                PixelPaints.fill.color = parseHexColor("#e5b94c")
                val exL = (activeBuilding.exitDoorX * cell - 1f).toFloat()
                val exT = (activeBuilding.exitDoorY * cell - 1f).toFloat()
                canvas.drawRect(exL, exT, exL + ceil(cell) + 2f, exT + ceil(cell) + 2f, PixelPaints.fill)

                for (n in session.getActiveNodes()) {
                    if (n.respawnTimer > 0.0) continue
                    val nx = (n.x * cell - 1f).toFloat()
                    val ny = (n.y * cell - 1f).toFloat()
                    when (n.kind) {
                        NodeKind.DUNGEON_LEVER, NodeKind.PRESSURE_PLATE -> {
                            PixelPaints.fill.color = parseHexColor(if (n.triggered) "#34d399" else "#38bdf8")
                            canvas.drawRect(nx, ny, nx + 3.5f, ny + 3.5f, PixelPaints.fill)
                        }
                        NodeKind.DUNGEON_GATE -> {
                            PixelPaints.fill.color = parseHexColor(if (n.unlocked) "#34d399" else "#ef4444")
                            canvas.drawRect(nx - 1f, ny, nx + 4.5f, ny + 3f, PixelPaints.fill)
                        }
                        NodeKind.CRACKED_WALL -> if (!n.unlocked) {
                            PixelPaints.fill.color = parseHexColor("#fbbf24")
                            canvas.drawRect(nx, ny, nx + 3.5f, ny + 3.5f, PixelPaints.fill)
                        }
                        NodeKind.TRAP_SPIKE, NodeKind.TRAP_DART -> {
                            PixelPaints.fill.color = parseHexColor("#f87171")
                            canvas.drawRect(nx, ny, nx + 2.8f, ny + 2.8f, PixelPaints.fill)
                        }
                        NodeKind.TREASURE_CHEST, NodeKind.SUPPLY_CHEST -> if (!n.unlocked) {
                            PixelPaints.fill.color = parseHexColor("#fde047")
                            canvas.drawRect(nx, ny, nx + 3.8f, ny + 3.8f, PixelPaints.fill)
                        }
                        else -> Unit
                    }
                }

                for (clue in p.treasureClues) {
                    if (clue.interiorId != activeBuilding.interiorId || !clue.coordsRevealed) continue
                    val mx = (clue.x * cell).toFloat()
                    val my = (clue.y * cell).toFloat()
                    PixelPaints.stroke.color = parseHexColor("#fbbf24")
                    PixelPaints.stroke.strokeWidth = 2f
                    canvas.drawLine(mx - 4f, my - 4f, mx + 4f, my + 4f, PixelPaints.stroke)
                    canvas.drawLine(mx + 4f, my - 4f, mx - 4f, my + 4f, PixelPaints.stroke)
                }

                for (npc in sceneNpcs) {
                    if (npc.dead) continue
                    val hex = when {
                        npc.provoked -> "#ef4444"
                        getNpcAlignment(npc) == Alignment.EVIL -> "#fb923c"
                        npc.role == NpcRole.HEALER -> "#34d399"
                        npc.role == NpcRole.FENCE -> "#a855f7"
                        else -> "#38bdf8"
                    }
                    PixelPaints.fill.color = parseHexColor(hex)
                    val x = (npc.x * cell - 1f).toFloat()
                    val y = (npc.y * cell - 1f).toFloat()
                    canvas.drawRect(x, y, x + 4f, y + 4f, PixelPaints.fill)
                }

                for (en in sceneEnemies) {
                    if (en.dead) continue
                    PixelPaints.fill.color = parseHexColor(if (en.isBoss) "#c084fc" else "#ef4444")
                    val x = (en.x * cell - 1f).toFloat()
                    val y = (en.y * cell - 1f).toFloat()
                    canvas.drawRect(x, y, x + 4f, y + 4f, PixelPaints.fill)
                }

                PixelPaints.fill.color = parseHexColor("#f59e0b")
                val px = (p.x * cell - 2f).toFloat()
                val py = (p.y * cell - 2f).toFloat()
                canvas.drawRect(px, py, px + 5f, py + 5f, PixelPaints.fill)
            } else {
                val half = 22
                val cell = size.width / (half * 2f)
                val pxTile = floor(p.x).toInt()
                val pyTile = floor(p.y).toInt()
                val explored = session.exploredByZone[session.currentZone]
                val terrainBuf = session.getOrCreateMinimapBuffer(session.currentZone)

                var bmp = zoneBitmaps[session.currentZone]
                if (bmp == null || session.minimapNeedsRebuild) {
                    if (bmp == null) {
                        bmp = Bitmap.createBitmap(MAP_SIZE, MAP_SIZE, Bitmap.Config.ARGB_8888)
                        zoneBitmaps[session.currentZone] = bmp
                    }
                    val unexpColor = Color.rgb(13, 15, 20)
                    for (y in 0 until MAP_SIZE) {
                        val expRow = explored?.getOrNull(y)
                        val off = y * MAP_SIZE
                        for (x in 0 until MAP_SIZE) {
                            zonePixelScratch[off + x] = if (expRow != null && expRow[x]) terrainBuf[off + x] else unexpColor
                        }
                    }
                    bmp.setPixels(zonePixelScratch, 0, MAP_SIZE, 0, 0, MAP_SIZE, MAP_SIZE)
                    session.minimapNeedsRebuild = false
                }

                val sx0 = pxTile - half
                val sy0 = pyTile - half
                val cx0 = sx0.coerceAtLeast(0)
                val cy0 = sy0.coerceAtLeast(0)
                val cx1 = (pxTile + half).coerceAtMost(MAP_SIZE)
                val cy1 = (pyTile + half).coerceAtMost(MAP_SIZE)
                if (cx1 > cx0 && cy1 > cy0) {
                    srcRect.set(cx0, cy0, cx1, cy1)
                    dstRect.set(
                        ((cx0 - sx0) * cell).roundToInt(),
                        ((cy0 - sy0) * cell).roundToInt(),
                        ((cx1 - sx0) * cell).roundToInt(),
                        ((cy1 - sy0) * cell).roundToInt(),
                    )
                    canvas.drawBitmap(bmp, srcRect, dstRect, PixelPaints.bitmap)
                }

                // Portals
                for (portal in zone.portals) {
                    val dx = portal.x - pxTile
                    val dy = portal.y - pyTile
                    if (abs(dx) < half && abs(dy) < half) {
                        PixelPaints.fill.color = parseHexColor("#38bdf8")
                        val mx = (dx + half) * cell
                        val my = (dy + half) * cell
                        canvas.drawRect(mx - 3f, my - 3f, mx + 3f, my + 3f, PixelPaints.fill)
                    }
                }

                // Buildings
                for (b in zone.buildings) {
                    if (b.isSecret && !b.discovered) continue
                    val bx = b.overworldX.coerceIn(0, MAP_SIZE - 1)
                    val by = b.overworldY.coerceIn(0, MAP_SIZE - 1)
                    val isExp = explored?.getOrNull(by)?.getOrNull(bx) == true
                    if (!isExp && !b.discovered && b.zoneId != BiomeId.VALENFORD) continue
                    val dx = b.overworldX - pxTile
                    val dy = b.overworldY - pyTile
                    if (abs(dx) < half && abs(dy) < half) {
                        PixelPaints.fill.color = parseHexColor(
                            when {
                                b.isDungeon -> "#a855f7"
                                b.isSecret -> "#38bdf8"
                                else -> "#c89b3c"
                            },
                        )
                        val mx = (dx + half) * cell
                        val my = (dy + half) * cell
                        canvas.drawRect(mx - 3f, my - 3f, mx + 3f, my + 3f, PixelPaints.fill)
                        val hasNpcInside = zone.npcs.any { it.interiorId == b.interiorId && !it.dead }
                        if (hasNpcInside) {
                            PixelPaints.fill.color = parseHexColor("#34d399")
                            canvas.drawCircle(mx + 3f, my - 3f, 2f, PixelPaints.fill)
                        }
                    }
                }

                // Active revealed treasure clues
                for (clue in p.treasureClues) {
                    if (clue.zoneId != session.currentZone || clue.interiorId != null || !clue.coordsRevealed) continue
                    val dx = clue.x - pxTile
                    val dy = clue.y - pyTile
                    if (abs(dx) < half && abs(dy) < half) {
                        val mx = (dx + half) * cell
                        val my = (dy + half) * cell
                        PixelPaints.stroke.color = parseHexColor("#fbbf24")
                        PixelPaints.stroke.strokeWidth = 2f
                        canvas.drawLine(mx - 4f, my - 4f, mx + 4f, my + 4f, PixelPaints.stroke)
                        canvas.drawLine(mx + 4f, my - 4f, mx - 4f, my + 4f, PixelPaints.stroke)
                    }
                }

                // Custom waypoint
                p.customWaypoint?.takeIf { it.zoneId == session.currentZone }?.let { wp ->
                    val dx = wp.x - pxTile
                    val dy = wp.y - pyTile
                    if (abs(dx) < half && abs(dy) < half) {
                        val mx = ((dx + half) * cell).toFloat()
                        val my = ((dy + half) * cell).toFloat()
                        drawCircleStroke(canvas, mx, my, 4f, parseHexColor("#34d399"), 1.6f)
                    }
                }

                // Corpses
                for (corpse in session.corpses) {
                    if (corpse.zoneId != session.currentZone || corpse.interiorId != null) continue
                    val dx = corpse.x - pxTile
                    val dy = corpse.y - pyTile
                    if (abs(dx) < half && abs(dy) < half) {
                        val mx = ((dx + half) * cell).toFloat()
                        val my = ((dy + half) * cell).toFloat()
                        PixelPaints.fill.color = parseHexColor("#f87171")
                        canvas.drawRect(mx - 3f, my - 3f, mx + 3f, my + 3f, PixelPaints.fill)
                    }
                }

                // NPCs
                for (npc in sceneNpcs) {
                    if (npc.dead) continue
                    val dx = npc.x - pxTile
                    val dy = npc.y - pyTile
                    if (abs(dx) < half && abs(dy) < half) {
                        val hex = when {
                            npc.provoked -> "#ef4444"
                            getNpcAlignment(npc) == Alignment.EVIL -> "#fb923c"
                            npc.role == NpcRole.HEALER -> "#34d399"
                            npc.role == NpcRole.FENCE -> "#a855f7"
                            else -> "#38bdf8"
                        }
                        PixelPaints.fill.color = parseHexColor(hex)
                        val mx = ((dx + half) * cell).toFloat()
                        val my = ((dy + half) * cell).toFloat()
                        canvas.drawRect(mx - 2f, my - 2f, mx + 2f, my + 2f, PixelPaints.fill)
                    }
                }

                // Enemies
                for (en in sceneEnemies) {
                    if (en.dead) continue
                    val dx = en.x - pxTile
                    val dy = en.y - pyTile
                    if (abs(dx) < half && abs(dy) < half) {
                        PixelPaints.fill.color = parseHexColor(if (en.isBoss) "#c084fc" else "#ef4444")
                        val mx = ((dx + half) * cell).toFloat()
                        val my = ((dy + half) * cell).toFloat()
                        canvas.drawRect(mx - 2f, my - 2f, mx + 2f, my + 2f, PixelPaints.fill)
                    }
                }

                // Active companions (1 or 2)
                for (comp in p.companions) {
                    if (!comp.active) continue
                    val dx = comp.x - pxTile
                    val dy = comp.y - pyTile
                    if (abs(dx) < half && abs(dy) < half) {
                        val mx = ((dx + half) * cell).toFloat()
                        val my = ((dy + half) * cell).toFloat()
                        PixelPaints.fill.color = parseHexColor("#34d399")
                        canvas.drawRect(mx - 2f, my - 2f, mx + 2f, my + 2f, PixelPaints.fill)
                    }
                }

                // Player center dot
                val cx = ((p.x - pxTile + half) * cell).toFloat()
                val cy = ((p.y - pyTile + half) * cell).toFloat()
                PixelPaints.fill.color = parseHexColor("#fbbf24")
                canvas.drawRect(cx - 2.5f, cy - 2.5f, cx + 2.5f, cy + 2.5f, PixelPaints.fill)
            }
        }
    }
}
