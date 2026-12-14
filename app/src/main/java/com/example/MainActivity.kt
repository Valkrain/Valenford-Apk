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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.ActiveModal
import com.example.game.CharacterTab
import com.example.game.GameViewModel
import com.example.game.ScreenMode
import com.example.game.update.AppUpdateChecker
import com.example.game.update.AvailableAppUpdate
import com.example.ui.inspector.InspectorController
import com.example.ui.inspector.InspectorPopoutOverlay
import com.example.ui.inspector.LocalInspectorController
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
    val context = LocalContext.current
    val inspectorController = remember { InspectorController() }
    var availableUpdate by remember { mutableStateOf<AvailableAppUpdate?>(null) }

    LaunchedEffect(Unit) {
        availableUpdate = AppUpdateChecker.checkForAppUpdate(context.applicationContext)
    }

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
        CompositionLocalProvider(LocalInspectorController provides inspectorController) {
            Box(modifier = Modifier.fillMaxSize()) {
                when (uiState.screen) {
                    ScreenMode.TITLE -> {
                        TitleScreen(
                            saveSlots = uiState.saveSlots,
                            activeSaveSlot = uiState.activeSaveSlot,
                            onContinueSlot = { slotIdx -> viewModel.continueSavedGame(slotIdx) },
                            onDeleteSlot = { slotIdx -> viewModel.deleteSaveData(slotIdx) },
                            onStartNew = { appearance, difficulty, slotIdx ->
                                viewModel.startNewGame(appearance, difficulty, slotIdx)
                            },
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
                    ActiveModal.TAVERN_DICE -> TavernDiceModal(
                        state = uiState.activeTavernDice,
                        playerGold = uiState.gold,
                        playerFame = uiState.fame,
                        hasRerollPerk = uiState.hasDiceRerollPerk,
                        onSelectStake = { viewModel.selectDiceStake(it) },
                        onRoll = { viewModel.rollDiceGame() },
                        onRerollDie = { viewModel.rerollDiceDie(it) },
                        onStand = { viewModel.standDiceGame() },
                        onClose = { viewModel.closeTavernDiceModal() },
                    )
                    ActiveModal.RIFT_TRIAL -> RiftTrialModal(
                        viewModel = viewModel,
                        uiState = uiState,
                        onClose = { viewModel.closeModal() },
                    )
                    ActiveModal.HOMESTEAD_BUILDER -> HomesteadBuilderModal(
                        viewModel = viewModel,
                        uiState = uiState,
                        onClose = { viewModel.closeModal() },
                    )
                }

                // Global Popout Inspector Layer (above all screens & modals)
                InspectorPopoutOverlay(controller = inspectorController)

                // Startup GitHub Release Update Prompt (direct in-app APK download & installation)
                availableUpdate?.let { updateInfo ->
                    AppUpdateDialog(
                        update = updateInfo,
                        onDismiss = { availableUpdate = null },
                    )
                }
            }
        }
    }
}
