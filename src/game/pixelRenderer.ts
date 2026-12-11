import { MATERIALS, TRIM_STYLES, getNpcRenderSpec } from './data';
import {
  BuildingPortal,
  CharacterAppearance,
  Enemy,
  EquipSlot,
  FloatingText,
  GameItem,
  GroundLoot,
  ItemVisuals,
  NPC,
  Particle,
  PlayerCorpse,
  PlayerState,
  Projectile,
  TamedCompanion,
  TileType,
  TreasureMapClue,
  WeatherKind,
  WorldMap,
  WorldNode,
  ZonePortal,
} from './types';

export const TILE_W = 56;
export const TILE_H = 28;

export interface RenderOptions {
  lightingIntensity?: number; // 50..180 (%)
  shadowOpacity?: number;     // 10..90 (%)
  renderDistance?: number;    // 12..32 (tiles, min 12 is slightly farther than 10-tile boss aggro)
  enableBloom?: boolean;
  fastLighting?: boolean;
  weather?: WeatherKind;
  nightSight?: boolean;
  lockedEnemyId?: string | null;
  survivalLevel?: number;
}

let currentShadowFactor = 1.0;
let currentLightIntensity = 1.0;

export function worldToIso(wx: number, wy: number): { ix: number; iy: number } {
  return {
    ix: (wx - wy) * (TILE_W / 2),
    iy: (wx + wy) * (TILE_H / 2),
  };
}

export function isoToWorld(ix: number, iy: number): { wx: number; wy: number } {
  const halfW = TILE_W / 2;
  const halfH = TILE_H / 2;
  const wx = (ix / halfW + iy / halfH) / 2;
  const wy = (iy / halfH - ix / halfW) / 2;
  return { wx, wy };
}

export function rotateGrid(x: number, y: number, rot: number): [number, number] {
  const r = ((rot % 4) + 4) % 4;
  if (r === 1) return [-y, x];
  if (r === 2) return [-x, -y];
  if (r === 3) return [y, -x];
  return [x, y];
}

export function unrotateGrid(rx: number, ry: number, rot: number): [number, number] {
  const r = ((rot % 4) + 4) % 4;
  if (r === 1) return [ry, -rx];
  if (r === 2) return [-rx, -ry];
  if (r === 3) return [-ry, rx];
  return [rx, ry];
}

export function worldToIsoRot(wx: number, wy: number, rot = 0): { ix: number; iy: number } {
  const [rx, ry] = rotateGrid(wx, wy, rot);
  return {
    ix: (rx - ry) * (TILE_W / 2),
    iy: (rx + ry) * (TILE_H / 2),
  };
}

export function isoToWorldRot(ix: number, iy: number, rot = 0): { wx: number; wy: number } {
  const halfW = TILE_W / 2;
  const halfH = TILE_H / 2;
  const rx = (ix / halfW + iy / halfH) / 2;
  const ry = (iy / halfH - ix / halfW) / 2;
  const [wx, wy] = unrotateGrid(rx, ry, rot);
  return { wx, wy };
}

function getTrimColor(trim: ItemVisuals['trim']): string | null {
  const found = TRIM_STYLES.find((t) => t.id === trim);
  if (!found || trim === 'none') return null;
  return found.color;
}

/**
 * Draws a pixelated rectangle snapped to a logical pixel grid `p`
 */
function px(
  ctx: CanvasRenderingContext2D,
  ox: number,
  oy: number,
  p: number,
  gx: number,
  gy: number,
  gw: number,
  gh: number,
  color: string
) {
  ctx.fillStyle = color;
  ctx.fillRect(Math.round(ox + gx * p), Math.round(oy + gy * p), Math.round(gw * p), Math.round(gh * p));
}

export function drawPixelItem(
  ctx: CanvasRenderingContext2D,
  visuals: ItemVisuals,
  cx: number,
  cy: number,
  pixelSize = 3
) {
  const mat = MATERIALS[visuals.material];
  const trimCol = getTrimColor(visuals.trim) || mat.highlightColor;
  const p = pixelSize;
  const ox = cx - 8 * p;
  const oy = cy - 8 * p;

  const arch = visuals.archetype;

  if (arch === 'dagger' || arch === 'shortsword' || arch === 'broadsword' || arch === 'greatsword') {
    const isGreat = arch === 'greatsword';
    const isBroad = arch === 'broadsword';
    const isDagger = arch === 'dagger';
    const bladeLen = isGreat ? 10 : isDagger ? 5 : 8;
    const bladeW = isGreat || isBroad ? 2 : 1.5;

    // Hilt & pommel
    px(ctx, ox, oy, p, 3, 12, 2, 2, trimCol);
    px(ctx, ox, oy, p, 4, 10, 2, 2, visuals.dyeColor);
    // Crossguard
    px(ctx, ox, oy, p, 3, 8, 5, 1.5, trimCol);

    // Blade diagonal steps
    for (let i = 0; i < bladeLen; i++) {
      const bx = 6 + i * 0.8;
      const by = 8 - i * 0.8;
      px(ctx, ox, oy, p, bx, by, bladeW, 1.4, mat.primaryColor);
      px(ctx, ox, oy, p, bx, by, 0.8, 1.0, mat.highlightColor);
      if (visuals.style === 'serrated' && i % 2 === 1) {
        px(ctx, ox, oy, p, bx + bladeW, by + 0.3, 0.8, 0.8, mat.shadowColor);
      }
      if (visuals.style === 'crescent' && i >= bladeLen - 2) {
        px(ctx, ox, oy, p, bx + 1, by - 0.8, 1.2, 1.2, mat.highlightColor);
      }
      if (visuals.style === 'runed' && i % 2 === 0) {
        px(ctx, ox, oy, p, bx + 0.5, by + 0.3, 0.7, 0.7, '#7dd3fc');
      }
    }
  } else if (arch === 'battleaxe') {
    // Haft
    for (let i = 0; i < 11; i++) {
      px(ctx, ox, oy, p, 4 + i * 0.6, 13 - i * 0.8, 1.4, 1.4, '#6b4226');
    }
    // Axe head
    px(ctx, ox, oy, p, 8, 3, 4, 5, mat.primaryColor);
    px(ctx, ox, oy, p, 11, 2, 2, 6, mat.highlightColor);
    if (visuals.style === 'crescent') {
      px(ctx, ox, oy, p, 12, 1, 2, 8, mat.highlightColor);
    }
    px(ctx, ox, oy, p, 9, 4, 2, 2, trimCol);
    if (visuals.style === 'runed') {
      px(ctx, ox, oy, p, 10, 5, 1, 2, '#7dd3fc');
    }
  } else if (arch === 'warstaff') {
    for (let i = 0; i < 12; i++) {
      px(ctx, ox, oy, p, 3 + i * 0.7, 13 - i * 0.8, 1.4, 1.4, mat.primaryColor);
    }
    px(ctx, ox, oy, p, 10, 2, 4, 4, trimCol);
    px(ctx, ox, oy, p, 11, 3, 2, 2, visuals.style === 'runed' ? '#60a5fa' : visuals.dyeColor);
  } else if (arch === 'jerkin' || arch === 'hauberk' || arch === 'plate' || arch === 'tunic') {
    // Torso silhouette
    px(ctx, ox, oy, p, 4, 3, 8, 10, mat.primaryColor);
    px(ctx, ox, oy, p, 2, 4, 2, 5, mat.shadowColor);
    px(ctx, ox, oy, p, 12, 4, 2, 5, mat.shadowColor);
    if (arch === 'plate') {
      // Pauldrons
      px(ctx, ox, oy, p, 1, 3, 4, 3, mat.highlightColor);
      px(ctx, ox, oy, p, 11, 3, 4, 3, mat.highlightColor);
    }
    // Center trim / surcoat dye
    px(ctx, ox, oy, p, 6, 4, 4, 8, visuals.dyeColor);
    px(ctx, ox, oy, p, 4, 9, 8, 1.5, trimCol);
    if (visuals.style === 'runed') {
      px(ctx, ox, oy, p, 7.5, 5.5, 1, 2.5, '#7dd3fc');
    }
  } else if (arch === 'hood') {
    px(ctx, ox, oy, p, 4, 2.5, 8, 9.5, visuals.dyeColor);
    px(ctx, ox, oy, p, 3, 5, 10, 8, mat.primaryColor);
    px(ctx, ox, oy, p, 5.5, 5, 5, 5.5, '#14171f');
    px(ctx, ox, oy, p, 4, 2.5, 8, 1.4, trimCol);
    if (visuals.style === 'runed') {
      px(ctx, ox, oy, p, 7.5, 3, 1, 1.5, '#7dd3fc');
    }
  } else if (arch === 'ironhelm' || arch === 'greathelm' || arch === 'crownedhelm' || arch === 'cap') {
    px(ctx, ox, oy, p, 4, 4, 8, 8, mat.primaryColor);
    px(ctx, ox, oy, p, 5, 3, 6, 2, mat.highlightColor);
    // Visor
    px(ctx, ox, oy, p, 5, 8, 6, 1.5, '#111317');
    px(ctx, ox, oy, p, 4, 6, 8, 1, trimCol);
    if (arch === 'crownedhelm') {
      px(ctx, ox, oy, p, 4, 1, 1.5, 2.5, '#e5b94c');
      px(ctx, ox, oy, p, 7.2, 0.5, 1.6, 3, '#e5b94c');
      px(ctx, ox, oy, p, 10.5, 1, 1.5, 2.5, '#e5b94c');
    }
    if (visuals.style === 'crescent') {
      px(ctx, ox, oy, p, 2.5, 3, 1.5, 3, mat.highlightColor);
      px(ctx, ox, oy, p, 12, 3, 1.5, 3, mat.highlightColor);
    }
  } else if (
    arch === 'trousers' ||
    arch === 'leather_greaves' ||
    arch === 'chain_leggings' ||
    arch === 'plate_greaves'
  ) {
    // Waistband
    px(ctx, ox, oy, p, 3.5, 2, 9, 2, trimCol);
    // Left & right leg guards
    px(ctx, ox, oy, p, 3.5, 4, 3.8, 9.5, mat.primaryColor);
    px(ctx, ox, oy, p, 8.7, 4, 3.8, 9.5, mat.primaryColor);
    px(ctx, ox, oy, p, 4.2, 4.5, 1.6, 8.5, mat.highlightColor);
    px(ctx, ox, oy, p, 9.4, 4.5, 1.6, 8.5, mat.highlightColor);
    if (arch === 'plate_greaves' || arch === 'chain_leggings') {
      // Knee plates
      px(ctx, ox, oy, p, 3.2, 7.2, 4.4, 2.2, mat.highlightColor);
      px(ctx, ox, oy, p, 8.4, 7.2, 4.4, 2.2, mat.highlightColor);
    }
    // Boots / cuffs
    px(ctx, ox, oy, p, 3, 12, 4.4, 2.5, visuals.dyeColor);
    px(ctx, ox, oy, p, 8.6, 12, 4.4, 2.5, visuals.dyeColor);
    if (visuals.style === 'runed') {
      px(ctx, ox, oy, p, 5, 5.5, 1, 1.5, '#7dd3fc');
      px(ctx, ox, oy, p, 10.2, 5.5, 1, 1.5, '#7dd3fc');
    }
  } else if (arch === 'bracers' || arch === 'chain_gloves' || arch === 'plate_gauntlets') {
    // Paired gauntlets / vambraces
    px(ctx, ox, oy, p, 2.5, 4, 4.2, 8.5, mat.primaryColor);
    px(ctx, ox, oy, p, 9.3, 4, 4.2, 8.5, mat.primaryColor);
    px(ctx, ox, oy, p, 3.1, 4.5, 1.5, 7, mat.highlightColor);
    px(ctx, ox, oy, p, 9.9, 4.5, 1.5, 7, mat.highlightColor);
    px(ctx, ox, oy, p, 2.5, 9.5, 4.2, 2.2, trimCol);
    px(ctx, ox, oy, p, 9.3, 9.5, 4.2, 2.2, trimCol);
    if (arch === 'plate_gauntlets') {
      px(ctx, ox, oy, p, 2, 3.5, 5, 2, mat.highlightColor);
      px(ctx, ox, oy, p, 9, 3.5, 5, 2, mat.highlightColor);
    } else {
      px(ctx, ox, oy, p, 3.2, 6.2, 2.8, 2.2, visuals.dyeColor);
      px(ctx, ox, oy, p, 10, 6.2, 2.8, 2.2, visuals.dyeColor);
    }
    if (visuals.style === 'runed') {
      px(ctx, ox, oy, p, 4.1, 6.5, 1, 1.8, '#7dd3fc');
      px(ctx, ox, oy, p, 10.9, 6.5, 1, 1.8, '#7dd3fc');
    }
  } else if (arch === 'buckler' || arch === 'kiteshield' || arch === 'towershield') {
    const w = arch === 'buckler' ? 7 : arch === 'kiteshield' ? 8 : 9;
    const h = arch === 'buckler' ? 7 : arch === 'kiteshield' ? 10 : 12;
    const sx = 8 - w / 2;
    const sy = 8 - h / 2;
    px(ctx, ox, oy, p, sx, sy, w, h, trimCol);
    px(ctx, ox, oy, p, sx + 1, sy + 1, w - 2, h - 2, mat.primaryColor);
    px(ctx, ox, oy, p, sx + 2, sy + 2, w - 4, h - 4, visuals.dyeColor);
    px(ctx, ox, oy, p, 7.2, sy + 2, 1.6, h - 4, mat.highlightColor);
  } else if (arch === 'grimoire') {
    px(ctx, ox, oy, p, 3.5, 2.5, 9, 11, mat.shadowColor);
    px(ctx, ox, oy, p, 4.2, 3.2, 7.8, 9.6, visuals.dyeColor);
    px(ctx, ox, oy, p, 3.5, 2.5, 1.6, 11, trimCol);
    px(ctx, ox, oy, p, 6.8, 5.5, 3, 4.5, trimCol);
    px(ctx, ox, oy, p, 7.6, 6.5, 1.4, 2.5, visuals.style === 'runed' ? '#7dd3fc' : mat.highlightColor);
  } else if (arch === 'parryblade') {
    px(ctx, ox, oy, p, 4, 11, 2, 2, trimCol);
    px(ctx, ox, oy, p, 4.8, 9.5, 1.6, 1.8, visuals.dyeColor);
    px(ctx, ox, oy, p, 2.8, 7.5, 5.6, 1.5, trimCol);
    for (let i = 0; i < 6; i++) {
      px(ctx, ox, oy, p, 6 + i * 0.85, 7.5 - i * 0.85, 1.3, 1.3, mat.primaryColor);
      px(ctx, ox, oy, p, 6 + i * 0.85, 7.5 - i * 0.85, 0.6, 0.9, mat.highlightColor);
    }
  } else if (arch === 'bow') {
    // Recurve stave
    px(ctx, ox, oy, p, 4.2, 2.2, 2.4, 1.5, mat.primaryColor);
    px(ctx, ox, oy, p, 3.0, 3.5, 1.8, 3.2, mat.primaryColor);
    px(ctx, ox, oy, p, 2.6, 6.5, 1.8, 3.0, visuals.dyeColor);
    px(ctx, ox, oy, p, 3.0, 9.5, 1.8, 3.2, mat.primaryColor);
    px(ctx, ox, oy, p, 4.2, 12.5, 2.4, 1.5, mat.primaryColor);
    px(ctx, ox, oy, p, 6.2, 2.4, 1.0, 1.1, trimCol);
    px(ctx, ox, oy, p, 6.2, 12.5, 1.0, 1.1, trimCol);
    // Bowstring
    px(ctx, ox, oy, p, 6.6, 3.5, 0.55, 9.0, '#e2e8f0');
    // Nocked arrow
    px(ctx, ox, oy, p, 4.5, 7.6, 8.2, 0.9, '#cbd5e1');
    px(ctx, ox, oy, p, 12.2, 7.1, 1.8, 1.9, mat.highlightColor);
    px(ctx, ox, oy, p, 4.2, 7.0, 1.3, 2.1, '#f87171');
  } else if (arch === 'fishing_rod') {
    // Handle & reel
    px(ctx, ox, oy, p, 2.5, 12, 2.5, 2, visuals.dyeColor);
    px(ctx, ox, oy, p, 4.5, 10.5, 1.8, 1.8, trimCol);
    // Tapered rod shaft
    for (let i = 0; i < 10; i++) {
      const w = i < 4 ? 1.3 : i < 8 ? 1.0 : 0.7;
      px(ctx, ox, oy, p, 3.8 + i * 0.85, 11.2 - i * 0.92, w, w, mat.primaryColor);
    }
    // Line & bobber at tip
    px(ctx, ox, oy, p, 12.2, 3.2, 0.5, 5.2, '#e2e8f0');
    px(ctx, ox, oy, p, 11.6, 8.2, 1.8, 1.2, '#ef4444');
    px(ctx, ox, oy, p, 11.6, 9.4, 1.8, 1.0, '#f8fafc');
  } else if (arch === 'cloak') {
    px(ctx, ox, oy, p, 4, 3, 8, 11, visuals.dyeColor);
    px(ctx, ox, oy, p, 3, 6, 10, 8, visuals.dyeColor);
    px(ctx, ox, oy, p, 4, 3, 8, 2, trimCol);
    px(ctx, ox, oy, p, 3, 12, 10, 1.5, trimCol);
  } else if (arch === 'signet_ring' || arch === 'gem_ring') {
    // Band
    px(ctx, ox, oy, p, 4.5, 5.5, 7, 7, mat.primaryColor);
    px(ctx, ox, oy, p, 5.8, 6.8, 4.4, 4.4, '#111317');
    px(ctx, ox, oy, p, 5.2, 4.2, 5.6, 2.4, trimCol);
    if (arch === 'gem_ring') {
      px(ctx, ox, oy, p, 6.6, 3.2, 2.8, 2.8, visuals.style === 'runed' ? '#7dd3fc' : visuals.dyeColor);
    } else {
      px(ctx, ox, oy, p, 6.8, 4.4, 2.4, 1.8, visuals.dyeColor);
    }
  } else if (arch === 'cuff_bracelet' || arch === 'runed_bangle') {
    px(ctx, ox, oy, p, 3.5, 5.5, 9, 5.5, mat.primaryColor);
    px(ctx, ox, oy, p, 4.8, 6.8, 6.4, 3.2, '#111317');
    px(ctx, ox, oy, p, 3.5, 5.2, 9, 1.6, trimCol);
    px(ctx, ox, oy, p, 6.8, 4.8, 2.4, 2.2, visuals.style === 'runed' ? '#7dd3fc' : visuals.dyeColor);
  } else if (arch === 'pendant' || arch === 'amulet') {
    // Chain
    px(ctx, ox, oy, p, 4, 2.5, 1.3, 4.5, trimCol);
    px(ctx, ox, oy, p, 10.7, 2.5, 1.3, 4.5, trimCol);
    px(ctx, ox, oy, p, 5.2, 6.2, 5.6, 1.3, trimCol);
    // Medallion
    px(ctx, ox, oy, p, 5.6, 7.5, 4.8, 5.2, mat.primaryColor);
    px(ctx, ox, oy, p, 6.6, 8.5, 2.8, 3.2, arch === 'amulet' ? '#7dd3fc' : visuals.dyeColor);
    px(ctx, ox, oy, p, 6.2, 7.5, 3.6, 1, mat.highlightColor);
  }
}

export function drawPixelCharacter(
  ctx: CanvasRenderingContext2D,
  cx: number,
  cy: number,
  pixelSize: number,
  appearance: CharacterAppearance,
  equipment: Partial<Record<EquipSlot, GameItem>>,
  opts: {
    time?: number;
    walkPhase?: number;
    moveBlend?: number;
    attackProgress?: number; // 0..1
    actionKind?: 'melee' | 'power' | 'cast' | 'gather';
    dodgeProgress?: number; // 0..1
    blocking?: boolean;
    facingLeft?: boolean;
    hitFlash?: boolean;
  } = {}
) {
  const p = pixelSize;
  const t = opts.time ?? 0;
  const walk = opts.walkPhase ?? 0;
  const moveBlend = Math.max(0, Math.min(1, opts.moveBlend ?? 0));
  const atkP = Math.max(0, Math.min(1, opts.attackProgress ?? 0));
  const actionKind = opts.actionKind ?? 'melee';
  const dodgeP = Math.max(0, Math.min(1, opts.dodgeProgress ?? 0));
  const dir = opts.facingLeft ? -1 : 1;

  // 1. Idle breathing & subtle blink
  const idleWeight = (1 - moveBlend) * (atkP > 0 ? 0.25 : 1) * (dodgeP > 0 ? 0 : 1);
  const breath = Math.sin(t * 2.6) * idleWeight;
  const chestBreathY = breath * 0.22;
  const headBreathY = Math.sin(t * 2.6 - 0.55) * 0.24 * idleWeight;
  const cloakSway = Math.sin(t * 2.0) * 0.34 * idleWeight;
  const isBlinking = opts.time !== undefined && t % 4.6 > 4.47 && atkP === 0 && dodgeP === 0;

  // 2. Walk stride & bounce
  const stride = Math.sin(walk) * moveBlend;
  const liftA = Math.max(0, Math.cos(walk)) * moveBlend;
  const liftB = Math.max(0, -Math.cos(walk)) * moveBlend;
  const walkBobY = -Math.abs(Math.sin(walk)) * 0.65 * moveBlend;
  const walkLeanX = dir * 0.35 * moveBlend;

  // 3. Dodge dash pose
  const dashArc = dodgeP > 0 ? Math.sin(dodgeP * Math.PI) : 0;
  const dodgeX = dir * 1.45 * dashArc;
  const dodgeY = 1.35 * dashArc;

  // 4. Blocking stance
  const blockDrop = opts.blocking && atkP === 0 ? 0.65 : 0;
  const blockWidening = opts.blocking && atkP === 0 ? 0.55 : 0;

  // 5. Attack / Cast / Gather pose curves
  let lungeX = 0;
  let lungeY = 0;
  let mainArmLiftX = 0;
  let mainArmLiftY = 0;
  let offArmLiftX = 0;
  let offArmLiftY = 0;
  let swingAngle = dir * (-0.25 + breath * 0.05 + stride * 0.16);
  let slashAlpha = 0;
  let slashSweep = 0;
  let castGlow = 0;

  if (atkP > 0) {
    if (actionKind === 'power') {
      if (atkP < 0.34) {
        const u = atkP / 0.34;
        lungeX = -dir * 1.0 * u;
        lungeY = 0.5 * u;
        mainArmLiftX = -dir * 0.7 * u;
        mainArmLiftY = -2.4 * u;
        offArmLiftX = dir * 0.4 * u;
        swingAngle = dir * (-0.35 - 1.55 * u);
      } else if (atkP < 0.68) {
        const u = (atkP - 0.34) / 0.34;
        const ease = 1 - Math.pow(1 - u, 3);
        lungeX = dir * (-1.0 + 3.1 * ease);
        lungeY = 0.5 + 0.55 * Math.sin(u * Math.PI);
        mainArmLiftX = dir * (-0.7 + 2.9 * ease);
        mainArmLiftY = -2.4 + 3.1 * ease;
        offArmLiftX = -dir * 0.6 * ease;
        swingAngle = dir * (-1.9 + 3.7 * ease);
        slashAlpha = Math.sin(u * Math.PI);
        slashSweep = ease;
      } else {
        const u = (atkP - 0.68) / 0.32;
        const ease = 1 - u;
        lungeX = dir * 2.1 * ease;
        lungeY = 0.35 * ease;
        mainArmLiftX = dir * 2.2 * ease;
        mainArmLiftY = 0.7 * ease;
        swingAngle = dir * (-0.25 + 2.05 * ease);
        slashAlpha = 0.35 * ease;
        slashSweep = 1;
      }
    } else if (actionKind === 'cast') {
      if (atkP < 0.38) {
        const u = atkP / 0.38;
        lungeX = -dir * 0.45 * u;
        lungeY = -0.2 * u;
        mainArmLiftX = dir * 0.4 * u;
        mainArmLiftY = -1.6 * u;
        offArmLiftX = dir * 0.7 * u;
        offArmLiftY = -1.3 * u;
        swingAngle = dir * (0.15 * u - 0.25 * (1 - u));
        castGlow = u * 0.75;
      } else {
        const u = (atkP - 0.38) / 0.62;
        const snap = Math.sin(Math.min(1, u * 2.2) * (Math.PI * 0.5)) * (1 - u * 0.65);
        lungeX = dir * 1.15 * snap;
        lungeY = 0.25 * snap;
        mainArmLiftX = dir * 1.85 * snap;
        mainArmLiftY = -0.85 * snap;
        offArmLiftX = dir * 1.45 * snap;
        offArmLiftY = -0.95 * snap;
        swingAngle = dir * (0.95 * snap - 0.25 * (1 - snap));
        castGlow = Math.max(0, 1 - u * 1.3);
      }
    } else if (actionKind === 'gather') {
      if (atkP < 0.35) {
        const u = atkP / 0.35;
        lungeX = -dir * 0.4 * u;
        mainArmLiftY = -2.1 * u;
        swingAngle = dir * (-0.35 - 1.45 * u);
      } else if (atkP < 0.68) {
        const u = (atkP - 0.35) / 0.33;
        const ease = 1 - Math.pow(1 - u, 2);
        lungeX = dir * 0.9 * ease;
        lungeY = 0.75 * ease;
        mainArmLiftX = dir * 1.1 * ease;
        mainArmLiftY = -2.1 + 2.8 * ease;
        swingAngle = dir * (-1.8 + 2.9 * ease);
      } else {
        const u = (atkP - 0.68) / 0.32;
        const ease = 1 - u;
        lungeX = dir * 0.9 * ease;
        lungeY = 0.75 * ease;
        mainArmLiftX = dir * 1.1 * ease;
        mainArmLiftY = 0.7 * ease;
        swingAngle = dir * (-0.25 + 1.35 * ease);
      }
    } else {
      // Quick melee slash
      if (atkP < 0.24) {
        const u = atkP / 0.24;
        lungeX = -dir * 0.65 * u;
        lungeY = 0.15 * u;
        mainArmLiftX = -dir * 0.75 * u;
        mainArmLiftY = -1.55 * u;
        swingAngle = dir * (-0.3 - 1.15 * u);
      } else if (atkP < 0.60) {
        const u = (atkP - 0.24) / 0.36;
        const ease = 1 - Math.pow(1 - u, 3);
        lungeX = dir * (-0.65 + 2.2 * ease);
        lungeY = 0.15 + 0.45 * Math.sin(u * Math.PI);
        mainArmLiftX = dir * (-0.75 + 2.4 * ease);
        mainArmLiftY = -1.55 + 2.15 * ease;
        offArmLiftX = -dir * 0.55 * ease;
        swingAngle = dir * (-1.45 + 2.95 * ease);
        slashAlpha = Math.sin(u * Math.PI);
        slashSweep = ease;
      } else {
        const u = (atkP - 0.60) / 0.40;
        const ease = 1 - u;
        lungeX = dir * 1.55 * ease;
        lungeY = 0.2 * ease;
        mainArmLiftX = dir * 1.65 * ease;
        mainArmLiftY = 0.6 * ease;
        swingAngle = dir * (-0.25 + 1.75 * ease);
        slashAlpha = 0.28 * ease;
        slashSweep = 1;
      }
    }
  }

  // Ground shadow (stretches/shrinks subtly with stride and dash)
  const shadowScale = 1 - Math.abs(Math.sin(walk)) * 0.08 * moveBlend + dashArc * 0.14;
  ctx.fillStyle = `rgba(0, 0, 0, ${Math.min(0.92, (0.38 - dashArc * 0.08) * currentShadowFactor)})`;
  ctx.beginPath();
  ctx.ellipse(
    cx + (walkLeanX + lungeX * 0.6 + dodgeX * 0.6) * p,
    cy + 2 * p,
    6 * shadowScale * p,
    2.5 * p,
    0,
    0,
    Math.PI * 2
  );
  ctx.fill();

  // Subtle dash speed afterimage behind the player
  if (dashArc > 0.18) {
    ctx.save();
    ctx.globalAlpha = 0.22 * dashArc;
    const ghostX = cx - dir * 5.2 * dashArc * p;
    const ghostY = cy - 16 * p;
    ctx.fillStyle = '#93c5fd';
    ctx.fillRect(Math.round(ghostX - 3 * p), Math.round(ghostY), Math.round(6 * p), Math.round(13 * p));
    ctx.restore();
  }

  const baseOx = cx - 7 * p;
  const baseOy = cy - 18 * p;
  const bodyX = baseOx + (walkLeanX + lungeX + dodgeX) * p;
  const bodyY = baseOy + (walkBobY + lungeY + dodgeY + blockDrop) * p;
  const torsoY = bodyY + chestBreathY * p;
  const headY = bodyY + (headBreathY + (walkBobY * 0.12)) * p;
  const cloakTrail = -dir * (1.05 * moveBlend + 2.2 * dashArc) + cloakSway - lungeX * 0.4;

  const cloak = equipment.cloak?.visuals;
  const chest = equipment.chest?.visuals;
  const legs = equipment.legs?.visuals;
  const arms = equipment.arms?.visuals;
  const helm = equipment.head?.visuals;
  const offhand = equipment.offhand?.visuals;
  const weapon = equipment.weapon?.visuals;
  const ring = equipment.ring?.visuals;
  const bracelet = equipment.bracelet?.visuals;
  const necklace = equipment.necklace?.visuals;

  // 1. Cloak (behind torso, billows with movement, dodge, and wind)
  if (cloak) {
    const trimCol = getTrimColor(cloak.trim) || '#c89b3c';
    px(ctx, bodyX, torsoY, p, 3 + cloakTrail * 0.25, 6, 8, 5, cloak.dyeColor);
    px(
      ctx,
      bodyX,
      torsoY,
      p,
      2 + cloakTrail * 0.75,
      9.5,
      10 + Math.abs(cloakTrail) * 0.45,
      6.5 - dashArc * 0.5,
      cloak.dyeColor
    );
    px(
      ctx,
      bodyX,
      torsoY,
      p,
      3 + cloakTrail * 0.9,
      15 - dashArc * 0.5,
      8 + Math.abs(cloakTrail) * 0.35,
      1,
      trimCol
    );
  }

  // 2. Legs & Boots (horizontal stride + vertical knee lift + combat lunge stance)
  const legSpread = blockWidening + Math.abs(lungeX) * 0.45 + dashArc * 0.95;
  const leg1X = stride * 1.3 * dir - legSpread * 0.55;
  const leg1Y = -liftA * 1.05;
  const leg2X = -stride * 1.3 * dir + legSpread * 0.55;
  const leg2Y = -liftB * 1.05;
  const legsMat = legs ? MATERIALS[legs.material] : null;
  const legColA = legsMat ? legsMat.primaryColor : '#2b2f3a';
  const legColB = legsMat ? legsMat.shadowColor : '#242730';
  const bootColA = legs ? legs.dyeColor : '#4a3222';
  const bootColB = legsMat ? legsMat.shadowColor : '#3b2619';

  px(ctx, bodyX, bodyY, p, 4.5 + leg1X, 13 + leg1Y * 0.75, 2, 4.5, legColA);
  px(ctx, bodyX, bodyY, p, 7.5 + leg2X, 13 + leg2Y * 0.75, 2, 4.5, legColB);
  if (legs && (legs.archetype === 'plate_greaves' || legs.archetype === 'chain_leggings')) {
    const legTrim = getTrimColor(legs.trim) || legsMat!.highlightColor;
    px(ctx, bodyX, bodyY, p, 4.3 + leg1X, 14.3 + leg1Y * 0.85, 2.3, 1.1, legTrim);
    px(ctx, bodyX, bodyY, p, 7.4 + leg2X, 14.3 + leg2Y * 0.85, 2.3, 1.1, legTrim);
  }
  px(ctx, bodyX, bodyY, p, 4.2 + leg1X * 1.08, 16.5 + leg1Y, 2.5, 1.5, bootColA);
  px(ctx, bodyX, bodyY, p, 7.3 + leg2X * 1.08, 16.5 + leg2Y, 2.5, 1.5, bootColB);

  // 3. Chest Armor (with gender-aware shoulder & waist silhouette)
  const isFemale = appearance.gender === 'female';
  const chestMat = chest ? MATERIALS[chest.material] : null;
  const chestColor = chestMat ? chestMat.primaryColor : '#4f5d75';
  const chestHi = chestMat ? chestMat.highlightColor : '#6c7c99';
  const chestTrim = chest ? getTrimColor(chest.trim) : null;
  const dyeCol = chest ? chest.dyeColor : '#3a4659';

  if (isFemale) {
    // Slightly narrower shoulders & tapered waist with subtle bodice highlight
    px(ctx, bodyX, torsoY, p, 4.2, 7.0, 5.6, 2.8, chestColor);
    px(ctx, bodyX, torsoY, p, 4.5, 9.5, 5.0, 2.0, chestColor);
    px(ctx, bodyX, torsoY, p, 4.1, 11.2, 5.8, 2.3, chestColor);
    px(ctx, bodyX, torsoY, p, 5.6, 7.5, 2.8, 5.5, dyeCol);
    px(ctx, bodyX, torsoY, p, 4.6, 7.8, 1.0, 1.2, chestHi);
    px(ctx, bodyX, torsoY, p, 8.4, 7.8, 1.0, 1.2, chestHi);
    px(ctx, bodyX, torsoY, p, 4.3, 11.4, 5.4, 1.1, chestTrim || '#3d291a');
  } else {
    // Broad male torso silhouette
    px(ctx, bodyX, torsoY, p, 3.8, 7, 6.4, 6.5, chestColor);
    // Surcoat/dye tabard
    px(ctx, bodyX, torsoY, p, 5.5, 7.5, 3, 5.5, dyeCol);
    // Belt / trim
    px(ctx, bodyX, torsoY, p, 3.8, 11.5, 6.4, 1.2, chestTrim || '#3d291a');
  }

  if (chest?.archetype === 'hauberk') {
    px(ctx, bodyX, torsoY, p, 4.5, 8, 1, 1, chestHi);
    px(ctx, bodyX, torsoY, p, 8.5, 9, 1, 1, chestHi);
    px(ctx, bodyX, torsoY, p, 4.5, 10, 1, 1, chestHi);
  }
  if (chest?.archetype === 'plate') {
    // Pauldrons
    px(ctx, bodyX, torsoY, p, isFemale ? 2.8 : 2.4, 6.5, 2.4, 2.4, chestHi);
    px(ctx, bodyX, torsoY, p, isFemale ? 8.8 : 9.2, 6.5, 2.4, 2.4, chestHi);
    if (chestTrim) {
      px(ctx, bodyX, torsoY, p, isFemale ? 2.8 : 2.4, 8.2, 2.4, 0.8, chestTrim);
      px(ctx, bodyX, torsoY, p, isFemale ? 8.8 : 9.2, 8.2, 2.4, 0.8, chestTrim);
    }
  }
  if (chest?.style === 'runed') {
    px(ctx, bodyX, torsoY, p, 6.5, 8.5, 1, 2, '#7dd3fc');
  }

  // 3b. Necklace / Pendant at torso collar
  if (necklace) {
    const nMat = MATERIALS[necklace.material];
    const nTrim = getTrimColor(necklace.trim) || nMat.highlightColor;
    px(ctx, bodyX, torsoY, p, 5.2, 7.0, 3.6, 0.75, nTrim);
    px(
      ctx,
      bodyX,
      torsoY,
      p,
      6.4,
      7.6,
      1.2,
      1.2,
      necklace.archetype === 'amulet' || necklace.style === 'runed' ? '#7dd3fc' : necklace.dyeColor
    );
  }

  // Arms & Hands (counter-swing during walk, raise/thrust during attack & cast)
  const leftWalkArmX = dir > 0 ? -stride * 1.15 : stride * 1.05;
  const rightWalkArmX = dir > 0 ? stride * 1.05 : -stride * 1.15;
  const leftArmX = leftWalkArmX + (dir > 0 ? offArmLiftX : mainArmLiftX) - dashArc * dir * 0.8;
  const leftArmY =
    -Math.abs(stride) * 0.25 + (dir > 0 ? offArmLiftY : mainArmLiftY) + breath * 0.16;
  const rightArmX = rightWalkArmX + (dir > 0 ? mainArmLiftX : offArmLiftX) - dashArc * dir * 0.8;
  const rightArmY =
    -Math.abs(stride) * 0.25 + (dir > 0 ? mainArmLiftY : offArmLiftY) + breath * 0.16;

  const armsMat = arms ? MATERIALS[arms.material] : null;
  const sleeveCol = chestColor;
  px(ctx, bodyX, torsoY, p, 2.8 + leftArmX, 7.5 + leftArmY, 1.5, 4, sleeveCol);
  px(ctx, bodyX, torsoY, p, 9.7 + rightArmX, 7.5 + rightArmY, 1.5, 4, sleeveCol);

  if (arms && armsMat) {
    const armTrim = getTrimColor(arms.trim) || armsMat.highlightColor;
    // Vambraces over forearms
    px(ctx, bodyX, torsoY, p, 2.6 + leftArmX, 9.0 + leftArmY, 1.8, 2.2, armsMat.primaryColor);
    px(ctx, bodyX, torsoY, p, 9.6 + rightArmX, 9.0 + rightArmY, 1.8, 2.2, armsMat.primaryColor);
    px(ctx, bodyX, torsoY, p, 2.6 + leftArmX, 9.0 + leftArmY, 1.8, 0.65, armTrim);
    px(ctx, bodyX, torsoY, p, 9.6 + rightArmX, 9.0 + rightArmY, 1.8, 0.65, armTrim);
    // Gauntlet / glove hand covering
    const handCol = arms.archetype === 'bracers' ? appearance.skinColor : armsMat.highlightColor;
    px(ctx, bodyX, torsoY, p, 2.8 + leftArmX, 11 + leftArmY, 1.5, 1.2, handCol);
    px(ctx, bodyX, torsoY, p, 9.7 + rightArmX, 11 + rightArmY, 1.5, 1.2, handCol);
  } else {
    px(ctx, bodyX, torsoY, p, 2.8 + leftArmX, 11 + leftArmY, 1.5, 1.2, appearance.skinColor);
    px(ctx, bodyX, torsoY, p, 9.7 + rightArmX, 11 + rightArmY, 1.5, 1.2, appearance.skinColor);
  }

  // Bracelet wrist cuff accent
  if (bracelet) {
    const bMat = MATERIALS[bracelet.material];
    const bCol = getTrimColor(bracelet.trim) || bMat.highlightColor;
    const wristX = (dir > 0 ? 9.6 + rightArmX : 2.6 + leftArmX);
    const wristY = 10.4 + (dir > 0 ? rightArmY : leftArmY);
    px(ctx, bodyX, torsoY, p, wristX, wristY, 1.7, 0.7, bCol);
    if (bracelet.style === 'runed') {
      px(ctx, bodyX, torsoY, p, wristX + 0.5, wristY, 0.7, 0.7, '#7dd3fc');
    }
  }

  // Ring glint on main hand
  if (ring) {
    const rMat = MATERIALS[ring.material];
    const rCol =
      ring.archetype === 'gem_ring' || ring.style === 'runed'
        ? '#7dd3fc'
        : getTrimColor(ring.trim) || rMat.highlightColor;
    const ringX = (dir > 0 ? 10.1 + rightArmX : 3.0 + leftArmX);
    const ringY = 11.4 + (dir > 0 ? rightArmY : leftArmY);
    px(ctx, bodyX, torsoY, p, ringX, ringY, 0.75, 0.75, rCol);
  }

  // 4. Head, Eyes, Hair, Facial Hair & Helmet
  const hairTrail = cloakTrail * 0.35;
  const hairCol = appearance.hairColor || '#6b4226';
  const hStyle = appearance.hairStyle || 'short';
  const fHair = isFemale ? 'none' : appearance.facialHair || 'none';
  const eyeCol = appearance.eyeColor || '#18181b';
  const isEnclosedHelm = helm?.archetype === 'greathelm';

  // Trailing hair behind shoulders (drawn before face when long/ponytail/braid/curls)
  if (!isEnclosedHelm) {
    if (hStyle === 'long') {
      px(ctx, bodyX, headY, p, 3.7 + hairTrail * 0.4, 2.2, 1.3, 5.6, hairCol);
      px(ctx, bodyX, headY, p, 9.0 + hairTrail * 0.4, 2.2, 1.3, 5.6, hairCol);
    } else if (hStyle === 'braid') {
      px(ctx, bodyX, headY, p, 3.5 + hairTrail * 0.55, 2.6, 1.2, 6.2, hairCol);
      px(ctx, bodyX, headY, p, 3.5 + hairTrail * 0.65, 8.1, 1.2, 0.7, '#d49b35');
    } else if (hStyle === 'ponytail') {
      const tailX = dir > 0 ? 3.2 + hairTrail * 0.55 : 9.6 + hairTrail * 0.55;
      px(ctx, bodyX, headY, p, tailX, 1.8, 1.4, 5.2, hairCol);
      px(ctx, bodyX, headY, p, tailX + 0.1, 1.8, 1.2, 0.7, '#c89b3c');
    } else if (hStyle === 'curls') {
      px(ctx, bodyX, headY, p, 3.6, 2.0, 1.3, 4.4, hairCol);
      px(ctx, bodyX, headY, p, 9.1, 2.0, 1.3, 4.4, hairCol);
    }
  }

  // Head skin base (female has slightly softer chin taper)
  if (isFemale) {
    px(ctx, bodyX, headY, p, 4.6, 2.0, 4.8, 4.3, appearance.skinColor);
    px(ctx, bodyX, headY, p, 5.0, 6.0, 4.0, 0.9, appearance.skinColor);
  } else {
    px(ctx, bodyX, headY, p, 4.5, 2.0, 5.0, 5.0, appearance.skinColor);
  }

  // Eyes & Brows (with subtle periodic blink)
  const eyeOffset = dir > 0 ? 1 : 0;
  const eyeH = isBlinking ? 0.38 : 1.05;
  const eyeY = isBlinking ? 4.4 : 3.95;
  px(ctx, bodyX, headY, p, 5.2 + eyeOffset, eyeY, 0.95, eyeH, eyeCol);
  px(ctx, bodyX, headY, p, 7.2 + eyeOffset, eyeY, 0.95, eyeH, eyeCol);
  if (isFemale && !isBlinking) {
    // Subtle upper lash line
    px(ctx, bodyX, headY, p, 5.0 + eyeOffset, 3.65, 1.15, 0.35, '#18181b');
    px(ctx, bodyX, headY, p, 7.1 + eyeOffset, 3.65, 1.15, 0.35, '#18181b');
  } else if (!isFemale && hStyle !== 'bald') {
    // Male brow ridge in hair color
    px(ctx, bodyX, headY, p, 5.0 + eyeOffset, 3.4, 1.2, 0.45, hairCol);
    px(ctx, bodyX, headY, p, 7.0 + eyeOffset, 3.4, 1.2, 0.45, hairCol);
  }

  // Male Facial Hair (rendered over lower face & chin; visible unless wearing full enclosed greathelm)
  if (!isFemale && fHair !== 'none' && !isEnclosedHelm) {
    const faceShift = dir > 0 ? 0.35 : -0.15;
    if (fHair === 'stubble') {
      ctx.save();
      ctx.globalAlpha = 0.42;
      px(ctx, bodyX, headY, p, 4.6, 5.2, 4.8, 1.8, hairCol);
      ctx.restore();
    } else if (fHair === 'mustache') {
      px(ctx, bodyX, headY, p, 5.1 + faceShift, 5.15, 3.6, 0.95, hairCol);
      px(ctx, bodyX, headY, p, 4.8 + faceShift, 5.45, 0.8, 0.9, hairCol);
      px(ctx, bodyX, headY, p, 8.2 + faceShift, 5.45, 0.8, 0.9, hairCol);
    } else if (fHair === 'goatee') {
      px(ctx, bodyX, headY, p, 5.3 + faceShift, 5.15, 3.2, 0.75, hairCol);
      px(ctx, bodyX, headY, p, 5.8 + faceShift, 5.8, 2.2, 1.7, hairCol);
      px(ctx, bodyX, headY, p, 6.2 + faceShift, 7.2, 1.4, 0.8, hairCol);
    } else if (fHair === 'short_beard') {
      px(ctx, bodyX, headY, p, 4.5, 4.9, 0.9, 2.1, hairCol);
      px(ctx, bodyX, headY, p, 8.6, 4.9, 0.9, 2.1, hairCol);
      px(ctx, bodyX, headY, p, 5.1 + faceShift, 5.15, 3.6, 0.75, hairCol);
      px(ctx, bodyX, headY, p, 4.7, 5.85, 4.6, 1.65, hairCol);
    } else if (fHair === 'full_beard') {
      px(ctx, bodyX, headY, p, 4.4, 4.7, 1.0, 2.6, hairCol);
      px(ctx, bodyX, headY, p, 8.6, 4.7, 1.0, 2.6, hairCol);
      px(ctx, bodyX, headY, p, 4.9 + faceShift, 5.1, 3.8, 0.85, hairCol);
      px(ctx, bodyX, headY, p, 4.6, 5.8, 4.8, 2.7, hairCol);
      px(ctx, bodyX, headY, p, 5.1 + hairTrail * 0.2, 8.2, 3.8, 1.5, hairCol);
    } else if (fHair === 'braided_beard') {
      px(ctx, bodyX, headY, p, 4.4, 4.7, 1.0, 2.5, hairCol);
      px(ctx, bodyX, headY, p, 8.6, 4.7, 1.0, 2.5, hairCol);
      px(ctx, bodyX, headY, p, 4.9 + faceShift, 5.1, 3.8, 0.85, hairCol);
      px(ctx, bodyX, headY, p, 4.7, 5.8, 4.6, 2.1, hairCol);
      // Twin-braid forks & golden beard rings
      px(ctx, bodyX, headY, p, 5.0 + hairTrail * 0.2, 7.7, 1.5, 2.4, hairCol);
      px(ctx, bodyX, headY, p, 7.5 + hairTrail * 0.2, 7.7, 1.5, 2.4, hairCol);
      px(ctx, bodyX, headY, p, 5.0 + hairTrail * 0.2, 9.3, 1.5, 0.65, '#e5b94c');
      px(ctx, bodyX, headY, p, 7.5 + hairTrail * 0.2, 9.3, 1.5, 0.65, '#e5b94c');
    }
  }

  if (helm) {
    const hMat = MATERIALS[helm.material];
    const hTrim = getTrimColor(helm.trim) || hMat.highlightColor;
    if (helm.archetype === 'hood') {
      px(ctx, bodyX, headY, p, 4.0, 1.0, 6.0, 2.3, helm.dyeColor);
      px(ctx, bodyX, headY, p, 3.8, 2.2, 1.1, 4.2, helm.dyeColor);
      px(ctx, bodyX, headY, p, 9.1, 2.2, 1.1, 4.2, helm.dyeColor);
      px(ctx, bodyX, headY, p, 4.0, 2.6, 6.0, 0.65, hTrim);
    } else if (helm.archetype === 'ironhelm' || helm.archetype === 'cap') {
      px(ctx, bodyX, headY, p, 4, 1.2, 6, 2.6, hMat.primaryColor);
      px(ctx, bodyX, headY, p, 6.5, 3, 1, 2.2, hMat.shadowColor);
      px(ctx, bodyX, headY, p, 4, 2.8, 6, 0.8, hTrim);
    } else if (helm.archetype === 'greathelm') {
      px(ctx, bodyX, headY, p, 4, 1.2, 6, 5.8, hMat.primaryColor);
      px(ctx, bodyX, headY, p, 5, 3.8, 4.2, 1.1, '#0f1115');
      px(ctx, bodyX, headY, p, 4, 2.5, 6, 0.8, hTrim);
    } else if (helm.archetype === 'crownedhelm') {
      px(ctx, bodyX, headY, p, 4, 1.4, 6, 5.4, hMat.primaryColor);
      px(ctx, bodyX, headY, p, 5, 3.8, 4.2, 1, '#0f1115');
      px(ctx, bodyX, headY, p, 4, 0.2, 1.2, 1.5, '#e5b94c');
      px(ctx, bodyX, headY, p, 6.4, -0.3, 1.2, 2, '#e5b94c');
      px(ctx, bodyX, headY, p, 8.8, 0.2, 1.2, 1.5, '#e5b94c');
    }
    if (helm.style === 'crescent') {
      px(ctx, bodyX, headY, p, 3, 0.8, 1, 2, hMat.highlightColor);
      px(ctx, bodyX, headY, p, 10, 0.8, 1, 2, hMat.highlightColor);
    }
  } else {
    // Crown & side hair for all 10 styles
    if (hStyle === 'short') {
      px(ctx, bodyX, headY, p, 4.3, 1.2, 5.4, 1.8, hairCol);
      px(ctx, bodyX, headY, p, 4.2, 2.0, 1.0, 2.0, hairCol);
      px(ctx, bodyX, headY, p, 8.8, 2.0, 1.0, 2.0, hairCol);
    } else if (hStyle === 'swept') {
      px(ctx, bodyX, headY, p, 4.1, 1.0, 5.8, 1.9, hairCol);
      px(ctx, bodyX, headY, p, dir > 0 ? 6.2 : 4.2, 2.4, 3.6, 1.1, hairCol);
      px(ctx, bodyX, headY, p, 4.0, 2.0, 1.1, 2.5, hairCol);
      px(ctx, bodyX, headY, p, 8.9, 2.0, 1.1, 2.5, hairCol);
    } else if (hStyle === 'long') {
      px(ctx, bodyX, headY, p, 4.1, 1.1, 5.8, 2.0, hairCol);
      px(ctx, bodyX, headY, p, 4.0, 2.0, 1.2, 3.4, hairCol);
      px(ctx, bodyX, headY, p, 8.8, 2.0, 1.2, 3.4, hairCol);
    } else if (hStyle === 'braid') {
      px(ctx, bodyX, headY, p, 4.3, 1.2, 5.4, 1.8, hairCol);
      px(ctx, bodyX, headY, p, 4.1, 2.0, 1.1, 2.4, hairCol);
      px(ctx, bodyX, headY, p, 8.8, 2.0, 1.1, 2.4, hairCol);
    } else if (hStyle === 'ponytail') {
      px(ctx, bodyX, headY, p, 4.3, 1.2, 5.4, 1.7, hairCol);
      px(ctx, bodyX, headY, p, 5.6, 0.3, 2.8, 1.2, hairCol);
    } else if (hStyle === 'topknot') {
      px(ctx, bodyX, headY, p, 4.4, 1.4, 5.2, 1.4, hairCol);
      px(ctx, bodyX, headY, p, 5.8, -0.3, 2.4, 1.8, hairCol);
      px(ctx, bodyX, headY, p, 5.9, 1.1, 2.2, 0.5, '#c89b3c');
    } else if (hStyle === 'mohawk') {
      px(ctx, bodyX, headY, p, 6.0, -0.6, 2.0, 3.2, hairCol);
      px(ctx, bodyX, headY, p, 5.6, 0.2, 2.8, 1.8, hairCol);
    } else if (hStyle === 'curls') {
      px(ctx, bodyX, headY, p, 3.9, 0.8, 6.2, 2.3, hairCol);
      px(ctx, bodyX, headY, p, 3.6, 1.8, 1.5, 3.2, hairCol);
      px(ctx, bodyX, headY, p, 8.9, 1.8, 1.5, 3.2, hairCol);
      px(ctx, bodyX, headY, p, 4.8, 0.4, 4.4, 1.0, hairCol);
    } else if (hStyle === 'tonsure') {
      px(ctx, bodyX, headY, p, 4.1, 2.0, 1.3, 2.2, hairCol);
      px(ctx, bodyX, headY, p, 8.6, 2.0, 1.3, 2.2, hairCol);
      px(ctx, bodyX, headY, p, 4.2, 2.1, 5.6, 0.85, hairCol);
    }
  }

  // 5. Offhand Equipment (shields, arcane grimoire, or parrying dirk)
  if (offhand) {
    const sMat = MATERIALS[offhand.material];
    const sTrim = getTrimColor(offhand.trim) || sMat.highlightColor;
    const offShiftX = dir > 0 ? leftArmX : rightArmX;
    const offShiftY = dir > 0 ? leftArmY : rightArmY;
    if (offhand.archetype === 'grimoire') {
      const gx = (opts.blocking ? (dir > 0 ? 5.2 : 4.2) : dir > 0 ? 1.4 : 9.8) + offShiftX * 0.7;
      const gy = (opts.blocking ? 7.2 : 9.0) + offShiftY * 0.7;
      px(ctx, bodyX, torsoY, p, gx, gy, 2.8, 3.4, offhand.dyeColor);
      px(ctx, bodyX, torsoY, p, gx, gy, 0.7, 3.4, sTrim);
      px(
        ctx,
        bodyX,
        torsoY,
        p,
        gx + 1.2,
        gy + 1.0,
        1.0,
        1.4,
        offhand.style === 'runed' ? '#7dd3fc' : sMat.highlightColor
      );
    } else if (offhand.archetype === 'parryblade') {
      const offHandX = bodyX + ((dir > 0 ? 3.2 : 10.6) + offShiftX) * p;
      const offHandY = torsoY + (11 + offShiftY) * p;
      ctx.save();
      ctx.translate(offHandX, offHandY);
      ctx.rotate(opts.blocking ? dir * 0.45 : dir * -0.55);
      px(ctx, 0, 0, p, -0.5, -4.5, 1.0, 4.5, sMat.primaryColor);
      px(ctx, 0, 0, p, -1.4, -0.6, 2.8, 0.8, sTrim);
      ctx.restore();
    } else if (offhand.archetype === 'fishing_rod') {
      const offHandX = bodyX + ((dir > 0 ? 3.0 : 10.8) + offShiftX) * p;
      const offHandY = torsoY + (10.5 + offShiftY) * p;
      ctx.save();
      ctx.translate(offHandX, offHandY);
      ctx.rotate(dir * -0.48);
      px(ctx, 0, 0, p, -0.45, -10.5, 0.9, 11.5, sMat.primaryColor);
      px(ctx, 0, 0, p, -0.9, -1.5, 1.8, 1.5, sTrim);
      ctx.restore();
    } else {
      const sx = (opts.blocking ? (dir > 0 ? 5.6 : 3.4) : dir > 0 ? 1.1 : 9.4) + offShiftX * 0.65;
      const sy = (opts.blocking ? 6.4 : 8) + offShiftY * 0.65;
      const sw = offhand.archetype === 'buckler' ? 3.5 : offhand.archetype === 'kiteshield' ? 4 : 4.5;
      const sh = offhand.archetype === 'buckler' ? 3.5 : offhand.archetype === 'kiteshield' ? 5.5 : 6.5;
      px(ctx, bodyX, torsoY, p, sx, sy, sw, sh, sTrim);
      px(ctx, bodyX, torsoY, p, sx + 0.6, sy + 0.6, sw - 1.2, sh - 1.2, sMat.primaryColor);
      px(ctx, bodyX, torsoY, p, sx + 1.1, sy + 1.1, sw - 2.2, sh - 2.2, offhand.dyeColor);
    }
  }

  // 6. Mainhand Weapon (tracks animated hand position & swing/cast/gather angle)
  const mainShiftX = dir > 0 ? rightArmX : leftArmX;
  const mainShiftY = dir > 0 ? rightArmY : leftArmY;
  const handX = bodyX + ((dir > 0 ? 10.5 : 3.2) + mainShiftX) * p;
  const handY = torsoY + (11 + mainShiftY) * p;

  if (weapon) {
    const wMat = MATERIALS[weapon.material];
    const wTrim = getTrimColor(weapon.trim) || wMat.highlightColor;
    const finalAngle = opts.blocking && atkP === 0 ? dir * -0.52 : swingAngle;

    ctx.save();
    ctx.translate(handX, handY);
    ctx.rotate(finalAngle);

    if (weapon.archetype === 'warstaff') {
      px(ctx, 0, 0, p, -0.6, -11, 1.2, 13, wMat.primaryColor);
      px(ctx, 0, 0, p, -1.5, -13, 3, 3, wTrim);
      px(ctx, 0, 0, p, -0.8, -12.3, 1.6, 1.6, weapon.style === 'runed' ? '#60a5fa' : weapon.dyeColor);
    } else if (weapon.archetype === 'bow') {
      // Drawn recurve bow held upright
      px(ctx, 0, 0, p, 0.8, -9.5, 1.2, 10.5, wMat.primaryColor);
      px(ctx, 0, 0, p, -0.6, -10.8, 1.8, 1.6, wTrim);
      px(ctx, 0, 0, p, -0.6, 0.2, 1.8, 1.6, wTrim);
      px(ctx, 0, 0, p, 0.6, -4.5, 1.5, 2.2, weapon.dyeColor);
      px(ctx, 0, 0, p, -1.0, -9.2, 0.45, 9.6, '#e2e8f0');
      if (atkP > 0) {
        px(ctx, 0, 0, p, -1.4, -4.2, 5.4, 0.8, '#e2e8f0');
        px(ctx, 0, 0, p, 3.6, -4.7, 1.3, 1.7, wMat.highlightColor);
      }
    } else if (weapon.archetype === 'battleaxe') {
      px(ctx, 0, 0, p, -0.6, -9, 1.2, 11, '#6b4226');
      px(ctx, 0, 0, p, 0, -9, 3.2, 3.5, wMat.primaryColor);
      px(ctx, 0, 0, p, 2.5, -9.5, 1.2, 4.5, wMat.highlightColor);
    } else {
      const len =
        weapon.archetype === 'greatsword'
          ? 11
          : weapon.archetype === 'broadsword'
          ? 8.5
          : weapon.archetype === 'dagger'
          ? 4.5
          : 7;
      const w = weapon.archetype === 'greatsword' || weapon.archetype === 'broadsword' ? 1.6 : 1.2;
      px(ctx, 0, 0, p, -w / 2, -len, w, len, wMat.primaryColor);
      px(ctx, 0, 0, p, -w / 2, -len, w * 0.5, len, wMat.highlightColor);
      px(ctx, 0, 0, p, -1.8, -0.8, 3.6, 1, wTrim);
      px(ctx, 0, 0, p, -0.6, 0.2, 1.2, 1.8, weapon.dyeColor);
      if (weapon.style === 'runed') {
        px(ctx, 0, 0, p, -0.3, -len + 2, 0.6, len - 3.5, '#7dd3fc');
      }
      if (weapon.style === 'crescent') {
        px(ctx, 0, 0, p, w / 2, -len, 1.2, 1.5, wMat.highlightColor);
      }
    }
    ctx.restore();
  }

  // 7. Weapon Slash Crescent & Arcane Cast Aura VFX
  if (slashAlpha > 0.04) {
    ctx.save();
    ctx.globalAlpha = Math.min(0.85, slashAlpha * (actionKind === 'power' ? 0.85 : 0.65));
    const arcCol =
      actionKind === 'power'
        ? '#fbbf24'
        : weapon?.style === 'runed'
        ? '#7dd3fc'
        : '#f8fafc';
    ctx.strokeStyle = arcCol;
    ctx.lineWidth = (actionKind === 'power' ? 3.2 : 2.1) * (p / 2.4);
    ctx.lineCap = 'round';
    const arcR = (actionKind === 'power' ? 12.5 : 10) * p;
    const arcCx = bodyX + 7 * p + dir * 2.2 * p;
    const arcCy = torsoY + 9.5 * p;
    const startAng = dir > 0 ? -1.35 : Math.PI + 1.35;
    const endAng = dir > 0 ? -1.35 + slashSweep * 2.5 : Math.PI + 1.35 - slashSweep * 2.5;
    ctx.beginPath();
    ctx.arc(arcCx, arcCy, arcR, startAng, endAng, dir < 0);
    ctx.stroke();
    ctx.restore();
  }

  if (castGlow > 0.04) {
    ctx.save();
    ctx.globalAlpha = Math.min(0.85, castGlow * 0.85);
    ctx.strokeStyle = '#60a5fa';
    ctx.lineWidth = 2;
    ctx.beginPath();
    ctx.arc(handX + dir * 2 * p, handY - 3 * p, (2.5 + (1 - castGlow) * 3.5) * p, 0, Math.PI * 2);
    ctx.stroke();
    ctx.restore();
  }

  if (opts.hitFlash) {
    ctx.fillStyle = 'rgba(255, 255, 255, 0.45)';
    ctx.fillRect(Math.round(bodyX + 3 * p), Math.round(torsoY + 2 * p), Math.round(8 * p), Math.round(14 * p));
  }
}

type OffscreenSurface = OffscreenCanvas | HTMLCanvasElement;
type DrawCtx = CanvasRenderingContext2D | OffscreenCanvasRenderingContext2D;

function createOffscreenSurface(w: number, h: number): OffscreenSurface {
  const safeW = Math.max(1, Math.ceil(w));
  const safeH = Math.max(1, Math.ceil(h));
  if (typeof OffscreenCanvas !== 'undefined') {
    return new OffscreenCanvas(safeW, safeH);
  }
  const c = document.createElement('canvas');
  c.width = safeW;
  c.height = safeH;
  return c;
}

function getSurfaceCtx(surface: OffscreenSurface): DrawCtx | null {
  return surface.getContext('2d') as DrawCtx | null;
}

interface CachedLabelSprite {
  surface: OffscreenSurface;
  w: number;
  h: number;
  baselineY: number;
}

const MAX_CACHED_LABELS = 256;
const labelSpriteCache = new Map<string, CachedLabelSprite>();
let labelMeasureCtx: DrawCtx | null = null;

function drawCachedLabel(
  ctx: DrawCtx,
  text: string,
  x: number,
  y: number,
  color: string,
  font: string,
  shadowColor?: string
) {
  if (!text) return;
  const key = `${font}|${color}|${shadowColor ?? ''}|${text}`;
  let entry = labelSpriteCache.get(key);
  if (entry) {
    // Refresh insertion order for LRU eviction
    labelSpriteCache.delete(key);
    labelSpriteCache.set(key, entry);
  } else {
    if (!labelMeasureCtx) {
      labelMeasureCtx = getSurfaceCtx(createOffscreenSurface(1, 1));
    }
    if (!labelMeasureCtx) return;
    labelMeasureCtx.font = font;
    const w = Math.max(8, Math.ceil(labelMeasureCtx.measureText(text).width) + 12);
    const h = 28;
    const baselineY = 20;
    const surface = createOffscreenSurface(w, h);
    const lctx = getSurfaceCtx(surface);
    if (lctx) {
      lctx.imageSmoothingEnabled = false;
      lctx.font = font;
      lctx.textAlign = 'center';
      lctx.textBaseline = 'alphabetic';
      const cx = w / 2;
      if (shadowColor) {
        lctx.fillStyle = shadowColor;
        lctx.fillText(text, cx + 1, baselineY + 1);
      }
      lctx.fillStyle = color;
      lctx.fillText(text, cx, baselineY);
    }
    if (labelSpriteCache.size >= MAX_CACHED_LABELS) {
      const oldestKey = labelSpriteCache.keys().next().value;
      if (oldestKey !== undefined) labelSpriteCache.delete(oldestKey);
    }
    entry = { surface, w, h, baselineY };
    labelSpriteCache.set(key, entry);
  }
  ctx.drawImage(entry.surface, Math.round(x - entry.w / 2), Math.round(y - entry.baselineY));
}

const tileSpriteCache = new Map<string, OffscreenSurface>();

function paintTileDiamond(
  ctx: DrawCtx,
  sx: number,
  sy: number,
  tile: TileType,
  hash: number,
  waterPhase: number,
  waterFrame: number
) {
  const hw = TILE_W / 2;
  const hh = TILE_H / 2;

  let top = '#3d5e37';
  let stroke = 'rgba(0,0,0,0.08)';

  if (tile === 'grass') {
    top = hash < 3 ? '#43693b' : hash < 6 ? '#3d6136' : '#4a7040';
  } else if (tile === 'forest_floor') {
    top = hash < 3 ? '#2c472c' : hash < 6 ? '#263f27' : '#324f31';
  } else if (tile === 'dirt') {
    top = hash < 4 ? '#6e5239' : '#634932';
  } else if (tile === 'cobble') {
    top = hash < 3 ? '#595e69' : hash < 6 ? '#505560' : '#636873';
    stroke = 'rgba(15,17,21,0.28)';
  } else if (tile === 'forge_floor') {
    top = hash < 4 ? '#4a3b37' : '#57433d';
    stroke = 'rgba(200, 100, 40, 0.16)';
  } else if (tile === 'stone') {
    top = hash < 4 ? '#555961' : '#4a4e57';
  } else if (tile === 'ruins_floor') {
    top = hash < 4 ? '#363b45' : '#2e333c';
    stroke = 'rgba(120, 140, 180, 0.12)';
  } else if (tile === 'water') {
    const wave = ((waterFrame + waterPhase) & 3) < 2 ? '#2b5d82' : '#265375';
    top = wave;
  } else if (tile === 'sand') {
    top = hash < 3 ? '#c2a670' : hash < 6 ? '#b89a64' : '#ccb078';
  } else if (tile === 'bridge') {
    top = hash < 4 ? '#784e2d' : '#694326';
    stroke = 'rgba(20,12,6,0.35)';
  } else if (tile === 'wood_floor') {
    top = hash < 3 ? '#593c26' : hash < 6 ? '#4f3521' : '#63442b';
    stroke = 'rgba(18,10,4,0.28)';
  } else if (tile === 'carpet') {
    top = hash < 4 ? '#75292e' : '#662227';
    stroke = 'rgba(200,155,60,0.22)';
  } else if (tile === 'wall') {
    top = '#373b44';
  }

  ctx.beginPath();
  ctx.moveTo(sx, sy);
  ctx.lineTo(sx + hw, sy + hh);
  ctx.lineTo(sx, sy + TILE_H);
  ctx.lineTo(sx - hw, sy + hh);
  ctx.closePath();
  ctx.fillStyle = top;
  ctx.fill();
  ctx.strokeStyle = stroke;
  ctx.lineWidth = 1;
  ctx.stroke();

  if (tile === 'grass' && hash === 1) {
    ctx.fillStyle = '#5c8a4f';
    ctx.fillRect(Math.round(sx - 4), Math.round(sy + hh - 2), 2, 2);
    ctx.fillRect(Math.round(sx + 2), Math.round(sy + hh + 2), 2, 2);
  } else if (tile === 'water' && hash % 2 === 0) {
    ctx.fillStyle = '#5ca4d4';
    const shimmerOff = Math.round(Math.sin(((waterFrame + waterPhase) / 4) * Math.PI * 2) * 3);
    ctx.fillRect(Math.round(sx - 6 + shimmerOff), Math.round(sy + hh), 6, 2);
  } else if (tile === 'bridge' || (tile === 'wood_floor' && hash % 2 === 0)) {
    ctx.fillStyle = '#3b2414';
    ctx.fillRect(Math.round(sx - 10), Math.round(sy + hh - 1), 20, 2);
  }
}

function getTileSprite(tile: TileType, hash: number, waterPhase: number, waterFrame: number): OffscreenSurface {
  const key =
    tile === 'water'
      ? `water_${hash}_${waterPhase}_${waterFrame}`
      : `${tile}_${hash}`;
  let cached = tileSpriteCache.get(key);
  if (cached) return cached;

  cached = createOffscreenSurface(TILE_W + 2, TILE_H + 2);
  const tctx = getSurfaceCtx(cached);
  if (tctx) {
    tctx.imageSmoothingEnabled = false;
    paintTileDiamond(tctx, TILE_W / 2 + 1, 1, tile, hash, waterPhase, waterFrame);
  }
  tileSpriteCache.set(key, cached);
  return cached;
}

function drawTileDiamond(
  ctx: DrawCtx,
  sx: number,
  sy: number,
  tile: TileType,
  tx: number,
  ty: number,
  waterFrame: number
) {
  const hash = ((tx * 73856093) ^ (ty * 19349663)) & 7;
  const waterPhase = tile === 'water' ? (tx + ty) & 3 : 0;
  const sprite = getTileSprite(tile, hash, waterPhase, tile === 'water' ? waterFrame : 0);
  ctx.drawImage(sprite, Math.round(sx - TILE_W / 2 - 1), Math.round(sy - 1));
}

let cachedWallSprite: OffscreenSurface | null = null;
function getWallBlockSprite(): OffscreenSurface {
  if (cachedWallSprite) return cachedWallSprite;
  const hw = TILE_W / 2;
  const hh = TILE_H / 2;
  const wallH = 26;
  const c = createOffscreenSurface(TILE_W + 2, TILE_H + wallH + 2);
  const wctx = getSurfaceCtx(c);
  if (wctx) {
    wctx.imageSmoothingEnabled = false;
    const sx = hw + 1;
    const sy = wallH + 1;

    // Top face
    wctx.beginPath();
    wctx.moveTo(sx, sy - wallH);
    wctx.lineTo(sx + hw, sy + hh - wallH);
    wctx.lineTo(sx, sy + TILE_H - wallH);
    wctx.lineTo(sx - hw, sy + hh - wallH);
    wctx.closePath();
    wctx.fillStyle = '#575d6b';
    wctx.fill();

    // Left face
    wctx.beginPath();
    wctx.moveTo(sx - hw, sy + hh - wallH);
    wctx.lineTo(sx, sy + TILE_H - wallH);
    wctx.lineTo(sx, sy + TILE_H);
    wctx.lineTo(sx - hw, sy + hh);
    wctx.closePath();
    wctx.fillStyle = '#3d424d';
    wctx.fill();

    // Right face
    wctx.beginPath();
    wctx.moveTo(sx + hw, sy + hh - wallH);
    wctx.lineTo(sx, sy + TILE_H - wallH);
    wctx.lineTo(sx, sy + TILE_H);
    wctx.lineTo(sx + hw, sy + hh);
    wctx.closePath();
    wctx.fillStyle = '#2d313a';
    wctx.fill();
  }
  cachedWallSprite = c;
  return c;
}

function drawWallBlock(ctx: DrawCtx, sx: number, sy: number) {
  const sprite = getWallBlockSprite();
  ctx.drawImage(sprite, Math.round(sx - TILE_W / 2 - 1), Math.round(sy - 26 - 1));
}

export interface DayPhaseInfo {
  phase: 'Night' | 'Dawn' | 'Day' | 'Dusk';
  clock: string;
  darkness: number; // 0 = bright noon, 1 = midnight
}

export function getDayPhaseInfo(timeOfDay: number): DayPhaseInfo {
  const t = ((timeOfDay % 1) + 1) % 1;
  const totalMins = Math.floor(t * 24 * 60);
  const hh = String(Math.floor(totalMins / 60)).padStart(2, '0');
  const mm = String(totalMins % 60).padStart(2, '0');

  let phase: DayPhaseInfo['phase'] = 'Day';
  if (t < 0.2 || t >= 0.85) phase = 'Night';
  else if (t < 0.29) phase = 'Dawn';
  else if (t >= 0.74 && t < 0.85) phase = 'Dusk';

  // Smooth darkness curve: 0 across bright daytime, ramping smoothly through dusk/dawn to 1 at midnight
  const sunAngle = (t - 0.515) * Math.PI * 2;
  const sunHeight = Math.cos(sunAngle);
  const darkness = Math.max(0, Math.min(1, 0.45 - sunHeight * 0.75));

  return { phase, clock: `${hh}:${mm}`, darkness };
}

const AMBIENT_STOPS: { t: number; rgb: [number, number, number] }[] = [
  { t: 0.0, rgb: [40, 52, 96] },
  { t: 0.18, rgb: [52, 64, 112] },
  { t: 0.245, rgb: [232, 162, 126] },
  { t: 0.31, rgb: [255, 248, 234] },
  { t: 0.52, rgb: [255, 253, 246] },
  { t: 0.73, rgb: [252, 212, 152] },
  { t: 0.8, rgb: [182, 110, 128] },
  { t: 0.86, rgb: [48, 58, 106] },
  { t: 1.0, rgb: [40, 52, 96] },
];

function getAmbientLightRgb(timeOfDay: number, isDead: boolean): [number, number, number] {
  const t = ((timeOfDay % 1) + 1) % 1;
  let a = AMBIENT_STOPS[0];
  let b = AMBIENT_STOPS[AMBIENT_STOPS.length - 1];
  for (let i = 0; i < AMBIENT_STOPS.length - 1; i++) {
    if (t >= AMBIENT_STOPS[i].t && t <= AMBIENT_STOPS[i + 1].t) {
      a = AMBIENT_STOPS[i];
      b = AMBIENT_STOPS[i + 1];
      break;
    }
  }
  const span = Math.max(0.0001, b.t - a.t);
  const f = (t - a.t) / span;
  let r = Math.round(a.rgb[0] + (b.rgb[0] - a.rgb[0]) * f);
  let g = Math.round(a.rgb[1] + (b.rgb[1] - a.rgb[1]) * f);
  let bl = Math.round(a.rgb[2] + (b.rgb[2] - a.rgb[2]) * f);

  if (isDead) {
    // Spirit vision raises floor brightness at night for safe corpse-run navigation
    r = Math.max(r, 110);
    g = Math.max(g, 118);
    bl = Math.max(bl, 134);
  }
  return [r, g, bl];
}

let cachedLightCanvas: OffscreenSurface | null = null;
function getLightCanvas(w: number, h: number): OffscreenSurface {
  if (!cachedLightCanvas) {
    cachedLightCanvas = createOffscreenSurface(w, h);
  }
  if (cachedLightCanvas.width !== w || cachedLightCanvas.height !== h) {
    cachedLightCanvas.width = w;
    cachedLightCanvas.height = h;
  }
  return cachedLightCanvas;
}

const radialLightSpriteCache = new Map<string, OffscreenSurface>();

function getRadialLightSprite(r: number, g: number, b: number): OffscreenSurface {
  const key = `${r},${g},${b}`;
  let cached = radialLightSpriteCache.get(key);
  if (cached) return cached;

  const size = 128;
  const half = size / 2;
  cached = createOffscreenSurface(size, size);
  const sctx = getSurfaceCtx(cached);
  if (sctx) {
    const grad = sctx.createRadialGradient(half, half, 0, half, half, half);
    grad.addColorStop(0, `rgba(${r}, ${g}, ${b}, 1)`);
    grad.addColorStop(0.45, `rgba(${r}, ${g}, ${b}, 0.55)`);
    grad.addColorStop(1, `rgba(${r}, ${g}, ${b}, 0)`);
    sctx.fillStyle = grad;
    sctx.fillRect(0, 0, size, size);
  }
  radialLightSpriteCache.set(key, cached);
  return cached;
}

function drawRadialLight(
  lctx: DrawCtx,
  x: number,
  y: number,
  radius: number,
  r: number,
  g: number,
  b: number,
  alpha: number
) {
  const effAlpha = Math.min(1, alpha * currentLightIntensity);
  const effRadius = radius * Math.sqrt(currentLightIntensity);
  if (effAlpha <= 0.01 || effRadius <= 1) return;
  const cw = lctx.canvas?.width;
  const ch = lctx.canvas?.height;
  if (cw && ch && (x + effRadius < 0 || x - effRadius > cw || y + effRadius < 0 || y - effRadius > ch)) {
    return;
  }
  const sprite = getRadialLightSprite(r, g, b);
  lctx.globalAlpha = effAlpha;
  lctx.drawImage(sprite, x - effRadius, y - effRadius, effRadius * 2, effRadius * 2);
  lctx.globalAlpha = 1;
}

const treeSpriteCache: Record<'tree_oak' | 'tree_yew', OffscreenSurface | null> = {
  tree_oak: null,
  tree_yew: null,
};

function getTreeSprite(kind: 'tree_oak' | 'tree_yew'): OffscreenSurface {
  const existing = treeSpriteCache[kind];
  if (existing) return existing;

  const isYew = kind === 'tree_yew';
  const c = createOffscreenSurface(42, 76);
  const tctx = getSurfaceCtx(c);
  if (tctx) {
    tctx.imageSmoothingEnabled = false;
    const ox = 21;
    const oy = 64;
    tctx.fillStyle = 'rgba(0,0,0,0.32)';
    tctx.beginPath();
    tctx.ellipse(ox, oy + 2, 16, 8, 0, 0, Math.PI * 2);
    tctx.fill();

    tctx.fillStyle = isYew ? '#4f271b' : '#5e3c23';
    tctx.fillRect(ox - 4, oy - 26, 8, 28);
    tctx.fillStyle = isYew ? '#703827' : '#7d5232';
    tctx.fillRect(ox - 3, oy - 26, 3, 26);

    const cDark = isYew ? '#1d3b2b' : '#244a24';
    const cMid = isYew ? '#2a543c' : '#31632f';
    const cLight = isYew ? '#3b7353' : '#458240';

    tctx.fillStyle = cDark;
    tctx.fillRect(ox - 18, oy - 52, 36, 26);
    tctx.fillStyle = cMid;
    tctx.fillRect(ox - 15, oy - 58, 30, 24);
    tctx.fillStyle = cLight;
    tctx.fillRect(ox - 10, oy - 62, 18, 12);
    if (isYew) {
      tctx.fillStyle = '#b93838';
      tctx.fillRect(ox - 6, oy - 46, 3, 3);
      tctx.fillRect(ox + 5, oy - 52, 3, 3);
    }
  }
  treeSpriteCache[kind] = c;
  return c;
}

function hasDepletedNodeGraphic(kind: WorldNode['kind']): boolean {
  return (
    kind === 'tree_oak' ||
    kind === 'tree_yew' ||
    kind === 'ore_copper' ||
    kind === 'ore_iron' ||
    kind === 'ore_mithril' ||
    kind === 'ore_obsidian' ||
    kind === 'herb_patch'
  );
}

function drawWorldNodeStatic(
  ctx: DrawCtx,
  node: WorldNode,
  sx: number,
  sy: number,
  nightLit: boolean
) {
  if (node.respawnTimer > 0) {
    if (node.kind === 'tree_oak' || node.kind === 'tree_yew') {
      const darkBark = node.kind === 'tree_yew' ? '#4b2a1f' : '#56361f';
      const midBark = node.kind === 'tree_yew' ? '#6c3c2c' : '#7b4d2b';
      const ringCol = node.kind === 'tree_yew' ? '#c57f61' : '#cfa26d';
      ctx.fillStyle = 'rgba(0,0,0,0.28)';
      ctx.fillRect(Math.round(sx - 8), Math.round(sy - 2), 16, 6);
      ctx.fillStyle = darkBark;
      ctx.fillRect(Math.round(sx - 6), Math.round(sy - 7), 12, 8);
      ctx.fillRect(Math.round(sx - 8), Math.round(sy - 2), 3, 3);
      ctx.fillRect(Math.round(sx + 5), Math.round(sy - 2), 3, 3);
      ctx.fillStyle = midBark;
      ctx.fillRect(Math.round(sx - 4), Math.round(sy - 7), 8, 6);
      ctx.fillStyle = ringCol;
      ctx.fillRect(Math.round(sx - 5), Math.round(sy - 9), 10, 4);
      ctx.fillStyle = '#9b7245';
      ctx.fillRect(Math.round(sx - 2), Math.round(sy - 8), 4, 2);
      // Tiny felled woodchips
      ctx.fillStyle = ringCol;
      ctx.fillRect(Math.round(sx - 10), Math.round(sy + 2), 3, 2);
      ctx.fillRect(Math.round(sx + 7), Math.round(sy + 1), 3, 2);
    } else if (node.kind.startsWith('ore_')) {
      const fleckCol =
        node.kind === 'ore_copper'
          ? '#a85a32'
          : node.kind === 'ore_iron'
          ? '#778191'
          : node.kind === 'ore_mithril'
          ? '#408ba8'
          : '#64449e';
      ctx.fillStyle = 'rgba(0,0,0,0.28)';
      ctx.fillRect(Math.round(sx - 11), Math.round(sy - 4), 22, 7);
      ctx.fillStyle = '#2d313a';
      ctx.fillRect(Math.round(sx - 10), Math.round(sy - 6), 20, 7);
      ctx.fillStyle = '#474c58';
      ctx.fillRect(Math.round(sx - 8), Math.round(sy - 7), 7, 4);
      ctx.fillRect(Math.round(sx + 2), Math.round(sy - 6), 6, 4);
      ctx.fillRect(Math.round(sx - 3), Math.round(sy - 3), 5, 3);
      ctx.fillStyle = fleckCol;
      ctx.fillRect(Math.round(sx - 6), Math.round(sy - 5), 2, 2);
      ctx.fillRect(Math.round(sx + 4), Math.round(sy - 4), 2, 2);
    } else if (node.kind === 'herb_patch') {
      ctx.fillStyle = '#28362a';
      ctx.fillRect(Math.round(sx - 5), Math.round(sy - 3), 10, 4);
      ctx.fillStyle = '#3b573b';
      ctx.fillRect(Math.round(sx - 3), Math.round(sy - 4), 2, 2);
      ctx.fillRect(Math.round(sx + 1), Math.round(sy - 3), 2, 2);
    }
    return;
  }

  if (node.kind === 'tree_oak' || node.kind === 'tree_yew') {
    const sprite = getTreeSprite(node.kind);
    ctx.drawImage(sprite, Math.round(sx - 21), Math.round(sy - 64));
  } else if (node.kind.startsWith('ore_')) {
    const oreCol =
      node.kind === 'ore_copper'
        ? '#d97a45'
        : node.kind === 'ore_iron'
        ? '#9aa5b4'
        : node.kind === 'ore_mithril'
        ? '#5ec2e6'
        : '#8b5cf6';
    ctx.fillStyle = '#3f434d';
    ctx.fillRect(Math.round(sx - 13), Math.round(sy - 12), 26, 14);
    ctx.fillStyle = '#565c69';
    ctx.fillRect(Math.round(sx - 10), Math.round(sy - 18), 20, 12);
    ctx.fillStyle = oreCol;
    ctx.fillRect(Math.round(sx - 7), Math.round(sy - 14), 5, 5);
    ctx.fillRect(Math.round(sx + 2), Math.round(sy - 16), 6, 5);
    ctx.fillRect(Math.round(sx - 1), Math.round(sy - 9), 4, 4);
  } else if (node.kind === 'herb_patch') {
    ctx.fillStyle = '#2d5c3b';
    ctx.fillRect(Math.round(sx - 7), Math.round(sy - 6), 14, 7);
    ctx.fillStyle = '#9ee8ff';
    ctx.fillRect(Math.round(sx - 4), Math.round(sy - 8), 3, 3);
    ctx.fillRect(Math.round(sx + 2), Math.round(sy - 7), 3, 3);
  } else if (node.kind === 'anvil_forge') {
    ctx.fillStyle = '#332926';
    ctx.fillRect(Math.round(sx - 18), Math.round(sy - 20), 16, 18);
    ctx.fillStyle = '#4f5561';
    ctx.fillRect(Math.round(sx + 2), Math.round(sy - 10), 14, 6);
    ctx.fillStyle = '#798191';
    ctx.fillRect(Math.round(sx - 1), Math.round(sy - 14), 19, 5);
  } else if (node.kind === 'shrine') {
    ctx.fillStyle = '#474e5c';
    ctx.fillRect(Math.round(sx - 12), Math.round(sy - 28), 24, 30);
  } else if (node.kind === 'treasure_chest') {
    ctx.fillStyle = 'rgba(0,0,0,0.35)';
    ctx.beginPath();
    ctx.ellipse(sx, sy + 2, 12, 6, 0, 0, Math.PI * 2);
    ctx.fill();
    ctx.fillStyle = '#6b3e1e';
    ctx.fillRect(Math.round(sx - 10), Math.round(sy - 13), 20, 14);
    ctx.fillStyle = '#8c532a';
    ctx.fillRect(Math.round(sx - 10), Math.round(sy - 15), 20, 5);
    ctx.fillStyle = '#e5b94c';
    ctx.fillRect(Math.round(sx - 10), Math.round(sy - 10), 20, 2);
    ctx.fillRect(Math.round(sx - 2), Math.round(sy - 11), 4, 5);
    if (node.lockDifficulty && !node.unlocked) {
      // Visible iron padlock shackle for locked chests
      ctx.fillStyle = '#e2e8f0';
      ctx.fillRect(Math.round(sx - 2), Math.round(sy - 13), 4, 2);
      ctx.fillStyle = node.lockDifficulty >= 3 ? '#f87171' : node.lockDifficulty === 2 ? '#fbbf24' : '#94a3b8';
      ctx.fillRect(Math.round(sx - 3), Math.round(sy - 11), 6, 5);
    }
  } else if (node.kind === 'bank_chest') {
    ctx.fillStyle = 'rgba(0,0,0,0.38)';
    ctx.beginPath();
    ctx.ellipse(sx, sy + 2, 14, 7, 0, 0, Math.PI * 2);
    ctx.fill();
    ctx.fillStyle = '#334155';
    ctx.fillRect(Math.round(sx - 12), Math.round(sy - 16), 24, 17);
    ctx.fillStyle = '#475569';
    ctx.fillRect(Math.round(sx - 12), Math.round(sy - 18), 24, 5);
    ctx.fillStyle = '#f59e0b';
    ctx.fillRect(Math.round(sx - 12), Math.round(sy - 13), 24, 2);
    ctx.fillRect(Math.round(sx - 3), Math.round(sy - 14), 6, 6);
    ctx.fillStyle = '#fde68a';
    ctx.fillRect(Math.round(sx - 1), Math.round(sy - 12), 2, 3);
  } else if (node.kind === 'bounty_board') {
    ctx.fillStyle = 'rgba(0,0,0,0.34)';
    ctx.beginPath();
    ctx.ellipse(sx, sy + 2, 14, 6, 0, 0, Math.PI * 2);
    ctx.fill();
    // Wooden posts & board
    ctx.fillStyle = '#5c3419';
    ctx.fillRect(Math.round(sx - 11), Math.round(sy - 24), 3, 25);
    ctx.fillRect(Math.round(sx + 8), Math.round(sy - 24), 3, 25);
    ctx.fillStyle = '#7c4a24';
    ctx.fillRect(Math.round(sx - 13), Math.round(sy - 28), 26, 16);
    ctx.fillStyle = '#4a2b13';
    ctx.fillRect(Math.round(sx - 14), Math.round(sy - 30), 28, 3);
    // Pinned parchment notices
    ctx.fillStyle = '#f5e6c4';
    ctx.fillRect(Math.round(sx - 10), Math.round(sy - 25), 6, 8);
    ctx.fillRect(Math.round(sx - 2), Math.round(sy - 24), 6, 9);
    ctx.fillRect(Math.round(sx + 5), Math.round(sy - 25), 5, 7);
    ctx.fillStyle = '#dc2626';
    ctx.fillRect(Math.round(sx - 8), Math.round(sy - 25), 2, 2);
    ctx.fillRect(Math.round(sx + 0), Math.round(sy - 24), 2, 2);
    ctx.fillRect(Math.round(sx + 7), Math.round(sy - 25), 2, 2);
  } else if (node.kind === 'waystone') {
    ctx.fillStyle = '#3f4552';
    ctx.fillRect(Math.round(sx - 8), Math.round(sy - 30), 16, 32);
    ctx.fillStyle = '#5a6273';
    ctx.fillRect(Math.round(sx - 6), Math.round(sy - 34), 12, 6);
  } else if (node.kind === 'lantern') {
    ctx.fillStyle = 'rgba(0,0,0,0.34)';
    ctx.beginPath();
    ctx.ellipse(sx, sy + 2, 10, 5, 0, 0, Math.PI * 2);
    ctx.fill();
    ctx.fillStyle = '#474c57';
    ctx.fillRect(Math.round(sx - 6), Math.round(sy - 5), 12, 6);
    ctx.fillStyle = '#272a33';
    ctx.fillRect(Math.round(sx - 2), Math.round(sy - 25), 4, 21);
    ctx.fillStyle = '#3b404d';
    ctx.fillRect(Math.round(sx - 6), Math.round(sy - 28), 12, 5);
    if (!nightLit) {
      ctx.fillStyle = '#92400e';
      ctx.fillRect(Math.round(sx - 4), Math.round(sy - 30), 8, 2);
    }
  } else if (node.kind === 'campfire') {
    // Stone ring, crossed logs, and rolled hide bedroll beside the fire
    ctx.fillStyle = 'rgba(0,0,0,0.34)';
    ctx.beginPath();
    ctx.ellipse(sx, sy + 2, 16, 8, 0, 0, Math.PI * 2);
    ctx.fill();
    // Bedroll pad to the right
    ctx.fillStyle = '#5c3c24';
    ctx.fillRect(Math.round(sx + 6), Math.round(sy - 4), 11, 6);
    ctx.fillStyle = '#8b5e3c';
    ctx.fillRect(Math.round(sx + 7), Math.round(sy - 5), 9, 4);
    // Stone ring
    ctx.fillStyle = '#4b5563';
    ctx.fillRect(Math.round(sx - 10), Math.round(sy - 4), 16, 6);
    // Crossed logs
    ctx.fillStyle = '#4a2b13';
    ctx.fillRect(Math.round(sx - 8), Math.round(sy - 6), 12, 3);
    ctx.fillStyle = '#6b3e1e';
    ctx.fillRect(Math.round(sx - 6), Math.round(sy - 8), 8, 3);
  }
}

function drawWorldNodeDynamic(
  ctx: DrawCtx,
  node: WorldNode,
  sx: number,
  sy: number,
  time: number,
  darkness = 0
) {
  if (node.respawnTimer > 0) return;

  if (node.kind.startsWith('ore_')) {
    if (Math.sin(time * 4 + node.x) > 0.4) {
      ctx.fillStyle = '#ffffff';
      ctx.fillRect(Math.round(sx + 3), Math.round(sy - 15), 2, 2);
    }
  } else if (node.kind === 'anvil_forge') {
    const flicker = Math.sin(time * 10) > 0 ? '#f59e0b' : '#ef4444';
    ctx.fillStyle = flicker;
    ctx.fillRect(Math.round(sx - 15), Math.round(sy - 22), 10, 8);
  } else if (node.kind === 'shrine') {
    ctx.fillStyle = '#60a5fa';
    const pulse = 0.6 + 0.4 * Math.sin(time * 3);
    ctx.globalAlpha = pulse;
    ctx.fillRect(Math.round(sx - 5), Math.round(sy - 24), 10, 14);
    ctx.globalAlpha = 1;
  } else if (node.kind === 'treasure_chest' || node.kind === 'bank_chest') {
    if (Math.sin(time * 4 + node.x) > 0.5) {
      ctx.fillStyle = node.kind === 'bank_chest' ? '#fde68a' : '#fef08a';
      ctx.fillRect(Math.round(sx + 4), Math.round(sy - 17), 2, 2);
    }
  } else if (node.kind === 'bounty_board') {
    if (Math.sin(time * 3.5) > 0.2) {
      ctx.fillStyle = '#fbbf24';
      ctx.fillRect(Math.round(sx - 1), Math.round(sy - 33), 2, 2);
    }
  } else if (node.kind === 'waystone') {
    ctx.fillStyle = '#34d399';
    const pulse = 0.55 + 0.45 * Math.sin(time * 2.8 + node.x);
    ctx.globalAlpha = pulse;
    ctx.fillRect(Math.round(sx - 2), Math.round(sy - 26), 4, 16);
    ctx.globalAlpha = 1;
  } else if (node.kind === 'lantern' && darkness > 0.08) {
    const flicker = Math.sin(time * 11 + node.x * 1.7 + node.y) * 1.5;
    ctx.fillStyle = '#ef4444';
    ctx.fillRect(Math.round(sx - 4), Math.round(sy - 34), 8, 6);
    ctx.fillStyle = '#f59e0b';
    ctx.fillRect(Math.round(sx - 3), Math.round(sy - 36 - flicker * 0.4), 6, 6);
    ctx.fillStyle = '#fde047';
    ctx.fillRect(Math.round(sx - 1.5), Math.round(sy - 35 - flicker * 0.6), 3, 4);
  } else if (node.kind === 'campfire') {
    const flicker = Math.sin(time * 13 + node.x) * 1.6;
    ctx.fillStyle = '#ef4444';
    ctx.fillRect(Math.round(sx - 6), Math.round(sy - 12), 8, 6);
    ctx.fillStyle = '#f59e0b';
    ctx.fillRect(Math.round(sx - 5), Math.round(sy - 15 - flicker * 0.4), 6, 6);
    ctx.fillStyle = '#fde047';
    ctx.fillRect(Math.round(sx - 3), Math.round(sy - 14 - flicker * 0.7), 3, 4);
  }
}

function drawWorldNode(
  ctx: DrawCtx,
  node: WorldNode,
  sx: number,
  sy: number,
  time: number,
  darkness = 0
) {
  if (node.respawnTimer > 0) return;
  drawWorldNodeStatic(ctx, node, sx, sy, darkness > 0.08);
  drawWorldNodeDynamic(ctx, node, sx, sy, time, darkness);
}

function drawEnemy(
  ctx: CanvasRenderingContext2D,
  enemy: Enemy,
  sx: number,
  sy: number,
  time = 0,
  facingLeft = false,
  companionMode = false
) {
  if (enemy.dead) return;
  if (companionMode) {
    ctx.save();
    ctx.strokeStyle = 'rgba(52, 211, 153, 0.72)';
    ctx.lineWidth = 1.6;
    ctx.beginPath();
    ctx.ellipse(sx, sy + 2, enemy.isBoss ? 28 : 17, enemy.isBoss ? 14 : 8, 0, 0, Math.PI * 2);
    ctx.stroke();
    ctx.restore();
  } else if (enemy.isElite) {
    ctx.save();
    const pulse = 0.6 + 0.35 * Math.sin(time * 4.2);
    ctx.strokeStyle = `rgba(245, 158, 11, ${pulse})`;
    ctx.lineWidth = 1.8;
    ctx.beginPath();
    ctx.ellipse(sx, sy + 2, 22, 11, 0, 0, Math.PI * 2);
    ctx.stroke();
    ctx.restore();
  }
  const smallKinds =
    enemy.kind === 'hare' ||
    enemy.kind === 'seabird' ||
    enemy.kind === 'crab' ||
    enemy.kind === 'lumimoth' ||
    enemy.kind === 'jelly_wisp' ||
    enemy.kind === 'lantern_wisp';
  const largeKinds =
    enemy.kind === 'stag' ||
    enemy.kind === 'star_fawn' ||
    enemy.kind === 'tide_drake' ||
    enemy.kind === 'ash_wyvern' ||
    enemy.kind === 'golem';
  const p = enemy.isBoss ? 3.2 : enemy.isElite ? 2.75 : smallKinds ? 1.95 : largeKinds ? 2.55 : 2.25;
  const flash = enemy.hitFlash > 0;

  let hoverY = 0;
  let bob = Math.sin(enemy.walkCycle * 2) * 1.4;
  if (enemy.kind === 'hare') {
    bob = -Math.abs(Math.sin(enemy.walkCycle * 2.2)) * 3.2;
  } else if (enemy.kind === 'lumimoth' || enemy.kind === 'seabird') {
    hoverY = -9 + Math.sin(time * 4.2 + enemy.homeX) * 3.5;
    bob = 0;
  } else if (enemy.kind === 'jelly_wisp' || enemy.kind === 'lantern_wisp') {
    hoverY = -8 + Math.sin(time * 3.4 + enemy.homeY) * 3.8;
    bob = 0;
  } else if (enemy.kind === 'ash_wyvern') {
    hoverY = -7 + Math.sin(time * 4.8 + enemy.homeX) * 3.0;
    bob = 0;
  }

  // Shadow
  const shadowScale = hoverY < -3 ? 0.72 : 1;
  ctx.fillStyle = `rgba(0, 0, 0, ${Math.min(0.92, 0.38 * currentShadowFactor)})`;
  ctx.beginPath();
  ctx.ellipse(sx, sy + 2, 7 * p * shadowScale, 2.8 * p * shadowScale, 0, 0, Math.PI * 2);
  ctx.fill();

  ctx.save();
  ctx.translate(sx, sy);
  if (facingLeft) ctx.scale(-1, 1);

  const ox = -6 * p;
  const oy = -14 * p + bob + hoverY;

  if (enemy.kind === 'hare') {
    const fur = flash ? '#ffffff' : '#c7a47d';
    ctx.fillStyle = fur;
    ctx.fillRect(ox + 3 * p, oy + 9 * p, 6 * p, 4 * p); // body
    ctx.fillRect(ox + 7 * p, oy + 7 * p, 3.2 * p, 3.2 * p); // head
    ctx.fillStyle = flash ? '#ffffff' : '#b38b62';
    ctx.fillRect(ox + 7.2 * p, oy + 3.5 * p, 1.2 * p, 3.6 * p); // ear 1
    ctx.fillRect(ox + 8.8 * p, oy + 4.0 * p, 1.1 * p, 3.2 * p); // ear 2
    ctx.fillStyle = '#f4a3b5';
    ctx.fillRect(ox + 7.5 * p, oy + 4.3 * p, 0.6 * p, 2.2 * p); // inner ear
    ctx.fillStyle = '#f8fafc';
    ctx.fillRect(ox + 1.8 * p, oy + 9.5 * p, 1.8 * p, 1.8 * p); // cotton tail
    ctx.fillStyle = '#18181b';
    ctx.fillRect(ox + 9.2 * p, oy + 8 * p, 0.9 * p, 0.9 * p); // eye
    ctx.fillStyle = '#a6825c';
    ctx.fillRect(ox + 3.8 * p, oy + 13 * p, 1.4 * p, 1.6 * p);
    ctx.fillRect(ox + 7.2 * p, oy + 13 * p, 1.4 * p, 1.6 * p);
  } else if (enemy.kind === 'fox') {
    const coat = flash ? '#ffffff' : '#d9622b';
    ctx.fillStyle = coat;
    ctx.fillRect(ox + 2.5 * p, oy + 8 * p, 7.5 * p, 4 * p); // torso
    ctx.fillRect(ox + 8.5 * p, oy + 5.8 * p, 3.6 * p, 3.4 * p); // head
    ctx.fillRect(ox - 1 * p, oy + 7.5 * p, 4 * p, 2.4 * p); // tail base
    ctx.fillStyle = '#f8fafc';
    ctx.fillRect(ox - 1.5 * p, oy + 7.5 * p, 1.8 * p, 2.2 * p); // white tail tip
    ctx.fillRect(ox + 9.2 * p, oy + 8.2 * p, 2.6 * p, 1.2 * p); // muzzle cheek
    ctx.fillStyle = coat;
    ctx.fillRect(ox + 8.6 * p, oy + 4 * p, 1.2 * p, 2 * p); // ear
    ctx.fillRect(ox + 10.6 * p, oy + 4.2 * p, 1.2 * p, 1.8 * p); // ear
    ctx.fillStyle = '#292524';
    ctx.fillRect(ox + 3 * p, oy + 12 * p, 1.3 * p, 2.6 * p);
    ctx.fillRect(ox + 8.4 * p, oy + 12 * p, 1.3 * p, 2.6 * p);
    ctx.fillRect(ox + 11.7 * p, oy + 7.4 * p, 0.9 * p, 0.9 * p); // nose
    ctx.fillStyle = '#fbbf24';
    ctx.fillRect(ox + 10.3 * p, oy + 6.6 * p, 0.9 * p, 0.9 * p); // eye
  } else if (enemy.kind === 'seabird') {
    const flap = Math.sin(time * 9 + enemy.homeY) * 2.4 * p;
    ctx.fillStyle = flash ? '#ffffff' : '#f8fafc';
    ctx.fillRect(ox + 3 * p, oy + 7.5 * p, 6 * p, 3.4 * p); // body
    ctx.fillRect(ox + 8 * p, oy + 6 * p, 2.8 * p, 2.6 * p); // head
    ctx.fillStyle = flash ? '#ffffff' : '#64748b';
    ctx.fillRect(ox + 3.5 * p, oy + 5.5 * p + flap * 0.45, 4.5 * p, 2.8 * p); // wing
    ctx.fillStyle = '#f59e0b';
    ctx.fillRect(ox + 10.6 * p, oy + 7 * p, 2.2 * p, 1 * p); // beak
    ctx.fillStyle = '#1e293b';
    ctx.fillRect(ox + 9.4 * p, oy + 6.6 * p, 0.8 * p, 0.8 * p); // eye
  } else if (enemy.kind === 'moss_turtle') {
    ctx.fillStyle = flash ? '#ffffff' : '#84cc16';
    ctx.fillRect(ox + 8.8 * p, oy + 9.2 * p, 2.8 * p, 2.3 * p); // head
    ctx.fillRect(ox + 3 * p, oy + 12.2 * p, 1.6 * p, 2 * p); // legs
    ctx.fillRect(ox + 7.2 * p, oy + 12.2 * p, 1.6 * p, 2 * p);
    ctx.fillStyle = flash ? '#ffffff' : '#3f6212';
    ctx.fillRect(ox + 2 * p, oy + 7.5 * p, 7.6 * p, 5 * p); // shell
    ctx.fillStyle = flash ? '#ffffff' : '#65a30d';
    ctx.fillRect(ox + 3 * p, oy + 6.4 * p, 5.6 * p, 2.2 * p); // dome
    ctx.fillStyle = '#4ade80';
    ctx.fillRect(ox + 3.8 * p, oy + 5.6 * p, 2 * p, 1.4 * p); // moss patch
    ctx.fillRect(ox + 6.4 * p, oy + 6.2 * p, 1.5 * p, 1.2 * p);
    ctx.fillStyle = '#18181b';
    ctx.fillRect(ox + 10.4 * p, oy + 9.7 * p, 0.8 * p, 0.8 * p);
  } else if (enemy.kind === 'stag') {
    const coat = flash ? '#ffffff' : '#854d0e';
    ctx.fillStyle = coat;
    ctx.fillRect(ox + 1.8 * p, oy + 6.5 * p, 8.2 * p, 4.6 * p); // body
    ctx.fillRect(ox + 8.2 * p, oy + 3.5 * p, 2.6 * p, 4.2 * p); // neck
    ctx.fillRect(ox + 8.8 * p, oy + 2.4 * p, 3.4 * p, 2.6 * p); // head
    ctx.fillStyle = '#fef3c7';
    ctx.fillRect(ox + 1.2 * p, oy + 7.2 * p, 1.3 * p, 2.2 * p); // rump
    ctx.fillStyle = '#e7e5e4';
    // Branching antlers
    ctx.fillRect(ox + 8.6 * p, oy - 1.5 * p, 0.9 * p, 4 * p);
    ctx.fillRect(ox + 6.8 * p, oy - 1 * p, 2 * p, 0.8 * p);
    ctx.fillRect(ox + 9.5 * p, oy - 0.5 * p, 2 * p, 0.8 * p);
    ctx.fillStyle = '#5c3409';
    ctx.fillRect(ox + 2.4 * p, oy + 11 * p, 1.3 * p, 3.8 * p);
    ctx.fillRect(ox + 7.8 * p, oy + 11 * p, 1.3 * p, 3.8 * p);
    ctx.fillStyle = '#18181b';
    ctx.fillRect(ox + 10.6 * p, oy + 3.1 * p, 0.8 * p, 0.8 * p);
  } else if (enemy.kind === 'boar') {
    const hide = flash ? '#ffffff' : '#573b26';
    ctx.fillStyle = hide;
    ctx.fillRect(ox + 1.6 * p, oy + 6.8 * p, 8.8 * p, 5.4 * p); // stout body
    ctx.fillRect(ox + 8.6 * p, oy + 7.2 * p, 3.4 * p, 3.8 * p); // snout/head
    ctx.fillStyle = '#3f2a1d';
    ctx.fillRect(ox + 2.5 * p, oy + 5.8 * p, 6.5 * p, 1.5 * p); // dorsal mane
    ctx.fillRect(ox + 2.4 * p, oy + 12.2 * p, 1.6 * p, 2.4 * p);
    ctx.fillRect(ox + 8 * p, oy + 12.2 * p, 1.6 * p, 2.4 * p);
    ctx.fillStyle = '#fef3c7';
    ctx.fillRect(ox + 11 * p, oy + 8.6 * p, 1.5 * p, 1.1 * p); // tusk
    ctx.fillRect(ox + 11.8 * p, oy + 7.8 * p, 0.9 * p, 1.2 * p);
    ctx.fillStyle = '#f59e0b';
    ctx.fillRect(ox + 10 * p, oy + 7.9 * p, 0.9 * p, 0.9 * p); // eye
  } else if (enemy.kind === 'crab') {
    const pinch = Math.sin(time * 5.2 + enemy.homeX) * 1.1 * p;
    ctx.fillStyle = flash ? '#ffffff' : '#e15b43';
    ctx.fillRect(ox + 2.2 * p, oy + 8.5 * p, 7.6 * p, 4.2 * p); // shell
    ctx.fillStyle = '#fda4af';
    ctx.fillRect(ox + 3.6 * p, oy + 9.2 * p, 1.6 * p, 1.2 * p);
    ctx.fillRect(ox + 6.8 * p, oy + 9.6 * p, 1.4 * p, 1.1 * p);
    ctx.fillStyle = flash ? '#ffffff' : '#c2410c';
    ctx.fillRect(ox + 0.6 * p, oy + 6.2 * p + pinch * 0.4, 2 * p, 2.4 * p); // left claw
    ctx.fillRect(ox + 9.4 * p, oy + 6.2 * p - pinch * 0.4, 2 * p, 2.4 * p); // right claw
    // scurrying legs
    ctx.fillRect(ox + 2.6 * p, oy + 12.6 * p, 1.1 * p, 1.8 * p);
    ctx.fillRect(ox + 5.2 * p, oy + 12.6 * p, 1.1 * p, 1.8 * p);
    ctx.fillRect(ox + 7.8 * p, oy + 12.6 * p, 1.1 * p, 1.8 * p);
    ctx.fillStyle = '#18181b';
    ctx.fillRect(ox + 4.2 * p, oy + 7.6 * p, 0.9 * p, 0.9 * p);
    ctx.fillRect(ox + 7 * p, oy + 7.6 * p, 0.9 * p, 0.9 * p);
  } else if (enemy.kind === 'ram') {
    ctx.fillStyle = flash ? '#ffffff' : '#d6d3d1';
    ctx.fillRect(ox + 1.8 * p, oy + 6.8 * p, 8 * p, 5.2 * p); // wool
    ctx.fillStyle = flash ? '#ffffff' : '#44403c';
    ctx.fillRect(ox + 8.8 * p, oy + 5.8 * p, 3.4 * p, 3.6 * p); // dark head
    ctx.fillRect(ox + 2.6 * p, oy + 12 * p, 1.5 * p, 2.8 * p);
    ctx.fillRect(ox + 7.6 * p, oy + 12 * p, 1.5 * p, 2.8 * p);
    ctx.fillStyle = '#a8a29e';
    ctx.fillRect(ox + 7.4 * p, oy + 4.5 * p, 3.2 * p, 1.6 * p); // curled horn top
    ctx.fillRect(ox + 7 * p, oy + 5.8 * p, 1.6 * p, 2.2 * p); // horn curl
    ctx.fillStyle = '#fbbf24';
    ctx.fillRect(ox + 10.6 * p, oy + 6.8 * p, 0.9 * p, 0.9 * p);
  } else if (enemy.kind === 'lumimoth') {
    const flap = Math.sin(time * 10 + enemy.homeX) * 2.2 * p;
    ctx.fillStyle = flash ? '#ffffff' : '#38bdf8';
    ctx.fillRect(ox + 1 * p, oy + 5 * p + flap * 0.35, 4.4 * p, 5.5 * p); // left wing
    ctx.fillRect(ox + 6.6 * p, oy + 5 * p - flap * 0.35, 4.4 * p, 5.5 * p); // right wing
    ctx.fillStyle = '#a78bfa';
    ctx.fillRect(ox + 1.8 * p, oy + 6.2 * p + flap * 0.35, 2.5 * p, 2.5 * p);
    ctx.fillRect(ox + 7.7 * p, oy + 6.2 * p - flap * 0.35, 2.5 * p, 2.5 * p);
    ctx.fillStyle = '#e0f2fe';
    ctx.fillRect(ox + 2.5 * p, oy + 7 * p + flap * 0.35, 1.1 * p, 1.1 * p);
    ctx.fillRect(ox + 8.4 * p, oy + 7 * p - flap * 0.35, 1.1 * p, 1.1 * p);
    ctx.fillStyle = '#f8fafc';
    ctx.fillRect(ox + 5 * p, oy + 5.8 * p, 2 * p, 5.4 * p); // fuzzy body
    ctx.fillStyle = '#bae6fd';
    ctx.fillRect(ox + 4.4 * p, oy + 3.8 * p, 0.8 * p, 2 * p); // antenna
    ctx.fillRect(ox + 6.8 * p, oy + 3.8 * p, 0.8 * p, 2 * p);
  } else if (enemy.kind === 'star_fawn') {
    ctx.fillStyle = flash ? '#ffffff' : '#e0e7ff';
    ctx.fillRect(ox + 2.2 * p, oy + 7 * p, 7.6 * p, 4.2 * p); // pearlescent body
    ctx.fillRect(ox + 8.2 * p, oy + 4.2 * p, 2.4 * p, 3.6 * p); // neck
    ctx.fillRect(ox + 8.6 * p, oy + 3.2 * p, 3.2 * p, 2.4 * p); // head
    ctx.fillStyle = '#67e8f9';
    ctx.fillRect(ox + 0.6 * p, oy + 6.8 * p, 2 * p, 2.6 * p); // ethereal tail
    ctx.fillRect(ox + 7.6 * p, oy + 4.5 * p, 1.2 * p, 3 * p); // mane
    ctx.fillStyle = '#fde047';
    ctx.fillRect(ox + 10.6 * p, oy + 0.8 * p, 1 * p, 2.6 * p); // star horn
    ctx.fillRect(ox + 4 * p, oy + 8 * p, 1 * p, 1 * p); // star spots
    ctx.fillRect(ox + 6.4 * p, oy + 9 * p, 1 * p, 1 * p);
    ctx.fillStyle = '#c7d2fe';
    ctx.fillRect(ox + 2.8 * p, oy + 11.2 * p, 1.2 * p, 3.4 * p);
    ctx.fillRect(ox + 7.8 * p, oy + 11.2 * p, 1.2 * p, 3.4 * p);
    ctx.fillStyle = '#38bdf8';
    ctx.fillRect(ox + 10.2 * p, oy + 3.9 * p, 0.8 * p, 0.8 * p);
  } else if (enemy.kind === 'jelly_wisp') {
    const sway = Math.sin(time * 5 + enemy.homeX) * 0.9 * p;
    ctx.fillStyle = flash ? '#ffffff' : '#22d3ee';
    ctx.fillRect(ox + 2.6 * p, oy + 4.5 * p, 6.8 * p, 4.5 * p); // bell
    ctx.fillStyle = '#a855f7';
    ctx.fillRect(ox + 4.2 * p, oy + 5.6 * p, 3.6 * p, 2.4 * p); // glowing core
    ctx.fillStyle = '#67e8f9';
    ctx.fillRect(ox + 3.2 * p + sway * 0.5, oy + 9 * p, 1 * p, 4.2 * p);
    ctx.fillRect(ox + 5.4 * p - sway * 0.5, oy + 9 * p, 1.1 * p, 4.8 * p);
    ctx.fillRect(ox + 7.6 * p + sway * 0.5, oy + 9 * p, 1 * p, 3.9 * p);
  } else if (enemy.kind === 'lantern_wisp') {
    const orbit = Math.cos(time * 4 + enemy.homeX) * 3.5 * p;
    ctx.fillStyle = 'rgba(52, 211, 153, 0.35)';
    ctx.beginPath();
    ctx.arc(0, oy + 7.5 * p, 4.6 * p, 0, Math.PI * 2);
    ctx.fill();
    ctx.fillStyle = flash ? '#ffffff' : '#34d399';
    ctx.fillRect(ox + 4 * p, oy + 5.5 * p, 4 * p, 4 * p);
    ctx.fillStyle = '#fef08a';
    ctx.fillRect(ox + 4.8 * p, oy + 6.3 * p, 2.4 * p, 2.4 * p);
    ctx.fillRect(orbit - 0.8 * p, oy + 4 * p, 1.3 * p, 1.3 * p);
  } else if (enemy.kind === 'crystal_fox') {
    ctx.fillStyle = flash ? '#ffffff' : '#0284c7';
    ctx.fillRect(ox + 2.6 * p, oy + 7.8 * p, 7.2 * p, 4 * p);
    ctx.fillRect(ox + 8.5 * p, oy + 5.5 * p, 3.6 * p, 3.4 * p);
    ctx.fillRect(ox + 8.6 * p, oy + 3.8 * p, 1.2 * p, 2 * p);
    ctx.fillRect(ox + 10.6 * p, oy + 4 * p, 1.2 * p, 1.8 * p);
    // Crystal dorsal shards
    ctx.fillStyle = '#bae6fd';
    ctx.fillRect(ox + 4 * p, oy + 5.8 * p, 1.4 * p, 2.2 * p);
    ctx.fillRect(ox + 6.2 * p, oy + 6.2 * p, 1.4 * p, 1.8 * p);
    // Prism tail
    ctx.fillStyle = '#67e8f9';
    ctx.fillRect(ox - 1.4 * p, oy + 6.6 * p, 4.2 * p, 2.8 * p);
    ctx.fillStyle = '#c084fc';
    ctx.fillRect(ox - 2 * p, oy + 6.8 * p, 1.8 * p, 2 * p);
    ctx.fillStyle = '#0369a1';
    ctx.fillRect(ox + 3 * p, oy + 11.8 * p, 1.3 * p, 2.6 * p);
    ctx.fillRect(ox + 8.4 * p, oy + 11.8 * p, 1.3 * p, 2.6 * p);
    ctx.fillStyle = '#e0f2fe';
    ctx.fillRect(ox + 10.4 * p, oy + 6.4 * p, 1 * p, 1 * p);
  } else if (enemy.kind === 'tide_drake') {
    ctx.fillStyle = flash ? '#ffffff' : '#0d9488';
    ctx.fillRect(ox + 1.5 * p, oy + 7.2 * p, 8.6 * p, 4.6 * p); // scaled body
    ctx.fillRect(ox + 8.4 * p, oy + 4.4 * p, 3.8 * p, 3.8 * p); // drake head
    ctx.fillRect(ox - 2 * p, oy + 8.6 * p, 3.8 * p, 2.2 * p); // tail
    ctx.fillStyle = '#5eead4';
    ctx.fillRect(ox + 2.8 * p, oy + 10.2 * p, 6.2 * p, 1.6 * p); // belly
    ctx.fillStyle = '#fb7185';
    ctx.fillRect(ox + 3.2 * p, oy + 5.2 * p, 4.4 * p, 2.2 * p); // coral dorsal fin
    ctx.fillRect(ox + 7.8 * p, oy + 3 * p, 1.5 * p, 1.8 * p); // head crest
    ctx.fillStyle = '#115e59';
    ctx.fillRect(ox + 2.6 * p, oy + 11.8 * p, 1.6 * p, 2.8 * p);
    ctx.fillRect(ox + 8 * p, oy + 11.8 * p, 1.6 * p, 2.8 * p);
    ctx.fillStyle = '#fef08a';
    ctx.fillRect(ox + 10.6 * p, oy + 5.4 * p, 1 * p, 1 * p);
  } else if (enemy.kind === 'ember_salamander') {
    ctx.fillStyle = flash ? '#ffffff' : '#7c2d12';
    ctx.fillRect(ox + 1.4 * p, oy + 8.4 * p, 8.6 * p, 3.6 * p); // long body
    ctx.fillRect(ox + 8.6 * p, oy + 6.8 * p, 3.4 * p, 3.2 * p); // head
    ctx.fillRect(ox - 2.2 * p, oy + 9.2 * p, 3.8 * p, 1.8 * p); // tail
    ctx.fillStyle = '#fb923c';
    ctx.fillRect(ox + 2.4 * p, oy + 7.6 * p, 5.8 * p, 1.4 * p); // ember spine
    ctx.fillRect(ox - 1.5 * p, oy + 8.6 * p, 2.4 * p, 1 * p);
    ctx.fillStyle = '#fde047';
    ctx.fillRect(ox + 3.6 * p, oy + 8 * p, 1.2 * p, 1 * p);
    ctx.fillRect(ox + 6.2 * p, oy + 8 * p, 1.2 * p, 1 * p);
    ctx.fillRect(ox + 10.6 * p, oy + 7.6 * p, 1 * p, 1 * p); // glowing eye
    ctx.fillStyle = '#431407';
    ctx.fillRect(ox + 2.4 * p, oy + 12 * p, 1.4 * p, 2.2 * p);
    ctx.fillRect(ox + 8 * p, oy + 12 * p, 1.4 * p, 2.2 * p);
  } else if (enemy.kind === 'thorn_sprite') {
    ctx.fillStyle = flash ? '#ffffff' : '#3f2e21';
    ctx.fillRect(ox + 3 * p, oy + 5 * p, 6 * p, 7.2 * p); // gnarled trunk
    ctx.fillRect(ox + 3.6 * p, oy + 2 * p, 4.8 * p, 3.6 * p); // bark head
    ctx.fillStyle = '#166534';
    ctx.fillRect(ox + 2.2 * p, oy + 5.8 * p, 7.6 * p, 2.4 * p); // bramble mantle
    ctx.fillRect(ox + 2.8 * p, oy + 0.6 * p, 1.2 * p, 2.2 * p); // thorn horns
    ctx.fillRect(ox + 7.6 * p, oy + 0.6 * p, 1.2 * p, 2.2 * p);
    ctx.fillStyle = '#292524';
    ctx.fillRect(ox + 3.4 * p, oy + 12.2 * p, 1.8 * p, 2.8 * p);
    ctx.fillRect(ox + 6.8 * p, oy + 12.2 * p, 1.8 * p, 2.8 * p);
    ctx.fillStyle = '#a3e635';
    ctx.fillRect(ox + 4.4 * p, oy + 3.2 * p, 1.1 * p, 1.1 * p);
    ctx.fillRect(ox + 6.8 * p, oy + 3.2 * p, 1.1 * p, 1.1 * p);
  } else if (enemy.kind === 'ash_wyvern') {
    const wingY = Math.sin(time * 9.5 + enemy.homeX) * 2.2 * p;
    // Wings behind body
    ctx.fillStyle = flash ? '#ffffff' : '#27272a';
    ctx.fillRect(ox + 0.5 * p, oy + 1.8 * p + wingY * 0.4, 5.2 * p, 4.4 * p);
    ctx.fillStyle = '#ea580c';
    ctx.fillRect(ox + 1.2 * p, oy + 3.2 * p + wingY * 0.4, 3.8 * p, 2.4 * p);
    // Dragon torso & horned head
    ctx.fillStyle = flash ? '#ffffff' : '#18181b';
    ctx.fillRect(ox + 2.8 * p, oy + 6.2 * p, 6.8 * p, 4.8 * p);
    ctx.fillRect(ox + 8.6 * p, oy + 3.6 * p, 3.8 * p, 3.4 * p);
    ctx.fillRect(ox - 1.2 * p, oy + 7.8 * p, 4.2 * p, 1.8 * p); // tail
    ctx.fillStyle = '#f97316';
    ctx.fillRect(ox + 3.8 * p, oy + 9.4 * p, 4.6 * p, 1.6 * p); // fiery chest
    ctx.fillRect(ox + 7.8 * p, oy + 2.2 * p, 1.2 * p, 1.6 * p); // horns
    ctx.fillStyle = '#facc15';
    ctx.fillRect(ox + 10.6 * p, oy + 4.4 * p, 1.1 * p, 1 * p); // blazing eye
  } else if (enemy.kind === 'gloom_stalker') {
    ctx.fillStyle = flash ? '#ffffff' : '#1e1b4b';
    ctx.fillRect(ox + 1.2 * p, oy + 6.8 * p, 9.4 * p, 4.8 * p);
    ctx.fillRect(ox + 8.8 * p, oy + 4.6 * p, 4 * p, 3.8 * p);
    ctx.fillStyle = '#7e22ce';
    ctx.fillRect(ox - 1.6 * p, oy + 7 * p, 3.4 * p, 2.4 * p); // spectral tail
    ctx.fillRect(ox + 2.8 * p, oy + 5.6 * p, 5.2 * p, 1.4 * p); // shadow mane
    ctx.fillStyle = '#c4b5fd';
    ctx.fillRect(ox + 3.8 * p, oy + 8 * p, 0.9 * p, 2.4 * p); // spectral ribs
    ctx.fillRect(ox + 5.8 * p, oy + 8 * p, 0.9 * p, 2.4 * p);
    ctx.fillStyle = '#312e81';
    ctx.fillRect(ox + 2.2 * p, oy + 11.6 * p, 1.5 * p, 3 * p);
    ctx.fillRect(ox + 8.6 * p, oy + 11.6 * p, 1.5 * p, 3 * p);
    ctx.fillStyle = '#e879f9';
    ctx.fillRect(ox + 11 * p, oy + 5.6 * p, 1.2 * p, 1.1 * p); // magenta eye
  } else if (enemy.kind === 'wolf') {
    ctx.fillStyle = flash ? '#ffffff' : '#6e6a66';
    ctx.fillRect(ox + 1 * p, oy + 7 * p, 10 * p, 5 * p);
    ctx.fillRect(ox + 9 * p, oy + 5 * p, 4 * p, 4 * p); // head
    ctx.fillRect(ox + 9 * p, oy + 3.6 * p, 1.3 * p, 1.6 * p); // ear
    ctx.fillStyle = '#4d4a47';
    ctx.fillRect(ox - 1.2 * p, oy + 7.4 * p, 2.6 * p, 1.8 * p); // tail
    ctx.fillRect(ox + 2.5 * p, oy + 6.4 * p, 6 * p, 1.4 * p); // dorsal coat
    ctx.fillStyle = '#dc2626';
    ctx.fillRect(ox + 11.4 * p, oy + 6 * p, 1.2 * p, 1 * p); // eye
    ctx.fillStyle = '#4d4a47';
    ctx.fillRect(ox + 2 * p, oy + 12 * p, 1.6 * p, 3 * p);
    ctx.fillRect(ox + 9 * p, oy + 12 * p, 1.6 * p, 3 * p);
  } else if (enemy.kind === 'golem') {
    const col = flash ? '#ffffff' : '#5b6473';
    ctx.fillStyle = col;
    ctx.fillRect(ox + 1 * p, oy + 2 * p, 10 * p, 11 * p);
    ctx.fillStyle = '#8b95a6';
    ctx.fillRect(ox + 2 * p, oy + 2 * p, 8 * p, 3 * p);
    ctx.fillStyle = '#f59e0b';
    ctx.fillRect(ox + 4 * p, oy + 4 * p, 1.5 * p, 1.2 * p);
    ctx.fillRect(ox + 7 * p, oy + 4 * p, 1.5 * p, 1.2 * p);
  } else if (enemy.kind === 'lich_lord') {
    const robe = flash ? '#ffffff' : '#321b47';
    ctx.fillStyle = robe;
    ctx.fillRect(ox + 2 * p, oy + 4 * p, 8 * p, 11 * p);
    ctx.fillStyle = '#d4d4d8';
    ctx.fillRect(ox + 3.5 * p, oy + 0.5 * p, 5 * p, 4.5 * p);
    ctx.fillStyle = '#c89b3c';
    ctx.fillRect(ox + 3 * p, oy - 1 * p, 6 * p, 1.5 * p);
    ctx.fillStyle = '#a855f7';
    ctx.fillRect(ox + 4.5 * p, oy + 2 * p, 1.2 * p, 1.2 * p);
    ctx.fillRect(ox + 6.8 * p, oy + 2 * p, 1.2 * p, 1.2 * p);
  } else {
    // Bandit, Archer, Skeleton
    const isSkel = enemy.kind === 'skeleton';
    const bodyCol = flash ? '#ffffff' : isSkel ? '#78716c' : enemy.kind === 'bandit_archer' ? '#3f5e36' : '#7f2424';
    const headCol = isSkel ? '#e7e5e4' : '#c68c63';
    ctx.fillStyle = bodyCol;
    ctx.fillRect(ox + 3 * p, oy + 6 * p, 6 * p, 6.5 * p);
    ctx.fillStyle = headCol;
    ctx.fillRect(ox + 3.8 * p, oy + 1.5 * p, 4.4 * p, 4.4 * p);
    ctx.fillStyle = '#27272a';
    ctx.fillRect(ox + 3.5 * p, oy + 12.5 * p, 2 * p, 3 * p);
    ctx.fillRect(ox + 6.5 * p, oy + 12.5 * p, 2 * p, 3 * p);
    ctx.fillStyle = enemy.kind === 'bandit_archer' ? '#8d5b34' : '#a1a1aa';
    ctx.fillRect(ox + 9.5 * p, oy + 4 * p, 1.4 * p, 6 * p);
  }

  ctx.restore();

  const disp = enemy.disposition ?? 'hostile';

  // Telegraph ring during windup
  if (enemy.aiState === 'windup') {
    ctx.strokeStyle = companionMode
      ? '#34d399'
      : disp === 'neutral' && !enemy.provoked
      ? '#eab308'
      : '#ef4444';
    ctx.lineWidth = 2;
    ctx.beginPath();
    ctx.ellipse(sx, sy + 2, enemy.isBoss ? 48 : 26, enemy.isBoss ? 24 : 13, 0, 0, Math.PI * 2);
    ctx.stroke();
  }

  // Health bar above creature
  if (companionMode) {
    const bw = enemy.isBoss ? 48 : 34;
    const bx = Math.round(sx - bw / 2);
    const by = Math.round(sy - (enemy.isBoss ? 54 : 42) + hoverY * 0.4);
    drawCachedLabel(
      ctx,
      `★ ${enemy.name}`,
      sx,
      by - 4,
      '#6ee7b7',
      '600 10px "Plus Jakarta Sans", sans-serif'
    );
    ctx.fillStyle = 'rgba(15,17,21,0.85)';
    ctx.fillRect(bx - 1, by - 1, bw + 2, 5);
    ctx.fillStyle = '#10b981';
    ctx.fillRect(bx, by, Math.round(Math.max(0, enemy.hp / Math.max(1, enemy.maxHp)) * bw), 3);
  } else if (enemy.hp < enemy.maxHp || enemy.provoked || enemy.isBoss || enemy.isElite) {
    const bw = enemy.isBoss ? 54 : enemy.isElite ? 46 : 34;
    const bx = Math.round(sx - bw / 2);
    const by = Math.round(sy - (enemy.isBoss ? 56 : enemy.isElite ? 48 : 42) + hoverY * 0.4);
    ctx.fillStyle = 'rgba(15,17,21,0.85)';
    ctx.fillRect(bx - 1, by - 1, bw + 2, 6);
    ctx.fillStyle = enemy.isElite
      ? '#f59e0b'
      : disp === 'neutral' && !enemy.provoked
      ? '#eab308'
      : '#dc2626';
    ctx.fillRect(bx, by, Math.round(Math.max(0, enemy.hp / enemy.maxHp) * bw), 4);
    if (enemy.isBoss || enemy.isElite) {
      drawCachedLabel(
        ctx,
        enemy.isElite ? `♛ ${enemy.name}` : enemy.name,
        sx,
        by - 4,
        enemy.isElite ? '#fde68a' : '#f5e6c4',
        '600 10px "Plus Jakarta Sans", sans-serif'
      );
    }
  }

  // D4: Distinct Combat Windup Telegraph Icons
  if (!companionMode && enemy.aiState === 'windup') {
    const isRangedKind =
      enemy.kind === 'bandit_archer' ||
      enemy.kind === 'lich_lord' ||
      enemy.kind === 'crystal_fox' ||
      enemy.kind === 'tide_drake' ||
      enemy.kind === 'ember_salamander' ||
      enemy.kind === 'ash_wyvern';
    const wy = Math.round(sy - (enemy.isBoss ? 70 : 52) + hoverY * 0.4 + Math.sin(time * 24) * 1.5);
    ctx.save();
    if (isRangedKind) {
      ctx.strokeStyle = enemy.kind === 'lich_lord' ? '#c084fc' : '#f59e0b';
      ctx.fillStyle = enemy.kind === 'lich_lord' ? 'rgba(192,132,252,0.28)' : 'rgba(245,158,11,0.28)';
      ctx.lineWidth = 1.6;
      ctx.beginPath();
      ctx.moveTo(sx, wy - 7);
      ctx.lineTo(sx + 6, wy);
      ctx.lineTo(sx, wy + 7);
      ctx.lineTo(sx - 6, wy);
      ctx.closePath();
      ctx.fill();
      ctx.stroke();
    } else if (enemy.isBoss) {
      ctx.strokeStyle = '#ef4444';
      ctx.lineWidth = 2.2;
      ctx.beginPath();
      ctx.moveTo(sx - 7, wy + 4);
      ctx.lineTo(sx, wy - 5);
      ctx.lineTo(sx + 7, wy + 4);
      ctx.moveTo(sx - 5, wy + 8);
      ctx.lineTo(sx, wy);
      ctx.lineTo(sx + 5, wy + 8);
      ctx.stroke();
    } else {
      ctx.strokeStyle = '#fb923c';
      ctx.lineWidth = 2;
      ctx.beginPath();
      ctx.moveTo(sx - 6, wy + 5);
      ctx.lineTo(sx + 6, wy - 5);
      ctx.moveTo(sx + 1, wy - 6);
      ctx.lineTo(sx + 6, wy - 5);
      ctx.lineTo(sx + 5, wy);
      ctx.stroke();
    }
    ctx.restore();
  }
}

function drawCompanion(
  ctx: CanvasRenderingContext2D,
  comp: TamedCompanion,
  sx: number,
  sy: number,
  time = 0,
  facingLeft = false
) {
  const proxyEnemy: Enemy = {
    id: comp.id,
    kind: comp.kind,
    name: comp.name,
    disposition: 'friendly',
    alignment: 'good',
    x: comp.x,
    y: comp.y,
    homeX: comp.x,
    homeY: comp.y,
    facing: comp.facing,
    hp: comp.hp,
    maxHp: comp.maxHp,
    damage: comp.damage,
    speed: comp.speed,
    aggroRange: 6,
    attackRange: comp.attackRange,
    attackCooldown: comp.attackCooldown,
    attackTimer: 0,
    windupTimer: comp.windupTimer,
    isBoss: comp.isBoss,
    hitFlash: comp.hitFlash,
    respawnTimer: 0,
    dead: false,
    lootTable: [],
    goldDrop: [0, 0],
    walkCycle: comp.walkCycle,
    aiState: comp.aiState,
    zoneId: comp.tamedAtZone ?? 'valenford',
  };
  drawEnemy(ctx, proxyEnemy, sx, sy, time, facingLeft, true);
}

export function drawCreatureThumbnail(
  ctx: CanvasRenderingContext2D,
  kind: Enemy['kind'],
  cx: number,
  cy: number,
  isBoss = false,
  silhouette = false
) {
  const proxyEnemy: Enemy = {
    id: `thumb_${kind}`,
    kind,
    name: '',
    disposition: 'neutral',
    x: 0,
    y: 0,
    homeX: 0,
    homeY: 0,
    facing: 'E',
    hp: 100,
    maxHp: 100,
    damage: 0,
    speed: 1,
    aggroRange: 0,
    attackRange: 1,
    attackCooldown: 0,
    attackTimer: 0,
    windupTimer: 0,
    isBoss,
    hitFlash: 0,
    respawnTimer: 0,
    dead: false,
    lootTable: [],
    goldDrop: [0, 0],
    walkCycle: 0,
    aiState: 'idle',
    zoneId: 'valenford',
  };
  ctx.save();
  if (isBoss) {
    ctx.translate(cx, cy);
    ctx.scale(0.68, 0.68);
    drawEnemy(ctx, proxyEnemy, 0, 14, 0.5, false, false);
  } else {
    drawEnemy(ctx, proxyEnemy, cx, cy + 12, 0.5, false, false);
  }
  ctx.restore();

  if (silhouette) {
    ctx.save();
    ctx.globalCompositeOperation = 'source-atop';
    ctx.fillStyle = '#1e2533';
    ctx.fillRect(0, 0, ctx.canvas.width, ctx.canvas.height);
    ctx.restore();
  }
}

function drawNPC(
  ctx: CanvasRenderingContext2D,
  npc: NPC,
  sx: number,
  sy: number,
  hasQuestMarker: boolean,
  time: number,
  facingLeftOverride?: boolean
) {
  if (npc.dead) return;
  const { appearance, equipment: equip } = getNpcRenderSpec(npc);
  const isNpcMoving =
    npc.aiState === 'chase' || (!!npc.patrolRadius && !(npc.pauseTimer && npc.pauseTimer > 0));
  drawPixelCharacter(ctx, sx, sy, 2.3, appearance, equip, {
    time: time + (npc.homeX ?? npc.x) * 0.37,
    walkPhase: npc.walkCycle ?? 0,
    moveBlend: isNpcMoving ? 1 : 0,
    facingLeft: facingLeftOverride ?? npc.facing.includes('W'),
    hitFlash: (npc.hitFlash ?? 0) > 0,
  });

  if (npc.aiState === 'windup') {
    ctx.strokeStyle = '#ef4444';
    ctx.lineWidth = 2;
    ctx.beginPath();
    ctx.ellipse(sx, sy + 2, 26, 13, 0, 0, Math.PI * 2);
    ctx.stroke();
  }

  const showHpBar =
    npc.maxHp !== undefined &&
    npc.hp !== undefined &&
    (npc.hp < npc.maxHp || npc.provoked);

  drawCachedLabel(
    ctx,
    npc.name,
    sx,
    sy - (showHpBar ? 54 : 46),
    npc.provoked ? '#fca5a5' : '#f5e6c4',
    '600 11px "Plus Jakarta Sans", sans-serif'
  );

  if (showHpBar && npc.maxHp && npc.hp !== undefined) {
    const bw = 36;
    const bx = Math.round(sx - bw / 2);
    const by = Math.round(sy - 48);
    ctx.fillStyle = 'rgba(15,17,21,0.85)';
    ctx.fillRect(bx - 1, by - 1, bw + 2, 6);
    ctx.fillStyle = '#dc2626';
    ctx.fillRect(bx, by, Math.round(Math.max(0, npc.hp / npc.maxHp) * bw), 4);
  }

  if (npc.role === 'Healer' && !npc.provoked) {
    ctx.fillStyle = '#34d399';
    ctx.fillRect(Math.round(sx - 1), Math.round(sy - (showHpBar ? 70 : 62)), 2, 8);
    ctx.fillRect(Math.round(sx - 4), Math.round(sy - (showHpBar ? 67 : 59)), 8, 2);
  } else if (hasQuestMarker && !npc.provoked) {
    drawCachedLabel(
      ctx,
      '!',
      sx,
      sy - (showHpBar ? 66 : 58),
      '#f59e0b',
      '700 14px "Cinzel", serif'
    );
  }
}

function drawPlayerCorpse(ctx: CanvasRenderingContext2D, corpse: PlayerCorpse, sx: number, sy: number, time: number) {
  ctx.fillStyle = `rgba(0, 0, 0, ${Math.min(0.92, 0.4 * currentShadowFactor)})`;
  ctx.beginPath();
  ctx.ellipse(sx, sy + 2, 16, 7, 0, 0, Math.PI * 2);
  ctx.fill();

  // Fallen body silhouette & bone/pack
  ctx.fillStyle = '#4a3d35';
  ctx.fillRect(Math.round(sx - 12), Math.round(sy - 6), 22, 8);
  ctx.fillStyle = '#d4d4d8';
  ctx.fillRect(Math.round(sx - 15), Math.round(sy - 8), 7, 7); // skull/head
  ctx.fillStyle = '#8d5b34';
  ctx.fillRect(Math.round(sx + 2), Math.round(sy - 9), 9, 8); // pack
  ctx.fillStyle = '#e5b94c';
  if (Math.sin(time * 4) > 0) {
    ctx.fillRect(Math.round(sx + 5), Math.round(sy - 11), 3, 2);
  }

  drawCachedLabel(
    ctx,
    `Corpse of ${corpse.name}`,
    sx,
    sy - 16,
    '#fca5a5',
    '600 10px "Plus Jakarta Sans", sans-serif'
  );
}

const NODE_CHUNK_SIZE = 16;
const nodeChunkCache = new WeakMap<WorldNode[], Map<number, WorldNode[]>>();

export function invalidateNodeChunkCache(nodes: WorldNode[]) {
  nodeChunkCache.delete(nodes);
}

function getNodeChunkMap(nodes: WorldNode[]): Map<number, WorldNode[]> {
  let chunks = nodeChunkCache.get(nodes);
  if (!chunks) {
    chunks = new Map<number, WorldNode[]>();
    for (const n of nodes) {
      const cx = Math.floor(n.x / NODE_CHUNK_SIZE);
      const cy = Math.floor(n.y / NODE_CHUNK_SIZE);
      const key = (cy << 10) | cx;
      let bucket = chunks.get(key);
      if (!bucket) {
        bucket = [];
        chunks.set(key, bucket);
      }
      bucket.push(n);
    }
    nodeChunkCache.set(nodes, chunks);
  }
  return chunks;
}

function getVisibleNodes(nodes: WorldNode[], minX: number, maxX: number, minY: number, maxY: number): WorldNode[] {
  const chunks = getNodeChunkMap(nodes);
  const cMinX = Math.max(0, Math.floor(minX / NODE_CHUNK_SIZE));
  const cMaxX = Math.floor(maxX / NODE_CHUNK_SIZE);
  const cMinY = Math.max(0, Math.floor(minY / NODE_CHUNK_SIZE));
  const cMaxY = Math.floor(maxY / NODE_CHUNK_SIZE);
  const result: WorldNode[] = [];
  for (let cy = cMinY; cy <= cMaxY; cy++) {
    for (let cx = cMinX; cx <= cMaxX; cx++) {
      const bucket = chunks.get((cy << 10) | cx);
      if (bucket) {
        for (const n of bucket) result.push(n);
      }
    }
  }
  return result;
}

function drawOverworldBuilding(
  ctx: DrawCtx,
  b: BuildingPortal,
  sx: number,
  sy: number,
  darkness: number,
  time: number,
  hasQuestMarker: boolean,
  rot = 0,
  mode: 'static' | 'overlay' | 'full' = 'full'
) {
  const hw = TILE_W / 2; // 28
  const hh = TILE_H / 2; // 14

  // Helper: offset from tile-plot center (ox, oy) in rotated isometric tile units
  const isoPt = (dx: number, dy: number, z = 0): [number, number] => {
    const [rdx, rdy] = rotateGrid(dx, dy, rot);
    return [Math.round(sx + (rdx - rdy) * hw), Math.round(sy + (rdx + rdy) * hh - z)];
  };

  if (mode === 'overlay') {
    const wallTopZ = 7 + 34;
    const ridgeZ = wallTopZ + 24;
    if (b.kind === 'smithy' || b.kind === 'apothecary' || b.kind === 'caldera_hut') {
      const chTopZ = ridgeZ + 12;
      const smokeRise = Math.round((time * 12) % 14);
      const smokeOrigin = isoPt(0.58, -0.35, chTopZ + 3);
      ctx.fillStyle = 'rgba(203, 213, 225, 0.42)';
      ctx.fillRect(smokeOrigin[0] - 2, smokeOrigin[1] - smokeRise, 5, 4);
    }
    if (hasQuestMarker) {
      const labelPt = isoPt(0, 0, ridgeZ + 18);
      drawCachedLabel(
        ctx,
        '!',
        labelPt[0],
        labelPt[1] - 13,
        '#f59e0b',
        '700 15px "Cinzel", serif'
      );
    }
    return;
  }

  // Ground drop shadow aligned to the 3x3 isometric footprint
  const shN = isoPt(-1.55, -1.55);
  const shE = isoPt(1.65, -1.55);
  const shS = isoPt(1.65, 1.65);
  const shW = isoPt(-1.55, 1.65);
  ctx.fillStyle = `rgba(0, 0, 0, ${Math.min(0.92, 0.36 * currentShadowFactor)})`;
  ctx.beginPath();
  ctx.moveTo(shN[0], shN[1]);
  ctx.lineTo(shE[0], shE[1]);
  ctx.lineTo(shS[0], shS[1]);
  ctx.lineTo(shW[0], shW[1]);
  ctx.closePath();
  ctx.fill();

  const themes: Record<
    BuildingPortal['kind'],
    {
      wallL: string;
      wallR: string;
      timber: string;
      roofTop: string;
      roofHi: string;
      roofSide: string;
      roofDark: string;
      trim: string;
      win: string;
    }
  > = {
    smithy: {
      wallL: '#b8a68e',
      wallR: '#8a7b66',
      timber: '#452c1d',
      roofTop: '#6b3e2e',
      roofHi: '#7d4936',
      roofSide: '#543023',
      roofDark: '#3d2219',
      trim: '#d97706',
      win: '#fb923c',
    },
    townhall: {
      wallL: '#c4b89f',
      wallR: '#948974',
      timber: '#3f2a1d',
      roofTop: '#33486b',
      roofHi: '#425d8a',
      roofSide: '#293a57',
      roofDark: '#1e2b42',
      trim: '#e5b94c',
      win: '#fde047',
    },
    apothecary: {
      wallL: '#b9afbf',
      wallR: '#8b8191',
      timber: '#3a2736',
      roofTop: '#563866',
      roofHi: '#6b4680',
      roofSide: '#442c52',
      roofDark: '#311e3b',
      trim: '#60a5fa',
      win: '#7dd3fc',
    },
    sanctuary: {
      wallL: '#8a919e',
      wallR: '#656b78',
      timber: '#474c57',
      roofTop: '#586273',
      roofHi: '#737f94',
      roofSide: '#47505e',
      roofDark: '#353c47',
      trim: '#34d399',
      win: '#a7f3d0',
    },
    harbor: {
      wallL: '#a68259',
      wallR: '#7d6040',
      timber: '#472f1c',
      roofTop: '#355469',
      roofHi: '#456d87',
      roofSide: '#2a4354',
      roofDark: '#1e303d',
      trim: '#c89b3c',
      win: '#fde68a',
    },
    caldera_hut: {
      wallL: '#635652',
      wallR: '#473d3a',
      timber: '#2b201c',
      roofTop: '#4d302a',
      roofHi: '#664038',
      roofSide: '#3b2420',
      roofDark: '#291815',
      trim: '#f59e0b',
      win: '#fb923c',
    },
    watchtower: {
      wallL: '#7d8696',
      wallR: '#5c6370',
      timber: '#2b303a',
      roofTop: '#334155',
      roofHi: '#475569',
      roofSide: '#273242',
      roofDark: '#1a222e',
      trim: '#f59e0b',
      win: '#fde047',
    },
    cave_grotto: {
      wallL: '#596159',
      wallR: '#3e453e',
      timber: '#3d2e22',
      roofTop: '#354a38',
      roofHi: '#466149',
      roofSide: '#293b2c',
      roofDark: '#1c291e',
      trim: '#34d399',
      win: '#6ee7b7',
    },
    dungeon_crypt: {
      wallL: '#544f61',
      wallR: '#3b3745',
      timber: '#231f2b',
      roofTop: '#3a2f4d',
      roofHi: '#4d3e66',
      roofSide: '#2c233b',
      roofDark: '#1c1626',
      trim: '#a855f7',
      win: '#c084fc',
    },
    secret_sanctum: {
      wallL: '#7e8e9c',
      wallR: '#596673',
      timber: '#28323d',
      roofTop: '#264d59',
      roofHi: '#34697a',
      roofSide: '#1d3c47',
      roofDark: '#12262e',
      trim: '#38bdf8',
      win: '#67e8f9',
    },
  };
  const th = themes[b.kind];

  const fillQuad = (
    a: [number, number],
    bPt: [number, number],
    c: [number, number],
    d: [number, number],
    color: string,
    stroke?: string
  ) => {
    ctx.beginPath();
    ctx.moveTo(a[0], a[1]);
    ctx.lineTo(bPt[0], bPt[1]);
    ctx.lineTo(c[0], c[1]);
    ctx.lineTo(d[0], d[1]);
    ctx.closePath();
    ctx.fillStyle = color;
    ctx.fill();
    if (stroke) {
      ctx.strokeStyle = stroke;
      ctx.lineWidth = 1;
      ctx.stroke();
    }
  };

  // Helper: map a face's outward normal (nx, ny) to its visibility & shading under current rotation
  const faceVis = (nx: number, ny: number): 'left' | 'right' | null => {
    const [rnx, rny] = rotateGrid(nx, ny, rot);
    if (rny > 0.5) return 'left';
    if (rnx > 0.5) return 'right';
    return null;
  };

  // Stone threshold welcome step protruding onto the doorway tile (doorX=ox, doorY=oy+2)
  const stepNW = isoPt(-0.36, 1.42, 3);
  const stepNE = isoPt(0.36, 1.42, 3);
  const stepSE = isoPt(0.36, 1.78, 0);
  const stepSW = isoPt(-0.36, 1.78, 0);
  fillQuad(stepNW, stepNE, stepSE, stepSW, '#646b7a', '#2d313a');

  // 1. Stone Foundation Plinth (fits inside the 3x3 tile lot [-1.42 .. +1.42])
  const pH = 7;
  const pExt = 1.42;
  const pTopMM = isoPt(-pExt, -pExt, pH);
  const pTopPM = isoPt(pExt, -pExt, pH);
  const pTopPP = isoPt(pExt, pExt, pH);
  const pTopMP = isoPt(-pExt, pExt, pH);
  fillQuad(pTopMM, pTopPM, pTopPP, pTopMP, '#575d6b');

  const plinthFaces: {
    nx: number;
    ny: number;
    t0: [number, number];
    t1: [number, number];
    b1: [number, number];
    b0: [number, number];
  }[] = [
    { nx: 0, ny: 1, t0: pTopMP, t1: pTopPP, b1: isoPt(pExt, pExt, 0), b0: isoPt(-pExt, pExt, 0) },
    { nx: 1, ny: 0, t0: pTopPP, t1: pTopPM, b1: isoPt(pExt, -pExt, 0), b0: isoPt(pExt, pExt, 0) },
    { nx: 0, ny: -1, t0: pTopPM, t1: pTopMM, b1: isoPt(-pExt, -pExt, 0), b0: isoPt(pExt, -pExt, 0) },
    { nx: -1, ny: 0, t0: pTopMM, t1: pTopMP, b1: isoPt(-pExt, pExt, 0), b0: isoPt(-pExt, -pExt, 0) },
  ];
  for (const pf of plinthFaces) {
    const vis = faceVis(pf.nx, pf.ny);
    if (!vis) continue;
    fillQuad(pf.t0, pf.t1, pf.b1, pf.b0, vis === 'left' ? '#3d424d' : '#2d313a');
  }

  // 2. Isometric Timber-Framed Walls (all 4 faces supported for 360-degree rotation)
  const wExt = 1.3;
  const wallBaseZ = pH;
  const wallTopZ = pH + 34;

  const winCol = darkness > 0.1 ? th.win : '#28303d';
  const winAlpha = darkness > 0.1 ? 0.78 + Math.sin(time * 4 + b.overworldX) * 0.12 : 1;

  // Helper to map local wall coordinates (u along wall [-wExt..+wExt], z height) to world (dx, dy)
  const drawWallPanel = (
    nx: number,
    ny: number,
    hasDoor: boolean
  ) => {
    const vis = faceVis(nx, ny);
    if (!vis) return;
    const wallColor = vis === 'left' ? th.wallL : th.wallR;
    // Tangent along the wall: for (0,1)->(+1,0), for (1,0)->(0,-1), for (0,-1)->(-1,0), for (-1,0)->(0,+1)
    const tx = ny;
    const ty = -nx;
    const wallPt = (u: number, z: number): [number, number] =>
      isoPt(nx * wExt + tx * u, ny * wExt + ty * u, z);

    // Base plaster/stone quad
    fillQuad(
      wallPt(-wExt, wallTopZ),
      wallPt(wExt, wallTopZ),
      wallPt(wExt, wallBaseZ),
      wallPt(-wExt, wallBaseZ),
      wallColor
    );

    // Vertical timber posts
    const posts = hasDoor ? [-wExt, -0.52, 0.42, wExt - 0.1] : [-wExt, -0.1, wExt - 0.1];
    for (const u of posts) {
      fillQuad(
        wallPt(u, wallTopZ),
        wallPt(u + 0.1, wallTopZ),
        wallPt(u + 0.1, wallBaseZ),
        wallPt(u, wallBaseZ),
        th.timber
      );
    }
    // Top eaves timber beam
    fillQuad(
      wallPt(-wExt, wallTopZ),
      wallPt(wExt, wallTopZ),
      wallPt(wExt, wallTopZ - 4),
      wallPt(-wExt, wallTopZ - 4),
      th.timber
    );

    // Windows
    const winCenters = hasDoor ? [-0.92, 0.92] : [-0.65, 0.65];
    for (const cu of winCenters) {
      fillQuad(
        wallPt(cu - 0.22, wallBaseZ + 23),
        wallPt(cu + 0.22, wallBaseZ + 23),
        wallPt(cu + 0.22, wallBaseZ + 11),
        wallPt(cu - 0.22, wallBaseZ + 11),
        th.timber
      );
      ctx.save();
      ctx.globalAlpha = winAlpha;
      fillQuad(
        wallPt(cu - 0.16, wallBaseZ + 21),
        wallPt(cu + 0.16, wallBaseZ + 21),
        wallPt(cu + 0.16, wallBaseZ + 13),
        wallPt(cu - 0.16, wallBaseZ + 13),
        winCol
      );
      ctx.restore();
    }

    // Doorway & trade plaque on the entrance (+y) wall
    if (hasDoor) {
      const doorH = 22;
      fillQuad(
        wallPt(-0.34, wallBaseZ + doorH + 2),
        wallPt(0.34, wallBaseZ + doorH + 2),
        wallPt(0.34, wallBaseZ),
        wallPt(-0.34, wallBaseZ),
        '#2b1b12'
      );
      fillQuad(
        wallPt(-0.26, wallBaseZ + doorH),
        wallPt(0.26, wallBaseZ + doorH),
        wallPt(0.26, wallBaseZ),
        wallPt(-0.26, wallBaseZ),
        '#5c3822'
      );
      const latch = wallPt(0.14, wallBaseZ + 10);
      ctx.fillStyle = th.trim;
      ctx.fillRect(latch[0] - 1, latch[1] - 1, 3, 3);

      fillQuad(
        wallPt(-0.2, wallBaseZ + doorH + 9),
        wallPt(0.2, wallBaseZ + doorH + 9),
        wallPt(0.2, wallBaseZ + doorH + 4),
        wallPt(-0.2, wallBaseZ + doorH + 4),
        th.trim
      );
    }
  };

  drawWallPanel(0, 1, true); // Front-door wall
  drawWallPanel(1, 0, false); // Right wall
  drawWallPanel(0, -1, false); // Rear wall
  drawWallPanel(-1, 0, false); // Left wall

  // 3. Isometric Pitched Hipped Roof (depth-sorted slopes for all 4 camera rotations)
  const rExt = 1.46;
  const eaveZ = wallTopZ - 1;
  const ridgeZ = wallTopZ + 24;

  const rMM = isoPt(-rExt, -rExt, eaveZ);
  const rPM = isoPt(rExt, -rExt, eaveZ);
  const rPP = isoPt(rExt, rExt, eaveZ);
  const rMP = isoPt(-rExt, rExt, eaveZ);
  const ridgeW = isoPt(-0.62, 0, ridgeZ);
  const ridgeE = isoPt(0.62, 0, ridgeZ);

  const roofDepth = (cx: number, cy: number) => {
    const [rcx, rcy] = rotateGrid(cx, cy, rot);
    return rcx + rcy;
  };
  const roofColor = (nx: number, ny: number) => {
    const [rnx, rny] = rotateGrid(nx, ny, rot);
    if (rny > 0.5) return th.roofHi;
    if (rnx > 0.5) return th.roofSide;
    if (rnx < -0.5) return th.roofDark;
    return th.roofTop;
  };

  const roofPlanes: { depth: number; draw: () => void }[] = [
    {
      depth: roofDepth(0, 0.73),
      draw: () => {
        fillQuad(rMP, rPP, ridgeE, ridgeW, roofColor(0, 1), th.roofDark);
        ctx.strokeStyle = th.roofDark;
        ctx.lineWidth = 1;
        for (const frac of [0.34, 0.68]) {
          const a = isoPt(-rExt + frac * (rExt - 0.62), rExt * (1 - frac), eaveZ + frac * (ridgeZ - eaveZ));
          const c = isoPt(rExt - frac * (rExt - 0.62), rExt * (1 - frac), eaveZ + frac * (ridgeZ - eaveZ));
          ctx.beginPath();
          ctx.moveTo(a[0], a[1]);
          ctx.lineTo(c[0], c[1]);
          ctx.stroke();
        }
      },
    },
    {
      depth: roofDepth(0, -0.73),
      draw: () => {
        fillQuad(rMM, rPM, ridgeE, ridgeW, roofColor(0, -1), th.roofDark);
      },
    },
    {
      depth: roofDepth(1.04, 0),
      draw: () => {
        ctx.beginPath();
        ctx.moveTo(rPP[0], rPP[1]);
        ctx.lineTo(rPM[0], rPM[1]);
        ctx.lineTo(ridgeE[0], ridgeE[1]);
        ctx.closePath();
        ctx.fillStyle = roofColor(1, 0);
        ctx.fill();
        ctx.strokeStyle = th.roofDark;
        ctx.lineWidth = 1;
        ctx.stroke();
      },
    },
    {
      depth: roofDepth(-1.04, 0),
      draw: () => {
        ctx.beginPath();
        ctx.moveTo(rMM[0], rMM[1]);
        ctx.lineTo(rMP[0], rMP[1]);
        ctx.lineTo(ridgeW[0], ridgeW[1]);
        ctx.closePath();
        ctx.fillStyle = roofColor(-1, 0);
        ctx.fill();
        ctx.strokeStyle = th.roofDark;
        ctx.lineWidth = 1;
        ctx.stroke();
      },
    },
  ];
  roofPlanes.sort((a, bPlane) => a.depth - bPlane.depth);
  for (const rp of roofPlanes) rp.draw();

  // Ridge beam cap
  ctx.strokeStyle = th.trim;
  ctx.lineWidth = 2;
  ctx.beginPath();
  ctx.moveTo(ridgeW[0], ridgeW[1]);
  ctx.lineTo(ridgeE[0], ridgeE[1]);
  ctx.stroke();

  // Isometric Stone Chimney (all visible sides rotated cleanly) OR Sanctuary spirelet
  if (b.kind === 'smithy' || b.kind === 'apothecary' || b.kind === 'caldera_hut') {
    const chBaseZ = ridgeZ - 6;
    const chTopZ = ridgeZ + 12;
    const x0 = 0.42;
    const x1 = 0.76;
    const y0 = -0.52;
    const y1 = -0.18;
    const cMM = isoPt(x0, y0, chTopZ);
    const cPM = isoPt(x1, y0, chTopZ);
    const cPP = isoPt(x1, y1, chTopZ);
    const cMP = isoPt(x0, y1, chTopZ);
    fillQuad(cMM, cPM, cPP, cMP, '#575d6b');

    const chFaces: {
      nx: number;
      ny: number;
      t0: [number, number];
      t1: [number, number];
      b1: [number, number];
      b0: [number, number];
    }[] = [
      { nx: 0, ny: 1, t0: cMP, t1: cPP, b1: isoPt(x1, y1, chBaseZ), b0: isoPt(x0, y1, chBaseZ) },
      { nx: 1, ny: 0, t0: cPP, t1: cPM, b1: isoPt(x1, y0, chBaseZ), b0: isoPt(x1, y1, chBaseZ) },
      { nx: 0, ny: -1, t0: cPM, t1: cMM, b1: isoPt(x0, y0, chBaseZ), b0: isoPt(x1, y0, chBaseZ) },
      { nx: -1, ny: 0, t0: cMM, t1: cMP, b1: isoPt(x0, y1, chBaseZ), b0: isoPt(x0, y0, chBaseZ) },
    ];
    for (const cf of chFaces) {
      const vis = faceVis(cf.nx, cf.ny);
      if (!vis) continue;
      fillQuad(cf.t0, cf.t1, cf.b1, cf.b0, vis === 'left' ? '#3d424d' : '#2d313a');
    }

    if (mode === 'full') {
      const smokeRise = Math.round((time * 12) % 14);
      const smokeOrigin = isoPt(0.58, -0.35, chTopZ + 3);
      ctx.fillStyle = 'rgba(203, 213, 225, 0.42)';
      ctx.fillRect(smokeOrigin[0] - 2, smokeOrigin[1] - smokeRise, 5, 4);
    }
  } else if (b.kind === 'sanctuary') {
    const spBase = isoPt(0, 0, ridgeZ);
    ctx.fillStyle = th.trim;
    ctx.fillRect(spBase[0] - 2, spBase[1] - 12, 4, 12);
    ctx.fillRect(spBase[0] - 5, spBase[1] - 9, 10, 3);
  } else if (b.kind === 'watchtower') {
    // Watchtower parapet spire & beacon brazier
    const spBase = isoPt(0, 0, ridgeZ);
    ctx.fillStyle = '#334155';
    ctx.fillRect(spBase[0] - 8, spBase[1] - 10, 16, 10);
    ctx.fillStyle = '#1e293b';
    ctx.fillRect(spBase[0] - 9, spBase[1] - 13, 4, 4);
    ctx.fillRect(spBase[0] - 2, spBase[1] - 13, 4, 4);
    ctx.fillRect(spBase[0] + 5, spBase[1] - 13, 4, 4);
    ctx.fillStyle = '#f59e0b';
    ctx.fillRect(spBase[0] - 2, spBase[1] - 16, 4, 3);
  } else if (b.kind === 'dungeon_crypt' || b.kind === 'cave_grotto' || b.kind === 'secret_sanctum') {
    const spBase = isoPt(0, 0, ridgeZ);
    ctx.fillStyle = th.trim;
    ctx.beginPath();
    ctx.moveTo(spBase[0], spBase[1] - 14);
    ctx.lineTo(spBase[0] + 5, spBase[1] - 8);
    ctx.lineTo(spBase[0], spBase[1] - 2);
    ctx.lineTo(spBase[0] - 5, spBase[1] - 8);
    ctx.closePath();
    ctx.fill();
  }

  // Building nameplate above ridge
  const labelPt = isoPt(0, 0, ridgeZ + 18);
  const displayName = b.isSecret && !b.discovered ? 'Mysterious Sealed Shrine' : b.name;
  drawCachedLabel(
    ctx,
    displayName,
    labelPt[0],
    labelPt[1],
    b.isDungeon ? '#fda4af' : b.isSecret ? '#67e8f9' : '#f5e6c4',
    '600 10px "Plus Jakarta Sans", sans-serif',
    '#0f1115'
  );

  if (mode === 'full' && hasQuestMarker) {
    drawCachedLabel(
      ctx,
      '!',
      labelPt[0],
      labelPt[1] - 13,
      '#f59e0b',
      '700 15px "Cinzel", serif'
    );
  }
}

function drawInteriorExitMat(ctx: CanvasRenderingContext2D, sx: number, sy: number, time: number) {
  const pulse = 0.65 + 0.35 * Math.sin(time * 3.5);
  ctx.fillStyle = '#5c3822';
  ctx.fillRect(Math.round(sx - 16), Math.round(sy - 4), 32, 12);
  ctx.fillStyle = `rgba(245, 196, 81, ${0.45 * pulse})`;
  ctx.fillRect(Math.round(sx - 12), Math.round(sy - 2), 24, 8);
  drawCachedLabel(
    ctx,
    'Exit Door',
    sx,
    sy - 10,
    '#f5e6c4',
    '600 10px "Plus Jakarta Sans", sans-serif'
  );
}

function drawZonePortal(
  ctx: CanvasRenderingContext2D,
  portal: ZonePortal,
  sx: number,
  sy: number,
  time: number
) {
  const pulse = 0.68 + 0.32 * Math.sin(time * 3.2 + portal.x);
  // Shimmering isometric threshold rune on the connecting road
  ctx.save();
  ctx.beginPath();
  ctx.moveTo(sx, sy - 11);
  ctx.lineTo(sx + 22, sy);
  ctx.lineTo(sx, sy + 11);
  ctx.lineTo(sx - 22, sy);
  ctx.closePath();
  ctx.fillStyle = `rgba(52, 211, 153, ${0.26 * pulse})`;
  ctx.fill();
  ctx.strokeStyle = `rgba(245, 196, 81, ${0.72 * pulse})`;
  ctx.lineWidth = 1.5;
  ctx.stroke();

  // Inner diamond glyph
  ctx.beginPath();
  ctx.moveTo(sx, sy - 6);
  ctx.lineTo(sx + 12, sy);
  ctx.lineTo(sx, sy + 6);
  ctx.lineTo(sx - 12, sy);
  ctx.closePath();
  ctx.fillStyle = `rgba(125, 211, 252, ${0.38 * pulse})`;
  ctx.fill();

  // Destination road banner
  drawCachedLabel(
    ctx,
    `→ ${portal.label}`,
    sx,
    sy - 20,
    '#fde68a',
    '700 10px "Plus Jakarta Sans", sans-serif',
    '#0f1115'
  );
  ctx.restore();
}

function isFacingLeftRotated(facing: string, rot: number): boolean {
  const fx = facing.includes('E') ? 1 : facing.includes('W') ? -1 : 0;
  const fy = facing.includes('S') ? 1 : facing.includes('N') ? -1 : 0;
  const [rx, ry] = rotateGrid(fx, fy, rot);
  const ix = rx - ry;
  if (ix !== 0) return ix < 0;
  return rx + ry < 0;
}

const CHUNK_PAD_X = 96;
const CHUNK_PAD_TOP = 136;
const CHUNK_PAD_BOT = 40;
const MAX_CACHED_CHUNKS_PER_MAP = 72;

interface StaticWorldChunk {
  key: string;
  cx: number;
  cy: number;
  rot: number;
  x0: number;
  y0: number;
  x1: number;
  y1: number;
  originX: number;
  originY: number;
  width: number;
  height: number;
  centerDepth: number;
  hasWater: boolean;
  groundFrames: (OffscreenSurface | null)[];
  objectsCanvas: OffscreenSurface | null;
  objectsStateKey: string;
}

const worldChunkStoreCache = new WeakMap<WorldMap, Map<string, StaticWorldChunk>>();

type StaticBakeItem =
  | { kind: 'wall'; depth: number; sx: number; sy: number }
  | { kind: 'node'; depth: number; sx: number; sy: number; node: WorldNode }
  | { kind: 'building'; depth: number; sx: number; sy: number; building: BuildingPortal };

const staticBakeQueue: StaticBakeItem[] = [];

function getWorldChunk(
  map: WorldMap,
  cx: number,
  cy: number,
  rot: number
): StaticWorldChunk {
  let store = worldChunkStoreCache.get(map);
  if (!store) {
    store = new Map<string, StaticWorldChunk>();
    worldChunkStoreCache.set(map, store);
  }
  const key = `${rot}:${cx}:${cy}`;
  const existing = store.get(key);
  if (existing) {
    // Refresh LRU order
    store.delete(key);
    store.set(key, existing);
    return existing;
  }

  const x0 = cx * NODE_CHUNK_SIZE;
  const y0 = cy * NODE_CHUNK_SIZE;
  const x1 = Math.min(map.width - 1, x0 + NODE_CHUNK_SIZE - 1);
  const y1 = Math.min(map.height - 1, y0 + NODE_CHUNK_SIZE - 1);

  const p00 = worldToIsoRot(x0 + 0.5, y0 + 0.5, rot);
  const p10 = worldToIsoRot(x1 + 0.5, y0 + 0.5, rot);
  const p01 = worldToIsoRot(x0 + 0.5, y1 + 0.5, rot);
  const p11 = worldToIsoRot(x1 + 0.5, y1 + 0.5, rot);

  const minIx = Math.min(p00.ix, p10.ix, p01.ix, p11.ix);
  const maxIx = Math.max(p00.ix, p10.ix, p01.ix, p11.ix);
  const minIy = Math.min(p00.iy, p10.iy, p01.iy, p11.iy);
  const maxIy = Math.max(p00.iy, p10.iy, p01.iy, p11.iy);

  const originX = Math.round(minIx) - CHUNK_PAD_X;
  const originY = Math.round(minIy) - CHUNK_PAD_TOP;
  const width = Math.ceil(maxIx - minIx) + CHUNK_PAD_X * 2;
  const height = Math.ceil(maxIy - minIy) + CHUNK_PAD_TOP + CHUNK_PAD_BOT;

  let hasWater = false;
  for (let y = y0; y <= y1 && !hasWater; y++) {
    const row = map.tiles[y];
    for (let x = x0; x <= x1; x++) {
      if (row[x] === 'water') {
        hasWater = true;
        break;
      }
    }
  }

  const [crx, cry] = rotateGrid((x0 + x1) * 0.5 + 0.5, (y0 + y1) * 0.5 + 0.5, rot);
  const chunk: StaticWorldChunk = {
    key,
    cx,
    cy,
    rot,
    x0,
    y0,
    x1,
    y1,
    originX,
    originY,
    width,
    height,
    centerDepth: crx + cry,
    hasWater,
    groundFrames: hasWater ? [null, null, null, null] : [null],
    objectsCanvas: null,
    objectsStateKey: '',
  };

  store.set(key, chunk);
  if (store.size > MAX_CACHED_CHUNKS_PER_MAP) {
    const oldestKey = store.keys().next().value;
    if (oldestKey !== undefined) {
      store.delete(oldestKey);
    }
  }
  return chunk;
}

function getChunkGroundSurface(map: WorldMap, chunk: StaticWorldChunk, waterFrame: number): OffscreenSurface {
  const frameIdx = chunk.hasWater ? waterFrame : 0;
  let surface = chunk.groundFrames[frameIdx];
  if (surface) return surface;

  surface = createOffscreenSurface(chunk.width, chunk.height);
  const gctx = getSurfaceCtx(surface);
  if (gctx) {
    gctx.imageSmoothingEnabled = false;
    const halfH = TILE_H / 2;
    const ox = chunk.originX;
    const oy = chunk.originY;
    for (let y = chunk.y0; y <= chunk.y1; y++) {
      const row = map.tiles[y];
      for (let x = chunk.x0; x <= chunk.x1; x++) {
        const pt = worldToIsoRot(x + 0.5, y + 0.5, chunk.rot);
        drawTileDiamond(gctx, pt.ix - ox, pt.iy - halfH - oy, row[x], x, y, frameIdx);
      }
    }
  }
  chunk.groundFrames[frameIdx] = surface;
  return surface;
}

function getChunkObjectsSurface(
  map: WorldMap,
  chunk: StaticWorldChunk,
  chunkNodes: WorldNode[] | undefined,
  buildings: BuildingPortal[],
  activeBuilding: BuildingPortal | null,
  nightLit: boolean
): OffscreenSurface | null {
  let stateKey = nightLit ? '1:' : '0:';
  if (chunkNodes) {
    stateKey += `n${chunkNodes.length}:`;
    for (let i = 0; i < chunkNodes.length; i++) {
      if (chunkNodes[i].respawnTimer > 0) {
        stateKey += `${i},`;
      }
    }
  }
  if (!activeBuilding && buildings.length > 0) {
    stateKey += `|b${buildings.length}`;
  }

  if (chunk.objectsStateKey === stateKey) {
    return chunk.objectsCanvas;
  }

  staticBakeQueue.length = 0;
  const halfH = TILE_H / 2;
  const ox = chunk.originX;
  const oy = chunk.originY;
  const rot = chunk.rot;

  for (let y = chunk.y0; y <= chunk.y1; y++) {
    const row = map.tiles[y];
    for (let x = chunk.x0; x <= chunk.x1; x++) {
      if (row[x] === 'wall') {
        const pt = worldToIsoRot(x + 0.5, y + 0.5, rot);
        const [rx, ry] = rotateGrid(x + 0.5, y + 0.5, rot);
        staticBakeQueue.push({
          kind: 'wall',
          depth: rx + ry,
          sx: pt.ix - ox,
          sy: pt.iy - halfH - oy,
        });
      }
    }
  }

  if (chunkNodes) {
    for (let i = 0; i < chunkNodes.length; i++) {
      const node = chunkNodes[i];
      if (node.respawnTimer > 0 && !hasDepletedNodeGraphic(node.kind)) continue;
      const pt = worldToIsoRot(node.x + 0.5, node.y + 0.5, rot);
      const [rx, ry] = rotateGrid(node.x + 0.5, node.y + 0.5, rot);
      staticBakeQueue.push({
        kind: 'node',
        depth: node.respawnTimer > 0 ? rx + ry - 0.15 : rx + ry,
        sx: pt.ix - ox,
        sy: pt.iy - oy,
        node,
      });
    }
  }

  if (!activeBuilding) {
    for (let i = 0; i < buildings.length; i++) {
      const b = buildings[i];
      if (
        Math.floor(b.overworldX / NODE_CHUNK_SIZE) !== chunk.cx ||
        Math.floor(b.overworldY / NODE_CHUNK_SIZE) !== chunk.cy
      ) {
        continue;
      }
      const pt = worldToIsoRot(b.overworldX + 0.5, b.overworldY + 0.5, rot);
      const [rx, ry] = rotateGrid(b.overworldX + 0.5, b.overworldY + 0.5, rot);
      staticBakeQueue.push({
        kind: 'building',
        depth: rx + ry + 0.05,
        sx: pt.ix - ox,
        sy: pt.iy - oy,
        building: b,
      });
    }
  }

  chunk.objectsStateKey = stateKey;
  if (staticBakeQueue.length === 0) {
    chunk.objectsCanvas = null;
    return null;
  }

  staticBakeQueue.sort((a, b) => a.depth - b.depth);
  let surface = chunk.objectsCanvas;
  if (!surface || surface.width !== chunk.width || surface.height !== chunk.height) {
    surface = createOffscreenSurface(chunk.width, chunk.height);
    chunk.objectsCanvas = surface;
  }
  const octx = getSurfaceCtx(surface);
  if (octx) {
    octx.imageSmoothingEnabled = false;
    octx.clearRect(0, 0, chunk.width, chunk.height);
    for (let i = 0; i < staticBakeQueue.length; i++) {
      const item = staticBakeQueue[i];
      if (item.kind === 'wall') {
        drawWallBlock(octx, item.sx, item.sy);
      } else if (item.kind === 'node') {
        drawWorldNodeStatic(octx, item.node, item.sx, item.sy, nightLit);
      } else {
        drawOverworldBuilding(octx, item.building, item.sx, item.sy, nightLit ? 0.5 : 0, 0, false, rot, 'static');
      }
    }
  }
  staticBakeQueue.length = 0;
  return surface;
}

type RenderItem =
  | { kind: 'wall'; depth: number; sx: number; sy: number }
  | { kind: 'nodeFull'; depth: number; sx: number; sy: number; node: WorldNode }
  | { kind: 'nodeOverlay'; depth: number; sx: number; sy: number; node: WorldNode }
  | { kind: 'exit'; depth: number; sx: number; sy: number }
  | { kind: 'portal'; depth: number; sx: number; sy: number; portal: ZonePortal }
  | { kind: 'buildingFull'; depth: number; sx: number; sy: number; building: BuildingPortal }
  | { kind: 'buildingOverlay'; depth: number; sx: number; sy: number; building: BuildingPortal }
  | { kind: 'npc'; depth: number; sx: number; sy: number; npc: NPC; facingLeft: boolean }
  | { kind: 'enemy'; depth: number; sx: number; sy: number; enemy: Enemy; facingLeft: boolean }
  | { kind: 'companion'; depth: number; sx: number; sy: number; companion: TamedCompanion; facingLeft: boolean }
  | { kind: 'corpse'; depth: number; sx: number; sy: number; corpse: PlayerCorpse }
  | { kind: 'player'; depth: number; sx: number; sy: number };

const renderQueue: RenderItem[] = [];
const visibleChunksScratch: StaticWorldChunk[] = [];
const dynamicEntitiesScratch: { wx: number; wy: number; depth: number; ix: number; iy: number }[] = [];
const occluderKeysScratch = new Set<number>();

const GHOST_APPEARANCE_TEMPLATE: CharacterAppearance = {
  name: 'Spirit',
  origin: 'Squire',
  skinColor: '#d4d4d8',
  hairStyle: 'short',
  hairColor: '#a1a1aa',
};

const GHOST_SHROUD_EQUIP: Partial<Record<EquipSlot, GameItem>> = {
  cloak: {
    id: 'ghost_shroud',
    templateId: 'ghost_shroud',
    name: 'Spirit Shroud',
    category: 'equipment',
    stackable: false,
    quantity: 1,
    baseValue: 0,
    description: '',
    visuals: {
      archetype: 'cloak',
      material: 'oak',
      style: 'classic',
      trim: 'none',
      dyeColor: '#e4e4e7',
    },
  },
};

export function renderWorldScene(
  ctx: CanvasRenderingContext2D,
  width: number,
  height: number,
  map: WorldMap,
  player: PlayerState,
  nodes: WorldNode[],
  npcs: NPC[],
  enemies: Enemy[],
  loot: GroundLoot[],
  corpses: PlayerCorpse[],
  projectiles: Projectile[],
  particles: Particle[],
  floatingTexts: FloatingText[],
  time: number,
  questMarkers: Record<string, boolean>,
  hoverWorldPos: { wx: number; wy: number } | null,
  timeOfDay = 0.36,
  buildings: BuildingPortal[] = [],
  activeBuilding: BuildingPortal | null = null,
  cameraZoom = 1,
  cameraRot = 0,
  portals: ZonePortal[] = [],
  renderOptions?: RenderOptions,
  treasureClues: TreasureMapClue[] = [],
  fishingBobber?: { x: number; y: number; biteReady: boolean; castAt: number } | null
) {
  // Apply visual settings from renderOptions
  currentShadowFactor = Math.max(0.2, Math.min(2.5, (renderOptions?.shadowOpacity ?? 40) / 40));
  currentLightIntensity = Math.max(0.4, Math.min(2.2, (renderOptions?.lightingIntensity ?? 100) / 100));

  const dayInfo = getDayPhaseInfo(timeOfDay);
  const darkness = activeBuilding ? 0.55 : dayInfo.darkness;
  const nightLit = darkness > 0.1;
  const zoom = Math.max(0.55, Math.min(2.2, cameraZoom));
  const rot = ((cameraRot % 4) + 4) % 4;
  ctx.imageSmoothingEnabled = false;
  ctx.fillStyle = '#0f1115';
  ctx.fillRect(0, 0, width, height);

  const rawCamIso = worldToIsoRot(player.x + 0.5, player.y + 0.5, rot);
  // Maintain rock-solid camera positioning so character sprite never wobbles on screen
  const camIsoX = rawCamIso.ix;
  const camIsoY = rawCamIso.iy;

  const halfW = TILE_W / 2;
  const halfH = TILE_H / 2;
  const rotDepth = (wx: number, wy: number) => {
    const [rx, ry] = rotateGrid(wx + 0.5, wy + 0.5, rot);
    return rx + ry;
  };
  const entityIso = (wx: number, wy: number) => worldToIsoRot(wx + 0.5, wy + 0.5, rot);

  ctx.save();
  ctx.translate(Math.round(width / 2), Math.round(height / 2));
  ctx.scale(zoom, zoom);
  ctx.translate(-camIsoX, -camIsoY);

  // Viewport bounds in camera-relative isometric space
  const viewHalfW = width / (2 * zoom) + 8;
  const viewHalfH = height / (2 * zoom) + 8;
  const cullW = viewHalfW + TILE_W * 1.4;
  const cullTop = viewHalfH + TILE_H * 2.5;
  const cullBot = viewHalfH + TILE_H * 4.5;

  // Dynamic visible tile window scaled to screen viewport and render distance setting
  // Minimum safe render distance is 12 tiles (exceeds 10-tile maximum enemy/boss aggro distance)
  const userRenderDist = Math.max(12, Math.min(32, renderOptions?.renderDistance ?? 22));
  const viewportNeeded = Math.ceil((viewHalfW / TILE_W + viewHalfH / TILE_H) * 1.05) + 2;
  const visRad = Math.min(userRenderDist, Math.max(12, viewportNeeded));
  const minX = Math.max(0, Math.floor(player.x - visRad));
  const maxX = Math.min(map.width - 1, Math.ceil(player.x + visRad));
  const minY = Math.max(0, Math.floor(player.y - visRad));
  const maxY = Math.min(map.height - 1, Math.ceil(player.y + visRad));
  const waterFrame = Math.floor(time * 2.4) & 3;

  // 1. Gather visible OffscreenCanvas terrain & static-object chunks
  const cMinX = Math.max(0, Math.floor(minX / NODE_CHUNK_SIZE));
  const cMaxX = Math.min(Math.floor((map.width - 1) / NODE_CHUNK_SIZE), Math.floor(maxX / NODE_CHUNK_SIZE));
  const cMinY = Math.max(0, Math.floor(minY / NODE_CHUNK_SIZE));
  const cMaxY = Math.min(Math.floor((map.height - 1) / NODE_CHUNK_SIZE), Math.floor(maxY / NODE_CHUNK_SIZE));

  visibleChunksScratch.length = 0;
  for (let cy = cMinY; cy <= cMaxY; cy++) {
    for (let cx = cMinX; cx <= cMaxX; cx++) {
      const chunk = getWorldChunk(map, cx, cy, rot);
      if (
        chunk.originX + chunk.width < camIsoX - viewHalfW ||
        chunk.originX > camIsoX + viewHalfW ||
        chunk.originY + chunk.height < camIsoY - viewHalfH ||
        chunk.originY > camIsoY + viewHalfH
      ) {
        continue;
      }
      visibleChunksScratch.push(chunk);
    }
  }
  visibleChunksScratch.sort((a, b) => a.centerDepth - b.centerDepth);

  // 1a. Blit cached OffscreenCanvas ground tile chunks (typically 4-9 drawImage calls total)
  for (let i = 0; i < visibleChunksScratch.length; i++) {
    const chunk = visibleChunksScratch[i];
    const groundSurface = getChunkGroundSurface(map, chunk, waterFrame);
    ctx.drawImage(groundSurface, chunk.originX, chunk.originY);
  }

  // Hover tile indicator (above ground, below static objects/characters)
  if (hoverWorldPos) {
    const hx = Math.floor(hoverWorldPos.wx + 0.5);
    const hy = Math.floor(hoverWorldPos.wy + 0.5);
    if (hx >= 0 && hy >= 0 && hx < map.width && hy < map.height) {
      const pt = entityIso(hx, hy);
      const ix = pt.ix;
      const iy = pt.iy - halfH;
      ctx.beginPath();
      ctx.moveTo(ix, iy);
      ctx.lineTo(ix + halfW, iy + halfH);
      ctx.lineTo(ix, iy + TILE_H);
      ctx.lineTo(ix - halfW, iy + halfH);
      ctx.closePath();
      ctx.strokeStyle = 'rgba(200, 155, 60, 0.55)';
      ctx.lineWidth = 1.5;
      ctx.stroke();
    }
  }

  // 1b. Blit cached OffscreenCanvas static object chunks (walls, trees, nodes, buildings)
  const nodeChunkMap = getNodeChunkMap(nodes);
  for (let i = 0; i < visibleChunksScratch.length; i++) {
    const chunk = visibleChunksScratch[i];
    const chunkNodes = nodeChunkMap.get((chunk.cy << 10) | chunk.cx);
    const objSurface = getChunkObjectsSurface(map, chunk, chunkNodes, buildings, activeBuilding, nightLit);
    if (objSurface) {
      ctx.drawImage(objSurface, chunk.originX, chunk.originY);
    }
  }

  // 2. Ground Loot bags & Active Buried Treasure X-marks
  if (!activeBuilding && treasureClues.length > 0) {
    const pulse = 0.65 + 0.35 * Math.sin(time * 3.6);
    for (const clue of treasureClues) {
      if (clue.x < minX - 2 || clue.x > maxX + 2 || clue.y < minY - 2 || clue.y > maxY + 2) continue;
      const pt = entityIso(clue.x, clue.y);
      ctx.save();
      ctx.strokeStyle = `rgba(251, 191, 36, ${0.85 * pulse})`;
      ctx.lineWidth = 3;
      ctx.beginPath();
      ctx.moveTo(pt.ix - 9, pt.iy - 5);
      ctx.lineTo(pt.ix + 9, pt.iy + 5);
      ctx.moveTo(pt.ix + 9, pt.iy - 5);
      ctx.lineTo(pt.ix - 9, pt.iy + 5);
      ctx.stroke();

      ctx.strokeStyle = `rgba(254, 243, 199, ${0.6 * pulse})`;
      ctx.lineWidth = 1;
      ctx.beginPath();
      ctx.ellipse(pt.ix, pt.iy, 14, 7, 0, 0, Math.PI * 2);
      ctx.stroke();

      drawCachedLabel(
        ctx,
        clue.title,
        pt.ix,
        pt.iy - 12,
        '#fde68a',
        '700 10px "Plus Jakarta Sans", sans-serif',
        '#0f1115'
      );
      ctx.restore();
    }
  }
  for (const bag of loot) {
    const pt = entityIso(bag.x, bag.y);
    ctx.fillStyle = '#8d5b34';
    ctx.fillRect(Math.round(pt.ix - 6), Math.round(pt.iy - 8), 12, 10);
    ctx.fillStyle = '#e5b94c';
    ctx.fillRect(Math.round(pt.ix - 3), Math.round(pt.iy - 10), 6, 3);
  }

  // 3. Layer Dynamic Elements (Player, NPCs, Enemies, Corpses, Portals, Animated Accents)
  //    plus only immediately-occluding foreground static props for true 2.5D depth sorting
  renderQueue.length = 0;
  dynamicEntitiesScratch.length = 0;
  occluderKeysScratch.clear();

  const visibleNodes = getVisibleNodes(nodes, minX - 4, maxX + 4, minY - 4, maxY + 4);

  if (activeBuilding) {
    const pt = entityIso(activeBuilding.exitDoorX, activeBuilding.exitDoorY);
    renderQueue.push({
      kind: 'exit',
      depth: rotDepth(activeBuilding.exitDoorX, activeBuilding.exitDoorY) - 0.1,
      sx: pt.ix,
      sy: pt.iy,
    });
  } else {
    for (const portal of portals) {
      if (portal.x < minX - 4 || portal.x > maxX + 4 || portal.y < minY - 4 || portal.y > maxY + 4) {
        continue;
      }
      const pt = entityIso(portal.x, portal.y);
      renderQueue.push({
        kind: 'portal',
        depth: rotDepth(portal.x, portal.y) - 0.2,
        sx: pt.ix,
        sy: pt.iy,
        portal,
      });
    }
  }

  for (const npc of npcs) {
    if (npc.dead) continue;
    if (npc.x < minX - 2 || npc.x > maxX + 2 || npc.y < minY - 2 || npc.y > maxY + 2) continue;
    const pt = entityIso(npc.x, npc.y);
    const depth = rotDepth(npc.x, npc.y);
    dynamicEntitiesScratch.push({ wx: npc.x, wy: npc.y, depth, ix: pt.ix, iy: pt.iy });
    renderQueue.push({
      kind: 'npc',
      depth,
      sx: pt.ix,
      sy: pt.iy,
      npc,
      facingLeft: isFacingLeftRotated(npc.facing, rot),
    });
  }

  for (const enemy of enemies) {
    if (enemy.dead) continue;
    if (enemy.x < minX - 2 || enemy.x > maxX + 2 || enemy.y < minY - 2 || enemy.y > maxY + 2) continue;
    const pt = entityIso(enemy.x, enemy.y);
    const dx = pt.ix - camIsoX;
    const dy = pt.iy - camIsoY;
    if (dx < -cullW - 24 || dx > cullW + 24 || dy < -cullTop - 40 || dy > cullBot + 64) continue;
    const depth = rotDepth(enemy.x, enemy.y);
    dynamicEntitiesScratch.push({ wx: enemy.x, wy: enemy.y, depth, ix: pt.ix, iy: pt.iy });
    renderQueue.push({
      kind: 'enemy',
      depth,
      sx: pt.ix,
      sy: pt.iy,
      enemy,
      facingLeft: isFacingLeftRotated(enemy.facing ?? 'E', rot),
    });
  }

  for (const corpse of corpses) {
    const pt = entityIso(corpse.x, corpse.y);
    const depth = rotDepth(corpse.x, corpse.y);
    dynamicEntitiesScratch.push({ wx: corpse.x, wy: corpse.y, depth, ix: pt.ix, iy: pt.iy });
    renderQueue.push({
      kind: 'corpse',
      depth,
      sx: pt.ix,
      sy: pt.iy,
      corpse,
    });
  }

  // Active Tamed Companion
  const activeCompanion = !player.isDead ? player.companions?.find((c) => c.active) : undefined;
  if (activeCompanion) {
    const cPt = entityIso(activeCompanion.x, activeCompanion.y);
    const cDepth = rotDepth(activeCompanion.x, activeCompanion.y);
    dynamicEntitiesScratch.push({
      wx: activeCompanion.x,
      wy: activeCompanion.y,
      depth: cDepth,
      ix: cPt.ix,
      iy: cPt.iy,
    });
    renderQueue.push({
      kind: 'companion',
      depth: cDepth,
      sx: cPt.ix,
      sy: cPt.iy,
      companion: activeCompanion,
      facingLeft: isFacingLeftRotated(activeCompanion.facing ?? 'E', rot),
    });
  }

  // Player (or Ghost Shroud when dead)
  const playerPt = entityIso(player.x, player.y);
  const playerDepth = rotDepth(player.x, player.y);
  dynamicEntitiesScratch.push({
    wx: player.x,
    wy: player.y,
    depth: playerDepth,
    ix: playerPt.ix,
    iy: playerPt.iy,
  });
  renderQueue.push({
    kind: 'player',
    depth: playerDepth,
    sx: playerPt.ix,
    sy: playerPt.iy,
  });

  // Preserve 2.5D occlusion only for static props standing immediately in front of a visible character
  for (let i = 0; i < dynamicEntitiesScratch.length; i++) {
    const ent = dynamicEntitiesScratch[i];
    const ex0 = Math.max(0, Math.floor(ent.wx - 2));
    const ex1 = Math.min(map.width - 1, Math.ceil(ent.wx + 2));
    const ey0 = Math.max(0, Math.floor(ent.wy - 2));
    const ey1 = Math.min(map.height - 1, Math.ceil(ent.wy + 2));

    for (let ty = ey0; ty <= ey1; ty++) {
      const row = map.tiles[ty];
      for (let tx = ex0; tx <= ex1; tx++) {
        if (row[tx] !== 'wall') continue;
        const wDepth = rotDepth(tx, ty);
        if (wDepth <= ent.depth) continue;
        const pt = entityIso(tx, ty);
        if (Math.abs(pt.ix - ent.ix) > 42 || pt.iy < ent.iy - 8 || pt.iy > ent.iy + 52) continue;
        const oKey = 10000000 + (ty << 10) + tx;
        if (!occluderKeysScratch.has(oKey)) {
          occluderKeysScratch.add(oKey);
          renderQueue.push({ kind: 'wall', depth: wDepth, sx: pt.ix, sy: pt.iy - halfH });
        }
      }
    }

    if (!activeBuilding) {
      for (let bIdx = 0; bIdx < buildings.length; bIdx++) {
        const b = buildings[bIdx];
        if (Math.abs(b.overworldX - ent.wx) > 3.5 || Math.abs(b.overworldY - ent.wy) > 3.5) continue;
        const bDepth = rotDepth(b.overworldX, b.overworldY) + 0.05;
        if (bDepth <= ent.depth) continue;
        const pt = entityIso(b.overworldX, b.overworldY);
        if (Math.abs(pt.ix - ent.ix) > 96 || pt.iy < ent.iy - 14 || pt.iy > ent.iy + 125) continue;
        const oKey = 20000000 + bIdx;
        if (!occluderKeysScratch.has(oKey)) {
          occluderKeysScratch.add(oKey);
          renderQueue.push({ kind: 'buildingFull', depth: bDepth, sx: pt.ix, sy: pt.iy, building: b });
        }
      }
    }
  }

  for (let nIdx = 0; nIdx < visibleNodes.length; nIdx++) {
    const node = visibleNodes[nIdx];
    if (node.respawnTimer > 0) continue;
    if (node.kind === 'herb_patch') continue;
    const nDepth = rotDepth(node.x, node.y);
    let occludesAny = false;
    let computedPt = false;
    let nIx = 0;
    let nIy = 0;
    for (let eIdx = 0; eIdx < dynamicEntitiesScratch.length; eIdx++) {
      const ent = dynamicEntitiesScratch[eIdx];
      if (nDepth <= ent.depth) continue;
      if (Math.abs(node.x - ent.wx) > 2.6 || Math.abs(node.y - ent.wy) > 2.6) continue;
      if (!computedPt) {
        const pt = entityIso(node.x, node.y);
        nIx = pt.ix;
        nIy = pt.iy;
        computedPt = true;
      }
      if (Math.abs(nIx - ent.ix) <= 38 && nIy >= ent.iy - 6 && nIy <= ent.iy + 74) {
        occludesAny = true;
        break;
      }
    }
    if (occludesAny) {
      occluderKeysScratch.add(30000000 + nIdx);
      renderQueue.push({ kind: 'nodeFull', depth: nDepth, sx: nIx, sy: nIy, node });
    }
  }

  if (!activeBuilding) {
    for (let bIdx = 0; bIdx < buildings.length; bIdx++) {
      const b = buildings[bIdx];
      if (b.overworldX < minX - 4 || b.overworldX > maxX + 4 || b.overworldY < minY - 4 || b.overworldY > maxY + 4) {
        continue;
      }
      if (occluderKeysScratch.has(20000000 + bIdx)) continue;
      const hasAnimatedSmoke = b.kind === 'smithy' || b.kind === 'apothecary' || b.kind === 'caldera_hut';
      if (!hasAnimatedSmoke && !questMarkers[b.id]) continue;
      const pt = entityIso(b.overworldX, b.overworldY);
      renderQueue.push({
        kind: 'buildingOverlay',
        depth: rotDepth(b.overworldX, b.overworldY) + 0.06,
        sx: pt.ix,
        sy: pt.iy,
        building: b,
      });
    }
  }

  for (let nIdx = 0; nIdx < visibleNodes.length; nIdx++) {
    const node = visibleNodes[nIdx];
    if (node.respawnTimer > 0) continue;
    if (occluderKeysScratch.has(30000000 + nIdx)) continue;
    if (node.x < minX - 2 || node.x > maxX + 2 || node.y < minY - 2 || node.y > maxY + 2) continue;
    if (
      node.kind === 'tree_oak' ||
      node.kind === 'tree_yew' ||
      node.kind === 'herb_patch' ||
      (node.kind === 'lantern' && darkness <= 0.08)
    ) {
      continue;
    }
    const pt = entityIso(node.x, node.y);
    const dx = pt.ix - camIsoX;
    const dy = pt.iy - camIsoY;
    if (dx < -cullW - 24 || dx > cullW + 24 || dy < -cullTop - 40 || dy > cullBot + 72) continue;
    renderQueue.push({
      kind: 'nodeOverlay',
      depth: rotDepth(node.x, node.y) + 0.002,
      sx: pt.ix,
      sy: pt.iy,
      node,
    });
  }

  // D4: Target Lock Ring beneath locked or closest provoked/hostile enemy
  if (!player.isDead) {
    const lockedId = renderOptions?.lockedEnemyId;
    const lockedTarget = lockedId ? enemies.find((e) => e.id === lockedId && !e.dead) : undefined;
    if (lockedTarget) {
      const lPt = entityIso(lockedTarget.x, lockedTarget.y);
      const pulse = 1 + Math.sin(time * 7) * 0.08;
      const rx = (lockedTarget.isBoss ? 28 : 17) * pulse;
      const ry = (lockedTarget.isBoss ? 14 : 8.5) * pulse;
      ctx.save();
      ctx.strokeStyle = 'rgba(245, 158, 11, 0.86)';
      ctx.lineWidth = 1.8;
      ctx.setLineDash([4, 3]);
      ctx.beginPath();
      ctx.ellipse(lPt.ix, lPt.iy + 2, rx, ry, 0, 0, Math.PI * 2);
      ctx.stroke();
      ctx.restore();
    }
  }

  renderQueue.sort((a, b) => a.depth - b.depth);
  const playerFacingLeft = isFacingLeftRotated(player.facing, rot);
  for (let i = 0; i < renderQueue.length; i++) {
    const r = renderQueue[i];
    if (r.kind === 'wall') drawWallBlock(ctx, r.sx, r.sy);
    else if (r.kind === 'nodeFull') drawWorldNode(ctx, r.node, r.sx, r.sy, time, darkness);
    else if (r.kind === 'nodeOverlay') drawWorldNodeDynamic(ctx, r.node, r.sx, r.sy, time, darkness);
    else if (r.kind === 'exit') drawInteriorExitMat(ctx, r.sx, r.sy, time);
    else if (r.kind === 'portal') drawZonePortal(ctx, r.portal, r.sx, r.sy, time);
    else if (r.kind === 'buildingFull') {
      drawOverworldBuilding(ctx, r.building, r.sx, r.sy, darkness, time, !!questMarkers[r.building.id], rot, 'full');
    } else if (r.kind === 'buildingOverlay') {
      drawOverworldBuilding(ctx, r.building, r.sx, r.sy, darkness, time, !!questMarkers[r.building.id], rot, 'overlay');
    } else if (r.kind === 'npc') {
      drawNPC(ctx, r.npc, r.sx, r.sy, !!questMarkers[r.npc.id], time, r.facingLeft);
    } else if (r.kind === 'enemy') {
      drawEnemy(ctx, r.enemy, r.sx, r.sy, time, r.facingLeft);
    } else if (r.kind === 'companion') {
      drawCompanion(ctx, r.companion, r.sx, r.sy, time, r.facingLeft);
    } else if (r.kind === 'corpse') {
      drawPlayerCorpse(ctx, r.corpse, r.sx, r.sy, time);
    } else if (r.kind === 'player') {
      if (player.isDead) {
        const floatY = Math.sin(time * 3) * 3;
        ctx.save();
        ctx.globalAlpha = 0.62;
        const ghostApp: CharacterAppearance = {
          ...GHOST_APPEARANCE_TEMPLATE,
          gender: player.appearance.gender,
          hairStyle: player.appearance.hairStyle,
          facialHair: player.appearance.facialHair,
        };
        drawPixelCharacter(ctx, r.sx, r.sy + floatY, 2.4, ghostApp, GHOST_SHROUD_EQUIP, {
          time,
          walkPhase: player.walkCycle,
          moveBlend: player.moveBlend ?? 0,
          facingLeft: playerFacingLeft,
        });
        ctx.restore();
      } else {
        const actDur = player.actionDuration || 0.25;
        drawPixelCharacter(ctx, r.sx, r.sy, 2.4, player.appearance, player.equipment, {
          time,
          walkPhase: player.walkCycle,
          moveBlend: player.moveBlend ?? 0,
          attackProgress: player.attackTimer > 0 ? 1 - player.attackTimer / actDur : 0,
          actionKind: player.actionKind,
          dodgeProgress: player.dodgeTimer > 0 ? 1 - player.dodgeTimer / 0.22 : 0,
          blocking: player.blocking,
          facingLeft: playerFacingLeft,
          hitFlash: player.hitFlash > 0,
        });
      }
    }
  }
  renderQueue.length = 0;

  // 4. Projectiles & Particles
  for (const proj of projectiles) {
    const pt = entityIso(proj.x, proj.y);
    if (proj.isArrow) {
      const tipPt = entityIso(proj.x + proj.vx * 0.06, proj.y + proj.vy * 0.06);
      const ang = Math.atan2(tipPt.iy - pt.iy, tipPt.ix - pt.ix);
      ctx.save();
      ctx.translate(pt.ix, pt.iy - 14);
      ctx.rotate(ang);
      ctx.fillStyle = '#d6d3d1';
      ctx.fillRect(-7, -1, 12, 2);
      ctx.fillStyle = proj.isCrit ? '#fbbf24' : '#f87171';
      ctx.fillRect(-9, -2, 3, 4);
      ctx.fillStyle = proj.color || '#f8fafc';
      ctx.fillRect(4, -2, 4, 4);
      ctx.restore();
    } else {
      ctx.fillStyle = proj.color;
      ctx.beginPath();
      ctx.arc(pt.ix, pt.iy - 12, proj.radius, 0, Math.PI * 2);
      ctx.fill();
    }
  }

  for (const ptPart of particles) {
    const pt = entityIso(ptPart.x, ptPart.y);
    ctx.fillStyle = ptPart.color;
    ctx.fillRect(Math.round(pt.ix), Math.round(pt.iy - ptPart.z), ptPart.size, ptPart.size);
  }

  // Active Fishing Line, Ripples & Bobber
  if (fishingBobber && !activeBuilding && !player.isDead) {
    const casterPt = entityIso(player.x, player.y);
    const bobPt = entityIso(fishingBobber.x, fishingBobber.y);
    const bobOsc = fishingBobber.biteReady
      ? Math.sin(time * 24) * 3.2 + 1.5
      : Math.sin(time * 3.4) * 1.1;

    // Expanding water ripples around bobber
    const rippleSpeed = fishingBobber.biteReady ? 2.4 : 0.9;
    for (let r = 0; r < 2; r++) {
      const phase = ((time * rippleSpeed + r * 0.5) % 1);
      const rx = 5 + phase * (fishingBobber.biteReady ? 16 : 11);
      const ry = rx * 0.52;
      ctx.strokeStyle = fishingBobber.biteReady
        ? `rgba(125, 211, 252, ${(1 - phase) * 0.9})`
        : `rgba(186, 230, 253, ${(1 - phase) * 0.55})`;
      ctx.lineWidth = fishingBobber.biteReady ? 1.8 : 1.1;
      ctx.beginPath();
      ctx.ellipse(bobPt.ix, bobPt.iy + 2, rx, ry, 0, 0, Math.PI * 2);
      ctx.stroke();
    }

    // Fishing line from player rod/hand to bobber
    const rodTipX = casterPt.ix + (player.facing === 'W' ? -10 : 10);
    const rodTipY = casterPt.iy - 28;
    const midX = (rodTipX + bobPt.ix) * 0.5;
    const midY = Math.max(rodTipY, bobPt.iy) * 0.35 + (rodTipY + bobPt.iy) * 0.32 + (fishingBobber.biteReady ? 1 : 6);
    ctx.strokeStyle = 'rgba(226, 232, 240, 0.72)';
    ctx.lineWidth = 1;
    ctx.beginPath();
    ctx.moveTo(rodTipX, rodTipY);
    ctx.quadraticCurveTo(midX, midY, bobPt.ix, bobPt.iy + bobOsc);
    ctx.stroke();

    // Red-and-white bobber cork
    ctx.fillStyle = '#f8fafc';
    ctx.fillRect(Math.round(bobPt.ix - 2), Math.round(bobPt.iy + bobOsc - 1), 4, 3);
    ctx.fillStyle = fishingBobber.biteReady ? '#fbbf24' : '#ef4444';
    ctx.fillRect(Math.round(bobPt.ix - 2), Math.round(bobPt.iy + bobOsc - 4), 4, 3);
  }

  ctx.restore();

  // 5. Dynamic Day/Night & Point-Source Lightmap Compositing
  const [rawAmbR, rawAmbG, rawAmbB] = activeBuilding
    ? player.isDead
      ? [
          Math.max(activeBuilding.ambientRgb[0], 130),
          Math.max(activeBuilding.ambientRgb[1], 135),
          Math.max(activeBuilding.ambientRgb[2], 150),
        ]
      : activeBuilding.ambientRgb
    : getAmbientLightRgb(timeOfDay, player.isDead);
  const nightSight = !!renderOptions?.nightSight;
  const ambR = nightSight ? Math.max(rawAmbR, 198) : rawAmbR;
  const ambG = nightSight ? Math.max(rawAmbG, 212) : rawAmbG;
  const ambB = nightSight ? Math.max(rawAmbB, 224) : rawAmbB;
  const needsLighting = ambR < 252 || ambG < 250 || ambB < 245 || darkness > 0.05;

  if (needsLighting && renderOptions?.fastLighting) {
    // Fast Lighting Mode: lightweight source-over darkness tint + additive radial halos (no multiply pass)
    const lum = (ambR * 0.3 + ambG * 0.5 + ambB * 0.2) / 255;
    const veilAlpha = Math.min(0.72, Math.max(0.05, (1 - lum) * 0.92));
    ctx.fillStyle = `rgba(${Math.round(ambR * 0.2)}, ${Math.round(ambG * 0.2)}, ${Math.round(ambB * 0.28)}, ${veilAlpha})`;
    ctx.fillRect(0, 0, width, height);

    ctx.save();
    ctx.globalCompositeOperation = 'lighter';
    const toScreenX = (wx: number, wy: number) =>
      width / 2 + (entityIso(wx, wy).ix - camIsoX) * zoom;
    const toScreenY = (wx: number, wy: number, zOff = 0) =>
      height / 2 + (entityIso(wx, wy).iy + zOff - camIsoY) * zoom;
    const haloScale = zoom * 0.85;
    const pFlicker = 1 + Math.sin(time * 7.3) * 0.035;
    const pxS = toScreenX(player.x, player.y);
    const pyS = toScreenY(player.x, player.y, -16);
    if (player.isDead) {
      drawRadialLight(ctx, pxS, pyS, 140 * haloScale, 145, 200, 235, 0.26);
    } else {
      drawRadialLight(
        ctx,
        pxS,
        pyS,
        (140 + darkness * 45) * haloScale * pFlicker,
        255,
        198,
        128,
        0.14 + darkness * 0.26
      );
    }
    if (!activeBuilding) {
      for (const portal of portals) {
        if (portal.x < minX - 4 || portal.x > maxX + 4 || portal.y < minY - 4 || portal.y > maxY + 4) continue;
        drawRadialLight(
          ctx,
          toScreenX(portal.x, portal.y),
          toScreenY(portal.x, portal.y, -8),
          (96 + darkness * 28) * haloScale,
          82,
          220,
          175,
          0.16 + darkness * 0.22
        );
      }
    }
    for (const node of visibleNodes) {
      if (node.respawnTimer > 0) continue;
      if (node.x < minX - 4 || node.x > maxX + 4 || node.y < minY - 4 || node.y > maxY + 4) continue;
      if (node.kind === 'lantern' && darkness > 0.05) {
        drawRadialLight(
          ctx,
          toScreenX(node.x, node.y),
          toScreenY(node.x, node.y, -26),
          (120 + darkness * 40) * haloScale,
          255,
          176,
          88,
          0.18 + darkness * 0.28
        );
      } else if (node.kind === 'anvil_forge') {
        drawRadialLight(
          ctx,
          toScreenX(node.x, node.y) - 8 * zoom,
          toScreenY(node.x, node.y, -20),
          (125 + darkness * 30) * haloScale,
          255,
          138,
          62,
          0.2 + darkness * 0.24
        );
      } else if (node.kind === 'waystone' || node.kind === 'shrine') {
        drawRadialLight(
          ctx,
          toScreenX(node.x, node.y),
          toScreenY(node.x, node.y, -20),
          100 * haloScale,
          node.kind === 'waystone' ? 52 : 96,
          node.kind === 'waystone' ? 211 : 165,
          node.kind === 'waystone' ? 153 : 250,
          0.18 + darkness * 0.22
        );
      } else if (node.kind === 'campfire') {
        drawRadialLight(
          ctx,
          toScreenX(node.x, node.y),
          toScreenY(node.x, node.y, -12),
          (135 + darkness * 38) * haloScale,
          255,
          164,
          76,
          0.22 + darkness * 0.3
        );
      }
    }
    for (const proj of projectiles) {
      drawRadialLight(
        ctx,
        toScreenX(proj.x, proj.y),
        toScreenY(proj.x, proj.y, -12),
        68 * haloScale,
        proj.fromPlayer ? 96 : 251,
        proj.fromPlayer ? 175 : 146,
        proj.fromPlayer ? 255 : 60,
        0.32
      );
    }
    ctx.restore();
  } else if (needsLighting) {
    const ls = 0.33; // Scaled offscreen lightmap for crisp gradients & high FPS
    const lw = Math.max(120, Math.ceil(width * ls));
    const lh = Math.max(90, Math.ceil(height * ls));
    const lCanvas = getLightCanvas(lw, lh);
    const lctx = lCanvas.getContext('2d');
    if (lctx) {
      lctx.globalCompositeOperation = 'source-over';
      lctx.fillStyle = `rgb(${ambR}, ${ambG}, ${ambB})`;
      lctx.fillRect(0, 0, lw, lh);

      lctx.globalCompositeOperation = 'lighter';
      const toLightX = (wx: number, wy: number) =>
        (width / 2 + (entityIso(wx, wy).ix - camIsoX) * zoom) * ls;
      const toLightY = (wx: number, wy: number, zOff = 0) =>
        (height / 2 + (entityIso(wx, wy).iy + zOff - camIsoY) * zoom) * ls;
      const lightScale = zoom * ls;

      // Player personal lantern (or cool spirit aura when dead)
      const pFlicker = 1 + Math.sin(time * 7.3) * 0.035 + Math.cos(time * 13.1) * 0.02;
      const pxL = toLightX(player.x, player.y);
      const pyL = toLightY(player.x, player.y, -16);
      if (player.isDead) {
        drawRadialLight(lctx, pxL, pyL, 145 * lightScale, 145, 200, 235, 0.7);
      } else {
        const playerTorchStrength = 0.25 + darkness * 0.72;
        drawRadialLight(
          lctx,
          pxL,
          pyL,
          (145 + darkness * 45) * lightScale * pFlicker,
          255,
          198,
          128,
          playerTorchStrength
        );
        const hasRuned =
          player.equipment.weapon?.visuals?.style === 'runed' ||
          player.equipment.chest?.visuals?.style === 'runed' ||
          player.equipment.offhand?.visuals?.style === 'runed' ||
          player.equipment.necklace?.visuals?.style === 'runed' ||
          player.equipment.ring?.visuals?.style === 'runed' ||
          player.equipment.weapon?.visuals?.material === 'mithril';
        if (hasRuned && darkness > 0.1) {
          drawRadialLight(lctx, pxL, pyL, 85 * lightScale, 125, 211, 252, 0.28 * darkness);
        }
      }

      // Overworld Buildings & Biome Travel Portals emit warm / emerald spill at dusk/night
      if (!activeBuilding) {
        for (const portal of portals) {
          if (portal.x < minX - 4 || portal.x > maxX + 4 || portal.y < minY - 4 || portal.y > maxY + 4) {
            continue;
          }
          drawRadialLight(
            lctx,
            toLightX(portal.x, portal.y),
            toLightY(portal.x, portal.y, -8),
            (105 + darkness * 35) * lightScale,
            82,
            220,
            175,
            0.25 + darkness * 0.45
          );
        }
      }
      if (!activeBuilding && darkness > 0.1) {
        for (const b of buildings) {
          if (b.overworldX < minX - 4 || b.overworldX > maxX + 4 || b.overworldY < minY - 4 || b.overworldY > maxY + 4) {
            continue;
          }
          const bx = toLightX(b.doorX, b.doorY - 0.35);
          const by = toLightY(b.doorX, b.doorY - 0.35, -14);
          const sxSide = toLightX(b.overworldX + 1.8, b.overworldY);
          const sySide = toLightY(b.overworldX + 1.8, b.overworldY, -14);
          const rgb: [number, number, number] =
            b.kind === 'apothecary'
              ? [125, 211, 252]
              : b.kind === 'sanctuary' || b.kind === 'cave_grotto'
              ? [110, 231, 183]
              : b.kind === 'dungeon_crypt'
              ? [192, 132, 252]
              : b.kind === 'secret_sanctum'
              ? [103, 232, 249]
              : [255, 192, 112];
          drawRadialLight(lctx, bx, by, (115 + darkness * 42) * lightScale, rgb[0], rgb[1], rgb[2], 0.48 * darkness);
          drawRadialLight(lctx, sxSide, sySide, (82 + darkness * 28) * lightScale, rgb[0], rgb[1], rgb[2], 0.32 * darkness);
        }
      }

      // World Nodes: Braziers, Forges, Waystones, Shrines, Chests, Rare Crystals
      for (const node of visibleNodes) {
        if (node.respawnTimer > 0) continue;
        if (node.x < minX - 4 || node.x > maxX + 4 || node.y < minY - 4 || node.y > maxY + 4) continue;
        const nx = toLightX(node.x, node.y);
        const ny = toLightY(node.x, node.y, -20);

        if (node.kind === 'lantern') {
          if (darkness > 0.05) {
            const flk = 1 + Math.sin(time * 9.5 + node.x * 1.9 + node.y) * 0.055;
            drawRadialLight(
              lctx,
              nx,
              ny - 6 * lightScale,
              (130 + darkness * 48) * lightScale * flk,
              255,
              176,
              88,
              0.3 + darkness * 0.65
            );
          }
        } else if (node.kind === 'anvil_forge') {
          const flk = 1 + Math.sin(time * 11 + node.x) * 0.06;
          drawRadialLight(
            lctx,
            nx - 8 * lightScale,
            ny,
            (135 + darkness * 35) * lightScale * flk,
            255,
            138,
            62,
            0.45 + darkness * 0.5
          );
        } else if (node.kind === 'waystone') {
          const pulse = 0.75 + 0.25 * Math.sin(time * 2.8 + node.x);
          drawRadialLight(
            lctx,
            nx,
            ny,
            (105 + darkness * 35) * lightScale,
            52,
            211,
            153,
            (0.28 + darkness * 0.55) * pulse
          );
        } else if (node.kind === 'shrine') {
          const pulse = 0.75 + 0.25 * Math.sin(time * 3);
          drawRadialLight(
            lctx,
            nx,
            ny,
            (115 + darkness * 40) * lightScale,
            96,
            165,
            250,
            (0.3 + darkness * 0.58) * pulse
          );
        } else if (node.kind === 'treasure_chest' && darkness > 0.15) {
          drawRadialLight(lctx, nx, ny + 8 * lightScale, 55 * lightScale, 250, 204, 85, 0.35 * darkness);
        } else if (node.kind === 'ore_mithril' && darkness > 0.12) {
          drawRadialLight(lctx, nx, ny + 6 * lightScale, 58 * lightScale, 94, 194, 230, 0.42 * darkness);
        } else if (node.kind === 'ore_obsidian' && darkness > 0.12) {
          drawRadialLight(lctx, nx, ny + 6 * lightScale, 58 * lightScale, 155, 108, 246, 0.45 * darkness);
        } else if (node.kind === 'herb_patch' && darkness > 0.2) {
          drawRadialLight(lctx, nx, ny + 10 * lightScale, 42 * lightScale, 158, 232, 255, 0.28 * darkness);
        } else if (node.kind === 'campfire') {
          const flk = 1 + Math.sin(time * 11.5 + node.x) * 0.06;
          drawRadialLight(
            lctx,
            nx,
            ny + 6 * lightScale,
            (138 + darkness * 42) * lightScale * flk,
            255,
            162,
            74,
            0.42 + darkness * 0.55
          );
        }
      }

      // Healer NPCs emit a calm sanctuary aura at dusk/night
      if (darkness > 0.15) {
        for (const npc of npcs) {
          if (npc.dead) continue;
          if (npc.x < minX - 2 || npc.x > maxX + 2 || npc.y < minY - 2 || npc.y > maxY + 2) continue;
          const nx = toLightX(npc.x, npc.y);
          const ny = toLightY(npc.x, npc.y, -16);
          if (npc.role === 'Healer') {
            drawRadialLight(lctx, nx, ny, 92 * lightScale, 74, 222, 168, 0.48 * darkness);
          } else {
            drawRadialLight(lctx, nx, ny, 60 * lightScale, 255, 205, 140, 0.25 * darkness);
          }
        }
      }

      // Lich Lord, Bioluminescent Fantastical Creatures & Player Corpses
      for (const en of enemies) {
        if (en.dead) continue;
        if (en.x < minX - 3 || en.x > maxX + 3 || en.y < minY - 3 || en.y > maxY + 3) continue;
        if (en.kind === 'lich_lord') {
          drawRadialLight(
            lctx,
            toLightX(en.x, en.y),
            toLightY(en.x, en.y, -18),
            115 * lightScale,
            168,
            85,
            247,
            0.55 + darkness * 0.35
          );
        } else if (darkness > 0.1 || en.kind === 'lantern_wisp' || en.kind === 'ember_salamander' || en.kind === 'ash_wyvern') {
          const lx = toLightX(en.x, en.y);
          const ly = toLightY(en.x, en.y, -14);
          if (en.kind === 'lumimoth') {
            drawRadialLight(lctx, lx, ly, 62 * lightScale, 125, 211, 252, 0.38 * Math.max(0.25, darkness));
          } else if (en.kind === 'star_fawn') {
            drawRadialLight(lctx, lx, ly, 76 * lightScale, 253, 224, 71, 0.42 * Math.max(0.25, darkness));
          } else if (en.kind === 'jelly_wisp') {
            drawRadialLight(lctx, lx, ly, 66 * lightScale, 34, 211, 238, 0.48 * Math.max(0.3, darkness));
          } else if (en.kind === 'lantern_wisp') {
            drawRadialLight(lctx, lx, ly, 78 * lightScale, 74, 222, 128, 0.42 + darkness * 0.34);
          } else if (en.kind === 'crystal_fox') {
            drawRadialLight(lctx, lx, ly, 64 * lightScale, 103, 232, 249, 0.35 * Math.max(0.25, darkness));
          } else if (en.kind === 'ember_salamander') {
            drawRadialLight(lctx, lx, ly, 62 * lightScale, 251, 146, 60, 0.36 + darkness * 0.34);
          } else if (en.kind === 'ash_wyvern') {
            drawRadialLight(lctx, lx, ly, 86 * lightScale, 249, 115, 22, 0.42 + darkness * 0.38);
          } else if (en.kind === 'gloom_stalker') {
            drawRadialLight(lctx, lx, ly, 66 * lightScale, 168, 85, 247, 0.44 * Math.max(0.25, darkness));
          } else if (en.kind === 'thorn_sprite') {
            drawRadialLight(lctx, lx, ly, 50 * lightScale, 132, 204, 22, 0.3 * Math.max(0.2, darkness));
          }
        }
      }
      for (const corpse of corpses) {
        drawRadialLight(
          lctx,
          toLightX(corpse.x, corpse.y),
          toLightY(corpse.x, corpse.y, -4),
          85 * lightScale,
          248,
          113,
          113,
          0.35 + darkness * 0.45
        );
      }

      // Projectiles & Spark Particles
      for (const proj of projectiles) {
        const px = toLightX(proj.x, proj.y);
        const py = toLightY(proj.x, proj.y, -12);
        if (proj.fromPlayer) {
          drawRadialLight(lctx, px, py, 76 * lightScale, 96, 175, 255, 0.72);
        } else {
          drawRadialLight(lctx, px, py, 64 * lightScale, 251, 146, 60, 0.65);
        }
      }
      for (const ptPart of particles) {
        drawRadialLight(
          lctx,
          toLightX(ptPart.x, ptPart.y),
          toLightY(ptPart.x, ptPart.y, -ptPart.z),
          28 * lightScale,
          255,
          210,
          140,
          0.28 * Math.min(1, ptPart.ttl * 2)
        );
      }

      // Multiply lightmap onto the rendered scene
      ctx.save();
      ctx.globalCompositeOperation = 'multiply';
      ctx.imageSmoothingEnabled = true;
      ctx.drawImage(lCanvas, 0, 0, width, height);
      ctx.restore();
    }
  }

  // 6. Subtle Additive Bloom & Night Predator Eye Glints (in world space, above darkness)
  ctx.save();
  ctx.translate(Math.round(width / 2), Math.round(height / 2));
  ctx.scale(zoom, zoom);
  ctx.translate(-camIsoX, -camIsoY);
  if ((renderOptions?.enableBloom ?? true) && darkness > 0.25 && !player.isDead) {
    ctx.globalCompositeOperation = 'lighter';
    const warmBloom = getRadialLightSprite(255, 170, 65);
    const blueProjBloom = getRadialLightSprite(125, 211, 252);
    const redProjBloom = getRadialLightSprite(248, 113, 113);
    ctx.globalAlpha = 0.28 * darkness;
    for (const node of visibleNodes) {
      if (node.respawnTimer > 0) continue;
      if (node.x < minX - 2 || node.x > maxX + 2 || node.y < minY - 2 || node.y > maxY + 2) continue;
      if (node.kind === 'lantern' || node.kind === 'anvil_forge') {
        const pt = entityIso(node.x, node.y);
        const lx = node.kind === 'anvil_forge' ? pt.ix - 10 : pt.ix;
        const ly = pt.iy - (node.kind === 'anvil_forge' ? 18 : 33);
        const r = node.kind === 'lantern' ? 38 : 42;
        ctx.drawImage(warmBloom, lx - r, ly - r, r * 2, r * 2);
      }
    }
    ctx.globalAlpha = 0.42;
    for (const proj of projectiles) {
      const pt = entityIso(proj.x, proj.y);
      ctx.drawImage(proj.fromPlayer ? blueProjBloom : redProjBloom, pt.ix - 22, pt.iy - 34, 44, 44);
    }
    ctx.globalAlpha = 1;
    ctx.globalCompositeOperation = 'source-over';
  }

  // 7. Floating Damage / Skill Text (crisp above lighting)
  for (const ft of floatingTexts) {
    const pt = entityIso(ft.x, ft.y);
    const lift = (1 - ft.ttl / ft.maxTtl) * 26;
    ctx.globalAlpha = Math.min(1, ft.ttl * 2);
    ctx.font = '700 12px "JetBrains Mono", monospace';
    ctx.textAlign = 'center';
    ctx.fillStyle = '#000000';
    ctx.fillText(ft.text, pt.ix + 1, pt.iy - 42 - lift + 1);
    ctx.fillStyle = ft.color;
    ctx.fillText(ft.text, pt.ix, pt.iy - 42 - lift);
    ctx.globalAlpha = 1;
  }

  ctx.restore();

  // 8. Dynamic Weather Overlay (outdoors, deterministic, zero per-frame allocations)
  const weather = !activeBuilding ? renderOptions?.weather ?? 'clear' : 'clear';
  if (weather !== 'clear' && !player.isDead) {
    ctx.save();
    if (weather === 'rain' || weather === 'storm') {
      const dropCount = weather === 'storm' ? 95 : 58;
      ctx.strokeStyle = weather === 'storm' ? 'rgba(148, 197, 255, 0.34)' : 'rgba(165, 210, 255, 0.25)';
      ctx.lineWidth = 1.2;
      ctx.beginPath();
      for (let i = 0; i < dropCount; i++) {
        const rx = (((i * 197 + time * 210 + (i % 7) * 31) % (width + 80)) + width + 80) % (width + 80) - 40;
        const ry = (((i * 313 + time * 680 + (i % 5) * 47) % (height + 60)) + height + 60) % (height + 60) - 30;
        ctx.moveTo(rx, ry);
        ctx.lineTo(rx - (weather === 'storm' ? 7 : 3), ry + (weather === 'storm' ? 16 : 11));
      }
      ctx.stroke();
      if (weather === 'storm' && Math.sin(time * 7.7) > 0.985 && Math.cos(time * 13.3) > 0.7) {
        ctx.fillStyle = 'rgba(219, 234, 254, 0.14)';
        ctx.fillRect(0, 0, width, height);
      }
    } else if (weather === 'blizzard') {
      ctx.fillStyle = 'rgba(241, 245, 249, 0.58)';
      for (let i = 0; i < 65; i++) {
        const sx = (((i * 223 + time * 135 + Math.sin(time * 2 + i) * 18) % width) + width) % width;
        const sy = (((i * 277 + time * 175) % height) + height) % height;
        const sz = (i % 3) + 1.5;
        ctx.fillRect(Math.round(sx), Math.round(sy), sz, sz);
      }
    } else if (weather === 'fog') {
      ctx.fillStyle = 'rgba(203, 213, 225, 0.055)';
      ctx.fillRect(0, 0, width, height);
      const mistSprite = getRadialLightSprite(206, 218, 232);
      ctx.imageSmoothingEnabled = true;
      const spanX = width + 360;
      const spanY = height + 260;
      for (let b = 0; b < 10; b++) {
        const rx = (220 + (b % 3) * 90) * Math.max(0.85, width / 1100);
        const ry = rx * 0.62;
        const mx = (((b * 271 + time * (16 + (b % 3) * 5)) % spanX) + spanX) % spanX - 180;
        const my =
          (((b * 179 + Math.sin(time * 0.35 + b * 1.4) * 28) % spanY) + spanY) % spanY - 130;
        ctx.globalAlpha = 0.075 + Math.sin(time * 0.5 + b) * 0.02;
        ctx.drawImage(mistSprite, mx - rx, my - ry, rx * 2, ry * 2);
      }
      ctx.globalAlpha = 1;
      ctx.imageSmoothingEnabled = false;
    } else if (weather === 'heatwave') {
      ctx.fillStyle = `rgba(249, 115, 22, ${0.06 + Math.sin(time * 2.2) * 0.025})`;
      ctx.fillRect(0, 0, width, height);
    }
    ctx.restore();
  }

  // 9. B4 Survival Tracking Sense (subtle edge pips for beasts & bosses nearby)
  const survLv = renderOptions?.survivalLevel ?? 0;
  if (!activeBuilding && !player.isDead && survLv >= 10) {
    const trackRange = 12 + survLv * 0.25;
    const cxScreen = width / 2;
    const cyScreen = height / 2;
    const edgeRx = Math.max(80, width * 0.44);
    const edgeRy = Math.max(70, height * 0.41);
    ctx.save();
    for (let i = 0; i < enemies.length; i++) {
      const en = enemies[i];
      if (en.dead) continue;
      const dist = Math.hypot(en.x - player.x, en.y - player.y);
      if (dist > trackRange || dist < 3.5) continue;
      const ePt = entityIso(en.x, en.y);
      const sx = cxScreen + (ePt.ix - camIsoX) * zoom;
      const sy = cyScreen + (ePt.iy - camIsoY) * zoom;
      if (sx >= 24 && sx <= width - 24 && sy >= 24 && sy <= height - 24) continue;
      const dx = sx - cxScreen;
      const dy = sy - cyScreen;
      const norm = Math.hypot(dx / edgeRx, dy / edgeRy) || 1;
      const px = cxScreen + dx / norm;
      const py = cyScreen + dy / norm;
      ctx.fillStyle = en.isBoss
        ? '#f43f5e'
        : (en.disposition ?? 'hostile') === 'hostile'
        ? '#fb923c'
        : '#34d399';
      ctx.beginPath();
      ctx.arc(px, py, en.isBoss ? 5 : 3.5, 0, Math.PI * 2);
      ctx.fill();
    }
    ctx.restore();
  }

  if (player.isDead) {
    ctx.fillStyle = 'rgba(12, 16, 24, 0.14)';
    ctx.fillRect(0, 0, width, height);
  }
}
