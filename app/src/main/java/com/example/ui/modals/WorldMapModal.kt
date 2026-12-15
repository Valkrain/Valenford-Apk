package com.example.ui.modals

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
import com.example.game.data.getHarvestNodeSpec
import com.example.game.data.isFloraNodeKind
import com.example.game.data.isOreNodeKind
import com.example.game.data.isResourceNodeKind
import com.example.game.model.BiomeId
import com.example.game.model.BuildingPortal
import com.example.game.model.MapPinFilter
import com.example.game.model.NodeKind
import com.example.game.world.BIOME_META
import com.example.game.world.BIOME_ORDER
import com.example.game.world.MAP_SIZE
import com.example.ui.inspector.*
import com.example.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun WorldMapModal(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
    onClose: () -> Unit,
) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    val session = viewModel.session
    session.ensureWorldLoaded()
    val player = session.player
    val currentBuilding = session.getCurrentBuilding()

    var selectedZone by remember { mutableStateOf(uiState.currentZone) }
    var subTab by remember { mutableStateOf("atlas") } // atlas | waystones | landmarks | hunts | milestones
    var showInteriorFloor by remember(currentBuilding?.interiorId) { mutableStateOf(currentBuilding != null) }
    var enabledPins by remember {
        mutableStateOf(
            setOf(
                MapPinFilter.WAYSTONES,
                MapPinFilter.LANDMARKS,
                MapPinFilter.NPCS,
                MapPinFilter.TREASURES,
            ),
        )
    }

    val zoneData = session.world.getValue(selectedZone)
    val zoneMeta = BIOME_META[selectedZone]
    val selectedSummary = uiState.realmSummaries.firstOrNull { it.zoneId == selectedZone }
    val exploredGrid = session.exploredByZone[selectedZone]
    val isVisibleBuilding: (BuildingPortal) -> Boolean = { b ->
        val isDisc = b.discovered || b.id in player.discoveredStructures
        when {
            b.isSecret -> isDisc
            b.isMinorSite -> isDisc || (b.rumorLeadId != null && b.rumorLeadId in player.knownRumors)
            else -> isDisc || b.zoneId == BiomeId.VALENFORD || exploredGrid?.getOrNull(b.overworldY.coerceIn(0, MAP_SIZE - 1))?.getOrNull(b.overworldX.coerceIn(0, MAP_SIZE - 1)) == true
        }
    }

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
        RpgModalFrame(
            modifier = Modifier.fillMaxSize().widthIn(max = 760.dp),
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = t.formatTitle("World Atlas & Cartography"),
                            color = t.textTitle,
                            fontFamily = t.displayFontFamily(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                        )
                        Text(
                            text = "${zoneMeta?.name ?: selectedZone.wire} (${selectedSummary?.completionPct ?: 0}%) · Waystone Charges: $chargeQty · Hunts: ${player.treasureClues.size}",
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
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    RpgTabPill("Atlas", subTab == "atlas", { subTab = "atlas" }, modifier = Modifier.testTag("map_tab_atlas"))
                    RpgTabPill(
                        "Hunts",
                        subTab == "hunts",
                        { subTab = "hunts" },
                        modifier = Modifier.testTag("map_tab_hunts"),
                        badge = if (player.treasureClues.isNotEmpty()) "${player.treasureClues.size}" else null,
                    )
                    RpgTabPill(
                        "Milestones",
                        subTab == "milestones",
                        { subTab = "milestones" },
                        modifier = Modifier.testTag("map_tab_milestones"),
                        badge = if (uiState.claimableMilestonesCount > 0) "${uiState.claimableMilestonesCount}!" else null,
                    )
                    RpgTabPill(
                        "Waystones",
                        subTab == "waystones",
                        { subTab = "waystones" },
                        modifier = Modifier.testTag("map_tab_waystones"),
                        badge = "${player.attunedWaystones.size}/${allWaystones.size}",
                    )
                    RpgTabPill("Landmarks", subTab == "landmarks", { subTab = "landmarks" }, modifier = Modifier.testTag("map_tab_landmarks"))
                }

                // 6-Biome selector with completion % badge
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    BIOME_ORDER.forEach { bId ->
                        val meta = BIOME_META[bId]
                        val sum = uiState.realmSummaries.firstOrNull { it.zoneId == bId }
                        val badgeStr = buildString {
                            if (bId == uiState.currentZone) append("HERE · ")
                            if (bId == uiState.homesteadZone) append("HOME · ")
                            append("${sum?.completionPct ?: 0}%")
                        }
                        RpgTabPill(
                            label = meta?.shortName ?: bId.wire,
                            selected = selectedZone == bId,
                            onClick = {
                                selectedZone = bId
                                if (bId != uiState.currentZone) showInteriorFloor = false
                            },
                            badge = badgeStr,
                            modifier = Modifier.testTag("atlas_biome_tab_${bId.wire}"),
                        )
                    }
                }

                when (subTab) {
                    "atlas" -> {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            // Floor-map vs Overworld switcher when inside a building/dungeon
                            if (currentBuilding != null && selectedZone == uiState.currentZone) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    RpgTabPill(
                                        label = "Live Floor: ${currentBuilding.name}",
                                        selected = showInteriorFloor,
                                        onClick = { showInteriorFloor = true },
                                        modifier = Modifier.testTag("atlas_toggle_floor_map"),
                                    )
                                    RpgTabPill(
                                        label = "Overworld Atlas",
                                        selected = !showInteriorFloor,
                                        onClick = { showInteriorFloor = false },
                                        modifier = Modifier.testTag("atlas_toggle_overworld_map"),
                                    )
                                }
                            }

                            if (currentBuilding != null && selectedZone == uiState.currentZone && showInteriorFloor) {
                                LiveDungeonFloorMapPanel(
                                    viewModel = viewModel,
                                    uiState = uiState,
                                    building = currentBuilding,
                                    modifier = Modifier.weight(1f).fillMaxWidth(),
                                )
                            } else {
                                val climate = remember(selectedZone) { getBiomeClimateProfile(selectedZone) }
                                val weatherBreakdown = remember(selectedZone) { getBiomeWeatherBreakdown(selectedZone) }

                                // Compact Realm Progress + Climate strip
                                RpgPanelCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("world_atlas_climate_card")
                                        .clickable {
                                            inspector.show(
                                                buildGenericInfoDetail(
                                                    title = "${zoneMeta?.name ?: selectedZone.wire} · Climate & Survey",
                                                    subtitle = "${climate.climateLabel} · ${selectedSummary?.completionPct ?: 0}% Charted",
                                                    accentHex = zoneMeta?.colorHex ?: selectedSummary?.accentHex,
                                                    monogram = "🗺",
                                                    paragraphs = listOfNotNull(
                                                        climate.climateSummary,
                                                        zoneMeta?.let { "Realm Danger Tier: ${it.danger}." },
                                                        "Current Season: ${uiState.season.label} (${uiState.season.summary}).",
                                                    ),
                                                    sections = listOf(
                                                        DetailSection(
                                                            heading = "Regional Weather Odds",
                                                            rows = weatherBreakdown.map { (wKind, pct) ->
                                                                val wMeta = getBiomeWeatherMeta(selectedZone, wKind)
                                                                DetailRow("${wMeta.label} ($pct%)", wMeta.hint, DetailTone.ACCENT)
                                                            },
                                                        ),
                                                    ),
                                                ),
                                            )
                                        },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(
                                                text = "${climate.climateLabel} · ${selectedSummary?.completionPct ?: 0}% Charted",
                                                color = t.accentText,
                                                fontFamily = CinzelFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                                                val claimableTier = selectedSummary?.nextClaimableTier
                                                if (claimableTier != null) {
                                                    RpgPrimaryButton(
                                                        text = "Claim $claimableTier%!",
                                                        compact = true,
                                                        onClick = { viewModel.claimRealmMilestoneReward(selectedZone, claimableTier) },
                                                        modifier = Modifier.testTag("atlas_quick_claim_milestone"),
                                                    )
                                                }
                                                if (selectedZone == uiState.currentZone) {
                                                    val liveMeta = getBiomeWeatherMeta(uiState.currentZone, uiState.weather)
                                                    RpgChipBadge(liveMeta.label, parseComposeColor(liveMeta.colorHex))
                                                }
                                            }
                                        }
                                        if (selectedSummary != null) {
                                            RpgProgressBar(
                                                progress = selectedSummary.completionPct / 100f,
                                                color = parseComposeColor(selectedSummary.accentHex),
                                                height = 5.dp,
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            weatherBreakdown.take(4).forEach { (wKind, pct) ->
                                                val wMeta = getBiomeWeatherMeta(selectedZone, wKind)
                                                RpgChipBadge("${wMeta.label} $pct%", parseComposeColor(wMeta.colorHex))
                                            }
                                        }
                                    }
                                }

                                // Filterable Map Pin Chips
                                Row(
                                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    MapPinFilter.entries.forEach { pin ->
                                        val active = pin in enabledPins
                                        RpgTabPill(
                                            label = pin.label,
                                            selected = active,
                                            onClick = {
                                                enabledPins = if (active) enabledPins - pin else enabledPins + pin
                                            },
                                            modifier = Modifier.testTag("atlas_pin_filter_${pin.wire}"),
                                        )
                                    }
                                }

                                // Interactive Overworld Canvas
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

                                        // Resources (Ore veins, Heartwood, Pristine glowing nodes on explored tiles)
                                        if (MapPinFilter.RESOURCES in enabledPins) {
                                            zoneData.nodes.forEach { n ->
                                                if (n.interiorId != null || !isResourceNodeKind(n.kind)) return@forEach
                                                val gx = n.x.roundToInt().coerceIn(0, MAP_SIZE - 1)
                                                val gy = n.y.roundToInt().coerceIn(0, MAP_SIZE - 1)
                                                val isExp = exploredGrid?.getOrNull(gy)?.getOrNull(gx) == true
                                                if (!isExp) return@forEach
                                                val c = toPt(n.x, n.y)
                                                val spec = getHarvestNodeSpec(n.kind)
                                                val col = when {
                                                    n.isPristine -> RpgColors.Cyan
                                                    spec != null && spec.minSkill >= 50 -> RpgColors.Violet
                                                    isFloraNodeKind(n.kind) -> RpgColors.EmeraldLight
                                                    isOreNodeKind(n.kind) -> RpgColors.Orange
                                                    else -> Color(0xFF94A3B8)
                                                }
                                                drawCircle(col, radius = if (n.isPristine) 4f else 2.4f, center = c)
                                            }
                                        }

                                        if (MapPinFilter.WAYSTONES in enabledPins) {
                                            zoneData.portals.forEach { pt ->
                                                val c = toPt(pt.x.toDouble(), pt.y.toDouble())
                                                drawCircle(RpgColors.Cyan, radius = 5f, center = c)
                                            }
                                            zoneData.nodes.filter { it.kind == NodeKind.WAYSTONE }.forEach { ws ->
                                                val c = toPt(ws.x, ws.y)
                                                val attuned = ws.id in player.attunedWaystones
                                                drawCircle(if (attuned) RpgColors.MpBright else t.textDim, radius = 6f, center = c, style = Stroke(2.2f))
                                            }
                                        }

                                        if (MapPinFilter.NPCS in enabledPins) {
                                            zoneData.npcs.filter { it.interiorId == null && !it.dead }.forEach { npc ->
                                                val c = toPt(npc.x, npc.y)
                                                drawCircle(RpgColors.EmeraldLight, radius = 3.5f, center = c)
                                            }
                                            zoneData.buildings.filter(isVisibleBuilding).forEach { b ->
                                                val hasInside = zoneData.npcs.any { it.interiorId == b.interiorId && !it.dead }
                                                if (hasInside) {
                                                    val c = toPt(b.overworldX.toDouble(), b.overworldY.toDouble())
                                                    drawCircle(RpgColors.EmeraldLight, radius = 3.0f, center = Offset(c.x + 4.5f, c.y - 4.5f))
                                                }
                                            }
                                            zoneData.nodes.filter { it.interiorId == null && it.kind == NodeKind.SHRINE }.forEach { sh ->
                                                val c = toPt(sh.x, sh.y)
                                                drawCircle(RpgColors.MpBright, radius = 4f, center = c)
                                            }
                                        }

                                        if (MapPinFilter.LANDMARKS in enabledPins) {
                                            zoneData.buildings.filter(isVisibleBuilding).forEach { b ->
                                                val isDisc = b.discovered || b.id in player.discoveredStructures
                                                val isRumorLead = b.isMinorSite && !isDisc
                                                val c = toPt(b.overworldX.toDouble(), b.overworldY.toDouble())
                                                if (b.id == "bldg_homestead") {
                                                    drawCircle(RpgColors.EmeraldLight, radius = 8f, center = c, style = Stroke(2.2f))
                                                    drawRect(RpgColors.Gold, topLeft = Offset(c.x - 4.5f, c.y - 4.5f), size = Size(9f, 9f))
                                                } else if (isRumorLead) {
                                                    drawCircle(RpgColors.Orange, radius = 5.5f, center = c, style = Stroke(2f))
                                                    drawRect(RpgColors.Gold, topLeft = Offset(c.x - 2.5f, c.y - 2.5f), size = Size(5f, 5f))
                                                } else {
                                                    val bCol = when {
                                                        b.isDungeon -> RpgColors.Violet
                                                        b.isSecret -> RpgColors.Cyan
                                                        b.isMinorSite -> RpgColors.Cyan
                                                        else -> RpgColors.Gold
                                                    }
                                                    drawRect(bCol, topLeft = Offset(c.x - 4f, c.y - 4f), size = Size(8f, 8f))
                                                }
                                            }
                                            zoneData.landmarks.filter { it.discovered }.forEach { lm ->
                                                val c = toPt(lm.x.toDouble(), lm.y.toDouble())
                                                drawCircle(RpgColors.Gold, radius = 4.5f, center = c)
                                            }
                                        }

                                        if (MapPinFilter.TREASURES in enabledPins) {
                                            player.treasureClues.filter { it.zoneId == selectedZone && it.coordsRevealed }.forEach { clue ->
                                                val c = toPt(clue.x.toDouble(), clue.y.toDouble())
                                                val xCol = if (clue.interiorId != null) RpgColors.Violet else RpgColors.Orange
                                                drawLine(xCol, Offset(c.x - 5.5f, c.y - 5.5f), Offset(c.x + 5.5f, c.y + 5.5f), 2.5f)
                                                drawLine(xCol, Offset(c.x + 5.5f, c.y - 5.5f), Offset(c.x - 5.5f, c.y + 5.5f), 2.5f)
                                            }
                                            session.corpses.filter { it.zoneId == selectedZone }.forEach { corpse ->
                                                val c = toPt(corpse.x, corpse.y)
                                                drawCircle(RpgColors.HpBright, radius = 6f, center = c, style = Stroke(2.2f))
                                            }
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
                            }

                            // Waypoint Controls Bar
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                val wp = player.customWaypoint
                                Text(
                                    text = if (wp != null) "Pin: ${wp.label ?: (BIOME_META[wp.zoneId]?.name ?: wp.zoneId.wire)} (${wp.x.roundToInt()}, ${wp.y.roundToInt()})" else "Tap map to pin waypoint",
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
                                        modifier = Modifier.heightIn(min = 48.dp).testTag("map_automarch_button"),
                                    )
                                    RpgOutlineButton(
                                        text = "Clear Pin",
                                        compact = true,
                                        onClick = { viewModel.clearCustomWaypoint() },
                                        modifier = Modifier.heightIn(min = 48.dp).testTag("map_clear_pin_button"),
                                    )
                                }
                            }
                        }
                    }

                    "hunts" -> {
                        TreasureHuntsTabPanel(
                            viewModel = viewModel,
                            uiState = uiState,
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                        )
                    }

                    "milestones" -> {
                        RealmMilestonesTabPanel(
                            viewModel = viewModel,
                            uiState = uiState,
                            selectedZone = selectedZone,
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                        )
                    }

                    "waystones" -> {
                        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            items(allWaystones, key = { it.id }) { ws ->
                                val attuned = ws.id in player.attunedWaystones
                                val canLeap = attuned && chargeQty > 0
                                RpgPanelCard(
                                    modifier = Modifier.clickable {
                                        val bName = BIOME_META[ws.biome]?.name ?: ws.biome.wire
                                        inspector.show(
                                            buildGenericInfoDetail(
                                                title = ws.name,
                                                subtitle = "Arcane Waystone · $bName",
                                                accentHex = if (attuned) "#38BDF8" else "#94A3B8",
                                                monogram = "◇",
                                                badges = listOf(
                                                    DetailBadge(if (attuned) "Attuned" else "Unattuned", if (attuned) "#34D399" else "#94A3B8"),
                                                    DetailBadge("Coords (${ws.x.roundToInt()}, ${ws.y.roundToInt()})", "#E5B94C"),
                                                ),
                                                paragraphs = listOf(
                                                    if (attuned) "You have attuned this Waystone and may leap directly to it from anywhere in the world by spending 1 Waystone Charge."
                                                    else "Approach and attune this Waystone in person to unlock instant travel across realms.",
                                                ),
                                                actions = listOf(
                                                    DetailAction("Leap Here (1 Charge)", isPrimary = true, enabled = canLeap) {
                                                        viewModel.waystoneTravel(ws)
                                                    },
                                                ),
                                            ),
                                        )
                                    },
                                ) {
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
                                            modifier = Modifier.heightIn(min = 48.dp).testTag("waystone_leap_${ws.id}"),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        val knownBuildings = zoneData.buildings.filter(isVisibleBuilding)
                        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            if (knownBuildings.isNotEmpty()) {
                                item {
                                    Text(
                                        "Buildings & Outposts (${knownBuildings.size}/${zoneData.buildings.size})",
                                        color = t.accentText,
                                        fontFamily = CinzelFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                    )
                                }
                                items(knownBuildings, key = { "bldg_${it.id}" }) { b ->
                                    val isDisc = b.discovered || b.id in player.discoveredStructures
                                    val isRumorLead = b.isMinorSite && !isDisc
                                    val insideNpcs = zoneData.npcs.filter { it.interiorId == b.interiorId && !it.dead }
                                    RpgPanelCard(
                                        modifier = Modifier.clickable {
                                            inspector.show(
                                                buildGenericInfoDetail(
                                                    title = b.name,
                                                    subtitle = "${zoneMeta?.name ?: selectedZone.wire} · (${b.doorX}, ${b.doorY})",
                                                    accentHex = when {
                                                        b.isDungeon -> "#C084FC"
                                                        isRumorLead -> "#FB923C"
                                                        b.isMinorSite -> "#67E8F9"
                                                        else -> "#E5B94C"
                                                    },
                                                    monogram = if (b.isDungeon) "☠" else "🏛",
                                                    paragraphs = listOf(
                                                        b.subtitle?.takeIf { it.isNotBlank() }
                                                            ?: if (b.isDungeon) "Hazardous dungeon interior holding rare chests, traps, and guardians."
                                                            else if (b.isMinorSite) "Outpost or forgotten ruin on the frontier."
                                                            else "Settlement building or guildhall.",
                                                    ),
                                                    sections = if (insideNpcs.isNotEmpty()) {
                                                        listOf(
                                                            DetailSection(
                                                                heading = "Residents & Guests Inside",
                                                                rows = insideNpcs.map { n ->
                                                                    DetailRow(n.name, n.title?.takeIf { it.isNotBlank() } ?: n.role.wire, DetailTone.POSITIVE)
                                                                },
                                                            ),
                                                        )
                                                    } else {
                                                        emptyList()
                                                    },
                                                    actions = listOf(
                                                        DetailAction("Pin on Atlas", isPrimary = true) {
                                                            viewModel.setCustomWaypoint(selectedZone, b.doorX.toDouble(), b.doorY.toDouble(), b.name)
                                                        },
                                                    ),
                                                ),
                                            )
                                        },
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Text(
                                                        b.name,
                                                        color = when {
                                                            b.isDungeon -> RpgColors.Violet
                                                            isRumorLead -> RpgColors.Orange
                                                            b.isMinorSite -> RpgColors.Cyan
                                                            else -> RpgColors.Gold
                                                        },
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.5.sp,
                                                    )
                                                    if (isRumorLead) {
                                                        RpgChipBadge("Rumor Lead", color = RpgColors.Orange)
                                                    } else if (b.isMinorSite) {
                                                        RpgChipBadge("Minor Site", color = RpgColors.Cyan)
                                                    }
                                                    if (insideNpcs.isNotEmpty()) {
                                                        RpgChipBadge("${insideNpcs.size} Inside", color = RpgColors.EmeraldLight)
                                                    }
                                                }
                                                Text(
                                                    text = "(${b.doorX}, ${b.doorY}) · ${b.subtitle?.takeIf { it.isNotBlank() } ?: if (b.isDungeon) "Dungeon" else if (b.isMinorSite) "Outpost / Ruin" else "Town Building"}",
                                                    color = t.textMuted,
                                                    fontSize = 11.sp,
                                                )
                                            }
                                            RpgOutlineButton(
                                                text = "Pin",
                                                compact = true,
                                                onClick = { viewModel.setCustomWaypoint(selectedZone, b.doorX.toDouble(), b.doorY.toDouble(), b.name) },
                                                modifier = Modifier.heightIn(min = 48.dp).testTag("pin_building_${b.id}"),
                                            )
                                        }
                                    }
                                }
                            }
                            item { Text("Discovered Landmarks (${zoneData.landmarks.count { it.discovered }}/${zoneData.landmarks.size})", color = t.accentText, fontFamily = CinzelFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                            items(zoneData.landmarks, key = { it.id }) { lm ->
                                RpgPanelCard(
                                    modifier = Modifier.clickable {
                                        inspector.show(
                                            buildGenericInfoDetail(
                                                title = if (lm.discovered) lm.name else "Uncharted Site",
                                                subtitle = zoneMeta?.name ?: selectedZone.wire,
                                                accentHex = if (lm.discovered) "#E5B94C" else "#94A3B8",
                                                monogram = if (lm.discovered) "✦" else "?",
                                                paragraphs = listOf(
                                                    if (lm.discovered) "Charted at (${lm.x}, ${lm.y}) · ${if (lm.isSecret) "Hidden Secret" else "Major Landmark"}."
                                                    else "Explore ${zoneMeta?.name ?: selectedZone.wire} or sweep your Survey Spyglass to reveal this landmark.",
                                                ),
                                                actions = if (lm.discovered) {
                                                    listOf(
                                                        DetailAction("Pin on Atlas", isPrimary = true) {
                                                            viewModel.setCustomWaypoint(selectedZone, lm.x.toDouble(), lm.y.toDouble(), lm.name)
                                                        },
                                                    )
                                                } else emptyList(),
                                            ),
                                        )
                                    },
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(if (lm.discovered) lm.name else "Uncharted Site", color = if (lm.discovered) RpgColors.Gold else t.textDim, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                            Text(
                                                text = if (lm.discovered) "(${lm.x}, ${lm.y}) · ${if (lm.isSecret) "Hidden Secret" else "Charted Landmark"}" else "Explore ${zoneMeta?.name ?: selectedZone.wire} or sweep Survey Spyglass to chart.",
                                                color = t.textMuted,
                                                fontSize = 11.sp,
                                            )
                                        }
                                        if (lm.discovered) {
                                            RpgOutlineButton(
                                                text = "Pin",
                                                compact = true,
                                                onClick = { viewModel.setCustomWaypoint(selectedZone, lm.x.toDouble(), lm.y.toDouble(), lm.name) },
                                                modifier = Modifier.heightIn(min = 48.dp),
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
