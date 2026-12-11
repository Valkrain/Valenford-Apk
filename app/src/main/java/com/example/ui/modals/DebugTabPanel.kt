package com.example.ui.modals

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameUiSnapshot
import com.example.game.GameViewModel
import com.example.game.data.RESOURCE_ITEMS
import com.example.game.data.getSkillDisplayName
import com.example.game.engine.getDayPhaseInfo
import com.example.game.model.GameSettings
import com.example.game.model.SkillId
import com.example.game.model.WeatherKind
import com.example.game.world.BIOME_META
import com.example.game.world.BIOME_ORDER
import com.example.ui.theme.*
import kotlin.math.roundToInt

private val DEBUG_SOUND_CUES = listOf(
    "anvil_1" to "Anvil 1", "anvil_2" to "Anvil 2", "anvil_3" to "Anvil 3",
    "forge" to "Forge", "smelt" to "Smelt", "sword" to "Swing",
    "hit" to "Hit", "parry" to "Parry", "bow" to "Bow",
    "cast" to "Cast", "heal" to "Heal", "coin" to "Coin",
    "chest" to "Chest", "skillup" to "Skill Up", "landmark" to "Landmark",
    "tame" to "Tame", "fish" to "Fish", "wolf" to "Wolf",
    "wyvern" to "Wyvern", "lich" to "Lich", "voice_torin" to "Torin",
    "voice_lyra" to "Lyra", "death" to "Death", "resurrect" to "Resurrect",
)

@Composable
fun DebugTabPanel(
    viewModel: GameViewModel,
    uiState: GameUiSnapshot,
    settings: GameSettings,
) {
    val t = LocalUiTokens.current
    if (!settings.debugUnlocked) {
        var code by remember { mutableStateOf("") }
        var error by remember { mutableStateOf(false) }
        RpgPanelCard {
            Text("Developer Workbench", color = t.accentText, fontFamily = CinzelFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(Modifier.height(4.dp))
            Text("Enter the Valenford developer passphrase to unlock world telemetry, item spawners, skill sliders, and soundboard.", color = t.textMuted, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = code,
                onValueChange = { code = it; error = false },
                label = { Text("Passphrase") },
                singleLine = true,
                isError = error,
                modifier = Modifier.fillMaxWidth().testTag("debug_passphrase_input"),
            )
            Spacer(Modifier.height(8.dp))
            RpgPrimaryButton(
                text = "Unlock Workbench",
                compact = true,
                onClick = { error = !viewModel.unlockDebug(code) },
                modifier = Modifier.testTag("debug_unlock_button"),
            )
            if (error) {
                Spacer(Modifier.height(4.dp))
                Text("Incorrect passphrase.", color = RpgColors.HpBright, fontSize = 11.sp)
            }
        }
        return
    }

    val player = viewModel.session.player
    val dayInfo = getDayPhaseInfo(uiState.timeOfDay)
    val itemIds = remember { RESOURCE_ITEMS.keys.sorted() }
    var selectedItemId by remember { mutableStateOf(itemIds.firstOrNull() ?: "iron_ingot") }

    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // World Clock & Weather
        item {
            RpgPanelCard {
                Text("World Clock & Weather (${dayInfo.clock} · ${uiState.weather.wire})", color = t.accentText, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    RpgOutlineButton("Dawn", { viewModel.debugSetTimeOfDay(0.24) }, compact = true)
                    RpgOutlineButton("Noon", { viewModel.debugSetTimeOfDay(0.50) }, compact = true)
                    RpgOutlineButton("Dusk", { viewModel.debugSetTimeOfDay(0.76) }, compact = true)
                    RpgOutlineButton("Midnight", { viewModel.debugSetTimeOfDay(0.02) }, compact = true)
                    RpgOutlineButton("+2h", { viewModel.debugAdvanceTime(2.0) }, compact = true)
                    RpgOutlineButton(
                        text = if (uiState.freezeTime) "Unfreeze" else "Freeze",
                        selected = uiState.freezeTime,
                        compact = true,
                        onClick = { viewModel.debugToggleFreezeTime() },
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    WeatherKind.entries.forEach { w ->
                        RpgOutlineButton(
                            text = w.wire.replaceFirstChar { it.uppercase() },
                            selected = uiState.weather == w,
                            compact = true,
                            onClick = { viewModel.debugSetWeather(w) },
                        )
                    }
                }
            }
        }

        // Player Quick Actions
        item {
            RpgPanelCard {
                Text("Player Actions & Telemetry", color = t.accentText, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    RpgPrimaryButton("Full Restore", { viewModel.debugFullRestore() }, compact = true)
                    RpgOutlineButton("+1000g", { viewModel.debugPatchPlayerVitals(gold = player.gold + 1000) }, compact = true)
                    RpgOutlineButton("+250 Fame", { viewModel.debugPatchPlayerVitals(fame = player.fame + 250) }, compact = true)
                    RpgOutlineButton("All Spells", { viewModel.debugLearnAllSpells() }, compact = true)
                    RpgOutlineButton("GM Gear", { viewModel.debugSpawnGmGear() }, compact = true)
                    RpgOutlineButton("Reveal Zone", { viewModel.debugRevealZone() }, compact = true)
                    RpgOutlineButton("Replay Intro", { viewModel.debugReplayCutscene() }, compact = true)
                }
            }
        }

        // Realm Teleporter
        item {
            RpgPanelCard {
                Text("Teleport Realm", color = t.accentText, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    BIOME_ORDER.forEach { bId ->
                        RpgOutlineButton(
                            text = BIOME_META[bId]?.name ?: bId.wire,
                            selected = uiState.currentZone == bId,
                            compact = true,
                            onClick = { viewModel.debugTeleportZone(bId) },
                        )
                    }
                }
            }
        }

        // Item Spawner
        item {
            RpgPanelCard {
                Text("Spawn Pack Item", color = t.accentText, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    itemIds.take(30).forEach { id ->
                        RpgTabPill(label = RESOURCE_ITEMS[id]?.name ?: id, selected = selectedItemId == id, onClick = { selectedItemId = id })
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RpgPrimaryButton("Give x1", { viewModel.debugGiveItem(selectedItemId, 1) }, compact = true)
                    RpgOutlineButton("Give x10", { viewModel.debugGiveItem(selectedItemId, 10) }, compact = true)
                }
            }
        }

        // Skills Quick Set
        item {
            RpgPanelCard {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Skills (All 19)", color = t.accentText, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        RpgOutlineButton("All 50", { viewModel.debugSetAllSkills(50.0) }, compact = true)
                        RpgOutlineButton("All 100", { viewModel.debugSetAllSkills(100.0) }, compact = true)
                    }
                }
            }
        }
        items(SkillId.entries, key = { it.name }) { sId ->
            val cur = (player.skills[sId] ?: 0.0).roundToInt()
            SettingSliderRow(getSkillDisplayName(sId), cur, 0..100, "") { lvl ->
                viewModel.debugSetSkill(sId, lvl.toDouble())
            }
        }

        // Soundboard (24 Cues)
        item {
            RpgPanelCard {
                Text("Procedural Audio Soundboard", color = t.accentText, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                Spacer(Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    DEBUG_SOUND_CUES.chunked(4).forEach { row ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            row.forEach { (cue, label) ->
                                RpgOutlineButton(
                                    text = label,
                                    compact = true,
                                    onClick = { viewModel.debugPlaySoundCue(cue) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
