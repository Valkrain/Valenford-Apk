package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.data.SPELL_MAP
import com.example.game.model.CompanionStance
import com.example.game.model.SpellId
import com.example.game.model.TamedCompanion
import com.example.ui.canvas.CreatureThumbnailCanvas
import com.example.ui.theme.*
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun VirtualThumbstick(
    onVectorChange: (Double, Double) -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 112.dp,
) {
    val t = LocalUiTokens.current
    val density = LocalDensity.current
    val radiusPx = with(density) { (size / 2).toPx() }
    val knobMaxPx = radiusPx * 0.56f
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    var active by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .size(size)
            .testTag("virtual_joystick")
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    active = true
                    val center = Offset(size.toPx() / 2f, size.toPx() / 2f)

                    fun emitFromPos(pos: Offset) {
                        val dx = pos.x - center.x
                        val dy = pos.y - center.y
                        val dist = hypot(dx.toDouble(), dy.toDouble()).toFloat()
                        val clamped = if (dist > knobMaxPx && dist > 0.001f) {
                            Offset(dx * (knobMaxPx / dist), dy * (knobMaxPx / dist))
                        } else {
                            Offset(dx, dy)
                        }
                        knobOffset = clamped
                        val nx = (clamped.x / knobMaxPx).toDouble().coerceIn(-1.0, 1.0)
                        val ny = (clamped.y / knobMaxPx).toDouble().coerceIn(-1.0, 1.0)
                        onVectorChange(nx, ny)
                    }

                    emitFromPos(down.position)
                    down.consume()

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id }
                        if (change == null || !change.pressed) {
                            break
                        }
                        emitFromPos(change.position)
                        change.consume()
                    }
                    active = false
                    knobOffset = Offset.Zero
                    onVectorChange(0.0, 0.0)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(this.size.width / 2f, this.size.height / 2f)
            val r = this.size.minDimension / 2f - 4f
            drawCircle(
                color = t.bgHud.copy(alpha = 0.72f),
                radius = r,
                center = c,
            )
            drawCircle(
                color = if (active) t.accentBorder else t.borderStrong.copy(alpha = 0.8f),
                radius = r,
                center = c,
                style = Stroke(width = 2.5f),
            )
            // Cardinal tick guides
            val tickColor = t.textDim.copy(alpha = 0.45f)
            drawLine(tickColor, Offset(c.x, c.y - r + 8f), Offset(c.x, c.y - r + 16f), 2f)
            drawLine(tickColor, Offset(c.x, c.y + r - 16f), Offset(c.x, c.y + r - 8f), 2f)
            drawLine(tickColor, Offset(c.x - r + 8f, c.y), Offset(c.x - r + 16f, c.y), 2f)
            drawLine(tickColor, Offset(c.x + r - 16f, c.y), Offset(c.x + r - 8f, c.y), 2f)

            val knobCenter = c + knobOffset
            drawCircle(
                color = if (active) t.accent.copy(alpha = 0.92f) else t.bgElevated.copy(alpha = 0.92f),
                radius = r * 0.36f,
                center = knobCenter,
            )
            drawCircle(
                color = if (active) t.accentText else t.accentBorder,
                radius = r * 0.36f,
                center = knobCenter,
                style = Stroke(width = 2.5f),
            )
        }
    }
}

@Composable
fun CombatActionCluster(
    activeSpellId: SpellId,
    isBlocking: Boolean,
    isHoldingAttack: Boolean,
    canTame: Boolean,
    isDead: Boolean,
    onHoldAttack: (Boolean) -> Unit,
    onPowerAttack: () -> Unit,
    onCastSpell: () -> Unit,
    onCycleSpell: () -> Unit,
    onHoldBlock: (Boolean) -> Unit,
    onDodge: () -> Unit,
    onQuickHeal: () -> Unit,
    onQuickMana: () -> Unit,
    onSwapLoadout: () -> Unit,
    onTame: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val t = LocalUiTokens.current
    val spell = SPELL_MAP[activeSpellId]
    val spellColor = parseComposeColor(spell?.color, RpgColors.MpBright)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // Quick utility strip: Heal, Mana, Swap, Tame (if targetable)
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
            if (canTame && !isDead) {
                MiniActionPill(
                    label = "Tame",
                    color = RpgColors.EmeraldLight,
                    icon = Icons.Default.Pets,
                    testTag = "combat_tame_button",
                    onClick = onTame,
                )
            }
            MiniActionPill(
                label = "Swap",
                color = t.accentText,
                icon = Icons.Default.SwapHoriz,
                testTag = "combat_swap_button",
                onClick = onSwapLoadout,
            )
            MiniActionPill(
                label = "MP",
                color = RpgColors.MpBright,
                icon = Icons.Default.WaterDrop,
                testTag = "combat_mana_button",
                onClick = onQuickMana,
            )
            MiniActionPill(
                label = "HP",
                color = RpgColors.HpBright,
                icon = Icons.Default.Favorite,
                testTag = "combat_heal_button",
                onClick = onQuickHeal,
            )
        }

        // Row 2: Block (hold), Dodge, Cycle Spell
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            HoldableCircleButton(
                label = "Block",
                icon = Icons.Default.Shield,
                accent = if (isBlocking) RpgColors.StamBright else t.textSecondary,
                active = isBlocking,
                size = 48.dp,
                testTag = "combat_block_button",
                onHoldChanged = onHoldBlock,
            )
            TapCircleButton(
                label = "Dodge",
                icon = Icons.Default.DirectionsRun,
                accent = RpgColors.EmeraldLight,
                size = 48.dp,
                testTag = "combat_dodge_button",
                onClick = onDodge,
            )
            TapCircleButton(
                label = "Cycle",
                icon = Icons.Default.Autorenew,
                accent = spellColor,
                size = 48.dp,
                testTag = "combat_cycle_spell_button",
                onClick = onCycleSpell,
            )
        }

        // Row 3: Cast, Power, Primary Attack (hold for continuous swings)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
            TapCircleButton(
                label = spell?.name?.split(" ")?.firstOrNull() ?: "Cast",
                icon = Icons.Default.AutoFixHigh,
                accent = spellColor,
                size = 54.dp,
                testTag = "combat_cast_button",
                onClick = onCastSpell,
            )
            TapCircleButton(
                label = "Power",
                icon = Icons.Default.FlashOn,
                accent = RpgColors.Orange,
                size = 54.dp,
                testTag = "combat_power_button",
                onClick = onPowerAttack,
            )
            HoldableCircleButton(
                label = "Strike",
                icon = Icons.Default.Gavel,
                accent = RpgColors.Gold,
                active = isHoldingAttack,
                size = 66.dp,
                testTag = "combat_attack_button",
                onHoldChanged = onHoldAttack,
            )
        }
    }
}

@Composable
private fun MiniActionPill(
    label: String,
    color: Color,
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit,
) {
    val t = LocalUiTokens.current
    Surface(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 36.dp)
            .testTag(testTag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(t.radiusSm),
        color = t.bgHud,
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(14.dp))
            Text(label, color = color, fontFamily = JakartaFamily, fontWeight = FontWeight.Bold, fontSize = 10.5.sp)
        }
    }
}

@Composable
private fun TapCircleButton(
    label: String,
    icon: ImageVector,
    accent: Color,
    size: Dp,
    testTag: String,
    onClick: () -> Unit,
) {
    val t = LocalUiTokens.current
    Surface(
        modifier = Modifier
            .size(size)
            .testTag(testTag)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = t.bgHud.copy(alpha = 0.90f),
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.78f)),
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(3.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(if (size >= 60.dp) 22.dp else 18.dp))
            Text(
                text = label,
                color = t.textPrimary,
                fontFamily = JakartaFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun HoldableCircleButton(
    label: String,
    icon: ImageVector,
    accent: Color,
    active: Boolean,
    size: Dp,
    testTag: String,
    onHoldChanged: (Boolean) -> Unit,
) {
    val t = LocalUiTokens.current
    Surface(
        modifier = Modifier
            .size(size)
            .testTag(testTag)
            .clip(CircleShape)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    onHoldChanged(true)
                    waitForUpOrCancellation()
                    onHoldChanged(false)
                }
            },
        shape = CircleShape,
        color = if (active) accent.copy(alpha = 0.34f) else t.bgHud.copy(alpha = 0.92f),
        border = BorderStroke(if (active) 2.5.dp else 1.8.dp, if (active) accent else accent.copy(alpha = 0.8f)),
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(if (size >= 60.dp) 24.dp else 18.dp))
            Text(
                text = label,
                color = if (active) accent else t.textPrimary,
                fontFamily = JakartaFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (size >= 60.dp) 10.sp else 9.sp,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun ActiveCompanionCard(
    companion: TamedCompanion,
    onCycleStance: () -> Unit,
    onHeal: () -> Unit,
    onOpenPets: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val t = LocalUiTokens.current
    val hpFrac = (companion.hp / companion.maxHp.coerceAtLeast(1.0)).toFloat()
    val stanceColor = when (companion.stance) {
        CompanionStance.ASSIST -> RpgColors.HpBright
        CompanionStance.GUARD -> RpgColors.MpBright
        CompanionStance.PASSIVE -> RpgColors.EmeraldLight
    }

    Surface(
        modifier = modifier
            .widthIn(min = 148.dp, max = 186.dp)
            .testTag("hud_companion_card")
            .clickable(onClick = onOpenPets),
        shape = RoundedCornerShape(t.radiusMd),
        color = t.bgHud,
        border = BorderStroke(1.dp, t.borderStrong),
    ) {
        Column(modifier = Modifier.padding(7.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(t.radiusSm))
                        .background(t.bgCanvas)
                        .border(1.dp, t.borderSubtle, RoundedCornerShape(t.radiusSm)),
                    contentAlignment = Alignment.Center,
                ) {
                    CreatureThumbnailCanvas(kind = companion.kind, modifier = Modifier.size(26.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = companion.name,
                        color = t.textPrimary,
                        fontFamily = JakartaFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Lv.${companion.level} · ${companion.hp.roundToInt()}/${companion.maxHp.roundToInt()}",
                        color = t.textMuted,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 9.5.sp,
                    )
                }
            }
            RpgProgressBar(progress = hpFrac, color = RpgColors.Emerald, height = 4.dp)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hud_companion_stance_button")
                        .clickable(onClick = onCycleStance),
                    shape = RoundedCornerShape(t.radiusSm),
                    color = stanceColor.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, stanceColor.copy(alpha = 0.45f)),
                ) {
                    Text(
                        text = companion.stance.wire.replaceFirstChar { it.uppercase() },
                        color = stanceColor,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 9.5.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        maxLines = 1,
                    )
                }
                Surface(
                    modifier = Modifier
                        .testTag("hud_companion_feed_button")
                        .clickable(onClick = onHeal),
                    shape = RoundedCornerShape(t.radiusSm),
                    color = RpgColors.Emerald.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, RpgColors.Emerald.copy(alpha = 0.45f)),
                ) {
                    Text(
                        text = "Mend",
                        color = RpgColors.EmeraldLight,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 9.5.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                    )
                }
            }
        }
    }
}
