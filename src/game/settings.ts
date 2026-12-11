export type UiThemePresetId =
  | 'fantasy'
  | 'grimdark'
  | 'slate'
  | 'verdant'
  | 'arcane'
  | 'bloodforge'
  | 'chronicle'
  | 'custom';

export type UiCornerStyle = 'sharp' | 'balanced' | 'ornate';
export type UiFontStyle = 'classic' | 'modern' | 'gothic';
export type UiTextTone = 'auto' | 'ivory' | 'silver' | 'bone' | 'sage';

export interface GameSettings {
  // Audio Settings
  masterVolume: number; // 0..100
  musicVolume: number;  // 0..100
  sfxVolume: number;    // 0..100
  ambientVolume: number;// 0..100
  musicEnabled: boolean;
  muted: boolean;

  // Video / Graphics Settings
  lightingIntensity: number; // 50..180 (percentage)
  shadowOpacity: number;     // 10..90 (percentage)
  renderDistance: number;    // 12..32 (tiles, min 12 is slightly farther than 10-tile boss aggro)
  enableBloom: boolean;
  fastLighting: boolean;

  // Full UI Theme & Appearance Customization
  uiThemePreset: UiThemePresetId;
  uiSurfaceHue: number;        // 0..360
  uiSurfaceSaturation: number; // 0..48
  uiSurfaceLightness: number;  // 5..24
  uiBorderContrast: number;    // 20..100
  uiBackgroundOpacity: number; // 60..100
  uiCornerStyle: UiCornerStyle;
  uiFontStyle: UiFontStyle;
  uiTextTone: UiTextTone;

  // Accent & Highlights
  uiAccentHue: number;         // 0..360
  uiAccentSaturation: number;  // 20..100
  uiAccentLightness: number;   // 30..80

  // Debug Mode Unlock
  debugUnlocked?: boolean;

  // HUD Info Boxes Visibility
  showHudInfoBoxes: boolean;
}

export const SETTINGS_STORAGE_KEY = 'valenford_settings_v1';

export const DEFAULT_SETTINGS: GameSettings = {
  masterVolume: 90,
  musicVolume: 75,
  sfxVolume: 90,
  ambientVolume: 85,
  musicEnabled: true,
  muted: false,

  lightingIntensity: 100,
  shadowOpacity: 40,
  renderDistance: 22,
  enableBloom: true,
  fastLighting: false,

  uiThemePreset: 'fantasy',
  uiSurfaceHue: 28,
  uiSurfaceSaturation: 24,
  uiSurfaceLightness: 11,
  uiBorderContrast: 58,
  uiBackgroundOpacity: 92,
  uiCornerStyle: 'balanced',
  uiFontStyle: 'classic',
  uiTextTone: 'ivory',

  uiAccentHue: 42,
  uiAccentSaturation: 68,
  uiAccentLightness: 53,

  debugUnlocked: false,
  showHudInfoBoxes: true,
};

export interface UiThemePreset {
  id: Exclude<UiThemePresetId, 'custom'>;
  name: string;
  tagline: string;
  // Surface & frame palette
  surfaceHue: number;
  surfaceSat: number;
  surfaceLight: number;
  borderContrast: number;
  bgOpacity: number;
  cornerStyle: UiCornerStyle;
  fontStyle: UiFontStyle;
  textTone: UiTextTone;
  // Accent palette
  hue: number;
  sat: number;
  light: number;
  // Preview swatches
  previewSurfaceHex: string;
  previewBorderHex: string;
  previewHex: string;
}

export const UI_PRESETS: UiThemePreset[] = [
  {
    id: 'fantasy',
    name: 'High Fantasy',
    tagline: 'Oiled walnut panels, burnished bronze borders, and gilded amber.',
    surfaceHue: 28,
    surfaceSat: 24,
    surfaceLight: 11,
    borderContrast: 58,
    bgOpacity: 92,
    cornerStyle: 'balanced',
    fontStyle: 'classic',
    textTone: 'ivory',
    hue: 42,
    sat: 68,
    light: 53,
    previewSurfaceHex: '#251d16',
    previewBorderHex: '#594735',
    previewHex: '#d4a33b',
  },
  {
    id: 'grimdark',
    name: 'Grimdark',
    tagline: 'Ashen ironstone, stark chiseled edges, and dried crimson ember.',
    surfaceHue: 348,
    surfaceSat: 11,
    surfaceLight: 6,
    borderContrast: 72,
    bgOpacity: 95,
    cornerStyle: 'sharp',
    fontStyle: 'gothic',
    textTone: 'bone',
    hue: 354,
    sat: 70,
    light: 47,
    previewSurfaceHex: '#131012',
    previewBorderHex: '#433539',
    previewHex: '#cb2436',
  },
  {
    id: 'slate',
    name: 'Slate',
    tagline: 'Cool graphite surfaces, clean steel hairlines, and glacier sky.',
    surfaceHue: 215,
    surfaceSat: 18,
    surfaceLight: 13,
    borderContrast: 50,
    bgOpacity: 92,
    cornerStyle: 'sharp',
    fontStyle: 'modern',
    textTone: 'silver',
    hue: 204,
    sat: 78,
    light: 58,
    previewSurfaceHex: '#1d242d',
    previewBorderHex: '#3c495a',
    previewHex: '#40b3e7',
  },
  {
    id: 'verdant',
    name: 'Verdant Grove',
    tagline: 'Deep elderwood moss, forest bark frames, and luminous jade.',
    surfaceHue: 150,
    surfaceSat: 22,
    surfaceLight: 9,
    borderContrast: 54,
    bgOpacity: 92,
    cornerStyle: 'balanced',
    fontStyle: 'classic',
    textTone: 'sage',
    hue: 152,
    sat: 64,
    light: 48,
    previewSurfaceHex: '#14201a',
    previewBorderHex: '#304a3d',
    previewHex: '#2cc982',
  },
  {
    id: 'arcane',
    name: 'Arcane Sanctum',
    tagline: 'Midnight astral indigo, vaulted frames, and shimmering amethyst.',
    surfaceHue: 248,
    surfaceSat: 28,
    surfaceLight: 11,
    borderContrast: 64,
    bgOpacity: 90,
    cornerStyle: 'ornate',
    fontStyle: 'classic',
    textTone: 'silver',
    hue: 274,
    sat: 74,
    light: 60,
    previewSurfaceHex: '#191729',
    previewBorderHex: '#413b67',
    previewHex: '#a552e5',
  },
  {
    id: 'bloodforge',
    name: 'Bloodforge',
    tagline: 'Volcanic basalt, blackened forge-iron, and molten copper.',
    surfaceHue: 12,
    surfaceSat: 24,
    surfaceLight: 8,
    borderContrast: 66,
    bgOpacity: 94,
    cornerStyle: 'sharp',
    fontStyle: 'gothic',
    textTone: 'ivory',
    hue: 20,
    sat: 84,
    light: 54,
    previewSurfaceHex: '#1d1412',
    previewBorderHex: '#4b332e',
    previewHex: '#ea6c28',
  },
  {
    id: 'chronicle',
    name: 'Chronicle Tome',
    tagline: 'Warm umber vellum, soft rounded corners, and antique brass.',
    surfaceHue: 34,
    surfaceSat: 26,
    surfaceLight: 15,
    borderContrast: 60,
    bgOpacity: 94,
    cornerStyle: 'ornate',
    fontStyle: 'classic',
    textTone: 'ivory',
    hue: 38,
    sat: 62,
    light: 58,
    previewSurfaceHex: '#332b20',
    previewBorderHex: '#665640',
    previewHex: '#d5a852',
  },
];

const LEGACY_PRESET_MAP: Record<string, Exclude<UiThemePresetId, 'custom'>> = {
  valenford: 'fantasy',
  crimson: 'bloodforge',
  emerald: 'verdant',
  sapphire: 'slate',
  amethyst: 'arcane',
  obsidian: 'grimdark',
};

export function getAccentHsl(hue: number, sat: number, light: number): string {
  return `hsl(${hue}, ${sat}%, ${light}%)`;
}

export function applyGlobalTheme(settings: GameSettings) {
  if (typeof document === 'undefined') return;
  const root = document.documentElement;

  const h = settings.uiAccentHue;
  const s = settings.uiAccentSaturation;
  const l = settings.uiAccentLightness;
  const sh = settings.uiSurfaceHue ?? DEFAULT_SETTINGS.uiSurfaceHue;
  const ss = settings.uiSurfaceSaturation ?? DEFAULT_SETTINGS.uiSurfaceSaturation;
  const sl = settings.uiSurfaceLightness ?? DEFAULT_SETTINGS.uiSurfaceLightness;
  const bc = settings.uiBorderContrast ?? DEFAULT_SETTINGS.uiBorderContrast;
  const bgOp = Math.max(0.6, Math.min(1.0, (settings.uiBackgroundOpacity ?? 92) / 100));
  const hudOp = Math.max(0.55, Math.min(0.96, bgOp * 0.96));

  // Accent tokens
  const accent = `hsl(${h}, ${s}%, ${l}%)`;
  const accentHover = `hsl(${h}, ${Math.min(100, s + 6)}%, ${Math.min(88, l + 7)}%)`;
  const accentActive = `hsl(${h}, ${Math.min(100, s + 8)}%, ${Math.max(18, l - 6)}%)`;
  const accentBorder = `hsla(${h}, ${s}%, ${l}%, 0.65)`;
  const accentSubtle = `hsla(${h}, ${s}%, ${l}%, 0.18)`;
  const accentGlow = `hsla(${h}, ${s}%, ${l}%, 0.34)`;
  const accentText = `hsl(${h}, ${Math.min(92, Math.max(18, s + 10))}%, ${Math.min(94, Math.max(84, l + 28))}%)`;
  const contrast = l > 56 ? '#0e1014' : '#ffffff';

  // Surface depth hierarchy
  const bgCanvas = `hsl(${sh}, ${Math.max(0, ss - 3)}%, ${Math.max(3, sl - 3.5)}%)`;
  const bgCanvasAlpha = `hsla(${sh}, ${Math.max(0, ss - 3)}%, ${Math.max(3, sl - 3.5)}%, ${Math.min(0.94, bgOp)})`;
  const bgSurface = `hsl(${sh}, ${ss}%, ${Math.max(4, sl - 1.5)}%)`;
  const bgFrame = `hsl(${sh}, ${ss}%, ${Math.min(29, sl + 1.5)}%)`;
  const modalBg = `hsla(${sh}, ${ss}%, ${Math.min(29, sl + 1.5)}%, ${bgOp})`;
  const bgElevated = `hsl(${sh}, ${Math.max(0, ss - 2)}%, ${Math.min(35, sl + 5.5)}%)`;
  const bgHover = `hsl(${sh}, ${Math.max(0, ss - 1)}%, ${Math.min(40, sl + 9.5)}%)`;
  const bgHud = `hsla(${sh}, ${ss}%, ${Math.max(4, sl - 1)}%, ${hudOp})`;
  const bgHudSubtle = `hsla(${sh}, ${ss}%, ${Math.max(4, sl - 1)}%, ${Math.max(0.42, hudOp * 0.62)})`;

  // Border tokens scaled by borderContrast (20..100)
  const bFactor = 0.35 + (bc / 100) * 0.9;
  const bSat = Math.min(55, Math.round(ss * 1.15));
  const borderSubtle = `hsl(${sh}, ${bSat}%, ${Math.min(38, Math.round(sl + 5 * bFactor))}%)`;
  const borderDefault = `hsl(${sh}, ${bSat}%, ${Math.min(46, Math.round(sl + 10 * bFactor))}%)`;
  const borderStrong = `hsl(${sh}, ${bSat}%, ${Math.min(54, Math.round(sl + 16 * bFactor))}%)`;
  const borderHover = `hsla(${h}, ${Math.min(85, Math.round(s * 0.78))}%, ${Math.min(74, Math.round(l + 6))}%, 0.65)`;

  // Text palette harmonized with chosen text tone
  const tone = settings.uiTextTone ?? 'auto';
  const toneSpec: Record<UiTextTone, { th: number; ts: number }> = {
    auto: { th: sh, ts: Math.min(18, Math.round(ss * 0.55)) },
    ivory: { th: 38, ts: 22 },
    silver: { th: 214, ts: 16 },
    bone: { th: 34, ts: 10 },
    sage: { th: 142, ts: 15 },
  };
  const { th, ts } = toneSpec[tone] ?? toneSpec.auto;
  const textPrimary = `hsl(${th}, ${ts}%, 90%)`;
  const textSecondary = `hsl(${th}, ${Math.max(3, ts - 2)}%, 78%)`;
  const textMuted = `hsl(${th}, ${Math.max(2, ts - 4)}%, 63%)`;
  const textDim = `hsl(${th}, ${Math.max(2, ts - 5)}%, 49%)`;

  // Corner geometry
  const corners = settings.uiCornerStyle ?? 'balanced';
  const radiusSpec: Record<UiCornerStyle, { sm: string; md: string; lg: string }> = {
    sharp: { sm: '2px', md: '2px', lg: '3px' },
    balanced: { sm: '4px', md: '6px', lg: '8px' },
    ornate: { sm: '6px', md: '10px', lg: '14px' },
  };
  const radii = radiusSpec[corners] ?? radiusSpec.balanced;

  // Typography style
  const font = settings.uiFontStyle ?? 'classic';
  const fontSpec: Record<
    UiFontStyle,
    { display: string; body: string; transform: string; tracking: string }
  > = {
    classic: {
      display: "'Cinzel', Georgia, serif",
      body: "'Plus Jakarta Sans', system-ui, -apple-system, sans-serif",
      transform: 'none',
      tracking: '0.01em',
    },
    modern: {
      display: "'Plus Jakarta Sans', system-ui, -apple-system, sans-serif",
      body: "'Plus Jakarta Sans', system-ui, -apple-system, sans-serif",
      transform: 'none',
      tracking: '-0.01em',
    },
    gothic: {
      display: "'Cinzel', Georgia, serif",
      body: "'Plus Jakarta Sans', system-ui, -apple-system, sans-serif",
      transform: 'uppercase',
      tracking: '0.06em',
    },
  };
  const fonts = fontSpec[font] ?? fontSpec.classic;

  const scrollbarTrack = `hsl(${sh}, ${ss}%, ${Math.max(4, sl - 2)}%)`;
  const scrollbarThumb = `hsl(${sh}, ${bSat}%, ${Math.min(48, Math.round(sl + 14 * bFactor))}%)`;
  const modalShadow = `0 25px 50px -12px rgba(0, 0, 0, 0.84), 0 0 28px -4px ${accentGlow}`;

  root.style.setProperty('--ui-h', String(h));
  root.style.setProperty('--ui-s', `${s}%`);
  root.style.setProperty('--ui-l', `${l}%`);
  root.style.setProperty('--ui-accent', accent);
  root.style.setProperty('--ui-accent-hover', accentHover);
  root.style.setProperty('--ui-accent-active', accentActive);
  root.style.setProperty('--ui-accent-border', accentBorder);
  root.style.setProperty('--ui-accent-subtle', accentSubtle);
  root.style.setProperty('--ui-accent-glow', accentGlow);
  root.style.setProperty('--ui-accent-text', accentText);
  root.style.setProperty('--ui-accent-contrast', contrast);
  root.style.setProperty('--theme-accent', accent);
  root.style.setProperty('--theme-accent-border', accentBorder);

  root.style.setProperty('--ui-bg-opacity', String(bgOp));
  root.style.setProperty('--ui-bg-canvas', bgCanvas);
  root.style.setProperty('--ui-bg-canvas-alpha', bgCanvasAlpha);
  root.style.setProperty('--ui-bg-surface', bgSurface);
  root.style.setProperty('--ui-bg-frame', bgFrame);
  root.style.setProperty('--ui-modal-bg', modalBg);
  root.style.setProperty('--ui-bg-elevated', bgElevated);
  root.style.setProperty('--ui-bg-hover', bgHover);
  root.style.setProperty('--ui-bg-hud', bgHud);
  root.style.setProperty('--ui-bg-hud-subtle', bgHudSubtle);

  root.style.setProperty('--ui-border-subtle', borderSubtle);
  root.style.setProperty('--ui-border-default', borderDefault);
  root.style.setProperty('--ui-border-strong', borderStrong);
  root.style.setProperty('--ui-border-hover', borderHover);

  root.style.setProperty('--ui-text-primary', textPrimary);
  root.style.setProperty('--ui-text-secondary', textSecondary);
  root.style.setProperty('--ui-text-muted', textMuted);
  root.style.setProperty('--ui-text-dim', textDim);
  root.style.setProperty('--ui-text-title', accentText);

  root.style.setProperty('--ui-radius-sm', radii.sm);
  root.style.setProperty('--ui-radius-md', radii.md);
  root.style.setProperty('--ui-radius-lg', radii.lg);

  root.style.setProperty('--ui-font-display', fonts.display);
  root.style.setProperty('--ui-font-body', fonts.body);
  root.style.setProperty('--ui-display-transform', fonts.transform);
  root.style.setProperty('--ui-display-tracking', fonts.tracking);

  root.style.setProperty('--ui-scrollbar-track', scrollbarTrack);
  root.style.setProperty('--ui-scrollbar-thumb', scrollbarThumb);
  root.style.setProperty('--ui-modal-shadow', modalShadow);
}

const VALID_PRESETS = new Set<string>([
  'fantasy',
  'grimdark',
  'slate',
  'verdant',
  'arcane',
  'bloodforge',
  'chronicle',
  'custom',
]);
const VALID_CORNERS = new Set<UiCornerStyle>(['sharp', 'balanced', 'ornate']);
const VALID_FONTS = new Set<UiFontStyle>(['classic', 'modern', 'gothic']);
const VALID_TONES = new Set<UiTextTone>(['auto', 'ivory', 'silver', 'bone', 'sage']);

export function loadStoredSettings(): GameSettings {
  if (typeof window === 'undefined') return { ...DEFAULT_SETTINGS };
  try {
    const raw = localStorage.getItem(SETTINGS_STORAGE_KEY);
    if (!raw) {
      applyGlobalTheme(DEFAULT_SETTINGS);
      return { ...DEFAULT_SETTINGS };
    }
    const parsed = JSON.parse(raw);

    // Migrate legacy preset names cleanly
    const rawPreset = typeof parsed.uiThemePreset === 'string' ? parsed.uiThemePreset : 'fantasy';
    const mappedPreset = LEGACY_PRESET_MAP[rawPreset] ?? rawPreset;
    const presetId: UiThemePresetId = VALID_PRESETS.has(mappedPreset)
      ? (mappedPreset as UiThemePresetId)
      : 'fantasy';
    const matchedPreset = UI_PRESETS.find((p) => p.id === presetId);

    // If upgrading from an older save that didn't store surface settings, seed from preset
    const fallbackSurfaceHue = matchedPreset ? matchedPreset.surfaceHue : DEFAULT_SETTINGS.uiSurfaceHue;
    const fallbackSurfaceSat = matchedPreset ? matchedPreset.surfaceSat : DEFAULT_SETTINGS.uiSurfaceSaturation;
    const fallbackSurfaceLight = matchedPreset ? matchedPreset.surfaceLight : DEFAULT_SETTINGS.uiSurfaceLightness;
    const fallbackBorderContrast = matchedPreset ? matchedPreset.borderContrast : DEFAULT_SETTINGS.uiBorderContrast;
    const fallbackCorner = matchedPreset ? matchedPreset.cornerStyle : DEFAULT_SETTINGS.uiCornerStyle;
    const fallbackFont = matchedPreset ? matchedPreset.fontStyle : DEFAULT_SETTINGS.uiFontStyle;
    const fallbackTone = matchedPreset ? matchedPreset.textTone : DEFAULT_SETTINGS.uiTextTone;

    const loaded: GameSettings = {
      ...DEFAULT_SETTINGS,
      ...parsed,
      uiThemePreset: presetId,
      masterVolume: Math.max(0, Math.min(100, Number(parsed.masterVolume ?? DEFAULT_SETTINGS.masterVolume))),
      musicVolume: Math.max(0, Math.min(100, Number(parsed.musicVolume ?? DEFAULT_SETTINGS.musicVolume))),
      sfxVolume: Math.max(0, Math.min(100, Number(parsed.sfxVolume ?? DEFAULT_SETTINGS.sfxVolume))),
      ambientVolume: Math.max(0, Math.min(100, Number(parsed.ambientVolume ?? DEFAULT_SETTINGS.ambientVolume))),
      lightingIntensity: Math.max(50, Math.min(180, Number(parsed.lightingIntensity ?? DEFAULT_SETTINGS.lightingIntensity))),
      shadowOpacity: Math.max(10, Math.min(90, Number(parsed.shadowOpacity ?? DEFAULT_SETTINGS.shadowOpacity))),
      renderDistance: Math.max(12, Math.min(32, Number(parsed.renderDistance ?? DEFAULT_SETTINGS.renderDistance))),
      fastLighting: Boolean(parsed.fastLighting ?? DEFAULT_SETTINGS.fastLighting),

      uiSurfaceHue: ((Number(parsed.uiSurfaceHue ?? fallbackSurfaceHue) % 360) + 360) % 360,
      uiSurfaceSaturation: Math.max(0, Math.min(48, Number(parsed.uiSurfaceSaturation ?? fallbackSurfaceSat))),
      uiSurfaceLightness: Math.max(5, Math.min(24, Number(parsed.uiSurfaceLightness ?? fallbackSurfaceLight))),
      uiBorderContrast: Math.max(20, Math.min(100, Number(parsed.uiBorderContrast ?? fallbackBorderContrast))),
      uiBackgroundOpacity: Math.max(60, Math.min(100, Number(parsed.uiBackgroundOpacity ?? DEFAULT_SETTINGS.uiBackgroundOpacity))),
      uiCornerStyle: VALID_CORNERS.has(parsed.uiCornerStyle) ? parsed.uiCornerStyle : fallbackCorner,
      uiFontStyle: VALID_FONTS.has(parsed.uiFontStyle) ? parsed.uiFontStyle : fallbackFont,
      uiTextTone: VALID_TONES.has(parsed.uiTextTone) ? parsed.uiTextTone : fallbackTone,

      uiAccentHue: ((Number(parsed.uiAccentHue ?? DEFAULT_SETTINGS.uiAccentHue) % 360) + 360) % 360,
      uiAccentSaturation: Math.max(20, Math.min(100, Number(parsed.uiAccentSaturation ?? DEFAULT_SETTINGS.uiAccentSaturation))),
      uiAccentLightness: Math.max(30, Math.min(80, Number(parsed.uiAccentLightness ?? DEFAULT_SETTINGS.uiAccentLightness))),
      debugUnlocked: false,
      showHudInfoBoxes: Boolean(parsed.showHudInfoBoxes ?? DEFAULT_SETTINGS.showHudInfoBoxes),
    };
    applyGlobalTheme(loaded);
    return loaded;
  } catch {
    applyGlobalTheme(DEFAULT_SETTINGS);
    return { ...DEFAULT_SETTINGS };
  }
}

export function saveStoredSettings(settings: GameSettings) {
  if (typeof window === 'undefined') return;
  try {
    applyGlobalTheme(settings);
    localStorage.setItem(
      SETTINGS_STORAGE_KEY,
      JSON.stringify({ ...settings, debugUnlocked: false })
    );
  } catch {
    // ignore quota errors
  }
}
