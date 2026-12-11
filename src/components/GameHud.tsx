import React from 'react';
import {
  Award,
  Backpack,
  BedDouble,
  BookOpen,
  Droplets,
  Fish,
  Flame,
  Hammer,
  Heart,
  LogOut,
  Map as MapIcon,
  Minus,
  Moon,
  Music,
  PawPrint,
  Plus,
  RefreshCw,
  RotateCcw,
  RotateCw,
  Save,
  ScrollText,
  Settings,
  Shield,
  Sparkles,
  Sun,
  Sunrise,
  Sunset,
  Sword,
  User,
  Utensils,
  Volume2,
  VolumeX,
  Wrench,
  Zap,
} from 'lucide-react';
import { BIOME_WEATHER_META, EncumbranceTier, SPELL_MAP } from '../game/data';
import { CompanionStance, PlayerState, SkillId, SpellId, TimedBuff, WeatherKind } from '../game/types';
import { TrackedSkillBar } from './TrackedSkillBar';

export type HudPanelType =
  | 'character'
  | 'pack'
  | 'skills'
  | 'spells'
  | 'quests'
  | 'companions';

export interface PlayHeaderProps {
  playerName: string;
  isDead: boolean;
  biomeLabel: string;
  gold: number;
  rep: number;
  repLabel: string;
  repColor: string;
  fame: number;
  fameLabel: string;
  fameColor: string;
  fameNextTierMin: number | null;
  fameNextTierLabel: string | null;
  fameDescription: string;
  fameScaleProgress: number;
  dayCount: number;
  dayPhase: 'Night' | 'Dawn' | 'Day' | 'Dusk';
  dayClock: string;
  weather?: WeatherKind;
  activeBuffs?: TimedBuff[];
  accentHsl: string;
  companionCount: number;
  settingsOpen: boolean;
  musicOn: boolean;
  muted: boolean;
  onOpenPanel: (panel: HudPanelType) => void;
  onOpenForge: () => void;
  onOpenMap: () => void;
  onOpenSettings: () => void;
  onSaveGame: () => void;
  onToggleMusic: () => void;
  onToggleMuted: () => void;
  onOpenExitConfirm: () => void;
  arrowCount?: number | null;
  lowDurabilityCount?: number;
  hasRepairKit?: boolean;
  onQuickRepair?: () => void;
  customWaypointSummary?: string | null;
  autoMarchActive?: boolean;
  onToggleAutoMarch?: () => void;
  onClearWaypoint?: () => void;
}

export const PlayHeader = React.memo(function PlayHeader({
  playerName,
  isDead,
  biomeLabel,
  gold,
  rep,
  repLabel,
  repColor,
  fame,
  fameLabel,
  fameColor,
  fameNextTierMin,
  fameNextTierLabel,
  fameDescription,
  fameScaleProgress,
  dayCount,
  dayPhase,
  dayClock,
  weather = 'clear',
  activeBuffs = [],
  accentHsl,
  companionCount,
  settingsOpen,
  musicOn,
  muted,
  onOpenPanel,
  onOpenForge,
  onOpenMap,
  onOpenSettings,
  onSaveGame,
  onToggleMusic,
  onToggleMuted,
  onOpenExitConfirm,
  arrowCount = null,
  lowDurabilityCount = 0,
  hasRepairKit = false,
  onQuickRepair,
  customWaypointSummary = null,
  autoMarchActive = false,
  onToggleAutoMarch,
  onClearWaypoint,
}: PlayHeaderProps) {
  const PhaseIcon =
    dayPhase === 'Dawn'
      ? Sunrise
      : dayPhase === 'Dusk'
      ? Sunset
      : dayPhase === 'Night'
      ? Moon
      : Sun;
  const phaseColor =
    dayPhase === 'Dawn'
      ? 'text-[#f6ad7b]'
      : dayPhase === 'Dusk'
      ? 'text-[#e8886f]'
      : dayPhase === 'Night'
      ? 'text-[#93c5fd]'
      : 'text-[#f5e6c4]';

  const weatherMeta = BIOME_WEATHER_META[weather] ?? BIOME_WEATHER_META.clear;

  return (
    <header className="h-12 px-3 sm:px-4 bg-[#14171d] border-b border-[#262b36] flex items-center justify-between gap-2 sm:gap-6 shrink-0">
      <div className="flex items-center gap-2 min-w-0">
        <span className="font-display text-sm sm:text-base font-bold text-[#f5e6c4] whitespace-nowrap">
          {playerName}
        </span>
        <span className="text-[11px] sm:text-xs text-[#8f96a3] font-mono-num whitespace-nowrap truncate">
          {isDead ? 'Spirit · ' : ''}
          {biomeLabel} · {gold}g
        </span>
        <span
          title={`Reputation: ${repLabel} (${rep > 0 ? `+${rep}` : rep})`}
          className="hidden sm:inline-flex items-center text-[11px] font-mono-num whitespace-nowrap shrink-0 pl-1.5 border-l border-[#2a2f3b] font-semibold"
          style={{ color: repColor }}
        >
          Rep {rep > 0 ? `+${rep}` : rep}
        </span>
        <button
          type="button"
          onClick={() => onOpenPanel('character')}
          title={`Fame: ${fameLabel} (${fame}${
            fameNextTierMin !== null
              ? ` / ${fameNextTierMin} to ${fameNextTierLabel}`
              : ' · Known Throughout All the Lands'
          }) — ${fameDescription}`}
          className="hidden sm:inline-flex flex-col justify-center gap-0.5 whitespace-nowrap shrink-0 pl-1.5 border-l border-[#2a2f3b] hover:brightness-125 transition-all text-left"
        >
          <span
            className="inline-flex items-center gap-1 text-[11px] font-mono-num font-semibold leading-none"
            style={{ color: fameColor }}
          >
            <Award className="w-3 h-3 shrink-0" />
            <span className="hidden xl:inline">{fameLabel}</span>
            <span className="xl:hidden">Fame {fame}</span>
          </span>
          <span className="h-[2px] w-full min-w-[44px] bg-[#20242e] rounded-full overflow-hidden">
            <span
              className="block h-full rounded-full transition-all duration-300"
              style={{
                width: `${Math.max(fame > 0 ? 4 : 0, Math.round(fameScaleProgress * 100))}%`,
                backgroundColor: fameColor,
              }}
            />
          </span>
        </button>
        <span
          title={`Day ${dayCount} · ${dayPhase} (${dayClock})`}
          className={`inline-flex items-center gap-1 text-[11px] sm:text-xs font-mono-num whitespace-nowrap shrink-0 pl-1.5 border-l border-[#2a2f3b] ${phaseColor}`}
        >
          <PhaseIcon className="w-3.5 h-3.5" />
          <span style={{ color: accentHsl }}>D{dayCount}</span>
          <span className="hidden sm:inline">{dayPhase}</span>
          <span className="text-[#8f96a3]">{dayClock}</span>
        </span>
        {weather !== 'clear' && (
          <span
            title={`${weatherMeta.label}: ${weatherMeta.hint}`}
            className="hidden md:inline-flex items-center text-[11px] font-medium whitespace-nowrap shrink-0 pl-1.5 border-l border-[#2a2f3b]"
            style={{ color: weatherMeta.color }}
          >
            {weatherMeta.label}
          </span>
        )}
        {activeBuffs.length > 0 && (
          <span
            title={activeBuffs
              .map((b) => `${b.label} (${Math.ceil(b.remainingSec)}s): ${b.summary}`)
              .join(' | ')}
            className="hidden xl:inline-flex items-center gap-1.5 text-[10px] font-mono-num whitespace-nowrap shrink-0 pl-1.5 border-l border-[#2a2f3b]"
          >
            {activeBuffs.slice(0, 3).map((b) => (
              <span key={b.kind} style={{ color: b.color }} className="font-semibold">
                {b.label.split(' ')[0]} {Math.ceil(b.remainingSec)}s
              </span>
            ))}
          </span>
        )}
        {arrowCount !== null && (
          <span
            title={`Equipped Bow Ammunition: ${arrowCount} Arrows remaining in pack`}
            className={`inline-flex items-center gap-1 text-[11px] font-mono-num font-semibold whitespace-nowrap shrink-0 pl-1.5 border-l border-[#2a2f3b] ${
              arrowCount <= 10 ? 'text-[#f87171]' : 'text-[#fde68a]'
            }`}
          >
            <span>➳ {arrowCount}</span>
          </span>
        )}
        {lowDurabilityCount > 0 && (
          <button
            type="button"
            onClick={() => (hasRepairKit && onQuickRepair ? onQuickRepair() : onOpenPanel('character'))}
            title={
              hasRepairKit
                ? `${lowDurabilityCount} equipped item(s) below 20% durability — Click to Quick-Repair with 1 Repair Kit`
                : `${lowDurabilityCount} equipped item(s) below 20% durability — Craft or buy a Whetstone Repair Kit`
            }
            className="inline-flex items-center gap-1 px-1.5 py-0.5 rounded bg-[#3b1818] border border-[#ef4444]/60 text-[#fca5a5] hover:bg-[#521e1e] text-[10px] font-semibold whitespace-nowrap shrink-0"
          >
            <Wrench className="w-2.5 h-2.5 shrink-0" />
            <span>{hasRepairKit ? `Repair (${lowDurabilityCount})` : `Worn (${lowDurabilityCount})`}</span>
          </button>
        )}
        {customWaypointSummary && (
          <span className="hidden md:inline-flex items-center gap-1 pl-1.5 border-l border-[#2a2f3b] text-[10px] font-mono-num whitespace-nowrap shrink-0">
            <button
              type="button"
              onClick={onToggleAutoMarch}
              title="Toggle Auto-March toward pinned Atlas waypoint [N]"
              className={`px-1.5 py-0.5 rounded border transition-colors ${
                autoMarchActive
                  ? 'bg-[#0891b2] border-[#67e8f9] text-white font-semibold'
                  : 'bg-[#13222c] border-[#22d3ee]/40 text-[#67e8f9] hover:bg-[#19303e]'
              }`}
            >
              {autoMarchActive ? `Marching: ${customWaypointSummary}` : `Pin: ${customWaypointSummary} [N]`}
            </button>
            {onClearWaypoint && (
              <button
                type="button"
                onClick={onClearWaypoint}
                title="Clear custom waypoint"
                className="text-[#8f96a3] hover:text-white px-1"
              >
                ×
              </button>
            )}
          </span>
        )}
      </div>

      <nav className="hidden lg:flex items-center gap-6 text-xs font-medium text-[#cbd0da]">
        <button
          type="button"
          onClick={() => onOpenPanel('character')}
          className="hover:text-[var(--theme-accent,#c89b3c)] transition-colors whitespace-nowrap"
        >
          Character (C)
        </button>
        <button
          type="button"
          onClick={() => onOpenPanel('skills')}
          className="hover:text-[var(--theme-accent,#c89b3c)] transition-colors whitespace-nowrap"
        >
          Skills (K)
        </button>
        <button
          type="button"
          onClick={() => onOpenPanel('spells')}
          className="hover:text-[#60a5fa] text-[#93c5fd] transition-colors whitespace-nowrap"
        >
          Grimoire (G)
        </button>
        <button
          type="button"
          onClick={onOpenForge}
          className="hover:text-[var(--theme-accent,#c89b3c)] transition-colors whitespace-nowrap"
        >
          Craft (B)
        </button>
        <button
          type="button"
          onClick={() => onOpenPanel('companions')}
          className="hover:text-[var(--theme-accent,#c89b3c)] transition-colors whitespace-nowrap flex items-center gap-1"
        >
          <span>Pets (V)</span>
          {companionCount > 0 && (
            <span className="text-[10px] font-mono-num text-[#34d399]">
              ({companionCount})
            </span>
          )}
        </button>
        <button
          type="button"
          onClick={() => onOpenPanel('quests')}
          className="hover:text-[var(--theme-accent,#c89b3c)] transition-colors whitespace-nowrap"
        >
          Quests (J)
        </button>
        <button
          type="button"
          onClick={onOpenMap}
          className="hover:text-[var(--theme-accent,#c89b3c)] transition-colors whitespace-nowrap"
        >
          Map (M)
        </button>
        <button
          type="button"
          onClick={onOpenSettings}
          className="hover:text-[var(--theme-accent,#c89b3c)] transition-colors whitespace-nowrap flex items-center gap-1.5"
          style={{ color: settingsOpen ? accentHsl : undefined }}
        >
          <Settings className="w-3.5 h-3.5" />
          <span>Settings (O)</span>
        </button>
      </nav>

      <div className="flex items-center gap-1 sm:gap-2 shrink-0">
        <button
          type="button"
          onClick={onSaveGame}
          aria-label="Save game"
          title="Save game"
          className="min-w-[44px] min-h-[44px] sm:min-w-0 sm:min-h-[34px] px-2 sm:px-3 py-1 rounded text-xs font-semibold bg-[#222630] border border-[#343a48] text-[#e7e5e0] hover:border-[var(--theme-accent,#c89b3c)] flex items-center justify-center gap-1.5 whitespace-nowrap"
        >
          <Save className="w-3.5 h-3.5" />
          <span className="hidden sm:inline">Save</span>
        </button>
        <button
          type="button"
          onClick={onOpenSettings}
          aria-label="Game Settings"
          title="Game Settings (O)"
          className={`min-w-[44px] min-h-[44px] sm:min-w-[34px] sm:min-h-[34px] p-1.5 rounded bg-[#222630] border flex items-center justify-center transition-colors ${
            settingsOpen
              ? 'border-[var(--theme-accent,#c89b3c)] text-[#f5e6c4]'
              : 'border-[#343a48] text-[#a6acb8] hover:text-white hover:border-[var(--theme-accent,#c89b3c)]'
          }`}
        >
          <Settings className="w-3.5 h-3.5" />
        </button>
        <button
          type="button"
          onClick={onToggleMusic}
          aria-label={musicOn ? 'Mute music' : 'Enable music'}
          title={musicOn ? 'Music: On' : 'Music: Off'}
          className={`min-w-[44px] min-h-[44px] sm:min-w-[34px] sm:min-h-[34px] p-1.5 rounded bg-[#222630] border flex items-center justify-center transition-colors ${
            musicOn && !muted
              ? 'border-[#c89b3c]/60 text-[#f5e6c4]'
              : 'border-[#343a48] text-[#6d7482]'
          }`}
        >
          <Music className="w-3.5 h-3.5" />
        </button>
        <button
          type="button"
          onClick={onToggleMuted}
          aria-label={muted ? 'Unmute sound' : 'Mute sound'}
          title={muted ? 'Audio: Muted' : 'Audio: On'}
          className="min-w-[44px] min-h-[44px] sm:min-w-[34px] sm:min-h-[34px] p-1.5 rounded bg-[#222630] border border-[#343a48] text-[#a6acb8] hover:text-white flex items-center justify-center"
        >
          {muted ? <VolumeX className="w-3.5 h-3.5" /> : <Volume2 className="w-3.5 h-3.5" />}
        </button>
        <button
          type="button"
          onClick={onOpenExitConfirm}
          aria-label="Exit game"
          title="Save & Exit to Title"
          className="min-w-[44px] min-h-[44px] sm:min-w-0 sm:min-h-[34px] px-2 sm:px-3 py-1 rounded text-xs font-semibold bg-[#222630] border border-[#343a48] text-[#fca5a5] hover:border-[#ef4444] flex items-center justify-center gap-1.5 whitespace-nowrap"
        >
          <LogOut className="w-3.5 h-3.5" />
          <span className="hidden sm:inline">Exit</span>
        </button>
      </div>
    </header>
  );
});

export interface MobileVitalsCardProps {
  hp: number;
  maxHp: number;
  mp: number;
  maxMp: number;
  stamina: number;
  maxStamina: number;
  hungerPct: number;
  hydrationPct: number;
  restPct: number;
  packWeight: number;
  maxCarryWeight: number;
  encumbranceTier: EncumbranceTier;
  encumbranceLabel: string;
  encumbranceColor: string;
  onOpenPack: () => void;
}

export const MobileVitalsCard = React.memo(function MobileVitalsCard({
  hp,
  maxHp,
  mp,
  maxMp,
  stamina,
  maxStamina,
  hungerPct,
  hydrationPct,
  restPct,
  packWeight,
  maxCarryWeight,
  encumbranceTier,
  encumbranceLabel,
  encumbranceColor,
  onOpenPack,
}: MobileVitalsCardProps) {
  const weightPct = Math.min(100, Math.round((packWeight / Math.max(1, maxCarryWeight)) * 100));
  return (
    <div className="lg:hidden bg-[#111317]/88 border border-[#2a2f3b] rounded px-2.5 py-1.5 space-y-1 font-mono-num text-[10px]">
      <div className="flex items-center gap-2">
        <span className="text-[#f87171] w-6">HP</span>
        <div className="flex-1 h-1.5 bg-[#1f242d] rounded overflow-hidden">
          <div
            className="h-full bg-[#dc2626]"
            style={{ width: `${Math.max(0, (hp / maxHp) * 100)}%` }}
          />
        </div>
        <span className="text-[#e7e5e0] w-11 text-right">
          {hp}/{maxHp}
        </span>
      </div>
      <div className="flex items-center gap-2">
        <span className="text-[#60a5fa] w-6">MP</span>
        <div className="flex-1 h-1.5 bg-[#1f242d] rounded overflow-hidden">
          <div
            className="h-full bg-[#2563eb]"
            style={{ width: `${Math.max(0, (mp / maxMp) * 100)}%` }}
          />
        </div>
        <span className="text-[#e7e5e0] w-11 text-right">
          {mp}/{maxMp}
        </span>
      </div>
      <div className="flex items-center gap-2">
        <span className="text-[#34d399] w-6">ST</span>
        <div className="flex-1 h-1.5 bg-[#1f242d] rounded overflow-hidden">
          <div
            className="h-full bg-[#10b981]"
            style={{ width: `${Math.max(0, (stamina / maxStamina) * 100)}%` }}
          />
        </div>
        <span className="text-[#e7e5e0] w-11 text-right">
          {stamina}/{maxStamina}
        </span>
      </div>
      <div className="grid grid-cols-3 gap-1.5 pt-1 border-t border-[#222732] text-[9px]">
        <div className="flex items-center gap-1">
          <Utensils className="w-2.5 h-2.5 text-[#fb923c] shrink-0" />
          <span className={hungerPct <= 15 ? 'text-[#f87171]' : 'text-[#cbd0da]'}>
            {hungerPct}%
          </span>
        </div>
        <div className="flex items-center gap-1">
          <Droplets className="w-2.5 h-2.5 text-[#38bdf8] shrink-0" />
          <span className={hydrationPct <= 15 ? 'text-[#f87171]' : 'text-[#cbd0da]'}>
            {hydrationPct}%
          </span>
        </div>
        <div className="flex items-center gap-1">
          <BedDouble className="w-2.5 h-2.5 text-[#a78bfa] shrink-0" />
          <span className={restPct <= 15 ? 'text-[#f87171]' : 'text-[#cbd0da]'}>
            {restPct}%
          </span>
        </div>
      </div>
      <button
        type="button"
        onClick={onOpenPack}
        className="pointer-events-auto w-full flex items-center justify-between gap-1.5 pt-1 border-t border-[#222732] text-[9px] hover:brightness-125 text-left"
      >
        <span className="flex items-center gap-1 text-[#9aa2b1]">
          <Backpack className="w-2.5 h-2.5 shrink-0" style={{ color: encumbranceColor }} />
          <span>{packWeight.toFixed(1)}/{maxCarryWeight} lb</span>
        </span>
        <span
          className="font-semibold"
          style={{ color: encumbranceTier === 'normal' ? '#8f96a3' : encumbranceColor }}
        >
          {encumbranceLabel}
        </span>
      </button>
      {encumbranceTier !== 'normal' && (
        <div className="h-1 bg-[#1f242d] rounded overflow-hidden">
          <div
            className="h-full transition-all"
            style={{ width: `${weightPct}%`, backgroundColor: encumbranceColor }}
          />
        </div>
      )}
    </div>
  );
});

export interface ActiveCompanionCardProps {
  companionId: string;
  name: string;
  level: number;
  hp: number;
  maxHp: number;
  xp: number;
  stance: CompanionStance;
  onOpenCompanions: () => void;
  onCycleStance: (companionId: string, nextStance: CompanionStance) => void;
  onPetCompanion?: (companionId: string) => void;
  minimized?: boolean;
  onToggleMinimize?: () => void;
  onClose?: () => void;
}

export const ActiveCompanionCard = React.memo(function ActiveCompanionCard({
  companionId,
  name,
  level,
  hp,
  maxHp,
  xp,
  stance,
  onOpenCompanions,
  onCycleStance,
  onPetCompanion,
  minimized = false,
  onToggleMinimize,
  onClose,
}: ActiveCompanionCardProps) {
  if (minimized) {
    return (
      <div className="pointer-events-auto bg-[#111317]/90 border border-[#10b981]/45 rounded px-2.5 py-1 flex items-center justify-between gap-2 text-[11px] shadow-md font-mono-num">
        <div className="flex items-center gap-1.5 min-w-0">
          <PawPrint className="w-3 h-3 text-[#34d399] shrink-0" />
          <span className="font-semibold text-[#d1fae5] truncate">{name}</span>
          <span className="text-[#fbbf24]">Lv.{level}</span>
          <span className="text-[#6ee7b7]">{hp}/{maxHp}</span>
        </div>
        <div className="flex items-center gap-1 shrink-0">
          {onToggleMinimize && (
            <button
              type="button"
              onClick={onToggleMinimize}
              title="Expand companion card"
              className="p-1 rounded text-[#8f96a3] hover:text-white"
            >
              <Plus className="w-3 h-3" />
            </button>
          )}
          {onClose && (
            <button
              type="button"
              onClick={onClose}
              title="Close companion card"
              className="p-1 rounded text-[#8f96a3] hover:text-red-400"
            >
              ×
            </button>
          )}
        </div>
      </div>
    );
  }

  return (
    <div className="pointer-events-auto bg-[#111317]/90 border border-[#10b981]/45 rounded px-2.5 py-1.5 flex items-center justify-between gap-2 text-[11px] shadow-md">
      <button
        type="button"
        onClick={(e) => {
          e.currentTarget.blur();
          onOpenCompanions();
        }}
        title="Companions (V)"
        className="flex-1 min-w-0 text-left hover:brightness-110"
      >
        <div className="flex items-center gap-1.5">
          <PawPrint className="w-3 h-3 text-[#34d399] shrink-0" />
          <span className="font-semibold text-[#d1fae5] truncate">{name}</span>
          <span className="text-[10px] font-mono-num text-[#fbbf24] shrink-0">
            Lv.{level}
          </span>
          <span className="text-[10px] font-mono-num text-[#6ee7b7] ml-auto shrink-0">
            {hp}/{maxHp}
          </span>
        </div>
        <div className="h-1.5 bg-[#1b2220] rounded overflow-hidden mt-1">
          <div
            className="h-full bg-[#10b981] transition-all"
            style={{
              width: `${Math.max(0, Math.min(100, (hp / Math.max(1, maxHp)) * 100))}%`,
            }}
          />
        </div>
        <div className="flex items-center justify-between text-[9px] font-mono-num text-[#9ca3af] mt-0.5">
          <span>Pet XP</span>
          <span className="text-[#fbbf24]">{xp}/100</span>
        </div>
        <div className="h-1 bg-[#1b1f29] rounded overflow-hidden mt-0.5">
          <div
            className="h-full bg-[#f59e0b] transition-all"
            style={{
              width: `${Math.max(0, Math.min(100, xp))}%`,
            }}
          />
        </div>
      </button>
      <div className="flex flex-col items-end gap-1 shrink-0">
        <div className="flex items-center gap-1">
          <button
            type="button"
            onClick={(e) => {
              e.currentTarget.blur();
              const order: CompanionStance[] = ['assist', 'guard', 'passive'];
              const next = order[(order.indexOf(stance) + 1) % order.length];
              onCycleStance(companionId, next);
            }}
            title="Cycle stance"
            className="px-1.5 py-0.5 rounded bg-[#182124] border border-[#2d3e42] hover:border-[#34d399] text-[10px] font-semibold uppercase tracking-wide text-[#6ee7b7] shrink-0"
          >
            {stance}
          </button>
          {onToggleMinimize && (
            <button
              type="button"
              onClick={onToggleMinimize}
              title="Minimize companion card"
              className="p-1 text-[#8f96a3] hover:text-white"
            >
              <Minus className="w-3 h-3" />
            </button>
          )}
          {onClose && (
            <button
              type="button"
              onClick={onClose}
              title="Close companion card"
              className="p-1 text-[#8f96a3] hover:text-red-400"
            >
              ×
            </button>
          )}
        </div>
        {onPetCompanion && (
          <button
            type="button"
            onClick={(e) => {
              e.currentTarget.blur();
              onPetCompanion(companionId);
            }}
            title="Pet or feed a treat to boost morale & heal"
            className="px-1.5 py-0.5 rounded bg-[#281622] border border-[#f472b6]/40 hover:border-[#f472b6] text-[9px] font-semibold text-[#f9a8d4] shrink-0"
          >
            ♥ Pet
          </button>
        )}
      </div>
    </div>
  );
});

export interface CameraControlsClusterProps {
  cameraZoom: number;
  cameraRot: number;
  onRotateCamera: (delta: number) => void;
  onAdjustZoom: (delta: number) => void;
  onResetCamera: () => void;
}

export const CameraControlsCluster = React.memo(function CameraControlsCluster({
  cameraZoom,
  cameraRot,
  onRotateCamera,
  onAdjustZoom,
  onResetCamera,
}: CameraControlsClusterProps) {
  return (
    <div className="absolute top-[116px] sm:top-[156px] right-2.5 sm:right-3 bg-[#111317]/90 border border-[#343a48] rounded p-1 shadow-lg flex flex-col gap-1">
      <div className="grid grid-cols-2 gap-1">
        <button
          type="button"
          onClick={() => onRotateCamera(-1)}
          aria-label="Rotate view counter-clockwise"
          title="Rotate Left ([)"
          className="min-w-[44px] min-h-[44px] sm:min-w-[32px] sm:min-h-[32px] rounded bg-[#1b1f28] border border-[#2f3543] hover:border-[#c89b3c] active:bg-[#262c39] text-[#cbd0da] hover:text-[#f5e6c4] flex items-center justify-center"
        >
          <RotateCcw className="w-4 h-4 sm:w-3.5 sm:h-3.5" />
        </button>
        <button
          type="button"
          onClick={() => onRotateCamera(1)}
          aria-label="Rotate view clockwise"
          title="Rotate Right (])"
          className="min-w-[44px] min-h-[44px] sm:min-w-[32px] sm:min-h-[32px] rounded bg-[#1b1f28] border border-[#2f3543] hover:border-[#c89b3c] active:bg-[#262c39] text-[#cbd0da] hover:text-[#f5e6c4] flex items-center justify-center"
        >
          <RotateCw className="w-4 h-4 sm:w-3.5 sm:h-3.5" />
        </button>
        <button
          type="button"
          onClick={() => onAdjustZoom(-0.2)}
          disabled={cameraZoom <= 0.56}
          aria-label="Zoom out"
          title="Zoom Out (-)"
          className="min-w-[44px] min-h-[44px] sm:min-w-[32px] sm:min-h-[32px] rounded bg-[#1b1f28] border border-[#2f3543] hover:border-[#c89b3c] active:bg-[#262c39] disabled:opacity-40 text-[#cbd0da] hover:text-[#f5e6c4] flex items-center justify-center"
        >
          <Minus className="w-4 h-4 sm:w-3.5 sm:h-3.5" />
        </button>
        <button
          type="button"
          onClick={() => onAdjustZoom(0.2)}
          disabled={cameraZoom >= 2.19}
          aria-label="Zoom in"
          title="Zoom In (+)"
          className="min-w-[44px] min-h-[44px] sm:min-w-[32px] sm:min-h-[32px] rounded bg-[#1b1f28] border border-[#2f3543] hover:border-[#c89b3c] active:bg-[#262c39] disabled:opacity-40 text-[#cbd0da] hover:text-[#f5e6c4] flex items-center justify-center"
        >
          <Plus className="w-4 h-4 sm:w-3.5 sm:h-3.5" />
        </button>
      </div>
      <button
        type="button"
        onClick={onResetCamera}
        aria-label="Reset camera zoom and angle"
        title="Reset Zoom & Facing (0)"
        className="min-h-[28px] sm:min-h-[22px] px-1 rounded bg-[#161922] hover:bg-[#1f2430] text-[10px] font-mono-num text-[#c89b3c] text-center"
      >
        {['N', 'E', 'S', 'W'][cameraRot]} · {Math.round(cameraZoom * 100)}%
      </button>
    </div>
  );
});

export interface ContextualActionButtonsProps {
  showDualNpcAndNode: boolean;
  nodePreferredByFacing: boolean;
  nodeActionVerb: string | null;
  nearbyNpcName: string | null;
  interactLabel: string | null;
  tameLabel: string | null;
  tameCanAttempt: boolean;
  fishLabel?: string | null;
  fishPhase?: 'idle' | 'waiting' | 'bite';
  onDualGather: () => void;
  onDualTalk: () => void;
  onPrimaryInteract: () => void;
  onPerformTame: () => void;
  onPerformFish?: () => void;
}

export const ContextualActionButtons = React.memo(function ContextualActionButtons({
  showDualNpcAndNode,
  nodePreferredByFacing,
  nodeActionVerb,
  nearbyNpcName,
  interactLabel,
  tameLabel,
  tameCanAttempt,
  fishLabel,
  fishPhase = 'idle',
  onDualGather,
  onDualTalk,
  onPrimaryInteract,
  onPerformTame,
  onPerformFish,
}: ContextualActionButtonsProps) {
  if (!showDualNpcAndNode && !interactLabel && !tameLabel && !fishLabel) return null;

  return (
    <div className="pointer-events-none absolute bottom-36 lg:bottom-4 left-1/2 -translate-x-1/2 z-20 flex flex-wrap items-center justify-center gap-2 max-w-[calc(100vw-8.5rem)] lg:max-w-[92vw]">
      {showDualNpcAndNode && nodeActionVerb && nearbyNpcName ? (
        <>
          <button
            type="button"
            onPointerDown={(e) => {
              e.preventDefault();
              e.stopPropagation();
              onDualGather();
            }}
            onKeyDown={(e) => {
              if (e.key === 'Enter' || e.key === ' ') {
                e.preventDefault();
                onDualGather();
              }
            }}
            className={`pointer-events-auto touch-none min-h-[48px] px-4 sm:px-5 py-2.5 rounded-md text-xs sm:text-sm font-bold shadow-lg active:scale-95 whitespace-nowrap cursor-pointer select-none ${
              nodePreferredByFacing
                ? 'bg-[#c89b3c] text-[#111317] hover:bg-[#d9ac4b]'
                : 'bg-[#1c222d]/95 border border-[#c89b3c] text-[#f5e6c4] hover:bg-[#252d3b]'
            }`}
          >
            {nodeActionVerb}
            {nodePreferredByFacing ? ' (F)' : ''}
          </button>
          <button
            type="button"
            onPointerDown={(e) => {
              e.preventDefault();
              e.stopPropagation();
              onDualTalk();
            }}
            onKeyDown={(e) => {
              if (e.key === 'Enter' || e.key === ' ') {
                e.preventDefault();
                onDualTalk();
              }
            }}
            className={`pointer-events-auto touch-none min-h-[48px] px-4 sm:px-5 py-2.5 rounded-md text-xs sm:text-sm font-bold shadow-lg active:scale-95 whitespace-nowrap cursor-pointer select-none ${
              !nodePreferredByFacing
                ? 'bg-[#c89b3c] text-[#111317] hover:bg-[#d9ac4b]'
                : 'bg-[#1c222d]/95 border border-[#c89b3c] text-[#f5e6c4] hover:bg-[#252d3b]'
            }`}
          >
            Talk: {nearbyNpcName}
            {!nodePreferredByFacing ? ' (F)' : ''}
          </button>
        </>
      ) : (
        interactLabel && (
          <button
            type="button"
            onPointerDown={(e) => {
              e.preventDefault();
              e.stopPropagation();
              onPrimaryInteract();
            }}
            onKeyDown={(e) => {
              if (e.key === 'Enter' || e.key === ' ') {
                e.preventDefault();
                onPrimaryInteract();
              }
            }}
            className="pointer-events-auto touch-none min-h-[48px] px-4 sm:px-5 py-2.5 rounded-md bg-[#c89b3c] text-[#111317] text-xs sm:text-sm font-bold shadow-lg hover:bg-[#d9ac4b] active:scale-95 whitespace-nowrap cursor-pointer select-none"
          >
            {interactLabel}
          </button>
        )
      )}
      {tameLabel && (
        <button
          type="button"
          onPointerDown={(e) => {
            e.preventDefault();
            e.stopPropagation();
            onPerformTame();
          }}
          onKeyDown={(e) => {
            if (e.key === 'Enter' || e.key === ' ') {
              e.preventDefault();
              onPerformTame();
            }
          }}
          className={`pointer-events-auto touch-none min-h-[48px] px-3.5 sm:px-4 py-2.5 rounded-md text-xs sm:text-sm font-semibold shadow-lg active:scale-95 whitespace-nowrap flex items-center gap-1.5 border cursor-pointer select-none ${
            tameCanAttempt
              ? 'bg-[#0f2922]/95 border-[#10b981] text-[#6ee7b7] hover:bg-[#14352c]'
              : 'bg-[#161a22]/95 border-[#3f4656] text-[#cbd0da] hover:border-[#fbbf24]'
          }`}
        >
          <PawPrint className="w-3.5 h-3.5 shrink-0" />
          <span>{tameLabel}</span>
        </button>
      )}
      {fishLabel && onPerformFish && (
        <button
          type="button"
          onPointerDown={(e) => {
            e.preventDefault();
            e.stopPropagation();
            onPerformFish();
          }}
          onKeyDown={(e) => {
            if (e.key === 'Enter' || e.key === ' ') {
              e.preventDefault();
              onPerformFish();
            }
          }}
          className={`pointer-events-auto touch-none min-h-[48px] px-3.5 sm:px-4 py-2.5 rounded-md text-xs sm:text-sm font-semibold shadow-lg active:scale-95 whitespace-nowrap flex items-center gap-1.5 border cursor-pointer select-none ${
            fishPhase === 'bite'
              ? 'bg-[#0ea5e9] border-[#bae6fd] text-[#082f49] font-bold animate-pulse'
              : fishPhase === 'waiting'
              ? 'bg-[#0f2438]/95 border-[#38bdf8] text-[#bae6fd] hover:bg-[#15314b]'
              : 'bg-[#12202c]/95 border-[#0284c7] text-[#7dd3fc] hover:bg-[#182b3b]'
          }`}
        >
          <Fish className="w-3.5 h-3.5 shrink-0" />
          <span>{fishLabel}</span>
        </button>
      )}
    </div>
  );
});

export interface MobileControlPadsProps {
  isDead: boolean;
  drinkCount: number;
  foodCount: number;
  potionCount: number;
  bandageCount: number;
  touchBlockingUI: boolean;
  activeSpellName: string;
  activeSpellManaCost: number;
  activeSpellColor: string;
  joystickBaseRef: React.RefObject<HTMLDivElement | null>;
  joystickKnobRef: React.RefObject<HTMLDivElement | null>;
  onJoystickPointerDown: (e: React.PointerEvent<HTMLDivElement>) => void;
  onJoystickPointerMove: (e: React.PointerEvent<HTMLDivElement>) => void;
  onJoystickPointerUp: (e: React.PointerEvent<HTMLDivElement>) => void;
  onJoystickReset: () => void;
  onPerformRest: () => void;
  onUseBestDrink: () => void;
  onUseBestFood: () => void;
  onPerformTame: () => void;
  onPerformDodge: () => void;
  onUseQuickConsumable: (kind: 'bandage' | 'healing_potion') => void;
  onBlockStart: () => void;
  onBlockEnd: () => void;
  onCycleActiveSpell: () => void;
  onCastSpell: () => void;
  onMeleeHoldStart: (power: boolean) => void;
  onSwapLoadout?: () => void;
  restCooldownSec?: number;
  restCanAfford?: boolean;
  restCostLabel?: string;
}

export const MobileControlPads = React.memo(function MobileControlPads({
  isDead,
  drinkCount,
  foodCount,
  potionCount,
  bandageCount,
  touchBlockingUI,
  activeSpellName,
  activeSpellManaCost,
  activeSpellColor,
  joystickBaseRef,
  joystickKnobRef,
  onJoystickPointerDown,
  onJoystickPointerMove,
  onJoystickPointerUp,
  onJoystickReset,
  onPerformRest,
  onUseBestDrink,
  onUseBestFood,
  onPerformTame,
  onPerformDodge,
  onUseQuickConsumable,
  onBlockStart,
  onBlockEnd,
  onCycleActiveSpell,
  onCastSpell,
  onMeleeHoldStart,
  onSwapLoadout,
  restCooldownSec = 0,
  restCanAfford = true,
  restCostLabel = '1 Food',
}: MobileControlPadsProps) {
  return (
    <>
      {/* Mobile Left-Edge Survival Column (Above Thumbstick) */}
      {!isDead && (
        <div className="pointer-events-none lg:hidden absolute bottom-36 left-3 z-10 flex flex-col items-start gap-1.5">
          <button
            type="button"
            onPointerDown={(e) => {
              e.preventDefault();
              e.stopPropagation();
              onPerformRest();
            }}
            aria-label="Rest / Camp"
            title={
              restCooldownSec > 0
                ? `Rest ready in ${restCooldownSec}s`
                : `Rest / Camp (${restCostLabel})`
            }
            className={`pointer-events-auto touch-none min-w-[44px] min-h-[44px] px-1.5 rounded-md bg-[#161a22]/90 border flex flex-col items-center justify-center select-none ${
              restCooldownSec > 0
                ? 'border-[#2b303d] text-[#7c8391] opacity-75'
                : restCanAfford
                ? 'border-[#343a48] active:border-[#a78bfa] text-[#a78bfa]'
                : 'border-[#5c362c] text-[#fb923c]/85'
            }`}
          >
            <BedDouble className="w-3.5 h-3.5" />
            <span className="text-[9px] font-mono-num leading-tight mt-0.5">
              {restCooldownSec > 0 ? `${restCooldownSec}s` : 'Rest'}
            </span>
          </button>
          <button
            type="button"
            onPointerDown={(e) => {
              e.preventDefault();
              e.stopPropagation();
              onUseBestDrink();
            }}
            aria-label="Drink Water"
            className="pointer-events-auto touch-none min-w-[44px] min-h-[44px] px-1.5 rounded-md bg-[#161a22]/90 border border-[#343a48] active:border-[#38bdf8] flex flex-col items-center justify-center text-[#38bdf8] select-none"
          >
            <Droplets className="w-3.5 h-3.5" />
            <span className="text-[9px] font-mono-num leading-tight mt-0.5">{drinkCount}</span>
          </button>
          <button
            type="button"
            onPointerDown={(e) => {
              e.preventDefault();
              e.stopPropagation();
              onUseBestFood();
            }}
            aria-label="Eat Food"
            className="pointer-events-auto touch-none min-w-[44px] min-h-[44px] px-1.5 rounded-md bg-[#161a22]/90 border border-[#343a48] active:border-[#fb923c] flex flex-col items-center justify-center text-[#fb923c] select-none"
          >
            <Utensils className="w-3.5 h-3.5" />
            <span className="text-[9px] font-mono-num leading-tight mt-0.5">{foodCount}</span>
          </button>
        </div>
      )}

      {/* Mobile Virtual Analog Thumbstick (Bottom-Left) */}
      <div
        ref={joystickBaseRef}
        onPointerDown={onJoystickPointerDown}
        onPointerMove={onJoystickPointerMove}
        onPointerUp={onJoystickPointerUp}
        onPointerCancel={onJoystickReset}
        className="lg:hidden touch-none absolute bottom-3 left-3 w-28 h-28 rounded-full bg-[#111317]/55 border border-[#3a4152]/80 flex items-center justify-center shadow-lg"
        aria-label="Movement thumbstick"
      >
        <div className="w-16 h-16 rounded-full border border-[#2a2f3b]/70 pointer-events-none" />
        <div
          ref={joystickKnobRef}
          className="absolute w-11 h-11 rounded-full bg-[#242a36]/95 border-2 border-[#c89b3c] shadow-md pointer-events-none"
        />
      </div>

      {/* Mobile Right-Thumb Combat Pad & Quick Utility Column (Bottom-Right) */}
      <div className="pointer-events-none lg:hidden absolute bottom-3 right-3 z-10 flex flex-col items-end gap-2">
        <div className="pointer-events-none flex flex-col items-end gap-1.5">
          {!isDead && onSwapLoadout && (
            <button
              type="button"
              onPointerDown={(e) => {
                e.preventDefault();
                e.stopPropagation();
                onSwapLoadout();
              }}
              aria-label="Swap Loadout"
              className="pointer-events-auto touch-none min-w-[44px] min-h-[44px] px-1.5 rounded-md bg-[#161a22]/90 border border-[#343a48] active:border-[#c89b3c] flex flex-col items-center justify-center text-[#f5e6c4] select-none"
            >
              <RefreshCw className="w-3.5 h-3.5" />
              <span className="text-[9px] leading-tight mt-0.5">Swap</span>
            </button>
          )}
          {!isDead && (
            <button
              type="button"
              onPointerDown={(e) => {
                e.preventDefault();
                e.stopPropagation();
                onPerformTame();
              }}
              aria-label="Tame Creature"
              className="pointer-events-auto touch-none min-w-[44px] min-h-[44px] px-1.5 rounded-md bg-[#161a22]/90 border border-[#343a48] active:border-[#10b981] flex flex-col items-center justify-center text-[#6ee7b7] select-none"
            >
              <PawPrint className="w-3.5 h-3.5" />
              <span className="text-[9px] leading-tight mt-0.5">Tame</span>
            </button>
          )}
          <button
            type="button"
            onPointerDown={(e) => {
              e.preventDefault();
              e.stopPropagation();
              onPerformDodge();
            }}
            aria-label="Dodge dash"
            className="pointer-events-auto touch-none min-w-[44px] min-h-[44px] px-1.5 rounded-md bg-[#161a22]/90 border border-[#343a48] active:border-[#c89b3c] flex flex-col items-center justify-center text-[#e7e5e0] select-none"
          >
            <Zap className="w-3.5 h-3.5" />
            <span className="text-[9px] leading-tight mt-0.5">Dash</span>
          </button>
          {!isDead && (
            <>
              <button
                type="button"
                onPointerDown={(e) => {
                  e.preventDefault();
                  e.stopPropagation();
                  onUseQuickConsumable('healing_potion');
                }}
                aria-label="Drink Healing Potion"
                className="pointer-events-auto touch-none min-w-[44px] min-h-[44px] px-1.5 rounded-md bg-[#161a22]/90 border border-[#343a48] active:border-[#ef4444] flex flex-col items-center justify-center text-[#fca5a5] select-none"
              >
                <Sparkles className="w-3.5 h-3.5" />
                <span className="text-[9px] font-mono-num leading-tight mt-0.5">{potionCount}</span>
              </button>
              <button
                type="button"
                onPointerDown={(e) => {
                  e.preventDefault();
                  e.stopPropagation();
                  onUseQuickConsumable('bandage');
                }}
                aria-label="Use Bandage"
                className="pointer-events-auto touch-none min-w-[44px] min-h-[44px] px-1.5 rounded-md bg-[#161a22]/90 border border-[#343a48] active:border-[#10b981] flex flex-col items-center justify-center text-[#34d399] select-none"
              >
                <Heart className="w-3.5 h-3.5" />
                <span className="text-[9px] font-mono-num leading-tight mt-0.5">{bandageCount}</span>
              </button>
            </>
          )}
        </div>

        {/* Primary Combat Row */}
        {!isDead && (
          <div className="pointer-events-none flex items-end gap-2">
            <button
              type="button"
              onPointerDown={(e) => {
                e.preventDefault();
                onBlockStart();
              }}
              onPointerUp={onBlockEnd}
              onPointerCancel={onBlockEnd}
              onPointerLeave={onBlockEnd}
              aria-label="Hold to Block"
              className={`pointer-events-auto touch-none min-w-[48px] min-h-[48px] rounded-md border flex flex-col items-center justify-center transition-colors select-none ${
                touchBlockingUI
                  ? 'bg-[#2563eb]/40 border-[#60a5fa] text-white'
                  : 'bg-[#161a22]/90 border-[#343a48] text-[#cbd0da]'
              }`}
            >
              <Shield className="w-4 h-4" />
              <span className="text-[9px] leading-tight mt-0.5">Block</span>
            </button>

            <button
              type="button"
              onPointerDown={(e) => {
                e.preventDefault();
                e.stopPropagation();
                onCycleActiveSpell();
              }}
              aria-label="Cycle Equipped Spell"
              title={`Cycle Spell (${activeSpellName})`}
              className="pointer-events-auto touch-none min-w-[44px] min-h-[48px] px-1.5 rounded-md bg-[#161a22]/90 border border-[#343a48] active:border-[#60a5fa] flex flex-col items-center justify-center text-[#93c5fd] select-none"
            >
              <BookOpen className="w-3.5 h-3.5" />
              <span className="text-[9px] leading-tight mt-0.5">Spell</span>
            </button>

            <button
              type="button"
              onPointerDown={(e) => {
                e.preventDefault();
                e.stopPropagation();
                onCastSpell();
              }}
              aria-label={`Cast ${activeSpellName}`}
              title={`Cast ${activeSpellName} (${activeSpellManaCost} MP)`}
              className="pointer-events-auto touch-none min-w-[52px] min-h-[48px] px-1.5 rounded-md bg-[#161a22]/90 border border-[#3b5478] active:bg-[#1e2d44] flex flex-col items-center justify-center text-[#93c5fd] select-none"
            >
              <Flame className="w-4 h-4" style={{ color: activeSpellColor }} />
              <span className="text-[9px] leading-tight mt-0.5 max-w-[48px] truncate">
                {activeSpellName.split(' ')[0]}
              </span>
            </button>

            <button
              type="button"
              onPointerDown={(e) => {
                e.preventDefault();
                e.stopPropagation();
                onMeleeHoldStart(true);
              }}
              aria-label="Power Strike"
              className="pointer-events-auto touch-none min-w-[48px] min-h-[48px] rounded-md bg-[#1f1c18]/95 border border-[#7c5c28] active:bg-[#32291c] flex flex-col items-center justify-center text-[#f5e6c4] select-none"
            >
              <Sword className="w-4 h-4" />
              <span className="text-[9px] leading-tight mt-0.5">Cleave</span>
            </button>

            <button
              type="button"
              onPointerDown={(e) => {
                e.preventDefault();
                e.stopPropagation();
                onMeleeHoldStart(false);
              }}
              aria-label="Strike"
              className="pointer-events-auto touch-none w-14 h-14 rounded-full bg-[#c89b3c] border-2 border-[#f5e6c4] active:scale-95 shadow-lg flex flex-col items-center justify-center text-[#111317] select-none"
            >
              <Sword className="w-5 h-5" />
              <span className="text-[10px] font-bold leading-tight">Hit</span>
            </button>
          </div>
        )}
      </div>
    </>
  );
});

export interface MobileNavDockProps {
  onOpenPanel: (panel: HudPanelType) => void;
  onOpenForge: () => void;
  onOpenMap: () => void;
}

export const MobileNavDock = React.memo(function MobileNavDock({
  onOpenPanel,
  onOpenForge,
  onOpenMap,
}: MobileNavDockProps) {
  return (
    <footer className="lg:hidden bg-[#14171d] border-t border-[#262b36] grid grid-cols-7 shrink-0 pb-[env(safe-area-inset-bottom)]">
      <button
        type="button"
        onClick={() => onOpenPanel('character')}
        className="min-h-[48px] flex flex-col items-center justify-center gap-0.5 text-[#cbd0da] active:text-[#c89b3c]"
      >
        <User className="w-4 h-4" />
        <span className="text-[10px] font-medium">Gear</span>
      </button>
      <button
        type="button"
        onClick={() => onOpenPanel('pack')}
        className="min-h-[48px] flex flex-col items-center justify-center gap-0.5 text-[#cbd0da] active:text-[#c89b3c]"
      >
        <Backpack className="w-4 h-4" />
        <span className="text-[10px] font-medium">Pack</span>
      </button>
      <button
        type="button"
        onClick={onOpenForge}
        className="min-h-[48px] flex flex-col items-center justify-center gap-0.5 text-[#cbd0da] active:text-[#c89b3c]"
      >
        <Hammer className="w-4 h-4" />
        <span className="text-[10px] font-medium">Craft</span>
      </button>
      <button
        type="button"
        onClick={() => onOpenPanel('skills')}
        className="min-h-[48px] flex flex-col items-center justify-center gap-0.5 text-[#cbd0da] active:text-[#c89b3c]"
      >
        <BookOpen className="w-4 h-4" />
        <span className="text-[10px] font-medium">Skills</span>
      </button>
      <button
        type="button"
        onClick={() => onOpenPanel('companions')}
        className="min-h-[48px] flex flex-col items-center justify-center gap-0.5 text-[#cbd0da] active:text-[#34d399]"
      >
        <PawPrint className="w-4 h-4" />
        <span className="text-[10px] font-medium">Pets</span>
      </button>
      <button
        type="button"
        onClick={() => onOpenPanel('quests')}
        className="min-h-[48px] flex flex-col items-center justify-center gap-0.5 text-[#cbd0da] active:text-[#c89b3c]"
      >
        <ScrollText className="w-4 h-4" />
        <span className="text-[10px] font-medium">Quests</span>
      </button>
      <button
        type="button"
        onClick={onOpenMap}
        className="min-h-[48px] flex flex-col items-center justify-center gap-0.5 text-[#cbd0da] active:text-[#c89b3c]"
      >
        <MapIcon className="w-4 h-4" />
        <span className="text-[10px] font-medium">Map</span>
      </button>
    </footer>
  );
});

export interface DesktopFooterProps {
  hp: number;
  maxHp: number;
  mp: number;
  maxMp: number;
  stamina: number;
  maxStamina: number;
  hungerPct: number;
  hydrationPct: number;
  restPct: number;
  wellKept: boolean;
  foodCount: number;
  drinkCount: number;
  activeSpellName: string;
  activeSpellManaCost: number;
  player: PlayerState;
  trackedSkill: SkillId;
  trackedSkillVal: number;
  trackedSkillXp: number;
  packWeight: number;
  maxCarryWeight: number;
  encumbranceTier: EncumbranceTier;
  encumbranceLabel: string;
  encumbranceColor: string;
  encumbranceSummary: string;
  onOpenPack: () => void;
  onSelectTrackedSkill: (skillId: SkillId) => void;
  onOpenSkillsPanel: () => void;
  onOpenSpellsPanel: () => void;
  onMeleeHoldStart: (power: boolean) => void;
  onCastSpell: () => void;
  onCycleActiveSpell: () => void;
  onInteractNearest: () => void;
  onPerformTame: () => void;
  onPerformDodge: () => void;
  onUseQuickConsumable: (kind: 'bandage' | 'healing_potion') => void;
  onUseBestFood: () => void;
  onUseBestDrink: () => void;
  onPerformRest: (mode?: 'quick' | 'dawn' | 'dusk' | 'night') => void;
  onCastSpecificSpell?: (spellId: SpellId) => void;
  onSwapLoadout?: () => void;
  altWeaponName?: string | null;
  restCooldownSec?: number;
  restCanAfford?: boolean;
  restCostLabel?: string;
}

export const DesktopFooter = React.memo(function DesktopFooter({
  hp,
  maxHp,
  mp,
  maxMp,
  stamina,
  maxStamina,
  hungerPct,
  hydrationPct,
  restPct,
  wellKept,
  foodCount,
  drinkCount,
  activeSpellName,
  activeSpellManaCost,
  player,
  trackedSkill,
  trackedSkillVal,
  trackedSkillXp,
  packWeight,
  maxCarryWeight,
  encumbranceTier,
  encumbranceLabel,
  encumbranceColor,
  encumbranceSummary,
  onOpenPack,
  onSelectTrackedSkill,
  onOpenSkillsPanel,
  onOpenSpellsPanel,
  onMeleeHoldStart,
  onCastSpell,
  onCycleActiveSpell,
  onInteractNearest,
  onPerformTame,
  onPerformDodge,
  onUseQuickConsumable,
  onUseBestFood,
  onUseBestDrink,
  onPerformRest,
  onCastSpecificSpell,
  onSwapLoadout,
  altWeaponName,
  restCooldownSec = 0,
  restCanAfford = true,
  restCostLabel = '1 Food',
}: DesktopFooterProps) {
  const [showRestMenu, setShowRestMenu] = React.useState(false);
  const pinnedSpells = React.useMemo<SpellId[]>(() => {
    const raw: SpellId[] =
      player.pinnedSpells && player.pinnedSpells.length > 0
        ? player.pinnedSpells
        : (player.knownSpells ?? (['spark_dart', 'minor_heal'] as SpellId[])).slice(0, 4);
    return raw.slice(0, 4);
  }, [player.pinnedSpells, player.knownSpells]);
  return (
    <footer className="hidden lg:flex bg-[#14171d] border-t border-[#262b36] px-4 py-2.5 items-center justify-between gap-4 shrink-0">
      {/* Vitals (Numeric + Progress Bars) */}
      <div className="flex items-center gap-4 text-xs font-mono-num">
        <div className="w-32">
          <div className="flex justify-between text-[#f87171] mb-1">
            <span>HP</span>
            <span>
              {hp}/{maxHp}
            </span>
          </div>
          <div className="h-2 bg-[#1f242d] rounded overflow-hidden">
            <div
              className="h-full bg-[#dc2626]"
              style={{ width: `${Math.max(0, (hp / maxHp) * 100)}%` }}
            />
          </div>
        </div>

        <div className="w-28">
          <div className="flex justify-between text-[#60a5fa] mb-1">
            <span>MP</span>
            <span>
              {mp}/{maxMp}
            </span>
          </div>
          <div className="h-2 bg-[#1f242d] rounded overflow-hidden">
            <div
              className="h-full bg-[#2563eb]"
              style={{ width: `${Math.max(0, (mp / maxMp) * 100)}%` }}
            />
          </div>
        </div>

        <div className="w-24">
          <div className="flex justify-between text-[#34d399] mb-1">
            <span>STAM</span>
            <span>
              {stamina}/{maxStamina}
            </span>
          </div>
          <div className="h-2 bg-[#1f242d] rounded overflow-hidden">
            <div
              className="h-full bg-[#10b981]"
              style={{ width: `${Math.max(0, (stamina / maxStamina) * 100)}%` }}
            />
          </div>
        </div>

        {/* Survival Needs Bars */}
        <div
          title={
            wellKept
              ? 'Well-Kept: +8% Move Speed & +20% Stamina/Mana Regen'
              : 'Keep Food, Water, and Rest above 60% for regen & speed bonuses'
          }
          className="flex items-center gap-2.5 pl-3 border-l border-[#262b36]"
        >
          <div className="w-16">
            <div className="flex justify-between text-[#fb923c] mb-1 text-[10px]">
              <span>FOOD</span>
              <span>{hungerPct}%</span>
            </div>
            <div className="h-1.5 bg-[#1f242d] rounded overflow-hidden">
              <div
                className={`h-full ${hungerPct <= 15 ? 'bg-[#ef4444]' : 'bg-[#fb923c]'}`}
                style={{ width: `${Math.max(0, Math.min(100, hungerPct))}%` }}
              />
            </div>
          </div>
          <div className="w-16">
            <div className="flex justify-between text-[#38bdf8] mb-1 text-[10px]">
              <span>WATER</span>
              <span>{hydrationPct}%</span>
            </div>
            <div className="h-1.5 bg-[#1f242d] rounded overflow-hidden">
              <div
                className={`h-full ${hydrationPct <= 15 ? 'bg-[#ef4444]' : 'bg-[#38bdf8]'}`}
                style={{ width: `${Math.max(0, Math.min(100, hydrationPct))}%` }}
              />
            </div>
          </div>
          <div className="w-16">
            <div className="flex justify-between text-[#a78bfa] mb-1 text-[10px]">
              <span>REST</span>
              <span>{restPct}%</span>
            </div>
            <div className="h-1.5 bg-[#1f242d] rounded overflow-hidden">
              <div
                className={`h-full ${restPct <= 15 ? 'bg-[#ef4444]' : 'bg-[#a78bfa]'}`}
                style={{ width: `${Math.max(0, Math.min(100, restPct))}%` }}
              />
            </div>
          </div>
          <button
            type="button"
            onClick={onOpenPack}
            title={`Carry Weight: ${packWeight.toFixed(1)} / ${maxCarryWeight} lb (${encumbranceLabel}) — ${encumbranceSummary} (Click to manage pack)`}
            className="w-24 text-left pl-2.5 border-l border-[#262b36] hover:brightness-125 transition-all"
          >
            <div className="flex justify-between mb-1 text-[10px]" style={{ color: encumbranceColor }}>
              <span>{encumbranceTier === 'normal' ? 'PACK' : encumbranceLabel.toUpperCase()}</span>
              <span>
                {Math.round(packWeight)}/{maxCarryWeight}
              </span>
            </div>
            <div className="h-1.5 bg-[#1f242d] rounded overflow-hidden">
              <div
                className="h-full transition-all"
                style={{
                  width: `${Math.max(0, Math.min(100, (packWeight / Math.max(1, maxCarryWeight)) * 100))}%`,
                  backgroundColor: encumbranceColor,
                }}
              />
            </div>
          </button>
        </div>

        {/* Desktop Footer Tracked Skill Bar */}
        <TrackedSkillBar
          player={player}
          trackedSkill={trackedSkill}
          skillVal={trackedSkillVal}
          skillXp={trackedSkillXp}
          onSelectTrackedSkill={onSelectTrackedSkill}
          onOpenSkillsPanel={onOpenSkillsPanel}
          variant="footer"
        />
      </div>

      {/* Clickable Action Hotbar */}
      <div className="flex items-center gap-1.5 text-xs overflow-x-auto">
        <button
          type="button"
          onPointerDown={(e) => {
            e.preventDefault();
            onMeleeHoldStart(false);
          }}
          className="px-2 py-1.5 rounded bg-[#1d212b] border border-[#303746] hover:border-[#c89b3c] text-[#e7e5e0] whitespace-nowrap select-none"
        >
          [Space] Strike
        </button>
        <button
          type="button"
          onPointerDown={(e) => {
            e.preventDefault();
            onMeleeHoldStart(true);
          }}
          className="px-2 py-1.5 rounded bg-[#1d212b] border border-[#303746] hover:border-[#c89b3c] text-[#e7e5e0] whitespace-nowrap select-none"
        >
          [Q] Power
        </button>
        {onSwapLoadout && (
          <button
            type="button"
            onPointerDown={(e) => {
              e.preventDefault();
              onSwapLoadout();
            }}
            title={`Swap Loadout [Z] · Secondary: ${altWeaponName || 'Unarmed / Empty'}`}
            className="px-2 py-1.5 rounded bg-[#1d212b] border border-[#303746] hover:border-[#c89b3c] text-[#f5e6c4] whitespace-nowrap select-none"
          >
            [Z] Swap
          </button>
        )}
        <button
          type="button"
          onPointerDown={(e) => {
            e.preventDefault();
            onCastSpell();
          }}
          title={`Cast ${activeSpellName} (${activeSpellManaCost} MP)`}
          className="px-2 py-1.5 rounded bg-[#1d212b] border border-[#303746] hover:border-[#60a5fa] text-[#93c5fd] whitespace-nowrap select-none"
        >
          [R] {activeSpellName} ({activeSpellManaCost}MP)
        </button>
        {onCastSpecificSpell && pinnedSpells.length > 0 && (
          <div className="flex items-center gap-1 px-1 py-0.5 rounded bg-[#11141c] border border-[#262d3d]">
            {pinnedSpells.map((sid) => {
              const sp = SPELL_MAP[sid];
              if (!sp) return null;
              const isAct = player.activeSpellId === sid;
              return (
                <button
                  key={sid}
                  type="button"
                  onPointerDown={(e) => {
                    e.preventDefault();
                    onCastSpecificSpell(sid);
                  }}
                  title={`Quick-Cast ${sp.name} (${sp.manaCost} MP) — Pin/unpin spells in Grimoire [G]`}
                  className={`px-1.5 py-1 rounded text-[11px] font-medium whitespace-nowrap select-none border transition-colors ${
                    isAct
                      ? 'bg-[#1e3a5f] border-[#60a5fa] text-white'
                      : 'bg-[#171b24] border-[#283040] text-[#93c5fd] hover:border-[#60a5fa]'
                  }`}
                >
                  {sp.name.split(' ')[0]}
                </button>
              );
            })}
          </div>
        )}
        <button
          type="button"
          onPointerDown={(e) => {
            e.preventDefault();
            onCycleActiveSpell();
          }}
          title="Cycle Known Spells (X)"
          className="px-2 py-1.5 rounded bg-[#1d212b] border border-[#303746] hover:border-[#60a5fa] text-[#cbd0da] whitespace-nowrap select-none"
        >
          [X]
        </button>
        <button
          type="button"
          onPointerDown={(e) => {
            e.preventDefault();
            onOpenSpellsPanel();
          }}
          title="Grimoire (G)"
          className="px-2 py-1.5 rounded bg-[#1d212b] border border-[#303746] hover:border-[#60a5fa] text-[#93c5fd] whitespace-nowrap select-none"
        >
          [G]
        </button>
        <button
          type="button"
          onPointerDown={(e) => {
            e.preventDefault();
            onInteractNearest();
          }}
          className="px-2 py-1.5 rounded bg-[#1d212b] border border-[#303746] hover:border-[#c89b3c] text-[#f5e6c4] whitespace-nowrap select-none"
        >
          [F] Interact
        </button>
        <button
          type="button"
          onPointerDown={(e) => {
            e.preventDefault();
            onPerformTame();
          }}
          className="px-2 py-1.5 rounded bg-[#1d212b] border border-[#303746] hover:border-[#10b981] text-[#6ee7b7] whitespace-nowrap select-none"
        >
          [T] Tame
        </button>
        <button
          type="button"
          onPointerDown={(e) => {
            e.preventDefault();
            onPerformDodge();
          }}
          className="px-2 py-1.5 rounded bg-[#1d212b] border border-[#303746] hover:border-[#c89b3c] text-[#e7e5e0] whitespace-nowrap select-none"
        >
          [Shift] Dodge
        </button>
        <button
          type="button"
          onPointerDown={(e) => {
            e.preventDefault();
            onUseQuickConsumable('bandage');
          }}
          className="px-2 py-1.5 rounded bg-[#1d212b] border border-[#303746] hover:border-[#10b981] text-[#cbd0da] whitespace-nowrap select-none"
        >
          [1] Bandage
        </button>
        <button
          type="button"
          onPointerDown={(e) => {
            e.preventDefault();
            onUseQuickConsumable('healing_potion');
          }}
          className="px-2 py-1.5 rounded bg-[#1d212b] border border-[#303746] hover:border-[#ef4444] text-[#fca5a5] whitespace-nowrap select-none"
        >
          [2] Potion
        </button>
        <button
          type="button"
          onPointerDown={(e) => {
            e.preventDefault();
            onUseBestFood();
          }}
          className="px-2 py-1.5 rounded bg-[#1d212b] border border-[#303746] hover:border-[#fb923c] text-[#fdba74] whitespace-nowrap select-none"
        >
          [3] Eat ({foodCount})
        </button>
        <button
          type="button"
          onPointerDown={(e) => {
            e.preventDefault();
            onUseBestDrink();
          }}
          className="px-2 py-1.5 rounded bg-[#1d212b] border border-[#303746] hover:border-[#38bdf8] text-[#7dd3fc] whitespace-nowrap select-none"
        >
          [4] Drink ({drinkCount})
        </button>
        <div className="relative flex items-center">
          <button
            type="button"
            onPointerDown={(e) => {
              e.preventDefault();
              onPerformRest('quick');
            }}
            title={
              restCooldownSec > 0
                ? `Rest ready in ${restCooldownSec}s (${restCostLabel})`
                : `Rest / Make Camp — Cost: ${restCostLabel}`
            }
            className={`px-2 py-1.5 rounded-l bg-[#1d212b] border whitespace-nowrap select-none font-mono-num ${
              restCooldownSec > 0
                ? 'border-[#2a2f3b] text-[#7c8391]'
                : restCanAfford
                ? 'border-[#303746] hover:border-[#a78bfa] text-[#c4b5fd]'
                : 'border-[#5c362c] hover:border-[#fb923c] text-[#fb923c]/90'
            }`}
          >
            {restCooldownSec > 0 ? `[5] Rest (${restCooldownSec}s)` : '[5] Rest'}
          </button>
          <button
            type="button"
            onClick={() => setShowRestMenu((v) => !v)}
            title={`Choose Camp / Rest Time-of-Day Advance (${restCostLabel})`}
            className="px-1.5 py-1.5 rounded-r bg-[#171a22] border-y border-r border-[#303746] hover:border-[#a78bfa] text-[#a78bfa] text-[10px] select-none"
          >
            ▴
          </button>
          {showRestMenu && (
            <div className="absolute bottom-full right-0 mb-1.5 w-44 bg-[#14171f] border border-[#384052] rounded shadow-xl p-1 z-30 flex flex-col gap-0.5 text-[11px]">
              <div
                className={`px-2 py-1 border-b border-[#252b38] text-[10px] font-mono-num flex items-center justify-between gap-1 ${
                  restCooldownSec > 0
                    ? 'text-[#94a3b8]'
                    : restCanAfford
                    ? 'text-[#34d399]'
                    : 'text-[#fb923c]'
                }`}
              >
                <span>{restCooldownSec > 0 ? `Cooldown: ${restCooldownSec}s` : `Cost: ${restCostLabel}`}</span>
              </div>
              <button
                type="button"
                onClick={() => {
                  onPerformRest('quick');
                  setShowRestMenu(false);
                }}
                className="px-2 py-1 rounded text-left text-[#e7e5e0] hover:bg-[#232938]"
              >
                Quick Rest (+4h)
              </button>
              <button
                type="button"
                onClick={() => {
                  onPerformRest('dawn');
                  setShowRestMenu(false);
                }}
                className="px-2 py-1 rounded text-left text-[#fdba74] hover:bg-[#232938]"
              >
                Camp Until Dawn
              </button>
              <button
                type="button"
                onClick={() => {
                  onPerformRest('dusk');
                  setShowRestMenu(false);
                }}
                className="px-2 py-1 rounded text-left text-[#fca5a5] hover:bg-[#232938]"
              >
                Camp Until Dusk
              </button>
              <button
                type="button"
                onClick={() => {
                  onPerformRest('night');
                  setShowRestMenu(false);
                }}
                className="px-2 py-1 rounded text-left text-[#93c5fd] hover:bg-[#232938]"
              >
                Camp Until Night
              </button>
            </div>
          )}
        </div>
      </div>
    </footer>
  );
});
