package com.example.ui.modals

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.engine.TAVERN_DICE_STAKES
import com.example.game.model.TavernDicePhase
import com.example.game.model.TavernDiceSessionState
import com.example.ui.inspector.*
import com.example.ui.theme.*

@Composable
fun TavernDiceModal(
    state: TavernDiceSessionState?,
    playerGold: Int,
    playerFame: Int,
    hasRerollPerk: Boolean,
    onSelectStake: (Int) -> Unit,
    onRoll: () -> Unit,
    onRerollDie: (Int) -> Unit,
    onStand: () -> Unit,
    onClose: () -> Unit,
) {
    BackHandler { onClose() }

    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    if (state == null) {
        onClose()
        return
    }

    val isRerollOffer = state.phase == TavernDicePhase.REROLL_OFFER
    val playerSum = state.playerDice.first + state.playerDice.second
    val houseSum = state.houseDice.first + state.houseDice.second
    val headlineColor = when {
        state.phase == TavernDicePhase.RESOLVED && state.lastNetGold > 0 -> RpgColors.Gold
        state.phase == TavernDicePhase.RESOLVED && state.lastNetGold < 0 -> RpgColors.HpBright
        state.phase == TavernDicePhase.RESOLVED -> Color(0xFF38BDF8)
        else -> t.textPrimary
    }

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
                .widthIn(max = 540.dp)
                .heightIn(max = 620.dp),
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
                        imageVector = Icons.Default.Casino,
                        contentDescription = "Crown and Bones Dice Table",
                        tint = RpgColors.Gold,
                        modifier = Modifier.size(22.dp),
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = t.formatTitle(state.sourceLabel),
                            color = t.textTitle,
                            fontFamily = t.displayFontFamily(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                        )
                        Text(
                            text = "Valenford 2d6 Tavern Dice · Beat the House Roll",
                            color = t.textSecondary,
                            fontFamily = JakartaFamily,
                            fontSize = 11.5.sp,
                        )
                    }
                    InspectInfoButton(
                        onClick = {
                            inspector.show(
                                buildGenericInfoDetail(
                                    title = "Crown & Bones · Tavern Dice",
                                    subtitle = "Hearthstone & Frontier Travel Rules",
                                    accentHex = "#FDE047",
                                    monogram = "⚄",
                                    badges = listOf(
                                        DetailBadge("2d6 vs House", "#34D399"),
                                        DetailBadge("Crown Roll (6+6): 2.5x", "#FDE047"),
                                    ),
                                    paragraphs = listOf(
                                        "Choose a friendly stake in Valenford gold (10g, 25g, or 60g) and roll two ivory six-sided dice against the house.",
                                        "Higher total wins 2x your stake back (2.5x if you land a double-six Crown Roll!). Ties return your stake in full.",
                                    ),
                                    sections = listOf(
                                        DetailSection(
                                            heading = "Tavern Advantages & Standing",
                                            rows = listOf(
                                                DetailRow(
                                                    "Lucky Die Re-roll",
                                                    if (hasRerollPerk) "Active (Tavern-Rested or 120+ Fame)" else "Unlock with Tavern-Rested buff or 120+ Fame (currently $playerFame)",
                                                    if (hasRerollPerk) DetailTone.POSITIVE else DetailTone.NEUTRAL,
                                                ),
                                                DetailRow("Crown Roll Payout", "Double 6s (12) pays 2.5x total stake", DetailTone.GOLD),
                                                DetailRow("Daily Fame & XP", "First 3 wins per day grant +4 Fame & +Mercantile XP", DetailTone.ACCENT),
                                            ),
                                        ),
                                    ),
                                    tipOrLore = "Book a private room with Bramwell for Tavern-Rested (Tier III) before tossing the bones to unlock one free single-die re-roll each round!",
                                ),
                            )
                        },
                        contentDescription = "Crown and Bones rules and odds",
                        modifier = Modifier.testTag("tavern_dice_info_button"),
                    )
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("tavern_dice_close_button"),
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close Crown and Bones", tint = t.textSecondary)
                    }
                }

                // Gold & Perk Status Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RpgChipBadge("Purse: ${playerGold}g", RpgColors.Gold)
                    RpgChipBadge("Stake: ${state.stakeGold}g", Color(0xFF38BDF8))
                    RpgChipBadge(
                        text = if (hasRerollPerk) "Lucky Re-roll Ready" else "No Re-roll Perk",
                        color = if (hasRerollPerk) RpgColors.EmeraldLight else t.textMuted,
                    )
                }

                // Stake Selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TAVERN_DICE_STAKES.forEach { stake ->
                        val selected = state.stakeGold == stake
                        val canAfford = playerGold >= stake
                        RpgOutlineButton(
                            text = "${stake}g Stake",
                            selected = selected,
                            enabled = !isRerollOffer && (canAfford || selected),
                            onClick = { onSelectStake(stake) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("dice_stake_$stake"),
                        )
                    }
                }

                // Emerald Felt Dice Table Surface
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(t.radiusMd),
                    color = Color(0xFF0E2B1E),
                    border = BorderStroke(1.5.dp, Color(0xFF2D6A4F)),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            // Player Hand
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = "YOUR ROLL",
                                    color = Color(0xFFA7F3D0),
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.5.sp,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    DiceFaceBox(
                                        pips = state.playerDice.first,
                                        highlight = isRerollOffer,
                                    )
                                    DiceFaceBox(
                                        pips = state.playerDice.second,
                                        highlight = isRerollOffer,
                                    )
                                }
                                Text(
                                    text = "Total: $playerSum",
                                    color = RpgColors.Gold,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                )
                            }

                            Text(
                                text = "VS",
                                color = Color(0xFF94A3B8),
                                fontFamily = t.displayFontFamily(),
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                            )

                            // House Hand
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = "HOUSE ROLL",
                                    color = Color(0xFFFCA5A5),
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.5.sp,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    DiceFaceBox(
                                        pips = state.houseDice.first,
                                        highlight = false,
                                        tintHouse = true,
                                    )
                                    DiceFaceBox(
                                        pips = state.houseDice.second,
                                        highlight = false,
                                        tintHouse = true,
                                    )
                                }
                                Text(
                                    text = "Total: $houseSum",
                                    color = Color(0xFFE2E8F0),
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                )
                            }
                        }

                        if (isRerollOffer) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                RpgOutlineButton(
                                    text = "Re-roll Die 1 (${state.playerDice.first})",
                                    onClick = { onRerollDie(0) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("dice_reroll_0"),
                                )
                                RpgOutlineButton(
                                    text = "Re-roll Die 2 (${state.playerDice.second})",
                                    onClick = { onRerollDie(1) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("dice_reroll_1"),
                                )
                            }
                        }
                    }
                }

                // Outcome / Status Strip
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(t.radiusMd),
                    color = headlineColor.copy(alpha = 0.11f),
                    border = BorderStroke(1.dp, headlineColor.copy(alpha = 0.35f)),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        if (state.lastOutcomeLabel.isNotBlank() && state.phase == TavernDicePhase.RESOLVED) {
                            Text(
                                text = state.lastOutcomeLabel,
                                color = headlineColor,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                            )
                        }
                        Text(
                            text = state.headline,
                            color = if (state.phase == TavernDicePhase.RESOLVED) t.textPrimary else headlineColor,
                            fontFamily = JakartaFamily,
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp,
                        )
                    }
                }

                // Primary Action Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (isRerollOffer) {
                        RpgPrimaryButton(
                            text = "Stand ($playerSum vs $houseSum)",
                            onClick = onStand,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("tavern_dice_stand_button"),
                        )
                    } else {
                        val rollLabel = if (state.phase == TavernDicePhase.RESOLVED) {
                            "Roll Again (${state.stakeGold}g)"
                        } else {
                            "Cast Bones (${state.stakeGold}g)"
                        }
                        RpgPrimaryButton(
                            text = rollLabel,
                            enabled = playerGold >= state.stakeGold,
                            onClick = onRoll,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("tavern_dice_roll_button"),
                        )
                    }
                    RpgOutlineButton(
                        text = "Step Back",
                        onClick = onClose,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("tavern_dice_step_back_button"),
                    )
                }
            }
        }
    }
}

@Composable
private fun DiceFaceBox(
    pips: Int,
    highlight: Boolean,
    tintHouse: Boolean = false,
) {
    val bgColor = when {
        tintHouse -> Color(0xFFE2E8F0)
        else -> Color(0xFFFEF3C7)
    }
    val borderColor = when {
        highlight -> Color(0xFF34D399)
        tintHouse -> Color(0xFF64748B)
        else -> Color(0xFFC89B3C)
    }
    Canvas(
        modifier = Modifier.size(54.dp),
    ) {
        val w = size.width
        val h = size.height
        drawRoundRect(
            color = bgColor,
            topLeft = Offset.Zero,
            size = Size(w, h),
            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
        )
        drawRoundRect(
            color = borderColor,
            topLeft = Offset.Zero,
            size = Size(w, h),
            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
            style = Stroke(width = if (highlight) 2.5.dp.toPx() else 1.8.dp.toPx()),
        )

        val pipRadius = 4.2.dp.toPx()
        val pipColor = Color(0xFF1E293B)
        val c1 = 0.27f
        val c2 = 0.50f
        val c3 = 0.73f
        val coords: List<Pair<Float, Float>> = when (pips.coerceIn(1, 6)) {
            1 -> listOf(c2 to c2)
            2 -> listOf(c1 to c1, c3 to c3)
            3 -> listOf(c1 to c1, c2 to c2, c3 to c3)
            4 -> listOf(c1 to c1, c3 to c1, c1 to c3, c3 to c3)
            5 -> listOf(c1 to c1, c3 to c1, c2 to c2, c1 to c3, c3 to c3)
            else -> listOf(c1 to c1, c3 to c1, c1 to c2, c3 to c2, c1 to c3, c3 to c3)
        }
        for ((px, py) in coords) {
            drawCircle(
                color = pipColor,
                radius = pipRadius,
                center = Offset(w * px, h * py),
            )
        }
    }
}
