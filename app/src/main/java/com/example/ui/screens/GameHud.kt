package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.ActiveBossHudInfo
import com.example.game.ActiveModal
import com.example.game.CharacterTab
import com.example.game.GameUiSnapshot
import com.example.game.GameViewModel
import com.example.game.data.*
import com.example.game.engine.DungeonDelveHudInfo
import com.example.game.engine.biomeName
import com.example.game.engine.getDayPhaseInfo
import com.example.game.model.*
import com.example.game.world.BIOME_META
import com.example.ui.canvas.FishingItemSpriteCanvas
import com.example.ui.canvas.MinimapCanvas
import com.example.ui.canvas.WorldSceneCanvas
import com.example.ui.inspector.*
import com.example.ui.theme.*
import kotlin.math.ceil
import kotlin.math.roundToInt

@Composable
fun GameHudScreen(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
    settings: GameSettings,
) {
    val t = LocalUiTokens.current
    val density = LocalDensity.current
    val layoutController = rememberHudLayoutController()
    val inspector = LocalInspectorController.current

    var minimapLarge by remember { mutableStateOf(false) }
    var showExitConfirm by remember { mutableStateOf(false) }
    var tutorialStep by remember { mutableIntStateOf(0) }
    var topHeaderHeightPx by remember { mutableIntStateOf(0) }
    var bottomControlsHeightPx by remember { mutableIntStateOf(0) }

    val dayInfo = getDayPhaseInfo(uiState.timeOfDay)
    val weatherMeta = getBiomeWeatherMeta(uiState.currentZone, uiState.weather)
    val zoneMeta = BIOME_META[uiState.currentZone]
    val wornGearCount = remember(uiState.revision) {
        viewModel.session.player.equipment.values.count { isItemWorn(it) }
    }
    val hasWaypoint = viewModel.session.player.customWaypoint != null
    val alertCount = remember(uiState.revision, hasWaypoint, wornGearCount) {
        var c = 0
        if (uiState.isDead) c++
        if (wornGearCount > 0) c++
        if (uiState.encumbrance.tier != EncumbranceTier.NORMAL) c++
        if (hasWaypoint) c++
        c + uiState.activeBuffs.take(3).size
    }

    Box(modifier = Modifier.fillMaxSize().background(t.bgCanvas)) {
        // 1. Live 60fps 2.5D Pixel-Art World Canvas
        WorldSceneCanvas(
            session = viewModel.session,
            renderTick = viewModel.renderTick,
            settings = settings,
            onTapWorld = { wx, wy -> viewModel.handleCanvasTapWorld(wx, wy) },
            onPinchZoom = { factor -> viewModel.adjustZoom(factor) },
            modifier = Modifier.fillMaxSize().testTag("world_scene_canvas"),
        )

        // 2. HUD Overlay Layer respecting system insets
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
            // A. TOP HEADER BAR (Slim, readable, uncluttered)
            PlayTopHeader(
                zoneLabel = uiState.currentInteriorName ?: (zoneMeta?.name ?: uiState.currentZone.wire),
                gold = uiState.gold,
                dayCount = uiState.dayCount,
                season = uiState.season,
                festivalRibbons = uiState.festivalRibbons,
                difficulty = uiState.difficulty,
                clock = dayInfo.clock,
                weatherLabel = weatherMeta.label,
                weatherHint = weatherMeta.hint,
                activeAnomaly = uiState.activeAnomaly,
                zoneDisplayName = zoneMeta?.name ?: uiState.currentZone.wire,
                muted = settings.muted,
                musicEnabled = settings.musicEnabled,
                dockCollapsed = layoutController.dockCollapsed,
                showTutorial = settings.showBeginnerTutorial,
                onToggleTutorial = {
                    val nextShow = !settings.showBeginnerTutorial
                    viewModel.updateSettings { it.copy(showBeginnerTutorial = nextShow) }
                    if (nextShow) {
                        layoutController.setMinimized(HudPanelId.TUTORIAL, false)
                    }
                },
                onMinimizeAll = { layoutController.minimizeAll() },
                onExpandAll = { layoutController.expandAll() },
                onToggleDock = { layoutController.toggleDockCollapsed() },
                onResetLayout = { layoutController.resetAll() },
                onSave = { viewModel.saveGame(silent = false) },
                onToggleMute = { viewModel.updateSettings { it.copy(muted = !it.muted) } },
                onToggleMusic = { viewModel.updateSettings { it.copy(musicEnabled = !it.musicEnabled) } },
                onOpenSettings = { viewModel.openModal(ActiveModal.SETTINGS) },
                onRequestExit = { showExitConfirm = true },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .onSizeChanged { topHeaderHeightPx = it.height },
            )

            // B. SAFE FLOATING PANELS VIEWPORT
            // Dynamically bounded strictly between the Top Header and Bottom Controls Stack
            // so no information panel or status text box can ever overlap any button!
            val safeTopDp = with(density) { topHeaderHeightPx.toDp() } + 6.dp
            val safeBottomDp = with(density) { bottomControlsHeightPx.toDp() } + 6.dp
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = safeTopDp, bottom = safeBottomDp),
            ) {
                val maxW = constraints.maxWidth.toFloat()
                val maxH = constraints.maxHeight.toFloat()

                // 1. Vitals & Survival Panel (Minimizable & Draggable)
                if (settings.showHudInfoBoxes) {
                    FloatingHudPanel(
                        id = HudPanelId.VITALS,
                        title = "Vitals",
                        controller = layoutController,
                        containerWidthPx = maxW,
                        containerHeightPx = maxH,
                        minimizedContent = {
                            VitalsMinimizedSummary(uiState = uiState)
                        },
                        expandedContent = {
                            VitalsExpandedContent(
                                uiState = uiState,
                                onEat = { viewModel.eatFood() },
                                onDrink = { viewModel.drinkWater() },
                                onRest = { viewModel.restAction() },
                            )
                        },
                    )
                }

                // 2. Minimap & Camera Controls Panel (Minimizable & Draggable)
                FloatingHudPanel(
                    id = HudPanelId.MINIMAP,
                    title = "Map & Cam",
                    controller = layoutController,
                    containerWidthPx = maxW,
                    containerHeightPx = maxH,
                    minimizedContent = {
                        Icon(
                            Icons.Default.Map,
                            contentDescription = "Map",
                            tint = t.accentText,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "${uiState.playerX.roundToInt()}, ${uiState.playerY.roundToInt()} · ${uiState.activeZoneCompletionPct}%",
                            color = t.textPrimary,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                        )
                    },
                    expandedContent = {
                        MinimapExpandedContent(
                            viewModel = viewModel,
                            uiState = uiState,
                            large = minimapLarge,
                            onToggleLarge = { minimapLarge = !minimapLarge },
                        )
                    },
                )

                // 3. Tracked Skill Panel (Minimizable & Draggable)
                if (settings.showHudInfoBoxes) {
                    val skillLv = uiState.trackedSkillLevel
                    FloatingHudPanel(
                        id = HudPanelId.SKILL,
                        title = "Skill",
                        controller = layoutController,
                        containerWidthPx = maxW,
                        containerHeightPx = maxH,
                        minimizedContent = {
                            Text(
                                text = "${getSkillDisplayName(uiState.trackedSkill)} ${String.format("%.1f", skillLv)}",
                                color = t.accentText,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                maxLines = 1,
                            )
                        },
                        expandedContent = {
                            TrackedSkillPanelContent(
                                trackedSkill = uiState.trackedSkill,
                                trackedLevel = skillLv,
                                skills = viewModel.session.player.skills,
                                onSelectSkill = { viewModel.selectTrackedSkill(it) },
                            )
                        },
                    )
                }

                // 4. Active Companion(s) Panel (Minimizable & Draggable — supports 1 or 2 slots)
                if (uiState.activeCompanions.isNotEmpty()) {
                    val primaryComp = uiState.activeCompanions.first()
                    val panelTitle = if (uiState.activeCompanions.size >= 2) {
                        "Pets (${uiState.activeCompanions.size}/${uiState.maxActiveCompanions})"
                    } else {
                        primaryComp.name
                    }
                    FloatingHudPanel(
                        id = HudPanelId.COMPANION,
                        title = panelTitle,
                        controller = layoutController,
                        containerWidthPx = maxW,
                        containerHeightPx = maxH,
                        accentColor = RpgColors.EmeraldLight,
                        minimizedContent = {
                            Icon(
                                Icons.Default.Pets,
                                contentDescription = "Companions",
                                tint = RpgColors.EmeraldLight,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = if (uiState.activeCompanions.size >= 2) {
                                    "${uiState.activeCompanions.size} Active Pets"
                                } else {
                                    "${primaryComp.name} ${primaryComp.hp.roundToInt()}hp"
                                },
                                color = t.textPrimary,
                                fontFamily = JakartaFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                maxLines = 1,
                            )
                        },
                        expandedContent = {
                            ActiveCompanionPanelContent(
                                companions = uiState.activeCompanions,
                                maxSlots = uiState.maxActiveCompanions,
                                onCycleStance = { comp ->
                                    val next = when (comp.stance) {
                                        CompanionStance.ASSIST -> CompanionStance.GUARD
                                        CompanionStance.GUARD -> CompanionStance.PASSIVE
                                        CompanionStance.PASSIVE -> CompanionStance.ASSIST
                                    }
                                    viewModel.setCompanionStance(comp.id, next)
                                },
                                onHeal = { comp -> viewModel.healCompanion(comp.id) },
                                onOpenPets = {
                                    viewModel.setCharacterTab(CharacterTab.COMPANIONS)
                                    viewModel.openModal(ActiveModal.CHARACTER)
                                },
                            )
                        },
                    )
                }

                // 5. Status Message Box (Minimizable & Draggable, strictly inside safe zone)
                if (uiState.statusVisible && uiState.statusMessage.isNotBlank()) {
                    FloatingHudPanel(
                        id = HudPanelId.STATUS,
                        title = "Chronicle",
                        controller = layoutController,
                        containerWidthPx = maxW,
                        containerHeightPx = maxH,
                        accentColor = t.accent,
                        minimizedContent = {
                            Icon(
                                Icons.Default.Info,
                                contentDescription = "Status message",
                                tint = t.accentText,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Note",
                                color = t.textPrimary,
                                fontFamily = JakartaFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                            )
                        },
                        expandedContent = {
                            Text(
                                text = uiState.statusMessage,
                                color = t.textPrimary,
                                fontFamily = JakartaFamily,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .widthIn(min = 176.dp, max = 280.dp)
                                    .clickable {
                                        inspector.show(
                                            buildStatusMessageDetail(
                                                statusMessage = uiState.statusMessage,
                                                zoneName = zoneMeta?.name ?: uiState.currentZone.wire,
                                                weatherLabel = weatherMeta.label,
                                                clock = dayInfo.clock,
                                                season = uiState.season,
                                            ),
                                        )
                                    },
                            )
                        },
                    )
                }

                // 6. Active Alerts & Buffs Panel (Only appears when alerts/buffs are active; Minimizable & Draggable)
                if (alertCount > 0) {
                    FloatingHudPanel(
                        id = HudPanelId.ALERTS,
                        title = "Alerts ($alertCount)",
                        controller = layoutController,
                        containerWidthPx = maxW,
                        containerHeightPx = maxH,
                        accentColor = if (uiState.isDead || wornGearCount > 0) RpgColors.HpBright else RpgColors.Gold,
                        minimizedContent = {
                            Icon(
                                Icons.Default.NotificationsActive,
                                contentDescription = "Active Alerts",
                                tint = if (uiState.isDead || wornGearCount > 0) RpgColors.HpBright else RpgColors.Gold,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = "Alerts ($alertCount)",
                                color = t.textPrimary,
                                fontFamily = JakartaFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                            )
                        },
                        expandedContent = {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.widthIn(max = 260.dp),
                            ) {
                                if (uiState.isDead) {
                                    RpgChipBadge(
                                        text = "SPIRIT FORM · Seek Healer",
                                        color = RpgColors.Cyan,
                                        fontSize = 12.sp,
                                        modifier = Modifier.clickable {
                                            inspector.show(
                                                buildGenericInfoDetail(
                                                    title = "Spirit Form",
                                                    subtitle = "Death & Recovery State",
                                                    accentHex = "#22D3EE",
                                                    monogram = "✦",
                                                    paragraphs = listOf(
                                                        "Your mortal body has fallen and you walk Valenford as a Spirit. Combat, gathering, and forging are suspended until restored.",
                                                        if (uiState.difficulty.keepInventoryOnDeath) {
                                                            "Story Mode protection kept your inventory intact. Visit any Sanctuary Healer or Chapel to return to life."
                                                        } else {
                                                            "Speak with a Town Healer to revive, or reclaim your dropped satchel at your spirit-grave marker."
                                                        },
                                                    ),
                                                ),
                                            )
                                        },
                                    )
                                }
                                if (wornGearCount > 0) {
                                    RpgChipBadge(
                                        text = "Worn Gear ($wornGearCount) · Repair",
                                        color = RpgColors.HpBright,
                                        fontSize = 12.sp,
                                        modifier = Modifier
                                            .testTag("hud_worn_gear_badge")
                                            .clickable { viewModel.openModal(ActiveModal.FORGE) },
                                    )
                                }
                                if (uiState.encumbrance.tier != EncumbranceTier.NORMAL) {
                                    RpgChipBadge(
                                        text = "${uiState.encumbrance.label} (${uiState.carryWeightLb.roundToInt()}/${uiState.maxCarryWeightLb} lb)",
                                        color = if (uiState.encumbrance.tier == EncumbranceTier.OVERBURDENED) RpgColors.HpBright else RpgColors.StamBright,
                                        fontSize = 12.sp,
                                        modifier = Modifier.clickable {
                                            inspector.show(
                                                buildGenericInfoDetail(
                                                    title = "Encumbrance: ${uiState.encumbrance.label}",
                                                    subtitle = "Pack Weight ${uiState.carryWeightLb.roundToInt()} / ${uiState.maxCarryWeightLb} lb",
                                                    accentHex = if (uiState.encumbrance.tier == EncumbranceTier.OVERBURDENED) "#EF4444" else "#FBBF24",
                                                    monogram = "lb",
                                                    paragraphs = listOf(
                                                        "Carrying heavy ore, timber, and spare armaments slows movement and taxes stamina recovery.",
                                                        "Deposit surplus crafting materials in any Town Bank Vault or sell unneeded loot at a Merchant Market.",
                                                    ),
                                                    sections = listOf(
                                                        DetailSection(
                                                            heading = "Carry Thresholds",
                                                            rows = listOf(
                                                                DetailRow("Current Load", "${String.format("%.1f", uiState.carryWeightLb)} / ${uiState.maxCarryWeightLb} lb", DetailTone.WARNING),
                                                                DetailRow("Status", uiState.encumbrance.label, DetailTone.DANGER),
                                                            ),
                                                        ),
                                                    ),
                                                ),
                                            )
                                        },
                                    )
                                }
                                if (hasWaypoint) {
                                    RpgChipBadge(
                                        text = if (uiState.autoMarchActive) "Auto-March: ON" else "March to Pin",
                                        color = if (uiState.autoMarchActive) RpgColors.EmeraldLight else t.accentText,
                                        fontSize = 12.sp,
                                        modifier = Modifier
                                            .testTag("hud_automarch_toggle")
                                            .clickable { viewModel.toggleAutoMarch() },
                                    )
                                }
                                for (buff in uiState.activeBuffs.take(3)) {
                                    RpgChipBadge(
                                        text = "${buff.label} ${buff.remainingSec.roundToInt()}s",
                                        color = RpgColors.Violet,
                                        fontSize = 12.sp,
                                        modifier = Modifier.clickable { inspector.show(buildBuffDetail(buff)) },
                                    )
                                }
                            }
                        },
                    )
                }

                // 7. Toggleable Beginner Tutorial Panel (Minimizable & Draggable, strictly inside safe zone)
                if (settings.showBeginnerTutorial) {
                    FloatingHudPanel(
                        id = HudPanelId.TUTORIAL,
                        title = "Beginner Guide",
                        controller = layoutController,
                        containerWidthPx = maxW,
                        containerHeightPx = maxH,
                        accentColor = RpgColors.Gold,
                        minimizedContent = {
                            Icon(
                                Icons.Default.MenuBook,
                                contentDescription = "Beginner Guide",
                                tint = RpgColors.Gold,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "Guide ${tutorialStep + 1}/${BEGINNER_TUTORIAL_STEPS.size}",
                                color = t.textPrimary,
                                fontFamily = JakartaFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                            )
                        },
                        expandedContent = {
                            BeginnerTutorialPanelContent(
                                stepIndex = tutorialStep,
                                onPrevStep = { tutorialStep = (tutorialStep - 1).coerceAtLeast(0) },
                                onNextStep = { tutorialStep = (tutorialStep + 1).coerceAtMost(BEGINNER_TUTORIAL_STEPS.lastIndex) },
                                onHideTutorial = {
                                    viewModel.updateSettings { it.copy(showBeginnerTutorial = false) }
                                },
                            )
                        },
                    )
                }

                // 8. Live Multi-Step Taming Ritual Overlay (safely inside bounded middle HUD viewport)
                uiState.activeTaming?.let { taming ->
                    TamingRitualOverlay(
                        taming = taming,
                        player = viewModel.session.player,
                        onSoothe = { viewModel.sootheTaming() },
                        onOfferBait = { viewModel.offerTamingBait() },
                        onBind = { viewModel.bindTaming() },
                        onCancel = { viewModel.cancelTaming() },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 4.dp),
                    )
                }

                // 8b. Live 2.5D Homestead Land Deed Survey & Placement Overlay
                uiState.activeHomesteadPlacement?.let { placement ->
                    HomesteadPlacementOverlay(
                        placement = placement,
                        onConfirm = { viewModel.confirmHomesteadPlacementAction() },
                        onCancel = { viewModel.cancelHomesteadPlacementAction() },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 4.dp, start = 8.dp, end = 8.dp),
                    )
                }

                // 8c. Interactive Cutpurse Timing Minigame Overlay (Rich Pickpocket Targets)
                uiState.activePickpocket?.let { ppSession ->
                    CutpurseTimingOverlay(
                        session = ppSession,
                        onStrike = { viewModel.strikePickpocketAction() },
                        onCancel = { viewModel.cancelPickpocketAction() },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 4.dp, start = 8.dp, end = 8.dp),
                    )
                }

                // 8d. Valenford Watch Guard Confrontation Overlay (Wanted Bounty Arrest)
                uiState.activeWatchConfrontation?.let { conf ->
                    WatchConfrontationOverlay(
                        confrontation = conf,
                        playerGold = uiState.gold,
                        stolenItemCount = uiState.stolenItemCount,
                        forgedWritCount = uiState.forgedWritCount,
                        smokePelletCount = uiState.smokePelletCount,
                        onPayAndSurrender = { viewModel.resolveWatchPayAction() },
                        onUseForgedWrit = { viewModel.resolveWatchWritAction() },
                        onSmokeVanish = { viewModel.resolveWatchFleeAction(useSmoke = true) },
                        onFlee = { viewModel.resolveWatchFleeAction(useSmoke = false) },
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 10.dp),
                    )
                }

                // 9. Top-Center Dungeon Delve Strip, Boss / Elite Health & Phase Bar, Stealth & Bounty Strip, Exposure & Gathering Streak Strip
                val showStealthOrBounty = uiState.isSneaking || uiState.bountyGold > 0
                val showExposureOrStreak = uiState.exposureWet >= 35.0 ||
                    uiState.exposureCold >= 35.0 ||
                    uiState.exposureHeat >= 35.0 ||
                    (uiState.gatherStreak >= 2 && uiState.gatherStreakTimer > 0.0)
                val hasArtificeActive = uiState.activeAetherWardTimer > 0.0 || uiState.activeConstructTimer > 0.0
                val hasEndgameOrRoadside = uiState.activeArenaSession != null ||
                    uiState.activeRiftTrial != null ||
                    uiState.activeRoadsideEvent != null
                if (showStealthOrBounty || uiState.dungeonDelve != null || uiState.activeBoss != null || hasEndgameOrRoadside || uiState.playerStatuses.isNotEmpty() || uiState.riposteReadySec > 0.0 || hasArtificeActive || showExposureOrStreak) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .widthIn(max = 380.dp)
                            .padding(top = 2.dp, start = 8.dp, end = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (showStealthOrBounty) {
                            StealthAndBountyStatusStrip(
                                isSneaking = uiState.isSneaking,
                                stealthVisibility = uiState.stealthVisibility,
                                stealthEyeState = uiState.stealthEyeState,
                                stealthSmokeTimerSec = uiState.stealthSmokeTimerSec,
                                subterfugeLevel = viewModel.session.player.skills[SkillId.SUBTERFUGE] ?: 0.0,
                                bountyGold = uiState.bountyGold,
                                crimeHeat = uiState.crimeHeat,
                                stolenItemCount = uiState.stolenItemCount,
                            )
                        }
                        uiState.activeArenaSession?.let { arena ->
                            val aliveCount = viewModel.session.world[BiomeId.VALENFORD]?.enemies
                                ?.count { it.id in arena.waveEnemyIds && it.hp > 0.0 } ?: 0
                            ArenaTrialHudStrip(
                                arena = arena,
                                aliveFoes = aliveCount,
                                onLeave = { viewModel.forfeitArenaAction() },
                            )
                        }
                        uiState.activeRiftTrial?.let { rift ->
                            RiftTrialHudStrip(
                                rift = rift,
                                onEvacuate = { viewModel.evacuateRiftTrialAction() },
                            )
                        }
                        uiState.activeRoadsideEvent?.let { ev ->
                            val remainingRaiders = viewModel.session.world[ev.zoneId]?.enemies
                                ?.count { it.id in ev.raiderIds && it.hp > 0.0 } ?: 0
                            RoadsideEventHudStrip(
                                event = ev,
                                remainingRaiders = remainingRaiders,
                            )
                        }
                        uiState.dungeonDelve?.let { delve ->
                            DungeonDelveStrip(delve = delve)
                        }
                        uiState.activeBoss?.let { boss ->
                            BossHealthPhaseBanner(boss = boss)
                        }
                        if (uiState.playerStatuses.isNotEmpty() || uiState.riposteReadySec > 0.0 || hasArtificeActive) {
                            PlayerCombatStatusStrip(
                                statuses = uiState.playerStatuses,
                                riposteReadySec = uiState.riposteReadySec,
                                wardShield = uiState.activeAetherWardShield,
                                wardMax = uiState.activeAetherWardMax,
                                wardTimer = uiState.activeAetherWardTimer,
                                constructTimer = uiState.activeConstructTimer,
                            )
                        }
                        if (showExposureOrStreak) {
                            SurvivalExposureAndStreakStrip(
                                wet = uiState.exposureWet,
                                cold = uiState.exposureCold,
                                heat = uiState.exposureHeat,
                                streak = uiState.gatherStreak,
                                streakTimer = uiState.gatherStreakTimer,
                            )
                        }
                    }
                }
            }

            // C. BOTTOM CONTROLS STACK (Strictly ordered vertically so nothing ever collides!)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .onSizeChanged { bottomControlsHeightPx = it.height },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                // Row 1: Contextual Interact / Fish / Shrine (Cleanly ABOVE Joystick & Combat buttons)
                ContextualActionRow(viewModel = viewModel, uiState = uiState)

                // Row 2: Virtual Thumbstick (Left) + Combat Action Cluster (Right)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    VirtualThumbstick(
                        onVectorChange = { dx, dy -> viewModel.setJoystickVector(dx, dy) },
                        modifier = Modifier.padding(start = 2.dp),
                    )
                    CombatActionCluster(
                        hasArcaneFocus = uiState.hasArcaneFocus,
                        equippedFocusLabel = uiState.equippedFocusName,
                        equippedFocusPerkBadge = uiState.equippedFocusPerkBadge,
                        quickSpellSlots = uiState.quickSpellSlots,
                        knownSpells = uiState.knownSpells,
                        playerMp = uiState.mp,
                        player = viewModel.session.player,
                        isBlocking = uiState.isBlocking,
                        isHoldingAttack = uiState.isHoldingAttack,
                        canTame = uiState.proximity.canTameTarget != null,
                        isDead = uiState.isDead,
                        beltExpanded = layoutController.combatBeltExpanded,
                        equippedWeaponArchetype = uiState.equippedWeaponArchetype,
                        isRangedWeapon = uiState.isRangedWeapon,
                        combatStance = uiState.combatStance,
                        activeBladeOil = uiState.activeBladeOil,
                        bladeOilRemainingSec = uiState.bladeOilRemainingSec,
                        ownedOilCount = uiState.ownedOilCount,
                        ownedBombCount = uiState.ownedBombCount,
                        primaryBombName = uiState.primaryBombName,
                        primaryBombColorHex = uiState.primaryBombColorHex,
                        activeAmmoKind = uiState.activeAmmoKind,
                        activeAmmoCount = uiState.activeAmmoCount,
                        techniqueShortLabel = uiState.techniqueShortLabel,
                        techniqueAccentHex = uiState.techniqueAccentHex,
                        techniqueCooldown = uiState.techniqueCooldown,
                        dodgeCooldown = uiState.dodgeCooldown,
                        parryWindowSec = uiState.parryWindowSec,
                        riposteReadySec = uiState.riposteReadySec,
                        bowDrawing = uiState.bowDrawing,
                        bowDrawSec = uiState.bowDrawSec,
                        crossbowReloadSec = uiState.crossbowReloadSec,
                        isSneaking = uiState.isSneaking,
                        stealthEyeState = uiState.stealthEyeState,
                        stealthSmokeTimerSec = uiState.stealthSmokeTimerSec,
                        onToggleBelt = { layoutController.toggleCombatBelt() },
                        onToggleSneak = { viewModel.toggleSneakAction() },
                        onHoldAttack = { viewModel.setHoldingAttack(it) },
                        onUseTechnique = { viewModel.useWeaponTechnique() },
                        onCycleStance = { viewModel.cycleStance() },
                        onCycleAmmo = { viewModel.cycleAmmo() },
                        onQuickApplyOil = { viewModel.quickApplyOil() },
                        onThrowBomb = { viewModel.throwActiveBomb() },
                        onCastQuickSlot = { slotIdx -> viewModel.castQuickSpellSlot(slotIdx) },
                        onAssignQuickSlot = { slotIdx, spId -> viewModel.assignQuickSpell(slotIdx, spId) },
                        onHoldBlock = { viewModel.setBlocking(it) },
                        onDodge = { viewModel.dodgeRoll() },
                        onQuickHeal = { viewModel.quickUse("heal") },
                        onQuickMana = { viewModel.quickUse("mana") },
                        onSwapLoadout = { viewModel.swapLoadout() },
                        onTame = { viewModel.tameNearest() },
                    )
                }

                // Row 3: Collapsible Bottom Navigation Dock
                BottomNavDock(
                    collapsed = layoutController.dockCollapsed,
                    nearForge = uiState.proximity.nearForge,
                    mapHighlighted = uiState.claimableMilestonesCount > 0,
                    onToggleCollapse = { layoutController.toggleDockCollapsed() },
                    onOpenCharacter = { tab ->
                        viewModel.setCharacterTab(tab)
                        viewModel.openModal(ActiveModal.CHARACTER)
                    },
                    onOpenForge = { viewModel.openModal(ActiveModal.FORGE) },
                    onOpenMap = { viewModel.openModal(ActiveModal.WORLD_MAP) },
                )
            }
        }
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            containerColor = t.bgFrame,
            titleContentColor = t.textTitle,
            textContentColor = t.textSecondary,
            title = { Text("Return to Title?", fontFamily = CinzelFamily, fontWeight = FontWeight.Bold) },
            text = { Text("Your adventure will be saved automatically before returning to the Valenford title screen.") },
            confirmButton = {
                RpgPrimaryButton(
                    text = "Save & Exit",
                    onClick = {
                        showExitConfirm = false
                        viewModel.returnToTitle()
                    },
                    compact = true,
                    modifier = Modifier.testTag("confirm_exit_title_button"),
                )
            },
            dismissButton = {
                RpgOutlineButton(
                    text = "Keep Playing",
                    onClick = { showExitConfirm = false },
                    compact = true,
                )
            },
        )
    }
}

@Composable
private fun ContextualActionRow(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
) {
    val interactLabel = uiState.proximity.primaryInteractLabel
    val showFish = uiState.proximity.canFishHere && !uiState.isDead
    val showShrine = uiState.proximity.nearShrine != null && uiState.proximity.nearShrine.id.contains("grove", ignoreCase = true)
    val ppName = uiState.pickpocketCandidateName
    val showPickpocket = !ppName.isNullOrBlank() && !uiState.isDead && uiState.activePickpocket == null
    val showSmokePellet = uiState.smokePelletCount > 0 && !uiState.isDead && (uiState.isSneaking || uiState.bountyGold > 0 || uiState.activeBoss != null)
    if (interactLabel.isNullOrBlank() && !showFish && !showShrine && !showPickpocket && !showSmokePellet) return

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (!interactLabel.isNullOrBlank()) {
            RpgPrimaryButton(
                text = interactLabel,
                onClick = { viewModel.interactNearestAction() },
                compact = true,
                modifier = Modifier.testTag("hud_interact_button"),
                leadingIcon = { Icon(Icons.Default.TouchApp, contentDescription = null, modifier = Modifier.size(17.dp)) },
            )
        }
        if (showPickpocket && ppName != null) {
            val shortName = ppName.split(" ").firstOrNull() ?: ppName
            val ppLabel = if (uiState.pickpocketCandidateIsRich) {
                "Cutpurse $shortName (${uiState.pickpocketSuccessOdds}%)"
            } else {
                "Pickpocket $shortName (${uiState.pickpocketSuccessOdds}%)"
            }
            RpgPrimaryButton(
                text = ppLabel,
                onClick = { viewModel.attemptPickpocketAction() },
                compact = true,
                accentColor = if (uiState.pickpocketCandidateIsRich) RpgColors.Gold else Color(0xFF6366F1),
                modifier = Modifier.testTag("hud_pickpocket_button"),
                leadingIcon = { Icon(Icons.Default.PanTool, contentDescription = null, modifier = Modifier.size(16.dp)) },
            )
        }
        if (showSmokePellet) {
            RpgOutlineButton(
                text = "Smoke (${uiState.smokePelletCount})",
                onClick = { viewModel.useSmokePelletAction() },
                compact = true,
                textColor = Color(0xFFA5B4FC),
                borderColor = Color(0xFF6366F1).copy(alpha = 0.85f),
                modifier = Modifier.testTag("hud_smoke_pellet_button"),
            )
        }
        if (showFish) {
            val t = LocalUiTokens.current
            val p = viewModel.session.player
            val dayPhase = getDayPhaseInfo(uiState.timeOfDay).phase
            val activeLoadout = remember(uiState.revision, uiState.weather, dayPhase) {
                getPlayerFishingGearAndBait(p, uiState.weather, dayPhase)
            }
            val ownedLures = remember(uiState.revision) { getPlayerOwnedLures(p) }
            val ownedRods = remember(uiState.revision) { getPlayerOwnedRods(p) }
            val fishLv = (p.skills[SkillId.FISHING] ?: 0.0).toInt()
            var tackleMenuOpen by remember { mutableStateOf(false) }

            val fishLabel = when (uiState.fishingPhase) {
                "bite" -> "REEL NOW!"
                "waiting" -> "Waiting..."
                else -> "Fish"
            }
            RpgPrimaryButton(
                text = fishLabel,
                onClick = { viewModel.fishAction() },
                compact = true,
                accentColor = if (uiState.fishingPhase == "bite") RpgColors.Gold else RpgColors.MpBlue,
                modifier = Modifier.testTag("hud_fish_button"),
                leadingIcon = { Icon(Icons.Default.Phishing, contentDescription = null, modifier = Modifier.size(17.dp)) },
            )

            Box {
                val tackleLabel = activeLoadout.baitName?.let {
                    "${it.substringBefore(" ")} (${activeLoadout.baitQty})"
                } ?: "Tackle"
                RpgOutlineButton(
                    text = tackleLabel,
                    onClick = { tackleMenuOpen = true },
                    compact = true,
                    textColor = RpgColors.MpBright,
                    borderColor = RpgColors.MpBlue.copy(alpha = 0.8f),
                    modifier = Modifier.testTag("hud_tackle_switcher_button"),
                )
                DropdownMenu(
                    expanded = tackleMenuOpen,
                    onDismissRequest = { tackleMenuOpen = false },
                    containerColor = t.bgElevated,
                ) {
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(
                                    "Fishing Tackle (Lv $fishLv)",
                                    fontWeight = FontWeight.Bold,
                                    color = t.textTitle,
                                    fontSize = 12.sp,
                                )
                                Text(
                                    "Rod: ${activeLoadout.rodName ?: "None"} · Angler Gear: ${activeLoadout.wornAnglerCount} worn",
                                    color = t.textMuted,
                                    fontSize = 10.5.sp,
                                )
                            }
                        },
                        onClick = {},
                        enabled = false,
                    )
                    HorizontalDivider(color = t.borderSubtle)
                    // Rod selection section
                    if (ownedRods.isNotEmpty()) {
                        DropdownMenuItem(
                            text = { Text("ACTIVE ROD", color = t.accentText, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                            onClick = {},
                            enabled = false,
                        )
                        ownedRods.forEach { (rodItem, equipped) ->
                            val spec = getRodSpecForItem(rodItem)
                            val minLv = spec?.minFishingLevel ?: 0
                            val unlocked = fishLv >= minLv
                            val isSelected = activeLoadout.rodTemplateId == rodItem.templateId
                            DropdownMenuItem(
                                leadingIcon = {
                                    FishingItemSpriteCanvas(rodItem.visuals, rodItem.templateId, Modifier.size(22.dp))
                                },
                                text = {
                                    Column {
                                        Text(
                                            text = "${rodItem.name}${if (isSelected) " ✓" else if (equipped) " (Worn)" else ""}",
                                            color = if (isSelected) RpgColors.Gold else if (unlocked) t.textPrimary else t.textDim,
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        )
                                        Text(
                                            text = if (unlocked) (spec?.perkSummary ?: "Fishing Rod") else "Requires Fishing Lv $minLv",
                                            color = if (unlocked) t.textMuted else RpgColors.HpBright,
                                            fontSize = 10.sp,
                                        )
                                    }
                                },
                                onClick = {
                                    viewModel.selectPreferredRod(rodItem)
                                    tackleMenuOpen = false
                                },
                            )
                        }
                        HorizontalDivider(color = t.borderSubtle)
                    }
                    // Lure selection section
                    DropdownMenuItem(
                        text = { Text("ACTIVE LURE / BAIT", color = t.accentText, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                        onClick = {},
                        enabled = false,
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                "Auto-Best Eligible Lure${if (p.fishingStats.preferredLureId == null) " ✓" else ""}",
                                color = if (p.fishingStats.preferredLureId == null) RpgColors.Gold else t.textPrimary,
                                fontSize = 12.sp,
                            )
                        },
                        onClick = {
                            viewModel.selectPreferredLure(null)
                            tackleMenuOpen = false
                        },
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                "Bare Hook (Save Lures)${if (p.fishingStats.preferredLureId == "none") " ✓" else ""}",
                                color = if (p.fishingStats.preferredLureId == "none") RpgColors.Gold else t.textSecondary,
                                fontSize = 12.sp,
                            )
                        },
                        onClick = {
                            viewModel.selectPreferredLure("none")
                            tackleMenuOpen = false
                        },
                    )
                    ownedLures.forEach { (lureSpec, qty) ->
                        val unlocked = fishLv >= lureSpec.minFishingLevel
                        val isSelected = activeLoadout.baitId == lureSpec.templateId && p.fishingStats.preferredLureId != "none"
                        DropdownMenuItem(
                            leadingIcon = {
                                FishingItemSpriteCanvas(null, lureSpec.templateId, Modifier.size(22.dp))
                            },
                            text = {
                                Column {
                                    Text(
                                        text = "${lureSpec.name} x$qty${if (isSelected) " ✓" else ""}",
                                        color = if (isSelected) RpgColors.Gold else if (unlocked) t.textPrimary else t.textDim,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    )
                                    Text(
                                        text = if (unlocked) lureSpec.modifierSummary else "Requires Fishing Lv ${lureSpec.minFishingLevel}",
                                        color = if (unlocked) RpgColors.EmeraldLight else RpgColors.HpBright,
                                        fontSize = 10.sp,
                                    )
                                }
                            },
                            onClick = {
                                viewModel.selectPreferredLure(lureSpec.templateId)
                                tackleMenuOpen = false
                            },
                        )
                    }
                }
            }
        }
        if (showShrine) {
            RpgPrimaryButton(
                text = "Purify Shrine",
                onClick = { viewModel.resolveShrine(purify = true) },
                compact = true,
                accentColor = RpgColors.Emerald,
                modifier = Modifier.testTag("hud_shrine_purify_button"),
            )
            RpgOutlineButton(
                text = "Harvest Sap",
                onClick = { viewModel.resolveShrine(purify = false) },
                compact = true,
                textColor = RpgColors.Violet,
                borderColor = RpgColors.Violet,
                modifier = Modifier.testTag("hud_shrine_harvest_button"),
            )
        }
    }
}

@Composable
private fun PlayTopHeader(
    zoneLabel: String,
    gold: Int,
    dayCount: Int,
    season: Season,
    festivalRibbons: Int,
    difficulty: DifficultyMode,
    clock: String,
    weatherLabel: String,
    weatherHint: String,
    activeAnomaly: ActiveWorldAnomaly? = null,
    zoneDisplayName: String,
    muted: Boolean,
    musicEnabled: Boolean,
    dockCollapsed: Boolean,
    showTutorial: Boolean,
    onToggleTutorial: () -> Unit,
    onMinimizeAll: () -> Unit,
    onExpandAll: () -> Unit,
    onToggleDock: () -> Unit,
    onResetLayout: () -> Unit,
    onSave: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleMusic: () -> Unit,
    onOpenSettings: () -> Unit,
    onRequestExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    var hudMenuOpen by remember { mutableStateOf(false) }
    var gameMenuOpen by remember { mutableStateOf(false) }

    RpgHudSurface(
        modifier = modifier,
        backgroundColor = t.bgHud.copy(alpha = 0.90f),
        borderColor = t.borderDefault,
        borderWidth = 1.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = t.formatTitle(zoneLabel),
                    color = t.textTitle,
                    fontFamily = t.displayFontFamily(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    RpgChipBadge(
                        text = season.label,
                        color = parseComposeColor(season.accentHex, t.accentText),
                        fontSize = 9.5.sp,
                        modifier = Modifier
                            .testTag("hud_season_badge")
                            .clickable {
                                val fest = SEASONAL_FESTIVALS.getValue(season)
                                val seasonDay = getDayWithinSeason(dayCount)
                                inspector.show(
                                    buildGenericInfoDetail(
                                        title = "${season.label} · ${fest.title}",
                                        subtitle = "Day $dayCount · Season Day $seasonDay / $DAYS_PER_SEASON",
                                        accentHex = fest.accentHex,
                                        monogram = season.label.take(2).uppercase(),
                                        badges = listOf(
                                            DetailBadge(fest.title, fest.accentHex),
                                            DetailBadge("$festivalRibbons Ribbons", "#FDE047"),
                                        ),
                                        paragraphs = listOf(
                                            fest.subtitle,
                                            season.summary,
                                            "Seasons rotate every $DAYS_PER_SEASON in-game days. Visit the Festival Pavilion in Valenford Square or Steward Aurelia to claim the seasonal blessing and browse festival treats & keepsakes.",
                                        ),
                                        sections = listOf(
                                            DetailSection(
                                                heading = "Active Festival & Weather",
                                                rows = listOf(
                                                    DetailRow("Season Calendar", "Day $seasonDay of $DAYS_PER_SEASON (${DAYS_PER_SEASON - seasonDay} day(s) until next season)", DetailTone.ACCENT),
                                                    DetailRow("Festival Blessing", "${fest.buffLabel} (${fest.buffSummary})", DetailTone.GOLD),
                                                    DetailRow("Festival Ribbons", "$festivalRibbons collected", DetailTone.POSITIVE),
                                                    DetailRow("Current Weather", weatherLabel, DetailTone.ACCENT),
                                                    DetailRow("Weather Effect", weatherHint, DetailTone.POSITIVE),
                                                ),
                                            ),
                                        ),
                                    ),
                                )
                            },
                    )
                    RpgChipBadge(
                        text = difficulty.label,
                        color = parseComposeColor(difficulty.accentHex, t.accentText),
                        fontSize = 9.5.sp,
                        modifier = Modifier
                            .testTag("hud_difficulty_badge")
                            .clickable {
                                inspector.show(
                                    buildGenericInfoDetail(
                                        title = "${difficulty.label} Mode",
                                        subtitle = "Active Chronicle Difficulty Rules",
                                        accentHex = difficulty.accentHex,
                                        monogram = difficulty.label.take(1).uppercase(),
                                        paragraphs = listOf(difficulty.summary),
                                        sections = listOf(
                                            DetailSection(
                                                heading = "Campaign Modifiers",
                                                rows = listOf(
                                                    DetailRow("Enemy Damage Taken", "${difficulty.damageTakenMult}x", DetailTone.WARNING),
                                                    DetailRow("Climate Exposure Rate", "${difficulty.exposureRateMult}x", DetailTone.ACCENT),
                                                    DetailRow("Skill XP Gain", "${difficulty.xpMult}x", DetailTone.POSITIVE),
                                                    DetailRow("Gold Multiplier", "${difficulty.goldBonusMult}x", DetailTone.GOLD),
                                                    DetailRow(
                                                        "Death Rule",
                                                        if (difficulty.keepInventoryOnDeath) "Keep all gear and inventory on death" else "Corpse-run satchel recovery on death",
                                                        DetailTone.NEUTRAL,
                                                    ),
                                                ),
                                            ),
                                        ),
                                    ),
                                )
                            },
                    )
                    Text(
                        text = "Day $dayCount · $clock · $weatherLabel",
                        color = t.textSecondary,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clickable {
                            inspector.show(
                                buildGenericInfoDetail(
                                    title = "$weatherLabel · $zoneDisplayName",
                                    subtitle = "Day $dayCount · $clock · ${season.label}",
                                    accentHex = season.accentHex,
                                    monogram = "☀",
                                    paragraphs = listOf(
                                        weatherHint,
                                        "${season.label}: ${season.summary}.",
                                    ),
                                ),
                            )
                        },
                    )
                    if (activeAnomaly != null) {
                        val aDef = getWorldAnomalyDef(activeAnomaly.kind)
                        Spacer(Modifier.width(6.dp))
                        RpgChipBadge(
                            text = "✦ ${activeAnomaly.kind.label} ${activeAnomaly.remainingSec.toInt()}s",
                            color = parseComposeColor(activeAnomaly.kind.accentHex),
                            fontSize = 10.5.sp,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable {
                                    inspector.show(
                                        buildGenericInfoDetail(
                                            title = aDef?.title ?: activeAnomaly.kind.label,
                                            subtitle = "${aDef?.subtitle ?: "Active Sky Anomaly"} · ${activeAnomaly.remainingSec.toInt()}s left",
                                            accentHex = activeAnomaly.kind.accentHex,
                                            monogram = "✦",
                                            paragraphs = listOf(
                                                aDef?.loreNote ?: "",
                                                "Active Effect: ${aDef?.effectSummary ?: ""}",
                                                "Advice: ${aDef?.shelterAdvice ?: ""}",
                                            ),
                                        ),
                                    )
                                }
                                .testTag("hud_active_anomaly_chip"),
                        )
                    }
                }
            }

            RpgChipBadge("${gold}g", RpgColors.Gold, fontSize = 12.sp)

            Box {
                HeaderIconBtn(Icons.Default.Tune, "HUD Panels & Layout", "hud_layout_menu_button") {
                    hudMenuOpen = true
                }
                DropdownMenu(
                    expanded = hudMenuOpen,
                    onDismissRequest = { hudMenuOpen = false },
                    modifier = Modifier.background(t.bgFrame),
                ) {
                    DropdownMenuItem(
                        text = { Text("Minimize All Panels", color = t.textPrimary, fontSize = 14.sp) },
                        leadingIcon = { Icon(Icons.Default.VisibilityOff, contentDescription = null, tint = t.accentText) },
                        onClick = { hudMenuOpen = false; onMinimizeAll() },
                    )
                    DropdownMenuItem(
                        text = { Text("Expand All Panels", color = t.textPrimary, fontSize = 14.sp) },
                        leadingIcon = { Icon(Icons.Default.Visibility, contentDescription = null, tint = t.accentText) },
                        onClick = { hudMenuOpen = false; onExpandAll() },
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                if (dockCollapsed) "Show Bottom Menu Bar" else "Hide Bottom Menu Bar",
                                color = t.textPrimary,
                                fontSize = 14.sp,
                            )
                        },
                        leadingIcon = { Icon(Icons.Default.Dock, contentDescription = null, tint = t.accentText) },
                        onClick = { hudMenuOpen = false; onToggleDock() },
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                if (showTutorial) "Hide Beginner Tutorial" else "Show Beginner Tutorial",
                                color = t.textPrimary,
                                fontSize = 14.sp,
                            )
                        },
                        leadingIcon = { Icon(Icons.Default.MenuBook, contentDescription = null, tint = RpgColors.Gold) },
                        onClick = { hudMenuOpen = false; onToggleTutorial() },
                    )
                    DropdownMenuItem(
                        text = { Text("Reset Panel Positions", color = t.textPrimary, fontSize = 14.sp) },
                        leadingIcon = { Icon(Icons.Default.RestartAlt, contentDescription = null, tint = RpgColors.Gold) },
                        onClick = { hudMenuOpen = false; onResetLayout() },
                    )
                }
            }

            Box {
                HeaderIconBtn(Icons.Default.MoreVert, "Game Menu", "hud_game_menu_button") {
                    gameMenuOpen = true
                }
                DropdownMenu(
                    expanded = gameMenuOpen,
                    onDismissRequest = { gameMenuOpen = false },
                    modifier = Modifier.background(t.bgFrame),
                ) {
                    DropdownMenuItem(
                        text = { Text("Save Game", color = t.textPrimary, fontSize = 14.sp) },
                        leadingIcon = { Icon(Icons.Default.Save, contentDescription = null, tint = t.accentText) },
                        onClick = { gameMenuOpen = false; onSave() },
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                if (musicEnabled && !muted) "Music: On" else "Music: Off",
                                color = t.textPrimary,
                                fontSize = 14.sp,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                if (musicEnabled && !muted) Icons.Default.MusicNote else Icons.Default.MusicOff,
                                contentDescription = null,
                                tint = t.textSecondary,
                            )
                        },
                        onClick = { gameMenuOpen = false; onToggleMusic() },
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                if (muted) "Audio: Muted" else "Audio: On",
                                color = t.textPrimary,
                                fontSize = 14.sp,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                if (muted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = null,
                                tint = t.textSecondary,
                            )
                        },
                        onClick = { gameMenuOpen = false; onToggleMute() },
                    )
                    DropdownMenuItem(
                        text = { Text("Settings", color = t.textPrimary, fontSize = 14.sp) },
                        leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null, tint = t.textSecondary) },
                        onClick = { gameMenuOpen = false; onOpenSettings() },
                    )
                    DropdownMenuItem(
                        text = { Text("Return to Title", color = RpgColors.HpBright, fontSize = 14.sp) },
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = RpgColors.HpBright) },
                        onClick = { gameMenuOpen = false; onRequestExit() },
                    )
                }
            }
        }
    }
}

@Composable
private fun HeaderIconBtn(
    icon: ImageVector,
    desc: String,
    tag: String,
    onClick: () -> Unit,
) {
    val t = LocalUiTokens.current
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(t.radiusSm))
            .background(t.bgElevated.copy(alpha = 0.78f))
            .border(1.dp, t.borderSubtle, RoundedCornerShape(t.radiusSm))
            .testTag(tag)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = desc, tint = t.textPrimary, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun VitalsMinimizedSummary(uiState: GameUiSnapshot) {
    val t = LocalUiTokens.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(RpgColors.HpBright))
            Text(
                text = "${uiState.hp.roundToInt()}",
                color = t.textPrimary,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(RpgColors.MpBright))
            Text(
                text = "${uiState.mp.roundToInt()}",
                color = t.textPrimary,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
            )
        }
    }
}

@Composable
private fun VitalsExpandedContent(
    uiState: GameUiSnapshot,
    onEat: () -> Unit,
    onDrink: () -> Unit,
    onRest: () -> Unit,
) {
    val t = LocalUiTokens.current
    Column(modifier = Modifier.width(194.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        VitalMeterRow("HP", uiState.hp, uiState.maxHp, RpgColors.HpBright)
        VitalMeterRow("MP", uiState.mp, uiState.maxMp, RpgColors.MpBright)
        VitalMeterRow("ST", uiState.stamina, uiState.maxStamina, RpgColors.StamBright)
        HorizontalDivider(color = t.borderSubtle, modifier = Modifier.padding(vertical = 1.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
            NeedPill("Eat", uiState.hunger.roundToInt(), RpgColors.Orange, "hud_eat_button", onEat, Modifier.weight(1f))
            NeedPill("Sip", uiState.hydration.roundToInt(), RpgColors.Cyan, "hud_drink_button", onDrink, Modifier.weight(1f))
            NeedPill("Rest", uiState.rest.roundToInt(), RpgColors.Violet, "hud_rest_button", onRest, Modifier.weight(1f))
        }
    }
}

@Composable
private fun VitalMeterRow(label: String, value: Double, maxVal: Double, color: Color) {
    val t = LocalUiTokens.current
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = color, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text(
                text = "${value.roundToInt()}/${maxVal.roundToInt()}",
                color = t.textPrimary,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
            )
        }
        RpgProgressBar(progress = (value / maxVal.coerceAtLeast(1.0)).toFloat(), color = color, height = 6.dp)
    }
}

@Composable
private fun NeedPill(
    label: String,
    pct: Int,
    color: Color,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val t = LocalUiTokens.current
    val low = pct < 25
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 42.dp)
            .testTag(tag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(t.radiusSm),
        color = if (low) RpgColors.HpRed.copy(alpha = 0.25f) else t.bgElevated.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, if (low) RpgColors.HpBright else color.copy(alpha = 0.5f)),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 4.dp, horizontal = 3.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(label, color = color, fontFamily = JakartaFamily, fontWeight = FontWeight.Bold, fontSize = 11.5.sp, maxLines = 1)
            Text("$pct%", color = if (low) RpgColors.HpBright else t.textPrimary, fontFamily = JetBrainsMonoFamily, fontSize = 11.sp)
        }
    }
}

@Composable
private fun MinimapExpandedContent(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
    large: Boolean,
    onToggleLarge: () -> Unit,
) {
    val t = LocalUiTokens.current
    val mapSize = if (large) 156.dp else 118.dp
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .size(mapSize)
                .clip(RoundedCornerShape(t.radiusMd))
                .background(t.bgCanvas)
                .border(1.5.dp, t.borderStrong, RoundedCornerShape(t.radiusMd))
                .testTag("hud_minimap")
                .clickable { viewModel.openModal(ActiveModal.WORLD_MAP) },
        ) {
            MinimapCanvas(
                session = viewModel.session,
                renderTick = viewModel.renderTick,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(28.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(t.bgHud.copy(alpha = 0.88f))
                    .clickable(onClick = onToggleLarge),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (large) Icons.Default.CloseFullscreen else Icons.Default.OpenInFull,
                    contentDescription = "Resize Minimap",
                    tint = t.textPrimary,
                    modifier = Modifier.size(16.dp),
                )
            }
            Text(
                text = buildString {
                    append("${uiState.activeZoneCompletionPct}%")
                    if (uiState.treasureClueCount > 0) append(" · ${uiState.treasureClueCount}X")
                    if (uiState.claimableMilestonesCount > 0) append(" ★")
                },
                color = if (uiState.claimableMilestonesCount > 0) RpgColors.Gold else t.accentText,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(3.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(t.bgCanvas.copy(alpha = 0.85f))
                    .padding(horizontal = 4.dp, vertical = 2.dp),
            )
            Text(
                text = "${uiState.playerX.roundToInt()}, ${uiState.playerY.roundToInt()}",
                color = t.textPrimary,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .background(t.bgCanvas.copy(alpha = 0.8f))
                    .padding(horizontal = 5.dp, vertical = 2.dp),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            CameraMiniButton(Icons.Default.RotateLeft, "Rotate Left", "cam_rot_left") { viewModel.rotateCamera(-1) }
            CameraMiniButton(Icons.Default.RotateRight, "Rotate Right", "cam_rot_right") { viewModel.rotateCamera(1) }
            CameraMiniButton(Icons.Default.Remove, "Zoom Out", "cam_zoom_out") { viewModel.adjustZoom(0.86) }
            CameraMiniButton(Icons.Default.Add, "Zoom In", "cam_zoom_in") { viewModel.adjustZoom(1.16) }
        }
        val spyReady = uiState.spyglassCooldownSec <= 0.05 && !uiState.isDead
        val senseUnlocked = uiState.gathererSenseUnlocked
        val senseActive = uiState.gathererSenseActiveSec > 0.05
        val senseReady = senseUnlocked && uiState.gathererSenseCooldownSec <= 0.05 && !uiState.isDead
        val spyInk = readableInkColor(RpgColors.Cyan, t.isLightSurface)
        val senseTint = when {
            senseActive -> readableInkColor(RpgColors.Gold, t.isLightSurface)
            senseReady -> readableInkColor(RpgColors.EmeraldLight, t.isLightSurface)
            else -> t.textDim
        }
        Row(
            modifier = Modifier.width(mapSize),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(RoundedCornerShape(t.radiusSm))
                    .testTag("hud_survey_spyglass_button")
                    .clickable(enabled = !uiState.isDead) { viewModel.triggerSurveySpyglass() },
                shape = RoundedCornerShape(t.radiusSm),
                color = if (spyReady) RpgColors.Cyan.copy(alpha = 0.16f) else t.bgElevated.copy(alpha = 0.84f),
                border = BorderStroke(1.dp, if (spyReady) spyInk.copy(alpha = 0.85f) else t.borderSubtle),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.Explore,
                        contentDescription = "Survey Spyglass",
                        tint = if (spyReady) spyInk else t.textDim,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (spyReady) "Survey" else "${ceil(uiState.spyglassCooldownSec).toInt()}s",
                        color = if (spyReady) spyInk else t.textDim,
                        fontFamily = JakartaFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(RoundedCornerShape(t.radiusSm))
                    .testTag("hud_gatherer_sense_button")
                    .clickable(enabled = !uiState.isDead) { viewModel.triggerGathererSenseAction() },
                shape = RoundedCornerShape(t.radiusSm),
                color = when {
                    senseActive -> RpgColors.Gold.copy(alpha = 0.22f)
                    senseReady -> RpgColors.EmeraldLight.copy(alpha = 0.16f)
                    else -> t.bgElevated.copy(alpha = 0.84f)
                },
                border = BorderStroke(
                    1.dp,
                    when {
                        senseActive -> senseTint.copy(alpha = 0.92f)
                        senseReady -> senseTint.copy(alpha = 0.85f)
                        else -> t.borderSubtle
                    },
                ),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.TrackChanges,
                        contentDescription = "Gatherer Sense",
                        tint = senseTint,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = when {
                            !senseUnlocked -> "Lv15"
                            senseActive -> "${ceil(uiState.gathererSenseActiveSec).toInt()}s"
                            senseReady -> "Sense"
                            else -> "${ceil(uiState.gathererSenseCooldownSec).toInt()}s"
                        },
                        color = senseTint,
                        fontFamily = JakartaFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun CameraMiniButton(
    icon: ImageVector,
    desc: String,
    tag: String,
    onClick: () -> Unit,
) {
    val t = LocalUiTokens.current
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(t.radiusSm))
            .background(t.bgElevated.copy(alpha = 0.85f))
            .border(1.dp, t.borderDefault, RoundedCornerShape(t.radiusSm))
            .testTag(tag)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = desc, tint = t.textPrimary, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun BottomNavDock(
    collapsed: Boolean,
    nearForge: Boolean,
    mapHighlighted: Boolean,
    onToggleCollapse: () -> Unit,
    onOpenCharacter: (CharacterTab) -> Unit,
    onOpenForge: () -> Unit,
    onOpenMap: () -> Unit,
) {
    val t = LocalUiTokens.current

    if (collapsed) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RpgHudSurface(
                modifier = Modifier
                    .defaultMinSize(minHeight = 44.dp)
                    .testTag("dock_expand_button")
                    .clickable(onClick = onToggleCollapse),
                backgroundColor = t.bgHud.copy(alpha = 0.90f),
                borderColor = t.borderStrong,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Show Menu Bar", tint = t.accentText, modifier = Modifier.size(18.dp))
                    Text("Menu", color = t.textPrimary, fontFamily = JakartaFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
            if (nearForge) {
                RpgHudSurface(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("dock_forge_quick")
                        .clickable(onClick = onOpenForge),
                    backgroundColor = t.accentSubtle,
                    borderColor = t.accentBorder,
                    accented = true,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(Icons.Default.Hardware, contentDescription = "Forge", tint = t.accentText, modifier = Modifier.size(17.dp))
                        Text("Forge", color = t.accentText, fontFamily = JakartaFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
        return
    }

    RpgHudSurface(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = t.bgHud.copy(alpha = 0.92f),
        borderColor = t.borderStrong,
        borderWidth = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            // Collapse toggle pinned on the left
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(t.radiusSm))
                    .background(t.bgElevated.copy(alpha = 0.78f))
                    .border(1.dp, t.borderSubtle, RoundedCornerShape(t.radiusSm))
                    .testTag("dock_collapse_button")
                    .clickable(onClick = onToggleCollapse),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Hide Menu Bar", tint = t.textSecondary, modifier = Modifier.size(20.dp))
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                DockBtn("Stats", Icons.Default.Person, false, "dock_stats") { onOpenCharacter(CharacterTab.STATS) }
                DockBtn("Gear", Icons.Default.Checkroom, false, "dock_gear") { onOpenCharacter(CharacterTab.GEAR) }
                DockBtn("Pack", Icons.Default.Backpack, false, "dock_pack") { onOpenCharacter(CharacterTab.PACK) }
                DockBtn("Forge", Icons.Default.Hardware, nearForge, "dock_forge", onOpenForge)
                DockBtn("Pets", Icons.Default.Pets, false, "dock_pets") { onOpenCharacter(CharacterTab.COMPANIONS) }
                DockBtn("Spells", Icons.Default.AutoFixHigh, false, "dock_spells") { onOpenCharacter(CharacterTab.SPELLS) }
                DockBtn("Quests", Icons.Default.Assignment, false, "dock_quests") { onOpenCharacter(CharacterTab.QUESTS) }
                DockBtn("Map", Icons.Default.Map, mapHighlighted, "dock_map", onOpenMap)
            }
        }
    }
}

@Composable
private fun DockBtn(
    label: String,
    icon: ImageVector,
    highlighted: Boolean,
    tag: String,
    onClick: () -> Unit,
) {
    val t = LocalUiTokens.current
    Column(
        modifier = Modifier
            .defaultMinSize(minWidth = 58.dp, minHeight = 46.dp)
            .rpgThemedButton(
                tokens = t,
                fillColor = if (highlighted) t.accentSubtle else t.bgElevated.copy(alpha = 0.80f),
                borderColor = if (highlighted) t.accentBorder else t.borderSubtle,
                kind = ThemedButtonKind.TAB,
                selected = highlighted,
                cornerRadius = t.radiusSm,
            )
            .testTag(tag)
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (highlighted) t.accentText else t.textSecondary,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = label,
            color = if (highlighted) t.accentText else t.textPrimary,
            fontFamily = JakartaFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.5.sp,
            maxLines = 1,
        )
    }
}

@Composable
private fun BossHealthPhaseBanner(
    boss: ActiveBossHudInfo,
) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    val hpFrac = (boss.hp / boss.maxHp.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
    val phaseBorder = when {
        boss.bossPhase >= 3 -> RpgColors.HpBright
        boss.bossPhase == 2 -> RpgColors.Orange
        else -> RpgColors.Gold
    }
    val barColor = when {
        boss.bossPhase >= 3 -> Color(0xFFEF4444)
        boss.bossPhase == 2 -> Color(0xFFF97316)
        else -> RpgColors.HpRed
    }
    val phaseRoman = when (boss.bossPhase) {
        3 -> "PHASE III"
        2 -> "PHASE II"
        else -> "PHASE I"
    }

    RpgHudSurface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("boss_health_banner")
            .clickable {
                inspector.show(
                    buildGenericInfoDetail(
                        title = boss.name,
                        subtitle = boss.title ?: "Realm Boss Encounter",
                        accentHex = if (boss.bossPhase >= 3) "#EF4444" else if (boss.bossPhase == 2) "#F97316" else "#E5B94C",
                        monogram = "⚔",
                        badges = buildList {
                            add(DetailBadge(phaseRoman, "#E5B94C"))
                            if (boss.shieldGuardActive) add(DetailBadge("GUARD ACTIVE", "#22D3EE"))
                        },
                        paragraphs = listOf(
                            "Bosses shift combat stances and telegraph stronger abilities at 62% HP (Phase II) and 30% HP (Phase III).",
                            "Watch ground telegraphs closely to Dodge or Parry into a high-damage Riposte, or shatter Guard with Fury / Sunder techniques.",
                        ),
                        sections = listOf(
                            DetailSection(
                                heading = "Encounter Telemetry",
                                rows = buildList {
                                    add(DetailRow("Vitality", "${boss.hp.roundToInt()} / ${boss.maxHp.roundToInt()} HP", DetailTone.DANGER))
                                    add(DetailRow("Current Phase", phaseRoman, DetailTone.GOLD))
                                    if (boss.statuses.isNotEmpty()) {
                                        add(DetailRow("Active Afflictions", boss.statuses.joinToString(", ") { it.label }, DetailTone.POSITIVE))
                                    }
                                },
                            ),
                        ),
                    ),
                )
            },
        backgroundColor = t.bgHud.copy(alpha = 0.94f),
        borderColor = phaseBorder.copy(alpha = 0.85f),
        borderWidth = 1.5.dp,
        accented = true,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Whatshot,
                        contentDescription = null,
                        tint = phaseBorder,
                        modifier = Modifier.size(16.dp),
                    )
                    Column {
                        Text(
                            text = t.formatTitle(boss.name),
                            color = t.textTitle,
                            fontFamily = t.displayFontFamily(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (!boss.title.isNullOrBlank()) {
                            Text(
                                text = boss.title,
                                color = t.textMuted,
                                fontFamily = JakartaFamily,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (boss.shieldGuardActive) {
                        RpgChipBadge("GUARD", RpgColors.Cyan, fontSize = 9.5.sp)
                    }
                    RpgChipBadge(phaseRoman, phaseBorder, fontSize = 9.5.sp)
                }
            }

            // Segmented Boss HP Bar with Phase Threshold Notches (30% & 62%)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFF15171E))
                    .border(1.dp, phaseBorder.copy(alpha = 0.55f), RoundedCornerShape(4.dp)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(hpFrac)
                        .background(barColor),
                )
                // Phase threshold markers at 30% and 62%
                Row(modifier = Modifier.fillMaxSize()) {
                    Spacer(modifier = Modifier.weight(0.30f))
                    Box(modifier = Modifier.width(1.5.dp).fillMaxHeight().background(Color(0xCC0B0D12)))
                    Spacer(modifier = Modifier.weight(0.32f))
                    Box(modifier = Modifier.width(1.5.dp).fillMaxHeight().background(Color(0xCC0B0D12)))
                    Spacer(modifier = Modifier.weight(0.38f))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${boss.hp.roundToInt()} / ${boss.maxHp.roundToInt()} HP",
                    color = t.textSecondary,
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                )
                if (boss.statuses.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        boss.statuses.take(4).forEach { stKind ->
                            RpgChipBadge(
                                text = stKind.shortTag,
                                color = parseComposeColor(stKind.colorHex, RpgColors.Orange),
                                fontSize = 9.5.sp,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerCombatStatusStrip(
    statuses: List<CombatStatusEffect>,
    riposteReadySec: Double,
    wardShield: Double = 0.0,
    wardMax: Double = 0.0,
    wardTimer: Double = 0.0,
    constructTimer: Double = 0.0,
) {
    val inspector = LocalInspectorController.current
    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .testTag("player_combat_status_strip"),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (wardTimer > 0.0 && wardShield > 0.0) {
            RpgChipBadge(
                text = "Ward ${wardShield.roundToInt()}/${wardMax.roundToInt()} · ${ceil(wardTimer).toInt()}s",
                color = RpgColors.Cyan,
                fontSize = 10.5.sp,
                modifier = Modifier.clickable {
                    inspector.show(
                        buildGenericInfoDetail(
                            title = "Aether Ward Shield",
                            subtitle = "${wardShield.roundToInt()} / ${wardMax.roundToInt()} Barrier Remaining (${ceil(wardTimer).toInt()}s)",
                            accentHex = "#22D3EE",
                            monogram = "🛡",
                            paragraphs = listOf(
                                "Your Artifice Aether Ward absorbs incoming combat damage before your Health is reduced.",
                                "Deploy another Aether Ward Capacitor from your Pack or upgrade Artifice mastery in the Forge to boost barrier capacity.",
                            ),
                        ),
                    )
                },
            )
        }
        if (constructTimer > 0.0) {
            RpgChipBadge(
                text = "Sentinel ${ceil(constructTimer).toInt()}s",
                color = RpgColors.Gold,
                fontSize = 10.5.sp,
                modifier = Modifier.clickable {
                    inspector.show(
                        buildGenericInfoDetail(
                            title = "Clockwork Sentinel",
                            subtitle = "${ceil(constructTimer).toInt()}s Active Duration Remaining",
                            accentHex = "#E5B94C",
                            monogram = "⚙",
                            paragraphs = listOf(
                                "An autonomous Artifice drone orbits you in combat, firing precision arcane bolts at hostile enemies.",
                            ),
                        ),
                    )
                },
            )
        }
        if (riposteReadySec > 0.0) {
            RpgChipBadge(
                text = "★ RIPOSTE READY (${String.format("%.1fs", riposteReadySec)})",
                color = RpgColors.Gold,
                fontSize = 10.5.sp,
                modifier = Modifier.clickable {
                    inspector.show(
                        buildGenericInfoDetail(
                            title = "Riposte Counter Ready",
                            subtitle = "${String.format("%.1f", riposteReadySec)}s Window Remaining",
                            accentHex = "#E5B94C",
                            monogram = "★",
                            paragraphs = listOf(
                                "Your timed Parry deflected an incoming strike! Press Strike immediately to unleash a guaranteed critical counterattack.",
                            ),
                        ),
                    )
                },
            )
        }
        statuses.distinctBy { it.kind }.take(4).forEach { st ->
            RpgChipBadge(
                text = "${st.kind.shortTag} ${st.remainingSec.roundToInt()}s",
                color = parseComposeColor(st.kind.colorHex, RpgColors.HpBright),
                fontSize = 10.5.sp,
                modifier = Modifier.clickable {
                    val effectDesc = when (st.kind) {
                        CombatStatusKind.BLEED -> "Inflicts continuous blood loss damage over time. Bandages or healing potions stem the bleed."
                        CombatStatusKind.BURN -> "Scorches your vitality each second. Quench with hydration or wait out the flame."
                        CombatStatusKind.SUNDER -> "Reduces effective armor defense until the fracture fades."
                        CombatStatusKind.STAGGER -> "Disrupts balance and slows combat readiness briefly."
                        CombatStatusKind.POISON -> "Venom saps health steadily. Antidotes or cleansing herbs purge poison."
                    }
                    inspector.show(
                        buildGenericInfoDetail(
                            title = "${st.kind.label} (${st.kind.shortTag})",
                            subtitle = "${st.remainingSec.roundToInt()}s remaining",
                            accentHex = st.kind.colorHex,
                            monogram = st.kind.shortTag,
                            paragraphs = listOf(effectDesc),
                        ),
                    )
                },
            )
        }
    }
}

@Composable
private fun SurvivalExposureAndStreakStrip(
    wet: Double,
    cold: Double,
    heat: Double,
    streak: Int,
    streakTimer: Double,
) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .testTag("survival_exposure_streak_strip"),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (wet >= 35.0) {
            HudStatusChip(
                icon = Icons.Default.WaterDrop,
                label = "Soaked ${wet.roundToInt()}%",
                color = Color(0xFF38BDF8),
                bg = t.bgHud.copy(alpha = 0.90f),
                onClick = {
                    inspector.show(
                        buildGenericInfoDetail(
                            title = "Soaked (${wet.roundToInt()}%)",
                            subtitle = "Climate Exposure Status",
                            accentHex = "#38BDF8",
                            monogram = "💧",
                            paragraphs = listOf(
                                "Rain and storms drench unshielded armor, accelerating chill buildup and slowing stamina recovery.",
                                "Wear water-resistant cloaks or tailored linings, or dry off under shelter and campfires.",
                            ),
                        ),
                    )
                },
            )
        }
        if (cold >= 35.0) {
            HudStatusChip(
                icon = Icons.Default.AcUnit,
                label = "Chilled ${cold.roundToInt()}%",
                color = Color(0xFF93C5FD),
                bg = t.bgHud.copy(alpha = 0.90f),
                onClick = {
                    inspector.show(
                        buildGenericInfoDetail(
                            title = "Chilled (${cold.roundToInt()}%)",
                            subtitle = "Hypothermia Exposure Status",
                            accentHex = "#93C5FD",
                            monogram = "❄",
                            paragraphs = listOf(
                                "Biting winds and freezing nights tax stamina and drain warmth.",
                                "Wear fur-lined armor, cloak layers, or drink Frost-Skin / warming tonics, or stand near a campfire.",
                            ),
                        ),
                    )
                },
            )
        }
        if (heat >= 35.0) {
            HudStatusChip(
                icon = Icons.Default.Whatshot,
                label = "Overheated ${heat.roundToInt()}%",
                color = Color(0xFFFB923C),
                bg = t.bgHud.copy(alpha = 0.90f),
                onClick = {
                    inspector.show(
                        buildGenericInfoDetail(
                            title = "Overheated (${heat.roundToInt()}%)",
                            subtitle = "Heat Exposure Status",
                            accentHex = "#FB923C",
                            monogram = "🔥",
                            paragraphs = listOf(
                                "Volcanic and summer heatwaves rapidly drain hydration and stamina.",
                                "Drink clean water frequently, equip Breathable Linings, or quaff Fire-Ward Draughts.",
                            ),
                        ),
                    )
                },
            )
        }
        if (streak >= 2 && streakTimer > 0.0) {
            val streakColor = if (streak >= 4) Color(0xFFFDE047) else Color(0xFF34D399)
            HudStatusChip(
                icon = Icons.Default.AutoAwesome,
                label = "Gather x$streak · ${streakTimer.roundToInt()}s",
                color = streakColor,
                bg = t.bgHud.copy(alpha = 0.92f),
                onClick = {
                    inspector.show(
                        buildGenericInfoDetail(
                            title = "Gathering Streak x$streak",
                            subtitle = "${streakTimer.roundToInt()}s combo timer remaining",
                            accentHex = if (streak >= 4) "#FDE047" else "#34D399",
                            monogram = "x$streak",
                            paragraphs = listOf(
                                "Harvesting consecutive ore veins, timber trees, and herb nodes without pausing builds a Gathering Streak.",
                                "Higher streaks boost rare drop odds and bonus resource yields until the timer expires.",
                            ),
                        ),
                    )
                },
            )
        }
    }
}

@Composable
private fun HudStatusChip(
    icon: ImageVector,
    label: String,
    color: Color,
    bg: Color,
    onClick: (() -> Unit)? = null,
) {
    val t = LocalUiTokens.current
    val ink = readableInkColor(color, t.isLightSurface)
    RpgHudSurface(
        modifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier,
        backgroundColor = bg,
        borderColor = ink.copy(alpha = 0.65f),
        cornerRadius = t.radiusSm,
        borderWidth = 1.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.5.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(13.dp),
            )
            Text(
                text = label,
                color = color,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.5.sp,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun DungeonDelveStrip(delve: DungeonDelveHudInfo) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    RpgHudSurface(
        modifier = Modifier
            .testTag("dungeon_delve_strip")
            .clickable {
                inspector.show(
                    buildGenericInfoDetail(
                        title = delve.dungeonName,
                        subtitle = "Active Dungeon Delve",
                        accentHex = "#E5B94C",
                        monogram = "🗝",
                        paragraphs = listOf(
                            "Explore every chamber, activate ancient Seal pedestals, and search cracked walls for hidden Secret vaults.",
                        ),
                        sections = listOf(
                            DetailSection(
                                heading = "Delve Objectives",
                                rows = buildList {
                                    if (delve.sealsTotal > 0) {
                                        add(
                                            DetailRow(
                                                "Runic Seals",
                                                "${delve.sealsActivated} / ${delve.sealsTotal} activated",
                                                if (delve.sealsActivated >= delve.sealsTotal) DetailTone.POSITIVE else DetailTone.ACCENT,
                                            ),
                                        )
                                    }
                                    if (delve.secretsTotal > 0) {
                                        add(
                                            DetailRow(
                                                "Hidden Secrets",
                                                "${delve.secretsFound} / ${delve.secretsTotal} discovered",
                                                if (delve.secretsFound >= delve.secretsTotal) DetailTone.POSITIVE else DetailTone.NEUTRAL,
                                            ),
                                        )
                                    }
                                    add(
                                        DetailRow(
                                            "Sanctum / Boss Vault",
                                            when {
                                                delve.sanctumOpen -> "Sanctum Open"
                                                delve.bossVaultOpen -> "Boss Vault Unsealed"
                                                else -> "Sealed — Trigger all runic seals to unlock"
                                            },
                                            if (delve.bossVaultOpen || delve.sanctumOpen) DetailTone.GOLD else DetailTone.WARNING,
                                        ),
                                    )
                                },
                            ),
                        ),
                    ),
                )
            },
        backgroundColor = t.bgHud.copy(alpha = 0.90f),
        borderColor = readableInkColor(RpgColors.Gold, t.isLightSurface).copy(alpha = 0.65f),
        borderWidth = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 9.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = delve.dungeonName,
                color = RpgColors.Gold,
                fontFamily = CinzelFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                maxLines = 1,
            )
            if (delve.sealsTotal > 0) {
                Text(
                    text = "Seals ${delve.sealsActivated}/${delve.sealsTotal}",
                    color = if (delve.sealsActivated >= delve.sealsTotal) RpgColors.EmeraldLight else t.textSecondary,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 10.sp,
                    maxLines = 1,
                )
            }
            if (delve.secretsTotal > 0) {
                Text(
                    text = "Secrets ${delve.secretsFound}/${delve.secretsTotal}",
                    color = if (delve.secretsFound >= delve.secretsTotal) RpgColors.Cyan else t.textMuted,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 10.sp,
                    maxLines = 1,
                )
            }
            if (delve.bossVaultOpen || delve.sanctumOpen) {
                Text(
                    text = if (delve.sanctumOpen) "Sanctum Open" else "Vault Open",
                    color = RpgColors.EmeraldLight,
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun ArenaTrialHudStrip(
    arena: ArenaSessionState,
    aliveFoes: Int,
    onLeave: () -> Unit,
) {
    val t = LocalUiTokens.current
    val tierCol = parseComposeColor(arena.tier.colorHex, RpgColors.Gold)
    RpgHudSurface(
        modifier = Modifier.testTag("hud_arena_strip"),
        backgroundColor = t.bgHud.copy(alpha = 0.92f),
        borderColor = tierCol.copy(alpha = 0.72f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f, fill = false)) {
                Text(
                    text = "${arena.tier.label} · Wave ${arena.currentWave}/${arena.totalWaves}",
                    color = tierCol,
                    fontFamily = CinzelFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    maxLines = 1,
                )
                Text(
                    text = if (arena.intermissionSec > 0.0) {
                        "Next wave in ${ceil(arena.intermissionSec).toInt()}s..."
                    } else {
                        "$aliveFoes challenger(s) remaining in the ring"
                    },
                    color = t.textSecondary,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 10.sp,
                    maxLines = 1,
                )
            }
            RpgOutlineButton(
                text = "Leave",
                compact = true,
                onClick = onLeave,
                modifier = Modifier.testTag("hud_arena_leave_button"),
            )
        }
    }
}

@Composable
private fun RiftTrialHudStrip(
    rift: RiftTrialSessionState,
    onEvacuate: () -> Unit,
) {
    val t = LocalUiTokens.current
    val sc = getRiftTierScalars(rift.mythicTier)
    val tierCol = if (rift.bossDefeated) RpgColors.EmeraldLight else parseComposeColor(sc.colorHex, RpgColors.Violet)
    RpgHudSurface(
        modifier = Modifier.testTag("hud_rift_strip"),
        backgroundColor = t.bgHud.copy(alpha = 0.92f),
        borderColor = tierCol.copy(alpha = 0.78f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f, fill = false)) {
                Text(
                    text = if (rift.bossDefeated) "${sc.label} Rift Cleared!" else "${sc.label} Rift · ${rift.bossName}",
                    color = tierCol,
                    fontFamily = CinzelFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = when {
                        rift.bossDefeated -> "Collect drops & tap Return to Valenford"
                        rift.affixes.isEmpty() -> "Standard Mythic Echo"
                        else -> rift.affixes.joinToString(" · ") { it.label }
                    },
                    color = t.textSecondary,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 9.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (rift.bossDefeated) {
                RpgPrimaryButton(
                    text = "Return",
                    compact = true,
                    accentColor = RpgColors.Emerald,
                    onClick = onEvacuate,
                    modifier = Modifier.testTag("hud_rift_evacuate_button"),
                )
            } else {
                RpgOutlineButton(
                    text = "Evacuate",
                    compact = true,
                    onClick = onEvacuate,
                    modifier = Modifier.testTag("hud_rift_evacuate_button"),
                )
            }
        }
    }
}

@Composable
private fun RoadsideEventHudStrip(
    event: RoadsideEventState,
    remainingRaiders: Int,
) {
    val t = LocalUiTokens.current
    val accentCol = if (event.kind == RoadsideEventKind.CARAVAN_ESCORT) RpgColors.Gold else RpgColors.Orange
    RpgHudSurface(
        modifier = Modifier.testTag("hud_roadside_strip"),
        backgroundColor = t.bgHud.copy(alpha = 0.90f),
        borderColor = accentCol.copy(alpha = 0.65f),
        borderWidth = 1.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = event.title,
                color = accentCol,
                fontFamily = CinzelFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.5.sp,
                maxLines = 1,
            )
            Text(
                text = if (remainingRaiders > 0) "$remainingRaiders raiders · (${event.x.roundToInt()}, ${event.y.roundToInt()})"
                else "Inspect wagon (${event.x.roundToInt()}, ${event.y.roundToInt()})",
                color = t.textSecondary,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 10.sp,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun HomesteadPlacementOverlay(
    placement: HomesteadPlacementState,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onCancel() }
    val t = LocalUiTokens.current
    val statusColor = if (placement.valid) RpgColors.EmeraldLight else RpgColors.HpBright
    val borderColor = if (placement.valid) RpgColors.Gold else RpgColors.HpBright.copy(alpha = 0.85f)
    val titleText = if (placement.isRelocation) "Relocate Homestead Plot" else "Survey Homestead Plot"
    val confirmLabel = if (placement.isRelocation) "Relocate Here" else "Claim Plot"
    val costLabel = if (placement.usesGoldRelocationFee) {
        "Charter Fee: ${HOMESTEAD_RELOCATION_GOLD_FEE}g"
    } else {
        "Consumes 1 Homestead Deed"
    }

    RpgModalFrame(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 420.dp)
            .testTag("homestead_placement_overlay"),
        backgroundColor = t.modalBg.copy(alpha = 0.94f),
        borderColor = borderColor,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = titleText,
                    tint = RpgColors.Gold,
                    modifier = Modifier.size(18.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = t.formatTitle(titleText),
                        color = t.textTitle,
                        fontFamily = t.displayFontFamily(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${biomeName(placement.zoneId)} (${placement.centerX}, ${placement.centerY}) · $costLabel",
                        color = t.textSecondary,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                RpgChipBadge(
                    text = "${placement.clearTileCount}/${placement.requiredTileCount}",
                    color = if (placement.clearTileCount >= placement.requiredTileCount) RpgColors.EmeraldLight else RpgColors.Orange,
                )
            }

            Text(
                text = placement.statusReason,
                color = statusColor,
                fontFamily = JakartaFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.5.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RpgOutlineButton(
                    text = "Cancel",
                    compact = true,
                    onClick = onCancel,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("homestead_place_cancel_button"),
                )
                RpgPrimaryButton(
                    text = confirmLabel,
                    compact = true,
                    enabled = placement.valid,
                    accentColor = RpgColors.Emerald,
                    onClick = onConfirm,
                    modifier = Modifier
                        .weight(1.4f)
                        .heightIn(min = 48.dp)
                        .testTag("homestead_place_confirm_button"),
                )
            }
        }
    }
}


