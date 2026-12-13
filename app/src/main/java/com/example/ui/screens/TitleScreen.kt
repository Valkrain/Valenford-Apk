package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.data.*
import com.example.game.model.*
import com.example.ui.canvas.PaperdollCanvas
import com.example.ui.inspector.*
import com.example.ui.theme.*
import kotlin.random.Random

private val HERO_FIRST_NAMES_M = listOf("Alden", "Garrick", "Rowan", "Torvald", "Bram", "Caelum", "Kaelen", "Dorian", "Orin", "Theron")
private val HERO_FIRST_NAMES_F = listOf("Elara", "Lyra", "Freya", "Seraphina", "Astrid", "Mirella", "Veyra", "Yara", "Isolde", "Talia")

@Composable
fun TitleScreen(
    saveSlots: List<SaveSlotSummary>,
    activeSaveSlot: Int,
    onContinueSlot: (Int) -> Unit,
    onDeleteSlot: (Int) -> Unit,
    onStartNew: (CharacterAppearance, DifficultyMode, Int) -> Unit,
    onOpenSettings: () -> Unit,
    onReplayCutscene: () -> Unit,
) {
    val t = LocalUiTokens.current
    var step by remember { mutableIntStateOf(0) } // 0 = Welcome, 1 = Appearance, 2 = Starting Path & Difficulty
    var pendingDeleteSlot by remember { mutableStateOf<Int?>(null) }
    var targetSlotIndex by remember(saveSlots, activeSaveSlot) {
        mutableIntStateOf(saveSlots.firstOrNull { !it.occupied }?.slotIndex ?: activeSaveSlot.coerceIn(1, 3))
    }
    var difficulty by remember { mutableStateOf(DifficultyMode.CLASSIC) }

    BackHandler(enabled = step > 0) {
        step = (step - 1).coerceAtLeast(0)
    }

    var name by remember { mutableStateOf("Alden") }
    var gender by remember { mutableStateOf(CharacterGender.MALE) }
    var skinColor by remember { mutableStateOf(SKIN_TONES[2]) }
    var hairStyle by remember { mutableStateOf(HairStyle.SHORT) }
    var hairColor by remember { mutableStateOf(HAIR_COLORS[2]) }
    var facialHair by remember { mutableStateOf(FacialHairStyle.NONE) }
    var eyeColor by remember { mutableStateOf(EYE_COLORS[0]) }
    var showHelm by remember { mutableStateOf(false) }
    var origin by remember { mutableStateOf(CharacterOrigin.WARRIOR) }
    var customSkillA by remember { mutableStateOf(SkillId.SWORDSMANSHIP) }
    var customSkillB by remember { mutableStateOf(SkillId.TAMING) }

    val appearance = remember(name, gender, skinColor, hairStyle, hairColor, facialHair, eyeColor, origin, customSkillA, customSkillB) {
        CharacterAppearance(
            name = name.trim().ifEmpty { "Alden" },
            origin = origin,
            customSkills = if (origin == CharacterOrigin.CUSTOM) customSkillA to customSkillB else null,
            gender = gender,
            skinColor = skinColor,
            hairStyle = hairStyle,
            hairColor = hairColor,
            facialHair = if (gender == CharacterGender.MALE) facialHair else FacialHairStyle.NONE,
            eyeColor = eyeColor,
        )
    }

    val previewLoadout = remember(appearance) { createStarterLoadout(appearance) }
    val previewEquipment = remember(previewLoadout, showHelm) {
        if (showHelm) previewLoadout.equipment else previewLoadout.equipment.filterKeys { it != EquipSlot.HEAD }
    }
    val originBlurb = remember(appearance) { getOriginStoryBlurb(appearance) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(t.bgCanvas, t.bgSurface, t.bgCanvas),
                ),
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        when (step) {
            0 -> WelcomeStep(
                saveSlots = saveSlots,
                activeSaveSlot = activeSaveSlot,
                onContinueSlot = onContinueSlot,
                onNewCharacter = { slotIdx ->
                    targetSlotIndex = slotIdx
                    step = 1
                },
                onOpenSettings = onOpenSettings,
                onReplayCutscene = onReplayCutscene,
                onRequestDeleteSlot = { slotIdx -> pendingDeleteSlot = slotIdx },
            )
            1 -> AppearanceStep(
                name = name,
                onNameChange = { if (it.length <= 18) name = it },
                gender = gender,
                onGenderChange = { g ->
                    gender = g
                    if (g == CharacterGender.FEMALE) facialHair = FacialHairStyle.NONE
                },
                skinColor = skinColor,
                onSkinChange = { skinColor = it },
                hairStyle = hairStyle,
                onHairStyleChange = { hairStyle = it },
                hairColor = hairColor,
                onHairColorChange = { hairColor = it },
                facialHair = facialHair,
                onFacialHairChange = { facialHair = it },
                eyeColor = eyeColor,
                onEyeColorChange = { eyeColor = it },
                showHelm = showHelm,
                onToggleHelm = { showHelm = !showHelm },
                appearance = appearance,
                previewEquipment = previewEquipment,
                onRandomize = {
                    val g = if (Random.nextBoolean()) CharacterGender.MALE else CharacterGender.FEMALE
                    gender = g
                    name = if (g == CharacterGender.MALE) HERO_FIRST_NAMES_M.random() else HERO_FIRST_NAMES_F.random()
                    skinColor = SKIN_TONES.random()
                    hairStyle = HAIR_STYLE_OPTIONS.random().first
                    hairColor = HAIR_COLORS.random()
                    eyeColor = EYE_COLORS.random()
                    facialHair = if (g == CharacterGender.MALE) FACIAL_HAIR_OPTIONS.random().first else FacialHairStyle.NONE
                },
                onBack = { step = 0 },
                onNext = { step = 2 },
            )
            2 -> OriginStep(
                origin = origin,
                onOriginChange = { origin = it },
                difficulty = difficulty,
                onDifficultyChange = { difficulty = it },
                saveSlots = saveSlots,
                targetSlotIndex = targetSlotIndex,
                onTargetSlotChange = { targetSlotIndex = it },
                customSkillA = customSkillA,
                customSkillB = customSkillB,
                onCustomSkillAChange = { picked ->
                    if (picked == customSkillB) customSkillB = customSkillA
                    customSkillA = picked
                },
                onCustomSkillBChange = { picked ->
                    if (picked == customSkillA) customSkillA = customSkillB
                    customSkillB = picked
                },
                appearance = appearance,
                previewEquipment = previewEquipment,
                previewLoadout = previewLoadout,
                originBlurb = originBlurb,
                onBack = { step = 1 },
                onStart = { onStartNew(appearance, difficulty, targetSlotIndex) },
            )
        }
    }

    val deleteTarget = pendingDeleteSlot
    if (deleteTarget != null) {
        val targetInfo = saveSlots.firstOrNull { it.slotIndex == deleteTarget }
        val heroLabel = targetInfo?.characterName?.takeIf { it.isNotBlank() } ?: "Slot $deleteTarget"
        AlertDialog(
            onDismissRequest = { pendingDeleteSlot = null },
            containerColor = t.bgFrame,
            titleContentColor = t.textTitle,
            textContentColor = t.textSecondary,
            title = { Text("Erase Chronicle Slot $deleteTarget?") },
            text = { Text("This permanently deletes $heroLabel and all progress in Save Slot $deleteTarget on this device.") },
            confirmButton = {
                RpgPrimaryButton(
                    text = "Delete Slot $deleteTarget",
                    accentColor = RpgColors.HpRed,
                    onClick = {
                        pendingDeleteSlot = null
                        onDeleteSlot(deleteTarget)
                    },
                    modifier = Modifier.testTag("confirm_delete_save_button"),
                )
            },
            dismissButton = {
                RpgOutlineButton(
                    text = "Cancel",
                    onClick = { pendingDeleteSlot = null },
                )
            },
        )
    }
}

@Composable
private fun WelcomeStep(
    saveSlots: List<SaveSlotSummary>,
    activeSaveSlot: Int,
    onContinueSlot: (Int) -> Unit,
    onNewCharacter: (Int) -> Unit,
    onOpenSettings: () -> Unit,
    onReplayCutscene: () -> Unit,
    onRequestDeleteSlot: (Int) -> Unit,
) {
    val t = LocalUiTokens.current
    val defaultNewSlot = saveSlots.firstOrNull { !it.occupied }?.slotIndex ?: activeSaveSlot.coerceIn(1, 3)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            RpgChipBadge("2.5D RETRO SANDBOX RPG", color = t.accentText)
            Spacer(Modifier.height(10.dp))
            Text(
                text = t.formatTitle("VALENFORD"),
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 36.sp, lineHeight = 40.sp),
                color = t.textTitle,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Chronicles of the Anvil",
                style = MaterialTheme.typography.titleMedium,
                color = t.accent,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Forge custom arms across six living realms, train nineteen skills through action, tame wild beasts, delve hidden dungeons, and shape Valenford's fate.",
                style = MaterialTheme.typography.bodyMedium,
                color = t.textSecondary,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(18.dp))

            SaveSlotChronicleList(
                slots = saveSlots,
                activeSlot = activeSaveSlot,
                onContinueSlot = onContinueSlot,
                onNewInSlot = onNewCharacter,
                onRequestDeleteSlot = onRequestDeleteSlot,
            )

            Spacer(Modifier.height(12.dp))
            RpgPanelCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(14.dp),
            ) {
                RpgOutlineButton(
                    text = "Forge New Character",
                    onClick = { onNewCharacter(defaultNewSlot) },
                    modifier = Modifier.fillMaxWidth().testTag("new_character_button"),
                    leadingIcon = { Icon(Icons.Default.Shield, contentDescription = null) },
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    RpgOutlineButton(
                        text = "Settings",
                        onClick = onOpenSettings,
                        modifier = Modifier.weight(1f).testTag("title_settings_button"),
                        leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    )
                    RpgOutlineButton(
                        text = "Intro Cutscene",
                        onClick = onReplayCutscene,
                        modifier = Modifier.weight(1f).testTag("replay_cutscene_button"),
                        leadingIcon = { Icon(Icons.Default.Replay, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("19 Use-Skills", "6 Realms", "3 Save Slots", "Pet Taming").forEach { tag ->
                    RpgChipBadge(tag, color = t.textSecondary, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun AppearanceStep(
    name: String,
    onNameChange: (String) -> Unit,
    gender: CharacterGender,
    onGenderChange: (CharacterGender) -> Unit,
    skinColor: String,
    onSkinChange: (String) -> Unit,
    hairStyle: HairStyle,
    onHairStyleChange: (HairStyle) -> Unit,
    hairColor: String,
    onHairColorChange: (String) -> Unit,
    facialHair: FacialHairStyle,
    onFacialHairChange: (FacialHairStyle) -> Unit,
    eyeColor: String,
    onEyeColorChange: (String) -> Unit,
    showHelm: Boolean,
    onToggleHelm: () -> Unit,
    appearance: CharacterAppearance,
    previewEquipment: Map<EquipSlot, GameItem>,
    onRandomize: () -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit,
) {
    val t = LocalUiTokens.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(modifier = Modifier.widthIn(max = 620.dp).fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(48.dp).testTag("creator_back_welcome"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Title", tint = t.textPrimary)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(t.formatTitle("Step 1 of 2 · Identity"), style = MaterialTheme.typography.titleMedium, color = t.textTitle)
                    Text("Shape your Valenford traveler", style = MaterialTheme.typography.bodySmall, color = t.textMuted)
                }
                IconButton(
                    onClick = onRandomize,
                    modifier = Modifier.size(48.dp).testTag("creator_randomize_button"),
                ) {
                    Icon(Icons.Default.Casino, contentDescription = "Randomize Appearance", tint = t.accent)
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Portrait + Name & Gender
                RpgPanelCard(modifier = Modifier.fillMaxWidth(), accentBorder = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(116.dp)
                                .clip(RoundedCornerShape(t.radiusMd))
                                .background(t.bgCanvas)
                                .border(1.dp, t.borderDefault, RoundedCornerShape(t.radiusMd)),
                            contentAlignment = Alignment.Center,
                        ) {
                            PaperdollCanvas(
                                appearance = appearance,
                                equipment = previewEquipment,
                                modifier = Modifier.fillMaxSize(),
                            )
                            IconButton(
                                onClick = onToggleHelm,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(36.dp)
                                    .testTag("toggle_helm_preview"),
                            ) {
                                Icon(
                                    if (showHelm) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = "Toggle Helm Preview",
                                    tint = t.accentText,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = name,
                                onValueChange = onNameChange,
                                label = { Text("Adventurer Name", fontSize = 12.sp) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("character_name_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = t.accent,
                                    unfocusedBorderColor = t.borderDefault,
                                    focusedTextColor = t.textPrimary,
                                    unfocusedTextColor = t.textPrimary,
                                    focusedContainerColor = t.bgCanvas,
                                    unfocusedContainerColor = t.bgCanvas,
                                ),
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                RpgOutlineButton(
                                    text = "Male",
                                    selected = gender == CharacterGender.MALE,
                                    compact = true,
                                    onClick = { onGenderChange(CharacterGender.MALE) },
                                    modifier = Modifier.weight(1f).testTag("gender_male_button"),
                                )
                                RpgOutlineButton(
                                    text = "Female",
                                    selected = gender == CharacterGender.FEMALE,
                                    compact = true,
                                    onClick = { onGenderChange(CharacterGender.FEMALE) },
                                    modifier = Modifier.weight(1f).testTag("gender_female_button"),
                                )
                            }
                        }
                    }
                }

                // Hair Style
                RpgPanelCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Hair Style", style = MaterialTheme.typography.titleSmall, color = t.textTitle)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        HAIR_STYLE_OPTIONS.forEach { (style, label) ->
                            RpgTabPill(
                                label = label,
                                selected = hairStyle == style,
                                onClick = { onHairStyleChange(style) },
                            )
                        }
                    }
                }

                // Facial Hair (Male)
                if (gender == CharacterGender.MALE) {
                    RpgPanelCard(modifier = Modifier.fillMaxWidth()) {
                        Text("Facial Hair", style = MaterialTheme.typography.titleSmall, color = t.textTitle)
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            FACIAL_HAIR_OPTIONS.forEach { (fh, label) ->
                                RpgTabPill(
                                    label = label,
                                    selected = facialHair == fh,
                                    onClick = { onFacialHairChange(fh) },
                                )
                            }
                        }
                    }
                }

                // Swatches: Skin, Hair, Eyes
                RpgPanelCard(modifier = Modifier.fillMaxWidth()) {
                    SwatchRow("Skin Tone", SKIN_TONES, skinColor, onSkinChange)
                    Spacer(Modifier.height(10.dp))
                    SwatchRow("Hair Color", HAIR_COLORS, hairColor, onHairColorChange)
                    Spacer(Modifier.height(10.dp))
                    SwatchRow("Eye Color", EYE_COLORS, eyeColor, onEyeColorChange)
                }
            }

            Spacer(Modifier.height(10.dp))
            RpgPrimaryButton(
                text = "Next: Choose Starting Path",
                onClick = onNext,
                modifier = Modifier.fillMaxWidth().testTag("creator_next_origin_button"),
                leadingIcon = { Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null) },
            )
        }
    }
}

@Composable
private fun SwatchRow(
    label: String,
    hexes: List<String>,
    selectedHex: String,
    onSelect: (String) -> Unit,
) {
    val t = LocalUiTokens.current
    Text(label, style = MaterialTheme.typography.labelMedium, color = t.textSecondary)
    Spacer(Modifier.height(6.dp))
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        hexes.forEach { hex ->
            val sel = hex.equals(selectedHex, ignoreCase = true)
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(parseComposeColor(hex))
                    .border(
                        width = if (sel) 3.dp else 1.dp,
                        color = if (sel) t.accent else t.borderStrong,
                        shape = CircleShape,
                    )
                    .clickable { onSelect(hex) },
            )
        }
    }
}

@Composable
private fun OriginStep(
    origin: CharacterOrigin,
    onOriginChange: (CharacterOrigin) -> Unit,
    difficulty: DifficultyMode,
    onDifficultyChange: (DifficultyMode) -> Unit,
    saveSlots: List<SaveSlotSummary>,
    targetSlotIndex: Int,
    onTargetSlotChange: (Int) -> Unit,
    customSkillA: SkillId,
    customSkillB: SkillId,
    onCustomSkillAChange: (SkillId) -> Unit,
    onCustomSkillBChange: (SkillId) -> Unit,
    appearance: CharacterAppearance,
    previewEquipment: Map<EquipSlot, GameItem>,
    previewLoadout: StarterLoadout,
    originBlurb: OriginStoryBlurb,
    onBack: () -> Unit,
    onStart: () -> Unit,
) {
    val t = LocalUiTokens.current
    val inspector = LocalInspectorController.current
    val origins = listOf(
        CharacterOrigin.WARRIOR,
        CharacterOrigin.CASTER,
        CharacterOrigin.CRAFTER,
        CharacterOrigin.MERCHANT,
        CharacterOrigin.CUSTOM,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(modifier = Modifier.widthIn(max = 640.dp).fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp).testTag("creator_back_appearance")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Appearance", tint = t.textPrimary)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(t.formatTitle("Step 2 of 2 · Starting Path"), style = MaterialTheme.typography.titleMedium, color = t.textTitle)
                    Text("All 19 skills remain trainable through use", style = MaterialTheme.typography.bodySmall, color = t.textMuted)
                }
                Spacer(Modifier.size(48.dp))
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Origin selector pills
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    origins.forEach { o ->
                        RpgTabPill(
                            label = o.wire,
                            selected = origin == o,
                            onClick = { onOriginChange(o) },
                            modifier = Modifier.testTag("origin_${o.wire.lowercase()}"),
                        )
                    }
                }

                // Custom 2-skill builder
                if (origin == CharacterOrigin.CUSTOM) {
                    RpgPanelCard(modifier = Modifier.fillMaxWidth(), accentBorder = true) {
                        Text("Pick Two Starting Disciplines (+15 each)", style = MaterialTheme.typography.titleSmall, color = t.textTitle)
                        Spacer(Modifier.height(8.dp))
                        Text("Primary Discipline: ${getSkillDisplayName(customSkillA)}", style = MaterialTheme.typography.labelMedium, color = t.accentText)
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            SKILLS.forEach { sk ->
                                RpgTabPill(
                                    label = sk.name,
                                    selected = customSkillA == sk.id,
                                    onClick = { onCustomSkillAChange(sk.id) },
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("Secondary Discipline: ${getSkillDisplayName(customSkillB)}", style = MaterialTheme.typography.labelMedium, color = t.accentText)
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            SKILLS.forEach { sk ->
                                RpgTabPill(
                                    label = sk.name,
                                    selected = customSkillB == sk.id,
                                    onClick = { onCustomSkillBChange(sk.id) },
                                )
                            }
                        }
                    }
                }

                // Preview & Story Blurb
                RpgPanelCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val activeSkills = previewLoadout.skills.filterValues { it > 0.0 }.entries.sortedByDescending { it.value }
                            inspector.show(
                                buildGenericInfoDetail(
                                    title = "${appearance.name} · ${originBlurb.hookTitle}",
                                    subtitle = "${origin.wire} Origin · Starting Purse ${previewLoadout.gold}g",
                                    accentHex = "#E5B94C",
                                    monogram = origin.wire.take(2).uppercase(),
                                    paragraphs = listOf(originBlurb.arrivalReason),
                                    sections = listOf(
                                        DetailSection(
                                            heading = "Origin Highlights",
                                            rows = buildList {
                                                add(DetailRow("Starting Purse", "${previewLoadout.gold}g", DetailTone.GOLD))
                                                activeSkills.forEach { (sid, lv) ->
                                                    add(DetailRow(getSkillDisplayName(sid), "+${lv.toInt()} Starting Skill", DetailTone.ACCENT))
                                                }
                                            },
                                        ),
                                    ),
                                ),
                            )
                        },
                    accentBorder = true,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(96.dp)
                                .clip(RoundedCornerShape(t.radiusMd))
                                .background(t.bgCanvas)
                                .border(1.dp, t.borderDefault, RoundedCornerShape(t.radiusMd)),
                        ) {
                            PaperdollCanvas(appearance = appearance, equipment = previewEquipment, modifier = Modifier.fillMaxSize())
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${appearance.name} · ${originBlurb.hookTitle}", style = MaterialTheme.typography.titleSmall, color = t.textTitle)
                            Text(originBlurb.arrivalReason, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                            RpgChipBadge("Starting Purse: ${previewLoadout.gold}g", color = RpgColors.Gold)
                        }
                    }
                }

                // Starting Skills & Gear Breakdown
                val activeSkills = previewLoadout.skills.filterValues { it > 0.0 }.entries.sortedByDescending { it.value }
                fun openStartingGearDossier() {
                    inspector.show(
                        buildGenericInfoDetail(
                            title = "${origin.wire} Starting Kit & Skills",
                            subtitle = "${appearance.name} · ${previewLoadout.gold}g Purse",
                            accentHex = "#38BDF8",
                            monogram = "⚔",
                            paragraphs = listOf("Complete breakdown of your starting discipline bonuses, equipped arms, and pack supplies."),
                            sections = listOf(
                                DetailSection(
                                    heading = "Starting Discipline Bonuses",
                                    rows = activeSkills.map { (sid, lv) ->
                                        DetailRow(getSkillDisplayName(sid), "+${lv.toInt()} Levels", DetailTone.POSITIVE)
                                    },
                                ),
                                DetailSection(
                                    heading = "Equipped Starting Gear",
                                    rows = previewLoadout.equipment.entries.map { (slot, item) ->
                                        val stats = buildList {
                                            if ((item.damage ?: 0) > 0) add("DMG ${item.damage}")
                                            if ((item.armor ?: 0) > 0) add("DEF +${item.armor}")
                                            if ((item.magicBonus ?: 0) > 0) add("ARC +${item.magicBonus}")
                                        }.joinToString(" · ")
                                        DetailRow(
                                            label = "${slot.wire.uppercase()}: ${item.name}",
                                            value = stats.ifBlank { item.description.ifBlank { "Starting equipment" } },
                                            tone = DetailTone.ACCENT,
                                        )
                                    },
                                ),
                                DetailSection(
                                    heading = "Pack Supplies (${previewLoadout.inventory.size} entries)",
                                    rows = previewLoadout.inventory.map { item ->
                                        val qtyLabel = if (item.quantity > 1) "${item.quantity}x ${item.name}" else item.name
                                        DetailRow(qtyLabel, item.description.ifBlank { item.category.wire }, DetailTone.NEUTRAL)
                                    },
                                ),
                            ),
                        ),
                    )
                }
                RpgPanelCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { openStartingGearDossier() },
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Starting Skills", style = MaterialTheme.typography.titleSmall, color = t.textTitle)
                        InspectInfoButton(
                            onClick = { openStartingGearDossier() },
                            contentDescription = "Inspect full starting skills and gear",
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        activeSkills.forEach { (sid, lv) ->
                            RpgChipBadge("${getSkillDisplayName(sid)} +${lv.toInt()}", color = t.accentText)
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text("Starting Gear & Supplies", style = MaterialTheme.typography.titleSmall, color = t.textTitle)
                    Spacer(Modifier.height(4.dp))
                    val gearNames = previewLoadout.equipment.values.joinToString(" · ") { it.name }
                    Text(gearNames, style = MaterialTheme.typography.bodySmall, color = t.textSecondary)
                    Spacer(Modifier.height(4.dp))
                    val packSummary = previewLoadout.inventory.joinToString(" · ") {
                        if (it.quantity > 1) "${it.quantity}x ${it.name}" else it.name
                    }
                    Text(packSummary, style = MaterialTheme.typography.bodySmall, color = t.textMuted, maxLines = 3, overflow = TextOverflow.Ellipsis)
                }

                // Difficulty Mode Selector
                DifficultySelectorCard(
                    selected = difficulty,
                    onSelect = onDifficultyChange,
                )

                // Destination Save Slot Selector
                RpgPanelCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Chronicle Save Slot", style = MaterialTheme.typography.titleSmall, color = t.textTitle)
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        (1..3).forEach { idx ->
                            val existing = saveSlots.firstOrNull { it.slotIndex == idx }
                            val label = if (existing?.occupied == true) {
                                "Slot $idx (${existing.characterName})"
                            } else {
                                "Slot $idx (Empty)"
                            }
                            RpgTabPill(
                                label = label,
                                selected = targetSlotIndex == idx,
                                onClick = { onTargetSlotChange(idx) },
                                modifier = Modifier.weight(1f).testTag("target_slot_$idx"),
                            )
                        }
                    }
                    if (saveSlots.firstOrNull { it.slotIndex == targetSlotIndex }?.occupied == true) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Starting in Slot $targetSlotIndex will overwrite that chronicle.",
                            style = MaterialTheme.typography.bodySmall,
                            color = RpgColors.HpBright,
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            RpgPrimaryButton(
                text = "Start ${difficulty.label} Adventure (Slot $targetSlotIndex)",
                onClick = onStart,
                modifier = Modifier.fillMaxWidth().testTag("start_adventure_button"),
                leadingIcon = { Icon(Icons.Default.PlayArrow, contentDescription = null) },
            )
        }
    }
}
