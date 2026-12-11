import { useState } from 'react';
import { Coins, Dices, Eye, EyeOff, Film, Hammer, Settings, SlidersHorizontal, Sparkles, Sword } from 'lucide-react';
import {
  ARCHETYPE_LOADOUTS,
  ArchetypeOrigin,
  SKILLS,
  SKIN_TONES,
  HAIR_COLORS,
  EYE_COLORS,
  HAIR_STYLE_OPTIONS,
  FACIAL_HAIR_OPTIONS,
  SKILL_STARTER_GRANTS,
  createStarterLoadout,
  getOriginStoryBlurb,
} from '../game/data';
import { CharacterAppearance, CharacterGender, FacialHairStyle, HairStyle, SkillId } from '../game/types';
import { CharacterPaperdollCanvas } from './PaperdollCanvas';

interface TitleScreenProps {
  hasSave: boolean;
  onStartNew: (appearance: CharacterAppearance) => void;
  onLoadSave: () => void;
  onOpenSettings?: () => void;
  onReplayIntro?: () => void;
}

type CreatorStep = 'welcome' | 'appearance' | 'trade';

const ARCHETYPE_ORDER: {
  id: ArchetypeOrigin;
  icon: typeof Sword;
  highlight: string;
}[] = [
  { id: 'Warrior', icon: Sword, highlight: '20 Swords · 16 Parry · 14 Tactics' },
  { id: 'Caster', icon: Sparkles, highlight: '20 Magery · 10 Tailoring · 8 Tactics' },
  { id: 'Crafter', icon: Hammer, highlight: '18 Smith · 16 Mine · 12 Tailor/Lumber' },
  { id: 'Merchant', icon: Coins, highlight: '20 Mercantile · 10 Tame · 195g' },
];

const MALE_PRESET_NAMES = ['Alden', 'Garrick', 'Thorne', 'Bram', 'Kaelen', 'Doran', 'Vance', 'Orin'];
const FEMALE_PRESET_NAMES = ['Lyra', 'Seraphina', 'Freya', 'Rowan', 'Astrid', 'Isolde', 'Talia', 'Maeve'];

export function TitleScreen({ hasSave, onStartNew, onLoadSave, onOpenSettings, onReplayIntro }: TitleScreenProps) {
  const [step, setStep] = useState<CreatorStep>('welcome');
  const [name, setName] = useState('Alden');
  const [gender, setGender] = useState<CharacterGender>('male');
  const [origin, setOrigin] = useState<'Warrior' | 'Caster' | 'Crafter' | 'Merchant' | 'Custom'>('Warrior');
  const [customSkills, setCustomSkills] = useState<SkillId[]>(['swordsmanship', 'taming']);
  const [skinColor, setSkinColor] = useState(SKIN_TONES[1]);
  const [hairStyle, setHairStyle] = useState<HairStyle>('short');
  const [hairColor, setHairColor] = useState(HAIR_COLORS[1]);
  const [facialHair, setFacialHair] = useState<FacialHairStyle>('none');
  const [eyeColor, setEyeColor] = useState(EYE_COLORS[0]);
  const [showHeadgearPreview, setShowHeadgearPreview] = useState(false);

  const handleSelectGender = (nextGender: CharacterGender) => {
    setGender(nextGender);
    if (nextGender === 'female') {
      if (MALE_PRESET_NAMES.includes(name.trim())) {
        setName('Lyra');
      }
      if (hairStyle === 'tonsure') {
        setHairStyle('long');
      }
    } else {
      if (FEMALE_PRESET_NAMES.includes(name.trim())) {
        setName('Alden');
      }
    }
  };

  const handleRandomizeAppearance = () => {
    const randomSkin = SKIN_TONES[Math.floor(Math.random() * SKIN_TONES.length)];
    const randomHairColor = HAIR_COLORS[Math.floor(Math.random() * HAIR_COLORS.length)];
    const randomEye = EYE_COLORS[Math.floor(Math.random() * EYE_COLORS.length)];
    const stylePool =
      gender === 'female'
        ? HAIR_STYLE_OPTIONS.filter((h) => h.id !== 'tonsure' && h.id !== 'bald')
        : HAIR_STYLE_OPTIONS;
    const randomHairStyle = stylePool[Math.floor(Math.random() * stylePool.length)].id;
    const randomFacial: FacialHairStyle =
      gender === 'male'
        ? FACIAL_HAIR_OPTIONS[Math.floor(Math.random() * FACIAL_HAIR_OPTIONS.length)].id
        : 'none';
    const namePool = gender === 'female' ? FEMALE_PRESET_NAMES : MALE_PRESET_NAMES;
    const currentTrimmed = name.trim();
    if (!currentTrimmed || MALE_PRESET_NAMES.includes(currentTrimmed) || FEMALE_PRESET_NAMES.includes(currentTrimmed)) {
      setName(namePool[Math.floor(Math.random() * namePool.length)]);
    }
    setSkinColor(randomSkin);
    setHairColor(randomHairColor);
    setEyeColor(randomEye);
    setHairStyle(randomHairStyle);
    setFacialHair(randomFacial);
  };

  const resolvedCustomPair: [SkillId, SkillId] | undefined =
    origin === 'Custom'
      ? [customSkills[0] ?? 'swordsmanship', customSkills[1] ?? (customSkills[0] === 'taming' ? 'magery' : 'taming')]
      : undefined;

  const appearance: CharacterAppearance = {
    name: name.trim() || (gender === 'female' ? 'Lyra' : 'Alden'),
    gender,
    origin,
    customSkills: resolvedCustomPair,
    skinColor,
    hairStyle,
    hairColor,
    facialHair: gender === 'male' ? facialHair : 'none',
    eyeColor,
  };

  const previewLoadout = createStarterLoadout(appearance);
  const appearanceStepEquipment = showHeadgearPreview
    ? previewLoadout.equipment
    : { ...previewLoadout.equipment, head: undefined };
  const previewMaxHp = 100 + Math.floor((previewLoadout.skills.swordsmanship + previewLoadout.skills.parrying) * 0.8);
  const previewMaxMp = 50 + Math.floor(previewLoadout.skills.magery * 1.2);
  const previewMaxStam = 100 + Math.floor(previewLoadout.skills.tactics * 0.6);
  const equippedPreviewList = Object.values(previewLoadout.equipment).filter(Boolean);

  const toggleCustomSkill = (skillId: SkillId) => {
    setCustomSkills((prev) => {
      if (prev.includes(skillId)) {
        return prev.filter((id) => id !== skillId);
      }
      if (prev.length < 2) {
        return [...prev, skillId];
      }
      return [prev[1], skillId];
    });
  };

  const canLaunch = origin !== 'Custom' || customSkills.length === 2;
  const stepNumber = step === 'welcome' ? 1 : step === 'appearance' ? 2 : 3;

  const boostedSkills = SKILLS.filter((sk) => previewLoadout.skills[sk.id] > 0);
  const originBlurb = getOriginStoryBlurb(appearance);
  const currentHairLabel = HAIR_STYLE_OPTIONS.find((h) => h.id === hairStyle)?.label ?? hairStyle;
  const currentFacialLabel = FACIAL_HAIR_OPTIONS.find((f) => f.id === facialHair)?.label ?? 'Clean Shaven';

  return (
    <div className="h-[100dvh] w-full bg-[#0f1115] text-[#e7e5e0] flex items-center justify-center p-3 sm:p-6 overflow-hidden">
      <div
        className={`w-full h-full bg-[#161920] border border-[#2a2f3b] rounded-lg p-5 flex flex-col justify-between overflow-hidden modal-themed transition-[max-width] duration-200 ${
          step === 'trade'
            ? 'max-w-[480px] lg:max-w-[880px] max-h-[820px]'
            : step === 'appearance'
            ? 'max-w-[520px] lg:max-w-[840px] max-h-[820px]'
            : 'max-w-[440px] max-h-[720px]'
        }`}
      >
        {/* Step Header */}
        <div className="flex items-center justify-between text-xs text-[#8f96a3] shrink-0 pb-2 border-b border-[#222732]">
          <div className="flex items-center gap-2">
            <span className="text-[#c89b3c] font-semibold">Valenford</span>
            {onOpenSettings && (
              <button
                type="button"
                onClick={onOpenSettings}
                title="Settings"
                className="p-1 rounded text-[#8f96a3] hover:text-[#f5e6c4] hover:bg-[#252a36] transition-colors"
              >
                <Settings className="w-3.5 h-3.5" />
              </button>
            )}
          </div>
          <span className="font-mono-num">Step {stepNumber} of 3</span>
        </div>

        {/* SCREEN 1: Welcome & Save / Start */}
        {step === 'welcome' && (
          <>
            <div className="flex-1 min-h-0 flex flex-col items-center justify-center text-center gap-4 py-2">
              <div>
                <h1 className="text-2xl sm:text-3xl font-bold text-[#f5e6c4] leading-tight text-balance">
                  Valenford: Chronicles of the Anvil
                </h1>
                <p className="text-xs sm:text-sm text-[#a6acb8] mt-2 leading-relaxed max-w-[34ch] mx-auto">
                  Explore six biomes, master your craft, and forge your own legend.
                </p>
              </div>

              <div className="bg-[#111317] border border-[#252a34] rounded-md px-6 py-3 flex flex-col items-center">
                <CharacterPaperdollCanvas
                  appearance={appearance}
                  equipment={previewLoadout.equipment}
                  width={136}
                  height={146}
                  pixelSize={5.2}
                />
              </div>
            </div>

            <div className="shrink-0 space-y-2.5 pt-3 border-t border-[#252a34]">
              <button
                type="button"
                onClick={() => setStep('appearance')}
                className="w-full min-h-[44px] py-2.5 px-4 rounded-md bg-[#c89b3c] text-[#111317] text-sm font-semibold hover:bg-[#d9ac4b] transition-colors whitespace-nowrap"
              >
                New Character
              </button>
              {hasSave && (
                <button
                  type="button"
                  onClick={onLoadSave}
                  className="w-full min-h-[44px] py-2.5 px-4 rounded-md border border-[#3d4454] bg-[#1d212b] text-sm font-medium text-[#e7e5e0] hover:bg-[#262b38] transition-colors whitespace-nowrap"
                >
                  Continue Saved Game
                </button>
              )}
              {(onOpenSettings || onReplayIntro) && (
                <div className="grid grid-cols-2 gap-2">
                  {onOpenSettings && (
                    <button
                      type="button"
                      onClick={onOpenSettings}
                      className={`${
                        onReplayIntro ? '' : 'col-span-2'
                      } min-h-[40px] py-2 px-3 rounded-md border border-[#2a303e] bg-[#141720] text-xs font-semibold text-[#8f96a3] hover:text-[#f5e6c4] hover:border-[#3e4659] transition-colors flex items-center justify-center gap-2 whitespace-nowrap`}
                    >
                      <Settings className="w-3.5 h-3.5" />
                      <span>Settings & Audio</span>
                    </button>
                  )}
                  {onReplayIntro && (
                    <button
                      type="button"
                      onClick={onReplayIntro}
                      className={`${
                        onOpenSettings ? '' : 'col-span-2'
                      } min-h-[40px] py-2 px-3 rounded-md border border-[#2a303e] bg-[#141720] text-xs font-semibold text-[#8f96a3] hover:text-[#f5e6c4] hover:border-[#3e4659] transition-colors flex items-center justify-center gap-2 whitespace-nowrap`}
                    >
                      <Film className="w-3.5 h-3.5" />
                      <span>Replay Intro</span>
                    </button>
                  )}
                </div>
              )}
            </div>
          </>
        )}

        {/* SCREEN 2: Name & Physical Appearance */}
        {step === 'appearance' && (
          <>
            <div className="flex-1 min-h-0 overflow-y-auto py-3 pr-0.5">
              <div className="grid grid-cols-1 lg:grid-cols-[240px_1fr] gap-4 items-start">
                {/* Left Column: Live Paperdoll Preview, Name & Gender */}
                <div className="bg-[#111317] border border-[#252a34] rounded-md p-3.5 flex flex-col items-center gap-3">
                  <div className="w-full flex items-center justify-between gap-2">
                    <span className="text-xs font-semibold text-[#f5e6c4]">Preview</span>
                    <div className="flex items-center gap-1.5">
                      {previewLoadout.equipment.head && (
                        <button
                          type="button"
                          onClick={() => setShowHeadgearPreview((v) => !v)}
                          title={showHeadgearPreview ? 'Hide headgear to inspect hair' : 'Preview starter headgear'}
                          className={`min-h-[30px] px-2 py-1 rounded border text-[11px] flex items-center gap-1 transition-colors ${
                            showHeadgearPreview
                              ? 'bg-[#212530] border-[#c89b3c] text-[#f5e6c4]'
                              : 'bg-[#151820] border-[#2a303e] text-[#9aa0ac] hover:text-[#e7e5e0]'
                          }`}
                        >
                          {showHeadgearPreview ? <Eye className="w-3 h-3" /> : <EyeOff className="w-3 h-3" />}
                          <span>Helm</span>
                        </button>
                      )}
                      <button
                        type="button"
                        onClick={handleRandomizeAppearance}
                        title="Randomize appearance"
                        className="min-h-[30px] px-2 py-1 rounded border border-[#2a303e] bg-[#151820] text-[11px] text-[#c89b3c] hover:border-[#c89b3c] hover:bg-[#1d222d] flex items-center gap-1 transition-colors"
                      >
                        <Dices className="w-3.5 h-3.5" />
                        <span>Random</span>
                      </button>
                    </div>
                  </div>

                  <div className="bg-[#0d0f13] border border-[#222732] rounded-md px-5 py-2.5 flex flex-col items-center w-full">
                    <CharacterPaperdollCanvas
                      appearance={appearance}
                      equipment={appearanceStepEquipment}
                      width={132}
                      height={148}
                      pixelSize={5.1}
                    />
                    <div className="text-xs font-semibold text-[#f5e6c4] mt-1 truncate max-w-full">
                      {appearance.name}
                    </div>
                    <div className="text-[11px] text-[#8f96a3] text-center truncate max-w-full">
                      {gender === 'female' ? 'Female' : 'Male'} · {currentHairLabel}
                      {gender === 'male' && facialHair !== 'none' ? ` · ${currentFacialLabel}` : ''}
                    </div>
                  </div>

                  {/* Character Name */}
                  <div className="w-full">
                    <label className="block text-xs font-medium text-[#a6acb8] mb-1">
                      Character Name
                    </label>
                    <input
                      type="text"
                      maxLength={18}
                      value={name}
                      onChange={(e) => setName(e.target.value)}
                      placeholder="Enter character name"
                      className="w-full min-h-[42px] bg-[#0d0f13] border border-[#2d3340] rounded-md px-3 py-2 text-sm text-[#e7e5e0] focus:outline-none focus:border-[#c89b3c]"
                    />
                  </div>

                  {/* Gender Selection */}
                  <div className="w-full">
                    <label className="block text-xs font-medium text-[#a6acb8] mb-1.5">
                      Gender
                    </label>
                    <div className="grid grid-cols-2 gap-2">
                      {(['male', 'female'] as const).map((g) => (
                        <button
                          key={g}
                          type="button"
                          onClick={() => handleSelectGender(g)}
                          className={`min-h-[42px] px-3 py-2 text-xs rounded border capitalize transition-colors ${
                            gender === g
                              ? 'bg-[#212530] border-[#c89b3c] text-[#f5e6c4] font-semibold'
                              : 'bg-[#0d0f13] border-[#252a34] text-[#9aa0ac] hover:border-[#3b4252]'
                          }`}
                        >
                          {g}
                        </button>
                      ))}
                    </div>
                  </div>
                </div>

                {/* Right Column: Hair Style, Facial Hair (Male), Skin/Hair/Eye Colors */}
                <div className="space-y-3.5">
                  {/* Hair Style (10 options) */}
                  <div className="bg-[#111317] border border-[#252a34] rounded-md p-3">
                    <div className="flex items-center justify-between mb-2">
                      <label className="text-xs font-medium text-[#a6acb8]">
                        Hair Style
                      </label>
                      <span className="text-[11px] text-[#c89b3c]">{currentHairLabel}</span>
                    </div>
                    <div className="grid grid-cols-2 sm:grid-cols-5 gap-1.5">
                      {HAIR_STYLE_OPTIONS.map((hs) => (
                        <button
                          key={hs.id}
                          type="button"
                          onClick={() => setHairStyle(hs.id)}
                          className={`min-h-[40px] px-2 py-1.5 text-xs rounded border transition-colors truncate ${
                            hairStyle === hs.id
                              ? 'bg-[#212530] border-[#c89b3c] text-[#f5e6c4] font-semibold'
                              : 'bg-[#0d0f13] border-[#252a34] text-[#9aa0ac] hover:border-[#3b4252]'
                          }`}
                        >
                          {hs.label}
                        </button>
                      ))}
                    </div>
                  </div>

                  {/* Facial Hair (Male Only - 7 options) */}
                  {gender === 'male' && (
                    <div className="bg-[#111317] border border-[#252a34] rounded-md p-3">
                      <div className="flex items-center justify-between mb-2">
                        <label className="text-xs font-medium text-[#a6acb8]">
                          Facial Hair
                        </label>
                        <span className="text-[11px] text-[#c89b3c]">{currentFacialLabel}</span>
                      </div>
                      <div className="grid grid-cols-2 sm:grid-cols-4 gap-1.5">
                        {FACIAL_HAIR_OPTIONS.map((fh) => (
                          <button
                            key={fh.id}
                            type="button"
                            onClick={() => setFacialHair(fh.id)}
                            className={`min-h-[40px] px-2.5 py-1.5 text-xs rounded border transition-colors truncate ${
                              facialHair === fh.id
                                ? 'bg-[#212530] border-[#c89b3c] text-[#f5e6c4] font-semibold'
                                : 'bg-[#0d0f13] border-[#252a34] text-[#9aa0ac] hover:border-[#3b4252]'
                            }`}
                          >
                            {fh.label}
                          </button>
                        ))}
                      </div>
                    </div>
                  )}

                  {/* Color Palettes: Skin Tone, Hair & Beard Color, Eye Color */}
                  <div className="bg-[#111317] border border-[#252a34] rounded-md p-3 space-y-3">
                    <div>
                      <label className="block text-xs font-medium text-[#a6acb8] mb-1.5">
                        Skin Tone
                      </label>
                      <div className="grid grid-cols-8 gap-2">
                        {SKIN_TONES.map((col) => (
                          <button
                            key={col}
                            type="button"
                            onClick={() => setSkinColor(col)}
                            aria-label={`Skin tone ${col}`}
                            className={`h-9 rounded border-2 transition-transform ${
                              skinColor === col ? 'border-[#c89b3c] scale-105' : 'border-[#2d3340]'
                            }`}
                            style={{ backgroundColor: col }}
                          />
                        ))}
                      </div>
                    </div>

                    <div>
                      <label className="block text-xs font-medium text-[#a6acb8] mb-1.5">
                        {gender === 'male' ? 'Hair & Beard Color' : 'Hair Color'}
                      </label>
                      <div className="grid grid-cols-8 gap-2">
                        {HAIR_COLORS.map((col) => (
                          <button
                            key={col}
                            type="button"
                            onClick={() => setHairColor(col)}
                            aria-label={`Hair color ${col}`}
                            className={`h-9 rounded border-2 transition-transform ${
                              hairColor === col ? 'border-[#c89b3c] scale-105' : 'border-[#2d3340]'
                            }`}
                            style={{ backgroundColor: col }}
                          />
                        ))}
                      </div>
                    </div>

                    <div>
                      <label className="block text-xs font-medium text-[#a6acb8] mb-1.5">
                        Eye Color
                      </label>
                      <div className="grid grid-cols-6 gap-2">
                        {EYE_COLORS.map((col) => (
                          <button
                            key={col}
                            type="button"
                            onClick={() => setEyeColor(col)}
                            aria-label={`Eye color ${col}`}
                            className={`h-9 rounded border-2 transition-transform ${
                              eyeColor === col ? 'border-[#c89b3c] scale-105' : 'border-[#2d3340]'
                            }`}
                            style={{ backgroundColor: col }}
                          />
                        ))}
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <div className="shrink-0 pt-3 border-t border-[#252a34] grid grid-cols-2 gap-3">
              <button
                type="button"
                onClick={() => setStep('welcome')}
                className="min-h-[44px] py-2.5 px-4 rounded-md border border-[#3d4454] bg-[#1d212b] text-sm font-medium text-[#e7e5e0] hover:bg-[#262b38] whitespace-nowrap"
              >
                Back
              </button>
              <button
                type="button"
                onClick={() => setStep('trade')}
                className="min-h-[44px] py-2.5 px-4 rounded-md bg-[#c89b3c] text-[#111317] text-sm font-semibold hover:bg-[#d9ac4b] whitespace-nowrap"
              >
                Next
              </button>
            </div>
          </>
        )}

        {/* SCREEN 3: Archetype & Custom Build Selection */}
        {step === 'trade' && (
          <>
            <div className="flex-1 min-h-0 overflow-y-auto py-3 pr-0.5">
              <div className="grid grid-cols-1 lg:grid-cols-[1.15fr_0.85fr] gap-4 items-start">
                {/* Left Column: Archetype Cards + Custom 2-Skill Builder */}
                <div className="space-y-3">
                  <h2 className="text-base font-semibold text-[#f5e6c4]">Starting Path</h2>

                  <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
                    {ARCHETYPE_ORDER.map(({ id, icon: Icon, highlight }) => {
                      const def = ARCHETYPE_LOADOUTS[id];
                      const active = origin === id;
                      return (
                        <button
                          key={id}
                          type="button"
                          onClick={() => setOrigin(id)}
                          className={`text-left px-3.5 py-2.5 rounded-md border transition-colors ${
                            active
                              ? 'bg-[#212530] border-[#c89b3c] text-[#f5e6c4]'
                              : 'bg-[#111317] border-[#252a34] text-[#b4bac4] hover:border-[#3b4252]'
                          }`}
                        >
                          <div className="flex items-center justify-between gap-2">
                            <span className="flex items-center gap-1.5 text-sm font-semibold">
                              <Icon className={`w-3.5 h-3.5 ${active ? 'text-[#c89b3c]' : 'text-[#8f96a3]'}`} />
                              <span>{def.title}</span>
                            </span>
                            <span className="text-[11px] font-mono-num text-[#c89b3c]">
                              {def.gold}g
                            </span>
                          </div>
                          <div className="text-[11px] text-[#8f96a3] mt-1 leading-snug line-clamp-2">
                            {def.subtitle}
                          </div>
                          <div className="text-[11px] text-[#cbd0da] font-mono-num mt-1.5 truncate">
                            {highlight}
                          </div>
                        </button>
                      );
                    })}
                  </div>

                  {/* Custom Build Option */}
                  <button
                    type="button"
                    onClick={() => setOrigin('Custom')}
                    className={`w-full text-left px-3.5 py-2.5 rounded-md border transition-colors ${
                      origin === 'Custom'
                        ? 'bg-[#212530] border-[#c89b3c] text-[#f5e6c4]'
                        : 'bg-[#111317] border-[#252a34] text-[#b4bac4] hover:border-[#3b4252]'
                    }`}
                  >
                    <div className="flex items-center justify-between gap-2">
                      <span className="flex items-center gap-1.5 text-sm font-semibold">
                        <SlidersHorizontal
                          className={`w-3.5 h-3.5 ${origin === 'Custom' ? 'text-[#c89b3c]' : 'text-[#8f96a3]'}`}
                        />
                        <span>Custom Adventurer</span>
                      </span>
                      <span className="text-[11px] font-mono-num text-[#c89b3c]">
                        Choose 2 Skills
                      </span>
                    </div>
                    <div className="text-[11px] text-[#8f96a3] mt-1">
                      Pick two focus skills with tailored starting gear.
                    </div>
                  </button>

                  {origin === 'Custom' && (
                    <div className="bg-[#111317] border border-[#252a34] rounded-md p-3 space-y-2.5">
                      <div className="flex items-center justify-between text-xs">
                        <span className="font-semibold text-[#f5e6c4]">Select Two Focus Skills</span>
                        <span className="font-mono-num text-[#c89b3c]">
                          {customSkills.length} / 2 selected
                        </span>
                      </div>
                      <div className="grid grid-cols-1 sm:grid-cols-2 gap-1.5">
                        {SKILLS.map((sk) => {
                          const slotIdx = customSkills.indexOf(sk.id);
                          const isSelected = slotIdx !== -1;
                          const grant = SKILL_STARTER_GRANTS[sk.id];
                          return (
                            <button
                              key={sk.id}
                              type="button"
                              onClick={() => toggleCustomSkill(sk.id)}
                              className={`min-h-[42px] text-left px-2.5 py-2 rounded border transition-colors ${
                                isSelected
                                  ? 'bg-[#1e2430] border-[#c89b3c] text-[#f5e6c4]'
                                  : 'bg-[#151820] border-[#262b36] text-[#a6acb8] hover:border-[#3e4658]'
                              }`}
                            >
                              <div className="flex items-center justify-between gap-1.5 text-xs font-semibold">
                                <span className="truncate">{sk.name}</span>
                                <span className="text-[10px] font-mono-num text-[#c89b3c] shrink-0">
                                  {isSelected ? `#${slotIdx + 1} (+${grant.bonus})` : `+${grant.bonus}`}
                                </span>
                              </div>
                              <div className="text-[10px] text-[#8f96a3] mt-0.5 truncate">
                                {grant.summary}
                              </div>
                            </button>
                          );
                        })}
                      </div>
                    </div>
                  )}
                </div>

                {/* Right Column: Live Paperdoll & Loadout Preview */}
                <div className="bg-[#111317] border border-[#252a34] rounded-md p-3.5 space-y-3">
                  <div className="flex items-center gap-3 pb-3 border-b border-[#20242e]">
                    <div className="bg-[#0d0f13] border border-[#222732] rounded p-1.5 shrink-0">
                      <CharacterPaperdollCanvas
                        appearance={appearance}
                        equipment={previewLoadout.equipment}
                        width={92}
                        height={108}
                        pixelSize={3.9}
                      />
                    </div>
                    <div className="min-w-0 flex-1 space-y-1">
                      <div className="text-sm font-bold text-[#f5e6c4] truncate">
                        {appearance.name}
                      </div>
                      <div className="text-xs text-[#c89b3c]">
                        {origin === 'Custom'
                          ? customSkills.length === 2
                            ? `Custom · ${SKILLS.find((s) => s.id === customSkills[0])?.name} & ${
                                SKILLS.find((s) => s.id === customSkills[1])?.name
                              }`
                            : 'Custom · Select 2 skills'
                          : `${origin} Archetype`}
                      </div>
                      <div className="flex items-center gap-2 text-[11px] font-mono-num text-[#a6acb8] pt-0.5 flex-wrap">
                        <span>HP {previewMaxHp}</span>
                        <span aria-hidden="true">·</span>
                        <span>MP {previewMaxMp}</span>
                        <span aria-hidden="true">·</span>
                        <span>ST {previewMaxStam}</span>
                        <span aria-hidden="true">·</span>
                        <span className="text-[#e5b94c]">{previewLoadout.gold}g</span>
                      </div>
                    </div>
                  </div>

                  {/* Story Hook Preview */}
                  <div className="bg-[#151820] border border-[#262b36] rounded px-3 py-2 space-y-1">
                    <div className="text-[11px] font-semibold text-[#c89b3c]">
                      {originBlurb.hookTitle}
                    </div>
                    <p className="text-[11px] text-[#cbd0da] leading-snug">
                      {originBlurb.arrivalReason}
                    </p>
                  </div>

                  {/* Skill Bonuses */}
                  <div>
                    <div className="text-[11px] font-semibold text-[#a6acb8] mb-1.5">
                      Starting Skills
                    </div>
                    {boostedSkills.length === 0 ? (
                      <div className="text-xs text-[#7c8391]">Select 2 skills to preview.</div>
                    ) : (
                      <div className="grid grid-cols-2 gap-x-3 gap-y-1 text-xs font-mono-num">
                        {boostedSkills.map((sk) => (
                          <div key={sk.id} className="flex items-center justify-between gap-1 text-[#cbd0da]">
                            <span className="truncate font-sans">{sk.name}</span>
                            <span className="text-[#c89b3c] shrink-0">{previewLoadout.skills[sk.id]}</span>
                          </div>
                        ))}
                      </div>
                    )}
                  </div>

                  {/* Equipped Gear Preview */}
                  <div className="pt-2.5 border-t border-[#20242e]">
                    <div className="text-[11px] font-semibold text-[#a6acb8] mb-1.5">
                      Equipped Starting Gear ({equippedPreviewList.length})
                    </div>
                    <div className="space-y-1 text-[11px] text-[#cbd0da]">
                      {equippedPreviewList.map((item) => (
                        <div key={item!.id} className="flex items-center justify-between gap-2">
                          <span className="truncate">{item!.name}</span>
                          <span className="text-[10px] text-[#7c8391] capitalize shrink-0">{item!.slot}</span>
                        </div>
                      ))}
                    </div>
                  </div>

                  {/* Backpack Supplies Preview */}
                  <div className="pt-2.5 border-t border-[#20242e]">
                    <div className="text-[11px] font-semibold text-[#a6acb8] mb-1.5">
                      Starting Pack Supplies
                    </div>
                    <div className="grid grid-cols-2 gap-x-3 gap-y-1 text-[11px] text-[#a6acb8]">
                      {previewLoadout.inventory.map((item) => (
                        <div key={item.id} className="flex items-center justify-between gap-1.5">
                          <span className="truncate">{item.name}</span>
                          <span className="font-mono-num text-[#e7e5e0] shrink-0">x{item.quantity}</span>
                        </div>
                      ))}
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <div className="shrink-0 pt-3 border-t border-[#252a34] grid grid-cols-2 gap-3">
              <button
                type="button"
                onClick={() => setStep('appearance')}
                className="min-h-[44px] py-2.5 px-4 rounded-md border border-[#3d4454] bg-[#1d212b] text-sm font-medium text-[#e7e5e0] hover:bg-[#262b38] whitespace-nowrap"
              >
                Back
              </button>
              <button
                type="button"
                disabled={!canLaunch}
                onClick={() => canLaunch && onStartNew(appearance)}
                className="min-h-[44px] py-2.5 px-4 rounded-md bg-[#c89b3c] text-[#111317] text-sm font-semibold hover:bg-[#d9ac4b] disabled:opacity-45 disabled:cursor-not-allowed whitespace-nowrap"
              >
                {canLaunch ? 'Start Adventure' : `Select ${2 - customSkills.length} More Skill`}
              </button>
            </div>
          </>
        )}
      </div>
    </div>
  );
}
