import { useMemo, useState } from 'react';
import { Hammer, Info, Sparkles, Wrench, X } from 'lucide-react';
import {
  DYE_PALETTE,
  FIELD_CRAFT_RECIPES,
  FORGE_BLUEPRINTS,
  FieldCraftRecipe,
  MATERIAL_TO_RESOURCE_ID,
  MATERIALS,
  RUNE_ETCH_RECIPES,
  TRIM_STYLES,
  VISUAL_STYLES,
  getBlueprintAttributeRanges,
  getCraftingMasteryOdds,
  getEncumbranceInfo,
  getInventoryWeight,
  getItemUnitWeight,
  getPlayerMaxCarryWeight,
  isItemWorn,
  rollCraftedEquipment,
  rollGearSalvage,
} from '../game/data';
import { sfx } from '../game/sound';
import {
  EquipSlot,
  GameItem,
  ItemVisuals,
  MaterialId,
  PlayerState,
  TrimStyle,
  VisualStyle,
} from '../game/types';
import { CharacterPaperdollCanvas, ItemPixelCanvas } from './PaperdollCanvas';

interface ForgeModalProps {
  player: PlayerState;
  stationMode?: 'anvil' | 'field';
  onClose: () => void;
  onSmelt: (recipe: SmeltRecipe, count?: number) => void;
  onCraftSupply: (recipe: FieldCraftRecipe, count?: number) => void;
  onCraftItem: (
    item: GameItem,
    consumedResources: { templateId: string; qty: number }[],
    skillUsed: 'blacksmithing' | 'tailoring',
    autoEquip: boolean
  ) => void;
  onRepairAll?: () => void;
  onSalvageItem?: (item: GameItem) => void;
  onSalvageBatch?: (items: GameItem[]) => void;
  onToggleLockItem?: (itemId: string) => void;
  onEtchRune?: (slot: EquipSlot, runeId: string) => void;
}

export interface SmeltRecipe {
  id: string;
  label: string;
  inputs: { templateId: string; name: string; qty: number }[];
  outputId: string;
  outputName: string;
  minSkill: number;
}

export const SMELT_RECIPES: SmeltRecipe[] = [
  {
    id: 'smelt_copper',
    label: 'Smelt Copper Ingot',
    inputs: [{ templateId: 'copper_ore', name: 'Copper Ore', qty: 2 }],
    outputId: 'copper_ingot',
    outputName: 'Copper Ingot',
    minSkill: 0,
  },
  {
    id: 'smelt_iron',
    label: 'Smelt Iron Ingot',
    inputs: [{ templateId: 'iron_ore', name: 'Iron Ore', qty: 2 }],
    outputId: 'iron_ingot',
    outputName: 'Iron Ingot',
    minSkill: 15,
  },
  {
    id: 'smelt_steel',
    label: 'Alloy Tempered Steel',
    inputs: [
      { templateId: 'iron_ingot', name: 'Iron Ingot', qty: 1 },
      { templateId: 'coal', name: 'Forge Coal', qty: 1 },
    ],
    outputId: 'steel_ingot',
    outputName: 'Steel Ingot',
    minSkill: 40,
  },
  {
    id: 'smelt_mithril',
    label: 'Refine Mithril Ingot',
    inputs: [
      { templateId: 'mithril_ore', name: 'Mithril Ore', qty: 2 },
      { templateId: 'coal', name: 'Forge Coal', qty: 1 },
    ],
    outputId: 'mithril_ingot',
    outputName: 'Mithril Ingot',
    minSkill: 60,
  },
];

export function ForgeModal({
  player,
  stationMode = 'anvil',
  onClose,
  onSmelt,
  onCraftSupply,
  onCraftItem,
  onRepairAll,
  onSalvageItem,
  onSalvageBatch,
  onToggleLockItem,
  onEtchRune,
}: ForgeModalProps) {
  const isField = stationMode === 'anvil' ? false : true;
  const defaultTailorIdx = Math.max(
    0,
    FORGE_BLUEPRINTS.findIndex((b) => b.craftSkill === 'tailoring')
  );
  const [tab, setTab] = useState<'forge' | 'supplies' | 'smelt' | 'repair_runes'>(
    isField ? 'supplies' : 'forge'
  );
  const [supplyCat, setSupplyCat] = useState<string>('all');
  const [runeTargetSlot, setRuneTargetSlot] = useState<EquipSlot>('weapon');
  const [mobileStep, setMobileStep] = useState<'blueprint' | 'customize' | 'preview'>('blueprint');
  const [filterSlot, setFilterSlot] = useState<'all' | EquipSlot>('all');
  const [selectedBlueprintIdx, setSelectedBlueprintIdx] = useState(
    isField ? defaultTailorIdx : 2
  );
  const [materialId, setMaterialId] = useState<MaterialId>(isField ? 'leather' : 'copper');
  const [style, setStyle] = useState<VisualStyle>('classic');
  const [trim, setTrim] = useState<TrimStyle>('brass');
  const [dyeColor, setDyeColor] = useState(DYE_PALETTE[0].hex);
  const [customName, setCustomName] = useState('');
  const [autoEquip, setAutoEquip] = useState(true);
  const [lastForgedBanner, setLastForgedBanner] = useState<string | null>(null);
  const [showMasteryInfo, setShowMasteryInfo] = useState(false);

  const filteredBlueprints = useMemo(
    () =>
      FORGE_BLUEPRINTS.filter(
        (bp) =>
          (filterSlot === 'all' || bp.slot === filterSlot) &&
          (!isField || bp.craftSkill === 'tailoring')
      ),
    [filterSlot, isField]
  );

  const rawBp = FORGE_BLUEPRINTS[selectedBlueprintIdx] || FORGE_BLUEPRINTS[0];
  const bp =
    isField && rawBp.craftSkill !== 'tailoring'
      ? FORGE_BLUEPRINTS[defaultTailorIdx]
      : rawBp;
  const effectiveMat: MaterialId = bp.allowedMaterials.includes(materialId)
    ? materialId
    : bp.allowedMaterials[0];
  const matDef = MATERIALS[effectiveMat];

  const getPackQty = (templateId: string) =>
    player.inventory
      .filter((i) => i.templateId === templateId)
      .reduce((acc, i) => acc + i.quantity, 0);

  const getVaultQty = (templateId: string) =>
    isField
      ? 0
      : (player.bankItems ?? [])
          .filter((i) => i.templateId === templateId)
          .reduce((acc, i) => acc + i.quantity, 0);

  const getQty = (templateId: string) => getPackQty(templateId) + getVaultQty(templateId);

  const primaryResId = MATERIAL_TO_RESOURCE_ID[effectiveMat];
  const primaryOwned = getQty(primaryResId);
  const secOwned = bp.secondaryRes ? getQty(bp.secondaryRes.templateId) : 999;

  const relevantSkill = player.skills[bp.craftSkill];
  const requiresAnvil = isField && bp.craftSkill === 'blacksmithing';
  const meetsSkill = relevantSkill >= matDef.skillRequired;
  const hasResources =
    primaryOwned >= bp.costQty && (!bp.secondaryRes || secOwned >= bp.secondaryRes.qty);
  const canForge = !requiresAnvil && meetsSkill && hasResources;

  const previewVisuals: ItemVisuals = {
    archetype: bp.archetype,
    material: effectiveMat,
    style,
    trim,
    dyeColor,
  };

  // Attribute ranges & crafting mastery odds (+15% steps above skill requirement)
  const masteryOdds = getCraftingMasteryOdds(relevantSkill, matDef.skillRequired);
  const attrRanges = getBlueprintAttributeRanges(
    bp.archetype,
    effectiveMat,
    style,
    Math.max(1, masteryOdds.tierSteps)
  );
  const styleCrit = style === 'serrated' ? 0.02 : 0;
  const projCrit = bp.critBonus + styleCrit;
  const hasWeaponRange = attrRanges.normalMaxDmg[1] > 0;
  const hasArmorRange = attrRanges.normalArmor[1] > 0;
  const hasMagicRange = attrRanges.normalMagic[1] > 0;

  const previewItem: GameItem = {
    id: 'preview',
    templateId: 'preview',
    name: customName || `${matDef.name} ${bp.name}`,
    category: 'equipment',
    slot: bp.slot,
    stackable: false,
    quantity: 1,
    baseValue: 0,
    description: '',
    visuals: previewVisuals,
  };
  const previewWeight = getItemUnitWeight(previewItem);
  const packWeight = getInventoryWeight(player.inventory);
  const maxCarryWeight = getPlayerMaxCarryWeight(player);
  const encInfo = getEncumbranceInfo(packWeight, maxCarryWeight, player.skills.athletics ?? 0);
  const previewEquipment: Partial<Record<EquipSlot, GameItem>> = {
    ...player.equipment,
    [bp.slot]: previewItem,
  };

  const handleForge = () => {
    if (!canForge) return;
    const { item: forgedItem } = rollCraftedEquipment({
      bp,
      materialId: effectiveMat,
      style,
      trim,
      dyeColor,
      skillLevel: relevantSkill,
      crafterName: player.appearance.name,
      customName,
    });

    const consumed: { templateId: string; qty: number }[] = [
      { templateId: primaryResId, qty: bp.costQty },
    ];
    if (bp.secondaryRes) {
      consumed.push({ templateId: bp.secondaryRes.templateId, qty: bp.secondaryRes.qty });
    }

    sfx.forge();
    const statRollText = [
      forgedItem.minDamage !== undefined && forgedItem.maxDamage !== undefined
        ? `${forgedItem.minDamage}–${forgedItem.maxDamage} DMG`
        : '',
      forgedItem.armor ? `${forgedItem.armor} DEF` : '',
      forgedItem.magicBonus ? `+${forgedItem.magicBonus} MAG` : '',
    ]
      .filter(Boolean)
      .join(' · ');
    const supTag = forgedItem.isSuperior ? `SUPERIOR ${forgedItem.quality}` : 'Standard';
    const enchTag = forgedItem.enchantment ? ` · Enchanted (${forgedItem.enchantment.label})` : '';
    setLastForgedBanner(
      `Forged ${forgedItem.name} [${supTag}: ${statRollText}${enchTag}]!`
    );
    setCustomName('');
    onCraftItem(forgedItem, consumed, bp.craftSkill, autoEquip);
  };

  return (
    <div
      className="fixed inset-0 z-50 bg-black/75 flex items-end sm:items-center justify-center p-0 sm:p-4"
      onClick={(e) => {
        if (e.target === e.currentTarget) onClose();
      }}
    >
      <div className="w-full max-w-5xl bg-[#161920] border border-[#343a48] rounded-t-2xl sm:rounded-lg shadow-2xl flex flex-col max-h-[92dvh] sm:max-h-[90vh] overflow-hidden">
        {/* Header */}
        <div className="px-4 sm:px-5 py-3 border-b border-[#272c38] space-y-2.5 sm:space-y-0 sm:flex sm:items-center sm:justify-between shrink-0">
          <div className="flex items-center justify-between gap-3">
            <div className="min-w-0">
              <div className="flex items-center gap-2">
                <h2 className="text-base sm:text-lg font-bold text-[#f5e6c4] truncate">
                  {isField ? 'Wilderness Field Craft' : 'Guild & Frontier Anvil'}
                </h2>
                {!isField && (
                  <span
                    className="px-2 py-0.5 rounded text-[10px] font-semibold bg-[#10b981]/15 border border-[#10b981]/40 text-[#34d399] whitespace-nowrap"
                    title="At an Anvil, crafting and smelting automatically draw from your Pack first and then your Guild Vault."
                  >
                    Vault Linked
                  </span>
                )}
              </div>
              <div className="text-[11px] font-mono-num text-[#8f96a3] sm:hidden">
                Smith {player.skills.blacksmithing.toFixed(1)} · Tailor {player.skills.tailoring.toFixed(1)} · Fish {(player.skills.fishing ?? 0).toFixed(1)} ·{' '}
                <span style={{ color: encInfo.color }}>
                  {packWeight.toFixed(1)}/{maxCarryWeight} lb
                </span>
              </div>
            </div>
            <button
              type="button"
              onClick={onClose}
              aria-label="Close craft window"
              className="sm:hidden min-w-[44px] min-h-[44px] flex items-center justify-center rounded-md bg-[#1e222c] text-[#cbd0da] hover:text-white"
            >
              <X className="w-5 h-5" />
            </button>
          </div>

          <div className="flex items-center justify-between gap-4">
            <div className="flex items-center gap-1 bg-[#111317] p-1 rounded-md border border-[#252a34] w-full sm:w-auto overflow-x-auto">
              <button
                type="button"
                onClick={() => setTab('supplies')}
                className={`flex-1 sm:flex-none min-h-[40px] sm:min-h-0 px-3 py-1.5 text-xs font-medium rounded whitespace-nowrap ${
                  tab === 'supplies' ? 'bg-[#c89b3c] text-[#111317]' : 'text-[#a6acb8] hover:text-white'
                }`}
              >
                Field Supplies
              </button>
              <button
                type="button"
                onClick={() => setTab('forge')}
                className={`flex-1 sm:flex-none min-h-[40px] sm:min-h-0 px-3 py-1.5 text-xs font-medium rounded whitespace-nowrap ${
                  tab === 'forge' ? 'bg-[#c89b3c] text-[#111317]' : 'text-[#a6acb8] hover:text-white'
                }`}
              >
                {isField ? 'Tailor & Wood' : 'Forge Gear'}
              </button>
              <button
                type="button"
                onClick={() => setTab('smelt')}
                className={`flex-1 sm:flex-none min-h-[40px] sm:min-h-0 px-3 py-1.5 text-xs font-medium rounded whitespace-nowrap ${
                  tab === 'smelt' ? 'bg-[#c89b3c] text-[#111317]' : 'text-[#a6acb8] hover:text-white'
                }`}
              >
                {isField ? 'Camp Smelt' : 'Smelt Ingots'}
              </button>
              <button
                type="button"
                onClick={() => setTab('repair_runes')}
                className={`flex-1 sm:flex-none min-h-[40px] sm:min-h-0 px-3 py-1.5 text-xs font-medium rounded whitespace-nowrap ${
                  tab === 'repair_runes' ? 'bg-[#c89b3c] text-[#111317]' : 'text-[#a6acb8] hover:text-white'
                }`}
              >
                Repair &amp; Runes
              </button>
            </div>

            <div className="hidden sm:flex items-center gap-3 text-xs font-mono-num text-[#a6acb8]">
              <span style={{ color: encInfo.color }}>
                Pack: {packWeight.toFixed(1)}/{maxCarryWeight} lb
              </span>
              <span>Smith: {player.skills.blacksmithing.toFixed(1)}</span>
              <span>Alch: {(player.skills.alchemy ?? 0).toFixed(1)}</span>
              <span>Rune: {(player.skills.runecraft ?? 0).toFixed(1)}</span>
              <button
                type="button"
                onClick={onClose}
                aria-label="Close craft window"
                className="min-w-[44px] min-h-[44px] flex items-center justify-center rounded hover:bg-[#252a34] text-[#a6acb8] hover:text-white"
              >
                <X className="w-4 h-4" />
              </button>
            </div>
          </div>
        </div>

        {/* Mobile Step Switcher inside Forge Tab */}
        {tab === 'forge' && (
          <div className="lg:hidden grid grid-cols-3 gap-1 px-4 py-2 bg-[#12151b] border-b border-[#252a34] shrink-0">
            {(
              [
                { id: 'blueprint', label: '1. Blueprint' },
                { id: 'customize', label: '2. Customize' },
                { id: 'preview', label: '3. Preview' },
              ] as const
            ).map((step) => (
              <button
                key={step.id}
                type="button"
                onClick={() => setMobileStep(step.id)}
                className={`min-h-[44px] rounded text-xs font-semibold transition-colors ${
                  mobileStep === step.id
                    ? 'bg-[#252b38] text-[#f5e6c4] border border-[#c89b3c]'
                    : 'bg-[#171b22] text-[#8f96a3] border border-[#252a34]'
                }`}
              >
                {step.label}
              </button>
            ))}
          </div>
        )}

        {tab === 'supplies' ? (
          <div className="p-4 sm:p-6 overflow-y-auto flex-1 space-y-4">
            <div className="flex flex-wrap items-center gap-1.5">
              {(
                [
                  { id: 'all', label: 'All' },
                  { id: 'Alchemy', label: 'Alchemy' },
                  { id: 'Cooking', label: 'Cooking' },
                  { id: 'Archery', label: 'Archery' },
                  { id: 'Tinkering', label: 'Tinkering' },
                  { id: 'Runecraft', label: 'Runecraft' },
                  { id: 'Fishing', label: 'Fishing & Taming' },
                  { id: 'Regional Fare', label: 'Regional Fare' },
                  { id: 'Survival', label: 'Survival' },
                ] as const
              ).map((cat) => (
                <button
                  key={cat.id}
                  type="button"
                  onClick={() => setSupplyCat(cat.id)}
                  className={`min-h-[32px] px-2.5 py-1 rounded border text-[11px] font-medium ${
                    supplyCat === cat.id
                      ? 'bg-[#c89b3c] text-[#111317] border-[#c89b3c] font-semibold'
                      : 'bg-[#111317] text-[#9aa0ac] border-[#252a34] hover:text-white'
                  }`}
                >
                  {cat.label}
                </button>
              ))}
            </div>
            {lastForgedBanner && (
              <div className="text-xs text-[#34d399] font-medium bg-[#10b981]/10 border border-[#10b981]/30 rounded px-3 py-2">
                {lastForgedBanner}
              </div>
            )}
            <div className="grid grid-cols-1 md:grid-cols-2 gap-3 sm:gap-4">
              {FIELD_CRAFT_RECIPES.filter((rec) => {
                if (supplyCat === 'all') return true;
                if (supplyCat === 'Fishing') {
                  return (
                    rec.categoryLabel === 'Fishing Bait' ||
                    rec.categoryLabel === 'Angler Fare' ||
                    rec.categoryLabel === 'Taming Lure'
                  );
                }
                if (supplyCat === 'Cooking') {
                  return rec.categoryLabel === 'Cooking' || rec.categoryLabel === 'Regional Fare';
                }
                return rec.categoryLabel === supplyCat;
              }).map((rec) => {
                const maxCraftable = rec.inputs.reduce((minAcc, inp) => {
                  const possible = Math.floor(getQty(inp.templateId) / Math.max(1, inp.qty));
                  return Math.min(minAcc, possible);
                }, 999);
                const safeMax = maxCraftable === 999 ? 0 : maxCraftable;
                const hasAll = safeMax >= 1;
                const skillOk = player.skills[rec.skillUsed] >= rec.minSkill;
                const ownedOut = getQty(rec.outputId);
                return (
                  <div
                    key={rec.id}
                    className="bg-[#111317] border border-[#272c38] rounded-md p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-3"
                  >
                    <div className="min-w-0 space-y-1">
                      <div className="flex items-center gap-2 text-sm font-semibold text-[#f5e6c4]">
                        <span className="truncate">
                          {rec.outputQty > 1 ? `${rec.outputQty}x ` : ''}
                          {rec.name}
                        </span>
                        <span className="text-[11px] font-normal text-[#8f96a3] shrink-0">
                          · {rec.categoryLabel}
                        </span>
                      </div>
                      <p className="text-xs text-[#9aa0ac] leading-snug">{rec.description}</p>
                      <div className="text-xs font-mono-num text-[#8f96a3]">
                        Needs:{' '}
                        {rec.inputs
                          .map((i) => {
                            const total = getQty(i.templateId);
                            const vQty = getVaultQty(i.templateId);
                            return `${i.qty}x ${i.name} (${total}${vQty > 0 ? ` [${vQty} vault]` : ''})`;
                          })
                          .join(' + ')}
                      </div>
                      <div className="text-xs font-mono-num text-[#c89b3c] capitalize">
                        Owned: {ownedOut} · {rec.skillUsed} {rec.minSkill}+
                      </div>
                    </div>
                    <div className="flex items-center gap-1.5 shrink-0">
                      <button
                        type="button"
                        disabled={!hasAll || !skillOk}
                        onClick={() => {
                          sfx.forge();
                          setLastForgedBanner(
                            `Crafted ${rec.outputQty > 1 ? `${rec.outputQty}x ` : ''}${rec.name}!`
                          );
                          onCraftSupply(rec, 1);
                        }}
                        className={`min-h-[40px] px-3 rounded text-xs font-semibold whitespace-nowrap ${
                          hasAll && skillOk
                            ? 'bg-[#c89b3c] text-[#111317] hover:bg-[#d9ac4b]'
                            : 'bg-[#222630] text-[#5c6370] cursor-not-allowed'
                        }`}
                      >
                        {!skillOk ? `Need ${rec.minSkill}` : 'x1'}
                      </button>
                      {skillOk && (
                        <>
                          <button
                            type="button"
                            disabled={safeMax < 5}
                            onClick={() => {
                              sfx.forge();
                              setLastForgedBanner(
                                `Crafted ${rec.outputQty * 5}x ${rec.name} (Batch x5)!`
                              );
                              onCraftSupply(rec, 5);
                            }}
                            className={`min-h-[40px] px-2.5 rounded text-xs font-semibold whitespace-nowrap ${
                              safeMax >= 5
                                ? 'bg-[#1e2430] border border-[#c89b3c]/60 text-[#f5e6c4] hover:bg-[#2a3142]'
                                : 'bg-[#191c24] text-[#4e5563] cursor-not-allowed'
                            }`}
                          >
                            x5
                          </button>
                          <button
                            type="button"
                            disabled={safeMax < 2}
                            onClick={() => {
                              const batch = Math.min(25, safeMax);
                              sfx.forge();
                              setLastForgedBanner(
                                `Crafted ${rec.outputQty * batch}x ${rec.name} (Batch x${batch})!`
                              );
                              onCraftSupply(rec, batch);
                            }}
                            className={`min-h-[40px] px-2.5 rounded text-xs font-semibold whitespace-nowrap ${
                              safeMax >= 2
                                ? 'bg-[#1e2430] border border-[#34d399]/50 text-[#34d399] hover:bg-[#22302c]'
                                : 'bg-[#191c24] text-[#4e5563] cursor-not-allowed'
                            }`}
                          >
                            Max{safeMax > 1 ? ` (${Math.min(25, safeMax)})` : ''}
                          </button>
                        </>
                      )}
                    </div>
                  </div>
                );
              })}
            </div>
          </div>
        ) : tab === 'smelt' ? (
          <div className="p-4 sm:p-6 overflow-y-auto grid grid-cols-1 md:grid-cols-2 gap-3 sm:gap-4 flex-1 content-start">
            {isField && (
              <div className="md:col-span-2 text-xs text-[#9aa0ac] bg-[#111317] border border-[#252a34] rounded px-3.5 py-2">
                Campfires smelt Copper &amp; Iron. Steel &amp; Mithril require an Anvil.
              </div>
            )}
            {lastForgedBanner && (
              <div className="md:col-span-2 text-xs text-[#34d399] font-medium bg-[#10b981]/10 border border-[#10b981]/30 rounded px-3 py-2">
                {lastForgedBanner}
              </div>
            )}
            {SMELT_RECIPES.map((rec) => {
              const maxSmeltable = rec.inputs.reduce((minAcc, inp) => {
                const possible = Math.floor(getQty(inp.templateId) / Math.max(1, inp.qty));
                return Math.min(minAcc, possible);
              }, 999);
              const safeMax = maxSmeltable === 999 ? 0 : maxSmeltable;
              const hasAll = safeMax >= 1;
              const skillOk = player.skills.blacksmithing >= rec.minSkill;
              const anvilBlocked = isField && (rec.id === 'smelt_steel' || rec.id === 'smelt_mithril');
              const canSmelt = hasAll && skillOk && !anvilBlocked;
              return (
                <div
                  key={rec.id}
                  className="bg-[#111317] border border-[#272c38] rounded-md p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-3"
                >
                  <div className="min-w-0">
                    <div className="text-sm font-semibold text-[#f5e6c4]">{rec.label}</div>
                    <div className="text-xs text-[#8f96a3] mt-1 font-mono-num">
                      Requires:{' '}
                      {rec.inputs
                        .map((i) => {
                          const total = getQty(i.templateId);
                          const vQty = getVaultQty(i.templateId);
                          return `${i.qty}x ${i.name} (${total}${vQty > 0 ? ` [${vQty} vault]` : ''})`;
                        })
                        .join(' + ')}
                    </div>
                    <div className="text-xs text-[#c89b3c] mt-1 font-mono-num">
                      Owned: {getQty(rec.outputId)} {rec.outputName} · Min {rec.minSkill}
                    </div>
                  </div>
                  <div className="flex items-center gap-1.5 shrink-0">
                    <button
                      type="button"
                      disabled={!canSmelt}
                      onClick={() => {
                        sfx.smelt();
                        setLastForgedBanner(`Smelted 1x ${rec.outputName}!`);
                        onSmelt(rec, 1);
                      }}
                      className={`min-h-[40px] px-3 rounded text-xs font-semibold whitespace-nowrap ${
                        canSmelt
                          ? 'bg-[#c89b3c] text-[#111317] hover:bg-[#d9ac4b]'
                          : 'bg-[#222630] text-[#5c6370] cursor-not-allowed'
                      }`}
                    >
                      {anvilBlocked ? 'Needs Anvil' : !skillOk ? `Need ${rec.minSkill}` : 'x1'}
                    </button>
                    {!anvilBlocked && skillOk && (
                      <>
                        <button
                          type="button"
                          disabled={safeMax < 5}
                          onClick={() => {
                            sfx.smelt();
                            setLastForgedBanner(`Smelted 5x ${rec.outputName} (Batch x5)!`);
                            onSmelt(rec, 5);
                          }}
                          className={`min-h-[40px] px-2.5 rounded text-xs font-semibold whitespace-nowrap ${
                            safeMax >= 5
                              ? 'bg-[#1e2430] border border-[#c89b3c]/60 text-[#f5e6c4] hover:bg-[#2a3142]'
                              : 'bg-[#191c24] text-[#4e5563] cursor-not-allowed'
                          }`}
                        >
                          x5
                        </button>
                        <button
                          type="button"
                          disabled={safeMax < 2}
                          onClick={() => {
                            const batch = Math.min(25, safeMax);
                            sfx.smelt();
                            setLastForgedBanner(`Smelted ${batch}x ${rec.outputName} (Batch x${batch})!`);
                            onSmelt(rec, batch);
                          }}
                          className={`min-h-[40px] px-2.5 rounded text-xs font-semibold whitespace-nowrap ${
                            safeMax >= 2
                              ? 'bg-[#1e2430] border border-[#34d399]/50 text-[#34d399] hover:bg-[#22302c]'
                              : 'bg-[#191c24] text-[#4e5563] cursor-not-allowed'
                          }`}
                        >
                          Max{safeMax > 1 ? ` (${Math.min(25, safeMax)})` : ''}
                        </button>
                      </>
                    )}
                  </div>
                </div>
              );
            })}
          </div>
        ) : tab === 'repair_runes' ? (() => {
          const equippedEntries = (Object.entries(player.equipment) as [EquipSlot, GameItem][]).filter(
            ([, item]) => Boolean(item)
          );
          const repairKitsOwned = getQty('repair_kit');
          const needsRepairCount = equippedEntries.filter(([, item]) => {
            const maxDur = item.maxDurability ?? 100;
            return (item.durability ?? maxDur) < maxDur;
          }).length;
          const packGear = player.inventory.filter(
            (i) => i.category === 'equipment' && !i.isUnidentified
          );
          const runestonesOwned = getQty('blank_runestone');
          const runeSkill = player.skills.runecraft ?? 0;
          const selectedRuneItem = player.equipment[runeTargetSlot];
          const isTargetWeapon = runeTargetSlot === 'weapon';

          return (
            <div className="p-4 sm:p-6 overflow-y-auto flex-1 space-y-5">
              {lastForgedBanner && (
                <div className="text-xs text-[#34d399] font-medium bg-[#10b981]/10 border border-[#10b981]/30 rounded px-3 py-2">
                  {lastForgedBanner}
                </div>
              )}

              {/* Section 1: Equipment Repair */}
              <div className="bg-[#111317] border border-[#272c38] rounded-md p-4 space-y-3">
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <div className="flex items-center gap-2">
                    <Wrench className="w-4 h-4 text-[#c89b3c]" />
                    <div>
                      <h3 className="text-sm font-bold text-[#f5e6c4]">
                        Equipment Durability &amp; Maintenance
                      </h3>
                      <p className="text-[11px] text-[#8f96a3]">
                        {isField
                          ? `Field repair uses 1 Whetstone Repair Kit (Owned: ${repairKitsOwned}). Anvils repair all gear free.`
                          : 'Anvil maintenance restores all equipped gear to full durability.'}
                      </p>
                    </div>
                  </div>
                  <button
                    type="button"
                    disabled={!onRepairAll || needsRepairCount === 0 || (isField && repairKitsOwned < 1)}
                    onClick={() => {
                      sfx.repair();
                      setLastForgedBanner('All equipped gear restored to 100% durability!');
                      onRepairAll?.();
                    }}
                    className={`min-h-[38px] px-3.5 rounded text-xs font-semibold whitespace-nowrap ${
                      onRepairAll && needsRepairCount > 0 && (!isField || repairKitsOwned >= 1)
                        ? 'bg-[#c89b3c] text-[#111317] hover:bg-[#d9ac4b]'
                        : 'bg-[#222630] text-[#5c6370] cursor-not-allowed'
                    }`}
                  >
                    {needsRepairCount === 0
                      ? 'All Gear Mint'
                      : isField
                      ? `Repair All (1 Kit)`
                      : `Anvil Repair All (${needsRepairCount})`}
                  </button>
                </div>

                {equippedEntries.length === 0 ? (
                  <div className="text-xs text-[#7d8492]">No equipment currently worn.</div>
                ) : (
                  <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-2">
                    {equippedEntries.map(([slotKey, eqItem]) => {
                      const maxDur = eqItem.maxDurability ?? 100;
                      const dur = eqItem.durability ?? maxDur;
                      const pct = Math.max(0, Math.min(100, Math.round((dur / maxDur) * 100)));
                      const worn = isItemWorn(eqItem);
                      return (
                        <div
                          key={slotKey}
                          className={`rounded border px-3 py-2 text-xs ${
                            worn
                              ? 'bg-[#231416] border-[#7f1d1d]'
                              : 'bg-[#161922] border-[#252a36]'
                          }`}
                        >
                          <div className="flex items-center justify-between gap-2">
                            <span className="font-medium text-[#e7e5e0] truncate">{eqItem.name}</span>
                            <span
                              className={`font-mono-num text-[11px] shrink-0 ${
                                worn ? 'text-[#f87171] font-bold' : 'text-[#8f96a3]'
                              }`}
                            >
                              {worn ? 'WORN' : `${dur}/${maxDur}`}
                            </span>
                          </div>
                          <div className="h-1.5 bg-[#0f1116] rounded overflow-hidden mt-1.5">
                            <div
                              className={`h-full ${
                                worn ? 'bg-[#ef4444]' : pct < 35 ? 'bg-[#f59e0b]' : 'bg-[#34d399]'
                              }`}
                              style={{ width: `${pct}%` }}
                            />
                          </div>
                        </div>
                      );
                    })}
                  </div>
                )}
              </div>

              {/* Section 2: Runecraft Etching */}
              <div className="bg-[#111317] border border-[#272c38] rounded-md p-4 space-y-3">
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <div className="flex items-center gap-2">
                    <Sparkles className="w-4 h-4 text-[#a78bfa]" />
                    <div>
                      <h3 className="text-sm font-bold text-[#f5e6c4]">
                        Runecraft Gear Etching (Runecraft {runeSkill.toFixed(1)})
                      </h3>
                      <p className="text-[11px] text-[#8f96a3]">
                        Inscribe permanent runes onto equipped gear using Carved Runestones (Owned: {runestonesOwned}).
                      </p>
                    </div>
                  </div>
                </div>

                <div className="flex flex-wrap gap-1.5">
                  {equippedEntries.map(([slotKey, eqItem]) => (
                    <button
                      key={slotKey}
                      type="button"
                      onClick={() => setRuneTargetSlot(slotKey)}
                      className={`px-2.5 py-1.5 rounded border text-xs ${
                        runeTargetSlot === slotKey
                          ? 'bg-[#211b33] border-[#a78bfa] text-[#f5e6c4]'
                          : 'bg-[#151820] border-[#252a34] text-[#9aa0ac]'
                      }`}
                    >
                      <span className="capitalize">{slotKey}:</span> {eqItem.name}
                      {eqItem.enchantment ? ' ★' : ''}
                    </button>
                  ))}
                </div>

                {!selectedRuneItem ? (
                  <div className="text-xs text-[#7d8492]">
                    Select an equipped gear slot above to etch a rune onto it.
                  </div>
                ) : (
                  <div className="grid grid-cols-1 md:grid-cols-2 gap-2.5">
                    {RUNE_ETCH_RECIPES.filter((r) =>
                      isTargetWeapon ? r.targetType === 'weapon' : r.targetType === 'armor'
                    ).map((rune) => {
                      const extraHave = rune.extraReagent
                        ? getQty(rune.extraReagent.templateId)
                        : 99;
                      const extraOk = !rune.extraReagent || extraHave >= rune.extraReagent.qty;
                      const skillOk = runeSkill >= rune.minRunecraft;
                      const canEtch =
                        !!onEtchRune && runestonesOwned >= 1 && extraOk && skillOk;
                      return (
                        <div
                          key={rune.id}
                          className="bg-[#151820] border border-[#2a3142] rounded px-3.5 py-3 flex items-center justify-between gap-2.5"
                        >
                          <div className="min-w-0 space-y-0.5">
                            <div className="text-xs font-bold text-[#e9d5ff] truncate">
                              {rune.name}
                            </div>
                            <div className="text-[11px] text-[#34d399]">{rune.enchantment.label}</div>
                            <div className="text-[10px] font-mono-num text-[#8f96a3]">
                              1x Carved Runestone ({runestonesOwned})
                              {rune.extraReagent
                                ? ` + ${rune.extraReagent.qty}x ${rune.extraReagent.name} (${extraHave})`
                                : ''}{' '}
                              · Runecraft {rune.minRunecraft}+
                            </div>
                          </div>
                          <button
                            type="button"
                            disabled={!canEtch}
                            onClick={() => {
                              sfx.alchemy();
                              setLastForgedBanner(
                                `Etched ${rune.name} onto ${selectedRuneItem.name}!`
                              );
                              onEtchRune?.(runeTargetSlot, rune.id);
                            }}
                            className={`min-h-[36px] px-3 rounded text-xs font-semibold shrink-0 ${
                              canEtch
                                ? 'bg-[#7c3aed] text-white hover:bg-[#8b5cf6]'
                                : 'bg-[#222630] text-[#5c6370] cursor-not-allowed'
                            }`}
                          >
                            {!skillOk ? `Need ${rune.minRunecraft}` : 'Etch'}
                          </button>
                        </div>
                      );
                    })}
                  </div>
                )}
              </div>

              {/* Section 3: Salvage Unused Gear */}
              <div className="bg-[#111317] border border-[#272c38] rounded-md p-4 space-y-3">
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <div className="flex items-center gap-2">
                    <Hammer className="w-4 h-4 text-[#fb923c]" />
                    <div>
                      <h3 className="text-sm font-bold text-[#f5e6c4]">Salvage Pack Equipment</h3>
                      <p className="text-[11px] text-[#8f96a3]">
                        Break down surplus Pack gear into ingots, timber, hides &amp; crafting XP. Pin (★) items to protect them.
                      </p>
                    </div>
                  </div>
                  {(() => {
                    const unlockedStandard = packGear.filter(
                      (g) => !g.locked && !g.isSuperior && !g.enchantment && (!g.quality || g.quality === 'Standard')
                    );
                    if (unlockedStandard.length === 0 || !onSalvageBatch) return null;
                    return (
                      <button
                        type="button"
                        onClick={() => {
                          sfx.smelt();
                          setLastForgedBanner(
                            `Salvaged ${unlockedStandard.length} unlocked Standard gear piece${unlockedStandard.length > 1 ? 's' : ''}!`
                          );
                          onSalvageBatch(unlockedStandard);
                        }}
                        className="min-h-[36px] px-3 rounded text-xs font-semibold bg-[#291e1a] border border-[#c2410c] text-[#fdba74] hover:brightness-125"
                      >
                        Salvage All Unlocked Standard ({unlockedStandard.length})
                      </button>
                    );
                  })()}
                </div>
                {packGear.length === 0 ? (
                  <div className="text-xs text-[#7d8492]">
                    No spare unequipped gear in your Pack to salvage.
                  </div>
                ) : (
                  <div className="grid grid-cols-1 md:grid-cols-2 gap-2">
                    {packGear.map((item) => {
                      const preview = rollGearSalvage(item);
                      const isLocked = !!item.locked;
                      return (
                        <div
                          key={item.id}
                          className={`bg-[#151820] border rounded px-3 py-2 flex items-center justify-between gap-2 ${
                            isLocked ? 'border-[#c89b3c]/45' : 'border-[#252a34]'
                          }`}
                        >
                          <div className="min-w-0">
                            <div className="text-xs font-semibold text-[#e7e5e0] truncate flex items-center gap-1.5">
                              {isLocked && <span className="text-[#fbbf24]">★</span>}
                              <span className="truncate">{item.name}</span>
                            </div>
                            <div className="text-[10px] text-[#8f96a3] truncate">
                              Returns ~{preview.items.map((x) => `${x.quantity}x ${x.name}`).join(', ')}
                            </div>
                          </div>
                          <div className="flex items-center gap-1.5 shrink-0">
                            {onToggleLockItem && (
                              <button
                                type="button"
                                onClick={() => onToggleLockItem(item.id)}
                                title={isLocked ? 'Unlock item' : 'Lock item against salvage & sale'}
                                className={`min-h-[34px] px-2 rounded border text-xs ${
                                  isLocked
                                    ? 'bg-[#2a2415] border-[#c89b3c] text-[#fbbf24]'
                                    : 'bg-[#191d26] border-[#2d3340] text-[#7d8492] hover:text-[#e7e5e0]'
                                }`}
                              >
                                ★
                              </button>
                            )}
                            <button
                              type="button"
                              disabled={!onSalvageItem || isLocked}
                              onClick={() => {
                                sfx.smelt();
                                setLastForgedBanner(`Salvaged ${item.name} for materials!`);
                                onSalvageItem?.(item);
                              }}
                              className={`min-h-[34px] px-3 rounded text-xs font-semibold shrink-0 ${
                                isLocked
                                  ? 'bg-[#1d2028] text-[#5c6370] cursor-not-allowed'
                                  : 'bg-[#291e1a] border border-[#7c2d12] text-[#fdba74] hover:brightness-125'
                              }`}
                            >
                              {isLocked ? 'Locked' : 'Salvage'}
                            </button>
                          </div>
                        </div>
                      );
                    })}
                  </div>
                )}
              </div>
            </div>
          );
        })() : (
          <div className="flex-1 overflow-y-auto grid grid-cols-1 lg:grid-cols-12 min-h-0">
            {/* Left column: Blueprint Selection */}
            <div
              className={`${
                mobileStep === 'blueprint' ? 'block' : 'hidden lg:block'
              } lg:col-span-4 lg:border-r border-[#272c38] p-4 space-y-3 lg:overflow-y-auto lg:max-h-[65vh]`}
            >
              <div className="flex flex-wrap gap-1.5">
                {(
                  [
                    { id: 'all', label: 'All' },
                    { id: 'head', label: 'Head' },
                    { id: 'chest', label: 'Chest' },
                    { id: 'arms', label: 'Arms' },
                    { id: 'legs', label: 'Legs' },
                    { id: 'cloak', label: 'Cloak' },
                    { id: 'weapon', label: 'Weapon' },
                    { id: 'offhand', label: 'Offhand' },
                    { id: 'necklace', label: 'Necklace' },
                    { id: 'bracelet', label: 'Bracelet' },
                    { id: 'ring', label: 'Ring' },
                  ] as const
                ).map((s) => (
                  <button
                    key={s.id}
                    type="button"
                    onClick={() => setFilterSlot(s.id)}
                    className={`min-h-[34px] px-2.5 text-[11px] rounded border ${
                      filterSlot === s.id
                        ? 'bg-[#232834] border-[#c89b3c] text-[#f5e6c4]'
                        : 'bg-[#111317] border-[#252a34] text-[#8f96a3]'
                    }`}
                  >
                    {s.label}
                  </button>
                ))}
              </div>

              <div className="space-y-2">
                {filteredBlueprints.length === 0 ? (
                  <div className="text-xs text-[#8f96a3] bg-[#111317] border border-[#232834] rounded p-3">
                    No Tailoring blueprints for this slot.
                  </div>
                ) : (
                  filteredBlueprints.map((item) => {
                    const realIdx = FORGE_BLUEPRINTS.findIndex((b) => b.archetype === item.archetype);
                    const active = FORGE_BLUEPRINTS[realIdx]?.archetype === bp.archetype;
                    const itemMat = item.allowedMaterials.includes(materialId)
                      ? materialId
                      : item.allowedMaterials[0];
                    const itemRanges = getBlueprintAttributeRanges(item.archetype, itemMat, style, 1);
                    const statBadge =
                      itemRanges.normalMaxDmg[1] > 0
                        ? `Min ${itemRanges.normalMinDmg[0]}–${itemRanges.normalMinDmg[1]} / Max ${itemRanges.normalMaxDmg[0]}–${itemRanges.normalMaxDmg[1]} DMG`
                        : itemRanges.normalMagic[1] > itemRanges.normalArmor[1]
                        ? `${itemRanges.normalMagic[0]}–${itemRanges.normalMagic[1]} MAG`
                        : `${itemRanges.normalArmor[0]}–${itemRanges.normalArmor[1]} DEF`;
                    return (
                      <button
                        key={item.archetype}
                        type="button"
                        onClick={() => setSelectedBlueprintIdx(realIdx)}
                        className={`w-full min-h-[52px] text-left px-3.5 py-2.5 rounded border transition-colors flex items-center justify-between gap-2 ${
                          active
                            ? 'bg-[#222733] border-[#c89b3c] text-[#f5e6c4]'
                            : 'bg-[#111317] border-[#232834] text-[#b4bac4] hover:border-[#394052]'
                        }`}
                      >
                        <div className="min-w-0">
                          <div className="text-sm font-medium truncate">{item.name}</div>
                          <div className="text-xs text-[#8f96a3] capitalize">
                            {item.slot === 'arms' ? 'Arms / Hands' : item.slot} · {item.craftSkill}
                          </div>
                        </div>
                        <span className="text-[11px] font-mono-num text-[#c89b3c] text-right shrink-0">
                          {statBadge}
                        </span>
                      </button>
                    );
                  })
                )}
              </div>
              {isField && (
                <p className="text-[11px] text-[#8f96a3] pt-1">
                  Metal gear requires an Anvil.
                </p>
              )}
            </div>

            {/* Middle column: Customization Controls */}
            <div
              className={`${
                mobileStep === 'customize' ? 'block' : 'hidden lg:block'
              } lg:col-span-5 lg:border-r border-[#272c38] p-4 sm:p-5 space-y-4 lg:overflow-y-auto lg:max-h-[65vh]`}
            >
              <div>
                <div className="text-xs font-medium text-[#a6acb8] mb-2">Material</div>
                <div className="grid grid-cols-2 sm:grid-cols-3 gap-2">
                  {bp.allowedMaterials.map((mId) => {
                    const m = MATERIALS[mId];
                    const resId = MATERIAL_TO_RESOURCE_ID[mId];
                    const owned = getQty(resId);
                    const locked = relevantSkill < m.skillRequired;
                    const active = effectiveMat === mId;
                    const matOdds = getCraftingMasteryOdds(relevantSkill, m.skillRequired);
                    return (
                      <button
                        key={mId}
                        type="button"
                        onClick={() => setMaterialId(mId)}
                        className={`min-h-[56px] p-2.5 rounded border text-left transition-colors ${
                          active
                            ? 'bg-[#222733] border-[#c89b3c]'
                            : 'bg-[#111317] border-[#252a34] hover:border-[#3b4252]'
                        }`}
                      >
                        <div className="flex items-center gap-2">
                          <span
                            className="w-3 h-3 rounded-sm shrink-0"
                            style={{ backgroundColor: m.primaryColor }}
                          />
                          <span className="text-xs font-semibold text-[#e7e5e0] truncate">
                            {m.name}
                          </span>
                        </div>
                        <div className="text-[11px] font-mono-num mt-1 text-[#8f96a3]">
                          {locked ? `Need ${m.skillRequired} Skill` : `Have ${owned}/${bp.costQty}`}
                        </div>
                        {!locked && matOdds.tierSteps > 0 && (
                          <div className="text-[10px] font-mono-num mt-0.5 text-[#34d399]">
                            +{matOdds.overLevelPct}% ({Math.round(matOdds.superiorChance * 100)}% Sup
                            {matOdds.enchantChance > 0
                              ? ` · ${Math.round(matOdds.enchantChance * 100)}% Ench`
                              : ''}
                            )
                          </div>
                        )}
                      </button>
                    );
                  })}
                </div>
              </div>

              <div>
                <div className="text-xs font-medium text-[#a6acb8] mb-2">Profile</div>
                <div className="grid grid-cols-2 gap-2">
                  {VISUAL_STYLES.map((vs) => (
                    <button
                      key={vs.id}
                      type="button"
                      onClick={() => setStyle(vs.id)}
                      className={`min-h-[52px] p-2.5 rounded border text-left ${
                        style === vs.id
                          ? 'bg-[#222733] border-[#c89b3c] text-[#f5e6c4]'
                          : 'bg-[#111317] border-[#252a34] text-[#9aa0ac]'
                      }`}
                    >
                      <div className="text-xs font-semibold">{vs.name}</div>
                      <div className="text-[11px] text-[#7c8391]">{vs.desc}</div>
                    </button>
                  ))}
                </div>
              </div>

              <div>
                <div className="text-xs font-medium text-[#a6acb8] mb-2">Trim</div>
                <div className="flex flex-wrap gap-2">
                  {TRIM_STYLES.map((t) => (
                    <button
                      key={t.id}
                      type="button"
                      onClick={() => setTrim(t.id)}
                      className={`min-h-[44px] px-3 py-1.5 text-xs rounded border flex items-center gap-1.5 ${
                        trim === t.id
                          ? 'bg-[#222733] border-[#c89b3c] text-[#f5e6c4]'
                          : 'bg-[#111317] border-[#252a34] text-[#9aa0ac]'
                      }`}
                    >
                      <span
                        className="w-2.5 h-2.5 rounded-sm"
                        style={{ backgroundColor: t.color }}
                      />
                      <span>{t.name}</span>
                    </button>
                  ))}
                </div>
              </div>

              <div>
                <div className="text-xs font-medium text-[#a6acb8] mb-2">Dye</div>
                <div className="flex flex-wrap gap-2">
                  {DYE_PALETTE.map((d) => (
                    <button
                      key={d.hex}
                      type="button"
                      onClick={() => setDyeColor(d.hex)}
                      title={d.name}
                      className={`min-h-[44px] px-3 py-1.5 rounded border text-xs flex items-center gap-1.5 ${
                        dyeColor === d.hex
                          ? 'border-[#c89b3c] bg-[#222733] text-[#f5e6c4]'
                          : 'border-[#252a34] bg-[#111317] text-[#9aa0ac]'
                      }`}
                    >
                      <span className="w-3 h-3 rounded-sm" style={{ backgroundColor: d.hex }} />
                      <span>{d.name}</span>
                    </button>
                  ))}
                </div>
              </div>

              <div>
                <label className="block text-xs font-medium text-[#a6acb8] mb-1.5">
                  Custom Name
                </label>
                <input
                  type="text"
                  maxLength={28}
                  value={customName}
                  onChange={(e) => setCustomName(e.target.value)}
                  placeholder={`${matDef.name} ${bp.name} (optional)`}
                  className="w-full min-h-[44px] bg-[#111317] border border-[#2d3340] rounded px-3 py-2 text-sm text-[#e7e5e0] focus:outline-none focus:border-[#c89b3c]"
                />
              </div>
            </div>

            {/* Right column: Live Visual Preview & Craft Action */}
            <div
              className={`${
                mobileStep === 'preview' ? 'flex' : 'hidden lg:flex'
              } lg:col-span-3 p-4 sm:p-5 flex-col justify-between bg-[#13161c]`}
            >
              <div className="space-y-3.5">
                <div className="text-xs font-medium text-[#a6acb8] text-center">
                  Preview
                </div>

                <div className="bg-[#0f1115] border border-[#272c38] rounded-md p-3 flex flex-col items-center">
                  <CharacterPaperdollCanvas
                    appearance={player.appearance}
                    equipment={previewEquipment}
                    width={148}
                    height={156}
                    pixelSize={5.5}
                  />
                  <div className="mt-2 flex items-center gap-3 border-t border-[#20242e] pt-2 w-full justify-center">
                    <ItemPixelCanvas visuals={previewVisuals} size={48} pixelSize={2.6} />
                    <div className="text-xs">
                      <div className="font-semibold text-[#f5e6c4] max-w-[140px] truncate">
                        {customName.trim() || `${matDef.name} ${bp.name}`}
                      </div>
                      <div className="text-[#8f96a3] capitalize">{bp.slot}</div>
                    </div>
                  </div>
                </div>

                <div className="space-y-1.5 text-xs font-mono-num">
                  {hasWeaponRange && (
                    <>
                      <div className="flex justify-between text-[#b4bac4]">
                        <span>Base Min Damage</span>
                        <span className="text-[#e7e5e0]">
                          {attrRanges.normalMinDmg[0]}–{attrRanges.normalMinDmg[1]} DMG
                        </span>
                      </div>
                      <div className="flex justify-between text-[#b4bac4]">
                        <span>Base Max Damage</span>
                        <span className="text-[#e7e5e0]">
                          {attrRanges.normalMaxDmg[0]}–{attrRanges.normalMaxDmg[1]} DMG
                        </span>
                      </div>
                    </>
                  )}
                  {hasArmorRange && (
                    <div className="flex justify-between text-[#b4bac4]">
                      <span>Base Defense</span>
                      <span className="text-[#e7e5e0]">
                        {attrRanges.normalArmor[0]}–{attrRanges.normalArmor[1]} DEF
                      </span>
                    </div>
                  )}
                  {hasMagicRange && (
                    <div className="flex justify-between text-[#b4bac4]">
                      <span>Base Arcane</span>
                      <span className="text-[#60a5fa]">
                        +{attrRanges.normalMagic[0]}–{attrRanges.normalMagic[1]} MAG
                      </span>
                    </div>
                  )}
                  {projCrit > 0 && (
                    <div className="flex justify-between text-[#b4bac4]">
                      <span>Crit Bonus</span>
                      <span className="text-[#f59e0b]">+{Math.round(projCrit * 100)}%</span>
                    </div>
                  )}
                  <div className="flex justify-between text-[#b4bac4]">
                    <span>Item Weight</span>
                    <span className="text-[#cbd0da]">{previewWeight.toFixed(1)} lb</span>
                  </div>

                  {/* Craft Mastery */}
                  <div className="mt-2 pt-2 border-t border-[#232834] space-y-1">
                    <div className="flex justify-between items-center text-[#b4bac4]">
                      <span className="flex items-center gap-1">
                        <span>Skill Mastery</span>
                        <button
                          type="button"
                          onClick={() => setShowMasteryInfo((v) => !v)}
                          aria-label="Toggle mastery rules"
                          title="Crafting mastery odds info"
                          className={`p-0.5 rounded transition-colors ${
                            showMasteryInfo ? 'text-[#f5e6c4] bg-[#232938]' : 'text-[#6c7484] hover:text-[#cbd0da]'
                          }`}
                        >
                          <Info className="w-3 h-3" />
                        </button>
                      </span>
                      <span
                        className={
                          masteryOdds.tierSteps >= 2
                            ? 'text-[#a78bfa] font-semibold'
                            : masteryOdds.tierSteps >= 1
                            ? 'text-[#34d399] font-semibold'
                            : 'text-[#8f96a3]'
                        }
                      >
                        {meetsSkill
                          ? `+${masteryOdds.overLevelPct}%`
                          : `Need ${matDef.skillRequired}`}
                      </span>
                    </div>
                    {showMasteryInfo && (
                      <div className="text-[11px] font-sans text-[#9aa0ac] bg-[#0f1218] border border-[#232936] rounded px-2 py-1.5 leading-snug">
                        Every +15% skill above requirement boosts Superior odds; +30% unlocks Minor Enchantments.
                      </div>
                    )}
                    <div className="flex justify-between text-[#b4bac4]">
                      <span>Superior</span>
                      <span
                        className={
                          masteryOdds.superiorChance > 0
                            ? 'text-[#34d399] font-semibold'
                            : 'text-[#6c7382]'
                        }
                      >
                        {masteryOdds.superiorChance > 0
                          ? `${Math.round(masteryOdds.superiorChance * 100)}%`
                          : 'At +15%'}
                      </span>
                    </div>
                    {masteryOdds.superiorChance > 0 && (
                      <div className="flex justify-between text-[11px] text-[#8f96a3]">
                        <span>Superior Roll</span>
                        <span className="text-[#f5e6c4]">
                          {hasWeaponRange
                            ? `${attrRanges.superiorMinDmg[0]}–${attrRanges.superiorMinDmg[1]} / ${attrRanges.superiorMaxDmg[0]}–${attrRanges.superiorMaxDmg[1]}`
                            : hasArmorRange
                            ? `${attrRanges.superiorArmor[0]}–${attrRanges.superiorArmor[1]} DEF`
                            : `+${attrRanges.superiorMagic[0]}–${attrRanges.superiorMagic[1]} MAG`}
                        </span>
                      </div>
                    )}
                    <div className="flex justify-between text-[#b4bac4]">
                      <span>Minor Enchant</span>
                      <span
                        className={
                          masteryOdds.enchantChance > 0
                            ? 'text-[#a78bfa] font-semibold'
                            : 'text-[#6c7382]'
                        }
                      >
                        {masteryOdds.enchantChance > 0
                          ? `${Math.round(masteryOdds.enchantChance * 100)}%`
                          : 'At +30%'}
                      </span>
                    </div>
                  </div>

                  <div className="flex justify-between text-[#b4bac4] pt-1 border-t border-[#232834]">
                    <span>Materials</span>
                    <span className={hasResources ? 'text-[#10b981]' : 'text-[#ef4444]'}>
                      {bp.costQty}x {matDef.name} ({primaryOwned})
                    </span>
                  </div>
                  {bp.secondaryRes && (
                    <div className="flex justify-between text-[#b4bac4]">
                      <span>Secondary</span>
                      <span
                        className={
                          secOwned >= bp.secondaryRes.qty ? 'text-[#10b981]' : 'text-[#ef4444]'
                        }
                      >
                        {bp.secondaryRes.qty}x {bp.secondaryRes.name} ({secOwned})
                      </span>
                    </div>
                  )}
                </div>

                <label className="flex items-center gap-2.5 min-h-[44px] text-xs text-[#a6acb8] cursor-pointer">
                  <input
                    type="checkbox"
                    checked={autoEquip}
                    onChange={(e) => setAutoEquip(e.target.checked)}
                    className="accent-[#c89b3c] w-4 h-4"
                  />
                  <span>Auto-equip crafted item</span>
                </label>

                {lastForgedBanner && (
                  <div className="text-xs text-[#10b981] bg-[#10b981]/10 border border-[#10b981]/30 rounded p-2 text-center">
                    {lastForgedBanner}
                  </div>
                )}
              </div>

              <button
                type="button"
                disabled={!canForge}
                onClick={handleForge}
                className={`mt-4 w-full min-h-[48px] py-2.5 rounded-md text-sm font-semibold transition-colors hidden lg:block ${
                  canForge
                    ? 'bg-[#c89b3c] text-[#111317] hover:bg-[#d9ac4b]'
                    : 'bg-[#222630] text-[#5c6370] cursor-not-allowed'
                }`}
              >
                {!meetsSkill
                  ? `Requires ${matDef.skillRequired} ${bp.craftSkill}`
                  : !hasResources
                  ? 'Missing Materials'
                  : 'Forge Item'}
              </button>
            </div>
          </div>
        )}

        {/* Sticky Mobile Action Footer for Forge Tab */}
        {tab === 'forge' && (
          <div className="lg:hidden px-4 py-3 bg-[#13161c] border-t border-[#272c38] flex items-center justify-between gap-3 shrink-0">
            <div className="min-w-0">
              <div className="text-xs font-semibold text-[#f5e6c4] truncate">
                {customName.trim() || `${matDef.name} ${bp.name}`}
              </div>
              <div className="text-[11px] font-mono-num text-[#8f96a3] truncate">
                {hasWeaponRange
                  ? `Min ${attrRanges.normalMinDmg[0]}–${attrRanges.normalMinDmg[1]} / Max ${attrRanges.normalMaxDmg[0]}–${attrRanges.normalMaxDmg[1]} DMG`
                  : `${attrRanges.normalArmor[0]}–${attrRanges.normalArmor[1]} DEF`}{' '}
                · {primaryOwned}/{bp.costQty} {matDef.name}
              </div>
            </div>
            <div className="flex items-center gap-2 shrink-0">
              {mobileStep !== 'preview' && (
                <button
                  type="button"
                  onClick={() =>
                    setMobileStep(mobileStep === 'blueprint' ? 'customize' : 'preview')
                  }
                  className="min-h-[44px] px-3.5 rounded-md border border-[#343a48] bg-[#1d222c] text-xs font-semibold text-[#e7e5e0]"
                >
                  Next
                </button>
              )}
              <button
                type="button"
                disabled={!canForge}
                onClick={handleForge}
                className={`min-h-[44px] px-4 rounded-md text-xs font-semibold whitespace-nowrap ${
                  canForge
                    ? 'bg-[#c89b3c] text-[#111317]'
                    : 'bg-[#222630] text-[#5c6370] cursor-not-allowed'
                }`}
              >
                {!meetsSkill
                  ? `Need ${matDef.skillRequired}`
                  : !hasResources
                  ? 'No Mats'
                  : 'Forge Item'}
              </button>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
