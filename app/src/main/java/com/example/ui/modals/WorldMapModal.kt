package com.example.ui.modals

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameUiSnapshot
import com.example.game.GameViewModel
import com.example.game.data.getBiomeClimateProfile
import com.example.game.data.getBiomeWeatherBreakdown
import com.example.game.data.getBiomeWeatherMeta
import com.example.game.data.getWeatherLikelihoodTier
import com.example.game.model.BiomeId
import com.example.game.model.NodeKind
import com.example.game.world.BIOME_META
import com.example.game.world.BIOME_ORDER
import com.example.game.world.MAP_SIZE
import com.example.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun WorldMapModal(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
    onClose: () -> Unit,
) {
    val t = LocalUiTokens.current
    val session = viewModel.session
    session.ensureWorldLoaded()
    val player = session.player
    var selectedZone by remember { mutableStateOf(uiState.currentZone) }
    var subTab by remember { mutableStateOf("atlas") } // atlas | waystones | landmarks

    val zoneData = session.world.getValue(selectedZone)
    val zoneMeta = BIOME_META[selectedZone]
    val exploredGrid = session.exploredByZone[selectedZone]
    val mapBitmap = remember(selectedZone, uiState.revision) {
        val pixels = session.getOrCreateMinimapBuffer(selectedZone)
        val bmp = Bitmap.createBitmap(MAP_SIZE, MAP_SIZE, Bitmap.Config.ARGB_8888)
        val masked = IntArray(MAP_SIZE * MAP_SIZE)
        for (y in 0 until MAP_SIZE) {
            val row = exploredGrid?.getOrNull(y)
            val rowOff = y * MAP_SIZE
            for (x in 0 until MAP_SIZE) {
                masked[rowOff + x] = if (row != null && row[x]) pixels[rowOff + x] else 0xFF0C0D11.toInt()
            }
        }
        bmp.setPixels(masked, 0, MAP_SIZE, 0, 0, MAP_SIZE, MAP_SIZE)
        bmp.asImageBitmap()
    }
    val allWaystones = remember(uiState.revision) {
        BIOME_ORDER.flatMap { z ->
            session.world.getValue(z).nodes.filter { it.kind == NodeKind.WAYSTONE }
        }
    }
    val chargeQty = player.inventory.filter { it.templateId == "waystone_charge" }.sumOf { it.quantity }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.72f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
            shape = RoundedCornerShape(t.radiusLg),
            color = t.modalBg,
            border = BorderStroke(1.5.dp, t.accentBorder),
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = t.formatTitle("World Atlas & Waystones"),
                            color = t.textTitle,
                            fontFamily = t.displayFontFamily(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                        )
                        Text(
                            text = "${zoneMeta?.name ?: selectedZone.wire} · Tap map to pin waypoint · Charges: $chargeQty",
                            color = t.textMuted,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 10.5.sp,
                        )
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("world_map_close_button")) {
                        Icon(Icons.Default.Close, contentDescription = "Close Atlas", tint = t.textSecondary)
                    }
                }

                // Sub-tabs
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RpgTabPill("Atlas", subTab == "atlas", { subTab = "atlas" }, modifier = Modifier.testTag("map_tab_atlas"))
                    RpgTabPill("Waystones", subTab == "waystones", { subTab = "waystones" }, modifier = Modifier.testTag("map_tab_waystones"), badge = "${player.attunedWaystones.size}/${allWaystones.size}")
                    RpgTabPill("Landmarks", subTab == "landmarks", { subTab = "landmarks" }, modifier = Modifier.testTag("map_tab_landmarks"))
                }

                // 6-Biome selector
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    BIOME_ORDER.forEach { bId ->
                        val meta = BIOME_META[bId]
                        RpgTabPill(
                            label = meta?.name ?: bId.wire,
                            selected = selectedZone == bId,
                            onClick = { selectedZone = bId },
                            badge = if (bId == uiState.currentZone) "HERE" else null,
                        )
                    }
                }

                when (subTab) {
                    "atlas" -> {
                        val climate = remember(selectedZone) { getBiomeClimateProfile(selectedZone) }
                        val weatherBreakdown = remember(selectedZone) { getBiomeWeatherBreakdown(selectedZone) }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Regional Climate & Weather Odds Strip
                            RpgPanelCard(
                                modifier = Modifier.fillMaxWidth().testTag("world_atlas_climate_card"),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp),
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = "Climate: ${climate.climateLabel}",
                                            color = t.accentText,
                                            fontFamily = CinzelFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                        )
                                        if (selectedZone == uiState.currentZone) {
                                            val liveMeta = getBiomeWeatherMeta(uiState.currentZone, uiState.weather)
                                            RpgChipBadge(
                                                text = "Now: ${liveMeta.label}",
                                                color = parseComposeColor(liveMeta.colorHex),
                                            )
                                        }
                                    }
                                    Text(
                                        text = climate.climateSummary,
                                        color = t.textSecondary,
                                        fontSize = 10.5.sp,
                                        lineHeight = 13.5.sp,
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        weatherBreakdown.forEach { (wKind, pct) ->
                                            val wMeta = getBiomeWeatherMeta(selectedZone, wKind)
                                            val tier = getWeatherLikelihoodTier(pct)
                                            RpgChipBadge(
                                                text = "${wMeta.label} $pct% · $tier",
                                                color = parseComposeColor(wMeta.colorHex),
                                            )
                                        }
                                    }
                                }
                            }

                            // Interactive Map Canvas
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
                                        .aspectRatio(1f)
                                        .testTag("world_atlas_canvas")
                                        .pointerInput(selectedZone) {
                                            detectTapGestures { offset ->
                                                val wx = (offset.x / size.width * MAP_SIZE).toDouble().coerceIn(2.0, (MAP_SIZE - 3).toDouble())
                                                val wy = (offset.y / size.height * MAP_SIZE).toDouble().coerceIn(2.0, (MAP_SIZE - 3).toDouble())
                                                viewModel.setCustomWaypoint(selectedZone, wx, wy, "Pinned Waypoint")
                                            }
                                        },
                                ) {
                                    val w = size.width
                                    val h = size.height
                                    drawImage(
                                        image = mapBitmap,
                                        dstOffset = IntOffset.Zero,
                                        dstSize = IntSize(w.roundToInt(), h.roundToInt()),
                                    )
                                    fun toPt(wx: Double, wy: Double): Offset =
                                        Offset((wx / MAP_SIZE * w).toFloat(), (wy / MAP_SIZE * h).toFloat())

                                    // Zone Portals (Cyan diamonds)
                                    zoneData.portals.forEach { pt ->
                                        val c = toPt(pt.x.toDouble(), pt.y.toDouble())
                                        drawCircle(RpgColors.Cyan, radius = 5f, center = c)
                                    }
                                    // Waystones (Sky blue rings)
                                    zoneData.nodes.filter { it.kind == NodeKind.WAYSTONE }.forEach { ws ->
                                        val c = toPt(ws.x, ws.y)
                                        val attuned = ws.id in player.attunedWaystones
                                        drawCircle(if (attuned) RpgColors.MpBright else t.textDim, radius = 6f, center = c, style = Stroke(2.2f))
                                    }
                                    // NPCs (Emerald dots)
                                    zoneData.npcs.forEach { npc ->
                                        val c = toPt(npc.x, npc.y)
                                        drawCircle(RpgColors.EmeraldLight, radius = 3.5f, center = c)
                                    }
                                    // Discovered Landmarks (Gold dots)
                                    zoneData.landmarks.filter { it.discovered }.forEach { lm ->
                                        val c = toPt(lm.x.toDouble(), lm.y.toDouble())
                                        drawCircle(RpgColors.Gold, radius = 4.5f, center = c)
                                    }
                                    // Treasure Clues (Orange X)
                                    player.treasureClues.filter { it.zoneId == selectedZone }.forEach { clue ->
                                        val c = toPt(clue.x.toDouble(), clue.y.toDouble())
                                        drawLine(RpgColors.Orange, Offset(c.x - 5f, c.y - 5f), Offset(c.x + 5f, c.y + 5f), 2.5f)
                                        drawLine(RpgColors.Orange, Offset(c.x + 5f, c.y - 5f), Offset(c.x - 5f, c.y + 5f), 2.5f)
                                    }
                                    // Player Corpses (Red rings)
                                    session.corpses.filter { it.zoneId == selectedZone }.forEach { corpse ->
                                        val c = toPt(corpse.x, corpse.y)
                                        drawCircle(RpgColors.HpBright, radius = 6f, center = c, style = Stroke(2.2f))
                                    }
                                    // Custom Waypoint Pin (Violet pulse ring)
                                    player.customWaypoint?.takeIf { it.zoneId == selectedZone }?.let { wp ->
                                        val c = toPt(wp.x, wp.y)
                                        drawCircle(RpgColors.Violet, radius = 8f, center = c, style = Stroke(2.5f))
                                        drawCircle(RpgColors.Violet, radius = 3f, center = c)
                                    }
                                    // Player Position (Bright Gold dot + white ring)
                                    if (selectedZone == uiState.currentZone) {
                                        val pPos = toPt(uiState.playerX, uiState.playerY)
                                        drawCircle(Color.White, radius = 6.5f, center = pPos)
                                        drawCircle(RpgColors.Gold, radius = 4.2f, center = pPos)
                                    }
                                }
                            }

                            // Waypoint Controls Bar
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                val wp = player.customWaypoint
                                Text(
                                    text = if (wp != null) "Pin: ${BIOME_META[wp.zoneId]?.name ?: wp.zoneId.wire} (${wp.x.roundToInt()}, ${wp.y.roundToInt()})" else "No waypoint pinned",
                                    color = t.textSecondary,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 10.5.sp,
                                    modifier = Modifier.weight(1f),
                                )
                                if (wp != null) {
                                    RpgPrimaryButton(
                                        text = if (uiState.autoMarchActive) "Stop March" else "Auto-March",
                                        compact = true,
                                        onClick = { viewModel.toggleAutoMarch() },
                                        modifier = Modifier.testTag("map_automarch_button"),
                                    )
                                    RpgOutlineButton(
                                        text = "Clear Pin",
                                        compact = true,
                                        onClick = { viewModel.clearCustomWaypoint() },
                                        modifier = Modifier.testTag("map_clear_pin_button"),
                                    )
                                }
                            }
                        }
                    }

                    "waystones" -> {
                        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            items(allWaystones, key = { it.id }) { ws ->
                                val attuned = ws.id in player.attunedWaystones
                                val canLeap = attuned && chargeQty > 0
                                RpgPanelCard {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(ws.name, color = if (attuned) RpgColors.MpBright else t.textMuted, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text(
                                                text = "${BIOME_META[ws.biome]?.name ?: ws.biome.wire} (${ws.x.roundToInt()}, ${ws.y.roundToInt()}) · " +
                                                    if (attuned) "Attuned" else "Visit in person to attune",
                                                color = t.textMuted,
                                                fontFamily = JetBrainsMonoFamily,
                                                fontSize = 10.sp,
                                            )
                                        }
                                        RpgPrimaryButton(
                                            text = "Leap (1 Charge)",
                                            enabled = canLeap,
                                            compact = true,
                                            onClick = { viewModel.waystoneTravel(ws) },
                                            modifier = Modifier.testTag("waystone_leap_${ws.id}"),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            item { Text("Discovered Landmarks (${zoneData.landmarks.count { it.discovered }}/${zoneData.landmarks.size})", color = t.accentText, fontFamily = CinzelFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                            items(zoneData.landmarks, key = { it.id }) { lm ->
                                RpgPanelCard {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(if (lm.discovered) lm.name else "Uncharted Site", color = if (lm.discovered) RpgColors.Gold else t.textDim, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                            Text(
                                                text = if (lm.discovered) "(${lm.x}, ${lm.y}) · ${if (lm.isSecret) "Hidden Secret" else "Charted Landmark"}" else "Explore ${zoneMeta?.name ?: selectedZone.wire} to chart this landmark.",
                                                color = t.textMuted,
                                                fontSize = 11.sp,
                                            )
                                        }
                                        if (lm.discovered) {
                                            RpgOutlineButton(
                                                text = "Pin",
                                                compact = true,
                                                onClick = { viewModel.setCustomWaypoint(selectedZone, lm.x.toDouble(), lm.y.toDouble(), lm.name) },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
