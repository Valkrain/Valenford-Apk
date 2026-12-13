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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameUiSnapshot
import com.example.game.GameViewModel
import com.example.ui.canvas.ItemSpriteCanvas
import com.example.ui.inspector.*
import com.example.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun BankModal(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
    onClose: () -> Unit,
) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    val player = viewModel.session.player
    var activeTab by remember { mutableStateOf("pack") }
    val packItems = remember(uiState.revision) { player.inventory.toList() }
    val bankItems = remember(uiState.revision) { player.bankItems.toList() }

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
                            text = t.formatTitle("Valenford Guild Bank"),
                            color = t.textTitle,
                            fontFamily = t.displayFontFamily(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                        )
                        Text(
                            text = "Carry Weight: ${uiState.carryWeightLb.roundToInt()}/${uiState.maxCarryWeightLb} lb · Vault Items: ${bankItems.size}",
                            color = t.textMuted,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 10.5.sp,
                        )
                    }
                    IconButton(onClick = onClose, modifier = Modifier.testTag("bank_close_button")) {
                        Icon(Icons.Default.Close, contentDescription = "Close Bank", tint = t.textSecondary)
                    }
                }

                // Quick Bulk Deposit Actions
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    RpgPrimaryButton(
                        text = "Store All Materials",
                        compact = true,
                        onClick = { viewModel.depositAllMaterials() },
                        modifier = Modifier.weight(1f).testTag("bank_deposit_materials"),
                    )
                    RpgOutlineButton(
                        text = "Stack Matching",
                        compact = true,
                        onClick = { viewModel.depositMatchingStacks() },
                        modifier = Modifier.weight(1f).testTag("bank_deposit_matching"),
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RpgTabPill("Your Pack", activeTab == "pack", { activeTab = "pack" }, modifier = Modifier.testTag("bank_tab_pack"), badge = "${packItems.size}")
                    RpgTabPill("Bank Vault", activeTab == "vault", { activeTab = "vault" }, modifier = Modifier.testTag("bank_tab_vault"), badge = "${bankItems.size}")
                }

                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    if (activeTab == "pack") {
                        if (packItems.isEmpty()) {
                            item { Text("Your pack is empty.", color = t.textMuted, fontSize = 12.sp) }
                        } else {
                            items(packItems, key = { "bp_${it.id}" }) { item ->
                                RpgPanelCard(
                                    modifier = Modifier.clickable {
                                        inspector.show(
                                            buildItemDetail(
                                                item = item,
                                                player = player,
                                                subtitleOverride = "Pack Item · Ready to Store",
                                                actions = listOf(
                                                    DetailAction(if (item.locked) "Unlock" else "Lock") { viewModel.toggleLockItem(item) },
                                                    DetailAction("Store in Vault", isPrimary = true, enabled = !item.locked) { viewModel.depositBank(item) },
                                                ),
                                            ),
                                        )
                                    },
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        ItemSpriteCanvas(item.visuals, Modifier.size(32.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (item.quantity > 1) "${item.name} x${item.quantity}" else item.name,
                                                color = qualityColor(item.quality, item.isSuperior),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.5.sp,
                                            )
                                            Text(item.category.wire.uppercase(), color = t.textDim, fontFamily = JetBrainsMonoFamily, fontSize = 9.5.sp)
                                        }
                                        RpgOutlineButton(
                                            text = if (item.locked) "Locked" else "Lock",
                                            selected = item.locked,
                                            compact = true,
                                            onClick = { viewModel.toggleLockItem(item) },
                                        )
                                        RpgPrimaryButton(
                                            text = "Store",
                                            enabled = !item.locked,
                                            compact = true,
                                            onClick = { viewModel.depositBank(item) },
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        if (bankItems.isEmpty()) {
                            item { Text("Your Guild Vault is empty. Materials stored here are automatically usable at Valenford's Forge.", color = t.textMuted, fontSize = 12.sp) }
                        } else {
                            items(bankItems, key = { "bv_${it.id}" }) { item ->
                                RpgPanelCard(
                                    modifier = Modifier.clickable {
                                        inspector.show(
                                            buildItemDetail(
                                                item = item,
                                                player = player,
                                                subtitleOverride = "Guild Vault Storage",
                                                actions = listOf(
                                                    DetailAction("Withdraw to Pack", isPrimary = true) { viewModel.withdrawBank(item) },
                                                ),
                                            ),
                                        )
                                    },
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        ItemSpriteCanvas(item.visuals, Modifier.size(32.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (item.quantity > 1) "${item.name} x${item.quantity}" else item.name,
                                                color = qualityColor(item.quality, item.isSuperior),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.5.sp,
                                            )
                                            Text(buildItemStatsLine(item).ifEmpty { item.category.wire.uppercase() }, color = t.textMuted, fontFamily = JetBrainsMonoFamily, fontSize = 10.sp)
                                        }
                                        RpgPrimaryButton(
                                            text = "Withdraw",
                                            compact = true,
                                            onClick = { viewModel.withdrawBank(item) },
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
