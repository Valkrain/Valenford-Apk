import { Compass, ScrollText, X } from 'lucide-react';
import {
  OPENING_VALENFORD_INTRO,
  createStarterLoadout,
  getOriginStoryBlurb,
} from '../game/data';
import { PlayerState } from '../game/types';
import { CharacterPaperdollCanvas } from './PaperdollCanvas';

interface StoryIntroModalProps {
  player: PlayerState;
  onClose: () => void;
  onOpenChronicle?: () => void;
}

export function StoryIntroModal({
  player,
  onClose,
  onOpenChronicle,
}: StoryIntroModalProps) {
  const blurb = getOriginStoryBlurb(player.appearance);
  const previewEquipment =
    Object.keys(player.equipment).length > 0
      ? player.equipment
      : createStarterLoadout(player.appearance).equipment;

  return (
    <div
      className="fixed inset-0 z-50 bg-black/75 flex items-end sm:items-center justify-center p-0 sm:p-4"
      onClick={onClose}
    >
      <div
        className="w-full max-w-2xl bg-[#161920] border border-[#2e3544] rounded-t-2xl sm:rounded-lg shadow-2xl overflow-hidden flex flex-col max-h-[90dvh] modal-themed"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="px-4 sm:px-6 py-3.5 border-b border-[#252a34] flex items-center justify-between gap-3 shrink-0">
          <div className="min-w-0">
            <div className="text-[11px] font-semibold uppercase tracking-wider text-[#c89b3c]">
              Chronicles of the Anvil · Day 1
            </div>
            <h2 className="text-base sm:text-lg font-bold text-[#f5e6c4] truncate">
              {OPENING_VALENFORD_INTRO.heading}
            </h2>
          </div>
          <button
            type="button"
            onClick={onClose}
            aria-label="Close arrival story"
            className="min-w-[40px] min-h-[40px] flex items-center justify-center rounded hover:bg-[#252a34] text-[#a6acb8] hover:text-white shrink-0"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        <div className="p-4 sm:p-6 overflow-y-auto space-y-4">
          {/* Character Origin Hook Card */}
          <div className="bg-[#111317] border border-[#252a34] rounded-md p-3.5 sm:p-4 flex flex-col sm:flex-row items-center sm:items-start gap-3.5">
            <div className="bg-[#0d0f13] border border-[#222732] rounded p-1.5 shrink-0">
              <CharacterPaperdollCanvas
                appearance={player.appearance}
                equipment={previewEquipment}
                width={84}
                height={98}
                pixelSize={3.6}
              />
            </div>
            <div className="min-w-0 flex-1 space-y-1.5 text-center sm:text-left">
              <div className="flex flex-wrap items-center justify-center sm:justify-start gap-x-2 gap-y-0.5">
                <span className="text-sm font-bold text-[#f5e6c4]">
                  {player.appearance.name}
                </span>
                <span className="text-xs text-[#c89b3c]" aria-hidden="true">
                  ·
                </span>
                <span className="text-xs font-semibold text-[#c89b3c]">
                  {blurb.hookTitle}
                </span>
              </div>
              <p className="text-xs sm:text-[13px] text-[#e2dfd8] leading-relaxed">
                {blurb.arrivalReason}
              </p>
              <div className="pt-1 flex items-center justify-center sm:justify-start gap-1.5 text-[11px] text-[#93c5fd]">
                <Compass className="w-3.5 h-3.5 shrink-0" />
                <span>{blurb.firstLead}</span>
              </div>
            </div>
          </div>

          {/* Overarching World Crisis */}
          <div className="space-y-2.5 px-0.5">
            {OPENING_VALENFORD_INTRO.paragraphs.map((para, idx) => (
              <p
                key={idx}
                className="text-xs sm:text-[13px] text-[#cbd0da] leading-relaxed"
              >
                {para}
              </p>
            ))}
          </div>
        </div>

        <div className="px-4 sm:px-6 py-3.5 border-t border-[#252a34] flex flex-col-reverse sm:flex-row items-stretch sm:items-center justify-between gap-2.5 shrink-0">
          {onOpenChronicle ? (
            <button
              type="button"
              onClick={onOpenChronicle}
              className="min-h-[42px] px-4 py-2 rounded-md border border-[#343a48] bg-[#1d212b] text-xs font-medium text-[#e7e5e0] hover:border-[#c89b3c] flex items-center justify-center gap-1.5"
            >
              <ScrollText className="w-3.5 h-3.5 text-[#c89b3c]" />
              <span>Open Full Chronicle</span>
            </button>
          ) : (
            <div />
          )}
          <button
            type="button"
            onClick={onClose}
            className="min-h-[44px] px-6 py-2.5 rounded-md bg-[#c89b3c] text-[#111317] text-sm font-semibold hover:bg-[#d9ac4b]"
          >
            Enter Valenford
          </button>
        </div>
      </div>
    </div>
  );
}
