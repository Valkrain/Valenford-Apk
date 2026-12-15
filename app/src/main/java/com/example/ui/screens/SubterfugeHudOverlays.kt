package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.data.SUBTERFUGE_ABILITY_UNLOCKS
import com.example.game.data.computeAmbushMultiplier
import com.example.game.model.PickpocketSessionState
import com.example.game.model.StealthEyeState
import com.example.game.model.WatchConfrontationState
import com.example.ui.inspector.*
import com.example.ui.theme.*
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * Top-center Stealth Visibility Eye & Watch Bounty pills.
 * Appears whenever the player is actively sneaking or carries an active bounty.
 */
@Composable
fun StealthAndBountyStatusStrip(
    isSneaking: Boolean,
    stealthVisibility: Double,
    stealthEyeState: StealthEyeState,
    stealthSmokeTimerSec: Double,
    subterfugeLevel: Double,
    bountyGold: Int,
    crimeHeat: Double,
    stolenItemCount: Int,
) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current

    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isSneaking) {
            val eyeColor = when (stealthEyeState) {
                StealthEyeState.HIDDEN -> Color(0xFF818CF8)
                StealthEyeState.SUSPICIOUS -> Color(0xFFFBBF24)
                StealthEyeState.SPOTTED -> Color(0xFFF87171)
            }
            val eyeLabel = when {
                stealthSmokeTimerSec > 0.0 -> "SMOKE ${ceil(stealthSmokeTimerSec).toInt()}s"
                stealthEyeState == StealthEyeState.HIDDEN -> "HIDDEN"
                stealthEyeState == StealthEyeState.SUSPICIOUS -> "SUSPICIOUS"
                else -> "SPOTTED"
            }
            val visPct = stealthVisibility.roundToInt().coerceIn(0, 100)
            val ambushMult = computeAmbushMultiplier(subterfugeLevel, fromBehind = true)
            Surface(
                modifier = Modifier
                    .testTag("hud_stealth_eye_pill")
                    .clickable {
                        inspector.show(
                            buildGenericInfoDetail(
                                title = "Shadow Stealth · $eyeLabel",
                                subtitle = "Subterfuge Lv.${subterfugeLevel.toInt()} · Visibility $visPct%",
                                accentHex = when (stealthEyeState) {
                                    StealthEyeState.HIDDEN -> "#818CF8"
                                    StealthEyeState.SUSPICIOUS -> "#FBBF24"
                                    StealthEyeState.SPOTTED -> "#F87171"
                                },
                                monogram = "◈",
                                badges = listOf(
                                    DetailBadge("Visibility $visPct%", "#818CF8"),
                                    DetailBadge("Ambush ${String.format("%.2fx", ambushMult)}", "#FBBF24"),
                                ),
                                paragraphs = listOf(
                                    "While HIDDEN (visibility below 35%), enemies detect you at a much shorter range and your opening melee or bow strike deals a guaranteed Ambush Crit.",
                                    "Dusk/Night, Shadow-weave armor, and positioning behind a target drastically lower detection. Heavy iron/steel plate creates footsteps noise unless silenced at Subterfuge Lv.90.",
                                ),
                                sections = listOf(
                                    DetailSection(
                                        heading = "Subterfuge Milestones",
                                        rows = SUBTERFUGE_ABILITY_UNLOCKS.map { u ->
                                            val unlocked = subterfugeLevel >= u.minSkill
                                            DetailRow(
                                                label = "Lv.${u.minSkill} ${u.name}",
                                                value = u.summary,
                                                tone = if (unlocked) DetailTone.POSITIVE else DetailTone.NEUTRAL,
                                            )
                                        },
                                    ),
                                ),
                            ),
                        )
                    },
                shape = RoundedCornerShape(t.radiusMd),
                color = t.bgHud.copy(alpha = 0.90f),
                border = BorderStroke(1.3.dp, eyeColor.copy(alpha = 0.85f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = when (stealthEyeState) {
                            StealthEyeState.HIDDEN -> Icons.Default.VisibilityOff
                            StealthEyeState.SUSPICIOUS -> Icons.Default.RemoveRedEye
                            StealthEyeState.SPOTTED -> Icons.Default.Warning
                        },
                        contentDescription = "Stealth state $eyeLabel",
                        tint = eyeColor,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = eyeLabel,
                        color = eyeColor,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                    )
                    Box(
                        modifier = Modifier
                            .width(42.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color(0xFF0F172A)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth((visPct / 100f).coerceIn(0.05f, 1f))
                                .background(eyeColor),
                        )
                    }
                }
            }
        }

        if (bountyGold > 0) {
            val heatPct = crimeHeat.roundToInt().coerceIn(0, 100)
            Surface(
                modifier = Modifier
                    .testTag("hud_bounty_pill")
                    .clickable {
                        inspector.show(
                            buildGenericInfoDetail(
                                title = "Valenford Watch Bounty",
                                subtitle = "${bountyGold}g Owed · Crime Heat $heatPct%",
                                accentHex = "#EF4444",
                                monogram = "⚖",
                                badges = buildList {
                                    add(DetailBadge("Bounty ${bountyGold}g", "#EF4444"))
                                    if (stolenItemCount > 0) add(DetailBadge("$stolenItemCount Stolen Goods", "#FB923C"))
                                },
                                paragraphs = listOf(
                                    "Valenford Watch Guards will confront you on sight if you walk openly in front of them while wanted. Sneaking past guards avoids confrontation!",
                                    "Pay restitution to Watchman Merrick, Mayor Aldric, or Captain Lyra—or visit a Black-Market Fence (Vex behind the Hearthstone Tavern or Mirek at Smuggler's Cove) to bribe Watch clerks at a discount without losing your stolen loot.",
                                ),
                                sections = listOf(
                                    DetailSection(
                                        heading = "Clearing Your Record",
                                        rows = listOf(
                                            DetailRow("Watch Arrest", "Pays ${bountyGold}g + confiscates STOLEN items in Pack", DetailTone.DANGER),
                                            DetailRow("Forged Watch Writ", "Clears up to 250g bounty immediately (keeps stolen loot)", DetailTone.ACCENT),
                                            DetailRow("Fence Watch Bribe", "Cheaper off-the-books payoff (keeps all stolen loot)", DetailTone.GOLD),
                                        ),
                                    ),
                                ),
                            ),
                        )
                    },
                shape = RoundedCornerShape(t.radiusMd),
                color = Color(0xFF2B1115).copy(alpha = 0.92f),
                border = BorderStroke(1.3.dp, RpgColors.HpBright.copy(alpha = 0.85f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Gavel,
                        contentDescription = "Active Bounty",
                        tint = RpgColors.HpBright,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "Bounty ${bountyGold}g",
                        color = Color(0xFFFCA5A5),
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                    )
                    if (stolenItemCount > 0) {
                        Text(
                            text = "· $stolenItemCount Hot",
                            color = RpgColors.Orange,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 10.sp,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Interactive Cutpurse Timing Minigame overlay for rich/high-value pickpocket targets.
 */
@Composable
fun CutpurseTimingOverlay(
    session: PickpocketSessionState,
    onStrike: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onCancel() }
    val t = LocalUiTokens.current
    val inSweetSpot = session.cursorPos in session.sweetStart..session.sweetEnd
    val inJackpot = session.cursorPos in session.jackpotStart..session.jackpotEnd

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 420.dp)
            .testTag("cutpurse_timing_overlay"),
        shape = RoundedCornerShape(t.radiusLg),
        color = t.modalBg.copy(alpha = 0.96f),
        border = BorderStroke(1.6.dp, if (inJackpot) RpgColors.Gold else Color(0xFF818CF8)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Cutpurse Lift · ${session.targetName}",
                        color = RpgColors.Gold,
                        fontFamily = t.displayFontFamily(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = session.statusNote,
                        color = t.textSecondary,
                        fontFamily = JakartaFamily,
                        fontSize = 11.sp,
                    )
                }
                RpgChipBadge(
                    text = if (session.witnessRiskCount > 0) "${session.witnessRiskCount} Nearby" else "Clear",
                    color = if (session.witnessRiskCount > 0) RpgColors.HpBright else RpgColors.EmeraldLight,
                )
            }

            // Animated Timing Gauge Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF0E1118)),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    // Base dark track
                    drawRoundRect(
                        color = Color(0xFF1E2433),
                        topLeft = Offset(0f, 6f),
                        size = Size(w, h - 12f),
                        cornerRadius = CornerRadius(6f, 6f),
                    )
                    // Emerald Sweet Spot zone
                    val sL = session.sweetStart.toFloat().coerceIn(0f, 1f) * w
                    val sR = session.sweetEnd.toFloat().coerceIn(0f, 1f) * w
                    drawRoundRect(
                        color = Color(0xFF10B981).copy(alpha = 0.65f),
                        topLeft = Offset(sL, 5f),
                        size = Size((sR - sL).coerceAtLeast(4f), h - 10f),
                        cornerRadius = CornerRadius(4f, 4f),
                    )
                    // Gold Jackpot inner core
                    val jL = session.jackpotStart.toFloat().coerceIn(0f, 1f) * w
                    val jR = session.jackpotEnd.toFloat().coerceIn(0f, 1f) * w
                    drawRoundRect(
                        color = Color(0xFFFBBF24).copy(alpha = 0.90f),
                        topLeft = Offset(jL, 4f),
                        size = Size((jR - jL).coerceAtLeast(4f), h - 8f),
                        cornerRadius = CornerRadius(3f, 3f),
                    )
                    // Sweeping needle marker
                    val nx = session.cursorPos.toFloat().coerceIn(0f, 1f) * w
                    drawRoundRect(
                        color = if (inJackpot) Color(0xFFFEF08A) else if (inSweetSpot) Color(0xFFA7F3D0) else Color(0xFFF8FAFC),
                        topLeft = Offset((nx - 3.5f).coerceIn(0f, w - 7f), 1f),
                        size = Size(7f, h - 2f),
                        cornerRadius = CornerRadius(3f, 3f),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RpgOutlineButton(
                    text = "Back Off",
                    compact = false,
                    onClick = onCancel,
                    modifier = Modifier
                        .weight(0.42f)
                        .heightIn(min = 48.dp)
                        .testTag("cutpurse_cancel_button"),
                )
                Button(
                    onClick = onStrike,
                    shape = RoundedCornerShape(t.radiusMd),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (inJackpot) RpgColors.Gold else if (inSweetSpot) RpgColors.Emerald else Color(0xFF6366F1),
                        contentColor = if (inJackpot) Color(0xFF1C1408) else Color.White,
                    ),
                    modifier = Modifier
                        .weight(0.58f)
                        .heightIn(min = 48.dp)
                        .testTag("cutpurse_strike_button"),
                ) {
                    Icon(Icons.Default.PanTool, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (inJackpot) "JACKPOT LIFT!" else "Lift Pouch",
                        fontFamily = JakartaFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    )
                }
            }
        }
    }
}

/**
 * Valenford Watch Guard confrontation overlay when caught openly with an active bounty.
 */
@Composable
fun WatchConfrontationOverlay(
    confrontation: WatchConfrontationState,
    playerGold: Int,
    stolenItemCount: Int,
    forgedWritCount: Int,
    smokePelletCount: Int,
    onPayAndSurrender: () -> Unit,
    onUseForgedWrit: () -> Unit,
    onSmokeVanish: () -> Unit,
    onFlee: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onFlee() }
    val t = LocalUiTokens.current
    val canAfford = playerGold >= confrontation.bountyGold

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 440.dp)
            .testTag("watch_confrontation_overlay"),
        shape = RoundedCornerShape(t.radiusLg),
        color = t.modalBg.copy(alpha = 0.97f),
        border = BorderStroke(1.8.dp, RpgColors.HpBright),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Gavel,
                    contentDescription = "Valenford Watch Arrest",
                    tint = RpgColors.HpBright,
                    modifier = Modifier.size(22.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${confrontation.guardName} · Halt by Order of the Watch!",
                        color = Color(0xFFFCA5A5),
                        fontFamily = t.displayFontFamily(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                    )
                    Text(
                        text = "Bounty Owed: ${confrontation.bountyGold}g · Your Gold: ${playerGold}g" +
                            if (stolenItemCount > 0) " · $stolenItemCount STOLEN item(s) at risk" else "",
                        color = t.textSecondary,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.sp,
                    )
                }
            }

            Text(
                text = "Settle your bounty now (surrendering any stolen goods in your Pack), present a Forged Watch Writ, vanish in a Shadow Smoke cloud, or bolt!",
                color = t.textPrimary,
                fontFamily = JakartaFamily,
                fontSize = 12.sp,
                lineHeight = 17.sp,
            )

            // Primary Resolution Row
            Button(
                onClick = onPayAndSurrender,
                enabled = canAfford,
                shape = RoundedCornerShape(t.radiusMd),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RpgColors.Gold,
                    contentColor = Color(0xFF1C1408),
                    disabledContainerColor = Color(0xFF2B2620),
                    disabledContentColor = Color(0xFF8C7E6A),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("watch_pay_button"),
            ) {
                Text(
                    text = if (canAfford) {
                        if (stolenItemCount > 0) "Pay ${confrontation.bountyGold}g & Surrender $stolenItemCount Stolen"
                        else "Pay ${confrontation.bountyGold}g Watch Fine"
                    } else {
                        "Need ${confrontation.bountyGold}g to Pay Fine"
                    },
                    fontFamily = JakartaFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                )
            }

            if (forgedWritCount > 0) {
                Button(
                    onClick = onUseForgedWrit,
                    shape = RoundedCornerShape(t.radiusMd),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4F46E5),
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("watch_writ_button"),
                ) {
                    Text(
                        text = "Present Forged Watch Writ ($forgedWritCount left · Keep Stolen Goods)",
                        fontFamily = JakartaFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (smokePelletCount > 0) {
                    Button(
                        onClick = onSmokeVanish,
                        shape = RoundedCornerShape(t.radiusMd),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF312E81),
                            contentColor = Color(0xFFE0E7FF),
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("watch_smoke_button"),
                    ) {
                        Text(
                            text = "Smoke Vanish ($smokePelletCount)",
                            fontFamily = JakartaFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                        )
                    }
                }
                RpgOutlineButton(
                    text = "Flee Watch (+Heat)",
                    compact = false,
                    textColor = RpgColors.HpBright,
                    borderColor = RpgColors.HpBright.copy(alpha = 0.7f),
                    onClick = onFlee,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("watch_flee_button"),
                )
            }
        }
    }
}
