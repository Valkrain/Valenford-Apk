import { useEffect, useRef, useState } from 'react';
import {
  Award,
  X,
  Pin,
  TrendingUp,
  Crown,
  Shirt,
  Hand,
  Footprints,
  Feather,
  Sword,
  Shield,
  Gem,
  Watch,
  CircleDot,
  PawPrint,
  Heart,
  Check,
  AlertCircle,
  Trash2,
  BookOpen,
  Compass,
  MapPin,
  ScrollText,
  Sparkles,
  Users,
  Info,
  Fish,
  RefreshCw,
  Wrench,
  Hammer,
  Trophy,
} from 'lucide-react';
import {
  ELITE_QUARRY_DEFS,
  FAME_TIERS,
  FISHING_COMPENDIUM_SPECIES,
  FISHING_MILESTONES,
  GAME_HANDBOOK_SECTIONS,
  NPC_DIRECTORY,
  QUEST_LOCATION_HINTS,
  REALM_LORE_ENTRIES,
  RUMOR_ENTRIES,
  SKILLS,
  SKILL_RANK_TIERS,
  SPELLS,
  SPELL_MAP,
  STARTER_RUMOR_IDS,
  TAMEABLE_CREATURE_SPECS,
  WORLD_CHRONICLE_ENTRIES,
  createInitialFishingStats,
  getCompanionPlayerBonuses,
  getDuplicateTameUpgradeChance,
  getEncumbranceInfo,
  getFameInfo,
  getInventoryWeight,
  getItemComparisonDeltas,
  getItemDamageRange,
  getItemDisplayName,
  getItemEffectiveMultiplier,
  getItemUnitWeight,
  getOriginStoryBlurb,
  getPlayerMaxCarryWeight,
  getReputationTitle,
  getSkillDisplayName,
  getSkillMasterySummary,
  getSkillRankInfo,
  getSpellPower,
  getSpellReagentSaveChance,
  getStarterKnownSpells,
  isItemWorn,
  normalizeEquipSlot,
} from '../game/data';
import { BIOME_META } from '../game/worldGen';
import { drawCreatureThumbnail } from '../game/pixelRenderer';
import {
  BiomeId,
  CompanionStance,
  CreatureTamingSpec,
  EnemyKind,
  EquipSlot,
  GameItem,
  PlayerState,
  QuestProgress,
  SkillId,
  SpellId,
  TamedCompanion,
  ZoneData,
} from '../game/types';
import { CharacterPaperdollCanvas, ItemPixelCanvas } from './PaperdollCanvas';
import { SKILL_ICONS } from './TrackedSkillBar';

function CreatureSpriteCanvas({
  kind,
  isBoss = false,
  silhouette = false,
}: {
  kind: EnemyKind;
  isBoss?: boolean;
  silhouette?: boolean;
}) {
  const ref = useRef<HTMLCanvasElement | null>(null);
  useEffect(() => {
    const c = ref.current;
    if (!c) return;
    const ctx = c.getContext('2d');
    if (!ctx) return;
    ctx.clearRect(0, 0, c.width, c.height);
    ctx.imageSmoothingEnabled = false;
    drawCreatureThumbnail(ctx, kind, c.width / 2, c.height / 2 + 4, isBoss, silhouette);
  }, [kind, isBoss, silhouette]);
  return <canvas ref={ref} width={52} height={52} className="pixelated shrink-0" />;
}

interface CharacterPanelProps {
  player: PlayerState;
  quests: QuestProgress[];
  initialTab?: 'character' | 'pack' | 'skills' | 'spells' | 'quests' | 'companions';
  initialJournalView?: 'quests' | 'chronicle' | 'rumors' | 'people' | 'guide' | 'fishing' | 'contracts';
  trackedSkill?: SkillId;
  onSelectTrackedSkill?: (skillId: SkillId) => void;
  onClose: () => void;
  onEquipItem: (item: GameItem) => void;
  onUnequipSlot: (slot: EquipSlot) => void;
  onUseConsumable: (item: GameItem) => void;
  onDropItem?: (itemId: string, qty?: number) => void;
  onSwapLoadout?: () => void;
  onIdentifyRelic?: (item: GameItem) => void;
  onRepairItem?: (item: GameItem) => void;
  onSalvageItem?: (item: GameItem) => void;
  onClaimFishingMilestone?: (speciesGoal: number) => void;
  onClaimContract?: (contractId: string) => void;
  onRefreshContracts?: () => void;
  onToggleCompanionActive?: (companionId: string) => void;
  onSetCompanionStance?: (companionId: string, stance: CompanionStance) => void;
  onHealCompanion?: (companionId: string) => void;
  onReleaseCompanion?: (companionId: string) => void;
  onSelectActiveSpell?: (spellId: SpellId) => void;
  onTogglePinSpell?: (spellId: SpellId) => void;
  onResearchSpell?: (spellId: SpellId, viaTutor?: boolean) => void;
  onToggleLockItem?: (itemId: string) => void;
  onPetCompanion?: (companionId: string) => void;
  nearbyMentorName?: string | null;
  onOpenStoryIntro?: () => void;
  zones?: Record<BiomeId, ZoneData>;
}

const SLOT_META: Record<
  EquipSlot,
  { label: string; shortLabel: string; emptyHint: string; Icon: typeof Crown }
> = {
  head: { label: 'Head', shortLabel: 'Head', emptyHint: 'Helm / Hood', Icon: Crown },
  chest: { label: 'Chest', shortLabel: 'Chest', emptyHint: 'Torso Armor', Icon: Shirt },
  arms: { label: 'Arms / Hands', shortLabel: 'Arms', emptyHint: 'Bracers / Gauntlets', Icon: Hand },
  legs: { label: 'Legs', shortLabel: 'Legs', emptyHint: 'Greaves / Leggings', Icon: Footprints },
  cloak: { label: 'Cloak', shortLabel: 'Cloak', emptyHint: 'Mantle / Cape', Icon: Feather },
  weapon: { label: 'Weapon', shortLabel: 'Weapon', emptyHint: 'Mainhand', Icon: Sword },
  offhand: { label: 'Offhand', shortLabel: 'Offhand', emptyHint: 'Shield / Tome / Dirk', Icon: Shield },
  necklace: { label: 'Necklace', shortLabel: 'Neck', emptyHint: 'Pendant / Amulet', Icon: Gem },
  bracelet: { label: 'Bracelet', shortLabel: 'Wrist', emptyHint: 'Wrist Cuff / Bangle', Icon: Watch },
  ring: { label: 'Ring', shortLabel: 'Ring', emptyHint: 'Signet / Gem Ring', Icon: CircleDot },
};

function formatItemStatTags(item: GameItem): string {
  const parts: string[] = [];
  if (item.isSuperior) parts.push('Superior');
  const [minDmg, maxDmg] = getItemDamageRange(item);
  if (maxDmg > 0) {
    parts.push(`${minDmg}–${maxDmg} DMG`);
  }
  if (item.armor) parts.push(`+${item.armor} DEF`);
  if (item.magicBonus) parts.push(`+${item.magicBonus} MAG`);
  if (item.critBonus) parts.push(`+${Math.round(item.critBonus * 100)}% CRIT`);
  if (item.enchantment) parts.push(item.enchantment.label);
  return parts.join(' · ');
}

export function CharacterPanel({
  player,
  quests,
  initialTab = 'character',
  initialJournalView = 'quests',
  trackedSkill,
  onSelectTrackedSkill,
  onClose,
  onEquipItem,
  onUnequipSlot,
  onUseConsumable,
  onDropItem,
  onSwapLoadout,
  onIdentifyRelic,
  onRepairItem,
  onSalvageItem,
  onClaimFishingMilestone,
  onClaimContract,
  onRefreshContracts,
  onToggleCompanionActive,
  onSetCompanionStance,
  onHealCompanion,
  onReleaseCompanion,
  onSelectActiveSpell,
  onTogglePinSpell,
  onResearchSpell,
  onToggleLockItem,
  onPetCompanion,
  nearbyMentorName,
  onOpenStoryIntro,
  zones,
}: CharacterPanelProps) {
  const [tab, setTab] = useState<'character' | 'pack' | 'skills' | 'spells' | 'quests' | 'companions'>(initialTab);
  const [selectedSlot, setSelectedSlot] = useState<EquipSlot | null>(null);
  const [confirmReleaseId, setConfirmReleaseId] = useState<string | null>(null);
  const [packFilter, setPackFilter] = useState<'all' | 'equipment' | 'consumable' | 'fish_bait' | 'resource' | 'relic'>('all');
  const [packSort, setPackSort] = useState<'default' | 'weight' | 'value' | 'name'>('default');
  const [codexFilter, setCodexFilter] = useState<'all' | 'tamed' | 'untamed' | 'ready' | 'special'>('all');
  const [spellFilter, setSpellFilter] = useState<'all' | 'known' | 'unlearned'>('all');
  const [journalView, setJournalView] = useState<'quests' | 'contracts' | 'fishing' | 'chronicle' | 'rumors' | 'people' | 'guide'>(initialJournalView);
  const [realmPeopleFilter, setRealmPeopleFilter] = useState<string>('all');
  const [inspectedSkillId, setInspectedSkillId] = useState<SkillId | null>(null);
  const [showFameDetails, setShowFameDetails] = useState(false);
  const [showCarryDetails, setShowCarryDetails] = useState(false);
  const [inspectedSpellId, setInspectedSpellId] = useState<SpellId | null>(null);
  const [inspectedCreatureKind, setInspectedCreatureKind] = useState<EnemyKind | null>(null);
  const [inspectedPackItem, setInspectedPackItem] = useState<GameItem | null>(null);
  const [slotPickerOpen, setSlotPickerOpen] = useState(false);

  const activeCompanionBonus = getCompanionPlayerBonuses(
    (player.companions ?? []).find((c) => c.active)
  );
  const isBowEquipped = player.equipment.weapon?.visuals?.archetype === 'bow';
  const equipMinDmg = Object.values(player.equipment).reduce(
    (sum, it) => sum + (it ? Math.round(getItemDamageRange(it)[0] * getItemEffectiveMultiplier(it)) : 0),
    0
  );
  const equipMaxDmg = Object.values(player.equipment).reduce(
    (sum, it) => sum + (it ? Math.round(getItemDamageRange(it)[1] * getItemEffectiveMultiplier(it)) : 0),
    0
  );
  const martialSkill = isBowEquipped ? (player.skills.archery ?? 0) : player.skills.swordsmanship;
  const baseMartialDmg =
    8 + activeCompanionBonus.damageBonus + Math.floor(martialSkill * 0.25);
  const minTotalDamage = baseMartialDmg + equipMinDmg;
  const maxTotalDamage = baseMartialDmg + equipMaxDmg;
  const totalDamageDisplay =
    minTotalDamage === maxTotalDamage
      ? `${minTotalDamage}`
      : `${minTotalDamage}–${maxTotalDamage}`;
  const totalArmor =
    Object.values(player.equipment).reduce(
      (sum, it) => sum + (it ? Math.round((it.armor ?? 0) * getItemEffectiveMultiplier(it)) : 0),
      0
    ) +
    activeCompanionBonus.armorBonus +
    Math.floor(player.skills.parrying * 0.1);
  const totalMagic =
    Object.values(player.equipment).reduce(
      (sum, it) => sum + (it ? Math.round((it.magicBonus ?? 0) * getItemEffectiveMultiplier(it)) : 0),
      0
    ) +
    activeCompanionBonus.magicBonus +
    Math.floor(player.skills.magery * 0.35);
  const equipCrit = Object.values(player.equipment).reduce((sum, it) => sum + (it?.critBonus ?? 0), 0);
  const totalCritPct = Math.round(
    (0.08 + equipCrit + activeCompanionBonus.critBonus + martialSkill * 0.0015) * 100
  );
  let equipMoveMod = 1.0;
  for (const [slotKey, eqItem] of Object.entries(player.equipment)) {
    if (slotKey !== 'weapon' && eqItem?.speedMod) {
      equipMoveMod *= eqItem.speedMod;
    }
  }
  equipMoveMod = Math.max(0.8, Math.min(1.25, equipMoveMod));
  const packWeight = getInventoryWeight(player.inventory);
  const maxCarryWeight = getPlayerMaxCarryWeight(player);
  const encumbrance = getEncumbranceInfo(packWeight, maxCarryWeight, player.skills.athletics ?? 0);
  const moveSpeedPct = Math.round(equipMoveMod * encumbrance.moveMult * 100);

  const rep = player.reputation ?? 0;
  const repInfo = getReputationTitle(rep);
  const fameInfo = getFameInfo(player.fame ?? 0);
  const inspectedItem = selectedSlot ? player.equipment[selectedSlot] : undefined;

  const renderPaperdollSlot = (slot: EquipSlot, className = '') => {
    const meta = SLOT_META[slot];
    const eq = player.equipment[slot];
    const isSelected = selectedSlot === slot;
    const statText = eq ? formatItemStatTags(eq) : '';
    const SlotIcon = meta.Icon;

    return (
      <div
        key={slot}
        onClick={() => {
          setSelectedSlot(isSelected ? null : slot);
          if (!eq) {
            setSlotPickerOpen(true);
          }
        }}
        role="button"
        tabIndex={0}
        onKeyDown={(e) => {
          if (e.key === 'Enter' || e.key === ' ') {
            e.preventDefault();
            setSelectedSlot(isSelected ? null : slot);
            if (!eq) {
              setSlotPickerOpen(true);
            }
          }
        }}
        title={eq ? `${meta.label}: ${eq.name}${statText ? ` (${statText})` : ''}` : `${meta.label}: ${meta.emptyHint}`}
        className={`relative group cursor-pointer select-none rounded-md border px-1.5 py-1.5 flex flex-col items-center justify-between transition-all ${
          isSelected
            ? 'bg-[#1b202b] border-[var(--ui-accent,#c89b3c)] shadow-[0_0_10px_rgba(200,155,60,0.22)]'
            : eq
            ? 'bg-[#141821]/95 border-[#32394a] hover:border-[var(--ui-accent,#c89b3c)]'
            : 'bg-[#0e1117]/90 border-[#232834] hover:border-[#3c4457]'
        } ${className}`}
      >
        <div className="w-full flex items-center justify-between gap-1 px-0.5">
          <span className="text-[9px] uppercase tracking-wider font-semibold text-[#7f8796]">
            {meta.shortLabel}
          </span>
          {eq && (
            <button
              type="button"
              onClick={(e) => {
                e.stopPropagation();
                onUnequipSlot(slot);
                if (isSelected) setSelectedSlot(null);
              }}
              title={`Unequip ${eq.name}`}
              aria-label={`Unequip ${eq.name}`}
              className="w-4 h-4 rounded bg-[#1d222e] hover:bg-[#3a2224] text-[#9aa2b1] hover:text-[#fca5a5] flex items-center justify-center border border-[#2f3646] transition-colors"
            >
              <X className="w-2.5 h-2.5" />
            </button>
          )}
        </div>

        <div className="my-0.5 flex items-center justify-center h-9">
          {eq?.visuals ? (
            <ItemPixelCanvas visuals={eq.visuals} size={34} pixelSize={1.9} />
          ) : (
            <SlotIcon className="w-4 h-4 text-[#41495b]" />
          )}
        </div>

        <div
          className={`w-full text-center text-[10px] leading-tight truncate ${
            isItemWorn(eq)
              ? 'text-[#f87171] font-semibold'
              : eq
              ? 'text-[#e7e5e0] font-medium'
              : 'text-[#5c6475]'
          }`}
        >
          {eq ? (isItemWorn(eq) ? `Worn: ${eq.name}` : eq.name) : 'Empty'}
        </div>
      </div>
    );
  };

  const showBothGearAndPackDesktop = tab === 'character' || tab === 'pack';

  return (
    <div
      className="fixed inset-0 z-50 bg-black/75 flex items-end sm:items-center justify-center p-0 sm:p-4"
      onClick={(e) => {
        if (e.target === e.currentTarget) {
          onClose();
        }
      }}
    >
      <div className="w-full max-w-5xl bg-[#161920] border border-[#343a48] rounded-t-2xl sm:rounded-lg shadow-2xl flex flex-col max-h-[92dvh] sm:max-h-[90vh] overflow-hidden">
        {/* Header */}
        <div className="px-4 sm:px-5 py-3 border-b border-[#272c38] space-y-2.5 sm:space-y-0 sm:flex sm:items-center sm:justify-between shrink-0">
          <div className="flex items-center justify-between gap-3">
            <h2 className="text-base sm:text-lg font-bold text-[#f5e6c4] truncate">
              {player.appearance.name}
            </h2>
            <button
              type="button"
              onClick={onClose}
              aria-label="Close panel"
              className="sm:hidden min-w-[44px] min-h-[44px] flex items-center justify-center rounded-md bg-[#1e222c] text-[#cbd0da] hover:text-white"
            >
              <X className="w-5 h-5" />
            </button>
          </div>

          <div className="flex items-center justify-between gap-4">
            <div className="grid grid-cols-6 sm:flex items-center gap-1 bg-[#111317] p-1 rounded border border-[#252a34] w-full sm:w-auto">
              {(
                [
                  { id: 'character', label: 'Gear', desktopLabel: 'Equipment & Pack' },
                  { id: 'pack', label: 'Pack', mobileOnly: true },
                  { id: 'skills', label: 'Skills', desktopLabel: 'Skills' },
                  { id: 'spells', label: 'Spells', desktopLabel: 'Grimoire' },
                  { id: 'companions', label: 'Pets', desktopLabel: 'Companions' },
                  { id: 'quests', label: 'Quests', desktopLabel: 'Quest Journal' },
                ] as const
              ).map((t) => (
                <button
                  key={t.id}
                  type="button"
                  onClick={() => setTab(t.id)}
                  className={`${
                    'mobileOnly' in t && t.mobileOnly ? 'md:hidden' : ''
                  } min-h-[40px] sm:min-h-0 px-1.5 sm:px-3 py-1.5 text-xs font-medium rounded whitespace-nowrap ${
                    tab === t.id || (t.id === 'character' && tab === 'pack')
                      ? tab === t.id
                        ? 'bg-[#c89b3c] text-[#111317]'
                        : 'md:bg-[#c89b3c] md:text-[#111317] text-[#a6acb8]'
                      : 'text-[#a6acb8] hover:text-white'
                  }`}
                >
                  <span className="md:hidden">{t.label}</span>
                  <span className="hidden md:inline">
                    {'desktopLabel' in t ? t.desktopLabel : t.label}
                  </span>
                </button>
              ))}
            </div>

            <button
              type="button"
              onClick={onClose}
              aria-label="Close panel"
              className="hidden sm:flex min-w-[44px] min-h-[44px] items-center justify-center rounded hover:bg-[#252a34] text-[#a6acb8] hover:text-white"
            >
              <X className="w-4 h-4" />
            </button>
          </div>
        </div>

        {/* Content */}
        {showBothGearAndPackDesktop && (
          <div className="flex-1 overflow-y-auto grid grid-cols-1 md:grid-cols-12 min-h-0">
            {/* Enlarged Interactive Paperdoll + Character Info Box */}
            <div
              className={`${
                tab === 'character' ? 'block' : 'hidden md:block'
              } md:col-span-6 md:border-r border-[#272c38] p-3.5 sm:p-4 space-y-3 bg-[#13161c] md:overflow-y-auto md:max-h-[75vh]`}
            >
              {/* Paperdoll Stage with All 10 Slots Mounted Directly Around Character */}
              <div className="relative bg-gradient-to-b from-[#131722] via-[#0e1118] to-[#0b0d12] border border-[#2a3140] rounded-lg p-2.5 sm:p-3.5 overflow-hidden">
                <div
                  className="pointer-events-none absolute inset-0"
                  style={{
                    background:
                      'radial-gradient(circle at 50% 48%, rgba(200, 155, 60, 0.10) 0%, rgba(200, 155, 60, 0.02) 45%, transparent 72%)',
                  }}
                />

                <div className="relative z-10 grid grid-cols-[84px_1fr_84px] sm:grid-cols-[100px_1fr_100px] items-stretch gap-2">
                  {/* Left Anatomical Rail: Necklace, Arms/Hands, Weapon, Ring */}
                  <div className="flex flex-col justify-between gap-2 py-1">
                    {renderPaperdollSlot('necklace')}
                    {renderPaperdollSlot('arms')}
                    {renderPaperdollSlot('weapon')}
                    {renderPaperdollSlot('ring')}
                  </div>

                  {/* Center Stage: Head above, Big Paperdoll, Legs below */}
                  <div className="flex flex-col items-center justify-between gap-1.5 min-w-0">
                    {renderPaperdollSlot('head', 'w-[92px] sm:w-[108px]')}

                    <div className="flex-1 flex items-center justify-center my-0.5">
                      <CharacterPaperdollCanvas
                        appearance={player.appearance}
                        equipment={player.equipment}
                        width={200}
                        height={224}
                        pixelSize={8.8}
                      />
                    </div>

                    {renderPaperdollSlot('legs', 'w-[92px] sm:w-[108px]')}
                  </div>

                  {/* Right Anatomical Rail: Cloak, Chest, Offhand, Bracelet */}
                  <div className="flex flex-col justify-between gap-2 py-1">
                    {renderPaperdollSlot('cloak')}
                    {renderPaperdollSlot('chest')}
                    {renderPaperdollSlot('offhand')}
                    {renderPaperdollSlot('bracelet')}
                  </div>
                </div>

                {/* Selected Slot Inspector Bar */}
                {selectedSlot && (
                  <div className="relative z-10 mt-2.5 pt-2 border-t border-[#222836] flex items-center justify-between gap-2.5 text-xs">
                    {inspectedItem ? (
                      <>
                        <div className="min-w-0">
                          <div className="font-semibold text-[#f5e6c4] truncate">
                            {inspectedItem.name}{' '}
                            <span className="text-[10px] font-normal text-[#8f96a3]">
                              ({SLOT_META[selectedSlot].label}
                              {inspectedItem.maxDurability
                                ? ` · ${inspectedItem.durability ?? inspectedItem.maxDurability}/${inspectedItem.maxDurability} Dur`
                                : ''}
                              )
                            </span>
                            {isItemWorn(inspectedItem) && (
                              <span className="ml-1.5 text-[10px] font-bold text-[#f87171]">[WORN -30%]</span>
                            )}
                          </div>
                          <div className="text-[11px] text-[#9aa0ac] truncate">
                            {formatItemStatTags(inspectedItem) || inspectedItem.description}
                          </div>
                        </div>
                        <div className="flex items-center gap-1.5 shrink-0">
                          {onRepairItem &&
                            inspectedItem.maxDurability &&
                            (inspectedItem.durability ?? inspectedItem.maxDurability) <
                              inspectedItem.maxDurability && (
                              <button
                                type="button"
                                onClick={() => onRepairItem(inspectedItem)}
                                className="min-h-[32px] px-2.5 rounded border border-[#10b981]/50 bg-[#10261e] text-[11px] font-medium text-[#6ee7b7] hover:brightness-125 shrink-0"
                              >
                                Repair
                              </button>
                            )}
                          <button
                            type="button"
                            onClick={() => {
                              onUnequipSlot(selectedSlot);
                              setSelectedSlot(null);
                            }}
                            className="min-h-[32px] px-2.5 rounded border border-[#3a4254] bg-[#1a1f2b] text-[11px] font-medium text-[#e7e5e0] hover:border-[#c89b3c] shrink-0"
                          >
                            Unequip
                          </button>
                        </div>
                      </>
                    ) : (
                      <div className="flex items-center justify-between gap-2 w-full">
                        <div className="text-[11px] text-[#8f96a3] truncate">
                          <span className="text-[#cbd0da] font-medium">
                            {SLOT_META[selectedSlot].label}:
                          </span>{' '}
                          Empty ({SLOT_META[selectedSlot].emptyHint})
                        </div>
                        <button
                          type="button"
                          onClick={() => setSlotPickerOpen(true)}
                          className="min-h-[32px] px-2.5 rounded border border-[var(--ui-accent,#c89b3c)] bg-[#1a1f2b] text-[11px] font-semibold text-[#f5e6c4] hover:bg-[#c89b3c] hover:text-[#111317] shrink-0 transition-colors"
                        >
                          Select Item
                        </button>
                      </div>
                    )}
                  </div>
                )}

                {/* D1 Secondary Loadout Swap Strip */}
                {onSwapLoadout && (
                  <div className="relative z-10 mt-2.5 pt-2 border-t border-[#222836] flex items-center justify-between gap-2 text-xs">
                    <div className="min-w-0">
                      <span className="text-[10px] uppercase tracking-wider text-[#8f96a3]">
                        Secondary [Z]:{' '}
                      </span>
                      <span className="text-[#e7e5e0] font-medium truncate">
                        {player.altWeapon?.name ?? 'Empty'}
                        {player.altOffhand ? ` + ${player.altOffhand.name}` : ''}
                      </span>
                    </div>
                    <button
                      type="button"
                      onClick={onSwapLoadout}
                      className="min-h-[30px] px-2.5 rounded border border-[#c89b3c]/60 bg-[#1d212b] text-[11px] font-semibold text-[#f5e6c4] hover:bg-[#c89b3c] hover:text-[#111317] flex items-center gap-1 shrink-0 transition-colors"
                    >
                      <RefreshCw className="w-3 h-3" />
                      <span>Swap</span>
                    </button>
                  </div>
                )}
              </div>

              {/* Character Stats & Information Box Under the Paperdoll */}
              <div className="bg-[#0f1115] border border-[#252a34] rounded-lg p-3.5 space-y-3">
                {/* Identity & Adventure Summary */}
                <div className="flex items-center justify-between gap-2 pb-2.5 border-b border-[#20242e]">
                  <div className="min-w-0">
                    <div className="text-sm font-bold text-[#f5e6c4] truncate">
                      {player.appearance.name}
                    </div>
                    <div className="text-[11px] text-[#8f96a3]">
                      <span className="capitalize text-[#cbd0da]">
                        {player.appearance.gender ?? 'male'}
                      </span>{' '}
                      · Origin:{' '}
                      <span className="text-[#cbd0da]">
                        {player.appearance.origin === 'Custom' && player.appearance.customSkills?.length
                          ? `Custom (${player.appearance.customSkills
                              .map((sid) => SKILLS.find((s) => s.id === sid)?.name ?? sid)
                              .join(' · ')})`
                          : player.appearance.origin}
                      </span>
                    </div>
                  </div>
                  <div className="flex items-center gap-3 text-[11px] font-mono-num shrink-0">
                    <div className="text-right">
                      <div className="text-[#7c8391] text-[10px]">Kills</div>
                      <div className="text-[#e7e5e0] font-semibold">{player.kills ?? 0}</div>
                    </div>
                    <div className="text-right">
                      <div className="text-[#7c8391] text-[10px]">Forged</div>
                      <div className="text-[#e7e5e0] font-semibold">{player.itemsForged ?? 0}</div>
                    </div>
                    <div className="text-right">
                      <div className="text-[#7c8391] text-[10px]">Gold</div>
                      <div className="text-[#c89b3c] font-semibold">{player.gold}g</div>
                    </div>
                  </div>
                </div>

                {/* Vitals Row */}
                <div className="grid grid-cols-3 gap-2 text-center text-[11px] font-mono-num">
                  <div className="bg-[#14171f] border border-[#222836] rounded px-2 py-1.5">
                    <div className="text-[10px] text-[#8f96a3]">Health</div>
                    <div className="text-[#f87171] font-semibold">
                      {Math.ceil(player.hp)}/{player.maxHp}
                    </div>
                  </div>
                  <div className="bg-[#14171f] border border-[#222836] rounded px-2 py-1.5">
                    <div className="text-[10px] text-[#8f96a3]">Mana</div>
                    <div className="text-[#60a5fa] font-semibold">
                      {Math.floor(player.mp)}/{player.maxMp}
                    </div>
                  </div>
                  <div className="bg-[#14171f] border border-[#222836] rounded px-2 py-1.5">
                    <div className="text-[10px] text-[#8f96a3]">Stamina</div>
                    <div className="text-[#34d399] font-semibold">
                      {Math.floor(player.stamina)}/{player.maxStamina}
                    </div>
                  </div>
                </div>

                {/* Combat & Movement Stats */}
                <div className="grid grid-cols-5 gap-1.5 text-center pt-2 border-t border-[#20242e] text-xs font-mono-num">
                  <div>
                    <div className="text-[10px] text-[#8f96a3]">Attack</div>
                    <div className="text-[#f5e6c4] font-semibold">{totalDamageDisplay}</div>
                  </div>
                  <div>
                    <div className="text-[10px] text-[#8f96a3]">Defense</div>
                    <div className="text-[#f5e6c4] font-semibold">{totalArmor}</div>
                  </div>
                  <div>
                    <div className="text-[10px] text-[#8f96a3]">Arcane</div>
                    <div className="text-[#60a5fa] font-semibold">{totalMagic}</div>
                  </div>
                  <div>
                    <div className="text-[10px] text-[#8f96a3]">Crit</div>
                    <div className="text-[#f59e0b] font-semibold">{totalCritPct}%</div>
                  </div>
                  <div>
                    <div className="text-[10px] text-[#8f96a3]">Speed</div>
                    <div
                      className="font-semibold"
                      style={{
                        color:
                          encumbrance.tier !== 'normal'
                            ? encumbrance.color
                            : moveSpeedPct > 100
                            ? '#34d399'
                            : '#cbd0da',
                      }}
                    >
                      {moveSpeedPct}%
                    </div>
                  </div>
                </div>

                {/* Survival Needs */}
                <div className="grid grid-cols-3 gap-2 text-center pt-2 border-t border-[#20242e] text-[11px] font-mono-num">
                  <div>
                    <div className="text-[#8f96a3]">Food</div>
                    <div
                      className={`font-semibold ${
                        (player.hunger ?? 100) <= 15
                          ? 'text-[#f87171]'
                          : (player.hunger ?? 100) <= 35
                          ? 'text-[#fbbf24]'
                          : 'text-[#fb923c]'
                      }`}
                    >
                      {Math.round(player.hunger ?? 100)}%
                    </div>
                  </div>
                  <div>
                    <div className="text-[#8f96a3]">Water</div>
                    <div
                      className={`font-semibold ${
                        (player.hydration ?? 100) <= 15
                          ? 'text-[#f87171]'
                          : (player.hydration ?? 100) <= 35
                          ? 'text-[#fbbf24]'
                          : 'text-[#38bdf8]'
                      }`}
                    >
                      {Math.round(player.hydration ?? 100)}%
                    </div>
                  </div>
                  <div>
                    <div className="text-[#8f96a3]">Rest</div>
                    <div
                      className={`font-semibold ${
                        (player.rest ?? 100) <= 15
                          ? 'text-[#f87171]'
                          : (player.rest ?? 100) <= 35
                          ? 'text-[#fbbf24]'
                          : 'text-[#a78bfa]'
                      }`}
                    >
                      {Math.round(player.rest ?? 100)}%
                    </div>
                  </div>
                </div>

                {/* Reputation & Fame */}
                <div className="flex items-center justify-between pt-2 border-t border-[#20242e] text-xs font-mono-num px-0.5">
                  <span className="text-[#8f96a3]">Reputation</span>
                  <span className="font-semibold" style={{ color: repInfo.color }}>
                    {repInfo.label} ({rep > 0 ? `+${rep}` : rep})
                  </span>
                </div>

                <div className="pt-2 border-t border-[#20242e] px-0.5 space-y-1.5">
                  <div className="flex items-center justify-between gap-2 text-xs font-mono-num">
                    <span className="text-[#8f96a3] flex items-center gap-1.5 shrink-0">
                      <Award className="w-3.5 h-3.5" style={{ color: fameInfo.color }} />
                      <span>Fame</span>
                      <button
                        type="button"
                        onClick={() => setShowFameDetails((v) => !v)}
                        aria-label="Toggle fame details"
                        title="Fame rank details"
                        className={`p-0.5 rounded transition-colors ${
                          showFameDetails
                            ? 'text-[#f5e6c4] bg-[#232938]'
                            : 'text-[#6c7484] hover:text-[#cbd0da]'
                        }`}
                      >
                        <Info className="w-3 h-3" />
                      </button>
                    </span>
                    <span
                      className="font-semibold text-right truncate"
                      style={{ color: fameInfo.color }}
                      title={fameInfo.label}
                    >
                      {fameInfo.label} ({fameInfo.fame})
                    </span>
                  </div>
                  <div className="relative h-2 w-full bg-[#181c25] rounded-full overflow-hidden border border-[#272d3b]">
                    <div
                      className="h-full rounded-full transition-all duration-300"
                      style={{
                        width: `${Math.max(fameInfo.fame > 0 ? 3 : 0, Math.round(fameInfo.scaleProgress * 100))}%`,
                        backgroundColor: fameInfo.color,
                        boxShadow: fameInfo.fame > 0 ? `0 0 8px ${fameInfo.color}66` : 'none',
                      }}
                    />
                    {FAME_TIERS.slice(1, -1).map((tier, idx) => (
                      <div
                        key={tier.label}
                        className="absolute top-0 bottom-0 w-px bg-[#0f1115]/80 pointer-events-none"
                        style={{ left: `${((idx + 1) / (FAME_TIERS.length - 1)) * 100}%` }}
                      />
                    ))}
                  </div>
                  <div className="flex items-center justify-between text-[10px] text-[#7c8391] font-mono-num gap-2">
                    <span>{fameInfo.fame} Fame</span>
                    <span className="text-[#cbd0da]">
                      {fameInfo.nextTierMin !== null
                        ? `Next: ${fameInfo.nextTierLabel} (${fameInfo.nextTierMin})`
                        : 'Max Standing'}
                    </span>
                  </div>
                  {showFameDetails && (
                    <p className="text-[11px] text-[#9aa0ac] leading-snug bg-[#13161e] border border-[#232936] rounded px-2.5 py-1.5">
                      {fameInfo.description}
                    </p>
                  )}
                </div>

                {/* Carry Weight & Encumbrance */}
                <div className="pt-2 border-t border-[#20242e] px-0.5 space-y-1.5">
                  <div className="flex items-center justify-between gap-2 text-xs font-mono-num">
                    <span className="text-[#8f96a3] flex items-center gap-1.5 shrink-0">
                      <span>Carry Weight</span>
                      <button
                        type="button"
                        onClick={() => setShowCarryDetails((v) => !v)}
                        aria-label="Toggle carry weight formula and penalties"
                        title="Carry weight formula & encumbrance tiers"
                        className={`p-0.5 rounded transition-colors ${
                          showCarryDetails
                            ? 'text-[#f5e6c4] bg-[#232938]'
                            : 'text-[#6c7484] hover:text-[#cbd0da]'
                        }`}
                      >
                        <Info className="w-3 h-3" />
                      </button>
                    </span>
                    <span className="font-semibold text-right" style={{ color: encumbrance.color }}>
                      {packWeight.toFixed(1)} / {maxCarryWeight} lb · {encumbrance.label}
                    </span>
                  </div>
                  <div className="relative h-2 w-full bg-[#181c25] rounded-full overflow-hidden border border-[#272d3b]">
                    <div
                      className="h-full rounded-full transition-all duration-300"
                      style={{
                        width: `${Math.min(100, Math.round((packWeight / Math.max(1, maxCarryWeight)) * 100))}%`,
                        backgroundColor: encumbrance.color,
                      }}
                    />
                    <div
                      className="absolute top-0 bottom-0 w-px bg-[#0f1115]/80 pointer-events-none"
                      style={{ left: '75%' }}
                    />
                  </div>
                  {showCarryDetails && (
                    <div className="text-[11px] text-[#9aa0ac] leading-snug bg-[#13161e] border border-[#232936] rounded px-2.5 py-2 space-y-1">
                      <div className="text-[#cbd0da] font-mono-num">
                        Capacity ({maxCarryWeight} lb) = 40% HP ({Math.round(player.maxHp * 0.4)}) + 60% Stam ({Math.round(player.maxStamina * 0.6)})
                        {(player.skills.athletics ?? 0) > 0 ? ` + Athletics (${Math.round((player.skills.athletics ?? 0) * 0.5)})` : ''}
                        {(player.saddlebagTier ?? 0) > 0 ? ` + Saddlebags (+${(player.saddlebagTier ?? 0) * 18})` : ''}
                        {activeCompanionBonus.carryBonusLb > 0 ? ` + Pet (+${activeCompanionBonus.carryBonusLb})` : ''}
                      </div>
                      <div style={{ color: encumbrance.color }}>{encumbrance.summary}</div>
                      <div className="text-[10px] text-[#7c8391]">
                        Train Athletics, attach Saddlebags, summon Pack Companions, or store surplus items in Valenford Guild Vaults.
                      </div>
                    </div>
                  )}
                </div>
              </div>
            </div>

            {/* Inventory */}
            <div
              className={`${
                tab === 'pack' ? 'block' : 'hidden md:block'
              } md:col-span-6 p-4 sm:p-5 space-y-3 md:overflow-y-auto md:max-h-[75vh]`}
            >
              <div className="flex items-center justify-between gap-2 text-xs text-[#8f96a3]">
                <span>
                  Backpack ({player.inventory.length} stacks ·{' '}
                  <span className="font-mono-num font-semibold" style={{ color: encumbrance.color }}>
                    {packWeight.toFixed(1)}/{maxCarryWeight} lb
                  </span>
                  )
                </span>
                <span className="font-mono-num text-[#c89b3c]">Gold: {player.gold}g</span>
              </div>

              {encumbrance.tier !== 'normal' && (
                <div
                  className="rounded border px-3 py-2 text-xs space-y-0.5"
                  style={{
                    borderColor: `${encumbrance.color}66`,
                    backgroundColor: `${encumbrance.color}14`,
                  }}
                >
                  <div className="font-semibold flex items-center justify-between gap-2" style={{ color: encumbrance.color }}>
                    <span>{encumbrance.label} ({encumbrance.pct}% capacity)</span>
                    <span className="font-mono-num text-[11px]">{packWeight.toFixed(1)} / {maxCarryWeight} lb</span>
                  </div>
                  <div className="text-[11px] text-[#cbd0da]">{encumbrance.summary}</div>
                </div>
              )}

              {(player.treasureClues?.length ?? 0) > 0 && (
                <div className="bg-[#18140d] border border-[#c89b3c]/50 rounded p-2.5 space-y-1.5">
                  <div className="flex items-center justify-between text-[11px] font-semibold text-[#fde68a]">
                    <span className="flex items-center gap-1.5">
                      <Compass className="w-3.5 h-3.5 text-[#fbbf24]" />
                      <span>Active Treasure Clues ({player.treasureClues!.length})</span>
                    </span>
                    <span className="text-[10px] text-[#c89b3c] font-normal">Press [F] on X to Dig</span>
                  </div>
                  <div className="space-y-1">
                    {player.treasureClues!.map((clue) => (
                      <div
                        key={clue.id}
                        className="flex items-center justify-between text-[11px] bg-[#111317]/80 border border-[#2a2417] rounded px-2.5 py-1"
                      >
                        <span className="text-[#f5e6c4] truncate">
                          <span className="text-[#fbbf24] font-bold mr-1">X</span>
                          {clue.title} · {BIOME_META[clue.zoneId]?.shortName ?? clue.zoneId}
                        </span>
                        <span className="font-mono-num text-[#c89b3c] shrink-0 ml-2">
                          ({clue.x}, {clue.y})
                        </span>
                      </div>
                    ))}
                  </div>
                </div>
              )}

              {/* D2 Pack Filter Chips & Sort Controls */}
              <div className="flex flex-wrap items-center justify-between gap-2 pb-1">
                <div className="flex flex-wrap items-center gap-1">
                  {(
                    [
                      { id: 'all', label: 'All' },
                      { id: 'equipment', label: 'Gear' },
                      { id: 'consumable', label: 'Supplies' },
                      { id: 'fish_bait', label: 'Fish & Bait' },
                      { id: 'resource', label: 'Materials' },
                      { id: 'relic', label: 'Relics' },
                    ] as const
                  ).map((pf) => (
                    <button
                      key={pf.id}
                      type="button"
                      onClick={() => setPackFilter(pf.id)}
                      className={`px-2 py-1 rounded text-[11px] font-medium border ${
                        packFilter === pf.id
                          ? 'bg-[#c89b3c] text-[#111317] border-[#c89b3c] font-semibold'
                          : 'bg-[#111317] text-[#8f96a3] border-[#252a34] hover:text-white'
                      }`}
                    >
                      {pf.label}
                    </button>
                  ))}
                </div>
                <select
                  value={packSort}
                  onChange={(e) => setPackSort(e.target.value as 'default' | 'weight' | 'value' | 'name')}
                  aria-label="Sort pack items"
                  className="bg-[#111317] border border-[#252a34] rounded px-2 py-1 text-[11px] text-[#cbd0da] focus:outline-none focus:border-[#c89b3c]"
                >
                  <option value="default">Sort: Recent</option>
                  <option value="weight">Sort: Weight ↓</option>
                  <option value="value">Sort: Value ↓</option>
                  <option value="name">Sort: Name</option>
                </select>
              </div>

              {player.inventory.length === 0 ? (
                <div className="text-center py-12 text-sm text-[#7d8492]">
                  Your pack is empty. Mine ore, chop timber, or loot defeated foes.
                </div>
              ) : (() => {
                const visibleItems = player.inventory
                  .filter((item) => {
                    if (packFilter === 'all') return true;
                    if (packFilter === 'relic') return !!item.isUnidentified || item.templateId === 'blank_runestone';
                    if (packFilter === 'fish_bait') {
                      return item.templateId.startsWith('fish_') || item.templateId.startsWith('bait_') || item.templateId.startsWith('lure_');
                    }
                    if (packFilter === 'equipment') return item.category === 'equipment' && !item.isUnidentified;
                    return item.category === packFilter;
                  })
                  .sort((a, b) => {
                    if (packSort === 'weight') {
                      return getItemUnitWeight(b) * b.quantity - getItemUnitWeight(a) * a.quantity;
                    }
                    if (packSort === 'value') {
                      return b.baseValue * b.quantity - a.baseValue * a.quantity;
                    }
                    if (packSort === 'name') {
                      return a.name.localeCompare(b.name);
                    }
                    return 0;
                  });
                const repairKitsCount = player.inventory
                  .filter((x) => x.templateId === 'repair_kit')
                  .reduce((s, x) => s + x.quantity, 0);

                if (visibleItems.length === 0) {
                  return (
                    <div className="text-center py-8 text-xs text-[#7d8492]">
                      No items match this Pack filter.
                    </div>
                  );
                }

                return (
                <div className="space-y-2">
                  {visibleItems.map((item) => {
                    const unitWt = getItemUnitWeight(item);
                    const stackWt = Number((unitWt * item.quantity).toFixed(1));
                    const weightTag =
                      item.quantity > 1
                        ? `${stackWt.toFixed(1)} lb (${unitWt.toFixed(1)} ea)`
                        : `${unitWt.toFixed(1)} lb`;
                    const deltas = item.slot
                      ? getItemComparisonDeltas(item, player.equipment[item.slot])
                      : null;
                    const itemWorn = isItemWorn(item);
                    const itemDamaged =
                      item.category === 'equipment' &&
                      !item.isUnidentified &&
                      typeof item.maxDurability === 'number' &&
                      (item.durability ?? item.maxDurability) < item.maxDurability;

                    return (
                      <div
                        key={item.id}
                        className="bg-[#111317] border border-[#252a34] rounded px-3.5 py-2.5 flex items-center justify-between gap-3 min-h-[56px]"
                      >
                        <div className="flex items-center gap-3 min-w-0">
                          {item.visuals && (
                            <ItemPixelCanvas visuals={item.visuals} size={36} pixelSize={2} />
                          )}
                          <div className="min-w-0">
                            <div className="text-sm font-medium text-[#e7e5e0] truncate flex items-center gap-1.5">
                              {onToggleLockItem && (
                                <button
                                  type="button"
                                  onClick={() => onToggleLockItem(item.id)}
                                  title={item.locked ? 'Unlock item' : 'Lock item (prevents bulk sell, salvage, drop, or deposit)'}
                                  className={`text-xs leading-none px-1 py-0.5 rounded border transition-colors shrink-0 ${
                                    item.locked
                                      ? 'bg-[#c89b3c]/20 border-[#c89b3c] text-[#fbbf24]'
                                      : 'bg-[#171a22] border-[#282e3c] text-[#5c6474] hover:text-[#cbd0da]'
                                  }`}
                                >
                                  ★
                                </button>
                              )}
                              <span className="truncate">
                                {item.name}
                                {item.quantity > 1 ? ` x${item.quantity}` : ''}
                              </span>
                              {itemWorn && (
                                <span className="text-[10px] font-bold text-[#f87171] shrink-0">WORN</span>
                              )}
                              {item.isUnidentified && (
                                <span className="text-[10px] font-bold text-[#a78bfa] shrink-0">SEALED</span>
                              )}
                            </div>
                            <div
                              className="text-xs text-[#8f96a3] truncate cursor-pointer hover:text-[#e7e5e0] transition-colors"
                              onClick={() => setInspectedPackItem(item)}
                              title="Tap to view full text description"
                            >
                              {(() => {
                                const stats = formatItemStatTags(item);
                                const slotLabel =
                                  item.slot === 'arms'
                                    ? 'Arms'
                                    : item.slot
                                    ? item.slot[0].toUpperCase() + item.slot.slice(1)
                                    : '';
                                if (item.category === 'equipment' && stats) {
                                  return [slotLabel, weightTag, stats].filter(Boolean).join(' · ');
                                }
                                const parts = [slotLabel, weightTag, stats, item.description].filter(Boolean);
                                return parts.join(' · ');
                              })()}
                            </div>
                            {deltas && (
                              <div className="flex flex-wrap items-center gap-1.5 mt-0.5 text-[10px] font-mono-num">
                                <span className="text-[#7c8391]">
                                  {deltas.hasEquipped ? 'vs Equipped:' : 'Slot Empty:'}
                                </span>
                                {deltas.dmgDelta !== 0 && (
                                  <span className={deltas.dmgDelta > 0 ? 'text-[#34d399]' : 'text-[#f87171]'}>
                                    {deltas.dmgDelta > 0 ? `+${deltas.dmgDelta}` : deltas.dmgDelta} DMG
                                  </span>
                                )}
                                {deltas.armorDelta !== 0 && (
                                  <span className={deltas.armorDelta > 0 ? 'text-[#34d399]' : 'text-[#f87171]'}>
                                    {deltas.armorDelta > 0 ? `+${deltas.armorDelta}` : deltas.armorDelta} DEF
                                  </span>
                                )}
                                {deltas.magicDelta !== 0 && (
                                  <span className={deltas.magicDelta > 0 ? 'text-[#34d399]' : 'text-[#f87171]'}>
                                    {deltas.magicDelta > 0 ? `+${deltas.magicDelta}` : deltas.magicDelta} MAG
                                  </span>
                                )}
                                {deltas.weightDelta !== 0 && (
                                  <span className={deltas.weightDelta < 0 ? 'text-[#34d399]' : 'text-[#9aa0ac]'}>
                                    {deltas.weightDelta > 0 ? `+${deltas.weightDelta}` : deltas.weightDelta} lb
                                  </span>
                                )}
                              </div>
                            )}
                          </div>
                        </div>
                        <div className="flex items-center gap-1.5 shrink-0 flex-wrap justify-end">
                          {item.category === 'equipment' && item.isUnidentified && onIdentifyRelic && (
                            <button
                              type="button"
                              onClick={() => onIdentifyRelic(item)}
                              className="min-h-[38px] px-3 rounded text-xs font-semibold bg-[#7c3aed] text-white hover:bg-[#8b5cf6] flex items-center gap-1"
                            >
                              <Sparkles className="w-3 h-3" />
                              <span>Identify</span>
                            </button>
                          )}
                          {item.category === 'equipment' && !item.isUnidentified && (
                            <>
                              <button
                                type="button"
                                onClick={() => onEquipItem(item)}
                                className="min-h-[38px] px-3 rounded text-xs font-semibold bg-[#c89b3c] text-[#111317] hover:bg-[#d9ac4b]"
                              >
                                Equip
                              </button>
                              {itemDamaged && onRepairItem && repairKitsCount > 0 && (
                                <button
                                  type="button"
                                  onClick={() => onRepairItem(item)}
                                  title="Use 1 Whetstone Repair Kit to restore durability"
                                  className="min-h-[38px] px-2.5 rounded text-xs font-medium bg-[#12261f] text-[#6ee7b7] border border-[#1f4b3c] hover:brightness-125 flex items-center gap-1"
                                >
                                  <Wrench className="w-3 h-3" />
                                </button>
                              )}
                              {onSalvageItem && !item.locked && (
                                <button
                                  type="button"
                                  onClick={() => onSalvageItem(item)}
                                  title="Salvage into crafting materials"
                                  className="min-h-[38px] px-2 rounded text-xs font-medium bg-[#221917] text-[#fdba74] border border-[#542c1d] hover:brightness-125 flex items-center justify-center"
                                >
                                  <Hammer className="w-3 h-3" />
                                </button>
                              )}
                            </>
                          )}
                          {item.category === 'consumable' && (
                            <button
                              type="button"
                              onClick={() => onUseConsumable(item)}
                              className="min-h-[38px] px-3 rounded text-xs font-semibold bg-[#10b981]/20 text-[#34d399] border border-[#10b981]/40 hover:bg-[#10b981]/30"
                            >
                              Use
                            </button>
                          )}
                          {onDropItem && item.category !== 'quest' && !item.locked && (
                            item.quantity > 1 ? (
                              <>
                                <button
                                  type="button"
                                  onClick={() => onDropItem(item.id, 1)}
                                  title={`Drop 1 ${item.name} (${unitWt.toFixed(1)} lb)`}
                                  className="min-h-[38px] px-2.5 rounded text-xs font-medium bg-[#1a1e28] text-[#cbd0da] border border-[#2f3545] hover:border-[#fb923c] hover:text-[#fdba74]"
                                >
                                  Drop 1
                                </button>
                                <button
                                  type="button"
                                  onClick={() => onDropItem(item.id, item.quantity)}
                                  title={`Drop all ${item.quantity} ${item.name} (${stackWt.toFixed(1)} lb)`}
                                  aria-label={`Drop all ${item.name}`}
                                  className="min-w-[38px] min-h-[38px] rounded bg-[#1a1e28] text-[#8f96a3] border border-[#2f3545] hover:border-[#ef4444] hover:text-[#fca5a5] flex items-center justify-center"
                                >
                                  <Trash2 className="w-3.5 h-3.5" />
                                </button>
                              </>
                            ) : (
                              <button
                                type="button"
                                onClick={() => onDropItem(item.id, 1)}
                                title={`Drop ${item.name} (${unitWt.toFixed(1)} lb)`}
                                className="min-h-[38px] px-2.5 rounded text-xs font-medium bg-[#1a1e28] text-[#9aa2b1] border border-[#2f3545] hover:border-[#ef4444] hover:text-[#fca5a5]"
                              >
                                Drop
                              </button>
                            )
                          )}
                        </div>
                      </div>
                    );
                  })}
                </div>
                );
              })()}
            </div>
          </div>
        )}

        {tab === 'skills' && (() => {
          const inspectedSkill = inspectedSkillId
            ? SKILLS.find((s) => s.id === inspectedSkillId) ?? null
            : null;
          const inspectedVal = inspectedSkill ? (player.skills[inspectedSkill.id] ?? 0) : 0;
          const inspectedRank = inspectedSkill ? getSkillRankInfo(inspectedVal) : null;

          return (
            <div className="p-4 sm:p-5 overflow-y-auto space-y-3.5 relative">
              {/* Top Bar showing currently tracked skill and quick resume */}
              <div className="bg-[#11141c] border border-[#2a3040] rounded-lg px-3.5 py-2.5 flex flex-wrap items-center justify-between gap-3">
                <div className="flex items-center gap-2.5">
                  <div className="w-7 h-7 rounded bg-[var(--ui-accent,#c89b3c)]/15 border border-[var(--ui-accent,#c89b3c)]/30 flex items-center justify-center">
                    <Pin className="w-3.5 h-3.5 text-[var(--ui-accent,#c89b3c)]" />
                  </div>
                  <div className="flex items-baseline gap-2">
                    <span className="text-xs text-[#8f96a3]">Tracked:</span>
                    <span className="text-sm font-bold text-[#f5e6c4]">
                      {SKILLS.find((s) => s.id === trackedSkill)?.name ?? 'Swordsmanship'}
                    </span>
                  </div>
                </div>
                <button
                  type="button"
                  onClick={onClose}
                  className="px-3 py-1.5 rounded-md text-xs font-semibold bg-[var(--ui-accent,#c89b3c)] text-[#111317] hover:brightness-110 transition-all"
                >
                  Resume
                </button>
              </div>

              <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
                {SKILLS.map((sk) => {
                  const val = player.skills[sk.id] ?? 0;
                  const isMaxed = val >= 100;
                  const xpProgress = isMaxed ? 1 : Math.max(0, Math.min(1, player.skillXp[sk.id] ?? 0));
                  const xpPct = isMaxed ? 100 : Math.round(xpProgress * 100);
                  const nextTarget = isMaxed ? 100 : Number((val + 0.5).toFixed(1));
                  const rankInfo = getSkillRankInfo(val);
                  const title = rankInfo.current.title;
                  const Icon = SKILL_ICONS[sk.id] ?? SKILL_ICONS.swordsmanship;
                  const isTracked = trackedSkill === sk.id;

                  return (
                    <div
                      key={sk.id}
                      className={`bg-[#111317] border rounded-lg p-3.5 space-y-2.5 transition-all ${
                        isTracked
                          ? 'border-[var(--ui-accent,#c89b3c)] shadow-md bg-[#141822]'
                          : 'border-[#252a34] hover:border-[#384052]'
                      }`}
                    >
                      {/* Clean Skill Header */}
                      <div className="flex items-start justify-between gap-2">
                        <div className="flex items-center gap-2.5 min-w-0">
                          <div className="w-8 h-8 rounded bg-[#181c25] border border-[#2b3342] flex items-center justify-center shrink-0">
                            <Icon className="w-4 h-4 text-[var(--ui-accent,#c89b3c)]" />
                          </div>
                          <div className="min-w-0">
                            <div className="text-sm font-bold text-[#f5e6c4] truncate">
                              {sk.name}
                            </div>
                            <div className="text-[11px] text-[#8f96a3] truncate">
                              {sk.category} · <span className="text-[#cbd0da]">{title}</span>
                            </div>
                          </div>
                        </div>

                        <div className="text-right shrink-0">
                          <span className="text-sm font-mono-num font-bold text-[var(--ui-accent,#c89b3c)]">
                            {val.toFixed(1)}
                          </span>
                          <span className="text-[11px] font-mono-num text-[#6f7787]"> / 100</span>
                        </div>
                      </div>

                      {/* Next-Step XP Progress Bar */}
                      <div className="space-y-1">
                        <div className="flex justify-between items-center text-[11px] font-mono-num">
                          <span className="text-[#9aa0ac] flex items-center gap-1">
                            <TrendingUp className="w-3 h-3 text-[var(--ui-accent,#c89b3c)]" />
                            <span>{isMaxed ? 'Grandmaster' : `Next ${nextTarget.toFixed(1)}`}</span>
                          </span>
                          <span className="text-[var(--ui-accent,#c89b3c)] font-semibold">
                            {isMaxed ? 'MAX' : `${xpPct}%`}
                          </span>
                        </div>
                        <div className="h-2 w-full bg-[#181c25] rounded-full overflow-hidden border border-[#272d3b]">
                          <div
                            className="h-full bg-[var(--ui-accent,#c89b3c)] transition-all duration-300 rounded-full"
                            style={{
                              width: `${xpPct}%`,
                              boxShadow: xpPct > 0 ? '0 0 8px var(--ui-accent-glow)' : 'none',
                            }}
                          />
                        </div>
                      </div>

                      {/* Intentional Actions Row */}
                      <div className="flex items-center justify-between gap-2 pt-1">
                        <button
                          type="button"
                          onClick={() => setInspectedSkillId(sk.id)}
                          aria-label={`${sk.name} details`}
                          className="min-h-[32px] px-2.5 py-1 rounded text-[11px] font-medium bg-[#171b24] border border-[#2b3242] text-[#cbd0da] hover:text-[#f5e6c4] hover:border-[var(--ui-accent,#c89b3c)] flex items-center gap-1.5 transition-colors"
                        >
                          <Info className="w-3 h-3 text-[var(--ui-accent,#c89b3c)]" />
                          <span>Details</span>
                        </button>

                        <div className="flex items-center gap-1.5">
                          {sk.id === 'magery' && (
                            <button
                              type="button"
                              onClick={() => setTab('spells')}
                              className="min-h-[32px] px-2.5 py-1 rounded text-[11px] font-medium bg-[#231b38] border border-[#7c3aed]/60 text-[#d8b4fe] hover:text-white hover:border-[#a855f7] transition-colors whitespace-nowrap"
                            >
                              Grimoire
                            </button>
                          )}
                          {onSelectTrackedSkill && (
                            <>
                              <button
                                type="button"
                                onClick={(e) => {
                                  (e.currentTarget as HTMLElement)?.blur();
                                  onSelectTrackedSkill(sk.id);
                                }}
                                className={`min-h-[32px] px-2.5 py-1 rounded text-[11px] font-semibold flex items-center gap-1 transition-all ${
                                  isTracked
                                    ? 'bg-[var(--ui-accent,#c89b3c)] text-[#111317] font-bold'
                                    : 'bg-[#1a1f2a] border border-[#333a4a] text-[#9aa0ac] hover:text-[#f5e6c4] hover:border-[var(--ui-accent,#c89b3c)]'
                                }`}
                              >
                                <Pin className="w-3 h-3" />
                                <span>{isTracked ? 'Tracked' : 'Track'}</span>
                              </button>
                              {!isTracked && (
                                <button
                                  type="button"
                                  onClick={(e) => {
                                    (e.currentTarget as HTMLElement)?.blur();
                                    onSelectTrackedSkill(sk.id);
                                    onClose();
                                  }}
                                  className="min-h-[32px] px-2.5 py-1 rounded text-[11px] font-semibold bg-[#202634] border border-[#354054] text-[#93c5fd] hover:text-white hover:border-[#60a5fa] transition-colors whitespace-nowrap"
                                >
                                  Track &amp; Play
                                </button>
                              )}
                            </>
                          )}
                        </div>
                      </div>
                    </div>
                  );
                })}
              </div>

              {/* Intentional Skill Details Modal */}
              {inspectedSkill && inspectedRank && (() => {
                const DetailIcon = SKILL_ICONS[inspectedSkill.id] ?? SKILL_ICONS.swordsmanship;
                const detailMastery = getSkillMasterySummary(inspectedSkill.id, inspectedVal);
                const detailTracked = trackedSkill === inspectedSkill.id;
                return (
                  <div
                    className="fixed inset-0 z-50 bg-black/70 flex items-end sm:items-center justify-center p-0 sm:p-4"
                    onClick={(e) => {
                      if (e.target === e.currentTarget) setInspectedSkillId(null);
                    }}
                  >
                    <div className="w-full max-w-md bg-[#161a23] border border-[#3a4254] rounded-t-2xl sm:rounded-lg shadow-2xl p-4 sm:p-5 space-y-4">
                      <div className="flex items-start justify-between gap-3">
                        <div className="flex items-center gap-3 min-w-0">
                          <div className="w-10 h-10 rounded-md bg-[#1c212c] border border-[#323b4d] flex items-center justify-center shrink-0">
                            <DetailIcon className="w-5 h-5 text-[var(--ui-accent,#c89b3c)]" />
                          </div>
                          <div className="min-w-0">
                            <h3 className="text-base font-bold text-[#f5e6c4] truncate">
                              {inspectedSkill.name}
                            </h3>
                            <div className="text-xs text-[#9aa0ac] font-mono-num">
                              {inspectedSkill.category} · Lv {inspectedVal.toFixed(1)} · {inspectedRank.current.title}
                            </div>
                          </div>
                        </div>
                        <button
                          type="button"
                          onClick={() => setInspectedSkillId(null)}
                          aria-label="Close skill details"
                          className="min-w-[36px] min-h-[36px] flex items-center justify-center rounded hover:bg-[#252a34] text-[#a6acb8] hover:text-white"
                        >
                          <X className="w-4 h-4" />
                        </button>
                      </div>

                      <div className="space-y-2.5 text-xs">
                        <p className="text-[#cbd0da] leading-relaxed">
                          {inspectedSkill.description}
                        </p>

                        <div className="bg-[#101319] border border-[#252b38] rounded-md p-3 space-y-1">
                          <div className="text-[11px] font-semibold text-[#c89b3c]">Current Bonuses</div>
                          <div className="font-mono-num text-[#e7e5e0] leading-snug">{detailMastery}</div>
                        </div>

                        <div className="bg-[#101319] border border-[#252b38] rounded-md p-3 space-y-1.5">
                          <div className="flex items-center justify-between text-[11px]">
                            <span className="font-semibold text-[#c89b3c]">Rank Milestones</span>
                            {inspectedRank.next && (
                              <span className="text-[#8f96a3] font-mono-num">
                                Next: {inspectedRank.next.title} ({inspectedRank.next.min})
                              </span>
                            )}
                          </div>
                          <div className="grid grid-cols-2 gap-1.5 pt-0.5">
                            {SKILL_RANK_TIERS.map((tier) => {
                              const unlocked = inspectedVal >= tier.min;
                              return (
                                <div
                                  key={tier.title}
                                  className={`px-2 py-1.5 rounded border text-[11px] ${
                                    unlocked
                                      ? 'bg-[#171c26] border-[#3a4254] text-[#f5e6c4]'
                                      : 'bg-[#0d0f14] border-[#1f2430] text-[#6d7585]'
                                  }`}
                                >
                                  <div className="flex items-center justify-between font-mono-num">
                                    <span className="font-sans font-semibold">{tier.title}</span>
                                    <span>{tier.min}</span>
                                  </div>
                                  <div className="text-[10px] truncate opacity-80">{tier.perkHint}</div>
                                </div>
                              );
                            })}
                          </div>
                        </div>
                      </div>

                      <div className="flex items-center justify-end gap-2 pt-2 border-t border-[#252a34]">
                        {onSelectTrackedSkill && (
                          <button
                            type="button"
                            onClick={() => {
                              onSelectTrackedSkill(inspectedSkill.id);
                              setInspectedSkillId(null);
                            }}
                            className={`min-h-[38px] px-3.5 py-1.5 rounded text-xs font-semibold flex items-center gap-1.5 ${
                              detailTracked
                                ? 'bg-[#202634] text-[#cbd0da] border border-[#354054]'
                                : 'bg-[var(--ui-accent,#c89b3c)] text-[#111317]'
                            }`}
                          >
                            <Pin className="w-3.5 h-3.5" />
                            <span>{detailTracked ? 'Currently Tracked' : 'Track Skill'}</span>
                          </button>
                        )}
                        <button
                          type="button"
                          onClick={() => setInspectedSkillId(null)}
                          className="min-h-[38px] px-3.5 py-1.5 rounded text-xs font-medium bg-[#1d222c] border border-[#343a48] text-[#e7e5e0] hover:bg-[#262c39]"
                        >
                          Close
                        </button>
                      </div>
                    </div>
                  </div>
                );
              })()}
            </div>
          );
        })()}

        {tab === 'quests' && (() => {
          const knownRumorSet = new Set(player.knownRumors ?? STARTER_RUMOR_IDS);
          const learnedRumors = RUMOR_ENTRIES.filter((r) => knownRumorSet.has(r.id));
          const knownChronicleSet = new Set(player.knownChronicles ?? []);
          const unlockedChronicles = WORLD_CHRONICLE_ENTRIES.filter((c) => knownChronicleSet.has(c.id));
          const acquiredQuests = quests.filter((q) => q.stage > 0);
          const metNpcSet = new Set(player.metNpcs ?? []);
          const hasMetAnyHealer = Array.from(metNpcSet).some((id) => id.startsWith('npc_healer'));
          const discoveredRealmSet = new Set<BiomeId>(
            player.discoveredRealms && player.discoveredRealms.length > 0
              ? player.discoveredRealms
              : ['valenford']
          );
          const knownContacts = NPC_DIRECTORY.filter((entry) =>
            entry.id === 'healers_frontier' ? hasMetAnyHealer : metNpcSet.has(entry.id)
          );
          const filteredContacts = knownContacts.filter((entry) => {
            if (realmPeopleFilter === 'valenford') return entry.zoneId === 'valenford';
            if (realmPeopleFilter === 'frontier') return entry.zoneId !== 'valenford';
            return true;
          });
          const discoveredRealmsList = REALM_LORE_ENTRIES.filter((realm) =>
            discoveredRealmSet.has(realm.id)
          );

          return (
            <div className="p-4 sm:p-5 overflow-y-auto space-y-4">
              {/* Sub-navigation bar */}
              <div className="flex flex-wrap items-center justify-between gap-2 pb-2 border-b border-[#252a34]">
                <div className="grid grid-cols-2 sm:flex sm:flex-wrap items-center gap-1 bg-[#111317] p-1 rounded border border-[#252a34] w-full sm:w-auto">
                  {(
                    [
                      {
                        id: 'quests',
                        label: acquiredQuests.length > 0 ? `Quests (${acquiredQuests.length})` : 'Quests',
                        Icon: ScrollText,
                      },
                      {
                        id: 'contracts',
                        label: `Bounties (${(player.contracts ?? []).filter((c) => !c.claimed).length})`,
                        Icon: Trophy,
                      },
                      {
                        id: 'fishing',
                        label: `Angler's Log (${Object.keys(player.fishingStats?.species ?? {}).length}/${FISHING_COMPENDIUM_SPECIES.length})`,
                        Icon: Fish,
                      },
                      {
                        id: 'chronicle',
                        label:
                          unlockedChronicles.length > 0
                            ? `Chronicle (${unlockedChronicles.length})`
                            : 'Chronicle',
                        Icon: Feather,
                      },
                      {
                        id: 'rumors',
                        label: learnedRumors.length > 0 ? `Rumors (${learnedRumors.length})` : 'Rumors',
                        Icon: Sparkles,
                      },
                      { id: 'people', label: 'People & Realms', Icon: Users },
                      { id: 'guide', label: 'Field Guide', Icon: BookOpen },
                    ] as const
                  ).map((sub) => {
                    const SubIcon = sub.Icon;
                    return (
                      <button
                        key={sub.id}
                        type="button"
                        onClick={() => setJournalView(sub.id)}
                        className={`min-h-[36px] sm:min-h-0 px-2.5 py-1.5 rounded text-xs font-medium flex items-center justify-center gap-1.5 whitespace-nowrap transition-colors ${
                          journalView === sub.id
                            ? 'bg-[#c89b3c] text-[#111317]'
                            : 'text-[#9aa0ac] hover:text-white'
                        }`}
                      >
                        <SubIcon className="w-3.5 h-3.5 shrink-0" />
                        <span>{sub.label}</span>
                      </button>
                    );
                  })}
                </div>
              </div>

              {journalView === 'quests' && (
                <div className="space-y-3">
                  {acquiredQuests.length === 0 ? (
                    <div className="bg-[#111317] border border-dashed border-[#2a3140] rounded-md p-6 text-center space-y-1.5">
                      <div className="text-sm font-semibold text-[#f5e6c4]">
                        No Active Quests Yet
                      </div>
                      <p className="text-xs text-[#8f96a3] max-w-md mx-auto leading-relaxed">
                        Your contract ledger is blank. Step into Valenford Square, speak with townsfolk and guild masters, or explore the frontier to uncover work and mysteries.
                      </p>
                    </div>
                  ) : (
                    acquiredQuests.map((q) => {
                      const done = q.stage === 99;
                      const active = q.stage > 0 && q.stage < 99;
                      const locHint = QUEST_LOCATION_HINTS[q.id];
                      const questRumors = locHint
                        ? RUMOR_ENTRIES.filter(
                            (r) => locHint.relatedRumors.includes(r.id) && knownRumorSet.has(r.id)
                          )
                        : [];
                      return (
                        <div
                          key={q.id}
                          className="bg-[#111317] border border-[#252a34] rounded-md p-4 space-y-2"
                        >
                          <div className="flex items-center justify-between gap-2">
                            <h3 className="text-sm font-bold text-[#f5e6c4]">{q.title}</h3>
                            <span
                              className={`text-xs font-semibold shrink-0 ${
                                done ? 'text-[#10b981]' : active ? 'text-[#c89b3c]' : 'text-[#7c8391]'
                              }`}
                            >
                              {done ? 'Completed' : 'Active'}
                            </span>
                          </div>
                          <p className="text-xs text-[#9aa0ac]">
                            Patron: <span className="text-[#e7e5e0] font-medium">{q.giver}</span>
                            {locHint ? ` · ${locHint.patronLocation}` : ''}
                          </p>
                          <p className="text-xs text-[#b4bac4] leading-relaxed">{q.summary}</p>
                          <div className="text-xs text-[#e7e5e0] pt-1 border-t border-[#1e232e]">
                            <span className="text-[#c89b3c] font-semibold">Objective:</span>{' '}
                            {q.objectives[q.stage] || q.objectives[99]}
                          </div>
                          {!done && locHint && (
                            <div className="text-[11px] text-[#93c5fd] flex items-start gap-1.5">
                              <Compass className="w-3.5 h-3.5 mt-0.5 shrink-0" />
                              <span>{locHint.destinationHint}</span>
                            </div>
                          )}
                          {questRumors.length > 0 && (
                            <div className="mt-1.5 pt-2 border-t border-[#1d222c] space-y-1">
                              {questRumors.map((qr) => (
                                <div key={qr.id} className="text-[11px] text-[#fbbf24]">
                                  <span className="font-semibold">Whisper — {qr.title}:</span>{' '}
                                  <span className="text-[#cbd0da]">{qr.text}</span>
                                </div>
                              ))}
                            </div>
                          )}
                          {q.branch && (
                            <div className="text-xs text-[#34d399] pt-0.5">
                              Outcome Path: {q.branch.replace(/_/g, ' ')}
                            </div>
                          )}
                        </div>
                      );
                    })
                  )}
                </div>
              )}

              {journalView === 'chronicle' && (() => {
                const originBlurb = getOriginStoryBlurb(player.appearance);
                return (
                  <div className="space-y-4">
                    {/* Personal Origin Chronicle */}
                    <div className="bg-[#111317] border border-[#2e3544] rounded-md p-4 space-y-2.5">
                      <div className="flex flex-wrap items-center justify-between gap-2">
                        <div>
                          <div className="text-[11px] font-semibold text-[#c89b3c]">
                            Your Personal Prelude · {originBlurb.origin}
                          </div>
                          <h3 className="text-sm font-bold text-[#f5e6c4]">
                            {player.appearance.name} — {originBlurb.hookTitle}
                          </h3>
                        </div>
                        {onOpenStoryIntro && (
                          <button
                            type="button"
                            onClick={onOpenStoryIntro}
                            className="min-h-[34px] px-3 py-1 rounded border border-[#343a48] bg-[#1a1e28] text-xs font-medium text-[#f5e6c4] hover:border-[#c89b3c] shrink-0"
                          >
                            Read Arrival Tale
                          </button>
                        )}
                      </div>
                      <p className="text-xs text-[#e2dfd8] leading-relaxed">
                        {originBlurb.arrivalReason}
                      </p>
                      <div className="text-[11px] text-[#93c5fd] flex items-start gap-1.5 pt-1 border-t border-[#1e232e]">
                        <Compass className="w-3.5 h-3.5 mt-0.5 shrink-0" />
                        <span>{originBlurb.firstLead}</span>
                      </div>
                    </div>

                    {/* Hall of Deeds & Elite Quarry (D5) */}
                    {(() => {
                      const defeatedSet = new Set(player.defeatedElites ?? []);
                      return (
                        <div className="bg-[#111317] border border-[#2e3544] rounded-md p-4 space-y-2.5">
                          <div className="flex items-center justify-between gap-2">
                            <div className="flex items-center gap-2">
                              <Trophy className="w-4 h-4 text-[#fbbf24]" />
                              <h3 className="text-xs font-semibold uppercase tracking-wider text-[#c89b3c]">
                                Hall of Deeds · Regional Elite Quarry ({defeatedSet.size}/{ELITE_QUARRY_DEFS.length})
                              </h3>
                            </div>
                            <span className="text-[11px] text-[#8f96a3]">
                              Named apex monsters across all 6 realms
                            </span>
                          </div>
                          <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
                            {ELITE_QUARRY_DEFS.map((eq) => {
                              const slain = defeatedSet.has(eq.id);
                              return (
                                <div
                                  key={eq.id}
                                  className={`rounded border px-3 py-2 flex items-start justify-between gap-2 ${
                                    slain
                                      ? 'bg-[#171b14] border-[#84cc16]/50'
                                      : 'bg-[#0e1015] border-[#232834]'
                                  }`}
                                >
                                  <div className="min-w-0">
                                    <div className="flex items-center gap-1.5">
                                      <span className="text-xs font-bold text-[#fbbf24]">♛</span>
                                      <span className="text-xs font-bold text-[#f5e6c4] truncate">
                                        {eq.name}
                                      </span>
                                    </div>
                                    <div className="text-[11px] text-[#c89b3c] truncate">
                                      {eq.title} · {BIOME_META[eq.zoneId]?.shortName ?? eq.zoneId}
                                    </div>
                                    <div className="text-[10px] text-[#8f96a3] mt-0.5">
                                      {eq.locationHint}
                                    </div>
                                  </div>
                                  <span
                                    className={`px-2 py-0.5 rounded text-[10px] font-semibold shrink-0 ${
                                      slain
                                        ? 'bg-[#166534]/40 text-[#4ade80] border border-[#22c55e]/40'
                                        : 'bg-[#1b1f2a] text-[#7c8391] border border-[#2b3140]'
                                    }`}
                                  >
                                    {slain ? 'Vanquished' : 'Unclaimed'}
                                  </span>
                                </div>
                              );
                            })}
                          </div>
                        </div>
                      );
                    })()}

                    {/* Valley History & Story Chapters (Organically Recorded) */}
                    <div className="space-y-2.5">
                      <h3 className="text-xs font-semibold uppercase tracking-wider text-[#c89b3c]">
                        Recorded Valley Chronicle ({unlockedChronicles.length})
                      </h3>
                      {unlockedChronicles.length === 0 ? (
                        <div className="bg-[#111317] border border-dashed border-[#2a3140] rounded-md p-5 text-center space-y-1.5">
                          <div className="text-xs font-semibold text-[#f5e6c4]">
                            Chronicle Pages Unwritten
                          </div>
                          <p className="text-xs text-[#8f96a3] max-w-md mx-auto leading-relaxed">
                            No historical chapters have been uncovered yet. Speak with Herald Rowan, Chronicler Orin, guild masters, and frontier watchers—or explore ancient sites—to record the valley&apos;s history.
                          </p>
                        </div>
                      ) : (
                        <div className="space-y-2.5">
                          {unlockedChronicles.map((entry) => (
                            <div
                              key={entry.id}
                              className="bg-[#111317] border border-[#252a34] rounded-md p-4 space-y-2"
                            >
                              <div className="flex flex-wrap items-baseline justify-between gap-2">
                                <h4 className="text-sm font-bold text-[#f5e6c4]">
                                  {entry.chapter}: {entry.title}
                                </h4>
                                <span className="text-[11px] text-[#9aa0ac] shrink-0">
                                  {entry.era}
                                </span>
                              </div>
                              <p className="text-[11px] font-medium text-[#c89b3c]">
                                {entry.excerpt}
                              </p>
                              <div className="space-y-1.5 pt-1 border-t border-[#1e232e]">
                                {entry.paragraphs.map((p, i) => (
                                  <p key={i} className="text-xs text-[#cbd0da] leading-relaxed">
                                    {p}
                                  </p>
                                ))}
                              </div>
                            </div>
                          ))}
                        </div>
                      )}
                    </div>
                  </div>
                );
              })()}

              {journalView === 'rumors' && (
                <div className="space-y-4">
                  <div className="space-y-2.5">
                    <h3 className="text-xs font-semibold uppercase tracking-wider text-[#c89b3c]">
                      Heard Whispers &amp; Leads ({learnedRumors.length})
                    </h3>
                    {learnedRumors.length === 0 ? (
                      <div className="bg-[#111317] border border-dashed border-[#2a3140] rounded-md p-6 text-center space-y-1.5">
                        <div className="text-sm font-semibold text-[#f5e6c4]">
                          No Whispers Heard Yet
                        </div>
                        <p className="text-xs text-[#8f96a3] max-w-md mx-auto leading-relaxed">
                          Hearsay and frontier leads are recorded only when someone shares them with you. Speak with heralds, merchants, scholars, and watch-scouts to gather rumors.
                        </p>
                      </div>
                    ) : (
                      <div className="grid grid-cols-1 md:grid-cols-2 gap-2.5">
                        {learnedRumors.map((r) => (
                          <div
                            key={r.id}
                            className="bg-[#111317] border border-[#2a3140] rounded-md p-3.5 space-y-1.5"
                          >
                            <div className="flex items-center justify-between gap-2">
                              <span className="text-xs font-bold text-[#f5e6c4]">{r.title}</span>
                              <span className="text-[10px] font-medium text-[#fbbf24] shrink-0">
                                {r.category}
                              </span>
                            </div>
                            <p className="text-xs text-[#cbd0da] leading-relaxed">{r.text}</p>
                            <div className="text-[10px] text-[#7f8796]">
                              Source: {r.sourceHint}
                            </div>
                          </div>
                        ))}
                      </div>
                    )}
                  </div>
                </div>
              )}

              {journalView === 'people' && (
                <div className="space-y-5">
                  {/* People & Services Directory (Only Met Contacts) */}
                  <div className="space-y-2.5">
                    <div className="flex flex-wrap items-center justify-between gap-2">
                      <h3 className="text-xs font-semibold uppercase tracking-wider text-[#c89b3c]">
                        Known Contacts &amp; Services ({knownContacts.length})
                      </h3>
                      <div className="flex flex-wrap items-center gap-1 bg-[#111317] p-0.5 rounded border border-[#252a34] text-[11px]">
                        {[
                          { id: 'all', label: 'All Realms' },
                          { id: 'valenford', label: 'Valenford' },
                          { id: 'frontier', label: 'Frontier' },
                        ].map((f) => (
                          <button
                            key={f.id}
                            type="button"
                            onClick={() => setRealmPeopleFilter(f.id)}
                            className={`px-2 py-1 rounded font-medium ${
                              realmPeopleFilter === f.id
                                ? 'bg-[#c89b3c] text-[#111317]'
                                : 'text-[#8f96a3] hover:text-white'
                            }`}
                          >
                            {f.label}
                          </button>
                        ))}
                      </div>
                    </div>

                    {filteredContacts.length === 0 ? (
                      <div className="bg-[#111317] border border-dashed border-[#2a3140] rounded-md p-5 text-center space-y-1">
                        <div className="text-xs font-semibold text-[#f5e6c4]">
                          {knownContacts.length === 0
                            ? 'No Contacts Met Yet'
                            : 'No Met Contacts in This Filter'}
                        </div>
                        <p className="text-xs text-[#8f96a3]">
                          Approach or speak with townsfolk, guild artisans, and frontier watchers to record their whereabouts and services.
                        </p>
                      </div>
                    ) : (
                      <div className="grid grid-cols-1 md:grid-cols-2 gap-2.5">
                        {filteredContacts.map((entry) => {
                          const hasAcquiredNpcQuest =
                            !!entry.questTitle &&
                            acquiredQuests.some((q) => q.title === entry.questTitle);
                          const visibleServices = entry.services.filter(
                            (s) => s !== 'Contract' || hasAcquiredNpcQuest
                          );
                          return (
                            <div
                              key={entry.id}
                              className="bg-[#111317] border border-[#252a34] rounded-md p-3.5 space-y-1"
                            >
                              <div className="flex items-center justify-between gap-2">
                                <span className="text-xs font-bold text-[#f5e6c4]">{entry.name}</span>
                                <span className="text-[10px] text-[#9aa0ac] shrink-0">{entry.role}</span>
                              </div>
                              <div className="text-[11px] text-[#93c5fd] flex items-start gap-1.5">
                                <MapPin className="w-3 h-3 mt-0.5 shrink-0" />
                                <span>{entry.location}</span>
                              </div>
                              {(visibleServices.length > 0 || hasAcquiredNpcQuest) && (
                                <div className="text-[11px] text-[#fbbf24]">
                                  {visibleServices.join(' · ')}
                                  {hasAcquiredNpcQuest
                                    ? `${visibleServices.length > 0 ? ' · ' : ''}Quest: ${entry.questTitle}`
                                    : ''}
                                </div>
                              )}
                              <p className="text-[11px] text-[#8f96a3] leading-snug">{entry.notes}</p>
                            </div>
                          );
                        })}
                      </div>
                    )}
                  </div>

                  {/* Discovered Realms Gazetteer */}
                  <div className="space-y-2.5 pt-3 border-t border-[#252a34]">
                    <h3 className="text-xs font-semibold uppercase tracking-wider text-[#c89b3c]">
                      Gazetteer of Discovered Realms ({discoveredRealmsList.length})
                    </h3>
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-2.5">
                      {discoveredRealmsList.map((realm) => {
                        const zoneData = zones?.[realm.id];
                        const discoveredSites: string[] = [];
                        if (zoneData) {
                          for (const lm of zoneData.landmarks) {
                            if (lm.discovered) {
                              discoveredSites.push(`${lm.name}${lm.isSecret ? ' (Secret)' : ''}`);
                            }
                          }
                          for (const b of zoneData.buildings) {
                            if (
                              b.discovered &&
                              !discoveredSites.some((s) => s.startsWith(b.name))
                            ) {
                              discoveredSites.push(`${b.name}${b.isSecret ? ' (Secret)' : ''}`);
                            }
                          }
                        }
                        return (
                          <div
                            key={realm.id}
                            className="bg-[#111317] border border-[#252a34] rounded-md p-3.5 space-y-1.5"
                          >
                            <div className="flex items-center justify-between gap-2">
                              <span className="text-xs font-bold text-[#f5e6c4]">{realm.name}</span>
                              <span className="text-[10px] text-[#c89b3c] font-medium shrink-0">
                                {realm.danger}
                              </span>
                            </div>
                            <p className="text-[11px] text-[#cbd0da] leading-snug">{realm.description}</p>
                            <div className="text-[11px] text-[#93c5fd]">
                              <span className="font-semibold">Roads:</span> {realm.routes.join(' · ')}
                            </div>
                            <div className="text-[11px] text-[#34d399]">
                              <span className="font-semibold">Resources:</span> {realm.resources.join(' · ')}
                            </div>
                            <div className="text-[11px] text-[#9aa0ac]">
                              <span className="font-semibold text-[#cbd0da]">Discovered Sites:</span>{' '}
                              {discoveredSites.length > 0
                                ? discoveredSites.join(' · ')
                                : 'None charted yet — explore further to map sites.'}
                            </div>
                          </div>
                        );
                      })}
                    </div>
                  </div>
                </div>
              )}

              {journalView === 'contracts' && (() => {
                const contracts = player.contracts ?? [];
                return (
                  <div className="space-y-3">
                    <div className="flex flex-wrap items-center justify-between gap-2">
                      <div>
                        <h3 className="text-xs font-semibold uppercase tracking-wider text-[#c89b3c]">
                          Valenford Guild Bounty Contracts
                        </h3>
                        <p className="text-[11px] text-[#8f96a3]">
                          Complete regional hunting, fishing, and crafting orders for Gold, Fame, Reputation, and skill training.
                        </p>
                      </div>
                      {onRefreshContracts && (
                        <button
                          type="button"
                          onClick={onRefreshContracts}
                          className="min-h-[34px] px-3 rounded border border-[#3a4254] bg-[#1a1f2b] text-xs font-semibold text-[#f5e6c4] hover:border-[#c89b3c] flex items-center gap-1.5"
                        >
                          <RefreshCw className="w-3 h-3" />
                          <span>Rotate Board</span>
                        </button>
                      )}
                    </div>

                    {contracts.length === 0 ? (
                      <div className="bg-[#111317] border border-dashed border-[#2a3140] rounded-md p-6 text-center text-xs text-[#8f96a3]">
                        Visit Valenford Square&apos;s Bounty Board or click Rotate Board above to post fresh contracts.
                      </div>
                    ) : (
                      <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
                        {contracts.map((c) => {
                          const pct = Math.min(100, Math.round((c.progress / Math.max(1, c.goal)) * 100));
                          return (
                            <div
                              key={c.id}
                              className={`rounded-md border p-3.5 flex flex-col justify-between gap-3 ${
                                c.claimed
                                  ? 'bg-[#0e1211] border-[#1f3b31] opacity-75'
                                  : c.completed
                                  ? 'bg-[#141c19] border-[#10b981]'
                                  : 'bg-[#111317] border-[#252a34]'
                              }`}
                            >
                              <div className="space-y-1.5">
                                <div className="flex items-center justify-between gap-2">
                                  <span className="text-[10px] uppercase tracking-wider font-semibold text-[#c89b3c]">
                                    {c.kind}
                                  </span>
                                  <span className="text-[11px] font-mono-num text-[#cbd0da]">
                                    {c.progress}/{c.goal}
                                  </span>
                                </div>
                                <div className="text-sm font-bold text-[#f5e6c4]">{c.title}</div>
                                <div className="text-xs text-[#9aa0ac]">{c.targetLabel}</div>
                                <div className="h-1.5 bg-[#1b202a] rounded overflow-hidden">
                                  <div
                                    className={`h-full ${c.completed ? 'bg-[#10b981]' : 'bg-[#c89b3c]'}`}
                                    style={{ width: `${pct}%` }}
                                  />
                                </div>
                              </div>

                              <div className="space-y-2 pt-2 border-t border-[#1e2430]">
                                <div className="text-[11px] font-mono-num text-[#cbd0da]">
                                  +{c.rewardGold}g · +{c.rewardFame} Fame · +{c.rewardRep} Rep · +{c.rewardXp} {getSkillDisplayName(c.rewardSkill)}
                                </div>
                                <button
                                  type="button"
                                  disabled={!c.completed || c.claimed || !onClaimContract}
                                  onClick={() => onClaimContract?.(c.id)}
                                  className={`w-full min-h-[34px] rounded text-xs font-semibold ${
                                    c.claimed
                                      ? 'bg-[#1a2822] text-[#34d399] cursor-default'
                                      : c.completed
                                      ? 'bg-[#10b981] text-[#091511] hover:brightness-110'
                                      : 'bg-[#1b1f29] text-[#5c6370] cursor-not-allowed'
                                  }`}
                                >
                                  {c.claimed ? 'Claimed' : c.completed ? 'Claim Reward' : 'In Progress'}
                                </button>
                              </div>
                            </div>
                          );
                        })}
                      </div>
                    )}
                  </div>
                );
              })()}

              {journalView === 'fishing' && (() => {
                const fStats = player.fishingStats ?? createInitialFishingStats();
                const discoveredSpeciesCount = Object.keys(fStats.species).length;
                return (
                  <div className="space-y-4">
                    {/* Summary Banner */}
                    <div className="bg-[#111317] border border-[#252a34] rounded-md p-3.5 grid grid-cols-2 sm:grid-cols-4 gap-3 text-center font-mono-num">
                      <div>
                        <div className="text-[10px] text-[#8f96a3]">Species Caught</div>
                        <div className="text-sm font-bold text-[#38bdf8]">
                          {discoveredSpeciesCount} / {FISHING_COMPENDIUM_SPECIES.length}
                        </div>
                      </div>
                      <div>
                        <div className="text-[10px] text-[#8f96a3]">Total Catch</div>
                        <div className="text-sm font-bold text-[#f5e6c4]">{fStats.totalCaught}</div>
                      </div>
                      <div>
                        <div className="text-[10px] text-[#8f96a3]">Sunken Coffers</div>
                        <div className="text-sm font-bold text-[#fbbf24]">{fStats.coffersOpened}</div>
                      </div>
                      <div>
                        <div className="text-[10px] text-[#8f96a3]">Maps &amp; Leviathans</div>
                        <div className="text-sm font-bold text-[#34d399]">
                          {fStats.mapsFished} · {fStats.monstersHooked}
                        </div>
                      </div>
                    </div>

                    {/* Angler Milestones */}
                    <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-2.5">
                      {FISHING_MILESTONES.map((ms) => {
                        const unlocked = discoveredSpeciesCount >= ms.speciesGoal;
                        const claimed = (fStats.claimedMilestones ?? []).includes(ms.speciesGoal);
                        return (
                          <div
                            key={ms.speciesGoal}
                            className={`rounded-md border p-3 flex flex-col justify-between gap-2 ${
                              claimed
                                ? 'bg-[#0e1413] border-[#1f3d32] opacity-80'
                                : unlocked
                                ? 'bg-[#122029] border-[#38bdf8]'
                                : 'bg-[#111317] border-[#252a34]'
                            }`}
                          >
                            <div>
                              <div className="text-xs font-bold text-[#f5e6c4]">{ms.label}</div>
                              <div className="text-[11px] font-mono-num text-[#38bdf8]">
                                {ms.speciesGoal} Species
                              </div>
                              <div className="text-[10px] text-[#9aa0ac] mt-1">
                                +{ms.rewardGold}g · +{ms.rewardFame} Fame · {ms.rewardQty}x {getItemDisplayName(ms.rewardItem)}
                              </div>
                            </div>
                            <button
                              type="button"
                              disabled={!unlocked || claimed || !onClaimFishingMilestone}
                              onClick={() => onClaimFishingMilestone?.(ms.speciesGoal)}
                              className={`min-h-[32px] rounded text-[11px] font-semibold ${
                                claimed
                                  ? 'bg-[#1a2b24] text-[#34d399]'
                                  : unlocked
                                  ? 'bg-[#38bdf8] text-[#082f49] hover:brightness-110'
                                  : 'bg-[#1b1f29] text-[#5c6370] cursor-not-allowed'
                              }`}
                            >
                              {claimed ? 'Claimed' : unlocked ? 'Claim Trophy' : `${discoveredSpeciesCount}/${ms.speciesGoal}`}
                            </button>
                          </div>
                        );
                      })}
                    </div>

                    {/* Species Grid */}
                    <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 gap-2.5">
                      {FISHING_COMPENDIUM_SPECIES.map((sp) => {
                        const rec = fStats.species[sp.templateId];
                        return (
                          <div
                            key={sp.templateId}
                            className={`rounded-md border p-3 space-y-1 ${
                              rec ? 'bg-[#111317] border-[#2a3846]' : 'bg-[#0b0d11] border-[#1b2029] opacity-65'
                            }`}
                          >
                            <div className="flex items-center justify-between gap-2">
                              <span className="text-xs font-bold text-[#f5e6c4] truncate">
                                {rec ? sp.name : '??? Unknown Fish'}
                              </span>
                              <span className="text-[10px] font-mono-num text-[#38bdf8] shrink-0">
                                Tier {sp.tier}
                              </span>
                            </div>
                            <div className="text-[11px] text-[#8f96a3]">{sp.regions}</div>
                            <div className="text-[11px] font-mono-num text-[#cbd0da]">
                              {rec
                                ? `Caught: ${rec.count} · Record: ${rec.heaviestLb.toFixed(1)} lb`
                                : `Weight range: ${sp.minWeightLb}–${sp.maxWeightLb} lb`}
                            </div>
                          </div>
                        );
                      })}
                    </div>
                  </div>
                );
              })()}

              {journalView === 'guide' && (
                <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
                  {GAME_HANDBOOK_SECTIONS.map((sec) => (
                    <div
                      key={sec.id}
                      className="bg-[#111317] border border-[#252a34] rounded-md p-4 space-y-2"
                    >
                      <div>
                        <h3 className="text-xs font-bold text-[#f5e6c4]">{sec.title}</h3>
                        <p className="text-[11px] text-[#8f96a3] mt-0.5">{sec.summary}</p>
                      </div>
                      <div className="space-y-1.5 pt-1.5 border-t border-[#1e232e]">
                        {sec.bullets.map((b) => (
                          <div key={b.label} className="text-[11px] leading-snug">
                            <span className="font-semibold text-[#c89b3c]">{b.label}: </span>
                            <span className="text-[#cbd0da]">{b.detail}</span>
                          </div>
                        ))}
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          );
        })()}

        {tab === 'companions' && (() => {
          const ownedCompanions = player.companions ?? [];
          const activeComp = ownedCompanions.find((c) => c.active) ?? null;
          const tamingSkill = player.skills.taming ?? 0;

          // Build unified Bestiary entries covering every tameable species + any owned companions
          interface BestiaryEntry {
            key: string;
            kind: EnemyKind;
            spec?: CreatureTamingSpec;
            companion?: TamedCompanion;
            isBoss: boolean;
            encountered: boolean;
          }

          const specByKind = new Map<EnemyKind, CreatureTamingSpec>();
          for (const spec of TAMEABLE_CREATURE_SPECS) {
            specByKind.set(spec.kind, spec);
          }

          const encounteredSet = new Set<EnemyKind>([
            ...(player.encounteredCreatures ?? []),
            ...ownedCompanions.map((c) => c.kind),
          ]);

          const entries: BestiaryEntry[] = [];

          // 1. All owned companions first (active pet at the very top, then by upgrade/power)
          const sortedOwned = [...ownedCompanions].sort((a, b) => {
            if (a.active !== b.active) return a.active ? -1 : 1;
            const upDiff = (b.upgradeCount ?? 0) - (a.upgradeCount ?? 0);
            if (upDiff !== 0) return upDiff;
            return b.maxHp - a.maxHp;
          });

          for (const comp of sortedOwned) {
            entries.push({
              key: `tamed_${comp.id}`,
              kind: comp.kind,
              spec: specByKind.get(comp.kind),
              companion: comp,
              isBoss: !!comp.isBoss,
              encountered: true,
            });
          }

          const tamedKinds = new Set(ownedCompanions.map((c) => c.kind));
          const untamedSpecs = TAMEABLE_CREATURE_SPECS.filter((s) => !tamedKinds.has(s.kind)).sort(
            (a, b) => {
              const aEnc = encounteredSet.has(a.kind) ? 1 : 0;
              const bEnc = encounteredSet.has(b.kind) ? 1 : 0;
              return bEnc - aEnc;
            }
          );
          for (const spec of untamedSpecs) {
            entries.push({
              key: `wild_${spec.kind}`,
              kind: spec.kind,
              spec,
              isBoss: spec.kind === 'lich_lord',
              encountered: encounteredSet.has(spec.kind),
            });
          }

          const totalSpeciesCount = TAMEABLE_CREATURE_SPECS.length;
          const tamedSpeciesCount = TAMEABLE_CREATURE_SPECS.filter((s) => tamedKinds.has(s.kind)).length;
          const encounteredSpeciesCount = TAMEABLE_CREATURE_SPECS.filter((s) =>
            encounteredSet.has(s.kind)
          ).length;
          const encounteredUntamedCount = untamedSpecs.filter((s) => encounteredSet.has(s.kind)).length;

          const filteredEntries = entries.filter((entry) => {
            const spec = entry.spec;
            if (codexFilter === 'tamed') return !!entry.companion;
            if (codexFilter === 'untamed') return !entry.companion && entry.encountered;
            if (codexFilter === 'ready') {
              if (!entry.encountered) return false;
              if (!spec) return true;
              const tamingMet = tamingSkill >= spec.minTaming;
              const supMet = (spec.supplementalSkills ?? []).every(
                (s) => (player.skills[s.skill] ?? 0) >= s.min
              );
              return tamingMet && supMet;
            }
            if (codexFilter === 'special') {
              if (!entry.encountered || !spec) return false;
              return !!spec.requiredItem || (spec.supplementalSkills?.length ?? 0) > 0;
            }
            return true;
          });

          return (
            <div className="p-4 sm:p-5 overflow-y-auto space-y-4">
              {/* Bestiary Header */}
              <div className="bg-[#11141c] border border-[#2a3040] rounded-lg p-3.5 flex flex-wrap items-center justify-between gap-3">
                <div className="flex items-center gap-3">
                  <div className="w-9 h-9 rounded bg-[#10b981]/15 border border-[#10b981]/40 flex items-center justify-center shrink-0">
                    <PawPrint className="w-4 h-4 text-[#34d399]" />
                  </div>
                  <div>
                    <div className="text-sm font-bold text-[#f5e6c4]">
                      Creature Bestiary &amp; Companions
                    </div>
                    <div className="text-xs text-[#8f96a3] font-mono-num">
                      Encountered <span className="text-[#f5e6c4] font-semibold">{encounteredSpeciesCount}/{totalSpeciesCount}</span>
                      {' · '}Tamed <span className="text-[#34d399] font-semibold">{tamedSpeciesCount}/{totalSpeciesCount}</span>
                      {' · '}Taming <span className="text-[#34d399] font-semibold">{tamingSkill.toFixed(1)}</span>
                    </div>
                  </div>
                </div>
                <button
                  type="button"
                  onClick={onClose}
                  className="px-3 py-1.5 rounded text-xs font-semibold bg-[#c89b3c] text-[#111317] hover:brightness-110 whitespace-nowrap"
                >
                  Return to Game
                </button>
              </div>

              {/* Active Companion Quick Banner */}
              {activeComp ? (
                <div className="bg-[#101918] border border-[#10b981]/60 rounded-lg p-3.5 flex flex-wrap items-center justify-between gap-3">
                  <div className="flex items-center gap-3 min-w-0">
                    <div className="w-13 h-13 rounded bg-[#0c0e13] border border-[#1e3a32] flex items-center justify-center shrink-0">
                      <CreatureSpriteCanvas kind={activeComp.kind} isBoss={activeComp.isBoss} />
                    </div>
                    <div className="min-w-0">
                      <div className="flex items-center gap-2 flex-wrap">
                        <span className="text-xs uppercase tracking-wider font-semibold text-[#34d399]">
                          Active Pet · Lv.{activeComp.level ?? 1}
                        </span>
                        <span className="text-sm font-bold text-[#f5e6c4] truncate">
                          {activeComp.name}
                        </span>
                      </div>
                      <div className="text-xs text-[#a6acb8] font-mono-num mt-0.5">
                        HP {Math.ceil(activeComp.hp)}/{activeComp.maxHp} · ATK {activeComp.damage} · XP {Math.floor(activeComp.xp ?? 0)}/100 · {getCompanionPlayerBonuses(activeComp).summary}
                      </div>
                    </div>
                  </div>

                  <div className="flex flex-wrap items-center gap-1.5">
                    {onSetCompanionStance &&
                      (['assist', 'guard', 'passive'] as CompanionStance[]).map((st) => (
                        <button
                          key={st}
                          type="button"
                          onClick={() => onSetCompanionStance(activeComp.id, st)}
                          className={`px-2.5 py-1 rounded text-[11px] font-semibold capitalize whitespace-nowrap transition-colors ${
                            activeComp.stance === st
                              ? 'bg-[#c89b3c] text-[#111317]'
                              : 'bg-[#171b24] text-[#8f96a3] hover:text-white border border-[#282f3e]'
                          }`}
                        >
                          {st}
                        </button>
                      ))}
                    {onPetCompanion && (
                      <button
                        type="button"
                        onClick={() => onPetCompanion(activeComp.id)}
                        title="Pet or feed a treat to boost morale, vocalize, and restore HP"
                        className="px-2.5 py-1 rounded text-[11px] font-semibold bg-[#2a1822] border border-[#f472b6]/50 text-[#f9a8d4] hover:brightness-125 flex items-center gap-1 whitespace-nowrap"
                      >
                        <Heart className="w-3 h-3 fill-current" />
                        <span>Pet / Treat</span>
                      </button>
                    )}
                    {onHealCompanion && activeComp.hp < activeComp.maxHp && (
                      <button
                        type="button"
                        onClick={() => onHealCompanion(activeComp.id)}
                        className="px-2.5 py-1 rounded text-[11px] font-semibold bg-[#132620] border border-[#1e4739] text-[#34d399] hover:brightness-125 flex items-center gap-1 whitespace-nowrap"
                      >
                        <Heart className="w-3 h-3" />
                        <span>Tend</span>
                      </button>
                    )}
                    {onToggleCompanionActive && (
                      <button
                        type="button"
                        onClick={() => onToggleCompanionActive(activeComp.id)}
                        className="px-2.5 py-1 rounded text-[11px] font-semibold bg-[#222834] border border-[#3a4254] text-[#cbd0da] hover:text-white whitespace-nowrap"
                      >
                        Stable
                      </button>
                    )}
                  </div>
                </div>
              ) : ownedCompanions.length > 0 ? (
                <div className="bg-[#111317] border border-[#262c38] rounded-lg px-3.5 py-2.5 text-xs text-[#9aa1ae]">
                  All <span className="text-[#e7e5e0] font-semibold font-mono-num">{ownedCompanions.length}</span> tamed pets are stabled.
                </div>
              ) : (
                <div className="bg-[#111317] border border-dashed border-[#2b3140] rounded-lg p-3.5 text-center space-y-1">
                  <div className="text-xs font-semibold text-[#e7e5e0]">No Companions Tamed</div>
                  <p className="text-xs text-[#8f96a3]">
                    Approach wild creatures outdoors and press <span className="text-[#34d399] font-semibold">[T]</span> to tame.
                  </p>
                </div>
              )}

              {/* Bestiary Filter Bar */}
              <div className="flex flex-wrap items-center justify-end gap-2 pt-1 border-t border-[#252b38]">
                <div className="flex flex-wrap items-center gap-1 bg-[#111317] p-1 rounded border border-[#252a34] text-[11px]">
                  {(
                    [
                      { id: 'all', label: `All (${entries.length})` },
                      { id: 'tamed', label: `Tamed Pets (${ownedCompanions.length})` },
                      { id: 'untamed', label: `Seen Wild (${encounteredUntamedCount})` },
                      { id: 'ready', label: 'Skill Met' },
                      { id: 'special', label: 'Lures / Multi-Skill' },
                    ] as const
                  ).map((f) => (
                    <button
                      key={f.id}
                      type="button"
                      onClick={() => setCodexFilter(f.id)}
                      className={`px-2.5 py-1 rounded font-medium whitespace-nowrap ${
                        codexFilter === f.id
                          ? 'bg-[#c89b3c] text-[#111317]'
                          : 'text-[#8f96a3] hover:text-white'
                      }`}
                    >
                      {f.label}
                    </button>
                  ))}
                </div>
              </div>

              {/* Unified Bestiary List */}
              {filteredEntries.length === 0 ? (
                <div className="bg-[#111317] border border-[#252a34] rounded-lg p-5 text-center text-xs text-[#8f96a3]">
                  No creatures match this Bestiary filter yet.
                </div>
              ) : (
                <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
                  {filteredEntries.map((entry) => {
                    const comp = entry.companion;
                    const spec = entry.spec;

                    if (comp) {
                      const hpPct = Math.max(0, Math.min(100, Math.round((comp.hp / Math.max(1, comp.maxHp)) * 100)));
                      const confirming = confirmReleaseId === comp.id;
                      const tameCount = comp.tameCount ?? 1;
                      const upgradeCount = comp.upgradeCount ?? 0;
                      const bonusHp = comp.bonusHp ?? 0;
                      const bonusDmg = comp.bonusDamage ?? 0;
                      const bonusSpd = comp.bonusSpeed ?? 0;
                      const nextUpgradeChance = Math.round(
                        getDuplicateTameUpgradeChance(comp, tamingSkill) * 100
                      );
                      const originName = comp.tamedAtZone
                        ? BIOME_META[comp.tamedAtZone]?.name ?? comp.tamedAtZone
                        : 'Wilds';

                      const compLevel = comp.level ?? 1;
                      const compXp = Math.max(0, Math.min(100, comp.xp ?? 0));
                      const playerBonusInfo = getCompanionPlayerBonuses(comp);

                      return (
                        <div
                          key={entry.key}
                          className={`rounded-lg border p-3.5 space-y-2.5 transition-all ${
                            comp.active
                              ? 'bg-[#121a19] border-[#10b981]/70 shadow-[0_0_12px_rgba(16,185,129,0.12)]'
                              : 'bg-[#11141b] border-[#2c3444]'
                          }`}
                        >
                          {/* Top Row: Sprite, Identity, Switch Button */}
                          <div className="flex items-start justify-between gap-2.5">
                            <div className="flex items-center gap-2.5 min-w-0">
                              <div className="w-13 h-13 rounded bg-[#0c0e13] border border-[#252b38] flex items-center justify-center shrink-0">
                                <CreatureSpriteCanvas kind={comp.kind} isBoss={comp.isBoss} />
                              </div>
                              <div className="min-w-0">
                                <div className="flex items-center gap-2 flex-wrap">
                                  <span className="text-sm font-bold text-[#f5e6c4] truncate">
                                    {comp.name}
                                  </span>
                                  <span className="text-xs font-mono-num font-semibold text-[#fbbf24]">
                                    Lv.{compLevel}
                                  </span>
                                  {comp.active && (
                                    <span className="text-[10px] font-semibold uppercase tracking-wide text-[#34d399]">
                                      · Active
                                    </span>
                                  )}
                                </div>
                                <div className="text-[11px] text-[#8f96a3] mt-0.5">
                                  {comp.rarityLabel} · {comp.companionRole} · {originName}
                                </div>
                              </div>
                            </div>

                            {onToggleCompanionActive && (
                              <button
                                type="button"
                                onClick={() => onToggleCompanionActive(comp.id)}
                                className={`px-3 py-1.5 rounded text-xs font-semibold whitespace-nowrap shrink-0 transition-colors ${
                                  comp.active
                                    ? 'bg-[#222834] border border-[#3a4254] text-[#cbd0da] hover:text-white'
                                    : 'bg-[#10b981] text-[#091511] hover:brightness-110'
                                }`}
                              >
                                {comp.active ? 'Stable' : 'Summon'}
                              </button>
                            )}
                          </div>

                          {/* Pet Stats Block */}
                          <div className="grid grid-cols-4 gap-2 bg-[#0c0e13] border border-[#202531] rounded px-2.5 py-2 text-[11px] font-mono-num">
                            <div>
                              <div className="text-[10px] text-[#737b8c]">HP</div>
                              <div className={hpPct < 35 ? 'text-[#f87171] font-semibold' : 'text-[#e7e5e0] font-semibold'}>
                                {Math.ceil(comp.hp)}/{comp.maxHp}
                              </div>
                              {bonusHp > 0 && (
                                <div className="text-[10px] text-[#34d399]">+{bonusHp}</div>
                              )}
                            </div>
                            <div>
                              <div className="text-[10px] text-[#737b8c]">ATK</div>
                              <div className="text-[#e7e5e0] font-semibold">{comp.damage}</div>
                              {bonusDmg > 0 && (
                                <div className="text-[10px] text-[#34d399]">+{bonusDmg}</div>
                              )}
                            </div>
                            <div>
                              <div className="text-[10px] text-[#737b8c]">SPD</div>
                              <div className="text-[#e7e5e0] font-semibold">{comp.speed.toFixed(1)}</div>
                              {bonusSpd > 0 && (
                                <div className="text-[10px] text-[#34d399]">+{bonusSpd.toFixed(2)}</div>
                              )}
                            </div>
                            <div>
                              <div className="text-[10px] text-[#737b8c]">RANGE</div>
                              <div className="text-[#e7e5e0] font-semibold">
                                {comp.isRanged ? comp.attackRange.toFixed(1) : 'Melee'}
                              </div>
                              <div className="text-[10px] text-[#8f96a3] capitalize">{comp.stance}</div>
                            </div>
                          </div>

                          {/* HP & XP Progress Bars */}
                          <div className="space-y-1.5">
                            <div className="h-1.5 bg-[#1a1f29] rounded-full overflow-hidden border border-[#252b38]">
                              <div
                                className={`h-full transition-all ${hpPct < 35 ? 'bg-[#ef4444]' : 'bg-[#10b981]'}`}
                                style={{ width: `${hpPct}%` }}
                              />
                            </div>
                            <div className="space-y-0.5">
                              <div className="flex items-center justify-between text-[10px] font-mono-num">
                                <span className="text-[#8f96a3]">
                                  Lv.{compLevel} XP
                                </span>
                                <span className="text-[#fbbf24] font-semibold">
                                  {Math.floor(compXp)} / 100 XP
                                </span>
                              </div>
                              <div className="h-1.5 bg-[#161a23] rounded-full overflow-hidden border border-[#252b38]">
                                <div
                                  className="h-full bg-[#f59e0b] transition-all"
                                  style={{ width: `${compXp}%` }}
                                />
                              </div>
                            </div>
                          </div>

                          {/* Player Bonus from Companion + Repeat-Taming Info */}
                          <div className="text-[11px] font-mono-num text-[#9aa1ae] space-y-1">
                            <div className="flex flex-wrap items-center justify-between gap-2">
                              <span>
                                Player Bonus:{' '}
                                <span className="text-[#34d399] font-semibold">
                                  {playerBonusInfo.summary}
                                </span>
                              </span>
                              <span>
                                Tamed <span className="text-[#f5e6c4] font-semibold">×{tameCount}</span>
                                {' · '}
                                <span className="text-[#34d399]">Re-tame: {nextUpgradeChance}%</span>
                              </span>
                            </div>
                          </div>

                          {spec && (spec.requiredItem || spec.weakenBelowRatio !== undefined || spec.minTaming > 0) && (
                            <div className="text-[10px] text-[#7b8394] font-mono-num">
                              Re-tame req: Taming {spec.minTaming}
                              {spec.supplementalSkills?.map((s) => ` · ${getSkillDisplayName(s.skill)} ${s.min}`).join('')}
                              {spec.requiredItem ? ` · ${spec.requiredItem.quantity}x ${getItemDisplayName(spec.requiredItem.templateId)}` : ''}
                              {spec.weakenBelowRatio !== undefined ? ` · <${Math.round(spec.weakenBelowRatio * 100)}% HP` : ''}
                            </div>
                          )}

                          {/* Controls: Stance, Heal, Release */}
                          <div className="flex flex-wrap items-center justify-between gap-2 pt-2 border-t border-[#1e2430]">
                            {onSetCompanionStance && (
                              <div className="flex items-center gap-1">
                                {(['assist', 'guard', 'passive'] as CompanionStance[]).map((st) => (
                                  <button
                                    key={st}
                                    type="button"
                                    onClick={() => onSetCompanionStance(comp.id, st)}
                                    className={`px-2 py-1 rounded text-[10px] font-semibold capitalize whitespace-nowrap transition-colors ${
                                      comp.stance === st
                                        ? 'bg-[#c89b3c] text-[#111317]'
                                        : 'bg-[#171b24] text-[#8f96a3] hover:text-white border border-[#282f3e]'
                                    }`}
                                  >
                                    {st}
                                  </button>
                                ))}
                              </div>
                            )}

                            <div className="flex items-center gap-1.5">
                              {onHealCompanion && comp.hp < comp.maxHp && (
                                <button
                                  type="button"
                                  onClick={() => onHealCompanion(comp.id)}
                                  title="Tend wounds using a Bandage, Wild Berries, Crimson Vial, or Field Tending"
                                  className="px-2 py-1 rounded text-[10px] font-semibold bg-[#132620] border border-[#1e4739] text-[#34d399] hover:brightness-125 flex items-center gap-1 whitespace-nowrap"
                                >
                                  <Heart className="w-3 h-3" />
                                  <span>Tend</span>
                                </button>
                              )}
                              {onReleaseCompanion &&
                                (confirming ? (
                                  <div className="flex items-center gap-1">
                                    <button
                                      type="button"
                                      onClick={() => {
                                        onReleaseCompanion(comp.id);
                                        setConfirmReleaseId(null);
                                      }}
                                      className="px-2 py-1 rounded text-[10px] font-semibold bg-[#dc2626] text-white whitespace-nowrap"
                                    >
                                      Confirm
                                    </button>
                                    <button
                                      type="button"
                                      onClick={() => setConfirmReleaseId(null)}
                                      className="px-2 py-1 rounded text-[10px] bg-[#1e232e] text-[#cbd0da] whitespace-nowrap"
                                    >
                                      Keep
                                    </button>
                                  </div>
                                ) : (
                                  <button
                                    type="button"
                                    onClick={() => setConfirmReleaseId(comp.id)}
                                    title="Release companion back to the wild"
                                    className="p-1.5 rounded bg-[#1a1f29] border border-[#2c3342] text-[#8f96a3] hover:text-[#fca5a5] hover:border-[#7f1d1d]"
                                  >
                                    <Trash2 className="w-3 h-3" />
                                  </button>
                                ))}
                            </div>
                          </div>
                        </div>
                      );
                    }

                    // Untamed Bestiary Entry
                    if (!spec) return null;

                    // Unencountered species: limit visibility to a mystery silhouette & redacted entry
                    if (!entry.encountered) {
                      return (
                        <div
                          key={entry.key}
                          className="bg-[#0a0c10] border border-[#191e28] rounded-lg p-3.5 flex items-start gap-3 opacity-65"
                        >
                          <div className="relative w-13 h-13 rounded bg-[#07080c] border border-[#171c26] flex items-center justify-center shrink-0">
                            <CreatureSpriteCanvas kind={spec.kind} isBoss={entry.isBoss} silhouette />
                            <span className="absolute bottom-1 right-1.5 text-[10px] font-bold font-mono-num text-[#4b5568]">
                              ?
                            </span>
                          </div>
                          <div className="min-w-0 flex-1 space-y-1.5">
                            <div className="flex items-center justify-between gap-2">
                              <span className="text-xs font-bold text-[#687082] tracking-wider">
                                ???
                              </span>
                              <span className="text-[10px] text-[#525a6b] shrink-0">
                                Unencountered
                              </span>
                            </div>

                            <div className="text-[11px] font-mono-num text-[#525a6b]">
                              Taming ??? · Uncharted
                            </div>
                          </div>
                        </div>
                      );
                    }

                    const hasTaming = tamingSkill >= spec.minTaming;
                    const supList = spec.supplementalSkills ?? [];
                    const allSupMet = supList.every((s) => (player.skills[s.skill] ?? 0) >= s.min);
                    const itemCount = spec.requiredItem
                      ? player.inventory
                          .filter((i) => i.templateId === spec.requiredItem!.templateId)
                          .reduce((sum, i) => sum + i.quantity, 0)
                      : 0;
                    const hasItem = !spec.requiredItem || itemCount >= spec.requiredItem.quantity;
                    const fullyEligible = hasTaming && allSupMet && hasItem;

                    return (
                      <div
                        key={entry.key}
                        className={`bg-[#0e1015] border rounded-lg p-3.5 flex items-start gap-3 ${
                          fullyEligible ? 'border-[#1e4739]/80' : 'border-[#222733] opacity-90'
                        }`}
                      >
                        <div className="w-13 h-13 rounded bg-[#0a0c10] border border-[#202531] flex items-center justify-center shrink-0">
                          <CreatureSpriteCanvas kind={spec.kind} isBoss={entry.isBoss} />
                        </div>
                        <div className="min-w-0 flex-1 space-y-1.5">
                          <div className="flex items-center justify-between gap-2">
                            <span className="text-xs font-bold text-[#cbd0da] truncate">
                              {spec.label}
                            </span>
                            <div className="flex items-center gap-1.5 shrink-0">
                              <span className="text-[10px] text-[#7c8494]">
                                {spec.rarityLabel} · {spec.companionRole}
                              </span>
                              <button
                                type="button"
                                onClick={() =>
                                  setInspectedCreatureKind((k) => (k === spec.kind ? null : spec.kind))
                                }
                                aria-label={`${spec.label} lore`}
                                className={`p-0.5 rounded transition-colors ${
                                  inspectedCreatureKind === spec.kind
                                    ? 'text-[#f5e6c4] bg-[#232938]'
                                    : 'text-[#6c7484] hover:text-[#cbd0da]'
                                }`}
                              >
                                <Info className="w-3 h-3" />
                              </button>
                            </div>
                          </div>

                          <div className="flex flex-wrap items-center gap-x-2.5 gap-y-1 text-[11px] font-mono-num">
                            <span
                              className={`inline-flex items-center gap-1 ${
                                hasTaming ? 'text-[#34d399]' : 'text-[#fca5a5]'
                              }`}
                            >
                              {hasTaming ? <Check className="w-3 h-3" /> : <AlertCircle className="w-3 h-3" />}
                              Taming {spec.minTaming}
                            </span>

                            {supList.map((sup) => {
                              const met = (player.skills[sup.skill] ?? 0) >= sup.min;
                              return (
                                <span
                                  key={sup.skill}
                                  className={met ? 'text-[#34d399]' : 'text-[#fbbf24]'}
                                >
                                  · {getSkillDisplayName(sup.skill)} {sup.min}
                                </span>
                              );
                            })}

                            {spec.requiredItem && (
                              <span className={hasItem ? 'text-[#34d399]' : 'text-[#93c5fd]'}>
                                · {spec.requiredItem.quantity}x {getItemDisplayName(spec.requiredItem.templateId)} ({itemCount})
                              </span>
                            )}

                            {spec.weakenBelowRatio !== undefined && (
                              <span className="text-[#fda4af]">
                                · &lt;{Math.round(spec.weakenBelowRatio * 100)}% HP
                              </span>
                            )}
                          </div>

                          {inspectedCreatureKind === spec.kind && (
                            <p className="text-[11px] text-[#9aa0ac] leading-snug pt-0.5">
                              {spec.loreHint}
                            </p>
                          )}
                        </div>
                      </div>
                    );
                  })}
                </div>
              )}
            </div>
          );
        })()}

        {/* Spells & Arcane Grimoire Tab */}
        {tab === 'spells' && (() => {
          const knownSet = new Set<SpellId>(
            player.knownSpells && player.knownSpells.length > 0
              ? player.knownSpells
              : getStarterKnownSpells(player.appearance)
          );
          const activeSpellId: SpellId =
            player.activeSpellId && knownSet.has(player.activeSpellId)
              ? player.activeSpellId
              : 'spark_dart';
          const activeSpell = SPELL_MAP[activeSpellId] ?? SPELLS[0];
          const mageryLv = player.skills.magery ?? 0;
          const hasGrimoireOffhand = player.equipment.offhand?.visuals?.archetype === 'grimoire';

          const getItemQty = (tid: string) =>
            player.inventory
              .filter((i) => i.templateId === tid)
              .reduce((sum, i) => sum + i.quantity, 0);

          const filteredSpells = SPELLS.filter((sp) => {
            const isKnown = knownSet.has(sp.id);
            if (spellFilter === 'known') return isKnown;
            if (spellFilter === 'unlearned') return !isKnown;
            return true;
          });

          const tierTextColors: Record<string, string> = {
            Cantrip: 'text-[#38bdf8]',
            Initiate: 'text-[#34d399]',
            Adept: 'text-[#a3e635]',
            Master: 'text-[#fde047]',
            Archmage: 'text-[#f472b6]',
          };

          return (
            <div className="p-4 sm:p-5 overflow-y-auto space-y-4 flex-1 min-h-0">
              {/* Top Summary Banner */}
              <div className="bg-[#111317] border border-[#2a3142] rounded-lg p-3.5 flex flex-col sm:flex-row sm:items-center justify-between gap-3">
                <div className="space-y-1">
                  <div className="flex items-center gap-2 flex-wrap">
                    <Sparkles className="w-4 h-4 text-[#60a5fa]" />
                    <span className="text-sm font-bold text-[#f5e6c4]">Arcane Grimoire</span>
                    <span className="text-xs font-mono-num text-[#93c5fd]">
                      {knownSet.size}/{SPELLS.length} Known · Magery {mageryLv.toFixed(1)}
                    </span>
                  </div>
                  {nearbyMentorName && (
                    <div className="text-xs text-[#c084fc] font-medium">
                      Mentor Nearby ({nearbyMentorName}) · Direct tuition available
                    </div>
                  )}
                </div>

                {/* Currently Equipped Active Spell */}
                <div className="bg-[#161a24] border border-[#3b4866] rounded-md px-3.5 py-2 shrink-0 flex flex-col justify-between min-w-[200px]">
                  <div className="flex items-center justify-between gap-2 text-[10px] uppercase tracking-wider text-[#93c5fd]">
                    <span>Equipped [R]</span>
                    {hasGrimoireOffhand && <span className="text-[#fbbf24]">+12% Tome</span>}
                  </div>
                  <div className="text-sm font-bold text-[#f5e6c4] mt-0.5 flex items-center justify-between gap-2">
                    <span>{activeSpell.name}</span>
                    <span className="text-xs font-mono-num text-[#60a5fa]">{activeSpell.manaCost} MP</span>
                  </div>
                  <div className="text-[11px] text-[#9aa0ac] font-mono-num mt-0.5">
                    {activeSpell.kind === 'self_heal'
                      ? `Heal ~${getSpellPower(activeSpell, player)} HP`
                      : `Power ~${getSpellPower(activeSpell, player)} DMG`}{' '}
                    · {activeSpell.cooldown}s CD
                  </div>
                </div>
              </div>

              {/* Filter Row */}
              <div className="flex flex-wrap items-center justify-between gap-2">
                <div className="flex items-center gap-1.5">
                  {(
                    [
                      { id: 'all', label: `All (${SPELLS.length})` },
                      { id: 'known', label: `Known (${knownSet.size})` },
                      { id: 'unlearned', label: `Unlearned (${SPELLS.length - knownSet.size})` },
                    ] as const
                  ).map((f) => (
                    <button
                      key={f.id}
                      type="button"
                      onClick={() => setSpellFilter(f.id)}
                      className={`min-h-[36px] px-3 py-1 rounded text-xs font-medium border transition-colors ${
                        spellFilter === f.id
                          ? 'bg-[#c89b3c] text-[#111317] border-[#c89b3c] font-semibold'
                          : 'bg-[#111317] text-[#a6acb8] border-[#252a34] hover:border-[#3e4656]'
                      }`}
                    >
                      {f.label}
                    </button>
                  ))}
                </div>
                <div className="text-[11px] text-[#8f96a3] font-mono-num">
                  [R] Cast · [X] Cycle · [G] Grimoire
                </div>
              </div>

              {/* Spell Cards Grid */}
              <div className="grid grid-cols-1 md:grid-cols-2 gap-3">
                {filteredSpells.map((sp) => {
                  const isKnown = knownSet.has(sp.id);
                  const isEquipped = activeSpellId === sp.id;
                  const estPower = getSpellPower(sp, player);
                  const savePct = Math.round(getSpellReagentSaveChance(sp, mageryLv) * 100);
                  const meetsCastSkill = mageryLv >= sp.minMagery;
                  const showDetails = inspectedSpellId === sp.id;

                  // Check research requirements
                  const rc = sp.researchCost;
                  const meetsResearchMagery = rc ? mageryLv >= rc.minMagery : true;
                  const meetsResearchGold = rc ? player.gold >= rc.gold : true;
                  const meetsResearchItems = rc
                    ? rc.items.every((req) => getItemQty(req.templateId) >= req.quantity)
                    : true;
                  const canResearchNow = !isKnown && !!rc && meetsResearchMagery && meetsResearchGold && meetsResearchItems;

                  const tutorGold = sp.tutorCostGold ?? 0;
                  const canTutorNow =
                    !isKnown &&
                    !!nearbyMentorName &&
                    mageryLv >= Math.max(0, sp.minMagery - 4) &&
                    player.gold >= tutorGold;

                  const effectTags: string[] = [
                    `${sp.manaCost} MP`,
                    sp.kind === 'self_heal' || sp.kind === 'ward'
                      ? `Heal ~${estPower}`
                      : `~${estPower} DMG`,
                    `${sp.cooldown}s CD`,
                    `Magery ${sp.minMagery}`,
                  ];
                  if (sp.aoeRadius) effectTags.push(`AoE`);
                  if (sp.chainTargets) effectTags.push(`Chain ×${sp.chainTargets}`);
                  if (sp.slowDuration) effectTags.push(`Chill`);
                  if (sp.wardDuration) effectTags.push(`Shield`);
                  if (sp.lifeStealRatio) effectTags.push(`Drain`);

                  return (
                    <div
                      key={sp.id}
                      className={`rounded-lg border p-3.5 flex flex-col justify-between gap-2.5 transition-colors ${
                        isEquipped
                          ? 'bg-[#151c28] border-[#60a5fa] shadow-[0_0_15px_rgba(96,165,250,0.15)]'
                          : isKnown
                          ? 'bg-[#111317] border-[#2b3344] hover:border-[#43506b]'
                          : 'bg-[#0d0f14] border-[#222632]'
                      }`}
                    >
                      <div className="space-y-2">
                        {/* Header: Name, Tier, Actions */}
                        <div className="flex items-start justify-between gap-2">
                          <div className="min-w-0">
                            <div className="flex items-center gap-2 flex-wrap">
                              <h3 className="text-sm font-bold text-[#f5e6c4] truncate">
                                {sp.name}
                              </h3>
                              <span
                                className={`text-[11px] font-semibold ${
                                  tierTextColors[sp.tier] ?? 'text-[#93c5fd]'
                                }`}
                              >
                                · {sp.tier}
                              </span>
                            </div>
                            <div className="text-[11px] font-mono-num text-[#9aa0ac] mt-1 flex items-center gap-1.5 flex-wrap">
                              {effectTags.map((tag, idx) => (
                                <span
                                  key={tag}
                                  className={
                                    idx === 0
                                      ? 'text-[#60a5fa]'
                                      : idx === 3
                                      ? meetsCastSkill
                                        ? 'text-[#34d399]'
                                        : 'text-[#fbbf24]'
                                      : ''
                                  }
                                >
                                  {idx > 0 ? `· ${tag}` : tag}
                                </span>
                              ))}
                            </div>
                          </div>

                          <div className="flex items-center gap-1.5 shrink-0">
                            <button
                              type="button"
                              onClick={() => setInspectedSpellId(showDetails ? null : sp.id)}
                              aria-label={`${sp.name} details`}
                              title="Spell details"
                              className={`min-h-[32px] min-w-[32px] px-2 rounded border text-xs flex items-center justify-center transition-colors ${
                                showDetails
                                  ? 'bg-[#1e2536] border-[#60a5fa] text-[#f5e6c4]'
                                  : 'bg-[#161922] border-[#2a3040] text-[#8f96a3] hover:text-white'
                              }`}
                            >
                              <Info className="w-3.5 h-3.5" />
                            </button>
                            {isKnown ? (
                              <>
                                {onTogglePinSpell && (
                                  <button
                                    type="button"
                                    onClick={() => onTogglePinSpell(sp.id)}
                                    title="Pin or unpin on the 4-slot HUD Spell Quick-Bar"
                                    className={`min-h-[32px] px-2 py-1 rounded text-xs font-semibold border transition-colors ${
                                      (player.pinnedSpells ?? []).includes(sp.id)
                                        ? 'bg-[#c89b3c]/20 border-[#c89b3c] text-[#fde68a]'
                                        : 'bg-[#161922] border-[#2a3040] text-[#8f96a3] hover:text-white'
                                    }`}
                                  >
                                    {(player.pinnedSpells ?? []).includes(sp.id) ? '★ Pinned' : '☆ Pin'}
                                  </button>
                                )}
                                <button
                                  type="button"
                                  onClick={() => onSelectActiveSpell?.(sp.id)}
                                  className={`min-h-[32px] px-3 py-1 rounded text-xs font-semibold transition-colors ${
                                    isEquipped
                                      ? 'bg-[#2563eb] text-white'
                                      : 'bg-[#1c2331] border border-[#3a465e] text-[#cbd0da] hover:border-[#60a5fa] hover:text-white'
                                  }`}
                                >
                                  {isEquipped ? 'Equipped' : 'Equip'}
                                </button>
                              </>
                            ) : (
                              <span className="text-[11px] font-medium text-[#7c8391]">
                                Locked
                              </span>
                            )}
                          </div>
                        </div>

                        {/* Casting Reagents Row */}
                        <div className="bg-[#0b0d12] border border-[#1f2430] rounded px-2.5 py-1.5 text-[11px] flex items-center justify-between gap-2 flex-wrap">
                          <div className="flex items-center gap-1.5 flex-wrap">
                            <span className="text-[#8f96a3]">Reagents:</span>
                            {sp.castReagents.length === 0 ? (
                              <span className="text-[#34d399] font-medium">None</span>
                            ) : (
                              sp.castReagents.map((req, idx) => {
                                const have = getItemQty(req.templateId);
                                const ok = have >= req.quantity;
                                return (
                                  <span
                                    key={req.templateId}
                                    className={`font-mono-num ${ok ? 'text-[#e7e5e0]' : 'text-[#f87171]'}`}
                                  >
                                    {idx > 0 ? '+ ' : ''}
                                    {req.quantity}x {getItemDisplayName(req.templateId)} ({have})
                                  </span>
                                );
                              })
                            )}
                          </div>
                          {sp.castReagents.length > 0 && savePct > 0 && (
                            <span className="text-[10px] font-mono-num text-[#93c5fd]">
                              {savePct}% Save
                            </span>
                          )}
                        </div>

                        {showDetails && (
                          <div className="text-xs text-[#b4bac6] leading-relaxed bg-[#0f131b] border border-[#252d3d] rounded px-2.5 py-2 space-y-1">
                            <p>{sp.description}</p>
                            {!isKnown && (
                              <div className="text-[11px] text-[#8f96a3]">
                                <span className="text-[#cbd0da] font-medium">Source: </span>
                                {sp.discoverySource}
                              </div>
                            )}
                          </div>
                        )}
                      </div>

                      {/* Research / Tutor Footer for Unlearned Spells */}
                      {!isKnown && rc && (
                        <div className="pt-2 border-t border-[#1e2330] flex flex-wrap items-center justify-between gap-2">
                          <div className="text-[11px] font-mono-num flex items-center gap-1.5 flex-wrap">
                            <span className={meetsResearchMagery ? 'text-[#34d399]' : 'text-[#fbbf24]'}>
                              Mag {rc.minMagery}
                            </span>
                            <span>·</span>
                            <span className={meetsResearchGold ? 'text-[#e5b94c]' : 'text-[#f87171]'}>
                              {rc.gold}g
                            </span>
                            {rc.items.map((req) => {
                              const have = getItemQty(req.templateId);
                              const ok = have >= req.quantity;
                              return (
                                <span
                                  key={req.templateId}
                                  className={ok ? 'text-[#34d399]' : 'text-[#f87171]'}
                                >
                                  · {req.quantity}x {getItemDisplayName(req.templateId)} ({have}/{req.quantity})
                                </span>
                              );
                            })}
                          </div>

                          <div className="flex items-center gap-1.5">
                            {nearbyMentorName && sp.tutorCostGold && (
                              <button
                                type="button"
                                disabled={!canTutorNow}
                                onClick={() => onResearchSpell?.(sp.id, true)}
                                title={`Learn from ${nearbyMentorName} for ${sp.tutorCostGold}g`}
                                className="min-h-[34px] px-2.5 py-1 rounded text-xs font-semibold border border-[#a855f7] bg-[#2a1740] text-[#e9d5ff] hover:bg-[#381f54] disabled:opacity-40 disabled:cursor-not-allowed whitespace-nowrap"
                              >
                                Tutor ({sp.tutorCostGold}g)
                              </button>
                            )}
                            <button
                              type="button"
                              disabled={!canResearchNow}
                              onClick={() => onResearchSpell?.(sp.id, false)}
                              className="min-h-[34px] px-3 py-1 rounded text-xs font-semibold bg-[#c89b3c] text-[#111317] hover:bg-[#d9ac4b] disabled:opacity-40 disabled:cursor-not-allowed whitespace-nowrap"
                            >
                              Research
                            </button>
                          </div>
                        </div>
                      )}
                    </div>
                  );
                })}
              </div>
            </div>
          );
        })()}
      {/* Pack Item Full Description Popout Modal */}
      {inspectedPackItem && (
        <div
          className="fixed inset-0 z-65 bg-black/80 backdrop-blur-sm flex items-center justify-center p-3 animate-in fade-in duration-150"
          onClick={(e) => {
            if (e.target === e.currentTarget) setInspectedPackItem(null);
          }}
        >
          <div className="w-full max-w-md bg-[#161920] border border-[#343a48] rounded-lg shadow-2xl flex flex-col max-h-[85vh] overflow-hidden text-[#e7e5e0]">
            <div className="flex items-center justify-between px-4 py-3 border-b border-[#282d3b] bg-[#12141a]">
              <h3 className="text-sm font-bold text-[#f5e6c4] truncate">
                {inspectedPackItem.name}
              </h3>
              <button
                type="button"
                onClick={() => setInspectedPackItem(null)}
                className="p-1 rounded text-[#8f96a3] hover:text-white"
              >
                <X className="w-4 h-4" />
              </button>
            </div>
            <div className="flex-1 overflow-y-auto p-4 space-y-3 text-xs text-[#cbd0da]">
              <div className="flex items-center gap-3">
                {inspectedPackItem.visuals && (
                  <ItemPixelCanvas visuals={inspectedPackItem.visuals} size={48} pixelSize={2.5} />
                )}
                <div>
                  <div className="font-semibold text-[#f5e6c4]">
                    {inspectedPackItem.category.toUpperCase()}
                    {inspectedPackItem.slot ? ` · ${inspectedPackItem.slot}` : ''}
                  </div>
                  <div className="text-[#8f96a3] font-mono-num">
                    Qty: {inspectedPackItem.quantity} · Weight: {getItemUnitWeight(inspectedPackItem)} lb
                  </div>
                </div>
              </div>
              {formatItemStatTags(inspectedPackItem) && (
                <div className="bg-[#111317] border border-[#252a34] rounded p-2.5 font-mono-num text-[#34d399]">
                  {formatItemStatTags(inspectedPackItem)}
                </div>
              )}
              <div className="bg-[#111317] border border-[#252a34] rounded p-3 text-[#e7e5e0] leading-relaxed whitespace-pre-wrap">
                {inspectedPackItem.description || 'No description available for this item.'}
              </div>
            </div>
            <div className="px-4 py-2.5 border-t border-[#282d3b] bg-[#12141a] flex justify-end">
              <button
                type="button"
                onClick={() => setInspectedPackItem(null)}
                className="px-4 py-1.5 rounded bg-[#252a34] hover:bg-[#343b4d] text-xs font-semibold text-white"
              >
                Close
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Empty Slot Item Selector Modal */}
      {slotPickerOpen && selectedSlot && !player.equipment[selectedSlot] && (
        <div
          className="fixed inset-0 z-65 bg-black/80 backdrop-blur-sm flex items-center justify-center p-3 animate-in fade-in duration-150"
          onClick={(e) => {
            if (e.target === e.currentTarget) setSlotPickerOpen(false);
          }}
        >
          <div className="w-full max-w-md bg-[#161920] border border-[#343a48] rounded-lg shadow-2xl flex flex-col max-h-[85vh] overflow-hidden text-[#e7e5e0]">
            <div className="flex items-center justify-between px-4 py-3 border-b border-[#282d3b] bg-[#12141a]">
              <h3 className="text-sm font-bold text-[#f5e6c4]">
                Equip {SLOT_META[selectedSlot].label}
              </h3>
              <button
                type="button"
                onClick={() => setSlotPickerOpen(false)}
                className="p-1 rounded text-[#8f96a3] hover:text-white"
              >
                <X className="w-4 h-4" />
              </button>
            </div>
            <div className="flex-1 overflow-y-auto p-3 space-y-2">
              {(() => {
                const matchingItems = player.inventory.filter((item) => {
                  if (item.category !== 'equipment' || item.isUnidentified) return false;
                  const itemSlot = normalizeEquipSlot(item.slot as string | undefined);
                  return itemSlot === selectedSlot;
                });

                if (matchingItems.length === 0) {
                  return (
                    <div className="text-center py-8 text-xs text-[#7d8492]">
                      No items available in Pack for {SLOT_META[selectedSlot].label}.
                    </div>
                  );
                }

                return matchingItems.map((item) => (
                  <div
                    key={item.id}
                    className="bg-[#111317] border border-[#252a34] hover:border-[#c89b3c] rounded p-2.5 flex items-center justify-between gap-3 transition-colors cursor-pointer"
                    onClick={() => {
                      onEquipItem(item);
                      setSlotPickerOpen(false);
                      setSelectedSlot(null);
                    }}
                  >
                    <div className="flex items-center gap-2.5 min-w-0">
                      {item.visuals && <ItemPixelCanvas visuals={item.visuals} size={32} pixelSize={2} />}
                      <div className="min-w-0">
                        <div className="text-xs font-semibold text-[#e7e5e0] truncate">
                          {item.name}
                        </div>
                        <div className="text-[11px] text-[#8f96a3] truncate">
                          {formatItemStatTags(item) || item.description}
                        </div>
                      </div>
                    </div>
                    <button
                      type="button"
                      className="min-h-[32px] px-2.5 rounded text-xs font-semibold bg-[#c89b3c] text-[#111317] shrink-0"
                    >
                      Equip
                    </button>
                  </div>
                ));
              })()}
            </div>
          </div>
        </div>
      )}
      </div>
    </div>
  );
}
