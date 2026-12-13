package com.example.ui.modals

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameUiSnapshot
import com.example.game.GameViewModel
import com.example.game.data.*
import com.example.game.engine.MINIMAP_TILE_COLOR_INT
import com.example.game.engine.biomeName
import com.example.game.engine.setStatus
import com.example.game.model.*
import com.example.game.world.BIOME_META
import com.example.ui.canvas.MagicItemSpriteCanvas
import com.example.ui.inspector.*
import com.example.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun LiveDungeonFloorMapPanel(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
    building: BuildingPortal,
    modifier: Modifier = Modifier,
) {
    val t = LocalUiTokens.current
    val session = viewModel.session
    val imap = building.interiorMap
    val nodes = session.getActiveNodes()
    val npcs = session.getActiveNpcs()
    val enemies = session.getActiveEnemies()
    val dungeonClues = session.player.treasureClues.filter {
        it.interiorId == building.interiorId && it.coordsRevealed
    }

    val floorBmp = remember(building.interiorId, uiState.revision) {
        val bmp = Bitmap.createBitmap(imap.width, imap.height, Bitmap.Config.ARGB_8888)
        val px = IntArray(imap.width * imap.height)
        for (ty in 0 until imap.height) {
            val row = imap.tiles[ty]
            val off = ty * imap.width
            for (tx in 0 until imap.width) {
                px[off + tx] = MINIMAP_TILE_COLOR_INT[row[tx]] ?: android.graphics.Color.rgb(50, 55, 66)
            }
        }
        bmp.setPixels(px, 0, imap.width, 0, 0, imap.width, imap.height)
        bmp.asImageBitmap()
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        RpgPanelCard(contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = building.name,
                        color = t.accentText,
                        fontFamily = CinzelFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                    )
                    RpgChipBadge(
                        text = if (building.isDungeon) "Live Dungeon Map" else "Interior Floor",
                        color = if (building.isDungeon) RpgColors.Violet else RpgColors.Gold,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    RpgChipBadge("Player", RpgColors.Gold)
                    RpgChipBadge("Exit", Color(0xFFE5B94C))
                    RpgChipBadge("Levers/Plates", RpgColors.Cyan)
                    RpgChipBadge("Gates", RpgColors.HpBright)
                    RpgChipBadge("Cracked/Chests", RpgColors.Gold)
                    RpgChipBadge("Traps", RpgColors.Orange)
                    if (dungeonClues.isNotEmpty()) RpgChipBadge("Treasure X", RpgColors.Orange)
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(t.radiusMd))
                .background(Color(0xFF0C0D11))
                .border(1.5.dp, t.borderStrong, RoundedCornerShape(t.radiusMd)),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxHeight()
                    .aspectRatio(imap.width.toFloat() / imap.height.toFloat())
                    .testTag("live_dungeon_floor_canvas")
                    .pointerInput(building.interiorId) {
                        detectTapGestures { offset ->
                            val wx = (offset.x / size.width * imap.width).toDouble().coerceIn(1.5, imap.width - 2.0)
                            val wy = (offset.y / size.height * imap.height).toDouble().coerceIn(1.5, imap.height - 2.0)
                            session.player.targetX = wx
                            session.player.targetY = wy
                            setStatus(session, "Pathing inside ${building.name} to (${wx.roundToInt()}, ${wy.roundToInt()}).")
                        }
                    },
            ) {
                val w = size.width
                val h = size.height
                val cellW = w / imap.width.toFloat()
                val cellH = h / imap.height.toFloat()
                drawImage(
                    image = floorBmp,
                    dstOffset = IntOffset.Zero,
                    dstSize = IntSize(w.roundToInt(), h.roundToInt()),
                )

                fun pt(wx: Double, wy: Double): Offset = Offset((wx * cellW).toFloat(), (wy * cellH).toFloat())

                // Exit portal
                val ex = pt(building.exitDoorX, building.exitDoorY)
                drawRect(Color(0xFFE5B94C), topLeft = Offset(ex.x - 6f, ex.y - 6f), size = androidx.compose.ui.geometry.Size(12f, 12f))

                // Nodes (mechanisms, cracked walls, traps, chests, stations)
                for (n in nodes) {
                    if (n.respawnTimer > 0.0) continue
                    val c = pt(n.x, n.y)
                    when (n.kind) {
                        NodeKind.DUNGEON_LEVER, NodeKind.PRESSURE_PLATE -> {
                            drawCircle(if (n.triggered) RpgColors.EmeraldLight else RpgColors.Cyan, radius = 5.5f, center = c)
                        }
                        NodeKind.DUNGEON_GATE -> {
                            drawRect(
                                color = if (n.unlocked) RpgColors.EmeraldLight else RpgColors.HpBright,
                                topLeft = Offset(c.x - 8f, c.y - 3f),
                                size = androidx.compose.ui.geometry.Size(16f, 6f),
                            )
                        }
                        NodeKind.CRACKED_WALL -> if (!n.unlocked) {
                            drawRect(
                                color = RpgColors.Gold,
                                topLeft = Offset(c.x - 5.5f, c.y - 5.5f),
                                size = androidx.compose.ui.geometry.Size(11f, 11f),
                                style = Stroke(2f),
                            )
                        }
                        NodeKind.TRAP_SPIKE, NodeKind.TRAP_DART -> {
                            drawLine(RpgColors.Orange, Offset(c.x - 4f, c.y - 4f), Offset(c.x + 4f, c.y + 4f), 2f)
                            drawLine(RpgColors.Orange, Offset(c.x + 4f, c.y - 4f), Offset(c.x - 4f, c.y + 4f), 2f)
                        }
                        NodeKind.TREASURE_CHEST, NodeKind.SUPPLY_CHEST -> if (!n.unlocked) {
                            drawRect(RpgColors.Gold, topLeft = Offset(c.x - 5f, c.y - 5f), size = androidx.compose.ui.geometry.Size(10f, 10f))
                        }
                        NodeKind.SHRINE, NodeKind.CAMPFIRE, NodeKind.ANVIL_FORGE, NodeKind.COOKING_HEARTH, NodeKind.ALCHEMY_TABLE, NodeKind.CRAFTING_BENCH, NodeKind.BANK_CHEST, NodeKind.REST_BED -> {
                            drawCircle(RpgColors.MpBright, radius = 4f, center = c)
                        }
                        else -> Unit
                    }
                }

                // Dungeon treasure X marks
                for (clue in dungeonClues) {
                    val c = pt(clue.x.toDouble(), clue.y.toDouble())
                    drawLine(RpgColors.Orange, Offset(c.x - 7f, c.y - 7f), Offset(c.x + 7f, c.y + 7f), 2.8f)
                    drawLine(RpgColors.Orange, Offset(c.x + 7f, c.y - 7f), Offset(c.x - 7f, c.y + 7f), 2.8f)
                    drawCircle(RpgColors.Gold, radius = 9f, center = c, style = Stroke(1.4f))
                }

                // NPCs & Enemies
                for (npc in npcs) {
                    if (npc.dead) continue
                    drawCircle(RpgColors.EmeraldLight, radius = 4.5f, center = pt(npc.x, npc.y))
                }
                for (en in enemies) {
                    if (en.dead) continue
                    drawCircle(if (en.isBoss) RpgColors.Violet else RpgColors.HpBright, radius = if (en.isBoss) 7f else 4.5f, center = pt(en.x, en.y))
                }

                // Player
                val pPos = pt(uiState.playerX, uiState.playerY)
                drawCircle(Color.White, radius = 7.5f, center = pPos)
                drawCircle(RpgColors.Gold, radius = 5f, center = pPos)
            }
        }
    }
}

@Composable
fun TreasureHuntsTabPanel(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
    modifier: Modifier = Modifier,
) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    val player = viewModel.session.player
    val cartoLv = player.skills[SkillId.CARTOGRAPHY] ?: 0.0
    val gear = remember(uiState.revision) { getCartographyGearBonuses(player, uiState.currentZone) }
    val clues = player.treasureClues

    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            RpgPanelCard(
                modifier = Modifier.clickable {
                    inspector.show(
                        buildGenericInfoDetail(
                            title = "Cartography & Survey Telemetry",
                            subtitle = "Cartography Lv.${cartoLv.toInt()} · Hunts Done: ${uiState.treasureHuntsCompleted}",
                            accentHex = "#E5B94C",
                            monogram = "🧭",
                            paragraphs = listOf(
                                "Cartography skill and specialized survey gear expand fog-of-war sight radius, spyglass reach, treasure gold yield, and secret detection.",
                            ),
                            sections = listOf(
                                DetailSection(
                                    heading = "Active Survey Modifiers",
                                    rows = listOf(
                                        DetailRow("Fog Sight Bonus", "+${gear.revealRadiusBonus} tiles", DetailTone.ACCENT),
                                        DetailRow("Spyglass Sweep Bonus", "+${gear.spyglassRadiusBonus} tiles", DetailTone.ACCENT),
                                        DetailRow("Treasure Coin Multiplier", "+${((gear.treasureGoldMult - 1.0) * 100).roundToInt()}%", DetailTone.GOLD),
                                        DetailRow("Bonus Gem Chance", "+${(gear.treasureGemBonusChance * 100).roundToInt()}%", DetailTone.MAGIC),
                                        DetailRow("Auto-Secret Sense", if (gear.autoSecretSense) "Active" else "Not active", if (gear.autoSecretSense) DetailTone.POSITIVE else DetailTone.NEUTRAL),
                                    ),
                                ),
                            ),
                        ),
                    )
                },
                contentPadding = PaddingValues(10.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Cartography Lv.${cartoLv.toInt()} · Hunts Done: ${uiState.treasureHuntsCompleted}",
                            color = t.accentText,
                            fontFamily = CinzelFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                        )
                        RpgChipBadge("${clues.size} Active", RpgColors.Gold)
                    }
                    Text(
                        text = buildString {
                            append("Sight +${gear.revealRadiusBonus} · Spyglass +${gear.spyglassRadiusBonus}t")
                            if (gear.treasureGoldMult > 1.0) append(" · +${((gear.treasureGoldMult - 1.0) * 100).roundToInt()}% Gold")
                            if (gear.treasureGemBonusChance > 0.0) append(" · +${(gear.treasureGemBonusChance * 100).roundToInt()}% Gem Odds")
                            if (gear.autoSecretSense) append(" · Auto-Secret Sense")
                        },
                        color = t.textSecondary,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.5.sp,
                    )
                }
            }
        }

        if (clues.isEmpty()) {
            item {
                RpgPanelCard {
                    Text(
                        text = "No active treasure hunts yet. Open Treasure Maps, Encrypted Riddle Scrolls, Expedition Ledgers, or Dungeon Vault Charts from your Pack — or defeat realm bosses and use Survey Spyglass while exploring!",
                        color = t.textMuted,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                    )
                }
            }
        } else {
            items(clues, key = { it.id }) { clue ->
                val kindColor = when (clue.kind) {
                    TreasureClueKind.STANDARD -> RpgColors.Gold
                    TreasureClueKind.RIDDLE -> RpgColors.Cyan
                    TreasureClueKind.CHAIN -> RpgColors.Violet
                    TreasureClueKind.DUNGEON -> RpgColors.Orange
                }
                val kindLabel = when (clue.kind) {
                    TreasureClueKind.STANDARD -> "Map · T${clue.tier}"
                    TreasureClueKind.RIDDLE -> "Riddle · T${clue.tier}"
                    TreasureClueKind.CHAIN -> "Chain ${clue.chainStep}/${clue.chainTotal}"
                    TreasureClueKind.DUNGEON -> "Dungeon Vault · T${clue.tier}"
                }
                RpgPanelCard(
                    modifier = Modifier
                        .testTag("treasure_clue_card_${clue.id}")
                        .clickable {
                            inspector.show(
                                buildTreasureClueDetail(
                                    clue = clue,
                                    zoneName = biomeName(clue.zoneId),
                                    actions = listOf(
                                        DetailAction(
                                            label = if (clue.coordsRevealed) "Pin X on Atlas" else "Pin Region on Atlas",
                                            isPrimary = true,
                                        ) { viewModel.pinTreasureClueWaypoint(clue) },
                                    ),
                                ),
                            )
                        },
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(clue.title, color = t.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            RpgChipBadge(kindLabel, kindColor)
                            if (clue.guardianAmbush) {
                                RpgChipBadge("Guarded", RpgColors.HpBright)
                            }
                        }
                        if (!clue.riddleText.isNullOrBlank()) {
                            Text(
                                text = "\"${clue.riddleText}\"",
                                color = if (clue.coordsRevealed) t.textSecondary else RpgColors.Gold,
                                fontStyle = FontStyle.Italic,
                                fontSize = 11.5.sp,
                                lineHeight = 15.sp,
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val locText = when {
                                clue.coordsRevealed && clue.interiorId != null -> "${biomeName(clue.zoneId)} Dungeon (${clue.x}, ${clue.y})"
                                clue.coordsRevealed -> "${biomeName(clue.zoneId)} (${clue.x}, ${clue.y})"
                                else -> "${biomeName(clue.zoneId)} · Approach landmark or use Survey Spyglass"
                            }
                            Text(
                                text = locText,
                                color = t.textMuted,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.5.sp,
                                modifier = Modifier.weight(1f),
                            )
                            RpgOutlineButton(
                                text = if (clue.coordsRevealed) "Pin X" else "Pin Area",
                                compact = true,
                                onClick = { viewModel.pinTreasureClueWaypoint(clue) },
                                modifier = Modifier.heightIn(min = 48.dp).testTag("pin_clue_${clue.id}"),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RealmMilestonesTabPanel(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
    selectedZone: BiomeId,
    modifier: Modifier = Modifier,
) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    val summary = uiState.realmSummaries.firstOrNull { it.zoneId == selectedZone }
    val zoneName = BIOME_META[selectedZone]?.name ?: selectedZone.wire

    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (summary != null) {
            item {
                RpgPanelCard(
                    modifier = Modifier.clickable {
                        inspector.show(
                            buildGenericInfoDetail(
                                title = "$zoneName Survey Breakdown",
                                subtitle = "${summary.completionPct}% Charted",
                                accentHex = summary.accentHex,
                                monogram = "🗺",
                                sections = listOf(
                                    DetailSection(
                                        heading = "Realm Completion Metrics",
                                        rows = listOf(
                                            DetailRow("Overworld Tiles Explored", "${summary.tilePct}%", DetailTone.ACCENT),
                                            DetailRow("Landmarks Discovered", "${summary.landmarksDiscovered} / ${summary.landmarksTotal}", DetailTone.GOLD),
                                            DetailRow("Outposts & Minor Sites", "${summary.structuresDiscovered} / ${summary.structuresTotal}", DetailTone.POSITIVE),
                                            DetailRow("Waystones Attuned", "${summary.waystonesAttuned} / ${summary.waystonesTotal}", DetailTone.MAGIC),
                                        ),
                                    ),
                                ),
                            ),
                        )
                    },
                    contentPadding = PaddingValues(10.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("$zoneName Survey Progress", color = t.accentText, fontFamily = CinzelFamily, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                            Text("${summary.completionPct}%", color = RpgColors.Gold, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        RpgProgressBar(progress = summary.completionPct / 100f, color = parseComposeColor(summary.accentHex))
                        Text(
                            text = "Map Tiles ${summary.tilePct}% · Landmarks ${summary.landmarksDiscovered}/${summary.landmarksTotal} · Sites ${summary.structuresDiscovered}/${summary.structuresTotal} · Waystones ${summary.waystonesAttuned}/${summary.waystonesTotal}",
                            color = t.textSecondary,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 10.sp,
                        )
                    }
                }
            }
        }

        items(REALM_MILESTONE_TIERS, key = { "${selectedZone.wire}_$it" }) { tierPct ->
            val def = remember(selectedZone, tierPct) { getRealmMilestoneReward(selectedZone, tierPct) }
            val claimed = summary?.claimedTiers?.contains(tierPct) == true
            val unlocked = (summary?.completionPct ?: 0) >= tierPct
            val previewTpl = def.itemRewards.firstOrNull()?.first
            val previewItem = remember(previewTpl) { previewTpl?.let { createItemFromTemplate(it, 1) } }

            RpgPanelCard(
                modifier = Modifier
                    .testTag("milestone_card_${selectedZone.wire}_$tierPct")
                    .clickable {
                        inspector.show(
                            buildRealmMilestoneDetail(
                                zoneName = zoneName,
                                def = def,
                                currentPct = summary?.completionPct ?: 0,
                                claimed = claimed,
                                actions = if (unlocked && !claimed) {
                                    listOf(
                                        DetailAction("Claim Milestone Reward", isPrimary = true) {
                                            viewModel.claimRealmMilestoneReward(selectedZone, tierPct)
                                        },
                                    )
                                } else emptyList(),
                            ),
                        )
                    },
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (previewItem != null) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(t.radiusSm))
                                .background(t.bgCanvas)
                                .border(1.dp, t.borderSubtle, RoundedCornerShape(t.radiusSm)),
                            contentAlignment = Alignment.Center,
                        ) {
                            MagicItemSpriteCanvas(
                                visuals = previewItem.visuals,
                                templateId = previewItem.templateId,
                                modifier = Modifier.size(30.dp),
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("${tierPct}% · ${def.title}", color = if (claimed) RpgColors.EmeraldLight else t.textPrimary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                        }
                        Text(
                            text = "+${def.gold}g · +${def.fame} Fame · ${def.itemRewards.joinToString { "${it.second}x ${getItemDisplayName(it.first)}" }}",
                            color = RpgColors.Gold,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 10.sp,
                        )
                        Text(
                            text = def.perkSummary,
                            color = t.textSecondary,
                            fontSize = 11.sp,
                        )
                    }
                    when {
                        claimed -> RpgChipBadge("Claimed", RpgColors.EmeraldLight)
                        unlocked -> RpgPrimaryButton(
                            text = "Claim",
                            compact = true,
                            onClick = { viewModel.claimRealmMilestoneReward(selectedZone, tierPct) },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("claim_milestone_${selectedZone.wire}_$tierPct"),
                        )
                        else -> RpgChipBadge("${summary?.completionPct ?: 0}/$tierPct%", t.textDim)
                    }
                }
            }
        }
    }
}
