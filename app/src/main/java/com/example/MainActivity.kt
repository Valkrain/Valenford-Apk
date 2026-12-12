package com.example

import android.media.AudioManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.ActiveModal
import com.example.game.CharacterTab
import com.example.game.GameViewModel
import com.example.game.ScreenMode
import com.example.ui.modals.*
import com.example.ui.screens.GameHudScreen
import com.example.ui.screens.OpeningCutscene
import com.example.ui.screens.TitleScreen
import com.example.ui.theme.ValenfordTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        volumeControlStream = AudioManager.STREAM_MUSIC
        enableEdgeToEdge()
        setContent {
            ValenfordAppRoot()
        }
    }
}

@Composable
private fun ValenfordAppRoot(
    viewModel: GameViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val themeTokens by viewModel.themeTokens.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> viewModel.onAppPause()
                Lifecycle.Event.ON_RESUME -> viewModel.onAppResume()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Intercept system back button when inside a modal or cutscene
    BackHandler(enabled = uiState.activeModal != ActiveModal.NONE || uiState.screen == ScreenMode.CUTSCENE) {
        if (uiState.activeModal != ActiveModal.NONE) {
            viewModel.closeModal()
        } else if (uiState.screen == ScreenMode.CUTSCENE) {
            viewModel.finishCutscene()
        }
    }

    ValenfordTheme(tokens = themeTokens) {
        Box(modifier = Modifier.fillMaxSize()) {
            when (uiState.screen) {
                ScreenMode.TITLE -> {
                    TitleScreen(
                        hasSave = uiState.hasSavedGame,
                        onContinue = { viewModel.continueSavedGame() },
                        onDeleteSave = { viewModel.deleteSaveData() },
                        onStartNew = { appearance -> viewModel.startNewGame(appearance) },
                        onOpenSettings = { viewModel.openModal(ActiveModal.SETTINGS) },
                        onReplayCutscene = { viewModel.debugReplayCutscene() },
                    )
                }

                ScreenMode.CUTSCENE -> {
                    OpeningCutscene(
                        onFinish = { viewModel.finishCutscene() },
                    )
                }

                ScreenMode.PLAYING -> {
                    GameHudScreen(
                        viewModel = viewModel,
                        uiState = uiState,
                        settings = settings,
                    )
                }
            }

            // Modal Layer (Settings accessible from Title or Playing; all gameplay modals over Playing)
            when (uiState.activeModal) {
                ActiveModal.NONE -> Unit
                ActiveModal.SETTINGS -> SettingsModal(
                    viewModel = viewModel,
                    uiState = uiState,
                    settings = settings,
                    onClose = { viewModel.closeModal() },
                )
                ActiveModal.CHARACTER -> CharacterPanelModal(
                    viewModel = viewModel,
                    uiState = uiState,
                    onClose = { viewModel.closeModal() },
                )
                ActiveModal.FORGE -> ForgeModal(
                    viewModel = viewModel,
                    uiState = uiState,
                    onClose = { viewModel.closeModal() },
                )
                ActiveModal.MARKET -> MarketModal(
                    viewModel = viewModel,
                    uiState = uiState,
                    onClose = { viewModel.closeModal() },
                )
                ActiveModal.BANK -> BankModal(
                    viewModel = viewModel,
                    uiState = uiState,
                    onClose = { viewModel.closeModal() },
                )
                ActiveModal.DIALOGUE -> DialogueModal(
                    viewModel = viewModel,
                    uiState = uiState,
                    onClose = { viewModel.closeModal() },
                )
                ActiveModal.LORE_BOOK -> LoreBookModal(
                    bookId = uiState.activeLoreBookId,
                    onClose = { viewModel.closeModal() },
                )
                ActiveModal.WORLD_MAP -> WorldMapModal(
                    viewModel = viewModel,
                    uiState = uiState,
                    onClose = { viewModel.closeModal() },
                )
                ActiveModal.STORY_INTRO -> StoryIntroModal(
                    appearance = viewModel.session.player.appearance,
                    onEnterWorld = { viewModel.closeModal() },
                    onOpenChronicle = {
                        viewModel.setCharacterTab(CharacterTab.LORE)
                        viewModel.openModal(ActiveModal.CHARACTER)
                    },
                )
                ActiveModal.LOCKPICK -> LockpickModal(
                    state = uiState.activeLockpick,
                    playerStamina = uiState.stamina,
                    onSetAngle = { viewModel.setLockpickAngle(it) },
                    onNudgeAngle = { viewModel.nudgeLockpickAngle(it) },
                    onTurnCylinder = { viewModel.turnLockpickCylinder() },
                    onForcePry = { viewModel.forcePryLockpick() },
                    onClose = { viewModel.closeLockpickModal() },
                )
            }
        }
    }
}
