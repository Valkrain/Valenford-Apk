package com.example.ui.modals

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.game.data.OPENING_VALENFORD_INTRO
import com.example.game.data.getOriginStoryBlurb
import com.example.game.model.CharacterAppearance
import com.example.ui.theme.*

@Composable
fun StoryIntroModal(
    appearance: CharacterAppearance,
    onEnterWorld: () -> Unit,
    onOpenChronicle: () -> Unit,
) {
    val t = LocalUiTokens.current
    val blurb = remember(appearance) { getOriginStoryBlurb(appearance) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(t.bgCanvas.copy(alpha = 0.82f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .rpgThemedSurface(
                    tokens = t,
                    baseColor = t.modalBg,
                    borderColor = t.accentBorder,
                    kind = ThemedSurfaceKind.MODAL,
                    cornerRadius = t.radiusLg,
                    borderWidth = 1.5.dp,
                    accented = true,
                )
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                RpgChipBadge("VALENFORD CHRONICLE", color = t.accentText)
                RpgChipBadge(blurb.origin.uppercase(), color = RpgColors.Gold)
            }

            Text(
                text = t.formatTitle(OPENING_VALENFORD_INTRO.heading),
                style = MaterialTheme.typography.headlineSmall,
                color = t.textTitle,
            )

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OPENING_VALENFORD_INTRO.paragraphs.forEach { para ->
                    Text(
                        text = para,
                        style = MaterialTheme.typography.bodyMedium,
                        color = t.textSecondary,
                    )
                }

                RpgPanelCard(modifier = Modifier.fillMaxWidth(), accentBorder = true, elevated = true) {
                    Text(
                        text = "${appearance.name} · ${blurb.hookTitle}",
                        style = MaterialTheme.typography.titleSmall,
                        color = t.accentText,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = blurb.arrivalReason,
                        style = MaterialTheme.typography.bodySmall,
                        color = t.textPrimary,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "First Lead: ${blurb.firstLead}",
                        style = MaterialTheme.typography.labelMedium,
                        color = RpgColors.Gold,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                RpgOutlineButton(
                    text = "Open Chronicle",
                    onClick = onOpenChronicle,
                    modifier = Modifier.weight(1f).testTag("intro_open_chronicle_button"),
                    leadingIcon = { Icon(Icons.Default.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp)) },
                )
                RpgPrimaryButton(
                    text = "Enter Valenford",
                    onClick = onEnterWorld,
                    modifier = Modifier.weight(1f).testTag("intro_enter_world_button"),
                    leadingIcon = { Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp)) },
                )
            }
        }
    }
}
