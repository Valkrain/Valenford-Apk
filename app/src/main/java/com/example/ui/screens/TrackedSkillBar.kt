package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.data.SKILLS
import com.example.game.data.getSkillDisplayName
import com.example.game.data.getSkillRankInfo
import com.example.game.model.SkillId
import com.example.ui.inspector.*
import com.example.ui.theme.*
import kotlin.math.floor

@Composable
fun TrackedSkillPanelContent(
    trackedSkill: SkillId,
    trackedLevel: Double,
    skills: Map<SkillId, Double>,
    onSelectSkill: (SkillId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    var menuExpanded by remember { mutableStateOf(false) }

    val level = trackedLevel
    val rank = getSkillRankInfo(level)
    val fracToNextWhole = (level - floor(level)).toFloat().coerceIn(0f, 1f)
    val idx = SKILLS.indexOfFirst { it.id == trackedSkill }.coerceAtLeast(0)
    val skillInfo = SKILLS.getOrNull(idx)

    Box(modifier = modifier.width(232.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                    modifier = Modifier.size(36.dp).testTag("tracked_skill_prev"),
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Previous Skill",
                        tint = t.textPrimary,
                        modifier = Modifier.size(20.dp),
                    )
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
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            Icons.Default.Lock,
                            contentDescription = "Skill tracker pinned",
                            tint = t.accentText.copy(alpha = 0.85f),
                            modifier = Modifier.size(11.dp),
                        )
                        Text(
                            text = getSkillDisplayName(trackedSkill),
                            color = t.textPrimary,
                            fontFamily = JakartaFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = String.format("%.1f", level),
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = t.accentText,
                        )
                    }
                    Text(
                        text = rank.current.title,
                        color = t.textMuted,
                        fontFamily = JakartaFamily,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                    )
                }

                IconButton(
                    onClick = {
                        val next = (idx + 1) % SKILLS.size
                        onSelectSkill(SKILLS[next].id)
                    },
                    modifier = Modifier.size(36.dp).testTag("tracked_skill_next"),
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Next Skill",
                        tint = t.textPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                RpgProgressBar(
                    progress = if (level >= 100.0) 1f else fracToNextWhole,
                    color = t.accent,
                    height = 6.dp,
                    modifier = Modifier.weight(1f),
                )
                if (skillInfo != null) {
                    InspectInfoButton(
                        onClick = {
                            inspector.show(
                                buildSkillDetail(
                                    skill = skillInfo,
                                    level = level,
                                    isTracked = true,
                                ),
                            )
                        },
                        contentDescription = "Inspect ${skillInfo.name} details",
                    )
                }
            }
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
                            Text(
                                text = sk.name,
                                color = if (sk.id == trackedSkill) t.accentText else t.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = if (sk.id == trackedSkill) FontWeight.Bold else FontWeight.Normal,
                            )
                            Spacer(Modifier.width(16.dp))
                            Text(
                                text = String.format("%.1f", lv),
                                fontFamily = JetBrainsMonoFamily,
                                color = t.textMuted,
                                fontSize = 13.sp,
                            )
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
