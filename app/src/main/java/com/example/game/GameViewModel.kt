package com.example.game

import android.app.Application
import android.content.pm.ApplicationInfo
import android.view.Choreographer
import androidx.compose.runtime.MutableLongState
import androidx.compose.runtime.mutableLongStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.game.audio.CreatureAudioEvent
import com.example.game.audio.HumanVoiceProfile
import com.example.game.audio.VoiceEmotion
import com.example.game.audio.sfx
import com.example.game.data.*
import com.example.game.engine.*
import com.example.game.model.*
import com.example.game.storage.SaveRepository
import com.example.game.world.BIOME_META
import com.example.game.world.BIOME_ORDER
import com.example.game.world.MAP_SIZE
import com.example.game.world.PLAYER_SPAWN
import com.example.game.world.generateWorld
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

enum class ScreenMode {
    TITLE,
    CUTSCENE,
    PLAYING,
}

enum class ActiveModal {
    NONE,
    CHARACTER,
    FORGE,
    MARKET,
    BANK,
    DIALOGUE,
    LORE_BOOK,
    WORLD_MAP,
    SETTINGS,
    STORY_INTRO,
    LOCKPICK,
    TAVERN_DICE,
    RIFT_TRIAL,
    HOMESTEAD_BUILDER,
}

enum class CharacterTab(val label: String) {
    STATS("Stats"),
    GEAR("Gear"),
    PACK("Pack"),
    QUESTS("Quests"),
    COMPANIONS("Pets"),
    SPELLS("Spells"),
    LORE("Lore"),
}

enum class ForgeTab(val label: String) {
    FORGE("Forge"),
    SMELT("Smelt"),
    CRAFT("Field Craft"),
    REPAIR("Repair & Salvage"),
    RUNECRAFT("Runecraft"),
    MASTERWORK("Masterwork"),
}

enum class SettingsTab(val label: String) {
    AUDIO("Audio"),
    GRAPHICS("Graphics"),
    THEME("Theme"),
    DEBUG("Debug"),
}

data class GameUiSnapshot(
    val revision: Long = 0L,
    val screen: ScreenMode = ScreenMode.TITLE,
    val activeModal: ActiveModal = ActiveModal.NONE,
    val characterTab: CharacterTab = CharacterTab.STATS,
    val forgeTab: ForgeTab = ForgeTab.FORGE,
    val settingsTab: SettingsTab = SettingsTab.AUDIO,
    val activeMerchantNpc: NPC? = null,
    val activeDialogueNpc: NPC? = null,
    val dialogueNodeId: String = "root",
    val activeLoreBookId: String? = null,
    val activeHouseStation: HouseStationKind? = null,
    val trackedSkill: SkillId = SkillId.SWORDSMANSHIP,
    val trackedSkillLevel: Double = 0.0,
    val hasSavedGame: Boolean = false,
    val saveSlots: List<SaveSlotSummary> = emptyList(),
    val activeSaveSlot: Int = 1,
    val difficulty: DifficultyMode = DifficultyMode.CLASSIC,
    val proximity: ProximitySnapshot = ProximitySnapshot(),
    val stationContext: CraftingStationContext = CraftingStationContext(),
    val autoMarchActive: Boolean = false,
    val isBlocking: Boolean = false,
    val isHoldingAttack: Boolean = false,
    val fishingPhase: String = "idle",
    val statusMessage: String = "",
    val statusVisible: Boolean = true,
    val timeOfDay: Double = 0.36,
    val dayCount: Int = 1,
    val weather: WeatherKind = WeatherKind.CLEAR,
    val freezeTime: Boolean = false,
    val cameraZoom: Double = 1.0,
    val cameraRot: Int = 0,
    val currentZone: BiomeId = BiomeId.VALENFORD,
    val currentInteriorName: String? = null,
    val hp: Double = 100.0,
    val maxHp: Double = 100.0,
    val mp: Double = 50.0,
    val maxMp: Double = 50.0,
    val stamina: Double = 100.0,
    val maxStamina: Double = 100.0,
    val hunger: Double = 100.0,
    val hydration: Double = 100.0,
    val rest: Double = 100.0,
    val gold: Int = 65,
    val fame: Int = 0,
    val reputation: Int = 0,
    val isDead: Boolean = false,
    val playerX: Double = PLAYER_SPAWN.first.toDouble(),
    val playerY: Double = PLAYER_SPAWN.second.toDouble(),
    val activeSpellId: SpellId = SpellId.SPARK_DART,
    val knownSpells: List<SpellId> = emptyList(),
    val pinnedSpells: List<SpellId> = emptyList(),
    val quickSpellSlots: List<SpellId?> = listOf(null, null, null),
    val hintedSpells: List<SpellId> = emptyList(),
    val hasArcaneFocus: Boolean = false,
    val equippedFocusName: String? = null,
    val equippedFocusPerkBadge: String? = null,
    val attackCooldown: Double = 0.0,
    val activeCompanion: TamedCompanion? = null,
    val activeCompanions: List<TamedCompanion> = emptyList(),
    val maxActiveCompanions: Int = 1,
    val activeTaming: ActiveTamingSession? = null,
    val questsCompletedCount: Int = 0,
    val activeBuffs: List<TimedBuff> = emptyList(),
    val carryWeightLb: Double = 0.0,
    val maxCarryWeightLb: Int = 80,
    val encumbrance: EncumbranceInfo = getEncumbranceInfo(0.0, 80.0),
    // Martial, Archery & Boss Combat Overhaul HUD state
    val equippedWeaponArchetype: ItemArchetype? = null,
    val isRangedWeapon: Boolean = false,
    val combatStance: CombatStance = CombatStance.BALANCED,
    val activeBladeOil: BladeOilKind = BladeOilKind.NONE,
    val bladeOilRemainingSec: Double = 0.0,
    val ownedOilCount: Int = 0,
    val activeAmmoKind: SpecialAmmoKind = SpecialAmmoKind.STANDARD,
    val activeAmmoCount: Int = 999,
    val techniqueName: String = "Power Strike",
    val techniqueShortLabel: String = "Strike",
    val techniqueAccentHex: String = "#fbbf24",
    val techniqueCooldown: Double = 0.0,
    val techniqueMaxCooldown: Double = 5.0,
    val dodgeCooldown: Double = 0.0,
    val parryWindowSec: Double = 0.0,
    val riposteReadySec: Double = 0.0,
    val bowDrawing: Boolean = false,
    val bowDrawSec: Double = 0.0,
    val crossbowReloadSec: Double = 0.0,
    val playerStatuses: List<CombatStatusEffect> = emptyList(),
    val activeBoss: ActiveBossHudInfo? = null,
    val dungeonDelve: DungeonDelveHudInfo? = null,
    // Survival depth, gathering streaks & lockpicking dial state
    val exposureWet: Double = 0.0,
    val exposureCold: Double = 0.0,
    val exposureHeat: Double = 0.0,
    val gearInsulation: GearInsulationProfile = GearInsulationProfile(),
    val gatherStreak: Int = 0,
    val gatherStreakTimer: Double = 0.0,
    val activeLockpick: LockpickSessionState? = null,
    val activeTavernDice: TavernDiceSessionState? = null,
    val hasDiceRerollPerk: Boolean = false,
    // Cooking, Alchemy, Boss Set & Runecraft HUD/Modal state
    val activeSetBonuses: List<ActiveSetBonusInfo> = emptyList(),
    val ownedBombCount: Int = 0,
    val primaryBombName: String? = null,
    val primaryBombColorHex: String? = null,
    // Cartography & Treasure Hunting state
    val spyglassCooldownSec: Double = 0.0,
    val gathererSenseUnlocked: Boolean = false,
    val gathererSenseCooldownSec: Double = 0.0,
    val gathererSenseActiveSec: Double = 0.0,
    val activePickaxeName: String? = null,
    val activeHatchetName: String? = null,
    val activeSickleName: String? = null,
    val treasureClueCount: Int = 0,
    val treasureHuntsCompleted: Int = 0,
    val activeZoneCompletionPct: Int = 0,
    val claimableMilestonesCount: Int = 0,
    val realmSummaries: List<RealmExplorationSummary> = emptyList(),
    // Living World & Expanded Crafting Mastery state
    val season: Season = Season.SPRING,
    val activeAetherWardShield: Double = 0.0,
    val activeAetherWardMax: Double = 0.0,
    val activeAetherWardTimer: Double = 0.0,
    val activeConstructTimer: Double = 0.0,
    val activeConstructCooldown: Double = 0.0,
    val activeConstructName: String? = null,
    val discoveredBlueprints: List<String> = emptyList(),
    val unlockedCraftingPerks: List<String> = emptyList(),
    // Pass 2: Endgame Trials, Seasonal Festivals, Customizable Camp/Homestead & Grandmaster Deeds
    val festivalRibbons: Int = 0,
    val arenaTokens: Int = 0,
    val mythicSigils: Int = 0,
    val arenaBestWaveTier: Int = 0,
    val mythicRiftClears: Int = 0,
    val homesteadTier: Int = 0,
    val homesteadZone: BiomeId? = null,
    val homesteadX: Int? = null,
    val homesteadY: Int? = null,
    val activeHomesteadPlacement: HomesteadPlacementState? = null,
    val campStyle: CampStyle = CampStyle.PAVILION,
    val houseMaterial: HouseMaterial = HouseMaterial.TIMBER_THATCH,
    val homesteadPrimaryColor: String = "#b45309",
    val homesteadRoofColor: String = "#7c2d12",
    val homesteadAccentColor: String = "#fbbf24",
    val campDecorUnlocked: List<String> = emptyList(),
    val homesteadUpgrades: List<String> = emptyList(),
    val claimedDeeds: List<String> = emptyList(),
    val claimableDeedsCount: Int = 0,
    val activeArenaSession: ArenaSessionState? = null,
    val activeRiftTrial: RiftTrialSessionState? = null,
    val unlockedRiftBossIds: Set<String> = emptySet(),
    val activeRoadsideEvent: RoadsideEventState? = null,
    // Subterfuge, Stealth, Pickpocketing & Crime System state
    val isSneaking: Boolean = false,
    val stealthVisibility: Double = 0.0,
    val stealthEyeState: StealthEyeState = StealthEyeState.HIDDEN,
    val stealthSmokeTimerSec: Double = 0.0,
    val bountyGold: Int = 0,
    val crimeHeat: Double = 0.0,
    val stolenItemCount: Int = 0,
    val smokePelletCount: Int = 0,
    val forgedWritCount: Int = 0,
    val pickpocketCandidateName: String? = null,
    val pickpocketCandidateIsRich: Boolean = false,
    val pickpocketSuccessOdds: Int = 0,
    val activePickpocket: PickpocketSessionState? = null,
    val activeWatchConfrontation: WatchConfrontationState? = null,
    // Expansion Phases A–D: Mysteries, Dispatches, Bestiary & Active World Anomaly
    val activeAnomaly: ActiveWorldAnomaly? = null,
    val unreadLettersCount: Int = 0,
    val readyMysteriesCount: Int = 0,
    val solvedMysteriesCount: Int = 0,
)

data class ActiveBossHudInfo(
    val id: String,
    val name: String,
    val title: String?,
    val hp: Double,
    val maxHp: Double,
    val bossPhase: Int,
    val shieldGuardActive: Boolean,
    val statuses: List<CombatStatusKind>,
)

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext

    val session = GameWorldSession()
    val renderTick: MutableLongState = mutableLongStateOf(0L)

    private val _settings = MutableStateFlow(SettingsManager.loadStoredSettings(appContext))
    val settings: StateFlow<GameSettings> = _settings.asStateFlow()

    private val _themeTokens = MutableStateFlow(SettingsManager.computeThemeTokens(_settings.value))
    val themeTokens: StateFlow<UiThemeTokens> = _themeTokens.asStateFlow()

    private var activeSaveSlot: Int = SaveRepository.getActiveSlotIndex(appContext)
    private var saveSlots: List<SaveSlotSummary> = SaveRepository.loadAllSlotSummaries(appContext)
    private var hasSavedGame: Boolean = saveSlots.any { it.occupied }
    private var screen: ScreenMode = if (!hasSavedGame && !SaveRepository.hasSeenOpeningCutscene(appContext)) {
        ScreenMode.CUTSCENE
    } else {
        ScreenMode.TITLE
    }
    private var cutsceneReturnToPlaying: Boolean = false
    private var activeModal: ActiveModal = ActiveModal.NONE
    private var characterTab: CharacterTab = CharacterTab.STATS
    private var forgeTab: ForgeTab = ForgeTab.FORGE
    private var settingsTab: SettingsTab = SettingsTab.AUDIO
    private var activeMerchantNpc: NPC? = null
    private var activeDialogueNpc: NPC? = null
    private var dialogueNodeId: String = "root"
    private var activeLoreBookId: String? = null
    private var activeHouseStation: HouseStationKind? = null
    private var trackedSkill: SkillId = SaveRepository.loadTrackedSkill(appContext)
    private var lastProximity: ProximitySnapshot = ProximitySnapshot()
    private var inputDx: Double = 0.0
    private var inputDy: Double = 0.0
    private var freezeTime: Boolean = false
    private var lastUiEmitMs: Long = 0L
    private var lastAutoSaveMs: Long = 0L
    private var lastHeavyHudStatsMs: Long = 0L
    private var cachedRealmSummaries: List<RealmExplorationSummary> = emptyList()
    private var cachedActiveZoneCompletionPct: Int = 0
    private var cachedClaimableMilestonesCount: Int = 0
    private var cachedClaimableDeedsCount: Int = 0
    private var revisionCounter: Long = 0L
    private var simJob: Job? = null
    private var simRunning: Boolean = false
    private var lastFrameNs: Long = 0L
    private var pendingIntroOnStart: Boolean = false

    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (!simRunning) return
            stepFrame(frameTimeNanos)
            if (simRunning) {
                Choreographer.getInstance().postFrameCallback(this)
            }
        }
    }

    private val _uiState = MutableStateFlow(buildSnapshot())
    val uiState: StateFlow<GameUiSnapshot> = _uiState.asStateFlow()

    private val simCallbacks = object : SimulationCallbacks {
        override fun onOpenDialogue(npc: NPC) {
            activeDialogueNpc = npc
            dialogueNodeId = "root"
            activeModal = ActiveModal.DIALOGUE
            emitUiNow()
        }

        override fun onOpenMarket(npc: NPC) {
            activeMerchantNpc = npc
            activeModal = ActiveModal.MARKET
            emitUiNow()
        }

        override fun onOpenForge() {
            val st = currentStationContext()
            if (!st.hasAnvil && (st.hasCampfire || st.hasCookingHearth || st.hasAlchemyTable || st.hasWorkbench)) {
                forgeTab = ForgeTab.CRAFT
            }
            activeModal = ActiveModal.FORGE
            emitUiNow()
        }

        override fun onOpenBank() {
            activeModal = ActiveModal.BANK
            emitUiNow()
        }

        override fun onOpenBountyBoard() {
            if (session.player.contracts.isEmpty()) {
                handleRefreshContracts(session)
            }
            characterTab = CharacterTab.QUESTS
            activeModal = ActiveModal.CHARACTER
            emitUiNow()
        }

        override fun onOpenLoreBook(bookId: String) {
            activeLoreBookId = bookId
            activeModal = ActiveModal.LORE_BOOK
            emitUiNow()
        }

        override fun onOpenHouseStation(station: HouseStationKind) {
            activeHouseStation = station
            forgeTab = ForgeTab.CRAFT
            activeModal = ActiveModal.FORGE
            emitUiNow()
        }

        override fun onOpenLockpick(node: WorldNode) {
            inputDx = 0.0
            inputDy = 0.0
            session.isHoldingAttack = false
            session.player.blocking = false
            activeModal = ActiveModal.LOCKPICK
            sfx.click()
            emitUiNow()
        }

        override fun onOpenTavernDice() {
            inputDx = 0.0
            inputDy = 0.0
            session.isHoldingAttack = false
            session.player.blocking = false
            activeModal = ActiveModal.TAVERN_DICE
            sfx.click()
            emitUiNow()
        }

        override fun onOpenRiftTrial() {
            inputDx = 0.0
            inputDy = 0.0
            session.isHoldingAttack = false
            session.player.blocking = false
            activeModal = ActiveModal.RIFT_TRIAL
            emitUiNow()
        }

        override fun onOpenHomesteadBuilder() {
            inputDx = 0.0
            inputDy = 0.0
            session.isHoldingAttack = false
            session.player.blocking = false
            activeModal = ActiveModal.HOMESTEAD_BUILDER
            emitUiNow()
        }

        override fun onPlayerDied(cause: String) {
            saveGame(silent = true)
            emitUiNow()
        }

        override fun onSkillTracked(skillId: SkillId) {
            // Skill tracker stays locked to the player's chosen skill until explicitly changed.
        }

        override fun onSaveRequested(silent: Boolean) {
            saveGame(silent = silent)
        }
    }

    init {
        val isDebugBuild = (appContext.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        if (isDebugBuild) {
            WorldRegistry.validateIntegrity(isDebug = true)
        }
        runCatching {
            sfx.setScreenSilent(false)
            applyAudioSettings(_settings.value)
            sfx.warmUp()
            if (screen == ScreenMode.CUTSCENE) {
                sfx.stopMusic()
                sfx.stopAmbience()
            } else if (_settings.value.musicEnabled) {
                sfx.startMusic()
            }
        }
        emitUiNow()
    }

    private fun applyAudioSettings(s: GameSettings) {
        sfx.setMasterVolume(s.masterVolume / 100f)
        sfx.setMusicVolume(s.musicVolume / 100f)
        sfx.setSfxVolume(s.sfxVolume / 100f)
        sfx.setAmbientVolume(s.ambientVolume / 100f)
        sfx.setHearthVolume(s.hearthVolume / 100f)
        sfx.setAnomalyVolume(s.anomalyVolume / 100f)
        sfx.setMuted(s.muted)
        sfx.setMusicEnabled(s.musicEnabled)
    }

    fun updateSettings(transform: (GameSettings) -> GameSettings) {
        val next = transform(_settings.value)
        _settings.value = next
        _themeTokens.value = SettingsManager.computeThemeTokens(next)
        SettingsManager.saveStoredSettings(appContext, next)
        applyAudioSettings(next)
    }

    fun applyVisualTheme(theme: UiVisualTheme) {
        val defaultPalette = SettingsManager.presetById(theme.defaultPresetId)
        updateSettings {
            it.copy(
                uiVisualTheme = theme,
                uiThemePreset = defaultPalette.id,
                uiSurfaceHue = defaultPalette.surfaceHue,
                uiSurfaceSaturation = defaultPalette.surfaceSat,
                uiSurfaceLightness = defaultPalette.surfaceLight,
                uiBorderContrast = defaultPalette.borderContrast,
                uiBackgroundOpacity = defaultPalette.bgOpacity,
                uiCornerStyle = defaultPalette.cornerStyle,
                uiFontStyle = defaultPalette.fontStyle,
                uiTextTone = defaultPalette.textTone,
                uiAccentHue = defaultPalette.hue,
                uiAccentSaturation = defaultPalette.sat,
                uiAccentLightness = defaultPalette.light,
            )
        }
        sfx.click()
    }

    fun applyThemePreset(preset: UiThemePreset) {
        updateSettings {
            it.copy(
                // Strictly color-only override — preserves active uiVisualTheme, corner geometry & font style!
                uiThemePreset = preset.id,
                uiSurfaceHue = preset.surfaceHue,
                uiSurfaceSaturation = preset.surfaceSat,
                uiSurfaceLightness = preset.surfaceLight,
                uiBorderContrast = preset.borderContrast,
                uiBackgroundOpacity = preset.bgOpacity,
                uiTextTone = preset.textTone,
                uiAccentHue = preset.hue,
                uiAccentSaturation = preset.sat,
                uiAccentLightness = preset.light,
            )
        }
        sfx.click()
    }

    fun resetActiveThemeDefaults() {
        applyVisualTheme(_settings.value.uiVisualTheme)
    }

    private fun refreshSlotMetadata() {
        saveSlots = SaveRepository.loadAllSlotSummaries(appContext)
        hasSavedGame = saveSlots.any { it.occupied }
    }

    fun startNewGame(
        appearance: CharacterAppearance,
        difficulty: DifficultyMode = DifficultyMode.CLASSIC,
        slotIndex: Int = activeSaveSlot,
    ) {
        val targetSlot = slotIndex.coerceIn(1, SaveRepository.MAX_SAVE_SLOTS)
        activeSaveSlot = targetSlot
        SaveRepository.setActiveSlotIndex(appContext, targetSlot)

        session.world = generateWorld().toMutableMap()
        session.world.values.forEach { rollPristineNodesForZone(it) }
        session.gatherStreak = 0
        session.gatherStreakTimer = 0.0
        session.activeLockpick = null
        session.activeTavernDice = null
        session.activeTaming = null
        session.activeHomesteadPlacement = null
        session.isSneaking = false
        session.stealthVisibility = 0.0
        session.stealthEyeState = StealthEyeState.HIDDEN
        session.stealthSmokeTimerSec = 0.0
        session.activePickpocket = null
        session.activeWatchConfrontation = null
        session.player = createFreshPlayer(appearance, difficulty)
        session.currentZone = BiomeId.VALENFORD
        session.currentInterior = null
        session.overworldReturnPos = PLAYER_SPAWN.first.toDouble() to PLAYER_SPAWN.second.toDouble()
        session.quests = createInitialQuests()
        session.economy = createInitialEconomy()
        session.particles.clear()
        session.floatingTexts.clear()
        session.projectiles.clear()
        session.groundTelegraphs.clear()
        session.groundLoot.clear()
        session.corpses.clear()
        session.exploredByZone.clear()
        session.exploredByZone.putAll(SaveRepository.createEmptyExploredByZone())
        session.exploredRleCache.clear()
        session.openedChests.clear()
        session.dungeonEncounterCooldowns.clear()
        session.pendingTreasureAmbushes.clear()
        session.spyglassPulses.clear()
        session.timeOfDay = 0.36
        session.dayCount = 1
        session.weather = WeatherKind.CLEAR
        session.cameraZoom = 1.0
        session.cameraRot = 0
        session.lastRandomEventDay = 0
        session.randomEventAttemptedDay = 0
        session.scheduledEventTod = -1.0
        session.lastCartographyEventDay = 0
        session.lastSurveyFindAt = 0L
        session.combatMusicTimer = 0.0
        session.activeBossPhase = 0
        session.lastScheduleSheltered = null
        session.guardShiftSpawned = false
        session.lastTravelerRefreshDay = -1
        session.lastTravelerRefreshBiome = null
        session.activeConstructTimer = 0.0
        session.activeConstructCooldown = 0.0
        session.activeConstructName = null
        session.activeAetherWardShield = 0.0
        session.activeAetherWardMax = 0.0
        session.activeAetherWardTimer = 0.0
        session.activeArenaSession = null
        session.activeRiftTrial = null
        session.activeRoadsideEvent = null
        session.lastRoadsideEventDay = 0
        session.lastFestivalSeasonAnnounced = null
        session.autoMarchActive = false
        session.autoGatherTargetNodeId = null
        session.isHoldingAttack = false
        session.bufferedAttack = false
        inputDx = 0.0
        inputDy = 0.0
        session.lockedEnemyId = null
        session.fishingPhase = "idle"
        session.partitions.clear()
        session.blockedOverworldGrids.clear()
        session.blockedInteriorGrids.clear()
        session.minimapArgbByZone.clear()
        session.worldTileChunkDirty = true
        session.minimapNeedsRebuild = true
        session.lastRevealX = -999
        session.lastRevealY = -999
        session.lastRevealZone = null
        ensureLoreShrinesInSession(session)
        syncHomesteadPlotAndInterior(session)
        syncTravelingNpcsForActiveZone(session)
        session.rebuildPartition(BiomeId.VALENFORD)
        val grid = session.exploredByZone.getOrPut(BiomeId.VALENFORD) { SaveRepository.createEmptyExplored() }
        revealAround(
            session.getZone(),
            grid,
            session.player.x.roundToInt(),
            session.player.y.roundToInt(),
            getCartographyRevealRadius(session.player.skills[SkillId.CARTOGRAPHY] ?: 0.0),
        )
        setStatus(session, "Welcome to Valenford, ${appearance.name} (${difficulty.label})! Explore the square, craft gear, or speak with townsfolk.")

        pendingIntroOnStart = false
        activeModal = ActiveModal.NONE
        SaveRepository.markOpeningCutsceneSeen(appContext)
        saveGame(silent = true)
        refreshSlotMetadata()
        enterPlayingMode(showIntroIfPending = true)
    }

    fun continueSavedGame(slotIndex: Int = activeSaveSlot): Boolean {
        val targetSlot = slotIndex.coerceIn(1, SaveRepository.MAX_SAVE_SLOTS)
        val bundle = SaveRepository.loadSave(appContext, targetSlot) ?: return false
        activeSaveSlot = targetSlot
        SaveRepository.setActiveSlotIndex(appContext, targetSlot)
        applyLoadedSaveToSession(session, bundle)
        refreshSlotMetadata()
        pendingIntroOnStart = false
        activeModal = ActiveModal.NONE
        enterPlayingMode(showIntroIfPending = false)
        setStatus(session, "Welcome back to ${biomeName(session.currentZone)}, ${session.player.appearance.name}!")
        emitUiNow()
        return true
    }

    fun deleteSaveData(slotIndex: Int = activeSaveSlot) {
        val targetSlot = slotIndex.coerceIn(1, SaveRepository.MAX_SAVE_SLOTS)
        SaveRepository.clearSave(appContext, targetSlot)
        refreshSlotMetadata()
        if (activeSaveSlot == targetSlot || saveSlots.firstOrNull { it.slotIndex == activeSaveSlot }?.occupied != true) {
            activeSaveSlot = saveSlots.firstOrNull { it.occupied }?.slotIndex ?: 1
            SaveRepository.setActiveSlotIndex(appContext, activeSaveSlot)
        }
        sfx.click()
        emitUiNow()
    }

    private fun enterCutsceneMode(returnToPlaying: Boolean = false) {
        stopSimulationLoop()
        cutsceneReturnToPlaying = returnToPlaying
        screen = ScreenMode.CUTSCENE
        session.activeTavernDice = null
        session.activeLockpick = null
        session.isHoldingAttack = false
        session.player.blocking = false
        inputDx = 0.0
        inputDy = 0.0
        sfx.setScreenSilent(false)
        sfx.updateMusicContext(com.example.game.audio.MusicContext())
        sfx.stopMusic()
        sfx.stopAmbience()
        sfx.warmUp()
        emitUiNow()
    }

    fun finishCutscene() {
        SaveRepository.markOpeningCutsceneSeen(appContext)
        if (cutsceneReturnToPlaying) {
            cutsceneReturnToPlaying = false
            enterPlayingMode(showIntroIfPending = pendingIntroOnStart)
            pendingIntroOnStart = false
        } else {
            screen = ScreenMode.TITLE
            activeModal = ActiveModal.NONE
            sfx.setScreenSilent(false)
            sfx.stopAmbience()
            if (_settings.value.musicEnabled) {
                sfx.startMusic()
            }
            emitUiNow()
        }
    }

    private fun enterPlayingMode(showIntroIfPending: Boolean) {
        screen = ScreenMode.PLAYING
        activeModal = if (showIntroIfPending) ActiveModal.STORY_INTRO else ActiveModal.NONE
        sfx.setScreenSilent(false)
        sfx.setSpiritMode(session.player.isDead)
        sfx.startAmbience()
        if (_settings.value.musicEnabled) {
            sfx.startMusic()
        }
        startSimulationLoop()
        emitUiNow()
    }

    fun returnToTitle() {
        saveGame(silent = true)
        refreshSlotMetadata()
        stopSimulationLoop()
        screen = ScreenMode.TITLE
        activeModal = ActiveModal.NONE
        session.activeTavernDice = null
        session.activeLockpick = null
        session.isHoldingAttack = false
        session.player.blocking = false
        inputDx = 0.0
        inputDy = 0.0
        sfx.setScreenSilent(false)
        sfx.updateMusicContext(com.example.game.audio.MusicContext())
        sfx.stopAmbience()
        if (_settings.value.musicEnabled) {
            sfx.startMusic()
        }
        emitUiNow()
    }

    private fun stopSimulationLoop() {
        simRunning = false
        simJob?.cancel()
        simJob = null
        runCatching { Choreographer.getInstance().removeFrameCallback(frameCallback) }
    }

    private fun startSimulationLoop() {
        stopSimulationLoop()
        simRunning = true
        lastFrameNs = System.nanoTime()
        val choreographerStarted = runCatching {
            Choreographer.getInstance().postFrameCallback(frameCallback)
            true
        }.getOrDefault(false)
        if (!choreographerStarted) {
            simJob = viewModelScope.launch {
                while (isActive && simRunning) {
                    delay(16L)
                    stepFrame(System.nanoTime())
                }
            }
        }
    }

    private fun stepFrame(nowNs: Long) {
        val dt = ((nowNs - lastFrameNs) / 1_000_000_000.0).coerceIn(0.001, 0.05)
        lastFrameNs = nowNs

        if (screen == ScreenMode.PLAYING && activeModal == ActiveModal.NONE) {
            val savedTod = session.timeOfDay
            val nowMs = System.currentTimeMillis()
            lastProximity = stepSimulation(
                session = session,
                dt = dt,
                nowMs = nowMs,
                inputVec = PlayerInputVector(inputDx, inputDy),
                nightSightSetting = false,
                callbacks = simCallbacks,
                barkFrequency = _settings.value.barkFrequency,
                freezeTime = freezeTime,
            )
            if (freezeTime) {
                session.timeOfDay = savedTod
            }
            renderTick.longValue += 1L

            if (nowMs - lastUiEmitMs >= 50L) {
                lastUiEmitMs = nowMs
                _uiState.value = buildSnapshot(forceHeavyStats = false)
            }
            if (nowMs - lastAutoSaveMs >= 30_000L) {
                lastAutoSaveMs = nowMs
                saveGame(silent = true)
            }
        } else {
            renderTick.longValue += 1L
        }
    }

    fun saveGame(silent: Boolean = false): Boolean {
        if (session.world.isEmpty()) return false
        val rleMap = BIOME_ORDER.associateWith { id ->
            session.exploredRleCache[id] ?: run {
                val grid = session.exploredByZone[id] ?: SaveRepository.createEmptyExplored()
                SaveRepository.encodeExplored(grid).also { session.exploredRleCache[id] = it }
            }
        }
        val allLandmarks = BIOME_ORDER.flatMap { session.world.getValue(it).landmarks }
        val allRespawning = BIOME_ORDER.flatMap { session.world.getValue(it).nodes }
        val activeRift = session.activeRiftTrial
        val activeArena = session.activeArenaSession
        val savePlayer = when {
            activeRift != null -> session.player.copy(x = activeRift.returnX, y = activeRift.returnY)
            activeArena != null -> session.player.copy(x = activeArena.returnX, y = activeArena.returnY)
            else -> session.player
        }
        val saveZone = activeRift?.returnZone ?: session.currentZone
        val saveInterior = if (activeRift != null) activeRift.returnInteriorId else session.currentInterior
        val ok = SaveRepository.saveGame(
            context = appContext,
            player = savePlayer,
            currentZone = saveZone,
            currentInterior = saveInterior,
            overworldReturnPos = session.overworldReturnPos,
            quests = session.quests,
            economy = session.economy,
            corpses = session.corpses,
            exploredByZoneRle = rleMap,
            landmarks = allLandmarks,
            openedChests = session.openedChests,
            respawningNodes = allRespawning,
            groundLoot = session.groundLoot,
            timeOfDay = session.timeOfDay,
            dayCount = session.dayCount,
            weather = session.weather,
            cameraZoom = session.cameraZoom,
            cameraRot = session.cameraRot,
            lastRandomEventDay = session.lastRandomEventDay,
            randomEventAttemptedDay = session.randomEventAttemptedDay,
            scheduledEventTod = session.scheduledEventTod,
            lastCartographyEventDay = session.lastCartographyEventDay,
            dungeonEncounterCooldowns = session.dungeonEncounterCooldowns,
            slotIndex = activeSaveSlot,
        )
        if (ok) {
            refreshSlotMetadata()
            if (!silent) {
                setStatus(session, "Progress saved to Chronicle Slot $activeSaveSlot.")
                sfx.click()
                emitUiNow()
            }
        }
        return ok
    }

    fun onAppPause() {
        sfx.onAppPause()
        stopSimulationLoop()
        if (screen == ScreenMode.PLAYING) {
            saveGame(silent = true)
        }
    }

    fun onAppResume() {
        sfx.onAppResume(resumeMusic = screen != ScreenMode.CUTSCENE)
        if (screen == ScreenMode.PLAYING) {
            startSimulationLoop()
        }
    }

    private fun currentStationContext(): CraftingStationContext =
        lastProximity.stationContext.withHouseStation(activeHouseStation)

    // --- Modal & Tab Routing ---
    fun openModal(modal: ActiveModal) {
        if (modal == ActiveModal.FORGE) {
            val st = currentStationContext()
            if (!st.hasAnvil && st.hasCampfire) {
                forgeTab = ForgeTab.CRAFT
            }
        }
        activeModal = modal
        inputDx = 0.0
        inputDy = 0.0
        session.isHoldingAttack = false
        session.player.blocking = false
        sfx.click()
        emitUiNow()
    }

    fun closeModal() {
        activeModal = ActiveModal.NONE
        activeDialogueNpc = null
        activeMerchantNpc = null
        activeLoreBookId = null
        activeHouseStation = null
        session.activeLockpick = null
        session.activeTavernDice = null
        sfx.click()
        emitUiNow()
    }

    // --- Interactive Sweet-Spot Lockpicking Modal Actions ---
    fun setLockpickAngle(angleDeg: Float) {
        setLockpickDialAngle(session, angleDeg)
        emitUiNow()
    }

    fun nudgeLockpickAngle(deltaDeg: Float) {
        nudgeLockpickDialAngle(session, deltaDeg)
        sfx.click()
        emitUiNow()
    }

    fun turnLockpickCylinder() {
        val unlocked = testLockpickCylinder(session, simCallbacks)
        if (unlocked) {
            activeModal = ActiveModal.NONE
        }
        emitUiNow()
    }

    fun forcePryLockpick() {
        val pried = forcePryLockpickModal(session, simCallbacks)
        if (pried) {
            activeModal = ActiveModal.NONE
        }
        emitUiNow()
    }

    fun closeLockpickModal() {
        session.activeLockpick = null
        if (activeModal == ActiveModal.LOCKPICK) {
            activeModal = ActiveModal.NONE
        }
        sfx.click()
        emitUiNow()
    }

    // --- Interactive "Crown & Bones" Tavern Dice Modal Actions ---
    fun selectDiceStake(stake: Int) {
        setTavernDiceStake(session, stake)
        sfx.click()
        emitUiNow()
    }

    fun rollDiceGame() {
        rollTavernDice(session, simCallbacks)
        emitUiNow()
    }

    fun rerollDiceDie(dieIndex: Int) {
        rerollTavernDie(session, dieIndex, simCallbacks)
        emitUiNow()
    }

    fun standDiceGame() {
        keepAndSettleTavernDice(session, simCallbacks)
        emitUiNow()
    }

    fun closeTavernDiceModal() {
        session.activeTavernDice = null
        if (activeModal == ActiveModal.TAVERN_DICE) {
            activeModal = ActiveModal.NONE
        }
        sfx.click()
        emitUiNow()
    }

    fun setCharacterTab(tab: CharacterTab) {
        characterTab = tab
        sfx.click()
        emitUiNow()
    }

    fun setForgeTab(tab: ForgeTab) {
        forgeTab = tab
        sfx.click()
        emitUiNow()
    }

    fun setSettingsTab(tab: SettingsTab) {
        settingsTab = tab
        sfx.click()
        emitUiNow()
    }

    fun selectTrackedSkill(skillId: SkillId) {
        trackedSkill = skillId
        SaveRepository.saveTrackedSkill(appContext, skillId)
        sfx.click()
        emitUiNow()
    }

    // --- Movement, Camera & World Tap ---
    fun setJoystickVector(dx: Double, dy: Double) {
        // Convert screen-axis joystick vector into rotated world space so camera rotation stays intuitive
        val rad = when (session.cameraRot % 4) {
            1 -> -Math.PI / 2
            2 -> Math.PI
            3 -> Math.PI / 2
            else -> 0.0
        }
        // Screen right = iso (+1, -1); screen down = iso (+1, +1) -> world space basis
        val rawWx = dx + dy
        val rawWy = -dx + dy
        val rotWx = when (session.cameraRot % 4) {
            1 -> rawWy
            2 -> -rawWx
            3 -> -rawWy
            else -> rawWx
        }
        val rotWy = when (session.cameraRot % 4) {
            1 -> -rawWx
            2 -> -rawWy
            3 -> rawWx
            else -> rawWy
        }
        val len = hypot(rotWx, rotWy)
        if (len > 0.05) {
            inputDx = (rotWx / len) * min(1.0, hypot(dx, dy))
            inputDy = (rotWy / len) * min(1.0, hypot(dx, dy))
        } else {
            inputDx = 0.0
            inputDy = 0.0
        }
    }

    fun toggleAutoMarch() {
        session.autoMarchActive = !session.autoMarchActive
        session.player.targetX = null
        session.player.targetY = null
        sfx.click()
        emitUiNow()
    }

    fun adjustZoom(factor: Double) {
        session.cameraZoom = (session.cameraZoom * factor).coerceIn(0.6, 2.15)
        emitUiNow()
    }

    fun rotateCamera(delta: Int) {
        session.cameraRot = ((session.cameraRot + delta) % 4 + 4) % 4
        sfx.click()
        emitUiNow()
    }

    fun handleCanvasTapWorld(wx: Double, wy: Double) {
        if (screen != ScreenMode.PLAYING || activeModal != ActiveModal.NONE) return
        val p = session.player
        session.autoMarchActive = false

        // 1. Tap Enemy -> Lock + Attack or Move
        val tappedEnemy = session.getActiveEnemies()
            .filter { !it.dead && hypot(it.x - wx, it.y - wy) <= 1.35 }
            .minByOrNull { hypot(it.x - wx, it.y - wy) }
        if (tappedEnemy != null) {
            session.lockedEnemyId = tappedEnemy.id
            val dist = hypot(tappedEnemy.x - p.x, tappedEnemy.y - p.y)
            val wieldingFocus = hasEquippedArcaneFocus(p)
            val isRanged = isRangedWeaponArchetype(p.equipment[EquipSlot.WEAPON]?.visuals?.archetype)
            val range = when {
                wieldingFocus -> 9.5
                isRanged -> 9.0
                p.equipment[EquipSlot.WEAPON]?.visuals?.archetype == ItemArchetype.SPEAR -> 2.7
                else -> 2.15
            }
            if (dist <= range) {
                p.facing = computeFacingToward(p.x, p.y, tappedEnemy.x, tappedEnemy.y)
                if (wieldingFocus) {
                    val slot0Spell = p.quickSpellSlots.firstOrNull { it != null } ?: p.activeSpellId
                    performArcaneBolt(session, slot0Spell, simCallbacks)
                } else {
                    performMeleeAttack(session, false, simCallbacks)
                }
            } else {
                p.targetX = tappedEnemy.x
                p.targetY = tappedEnemy.y
            }
            emitUiNow()
            return
        }

        // 2. Tap NPC -> Interact if close else walk there
        val tappedNpc = session.getActiveNpcs()
            .filter { !it.dead && hypot(it.x - wx, it.y - wy) <= 1.4 }
            .minByOrNull { hypot(it.x - wx, it.y - wy) }
        if (tappedNpc != null) {
            if (hypot(tappedNpc.x - p.x, tappedNpc.y - p.y) <= 3.0) {
                p.facing = computeFacingToward(p.x, p.y, tappedNpc.x, tappedNpc.y)
                interactWithNpc(session, tappedNpc, simCallbacks)
            } else {
                p.targetX = tappedNpc.x
                p.targetY = tappedNpc.y
            }
            emitUiNow()
            return
        }

        // 3. Tap Node -> Harvest/Interact if close else walk there (decorative town scenery is purely non-interactive)
        val tappedNode = session.getActiveNodes()
            .filter { it.respawnTimer <= 0.0 && !isDecorativeNodeKind(it.kind) && hypot(it.x - wx, it.y - wy) <= 1.4 }
            .minByOrNull { hypot(it.x - wx, it.y - wy) }
        if (tappedNode != null) {
            if (hypot(tappedNode.x - p.x, tappedNode.y - p.y) <= 2.6) {
                p.facing = computeFacingToward(p.x, p.y, tappedNode.x, tappedNode.y)
                harvestNode(session, tappedNode, simCallbacks)
            } else {
                p.targetX = tappedNode.x
                p.targetY = tappedNode.y
            }
            emitUiNow()
            return
        }

        // 4. Tap Corpse or Building Door
        val tappedCorpse = session.corpses.firstOrNull {
            it.zoneId == session.currentZone && it.interiorId == session.currentInterior && hypot(it.x - wx, it.y - wy) <= 1.5
        }
        if (tappedCorpse != null && hypot(tappedCorpse.x - p.x, tappedCorpse.y - p.y) <= 2.5) {
            lootCorpse(session, tappedCorpse)
            emitUiNow()
            return
        }

        // 5. Move to tapped ground coordinate
        val map = session.getActiveMap()
        val clampedX = wx.coerceIn(1.0, (map.width - 2).toDouble())
        val clampedY = wy.coerceIn(1.0, (map.height - 2).toDouble())
        p.targetX = clampedX
        p.targetY = clampedY
        spawnParticles(session, clampedX, clampedY, "#fbbf24", 4, 1.0, z = 0.1, size = 2.0, ttl = 0.35)
        emitUiNow()
    }

    // --- Combat & World Actions ---
    fun attack(powerStrike: Boolean = false) {
        if (powerStrike) {
            performWeaponTechnique(session, simCallbacks)
        } else {
            performMeleeAttack(session, false, simCallbacks)
        }
        emitUiNow()
    }

    fun setHoldingAttack(holding: Boolean) {
        val arch = session.player.equipment[EquipSlot.WEAPON]?.visuals?.archetype
        if (arch == ItemArchetype.BOW) {
            session.isHoldingAttack = holding
            if (holding) {
                startBowOrCrossbowHold(session, simCallbacks)
            } else {
                releaseBowOrCrossbowShot(session, simCallbacks)
            }
            emitUiNow()
            return
        }
        session.isHoldingAttack = holding
        if (holding) performMeleeAttack(session, false, simCallbacks)
        emitUiNow()
    }

    fun setBlocking(blocking: Boolean) {
        setPlayerBlockingWithParry(session, blocking)
        emitUiNow()
    }

    fun dodgeRoll() {
        performDodgeRoll(session, inputDx, inputDy, simCallbacks)
        emitUiNow()
    }

    fun cycleStance() {
        cycleCombatStance(session)
        emitUiNow()
    }

    fun useWeaponTechnique() {
        performWeaponTechnique(session, simCallbacks)
        emitUiNow()
    }

    fun cycleAmmo() {
        cycleSpecialAmmo(session)
        emitUiNow()
    }

    fun quickApplyOil() {
        quickApplyNextBladeOil(session)
        emitUiNow()
    }

    fun castSpell(explicitSpellId: SpellId? = null) {
        performArcaneBolt(session, explicitSpellId, simCallbacks)
        emitUiNow()
    }

    fun castQuickSpellSlot(slotIndex: Int) {
        val sp = session.player.quickSpellSlots.getOrNull(slotIndex)
        if (sp == null) {
            setStatus(session, "Spell Slot ${slotIndex + 1} is empty — hold the button or open Grimoire to assign a spell.")
            sfx.click()
            emitUiNow()
            return
        }
        session.player.activeSpellId = sp
        performArcaneBolt(session, sp, simCallbacks)
        emitUiNow()
    }

    fun assignQuickSpell(slotIndex: Int, spellId: SpellId?) {
        if (assignQuickSpellSlot(session.player, slotIndex, spellId)) {
            val spName = spellId?.let { SPELL_MAP[it]?.name } ?: "Empty"
            setStatus(session, "Assigned Slot ${slotIndex + 1} -> $spName.")
            sfx.click()
            emitUiNow()
        }
    }

    fun learnSecretTutorSpell(npc: NPC, spellId: SpellId) {
        handleLearnSecretTutorSpell(session, npc, spellId, simCallbacks)
        emitUiNow()
    }

    fun askNpcArcaneRumor(npc: NPC) {
        handleHearHiddenSpellRumor(session, npc)
        emitUiNow()
    }

    fun selectActiveSpell(spellId: SpellId) {
        if (spellId in session.player.knownSpells) {
            session.player.activeSpellId = spellId
            sfx.click()
            emitUiNow()
        }
    }

    fun cycleSpell() {
        val list = session.player.pinnedSpells.ifEmpty { session.player.knownSpells }
        if (list.isEmpty()) return
        val idx = list.indexOf(session.player.activeSpellId)
        session.player.activeSpellId = list[(idx + 1) % list.size]
        sfx.click()
        emitUiNow()
    }

    fun dodge() {
        performDodge(session, inputDx, inputDy)
        emitUiNow()
    }

    fun swapLoadout() {
        performSwapLoadout(session)
        emitUiNow()
    }

    fun tameNearest() {
        performTame(session, simCallbacks)
        emitUiNow()
    }

    fun fishAction() {
        performFish(session, simCallbacks)
        emitUiNow()
    }

    fun selectPreferredLure(lureId: String?) {
        val p = session.player
        val fishLv = (p.skills[SkillId.FISHING] ?: 0.0).toInt()
        if (lureId != null && lureId != "none") {
            val minLv = getFishingItemMinLevel(lureId)
            if (fishLv < minLv) {
                setStatus(session, "${getItemDisplayName(lureId)} requires Fishing Lv $minLv (currently Lv $fishLv).")
                emitUiNow()
                return
            }
        }
        p.fishingStats.preferredLureId = lureId
        val label = when (lureId) {
            null -> "Auto-Best Lure"
            "none" -> "Bare Hook (No Lure)"
            else -> getItemDisplayName(lureId)
        }
        setStatus(session, "Active Fishing Lure set to: $label.")
        emitUiNow()
    }

    fun selectPreferredRod(rodItem: GameItem?) {
        val p = session.player
        if (rodItem == null) {
            p.fishingStats.preferredRodId = null
            setStatus(session, "Active Fishing Rod set to: Auto-Best Rod.")
            emitUiNow()
            return
        }
        val minLv = getFishingItemMinLevel(rodItem.templateId)
        val fishLv = (p.skills[SkillId.FISHING] ?: 0.0).toInt()
        if (minLv > 0 && fishLv < minLv) {
            setStatus(session, "${rodItem.name} requires Fishing Lv $minLv (currently Lv $fishLv).")
            emitUiNow()
            return
        }
        p.fishingStats.preferredRodId = rodItem.templateId
        val alreadyEquipped = p.equipment[EquipSlot.OFFHAND]?.id == rodItem.id || p.equipment[EquipSlot.WEAPON]?.id == rodItem.id
        if (!alreadyEquipped) {
            handleEquipItem(session, rodItem, asSecondary = false)
        } else {
            setStatus(session, "Selected active rod: ${rodItem.name}.")
        }
        emitUiNow()
    }

    fun restAction() {
        performRest(session, simCallbacks)
        emitUiNow()
    }

    fun eatFood() {
        useBestFood(session)
        emitUiNow()
    }

    fun drinkWater() {
        useBestDrink(session)
        emitUiNow()
    }

    fun quickUse(kind: String) {
        useQuickConsumable(session, kind, simCallbacks)
        emitUiNow()
    }

    fun interactNearestAction() {
        interactNearest(session, simCallbacks)
        emitUiNow()
    }

    // --- Modal Crafting / Inventory / Bank / Market / Quests / Map ---
    fun smelt(recipeId: String) {
        val ctx = currentStationContext()
        handleSmelt(session, recipeId, ctx.nearBankAccess, simCallbacks, ctx)
        emitUiNow()
    }

    fun craftSupply(recipeId: String) {
        val ctx = currentStationContext()
        handleCraftSupply(session, recipeId, ctx.nearBankAccess, simCallbacks, activeHouseStation, ctx)
        emitUiNow()
    }

    fun filletAllSurplusFish() {
        val ctx = currentStationContext()
        filletAllSurplusFish(session, activeHouseStation, simCallbacks, ctx)
        emitUiNow()
    }

    fun throwActiveBomb(templateId: String? = null) {
        throwAlchemicalBomb(session, templateId, simCallbacks)
        emitUiNow()
    }

    fun forgeBossSetPiece(pieceId: String): GameItem? {
        val ctx = currentStationContext()
        val forged = forgeBossSetPiece(session, pieceId, ctx.nearBankAccess, simCallbacks, ctx)
        emitUiNow()
        return forged
    }

    fun forgeItem(
        blueprint: ForgeBlueprintDef,
        material: MaterialId,
        style: VisualStyle,
        trim: TrimStyle,
        dyeColor: String,
        customName: String?,
        focus: ModularCraftFocus = ModularCraftFocus.BALANCED,
    ): GameItem? {
        val ctx = currentStationContext()
        val crafted = handleForgeCustomItem(
            session, blueprint, material, style, trim, dyeColor, customName, ctx.nearBankAccess, simCallbacks, focus = focus, stationCtx = ctx
        )
        emitUiNow()
        return crafted
    }

    fun punchGearSocket(item: GameItem): SocketEnhancementResult {
        val ctx = currentStationContext()
        val res = punchEquipmentSocket(session, item, ctx.nearBankAccess, simCallbacks, ctx)
        emitUiNow()
        return res
    }

    fun socketGearGem(item: GameItem, gemTemplateId: String): SocketEnhancementResult {
        val ctx = currentStationContext()
        val res = socketItemWithGem(session, item, gemTemplateId, ctx.nearBankAccess, simCallbacks, ctx)
        emitUiNow()
        return res
    }

    fun quenchGear(item: GameItem, oilTemplateId: String): SocketEnhancementResult {
        val ctx = currentStationContext()
        val res = quenchEquipment(session, item, oilTemplateId, ctx.nearBankAccess, simCallbacks, ctx)
        emitUiNow()
        return res
    }

    fun applyGearLining(item: GameItem, liningTemplateId: String): SocketEnhancementResult {
        val ctx = currentStationContext()
        val res = applyTailoringLining(session, item, liningTemplateId, ctx.nearBankAccess, simCallbacks, ctx)
        emitUiNow()
        return res
    }

    fun transmuteMaterialsAction(ruleId: String): GameItem? {
        val ctx = currentStationContext()
        val out = transmuteMaterials(session, ruleId, ctx.nearBankAccess, simCallbacks, ctx)
        emitUiNow()
        return out
    }

    fun deployAetherWard(): Boolean {
        val ok = deployArtificerWard(session, simCallbacks)
        emitUiNow()
        return ok
    }

    fun summonClockworkConstruct(): Boolean {
        val ok = summonArtificerConstruct(session, simCallbacks)
        emitUiNow()
        return ok
    }

    fun equipItem(item: GameItem, asSecondary: Boolean = false) {
        handleEquipItem(session, item, asSecondary)
        emitUiNow()
    }

    fun unequipSlot(slot: EquipSlot, fromSecondary: Boolean = false) {
        handleUnequipSlot(session, slot, fromSecondary)
        emitUiNow()
    }

    fun dropItem(item: GameItem) {
        handleDropItem(session, item)
        emitUiNow()
    }

    fun usePackItem(item: GameItem) {
        handleUseItemFromPack(session, item, simCallbacks)
        if (session.activeHomesteadPlacement != null ||
            item.templateId == SMOKE_PELLET_TEMPLATE_ID ||
            item.templateId == FORGED_WRIT_TEMPLATE_ID
        ) {
            activeModal = ActiveModal.NONE
        }
        emitUiNow()
    }

    fun toggleSneakAction() {
        togglePlayerSneak(session)
        emitUiNow()
    }

    fun attemptPickpocketAction() {
        attemptPickpocketTarget(session, simCallbacks)
        emitUiNow()
    }

    fun strikePickpocketAction() {
        strikePickpocketTiming(session, simCallbacks)
        emitUiNow()
    }

    fun cancelPickpocketAction() {
        cancelPickpocketSession(session)
        emitUiNow()
    }

    fun useSmokePelletAction() {
        useSmokePellet(session, simCallbacks)
        emitUiNow()
    }

    fun resolveWatchPayAction() {
        resolveWatchPayAndSurrender(session)
        emitUiNow()
    }

    fun resolveWatchWritAction() {
        useForgedWatchWrit(session, simCallbacks)
        emitUiNow()
    }

    fun resolveWatchFleeAction(useSmoke: Boolean) {
        resolveWatchFlee(session, useSmoke, simCallbacks)
        emitUiNow()
    }

    fun launderStolenItemAction(item: GameItem) {
        handleLaunderStolenItem(session, item, simCallbacks)
        emitUiNow()
    }

    fun fenceBribeBountyAction() {
        handleFenceBribeBounty(session)
        emitUiNow()
    }

    fun repairItem(item: GameItem) {
        handleRepairItem(session, item, simCallbacks, currentStationContext())
        emitUiNow()
    }

    fun repairAll() {
        handleRepairAll(session, simCallbacks, currentStationContext())
        emitUiNow()
    }

    fun toggleLockItem(item: GameItem) {
        handleToggleLockItem(session, item)
        emitUiNow()
    }

    fun salvageItem(item: GameItem) {
        handleSalvageItem(session, item, simCallbacks, currentStationContext())
        emitUiNow()
    }

    fun salvageBatch(mode: String) {
        handleSalvageBatch(session, mode, simCallbacks, currentStationContext())
        emitUiNow()
    }

    fun identifyRelic(item: GameItem) {
        handleIdentifyRelic(session, item, simCallbacks)
        emitUiNow()
    }

    fun etchRune(item: GameItem, recipe: RuneEtchRecipeDef) {
        val ctx = currentStationContext()
        handleEtchRune(session, item, recipe, ctx.nearBankAccess, simCallbacks, ctx)
        emitUiNow()
    }

    fun depositBank(item: GameItem) {
        handleDepositBank(session, item)
        emitUiNow()
    }

    fun withdrawBank(item: GameItem) {
        handleWithdrawBank(session, item)
        emitUiNow()
    }

    fun depositAllMaterials() {
        handleDepositAllMaterials(session)
        emitUiNow()
    }

    fun depositMatchingStacks() {
        handleDepositMatchingStacks(session)
        emitUiNow()
    }

    fun buyMarket(templateId: String, qty: Int) {
        handleBuyMarket(session, templateId, qty, activeMerchantNpc?.id, simCallbacks)
        emitUiNow()
    }

    fun sellMarket(item: GameItem, qty: Int) {
        handleSellMarket(session, item, qty, activeMerchantNpc?.id, simCallbacks)
        emitUiNow()
    }

    fun sellMarketBatch(filter: String) {
        handleSellMarketBatch(session, filter, activeMerchantNpc?.id, simCallbacks)
        emitUiNow()
    }

    fun waystoneTravel(node: WorldNode) {
        if (handleWaystoneFastTravel(session, node, simCallbacks)) {
            activeModal = ActiveModal.NONE
        }
        emitUiNow()
    }

    fun setCustomWaypoint(zoneId: BiomeId, x: Double, y: Double, label: String?) {
        session.player.customWaypoint = CustomWaypoint(zoneId, x, y, label)
        sfx.click()
        setStatus(session, "Pinned custom waypoint in ${biomeName(zoneId)} (${x.roundToInt()}, ${y.roundToInt()}).")
        emitUiNow()
    }

    fun clearCustomWaypoint() {
        session.player.customWaypoint = null
        sfx.click()
        emitUiNow()
    }

    fun pinQuestWaypoint(quest: QuestProgress) {
        val wp = getQuestStageWaypoint(quest)
        if (wp != null) {
            session.player.customWaypoint = wp
            sfx.click()
            setStatus(session, "Pinned quest waypoint: ${wp.label ?: quest.title} (${biomeName(wp.zoneId)}).")
            emitUiNow()
        }
    }

    fun pinMysteryWaypoint(mysteryId: String) {
        val def = getMysteryDef(mysteryId) ?: return
        val wp = getNextMysteryWaypoint(session.player, def) ?: return
        session.player.customWaypoint = wp
        sfx.click()
        setStatus(session, "Pinned mystery lead: ${wp.label ?: def.title} (${biomeName(wp.zoneId)}).")
        emitUiNow()
    }

    fun resolveMystery(mysteryId: String, choiceId: String) {
        resolveMysteryChoice(session, mysteryId, choiceId)
        emitUiNow()
    }

    fun markLetterRead(letterId: String) {
        if (letterId !in session.player.readLetters) {
            session.player.readLetters += letterId
            sfx.parchmentRustle()
            emitUiNow()
        }
    }

    fun triggerWorldAnomalyNow(kind: WorldAnomalyKind) {
        startWorldAnomaly(session, kind)
        emitUiNow()
    }

    fun clearWorldAnomalyNow() {
        clearActiveAnomaly(session)
        emitUiNow()
    }

    fun triggerSurveySpyglass() {
        performSurveySpyglass(session, isChartItem = false, callbacks = simCallbacks)
        emitUiNow()
    }

    fun triggerGathererSenseAction() {
        triggerGathererSense(session)
        emitUiNow()
    }

    fun claimRealmMilestoneReward(zoneId: BiomeId, tierPct: Int) {
        claimRealmMilestone(session, zoneId, tierPct, simCallbacks)
        emitUiNow()
    }

    fun pinTreasureClueWaypoint(clue: TreasureMapClue) {
        if (clue.coordsRevealed) {
            session.player.customWaypoint = CustomWaypoint(
                zoneId = clue.zoneId,
                x = clue.x.toDouble(),
                y = clue.y.toDouble(),
                label = if (clue.interiorId != null) "${clue.title} (Dungeon)" else clue.title,
            )
            sfx.click()
            setStatus(session, "Pinned \"${clue.title}\" (${biomeName(clue.zoneId)}: ${clue.x}, ${clue.y}).")
        } else {
            val zone = session.world[clue.zoneId]
            val lm = clue.hintLandmarkId?.let { id -> zone?.landmarks?.firstOrNull { it.id == id } }
            if (lm != null) {
                session.player.customWaypoint = CustomWaypoint(
                    zoneId = clue.zoneId,
                    x = lm.x.toDouble(),
                    y = lm.y.toDouble(),
                    label = "Riddle Area: ${lm.name}",
                )
                sfx.click()
                setStatus(session, "Pinned riddle landmark \"${lm.name}\" — approach or use Survey Spyglass to pinpoint X!")
            } else {
                setStatus(session, "Use Survey Spyglass in ${biomeName(clue.zoneId)} to reveal this riddle's exact X!")
            }
        }
        emitUiNow()
    }

    fun openLoreBookById(bookId: String) {
        handleReadLoreBook(session, bookId, simCallbacks)
        activeLoreBookId = bookId
        activeModal = ActiveModal.LORE_BOOK
        emitUiNow()
    }

    fun claimFishingMilestone(goal: Int) {
        handleClaimFishingMilestone(session, goal)
        emitUiNow()
    }

    fun claimContract(contractId: String) {
        handleClaimContract(session, contractId, simCallbacks)
        emitUiNow()
    }

    fun refreshContracts() {
        handleRefreshContracts(session)
        emitUiNow()
    }

    fun selectDialogueChoice(choice: DialogueChoice) {
        val eff = choice.effect
        handleDialogueChoice(session, choice, simCallbacks)
        when {
            eff?.openHomesteadBuilder == true -> {
                activeDialogueNpc = null
                activeModal = ActiveModal.HOMESTEAD_BUILDER
            }
            eff?.openRiftTrialModal == true -> {
                activeDialogueNpc = null
                activeModal = ActiveModal.RIFT_TRIAL
            }
            eff?.startArenaTier != null -> {
                activeDialogueNpc = null
                activeModal = ActiveModal.NONE
            }
            choice.nextNodeId == "__OPEN_MARKET__" -> {
                activeMerchantNpc = activeDialogueNpc
                activeModal = ActiveModal.MARKET
            }
            choice.nextNodeId == "__OPEN_FORGE__" -> {
                activeModal = ActiveModal.FORGE
            }
            choice.nextNodeId == "__OPEN_BANK__" -> {
                activeModal = ActiveModal.BANK
            }
            choice.nextNodeId == "__OPEN_DICE__" -> {
                startTavernDiceSession(session, "${activeDialogueNpc?.name ?: "Tavern"} · Crown & Bones")
                activeDialogueNpc = null
                activeModal = ActiveModal.TAVERN_DICE
                sfx.click()
            }
            choice.nextNodeId == null -> {
                activeModal = ActiveModal.NONE
                activeDialogueNpc = null
            }
            else -> {
                dialogueNodeId = choice.nextNodeId
            }
        }
        emitUiNow()
    }

    // --- Pass 2: Astral Rift Trials, Proving Grounds, Homestead & Grandmaster Deeds ---
    fun startRiftTrialAction(bossId: String, mythicTier: Int, affixes: Set<RiftAffix>): Boolean {
        val ok = startRiftTrial(session, bossId, mythicTier, affixes, simCallbacks)
        if (ok) {
            activeModal = ActiveModal.NONE
        }
        emitUiNow()
        return ok
    }

    fun evacuateRiftTrialAction() {
        evacuateOrLeaveRiftTrial(session, defeated = false)
        if (activeModal == ActiveModal.RIFT_TRIAL) {
            activeModal = ActiveModal.NONE
        }
        emitUiNow()
    }

    fun forfeitArenaAction() {
        evacuateOrForfeitArena(session, defeated = false)
        emitUiNow()
    }

    fun summonAwakenedEliteAction(eliteId: String): Boolean {
        val ok = spawnAwakenedElite(session, eliteId)
        if (ok) {
            val spec = ELITE_QUARRY_DEFS.firstOrNull { it.id == eliteId }
            if (spec != null) {
                session.player.customWaypoint = CustomWaypoint(
                    zoneId = spec.zoneId,
                    x = spec.x.toDouble(),
                    y = spec.y.toDouble(),
                    label = "Awakened ${spec.name}",
                )
            }
            sfx.landmark()
        } else {
            val spec = ELITE_QUARRY_DEFS.firstOrNull { it.id == eliteId }
            if (spec != null) {
                setStatus(session, "Awakened ${spec.name} is already prowling ${biomeName(spec.zoneId)} (${spec.x}, ${spec.y})!")
            }
        }
        emitUiNow()
        return ok
    }

    fun claimOrUpgradeHomesteadAction(useCrafting: Boolean): Boolean {
        val ok = claimOrUpgradeHomesteadTier(session, useCrafting, simCallbacks)
        if (ok) saveGame(silent = true)
        emitUiNow()
        return ok
    }

    fun startHomesteadDeedPlacementAction(): Boolean {
        val ok = beginHomesteadPlacementMode(
            session = session,
            isRelocation = hasPlacedHomestead(session.player),
            usesGoldRelocationFee = false,
        )
        if (ok) {
            activeModal = ActiveModal.NONE
        }
        emitUiNow()
        return ok
    }

    fun startHomesteadRelocationAction(useGoldFee: Boolean): Boolean {
        val ok = beginHomesteadPlacementMode(
            session = session,
            isRelocation = true,
            usesGoldRelocationFee = useGoldFee,
        )
        if (ok) {
            activeModal = ActiveModal.NONE
        }
        emitUiNow()
        return ok
    }

    fun confirmHomesteadPlacementAction(): Boolean {
        val ok = confirmHomesteadPlacement(session, simCallbacks)
        if (ok) saveGame(silent = true)
        emitUiNow()
        return ok
    }

    fun cancelHomesteadPlacementAction() {
        cancelHomesteadPlacementMode(session)
        emitUiNow()
    }

    fun customizeHomesteadAction(
        campStyle: CampStyle? = null,
        houseMaterial: HouseMaterial? = null,
        primaryColor: String? = null,
        roofColor: String? = null,
        accentColor: String? = null,
    ) {
        customizeHomesteadVisuals(session, campStyle, houseMaterial, primaryColor, roofColor, accentColor)
        emitUiNow()
    }

    fun unlockCampDecorAction(decorId: String, useCrafting: Boolean): Boolean {
        val ok = unlockCampDecorOption(session, decorId, useCrafting, simCallbacks)
        emitUiNow()
        return ok
    }

    fun buildHomesteadWingAction(wing: HomesteadWing, useCrafting: Boolean): Boolean {
        val ok = buildHomesteadWing(session, wing, useCrafting, simCallbacks)
        if (ok) saveGame(silent = true)
        emitUiNow()
        return ok
    }

    fun restAtHomesteadAction() {
        restAtPlayerHomestead(session, simCallbacks)
        emitUiNow()
    }

    fun claimHeroicDeedAction(deedId: String): Boolean {
        val ok = claimHeroicDeed(session, deedId, simCallbacks)
        if (ok) saveGame(silent = true)
        emitUiNow()
        return ok
    }

    fun resolveShrine(purify: Boolean) {
        handleShrineResolution(session, purify, simCallbacks)
        activeModal = ActiveModal.NONE
        activeDialogueNpc = null
        emitUiNow()
    }

    fun toggleCompanionActive(compId: String) {
        handleCompanionToggleActive(session, compId)
        emitUiNow()
    }

    fun setCompanionStance(compId: String, stance: CompanionStance) {
        handleCompanionSetStance(session, compId, stance)
        emitUiNow()
    }

    fun healCompanion(compId: String) {
        handleCompanionHeal(session, compId)
        emitUiNow()
    }

    fun awakenCompanion(compId: String) {
        handleCompanionAwaken(session, compId, simCallbacks)
        emitUiNow()
    }

    fun releaseCompanion(compId: String) {
        handleCompanionRelease(session, compId)
        emitUiNow()
    }

    fun sootheTaming() {
        performTamingSoothe(session, simCallbacks)
        emitUiNow()
    }

    fun offerTamingBait() {
        performTamingOfferBait(session, simCallbacks)
        emitUiNow()
    }

    fun bindTaming() {
        performTamingBind(session, simCallbacks)
        emitUiNow()
    }

    fun cancelTaming() {
        cancelTamingRitual(session, "Stepped back from the ritual.")
        emitUiNow()
    }

    fun researchSpell(spellId: SpellId, tutorGoldOnly: Boolean = false) {
        handleResearchSpell(session, spellId, tutorGoldOnly, simCallbacks)
        emitUiNow()
    }

    fun togglePinSpell(spellId: SpellId) {
        handleTogglePinSpell(session, spellId)
        emitUiNow()
    }

    // --- Debug Workbench ---
    fun unlockDebug(code: String): Boolean {
        return if (code.trim().equals("xtmn8", ignoreCase = true)) {
            updateSettings { it.copy(debugUnlocked = true) }
            sfx.skillUp()
            emitUiNow()
            true
        } else {
            false
        }
    }

    fun debugSetTimeOfDay(tod: Double) {
        session.timeOfDay = tod.coerceIn(0.0, 0.999)
        reconcileNpcSchedulesInstant(session)
        emitUiNow()
    }

    fun debugAdvanceTime(hours: Double) {
        val next = session.timeOfDay + hours / 24.0
        if (next >= 1.0) {
            session.dayCount += next.toInt()
        }
        session.timeOfDay = ((next % 1.0) + 1.0) % 1.0
        reconcileNpcSchedulesInstant(session)
        emitUiNow()
    }

    fun debugToggleFreezeTime() {
        freezeTime = !freezeTime
        emitUiNow()
    }

    fun debugSetWeather(weather: WeatherKind) {
        session.weather = weather
        emitUiNow()
    }

    fun debugPatchPlayerVitals(
        gold: Int? = null,
        fame: Int? = null,
        rep: Int? = null,
        hp: Double? = null,
        mp: Double? = null,
        stamina: Double? = null,
        hunger: Double? = null,
        hydration: Double? = null,
        rest: Double? = null,
        saddlebagTier: Int? = null,
    ) {
        val p = session.player
        gold?.let { p.gold = max(0, it) }
        fame?.let { p.fame = max(0, it) }
        rep?.let { p.reputation = it }
        hp?.let { p.hp = it.coerceIn(1.0, p.maxHp) }
        mp?.let { p.mp = it.coerceIn(0.0, p.maxMp) }
        stamina?.let { p.stamina = it.coerceIn(0.0, p.maxStamina) }
        hunger?.let { p.hunger = it.coerceIn(0.0, 100.0) }
        hydration?.let { p.hydration = it.coerceIn(0.0, 100.0) }
        rest?.let { p.rest = it.coerceIn(0.0, 100.0) }
        saddlebagTier?.let { p.saddlebagTier = it.coerceIn(0, 3) }
        emitUiNow()
    }

    fun debugFullRestore() {
        val p = session.player
        if (p.isDead) resurrectPlayer(session, "Developer Altar")
        p.hp = p.maxHp
        p.mp = p.maxMp
        p.stamina = p.maxStamina
        p.hunger = 100.0
        p.hydration = 100.0
        p.rest = 100.0
        sfx.heal()
        emitUiNow()
    }

    fun debugLearnAllSpells() {
        val p = session.player
        for (sp in SPELLS) {
            if (sp.id !in p.knownSpells) p.knownSpells += sp.id
            if (sp.id !in p.hintedSpells) p.hintedSpells += sp.id
        }
        ensureQuickSpellSlotsValid(p)
        sfx.skillUp()
        setStatus(session, "Debug: Learned all ${SPELLS.size} Arcane Spells.")
        emitUiNow()
    }

    fun debugRevealZone() {
        val grid = session.exploredByZone.getOrPut(session.currentZone) { SaveRepository.createEmptyExplored() }
        for (y in 0 until MAP_SIZE) {
            for (x in 0 until MAP_SIZE) {
                grid[y][x] = true
            }
        }
        session.getZone().landmarks.forEach { it.discovered = true }
        session.exploredRleCache.remove(session.currentZone)
        session.minimapNeedsRebuild = true
        sfx.landmark()
        setStatus(session, "Debug: Revealed entire ${biomeName(session.currentZone)} map & landmarks.")
        emitUiNow()
    }

    fun debugGiveItem(templateId: String, qty: Int) {
        addInventoryItem(session, createItemFromTemplate(templateId, max(1, qty)))
        sfx.coin()
        emitUiNow()
    }

    fun debugSpawnGmGear() {
        val gmItems = listOf(
            FORGE_BLUEPRINTS.first { it.archetype == ItemArchetype.GREATSWORD } to MaterialId.OBSIDIAN,
            FORGE_BLUEPRINTS.first { it.archetype == ItemArchetype.WARSTAFF } to MaterialId.MITHRIL,
            FORGE_BLUEPRINTS.first { it.archetype == ItemArchetype.PLATE } to MaterialId.MITHRIL,
            FORGE_BLUEPRINTS.first { it.archetype == ItemArchetype.CROWNEDHELM } to MaterialId.MITHRIL,
            FORGE_BLUEPRINTS.first { it.archetype == ItemArchetype.TOWERSHIELD } to MaterialId.OBSIDIAN,
            FORGE_BLUEPRINTS.first { it.archetype == ItemArchetype.CLOAK } to MaterialId.MITHRIL,
        )
        for ((bp, mat) in gmItems) {
            val rolled = rollCraftedEquipment(bp, mat, VisualStyle.RUNED, TrimStyle.GOLD, "#7c3aed", 100.0, "GM Forge")
            addInventoryItem(session, rolled.item)
        }
        sfx.forge()
        setStatus(session, "Debug: Granted Masterwork Mithril & Obsidian Arsenal.")
        emitUiNow()
    }

    fun debugTeleportZone(zoneId: BiomeId) {
        session.ensureWorldLoaded()
        val prevZone = session.currentZone
        val targetZone = session.world.getValue(zoneId)
        val anchor = targetZone.nodes.firstOrNull { it.kind == NodeKind.WAYSTONE }
        val tx = anchor?.x ?: 190.0
        val ty = (anchor?.y ?: 190.0) + 1.5
        session.currentZone = zoneId
        session.currentInterior = null
        session.player.x = tx
        session.player.y = ty
        session.player.targetX = null
        session.player.targetY = null
        session.activeTaming = null
        session.activeHomesteadPlacement = null
        session.isSneaking = false
        session.stealthVisibility = 0.0
        session.stealthEyeState = StealthEyeState.HIDDEN
        session.stealthSmokeTimerSec = 0.0
        session.activePickpocket = null
        session.activeWatchConfrontation = null
        getActiveCompanions(session.player).forEachIndexed { idx, comp ->
            comp.x = tx + if (idx == 0) 1.0 else -1.0
            comp.y = ty + 0.6
        }
        unlockRealmLore(session, zoneId)
        val shiftedWeather = syncWeatherForBiomeTransition(session, prevZone, zoneId)
        session.worldTileChunkDirty = true
        session.minimapNeedsRebuild = true
        session.lastRevealX = -999
        session.rebuildPartition(zoneId)
        sfx.cast()
        val weatherSuffix = if (shiftedWeather != null) " (${shiftedWeather.label})" else ""
        setStatus(session, "Debug: Teleported to ${biomeName(zoneId)}$weatherSuffix.")
        emitUiNow()
    }

    fun debugSetSkill(skillId: SkillId, level: Double) {
        val clamped = level.coerceIn(0.0, 100.0)
        session.player.skills[skillId] = clamped
        if (skillId == SkillId.TACTICS) {
            session.player.maxStamina = 100.0 + (clamped * 0.6).toInt()
            session.player.stamina = session.player.maxStamina
        }
        emitUiNow()
    }

    fun debugSetAllSkills(level: Double) {
        val clamped = level.coerceIn(0.0, 100.0)
        for (s in SkillId.entries) {
            session.player.skills[s] = clamped
        }
        session.player.maxStamina = 100.0 + (clamped * 0.6).toInt()
        session.player.stamina = session.player.maxStamina
        sfx.skillUp()
        emitUiNow()
    }

    fun debugPlaySoundCue(cueId: String) {
        when (cueId) {
            "anvil_1" -> sfx.anvilStrike(1)
            "anvil_2" -> sfx.anvilStrike(2)
            "anvil_3" -> sfx.anvilStrike(3)
            "forge" -> sfx.forge()
            "smelt" -> sfx.smelt()
            "sword" -> sfx.swing(0f)
            "hit" -> sfx.hit(true, 0f)
            "parry" -> sfx.parry(0f)
            "bow" -> sfx.bowLoose(0f)
            "cast" -> sfx.cast(0f)
            "heal" -> sfx.heal()
            "coin" -> sfx.coin()
            "chest" -> sfx.chest()
            "skillup" -> sfx.skillUp()
            "landmark" -> sfx.landmark()
            "tame" -> sfx.tame(true)
            "fish" -> sfx.fishCatch()
            "wolf" -> sfx.creatureSound(EnemyKind.WOLF, CreatureAudioEvent.AGGRO, 0f)
            "wyvern" -> sfx.creatureSound(EnemyKind.ASH_WYVERN, CreatureAudioEvent.AGGRO, 0f)
            "lich" -> sfx.creatureSound(EnemyKind.LICH_LORD, CreatureAudioEvent.AGGRO, 0f)
            "voice_torin" -> sfx.humanVoice(HumanVoiceProfile.MASCULINE_GRUFF, VoiceEmotion.GREET, 0.94f, 0f)
            "voice_lyra" -> sfx.humanVoice(HumanVoiceProfile.FEMININE_CLEAR, VoiceEmotion.GREET, 1.18f, 0f)
            "death" -> sfx.death()
            "resurrect" -> sfx.resurrect()
        }
    }

    fun debugReplayCutscene() {
        val wasPlaying = (screen == ScreenMode.PLAYING)
        activeModal = ActiveModal.NONE
        enterCutsceneMode(returnToPlaying = wasPlaying)
    }

    private fun emitUiNow() {
        lastUiEmitMs = System.currentTimeMillis()
        _uiState.value = buildSnapshot(forceHeavyStats = true)
        renderTick.longValue += 1L
    }

    private fun refreshHeavyHudStatsIfNeeded(force: Boolean) {
        if (session.world.isEmpty()) {
            cachedRealmSummaries = emptyList()
            cachedActiveZoneCompletionPct = 0
            cachedClaimableMilestonesCount = 0
            cachedClaimableDeedsCount = 0
            return
        }
        val nowMs = System.currentTimeMillis()
        if (!force && cachedRealmSummaries.isNotEmpty() && nowMs - lastHeavyHudStatsMs < 1_500L) {
            return
        }
        lastHeavyHudStatsMs = nowMs
        val summaries = getAllRealmSummaries(session)
        cachedRealmSummaries = summaries
        cachedActiveZoneCompletionPct = summaries.firstOrNull { it.zoneId == session.currentZone }?.completionPct ?: 0
        cachedClaimableMilestonesCount = summaries.sumOf { s ->
            REALM_MILESTONE_TIERS.count { t -> s.completionPct >= t && t !in s.claimedTiers }
        }
        cachedClaimableDeedsCount = evaluateHeroicDeeds(session).count { it.completed && !it.claimed }
    }

    private fun buildSnapshot(forceHeavyStats: Boolean = true): GameUiSnapshot {
        refreshHeavyHudStatsIfNeeded(force = forceHeavyStats)
        val p = session.player
        val weight = getInventoryWeight(p.inventory)
        val maxCarry = getPlayerMaxCarryWeight(p)
        val enc = getEncumbranceInfo(weight, maxCarry.toDouble(), p.skills[SkillId.ATHLETICS] ?: 0.0)
        val wepArch = p.equipment[EquipSlot.WEAPON]?.visuals?.archetype
        val techSpec = getWeaponTechniqueSpec(wepArch)
        val ownedOils = listOf("oil_fire", "oil_frost", "oil_venom", "oil_silver").sumOf { getInventoryResourceQty(p, it) }
        val activeBoss = if (session.world.isNotEmpty()) {
            findActiveEngagedBoss(session)?.let { b ->
                ActiveBossHudInfo(
                    id = b.id,
                    name = b.name,
                    title = b.eliteTitle ?: if (b.kind == EnemyKind.LICH_LORD) "Sovereign of the Pale Crown" else if (b.isBoss) "Realm Boss" else "Elite Quarry",
                    hp = b.hp,
                    maxHp = b.maxHp,
                    bossPhase = b.bossPhase,
                    shieldGuardActive = b.shieldGuardActive,
                    statuses = b.statusEffects.filter { it.remainingSec > 0.0 }.map { it.kind }.distinct(),
                )
            }
        } else null
        val ppCandidate = if (
            session.world.isNotEmpty() &&
            !p.isDead &&
            session.activePickpocket == null &&
            session.activeWatchConfrontation == null
        ) {
            findNearbyPickpocketCandidate(session)
        } else null
        val ppOdds = ppCandidate?.let {
            computePickpocketSuccessChance(session, it)
        } ?: 0
        val stolenCount = p.inventory.sumOf { if (it.isStolen) it.quantity else 0 }
        val smokeCount = getInventoryResourceQty(p, SMOKE_PELLET_TEMPLATE_ID)
        val writCount = getInventoryResourceQty(p, FORGED_WRIT_TEMPLATE_ID)
        return GameUiSnapshot(
            revision = ++revisionCounter,
            screen = screen,
            activeModal = activeModal,
            characterTab = characterTab,
            forgeTab = forgeTab,
            settingsTab = settingsTab,
            activeMerchantNpc = activeMerchantNpc,
            activeDialogueNpc = activeDialogueNpc,
            dialogueNodeId = dialogueNodeId,
            activeLoreBookId = activeLoreBookId,
            activeHouseStation = activeHouseStation,
            trackedSkill = trackedSkill,
            trackedSkillLevel = p.skills[trackedSkill] ?: 0.0,
            hasSavedGame = hasSavedGame,
            saveSlots = saveSlots,
            activeSaveSlot = activeSaveSlot,
            difficulty = p.difficulty,
            proximity = lastProximity,
            stationContext = currentStationContext(),
            autoMarchActive = session.autoMarchActive,
            isBlocking = p.blocking,
            isHoldingAttack = session.isHoldingAttack,
            fishingPhase = session.fishingPhase,
            statusMessage = session.statusMessage,
            statusVisible = session.statusAge < 9.5,
            timeOfDay = session.timeOfDay,
            dayCount = session.dayCount,
            weather = session.weather,
            freezeTime = freezeTime,
            cameraZoom = session.cameraZoom,
            cameraRot = session.cameraRot,
            currentZone = session.currentZone,
            currentInteriorName = session.getCurrentBuilding()?.name,
            hp = p.hp,
            maxHp = p.maxHp,
            mp = p.mp,
            maxMp = p.maxMp,
            stamina = p.stamina,
            maxStamina = p.maxStamina,
            hunger = p.hunger,
            hydration = p.hydration,
            rest = p.rest,
            gold = p.gold,
            fame = p.fame,
            reputation = p.reputation,
            isDead = p.isDead,
            playerX = p.x,
            playerY = p.y,
            activeSpellId = p.activeSpellId,
            knownSpells = p.knownSpells.toList(),
            pinnedSpells = p.pinnedSpells.toList(),
            quickSpellSlots = List(3) { idx -> p.quickSpellSlots.getOrNull(idx) },
            hintedSpells = p.hintedSpells.toList(),
            hasArcaneFocus = hasEquippedArcaneFocus(p),
            equippedFocusName = getEquippedArcaneFocus(p)?.name,
            equippedFocusPerkBadge = getArcaneFocusPerk(getEquippedArcaneFocus(p)?.visuals?.archetype)?.badge,
            attackCooldown = p.attackCooldown,
            activeCompanion = p.companions.firstOrNull { it.active }?.copy(),
            activeCompanions = p.companions.filter { it.active }.map { it.copy() },
            maxActiveCompanions = getMaxActiveCompanions(p.skills[SkillId.TAMING] ?: 0.0),
            activeTaming = session.activeTaming?.copy(),
            questsCompletedCount = session.quests.count { it.stage >= 99 },
            activeBuffs = p.activeBuffs.map { it.copy() },
            carryWeightLb = weight,
            maxCarryWeightLb = maxCarry,
            encumbrance = enc,
            equippedWeaponArchetype = wepArch,
            isRangedWeapon = isRangedWeaponArchetype(wepArch),
            combatStance = p.combatStance,
            activeBladeOil = p.activeBladeOil,
            bladeOilRemainingSec = p.bladeOilRemainingSec,
            ownedOilCount = ownedOils,
            activeAmmoKind = p.activeAmmoKind,
            activeAmmoCount = getActiveAmmoCount(p, p.activeAmmoKind),
            techniqueName = techSpec.name,
            techniqueShortLabel = techSpec.shortLabel,
            techniqueAccentHex = techSpec.accentHex,
            techniqueCooldown = p.techniqueCooldown,
            techniqueMaxCooldown = techSpec.cooldownSec,
            dodgeCooldown = p.dodgeCooldown,
            parryWindowSec = p.parryWindowSec,
            riposteReadySec = p.riposteReadySec,
            bowDrawing = p.bowDrawing,
            bowDrawSec = p.bowDrawSec,
            crossbowReloadSec = p.crossbowReloadSec,
            playerStatuses = p.statusEffects.filter { it.remainingSec > 0.0 }.map { it.copy() },
            activeBoss = activeBoss,
            dungeonDelve = if (session.world.isNotEmpty()) computeDungeonDelveHudInfo(session) else null,
            exposureWet = p.exposureWet,
            exposureCold = p.exposureCold,
            exposureHeat = p.exposureHeat,
            gearInsulation = computeGearInsulation(p),
            gatherStreak = session.gatherStreak,
            gatherStreakTimer = session.gatherStreakTimer,
            activeLockpick = session.activeLockpick?.copy(),
            activeTavernDice = session.activeTavernDice?.copy(),
            hasDiceRerollPerk = hasTavernDiceRerollPerk(p),
            activeSetBonuses = computeActiveSetBonuses(p),
            ownedBombCount = getOwnedBombCount(p),
            primaryBombName = getPrimaryOwnedBomb(p)?.name,
            primaryBombColorHex = getPrimaryOwnedBomb(p)?.colorHex,
            spyglassCooldownSec = p.spyglassCooldownSec,
            gathererSenseUnlocked = computeGathererSenseStats(p).unlocked,
            gathererSenseCooldownSec = p.gathererSenseCooldownSec,
            gathererSenseActiveSec = session.gathererSenseHighlightTimer,
            activePickaxeName = findBestPackTool(p, GatheringToolFamily.PICKAXE)?.name,
            activeHatchetName = findBestPackTool(p, GatheringToolFamily.HATCHET)?.name,
            activeSickleName = findBestPackTool(p, GatheringToolFamily.SICKLE)?.name,
            treasureClueCount = p.treasureClues.size,
            treasureHuntsCompleted = p.treasureHuntsCompleted,
            activeZoneCompletionPct = cachedActiveZoneCompletionPct,
            claimableMilestonesCount = cachedClaimableMilestonesCount,
            realmSummaries = cachedRealmSummaries,
            season = getSeasonForDay(session.dayCount),
            activeAetherWardShield = session.activeAetherWardShield,
            activeAetherWardMax = session.activeAetherWardMax,
            activeAetherWardTimer = session.activeAetherWardTimer,
            activeConstructTimer = session.activeConstructTimer,
            activeConstructCooldown = session.activeConstructCooldown,
            activeConstructName = session.activeConstructName,
            discoveredBlueprints = p.discoveredBlueprints.toList(),
            unlockedCraftingPerks = p.unlockedCraftingPerks.toList(),
            festivalRibbons = p.festivalRibbons,
            arenaTokens = p.arenaTokens,
            mythicSigils = p.mythicSigils,
            arenaBestWaveTier = p.arenaBestWaveTier,
            mythicRiftClears = p.mythicRiftClears,
            homesteadTier = p.homesteadTier,
            homesteadZone = p.homesteadZone,
            homesteadX = p.homesteadX,
            homesteadY = p.homesteadY,
            activeHomesteadPlacement = session.activeHomesteadPlacement?.let { hp ->
                hp.copy(tileValidity = hp.tileValidity.toList())
            },
            campStyle = p.campStyle,
            houseMaterial = p.houseMaterial,
            homesteadPrimaryColor = p.homesteadPrimaryColor,
            homesteadRoofColor = p.homesteadRoofColor,
            homesteadAccentColor = p.homesteadAccentColor,
            campDecorUnlocked = p.campDecorUnlocked.toList(),
            homesteadUpgrades = p.homesteadUpgrades.toList(),
            claimedDeeds = p.claimedDeeds.toList(),
            claimableDeedsCount = cachedClaimableDeedsCount,
            activeArenaSession = session.activeArenaSession?.copy(
                waveEnemyIds = session.activeArenaSession?.waveEnemyIds?.toMutableList() ?: mutableListOf(),
            ),
            activeRiftTrial = session.activeRiftTrial?.copy(),
            unlockedRiftBossIds = getUnlockedRiftBossIds(p, session.quests),
            activeRoadsideEvent = session.activeRoadsideEvent?.copy(
                raiderIds = session.activeRoadsideEvent?.raiderIds?.toMutableList() ?: mutableListOf(),
            ),
            isSneaking = session.isSneaking,
            stealthVisibility = session.stealthVisibility,
            stealthEyeState = session.stealthEyeState,
            stealthSmokeTimerSec = session.stealthSmokeTimerSec,
            bountyGold = p.bountyGold,
            crimeHeat = p.crimeHeat,
            stolenItemCount = stolenCount,
            smokePelletCount = smokeCount,
            forgedWritCount = writCount,
            pickpocketCandidateName = ppCandidate?.name,
            pickpocketCandidateIsRich = ppCandidate?.profile?.isRichTarget == true,
            pickpocketSuccessOdds = ppOdds,
            activePickpocket = session.activePickpocket?.copy(),
            activeWatchConfrontation = session.activeWatchConfrontation?.copy(),
            activeAnomaly = session.activeAnomaly?.copy(),
            unreadLettersCount = p.receivedLetters.count { it !in p.readLetters },
            readyMysteriesCount = p.mysteryProgress.values.count { it.stage == MysteryStage.DECISION_READY },
            solvedMysteriesCount = p.mysteryProgress.values.count { it.stage == MysteryStage.SOLVED },
        )
    }

    override fun onCleared() {
        super.onCleared()
        stopSimulationLoop()
        sfx.stopMusic()
        sfx.stopAmbience()
    }
}
