package com.example.ui.modals

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameUiSnapshot
import com.example.game.GameViewModel
import com.example.game.data.MERCHANT_CATALOGS
import com.example.game.data.createItemFromTemplate
import com.example.game.engine.getEffectiveBuyPrice
import com.example.game.engine.getEffectiveSellPrice
import com.example.game.model.MarketKind
import com.example.game.model.SkillId
import com.example.ui.canvas.MagicItemSpriteCanvas
import com.example.ui.inspector.*
import com.example.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun MarketModal(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
    onClose: () -> Unit,
) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    val session = viewModel.session
    val player = session.player
    val merchant = uiState.activeMerchantNpc
    val marketKind = merchant?.opensMarket ?: MarketKind.SMITH_SUPPLY
    val activeSeason = com.example.game.data.getSeasonForDay(session.dayCount)
    val catalogIds = if (marketKind == MarketKind.FESTIVAL_STALL) {
        com.example.game.data.getFestivalStallCatalog(activeSeason)
    } else {
        MERCHANT_CATALOGS[marketKind] ?: MERCHANT_CATALOGS.getValue(MarketKind.SMITH_SUPPLY)
    }
    var tab by remember { mutableStateOf("buy") }
    val activeEvt = session.economy.activeEvent
    val mercLvl = (player.skills[SkillId.MERCANTILE] ?: 0.0).roundToInt()
    val civicPerks = remember(uiState.reputation) { com.example.game.data.getCivicReputationPerks(uiState.reputation) }
    val tradePerkNote = when {
        civicPerks.buyPriceModifier < -0.001 -> {
            val discPct = (-civicPerks.buyPriceModifier * 100).roundToInt()
            " · ${civicPerks.civicTitle ?: "Respected"} (-$discPct% Buy)"
        }
        civicPerks.buyPriceModifier > 0.001 -> {
            val surPct = (civicPerks.buyPriceModifier * 100).roundToInt()
            " · Low Rep (+$surPct% Tax)"
        }
        else -> ""
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.68f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.fillMaxSize().widthIn(max = 680.dp),
            shape = RoundedCornerShape(t.radiusLg),
            color = t.modalBg,
            border = BorderStroke(1.5.dp, t.accentBorder),
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = t.formatTitle(merchant?.name ?: "Valenford Market"),
                            color = t.textTitle,
                            fontFamily = t.displayFontFamily(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                        )
                        Text(
                            text = "Gold: ${player.gold}g · Mercantile $mercLvl$tradePerkNote",
                            color = RpgColors.Gold,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp,
                        )
                    }
                    IconButton(onClick = onClose, modifier = Modifier.size(48.dp).testTag("market_close_button")) {
                        Icon(Icons.Default.Close, contentDescription = "Close Market", tint = t.textSecondary)
                    }
                }

                if (activeEvt != null) {
                    RpgPanelCard(
                        modifier = Modifier.clickable {
                            inspector.show(
                                buildGenericInfoDetail(
                                    title = "Market Event: ${activeEvt.title}",
                                    subtitle = "Realm Economy Shift",
                                    accentHex = "#E5B94C",
                                    monogram = "⚖",
                                    paragraphs = listOf(activeEvt.description),
                                ),
                            )
                        },
                        elevated = true,
                        accentBorder = true,
                        contentPadding = PaddingValues(8.dp),
                    ) {
                        Text("Market Event: ${activeEvt.title}", color = RpgColors.Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(activeEvt.description, color = t.textSecondary, fontSize = 11.sp)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RpgTabPill("Buy Goods", tab == "buy", { tab = "buy" }, modifier = Modifier.testTag("market_tab_buy"), badge = "${catalogIds.size}")
                    RpgTabPill("Sell Pack", tab == "sell", { tab = "sell" }, modifier = Modifier.testTag("market_tab_sell"), badge = "${player.inventory.size}")
                }

                if (tab == "buy") {
                    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        items(catalogIds, key = { it }) { templateId ->
                            val sample = remember(templateId) { createItemFromTemplate(templateId, 1) }
                            val price = getEffectiveBuyPrice(session, sample, merchant?.id)
                            val canBuy1 = player.gold >= price
                            val canBuy5 = sample.stackable && player.gold >= price * 5
                            RpgPanelCard(
                                modifier = Modifier.clickable {
                                    inspector.show(
                                        buildItemDetail(
                                            item = sample,
                                            player = player,
                                            subtitleOverride = "${merchant?.name ?: "Merchant"} Stock · ${price}g each",
                                            extraRows = listOf(DetailRow("Effective Buy Price", "${price}g each (Mercantile $mercLvl)", DetailTone.GOLD)),
                                            actions = buildList {
                                                add(DetailAction("Buy 1 (${price}g)", isPrimary = true, enabled = canBuy1) { viewModel.buyMarket(templateId, 1) })
                                                if (sample.stackable) {
                                                    add(DetailAction("Buy x5 (${price * 5}g)", enabled = canBuy5) { viewModel.buyMarket(templateId, 5) })
                                                }
                                            },
                                        ),
                                    )
                                },
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    MagicItemSpriteCanvas(sample.visuals, sample.templateId, Modifier.size(34.dp))
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(sample.name, color = t.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(sample.description, color = t.textMuted, fontSize = 10.5.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        Text("${price}g each", color = RpgColors.Gold, fontFamily = JetBrainsMonoFamily, fontSize = 11.sp)
                                    }
                                    RpgPrimaryButton(
                                        text = "Buy",
                                        enabled = canBuy1,
                                        compact = true,
                                        onClick = { viewModel.buyMarket(templateId, 1) },
                                        modifier = Modifier.testTag("market_buy_$templateId"),
                                    )
                                    if (sample.stackable) {
                                        RpgOutlineButton(
                                            text = "x5",
                                            enabled = canBuy5,
                                            compact = true,
                                            onClick = { viewModel.buyMarket(templateId, 5) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        RpgOutlineButton(
                            text = "Sell Fish",
                            compact = true,
                            onClick = { viewModel.sellMarketBatch("fish") },
                            modifier = Modifier.weight(1f).testTag("market_sell_fish_batch"),
                        )
                        RpgOutlineButton(
                            text = "Sell Trash",
                            compact = true,
                            onClick = { viewModel.sellMarketBatch("trash") },
                            modifier = Modifier.weight(1f).testTag("market_sell_trash_batch"),
                        )
                        RpgOutlineButton(
                            text = "Sell Gear",
                            compact = true,
                            onClick = { viewModel.sellMarketBatch("standard_gear") },
                            modifier = Modifier.weight(1f).testTag("market_sell_gear_batch"),
                        )
                    }
                    val packItems = remember(uiState.revision) { player.inventory.toList() }
                    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        if (packItems.isEmpty()) {
                            item { Text("Your pack is empty.", color = t.textMuted, fontSize = 12.sp) }
                        } else {
                            items(packItems, key = { it.id }) { item ->
                                val unitSell = getEffectiveSellPrice(session, item, merchant?.id)
                                RpgPanelCard(
                                    modifier = Modifier.clickable {
                                        inspector.show(
                                            buildItemDetail(
                                                item = item,
                                                player = player,
                                                subtitleOverride = "Pack Item · Sells for ${unitSell}g each",
                                                extraRows = listOf(
                                                    DetailRow("Sell Appraisal", "${unitSell}g each (${unitSell * item.quantity}g full stack)", DetailTone.GOLD),
                                                ),
                                                actions = buildList {
                                                    add(DetailAction(if (item.locked) "Unlock" else "Lock") { viewModel.toggleLockItem(item) })
                                                    add(DetailAction("Sell 1 (${unitSell}g)", isPrimary = true, enabled = !item.locked) { viewModel.sellMarket(item, 1) })
                                                    if (item.quantity > 1) {
                                                        add(DetailAction("Sell All (${unitSell * item.quantity}g)", enabled = !item.locked) { viewModel.sellMarket(item, item.quantity) })
                                                    }
                                                },
                                            ),
                                        )
                                    },
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        MagicItemSpriteCanvas(item.visuals, item.templateId, Modifier.size(34.dp))
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = if (item.quantity > 1) "${item.name} x${item.quantity}" else item.name,
                                                color = qualityColor(item.quality, item.isSuperior),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.5.sp,
                                            )
                                            Text("Sell: ${unitSell}g each", color = RpgColors.Gold, fontFamily = JetBrainsMonoFamily, fontSize = 10.5.sp)
                                        }
                                        RpgOutlineButton(
                                            text = if (item.locked) "Locked" else "Lock",
                                            selected = item.locked,
                                            compact = true,
                                            onClick = { viewModel.toggleLockItem(item) },
                                        )
                                        RpgPrimaryButton(
                                            text = "Sell 1",
                                            enabled = !item.locked,
                                            compact = true,
                                            onClick = { viewModel.sellMarket(item, 1) },
                                        )
                                        if (item.quantity > 1) {
                                            RpgOutlineButton(
                                                text = "All",
                                                enabled = !item.locked,
                                                compact = true,
                                                onClick = { viewModel.sellMarket(item, item.quantity) },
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
}
