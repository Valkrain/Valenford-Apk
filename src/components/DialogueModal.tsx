import { X } from 'lucide-react';
import { getNpcProfile, getNpcRenderSpec } from '../game/data';
import { DialogueChoice, DialogueNode, NPC, PlayerState } from '../game/types';
import { CharacterPaperdollCanvas } from './PaperdollCanvas';

interface DialogueModalProps {
  npc: NPC;
  nodes: Record<string, DialogueNode>;
  currentNodeId: string;
  player: PlayerState;
  onSelectChoice: (choice: DialogueChoice) => void;
  onOpenForge?: () => void;
  onOpenMarket?: () => void;
  onClose: () => void;
}

export function DialogueModal({
  npc,
  nodes,
  currentNodeId,
  player,
  onSelectChoice,
  onOpenForge,
  onOpenMarket,
  onClose,
}: DialogueModalProps) {
  const node = nodes[currentNodeId] || nodes.root;
  const profile = getNpcProfile(npc);
  const renderSpec = getNpcRenderSpec(npc);

  const hasItem = (templateId: string, qty: number) =>
    player.inventory
      .filter((i) => i.templateId === templateId)
      .reduce((acc, i) => acc + i.quantity, 0) >= qty;

  return (
    <div
      className="fixed inset-0 z-50 bg-black/70 flex items-end sm:items-center justify-center p-0 sm:p-4"
      onClick={(e) => {
        if (e.target === e.currentTarget) onClose();
      }}
    >
      <div className="w-full max-w-2xl bg-[#161920] border border-[#343a48] rounded-t-2xl sm:rounded-lg shadow-2xl overflow-hidden flex flex-col max-h-[88dvh] modal-themed">
        <div className="px-4 sm:px-5 py-3 border-b border-[#272c38] flex items-center justify-between gap-3 shrink-0">
          <div className="flex items-center gap-3 min-w-0">
            <div className="bg-[#111317] border border-[#252a34] rounded p-1 shrink-0 hidden sm:block">
              <CharacterPaperdollCanvas
                appearance={renderSpec.appearance}
                equipment={renderSpec.equipment}
                width={52}
                height={58}
                pixelSize={2.2}
                animate={true}
              />
            </div>
            <div className="min-w-0">
              <h3 className="text-base font-bold text-[#f5e6c4] truncate">{node.speaker}</h3>
              <p className="text-xs text-[#8f96a3] truncate">
                {profile ? `${profile.title} · ${profile.faction}` : npc.role}
              </p>
            </div>
          </div>
          <div className="flex items-center gap-2 shrink-0">
            {npc.opensForge && onOpenForge && (
              <button
                type="button"
                onClick={onOpenForge}
                className="min-h-[44px] px-3.5 text-xs font-semibold rounded bg-[#c89b3c] text-[#111317] hover:bg-[#d9ac4b]"
              >
                Open Forge
              </button>
            )}
            {npc.opensMarket && onOpenMarket && (
              <button
                type="button"
                onClick={onOpenMarket}
                className="min-h-[44px] px-3.5 text-xs font-semibold rounded bg-[#232834] text-[#e7e5e0] border border-[#3a4152] hover:border-[#c89b3c]"
              >
                Trade
              </button>
            )}
            <button
              type="button"
              onClick={onClose}
              aria-label="Close dialogue"
              className="min-w-[44px] min-h-[44px] flex items-center justify-center rounded hover:bg-[#252a34] text-[#a6acb8] hover:text-white"
            >
              <X className="w-4 h-4" />
            </button>
          </div>
        </div>

        <div className="p-4 sm:p-5 space-y-4 overflow-y-auto">
          {profile?.mannerism && (
            <div className="text-xs italic text-[#9aa0ac] border-b border-[#232834] pb-2.5">
              {profile.mannerism}
            </div>
          )}

          <p className="text-sm text-[#e2dfd8] leading-relaxed">{node.text}</p>

          <div className="space-y-2">
            {node.choices.map((choice, idx) => {
              const skillOk =
                !choice.requiresSkill ||
                player.skills[choice.requiresSkill.skill] >= choice.requiresSkill.min;
              const itemOk =
                !choice.requiresItem ||
                hasItem(choice.requiresItem.templateId, choice.requiresItem.quantity);
              const available = skillOk && itemOk;
              const unlocksNewRumor =
                !!choice.effect?.unlockRumorId &&
                !(player.knownRumors ?? []).includes(choice.effect.unlockRumorId);

              return (
                <button
                  key={idx}
                  type="button"
                  disabled={!available}
                  onClick={() => onSelectChoice(choice)}
                  className={`w-full min-h-[48px] text-left px-4 py-3 rounded border text-sm transition-colors flex items-center justify-between gap-2 ${
                    available
                      ? 'bg-[#111317] border-[#2d3340] text-[#f5e6c4] hover:border-[#c89b3c] hover:bg-[#1c2029]'
                      : 'bg-[#111317]/50 border-[#21252e] text-[#5e6573] cursor-not-allowed'
                  }`}
                >
                  <span>
                    <span>{choice.label}</span>
                    {!skillOk && choice.requiresSkill && (
                      <span className="ml-2 text-[#ef4444]">
                        (Need {choice.requiresSkill.min} {choice.requiresSkill.skill})
                      </span>
                    )}
                    {!itemOk && choice.requiresItem && (
                      <span className="ml-2 text-[#ef4444]">(Missing item)</span>
                    )}
                  </span>
                  {unlocksNewRumor && available && (
                    <span className="text-[11px] font-semibold text-[#fbbf24] shrink-0">
                      Rumor
                    </span>
                  )}
                </button>
              );
            })}
          </div>
        </div>
      </div>
    </div>
  );
}

