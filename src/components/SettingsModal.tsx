import React, { useState } from 'react';
import {
  X,
  Volume2,
  VolumeX,
  Music,
  Palette,
  Sun,
  Eye,
  RotateCcw,
  Sparkles,
  Check,
  Gamepad2,
  Zap,
  Wrench,
  KeyRound,
} from 'lucide-react';
import {
  GameSettings,
  UI_PRESETS,
  UiThemePreset,
  UiCornerStyle,
  UiFontStyle,
  UiTextTone,
  getAccentHsl,
} from '../game/settings';
import { sfx } from '../game/sound';
import { DebugBridge, DebugTabPanel } from './DebugTabPanel';

interface SettingsModalProps {
  isOpen: boolean;
  settings: GameSettings;
  onUpdateSettings: (updater: (prev: GameSettings) => GameSettings) => void;
  onResetDefaults: () => void;
  onClose: () => void;
  debug?: DebugBridge;
}

type SettingsTab = 'audio' | 'video' | 'colors' | 'controls' | 'debug';

const DEBUG_UNLOCK_CODE = 'xtmn8';

export const SettingsModal = React.memo(function SettingsModal({
  isOpen,
  settings,
  onUpdateSettings,
  onResetDefaults,
  onClose,
  debug,
}: SettingsModalProps) {
  const [activeTab, setActiveTab] = useState<SettingsTab>('audio');
  const [testSoundState, setTestSoundState] = useState<'idle' | 'playing'>('idle');
  const [unlockPromptOpen, setUnlockPromptOpen] = useState(false);
  const [codeInput, setCodeInput] = useState('');
  const [codeError, setCodeError] = useState(false);

  React.useEffect(() => {
    if (!settings.debugUnlocked && activeTab === 'debug') {
      setActiveTab('audio');
    }
  }, [settings.debugUnlocked, activeTab]);

  if (!isOpen) return null;

  const handleSubmitDebugCode = (e: React.FormEvent) => {
    e.preventDefault();
    if (codeInput.trim().toLowerCase() === DEBUG_UNLOCK_CODE) {
      setCodeError(false);
      setCodeInput('');
      setUnlockPromptOpen(false);
      onUpdateSettings((prev) => ({ ...prev, debugUnlocked: true }));
      setActiveTab('debug');
      sfx.previewSfx(() => sfx.skillUp());
    } else {
      setCodeError(true);
      sfx.previewSfx(() => sfx.lockpick(false));
    }
  };

  const handleLockDebug = () => {
    onUpdateSettings((prev) => ({ ...prev, debugUnlocked: false }));
    if (activeTab === 'debug') {
      setActiveTab('audio');
    }
  };

  const accentHsl = getAccentHsl(
    settings.uiAccentHue,
    settings.uiAccentSaturation,
    settings.uiAccentLightness
  );

  const handleTestSfx = () => {
    setTestSoundState('playing');
    sfx.coin();
    setTimeout(() => {
      sfx.swing();
      setTimeout(() => setTestSoundState('idle'), 300);
    }, 180);
  };

  const selectPreset = (preset: UiThemePreset) => {
    sfx.click();
    onUpdateSettings((prev) => ({
      ...prev,
      uiThemePreset: preset.id,
      uiSurfaceHue: preset.surfaceHue,
      uiSurfaceSaturation: preset.surfaceSat,
      uiSurfaceLightness: preset.surfaceLight,
      uiBorderContrast: preset.borderContrast,
      uiBackgroundOpacity: preset.bgOpacity,
      uiCornerStyle: preset.cornerStyle,
      uiFontStyle: preset.fontStyle,
      uiTextTone: preset.textTone,
      uiAccentHue: preset.hue,
      uiAccentSaturation: preset.sat,
      uiAccentLightness: preset.light,
    }));
  };

  return (
    <div
      className="fixed inset-0 z-50 bg-black/80 backdrop-blur-sm flex items-center justify-center p-2 sm:p-4 animate-in fade-in duration-150"
      onClick={(e) => {
        if (e.target === e.currentTarget) onClose();
      }}
    >
      <div
        className="relative w-full max-w-2xl bg-[#161920] border border-[#2e3544] rounded-lg shadow-2xl flex flex-col max-h-[92vh] overflow-hidden text-[#e7e5e0] modal-themed"
      >
        {/* Header */}
        <div className="flex items-center justify-between px-5 py-3.5 border-b border-[#282d3b] bg-[#12141a] shrink-0">
          <h2 className="text-base sm:text-lg font-bold tracking-wide text-[#f5e6c4] font-display">
            Settings
          </h2>
          <button
            type="button"
            onClick={onClose}
            aria-label="Close settings"
            className="p-1.5 rounded text-[#8f96a3] hover:text-white hover:bg-[#222734] transition-colors"
          >
            <X className="w-5 h-5" />
          </button>
        </div>

        {/* Tab Navigation */}
        <div className="flex border-b border-[#282d3b] bg-[#111317] shrink-0 px-2 sm:px-4 overflow-x-auto scrollbar-none">
          <button
            type="button"
            onClick={() => {
              sfx.click();
              setActiveTab('audio');
            }}
            className={`flex items-center gap-2 px-3.5 py-2.5 text-xs sm:text-sm font-semibold border-b-2 transition-all whitespace-nowrap ${
              activeTab === 'audio'
                ? 'text-[#f5e6c4] border-current'
                : 'text-[#8890a0] border-transparent hover:text-[#c4cad4]'
            }`}
            style={{
              borderColor: activeTab === 'audio' ? accentHsl : 'transparent',
              color: activeTab === 'audio' ? accentHsl : undefined,
            }}
          >
            <Volume2 className="w-4 h-4" />
            <span>Audio</span>
          </button>

          <button
            type="button"
            onClick={() => {
              sfx.click();
              setActiveTab('video');
            }}
            className={`flex items-center gap-2 px-3.5 py-2.5 text-xs sm:text-sm font-semibold border-b-2 transition-all whitespace-nowrap ${
              activeTab === 'video'
                ? 'text-[#f5e6c4] border-current'
                : 'text-[#8890a0] border-transparent hover:text-[#c4cad4]'
            }`}
            style={{
              borderColor: activeTab === 'video' ? accentHsl : 'transparent',
              color: activeTab === 'video' ? accentHsl : undefined,
            }}
          >
            <Eye className="w-4 h-4" />
            <span>Display</span>
          </button>

          <button
            type="button"
            onClick={() => {
              sfx.click();
              setActiveTab('colors');
            }}
            className={`flex items-center gap-2 px-3.5 py-2.5 text-xs sm:text-sm font-semibold border-b-2 transition-all whitespace-nowrap ${
              activeTab === 'colors'
                ? 'text-[#f5e6c4] border-current'
                : 'text-[#8890a0] border-transparent hover:text-[#c4cad4]'
            }`}
            style={{
              borderColor: activeTab === 'colors' ? accentHsl : 'transparent',
              color: activeTab === 'colors' ? accentHsl : undefined,
            }}
          >
            <Palette className="w-4 h-4" />
            <span>Theme</span>
          </button>

          <button
            type="button"
            onClick={() => {
              sfx.click();
              setActiveTab('controls');
            }}
            className={`flex items-center gap-2 px-3.5 py-2.5 text-xs sm:text-sm font-semibold border-b-2 transition-all whitespace-nowrap ${
              activeTab === 'controls'
                ? 'text-[#f5e6c4] border-current'
                : 'text-[#8890a0] border-transparent hover:text-[#c4cad4]'
            }`}
            style={{
              borderColor: activeTab === 'controls' ? accentHsl : 'transparent',
              color: activeTab === 'controls' ? accentHsl : undefined,
            }}
          >
            <Gamepad2 className="w-4 h-4" />
            <span>Controls</span>
          </button>

          {settings.debugUnlocked && (
            <button
              type="button"
              onClick={() => {
                sfx.click();
                setActiveTab('debug');
              }}
              className={`flex items-center gap-2 px-3.5 py-2.5 text-xs sm:text-sm font-semibold border-b-2 transition-all whitespace-nowrap ${
                activeTab === 'debug'
                  ? 'text-[#38bdf8] border-current'
                  : 'text-[#8890a0] border-transparent hover:text-[#bae6fd]'
              }`}
              style={{
                borderColor: activeTab === 'debug' ? '#38bdf8' : 'transparent',
                color: activeTab === 'debug' ? '#38bdf8' : undefined,
              }}
            >
              <Wrench className="w-4 h-4" />
              <span>Debug</span>
            </button>
          )}
        </div>

        {/* Tab Content Body */}
        <div className="flex-1 overflow-y-auto p-4 sm:p-6 space-y-5 bg-[#161920]">
          {/* TAB 1: AUDIO SETTINGS */}
          {activeTab === 'audio' && (
            <div className="space-y-5 max-w-xl mx-auto">
              {/* Quick Toggles */}
              <div className="grid grid-cols-2 gap-3">
                <button
                  type="button"
                  onClick={() => {
                    const next = !settings.muted;
                    sfx.click();
                    onUpdateSettings((prev) => ({ ...prev, muted: next }));
                  }}
                  className={`p-3 rounded border text-left flex items-center justify-between transition-colors ${
                    settings.muted
                      ? 'bg-[#291719] border-[#e13550] text-[#fca5a5]'
                      : 'bg-[#1b202a] border-[#2e3544] text-[#cbd0da] hover:border-[#434c60]'
                  }`}
                >
                  <div className="flex items-center gap-2.5">
                    {settings.muted ? (
                      <VolumeX className="w-5 h-5 text-[#f87171]" />
                    ) : (
                      <Volume2 className="w-5 h-5 text-[#34d399]" />
                    )}
                    <div className="text-xs font-bold">Master Audio</div>
                  </div>
                  <span
                    className={`text-[10px] uppercase font-bold px-2 py-0.5 rounded ${
                      settings.muted ? 'bg-[#5f1d24] text-red-200' : 'bg-[#163828] text-emerald-300'
                    }`}
                  >
                    {settings.muted ? 'Off' : 'On'}
                  </span>
                </button>

                <button
                  type="button"
                  onClick={() => {
                    const next = !settings.musicEnabled;
                    sfx.click();
                    onUpdateSettings((prev) => ({ ...prev, musicEnabled: next }));
                  }}
                  className={`p-3 rounded border text-left flex items-center justify-between transition-colors ${
                    !settings.musicEnabled
                      ? 'bg-[#212530] border-[#384052] text-[#8f96a3]'
                      : 'bg-[#1b202a] border-[#2e3544] text-[#cbd0da] hover:border-[#434c60]'
                  }`}
                >
                  <div className="flex items-center gap-2.5">
                    <Music
                      className={`w-5 h-5 ${
                        settings.musicEnabled ? 'text-[#38bdf8]' : 'text-[#64748b]'
                      }`}
                    />
                    <div className="text-xs font-bold">Music</div>
                  </div>
                  <span
                    className={`text-[10px] uppercase font-bold px-2 py-0.5 rounded ${
                      settings.musicEnabled
                        ? 'bg-[#163044] text-sky-300'
                        : 'bg-[#202530] text-[#717b8c]'
                    }`}
                  >
                    {settings.musicEnabled ? 'On' : 'Off'}
                  </span>
                </button>
              </div>

              {/* Master Volume */}
              <div className="bg-[#12141a] border border-[#262c38] rounded-md p-3.5 space-y-2">
                <div className="flex justify-between items-center text-xs">
                  <span className="font-semibold text-[#f5e6c4]">Master Volume</span>
                  <span className="font-mono text-[#cbd0da] font-bold">
                    {settings.masterVolume}%
                  </span>
                </div>
                <input
                  type="range"
                  min="0"
                  max="100"
                  step="1"
                  value={settings.masterVolume}
                  onChange={(e) => {
                    const val = Number(e.target.value);
                    onUpdateSettings((prev) => ({ ...prev, masterVolume: val }));
                  }}
                  className="w-full h-2 bg-[#252a36] rounded-lg appearance-none cursor-pointer accent-[#c89b3c]"
                />
              </div>

              {/* Sound FX Volume */}
              <div className="bg-[#12141a] border border-[#262c38] rounded-md p-3.5 space-y-2">
                <div className="flex justify-between items-center text-xs">
                  <span className="font-semibold text-[#f5e6c4]">Sound Effects</span>
                  <span className="font-mono text-[#cbd0da] font-bold">
                    {settings.sfxVolume}%
                  </span>
                </div>
                <input
                  type="range"
                  min="0"
                  max="100"
                  step="1"
                  value={settings.sfxVolume}
                  onChange={(e) => {
                    const val = Number(e.target.value);
                    onUpdateSettings((prev) => ({ ...prev, sfxVolume: val }));
                  }}
                  className="w-full h-2 bg-[#252a36] rounded-lg appearance-none cursor-pointer accent-[#c89b3c]"
                />
                <div className="flex justify-end pt-1">
                  <button
                    type="button"
                    onClick={handleTestSfx}
                    disabled={testSoundState === 'playing'}
                    className="text-xs px-2.5 py-1 rounded bg-[#202532] border border-[#343b4d] hover:border-[#c89b3c] text-[#cbd0da] transition-colors"
                  >
                    {testSoundState === 'playing' ? 'Playing...' : 'Test SFX'}
                  </button>
                </div>
              </div>

              {/* Ambience Volume */}
              <div className="bg-[#12141a] border border-[#262c38] rounded-md p-3.5 space-y-2">
                <div className="flex justify-between items-center text-xs">
                  <span className="font-semibold text-[#f5e6c4]">Ambience</span>
                  <span className="font-mono text-[#cbd0da] font-bold">
                    {settings.ambientVolume}%
                  </span>
                </div>
                <input
                  type="range"
                  min="0"
                  max="100"
                  step="1"
                  value={settings.ambientVolume}
                  onChange={(e) => {
                    const val = Number(e.target.value);
                    onUpdateSettings((prev) => ({ ...prev, ambientVolume: val }));
                  }}
                  className="w-full h-2 bg-[#252a36] rounded-lg appearance-none cursor-pointer accent-[#c89b3c]"
                />
              </div>

              {/* Music Volume */}
              <div className="bg-[#12141a] border border-[#262c38] rounded-md p-3.5 space-y-2">
                <div className="flex justify-between items-center text-xs">
                  <span className="font-semibold text-[#f5e6c4]">Music Volume</span>
                  <span className="font-mono text-[#cbd0da] font-bold">
                    {settings.musicVolume}%
                  </span>
                </div>
                <input
                  type="range"
                  min="0"
                  max="100"
                  step="1"
                  value={settings.musicVolume}
                  onChange={(e) => {
                    const val = Number(e.target.value);
                    onUpdateSettings((prev) => ({ ...prev, musicVolume: val }));
                  }}
                  className="w-full h-2 bg-[#252a36] rounded-lg appearance-none cursor-pointer accent-[#c89b3c]"
                />
              </div>
            </div>
          )}

          {/* TAB 2: GRAPHICS & DISPLAY */}
          {activeTab === 'video' && (
            <div className="space-y-5 max-w-xl mx-auto">
              {/* Lighting Intensity */}
              <div className="bg-[#12141a] border border-[#262c38] rounded-md p-4 space-y-2.5">
                <div className="flex justify-between items-center">
                  <div className="flex items-center gap-2">
                    <Sun className="w-4 h-4 text-[#fbbf24]" />
                    <span className="text-xs sm:text-sm font-semibold text-[#f5e6c4]">
                      Lighting Intensity
                    </span>
                  </div>
                  <span className="font-mono text-xs sm:text-sm text-[#cbd0da] font-bold">
                    {settings.lightingIntensity}%
                  </span>
                </div>
                <input
                  type="range"
                  min="50"
                  max="180"
                  step="5"
                  value={settings.lightingIntensity}
                  onChange={(e) => {
                    const val = Number(e.target.value);
                    onUpdateSettings((prev) => ({ ...prev, lightingIntensity: val }));
                  }}
                  className="w-full h-2 bg-[#252a36] rounded-lg appearance-none cursor-pointer accent-[#fbbf24]"
                />
                <div className="flex justify-between text-[10px] text-[#6d7482]">
                  <span>50% (Subtle)</span>
                  <span>100% (Balanced)</span>
                  <span>180% (Vivid)</span>
                </div>
              </div>

              {/* Shadow Opacity */}
              <div className="bg-[#12141a] border border-[#262c38] rounded-md p-4 space-y-2.5">
                <div className="flex justify-between items-center">
                  <div className="flex items-center gap-2">
                    <span className="w-3.5 h-3.5 rounded-full bg-black/60 border border-white/20 inline-block" />
                    <span className="text-xs sm:text-sm font-semibold text-[#f5e6c4]">
                      Shadow Opacity
                    </span>
                  </div>
                  <span className="font-mono text-xs sm:text-sm text-[#cbd0da] font-bold">
                    {settings.shadowOpacity}%
                  </span>
                </div>
                <input
                  type="range"
                  min="10"
                  max="90"
                  step="5"
                  value={settings.shadowOpacity}
                  onChange={(e) => {
                    const val = Number(e.target.value);
                    onUpdateSettings((prev) => ({ ...prev, shadowOpacity: val }));
                  }}
                  className="w-full h-2 bg-[#252a36] rounded-lg appearance-none cursor-pointer accent-[#94a3b8]"
                />
                <div className="flex justify-between text-[10px] text-[#6d7482]">
                  <span>10% (Faint)</span>
                  <span>40% (Standard)</span>
                  <span>90% (Deep)</span>
                </div>
              </div>

              {/* Render Distance */}
              <div className="bg-[#12141a] border border-[#262c38] rounded-md p-4 space-y-2.5">
                <div className="flex justify-between items-center">
                  <div className="flex items-center gap-2">
                    <Eye className="w-4 h-4 text-[#38bdf8]" />
                    <span className="text-xs sm:text-sm font-semibold text-[#f5e6c4]">
                      World Render Distance
                    </span>
                  </div>
                  <span className="font-mono text-xs sm:text-sm text-[#cbd0da] font-bold">
                    {settings.renderDistance} tiles
                  </span>
                </div>

                <input
                  type="range"
                  min="12"
                  max="32"
                  step="1"
                  value={settings.renderDistance}
                  onChange={(e) => {
                    const val = Number(e.target.value);
                    onUpdateSettings((prev) => ({ ...prev, renderDistance: val }));
                  }}
                  className="w-full h-2 bg-[#252a36] rounded-lg appearance-none cursor-pointer accent-[#38bdf8]"
                />
                <div className="flex justify-between text-[10px] text-[#6d7482]">
                  <span>12 tiles (Max FPS · Safe aggro)</span>
                  <span>22 tiles (Default)</span>
                  <span>32 tiles (Vast)</span>
                </div>
              </div>

              {/* Bloom / Atmosphere Toggle */}
              <div className="bg-[#12141a] border border-[#262c38] rounded-md p-4 flex items-center justify-between">
                <div className="space-y-0.5 pr-4">
                  <div className="flex items-center gap-2">
                    <Sparkles className="w-4 h-4 text-[#a855f7]" />
                    <span className="text-xs sm:text-sm font-semibold text-[#f5e6c4]">
                      Night Bloom & Glints
                    </span>
                  </div>
                  <p className="text-[11px] text-[#8f96a3]">
                    Soft glow around spells, fires, and lanterns at night.
                  </p>
                </div>
                <button
                  type="button"
                  onClick={() => {
                    const next = !settings.enableBloom;
                    sfx.click();
                    onUpdateSettings((prev) => ({ ...prev, enableBloom: next }));
                  }}
                  className={`min-h-[44px] px-3 rounded border text-xs font-semibold shrink-0 transition-colors ${
                    settings.enableBloom
                      ? 'bg-[#2e1d3b] border-[#a855f7] text-[#e9d5ff]'
                      : 'bg-[#1e222c] border-[#303746] text-[#788292]'
                  }`}
                >
                  {settings.enableBloom ? 'Enabled' : 'Disabled'}
                </button>
              </div>

              {/* Fast Lighting Toggle */}
              <div className="bg-[#12141a] border border-[#262c38] rounded-md p-4 flex items-center justify-between">
                <div className="space-y-0.5 pr-4">
                  <div className="flex items-center gap-2">
                    <Zap className="w-4 h-4 text-[#fbbf24]" />
                    <span className="text-xs sm:text-sm font-semibold text-[#f5e6c4]">
                      Fast Lighting Mode
                    </span>
                  </div>
                  <p className="text-[11px] text-[#8f96a3]">
                    Lightweight lighting pass for higher FPS on mobile.
                  </p>
                </div>
                <button
                  type="button"
                  onClick={() => {
                    const next = !settings.fastLighting;
                    sfx.click();
                    onUpdateSettings((prev) => ({ ...prev, fastLighting: next }));
                  }}
                  className={`min-h-[44px] px-3 rounded border text-xs font-semibold shrink-0 transition-colors ${
                    settings.fastLighting
                      ? 'bg-[#2c2414] border-[#fbbf24] text-[#fde68a]'
                      : 'bg-[#1e222c] border-[#303746] text-[#788292]'
                  }`}
                >
                  {settings.fastLighting ? 'Enabled' : 'Disabled'}
                </button>
              </div>

              {/* Show HUD Info Boxes Toggle */}
              <div className="bg-[#12141a] border border-[#262c38] rounded-md p-4 flex items-center justify-between">
                <div className="space-y-0.5 pr-4">
                  <div className="flex items-center gap-2">
                    <Eye className="w-4 h-4 text-[#38bdf8]" />
                    <span className="text-xs sm:text-sm font-semibold text-[#f5e6c4]">
                      HUD Info Boxes (Status, Skills & Companion)
                    </span>
                  </div>
                  <p className="text-[11px] text-[#8f96a3]">
                    Show or hide status message, tracked skill bar, and companion widget globally on the play HUD.
                  </p>
                </div>
                <button
                  type="button"
                  onClick={() => {
                    const next = !settings.showHudInfoBoxes;
                    sfx.click();
                    onUpdateSettings((prev) => ({ ...prev, showHudInfoBoxes: next }));
                  }}
                  className={`min-h-[44px] px-3 rounded border text-xs font-semibold shrink-0 transition-colors ${
                    settings.showHudInfoBoxes
                      ? 'bg-[#163044] border-[#38bdf8] text-[#bae6fd]'
                      : 'bg-[#1e222c] border-[#303746] text-[#788292]'
                  }`}
                >
                  {settings.showHudInfoBoxes ? 'Shown' : 'Hidden'}
                </button>
              </div>


            </div>
          )}

          {/* TAB 3: FULL UI THEME & CUSTOMIZATION */}
          {activeTab === 'colors' && (
            <div className="space-y-5 max-w-xl mx-auto">
              {/* Cohesive Theme Presets Grid */}
              <div className="space-y-2">
                <div className="flex items-center justify-between">
                  <label className="text-xs font-semibold text-[#f5e6c4]">
                    Cohesive UI Themes
                  </label>
                  <span className="text-[11px] font-mono-num text-[#8f96a3] capitalize">
                    Active: {UI_PRESETS.find((p) => p.id === settings.uiThemePreset)?.name ?? 'Custom'}
                  </span>
                </div>
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
                  {UI_PRESETS.map((p) => {
                    const active = settings.uiThemePreset === p.id;
                    return (
                      <button
                        key={p.id}
                        type="button"
                        onClick={() => selectPreset(p)}
                        className={`p-3 rounded border text-left flex flex-col justify-between transition-all ${
                          active
                            ? 'bg-[#222836] border-[#c89b3c] shadow-lg'
                            : 'bg-[#12141a] border-[#262c38] hover:border-[#3d4558]'
                        }`}
                      >
                        <div className="flex items-center justify-between w-full mb-1.5 gap-2">
                          <div className="flex items-center gap-2 min-w-0">
                            {/* Multi-layer theme swatch (Surface + Border + Accent) */}
                            <span
                              className="w-6 h-4 rounded-sm border flex items-center justify-end p-0.5 shrink-0"
                              style={{
                                backgroundColor: p.previewSurfaceHex,
                                borderColor: p.previewBorderHex,
                              }}
                            >
                              <span
                                className="w-2 h-2 rounded-full"
                                style={{ backgroundColor: p.previewHex }}
                              />
                            </span>
                            <span className="text-xs font-bold text-[#f5e6c4] truncate">
                              {p.name}
                            </span>
                          </div>
                          {active && (
                            <Check className="w-3.5 h-3.5 text-[#c89b3c] shrink-0" />
                          )}
                        </div>
                        <p className="text-[11px] text-[#8f96a3] leading-snug line-clamp-2">
                          {p.tagline}
                        </p>
                      </button>
                    );
                  })}
                </div>
              </div>

              {/* Live Theme Preview Card */}
              <div className="bg-[#12141a] border border-[#262c38] rounded-md p-3.5 space-y-2.5">
                <div className="flex items-center justify-between">
                  <span className="text-[11px] font-semibold uppercase tracking-wider text-[#8f96a3]">
                    Live UI Preview
                  </span>
                  <span className="text-[11px] font-mono-num text-[#8f96a3]">
                    {settings.uiCornerStyle} · {settings.uiFontStyle}
                  </span>
                </div>
                <div className="bg-[#161920] border border-[#2e3544] rounded-lg p-3 space-y-2.5">
                  <div className="flex items-center justify-between border-b border-[#222632] pb-2">
                    <div>
                      <h4 className="font-display text-sm font-bold text-[#f5e6c4]">
                        Anvil Keep Sanctuary
                      </h4>
                      <p className="text-[11px] text-[#8f96a3]">
                        Nested card surface, structural border, and typography.
                      </p>
                    </div>
                    <span className="text-xs font-mono-num font-bold text-[#c89b3c]">
                      450g
                    </span>
                  </div>
                  <div className="bg-[#111317] border border-[#262c38] rounded p-2.5 flex items-center justify-between gap-3">
                    <div className="min-w-0">
                      <div className="text-xs font-semibold text-[#e7e5e0] truncate">
                        Tempered Longsword
                      </div>
                      <div className="text-[11px] text-[#cbd0da] truncate">
                        Balanced edge forged for knights.
                      </div>
                    </div>
                    <div className="flex items-center gap-2 shrink-0">
                      <span className="px-2.5 py-1 rounded text-[11px] font-semibold bg-[#1d212b] border border-[#343a48] text-[#cbd0da]">
                        Inspect
                      </span>
                      <span className="px-2.5 py-1 rounded text-[11px] font-semibold bg-[#c89b3c] text-[#111317]">
                        Equip
                      </span>
                    </div>
                  </div>
                </div>
              </div>

              {/* Panels, Surfaces & Borders */}
              <div className="bg-[#12141a] border border-[#262c38] rounded-md p-4 space-y-4">
                <div className="flex justify-between items-center border-b border-[#222632] pb-2">
                  <span className="text-xs font-bold text-[#f5e6c4]">
                    Surfaces, Panels & Borders
                  </span>
                  <span className="text-[11px] font-mono-num text-[#8f96a3]">
                    hsl({settings.uiSurfaceHue}, {settings.uiSurfaceSaturation}%,{' '}
                    {settings.uiSurfaceLightness}%)
                  </span>
                </div>

                {/* Surface Hue */}
                <div className="space-y-1.5">
                  <div className="flex justify-between text-xs">
                    <span className="text-[#cbd0da]">Panel Color Hue</span>
                    <span className="font-mono-num text-[#f5e6c4]">
                      {settings.uiSurfaceHue}°
                    </span>
                  </div>
                  <input
                    type="range"
                    min="0"
                    max="360"
                    step="1"
                    value={settings.uiSurfaceHue}
                    onChange={(e) => {
                      const val = Number(e.target.value);
                      onUpdateSettings((prev) => ({
                        ...prev,
                        uiSurfaceHue: val,
                        uiThemePreset: 'custom',
                      }));
                    }}
                    style={{
                      background:
                        'linear-gradient(to right, #3a1f1f, #3a2e1f, #363a1f, #1f3a26, #1f363a, #1f273a, #2e1f3a, #3a1f2d, #3a1f1f)',
                    }}
                    className="w-full h-3 rounded-lg appearance-none cursor-pointer"
                  />
                </div>

                {/* Surface Tint Saturation */}
                <div className="space-y-1.5">
                  <div className="flex justify-between text-xs">
                    <span className="text-[#cbd0da]">Panel Tint Richness</span>
                    <span className="font-mono-num text-[#f5e6c4]">
                      {settings.uiSurfaceSaturation}%
                    </span>
                  </div>
                  <input
                    type="range"
                    min="0"
                    max="48"
                    step="1"
                    value={settings.uiSurfaceSaturation}
                    onChange={(e) => {
                      const val = Number(e.target.value);
                      onUpdateSettings((prev) => ({
                        ...prev,
                        uiSurfaceSaturation: val,
                        uiThemePreset: 'custom',
                      }));
                    }}
                    className="w-full h-2 bg-[#252a36] rounded-lg appearance-none cursor-pointer"
                  />
                </div>

                {/* Surface Brightness / Depth */}
                <div className="space-y-1.5">
                  <div className="flex justify-between text-xs">
                    <span className="text-[#cbd0da]">Panel Brightness</span>
                    <span className="font-mono-num text-[#f5e6c4]">
                      {settings.uiSurfaceLightness}%
                    </span>
                  </div>
                  <input
                    type="range"
                    min="5"
                    max="24"
                    step="1"
                    value={settings.uiSurfaceLightness}
                    onChange={(e) => {
                      const val = Number(e.target.value);
                      onUpdateSettings((prev) => ({
                        ...prev,
                        uiSurfaceLightness: val,
                        uiThemePreset: 'custom',
                      }));
                    }}
                    className="w-full h-2 bg-[#252a36] rounded-lg appearance-none cursor-pointer"
                  />
                </div>

                {/* Border Crispness */}
                <div className="space-y-1.5">
                  <div className="flex justify-between text-xs">
                    <span className="text-[#cbd0da]">Border Contrast</span>
                    <span className="font-mono-num text-[#f5e6c4]">
                      {settings.uiBorderContrast}%
                    </span>
                  </div>
                  <input
                    type="range"
                    min="20"
                    max="100"
                    step="2"
                    value={settings.uiBorderContrast}
                    onChange={(e) => {
                      const val = Number(e.target.value);
                      onUpdateSettings((prev) => ({
                        ...prev,
                        uiBorderContrast: val,
                        uiThemePreset: 'custom',
                      }));
                    }}
                    className="w-full h-2 bg-[#252a36] rounded-lg appearance-none cursor-pointer"
                  />
                </div>

                {/* Background Opacity */}
                <div className="space-y-1.5">
                  <div className="flex justify-between text-xs">
                    <span className="text-[#cbd0da]">Panel Opacity</span>
                    <span className="font-mono-num text-[#f5e6c4]">
                      {settings.uiBackgroundOpacity}%
                    </span>
                  </div>
                  <input
                    type="range"
                    min="60"
                    max="100"
                    step="2"
                    value={settings.uiBackgroundOpacity}
                    onChange={(e) => {
                      const val = Number(e.target.value);
                      onUpdateSettings((prev) => ({
                        ...prev,
                        uiBackgroundOpacity: val,
                        uiThemePreset: 'custom',
                      }));
                    }}
                    className="w-full h-2 bg-[#252a36] rounded-lg appearance-none cursor-pointer"
                  />
                </div>
              </div>

              {/* Frame Geometry & Typography */}
              <div className="bg-[#12141a] border border-[#262c38] rounded-md p-4 space-y-4">
                <div className="border-b border-[#222632] pb-2">
                  <span className="text-xs font-bold text-[#f5e6c4]">
                    Frame Geometry & Typography
                  </span>
                </div>

                {/* Corner Style */}
                <div className="space-y-1.5">
                  <span className="text-xs text-[#cbd0da] block">Corner Style</span>
                  <div className="grid grid-cols-3 gap-2">
                    {(
                      [
                        { id: 'sharp', label: 'Sharp' },
                        { id: 'balanced', label: 'Balanced' },
                        { id: 'ornate', label: 'Ornate' },
                      ] as { id: UiCornerStyle; label: string }[]
                    ).map((opt) => {
                      const active = settings.uiCornerStyle === opt.id;
                      return (
                        <button
                          key={opt.id}
                          type="button"
                          onClick={() => {
                            sfx.click();
                            onUpdateSettings((prev) => ({
                              ...prev,
                              uiCornerStyle: opt.id,
                              uiThemePreset: 'custom',
                            }));
                          }}
                          className={`min-h-[38px] px-3 py-1.5 rounded border text-xs font-semibold transition-colors ${
                            active
                              ? 'bg-[#c89b3c] border-[#c89b3c]'
                              : 'bg-[#181c25] border-[#2e3544] text-[#cbd0da] hover:border-[#434c60]'
                          }`}
                        >
                          {opt.label}
                        </button>
                      );
                    })}
                  </div>
                </div>

                {/* Font Style */}
                <div className="space-y-1.5">
                  <span className="text-xs text-[#cbd0da] block">Heading Typography</span>
                  <div className="grid grid-cols-3 gap-2">
                    {(
                      [
                        { id: 'classic', label: 'Fantasy Serif' },
                        { id: 'modern', label: 'Modern Sans' },
                        { id: 'gothic', label: 'Gothic' },
                      ] as { id: UiFontStyle; label: string }[]
                    ).map((opt) => {
                      const active = settings.uiFontStyle === opt.id;
                      return (
                        <button
                          key={opt.id}
                          type="button"
                          onClick={() => {
                            sfx.click();
                            onUpdateSettings((prev) => ({
                              ...prev,
                              uiFontStyle: opt.id,
                              uiThemePreset: 'custom',
                            }));
                          }}
                          className={`min-h-[38px] px-2.5 py-1.5 rounded border text-xs font-semibold transition-colors ${
                            active
                              ? 'bg-[#c89b3c] border-[#c89b3c]'
                              : 'bg-[#181c25] border-[#2e3544] text-[#cbd0da] hover:border-[#434c60]'
                          }`}
                        >
                          {opt.label}
                        </button>
                      );
                    })}
                  </div>
                </div>

                {/* Body Text Tone */}
                <div className="space-y-1.5">
                  <span className="text-xs text-[#cbd0da] block">Text Tone</span>
                  <div className="grid grid-cols-5 gap-1.5">
                    {(
                      [
                        { id: 'auto', label: 'Auto' },
                        { id: 'ivory', label: 'Ivory' },
                        { id: 'silver', label: 'Silver' },
                        { id: 'bone', label: 'Bone' },
                        { id: 'sage', label: 'Sage' },
                      ] as { id: UiTextTone; label: string }[]
                    ).map((opt) => {
                      const active = settings.uiTextTone === opt.id;
                      return (
                        <button
                          key={opt.id}
                          type="button"
                          onClick={() => {
                            sfx.click();
                            onUpdateSettings((prev) => ({
                              ...prev,
                              uiTextTone: opt.id,
                              uiThemePreset: 'custom',
                            }));
                          }}
                          className={`min-h-[36px] px-2 py-1 rounded border text-[11px] font-semibold transition-colors ${
                            active
                              ? 'bg-[#c89b3c] border-[#c89b3c]'
                              : 'bg-[#181c25] border-[#2e3544] text-[#cbd0da] hover:border-[#434c60]'
                          }`}
                        >
                          {opt.label}
                        </button>
                      );
                    })}
                  </div>
                </div>
              </div>

              {/* Accent & Highlights Adjustment Sliders */}
              <div className="bg-[#12141a] border border-[#262c38] rounded-md p-4 space-y-4">
                <div className="flex justify-between items-center border-b border-[#222632] pb-2">
                  <span className="text-xs font-bold text-[#f5e6c4]">
                    Accent & Highlights
                  </span>
                  <span className="text-[11px] font-mono-num text-[#8f96a3]">
                    {accentHsl}
                  </span>
                </div>

                {/* Hue Slider */}
                <div className="space-y-1.5">
                  <div className="flex justify-between text-xs">
                    <span className="text-[#cbd0da]">Accent Hue</span>
                    <span className="font-mono-num text-[#f5e6c4]">
                      {settings.uiAccentHue}°
                    </span>
                  </div>
                  <input
                    type="range"
                    min="0"
                    max="360"
                    step="1"
                    value={settings.uiAccentHue}
                    onChange={(e) => {
                      const val = Number(e.target.value);
                      onUpdateSettings((prev) => ({
                        ...prev,
                        uiAccentHue: val,
                        uiThemePreset: 'custom',
                      }));
                    }}
                    style={{
                      background:
                        'linear-gradient(to right, #ef4444, #f59e0b, #eab308, #22c55e, #06b6d4, #3b82f6, #a855f7, #ec4899, #ef4444)',
                    }}
                    className="w-full h-3 rounded-lg appearance-none cursor-pointer"
                  />
                </div>

                {/* Saturation Slider */}
                <div className="space-y-1.5">
                  <div className="flex justify-between text-xs">
                    <span className="text-[#cbd0da]">Accent Saturation</span>
                    <span className="font-mono-num text-[#f5e6c4]">
                      {settings.uiAccentSaturation}%
                    </span>
                  </div>
                  <input
                    type="range"
                    min="20"
                    max="100"
                    step="1"
                    value={settings.uiAccentSaturation}
                    onChange={(e) => {
                      const val = Number(e.target.value);
                      onUpdateSettings((prev) => ({
                        ...prev,
                        uiAccentSaturation: val,
                        uiThemePreset: 'custom',
                      }));
                    }}
                    className="w-full h-2 bg-[#252a36] rounded-lg appearance-none cursor-pointer"
                  />
                </div>

                {/* Lightness Slider */}
                <div className="space-y-1.5">
                  <div className="flex justify-between text-xs">
                    <span className="text-[#cbd0da]">Accent Lightness</span>
                    <span className="font-mono-num text-[#f5e6c4]">
                      {settings.uiAccentLightness}%
                    </span>
                  </div>
                  <input
                    type="range"
                    min="30"
                    max="80"
                    step="1"
                    value={settings.uiAccentLightness}
                    onChange={(e) => {
                      const val = Number(e.target.value);
                      onUpdateSettings((prev) => ({
                        ...prev,
                        uiAccentLightness: val,
                        uiThemePreset: 'custom',
                      }));
                    }}
                    className="w-full h-2 bg-[#252a36] rounded-lg appearance-none cursor-pointer"
                  />
                </div>
              </div>
            </div>
          )}

          {/* TAB 4: CONTROLS & INFO */}
          {activeTab === 'controls' && (
            <div className="space-y-4 max-w-xl mx-auto text-xs text-[#cbd0da]">
              <div className="bg-[#12141a] border border-[#262c38] rounded-md p-4 space-y-3">
                <h4 className="font-bold text-[#f5e6c4] text-sm">Keyboard Shortcuts</h4>
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-2 text-[11px]">
                  <div className="flex justify-between p-1.5 bg-[#181c25] rounded border border-[#272d3b]">
                    <span className="text-[#8f96a3]">WASD / Arrows</span>
                    <span className="font-mono text-[#f5e6c4]">Move</span>
                  </div>
                  <div className="flex justify-between p-1.5 bg-[#181c25] rounded border border-[#272d3b]">
                    <span className="text-[#8f96a3]">Space / Click</span>
                    <span className="font-mono text-[#f5e6c4]">Interact / Attack</span>
                  </div>
                  <div className="flex justify-between p-1.5 bg-[#181c25] rounded border border-[#272d3b]">
                    <span className="text-[#8f96a3]">R / X / G</span>
                    <span className="font-mono text-[#f5e6c4]">Cast / Cycle / Grimoire</span>
                  </div>
                  <div className="flex justify-between p-1.5 bg-[#181c25] rounded border border-[#272d3b]">
                    <span className="text-[#8f96a3]">C / K / J / M / V</span>
                    <span className="font-mono text-[#f5e6c4]">Panels & Map</span>
                  </div>
                  <div className="flex justify-between p-1.5 bg-[#181c25] rounded border border-[#272d3b]">
                    <span className="text-[#8f96a3]">O</span>
                    <span className="font-mono text-[#f5e6c4]">Settings</span>
                  </div>
                  <div className="flex justify-between p-1.5 bg-[#181c25] rounded border border-[#272d3b]">
                    <span className="text-[#8f96a3]">[ / ] or &lt; / &gt;</span>
                    <span className="font-mono text-[#f5e6c4]">Rotate Camera</span>
                  </div>
                  <div className="flex justify-between p-1.5 bg-[#181c25] rounded border border-[#272d3b]">
                    <span className="text-[#8f96a3]">- / + or Wheel</span>
                    <span className="font-mono text-[#f5e6c4]">Zoom Camera</span>
                  </div>
                  <div className="flex justify-between p-1.5 bg-[#181c25] rounded border border-[#272d3b]">
                    <span className="text-[#8f96a3]">Esc</span>
                    <span className="font-mono text-[#f5e6c4]">Close Menu</span>
                  </div>
                </div>
              </div>
            </div>
          )}
          {/* TAB 5: DEBUG WORKBENCH (Unlocked via code) */}
          {activeTab === 'debug' && settings.debugUnlocked && (
            <DebugTabPanel
              debug={debug}
              onLockDebug={handleLockDebug}
              onCloseModal={onClose}
            />
          )}
        </div>

        {/* Inline Debug Code Unlock Prompt */}
        {unlockPromptOpen && !settings.debugUnlocked && (
          <form
            onSubmit={handleSubmitDebugCode}
            className="px-5 py-2.5 border-t border-[#282d3b] bg-[#0f131a] flex flex-wrap items-center justify-between gap-2 shrink-0"
          >
            <div className="flex items-center gap-2 text-xs text-[#cbd0da]">
              <KeyRound className="w-4 h-4 text-[#38bdf8]" />
              <span>Enter debug access code:</span>
            </div>
            <div className="flex items-center gap-2">
              <input
                type="password"
                autoFocus
                value={codeInput}
                onChange={(e) => {
                  setCodeInput(e.target.value);
                  if (codeError) setCodeError(false);
                }}
                placeholder="Access code..."
                className={`px-2.5 py-1 rounded text-xs bg-[#181c25] border text-[#f5e6c4] outline-none w-36 font-mono ${
                  codeError ? 'border-[#ef4444]' : 'border-[#333c4f] focus:border-[#38bdf8]'
                }`}
              />
              {codeError && (
                <span className="text-[11px] text-[#f87171] font-medium">Invalid code</span>
              )}
              <button
                type="submit"
                className="px-3 py-1 rounded text-xs font-bold bg-[#38bdf8] text-[#082f49] hover:brightness-110"
              >
                Unlock
              </button>
              <button
                type="button"
                onClick={() => {
                  setUnlockPromptOpen(false);
                  setCodeInput('');
                  setCodeError(false);
                }}
                className="px-2.5 py-1 rounded text-xs text-[#8f96a3] hover:text-white bg-[#1a1f2a] border border-[#2c3342]"
              >
                Cancel
              </button>
            </div>
          </form>
        )}

        {/* Footer Actions */}
        <div className="flex flex-wrap items-center justify-between gap-2 px-5 py-3 border-t border-[#282d3b] bg-[#12141a] shrink-0">
          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={() => {
                sfx.click();
                onResetDefaults();
              }}
              className="flex items-center gap-1.5 px-3 py-1.5 rounded text-xs text-[#8f96a3] hover:text-white hover:bg-[#202532] border border-[#2b3140] transition-colors"
            >
              <RotateCcw className="w-3.5 h-3.5" />
              <span>Reset Defaults</span>
            </button>

            {!settings.debugUnlocked ? (
              <button
                type="button"
                onClick={() => {
                  sfx.click();
                  setUnlockPromptOpen((v) => !v);
                  setCodeError(false);
                }}
                className="flex items-center gap-1.5 px-3 py-1.5 rounded text-xs text-[#9aa8bd] hover:text-[#38bdf8] hover:bg-[#16202e] border border-[#2b3140] transition-colors"
              >
                <Wrench className="w-3.5 h-3.5" />
                <span>Unlock Debug Mode</span>
              </button>
            ) : (
              <button
                type="button"
                onClick={() => {
                  sfx.click();
                  setActiveTab('debug');
                }}
                className={`flex items-center gap-1.5 px-3 py-1.5 rounded text-xs border transition-colors ${
                  activeTab === 'debug'
                    ? 'bg-[#15283a] border-[#38bdf8] text-[#7dd3fc]'
                    : 'bg-[#141e2b] border-[#28435c] text-[#38bdf8] hover:brightness-110'
                }`}
              >
                <Wrench className="w-3.5 h-3.5" />
                <span>Debug Tools</span>
              </button>
            )}
          </div>

          <button
            type="button"
            onClick={() => {
              sfx.click();
              onClose();
            }}
            className="min-h-[40px] px-5 rounded text-xs font-bold bg-[#c89b3c] text-[#111317] transition-opacity hover:opacity-90 shadow-md"
          >
            Close
          </button>
        </div>
      </div>
    </div>
  );
});
