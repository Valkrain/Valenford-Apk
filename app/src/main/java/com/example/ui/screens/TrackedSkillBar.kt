package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.data.SKILLS
import com.example.game.data.getSkillDisplayName
import com.example.game.data.getSkillRankInfo
import com.example.game.model.SkillId
import com.example.ui.theme.*
import kotlin.math.floor

@Composable
fun TrackedSkillBar(
    trackedSkill: SkillId,
    skills: Map<SkillId, Double>,
    onSelectSkill: (SkillId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val t = LocalUiTokens.current
    var collapsed by remember { mutableStateOf(false) }
    var menuExpanded by remember { mutableStateOf(false) }

    val level = skills[trackedSkill] ?: 0.0
    val rank = getSkillRankInfo(level)
    val fracToNextWhole = (level - floor(level)).toFloat().coerceIn(0f, 1f)
    val idx = SKILLS.indexOfFirst { it.id == trackedSkill }.coerceAtLeast(0)

    if (collapsed) {
        Row(
            modifier = modifier
                .clip(RoundedCornerShape(t.radiusMd))
                .background(t.bgHud)
                .border(1.dp, t.borderDefault, RoundedCornerShape(t.radiusMd))
                .clickable { collapsed = false }
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .testTag("tracked_skill_expand"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "${getSkillDisplayName(trackedSkill)} ${String.format("%.1f", level)}",
                style = MaterialTheme.typography.labelSmall,
                color = t.accentText,
            )
            Icon(Icons.Default.ExpandLess, contentDescription = "Expand Skill Bar", tint = t.textMuted, modifier = Modifier.size(16.dp))
        }
        return
    }

    Box(modifier = modifier) {
        Column(
            modifier = Modifier
                .widthIn(min = 190.dp, max = 260.dp)
                .clip(RoundedCornerShape(t.radiusMd))
                .background(t.bgHud)
                .border(1.dp, t.borderDefault, RoundedCornerShape(t.radiusMd))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = {
                        val prev = (idx - 1 + SKILLS.size) % SKILLS.size
                        onSelectSkill(SKILLS[prev].id)
                    },
                    modifier = Modifier.size(28.dp).testTag("tracked_skill_prev"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous Skill", tint = t.textMuted, modifier = Modifier.size(16.dp))
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { menuExpanded = true }
                        .padding(horizontal = 4.dp)
                        .testTag("tracked_skill_picker"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = getSkillDisplayName(trackedSkill),
                            style = MaterialTheme.typography.labelMedium,
                            color = t.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = String.format("%.1f", level),
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            color = t.accentText,
                        )
                    }
                    Text(
                        text = rank.current.title,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = t.textMuted,
                    )
                }

                IconButton(
                    onClick = {
                        val next = (idx + 1) % SKILLS.size
                        onSelectSkill(SKILLS[next].id)
                    },
                    modifier = Modifier.size(28.dp).testTag("tracked_skill_next"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next Skill", tint = t.textMuted, modifier = Modifier.size(16.dp))
                }

                IconButton(
                    onClick = { collapsed = true },
                    modifier = Modifier.size(26.dp).testTag("tracked_skill_collapse"),
                ) {
                    Icon(Icons.Default.ExpandMore, contentDescription = "Collapse Skill Bar", tint = t.textDim, modifier = Modifier.size(15.dp))
                }
            }

            RpgProgressBar(
                progress = if (level >= 100.0) 1f else fracToNextWhole,
                color = t.accent,
                height = 5.dp,
            )
        }

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            modifier = Modifier.background(t.bgFrame).heightIn(max = 320.dp),
        ) {
            SKILLS.forEach { sk ->
                val lv = skills[sk.id] ?: 0.0
                DropdownMenuItem(
                    text = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(sk.name, color = if (sk.id == trackedSkill) t.accentText else t.textPrimary, fontSize = 12.sp)
                            Spacer(Modifier.width(14.dp))
                            Text(String.format("%.1f", lv), fontFamily = JetBrainsMonoFamily, color = t.textMuted, fontSize = 11.sp)
                        }
                    },
                    onClick = {
                        menuExpanded = false
                        onSelectSkill(sk.id)
                    },
                )
            }
        }
    }
}
