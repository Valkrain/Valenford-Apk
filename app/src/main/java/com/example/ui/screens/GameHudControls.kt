package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.example.game.data.getCreatureTamingSpec
import com.example.game.data.getEffectiveSpellManaCost
import com.example.game.model.BladeOilKind
import com.example.game.model.CombatStance
import com.example.game.model.CompanionStance
import com.example.game.model.EquipSlot
import com.example.game.model.ItemArchetype
import com.example.game.model.PlayerState
import com.example.game.model.SpecialAmmoKind
import com.example.game.model.SpellId
import com.example.game.model.StealthEyeState
import com.example.game.model.TamedCompanion
import com.example.ui.canvas.BestiaryPixelIllustrationCanvas
import com.example.ui.canvas.SpellSigilCanvas
import com.example.ui.inspector.*
import com.example.ui.theme.*
import java.util.Locale
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun VirtualThumbstick(
    onVectorChange: (Double, Double) -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 104.dp,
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
                color = t.bgHud.copy(alpha = if (active) 0.82f else 0.62f),
                radius = r,
                center = c,
            )
            drawCircle(
                color = if (active) t.accentBorder else t.borderStrong.copy(alpha = 0.78f),
                radius = r,
                center = c,
                style = Stroke(width = if (t.visualTheme == com.example.game.model.UiVisualTheme.IRON_STONE) 3.6f else 2.5f),
            )
            // Material-specific inner ring craft
            when (t.visualTheme) {
                com.example.game.model.UiVisualTheme.PARCHMENT -> {
                    drawCircle(
                        color = t.textureInk.copy(alpha = 0.36f),
                        radius = r - 5f,
                        center = c,
                        style = Stroke(width = 1.4f),
                    )
                }
                com.example.game.model.UiVisualTheme.LEATHER_WOOD -> {
                    drawCircle(
                        color = t.metalTrim.copy(alpha = 0.48f),
                        radius = r - 5f,
                        center = c,
                        style = Stroke(
                            width = 1.5f,
                            pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(7f, 5f), 0f),
                        ),
                    )
                }
                com.example.game.model.UiVisualTheme.IRON_STONE -> {
                    val rv = r - 5f
                    drawCircle(t.metalTrim, 2.8f, Offset(c.x, c.y - rv))
                    drawCircle(t.metalTrim, 2.8f, Offset(c.x, c.y + rv))
                    drawCircle(t.metalTrim, 2.8f, Offset(c.x - rv, c.y))
                    drawCircle(t.metalTrim, 2.8f, Offset(c.x + rv, c.y))
                }
                com.example.game.model.UiVisualTheme.ARCANE_CRYSTAL -> {
                    drawCircle(
                        color = t.accent.copy(alpha = 0.35f),
                        radius = r - 4f,
                        center = c,
                        style = Stroke(width = 1.2f),
                    )
                }
                else -> Unit
            }
            val tickColor = t.textDim.copy(alpha = 0.45f)
            drawLine(tickColor, Offset(c.x, c.y - r + 8f), Offset(c.x, c.y - r + 15f), 2f)
            drawLine(tickColor, Offset(c.x, c.y + r - 15f), Offset(c.x, c.y + r - 8f), 2f)
            drawLine(tickColor, Offset(c.x - r + 8f, c.y), Offset(c.x - r + 15f, c.y), 2f)
            drawLine(tickColor, Offset(c.x + r - 15f, c.y), Offset(c.x + r - 8f, c.y), 2f)

            val knobCenter = c + knobOffset
            drawCircle(
                color = if (active) t.accent.copy(alpha = 0.92f) else t.bgElevated.copy(alpha = 0.88f),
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CombatActionCluster(
    hasArcaneFocus: Boolean,
    equippedFocusLabel: String?,
    equippedFocusPerkBadge: String?,
    quickSpellSlots: List<SpellId?>,
    knownSpells: List<SpellId>,
    playerMp: Double,
    player: PlayerState,
    isBlocking: Boolean,
    isHoldingAttack: Boolean,
    canTame: Boolean,
    isDead: Boolean,
    beltExpanded: Boolean,
    equippedWeaponArchetype: ItemArchetype?,
    isRangedWeapon: Boolean,
    combatStance: CombatStance,
    activeBladeOil: BladeOilKind,
    bladeOilRemainingSec: Double,
    ownedOilCount: Int,
    ownedBombCount: Int,
    primaryBombName: String?,
    primaryBombColorHex: String?,
    activeAmmoKind: SpecialAmmoKind,
    activeAmmoCount: Int,
    techniqueShortLabel: String,
    techniqueAccentHex: String,
    techniqueCooldown: Double,
    dodgeCooldown: Double,
    parryWindowSec: Double,
    riposteReadySec: Double,
    bowDrawing: Boolean,
    bowDrawSec: Double,
    crossbowReloadSec: Double,
    isSneaking: Boolean,
    stealthEyeState: StealthEyeState,
    stealthSmokeTimerSec: Double,
    onToggleBelt: () -> Unit,
    onToggleSneak: () -> Unit,
    onHoldAttack: (Boolean) -> Unit,
    onUseTechnique: () -> Unit,
    onCycleStance: () -> Unit,
    onCycleAmmo: () -> Unit,
    onQuickApplyOil: () -> Unit,
    onThrowBomb: () -> Unit,
    onCastQuickSlot: (Int) -> Unit,
    onAssignQuickSlot: (Int, SpellId) -> Unit,
    onHoldBlock: (Boolean) -> Unit,
    onDodge: () -> Unit,
    onQuickHeal: () -> Unit,
    onQuickMana: () -> Unit,
    onSwapLoadout: () -> Unit,
    onTame: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    var assigningSlotIndex by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(hasArcaneFocus) {
        if (!hasArcaneFocus) assigningSlotIndex = null
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // On-HUD Long-Press Quick-Assign Spell Picker Popover
        val editSlot = assigningSlotIndex
        if (hasArcaneFocus && editSlot != null) {
            RpgModalFrame(
                modifier = Modifier
                    .widthIn(min = 210.dp, max = 272.dp)
                    .heightIn(max = 214.dp)
                    .testTag("hud_quick_spell_picker"),
                backgroundColor = t.modalBg.copy(alpha = 0.96f),
                borderColor = readableInkColor(RpgColors.Violet, t.isLightSurface),
                cornerRadius = t.radiusMd,
            ) {
                Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Assign Spell Slot ${editSlot + 1}",
                            color = RpgColors.Gold,
                            fontFamily = JakartaFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                        )
                        Surface(
                            modifier = Modifier
                                .size(28.dp)
                                .testTag("hud_quick_spell_picker_close")
                                .clickable { assigningSlotIndex = null },
                            shape = CircleShape,
                            color = t.bgElevated,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Close, contentDescription = "Close Picker", tint = t.textSecondary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        knownSpells.forEach { spId ->
                            val sp = SPELL_MAP[spId] ?: return@forEach
                            val isCurrent = quickSpellSlots.getOrNull(editSlot) == spId
                            val effMp = getEffectiveSpellManaCost(sp, player)
                            val spColor = parseComposeColor(sp.color, RpgColors.MpBright)
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("hud_pick_spell_${spId.wire}")
                                    .clickable {
                                        onAssignQuickSlot(editSlot, spId)
                                        assigningSlotIndex = null
                                    },
                                shape = RoundedCornerShape(t.radiusSm),
                                color = if (isCurrent) spColor.copy(alpha = 0.24f) else t.bgElevated.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, if (isCurrent) RpgColors.Gold else spColor.copy(alpha = 0.45f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                                ) {
                                    SpellSigilCanvas(spell = sp, modifier = Modifier.size(20.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isCurrent) "${sp.name} ✓" else sp.name,
                                            color = if (isCurrent) RpgColors.Gold else t.textPrimary,
                                            fontFamily = JakartaFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${sp.tier.label} · ${sp.school.label}",
                                            color = t.textMuted,
                                            fontSize = 9.5.sp,
                                            maxLines = 1,
                                        )
                                    }
                                    Text(
                                        text = "${effMp}m",
                                        color = RpgColors.MpBright,
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.5.sp,
                                    )
                                    InspectInfoButton(
                                        onClick = {
                                            inspector.show(
                                                buildSpellDetail(
                                                    spell = sp,
                                                    player = player,
                                                    known = true,
                                                    veiled = false,
                                                    assignedSlot = quickSpellSlots.indexOf(spId),
                                                    actions = listOf(
                                                        DetailAction(
                                                            label = "Assign to Slot ${editSlot + 1}",
                                                            isPrimary = true,
                                                        ) {
                                                            onAssignQuickSlot(editSlot, spId)
                                                            assigningSlotIndex = null
                                                        },
                                                    ),
                                                ),
                                            )
                                        },
                                        contentDescription = "Inspect ${sp.name}",
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Collapsible Quick Belt (Swap Loadout, Mana Potion, Health Potion)
        if (beltExpanded) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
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
        }

        // Martial / Archery Utility Row: Stance Toggle + Quiver / Blade Oil Quick Pill
        if (!hasArcaneFocus && !isDead) {
            val stanceColor = parseComposeColor(combatStance.colorHex, RpgColors.Gold)
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MiniActionPill(
                    label = combatStance.label,
                    color = stanceColor,
                    icon = when (combatStance) {
                        CombatStance.BALANCED -> Icons.Default.Balance
                        CombatStance.AGGRESSIVE -> Icons.Default.LocalFireDepartment
                        CombatStance.DEFENSIVE -> Icons.Default.Security
                    },
                    testTag = "stance_toggle_button",
                    onClick = onCycleStance,
                )
                if (isRangedWeapon) {
                    val ammoColor = parseComposeColor(activeAmmoKind.colorHex, RpgColors.Gold)
                    val ammoLabel = if (activeAmmoKind == SpecialAmmoKind.STANDARD) {
                        "Std"
                    } else {
                        "${activeAmmoKind.shortLabel} x$activeAmmoCount"
                    }
                    MiniActionPill(
                        label = ammoLabel,
                        color = ammoColor,
                        icon = Icons.Default.Adjust,
                        testTag = "ammo_cycle_button",
                        onClick = onCycleAmmo,
                    )
                } else {
                    val oilActive = activeBladeOil != BladeOilKind.NONE && bladeOilRemainingSec > 0.0
                    val oilColor = if (oilActive) {
                        parseComposeColor(activeBladeOil.colorHex, RpgColors.Orange)
                    } else if (ownedOilCount > 0) {
                        RpgColors.EmeraldLight
                    } else {
                        t.textDim
                    }
                    val oilLabel = when {
                        oilActive -> "${activeBladeOil.shortLabel} ${bladeOilRemainingSec.roundToInt()}s"
                        ownedOilCount > 0 -> "Oil ($ownedOilCount)"
                        else -> "No Oil"
                    }
                    MiniActionPill(
                        label = oilLabel,
                        color = oilColor,
                        icon = Icons.Default.Science,
                        testTag = "blade_oil_button",
                        onClick = onQuickApplyOil,
                    )
                }
            }
        }

        // Secondary Row: Tame (when near beast), Belt toggle, Block/Parry, Dodge Roll
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (canTame && !isDead) {
                MiniActionPill(
                    label = "Tame",
                    color = RpgColors.EmeraldLight,
                    icon = Icons.Default.Pets,
                    testTag = "combat_tame_button",
                    onClick = onTame,
                )
            }
            if (ownedBombCount > 0 && !isDead) {
                val bombAccent = parseComposeColor(primaryBombColorHex, RpgColors.Orange)
                val shortBombLabel = primaryBombName?.split(" ", "-")?.firstOrNull()?.take(7) ?: "Bomb"
                MiniActionPill(
                    label = "$shortBombLabel ($ownedBombCount)",
                    color = bombAccent,
                    icon = Icons.Default.LocalFireDepartment,
                    testTag = "hud_throw_bomb_button",
                    onClick = onThrowBomb,
                )
            }
            MiniActionPill(
                label = if (beltExpanded) "Hide" else "Belt",
                color = if (beltExpanded) t.accent else t.textPrimary,
                icon = if (beltExpanded) Icons.Default.ExpandMore else Icons.Default.Backpack,
                testTag = "combat_belt_toggle",
                onClick = onToggleBelt,
            )
            val parryFlashing = parryWindowSec > 0.0
            val blockAccent = when {
                parryFlashing -> RpgColors.Cyan
                riposteReadySec > 0.0 -> RpgColors.Gold
                isBlocking -> RpgColors.StamBright
                else -> t.textSecondary
            }
            HoldableCircleButton(
                label = if (parryFlashing) "Parry!" else "Parry",
                icon = Icons.Default.Shield,
                accent = blockAccent,
                active = isBlocking || parryFlashing,
                size = 50.dp,
                testTag = "combat_block_button",
                onHoldChanged = onHoldBlock,
            )
            val sneakAccent = when {
                stealthSmokeTimerSec > 0.0 -> Color(0xFFA5B4FC)
                isSneaking && stealthEyeState == StealthEyeState.HIDDEN -> Color(0xFF818CF8)
                isSneaking && stealthEyeState == StealthEyeState.SUSPICIOUS -> RpgColors.Gold
                isSneaking -> RpgColors.HpBright
                else -> t.textSecondary
            }
            val sneakLabel = when {
                stealthSmokeTimerSec > 0.0 -> "Smoke"
                isSneaking && stealthEyeState == StealthEyeState.HIDDEN -> "Hidden"
                isSneaking -> "Sneak"
                else -> "Sneak"
            }
            TapCircleButton(
                label = sneakLabel,
                icon = if (isSneaking) Icons.Default.VisibilityOff else Icons.Default.RemoveRedEye,
                accent = sneakAccent,
                size = 50.dp,
                testTag = "hud_sneak_toggle_button",
                onClick = onToggleSneak,
            )
            val dodgeReady = dodgeCooldown <= 0.05
            TapCircleButton(
                label = if (dodgeReady) "Dodge" else String.format(Locale.US, "%.1fs", dodgeCooldown),
                icon = Icons.Default.DirectionsRun,
                accent = if (dodgeReady) RpgColors.EmeraldLight else t.textDim,
                size = 50.dp,
                testTag = "combat_dodge_button",
                onClick = onDodge,
            )
        }

        // Primary Row: Strictly Exclusive — 3 Quick Spell Buttons when wielding an Arcane Focus,
        // OR Melee Power + Strike buttons when wielding steel/bow/unarmed!
        if (hasArcaneFocus) {
            // Subtle Focus indicator + hold-to-reassign hint
            val focusNote = equippedFocusPerkBadge ?: equippedFocusLabel ?: "Arcane Focus"
            Surface(
                modifier = Modifier.clickable {
                    val focusItem = listOfNotNull(
                        player.equipment[EquipSlot.OFFHAND],
                        player.equipment[EquipSlot.WEAPON],
                    ).firstOrNull {
                        it.magicBonus != null && it.magicBonus > 0
                    } ?: player.equipment[EquipSlot.WEAPON]
                    if (focusItem != null) {
                        inspector.show(
                            buildItemDetail(
                                item = focusItem,
                                player = player,
                                subtitleOverride = "Equipped Arcane Focus · Quick-Spell Bar",
                                extraRows = listOf(
                                    DetailRow(
                                        "Quick-Cast Controls",
                                        "Tap any spell circle to cast; press and hold any spell circle to reassign a known spell.",
                                        DetailTone.ACCENT,
                                    ),
                                ),
                            ),
                        )
                    } else {
                        inspector.show(
                            buildGenericInfoDetail(
                                title = equippedFocusLabel ?: "Arcane Focus",
                                subtitle = "Quick-Spell Casting Bar",
                                accentHex = "#A855F7",
                                monogram = "✦",
                                paragraphs = listOf(
                                    focusNote,
                                    "Tap a spell slot to cast immediately, or press and hold a slot to assign any known spell from your Grimoire.",
                                ),
                            ),
                        )
                    }
                },
                shape = RoundedCornerShape(t.radiusSm),
                color = t.bgHud.copy(alpha = 0.80f),
                border = BorderStroke(1.dp, RpgColors.Violet.copy(alpha = 0.55f)),
            ) {
                Text(
                    text = "$focusNote · Hold slot to swap",
                    color = RpgColors.Violet,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 9.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                for (slotIdx in 0 until 3) {
                    val spId = quickSpellSlots.getOrNull(slotIdx)
                    val sp = spId?.let { SPELL_MAP[it] }
                    val effMp = sp?.let { getEffectiveSpellManaCost(it, player) } ?: 0
                    val enoughMp = sp == null || playerMp >= effMp
                    val spAccent = if (sp != null) {
                        val c = parseComposeColor(sp.color, RpgColors.MpBright)
                        if (enoughMp) c else c.copy(alpha = 0.42f)
                    } else {
                        t.textDim
                    }
                    val btnSize = if (slotIdx == 1) 64.dp else 58.dp
                    val isEditing = assigningSlotIndex == slotIdx

                    Surface(
                        modifier = Modifier
                            .size(btnSize)
                            .testTag("combat_spell_slot_$slotIdx")
                            .clip(CircleShape)
                            .combinedClickable(
                                onClick = {
                                    if (sp != null) onCastQuickSlot(slotIdx)
                                    else assigningSlotIndex = slotIdx
                                },
                                onLongClick = {
                                    assigningSlotIndex = slotIdx
                                },
                            ),
                        shape = CircleShape,
                        color = if (isEditing) RpgColors.Violet.copy(alpha = 0.35f) else t.bgHud.copy(alpha = 0.90f),
                        border = BorderStroke(
                            width = if (isEditing) 2.2.dp else 1.6.dp,
                            color = if (isEditing) RpgColors.Gold else spAccent.copy(alpha = 0.88f),
                        ),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(3.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            if (sp != null) {
                                SpellSigilCanvas(
                                    spell = sp,
                                    modifier = Modifier.size(if (btnSize >= 62.dp) 22.dp else 19.dp),
                                )
                                Text(
                                    text = sp.name.split(" ").first(),
                                    color = if (enoughMp) t.textPrimary else t.textDim,
                                    fontFamily = JakartaFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${effMp}m",
                                    color = if (enoughMp) RpgColors.MpBright else RpgColors.HpBright,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 9.sp,
                                    maxLines = 1,
                                )
                            } else {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = "Assign Spell Slot ${slotIdx + 1}",
                                    tint = t.textMuted,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "Slot ${slotIdx + 1}",
                                    color = t.textMuted,
                                    fontFamily = JakartaFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        } else {
            val techReady = techniqueCooldown <= 0.05
            val techColor = parseComposeColor(techniqueAccentHex, RpgColors.Orange)
            val inSweetSpot = bowDrawing && bowDrawSec in 0.50..0.96
            val isCrossbow = equippedWeaponArchetype == ItemArchetype.CROSSBOW
            val strikeLabel = when {
                riposteReadySec > 0.0 -> "RIPOSTE"
                isCrossbow && crossbowReloadSec > 0.05 -> String.format(Locale.US, "%.1fs", crossbowReloadSec)
                isCrossbow -> "Shoot"
                inSweetSpot -> "SWEET!"
                bowDrawing -> "Draw"
                isRangedWeapon -> "Draw"
                else -> "Strike"
            }
            val strikeAccent = when {
                riposteReadySec > 0.0 -> RpgColors.Gold
                inSweetSpot -> RpgColors.Gold
                isCrossbow && crossbowReloadSec > 0.05 -> t.textDim
                bowDrawing -> RpgColors.Cyan
                else -> parseComposeColor(combatStance.colorHex, RpgColors.Gold)
            }
            val strikeIcon = when {
                riposteReadySec > 0.0 -> Icons.Default.Star
                isRangedWeapon -> Icons.Default.GpsFixed
                else -> Icons.Default.Gavel
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                TapCircleButton(
                    label = if (techReady) techniqueShortLabel else String.format(Locale.US, "%.1fs", techniqueCooldown),
                    icon = Icons.Default.FlashOn,
                    accent = if (techReady) techColor else t.textDim,
                    size = 58.dp,
                    testTag = "weapon_technique_button",
                    onClick = onUseTechnique,
                )
                HoldableCircleButton(
                    label = strikeLabel,
                    icon = strikeIcon,
                    accent = strikeAccent,
                    active = isHoldingAttack || riposteReadySec > 0.0 || inSweetSpot,
                    size = 68.dp,
                    testTag = "combat_attack_button",
                    onHoldChanged = onHoldAttack,
                )
            }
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
    val ink = readableInkColor(color, t.isLightSurface)
    Row(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 40.dp)
            .rpgThemedButton(
                tokens = t,
                fillColor = t.bgHud.copy(alpha = 0.92f),
                borderColor = ink.copy(alpha = 0.65f),
                kind = ThemedButtonKind.OUTLINE,
                cornerRadius = t.radiusSm,
            )
            .testTag(testTag)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(icon, contentDescription = label, tint = ink, modifier = Modifier.size(15.dp))
        Text(
            text = label,
            color = ink,
            fontFamily = JakartaFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.5.sp,
            maxLines = 1,
        )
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
    val ink = readableInkColor(accent, t.isLightSurface)
    val isPixel = t.visualTheme == com.example.game.model.UiVisualTheme.PIXEL_BEVEL
    if (isPixel) {
        Column(
            modifier = Modifier
                .size(size)
                .rpgThemedButton(
                    tokens = t,
                    fillColor = t.bgHud.copy(alpha = 0.92f),
                    borderColor = ink.copy(alpha = 0.85f),
                    kind = ThemedButtonKind.OUTLINE,
                    cornerRadius = 0.dp,
                )
                .testTag(testTag)
                .clickable(onClick = onClick)
                .padding(3.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(icon, contentDescription = label, tint = ink, modifier = Modifier.size(if (size >= 60.dp) 22.dp else 18.dp))
            Text(
                text = label,
                color = t.textPrimary,
                fontFamily = JakartaFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (size >= 56.dp) 11.sp else 10.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        return
    }
    Box(
        modifier = Modifier
            .size(size)
            .testTag(testTag)
            .clip(CircleShape)
            .background(t.bgHud.copy(alpha = 0.90f))
            .border(1.6.dp, ink.copy(alpha = 0.82f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = this.size.minDimension / 2f
            val c = Offset(r, r)
            when (t.visualTheme) {
                com.example.game.model.UiVisualTheme.PARCHMENT ->
                    drawCircle(t.textureInk.copy(alpha = 0.34f), r - 4.dp.toPx(), c, style = Stroke(1.dp.toPx()))
                com.example.game.model.UiVisualTheme.LEATHER_WOOD ->
                    drawCircle(
                        t.metalTrim.copy(alpha = 0.50f),
                        r - 4.dp.toPx(),
                        c,
                        style = Stroke(1.1.dp.toPx(), pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(6f, 4f), 0f)),
                    )
                com.example.game.model.UiVisualTheme.IRON_STONE ->
                    drawCircle(t.surfaceHighlight.copy(alpha = 0.32f), r - 3.dp.toPx(), c, style = Stroke(1.3.dp.toPx()))
                com.example.game.model.UiVisualTheme.ARCANE_CRYSTAL ->
                    drawCircle(ink.copy(alpha = 0.35f), r - 3.5.dp.toPx(), c, style = Stroke(0.9.dp.toPx()))
                else -> Unit
            }
        }
        Column(
            modifier = Modifier.fillMaxSize().padding(3.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = ink,
                modifier = Modifier.size(if (size >= 60.dp) 22.dp else 18.dp),
            )
            Text(
                text = label,
                color = t.textPrimary,
                fontFamily = JakartaFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (size >= 56.dp) 11.sp else 10.5.sp,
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
    val ink = readableInkColor(accent, t.isLightSurface)
    val isPixel = t.visualTheme == com.example.game.model.UiVisualTheme.PIXEL_BEVEL
    if (isPixel) {
        Column(
            modifier = Modifier
                .size(size)
                .rpgThemedButton(
                    tokens = t,
                    fillColor = if (active) accent.copy(alpha = 0.34f) else t.bgHud.copy(alpha = 0.92f),
                    borderColor = if (active) ink else ink.copy(alpha = 0.85f),
                    kind = ThemedButtonKind.OUTLINE,
                    pressed = active,
                    selected = active,
                    cornerRadius = 0.dp,
                )
                .testTag(testTag)
                .pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        onHoldChanged(true)
                        waitForUpOrCancellation()
                        onHoldChanged(false)
                    }
                }
                .padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(icon, contentDescription = label, tint = ink, modifier = Modifier.size(if (size >= 60.dp) 24.dp else 18.dp))
            Text(
                text = label,
                color = if (active) ink else t.textPrimary,
                fontFamily = JakartaFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (size >= 60.dp) 11.5.sp else 10.5.sp,
                maxLines = 1,
            )
        }
        return
    }
    Box(
        modifier = Modifier
            .size(size)
            .testTag(testTag)
            .clip(CircleShape)
            .background(if (active) accent.copy(alpha = 0.34f) else t.bgHud.copy(alpha = 0.90f))
            .border(if (active) 2.5.dp else 1.8.dp, if (active) ink else ink.copy(alpha = 0.82f), CircleShape)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    onHoldChanged(true)
                    waitForUpOrCancellation()
                    onHoldChanged(false)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = this.size.minDimension / 2f
            val c = Offset(r, r)
            when (t.visualTheme) {
                com.example.game.model.UiVisualTheme.PARCHMENT ->
                    drawCircle(t.textureInk.copy(alpha = 0.36f), r - 4.5.dp.toPx(), c, style = Stroke(1.dp.toPx()))
                com.example.game.model.UiVisualTheme.LEATHER_WOOD ->
                    drawCircle(
                        t.metalTrim.copy(alpha = 0.52f),
                        r - 4.5.dp.toPx(),
                        c,
                        style = Stroke(1.1.dp.toPx(), pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(6f, 4f), 0f)),
                    )
                com.example.game.model.UiVisualTheme.IRON_STONE ->
                    drawCircle(t.surfaceHighlight.copy(alpha = 0.36f), r - 3.5.dp.toPx(), c, style = Stroke(1.4.dp.toPx()))
                com.example.game.model.UiVisualTheme.ARCANE_CRYSTAL ->
                    drawCircle(ink.copy(alpha = 0.42f), r - 4.dp.toPx(), c, style = Stroke(1.dp.toPx()))
                else -> Unit
            }
        }
        Column(
            modifier = Modifier.fillMaxSize().padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = ink,
                modifier = Modifier.size(if (size >= 60.dp) 24.dp else 18.dp),
            )
            Text(
                text = label,
                color = if (active) ink else t.textPrimary,
                fontFamily = JakartaFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (size >= 60.dp) 11.5.sp else 10.5.sp,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun ActiveCompanionPanelContent(
    companions: List<TamedCompanion>,
    maxSlots: Int,
    onCycleStance: (TamedCompanion) -> Unit,
    onHeal: (TamedCompanion) -> Unit,
    onOpenPets: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current

    Column(
        modifier = modifier
            .width(214.dp)
            .testTag("hud_companion_card"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        companions.forEachIndexed { idx, companion ->
            val hpFrac = (companion.hp / companion.maxHp.coerceAtLeast(1.0)).toFloat()
            val spec = getCreatureTamingSpec(companion.kind)
            val sigName = spec.signature?.name
            val sigReady = companion.signatureCooldown <= 0.1
            val stars = if (companion.awakeningStage > 0) " ${"★".repeat(companion.awakeningStage)}" else ""
            val stanceColor = when (companion.stance) {
                CompanionStance.ASSIST -> RpgColors.HpBright
                CompanionStance.GUARD -> RpgColors.MpBright
                CompanionStance.PASSIVE -> RpgColors.EmeraldLight
            }

            if (idx > 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(t.borderSubtle),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenPets),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(modifier = Modifier.size(38.dp)) {
                        BestiaryPixelIllustrationCanvas(
                            kind = companion.kind,
                            rarity = companion.rarityLabel,
                            habitats = spec.habitats,
                            awakeningStage = companion.awakeningStage,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${companion.name}$stars",
                            color = t.textPrimary,
                            fontFamily = JakartaFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Lv.${companion.level} · Rk${companion.bondRank} · ${companion.hp.roundToInt()}/${companion.maxHp.roundToInt()}",
                            color = t.textSecondary,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp,
                            maxLines = 1,
                        )
                        if (sigName != null) {
                            Text(
                                text = if (sigReady) "★ $sigName ready" else "★ $sigName (${companion.signatureCooldown.roundToInt()}s)",
                                color = if (sigReady) RpgColors.Gold else t.textMuted,
                                fontFamily = JakartaFamily,
                                fontSize = 10.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    InspectInfoButton(
                        onClick = {
                            inspector.show(
                                buildCompanionDetail(
                                    comp = companion,
                                    spec = spec,
                                    actions = listOf(
                                        DetailAction("Open Pets Roster", isPrimary = true) { onOpenPets() },
                                    ),
                                ),
                            )
                        },
                        contentDescription = "Inspect ${companion.name}",
                    )
                }
                RpgProgressBar(progress = hpFrac, color = RpgColors.Emerald, height = 5.dp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 34.dp)
                            .testTag("hud_companion_stance_button_$idx")
                            .clickable { onCycleStance(companion) },
                        shape = RoundedCornerShape(t.radiusSm),
                        color = stanceColor.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, stanceColor.copy(alpha = 0.55f)),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = companion.stance.wire.replaceFirstChar { it.uppercase() },
                                color = stanceColor,
                                fontFamily = JakartaFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                maxLines = 1,
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .defaultMinSize(minHeight = 34.dp)
                            .testTag("hud_companion_feed_button_$idx")
                            .clickable { onHeal(companion) },
                        shape = RoundedCornerShape(t.radiusSm),
                        color = RpgColors.Emerald.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, RpgColors.Emerald.copy(alpha = 0.55f)),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "Feed",
                                color = RpgColors.EmeraldLight,
                                fontFamily = JakartaFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                            )
                        }
                    }
                }
            }
        }
        if (maxSlots >= 2 && companions.size < 2) {
            Text(
                text = "2nd Companion Slot Open · Tap pet to summon",
                color = RpgColors.Gold,
                fontFamily = JakartaFamily,
                fontSize = 10.5.sp,
                modifier = Modifier.clickable(onClick = onOpenPets),
            )
        }
    }
}
