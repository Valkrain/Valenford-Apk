package com.example.ui.modals

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.model.LockpickSessionState
import com.example.ui.inspector.*
import com.example.ui.theme.*
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun LockpickModal(
    state: LockpickSessionState?,
    playerStamina: Double,
    onSetAngle: (Float) -> Unit,
    onNudgeAngle: (Float) -> Unit,
    onTurnCylinder: () -> Unit,
    onForcePry: () -> Unit,
    onClose: () -> Unit,
) {
    BackHandler { onClose() }

    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    if (state == null) {
        onClose()
        return
    }

    val tierRoman = when (state.tier) {
        3 -> "Tier III · Master"
        2 -> "Tier II · Forged"
        else -> "Tier I · Iron"
    }
    val tierColor = when (state.tier) {
        3 -> Color(0xFFC084FC)
        2 -> RpgColors.Gold
        else -> Color(0xFF94A3B8)
    }
    val feedbackColor = parseColorSafe(state.feedbackColorHex, t.textPrimary)
    val animatedCylinderDeg by animateFloatAsState(
        targetValue = state.cylinderTurn * 78f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "cylinder_turn",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.74f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .heightIn(max = 600.dp),
            shape = RoundedCornerShape(t.radiusLg),
            color = t.modalBg,
            border = BorderStroke(1.5.dp, t.accentBorder),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Locked Chest",
                        tint = RpgColors.Gold,
                        modifier = Modifier.size(22.dp),
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = t.formatTitle(state.chestName),
                            color = t.textTitle,
                            fontFamily = t.displayFontFamily(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                        )
                        Text(
                            text = "Drag the brass dial or tap arrows, then Turn Cylinder",
                            color = t.textSecondary,
                            fontFamily = JakartaFamily,
                            fontSize = 11.5.sp,
                        )
                    }
                    InspectInfoButton(
                        onClick = {
                            inspector.show(
                                buildGenericInfoDetail(
                                    title = "${state.chestName} · Lock Guide",
                                    subtitle = tierRoman,
                                    accentHex = "#E5B94C",
                                    monogram = "⚷",
                                    badges = listOf(
                                        DetailBadge("${state.chambersTotal} Tumbler Pins", "#34D399"),
                                        DetailBadge("Tinkering ${state.tinkeringLevel}", "#7DD3FC"),
                                    ),
                                    paragraphs = listOf(
                                        "Drag along the semicircular brass dial (or tap the left/right nudge arrows) to probe each tumbler pin, then tap Turn Cylinder.",
                                        "When you hit the hidden sweet-spot, the pin clicks into place. Missing builds tension stress—if Pick Stress reaches 100%, a lockpick snaps.",
                                    ),
                                    sections = listOf(
                                        DetailSection(
                                            heading = "Current Lock Telemetry",
                                            rows = listOf(
                                                DetailRow("Pins Unlocked", "${state.chambersUnlocked} / ${state.chambersTotal}", DetailTone.POSITIVE),
                                                DetailRow("Force Pry Odds", "${state.forcePryOddsPct}% (Costs 18 Stamina)", DetailTone.WARNING),
                                                DetailRow("Lockpicks Owned", "${state.lockpicksOwned}", if (state.lockpicksOwned > 0) DetailTone.GOLD else DetailTone.DANGER),
                                                if (state.isTownOwned) DetailRow("Civic Ownership", "Town-owned coffer (Unseen = Silent Heist & STOLEN loot; Spotted = Bounty & -8 Rep)", DetailTone.DANGER)
                                                else DetailRow("Ownership", "Wild / Dungeon Chest (No reputation penalty)", DetailTone.POSITIVE),
                                            ),
                                        ),
                                    ),
                                    tipOrLore = "Higher Tinkering widens every sweet-spot and reduces pick stress buildup. Crafting Iron Lockpicks on your Field Bench keeps you ready!",
                                ),
                            )
                        },
                        contentDescription = "Lockpicking mechanics and odds",
                        modifier = Modifier.testTag("lockpick_info_button"),
                    )
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("lockpick_close_button"),
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close Lockpicking", tint = t.textSecondary)
                    }
                }

                // Metadata chips & tumbler chamber pips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        RpgChipBadge(tierRoman, tierColor)
                        RpgChipBadge(
                            text = "Picks: ${state.lockpicksOwned}",
                            color = if (state.lockpicksOwned > 0) RpgColors.EmeraldLight else RpgColors.HpBright,
                        )
                        RpgChipBadge("Tinkering ${state.tinkeringLevel}", Color(0xFF7DD3FC))
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Pins",
                            color = t.textMuted,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 10.sp,
                        )
                        for (i in 0 until state.chambersTotal) {
                            val unlocked = i < state.chambersUnlocked
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(if (unlocked) RpgColors.EmeraldLight else Color(0xFF1F242D))
                                    .border(
                                        width = 1.2.dp,
                                        color = if (unlocked) Color(0xFFA7F3D0) else RpgColors.Gold.copy(alpha = 0.55f),
                                        shape = CircleShape,
                                    ),
                            )
                        }
                    }
                }

                if (state.isTownOwned) {
                    Text(
                        text = "Town-owned coffer — Sneak unseen for a Silent Heist (STOLEN loot). Being spotted triggers Bounty & -8 Rep!",
                        color = Color(0xFFFBBF24),
                        fontFamily = JakartaFamily,
                        fontSize = 11.sp,
                    )
                }

                // Interactive Brass & Iron Keyhole Dial Canvas
                RpgPanelCard(
                    modifier = Modifier.fillMaxWidth(),
                    elevated = true,
                    accentBorder = true,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .testTag("lockpick_dial_canvas")
                                .pointerInput(Unit) {
                                    detectTapGestures { offset ->
                                        val cx = size.width * 0.5f
                                        val cy = size.height * 0.78f
                                        val deg = computeDialDegrees(offset.x - cx, offset.y - cy)
                                        onSetAngle(deg)
                                    }
                                }
                                .pointerInput(Unit) {
                                    detectDragGestures { change, _ ->
                                        change.consume()
                                        val cx = size.width * 0.5f
                                        val cy = size.height * 0.78f
                                        val deg = computeDialDegrees(change.position.x - cx, change.position.y - cy)
                                        onSetAngle(deg)
                                    }
                                },
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val cx = size.width * 0.5f
                                val cy = size.height * 0.78f
                                val outerR = min(size.width * 0.42f, size.height * 0.68f)
                                val coreR = outerR * 0.38f

                                // Brushed aged-brass semicircular dial plate
                                drawArc(
                                    brush = Brush.radialGradient(
                                        colors = listOf(Color(0xFF473723), Color(0xFF281F15), Color(0xFF17120D)),
                                        center = Offset(cx, cy),
                                        radius = outerR * 1.15f,
                                    ),
                                    startAngle = 180f,
                                    sweepAngle = 180f,
                                    useCenter = true,
                                    topLeft = Offset(cx - outerR, cy - outerR),
                                    size = Size(outerR * 2f, outerR * 2f),
                                )

                                // Outer gilded bronze rim
                                drawArc(
                                    color = Color(0xFFC89B3C),
                                    startAngle = 180f,
                                    sweepAngle = 180f,
                                    useCenter = false,
                                    topLeft = Offset(cx - outerR, cy - outerR),
                                    size = Size(outerR * 2f, outerR * 2f),
                                    style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round),
                                )

                                // Tension feedback glow arc along rim
                                if (state.cylinderTurn > 0.05f) {
                                    val tensionColor = when (state.lastResultKind) {
                                        "click" -> Color(0xFF34D399)
                                        "close" -> Color(0xFFFDE047)
                                        "warm" -> Color(0xFF38BDF8)
                                        "snapped" -> Color(0xFFF87171)
                                        else -> Color(0xFFFB923C)
                                    }
                                    drawArc(
                                        color = tensionColor.copy(alpha = 0.72f),
                                        startAngle = 180f,
                                        sweepAngle = 180f * state.cylinderTurn.coerceIn(0f, 1f),
                                        useCenter = false,
                                        topLeft = Offset(cx - outerR * 0.90f, cy - outerR * 0.90f),
                                        size = Size(outerR * 1.80f, outerR * 1.80f),
                                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round),
                                    )
                                }

                                // Engraved brass degree ticks every 15 deg (-90..+90)
                                for (deg in -90..90 step 15) {
                                    val rad = ((deg - 90f) * PI / 180.0)
                                    val isMajor = deg % 45 == 0
                                    val r1 = outerR * if (isMajor) 0.76f else 0.84f
                                    val r2 = outerR * 0.95f
                                    drawLine(
                                        color = if (isMajor) Color(0xFFE5C17B) else Color(0xFF8C734B),
                                        start = Offset(cx + (cos(rad) * r1).toFloat(), cy + (sin(rad) * r1).toFloat()),
                                        end = Offset(cx + (cos(rad) * r2).toFloat(), cy + (sin(rad) * r2).toFloat()),
                                        strokeWidth = if (isMajor) 2.2.dp.toPx() else 1.2.dp.toPx(),
                                        cap = StrokeCap.Round,
                                    )
                                }

                                // Forged iron cylinder core housing
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(Color(0xFF475569), Color(0xFF1E293B), Color(0xFF0F172A)),
                                        center = Offset(cx - coreR * 0.2f, cy - coreR * 0.2f),
                                        radius = coreR * 1.25f,
                                    ),
                                    radius = coreR,
                                    center = Offset(cx, cy),
                                )
                                drawCircle(
                                    color = Color(0xFF94A3B8),
                                    radius = coreR,
                                    center = Offset(cx, cy),
                                    style = Stroke(width = 2.dp.toPx()),
                                )

                                // Rotating keyhole slot (turns as cylinder yields!)
                                rotate(degrees = animatedCylinderDeg, pivot = Offset(cx, cy)) {
                                    val slotW = coreR * 0.24f
                                    val slotH = coreR * 0.78f
                                    drawCircle(
                                        color = Color(0xFF06090F),
                                        radius = slotW * 0.85f,
                                        center = Offset(cx, cy - slotH * 0.26f),
                                    )
                                    drawRect(
                                        color = Color(0xFF06090F),
                                        topLeft = Offset(cx - slotW * 0.5f, cy - slotH * 0.22f),
                                        size = Size(slotW, slotH * 0.78f),
                                    )
                                    // Tension wrench arm at base of keyhole
                                    drawLine(
                                        color = Color(0xFFCBD5E1),
                                        start = Offset(cx, cy + slotH * 0.42f),
                                        end = Offset(cx + coreR * 0.95f, cy + slotH * 0.65f),
                                        strokeWidth = 3.dp.toPx(),
                                        cap = StrokeCap.Round,
                                    )
                                }

                                // Gleaming steel lockpick shaft rotating smoothly along dial
                                val pickRad = ((state.pickAngle - 90f) * PI / 180.0)
                                val tipX = cx + (cos(pickRad) * (outerR * 0.92f)).toFloat()
                                val tipY = cy + (sin(pickRad) * (outerR * 0.92f)).toFloat()
                                val midX = cx + (cos(pickRad) * (coreR * 0.42f)).toFloat()
                                val midY = cy + (sin(pickRad) * (coreR * 0.42f)).toFloat()
                                drawLine(
                                    color = Color(0xFF0F172A),
                                    start = Offset(midX, midY + 2f),
                                    end = Offset(tipX, tipY + 2f),
                                    strokeWidth = 5.dp.toPx(),
                                    cap = StrokeCap.Round,
                                )
                                drawLine(
                                    color = Color(0xFFE2E8F0),
                                    start = Offset(midX, midY),
                                    end = Offset(tipX, tipY),
                                    strokeWidth = 3.dp.toPx(),
                                    cap = StrokeCap.Round,
                                )
                                // Brass pointer marker on outer rim
                                val markerDist = outerR * 1.03f
                                val mx = cx + (cos(pickRad) * markerDist).toFloat()
                                val my = cy + (sin(pickRad) * markerDist).toFloat()
                                val markerPath = Path().apply {
                                    moveTo(tipX, tipY)
                                    lineTo(mx - (sin(pickRad) * 9f).toFloat(), my + (cos(pickRad) * 9f).toFloat())
                                    lineTo(mx + (sin(pickRad) * 9f).toFloat(), my - (cos(pickRad) * 9f).toFloat())
                                    close()
                                }
                                drawPath(markerPath, color = Color(0xFFFDE047))
                            }
                        }

                        // Angle readout + Pick Stress meter
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Pick Angle: ${state.pickAngle.roundToInt()}°",
                                color = RpgColors.Gold,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                            )
                            Text(
                                text = "Pick Stress: ${state.pickStress.roundToInt()}%",
                                color = when {
                                    state.pickStress >= 70f -> RpgColors.HpBright
                                    state.pickStress >= 40f -> Color(0xFFFB923C)
                                    else -> t.textSecondary
                                },
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.5.sp,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (state.pickStress / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = when {
                                state.pickStress >= 70f -> RpgColors.HpBright
                                state.pickStress >= 40f -> Color(0xFFFB923C)
                                else -> RpgColors.EmeraldLight
                            },
                            trackColor = Color(0xFF1A1D24),
                        )
                    }
                }

                // Feedback strip
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(t.radiusMd),
                    color = feedbackColor.copy(alpha = 0.11f),
                    border = BorderStroke(1.dp, feedbackColor.copy(alpha = 0.35f)),
                ) {
                    Text(
                        text = state.feedbackText,
                        color = feedbackColor,
                        fontFamily = JakartaFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }

                // Primary Turn Cylinder + Fine Nudge Controls (48dp touch targets)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = { onNudgeAngle(-6f) },
                        shape = RoundedCornerShape(t.radiusMd),
                        border = BorderStroke(1.dp, t.accentBorder),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier
                            .size(width = 56.dp, height = 48.dp)
                            .testTag("lockpick_nudge_left"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Nudge Pick Left",
                            tint = t.textPrimary,
                        )
                    }
                    Button(
                        onClick = onTurnCylinder,
                        enabled = state.lockpicksOwned > 0,
                        shape = RoundedCornerShape(t.radiusMd),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RpgColors.Gold,
                            contentColor = Color(0xFF1C1408),
                            disabledContainerColor = Color(0xFF2B2620),
                            disabledContentColor = Color(0xFF8C7E6A),
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("lockpick_turn_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.LockOpen,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (state.lockpicksOwned > 0) "Turn Cylinder" else "No Lockpicks",
                            fontFamily = JakartaFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                        )
                    }
                    OutlinedButton(
                        onClick = { onNudgeAngle(6f) },
                        shape = RoundedCornerShape(t.radiusMd),
                        border = BorderStroke(1.dp, t.accentBorder),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        modifier = Modifier
                            .size(width = 56.dp, height = 48.dp)
                            .testTag("lockpick_nudge_right"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Nudge Pick Right",
                            tint = t.textPrimary,
                        )
                    }
                }

                // Secondary Row: Force Pry fallback + Step Back
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = onForcePry,
                        enabled = playerStamina >= 18.0,
                        shape = RoundedCornerShape(t.radiusMd),
                        border = BorderStroke(
                            1.dp,
                            if (playerStamina >= 18.0) Color(0xFFFB923C).copy(alpha = 0.7f) else t.borderDefault,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("lockpick_force_pry_button"),
                    ) {
                        Text(
                            text = "Force Pry (18 Stam · ${state.forcePryOddsPct}%)",
                            color = if (playerStamina >= 18.0) Color(0xFFFB923C) else t.textMuted,
                            fontFamily = JakartaFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                        )
                    }
                    RpgOutlineButton(
                        text = "Step Back",
                        compact = false,
                        onClick = onClose,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("lockpick_step_back_button"),
                    )
                }
            }
        }
    }
}

private fun computeDialDegrees(dx: Float, dy: Float): Float {
    // 0 deg = straight up, -90 deg = full left, +90 deg = full right
    val deg = (atan2(dx.toDouble(), (-dy).coerceAtLeast(12f).toDouble()) * 180.0 / PI).toFloat()
    return deg.coerceIn(-90f, 90f)
}

private fun parseColorSafe(hex: String, fallback: Color): Color {
    return runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrElse { fallback }
}
