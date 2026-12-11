import { useState } from 'react';
import { X } from 'lucide-react';
import {
  MERCHANT_CATALOGS,
  RESOURCE_ITEMS,
  getEncumbranceInfo,
  getInventoryWeight,
  getItemComparisonDeltas,
  getItemDamageRange,
  getItemUnitWeight,
  getPlayerMaxCarryWeight,
  isItemWorn,
} from '../game/data';
import { sfx } from '../game/sound';
import { EconomyState, GameItem, PlayerState } from '../game/types';
import { ItemPixelCanvas } from './PaperdollCanvas';

interface MarketModalProps {
  merchantName: string;
  catalogKey: 'smith_supply' | 'armory' | 'alchemist';
  player: PlayerState;
  economy: EconomyState;
  onClose: () => void;
  onBuy: (templateId: string, unitPrice: number, qty?: number) => void;
  onSell: (itemId: string, unitPrice: number, qty?: number) => void;
  onSellBatch?: (entries: { itemId: string; unitPrice: number; qty: number }[]) => void;
  onToggleLockItem?: (itemId: string) => void;
}

export function getEffectivePriceMultiplier(
  templateId: string,
  category: GameItem['category'],
  economy: EconomyState
): number {
  let mult = economy.supplyDemand[templateId] ?? 1.0;
  if (economy.activeEvent) {
    if (economy.activeEvent.modifiers[templateId]) {
      mult += economy.activeEvent.modifiers[templateId];
    }
    if (economy.activeEvent.modifiers[category]) {
      mult += economy.activeEvent.modifiers[category];
    }
  }
  return Math.max(0.55, Math.min(2.0, mult));
}

export function MarketModal({
  merchantName,
  catalogKey,
  player,
  economy,
  onClose,
  onBuy,
  onSell,
  onSellBatch,
  onToggleLockItem,
}: MarketModalProps) {
  const [tab, setTab] = useState<'buy' | 'sell'>('buy');

  const mercantileBonus = Math.min(0.25, player.skills.mercantile * 0.0025);
  const catalogIds = MERCHANT_CATALOGS[catalogKey];

  const getBuyPrice = (templateId: string) => {
    const base = RESOURCE_ITEMS[templateId]?.baseValue ?? 10;
    const mult = getEffectivePriceMultiplier(
      templateId,
      RESOURCE_ITEMS[templateId]?.category ?? 'resource',
      economy
    );
    return Math.max(2, Math.round(base * mult * (1 - mercantileBonus)));
  };

  const getSellPrice = (item: GameItem) => {
    const mult = getEffectivePriceMultiplier(item.templateId, item.category, economy);
    return Math.max(1, Math.round(item.baseValue * 0.68 * mult * (1 + mercantileBonus)));
  };

  const sellableItems = player.inventory.filter((i) => i.category !== 'quest' && i.baseValue > 0);
  const rawFishEntries = sellableItems
    .filter((i) => !i.locked && i.templateId.startsWith('fish_'))
    .map((i) => ({ itemId: i.id, unitPrice: getSellPrice(i), qty: i.quantity }));
  const rawFishTotalGold = rawFishEntries.reduce((sum, e) => sum + e.unitPrice * e.qty, 0);

  const unlockedStandardGearEntries = sellableItems
    .filter(
      (i) =>
        !i.locked &&
        i.category === 'equipment' &&
        !i.isSuperior &&
        !i.enchantment &&
        (!i.quality || i.quality === 'Standard')
    )
    .map((i) => ({ itemId: i.id, unitPrice: getSellPrice(i), qty: i.quantity }));
  const unlockedGearTotalGold = unlockedStandardGearEntries.reduce(
    (sum, e) => sum + e.unitPrice * e.qty,
    0
  );

  const packWeight = getInventoryWeight(player.inventory);
  const maxCarryWeight = getPlayerMaxCarryWeight(player);
  const encInfo = getEncumbranceInfo(packWeight, maxCarryWeight, player.skills.athletics ?? 0);

  return (
    <div
      className="fixed inset-0 z-50 bg-black/75 flex items-end sm:items-center justify-center p-0 sm:p-4"
      onClick={(e) => {
        if (e.target === e.currentTarget) onClose();
      }}
    >
      <div className="w-full max-w-3xl bg-[#161920] border border-[#343a48] rounded-t-2xl sm:rounded-lg shadow-2xl flex flex-col max-h-[90dvh] sm:max-h-[85vh] overflow-hidden">
        <div className="px-4 sm:px-5 py-3 border-b border-[#272c38] space-y-2.5 sm:space-y-0 sm:flex sm:items-center sm:justify-between shrink-0">
          <div className="flex items-center justify-between gap-3">
            <div className="min-w-0">
              <h2 className="text-base sm:text-lg font-bold text-[#f5e6c4] truncate">
                {merchantName} · Market
              </h2>
              <div className="text-[11px] font-mono-num text-[#8f96a3] sm:hidden">
                <span className="text-[#c89b3c]">{player.gold}g</span> · Mercantile{' '}
                {player.skills.mercantile.toFixed(1)} ·{' '}
                <span style={{ color: encInfo.color }}>
                  {packWeight.toFixed(1)}/{maxCarryWeight} lb
                </span>
              </div>
            </div>
            <button
              type="button"
              onClick={onClose}
              aria-label="Close market"
              className="sm:hidden min-w-[44px] min-h-[44px] flex items-center justify-center rounded-md bg-[#1e222c] text-[#cbd0da] hover:text-white"
            >
              <X className="w-5 h-5" />
            </button>
          </div>

          <div className="flex items-center justify-between gap-4">
            <div className="flex items-center gap-1 bg-[#111317] p-1 rounded border border-[#252a34] w-full sm:w-auto">
              <button
                type="button"
                onClick={() => setTab('buy')}
                className={`flex-1 sm:flex-none min-h-[40px] sm:min-h-0 px-3 py-1.5 text-xs font-medium rounded whitespace-nowrap ${
                  tab === 'buy' ? 'bg-[#c89b3c] text-[#111317]' : 'text-[#a6acb8] hover:text-white'
                }`}
              >
                Buy Goods
              </button>
              <button
                type="button"
                onClick={() => setTab('sell')}
                className={`flex-1 sm:flex-none min-h-[40px] sm:min-h-0 px-3 py-1.5 text-xs font-medium rounded whitespace-nowrap ${
                  tab === 'sell' ? 'bg-[#c89b3c] text-[#111317]' : 'text-[#a6acb8] hover:text-white'
                }`}
              >
                Sell Pack ({sellableItems.length})
              </button>
            </div>

            <div className="hidden sm:flex items-center gap-4 text-xs font-mono-num">
              <span className="text-[#c89b3c]">Gold: {player.gold}g</span>
              <span style={{ color: encInfo.color }}>
                Pack: {packWeight.toFixed(1)}/{maxCarryWeight} lb
              </span>
              <span className="text-[#8f96a3]">Mercantile: {player.skills.mercantile.toFixed(1)}</span>
              <button
                type="button"
                onClick={onClose}
                aria-label="Close market"
                className="min-w-[44px] min-h-[44px] flex items-center justify-center rounded hover:bg-[#252a34] text-[#a6acb8] hover:text-white"
              >
                <X className="w-4 h-4" />
              </button>
            </div>
          </div>
        </div>

        {economy.activeEvent && (
          <div className="px-4 sm:px-5 py-2.5 bg-[#1d212b] border-b border-[#272c38] flex items-center justify-between text-xs shrink-0">
            <div className="min-w-0">
              <span className="font-semibold text-[#c89b3c]">{economy.activeEvent.title}:</span>{' '}
              <span className="text-[#cbd0da]">{economy.activeEvent.description}</span>
            </div>
            <span className="font-mono-num text-[#8f96a3] whitespace-nowrap ml-3">
              {Math.ceil(economy.activeEvent.remainingSec)}s
            </span>
          </div>
        )}

        {tab === 'sell' && onSellBatch && (rawFishEntries.length > 0 || unlockedStandardGearEntries.length > 0) && (
          <div className="px-4 sm:px-5 py-2.5 bg-[#12151c] border-b border-[#252a34] flex flex-wrap items-center justify-between gap-2 shrink-0">
            <span className="text-xs text-[#9aa0ac]">Quick Bulk Trade (skips ★ locked items):</span>
            <div className="flex flex-wrap items-center gap-2">
              {rawFishEntries.length > 0 && (
                <button
                  type="button"
                  onClick={() => {
                    sfx.coin();
                    onSellBatch(rawFishEntries);
                  }}
                  className="min-h-[34px] px-3 rounded text-xs font-semibold bg-[#172824] border border-[#10b981]/50 text-[#34d399] hover:bg-[#1e352f]"
                >
                  Sell All Raw Fish (+{rawFishTotalGold}g)
                </button>
              )}
              {unlockedStandardGearEntries.length > 0 && (
                <button
                  type="button"
                  onClick={() => {
                    sfx.coin();
                    onSellBatch(unlockedStandardGearEntries);
                  }}
                  className="min-h-[34px] px-3 rounded text-xs font-semibold bg-[#241f18] border border-[#c89b3c]/50 text-[#f5e6c4] hover:bg-[#30291e]"
                >
                  Sell Unlocked Standard Gear ({unlockedStandardGearEntries.length} · +{unlockedGearTotalGold}g)
                </button>
              )}
            </div>
          </div>
        )}

        <div className="flex-1 overflow-y-auto p-4 space-y-2 min-h-0">
          {tab === 'buy' ? (
            catalogIds.map((tId) => {
              const item = RESOURCE_ITEMS[tId];
              if (!item) return null;
              const price = getBuyPrice(tId);
              const mult = getEffectivePriceMultiplier(tId, item.category, economy);
              const trendText =
                mult > 1.08 ? 'High Demand' : mult < 0.92 ? 'Surplus' : 'Stable';
              const trendCol =
                mult > 1.08 ? 'text-[#f59e0b]' : mult < 0.92 ? 'text-[#10b981]' : 'text-[#8f96a3]';
              const maxAffordable = Math.min(25, Math.floor(player.gold / Math.max(1, price)));
              const canAfford = maxAffordable >= 1;
              const canAfford5 = maxAffordable >= 5;
              const [minDmg, maxDmg] = getItemDamageRange(item);
              const deltas = item.slot
                ? getItemComparisonDeltas(item, player.equipment[item.slot])
                : null;

              return (
                <div
                  key={tId}
                  className="bg-[#111317] border border-[#252a34] rounded px-3.5 py-3 flex flex-col sm:flex-row sm:items-center justify-between gap-3"
                >
                  <div className="flex items-center gap-3 min-w-0">
                    {item.visuals && (
                      <ItemPixelCanvas visuals={item.visuals} size={34} pixelSize={1.9} />
                    )}
                    <div className="min-w-0">
                      <div className="text-sm font-medium text-[#e7e5e0] truncate">{item.name}</div>
                      <div className="text-xs text-[#8f96a3] mt-0.5 line-clamp-1">
                        {[
                          item.slot ? (item.slot === 'arms' ? 'Arms' : item.slot[0].toUpperCase() + item.slot.slice(1)) : '',
                          `${getItemUnitWeight(item).toFixed(1)} lb`,
                          maxDmg > 0 ? `${minDmg}–${maxDmg} DMG` : '',
                          item.armor ? `+${item.armor} DEF` : '',
                          item.magicBonus ? `+${item.magicBonus} MAG` : '',
                          item.category !== 'equipment' ? item.description : '',
                        ]
                          .filter(Boolean)
                          .join(' · ') || item.description}
                      </div>
                      {deltas && (
                        <div className="flex flex-wrap items-center gap-1.5 mt-1 text-[10px] font-mono-num">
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
                          {deltas.dmgDelta === 0 && deltas.armorDelta === 0 && deltas.magicDelta === 0 && (
                            <span className="text-[#8f96a3]">Even stats</span>
                          )}
                        </div>
                      )}
                    </div>
                  </div>
                  <div className="flex items-center justify-end gap-2.5 shrink-0">
                    <div className="text-right font-mono-num">
                      <div className="text-sm font-semibold text-[#c89b3c]">{price}g</div>
                      <div className={`text-[11px] ${trendCol}`}>
                        {trendText} ({Math.round(mult * 100)}%)
                      </div>
                    </div>
                    <div className="flex items-center gap-1.5">
                      <button
                        type="button"
                        disabled={!canAfford}
                        onClick={() => {
                          sfx.coin();
                          onBuy(tId, price, 1);
                        }}
                        className={`min-h-[40px] px-3 rounded text-xs font-semibold ${
                          canAfford
                            ? 'bg-[#c89b3c] text-[#111317] hover:bg-[#d9ac4b]'
                            : 'bg-[#222630] text-[#5c6370] cursor-not-allowed'
                        }`}
                      >
                        Buy 1
                      </button>
                      {item.stackable && (
                        <>
                          <button
                            type="button"
                            disabled={!canAfford5}
                            onClick={() => {
                              sfx.coin();
                              onBuy(tId, price, 5);
                            }}
                            className={`min-h-[40px] px-2.5 rounded text-xs font-semibold ${
                              canAfford5
                                ? 'bg-[#1e2430] border border-[#c89b3c]/60 text-[#f5e6c4] hover:bg-[#2a3142]'
                                : 'bg-[#191c24] text-[#4e5563] cursor-not-allowed'
                            }`}
                          >
                            x5
                          </button>
                          <button
                            type="button"
                            disabled={maxAffordable < 2}
                            onClick={() => {
                              sfx.coin();
                              onBuy(tId, price, maxAffordable);
                            }}
                            className={`min-h-[40px] px-2.5 rounded text-xs font-semibold ${
                              maxAffordable >= 2
                                ? 'bg-[#1e2430] border border-[#34d399]/50 text-[#34d399] hover:bg-[#22302c]'
                                : 'bg-[#191c24] text-[#4e5563] cursor-not-allowed'
                            }`}
                          >
                            Max{maxAffordable > 1 ? ` (${maxAffordable})` : ''}
                          </button>
                        </>
                      )}
                    </div>
                  </div>
                </div>
              );
            })
          ) : sellableItems.length === 0 ? (
            <div className="text-center py-12 text-sm text-[#7d8492]">
              No tradeable items in your pack.
            </div>
          ) : (
            sellableItems.map((item) => {
              const unitPrice = getSellPrice(item);
              const mult = getEffectivePriceMultiplier(item.templateId, item.category, economy);
              const [minDmg, maxDmg] = getItemDamageRange(item);
              const deltas = item.slot
                ? getItemComparisonDeltas(item, player.equipment[item.slot])
                : null;
              const isLocked = !!item.locked;
              const sellMeta = [
                `${getItemUnitWeight(item).toFixed(1)} lb${item.quantity > 1 ? ' ea' : ''}`,
                isItemWorn(item) ? 'Worn (-30%)' : item.isSuperior ? 'Superior' : item.quality ?? '',
                maxDmg > 0 ? `${minDmg}–${maxDmg} DMG` : '',
                item.armor ? `+${item.armor} DEF` : '',
                item.magicBonus ? `+${item.magicBonus} MAG` : '',
                item.enchantment ? item.enchantment.label : '',
                item.category !== 'equipment' ? item.description : '',
              ]
                .filter(Boolean)
                .join(' · ');
              return (
                <div
                  key={item.id}
                  className={`bg-[#111317] border rounded px-3.5 py-3 flex flex-col sm:flex-row sm:items-center justify-between gap-3 ${
                    isLocked ? 'border-[#c89b3c]/45' : 'border-[#252a34]'
                  }`}
                >
                  <div className="min-w-0">
                    <div className="text-sm font-medium text-[#e7e5e0] truncate flex items-center gap-1.5">
                      {isLocked && <span className="text-[#fbbf24]">★</span>}
                      <span className="truncate">
                        {item.name}
                        {item.quantity > 1 ? ` x${item.quantity}` : ''}
                      </span>
                    </div>
                    <div className="text-xs text-[#8f96a3] mt-0.5 truncate">
                      {sellMeta || item.description}
                    </div>
                    {deltas && (
                      <div className="flex flex-wrap items-center gap-1.5 mt-1 text-[10px] font-mono-num">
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
                      </div>
                    )}
                  </div>
                  <div className="flex items-center justify-end gap-2 shrink-0">
                    <div className="text-right font-mono-num">
                      <div className="text-sm font-semibold text-[#10b981]">+{unitPrice}g</div>
                      <div className="text-[11px] text-[#8f96a3]">
                        {Math.round(mult * 100)}%
                      </div>
                    </div>
                    {onToggleLockItem && (
                      <button
                        type="button"
                        onClick={() => onToggleLockItem(item.id)}
                        title={isLocked ? 'Unlock item' : 'Lock item against sale & salvage'}
                        className={`min-h-[40px] px-2.5 rounded border text-xs ${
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
                      disabled={isLocked}
                      onClick={() => {
                        sfx.coin();
                        onSell(item.id, unitPrice, 1);
                      }}
                      className={`min-h-[40px] px-3 rounded text-xs font-semibold border ${
                        isLocked
                          ? 'bg-[#1d2028] border-[#252a34] text-[#5c6370] cursor-not-allowed'
                          : 'bg-[#262b38] text-[#e7e5e0] border-[#3d4454] hover:border-[#c89b3c]'
                      }`}
                    >
                      {isLocked ? 'Locked' : 'Sell 1'}
                    </button>
                    {!isLocked && item.quantity >= 5 && (
                      <button
                        type="button"
                        onClick={() => {
                          sfx.coin();
                          onSell(item.id, unitPrice, 5);
                        }}
                        className="min-h-[40px] px-2.5 rounded text-xs font-semibold bg-[#1e2430] border border-[#3d4454] text-[#f5e6c4] hover:border-[#c89b3c]"
                      >
                        x5
                      </button>
                    )}
                    {!isLocked && item.quantity > 1 && (
                      <button
                        type="button"
                        onClick={() => {
                          sfx.coin();
                          onSell(item.id, unitPrice, item.quantity);
                        }}
                        className="min-h-[40px] px-2.5 rounded text-xs font-semibold bg-[#172824] border border-[#10b981]/50 text-[#34d399] hover:bg-[#1e352f]"
                      >
                        All ({item.quantity})
                      </button>
                    )}
                  </div>
                </div>
              );
            })
          )}
        </div>
      </div>
    </div>
  );
}
