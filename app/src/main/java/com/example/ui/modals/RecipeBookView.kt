package com.example.ui.modals

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.ForgeTab
import com.example.game.GameUiSnapshot
import com.example.game.GameViewModel
import com.example.game.data.getSkillDisplayName
import com.example.game.engine.*
import com.example.ui.canvas.MagicItemSpriteCanvas
import com.example.ui.inspector.*
import com.example.ui.theme.*

@Composable
fun RecipeBookView(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
    onCloseBook: () -> Unit,
    onJumpToForgeTab: (ForgeTab) -> Unit,
) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    val player = viewModel.session.player
    val stationCtx = uiState.stationContext
    val nearBank = stationCtx.nearBankAccess

    var query by remember { mutableStateOf("") }
    var selectedCat by remember { mutableStateOf("All") }
    var availFilter by remember { mutableStateOf("all") } // "all" | "craftable" | "mats"

    val catalog = remember(uiState.revision, stationCtx, uiState.discoveredBlueprints) {
        buildKnownRecipesCatalog(player, stationCtx)
    }

    val filtered = remember(catalog, query, selectedCat, availFilter) {
        val q = query.trim().lowercase()
        catalog.filter { entry ->
            val catOk = selectedCat == "All" || entry.bookCategory == selectedCat
            val availOk = when (availFilter) {
                "craftable" -> entry.craftableHere
                "mats" -> entry.hasMaterials
                else -> true
            }
            val qOk = q.isEmpty() ||
                entry.title.lowercase().contains(q) ||
                entry.ingredientSummary.lowercase().contains(q) ||
                entry.stationRequirementLabel.lowercase().contains(q) ||
                entry.summary.lowercase().contains(q) ||
                getSkillDisplayName(entry.skillId).lowercase().contains(q)
            catOk && availOk && qOk
        }
    }

    val craftableCount = remember(catalog) { catalog.count { it.craftableHere } }
    val haveMatsCount = remember(catalog) { catalog.count { it.hasMaterials } }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        RpgPanelCard(elevated = true, accentBorder = true, contentPadding = PaddingValues(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Known Recipes: ${catalog.size} · Craftable Here: $craftableCount",
                        color = t.accentText,
                        fontFamily = CinzelFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                    )
                    Text(
                        text = "Inspect ingredients, skill ranks & required stations for any known recipe, anywhere.",
                        color = t.textSecondary,
                        fontSize = 10.5.sp,
                    )
                }
                RpgOutlineButton(
                    text = "Done",
                    compact = true,
                    onClick = onCloseBook,
                    modifier = Modifier.heightIn(min = 48.dp).testTag("recipe_book_done_button"),
                )
            }
        }

        OutlinedTextField(
            value = query,
            onValueChange = { if (it.length <= 48) query = it },
            placeholder = { Text("Search recipe, ingredient, skill, or station...", fontSize = 12.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search recipes", tint = t.textMuted) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear search", tint = t.textSecondary)
                    }
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("recipe_book_search_input"),
        )

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            RpgTabPill(
                label = "All Known (${catalog.size})",
                selected = availFilter == "all",
                onClick = { availFilter = "all" },
                modifier = Modifier.testTag("recipe_book_filter_all"),
            )
            RpgTabPill(
                label = "Craftable Here ($craftableCount)",
                selected = availFilter == "craftable",
                onClick = { availFilter = "craftable" },
                modifier = Modifier.testTag("recipe_book_filter_craftable"),
            )
            RpgTabPill(
                label = "Have Mats ($haveMatsCount)",
                selected = availFilter == "mats",
                onClick = { availFilter = "mats" },
                modifier = Modifier.testTag("recipe_book_filter_mats"),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            RECIPE_BOOK_CATEGORIES.forEach { cat ->
                RpgTabPill(
                    label = cat,
                    selected = selectedCat == cat,
                    onClick = { selectedCat = cat },
                    modifier = Modifier.testTag("recipe_book_cat_${cat.lowercase().replace(" & ", "_").replace(' ', '_')}"),
                )
            }
        }

        if (filtered.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                RpgPanelCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No known recipes match your current filter.",
                        color = t.textSecondary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                    )
                    Text(
                        text = "Try clearing the search query or switching back to 'All Known'.",
                        color = t.textMuted,
                        fontSize = 11.sp,
                    )
                }
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                items(filtered, key = { it.id }) { entry ->
                    val statusBadge = when {
                        entry.craftableHere -> "READY" to RpgColors.EmeraldLight
                        !entry.skillMet -> "NEED LV ${entry.minSkill}" to RpgColors.HpBright
                        !entry.stationOrWildMet -> "NEEDS STATION" to RpgColors.Orange
                        else -> "MISSING MATS" to t.textMuted
                    }

                    fun openEntryInspector() {
                        val detail = when (val payload = entry.payload) {
                            is KnownRecipePayload.FieldCraft -> buildFieldCraftRecipeDetail(
                                recipe = payload.def,
                                player = player,
                                nearBank = nearBank,
                                actions = buildList {
                                    if (entry.craftableHere) {
                                        add(DetailAction("Craft x1", isPrimary = true, enabled = true) { viewModel.craftSupply(payload.def.id) })
                                    } else if (entry.stationOrWildMet) {
                                        add(DetailAction("Open Field Craft Tab", isPrimary = false) { onJumpToForgeTab(ForgeTab.CRAFT) })
                                    }
                                },
                                stationCtx = stationCtx,
                            )
                            is KnownRecipePayload.Smelt -> buildSmeltRecipeDetail(
                                recipe = payload.def,
                                player = player,
                                nearBank = nearBank,
                                actions = buildList {
                                    if (entry.craftableHere) {
                                        add(DetailAction("Smelt x1", isPrimary = true, enabled = true) { viewModel.smelt(payload.def.id) })
                                    } else {
                                        add(DetailAction("Open Smelt Tab", isPrimary = false) { onJumpToForgeTab(ForgeTab.SMELT) })
                                    }
                                },
                                stationCtx = stationCtx,
                            )
                            is KnownRecipePayload.ForgeBlueprint -> buildForgeBlueprintDetail(
                                bp = payload.def,
                                selectedMat = payload.def.allowedMaterials.first(),
                                player = player,
                                nearBank = nearBank,
                                isRare = payload.isRare,
                                actions = listOf(
                                    DetailAction("Open Forge Tab", isPrimary = entry.stationOrWildMet) {
                                        onJumpToForgeTab(ForgeTab.FORGE)
                                    },
                                ),
                                stationCtx = stationCtx,
                            )
                            is KnownRecipePayload.BossSetPiece -> buildBossSetPieceDetail(
                                setDef = payload.setDef,
                                piece = payload.piece,
                                player = player,
                                nearBank = nearBank,
                                actions = buildList {
                                    if (entry.craftableHere) {
                                        add(DetailAction("Forge Boss Piece", isPrimary = true) { viewModel.forgeBossSetPiece(payload.piece.id) })
                                    } else {
                                        add(DetailAction("Open Forge Tab", isPrimary = false) { onJumpToForgeTab(ForgeTab.FORGE) })
                                    }
                                },
                                stationCtx = stationCtx,
                            )
                            is KnownRecipePayload.RuneEtch -> buildRuneRecipeDetail(
                                recipe = payload.def,
                                player = player,
                                nearBank = nearBank,
                                actions = listOf(
                                    DetailAction("Open Runecraft Tab", isPrimary = entry.stationOrWildMet) {
                                        onJumpToForgeTab(ForgeTab.RUNECRAFT)
                                    },
                                ),
                                stationCtx = stationCtx,
                            )
                            is KnownRecipePayload.Transmute -> buildTransmuteDetail(
                                rule = payload.def,
                                player = player,
                                nearBank = nearBank,
                                actions = buildList {
                                    if (entry.craftableHere) {
                                        add(DetailAction("Transmute", isPrimary = true) { viewModel.transmuteMaterialsAction(payload.def.id) })
                                    } else {
                                        add(DetailAction("Open Masterwork Tab", isPrimary = false) { onJumpToForgeTab(ForgeTab.MASTERWORK) })
                                    }
                                },
                                stationCtx = stationCtx,
                            )
                        }
                        inspector.show(detail)
                    }

                    RpgPanelCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { openEntryInspector() }
                            .testTag("recipe_book_card_${entry.id}"),
                        accentBorder = entry.craftableHere,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(t.radiusSm))
                                    .background(t.bgCanvas)
                                    .border(1.dp, t.borderSubtle, RoundedCornerShape(t.radiusSm)),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (entry.outputVisuals != null || entry.outputTemplateId != null) {
                                    MagicItemSpriteCanvas(
                                        visuals = entry.outputVisuals,
                                        templateId = entry.outputTemplateId,
                                        modifier = Modifier.size(32.dp),
                                    )
                                } else {
                                    Text("ᛟ", color = RpgColors.Violet, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = entry.title,
                                        color = t.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    RpgChipBadge(statusBadge.first, statusBadge.second)
                                }
                                Text(
                                    text = entry.subLabel,
                                    color = if (entry.skillMet) t.textSecondary else RpgColors.HpBright,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 10.sp,
                                )
                                Text(
                                    text = "Station: ${entry.stationRequirementLabel}",
                                    color = if (entry.stationOrWildMet) RpgColors.EmeraldLight else RpgColors.Orange,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 10.sp,
                                )
                                Text(
                                    text = entry.ingredientSummary,
                                    color = if (entry.hasMaterials) RpgColors.Cyan else t.textMuted,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 10.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            when (val payload = entry.payload) {
                                is KnownRecipePayload.FieldCraft -> if (entry.craftableHere) {
                                    RpgPrimaryButton(
                                        text = "Craft",
                                        compact = true,
                                        onClick = { viewModel.craftSupply(payload.def.id) },
                                        modifier = Modifier.heightIn(min = 48.dp).testTag("book_craft_${entry.id}"),
                                    )
                                } else {
                                    RpgOutlineButton(
                                        text = "Details",
                                        compact = true,
                                        onClick = { openEntryInspector() },
                                        modifier = Modifier.heightIn(min = 48.dp),
                                    )
                                }
                                is KnownRecipePayload.Smelt -> if (entry.craftableHere) {
                                    RpgPrimaryButton(
                                        text = "Smelt",
                                        compact = true,
                                        onClick = { viewModel.smelt(payload.def.id) },
                                        modifier = Modifier.heightIn(min = 48.dp).testTag("book_craft_${entry.id}"),
                                    )
                                } else {
                                    RpgOutlineButton(
                                        text = "Details",
                                        compact = true,
                                        onClick = { openEntryInspector() },
                                        modifier = Modifier.heightIn(min = 48.dp),
                                    )
                                }
                                is KnownRecipePayload.Transmute -> if (entry.craftableHere) {
                                    RpgPrimaryButton(
                                        text = "Make",
                                        compact = true,
                                        onClick = { viewModel.transmuteMaterialsAction(payload.def.id) },
                                        modifier = Modifier.heightIn(min = 48.dp).testTag("book_craft_${entry.id}"),
                                    )
                                } else {
                                    RpgOutlineButton(
                                        text = "Details",
                                        compact = true,
                                        onClick = { openEntryInspector() },
                                        modifier = Modifier.heightIn(min = 48.dp),
                                    )
                                }
                                else -> RpgOutlineButton(
                                    text = "Details",
                                    compact = true,
                                    onClick = { openEntryInspector() },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
