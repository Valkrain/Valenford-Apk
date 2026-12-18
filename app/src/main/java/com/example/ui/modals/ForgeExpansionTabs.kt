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
import com.example.game.GameUiSnapshot
import com.example.game.GameViewModel
import com.example.game.data.*
import com.example.game.engine.*
import com.example.game.model.*
import com.example.ui.inspector.*
import com.example.ui.theme.*
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun MasterworkAndArtificeTab(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
    nearBank: Boolean,
) {
    val t = LocalUiTokens.current
    val player = viewModel.session.player
    var subMode by remember { mutableStateOf("augment") } // "augment" | "transmute" | "artifice" | "perks"

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            RpgTabPill(
                label = "Augment Gear",
                selected = subMode == "augment",
                onClick = { subMode = "augment" },
                modifier = Modifier.testTag("masterwork_sub_augment"),
            )
            RpgTabPill(
                label = "Transmute",
                selected = subMode == "transmute",
                onClick = { subMode = "transmute" },
                modifier = Modifier.testTag("masterwork_sub_transmute"),
            )
            RpgTabPill(
                label = "Artifice",
                selected = subMode == "artifice",
                onClick = { subMode = "artifice" },
                badge = if (uiState.activeAetherWardTimer > 0.0 || uiState.activeConstructTimer > 0.0) "ON" else null,
                modifier = Modifier.testTag("masterwork_sub_artifice"),
            )
            RpgTabPill(
                label = "Perks & Lore",
                selected = subMode == "perks",
                onClick = { subMode = "perks" },
                badge = "${uiState.unlockedCraftingPerks.size}/${CRAFTING_MILESTONE_PERKS.size}",
                modifier = Modifier.testTag("masterwork_sub_perks"),
            )
        }

        when (subMode) {
            "augment" -> AugmentGearView(viewModel, uiState, nearBank)
            "transmute" -> TransmuteView(viewModel, uiState, nearBank)
            "artifice" -> ArtificeView(viewModel, uiState, nearBank)
            else -> PerksAndBlueprintsView(viewModel, uiState)
        }
    }
}

@Composable
private fun AugmentGearView(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
    nearBank: Boolean,
) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    val player = viewModel.session.player
    val gearPool = remember(uiState.revision) {
        buildList {
            addAll(player.equipment.values)
            player.altWeapon?.let { add(it) }
            player.altOffhand?.let { add(it) }
            addAll(player.inventory.filter { it.category == ItemCategory.EQUIPMENT && !it.isUnidentified })
        }.distinctBy { it.id }
    }
    val stationCtx = uiState.stationContext
    val punchStationMet = stationCtx.matchesAny(getPunchSocketRequiredStations())
    val socketStationMet = stationCtx.matchesAny(getSocketGemRequiredStations())
    val quenchStationMet = stationCtx.matchesAny(getQuenchBladeRequiredStations())
    val liningStationMet = stationCtx.matchesAny(getApplyLiningRequiredStations())
    var selectedGearId by remember { mutableStateOf(gearPool.firstOrNull()?.id) }
    val selectedGear = gearPool.firstOrNull { it.id == selectedGearId } ?: gearPool.firstOrNull()
    var lastResult by remember { mutableStateOf<SocketEnhancementResult?>(null) }

    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            RpgPanelCard {
                Text("1. Select Equipment to Modify", color = t.accentText, fontFamily = CinzelFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(Modifier.height(6.dp))
                if (gearPool.isEmpty()) {
                    Text("No identified equipment equipped or in pack.", color = t.textMuted, fontSize = 12.sp)
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        gearPool.forEach { gear ->
                            val isEq = player.equipment.values.any { it.id == gear.id }
                            RpgTabPill(
                                label = gear.name,
                                selected = gear.id == selectedGear?.id,
                                onClick = { selectedGearId = gear.id },
                                badge = if (isEq) "EQ" else null,
                            )
                        }
                    }
                }
            }
        }

        if (selectedGear != null) {
            item {
                RpgPanelCard(
                    modifier = Modifier.clickable {
                        inspector.show(buildItemDetail(selectedGear, player, subtitleOverride = "Masterwork Target Equipment"))
                    },
                    elevated = true,
                    accentBorder = true,
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(selectedGear.name, color = qualityColor(selectedGear.quality, selectedGear.isSuperior), fontFamily = CinzelFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        val gearFocus = ModularCraftFocus.fromWire(selectedGear.craftFocus)
                        if (gearFocus != ModularCraftFocus.BALANCED) {
                            RpgChipBadge(gearFocus.label, RpgColors.Cyan)
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    val socketSummary = if (selectedGear.sockets <= 0) {
                        "Sockets: 0/3 (Punch socket first)"
                    } else {
                        val pips = (0 until selectedGear.sockets).map { idx ->
                            val gId = selectedGear.embeddedGems.getOrNull(idx)
                            if (gId != null) SOCKETABLE_GEMS[gId]?.shortTag ?: "Gem" else "Empty"
                        }
                        "Sockets (${selectedGear.embeddedGems.size}/${selectedGear.sockets}): ${pips.joinToString(" · ") { "[$it]" }}"
                    }
                    Text(socketSummary, color = RpgColors.Gold, fontFamily = JetBrainsMonoFamily, fontSize = 11.sp)
                    selectedGear.quenchedElement?.let { qEl ->
                        Text("Quenched Edge: $qEl (+Elemental)", color = RpgColors.Orange, fontFamily = JetBrainsMonoFamily, fontSize = 11.sp)
                    }
                    selectedGear.liningLabel?.let { lin ->
                        Text("Tailored Lining: $lin", color = RpgColors.Violet, fontFamily = JetBrainsMonoFamily, fontSize = 11.sp)
                    }
                    lastResult?.let { res ->
                        Spacer(Modifier.height(4.dp))
                        Text(res.message, color = if (res.success) RpgColors.EmeraldLight else RpgColors.HpBright, fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Punch Socket Section
            item {
                val bsLv = player.skills[SkillId.BLACKSMITHING] ?: 0.0
                val tinkLv = player.skills[SkillId.TINKERING] ?: 0.0
                val masterLv = max(bsLv, tinkLv)
                val reqLv = when (selectedGear.sockets) { 0 -> 15; 1 -> 35; else -> 55 }
                val metalId = if (selectedGear.sockets >= 2) "mithril_ingot" else "steel_ingot"
                val metalName = if (selectedGear.sockets >= 2) "Mithril Ingot" else "Steel Ingot"
                val coalNeed = if (bsLv >= 50.0) 1 else 2
                val metalHave = getAvailableResourceQty(player, metalId, nearBank)
                val coalHave = getAvailableResourceQty(player, "coal", nearBank)
                val canPunch = punchStationMet && selectedGear.sockets < 3 && masterLv >= reqLv && metalHave >= 1 && coalHave >= coalNeed

                RpgPanelCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("2. Punch Socket (${selectedGear.sockets}/3)", color = t.accentText, fontFamily = CinzelFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                if (!punchStationMet) RpgChipBadge("Needs Anvil/Bench", RpgColors.Orange)
                            }
                            Text(
                                text = if (selectedGear.sockets >= 3) "Maximum 3 sockets forged." else "Req Smithing/Tinkering $reqLv · 1x $metalName ($metalHave) + ${coalNeed}x Coal ($coalHave)",
                                color = if (canPunch) RpgColors.EmeraldLight else t.textMuted,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.5.sp,
                            )
                        }
                        RpgPrimaryButton(
                            text = if (selectedGear.sockets >= 3) "Max" else if (!punchStationMet) "Needs Station" else "Punch",
                            enabled = canPunch,
                            compact = true,
                            onClick = { lastResult = viewModel.punchGearSocket(selectedGear) },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("masterwork_punch_socket"),
                        )
                    }
                }
            }

            // Gem Socketing Section
            item {
                val freeSockets = (selectedGear.sockets - selectedGear.embeddedGems.size).coerceAtLeast(0)
                RpgPanelCard {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("3. Socket Gem (Open Slots: $freeSockets)", color = t.accentText, fontFamily = CinzelFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        if (!socketStationMet) RpgChipBadge("Needs Station", RpgColors.Orange)
                    }
                    Spacer(Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        SOCKETABLE_GEMS.values.forEach { gem ->
                            val have = getAvailableResourceQty(player, gem.templateId, nearBank)
                            val canSocket = socketStationMet && freeSockets > 0 && have >= 1
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(t.radiusSm))
                                    .background(t.bgCanvas.copy(alpha = 0.65f))
                                    .clickable {
                                        val gemItem = createItemFromTemplate(gem.templateId, max(1, have))
                                        inspector.show(
                                            buildItemDetail(
                                                item = gemItem,
                                                player = player,
                                                subtitleOverride = "Socketable Gem · Owned: $have",
                                                extraRows = listOf(
                                                    DetailRow("Socket Bonus", gem.bonusLabel, DetailTone.GOLD),
                                                    DetailRow("Required Station", formatStationsLabel(getSocketGemRequiredStations()), if (socketStationMet) DetailTone.POSITIVE else DetailTone.WARNING),
                                                ),
                                                actions = listOf(
                                                    DetailAction(
                                                        label = if (!socketStationMet) "Needs Crafting Station" else "Socket into ${selectedGear.name}",
                                                        isPrimary = true,
                                                        enabled = canSocket,
                                                    ) {
                                                        lastResult = viewModel.socketGearGem(selectedGear, gem.templateId)
                                                    },
                                                ),
                                            ),
                                        )
                                    }
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${gem.name} (Owned: $have)", color = parseComposeColor(gem.colorHex, t.textPrimary), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text(gem.bonusLabel, color = t.textSecondary, fontFamily = JetBrainsMonoFamily, fontSize = 10.5.sp)
                                }
                                RpgOutlineButton(
                                    text = if (!socketStationMet) "Needs Station" else "Socket",
                                    enabled = canSocket,
                                    compact = true,
                                    onClick = { lastResult = viewModel.socketGearGem(selectedGear, gem.templateId) },
                                    modifier = Modifier.heightIn(min = 48.dp).testTag("socket_gem_${gem.templateId}"),
                                )
                            }
                        }
                    }
                }
            }

            // Weapon Oil Quenching
            val isWeapon = selectedGear.slot == EquipSlot.WEAPON || selectedGear.visuals?.archetype == ItemArchetype.PARRYBLADE
            if (isWeapon) {
                item {
                    RpgPanelCard {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("4. Permanent Blade Quenching", color = RpgColors.Orange, fontFamily = CinzelFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            if (!quenchStationMet) RpgChipBadge("Needs Anvil/Alchemy", RpgColors.Orange)
                        }
                        Spacer(Modifier.height(6.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            BladeOilKind.entries.filter { it != BladeOilKind.NONE && it.templateId != null }.forEach { oil ->
                                val tid = oil.templateId!!
                                val have = getAvailableResourceQty(player, tid, nearBank)
                                val canQuench = quenchStationMet && have >= 1
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(t.radiusSm))
                                        .background(t.bgCanvas.copy(alpha = 0.65f))
                                        .clickable {
                                            val oilItem = createItemFromTemplate(tid, max(1, have))
                                            inspector.show(
                                                buildItemDetail(
                                                    item = oilItem,
                                                    player = player,
                                                    subtitleOverride = "Permanent Quenching Oil · Owned: $have",
                                                    extraRows = listOf(
                                                        DetailRow("Elemental Imbuement", "Permanently infuses ${oil.shortLabel} onto ${selectedGear.name}", DetailTone.WARNING),
                                                        DetailRow("Required Station", formatStationsLabel(getQuenchBladeRequiredStations()), if (quenchStationMet) DetailTone.POSITIVE else DetailTone.WARNING),
                                                    ),
                                                    actions = listOf(
                                                        DetailAction(
                                                            label = if (!quenchStationMet) "Needs Anvil or Alchemy Table" else "Quench ${selectedGear.name}",
                                                            isPrimary = true,
                                                            enabled = canQuench,
                                                        ) {
                                                            lastResult = viewModel.quenchGear(selectedGear, tid)
                                                        },
                                                    ),
                                                ),
                                            )
                                        }
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${oil.label} (Owned: $have)", color = parseComposeColor(oil.colorHex, t.textPrimary), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        Text("Imbues permanent ${oil.shortLabel} element + bonus enchantment", color = t.textMuted, fontSize = 10.5.sp)
                                    }
                                    RpgOutlineButton(
                                        text = if (!quenchStationMet) "Needs Station" else "Quench",
                                        enabled = canQuench,
                                        compact = true,
                                        onClick = { lastResult = viewModel.quenchGear(selectedGear, tid) },
                                        modifier = Modifier.heightIn(min = 48.dp).testTag("quench_${tid}"),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Tailoring Linings
            if (selectedGear.slot in ARMOR_LINING_SLOTS) {
                item {
                    RpgPanelCard {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("4. Tailoring Armor Lining", color = RpgColors.Violet, fontFamily = CinzelFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            if (!liningStationMet) RpgChipBadge("Needs Anvil/Bench", RpgColors.Orange)
                        }
                        Spacer(Modifier.height(6.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            TAILORING_LININGS.values.forEach { lining ->
                                val have = getAvailableResourceQty(player, lining.templateId, nearBank)
                                val canSew = liningStationMet && have >= 1
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(t.radiusSm))
                                        .background(t.bgCanvas.copy(alpha = 0.65f))
                                        .clickable {
                                            val linItem = createItemFromTemplate(lining.templateId, max(1, have))
                                            inspector.show(
                                                buildItemDetail(
                                                    item = linItem,
                                                    player = player,
                                                    subtitleOverride = "Tailored Armor Lining · Owned: $have",
                                                    extraRows = listOf(
                                                        DetailRow("Lining Bonus", lining.summary, DetailTone.MAGIC),
                                                        DetailRow("Required Station", formatStationsLabel(getApplyLiningRequiredStations()), if (liningStationMet) DetailTone.POSITIVE else DetailTone.WARNING),
                                                    ),
                                                    actions = listOf(
                                                        DetailAction(
                                                            label = if (!liningStationMet) "Needs Anvil or Bench" else "Sew onto ${selectedGear.name}",
                                                            isPrimary = true,
                                                            enabled = canSew,
                                                        ) {
                                                            lastResult = viewModel.applyGearLining(selectedGear, lining.templateId)
                                                        },
                                                    ),
                                                ),
                                            )
                                        }
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${lining.name} (Owned: $have)", color = parseComposeColor(lining.colorHex, t.textPrimary), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        Text(lining.summary, color = t.textSecondary, fontFamily = JetBrainsMonoFamily, fontSize = 10.5.sp)
                                    }
                                    RpgOutlineButton(
                                        text = if (!liningStationMet) "Needs Station" else "Sew",
                                        enabled = canSew,
                                        compact = true,
                                        onClick = { lastResult = viewModel.applyGearLining(selectedGear, lining.templateId) },
                                        modifier = Modifier.heightIn(min = 48.dp).testTag("lining_${lining.templateId}"),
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

@Composable
private fun TransmuteView(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
    nearBank: Boolean,
) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    val player = viewModel.session.player
    val alchLv = player.skills[SkillId.ALCHEMY] ?: 0.0
    val stationCtx = uiState.stationContext
    val reqStations = getTransmuteRequiredStations()
    val stationMet = stationCtx.matchesAny(reqStations)

    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            RpgPanelCard(elevated = true, accentBorder = !stationMet) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Alchemical Transmutation", color = t.textTitle, fontFamily = CinzelFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    RpgChipBadge(if (stationMet) "Alchemy Table Ready" else "Needs Alchemy Table", if (stationMet) RpgColors.EmeraldLight else RpgColors.Orange)
                }
                Text(
                    text = if (stationMet) {
                        "Alchemy ${alchLv.roundToInt()} · Lv 50 unlocks 25% double yield, Lv 100 preserves 30% of catalysts."
                    } else {
                        "Visit an Alchemy Table in town or at your Homestead to perform Alchemical Transmutations."
                    },
                    color = if (stationMet) t.textMuted else RpgColors.Orange,
                    fontSize = 11.sp,
                )
            }
        }
        items(TRANSMUTE_RULES, key = { it.id }) { rule ->
            val inHave = getAvailableResourceQty(player, rule.inputId, nearBank)
            val secHave = rule.secondaryId?.let { getAvailableResourceQty(player, it, nearBank) } ?: 999
            val canMake = stationMet && alchLv >= rule.minAlchemy && inHave >= rule.inputQty && (rule.secondaryId == null || secHave >= rule.secondaryQty)

            RpgPanelCard(
                modifier = Modifier.clickable {
                    inspector.show(
                        buildTransmuteDetail(
                            rule = rule,
                            player = player,
                            nearBank = nearBank,
                            actions = listOf(
                                DetailAction(
                                    label = if (!stationMet) "Needs Alchemy Table" else "Transmute",
                                    isPrimary = true,
                                    enabled = canMake,
                                ) {
                                    viewModel.transmuteMaterialsAction(rule.id)
                                },
                            ),
                            stationCtx = stationCtx,
                        ),
                    )
                },
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(rule.title, color = t.textPrimary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, modifier = Modifier.weight(1f, fill = false))
                            RpgChipBadge(rule.category, RpgColors.Violet)
                        }
                        Text(rule.summary, color = RpgColors.Cyan, fontFamily = JetBrainsMonoFamily, fontSize = 10.5.sp)
                        val statusLine = buildString {
                            append("Alch ${rule.minAlchemy.toInt()}+ · ${rule.inputName} $inHave/${rule.inputQty}")
                            if (rule.secondaryId != null) append(" · ${rule.secondaryName} $secHave/${rule.secondaryQty}")
                        }
                        Text(statusLine, color = if (canMake) RpgColors.EmeraldLight else RpgColors.HpBright, fontFamily = JetBrainsMonoFamily, fontSize = 10.sp)
                    }
                    RpgPrimaryButton(
                        text = if (!stationMet) "Needs Table" else "Transmute",
                        enabled = canMake,
                        compact = true,
                        onClick = { viewModel.transmuteMaterialsAction(rule.id) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("transmute_${rule.id}"),
                    )
                }
            }
        }
    }
}

@Composable
private fun ArtificeView(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
    nearBank: Boolean,
) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    val player = viewModel.session.player
    val tinkLv = player.skills[SkillId.TINKERING] ?: 0.0
    val wardCount = getInventoryResourceQty(player, "artificer_ward_core")
    val constructCount = getInventoryResourceQty(player, "construct_automaton_core")

    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            RpgPanelCard(elevated = true) {
                Text("Artificer Wards & Clockwork Constructs", color = t.textTitle, fontFamily = CinzelFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(
                    text = "Tinkering ${tinkLv.roundToInt()} · Craft Artificer Cores in Field Craft (Tinkering) or purchase from wandering caravans.",
                    color = t.textMuted,
                    fontSize = 11.sp,
                )
            }
        }
        item {
            RpgPanelCard(
                modifier = Modifier.clickable {
                    val wardItem = createItemFromTemplate("artificer_ward_core", max(1, wardCount))
                    inspector.show(
                        buildItemDetail(
                            item = wardItem,
                            player = player,
                            subtitleOverride = "Artifice Deployment · In Pack: $wardCount",
                            extraRows = if (uiState.activeAetherWardTimer > 0.0) {
                                listOf(DetailRow("Active Shield", "${uiState.activeAetherWardShield.roundToInt()}/${uiState.activeAetherWardMax.roundToInt()} (${ceil(uiState.activeAetherWardTimer).toInt()}s)", DetailTone.POSITIVE))
                            } else emptyList(),
                            actions = listOf(
                                DetailAction("Deploy Ward", isPrimary = true, enabled = wardCount >= 1 && !uiState.isDead) {
                                    viewModel.deployAetherWard()
                                },
                            ),
                        ),
                    )
                },
                accentBorder = uiState.activeAetherWardTimer > 0.0,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Aether Ward Core (In Pack: $wardCount)", color = RpgColors.Cyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Projects a kinetic rune barrier that absorbs incoming damage before your HP.", color = t.textSecondary, fontSize = 11.sp)
                        if (uiState.activeAetherWardTimer > 0.0) {
                            Text(
                                text = "ACTIVE: ${uiState.activeAetherWardShield.roundToInt()}/${uiState.activeAetherWardMax.roundToInt()} Shield (${ceil(uiState.activeAetherWardTimer).toInt()}s)",
                                color = RpgColors.EmeraldLight,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    RpgPrimaryButton(
                        text = "Deploy Ward",
                        enabled = wardCount >= 1 && !uiState.isDead,
                        compact = true,
                        onClick = { viewModel.deployAetherWard() },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("artifice_deploy_ward"),
                    )
                }
            }
        }
        item {
            RpgPanelCard(
                modifier = Modifier.clickable {
                    val botItem = createItemFromTemplate("construct_automaton_core", max(1, constructCount))
                    inspector.show(
                        buildItemDetail(
                            item = botItem,
                            player = player,
                            subtitleOverride = "Artifice Deployment · In Pack: $constructCount",
                            extraRows = if (uiState.activeConstructTimer > 0.0) {
                                listOf(DetailRow("Active Construct", "${uiState.activeConstructName ?: "Clockwork Sentinel"} (${ceil(uiState.activeConstructTimer).toInt()}s)", DetailTone.POSITIVE))
                            } else emptyList(),
                            actions = listOf(
                                DetailAction("Activate Construct", isPrimary = true, enabled = constructCount >= 1 && !uiState.isDead) {
                                    viewModel.summonClockworkConstruct()
                                },
                            ),
                        ),
                    )
                },
                accentBorder = uiState.activeConstructTimer > 0.0,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Clockwork Sentinel Core (In Pack: $constructCount)", color = RpgColors.Gold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Deploys an autonomous brass turret drone that fires arcane bolts at nearby foes.", color = t.textSecondary, fontSize = 11.sp)
                        if (uiState.activeConstructTimer > 0.0) {
                            Text(
                                text = "ACTIVE: ${uiState.activeConstructName ?: "Clockwork Sentinel"} (${ceil(uiState.activeConstructTimer).toInt()}s)",
                                color = RpgColors.EmeraldLight,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    RpgPrimaryButton(
                        text = "Activate",
                        enabled = constructCount >= 1 && !uiState.isDead,
                        compact = true,
                        onClick = { viewModel.summonClockworkConstruct() },
                        modifier = Modifier.heightIn(min = 48.dp).testTag("artifice_summon_construct"),
                    )
                }
            }
        }
        if (nearBank && (getAvailableResourceQty(player, "artificer_ward_core", true) > wardCount || getAvailableResourceQty(player, "construct_automaton_core", true) > constructCount)) {
            item {
                RpgPanelCard {
                    Text("Tip: Cores stored in the Guild Bank must be withdrawn to your Pack before field deployment.", color = RpgColors.Gold, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun PerksAndBlueprintsView(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    val player = viewModel.session.player

    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            RpgPanelCard(elevated = true) {
                Text("Rare Discovered Blueprints (${uiState.discoveredBlueprints.size}/${RARE_DISCOVERY_BLUEPRINTS.size})", color = RpgColors.Gold, fontFamily = CinzelFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text("Find scrolls from Dungeon Explorers, Lore Shrines, Tier 2+ Chests, Realm Bosses, or Scholar Lyris.", color = t.textMuted, fontSize = 10.5.sp)
            }
        }
        items(RARE_DISCOVERY_BLUEPRINTS, key = { it.blueprintId }) { rare ->
            val unlocked = rare.blueprintId in uiState.discoveredBlueprints
            RpgPanelCard(
                modifier = Modifier.clickable {
                    if (unlocked) {
                        inspector.show(
                            buildForgeBlueprintDetail(
                                bp = rare.blueprint,
                                selectedMat = rare.blueprint.allowedMaterials.first(),
                                player = player,
                                nearBank = false,
                                isRare = true,
                            ),
                        )
                    } else {
                        inspector.show(
                            buildGenericInfoDetail(
                                title = rare.title,
                                subtitle = "Uncharted Rare Blueprint",
                                accentHex = "#E5B94C",
                                monogram = "★",
                                badges = listOf(DetailBadge("Hidden Discovery", "#94A3B8")),
                                paragraphs = listOf(
                                    rare.blueprint.description,
                                    "Recovery Leads: Uncover this blueprint from Dungeon Explorers, Lore Shrines, Tier 2+ Chests, Realm Bosses, or Scholar Lyris.",
                                ),
                            ),
                        )
                    }
                },
                accentBorder = unlocked,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(rare.title, color = if (unlocked) RpgColors.Gold else t.textSecondary, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                        Text(rare.blueprint.description, color = t.textMuted, fontSize = 10.5.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    RpgChipBadge(if (unlocked) "UNLOCKED" else "HIDDEN", if (unlocked) RpgColors.EmeraldLight else t.textDim)
                }
            }
        }
        item {
            RpgPanelCard(elevated = true) {
                Text("Crafting Milestone Perks (${uiState.unlockedCraftingPerks.size}/${CRAFTING_MILESTONE_PERKS.size})", color = t.accentText, fontFamily = CinzelFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text("Reach skill thresholds 25, 50, 75, and 100 across crafting professions to unlock permanent mastery bonuses.", color = t.textMuted, fontSize = 10.5.sp)
            }
        }
        items(CRAFTING_MILESTONE_PERKS, key = { it.id }) { perk ->
            val currentLv = (player.skills[perk.skillId] ?: 0.0).toInt()
            val unlocked = perk.id in uiState.unlockedCraftingPerks || currentLv >= perk.requiredLevel
            RpgPanelCard(
                modifier = Modifier.clickable {
                    inspector.show(
                        buildGenericInfoDetail(
                            title = perk.title,
                            subtitle = "${getSkillDisplayName(perk.skillId)} Level ${perk.requiredLevel} Milestone Perk",
                            accentHex = if (unlocked) "#34D399" else "#E5B94C",
                            monogram = "⚒",
                            badges = listOf(
                                DetailBadge(if (unlocked) "Active" else "Progress $currentLv/${perk.requiredLevel}", if (unlocked) "#34D399" else "#38BDF8"),
                            ),
                            paragraphs = listOf(perk.summary),
                            sections = listOf(
                                DetailSection(
                                    heading = "Unlock Requirements",
                                    rows = listOf(
                                        DetailRow("Discipline", getSkillDisplayName(perk.skillId), DetailTone.ACCENT),
                                        DetailRow("Threshold", "Level ${perk.requiredLevel} (Current: $currentLv)", if (unlocked) DetailTone.POSITIVE else DetailTone.WARNING),
                                    ),
                                ),
                            ),
                        ),
                    )
                },
                accentBorder = unlocked,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("${perk.title} (${getSkillDisplayName(perk.skillId)} ${perk.requiredLevel})", color = if (unlocked) RpgColors.EmeraldLight else t.textPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Text(perk.summary, color = t.textSecondary, fontSize = 10.5.sp)
                    }
                    RpgChipBadge(if (unlocked) "ACTIVE" else "$currentLv/${perk.requiredLevel}", if (unlocked) RpgColors.EmeraldLight else t.textDim)
                }
            }
        }
    }
}
