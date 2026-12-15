package com.example.ui.modals

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameUiSnapshot
import com.example.game.GameViewModel
import com.example.game.data.*
import com.example.game.engine.biomeName
import com.example.game.engine.getAvailableResourceQty
import com.example.game.engine.hasPlacedHomestead
import com.example.game.model.*
import com.example.ui.inspector.*
import com.example.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun HomesteadBuilderModal(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
    onClose: () -> Unit,
) {
    BackHandler { onClose() }

    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    val player = viewModel.session.player

    var subTab by remember { mutableStateOf("plot") }
    var useCraftMode by remember { mutableStateOf(false) }

    val isPlaced = hasPlacedHomestead(player)
    val deedQty = player.inventory.filter { it.templateId == HOMESTEAD_DEED_TEMPLATE_ID }.sumOf { it.quantity }
    val plotBiomeName = uiState.homesteadZone?.let { biomeName(it) }
    val tierTitle = when {
        !isPlaced && uiState.homesteadTier == 0 -> "Unclaimed Homestead"
        !isPlaced && uiState.homesteadTier >= 1 -> "Packed Tier ${uiState.homesteadTier} Estate"
        uiState.homesteadTier == 1 -> "${plotBiomeName ?: "Wilderness"} Wayfarer Camp"
        uiState.homesteadTier == 2 -> "${plotBiomeName ?: "Wilderness"} Timber Cottage"
        else -> "${plotBiomeName ?: "Wilderness"} Grand Manor"
    }
    val locationSubtitle = if (isPlaced && plotBiomeName != null && uiState.homesteadX != null && uiState.homesteadY != null) {
        "$plotBiomeName (${uiState.homesteadX}, ${uiState.homesteadY}) · Purse: ${uiState.gold}g · Tier ${uiState.homesteadTier}/3"
    } else if (uiState.homesteadTier >= 1) {
        "Unplaced Legacy Estate · Use Deed Outdoors · Purse: ${uiState.gold}g"
    } else {
        "No Active Plot · Acquire Homestead Deed · Purse: ${uiState.gold}g"
    }
    val tierBadgeColor = when {
        !isPlaced -> t.textMuted
        uiState.homesteadTier == 1 -> RpgColors.Orange
        uiState.homesteadTier == 2 -> RpgColors.EmeraldLight
        else -> RpgColors.Violet
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.76f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 700.dp)
                .fillMaxHeight(0.94f),
            shape = RoundedCornerShape(t.radiusLg),
            color = t.modalBg,
            border = BorderStroke(1.5.dp, t.accentBorder),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(t.bgSurface)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = "Homestead Architect Ledger",
                        tint = RpgColors.Gold,
                        modifier = Modifier.size(22.dp),
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = t.formatTitle(tierTitle),
                            color = t.textTitle,
                            fontFamily = t.displayFontFamily(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                        )
                        Text(
                            text = locationSubtitle,
                            color = t.textSecondary,
                            fontFamily = JakartaFamily,
                            fontSize = 11.5.sp,
                        )
                    }
                    InspectInfoButton(
                        onClick = {
                            inspector.show(
                                buildGenericInfoDetail(
                                    title = "Homestead Deed & Estate Guide",
                                    subtitle = "Claim Any Clear Wilderness Plot Across All 6 Biomes",
                                    accentHex = "#E5B94C",
                                    monogram = "⌂",
                                    badges = listOf(
                                        DetailBadge("Tier ${uiState.homesteadTier} / 3", "#34D399"),
                                        DetailBadge("9×9 Clear Ground", "#FDE047"),
                                    ),
                                    paragraphs = listOf(
                                        "Acquire a Homestead Land Deed by purchasing a Royal Charter (100,000g+ minimum) from Mayor Aldric at Valenford Town Hall, or by crafting one under Field Craft → Homestead with Tinkering 25 and mid-tier timber, ingots, hides, coal, and jade.",
                                        "Activate the Deed from your Pack outdoors in any of the 6 biomes to survey a 9×9 clear natural ground footprint outside formal settlement exclusion zones. You may relocate your entire estate later with another Deed or a 25,000g Relocation Charter while keeping all upgrades, wings, and decor.",
                                    ),
                                    sections = listOf(
                                        DetailSection(
                                            heading = "Estate Progression",
                                            rows = listOf(
                                                DetailRow("Tier 1 · Wayfarer Camp", "Claimed by placing a Homestead Land Deed on an open 9×9 plot", DetailTone.POSITIVE),
                                                DetailRow("Tier 2 · Timber Cottage", "Walk-in interior, 3 house materials, up to 4 craft wings", DetailTone.ACCENT),
                                                DetailRow("Tier 3 · Grand Manor", "Ashlar & Mithril-Obsidian styles, Beast Paddock, +20% Mastery XP", DetailTone.GOLD),
                                            ),
                                        ),
                                    ),
                                ),
                            )
                        },
                        contentDescription = "Homestead progression guide",
                        modifier = Modifier.testTag("homestead_info_button"),
                    )
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("homestead_close_button"),
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close Homestead Ledger", tint = t.textSecondary)
                    }
                }

                // Live 2.5D Pixel-Art Homestead Preview Canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                        .background(Color(0xFF15221B))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    HomesteadPixelPreviewCanvas(
                        tier = uiState.homesteadTier,
                        campStyle = uiState.campStyle,
                        houseMaterial = uiState.houseMaterial,
                        primaryHex = uiState.homesteadPrimaryColor,
                        roofHex = uiState.homesteadRoofColor,
                        accentHex = uiState.homesteadAccentColor,
                        decorUnlocked = uiState.campDecorUnlocked.toSet(),
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(t.radiusMd))
                            .border(1.dp, t.borderDefault, RoundedCornerShape(t.radiusMd)),
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        RpgChipBadge("Tier ${uiState.homesteadTier}", tierBadgeColor)
                        if (uiState.homesteadTier == 1) {
                            RpgChipBadge(uiState.campStyle.label, RpgColors.Gold)
                        } else if (uiState.homesteadTier >= 2) {
                            RpgChipBadge(uiState.houseMaterial.label, RpgColors.Cyan)
                        }
                    }
                    if (isPlaced && uiState.homesteadTier >= 1) {
                        RpgOutlineButton(
                            text = "Rest",
                            compact = true,
                            onClick = { viewModel.restAtHomesteadAction() },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .testTag("homestead_quick_rest_button"),
                        )
                    }
                }

                // Sub-tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(t.bgCanvas)
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    RpgTabPill(
                        label = "Plot & Expand",
                        selected = subTab == "plot",
                        onClick = { subTab = "plot" },
                        modifier = Modifier.testTag("homestead_tab_plot"),
                    )
                    RpgTabPill(
                        label = "Style & Colors",
                        selected = subTab == "style",
                        onClick = { subTab = "style" },
                        modifier = Modifier.testTag("homestead_tab_style"),
                    )
                    RpgTabPill(
                        label = "Yard Decor (${uiState.campDecorUnlocked.size}/${CAMP_DECOR_OPTIONS.size})",
                        selected = subTab == "decor",
                        onClick = { subTab = "decor" },
                        modifier = Modifier.testTag("homestead_tab_decor"),
                    )
                    RpgTabPill(
                        label = "Wings & Trophies (${uiState.homesteadUpgrades.size}/${HOMESTEAD_UPGRADE_DEFS.size})",
                        selected = subTab == "wings",
                        onClick = { subTab = "wings" },
                        modifier = Modifier.testTag("homestead_tab_wings"),
                    )
                }

                // Tab Body
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    when (subTab) {
                        "plot" -> {
                            // Current Standing & Rest Card
                            RpgPanelCard(
                                modifier = Modifier.fillMaxWidth(),
                                elevated = true,
                                accentBorder = isPlaced,
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(tierTitle, style = MaterialTheme.typography.titleSmall, color = t.textTitle)
                                        Text(
                                            text = when {
                                                !isPlaced && uiState.homesteadTier >= 1 ->
                                                    "Your existing Tier ${uiState.homesteadTier} estate & upgrades are packed safely. Use your Homestead Land Deed outdoors in any of the 6 biomes to stake your new plot."
                                                !isPlaced ->
                                                    "Acquire a Homestead Land Deed (100,000g+ Charter from Mayor Aldric in Valenford Town Hall, or craft under Field Craft → Homestead) to claim an open 9×9 wilderness plot in any biome."
                                                uiState.homesteadTier == 1 ->
                                                    "Your Wayfarer Camp provides campfire warmth, safe resting, yard decor, and custom tent styles."
                                                uiState.homesteadTier == 2 ->
                                                    "Walk through your cottage door to access private craft wings, indoor hearth rest, and trophy mounts."
                                                else ->
                                                    "Master Estate complete! Grants +20% Homestead Mastery XP, all materials, and Tamed Beast Paddock."
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = t.textSecondary,
                                        )
                                    }
                                    RpgChipBadge("Tier ${uiState.homesteadTier}/3", tierBadgeColor)
                                }
                                if (isPlaced && uiState.homesteadTier >= 1) {
                                    Spacer(Modifier.height(8.dp))
                                    RpgPrimaryButton(
                                        text = if (uiState.homesteadTier >= 2) "Rest in Homestead (Full Restore + Hearth Bonus)" else "Rest at Camp Bedroll (Restore Vitals)",
                                        accentColor = RpgColors.Emerald,
                                        onClick = { viewModel.restAtHomesteadAction() },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("homestead_rest_button"),
                                    )
                                }
                            }

                            if (!isPlaced) {
                                // Deed Acquisition & Direct Survey Card
                                RpgPanelCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    accentBorder = true,
                                ) {
                                    Text(
                                        text = t.formatTitle("Homestead Land Deed"),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = RpgColors.Gold,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "• Purchase Charter: Mayor Aldric (Valenford Town Hall Armory) — 100,000g minimum.\n• Craft Deed: Field Craft → Homestead (Tinkering 25, 80 Oak Timber, 45 Yew Heartwood, 60 Iron Ingot, 35 Steel Ingot, 45 Cured Hide, 30 Forge Coal, 8 Jade Gem).\n• Placement: 9×9 (81 tiles) clear natural ground outside formal settlement exclusion zones in any of the 6 biomes.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = t.textSecondary,
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text("Deeds in Pack", style = MaterialTheme.typography.labelMedium, color = t.textSecondary)
                                        Text(
                                            text = "$deedQty owned",
                                            fontFamily = JetBrainsMonoFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = if (deedQty > 0) RpgColors.EmeraldLight else RpgColors.Orange,
                                        )
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    RpgPrimaryButton(
                                        text = if (deedQty > 0) "Survey & Place Homestead Plot" else "Acquire a Homestead Deed First",
                                        enabled = deedQty > 0,
                                        accentColor = RpgColors.Gold,
                                        onClick = { viewModel.startHomesteadDeedPlacementAction() },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("homestead_start_placement_button"),
                                    )
                                }
                            } else {
                                // Next Tier Expansion Card (Tier 2 & Tier 3)
                                val nextCost = HOMESTEAD_TIER_COSTS[uiState.homesteadTier + 1]
                                if (nextCost != null) {
                                    val playerSkill = player.skills[nextCost.requiredSkill] ?: 0.0
                                    val skillMet = playerSkill >= nextCost.minSkill
                                    val allMaterialsMet = nextCost.craftMaterials.all { req ->
                                        getAvailableResourceQty(player, req.templateId, true) >= req.quantity
                                    }
                                    val canGold = uiState.gold >= nextCost.goldCost
                                    val canCraft = skillMet && allMaterialsMet

                                    RpgPanelCard(
                                        modifier = Modifier.fillMaxWidth(),
                                        accentBorder = true,
                                    ) {
                                        Text(
                                            text = t.formatTitle("Next Milestone: ${nextCost.title}"),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = RpgColors.Gold,
                                        )
                                        Text(nextCost.subtitle, style = MaterialTheme.typography.labelSmall, color = t.textMuted)
                                        Spacer(Modifier.height(4.dp))
                                        Text(nextCost.summary, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                                        Spacer(Modifier.height(8.dp))

                                        // Gold vs Craft Mode Selector
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            RpgOutlineButton(
                                                text = "Buy Charter (${nextCost.goldCost}g)",
                                                selected = !useCraftMode,
                                                onClick = { useCraftMode = false },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("homestead_mode_gold"),
                                            )
                                            RpgOutlineButton(
                                                text = "Build w/ Skills",
                                                selected = useCraftMode,
                                                onClick = { useCraftMode = true },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("homestead_mode_craft"),
                                            )
                                        }

                                        Spacer(Modifier.height(8.dp))
                                        if (!useCraftMode) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                            ) {
                                                Text("Charter Cost", style = MaterialTheme.typography.labelMedium, color = t.textSecondary)
                                                Text(
                                                    text = "${nextCost.goldCost}g (Purse: ${uiState.gold}g)",
                                                    fontFamily = JetBrainsMonoFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp,
                                                    color = if (canGold) RpgColors.Gold else RpgColors.HpBright,
                                                )
                                            }
                                        } else {
                                            if (nextCost.minSkill > 0.0) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                ) {
                                                    Text(
                                                        text = "Required ${getSkillDisplayName(nextCost.requiredSkill)}",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = t.textSecondary,
                                                    )
                                                    Text(
                                                        text = "Lv ${playerSkill.roundToInt()} / ${nextCost.minSkill.roundToInt()}",
                                                        fontFamily = JetBrainsMonoFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp,
                                                        color = if (skillMet) RpgColors.EmeraldLight else RpgColors.HpBright,
                                                    )
                                                }
                                                Spacer(Modifier.height(4.dp))
                                            }
                                            nextCost.craftMaterials.forEach { req ->
                                                val owned = getAvailableResourceQty(player, req.templateId, true)
                                                val ok = owned >= req.quantity
                                                Row(
                                                    modifier = Modifier.fillMaxWidth().padding(vertical = 1.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                ) {
                                                    Text(
                                                        text = getItemDisplayName(req.templateId),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = t.textPrimary,
                                                    )
                                                    Text(
                                                        text = "$owned / ${req.quantity}",
                                                        fontFamily = JetBrainsMonoFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.5.sp,
                                                        color = if (ok) RpgColors.EmeraldLight else RpgColors.HpBright,
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(Modifier.height(10.dp))
                                        RpgPrimaryButton(
                                            text = if (useCraftMode) "Craft ${nextCost.title}" else "${nextCost.title} (${nextCost.goldCost}g)",
                                            enabled = if (useCraftMode) canCraft else canGold,
                                            accentColor = RpgColors.Gold,
                                            onClick = { viewModel.claimOrUpgradeHomesteadAction(useCraftMode) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("homestead_upgrade_button"),
                                        )
                                    }
                                } else {
                                    RpgPanelCard(modifier = Modifier.fillMaxWidth(), accentBorder = true) {
                                        Text("Grand Manor Complete", style = MaterialTheme.typography.titleSmall, color = RpgColors.Violet)
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "Your ${plotBiomeName ?: "frontier"} estate stands at Tier 3. Enjoy +20% Homestead Mastery XP, all five building materials, full color customization, yard decor, and all five interior wings.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = t.textSecondary,
                                        )
                                    }
                                }

                                // Relocate Estate Card (One active plot, relocatable via Deed or 25,000g Charter Fee)
                                RpgPanelCard(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = t.formatTitle("Relocate Estate"),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = t.textTitle,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "Move your entire Tier ${uiState.homesteadTier} estate, styles, yard decor, and interior wings to any clear 9×9 wilderness plot across all 6 biomes. Step outdoors before surveying.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = t.textSecondary,
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        RpgOutlineButton(
                                            text = if (deedQty > 0) "Use Deed ($deedQty)" else "Use Deed (0)",
                                            compact = true,
                                            enabled = deedQty > 0,
                                            onClick = { viewModel.startHomesteadRelocationAction(useGoldFee = false) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("homestead_relocate_deed_button"),
                                        )
                                        RpgPrimaryButton(
                                            text = "Charter (${HOMESTEAD_RELOCATION_GOLD_FEE}g)",
                                            compact = true,
                                            enabled = uiState.gold >= HOMESTEAD_RELOCATION_GOLD_FEE,
                                            accentColor = RpgColors.Cyan,
                                            onClick = { viewModel.startHomesteadRelocationAction(useGoldFee = true) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("homestead_relocate_gold_button"),
                                        )
                                    }
                                }
                            }
                        }

                        "style" -> {
                            if (uiState.homesteadTier == 0) {
                                RpgPanelCard(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "Acquire and place a Homestead Land Deed first to customize tent styles, colors, and building materials.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = t.textMuted,
                                    )
                                }
                            } else {
                                // Camp Style Picker (active for Camp & retained if player views style)
                                Text(
                                    text = t.formatTitle("Camp Tent Style (Tier 1)"),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = t.textTitle,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    CampStyle.entries.forEach { style ->
                                        val selected = uiState.campStyle == style
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 60.dp)
                                                .testTag("homestead_camp_style_${style.wire}")
                                                .clickable { viewModel.customizeHomesteadAction(campStyle = style) },
                                            shape = RoundedCornerShape(t.radiusMd),
                                            color = if (selected) t.accent.copy(alpha = 0.20f) else t.bgSurface,
                                            border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) t.accent else t.borderSubtle),
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(8.dp),
                                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                            ) {
                                                Text(
                                                    text = style.label,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (selected) RpgColors.Gold else t.textPrimary,
                                                )
                                                Text(
                                                    text = style.summary,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontSize = 10.5.sp,
                                                    color = t.textSecondary,
                                                )
                                            }
                                        }
                                    }
                                }

                                // House Material Picker (Tier 2 & Tier 3)
                                Text(
                                    text = t.formatTitle("House Architecture Material (Tier 2+)"),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = t.textTitle,
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    HouseMaterial.entries.forEach { mat ->
                                        val unlocked = uiState.homesteadTier >= mat.minTier
                                        val selected = uiState.houseMaterial == mat
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("homestead_material_${mat.wire}")
                                                .clickable(enabled = unlocked) {
                                                    viewModel.customizeHomesteadAction(
                                                        houseMaterial = mat,
                                                        primaryColor = mat.wallBaseHex,
                                                        roofColor = mat.roofBaseHex,
                                                    )
                                                },
                                            shape = RoundedCornerShape(t.radiusMd),
                                            color = if (selected) t.accent.copy(alpha = 0.18f) else t.bgSurface,
                                            border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) RpgColors.Gold else t.borderSubtle),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            ) {
                                                // Material color triad preview
                                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(16.dp)
                                                            .clip(RoundedCornerShape(3.dp))
                                                            .background(parseComposeColor(mat.wallBaseHex, Color.Gray)),
                                                    )
                                                    Box(
                                                        modifier = Modifier
                                                            .size(16.dp)
                                                            .clip(RoundedCornerShape(3.dp))
                                                            .background(parseComposeColor(mat.roofBaseHex, Color.DarkGray)),
                                                    )
                                                    Box(
                                                        modifier = Modifier
                                                            .size(16.dp)
                                                            .clip(RoundedCornerShape(3.dp))
                                                            .background(parseComposeColor(mat.timberTrimHex, Color.Black)),
                                                    )
                                                }
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = mat.label,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (!unlocked) t.textDim else if (selected) RpgColors.Gold else t.textPrimary,
                                                    )
                                                    Text(
                                                        text = mat.summary,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        fontSize = 11.sp,
                                                        color = if (!unlocked) t.textDim else t.textSecondary,
                                                    )
                                                }
                                                RpgChipBadge(
                                                    text = when {
                                                        !unlocked -> "Tier ${mat.minTier}"
                                                        selected -> "Active"
                                                        else -> "Select"
                                                    },
                                                    color = when {
                                                        !unlocked -> t.textDim
                                                        selected -> RpgColors.EmeraldLight
                                                        else -> t.accentText
                                                    },
                                                )
                                            }
                                        }
                                    }
                                }

                                // Color Swatch Rows
                                ColorSwatchRow(
                                    label = if (uiState.homesteadTier >= 2) "Primary Wall / Facade Color" else "Primary Canvas Color",
                                    selectedHex = uiState.homesteadPrimaryColor,
                                    enabled = true,
                                    tagPrefix = "homestead_primary",
                                    onSelect = { hex -> viewModel.customizeHomesteadAction(primaryColor = hex) },
                                )
                                ColorSwatchRow(
                                    label = if (uiState.homesteadTier >= 2) "Roof Shingles / Tile Color" else "Roof Color (Unlocks at Tier 2 Cottage)",
                                    selectedHex = uiState.homesteadRoofColor,
                                    enabled = uiState.homesteadTier >= 2,
                                    tagPrefix = "homestead_roof",
                                    onSelect = { hex -> viewModel.customizeHomesteadAction(roofColor = hex) },
                                )
                                ColorSwatchRow(
                                    label = "Trim, Pennant & Accent Color",
                                    selectedHex = uiState.homesteadAccentColor,
                                    enabled = true,
                                    tagPrefix = "homestead_accent",
                                    onSelect = { hex -> viewModel.customizeHomesteadAction(accentColor = hex) },
                                )
                            }
                        }

                        "decor" -> {
                            Text(
                                text = t.formatTitle("Camp & Yard Decorations"),
                                style = MaterialTheme.typography.titleSmall,
                                color = t.textTitle,
                            )
                            CAMP_DECOR_OPTIONS.forEach { opt ->
                                val owned = opt.id in uiState.campDecorUnlocked
                                val tierOk = uiState.homesteadTier >= opt.minTier
                                val craftOk = opt.craftItems.all { req ->
                                    getAvailableResourceQty(player, req.templateId, true) >= req.quantity
                                }
                                RpgPanelCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    accentBorder = owned,
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(opt.label, style = MaterialTheme.typography.titleSmall, color = if (owned) RpgColors.EmeraldLight else t.textPrimary)
                                            Text(opt.description, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                                            Text("Craft: ${opt.craftLabel}", style = MaterialTheme.typography.labelSmall, color = t.textMuted)
                                        }
                                        if (owned) {
                                            RpgChipBadge("Placed", RpgColors.EmeraldLight)
                                        }
                                    }
                                    if (!owned) {
                                        Spacer(Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            RpgPrimaryButton(
                                                text = "Buy (${opt.goldCost}g)",
                                                compact = true,
                                                enabled = tierOk && uiState.gold >= opt.goldCost,
                                                onClick = { viewModel.unlockCampDecorAction(opt.id, useCrafting = false) },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("decor_buy_${opt.id}"),
                                            )
                                            RpgOutlineButton(
                                                text = "Craft",
                                                compact = true,
                                                enabled = tierOk && craftOk,
                                                onClick = { viewModel.unlockCampDecorAction(opt.id, useCrafting = true) },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("decor_craft_${opt.id}"),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        "wings" -> {
                            Text(
                                text = t.formatTitle("Interior Homestead Wings (Tier 2+)"),
                                style = MaterialTheme.typography.titleSmall,
                                color = t.textTitle,
                            )
                            HOMESTEAD_UPGRADE_DEFS.forEach { def ->
                                val built = def.wing.wire in uiState.homesteadUpgrades
                                val tierOk = uiState.homesteadTier >= def.wing.minTier
                                val skillLv = player.skills[def.craftSkill] ?: 0.0
                                val craftOk = skillLv >= def.minSkill && def.craftMaterials.all { req ->
                                    getAvailableResourceQty(player, req.templateId, true) >= req.quantity
                                }
                                RpgPanelCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    accentBorder = built,
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(def.wing.label, style = MaterialTheme.typography.titleSmall, color = if (built) RpgColors.EmeraldLight else t.textPrimary)
                                            Text(def.wing.bonusSummary, style = MaterialTheme.typography.labelSmall, color = RpgColors.Gold)
                                            Text(def.description, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                                        }
                                        RpgChipBadge(
                                            text = if (built) "Built" else "Tier ${def.wing.minTier}+",
                                            color = if (built) RpgColors.EmeraldLight else if (tierOk) t.accentText else t.textDim,
                                        )
                                    }
                                    if (!built) {
                                        Spacer(Modifier.height(6.dp))
                                        val matLine = def.craftMaterials.joinToString(" · ") { req ->
                                            val have = getAvailableResourceQty(player, req.templateId, true)
                                            "${getItemDisplayName(req.templateId)} $have/${req.quantity}"
                                        }
                                        Text(
                                            text = "Craft (${getSkillDisplayName(def.craftSkill)} ${def.minSkill.roundToInt()}+): $matLine",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = t.textMuted,
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            RpgPrimaryButton(
                                                text = "Commission (${def.goldCost}g)",
                                                compact = true,
                                                enabled = tierOk && uiState.gold >= def.goldCost,
                                                onClick = { viewModel.buildHomesteadWingAction(def.wing, useCrafting = false) },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("wing_buy_${def.wing.wire}"),
                                            )
                                            RpgOutlineButton(
                                                text = "Craft Wing",
                                                compact = true,
                                                enabled = tierOk && craftOk,
                                                onClick = { viewModel.buildHomesteadWingAction(def.wing, useCrafting = true) },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("wing_craft_${def.wing.wire}"),
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(4.dp))
                            val vaultBuilt = HomesteadWing.TROPHY_VAULT.wire in uiState.homesteadUpgrades
                            Text(
                                text = t.formatTitle("Boss Trophy Rack ${if (vaultBuilt) "(Bonuses Active)" else "(Build Trophy Vault Wing)"}"),
                                style = MaterialTheme.typography.titleSmall,
                                color = t.textTitle,
                            )
                            HOMESTEAD_TROPHY_DEFS.forEach { trophy ->
                                val owned = isHomesteadTrophyOwned(player, trophy.bossId)
                                val col = parseComposeColor(trophy.accentHex, RpgColors.Gold)
                                RpgPanelCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    accentBorder = owned && vaultBuilt,
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(trophy.title, style = MaterialTheme.typography.titleSmall, color = if (owned) col else t.textMuted)
                                            Text("${trophy.realmLabel} · ${trophy.bonusLabel}", style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                                        }
                                        RpgChipBadge(
                                            text = when {
                                                owned && vaultBuilt -> "Mounted"
                                                owned -> "Owned"
                                                else -> "Unclaimed"
                                            },
                                            color = when {
                                                owned && vaultBuilt -> RpgColors.EmeraldLight
                                                owned -> RpgColors.Gold
                                                else -> t.textDim
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorSwatchRow(
    label: String,
    selectedHex: String,
    enabled: Boolean,
    tagPrefix: String,
    onSelect: (String) -> Unit,
) {
    val t = LocalUiTokens.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (enabled) t.textPrimary else t.textDim,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            HOMESTEAD_COLOR_SWATCHES.forEach { swatch ->
                val isSelected = selectedHex.equals(swatch.hex, ignoreCase = true)
                val swColor = parseComposeColor(swatch.hex, Color.Gray)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("${tagPrefix}_${swatch.label.lowercase().replace(" ", "_")}")
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) t.accent.copy(alpha = 0.22f) else t.bgSurface)
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) RpgColors.Gold else t.borderSubtle,
                            shape = RoundedCornerShape(10.dp),
                        )
                        .clickable(enabled = enabled) { onSelect(swatch.hex) },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(if (enabled) swColor else swColor.copy(alpha = 0.35f))
                            .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                    )
                }
            }
        }
    }
}

@Composable
private fun HomesteadPixelPreviewCanvas(
    tier: Int,
    campStyle: CampStyle,
    houseMaterial: HouseMaterial,
    primaryHex: String,
    roofHex: String,
    accentHex: String,
    decorUnlocked: Set<String>,
    modifier: Modifier = Modifier,
) {
    val primaryCol = parseComposeColor(primaryHex, Color(0xFFB45309))
    val roofCol = parseComposeColor(roofHex, Color(0xFF475569))
    val accentCol = parseComposeColor(accentHex, Color(0xFFE5B94C))
    val trimCol = parseComposeColor(houseMaterial.timberTrimHex, Color(0xFF5C3A21))

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Sky & warm sunset horizon
        drawRect(color = Color(0xFF1A2A3A), size = Size(w, h * 0.56f))
        drawRect(color = Color(0xFF283E4A), topLeft = Offset(0f, h * 0.36f), size = Size(w, h * 0.20f))

        // Valenford meadow ground + cobble walkway
        drawRect(color = Color(0xFF2F5E38), topLeft = Offset(0f, h * 0.54f), size = Size(w, h * 0.46f))
        drawRect(color = Color(0xFF3A7042), topLeft = Offset(0f, h * 0.54f), size = Size(w, h * 0.12f))
        drawRect(color = Color(0xFF8C7E6D), topLeft = Offset(w * 0.44f, h * 0.72f), size = Size(w * 0.12f, h * 0.28f))

        // Timber fence backdrop
        for (i in 0..8) {
            val fx = w * (0.08f + i * 0.105f)
            drawRect(color = Color(0xFF5A3B22), topLeft = Offset(fx, h * 0.50f), size = Size(6f, h * 0.14f))
        }
        drawRect(color = Color(0xFF6E4A2C), topLeft = Offset(w * 0.08f, h * 0.54f), size = Size(w * 0.85f, 4f))

        val cx = w * 0.50f
        val baseY = h * 0.74f

        when (tier) {
            0 -> {
                // Staked plot with rolled canvas & deed sign
                val stakes = listOf(cx - 56f, cx + 52f)
                stakes.forEach { sx ->
                    drawRect(color = Color(0xFF6B4226), topLeft = Offset(sx, baseY - 26f), size = Size(6f, 28f))
                }
                drawLine(Color(0xFFD6C5A3), Offset(cx - 53f, baseY - 20f), Offset(cx + 55f, baseY - 20f), strokeWidth = 3f)
                // Rolled canvas pack
                drawRect(color = Color(0xFFD6C5A3), topLeft = Offset(cx - 18f, baseY - 12f), size = Size(36f, 12f))
                drawRect(color = Color(0xFF7C4A22), topLeft = Offset(cx - 8f, baseY - 12f), size = Size(4f, 12f))
                drawRect(color = Color(0xFF7C4A22), topLeft = Offset(cx + 4f, baseY - 12f), size = Size(4f, 12f))
            }
            1 -> {
                // Customizable Camp Tent
                when (campStyle) {
                    CampStyle.LEAN_TO -> {
                        val roof = Path().apply {
                            moveTo(cx - 48f, baseY - 6f)
                            lineTo(cx - 32f, baseY - 46f)
                            lineTo(cx + 46f, baseY - 30f)
                            lineTo(cx + 38f, baseY)
                            close()
                        }
                        drawPath(roof, primaryCol)
                        drawPath(roof, accentCol, style = Stroke(width = 3f))
                        drawRect(color = Color(0xFF5C3A21), topLeft = Offset(cx - 34f, baseY - 48f), size = Size(5f, 48f))
                        drawRect(color = Color(0xFF5C3A21), topLeft = Offset(cx + 36f, baseY - 32f), size = Size(5f, 32f))
                    }
                    CampStyle.PAVILION -> {
                        val body = Path().apply {
                            moveTo(cx - 50f, baseY)
                            lineTo(cx - 38f, baseY - 36f)
                            lineTo(cx, baseY - 58f)
                            lineTo(cx + 38f, baseY - 36f)
                            lineTo(cx + 50f, baseY)
                            close()
                        }
                        drawPath(body, primaryCol)
                        drawRect(color = accentCol, topLeft = Offset(cx - 38f, baseY - 36f), size = Size(76f, 7f))
                        // Doorway opening
                        val door = Path().apply {
                            moveTo(cx - 14f, baseY)
                            lineTo(cx, baseY - 26f)
                            lineTo(cx + 14f, baseY)
                            close()
                        }
                        drawPath(door, Color(0xFF1E1B18))
                        // Peak finial
                        drawCircle(accentCol, radius = 4f, center = Offset(cx, baseY - 60f))
                    }
                    CampStyle.RIDGE_TENT -> {
                        val tent = Path().apply {
                            moveTo(cx - 54f, baseY)
                            lineTo(cx - 28f, baseY - 46f)
                            lineTo(cx + 28f, baseY - 46f)
                            lineTo(cx + 54f, baseY)
                            close()
                        }
                        drawPath(tent, primaryCol)
                        drawRect(color = accentCol, topLeft = Offset(cx - 28f, baseY - 48f), size = Size(56f, 6f))
                        drawRect(color = Color(0xFF1F1A17), topLeft = Offset(cx - 12f, baseY - 28f), size = Size(24f, 28f))
                    }
                }
                // Warm campfire beside camp
                drawCircle(Color(0x44FB923C), radius = 18f, center = Offset(cx - 72f, baseY - 4f))
                drawCircle(Color(0xFFF97316), radius = 6f, center = Offset(cx - 72f, baseY - 5f))
                drawCircle(Color(0xFFFDE047), radius = 3f, center = Offset(cx - 72f, baseY - 7f))
            }
            else -> {
                val isManor = tier >= 3
                val hw = if (isManor) 150f else 112f
                val hh = if (isManor) 54f else 44f
                val left = cx - hw / 2f
                val top = baseY - hh

                // Chimney on Tier 3
                if (isManor) {
                    drawRect(color = trimCol, topLeft = Offset(left + hw - 28f, top - 44f), size = Size(16f, 34f))
                    drawCircle(Color(0x44E2E8F0), radius = 7f, center = Offset(left + hw - 20f, top - 52f))
                    drawCircle(Color(0x33E2E8F0), radius = 10f, center = Offset(left + hw - 14f, top - 62f))
                }

                // House Wall
                drawRect(color = primaryCol, topLeft = Offset(left, top), size = Size(hw, hh))
                // Timber / Ashlar framing beams
                drawRect(color = trimCol, topLeft = Offset(left, top), size = Size(6f, hh))
                drawRect(color = trimCol, topLeft = Offset(left + hw - 6f, top), size = Size(6f, hh))
                drawRect(color = trimCol, topLeft = Offset(left, top + hh - 6f), size = Size(hw, 6f))
                drawRect(color = trimCol, topLeft = Offset(left, top + hh * 0.45f), size = Size(hw, 4f))

                // Pitched Roof
                val roofPeakY = top - if (isManor) 36f else 28f
                val roofPath = Path().apply {
                    moveTo(left - 12f, top + 4f)
                    lineTo(cx, roofPeakY)
                    lineTo(left + hw + 12f, top + 4f)
                    close()
                }
                drawPath(roofPath, roofCol)
                drawPath(roofPath, trimCol, style = Stroke(width = 3f))

                // Manor gilded finial
                if (isManor) {
                    drawCircle(accentCol, radius = 5f, center = Offset(cx, roofPeakY - 3f))
                }

                // Glowing windows
                val winColor = Color(0xFFFDE047)
                drawRect(color = trimCol, topLeft = Offset(left + 16f, top + 14f), size = Size(18f, 16f))
                drawRect(color = winColor, topLeft = Offset(left + 19f, top + 17f), size = Size(12f, 10f))
                drawRect(color = trimCol, topLeft = Offset(left + hw - 34f, top + 14f), size = Size(18f, 16f))
                drawRect(color = winColor, topLeft = Offset(left + hw - 31f, top + 17f), size = Size(12f, 10f))

                // Door & Accent Banner
                drawRect(color = Color(0xFF4A2E1B), topLeft = Offset(cx - 11f, baseY - 26f), size = Size(22f, 26f))
                drawRect(color = accentCol, topLeft = Offset(cx - 15f, top + 6f), size = Size(30f, 6f))
            }
        }

        // Yard Decor Props previewed live!
        if ("lantern" in decorUnlocked) {
            val lx = cx + 76f
            drawRect(color = Color(0xFF334155), topLeft = Offset(lx, baseY - 24f), size = Size(4f, 24f))
            drawCircle(Color(0x55FDE047), radius = 14f, center = Offset(lx + 2f, baseY - 24f))
            drawCircle(Color(0xFFFDE047), radius = 4f, center = Offset(lx + 2f, baseY - 24f))
        }
        if ("planter" in decorUnlocked) {
            val px = cx - 96f
            drawRect(color = Color(0xFF6B4226), topLeft = Offset(px, baseY - 10f), size = Size(24f, 10f))
            drawCircle(Color(0xFF4ADE80), radius = 6f, center = Offset(px + 7f, baseY - 12f))
            drawCircle(Color(0xFF34D399), radius = 6f, center = Offset(px + 17f, baseY - 12f))
        }
        if ("bench" in decorUnlocked) {
            val bx = cx + 92f
            drawRect(color = Color(0xFF7C4A22), topLeft = Offset(bx, baseY - 10f), size = Size(24f, 5f))
            drawRect(color = Color(0xFF5A3418), topLeft = Offset(bx + 2f, baseY - 5f), size = Size(4f, 6f))
            drawRect(color = Color(0xFF5A3418), topLeft = Offset(bx + 18f, baseY - 5f), size = Size(4f, 6f))
        }
        if ("barrels" in decorUnlocked) {
            val rx = cx - 126f
            drawRect(color = Color(0xFF78350F), topLeft = Offset(rx, baseY - 16f), size = Size(14f, 16f))
            drawRect(color = Color(0xFF94A3B8), topLeft = Offset(rx, baseY - 12f), size = Size(14f, 2f))
            drawRect(color = Color(0xFF94A3B8), topLeft = Offset(rx, baseY - 5f), size = Size(14f, 2f))
        }
        if ("banner" in decorUnlocked) {
            val fx = cx + 124f
            drawRect(color = Color(0xFF64748B), topLeft = Offset(fx, baseY - 40f), size = Size(4f, 40f))
            val flag = Path().apply {
                moveTo(fx + 4f, baseY - 38f)
                lineTo(fx + 24f, baseY - 31f)
                lineTo(fx + 4f, baseY - 24f)
                close()
            }
            drawPath(flag, accentCol)
        }
    }
}
