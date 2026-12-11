package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.ActiveModal
import com.example.game.CharacterTab
import com.example.game.GameUiSnapshot
import com.example.game.GameViewModel
import com.example.game.data.*
import com.example.game.engine.getDayPhaseInfo
import com.example.game.model.*
import com.example.game.world.BIOME_META
import com.example.ui.canvas.MinimapCanvas
import com.example.ui.canvas.WorldSceneCanvas
import com.example.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun GameHudScreen(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
    settings: GameSettings,
) {
    val t = LocalUiTokens.current
    var minimapExpanded by remember { mutableStateOf(false) }
    var showExitConfirm by remember { mutableStateOf(false) }

    val dayInfo = getDayPhaseInfo(uiState.timeOfDay)
    val weatherMeta = BIOME_WEATHER_META[uiState.weather]
    val zoneMeta = BIOME_META[uiState.currentZone]
    val wornGearCount = remember(uiState.revision) {
        viewModel.session.player.equipment.values.count { isItemWorn(it) }
    }
    val hasWaypoint = viewModel.session.player.customWaypoint != null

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
                .padding(horizontal = 8.dp, vertical = 6.dp),
        ) {
            // TOP HEADER BAR
            Column(
                modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                PlayTopHeader(
                    zoneLabel = uiState.currentInteriorName ?: (zoneMeta?.name ?: uiState.currentZone.wire),
                    gold = uiState.gold,
                    dayCount = uiState.dayCount,
                    clock = dayInfo.clock,
                    weatherLabel = weatherMeta?.label ?: uiState.weather.wire,
                    muted = settings.muted,
                    musicEnabled = settings.musicEnabled,
                    onSave = { viewModel.saveGame(silent = false) },
                    onToggleMute = { viewModel.updateSettings { it.copy(muted = !it.muted) } },
                    onToggleMusic = { viewModel.updateSettings { it.copy(musicEnabled = !it.musicEnabled) } },
                    onOpenSettings = { viewModel.openModal(ActiveModal.SETTINGS) },
                    onRequestExit = { showExitConfirm = true },
                )

                // Secondary alert strip: Buffs, Worn Gear, Auto-March / Waypoint, Spirit Mode
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (uiState.isDead) {
                        RpgChipBadge("SPIRIT FORM · Seek Healer or Waystone", RpgColors.Cyan)
                    }
                    if (wornGearCount > 0) {
                        Surface(
                            modifier = Modifier
                                .testTag("hud_worn_gear_badge")
                                .clickable { viewModel.openModal(ActiveModal.FORGE) },
                            shape = RoundedCornerShape(t.radiusSm),
                            color = RpgColors.HpRed.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, RpgColors.HpBright.copy(alpha = 0.6f)),
                        ) {
                            Text(
                                text = "Worn Gear ($wornGearCount)",
                                color = RpgColors.HpBright,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                    if (uiState.encumbrance.tier != EncumbranceTier.NORMAL) {
                        RpgChipBadge(
                            text = "${uiState.encumbrance.label} (${uiState.carryWeightLb.roundToInt()}/${uiState.maxCarryWeightLb} lb)",
                            color = if (uiState.encumbrance.tier == EncumbranceTier.OVERBURDENED) RpgColors.HpBright else RpgColors.StamBright,
                        )
                    }
                    if (hasWaypoint) {
                        Surface(
                            modifier = Modifier
                                .testTag("hud_automarch_toggle")
                                .clickable { viewModel.toggleAutoMarch() },
                            shape = RoundedCornerShape(t.radiusSm),
                            color = if (uiState.autoMarchActive) RpgColors.Emerald.copy(alpha = 0.25f) else t.bgHud,
                            border = BorderStroke(1.dp, if (uiState.autoMarchActive) RpgColors.EmeraldLight else t.borderStrong),
                        ) {
                            Text(
                                text = if (uiState.autoMarchActive) "Auto-March: ON" else "March to Pin",
                                color = if (uiState.autoMarchActive) RpgColors.EmeraldLight else t.textPrimary,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            )
                        }
                    }
                    for (buff in uiState.activeBuffs.take(3)) {
                        RpgChipBadge("${buff.label} ${buff.remainingSec.roundToInt()}s", RpgColors.Violet)
                    }
                }
            }

            // LEFT COLUMN: Vitals Card (top-left below header) + Virtual Thumbstick (bottom-left above dock)
            if (settings.showHudInfoBoxes) {
                VitalsHudCard(
                    uiState = uiState,
                    onEat = { viewModel.eatFood() },
                    onDrink = { viewModel.drinkWater() },
                    onRest = { viewModel.restAction() },
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(top = 66.dp),
                )
            }

            // RIGHT COLUMN: Minimap + Camera Controls + Active Companion Card
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 66.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                val mapSize = if (minimapExpanded) 138.dp else 94.dp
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
                    // Expand/collapse button in corner
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(3.dp)
                            .size(22.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(t.bgHud.copy(alpha = 0.85f))
                            .clickable { minimapExpanded = !minimapExpanded },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (minimapExpanded) Icons.Default.CloseFullscreen else Icons.Default.OpenInFull,
                            contentDescription = "Resize Minimap",
                            tint = t.textPrimary,
                            modifier = Modifier.size(13.dp),
                        )
                    }
                    Text(
                        text = "${uiState.playerX.roundToInt()}, ${uiState.playerY.roundToInt()}",
                        color = t.textPrimary,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 8.5.sp,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .background(t.bgCanvas.copy(alpha = 0.72f))
                            .padding(horizontal = 4.dp, vertical = 1.dp),
                    )
                }

                // Compact Camera Zoom & Rotate strip
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    CameraMiniButton(Icons.Default.RotateLeft, "Rotate Left", "cam_rot_left") { viewModel.rotateCamera(-1) }
                    CameraMiniButton(Icons.Default.RotateRight, "Rotate Right", "cam_rot_right") { viewModel.rotateCamera(1) }
                    CameraMiniButton(Icons.Default.Remove, "Zoom Out", "cam_zoom_out") { viewModel.adjustZoom(0.86) }
                    CameraMiniButton(Icons.Default.Add, "Zoom In", "cam_zoom_in") { viewModel.adjustZoom(1.16) }
                }

                uiState.activeCompanion?.let { comp ->
                    ActiveCompanionCard(
                        companion = comp,
                        onCycleStance = {
                            val next = when (comp.stance) {
                                CompanionStance.ASSIST -> CompanionStance.GUARD
                                CompanionStance.GUARD -> CompanionStance.PASSIVE
                                CompanionStance.PASSIVE -> CompanionStance.ASSIST
                            }
                            viewModel.setCompanionStance(comp.id, next)
                        },
                        onHeal = { viewModel.healCompanion(comp.id) },
                        onOpenPets = {
                            viewModel.setCharacterTab(CharacterTab.COMPANIONS)
                            viewModel.openModal(ActiveModal.CHARACTER)
                        },
                    )
                }
            }

            // BOTTOM-LEFT: Virtual Analog Joystick
            VirtualThumbstick(
                onVectorChange = { dx, dy -> viewModel.setJoystickVector(dx, dy) },
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(bottom = 60.dp, start = 4.dp),
            )

            // BOTTOM-RIGHT: Combat Controls Cluster
            CombatActionCluster(
                activeSpellId = uiState.activeSpellId,
                isBlocking = uiState.isBlocking,
                isHoldingAttack = uiState.isHoldingAttack,
                canTame = uiState.proximity.canTameTarget != null,
                isDead = uiState.isDead,
                onHoldAttack = { viewModel.setHoldingAttack(it) },
                onPowerAttack = { viewModel.attack(powerStrike = true) },
                onCastSpell = { viewModel.castSpell(null) },
                onCycleSpell = { viewModel.cycleSpell() },
                onHoldBlock = { viewModel.setBlocking(it) },
                onDodge = { viewModel.dodge() },
                onQuickHeal = { viewModel.quickUse("heal") },
                onQuickMana = { viewModel.quickUse("mana") },
                onSwapLoadout = { viewModel.swapLoadout() },
                onTame = { viewModel.tameNearest() },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 60.dp, end = 2.dp),
            )

            // CENTER-BOTTOM STACK (Contextual Buttons, Pinned Spells, Tracked Skill, Status Toast, Bottom Dock)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                // Contextual Interact / Fish / Shrine buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val interactLabel = uiState.proximity.primaryInteractLabel
                    if (!interactLabel.isNullOrBlank()) {
                        RpgPrimaryButton(
                            text = interactLabel,
                            onClick = { viewModel.interactNearestAction() },
                            compact = true,
                            modifier = Modifier.testTag("hud_interact_button"),
                            leadingIcon = { Icon(Icons.Default.TouchApp, contentDescription = null, modifier = Modifier.size(15.dp)) },
                        )
                    }
                    if (uiState.proximity.canFishHere && !uiState.isDead) {
                        val fishLabel = when (uiState.fishingPhase) {
                            "biting" -> "REEL NOW!"
                            "casting" -> "Waiting..."
                            else -> "Fish"
                        }
                        RpgPrimaryButton(
                            text = fishLabel,
                            onClick = { viewModel.fishAction() },
                            compact = true,
                            accentColor = if (uiState.fishingPhase == "biting") RpgColors.Gold else RpgColors.MpBlue,
                            modifier = Modifier.testTag("hud_fish_button"),
                            leadingIcon = { Icon(Icons.Default.Phishing, contentDescription = null, modifier = Modifier.size(15.dp)) },
                        )
                    }
                    if (uiState.proximity.nearShrine != null && uiState.proximity.nearShrine.id.contains("grove", ignoreCase = true)) {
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

                // Pinned Spells quick strip (when player has pinned spells)
                if (uiState.pinnedSpells.isNotEmpty() && !uiState.isDead) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        for (spId in uiState.pinnedSpells.take(4)) {
                            val sp = SPELL_MAP[spId] ?: continue
                            val active = spId == uiState.activeSpellId
                            val c = parseComposeColor(sp.color, RpgColors.MpBright)
                            Surface(
                                modifier = Modifier
                                    .testTag("pinned_spell_${spId.wire}")
                                    .clickable {
                                        viewModel.selectActiveSpell(spId)
                                        viewModel.castSpell(spId)
                                    },
                                shape = RoundedCornerShape(t.radiusSm),
                                color = if (active) c.copy(alpha = 0.28f) else t.bgHud,
                                border = BorderStroke(1.dp, if (active) c else t.borderStrong),
                            ) {
                                Text(
                                    text = sp.name.split(" ").first(),
                                    color = if (active) c else t.textSecondary,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 9.5.sp,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                // Status message toast
                if (uiState.statusVisible && uiState.statusMessage.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(t.radiusSm),
                        color = t.bgHud.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, t.accentBorder.copy(alpha = 0.5f)),
                        modifier = Modifier.widthIn(max = 320.dp),
                    ) {
                        Text(
                            text = uiState.statusMessage,
                            color = t.textPrimary,
                            fontFamily = JakartaFamily,
                            fontSize = 11.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }

                // Tracked Skill bar (when enabled)
                if (settings.showHudInfoBoxes) {
                    TrackedSkillBar(
                        trackedSkill = uiState.trackedSkill,
                        skills = viewModel.session.player.skills,
                        onSelectSkill = { viewModel.selectTrackedSkill(it) },
                        modifier = Modifier.widthIn(max = 260.dp),
                    )
                }

                // Bottom Navigation Dock
                BottomNavDock(
                    nearForge = uiState.proximity.nearForge,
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
private fun PlayTopHeader(
    zoneLabel: String,
    gold: Int,
    dayCount: Int,
    clock: String,
    weatherLabel: String,
    muted: Boolean,
    musicEnabled: Boolean,
    onSave: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleMusic: () -> Unit,
    onOpenSettings: () -> Unit,
    onRequestExit: () -> Unit,
) {
    val t = LocalUiTokens.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(t.radiusMd),
        color = t.bgHud,
        border = BorderStroke(1.dp, t.borderDefault),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = t.formatTitle(zoneLabel),
                    color = t.textTitle,
                    fontFamily = t.displayFontFamily(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Day $dayCount · $clock · $weatherLabel",
                    color = t.textMuted,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 9.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            RpgChipBadge("${gold}g", RpgColors.Gold, fontSize = 10.5.sp)
            HeaderIconBtn(Icons.Default.Save, "Save Game", "hud_save_button", onSave)
            HeaderIconBtn(
                icon = if (musicEnabled && !muted) Icons.Default.MusicNote else Icons.Default.MusicOff,
                desc = "Toggle Music",
                tag = "hud_music_button",
                onClick = onToggleMusic,
            )
            HeaderIconBtn(
                icon = if (muted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                desc = "Mute Audio",
                tag = "hud_mute_button",
                onClick = onToggleMute,
            )
            HeaderIconBtn(Icons.Default.Settings, "Settings", "hud_settings_button", onOpenSettings)
            HeaderIconBtn(Icons.AutoMirrored.Filled.ExitToApp, "Title Screen", "hud_exit_button", onRequestExit)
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
            .size(34.dp)
            .clip(RoundedCornerShape(t.radiusSm))
            .background(t.bgElevated.copy(alpha = 0.7f))
            .border(1.dp, t.borderSubtle, RoundedCornerShape(t.radiusSm))
            .testTag(tag)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = desc, tint = t.textSecondary, modifier = Modifier.size(17.dp))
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
            .size(28.dp)
            .clip(RoundedCornerShape(t.radiusSm))
            .background(t.bgHud)
            .border(1.dp, t.borderDefault, RoundedCornerShape(t.radiusSm))
            .testTag(tag)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = desc, tint = t.textPrimary, modifier = Modifier.size(15.dp))
    }
}

@Composable
private fun VitalsHudCard(
    uiState: GameUiSnapshot,
    onEat: () -> Unit,
    onDrink: () -> Unit,
    onRest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val t = LocalUiTokens.current
    Surface(
        modifier = modifier.width(154.dp),
        shape = RoundedCornerShape(t.radiusMd),
        color = t.bgHud,
        border = BorderStroke(1.dp, t.borderDefault),
    ) {
        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            VitalMeterRow("HP", uiState.hp, uiState.maxHp, RpgColors.HpBright)
            VitalMeterRow("MP", uiState.mp, uiState.maxMp, RpgColors.MpBright)
            VitalMeterRow("ST", uiState.stamina, uiState.maxStamina, RpgColors.StamBright)
            HorizontalDivider(color = t.borderSubtle, modifier = Modifier.padding(vertical = 1.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                NeedPill("Eat", uiState.hunger.roundToInt(), RpgColors.Orange, "hud_eat_button", onEat, Modifier.weight(1f))
                NeedPill("Sip", uiState.hydration.roundToInt(), RpgColors.Cyan, "hud_drink_button", onDrink, Modifier.weight(1f))
                NeedPill("Rest", uiState.rest.roundToInt(), RpgColors.Violet, "hud_rest_button", onRest, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun VitalMeterRow(label: String, value: Double, maxVal: Double, color: Color) {
    val t = LocalUiTokens.current
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = color, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, fontSize = 9.5.sp)
            Text(
                "${value.roundToInt()}/${maxVal.roundToInt()}",
                color = t.textPrimary,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 9.5.sp,
            )
        }
        RpgProgressBar(progress = (value / maxVal.coerceAtLeast(1.0)).toFloat(), color = color, height = 5.dp)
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
        modifier = modifier.testTag(tag).clickable(onClick = onClick),
        shape = RoundedCornerShape(t.radiusSm),
        color = if (low) RpgColors.HpRed.copy(alpha = 0.25f) else t.bgElevated.copy(alpha = 0.8f),
        border = BorderStroke(1.dp, if (low) RpgColors.HpBright else color.copy(alpha = 0.45f)),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 3.dp, horizontal = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(label, color = color, fontFamily = JakartaFamily, fontWeight = FontWeight.Bold, fontSize = 9.sp, maxLines = 1)
            Text("$pct%", color = if (low) RpgColors.HpBright else t.textSecondary, fontFamily = JetBrainsMonoFamily, fontSize = 8.5.sp)
        }
    }
}

@Composable
private fun BottomNavDock(
    nearForge: Boolean,
    onOpenCharacter: (CharacterTab) -> Unit,
    onOpenForge: () -> Unit,
    onOpenMap: () -> Unit,
) {
    val t = LocalUiTokens.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(t.radiusMd),
        color = t.bgHud,
        border = BorderStroke(1.dp, t.borderStrong),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        ) {
            DockBtn("Stats", Icons.Default.Person, false, "dock_stats") { onOpenCharacter(CharacterTab.STATS) }
            DockBtn("Gear", Icons.Default.Checkroom, false, "dock_gear") { onOpenCharacter(CharacterTab.GEAR) }
            DockBtn("Pack", Icons.Default.Backpack, false, "dock_pack") { onOpenCharacter(CharacterTab.PACK) }
            DockBtn("Forge", Icons.Default.Hardware, nearForge, "dock_forge", onOpenForge)
            DockBtn("Pets", Icons.Default.Pets, false, "dock_pets") { onOpenCharacter(CharacterTab.COMPANIONS) }
            DockBtn("Spells", Icons.Default.AutoFixHigh, false, "dock_spells") { onOpenCharacter(CharacterTab.SPELLS) }
            DockBtn("Quests", Icons.Default.Assignment, false, "dock_quests") { onOpenCharacter(CharacterTab.QUESTS) }
            DockBtn("Map", Icons.Default.Map, false, "dock_map", onOpenMap)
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
    Surface(
        modifier = Modifier
            .defaultMinSize(minWidth = 52.dp, minHeight = 44.dp)
            .testTag(tag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(t.radiusSm),
        color = if (highlighted) t.accentSubtle else t.bgElevated.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, if (highlighted) t.accentBorder else t.borderSubtle),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (highlighted) t.accentText else t.textSecondary,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = label,
                color = if (highlighted) t.accentText else t.textPrimary,
                fontFamily = JakartaFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 9.5.sp,
                maxLines = 1,
            )
        }
    }
}
