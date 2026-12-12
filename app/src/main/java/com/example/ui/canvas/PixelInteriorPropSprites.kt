package com.example.ui.canvas

import android.graphics.Canvas
import android.graphics.Color
import com.example.game.model.BiomeId
import com.example.game.model.NodeKind
import com.example.game.model.WorldNode
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

internal fun drawInteriorDecorStatic(
    canvas: Canvas,
    node: WorldNode,
    sx: Float,
    sy: Float,
    nightLit: Boolean,
) {
    val iid = node.interiorId.orEmpty()
    val nm = node.name.lowercase()
    when (node.kind) {
        NodeKind.DECOR_RUG -> {
            val (mainCol, borderCol, crestCol) = when {
                iid.contains("sanctuary") || iid.contains("chapel") -> Triple("#1e3a8a", "#c89b3c", "#93c5fd")
                iid.contains("apothecary") || iid.contains("woods") -> Triple("#14532d", "#d97706", "#6ee7b7")
                iid.contains("scriptorium") || iid.contains("secret") || iid.contains("ruins") -> Triple("#4c1d95", "#cbd5e1", "#c084fc")
                iid.contains("harbor") || iid.contains("coast") -> Triple("#075985", "#e2e8f0", "#38bdf8")
                iid.contains("caldera") -> Triple("#7c2d12", "#f59e0b", "#fb923c")
                else -> Triple("#7f1d1d", "#c89b3c", "#fde68a")
            }
            val p = PixelPaints.path
            // Outer isometric woven carpet diamond
            p.reset()
            p.moveTo(sx, sy - 11f)
            p.lineTo(sx + 22f, sy)
            p.lineTo(sx, sy + 11f)
            p.lineTo(sx - 22f, sy)
            p.close()
            PixelPaints.fill.color = parseHexColor(borderCol)
            canvas.drawPath(p, PixelPaints.fill)

            p.reset()
            p.moveTo(sx, sy - 9f)
            p.lineTo(sx + 18f, sy)
            p.lineTo(sx, sy + 9f)
            p.lineTo(sx - 18f, sy)
            p.close()
            PixelPaints.fill.color = parseHexColor(mainCol)
            canvas.drawPath(p, PixelPaints.fill)

            // Center diamond medallion
            p.reset()
            p.moveTo(sx, sy - 4.5f)
            p.lineTo(sx + 8f, sy)
            p.lineTo(sx, sy + 4.5f)
            p.lineTo(sx - 8f, sy)
            p.close()
            PixelPaints.fill.color = parseHexColor(crestCol)
            canvas.drawPath(p, PixelPaints.fill)
            drawRectI(canvas, sx - 2f, sy - 1f, 4f, 2f, borderCol)
            // Gold edge tassels
            drawRectI(canvas, sx - 23f, sy - 1f, 2f, 2f, "#fef3c7")
            drawRectI(canvas, sx + 21f, sy - 1f, 2f, 2f, "#fef3c7")
        }

        NodeKind.DECOR_BONES -> {
            drawEllipseFill(canvas, sx, sy + 1f, 12f, 5f, Color.argb(65, 0, 0, 0))
            // Crossed femurs & ribs
            drawRectI(canvas, sx - 10f, sy - 2f, 9f, 2f, "#cbd5e1")
            drawRectI(canvas, sx - 11f, sy - 3f, 2f, 3f, "#e2e8f0")
            drawRectI(canvas, sx + 2f, sy, 8f, 2f, "#94a3b8")
            drawRectI(canvas, sx - 6f, sy + 1f, 6f, 2f, "#cbd5e1")
            // Weathered skull
            drawRectI(canvas, sx - 3f, sy - 8f, 7f, 6f, "#e2e8f0")
            drawRectI(canvas, sx - 2f, sy - 9f, 5f, 2f, "#f8fafc")
            drawRectI(canvas, sx - 2f, sy - 5f, 2f, 2f, "#1e293b")
            drawRectI(canvas, sx + 1f, sy - 5f, 2f, 2f, "#1e293b")
            drawRectI(canvas, sx - 1f, sy - 3f, 3f, 1f, "#94a3b8")
        }

        NodeKind.DECOR_RUBBLE -> {
            val isCaldera = node.biome == BiomeId.CALDERA
            val rockDark = if (isCaldera) "#292524" else "#334155"
            val rockMid = if (isCaldera) "#44403c" else "#475569"
            val rockLight = if (isCaldera) "#57534e" else "#64748b"
            val accent = if (isCaldera) "#9a3412" else "#3f6212"
            drawEllipseFill(canvas, sx, sy + 1f, 13f, 6f, Color.argb(68, 0, 0, 0))
            drawRectI(canvas, sx - 11f, sy - 4f, 8f, 5f, rockDark)
            drawRectI(canvas, sx - 10f, sy - 6f, 6f, 3f, rockMid)
            drawRectI(canvas, sx - 1f, sy - 6f, 9f, 6f, rockMid)
            drawRectI(canvas, sx, sy - 8f, 7f, 3f, rockLight)
            drawRectI(canvas, sx + 4f, sy - 1f, 7f, 4f, rockDark)
            drawRectI(canvas, sx - 6f, sy + 1f, 6f, 3f, rockLight)
            drawRectI(canvas, sx - 8f, sy - 2f, 3f, 2f, accent)
            drawRectI(canvas, sx + 2f, sy - 5f, 3f, 2f, accent)
        }

        NodeKind.DECOR_TABLE -> {
            drawEllipseFill(canvas, sx, sy + 3f, 17f, 7f, Color.argb(92, 0, 0, 0))
            // Heavy oak legs & shadow under tabletop
            drawRectI(canvas, sx - 13f, sy - 9f, 3f, 10f, "#3b2110")
            drawRectI(canvas, sx + 10f, sy - 9f, 3f, 10f, "#3b2110")
            drawRectI(canvas, sx - 10f, sy - 6f, 20f, 3f, "#4a2b13")
            // Tabletop
            drawRectI(canvas, sx - 16f, sy - 14f, 32f, 7f, "#6b3e1e")
            drawRectI(canvas, sx - 15f, sy - 16f, 30f, 4f, "#8b5a2b")
            drawRectI(canvas, sx - 14f, sy - 16f, 28f, 1.5f, "#a16207")

            when {
                iid.contains("tavern") || nm.contains("ale") || nm.contains("feast") || nm.contains("dining") -> {
                    // Trencher roast platter & two frothy tankards
                    drawRectI(canvas, sx - 4f, sy - 18f, 9f, 4f, "#94a3b8")
                    drawRectI(canvas, sx - 2f, sy - 20f, 5f, 3f, "#b45309")
                    drawRectI(canvas, sx - 12f, sy - 20f, 4f, 5f, "#78350f")
                    drawRectI(canvas, sx - 12f, sy - 21f, 4f, 2f, "#fef3c7")
                    drawRectI(canvas, sx + 7f, sy - 19f, 4f, 5f, "#64748b")
                    drawRectI(canvas, sx + 7f, sy - 20f, 4f, 2f, "#fef3c7")
                }
                nm.contains("map") || nm.contains("chart") || nm.contains("strategy") -> {
                    // Unrolled parchment map, compass & pins
                    drawRectI(canvas, sx - 10f, sy - 17f, 18f, 6f, "#fef3c7")
                    drawRectI(canvas, sx - 8f, sy - 16f, 7f, 2f, "#0284c7")
                    drawRectI(canvas, sx + 1f, sy - 15f, 5f, 2f, "#b45309")
                    drawRectI(canvas, sx - 4f, sy - 17f, 2f, 2f, "#dc2626")
                    drawRectI(canvas, sx + 10f, sy - 18f, 3f, 3f, "#c89b3c")
                }
                iid.contains("townhall") || iid.contains("scriptorium") || iid.contains("study") || nm.contains("desk") -> {
                    // Parchment stack, quill & inkpot + brass candle
                    drawRectI(canvas, sx - 11f, sy - 18f, 10f, 4f, "#fef3c7")
                    drawRectI(canvas, sx - 9f, sy - 17f, 6f, 1.5f, "#475569")
                    drawRectI(canvas, sx + 2f, sy - 19f, 3f, 4f, "#1e293b")
                    drawRectI(canvas, sx + 3f, sy - 23f, 2f, 4f, "#e2e8f0")
                    drawRectI(canvas, sx + 8f, sy - 19f, 3f, 4f, "#c89b3c")
                    drawRectI(canvas, sx + 8.5f, sy - 22f, 2f, 3f, "#fef9c3")
                }
                else -> {
                    // Rustic bowl, bread & clay jug
                    drawRectI(canvas, sx - 9f, sy - 18f, 7f, 3f, "#92400e")
                    drawRectI(canvas, sx - 7f, sy - 20f, 4f, 2f, "#eab308")
                    drawRectI(canvas, sx + 4f, sy - 20f, 5f, 5f, "#78716c")
                    drawRectI(canvas, sx + 5f, sy - 22f, 3f, 2f, "#a8a29e")
                }
            }
        }

        NodeKind.DECOR_RACK_WEAPONS -> {
            drawEllipseFill(canvas, sx, sy + 2f, 15f, 6f, Color.argb(86, 0, 0, 0))
            // Timber A-frame weapon stand
            drawRectI(canvas, sx - 12f, sy - 25f, 3f, 26f, "#4a2b13")
            drawRectI(canvas, sx + 9f, sy - 25f, 3f, 26f, "#4a2b13")
            drawRectI(canvas, sx - 13f, sy - 22f, 26f, 3f, "#7c4a24")
            drawRectI(canvas, sx - 13f, sy - 6f, 26f, 3f, "#6b3e1e")
            if (iid.contains("woods") || nm.contains("bow")) {
                // Yew longbows & arrow quiver
                drawRectI(canvas, sx - 8f, sy - 24f, 2f, 18f, "#92400e")
                drawRectI(canvas, sx - 6f, sy - 23f, 1f, 16f, "#e2e8f0")
                drawRectI(canvas, sx - 1f, sy - 24f, 2f, 18f, "#7c2d12")
                drawRectI(canvas, sx + 1f, sy - 23f, 1f, 16f, "#e2e8f0")
                drawRectI(canvas, sx + 5f, sy - 16f, 4f, 10f, "#78350f")
                drawRectI(canvas, sx + 5f, sy - 20f, 2f, 4f, "#ef4444")
                drawRectI(canvas, sx + 7f, sy - 21f, 2f, 5f, "#f8fafc")
            } else {
                // Broadsword, spear & heater shield
                drawRectI(canvas, sx - 8f, sy - 26f, 3f, 20f, "#cbd5e1")
                drawRectI(canvas, sx - 10f, sy - 23f, 7f, 2f, "#c89b3c")
                drawRectI(canvas, sx - 2f, sy - 29f, 2f, 23f, "#6b3e1e")
                drawRectI(canvas, sx - 3f, sy - 33f, 4f, 5f, "#e2e8f0")
                drawRectI(canvas, sx + 3f, sy - 20f, 8f, 10f, "#475569")
                drawRectI(canvas, sx + 5f, sy - 18f, 4f, 6f, "#c89b3c")
            }
        }

        NodeKind.DECOR_ARMOR_STAND -> {
            drawEllipseFill(canvas, sx, sy + 2f, 11f, 5f, Color.argb(85, 0, 0, 0))
            val isLeather = iid.contains("tannery") || nm.contains("leather")
            val isDark = iid.contains("caldera") || iid.contains("ruins")
            val chestCol = when {
                isLeather -> "#7c2d12"
                isDark -> "#334155"
                else -> "#64748b"
            }
            val trimCol = when {
                isLeather -> "#d97706"
                isDark -> "#a855f7"
                else -> "#cbd5e1"
            }
            // Stand post & crossbar
            drawRectI(canvas, sx - 7f, sy - 2f, 14f, 3f, "#4a2b13")
            drawRectI(canvas, sx - 2f, sy - 29f, 4f, 28f, "#5c3419")
            drawRectI(canvas, sx - 9f, sy - 22f, 18f, 3f, "#5c3419")
            // Cuirass & pauldrons
            drawRectI(canvas, sx - 7f, sy - 23f, 14f, 13f, chestCol)
            drawRectI(canvas, sx - 10f, sy - 24f, 4f, 5f, trimCol)
            drawRectI(canvas, sx + 6f, sy - 24f, 4f, 5f, trimCol)
            drawRectI(canvas, sx - 2f, sy - 22f, 4f, 10f, trimCol)
            // Helm / Hood
            drawRectI(canvas, sx - 4f, sy - 32f, 8f, 7f, chestCol)
            drawRectI(canvas, sx - 3f, sy - 33f, 6f, 2f, trimCol)
            drawRectI(canvas, sx - 2f, sy - 29f, 4f, 2f, "#0f172a")
        }

        NodeKind.DECOR_BOOKCASE -> {
            drawEllipseFill(canvas, sx, sy + 2f, 14f, 6f, Color.argb(92, 0, 0, 0))
            drawRectI(canvas, sx - 13f, sy - 33f, 26f, 34f, "#5c3419")
            drawRectI(canvas, sx - 11f, sy - 31f, 22f, 29f, "#3b2110")
            drawRectI(canvas, sx - 12f, sy - 22f, 24f, 2f, "#7c4a24")
            drawRectI(canvas, sx - 12f, sy - 12f, 24f, 2f, "#7c4a24")
            when {
                iid.contains("apothecary") || nm.contains("reagent") -> {
                    // Potion vials & herb jars
                    drawRectI(canvas, sx - 9f, sy - 29f, 4f, 6f, "#38bdf8")
                    drawRectI(canvas, sx - 3f, sy - 30f, 4f, 7f, "#a855f7")
                    drawRectI(canvas, sx + 3f, sy - 28f, 4f, 5f, "#34d399")
                    drawRectI(canvas, sx - 9f, sy - 19f, 5f, 6f, "#f43f5e")
                    drawRectI(canvas, sx - 2f, sy - 18f, 4f, 5f, "#fbbf24")
                    drawRectI(canvas, sx + 4f, sy - 20f, 5f, 7f, "#14b8a6")
                    drawRectI(canvas, sx - 8f, sy - 10f, 7f, 7f, "#854d0e")
                    drawRectI(canvas, sx + 2f, sy - 10f, 7f, 7f, "#4d7c0f")
                }
                iid.contains("tannery") || nm.contains("cloth") -> {
                    // Folded dyed bolts & hides
                    drawRectI(canvas, sx - 10f, sy - 29f, 9f, 6f, "#991b1b")
                    drawRectI(canvas, sx + 1f, sy - 29f, 9f, 6f, "#1d4ed8")
                    drawRectI(canvas, sx - 10f, sy - 19f, 9f, 6f, "#15803d")
                    drawRectI(canvas, sx + 1f, sy - 19f, 9f, 6f, "#d97706")
                    drawRectI(canvas, sx - 9f, sy - 10f, 18f, 7f, "#9a5b32")
                }
                else -> {
                    // Packed archive tomes & scroll cubbies
                    drawRectI(canvas, sx - 10f, sy - 30f, 4f, 8f, "#7f1d1d")
                    drawRectI(canvas, sx - 5f, sy - 29f, 4f, 7f, "#1e3a8a")
                    drawRectI(canvas, sx + 1f, sy - 30f, 5f, 8f, "#78350f")
                    drawRectI(canvas, sx + 7f, sy - 29f, 3f, 7f, "#4c1d95")
                    drawRectI(canvas, sx - 9f, sy - 20f, 5f, 8f, "#0f766e")
                    drawRectI(canvas, sx - 2f, sy - 19f, 5f, 7f, "#b45309")
                    drawRectI(canvas, sx + 4f, sy - 20f, 6f, 8f, "#991b1b")
                    drawRectI(canvas, sx - 9f, sy - 9f, 8f, 5f, "#fef3c7")
                    drawRectI(canvas, sx + 2f, sy - 10f, 7f, 6f, "#1e293b")
                }
            }
        }

        NodeKind.DECOR_CANDELABRA -> {
            drawEllipseFill(canvas, sx, sy + 2f, 9f, 4.5f, Color.argb(84, 0, 0, 0))
            val isGold = iid.contains("sanctuary") || iid.contains("townhall") || iid.contains("secret")
            val metalDark = if (isGold) "#92400e" else "#1e293b"
            val metalBright = if (isGold) "#eab308" else "#475569"
            drawRectI(canvas, sx - 6f, sy - 3f, 12f, 4f, metalDark)
            drawRectI(canvas, sx - 2f, sy - 28f, 4f, 26f, metalBright)
            drawRectI(canvas, sx - 9f, sy - 25f, 18f, 3f, metalDark)
            // Three tallow candles
            drawRectI(canvas, sx - 9f, sy - 31f, 3f, 6f, "#fef3c7")
            drawRectI(canvas, sx - 1.5f, sy - 34f, 3f, 7f, "#fef3c7")
            drawRectI(canvas, sx + 6f, sy - 31f, 3f, 6f, "#fef3c7")
            if (!nightLit) {
                drawRectI(canvas, sx - 8f, sy - 33f, 2f, 2f, "#f59e0b")
            }
        }

        NodeKind.DECOR_PILLAR -> {
            drawEllipseFill(canvas, sx, sy + 2f, 13f, 6f, Color.argb(95, 0, 0, 0))
            val isCavern = iid.contains("warren") || iid.contains("mine") || iid.contains("cavern") || nm.contains("stalagmite")
            val isTimber = iid.contains("tavern") || iid.contains("tannery") || iid.contains("tower") || iid.contains("harbor") || iid.contains("hut") || iid.contains("shack") || nm.contains("beam")
            val isRunic = iid.contains("caldera") || iid.contains("ruins") || iid.contains("catacombs") || iid.contains("sanctum")
            when {
                isCavern -> {
                    // Tapered cavern stalagmite
                    drawRectI(canvas, sx - 10f, sy - 10f, 20f, 11f, "#334155")
                    drawRectI(canvas, sx - 8f, sy - 22f, 16f, 14f, "#475569")
                    drawRectI(canvas, sx - 5f, sy - 34f, 10f, 13f, "#64748b")
                    drawRectI(canvas, sx - 2f, sy - 41f, 4f, 8f, "#94a3b8")
                    if (iid.contains("warren")) {
                        drawRectI(canvas, sx - 7f, sy - 12f, 5f, 4f, "#365314")
                    }
                }
                isTimber -> {
                    // Heavy timber support pillar with iron bands
                    drawRectI(canvas, sx - 7f, sy - 3f, 14f, 4f, "#475569")
                    drawRectI(canvas, sx - 5f, sy - 39f, 10f, 37f, "#5c3419")
                    drawRectI(canvas, sx - 4f, sy - 39f, 4f, 36f, "#7c4a24")
                    drawRectI(canvas, sx - 6f, sy - 14f, 12f, 2f, "#334155")
                    drawRectI(canvas, sx - 6f, sy - 30f, 12f, 2f, "#334155")
                    drawRectI(canvas, sx - 8f, sy - 42f, 16f, 4f, "#4a2b13")
                }
                isRunic -> {
                    // Dark carved basalt/obsidian pillar with subtle rune inlay
                    val runeCol = if (iid.contains("caldera")) "#f97316" else "#a855f7"
                    drawRectI(canvas, sx - 9f, sy - 4f, 18f, 5f, "#1e293b")
                    drawRectI(canvas, sx - 7f, sy - 38f, 14f, 35f, "#272b35")
                    drawRectI(canvas, sx - 5f, sy - 38f, 5f, 34f, "#3f4552")
                    drawRectI(canvas, sx - 9f, sy - 42f, 18f, 5f, "#475569")
                    drawRectI(canvas, sx - 2f, sy - 24f, 4f, 6f, runeCol)
                }
                else -> {
                    // Fluted pale limestone / marble column
                    drawRectI(canvas, sx - 9f, sy - 4f, 18f, 5f, "#64748b")
                    drawRectI(canvas, sx - 7f, sy - 38f, 14f, 35f, "#94a3b8")
                    drawRectI(canvas, sx - 5f, sy - 38f, 6f, 34f, "#cbd5e1")
                    drawRectI(canvas, sx - 2f, sy - 36f, 2f, 30f, "#64748b")
                    drawRectI(canvas, sx - 9f, sy - 42f, 18f, 5f, "#cbd5e1")
                    drawRectI(canvas, sx - 8f, sy - 40f, 16f, 2f, "#c89b3c")
                }
            }
        }

        NodeKind.DECOR_CRYSTAL -> {
            drawEllipseFill(canvas, sx, sy + 2f, 12f, 5f, Color.argb(84, 0, 0, 0))
            val (cDark, cMid, cBright) = when (node.biome) {
                BiomeId.WOODS -> Triple("#047857", "#10b981", "#6ee7b7")
                BiomeId.CALDERA -> Triple("#c2410c", "#f97316", "#fde047")
                BiomeId.RUINS -> Triple("#6d28d9", "#a855f7", "#e879f9")
                else -> Triple("#0284c7", "#38bdf8", "#bae6fd")
            }
            drawRectI(canvas, sx - 9f, sy - 4f, 18f, 5f, "#334155")
            drawRectI(canvas, sx - 8f, sy - 16f, 6f, 13f, cDark)
            drawRectI(canvas, sx - 7f, sy - 18f, 3f, 13f, cMid)
            drawRectI(canvas, sx - 3f, sy - 26f, 7f, 23f, cMid)
            drawRectI(canvas, sx - 2f, sy - 28f, 3f, 22f, cBright)
            drawRectI(canvas, sx + 4f, sy - 14f, 5f, 11f, cDark)
            drawRectI(canvas, sx + 5f, sy - 15f, 2f, 9f, cBright)
        }

        NodeKind.DECOR_CAULDRON -> {
            drawEllipseFill(canvas, sx, sy + 2f, 13f, 6f, Color.argb(92, 0, 0, 0))
            val brewCol = if (node.biome == BiomeId.CALDERA) "#f97316" else "#10b981"
            // Ember bed & iron legs
            drawRectI(canvas, sx - 7f, sy - 2f, 14f, 3f, "#9a3412")
            drawRectI(canvas, sx - 9f, sy - 5f, 3f, 6f, "#1e293b")
            drawRectI(canvas, sx + 6f, sy - 5f, 3f, 6f, "#1e293b")
            // Iron cauldron body & rim
            drawRectI(canvas, sx - 11f, sy - 16f, 22f, 13f, "#1e293b")
            drawRectI(canvas, sx - 9f, sy - 15f, 8f, 10f, "#334155")
            drawRectI(canvas, sx - 12f, sy - 18f, 24f, 4f, "#475569")
            drawRectI(canvas, sx - 9f, sy - 17f, 18f, 3f, brewCol)
        }

        NodeKind.DECOR_SCONCE -> {
            // Iron wall-edge / freestanding torch sconce
            drawEllipseFill(canvas, sx, sy + 1f, 7f, 3.5f, Color.argb(72, 0, 0, 0))
            drawRectI(canvas, sx - 4f, sy - 3f, 8f, 4f, "#334155")
            drawRectI(canvas, sx - 1.5f, sy - 24f, 3f, 22f, "#1e293b")
            drawRectI(canvas, sx - 5f, sy - 26f, 10f, 4f, "#475569")
            if (!nightLit) {
                drawRectI(canvas, sx - 3f, sy - 28f, 6f, 2f, "#9a3412")
            }
        }

        NodeKind.DECOR_PEW -> {
            drawEllipseFill(canvas, sx, sy + 2f, 16f, 6f, Color.argb(86, 0, 0, 0))
            val cushionCol = when {
                iid.contains("sanctuary") -> "#991b1b"
                iid.contains("chapel") || iid.contains("ruins") -> "#4c1d95"
                else -> "#78350f"
            }
            drawRectI(canvas, sx - 14f, sy - 11f, 4f, 12f, "#4a2b13")
            drawRectI(canvas, sx + 10f, sy - 11f, 4f, 12f, "#4a2b13")
            drawRectI(canvas, sx - 15f, sy - 10f, 30f, 6f, "#6b3e1e")
            drawRectI(canvas, sx - 13f, sy - 11f, 26f, 3f, cushionCol)
            drawRectI(canvas, sx - 14f, sy - 18f, 28f, 5f, "#5c3419")
            drawRectI(canvas, sx - 13f, sy - 19f, 26f, 2f, "#854d0e")
        }

        NodeKind.DECOR_CRATES -> {
            drawEllipseFill(canvas, sx, sy + 2f, 15f, 7f, Color.argb(88, 0, 0, 0))
            val isCoal = iid.contains("smithy") || iid.contains("caldera") || iid.contains("mine")
            // Back crate
            drawRectI(canvas, sx - 12f, sy - 18f, 14f, 15f, "#6b3e1e")
            drawRectI(canvas, sx - 11f, sy - 19f, 12f, 3f, "#9a5b32")
            drawRectI(canvas, sx - 10f, sy - 14f, 10f, 2f, "#4a2b13")
            // Front crate
            drawRectI(canvas, sx - 2f, sy - 12f, 13f, 13f, "#7c4a24")
            drawRectI(canvas, sx - 1f, sy - 13f, 11f, 3f, "#b45309")
            // Bulging sack (coal or grain/salt)
            drawRectI(canvas, sx + 5f, sy - 8f, 8f, 9f, if (isCoal) "#1e293b" else "#d6d3d1")
            drawRectI(canvas, sx + 6f, sy - 10f, 6f, 3f, if (isCoal) "#334155" else "#fef3c7")
        }

        else -> {}
    }
}

internal fun drawInteriorDecorDynamic(
    canvas: Canvas,
    node: WorldNode,
    sx: Float,
    sy: Float,
    time: Float,
) {
    val iid = node.interiorId.orEmpty()
    when (node.kind) {
        NodeKind.DECOR_SCONCE -> {
            val flk = sin(time * 12.5f + node.x.toFloat() * 1.7f + node.y.toFloat()) * 1.3f
            val (cOuter, cMid, cCore) = when {
                iid.contains("ruins") || iid.contains("catacombs") || iid.contains("chapel") ->
                    Triple("#7e22ce", "#c084fc", "#f3e8ff")
                iid.contains("coast") || iid.contains("secret") ->
                    Triple("#0284c7", "#38bdf8", "#e0f2fe")
                else ->
                    Triple("#dc2626", "#f59e0b", "#fef08a")
            }
            drawRectI(canvas, sx - 3.5f, sy - 31f, 7f, 5f, cOuter)
            drawRectI(canvas, sx - 2.5f, sy - 33f - flk * 0.4f, 5f, 5f, cMid)
            drawRectI(canvas, sx - 1f, sy - 32f - flk * 0.6f, 2f, 3f, cCore)
        }

        NodeKind.DECOR_CANDELABRA -> {
            val flk1 = sin(time * 10.2f + node.x.toFloat()) * 1.0f
            val flk2 = cos(time * 11.4f + node.y.toFloat()) * 1.0f
            drawRectI(canvas, sx - 8.5f, sy - 34f - flk1 * 0.3f, 2f, 3f, "#fbbf24")
            drawRectI(canvas, sx - 1f, sy - 38f - flk2 * 0.4f, 2f, 4f, "#fef08a")
            drawRectI(canvas, sx + 6.5f, sy - 34f + flk1 * 0.3f, 2f, 3f, "#fbbf24")
        }

        NodeKind.DECOR_CRYSTAL -> {
            val phase = node.x.toFloat() * 1.9f + node.y.toFloat()
            val glint = 0.45f + 0.55f * sin(time * 3.8f + phase)
            val col = when (node.biome) {
                BiomeId.WOODS -> "#a7f3d0"
                BiomeId.CALDERA -> "#fef08a"
                BiomeId.RUINS -> "#f5d0fe"
                else -> "#e0f2fe"
            }
            drawRectColorI(canvas, sx - 1f, sy - 24f, 2f, 4f, argbWithAlpha(parseHexColor(col), glint))
            if (sin(time * 4.5f + phase) > 0.25f) {
                drawRectI(canvas, sx + 5f, sy - 13f, 2f, 2f, "#ffffff")
            }
        }

        NodeKind.DECOR_CAULDRON -> {
            val phase = node.x.toFloat() + node.y.toFloat()
            val bub1 = ((time * 10f + phase * 3f) % 10f).roundToInt().toFloat()
            val bub2 = ((time * 8f + phase * 5f + 4f) % 10f).roundToInt().toFloat()
            val col = if (node.biome == BiomeId.CALDERA) "#fbbf24" else "#6ee7b7"
            drawRectColorI(canvas, sx - 4f, sy - 18f - bub1, 2.5f, 2.5f, Color.argb(180, 226, 232, 240))
            drawRectI(canvas, sx + 2f, sy - 17f - bub2, 2f, 2f, col)
            val flk = if (sin(time * 11f) > 0f) "#f97316" else "#ef4444"
            drawRectI(canvas, sx - 4f, sy - 2f, 8f, 2f, flk)
        }

        else -> {}
    }
}
