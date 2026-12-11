package com.example.ui.modals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.ActiveModal
import com.example.game.GameUiSnapshot
import com.example.game.GameViewModel
import com.example.game.data.*
import com.example.game.engine.getDayPhaseInfo
import com.example.game.model.DialogueChoice
import com.example.game.model.DialogueContext
import com.example.ui.canvas.PaperdollCanvas
import com.example.ui.theme.*

@Composable
fun DialogueModal(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
    onClose: () -> Unit,
) {
    val t = LocalUiTokens.current
    val npc = uiState.activeDialogueNpc ?: return
    val session = viewModel.session
    val player = session.player

    val profile = remember(npc.id) { getNpcProfile(npc) }
    val renderSpec = remember(npc.id) { getNpcRenderSpec(npc) }
    val dayPhase = getDayPhaseInfo(uiState.timeOfDay).phase
    val tree = remember(npc.id, uiState.revision, uiState.dialogueNodeId) {
        getDialogueTree(
            npcId = npc.id,
            quests = session.quests,
            skills = player.skills,
            ctx = DialogueContext(
                appearance = player.appearance,
                reputation = player.reputation,
                fame = player.fame,
                dayPhase = dayPhase,
                knownRumors = player.knownRumors,
            ),
        )
    }
    val node = tree[uiState.dialogueNodeId] ?: tree["root"] ?: return

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.68f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().widthIn(max = 620.dp).heightIn(max = 620.dp),
            shape = RoundedCornerShape(t.radiusLg),
            color = t.modalBg,
            border = BorderStroke(1.5.dp, t.accentBorder),
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // NPC Portrait + Identity Header
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(t.radiusMd))
                            .background(t.bgCanvas)
                            .border(1.5.dp, t.accentBorder, RoundedCornerShape(t.radiusMd)),
                        contentAlignment = Alignment.Center,
                    ) {
                        PaperdollCanvas(
                            appearance = renderSpec.appearance,
                            equipment = renderSpec.equipment,
                            modifier = Modifier.size(68.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = t.formatTitle(node.speaker.ifBlank { npc.name }),
                            color = t.textTitle,
                            fontFamily = t.displayFontFamily(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                        )
                        if (profile != null) {
                            Text(
                                text = "${profile.title} · ${profile.faction}",
                                color = t.accentText,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.5.sp,
                            )
                            Text(
                                text = profile.mannerism,
                                color = t.textMuted,
                                fontStyle = FontStyle.Italic,
                                fontSize = 11.sp,
                            )
                        }
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("dialogue_close_button")) {
                        Icon(Icons.Default.Close, contentDescription = "Close Dialogue", tint = t.textSecondary)
                    }
                }

                // Quick Service Shortcuts (Forge / Trade)
                if (npc.opensForge || npc.opensMarket != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (npc.opensForge) {
                            RpgPrimaryButton(
                                text = "Open Forge",
                                compact = true,
                                onClick = { viewModel.openModal(ActiveModal.FORGE) },
                                modifier = Modifier.testTag("dialogue_open_forge"),
                            )
                        }
                        if (npc.opensMarket != null) {
                            RpgPrimaryButton(
                                text = "Trade Goods",
                                compact = true,
                                onClick = {
                                    viewModel.selectDialogueChoice(
                                        DialogueChoice(label = "Trade", nextNodeId = "__OPEN_MARKET__")
                                    )
                                },
                                modifier = Modifier.testTag("dialogue_open_market"),
                            )
                        }
                    }
                }

                // Speech Body
                RpgPanelCard(elevated = true) {
                    Text(
                        text = node.text,
                        color = t.textPrimary,
                        fontFamily = JakartaFamily,
                        fontSize = 13.5.sp,
                        lineHeight = 20.sp,
                    )
                }

                // Branching Dialogue Choices
                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    itemsIndexed(node.choices) { idx, choice ->
                        val skillOk = choice.requiresSkill?.let { req ->
                            (player.skills[req.skill] ?: 0.0) >= req.min
                        } ?: true
                        val itemOk = choice.requiresItem?.let { req ->
                            player.inventory.filter { it.templateId == req.templateId }.sumOf { it.quantity } >= req.quantity
                        } ?: true
                        val canPick = skillOk && itemOk
                        val gateNote = buildList {
                            choice.requiresSkill?.let { req ->
                                add("${getSkillDisplayName(req.skill)} ${req.min.toInt()}+")
                            }
                            choice.requiresItem?.let { req ->
                                add("${req.quantity}x ${getItemDisplayName(req.templateId)}")
                            }
                        }.joinToString(" · ")

                        RpgOutlineButton(
                            text = if (gateNote.isNotEmpty() && !canPick) "${choice.label} [Need: $gateNote]" else choice.label,
                            enabled = canPick,
                            selected = idx == 0 && canPick,
                            onClick = { viewModel.selectDialogueChoice(choice) },
                            modifier = Modifier.fillMaxWidth().testTag("dialogue_choice_$idx"),
                        )
                    }
                }
            }
        }
    }
}
