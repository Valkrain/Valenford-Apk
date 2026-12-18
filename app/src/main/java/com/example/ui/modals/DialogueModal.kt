package com.example.ui.modals

import androidx.activity.compose.BackHandler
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
import com.example.game.engine.biomeName
import com.example.game.engine.getDayPhaseInfo
import com.example.game.model.DialogueChoice
import com.example.game.model.DialogueContext
import com.example.ui.canvas.PaperdollCanvas
import com.example.ui.inspector.*
import com.example.ui.theme.*

@Composable
fun DialogueModal(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
    onClose: () -> Unit,
) {
    BackHandler { onClose() }
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    val npc = uiState.activeDialogueNpc ?: return
    val session = viewModel.session
    val player = session.player

    val npcDef = remember(npc.id) { WorldRegistry.npc(npc.id) }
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
                weather = uiState.weather,
                readLoreBooks = player.readLoreBooks,
                defeatedElites = player.defeatedElites,
                attunedWaystones = player.attunedWaystones,
                discoveredStructures = player.discoveredStructures,
                companionCount = player.companions.size,
                fishSpeciesCount = player.fishingStats.species.size,
                season = getSeasonForDay(uiState.dayCount),
                arenaBestWaveTier = player.arenaBestWaveTier,
                homesteadTier = player.homesteadTier,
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
        RpgModalFrame(
            modifier = Modifier.fillMaxWidth().widthIn(max = 620.dp).heightIn(max = 620.dp),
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
                            text = t.formatTitle(node.speaker.ifBlank { npcDef?.name ?: npc.name }),
                            color = t.textTitle,
                            fontFamily = t.displayFontFamily(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                        )
                        if (npcDef != null || profile != null) {
                            val title = npcDef?.title ?: profile?.title.orEmpty()
                            val faction = npcDef?.faction ?: profile?.faction.orEmpty()
                            val mannerism = npcDef?.mannerism ?: profile?.mannerism.orEmpty()
                            Text(
                                text = "$title · $faction",
                                color = t.accentText,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.5.sp,
                            )
                            Text(
                                text = mannerism,
                                color = t.textMuted,
                                fontStyle = FontStyle.Italic,
                                fontSize = 11.sp,
                            )
                        } else if (npc.id.startsWith("__lore_shrine_")) {
                            Text(
                                text = "Ancient Lore Shrine · ${biomeName(npc.zoneId)}",
                                color = t.accentText,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.5.sp,
                            )
                        }
                    }
                    InspectInfoButton(
                        onClick = {
                            val civic = getCivicReputationPerks(player.reputation)
                            val servicesList = buildList {
                                if (npc.opensForge) add("Forge & Repair Anvil")
                                if (npc.opensMarket != null) add("Merchant Goods (${npc.opensMarket.wire})")
                                if (npc.role == com.example.game.model.NpcRole.INNKEEPER) add("Rooms, Hearth & Crown & Bones")
                                if (npc.role == com.example.game.model.NpcRole.MINSTREL) add("Hearthside Ballads & Crown & Bones")
                                if (npc.role == com.example.game.model.NpcRole.GUARD) add("Town Watch & Fine Restitution")
                            }.ifEmpty { listOf("Counsel, Rumors & Realm Guidance") }
                            inspector.show(
                                buildGenericInfoDetail(
                                    title = npc.name,
                                    subtitle = profile?.let { "${it.title} · ${it.faction}" } ?: "${npc.role.wire} · ${biomeName(npc.zoneId)}",
                                    accentHex = "#E5B94C",
                                    monogram = npc.name.take(1).uppercase(),
                                    badges = buildList {
                                        add(DetailBadge(biomeName(npc.zoneId), "#38BDF8"))
                                        civic.civicTitle?.let { add(DetailBadge(it, "#34D399")) }
                                    },
                                    paragraphs = listOfNotNull(
                                        profile?.dispositionNote,
                                        profile?.mannerism,
                                    ).ifEmpty { listOf("Resident of ${biomeName(npc.zoneId)}.") },
                                    sections = listOf(
                                        DetailSection(
                                            heading = "Dossier & Services",
                                            rows = listOf(
                                                DetailRow("Role", npc.role.wire, DetailTone.ACCENT),
                                                DetailRow("Services", servicesList.joinToString(", "), DetailTone.GOLD),
                                                DetailRow("Schedule", if (npc.nightInteriorId != null) "Active by Day · Tavern/Indoors at Night" else if (npc.nightPatrolWaypoints.isNotEmpty()) "Day Gate Watch · Night Lantern Patrol" else if (npc.interiorId != null) "Sheltered Indoors" else "Roaming Post", DetailTone.NEUTRAL),
                                            ),
                                        ),
                                    ),
                                ),
                            )
                        },
                        contentDescription = "Inspect NPC dossier",
                        modifier = Modifier.testTag("dialogue_npc_info_button"),
                    )
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.size(48.dp).testTag("dialogue_close_button"),
                    ) {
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
                        val goldCost = choice.effect?.takeGold
                        val goldOk = goldCost?.let { player.gold >= it } ?: true
                        val canPick = skillOk && itemOk && goldOk
                        val gateNote = buildList {
                            choice.requiresSkill?.let { req ->
                                add("${getSkillDisplayName(req.skill)} ${req.min.toInt()}+")
                            }
                            choice.requiresItem?.let { req ->
                                add("${req.quantity}x ${getItemDisplayName(req.templateId)}")
                            }
                            goldCost?.let { cost ->
                                if (cost > 0) add("${cost}g")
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

                    // Arcane Mentorship & Hidden Spell Rumors
                    val isLoreShrine = npc.id.startsWith("__lore_shrine_")
                    val canShareArcaneRumor = !isLoreShrine && npc.role in setOf(
                        com.example.game.model.NpcRole.ALCHEMIST,
                        com.example.game.model.NpcRole.HEALER,
                        com.example.game.model.NpcRole.SCHOLAR,
                        com.example.game.model.NpcRole.HERMIT,
                        com.example.game.model.NpcRole.RANGER,
                        com.example.game.model.NpcRole.SCOUT,
                        com.example.game.model.NpcRole.MERCHANT,
                        com.example.game.model.NpcRole.HERALD,
                        com.example.game.model.NpcRole.INNKEEPER,
                        com.example.game.model.NpcRole.ANGLER,
                        com.example.game.model.NpcRole.MINSTREL,
                    )
                    val secretLessons = if (isLoreShrine) emptyList() else SECRET_TUTOR_SPELLS.filter { spec ->
                        npc.role in spec.allowedRoles && spec.spellId !in uiState.knownSpells
                    }
                    if (canShareArcaneRumor || secretLessons.isNotEmpty()) {
                        item {
                            HorizontalDivider(
                                color = t.accentBorder.copy(alpha = 0.35f),
                                modifier = Modifier.padding(vertical = 4.dp),
                            )
                            Text(
                                text = "ARCANE SECRETS & RUMORS",
                                color = Color(0xFFC084FC),
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                            )
                        }
                        if (canShareArcaneRumor) {
                            item {
                                RpgOutlineButton(
                                    text = "Ask about Hidden Spells & Arcane Rumors",
                                    onClick = { viewModel.askNpcArcaneRumor(npc) },
                                    modifier = Modifier.fillMaxWidth().testTag("dialogue_ask_arcane_rumor"),
                                )
                            }
                        }
                        itemsIndexed(secretLessons) { sIdx, spec ->
                            val sp = SPELL_MAP[spec.spellId]
                            val magery = (player.skills[com.example.game.model.SkillId.MAGERY] ?: 0.0).toInt()
                            val ready = magery >= spec.minMagery.toInt() && player.fame >= spec.minFame && player.gold >= spec.goldCost
                            val reqNote = buildList {
                                if (magery < spec.minMagery.toInt()) add("Magery ${spec.minMagery.toInt()}+")
                                if (player.fame < spec.minFame) add("Fame ${spec.minFame}+")
                                add("${spec.goldCost}g")
                            }.joinToString(" · ")
                            RpgOutlineButton(
                                text = if (sp != null) "Secret Tutelage: ${sp.name} ($reqNote)" else "Secret Art ($reqNote)",
                                enabled = ready,
                                selected = ready,
                                onClick = { viewModel.learnSecretTutorSpell(npc, spec.spellId) },
                                modifier = Modifier.fillMaxWidth().testTag("dialogue_secret_spell_$sIdx"),
                            )
                        }
                    }
                }
            }
        }
    }
}
