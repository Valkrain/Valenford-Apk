import { useState } from 'react';
import { Archive, ArrowLeftRight, Package, X } from 'lucide-react';
import {
  getEncumbranceInfo,
  getInventoryWeight,
  getItemDamageRange,
  getItemUnitWeight,
  getPlayerMaxCarryWeight,
  isItemWorn,
} from '../game/data';
import { GameItem, PlayerState } from '../game/types';
import { ItemPixelCanvas } from './PaperdollCanvas';

interface BankModalProps {
  player: PlayerState;
  onClose: () => void;
  onDeposit: (itemId: string, qty: number) => void;
  onWithdraw: (itemId: string, qty: number) => void;
  onDepositAllMaterials?: () => void;
  onDepositMatchingStacks?: () => void;
  onToggleLockItem?: (itemId: string) => void;
}

export function BankModal({
  player,
  onClose,
  onDeposit,
  onWithdraw,
  onDepositAllMaterials,
  onDepositMatchingStacks,
  onToggleLockItem,
}: BankModalProps) {
  const [filter, setFilter] = useState<'all' | 'equipment' | 'consumable' | 'resource'>('all');

  const bankItems = player.bankItems ?? [];
  const packWeight = getInventoryWeight(player.inventory);
  const maxCarryWeight = getPlayerMaxCarryWeight(player);
  const encInfo = getEncumbranceInfo(packWeight, maxCarryWeight, player.skills.athletics ?? 0);

  const matchesFilter = (item: GameItem) => {
    if (filter === 'all') return true;
    return item.category === filter;
  };

  const packFiltered = player.inventory.filter((i) => i.category !== 'quest' && matchesFilter(i));
  const bankFiltered = bankItems.filter(matchesFilter);

  const unlockedMaterialCount = player.inventory.filter(
    (i) => !i.locked && i.category === 'resource'
  ).length;
  const vaultTemplateIds = new Set(bankItems.filter((b) => b.stackable).map((b) => b.templateId));
  const matchingStackCount = player.inventory.filter(
    (i) => !i.locked && i.stackable && i.category !== 'quest' && vaultTemplateIds.has(i.templateId)
  ).length;

  const renderItemMeta = (item: GameItem) => {
    const [minDmg, maxDmg] = getItemDamageRange(item);
    const unitWt = getItemUnitWeight(item);
    return [
      `${unitWt.toFixed(1)} lb${item.quantity > 1 ? ` (${(unitWt * item.quantity).toFixed(1)} total)` : ''}`,
      isItemWorn(item) ? 'Worn (-30%)' : '',
      maxDmg > 0 ? `${minDmg}–${maxDmg} DMG` : '',
      item.armor ? `+${item.armor} DEF` : '',
      item.magicBonus ? `+${item.magicBonus} MAG` : '',
      item.enchantment?.label ?? '',
    ]
      .filter(Boolean)
      .join(' · ');
  };

  return (
    <div
      className="fixed inset-0 z-50 bg-black/75 flex items-end sm:items-center justify-center p-0 sm:p-4"
      onClick={(e) => {
        if (e.target === e.currentTarget) onClose();
      }}
    >
      <div className="w-full max-w-5xl bg-[#161920] border border-[#343a48] rounded-t-2xl sm:rounded-lg shadow-2xl flex flex-col max-h-[92dvh] sm:max-h-[86vh] overflow-hidden">
        {/* Header */}
        <div className="px-4 sm:px-5 py-3 border-b border-[#272c38] flex flex-wrap items-center justify-between gap-3 shrink-0">
          <div className="flex items-center gap-2.5 min-w-0">
            <div className="w-8 h-8 rounded bg-[#c89b3c]/15 border border-[#c89b3c]/40 flex items-center justify-center shrink-0">
              <Archive className="w-4 h-4 text-[#c89b3c]" />
            </div>
            <div className="min-w-0">
              <h2 className="text-base sm:text-lg font-bold text-[#f5e6c4] truncate">
                Valenford Guild Vault &amp; Courier Chest
              </h2>
              <div className="text-[11px] font-mono-num text-[#8f96a3] flex items-center gap-3 flex-wrap">
                <span>
                  Pack Weight:{' '}
                  <span style={{ color: encInfo.color }} className="font-semibold">
                    {packWeight.toFixed(1)} / {maxCarryWeight} lb ({encInfo.label})
                  </span>
                </span>
                <span>Vault Stacks: {bankItems.length}</span>
              </div>
            </div>
          </div>

          <div className="flex items-center gap-2">
            <div className="flex items-center gap-1 bg-[#111317] p-1 rounded border border-[#252a34] text-[11px]">
              {(
                [
                  { id: 'all', label: 'All' },
                  { id: 'equipment', label: 'Gear' },
                  { id: 'consumable', label: 'Supplies' },
                  { id: 'resource', label: 'Materials' },
                ] as const
              ).map((f) => (
                <button
                  key={f.id}
                  type="button"
                  onClick={() => setFilter(f.id)}
                  className={`px-2.5 py-1 rounded font-medium ${
                    filter === f.id ? 'bg-[#c89b3c] text-[#111317]' : 'text-[#8f96a3] hover:text-white'
                  }`}
                >
                  {f.label}
                </button>
              ))}
            </div>
            <button
              type="button"
              onClick={onClose}
              aria-label="Close vault"
              className="min-w-[40px] min-h-[40px] flex items-center justify-center rounded hover:bg-[#252a34] text-[#a6acb8] hover:text-white"
            >
              <X className="w-4 h-4" />
            </button>
          </div>
        </div>

        {/* Quick One-Click Vault Toolbar */}
        {(onDepositAllMaterials || onDepositMatchingStacks) && (
          <div className="px-4 sm:px-5 py-2.5 bg-[#12151c] border-b border-[#252a34] flex flex-wrap items-center justify-between gap-2 shrink-0">
            <span className="text-xs text-[#9aa0ac]">
              Quick Vault Actions (skips ★ locked items · Anvils craft directly from Vault):
            </span>
            <div className="flex flex-wrap items-center gap-2">
              {onDepositAllMaterials && (
                <button
                  type="button"
                  disabled={unlockedMaterialCount === 0}
                  onClick={onDepositAllMaterials}
                  className={`min-h-[34px] px-3 rounded text-xs font-semibold border ${
                    unlockedMaterialCount > 0
                      ? 'bg-[#241f18] border-[#c89b3c]/60 text-[#f5e6c4] hover:bg-[#30291e]'
                      : 'bg-[#191c24] border-[#252a34] text-[#4e5563] cursor-not-allowed'
                  }`}
                >
                  Store All Raw Materials ({unlockedMaterialCount})
                </button>
              )}
              {onDepositMatchingStacks && (
                <button
                  type="button"
                  disabled={matchingStackCount === 0}
                  onClick={onDepositMatchingStacks}
                  className={`min-h-[34px] px-3 rounded text-xs font-semibold border ${
                    matchingStackCount > 0
                      ? 'bg-[#172824] border-[#10b981]/50 text-[#34d399] hover:bg-[#1e352f]'
                      : 'bg-[#191c24] border-[#252a34] text-[#4e5563] cursor-not-allowed'
                  }`}
                >
                  Restock Existing Vault Stacks ({matchingStackCount})
                </button>
              )}
            </div>
          </div>
        )}

        {/* Two Columns: Pack | Vault */}
        <div className="flex-1 overflow-y-auto grid grid-cols-1 md:grid-cols-2 min-h-0">
          {/* Adventurer Pack */}
          <div className="p-4 border-b md:border-b-0 md:border-r border-[#272c38] space-y-2.5 overflow-y-auto max-h-[45vh] md:max-h-[68vh]">
            <div className="flex items-center justify-between text-xs font-semibold text-[#cbd0da]">
              <span className="flex items-center gap-1.5">
                <Package className="w-3.5 h-3.5 text-[#c89b3c]" />
                <span>Adventurer Pack ({packFiltered.length})</span>
              </span>
              <span className="text-[11px] text-[#8f96a3] font-normal">Store heavy ingots &amp; spare gear</span>
            </div>

            {packFiltered.length === 0 ? (
              <div className="text-xs text-[#7d8492] bg-[#111317] border border-dashed border-[#262c38] rounded p-6 text-center">
                No transferable items in Pack for this filter.
              </div>
            ) : (
              packFiltered.map((item) => {
                const isLocked = !!item.locked;
                return (
                  <div
                    key={item.id}
                    className={`bg-[#111317] border rounded px-3 py-2.5 flex items-center justify-between gap-2.5 ${
                      isLocked ? 'border-[#c89b3c]/45' : 'border-[#252a34]'
                    }`}
                  >
                    <div className="flex items-center gap-2.5 min-w-0">
                      {item.visuals && <ItemPixelCanvas visuals={item.visuals} size={32} pixelSize={1.8} />}
                      <div className="min-w-0">
                        <div className="text-xs font-semibold text-[#e7e5e0] truncate flex items-center gap-1.5">
                          {isLocked && <span className="text-[#fbbf24]">★</span>}
                          <span className="truncate">
                            {item.name}
                            {item.quantity > 1 ? ` x${item.quantity}` : ''}
                          </span>
                        </div>
                        <div className="text-[11px] text-[#8f96a3] truncate">{renderItemMeta(item)}</div>
                      </div>
                    </div>
                    <div className="flex items-center gap-1.5 shrink-0">
                      {onToggleLockItem && (
                        <button
                          type="button"
                          onClick={() => onToggleLockItem(item.id)}
                          title={isLocked ? 'Unlock item' : 'Lock item against bulk deposit'}
                          className={`min-h-[34px] px-2 rounded border text-[11px] ${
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
                        onClick={() => onDeposit(item.id, 1)}
                        className="min-h-[34px] px-2.5 rounded text-[11px] font-semibold bg-[#202634] border border-[#364056] text-[#cbd0da] hover:border-[#c89b3c] hover:text-white"
                      >
                        Store 1
                      </button>
                      {item.quantity >= 5 && (
                        <button
                          type="button"
                          onClick={() => onDeposit(item.id, 5)}
                          className="min-h-[34px] px-2 rounded text-[11px] font-semibold bg-[#1e2430] border border-[#364056] text-[#f5e6c4] hover:border-[#c89b3c]"
                        >
                          x5
                        </button>
                      )}
                      {item.quantity > 1 && (
                        <button
                          type="button"
                          onClick={() => onDeposit(item.id, item.quantity)}
                          className="min-h-[34px] px-2.5 rounded text-[11px] font-semibold bg-[#c89b3c] text-[#111317] hover:brightness-110"
                        >
                          All
                        </button>
                      )}
                    </div>
                  </div>
                );
              })
            )}
          </div>

          {/* Guild Vault Storage */}
          <div className="p-4 space-y-2.5 overflow-y-auto max-h-[45vh] md:max-h-[68vh] bg-[#13161c]">
            <div className="flex items-center justify-between text-xs font-semibold text-[#f5e6c4]">
              <span className="flex items-center gap-1.5">
                <ArrowLeftRight className="w-3.5 h-3.5 text-[#34d399]" />
                <span>Vault Storage ({bankFiltered.length})</span>
              </span>
              <span className="text-[11px] text-[#8f96a3] font-normal">Shared across all Guild vaults</span>
            </div>

            {bankFiltered.length === 0 ? (
              <div className="text-xs text-[#7d8492] bg-[#0f1116] border border-dashed border-[#262c38] rounded p-6 text-center">
                Your Guild Vault is empty. Store ore, spare blades, and trophies here weight-free.
              </div>
            ) : (
              bankFiltered.map((item) => (
                <div
                  key={item.id}
                  className="bg-[#0f1116] border border-[#2a3140] rounded px-3 py-2.5 flex items-center justify-between gap-2.5"
                >
                  <div className="flex items-center gap-2.5 min-w-0">
                    {item.visuals && <ItemPixelCanvas visuals={item.visuals} size={32} pixelSize={1.8} />}
                    <div className="min-w-0">
                      <div className="text-xs font-semibold text-[#f5e6c4] truncate">
                        {item.name}
                        {item.quantity > 1 ? ` x${item.quantity}` : ''}
                      </div>
                      <div className="text-[11px] text-[#8f96a3] truncate">{renderItemMeta(item)}</div>
                    </div>
                  </div>
                  <div className="flex items-center gap-1.5 shrink-0">
                    <button
                      type="button"
                      onClick={() => onWithdraw(item.id, 1)}
                      className="min-h-[34px] px-2.5 rounded text-[11px] font-semibold bg-[#172822] border border-[#1f4b3c] text-[#6ee7b7] hover:brightness-125"
                    >
                      Take 1
                    </button>
                    {item.quantity >= 5 && (
                      <button
                        type="button"
                        onClick={() => onWithdraw(item.id, 5)}
                        className="min-h-[34px] px-2 rounded text-[11px] font-semibold bg-[#172822] border border-[#10b981]/50 text-[#6ee7b7] hover:brightness-125"
                      >
                        x5
                      </button>
                    )}
                    {item.quantity > 1 && (
                      <button
                        type="button"
                        onClick={() => onWithdraw(item.id, item.quantity)}
                        className="min-h-[34px] px-2.5 rounded text-[11px] font-semibold bg-[#10b981] text-[#091511] hover:brightness-110"
                      >
                        All
                      </button>
                    )}
                  </div>
                </div>
              ))
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
