package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.inspector.*
import com.example.ui.theme.*

data class TutorialStepSpec(
    val title: String,
    val icon: ImageVector,
    val body: String,
    val tip: String,
)

val BEGINNER_TUTORIAL_STEPS: List<TutorialStepSpec> = listOf(
    TutorialStepSpec(
        title = "1. Movement & Camera",
        icon = Icons.Default.Explore,
        body = "Use the bottom-left thumbstick or tap anywhere on the ground to walk around Valenford.",
        tip = "Pinch the map to zoom, or expand Map & Cam to rotate the camera.",
    ),
    TutorialStepSpec(
        title = "2. Resource Gathering",
        icon = Icons.Default.Forest,
        body = "Walk up to trees, ore veins, herbs, or fishing water and tap the action button above your controls (or tap the resource directly).",
        tip = "Use gathered ore, timber, and herbs at the Forge or Field Craft menu.",
    ),
    TutorialStepSpec(
        title = "3. Combat & Survival",
        icon = Icons.Default.Shield,
        body = "Hold Strike to attack, tap Power or Cast for special skills and spells, and hold Block or tap Dodge to avoid hits.",
        tip = "Tap Belt for quick potions and weapon swaps, or expand Vitals to eat, drink, and rest.",
    ),
    TutorialStepSpec(
        title = "4. Quests & Discovery",
        icon = Icons.Default.Assignment,
        body = "Walk near townsfolk and tap Talk to learn rumors, uncover lore, and accept quests. Visit a Bounty Board for guild contracts.",
        tip = "Your Quests and Lore journal fills in only as you discover people, places, and stories.",
    ),
)

@Composable
fun BeginnerTutorialPanelContent(
    stepIndex: Int,
    onPrevStep: () -> Unit,
    onNextStep: () -> Unit,
    onHideTutorial: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    val safeIdx = stepIndex.coerceIn(0, BEGINNER_TUTORIAL_STEPS.lastIndex)
    val step = BEGINNER_TUTORIAL_STEPS[safeIdx]
    val isLast = safeIdx == BEGINNER_TUTORIAL_STEPS.lastIndex

    fun openTutorialGuide() {
        inspector.show(
            buildGenericInfoDetail(
                title = "Adventurer's Beginner Guide",
                subtitle = "Step ${safeIdx + 1} of ${BEGINNER_TUTORIAL_STEPS.size} · ${step.title}",
                accentHex = "#E5B94C",
                monogram = "?",
                paragraphs = listOf(step.body),
                sections = listOf(
                    DetailSection(
                        heading = "All Guide Chapters",
                        rows = BEGINNER_TUTORIAL_STEPS.map { s ->
                            DetailRow(s.title, "${s.body} Tip: ${s.tip}", if (s == step) DetailTone.GOLD else DetailTone.NEUTRAL)
                        },
                    ),
                ),
                tipOrLore = step.tip,
            ),
        )
    }

    Column(
        modifier = modifier
            .width(268.dp)
            .testTag("beginner_tutorial_panel"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = step.icon,
                contentDescription = step.title,
                tint = RpgColors.Gold,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = step.title,
                color = t.textTitle,
                fontFamily = JakartaFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "${safeIdx + 1}/${BEGINNER_TUTORIAL_STEPS.size}",
                color = t.textMuted,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.5.sp,
            )
            InspectInfoButton(
                onClick = { openTutorialGuide() },
                contentDescription = "Read full Beginner Guide",
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { openTutorialGuide() },
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = step.body,
                color = t.textPrimary,
                fontFamily = JakartaFamily,
                fontSize = 13.sp,
                lineHeight = 18.sp,
            )

            Text(
                text = step.tip,
                color = t.accentText,
                fontFamily = JakartaFamily,
                fontSize = 12.sp,
                lineHeight = 16.sp,
            )
        }

        // Step progress dots
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BEGINNER_TUTORIAL_STEPS.indices.forEach { idx ->
                Box(
                    modifier = Modifier
                        .size(if (idx == safeIdx) 9.dp else 7.dp)
                        .clip(CircleShape)
                        .background(if (idx == safeIdx) RpgColors.Gold else t.borderStrong),
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RpgOutlineButton(
                text = "Hide",
                compact = true,
                onClick = onHideTutorial,
                modifier = Modifier.testTag("tutorial_hide_button"),
            )
            if (safeIdx > 0) {
                RpgOutlineButton(
                    text = "Back",
                    compact = true,
                    onClick = onPrevStep,
                    modifier = Modifier.weight(1f).testTag("tutorial_prev_button"),
                )
            }
            RpgPrimaryButton(
                text = if (isLast) "Finish" else "Next",
                compact = true,
                onClick = if (isLast) onHideTutorial else onNextStep,
                modifier = Modifier.weight(1f).testTag("tutorial_next_button"),
            )
        }
    }
}
