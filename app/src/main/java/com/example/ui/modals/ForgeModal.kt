package com.example.ui.modals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.ForgeTab
import com.example.game.GameUiSnapshot
import com.example.game.GameViewModel
import com.example.game.data.*
import com.example.game.engine.SMELT_RECIPES
import com.example.game.engine.countFilletableFish
import com.example.game.engine.getAvailableResourceQty
import com.example.game.model.*
import com.example.ui.canvas.ItemSpriteCanvas
import com.example.ui.canvas.MagicItemSpriteCanvas
import com.example.ui.canvas.hasCustomFishingSprite
import com.example.ui.canvas.hasCustomMagicSprite
import com.example.ui.canvas.PaperdollCanvas
import com.example.ui.inspector.*
import com.example.ui.theme.*
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun ForgeModal(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
    onClose: () -> Unit,
) {
    val t = LocalUiTokens.current
    val player = viewModel.session.player
    val nearBank = uiState.proximity.nearAnvilOrBank

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.68f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.fillMaxSize().widthIn(max = 720.dp),
            shape = RoundedCornerShape(t.radiusLg),
            color = t.modalBg,
            border = BorderStroke(1.5.dp, t.accentBorder),
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Header
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = t.formatTitle("Valenford Guild Forge"),
                            color = t.textTitle,
                            fontFamily = t.displayFontFamily(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                        )
                        Text(
                            text = if (nearBank) "Linked to Guild Bank Materials · Gold: ${player.gold}g" else "Field Pack Materials Only · Gold: ${player.gold}g",
                            color = if (nearBank) RpgColors.EmeraldLight else t.textMuted,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 10.5.sp,
                        )
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("forge_close_button")) {
                        Icon(Icons.Default.Close, contentDescription = "Close Forge", tint = t.textSecondary)
                    }
                }

                // 5 Forge Tabs
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ForgeTab.entries.forEach { tab ->
                        RpgTabPill(
                            label = tab.label,
                            selected = uiState.forgeTab == tab,
                            onClick = { viewModel.setForgeTab(tab) },
                            modifier = Modifier.testTag("forge_tab_${tab.name.lowercase()}"),
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (uiState.forgeTab) {
                        ForgeTab.FORGE -> CustomForgeTab(viewModel, uiState, nearBank)
                        ForgeTab.SMELT -> SmeltTab(viewModel, uiState, nearBank)
                        ForgeTab.CRAFT -> FieldCraftTab(viewModel, uiState, nearBank)
                        ForgeTab.REPAIR -> RepairAndSalvageTab(viewModel, uiState)
                        ForgeTab.RUNECRAFT -> RunecraftTab(viewModel, uiState, nearBank)
                        ForgeTab.MASTERWORK -> MasterworkAndArtificeTab(viewModel, uiState, nearBank)
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomForgeTab(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
    nearBank: Boolean,
) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    val player = viewModel.session.player
    val availableBlueprints = remember(uiState.revision, uiState.discoveredBlueprints) {
        getAvailableForgeBlueprints(player)
    }
    val rareBlueprintNames = remember { RARE_DISCOVERY_BLUEPRINTS.map { it.blueprint.name }.toSet() }
    var forgeSubMode by remember { mutableStateOf("custom") } // "custom" | "boss_sets"
    var selectedBpIdx by remember { mutableIntStateOf(2) } // Broadsword default
    val bp = availableBlueprints[selectedBpIdx.coerceIn(availableBlueprints.indices)]
    var selectedMat by remember(bp.archetype, bp.name) { mutableStateOf(bp.allowedMaterials.first()) }
    var selectedStyle by remember { mutableStateOf(VisualStyle.CLASSIC) }
    var selectedTrim by remember { mutableStateOf(TrimStyle.BRASS) }
    var selectedDye by remember { mutableStateOf(DYE_PALETTE.first().hex) }
    var selectedFocus by remember { mutableStateOf(ModularCraftFocus.BALANCED) }
    var customName by remember { mutableStateOf("") }
    var lastForged by remember { mutableStateOf<GameItem?>(null) }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Sub-mode toggle: Custom Forge vs Boss Trophy Legendary Sets
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            RpgTabPill(
                label = "Custom Forge",
                selected = forgeSubMode == "custom",
                onClick = { forgeSubMode = "custom" },
                modifier = Modifier.testTag("forge_submode_custom"),
            )
            val totalTrophies = BOSS_LEGENDARY_SETS.sumOf { getAvailableResourceQty(player, it.trophyId, nearBank) }
            RpgTabPill(
                label = "Boss Sets (${BOSS_LEGENDARY_SETS.size})",
                selected = forgeSubMode == "boss_sets",
                onClick = { forgeSubMode = "boss_sets" },
                badge = if (totalTrophies > 0) "${totalTrophies}★" else null,
                modifier = Modifier.testTag("forge_submode_boss_sets"),
            )
        }

        if (forgeSubMode == "boss_sets") {
            BossSetsForgeView(viewModel, uiState, nearBank)
            return
        }

    val matDef = MATERIALS.getValue(selectedMat)
    val mainResId = MATERIAL_TO_RESOURCE_ID[selectedMat] ?: "copper_ingot"
    val skillLvl = player.skills[bp.craftSkill] ?: 0.0
    val haveMain = getAvailableResourceQty(player, mainResId, nearBank)
    val sec = bp.secondaryRes
    val haveSec = if (sec != null) getAvailableResourceQty(player, sec.first, nearBank) else 999
    val canForge = skillLvl >= matDef.skillRequired && haveMain >= bp.costQty && (sec == null || haveSec >= sec.third)

    val odds = getCraftingMasteryOdds(skillLvl, matDef.skillRequired)
    val ranges = getBlueprintAttributeRanges(bp.archetype, selectedMat, selectedStyle, odds.tierSteps)
    val previewVisuals = ItemVisuals(bp.archetype, selectedMat, selectedStyle, selectedTrim, selectedDye)
    val previewEquipment = remember(uiState.revision, bp, selectedMat, selectedStyle, selectedTrim, selectedDye) {
        player.equipment.toMutableMap().apply {
            put(
                bp.slot,
                GameItem(
                    id = "preview", templateId = "preview", name = bp.name,
                    category = ItemCategory.EQUIPMENT, slot = bp.slot, visuals = previewVisuals,
                ),
            )
        }
    }

    LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Live Preview + Mastery Odds
        item {
            RpgPanelCard(
                modifier = Modifier.clickable {
                    inspector.show(
                        buildForgeBlueprintDetail(
                            bp = bp,
                            selectedMat = selectedMat,
                            player = player,
                            nearBank = nearBank,
                            isRare = bp.name in rareBlueprintNames,
                            actions = listOf(
                                DetailAction(
                                    label = if (canForge) "Strike Anvil & Forge" else "Missing Skill or Materials",
                                    isPrimary = true,
                                    enabled = canForge,
                                ) {
                                    lastForged = viewModel.forgeItem(
                                        blueprint = bp,
                                        material = selectedMat,
                                        style = selectedStyle,
                                        trim = selectedTrim,
                                        dyeColor = selectedDye,
                                        customName = customName.trim().ifEmpty { null },
                                        focus = selectedFocus,
                                    )
                                },
                            ),
                        ),
                    )
                },
                elevated = true,
                accentBorder = true,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(RoundedCornerShape(t.radiusMd))
                            .background(t.bgCanvas)
                            .border(1.dp, t.borderStrong, RoundedCornerShape(t.radiusMd)),
                        contentAlignment = Alignment.Center,
                    ) {
                        ItemSpriteCanvas(visuals = previewVisuals, modifier = Modifier.size(64.dp))
                    }
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(RoundedCornerShape(t.radiusMd))
                            .background(t.bgCanvas)
                            .border(1.dp, t.borderStrong, RoundedCornerShape(t.radiusMd)),
                        contentAlignment = Alignment.Center,
                    ) {
                        PaperdollCanvas(appearance = player.appearance, equipment = previewEquipment, modifier = Modifier.size(72.dp))
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "${matDef.name} ${bp.name}",
                            color = t.textTitle,
                            fontFamily = CinzelFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                        )
                        Text(
                            text = "${getSkillDisplayName(bp.craftSkill)} ${skillLvl.roundToInt()} (Req ${matDef.skillRequired.roundToInt()})",
                            color = if (skillLvl >= matDef.skillRequired) RpgColors.EmeraldLight else RpgColors.HpBright,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 10.5.sp,
                        )
                        val statSummary = buildList {
                            if (ranges.normalMaxDmg.second > 0) add("DMG ${ranges.normalMinDmg.first}-${ranges.normalMaxDmg.second}")
                            if (ranges.normalArmor.second > 0) add("DEF ${ranges.normalArmor.first}-${ranges.normalArmor.second}")
                            if (ranges.normalMagic.second > 0) add("ARC +${ranges.normalMagic.first}-${ranges.normalMagic.second}")
                        }.joinToString(" · ")
                        Text(statSummary.ifEmpty { bp.description }, color = t.textPrimary, fontFamily = JetBrainsMonoFamily, fontSize = 10.5.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            RpgChipBadge("Superior ${(odds.superiorChance * 100).roundToInt()}%", RpgColors.Cyan)
                            RpgChipBadge("Enchant ${(odds.enchantChance * 100).roundToInt()}%", RpgColors.Violet)
                        }
                    }
                }
            }
        }

        // Blueprint Picker
        item {
            RpgPanelCard {
                Text("1. Blueprint (${availableBlueprints.size})", color = t.accentText, fontFamily = CinzelFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    availableBlueprints.forEachIndexed { idx, candidate ->
                        val isRare = candidate.name in rareBlueprintNames
                        RpgTabPill(
                            label = candidate.name,
                            selected = idx == selectedBpIdx,
                            onClick = { selectedBpIdx = idx },
                            badge = if (isRare) "★RARE" else candidate.slot.wire.uppercase().take(3),
                        )
                    }
                }
            }
        }

        // Material Picker
        item {
            RpgPanelCard {
                Text("2. Material", color = t.accentText, fontFamily = CinzelFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    bp.allowedMaterials.forEach { mId ->
                        val md = MATERIALS.getValue(mId)
                        val rId = MATERIAL_TO_RESOURCE_ID[mId] ?: ""
                        val qty = getAvailableResourceQty(player, rId, nearBank)
                        RpgOutlineButton(
                            text = "${md.name} ($qty/${bp.costQty})",
                            selected = mId == selectedMat,
                            compact = true,
                            onClick = { selectedMat = mId },
                            borderColor = if (mId == selectedMat) parseComposeColor(md.highlightColor, t.accent) else null,
                        )
                    }
                }
                if (sec != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Secondary Required: ${sec.second} ($haveSec/${sec.third})",
                        color = if (haveSec >= sec.third) RpgColors.EmeraldLight else RpgColors.HpBright,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.5.sp,
                    )
                }
            }
        }

        // Style, Trim & Dye Customization
        item {
            RpgPanelCard {
                Text("3. Craft Style, Trim & Dye", color = t.accentText, fontFamily = CinzelFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    VISUAL_STYLES.forEach { st ->
                        RpgOutlineButton(text = st.name, selected = st.id == selectedStyle, compact = true, onClick = { selectedStyle = st.id })
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    TRIM_STYLES.forEach { tr ->
                        RpgOutlineButton(text = tr.name, selected = tr.id == selectedTrim, compact = true, onClick = { selectedTrim = tr.id })
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Dye:", color = t.textMuted, fontSize = 11.sp)
                    DYE_PALETTE.forEach { dye ->
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(parseComposeColor(dye.hex))
                                .border(if (selectedDye == dye.hex) 2.5.dp else 1.dp, if (selectedDye == dye.hex) t.accentText else t.borderStrong, CircleShape)
                                .clickable { selectedDye = dye.hex },
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = customName,
                    onValueChange = { if (it.length <= 28) customName = it },
                    label = { Text("Custom Inscription Name (Optional)", fontSize = 11.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("forge_custom_name_input"),
                )
            }
        }

        // Modular Craft Focus Budgeting
        item {
            RpgPanelCard {
                Text("4. Modular Stat Focus", color = t.accentText, fontFamily = CinzelFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    ModularCraftFocus.entries.forEach { focusOpt ->
                        RpgOutlineButton(
                            text = focusOpt.label,
                            selected = selectedFocus == focusOpt,
                            compact = true,
                            onClick = { selectedFocus = focusOpt },
                            modifier = Modifier.testTag("forge_focus_${focusOpt.wire}"),
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(selectedFocus.summary, color = RpgColors.Cyan, fontFamily = JetBrainsMonoFamily, fontSize = 10.5.sp)
            }
        }

        // Forge Action Button + Result Banner
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RpgPrimaryButton(
                    text = if (canForge) "Strike Anvil & Forge ${bp.name}" else "Missing Skill or Materials",
                    enabled = canForge,
                    onClick = {
                        lastForged = viewModel.forgeItem(
                            blueprint = bp,
                            material = selectedMat,
                            style = selectedStyle,
                            trim = selectedTrim,
                            dyeColor = selectedDye,
                            customName = customName.trim().ifEmpty { null },
                            focus = selectedFocus,
                        )
                    },
                    modifier = Modifier.weight(1f).testTag("forge_strike_button"),
                )
            }
            lastForged?.let { crafted ->
                Spacer(Modifier.height(6.dp))
                RpgPanelCard(
                    modifier = Modifier.clickable {
                        inspector.show(buildItemDetail(crafted, player))
                    },
                    accentBorder = true,
                ) {
                    Text("Forged: ${crafted.name}", color = qualityColor(crafted.quality, crafted.isSuperior), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(buildItemStatsLine(crafted), color = t.textSecondary, fontFamily = JetBrainsMonoFamily, fontSize = 11.sp)
                }
            }
        }
    }
    }
}

@Composable
private fun BossSetsForgeView(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
    nearBank: Boolean,
) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    val player = viewModel.session.player
    var selectedSetId by remember { mutableStateOf(BOSS_LEGENDARY_SETS.first().setId) }
    val activeSet = BOSS_SET_BY_ID[selectedSetId] ?: BOSS_LEGENDARY_SETS.first()
    val accent = parseComposeColor(activeSet.accentHex, t.accent)
    val trophyQty = getAvailableResourceQty(player, activeSet.trophyId, nearBank)
    val equippedCount = player.equipment.values.count { it.setId == activeSet.setId }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Realm Set selector pills
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            BOSS_LEGENDARY_SETS.forEach { setDef ->
                val tCount = getAvailableResourceQty(player, setDef.trophyId, nearBank)
                RpgTabPill(
                    label = setDef.name,
                    selected = setDef.setId == activeSet.setId,
                    onClick = { selectedSetId = setDef.setId },
                    badge = if (tCount > 0) "${tCount}★" else null,
                    modifier = Modifier.testTag("boss_set_pill_${setDef.setId}"),
                )
            }
        }

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                RpgPanelCard(
                    modifier = Modifier.clickable {
                        inspector.show(
                            buildGenericInfoDetail(
                                title = activeSet.name,
                                subtitle = "${activeSet.realmLabel} · Boss Trophy Set ($equippedCount/${activeSet.pieces.size} Equipped)",
                                accentHex = activeSet.accentHex,
                                monogram = "★",
                                badges = listOf(
                                    DetailBadge("${activeSet.trophyName}: $trophyQty", if (trophyQty > 0) "#E5B94C" else "#EF4444"),
                                ),
                                paragraphs = listOf(
                                    "Trophy Source: ${activeSet.trophySource}",
                                    "Forge each piece using boss trophies and high-tier realm materials to awaken 2-piece and 4-piece set resonance.",
                                ),
                                sections = listOf(
                                    DetailSection(
                                        heading = "Set Resonance Bonuses",
                                        rows = listOf(
                                            DetailRow("2-Piece Bonus", activeSet.twoPieceSummary, if (equippedCount >= 2) DetailTone.POSITIVE else DetailTone.NEUTRAL),
                                            DetailRow("4-Piece Bonus", activeSet.fourPieceSummary, if (equippedCount >= 4) DetailTone.GOLD else DetailTone.NEUTRAL),
                                        ),
                                    ),
                                ),
                            ),
                        )
                    },
                    elevated = true,
                    accentBorder = true,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(activeSet.name, color = accent, fontFamily = CinzelFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("${activeSet.realmLabel} · Equipped $equippedCount/${activeSet.pieces.size}", color = t.textMuted, fontFamily = JetBrainsMonoFamily, fontSize = 10.5.sp)
                        }
                        RpgChipBadge(
                            text = "${activeSet.trophyName}: $trophyQty",
                            color = if (trophyQty > 0) RpgColors.Gold else RpgColors.HpBright,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("Trophy Drop: ${activeSet.trophySource}", color = t.textMuted, fontSize = 10.5.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "2-Piece: ${activeSet.twoPieceSummary}",
                        color = if (equippedCount >= 2) RpgColors.EmeraldLight else t.textSecondary,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.5.sp,
                        fontWeight = if (equippedCount >= 2) FontWeight.Bold else FontWeight.Normal,
                    )
                    Text(
                        text = "4-Piece: ${activeSet.fourPieceSummary}",
                        color = if (equippedCount >= 4) RpgColors.Gold else t.textSecondary,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.5.sp,
                        fontWeight = if (equippedCount >= 4) FontWeight.Bold else FontWeight.Normal,
                    )
                }
            }

            items(activeSet.pieces, key = { it.id }) { piece ->
                val sk = player.skills[piece.craftSkill] ?: 0.0
                val hasTrophy = trophyQty >= 1
                val hasExtras = piece.extraMaterials.all { (mid, _, qty) -> getAvailableResourceQty(player, mid, nearBank) >= qty }
                val canForge = sk >= piece.minSkill && hasTrophy && hasExtras
                val vis = ItemVisuals(piece.archetype, piece.material, VisualStyle.RUNED, piece.trim, piece.dyeColor)
                val statSummary = buildList {
                    piece.damage?.let { add("DMG $it") }
                    piece.armor?.let { add("DEF $it") }
                    piece.magicBonus?.let { add("ARC +$it") }
                    piece.critBonus?.let { add("CRIT +${(it * 100).roundToInt()}%") }
                }.joinToString(" · ")

                RpgPanelCard(
                    modifier = Modifier.clickable {
                        inspector.show(
                            buildBossSetPieceDetail(
                                setDef = activeSet,
                                piece = piece,
                                player = player,
                                nearBank = nearBank,
                                actions = listOf(
                                    DetailAction("Forge Piece", isPrimary = true, enabled = canForge) {
                                        viewModel.forgeBossSetPiece(piece.id)
                                    },
                                ),
                            ),
                        )
                    },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(t.radiusSm))
                                .background(t.bgCanvas)
                                .border(1.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(t.radiusSm)),
                            contentAlignment = Alignment.Center,
                        ) {
                            ItemSpriteCanvas(visuals = vis, modifier = Modifier.size(38.dp))
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(piece.name, color = RpgColors.Gold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                RpgChipBadge(piece.slot.wire.uppercase(), accent)
                            }
                            Text(statSummary, color = RpgColors.Cyan, fontFamily = JetBrainsMonoFamily, fontSize = 10.5.sp)
                            Text(piece.description, color = t.textMuted, fontSize = 10.5.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            val reqLine = buildString {
                                append("${getSkillDisplayName(piece.craftSkill)} ${piece.minSkill.toInt()}+ · 1x Trophy ($trophyQty)")
                                piece.extraMaterials.forEach { (mid, label, q) ->
                                    append(" + ${q}x $label (${getAvailableResourceQty(player, mid, nearBank)})")
                                }
                            }
                            Text(
                                text = reqLine,
                                color = if (canForge) RpgColors.EmeraldLight else RpgColors.HpBright,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.sp,
                            )
                        }
                        RpgPrimaryButton(
                            text = "Forge",
                            enabled = canForge,
                            compact = true,
                            onClick = { viewModel.forgeBossSetPiece(piece.id) },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("forge_boss_${piece.id}"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SmeltTab(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
    nearBank: Boolean,
) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    val player = viewModel.session.player
    val bs = player.skills[SkillId.BLACKSMITHING] ?: 0.0

    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(SMELT_RECIPES, key = { it.id }) { rec ->
            val maxBatch = rec.inputs.minOfOrNull { (tid, qty) ->
                getAvailableResourceQty(player, tid, nearBank) / max(1, qty)
            } ?: 0
            val canSmelt = bs >= rec.minSkill && maxBatch >= 1
            RpgPanelCard(
                modifier = Modifier.clickable {
                    inspector.show(
                        buildSmeltRecipeDetail(
                            recipe = rec,
                            player = player,
                            nearBank = nearBank,
                            actions = buildList {
                                add(DetailAction("Smelt x1", isPrimary = true, enabled = canSmelt) { viewModel.smelt(rec.id) })
                                if (maxBatch >= 5) {
                                    add(DetailAction("Smelt x5", enabled = canSmelt) { repeat(5) { viewModel.smelt(rec.id) } })
                                }
                            },
                        ),
                    )
                },
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(rec.name, color = t.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(
                            text = "Blacksmithing ${rec.minSkill.toInt()}+ · Inputs: " +
                                rec.inputs.joinToString(" + ") { (tid, q) ->
                                    "${q}x ${getItemDisplayName(tid)} (${getAvailableResourceQty(player, tid, nearBank)})"
                                },
                            color = if (canSmelt) t.textSecondary else RpgColors.HpBright,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 10.5.sp,
                        )
                    }
                    RpgPrimaryButton(
                        text = "x1",
                        enabled = canSmelt,
                        compact = true,
                        onClick = { viewModel.smelt(rec.id) },
                        modifier = Modifier.testTag("smelt_${rec.id}_x1"),
                    )
                    if (maxBatch >= 5) {
                        RpgOutlineButton(
                            text = "x5",
                            enabled = canSmelt,
                            compact = true,
                            onClick = { repeat(5) { viewModel.smelt(rec.id) } },
                            modifier = Modifier.testTag("smelt_${rec.id}_x5"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FieldCraftTab(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
    nearBank: Boolean,
) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    val player = viewModel.session.player
    val categories = remember { listOf("All") + FIELD_CRAFT_RECIPES.map { it.categoryLabel }.distinct() }
    val defaultCat = remember(uiState.activeHouseStation) {
        when (uiState.activeHouseStation) {
            HouseStationKind.COOKING_HEARTH -> if ("Cooking" in categories) "Cooking" else "All"
            HouseStationKind.ALCHEMY_TABLE -> if ("Alchemy" in categories) "Alchemy" else "All"
            else -> "All"
        }
    }
    var selectedCat by remember(defaultCat) { mutableStateOf(defaultCat) }
    val filtered = remember(selectedCat) {
        if (selectedCat == "All") FIELD_CRAFT_RECIPES else FIELD_CRAFT_RECIPES.filter { it.categoryLabel == selectedCat }
    }
    val filletableCount = remember(uiState.revision) { countFilletableFish(player) }
    val showFilletStation = filletableCount > 0 && selectedCat in setOf("All", "Cooking", "Grand Feasts", "Regional Fare")

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        uiState.activeHouseStation?.let { station ->
            val (title, perk, badgeCol) = when (station) {
                HouseStationKind.COOKING_HEARTH -> Triple(
                    "Cooking Hearth Active",
                    "+15% XP on Cooking, Fish & Feast recipes · Meals stack with Rested & Elixirs",
                    RpgColors.Orange,
                )
                HouseStationKind.ALCHEMY_TABLE -> Triple(
                    "Alchemy Table Active",
                    "+15% XP on Alchemy, Oils & Bombs · 20% chance to preserve a reagent",
                    RpgColors.Violet,
                )
                HouseStationKind.CRAFTING_BENCH -> Triple(
                    "Workshop Bench Active",
                    "+15% XP on Tailoring, Woodcraft, Tinkering & Smithing supplies",
                    RpgColors.Gold,
                )
            }
            RpgPanelCard(elevated = true, accentBorder = true, contentPadding = PaddingValues(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(title, color = badgeCol, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    RpgChipBadge("+15% Mastery", badgeCol)
                }
                Text(perk, color = t.textSecondary, fontSize = 10.5.sp)
            }
        }
        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            categories.forEach { cat ->
                RpgTabPill(label = cat, selected = selectedCat == cat, onClick = { selectedCat = cat })
            }
        }
        if (showFilletStation) {
            val freshQty = getAvailableResourceQty(player, "fillet_fresh", nearBank)
            val choiceQty = getAvailableResourceQty(player, "fillet_choice", nearBank)
            val apexQty = getAvailableResourceQty(player, "fillet_apex", nearBank)
            RpgPanelCard(elevated = true, accentBorder = true, contentPadding = PaddingValues(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Quick Fish Filleting", color = RpgColors.Gold, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                        Text(
                            "Slice unlocked fish into Fresh (T1-2), Choice (T3-4), or Apex (T5) fillets for regional dishes & feasts.",
                            color = t.textSecondary,
                            fontSize = 10.5.sp,
                        )
                        Text(
                            "Stock: Fresh $freshQty · Choice $choiceQty · Apex $apexQty",
                            color = RpgColors.Cyan,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 10.sp,
                        )
                    }
                    RpgPrimaryButton(
                        text = "Fillet All ($filletableCount)",
                        compact = true,
                        onClick = { viewModel.filletAllSurplusFish() },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("cooking_fillet_all_button"),
                    )
                }
            }
        }
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            items(filtered, key = { it.id }) { rec ->
                val sk = player.skills[rec.skillUsed] ?: 0.0
                val maxBatch = rec.inputs.minOfOrNull { (tid, _, q) ->
                    getAvailableResourceQty(player, tid, nearBank) / max(1, q)
                } ?: 0
                val blueprintUnlocked = rec.id in player.unlockedCartographerRecipes
                val canCraft = (sk >= rec.minSkill || blueprintUnlocked) && maxBatch >= 1
                val previewItem = remember(rec.id) { createItemFromTemplate(rec.outputId, 1) }
                val previewSpriteTid = if (rec.categoryLabel == "Trash Salvage") rec.inputs.firstOrNull()?.first else rec.outputId
                RpgPanelCard(
                    modifier = Modifier.clickable {
                        inspector.show(
                            buildFieldCraftRecipeDetail(
                                recipe = rec,
                                player = player,
                                nearBank = nearBank,
                                actions = buildList {
                                    add(DetailAction("Craft x1", isPrimary = true, enabled = canCraft) { viewModel.craftSupply(rec.id) })
                                    if (maxBatch >= 5) {
                                        add(DetailAction("Craft x5", enabled = canCraft) { repeat(5) { viewModel.craftSupply(rec.id) } })
                                    }
                                },
                            ),
                        )
                    },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (previewItem.visuals != null || hasCustomFishingSprite(previewSpriteTid) || hasCustomMagicSprite(previewSpriteTid)) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(t.radiusSm))
                                    .background(t.bgCanvas)
                                    .border(1.dp, t.borderSubtle, RoundedCornerShape(t.radiusSm)),
                                contentAlignment = Alignment.Center,
                            ) {
                                MagicItemSpriteCanvas(
                                    visuals = if (rec.categoryLabel == "Trash Salvage") null else previewItem.visuals,
                                    templateId = previewSpriteTid,
                                    modifier = Modifier.size(30.dp),
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("${rec.name} (x${rec.outputQty})", color = t.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                RpgChipBadge(rec.categoryLabel, t.accentText)
                            }
                            Text(rec.description, color = t.textMuted, fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = (if (blueprintUnlocked) "Unlocked Blueprint · " else "${getSkillDisplayName(rec.skillUsed)} ${rec.minSkill.toInt()}+ · ") +
                                    rec.inputs.joinToString(" + ") { (tid, lbl, q) ->
                                        "${q}x $lbl (${getAvailableResourceQty(player, tid, nearBank)})"
                                    },
                                color = if (canCraft) RpgColors.EmeraldLight else RpgColors.HpBright,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.sp,
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            RpgPrimaryButton(
                                text = "Craft",
                                enabled = canCraft,
                                compact = true,
                                onClick = { viewModel.craftSupply(rec.id) },
                                modifier = Modifier.testTag("craft_${rec.id}"),
                            )
                            if (maxBatch >= 5) {
                                RpgOutlineButton(
                                    text = "x5",
                                    enabled = canCraft,
                                    compact = true,
                                    onClick = { repeat(5) { viewModel.craftSupply(rec.id) } },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RepairAndSalvageTab(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    val player = viewModel.session.player
    val damagedGear = remember(uiState.revision) {
        (player.equipment.values + player.inventory.filter { it.category == ItemCategory.EQUIPMENT })
            .filter { it.maxDurability != null && (it.durability ?: it.maxDurability!!) < it.maxDurability!! }
    }
    val salvageable = remember(uiState.revision) {
        player.inventory.filter { it.category == ItemCategory.EQUIPMENT && !it.isUnidentified }
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                RpgPrimaryButton(
                    text = "Repair All (${damagedGear.size})",
                    enabled = damagedGear.isNotEmpty(),
                    compact = true,
                    onClick = { viewModel.repairAll() },
                    modifier = Modifier.weight(1f).testTag("forge_repair_all_button"),
                )
                RpgOutlineButton(
                    text = "Salvage Standard Gear",
                    enabled = salvageable.any { !it.locked && (it.quality == QualityTier.STANDARD || it.quality == null) },
                    compact = true,
                    onClick = { viewModel.salvageBatch("standard") },
                    modifier = Modifier.weight(1f).testTag("forge_salvage_batch_button"),
                )
            }
        }
        if (damagedGear.isNotEmpty()) {
            item { Text("Damaged Equipment", color = t.accentText, fontFamily = CinzelFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
            items(damagedGear, key = { "rep_${it.id}" }) { item ->
                val maxD = item.maxDurability ?: 100
                val curD = item.durability ?: maxD
                val cost = max(2, ((maxD - curD) * 0.25).roundToInt())
                RpgPanelCard(
                    modifier = Modifier.clickable {
                        inspector.show(
                            buildItemDetail(
                                item = item,
                                player = player,
                                extraRows = listOf(DetailRow("Repair Cost", "${cost}g", DetailTone.GOLD)),
                                actions = listOf(DetailAction("Repair (${cost}g)", isPrimary = true) { viewModel.repairItem(item) }),
                            ),
                        )
                    },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ItemSpriteCanvas(item.visuals, Modifier.size(34.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.name, color = qualityColor(item.quality, item.isSuperior), fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            Text("Durability: $curD / $maxD", color = RpgColors.StamBright, fontFamily = JetBrainsMonoFamily, fontSize = 10.5.sp)
                        }
                        RpgPrimaryButton(text = "Repair (${cost}g)", compact = true, onClick = { viewModel.repairItem(item) })
                    }
                }
            }
        }
        item { Text("Pack Gear to Salvage (Melt Down)", color = t.accentText, fontFamily = CinzelFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
        if (salvageable.isEmpty()) {
            item { Text("No spare equipment in your pack.", color = t.textMuted, fontSize = 12.sp) }
        } else {
            items(salvageable, key = { "sal_${it.id}" }) { item ->
                RpgPanelCard(
                    modifier = Modifier.clickable {
                        inspector.show(
                            buildItemDetail(
                                item = item,
                                player = player,
                                actions = listOf(
                                    DetailAction(if (item.locked) "Unlock" else "Lock") { viewModel.toggleLockItem(item) },
                                    DetailAction(
                                        label = "Salvage",
                                        isPrimary = true,
                                        enabled = !item.locked,
                                        accentColorHex = "#FB923C",
                                    ) { viewModel.salvageItem(item) },
                                ),
                            ),
                        )
                    },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ItemSpriteCanvas(item.visuals, Modifier.size(34.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.name, color = qualityColor(item.quality, item.isSuperior), fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            Text(buildItemStatsLine(item), color = t.textMuted, fontFamily = JetBrainsMonoFamily, fontSize = 10.sp)
                        }
                        RpgOutlineButton(
                            text = if (item.locked) "Locked" else "Lock",
                            compact = true,
                            selected = item.locked,
                            onClick = { viewModel.toggleLockItem(item) },
                        )
                        RpgOutlineButton(
                            text = "Salvage",
                            compact = true,
                            enabled = !item.locked,
                            textColor = RpgColors.Orange,
                            onClick = { viewModel.salvageItem(item) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RunecraftTab(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
    nearBank: Boolean,
) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    val player = viewModel.session.player
    val rcLevel = player.skills[SkillId.RUNECRAFT] ?: 0.0
    val blankStones = getAvailableResourceQty(player, "blank_runestone", nearBank)
    val eligibleGear = remember(uiState.revision) {
        (player.equipment.values + player.inventory.filter { it.category == ItemCategory.EQUIPMENT && !it.isUnidentified }).toList()
    }
    var selectedItemId by remember { mutableStateOf(eligibleGear.firstOrNull()?.id) }
    val selectedItem = eligibleGear.firstOrNull { it.id == selectedItemId } ?: eligibleGear.firstOrNull()
    val runeCategories = remember { listOf("All") + RUNE_ETCH_RECIPES.map { it.category }.distinct() }
    var selectedRuneCat by remember { mutableStateOf("All") }
    val filteredRunes = remember(selectedRuneCat) {
        if (selectedRuneCat == "All") RUNE_ETCH_RECIPES else RUNE_ETCH_RECIPES.filter { it.category == selectedRuneCat }
    }

    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            RpgPanelCard(elevated = true) {
                Text("Runecraft Skill: ${rcLevel.roundToInt()} · Carved Runestones: $blankStones", color = RpgColors.Violet, fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                Spacer(Modifier.height(6.dp))
                Text("Select Target Equipment:", color = t.textSecondary, fontSize = 11.5.sp)
                Spacer(Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    eligibleGear.forEach { gear ->
                        RpgTabPill(
                            label = gear.name,
                            selected = gear.id == selectedItem?.id,
                            onClick = { selectedItemId = gear.id },
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    runeCategories.forEach { rCat ->
                        RpgTabPill(
                            label = rCat,
                            selected = selectedRuneCat == rCat,
                            onClick = { selectedRuneCat = rCat },
                            modifier = Modifier.testTag("rune_cat_${rCat.lowercase().replace(' ', '_')}"),
                        )
                    }
                }
            }
        }
        items(filteredRunes, key = { it.id }) { recipe ->
            val isWeaponTarget = selectedItem != null && (selectedItem.slot == EquipSlot.WEAPON || selectedItem.visuals?.archetype == ItemArchetype.PARRYBLADE)
            val matchesType = selectedItem != null && ((recipe.targetType == "weapon" && isWeaponTarget) || (recipe.targetType == "armor" && !isWeaponTarget))
            val extra = recipe.extraReagent
            val extraHave = if (extra != null) getAvailableResourceQty(player, extra.first, nearBank) else 999
            val hasExtra = extra == null || extraHave >= extra.third
            val canEtch = selectedItem != null && matchesType && rcLevel >= recipe.minRunecraft && blankStones >= 1 && hasExtra

            RpgPanelCard(
                modifier = Modifier.clickable {
                    inspector.show(
                        buildRuneRecipeDetail(
                            recipe = recipe,
                            player = player,
                            nearBank = nearBank,
                            actions = if (selectedItem != null) {
                                listOf(
                                    DetailAction(
                                        label = "Etch onto ${selectedItem.name}",
                                        isPrimary = true,
                                        enabled = canEtch,
                                        accentColorHex = "#C084FC",
                                    ) { viewModel.etchRune(selectedItem, recipe) },
                                )
                            } else emptyList(),
                        ),
                    )
                },
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("${recipe.name} (${recipe.targetType.uppercase()})", color = t.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            val catCol = when (recipe.category) {
                                "Grand Gems" -> RpgColors.Gold
                                "Realm Procs" -> RpgColors.Violet
                                else -> t.accentText
                            }
                            RpgChipBadge(recipe.category, catCol)
                        }
                        Text(recipe.enchantment.label, color = RpgColors.Cyan, fontFamily = JetBrainsMonoFamily, fontSize = 11.sp)
                        recipe.enchantment.procSummary?.let { proc ->
                            Text("⚡ Proc: $proc", color = RpgColors.Gold, fontSize = 10.5.sp, fontWeight = FontWeight.Medium)
                        }
                        val costStr = buildString {
                            append("Req Runecraft ${recipe.minRunecraft.toInt()} · 1x Runestone ($blankStones)")
                            if (extra != null) append(" + ${extra.third}x ${extra.second} ($extraHave)")
                        }
                        Text(costStr, color = if (canEtch) RpgColors.EmeraldLight else t.textMuted, fontFamily = JetBrainsMonoFamily, fontSize = 10.sp)
                    }
                    RpgPrimaryButton(
                        text = "Etch",
                        enabled = canEtch,
                        compact = true,
                        onClick = { selectedItem?.let { viewModel.etchRune(it, recipe) } },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("etch_${recipe.id}"),
                    )
                }
            }
        }
    }
}
