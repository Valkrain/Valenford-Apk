import React, { useState, useRef, useEffect } from 'react';
import {
  Sword,
  Shield,
  Sparkles,
  Pickaxe,
  Hammer,
  Axe,
  Scissors,
  Coins,
  Target,
  ChevronLeft,
  ChevronRight,
  ChevronDown,
  TrendingUp,
  Check,
  BookOpen,
  PawPrint,
  Compass,
  Fish,
  Crosshair,
  FlaskConical,
  Utensils,
  Wrench,
  Gem,
  Footprints,
  Trees,
  Minus,
  Plus,
} from 'lucide-react';
import { SKILLS, getSkillRankInfo } from '../game/data';
import { PlayerState, SkillId } from '../game/types';

export const SKILL_ICONS: Record<SkillId, React.ComponentType<{ className?: string }>> = {
  swordsmanship: Sword,
  archery: Crosshair,
  tactics: Target,
  parrying: Shield,
  magery: Sparkles,
  mining: Pickaxe,
  lumberjacking: Axe,
  blacksmithing: Hammer,
  tailoring: Scissors,
  alchemy: FlaskConical,
  cooking: Utensils,
  tinkering: Wrench,
  runecraft: Gem,
  mercantile: Coins,
  taming: PawPrint,
  cartography: Compass,
  fishing: Fish,
  athletics: Footprints,
  survival: Trees,
};

export function getSkillRankTitle(val: number): string {
  return getSkillRankInfo(val).current.title;
}

interface TrackedSkillBarProps {
  player: PlayerState;
  trackedSkill: SkillId;
  skillVal?: number;
  skillXp?: number;
  onSelectTrackedSkill: (skillId: SkillId) => void;
  onOpenSkillsPanel: () => void;
  className?: string;
  variant?: 'hud' | 'footer';
  minimized?: boolean;
  onToggleMinimize?: () => void;
  onClose?: () => void;
}

export const TrackedSkillBar = React.memo(function TrackedSkillBar({
  player,
  trackedSkill,
  skillVal,
  skillXp,
  onSelectTrackedSkill,
  onOpenSkillsPanel,
  className = '',
  variant = 'hud',
  minimized = false,
  onToggleMinimize,
  onClose,
}: TrackedSkillBarProps) {
  const [dropdownOpen, setDropdownOpen] = useState(false);
  const containerRef = useRef<HTMLDivElement | null>(null);

  const sk = SKILLS.find((s) => s.id === trackedSkill) ?? SKILLS[0];
  const Icon = SKILL_ICONS[sk.id] ?? Sword;
  const val = skillVal ?? player.skills[sk.id] ?? 0;
  const isMaxed = val >= 100;
  const xpPct = isMaxed
    ? 100
    : Math.max(0, Math.min(100, Math.round((skillXp ?? player.skillXp[sk.id] ?? 0) * 100)));
  const nextTarget = isMaxed ? 100 : Number((val + 0.5).toFixed(1));
  const rank = getSkillRankTitle(val);

  // Close dropdown when clicking outside
  useEffect(() => {
    if (!dropdownOpen) return;
    const handleOutsideClick = (e: MouseEvent) => {
      if (containerRef.current && !containerRef.current.contains(e.target as Node)) {
        setDropdownOpen(false);
      }
    };
    window.addEventListener('mousedown', handleOutsideClick);
    return () => window.removeEventListener('mousedown', handleOutsideClick);
  }, [dropdownOpen]);

  const cycleSkill = (e: React.MouseEvent, delta: number) => {
    e.stopPropagation();
    (e.currentTarget as HTMLElement)?.blur();
    const ids = SKILLS.map((s) => s.id);
    const currIdx = ids.indexOf(trackedSkill);
    const nextIdx = (currIdx + delta + ids.length) % ids.length;
    onSelectTrackedSkill(ids[nextIdx]);
  };

  const handlePickSkill = (e: React.MouseEvent, skillId: SkillId) => {
    e.stopPropagation();
    (e.currentTarget as HTMLElement)?.blur();
    setDropdownOpen(false);
    onSelectTrackedSkill(skillId);
  };

  if (variant === 'footer') {
    return (
      <div
        ref={containerRef}
        className={`relative flex items-center gap-2 pl-3 border-l border-[#262b36] rounded px-2 py-1 select-none ${className}`}
      >
        <div className="flex items-center gap-1 text-[#8f96a3]">
          <button
            type="button"
            onClick={(e) => cycleSkill(e, -1)}
            aria-label="Previous skill"
            title="Track previous skill"
            className="p-1 rounded hover:text-white hover:bg-[#252b36] transition-colors"
          >
            <ChevronLeft className="w-3.5 h-3.5" />
          </button>

          <button
            type="button"
            onClick={(e) => {
              e.stopPropagation();
              (e.currentTarget as HTMLElement)?.blur();
              setDropdownOpen((prev) => !prev);
            }}
            title="Click to choose a skill to track"
            className="flex items-center gap-1 p-0.5 rounded hover:bg-[#1f242e] transition-colors"
          >
            <Icon className="w-3.5 h-3.5 text-[var(--ui-accent,#c89b3c)]" />
            <ChevronDown className="w-2.5 h-2.5 text-[#8f96a3]" />
          </button>

          <button
            type="button"
            onClick={(e) => cycleSkill(e, 1)}
            aria-label="Next skill"
            title="Track next skill"
            className="p-1 rounded hover:text-white hover:bg-[#252b36] transition-colors"
          >
            <ChevronRight className="w-3.5 h-3.5" />
          </button>
        </div>

        <div
          className="w-32 xl:w-36 cursor-pointer group"
          onClick={(e) => {
            e.stopPropagation();
            onOpenSkillsPanel();
          }}
          title={`Tracked: ${sk.name} · Lv ${val.toFixed(1)} (${rank}) · Click for Skills (K)`}
        >
          <div className="flex justify-between items-center text-[10px] mb-0.5 font-mono-num">
            <span className="font-semibold text-[#f5e6c4] group-hover:text-[var(--ui-accent,#c89b3c)] transition-colors truncate">
              {sk.name}
            </span>
            <span className="text-[#cbd0da] ml-1">
              {val.toFixed(1)} <span className="text-[var(--ui-accent,#c89b3c)] font-bold">({xpPct}%)</span>
            </span>
          </div>
          <div className="h-1.5 w-full bg-[#1f242d] rounded-full overflow-hidden border border-[#2a303d]">
            <div
              className="h-full bg-[var(--ui-accent,#c89b3c)] transition-all duration-300 rounded-full"
              style={{
                width: `${xpPct}%`,
                boxShadow: xpPct > 0 ? '0 0 6px var(--ui-accent-glow)' : 'none',
              }}
            />
          </div>
        </div>

        {/* Quick Dropdown Picker (Footer Variant) */}
        {dropdownOpen && (
          <div className="absolute bottom-full mb-1 left-0 w-56 bg-[#13161c] border border-[#2e3544] rounded-lg shadow-2xl py-1 z-50 overflow-hidden font-sans">
            <div className="px-2.5 py-1.5 text-[11px] font-semibold text-[#8f96a3] border-b border-[#222836] flex items-center justify-between">
              <span>Tracked Skill</span>
              <button
                type="button"
                onClick={() => {
                  setDropdownOpen(false);
                  onOpenSkillsPanel();
                }}
                className="text-[var(--ui-accent,#c89b3c)] hover:underline flex items-center gap-1 font-semibold normal-case"
              >
                <BookOpen className="w-3 h-3" />
                <span>Panel</span>
              </button>
            </div>
            <div className="max-h-60 overflow-y-auto py-1">
              {SKILLS.map((s) => {
                const sVal = player.skills[s.id] ?? 0;
                const sPct = sVal >= 100 ? 100 : Math.round((player.skillXp[s.id] ?? 0) * 100);
                const SIcon = SKILL_ICONS[s.id] ?? Sword;
                const isSelected = s.id === trackedSkill;
                return (
                  <button
                    key={s.id}
                    type="button"
                    onClick={(e) => handlePickSkill(e, s.id)}
                    className={`w-full px-2.5 py-1.5 flex items-center justify-between text-left text-xs transition-colors ${
                      isSelected
                        ? 'bg-[var(--ui-accent,#c89b3c)]/15 text-[var(--ui-accent,#c89b3c)] font-bold'
                        : 'text-[#cbd0da] hover:bg-[#1a1f29] hover:text-white'
                    }`}
                  >
                    <div className="flex items-center gap-2 min-w-0">
                      <SIcon className="w-3.5 h-3.5 shrink-0" />
                      <span className="truncate">{s.name}</span>
                    </div>
                    <div className="flex items-center gap-1.5 shrink-0 font-mono-num text-[11px]">
                      <span>{sVal.toFixed(1)}</span>
                      <span className="text-[#8f96a3] text-[10px]">({sPct}%)</span>
                      {isSelected && <Check className="w-3 h-3 text-[var(--ui-accent,#c89b3c)] ml-0.5" />}
                    </div>
                  </button>
                );
              })}
            </div>
          </div>
        )}
      </div>
    );
  }

  // HUD Variant for Play Screen (Top-Left or Floating HUD)
  if (minimized) {
    return (
      <div
        ref={containerRef}
        className={`relative pointer-events-auto bg-[#111317]/95 border border-[#2a2f3b] rounded-md px-2 py-1 shadow-md flex items-center justify-between gap-2 text-[11px] font-mono-num ${className}`}
      >
        <div className="flex items-center gap-1.5 min-w-0">
          <Icon className="w-3 h-3 text-[var(--ui-accent,#c89b3c)] shrink-0" />
          <span className="font-semibold text-[#f5e6c4] truncate">{sk.name}</span>
          <span className="text-[#cbd0da]">Lv {val.toFixed(1)}</span>
        </div>
        <div className="flex items-center gap-1 shrink-0">
          {onToggleMinimize && (
            <button
              type="button"
              onClick={onToggleMinimize}
              title="Expand tracked skill bar"
              className="p-1 rounded text-[#8f96a3] hover:text-white"
            >
              <Plus className="w-3 h-3" />
            </button>
          )}
          {onClose && (
            <button
              type="button"
              onClick={onClose}
              title="Close tracked skill bar"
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
    <div
      ref={containerRef}
      className={`relative pointer-events-auto bg-[#111317]/95 border border-[#2a2f3b] hover:border-[#3d4557] rounded-md px-2.5 py-1.5 shadow-xl backdrop-blur-md select-none transition-all ${className}`}
    >
      {/* Header Row with Quick Skill Selector and Navigation */}
      <div className="flex items-center justify-between gap-1.5 mb-1">
        {/* Clickable Skill Name/Icon to open Quick Dropdown */}
        <button
          type="button"
          onClick={(e) => {
            e.stopPropagation();
            (e.currentTarget as HTMLElement)?.blur();
            setDropdownOpen((prev) => !prev);
          }}
          title="Choose tracked skill"
          className="flex items-center gap-1.5 min-w-0 text-left p-0.5 -ml-0.5 rounded hover:bg-[#1c212c] transition-colors group/title"
        >
          <div className="w-5 h-5 rounded bg-[#181c25] border border-[#29303d] flex items-center justify-center shrink-0">
            <Icon className="w-3 h-3 text-[var(--ui-accent,#c89b3c)] group-hover/title:scale-110 transition-transform" />
          </div>
          <span className="text-[11px] font-bold text-[#f5e6c4] group-hover/title:text-[var(--ui-accent,#c89b3c)] transition-colors truncate block leading-tight">
            {sk.name}
          </span>
          <ChevronDown className="w-3 h-3 text-[#7c8391] group-hover/title:text-white transition-colors shrink-0" />
        </button>

        {/* Right Controls: Previous, Level, Next, Full Panel, Minimize, and Close */}
        <div className="flex items-center gap-1 shrink-0 font-mono-num">
          <button
            type="button"
            onClick={(e) => cycleSkill(e, -1)}
            aria-label="Previous skill"
            title="Track previous skill"
            className="p-1 rounded text-[#7c8391] hover:text-white hover:bg-[#222734] transition-colors"
          >
            <ChevronLeft className="w-3.5 h-3.5" />
          </button>

          <span className="text-[11px] font-bold text-[#e7e5e0]">
            Lv {val.toFixed(1)}
          </span>

          <button
            type="button"
            onClick={(e) => cycleSkill(e, 1)}
            aria-label="Next skill"
            title="Track next skill"
            className="p-1 rounded text-[#7c8391] hover:text-white hover:bg-[#222734] transition-colors"
          >
            <ChevronRight className="w-3.5 h-3.5" />
          </button>

          <button
            type="button"
            onClick={(e) => {
              e.stopPropagation();
              (e.currentTarget as HTMLElement)?.blur();
              onOpenSkillsPanel();
            }}
            aria-label="Open Skills Panel (K)"
            title="Skills (K)"
            className="p-1 ml-0.5 rounded text-[#7c8391] hover:text-[var(--ui-accent,#c89b3c)] hover:bg-[#222734] transition-colors"
          >
            <BookOpen className="w-3 h-3" />
          </button>

          {onToggleMinimize && (
            <button
              type="button"
              onClick={onToggleMinimize}
              title="Minimize tracked skill bar"
              className="p-1 rounded text-[#7c8391] hover:text-white hover:bg-[#222734] transition-colors"
            >
              <Minus className="w-3 h-3" />
            </button>
          )}

          {onClose && (
            <button
              type="button"
              onClick={onClose}
              title="Close tracked skill bar"
              className="p-1 rounded text-[#7c8391] hover:text-red-400 hover:bg-[#222734] transition-colors"
            >
              ×
            </button>
          )}
        </div>
      </div>

      {/* Visual Progression Bar (Clicking opens full panel) */}
      <div
        className="space-y-0.5 cursor-pointer group/bar"
        onClick={(e) => {
          e.stopPropagation();
          onOpenSkillsPanel();
        }}
        title={`Tracked: ${sk.name} · Lv ${val.toFixed(1)} (${rank}) · Click for Skills (K)`}
      >
        <div className="flex justify-between items-center text-[9px] font-mono-num text-[#8f96a3]">
          <span className="flex items-center gap-1 group-hover/bar:text-[#cbd0da] transition-colors">
            <TrendingUp className="w-2.5 h-2.5 text-[var(--ui-accent,#c89b3c)]" />
            <span>Next: {isMaxed ? 'Mastered' : nextTarget.toFixed(1)}</span>
          </span>
          <span className="text-[var(--ui-accent,#c89b3c)] font-bold">
            {xpPct}% XP
          </span>
        </div>

        <div className="h-2 w-full bg-[#181c25] rounded-full overflow-hidden border border-[#272d3b] relative">
          <div
            className="h-full bg-[var(--ui-accent,#c89b3c)] transition-all duration-300 rounded-full"
            style={{
              width: `${xpPct}%`,
              boxShadow: xpPct > 0 ? '0 0 8px var(--ui-accent-glow)' : 'none',
            }}
          />
        </div>
      </div>

      {/* Quick Dropdown Picker (HUD Variant) */}
      {dropdownOpen && (
        <div className="absolute top-full mt-1.5 left-0 w-60 bg-[#13161c]/98 border border-[#2e3544] rounded-lg shadow-2xl py-1 z-50 overflow-hidden font-sans backdrop-blur-md">
          <div className="px-2.5 py-1.5 text-[11px] font-semibold text-[#8f96a3] border-b border-[#222836] flex items-center justify-between">
            <span>Tracked Skill</span>
            <button
              type="button"
              onClick={() => {
                setDropdownOpen(false);
                onOpenSkillsPanel();
              }}
              className="text-[var(--ui-accent,#c89b3c)] hover:underline flex items-center gap-1 font-semibold text-xs"
            >
              <BookOpen className="w-3 h-3" />
              <span>All Skills (K)</span>
            </button>
          </div>
          <div className="max-h-64 overflow-y-auto py-1">
            {SKILLS.map((s) => {
              const sVal = player.skills[s.id] ?? 0;
              const sPct = sVal >= 100 ? 100 : Math.round((player.skillXp[s.id] ?? 0) * 100);
              const SIcon = SKILL_ICONS[s.id] ?? Sword;
              const isSelected = s.id === trackedSkill;
              return (
                <button
                  key={s.id}
                  type="button"
                  onClick={(e) => handlePickSkill(e, s.id)}
                  className={`w-full px-2.5 py-1.5 flex items-center justify-between text-left text-xs transition-colors ${
                    isSelected
                      ? 'bg-[var(--ui-accent,#c89b3c)]/15 text-[var(--ui-accent,#c89b3c)] font-bold'
                      : 'text-[#cbd0da] hover:bg-[#1a1f29] hover:text-white'
                  }`}
                >
                  <div className="flex items-center gap-2 min-w-0">
                    <SIcon className="w-3.5 h-3.5 shrink-0" />
                    <span className="truncate">{s.name}</span>
                  </div>
                  <div className="flex items-center gap-1.5 shrink-0 font-mono-num text-[11px]">
                    <span>{sVal.toFixed(1)}</span>
                    <span className="text-[#8f96a3] text-[10px]">({sPct}%)</span>
                    {isSelected && <Check className="w-3 h-3 text-[var(--ui-accent,#c89b3c)] ml-0.5" />}
                  </div>
                </button>
              );
            })}
          </div>
        </div>
      )}
    </div>
  );
});

